# Invoice Rejection Replay

Replay a corrected sample invoice and track the checks that pass before closing the rejection.

## Live demo

[Watch the walkthrough](docs/demo.webm). Start the two services below to try it. No hosted version is provided.

## Screenshots

![Replays queue](docs/screenshot.png)
![Rejection replay editor](docs/editor.png)

## Main features

- Search by title, team, reference or notes. Filter by rejection reason and stage. Sort by date, title, recorded quantity or work still needed.
- Create and edit a rejection replay with a unique reference and two checked values.
- Review completed records or export their evidence as CSV.

## Technology used

Vue, TypeScript, Java 21, Spring Boot, JDBC and H2.

## Installation instructions

Install Node.js 24, Java 21 and Maven. In `backend/`, run `mvn spring-boot:run`. From the project folder, run `npm ci` and `npm run dev`. Open the address printed by the frontend.

## Commercial licensing/contact

Contact [Amitesh2022](https://github.com/Amitesh2022) for commercial licensing.

## Business problem and users

Billing teams need to confirm a fix before retrying a structured invoice in their normal billing system. [Official background](https://einvoice.belgium.be/en/FAQ/specific-questions-about-e-invoicing).

## Key workflows

Create a rejection replay in the queue and return to update it after the review. Close the replay when every planned check passes and the notes describe what changed. This tool does not send invoices or give tax advice. Open Passed replays to see and export the result.

## Framework highlights

Vue uses Composition API state, computed lists and keyed templates.

## Java backend highlights

`GET /api/records` lists records, with query and stage filters. `POST /api/records` creates and `PUT /api/records/{id}` updates. `GET /api/health` reports API health. The service validates the completion rule and the database prevents duplicate references.

## Architecture and state flow

The queue, editor, guide and evidence have separate hash routes. The frontend calls Spring Boot through the development proxy and displays the records returned by the API. The API, service and JDBC store are separate. Records are stored in H2 and survive a reload.

## Accessibility and responsive behaviour

Forms have labels, controls have a visible keyboard focus, and messages announce saves and errors. The queue and filter controls stack on small screens.

## Verification commands

- `npm test`, `npm run lint --if-present`, `npm run build`.
- In `backend/`, run `mvn verify`.

## Structure

- `src/`: pages, state and frontend tests.
- `backend/`: Java API, validation, data store and tests.
- `docs/`: screenshots and walkthrough.

## Tradeoffs

This sample uses fictional records in one local workspace. It has no accounts or live integrations.

## Roadmap

Add fixture version history and an export for billing test evidence.
