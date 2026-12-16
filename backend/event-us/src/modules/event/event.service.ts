import { ConflictException, ForbiddenException, Injectable, NotFoundException } from '@nestjs/common';
import { InjectModel } from '@nestjs/mongoose';
import { Model, PipelineStage, Types } from 'mongoose';

import { escapeRegex } from '../../common/escape-regex';
import { CreateEventDto, EditEventDto } from '../dto/event.dto';
import { EventSummary, UserEvent, UserEventDocument } from './event.model';

const SEARCH_LIMIT = 50;

@Injectable()
export class EventService {
  constructor(@InjectModel(UserEvent.name) private readonly eventModel: Model<UserEvent>) {}

  async createEvent(dto: CreateEventDto, creatorId: string): Promise<UserEventDocument> {
    return this.eventModel.create({ ...dto, creator_id: creatorId, attendents: new Map([[creatorId, true]]) });
  }

  async getEvent(_id: string): Promise<UserEventDocument> {
    const event = await this.eventModel.findById(_id).exec();
    if (!event) {
      throw new NotFoundException('This event no longer exists');
    }
    return event;
  }

  async getOwnEvent(_id: string, callerId: string): Promise<UserEventDocument> {
    const event = await this.getEvent(_id);
    if (event.creator_id !== callerId) {
      throw new ForbiddenException('Only the organizer of this event can do this');
    }
    return event;
  }

  async editEvent(_id: string, dto: EditEventDto, callerId: string): Promise<void> {
    await this.getOwnEvent(_id, callerId);
    await this.eventModel.updateOne({ _id }, { $set: dto }).exec();
  }

  /** Returns the ids of everyone who had the event in their list. */
  async deleteEvent(_id: string, callerId: string): Promise<string[]> {
    const event = await this.getOwnEvent(_id, callerId);
    await this.eventModel.deleteOne({ _id }).exec();
    return [...event.attendents.keys()];
  }

  /**
   * One conditional update instead of read, check, save: two simultaneous requests cannot both pass.
   * An open event accepts at once, a private one waits for the organizer.
   */
  async addUser(_id: string, userId: string): Promise<void> {
    const entry = `attendents.${userId}`;
    const result = await this.eventModel
      .updateOne(
        { _id, date: { $gt: new Date() }, [entry]: { $exists: false } },
        [{ $set: { [entry]: { $not: '$isPrivate' } } }],
        { updatePipeline: true },
      )
      .exec();
    if (!result.matchedCount) {
      const event = await this.getEvent(_id);
      throw new ConflictException(event.attendents.has(userId) ? 'You already joined' : 'This event has ended');
    }
  }

  async acceptUser(_id: string, userId: string, callerId: string): Promise<void> {
    await this.getOwnEvent(_id, callerId);
    const entry = `attendents.${userId}`;
    const result = await this.eventModel
      .updateOne({ _id, [entry]: { $exists: true } }, { $set: { [entry]: true } })
      .exec();
    if (!result.matchedCount) {
      throw new NotFoundException('This person cancelled the request');
    }
  }

  async removeUser(_id: string, userId: string, callerId: string): Promise<void> {
    const event = await this.getEvent(_id);
    if (callerId !== userId && callerId !== event.creator_id) {
      throw new ForbiddenException('Only the organizer can remove other people');
    }
    if (userId === event.creator_id) {
      throw new ConflictException('The organizer cannot leave. Delete the event instead');
    }
    await this.eventModel.updateOne({ _id }, { $unset: { [`attendents.${userId}`]: 1 } }).exec();
  }

  /**
   * Adds one vote to the average and removes the voter in the same atomic update.
   * The filter needs the voter to be there, so a second vote matches nothing.
   */
  async rateEvent(_id: string, userId: string, rating: number): Promise<void> {
    const entry = `attendents.${userId}`;
    const votes = { $add: ['$num_ratings', 1] };
    const total = { $add: [{ $multiply: ['$rating', '$num_ratings'] }, rating] };
    const result = await this.eventModel
      .updateOne(
        { _id, date: { $lte: new Date() }, creator_id: { $ne: userId }, [entry]: true },
        [{ $set: { rating: { $divide: [total, votes] }, num_ratings: votes } }, { $unset: entry }],
        { updatePipeline: true },
      )
      .exec();
    if (!result.matchedCount) {
      throw new ConflictException('You can rate an event once, after it ends, if you took part');
    }
  }

  /**
   * The people a caller may see. The organizer sees everyone, members see who was accepted,
   * and outsiders of a private event see only its organizer.
   */
  visibleAttendees(event: UserEventDocument, callerId: string): Map<string, boolean> {
    const isOrganizer = event.creator_id === callerId;
    const isMember = !event.isPrivate || event.attendents.get(callerId) === true;
    const visible = ([id, accepted]: [string, boolean]) =>
      isOrganizer || id === callerId || id === event.creator_id || (isMember && accepted);
    return new Map([...event.attendents].filter(visible));
  }

  async listByIds(ids: string[], callerId: string): Promise<EventSummary[]> {
    const _id = { $in: ids.map((id) => new Types.ObjectId(id)) };
    return this.list([{ $match: { _id } }, { $sort: { date: 1 } }], callerId);
  }

  async searchUpcoming(text: string, callerId: string): Promise<EventSummary[]> {
    const match: Record<string, unknown> = { date: { $gt: new Date() } };
    if (text) {
      const pattern = { $regex: escapeRegex(text), $options: 'i' };
      match.$or = [{ name: pattern }, { location: pattern }];
    }
    return this.list([{ $match: match }, { $sort: { date: 1 } }, { $limit: SEARCH_LIMIT }], callerId);
  }

  private async list(select: PipelineStage[], callerId: string): Promise<EventSummary[]> {
    const answers = { $objectToArray: { $ifNull: ['$attendents', {}] } };
    const count = (accepted: boolean) => ({
      $size: { $filter: { input: answers, cond: { $eq: ['$$this.v', accepted] } } },
    });
    return this.eventModel
      .aggregate<EventSummary>([
        ...select,
        {
          $lookup: {
            from: 'users',
            let: { creator: { $toObjectId: '$creator_id' } },
            pipeline: [{ $match: { $expr: { $eq: ['$_id', '$$creator'] } } }, { $project: { name: 1 } }],
            as: 'creator',
          },
        },
        {
          $project: {
            name: 1,
            date: 1,
            location: 1,
            isPrivate: 1,
            rating: 1,
            num_ratings: 1,
            creator_id: 1,
            creator_name: { $ifNull: [{ $first: '$creator.name' }, ''] },
            // The organizer is in the map too, but is not a guest.
            going: { $max: [0, { $subtract: [count(true), 1] }] },
            accepted: `$attendents.${callerId}`,
            pending: { $cond: [{ $eq: ['$creator_id', callerId] }, count(false), '$$REMOVE'] },
          },
        },
      ])
      .exec();
  }
}
