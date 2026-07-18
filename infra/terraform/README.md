# Infraestructura como código (Terraform + LocalStack)

Este módulo provisiona, con Terraform, los recursos "cloud" que usa el sistema:

- Una cola **SQS** (`biblioteca-recordatorios`).
- Un rol **IAM** de ejecución para la función serverless.
- La función **Lambda** `notificacion-lambda` (empaquetada automáticamente desde
  `serverless/notificacion-lambda/lambda_function.py`).
- El **event source mapping** que conecta la cola con la función (para que se
  dispare automáticamente al llegar un mensaje).

Todo corre contra **LocalStack**, que emula estos servicios de AWS en un
contenedor Docker local. No se necesita cuenta de AWS, tarjeta de crédito ni
gasto alguno — ideal para el contexto de la evaluación.

## Requisitos

- Terraform >= 1.5 (`brew install terraform` / `choco install terraform` / [terraform.io](https://developer.hashicorp.com/terraform/install))
- LocalStack corriendo: `docker compose up -d localstack` (puerto 4566 publicado)

## Uso

```bash
cd infra/terraform
terraform init
terraform plan
terraform apply -auto-approve
```

Al terminar, Terraform muestra la URL de la cola y el ARN de la función. Para
revisar lo creado:

```bash
awslocal sqs list-queues
awslocal lambda list-functions
awslocal lambda list-event-source-mappings
```

## Destruir los recursos

```bash
terraform destroy -auto-approve
```

## Nota sobre el endpoint

Por defecto se asume que Terraform corre en tu máquina (`localhost:4566`, el
puerto que `docker-compose.yml` publica hacia afuera). Si lo ejecutas dentro de
otro contenedor de la misma red de Docker (como hace el pipeline de CI/CD),
sobreescribe la variable:

```bash
terraform apply -var="localstack_endpoint=http://localstack:4566" -auto-approve
```
