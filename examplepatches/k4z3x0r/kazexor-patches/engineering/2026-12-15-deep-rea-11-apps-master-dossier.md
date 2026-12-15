# Deep REA Master Technical Dossier — 11 Target Applications (2026-12-15)

> **Methodology**: 100% Clean-Room Static Binary & DEX Structural Analysis on stock Play Store APKs pulled from physical device `diting` (`Xiaomi 22081212G`, `49d8c506`) into `rea/<app>/`.
> **Verification**: `aapt2 dump badging/xmltree`, `apksigner verify --print-certs`, and direct DEX v035–v040 `class_defs` + `method_ids` parsing across all `classes*.dex` and `lib/*/*.so`.
> **Compliance**: Zero hardcoded obfuscated identifiers (`LX/*`, `Lp/*`), zero third-party code copying, strict non-root compatibility, API 26+ extension safety.

## Executive Summary Matrix

| # | App | Package Name | Version | Code | minSdk / target | DEX | Classes | `.so` | Application Class | Primary Verified Deep Bytecode Hook Targets |
|:-:|:---|:---|:---|---:|:---:|---:|---:|---:|:---|:---|
| 1 | **FACEBOOK** | `com.facebook.katana` | `589.0.0.100.55` | `707826666` | `30 / 37` | 34 | 278,993 | 18 | `com.facebook.katana.app.FacebookApplication` | `FacebookApplication`, `StoryPostShareWhatsAppUpsellCoordinator`, `AdInterfacesCouponInterstitialActivity`, `AnalyticsLoggerImpl` |
| 2 | **CAPCUT** | `com.lemon.lvoverseas` | `20.5.0` | `20501600` | `23 / 36` | 37 | 340,291 | 162 | `com.vega.launcher.ScaffoldApplication` | `DeeplinkIntentLancet`, `ScaffoldApplication`, `AppLovinFullscreenImmersiveActivity`, `AppLovinFullscreenActivity` |
| 3 | **REDDIT** | `com.reddit.frontpage` | `2026.49.0` | `2649050` | `32 / 36` | 11 | 101,563 | 4 | `com.reddit.frontpage.FrontpageApplication` | `AppsFlyerLib`, `WebBrowserActivity`, `FrontpageApplication`, `SettingsScreenActivity` |
| 4 | **TINDER** | `com.tinder` | `17.46.1` | `17460123` | `32 / 36` | 9 | 76,487 | 17 | `com.tinder.application.ReleaseTinderApplication` | `AppsFlyerLib`, `AdActivity`, `ReleaseTinderApplication`, `AudienceNetworkActivity` |
| 5 | **SOUNDCLOUD** | `com.soundcloud.android` | `2026.12.04-release` | `384070` | `32 / 37` | 8 | 98,210 | 7 | `com.soundcloud.android.app.RealSoundCloudApplication` | `ApsInterstitialActivity`, `DTBInterstitialActivity`, `AppsFlyerLib`, `AudienceNetworkActivity` |
| 6 | **THREADS** | `com.instagram.barcelona` | `458.0.0.54.164` | `512814883` | `28 / 37` | 19 | 152,901 | 93 | `com.instagram.barcelona.app.BarcelonaAppShell` | `BarcelonaAppShell`, `CustomTabsActivity`, `ThreadsBrowserLiteActivity` |
| 7 | **HYPIC** | `com.xt.retouchoversea` | `10.4.0` | `104080` | `23 / 36` | 8 | 104,032 | 131 | `com.xt.retouch.MainApplication` | `AppsFlyerLib`, `AlbumBannerAdSwitch`, `GalleryBannerAdSwitch`, `MainApplication` |
| 8 | **BOOKING** | `com.booking` | `71.8` | `32253` | `32 / 37` | 17 | 177,560 | 12 | `com.booking.BookingApplication` | `BookingApplication`, `GoogleAdsConsentHelper`, `WebViewActivity`, `BookingDeeplinkWebViewActivity` |
| 9 | **1111** | `com.cloudflare.onedotonedotonedotone` | `6.38.12` | `5722` | `24 / 36` | 2 | 24,449 | 9 | `com.cloudflare.app.App` | `App`, `SplashActivity`, `SettingsActivity`, `WarpSettingsActivity` |
| 10 | **DUOLINGO** | `com.duolingo` | `6.108.3` | `2514` | `32 / 36` | 10 | 91,115 | 30 | `com.duolingo.core.DuoApp` | `DuoApp`, `ActivityHandler`, `TTAdActivity`, `TTAppOpenAdActivity` |
| 11 | **WAZE** | `com.waze` | `5.29.5.0` | `1030759` | `32 / 36` | 10 | 62,343 | 9 | `com.waze.mobile.WazeMobileApplication` | `AdvertisingIdTelemetryLogger`, `InternalWebBrowser`, `WazeMobileApplication` |

---

## 1. FACEBOOK (`com.facebook.katana` v589.0.0.100.55)

- **Version**: `589.0.0.100.55` (`versionCode=707826666`, `minSdk=30`, `targetSdk=37`)
- **APK Splits (8)**: `base.apk`, `split_config.xxhdpi.apk`, `split_executorch.apk`, `split_heliumcore.apk`, `split_heliumiab.apk`, `split_i18n_vi_VN.apk`, `split_papaya.apk`, `split_pytorch.apk`
- **Application Entry**: `com.facebook.katana.app.FacebookApplication`
- **Signing Certs (SHA-256)**: `3257d599a49d2c961a471ca9843f59d341a405884583fc087df4237b733bbd6d`, `911d604446084ca7f4760b775bfc160fa8702441240a7258645d7a72c4312d27`, `e3f9e1e0cf99d0e56a055ba65e241b3399f7cea524326b0cdd6ec1327ed0fdc1`
- **DEX Footprint**: `34` DEX files, `278,993` class definitions
- **Native Libraries**: `18` `.so` binaries (sample: `d.libhelium.so`, `libachilles-jni.so`, `libandroidx.graphics.path.so`, `libappcomponentfactory-jni.so`, `libbreakpad.so`, `libbreakpad_cpp_helper.so`, `libc++_shared.so`, `libcrashpad_handler_trampoline.so`)

### Verified Exact DEX Hook Targets (`class_data_off` Confirmed)

- **`Lcom/facebook/katana/app/FacebookApplication;`** (`classes.dex`): `A07()V`, `A0B(Landroid/app/Application$ActivityLifecycleCallbacks;)V`, `getDir(Ljava/lang/String;I)Ljava/io/File;`, `getResources()Landroid/content/res/Resources;`, `getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;`, `onCreate()V`, `registerActivityLifecycleCallbacks(Landroid/app/Application$ActivityLifecycleCallbacks;)V`, `unregisterActivityLifecycleCallbacks(Landroid/app/Application$ActivityLifecycleCallbacks;)V`
- **`Lcom/facebook/crossposting/whatsapp/story/controller/impl/StoryPostShareWhatsAppUpsellCoordinator;`** (`classes11.dex`): `A00(Lcom/facebook/crossposting/whatsapp/story/controller/impl/StoryPostShareWhatsAppUpsellCoordinator;Ljava/lang/String;)LX/0M5X;`, `A01(LX/00Ug;Lcom/facebook/crossposting/whatsapp/story/controller/impl/StoryPostShareWhatsAppUpsellCoordinator;LX/00hj;)Ljava/lang/Object;`, `A02(Landroidx/fragment/app/FragmentActivity;LX/10Z6;Lcom/facebook/crossposting/whatsapp/story/controller/impl/StoryPostShareWhatsAppUpsellCoordinator;LX/0NOJ;Ljava/util/concurrent/atomic/AtomicBoolean;)V`, `A03(Ljava/lang/String;LX/00hj;)Ljava/lang/Object;`
- **`Lcom/facebook/adinterfaces/AdInterfacesCouponInterstitialActivity;`** (`classes13.dex`): `A03(Lcom/facebook/adinterfaces/AdInterfacesCouponInterstitialActivity;)V`, `A04(Lcom/facebook/adinterfaces/AdInterfacesCouponInterstitialActivity;)V`, `A05(Lcom/facebook/adinterfaces/AdInterfacesCouponInterstitialActivity;)V`, `onActivityCreate(Landroid/os/Bundle;)V`, `onBeforeActivityCreate(Landroid/os/Bundle;)V`
- **`Lcom/facebook/cameracore/mediapipeline/services/analyticslogger/implementation/AnalyticsLoggerImpl;`** (`classes14.dex`): `getEffectStartIntentString()Ljava/lang/String;`, `getProductName()Ljava/lang/String;`, `getXAnalytics()Lcom/facebook/xanalytics/XAnalyticsHolder;`, `logForBugReport(Ljava/lang/String;Ljava/lang/String;)V`, `logRawEvent(Ljava/lang/String;Ljava/lang/String;)V`, `logSessionEvent(Z)V`, `setBreakpadData(Ljava/lang/String;Ljava/lang/String;)V`
- **`Lcom/facebook/browser/lite/BrowserLiteActivity;`** (`classes15.dex`): `JYz(ILjava/lang/String;Landroid/os/Bundle;)V`, `attachBaseContext(Landroid/content/Context;)V`, `dump(Ljava/lang/String;Ljava/io/FileDescriptor;Ljava/io/PrintWriter;[Ljava/lang/String;)V`, `finish()V`, `getResources()Landroid/content/res/Resources;`, `onActionModeFinished(Landroid/view/ActionMode;)V`, `onActionModeStarted(Landroid/view/ActionMode;)V`, `onActivityResult(IILandroid/content/Intent;)V`
- **`Lcom/facebook/browser/lite/BrowserLiteInMainProcessBottomSheetActivity;`** (`classes15.dex`): `onCreate(Landroid/os/Bundle;)V`

### Key Manifest & Surface Findings

