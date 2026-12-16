import { UserEventDocument } from './event.model';
import { EventService } from './event.service';

const service = new EventService(null);
const event = (isPrivate: boolean) =>
  ({
    isPrivate,
    creator_id: 'organizer',
    attendents: new Map([
      ['organizer', true],
      ['member', true],
      ['waiting', false],
    ]),
  }) as unknown as UserEventDocument;
const seen = (isPrivate: boolean, caller: string) => [...service.visibleAttendees(event(isPrivate), caller).keys()];

describe('visibleAttendees', () => {
  it('shows the organizer everyone, with the open requests', () => {
    expect(seen(true, 'organizer')).toEqual(['organizer', 'member', 'waiting']);
  });

  it('shows a member the accepted people only', () => {
    expect(seen(true, 'member')).toEqual(['organizer', 'member']);
  });

  it('hides the members of a private event from everyone else', () => {
    expect(seen(true, 'stranger')).toEqual(['organizer']);
    expect(seen(true, 'waiting')).toEqual(['organizer', 'waiting']);
  });

  it('shows the members of an open event to everyone', () => {
    expect(seen(false, 'stranger')).toEqual(['organizer', 'member']);
  });
});
