import { ApiProperty } from '@nestjs/swagger';
import { Transform } from 'class-transformer';
import { ArrayMaxSize, ArrayNotEmpty, IsMongoId, IsString, Length } from 'class-validator';

const trim = ({ value }: { value: unknown }) => (typeof value === 'string' ? value.trim() : value);

export class CreateMessageDto {
  @ApiProperty({ type: [String] })
  @ArrayNotEmpty()
  @ArrayMaxSize(500)
  @IsMongoId({ each: true })
  readonly receiver_ids: string[];

  @ApiProperty({ example: 'Doors open at 19:30' })
  @Transform(trim)
  @IsString()
  @Length(1, 80, { message: 'The subject must have 1 to 80 characters' })
  readonly title: string;

  @ApiProperty()
  @Transform(trim)
  @IsString()
  @Length(1, 4000, { message: 'The message must have 1 to 4000 characters' })
  readonly content: string;
}