- **Key Activities**: `com.facebook.abtest.gkprefs.GkSettingsListActivity`, `com.facebook.abtest.qe.settings.QuickExperimentListActivity`, `com.facebook.abtest.qe.settings.QuickExperimentViewActivity`, `com.facebook.account.bypasslogin.interstitial.BPLInterstitialActivity`, `com.facebook.account.login.activity.SimpleLoginActivity`, `com.facebook.account.recovery.AccountRecoveryActivity`, `com.facebook.account.recovery.ear.ExtendedAccountRecoveryActivity`, `com.facebook.account.securitykeys.playground.PlaygroundActivity`, `com.facebook.account.sensitiveactionprotection.BloksSensitiveActionProtectionHostActivity`, `com.facebook.account.simplerecovery.SimpleRecoveryActivity`
- **ads_sponsored** (30+ hits): `Lcom/facebook/breakpad/BreakpadManager;`, `Lcom/facebook/fbreact/fbmessagingthreadviewc4gparticipantbottomsheetreactmodule/FBMessagingThreadViewC4GParticipantBottomSheetReactModule;`, `Lcom/facebook/inspiration/emp/processor/EMPAudioDownloadManager;`, `Lcom/facebook/messaging/analytics/search/perf/qpl/shared/events/common/NavigateToThreadView;`, `Lcom/facebook/messaging/analytics/ttrc/surface/threadview/event/messagelist/MessageListOnFrameDrawn;`
- **browser_links** (30+ hits): `Lcom/facebook/bloks/facebook/internal/screenqueries/FbBloksScreenQueryDeepLinkHandlerFragment;`, `Lcom/facebook/bloks/facebook/internal/screens/FbBloksScreenDeepLinkHandlerFragment;`, `Lcom/facebook/cameracore/mediapipeline/services/deeplink/DeepLinkAssetProviderConfigurationHybrid;`, `Lcom/facebook/challenges/deeplink/ChallengesUriHandler;`, `Lcom/facebook/composer/stories/camerarollinspiration/tryit/launcher/TryItDeepLinkHelper;`
- **telemetry_analytics** (30+ hits): `Lcom/facebook/cameracore/logging/spars/xplatimpl/XplatRawEventLogger;`, `Lcom/facebook/cameracore/mediapipeline/services/analyticslogger/implementation/AnalyticsLoggerImpl;`, `Lcom/facebook/cameracore/mediapipeline/services/analyticslogger/interfaces/AnalyticsLogger;`, `Lcom/facebook/cameracore/mediapipeline/services/uicontrol/OnAdjustableValueChangedListener;`, `Lcom/facebook/inspiration/analytics/mediaaccuracy/model/MediaAccuracyMediaSegment$Deserializer;`
- **settings_ui** (30+ hits): `Lcom/facebook/account/switcher/settings/DBLLoggedInAccountSettingsActivity;`, `Lcom/facebook/account/switcher/settings/DBLPinSettingsActivity;`, `Lcom/facebook/audience/snacks/privacy/model/api/StoriesPrivacySettingsModel;`, `Lcom/facebook/audience/stories/archive/settings/StoriesArchiveSettingsFragment;`, `Lcom/facebook/base/activity/FbPreferenceActivity$addSeparator$separator$1;`
- **upsell_nag_ai** (30+ hits): `Lcom/facebook/bloks/facebook/actions/plugins/bkactionmetaaiphotoeditlaunchstoriesueg/BKBloksActionMetaaiPhotoeditLaunchStoriesUEGImpl$onUriResultSuccess$1;`, `Lcom/facebook/composer/media/ComposerMediaMetaAiImagineMetaData;`, `Lcom/facebook/composer/unifiedsharesheet/activity/UnifiedShareSheetBottomSheetUpsellHelperKt;`, `Lcom/facebook/crossposting/whatsapp/story/controller/impl/StoryPostShareWhatsAppUpsellCoordinator;`, `Lcom/facebook/crossposting/whatsapp/story/ui/WhatsAppCrosspostUpsellPrefetcher$invokeOnSuccessfulPrefetch$1;`
- **anti_tamper** (15+ hits): `Lcom/facebook/auth/sign/ApkSignatureVerifier;`, `Lcom/facebook/common/security/attestation/playintegrity/client/GooglePlayIntegrityAttestor;`, `Lcom/facebook/common/security/attestation/playintegrity/client/PlayIntegrityAttestationNonceGetter;`, `Lcom/google/android/gms/internal/safetynet/zza;`, `Lcom/google/android/gms/internal/safetynet/zzb;`

## 2. CAPCUT (`com.lemon.lvoverseas` v20.5.0)

- **Version**: `20.5.0` (`versionCode=20501600`, `minSdk=23`, `targetSdk=36`)
- **APK Splits (4)**: `base.apk`, `split_config.arm64_v8a.apk`, `split_config.vi.apk`, `split_config.xxhdpi.apk`
- **Application Entry**: `com.vega.launcher.ScaffoldApplication`
- **Signing Certs (SHA-256)**: `3257d599a49d2c961a471ca9843f59d341a405884583fc087df4237b733bbd6d`, `6f33fd446f6e83a767d4fff9c19cecf76059814ea6a7ea71df1d0def2d75db31`
- **DEX Footprint**: `37` DEX files, `340,291` class definitions
- **Native Libraries**: `162` `.so` binaries (sample: `libAGFX.so`, `libByteVC1_dec.so`, `libCepEngine.so`, `libEncryptor.so`, `libTTMStrategyCenter.so`, `libTTMachineCore.so`, `libalog.so`, `libanimax.so`)

### Verified Exact DEX Hook Targets (`class_data_off` Confirmed)

- **`Lcom/vega/core/deeplink/DeeplinkIntentLancet;`** (`classes11.dex`): `startActivities([Landroid/content/Intent;)V`, `startActivities([Landroid/content/Intent;Landroid/os/Bundle;)V`, `startActivity(Landroid/content/Intent;)V`, `startActivity(Landroid/content/Intent;Landroid/os/Bundle;)V`, `startActivityForResult(Landroid/content/Intent;I)V`, `startActivityForResult(Landroid/content/Intent;ILandroid/os/Bundle;)V`
- **`Lcom/vega/launcher/ScaffoldApplication;`** (`classes11.dex`): `INVOKESPECIAL_com_vega_launcher_ScaffoldApplication_com_bytedance_sysoptimizer_ReceiverRegisterLancet_registerReceiver(Landroid/app/Application;Landroid/content/BroadcastReceiver;Landroid/content/IntentFilter;)Landroid/content/Intent;`, `INVOKESPECIAL_com_vega_launcher_ScaffoldApplication_com_bytedance_sysoptimizer_ReceiverRegisterLancet_registerReceiver(Landroid/app/Application;Landroid/content/BroadcastReceiver;Landroid/content/IntentFilter;I)Landroid/content/Intent;`, `INVOKESPECIAL_com_vega_launcher_ScaffoldApplication_com_bytedance_sysoptimizer_ReceiverRegisterLancet_registerReceiver(Landroid/app/Application;Landroid/content/BroadcastReceiver;Landroid/content/IntentFilter;Ljava/lang/String;Landroid/os/Handler;)Landroid/content/Intent;`, `INVOKESPECIAL_com_vega_launcher_ScaffoldApplication_com_bytedance_sysoptimizer_ReceiverRegisterLancet_registerReceiver(Landroid/app/Application;Landroid/content/BroadcastReceiver;Landroid/content/IntentFilter;Ljava/lang/String;Landroid/os/Handler;I)Landroid/content/Intent;`, `INVOKESPECIAL_com_vega_launcher_ScaffoldApplication_com_vega_launcher_lancet_ReceiverLancet_registerReceiver_var_2(Landroid/app/Application;Landroid/content/BroadcastReceiver;Landroid/content/IntentFilter;)Landroid/content/Intent;`, `INVOKESPECIAL_com_vega_launcher_ScaffoldApplication_com_vega_launcher_lancet_ReceiverLancet_registerReceiver_var_2_wra(Landroid/app/Application;Landroid/content/BroadcastReceiver;Landroid/content/IntentFilter;)Landroid/content/Intent;`, `INVOKESPECIAL_com_vega_launcher_ScaffoldApplication_com_vega_launcher_lancet_ReceiverLancet_registerReceiver_var_3(Landroid/app/Application;Landroid/content/BroadcastReceiver;Landroid/content/IntentFilter;I)Landroid/content/Intent;`, `INVOKESPECIAL_com_vega_launcher_ScaffoldApplication_com_vega_launcher_lancet_ReceiverLancet_registerReceiver_var_3_wra(Landroid/app/Application;Landroid/content/BroadcastReceiver;Landroid/content/IntentFilter;I)Landroid/content/Intent;`
- **`Lcom/applovin/adview/AppLovinFullscreenImmersiveActivity;`** (`classes19.dex`): `com_applovin_adview_AppLovinFullscreenImmersiveActivity_android_os_Build$VERSION_SDK_INT(Ljava/lang/String;)I`, `com_applovin_adview_AppLovinFullscreenImmersiveActivity_com_bytedance_sysoptimizer_EnterTransitionLancet_onStop(Lcom/applovin/adview/AppLovinFullscreenImmersiveActivity;)V`, `AppLovinFullscreenImmersiveActivity__onStop$___twin___()V`, `onCreate(Landroid/os/Bundle;)V`, `onDestroy()V`, `onPause()V`, `onResume()V`, `onStart()V`
- **`Lcom/applovin/adview/AppLovinFullscreenActivity;`** (`classes26.dex`): `INVOKEVIRTUAL_com_applovin_adview_AppLovinFullscreenActivity_com_vega_launcher_lancet_BadParcelableLancet_getInttent(Landroid/app/Activity;)Landroid/content/Intent;`, `INVOKEVIRTUAL_com_applovin_adview_AppLovinFullscreenActivity_com_vega_launcher_start_StartServiceHooker_bindService(Landroid/content/Context;Landroid/content/Intent;Landroid/content/ServiceConnection;I)Z`, `INVOKEVIRTUAL_com_applovin_adview_AppLovinFullscreenActivity_com_vega_performance_StartServiceLancet_bindService(Landroid/content/Context;Landroid/content/Intent;Landroid/content/ServiceConnection;I)Z`, `a(Lcom/applovin/adview/AppLovinFullscreenActivity;)Lcom/applovin/impl/sdk/k;`, `a(Lcom/applovin/adview/AppLovinFullscreenActivity;Lcom/applovin/impl/v1;)Lcom/applovin/impl/v1;`, `a()V`, `a(Landroid/view/WindowInsets;)V`, `a(Lcom/applovin/adview/AppLovinFullscreenActivity;Landroid/view/WindowInsets;)V`
- **`Lcom/vega/subscriptionapi/settings/GeneratorRemoveWatermarkConfig;`** (`classes3.dex`): `copy$default(Lcom/vega/subscriptionapi/settings/GeneratorRemoveWatermarkConfig;ZLjava/lang/String;ILjava/lang/Object;)Lcom/vega/subscriptionapi/settings/GeneratorRemoveWatermarkConfig;`, `copy(ZLjava/lang/String;)Lcom/vega/subscriptionapi/settings/GeneratorRemoveWatermarkConfig;`, `create()Lcom/vega/subscriptionapi/settings/GeneratorRemoveWatermarkConfig;`, `create()Ljava/lang/Object;`, `enableExportCheck()Z`, `enableUseCheck()Z`, `equals(Ljava/lang/Object;)Z`, `getCheckPoint()Ljava/lang/String;`
- **`Lcom/vega/business/ad/view/HotStartSplashAdActivity;`** (`classes31.dex`): `INVOKEVIRTUAL_com_vega_business_ad_view_HotStartSplashAdActivity_com_vega_launcher_lancet_BadParcelableLancet_getInttent(Lcom/vega/business/ad/view/HotStartSplashAdActivity;)Landroid/content/Intent;`, `com_vega_business_ad_view_HotStartSplashAdActivity_com_bytedance_sysoptimizer_EnterTransitionLancet_onStop(Lcom/vega/business/ad/view/HotStartSplashAdActivity;)V`, `k2()I`, `m2()J`, `n2(Lcom/vega/business/ad/view/HotStartSplashAdActivity;Lcom/vega/adapi/constant/AdStage;JLjava/lang/String;Ljava/lang/String;Lorg/json/JSONObject;Ljava/lang/String;Lcom/vega/adapi/constant/AdSDK;Ljava/lang/String;Lcom/vega/adapi/constant/AdFormat;I)V`, `c0()Z`, `finish()V`, `getActivity()Lcom/vega/ui/accomponent/AcComponentActivity;`
- **`Lcom/appsflyer/AppsFlyerLib;`** (`classes33.dex`): `getInstance()Lcom/appsflyer/AppsFlyerLib;`

