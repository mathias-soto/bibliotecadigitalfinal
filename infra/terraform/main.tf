terraform {
  required_version = ">= 1.5.0"
  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 5.0"
    }
    archive = {
      source  = "hashicorp/archive"
      version = "~> 2.4"
    }
  }
}

# Provider apuntando a LocalStack: emula los servicios de AWS en Docker,
# de forma 100% gratuita y sin necesidad de cuenta ni tarjeta de crédito.
provider "aws" {
  region                      = var.aws_region
  access_key                  = "test"
  secret_key                  = "test"
  skip_credentials_validation = true
  skip_metadata_api_check     = true
  skip_requesting_account_id  = true
  s3_use_path_style           = true

  endpoints {
    sqs    = var.localstack_endpoint
    lambda = var.localstack_endpoint
    iam    = var.localstack_endpoint
    sts    = var.localstack_endpoint
  }
}

# ---------------------------------------------------------------------------
# Cola SQS: recibe eventos de "préstamo vencido" publicados por prestamo-service
# ---------------------------------------------------------------------------
resource "aws_sqs_queue" "recordatorios" {
  name                       = "biblioteca-recordatorios"
  visibility_timeout_seconds = 30
  message_retention_seconds  = 86400
}

# ---------------------------------------------------------------------------
# Rol de ejecución de la función Lambda (requerido por la API aunque
# LocalStack Community no valida permisos IAM en profundidad)
# ---------------------------------------------------------------------------
resource "aws_iam_role" "lambda_exec" {
  name = "notificacion-lambda-role"

  assume_role_policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Action    = "sts:AssumeRole"
      Effect    = "Allow"
      Principal = { Service = "lambda.amazonaws.com" }
    }]
  })
}

# ---------------------------------------------------------------------------
# Empaquetado automático del código fuente de la función serverless
# ---------------------------------------------------------------------------
data "archive_file" "lambda_zip" {
  type        = "zip"
  source_file = "${path.module}/../../serverless/notificacion-lambda/lambda_function.py"
  output_path = "${path.module}/build/notificacion-lambda.zip"
}

# ---------------------------------------------------------------------------
# Función serverless (FaaS)
# ---------------------------------------------------------------------------
resource "aws_lambda_function" "notificacion_lambda" {
  function_name    = "notificacion-lambda"
  filename         = data.archive_file.lambda_zip.output_path
  source_code_hash = data.archive_file.lambda_zip.output_base64sha256
  handler          = "lambda_function.handler"
  runtime          = "python3.12"
  role             = aws_iam_role.lambda_exec.arn
  timeout          = 15

  environment {
    variables = {
      NOTIFICACION_URL = var.notificacion_service_url
    }
  }
}

# ---------------------------------------------------------------------------
# Conecta la cola SQS con la función Lambda (trigger asíncrono)
# ---------------------------------------------------------------------------
resource "aws_lambda_event_source_mapping" "sqs_trigger" {
  event_source_arn = aws_sqs_queue.recordatorios.arn
  function_name    = aws_lambda_function.notificacion_lambda.arn
  batch_size       = 5
  enabled          = true
}
