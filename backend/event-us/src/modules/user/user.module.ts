import { Module } from '@nestjs/common';
import { MongooseModule } from '@nestjs/mongoose';

import { UserEvent, UserEventSchema } from '../event/event.model';
import { EventService } from '../event/event.service';
import { Message, MessageSchema } from '../message/message.model';
import { MessageService } from '../message/message.service';
import { UserController } from './user.controller';
import { User, UserSchema } from './user.model';
import { UserService } from './user.service';

@Module({
  imports: [
    MongooseModule.forFeature([
      { name: User.name, schema: UserSchema },
      { name: UserEvent.name, schema: UserEventSchema },
      { name: Message.name, schema: MessageSchema },
    ]),
  ],
  controllers: [UserController],
  providers: [UserService, EventService, MessageService],
})
export class UserModule {}
