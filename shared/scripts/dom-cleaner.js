/* Çerez pencerelerini gizler ve otomatik oynayan videoları durdurur */
(function () {
  if (window.__kopruCleanerReady) return;
  window.__kopruCleanerReady = true;

  const DEFAULT_SELECTORS = [
    "#onetrust-consent-sdk",
    ".cc-window",
    "[id*='cookie-banner']",
    "[class*='cookie-consent']"
  ];

  function clean(selectors, stopAutoplay) {
    for (const sel of selectors) {
      document.querySelectorAll(sel).forEach((el) => {
        el.style.setProperty("display", "none", "important");
      });
    }
    if (stopAutoplay) {
      document.querySelectorAll("video[autoplay]").forEach((v) => {
        v.autoplay = false;
        if (!v.paused) v.pause();
      });
    }
  }

  window.KopruCleaner = {
    run(opts) {
      const options = opts || {};
      const selectors = Array.isArray(options.cookieSelectors) ? options.cookieSelectors : DEFAULT_SELECTORS;
      clean(selectors, options.blockAutoplayVideo !== false);
    }
  };
})();
