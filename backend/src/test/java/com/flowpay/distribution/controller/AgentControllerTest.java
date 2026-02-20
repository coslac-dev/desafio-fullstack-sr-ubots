
package com.flowpay.distribution.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.flowpay.distribution.dto.AgentRequest;
import com.flowpay.distribution.dto.AgentResponse;
import com.flowpay.distribution.enums.TeamType;
import com.flowpay.distribution.exception.ResourceNotFoundException;
import com.flowpay.distribution.service.IDistributionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "aws.sqs.enabled=false")
class AgentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private IDistributionService distributionService;

    @Test
    void shouldCreateAgent() throws Exception {
        AgentRequest request = AgentRequest.builder()
                .name("Maria Santos")
                .teamType(TeamType.CARTOES)
                .build();

        AgentResponse response = AgentResponse.builder()
                .id(1L)
                .name("Maria Santos")
                .teamType(TeamType.CARTOES)
                .teamName("Time Cartões")
                .activeAttendances(0)
                .available(true)
                .build();

        when(distributionService.createAgent(any(AgentRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/agents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Maria Santos"))
                .andExpect(jsonPath("$.teamType").value("CARTOES"))
                .andExpect(jsonPath("$.available").value(true));
    }

    @Test
    void shouldListAgents() throws Exception {
        List<AgentResponse> agents = Arrays.asList(
                AgentResponse.builder()
                        .id(1L)
                        .name("Ana Silva")
                        .teamType(TeamType.CARTOES)
                        .activeAttendances(2)
                        .available(true)
                        .build(),
                AgentResponse.builder()
                        .id(2L)
                        .name("Bruno Costa")
                        .teamType(TeamType.CARTOES)
                        .activeAttendances(3)
                        .available(false)
                        .build()
        );

        when(distributionService.listAgents()).thenReturn(agents);

        mockMvc.perform(get("/api/agents"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Ana Silva"))
                .andExpect(jsonPath("$[1].name").value("Bruno Costa"));
    }

    @Test
    void shouldDeleteAgent() throws Exception {
        doNothing().when(distributionService).deleteAgent(1L);

        mockMvc.perform(delete("/api/agents/1"))
                .andExpect(status().isNoContent());

        verify(distributionService, times(1)).deleteAgent(1L);
    }

    @Test
    void shouldReturn404WhenDeletingNonExistingAgent() throws Exception {
        doThrow(new ResourceNotFoundException("Atendente nao encontrado: 999"))
                .when(distributionService).deleteAgent(999L);

        mockMvc.perform(delete("/api/agents/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn400WhenCreatingAgentWithInvalidData() throws Exception {
        AgentRequest invalidRequest = AgentRequest.builder()
                .name("") // Nome vazio
                .teamType(TeamType.CARTOES)
                .build();

        mockMvc.perform(post("/api/agents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }
}
