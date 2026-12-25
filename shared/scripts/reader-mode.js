/* Yüksek kontrastlı #05070A / #1E3A8A okuma katmanı */
(function () {
  if (window.__kopruReaderReady) return;
  window.__kopruReaderReady = true;

  const OVERLAY_ID = "kopru-reader-overlay";

  function close() {
    const old = document.getElementById(OVERLAY_ID);
    if (old) old.remove();
  }

  function open() {
    close();
    const article = document.querySelector("article") || document.querySelector("main") || document.body;
    const paragraphs = Array.from(article.querySelectorAll("h1, h2, h3, p, li"))
      .map((n) => ({ tag: n.tagName.toLowerCase(), text: (n.textContent || "").trim() }))
      .filter((n) => n.text.length > 0);

    const wrap = document.createElement("div");
    wrap.id = OVERLAY_ID;
    Object.assign(wrap.style, {
      position: "fixed", inset: "0", zIndex: "2147483646",
      background: "#05070A", color: "#FFFFFF", overflowY: "auto",
      padding: "40px 20px", fontFamily: "Plus Jakarta Sans, system-ui, sans-serif"
    });

    const box = document.createElement("div");
    Object.assign(box.style, { maxWidth: "720px", margin: "0 auto", lineHeight: "1.75" });

    const btn = document.createElement("button");
    btn.textContent = "Okuma Modunu Kapat";
    Object.assign(btn.style, {
      background: "#1E3A8A", color: "#FFFFFF", border: "1px solid rgba(59,130,246,0.28)",
      padding: "8px 14px", borderRadius: "10px", cursor: "pointer", marginBottom: "24px"
    });
    btn.addEventListener("click", close);
    box.appendChild(btn);

    for (const item of paragraphs) {
      const node = document.createElement(item.tag === "li" ? "p" : item.tag);
      node.textContent = item.tag === "li" ? "• " + item.text : item.text;
      node.style.color = item.tag.startsWith("h") ? "#FFFFFF" : "#CBD5E1";
      node.style.marginBottom = "14px";
      box.appendChild(node);
    }

    wrap.appendChild(box);
    document.body.appendChild(wrap);
  }

  window.KopruReader = { open, close, toggle() { document.getElementById(OVERLAY_ID) ? close() : open(); } };
})();
