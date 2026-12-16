import { Injectable, NotFoundException } from '@nestjs/common';
import { InjectModel } from '@nestjs/mongoose';
import { Model } from 'mongoose';

import { CreateMessageDto } from '../dto/message.dto';
import { Message, MessageDocument, messageDisplayFields } from './message.model';

@Injectable()
export class MessageService {
  constructor(@InjectModel(Message.name) private readonly messageModel: Model<Message>) {}

  async createMessage(dto: CreateMessageDto, senderId: string): Promise<MessageDocument> {
    return this.messageModel.create({ ...dto, sender_id: [senderId] });
  }

  /** Someone who did not send or receive the message gets the same answer as for a missing one. */
  async getMessage(_id: string, callerId: string): Promise<MessageDocument> {
    const message = await this.messageModel
      .findOne({ _id, $or: [{ receiver_ids: callerId }, { sender_id: callerId }] })
      .populate('sender_id', 'name profile_pic')
      .exec();
    if (!message) {
      throw new NotFoundException('Message not found');
    }
    return message;
  }

  async getMessages(ids: string[]): Promise<MessageDocument[]> {
    return this.messageModel
      .find({ _id: { $in: ids } }, messageDisplayFields)
      .populate('sender_id', 'name profile_pic')
      .sort({ date_sent: -1 })
      .exec();
  }
}
