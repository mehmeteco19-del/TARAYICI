/* Seçili metnin yanında açılan mini AI menüsü */
(function () {
  if (window.__kopruMiniBarReady) return;
  window.__kopruMiniBarReady = true;

  const BAR_ID = "kopru-selection-bar";
  const ACTIONS = [
    { id: "summarize", label: "Özetle" },
    { id: "translate", label: "Türkçeye Çevir" },
    { id: "explain", label: "Basitçe Anlat" },
    { id: "save", label: "Kaydet" }
  ];

  function removeBar() {
    const old = document.getElementById(BAR_ID);
    if (old) old.remove();
  }

  document.addEventListener("mouseup", () => {
    const sel = window.getSelection();
    const text = sel ? sel.toString().trim() : "";
    removeBar();
    if (text.length < 4) return;

    const range = sel.getRangeAt(0);
    const rect = range.getBoundingClientRect();
    const bar = document.createElement("div");
    bar.id = BAR_ID;
    Object.assign(bar.style, {
      position: "fixed",
      left: Math.max(12, Math.min(window.innerWidth - 320, rect.left)) + "px",
      top: Math.max(12, rect.top - 44) + "px",
      display: "flex",
      gap: "6px",
      padding: "6px",
      background: "#0B1220",
      border: "1px solid rgba(59,130,246,0.35)",
      borderRadius: "10px",
      zIndex: "2147483647",
      fontFamily: "Plus Jakarta Sans, system-ui, sans-serif"
    });

    ACTIONS.forEach((act) => {
      const b = document.createElement("button");
      b.textContent = act.label;
      Object.assign(b.style, {
        background: "#172554", color: "#FFFFFF", border: "none",
        borderRadius: "7px", padding: "5px 9px", fontSize: "12px", cursor: "pointer"
      });
      b.addEventListener("click", (e) => {
        e.stopPropagation();
        if (typeof window.__kopruSelectionAction === "function") {
          window.__kopruSelectionAction(act.id, text, location.href);
        }
        removeBar();
      });
      bar.appendChild(b);
    });

    document.body.appendChild(bar);
  });

  document.addEventListener("mousedown", (e) => {
    if (!e.target.closest || !e.target.closest("#" + BAR_ID)) removeBar();
  });
})();
