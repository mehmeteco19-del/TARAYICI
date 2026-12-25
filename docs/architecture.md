# Mimari Özet

## Üç Ana Parça
1. **Görüntü (İstemci Kabukları):** Masaüstünde Tauri 2 (WebView2 / WebKitGTK), Honor 400'de ince Kotlin + Jetpack Compose + System WebView.
2. **Beyin (Ortak Betikler + AI Yönlendirme):** `shared/scripts/` WebView içine enjekte edilir; `ai-router.ts` hafif görevleri hızlı Flash sınıfı modele, derin sentez görevlerini daha güçlü modele yönlendirir.
3. **Kablo (Firebase + WebRTC Köprüsü):**
   - Metin, link, sekme aktarımı (`tab_handoff`), ayarlar ve web hafızası → Firestore (`users/{uid}/...`).
   - Aynı Wi-Fi'da fotoğraf/video → WebRTC DataChannel (16–64 KB parçalar, buluta çıkmadan).
   - Farklı ağlarda medya → Geçici nesne depolama + TTL otomatik silme.

## Cold Snapshot (Gerçek Uyutma) Akışı
1. Aktif sekme sayısı `maxLiveTabs` üstüne çıkarsa veya sekme `autoSleepMinutes` süresince kullanılmazsa kontrol yapılır.
2. Domain `keepAliveDomains` listesindeyse (ör. `music.youtube.com`) atlanır.
3. URL, başlık, kaydırma konumu ve varsa kısa AI özeti diske (`tab-snapshot.schema.json`) yazılır.
4. WebView örneği bellekten tamamen kaldırılır; kullanıcı sekmeye tekrar tıkladığında yeniden yüklenir.

## Çeviri Motoru Akışı
1. Domain `rawModeDomains` içindeyse çeviri devre dışı kalır (bankacılık, e-Devlet, ÖSYM vb.).
2. `IntersectionObserver` yalnızca ekranda görünen metin düğümlerini seçer; `code`, `pre`, `input`, `textarea` alanları atlanır.
3. Metin özeti (hash) yerel önbellekte varsa doğrudan uygulanır; yoksa seçili hibrit motora gider.
4. İki dilli hover açıkken orijinal metin `data-kopru-orig` özniteliğinde saklanır.
