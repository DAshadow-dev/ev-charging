# Senior Dev + DevOps + SA roadmap: EV charging network

Date: 2026-12-26 · Status: **approved 2026-12-26**

## 1. Goals and scope

**Purpose:** learn microservices and DevOps through one unusual, sufficiently large project with clear business rules that is easy to extend with new technologies.

**Product:** software for a charging network operator. Drivers find a station, charge, and pay. Operators monitor charge points, prices, and revenue.

**Conditions:** 1-3 years of backend experience, 12 hours/week, a 16 GB RAM machine.

| In scope | Out of scope |
|---|---|
| Simulated charge points speaking OCPP 1.6J | Real charge points, OCPP certification |
| Finding stations, charging, a simulated wallet, invoices | Real money, tax-compliant e-invoices |
| Running locally, on Kubernetes, then on AWS | Polished UI, mobile app |

**Signs of going off track:** more than 2 weeks of infrastructure work with no new feature or test; implementing every OCPP message; adding a technology without being able to name the problem it solves.

### Terms

| Term | Meaning |
|---|---|
| Charge point | A networked device with one or more connectors |
| Connector | The plug for a vehicle; serves one vehicle at a time |
| Charging session | From the charging request to the final settlement |
| kWh | Energy delivered, used for billing |
| OCPP | The protocol between charge points and management software; 1.6J sends JSON over WebSocket |

## 2. Approaches

| Decision | Options considered | Chosen |
|---|---|---|
| Domain | Ticketing, vaccine cold chain, blood donation, EV charging | **EV charging**: devices, continuous data, and money in one system |
| Starting point | Monolith then split: easier to debug, slower to reach microservices. Microservices first: the opposite | **Microservices first** |

To reduce the risk of starting with microservices:

1. Weeks 1-2 have only 2 services and no Kafka.
2. A new service is added only when the existing ones have tests and CI.
3. Cross-service tracing arrives within phase 1.
4. One monorepo. Phase 7 reassesses which services should be merged.

## 3. System design

```text
Driver / Operator -> API Gateway -> Station, Charging, Billing

Simulated charge point <== OCPP / WebSocket ==> Device Gateway <-- HTTP --> Charging
                                                      |
                                                    Kafka
                                                      |
                        Station - Charging - Metering - Billing - Notification
```

| Service | Owns | Responsibility |
|---|---|---|
| API Gateway | No data | Routing, authentication, rate limiting |
| Device Gateway | Open connections | Translates OCPP to internal APIs and events, sends commands to charge points. Contains no business rules |
| Station | Stations, charge points, connectors, locations, displayed status | Manages and finds stations |
| Charging | **Charging sessions** | Decides who may charge, orchestrates the saga |
| Metering | Energy readings over time | Stores, aggregates, reports consumption |
| Billing | Tariffs, wallets, holds, invoices | Holds funds, settles, releases the remainder |
| Notification | Delivery history | Sends email to a fake inbox (Mailpit) |

Each service has its own database. Locally, the databases share one PostgreSQL server to save RAM.

### Charging session flow

1. The driver picks a connector. Charging creates a `REQUESTED` session and asks Billing to hold funds in the wallet.
2. Once funds are held, the session becomes `AUTHORIZED`. Charging asks Device Gateway to send `RemoteStartTransaction` with a temporary token unique to the session.
3. The charge point sends `StartTransaction`. Charging matches it to the session by token, returns a transaction ID, and moves to `CHARGING`.
4. The charge point sends `MeterValues` periodically. Metering stores them and publishes consumption. When the hold is nearly used up, Charging orders a stop.
5. The charge point sends `StopTransaction` with the final reading. The session becomes `FINISHED`.
6. Billing calculates the price, charges the wallet, and releases the unused hold. The session becomes `SETTLED` and Notification sends a receipt.

Failure branches: insufficient funds leads to `REJECTED`; a charge point that does not start within 60 seconds leads to `FAILED` and the hold is released.

### Rules that must never be broken

| Situation | Handling |
|---|---|
| Two people pick the same connector | Partial unique index on active sessions. Exactly one request succeeds |
| A charge point resends `StartTransaction` or `StopTransaction` | Deduplicate by transaction data, not only by message ID. Return the original result |
| The database write succeeds but the Kafka send fails | Outbox |
| Kafka delivers an event more than once | The consumer stores processed IDs in the same transaction as the business change |
| Readings arrive late or out of order | Order by the time measured at the charge point; keep the received time too |
| A charge point goes offline while charging | Do not end the session automatically. Mark it disconnected and accept late data on reconnect; after 24 hours, send it to reconciliation |
| `StartTransaction` arrives after the session is `FAILED` | Order a stop and record it for reconciliation |
| The final price exceeds the hold | Charge the whole hold and record the rest as debt |
| The tariff changes mid-session | Use the tariff fixed at the start |

