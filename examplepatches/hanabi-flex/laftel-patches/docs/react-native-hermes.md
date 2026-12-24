# React Native / Hermes 레이어: 분석과 패치 전략

| 항목 | 값 |
|---|---|
| 대상 | `laftel.net.laftel` **3.124.0** (versionCode 4194491). 3.123.0(4194490)은 이전 레이아웃 비교용이며 Compatibility에 넣지 않습니다. |
| 스택 | React Native **0.86.2** (New Architecture, bridgeless) + Expo SDK **57** |
| JS 엔진 | Hermes 바이트코드 **v98** ("Hermes V1"), 컴파일러 `250829098.0.16` |
| 범위 | UX, 개인정보·텔레메트리, 안정성 개선. DRM 우회와 유료 멤버십·결제·이용권 검증 우회는 다루지 않습니다. |

> 이 문서의 수치, 오프셋, 이름은 3.124.0 기준입니다. 3.126.0은 RN 0.88.1, Expo SDK 58, Hermes 바이트코드 **v99**(`260318099.0.5`)이고 opcode 번호가 일부 밀렸습니다. 차이는 [analysis/laftel-3.126.0.md](analysis/laftel-3.126.0.md)를 보세요. 전략과 규칙은 두 버전에 똑같이 적용됩니다.

이 문서는 다음을 다룹니다:
- JS 쪽 동작을 어디서 바꿀지 결정하는 방법
- 그 동작을 Morphe 패치로 바꾸는 방법

패처 API 자체는 [morphe-patcher-reference.md](morphe-patcher-reference.md)를, 빌드·패치·설치 루프는 [workflow.md](workflow.md)를 보세요.

---

## 0. 요약

1. **기능 로직 대부분은 `assets/index.android.bundle`(Hermes 바이트코드)에 있습니다.** 그래도 Java 쪽을 먼저 봅니다.
   - 순서: 1st-party 네이티브 모듈 → OkHttp → Activity/Application → (마지막) 번들 바이트 패치.
2. **v98 번들을 다시 조립하는 검증된 도구가 없습니다.** 그래서 번들 패치는 **같은 길이 in-place 교체**만 가능합니다.
3. 번들을 패치하기 전에 **`codePushPinPatch`(내장 번들 고정)** 가 반드시 있어야 합니다. 없으면 앱의 CodePush OTA가 패치를 무력화합니다.
4. **문자열 ID, 오프셋, 함수 번호는 릴리스마다 바뀝니다.** 패턴은 버전마다 다시 도출합니다.
5. 번들 패치는 `io.github.morpheapp:morphe-patches-library:2.4.1`의 `hermesPatch`로 합니다. 직접 구현하지 않습니다.
6. 난독화된 이름(`Lad/b;`, `LB/y0;`, `LUh/s;` 등)은 분석에만 씁니다. 핑거프린트에는 절대 쓰지 않습니다.

---

## 1. 아키텍처 지도

### 1.1 레이어

| 레이어 | 위치 (3.124.0) | 내용 | Morphe로 바꾸는 방법 |
|---|---|---|---|
| JS (Hermes v98) | `base.apk`의 `assets/index.android.bundle`. **STORED**(무압축), 13,362,336 B | Metro 단일 번들(CommonJS module count 0). 함수 52,857개, 문자열 55,166개. 화면, 비즈니스 로직, 기능 플래그, API 경로(`/api/v1.0/...`), CodePush 클라이언트 로직 | RAW 모드 `resourceFile` + 같은 길이 바이트 교체(`hermesPatch`) |
| Java/Kotlin (dex) | `classes.dex`, `classes2.dex`, `classes3.dex`. R8 full mode로 난독화 | RN 호스트, 1st-party 네이티브 모듈(이름 유지), Expo 모듈(클래스명 난독화), SDK(Braze, AppsFlyer, Sentry, Firebase, Kakao, Facebook), OkHttp 5.3.2 | 핑거프린트 + smali 주입 + 확장 Java |
| 네이티브 (`.so`) | `split_config.arm64_v8a.apk`의 `lib/arm64-v8a/*.so`. STORED | `libhermesvm.so`(250829098.0.16), `libreactnative.so`, Nitro/MMKV, `libreact-native-keys.so`, `libdlplayer.so`, Sentry | 다루지 않음. 3.123→3.124에서 2개만 바뀜 |
| 리소스·매니페스트 | `resources.arsc`, `AndroidManifest.xml` | `usesCleartextTraffic=true`. `networkSecurityConfig`와 `debuggable` 속성은 없음. `extractNativeLibs=false` | FULL 디코드가 필요합니다(§7) |

- Morphe가 `.apks`를 하나의 APK로 병합한 뒤에 패치합니다.
- 번들은 병합 후에도 `assets/index.android.bundle` 경로 그대로입니다.

### 1.2 번들 로드 체인 (3.124.0, dex 정적 분석)

```
MainApplication.onCreate()V            <- sharedExtensionPatch가 index 0에 Utils.setContext 주입
MainApplication.getReactHost()
  └ [난독화 람다. 3.124.0에서는 LB/y0;->invoke()]
      ├ CodePush 번들 관리자 생성 (3.124.0: Lad/b;  문자열 "CodePushPrefs", "useOriginalBundle")
      │   ad/b.f()Z, ad/b.e()Ljava/io/File;  로 OTA 번들 파일을 확인
      └ Lexpo/modules/ExpoReactHostFactory;->getDefaultReactHost(
            Context, List, String, String, String, JSRuntimeFactory, Z, BindingsInstaller)
          └ ExpoReactHostFactory$ExpoReactHostDelegate.getJsBundleLoader()
              ├ JSBundleLoader.createFileLoader(path)                                 <- OTA 번들 (files/bundle/...)
              └ JSBundleLoader.createAssetLoader(ctx, "assets://index.android.bundle", true)  <- APK 내장 번들
```

근거는 `dexsearch.py callers` 결과입니다:
- `getDefaultReactHost$default`를 호출하는 곳은 `LB/y0;->invoke()` 하나입니다.
- 같은 람다가 `ad/b`의 `<init>`, `c()`, `e()`, `f()`, `g()`, `h()`를 호출합니다.
- `ExpoReactHostDelegate.getJsBundleLoader()`는 `createAssetLoader`와 `createFileLoader`를 모두 호출합니다.

**세 번째 String 인자(레지스터 `p4`) = `jsBundleFilePath: String?`** (Expo `sdk-57` 브랜치 소스로 확인. 배포 빌드는 jadx로 재확인 권장).
- 업스트림 시그니처: `getDefaultReactHost(context, packageList, jsMainModulePath, jsBundleAssetPath, jsBundleFilePath: String? = null, jsRuntimeFactory, useDevSupport, bindingsInstaller)`. `@JvmStatic`이므로 dex에서 static입니다.
- `ExpoReactHostDelegate.jsBundleLoader`의 순서:
  1. `ReactNativeHostHandler.getJSBundleFile(useDevSupport)` 중 처음으로 null이 아닌 값, 없으면 `jsBundleFilePath`
  2. 그 값이 있으면 `assets://`로 시작할 때 `createAssetLoader`, 아니면 `createFileLoader`
  3. 값이 null이면 `createAssetLoader(ctx, "assets://" + jsBundleAssetPath, true)`
- 결과로 만든 `ReactHost`는 `ExpoReactHostFactory` 안에 캐시되므로 delegate(곧 번들 경로)는 프로세스당 처음 호출에서 한 번만 정해집니다. index 0 주입은 매 호출마다 실행되지만 무해합니다.
- 배포 빌드 확인: `work\3.124.0\jadx\sources\expo\modules\ExpoReactHostFactory.java`. 3.124.0 dex의 `ExpoReactHostDelegate.<init>` 파라미터 순서(WeakReference, List, String×3, Z, BindingsInstaller, …, List)는 업스트림과 일치합니다.

**앵커 규칙:**
- `ad/b`와 `LB/y0`은 매 릴리스 이름이 바뀌므로 앵커로 쓰지 않습니다.
- 안정 앵커: `ExpoReactHostFactory`, `ExpoReactHostFactory$ExpoReactHostDelegate`, `com.facebook.react.bridge.JSBundleLoader`, `com.laftelteam.codepush.CodePushModule`

### 1.3 JS와 Java의 경계

- **TurboModule / NativeModule.**
  - JS 쪽은 `TurboModuleRegistry.getEnforcing("LaftelCodePush")` 또는 `NativeModules.LaftelCodePush`로 모듈을 얻습니다. 둘 다 `bundle.hasm`에서 확인했습니다.
  - Java 쪽은 `getName()`이 이 이름을 반환합니다.
  - JS는 메서드를 **이름으로** 호출합니다. 그래서 JS의 `GetById ... "downloadBundle"` 문자열과 Java 메서드 이름이 같습니다.
- **Expo 모듈.**
  - 클래스 이름이 난독화돼 있습니다. 3.124.0 기준: `LUh/s;` = `LaftelPlayer`, `LUh/m;` = `LaftelClip`, `LTh/d;` = 코덱/DRM 정보.
  - 앵커는 `definition()` 안의 문자열입니다. 예: `string("LaftelPlayer")`
  - 뷰 클래스 `net.laftel.player.LaftelPlayerView`와 `LaftelClipView`는 이름이 유지됩니다.
- **JSI 직결 모듈.** Nitro(MMKV, unistyles), Reanimated, Skia는 Java 메서드를 거치지 않고 C++에서 동작합니다. dex 훅으로 가로챌 수 없습니다(§2.3 C).

### 1.4 1st-party 네이티브 모듈 (난독화 안 됨, 안정 앵커)

