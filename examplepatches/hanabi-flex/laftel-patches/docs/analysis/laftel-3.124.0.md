# 라프텔 3.124.0 대상 앱 프로파일

패치 작업 전에 읽는 문서입니다. 정적 분석으로 확인한 사실과 그 근거, 훅 후보, 미해결 질문을 담습니다.

- 기준일: 2026-12-15. 입력: `apks/laftel.net.laftel-3.124.0.apks` (참고: `apks/laftel.net.laftel-3.123.0.apks`)
- 근거 표기: `[dex]` dex 정적 분석, `[manifest]` 디코딩한 AndroidManifest, `[hbc]` Hermes 번들(hermesc 덤프), `[zip]` 아카이브 구조, `[report]` 연구 보고서(Morphe 소스 기반)
- "(미검증)"은 정적 근거가 부족하거나 런타임 확인이 필요한 항목입니다. "(추정)"은 근거에서 유추한 해석입니다.
- 사실을 다시 뽑는 방법은 [README.md](README.md)의 "사실 재생성"을 보세요.
- 범위: UX, 개인정보·텔레메트리, 안정성·디버깅만 다룹니다. DRM 우회와 유료 멤버십·결제·이용권 검증 우회는 범위 밖이며 이 문서에서 다루지 않습니다.
- 앱 안의 키·토큰(react-native-keys 블롭, Facebook client token, Braze key, Sentry DSN 키, Kakao 앱 키 등)은 이 문서에 적지 않습니다.

## 0. 먼저 알아야 할 것 (요약)

1. **로직 대부분은 Hermes JS(HBC v98)에 있습니다.** dex는 RN 호스트, 1st-party 네이티브 모듈(플레이어·다운로드·CodePush·Engage 등), SDK입니다.
2. **1st-party 클래스는 난독화되지 않았습니다** (117개). `laftel.net.*`, `net.laftel.player.*`, `com.laftelteam.codepush.*`, `laftel.net.laftel.{MainActivity,MainApplication,BuildConfig}`. 핑거프린트 앵커로 우선 씁니다.
3. **나머지는 R8로 강하게 난독화됐습니다.** RN 프레임워크 일부(`ReactPackage` → `Lcom/facebook/react/r;`)까지 이름이 바뀌었습니다. 짧은 이름(`Lad/b;`, `LUh/s;`, `LB/y0;`)은 핑거프린트에 쓰지 않습니다.
4. **자체 CodePush OTA가 있습니다** (`LaftelCodePush`). OTA 번들이 APK 안의 `assets/index.android.bundle`보다 우선할 수 있으므로, JS 번들 패치 전에 "내장 번들 고정"이 필요합니다 (§7, §12).
5. **APK 서명 자체 검사는 없습니다.** 대신 `LaftelCodecInfo.getDeviceIntegrity`가 Android Key Attestation으로 부트로더·Verified Boot 상태를 JS에 보고합니다 (§8).
6. **재서명하면** Google/Kakao/Facebook 로그인, Play Billing, App Links 자동 검증이 깨질 수 있습니다. 기기에서 확인하기 전까지 고장으로 간주합니다 (§9).
7. **3.123.0 → 3.124.0은 사실상 JS만 바뀐 릴리스**였습니다. dex 코드와 난독화 이름은 동일했습니다(직접 검증, §10). 연구 보고서의 "dex 전체 재컴파일" 해석은 틀렸습니다. 그래도 다음 릴리스에서 이름이 유지된다는 보장은 없습니다.
8. 출력 APK는 **arm64-v8a 전용**이고, Morphe는 **API 26 이상**만 지원합니다.

### 연구 보고서 대비 정정 사항

| 기존 주장 (laftel-recon 등) | 정정 | 근거 |
|---|---|---|
| dex 3개가 매 릴리스 전체 재컴파일됨, 난독화 핑거프린트가 패치 버전 사이에서도 깨짐 | 3.123→3.124에서 클래스·메서드·문자열 수 동일, 표본 난독화 이름 동일. 바이트 차이는 헤더 체크섬, versionName/Code 상수, 리소스 ID 상수, react-native-keys 암호문 1개(문자열 인덱스 이동) | `[dex]` 바이트·문자열 diff (§10) |
| `libdlplayer.so` = 플레이어/DRM | dotLottie 플레이어 라이브러리 (`dotlottie` 문자열 93회, Widevine/MediaDrm 0회) | `[zip]` arm64 split 문자열 검사 |
| Hermes 헤더 segmentID 19, debugInfoOffset 769, flags 0x7c | hermesc 기준: Segment ID 0, StringSwitchImm count 19, Function source count 769 | `[hbc]` `hermesc -b -dump-bytecode` (critic C5) |
| 1st-party 무결성 관련 코드 없음 | APK 서명 검사는 없음. 그러나 기기 무결성(Key Attestation) 보고 기능 있음 | `[dex]` `LTh/i;` 문자열 (§8) |
| PallyCon/Doverunner 흔적 없음 | SDK 클래스는 없음. 오프라인 키 요청에 `pallycon-customdata-v2` 헤더 사용 | `[dex]` `DownloaderModule.requestOfflineKey` 문자열 |
| split을 먼저 병합해야 함 | Morphe(ApkMerger)가 `.apks`를 직접 병합하고 split 관련 매니페스트 속성을 정리함 | `[report]` critic C1, build-tooling §3.2 |
| `EngageModule`, `VolumeModule` JS 이름 미상 | `EngagePublisher`, `Volume` | `[dex]` `getName()` 문자열 |
| `com.facebook.react.*`는 비난독화 | 공개 API 일부만 유지. `ReactPackage`, `ReactActivityDelegate`(추정), `MainReactPackage`(추정)는 `Lcom/facebook/react/{r,k,d};`로 바뀜 | `[dex]` 클래스 목록 |

## 1. 식별 정보

| 항목 | 값 | 근거 |
|---|---|---|
| 패키지 | `laftel.net.laftel` | `[manifest]` |
| 앱 이름 (런처) | 라프텔 (`@string/app_name`) | `[manifest]` |
| 패치 대상 | **3.124.0**, versionCode **4194491** | `[manifest]` |
| 참고 버전 | 3.123.0, versionCode 4194490 (Compatibility에 넣지 않음) | `[manifest]` |
| SDK | minSdk 24, targetSdk 36, compileSdk 36 (platformBuildVersionName 16) | `[manifest]` |
| 런타임 | React Native **0.86.2** (New Architecture, bridgeless), Expo SDK **57** (expo-modules-core 57.0.19) | `[dex]` `ReactNativeVersion` 상수, `assets/app.config` |
| JS 엔진 | Hermes V1, 바이트코드 **v98**, Hermes 버전 문자열 `250829098.0.16` | `[hbc]`, `libhermesvm.so` |
| 주요 라이브러리 버전 | OkHttp 5.3.2, Play Billing 8.3.0, Play Integrity 1.3.0, Play Review 2.0.1, Engage core 1.5.11, GMS `12451000` | `[dex]`, `[manifest]` meta-data |
| 서명 인증서 SHA-256 | `8cdf46afefacca09429e6700538fdec1268bd717b4a3fdf37b7b3046eac08990` (3.123.0과 동일) | `[zip]` base.apk v2(`0x7109871a`)·v3(`0xf05368c0`) 블록 |
| 서명 방식 | base.apk: v2+v3, **v1 없음**. 서명 블록에 source-stamp-v2, play-metadata도 있음. split: `META-INF/BNDLTOOL.RSA`(같은 인증서) | `[zip]`, `apkinfo.py` |
| Play source stamp | `stamp-cert-sha256`, `com.android.stamp.*` meta-data. 병합 시 제거됨, 강제 검사 아님 | `[zip]`, `[report]` |
| 앱 아이콘 색 | `0x816BFF` (`Constants.kt`에 기록됨) | `Constants.kt` |

### 입력 번들 형식

| 파일 | 만든 도구 | 엔트리 압축 | 메타 파일 |
|---|---|---|---|
| `laftel.net.laftel-3.124.0.apks` | SAI | STORED | `meta.sai_v1.json`, `meta.sai_v2.json`, `icon.png` |
| `laftel.net.laftel-3.123.0.apks` | Swift Backup | DEFLATED | `meta.swiftbackup_v1.json`, `meta.sai_v2.json` |

둘 다 Morphe가 직접 받습니다. `SplitArchive`는 루트의 `*.apk`만 쓰고 메타 파일은 무시합니다 `[report]`.

