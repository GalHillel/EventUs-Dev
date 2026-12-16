import { ApiProperty, OmitType, PartialType } from '@nestjs/swagger';
import { Transform } from 'class-transformer';
import { IsEmail, IsIn, IsMongoId, IsString, Length, MaxLength, ValidateIf } from 'class-validator';

import { USER_TYPES, UserType } from '../../common/auth';

const trim = ({ value }: { value: unknown }) => (typeof value === 'string' ? value.trim() : value);
const normalizeEmail = ({ value }: { value: unknown }) =>
  typeof value === 'string' ? value.trim().toLowerCase() : value;

export class CreateUserDto {
  @ApiProperty({ example: 'Maya Levi' })
  @Transform(trim)
  @IsString()
  @Length(2, 40, { message: 'The name must have 2 to 40 characters' })
  readonly name: string;

  @ApiProperty({ example: 'maya@example.com' })
  @Transform(normalizeEmail)
  @IsEmail({}, { message: 'Enter a valid email address' })
  readonly email: string;

  @ApiProperty({ example: 'a long password' })
  @IsString()
  @Length(6, 72, { message: 'The password must have 6 to 72 characters' })
  readonly password: string;

  @ApiProperty({ enum: USER_TYPES })
  @IsIn(USER_TYPES)
  readonly user_type: UserType;
}

export class LoginUserDto {
  @ApiProperty({ example: 'maya@example.com' })
  @Transform(normalizeEmail)
  @IsString()
  readonly email: string;

  @ApiProperty()
  @IsString()
  @MaxLength(72)
  readonly password: string;

  @ApiProperty({ enum: USER_TYPES })
  @IsIn(USER_TYPES)
  readonly user_type: UserType;
}

/** A missing field stays as it is. null is not "missing": it would skip the checks and overwrite the value. */
const isSent = (_: object, value: unknown) => value !== undefined;

export class EditUserDto extends PartialType(OmitType(CreateUserDto, ['user_type']), { skipNullProperties: false }) {
  @ApiProperty({ required: false, description: 'Required together with a new password' })
  @ValidateIf(isSent)
  @IsString()
  @MaxLength(72)
  readonly oldPassword?: string;

  @ApiProperty({ required: false })
  @ValidateIf(isSent)
  @IsString()
  @MaxLength(300, { message: 'The bio can have up to 300 characters' })
  readonly bio?: string;

  @ApiProperty({ required: false, description: 'Id that POST /profilepics returned' })
  @ValidateIf(isSent)
  @IsMongoId()
  readonly profile_pic?: string;
}

export class SearchUserDto {
  @ApiProperty({ example: 'maya', description: 'Part of a name' })
  @IsString()
  @Length(2, 40)
  readonly name: string;
}

/** Body of the calls that take one id: { "_id": "..." }. */
export class IdDto {
  @ApiProperty()
  @IsMongoId()
  readonly _id: string;
}
