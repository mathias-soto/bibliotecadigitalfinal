variable "aws_region" {
  description = "Región AWS simulada por LocalStack"
  type        = string
  default     = "us-east-1"
}

variable "localstack_endpoint" {
  description = "Endpoint de LocalStack. Usar http://localhost:4566 si Terraform corre en tu máquina (con el puerto publicado por docker-compose), o http://localstack:4566 si corre dentro de la misma red de Docker (por ejemplo, en el pipeline CI/CD)."
  type        = string
  default     = "http://localhost:4566"
}

variable "notificacion_service_url" {
  description = "URL interna de notificacion-service que invocará la función Lambda"
  type        = string
  default     = "http://notificacion-service:8086/api/notificaciones"
}
