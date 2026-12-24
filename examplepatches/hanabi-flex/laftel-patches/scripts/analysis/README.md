# scripts/analysis — 정적 분석 CLI (Python stdlib)

jadx나 hermesc 없이 `.apks`/`.apk`를 바로 읽는 작은 분석 도구 모음입니다.
핑거프린트 후보 찾기, 버전 비교, 패치 결과 검사에 씁니다.

- 요구 사항: Python 3.10 이상 (3.12에서 테스트). 외부 패키지는 쓰지 않습니다.
- 항상 `python -I`로 실행합니다. `-I`는 현재 디렉터리, `PYTHON*` 환경 변수, user site를 무시합니다.
  - `-I`를 쓰면 스크립트 폴더가 `sys.path`에 들어가지 않습니다. 그래서 각 CLI가 자기 폴더를 직접 추가한 뒤 `_apk.py`를 import합니다.
  - `__pycache__`는 만들지 않습니다 (`sys.dont_write_bytecode`).
- 범위: UX, 개인정보/텔레메트리, 안정성 분석용입니다. DRM 우회와 결제·멤버십·권한 검사 우회는 다루지 않습니다.

## 파일

| 파일 | 역할 |
|---|---|
| `_apk.py` | 공용 모듈 (CLI 아님). 입력 열기, ZIP 오프셋, APK Signing Block, AXML/`resources.arsc`, DEX 파서와 code_item 스캐너, 키/토큰 마스킹 |
| `apkinfo.py` | 패키지/버전/SDK, split 목록, 주요 엔트리 압축·정렬, 서명 인증서 SHA-256, Hermes 버전 |
| `manifest.py` | base(또는 지정 split)의 바이너리 `AndroidManifest.xml` 디코드 |
| `dexsearch.py` | dex 검색: `classes`, `strings`, `methods`, `strxref`, `callers`, `subclasses` |
| `hermes.py` | Hermes bytecode(HBC) `header`, `strings` |
| `hbcfn.py` | Hermes 함수의 디스어셈블을 파일 절대 오프셋·실제 바이트와 함께 출력 (`ops`, `find`, `show`, `grep`, `at`). `work/<ver>/hermes/`의 `bundle.hasm`과 `bundle.raw.hasm`이 필요 (`prepare-apk.ps1`이 만듦) |
| `diffapks.py` | 두 버전 비교: split별 엔트리 CRC, Hermes 헤더, dex 클래스/메서드 시그니처/문자열 풀 |
| `check_apk.py` | 패치 결과 APK 검사 (STORED/정렬/서명/split 잔재). FAIL이면 exit 1 |

## 공통 규칙

| 항목 | 내용 |
|---|---|
| 입력 | `.apks` `.apkm` `.xapk` `.zip` (안의 `*.apk`), 단일 `.apk`. `dexsearch`는 `.dex`, `hermes`는 `index.android.bundle`도 받음 |
| base 선택 | 번들 안의 `base.apk`. 없으면 이름이 `split_`/`config.`로 시작하지 않는 가장 큰 APK |
| 중첩 APK | 메모리에서 읽습니다. 임시 파일을 만들지 않습니다. SAI(3.124.0, STORED)와 Swift Backup(3.123.0, DEFLATED) 모두 지원 |
| 출력 | stdout은 UTF-8 결과만. 개수 요약(`# ...`)은 stderr. 리다이렉트하면 결과만 남습니다 |
| 오류 | `error: ...`를 stderr에 출력하고 exit 2. `check_apk.py`는 FAIL이 있으면 exit 1 |
| 정규식 | Python `re` 문법, `re.search`(부분 일치). `-i`는 대소문자 무시. PowerShell에서는 작은따옴표로 감쌉니다 (`'\$'`, `'^L...;$'`) |
| 개수 제한 | `--limit N` (0 = 전부). 긴 문자열은 `--width N`에서 자릅니다 (기본 300) |
| 마스킹 | 키/토큰/암호화 블롭처럼 보이는 문자열은 기본으로 `[redacted:N]`로 가립니다 (아래 참고) |

### 키/토큰 마스킹 (`--no-redact`)

- 공백 없는 32자 이상 문자열 또는 base64 문자 구간 중, 문자 구성이 무작위처럼 보이는 것을 가립니다.
  - base64형: 숫자 8% 이상, 대문자 12% 이상, 소문자 12% 이상
  - hex/키형: 숫자 25% 이상, 영문 15% 이상
