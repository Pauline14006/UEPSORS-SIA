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

Log in with the student ID or the email. Every account except Admin gets a 6-digit login code
by email (two-step login). The `@uep.edu.ph` addresses below are not real inboxes, so on a
deployment the accounts marked "No code" must be listed in `DEMO_SKIP_OTP_EMAILS`.

| Role | Student ID | Email | Password | Login code |
|---|---|---|---|---|
| Admin | 000000 | admin@uep.edu.ph | Admin@1234 | No code |
| Editor-in-Chief | 000001 | editorinchief@uep.edu.ph | Editor@1234 | No code |
| PIO (Red Cross Youth) | 240125 | pio.redcross@uep.edu.ph | Pio@12345 | No code |
| Student (has sample applications) | 240126 | student2@uep.edu.ph | Student@1234 | No code |
| PIO (Balangaw) | 240124 | `SEED_PIO_EMAIL` (default pio@uep.edu.ph) | Pio@12345 | Emailed, to show two-step login |
| Student | 240123 | `SEED_STUDENT_EMAIL` (default student@uep.edu.ph) | Student@1234 | Emailed, to show two-step login |

On the Render deployment, `DEMO_SKIP_OTP_EMAILS` is
`editorinchief@uep.edu.ph,pio.redcross@uep.edu.ph,student2@uep.edu.ph`, and the two
emailed accounts use real team inboxes; ask the team for their codes, or log in with
the "No code" accounts.

Registration is open for most organizations, closed for Kappa Nu Gamma, and opens in two
weeks for PESA, so every case can be shown in the demo.
