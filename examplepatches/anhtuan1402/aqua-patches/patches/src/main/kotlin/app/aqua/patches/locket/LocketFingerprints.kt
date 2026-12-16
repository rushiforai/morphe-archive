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

package app.aqua.patches.locket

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