- 클래스 이름, 경로, 식별자는 숫자가 거의 없어 그대로 나옵니다. 3.124.0 dex 문자열 126,881개 중 52개가 가려집니다.
- 휴리스틱이라 완전하지 않습니다. 앱에서 찾은 키/토큰(react-native-keys 블롭, Facebook client token, Braze 키 등)은 `--no-redact`로 봤더라도 **문서, 이슈, 커밋에 붙이지 않습니다**.
- `manifest.py`는 리소스 참조를 이름(`@string/facebook_client_token`)으로만 출력하고 값은 펼치지 않습니다. 예외는 `--summary`의 `android:label` 값 하나입니다.

## apkinfo.py

```powershell
python -I scripts/analysis/apkinfo.py apks/laftel.net.laftel-3.124.0.apks
python -I scripts/analysis/apkinfo.py apks/laftel.net.laftel-3.124.0.apks --json > work/3.124.0/apkinfo.json
```

출력 항목:

| 섹션 | 내용 |
|---|---|
| 머리 | package, versionName, versionCode, min/target/compile SDK, label(값 해석), application, launcher, `extractNativeLibs`, split 요구(`requiredSplitTypes`, `com.android.vending.splits.required`) |
| `[bundle entries]` | 번들 바깥 엔트리와 압축 방식 |
| `[apks]` | 내부 APK별 크기, 엔트리 수, `split` 속성, `.so` 개수와 STORED·4K·16K 정렬 수 |
| `[key entries]` | `AndroidManifest.xml`, `classes*.dex`, `resources.arsc`, `assets/index.android.bundle`의 압축 방식, 크기, local header 기준 데이터 오프셋, 4바이트 정렬 |
| `[dex]` | dex 버전, 클래스/메서드/문자열 수 (헤더만 읽음) |
| `[hermes]` | HBC 여부, bytecode 버전, sourceHash |
| `[signing]` | v1 여부, Signing Block ID 목록, v2/v3 서명 인증서 SHA-256, SHA-1, keyhash(base64 SHA-1). 원본 라프텔 인증서와 같은지 표시 |

3.124.0 결과 발췌:

```text
package     laftel.net.laftel
versionName 3.124.0
versionCode 4194491
sdk         min 24 / target 36 / compile 36
label       라프텔 (@string/app_name)
extractNativeLibs=false  debuggable=None  usesCleartextTraffic=true  networkSecurityConfig=None
...
  split_config.arm64_v8a.apk       50,065,007       47  config.arm64_v8a       42 .so arm64-v8a: STORED 42/42, 4K-aligned 42, 16K-aligned 42
...
  base.apk                       assets/index.android.bundle      STORED      13,362,336   13,362,336     218004 yes
...
  base.apk!assets/index.android.bundle  13,362,336 bytes  HBC bytecode version 98  sourceHash 1d7110a2dc8cd160dd24d79c9932c5bca74d901d
...
    id 0x7109871a (v2)
    id 0xf05368c0 (v3)
  v2   cert SHA-256  : 8cdf46afefacca09429e6700538fdec1268bd717b4a3fdf37b7b3046eac08990
  v3   cert SHA-256  : 8cdf46afefacca09429e6700538fdec1268bd717b4a3fdf37b7b3046eac08990
  -> matches the original Laftel certificate (Constants.kt signatures)
```

- 이 SHA-256이 `Constants.kt`의 `Compatibility.signatures`와 같아야 합니다 (콜론 없는 64자리 hex).
- 서명 블록은 EOCD → central directory 시작 직전의 `APK Sig Block 42`를 따라가 v2(`0x7109871a`), v3(`0xf05368c0`), v3.1(`0x1b93ad61`) 블록의 첫 서명자 인증서를 해시합니다.

## manifest.py

```powershell
python -I scripts/analysis/manifest.py apks/laftel.net.laftel-3.124.0.apks                       # XML을 stdout으로
python -I scripts/analysis/manifest.py apks/laftel.net.laftel-3.124.0.apks -o work/3.124.0/AndroidManifest.xml
python -I scripts/analysis/manifest.py apks/laftel.net.laftel-3.124.0.apks --summary             # 요약
python -I scripts/analysis/manifest.py apks/laftel.net.laftel-3.124.0.apks --apk split_config.arm64_v8a
```

