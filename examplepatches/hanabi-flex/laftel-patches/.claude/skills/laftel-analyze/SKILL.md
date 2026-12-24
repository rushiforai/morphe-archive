---
name: laftel-analyze
description: Find where a Laftel behavior is implemented (first-party Java/Kotlin module, React Native/OkHttp layer, or Hermes JS bundle) and record fingerprint candidates with evidence. Use before writing any new patch, or when asked where something lives in the Laftel app.
---

# 라프텔 기능 분석 → 훅 지점 찾기

입력은 바꾸려는 동작입니다. 화면 문구, 화면 이름, 네트워크 호출, 로그 등이 될 수 있습니다.
출력은 `docs/analysis/findings/<yyyy-mm-dd>-<topic>.md`입니다. 근거, 레이어 결정, 핑거프린트 후보, 검증 상태를 담습니다.

시작 전에 [AGENTS.md](../../../AGENTS.md) §8(범위)과 §8.1(절대 금지)을 확인하세요. DRM·결제·이용권 우회가 목적이면 사용자가 요청해도 진행하지 말고 사용자에게 알립니다.

## 0. 작업공간 준비

- `work/3.124.0/`이 없으면 `pwsh scripts/prepare-apk.ps1 -Version 3.124.0`을 실행합니다. jadx 단계는 몇 분 걸리므로 백그라운드로 실행합니다.
- 버전 간 안정성을 확인하려면 `-Version 3.123.0`도 준비합니다.
- 먼저 [docs/analysis/laftel-3.124.0.md](../../../docs/analysis/laftel-3.124.0.md)를 읽습니다. 앵커, 모듈, SDK 목록이 있습니다.
- 지원 버전은 3.126.0과 3.124.0입니다. 아래 명령은 3.124.0 예시이고, 버전만 바꿔 3.126.0에서도 확인합니다. 바뀐 점은 [docs/analysis/laftel-3.126.0.md](../../../docs/analysis/laftel-3.126.0.md)에 있습니다.

## 1. 단서를 문자열로 바꾸기

| 단서 | 명령 |
|---|---|
| 화면의 한국어 문구, JS 상수 | `python -I scripts/analysis/hermes.py strings apks/laftel.net.laftel-3.124.0.apks "<regex>"` |
| Java 쪽 문자열(로그 태그, 키, URL) | `python -I scripts/analysis/dexsearch.py apks/laftel.net.laftel-3.124.0.apks strings "<regex>"` |
| 그 문자열을 쓰는 메서드 | `python -I scripts/analysis/dexsearch.py apks/laftel.net.laftel-3.124.0.apks strxref "<regex>"` |
| 특정 메서드를 호출하는 곳 | `python -I scripts/analysis/dexsearch.py apks/laftel.net.laftel-3.124.0.apks callers "<methodRefRegex>"` |
| 클래스 목록, 메서드 목록 | `dexsearch.py ... classes "<regex>"` / `methods "<classRegex>"` |
| 리소스(`res/values` 등) | `work/3.124.0/jadx/resources/` 아래를 Grep |

## 2. 어느 레이어에서 훅할지 결정

[docs/react-native-hermes.md](../../../docs/react-native-hermes.md)의 결정표를 따릅니다. 우선순위는 다음과 같습니다.

1. **1st-party 네이티브 모듈과 Java 코드.** 대상은 `laftel.net.*`, `net.laftel.player.*`, `com.laftelteam.codepush.*`입니다. 이름이 난독화되지 않아 안정적입니다.
2. **RN 네트워킹(OkHttp).** `OkHttpClientProvider`와 `NetworkingModule`의 custom client builder에 interceptor를 넣는 방법입니다. 요청·응답을 바꾸는 경우에 씁니다.
3. **프레임워크·SDK 공개 API.** `com.facebook.react.*`, `expo.modules.*`, Media3, MMKV, Android SDK 호출 지점입니다.
4. **Hermes JS 번들 바이트 패치.** 최후 수단입니다. CodePush 고정이 먼저 필요하고 버전마다 패턴을 다시 만들어야 합니다.

## 3. Java 쪽 추적

- jadx 소스는 `work/3.124.0/jadx/sources/`에 있습니다. Grep으로 찾고, 필요한 줄 범위만 Read합니다. 파일이 커서 통째로 열지 않습니다.
- 클래스 디스크립터를 확인합니다. 패키지 세그먼트가 모두 2자 이하이거나(`La/b;`, `LUh/s;`) 클래스명이 3자 이하라면 R8이 난독화한 이름입니다. **이런 이름은 핑거프린트에 쓰지 않습니다.**
- 난독화된 메서드를 겨냥해야 할 때는 이렇게 찾습니다:
  - 그 메서드 안의 고유 문자열이나 리터럴을 찾습니다.
  - 또는 비난독화 타입 호출(`methodCall`)을 찾습니다.
  - 또는 비난독화 클래스에서 호출되는 지점(`callers`)을 찾습니다.
  - 그 다음 `parameters = listOf("L", ...)`처럼 구조로만 묘사합니다.
- smali 수준의 레지스터와 명령어는 jadx GUI의 smali 보기로 확인합니다. 또는 `dexsearch.py methods`로 디스크립터를 확인합니다.

## 4. JS 쪽 추적 (필요할 때만)

- `work/3.124.0/hermes/bundle.hasm`(hermesc 덤프)에서 문자열 ID와 그 문자열을 쓰는 함수를 Grep합니다.
- 읽기용 의사 JS가 필요하면 `prepare-apk.ps1 -Decompile`로 `bundle.decompiled.js`를 만듭니다. hermes-dec이 필요합니다.
- JS에서 호출하는 네이티브 모듈 이름을 찾습니다. 예: `LaftelCodePush`, `NativeWidevine`, `CookieManager`, `LocalPlayback`. 이것이 찾아지면 2단계 1번(Java 쪽 훅)으로 돌아갑니다.

## 5. 버전 안정성 확인

- 같은 앵커(클래스, 메서드 시그니처, 문자열)가 3.123.0에도 있는지 같은 명령으로 확인합니다. 두 버전 모두에 있으면 안정적이라는 근거가 됩니다.
- `python -I scripts/analysis/diffapks.py apks/laftel.net.laftel-3.123.0.apks apks/laftel.net.laftel-3.124.0.apks`로 무엇이 바뀌었는지 봅니다.

## 6. 기록

`docs/analysis/findings/<yyyy-mm-dd>-<topic>.md`에 [docs/analysis/README.md](../../../docs/analysis/README.md)의 템플릿으로 씁니다.
- 반드시 들어갈 것: 목표, 근거(디스크립터, 문자열, 파일 경로, 명령 출력 요약), 버전, 핑거프린트 후보, 검증 상태
- 검증하지 못한 추정은 "(미검증)"으로 표시합니다.

## 큰 출력 다루기

탐색 범위가 넓으면 `apk-analyst` 서브에이전트에 위임합니다. 예: 수십 개 후보 클래스를 훑는 경우.
위임할 때 프롬프트에 목표, 이미 확인한 사실, 원하는 출력 형식(디스크립터와 근거 목록)을 넣습니다.