### Key Manifest & Surface Findings

- **Key Activities**: `com.applovin.adview.AppLovinFullscreenActivity`, `com.applovin.adview.AppLovinFullscreenImmersiveActivity`, `com.applovin.creative.MaxCreativeDebuggerDisplayedAdActivity`, `com.applovin.mediation.MaxDebuggerAdUnitDetailActivity`, `com.applovin.mediation.MaxDebuggerAdUnitWaterfallsListActivity`, `com.applovin.mediation.MaxDebuggerAdUnitsListActivity`, `com.applovin.mediation.MaxDebuggerMultiAdActivity`, `com.applovin.sdk.AppLovinWebViewActivity`, `com.bd_hub_splash_sdk.SplashAboutThisAdActivity`, `com.bd_hub_splash_sdk.SplashPrivacyPolicyActivity`
- **ads_sponsored** (30+ hits): `Lcn/capcut/adloader/adapter/hub/banner/HubBannerSizeKt;`, `Lcn/capcut/adloader/common/splash/AdTriggerEvent;`, `Lcn/capcut/adloader/common/splash/Coordinates;`, `Lcn/capcut/adloader/common/splash/ShakeAcceleration;`, `Lcn/capcut/adloader/common/splash/ShakeAngles;`
- **browser_links** (30+ hits): `Lcom/service/SkipAlbumDeeplinkProxy$DefaultImpls;`, `Lcom/service/SkipAlbumDeeplinkProxy;`, `Lcom/vega/business/ad/base/DeeplinkInvokeDetector$Companion;`, `Lcom/vega/business/ad/base/DeeplinkInvokeDetector$ResolveSnapshot;`, `Lcom/vega/core/deeplink/DeeplinkIntentLancet;`
- **telemetry_analytics** (30+ hits): `Lcn/everphoto/sdkcommon/sdkdepend/DependApplogDelegate;`, `Lcn/everphoto/sdkcommon/sdkdepend/EpDependApplog;`, `Lcom/applovin/mediation/MaxDebuggerWaterfallSegmentsActivity;`, `Lcom/appsflyer/AFKeystoreWrapper;`, `Lcom/appsflyer/AFLogger$5;`
- **settings_ui** (30+ hits): `Lcom/bytedance/sdk/account/impl/BDAccountSettingsManager;`, `Lcom/bytedance/sdk/account/platform/api/IAccountSettingsService;`, `Lcom/facebook/internal/FetchedAppSettings$Companion;`, `Lcom/facebook/internal/FetchedAppSettings$DialogFeatureConfig$Companion;`, `Lcom/facebook/internal/FetchedAppSettings$DialogFeatureConfig;`
- **upsell_nag_ai** (30+ hits): `Lcom/lemon/vega/ug/settings/NewUserRandomOnboardingConfig;`, `Lcom/vega/aimoment/gallery/guide/OnboardingFragment$Companion;`, `Lcom/vega/aimoment/gallery/guide/OnboardingFragment$loadPlayer$1$path$1;`, `Lcom/vega/aimoment/gallery/guide/OnboardingFragment$loadPlayer$1;`, `Lcom/vega/aimoment/gallery/guide/OnboardingFragment;`
- **anti_tamper** (30+ hits): `Lcom/bytedance/mobsec/metasec/ov/MS;`, `Lcom/bytedance/mobsec/metasec/ov/MSB;`, `Lcom/bytedance/mobsec/metasec/ov/MSConfig$Builder;`, `Lcom/bytedance/mobsec/metasec/ov/MSConfig$a;`, `Lcom/bytedance/mobsec/metasec/ov/MSConfig;`

## 3. REDDIT (`com.reddit.frontpage` v2026.49.0)

- **Version**: `2026.49.0` (`versionCode=2649050`, `minSdk=32`, `targetSdk=36`)
- **APK Splits (4)**: `base.apk`, `split_config.arm64_v8a.apk`, `split_config.vi.apk`, `split_config.xxhdpi.apk`
- **Application Entry**: `com.reddit.frontpage.FrontpageApplication`
- **Signing Certs (SHA-256)**: `3257d599a49d2c961a471ca9843f59d341a405884583fc087df4237b733bbd6d`, `970b91143813b4c9d5f3634f672c9fcaa5621b4efaaedafd6c235cbbb869736f`
- **DEX Footprint**: `11` DEX files, `101,563` class definitions
- **Native Libraries**: `4` `.so` binaries (sample: `libandroidx.graphics.path.so`, `libcronet.155.0.8059.16.so`, `libdatastore_shared_counter.so`, `libreddit-ndk.so`)

### Verified Exact DEX Hook Targets (`class_data_off` Confirmed)

- **`Lcom/appsflyer/AppsFlyerLib;`** (`classes.dex`): `getInstance()Lcom/appsflyer/AppsFlyerLib;`
- **`Lcom/reddit/webembed/browser/WebBrowserActivity;`** (`classes11.dex`): `A()I`, `onCreate(Landroid/os/Bundle;)V`
- **`Lcom/reddit/frontpage/FrontpageApplication;`** (`classes4.dex`): `a(Lcom/reddit/frontpage/FrontpageApplication;)V`, `attachBaseContext(Landroid/content/Context;)V`, `b()V`, `onConfigurationChanged(Landroid/content/res/Configuration;)V`, `onCreate()V`, `onTrimMemory(I)V`
- **`Lcom/reddit/settings/impl/SettingsScreenActivity;`** (`classes7.dex`): `A()I`, `d()Lvld0;`, `f()Lvld0;`, `onCreate(Landroid/os/Bundle;)V`

### Key Manifest & Surface Findings

- **Key Activities**: `com.reddit.auth.login.screen.AuthActivityKt`, `com.reddit.auth.login.screen.welcome.IntroductionActivity`, `com.reddit.deeplink.ui.DeepLinkFallbackActivity`, `com.reddit.frontpage.RedditDeepLinkActivity`, `com.reddit.launch.main.MainActivity`, `com.reddit.notification.impl.ui.push.PushNotificationSettingsLauncherActivity`, `com.reddit.settings.impl.SettingsScreenActivity`, `com.reddit.webembed.browser.WebBrowserActivity`
- **ads_sponsored** (30+ hits): `Lcom/reddit/ads/analytics/VideoAdContext$None;`, `Lcom/reddit/ads/analytics/VideoAdContext;`, `Lcom/reddit/ads/features/AdsPromotedAdLabelVariant;`, `Lcom/reddit/ads/features/AdsPromotedLabelGoToProfileVariant;`, `Lcom/reddit/ads/features/PromotedOfficialLabelProfileNavigation;`
- **browser_links** (30+ hits): `Lcom/appsflyer/share/deeplink/DeepLinkListener;`, `Lcom/appsflyer/share/deeplink/DeepLinkResult$Status;`, `Lcom/appsflyer/share/deeplink/DeepLinkResult;`, `Lcom/reddit/analytics/deeplink/DeepLinkAnalytics;`, `Lcom/reddit/deeplink/a;`
- **telemetry_analytics** (30+ hits): `Lcom/appsflyer/AFLogger$LogLevel;`, `Lcom/appsflyer/AFLogger;`, `Lcom/appsflyer/AppsFlyerLib;`, `Lcom/appsflyer/AppsFlyerProperties;`, `Lcom/appsflyer/internal/AFa1aSDK;`
- **settings_ui** (30+ hits): `Lcom/reddit/account/settings/compose/AccountSettingsScreen$onInitialize$1$5;`, `Lcom/reddit/safety/filters/screen/adultcontentpromoter/AdultContentPromoterFilterSettingsScreen$Args;`, `Lcom/reddit/safety/filters/screen/adultcontentpromoter/AdultContentPromoterFilterSettingsScreen$Content$1$1;`, `Lcom/reddit/safety/filters/screen/adultcontentpromoter/AdultContentPromoterFilterSettingsScreen$Content$3$1$1;`, `Lcom/reddit/safety/filters/screen/adultcontentpromoter/AdultContentPromoterFilterSettingsScreen;`
- **upsell_nag_ai** (30+ hits): `Lcom/reddit/data/events/onboarding/access/android_id/OnboardingAccessAndroidId;`, `Lcom/reddit/data/events/onboarding/submit/OnboardingSubmit;`, `Lcom/reddit/datasaver/settings/RedditDataSaverModeSettings$shouldShowOnboarding$2;`, `Lcom/reddit/domain/model/LinkInsightsOnboardingStatus;`, `Lcom/reddit/onboarding/v2/steps/topics/common/ChildTopicsDataSource$getTopics$1;`
- **anti_tamper** (9+ hits): `Lcom/google/android/play/core/integrity/IntegrityManager;`, `Lcom/google/android/play/core/integrity/IntegrityManagerFactory;`, `Lcom/reddit/attestation/data/PlayIntegrityTokenDataSource$get$1;`, `Lcom/reddit/attestation/data/PlayIntegrityTokenDataSource$getAndEmitTokenProvider$1;`, `Lcom/reddit/attestation/data/PlayIntegrityTokenDataSource$getAndEmitTokenProvider$2;`