| split (3.124.0) | 크기 (bytes) | 내용 |
|---|---|---|
| `base.apk` | 56,549,470 | dex 3개, `assets/index.android.bundle`, `resources.arsc`, 기본 리소스 |
| `split_config.arm64_v8a.apk` | 50,065,007 | `lib/arm64-v8a/*.so` 42개 (다른 ABI 없음) |
| `split_config.xxhdpi.apk` | 3,781,889 | xxhdpi 드로어블 |
| `split_config.ko.apk` / `split_config.ja.apk` | 49,561 / 53,657 | 언어 리소스 |

### base.apk 주요 엔트리

| 엔트리 | 압축 | 크기 | 데이터 오프셋 정렬 |
|---|---|---|---|
| `assets/index.android.bundle` | STORED | 13,362,336 | 4바이트 정렬 |
| `classes.dex` / `classes2.dex` / `classes3.dex` | STORED | 10,528,208 / 9,484,960 / 4,338,516 | 4바이트 정렬 |
| `resources.arsc` | STORED | 1,043,924 | 4바이트 정렬 |
| `lib/arm64-v8a/*.so` (arm64 split) | 전부 STORED | 42개 | 원본은 4K·16K 모두 정렬. `extractNativeLibs=false`이므로 패치 후에도 유지 필요 |

패치 후 `check_apk.py`로 번들 STORED·4바이트 정렬, `.so` STORED·페이지 정렬(4K/16K)을 확인합니다.

## 2. 아키텍처

```
MainApplication (Application, ReactApplication)
  onCreate: 폰트 등록 → SoLoader.init → DefaultNewArchitectureEntryPoint.load()
            → WebView.setWebContentsDebuggingEnabled(Z) → 알림 채널 → 다운로드 매니저 초기화(추정)
            → KeysModule.getSecureFor("BRAZE_ANDROID_API_KEY"/"BRAZE_ENDPOINT") → Braze.configure
            → Braze IAM 리스너(laftel.net.braze.BrazeInAppMessageManager) → EngageWorker.registerPeriodic
  getReactHost(): lazy → (R8 병합 람다 LB/y0;) → CodePush 경로 결정
            → expo.modules.ExpoReactHostFactory.getDefaultReactHost(...)
            → ExpoReactHostDelegate.getJsBundleLoader(): createFileLoader(OTA 파일) 또는 createAssetLoader("assets://" + 에셋 경로(추정))
MainActivity (ReactActivity, singleTask, portrait, PiP 지원)
  ↓
Hermes VM: index.android.bundle (HBC v98, Metro 단일 번들, CJS 모듈 0)
  ↓ JSI
TurboModules (Native*Spec)  |  Expo Modules (Kotlin, definition())  |  Nitro Modules (C++/JSI)
  ↓
1st-party Java/Kotlin (플레이어, 다운로드, DRM, CodePush, Engage)  +  SDK (Braze, Firebase, Sentry, AppsFlyer, Kakao, Facebook, Adison …)
```

- `MainApplication.onCreate()` 호출 순서는 `[dex]` 호출 목록에서 읽은 것입니다. `setWebContentsDebuggingEnabled`의 인자 값은 확인하지 않았습니다 (미검증).
- JS 저장소: MMKV (`com.tencent.mmkv.MMKV`, `com.margelo.nitro.mmkv.*`, `libmmkv.so`, `libNitroMmkv.so`). AsyncStorage도 있습니다.
- Nitro Modules: 61 클래스(`com.margelo.nitro.*`: core, backgroundtimer, mmkv, unistyles). JSI로 바로 붙어 dex 훅이 어렵습니다.
- 렌더링·UI: Skia(`librnskia.so`), Reanimated/Worklets, Gesture Handler, RN Screens, react-native-svg, Unistyles, dotLottie.
- 네이티브 라이브러리 42개 (arm64 split): `libhermesvm.so`, `libreactnative.so`, `libappmodules.so`, `libjsi.so`, `libfbjni.so`, `libexpo-modules-core.so`, `libreact-native-keys.so`(~6 MB), `libmmkv.so`, `libNitro{Modules,Mmkv,BackgroundTimer}.so`, `librnskia.so`, `libreanimated.so`, `libworklets.so`, `libunistyles.so`, `libsentry*.so`(3), `libcrashlytics*.so`(4), `libdlplayer.so`(dotLottie), `libdotlottie_player.so`, 이미지 코덱 등.

### R8 난독화 통계 (3.124.0)

| 항목 | 값 |
|---|---|
| dex | 3개, 모두 dex v037. classDef 9,887 / 9,832 / 3,046 = **22,765** 클래스 |
| 고유 문자열 | 126,881 |
| 단순 이름 3자 이하 클래스 | 14,141 |
| 모든 세그먼트가 2자 이하인 패키지에 있는 클래스 | 9,569 (패키지 921개: `Se/`, `H9/`, `Z2/`, `ya/` …) |
| 소스 마커 | 모든 클래스 `r8-map-id-4b4cac26…` (3.123.0과 같은 map id) |
| 모드 | R8 full-mode (추정: 공개 인터페이스인 `ReactPackage`까지 리네임됨) |

- 비난독화 영역: 1st-party 117 클래스, RN `Native*Spec`·TurboModule 클래스, RN 브리지 공개 타입(`Promise`, `ReactApplicationContext`, `ReactContextBaseJavaModule`, `ReactActivity`, `ReactHost`, `JSBundleLoader`, `OkHttpClientProvider` 등), RN 모듈 메서드(리플렉션으로 호출되므로 유지), Expo 모듈 클래스명 대부분, OkHttp 공개 API, Android SDK.
- 부분 난독화: Media3 내부(`LS1/C;`, `LJ1/*;`, `Lk2/h;` 등), Expo 내부 헬퍼(`Lexpo/modules/asset/a;`), Firebase/Facebook 일부(`FacebookSdk`, `FirebasePerformance`는 원래 이름으로 존재하지 않음).
- 1st-party 안에서도 Kotlin 합성 메서드는 짧은 이름입니다: `MainActivity.e(Z)V`, `CookieModule.a/b/c`, `NavigationBarModule.a`. 앵커로 쓰지 않습니다.

## 3. 안정 앵커 vs 불안정 코드

### 3.1 안정 앵커 (핑거프린트에 사용)

