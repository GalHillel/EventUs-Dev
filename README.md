![EventUs. Find your people, one event at a time. Two phones show the Discover screen and the page of an event.](docs/media/banner.webp)

<p align="center">
  <a href="https://github.com/GalHillel/EventUs-Dev/actions/workflows/ci.yml"><img src="https://github.com/GalHillel/EventUs-Dev/actions/workflows/ci.yml/badge.svg?branch=main" alt="CI"></a>
  <a href="https://github.com/GalHillel/EventUs-Dev/releases/latest"><img src="https://img.shields.io/github/v/release/GalHillel/EventUs-Dev?color=0A6C9C" alt="Release"></a>
  <img src="https://img.shields.io/badge/Android-7.0%2B-2E8B5C" alt="Android 7.0 or newer">
  <img src="https://img.shields.io/badge/NestJS-11-C21C70" alt="NestJS 11">
  <img src="https://img.shields.io/badge/MongoDB-7-174A40" alt="MongoDB 7">
</p>

<p align="center">
  <a href="#quick-start">Quick start</a> &nbsp;&nbsp; <a href="#what-it-does">What it does</a> &nbsp;&nbsp; <a href="#how-it-works">How it works</a> &nbsp;&nbsp; <a href="#engineering-decisions">Decisions</a> &nbsp;&nbsp; <a href="#tests">Tests</a> &nbsp;&nbsp; <a href="#limits">Limits</a>
</p>

EventUs is an Android app for small events. Participants find an event and join it. Organizers publish events, approve who comes, and write to everyone at once. The app is native Java, the API is NestJS, and the data lives in MongoDB.

<p align="center"><img src="docs/media/demo.gif" width="800" alt="The real app: scrolling through upcoming events, searching for harbor, joining a workshop, and an organizer who accepts two requests."></p>

<p align="center"><sub>Recorded from the app with demo data. <a href="https://github.com/GalHillel/EventUs-Dev/releases/latest/download/eventus-showcase.mp4">Watch every feature</a> (84 seconds, no sound).</sub></p>

## Quick start