| Java 클래스 | JS 이름 | 브리지 메서드 (3.124.0) | 용도 | 메모 |
|---|---|---|---|---|
| `Lcom/laftelteam/codepush/CodePushModule;` | `LaftelCodePush` | `downloadBundle(String,String,Promise)`, `applyBundle(String,Boolean,Promise)`, `getBundleList(Promise)`, `deleteBundle(String,Promise)`, `restartApp(Promise)`, `rollbackToOriginBundle(Promise)` | OTA 번들 | §3 |
| `Llaftel/net/drm/NativeWidevineModule;` | `NativeWidevine` | `provision(Promise)`, `isWidevineProvisioningNeeded()Z` | Widevine 프로비저닝 | 범위 밖 |
| `Llaftel/net/cookie/CookieModule;` | `CookieManager` | `getCookies`, `setCookie`, `clearCookie`, `clearAllCookies` | 쿠키 | 세션에 영향 |
| `Llaftel/net/downloader/DownloaderModule;` | `LocalPlayback` | `addDownloadRequests`, `removeDownloadsExcept`, `getOfflineKey` | 오프라인 다운로드 | 라이선스 관련 부분은 범위 밖 |
| `Llaftel/net/adison/AdisonModule;` | `Adison` | `isOfferwallOpen(Promise)` | 오퍼월 SDK 브리지 | |
| `Llaftel/net/navigationbar/NavigationBarModule;` | `NavigationBar` | `setNavigationBarColor(IZLcom/facebook/react/bridge/Promise;)V` | 시스템 내비게이션 바 | UX |
| `Llaftel/net/volume/VolumeModule;` | `Volume` | `getVolume(String,Promise)` | 볼륨 조회 | UX |
| `Llaftel/net/engage/EngageModule;` | `EngagePublisher` | `publishAll`, `publishContinuation`, `publishFeatured`, `publishRecommendation`, `isServiceAvailable` (모두 `(Promise)V`) | Google Engage(이어보기·추천) 게시 | 개인정보 |
| `Llaftel/net/braze/InAppMessageModule;` | `InAppMessageModule` | `getCurrentDisplayOption(Promise)`, `setDisplayOption(String)`, `requestDisplayInAppMessage()` | Braze 인앱 메시지 표시 제어 | UX·텔레메트리 |

- 모든 브리지 메서드는 `com.facebook.react.bridge.Promise`(**interface**)를 마지막 인자로 받습니다.
- `Promise`에 남아 있는 메서드: `resolve(Ljava/lang/Object;)V`, `reject(Ljava/lang/String;Ljava/lang/String;)V` 등 `reject` 오버로드 10개.

---

## 2. 어디서 훅할지

### 2.1 결정표

| 바꾸려는 것 | 1순위 | 2순위 | 피할 것 |
|---|---|---|---|
| 네이티브 기능의 동작 (내비게이션 바, 볼륨, Engage 게시, 인앱 메시지) | 해당 1st-party 모듈 메서드(§1.4)에서 `returnEarly` 또는 Promise를 바로 resolve/reject | Activity/Application 훅 | 번들 패치 |
| HTTP 요청·응답 (관찰, 특정 경로 차단, 응답 필드 조정) | `OkHttpClientProvider.createClientBuilder()`에 interceptor 주입(§2.3 B) | `NetworkingModule.setCustomClientBuilder` | 번들 안의 URL 문자열 수정 |
| 텔레메트리·분석 SDK | SDK의 공개 API나 초기화 지점(SDK마다 분석 필요) | JS 번들(전송 함수 무력화) | OkHttp 훅만 믿기. SDK는 자체 HTTP 스택을 씁니다 |
| 서버에서 내려오는 UI 구성 (배너, 섹션 노출) | OkHttp 응답 재작성 (해당 경로만) | 번들 패치 | — |
| 창·화면 동작 (PIP, 화면 켜짐, 회전) | `MainActivity` 메서드, `net.laftel.player.LaftelPlayerView`(이름 유지) | — | 보안 화면(`setSecure`)은 범위 밖 |
| 네이티브 경계도 네트워크도 거치지 않는 순수 JS UI 로직 | 번들 패치 + `codePushPinPatch` | — | — |

응답 재작성으로 결제, 멤버십, 이용권 판정을 바꾸는 것은 범위 밖입니다.

### 2.2 우선순위 사다리

1. **1st-party 네이티브 모듈** (`laftel.net.*`, `net.laftel.player.*`, `com.laftelteam.codepush.*`)
   - 클래스, 메서드, 파라미터 타입만으로 핑거프린트를 만들 수 있습니다. 릴리스가 바뀌어도 거의 그대로 맞습니다.
2. **RN·Expo 프레임워크 공개 API** (`com.facebook.react.*`의 public 클래스, `expo.modules.*`의 유지된 부분, OkHttp)
   - RN 버전이 바뀌지 않으면 안정적입니다.
3. **Activity/Application** (`laftel.net.laftel.MainActivity`, `MainApplication`)
4. **문자열 리터럴 기반 핑거프린트** (Expo 모듈 `definition()` 문자열 등)
5. **Hermes 번들 바이트 패치**
   - 버전마다 다시 만들어야 하고, CodePush 고정이 먼저 필요합니다.

### 2.3 훅 지점별 메모

#### A. 1st-party 네이티브 모듈

- **Promise 메서드를 무력화하는 기본 형태.**
  - 메서드 시작(index 0)에서 Promise를 끝내고 `return-void`합니다.
  - 인스턴스 메서드이므로 레지스터는 `p0`=this, `p1..`=인자입니다.

```kotlin
// 예: X(String, Promise) 형태의 브리지 메서드. p2 = Promise
SomeModuleMethodFingerprint.method.addInstructions(0, """
    const/4 t0, 0x0
    invoke-interface { p2, t0 }, Lcom/facebook/react/bridge/Promise;->resolve(Ljava/lang/Object;)V
    return-void
""")
```

- **에러를 돌려줄 때.** 모듈이 이미 쓰는 에러 코드를 재사용하면 JS의 기존 에러 처리 경로를 탑니다.
  - 예: `CodePushModule`의 `DOWNLOAD_ERROR`, `APPLY_ERROR`, `RESTART_ERROR`
- **반환값이 있는 일반 메서드**는 `returnEarly(...)`(`app.morphe.patcher.util`)를 씁니다.
- **설정으로 켜고 끄는 패치**는 "꺼져 있으면 아무 일도 하지 않음" 원칙을 지킵니다. 확장 Java가 플래그를 확인하고 원래 경로로 돌려보냅니다.

#### B. OkHttp (RN 네트워킹)

- **훅 지점:** `Lcom/facebook/react/modules/network/OkHttpClientProvider;->createClientBuilder()Lokhttp3/OkHttpClient$Builder;`
  - static 메서드이고, 반환 직전에 builder에 interceptor를 추가합니다.
- **커버리지** (RN 0.86 소스와 3.124.0 dex `callers`로 확인):

| 경로 | 클라이언트를 만드는 방식 | 이 훅에 잡히나 |
|---|---|---|
| RN `NetworkingModule` (JS `fetch`, `XMLHttpRequest`, axios) | `OkHttpClientProvider.createClient(appContext)` → `createClientBuilder(ctx)` → `createClientBuilder()`. 요청마다 `client.newBuilder()` + `applyCustomBuilder` | 예 |
| RN `WebSocketModule` | `getOkHttpClient()` → `createClient()` → `createClientBuilder()` | 예 |
| Expo `AppContext.getOkHttpClient()` / `createOkHttpClientBuilder()` (asset, filesystem 등) | provider | 예. `ExpoFetchModule`이 이 경로를 쓰는지는 미검증 |
| `NativeWidevineModule.fetchWidevineCertificate` | `getOkHttpClient()` | 예. 이 트래픽은 건드리지 않습니다(범위 밖) |
| SDK (Braze, AppsFlyer, Firebase, Sentry, Kakao, Facebook), Media3 재생 | 각자의 HTTP 스택 | **아니오** (SDK별로는 미검증) |

  - JS 문자열에 `axios`, `XMLHttpRequest`, `ExpoFetchModule`이 모두 있습니다.
  - 3.124.0에서 `OkHttpClientProvider.setOkHttpClientFactory` 호출자는 0개입니다. 그래서 factory 경로는 신경 쓰지 않아도 됩니다.
- **OkHttp 공개 API는 이름이 유지됩니다** (3.124.0 dex에서 확인). 다음 메서드가 그대로 있습니다:
  - `OkHttpClient$Builder.addInterceptor(Lokhttp3/Interceptor;)`, `addNetworkInterceptor`, `sslSocketFactory`
  - `Interceptor.intercept`, `Interceptor$Chain.request`/`proceed`
  - `Request.method`/`url`/`header`/`newBuilder`, `Response.code`/`body`/`newBuilder`, `HttpUrl.host`/`encodedPath`

```kotlin
// patches/.../misc/network/Fingerprints.kt
internal object OkHttpClientBuilderFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/react/modules/network/OkHttpClientProvider;",
    name = "createClientBuilder",
    returnType = "Lokhttp3/OkHttpClient\$Builder;",
    parameters = listOf(),
    filters = listOf(opcode(Opcode.RETURN_OBJECT)),
)

// patches/.../misc/network/LogNetworkRequestsPatch.kt
private const val EXTENSION_CLASS = "Lapp/laftel/extension/network/NetworkHooks;"

@Suppress("unused")
val logNetworkRequestsPatch = patch(
    name = "Log network requests",
    description = "React Native HTTP 요청의 메서드, 호스트, 경로, 상태 코드를 logcat에 남깁니다.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_LAFTEL)
    dependsOn(sharedExtensionPatch)

    execute {
        val ret = OkHttpClientBuilderFingerprint.instructionMatches.last()
        val reg = ret.getInstruction<OneRegisterInstruction>().registerA
        OkHttpClientBuilderFingerprint.method.addInstruction(
            ret.index,
            "invoke-static/range { v$reg .. v$reg }, $EXTENSION_CLASS->onClientBuilder(Lokhttp3/OkHttpClient${'$'}Builder;)V",
        )
    }
}
```

```java
// extensions/extension/src/main/java/app/laftel/extension/network/NetworkHooks.java
public final class NetworkHooks {
    /** Injection point: before OkHttpClientProvider.createClientBuilder() returns. */
    public static void onClientBuilder(okhttp3.OkHttpClient.Builder builder) {
        try {
            builder.addInterceptor(chain -> {
                okhttp3.Request req = chain.request();
                okhttp3.Response res = chain.proceed(req);
                // 쿼리 문자열, 헤더, 본문은 토큰·개인정보가 섞일 수 있으므로 기록하지 않습니다.
                Utils.logDebug(req.method() + " " + req.url().host() + req.url().encodedPath() + " -> " + res.code());
                return res;
            });
        } catch (Throwable ex) {
            Utils.logException("onClientBuilder failure", ex);
        }
    }
}
```

- **위 스케치는 컴파일하지 않았습니다 (미검증).**
  - 정확한 import 경로는 [morphe-patcher-reference.md](morphe-patcher-reference.md)를 따릅니다. 대상: `opcode`, `Opcode`, `OneRegisterInstruction`, `addInstruction`, `getInstruction`.