## 4. TINDER (`com.tinder` v17.46.1)

- **Version**: `17.46.1` (`versionCode=17460123`, `minSdk=32`, `targetSdk=36`)
- **APK Splits (4)**: `base.apk`, `split_config.arm64_v8a.apk`, `split_config.vi.apk`, `split_config.xxhdpi.apk`
- **Application Entry**: `com.tinder.application.ReleaseTinderApplication`
- **Signing Certs (SHA-256)**: `3257d599a49d2c961a471ca9843f59d341a405884583fc087df4237b733bbd6d`, `8ab14fd750b820574d20c35441ea14a9b5d1959a31040cec12b46bb290f4da1b`
- **DEX Footprint**: `9` DEX files, `76,487` class definitions
- **Native Libraries**: `17` `.so` binaries (sample: `libFaceMeSDK.so`, `libFaceMeSDK_jni.so`, `libLiteRt.so`, `libPhoenixAndroid.so`, `libandroidx.graphics.path.so`, `libc++_shared.so`, `libcoreface.so`, `libdatastore_shared_counter.so`)

### Verified Exact DEX Hook Targets (`class_data_off` Confirmed)

- **`Lcom/appsflyer/AppsFlyerLib;`** (`classes.dex`): `getInstance()Lcom/appsflyer/AppsFlyerLib;`
- **`Lcom/google/android/libraries/ads/mobile/sdk/common/AdActivity;`** (`classes.dex`): `onConfigurationChanged(Landroid/content/res/Configuration;)V`, `onCreate(Landroid/os/Bundle;)V`, `onDestroy()V`, `onPause()V`, `onRestart()V`, `onResume()V`, `onStart()V`, `onStop()V`
- **`Lcom/tinder/application/ReleaseTinderApplication;`** (`classes.dex`): `U()Ljava/lang/Object;`, `a()Lbq8;`, `b()V`, `c()V`, `onCreate()V`
- **`Lcom/facebook/ads/AudienceNetworkActivity;`** (`classes3.dex`): `access$001(Lcom/facebook/ads/AudienceNetworkActivity;Landroid/os/Bundle;)V`, `access$1001(Lcom/facebook/ads/AudienceNetworkActivity;Landroid/view/MotionEvent;)Z`, `access$101(Lcom/facebook/ads/AudienceNetworkActivity;)V`, `access$1101(Lcom/facebook/ads/AudienceNetworkActivity;IILandroid/content/Intent;)V`, `access$1201(Lcom/facebook/ads/AudienceNetworkActivity;Ljava/lang/String;Ljava/io/FileDescriptor;Ljava/io/PrintWriter;[Ljava/lang/String;)V`, `access$201(Lcom/facebook/ads/AudienceNetworkActivity;)V`, `access$301(Lcom/facebook/ads/AudienceNetworkActivity;)V`, `access$401(Lcom/facebook/ads/AudienceNetworkActivity;)V`

### Key Manifest & Surface Findings

- **Key Activities**: `com.facebook.ads.AudienceNetworkActivity`, `com.google.android.libraries.ads.mobile.sdk.common.AdActivity`, `com.spotify.sdk.android.auth.LoginActivity`, `com.spotify.sdk.android.auth.browser.RedirectUriReceiverActivity`, `com.tinder.account.city.activity.EditCityActivity`, `com.tinder.account.sexualorientation.activity.SexualOrientationSelectionActivity`, `com.tinder.accountsettings.internal.activity.AccountEmailActivity`, `com.tinder.accountsettings.internal.activity.ConnectedAccountsActivity`, `com.tinder.accountsettings.internal.activity.UpdatePhoneNumberActivity`, `com.tinder.activestatussettings.internal.activity.ActiveStatusSettingsActivity`
- **ads_sponsored** (30+ hits): `Lcom/facebook/ads/Ad$LoadAdConfig;`, `Lcom/facebook/ads/Ad$LoadConfigBuilder;`, `Lcom/facebook/ads/AdView$AdViewLoadConfig;`, `Lcom/facebook/ads/AdView$AdViewLoadConfigBuilder;`, `Lcom/facebook/ads/AdView;`
- **browser_links** (30+ hits): `Lcom/airbnb/deeplinkdispatch/BaseDeepLinkDelegate$DeeplLinkMethodError;`, `Lcom/airbnb/deeplinkdispatch/handler/DeepLinkHandler;`, `Lcom/appsflyer/deeplink/DeepLink;`, `Lcom/appsflyer/deeplink/DeepLinkListener;`, `Lcom/appsflyer/deeplink/DeepLinkResult$Error;`
- **telemetry_analytics** (30+ hits): `Lcom/appsflyer/AFLogger$1;`, `Lcom/appsflyer/AFLogger$2;`, `Lcom/appsflyer/AFLogger$3;`, `Lcom/appsflyer/AFLogger$4;`, `Lcom/appsflyer/AFLogger$5;`
- **settings_ui** (30+ hits): `Lcom/tinder/account/settings/domain/usecase/analytics/AccountSettingsAction;`, `Lcom/tinder/accountsettings/internal/activity/AccountEmailActivity;`, `Lcom/tinder/accountsettings/internal/activity/ConnectedAccountsActivity;`, `Lcom/tinder/accountsettings/internal/activity/UpdatePhoneNumberActivity;`, `Lcom/tinder/accountsettings/internal/api/AccountType;`
- **upsell_nag_ai** (30+ hits): `Lcom/tinder/generated/events/model/app/hubble/details/OnboardingAllInGenderImpressionDetails$Companion;`, `Lcom/tinder/generated/events/model/app/hubble/details/OnboardingAllInGenderImpressionDetails;`, `Lcom/tinder/generated/events/model/app/hubble/details/OnboardingAllInGenderTapDetails$Companion;`, `Lcom/tinder/generated/events/model/app/hubble/details/OnboardingAllInGenderTapDetails;`, `Lcom/tinder/generated/events/model/app/hubble/details/OnboardingBioAndPromptDetails$Companion;`
- **anti_tamper** (2+ hits): `Lcom/google/android/play/core/integrity/IntegrityManager;`, `Lcom/google/android/play/core/integrity/IntegrityManagerFactory;`

## 5. SOUNDCLOUD (`com.soundcloud.android` v2026.12.04-release)

- **Version**: `2026.12.04-release` (`versionCode=384070`, `minSdk=32`, `targetSdk=37`)
- **APK Splits (2)**: `base.apk`, `split_config.arm64_v8a.apk`
- **Application Entry**: `com.soundcloud.android.app.RealSoundCloudApplication`
- **Signing Certs (SHA-256)**: `3257d599a49d2c961a471ca9843f59d341a405884583fc087df4237b733bbd6d`, `aff930d671fa0a57b8c41d1678cc2a8ea717075a74e346942a140afa441339d2`
- **DEX Footprint**: `8` DEX files, `98,210` class definitions
- **Native Libraries**: `7` `.so` binaries (sample: `libandroidx.graphics.path.so`, `libc++_shared.so`, `libcomScore.so`, `libdatastore_shared_counter.so`, `librive-android.so`, `libsentry-android.so`, `libsentry.so`)

### Verified Exact DEX Hook Targets (`class_data_off` Confirmed)

- **`Lcom/amazon/aps/ads/activity/ApsInterstitialActivity;`** (`classes2.dex`): `onBackPressed()V`, `onCreate(Landroid/os/Bundle;)V`, `onDestroy()V`
- **`Lcom/amazon/device/ads/DTBInterstitialActivity;`** (`classes2.dex`): `a(Lcom/amazon/device/ads/DTBInterstitialActivity;)V`, `lambda$useCustomButtonUpdated$0()V`, `cleanAndFinishAdView(Lcom/amazon/device/ads/DTBAdView;)V`, `cleanup()V`, `getAdView()Lcom/amazon/device/ads/DTBAdView;`, `getUseCustomClose()Z`, `isViewAndControllerNotNull(Lcom/amazon/device/ads/DTBAdView;)Z`, `onBackPressed()V`
- **`Lcom/appsflyer/AppsFlyerLib;`** (`classes2.dex`): `getInstance()Lcom/appsflyer/AppsFlyerLib;`
- **`Lcom/facebook/ads/AudienceNetworkActivity;`** (`classes2.dex`): `access$001(Lcom/facebook/ads/AudienceNetworkActivity;Landroid/os/Bundle;)V`, `access$1001(Lcom/facebook/ads/AudienceNetworkActivity;Landroid/view/MotionEvent;)Z`, `access$101(Lcom/facebook/ads/AudienceNetworkActivity;)V`, `access$1101(Lcom/facebook/ads/AudienceNetworkActivity;IILandroid/content/Intent;)V`, `access$1201(Lcom/facebook/ads/AudienceNetworkActivity;Ljava/lang/String;Ljava/io/FileDescriptor;Ljava/io/PrintWriter;[Ljava/lang/String;)V`, `access$201(Lcom/facebook/ads/AudienceNetworkActivity;)V`, `access$301(Lcom/facebook/ads/AudienceNetworkActivity;)V`, `access$401(Lcom/facebook/ads/AudienceNetworkActivity;)V`
- **`Lcom/google/android/gms/ads/AdActivity;`** (`classes3.dex`): `zza()V`, `onActivityResult(IILandroid/content/Intent;)V`, `onBackPressed()V`, `onConfigurationChanged(Landroid/content/res/Configuration;)V`, `onCreate(Landroid/os/Bundle;)V`, `onDestroy()V`, `onPause()V`, `onRequestPermissionsResult(I[Ljava/lang/String;[I)V`
- **`Lcom/soundcloud/android/app/RealSoundCloudApplication;`** (`classes5.dex`): `a()Lcoil/ImageLoader;`, `i()Lcom/soundcloud/android/app/RealApplicationComponent;`, `j()V`, `k()V`, `m()Lcom/soundcloud/android/RealAppConfiguration;`, `n()V`, `onCreate()V`, `p()V`