| 영역 | 디스크립터 / 메서드 | 비고 |
|---|---|---|
| 앱 진입 | `Llaftel/net/laftel/MainApplication;->onCreate()V` | `sharedExtensionPatch`가 index 0에 `Utils.setContext` 주입 |
| | `Llaftel/net/laftel/MainApplication;->getReactHost()Lcom/facebook/react/ReactHost;` | lazy 값 반환만 함 |
| | `Llaftel/net/laftel/MainActivity;->onCreate(Landroid/os/Bundle;)V`, `onResume()V`, `onNewIntent(Landroid/content/Intent;)V`, `onDestroy()V`, `onConfigurationChanged(Landroid/content/res/Configuration;)V` | `definingClass`는 전체 디스크립터로 씁니다. `"MainActivity;"`만 쓰면 ENDS_WITH 비교라 `Lcom/facebook/CustomTabMainActivity;`도 걸립니다 |
| | `Llaftel/net/laftel/MainActivity;->onPictureInPictureModeChanged(ZLandroid/content/res/Configuration;)V`, `onPictureInPictureUiStateChanged(Landroid/app/PictureInPictureUiState;)V` | PiP |
| CodePush | `Lcom/laftelteam/codepush/CodePushModule;->downloadBundle(Ljava/lang/String;Ljava/lang/String;Lcom/facebook/react/bridge/Promise;)V` | 인자: url, version |
| | `->applyBundle(Ljava/lang/String;Ljava/lang/Boolean;Lcom/facebook/react/bridge/Promise;)V` | 인자: version, Boolean |
| | `->getBundleList(Lcom/facebook/react/bridge/Promise;)V`, `->deleteBundle(Ljava/lang/String;Lcom/facebook/react/bridge/Promise;)V`, `->restartApp(Lcom/facebook/react/bridge/Promise;)V`, `->rollbackToOriginBundle(Lcom/facebook/react/bridge/Promise;)V`, `->getName()Ljava/lang/String;` | `NativeCodePushSpec`에 같은 추상 메서드 |
| RN 호스트 | `Lexpo/modules/ExpoReactHostFactory;->getDefaultReactHost(Landroid/content/Context;Ljava/util/List;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Lcom/facebook/react/runtime/JSRuntimeFactory;ZLcom/facebook/react/runtime/BindingsInstaller;)Lcom/facebook/react/ReactHost;` | static. String 3개는 Expo 소스 기준 jsMainModulePath, jsBundleAssetPath, jsBundleFilePath 순서 (미검증) |
| | `Lexpo/modules/ExpoReactHostFactory$ExpoReactHostDelegate;->getJsBundleLoader()Lcom/facebook/react/bridge/JSBundleLoader;` | 파일/에셋 로더 최종 선택 지점. dex 문자열은 `"assets://"`뿐 (경로는 런타임에 붙임) |
| | `Lcom/facebook/react/bridge/JSBundleLoader;->createAssetLoader(Landroid/content/Context;Ljava/lang/String;Z)…`, `->createFileLoader(Ljava/lang/String;)…` | static 래퍼 (주입 코드에서 호출용). `getJsBundleLoader()`는 static이 아니라 `Lcom/facebook/react/bridge/JSBundleLoader$Companion;->createAssetLoader/createFileLoader`를 호출하므로 `methodCall` 필터는 `$Companion`을 겨냥 |
| 네트워크 | `Lcom/facebook/react/modules/network/OkHttpClientProvider;->createClientBuilder(Landroid/content/Context;)Lokhttp3/OkHttpClient$Builder;` 외 `createClient*`, `setOkHttpClientFactory(Lcom/facebook/react/modules/network/OkHttpClientFactory;)V`, `getOkHttpClient()` | JS `fetch`/XHR 경로 |
| | `Lcom/facebook/react/modules/network/NetworkingModule$Companion;`, `NetworkingModule$CustomClientBuilder;` | custom client builder |
| 플레이어 | `Lnet/laftel/player/LaftelPlayerView;` 메서드: `applyTrackSelection(Lnet/laftel/player/PlaybackConfig;)V`, `updateKeepScreenOn()V`, `updatePictureInPictureParams()V`, `ensureMediaSessionController()V`, `emitProgress()V`, `handleEnded()V`, `pause(Ljava/lang/String;)V` 등 | Expo View. 범위 밖 메서드는 §5 |
| | `Lnet/laftel/player/PlaybackConfig;` getter: `getQuality()`, `getMaxQuality()`, `getNativeTextTrackLanguage()`, `getNativeTextTrackAutomatic()`, `getOsMediaControls()` | JS에서 받은 재생 설정 |
| | `Lnet/laftel/player/LaftelClipView;->buildPlayer(Lnet/laftel/player/ClipBufferConfig;L…;)V` | 숏폼 플레이어. 두 번째 인자 타입은 난독화 → `"L"` |
| Engage | `Llaftel/net/engage/EngageGate;->isEnabled()Z` | 원격 플래그 `engage_sdk_enabled` |
| | `Llaftel/net/engage/EngageWorker$Companion;->registerPeriodic(Landroid/content/Context;)V`, `enqueue(…)V`, `cancel(…)V` | WorkManager `engage_publish` |
| | `Llaftel/net/engage/api/LaftelApiClient;` (`getContinueWatching`, `getPlayhistory`, `getWishItems`, `isAllowedHost`, `getApiHost` …) | 자체 OkHttpClient |
| Braze | `Llaftel/net/braze/BrazeInAppMessageManager;->beforeInAppMessageDisplayed(Lcom/braze/models/inappmessage/IInAppMessage;)Lcom/braze/ui/inappmessage/InAppMessageOperation;` | 인앱 메시지 표시 여부 |
| SDK RN 모듈 | `Lio/sentry/react/RNSentryModule;->initNativeSdk(Lcom/facebook/react/bridge/ReadableMap;Lcom/facebook/react/bridge/Promise;)V`, `closeNativeSdk(…)` | Sentry 네이티브 초기화 |
| | `Lio/invertase/firebase/analytics/ReactNativeFirebaseAnalyticsModule;->logEvent(Ljava/lang/String;Lcom/facebook/react/bridge/ReadableMap;Lcom/facebook/react/bridge/Promise;)V`, `setAnalyticsCollectionEnabled(Ljava/lang/Boolean;Lcom/facebook/react/bridge/Promise;)V`, `setConsent(…)` | |
| | `Lcom/appsflyer/reactnative/RNAppsFlyerModule;->initSdkWithPromise(Lcom/facebook/react/bridge/ReadableMap;Lcom/facebook/react/bridge/Promise;)V`, `initSdkWithCallBack(…)`, `startSdk()V`, `logEvent(…)`, `stop(ZLcom/facebook/react/bridge/Callback;)V`, `anonymizeUser(…)` | |
| | `Lorg/wonday/orientation/OrientationModule;->lockToPortrait()V`, `lockToLandscape()V`, `unlockAllOrientations()V` | 화면 방향 |

**문자열 앵커** (`string("…")` 필터 후보, 3.123.0에도 존재):

| 문자열 | 쓰는 메서드 (3.124.0) | 용도 |
|---|---|---|
| `LaftelCodePush` | `CodePushModule.getName`, `NativeCodePushSpec.getName`, 그리고 난독화 패키지 등록 코드 `LAe/o;->getReactModuleInfos()`, `LCe/c;->getModule(…)` | 모듈 이름. 문자열만으로는 유일하지 않으므로 `definingClass`와 함께 사용 |
| `CodePushPrefs`, `useOriginalBundle`, `appVersion` | `Lad/b;-><init>(Landroid/content/Context;)V` | CodePush SharedPreferences |
| `bundle/assets/index.android.bundle`, `Failed to update bundle: `, `Unzip bundle not found` | `LB/y0;->invoke()` (R8 병합 람다) | OTA 번들 경로. 이 메서드는 거대한 switch라 주입 지점으로 부적합 |
| `assets/index.android.bundle` | `Lad/b;->f()Z` | OTA 디렉터리 안 번들 존재 확인 |
| `/archive.zip`, `Extraction path is outside of target directory: `, `Zip file is not exist or empty: ` | `Lad/b;->i(…)` | OTA 압축 해제 |
| `engage_sdk_enabled`, `Engage publishing disabled by remote feature flag` | `EngageGate.isEnabled` | |
| `laftel.integrity.`, `1.3.6.1.4.1.11129.2.1.17` | `LTh/i;->invokeSuspend` | Key Attestation (범위 밖) |
| `pallycon-customdata-v2` | `DownloaderModule.requestOfflineKey` | 오프라인 라이선스 (범위 밖) |

### 3.2 불안정 코드 (핑거프린트 금지)

| 3.124.0 이름 | 역할 (추정 포함) | 찾는 법 |
|---|---|---|
| `Lad/b;` | CodePush 번들 매니저 (`CodePushPrefs`, 다운로드·압축 해제·목록) | `strxref "^CodePushPrefs$"` |
| `Lad/c;` | CodePush 이벤트 매니저 (`CodePushModule.access$getCodePushEventManager$p`) | `CodePushModule` 메서드 시그니처 |
| `Lad/d;` | 다운로드(`java.net.URL`), 압축 엔트리 수 확인, 디렉터리 복사. 이벤트 `DownloadProgressDidChange` | `strxref "DownloadProgressDidChange"` |
| `LB/y0;` | R8 병합 람다. ReactHost 생성, CodePush 경로 결정, 그 외 무관한 람다 다수 | `callers "ExpoReactHostFactory;->getDefaultReactHost"` |
| `LUh/s;` / `LUh/m;` / `LTh/d;` | Expo 모듈 `LaftelPlayer` / `LaftelClip` / `LaftelCodecInfo` | `strxref "^LaftelPlayer$"` 등 |
| `LMh/c;`, `LMh/f;` | 다운로드 매니저 헬퍼 (`MainActivity.onDestroy`, `MainApplication.onCreate`에서 호출) | 호출 지점 |
| `Lcom/facebook/react/k;` / `r;` / `d;` | `ReactActivityDelegate`(추정) / `ReactPackage` / `ReactPackage` 구현(추정) | `methods`, 구현 클래스 |
| `Lcom/google/common/util/concurrent/i;` 등 | 이름은 원래 패키지 같지만 R8이 재배치한 클래스 | 패키지명만 보고 믿지 말 것 |

위 이름은 3.123.0에서도 같았습니다(§10). 그래도 네이티브 코드가 바뀌는 릴리스에서는 재배정될 수 있으므로 쓰지 않습니다. 난독화 메서드를 겨냥할 때는 그 안의 고유 문자열이나 비난독화 타입 호출(`methodCall`)로 묘사하고, 시그니처의 난독화 타입은 `"L"`로 적습니다.

