# Biblioteca — Arquitectura de microservicios

Plataforma de biblioteca construida con arquitectura de microservicios.

## Componentes

| Componente | Puerto | Función |
|---|---:|---|
| API Gateway | 8080 | Entrada única y validación JWT |
| Eureka Server | 8761 | Registro y descubrimiento de servicios |
| Auth Service | 8081 | Login, registro y emisión de JWT |
| Usuario Service | 8082 | Perfiles, roles y permisos |
| Libro Service | 8083 | Libros, autores, categorías y disponibilidad |
| Préstamo Service | 8084 | Préstamos, devoluciones, historial y multas |
| Reserva Service | 8085 | Reservar/cancelar libros y consultar disponibilidad |
| Notificación Service | 8086 | Emails, avisos, alertas y recordatorios |

## Estados principales

- Libro: `DISPONIBLE`, `RESERVADO`, `PRESTADO`.
- Reserva: `ACTIVA`, `CANCELADA`, `COMPLETADA`, `VENCIDA`.
- Préstamo: `ACTIVO`, `DEVUELTO`, `VENCIDO`.
- Roles: `ADMIN`, `BIBLIOTECARIO`, `USUARIO`.

## Inicio rápido con Docker

```bash
docker compose up --build
```

Eureka: `http://localhost:8761`

Todas las solicitudes de negocio pueden entrar por `http://localhost:8080`. Primero registra o inicia sesión y luego envía el token como:

```text
Authorization: Bearer TU_TOKEN
```

## Orden manual de ejecución

1. MySQL.
2. `eureka-server`.
3. `auth-service`, `usuario-service`, `libro-service`, `notificacion-service`.
4. `reserva-service` y `prestamo-service`.
5. `api-gateway`.

Cada servicio usa por defecto MySQL con usuario `root`, contraseña `root` y crea su propia base de datos automáticamente.

## Swagger

- Auth: `http://localhost:8081/swagger-ui.html`
- Usuarios: `http://localhost:8082/swagger-ui.html`
- Libros: `http://localhost:8083/swagger-ui.html`
- Préstamos: `http://localhost:8084/swagger-ui.html`
- Reservas: `http://localhost:8085/swagger-ui.html`
- Notificaciones: `http://localhost:8086/swagger-ui.html`

## Flujo de biblioteca

1. Se registra/inicia sesión y se obtiene JWT.
2. Se crea el perfil del usuario.
3. Se registran libros con título, categoría, autor y estado.
4. Una reserva cambia el libro de `DISPONIBLE` a `RESERVADO`.
5. Un préstamo cambia el libro a `PRESTADO`.
6. La devolución cambia el libro a `DISPONIBLE` y calcula multa si existe atraso.
7. El servicio de notificaciones registra y, opcionalmente, envía correos SMTP.

## Colección Postman

Importa `docs/postman/Biblioteca-Microservicios.postman_collection.json`.

## Correo real

Por defecto los correos se simulan y quedan guardados en la base de datos. Para SMTP real configura en `notificacion-service`:

```text
MAIL_ENABLED=true
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=correo@ejemplo.com
MAIL_PASSWORD=clave-de-aplicacion
```

## EP3 — Docker Swarm, CI/CD, cola y función serverless (sin AWS)

Esta sección documenta lo agregado para la Evaluación Parcial 3. Como el
equipo no cuenta con una cuenta de AWS, todos los componentes "cloud" (cola,
función serverless) se emulan con **LocalStack**, que corre en un contenedor
Docker más, sin costo ni necesidad de tarjeta de crédito. El código (Terraform
y la función Lambda) es compatible con AWS real sin cambios.

### Despliegue con Docker Swarm

```bash
docker compose build                        # construye las imágenes locales
docker swarm init                           # inicializa el clúster (nodo manager)
docker stack deploy -c docker-stack.yml biblioteca
docker stack services biblioteca            # ver servicios y réplicas
docker service scale biblioteca_libro-service=4   # escalar hacia arriba
docker service scale biblioteca_libro-service=1   # escalar hacia abajo
```

Para agregar más nodos al clúster (en otra máquina o VM):
```bash
# En el nodo manager:
docker swarm join-token worker      # o: docker swarm join-token manager

# En el nodo que se quiere agregar, ejecutar el comando que se imprimió:
docker swarm join --token <TOKEN> <IP_MANAGER>:2377
```

Para desmontar el stack: `docker stack rm biblioteca && docker swarm leave --force`.

### Cola SQS y función serverless (LocalStack)

```bash
docker compose up -d localstack     # o el stack completo con `docker compose up -d`
cd infra/terraform
terraform init
terraform apply -auto-approve       # crea la cola SQS, el rol IAM y la función Lambda
```

Ver detalle en [`infra/terraform/README.md`](infra/terraform/README.md) y
[`serverless/notificacion-lambda/README.md`](serverless/notificacion-lambda/README.md).

Flujo: cuando `prestamo-service` detecta préstamos vencidos
(`POST /api/prestamos/procesar-vencidos`), publica un evento en la cola
`biblioteca-recordatorios`. La función `notificacion-lambda` lo consume
automáticamente y llama a `notificacion-service` para registrar el
recordatorio, incluso si `notificacion-service` estuviera temporalmente
caído.

### Pipeline CI/CD

Definido en [`.github/workflows/ci-cd.yml`](.github/workflows/ci-cd.yml).
En cada push a `main`:
1. Compila y prueba todos los microservicios con Maven.
2. Construye y publica cada imagen Docker en GitHub Container Registry (GHCR),
   gratis y sin configuración adicional (usa el `GITHUB_TOKEN` por defecto).
3. Levanta el stack completo (microservicios + MySQL + LocalStack) en el
   propio runner de GitHub Actions, provisiona la cola/función con Terraform,
   y ejecuta una prueba de humo contra el API Gateway.

### Prueba de extremo a extremo

```bash
docker compose up -d --build
cd infra/terraform && terraform apply -auto-approve && cd ../..
bash docs/e2e-test.sh
```

Este script recorre el flujo completo: registro/login -> creación de usuario,
libro y préstamo -> vencimiento -> publicación en la cola -> función
serverless -> notificación registrada.

### Guion para el video de presentación

Ver [`docs/GUION_VIDEO.md`](docs/GUION_VIDEO.md): checklist punto por punto
(mapeado a cada indicador IE2-IE17) con los comandos exactos a mostrar,
pensado para grabar un video de 6-7 minutos sin improvisar.
