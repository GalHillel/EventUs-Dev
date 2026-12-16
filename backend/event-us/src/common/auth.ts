import {
  CanActivate,
  createParamDecorator,
  ExecutionContext,
  ForbiddenException,
  Injectable,
  SetMetadata,
  UnauthorizedException,
} from '@nestjs/common';
import { Reflector } from '@nestjs/core';
import { JwtService } from '@nestjs/jwt';
import { randomBytes } from 'node:crypto';

import { log } from './log';

export const USER_TYPES = ['Organizer', 'Participant'] as const;
export type UserType = (typeof USER_TYPES)[number];

/** Who sent the request. It always comes from the signed token, never from the body. */
export interface Caller {
  id: string;
  type: UserType;
}

const PUBLIC = 'isPublic';

/** Opens a route to callers without a token. Every other route is closed by default. */
export const Public = () => SetMetadata(PUBLIC, true);

export const CurrentUser = createParamDecorator(
  (_: unknown, context: ExecutionContext): Caller => context.switchToHttp().getRequest().caller,
);

/** The replicas must share one secret, so production refuses to start without it. */
export function jwtSecret(): string {
  if (process.env.JWT_SECRET) {
    return process.env.JWT_SECRET;
  }
  if (process.env.NODE_ENV === 'production') {
    throw new Error('JWT_SECRET is required in production');
  }
  log('warn', 'JWT_SECRET is not set, using a random one: sessions end when the server restarts');
  return randomBytes(32).toString('hex');
}

@Injectable()
export class AuthGuard implements CanActivate {
  constructor(
    private readonly jwt: JwtService,
    private readonly reflector: Reflector,
  ) {}

  async canActivate(context: ExecutionContext): Promise<boolean> {
    if (this.reflector.getAllAndOverride<boolean>(PUBLIC, [context.getHandler(), context.getClass()])) {
      return true;
    }
    const request = context.switchToHttp().getRequest();
    const [scheme, token] = (request.headers.authorization ?? '').split(' ');
    if (scheme !== 'Bearer' || !token) {
      throw new UnauthorizedException('Sign in first');
    }
    try {
      const payload = await this.jwt.verifyAsync<{ sub: string; type: UserType }>(token);
      request.caller = { id: payload.sub, type: payload.type } satisfies Caller;
      return true;
    } catch {
      throw new UnauthorizedException('Your session has ended. Sign in again');
    }
  }
}

export function requireSelf(caller: Caller, userId: string): void {
  if (caller.id !== userId) {
    throw new ForbiddenException('This belongs to another user');
  }
}

export function requireType(caller: Caller, type: UserType): void {
  if (caller.type !== type) {
    throw new ForbiddenException(`This needs an account of type ${type}`);
  }
}
