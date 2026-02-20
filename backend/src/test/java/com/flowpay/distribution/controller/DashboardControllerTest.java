package com.flowpay.distribution.controller;

import com.flowpay.distribution.dto.DashboardData;
import com.flowpay.distribution.dto.TeamDashboard;
import com.flowpay.distribution.enums.TeamType;
import com.flowpay.distribution.service.IDistributionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "aws.sqs.enabled=false")
class DashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IDistributionService distributionService;

    @Test
    void shouldGetDashboardData() throws Exception {
        List<TeamDashboard> teams = Arrays.asList(
                TeamDashboard.builder()
                        .teamId(1L)
                        .teamName("Time Cartões")
                        .teamType(TeamType.CARTOES)
                        .totalAgents(3)
                        .availableAgents(2)
                        .attendancesInProgress(5)
                        .attendancesWaiting(2)
                        .agents(Collections.emptyList())
                        .queuedAttendances(Collections.emptyList())
                        .build(),
                TeamDashboard.builder()
                        .teamId(2L)
                        .teamName("Time Empréstimos")
                        .teamType(TeamType.EMPRESTIMOS)
                        .totalAgents(2)
                        .availableAgents(1)
                        .attendancesInProgress(3)
                        .attendancesWaiting(0)
                        .agents(Collections.emptyList())
                        .queuedAttendances(Collections.emptyList())
                        .build()
        );

        DashboardData dashboardData = DashboardData.builder()
                .totalAttendancesInProgress(8)
                .totalAttendancesWaiting(2)
                .totalAttendancesCompleted(10)
                .teams(teams)
                .build();

        when(distributionService.getDashboardData()).thenReturn(dashboardData);

        mockMvc.perform(get("/api/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalAttendancesInProgress").value(8))
                .andExpect(jsonPath("$.totalAttendancesWaiting").value(2))
                .andExpect(jsonPath("$.totalAttendancesCompleted").value(10))
                .andExpect(jsonPath("$.teams").isArray())
                .andExpect(jsonPath("$.teams.length()").value(2))
                .andExpect(jsonPath("$.teams[0].teamName").value("Time Cartões"))
                .andExpect(jsonPath("$.teams[0].totalAgents").value(3))
                .andExpect(jsonPath("$.teams[1].teamName").value("Time Empréstimos"))
                .andExpect(jsonPath("$.teams[1].totalAgents").value(2));
    }

    @Test
    void shouldReturnEmptyTeamsWhenNoData() throws Exception {
        DashboardData dashboardData = DashboardData.builder()
                .totalAttendancesInProgress(0)
                .totalAttendancesWaiting(0)
                .totalAttendancesCompleted(0)
                .teams(Collections.emptyList())
                .build();

        when(distributionService.getDashboardData()).thenReturn(dashboardData);

        mockMvc.perform(get("/api/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalAttendancesInProgress").value(0))
                .andExpect(jsonPath("$.teams").isArray())
                .andExpect(jsonPath("$.teams.length()").value(0));
    }
}
