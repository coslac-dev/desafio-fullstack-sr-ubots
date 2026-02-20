package com.flowpay.distribution.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.flowpay.distribution.dto.AttendanceRequest;
import com.flowpay.distribution.dto.AttendanceResponse;
import com.flowpay.distribution.enums.AttendanceStatus;
import com.flowpay.distribution.enums.Subject;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "aws.sqs.enabled=false")
class AttendanceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private IDistributionService distributionService;

    @Test
    void shouldCreateAttendance() throws Exception {
        AttendanceRequest request = AttendanceRequest.builder()
                .customerName("João Silva")
                .customerEmail("joao@email.com")
                .subject(Subject.PROBLEMAS_CARTAO)
                .build();

        AttendanceResponse response = AttendanceResponse.builder()
                .id(1L)
                .customerName("João Silva")
                .status(AttendanceStatus.IN_PROGRESS)
                .teamName("Time Cartões")
                .build();

        when(distributionService.createAttendance(any(AttendanceRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/attendances")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
    }

    @Test
    void shouldCompleteAttendance() throws Exception {
        AttendanceResponse response = AttendanceResponse.builder()
                .id(1L)
                .status(AttendanceStatus.COMPLETED)
                .build();

        when(distributionService.completeAttendance(1L)).thenReturn(response);

        mockMvc.perform(patch("/api/attendances/1/complete"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    @Test
    void shouldReturn404WhenAttendanceNotFound() throws Exception {
        when(distributionService.completeAttendance(999L))
                .thenThrow(new ResourceNotFoundException("Atendimento nao encontrado: 999"));

        mockMvc.perform(patch("/api/attendances/999/complete"))
                .andExpect(status().isNotFound());
    }
}