- **확장이 OkHttp 타입으로 컴파일되려면 다음 중 하나가 필요합니다:**
  - `compileOnly("com.squareup.okhttp3:okhttp:5.3.2")` (미검증)
  - `okhttp3.*` 시그니처만 둔 `compileOnly` stub 모듈
  - 어느 쪽이든 OkHttp를 `.mpe`에 번들하면 안 됩니다. 런타임에는 앱의 `okhttp3.*`를 씁니다.
- **대안: `NetworkingModule.setCustomClientBuilder(CustomClientBuilder)`** (public static, 3.124.0에 존재)
  - 앱 시작 시 확장에서 호출합니다.
  - 핑거프린트가 필요 없지만, RN `NetworkingModule` 요청에만 적용됩니다.
- **응답 재작성.**
  - `addInterceptor`(application interceptor)에서 `response.newBuilder().body(...)`로 새 응답을 만듭니다.
  - 대상 경로(`/api/v1.0/...`)를 좁게 한정합니다.

#### C. MMKV와 기능 플래그

- **MMKV는 Java에서 가로챌 수 없습니다.**
  - `com.tencent.mmkv.MMKV`의 getter/putter를 앱 코드에서 호출하는 곳이 없습니다. 3.124.0 `callers` 결과는 MMKV 내부 자기 호출뿐입니다.
  - JS 저장소(react-native-mmkv, Nitro 기반)는 C++(JSI)에서 읽고 씁니다. dex 훅으로는 키 읽기를 가로챌 수 없습니다.
- **JS의 기능 플래그 흔적** (3.124.0 Hermes 문자열):
  - `useFeatureFlag`, `FEATURE_FLAG_CONFIG`, `DefaultStaticFeatureFlags`
  - Braze RN SDK API 이름: `getFeatureFlag`, `getFeatureFlagBooleanProperty`, `featureFlagsUpdated`
  - `firebase.remoteConfig()` 관련 문자열
- **플래그 공급원 후보와 훅 지점** (모두 미검증):
  - Braze feature flag: Java 쪽 `com.braze.models.FeatureFlag`, `com.braze.events.FeatureFlagsUpdatedEvent` 클래스 이름이 남아 있습니다.
  - Firebase Remote Config: dex에 `com/google/firebase/remoteconfig/*`가 예외 클래스와 `FirebaseRemoteConfigKtxRegistrar` 등 8개뿐입니다. 실제로 동작하는지 의심스럽습니다.
  - 서버 API 응답: OkHttp 응답 재작성(B)으로 다룹니다.
- **RN 프레임워크 플래그는 앱 기능 플래그와 다른 것입니다.**
  - `com.facebook.react.internal.featureflags.ReactNativeFeatureFlagsCxxInterop.override(Object)`는 RN 내부 동작(Fusebox 등)용입니다.

#### D. Activity / Application

- **`Llaftel/net/laftel/MainApplication;`**
  - 메서드: `onCreate()V`, `getReactHost()Lcom/facebook/react/ReactHost;`, `onConfigurationChanged`
  - `sharedExtensionPatch`가 `finalize`에서 `onCreate` index 0에 `Utils.setContext`를 넣습니다. 그래서 다른 패치가 `execute`에서 index 0에 코드를 넣어도 Context가 먼저 설정됩니다.
- **`Llaftel/net/laftel/MainActivity;`** (`ReactActivity` 상속)
  - 메서드: `onCreate(Landroid/os/Bundle;)V`, `onResume()V`, `onDestroy()V`, `onNewIntent(Landroid/content/Intent;)V`, `onConfigurationChanged`, `onPictureInPictureModeChanged(ZLandroid/content/res/Configuration;)V`, `onPictureInPictureUiStateChanged`
  - `e(Z)V`처럼 짧은 이름은 난독화된 것이므로 쓰지 않습니다.
- **`Lnet/laftel/player/LaftelPlayerView;`**
  - 이름이 유지된 메서드가 많습니다. 예: `updateKeepScreenOn()`, `updatePictureInPictureParams()`, `applyTrackSelection(PlaybackConfig)`
  - `attachSurfaceOnce()`의 `SurfaceView.setSecure`와 DRM 설정 경로는 범위 밖입니다.

#### E. JS 번들 바이너리 패치

마지막 수단입니다. §3(선행 조건)과 §5(규칙)를 따릅니다.

---

## 3. CodePush OTA와 "내장 번들 고정" 선행 패치

### 3.1 무엇이 문제인가

- **자체 구현 CodePush입니다.** `com.laftelteam.codepush`이며, `com/microsoft/codepush`나 `expo-updates`는 없습니다.
- **동작:**
  - CodePush 서버에서 `archive.zip`을 받습니다. JS 문자열에 `https://codepush.laftel.net`이 있습니다.
  - `files/bundle/assets/index.android.bundle`에 풀고, 다음 실행부터 APK의 번들 대신 로드합니다(§1.2).
- **무결성 검사:** `CodePushVerifier$Companion$ZipIntegrityException`이 있습니다.
- **JS 쪽에도 제어 로직이 있습니다.**
  - 문자열: `CodePushConfigSection`, `CodePushVersionSelectModal`, `CODEPUSH_UPDATE_ENABLED`, `setCodePushUpdateEnabled`, `changeCodePushUpdateEnabled`
  - 설정 UI 문구 "자동 업데이트"가 있습니다. 내부(개발·QA) 메뉴로 보입니다(미검증).
- **결과:**
  - APK 번들을 패치해도 OTA 번들이 있으면 **패치가 로드되지 않습니다.** 사용자는 조용히 원본 동작을 봅니다.
  - Java 패치도 JS가 OTA로 바뀌면 전제가 달라질 수 있습니다.
- OTA를 시작할 때 자동으로 적용하는지, JS가 호출할 때만 적용하는지는 분석하지 않았습니다(미검증).

### 3.2 앵커

**안정 앵커** (이름 유지):
- `Lcom/laftelteam/codepush/CodePushModule;`의 메서드:
  - `applyBundle(Ljava/lang/String;Ljava/lang/Boolean;Lcom/facebook/react/bridge/Promise;)V`
  - `downloadBundle(Ljava/lang/String;Ljava/lang/String;Lcom/facebook/react/bridge/Promise;)V`
  - `getBundleList(Lcom/facebook/react/bridge/Promise;)V`
  - `deleteBundle(Ljava/lang/String;Lcom/facebook/react/bridge/Promise;)V`
  - `restartApp(Lcom/facebook/react/bridge/Promise;)V`
  - `rollbackToOriginBundle(Lcom/facebook/react/bridge/Promise;)V`
- 문자열: `CodePushPrefs`, `LaftelCodePush`
- 호스트 쪽 경로 앵커 (이 문서 작성 중 확인):
  - `Lexpo/modules/ExpoReactHostFactory;->getDefaultReactHost(Landroid/content/Context;Ljava/util/List;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Lcom/facebook/react/runtime/JSRuntimeFactory;ZLcom/facebook/react/runtime/BindingsInstaller;)Lcom/facebook/react/ReactHost;`
  - `public static final`이고 Expo 프레임워크 클래스라 이름이 유지됩니다.

**쓰면 안 되는 것:**
- 경로를 고르는 코드: 3.124.0의 `Lad/b;->f()Z`, `e()`, `LB/y0;->invoke()`
- 모두 난독화돼 있어 매 릴리스 바뀝니다.

### 3.3 권장 설계: `codePushPinPatch` (이름 없는 내부 패치)

**위치:**
- `patches/src/main/kotlin/app/laftel/patches/misc/codepush/{CodePushPinPatch.kt, Fingerprints.kt}`
- 확장: `extensions/extension/src/main/java/app/laftel/extension/codepush/CodePushPin.java`

두 부분을 **함께** 넣습니다:

| 부분 | 훅 | 효과 | 왜 필요한가 |
|---|---|---|---|
| 1. 호스트 | `getDefaultReactHost` index 0에서 `p4`(번들 파일 경로)를 확장으로 넘기고 `null`로 바꿉니다 | 이미 받아 둔 OTA가 있어도 내장 asset 로더를 씁니다 | 번들 패치가 실제로 로드되게 합니다 |
| 2. 모듈 | `downloadBundle`, `applyBundle` 시작에서 기존 에러 코드로 `reject` 후 `return-void` | 새 OTA를 받거나 적용하지 않습니다 | 1만 있으면 JS가 "버전 불일치 → 다운로드 → 적용 → `restartApp`"을 반복할 수 있습니다(재시작 루프, 데이터 낭비). 2가 이 고리를 끊습니다 |

```kotlin
// Fingerprints.kt
internal object GetDefaultReactHostFingerprint : Fingerprint(
    definingClass = "Lexpo/modules/ExpoReactHostFactory;",
    name = "getDefaultReactHost",
    returnType = "Lcom/facebook/react/ReactHost;",
    parameters = listOf(
        "Landroid/content/Context;", "Ljava/util/List;",
        "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;",
        "Lcom/facebook/react/runtime/JSRuntimeFactory;", "Z",
        "Lcom/facebook/react/runtime/BindingsInstaller;",
    ),
)

internal object CodePushDownloadBundleFingerprint : Fingerprint(
    definingClass = "Lcom/laftelteam/codepush/CodePushModule;",
    name = "downloadBundle",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Lcom/facebook/react/bridge/Promise;"),
)

internal object CodePushApplyBundleFingerprint : Fingerprint(
    definingClass = "Lcom/laftelteam/codepush/CodePushModule;",
    name = "applyBundle",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/Boolean;", "Lcom/facebook/react/bridge/Promise;"),
)
```

```kotlin
// CodePushPinPatch.kt
private const val EXTENSION_CLASS = "Lapp/laftel/extension/codepush/CodePushPin;"

/** Internal: makes the app always load the embedded assets/index.android.bundle. */
internal val codePushPinPatch = patch {
    dependsOn(sharedExtensionPatch)

    execute {
        // Ignore an OTA bundle file path; ExpoReactHostDelegate then falls back to the asset loader.
        // static method: p0=Context, p1=List, p2..p4=String, p5=JSRuntimeFactory, p6=Z, p7=BindingsInstaller
        GetDefaultReactHostFingerprint.method.addInstructions(0, """
            invoke-static/range { p4 .. p4 }, $EXTENSION_CLASS->overrideBundleFilePath(Ljava/lang/String;)Ljava/lang/String;
            move-result-object p4
        """)

        // Stop new OTA downloads and applies. Reuse the module's own error codes so JS takes its error path.
        CodePushDownloadBundleFingerprint.method.addInstructions(0, """
            const-string t0, "DOWNLOAD_ERROR"
            const-string t1, "CodePush is disabled by patch"
            invoke-interface { p3, t0, t1 }, Lcom/facebook/react/bridge/Promise;->reject(Ljava/lang/String;Ljava/lang/String;)V
            return-void
        """)
        CodePushApplyBundleFingerprint.method.addInstructions(0, """
            const-string t0, "APPLY_ERROR"
            const-string t1, "CodePush is disabled by patch"
            invoke-interface { p3, t0, t1 }, Lcom/facebook/react/bridge/Promise;->reject(Ljava/lang/String;Ljava/lang/String;)V
            return-void
        """)
    }
}
```

