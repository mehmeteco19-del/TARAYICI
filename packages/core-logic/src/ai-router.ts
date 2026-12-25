import type { KopruSettings } from "./types.js";
import { domainMatchesList } from "./validator.js";

export type AiTaskKind =
  | "translate"
  | "summarize"
  | "classify"
  | "ocr"
  | "intent-synthesis"
  | "deep-compare"
  | "page-transform";

export interface AiRouteDecision {
  allowed: boolean;
  reason?: string;
  tier: "fast" | "deep" | "local-fallback";
  requiresUserApproval: boolean;
}

const FAST_TASKS = new Set<AiTaskKind>(["translate", "summarize", "classify", "ocr"]);

export function decideAiRoute(
  task: AiTaskKind,
  sourceUrl: string | null,
  settings: KopruSettings,
  isOffline = false
): AiRouteDecision {
  if (sourceUrl) {
    try {
      const host = new URL(sourceUrl).hostname;
      if (domainMatchesList(host, settings.ai.neverSendDomains)) {
        return {
          allowed: false,
          reason: "Bu site AI'a gönderilmeyecek domain listesinde.",
          tier: "fast",
          requiresUserApproval: true
        };
      }
    } catch {
      // Geçersiz URL metni ise domain kontrolü atlanır.
    }
  }

  if (isOffline && settings.ai.localLlmFallbackEnabled && settings.ai.localLlmEndpoint) {
    return {
      allowed: true,
      tier: "local-fallback",
      requiresUserApproval: settings.ai.requireUserApprovalForActions
    };
  }

  let tier: "fast" | "deep" = FAST_TASKS.has(task) ? "fast" : "deep";
  if (settings.ai.routingMode === "fast-only") tier = "fast";
  if (settings.ai.routingMode === "deep-only") tier = "deep";

  return {
    allowed: true,
    tier,
    requiresUserApproval: settings.ai.requireUserApprovalForActions
  };
}
