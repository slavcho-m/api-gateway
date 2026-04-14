# CLAUDE.md

## Project Purpose

This repository contains the API Gateway for the AgroRisk platform.

The API Gateway is the single entry point between the frontend and backend services.
Its primary responsibility is route forwarding to downstream services.

Planned downstream services:

- Auth Service
- Dashboard Service
- Agriculture Module
- Forestry Module
- Weather Service

Public API route structure should follow:

- /api/v1/auth/\*\*
- /api/v1/dashboard/\*\*
- /api/v1/agriculture/\*\*
- /api/v1/forestry/\*\*
- /api/v1/weather/\*\*

---

## Current Implementation Scope

The gateway is currently in its initial implementation phase.

Focus only on:

- Spring Cloud Gateway setup
- route forwarding
- externalized configuration
- actuator health/info
- basic logging
- standardized gateway error handling
- Docker/environment readiness

Do not implement unless explicitly asked:

- authentication or authorization
- JWT validation
- role-based access control
- business logic
- rate limiting
- retries or circuit breakers
- Swagger/OpenAPI aggregation
- service discovery
- advanced monitoring

---

## Tech Stack

- Java
- Spring Boot
- Spring Cloud Gateway
- Spring Boot Actuator
- Maven or Gradle (use the existing build tool already present in the repo)

Use compatible Spring Boot and Spring Cloud versions.
Prefer the minimum clean dependency set required for the task.

---

## Architecture Rules

- The gateway must remain thin.
- Do not place business logic in the gateway.
- Route forwarding is the highest priority.
- Prefer configuration over hardcoding.
- New services should be easy to add with minimal code changes.
- The frontend should communicate only with the gateway, never directly with downstream services.
- Authorization should eventually be validated in the gateway, not downstream services.
- Do not forward Authorization headers to downstream services unless explicitly required later.

---

## Configuration Conventions

Use externalized configuration for service targets and route settings.

Expected local ports:

- Gateway: 8080
- Auth: 8081
- Dashboard: 8082
- Agriculture: 8083
- Forestry: 8084
- Weather: 8085

Keep configuration clean and future-proof for dev/staging/prod environments.

---

## Coding Conventions

- Keep implementations simple and production-appropriate.
- Do not add unnecessary dependencies.
- Do not generate placeholder code unless explicitly requested.
- Do not modify unrelated files.
- Prefer clear naming over clever naming.
- Keep classes focused and small.
- Follow existing project structure and naming if already established.
- Add comments only when they provide real value.
- Do not introduce patterns or abstractions unless they are clearly needed.

---

## Task Execution Rules

When working on a task:

1. First inspect the repository and understand the current project state.
2. Change only the files required for the task.
3. Keep the solution minimal but correct.
4. Do not implement future tasks unless explicitly asked.
5. If a version choice matters, choose the most stable compatible option.
6. Preserve compatibility with future route/service expansion.

---

## Output Expectations

After making changes, always provide:

- a short summary of what changed
- a list of modified files
- a brief reason for each important change
- how to run or verify the result
- any assumptions or risks

Keep explanations concise and technical.

---

## Things to Avoid

- Do not overengineer.
- Do not add speculative features.
- Do not rewrite working code unnecessarily.
- Do not introduce business/domain logic into the gateway.
- Do not make large architectural changes unless explicitly requested.
- Do not add auth-related behavior unless the task is specifically about auth.

---

## If Requirements Are Unclear

Make the smallest reasonable assumption consistent with:

- most importantly ask the developer for further clarification
- thin gateway design
- route forwarding priority
- externalized configuration
- future extensibility
