import { Body, Controller, Get, Param, Post } from '@nestjs/common';
import { ApiTags } from '@nestjs/swagger';

import { Caller, CurrentUser } from '../../common/auth';
import { ObjectIdPipe } from '../../common/object-id.pipe';
import { CreateMessageDto } from '../dto/message.dto';
import { UserService } from '../user/user.service';
import { MessageService } from './message.service';

@ApiTags('messages')
@Controller('messages')
export class MessageController {
  constructor(
    private readonly messageService: MessageService,
    private readonly userService: UserService,
  ) {}

  @Post()
  async createMessage(@CurrentUser() caller: Caller, @Body() dto: CreateMessageDto) {
    const message = await this.messageService.createMessage(dto, caller.id);
    await this.userService.setMessageState(dto.receiver_ids, message.id, false);
    return message;
  }

  /** Opening a message marks it as read for its receiver. */
  @Get(':id/info')
  async getMessage(@CurrentUser() caller: Caller, @Param('id', ObjectIdPipe) id: string) {
    const message = (await this.messageService.getMessage(id, caller.id)).toObject();
    if (!message.receiver_ids.includes(caller.id)) {
      return message;
    }
    await this.userService.setMessageState([caller.id], id, true);
    // Who else received it is only for the sender.
    return { ...message, receiver_ids: [caller.id] };
  }
}
