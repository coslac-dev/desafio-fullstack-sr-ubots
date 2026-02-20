package com.flowpay.distribution.messaging.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.flowpay.distribution.dto.AttendanceMessage;
import com.flowpay.distribution.messaging.IQueueConsumer;
import com.flowpay.distribution.service.IDistributionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.*;

import java.util.List;

@Service
@ConditionalOnProperty(name = "aws.sqs.enabled", havingValue = "true")
@RequiredArgsConstructor
@Slf4j
public class SqsConsumer implements IQueueConsumer {

    private final SqsClient sqsClient;
    private final String attendanceQueueUrl;
    private final ObjectMapper objectMapper;
    private final IDistributionService distributionService;

    @Override
    @Scheduled(fixedDelay = 2000)
    public void pollQueue() {
        try {
            ReceiveMessageResponse response = sqsClient.receiveMessage(
                    ReceiveMessageRequest.builder()
                            .queueUrl(attendanceQueueUrl)
                            .maxNumberOfMessages(10)
                            .waitTimeSeconds(1)
                            .build());

            List<Message> messages = response.messages();
            if (messages.isEmpty()) {
                return;
            }

            log.debug("SQS << {} mensagem(ns) recebida(s) da fila", messages.size());

            for (Message message : messages) {
                processMessage(message);
            }
        } catch (Exception e) {
            log.warn("Erro ao consumir mensagens SQS: {}", e.getMessage());
        }
    }

    private void processMessage(Message message) {
        try {
            AttendanceMessage attendanceMsg = objectMapper.readValue(
                    message.body(), AttendanceMessage.class);

            boolean assigned = distributionService.tryAssignFromQueue(attendanceMsg.getAttendanceId());

            if (assigned) {
                sqsClient.deleteMessage(DeleteMessageRequest.builder()
                        .queueUrl(attendanceQueueUrl)
                        .receiptHandle(message.receiptHandle())
                        .build());
                log.info("SQS << Atendimento #{} distribuido com sucesso | MessageGroupId: {}",
                        attendanceMsg.getAttendanceId(), attendanceMsg.getTeamType());
            } else {
                log.debug("SQS -- Atendimento #{} sem atendente disponivel, aguardando proximo ciclo",
                        attendanceMsg.getAttendanceId());
            }
        } catch (Exception e) {
            log.error("Erro ao processar mensagem SQS: {}", e.getMessage(), e);
        }
    }
}
