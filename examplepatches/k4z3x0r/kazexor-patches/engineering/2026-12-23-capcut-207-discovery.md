# CapCut 20.7.0 · Android 20701600

Static survey of the installed APK set. Evidence samples identify code surfaces, not runtime validation. Base SHA-256 `cda19bcbcca87a683983e785a63fe99c1e731bc6fa4afdfaedd5297180e590a9`. Issues #25, #46, #60 remain unverified. No security notice, entitlement, network or telemetry changes.

## Discovery areas

- **bộ nhớ và dung lượng lưu trữ** — classes28.dex Lcoil3/disk/DiskCache; · classes33.dex Lcoil3/disk/DiskCacheKt; · classes10.dex Lcom/vega/diskcache/Util;
- **cài đặt ẩn và cờ thử nghiệm có sẵn trong app** — classes3.dex Lcom/vega/setting/UploadTosAbTest; · classes17.dex Lcom/lemon/config/DraftMainTabAbtest; · classes3.dex Lcom/vega/lynx/config/CodeCacheAbTest;
- **dùng ngoại tuyến và mạng yếu** — classes32.dex Lcom/ss/android/socialbase/downloader/downloader/NetworkRetryStrategy; · classes32.dex Lcom/ss/android/socialbase/downloader/core/module/pcdn/PCDNRetryPolicy; · classes31.dex Lcom/bytedance/common/wschannel/channel/impl/ok/policy/RetryPolicy;
- **khác biệt giữa các phiên bản** — 20.6.0 historical baseline 37 DEX vs 20.7.0 36 including asset. Older APK unavailable for method diff.
- **khả năng tiếp cận** — classes.dex Landroidx/core/view/AccessibilityDelegateCompat; · classes.dex Landroidx/recyclerview/widget/RecyclerViewAccessibilityDelegate; · classes22.dex Lcom/lynx/tasm/behavior/ui/accessibility/LynxAccessibilityDelegate;
- **khởi động và độ trễ** — MainActivity.onCreate HomeScreenToolWidget_medium unique match. No cold start measurement.
- **media và chia sẻ** — classes9.dex Lcom/vega/share/view/SharePanel; · classes9.dex Lcom/vega/shareapi/ISharePanelMgr; · classes8.dex Lcom/vega/core/data/SharePanelData;
- **pin, wakelock, công việc nền** — classes3.dex Lcom/google/android/gms/common/stats/WakeLockTracker; · classes2.dex Landroidx/work/impl/utils/WakeLocks; · classes11.dex Lcom/google/android/gms/stats/WakeLock;
- **quyền riêng tư và dữ liệu cục bộ** — classes32.dex Lcom/vungle/ads/VunglePrivacySettings; · classes29.dex Lcom/vega/shareapi/ClipBoardAccessConfig; · classes31.dex Lcom/applovin/sdk/AppLovinPrivacySettings;
- **thông báo** — classes3.dex Lcom/vega/launcher/push/PushReceiverSettings; · classes5.dex Lcom/lemon/longlink/IFrontierPushReceiver; · classes.dex Landroidx/core/app/NotificationChannelCompat;
- **tuỳ biến giao diện** — classes4.dex Lcom/vega/edward/templatecore/theme/ThemeManager; · classes34.dex Lcom/vega/edward/templatecore/theme/ThemeManagerKt; · classes4.dex Lcom/vega/edward/agent/theme/ThemeManager;
- **tính năng người dùng đang có** — classes5.dex Lcom/vega/tracing/TimeLine; · classes31.dex Lcom/airbnb/lottie/value/Keyframe; · classes2.dex Lcom/lemon/lv/config/KeyframeConfig;
- **điều hướng và thao tác lặp** — classes14.dex Lcom/vega/image/videotoimage/entry/VideoToImageMainActivity; · classes17.dex Lcom/vega/main/MainActivity; · classes17.dex Lcom/vega/main/BaseMainActivity;
- **độ phủ của patch hiện có** — patches-list.json at e5738e95 has zero CapCut entries. Six historical entries removed a9ea2658.
- **X** — 61969 short class descriptors in X. No stable semantic target from package names. Avoid obfuscated selectors.
- **com/bytedance/sdk** — classes28.dex Lcom/bytedance/sdk/openadsdk/FilterWord; · classes28.dex Lcom/bytedance/sdk/openadsdk/CacheDirFactory; · classes31.dex Lcom/bytedance/sdk/account/api/IAccountShare;
- **com/google/android** — classes25.dex Lcom/google/android/gms/ads/VideoOptions; · classes25.dex Lcom/google/android/gms/cloudmessaging/Rpc; · classes25.dex Lcom/google/android/gms/cloudmessaging/zza;
- **com/lemon/clipmonetize** — classes34.dex Lcom/lemon/clipmonetize/infra/ui/VideoMarqueeKt; · classes34.dex Lcom/lemon/clipmonetize/infra/settings/ISettings; · classes2.dex Lcom/lemon/clipmonetize/infra/settings/ExposeTime;
- **com/lemon/lv** — classes4.dex Lcom/lemon/lv/RecordTime; · classes12.dex Lcom/lemon/lv/data/AudioInfo; · classes12.dex Lcom/lemon/lv/data/TextAudio;
- **com/ss/android** — classes33.dex Lcom/ss/android/vesdk/VEEffect; · classes11.dex Lcom/ss/android/seccache/Encrypt; · classes33.dex Lcom/ss/android/vesdk/TERecorder;
- **com/vega/audio** — classes34.dex Lcom/vega/audio/BuildConfig; · classes34.dex Lcom/vega/audio/ConstantsKt; · classes30.dex Lcom/vega/audio/library/Beats;
- **com/vega/cutsameedit** — classes7.dex Lcom/vega/cutsameedit/api/DraftData; · classes7.dex Lcom/vega/cutsameedit/data/TemplateInfo; · classes10.dex Lcom/vega/cutsameedit/proxy/DraftWrapper;
- **com/vega/edit** — classes34.dex Lcom/vega/edit/di/VideoModule; · classes34.dex Lcom/vega/edit/filter/FilterExKt; · classes34.dex Lcom/vega/edit/video/BuildConfig;
- **com/vega/feedx** — classes10.dex Lcom/vega/feedx/main/bean/Videos; · classes3.dex Lcom/vega/feedx/search/FilterType; · classes8.dex Lcom/vega/feedx/util/FeedShareType;
- **com/vega/image** — classes14.dex Lcom/vega/image/exportsug/Scene; · classes14.dex Lcom/vega/image/edit/settings/TAG; · classes14.dex Lcom/vega/image/exportsug/SugInfo;
- **com/vega/libsticker** — classes34.dex Lcom/vega/libsticker/BuildConfig; · classes10.dex Lcom/vega/libsticker/viewmodel/Extra; · classes13.dex Lcom/vega/libsticker/StickerGestureEx;
- **com/vega/middlebridge** — classes27.dex Lcom/vega/middlebridge/swig/Crop; · classes25.dex Lcom/vega/middlebridge/swig/Track; · classes25.dex Lcom/vega/middlebridge/swig/Video;
- **com/xt/edit** — classes15.dex Lcom/xt/edit/EditActivity; · classes15.dex Lcom/xt/edit/api/SettingsUtil; · classes3.dex Lcom/xt/edit/design/EffectEdit;
- **com/xt/retouch** — classes34.dex Lcom/xt/retouch/export/BR; · classes34.dex Lcom/xt/retouch/settings/BR; · classes16.dex Lcom/xt/retouch/effect/ExtKt;
- **thành phần activity** — activity com.xt.edit.EditActivity · activity com.vega.edit.EditActivity · activity com.vega.recorder.WrapperActivity
- **thành phần activity-alias** — activity-alias com.vega.launcher.precondition.PreInstallConfirmActivity
- **thành phần provider** — provider com.bytedance.push.settings.storage.PushProvider · provider com.bytedance.apm.util.MultiProcessSharedPreferences · provider com.ss.android.token.AuthTokenMultiProcessSharedProvider
- **thành phần receiver** — receiver com.vega.share.third.ShareOtherReceiver · receiver com.vega.main.appwidget.provider.MiniTemplateWidgetProvider · receiver com.vega.main.appwidget.provider.MiddleTemplateWidgetProvider
- **thành phần service** — service com.vega.recorder.service.prompt.FloatPromptService · service com.vega.aivideoagent.cli.sandbox.BundledScriptSandboxService · service com.ss.android.socialbase.downloader.downloader.DownloadService