- 리소스 참조는 base의 `resources.arsc`로 이름을 붙입니다 (`@style/SplashTheme`). 프레임워크 참조는 `@android:0x01030010`처럼 ID로 남습니다.
- `--summary`: package/SDK, `<application>` 속성, launcher, 권한, 컴포넌트(3.124.0: activity 28, service 21, receiver 24, provider 13), meta-data.
- apktool 출력과 달리 속성 순서는 바이너리 순서 그대로입니다.

## dexsearch.py

```text
dexsearch.py <apks|apk|dex> classes    <regex>          [-v]
dexsearch.py <apks|apk|dex> strings    <regex>          [-v]
dexsearch.py <apks|apk|dex> methods    <classRegex>     [--fields]
dexsearch.py <apks|apk|dex> strxref    <regex>          [--in <classRegex>]
dexsearch.py <apks|apk|dex> callers    <methodRefRegex> [--in <classRegex>]
dexsearch.py <apks|apk|dex> subclasses <regex>
```

| 명령 | 정규식 적용 대상 | 출력 |
|---|---|---|
| `classes` | 정의된 클래스 디스크립터 `Lpkg/Cls;` | 디스크립터. `-v`면 dex, 접근 플래그, 상위 클래스, 인터페이스 |
| `strings` | dex 문자열 풀 (모든 dex 합집합) | `"문자열"`. `-v`면 들어 있는 dex |
| `methods` | 클래스 디스크립터 | 클래스 머리 + `method <flags> Lcls;->name(params)ret` (+ `--fields`) |
| `strxref` | `const-string` / `const-string/jumbo`가 읽는 문자열 | 그 코드를 가진 메서드 디스크립터 + 문자열 |
| `callers` | `invoke-*`가 가리키는 메서드 참조 `Lcls;->name(params)ret` | 호출하는 메서드 디스크립터 + `-> 대상` |
| `subclasses` | 상위 클래스 또는 인터페이스 디스크립터 | 클래스, dex, extends/implements |

- 입력이 번들이면 base APK의 `classes*.dex`만 봅니다. split APK에는 코드가 없습니다.
- `strxref`/`callers`는 모든 code_item의 명령어를 직접 디코드합니다. switch/array payload는 건너뜁니다. 3.124.0 전체 240만 명령어에서 메서드 끝이 모두 정확히 맞는 것을 확인했습니다.
- `--in '<classRegex>'`로 호출하는 쪽 클래스를 좁힐 수 있습니다 (예: `--in '^L(laftel|net/laftel|com/laftelteam)/'`).
- 출력 디스크립터는 smali 형식이라 jadx의 smali 보기, Morphe 핑거프린트와 그대로 비교할 수 있습니다.

예 (3.124.0):

```powershell
python -I scripts/analysis/dexsearch.py apks/laftel.net.laftel-3.124.0.apks classes '^Lcom/laftelteam/codepush/'
```
```text
Lcom/laftelteam/codepush/CodePushModule;
Lcom/laftelteam/codepush/CodePushSpec;
Lcom/laftelteam/codepush/CodePushVerifier$Companion$ZipIntegrityException;
Lcom/laftelteam/codepush/NativeCodePushSpec;
```

```powershell
python -I scripts/analysis/dexsearch.py apks/laftel.net.laftel-3.124.0.apks strxref 'CodePushPrefs'
```
```text
Lad/b;-><init>(Landroid/content/Context;)V  [classes2.dex]
    "CodePushPrefs"
```

```powershell
python -I scripts/analysis/dexsearch.py apks/laftel.net.laftel-3.124.0.apks callers 'setSecure'
```
```text
Lnet/laftel/player/LaftelClipView;->buildPlayer(Lnet/laftel/player/ClipBufferConfig;LUh/a;)V  [classes3.dex]
    -> Landroid/view/SurfaceView;->setSecure(Z)V
Lnet/laftel/player/LaftelPlayerView;->attachSurfaceOnce()V  [classes3.dex]
    -> Landroid/view/SurfaceView;->setSecure(Z)V
```

```powershell
python -I scripts/analysis/dexsearch.py apks/laftel.net.laftel-3.124.0.apks methods '^Lcom/laftelteam/codepush/CodePushModule;$' --fields
python -I scripts/analysis/dexsearch.py apks/laftel.net.laftel-3.124.0.apks subclasses 'ReactContextBaseJavaModule;$' --limit 20
python -I scripts/analysis/dexsearch.py apks/laftel.net.laftel-3.124.0.apks strxref -i 'codepush' --in '^Lcom/laftelteam/'
```

