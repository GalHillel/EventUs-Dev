import { Prop, Schema, SchemaFactory } from '@nestjs/mongoose';
import { HydratedDocument } from 'mongoose';

@Schema()
export class UserEvent {
  @Prop({ required: true })
  name: string;

  @Prop({ required: true })
  date: Date;

  @Prop({ required: true })
  location: string;

  @Prop({ default: '' })
  description: string;

  @Prop({ default: false })
  isPrivate: boolean;

  @Prop({ default: 0 })
  num_ratings: number;

  @Prop({ default: 0 })
  rating: number;

  /** User id -> accepted. In a private event a request starts as false. */
  @Prop({ type: Map, of: Boolean, default: {} })
  attendents: Map<string, boolean>;

  @Prop({ required: true })
  creator_id: string;
}

export type UserEventDocument = HydratedDocument<UserEvent>;

/** What a list row needs, computed by MongoDB so the attendee map never leaves the server. */
export interface EventSummary {
  _id: string;
  name: string;
  date: Date;
  location: string;
  isPrivate: boolean;
  rating: number;
  num_ratings: number;
  creator_id: string;
  creator_name: string;
  going: number;
  /** For the caller: true = going, false = waiting for approval, missing = not in the event. */
  accepted?: boolean;
  /** For the organizer only: how many requests wait for an answer. */
  pending?: number;
}

export const UserEventSchema = SchemaFactory.createForClass(UserEvent);
// Discover filters by date and sorts by it.
UserEventSchema.index({ date: 1 });