```java
// CodePushPin.java
public final class CodePushPin {
    /** Injection point: start of ExpoReactHostFactory.getDefaultReactHost(). */
    public static String overrideBundleFilePath(String bundleFilePath) {
        try {
            if (bundleFilePath != null) {
                Utils.logInfo("Ignoring OTA bundle, loading embedded bundle instead: " + bundleFilePath);
            }
        } catch (Throwable ex) {
            Utils.logException("overrideBundleFilePath failure", ex);
        }
        return null;
    }
}
```

- **위 코드는 설계 스케치입니다 (미검증, 컴파일·기기 테스트 전).** 1·2는 Expo SDK 57 업스트림 소스로 확인했고(§1.2), 배포 빌드에서 다시 확인합니다:
  1. jadx에서 `getDefaultReactHost`의 세 번째 String이 `jsBundleFilePath`이고, 이 인자에 `Intrinsics.checkNotNullParameter`가 없는지(업스트림은 `String?`) 확인합니다.
  2. `ExpoReactHostDelegate.getJsBundleLoader()`가 `null` 경로일 때 `createAssetLoader`로 가는지 확인합니다.
  3. **`ReactNativeHostHandler.getJSBundleFile(Z)`가 `jsBundleFilePath`보다 우선합니다.** 등록된 핸들러(3.124.0: Sentry `Lio/sentry/react/expo/a;` 등)가 null이 아닌 경로를 돌려주면 p4를 null로 바꿔도 OTA 파일이 로드됩니다. 모든 핸들러 구현을 확인합니다(미검증).
- **설정 위치.** 번들 패치마다 `dependsOn(codePushPinPatch, <hermes 패치>)`로 끌어옵니다.
- **사용자가 직접 켜는 패치로 노출하려면** 이름 있는 래퍼를 따로 만들고 `default = false`로 둡니다. 예: "Disable CodePush updates".
- **JS의 반응은 미검증입니다.** reject 대신 `resolve(null)`이 더 조용할 수도 있습니다. 어느 쪽이든 오류 토스트나 반복 요청이 생기는지 기기에서 확인합니다.

### 3.4 검증

1. `pwsh scripts/patch.ps1 -Include "<번들 패치>" -Exclusive -Validate`를 실행합니다. 핑거프린트 3개가 각각 1개씩 매치해야 합니다.
2. `pwsh scripts/logcat.ps1 -Clear` 후 앱을 실행합니다.
   - OTA가 있던 기기라면 `LaftelPatches` 태그에 "Ignoring OTA bundle..." 줄이 나와야 합니다.
   - 첫 설치(`-UninstallFirst`)라면 OTA 캐시가 없으므로 이 줄이 안 나오는 것이 정상입니다.
3. 앱을 2~3번 종료·재시작합니다. 재시작 루프가 없는지, 번들 패치 효과가 유지되는지 봅니다.
4. 가능하면 네트워크 로깅 패치(§2.3 B)를 함께 켭니다. CodePush 호스트로 가는 요청 패턴을 확인합니다.

---

## 4. Hermes 툴체인 (Windows)

### 4.1 도구

| 도구 | 버전·위치 | v98 지원 | 용도 | 상태 |
|---|---|---|---|---|
| `hermesc` (공식) | npm `hermes-compiler@250829098.0.16` → `tools\hermesc\250829098.0.16\package\hermesc\win64-bin\hermesc.exe` (ICU·MSVC DLL 동봉, Node 불필요) | 예 (`HBC bytecode version: 98`) | 디스어셈블(`-dump-bytecode`), JS → HBC 컴파일 | **사용** |
| `hermes-dec` | PyPI `hermes-dec==0.1.8`, `tools\hermes-dec\venv` (선택, `setup-tools.ps1 -WithHermesDec`) | 경고와 함께 동작 ("not formally supported") | `hbc-disassembler`(절대 오프셋 + 디코드된 문자열), `hbc-decompiler`(읽기 전용 의사 JS) | **사용 (읽기 전용)** |
| `r2hermes` | 1.6.2 (radare2 플러그인 + `r2hermes.exe`) | README에 v51~v99 디스어셈블·어셈블·footer 수정이 있다고 적혀 있음 | — | **미검증** (이 PC에서 실행 확인 못 함). 재조립 용도로 의존하지 않습니다 |
| hbctool / hbctool-cli / hermes_rs / hasmer | v59~v96까지 / archived | 아니오 | — | 쓰지 않음 |

- `tools.lock.json`에 버전·URL·SHA-256이 기록됩니다.
- hermes-compiler npm tarball의 공개 sha1은 `10ace3a47c1f0068c55bf75ddef3501fcd3e5fb0`입니다.
- npm `latest`는 이미 `.0.19`입니다. **`.0.16`에 고정합니다.** 앱의 `libhermesvm.so`에 박힌 버전 문자열이 `250829098.0.16`입니다.

### 4.2 hermesc

```powershell
$ver     = '3.124.0'
$hermesc = 'tools\hermesc\250829098.0.16\package\hermesc\win64-bin\hermesc.exe'
$bundle  = "work\$ver\hermes\index.android.bundle"

# prepare-apk.ps1이 만드는 기본 덤프 (pretty): work\<ver>\hermes\bundle.hasm  (3.124.0 기준 약 78 MB, 수 초)
& $hermesc -b -dump-bytecode "-out=work\$ver\hermes\bundle.hasm" $bundle

# 패턴 도출용 raw 덤프 (명령어별 함수 내 오프셋 [@ N], 피연산자 타입·숫자 ID)
& $hermesc -b -dump-bytecode -pretty=false "-out=work\$ver\hermes\bundle.raw.hasm" $bundle
```

- **`-b`가 필수입니다.**
  - hermesc는 확장자가 `.hbc`일 때만 입력을 바이트코드로 봅니다. 그 밖에는 JS로 파싱합니다.
  - `-b` 없이 `.bundle`을 주면 "Invalid UTF-8 continuation byte" 오류를 내고 exit code 2로 끝납니다. 이 PC에서 확인했습니다.
- **`-out=<file>`은 덤프에도 적용됩니다** (확인함). PowerShell 리다이렉트(`>`)보다 빠르고 인코딩 문제가 없습니다.
- **hermesc는 수정한 `.hasm`을 다시 바이트코드로 조립하지 못합니다.** 덤프 전용입니다.
- **pretty 출력(기본값) 읽는 법:**
  - 헤더: `Bytecode version number: 98`, `Function count`, `String count` 등.
  - 문자열 테이블: `s<ID>[ASCII, a..b]: text`(일반 문자열), `i<ID>[ASCII, a..b] #HASH: text`(식별자, 해시 포함). `a..b`는 문자열 저장소 안의 **양끝 포함** 바이트 범위입니다.
  - **UTF-16 문자열(한글 등)**은 UTF-16LE 바이트 이스케이프로 나옵니다. 예: `s22997[UTF-16, 2344506..2344519]: \x90\xC7\xD9\xB3\x20\x00...`("자동 업데이트"). 그래서 한글로 검색하면 찾을 수 없습니다.
  - 함수: `Function<이름>(N params, R registers, ...)` 또는 `NCFunction<이름>(...)`(생성자로 못 쓰는 함수: 화살표 함수·메서드 등). 예: `NCFunction<CodePushConfigSection>(1 params, 30 registers, ...)`. 함수 ID와 파일 오프셋은 나오지 않습니다. 이름으로 grep할 때는 `Function<이름>`으로 찾으면 두 형태가 모두 걸립니다.
  - 명령어의 긴 문자열 피연산자는 잘립니다. 예: `"NativeCodepushEve"...`. 전체 문자열로 grep하면 놓칩니다.
  - Metro 모듈 팩토리 함수는 `Function<>(8 params, ...)` 형태입니다.
  - React 컴포넌트 함수 이름은 유지됩니다. 예: `CodePushConfigSection`.
- **raw 출력(`-pretty=false`):** `[@ 13] JmpTrue 9<Addr8>, 0<Reg8>`처럼 함수 시작 기준 오프셋과 피연산자 폭이 나옵니다.

### 4.3 hermes-dec (읽기 전용)

```powershell
$hd = 'tools\hermes-dec\venv\Scripts'
& "$hd\hbc-disassembler.exe" "work\$ver\hermes\index.android.bundle" "work\$ver\hermes\bundle.hd.hasm"      # 약 142 MB, 약 9초
& "$hd\hbc-decompiler.exe"  "work\$ver\hermes\index.android.bundle" "work\$ver\hermes\bundle.decompiled.js" # 약 77 MB, 약 23초 (prepare-apk.ps1 -Decompile)
```

- **`hbc-disassembler` 출력이 패턴 도출에 가장 편합니다.**
  - 함수 헤더에 **파일 절대 오프셋**이 나옵니다:
    `=> [Function #18114 "CodePushConfigSection" of 509 bytes]: ... @ offset 0x0068a30d` (3.124.0)
  - 명령어 줄에는 함수 내 오프셋과, 디코드된 문자열(한글 포함)·`string_id`·`function_id`가 함께 나옵니다:
    `==> 000000ff: <NewObjectWithBufferLong>: ... # Object: {..., 'title': '자동 업데이트', ...}`
  - **명령어 절대 오프셋 = 함수 `@ offset` + 명령어 오프셋.** 테스트 바이트코드에서 실제 바이트 위치와 일치함을 확인했습니다.
  - 점프 피연산자는 **점프 명령어 자신의 시작 위치 기준** 상대값입니다. 예: `0x31`의 `JmpTrue +20` → `0x45`.
- **`hbc-decompiler`**는 switch/ip 형태의 의사 JS를 만듭니다.
  - 흐름을 읽는 데만 씁니다. 다시 컴파일할 수 없습니다.
  - "pass4 references unknown register" 경고가 많이 나옵니다.
- **`hbc-file-parser`**는 v98 정규식 opcode(`U16BracketInsn`)에서 `NotImplementedError`로 죽습니다. 헤더 출력까지만 쓸 수 있습니다.
- **실행 규칙:**
  - venv의 exe에 경로를 인자로 넘깁니다.
  - 다운로드한 번들이 있는 폴더를 현재 디렉터리로 두고 Python을 실행하지 않습니다.
