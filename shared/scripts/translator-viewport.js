/* Standart Web API tabanlı (WebView2 + WebKitGTK + Android WebView) görünür alan çeviricisi */
(function () {
  if (window.__kopruTranslatorReady) return;
  window.__kopruTranslatorReady = true;

  const SKIP_TAGS = new Set(["SCRIPT", "STYLE", "NOSCRIPT", "CODE", "PRE", "INPUT", "TEXTAREA", "SELECT", "OPTION"]);
  const localCache = new Map();
  let config = {
    enabled: true,
    rawModeDomains: [],
    bilingualHover: true,
    style: "sade",
    targetLang: "tr"
  };

  function hashText(str) {
    let h = 5381;
    for (let i = 0; i < str.length; i++) {
      h = ((h << 5) + h) ^ str.charCodeAt(i);
    }
    return (h >>> 0).toString(36);
  }

  function isRawDomain(hostname) {
    return config.rawModeDomains.some((d) => hostname === d || hostname.endsWith("." + d));
  }

  function shouldSkip(el) {
    if (!el || SKIP_TAGS.has(el.tagName)) return true;
    if (el.isContentEditable) return true;
    return false;
  }

  async function requestBatchTranslation(texts) {
    const missing = [];
    const missingKeys = [];
    for (const t of texts) {
      const k = config.targetLang + ":" + config.style + ":" + hashText(t);
      if (!localCache.has(k)) {
        missing.push(t);
        missingKeys.push(k);
      }
    }
    if (missing.length > 0 && typeof window.__kopruTranslateBridge === "function") {
      try {
        const translated = await window.__kopruTranslateBridge(missing, {
          targetLang: config.targetLang,
          style: config.style
        });
        if (Array.isArray(translated)) {
          translated.forEach((tr, idx) => {
            if (typeof tr === "string" && tr.trim()) {
              localCache.set(missingKeys[idx], tr);
            }
          });
        }
      } catch (_err) {
        // Çeviri başarısızsa orijinal metin korunur.
      }
    }
    return texts.map((t) => {
      const k = config.targetLang + ":" + config.style + ":" + hashText(t);
      return localCache.get(k) || t;
    });
  }

  const pendingElements = new Set();
  let flushTimer = null;

  function scheduleFlush() {
    if (flushTimer) return;
    flushTimer = setTimeout(async () => {
      flushTimer = null;
      const batch = Array.from(pendingElements).slice(0, 20);
      batch.forEach((el) => pendingElements.delete(el));
      if (!batch.length || !config.enabled || isRawDomain(location.hostname)) return;

      const originals = batch.map((el) => el.dataset.kopruOrig || el.textContent.trim());
      const translated = await requestBatchTranslation(originals);
      batch.forEach((el, idx) => {
        if (!el.dataset.kopruOrig) el.dataset.kopruOrig = originals[idx];
        el.textContent = translated[idx];
        if (config.bilingualHover) {
          el.title = "Orijinal: " + el.dataset.kopruOrig;
        }
        el.dataset.kopruTranslated = "1";
      });
      if (pendingElements.size > 0) scheduleFlush();
    }, 180);
  }

  const observer = new IntersectionObserver((entries) => {
    if (!config.enabled || isRawDomain(location.hostname)) return;
    for (const entry of entries) {
      if (!entry.isIntersecting) continue;
      const el = entry.target;
      observer.unobserve(el);
      if (el.dataset.kopruTranslated === "1" || shouldSkip(el)) continue;
      if (el.children.length === 0 && el.textContent && el.textContent.trim().length > 2) {
        pendingElements.add(el);
      }
    }
    if (pendingElements.size > 0) scheduleFlush();
  }, { rootMargin: "120px 0px" });

  function scanRoot(root) {
    if (!config.enabled || isRawDomain(location.hostname)) return;
    const nodes = root.querySelectorAll("p, h1, h2, h3, h4, li, button, a, td, th, figcaption, blockquote");
    nodes.forEach((el) => {
      if (!shouldSkip(el) && el.dataset.kopruTranslated !== "1") observer.observe(el);
    });
  }

  window.KopruTranslator = {
    configure(next) {
      config = Object.assign({}, config, next || {});
      if (config.enabled && !isRawDomain(location.hostname)) scanRoot(document.body);
    },
    restoreOriginal() {
      document.querySelectorAll("[data-kopru-orig]").forEach((el) => {
        el.textContent = el.dataset.kopruOrig;
        delete el.dataset.kopruTranslated;
        el.removeAttribute("title");
      });
    },
    scan() {
      scanRoot(document.body);
    }
  };
})();