### Key Manifest & Surface Findings

- **Key Activities**: `co.datadome.sdk.ChallengeActivity`, `com.amazon.aps.ads.activity.ApsInterstitialActivity`, `com.amazon.device.ads.DTBInterstitialActivity`, `com.facebook.ads.AudienceNetworkActivity`, `com.google.android.gms.ads.AdActivity`, `com.google.android.gms.ads.NotificationHandlerActivity`, `com.google.android.gms.ads.OutOfContextTestingActivity`, `com.google.androidbrowserhelper.trusted.ColdShortcutActivity`, `com.google.androidbrowserhelper.trusted.ShortcutTrampolineActivity`, `com.soundcloud.android.ads.display.ui.devdrawer.DisplayAdDevActivity`
- **ads_sponsored** (30+ hits): `Lcom/amazon/aps/ads/ApsAdController$WhenMappings;`, `Lcom/amazon/aps/ads/ApsAdController$apsAdListenerInternal$1;`, `Lcom/amazon/aps/ads/ApsAdController;`, `Lcom/amazon/aps/ads/ApsAdView$1;`, `Lcom/amazon/aps/ads/ApsAdView$2;`
- **browser_links** (30+ hits): `Lcom/appsflyer/deeplink/DeepLink;`, `Lcom/appsflyer/deeplink/DeepLinkListener;`, `Lcom/appsflyer/deeplink/DeepLinkResult$Error;`, `Lcom/appsflyer/deeplink/DeepLinkResult$Status;`, `Lcom/appsflyer/deeplink/DeepLinkResult;`
- **telemetry_analytics** (30+ hits): `Lcom/appsflyer/AFAdRevenueData;`, `Lcom/appsflyer/AFInAppEventParameterName;`, `Lcom/appsflyer/AFInAppEventType;`, `Lcom/appsflyer/AFKeystoreWrapper;`, `Lcom/appsflyer/AFLogger$1;`
- **settings_ui** (30+ hits): `Lcom/soundcloud/android/analytics/AnalyticsModule_Companion_ProvidePrivacySettingsFactory;`, `Lcom/soundcloud/android/app/DaggerRealApplicationComponent$AM_CSF_SettingsFragmentSubcomponentFactory;`, `Lcom/soundcloud/android/app/DaggerRealApplicationComponent$AM_CSF_SettingsFragmentSubcomponentImpl;`, `Lcom/soundcloud/android/app/DaggerRealApplicationComponent$AccountDeletionSettingsFragmentSubcomponentFactory;`, `Lcom/soundcloud/android/app/DaggerRealApplicationComponent$AccountSettingsFragmentSubcomponentFactory;`
- **upsell_nag_ai** (30+ hits): `Lcom/soundcloud/android/ads/display/ui/banner/base/SmallUpsellBanner$ViewState;`, `Lcom/soundcloud/android/ads/display/ui/banner/base/SmallUpsellBanner;`, `Lcom/soundcloud/android/ads/display/ui/banner/base/databinding/SmallUpsellBannerBinding;`, `Lcom/soundcloud/android/ads/display/ui/interstitial/nativead/v1/InterstitialUpsellCheckoutRenderer_Factory;`, `Lcom/soundcloud/android/ads/display/ui/interstitial/nativead/v1/InterstitialUpsellCheckoutRenderer_Factory_Impl;`
- **anti_tamper** (14+ hits): `Lcom/google/android/gms/common/GmsSignatureVerifier;`, `Lcom/google/android/gms/common/GoogleSignatureVerifier;`, `Lcom/google/android/gms/common/PackageSignatureVerifier;`, `Lcom/google/android/play/core/integrity/IntegrityManager;`, `Lcom/google/android/play/core/integrity/IntegrityManagerFactory;`

## 6. THREADS (`com.instagram.barcelona` v458.0.0.54.164)

- **Version**: `458.0.0.54.164` (`versionCode=512814883`, `minSdk=28`, `targetSdk=37`)
- **APK Splits (3)**: `base.apk`, `split_config.arm64_v8a.apk`, `split_config.xxhdpi.apk`
- **Application Entry**: `com.instagram.barcelona.app.BarcelonaAppShell`
- **Signing Certs (SHA-256)**: `3257d599a49d2c961a471ca9843f59d341a405884583fc087df4237b733bbd6d`, `5367570bad488d8da6a0fab78d9766a1a4c23c3c70fac0ad2e91c8f0bd58b432`, `8f38da6b4dc34b1900353bde4630043198cbe3ef7214151f86679cd000c90500`
- **DEX Footprint**: `19` DEX files, `152,901` class definitions
- **Native Libraries**: `93` `.so` binaries (sample: `libMDCoreDGWServiceHandleImplMCFBridgejni.so`, `libMDCoreDGWStateSubscriptionMCFBridgejni.so`, `libacamera-waveform.so`, `libandroidx.graphics.path.so`, `libard_element_delivery_facade_hybrid.so`, `libardcache-basic-impl-jni.so`, `libardcache-unavailable.so`, `libarfx_ard_element_delivery.so`)

### Verified Exact DEX Hook Targets (`class_data_off` Confirmed)

- **`Lcom/instagram/barcelona/app/BarcelonaAppShell;`** (`classes10.dex`): `A00()V`, `A01(LX/0265;)V`, `Aq7()Landroid/content/res/Resources;`, `D5R()LX/07lu;`, `attachBaseContext(Landroid/content/Context;)V`, `getCacheDir()Ljava/io/File;`, `getDir(Ljava/lang/String;I)Ljava/io/File;`, `getResources()Landroid/content/res/Resources;`
- **`Lcom/fbpay/customtabs/CustomTabsActivity;`** (`classes17.dex`): `onCreate(Landroid/os/Bundle;)V`, `onNewIntent(Landroid/content/Intent;)V`, `onResume()V`
- **`Lcom/instagram/barcelona/inappbrowser/fragments/ThreadsBrowserLiteActivity;`** (`classes6.dex`): `A1D()LX/02AK;`, `A1E()V`, `CX6()LX/0146;`, `Dir(ILjava/lang/String;Landroid/os/Bundle;)V`, `getModuleClass()Ljava/lang/Class;`, `getModuleName()Ljava/lang/String;`, `getModuleNameV2()Ljava/lang/String;`, `onActionModeFinished(Landroid/view/ActionMode;)V`

### Key Manifest & Surface Findings

- **Key Activities**: `com.facebook.oauthaccountlinking.OAuthAccountLinkingActivity`, `com.facebook.oxygen.preloads.integration.install.ig4a.barcelonafullscreen.BarcelonaCustomInstallActivity`, `com.facebook.oxygen.preloads.integration.install.ig4a.xavfullscreen.XavFbInstallVariantActivity`, `com.facebook.privacy.consent.bloks.instagram.InstagramConsentFlowHostActivity`, `com.facebook.privacy.consent.bloks.instagram.InstagramConsentOpenIABUrlActivity`, `com.instagram.barcelona.fx.oauthaccountlinking.BcnOAuthAccountLinkingActivity`, `com.instagram.barcelona.inappbrowser.fragments.ThreadsBrowserLiteActivity`, `com.instagram.barcelona.login.activity.LoginActivity`, `com.instagram.barcelona.mainactivity.BarcelonaActivity`, `com.instagram.barcelona.profile.usermenu.qrcamera.ThreadsQRCodeCameraActivity`
- **ads_sponsored** (30+ hits): `Lcom/crossapp/graphql/facebook/enums/stringdefs/GraphQLMarketplaceThreadviewItemBannerCtaActionTypeSet;`, `Lcom/facebook/breakpad/BreakpadManager;`, `Lcom/facebook/gl/exceptions/EglBadConfigException;`, `Lcom/facebook/odin/voltron/VoltronDownloadManager;`, `Lcom/instagram/api/schemas/IGAdFeedAdaptiveCTADataImpl;`
- **browser_links** (30+ hits): `Lcom/facebook/browser/lite/chrome/widgets/progressbar/BrowserLiteProgressBar;`, `Lcom/fbpay/customtabs/CustomTabsActivity;`, `Lcom/instagram/api/schemas/ImmutablePandoOpenEditsDeepLinkCommand;`, `Lcom/instagram/api/schemas/OpenEditsDeepLinkCommand;`, `Lcom/instagram/api/schemas/OpenEditsDeepLinkCommandImpl;`
- **telemetry_analytics** (30+ hits): `Lcom/facebook/cameracore/logging/spars/xplatimpl/XplatRawEventLogger;`, `Lcom/facebook/cameracore/mediapipeline/services/analyticslogger/interfaces/BugReportLogger;`, `Lcom/facebook/cameracore/mediapipeline/services/uicontrol/OnAdjustableValueChangedListener;`, `Lcom/facebook/rsys/networktelemetry/gen/NetworkTelemetryFeatureFactory$CProxy;`, `Lcom/facebook/rtc/logging/connectfunnel/structuredlogger/StructuredAnalyticsLoggerConverter;`
- **settings_ui** (10+ hits): `Lcom/instagram/barcelona/settings/PodcastRssFeedSettingsViewModel;`, `Lcom/instagram/quickpromotion/debug/devtool/QuickPromotionIGInternalSettingsActivity;`, `Lcom/instagram/settings2/core/viewmodel/SettingsScreenViewModel$special$$inlined$combineTransform$1$2;`, `Lcom/instagram/settings2/core/viewmodel/SettingsScreenViewModel;`, `Lcom/instagram/settings2/ui/SettingsScreenNavigator$navigateToBloksScreen$1;`
- **upsell_nag_ai** (30+ hits): `Lcom/facebook/rp/platform/metaai/rsys/service/MetaAICallDismissalService;`, `Lcom/instagram/api/schemas/ImmutablePandoTextAppMetaAiBotCitation;`, `Lcom/instagram/api/schemas/ImmutablePandoTextAppOnboardingMultiSelectorItem;`, `Lcom/instagram/api/schemas/ImmutablePandoTextAppOnboardingSelectorItem;`, `Lcom/instagram/api/schemas/ImmutablePandoTextAppOnboardingSetUpSection;`
- **anti_tamper** (19+ hits): `Lcom/google/android/gms/internal/safetynet/zza;`, `Lcom/google/android/gms/internal/safetynet/zzb;`, `Lcom/google/android/gms/internal/safetynet/zzf;`, `Lcom/google/android/gms/internal/safetynet/zzg;`, `Lcom/google/android/gms/internal/safetynet/zzh;`

