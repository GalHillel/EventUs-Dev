# API

Run the server and open http://localhost:3000/docs for schemas and a form for each call. Every route needs `Authorization: Bearer <token>`, except the ones marked *public*. Dates are ISO 8601 in UTC.

```bash
curl -s http://localhost:3000/users/login -H 'Content-Type: application/json' \
  -d '{"email":"adam@example.com","password":"eventus-demo","user_type":"Participant"}'
```

| Route | What it does | Who |
| --- | --- | --- |
| `POST /users/register` | Creates an account and returns `{ token, user }` | public |
| `POST /users/login` | Returns `{ token, user }` | public |
| `GET /users/search?name=` | Finds people by part of a name | signed in |
| `GET /users/:id/display`, `/profile` | Name, type and picture, with or without the bio | signed in |
| `GET /users/:id/events` | The events of a user | the user, or anyone for an organizer |
| `PATCH /users/:id/edit` | Changes the profile. A new password needs the old one | the user |
| `PATCH /users/:id/rate` | Rates an event that ended, once | a guest |
| `PATCH /users/:id/exitEvent` | Leaves, cancels a request, or removes someone | the user, or the organizer |
| `GET /users/:id/messages`, `/messageField` | The inbox, and which messages were read | the user |
| `PATCH /users/:id/removeMessage` | Removes a message from the inbox | the user |
| `GET /events/search?q=` | Upcoming events, up to 50. Without `q`, all of them | signed in |
| `GET /events/:id/info`, `/users` | One event and its people, filtered for the caller | signed in |
| `POST /events/create` | Publishes an event | organizers |
| `PATCH /events/:id/joinEvent` | Joins, or asks to join a private event | participants |
| `PATCH /events/:id/acceptuser` | Accepts a request | the organizer of the event |
| `PATCH /events/:id/edit`, `DELETE /events/:id` | Changes or deletes an event | the organizer of the event |
| `POST /messages` | Sends to up to 500 people | signed in |
| `GET /messages/:id/info` | One message. Marks it as read | sender and receivers |
| `POST /profilepics`, `GET /profilepics/:id` | Uploads or returns a PNG or JPEG, up to 1 MB | signed in |
| `GET /health/live`, `/health/ready` | For probes | public |

Errors look like `{ "statusCode": 409, "message": "You already joined" }`. For an invalid form, `message` is a list.

| Status | Meaning |
| --- | --- |
| 400 | The request is malformed |
| 401 | No token, or the session ended |
| 403 | Signed in, but not allowed |
| 404 | It does not exist |
| 409 | It conflicts with the current state |
