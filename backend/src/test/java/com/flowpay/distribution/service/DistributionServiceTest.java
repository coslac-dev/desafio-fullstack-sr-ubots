
package com.flowpay.distribution.service;

import com.flowpay.distribution.dto.AttendanceRequest;
import com.flowpay.distribution.dto.AttendanceResponse;
import com.flowpay.distribution.dto.DashboardData;
import com.flowpay.distribution.enums.AttendanceStatus;
import com.flowpay.distribution.enums.Subject;
import com.flowpay.distribution.exception.BusinessException;
import com.flowpay.distribution.exception.ResourceNotFoundException;
import com.flowpay.distribution.repository.AgentRepository;
import com.flowpay.distribution.repository.AttendanceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(properties = "aws.sqs.enabled=false")
class DistributionServiceTest {

    @Autowired
    private IDistributionService distributionService;

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private AgentRepository agentRepository;

    @BeforeEach
    void setUp() {
        attendanceRepository.deleteAll();
    }

    @Test
    void shouldAssignAttendanceToAvailableAgent() {
        AttendanceRequest request = AttendanceRequest.builder()
                .customerName("João Silva")
                .customerEmail("joao@email.com")
                .subject(Subject.PROBLEMAS_CARTAO)
                .build();

        AttendanceResponse response = distributionService.createAttendance(request);

        assertNotNull(response.getId());
        assertEquals(AttendanceStatus.IN_PROGRESS, response.getStatus());
        assertNotNull(response.getAgentName());
        assertEquals("Time Cartões", response.getTeamName());
    }

    @Test
    void shouldQueueWhenAllAgentsBusy() {
        // Contar quantos atendentes de cartões existem no momento
        long cartaoAgentsCount = agentRepository.findAll().stream()
                .filter(a -> a.getTeam().getType().toString().equals("CARTOES"))
                .count();

        int maxAttendances = (int) (cartaoAgentsCount * 3);

        // Criar atendimentos até lotar o time
        for (int i = 1; i <= maxAttendances; i++) {
            distributionService.createAttendance(AttendanceRequest.builder()
                    .customerName("Cliente Cartão " + i)
                    .customerEmail("cliente.cartao" + i + "@email.com")
                    .subject(Subject.PROBLEMAS_CARTAO)
                    .build());
        }

        // O próximo deve ficar na fila
        AttendanceResponse queued = distributionService.createAttendance(AttendanceRequest.builder()
                .customerName("Cliente Fila")
                .customerEmail("fila@email.com")
                .subject(Subject.PROBLEMAS_CARTAO)
                .build());

        assertEquals(AttendanceStatus.WAITING, queued.getStatus());
        assertNull(queued.getAgentName());
    }

    @Test
    void shouldDistributeFromQueueWhenAgentBecomesAvailable() {
        // Contar atendentes de empréstimos
        long emprestimosAgentsCount = agentRepository.findAll().stream()
                .filter(a -> a.getTeam().getType().toString().equals("EMPRESTIMOS"))
                .count();

        int maxAttendances = (int) (emprestimosAgentsCount * 3);

        // Criar atendimentos até lotar
        List<AttendanceResponse> responses = new java.util.ArrayList<>();
        for (int i = 1; i <= maxAttendances; i++) {
            responses.add(distributionService.createAttendance(AttendanceRequest.builder()
                    .customerName("Cliente Emp " + i)
                    .customerEmail("emp" + i + "@email.com")
                    .subject(Subject.CONTRATACAO_EMPRESTIMO)
                    .build()));
        }

        // Criar 1 na fila
        AttendanceResponse queued = distributionService.createAttendance(AttendanceRequest.builder()
                .customerName("Cliente Fila Emp")
                .customerEmail("fila.emp@email.com")
                .subject(Subject.CONTRATACAO_EMPRESTIMO)
                .build());
        assertEquals(AttendanceStatus.WAITING, queued.getStatus());

        // Finalizar um atendimento - deve distribuir o da fila
        AttendanceResponse firstCompleted = distributionService.completeAttendance(responses.get(0).getId());
        assertEquals(AttendanceStatus.COMPLETED, firstCompleted.getStatus());

        // Verificar que o da fila foi atribuído
        AttendanceResponse updated = distributionService.getAttendance(queued.getId());
        assertEquals(AttendanceStatus.IN_PROGRESS, updated.getStatus());
        assertNotNull(updated.getAgentName());
    }

    @Test
    void shouldRespectMaxSimultaneousAttendances() {
        // Contar atendentes de outros assuntos
        long outrosAgentsCount = agentRepository.findAll().stream()
                .filter(a -> a.getTeam().getType().toString().equals("OUTROS"))
                .count();

        int maxAttendances = (int) (outrosAgentsCount * 3);

        for (int i = 1; i <= maxAttendances; i++) {
            AttendanceResponse resp = distributionService.createAttendance(AttendanceRequest.builder()
                    .customerName("Cliente Outros " + i)
                    .customerEmail("outros" + i + "@email.com")
                    .subject(Subject.OUTROS)
                    .build());
            assertEquals(AttendanceStatus.IN_PROGRESS, resp.getStatus());
        }

        // O próximo deve ficar na fila
        AttendanceResponse overflow = distributionService.createAttendance(AttendanceRequest.builder()
                .customerName("Cliente Overflow")
                .customerEmail("overflow@email.com")
                .subject(Subject.OUTROS)
                .build());
        assertEquals(AttendanceStatus.WAITING, overflow.getStatus());
    }