### 결과를 핑거프린트로 옮길 때

| dexsearch 출력 | Fingerprint 필드 |
|---|---|
| `Lcom/laftelteam/codepush/CodePushModule;` | `definingClass` |
| `->applyBundle(...)` 의 이름 | `name` |
| `(Ljava/lang/String;Ljava/lang/Boolean;Lcom/facebook/react/bridge/Promise;)` | `parameters = listOf(...)` (타입별로 나눔) |
| `)V` | `returnType = "V"` |
| `strxref`의 문자열 | `strings = listOf(...)`. Morphe 2.x는 문자열을 **완전 일치(EQUALS)**로 비교합니다 |

- `Lad/b;`, `LUh/a;` 같은 짧은 R8 이름은 앵커로 쓰지 않습니다. 위 예에서 `CodePushPrefs`를 쓰는 곳은 난독화된 `Lad/b;`이므로, 유지되는 `Lcom/laftelteam/codepush/*` 이름이나 문자열 리터럴을 기준으로 잡습니다.
- 잡지 못하는 참조: `invoke-custom`(call site), 리플렉션, 런타임에 조합한 문자열, 인라인되지 않은 상수 필드(`sget`). 필드 접근은 검색하지 않습니다.

## hermes.py

```powershell
python -I scripts/analysis/hermes.py header  apks/laftel.net.laftel-3.124.0.apks
python -I scripts/analysis/hermes.py header  work/3.124.0/hermes/index.android.bundle --json
python -I scripts/analysis/hermes.py strings apks/laftel.net.laftel-3.124.0.apks 'codepush'
python -I scripts/analysis/hermes.py strings apks/laftel.net.laftel-3.124.0.apks -i 'codepush' --occurrences
python -I scripts/analysis/hermes.py strings apks/laftel.net.laftel-3.124.0.apks '^use[A-Z]' --kind id --limit 50
```

### header

- 헤더 레이아웃은 Hermes v98·v99 `BytecodeFileHeader`입니다 (태그 `hermes-v250829098.0.16`. v99는 같은 구조로 읽은 값이 hermesc 덤프와 일치).
  - magic u64, version u32, sourceHash[20]
  - u32 20개: `fileLength` … `literalValueBufferSize`, `objKeyBufferSize`, `objShapeTableCount`, `numStringSwitchImms`, `segmentID`, `cjsModuleCount`, `functionSourceCount`, `debugInfoOffset`
  - options u8, padding[15] → 128바이트
- 예전 recon 스크립트는 v96 구조로 읽어 `segmentID 19`, `debugInfoOffset 769`로 잘못 나왔습니다. 이 도구는 hermesc 덤프와 일치합니다.

| 필드 (3.124.0) | 값 | hermesc `-dump-bytecode` 표기 |
|---|---|---|
| `functionCount` | 52,857 | Function count |
| `stringCount` | 55,166 | String count |
| `stringKindCount` | 3 | String Kind Entry count |
| `numStringSwitchImms` | 19 | StringSwitchImm count |
| `segmentID` | 0 | Segment ID |
| `functionSourceCount` | 769 | Function source count |
| `regExpCount` | 678 | RegExp count |

- 세그먼트 표: function headers(12B) → string kinds → identifier hashes → small string table → overflow table → string storage → literal/objKey buffer → obj shape table → bigint → regexp → CJS → function source table. 각 세그먼트는 4바이트로 정렬됩니다.
- `[checks]`:
  - `fileLength` == 파일 크기
  - footer SHA-1 == `sha1(file[:-20])`
  - string kind run 합계 == `stringCount`, identifier run 합계 == `identifierCount`
  - regexp 테이블, function source 테이블 범위
  - `debugInfoOffset` 위치
  - 하나라도 `[!!]`이면 exit 1 (`--json`도 같음). 입력 오류는 exit 2.
- 레이아웃 지원: v98(3.124.0)과 v99(3.126.0)는 실제 파일로 검증했습니다. v96 구조도 넣었지만 실제 파일로는 검증하지 않았습니다 (미검증). 그 밖의 버전은 v98 구조로 읽고 경고를 표시합니다.

### strings

- small string table의 각 항목(`isUTF16:1 | offset:23 | length:8`)을 읽습니다. `length == 255`면 overflow table(`offset, length`)로 갑니다. 그 범위를 string storage에서 디코드합니다.
  - ASCII는 latin-1로, UTF-16은 UTF-16LE로 디코드합니다.
  - 범위를 벗어난 항목은 건너뜁니다.
