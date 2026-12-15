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
    definingClass = "Le5h;",
    name = "G",
    parameters = listOf(
        "Lmf4;",
        "Ljava/lang/String;"
    ),
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

internal object LocketGoldBadgeStateFingerprint : Fingerprint(
    definingClass = "Lwp6;",
    name = "<init>",
    parameters = listOf(
        "Ljava/lang/Boolean;",
        "Ljava/lang/Boolean;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

internal object LocketHistoryReactionSenderFingerprint : Fingerprint(
    definingClass = "Lwc;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(string("expanded_picker"))
)

internal object LocketReactToMomentRequestFingerprint : Fingerprint(
    definingClass = "Ln9c;",
    name = "<init>",
    parameters = listOf(
        "I",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Lfog;",
        "Lfog;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

internal object LocketThemeInitFingerprint : Fingerprint(
    definingClass = "Lbf9;",
    name = "<clinit>",
    parameters = emptyList(),
    returnType = "V"
)

internal object LocketPlayerVolumeFingerprint : Fingerprint(
    definingClass = "Lxo9;",
    name = "a",
    parameters = listOf(
        "I",
        "Ljava/lang/Object;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketCallableInvokeFingerprint : Fingerprint(
    definingClass = "Lkp5;",
    name = "d",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Lal3;"
    ),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketAppCheckTokenFingerprint : Fingerprint(
    definingClass = "Llm5;",
    name = "d0",
    parameters = emptyList(),
    returnType = "Lcom/google/android/gms/tasks/Task;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL, AccessFlags.DECLARED_SYNCHRONIZED)
)

internal object LocketShareComposerFingerprint : Fingerprint(
    definingClass = "Lfk;",
    filters = listOf(string("Locket-share-"))
)

internal object LocketGroupMarkAsReadFingerprint : Fingerprint(
    definingClass = "Loc;",
    name = "d",
    parameters = listOf(
        "Ljava/lang/String;",
        "J",
        "Lal3;"
    ),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketMarkMomentViewedFingerprint : Fingerprint(
    definingClass = "Lgr5;",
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
    definingClass = "Ltb8;",
    name = "r",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;"
    ),
    returnType = "[B",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

internal object LocketProfileSupportSectionFingerprint : Fingerprint(
    definingClass = "Lzg6;",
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
    definingClass = "Lto0;",
    name = "t0",
    parameters = listOf("Lat5;"),
    returnType = "Lq85;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

internal object LocketWidgetAlarmScheduleFingerprint : Fingerprint(
    definingClass = "Ldd0;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(string("widget_refresh_periodic"))
)

internal object LocketResourceFontFingerprint : Fingerprint(
    definingClass = "Lds6;",
    name = "c",
    parameters = listOf("Lhuc;"),
    returnType = "Landroid/graphics/Typeface;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketCameraStateInitFingerprint : Fingerprint(
    definingClass = "Li62;",
    name = "<init>",
    parameters = listOf(
        "Lm32;",
        "Lt22;",
        "I",
        "Z",
        "Z",
        "Z",
        "Z",
        "Ljava/lang/Boolean;",
        "Ll92;",
        "Ljava/lang/Boolean;",
        "Z",
        "Ldh2;",
        "Ljava/lang/Boolean;",
        "I",
        "I",
        "Z"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

internal object LocketCameraControllerInitFingerprint : Fingerprint(
    definingClass = "Li92;",
    name = "<init>",
    parameters = listOf(
        "Landroid/content/Context;",
        "Z",
        "Ln22;",
        "Lfo0;",
        "Lt22;",
        "Z",
        "Lkh2;",
        "Ldh2;",
        "Lva4;",
        "Lz52;",
        "Lvh;",
        "Lkotlin/jvm/functions/Function0;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

internal object LocketFeatureGatesFingerprint : Fingerprint(
    definingClass = "Lmpg;",
    name = "U",
    parameters = listOf("Lq85;"),
    returnType = "Ljava/util/LinkedHashMap;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

internal object LocketGoldAccessInitFingerprint : Fingerprint(
    definingClass = "Lep6;",
    name = "<init>",
    parameters = listOf(
        "Z",
        "Ljava/util/Map;",
        "Z",
        "Z",
        "J",
        "J",
        "Ljava/util/Set;",
        "Lcr6;",
        "Ljava/lang/Long;",
        "Z"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

internal object LocketRecordingDurationCheckFingerprint : Fingerprint(
    definingClass = "Li92;",
    filters = listOf(literal(10001))
)

internal object LocketCaptureTriggerDurationCheckFingerprint : Fingerprint(
    definingClass = "Lxh2;",
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(literal(10001))
)

internal object LocketCaptureStateInitFingerprint : Fingerprint(
    definingClass = "Lel2;",
    name = "<init>",
    parameters = listOf(
        "Z",
        "Z",
        "Lhlb;",
        "Ls79;",
        "Z",
        "Z",
        "Ljava/lang/Integer;",
        "Z",
        "Z",
        "Ljava/lang/Long;",
        "Ljava/util/UUID;",
        "Landroid/graphics/Bitmap;",
        "Leyb;",
        "Z",
        "Z",
        "Lm9g;",
        "J",
        "Z"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

internal object LocketGoldAccessFingerprint : Fingerprint(
    definingClass = "Lmpg;",
    name = "S",
    parameters = listOf("Lq85;", "Lzp6;"),
    returnType = "Lep6;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

internal object LocketCameraJpegQualityFingerprint : Fingerprint(
    definingClass = "Li92;",
    filters = listOf(string("jpegQuality"))
)

internal object LocketCameraSettingsResolveFingerprint : Fingerprint(
    definingClass = "Lqz1;",
    name = "a",
    parameters = listOf("I"),
    returnType = "Lva4;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketCameraSetZoomRatioFingerprint : Fingerprint(
    definingClass = "Lzz1;",
    name = "e",
    parameters = listOf("F"),
    returnType = "Lh59;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketMessageActionInitFingerprint : Fingerprint(
    definingClass = "Lku9;",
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
    definingClass = "Lfu;",
    name = "j",
    parameters = listOf(
        "Lfu;",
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
    definingClass = "Lxyc;",
    name = "a",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Z",
        "Luka;",
        "Ljava/lang/String;",
        "D"
    ),
    returnType = "Lpzd;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

internal object LocketStoragePutFileFingerprint : Fingerprint(
    definingClass = "Lwpe;",
    name = "h",
    parameters = listOf(
        "Landroid/net/Uri;",
        "Llpe;"
    ),
    returnType = "Ldwf;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketFriendRowSubtitleFingerprint : Fingerprint(
    definingClass = "Lsn1;",
    name = "H",
    parameters = listOf(
        "Lih7;",
        "Leh7;",
        "Z",
        "Ltl6;",
        "I"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

internal object LocketGroupUpdateApplierFingerprint : Fingerprint(
    definingClass = "Le87;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketDirectMessageMapperFingerprint : Fingerprint(
    definingClass = "Lgo5;",
    name = "e",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/util/Map;"
    ),
    returnType = "Lmf4;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

internal object LocketCaptionLimitValidatorFingerprint : Fingerprint(
    definingClass = "Lp0a;",
    name = "g",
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
    definingClass = "Ltbb;",
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(literal(200))
)

internal object LocketDeletedMomentsQueryFingerprint : Fingerprint(
    definingClass = "Lyf4;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(string("deleted_moments"))
)

internal object LocketCameraControlVisibilityFingerprint : Fingerprint(
    definingClass = "Le02;",
    name = "a",
    parameters = listOf(
        "Z",
        "La0a;",
        "Z",
        "Lwa3;",
        "Ltl6;",
        "I",
        "I"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

internal object LocketZoomControllerInitFingerprint : Fingerprint(
    definingClass = "Lzz1;",
    name = "<init>",
    parameters = listOf(
        "Lr32;",
        "Lk05;",
        "Lyx5;",
        "Lv16;",
        "Ldpe;",
        "Lskf;",
        "Lyi9;",
        "Lvtg;",
        "Laug;",
        "Lfw1;",
        "Lcyf;",
        "Lhyf;",
        "Lqag;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

internal object LocketLibraryImportLaunchFingerprint : Fingerprint(
    definingClass = "Ln7;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketLibraryPickResultFingerprint : Fingerprint(
    definingClass = "Lgm;",
    name = "i",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketVideoMediaPrepCheckFingerprint : Fingerprint(
    definingClass = "Ltvd;",
    name = "d",
    parameters = listOf("Ls79;", "Ljava/lang/String;"),
    returnType = "Lo7g;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketVideoUploadCheckFingerprint : Fingerprint(
    definingClass = "Lju2;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketVideoTransformFingerprint : Fingerprint(
    definingClass = "Lhjd;",
    name = "g",
    parameters = listOf(
        "Ljava/io/File;",
        "Ljava/io/File;",
        "Ljava/io/File;",
        "J",
        "I",
        "Lbl3;"
    ),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketVideoCropOutputCheckFingerprint : Fingerprint(
    definingClass = "Lhe5;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketAudioEncoderFactoryFingerprint : Fingerprint(
    definingClass = "Lb14;",
    name = "d",
    parameters = listOf(
        "Lr56;",
        "Landroid/media/metrics/LogSessionId;"
    ),
    returnType = "Lk04;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketSendDurationCheckFingerprint : Fingerprint(
    definingClass = "Lal;",
    filters = listOf(string("Gold access changed"))
)

internal object LocketZoomButtonFingerprint : Fingerprint(
    definingClass = "Lq92;",
    name = "a",
    parameters = listOf(
        "Ll92;",
        "Z",
        "Z",
        "La0a;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Ltl6;",
        "I"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

internal object LocketUploadBitmapWriteFingerprint : Fingerprint(
    definingClass = "Lqj7;",
    name = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Landroid/graphics/Bitmap;",
        "Ltbd;"
    ),
    returnType = "Li8d;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(string(".pending"))
)

internal object LocketDraftMediaWriteFingerprint : Fingerprint(
    definingClass = "Ltvd;",
    name = "c",
    parameters = listOf("Ls79;", "Lycb;"),
    returnType = "Lsvd;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(string(".pending"))
)

// 2.4.1 CameraX preview surface-provider delegation: Lo82.c(Lf3f;)V fetches
// Lbpb.getSurfaceProvider() (field e holds the PreviewView).
internal object LocketPreviewProviderFetchFingerprint : Fingerprint(
    definingClass = "Lo82;",
    name = "c",
    parameters = listOf("Lf3f;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketPendingRecordingStartFingerprint : Fingerprint(
    definingClass = "Lar;",
    name = "G",
    parameters = listOf(
        "Ljava/util/concurrent/Executor;",
        "Ll82;"
    ),
    returnType = "Leec;",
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
 * Camera screen layout calculation in 2.4.1 (`fj2.a`, the BoxWithConstraints
 * content lambda): derives the preview side and the leftover spacing from
 * the maximum width/height budget. The Compact camera layout patch shrinks
 * the preview side when the budget goes negative on short cover displays.
 */
internal object LocketCameraLayoutFingerprint : Fingerprint(
    definingClass = "Lfj2;",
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
 * Stock right-controls content in 2.4.1 (`oj2.a`): the flip /
 * captions / close column rendered inside the capture footer. The
 * Compact camera layout patch skips its compose body on cover screens
 * so the stock flip camera button (the duplicated rotate control at
 * the bottom-right) is not emitted at all; the constructor still runs
 * the callback captures the rail needs.
 */
internal object LocketRightControlsContentFingerprint : Fingerprint(
    definingClass = "Loj2;",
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
 * Floating top bar composable in 2.4.1 (`jy7.q`): the home header
 * (Rollcall / Friends pill / Profile avatar) drawn above the camera.
 * The Compact camera layout patch returns early on cover screens so
 * the header leaves the root column entirely instead of only being
 * covered by an opaque strip (upstream `headerHeight = 0`).
 */
internal object LocketFloatingHeaderFingerprint : Fingerprint(
    definingClass = "Ljy7;",
    name = "q",
    parameters = listOf(
        "Z",
        "Ljava/lang/String;",
        "Z",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "La0a;",
        "Z",
        "Z",
        "Lwa3;",
        "Lwa3;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Ljava/lang/Integer;",
        "I",
        "Lkotlin/jvm/functions/Function0;",
        "Ltl6;",
        "I",
        "I",
        "I"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

/**
 * Camera viewfinder composable in 2.4.1 (`ne7.a`, the synthetic
 * lambda invoked by the preview Box): its `AndroidView` modifier
 * clips the preview with a 60% `RoundedCornerShape`, which renders
 * as a circle on the square cover viewfinder. The Compact camera
 * layout patch lowers that corner percentage on cover screens so
 * the viewfinder is a rounded rectangle like the Split Studio
 * design (upstream `borderRadius = cameraWidth / 6.9`).
 */
internal object LocketPreviewShapeFingerprint : Fingerprint(
    definingClass = "Lne7;",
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
 * Capture controls row in 2.4.1 (`cl2.a`): the gallery, shutter and flip
 * buttons laid out in a Box. The Compact camera layout patch substitutes
 * a Column policy on cover screens so the buttons stack vertically in
 * the side rail instead.
 */
/**
 * Capture footer content in 2.4.1 (`lj2.f`, the capture footer
 * AnimatedVisibility content): its root Column policy is created here.
 * The Compact camera layout patch flips the footer alignment to the
 * end edge on cover screens.
 */
internal object LocketCaptureFooterFingerprint : Fingerprint(
    definingClass = "Llj2;",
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
 * Right-controls button construction in 2.4.1 (`oj2.<init>` with the
 * flip/captions callbacks). The Compact camera layout patch captures
 * the flip callback from here for its cover rail overlay.
 */
internal object LocketFlipButtonInitFingerprint : Fingerprint(
    definingClass = "Loj2;",
    name = "<init>",
    parameters = listOf(
        "Z",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lgl2;",
        "Z",
        "Lvvc;",
        "Li50;",
        "Li50;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR, AccessFlags.SYNTHETIC)
)

/**
 * Host activity result callback in 2.4.1 (`j83.onActivityResult`, the
 * obfuscated ComponentActivity base of MainActivity). The Compact
 * camera layout patch intercepts the cover rail picker's request code
 * here and forwards the picked Uri to the captured stock callbacks.
 */
internal object LocketActivityResultFingerprint : Fingerprint(
    definingClass = "Lj83;",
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
 * Preview-side controls construction in 2.4.1 (`rhg.<init>` carrying
 * the flash/retake/gallery callbacks). The Compact camera layout
 * patch captures those callbacks for its cover rail overlay.
 */
internal object LocketPreviewControlsInitFingerprint : Fingerprint(
    definingClass = "Lrhg;",
    name = "<init>",
    parameters = listOf(
        "Z",
        "Lgl2;",
        "Lvvc;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Z",
        "Ljava/util/List;",
        "Lkotlin/jvm/functions/Function0;",
        "Ln09;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR, AccessFlags.SYNTHETIC)
)

/**
 * Picker result dispatcher constructions in 2.4.1 (`gm.<init>` merged
 * synthetic callbacks). The Compact camera layout patch captures the
 * mode 6 (camera library import) instance from these constructors so
 * its cover rail picker can deliver picks to the stock handler.
 */
internal object LocketGmObjectInitFingerprint : Fingerprint(
    definingClass = "Lgm;",
    name = "<init>",
    parameters = listOf(
        "Ljava/lang/Object;",
        "B"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR, AccessFlags.SYNTHETIC)
)

internal object LocketGmZuInitFingerprint : Fingerprint(
    definingClass = "Lgm;",
    name = "<init>",
    parameters = listOf(
        "Lzu;",
        "Ljava/lang/Object;",
        "B"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR, AccessFlags.SYNTHETIC)
)

/**
 * Root screen composables carrying an inlined copy of the bottom
 * navigation dock in 2.4.1 (`oq7.c` and `lg2.n`, each sizing the dock
 * pill with a 203dp width constant). The Compact camera layout patch
 * zeroes that width on cover screens, hiding the dock.
 */
internal object LocketDockOq7Fingerprint : Fingerprint(
    definingClass = "Loq7;",
    name = "c",
    parameters = listOf(
        "Lrp7;",
        "Lkotlin/jvm/functions/Function2;",
        "Lkotlin/jvm/functions/Function0;",
        "La0a;",
        "F",
        "Ljava/lang/Float;",
        "Lkotlin/jvm/functions/Function0;",
        "Z",
        "Z",
        "Z",
        "Ltl6;",
        "I",
        "I"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

internal object LocketDockLg2Fingerprint : Fingerprint(
    definingClass = "Llg2;",
    name = "n",
    parameters = listOf(
        "La0a;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Z",
        "Lwa3;",
        "Z",
        "Z",
        "Llm7;",
        "Ltl6;",
        "I",
        "I"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

/**
 * Capture footer construction in 2.4.1 (`pj2.<init>` carrying the
 * compose slot). The Compact camera layout patch captures that slot
 * for its compose rail overlay.
 */
internal object LocketSendFooterInitFingerprint : Fingerprint(
    definingClass = "Lpj2;",
    name = "<init>",
    parameters = listOf(
        "Z",
        "Z",
        "Lgl2;",
        "Lwa3;",
        "La0a;",
        "Z",
        "Lyme;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR, AccessFlags.SYNTHETIC)
)

/**
 * Send-action lambda construction in 2.4.1 (`sy6.<init>` synthetic
 * five-arg constructor). Byte kind 22 is the stock send action whose
 * handler marks the send state and launches the upload pipeline.
 * The Compact camera layout patch captures that instance for its
 * compose rail overlay.
 */
internal object LocketSendActionInitFingerprint : Fingerprint(
    definingClass = "Lsy6;",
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
 * Prepared-media state read in 2.4.1 (`oq7.i` casts the holder value
 * to `s79`). The Compact camera layout patch captures that holder so
 * its compose rail overlay can read the live prepared media.
 */
internal object LocketPreparedMediaReadFingerprint : Fingerprint(
    definingClass = "Loq7;",
    name = "i",
    parameters = listOf("Lx9a;"),
    returnType = "Ls79;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

/**
 * Send reactor lambda construction in 2.4.1 (`jf.<init>` synthetic
 * six-arg constructor). Byte kind 3 is the stock send reactor: it
 * marks the pending media, then invokes the send action with its
 * completion callback. The Compact camera layout patch captures
 * that instance for its compose rail overlay.
 */
internal object LocketSendReactorInitFingerprint : Fingerprint(
    definingClass = "Ljf;",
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
 * Video-mode sync effect construction in 2.4.1 (`yh2.<init>`
 * carrying the capture-mode state holders). Its mode holder is
 * synced into the capture controller by a stock effect; the
 * Compact camera layout patch captures the instance so the cover
 * rail long-press can set the holder to VIDEO before switching.
 */
internal object LocketVideoModeEffectInitFingerprint : Fingerprint(
    definingClass = "Lyh2;",
    name = "<init>",
    parameters = listOf(
        "Z",
        "Z",
        "Lgl2;",
        "Lql2;",
        "Z",
        "Li92;",
        "Lx9a;",
        "Lx9a;",
        "Lx9a;",
        "Lao3;",
        "Li50;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR, AccessFlags.SYNTHETIC)
)

/**
 * Flash/retake button emit in 2.4.1 (`rhg.a`). On cover screens
 * the Compact camera layout patch skips it: the stock footer
 * column alignment leaves it peeking at the bottom-right corner
 * while the rail overlay already provides the flash toggle.
 */
internal object LocketFlashButtonFingerprint : Fingerprint(
    definingClass = "Lrhg;",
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
    definingClass = "Lcl2;",
    name = "a",
    parameters = listOf(
        "F",
        "Lgl2;",
        "Lkotlin/jvm/functions/Function1;",
        "Lkotlin/jvm/functions/Function0;",
        "Lvf2;",
        "Lkotlin/jvm/functions/Function1;",
        "Lkotlin/jvm/functions/Function2;",
        "Lkotlin/jvm/functions/Function0;",
        "Ltl6;",
        "I"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

/**
 * Stock Photo/Video mode pill (`yz1.b`, tagged `"camera-mode-selector"` /
 * `"camera-mode-knob"`). Skipped on cover screens because the cover rail
 * overlay draws its own Photo/Video pill synced with tap-to-record.
 */
internal object LocketCameraModeSelectorFingerprint : Fingerprint(
    definingClass = "Lyz1;",
    name = "b",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    filters = listOf(
        string("camera-mode-selector"),
        string("camera-mode-knob")
    )
)

/**
 * History viewer BoxWithConstraints body (`il7.a`). Computes the card side
 * length (`cardSize`) from width only and places the reply/activity bar at
 * `navBar + 102dp`. On cover screens the Compact camera layout patch clamps
 * `cardSize` to the available height and tightens the reply bar offset.
 */
internal object LocketHistoryViewerLayoutFingerprint : Fingerprint(
    definingClass = "Lil7;",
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
 * History card composable (`ci7.c`, tagged `"history-card-photo"` and
 * `"history-card-byline"`). Reserves `navBar + 158dp` at the bottom of its
 * Column; on cover screens the Compact camera layout patch tightens this to
 * match the lowered reply bar.
 */
internal object LocketHistoryCardLayoutFingerprint : Fingerprint(
    definingClass = "Lci7;",
    name = "c",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    filters = listOf(
        string("history-card-photo"),
        string("history-card-byline")
    )
)

/**
 * History bottom accessories row (`fq7.a`, tagged `"home-history-accessories"`).
 * Renders the Gallery (view all lockets) and Share buttons at the bottom of the
 * History viewer. On Z Flip cover screens, the Compact camera layout patch moves
 * Share next to Gallery and adds a Move-to-top button on the right.
 */
internal object LocketHistoryAccessoriesFingerprint : Fingerprint(
    definingClass = "Lfq7;",
    name = "a",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    filters = listOf(
        string("home-history-accessories")
    )
)
