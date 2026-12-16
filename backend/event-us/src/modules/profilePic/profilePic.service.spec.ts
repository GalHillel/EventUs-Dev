import { imageType } from './profilePic.service';

describe('imageType', () => {
  it('reads the type from the content', () => {
    expect(imageType(Buffer.from([0x89, 0x50, 0x4e, 0x47, 0x0d]))).toBe('image/png');
    expect(imageType(Buffer.from([0xff, 0xd8, 0xff, 0xe0]))).toBe('image/jpeg');
    expect(imageType(Buffer.from('<svg onload="alert(1)">'))).toBeUndefined();
    expect(imageType(Buffer.alloc(0))).toBeUndefined();
  });
});