**1. Start the API and the database.** You need [Docker](https://docs.docker.com/get-docker/). The first start also creates demo data.

```bash
git clone https://github.com/GalHillel/EventUs-Dev.git
cd EventUs-Dev
docker compose up --build --wait
```

The API is now at http://localhost:3000, with interactive documentation at http://localhost:3000/docs.

**2. Run the app.** Open the `frontend` folder in Android Studio and press Run with an emulator. Or, with an emulator that is already running and JDK 17:

```bash
cd frontend
./gradlew installDebug
```

**3. Log in.** Debug builds have two buttons that fill in a demo account. The password of both is `eventus-demo`.

| Account | Role | Try this |
| --- | --- | --- |
| `adam@example.com` | Participant | Search for *harbor*, join an event, ask to join the Chef's Table, rate a past event |
| `maya@example.com` | Organizer | Accept the people who wait for the Chef's Table, publish an event, answer a message |

<details>
<summary><b>A real phone, demo data from scratch, and running without Docker</b></summary>

**Phone on a USB cable**

```bash
adb reverse tcp:3000 tcp:3000
./gradlew installDebug -PeventusApiUrl=http://localhost:3000/
```

**Reset the demo data.** This deletes everything in the local database.

```bash
docker compose exec api node dist/seed.js --reset
```

**The API with live reload.** You need Node 22. MongoDB can stay in Docker.

```bash
docker compose up -d mongo
cd backend/event-us
npm ci
npm run seed
npm run start:dev
```

Settings are environment variables, listed in [.env.example](backend/event-us/.env.example). In production the API does not start without `JWT_SECRET`.

</details>

## What it does

### Find an event and join it

Upcoming events come soonest first, and the search runs while you type. An open event takes one tap.

![Four screens: search results for harbor, a workshop page, the same page after joining, and My events.](docs/media/participant.webp)

### Private events

The organizer approves every request. Until then the API does not send the guest list, so there is nothing to hide in the app.

![Four screens: a private event, the request sent, the list of requests on the organizer's phone, and the list after one was accepted.](docs/media/private.webp)

### Host, message and rate

An organizer publishes with one form and sees every open request on the list of events. After an event each guest can rate it once, and the average appears on the organizer's profile.

![Four screens: the organizer's events, the form for a new event, the published event, and an organizer's profile with a rating of 4.4.](docs/media/organizer.webp)

### Light and dark

There are no stock pictures. The cover of each event is the folded ribbon of the logo, drawn by the app from the id of the event, so every phone shows the same one.

![Four screens in dark mode: Discover, an event, the organizer's events, and a profile.](docs/media/dark.webp)

## How it works

![The Android app has activities and fragments, view models, a worker pool, and one HTTP layer. The API has a request log, an authentication guard, validation, controllers and services. MongoDB has four collections.](docs/media/architecture.svg)

Follow one request, from the tap to the database and back:

![A participant asks to join a private event. The API takes the identity from the token and runs one conditional update. The organizer accepts, and only then the participant gets the guest list.](docs/media/join-flow.svg)

| Part | Built with |
| --- | --- |
| App | Java 11, Material 3, ViewModel and LiveData, Navigation, ViewPager2, OkHttp, Gson, Glide. Android 7.0 and newer |
| API | TypeScript, NestJS 11, Mongoose 9, class-validator, JWT, scrypt, Swagger |
| Data | MongoDB 7 |
| Delivery | Docker Compose, GitHub Actions, and a [Kubernetes lab](docs/DEVOPS.md) with Terraform, Ansible, Jenkins and Elasticsearch |

## Engineering decisions

**One atomic update instead of read, check and save.** Joining is a single `updateOne` that matches only if the person is not in the event yet. Rating is one aggregation-pipeline update that changes the average and removes the voter. Two requests at the same moment cannot both succeed, and the tests send them in parallel to prove it. [event.service.ts](backend/event-us/src/modules/event/event.service.ts)

**Closed by default.** A global guard rejects every request without a valid token, unless the route is marked `@Public()`. Who you are comes from the token, never from the body. [auth.ts](backend/event-us/src/common/auth.ts)

**The server decides what you may see.** The API filters the guest list for each caller. Organizers see everyone, guests see who was accepted, and outsiders of a private event see only the organizer.

**Screens that survive Android.** Requests run on a worker pool, results arrive only while the screen is visible, and view models keep the state through a rotation. [Async.java](frontend/app/src/main/java/com/example/eventus/data/Async.java)

**A link on both sides.** An event stores its people and a user stores their events, so both questions are answered by id. The price is two writes without a transaction. [Architecture](docs/ARCHITECTURE.md) explains the order and what happens if the second one fails.

## Tests

```bash
cd backend/event-us
npm test              # 9 unit tests
npm run test:e2e      # 22 tests against a real MongoDB, needs docker compose up
cd ../../frontend
./gradlew testDebugUnitTest   # 9 unit tests
```

The end-to-end tests cover sign-in, permissions, a private event from request to approval, parallel joins and ratings, messages and uploads. [CI](.github/workflows/ci.yml) runs all of them on every push to `main`, builds the app, runs the quick start above, and validates the Terraform files. The screens have no automated UI tests.

## Documentation

- [Architecture](docs/ARCHITECTURE.md): the data model, the order of writes, and what would change for many more users
- [API](docs/API.md): every endpoint and who may call it
- [DevOps lab](docs/DEVOPS.md): K3s, Jenkins, log shipping, and a job that rolls back a bad release by itself

## Limits

- Sessions last seven days and cannot be revoked. There is no rate limit on the sign-in and no password recovery.
- There are no push notifications. A screen loads fresh data each time it appears.
- The search returns up to 50 events, and lists have no pages yet.
- A participant leaves the event when they rate it, so the app keeps no history of who attended.
- It runs locally and in the lab. There is no hosted server and no store listing.

## Where it comes from

EventUs started in 2024 as a university team project by [zivm20](https://github.com/zivm20), [GalHillel](https://github.com/GalHillel) and [ydilmoni](https://github.com/ydilmoni), in [zivm20/EventUs](https://github.com/zivm20/EventUs). This repository is Gal Hillel's continuation: the DevOps lab in September 2026, then version 2.0 in December with a new interface, real authentication and tests.

Since version 2.0 the repository is managed with [Deep](https://github.com/GalHillel/Deep), a version control system that I wrote in Python. It reads and writes the same history as Git, so cloning and contributing work as usual.

The original project has no license file, so this one has none either: the code is here to read and to run. The [Figtree](frontend/app/src/main/assets/licenses/Figtree-OFL.txt) font is under the SIL Open Font License.
