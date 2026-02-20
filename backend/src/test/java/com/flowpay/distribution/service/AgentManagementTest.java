package com.flowpay.distribution.service;

import com.flowpay.distribution.dto.AgentRequest;
import com.flowpay.distribution.dto.AgentResponse;
import com.flowpay.distribution.dto.AttendanceRequest;
import com.flowpay.distribution.dto.AttendanceResponse;
import com.flowpay.distribution.enums.AttendanceStatus;
import com.flowpay.distribution.enums.Subject;
import com.flowpay.distribution.enums.TeamType;
import com.flowpay.distribution.exception.ResourceNotFoundException;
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
class AgentManagementTest {

    @Autowired
    private IDistributionService distributionService;

    @Autowired
    private AttendanceRepository attendanceRepository;

    @BeforeEach
    void setUp() {
        attendanceRepository.deleteAll();
    }

    @Test
    void shouldCreateAgent() {
        AgentRequest request = AgentRequest.builder()
                .name("Novo Atendente")
                .teamType(TeamType.CARTOES)
                .build();

        AgentResponse response = distributionService.createAgent(request);

        assertNotNull(response.getId());
        assertEquals("Novo Atendente", response.getName());
        assertEquals(TeamType.CARTOES, response.getTeamType());
        assertTrue(response.isAvailable());
        assertEquals(0, response.getActiveAttendances());
    }

    @Test
    void shouldListAllAgents() {
        List<AgentResponse> agents = distributionService.listAgents();

        assertNotNull(agents);
        assertTrue(agents.size() >= 7); // 7 atendentes inicializados no DataInitializer
    }

    @Test
    void shouldDeleteAgentWithoutAttendances() {
        AgentRequest request = AgentRequest.builder()
                .name("Atendente Teste Delete")
                .teamType(TeamType.OUTROS)
                .build();

        AgentResponse created = distributionService.createAgent(request);
        Long agentId = created.getId();

        distributionService.deleteAgent(agentId);

        assertThrows(ResourceNotFoundException.class, () -> {
            // Tentar listar atendimentos de um atendente deletado deve falhar
            distributionService.listAttendancesByAgent(agentId);
        });
    }

    @Test
    void shouldReassignAttendancesWhenDeletingAgent() {
        // Criar alguns atendimentos para um atendente específico
        List<AgentResponse> agents = distributionService.listAgents();
        AgentResponse targetAgent = agents.stream()
                .filter(a -> a.getTeamType() == TeamType.OUTROS && a.getActiveAttendances() == 0)
                .findFirst()
                .orElseThrow();

        // Criar atendimentos para este atendente
        AttendanceResponse att1 = distributionService.createAttendance(AttendanceRequest.builder()
                .customerName("Cliente 1")
                .customerEmail("c1@email.com")
                .subject(Subject.OUTROS)
                .build());

        AttendanceResponse att2 = distributionService.createAttendance(AttendanceRequest.builder()
                .customerName("Cliente 2")
                .customerEmail("c2@email.com")
                .subject(Subject.OUTROS)
                .build());

        // Verificar que foram atribuídos
        assertEquals(AttendanceStatus.IN_PROGRESS, att1.getStatus());
        assertEquals(AttendanceStatus.IN_PROGRESS, att2.getStatus());

        // Deletar o atendente (deve reatribuir ou enfileirar os atendimentos)
        distributionService.deleteAgent(targetAgent.getId());

        // Verificar que os atendimentos ainda existem
        AttendanceResponse updatedAtt1 = distributionService.getAttendance(att1.getId());
        AttendanceResponse updatedAtt2 = distributionService.getAttendance(att2.getId());

        assertNotNull(updatedAtt1);
        assertNotNull(updatedAtt2);
        // Podem estar IN_PROGRESS (reatribuídos) ou WAITING (na fila)
        assertTrue(
                updatedAtt1.getStatus() == AttendanceStatus.IN_PROGRESS ||
                        updatedAtt1.getStatus() == AttendanceStatus.WAITING
        );
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistingAgent() {
        assertThrows(ResourceNotFoundException.class, () -> {
            distributionService.deleteAgent(99999L);
        });
    }

    @Test
    void shouldListAttendancesByAgent() {
        // Criar atendimento
        AttendanceResponse attendance = distributionService.createAttendance(AttendanceRequest.builder()
                .customerName("Test Cliente")
                .customerEmail("test@email.com")
                .subject(Subject.PROBLEMAS_CARTAO)
                .build());

        // Se foi atribuído, buscar atendimentos deste atendente
        if (attendance.getStatus() == AttendanceStatus.IN_PROGRESS) {
            List<AgentResponse> agents = distributionService.listAgents();
            AgentResponse agentWithAttendance = agents.stream()
                    .filter(a -> a.getActiveAttendances() > 0)
                    .findFirst()
                    .orElse(null);

            if (agentWithAttendance != null) {
                List<AttendanceResponse> agentAttendances =
                        distributionService.listAttendancesByAgent(agentWithAttendance.getId());

                assertNotNull(agentAttendances);
                assertTrue(agentAttendances.size() > 0);
            }
        }
    }

    @Test
    void shouldReturnEmptyListWhenAgentHasNoAttendances() {
        List<AgentResponse> agents = distributionService.listAgents();
        AgentResponse idleAgent = agents.stream()
                .filter(a -> a.getActiveAttendances() == 0)
                .findFirst()
                .orElseThrow();

        List<AttendanceResponse> attendances =
                distributionService.listAttendancesByAgent(idleAgent.getId());

        assertNotNull(attendances);
        assertEquals(0, attendances.size());
    }

    @Test
    void shouldThrowExceptionWhenListingAttendancesOfNonExistingAgent() {
        assertThrows(ResourceNotFoundException.class, () -> {
            distributionService.listAttendancesByAgent(99999L);
        });
    }
}
