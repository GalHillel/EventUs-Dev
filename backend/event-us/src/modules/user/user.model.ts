import { Prop, Schema, SchemaFactory } from '@nestjs/mongoose';
import { HydratedDocument } from 'mongoose';

import { UserType } from '../../common/auth';

@Schema()
export class User {
  @Prop({ default: '' })
  bio: string;

  @Prop({ required: true })
  name: string;

  @Prop({ required: true })
  email: string;

  /** Ids of the events this user organizes, joined or asked to join. */
  @Prop({ type: [String], default: [] })
  events: string[];

  /** Inbox state: message id -> was it read. */
  @Prop({ type: Map, of: Boolean, default: {} })
  messages: Map<string, boolean>;

  /** "salt:key" from scrypt. Left out of every query that does not ask for it. */
  @Prop({ required: true, select: false })
  password: string;

  @Prop({ default: '' })
  profile_pic: string;

  @Prop({ type: String, required: true })
  user_type: UserType;
}

export type UserDocument = HydratedDocument<User>;

export const userDisplayFields = '_id name user_type profile_pic';
export const userProfileFields = `${userDisplayFields} bio`;
export const loggedInUserFields = `${userProfileFields} events messages`;

export const UserSchema = SchemaFactory.createForClass(User);
// One person can have an account of each type. The index also stops two simultaneous sign-ups.
UserSchema.index({ email: 1, user_type: 1 }, { unique: true });
