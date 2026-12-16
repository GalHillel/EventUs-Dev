/**
 * Fills an empty database with demo data: npm run seed [-- --reset]
 * Every person, place and event here is made up. Dates are relative to today, so the demo never looks old.
 */
import { NestFactory } from '@nestjs/core';
import { getModelToken } from '@nestjs/mongoose';
import { Model } from 'mongoose';

import { AppModule } from './app.module';
import { UserType } from './common/auth';
import { hashPassword } from './common/password';
import { UserEvent } from './modules/event/event.model';
import { Message } from './modules/message/message.model';
import { User } from './modules/user/user.model';

const DEMO_PASSWORD = 'eventus-demo';

const ORGANIZERS: [name: string, bio: string][] = [
  ['Maya Levi', 'I run small live-music nights and rooftop dinners. Always looking for new voices and unusual rooms.'],
  ['Daniel Stone', 'Community lead at Harbor Makers. Workshops, talks and the occasional hackathon.'],
  ['Noa Amir', 'Yoga teacher and trail runner. I host mornings outdoors, whatever the weather.'],
];
const PARTICIPANTS: [name: string, bio: string][] = [
  ['Adam Cohen', 'Backend developer, amateur drummer. Say hi if you play bass.'],
  ['Lior Ben', 'Photographer. I bring the camera, you bring the snacks.'],
  ['Emma Frost', 'New in town and collecting favorite places.'],
  ['Omer Shalev', 'Coffee, climbing, and too many side projects.'],
  ['Sofia Marin', 'Ceramics on weekdays, jazz on weekends.'],
  ['Ethan Cole', 'Product designer. Board games are serious business.'],
  ['Yael Tal', 'Runner. I am the one who shows up early.'],
  ['Tom Rivers', 'Student, part-time barista, full-time concert goer.'],
  ['Hila Dror', 'I teach physics and dance salsa, rarely together.'],
  ['Ben Archer', 'Sound engineer. I will notice the speakers.'],
  ['Mia Hart', 'Illustrator and plant collector.'],
  ['Ron Keller', 'Cooking for friends since forever.'],
];

interface DemoEvent {
  by: number;
  name: string;
  day: number;
  hour: number;
  location: string;
  description: string;
  /** Indexes of PARTICIPANTS. */
  going: number[];
  waiting?: number[];
  isPrivate?: boolean;
  ratings?: [average: number, votes: number];
}

/** The app draws the cover from the id. Fixed ids keep the demo the same after every reset. */
const EVENT_IDS = [2, 5, 8, 12, 15, 20, 24, 27, 29, 30, 35, 39, 41].map(
  (n) => `5eed${n.toString(16).padStart(20, '0')}`,
);

const EVENTS: DemoEvent[] = [
  {
    by: 0,
    name: 'Rooftop Jazz Night',
    day: 3,
    hour: 20,
    location: 'The Copper Roof, Florentin',
    description:
      'A quartet, a small bar and the whole skyline. Two sets with a break at 21:15. Seating is first come, first served, and blankets are on us if it gets cold.',
    going: [0, 1, 4, 7, 9, 10, 2, 5],
  },
  {
    by: 2,
    name: 'Sunrise Yoga by the Sea',
    day: 1,
    hour: 6,
    location: 'North Beach, lifeguard tower 4',
    description:
      'A gentle 60-minute flow as the sun comes up. All levels. Bring a mat and water. We finish with coffee for whoever can stay.',
    going: [2, 6, 8, 10],
  },
  {
    by: 1,
    name: 'Build a Synth Workshop',
    day: 6,
    hour: 18,
    location: 'Harbor Makers, studio B',
    description:
      'Solder your own pocket synthesizer and take it home. No experience needed, all tools and parts are provided. Twelve seats.',
    going: [1, 3, 5, 9, 11],
  },
  {
    by: 0,
    name: "Chef's Table: Autumn Menu",
    day: 9,
    hour: 19,
    location: 'Private address, sent after approval',
    description:
      'Six courses around one long table. Places are limited, so every request is approved by hand. Tell me about allergies in a message.',
    going: [4, 11],
    waiting: [2, 7, 8],
    isPrivate: true,
  },
  {
    by: 1,
    name: 'Founders and Coffee',
    day: 2,
    hour: 9,
    location: 'Dockside Roasters',
    description: 'An hour of honest talk about first customers. No slides and no pitching.',
    going: [3, 5, 0],
  },
  {
    by: 2,
    name: 'Full Moon Trail Run',
    day: 12,
    hour: 19,
    location: 'Cedar Ridge, east gate',
    description:
      'Eight easy kilometers by moonlight. A headlamp is required. We run at the pace of the slowest runner.',
    going: [6, 3, 7],
  },
  {
    by: 1,
    name: 'Design Critique Evening',
    day: 14,
    hour: 18,
    location: 'Harbor Makers, main hall',
    description: 'Bring one screen you are unsure about and leave with five opinions.',
    going: [5, 10],
  },
  {
    by: 0,
    name: 'Vinyl Swap Market',
    day: 17,
    hour: 11,
    location: 'Old Station Yard',
    description:
      'Trade records, drink something cold, argue about pressings. Tables are free for anyone who brings ten or more.',
    going: [9, 7, 4, 0],
  },
  {
    by: 1,
    name: 'Open Hack Night',
    day: 23,
    hour: 18,
    location: 'Harbor Makers, all floors',
    description:
      'Small teams, one theme that we announce at the door, and a demo at midnight. Teams of up to four, or come alone and find one.',
    going: [0, 3, 5, 8, 11],
  },
  {
    by: 0,
    name: 'Unplugged: Four Songwriters',
    day: -4,
    hour: 20,
    location: 'The Copper Roof, Florentin',
    description: 'Four writers, one guitar, and the stories behind the songs.',
    going: [0, 4, 10],
    ratings: [4.6, 14],
  },
  {
    by: 2,
    name: 'Breathwork Basics',
    day: -9,
    hour: 8,
    location: 'Garden Studio',
    description: 'A first introduction to breathing practice.',
    going: [0, 8],
    ratings: [4.8, 9],
  },
  {
    by: 0,
    name: 'Courtyard Film Club',
    day: -20,
    hour: 21,
    location: 'Old Station Yard',
    description: 'A silent film with a live piano.',
    going: [1, 5],
    ratings: [4.3, 22],
  },
  {
    by: 1,
    name: 'Arduino for Beginners',
    day: -15,
    hour: 17,
    location: 'Harbor Makers, studio A',
    description: 'From a blinking light to a working sensor in three hours.',
    going: [11],
    ratings: [4.5, 17],
  },
];

