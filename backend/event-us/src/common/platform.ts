import {
  Controller,
  Get,
  InternalServerErrorException,
  NotFoundException,
  ServiceUnavailableException,
} from '@nestjs/common';
import { InjectConnection } from '@nestjs/mongoose';
import { NextFunction, Request, Response } from 'express';
import { Connection, ConnectionStates } from 'mongoose';

import { Public } from './auth';
import { VERSION, log } from './log';

const HEALTH_PATHS = ['/health/live', '/health/ready'];
const DEFAULT_ERROR_RATE = 0;
const ERROR_RATE = Number.parseFloat(process.env.CHAOS_ERROR_RATE ?? String(DEFAULT_ERROR_RATE));

export function requestLog(req: Request, res: Response, next: NextFunction) {
  const start = process.hrtime.bigint();
  res.on('finish', () => {
    const path = req.originalUrl.split('?')[0];
    const code = res.statusCode;
    const level = code >= 500 ? 'error' : code >= 400 ? 'warn' : 'info';
    log(level, `${req.method} ${path} ${code}`, {
      method: req.method,
      path,
      statusCode: code,
      durationMs: Math.round(Number(process.hrtime.bigint() - start) / 1e4) / 100,
      ip: req.ip,
    });
  });
  next();
}

export function chaos(req: Request, res: Response, next: NextFunction) {
  const path = req.originalUrl.split('?')[0];
  if (!ERROR_RATE || HEALTH_PATHS.includes(path) || Math.random() >= ERROR_RATE) {
    next();
    return;
  }
  res.status(500).json({ statusCode: 500, message: 'Internal Server Error', error: 'chaos' });
}

@Public()
@Controller()
export class PlatformController {
  constructor(@InjectConnection() private readonly connection: Connection) {}

  @Get('health/live')
  live() {
    return { status: 'ok', uptime: Math.round(process.uptime()) };
  }

  @Get('health/ready')
  ready() {
    const state = this.connection.readyState;
    if (state !== ConnectionStates.connected) {
      throw new ServiceUnavailableException({ status: 'not-ready', mongo: state });
    }
    return { status: 'ok', mongo: 'connected', version: VERSION };
  }

  @Get('chaos/status')
  status() {
    return {
      errorRate: ERROR_RATE,
      version: VERSION,
      pod: process.env.POD_NAME || 'local',
    };
  }

  @Get('chaos/boom')
  boom(): never {
    // Closed by default: anyone could use it to push the error rate up and trigger a rollback.
    if (process.env.CHAOS_ENDPOINT !== 'on') {
      throw new NotFoundException();
    }
    throw new InternalServerErrorException('deliberate failure');
  }
}