- **큰 출력 파일 검색:** 편집기로 열기보다 `Select-String -Path <file> -Pattern <regex>`로 검색합니다. PowerShell 7 기본 인코딩이 UTF-8이므로 한글 검색이 됩니다.

### 4.4 할 수 없는 것

- **v98 번들 재조립**
  - hermesc는 덤프만 합니다. hbctool 계열은 v96 이하만 지원합니다. r2hermes의 어셈블 기능은 미검증입니다.
  - 따라서 함수 추가, 명령어 삽입, 길이 변경은 할 수 없습니다.
- **JS 소스를 다시 컴파일해 통째로 교체**
  - 원본 소스가 없고, Metro 모듈 ID와 네이티브 모듈 계약까지 맞춰야 합니다. 현실적이지 않습니다.
- **번들 앞에 JS prelude 주입**
  - fifix(Discord, 같은 HBC98)가 이렇게 합니다. 하지만 함수 수, 오프셋, 해시를 고정한 버전 전용 기법이라 이 프로젝트에서는 쓰지 않습니다.

### 4.5 헤더 사실 (3.124.0, 공식 hermesc 덤프 기준)

| 필드 | 값 |
|---|---|
| magic / version | `C6 1F BC 03 C1 03 19 1F` / 98 |
| fileLength | 13,362,336 (3.123.0: 13,363,260) |
| Source hash | `1d7110a2dc8cd160dd24d79c9932c5bca74d901d` |
| Function / String / RegExp count | 52,857 / 55,166 / 678 |
| Segment ID / StringSwitchImm count / Function source count | 0 / 19 / 769 |
| CommonJS module count | 0 |
| footer | 마지막 20바이트 = 나머지 전체의 SHA-1 (3.124.0 번들에서 일치 확인) |

헤더 필드는 recon 스크립트보다 **hermesc 출력을 믿습니다.** recon의 v98 헤더 구조체는 문자열 필드 뒤부터 정렬이 어긋나 있습니다.
- 빠른 확인: `python -I scripts/analysis/hermes.py header work\3.124.0\hermes\index.android.bundle`

---

## 5. Hermes 번들 패치 규칙

### 5.1 `hermesPatch` 동작 (morphe-patches-library 2.4.1)

| 항목 | 동작 |
|---|---|
| 시그니처 | `fun hermesPatch(supplier: () -> Set<Pair<String, String>>) = patch { ... }`. 이름 없는 패치이므로 `dependsOn(...)`으로만 씁니다 |
| 대상 | `HERMES_BUNDLE_PATH = "assets/index.android.bundle"`를 `resourceFile(path, true)`로 엽니다. RAW 모드이므로 리소스를 디코드하지 않습니다 |
| 검사 | 파일이 없으면 `FileNotFoundException`, magic이 다르면 `Exception("Invalid Hermes file")` |
| 교체 | 쌍마다 `Replacement(pattern, replacement)`. Boyer-Moore로 **첫 번째 일치만** 교체합니다. 패턴이 없으면 `PatchException("Pattern not found in target file: …")` |
| 짧은 교체 | `replacement + ByteArray(차이)`로 **0x00을 채웁니다.** v98에서 0x00은 `Unreachable` opcode입니다 |
| 긴 교체 | `NegativeArraySizeException` |
| footer | version > 74이면 마지막 20바이트를 제외한 전체의 SHA-1을 다시 계산해 마지막 20바이트에 씁니다 |
| 실행 시점 | `supplier()`는 `execute` 안에서 호출됩니다(소스 확인). `packageMetadata`는 `app.morphe.patcher.patch`의 전역 함수이고 패치 실행 중에만 쓸 수 있으므로, 공급 함수 안에서 호출해도 됩니다(컴파일·실행은 미검증) |

### 5.2 규칙 (MUST)

1. **교체 길이 = 패턴 길이.**
   - 짧게 쓰면 0x00이 채워집니다. 바이트코드에서는 `Unreachable`이 실행될 수 있고, 문자열에서는 NUL 문자가 됩니다.
   - 테스트 바이트코드로 확인했습니다. 10바이트 패턴을 4바이트로 바꾸면 덤프에 `Unreachable` 6개가 나타납니다.
   - 채울 바이트는 항상 **명시적으로** 씁니다.
2. **패턴은 파일 전체에서 1번만 나와야 합니다.**
   - 첫 일치만 바뀝니다. 짧은 바이트코드 패턴은 문자열 저장소나 리터럴 버퍼에서 먼저 일치할 수 있습니다.
   - `count == 1`을 확인합니다(§5.5). 앞뒤 바이트를 붙여 유일하게 만듭니다.
3. **파일 길이를 바꾸지 않습니다.** 헤더 `fileLength`, 오프셋 테이블, 예외 핸들러, 디버그 정보가 모두 바이트 위치를 가리킵니다.
4. **footer SHA-1은 다시 계산합니다** (`hermesPatch`가 처리합니다).
   - Hermes v98 release 런타임은 footer를 검사하지 않습니다. `BCProvider.cpp`에서 `hashIsValid()`는 `HERMES_SLOW_DEBUG`일 때만 호출됩니다.
   - release 빌드가 이 매크로 없이 빌드됐다는 점은 바이너리로 확인하지 않았습니다. 그래도 계산 비용이 작으니 계산합니다.
   - release에서 실제로 하는 검사: 크기, 정렬, magic, version 98, functionCount != 0, `fileLength <= buffer`.
5. **문자열 ID, 함수 번호, 오프셋은 버전마다 다시 도출합니다.**

   | 문자열 | 3.123.0 | 3.124.0 |
   |---|---|---|
   | `LaftelCodePush` | `i31902` | `i32000` |
   | `NativeWidevine` | `s13134` | `s13236` |
   | `getEnforcing` | `i25184` | `i25254` |

   - 식별자 해시(`#212DACDF` 등)는 그대로이지만, 해시는 바이트코드 피연산자가 아닙니다.
6. **패턴마다 주석을 남깁니다.** 대상 함수(`Function #N "이름"`), 원래 명령어 → 새 명령어, 기준 버전.
7. **설명이 없는 "매직 바이트" 패치는 금지합니다.**
   - 모든 패턴은 디스어셈블로 의미를 확인하고, 패치 후 덤프로 결과를 다시 확인합니다(§5.5의 6).

### 5.3 v98 opcode 요약

출처: `BytecodeList.def` @ `hermes-v250829098.0.16`. 총 219개이며, 번호는 정의 순서입니다. `DEFINE_JUMP_n`은 짧은 형태(Addr8)와 `Long` 형태(Addr32)를 순서대로 만듭니다.

| opcode | hex | 크기 | 피연산자 | 메모 |
|---|---|---|---|---|
| `Unreachable` | `00` | 1 | — | 0x00 패딩의 정체 |
| `Mov` | `10` | 3 | Reg8, Reg8 | `Mov rN, rN` = 3바이트 no-op |
| `Not` | `13` | 3 | Reg8, Reg8 | |
| `StrictEq` | `17` | 4 | Reg8 ×3 | |
| `GetByIdShort` | `44` | 5 | Reg8, Reg8, UInt8, UInt8(string id) | |
| `GetById` | `45` | 6 | Reg8, Reg8, UInt8, UInt16(string id) | |
| `TryGetById` | `48` | 6 | Reg8, Reg8, UInt8, UInt16 | |
| `PutByIdLoose` | `4A` | 6 | Reg8, Reg8, UInt8, UInt16 | |
| `Call1` | `6C` | 4 | Reg8 ×3 | |
| `Ret` | `76` | 2 | Reg8 | |
| `Debugger` / `AsyncBreakCheck` | `7D` / `7E` | 1 | — | 런타임 의미가 있으므로 필러로 쓰지 않음 |
| `LoadConstInt` | `8C` | 6 | Reg8, Imm32 | |
| `LoadConstString` | `90` | 4 | Reg8, UInt16(string id) | |
| `LoadConstStringLongIndex` | `91` | 6 | Reg8, UInt32 | |
| `LoadConstUndefined` / `Null` / `True` / `False` / `Zero` | `93` / `94` / `95` / `96` / `97` | 2 | Reg8 | |
| `Jmp` / `JmpLong` | `AE` / `AF` | 2 / 5 | Addr8 / Addr32 | 오프셋은 점프 명령어 시작 기준 |
| `JmpTrue` / `JmpTrueLong` | `B0` / `B1` | 3 / 6 | Addr, Reg8 | |
| `JmpFalse` / `JmpFalseLong` | `B2` / `B3` | 3 / 6 | Addr, Reg8 | |
| `JmpUndefined` | `B4` | 3 | Addr8, Reg8 | |

- 바이트 순서는 리틀 엔디언입니다(UInt16 `0x7D00` → `00 7D`).
- 전체 표는 `BytecodeList.def`에서 직접 계산합니다. `DEFINE_OPCODE_*`/`DEFINE_JUMP_*` 순서대로 번호를 매기고, 크기는 피연산자 폭의 합 + 1입니다.

### 5.4 같은 길이 교체 레시피

아래 레시피는 테스트 바이트코드에서 확인했습니다:
1. `hermesc -emit-binary`로 작은 JS를 컴파일했습니다.
2. `hermesPatch`와 같은 방식으로 교체하고 SHA-1을 다시 계산했습니다.
3. `hermesc -b -dump-bytecode`로 의도한 명령어가 나오는지 확인했습니다.

Hermes VM에서 **실행해 보지는 않았습니다.** 기기에서 확인하세요.

| 목적 | 원래 | 교체 (같은 길이) | 결과 덤프 |
|---|---|---|---|
| 조건 분기를 항상 실행 | `B0 09 00` (`JmpTrue +9, r0`) | `AE 09 00` (`Jmp +9` + 필러 1바이트) | `Jmp L2` / `Unreachable`(도달 불가) |
| 조건 분기를 절대 실행 안 함 | `B0 09 00` | `10 00 00` (`Mov r0, r0`) | `Mov r0, r0` |
| 비교 결과를 상수로 | `17 00 02 01` (`StrictEq r0, r2, r1`) | `96 00 96 00` (`LoadConstFalse r0` ×2) | `LoadConstFalse r0` ×2 |
| N바이트 명령 건너뛰기 | `6C 01 01 00` (`Call1 r1, r1, r0`) | `AE 04 00 00` (`Jmp +4` + 필러 2) | `Jmp L2` / `Unreachable` ×2 |
| 다른 문자열 참조 | `90 01 34 12` (`LoadConstString r1, 0x1234`) | `90 01 <새 ID LE>` | 같은 폭(UInt16)의 기존 문자열 ID로 교체 |

