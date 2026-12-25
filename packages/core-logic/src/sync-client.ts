import type { DeviceId, KopruSettings } from "./types.js";

export function applyDeviceOverrides(settings: KopruSettings, deviceId: DeviceId): KopruSettings {
  const override = settings.deviceOverrides?.[deviceId];
  if (!override) return settings;
  return {
    ...settings,
    appearance: {
      ...settings.appearance,
      autoHideSidebar: override.autoHideSidebar ?? settings.appearance.autoHideSidebar
    },
    performance: {
      ...settings.performance,
      maxLiveTabs: override.maxLiveTabs ?? settings.performance.maxLiveTabs,
      autoSleepMinutes: override.autoSleepMinutes ?? settings.performance.autoSleepMinutes
    }
  };
}

export function mergeSettingsByTimestamp(local: KopruSettings, remote: KopruSettings): KopruSettings {
  const localTs = Date.parse(local.updatedAt || "1970-01-01T00:00:00Z");
  const remoteTs = Date.parse(remote.updatedAt || "1970-01-01T00:00:00Z");
  return remoteTs >= localTs ? remote : local;
}
