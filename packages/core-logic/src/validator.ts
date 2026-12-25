import type { KopruSettings } from "./types.js";

export function domainMatchesList(hostname: string, domains: string[]): boolean {
  const host = hostname.toLowerCase();
  return domains.some((raw) => {
    const d = raw.toLowerCase().trim();
    return d.length > 0 && (host === d || host.endsWith("." + d));
  });
}

export function validateSettingsShape(input: unknown): { ok: boolean; errors: string[] } {
  const errors: string[] = [];
  if (!input || typeof input !== "object") {
    return { ok: false, errors: ["Ayar verisi nesne olmalı."] };
  }
  const s = input as Partial<KopruSettings>;
  if (typeof s.schemaVersion !== "number" || s.schemaVersion < 1) {
    errors.push("schemaVersion >= 1 olmalı.");
  }
  const required = ["appearance", "performance", "translation", "ai", "bridge", "home"] as const;
  for (const key of required) {
    if (!s[key] || typeof s[key] !== "object") {
      errors.push(`Eksik blok: ${key}`);
    }
  }
  if (s.performance && (s.performance.maxLiveTabs < 1 || s.performance.maxLiveTabs > 12)) {
    errors.push("maxLiveTabs 1..12 aralığında olmalı.");
  }
  if (s.bridge && (s.bridge.maxChunkKb < 16 || s.bridge.maxChunkKb > 64)) {
    errors.push("maxChunkKb 16..64 aralığında olmalı.");
  }
  return { ok: errors.length === 0, errors };
}
