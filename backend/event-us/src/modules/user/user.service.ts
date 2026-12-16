import { ConflictException, ForbiddenException, Injectable, NotFoundException } from '@nestjs/common';
import { InjectModel } from '@nestjs/mongoose';
import { Model } from 'mongoose';

import { escapeRegex } from '../../common/escape-regex';
import { hashPassword, verifyNobody, verifyPassword } from '../../common/password';
import { CreateUserDto, EditUserDto, LoginUserDto } from '../dto/user.dto';
import { User, UserDocument, loggedInUserFields, userDisplayFields } from './user.model';

const DUPLICATE_KEY = 11000;

@Injectable()
export class UserService {
  constructor(@InjectModel(User.name) private readonly userModel: Model<User>) {}

  async createUser(dto: CreateUserDto): Promise<UserDocument> {
    const password = await hashPassword(dto.password);
    const user = await this.rejectDuplicateEmail(this.userModel.create({ ...dto, password }));
    return this.getUser(user.id, loggedInUserFields);
  }

  /** The same answer, after the same work, for an unknown email and for a wrong password. */
  async loginUser(dto: LoginUserDto): Promise<UserDocument> {
    const user = await this.userModel
      .findOne({ email: dto.email, user_type: dto.user_type })
      .select('+password')
      .exec();
    const valid = user ? await verifyPassword(dto.password, user.password) : await verifyNobody(dto.password);
    if (!valid) {
      throw new ForbiddenException('Wrong email or password');
    }
    return this.getUser(user.id, loggedInUserFields);
  }

  async editUser(_id: string, dto: EditUserDto): Promise<void> {
    const { oldPassword, ...changes } = dto;
    if (changes.password) {
      const user = await this.userModel.findById(_id).select('+password').exec();
      if (!user || !oldPassword || !(await verifyPassword(oldPassword, user.password))) {
        throw new ForbiddenException('The current password is wrong');
      }
      Object.assign(changes, { password: await hashPassword(changes.password) });
    }
    await this.rejectDuplicateEmail(this.userModel.updateOne({ _id }, { $set: changes }).exec());
  }

  async getUser(_id: string, fields: string): Promise<UserDocument> {
    const user = await this.userModel.findById(_id, fields).exec();
    if (!user) {
      throw new NotFoundException('User not found');
    }
    return user;
  }

  async getUsers(ids: string[], fields: string): Promise<UserDocument[]> {
    return this.userModel.find({ _id: { $in: ids } }, fields).exec();
  }

  async search(name: string): Promise<UserDocument[]> {
    const pattern = new RegExp(escapeRegex(name), 'i');
    return this.userModel.find({ name: pattern }, userDisplayFields).sort({ name: 1 }).limit(50).exec();
  }

  /** $addToSet makes a repeated call harmless. */
  async addEvent(_id: string, eventId: string): Promise<void> {
    await this.userModel.updateOne({ _id }, { $addToSet: { events: eventId } }).exec();
  }

  async removeEvent(userIds: string[], eventId: string): Promise<void> {
    await this.userModel.updateMany({ _id: { $in: userIds } }, { $pull: { events: eventId } }).exec();
  }

  async getInbox(_id: string): Promise<Map<string, boolean>> {
    return (await this.getUser(_id, 'messages')).messages;
  }

  async setMessageState(userIds: string[], messageId: string, read: boolean): Promise<void> {
    await this.userModel.updateMany({ _id: { $in: userIds } }, { $set: { [`messages.${messageId}`]: read } }).exec();
  }

  async removeMessage(_id: string, messageId: string): Promise<void> {
    await this.userModel.updateOne({ _id }, { $unset: { [`messages.${messageId}`]: 1 } }).exec();
  }

  private async rejectDuplicateEmail<T>(write: Promise<T>): Promise<T> {
    try {
      return await write;
    } catch (error) {
      if (error?.code === DUPLICATE_KEY) {
        throw new ConflictException('An account of this type already uses this email');
      }
      throw error;
    }
  }
}
