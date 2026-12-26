# Progress

**Current:** week 1 (in progress) · **Next:** exercise 1, saving a station

Tick a week when its "Done when" criterion is met, not when 7 days have passed. Weekly details: [roadmap](roadmap.md).

## Phase 0. Walking skeleton

- [ ] **Week 1: First two services** · Done when: A fresh clone runs with one command; a restart loses no data
- [ ] **Week 2: Fake charging session and CI** · Done when: A pull request with a failing test cannot be merged

## Phase 1. Complete charging flow

- [ ] **Week 3: Connecting charge points with OCPP** · Done when: Disconnecting a charge point changes its status correctly; it can reconnect
- [ ] **Week 4: Remote start and stop** · Done when: 1,000 requests for one connector create exactly 1 session; resending `StopTransaction` changes nothing
- [ ] **Week 5: Kafka** · Done when: Replaying the same event 10 times leaves the data unchanged
- [ ] **Week 6: Outbox and Metering** · Done when: Kafka is down for 5 minutes during charging and no event is missing afterwards
- [ ] **Week 7: Wallet and saga** · Done when: Billing is stopped midway; no session is stuck forever and no hold is left hanging
- [ ] **Week 8: Settlement and lost connections** · Done when: A charge point loses its network mid-session; energy is correct and the driver is charged once
- [ ] **Week 9: Seeing across the system** · Done when: One session ID shows the path across WebSocket, HTTP, and Kafka

## Phase 2. Resilience and performance

- [ ] **Week 10: Multiple Device Gateways** · Done when: Stopping one instance moves its charge points to another without losing sessions
- [ ] **Week 11: Preventing cascading failures** · Done when: Billing is slowed by 10 seconds; unrelated APIs stay fast
- [ ] **Week 12: Measuring and tuning** · Done when: A before/after report: bottleneck, fix, measurements

## Phase 3. Kubernetes and GitOps

- [ ] **Week 13: Kubernetes basics** · Done when: Killing any pod, the system recovers by itself
- [ ] **Week 14: Helm and stateful data** · Done when: The whole system installs into an empty namespace with Helm
- [ ] **Week 15: GitOps** · Done when: Argo CD reverts a manual cluster change; reverting a commit is a rollback
- [ ] **Week 16: Zero-downtime deployment** · Done when: A deployment during 500 active sessions loses none; a bad version rolls back by itself

## Phase 4. Cloud and IaC

- [ ] **Week 17: Safe AWS setup first** · Done when: Create then `destroy` leaves no billable resources
- [ ] **Week 18: Infrastructure with Terraform** · Done when: Rebuilt from scratch without clicking in the console
- [ ] **Week 19: Deploying to AWS** · Done when: One complete charging session runs on AWS
- [ ] **Week 20: Cost and choices** · Done when: Every cost line is explained; the environment is fully removed

## Phase 5. SRE

- [ ] **Week 21: SLOs and alerts** · Done when: A deliberate fault raises the right alert and no extra ones
- [ ] **Week 22: Recovery and reconciliation** · Done when: The staging database is deleted and restored, with the time recorded
- [ ] **Week 23: Incident drills** · Done when: Someone else injects a fault and you find the cause from dashboards alone

## Phase 6. Security

- [ ] **Week 24: Identity and authorization** · Done when: Driver A cannot read driver B's sessions; unknown charge points are refused
- [ ] **Week 25: Pipeline and cluster security** · Done when: The pipeline blocks images with critical vulnerabilities

## Phase 7. Architecture

- [ ] **Week 26: Capacity planning** · Done when: There are figures for connections, messages/second, storage, and cost
- [ ] **Week 27: Disasters and trade-offs** · Done when: Two ADRs with rejected options and reasons
- [ ] **Week 28: Design defense** · Done when: Challenges are answered with figures; 3 decisions you would change are named

## Log

| Week | Actual hours | What I learned | Blockers |
|---|---|---|---|
