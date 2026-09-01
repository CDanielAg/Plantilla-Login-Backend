# Plantilla Login — Backend

API de autenticación con Spring Boot 4.1.1, Java 25, PostgreSQL, JWT RSA y refresh tokens opacos.

## Desarrollo local

### Aplicación completa con Docker

El entorno integrado está en `deploy` dentro de este repositorio. Desde la raíz
del backend:

```bash
cd deploy
cp .env.example .env
docker compose up --build
```

Este Compose levanta PostgreSQL, Mailpit, el backend y el frontend. Para construir
el frontend, `Plantilla-Login-Frontend` debe estar ubicado como repositorio hermano
de `Plantilla-Login-Backend`.

### Backend durante el desarrollo

1. Desde `deploy`, inicia las dependencias necesarias con Docker Compose.
2. Copia `.env.example` y configura las variables necesarias.
3. Ejecuta `./mvnw spring-boot:run` desde la raíz del backend.

Con Docker Compose, la aplicación se publica en `http://localhost:8080` y el
frontend dirige las solicitudes de `/api` al backend. Actuator expone
`/actuator/health` dentro del servicio del backend.

## Capas

- `domain`: reglas y modelos puros.
- `application`: casos de uso y puertos.
- `presentation.api`: HTTP, DTO y Problem Details.
- `persistence`: JPA y PostgreSQL.
- `infrastructure`: seguridad, SMTP y configuración.

Los tokens de verificación, recuperación y refresh solo se persisten como hash. El access token dura 10 minutos y permanece en memoria en el cliente.
