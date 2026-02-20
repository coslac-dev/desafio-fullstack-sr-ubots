package com.flowpay.distribution.messaging.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.flowpay.distribution.dto.AttendanceMessage;
import com.flowpay.distribution.enums.TeamType;
import com.flowpay.distribution.messaging.IQueueProducer;
import com.flowpay.distribution.model.Attendance;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

@Service
@ConditionalOnProperty(name = "aws.sqs.enabled", havingValue = "true")
@RequiredArgsConstructor
@Slf4j
public class SqsProducer implements IQueueProducer {

    private final SqsClient sqsClient;
    private final String attendanceQueueUrl;
    private final ObjectMapper objectMapper;

    @Override
    public void sendAttendanceToQueue(Attendance attendance) {
        try {
            TeamType teamType = TeamType.fromSubject(attendance.getSubject());

            AttendanceMessage message = AttendanceMessage.builder()
                    .attendanceId(attendance.getId())
                    .subject(attendance.getSubject().name())
                    .teamType(teamType.name())
                    .build();

            String messageBody = objectMapper.writeValueAsString(message);

            sqsClient.sendMessage(SendMessageRequest.builder()
                    .queueUrl(attendanceQueueUrl)
                    .messageBody(messageBody)
                    .messageGroupId(teamType.name())
                    .messageDeduplicationId("attendance-" + attendance.getId())
                    .build());

            log.info("SQS >> Atendimento #{} enviado para fila | MessageGroupId: {} (equivalente a SessionId)",
                    attendance.getId(), teamType.name());
        } catch (Exception e) {
            log.error("Erro ao enviar mensagem SQS para atendimento #{}: {}",
                    attendance.getId(), e.getMessage(), e);
        }
    }
}
