/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// G.

package me.toidicakhia.patches.locket

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.string

import com.android.tools.smali.dexlib2.AccessFlags

internal object LocketUnsendWindowFingerprint : Fingerprint(
    definingClass = "Lza8;",
    name = "w",
    parameters = listOf(
        "Lig4;",
        "Ljava/lang/String;"
    ),
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

internal object LocketGoldBadgeStateFingerprint : Fingerprint(
    definingClass = "Lks6;",
    name = "<init>",
    parameters = listOf(
        "Ljava/lang/Boolean;",
        "Ljava/lang/Boolean;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

internal object LocketHistoryReactionSenderFingerprint : Fingerprint(
    definingClass = "Led;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(string("expanded_picker"))
)

internal object LocketReactToMomentRequestFingerprint : Fingerprint(
    definingClass = "Ldfc;",
    name = "<init>",
    parameters = listOf(
        "I",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Lswg;",
        "Lswg;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

internal object LocketThemeInitFingerprint : Fingerprint(
    definingClass = "Lhi9;",
    name = "<clinit>",
    parameters = emptyList(),
    returnType = "V"
)

internal object LocketPlayerVolumeFingerprint : Fingerprint(
    definingClass = "Lys9;",
    name = "a",
    parameters = listOf(
        "I",
        "Ljava/lang/Object;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketCallableInvokeFingerprint : Fingerprint(
    definingClass = "Llr5;",
    name = "f",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Lpl3;"
    ),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketAppCheckTokenFingerprint : Fingerprint(
    definingClass = "Lmo5;",
    name = "c0",
    parameters = emptyList(),
    returnType = "Lcom/google/android/gms/tasks/Task;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL, AccessFlags.DECLARED_SYNCHRONIZED)
)

internal object LocketShareComposerFingerprint : Fingerprint(
    definingClass = "Lpk;",
    filters = listOf(string("Locket-share-"))
)

internal object LocketGroupMarkAsReadFingerprint : Fingerprint(
    definingClass = "Lwc;",
    name = "d",
    parameters = listOf(
        "Ljava/lang/String;",
        "J",
        "Lpl3;"
    ),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketMarkMomentViewedFingerprint : Fingerprint(
    definingClass = "Let5;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(string("markMomentAsViewed"))
)

val LocketCertificatePinnerCheckFingerprint = Fingerprint(
    definingClass = "Lokhttp3/CertificatePinner;",
    name = "b",
    parameters = listOf(
        "Ljava/lang/String;",
        "Lkotlin/jvm/functions/Function0;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

val LocketOkHostnameVerifierFingerprint = Fingerprint(
    definingClass = "Lokhttp3/internal/tls/OkHostnameVerifier;",
    name = "verify",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljavax/net/ssl/SSLSession;"
    ),
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

val LocketCertDigestFingerprint = Fingerprint(
    definingClass = "Lzxg;",
    name = "y",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;"
    ),
    returnType = "[B",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

internal object LocketProfileSupportSectionFingerprint : Fingerprint(
    definingClass = "Lnj6;",
    name = "invoke",
    parameters = listOf(
        "Ljava/lang/Object;",
        "Ljava/lang/Object;"
    ),
    returnType = "Ljava/lang/Object;"
)

internal object LocketMainActivityOnResumeFingerprint : Fingerprint(
    definingClass = "Lcom/locket/app/MainActivity;",
    name = "onResume",
    parameters = emptyList(),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

// 🐉 fingerprints-c123b3
internal object LocketMainActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/locket/app/MainActivity;",
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketMainActivityOnNewIntentFingerprint : Fingerprint(
    definingClass = "Lcom/locket/app/MainActivity;",
    name = "onNewIntent",
    parameters = listOf("Landroid/content/Intent;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketSentryAttachScreenshotFingerprint : Fingerprint(
    definingClass = "Lio/sentry/android/core/SentryAndroidOptions;",
    name = "setAttachScreenshot",
    parameters = listOf("Z"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC)
)

internal object LocketMainApplicationOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/locket/app/LocketApplication;",
    name = "onCreate",
    parameters = emptyList(),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketConfigSnapshotFingerprint : Fingerprint(
    definingClass = "Llp0;",
    name = "z0",
    parameters = listOf("Lwu5;"),
    returnType = "Lx95;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

internal object LocketWidgetAlarmScheduleFingerprint : Fingerprint(
    definingClass = "Lgd0;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(string("widget_refresh_periodic"))
)

/**
 * Home-screen widget renderer entry in 2.5.1 (`erg.j`, `qjg.j` in 2.4.1).
 * Takes `(Bundle, WidgetPresentation, WidgetImages, PendingIntent)` and returns
 * the built `RemoteViews`; `erg.a` holds the `Context`.
 */
internal object LocketWidgetRenderFingerprint : Fingerprint(
    definingClass = "Lurg;",
    name = "j",
    parameters = listOf(
        "Landroid/os/Bundle;",
        "Lzqg;",
        "Lnqg;",
        "Landroid/app/PendingIntent;"
    ),
    returnType = "Landroid/widget/RemoteViews;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketResourceFontFingerprint : Fingerprint(
    definingClass = "Lxz;",
    name = "f",
    parameters = listOf("Lc0d;"),
    returnType = "Landroid/graphics/Typeface;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketCameraStateInitFingerprint : Fingerprint(
    definingClass = "Lb72;",
    name = "<init>",
    parameters = listOf(
        "Le42;",
        "Ll32;",
        "I",
        "Z",
        "Z",
        "Z",
        "Z",
        "Ljava/lang/Boolean;",
        "Lma2;",
        "Ljava/lang/Boolean;",
        "Z",
        "Lci2;",
        "Ljava/lang/Boolean;",
        "I",
        "I",
        "Z"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

internal object LocketCameraControllerInitFingerprint : Fingerprint(
    definingClass = "Lja2;",
    name = "<init>",
    parameters = listOf(
        "Landroid/content/Context;",
        "Z",
        "Lf32;",
        "Lxo0;",
        "Ll32;",
        "Z",
        "Lki2;",
        "Lci2;",
        "Lpb4;",
        "Ls62;",
        "Lci;",
        "Lkotlin/jvm/functions/Function0;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

internal object LocketFeatureGatesFingerprint : Fingerprint(
    definingClass = "Lnn9;",
    name = "x",
    parameters = listOf("Lx95;"),
    returnType = "Ljava/util/LinkedHashMap;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

internal object LocketGoldAccessInitFingerprint : Fingerprint(
    definingClass = "Lrr6;",
    name = "<init>",
    parameters = listOf(
        "Z",
        "Ljava/util/Map;",
        "Z",
        "Z",
        "J",
        "J",
        "Ljava/util/Set;",
        "Lst6;",
        "Ljava/lang/Long;",
        "Z"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

internal object LocketRecordingDurationCheckFingerprint : Fingerprint(
    definingClass = "Lja2;",
    filters = listOf(literal(10001))
)

internal object LocketCaptureTriggerDurationCheckFingerprint : Fingerprint(
    definingClass = "Lxi2;",
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(literal(10001))
)

internal object LocketCaptureStateInitFingerprint : Fingerprint(
    definingClass = "Lfm2;",
    name = "<init>",
    parameters = listOf(
        "Z",
        "Z",
        "Ljqb;",
        "Lwa9;",
        "Z",
        "Z",
        "Ljava/lang/Integer;",
        "Z",
        "Z",
        "Ljava/lang/Long;",
        "Ljava/util/UUID;",
        "Landroid/graphics/Bitmap;",
        "Lq3c;",
        "Z",
        "Z",
        "Lthg;",
        "J",
        "Z"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

internal object LocketGoldAccessFingerprint : Fingerprint(
    definingClass = "Lnn9;",
    name = "v",
    parameters = listOf("Lx95;", "Lns6;"),
    returnType = "Lrr6;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

internal object LocketCameraJpegQualityFingerprint : Fingerprint(
    definingClass = "Lja2;",
    filters = listOf(string("jpegQuality"))
)

internal object LocketCameraConfigBuilderFingerprint : Fingerprint(
    definingClass = "Lwz7;",
    name = "<init>",
    parameters = listOf("Lwca;", "B"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

internal object LocketUseCaseCameraBindFingerprint : Fingerprint(
    definingClass = "Ll4g;",
    name = "b",
    parameters = listOf("Lz22;", "Lz22;", "Lm5g;", "Lm5g;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketCaptureFinalizeFingerprint : Fingerprint(
    definingClass = "Lzn4;",
    name = "c",
    parameters = listOf("Lgcb;", "Lkotlin/jvm/functions/Function1;"),
    returnType = "Lwa9;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(string("image.jpg"))
)

internal object LocketCameraSettingsResolveFingerprint : Fingerprint(
    definingClass = "Lj02;",
    name = "a",
    parameters = listOf("I"),
    returnType = "Lpb4;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketCameraSetZoomRatioFingerprint : Fingerprint(
    definingClass = "Ls02;",
    name = "e",
    parameters = listOf("F"),
    returnType = "Lk89;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketMessageActionInitFingerprint : Fingerprint(
    definingClass = "Lmy9;",
    name = "<init>",
    parameters = listOf(
        "Ljava/lang/String;",
        "I",
        "Ljava/lang/String;",
        "Z",
        "Z",
        "Lkotlin/jvm/functions/Function0;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

internal object LocketAmplitudeTrackFingerprint : Fingerprint(
    definingClass = "Lvu;",
    name = "j",
    parameters = listOf(
        "Lvu;",
        "Ljava/lang/String;",
        "Ljava/util/Map;",
        "I"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

internal object LocketAppsFlyerInitFingerprint : Fingerprint(
    definingClass = "Lcom/appsflyer/internal/AFa1ySDK;",
    name = "init",
    parameters = listOf(
        "Ljava/lang/String;",
        "Lcom/appsflyer/AppsFlyerConversionListener;",
        "Landroid/content/Context;"
    ),
    returnType = "Lcom/appsflyer/AppsFlyerLib;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketSentryAndroidInitFingerprint : Fingerprint(
    definingClass = "Loec;",
    name = "a",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Z",
        "Lcpa;",
        "Ljava/lang/String;",
        "D"
    ),
    returnType = "Lf6e;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

internal object LocketStoragePutFileFingerprint : Fingerprint(
    definingClass = "Lzwe;",
    name = "h",
    parameters = listOf(
        "Landroid/net/Uri;",
        "Lowe;"
    ),
    returnType = "Lr3g;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketFriendRowSubtitleFingerprint : Fingerprint(
    definingClass = "Lgh3;",
    name = "g",
    parameters = listOf(
        "Lak7;",
        "Lwj7;",
        "Z",
        "Lgo6;",
        "I"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

internal object LocketGroupUpdateApplierFingerprint : Fingerprint(
    definingClass = "Lqa7;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketDirectMessageMapperFingerprint : Fingerprint(
    definingClass = "Lgq5;",
    name = "d",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/util/Map;"
    ),
    returnType = "Lig4;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

internal object LocketCaptionLimitValidatorFingerprint : Fingerprint(
    definingClass = "Lls9;",
    name = "f",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "I",
        "Z",
        "Lkotlin/jvm/functions/Function0;"
    ),
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

internal object LocketCaptionInputFilterFingerprint : Fingerprint(
    definingClass = "Lpgb;",
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(literal(200))
)

internal object LocketDeletedMomentsQueryFingerprint : Fingerprint(
    definingClass = "Ldf4;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(string("deleted_moments"))
)

internal object LocketCameraControlVisibilityFingerprint : Fingerprint(
    definingClass = "Lx02;",
    name = "a",
    parameters = listOf(
        "Z",
        "Lu3a;",
        "Z",
        "Lnb3;",
        "Lgo6;",
        "I",
        "I"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

internal object LocketZoomControllerInitFingerprint : Fingerprint(
    definingClass = "Ls02;",
    name = "<init>",
    parameters = listOf(
        "Lj42;",
        "Lp15;",
        "Lg06;",
        "Lf46;",
        "Lfwe;",
        "Lksf;",
        "Lpm9;",
        "Ll2h;",
        "Lq2h;",
        "Lzw1;",
        "Ls5g;",
        "Ly5g;",
        "Lxig;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

internal object LocketLibraryImportLaunchFingerprint : Fingerprint(
    definingClass = "Lv7;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketLibraryPickResultFingerprint : Fingerprint(
    definingClass = "Lsm;",
    name = "b",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketVideoMediaPrepCheckFingerprint : Fingerprint(
    definingClass = "Li2e;",
    name = "d",
    parameters = listOf("Lwa9;", "Ljava/lang/String;"),
    returnType = "Lufg;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketVideoUploadCheckFingerprint : Fingerprint(
    definingClass = "Lfv2;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketVideoTransformFingerprint : Fingerprint(
    definingClass = "Lnfd;",
    name = "g",
    parameters = listOf(
        "Ljava/io/File;",
        "Ljava/io/File;",
        "Ljava/io/File;",
        "I",
        "Z",
        "Lql3;"
    ),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketVideoCropOutputCheckFingerprint : Fingerprint(
    definingClass = "Lxf5;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketAudioEncoderFactoryFingerprint : Fingerprint(
    definingClass = "Lr14;",
    name = "f",
    parameters = listOf(
        "La86;",
        "Landroid/media/metrics/LogSessionId;"
    ),
    returnType = "La14;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketSendDurationCheckFingerprint : Fingerprint(
    definingClass = "Lml;",
    filters = listOf(string("Gold access changed"))
)

internal object LocketZoomButtonFingerprint : Fingerprint(
    definingClass = "Lra2;",
    name = "a",
    parameters = listOf(
        "Lma2;",
        "Z",
        "Z",
        "Lu3a;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lgo6;",
        "I"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

internal object LocketUploadBitmapWriteFingerprint : Fingerprint(
    definingClass = "Lte7;",
    name = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Landroid/graphics/Bitmap;",
        "Loid;"
    ),
    returnType = "Lcfd;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(string(".pending"))
)

internal object LocketDraftMediaWriteFingerprint : Fingerprint(
    definingClass = "Li2e;",
    name = "c",
    parameters = listOf("Lwa9;", "Lthb;"),
    returnType = "Lh2e;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(string(".pending"))
)

// 2.5.1 CameraX preview surface-provider delegation: Lp92.b(Lqaf;)V fetches
// Lutb.getSurfaceProvider() (field e holds the PreviewView).
internal object LocketPreviewProviderFetchFingerprint : Fingerprint(
    definingClass = "Lp92;",
    name = "b",
    parameters = listOf("Lqaf;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketPendingRecordingStartFingerprint : Fingerprint(
    definingClass = "Lnr;",
    name = "G",
    parameters = listOf(
        "Ljava/util/concurrent/Executor;",
        "Ll92;"
    ),
    returnType = "Lzjc;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketWidgetPushHandlerFingerprint : Fingerprint(
    definingClass = "Lcom/locket/data/firebase/WidgetPushService;",
    name = "d",
    parameters = listOf("Ljava/util/Map;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * Camera screen layout calculation in 2.5.1 (`gk2.a`, the BoxWithConstraints
 * content lambda): derives the preview side and the leftover spacing from
 * the maximum width/height budget. The Compact camera layout patch shrinks
 * the preview side when the budget goes negative on short cover displays.
 */
internal object LocketCameraLayoutFingerprint : Fingerprint(
    definingClass = "Lhk2;",
    name = "a",
    parameters = listOf(
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;"
    ),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * Stock right-controls content in 2.5.1 (`qk2.a`): the flip /
 * captions / close column rendered inside the capture footer. The
 * Compact camera layout patch skips its compose body on cover screens
 * so the stock flip camera button (the duplicated rotate control at
 * the bottom-right) is not emitted at all; the constructor still runs
 * the callback captures the rail needs.
 */
internal object LocketRightControlsContentFingerprint : Fingerprint(
    definingClass = "Lrk2;",
    name = "a",
    parameters = listOf(
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;"
    ),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * Floating top bar composable in 2.5.1 (`fe7.k`): the home header
 * (Rollcall / Friends pill / Profile avatar) drawn above the camera.
 * The Compact camera layout patch returns early on cover screens so
 * the header leaves the root column entirely instead of only being
 * covered by an opaque strip (upstream `headerHeight = 0`).
 */
internal object LocketFloatingHeaderFingerprint : Fingerprint(
    definingClass = "Lne7;",
    name = "k",
    parameters = listOf(
        "Z",
        "Ljava/lang/String;",
        "Z",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lu3a;",
        "Z",
        "Z",
        "Lnb3;",
        "Lnb3;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Ljava/lang/Integer;",
        "I",
        "Lkotlin/jvm/functions/Function0;",
        "Lgo6;",
        "I",
        "I",
        "I"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

/**
 * Camera viewfinder composable in 2.5.1 (`xg7.a`, the synthetic
 * lambda invoked by the preview Box): its `AndroidView` modifier
 * clips the preview with a 60% `RoundedCornerShape`, which renders
 * as a circle on the square cover viewfinder. The Compact camera
 * layout patch lowers that corner percentage on cover screens so
 * the viewfinder is a rounded rectangle like the Split Studio
 * design (upstream `borderRadius = cameraWidth / 6.9`).
 */
internal object LocketPreviewShapeFingerprint : Fingerprint(
    definingClass = "Lfh7;",
    name = "a",
    parameters = listOf(
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;"
    ),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(literal(0x42700000))
)

/**
 * Capture controls row in 2.5.1 (`cm2.a`): the gallery, shutter and flip
 * buttons laid out in a Box. The Compact camera layout patch substitutes
 * a Column policy on cover screens so the buttons stack vertically in
 * the side rail instead.
 */
/**
 * Capture footer content in 2.5.1 (`mk2.f`, the capture footer
 * AnimatedVisibility content): its root Column policy is created here.
 * The Compact camera layout patch flips the footer alignment to the
 * end edge on cover screens.
 */
internal object LocketCaptureFooterFingerprint : Fingerprint(
    definingClass = "Lnk2;",
    name = "f",
    parameters = listOf(
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;"
    ),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * Right-controls button construction in 2.5.1 (`qk2.<init>` with the
 * flip/captions callbacks). The Compact camera layout patch captures
 * the flip callback from here for its cover rail overlay.
 */
internal object LocketFlipButtonInitFingerprint : Fingerprint(
    definingClass = "Lrk2;",
    name = "<init>",
    parameters = listOf(
        "Z",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lhm2;",
        "Z",
        "Lr1d;",
        "Lk50;",
        "Lk50;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR, AccessFlags.SYNTHETIC)
)

/**
 * Host activity result callback in 2.5.1 (`z83.onActivityResult`, the
 * obfuscated ComponentActivity base of MainActivity). The Compact
 * camera layout patch intercepts the cover rail picker's request code
 * here and forwards the picked Uri to the captured stock callbacks.
 */
internal object LocketActivityResultFingerprint : Fingerprint(
    definingClass = "La93;",
    name = "onActivityResult",
    parameters = listOf(
        "I",
        "I",
        "Landroid/content/Intent;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC)
)

/**
 * Preview-side controls construction in 2.5.1 (`fpg.<init>` carrying
 * the flash/retake/gallery callbacks). The Compact camera layout
 * patch captures those callbacks for its cover rail overlay.
 */
internal object LocketPreviewControlsInitFingerprint : Fingerprint(
    definingClass = "Lvpg;",
    name = "<init>",
    parameters = listOf(
        "Z",
        "Lhm2;",
        "Lr1d;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Z",
        "Ljava/util/List;",
        "Lkotlin/jvm/functions/Function0;",
        "Ll39;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR, AccessFlags.SYNTHETIC)
)

/**
 * Picker result dispatcher constructions in 2.5.1 (`sm.<init>` merged
 * synthetic callbacks). The Compact camera layout patch captures the
 * mode 6 (camera library import) instance from these constructors so
 * its cover rail picker can deliver picks to the stock handler.
 */
internal object LocketGmObjectInitFingerprint : Fingerprint(
    definingClass = "Lsm;",
    name = "<init>",
    parameters = listOf(
        "Ljava/lang/Object;",
        "B"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR, AccessFlags.SYNTHETIC)
)

internal object LocketGmZuInitFingerprint : Fingerprint(
    definingClass = "Lsm;",
    name = "<init>",
    parameters = listOf(
        "Lpv;",
        "Ljava/lang/Object;",
        "B"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR, AccessFlags.SYNTHETIC)
)

/**
 * Root screen composables carrying an inlined copy of the bottom
 * navigation dock in 2.5.1 (`ct7.c` and `s94.t`, each sizing the dock
 * pill with a 203dp width constant). The Compact camera layout patch
 * zeroes that width on cover screens, hiding the dock.
 */
internal object LocketDockOq7Fingerprint : Fingerprint(
    definingClass = "Lmt7;",
    name = "c",
    parameters = listOf(
        "Lms7;",
        "Lkotlin/jvm/functions/Function2;",
        "Lkotlin/jvm/functions/Function0;",
        "Lu3a;",
        "F",
        "Ljava/lang/Float;",
        "Lkotlin/jvm/functions/Function0;",
        "Z",
        "Z",
        "Z",
        "Lgo6;",
        "I",
        "I"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

internal object LocketDockLg2Fingerprint : Fingerprint(
    definingClass = "Lv94;",
    name = "t",
    parameters = listOf(
        "Lu3a;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Z",
        "Lnb3;",
        "Z",
        "Z",
        "Lcp7;",
        "Lgo6;",
        "I",
        "I"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

/**
 * Capture footer construction in 2.5.1 (`rk2.<init>` carrying the
 * compose slot). The Compact camera layout patch captures that slot
 * for its compose rail overlay.
 */
internal object LocketSendFooterInitFingerprint : Fingerprint(
    definingClass = "Lsk2;",
    name = "<init>",
    parameters = listOf(
        "Z",
        "Z",
        "Lhm2;",
        "Lnb3;",
        "Lu3a;",
        "Z",
        "Lyte;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR, AccessFlags.SYNTHETIC)
)

/**
 * Send-action lambda construction in 2.5.1 (`b17.<init>` synthetic
 * five-arg constructor). Byte kind 22 is the stock send action whose
 * handler marks the send state and launches the upload pipeline.
 * The Compact camera layout patch captures that instance for its
 * compose rail overlay.
 */
internal object LocketSendActionInitFingerprint : Fingerprint(
    definingClass = "Lk17;",
    name = "<init>",
    parameters = listOf(
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "B"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR, AccessFlags.SYNTHETIC)
)

/**
 * Prepared-media state read in 2.5.1 (`xs7.h` casts the holder value
 * to `s79`). The Compact camera layout patch captures that holder so
 * its compose rail overlay can read the live prepared media.
 */
internal object LocketPreparedMediaReadFingerprint : Fingerprint(
    definingClass = "Lgt7;",
    name = "h",
    parameters = listOf("Lmda;"),
    returnType = "Lwa9;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

/**
 * Send reactor lambda construction in 2.5.1 (`qf.<init>` synthetic
 * six-arg constructor). Byte kind 3 is the stock send reactor: it
 * marks the pending media, then invokes the send action with its
 * completion callback. The Compact camera layout patch captures
 * that instance for its compose rail overlay.
 */
internal object LocketSendReactorInitFingerprint : Fingerprint(
    definingClass = "Lqf;",
    name = "<init>",
    parameters = listOf(
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "B"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR, AccessFlags.SYNTHETIC)
)

/**
 * Video-mode sync effect construction in 2.5.1 (`yi2.<init>`
 * carrying the capture-mode state holders). Its mode holder is
 * synced into the capture controller by a stock effect; the
 * Compact camera layout patch captures the instance so the cover
 * rail long-press can set the holder to VIDEO before switching.
 */
internal object LocketVideoModeEffectInitFingerprint : Fingerprint(
    definingClass = "Lyi2;",
    name = "<init>",
    parameters = listOf(
        "Z",
        "Z",
        "Lhm2;",
        "Lqm2;",
        "Z",
        "Lja2;",
        "Lmda;",
        "Lmda;",
        "Lmda;",
        "Lpo3;",
        "Lk50;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR, AccessFlags.SYNTHETIC)
)

/**
 * Flash/retake button emit in 2.5.1 (`fpg.a`). On cover screens
 * the Compact camera layout patch skips it: the stock footer
 * column alignment leaves it peeking at the bottom-right corner
 * while the rail overlay already provides the flash toggle.
 */
internal object LocketFlashButtonFingerprint : Fingerprint(
    definingClass = "Lvpg;",
    name = "a",
    parameters = listOf(
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;"
    ),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketShutterRowFingerprint : Fingerprint(
    definingClass = "Ldm2;",
    name = "a",
    parameters = listOf(
        "F",
        "Lhm2;",
        "Lkotlin/jvm/functions/Function1;",
        "Lkotlin/jvm/functions/Function0;",
        "Lug2;",
        "Lkotlin/jvm/functions/Function1;",
        "Lkotlin/jvm/functions/Function2;",
        "Lkotlin/jvm/functions/Function0;",
        "Lgo6;",
        "I"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

/**
 * Stock Photo/Video mode pill (`ug8.b`, tagged `"camera-mode-selector"` /
 * `"camera-mode-knob"`). Skipped on cover screens because the cover rail
 * overlay draws its own Photo/Video pill synced with tap-to-record.
 */
internal object LocketCameraModeSelectorFingerprint : Fingerprint(
    definingClass = "Ldh8;",
    name = "b",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    filters = listOf(
        string("camera-mode-selector"),
        string("camera-mode-knob")
    )
)

/**
 * History viewer BoxWithConstraints body (`sn7.a`). Computes the card side
 * length (`cardSize`) from width only and places the reply/activity bar at
 * `navBar + 102dp`. On cover screens the Compact camera layout patch clamps
 * `cardSize` to the available height and tightens the reply bar offset.
 */
internal object LocketHistoryViewerLayoutFingerprint : Fingerprint(
    definingClass = "Lao7;",
    name = "a",
    parameters = listOf(
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;"
    ),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(
        string("history-viewer-pager"),
        string("history-reply-closed-bar")
    )
)

/**
 * History card composable (`ok7.c`, tagged `"history-card-photo"` and
 * `"history-card-byline"`). Reserves `navBar + 158dp` at the bottom of its
 * Column; on cover screens the Compact camera layout patch tightens this to
 * match the lowered reply bar.
 */
internal object LocketHistoryCardLayoutFingerprint : Fingerprint(
    definingClass = "Lvk7;",
    name = "c",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    filters = listOf(
        string("history-card-photo"),
        string("history-card-byline")
    )
)

/**
 * History bottom accessories row (`rs7.a`, tagged `"home-history-accessories"`).
 * Renders the Gallery (view all lockets) and Share buttons at the bottom of the
 * History viewer. On Z Flip cover screens, the Compact camera layout patch moves
 * Share next to Gallery and adds a Move-to-top button on the right.
 */
internal object LocketHistoryAccessoriesFingerprint : Fingerprint(
    definingClass = "Lat7;",
    name = "a",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    filters = listOf(
        string("home-history-accessories")
    )
)

/**
 * Primary shared Compose Avatar composable in 2.5.1 (`ud7.k`, `ux7.c` in 2.4.1, with callers
 * across history, activity, chats, friends, and profile). `p0` is the avatar URL `String`,
 * `p4` is the Compose `Modifier` (`Lu3a;`, defaulted when `p14 & 8 != 0`).
 */
internal object LocketAvatarComposableFingerprint : Fingerprint(
    definingClass = "Lce7;",
    name = "k",
    parameters = listOf(
        "Ljava/lang/String;",
        "F",
        "J",
        "Lu3a;",
        "F",
        "Ljava/util/List;",
        "F",
        "Ld76;",
        "J",
        "Lpm6;",
        "Lgo6;",
        "I",
        "I"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

/**
 * Secondary remote image composable in 2.5.1 (`xu9.e`, `gr9.e` in 2.4.1), used by group avatar
 * call sites (`group-byline-avatar`, `group-avatar-upload`). `p0` is the URL `String`, `p1` is
 * the key/tag `String`, and `p2` is the required Compose `Modifier` (`Lu3a;`).
 */
internal object LocketRemoteImageComposableFingerprint : Fingerprint(
    definingClass = "Lgv9;",
    name = "e",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Lu3a;",
        "Lkotlin/jvm/functions/Function0;",
        "Z",
        "Lrk3;",
        "I",
        "Z",
        "Ljava/lang/Integer;",
        "Lkotlin/jvm/functions/Function0;",
        "Z",
        "Lb18;",
        "Lgo6;",
        "I",
        "I",
        "I"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

/**
 * CaptureViewModel constructor in 2.5.1 (`pm2.<init>`, `ql2.<init>` in 2.4.1).
 * Holds draft store (`b:Lzn4;`), session (`l:UUID;`), and `MutableStateFlow<Lem2>` (`m:Liue;`).
 * Verified register layout in 2.5.1 `base.apk`: regs=17, locals=11, paramRegs=6, p0=v11.
 */
internal object LocketCaptureViewModelInitFingerprint : Fingerprint(
    definingClass = "Lqm2;",
    name = "<init>",
    parameters = listOf(
        "Lzn4;",
        "Lxo0;",
        "Lf32;",
        "Lpc4;",
        "Ls62;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)