## Discovery decisions by score

- 14 · **CapCut Timeline Contrast** (validated) — ivPlayHead in BaseEditTrackFragment.initView and #FFFFFF in both MusicWavePreviewContent constructors. Each scoped match unique. Preserve geometry and visibility.
- 12 · **CapCut Export Readability** (validated) — finish_export_activity unique per ExportActivity and ImageExportActivity. Scope to the screen including results. No codec changes.
- 12 · **CapCut Studio Controls** (validated) — SettingActivity and HomeScreenToolWidget_medium each identify one onCreate(Bundle). Use host Settings and a launcher shortcut.
- 9 · **CapCut Isolated Workspace** (planned) — Manifest has 20 app providers, one external provider query and an activity alias. Isolate authority and permission names. Check coexistence before deployment.
- 6 · **CapCut Draft Recovery** (planned) — 196 cloud/autobackup classes. Local media completeness and rollback not demonstrated.
- 5 · **CapCut Local Caption Review** (planned) — Audio library and keyframe names alone do not establish offline transcription support.
- 4 · **CapCut Preview Quality** (planned) — ExportConfigPanel.A adjusts layout only. No verified preview-only encoder boundary.
- 1 · **Timeline ending removal** (rejected) — setNeedEpilogue modifies view state only. Native ending label already present.
- 0 · **Global network filtering** (rejected) — Issue #46 persisted after disabling telemetry. #60 asset loading not isolated. No safe broad intervention.
- -2 · **Force subscription and cloud features** (rejected) — Outside local UI scope. Preserve access controls.