## 7. HYPIC (`com.xt.retouchoversea` v10.4.0)

- **Version**: `10.4.0` (`versionCode=104080`, `minSdk=23`, `targetSdk=36`)
- **APK Splits (4)**: `base.apk`, `split_config.arm64_v8a.apk`, `split_config.vi.apk`, `split_config.xxhdpi.apk`
- **Application Entry**: `com.xt.retouch.MainApplication`
- **Signing Certs (SHA-256)**: `3257d599a49d2c961a471ca9843f59d341a405884583fc087df4237b733bbd6d`, `bb3afb81a8a2c4fd8cdb786f09afe378d29859ecbcef82365590bf3787e64a7c`
- **DEX Footprint**: `8` DEX files, `104,032` class definitions
- **Native Libraries**: `131` `.so` binaries (sample: `libAGFX.so`, `libByteVC1_dec.so`, `libCepEngine.so`, `libEncryptor.so`, `libTTMachineCore.so`, `libalog.so`, `libandroidx.graphics.path.so`, `libanimax.so`)

### Verified Exact DEX Hook Targets (`class_data_off` Confirmed)

- **`Lcom/appsflyer/AppsFlyerLib;`** (`classes.dex`): `getInstance()Lcom/appsflyer/AppsFlyerLib;`
- **`Lcom/light/beauty/settings/ttsettings/module/AlbumBannerAdSwitch;`** (`classes3.dex`): `getAlbum_banner_ad_enable()I`, `setAlbum_banner_ad_enable(I)V`
- **`Lcom/light/beauty/settings/ttsettings/module/GalleryBannerAdSwitch;`** (`classes3.dex`): `getGallery_banner_ad_enable()I`, `setGallery_banner_ad_enable(I)V`
- **`Lcom/xt/retouch/MainApplication;`** (`classes5.dex`): `attachBaseContext(Landroid/content/Context;)V`, `getApplicationContext()Landroid/content/Context;`, `onCreate()V`
- **`Lcom/xt/retouch/settings/SettingsActivity;`** (`classes7.dex`): `a0(Lcom/xt/retouch/settings/SettingsActivity;)V`, `M()Z`, `Z()V`, `b0()Ljava/lang/String;`, `c0()Lou2/b;`, `d0(Lou2/b;)V`, `onCreate(Landroid/os/Bundle;)V`, `onDestroy()V`

### Key Manifest & Surface Findings

- **Key Activities**: `com.bytedance.privacy.debug.ui.DebugToolActivity`, `com.facebook.CustomTabMainActivity`, `com.xt.edit.aigc.loading.AIGCLoadingActivity`, `com.xt.edit.design.cutout.aipadding.AiPaddingActivity`, `com.xt.retouch.feed.impl.UserHomeActivity`, `com.xt.retouch.login.LoginActivity`, `com.xt.retouch.login.email.EmailBirthdayPickerActivity`, `com.xt.retouch.login.email.EmailLoginActivity`, `com.xt.retouch.rtagent.assist.profile.upload.ProfileUploadActivity`, `com.xt.retouch.search.impl.HomeSearchActivity`
- **ads_sponsored** (30+ hits): `Lcom/bytedance/corecamera/debug/CameraDebugConfig$loadConfig$1$mutableMap$1;`, `Lcom/bytedance/ttnet/TTNetThreadConfigInfoManager;`, `Lcom/lemon/librespool/model/gen/ThreadConfig;`, `Lcom/light/beauty/settings/ttsettings/module/AlbumBannerAdSwitch;`, `Lcom/light/beauty/settings/ttsettings/module/GalleryBannerAdSwitch;`
- **browser_links** (30+ hits): `Lcom/appsflyer/deeplink/DeepLink;`, `Lcom/appsflyer/deeplink/DeepLinkListener;`, `Lcom/appsflyer/deeplink/DeepLinkResult$Error;`, `Lcom/appsflyer/deeplink/DeepLinkResult$Status;`, `Lcom/appsflyer/deeplink/DeepLinkResult;`
- **telemetry_analytics** (30+ hits): `Lcom/appsflyer/AFInAppEventParameterName;`, `Lcom/appsflyer/AFInAppEventType;`, `Lcom/appsflyer/AFKeystoreWrapper;`, `Lcom/appsflyer/AFLogger$LogLevel;`, `Lcom/appsflyer/AFPurchaseDetails;`
- **settings_ui** (21+ hits): `Lcom/bytedance/geckox/AppSettingsManager$IGeckoAppSettings;`, `Lcom/bytedance/geckox/AppSettingsManager$a;`, `Lcom/bytedance/geckox/AppSettingsManager;`, `Lcom/bytedance/push/settings/annotation/AppSettingSetter;`, `Lcom/xt/retouch/settings/SettingsActivity;`
- **upsell_nag_ai** (24+ hits): `Lcom/ss/android/xt/vesdk/VEWatermarkParam$VEWatermarkEntity$a;`, `Lcom/ss/android/xt/vesdk/VEWatermarkParam$VEWatermarkEntity;`, `Lcom/ss/android/xt/vesdk/VEWatermarkParam$VEWatermarkMask$a;`, `Lcom/ss/android/xt/vesdk/VEWatermarkParam$VEWatermarkMask;`, `Lcom/ss/android/xt/vesdk/VEWatermarkParam$a;`
- **anti_tamper** (25+ hits): `Lcom/bytedance/mobsec/metasec/ov/MS;`, `Lcom/bytedance/mobsec/metasec/ov/MSB;`, `Lcom/bytedance/mobsec/metasec/ov/a$a;`, `Lcom/bytedance/mobsec/metasec/ov/a;`, `Lcom/bytedance/mobsec/metasec/ov/b;`

## 8. BOOKING (`com.booking` v71.8)

- **Version**: `71.8` (`versionCode=32253`, `minSdk=32`, `targetSdk=37`)
- **APK Splits (3)**: `base.apk`, `split_config.arm64_v8a.apk`, `split_config.xxhdpi.apk`
- **Application Entry**: `com.booking.BookingApplication`
- **Signing Certs (SHA-256)**: `3257d599a49d2c961a471ca9843f59d341a405884583fc087df4237b733bbd6d`, `6ac8c8a9e6f36e14e52a0a0515a36b7066e720a1b0c8a1b059e0781750a87199`
- **DEX Footprint**: `17` DEX files, `177,560` class definitions
- **Native Libraries**: `12` `.so` binaries (sample: `libTMXProfiling-8.0-93-jni.so`, `liba440.so`, `libandroidx.graphics.path.so`, `libbb7cbb.so`, `libconscrypt_jni.so`, `libd124.so`, `libdatastore_shared_counter.so`, `libembrace-native.so`)

### Verified Exact DEX Hook Targets (`class_data_off` Confirmed)

- **`Lcom/booking/BookingApplication;`** (`classes.dex`): `attachBaseContext(Landroid/content/Context;)V`, `getApplicationContext()Landroid/content/Context;`, `getBuildRuntimeHelper()Lcom/booking/RuntimeHelper;`, `getResources()Landroid/content/res/Resources;`, `getWorkManagerConfiguration()Landroidx/work/Configuration;`, `inject(Lcom/booking/di/InjectableAppComponentFactory;)V`, `onConfigurationChanged(Landroid/content/res/Configuration;)V`, `onCreate()V`
- **`Lcom/booking/ads/consent/GoogleAdsConsentHelper;`** (`classes.dex`): `<init>` only
- **`Lcom/booking/commonui/web/WebViewActivity;`** (`classes17.dex`): `setupWebSettings(Landroid/webkit/WebSettings;)V`
- **`Lcom/booking/deeplinkui/BookingDeeplinkWebViewActivity;`** (`classes17.dex`): `createBookingUrlInterceptor()Lcom/booking/deeplinkui/BookingDeeplinksWebViewUrlInterceptor;`, `createUrlInterceptors()Ljava/util/List;`

### Key Manifest & Surface Findings

