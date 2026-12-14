# EventUs DevOps Lab

A DevOps lab extension of a team event-management app: an Android Java client, a NestJS API and MongoDB. This repository is the place to study deployment and recovery, not a hosted service. See the original [EventUs team repository](https://github.com/zivm20/EventUs) for upstream work and attribution.

## What to review

| Step | What it shows |
| --- | --- |
| Build | Jenkins uses a commit-derived image tag so the version being tested and rolled back is identifiable. |
| Run | K3s hosts the lab; Ansible and Terraform support environment setup and deployment. |
| Observe | The lab collects application logs through Filebeat and Elasticsearch rather than treating healthy pods as proof that requests succeed. |
| Recover | The rollback experiment distinguishes passing Kubernetes probes from a rise in application 5xx responses. It documents thresholds, cooldowns and what happens when Elasticsearch is unavailable. |

Start with [the lab and rollback walk-through](DEVOPS.md). A useful interview question: **how do you handle a release that passes readiness probes, but users see errors?**

## Review the application locally

The Android project is in [frontend/](frontend/). Open it in Android Studio; use the Gradle wrapper rather than npm to build the client. Verify the emulator configuration and backend URL before trying an end-to-end run.

```bash
cd backend/event-us
npm install
npm run build
npm test
```

[Backend scripts](backend/event-us/package.json) include `start:dev` and `test:e2e`. Start a disposable MongoDB environment and configure it before running a full flow. To reproduce the infrastructure experiment, review [DEVOPS.md](DEVOPS.md) first: the infrastructure scripts can provision resources and the pipeline can publish images to the configured registry. No cloud access is needed just to review the design.

[Android client](frontend/) · [NestJS API](backend/event-us/) · [Lab design and limitations](DEVOPS.md)
