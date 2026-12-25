# Köprü Tarayıcı (Başlangıç İskeleti)

Minimalist, yüksek kontrastlı (`#05070A` / `#1E3A8A`), düşük RAM odaklı kişisel AI tarayıcı monoreposu.
Lenovo (8 GB RAM, Windows / Ubuntu) ve Honor 400 (Android) için ortak şema ve betikler tek yerde toplanır.

## Hemen Bakmak İçin (Kurulumsuz)
1. Zip dosyasını klasöre çıkar.
2. `apps/desktop-tauri/ui/index.html` dosyasını çift tıklayıp Zen Browser (veya herhangi bir tarayıcı) ile aç.
3. Sık kullanılanlar, Niyet Çubuğu, otomatik çeviri demosu, Chatbox çekmecesi ve tüm Ayarlar paneli doğrudan çalışır (veriler tarayıcı `localStorage` alanında tutulur).

## Antigravity ile Devam Etmek İçin
1. Antigravity'de bu `kopru-browser` klasörünü aç.
2. `ANTIGRAVITY_ILK_MESAJ.txt` içindeki kısa mesajı kopyalayıp yapıştır.
3. Ağır derlemeleri (Windows/Ubuntu Tauri ve Android APK) 8 GB RAM'li Lenovo'da değil, `.github/workflows/` altındaki GitHub Actions akışlarında çalıştır.

## Klasör Özeti
- `docs/`: Antigravity kuralları, mimari özet ve karar günlüğü.
- `shared/`: İki cihazın ortak ayar şeması, tema sabitleri, AI promptları, site kuralları ve WebView JS betikleri.
- `packages/core-logic/`: İstemciden bağımsız TypeScript çekirdeği (AI yönlendirme, senkronizasyon, WebRTC parça aktarımı, hafıza arama).
- `apps/desktop-tauri/`: Lenovo masaüstü istemcisi (UI önizleme + Rust/Tauri 2 çekirdeği).
- `apps/android-kotlin/`: Honor 400 Android kabuğu (Compose, Paylaş menüsü, WebView enjeksiyonu, ALO kancası).
- `firebase/`: Firestore ve geçici Storage güvenlik kuralları.
- `.github/workflows/`: Şema kontrolü ve bulut derleme akışları.

> **Önemli Not:** API anahtarları (`GEMINI_API_KEY` vb.) asla JSON ayarlarına veya Git reposuna yazılmaz. `firebase/google-services.json`, `.env` ve anahtar dosyaları `.gitignore` ile korunur. Paket/eylem sürüm numaralarını ilk derleme öncesinde GitHub Actions veya Antigravity ile güncel kararlı sürümlere kilitle.
