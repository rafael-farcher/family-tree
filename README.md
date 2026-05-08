# Wendy's Family Tree

A full-stack horse management application built around a family-tree
visualisation: search and manage horses and owners, upload images, and
explore arbitrary-depth ancestry. Implemented end-to-end as the
individual assignment for TU Wien's *Software Engineering Project* course.

## Highlights

- **Layered Spring Boot backend** — REST → Service (+ Validator) → JDBC DAO,
  with mappers, DTOs and a centralised `ApplicationExceptionHandler`
  translating domain exceptions into HTTP responses.
- **Family-tree traversal** — a single `GET /horses/{id}/familytree?generations=n`
  call assembles the ancestry graph with a configurable depth bound,
  cycle protection, and stable serialization of shared ancestors.
- **Image upload** — multipart `POST/PATCH` endpoints persist binaries
  in the database with content-type and a monotonic `image_version`
  used for cache-busting on the client.
- **Reactive Angular UI** — typed services, RxJS-powered search with a
  reusable autocomplete component, route-driven create/edit/detail
  flows, and toastr-based feedback.
- **Validated everywhere** — server-side `HorseValidator` /
  `OwnerValidator` enforce business rules; clients never need to be
  trusted for correctness.
- **Tests at every layer** — JUnit 5 covering persistence, service,
  and REST tiers.
- **Quality gates** — Checkstyle on every Maven build, ESLint on the
  frontend, and a GitLab CI pipeline running both.

## Tech stack

| Layer    | Stack                                                                 |
|----------|-----------------------------------------------------------------------|
| Backend  | Java 25, Spring Boot 4.0, Spring MVC, Spring JDBC, H2, JUnit 5         |
| Frontend | Angular 21, TypeScript 5.9, RxJS 7, Bootstrap 5, ngx-toastr            |
| Tooling  | Maven 3.9, npm, Checkstyle, ESLint, GitLab CI                          |

## Architecture

```
┌──────────────┐    HTTP/JSON + multipart    ┌─────────────────────────────┐
│  Angular 21  │ ─────────────────────────▶  │  Spring Boot REST endpoints │
│   (SPA)      │                             │   /horses, /owners          │
└──────────────┘                             └────────────┬────────────────┘
                                                          │
                                              Service layer (+ Validators)
                                                          │
                                                JDBC DAO ──┴── H2 (file)
```

Domain entities are immutable Java `record`s; cross-layer translation
goes through dedicated mappers, keeping persistence types out of the
REST surface.

## Feature overview

**Horses** — list, full-text/partial search by name, description,
date-of-birth bound, sex, and owner; create, edit, delete; upload and
serve images; render an N-generation family tree with shared-ancestor
detection.

**Owners** — list, search, create; reusable autocomplete picker reused
inside horse forms.

## Running it locally

Requires the toolchain pinned in `.tool-versions` (Node 24, JDK 25,
Maven 3.9 — `asdf install` or your preferred version manager).

```bash
# backend (http://localhost:8080)
cd backend
mvn spring-boot:run

# frontend (http://localhost:4200)
cd frontend
npm ci
npm start
```

The H2 database is file-backed (`backend/wendydb.*`) and is initialised
from `src/main/resources/sql/createSchema.sql` on first startup. The
H2 web console is exposed at `http://localhost:8080/h2-console`.

## Testing & quality

```bash
# backend: JUnit + Checkstyle (Checkstyle is a build phase, not optional)
cd backend && mvn clean install

# frontend: type-check, build, and lint
cd frontend && npm run build && npm run lint
```

The same commands run on every push via `.gitlab-ci.yml`.

## Repository layout

```
backend/   Spring Boot service — REST, service, persistence, validation, tests
frontend/  Angular SPA — components, services, DTOs, routing
.gitlab-ci.yml   CI pipeline: backend mvn install + frontend build & lint
```

---

### Assignment context

Submitted for TU Wien SEPR — *Individual Assignment*.
Matrikelnummer: 12013936 · Author: Rafael Farcher

#### Time log

| Date     | Hours | Stories                       |
|----------|-------|-------------------------------|
| 11.03.26 | 2.0   | Setup                         |
| 12.03.26 | 4.0   | US1, US2, US5                 |
| 13.03.26 | 4.5   | US3, US5, TS15                |
| 14.03.26 | 9.5   | US6, US7, US8, TS12, TS22     |
| 16.03.26 | 7.0   | US4                           |
| 19.03.26 | 8.5   | US9, TS12                     |
| 20.03.26 | 3.5   | TS28, TS13, TS10, TS15, TS20  |
| 21.03.26 | 4.5   | TS20, US6, US1, TS11          |
| **Total**| **43.5** |                            |
