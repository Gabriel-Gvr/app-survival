import { beforeEach, describe, expect, it } from 'vitest';
import { mocks, resetNative } from './test/nativeMock';
import { AppSurvival } from './index';

describe('requestNotificationPermission', () => {
  beforeEach(() => {
    resetNative();
  });

  it('does not ask again when notifications are already allowed', async () => {
    await AppSurvival.requestNotificationPermission();

    expect(mocks.native.requestPermissions).not.toHaveBeenCalled();
  });

  it('returns what the user answered when notifications were not allowed', async () => {
    mocks.native.checkPermissions.mockResolvedValueOnce({ notifications: 'prompt' });
    mocks.native.requestPermissions.mockResolvedValueOnce({ notifications: 'denied' });

    const result = await AppSurvival.requestNotificationPermission();

    expect(result).toBe('denied');
  });

  it('treats notifications as allowed outside Android', async () => {
    mocks.platform = 'web';

    const result = await AppSurvival.requestNotificationPermission();

    expect(result).toBe('granted');
  });
});
