# tools/ — 내려받은 외부 도구 (git 제외)

이 폴더의 내용은 `scripts/setup-tools.ps1`이 채웁니다. git에는 이 `README.md`와 `tools.lock.json`만 들어갑니다 (`.gitignore`: `/tools/*`, `!/tools/README.md`, `!/tools/tools.lock.json`).

```powershell
.\scripts\setup-tools.ps1 -WhatIf          # 무엇을 받을지 미리 보기 (변경 없음)
.\scripts\setup-tools.ps1                  # 기본: morphe-desktop, jadx, hermesc + 상태 표
.\scripts\setup-tools.ps1 -WithApkEditor -WithHermesDec   # 선택 도구 포함
```

## 구성

| 도구 | 버전 | 위치 (`tools.lock.json` 의 `path`) | 용도 | 설치 플래그 |
|---|---|---|---|---|
| morphe-desktop | 2.7.0 | `tools/morphe-desktop/morphe-desktop-2.7.0-all.jar` | 패치 적용 CLI/GUI. Java 21+ 필요, morphe-patcher 2.9.0 번들 | 기본 |
| jadx | 1.5.7 | `tools/jadx/1.5.7/bin/jadx.bat` | `prepare-apk.ps1` 의 Java 디컴파일 (JRE 미포함 zip) | 기본 (`-SkipJadx`로 생략) |
| hermesc | 260318099.0.5 | `tools/hermesc/260318099.0.5/package/hermesc/win64-bin/hermesc.exe` | `hermesc -b -dump-bytecode` (HBC 99, 라프텔 3.126.0) | 기본 (`-SkipHermesc`로 생략) |
| hermesc-98 | 250829098.0.16 | `tools/hermesc/250829098.0.16/package/hermesc/win64-bin/hermesc.exe` | 같은 용도 (HBC 98, 라프텔 3.124.0) | 기본 (`-SkipHermesc`로 생략) |
| APKEditor | 1.4.9 | `tools/apkeditor/APKEditor-1.4.9.jar` | 분석용 병합 APK (`prepare-apk.ps1 -Merge`) | `-WithApkEditor` |
| hermes-dec | 0.1.8 | `tools/hermes-dec/venv/Scripts/hbc-decompiler.exe` | 읽기 전용 의사 JS (`prepare-apk.ps1 -Decompile`) | `-WithHermesDec` |
| Android cmdline-tools | 24.0 (17093898) | `%LOCALAPPDATA%\Android\Sdk\cmdline-tools\latest` (tools/ 밖) | sdkmanager | `-InstallAndroidSdk` |

부수 폴더:

| 폴더 | 내용 |
|---|---|
| `tools/_downloads/` | 압축 파일 원본 (jadx zip, hermes-compiler tgz, cmdline-tools zip). 해시 재검증에 쓰이므로 지우지 않는 편이 좋습니다 |
| `tools/morphe-desktop/morphe-data/` | morphe-desktop 이 jar 옆에 자동 생성: `morphe.keystore`(서명 키, PKCS12, alias/비밀번호 `Morphe`), `logs/`, `tmp/`, `config.json` |

- 결과 APK 서명에는 `morphe-data/morphe.keystore`가 계속 쓰입니다. **이 파일을 지우거나 바꾸면** 다음 패치본은 다른 키로 서명되어, 기기에서 앱을 지우고(데이터 삭제) 다시 설치해야 합니다. 백업해 두세요.
- `*.keystore`는 `.gitignore`에 걸려 있으므로 커밋되지 않습니다.

## tools.lock.json

도구마다 다음 필드를 가집니다. 경로는 모두 저장소 루트 기준입니다.

