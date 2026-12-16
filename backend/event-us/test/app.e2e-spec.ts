import { INestApplication } from '@nestjs/common';
import { getConnectionToken } from '@nestjs/mongoose';
import { Test } from '@nestjs/testing';
import { Connection } from 'mongoose';
import * as request from 'supertest';

process.env.LOG = 'off';
process.env.MONGODB_URI = process.env.TEST_MONGODB_URI || 'mongodb://127.0.0.1:27017/EventUsTest';
import { AppModule } from '../src/app.module';
import { configureApp } from '../src/app.setup';

const PASSWORD = 'a-test-password';
const inDays = (days: number) => new Date(Date.now() + days * 86_400_000).toISOString();

interface Account {
  id: string;
  token: string;
}

describe('EventUs API', () => {
  let app: INestApplication;
  let db: Connection;
  let organizer: Account;
  let rival: Account;
  let guest: Account;
  let other: Account;

  const call = (method: 'get' | 'post' | 'patch' | 'delete', path: string, as?: Account) => {
    const req = request(app.getHttpServer())[method](path);
    return as ? req.set('Authorization', `Bearer ${as.token}`) : req;
  };

  const register = async (name: string, user_type: string): Promise<Account> => {
    const email = `${name.toLowerCase()}@example.com`;
    const res = await call('post', '/users/register').send({ name, email, password: PASSWORD, user_type }).expect(201);
    return { id: res.body.user._id, token: res.body.token };
  };

  const createEvent = async (fields: Record<string, unknown> = {}): Promise<string> => {
    const event = { name: 'Rooftop jazz night', date: inDays(3), location: 'The Loft', ...fields };
    return (await call('post', '/events/create', organizer).send(event).expect(201)).body._id;
  };

  /** The API refuses events in the past, so the test moves the date in the database. */
  const endEvent = (id: string) =>
    db.collection('userevents').updateOne(
      { name: { $exists: true }, _id: db.base.mongo.ObjectId.createFromHexString(id) },
      {
        $set: { date: new Date(Date.now() - 1000) },
      },
    );

  beforeAll(async () => {
    const module = await Test.createTestingModule({ imports: [AppModule] }).compile();
    app = module.createNestApplication({ logger: false });
    configureApp(app);
    await app.init();
    db = app.get<Connection>(getConnectionToken());
    if (!db.name.endsWith('Test')) {
      throw new Error(`Refusing to empty the database "${db.name}"`);
    }
  });

  beforeEach(async () => {
    await Promise.all(Object.values(db.collections).map((collection) => collection.deleteMany({})));
    await Promise.all(Object.values(db.models).map((model) => model.init()));
    organizer = await register('Maya', 'Organizer');
    rival = await register('Daniel', 'Organizer');
    guest = await register('Adam', 'Participant');
    other = await register('Noa', 'Participant');
  });

  afterAll(async () => {
    await db?.dropDatabase();
    await app?.close();
  });

  describe('accounts', () => {
    const login = (body: object) => call('post', '/users/login').send(body);
    const credentials = { email: 'maya@example.com', password: PASSWORD, user_type: 'Organizer' };

    it('signs in and never returns the password', async () => {
      const res = await login({ ...credentials, email: ' Maya@Example.com ' }).expect(200);
      expect(res.body.user.name).toBe('Maya');
      expect(JSON.stringify(res.body)).not.toContain('password');
    });

    it('stores a hash, not the password', async () => {
      const stored = await db.collection('users').findOne({ email: credentials.email });
      expect(stored.password).toMatch(/^[0-9a-f]{32}:[0-9a-f]{128}$/);
    });

    it('rejects a wrong password, a wrong type and a query operator', async () => {
      await login({ ...credentials, password: 'wrong' }).expect(403);
      await login({ ...credentials, user_type: 'Participant' }).expect(403);
      await login({ ...credentials, password: { $ne: 'x' } }).expect(400);
    });

    it('rejects a second account with the same email and type', async () => {
      const body = { ...credentials, name: 'Second Maya' };
      await call('post', '/users/register').send(body).expect(409);
      await call('post', '/users/register')
        .send({ ...body, user_type: 'Participant' })
        .expect(201);
    });

    it('lets one of two simultaneous sign-ups win', async () => {
      const body = { name: 'Twin', email: 'twin@example.com', password: PASSWORD, user_type: 'Participant' };
      const results = await Promise.all([1, 2].map(() => call('post', '/users/register').send(body)));
      expect(results.map((res) => res.status).sort()).toEqual([201, 409]);
    });

    it('explains what is wrong with a sign-up', async () => {
      const res = await call('post', '/users/register')
        .send({ name: 'X', email: 'no', user_type: 'Admin' })
        .expect(400);
      expect(res.body.message).toContain('Enter a valid email address');
    });

    it('changes the password only with the current one', async () => {
      const edit = (body: object) => call('patch', `/users/${organizer.id}/edit`, organizer).send(body);
      await edit({ password: 'another-password' }).expect(403);
      await edit({ password: 'another-password', oldPassword: 'wrong' }).expect(403);
      await edit({ password: 'another-password', oldPassword: PASSWORD }).expect(204);
      await login(credentials).expect(403);
      await login({ ...credentials, password: 'another-password' }).expect(200);
    });

    it('rejects null instead of treating it as a missing field', async () => {
      const edit = (path: string, body: object) => call('patch', path, organizer).send(body);
      for (const field of ['name', 'email', 'password', 'bio', 'profile_pic']) {
        await edit(`/users/${organizer.id}/edit`, { [field]: null }).expect(400);
      }
      const id = await createEvent();
      for (const field of ['name', 'date', 'location', 'description']) {
        await edit(`/events/${id}/edit`, { [field]: null }).expect(400);
      }
      await login(credentials).expect(200);
    });

    it('ignores fields a client must not set', async () => {
      await call('patch', `/users/${guest.id}/edit`, guest).send({ bio: 'Hi', user_type: 'Organizer' }).expect(204);
      const profile = await call('get', `/users/${guest.id}/profile`, guest).expect(200);
      expect(profile.body).toMatchObject({ bio: 'Hi', user_type: 'Participant' });
    });
  });

  describe('access', () => {
    it('needs a valid token', async () => {
      await call('get', '/events/search').expect(401);
      await call('get', '/events/search', { id: guest.id, token: `${guest.token}x` }).expect(401);
      await call('get', '/health/ready').expect(200);
    });

    it('keeps a private area for each user', async () => {
      await call('patch', `/users/${guest.id}/edit`, other).send({ bio: 'hacked' }).expect(403);
      await call('get', `/users/${guest.id}/messages`, other).expect(403);
      await call('get', `/users/${guest.id}/events`, other).expect(403);
      await call('get', `/users/${organizer.id}/events`, other).expect(200);
    });

    it('lets only the organizer of an event change it', async () => {
      const id = await createEvent();
      await call('patch', `/events/${id}/edit`, rival).send({ name: 'Stolen' }).expect(403);
      await call('delete', `/events/${id}`, rival).expect(403);
      await call('patch', `/events/${id}/acceptuser`, guest).send({ _id: guest.id }).expect(403);
      await call('patch', `/events/${id}/edit`, organizer).send({ name: 'Renamed' }).expect(204);
      expect((await call('get', `/events/${id}/info`, guest)).body.name).toBe('Renamed');
    });

    it('answers 400 for a malformed id and 404 for a missing one', async () => {
      await call('get', '/events/nope/info', guest).expect(400);
      await call('get', `/events/${guest.id}/info`, guest).expect(404);
    });
  });

  describe('events', () => {
    it('lets only an organizer create one, in the future', async () => {
      const event = { name: 'Picnic', date: inDays(1), location: 'The park' };
      await call('post', '/events/create', guest).send(event).expect(403);
      await call('post', '/events/create', organizer)
        .send({ ...event, date: inDays(-1) })
        .expect(400);
      await call('post', '/events/create', organizer)
        .send({ ...event, date: 'soon' })
        .expect(400);
    });

    it('finds upcoming events by part of a name or a location', async () => {
      const jazz = await createEvent({ date: inDays(5) });
      const yoga = await createEvent({ name: 'Sunrise yoga', location: 'Jaffa port' });
      await endEvent(await createEvent({ name: 'Old jazz' }));
      const search = async (q: string) =>
        (await call('get', `/events/search?q=${encodeURIComponent(q)}`, guest).expect(200)).body.map((e) => e._id);
      expect(await search('')).toEqual([yoga, jazz]);
      expect(await search('JAZZ')).toEqual([jazz]);
      expect(await search('jaffa')).toEqual([yoga]);
      expect(await search('.*')).toEqual([]);
    });

    it('lets a participant join an open event once and leave it', async () => {
      const id = await createEvent();
      const join = () => call('patch', `/events/${id}/joinEvent`, guest);
      const results = await Promise.all([join(), join()]);
      expect(results.map((res) => res.status).sort()).toEqual([204, 409]);

      const [mine] = (await call('get', `/users/${guest.id}/events`, guest)).body;
      expect(mine).toMatchObject({ _id: id, accepted: true, going: 1, creator_name: 'Maya' });
      expect(mine.pending).toBeUndefined();

      await call('patch', `/users/${guest.id}/exitEvent`, guest).send({ _id: id }).expect(204);
      expect((await call('get', `/users/${guest.id}/events`, guest)).body).toEqual([]);
    });

    it('runs a private event from request to approval', async () => {
      const id = await createEvent({ isPrivate: true });
      const people = async (as: Account) =>
        (await call('get', `/events/${id}/users`, as)).body.map((u) => u.name).sort();
      await call('patch', `/events/${id}/joinEvent`, guest).expect(204);
      await call('patch', `/events/${id}/joinEvent`, other).expect(204);
      expect(await people(guest)).toEqual(['Adam', 'Maya']);
      expect((await call('get', `/users/${organizer.id}/events`, organizer)).body[0]).toMatchObject({
        pending: 2,
        going: 0,
      });

      await call('patch', `/events/${id}/acceptuser`, organizer).send({ _id: guest.id }).expect(204);
      expect(await people(guest)).toEqual(['Adam', 'Maya']);
      expect(await people(organizer)).toEqual(['Adam', 'Maya', 'Noa']);

      await call('patch', `/users/${guest.id}/exitEvent`, other).send({ _id: id }).expect(403);
      await call('patch', `/users/${other.id}/exitEvent`, organizer).send({ _id: id }).expect(204);
      expect(await people(organizer)).toEqual(['Adam', 'Maya']);
    });

    it('counts one rating for each participant, after the event', async () => {
      const id = await createEvent();
      const rate = (as: Account, rating: number) => call('patch', `/users/${as.id}/rate`, as).send({ _id: id, rating });
      await call('patch', `/events/${id}/joinEvent`, guest).expect(204);
      await call('patch', `/events/${id}/joinEvent`, other).expect(204);
      await rate(guest, 5).expect(409);
      await endEvent(id);
      await rate(guest, 9).expect(400);
      const results = await Promise.all([rate(guest, 5), rate(guest, 5), rate(other, 2)]);
      expect(results.map((res) => res.status).sort()).toEqual([204, 204, 409]);
      await rate(organizer, 5).expect(409);
      const event = (await call('get', `/events/${id}/info`, organizer)).body;
      expect(event).toMatchObject({ rating: 3.5, num_ratings: 2 });
    });

    it('removes a deleted event from every list', async () => {
      const id = await createEvent();
      await call('patch', `/events/${id}/joinEvent`, guest).expect(204);
      await call('delete', `/events/${id}`, organizer).expect(204);
      const user = await db.collection('users').findOne({ email: 'adam@example.com' });
      expect(user.events).toEqual([]);
    });
  });

  describe('messages', () => {
    const inbox = async (as: Account) => (await call('get', `/users/${as.id}/messageField`, as)).body.messages;

    it('delivers a message, marks it as read and removes it', async () => {
      const body = {
        receiver_ids: [guest.id, rival.id],
        title: 'Doors',
        content: 'Open at 19:30',
        sender_id: other.id,
      };
      const { _id } = (await call('post', '/messages', organizer).send(body).expect(201)).body;
      expect(await inbox(guest)).toEqual({ [_id]: false });

      await call('get', `/messages/${_id}/info`, other).expect(404);
      const message = (await call('get', `/messages/${_id}/info`, guest).expect(200)).body;
      expect(message.sender_id[0]).toMatchObject({ _id: organizer.id, name: 'Maya' });
      expect(message.receiver_ids).toEqual([guest.id]);
      expect(await inbox(guest)).toEqual({ [_id]: true });

      await call('patch', `/users/${guest.id}/removeMessage`, guest).send({ _id }).expect(204);
      expect(await inbox(guest)).toEqual({});
    });
  });

  describe('profile pictures', () => {
    const png = Buffer.from([0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a]);

    it('stores an image and serves it with its type', async () => {
      const id = (await call('post', '/profilepics', guest).attach('icon', png, 'me.png').expect(201)).text;
      await call('patch', `/users/${guest.id}/edit`, guest).send({ profile_pic: id }).expect(204);
      const res = await call('get', `/profilepics/${id}`, other).expect(200).expect('Content-Type', 'image/png');
      expect(Buffer.compare(res.body, png)).toBe(0);
    });

    it('rejects a file that is not an image and a missing file', async () => {
      await call('post', '/profilepics', guest).attach('icon', Buffer.from('<svg/>'), 'me.png').expect(400);
      await call('post', '/profilepics', guest).expect(400);
    });
  });
});
