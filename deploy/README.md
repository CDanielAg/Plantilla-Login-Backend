# Entorno integrado local

Este directorio, incluido en el repositorio del backend, integra el backend con
el repositorio hermano `Plantilla-Login-Frontend` y sus servicios de soporte.

## Arranque

```bash
cp .env.example .env
docker compose up --build
```

La estructura esperada es:

```text
directorio-padre/
├── Plantilla-Login-Backend/
│   └── deploy/
└── Plantilla-Login-Frontend/
```

Servicios:

- Aplicación: <http://localhost:8080>
- Mailpit: <http://localhost:8025>
- API: accesible mediante el proxy `/api` del frontend

Los secretos reales no deben versionarse. Para producción se requieren claves RSA persistentes, `COOKIE_SECURE=true`, TLS y un gestor de secretos.
