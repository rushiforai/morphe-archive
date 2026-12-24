# İTÜ Mobil Morphe Yamaları

**[English](README.en.md)** | **Türkçe**

**İTÜ Mobil** (`com.v2.itumobil` v4.2.1) için topluluk Morphe yamaları.

## ❓ Özellikler

İTÜ web servislerini doğrudan İTÜ Mobil'e entegre eden ve günlük kullanımı kolaylaştıran topluluk Morphe yamaları:

- **Webmail & Otomatik Giriş (Beni Hatırla):**
  - WebView çerezleri kalıcı tutulur ve sistem Autofill etkinleştirilir; her seferinde tekrar giriş sormaz.
  - `girisv3.itu.edu.tr` ve `webmail.itu.edu.tr` için isteğe bağlı **"Beni Hatırla"** (**Android Keystore / AES-256-GCM** şifreli saklama; çıkışta otomatik silinir).
  - Parola yöneticisiyle otomatik doldurulduğunda formu otomatik gönderir.
- **Kepler Otomatik Son Dönem Seçimi:**
  - Kepler not ve ders ekranlarında en son dönem otomatik olarak seçilir.
- **Kampüs Kart Entegrasyonu:**
  - Ana Ekrandaki bakiye çubuğuna veya Profil'deki bakiyeye dokunarak Kampüs Kart doğrudan uygulama içinde açılır.
  - **Hızlı Yükleme (`+` / `=`):** Tek dokunuşla sabit tutar ekleme veya belirlenen hedef bakiyeye tamamlama.
  - **Ana Ekran `Tamamla` butonu & renk göstergeleri:** Varsayılan **`Alt: 240 ₺ · Hedef: 840 ₺ · Yemek: 60 ₺`**; İTÜ Portal'dan otomatik yemek fiyatı algılama destekli.
  - **Düşük bakiye bildirimi:** Bakiye alt sınırın (veya 1 yemek fiyatının) altına düştüğünde isteğe bağlı bildirim gönderir (`Düzenle` ekranından açılıp kapatılabilir).
  - **Anında bakiye senkronizasyonu:** Yükleme sonrası Ana Ekran bakiyesi uygulamayı yeniden başlatmadan güncellenir.
  - **`Tarayıcıda Yükle`:** Tarayıcıda kayıtlı kartları kullanmak için varsayılan tarayıcının Custom Tab'ında açma seçeneği.
- **İTÜ Portal Entegrasyonu:**
  - Yan menüde ve `Kısayol Ekle` ekranında `İTÜ 250. Yıl` yerine **İTÜ Portal** eklenir.
  - Portal içindeki kartlara/bağlantılara uzun basarak özel alt kısayol eklenebilir (yan menüde **İTÜ Portal** altında listelenir ve Ana Ekrana sabitlenebilir).
  - Portal içindeki **`Sanal POS İşlemleri`** kartı harici tarayıcı yerine uygulama içinde açılır.

## 🚀 Kurulum (`INSTALL_FAILED_MISSING_SPLIT` hatası olmadan)

Aşağıdaki butona tıklayın veya [Morphe Manager](https://github.com/MorpheApp/morphe-manager/releases/latest) kaynaklarına bu adresi ekleyin:
https://github.com/Makroselo/itu-mobil-morphe-patches

<a href="https://morphe.software/add-source?github=Makroselo/itu-mobil-morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

> [!WARNING]
> **İTÜ Mobil'in hazır APK'sı henüz internette yok**, ancak yakın zamanda eklenecektir (APKMirror incelemesi bekliyor). O zamana kadar yamalamadan önce Play Store'daki uygulamadan kendi tek parça `.apk` dosyanızı oluşturmanız gerekir (aşağıdaki **APK'yı Hazırlama** kısmına bakın). Normal APK çıkarıcılar `INSTALL_FAILED_MISSING_SPLIT` hatası verir.

### APK'yı Hazırlama
Play Store, İTÜ Mobil'i **parçalı (split APK)** olarak indirdiği için önce tek parça haline getirin:
1. Telefonunuza [AntiSplit-M](https://github.com/AbdurazaaqMohammed/AntiSplit-M) uygulamasını kurun ve açın.
2. **Select from installed apps** → **İTÜ Mobil** seçip tek parça `.apk` olarak kaydedin.

### Kurulum
1. Önce Play Store'daki orijinal **İTÜ Mobil** uygulamasını kaldırın (imza farklı olacağı için üzerine kurulamaz).
2. [Morphe Manager](https://github.com/MorpheApp/morphe-manager/releases/latest)'ı indirip açın, AntiSplit-M ile oluşturduğunuz **tek parça İTÜ Mobil `.apk`** dosyasını seçin *(AntiSplit-M'nin kendi kurulum dosyasını değil!)*, yamaları uygulayıp kurun.

### 💡 Ödeme / Kart Doldurma Notu
- Uygulama içi **WebView**'da kart bilgileri hiçbir şekilde saklanmaz; sistem Otomatik Doldurma (Autofill) servisi (ör. Samsung Pass / Bitwarden) desteklenir.
- Tarayıcınızda (Chrome vb.) kayıtlı kartları kullanmak için `Hızlı Yükleme` başlığındaki **`Tarayıcıda Yükle`** butonunu kullanabilirsiniz (varsayılan tarayıcının Custom Tab'ında açılır).

## 🩹 Yama Listesi

<!-- PATCHES_START -->
> **[v1.2.5](https://github.com/Makroselo/itu-mobil-morphe-patches/releases/tag/v1.2.5)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**4 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**İTÜ Mobil**](PATCHES.md#itü-mobil-comv2itumobil) | 4 | `4.2.1` | [`com.v2.itumobil`](https://play.google.com/store/apps/details?id=com.v2.itumobil) |
<!-- PATCHES_END -->

## 🛠️ Yerelde Derleme

- `./gradlew buildAndroid` komutunu çalıştırın.
- Oluşan `.mpp` dosyası `patches/build/libs/patches-*.mpp` konumunda bulunur.
- [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop) ile diğer yama paketleri gibi uygulayabilirsiniz.

## 📜 Lisans

Makroselo İTÜ Mobil Yamaları [GNU General Public License v3.0](LICENSE) ile lisanslanmıştır.
