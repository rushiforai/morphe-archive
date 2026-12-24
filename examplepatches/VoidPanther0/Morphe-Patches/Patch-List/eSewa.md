# eSewa

- Package: `com.f1soft.esewa`
- Analyzed version: 4.9.1.5 (628)
- minSdk 29, targetSdk 36
- Distribution: XAPK (base + ABI/density splits + `dynamicIntlAirlinesEnhanced`)
- Type: Flutter app - business logic is AOT Dart in `libapp.so`; patches below only reach the Android shell
- High-security: yes (licensed PSP wallet). Re-signing breaks Play Integrity and can put accounts at risk.

## Patches

| Patch | Target | Hook | Status |
|---|---|---|---|
| Bypass root detection | `Lcom/esewa/security/devicestatus/internal/DeviceStatusImpl;->a(Landroid/app/Activity;)Z` | `returnEarly(false)` | implemented |
| Disable Firebase Analytics tracker events | `Lcom/esewa/analytics/internal/tracker/FirebaseAnalyticsTracker;->logEvent(Ljava/lang/String;Ljava/util/Map;)V` | `returnEarly()` | implemented |
| Allow app data backup | `AndroidManifest.xml` `android:allowBackup` | `false` -> `true` | implemented |
| Disable Facebook SDK auto-init | `AndroidManifest.xml` `com.facebook.sdk.AutoInitEnabled` | `true` -> `false` | implemented |
| Disable Firebase Analytics collection at app start | `Lcom/f1soft/esewa/resource/volley/AppController;->onCreate()V` | `setAnalyticsCollectionEnabled` argument -> `false` | implemented |
| Disable Plotline tracking | `Lcom/esewa/analytics/internal/tracker/PlotlineTracker;->logEvent(Ljava/lang/String;Ljava/util/Map;)V` | `returnEarly()` | implemented |
| Disable VPN detection | `Lcom/esewa/core/utility/InternetAccessUtilKt;->b(Landroid/content/Context;)Z` | `returnEarly(false)` | implemented |
| Disable all analytics | `Lcom/esewa/analytics/publicapi/AnalyticsManager;->a(Lcom/esewa/analytics/publicapi/model/Event;)V` | `returnEarly()` | implemented |
| Disable app update prompt | `Lcom/f1soft/esewa/mf/update/esewa/domain/usecase/CheckEsewaAppUpdateStatusUseCase;->a(ZLkotlin/coroutines/jvm/internal/ContinuationImpl;)Ljava/lang/Object;` | inject `NoUpdateRequired` | implemented |
| Disable crash reporting | `Lcom/f1soft/esewa/utility/logger/CrashReportingTree;->g(ILjava/lang/String;Ljava/lang/Throwable;)V` | `returnEarly()` | implemented |
| Enable app debugging | `AndroidManifest.xml` `<application>` | add `android:debuggable="true"` | implemented |
| Enable Chucker network inspector | `Lcom/esewa/core/utility/NetworkDebugChecker;->a()Z` | `returnEarly(true)` | implemented |
| Force dark theme | `Lcom/esewa/uikit/theme/ThemeUtil;->setTheme(Lcom/esewa/uikit/theme/ThemeType;)Lcom/esewa/uikit/theme/ThemeType;` | `const/4 0x2` before `AppCompatDelegate.m(I)` | implemented |
| Unredact HTTP logs | `Lokhttp3/logging/HttpLoggingInterceptor;->b(Ljava/lang/String;)V` | `returnEarly()` | implemented |

## Not patchable

| Candidate | Why |
|---|---|
| SSL pinning | No pins in the shell; Dart-side pinning in `libapp.so` is unreachable from smali |
| Play Integrity / App Check | Verdict is server-side; a re-signed APK cannot pass |
| Ads | No ad SDK present |
| Premium / feature gates | Server or Dart only; no native entitlement field |
| Emulator / developer mode | No client-side gate; only analytics fields |

## Notes

- Root patch only bypasses the client-side dialog and the analytics tag; KYC and server checks are unaffected.
- The smali tree was regenerated per dex file (`analysis/eSewa/smali-incomplete/` holds the partial first run).
- Disable all analytics also stops Plotline messaging and Facebook tracking; the per-SDK patches are narrower.
- Disable Facebook SDK auto-init breaks Facebook login.
- Unredact HTTP logs is a security-negative patch: it exposes tpin, token and Authorization values in logs.
- Disable crash reporting only stops Timber-forwarded non-fatals; Crashlytics' fatal handler is untouched.
- Enable app debugging weakens the build and is detectable server-side.
