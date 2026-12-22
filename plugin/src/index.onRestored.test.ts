import { beforeEach, describe, expect, it, vi } from 'vitest';
import { mocks, resetNative } from './test/nativeMock';
import { AppSurvival } from './index';

function restoredEvent(overrides = {}) {
  return {
    pluginId: 'Camera',
    methodName: 'getPhoto',
    success: true,
    data: { base64String: 'abc', format: 'jpeg' },
    ...overrides
  };
}

async function restore(event: unknown) {
  const listener = vi.fn();
  await AppSurvival.onRestored(listener);
  await mocks.restoredListener?.(event);
  return listener;
}

describe('onRestored', () => {
  beforeEach(() => {
    resetNative();
  });

  it('hands the saved context and the result to the app', async () => {
    const listener = await restore(restoredEvent());

    expect(listener).toHaveBeenCalledWith({
      context: { field: 'photo' },
      pluginId: 'Camera',
      methodName: 'getPhoto',
      result: { base64String: 'abc', format: 'jpeg' },
      error: null
    });
  });

  it('reports a cancelled screen without a result and with its error', async () => {
    const listener = await restore(
      restoredEvent({ success: false, data: undefined, error: { message: 'User cancelled photos app' } })
    );

    expect(listener).toHaveBeenCalledWith(
      expect.objectContaining({ result: null, error: 'User cancelled photos app' })
    );
  });

  it('ends whatever guard is on once the restored result reaches the app', async () => {
    await restore(restoredEvent());

    expect(mocks.native.end).toHaveBeenCalledWith();
  });

  it('gives no saved context outside Android', async () => {
    mocks.platform = 'ios';

    const listener = await restore(restoredEvent());

    expect(listener).toHaveBeenCalledWith(expect.objectContaining({ context: null }));
  });
});
