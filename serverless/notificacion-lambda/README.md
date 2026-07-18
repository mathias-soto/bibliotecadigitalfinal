# notificacion-lambda (función serverless / FaaS)

Función Python desplegada como AWS Lambda emulada con **LocalStack** (sin costo,
sin cuenta de AWS, sin tarjeta de crédito).

## Qué hace

Se suscribe a la cola SQS `biblioteca-recordatorios`. Cuando `prestamo-service`
detecta un préstamo vencido (`POST /api/prestamos/procesar-vencidos`), publica un
mensaje en la cola. Esta función lo consume automáticamente (event source mapping)
y llama a `notificacion-service` (`POST /api/notificaciones`) para dejar
registrado el recordatorio, incluso si `notificacion-service` estuviera caído en
el instante exacto del evento (la cola reintenta la entrega).

## Despliegue

El despliegue normal es **automático**: al ejecutar `docker compose up`, o al
correr `terraform apply` en `infra/terraform`, esta función se empaqueta y se
crea en LocalStack junto con la cola y el event source mapping. Ver
`infra/terraform/README.md`.

### Despliegue / prueba manual (opcional, sin Terraform)

Requiere la CLI `awslocal` (`pip install awscli-local`) y LocalStack corriendo
(`docker compose up localstack`):

```bash
cd serverless/notificacion-lambda
zip lambda.zip lambda_function.py

awslocal iam create-role --role-name lambda-role \
  --assume-role-policy-document '{"Version":"2012-10-17","Statement":[{"Effect":"Allow","Principal":{"Service":"lambda.amazonaws.com"},"Action":"sts:AssumeRole"}]}'

awslocal lambda create-function \
  --function-name notificacion-lambda \
  --runtime python3.12 \
  --handler lambda_function.handler \
  --zip-file fileb://lambda.zip \
  --role arn:aws:iam::000000000000:role/lambda-role \
  --environment "Variables={NOTIFICACION_URL=http://notificacion-service:8086/api/notificaciones}"

awslocal sqs create-queue --queue-name biblioteca-recordatorios

QUEUE_ARN=$(awslocal sqs get-queue-attributes \
  --queue-url http://localhost:4566/000000000000/biblioteca-recordatorios \
  --attribute-names QueueArn --query "Attributes.QueueArn" --output text)

awslocal lambda create-event-source-mapping \
  --function-name notificacion-lambda \
  --event-source-arn "$QUEUE_ARN" \
  --batch-size 5
```

### Invocación directa de prueba (sin pasar por la cola)

```bash
awslocal lambda invoke \
  --function-name notificacion-lambda \
  --payload fileb://test_event.json \
  respuesta.json
cat respuesta.json
```

## Por qué esto cuenta como "serverless" (IE10 / IE13)

- No hay servidor propio corriendo el código: LocalStack lo ejecuta bajo demanda,
  igual que Lambda real, cuando llega un mensaje a la cola.
- Escala automáticamente según el volumen de mensajes (comportamiento FaaS).
- El mismo `lambda_function.py` se puede subir sin cambios a AWS Lambda real si
  en el futuro se cuenta con una cuenta de AWS.