    @Test
    void shouldReturnDashboardData() {
        DashboardData dashboard = distributionService.getDashboardData();

        assertNotNull(dashboard);
        assertEquals(3, dashboard.getTeams().size());
        assertTrue(dashboard.getTotalAttendancesInProgress() >= 0);
        assertTrue(dashboard.getTotalAttendancesWaiting() >= 0);
        assertTrue(dashboard.getTotalAttendancesCompleted() >= 0);
    }

    @Test
    void shouldRouteToCorrectTeam() {
        AttendanceResponse cartao = distributionService.createAttendance(AttendanceRequest.builder()
                .customerName("Test Cartão")
                .customerEmail("test.cartao@email.com")
                .subject(Subject.PROBLEMAS_CARTAO)
                .build());
        assertEquals("Time Cartões", cartao.getTeamName());

        AttendanceResponse emprestimo = distributionService.createAttendance(AttendanceRequest.builder()
                .customerName("Test Empréstimo")
                .customerEmail("test.emprestimo@email.com")
                .subject(Subject.CONTRATACAO_EMPRESTIMO)
                .build());
        assertEquals("Time Empréstimos", emprestimo.getTeamName());

        AttendanceResponse outros = distributionService.createAttendance(AttendanceRequest.builder()
                .customerName("Test Outros")
                .customerEmail("test.outros@email.com")
                .subject(Subject.OUTROS)
                .build());
        assertEquals("Time Outros Assuntos", outros.getTeamName());
    }

    @Test
    void shouldThrowExceptionWhenCompletingNonExistingAttendance() {
        assertThrows(ResourceNotFoundException.class, () -> {
            distributionService.completeAttendance(999L);
        });
    }

    @Test
    void shouldThrowExceptionWhenCompletingNotInProgressAttendance() {
        AttendanceResponse response = distributionService.createAttendance(AttendanceRequest.builder()
                .customerName("Test")
                .customerEmail("test@email.com")
                .subject(Subject.PROBLEMAS_CARTAO)
                .build());

        // Finaliza o atendimento
        distributionService.completeAttendance(response.getId());

        // Tenta finalizar novamente (deve lançar exceção)
        assertThrows(BusinessException.class, () -> {
            distributionService.completeAttendance(response.getId());
        });
    }

    @Test
    void shouldHandleQueueOrderCorrectly() {
        // Contar atendentes de cartões
        long cartaoAgentsCount = agentRepository.findAll().stream()
                .filter(a -> a.getTeam().getType().toString().equals("CARTOES"))
                .count();

        int maxAttendances = (int) (cartaoAgentsCount * 3);

        // Encher o time de Cartões
        for (int i = 1; i <= maxAttendances; i++) {
            distributionService.createAttendance(AttendanceRequest.builder()
                    .customerName("C" + i)
                    .customerEmail("c" + i + "@email.com")
                    .subject(Subject.PROBLEMAS_CARTAO)
                    .build());
        }

        // Adicionar 2 na fila
        AttendanceResponse firstInQueue = distributionService.createAttendance(AttendanceRequest.builder()
                .customerName("Fila 1")
                .customerEmail("f1@email.com")
                .subject(Subject.PROBLEMAS_CARTAO)
                .build());

        AttendanceResponse secondInQueue = distributionService.createAttendance(AttendanceRequest.builder()
                .customerName("Fila 2")
                .customerEmail("f2@email.com")
                .subject(Subject.PROBLEMAS_CARTAO)
                .build());

        assertEquals(AttendanceStatus.WAITING, firstInQueue.getStatus());
        assertEquals(AttendanceStatus.WAITING, secondInQueue.getStatus());

        // Finalizar um atendimento para liberar espaço
        List<AttendanceResponse> active = attendanceRepository.findByStatus(AttendanceStatus.IN_PROGRESS)
                .stream()
                .filter(a -> a.getSubject() == Subject.PROBLEMAS_CARTAO)
                .map(a -> {
                    AttendanceResponse r = new AttendanceResponse();
                    r.setId(a.getId());
                    return r;
                })
                .toList();

        distributionService.completeAttendance(active.get(0).getId());

        // O primeiro da fila deve ter sido atribuído
        AttendanceResponse updatedFirst = distributionService.getAttendance(firstInQueue.getId());
        AttendanceResponse updatedSecond = distributionService.getAttendance(secondInQueue.getId());

        assertEquals(AttendanceStatus.IN_PROGRESS, updatedFirst.getStatus());
        assertEquals(AttendanceStatus.WAITING, updatedSecond.getStatus());
    }
}
