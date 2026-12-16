import { Module } from '@nestjs/common';
import { MongooseModule } from '@nestjs/mongoose';

import { User, UserSchema } from '../user/user.model';
import { UserService } from '../user/user.service';
import { MessageController } from './message.controller';
import { Message, MessageSchema } from './message.model';
import { MessageService } from './message.service';

@Module({
  imports: [
    MongooseModule.forFeature([
      { name: Message.name, schema: MessageSchema },
      { name: User.name, schema: UserSchema },
    ]),
  ],
  controllers: [MessageController],
  providers: [MessageService, UserService],
})
export class MessageModule {}
