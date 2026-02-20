package com.flowpay.distribution.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Payload da mensagem SQS para distribuicao de atendimentos.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceMessage {
    private Long attendanceId;
    private String subject;
    private String teamType;
}
