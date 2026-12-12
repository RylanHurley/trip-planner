# Trip Planner

Plan group trips without the group-chat chaos: make a private group, share one invite link, add trips, and see who's in and what it costs before the commit deadline.

> **Live app:** https://trip-planner-sqxd.onrender.com

<p>
  <img src="docs/group-page.png" alt="Group page with trips and an add-trip form" width="300">
  <img src="docs/trip-page.png" alt="Trip page with who's in, costs, and an I'm in button" width="300">
</p>

## Features
- **Private groups via invite link.** Each group gets an unguessable UUID token; anyone with the link can see the group, nobody else can find it.
- **Organizer link.** The creator also gets a private organizer link (a second UUID). Only that link can add trips and costs; the invite link can view and join.
- **Trips** with dates, a target group size, and a commit deadline.
- **"I'm in"**: people join a trip by name (duplicate names blocked). The page shows "4 of 6 in" and flips to **"The trip is on!"** when the target is hit.
- **Commit deadline**: joining closes after the deadline day.
- **Costs** per trip: either **split** (lodging, gas: divided between everyone) or **each** (lift tickets: everyone pays their own).
- Mobile-first layout, because trips get planned from phones.

## Tech
Java 21 · Spring Boot · Spring MVC + Thymeleaf · Spring Data JPA / Hibernate · H2 (dev) / PostgreSQL (prod) · JUnit · Docker

## Design decisions
- **UUID invite tokens** with a unique database constraint, so links can't be guessed or collide.
- **`BigDecimal` for money.** `double` stores numbers in binary, so 0.1 + 0.2 = 0.30000000000000004; money has to be exact.
- **Server-side validation.** Browser `maxlength`/`min` only help honest users, so the server re-checks name lengths, group size, and that the commit deadline is before the trip starts.
- **Access check on every trip URL.** A trip id from the URL is only used if that trip belongs to the group in the invite token, so changing the id in the URL can't open another group's trip.
- **Testable time.** `Trip.isCommitOpen(LocalDate today)` takes the date as a parameter instead of calling `LocalDate.now()` inside, so a plain unit test can check the deadline day exactly.
- **Secrets stay out of Git.** Production database settings come from environment variables (`application-prod.properties`).

## Users and what I wrote myself

**Who uses it (as of Dec 10, 2026)**
- Two friends have used it to plan real trips, and I use it too. No strangers yet.
- A friend asked to see what each person pays per cost item, so clicking a person's total now shows the breakdown (commit 6d49c76, Dec 9).

**How it was built**
- Built with Claude Code. Claude wrote most of the code, Docker setup, CI, and the price table.
- I came up with the idea and made the product decisions (private invite links with no accounts, split vs. each costs), set up the Render and Neon accounts and deployed it, tested it, and found bugs.
- Code I wrote with little help: `spotsLeft`, past-date rejection, `costCount`, and a merge-conflict fix. Code I wrote with heavy help: `perPerson`, the JSON endpoint, edit cost, join/leave.
- I'm rebuilding pieces from a blank file to learn them.
- Tests: 31 JUnit and MockMvc tests (counted Dec 10); many were written by Claude.

## Run it locally
```bash
./mvnw spring-boot:run
```
Then open http://localhost:8080. Tests: `./mvnw test`

## Roadmap
- [x] Per-person cost: split total ÷ people in + each costs, and a price-by-group-size table
- [x] Deploy (Render + Neon) and add the live link here
- [ ] Settle up: fewest payments to square everyone up
- [ ] Links on costs (Airbnb, tickets) so people can pay what's needed
