output "queue_url" {
  value       = aws_sqs_queue.recordatorios.id
  description = "URL de la cola SQS (usar como SQS_QUEUE_URL en prestamo-service)"
}

output "queue_arn" {
  value = aws_sqs_queue.recordatorios.arn
}

output "lambda_function_name" {
  value = aws_lambda_function.notificacion_lambda.function_name
}

output "lambda_arn" {
  value = aws_lambda_function.notificacion_lambda.arn
}