- 출력 형식은 hermesc 덤프와 같은 ID를 씁니다: `i<N>` = identifier, `s<N>` = 일반 문자열. `[인코딩, 시작..끝]`은 storage 기준 바이트 범위(끝 포함)이고, `@0x...`는 파일 절대 오프셋입니다.

```text
s21346  [ASCII, 2032292..2032318] @0x002e1104  "https://codepush.laftel.net"
s21347  [ASCII, 2032338..2032363] @0x002e1132  "https://codepush.laftel.tv"
```

- `-i codepush`는 30개를 찾습니다. hasm 텍스트 grep으로는 26개만 보입니다. 나머지 4개는 UTF-16 한국어 문자열이라 hasm에서 `\x..`로 이스케이프되기 때문입니다.
- `--occurrences`: 그 바이트 열이 **파일 전체**에 몇 번 나오는지 셉니다. UTF-16은 UTF-16LE 바이트 기준입니다.
  - `hermesPatch`의 `Replacement`는 첫 번째 일치만 바꿉니다. 그래서 `occ=1`이 아니면 패턴을 넓혀야 합니다.
- storage는 겹치는 부분 문자열로 압축돼 있습니다 (예: `isArray`, `Array`, `y`가 같은 바이트를 공유). 한 곳을 바꾸면 여러 문자열 ID가 함께 바뀔 수 있습니다.
- 교체 바이트는 항상 **같은 길이**여야 합니다. 짧으면 0x00으로 채워집니다: 문자열에서는 NUL 문자가 되고, bytecode에서는 opcode 0x00 = `Unreachable`이 됩니다.
- 함수 단위 디스어셈블은 하지 않습니다. `work/<ver>/hermes/bundle.hasm`(`hermesc -b -dump-bytecode`)을 Grep으로 좁혀 봅니다.

## diffapks.py

```powershell
python -I scripts/analysis/diffapks.py apks/laftel.net.laftel-3.123.0.apks apks/laftel.net.laftel-3.124.0.apks
python -I scripts/analysis/diffapks.py old.apks new.apks --prefix 'Lexpo/modules/' --limit 0
```

| 섹션 | 내용 |
|---|---|
| `#### <split>.apk` | 같은 이름의 내부 APK끼리 비교. same / changed(CRC32 또는 크기) / added / removed. `META-INF/*`, `stamp-cert-sha256` 변경은 서명 부산물로 따로 셉니다 |
| `#### hermes` | 양쪽 HBC 버전, 크기, sourceHash, 함수/문자열/identifier 수, 바이트 동일 여부 |
| `#### dex classes` | 클래스 수, 추가/삭제(짧은 R8형 이름 수), 이름이 같은데 메서드 시그니처 집합이 바뀐 클래스 수. 1st-party 접두사(`Llaftel/net/`, `Lnet/laftel/`, `Lcom/laftelteam/` + `--prefix`)의 추가/삭제/이동/시그니처 변경은 개별로 나열 |
| `#### dex string pool` | dex 문자열 추가/삭제 (마스킹 적용) |

3.123.0 → 3.124.0 요약:

- base: 8개 엔트리 변경
  - `AndroidManifest.xml`, `baseline.prof`, `index.android.bundle`, `classes{,2,3}.dex`(크기 동일), 드로어블 1개, `resources.arsc`
  - 추가 2개: `assets/modules.json`, 게스트 프로필 이미지
- `split_config.arm64_v8a.apk`: `libreact-native-keys.so`, `libunistyles.so`만 변경됐습니다.
- `split_config.xxhdpi.apk`: membership banner 이미지 6개가 추가되고 1개가 삭제됐습니다.
- Hermes: sourceHash가 다릅니다. 함수 52,966 → 52,857, 문자열 55,059 → 55,166.
- dex: 클래스 22,765개의 이름과 메서드 시그니처 집합이 모두 같습니다. 문자열 풀 차이는 버전 문자열과 암호화 블롭 1개(마스킹)뿐입니다.
  - 이번에는 R8 이름이 유지됐지만 보장되지 않습니다. 버전마다 diffapks로 확인하고, 앵커는 계속 유지되는 이름이나 문자열로 잡습니다.

## check_apk.py