## 4. 1st-party 네이티브 모듈과 Expo 모듈

### 4.1 RN 네이티브 모듈 (Java 클래스 → JS 이름)

| Java 클래스 | JS 이름 (`getName()`) | 종류 | 주요 메서드 | 범위 |
|---|---|---|---|---|
| `com.laftelteam.codepush.CodePushModule` (← `CodePushSpec` ← `NativeCodePushSpec`) | `LaftelCodePush` | TurboModule | downloadBundle, applyBundle, getBundleList, deleteBundle, restartApp, rollbackToOriginBundle | 대상 (고정용) |
| `laftel.net.drm.NativeWidevineModule` (← `NativeWidevineSpec`) | `NativeWidevine` | TurboModule | provision, isWidevineProvisioningNeeded, getMetrics, 상수 `isSupported` | **범위 밖** |
| `laftel.net.cookie.CookieModule` | `CookieManager` | 브리지 모듈 | getCookies, setCookie, clearCookie, clearAllCookies | 대상 |
| `laftel.net.downloader.DownloaderModule` | `LocalPlayback` | 브리지 모듈 | addDownloadRequests, cancel, delete, deleteAll, removeDownloadsExcept, getOfflineKey | 다운로드 UX만. 오프라인 키는 범위 밖 |
| `laftel.net.adison.AdisonModule` | `Adison` | 브리지 모듈 | initialize, uid, presentOfferwall, isOfferwallOpen, setServer, setTesterEnabled, printDebugLog | 대상 |
| `laftel.net.braze.InAppMessageModule` | `InAppMessageModule` | 브리지 모듈 | setDisplayOption(`DISPLAY_NOW`/`DISPLAY_LATER`/`DISCARD`), requestDisplayInAppMessage, getCurrentDisplayOption | 대상 |
| `laftel.net.engage.EngageModule` | `EngagePublisher` | 브리지 모듈 | isServiceAvailable, publishAll, publishContinuation, publishFeatured, publishRecommendation | 대상 |
| `laftel.net.navigationbar.NavigationBarModule` | `NavigationBar` | 브리지 모듈 | setNavigationBarColor(IZ, Promise) | 대상 |
| `laftel.net.volume.VolumeModule` | `Volume` | 브리지 모듈, LifecycleEventListener | getVolume(type, Promise), 이벤트 `volume_change` | 대상 |

- 1st-party ReactPackage: `laftel.net.braze.InAppMessagePackage`, `laftel.net.engage.EngagePackage` (`Lcom/facebook/react/r;` 구현). ReactPackage 구현체는 모두 10개입니다.
- 서비스·리시버: `laftel.net.downloader.LaftelDownloadService`(FGS dataSync), `net.laftel.player.PlaybackService`(FGS mediaPlayback), `laftel.net.engage.EngageBroadcastReceiver`(exported, 권한 `com.google.android.engage.REQUEST_ENGAGE_DATA`).

### 4.2 Expo 모듈

`expo.modules.kotlin.modules.Module` 하위 클래스는 22개입니다. 그중 1st-party 3개는 클래스명이 난독화됐고, `definition()` 안의 문자열로 식별합니다.

| 클래스 (3.124.0) | Expo 모듈 이름 | 정의 내용 | 범위 |
|---|---|---|---|
| `LUh/s;` | `LaftelPlayer` | View `net.laftel.player.LaftelPlayerView`. 이벤트 onCurrentItemChanged, onPlaybackStatus, onProgress, onPictureInPictureChanged 등. 함수 play, pause, seekTo, skipCurrentSegment, exitPictureInPicture | UX만 (자막·PiP·화면 켜짐 등) |
| `LUh/m;` | `LaftelClip` | View `net.laftel.player.LaftelClipView` (숏폼) | UX만 |
| `LTh/d;` | `LaftelCodecInfo` | getCodecMatrix(코덱·HDR·디스플레이 모드), getWidevineDeviceInfo, getDeviceIntegrity | **범위 밖** (DRM·무결성) |

기타 Expo 모듈 19개: asset, blur, constants, fetch(`ExpoFetchModule`), filesystem(+legacy), font(FontLoader, FontUtils), iap(`ExpoIapModule`), image, keepawake, lineargradient, pretext, storereview, stroketext, webview(`DomWebViewModule`), core 기본 모듈 3개(`CoreModule`, `JSLoggerModule`, `NativeModulesProxyModule`).

Expo 모듈 함수 본문은 `definition()` 안의 난독화 람다입니다. 이름 문자열은 `definition()`만 가리키므로, 동작을 바꾸려면 비난독화 View 클래스(`LaftelPlayerView` 등)나 JS 쪽을 겨냥합니다.

### 4.3 서드파티 RN 모듈 (요약)

`ReactContextBaseJavaModule`/`BaseJavaModule` 하위 112개(Spec 포함). RNShare, AppsFlyer(RN·PC), Braze, dotLottie, Facebook SDK(FBAccessToken/AppEventsLogger/AppLink/GraphRequest/Profile/Settings), Horcrux SVG, DeviceInfo, Nitro, HapticFeedback, Google Cast(`RNGC*`), AsyncStorage, Clipboard, NetInfo, RNCWebView, GoogleSignin, KeyboardController, react-native-keys(`Keys`), Skia, Reanimated/Worklets, Gesture Handler, Screens, SafeAreaContext, SendIntent, Orientation, RNSound, GetRandomValues, edge-to-edge, permissions, RN Kakao(core/share/social/user), Sentry, RN Firebase(app, analytics, config, crashlytics, fiam, installations, messaging, perf, utils), Notifee.

## 5. 주요 SDK

| 영역 | 구성 | 근거 | 패치 관점 |
|---|---|---|---|
| 플레이어 | AndroidX **Media3** ExoPlayer/UI(`androidx.media3.ui.PlayerView`)/session. 레거시 exoplayer2 없음. 오프라인 다운로드 `LaftelDownloadService` + `DownloadIndex` | `[dex]` | `LaftelPlayerView`의 UX 메서드만 대상 |
| DRM | Widevine. `NativeWidevineModule`(MediaDrm 프로비저닝, User-Agent `Laftel`), `LaftelPlayerView.retryWithWidevineL3`, `DrmConfig.getLicenseUrl/getHeaders`. PallyCon SDK 클래스는 없고 오프라인 키 요청에 `pallycon-customdata-v2` 헤더 | `[dex]` | **범위 밖** |
| 화면 캡처 방지 | `PlaybackConfig.getSecureSurface()` → `SurfaceView.setSecure(Z)` (`LaftelPlayerView.attachSurfaceOnce`, `LaftelClipView.buildPlayer`). 1st-party Activity 전역 `FLAG_SECURE` 없음 (Braze 옵션만 존재) | `[dex]` | **범위 밖** (콘텐츠 보호) |
| Cast | Google Cast (`com.reactnative.googlecast`, `ReconnectionService`, `MediaIntentReceiver`) | `[manifest]` | |
| 인앱 결제 | `expo-iap` (`expo.modules.iap.ExpoIapModule`) → OpenIAP (`dev.hyo.openiap.*`) → Play Billing 8.3.0 (`ProxyBillingActivity`/`V2`) | `[dex]`, `[manifest]` | **범위 밖** |
| 웹 결제 | Iamport/PortOne (`cdn.iamport.kr`, `service.iamport.kr`), `<queries>`의 국내 카드·은행·간편결제·본인인증·보안 앱 38개, Chromium PAY 인텐트 | `[hbc]`, `[manifest]` | **범위 밖** |
| 오퍼월 | Adison (`co.adison.offerwall`, 423 클래스, Activity 6개), NBT/AdPopcorn (`com.nbt.*`, 88 클래스, `adpopcorn` 스킴 query) | `[dex]`, `[manifest]` | |
| 광고 SDK | GMA 배너·전면 광고 클래스 없음. `AdvertisingIdClient`(AD_ID)만. `app.config`에 react-native-google-mobile-ads 설정과 `AD_MANAGER_APP=true` meta-data는 남아 있음 | `[dex]`, `[manifest]` | |
| 크래시·성능 | Sentry (RN + android core + NDK, `libsentry*.so`, replay·screenshot 지원). `io.sentry.auto-init=false` → JS가 `RNSentryModule.initNativeSdk`로 초기화. Firebase Crashlytics(수집 기본 off, NDK 라이브러리는 있음), Firebase Performance(on, `FirebasePerfUrlConnection` 계측) | `[manifest]`, `[dex]` | 텔레메트리 |
| 분석 | Firebase Analytics (수집 on, ad-id·SSAID 수집 on, 자동 화면 보고 off, consent 기본값 모두 granted), AppsFlyer (RN 모듈 + install referrer, 자체 루팅·Frida·Xposed 탐지 문자열), Facebook App Events (`FBAppEventsLoggerModule`) | `[manifest]`, `[dex]` | 텔레메트리 |
| 마케팅·푸시 | Braze (네이티브 초기화, 인앱 메시지, Content Cards, FCM 푸시), Firebase In-App Messaging, Firebase Messaging, Notifee | `[dex]`, `[manifest]` | 인앱 메시지 억제 후보 |
| 원격 설정 | Firebase Remote Config(`fetchAndActivate`, `getRemoteConfig`), Braze Feature Flags API 식별자(`getFeatureFlag*`, `refreshFeatureFlags`), JS `useFeatureFlag`, `FeatureFlagAdminSectionItem`, `featureFlagOverrideAtomFamily` | `[hbc]` 식별자 | 어떤 것이 실제 플래그 소스인지 미검증 |
| Google Engage | `laftel.net.engage.*`: 시청 이어보기·추천·찜 목록을 Play "Engage" 클러스터로 게시. 주기 작업 `engage_publish`, 원격 플래그 `engage_sdk_enabled` | `[dex]` | 개인정보 후보 |
| 소셜 로그인 | Kakao SDK (`com.kakao.sdk.*`, RN Kakao `net.mjstudio.rnkakao.*`), Facebook Login, Google Sign-In (`com.reactnativegooglesignin`, `SignInHubActivity`) | `[dex]`, `[manifest]` | 재서명 영향 (§9) |
| 시크릿 | react-native-keys (`com.reactnativekeysjsi.KeysModule.getSecureFor`, `libreact-native-keys.so`). 암호화 블롭은 dex 문자열, 복호화는 네이티브 | `[dex]` | **값을 추출·기록하지 않음** |
| 실시간 | Ably (JS 문자열) | `[hbc]` | |

