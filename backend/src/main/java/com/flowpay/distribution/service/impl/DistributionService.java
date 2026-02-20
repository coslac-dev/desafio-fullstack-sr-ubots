package com.flowpay.distribution.service.impl;

import com.flowpay.distribution.dto.*;
import com.flowpay.distribution.enums.AttendanceStatus;
import com.flowpay.distribution.enums.Subject;
import com.flowpay.distribution.enums.TeamType;
import com.flowpay.distribution.exception.BusinessException;
import com.flowpay.distribution.exception.ResourceNotFoundException;
import com.flowpay.distribution.messaging.impl.SqsProducer;
import com.flowpay.distribution.model.Agent;
import com.flowpay.distribution.model.Attendance;
import com.flowpay.distribution.model.Customer;
import com.flowpay.distribution.model.Team;
import com.flowpay.distribution.repository.AgentRepository;
import com.flowpay.distribution.repository.AttendanceRepository;
import com.flowpay.distribution.repository.CustomerRepository;
import com.flowpay.distribution.repository.TeamRepository;
import com.flowpay.distribution.service.IDistributionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DistributionService implements IDistributionService {

    private final TeamRepository teamRepository;
    private final AgentRepository agentRepository;
    private final AttendanceRepository attendanceRepository;
    private final CustomerRepository customerRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final Optional<SqsProducer> sqsProducer;

    /**
     * Cria um novo atendimento e envia para a fila SQS FIFO para distribuicao.
     * O MessageGroupId (equivalente ao SessionId do Azure Service Bus) e o tipo do time,
     * garantindo FIFO por time e paralelismo entre times diferentes.
     *
     * Se SQS nao estiver habilitado, faz distribuicao direta (fallback).
     */
    @Override
    @Transactional
    public AttendanceResponse createAttendance(AttendanceRequest request) {
        Customer customer = customerRepository.save(
                Customer.builder()
                        .name(request.getCustomerName())
                        .email(request.getCustomerEmail())
                        .build()
        );

        Attendance attendance = Attendance.builder()
                .customer(customer)
                .subject(request.getSubject())
                .status(AttendanceStatus.WAITING)
                .createdAt(LocalDateTime.now())
                .build();

        attendance = attendanceRepository.save(attendance);

        TeamType teamType = TeamType.fromSubject(request.getSubject());

        if (sqsProducer.isPresent()) {
            // Tenta distribuir imediatamente
            Optional<Agent> availableAgent = findAvailableAgent(teamType);

            if (availableAgent.isPresent()) {
                // Atribui imediatamente se houver atendente disponivel
                attendance = assignToAgent(attendance, availableAgent.get());
                log.info("Atendimento #{} atribuido imediatamente ao atendente {} ({})",
                        attendance.getId(), availableAgent.get().getName(), teamType.getDisplayName());
            } else {
                // Envia para SQS FIFO — o consumer fara a distribuicao quando um atendente ficar livre
                sqsProducer.get().sendAttendanceToQueue(attendance);
                log.info("Atendimento #{} enfileirado via SQS no grupo {} - todos os atendentes ocupados",
                        attendance.getId(), teamType.name());
            }
        } else {
            // Fallback: distribuicao direta sem SQS
            Optional<Agent> availableAgent = findAvailableAgent(teamType);
            if (availableAgent.isPresent()) {
                attendance = assignToAgent(attendance, availableAgent.get());
                log.info("Atendimento #{} atribuido ao atendente {} ({})",
                        attendance.getId(), availableAgent.get().getName(), teamType.getDisplayName());
            } else {
                log.info("Atendimento #{} enfileirado no {} - todos os atendentes ocupados",
                        attendance.getId(), teamType.getDisplayName());
            }
        }

        notifyDashboard();
        return toResponse(attendance);
    }

    /**
     * Tenta atribuir um atendimento da fila SQS a um atendente disponivel.
     * Chamado pelo SqsConsumer ao receber uma mensagem.
     *
     * @return true se o atendimento foi atribuido (ou ja nao esta mais como WAITING)
     *         false se nenhum atendente esta disponivel (mensagem sera reenfileirada)
     */
    @Override
    @Transactional
    public boolean tryAssignFromQueue(Long attendanceId) {
        Attendance attendance = attendanceRepository.findById(attendanceId).orElse(null);

        // Se nao existe ou ja foi atribuido, descarta a mensagem
        if (attendance == null || attendance.getStatus() != AttendanceStatus.WAITING) {
            return true;
        }

        TeamType teamType = TeamType.fromSubject(attendance.getSubject());
        Optional<Agent> agent = findAvailableAgent(teamType);

        if (agent.isPresent()) {
            assignToAgent(attendance, agent.get());
            log.info("Atendimento #{} atribuido ao atendente {} via SQS (MessageGroupId: {})",
                    attendance.getId(), agent.get().getName(), teamType.name());
            notifyDashboard();
            return true;
        }

        return false;
    }

    /**
     * Finaliza um atendimento.
     * A redistribuicao do proximo da fila é feita automaticamente pelo SqsConsumer
     * na proxima iteraçãp de polling (a mensagem pendente fica visivel apos o visibility timeout).
     *
     * Se SQS nao estiver habilitado, faz redistribuicao direta.
     */
    @Override
    @Transactional
    public AttendanceResponse completeAttendance(Long attendanceId) {
        Attendance attendance = attendanceRepository.findById(attendanceId)
                .orElseThrow(() -> new ResourceNotFoundException("Atendimento nao encontrado: " + attendanceId));

        if (attendance.getStatus() != AttendanceStatus.IN_PROGRESS) {
            throw new BusinessException("Apenas atendimentos em andamento podem ser finalizados");
        }

        attendance.setStatus(AttendanceStatus.COMPLETED);
        attendance.setCompletedAt(LocalDateTime.now());
        Agent agent = attendance.getAgent();
        attendanceRepository.save(attendance);

        log.info("Atendimento #{} finalizado pelo atendente {}", attendanceId, agent.getName());

        // Se SQS nao estiver habilitado, redistribui diretamente
        if (sqsProducer.isEmpty()) {
            distributeNextInQueue(agent);
        }
        // Com SQS: o consumer vai pegar a proxima mensagem automaticamente

        notifyDashboard();
        return toResponse(attendance);
    }

    /**
     * Busca um atendente disponivel no time, priorizando o com menos atendimentos ativos.
     */
    private Optional<Agent> findAvailableAgent(TeamType teamType) {
        Team team = teamRepository.findByType(teamType)
                .orElseThrow(() -> new ResourceNotFoundException("Time nao encontrado: " + teamType));

        List<Agent> agents = agentRepository.findByTeamWithAttendances(team);

        // Busca atendentes disponiveis, ordenando por quantidade de atendimentos ativos (menor primeiro)
        return agents.stream()
                .filter(agent -> {
                    long activeCount = attendanceRepository.countByAgentAndStatus(agent, AttendanceStatus.IN_PROGRESS);
                    boolean available = activeCount < Agent.MAX_SIMULTANEOUS_ATTENDANCES;
                    log.debug("Atendente {} ({}) - {}/{} atendimentos ativos - Disponivel: {}",
                            agent.getName(), teamType.getDisplayName(), activeCount,
                            Agent.MAX_SIMULTANEOUS_ATTENDANCES, available);
                    return available;
                })
                .min(Comparator.comparingLong(agent ->
                        attendanceRepository.countByAgentAndStatus(agent, AttendanceStatus.IN_PROGRESS)
                ));
    }

    /**
     * Atribui um atendimento a um atendente.
     */
    private Attendance assignToAgent(Attendance attendance, Agent agent) {
        attendance.setAgent(agent);
        attendance.setStatus(AttendanceStatus.IN_PROGRESS);
        attendance.setStartedAt(LocalDateTime.now());
        return attendanceRepository.save(attendance);
    }

    /**
     * Distribui o proximo atendimento da fila para um atendente que ficou livre.
     * Usado apenas como fallback quando SQS nao esta habilitado.
     */
    private void distributeNextInQueue(Agent agent) {
        TeamType teamType = agent.getTeam().getType();
        List<Subject> subjects = getSubjectsForTeam(teamType);

        for (Subject subject : subjects) {
            List<Attendance> waiting = attendanceRepository
                    .findBySubjectAndStatusOrderByCreatedAtAsc(subject, AttendanceStatus.WAITING);

            if (!waiting.isEmpty()) {
                Agent refreshedAgent = agentRepository.findById(agent.getId()).orElse(agent);
                long activeCount = attendanceRepository.countByAgentAndStatus(refreshedAgent, AttendanceStatus.IN_PROGRESS);
                if (activeCount < Agent.MAX_SIMULTANEOUS_ATTENDANCES) {
                    Attendance next = waiting.get(0);
                    assignToAgent(next, refreshedAgent);
                    log.info("Atendimento #{} da fila atribuido ao atendente {}",
                            next.getId(), refreshedAgent.getName());
                }
            }
        }
    }

    private List<Subject> getSubjectsForTeam(TeamType teamType) {
        return switch (teamType) {
            case CARTOES -> List.of(Subject.PROBLEMAS_CARTAO);
            case EMPRESTIMOS -> List.of(Subject.CONTRATACAO_EMPRESTIMO);
            case OUTROS -> List.of(Subject.OUTROS);
        };
    }

    // ==================== Agent Management ====================

    @Override
    @Transactional
    public AgentResponse createAgent(AgentRequest request) {
        Team team = teamRepository.findByType(request.getTeamType())
                .orElseThrow(() -> new ResourceNotFoundException("Time nao encontrado: " + request.getTeamType()));

        Agent agent = Agent.builder()
                .name(request.getName())
                .team(team)
                .build();

        agent = agentRepository.save(agent);

        // Ao adicionar um novo atendente, verifica se ha fila para distribuir (fallback sem SQS)
        if (sqsProducer.isEmpty()) {
            distributeNextInQueue(agent);
        }
        notifyDashboard();

        return toAgentResponse(agent);
    }

    @Override
    @Transactional
    public void deleteAgent(Long agentId) {
        Agent agent = agentRepository.findById(agentId)
                .orElseThrow(() -> new ResourceNotFoundException("Atendente nao encontrado: " + agentId));

        // Busca todos os atendimentos em andamento deste atendente
        List<Attendance> activeAttendances = attendanceRepository
                .findByAgentAndStatus(agent, AttendanceStatus.IN_PROGRESS);

        if (!activeAttendances.isEmpty()) {
            log.info("Atendente {} possui {} atendimento(s) em andamento. Iniciando reatribuicao...",
                    agent.getName(), activeAttendances.size());

            TeamType teamType = agent.getTeam().getType();
            int reassignedCount = 0;
            int queuedCount = 0;

            for (Attendance attendance : activeAttendances) {
                // Tenta encontrar outro atendente disponivel no mesmo time (excluindo o que sera deletado)
                Optional<Agent> availableAgent = findAvailableAgentExcluding(teamType, agentId);

                if (availableAgent.isPresent()) {
                    // Reatribui para outro atendente imediatamente
                    reassignAttendance(attendance, availableAgent.get());
                    reassignedCount++;
                    log.info("Atendimento #{} reatribuido do atendente {} para {}",
                            attendance.getId(), agent.getName(), availableAgent.get().getName());
                } else {
                    // Nenhum atendente disponivel - volta para a fila
                    returnAttendanceToQueue(attendance);
                    queuedCount++;
                    log.info("Atendimento #{} retornou para a fila - nenhum atendente disponivel",
                            attendance.getId());
                }
            }

            log.info("Reatribuicao concluida: {} atendimento(s) reatribuido(s), {} enviado(s) para fila",
                    reassignedCount, queuedCount);
        }

        // Remove o atendente
        agentRepository.delete(agent);
        log.info("Atendente {} (ID: {}) removido com sucesso", agent.getName(), agentId);

        notifyDashboard();
    }

    /**
     * Busca um atendente disponivel no time, excluindo um atendente especifico.
     * Usado na reatribuicao quando um atendente e removido.
     */
    private Optional<Agent> findAvailableAgentExcluding(TeamType teamType, Long excludedAgentId) {
        Team team = teamRepository.findByType(teamType)
                .orElseThrow(() -> new ResourceNotFoundException("Time nao encontrado: " + teamType));

        List<Agent> agents = agentRepository.findByTeamWithAttendances(team);

        return agents.stream()
                .filter(agent -> !agent.getId().equals(excludedAgentId)) // Exclui o atendente que sera removido
                .filter(agent -> {
                    long activeCount = attendanceRepository.countByAgentAndStatus(agent, AttendanceStatus.IN_PROGRESS);
                    return activeCount < Agent.MAX_SIMULTANEOUS_ATTENDANCES;
                })
                .min(Comparator.comparingLong(agent ->
                        attendanceRepository.countByAgentAndStatus(agent, AttendanceStatus.IN_PROGRESS)
                ));
    }

    /**
     * Reatribui um atendimento de um atendente para outro.
     */
    private void reassignAttendance(Attendance attendance, Agent newAgent) {
        attendance.setAgent(newAgent);
        attendanceRepository.save(attendance);
    }

    /**
     * Retorna um atendimento para a fila de espera.
     * Usado quando nao ha atendentes disponiveis para reatribuicao.
     */
    private void returnAttendanceToQueue(Attendance attendance) {
        attendance.setAgent(null);
        attendance.setStatus(AttendanceStatus.WAITING);
        attendance.setStartedAt(null); // Remove o inicio, pois voltou para fila
        attendanceRepository.save(attendance);

        // Se SQS estiver habilitado, envia para a fila
        if (sqsProducer.isPresent()) {
            sqsProducer.get().sendAttendanceToQueue(attendance);
            TeamType teamType = TeamType.fromSubject(attendance.getSubject());
            log.info("Atendimento #{} reenviado para SQS no grupo {}",
                    attendance.getId(), teamType.name());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<AgentResponse> listAgents() {
        return agentRepository.findAllWithAttendances().stream()
                .map(this::toAgentResponse)
                .collect(Collectors.toList());
    }

    // ==================== Attendance Queries ====================

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponse> listAttendances(AttendanceStatus status) {
        List<Attendance> attendances;
        if (status != null) {
            attendances = attendanceRepository.findByStatusWithDetails(status);
        } else {
            attendances = attendanceRepository.findAll();
        }
        return attendances.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponse> listAttendancesByAgent(Long agentId) {
        Agent agent = agentRepository.findById(agentId)
                .orElseThrow(() -> new ResourceNotFoundException("Atendente não encontrado: " + agentId));

        List<Attendance> attendances = attendanceRepository
                .findByAgentAndStatus(agent, AttendanceStatus.IN_PROGRESS);

        return attendances.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public AttendanceResponse getAttendance(Long id) {
        Attendance attendance = attendanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Atendimento não encontrado: " + id));
        return toResponse(attendance);
    }

    // ==================== Dashboard ====================

    @Override
    @Transactional(readOnly = true)
    public DashboardData getDashboardData() {
        List<Team> teams = teamRepository.findAll();

        List<TeamDashboard> teamDashboards = teams.stream().map(team -> {
            List<Agent> agents = agentRepository.findByTeamWithAttendances(team);
            List<Subject> subjects = getSubjectsForTeam(team.getType());

            long inProgress = subjects.stream()
                    .mapToLong(s -> attendanceRepository.countByStatusAndSubject(AttendanceStatus.IN_PROGRESS, s))
                    .sum();

            long waiting = subjects.stream()
                    .mapToLong(s -> attendanceRepository.countByStatusAndSubject(AttendanceStatus.WAITING, s))
                    .sum();

            List<AttendanceResponse> queuedAttendances = subjects.stream()
                    .flatMap(s -> attendanceRepository
                            .findBySubjectAndStatusOrderByCreatedAtAsc(s, AttendanceStatus.WAITING).stream())
                    .map(this::toResponse)
                    .collect(Collectors.toList());

            return TeamDashboard.builder()
                    .teamId(team.getId())
                    .teamName(team.getName())
                    .teamType(team.getType())
                    .totalAgents(agents.size())
                    .availableAgents((int) agents.stream().filter(Agent::isAvailable).count())
                    .attendancesInProgress(inProgress)
                    .attendancesWaiting(waiting)
                    .agents(agents.stream().map(this::toAgentResponse).collect(Collectors.toList()))
                    .queuedAttendances(queuedAttendances)
                    .build();
        }).collect(Collectors.toList());

        long totalInProgress = attendanceRepository.findByStatus(AttendanceStatus.IN_PROGRESS).size();
        long totalWaiting = attendanceRepository.findByStatus(AttendanceStatus.WAITING).size();
        long totalCompleted = attendanceRepository.findByStatus(AttendanceStatus.COMPLETED).size();

        return DashboardData.builder()
                .totalAttendancesInProgress(totalInProgress)
                .totalAttendancesWaiting(totalWaiting)
                .totalAttendancesCompleted(totalCompleted)
                .teams(teamDashboards)
                .build();
    }

    // ==================== WebSocket Notification ====================

    private void notifyDashboard() {
        try {
            DashboardData data = getDashboardData();
            messagingTemplate.convertAndSend("/topic/dashboard", data);
        } catch (Exception e) {
            log.warn("Erro ao notificar dashboard: {}", e.getMessage());
        }
    }

    // ==================== Mappers ====================

    private AttendanceResponse toResponse(Attendance attendance) {
        TeamType teamType = TeamType.fromSubject(attendance.getSubject());
        return AttendanceResponse.builder()
                .id(attendance.getId())
                .customerName(attendance.getCustomer().getName())
                .customerEmail(attendance.getCustomer().getEmail())
                .subject(attendance.getSubject())
                .status(attendance.getStatus())
                .agentName(attendance.getAgent() != null ? attendance.getAgent().getName() : null)
                .teamName(teamType.getDisplayName())
                .createdAt(attendance.getCreatedAt())
                .startedAt(attendance.getStartedAt())
                .completedAt(attendance.getCompletedAt())
                .build();
    }

    private AgentResponse toAgentResponse(Agent agent) {
        return AgentResponse.builder()
                .id(agent.getId())
                .name(agent.getName())
                .teamType(agent.getTeam().getType())
                .teamName(agent.getTeam().getName())
                .activeAttendances(agent.getActiveAttendanceCount())
                .available(agent.isAvailable())
                .build();
    }
}
