import { ApiProperty, OmitType, PartialType } from '@nestjs/swagger';
import { Transform, Type } from 'class-transformer';
import {
  IsBoolean,
  IsDate,
  IsMongoId,
  IsNumber,
  IsOptional,
  IsString,
  Length,
  Max,
  MaxLength,
  Min,
  MinDate,
  ValidateIf,
} from 'class-validator';

const trim = ({ value }: { value: unknown }) => (typeof value === 'string' ? value.trim() : value);

export class CreateEventDto {
  @ApiProperty({ example: 'Rooftop jazz night' })
  @Transform(trim)
  @IsString()
  @Length(3, 80, { message: 'The event name must have 3 to 80 characters' })
  readonly name: string;

  @ApiProperty({ example: '2030-05-14T18:30:00.000Z' })
  @Type(() => Date)
  @IsDate({ message: 'Pick a date and time' })
  @MinDate(() => new Date(), { message: 'The event must be in the future' })
  readonly date: Date;

  @ApiProperty({ example: 'The Loft, Florentin' })
  @Transform(trim)
  @IsString()
  @Length(2, 120, { message: 'The location must have 2 to 120 characters' })
  readonly location: string;

  @ApiProperty({ required: false })
  @ValidateIf((_, value) => value !== undefined)
  @IsString()
  @MaxLength(2000, { message: 'The description can have up to 2000 characters' })
  readonly description?: string;

  @ApiProperty({ required: false, description: 'The organizer approves every participant' })
  @IsOptional()
  @IsBoolean()
  readonly isPrivate?: boolean;
}

export class EditEventDto extends PartialType(OmitType(CreateEventDto, ['isPrivate']), {
  skipNullProperties: false,
}) {}

export class SearchEventDto {
  @ApiProperty({ required: false, example: 'jazz', description: 'Part of a name or a location' })
  @IsOptional()
  @IsString()
  @MaxLength(80)
  readonly q?: string;
}

export class RateEventDto {
  @ApiProperty({ description: 'Event id' })
  @IsMongoId()
  readonly _id: string;

  @ApiProperty({ minimum: 1, maximum: 5 })
  @IsNumber()
  @Min(1)
  @Max(5)
  readonly rating: number;
}
