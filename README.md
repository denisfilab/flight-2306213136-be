# Flight Module Backend

This is the backend for my flight module project for the Enterprise Information System Architecture course at my college.

The project was built as part of a larger travel-system assignment where different modules were developed separately and then integrated with each other. I owned the flight module, so this backend handles the API and business logic for flights, airplanes, passengers, seats, and bookings. The module was designed so other modules could call its API, and so the flight frontend could consume it as a separate service.

## Related Repositories

- Frontend: https://github.com/denisfilab/flight-2306213136-fe
- Backend: https://github.com/denisfilab/flight-2306213136-be

## What This API Does

- Manages flight data, including routes, airlines, airplane assignment, schedule, baggage allowance, gate, and terminal.
- Handles airplane registration and soft deletion rules.
- Creates one-way and two-way flight bookings.
- Tracks passenger and seat assignment for each booking.
- Validates booking rules such as available seats, passenger count, flight status, and cancelled flights.
- Updates flight status based on schedule and business rules.
- Provides booking statistics for dashboard/reporting use.
- Exposes REST endpoints for the frontend and for integration with other modules.

## Tech Stack

- Java 21
- Spring Boot
- Spring Web
- Spring Data JPA / Hibernate
- PostgreSQL
- H2 for local/test-style usage
- Gradle
- JUnit
- Mockito
- JaCoCo
- Postman
- JMeter

## API Areas

The main API routes are grouped around:

- `/api/flights`
- `/api/bookings`
- `/api/airplanes`
- `/api/airlines`
- `/api/airports`
- `/api/passengers`
- `/api/seats`

The frontend talks to these routes through its TypeScript service layer.

## Testing and Validation

The backend includes unit tests for service-layer logic such as creating flights, validating booking rules, cancelling flights, handling seats, and mapping flight statuses.

I also used Postman and JMeter while building and validating the API. I developed EJMeter and created EJMeter and Postman, along with other tools.

## Running Locally

Copy the example environment file:

```sh
cp .env.example .env
```

Then adjust the database values in `.env` for your local PostgreSQL setup.

Run the app:

```sh
./gradlew bootRun
```

Run tests:

```sh
./gradlew test
```

## Notes

This repo only contains the flight backend. The Vue frontend is in the frontend repository linked above. In the full course project, this module was intended to be integrated with other separately owned modules, so the API contract and shared session/auth flow were important parts of the work.
