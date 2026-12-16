import { MiddlewareConsumer, Module, NestModule } from '@nestjs/common';
import { APP_GUARD } from '@nestjs/core';
import { JwtModule } from '@nestjs/jwt';
import { MongooseModule } from '@nestjs/mongoose';

import { AuthGuard, jwtSecret } from './common/auth';
import { PlatformController, chaos, requestLog } from './common/platform';
import { EventModule } from './modules/event/event.module';
import { MessageModule } from './modules/message/message.module';
import { ProfilePicModule } from './modules/profilePic/profilePic.module';
import { UserModule } from './modules/user/user.module';

@Module({
  imports: [
    MongooseModule.forRootAsync({
      useFactory: () => ({
        uri: process.env.MONGODB_URI || 'mongodb://127.0.0.1:27017/EventUs',
        serverSelectionTimeoutMS: 5000,
        retryAttempts: 20,
        retryDelay: 3000,
      }),
    }),
    JwtModule.registerAsync({
      global: true,
      useFactory: () => ({ secret: jwtSecret(), signOptions: { expiresIn: '7d' } }),
    }),
    UserModule,
    EventModule,
    MessageModule,
    ProfilePicModule,
  ],
  controllers: [PlatformController],
  providers: [{ provide: APP_GUARD, useClass: AuthGuard }],
})
export class AppModule implements NestModule {
  configure(consumer: MiddlewareConsumer) {
    consumer.apply(requestLog, chaos).forRoutes('{*path}');
  }
}