Money is calculated from the difference between the final and initial readings. `MeterValues` are used for display and for detecting that the hold is running out, so a few missing messages do not change the total energy.

### Technology

| Area | Choice |
|---|---|
| Backend | Java 25 LTS, Spring Boot 4, Spring Cloud Gateway, Gradle |
| Data | PostgreSQL, PostGIS, Flyway, Kafka (KRaft), Redis |
| Time-series data | Partitioned PostgreSQL tables first; move to TimescaleDB only if load tests show the need |
| Testing | JUnit, Testcontainers, contract tests, k6, a custom charge point simulator |
| Observability | OpenTelemetry, Prometheus, Grafana, Loki, Tempo |
| Platform | Docker Compose, GitHub Actions, kind, Helm, Argo CD, Argo Rollouts, Gateway API |
| Cloud | AWS, Terraform |
| Security | Keycloak, External Secrets, image and dependency scanning |

Check version compatibility when introducing each tool, then pin it.

## 4. 28-week roadmap

About 336 hours, or 6-7 months at a steady 12 hours/week. Topics that were cut to fit are listed in section 6.

| Phase | Weeks | Content |
|---|---|---|
| 0. Walking skeleton | 1-2 | First two services, fake charging session, CI |
| 1. Complete charging flow | 3-9 | OCPP, remote start/stop, Kafka, outbox, wallet and saga, settlement, tracing |
| 2. Resilience and performance | 10-12 | Multiple Device Gateways, cascading failures, measuring and tuning |
| 3. Kubernetes and GitOps | 13-16 | Kubernetes basics, Helm, GitOps, zero-downtime deployment |
| 4. Cloud and IaC | 17-20 | Safe AWS setup, Terraform, deploying to AWS, cost |
| 5. SRE | 21-23 | SLOs and alerts, recovery and reconciliation, incident drills |
| 6. Security | 24-25 | Identity and authorization, pipeline and cluster security |
| 7. Architecture | 26-28 | Capacity, disaster recovery and trade-offs, design defense |

**How to spend 12 hours a week:** 3 hours learning, 7 hours building, 1 hour deliberately breaking the system, 1 hour writing notes and ADRs.

**When behind schedule:** cut the "Build" column, never the "Done when" column. If a phase slips by more than 2 weeks, review its scope. The first four phases (weeks 1-16) already make a complete portfolio.

### Phase 0. Walking skeleton (weeks 1-2)

| Week | Topic | Learn (3 h) | Build (7 h) | Done when |
|---|---|---|---|---|
| 1 | **First two services** | Service boundaries, Spring Boot 4, Flyway | Gradle monorepo; Station and Charging; create/view station API; Docker Compose with PostgreSQL | A fresh clone runs with one command; a restart loses no data |
| 2 | **Fake charging session and CI** | Testcontainers, GitHub Actions, C4, ADRs | Start/stop a session with a simulated charge point over temporary HTTP; CI build and tests; C4 levels 1-2; ADR-001 on choosing microservices | A pull request with a failing test cannot be merged |

### Phase 1. Complete charging flow (weeks 3-9)

| Week | Topic | Learn (3 h) | Build (7 h) | Done when |
|---|---|---|---|---|
| 3 | **Connecting charge points with OCPP** | WebSocket, OCPP 1.6J message framing | Device Gateway; `BootNotification`, `Heartbeat`, `StatusNotification`; WebSocket charge point simulator | Disconnecting a charge point changes its status correctly; it can reconnect |
| 4 | **Remote start and stop** | Isolation levels, partial unique indexes, idempotency | `RemoteStart/Stop`, `StartTransaction`, `StopTransaction`; deduplication | 1,000 requests for one connector create exactly 1 session; resending `StopTransaction` changes nothing |
| 5 | **Kafka** | Partitions, consumer groups, ordering, at-least-once | Connector status events; keyed by charge point ID; idempotent consumer | Replaying the same event 10 times leaves the data unchanged |
| 6 | **Outbox and Metering** | Dual writes, transactional outbox | Outbox table and publisher; Metering stores `MeterValues` | Kafka is down for 5 minutes during charging and no event is missing afterwards |
| 7 | **Wallet and saga** | Saga orchestration, state machines, compensation | Billing: top up a fake wallet, hold and release funds; `REJECTED` and `FAILED` states | Billing is stopped midway; no session is stuck forever and no hold is left hanging |
| 8 | **Settlement and lost connections** | BigDecimal, reconciliation, late data | Price at the fixed tariff; charge the wallet, release the remainder; late data after reconnecting | A charge point loses its network mid-session; energy is correct and the driver is charged once |
| 9 | **Seeing across the system** | Traces, spans, context propagation, contract tests | OpenTelemetry, Grafana, Tempo; API Gateway; Notification; dead-letter topic; end-to-end test | One session ID shows the path across WebSocket, HTTP, and Kafka |

