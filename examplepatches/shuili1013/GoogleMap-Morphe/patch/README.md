# 修補內容 / The patches

[English below](#english)

這個資料夾是 Google 地圖 `26.49.01.1032234246` 的修補內容。一般使用者不需要它：Pamogug 已經帶著建置好的成品，見[說明](../README.zh-TW.md)。舊版 1.0.3 的在 [`archive/v1.0.3/patch`](../archive/v1.0.3/patch)。

| 資料夾 | 內容 |
|---|---|
| `patches/src/main/kotlin/tw/maps` | 本專案的修補：Android Auto 的導航模式、大型重型機車、執法點的提示與顯示、短網址 |
| `patches/src/main/kotlin/dutch` | 取自 Dutch App Patches 的修補，為 26.49 修改過 |
| `patches/src/main/resources` | 執法點資料與資料來源 |
| `extensions/maps`、`extensions/maps-gearslip` | 加進地圖裡的 Java 程式與它們的測試 |
| `support` | 取自 Dutch App Patches，`extensions/maps` 用到的程式 |
| `tools` | 整理執法點資料的程式，格式見 [`FORMAT.md`](tools/camera_points/FORMAT.md) |
| `core` | 早期為 26.44 寫的實驗，建置時不會用到 |

## 建置與測試

需要 JDK 21、Android SDK（平台 37），以及一個有 `read:packages` 權限的 GitHub 權杖，設定方式見[從原始碼建置](../README.zh-TW.md#從原始碼建置)。

```sh
./gradlew test
./gradlew :patches:buildAndroid
```

成品是 `patches/build/libs/patches-<版本>.mpp`，版本寫在 `gradle.properties`。建置 Pamogug 時會自動帶入。

修補時會核對地圖裡的類別與方法。對不上就停止，所以別的地圖版本不能用。

第三方程式與授權見 [NOTICE](../NOTICE)。

---

## English

This folder holds the patches for Google Maps `26.49.01.1032234246`. As a user you do not need it: Pamogug contains the finished patches, see the [guide](../README.md). Those of the old version 1.0.3 are in [`archive/v1.0.3/patch`](../archive/v1.0.3/patch).

| Folder | Content |
|---|---|
| `patches/src/main/kotlin/tw/maps` | This project's patches: travel modes on Android Auto, large motorcycles, showing and announcing enforcement points, short links |
| `patches/src/main/kotlin/dutch` | Patches taken from Dutch App Patches, changed for 26.49 |
| `patches/src/main/resources` | The enforcement points and their sources |
| `extensions/maps`, `extensions/maps-gearslip` | The Java code added to Maps, and its tests |
| `support` | Code from Dutch App Patches that `extensions/maps` uses |
| `tools` | The programs that compile the enforcement points; the format is in [`FORMAT.md`](tools/camera_points/FORMAT.md) |
| `core` | An early experiment for 26.44, not used by the build |

### Building and testing

You need JDK 21, the Android SDK (platform 37), and a GitHub token with the `read:packages` permission. See [Building from source](../README.md#building-from-source) for how to set it up.

```sh
./gradlew test
./gradlew :patches:buildAndroid
```

The result is `patches/build/libs/patches-<version>.mpp`. The version is in `gradle.properties`. The build of Pamogug takes it in by itself.

Patching compares classes and methods of Maps with what it expects and stops if they do not match, so other versions of Maps cannot be used.

Third-party software and licences are in [NOTICE](../NOTICE).
