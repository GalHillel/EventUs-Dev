import { Module } from '@nestjs/common';
import { MongooseModule } from '@nestjs/mongoose';

import { User, UserSchema } from '../user/user.model';
import { UserService } from '../user/user.service';
import { EventController } from './event.controller';
import { UserEvent, UserEventSchema } from './event.model';
import { EventService } from './event.service';

@Module({
  imports: [
    MongooseModule.forFeature([
      { name: UserEvent.name, schema: UserEventSchema },
      { name: User.name, schema: UserSchema },
    ]),
  ],
  controllers: [EventController],
  providers: [EventService, UserService],
})
export class EventModule {}
