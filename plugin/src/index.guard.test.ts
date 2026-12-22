import { beforeEach, describe, expect, it, vi } from 'vitest';
import { mocks, resetNative } from './test/nativeMock';
import { AppSurvival } from './index';

const options = {
  context: { route: '/form/3', field: 'photo' },
  notification: { title: 'Waiting for the photo' }
};

describe('guard', () => {
  beforeEach(() => {
    resetNative();
  });

  it('starts the guard with the context and the notification', async () => {
    await AppSurvival.guard(() => Promise.resolve('photo'), options);

    expect(mocks.native.begin).toHaveBeenCalledWith(options);
  });

  it('starts the guard before opening the system screen', async () => {
    const open = vi.fn().mockResolvedValue('photo');

    await AppSurvival.guard(open, options);

    expect(mocks.native.begin.mock.invocationCallOrder[0]).toBeLessThan(
      open.mock.invocationCallOrder[0]
    );
  });

  it('returns what the system screen returned', async () => {
    const result = await AppSurvival.guard(() => Promise.resolve('photo'));

    expect(result).toBe('photo');
  });

  it('ends only its own guard after the system screen returns', async () => {
    await AppSurvival.guard(() => Promise.resolve('photo'));

    expect(mocks.native.end).toHaveBeenCalledWith({ token: 'guard-1' });
  });

  it('ends the guard when the system screen fails', async () => {
    await AppSurvival.guard(() => Promise.reject(new Error('cancelled'))).catch(
      () => undefined
    );

    expect(mocks.native.end).toHaveBeenCalledTimes(1);
  });

  it('passes the failure of the system screen to the caller', async () => {
    const call = AppSurvival.guard(() => Promise.reject(new Error('cancelled')));

    await expect(call).rejects.toThrow('cancelled');
  });

  it('opens the system screen without the guard outside Android', async () => {
    mocks.platform = 'ios';

    await AppSurvival.guard(() => Promise.resolve('photo'), options);

    expect(mocks.native.begin).not.toHaveBeenCalled();
  });
});
