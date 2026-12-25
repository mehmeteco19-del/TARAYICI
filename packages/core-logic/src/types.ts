export type DeviceId = "desktop-lenovo" | "mobile-honor400";
export type TranslationMode = "hybrid" | "fast" | "ai";
export type TranslationStyle = "sade" | "teknik" | "birebir";
export type AiRoutingMode = "auto" | "fast-only" | "deep-only";
export type BridgeMessageType = "text" | "link" | "image" | "video" | "file" | "tab_handoff";
export type BridgeTransport = "firestore" | "webrtc-lan" | "cloud-ttl";

export interface FavoriteItem {
  id: string;
  title: string;
  url: string;
  folder: string;
}

export interface DeviceOverride {
  maxLiveTabs?: number;
  autoSleepMinutes?: number;
  autoHideSidebar?: boolean;
  shareMenuAutoOpenBridge?: boolean;
}

export interface KopruSettings {
  schemaVersion: number;
  updatedAt: string;
  appearance: {
    theme: "obsidian-navy" | "oled-navy";
    oledPureBlack: boolean;
    palette: {
      bgVoid: string;
      bgElevated?: string;
      bgSurface: string;
      bgSurfaceHover?: string;
      navy: string;
      navyBright: string;
      navyDeep?: string;
      textPrimary: string;
      textSoft?: string;
      textMuted?: string;
    };
    fontFamily: string;
    fontScale: number;
    autoHideSidebar: boolean;
    warmEyeComfortOverlay: boolean;
    warmOverlayStrength: number;
  };
  performance: {
    maxLiveTabs: number;
    autoSleepMinutes: number;
    coldSnapshotEnabled: boolean;
    blockAdsAndTrackers: boolean;
    blockAutoplayVideo: boolean;
    keepAliveDomains: string[];
  };
  translation: {
    enabledGlobally: boolean;
    targetLang: string;
    mode: TranslationMode;
    viewportOnly: boolean;
    useLocalHashCache: boolean;
    bilingualHover: boolean;
    style: TranslationStyle;
    rawModeDomains: string[];
  };
  ai: {
    routingMode: AiRoutingMode;
    fastModelRole: string;
    deepModelRole: string;
    localLlmFallbackEnabled: boolean;
    localLlmEndpoint: string;
    requireUserApprovalForActions: boolean;
    neverSendDomains: string[];
    defaultOutputLanguage: string;
  };
  bridge: {
    preferLanWebRtc: boolean;
    wifiOnlyMediaUpload: boolean;
    compressVideoBeforeRelay: boolean;
    cloudRelayTtlHours: number;
    maxChunkKb: number;
    muteNotifications: boolean;
  };
  home: {
    showLastBridgeItem: boolean;
    showActiveResearchStrip: boolean;
    favorites: FavoriteItem[];
  };
  deviceOverrides?: Record<string, DeviceOverride>;
}

export interface BridgeMessage {
  id: string;
  senderDevice: DeviceId;
  type: BridgeMessageType;
  text?: string;
  url?: string;
  mediaMeta?: {
    fileName: string;
    mimeType: string;
    sizeBytes: number;
    sha256: string;
    relayObjectPath?: string;
    expiresAt?: string;
  };
  transport: BridgeTransport;
  status: "pending" | "transferring" | "delivered" | "expired" | "failed";
  createdAt: string;
}

export interface WebMemoryEntry {
  id: string;
  url: string;
  title: string;
  highlight?: string;
  summary: string;
  tags: string[];
  savedAt: string;
  sourceDevice: DeviceId;
}
