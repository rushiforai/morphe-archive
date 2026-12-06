<div align="center">

<img src=".github/assets/banner.svg" alt="LiquidMusic — Android Apple Music için Saf Liquid Glass" width="100%">

<br>

[English](README.md) · **Türkçe**

<br>

**Android Apple Music için temiz ve saf Liquid Glass — [Morphe](https://morphe.software) yama paketi.**<br>
Harici Compose runtime'ı, üçüncü parti UI kütüphanesi veya telemetri olmadan; sıfırdan saf Android Framework API'leri (`RuntimeShader`, `RenderEffect`, `RenderNode`, native `View`) ile geliştirildi.

<br>

[![Release](https://img.shields.io/github/v/release/EnesCevikdogan/LiquidMusic?style=for-the-badge&label=s%C3%BCr%C3%BCm&color=fa2d48)](https://github.com/EnesCevikdogan/LiquidMusic/releases/latest)
[![Build](https://img.shields.io/github/actions/workflow/status/EnesCevikdogan/LiquidMusic/release.yml?branch=main&style=for-the-badge&label=derleme)](https://github.com/EnesCevikdogan/LiquidMusic/actions/workflows/release.yml)
[![Morphe](https://img.shields.io/badge/Morphe-2.1.0-0a84ff?style=for-the-badge)](https://morphe.software)
[![Android](https://img.shields.io/badge/Android-12%2B-30d158?style=for-the-badge&logo=android&logoColor=white)](#android-uyumlulu%C4%9Fu)
[![License](https://img.shields.io/github/license/EnesCevikdogan/LiquidMusic?style=for-the-badge&color=8e8e93)](LICENSE)
[![Stars](https://img.shields.io/github/stars/EnesCevikdogan/LiquidMusic?style=for-the-badge&color=ffd60a)](https://github.com/EnesCevikdogan/LiquidMusic/stargazers)

<br>

<a href="https://morphe.software/add-source?github=EnesCevikdogan/LiquidMusic">
  <img src=".github/assets/add-to-morphe.svg" alt="Morphe'ye Ekle" height="52">
</a>

</div>

---

## Kurulum

1. Yukarıdaki **Add to Morphe** butonuna tıkla veya **Morphe Manager → Patch Sources** kısmına bu depo adresini ekle:
   ```text
   https://github.com/EnesCevikdogan/LiquidMusic
   ```
2. **Apple Music** (`com.apple.android.music`) **APKM** dosyasını indir — **7.0.0-beta** üzerinde geliştirildi, daha yeni **7.x** sürümleri deneysel olarak desteklenir.
3. Morphe Manager üzerinden **Liquid Glass** (ve isteğe bağlı olarak **Accent color** / **Liquid Glass icon**) yamalarını seçip yamala.
4. Orijinal Apple Music uygulamasını kaldır (imza farklı olduğu için) ve yamalanmış APK'yı kur.

> [!WARNING]
> Morphe APK'yı yeniden imzaladığı için oturum açma veya abonelik ödemesi sırasındaki Play Integrity kontrolleri cihazdan cihaza farklı davranabilir. Orijinal uygulamadaki çevrimdışı indirmelerini silmeden önce giriş yapıp oynatmayı test et.

---

## Dahil Edilen Yamalar

| Yama | Varsayılan | Açıklama |
|---|:---:|---|
| **Liquid Glass** | Açık | `BlurView` bulanıklığını gerçek zamanlı AGSL kenar kırılması, canlılık, specular rim parlaması, sürüklenebilir **Liquid Tab Bar** ve uygulama içi canlı ayarlar menüsüyle değiştirir (tab bar'a uzun basarak açılır). |
| **Accent color** | İsteğe bağlı | Apple Music'in kırmızı vurgu rengini (`key_color_dark`, `key_color_light`, `color_primary_disabled`) karanlık ve aydınlık tema için ayrı ayrı özelleştirir. |
| **Liquid Glass icon** | İsteğe bağlı | Uygulama ikonunu özel Liquid Glass adaptive ikon ve Android 13+ temalı (monochrome) ikonla değiştirir. |

---

## Neden Sıfırdan?

- **Compose enjeksiyonu yok:** Apple Music'in R8 ile küçültülmüş APK'sının içine ikinci bir Jetpack Compose runtime'ı gömen çözümlerin aksine, `LiquidMusic` yalnızca standart Android SDK sınıflarını (`RenderNode`, `RenderEffect`, `RuntimeShader`, `View`, `Dialog`) kullanır.
- **Güvenli geri dönüş (fallback):** Tüm `BlurTarget` / `RenderNode` aramaları önbellekli ve null-safe çalışır. Desteklenmeyen Android sürümlerinde veya beklenmedik bir arayüzde uygulama çökmeden Apple'ın orijinal bulanıklığına geri döner.
- **Tamamen açık ve çevrimdışı:** Kısa, okunabilir Java/Kotlin kod tabanı; üçüncü parti derlenmiş ikili yok, ağ izni veya takip kodu yok.

---

## Liquid Glass Seçenekleri

Tüm görsel parametreler hem Morphe Manager'da yamalama sırasında ayarlanabilir hem de Apple Music içinde **tab bar'a uzun basarak** canlı olarak değiştirilebilir:

| Seçenek | Varsayılan | Açıklama |
|---|---|---|
| `blurRadius` | `0` dp | Camın arkasındaki arka plan bulanıklığı (`0` tamamen şeffaf tutar). |
| `refractionHeight` | `24` dp | Kenarlardaki kırılma (lens) bandının genişliği (Android 13+). |
| `refractionAmount` | `24` dp | Kenarlardaki içe doğru kırılma şiddeti (Android 13+). |
| `saturation` | `150` % | Cam arkasındaki renk canlılığı (`100` = değişiklik yok). |
| `tintOpacity` | `40` % | Apple Music'in yarı saydam katmanından korunan opaklık. |
| `highlight` | `100` % | Kenar parlaması (specular rim) yoğunluğu. |
| `chromaticAberration` | `false` | Kırılan kenarlarda hafif RGB prizma ayrışması (Android 13+). |
| `applyToSearchBar` | `true` | Yüzen arama çubuğu ve tablet üst çubuğuna Liquid Glass uygular. |
| `applyToSidebar` | `true` | Tablet yan menüsüne (sidebar) Liquid Glass uygular. |
| `liquidTabBar` | `true` | Aktif sekme üzerinde sürüklenebilir, yay animasyonlu cam damla kapsülü. |
| `tabLabels` | `true` | Liquid tab bar'da ikonların altında sekme isimlerini gösterir. |
| `hideNewTab` / `hideRadioTab` | `false` | *New* (Yeni) veya *Radio* (Radyo) sekmelerini gizler. |
| `startTab` | `home` | Uygulama açıldığında seçili olacak sekme (`home`, `new`, `radio`, `library`, `search`). |
| `tabHaptics` | `true` | Sekme değiştirirken hafif dokunsal titreşim verir. |

---

## Android Uyumluluğu

| Android Sürümü | Davranış |
|:---:|---|
| **Android 13+ (API 33+)** | Tam efekt: AGSL `RuntimeShader` kırılması, kromatik aberasyon, canlılık, kenar parlaması ve liquid tab bar. |
| **Android 12 (API 31–32)** | `RenderEffect` canlılık, isteğe bağlı bulanıklık, Canvas kenar parlaması ve liquid tab bar (AGSL kırılması olmadan). |
| **Android 11 ve altı** | Pasif — Apple Music'in orijinal görünümüne dokunmadan güvenli şekilde çalışır. |

---

## Proje Durumu

> [!NOTE]
> Aktif bir Apple Music aboneliğim artık olmadığı için yeni özellik geliştirme ve cihaz testi şu an duraklatılmıştır. Depo **GPL-3.0** lisansı altında açık kaynak olarak kalmaya devam etmektedir — topluluktan gelen hata bildirimleri ve Pull Request'ler her zaman memnuniyetle karşılanır.

## Yerelde Derleme

**JDK 21** ve Morphe'nin GitHub Packages deposu için `read:packages` izinli bir GitHub Personal Access Token gerekir:

```bash
export GITHUB_ACTOR=<github-kullanici-adin>
export GITHUB_TOKEN=<github-tokenin>
./gradlew :patches:buildAndroid :patches:generatePatchesList
```

Derlenen `.mpp` paketi `patches/build/libs/` dizininde oluşur.
