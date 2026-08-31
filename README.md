# Plantilla Login — Backend

API de autenticación con Spring Boot 4.1.1, Java 25, PostgreSQL, JWT RSA y refresh tokens opacos.

## Desarrollo local

1. Inicia PostgreSQL y Mailpit desde `Plantilla-Login-Documentacion/deploy`.
2. Copia `.env.example` y configura las variables necesarias.
3. Ejecuta `./mvnw spring-boot:run`.

La API se publica en `http://localhost:8081/api/v1` cuando se usa Docker Compose. Actuator expone `/actuator/health`.

## Capas

- `domain`: reglas y modelos puros.
- `application`: casos de uso y puertos.
- `presentation.api`: HTTP, DTO y Problem Details.
- `persistence`: JPA y PostgreSQL.
- `infrastructure`: seguridad, SMTP y configuración.

Los tokens de verificación, recuperación y refresh solo se persisten como hash. El access token dura 10 minutos y permanece en memoria en el cliente.
