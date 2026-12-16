import {
  BadRequestException,
  Controller,
  Get,
  Param,
  Post,
  StreamableFile,
  UploadedFile,
  UseInterceptors,
} from '@nestjs/common';
import { FileInterceptor } from '@nestjs/platform-express';
import { ApiBody, ApiConsumes, ApiTags } from '@nestjs/swagger';

import { ObjectIdPipe } from '../../common/object-id.pipe';
import { ProfilePicService, imageType } from './profilePic.service';

const MAX_BYTES = 1024 * 1024;

@ApiTags('profile pictures')
@Controller('profilepics')
export class ProfilePicController {
  constructor(private readonly profilePicService: ProfilePicService) {}

  /** Returns the id to save with PATCH /users/:id/edit. */
  @ApiConsumes('multipart/form-data')
  @ApiBody({ schema: { type: 'object', properties: { icon: { type: 'string', format: 'binary' } } } })
  @Post()
  @UseInterceptors(FileInterceptor('icon', { limits: { fileSize: MAX_BYTES, files: 1 } }))
  async upload(@UploadedFile() file?: Express.Multer.File): Promise<string> {
    if (!file) {
      throw new BadRequestException('Send the picture in the field "icon"');
    }
    return this.profilePicService.create(file.buffer);
  }

  @Get(':id')
  async download(@Param('id', ObjectIdPipe) id: string): Promise<StreamableFile> {
    const icon = await this.profilePicService.getIcon(id);
    return new StreamableFile(icon, { type: imageType(icon) });
  }
}