```powershell
python -I scripts/analysis/check_apk.py work/out/<patched>.apk
python -I scripts/analysis/check_apk.py work/out/<patched>.apk --json
python -I scripts/analysis/check_apk.py work/out/<patched>.apk --expect-cert <sha256>
python -I scripts/analysis/check_apk.py apks/laftel.net.laftel-3.124.0.apks      # 번들이면 내부 APK마다 검사
```

데이터 오프셋은 각 엔트리의 local file header(`header_offset + 30 + 이름 길이 + extra 길이`)로 계산합니다. central directory의 extra 길이는 다를 수 있기 때문입니다.

| 검사 | FAIL 조건 | WARN / INFO |
|---|---|---|
| dex | `classes*.dex` 없음 또는 magic 불량 | |
| `resources.arsc` | targetSdk ≥ 30인데 STORED가 아니거나 4바이트 정렬이 아님 (Android 11+ 설치 거부) | targetSdk < 30이면 WARN |
| `assets/index.android.bundle` | STORED인데 4바이트 정렬이 아님 (Hermes `sanityCheck`: "Buffer misaligned."). HBC 헤더 `fileLength` ≠ 엔트리 크기 | DEFLATED면 WARN. footer SHA-1이 맞지 않으면 WARN (release 런타임은 검사하지 않음) |
| `lib/**/*.so` | `extractNativeLibs=false`인데 STORED가 아니거나 4K 정렬이 아님 | 16K 정렬이 아니면 WARN. ELF `PT_LOAD p_align ≥ 16K` 개수는 INFO |
| 기타 STORED 엔트리 | | 4바이트 정렬이 아니면 WARN (`zipalign -c 4` 기준) |
| 서명 | Signing Block도 v1도 없음. targetSdk ≥ 30인데 v1만 있음. `--expect-cert` 불일치 | 서명 인증서 SHA-256과 원본 라프텔 인증서 여부는 INFO |
| split 잔재 | | 단독 APK에 `requiredSplitTypes`, `isSplitRequired=true`, `com.android.vending.splits.required=true`가 남아 있으면 WARN |
| 중복 엔트리 | | WARN |

- 단독 split APK(`split=` 속성이 있음)는 자동으로 split 모드로 검사합니다. dex, `resources.arsc`, bundle 필수 검사를 건너뜁니다.
- 원본 `base.apk`(3.124.0) 결과는 `0 FAIL, 1 WARN`입니다. WARN은 split 요구 잔재 하나로, 병합 전 base이므로 정상입니다.
  - morphe-patcher 2.9.0 `ApkMerger.mergeBundle()`은 병합 때 `isSplitRequired`, `requiredSplitTypes`, `splitTypes`, `com.android.vending.*` meta-data를 제거한다고 조사됐습니다 (build-tooling 보고서, 실제 패치 결과로는 미검증). 패치 결과 APK에서 이 WARN이 나오면 `.apks`가 아니라 `base.apk` 하나만 입력했는지 먼저 확인합니다.
  - bundle: STORED, 4바이트 정렬(offset 218004), HBC v98, footer 유효
  - `resources.arsc`: STORED, 정렬됨
  - 서명: v2와 v3, 원본 인증서
- exit code: 0 = FAIL 없음, 1 = FAIL 있음, 2 = 입력 오류.

## 시간 (3.124.0 `.apks`, 로컬 측정)

| 명령 | 시간 |
|---|---|
| `apkinfo.py`, `manifest.py`, `hermes.py header`, `check_apk.py` | 1초 미만 |
| `dexsearch.py strxref/callers` (좁은 정규식) | 1초 미만 |
| `dexsearch.py callers '.'` (모든 호출, 최악) | 약 2초 |
| `diffapks.py` 3.123.0 vs 3.124.0 | 약 2초 |

## 알려진 한계

- AXML 디코더는 apktool 수준이 아닙니다. 프레임워크 리소스 이름(`@android:...`)은 ID로 남습니다. 복합 리소스(style, array 등)의 값은 해석하지 않습니다.
- `apkinfo`의 label 값은 기본 config 값입니다. 로케일별 값은 split의 `resources.arsc`에 있습니다.
- dex 파서는 헤더 checksum/signature를 검증하지 않습니다. 디버그 정보, 어노테이션, 필드 참조 검색도 없습니다.
- Hermes: 문자열 테이블과 헤더만 다룹니다. 함수 헤더 비트필드, 명령어 디코드, 어셈블은 하지 않습니다.
- 마스킹은 휴리스틱입니다. 짧은 키나 사람이 읽을 수 있는 형태의 비밀은 가려지지 않습니다.
