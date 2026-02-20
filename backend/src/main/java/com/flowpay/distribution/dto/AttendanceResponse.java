package com.flowpay.distribution.dto;

import com.flowpay.distribution.enums.AttendanceStatus;
import com.flowpay.distribution.enums.Subject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendanceResponse {
    private Long id;
    private String customerName;
    private String customerEmail;
    private Subject subject;
    private AttendanceStatus status;
    private String agentName;
    private String teamName;
    private LocalDateTime createdAt;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
}