/** [sender, receivers, title, content, hours ago, read]. "o" is an organizer, "p" a participant. */
const MESSAGES: [string, string[], string, string, number, boolean][] = [
  [
    'o0',
    ['p0', 'p1', 'p4', 'p7', 'p9', 'p10', 'p2', 'p5'],
    'Doors open at 19:30',
    'Hi everyone!\n\nThe band starts at 20:00 sharp and doors open at 19:30. Take the elevator to the sixth floor, then the stairs on your left.\n\nSee you up there,\nMaya',
    2,
    false,
  ],
  [
    'o1',
    ['p0', 'p3', 'p5'],
    'Coffee is on the house',
    'Dockside is giving everyone in our group a free filter coffee. Tell them you are with Founders and Coffee.\n\nDaniel',
    7,
    false,
  ],
  [
    'p9',
    ['p0'],
    'Drums for the vinyl swap?',
    'Heard you play. We are missing a drummer for a short set at the market. Interested?\n\nBen',
    26,
    true,
  ],
  [
    'o2',
    ['p0', 'p8'],
    'Thank you for coming',
    'It was a lovely morning. If you have a minute, rate the session in the app. It helps more than you think.\n\nNoa',
    120,
    true,
  ],
  [
    'p2',
    ['o0'],
    'Is the dinner vegetarian friendly?',
    "Hi Maya, I asked to join the Chef's Table. I do not eat meat or fish. Would that work?\n\nEmma",
    3,
    false,
  ],
  [
    'p7',
    ['o0'],
    'Can I bring a friend?',
    'May I bring one more person to the jazz night? She can sign up too if that is easier.\n\nTom',
    9,
    false,
  ],
  [
    'p4',
    ['o0'],
    'That last song',
    'The closing song at Unplugged is still in my head. Who wrote it?\n\nSofia',
    80,
    true,
  ],
];

async function seed() {
  process.env.LOG = 'off';
  const app = await NestFactory.createApplicationContext(AppModule, { logger: ['error'] });
  const users = app.get<Model<User>>(getModelToken(User.name));
  const events = app.get<Model<UserEvent>>(getModelToken(UserEvent.name));
  const messages = app.get<Model<Message>>(getModelToken(Message.name));

  if (process.argv.includes('--reset')) {
    await Promise.all([users.deleteMany({}), events.deleteMany({}), messages.deleteMany({})]);
  } else if (await users.estimatedDocumentCount()) {
    console.log('The database is not empty, nothing changed. Use --reset to replace everything in it.');
    return app.close();
  }

  const password = await hashPassword(DEMO_PASSWORD);
  const createUsers = (people: [string, string][], user_type: UserType) =>
    users.create(
      people.map(([name, bio]) => ({
        name,
        bio,
        user_type,
        password,
        email: `${name.split(' ')[0].toLowerCase()}@example.com`,
      })),
    );
  const organizers = await createUsers(ORGANIZERS, 'Organizer');
  const participants = await createUsers(PARTICIPANTS, 'Participant');

  for (const [i, { by, day, hour, going, waiting = [], ratings = [0, 0], ...fields }] of EVENTS.entries()) {
    const date = new Date();
    date.setDate(date.getDate() + day);
    date.setHours(hour, day % 2 ? 30 : 0, 0, 0);
    const creator_id = organizers[by].id;
    const people = [
      [creator_id, true],
      ...going.map((n) => [participants[n].id, true]),
      ...waiting.map((n) => [participants[n].id, false]),
    ] as [string, boolean][];
    const event = await events.create({
      ...fields,
      _id: EVENT_IDS[i],
      date,
      creator_id,
      attendents: new Map(people),
      rating: ratings[0],
      num_ratings: ratings[1],
    });
    await users.updateMany({ _id: { $in: people.map(([id]) => id) } }, { $push: { events: event.id } });
  }

  const person = (key: string) => (key[0] === 'o' ? organizers : participants)[Number(key.slice(1))].id;
  for (const [from, to, title, content, hoursAgo, read] of MESSAGES) {
    const receiver_ids = to.map(person);
    const date_sent = new Date(Date.now() - hoursAgo * 3_600_000);
    const message = await messages.create({ title, content, date_sent, receiver_ids, sender_id: [person(from)] });
    await users.updateMany({ _id: { $in: receiver_ids } }, { $set: { [`messages.${message.id}`]: read } });
  }

  console.log(`Created ${organizers.length + participants.length} users and ${EVENTS.length} events.`);
  console.log(`Organizer:   maya@example.com / ${DEMO_PASSWORD}`);
  console.log(`Participant: adam@example.com / ${DEMO_PASSWORD}`);
  await app.close();
}

seed().catch((error) => {
  console.error(error.message);
  process.exit(1);
});
