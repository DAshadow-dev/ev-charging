# 001. Generate API documentation with springdoc-openapi

## Context

The Station API can only be explored with curl, and there is no machine-readable description of it. The roadmap does not list an API documentation tool.

## Choice

Add `springdoc-openapi-starter-webmvc-ui` to the Station service. It serves the OpenAPI document at `/v3/api-docs` and Swagger UI at `/swagger-ui.html`.

## Reasons

- The document is generated from the controllers and validation annotations, so it follows the code.
- No annotations are required to get a usable result.

Rejected: a hand-written `openapi.yaml` (must be kept in sync by hand) and Springfox (no longer maintained).

## Trade-offs

- The version is written by hand because the Spring Boot BOM does not manage it. It must be checked when Spring Boot is upgraded.
- The documentation is open to anyone who can reach the service. This is acceptable while it only runs locally; it must be restricted or disabled when authorization is added (week 24), before any public deployment.
- The generated document lists success responses but not all error responses, such as 404, unless they are annotated.