## 6. 매니페스트

### 6.1 `<application>`

| 속성 | 값 | 의미 |
|---|---|---|
| `android:name` | `laftel.net.laftel.MainApplication` | |
| `extractNativeLibs` | **false** | `.so`를 APK에서 직접 로드. STORED·페이지 정렬 유지 필수. Morphe 병합은 이 값을 유지 `[report]` |
| `usesCleartextTraffic` | true | 평문 HTTP 허용 |
| `networkSecurityConfig` | **없음** | targetSdk 36이므로 사용자 CA를 신뢰하지 않음. MITM 프록시에는 NSC 추가 패치 필요 |
| `debuggable` | 없음 (release) | |
| `allowBackup` | false | `fullBackupContent`/`dataExtractionRules`는 AppsFlyer 규칙 |
| `largeHeap` | true | |
| `appComponentFactory` | `androidx.core.app.CoreComponentFactory` | |
| `theme` | `@style/SplashTheme` | |

`MainActivity`: exported, `launchMode=singleTask`, `screenOrientation=portrait`, `supportsPictureInPicture=true`, `resizeableActivity=true`, `configChanges=0x80000ff8`, `windowSoftInputMode=0x10`.

### 6.2 컴포넌트 수

| 종류 | 수 | 1st-party |
|---|---|---|
| activity | 28 | `MainActivity` (런처) |
| service | 21 | `LaftelDownloadService`(FGS dataSync), `PlaybackService`(FGS mediaPlayback) |
| receiver | 24 | `EngageBroadcastReceiver` (exported, Engage 권한 보호) |
| provider | 13 | 없음 (Sentry 3, Firebase/RN Firebase 3, FileProvider 계열 4, Facebook, Notifee, androidx.startup) |

### 6.3 권한·쿼리

- uses-permission 26개: INTERNET, 네트워크·Wi-Fi 상태, WAKE_LOCK, VIBRATE, POST_NOTIFICATIONS, RECEIVE_BOOT_COMPLETED, FOREGROUND_SERVICE(+DATA_SYNC, +MEDIA_PLAYBACK), SCHEDULE_EXACT_ALARM, READ(maxSdk 32)/WRITE_EXTERNAL_STORAGE, `com.android.vending.BILLING`, `com.google.android.gms.permission.AD_ID`, ACCESS_ADSERVICES_(ATTRIBUTION, AD_ID, TOPICS, CUSTOM_AUDIENCE), c2dm RECEIVE, install referrer, Samsung·Huawei 스토어 권한, ACCESS_NOTIFICATION_POLICY, BROADCAST_CLOSE_SYSTEM_DIALOGS(maxSdk 30), 자체 `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`.
- `<queries>`: 국내 결제·은행·보안 키패드 앱, 쇼핑 앱, KakaoTalk, Facebook, Play Store, Engage verify app. 인텐트: Chromium PAY, Billing BIND, AppsFlyer install referrer, `adison`/`adpopcorn`/`rcpi` 스킴, `https` VIEW.

### 6.4 딥링크

| 대상 | 스킴/호스트 |
|---|---|
| `MainActivity` (autoVerify) | `https://` `laftel.net`, `www.laftel.net`, `laftel.go.link`, `store.laftel.net` + 개발용 18개 (`store-dev`, `store-qa-{1..3}`, `store-feature-{1..3}`, `dev`, `qa-{1..5}`, `feature-{1..5}` `.laftel.net`) |
| `MainActivity` | `laftel://`, Kakao `kakao<앱키>://kakaolink` |
| `com.kakao.sdk.auth.AuthCodeHandlerActivity` | `kakao<앱키>://oauth` |
| `com.facebook.CustomTabActivity` | `fbconnect://cct.laftel.net.laftel` |

### 6.5 주요 meta-data (값은 필요한 것만)

- Firebase: analytics collection **on**, ad-id·SSAID collection on, automatic screen reporting off, default consent(analytics/ad storage, ad user data, ad personalization) 모두 true, Crashlytics collection **off**, Performance collection on, messaging auto-init on, in-app messaging auto collection on.
- `io.sentry.auto-init=false`, `com.google.android.engage.service.ENV=production`, `com.google.android.play.billingclient.version=8.3.0`.
- split 관련: `requiredSplitTypes=base__abi,base__density`, `com.android.vending.splits.required=true`, `com.android.vending.splits`. Morphe ApkMerger가 병합 시 이 속성들과 `com.android.stamp.*`를 제거합니다 `[report]`. 첫 패치 후 `manifest.py`로 확인하세요.
- 매니페스트를 바꾸는 패치는 리소스 전체 디코드(FULL 모드)를 일으키고 root(mount) 설치에는 반영되지 않습니다. 텔레메트리 meta-data 변경은 최후 수단입니다.

## 7. CodePush OTA

### 7.1 구성 요소

| 레이어 | 요소 | 근거 |
|---|---|---|
| JS | `CodePushService`/`useCodePushService`, `codePushModule`, `CodePushError`, `NativeCodepushEventEmitter`, `hasCodePushUpdate`, 플래그 `CODEPUSH_UPDATE_ENABLED`, `useCodePushUpdateEnabled`, `getCodePushUpdateEnabled`, `setCodePushUpdateEnabled`, `changeCodePushUpdateEnabled` | `[hbc]` 식별자 |
| JS 호스트 | `https://codepush.laftel.net`, `https://codepush.laftel.tv` (그 외 `github.com/laftel-team/code-push` 문자열) | `[hbc]` 문자열 |
| Java (유지) | `CodePushModule`, `CodePushSpec`, `NativeCodePushSpec`, `CodePushVerifier$Companion$ZipIntegrityException` | `[dex]` |
| Java (난독화) | `Lad/b;` 번들 매니저, `Lad/c;` 이벤트, `Lad/d;` 다운로드·압축, `LB/y0;` ReactHost 생성 람다 | `[dex]` |
| 저장 | SharedPreferences `CodePushPrefs` (키 `useOriginalBundle`, `appVersion`), 압축 해제 경로 `…/bundle/assets/index.android.bundle` (기준 디렉터리 미검증) | `[dex]` 문자열 |

### 7.2 흐름 (정적 근거 기반, 일부 추정)