### Phase 2. Resilience and performance (weeks 10-12)

| Week | Topic | Learn (3 h) | Build (7 h) | Done when |
|---|---|---|---|---|
| 10 | **Multiple Device Gateways** | Stateful services, service registry, TTL | Redis records which instance holds each charge point; route commands to that instance | Stopping one instance moves its charge points to another without losing sessions |
| 11 | **Preventing cascading failures** | Timeouts, retries, backoff, jitter, circuit breakers | Apply to every inter-service call; limit connections when thousands of charge points reconnect | Billing is slowed by 10 seconds; unrelated APIs stay fast |
| 12 | **Measuring and tuning** | `EXPLAIN ANALYZE`, connection pools, partitioning, p95/p99 | Simulate up to 5,000 charge points, as the machine allows; PostGIS and caching for station search | A before/after report: bottleneck, fix, measurements |

### Phase 3. Kubernetes and GitOps (weeks 13-16)

| Week | Topic | Learn (3 h) | Build (7 h) | Done when |
|---|---|---|---|---|
| 13 | **Kubernetes basics** | Pods, Services, probes, requests/limits, DNS | Run the whole system on kind with handwritten manifests | Killing any pod, the system recovers by itself |
| 14 | **Helm and stateful data** | Helm, StatefulSets, operators, Gateway API | Shared Helm chart; Kafka run by an operator; separate dev and staging | The whole system installs into an empty namespace with Helm |
| 15 | **GitOps** | Desired state, drift, Argo CD | CI builds images; Argo CD syncs from Git; backward-compatible migrations | Argo CD reverts a manual cluster change; reverting a commit is a rollback |
| 16 | **Zero-downtime deployment** | Graceful shutdown, HPA, canary | Drain WebSocket connections gradually; autoscale by connection count; Argo Rollouts | A deployment during 500 active sessions loses none; a bad version rolls back by itself |

### Phase 4. Cloud and IaC (weeks 17-20)

| Week | Topic | Learn (3 h) | Build (7 h) | Done when |
|---|---|---|---|---|
| 17 | **Safe AWS setup first** | IAM, VPC, subnets, security groups | MFA, budget alerts, tags; Terraform remote state; VPC | Create then `destroy` leaves no billable resources |
| 18 | **Infrastructure with Terraform** | Modules, plan/apply, state locking | ECR, RDS, EKS; plan shown in the pull request | Rebuilt from scratch without clicking in the console |
| 19 | **Deploying to AWS** | OIDC for CI, IAM for pods, load balancers | GitHub Actions stores no access keys; Argo CD deploys to EKS; open only to your own IP | One complete charging session runs on AWS |
| 20 | **Cost and choices** | Pricing models, managed versus self-hosted | Cost table; ADR on self-hosted or managed Kafka; create/destroy scripts | Every cost line is explained; the environment is fully removed |

### Phase 5. SRE (weeks 21-23)

| Week | Topic | Learn (3 h) | Build (7 h) | Done when |
|---|---|---|---|---|
| 21 | **SLOs and alerts** | SLI, SLO, error budget, burn rate | Start-charging SLO: 99% within 10 seconds; dashboard; alerts with runbooks | A deliberate fault raises the right alert and no extra ones |
| 22 | **Recovery and reconciliation** | Backups, RPO/RTO | A real database restore; reconcile sessions, energy, and invoices | The staging database is deleted and restored, with the time recorded |
| 23 | **Incident drills** | Chaos engineering, postmortems | Two drills: a wide network outage and Kafka lag; two postmortems | Someone else injects a fault and you find the cause from dashboards alone |

### Phase 6. Security (weeks 24-25)

| Week | Topic | Learn (3 h) | Build (7 h) | Done when |
|---|---|---|---|---|
| 24 | **Identity and authorization** | OAuth2/OIDC, JWT, OWASP API Top 10 | Keycloak; driver/operator roles; separate credentials per charge point, sent over TLS | Driver A cannot read driver B's sessions; unknown charge points are refused |
| 25 | **Pipeline and cluster security** | STRIDE, secrets, supply chain | Threat model; External Secrets; network policies; image scanning; Actions pinned by SHA | The pipeline blocks images with critical vulnerabilities |

