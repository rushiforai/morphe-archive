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
    definingClass = "Lqa8;",
    name = "w",
    parameters = listOf(
        "Leg4;",
        "Ljava/lang/String;"
    ),
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

internal object LocketGoldBadgeStateFingerprint : Fingerprint(
    definingClass = "Lcs6;",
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
    definingClass = "Lnec;",
    name = "<init>",
    parameters = listOf(
        "I",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Lbwg;",
        "Lbwg;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

internal object LocketThemeInitFingerprint : Fingerprint(
    definingClass = "Lxh9;",
    name = "<clinit>",
    parameters = emptyList(),
    returnType = "V"
)

internal object LocketPlayerVolumeFingerprint : Fingerprint(
    definingClass = "Lps9;",
    name = "a",
    parameters = listOf(
        "I",
        "Ljava/lang/Object;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketCallableInvokeFingerprint : Fingerprint(
    definingClass = "Lhr5;",
    name = "f",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Lol3;"
    ),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketAppCheckTokenFingerprint : Fingerprint(
    definingClass = "Lio5;",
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
        "Lol3;"
    ),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketMarkMomentViewedFingerprint : Fingerprint(
    definingClass = "Lbt5;",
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
    definingClass = "Lhxg;",
    name = "y",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;"
    ),
    returnType = "[B",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

internal object LocketProfileSupportSectionFingerprint : Fingerprint(
    definingClass = "Lfj6;",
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
    definingClass = "Ljp0;",
    name = "A0",
    parameters = listOf("Ltu5;"),
    returnType = "Lu95;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

internal object LocketWidgetAlarmScheduleFingerprint : Fingerprint(
    definingClass = "Lfd0;",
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
    definingClass = "Lerg;",
    name = "j",
    parameters = listOf(
        "Landroid/os/Bundle;",
        "Ljqg;",
        "Lxpg;",
        "Landroid/app/PendingIntent;"
    ),
    returnType = "Landroid/widget/RemoteViews;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketResourceFontFingerprint : Fingerprint(
    definingClass = "Lwz;",
    name = "f",
    parameters = listOf("Lozc;"),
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
        "Lvo0;",
        "Ll32;",
        "Z",
        "Lki2;",
        "Lci2;",
        "Lmb4;",
        "Ls62;",
        "Lci;",
        "Lkotlin/jvm/functions/Function0;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

internal object LocketFeatureGatesFingerprint : Fingerprint(
    definingClass = "Ldn9;",
    name = "x",
    parameters = listOf("Lu95;"),
    returnType = "Ljava/util/LinkedHashMap;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

internal object LocketGoldAccessInitFingerprint : Fingerprint(
    definingClass = "Ljr6;",
    name = "<init>",
    parameters = listOf(
        "Z",
        "Ljava/util/Map;",
        "Z",
        "Z",
        "J",
        "J",
        "Ljava/util/Set;",
        "Ljt6;",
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
    definingClass = "Lem2;",
    name = "<init>",
    parameters = listOf(
        "Z",
        "Z",
        "Lupb;",
        "Lma9;",
        "Z",
        "Z",
        "Ljava/lang/Integer;",
        "Z",
        "Z",
        "Ljava/lang/Long;",
        "Ljava/util/UUID;",
        "Landroid/graphics/Bitmap;",
        "Lb3c;",
        "Z",
        "Z",
        "Lchg;",
        "J",
        "Z"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

internal object LocketGoldAccessFingerprint : Fingerprint(
    definingClass = "Ldn9;",
    name = "v",
    parameters = listOf("Lu95;", "Lfs6;"),
    returnType = "Ljr6;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

internal object LocketCameraJpegQualityFingerprint : Fingerprint(
    definingClass = "Lja2;",
    filters = listOf(string("jpegQuality"))
)

internal object LocketCameraSettingsResolveFingerprint : Fingerprint(
    definingClass = "Lj02;",
    name = "a",
    parameters = listOf("I"),
    returnType = "Lmb4;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketCameraSetZoomRatioFingerprint : Fingerprint(
    definingClass = "Ls02;",
    name = "e",
    parameters = listOf("F"),
    returnType = "La89;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketMessageActionInitFingerprint : Fingerprint(
    definingClass = "Ldy9;",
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
    definingClass = "Luu;",
    name = "j",
    parameters = listOf(
        "Luu;",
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
    definingClass = "Lydc;",
    name = "a",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Z",
        "Lpoa;",
        "Ljava/lang/String;",
        "D"
    ),
    returnType = "Lp5e;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

internal object LocketStoragePutFileFingerprint : Fingerprint(
    definingClass = "Ljwe;",
    name = "h",
    parameters = listOf(
        "Landroid/net/Uri;",
        "Lxve;"
    ),
    returnType = "Lb3g;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketFriendRowSubtitleFingerprint : Fingerprint(
    definingClass = "Lfh3;",
    name = "g",
    parameters = listOf(
        "Lsj7;",
        "Loj7;",
        "Z",
        "Lyn6;",
        "I"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

internal object LocketGroupUpdateApplierFingerprint : Fingerprint(
    definingClass = "Lia7;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketDirectMessageMapperFingerprint : Fingerprint(
    definingClass = "Lcq5;",
    name = "d",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/util/Map;"
    ),
    returnType = "Leg4;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

internal object LocketCaptionLimitValidatorFingerprint : Fingerprint(
    definingClass = "Lcs9;",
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
    definingClass = "Lbgb;",
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(literal(200))
)

internal object LocketDeletedMomentsQueryFingerprint : Fingerprint(
    definingClass = "Lpg4;",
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
        "Lm3a;",
        "Z",
        "Lmb3;",
        "Lyn6;",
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
        "Lm15;",
        "Ld06;",
        "Lc46;",
        "Love;",
        "Lurf;",
        "Lfm9;",
        "Lw1h;",
        "Lb2h;",
        "Lyw1;",
        "Ld5g;",
        "Li5g;",
        "Lgig;"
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
    definingClass = "Lr1e;",
    name = "d",
    parameters = listOf("Lma9;", "Ljava/lang/String;"),
    returnType = "Ldfg;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketVideoUploadCheckFingerprint : Fingerprint(
    definingClass = "Ldv2;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketVideoTransformFingerprint : Fingerprint(
    definingClass = "Lwed;",
    name = "g",
    parameters = listOf(
        "Ljava/io/File;",
        "Ljava/io/File;",
        "Ljava/io/File;",
        "I",
        "Z",
        "Lpl3;"
    ),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketVideoCropOutputCheckFingerprint : Fingerprint(
    definingClass = "Luf5;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketAudioEncoderFactoryFingerprint : Fingerprint(
    definingClass = "Lo14;",
    name = "f",
    parameters = listOf(
        "Lx76;",
        "Landroid/media/metrics/LogSessionId;"
    ),
    returnType = "Lx04;",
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
        "Lm3a;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lyn6;",
        "I"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

internal object LocketUploadBitmapWriteFingerprint : Fingerprint(
    definingClass = "Lle7;",
    name = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Landroid/graphics/Bitmap;",
        "Lyhd;"
    ),
    returnType = "Lled;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(string(".pending"))
)

internal object LocketDraftMediaWriteFingerprint : Fingerprint(
    definingClass = "Lr1e;",
    name = "c",
    parameters = listOf("Lma9;", "Lfhb;"),
    returnType = "Lq1e;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(string(".pending"))
)

// 2.5.1 CameraX preview surface-provider delegation: Lp92.b(Laaf;)V fetches
// Lutb.getSurfaceProvider() (field e holds the PreviewView).
internal object LocketPreviewProviderFetchFingerprint : Fingerprint(
    definingClass = "Lp92;",
    name = "b",
    parameters = listOf("Laaf;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketPendingRecordingStartFingerprint : Fingerprint(
    definingClass = "Lnr;",
    name = "F",
    parameters = listOf(
        "Ljava/util/concurrent/Executor;",
        "Ll92;"
    ),
    returnType = "Ljjc;",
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
    definingClass = "Lgk2;",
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
    definingClass = "Lqk2;",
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
    definingClass = "Lfe7;",
    name = "k",
    parameters = listOf(
        "Z",
        "Ljava/lang/String;",
        "Z",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lm3a;",
        "Z",
        "Z",
        "Lmb3;",
        "Lmb3;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Ljava/lang/Integer;",
        "I",
        "Lkotlin/jvm/functions/Function0;",
        "Lyn6;",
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
    definingClass = "Lxg7;",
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
    definingClass = "Lmk2;",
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
    definingClass = "Lqk2;",
    name = "<init>",
    parameters = listOf(
        "Z",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lgm2;",
        "Z",
        "Lc1d;",
        "Lj50;",
        "Lj50;"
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
    definingClass = "Lz83;",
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
    definingClass = "Lfpg;",
    name = "<init>",
    parameters = listOf(
        "Z",
        "Lgm2;",
        "Lc1d;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Z",
        "Ljava/util/List;",
        "Lkotlin/jvm/functions/Function0;",
        "Lc39;"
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
        "Lov;",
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
    definingClass = "Lct7;",
    name = "c",
    parameters = listOf(
        "Lds7;",
        "Lkotlin/jvm/functions/Function2;",
        "Lkotlin/jvm/functions/Function0;",
        "Lm3a;",
        "F",
        "Ljava/lang/Float;",
        "Lkotlin/jvm/functions/Function0;",
        "Z",
        "Z",
        "Z",
        "Lyn6;",
        "I",
        "I"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

internal object LocketDockLg2Fingerprint : Fingerprint(
    definingClass = "Ls94;",
    name = "t",
    parameters = listOf(
        "Lm3a;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Z",
        "Lmb3;",
        "Z",
        "Z",
        "Luo7;",
        "Lyn6;",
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
    definingClass = "Lrk2;",
    name = "<init>",
    parameters = listOf(
        "Z",
        "Z",
        "Lgm2;",
        "Lmb3;",
        "Lm3a;",
        "Z",
        "Lhte;",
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
    definingClass = "Lb17;",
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
    definingClass = "Lxs7;",
    name = "h",
    parameters = listOf("Lada;"),
    returnType = "Lma9;",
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
        "Lgm2;",
        "Lpm2;",
        "Z",
        "Lja2;",
        "Lada;",
        "Lada;",
        "Lada;",
        "Loo3;",
        "Lj50;"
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
    definingClass = "Lfpg;",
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
    definingClass = "Lcm2;",
    name = "a",
    parameters = listOf(
        "F",
        "Lgm2;",
        "Lkotlin/jvm/functions/Function1;",
        "Lkotlin/jvm/functions/Function0;",
        "Lug2;",
        "Lkotlin/jvm/functions/Function1;",
        "Lkotlin/jvm/functions/Function2;",
        "Lkotlin/jvm/functions/Function0;",
        "Lyn6;",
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
    definingClass = "Lug8;",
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
    definingClass = "Lsn7;",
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
    definingClass = "Lok7;",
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
    definingClass = "Lrs7;",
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
 * `p4` is the Compose `Modifier` (`Lm3a;`, defaulted when `p14 & 8 != 0`).
 */
internal object LocketAvatarComposableFingerprint : Fingerprint(
    definingClass = "Lud7;",
    name = "k",
    parameters = listOf(
        "Ljava/lang/String;",
        "F",
        "J",
        "Lm3a;",
        "F",
        "Ljava/util/List;",
        "F",
        "La76;",
        "J",
        "Lgm6;",
        "Lyn6;",
        "I",
        "I"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

/**
 * Secondary remote image composable in 2.5.1 (`xu9.e`, `gr9.e` in 2.4.1), used by group avatar
 * call sites (`group-byline-avatar`, `group-avatar-upload`). `p0` is the URL `String`, `p1` is
 * the key/tag `String`, and `p2` is the required Compose `Modifier` (`Lm3a;`).
 */
internal object LocketRemoteImageComposableFingerprint : Fingerprint(
    definingClass = "Lxu9;",
    name = "e",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Lm3a;",
        "Lkotlin/jvm/functions/Function0;",
        "Z",
        "Lqk3;",
        "I",
        "Z",
        "Ljava/lang/Integer;",
        "Lkotlin/jvm/functions/Function0;",
        "Z",
        "Ls08;",
        "Lyn6;",
        "I",
        "I",
        "I"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

/**
 * CaptureViewModel constructor in 2.5.1 (`pm2.<init>`, `ql2.<init>` in 2.4.1).
 * Holds draft store (`b:Lwn4;`), session (`l:UUID;`), and `MutableStateFlow<Lem2>` (`m:Lrte;`).
 * Verified register layout in 2.5.1 `base.apk`: regs=17, locals=11, paramRegs=6, p0=v11.
 */
internal object LocketCaptureViewModelInitFingerprint : Fingerprint(
    definingClass = "Lpm2;",
    name = "<init>",
    parameters = listOf(
        "Lwn4;",
        "Lvo0;",
        "Lf32;",
        "Lmc4;",
        "Ls62;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)
