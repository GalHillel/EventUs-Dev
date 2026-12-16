import { BadRequestException, Injectable, NotFoundException } from '@nestjs/common';
import { InjectModel } from '@nestjs/mongoose';
import { Model } from 'mongoose';

import { ProfilePic } from './profilePic.model';

const SIGNATURES: [type: string, bytes: number[]][] = [
  ['image/png', [0x89, 0x50, 0x4e, 0x47]],
  ['image/jpeg', [0xff, 0xd8, 0xff]],
];

/** Reads the type from the first bytes. The type the client declares proves nothing. */
export function imageType(data: Buffer): string | undefined {
  return SIGNATURES.find(([, bytes]) => bytes.every((byte, i) => data[i] === byte))?.[0];
}

@Injectable()
export class ProfilePicService {
  constructor(@InjectModel(ProfilePic.name) private readonly profilePicModel: Model<ProfilePic>) {}

  async create(icon: Buffer): Promise<string> {
    if (!imageType(icon)) {
      throw new BadRequestException('The picture must be a PNG or a JPEG file');
    }
    return (await this.profilePicModel.create({ icon })).id;
  }

  async getIcon(_id: string): Promise<Buffer> {
    const picture = await this.profilePicModel.findById(_id).exec();
    if (!picture) {
      throw new NotFoundException('Picture not found');
    }
    return picture.icon;
  }
}
