import { Prop, Schema, SchemaFactory } from '@nestjs/mongoose';

@Schema()
export class ProfilePic {
  @Prop({ required: true })
  icon: Buffer;
}

export const ProfilePicSchema = SchemaFactory.createForClass(ProfilePic);
