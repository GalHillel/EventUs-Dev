# Architecture

## Data model

![Four collections: users, userevents, messages and profilepics, with the ids that connect them.](media/data-model.svg)

**People of an event are a map inside the event**, from user id to "accepted". One document answers who is coming and who waits, and one update changes it atomically. This fits small events. An event with many thousands of guests would make one document large and busy, and would need a separate collection of participations.

**Inbox state is a map inside the user**, from message id to "read". A message to 200 people is stored once, and each person has an own state.

**Indexes** exist for what the app asks: a unique index on email and account type, which also stops two sign-ups at the same moment, and an index on the date of an event for Discover.

`attendents` is the spelling of the first version. It stays because the stored data and the API use it.

## The order of two writes

Joining changes two documents: the event, then the user's list. The event comes first, because it decides: its conditional update can refuse. The second write uses `$addToSet`, and removals use `$pull`, so repeating one is harmless.

If the process stops between the two, the person is in the event but does not see it under My events. Leaving and joining again repairs it. With a replica set, a transaction would close this gap. A single MongoDB server, as in Docker Compose, does not support transactions.

## Life of a request

1. `requestLog` writes one JSON line when the response ends, without the query string.
2. `AuthGuard` verifies the token and puts the caller on the request.
3. `ValidationPipe` builds the DTO. It rejects wrong types and drops unknown fields, so `{"password": {"$ne": ""}}` ends with 400 and a client cannot set its own account type.
4. The controller checks what depends only on the route, for example that a profile belongs to the caller.
5. The service checks what depends on the data, for example that the caller organizes this event, and runs the update.

## The app

`Http` sends a request and turns an error into a sentence for the user. `Database` has one method for each API call. `Async` runs it on a pool of four threads and returns to the main thread. View models hold a `Load`, which is loading, an error, or data, and the screens show it. After a change the event loads again, because the server decides what is true.

`Session` keeps the user and the token in private storage, outside backups. A 401 from any request ends the session and opens the start screen.

## Many more users

In this order, when measurements ask for it:

1. Pages for every list, and a limit on sign-in attempts.
2. A text index or a search service. The current search cannot use an index, because it matches the middle of a word.
3. Profile pictures in object storage behind a CDN instead of MongoDB.
4. A collection of participations instead of the map, with transactions on a replica set.
5. Push notifications through a queue, so that a message to a large event does not hold a request.

The API keeps no state between requests, so more replicas need only a shared `JWT_SECRET`.
