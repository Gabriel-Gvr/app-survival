import { vi } from 'vitest';

export const mocks = {
  platform: 'android',
  restoredListener: undefined as undefined | ((event: unknown) => Promise<void>),
  native: {
    begin: vi.fn(),
    end: vi.fn(),
    takeContext: vi.fn(),
    checkPermissions: vi.fn(),
    requestPermissions: vi.fn(),
    getUnreportedExits: vi.fn(),
    acknowledgeExits: vi.fn(),
    getStatus: vi.fn()
  }
};

vi.mock('@capacitor/core', () => ({
  Capacitor: { getPlatform: () => mocks.platform },
  registerPlugin: () => mocks.native
}));

vi.mock('@capacitor/app', () => ({
  App: {
    addListener: (_event: string, listener: (event: unknown) => Promise<void>) => {
      mocks.restoredListener = listener;
      return Promise.resolve({ remove: vi.fn() });
    }
  }
}));

export function resetNative() {
  vi.clearAllMocks();
  mocks.platform = 'android';
  mocks.restoredListener = undefined;
  mocks.native.begin.mockResolvedValue({ guarded: true, token: 'guard-1' });
  mocks.native.end.mockResolvedValue(undefined);
  mocks.native.takeContext.mockResolvedValue({ context: { field: 'photo' } });
  mocks.native.checkPermissions.mockResolvedValue({ notifications: 'granted' });
  mocks.native.requestPermissions.mockResolvedValue({ notifications: 'granted' });
}
