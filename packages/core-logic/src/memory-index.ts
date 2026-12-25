import type { WebMemoryEntry } from "./types.js";

export function searchMemory(entries: WebMemoryEntry[], query: string, limit = 10): WebMemoryEntry[] {
  const q = query.trim().toLowerCase();
  if (!q) return entries.slice(0, limit);
  const terms = q.split(/\s+/).filter(Boolean);

  return entries
    .map((entry) => {
      const hay = `${entry.title} ${entry.summary} ${entry.highlight ?? ""} ${entry.tags.join(" ")} ${entry.url}`.toLowerCase();
      let score = 0;
      for (const t of terms) {
        if (entry.title.toLowerCase().includes(t)) score += 3;
        if (entry.tags.some((tag) => tag.toLowerCase().includes(t))) score += 2;
        if (hay.includes(t)) score += 1;
      }
      return { entry, score };
    })
    .filter((x) => x.score > 0)
    .sort((a, b) => b.score - a.score)
    .slice(0, limit)
    .map((x) => x.entry);
}
