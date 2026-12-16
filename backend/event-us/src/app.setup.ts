import { INestApplication, ValidationPipe } from '@nestjs/common';

/** Shared by the server and the end-to-end tests, so the tests run the same pipeline. */
export function configureApp(app: INestApplication): void {
  // whitelist drops unknown fields: a client cannot set its own rating or user type.
  app.useGlobalPipes(new ValidationPipe({ transform: true, whitelist: true }));
  app.enableShutdownHooks();
}
