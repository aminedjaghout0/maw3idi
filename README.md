# 📅 Maw3idi — Appointment & Booking Platform

**Maw3idi** (موعدي — *"my appointment"*) is a **multi-tenant booking
platform for local businesses**: salons, doctors, tutors, auto-écoles,
gyms. A business registers, gets a public booking page at its own URL,
and its clients book appointments online — no phone calls, no lost
clients. The owner manages everything from a secure dashboard API.

Built as a real product, not just a demo: the goal is to put it in front
of real businesses.

- **Live API docs:** Swagger UI at `/swagger-ui.html` when running
- **Backend:** Java 21 · Spring Boot 3.4 (Web, Data JPA, Security, Validation)
- **Auth:** JWT (stateless, 24 h tokens, BCrypt-hashed passwords)
- **Data:** PostgreSQL in production · H2 in-memory in dev (zero setup)
- **Docs & tests:** OpenAPI (springdoc) · JUnit 5 — unit + full end-to-end API tests
- **Deploy:** Dockerfile + docker-compose (one command)

## Why it's a real SaaS

| Concern | How Maw3idi solves it |
|---|---|
| Many businesses, one system | **Multi-tenant by design** — every entity is scoped by `Business`; all owner queries fetch by `(businessId, id)`, so tenant data can never leak |
| Double bookings | Availability is computed from opening hours + active appointments, and **re-checked inside the booking transaction** — a racing client gets `409 Conflict`, never a double booking |
| Who can book | Anyone: the public API needs no account — only the business does |
| API quality | RFC 9457 Problem Details errors, bean validation on every input, Swagger documented, 40+ tests |

## API in 30 seconds

**Public (a business's clients):**

```http
GET  /api/public/salon-nour                                  # business page + services
GET  /api/public/salon-nour/availability?serviceId=1&date=2026-12-10
POST /api/public/salon-nour/appointments                     # book (returns 201, or 409 if taken)
```

**Owner (JWT-protected dashboard):**

```http
POST /api/auth/register        # creates business + owner, returns JWT
POST /api/auth/login
GET  /api/me                   # profile          PUT /api/me
GET  /api/services             # CRUD services    POST / PUT / DELETE /api/services
GET  /api/business-hours       # weekly hours     PUT (7 entries, null = closed)
GET  /api/appointments         # inbox            PATCH /api/appointments/{id}/status
GET  /api/dashboard/summary    # today / pending / next 7 days / services
```

Interactive documentation with the *Authorize* button pre-wired:
run the app and open **http://localhost:8080/swagger-ui.html**.

## Run it

**Development (H2, nothing to install):**

```bash
mvn spring-boot:run     # API on :8080 (in-memory H2, zero setup)
mvn test                # 40+ tests: unit + full booking-flow integration
```

**Production (PostgreSQL + Docker):**

```bash
export DATABASE_URL=jdbc:postgresql://... DATABASE_USERNAME=... \
       DATABASE_PASSWORD=... JWT_SECRET=...
docker compose up --build
```

## 🔴 LIVE deployment

- **Web UI:** https://maw3idi-kappa.vercel.app (Vercel, static)
- **API:** https://maw3idi-mxaz.onrender.com (Render, Docker, free tier — sleeps after ~15 min idle)
- **Interactive docs:** https://maw3idi-mxaz.onrender.com/swagger-ui.html
- Live example business: [`Salon Nour`](https://maw3idi-kappa.vercel.app/booking?slug=salon-nour) · businesses register themselves at [/register.html](https://maw3idi-kappa.vercel.app/register.html)

## Deploy (free tier: API on Render, UI on Vercel)

Vercel cannot run Java, so the app deploys split — the standard
SaaS architecture:

| Part | Where | What |
|------|-------|------|
| **API** (Spring Boot + PostgreSQL) | [Render](https://render.com) — free web service | Deploy from GitHub with the included `Dockerfile`; add a PostgreSQL database (Render or Supabase free tier). Set env: `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`, `JWT_SECRET`, `CORS_ALLOWED_ORIGINS=https://<your-vercel-url>`. No profile flag needed — the app switches to PostgreSQL automatically when `DATABASE_URL` is set |
| **Web UI** (booking page + dashboard) | [Vercel](https://vercel.com) — free static site | Import the repo, set **Root Directory** = `frontend`; then paste the Render API URL into `frontend/config.js` |

The UI reads its API base from `config.js` (`window.MAW3IDI_API`),
so both surfaces stay deployable independently, and the CORS config
(`app.cors.allowed-origins`) keeps the browser side secure.

## Design decisions worth reading

- **Availability is pure logic** (`AvailabilityCalculator`): a fixed
  15-minute grid, the whole service must fit before closing, cancelled
  appointments free their slot, bookings can't cross midnight. Because
  it's pure, it's exhaustively unit-tested (closed days, back-to-back
  bookings, full-day services…).
- **Deleting a service deactivates it** instead of deleting — past
  appointments keep their meaning (history-safe soft delete).
- **Cancelled ≠ deleted:** status transitions are explicit
  (PENDING → CONFIRMED / CANCELLED), and cancelled slots become
  bookable again automatically.
- **Errors speak RFC 9457:** every failure returns
  `{title, status, detail, errors}` — consistent for any frontend.

## Roadmap

- [ ] Email/WhatsApp confirmation notifications
- [ ] Public booking page (frontend) + embeddable widget
- [ ] Stripe/CIB Edahabia payments & deposits
- [ ] Working-days exceptions (holidays, one-off closures)
- [ ] Multi-staff support (each member has their own calendar)

## Author

**Mohamed Amin Djaghout** — Computer Science student @ University of
Guelma, building a portfolio in Backend Development & SaaS.

📧 aminedjaghout0@gmail.com · 🔗 [github.com/aminedjaghout0](https://github.com/aminedjaghout0)
