# Şehrin Efsanesi

© UEK Designer · [www.uekdesigner.com](https://www.uekdesigner.com) · Tüm hakları saklıdır.

- Paket adı: `com.uekdesigner.sehrinefsanesi`
- Android 7.0 (API 24) ve üzeri · hedef Android 16 (API 36)
- Oyunun kendisi: `app/src/main/assets/index.html`

## Derleme

`main` dalına her gönderimde GitHub Actions otomatik derler:

- **APK** (telefona kurup test etmek için) ve **AAB** (Play Store'a yüklemek için)
- Çıktılar: **Actions** sekmesi → son derleme → *Artifacts*, ya da `cikti` dalı
- Sürüm adı `SURUM` dosyasında (ör. `6.2`), sürüm kodu her derlemede otomatik artar

İmza anahtarı `anahtar.p12.enc` dosyasında şifreli durur. Çözmek için repoda
**Settings → Secrets and variables → Actions** altında `ANAHTAR_SIFRE` adlı bir secret olmalı.

## Play Console'da oluşturulacak ürünler (Uygulama içi ürünler)

| Ürün kimliği | Oyun parası | Önerilen fiyat |
|---|---|---|
| `para_10k` | $10.000 | ₺9,99 |
| `para_30k` | $30.000 | ₺24,99 |
| `para_75k` | $75.000 | ₺49,99 |
| `para_175k` | $175.000 | ₺99,99 |
| `para_500k` | $500.000 | ₺229,99 |

Fiyatları Play Console'dan istediğin gibi değiştirebilirsin; oyun fiyatı oradan okur.

## VS Code ile düzenleme

- Oyunun tamamı tek dosya: `app/src/main/assets/index.html` (3D motor `assets/lib` içinde, ona dokunma)
- **Oyunu bilgisayarda denemek:** `F5` → "🎮 Oyunu Chrome'da aç" ya da Live Server eklentisiyle sağ alttaki **Go Live**
- **Telefon görünümü:** Chrome'da `F12` → telefon simgesi (Ctrl+Shift+M) → yatay çevir
- **Yayınlamak:** `Ctrl+Shift+P` → *Tasks: Run Task* → **🚀 GitHub'a gönder**. Açıklamayı yaz, Enter.
  GitHub Actions 2 dakikada APK + AAB derler (Actions sekmesi → Artifacts).
- **Sürüm adı:** `SURUM` dosyası (ör. `6.3`). Sürüm kodu her derlemede kendiliğinden artar.
- Android tarafı (WebView, satın alma, geri tuşu): `app/src/main/java/com/uekdesigner/sehrinefsanesi/MainActivity.java`