- **Key Activities**: `com.adyen.threeds2.internal.ui.activity.ChallengeActivity`, `com.booking.attractions.orchestrator.navigation.deeplink.AttractionsDeeplinkActivityDecoder`, `com.booking.cars.postbook.webview.presentation.CarsWebViewManageBookingActivity`, `com.booking.commonui.web.WebViewActivity`, `com.booking.damagepayment.deeplink.DamagePaymentDeeplinkActivityDecoder`, `com.booking.damagepayment.ui.DDPaymentWebviewActivity`, `com.booking.deeplink.decoder.AssistantShortcutDeeplinkActivityDecoder`, `com.booking.deeplink.decoder.FlightsDeeplinkActivityDecoderAPI35`, `com.booking.deeplink.decoder.FlightsOrderDeeplinkActivityDecoder`, `com.booking.deeplink.decoder.GuestMessagingDecoderDeeplinkActivity`
- **ads_sponsored** (30+ hits): `Lcom/booking/ads/consent/GoogleAdsConsentHelper;`, `Lcom/booking/nativeads/id5/data/di/internal/ID5LifecycleBindingsModule$Companion$BindHandleAuthenticationChangeUseCaseMetroFactory$Companion;`, `Lcom/booking/nativeads/id5/data/di/internal/ID5LifecycleBindingsModule$Companion$BindHandleAuthenticationChangeUseCaseMetroFactory;`, `Lcom/booking/nativeads/id5/data/eligibility/DefaultID5ConsentProvider$MetroFactory$Companion;`, `Lcom/booking/nativeads/id5/data/eligibility/DefaultID5ConsentProvider$MetroFactory;`
- **browser_links** (30+ hits): `Lcom/booking/accommodations/searchresults/deeplink/parser/SearchQueryUriParser$Companion;`, `Lcom/booking/accommodations/searchresults/deeplink/parser/SearchQueryUriParser;`, `Lcom/booking/accommodations/searchresults/deeplink/parser/SearchResultsUriParser;`, `Lcom/booking/accommodations/searchresults/deeplink/parser/SearchUriParser;`, `Lcom/booking/appindex/presentation/deeplink/HomePageDeeplinkActionHandler;`
- **telemetry_analytics** (30+ hits): `Lcom/booking/appsflyerservices/consent/AppsFlyerConsentHelper$setDMAConsentOnAppsFlyer$1;`, `Lcom/booking/appsflyerservices/consent/AppsFlyerConsentHelper;`, `Lcom/booking/appsflyerservices/consent/AppsFlyerMarketingConsentTracker;`, `Lcom/booking/appsflyerservices/consent/AppsFlyerMarketingEvent;`, `Lcom/booking/appsflyerservices/tracker/AppsFlyerProvider$Companion;`
- **settings_ui** (30+ hits): `Lcom/booking/accommodations/searchresults/list/presentation/debugsettings/SRDebugSettingsActivity$Companion;`, `Lcom/booking/accommodations/searchresults/list/presentation/debugsettings/SRDebugSettingsActivity;`, `Lcom/booking/accommodations/searchresults/list/presentation/di/SearchResultsScreenUiModule$Companion$ProvidePrivacySettingsMetroFactory;`, `Lcom/booking/attractions/deeplink/intent/DeviceAppSettingsIntentKt;`, `Lcom/booking/attractions/search/ui/navigation/SearchNavigationRoute$DeviceAppSettings;`
- **upsell_nag_ai** (30+ hits): `Lcom/booking/appindex/presentation/activity/SearchActivity$observeGeniusOnboarding$$inlined$viewModels$default$2;`, `Lcom/booking/appindex/presentation/activity/SearchActivity$observeGeniusOnboarding$$inlined$viewModels$default$3;`, `Lcom/booking/appindex/presentation/activity/SearchActivity$observeGeniusOnboarding$1$1$1;`, `Lcom/booking/appindex/presentation/activity/SearchActivity$observeGeniusOnboarding$1$1;`, `Lcom/booking/appindex/presentation/activity/SearchActivity$observeGeniusOnboarding$1;`
- **anti_tamper** (27+ hits): `Lcom/booking/features/cars/ui/components/termssection/PrivacyConsentUiModel;`, `Lcom/booking/features/cars/ui/components/termssection/RegulatoryTextUiModel;`, `Lcom/booking/features/cars/ui/components/termssection/TermsLinkUiModel;`, `Lcom/booking/features/cars/ui/components/termssection/TermsSectionKt$$ExternalSyntheticLambda10;`, `Lcom/booking/features/cars/ui/components/termssection/TermsSectionKt$$ExternalSyntheticLambda1;`

## 9. 1111 (`com.cloudflare.onedotonedotonedotone` v6.38.12)

- **Version**: `6.38.12` (`versionCode=5722`, `minSdk=24`, `targetSdk=36`)
- **APK Splits (4)**: `base.apk`, `split_config.arm64_v8a.apk`, `split_config.vi.apk`, `split_config.xxhdpi.apk`
- **Application Entry**: `com.cloudflare.app.App`
- **Signing Certs (SHA-256)**: `273a3a5e09dc720d3b3945162e724d9a69b21fc542bed7457f115966b145e8bc`, `3257d599a49d2c961a471ca9843f59d341a405884583fc087df4237b733bbd6d`
- **DEX Footprint**: `2` DEX files, `24,449` class definitions
- **Native Libraries**: `9` `.so` binaries (sample: `libcrashlytics-common.so`, `libcrashlytics-handler.so`, `libcrashlytics-trampoline.so`, `libcrashlytics.so`, `libjnidispatch.so`, `libnativetunnel.so`, `libtraceroute.so`, `libtun2socks.so`)

### Verified Exact DEX Hook Targets (`class_data_off` Confirmed)

- **`Lcom/cloudflare/app/App;`** (`classes.dex`): `androidInjector()Ldagger/android/AndroidInjector;`, `onCreate()V`
- **`Lcom/cloudflare/app/presentation/main/SplashActivity;`** (`classes.dex`): `i()V`, `onBackPressed()V`, `onCreate(Landroid/os/Bundle;)V`
- **`Lcom/cloudflare/app/presentation/settings/SettingsActivity;`** (`classes.dex`): `c(Landroid/app/Activity;Ljava/lang/String;)V`, `onBackPressed()V`, `onCreate(Landroid/os/Bundle;)V`, `onDestroy()V`, `onResume()V`
- **`Lcom/cloudflare/app/presentation/settings/WarpSettingsActivity;`** (`classes.dex`): `i(Lcom/cloudflare/app/presentation/settings/WarpSettingsActivity;Lcom/cloudflare/app/presentation/settings/WarpSettingsViewModel$ViewState;)V`, `j()Lcom/cloudflare/app/presentation/settings/WarpSettingsViewModel;`, `k()V`, `l(Lcom/cloudflare/app/presentation/settings/WarpSettingsViewModel$ViewState;)V`, `onCreate(Landroid/os/Bundle;)V`, `onDestroy()V`, `onResume()V`

### Key Manifest & Surface Findings

- **Key Activities**: `com.cloudflare.app.presentation.localdomainfallback.LocalDomainFallbackActivity`, `com.cloudflare.app.presentation.main.MainActivity`, `com.cloudflare.app.presentation.main.SplashActivity`, `com.cloudflare.app.presentation.onboarding.PrivacyAgreementActivity`, `com.cloudflare.app.presentation.settings.ConnectionOptionsActivity`, `com.cloudflare.app.presentation.settings.LegalSettingsActivity`, `com.cloudflare.app.presentation.settings.SettingsActivity`, `com.cloudflare.app.presentation.settings.TunnelProtocolActivity`, `com.cloudflare.app.presentation.settings.WarpSettingsActivity`, `com.cloudflare.app.presentation.settings.WarpUnlimitedInterstitialActivity`
- **ads_sponsored** (1+ hits): `Lcom/google/firebase/crashlytics/ndk/CrashpadController;`
- **browser_links** (3+ hits): `Lzendesk/support/DeepLinkToRequestActionHandler;`, `Lzendesk/support/DeepLinkingBroadcastReceiver;`, `Lzendesk/support/DeepLinkingBroadcastReceiver_MembersInjector;`
- **telemetry_analytics** (30+ hits): `Lcom/google/android/gms/common/internal/ConnectionTelemetryConfiguration;`, `Lcom/google/android/gms/common/internal/RootTelemetryConfigManager;`, `Lcom/google/android/gms/common/internal/RootTelemetryConfiguration;`, `Lcom/google/android/gms/common/internal/TelemetryData;`, `Lcom/google/android/gms/common/internal/TelemetryLogging;`
- **settings_ui** (30+ hits): `Lcom/cloudflare/app/di/DaggerAPI24AppComponent$DNSSettingsActivitySubcomponentFactory;`, `Lcom/cloudflare/app/di/DaggerAPI24AppComponent$DNSSettingsActivitySubcomponentImpl;`, `Lcom/cloudflare/app/di/DaggerAPI24AppComponent$FamiliesSettingsActivitySubcomponentFactory;`, `Lcom/cloudflare/app/di/DaggerAPI24AppComponent$FamiliesSettingsActivitySubcomponentImpl;`, `Lcom/cloudflare/app/di/DaggerAPI24AppComponent$SettingsActivitySubcomponentFactory;`
- **upsell_nag_ai** (30+ hits): `Lcom/cloudflare/app/databinding/ActivityOnboardingBinding;`, `Lcom/cloudflare/app/databinding/FragmentOnboardingWhatIsWarpBinding;`, `Lcom/cloudflare/app/di/DaggerAPI24AppComponent$OnboardingActivitySubcomponentFactory;`, `Lcom/cloudflare/app/di/DaggerAPI24AppComponent$OnboardingActivitySubcomponentImpl;`, `Lcom/cloudflare/app/di/DaggerAPI24AppComponent$SplashActivitySubcomponentFactory;`
- **anti_tamper** (4+ hits): `Lcom/google/android/gms/common/GmsSignatureVerifier;`, `Lcom/google/android/gms/common/GoogleSignatureVerifier;`, `Lcom/google/android/gms/common/PackageSignatureVerifier;`, `Lokhttp3/internal/SuppressSignatureCheck;`

## 10. DUOLINGO (`com.duolingo` v6.108.3)

- **Version**: `6.108.3` (`versionCode=2514`, `minSdk=32`, `targetSdk=36`)
- **APK Splits (3)**: `base.apk`, `split_config.arm64_v8a.apk`, `split_config.xxhdpi.apk`
- **Application Entry**: `com.duolingo.core.DuoApp`
- **Signing Certs (SHA-256)**: `1233ff6de4c70ef4d7deae54af15b167fc7cfd2539517bd2175870f3cb771731`, `3257d599a49d2c961a471ca9843f59d341a405884583fc087df4237b733bbd6d`
- **DEX Footprint**: `10` DEX files, `91,115` class definitions
- **Native Libraries**: `30` `.so` binaries (sample: `libUberchordAudio.so`, `lib_burst_generated.so`, `libandroidx.graphics.path.so`, `libapminsighta.so`, `libapminsightb.so`, `libbuffer_pgl.so`, `libc++_shared.so`, `libdatastore_shared_counter.so`)

### Verified Exact DEX Hook Targets (`class_data_off` Confirmed)

