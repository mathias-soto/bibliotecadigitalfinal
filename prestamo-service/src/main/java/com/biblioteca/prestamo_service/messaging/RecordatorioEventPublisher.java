package com.biblioteca.prestamo_service.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

import java.util.Map;

/**
 * Publica eventos de "préstamo vencido" en una cola SQS (LocalStack).
 * Un consumidor asíncrono (función serverless Lambda, ver /serverless/notificacion-lambda)
 * procesa el mensaje y llama a notificacion-service para dejar el recordatorio registrado,
 * incluso si notificacion-service estuviera caído en el momento del evento (reintento vía cola).
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class RecordatorioEventPublisher {

    private final SqsClient sqsClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${aws.sqs.queueUrl:http://localhost:4566/000000000000/biblioteca-recordatorios}")
    private String queueUrl;

    public void publicarRecordatorioVencido(Long idUsuario, String email, String tituloLibro, int diasAtraso, java.math.BigDecimal multa) {
        try {
            Map<String, Object> evento = Map.of(
                    "idUsuario", idUsuario,
                    "email", email,
                    "tipo", "RECORDATORIO",
                    "asunto", "Préstamo vencido",
                    "mensaje", "El libro '" + tituloLibro + "' está vencido con " + diasAtraso + " día(s) de atraso. Multa actual: $" + multa,
                    "origen", "prestamo-service:procesar-vencidos"
            );
            String body = objectMapper.writeValueAsString(evento);
            sqsClient.sendMessage(SendMessageRequest.builder()
                    .queueUrl(queueUrl)
                    .messageBody(body)
                    .build());
            log.info("Evento de recordatorio publicado en la cola SQS para usuario {}", idUsuario);
        } catch (Exception e) {
            // No se debe interrumpir el proceso batch de vencidos por un problema con la cola.
            log.warn("No se pudo publicar el evento en la cola SQS: {}", e.getMessage());
        }
    }
}
