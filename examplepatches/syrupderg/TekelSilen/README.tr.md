# Tekel Silen

[English](README.md) | **Türkçe**

Uygulamalardaki reklamları kaldıran, kullanımlarını daha keyifli hale getiren [Morphe](https://github.com/MorpheApp/morphe-manager) yamaları.

> [!IMPORTANT]
> Bu resmî bir proje değildir. Morphe veya uygulamaların geliştiricileriyle bir bağlantısı yoktur ve onlar tarafından desteklenmez. Değiştirilmiş uygulamalar, uygulamanın kullanım koşullarına aykırı olabilir. Yamaları kullanmanın sorumluluğu size aittir.

## Desteklenen uygulamalar

| Uygulama | Paket adı | Sürüm | Yama sayısı |
| --- | --- | --- | --- |
| [Vodafone Yanımda](#vodafone-yanımda) | `com.vodafone.selfservis` | 21.3.1 | 22 |

İleride başka uygulamalar da eklenecek. Yamalar yalnızca uygulamanın tabloda belirtilen sürümüyle çalışır.

## Kurulum

1. [Morphe Manager](https://github.com/MorpheApp/morphe-manager) uygulamasını yükleyin.
2. [Sürümler](https://github.com/syrupderg/TekelSilen/releases) sayfasından en yeni `.mpp` dosyasını indirin ve Morphe Manager'a yama kaynağı olarak ekleyin.
3. Yamalamak istediğiniz uygulamanın desteklenen sürümünü edinin. Uygulamalar burada paylaşılmaz.
4. Morphe Manager'da uygulamayı seçin, yamalayın ve çıkan uygulamayı yükleyin.

Tüm yamalar varsayılan olarak açıktır. Yamalarken istemediklerinizi seçimden çıkarabilirsiniz. Bilmeniz gereken diğer ayrıntılar için aşağıda uygulamanın kendi bölümüne bakın.

## Vodafone Yanımda

Reklamları, açılır pencereleri ve TOBi asistanını kaldırır; koyu tema, ana sayfada kalan kullanımlar ve daha fazlasını ekler.

- **Gereksinimler:** Android 8.0 veya üzeri, koyu tema için Android 10 veya üzeri. Yalnızca Android 16'da test edildi.
- **Dosya:** Uygulamanın APK paketi (bundle) gerekir. Türkçe seçili olduğu halde uygulamanın bir kısmı İngilizce görünüyorsa, pakette Türkçe dil dosyası (`split_config.tr.apk`) eksiktir.
- **Yükleme:** "Change package name" yamasıyla, yamalı uygulama orijinalinin yanına ayrı bir uygulama olarak yüklenir. Bu yamayı kullanmazsanız önce orijinal uygulamayı kaldırmanız gerekir. Her iki durumda da yeniden giriş yapmanız gerekir.

### Yamalar

Yama adları, Morphe Manager'da göründükleri gibi İngilizce yazılmıştır.

<details>
<summary>22 yamanın tümünü göster</summary>

#### Reklamlar ve açılır pencereler

| Yama | Ne yapar? |
| --- | --- |
| Disable popups | Kampanya pencerelerini, anlık bildirimlerle açılan pencereleri ve puan verme isteğini engeller. |
| Hide home promotions | Ana sayfadaki teklif afişini, hikayeleri, mağaza ürünlerini, kampanya simgesini ve diğer tanıtımları gizler. |
| Hide category tiles | Ana sayfadaki Vodafone Pay, Happy, Premium gibi kutucukları gizler. |
| Hide account menu promotions | Yanımda Premium ve Puanlar Yanımda kutucuklarını gizler. |
| Hide tariff page banners | "Tarifem ve Paketlerim" ile "Taahhüt Detaylarım" sayfalarındaki tanıtımları gizler. |
| Hide remaining usage banner | Kalan kullanımlar sayfasındaki tarife reklamını gizler. |
| Only tariff notifications | Yalnızca "Tarife ve paketler" kategorisindeki bildirimleri gösterir. **Hatırlatmalar dahil diğer tüm bildirimler de gizlenir.** |

#### Menüler ve TOBi

| Yama | Ne yapar? |
| --- | --- |
| Hide Avantajlar tab | Alt menüdeki, kampanyaların listelendiği Avantajlar sekmesini gizler. |
| Hide Dijital servisler | Tarife sekmesindeki Dijital servisler girişini gizler. |
| Remove promotional shortcuts | Uygulama simgesine basılı tutunca çıkan "Eğlence" ve "Bana ne var?" kısayollarını kaldırır. |
| Remove TOBi button | TOBi asistanını alt menüden kaldırır. |
| Hide floating TOBi icon | Fatura, tarife, kullanım, ayarlar ve mağaza sayfalarındaki hareketli TOBi simgesini gizler. |
| Hide TOBi speech bubble | Ana sayfadaki konuşma balonunu gizler ve TOBi'nin kendiliğinden açılmasını engeller. |

#### Eklenenler

| Yama | Ne yapar? |
| --- | --- |
| Dark mode | Telefonun temasına uyan koyu tema ekler. Android 12 veya üzerinde uygulama her zaman koyu da olabilir. |
| Remaining usage on home screen | Tarife kartını ve ek paketleri ana sayfada gösterir. Yalnızca faturalı hatlarda çalışır. |
| Hediye Çarkı on home screen | Faturanın yanına Hediye Çarkı kartı ekler. Yalnızca faturalı hatlarda çalışır. |
| Show used amounts | Yalnızca kalanı değil, ne kadar internet, dakika ve SMS kullandığınızı da gösterir. |
| Skip Vodafone Happy animation | Vodafone Happy veya Hediye Çarkı açılırken oynatılan animasyonu ve sesi atlar. |
| Settings menu | Hesabım menüsüne "Tekel Silen" sayfasını ekler. |

#### Düzeltmeler ve güncellemeler

| Yama | Ne yapar? |
| --- | --- |
| Fix account menu | Uygulama Türkçe dil dosyası olmadan yüklendiğinde Hesabım menüsündeki ayarlar, gizlilik ve güvenlik bölümlerinin hiç yüklenmemesi sorununu düzeltir. |
| Disable update prompts | Uygulamanın güncelleme istemesini veya güncellemeye zorlamasını engeller. |
| Change package name | Uygulamanın paket adını `com.vodafone.selfservis.tekelsilen` yapar. Böylece Play Store bu uygulama için güncelleme sunmaz. |

</details>

### Ayarlar

Temayı seçmek ve yamaları açıp kapatmak için uygulamada **Hesabım → Yamalar → Tekel Silen** yolunu izleyin. Yamalarda yaptığınız değişiklikler, uygulama yeniden başlatıldıktan sonra geçerli olur.

"Change package name", "Disable update prompts" ve "Fix account menu" yamalarının ayarı yoktur. Bunları geri almak için uygulamayı bu yamalar olmadan yeniden yamalayın.

## Derleme

JDK, platform 36 yüklü Android SDK ve Morphe'nin derleme araçlarını indirebilmek için `read:packages` iznine sahip bir GitHub belirteci (token) gerekir.

```bash
export GITHUB_ACTOR=kullanici-adiniz
export GITHUB_TOKEN=belirteciniz
./gradlew :patches:buildAndroid
```

Derlenen yamalar `patches/build/libs` klasöründe yer alır.

## Sorun bildirme

[Issues](https://github.com/syrupderg/TekelSilen/issues) sayfasında yeni bir kayıt açın. Uygulamayı, Android sürümünüzü, kullandığınız yamaları ve yaşadığınız sorunu yazın. Ekran görüntülerinde adınız ve telefon numaranız gibi kişisel bilgileri gizleyin.

## Lisans

[GNU Genel Kamu Lisansı v3.0](LICENSE). Tüm uygulama adları ve ticari markalar sahiplerine aittir.