- **필러 규칙.**
  - 무조건 `Jmp`/`Ret` 뒤의 필러 바이트는 실행되지 않으므로 `00`도 괜찮습니다. 그 바이트로 점프하는 곳이 없어야 합니다.
  - 실행 경로 안에서는 `Mov rN, rN`(3바이트)이나 `Jmp +2`(2바이트, 다음 명령으로 점프)를 no-op으로 씁니다.
- **의미 확인.**
  - 명령을 건너뛰면 목적 레지스터에 이전 값이 남습니다. 뒤에서 그 레지스터를 읽는지 디스어셈블로 확인합니다.
- **`Long` 형태.**
  - 짧은/긴 점프 형태를 섞지 않습니다. 폭이 다르면 같은 길이 교체가 되지 않습니다.

### 5.5 패턴 도출 절차

```powershell
$ver = '3.124.0'; $b = "work\$ver\hermes\index.android.bundle"; $hd = "work\$ver\hermes\bundle.hd.hasm"

# 1) 함수와 명령어 찾기 (hermes-dec 출력: 절대 오프셋 + 디코드된 문자열)
Select-String -Path $hd -Pattern 'CodePushConfigSection" of' | Select-Object -First 3

# 2) 절대 오프셋 = 함수 "@ offset" + 명령어 오프셋. 그 위치의 바이트 읽기
#    예 (3.124.0): 0x0068a30d + 0xff = 0x0068a40c -> "02 06 66 0F 00 00 40 00 02 00" = NewObjectWithBufferLong (opcode 0x02, 10바이트)
python -I -c "import sys;d=open(sys.argv[1],'rb').read();o=int(sys.argv[2],0);print(d[o:o+int(sys.argv[3])].hex(' ').upper())" $b 0x0068a40c 10

# 3) 패턴이 유일한지 확인 (결과가 1이어야 함). 1보다 크면 앞뒤 바이트를 덧붙임
#    문자열 바이트라면 hermes.py strings ... --occurrences 로도 확인 가능
python -I -c "import sys;d=open(sys.argv[1],'rb').read();print(d.count(bytes.fromhex(sys.argv[2])))" $b "B0 09 00 90 00 00 00"
```

순서:
1. `hbc-disassembler` 출력에서 대상 함수와 명령어를 찾습니다. 흐름은 `bundle.decompiled.js`로 읽습니다.
2. raw 덤프(`bundle.raw.hasm`)로 피연산자 폭과 opcode를 확인합니다.
3. 절대 오프셋의 원래 바이트를 읽습니다. 디스어셈블과 일치하는지 확인합니다.
4. §5.3과 §5.4로 같은 길이 교체를 만듭니다.
5. 패턴이 유일한지 확인합니다(`count == 1`). 지원하는 각 버전의 번들마다 확인합니다.
6. 작업 사본에 교체를 적용합니다. `hermesc -b -dump-bytecode`로 해당 함수가 의도대로 디스어셈블되는지 다시 봅니다.
7. 패턴, 의미, 기준 버전을 `docs/analysis/findings/<yyyy-mm-dd>-<topic>.md`에 기록합니다.

### 5.6 문자열 바이트를 고칠 때의 추가 규칙

- **문자열 저장소는 겹쳐서 저장됩니다** (부분 문자열 공유). 한 문자열의 바이트를 바꾸면 다른 문자열도 같이 바뀔 수 있습니다. 3.124.0 실제 예:
  - `i32000 LaftelCodePush [677483..677496]` ↔ `s9803 CodePushConfigSection [677489..677509]`. `CodePush` 바이트를 공유합니다.
  - `i0 isArray [1992..1998]` ↔ `i1 Array [1994..1998]`, `i2 y`, `i24848 A`, `i24849 a`, 그리고 2,941바이트 워크릿 소스 문자열 `s255 [0..2940]`
  - 바꾸려는 바이트 범위와 겹치는 항목이 **하나도 없어야** 합니다. 확인은 `bundle.hasm` 문자열 테이블의 `[..., a..b]` 범위로 합니다.
- **식별자(`i…`, `#HASH` 있음)는 바이트를 고치지 않습니다.**
  - 해시가 바이트코드에 미리 계산돼 있어 내용과 어긋납니다. 런타임 동작은 미검증이지만 위험합니다.
  - 일반 문자열(`s…`)만 대상으로 합니다.
- **ASCII와 UTF-16 바이트 수 맞추기.**
  - ASCII는 1바이트/문자입니다. UTF-16 항목(한글 등)은 2바이트/문자, 리틀 엔디언입니다. 교체 문자열도 같은 인코딩, 같은 바이트 수여야 합니다.
  - 짧은 텍스트는 공백 같은 합법 문자로 채웁니다. 문자열 길이는 문자열 테이블에 따로 저장돼 있어 바뀌지 않습니다.
- **가능하면 문자열 바이트 대신 참조를 바꿉니다** (§5.4 마지막 행). 피연산자의 문자열 ID를 같은 폭의 다른 기존 ID로 바꾸는 편이 겹침 문제가 없습니다.

### 5.7 버전별 패턴 세트

Compatibility에 버전을 둘 이상 넣으면 버전마다 패턴 세트를 둡니다.
- **권장:** `versionName`을 키로 하는 맵. 결정적이고, 버전이 빠지면 크게 실패합니다.

```kotlin
import app.laftel.patches.misc.codepush.codePushPinPatch
import app.laftel.patches.shared.Constants.COMPATIBILITY_LAFTEL
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.hermes.hermesPatch

/** versionName -> (pattern hex -> same-length replacement hex). Re-derive for every release. */
private val EXAMPLE_PATTERNS: Map<String, Set<Pair<String, String>>> = mapOf(
    "3.124.0" to setOf(
        // Function #N "Name" @0x...: JmpTrue +9, r0 -> Mov r0, r0 (branch never taken)
        "B0 09 00 90 00 00 00" to "10 00 00 90 00 00 00",
    ),
)

internal val exampleHermesPatch = hermesPatch {
    val version = packageMetadata.versionName
    EXAMPLE_PATTERNS[version] ?: throw PatchException("No Hermes patterns for $version")
}

@Suppress("unused")
val exampleJsPatch = patch(name = "...", description = "...", default = false) {
    compatibleWith(COMPATIBILITY_LAFTEL)
    dependsOn(codePushPinPatch, exampleHermesPatch)
}
```

- 위 hex는 **테스트 바이트코드의 예시**입니다. 라프텔 번들에 그대로 쓰면 안 됩니다.
- import 경로는 [morphe-patcher-reference.md](morphe-patcher-reference.md)의 "자주 쓰는 import" 표를 따랐습니다. 이 스케치는 컴파일하지 않았습니다(미검증).
- `codePushPinPatch`가 `internal`이면 같은 모듈 안에서는 import할 수 있습니다.
- **대안:** hxreborn의 `hermesVariantsPatch(vararg variants)`. "모든 패턴이 존재하는 첫 세트"를 고릅니다.
  - 서드파티 코드라 의존성으로 쓰지 않습니다. 설계만 참고합니다.
  - 버전이 아니라 패턴 존재로 고르므로, 세트끼리 패턴이 겹치면 잘못 고를 수 있습니다.

### 5.8 이 저장소의 실제 사용 방식 (정적 vs 런타임)

| 방식 | 언제 | 어떻게 |
|---|---|---|
| 정적 | 끌 수 없어도 되는 편집 (예: 설정 화면의 "패치 설정" 줄) | `hermesPatch { ... }`. 공급 람다 안에서 `requireUniquePatterns(readHermesBundle(), patterns, ...)`로 1회 출현을 직접 확인합니다. hermesPatch는 첫 매치만 바꾸고 유일성을 검사하지 않습니다 |
| 런타임 | 패치 설정에서 켜고 끌 기능 (예: Hide Loop) | 패치를 `dependsOn(runtimeBundlePatch, patchSettingsPatch)`로 선언하고 execute에서 `registerRuntimeBundleEdits("<key>", patterns)`를 부릅니다. 확장 `PatchSettings.KNOWN_TOGGLES`에 같은 key로 스위치를 추가합니다 |

- 두 방식 모두 `codePushPinPatch`에 의존합니다. OTA 번들은 패턴과 오프셋을 무효로 만듭니다.
- 헬퍼(`readHermesBundle`, `requireUniquePatterns`, `hexBytes`)는 `shared/misc/bundle/HermesBundle.kt`에 있습니다. 런타임 동작은 [analysis/findings/2026-12-15-patch-settings.md](analysis/findings/2026-12-15-patch-settings.md)를 보세요.
- `returnEarly(String)`로 굽는 문자열은 smali `const-string`이 되므로 줄바꿈을 `SMALI_NEWLINE`(`\n` 이스케이프)으로 씁니다.

---

## 6. morphe-patches-library 의존성 추가 (권장 경로)

번들 패치가 처음 필요해질 때 한 번 합니다. 그 전에는 추가하지 않습니다.

`gradle/libs.versions.toml`:

```toml
[versions]
morphe-library = "2.4.1"   # patcher 2.9.0과 짝. 2.5.0-dev.* (최신 dev 2.5.0-dev.3)는 쓰지 않습니다

[libraries]
morphe-patches-library = { module = "io.github.morpheapp:morphe-patches-library", version.ref = "morphe-library" }
```

`patches/build.gradle.kts`:

```kotlin
dependencies {
    // ... 기존 항목 유지
    implementation(libs.morphe.patches.library)
}
```

