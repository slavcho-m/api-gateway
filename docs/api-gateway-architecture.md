# API Gateway Architecture

## Overview

The API Gateway is the single entry point between the frontend and all backend services.
It is responsible for routing, CORS, error handling, and request logging.
No business logic is placed in the gateway.

---

## Route Structure

All public routes are prefixed with `/api/v1/`.

| Route Prefix              | Target Service     |
|---------------------------|--------------------|
| `/api/v1/auth/**`         | Auth Service       |
| `/api/v1/dashboard/**`    | Dashboard Service  |
| `/api/v1/agriculture/**`  | Agriculture Module |
| `/api/v1/forestry/**`     | Forestry Module    |
| `/api/v1/weather/**`      | Weather Service    |

The gateway strips no path segments — the full path is forwarded to the downstream service as-is.

---

## Service Mapping

| Service     | Base URL                  | Local Port |
|-------------|---------------------------|------------|
| Auth        | http://localhost:8081     | 8081       |
| Dashboard   | http://localhost:8082     | 8082       |
| Agriculture | http://localhost:8083     | 8083       |
| Forestry    | http://localhost:8084     | 8084       |
| Weather     | http://localhost:8085     | 8085       |

Gateway itself runs on port **8080**.

Service base URLs are externalized via configuration and must not be hardcoded.

---

## Responsibilities

### Route Forwarding
The gateway forwards all matching requests to the appropriate downstream service.
Unmatched routes return a standardized 404 response.

### Centralized CORS
CORS policy is enforced at the gateway level.
Downstream services must not define their own CORS configuration.

### Standardized Error Handling
The gateway intercepts errors (4xx, 5xx) and returns a consistent JSON error response format.
Downstream error bodies are not forwarded raw to the client.

### Request Logging
The gateway logs all inbound requests (method, path, status, duration).
Log entries must not include request bodies or sensitive headers.

---

## Constraints

- The gateway must remain thin — no business logic.
- Authorization headers must not be forwarded to downstream services unless explicitly required.
- Authentication and authorization are not implemented in this phase.
- The frontend communicates exclusively with the gateway, never directly with downstream services.
- Each new service requires only a route entry in configuration — no code changes.
