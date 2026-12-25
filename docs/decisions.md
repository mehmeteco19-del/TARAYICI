# Teknik Karar Günlüğü

- **2026-12-25 | Hibrit mimari:** Tek kodlu Tauri mobil yerine masaüstünde Tauri 2 + Android'de ince Kotlin kabuğu seçildi (paylaşım menüsü, Keystore, galeri ve WebView kontrolü mobilde native daha kararlı).
- **2026-12-25 | Tek kaynak (`shared/`):** Ayar şeması, tema sabitleri, promptlar, domain kuralları ve WebView JS betikleri tek klasörde tutularak iki istemcinin ayrışması önlendi.
- **2026-12-25 | Çift kanallı Chatbox:** Firestore büyük video taşımak için kullanılmaz; metaveri Firestore'da, dosya aktarımı LAN WebRTC veya geçici TTL depolamada çalışır.
- **2026-12-25 | Bulut derleme:** Lenovo 8 GB RAM kısıtı nedeniyle Tauri ve Gradle derlemeleri GitHub Actions'a alındı.