## Implementation checkpoint · feat/capcut-207

## Follow-up evidence · 2026-12-24

- The four `com.lemon.lvoverseas.provider` literals remain in exactly `FileProviderUtilsKt.a(Context, File)`, `ConstantsKt.<clinit>()`, `HomeDraftManageMenuFragment$onViewCreated$2$4.invoke(Object)` and `MediaUtil.<clinit>()`. The clone patch scopes each replacement to its owning class and verifies the literal before rewriting.
- Camera HDR, camera FPS, multi-camera zoom and related capture switches are exposed by `VECameraConfigCenter.requestABInfo()` as VE configuration keys. The APK evidence does not show a stable local user-facing owner or a safe Morphe hook that can change these without changing camera policy globally. Status `UNSUPPORTED` for this version.
- Auto Backup has local manager classes, but the discovered workflow includes request/update calls and cloud-space selection. A local-only backup or draft rollback feature lacks a demonstrated offline persistence boundary. Status `SERVER_CONTROLLED` for the requested patch scope.
- Caption-related classes include reporting, tokenizer and recognition paths, but no unique local transcription entry point was proven. Status `IMPLEMENTED_UNVERIFIED` is not assigned because no Morphe implementation was added. The candidate remains `BLOCKED` pending a unique local integration point.

The discovery ranking records static feasibility only. The branch adds two Morphe patch definitions for Android API 26+ on CapCut 20.7.0. Neither is in the published bundle. The public catalog stays at 211 patches until bundle generation and validation.

- **CapCut Creator Accessibility** combines the first three findings. Six switches default off. Open the native Settings entry or launcher shortcut. Reopen the affected screen after changing colors. Test both music preview layouts, video timeline, export progress in both photo and video and the result screen. Verify the floating button disappears when disabled. The awake marker belongs to the export window and must be removed on pause without clearing any host flags. The storage preflight uses a 512 MiB free-space threshold and removes its warning when the threshold is restored or the switch is disabled.
- **CapCut Isolated Workspace** is opt-in. Four unique references to the app FileProvider were found in FileProviderUtilsKt, ConstantsKt, HomeDraftManageMenuFragment and MediaUtil. Only the clone rewrites those references. Verify sharing a disposable local file, relaunch, draft isolation and untouched stock package before relying on the clone. No sign-in or network compatibility claim.
- Global vibration suppression was rejected. VibrateUtil has callers outside the timeline. A view-only epilogue flag and FPS label layout code do not establish an export setting. No change was made to editing content, codec limits, storage, server features or host security checks.

Standalone Kotlin compilation against the cached Morphe 2.7.0 API and Java compilation against Android 36 succeeded. The CapCut extension tests pass with export-screen coverage and the 512 MiB storage threshold. The full `:patches:test :extensions:capcut:test` Gradle run passed after synchronizing the CapCut count in `PatchNameOriginalityTest`. The lifecycle extension now initializes preferences before exposing callbacks, tracks contrast overlays for removal when a switch is disabled, and removes export markers on pause. Applying the manifest function to a projection of stock manifest attributes produced 20 distinct new authorities and kept one external query unchanged. The 60-locale, 16-key generated pack uses machine translations, with spot checks only. T0 is PASS. T1 and T2 remain NOT_RUN because the KZX environment rejected the required heavy-gate operation for approval while the active policy disallows approval requests. T3, T4 and T5 remain blocked or not run downstream. The local worktree uses the main checkout's KZX tool directory. Test input is the six original APKs under ignored apks/capcut. Rollback consists of deselecting the two patches and rebuilding from stock. Preserve any local drafts before removing a clone.