1. JS가 CodePush 서버에 업데이트를 묻습니다 (추정: 앱 시작 시 자동인지 미검증).
2. `LaftelCodePush.downloadBundle(url, version)` → `Lad/d;`가 `java.net.URL.openConnection()`으로 `archive.zip`을 내려받습니다. Firebase Performance가 연결을 계측합니다. **RN OkHttp를 거치지 않습니다.**
3. `applyBundle(version, Boolean)` → `Lad/b;`가 압축을 풉니다. 경로 탈출 검사(`Extraction path is outside of target directory`)와 빈 파일 검사가 있습니다.
4. `restartApp()` 후 다음 시작 때 `MainApplication.getReactHost()`의 lazy 초기화(`LB/y0;`)가 OTA 번들 경로를 정하고, `ExpoReactHostFactory.getDefaultReactHost(…)`에 넘깁니다.
5. `ExpoReactHostDelegate.getJsBundleLoader()`가 파일 경로가 있으면 `createFileLoader`, 없으면 `createAssetLoader(…, "assets://index.android.bundle", …)`를 씁니다.
6. `appVersion`을 저장하는 것으로 보아, 앱 버전이 바뀌면 OTA 번들을 버리고 내장 번들로 돌아가는 것으로 보입니다 (추정).

### 7.3 무결성

- `ZipIntegrityException` 클래스는 남아 있지만 생성자를 호출하는 곳이 dex에 없습니다.
- `Lad/b;`, `Lad/d;`에서 `MessageDigest`나 `Signature` 호출을 찾지 못했습니다. 네이티브 쪽 서명·해시 검증은 관찰되지 않았습니다. JS 쪽 검증 여부는 미검증입니다.

### 7.4 패치 관점

- JS 번들 패치는 OTA가 적용되면 무시됩니다. 번들 패치 전에 **내장 번들 고정** 패치를 이름 없는 내부 패치로 먼저 만들고, 번들을 고치는 사용자 패치가 `dependsOn`으로 끌어오게 합니다. 후보는 §12 1~3행입니다.
- 원본 앱을 지우고 설치하면 기존 OTA 캐시도 함께 지워집니다.

## 8. 무결성·변조 방지 평가

| 검사 | 존재 | 위치 | 재서명 영향 |
|---|---|---|---|
| 1st-party APK 서명 검사 (`signatures`, `signingInfo`, `checkSignatures`, `hasSigningCertificate`, `getInstallerPackageName`) | 없음 | `laftel.*`, `net.laftel.*`, `com.laftelteam.*` 전체 스캔 0건 | 없음 |
| SDK의 서명 읽기 | 있음 | AppsFlyer, Facebook(`FacebookSignatureValidator`), GMS, Sentry, Braze. 자기 설정 확인용 | SDK 기능 일부 저하 가능 |
| Play Integrity API | 라이브러리 있음 (1.3.0) | 호출자는 AppsFlyer뿐 | 낮음 |
| 기기 무결성 보고 | **있음** | `LaftelCodecInfo.getDeviceIntegrity` → AndroidKeyStore EC 키(별칭 접두사 `laftel.integrity.`) 생성 → attestation 확장(OID `1.3.6.1.4.1.11129.2.1.17`)에서 bootloader(locked/unlocked), verifiedBoot, securityLevel 파싱 → JS가 `verifiedBoot` 읽음 | 로컬 파싱 값은 재서명과 무관. attestation 레코드에는 앱 서명 다이제스트도 들어가므로 서버가 체인을 검증한다면 재서명 앱을 구분할 수 있음 (미검증). **범위 밖** |
| 루팅·에뮬레이터 탐지 | SDK 소유 | AppsFlyer(su·frida·xposed), Sentry(test-keys/su), RNDeviceInfo `isEmulator`, Expo `EmulatorUtilities` | 앱 차단은 관찰되지 않음 |
| Hermes 번들 SHA-1 푸터 | release 런타임은 검사 안 함 | `HERMES_SLOW_DEBUG`에서만 `hashIsValid()` `[report]` | 길이를 바꾸지 않는 한 무관. 그래도 `hermesPatch`가 푸터를 재계산 |
| 인증서 피닝 | 선언 없음 | NSC 없음. OkHttp `CertificatePinner` 클래스는 있으나 앱 사용은 관찰 안 됨 (전수 확인은 미검증) | |
| CodePush 검증 | 약함 | §7.3 | |
| Play source stamp | 정보용 | 병합 시 제거 | 없음 |
| DRM 보안 수준 | 기기 속성 | Widevine L1/L3, secure surface | APK와 무관. **범위 밖** |

결론: 재서명한 APK를 막는 1st-party 게이트는 없습니다. 런타임 위험은 CodePush 덮어쓰기, 서명 인증서에 묶인 외부 서비스(§9), 기기 무결성 보고의 서버 측 활용(미검증)입니다.

## 9. 재서명 위험과 기기 전제 조건

### 9.1 서명 인증서에 묶인 기능 (모두 기기 확인 전까지 "고장"으로 간주)

| 기능 | 예상 영향 | 이유 |
|---|---|---|
| Google 로그인 | `DEVELOPER_ERROR`(10) 가능성 높음 | GMS가 다른 프로세스에서 호출 앱의 인증서를 확인 |
| Kakao 로그인·공유 | 실패 가능 | Kakao 개발자 콘솔에 등록된 키 해시와 불일치 |
| Facebook 로그인 | 실패 가능 | 키 해시 확인 |
| Play Billing 구매 | 실패 가능 (미검증) | Play 측 앱 서명·설치 출처 확인과 서버 영수증 검증에 따라 다름 |
| Firebase(인증서 제한 API 키), FCM, Braze 푸시 | 일부 실패 가능 (미검증) | API 키 제한 설정에 따라 다름 |
| App Links (`autoVerify`) | 링크가 앱 대신 브라우저로 열릴 가능성 높음 (추정) | `assetlinks.json`은 원본 인증서 지문 기준 |
| Play 스토어 자동 업데이트 | 서명 불일치로 업데이트 불가 | Play 설치본과 다른 서명 |

- 완화책 후보: morphe-patches-library의 `spoofSignaturePatch`("Spoof signature", `default = false`). 앱 프로세스 안의 `getPackageInfo`/`getInstalledPackages`만 속입니다. GMS나 KakaoTalk 앱이 자기 프로세스에서 하는 검사는 고칠 수 없습니다. 매니페스트 meta-data `app.morphe.ORIGINAL_SIGNATURE`를 추가하므로 리소스 FULL 디코드가 일어납니다. 이전에 패치되었거나 unsplit된 입력이면 예외를 던집니다. Morphe 내부 병합 `.apks`에서의 동작은 미검증입니다 `[report]`.
- 서명 키는 항상 같은 keystore(`tools/morphe-desktop/morphe-data/morphe.keystore`)를 씁니다. 키가 바뀌면 다시 삭제 후 설치해야 합니다.

### 9.2 기기 전제 조건

| 조건 | 확인 방법 |
|---|---|
| arm64-v8a 기기 (출력 APK에 다른 ABI 없음) | `adb shell getprop ro.product.cpu.abi` |
| Android API 26 이상 (Morphe `MIN_SUPPORTED_SDK = 26`; 앱 자체 minSdk는 24) | `adb shell getprop ro.build.version.sdk` |
| USB 디버깅 켜짐, 기기 하나만 연결 또는 `-Serial` 지정 | `adb devices` |
| 원본 앱 삭제: 서명이 달라 덮어쓰기 불가 (`INSTALL_FAILED_UPDATE_INCOMPATIBLE`). **삭제하면 로그인·다운로드·설정·OTA 캐시가 모두 지워짐. 사용자 확인 필수** | `install.ps1 -UninstallFirst` |
| 보조 프로필(보안 폴더, 업무 프로필)에 설치된 사본도 설치를 막음 | `adb shell pm list users` 후 `adb shell pm list packages --user <id> laftel.net.laftel` |
| Play 스토어에서 라프텔 자동 업데이트 끄기 | 기기 설정 |
| 재생 확인은 Widevine 지원 기기에서. 보안 수준은 기기 속성 | |

## 10. 3.123.0 → 3.124.0 diff와 핑거프린트 안정성

### 10.1 split별 변경 (CRC 기준)

