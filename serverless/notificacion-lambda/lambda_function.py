"""
Función serverless (FaaS) - notificacion-lambda
------------------------------------------------
Se dispara automáticamente por un Event Source Mapping de SQS (cola
"biblioteca-recordatorios"). Por cada mensaje que llega a la cola:

  1. Lee el evento (JSON) publicado por prestamo-service cuando un
     préstamo queda VENCIDO (ver RecordatorioEventPublisher.java).
  2. Llama al endpoint REST de notificacion-service para dejar
     registrado (y opcionalmente enviar) el recordatorio.

Se ejecuta en LocalStack (emulación gratuita de AWS Lambda), por lo que
no requiere cuenta de AWS ni tarjeta de crédito. El mismo código correría
sin cambios en AWS Lambda real: solo cambiaría el runtime de despliegue.
"""
import json
import logging
import os
import urllib.request
import urllib.error

logger = logging.getLogger()
logger.setLevel(logging.INFO)

# URL interna de notificacion-service dentro de la red de docker-compose.
NOTIFICACION_URL = os.environ.get(
    "NOTIFICACION_URL", "http://notificacion-service:8086/api/notificaciones"
)


def _llamar_notificacion_service(payload: dict) -> dict:
    data = json.dumps(payload).encode("utf-8")
    req = urllib.request.Request(
        NOTIFICACION_URL,
        data=data,
        headers={"Content-Type": "application/json"},
        method="POST",
    )
    with urllib.request.urlopen(req, timeout=10) as resp:
        body = resp.read().decode("utf-8")
        logger.info("notificacion-service respondió %s: %s", resp.status, body)
        return {"status": resp.status, "body": body}


def handler(event, context):
    """Handler estándar de AWS Lambda para un trigger de SQS."""
    procesados = []
    errores = []

    for record in event.get("Records", []):
        try:
            body = json.loads(record["body"])
            logger.info("Procesando evento de recordatorio: %s", body)

            payload = {
                "idUsuario": body["idUsuario"],
                "email": body["email"],
                "tipo": body.get("tipo", "RECORDATORIO"),
                "asunto": body.get("asunto", "Préstamo vencido"),
                "mensaje": body["mensaje"],
            }
            resultado = _llamar_notificacion_service(payload)
            procesados.append({"messageId": record.get("messageId"), "resultado": resultado})
        except (urllib.error.URLError, KeyError, json.JSONDecodeError) as e:
            logger.error("Error procesando mensaje %s: %s", record.get("messageId"), e)
            errores.append({"messageId": record.get("messageId"), "error": str(e)})

    return {
        "statusCode": 200 if not errores else 207,
        "body": json.dumps({"procesados": procesados, "errores": errores}),
    }
