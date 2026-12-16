import { Prop, Schema, SchemaFactory } from '@nestjs/mongoose';
import { HydratedDocument } from 'mongoose';

@Schema()
export class Message {
  @Prop({ default: Date.now })
  date_sent: Date;

  @Prop({ required: true })
  title: string;

  @Prop({ required: true })
  content: string;

  @Prop({ type: [String], required: true })
  receiver_ids: string[];

  /** An array with one id. The Android client reads sender_id[0], so the shape stays. */
  @Prop({ type: [{ type: String, ref: 'User' }], required: true })
  sender_id: string[];
}

export type MessageDocument = HydratedDocument<Message>;

export const messageDisplayFields = '_id sender_id title date_sent';
export const MessageSchema = SchemaFactory.createForClass(Message);