| split | 변경 | 추가/삭제 |
|---|---|---|
| base.apk | `AndroidManifest.xml`, `assets/dexopt/baseline.prof`, `assets/index.android.bundle`(13,363,260 → 13,362,336), `classes{,2,3}.dex`(크기 동일), `res/drawable/tag_base_button.xml`, `resources.arsc` | + `assets/modules.json`(`{}`), + guest profile 드로어블 |
| arm64_v8a | `libreact-native-keys.so`(+200 B), `libunistyles.so`(+696 B), 서명 파일 | 나머지 40개 `.so` 바이트 동일 |
| xxhdpi | `resources.arsc`, 서명 파일 | + 멤버십 프로모션 배너 드로어블 6개(`src_screens_mymain_assets_membershipbanner*`), − 게스트 이미지 1개 |
| ko / ja | 매니페스트·서명 파일만 | 문자열 리소스 동일 |

### 10.2 dex 상세 (직접 검증)

| dex | 클래스/메서드/문자열 수 | 바이트 차이 | 원인 |
|---|---|---|---|
| classes.dex | 9,887 / 65,277 / 69,354 (동일) | 33 B | 헤더 체크섬·서명, 리소스 ID 상수(`0x7f08…`, 드로어블 추가로 밀림) |
| classes2.dex | 9,832 / 63,600 / 54,229 (동일) | 약 1.48 MB | 긴 base64 문자열 1개 교체(react-native-keys 암호문으로 추정, 값 비기록) → 정렬된 문자열 인덱스가 1씩 밀림. 코드 의미는 동일 |
| classes3.dex | 3,046 / 25,758 / 25,466 (동일) | 26 B | 헤더, `"3.123.0"` → `"3.124.0"`, versionCode 상수(BuildConfig 인라인) |

- `diffapks.py` 결과: 클래스 22,765개 동일(추가·삭제 0), 메서드 시그니처 집합이 바뀐 클래스 0, 1st-party 117개 동일, 문자열 풀 변경은 2쌍(버전 문자열, 524자 암호문)뿐입니다.
- 표본 난독화 이름(`LUh/s;`, `LUh/m;`, `LTh/d;`, `Lad/b;`, `LB/y0;`)도 두 버전에서 같은 역할의 클래스를 가리킵니다. R8 map id도 같습니다.
- Hermes 번들은 새로 컴파일됐습니다: sourceHash `b7ff40ed7973e0b567187163105c364ab328b18c` → `1d7110a2dc8cd160dd24d79c9932c5bca74d901d`, functionCount 52,966 → 52,857, stringCount 55,059 → 55,166.

### 10.3 의미

- 3.124.0은 **JS 전용 릴리스 + 키 회전**입니다. 사용자에게 보이는 변화는 My 화면의 멤버십 프로모션 배너입니다.
- 이 쌍은 네이티브 코드가 바뀌는 릴리스에서 난독화 이름이 얼마나 유지되는지 알려주지 않습니다. 규칙은 그대로입니다: 난독화 이름 금지, 비난독화 앵커와 문자열 우선.
- **Hermes 패턴은 매 릴리스 다시 도출해야 합니다.** 함수 수와 문자열 ID가 바뀌었습니다.
- versionName/versionCode 문자열·리터럴은 버전마다 바뀌므로 핑거프린트에 쓰지 않습니다.
- 새 버전을 추가할 때마다 모든 핑거프린트를 `patch.ps1 -Validate`로 확인합니다 (`laftel-version-bump` 스킬).

### 10.4 Hermes 번들 헤더 (3.124.0, hermesc 기준)

| 필드 | 값 |
|---|---|
| Bytecode version | 98 (magic `C6 1F BC 03 C1 03 19 1F`) |
| Source hash | `1d7110a2dc8cd160dd24d79c9932c5bca74d901d` |
| File length | 13,362,336 (파일 크기와 같음) |
| Function count / String count | 52,857 / 55,166 |
| identifierCount / overflowStringCount / stringStorageSize | 30,582 / 1,163 / 2,441,092 (`hermes.py header`) |
| RegExp count / BigInt count / String Kind Entry count | 678 / 0 / 3 |
| StringSwitchImm count / Segment ID | 19 / 0 |
| CommonJS module count / Function source count | 0 / 769 |

- 디스어셈블: `hermesc -b -dump-bytecode` (`-b` 필수). hermesc는 편집한 `.hasm`을 다시 조립하지 못합니다.
- 디컴파일(읽기 전용): `hermes-dec` 0.1.8 `hbc-decompiler`. v98은 "formally supported"가 아니라는 경고가 나오고 `hbc-file-parser`는 정규식 opcode에서 멈춥니다.
- 패치 규칙: 같은 길이 교체만, 패턴은 번들에서 유일, 짧은 교체는 0x00(`Unreachable`)으로 채워짐. 자세한 내용은 [../react-native-hermes.md](../react-native-hermes.md).

## 11. 네트워크 경로와 호스트

| HTTP 스택 | 사용처 | RN OkHttp 인터셉터로 보이나 |
|---|---|---|
| RN `OkHttpClientProvider` (OkHttp 5.3.2) | JS `fetch`/XHR (앱 API, JS Sentry 전송 등) | 예 |
| `laftel.net.engage.api.LaftelApiClient` 자체 `OkHttpClient` | Engage 워커의 API 호출 (`Authorization: Token …`, `isAllowedHost`: https + `laftel.net` 계열만) | 아니오 |
| `NativeWidevineModule` OkHttp | Widevine 인증서·프로비저닝 | 아니오 (범위 밖) |
| `java.net.URLConnection` | CodePush `archive.zip` 다운로드 | 아니오 |
| 각 SDK 내부 스택 | Braze, AppsFlyer, Firebase, Sentry 네이티브, Kakao, Facebook, Adison | 아니오 |
| WebView | 결제(PG), 오퍼월, 정책 페이지 | 아니오 |

호스트 (`[hbc]` 문자열, 대표값):

| 용도 | 호스트 |
|---|---|
| API | `api.laftel.net`, `api-release.laftel.net`, `api-dev.laftel.net`, `api-qa-{1..5}.laftel.net`, `api-feature-{1..5}.laftel.net` |
| 스토어 | `store.laftel.net` (+ dev/qa/feature 변형) |
| 정적 리소스·웹 | `thumbnail.laftel.net`, `subtitle.laftel.net`, `static.laftel.net`, `level-share.laftel.net`, `policy.laftel.net`, `help.laftel.net` |
| OTA | `codepush.laftel.net`, `codepush.laftel.tv` |
| 결제 | `cdn.iamport.kr`, `service.iamport.kr` |
| 텔레메트리 | Sentry ingest (`*.ingest.sentry.io`), Firebase, AppsFlyer, Braze 엔드포인트(react-native-keys로 주입) |

- JS 번들에는 CI 빌드 경로(`/home/runner/work/laftel-app/laftel-app/src/features/…`)가 남아 있어 기능 폴더 이름을 알 수 있습니다.
- MITM 프록시로 보려면 NSC 추가 패치가 필요하고, 위 표에서 "아니오"인 경로는 인터셉터 로깅에 잡히지 않습니다.

## 12. 훅 후보 (UX·개인정보·안정성·디버깅)

모든 항목은 정적 근거만 있는 **후보**입니다. 구현 전 `docs/analysis/findings/`에 기록하고, `-Validate`와 기기 테스트로 검증합니다.

