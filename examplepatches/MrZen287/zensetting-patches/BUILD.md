# BUILD.md — Hướng dẫn Build gói Patch (.mpp) và Patch ra APK Zalo

Tài liệu này hướng dẫn thiết lập và build dự án từ một máy tính mới hoàn toàn (Windows, macOS hoặc Linux).

---

## 1. Yêu cầu môi trường

1. **JDK 21** (bắt buộc — không dùng JDK 25 vì plugin `app.morphe.patches:2.1.0` chưa tương thích):
   - Khuyên dùng Eclipse Temurin 21 hoặc JetBrains Runtime 21.
   - Đặt biến môi trường `JAVA_HOME` trỏ tới thư mục gốc JDK 21.
2. **Android SDK** (Build-Tools & Platform mới nhất tương ứng cấu hình Android Gradle Plugin):
   - Đặt biến môi trường `ANDROID_HOME` (hoặc tạo file `local.properties` ở thư mục gốc repo với dòng `sdk.dir=<đường-dẫn-Android-SDK>` — file này đã được `.gitignore` bỏ qua).
3. **GitHub Personal Access Token (PAT) có quyền `read:packages`** (để tải plugin `app.morphe.patches` và thư viện `morphe-patcher` từ GitHub Packages `https://maven.pkg.github.com/MorpheApp/registry`):
   - Đặt biến môi trường `GITHUB_ACTOR` (tên tài khoản GitHub) và `GITHUB_TOKEN` (PAT).
   - *Hoặc* thêm vào file Gradle cá nhân `~/.gradle/gradle.properties` (tuyệt đối **không** ghi token vào `gradle.properties` trong repo):
     ```properties
     gpr.user=YOUR_GITHUB_USERNAME
     gpr.key=ghp_YOUR_READ_PACKAGES_TOKEN
     ```
4. **Công cụ patch APK Zalo (chọn 1 trong 3):**
   - [Morphe Manager](https://morphe.software/) trên điện thoại Android.
   - [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) trên máy tính.
   - Morphe CLI (nếu muốn patch tự động qua dòng lệnh).
5. **File gốc Zalo `26.11.01` (`arm64-v8a` APK hoặc APKM)** tải từ nguồn sạch (không commit vào repo).

---

## 2. Clone mã nguồn & chạy Unit Test

```bash
git clone <URL-repo-GitHub-Private-của-bạn>
cd <thư-mục-repo>

# Chạy toàn bộ 145 unit test (20 suite)
./gradlew :extensions:extension:testDebugUnitTest --no-daemon
```

Trên Windows PowerShell:
```powershell
$env:JAVA_HOME = "C:\path\to\jdk-21"
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
$env:GITHUB_ACTOR = "YOUR_GITHUB_USERNAME"
$env:GITHUB_TOKEN = "ghp_YOUR_TOKEN"

.\gradlew.bat :extensions:extension:testDebugUnitTest --no-daemon
```

---

## 3. Build gói Patch (`.mpp`)

### Build chuẩn dùng cho cả Android (Morphe Manager) và Desktop
```bash
./gradlew buildAndroid --no-daemon
```

### Build bản thử nghiệm với số phiên bản tùy chọn (không làm bẩn `gradle.properties`)
- Bash / macOS / Linux:
  ```bash
  ./gradlew buildAndroid -Pversion=2.1.0.1-beta.15 --no-daemon
  ```
- Windows PowerShell (lưu ý bọc dấu ngoặc kép cho `-Pversion=...`):
  ```powershell
  .\gradlew.bat buildAndroid "-Pversion=2.1.0.1-beta.15" --no-daemon
  ```

### Build offline (khi đã có sẵn cache Gradle)
```powershell
$env:GITHUB_ACTOR = "offline"
$env:GITHUB_TOKEN = "offline"
.\gradlew.bat :extensions:extension:testDebugUnitTest buildAndroid --offline --no-daemon
```

### Vị trí file đầu ra
- Gói patch chính: `patches/build/libs/patches-<version>.mpp` (chứa đủ `extensions/extension.mpe` và `classes.dex`).
- *(Tùy chọn)* Sinh file danh sách patch `patches-list.json`:
  ```bash
  ./gradlew generatePatchesList --no-daemon
  ```

---

## 4. Patch ra file APK Zalo đã vá

### Cách A — Dùng Morphe Desktop / Morphe Manager (Khuyên dùng)
1. Mở **Morphe Desktop** hoặc **Morphe Manager**.
2. Chọn nguồn patch là file cục bộ `patches/build/libs/patches-<version>.mpp`.
3. Chọn file gốc **Zalo `26.11.01` (`arm64-v8a` APK/APKM)**.
4. Giữ các patch mặc định (bắt buộc giữ `Tương thích chữ ký APK` / `NativeSignaturePatch`).
5. Bấm **Patch** để tạo file APK đã vá và ký lại bằng keystore của Morphe.
6. Cài APK lên điện thoại:
   ```bash
   adb install -r path/to/zalo-patched.apk
   ```

### Cách B — Ký gói `.mpp` khi phát hành chính thức (CI/CD)
1. Chạy `./gradlew generateSigningKey` **một lần duy nhất** để sinh cặp khóa `morphe-signing.pub` (commit vào repo) và `morphe-signing.key` (**tuyệt đối không commit**).
2. Lưu nội dung `morphe-signing.key` vào GitHub Repository Secret tên `MORPHE_SIGNING_KEY`.
3. Workflow [.github/workflows/release.yml](.github/workflows/release.yml) sẽ tự động chạy unit test, build, ký `.mpp` và phát hành release khi push lên `main` hoặc `dev`.

---

## 5. Xử lý sự cố thường gặp

| Triệu chứng | Nguyên nhân | Cách khắc phục |
|---|---|---|
| `Failed to apply plugin 'app.morphe.patches'` → `IllegalArgumentException` | Thiếu biến `GITHUB_ACTOR`/`GITHUB_TOKEN` (hoặc `gpr.user`/`gpr.key`) hoặc đang dùng JDK 25. | Trỏ `JAVA_HOME` về **JDK 21** và đặt `GITHUB_ACTOR` + `GITHUB_TOKEN` (dù chạy `--offline` vẫn cần giá trị không rỗng). |
| `Task '.1.0.1-beta.15' not found` trên PowerShell | PowerShell tách chuỗi `-Pversion=2.1.0.1-beta.15` tại dấu chấm. | Bọc ngoặc kép: `"-Pversion=2.1.0.1-beta.15"`. |
| `Could not resolve app.morphe.patches` | PAT GitHub thiếu quyền `read:packages` hoặc hết hạn. | Tạo lại Classic PAT có scope `read:packages`. |
| Zalo cài xong bị crash ngay khi mở | Thiếu `NativeSignaturePatch` hoặc dùng sai bản Zalo (không phải `26.11.01` ARM64). | Kiểm tra lại APK gốc đúng `26.11.01` `arm64-v8a` và đã bật `Tương thích chữ ký APK`. |
