---
name: laftel-version-bump
description: Add support for a new Laftel app version - prepare the new .apks, diff it against the current target, re-validate every fingerprint and Hermes pattern, and update Compatibility, docs and the analysis profile. Use when a new Laftel version should be supported.
---

# 새 라프텔 버전 지원 (bump)

기본 정책은 **검증된 최신 버전 1개만** Compatibility에 두는 것입니다. 단, 3.124.0은 계속 지원합니다 (사용자 지정, 2026-12-24).
이전 버전을 계속 지원해야 하는지는 사용자에게 확인합니다. 계속 지원한다면 버전 게이트와 `...LegacyFingerprint`를 씁니다.

## 1. 입력 준비

- 새 `.apks`를 `apks/laftel.net.laftel-<new>.apks` 이름으로 둡니다. 파일은 사용자가 제공합니다.
- `python -I scripts/analysis/apkinfo.py apks/laftel.net.laftel-<new>.apks`로 다음을 확인합니다:
  - 패키지명, versionName, versionCode
  - 서명 인증서 SHA-256. `Constants.kt`의 `signatures`와 같아야 합니다. 다르면 중단하고 보고합니다.
  - Hermes bytecode 버전. `tools/tools.lock.json`의 `hermesc*` 항목(`hbc`)에 없는 버전이면 그 버전의 `hermesc`를 추가하고, opcode 번호가 바뀌었는지 확인한 뒤 패턴을 다시 뽑습니다 (3.126.0에서 98 → 99, `docs/analysis/laftel-3.126.0.md`).
- `pwsh scripts/prepare-apk.ps1 -Version <new>`을 실행합니다. jadx 단계는 백그라운드로 실행합니다.

## 2. 변경 범위 파악

```powershell
python -I scripts/analysis/diffapks.py apks/laftel.net.laftel-<old>.apks apks/laftel.net.laftel-<new>.apks
```

- dex가 바뀌었는지 봅니다. 거의 항상 바뀝니다.
- `index.android.bundle`이 바뀌었는지 봅니다.
- 1st-party 클래스가 추가되거나 삭제됐는지 봅니다.
- 네이티브 라이브러리 변경을 기록합니다.

## 3. Compatibility에 실험 대상으로 추가

`patches/src/main/kotlin/app/laftel/patches/shared/Constants.kt`를 수정합니다:

```kotlin
targets = listOf(
    AppTarget(version = "<new>", isExperimental = true),
    AppTarget(version = "<old>"),
),
```

## 4. 모든 패치 재검증

```powershell
pwsh scripts/build.ps1
pwsh scripts/patch.ps1 -Version <new> -Validate
```

- 패치는 모두 적용합니다. `-Exclusive` 없이 default 패치 전체를 적용하고, `default = false` 패치는 `-Include`로 추가합니다.
- 실패한 핑거프린트는 `laftel-analyze` 절차로 새 버전에서 다시 찾습니다.
  - 메서드 이름만 보지 말고 old와 new의 **메서드 본문을 비교**합니다.
  - `dependsOn` 체인에 걸린 내부 패치도 같이 확인합니다.
- Hermes 패턴은 문자열 ID가 릴리스마다 바뀝니다.
  - 목록과 앵커는 `docs/analysis/findings/2026-12-24-3.126.0-support.md` §2에 있습니다. 함수 단위 비교는 `scripts/analysis/hbcfn.py`로 합니다.
  - 각 패턴이 새 번들에서 정확히 1번만 나오는지 확인합니다.
  - 같은 길이로 교체하는지 다시 확인합니다. `hermes-bundle-patch` 스킬을 참고하세요.
- CodePush 고정 패치가 있다면 그 앵커가 유지됐는지 꼭 확인합니다.

## 5. 기기 테스트

`morphe-build-test` 스킬의 3~4단계를 따릅니다. 설치 전에 사용자에게 확인합니다.

## 6. 확정

- `Constants.kt`에서 새 버전의 `isExperimental`을 제거합니다. 이전 버전 target은 정책에 따라 제거합니다.
- 다음 문서를 갱신합니다:
  - `AGENTS.md` §1 표의 "패치 대상 버전"
  - `apks/README.md` 표
  - `README.md`의 대상 버전
- `docs/analysis/laftel-<new>.md`를 만듭니다. 이전 프로파일을 복사한 뒤 바뀐 사실(앵커, 모듈, diff 요약)만 갱신합니다.
- 커밋 메시지: ``bump(Laftel): `<new>` 지원 추가`` (설명은 한국어, AGENTS.md §7) (사용자가 요청했을 때만 커밋합니다)
