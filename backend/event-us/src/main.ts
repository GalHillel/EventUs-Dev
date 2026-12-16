import { NestFactory } from '@nestjs/core';
import { DocumentBuilder, SwaggerModule } from '@nestjs/swagger';

import { AppModule } from './app.module';
import { configureApp } from './app.setup';
import { JsonLogger, log } from './common/log';

const PORT = Number.parseInt(process.env.PORT || '3000', 10);
const HOST = process.env.HOST || '0.0.0.0';

async function bootstrap() {
  const app = await NestFactory.create(AppModule, { logger: new JsonLogger() });
  configureApp(app);

  const options = new DocumentBuilder()
    .setTitle('EventUs API')
    .setVersion(process.env.APP_VERSION || 'dev')
    .addBearerAuth()
    .addSecurityRequirements('bearer')
    .build();
  SwaggerModule.setup('docs', app, SwaggerModule.createDocument(app, options));

  await app.listen(PORT, HOST);
  log('info', 'server started', { port: PORT, host: HOST });
}

process.on('unhandledRejection', (reason) => log('error', 'unhandled rejection', { reason: String(reason) }));
process.on('uncaughtException', (err: Error) => {
  log('error', 'uncaught exception', { reason: err.message });
  process.exit(1);
});

bootstrap();