### Phase 7. Architecture (weeks 26-28)

| Week | Topic | Learn (3 h) | Build (7 h) | Done when |
|---|---|---|---|---|
| 26 | **Capacity planning** | Load estimation, bottlenecks, cost | Plans for 10 and 100 times more charge points | There are figures for connections, messages/second, storage, and cost |
| 27 | **Disasters and trade-offs** | DR, multi-region, CAP | Compare DR levels; assess which services to merge, against a modular monolith | Two ADRs with rejected options and reasons |
| 28 | **Design defense** | Writing and presenting a design | Design document, README, demo video; present to 2 experienced people | Challenges are answered with figures; 3 decisions you would change are named |

> **AWS cost:** EKS, NAT Gateway, RDS, and load balancers are billed even when idle. Check current prices before creating them and destroy them after every study session.
>
> **Safety:** before week 24, use only simulated users and charge points, and do not expose the system to the public internet.

### Main references

| Used for | Reference |
|---|---|
| Phases 0-2 | [Spring Boot](https://docs.spring.io/spring-boot/), [Testcontainers](https://testcontainers.com/guides/), [Microservice patterns](https://microservices.io/patterns/) |
| OCPP | [Open Charge Alliance](https://openchargealliance.org/) (download the 1.6J specification) |
| Kafka, tracing | [Apache Kafka](https://kafka.apache.org/documentation/), [OpenTelemetry](https://opentelemetry.io/docs/) |
| Phase 3 | [Kubernetes](https://kubernetes.io/docs/concepts/), [Helm](https://helm.sh/docs/), [Argo CD](https://argo-cd.readthedocs.io/en/stable/) |
| Phase 4 | [Terraform](https://developer.hashicorp.com/terraform/tutorials), [AWS Well-Architected](https://docs.aws.amazon.com/wellarchitected/latest/framework/welcome.html) |
| Phase 5 | [Google SRE Books](https://sre.google/books/) |
| Phase 6 | [OWASP API Security](https://owasp.org/www-project-api-security/) |
| Phase 7 | [C4 model](https://c4model.com/), [ADR](https://adr.github.io/) |

## 5. Skills by role

| Role | Evidence |
|---|---|
| Senior Dev | Concurrency tests, performance reports, focused PRs, documentation others can follow |
| DevOps | Pipelines, Terraform, automatic rollback, runbooks, postmortems |
| SA | ADRs, C4, cost estimates, option comparisons, a design presentation |

**Weekly habits:** one working demo and one short note on what was learned. Record each major decision in an ADR with context, choice, reasons, and trade-offs.

**What this project cannot teach:** real on-call incidents, negotiating requirements, mentoring, living with old decisions. Seek these out at work or in open source.

**Reading:** *Designing Data-Intensive Applications* (phases 1-2), *Building Microservices* (1-3), *Site Reliability Engineering* (5), *Fundamentals of Software Architecture* (7).

**Certifications, if useful for your CV:** CKA after phase 3, AWS Solutions Architect Associate after phase 4.

## 6. Future extensions

Most new services only need to listen to Kafka events, so the charging flow changes little.

| To learn | Add | Earliest after |
|---|---|---|
| CDC | Replace the polling outbox with Debezium | Phase 2 |
| Go, gRPC | Rewrite Device Gateway; compare RAM and latency with the Java version | Phase 2 |
| Business features | 15-minute reservations, time-of-use pricing | Phase 2 |
| Realtime | Live station map over WebSocket/SSE | Phase 3 |
| Data engineering | ClickHouse, revenue and utilization dashboards | Phase 3 |
| Optimization | Share power between charge points at a station | Phase 3 |
| Cloud IoT | Compare the custom Device Gateway with AWS IoT Core | Phase 4 |
| AI/ML | Predict charge point failures; a troubleshooting assistant for technicians | Phase 5 |
| Advanced security | mTLS for charge points, SBOM, image signing | Phase 6 |
| Partner integration | Roaming between charging networks with OCPI | Phase 6 |
| Newer standard | Support OCPP 2.0.1 alongside 1.6J | Phase 6 |
| Platform engineering | A self-service portal for creating services | Phase 6 |

Add only **one** technology at a time, with an ADR naming the problem it solves.

## 7. Left to the builder

Package structure, topic names, log format, email content, sample prices, trial UI. Start with versioned JSON for events; add a schema registry only when needed.
