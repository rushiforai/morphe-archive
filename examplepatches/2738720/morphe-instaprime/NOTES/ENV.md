# Environment

Checked 2026-12-05 on Windows (win32) with `scripts/check-env.ps1`.
Tools live outside the repo in `C:\Users\Ovi\tools` (jars), scoop, and the Android SDK.

| Tool | Version | Source / location | Verified |
|---|---|---|---|
| JDK | 21.0.13.1 (Temurin) | scoop `temurin21-jdk` | `java -version`, Gradle launcher JVM |
| Gradle wrapper | 9.9.3 | `gradlew` generated from `gradle` 9.9.3 (scoop) | `./gradlew --version` reports JVM 21.0.13.1 |
| Android SDK | `ANDROID_HOME=C:\Android\sdk`, build-tools 36.0.0 | pre-existing | `aapt2.exe` present |
| adb | 1.0.41 | `C:\Android\sdk\platform-tools\adb.exe` (not on PATH; use `scripts/adb.ps1`) | `adb version` |
| apktool | 3.0.3 | scoop | `apktool --version` |
| jadx | 1.5.7 | scoop `extras` | `jadx --version` |
| baksmali | 2.5.2 | Maven `org.smali:baksmali` in `C:\Users\Ovi\tools\smali` | `baksmali --version` |
| smali | 2.5.2 | Maven `org.smali:smali` in `C:\Users\Ovi\tools\smali` | `smali --version` |
| dex2jar | 2.4 (dex-tools) | GitHub `pxb1988/dex2jar` v2.4 | `d2j-dex2jar` usage printed |
| apkeep | 1.1.0 | scoop `extras` | `apkeep --version` |
| APKEditor | 1.4.9 | GitHub `REAndroid/APKEditor` V1.4.9 | `-h` prints `APKEditor - 1.4.9` |
| Morphe CLI | 2.6.3 | GitHub `MorpheApp/morphe-cli` v2.6.3 (`morphe-desktop-2.6.3-all.jar`) | `--version` |
| git | 2.56.1 | pre-existing | |
| gh | 2.106.1, authenticated | pre-existing; scopes gist, read:org, repo, workflow | `gh auth status` |

Notes:
- `google/smali` has no binary release, so smali/baksmali 2.5.2 come from Maven Central with their dependencies (dexlib2, util, antlr-runtime, jcommander, guava 27.1-android). apktool's bundled copy is not on a usable classpath.
- Morphe CLI keeps its data at `C:\Users\Ovi\tools\morphe-data`.
