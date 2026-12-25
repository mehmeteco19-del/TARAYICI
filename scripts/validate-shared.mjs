import fs from "node:fs";
import path from "node:path";
import vm from "node:vm";

const root = process.cwd();
const jsonFiles = [
  "shared/schema/settings.schema.json",
  "shared/schema/default-settings.json",
  "shared/schema/bridge-message.schema.json",
  "shared/schema/tab-snapshot.schema.json",
  "shared/schema/web-memory.schema.json",
  "shared/theme/tokens.json",
  "shared/rules/raw-mode-domains.json",
  "shared/rules/keep-alive-domains.json",
  "shared/rules/blocklist-minimal.json",
  "firebase/firebase.json",
  "firebase/firestore.indexes.json",
  "packages/core-logic/package.json",
  "packages/core-logic/tsconfig.json",
  "apps/desktop-tauri/src-tauri/tauri.conf.json",
  "apps/desktop-tauri/src-tauri/capabilities/default.json"
];

let failed = false;
for (const rel of jsonFiles) {
  const full = path.join(root, rel);
  try {
    const raw = fs.readFileSync(full, "utf8");
    const parsed = JSON.parse(raw);
    if (rel.endsWith("default-settings.json")) {
      const forbidden = ["apiKey", "geminiApiKey", "token", "password"];
      for (const k of forbidden) {
        if (raw.toLowerCase().includes(`"${k.toLowerCase()}"`)) {
          throw new Error(`Gizli alan bulunmamali: ${k}`);
        }
      }
      if (!parsed.schemaVersion || !parsed.appearance || !parsed.performance || !parsed.translation) {
        throw new Error("Temel ayar bloklari eksik.");
      }
    }
    console.log("[OK JSON]", rel);
  } catch (err) {
    console.error("[HATA JSON]", rel, err.message);
    failed = true;
  }
}

const jsFiles = [
  "shared/scripts/translator-viewport.js",
  "shared/scripts/dom-cleaner.js",
  "shared/scripts/reader-mode.js",
  "shared/scripts/selection-mini-bar.js"
];

for (const rel of jsFiles) {
  const full = path.join(root, rel);
  try {
    const code = fs.readFileSync(full, "utf8");
    new vm.Script(code, { filename: rel });
    console.log("[OK JS]", rel);
  } catch (err) {
    console.error("[HATA JS]", rel, err.message);
    failed = true;
  }
}

if (failed) {
  process.exit(1);
}
console.log("Tum ortak dosyalar basariyla dogrulandi.");