- **`Lcom/duolingo/core/DuoApp;`** (`classes.dex`): `a()Lqh9;`, `b()Lkpb0;`, `onCreate()V`
- **`Lcom/adjust/sdk/ActivityHandler;`** (`classes.dex`): `A(Lcom/adjust/sdk/ActivityHandler;Lcom/adjust/sdk/AdjustDeeplink;J)V`, `B(Lcom/adjust/sdk/ActivityHandler;)V`, `C(Lcom/adjust/sdk/ActivityHandler;)V`, `D(Lcom/adjust/sdk/ActivityHandler;Lcom/adjust/sdk/AdjustPlayStorePurchase;Lcom/adjust/sdk/OnPurchaseVerificationFinishedListener;)V`, `E(Lcom/adjust/sdk/ActivityHandler;Lcom/adjust/sdk/AdjustPlayStoreSubscription;)V`, `F(Lcom/adjust/sdk/ActivityHandler;Lcom/adjust/sdk/AdjustPlayStorePurchase;Lcom/adjust/sdk/OnPurchaseVerificationFinishedListener;)V`, `G(Ljava/lang/String;Ljava/lang/String;Lcom/adjust/sdk/ActivityHandler;)V`, `H(Lcom/adjust/sdk/AdjustThirdPartySharing;Lcom/adjust/sdk/ActivityHandler;)V`
- **`Lcom/bytedance/sdk/openadsdk/activity/single/TTAdActivity;`** (`classes4.dex`): `phb()V`, `rw()V`, `vv()V`, `onAttachedToWindow()V`, `onBackPressed()V`, `onCreate(Landroid/os/Bundle;)V`, `onDestroy()V`, `onPause()V`
- **`Lcom/bytedance/sdk/openadsdk/activity/single/TTAppOpenAdActivity;`** (`classes4.dex`): `ac()V`, `ac(Lcom/bytedance/sdk/openadsdk/activity/single/TTAppOpenAdActivity;)V`, `azo(Lcom/bytedance/sdk/openadsdk/activity/single/TTAppOpenAdActivity;)I`, `bn()I`, `bn(Lcom/bytedance/sdk/openadsdk/activity/single/TTAppOpenAdActivity;)Lcom/bytedance/sdk/openadsdk/component/dd/qtm;`, `bxs(Lcom/bytedance/sdk/openadsdk/activity/single/TTAppOpenAdActivity;)F`, `bxs()V`, `ckp()V`
- **`Lcom/bytedance/sdk/openadsdk/activity/single/TTFullScreenVideoActivity;`** (`classes4.dex`): `ok()V`, `phb(I)V`, `qtm(Lcom/bytedance/sdk/openadsdk/core/model/do;)Z`, `uc(Lcom/bytedance/sdk/openadsdk/activity/single/TTFullScreenVideoActivity;)V`, `uc(Lcom/bytedance/sdk/openadsdk/core/model/do;)Z`, `bn()V`, `ckp()V`, `dd()V`
- **`Lcom/bytedance/sdk/openadsdk/activity/single/TTFullScreenExpressVideoActivity;`** (`classes4.dex`): `cv()Ljava/util/Map;`, `gzm()Landroid/widget/FrameLayout;`, `hvc()Z`, `onCreate(Landroid/os/Bundle;)V`, `uc(JJ)V`, `vpw()V`, `whk()V`, `yz()Z`

### Key Manifest & Surface Findings

- **Key Activities**: `com.bytedance.sdk.openadsdk.activity.single.TTAdActivity`, `com.bytedance.sdk.openadsdk.activity.single.TTAppOpenAdActivity`, `com.bytedance.sdk.openadsdk.activity.single.TTAppOpenAdTransActivity`, `com.bytedance.sdk.openadsdk.activity.single.TTCeilingLandingPageActivity`, `com.bytedance.sdk.openadsdk.activity.single.TTDelegateActivity`, `com.bytedance.sdk.openadsdk.activity.single.TTFullScreenExpressVideoActivity`, `com.bytedance.sdk.openadsdk.activity.single.TTFullScreenVideoActivity`, `com.bytedance.sdk.openadsdk.activity.single.TTLandingPageActivity`, `com.bytedance.sdk.openadsdk.activity.single.TTPlayableLandingPageActivity`, `com.bytedance.sdk.openadsdk.activity.single.TTRewardExpressVideoActivity`
- **ads_sponsored** (30+ hits): `Lcom/bytedance/sdk/component/embedapplog/PangleEncryptConstant$CryptDataScene;`, `Lcom/bytedance/sdk/component/embedapplog/PangleEncryptManager;`, `Lcom/bytedance/sdk/component/embedapplog/PangleEncryptUtilsType4;`, `Lcom/duolingo/ads/BackendInterstitialAdDecisionRequest;`, `Lcom/duolingo/data/ads/AdsConfig$Origin;`
- **browser_links** (23+ hits): `Lcom/adjust/sdk/AdjustDeeplink;`, `Lcom/adjust/sdk/OnDeeplinkResolvedListener;`, `Lcom/adjust/sdk/OnDeferredDeeplinkResponseListener;`, `Lcom/adjust/sdk/OnLastDeeplinkReadListener;`, `Lcom/duolingo/core/deeplink/DeepLinks;`
- **telemetry_analytics** (30+ hits): `Lcom/adjust/sdk/ActivityHandler$InternalState;`, `Lcom/adjust/sdk/ActivityHandler;`, `Lcom/adjust/sdk/ActivityKind;`, `Lcom/adjust/sdk/ActivityPackage;`, `Lcom/adjust/sdk/ActivityState;`
- **settings_ui** (23+ hits): `Lcom/duolingo/data/settings/PrivacySettings;`, `Lcom/duolingo/debug/RampUpDebugSettingsFragment;`, `Lcom/duolingo/debug/math/MathSessionDebugSettingsActivity;`, `Lcom/duolingo/feature/debug/settings/chess/ChessDebugSettingsActivity;`, `Lcom/duolingo/feature/debug/settings/chess/ChessMatchStartingFenDebugSettingsActivity;`
- **upsell_nag_ai** (30+ hits): `Lcom/duolingo/core/experiments/OnboardingLoadingProgressBarExperiment$MetroAutoBindings$Provide_com_duolingo_core_experiments_OnboardingLoadingProgressBarExperimentAsClientExperimentOfStarIntoSetMetroFactory$Companion;`, `Lcom/duolingo/core/experiments/OnboardingLoadingProgressBarExperiment$MetroAutoBindings$Provide_com_duolingo_core_experiments_OnboardingLoadingProgressBarExperimentAsClientExperimentOfStarIntoSetMetroFactory;`, `Lcom/duolingo/core/experiments/OnboardingLoadingProgressBarExperiment$MetroAutoBindings;`, `Lcom/duolingo/core/experiments/OnboardingLoadingProgressBarExperiment$special$$inlined$clientExperiment$default$1;`, `Lcom/duolingo/core/experiments/OnboardingLoadingProgressBarExperiment;`
- **anti_tamper** (4+ hits): `Lcom/duolingo/core/integrity/PlayIntegritySignalGatherer$IntegrityErrorCode;`, `Lcom/duolingo/core/integrity/SecuritySignal$PlayIntegrityToken;`, `Lcom/facebook/appevents/integrity/IntegrityManager;`, `Lokhttp3/internal/SuppressSignatureCheck;`

## 11. WAZE (`com.waze` v5.29.5.0)

- **Version**: `5.29.5.0` (`versionCode=1030759`, `minSdk=32`, `targetSdk=36`)
- **APK Splits (4)**: `base.apk`, `split_config.arm64_v8a.apk`, `split_config.vi.apk`, `split_config.xxhdpi.apk`
- **Application Entry**: `com.waze.mobile.WazeMobileApplication`
- **Signing Certs (SHA-256)**: `03637f6c5d8f604e6fdb79a6ffbfa578de4e318f8da22fc6106665247f8807d7`, `3257d599a49d2c961a471ca9843f59d341a405884583fc087df4237b733bbd6d`
- **DEX Footprint**: `10` DEX files, `62,343` class definitions
- **Native Libraries**: `9` `.so` binaries (sample: `libandroidx.graphics.path.so`, `libcrashlytics-common.so`, `libcrashlytics-handler.so`, `libcrashlytics-trampoline.so`, `libcrashlytics.so`, `libimage_processing_util_jni.so`, `libogg_opus_encoder.so`, `libsurface_util_jni.so`)

### Verified Exact DEX Hook Targets (`class_data_off` Confirmed)

- **`Lcom/google/android/gms/ads/identifier/AdvertisingIdTelemetryLogger;`** (`classes4.dex`): `$r8$lambda$EsnvHWZ96h9CGAJW2kln4JR9tJk(Lcom/google/android/gms/ads/identifier/AdvertisingIdTelemetryLogger;JLjava/lang/Exception;)V`, `getInstance(Landroid/content/Context;)Lcom/google/android/gms/ads/identifier/AdvertisingIdTelemetryLogger;`, `lambda$logThrottledEvent$0(JLjava/lang/Exception;)V`, `shouldSendLog(J)Z`, `logThrottledEvent(IIJJI)V`
- **`Lcom/waze/InternalWebBrowser;`** (`classes5.dex`): `g()Lorg/a/d/k/b;`, `h()V`, `onCreate(Landroid/os/Bundle;)V`, `onDestroy()V`
- **`Lcom/waze/mobile/WazeMobileApplication;`** (`classes5.dex`): `onCreate()V`

### Key Manifest & Surface Findings

- **Key Activities**: `com.spotify.sdk.android.authentication.LoginActivity`, `com.waze.InternalWebBrowser`, `com.waze.LaunchIconSadActivity`, `com.waze.MainActivity`, `com.waze.favorites.AddFavoriteActivity`, `com.waze.favorites.AddHomeWorkActivity`, `com.waze.reports.AddPlaceFlowActivity`, `com.waze.settings.CustomPromptsRecordingActivity`, `com.waze.settings.CustomVoicesFallbackVoicePickerActivity`, `com.waze.settings.SettingsCalendarSelectionActivity`
- **browser_links** (20+ hits): `Lcom/waze/DeeplinkUpdatesNativeManager;`, `Lcom/waze/DeeplinkUpdatesNativeManagerBase;`, `Lcom/waze/jni/protos/DeeplinkUpdate$1;`, `Lcom/waze/jni/protos/DeeplinkUpdate$ActionCase;`, `Lcom/waze/jni/protos/DeeplinkUpdate$Builder;`
- **telemetry_analytics** (30+ hits): `Lcom/google/android/gms/ads/identifier/AdvertisingIdTelemetryLogger$$ExternalSyntheticLambda0;`, `Lcom/google/android/gms/ads/identifier/AdvertisingIdTelemetryLogger;`, `Lcom/waze/jni/protos/NavigationSegment$1;`, `Lcom/waze/jni/protos/NavigationSegment$Builder;`, `Lcom/waze/jni/protos/NavigationSegment-IA;`
- **settings_ui** (1+ hits): `Lcom/waze/settings/tree/views/WazeSettingsView;`
- **upsell_nag_ai** (1+ hits): `Lcom/waze/uid/stats/UidStatsSender$OnboardingContext;`
- **anti_tamper** (6+ hits): `Lcom/google/firebase/appcheck/playintegrity/FirebaseAppCheckPlayIntegrityRegistrar;`, `Lcom/google/firebase/appcheck/playintegrity/a/a;`, `Lcom/google/firebase/appcheck/playintegrity/a/b;`, `Lcom/google/firebase/appcheck/playintegrity/a/c;`, `Lcom/google/firebase/appcheck/playintegrity/a/d;`
