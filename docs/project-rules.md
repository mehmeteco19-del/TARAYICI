# Proje Kuralları (Antigravity Bağlam Dosyası)

## 1. Donanım ve Çalışma Disiplini
- Masaüstü hedefi: Lenovo laptop (8 GB RAM, Windows; Ubuntu dual-boot uyumlu).
- Mobil hedefi: Honor 400 (8 GB fiziksel + 8 GB sanal RAM, MagicOS).
- 8 GB RAM sınırı nedeniyle yerelde aynı anda Rust (`cargo`) ve Android (`gradle`) derlemesi çalıştırılmaz. Derlemeler `.github/workflows/` üzerinden GitHub Actions ile alınır.
- Windows (WebView2/Chromium) ve Ubuntu (WebKitGTK) farkı nedeniyle `shared/scripts/` altındaki betiklerde yalnızca standart Web API'leri kullanılır.

## 2. Görsel Tasarım Sistemi
- Tema: minimalist, yüksek kontrastlı siyah-beyaz-lacivert.
- Arka plan: `#05070A`, yükseltilmiş katman: `#080B10`, kart/yüzey: `#0B1220`, hover: `#0F1A2E`.
- Vurgu: `#1E3A8A` (ana lacivert), `#254EDB` (parlak), `#172554` (derin).
- Metin: `#FFFFFF`, `#CBD5E1`, `#94A3B8`.
- Tipografi: `Plus Jakarta Sans` (sistem yedekli). İnce lacivert scrollbar, opsiyonel sıcak göz konforu filtresi.
- Ana ekran sade kalır; detaylı özelleştirmelerin tamamı Ayarlar panelinde toplanır.

## 3. Performans ve Kullanıcı Alışkanlıkları
- Öncelik minimum RAM: canlı sekme tavanı (Lenovo varsayılan `4`, Honor 400 varsayılan `2`), otomatik uyutma ve Cold Snapshot.
- Varsayılan korunan (asla uyutulmayan) domain: `music.youtube.com` (YouTube Müzik; Spotify eklenmez).
- Otomatik çeviri: Türkçe hedef, görünür alan önceliği + yerel hash önbelleği + hibrit mod + site bazlı Ham Mod listesi.

## 4. Güvenlik ve Gizlilik
- API anahtarları hiçbir zaman `default-settings.json` veya Firestore içine yazılmaz (masaüstü: OS Keyring, Android: Keystore).
- `neverSendDomains` içindeki sitelerin metni AI uç noktalarına gönderilmez.
- Yarı-otonom ajanlar yalnızca hazırlar; form gönderme, ödeme, indirme veya dışarı dosya gönderme işlemleri açık kullanıcı onayı gerektirir (prompt injection koruması).
- Sayfa içeriği DOM'a eklenirken `innerHTML` yerine `textContent` / güvenli düğüm oluşturulur.

## 5. İletişim Tercihi
- Kullanıcıya teknik terim yığını yerine kısa, sade ve somut güncellemeler ver.
