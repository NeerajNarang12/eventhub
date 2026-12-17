# EventHub: Event Ticket Booking Platform

Full-stack booking app built with **Java 17, Spring Boot 3, React, MySQL and Docker**.
Users browse and book events; admins publish events and watch bookings and revenue.

## Highlights
- **No overbooking under concurrency.** Booking locks the event row (`SELECT ... FOR UPDATE`) inside a transaction. `BookingConcurrencyTest` fires 50 threads at 10 seats and asserts exactly 10 succeed.
- **JWT authentication** with BCrypt passwords and role-based access (`USER` / `ADMIN`) enforced with `@PreAuthorize`.
- **Clean layering:** controller, service, repository, DTOs (entities never leave the service layer).
- **Global exception handling** with consistent JSON errors (400 / 401 / 404 / 409) and bean validation.
- **Flyway** migrations, **pagination and search**, **Swagger UI** at `/swagger-ui.html`.
- **Docker Compose** brings up MySQL, backend and frontend with one command. **GitHub Actions** runs tests and the build.

## Run it
**With Docker:** `docker compose up --build`, then open http://localhost:3000

**Locally:**
```bash
# backend (needs Java 17, Maven, MySQL running on 3306 with user root/root)
cd backend && mvn spring-boot:run
# frontend
cd frontend && npm install && npm run dev      # http://localhost:5173
```
Demo admin: `admin@eventhub.com` / `admin123` (change before deploying). Sample events are seeded on first start.

## API
| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/auth/register`, `/api/auth/login` | public |
| GET | `/api/events?q=&page=&size=`, `/api/events/{id}` | public |
| POST / PUT | `/api/events`, `/api/events/{id}` | admin |
| POST | `/api/bookings` | user |
| GET | `/api/bookings/my` | user |
| DELETE | `/api/bookings/{id}` (cancel, restores seats) | owner |
| GET | `/api/bookings/admin/all`, `/api/bookings/admin/stats` | admin |

## Design notes
- Booking uses a **pessimistic lock** because contention on a hot event is expected and a retry-free flow is simpler to reason about. Cancellation uses an atomic `UPDATE ... SET available_seats = available_seats + n`.
- Tests run on H2 in MySQL mode; production uses MySQL with `ddl-auto=validate` and Flyway owning the schema.

## Deploy
Backend on Render/Railway (set `DB_URL`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET`, `CORS_ORIGIN`), frontend on Vercel (set `VITE_API_URL` to the backend URL + `/api`).

## Ideas to extend
Payment integration (Razorpay test mode), email confirmations, seat maps, Redis caching for the event list, refresh tokens.
