package com.flowpay.distribution.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.*;

import java.net.URI;
import java.util.Map;

@Configuration
@ConditionalOnProperty(name = "aws.sqs.enabled", havingValue = "true")
@Slf4j
public class SqsConfig {

    @Value("${aws.sqs.endpoint:}")
    private String sqsEndpoint;

    @Value("${aws.sqs.region:us-east-1}")
    private String region;

    @Value("${aws.sqs.queue-name:flowpay-attendances.fifo}")
    private String queueName;

    @Value("${aws.sqs.access-key-id:}")
    private String accessKeyId;

    @Value("${aws.sqs.secret-access-key:}")
    private String secretAccessKey;

    @Bean
    public SqsClient sqsClient() {
        var builder = SqsClient.builder()
                .region(Region.of(region));

        // LocalStack (desenvolvimento)
        if (sqsEndpoint != null && !sqsEndpoint.isEmpty()) {
            log.info("Configurando SQS para LocalStack: {}", sqsEndpoint);
            builder.endpointOverride(URI.create(sqsEndpoint))
                    .credentialsProvider(StaticCredentialsProvider.create(
                            AwsBasicCredentials.create(accessKeyId, secretAccessKey)));
        }
        // AWS Real (produção)
        else {
            log.info("Configurando SQS para AWS Real na região: {}", region);

            // Se tem credenciais explícitas, usa elas
            if (accessKeyId != null && !accessKeyId.isEmpty()) {
                log.info("Usando credenciais AWS explícitas");
                builder.credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(accessKeyId, secretAccessKey)));
            }
            // Senão, usa o DefaultCredentialsProvider (IAM Roles, perfil ~/.aws/credentials, etc)
            else {
                log.info("Usando DefaultCredentialsProvider (IAM Role/Profile)");
                builder.credentialsProvider(DefaultCredentialsProvider.create());
            }
        }

        return builder.build();
    }

    @Bean
    public String attendanceQueueUrl(SqsClient sqsClient) {
        try {
            // PRIMEIRO: Tenta obter a fila existente
            String queueUrl = sqsClient.getQueueUrl(GetQueueUrlRequest.builder()
                    .queueName(queueName)
                    .build()).queueUrl();

            log.info("Fila SQS FIFO existente encontrada: {}", queueUrl);
            return queueUrl;

        } catch (QueueDoesNotExistException e) {
            // SEGUNDO: Se não existir, tenta criar (apenas em LocalStack)
            if (sqsEndpoint != null && !sqsEndpoint.isEmpty()) {
                log.warn("Fila '{}' não encontrada no LocalStack. Tentando criar...", queueName);

                try {
                    CreateQueueResponse response = sqsClient.createQueue(CreateQueueRequest.builder()
                            .queueName(queueName)
                            .attributes(Map.of(
                                    QueueAttributeName.FIFO_QUEUE, "true",
                                    QueueAttributeName.CONTENT_BASED_DEDUPLICATION, "false",
                                    QueueAttributeName.VISIBILITY_TIMEOUT, "10"
                            ))
                            .build());

                    log.info("Fila SQS FIFO criada no LocalStack: {}", response.queueUrl());
                    return response.queueUrl();

                } catch (QueueNameExistsException ex) {
                    String queueUrl = sqsClient.getQueueUrl(GetQueueUrlRequest.builder()
                            .queueName(queueName)
                            .build()).queueUrl();

                    log.info("Fila SQS FIFO obtida após criação concorrente: {}", queueUrl);
                    return queueUrl;
                }
            } else {
                // Em produção, a fila deve existir previamente
                log.error("Fila SQS '{}' não existe na AWS. Crie a fila manualmente no console AWS.", queueName);
                throw new RuntimeException("Fila SQS não encontrada na AWS: " + queueName);
            }
        } catch (Exception e) {
            log.error("Erro ao obter/criar fila SQS FIFO '{}': {}", queueName, e.getMessage());
            throw new RuntimeException("Falha ao configurar fila SQS: " + e.getMessage(), e);
        }
    }
}