| 확인 항목 | 내용 |
|---|---|
| 버전 짝 | 라이브러리 `main`은 `version = 2.4.1`, `morphe-patcher = "2.9.0"`입니다. `morphe-patcher`를 2.9.0보다 올리지 않습니다(Desktop 2.7.0에 번들된 patcher가 2.9.0) |
| 번들 포함 | `implementation` 의존성은 `.mpp`에 들어갑니다(patcher·smali 제외). `checkAndroidApi`(animalsniffer, API 26)가 라이브러리 코드도 검사합니다. 통과 여부는 첫 빌드에서 확인합니다(미검증) |
| 쓰지 말 것 | 라이브러리의 `app.morphe.patches.all.misc.extension.sharedExtensionPatch` / `activityOnCreateExtensionHook`. 이 패치는 항상 `extensions/shared.mpe`를 요구하는데, 이 저장소에는 없습니다. 항상 `app.laftel.patches.shared.misc.extension.sharedExtensionPatch`를 import합니다. IDE 자동 import에 주의하세요 |
| 필요 없는 것 | `morphe-extensions-library`. `hermesPatch`는 확장 라이브러리가 필요 없습니다 |
| 노출 확인 | 추가 후 `list-patches`로 의도하지 않은 라이브러리 패치가 목록에 나오지 않는지 확인합니다(미검증) |
| import | `app.morphe.patches.all.misc.hermes.hermesPatch` (상수 `HERMES_BUNDLE_PATH`, `HERMES_MAGIC`도 같은 패키지) |
| 저장소 | Maven Central. GitHub 토큰이 필요 없습니다 |

직접 복사·구현하지 않습니다(AGENTS.md §5.7). 라이브러리 README 예제의 `"2.4.0"`은 오래된 값입니다.

---

## 7. 네트워크 관찰

### 7.1 사실 (3.124.0)

| 항목 | 값 |
|---|---|
| `android:usesCleartextTraffic` | `true` (HTTP 허용) |
| `android:networkSecurityConfig` | 없음 → targetSdk 36 기본값이 적용되어 **사용자 CA를 신뢰하지 않습니다** |
| `android:debuggable` | 없음 (false) |
| 인증서 고정 | 1st-party 코드에서 `CertificatePinner` 사용은 보이지 않습니다. 클래스만 존재합니다. 철저히 배제하지는 않았고, SDK별 고정은 미검증입니다 |
| API | JS 문자열에 `api.laftel.net` 계열 호스트와 `/api/v1.0/...` 경로가 있습니다. 결제 PG는 WebView 기반입니다(범위 밖) |

### 7.2 방법

1. **매니페스트를 바꾸지 않는 관찰 (먼저).**
   - §2.3 B의 interceptor 로깅을 씁니다. RAW 모드로 동작합니다.
   - RN·Expo 레이어의 메서드, 호스트, 경로, 상태 코드를 `LaftelPatches` 태그로 봅니다.
   - SDK와 Media3 트래픽은 보이지 않습니다.
2. **MITM 프록시용 사용자 CA 신뢰 (network security config).**
   - 공식 Morphe 패치 "Override certificate pinning"(`morphe-patches` `all/misc/network/OverrideCertificatePinningPatch.kt`, `default = false`)의 동작:
     - `<application>`에 `android:networkSecurityConfig="@xml/network_security_config"`를 추가합니다. 이미 있으면 그 파일을 씁니다.
     - `res/xml/network_security_config.xml`을 만들거나 고칩니다. `base-config`와 `debug-overrides`의 `trust-anchors`에 `system`과 `user` 인증서를 넣고 `overridePins="true"`를 붙입니다. `base-config`에는 `cleartextTrafficPermitted="true"`를 붙입니다.
   - 라프텔에는 설정 파일이 없으므로 새로 만드는 경로를 탑니다.
   - **비용:** `res/`와 매니페스트를 건드리므로 **FULL 디코드**가 일어납니다(매니페스트와 `resources.arsc` 디코드 후 재빌드). 느리고, 리소스 테이블이 바뀌는 위험이 있습니다.
   - **root mount 설치(`--mount`)에서는 원본 매니페스트가 유지되므로 효과가 없습니다.**
   - 플랫폼 수준 설정이므로 WebView, Media3, SDK에도 적용됩니다. 자체 고정을 하는 SDK는 예외입니다.
   - **구현 방법은 둘 중 하나입니다:**
     - 공식 패치 로직을 이 저장소 `misc/network/`로 옮깁니다. GPLv3 헤더를 유지합니다.
     - Morphe Desktop에서 공식 번들을 두 번째 `-p` 소스로 함께 씁니다(`-p`는 반복 가능). 공식 패치는 `compatibleWith`가 없는 universal 패치입니다(소스 확인). 라프텔에서 실제로 적용·동작하는지는 미검증입니다.
   - 라프텔에는 `res/xml/`이 이미 있으므로(`appsflyer_backup_rules` 등) 새 파일을 쓰는 경로가 디렉터리 부재로 실패하지는 않습니다.
3. **위생 규칙.**
   - 캡처한 토큰, 쿠키, 키, 개인정보는 저장소에 쓰지 않습니다.
   - 캡처 파일은 `work/` 아래(git 제외)에만 둡니다.

---

## 8. 동적 분석 노트

| 주제 | 메모 |
|---|---|
| 기기 조건 | arm64-v8a, API 26 이상(Morphe 최소). 원본과 서명이 달라 첫 설치 때 삭제가 필요합니다. `install.ps1 -UninstallFirst`는 **앱 데이터와 로그인이 지워지므로 사용자 확인이 필수**입니다. 이때 OTA 캐시도 지워집니다. Play 스토어 자동 업데이트는 끕니다 |
| 재서명 영향 | Google, Kakao, Facebook 로그인과 Play Billing은 서명 인증서에 묶여 있어 실패할 수 있습니다. 확인 전까지는 고장으로 간주합니다 |
| 로그 | `pwsh scripts/logcat.ps1 -Clear` (전체 로그는 `-All`). 확인할 태그: `LaftelPatches`(확장), `ReactNativeJS`(JS console), `AndroidRuntime`(크래시) |
| JS console | release 번들에서 `console.*`가 제거됐는지는 미검증입니다. `ReactNativeJS`에 아무것도 안 나올 수 있습니다 |
| JS 예외 | release RN에서 처리되지 않은 JS 오류는 보통 앱 종료로 이어집니다. 번들 패치 후 크래시는 `AndroidRuntime`과 `ReactNativeJS`를 함께 봅니다 |
| Sentry | 앱이 JS에서 Sentry를 직접 초기화합니다(`io.sentry.auto-init=false`). **패치된 빌드의 오류도 앱 운영사 Sentry로 전송될 수 있습니다.** 이를 막는 패치는 텔레메트리 범위에 들어갑니다(SDK별 분석 필요) |
| 어떤 번들이 로드됐나 | 루트나 `debuggable` 없이는 `files/bundle/`을 볼 수 없습니다. `codePushPinPatch`의 로그 줄로 판단합니다 |
| 디버깅 가능 빌드 | 공식 `all/misc/debugging/EnableAndroidDebuggingPatch.kt`는 이름 없는 `internal` 패치(이름이 주석 처리됨)라 공식 번들에서 **선택할 수 없습니다**. 내용은 `<application>`에 `android:debuggable="true"`를 넣는 한 줄입니다. 필요하면 이 저장소에 이름 있는 패치(`default = false`)로 만듭니다(매니페스트 변경 → FULL 디코드, root mount에서는 효과 없음). 그러면 `adb shell run-as laftel.net.laftel`로 앱 파일을 볼 수 있을 것입니다(미검증) |
| RN 인스펙터 | release에서는 `ReactNativeFeatureFlags::fuseboxEnabledRelease()`로 막혀 있습니다. `ReactNativeFeatureFlagsCxxInterop.override(Object)`로 우회할 수 있어 보이지만 미검증이고, 처음에는 권장하지 않습니다 |
| 런타임 계측 도구 | Frida 같은 도구는 이 프로젝트의 `tools/` 구성에 없습니다 |

---

## 9. 워크플로: UI 기능 → JS 함수 → Java 훅 지점

아래 예시는 3.124.0의 CodePush 설정 섹션을 따라갑니다. 각 단계의 결과는 `docs/analysis/findings/`에 근거와 함께 기록합니다.

**0. 준비**

```powershell
pwsh scripts/prepare-apk.ps1 -Version 3.124.0 -Decompile    # splits, jadx, hermes/bundle.hasm, bundle.decompiled.js
$hc = 'tools\hermesc\250829098.0.16\package\hermesc\win64-bin\hermesc.exe'
& $hc -b -dump-bytecode -pretty=false "-out=work\3.124.0\hermes\bundle.raw.hasm" work\3.124.0\hermes\index.android.bundle
& tools\hermes-dec\venv\Scripts\hbc-disassembler.exe work\3.124.0\hermes\index.android.bundle work\3.124.0\hermes\bundle.hd.hasm
```

**1. 화면에서 기능 특정**
- 보이는 텍스트(한글), 화면 위치, 네트워크 요청이 있는지 확인합니다.
- 요청 여부는 §2.3 B 로깅 패치로 경로를 확인합니다.

**2. 텍스트 → 문자열·함수**

```powershell
python -I scripts/analysis/hermes.py strings work\3.124.0\hermes\index.android.bundle "자동 업데이트"
Select-String -Path work\3.124.0\hermes\bundle.hd.hasm -Pattern "자동 업데이트" | Select-Object -First 5
```

- `hermes.py strings`는 UTF-16(한글) 항목을 디코드하고 파일 절대 오프셋도 보여 줍니다(확인함). 3.124.0 결과 3건 중 2건(나머지는 `s23595 "자동 업데이트를 비활성화 합니다."`):
  - `s22996  [UTF-16, 2344488..2344537] @0x0032d488  "CodePush 자동 업데이트를 활성화합니다."`
  - `s22997  [UTF-16, 2344506..2344519] @0x0032d49a  "자동 업데이트"`
  - 이 둘은 저장소를 공유합니다(§5.6).
  - `--occurrences`는 정확한 바이트가 파일 전체에 몇 번 나오는지 셉니다(유일성 확인용).
  - `--kind str`은 일반 문자열만 보여 줍니다.
- hermes-dec 출력은 한글을 디코드해 보여 줍니다(확인함). 예:
  `NewObjectWithBufferLong ... # Object: {..., 'title': '자동 업데이트', 'bottomDescription': 'CodePush 자동 업데이트를 활성화합니다.'}`

**3. 감싸는 함수 찾기**
- 일치한 줄에서 위로 올라가 가장 가까운 `=> [Function #N "이름" ...] @ offset 0x...`를 찾습니다.
- 예: `Function #18114 "CodePushConfigSection" of 509 bytes ... @ offset 0x0068a30d`
- 컴포넌트 이름이 유지되므로 화면 구조를 추적할 수 있습니다.

**4. 호출자와 모듈 따라가기**
- `Select-String -Path bundle.hd.hasm -Pattern "function_id: 18114>"`로 이 함수를 만드는 `CreateClosure` 위치를 찾습니다.
  - hermes-dec 형식: `==> 00000009: <CreateClosure>: <Reg8: 2, Reg8: 0, function_id: 1>  # Function: [#1 ...] @ offset 0x...`
