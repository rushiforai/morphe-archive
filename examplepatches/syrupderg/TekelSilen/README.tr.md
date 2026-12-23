# Tekel Silen

[English](README.md) | **Türkçe**

Uygulamalardaki reklamları kaldıran, kullanımlarını daha keyifli hale getiren [Reseam](https://reseam.app) yamaları.

[![Reseam'e ekle](.github/assets/add-to-reseam.svg)](https://reseam.app/add/?url=https%3A%2F%2Fgithub.com%2Fsyrupderg%2FTekelSilen)

> [!IMPORTANT]
> Bu resmî bir proje değildir. Reseam veya uygulamaların geliştiricileriyle bir bağlantısı yoktur ve onlar tarafından desteklenmez. Değiştirilmiş uygulamalar, uygulamanın kullanım koşullarına aykırı olabilir. Yamaları kullanmanın sorumluluğu size aittir.

## Desteklenen uygulamalar

| Uygulama | Paket adı | Sürüm | Yama sayısı |
| --- | --- | --- | --- |
| [Vodafone Yanımda](#vodafone-yanımda) | `com.vodafone.selfservis` | 21.3.1 | 25 |

İleride başka uygulamalar da eklenecek. Yamalar yalnızca uygulamanın tabloda belirtilen sürümüyle çalışır.

## Kurulum

1. [Reseam Manager](https://reseam.app) uygulamasını yükleyin.
2. Telefonunuzda yukarıdaki **Add to Reseam** düğmesine dokunun. İsterseniz [Sürümler](../../releases) sayfasından en yeni `.reseam` dosyasını indirin ve Reseam Manager'a yama kaynağı olarak ekleyin. Orada şu açık anahtarın göründüğünü kontrol edin:

   ```text
   0fe8a14cca4572d8be0fc08e2bcab196ed6ac1a0098b077e42cf7ec49cfe016b
   ```

3. Yamalamak istediğiniz uygulamanın desteklenen sürümünü edinin. Uygulamalar burada paylaşılmaz.
4. Reseam Manager'da uygulamayı seçin, yamalayın ve çıkan uygulamayı yükleyin.

Tüm yamalar varsayılan olarak açıktır. Yamalarken istemediklerinizi seçimden çıkarabilirsiniz. Bilmeniz gereken diğer ayrıntılar için aşağıda uygulamanın kendi bölümüne bakın.

## Vodafone Yanımda

Reklamları, açılır pencereleri, takipçileri ve TOBi asistanını kaldırır; koyu tema, ana sayfada kalan kullanımlar, ana ekran widgetları ve daha fazlasını ekler.

- **Gereksinimler:** Android 8.0 veya üzeri, koyu tema için Android 10 veya üzeri, telefonun tema renklerindeki widgetlar için Android 12 veya üzeri. Yalnızca Android 16'da test edildi.
- **Dosya:** Uygulamanın APK paketi (bundle) gerekir, örneğin tüm dil dosyalarını içeren bir APKM. Türkçe seçili olduğu halde uygulamanın bir kısmı İngilizce görünüyorsa, pakette Türkçe dil dosyası (`split_config.tr.apk`) eksiktir.
- **Yükleme:** "Paket adını değiştir" yamasıyla, yamalı uygulama orijinalinin yanına ayrı bir uygulama olarak yüklenir. Bu yamayı kullanmazsanız önce orijinal uygulamayı kaldırmanız gerekir. Her iki durumda da yeniden giriş yapmanız gerekir. Bu yamaların Morphe sürümü yüklüyse önce onu kaldırın.

### Yamalar

<details>
<summary>25 yamanın tümünü göster</summary>

#### Reklamlar ve açılır pencereler

| Yama | Ne yapar? |
| --- | --- |
| Açılır pencereleri engelle | Kampanya pencerelerini, anlık bildirimlerle açılan pencereleri ve puan verme isteğini engeller. |
| Ana sayfa reklamlarını gizle | Ana sayfadaki teklif afişini, hikayeleri, mağaza ürünlerini, kampanya simgesini ve diğer tanıtımları gizler. |
| Kategori kutucuklarını gizle | Ana sayfadaki Vodafone Pay, Happy, Premium gibi kutucukları gizler. |
| Hesabım reklamlarını gizle | Yanımda Premium ve Puanlar Yanımda kutucuklarını gizler. |
| Tarife sayfası reklamlarını gizle | "Tarifem ve Paketlerim" ile "Taahhüt Detaylarım" sayfalarındaki tanıtımları gizler. |
| Kalan kullanım reklamını gizle | Kalan kullanımlar sayfasındaki tarife reklamını gizler. |
| Sadece tarife bildirimleri | Yalnızca "Tarife ve paketler" kategorisindeki bildirimleri gösterir. **Hatırlatmalar dahil diğer tüm bildirimler de gizlenir.** |

#### Gizlilik

| Yama | Ne yapar? |
| --- | --- |
| Takipçileri engelle | Uygulamada ve Vodafone Happy sayfalarında Tealium, Adobe, Smartlook, Adjust, Firebase Analytics, Crashlytics ve Firebase Performance'ı engeller. Bildirimler için gereken Netmera ve Firebase Messaging korunur. |

#### Menüler ve TOBi

| Yama | Ne yapar? |
| --- | --- |
| Avantajlar sekmesini gizle | Alt menüdeki, kampanyaların listelendiği Avantajlar sekmesini gizler. |
| Dijital servisleri gizle | Tarife sekmesindeki Dijital servisler girişini gizler. |
| Reklam kısayollarını kaldır | Uygulama simgesine basılı tutunca çıkan "Eğlence" ve "Bana ne var?" kısayollarını kaldırır. |
| TOBi düğmesini kaldır | TOBi asistanını alt menüden kaldırır. |
| Hareketli TOBi simgesini gizle | Fatura, tarife, kullanım, ayarlar ve mağaza sayfalarındaki hareketli TOBi simgesini gizler. |
| TOBi konuşma balonunu gizle | Ana sayfadaki konuşma balonunu gizler ve TOBi'nin kendiliğinden açılmasını engeller. |

#### Eklenenler

| Yama | Ne yapar? |
| --- | --- |
| Koyu tema | Telefonun temasına uyan koyu tema ekler. Android 12 veya üzerinde uygulama her zaman koyu da olabilir. |
| Ana sayfada kalan kullanımlar | Tarife kartını ve ek paketleri ana sayfada gösterir. Yalnızca faturalı hatlarda çalışır. |
| Ana sayfada Hediye Çarkı | Faturanın yanına Hediye Çarkı kartı ekler. Yalnızca faturalı hatlarda çalışır. |
| Kullanılan miktarları göster | Yalnızca kalanı değil, ne kadar internet, dakika ve SMS kullandığınızı da gösterir. |
| Kullanım renkleri | Uygulamanın, ana ekranın ve widgetın kullanım çubuklarını kullanıldıkça yeşilden kırmızıya boyar. |
| Kullanım widgetı | Ana ekrana dört boyutta (1×1, 2×2, 4×2 ve 4×4) tarifenizden ve ek paketlerinizden kalanları, uygulamanın en son yüklediği hâliyle gösteren widgetlar ekler. Ne gösterecekleri ve bir satır yüksekliğindeki widgetların halka mı göstereceği yoksa dolacağı mı ayarlardan seçilir. |
| Fatura widgetı | Ana ekrana son faturanızın tutarını, durumunu ve son ödeme tarihini, uygulamanın en son yüklediği hâliyle gösteren bir widget ekler. O faturayı uygulamada bir kez açtıysanız büyük boyutlarda ayrıntılarını da gösterir. Yalnızca faturalı hatlar için. |
| Vodafone Happy animasyonunu atla | Vodafone Happy veya Hediye Çarkı açılırken oynatılan animasyonu ve sesi atlar. |

#### Düzeltmeler ve güncellemeler

| Yama | Ne yapar? |
| --- | --- |
| Hesabım menüsünü düzelt | Uygulama Türkçe dil dosyası olmadan yüklendiğinde Hesabım menüsündeki ayarlar, gizlilik ve güvenlik bölümlerinin hiç yüklenmemesi sorununu düzeltir. |
| Güncelleme isteklerini kapat | Uygulamanın güncelleme istemesini veya güncellemeye zorlamasını engeller. |
| Paket adını değiştir | Uygulamanın paket adını `com.vodafone.selfservis.tekelsilen` yapar. Böylece Play Store bu uygulama için güncelleme sunmaz. |

</details>

### Ayarlar

Yamalar, Hesabım menüsüne kendiliğinden bir "Tekel Silen" sayfası ekler. Temayı, widgetların ne göstereceğini ve nasıl görüneceğini seçmek, yamaları açıp kapatmak için uygulamada **Hesabım → Yamalar → Tekel Silen** yolunu izleyin. Yamalarda yaptığınız değişiklikler, uygulama yeniden başlatıldıktan sonra geçerli olur.

"Paket adını değiştir", "Güncelleme isteklerini kapat" ve "Hesabım menüsünü düzelt" yamalarının ayarı yoktur. Bunları geri almak için uygulamayı bu yamalar olmadan yeniden yamalayın.

## Derleme

JDK 17 veya 21, `ANDROID_HOME` ayarlanmış Android SDK ve `PATH` üzerinde ya da `RESEAM_BIN` ile belirtilmiş [Reseam CLI](https://reseam.app/docs/cli/install/) 1.6.1 gerekir. Yamalar kendi anahtarınızla imzalanır; anahtarı yalnızca bir kez oluşturmanız yeterlidir:

```bash
reseam bundle keygen --out ~/.reseam/bundle-signing.key
./gradlew bundle
```

Derlenen yamalar `build/reseam` klasöründe yer alır.

## Sorun bildirme

[Issues](../../issues) sayfasında yeni bir kayıt açın. Uygulamayı, Android sürümünüzü, kullandığınız yamaları ve yaşadığınız sorunu yazın. Ekran görüntülerinde adınız ve telefon numaranız gibi kişisel bilgileri gizleyin.

## Lisans

[GNU Genel Kamu Lisansı v3.0](LICENSE). Tüm uygulama adları ve ticari markalar sahiplerine aittir.
