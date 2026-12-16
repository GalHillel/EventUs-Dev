import { randomBytes, scrypt, timingSafeEqual } from 'node:crypto';
import { promisify } from 'node:util';

const derive = promisify<string, Buffer, number, Buffer>(scrypt);
const KEY_LENGTH = 64;

/** Returns "salt:key" in hex. The salt is random, so equal passwords get different hashes. */
export async function hashPassword(password: string): Promise<string> {
  const salt = randomBytes(16);
  const key = await derive(password, salt, KEY_LENGTH);
  return `${salt.toString('hex')}:${key.toString('hex')}`;
}

/** The time of one check, for an email that has no account. Without it a fast answer would reveal that. */
const nobody = hashPassword(randomBytes(16).toString('hex'));
export const verifyNobody = async (password: string): Promise<false> => {
  await verifyPassword(password, await nobody);
  return false;
};

export async function verifyPassword(password: string, stored: string): Promise<boolean> {
  const [salt, key] = stored.split(':').map((part) => Buffer.from(part, 'hex'));
  if (!salt?.length || key?.length !== KEY_LENGTH) {
    return false;
  }
  return timingSafeEqual(await derive(password, salt, KEY_LENGTH), key);
}
