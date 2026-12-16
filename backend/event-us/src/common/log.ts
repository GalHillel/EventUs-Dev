import { LoggerService } from '@nestjs/common';

const SERVICE = process.env.SERVICE_NAME || 'eventus-api';
export const VERSION = process.env.APP_VERSION || 'dev';

export function log(level: string, msg: string, extra: Record<string, unknown> = {}) {
  if (process.env.LOG === 'off') {
    return;
  }
  const line = { time: new Date().toISOString(), level, service: SERVICE, version: VERSION, msg, ...extra };
  process.stdout.write(`${JSON.stringify(line)}\n`);
}

export class JsonLogger implements LoggerService {
  log(m: unknown, context?: string) {
    log('info', String(m), { context });
  }
  error(m: unknown, stack?: string, context?: string) {
    log('error', String(m), { context, stack });
  }
  warn(m: unknown, context?: string) {
    log('warn', String(m), { context });
  }
  debug(m: unknown, context?: string) {
    log('debug', String(m), { context });
  }
  verbose(m: unknown, context?: string) {
    log('debug', String(m), { context });
  }
}
