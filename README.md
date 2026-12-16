# UEP Student Organization Registration System (UEP SORS)

Students browse UEP organizations and apply online. Each organization has one officer account
that reviews its applications and posts its news: a PIO, or for the student publication
(The Pillar) an Editor-in-Chief, who may also post campus-wide news. Administrators manage
organizations, registration periods and officer accounts.

## Architecture

A modular monolith (Spring Boot 3.2, Java 17) organized hub-and-spoke: the REST API and
security filter chain is the hub, and the subsystems are its spokes:

| Subsystem | Main endpoints |
|---|---|
| Identity and Access | `/api/auth/*` (register, login, OTP, create-officer, my account) |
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

## Database

- `database/schema.sql`: the 9 tables as one CREATE TABLE script (H2, and MySQL 8.0.16 or later).
- `database/erd.png` / `database/erd.drawio`: the ERD in crow's-foot notation (rebuild with `node database/erd-generate.js database/erd.drawio`).
- `database/queries.sql`: practice queries with their expected results.

To run SQL against the local database while the app runs:

1. Open http://localhost:8080/h2-console
2. JDBC URL `jdbc:h2:file:./data/sorsdb`, user `sa`, password empty, then **Connect**.

The console is switched off on Render. To start again from the clean sample data, run
`reset-db.bat` (or `./reset-db.sh`): it stops the app, deletes `backend/data/sorsdb.mv.db` and starts it again.

## Tests

```
cd backend
mvnw test
```

TC-01 to TC-11 cover login with OTP, RBAC, JWT and bcrypt, foreign key integrity, retries and
the DLQ with a mocked Brevo API, caching, the registration window and duplicate rules, an
end-to-end apply-and-approve flow, and log masking. TC-12 covers field-by-field input
validation, TC-13 the My Account page, and TC-14 the officer roles (one officer account per
organization, Editor-in-Chief only for the publication, each officer limited to their own organization), and TC-15 the news articles (original
publish dates, newest first, and the optional link back to the original Facebook post). TC-16 shows the database itself rejecting bad rows through its named
CHECK rules (year level, student details, categories, registration dates, review status).

## Demo accounts

Log in with the student ID or the email. Accounts with made-up `@uep.edu.ph` inboxes are
marked as demo accounts in the database and sign in **without a login code**. The two accounts
whose email comes from `SEED_STUDENT_EMAIL` / `SEED_PIO_EMAIL` use real team inboxes and get a
6-digit code by email, to show the two-step login. Accounts made through sign-up or by the
admin always get a code.

| Role | Student ID | Email | Password | Login code |
|---|---|---|---|---|
| Admin (email only: the admin is not a student, so it has no student ID) | — | admin@uep.edu.ph | Admin@1234 | No code |
| Editor-in-Chief (The Pillar) | 240127 | editorinchief@uep.edu.ph | Editor@1234 | No code |
| PIO (Balangaw) | 240124 | `SEED_PIO_EMAIL` (default pio@uep.edu.ph) | Pio@12345 | Emailed |
| PIO (Red Cross Youth) | 240125 | pio.redcross@uep.edu.ph | Pio@12345 | No code |
| Student (has sample applications) | 240126 | student2@uep.edu.ph | Student@1234 | No code |
| Student | 240123 | `SEED_STUDENT_EMAIL` (default student@uep.edu.ph) | Student@1234 | Emailed |

Every other organization also has a PIO demo account (password `Pio@12345`, no code):

| Organization | PIO | Student ID | Email |
|---|---|---|---|
| University Performing Arts Organization (UPAO) | Bea Flores | 240128 | pio.upao@uep.edu.ph |
| Campus Ministry Organization (CMO) | Joshua Garcia | 240129 | pio.cmo@uep.edu.ph |
| Eagle Scout Organization of Northern Samar (ESANAS) | Kyla Ramirez | 240130 | pio.esanas@uep.edu.ph |
| Bayanihan Youth For Peace | Miguel Navarro | 240131 | pio.bayanihan@uep.edu.ph |
| Upsilon Phi Sigma | Rafael Lim | 240132 | pio.upsilon@uep.edu.ph |
| CFC-Youth for Christ | Daniel Santiago | 240133 | pio.cfc@uep.edu.ph |
| Leyte Samar Student Organization (LEYSAM) | Camille Ocampo | 240134 | pio.leysam@uep.edu.ph |
| Sinag ng Hilaga | Andrea Salazar | 240135 | pio.sinag@uep.edu.ph |
| Kappa Nu Gamma | Bianca Rivera | 240136 | pio.kappa@uep.edu.ph |
| Physical Education Student Association (PESA) | Jerome Pascual | 240137 | pio.pesa@uep.edu.ph |

`DEMO_SKIP_OTP_EMAILS` still works for extra addresses, but the demo accounts no longer need it.

Registration is open for most organizations, closed for Kappa Nu Gamma, and opens in two
weeks for PESA, so every case can be shown in the demo.
