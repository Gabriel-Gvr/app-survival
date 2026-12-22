import { Capacitor, registerPlugin } from '@capacitor/core';
import type { PluginListenerHandle } from '@capacitor/core';
import { App } from '@capacitor/app';
import type {
  AppSurvivalNative,
  GuardOptions,
  RestoredEvent,
  UnreportedExits
} from './definitions';

export * from './definitions';

const Native = registerPlugin<AppSurvivalNative>('AppSurvival');

const isAndroid = () => Capacitor.getPlatform() === 'android';

async function guard<T>(run: () => Promise<T>, options: GuardOptions = {}) {
  if (!isAndroid()) return run();
  const { token } = await Native.begin({
    context: options.context,
    notification: options.notification
  });
  try {
    return await run();
  } finally {
    await Native.end({ token });
  }
}

function onRestored(
  listener: (event: RestoredEvent) => void
): Promise<PluginListenerHandle> {
  return App.addListener('appRestoredResult', async event => {
    const { context } = isAndroid()
      ? await Native.takeContext()
      : { context: null };
    if (isAndroid()) await Native.end();
    listener({
      context,
      pluginId: event.pluginId,
      methodName: event.methodName,
      result: event.success ? (event.data as Record<string, unknown>) : null,
      error: event.success ? null : (event.error?.message ?? null)
    });
  });
}

async function getUnreportedExits(): Promise<UnreportedExits | null> {
  if (!isAndroid()) return null;
  return Native.getUnreportedExits();
}

async function acknowledgeExits(until: number) {
  if (!isAndroid()) return;
  await Native.acknowledgeExits({ until });
}

async function requestNotificationPermission() {
  if (!isAndroid()) return 'granted';
  const current = await Native.checkPermissions();
  if (current.notifications === 'granted') return 'granted';
  const requested = await Native.requestPermissions();
  return requested.notifications;
}

async function getStatus() {
  if (!isAndroid()) return null;
  return Native.getStatus();
}

export const AppSurvival = {
  guard,
  onRestored,
  getUnreportedExits,
  acknowledgeExits,
  requestNotificationPermission,
  getStatus
};
