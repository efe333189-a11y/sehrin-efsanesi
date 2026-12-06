# Şehrin Efsanesi

© UEK Designer · [www.uekdesigner.com](https://www.uekdesigner.com) · Tüm hakları saklıdır.

- Paket adı: `com.uekdesigner.sehrinefsanesi`
- Android 5.0 (API 21) ve üzeri · hedef Android 16 (API 36)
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
