import { Body, Controller, Delete, Get, HttpCode, HttpStatus, Param, Patch, Post, Query } from '@nestjs/common';
import { ApiTags } from '@nestjs/swagger';

import { Caller, CurrentUser, requireType } from '../../common/auth';
import { ObjectIdPipe } from '../../common/object-id.pipe';
import { CreateEventDto, EditEventDto, SearchEventDto } from '../dto/event.dto';
import { IdDto } from '../dto/user.dto';
import { userDisplayFields } from '../user/user.model';
import { UserService } from '../user/user.service';
import { EventService } from './event.service';

@ApiTags('events')
@Controller('events')
export class EventController {
  constructor(
    private readonly eventService: EventService,
    private readonly userService: UserService,
  ) {}

  @Post('create')
  async createEvent(@CurrentUser() caller: Caller, @Body() dto: CreateEventDto) {
    requireType(caller, 'Organizer');
    const event = await this.eventService.createEvent(dto, caller.id);
    await this.userService.addEvent(caller.id, event.id);
    return event;
  }

  /** Upcoming events, soonest first. Without q it returns all of them, up to the limit. */
  @Get('search')
  async searchEvents(@CurrentUser() caller: Caller, @Query() { q }: SearchEventDto) {
    return this.eventService.searchUpcoming(q?.trim() ?? '', caller.id);
  }

  @HttpCode(HttpStatus.NO_CONTENT)
  @Delete(':id')
  async deleteEvent(@CurrentUser() caller: Caller, @Param('id', ObjectIdPipe) id: string) {
    const userIds = await this.eventService.deleteEvent(id, caller.id);
    await this.userService.removeEvent(userIds, id);
  }

  @HttpCode(HttpStatus.NO_CONTENT)
  @Patch(':id/edit')
  async editEvent(@CurrentUser() caller: Caller, @Param('id', ObjectIdPipe) id: string, @Body() dto: EditEventDto) {
    await this.eventService.editEvent(id, dto, caller.id);
  }

  @Get(':id/info')
  async getEvent(@CurrentUser() caller: Caller, @Param('id', ObjectIdPipe) id: string) {
    const event = await this.eventService.getEvent(id);
    const attendents = Object.fromEntries(this.eventService.visibleAttendees(event, caller.id));
    return { ...event.toObject(), attendents };
  }

  @Get(':id/users')
  async getEventUsers(@CurrentUser() caller: Caller, @Param('id', ObjectIdPipe) id: string) {
    const event = await this.eventService.getEvent(id);
    const ids = [...this.eventService.visibleAttendees(event, caller.id).keys()];
    return this.userService.getUsers(ids, userDisplayFields);
  }

  /** The caller joins, or asks to join a private event. */
  @HttpCode(HttpStatus.NO_CONTENT)
  @Patch(':id/joinEvent')
  async joinEvent(@CurrentUser() caller: Caller, @Param('id', ObjectIdPipe) id: string) {
    requireType(caller, 'Participant');
    await this.eventService.addUser(id, caller.id);
    await this.userService.addEvent(caller.id, id);
  }

  @HttpCode(HttpStatus.NO_CONTENT)
  @Patch(':id/acceptuser')
  async acceptUser(
    @CurrentUser() caller: Caller,
    @Param('id', ObjectIdPipe) id: string,
    @Body() { _id: userId }: IdDto,
  ) {
    await this.eventService.acceptUser(id, userId, caller.id);
  }
}
