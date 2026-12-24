# Patches

> Generated from `patches-list.json` — **v1.0.27** (`main`) · **18 patches** across **2 apps** · back to [README](README.md)

---

## Cisa Mobile (com.dinustek.ecuticilacap)

**Supported versions:** `2.1.0`

| Patch | Details |
|---|---|
| **Cisa Mobile Build ID Override** | Mengganti semua pembacaan Build.ID dengan nilai custom. Default: TP1A.220905.001<br><sub>Options: Build ID</sub> |
| **Cisa Mobile Firebase Token Override** | Override FCM token hasil await FirebaseMessaging.getInstance().getToken(). Nilai bisa diubah lewat Patch Options; default-nya token hardcoded pada patch APK Editor lama.<br><sub>Options: FCM Token</sub> |

---

## Simpatik Mobile (id.rafly.simpatikmobile)

**Supported versions:** `3.1.34` `3.1.30` `3.1.28`

| Patch | Details |
|---|---|
| **Daftar Pegawai Global Scope** | Paksa getSpSuperAdmin()=YA, getSpUnker()=spasi, getSpUnkerSub()=spasi di DaftarPegawaiActivity agar daftar pegawai tampil dalam scope global. |
| **Face Detection Threshold** | Override threshold deteksi wajah pada PresensiActivity.<br><sub>Options: Face Threshold</sub> |
| **Generate Kode Bypass** | Paksa parameter generate kode: super_admin=YA, admin_opd/korwilcam/super_user/is_generate/is_puskesmas=TIDAK, created_by/unker/unkersub=spasi. NIP tetap diambil dari EditText. |
| **Security Bypass** | Paksa pengecekan keamanan di SplashScreenActivity, PresensiActivity, dan MainActivity mengembalikan false: auto time, developer options, root, emulator, forbidden app, clone app, mock location. |
| **Simpatik Device Sync** | Sync data perangkat terdaftar dari server saat MainActivity dibuka, lalu inject ke HashMap request presensi (createPresensiRequest). |
| **Simpatik Dynamic Location Spoof** | Spoof lokasi dinamis dari koordinat Unker (PresensiActivity) + offset acak ~5m, spoof accuracy 5.0f, dan bypass isFromMockProvider/isMock. Fallback ke lokasi asli jika Unker belum di-set.<br><sub>Options: Latitude Default (Fallback), Longitude Default (Fallback), Radius Acak</sub> |
| **Simpatik Face Fame Photo Picker** | Ganti kamera bawaan PengenalanWajahFameActivity dengan chooser Galeri + Kamera app. Hasil galeri dikompresi lalu diteruskan ke handleCaptureResult / handleVerifyResult. |
| **Simpatik Presensi Photo Picker** | Ganti startCaptureActivity dengan chooser Galeri + Kamera app. Hasil galeri dikompresi dan dialirkan ke alur compareFacesWithAPI yang sama. |
| **Super Admin Bypass** | Paksa getSuperAdmin() mengembalikan "YA" dan ganti hasil SharedPreferences.getString("spSuperAdmin") menjadi "YA". |

---

## Universal

| Patch | Details |
|---|---|
| **Flutter SSL Bypass** | Patch libflutter.so untuk bypass SSL verification (ssl_verify_peer_cert &amp; session_verify_cert_chain). Hanya aktif kalau APK mengandung libflutter.so. |
| **PairIP Manifest Fix** | Mengembalikan android:name ke Application asli dan menghapus komponen PairIP dari manifest. |
| **Random Location Offset** | Mengacak hasil Location.getLatitude() dan getLongitude() di sekitar koordinat pusat dengan radius yang dapat dikonfigurasi lewat Patch Options.<br><sub>Options: Latitude Pusat, Longitude Pusat, Radius Acak (Derajat)</sub> |
| **SSL Bypass (Resources)** | Menambahkan network_security_config yang trust system + user CA dengan overridePins, dan mendaftarkannya di manifest.<br><sub>Options: Allow cleartext traffic</sub> |
| **Universal App Branding** | Mengganti nama aplikasi dan icon launcher. Isi path file PNG (atau path folder yang berisi PNG).<br><sub>Options: App Name, Icon Path</sub> |
| **Universal PairIP Bypass** | Menonaktifkan PairIP: license check, VMRunner, SignatureCheck, StartupLauncher, dan memalsukan installer Play Store.<br><sub>Options: Installer Package</sub> |
| **Universal SSL Bypass** | Bypass SSL pinning OkHttp3 dan HostnameVerifier (javax SSLSession), plus network security config yang trust user CA. Berlaku untuk semua aplikasi (universal).<br><sub>Options: Bypass OkHttp3 CertificatePinner, Bypass HostnameVerifier (javax SSLSession)</sub> |