- Metro 모듈 팩토리(`Function<>(8 params`)까지 올라가면 모듈 단위가 보입니다.
- 로직은 `bundle.decompiled.js`에서 같은 함수 이름으로 찾아 읽습니다.

**5. JS → 네이티브 경계 찾기**
- 근처에서 `getEnforcing`, `NativeModules`, `TurboModuleRegistry`와 모듈 이름을 찾습니다. 예: `LoadConstString r1, "LaftelCodePush"`
- 그 객체에 대한 `GetById` 메서드 이름을 찾습니다. 예: `"downloadBundle"`
- 경계가 없고 API 경로(`/api/v1.0/...`)만 있으면 → 네트워크 훅을 검토합니다(§2.3 B).

**6. Java 쪽 대응 찾기**

```powershell
python -I scripts/analysis/dexsearch.py apks\laftel.net.laftel-3.124.0.apks strxref "^LaftelCodePush$"
python -I scripts/analysis/dexsearch.py apks\laftel.net.laftel-3.124.0.apks methods "^Lcom/laftelteam/codepush/CodePushModule;$"
python -I scripts/analysis/dexsearch.py apks\laftel.net.laftel-3.124.0.apks callers "ExpoReactHostFactory;->getDefaultReactHost"
```

- 본문은 `work\3.124.0\jadx\sources\com\laftelteam\codepush\CodePushModule.java`에서 읽습니다. jadx는 난독화 이름을 그대로 보여 줍니다.
- 난독화 클래스(`ad/b` 등)는 이해에만 씁니다.

**7. 훅 지점 결정과 핑거프린트**
- §2.1 결정표에 따라 고릅니다.
- 핑거프린트는 유지된 클래스 + 메서드 이름 + 파라미터 타입으로 만듭니다. 필요하면 `string(...)` 필터를 더합니다.
- Java 경계가 없고 네트워크로도 안 되면 → §5 번들 패치(+ `codePushPinPatch`)로 갑니다.

**8. 검증**
- `pwsh scripts/build.ps1`
- `pwsh scripts/patch.ps1 -Include "<패치>" -Exclusive -Validate`
- `python -I scripts/analysis/check_apk.py work\out\laftel-3.124.0-patched.apk`
  - 번들이 STORED이고 4바이트 정렬인지, `.so`가 STORED이고 페이지 정렬인지 확인합니다.
- `install.ps1` → `logcat.ps1`

**9. 3.123.0과 비교 (선택)**
- `diffapks.py`와 3.123.0 덤프로 앵커가 유지되는지 봅니다. 문자열 ID가 바뀌는 것은 정상입니다.

---

## 10. 이 문서 작성 시 로컬에서 확인한 것

공식 `hermesc.exe`(250829098.0.16, win64)와 hermes-dec 0.1.8로 확인했습니다. 원본 APK는 읽기만 했습니다.

| 확인 내용 | 결과 |
|---|---|
| `-b` 없이 `-dump-bytecode` | JS 파싱 오류, exit code 2 |
| `-b -dump-bytecode`, `-out=`, `-pretty=false` | 동작함. raw 출력에 `[@ N]` 오프셋 |
| 3.124.0 번들 footer | SHA-1(마지막 20바이트를 제외한 전체) = 마지막 20바이트 |
| 테스트 바이트코드의 같은 길이 교체 4종(§5.4)과 짧은 교체 | 의도대로 디스어셈블됨. 짧은 교체는 `Unreachable` 패딩. 실행 검증은 하지 않음 |
| hermes-dec의 함수 `@ offset` + 명령어 오프셋 | 테스트 바이트코드의 실제 패턴 위치와 일치. 3.124.0 번들 `0x0068a40c`의 opcode `0x02`(NewObjectWithBufferLong)와도 일치 |
| 1st-party 모듈 패키지·메서드·`getName` | `dexsearch.py classes`/`methods`/`strxref`로 §1.4 표 확인 (`EngagePublisher`, `InAppMessageModule` 포함) |
| 3.123.0 ↔ 3.124.0 문자열 ID | 변경됨(§5.2 표) |
| 문자열 저장소 겹침 | `LaftelCodePush` ↔ `CodePushConfigSection` 등 실제 사례 |
| §5.3 opcode 표 | `BytecodeList.def`(`hermes-v250829098.0.16`)에서 번호·크기를 다시 계산해 일치 확인. 총 219개 |
| dex (3.124.0 base.apk) | `ExpoReactHostFactory.getDefaultReactHost` 시그니처와 호출자, `OkHttpClientProvider`/`NetworkingModule`/OkHttp 메서드 유지, `setOkHttpClientFactory` 호출자 0개, MMKV 외부 호출자 없음, `Promise` 인터페이스 메서드 |

---

## 11. 출처

**Hermes / React Native**
- Hermes 소스, 태그 `hermes-v250829098.0.16`:
  - [`lib/BCGen/HBC/BCProvider.cpp`](https://github.com/facebook/hermes/blob/hermes-v250829098.0.16/lib/BCGen/HBC/BCProvider.cpp) (footer 검사는 `HERMES_SLOW_DEBUG`에서만, release sanityCheck 항목)
  - [`include/hermes/BCGen/HBC/BytecodeList.def`](https://github.com/facebook/hermes/blob/hermes-v250829098.0.16/include/hermes/BCGen/HBC/BytecodeList.def) (opcode 표, `0x00 = Unreachable`)
  - [`include/hermes/BCGen/HBC/BytecodeVersion.h`](https://github.com/facebook/hermes/blob/hermes-v250829098.0.16/include/hermes/BCGen/HBC/BytecodeVersion.h) (v98)
  - `tools/hermesc` CompilerDriver (`-b`, 바이트코드 자동 판별은 `.hbc` 확장자만)
- npm: [`react-native@0.86.2`](https://registry.npmjs.org/react-native/0.86.2) → [`hermes-compiler@250829098.0.16`](https://registry.npmjs.org/hermes-compiler/-/hermes-compiler-250829098.0.16.tgz) (sha1 `10ace3a47c1f0068c55bf75ddef3501fcd3e5fb0`)
- Expo SDK 57: [`packages/expo/android/src/main/java/expo/modules/ExpoReactHostFactory.kt` @ `sdk-57`](https://github.com/expo/expo/blob/sdk-57/packages/expo/android/src/main/java/expo/modules/ExpoReactHostFactory.kt) (`getDefaultReactHost` 파라미터 순서, `jsBundleLoader` 선택 순서)
- React Native `ReactAndroid` `com/facebook/react/modules/network/`: `OkHttpClientProvider.kt`, `NetworkingModule.kt`, `CustomClientBuilder.kt`, `OkHttpClientFactory.kt` (0.86 계열 소스)
- [hermes-dec (PyPI)](https://pypi.org/project/hermes-dec/) 0.1.8. [r2hermes 1.6.2](https://github.com/radareorg/r2hermes/releases/tag/1.6.2). [hbctool](https://github.com/bongtrop/hbctool). [hbctool-cli](https://pypi.org/project/hbctool-cli/). [hermes_rs](https://docs.rs/crate/hermes_rs/latest/source/README.md)

**Morphe**
- morphe-patches-library:
  - [`all/misc/hermes/HermesPatch.kt`](https://github.com/MorpheApp/morphe-patches-library/blob/main/patch-library/src/main/kotlin/app/morphe/patches/all/misc/hermes/HermesPatch.kt)
  - [`all/misc/hex/HexPatchBuilder.kt`](https://github.com/MorpheApp/morphe-patches-library/blob/main/patch-library/src/main/kotlin/app/morphe/patches/all/misc/hex/HexPatchBuilder.kt)
  - [`all/misc/extension/SharedExtensionPatch.kt`](https://github.com/MorpheApp/morphe-patches-library/blob/main/patch-library/src/main/kotlin/app/morphe/patches/all/misc/extension/SharedExtensionPatch.kt)
  - [README](https://github.com/MorpheApp/morphe-patches-library#usage)
  - [Maven Central 메타데이터](https://repo1.maven.org/maven2/io/github/morpheapp/morphe-patches-library/maven-metadata.xml)
- morphe-patches:
  - [CONTRIBUTING.md](https://github.com/MorpheApp/morphe-patches/blob/main/CONTRIBUTING.md) (매니페스트 변경은 root mount 설치에 반영되지 않음, fail-silent 금지)
  - [`all/misc/network/OverrideCertificatePinningPatch.kt`](https://github.com/MorpheApp/morphe-patches/blob/main/patches/src/main/kotlin/app/morphe/patches/all/misc/network/OverrideCertificatePinningPatch.kt)
  - [`all/misc/debugging/EnableAndroidDebuggingPatch.kt`](https://github.com/MorpheApp/morphe-patches/blob/main/patches/src/main/kotlin/app/morphe/patches/all/misc/debugging/EnableAndroidDebuggingPatch.kt)
- morphe-patcher v2.9.0: `patch/PatchFunctions.kt`, `resource/coder/ArsclibResourceCoder.kt` (RAW vs FULL 모드), `extensions/InstructionExtensions.kt` (t 레지스터, 레지스터 자동 보정)

**커뮤니티 사례**
- [hxreborn `HermesVariantsPatch.kt`](https://github.com/hxreborn/morphe-patches/blob/main/patches/src/main/kotlin/app/morphe/patches/shared/misc/hermes/HermesVariantsPatch.kt)
- [hxreborn RN 핑거프린트](https://github.com/hxreborn/morphe-patches/blob/main/patches/src/main/kotlin/app/morphe/patches/shared/misc/reactnative/Fingerprints.kt)
- [fifix `HbcPrelude.kt`](https://github.com/fyfixCOM/fifix/blob/main/patches/src/main/kotlin/app/fifix/patches/HbcPrelude.kt) (HBC98 prelude, 버전 고정)
- [MarioZuccon/fantalab-morphe-patches](https://github.com/MarioZuccon/fantalab-morphe-patches) ("Disable CodePush (use embedded bundle)" 선행 패치 사례)

**라프텔 정적 분석** (3.124.0 / 3.123.0 `.apks`, 읽기 전용)
- 매니페스트: `scripts/analysis/manifest.py`로 재현할 수 있습니다.
- dex 클래스·메서드·문자열·호출 관계: `scripts/analysis/dexsearch.py`
- Hermes 헤더·문자열·디스어셈블: `scripts/analysis/hermes.py`, `hermesc -b -dump-bytecode`, `hbc-disassembler`
- 버전 차이: `scripts/analysis/diffapks.py`
