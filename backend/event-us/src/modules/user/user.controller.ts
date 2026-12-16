import {
  Body,
  Controller,
  ForbiddenException,
  Get,
  HttpCode,
  HttpStatus,
  Param,
  Patch,
  Post,
  Query,
} from '@nestjs/common';
import { JwtService } from '@nestjs/jwt';
import { ApiTags } from '@nestjs/swagger';

import { Caller, CurrentUser, Public, requireSelf } from '../../common/auth';
import { ObjectIdPipe } from '../../common/object-id.pipe';
import { RateEventDto } from '../dto/event.dto';
import { CreateUserDto, EditUserDto, IdDto, LoginUserDto, SearchUserDto } from '../dto/user.dto';
import { EventService } from '../event/event.service';
import { MessageService } from '../message/message.service';
import { UserDocument, userDisplayFields, userProfileFields } from './user.model';
import { UserService } from './user.service';

@ApiTags('users')
@Controller('users')
export class UserController {
  constructor(
    private readonly userService: UserService,
    private readonly eventService: EventService,
    private readonly messageService: MessageService,
    private readonly jwt: JwtService,
  ) {}

  @Public()
  @Post('register')
  async register(@Body() dto: CreateUserDto) {
    return this.session(await this.userService.createUser(dto));
  }

  /** POST, so the password stays out of URLs and access logs. */
  @Public()
  @HttpCode(HttpStatus.OK)
  @Post('login')
  async login(@Body() dto: LoginUserDto) {
    return this.session(await this.userService.loginUser(dto));
  }

  @Get('search')
  async search(@Query() { name }: SearchUserDto) {
    return this.userService.search(name);
  }

  @HttpCode(HttpStatus.NO_CONTENT)
  @Patch(':id/edit')
  async editUser(@CurrentUser() caller: Caller, @Param('id', ObjectIdPipe) id: string, @Body() dto: EditUserDto) {
    requireSelf(caller, id);
    await this.userService.editUser(id, dto);
  }

  /** Rates an event that has ended. The event then leaves the list of events that wait for a rating. */
  @HttpCode(HttpStatus.NO_CONTENT)
  @Patch(':id/rate')
  async rateEvent(@CurrentUser() caller: Caller, @Param('id', ObjectIdPipe) id: string, @Body() dto: RateEventDto) {
    requireSelf(caller, id);
    await this.eventService.rateEvent(dto._id, id, dto.rating);
    await this.userService.removeEvent([id], dto._id);
  }

  /** Leaving, cancelling a request, and an organizer who removes someone or declines a request. */
  @HttpCode(HttpStatus.NO_CONTENT)
  @Patch(':id/exitEvent')
  async exitEvent(
    @CurrentUser() caller: Caller,
    @Param('id', ObjectIdPipe) id: string,
    @Body() { _id: eventId }: IdDto,
  ) {
    await this.eventService.removeUser(eventId, id, caller.id);
    await this.userService.removeEvent([id], eventId);
  }

  @Get(':id/display')
  async getDisplay(@Param('id', ObjectIdPipe) id: string) {
    return this.userService.getUser(id, userDisplayFields);
  }

  @Get(':id/profile')
  async getProfile(@Param('id', ObjectIdPipe) id: string) {
    return this.userService.getUser(id, userProfileFields);
  }

  /** An organizer's events are public. Where a participant goes is only for that participant. */
  @Get(':id/events')
  async getEvents(@CurrentUser() caller: Caller, @Param('id', ObjectIdPipe) id: string) {
    const user = await this.userService.getUser(id, 'events user_type');
    if (caller.id !== id && user.user_type !== 'Organizer') {
      throw new ForbiddenException('This belongs to another user');
    }
    return this.eventService.listByIds(user.events, caller.id);
  }

  @Get(':id/messages')
  async getMessages(@CurrentUser() caller: Caller, @Param('id', ObjectIdPipe) id: string) {
    requireSelf(caller, id);
    const inbox = await this.userService.getInbox(id);
    return this.messageService.getMessages([...inbox.keys()]);
  }

  @Get(':id/messageField')
  async getInboxState(@CurrentUser() caller: Caller, @Param('id', ObjectIdPipe) id: string) {
    requireSelf(caller, id);
    return { messages: await this.userService.getInbox(id) };
  }

  @HttpCode(HttpStatus.NO_CONTENT)
  @Patch(':id/removeMessage')
  async removeMessage(
    @CurrentUser() caller: Caller,
    @Param('id', ObjectIdPipe) id: string,
    @Body() { _id: messageId }: IdDto,
  ) {
    requireSelf(caller, id);
    await this.userService.removeMessage(id, messageId);
  }

  private async session(user: UserDocument) {
    const token = await this.jwt.signAsync({ sub: user.id, type: user.user_type });
    return { token, user };
  }
}
