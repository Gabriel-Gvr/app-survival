export type GuardNotification = {
  title?: string;
  text?: string;
  channelName?: string;
};

export type GuardOptions = {
  context?: Record<string, unknown>;
  notification?: GuardNotification;
};

export type RestoredEvent = {
  context: Record<string, unknown> | null;
  pluginId: string;
  methodName: string;
  result: Record<string, unknown> | null;
  error: string | null;
};

export type AppExit = {
  kind: 'processExit' | 'rendererLoss';
  timestamp: number;
  reason: string;
  description?: string;
  importance?: number;
  pssKb?: number;
  rssKb?: number;
  externalScreenOpen: boolean;
};

export type UnreportedExits = {
  exits: AppExit[];
  until: number;
  appVersion: string;
  device: {
    manufacturer: string;
    model: string;
    androidSdk: number;
    webView?: string;
  };
};

export interface AppSurvivalNative {
  begin(options: GuardOptions): Promise<{ guarded: boolean; token: string }>;
  end(options?: { token?: string }): Promise<void>;
  takeContext(): Promise<{ context: Record<string, unknown> | null }>;
  getUnreportedExits(): Promise<UnreportedExits>;
  acknowledgeExits(options: { until: number }): Promise<void>;
  checkPermissions(): Promise<{ notifications: string }>;
  requestPermissions(): Promise<{ notifications: string }>;
  getStatus(): Promise<{
    guarded: boolean;
    carryOver: boolean;
    rendererRecoveryActive: boolean;
    rendererRecoveries: number;
  }>;
}
