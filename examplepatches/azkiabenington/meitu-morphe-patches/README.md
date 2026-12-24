# Meitu Clone

Patch untuk Morphe ini memasang **Meitu Clone** di profil Android utama bersama Meitu asli. Klon punya penyimpanan aplikasi dan izin foto sendiri. Akun, sesi login, serta draf dari Meitu asli atau Samsung Secure Folder tidak ikut disalin.

## Cara pasang

1. Dari HP, buka [Tambahkan sumber ke Morphe Manager](https://morphe.software/add-source?github=azkiabenington/meitu-morphe-patches). Jika tautan tidak membuka Manager, tambahkan `https://github.com/azkiabenington/meitu-morphe-patches` sebagai sumber jarak jauh. Alternatifnya, unduh [bundle .mpp](https://github.com/azkiabenington/meitu-morphe-patches/releases/download/v1.0.1/patches-1.0.1.mpp) dan impor sebagai sumber lokal.
2. Gunakan Morphe Manager dengan Patcher 2.9.0. Pilih APK Meitu asli versi **12.5.0** (120500, ARM64, Android 8 atau lebih baru) dari penyimpanan lokal.
3. Pilih **Clone Meitu** saja, lalu jalankan patch. Pasang hasilnya di profil utama. Jika diminta mencopot Meitu asli, batalkan dan periksa pilihan patch.
4. Buka **Meitu Clone**. Berikan akses ke foto yang ingin diedit. Coba buka satu foto dan simpan hasilnya sebagai salinan.
5. Masuk melalui metode yang sudah terhubung ke akun Anda. Bila ada pilihan email atau nomor HP yang sudah tertaut, gunakan itu jika login pihak ketiga gagal.

## Pembaruan v1.0.1

Versi 1.0.0 masih mendaftarkan jenis akun Android yang sama dengan Meitu asli. Versi 1.0.1 menggunakan `com.mt.mtxx.mtxx.clone` untuk atribut `android:accountType` milik klon. Dampaknya terhadap login email belum terkonfirmasi.

Untuk memperbarui klon, jalankan patch pada APK Meitu asli dan gunakan kunci penandatanganan yang sama dengan klon sebelumnya. Jika Android menolak pembaruan, periksa kuncinya sebelum menghapus aplikasi atau data apa pun.

## Batasan

Patch mengubah ID aplikasi menjadi `com.mt.mtxx.mtxx.clone`, mengganti label peluncur, dan memisahkan 34 alamat provider beserta 9 izin khusus. Izin foto yang diminta tetap sama. Patch tidak mengubah kode login, identitas perangkat, atau respons server.

Klon tetap berjalan di profil utama. Login yang berhasil di Secure Folder bisa memberikan hasil berbeda di klon. Morphe menandatangani ulang aplikasi, sehingga [layanan seperti Google Sign-In](https://developers.google.com/android/guides/client-auth) bisa gagal mengenali aplikasi. Jika muncul pesan kesalahan akun yang sama, hubungi dukungan Meitu.

Untuk menghapus klon, pilih **Meitu Clone** di pengaturan aplikasi. Simpan dulu hasil edit atau draf yang masih diperlukan.

## Verifikasi

Bundle diuji dengan Morphe Desktop 2.7.0 pada APK ARM64. Pengujian pemasangan berdampingan di emulator Android 13 x86_64 menggunakan dua paket uji berisi manifest, tabel resource, dan DEX dengan kunci penandatanganan yang berbeda. Android mengenali dua direktori data dan dua pintasan aplikasi. Peluncuran aplikasi ARM64, akses galeri, dan login perlu diuji di HP.

Untuk membangun bundle dengan JDK 21, jalankan `./gradlew :patches:buildAndroid`. Hasilnya ada di `patches/build/libs/`. Setelah melakukan patch, jalankan perintah berikut dengan Python 3 dan Android SDK Build Tools (`aapt2` di PATH).

```sh
python tools/verify_clone.py meitu-original.apk meitu-clone.apk
```

Skrip memeriksa manifest, jenis akun Android, dan SHA-256 seluruh file DEX serta pustaka native. Repositori ini hanya mendistribusikan patch. Proyek independen ini tidak berafiliasi dengan Meitu atau Morphe.
