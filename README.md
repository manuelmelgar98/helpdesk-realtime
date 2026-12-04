# Helpdesk Realtime
[![CI](https://github.com/manuelmelgar98/helpdesk-realtime/actions/workflows/ci.yml/badge.svg)](https://github.com/manuelmelgar98/helpdesk-realtime/actions/workflows/ci.yml)

Sistema de tickets de soporte de TI en tiempo real. Cualquier empleado, aunque nunca haya levantado un ticket, reporta un problema en menos de un minuto; el equipo de TI lo atiende y le da seguimiento en vivo.

> 🚧 **En construcción.** Este repositorio se desarrolla por sprints con Scrum. Hoy contiene el proyecto base; las funcionalidades se agregan historia por historia.

## Roles

| Rol | Qué hace |
|---|---|
| Usuario | Reporta problemas y sigue el estado de sus tickets |
| Agente de TI | Atiende y resuelve los tickets asignados |
| Supervisor | Asigna la carga de trabajo y mide tiempos de respuesta |

## Stack

- **Backend:** Java 21, Spring Boot 4, Maven
- **Base de datos:** PostgreSQL 17 (Docker Compose)
- **Frontend:** Angular *(próximamente)*

## Arquitectura

Monolito modular. Cada módulo es un paquete bajo `io.github.manuelmelgar98.helpdesk`:

| Módulo | Responsabilidad |
|---|---|
| `tickets` | Alta de tickets, flujo de estados y conversación |
| `users` | Usuarios, roles y autenticación |
| `notifications` | Avisos en la app, por correo y por SMS |

## Cómo correrlo

### Requisitos

- **JDK 21.** Verifica con `java -version`.
- **Docker Desktop** (o Docker Engine con Compose v2), en ejecución.
- No necesitas instalar Maven: el proyecto incluye el Maven Wrapper (`mvnw`).

### Pasos

```bash
git clone https://github.com/manuelmelgar98/helpdesk-realtime.git
cd helpdesk-realtime
```

Crea tu archivo de configuración local a partir del ejemplo y cambia la contraseña:

```bash
cp .env.example .env              # Windows (PowerShell): Copy-Item .env.example .env
```

Levanta PostgreSQL:

```bash
docker compose up -d
```

Arranca la aplicación:

```bash
# Linux / macOS
./mvnw spring-boot:run

# Windows (PowerShell)
.\mvnw spring-boot:run
```

Comprueba que está conectada a la base: http://localhost:8080/actuator/health debe responder `"db":{"status":"UP"}`.

> PostgreSQL se expone en el puerto `5433` (configurable con `DB_PORT` en `.env`) para no chocar con una instalación local en el `5432`.

### Pruebas

Las pruebas levantan su propio PostgreSQL con Testcontainers, así que solo necesitas Docker en ejecución:

```bash
./mvnw verify
```

### Requisitos

- **JDK 21.** Verifica con `java -version`.
- No necesitas instalar Maven: el proyecto incluye el Maven Wrapper (`mvnw`).

### Pasos

```bash
git clone https://github.com/manuelmelgar98/helpdesk-realtime.git
cd helpdesk-realtime
```

Arranca la aplicación:

```bash
# Linux / macOS
./mvnw spring-boot:run

# Windows (PowerShell)
.\mvnw spring-boot:run
```

La aplicación está lista cuando el log muestra `Tomcat started on port 8080`. Para detenerla, presiona `Ctrl + C`.

### Pruebas

```bash
./mvnw test
```

## Forma de trabajo

- Scrum con sprints de una semana, gestionado en Jira (proyecto `HELP`).
- Una rama por historia (`HELP-<n>-descripcion`) y commits que empiezan con la clave de la historia.
- Todo cambio entra a `main` mediante pull request con revisión de código.