| # | 목표 | 레이어 | 앵커 | 방법 (요지) | 상태·주의 |
|---|---|---|---|---|---|
| 1 | CodePush: 내장 번들 고정 (JS 패치 선행 조건, 내부 패치) | RN 호스트 | `Lexpo/modules/ExpoReactHostFactory$ExpoReactHostDelegate;->getJsBundleLoader()Lcom/facebook/react/bridge/JSBundleLoader;` | 항상 `JSBundleLoader.createAssetLoader(context, "assets://index.android.bundle", true)`를 반환. 또는 static `ExpoReactHostFactory.getDefaultReactHost(…)`(앱은 `…$default` 브리지를 거쳐 호출) index 0에서 jsBundleFilePath 인자를 null로 | 미검증. 파라미터 순서는 jadx로 확인 |
| 2 | CodePush: 새 OTA 다운로드·적용 차단 | 1st-party | `CodePushModule.downloadBundle(…)`, `applyBundle(…)` | 메서드 시작에서 promise를 reject하고 return (`Promise.reject(String, String)`). 1번과 함께 사용 | 미검증. JS가 오류를 어떻게 처리하는지 확인 |
| 3 | CodePush: 기존 OTA 무시 (보조) | 확장 | SharedPreferences `CodePushPrefs`, 키 `useOriginalBundle` | `MainApplication.onCreate` 훅에서 확장이 `useOriginalBundle=true` 기록, 또는 JS 플래그 `CODEPUSH_UPDATE_ENABLED` | 키 의미 미검증. JS 플래그 쪽은 Hermes 패치 필요 |
| 4 | Google Engage 게시 끄기 (시청 기록을 Play에 공유하지 않음) | 1st-party | `Llaftel/net/engage/EngageGate;->isEnabled()Z` | `returnEarly(false)`. 필요하면 `EngageWorker$Companion.registerPeriodic` no-op | 정적 근거 명확. 기기 확인 필요 |
| 5 | Firebase Analytics 이벤트 차단 | SDK RN 모듈 | `ReactNativeFirebaseAnalyticsModule.logEvent(…)` | promise resolve 후 return | JS 이벤트만 막음. 네이티브 자동 수집(세션 등)은 별도. `FirebaseAnalytics` 클래스에는 `setAnalyticsCollectionEnabled`가 이름으로 남아 있지 않습니다(R8, 공개 메서드는 `getInstance`, `getFirebaseInstanceId`, `setCurrentScreen` 등 6개뿐). 대안: RN 모듈 `setAnalyticsCollectionEnabled(Ljava/lang/Boolean;Lcom/facebook/react/bridge/Promise;)V` 인자를 false로 고정(JS가 호출할 때만 효과, 미검증) 또는 meta-data(최후 수단) |
| 6 | AppsFlyer 끄기 | SDK RN 모듈 | `RNAppsFlyerModule.initSdkWithPromise(…)`, `initSdkWithCallBack(…)`, `startSdk()V`, `logEvent(…)` | 초기화·이벤트를 no-op, promise/callback은 성공 응답 | 미검증. 딥링크·설치 기여 기능 영향 확인 |
| 7 | Sentry 네이티브 비활성화 | SDK RN 모듈 | `Lio/sentry/react/RNSentryModule;->initNativeSdk(Lcom/facebook/react/bridge/ReadableMap;Lcom/facebook/react/bridge/Promise;)V` | 초기화 없이 promise resolve | JS SDK는 fetch로 따로 보낼 수 있음 → 9번 인터셉터에서 ingest 호스트 차단 병행 (미검증) |
| 8 | Braze 마케팅 인앱 메시지 억제 | 1st-party | `Llaftel/net/braze/BrazeInAppMessageManager;->beforeInAppMessageDisplayed(…)` | `InAppMessageOperation.DISCARD` 반환 | 정적 근거 명확. Braze 수집 자체는 `MainApplication.onCreate`의 `Braze$Companion.configure` 호출이 지점 (미검증) |
| 9 | 네트워크 로깅·호스트 차단 | RN 네트워킹 | `OkHttpClientProvider.setOkHttpClientFactory(…)`, `createClientBuilder(Landroid/content/Context;)` | 확장이 `MainApplication.onCreate`에서 인터셉터 달린 팩토리 등록, 또는 builder 반환 직전에 인터셉터 추가 | JS 경로만 보임 (§11). 디버그용 `default = false` |
| 10 | HTTPS 트래픽 검사 (사용자 CA 신뢰) | 리소스 | `<application>`에 `android:networkSecurityConfig` 없음 | `res/xml/network_security_config.xml` 추가 + 속성 설정 | 매니페스트 변경 = FULL 디코드, root 설치 미반영. 디버그용 `default = false` |
| 11 | WebView 원격 디버깅 | 1st-party | `MainApplication.onCreate()`의 `WebView.setWebContentsDebuggingEnabled(Z)` 호출 | 인자를 true로 (`methodCall` 필터로 위치 찾기) | 디버그용. 현재 인자 값 미검증 |
| 12 | SDK 로그 상세화 | 1st-party | `MainApplication.onCreate()`의 `Lcom/braze/support/BrazeLogger;->setLogLevel(I)V` 호출, `AdisonModule.printDebugLog(Z)` | 로그 레벨 상수 교체 | 디버그용 |
| 13 | 화면 회전 허용 (태블릿·폴더블) | SDK RN 모듈 + 매니페스트 | `OrientationModule.lockToPortrait()V`, `MainActivity` `screenOrientation=portrait` | 세로 고정 호출 무시. 매니페스트 속성 변경은 최후 수단 | 미검증. 레이아웃 깨짐 위험 |
| 14 | 프로모션 배너·팝업 숨김 (My 화면 멤버십 배너 등) | JS (Hermes) | JS 컴포넌트·문자열 (미조사) | 같은 길이 바이트 패치 (`hermesPatch`) | 1번 선행. 버전마다 재도출. 결제·이용권 로직은 건드리지 않음 |
| 15 | 스토어 리뷰 요청 억제 | JS 또는 Expo | `expo.modules.storereview.StoreReviewModule` (함수는 난독화 람다) | JS 호출부 패치가 현실적 | 미검증 |

**범위 밖 (후보로 다루지 않음):** `NativeWidevine`, `LaftelCodecInfo`(무결성·코덱), `retryWithWidevineL3`, `getSecureSurface`/`setSecure`, `DownloaderModule.getOfflineKey`/`requestOfflineKey`, `ExpoIap`/OpenIAP/Billing, 멤버십·구독·이용권 관련 JS 로직.

## 13. 미해결 질문

1. CodePush가 앱 시작 때 자동으로 확인·적용하는지, 사용자·관리자 토글(`CODEPUSH_UPDATE_ENABLED`)이 기본으로 켜져 있는지.
2. OTA 번들의 실제 저장 경로(`files/…/bundle/assets/index.android.bundle`의 기준 디렉터리)와 `useOriginalBundle=true`의 정확한 효과.
3. JS 쪽에서 OTA zip의 해시·서명을 검증하는지.
4. `ExpoReactHostFactory.getDefaultReactHost`의 String 인자 3개 중 어느 것이 jsBundleFilePath인지 (jadx로 확인).
5. 재서명 후 Google/Kakao/Facebook 로그인, Play Billing, FCM/Braze 푸시, App Links의 실제 동작. `spoofSignaturePatch`가 Morphe 내부 병합 입력을 받는지.
6. `getDeviceIntegrity` 결과(특히 `verifiedBoot`)를 JS가 어디에 쓰는지, attestation 체인을 서버로 보내는지. (분석만, 우회 목적 아님)
7. 실제 기능 플래그 소스: Firebase Remote Config, Braze Feature Flags, 자체 API 중 무엇인지. `FeatureFlagAdminSectionItem` 관리자 화면의 노출 조건.
8. 네이티브 Firebase Analytics 수집을 끄는 dex 지점: `FirebaseAnalytics.setAnalyticsCollectionEnabled`는 이름으로 남아 있지 않음(확인됨). RN 모듈의 `setAnalyticsCollectionEnabled`가 호출하는 난독화 경로(`LFe/H0;` 등)를 따라갈지, meta-data로 갈지. `FacebookSdk` 등 이름이 바뀐 SDK 진입점을 무엇으로 찾을지.
9. JS(`fetch`) 또는 네이티브에 인증서 피닝이 있는지 (현재 관찰 없음).
10. RAW 모드로 `assets/index.android.bundle`을 수정한 뒤에도 STORED·4바이트 정렬이 유지되는지 (`check_apk.py`로 첫 패치 후 확인).
11. 네이티브 코드가 바뀌는 다음 릴리스에서 R8 이름이 얼마나 바뀌는지 (다음 버전 bump 때 같은 diff로 측정).
12. `libreact-native-keys.so`의 복호화가 APK 서명에 의존하는지 (관찰상 아님, 네이티브는 미분석).
13. `MainApplication.onCreate`의 `setWebContentsDebuggingEnabled` 인자와 `BrazeLogger.setLogLevel` 인자 값.

## 14. 근거 파일

- 연구 원자료(로컬 스크래치, 이 저장소 밖): `laftel-recon/out/`의 `AndroidManifest-3.124.0.xml`, `manifest-summary-3.124.0.txt`, `classes-3.124.0.txt`, `dex-inventory-3.124.0.txt`, `rn-modules-3.124.0.txt`, `app-classes-detail-3.124.0.txt`, `integrity-3.124.0.txt`, `diff-3.123-vs-3.124.txt`, Hermes 덤프 `hermes-rn/out124/official.hasm`.
- 저장소 안에서 다시 만드는 방법: `pwsh scripts/prepare-apk.ps1 -Version 3.124.0` 후 `work/3.124.0/` 와 `scripts/analysis/*.py`. 명령은 [README.md](README.md) 참조.
