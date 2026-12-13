# UEP Student Organization Registration System (UEP SORS)

Students browse UEP organizations and apply online. PIOs review applications for their own
organization, and administrators manage organizations, registration periods and PIO accounts.

## Architecture

A modular monolith (Spring Boot 3.2, Java 17) organized hub-and-spoke: the REST API and
security filter chain is the hub, and the subsystems are its spokes:

| Subsystem | Main endpoints |
|---|---|
| Identity and Access | `/api/auth/*` (register, login, OTP, create-pio) |
| Organization and Content Directory | `/api/organizations`, `/api/events`, `/api/articles` |
| Membership Application and Review | `/api/applications`, `/api/registration-periods` |
| Notification | RabbitMQ queue `notification.email` (DLQ `notification.email.dlq`) |
| Governance and Monitoring | `/api/admin/audit-logs`, `/api/admin/dead-letters`, `/api/health` |

Integration patterns: synchronous **Request-Response** (REST + JWT), **asynchronous messaging**
with a dead letter queue (emails), and **publish-subscribe** (the `application.status.changed`
fanout exchange feeds both the email notifier and the audit logger).

## Run locally

Requires Java 17.

```
copy .env.example .env      # then fill in JWT_SECRET (and Brevo for real emails)
run.bat                      # Windows; or ./run.sh
```

The site opens at http://localhost:3000 and the API runs at http://localhost:8080
(on Render, the Docker image serves both from one URL). Redis and RabbitMQ are optional:
without `REDIS_URL` the cache is in-memory, and without `RABBITMQ_URL` emails are sent
directly with 3 retries, then kept in a dead letter store. `/api/health` shows which mode is active.

## Tests

```
cd backend
mvnw test
```

TC-01 to TC-11 cover login with OTP, RBAC, JWT and bcrypt, foreign key integrity, retries and
the DLQ with a mocked Brevo API, caching, the registration window and duplicate rules, an
end-to-end apply-and-approve flow, and log masking.

## Demo accounts

| Role | Email | Password |
|---|---|---|
| Admin | admin@uep.edu.ph | Admin@1234 |
| Editor-in-Chief | editorinchief@uep.edu.ph | Editor@1234 |
| PIO (Balangaw) | pio@uep.edu.ph | Pio@12345 |
| PIO (Red Cross Youth) | pio.redcross@uep.edu.ph | Pio@12345 |
| Student | student@uep.edu.ph | Student@1234 |
| Student (has sample applications) | student2@uep.edu.ph | Student@1234 |

Registration is open for most organizations, closed for Kappa Nu Gamma, and opens in two
weeks for PESA, so every case can be shown in the demo.
