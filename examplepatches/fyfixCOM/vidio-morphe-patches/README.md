# fyfixCOM Vidio Patches

[![Add to Morphe](.github/assets/add-to-morphe.svg)](https://morphe.software/add-source?github=fyfixCOM/vidio-morphe-patches)

Patch bundle [Morphe](https://morphe.software) untuk aplikasi **Vidio** (`com.vidio.android`) — nonton film, drama, bola & anime.

> **Versi yang sudah dites:** `2611.2.14-defed03b03` (version code `3192008`, minSdk 32)

## Daftar patch

| 💊 Patch | 📜 Deskripsi |
| --- | --- |
| **Disable analytics & tracking** | Memutus telemetry Whisper, event Firebase Analytics, dan upload GMS measurement — data pemakaian tidak pernah keluar dari perangkat. |
| **Disable in-stream video ads** | Melewatkan iklan pre-roll / mid-roll / live: tag iklan tidak pernah dipasang ke media item, jadi video langsung diputar. |
| **Disable banner ads** | Memblokir load iklan banner AdMob & Ad Manager (home, side, overlay) — slot tetap kosong. |
| **Disable native ads** | Menghentikan request iklan native di bawah player supaya tidak pernah dimuat. |
| **Remove rating popup** | Menghilangkan bottom sheet "Rate us" yang muncul di home screen dan setelah pembayaran. |
| **Remove Vidio Shopping** | Menyembunyikan tombol Shopping di player, banner shopping di halaman tonton (termasuk iklan/promo-nya), dan rute deep-link shopping. |

Semua patch **default: aktif** dan bisa dimatikan satu per satu di Morphe (mode Expert).

## Cara pakai

### 1. Tambahkan patch source

Buka link ini di HP (Morphe Manager harus sudah terpasang):

```
https://morphe.software/add-source?github=fyfixCOM/vidio-morphe-patches
```

Atau manual: Morphe → **Sources** → **+** → masukkan `github.com/fyfixCOM/vidio-morphe-patches`.

### 2. Siapkan APK original Vidio (penting!)

Vidio di Play Store/APKPure dibagikan sebagai **XAPK** (base + split APK), sedangkan Morphe membutuhkan **satu file APK utuh**. Caranya:

1. Download XAPK Vidio dari [APKPure](https://apkpure.com/vidio-com-live-streaming-tv-video-on-demand/com.vidio.android) (versi `2611.2.14-defed03b03`).
2. Gabungkan jadi satu APK di komputer dengan [APKEditor](https://github.com/REAndroid/APKEditor):

   ```bash
   java -jar APKEditor.jar m -i vidio.xapk -o vidio-merged.apk
   java -jar uber-apk-signer.jar -a vidio-merged.apk   # signing
   ```

3. Pakai file hasil merge itu sebagai "original APK" saat patching. Jangan pakai APK yang sudah pernah di-patch tool lain.

> Alternatif: kalau kamu menemukan Vidio **full APK** (utuh, bukan split) dari sumber tepercaya, file itu langsung bisa dipakai.

### 3. Patch

- **Android (Morphe Manager):** pilih app Vidio → pilih patch → pilih file APK hasil merge → Patch → Install.
- **Desktop (CLI):**

  ```bash
  java -jar morphe-desktop-all.jar patch -p github.com/fyfixCOM/vidio-morphe-patches vidio-merged.apk -o vidio-patched.apk
  ```

## Catatan

- Patch **tidak** membuka konten premium/berlangganan — hanya iklan, popup rating & telemetri yang dimatikan.
- Login Google kadang terpengaruh karena APK hasil patch ditandatangani dengan sertifikat berbeda dari Play Store.
- Setiap kali Vidio rilis versi baru, fingerprint perlu dicek ulang (buka issue kalau patch gagal di versi baru).

## Build sendiri

```bash
export GITHUB_ACTOR=<github-username>
export GITHUB_TOKEN=<PAT dengan scope read:packages>   # dependency Morphe ada di GitHub Packages
./gradlew buildAndroid                                 # hasil: patches/build/libs/patches-*.mpp
./gradlew generatePatchesList                          # regenerate patches-list.json
```

## Lisensi

GPLv3 — lihat [LICENSE](LICENSE).
