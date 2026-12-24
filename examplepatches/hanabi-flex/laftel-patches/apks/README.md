# apks/ — 원본 대상 앱 (git 제외)

이 폴더의 `.apks` 파일은 저작권이 있는 원본 앱이므로 **절대 커밋하지 않습니다** (`.gitignore`에서 제외됨).

| 파일 | 버전 (versionCode) | 용도 |
|---|---|---|
| `laftel.net.laftel-3.126.0.apks` | 3.126.0 (4194493) | **패치 대상**. 최신 버전 |
| `laftel.net.laftel-3.124.0.apks` | 3.124.0 (4194491) | **패치 대상**. Android 12 이하와 모먼트 기능을 위해 계속 지원 |
| `laftel.net.laftel-3.123.0.apks` | 3.123.0 (4194490) | 이전 버전 레이아웃 참고용. 핑거프린트가 버전 간에 유지되는지 비교할 때만 사용 |

- 형식: split bundle (`base.apk` + `split_config.arm64_v8a.apk` + `split_config.ja.apk` + `split_config.ko.apk` + `split_config.xxhdpi.apk` + `meta.*.json`).
  - 3.124.0: SAI 내보내기 (STORED 항목, `meta.sai_v1/v2.json`, `icon.png`)
  - 3.123.0: Swift Backup 내보내기 (DEFLATED 항목, `meta.swiftbackup_v1.json` + `meta.sai_v2.json`)
  - Morphe는 두 형식 모두 직접 받아 내부에서 하나의 APK로 병합합니다. 수동 병합은 필요 없습니다.
- minSdk 32(3.126.0) / 24(3.124.0 이하), targetSdk 36, 설치 출처 `com.android.vending`. 네이티브 라이브러리는 arm64-v8a만 있습니다.
- 서명 인증서 SHA-256: `8cdf46afefacca09429e6700538fdec1268bd717b4a3fdf37b7b3046eac08990` (세 버전 동일)
- 새 버전을 추가할 때는 같은 이름 규칙(`<package>-<versionName>.apks`)을 따르고, `scripts/prepare-apk.ps1 -Version <ver>`로 `work/<ver>/`에 병합·디컴파일 결과를 만듭니다.