| 필드 | 의미 |
|---|---|
| `version`, `url`, `file` | 고정 버전과 내려받을 주소 |
| `download` | 내려받은 원본이 저장되는 위치 (jar 는 `path`와 같음) |
| `archive`, `extractTo` | `zip`(Expand-Archive) 또는 `tgz`(`%SystemRoot%\System32\tar.exe -xzf`)와 풀 위치 |
| `path` | 스크립트가 실행하는 파일. `Get-ToolPath <name>`(`scripts/_common.ps1`)이 이 값을 씁니다 |
| `sha256` | 내려받은 원본의 SHA-256. `null`이면 아직 기록 전 |
| `publishedSha1` / `publishedSha256` | 배포처가 공개한 다이제스트. 있으면 **항상** 검증 |
| `hbc` | hermesc 항목이 읽는 Hermes 바이트코드 버전 |
| `setupFlag` | 선택 도구를 설치하는 `setup-tools.ps1` 플래그 |

### 검증 방식 (TOFU)

1. `publishedSha1`/`publishedSha256`가 있으면 먼저 비교합니다. 다르면 받은 파일을 지우고 중단합니다.
   - hermes-compiler tgz: npm 레지스트리 `dist.shasum` = `8439c5d5bb3faee97ba19de30f3f5acfa5fb4954` (260318099.0.5), `10ace3a47c1f0068c55bf75ddef3501fcd3e5fb0` (250829098.0.16)
   - cmdline-tools zip: `repository2-3.xml` sha1 = `967ec3b35648fec8bb5720e2745b04073767a1ce`
   - jadx zip: GitHub 릴리스 asset digest (sha256)
2. `sha256`이 `null`이면 처음 받은 파일의 값을 기록합니다 (trust on first use). morphe-desktop 은 체크섬을 공개하지 않으므로 이 방식뿐입니다.
3. 이후 실행에서는 기록된 `sha256`과 다르면 중단합니다.
4. 기록이 바뀌면 `tools.lock.json`을 커밋해서 다른 PC 에서도 같은 파일을 받도록 합니다.

hermes-dec 은 PyPI 에서 `pip install hermes-dec==0.1.8`로 venv 에 설치하며 해시로 고정하지 않습니다.

## 버전을 올릴 때

1. `tools.lock.json`에서 해당 항목의 `version`, `url`, `file`, `download`, `extractTo`, `path`를 고치고 `sha256`을 `null`로 되돌립니다. 공개 다이제스트도 새 값으로 바꾸거나 지웁니다.
2. 이전 파일(`tools/_downloads/…`, 풀린 폴더)을 지우고 `.\scripts\setup-tools.ps1`을 실행합니다.
3. 주의:
   - **morphe-desktop** 은 번들한 morphe-patcher 버전이 `gradle/libs.versions.toml`의 `morphe-patcher`와 같거나 높아야 합니다 (현재 둘 다 2.9.0). `build.ps1`이 `.mpp`의 `Patcher-Version`과 비교해 경고합니다.
   - **hermesc** 는 앱이 쓰는 Hermes 바이트코드 버전과 맞아야 합니다. `hermesc`는 자기 버전의 번들만 읽습니다. 3.126.0 은 HBC 99 (`hermes-compiler@260318099.0.5`), 3.124.0 은 HBC 98 (`@250829098.0.16`)이며 `prepare-apk.ps1`이 `hbc` 값으로 고릅니다. npm `latest` 태그로 바꾸지 말고 앱의 `assets/sentry-external-modules.txt`에 적힌 `hermes-android` 버전에 맞춥니다. `setup-tools.ps1`이 `hermesc -version`의 `HBC bytecode version`을 확인합니다.
   - **jadx** 를 바꾸면 `work/<ver>/jadx`를 `prepare-apk.ps1 -Force`로 다시 만듭니다.

## 수동 배치

네트워크 제약 등으로 직접 받은 경우, `download` 위치에 같은 파일 이름으로 넣고 `setup-tools.ps1`을 실행하면 해시를 검증(또는 TOFU 기록)한 뒤 압축을 풉니다. 이미 가진 실행 파일을 그대로 쓰려면 `prepare-apk.ps1 -HermescPath <hermesc.exe>` / `-JadxPath <jadx.bat>`를 씁니다.
