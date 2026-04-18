# Monitoring and Logs Exposure Strategy

## Overview

This document defines how the API Gateway will expose operational data for frontend monitoring purposes. The goal is to surface actionable summaries without exposing raw log data or internal infrastructure details.

---

## Goals

- Allow frontend dashboards to display gateway health and traffic summaries.
- Avoid exposing raw log content, which may contain sensitive request data.
- Keep the monitoring surface minimal and secure until an auth layer is in place.

---

## Recommended Exposure Strategy

**Do not expose raw logs directly.**

Raw logs may contain:
- User-identifiable information (IPs, user-agents, auth headers)
- Internal service URLs and ports
- Error stack traces revealing infrastructure details
- Tokens or query parameters from forwarded requests

Instead, expose **pre-processed, aggregated summaries** through dedicated monitoring endpoints. These endpoints return structured JSON with only the data needed for operational visibility.

---

## Proposed Endpoints

All monitoring endpoints should be prefixed under `/api/v1/monitoring/` to keep them within the existing route namespace and subject to future gateway-level auth.

### `GET /api/v1/monitoring/status`

High-level gateway status snapshot.

```json
{
  "status": "UP",
  "uptime": "3d 4h 12m",
  "timestamp": "2026-04-18T10:00:00Z"
}
```

### `GET /api/v1/monitoring/requests/summary`

Aggregated request metrics over a rolling time window (e.g. last 5 minutes, last hour).

```json
{
  "window": "5m",
  "totalRequests": 1240,
  "successRate": 98.7,
  "averageLatencyMs": 142,
  "errorCount": 16
}
```

### `GET /api/v1/monitoring/requests/by-service`

Per-service request breakdown. Useful for identifying which downstream service is generating errors or load.

```json
{
  "services": [
    { "name": "auth",        "requests": 310, "errors": 2,  "avgLatencyMs": 98  },
    { "name": "dashboard",   "requests": 540, "errors": 0,  "avgLatencyMs": 115 },
    { "name": "agriculture", "requests": 210, "errors": 14, "avgLatencyMs": 340 },
    { "name": "weather",     "requests": 180, "errors": 0,  "avgLatencyMs": 210 }
  ]
}
```

### `GET /api/v1/monitoring/errors/recent`

A short list of recent error events. No request bodies, no headers, no user data.

```json
{
  "errors": [
    {
      "timestamp": "2026-04-18T09:58:11Z",
      "route": "/api/v1/agriculture/fields",
      "statusCode": 503,
      "cause": "SERVICE_UNAVAILABLE"
    }
  ]
}
```

### `GET /api/v1/monitoring/services/health`

Reachability status of each downstream service as last observed by the gateway.

```json
{
  "services": [
    { "name": "auth",        "status": "UP"      },
    { "name": "dashboard",   "status": "UP"      },
    { "name": "agriculture", "status": "DEGRADED"},
    { "name": "forestry",    "status": "UNKNOWN" },
    { "name": "weather",     "status": "UP"      }
  ]
}
```

---

## Security Considerations

- **No raw logs via HTTP.** Raw log access must go through server-side tooling (log aggregators, SSH) only.
- **No PII in monitoring responses.** Do not include IPs, user agents, request paths with user IDs, or auth tokens in any response.
- **Restrict access.** These endpoints must be protected behind gateway-level authentication before being used in any non-local environment. Until auth is implemented, they should not be reachable in staging or production.
- **Sanitize error messages.** The `cause` field in error responses must be a controlled enum (e.g. `SERVICE_UNAVAILABLE`, `TIMEOUT`, `BAD_GATEWAY`), never a raw exception message or stack trace.
- **Rate-limit polling.** Frontend monitoring clients should poll at reasonable intervals; future implementation should enforce this at the gateway level.

---

## Future Implementation Notes

- **Data source:** Metrics aggregation can be backed by an in-memory structure (e.g. a `ConcurrentHashMap` updated by the `RequestLoggingFilter`) as a simple first step. No external metrics platform is required initially.
- **Auth:** All `/api/v1/monitoring/**` endpoints should be secured once the auth service is available. Until then, restrict via network policy or leave unimplemented.
- **Retention window:** In-memory aggregation should cover a short rolling window (5–60 minutes). Long-term storage is out of scope for the gateway itself.
- **Actuator:** Spring Boot Actuator's `/actuator/health` and `/actuator/info` endpoints remain separate and are intended for infrastructure/ops use, not frontend consumption.
