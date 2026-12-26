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
    definingClass = "Lws6;",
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
    definingClass = "Lel;",
    filters = listOf(string("Locket-share-"))
)

internal object LocketGroupMarkAsReadFingerprint : Fingerprint(
    definingClass = "Lpa;",
    name = "d",
    parameters = listOf(
        "Ljava/lang/String;",
        "J",
        "Lem3;"
    ),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketMarkMomentViewedFingerprint : Fingerprint(
    definingClass = "Lrt5;",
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
    definingClass = "Lo0h;",
    name = "y",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;"
    ),
    returnType = "[B",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

internal object LocketProfileSupportSectionFingerprint : Fingerprint(
    definingClass = "Lr79;",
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
    definingClass = "Ldq0;",
    name = "z0",
    parameters = listOf("Lmv5;"),
    returnType = "Lla5;",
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
    definingClass = "Lko9;",
    name = "x",
    parameters = listOf("Lla5;"),
    returnType = "Ljava/util/LinkedHashMap;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

internal object LocketGoldAccessInitFingerprint : Fingerprint(
    definingClass = "Lds6;",
    name = "<init>",
    parameters = listOf(
        "Z",
        "Ljava/util/Map;",
        "Z",
        "Z",
        "J",
        "J",
        "Ljava/util/Set;",
        "Ldu6;",
        "Ljava/lang/Long;",
        "Z"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

internal object LocketRecordingDurationCheckFingerprint : Fingerprint(
    definingClass = "Lza2;",
    filters = listOf(literal(10001))
)

internal object LocketCaptureTriggerDurationCheckFingerprint : Fingerprint(
    definingClass = "Lnj2;",
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(literal(10001))
)

internal object LocketCaptureStateInitFingerprint : Fingerprint(
    definingClass = "Lum2;",
    name = "<init>",
    parameters = listOf(
        "Z",
        "Z",
        "Lrrb;",
        "Lsb9;",
        "Z",
        "Z",
        "Ljava/lang/Integer;",
        "Z",
        "Z",
        "Ljava/lang/Long;",
        "Ljava/util/UUID;",
        "Landroid/graphics/Bitmap;",
        "Lw4c;",
        "Z",
        "Z",
        "Lgkg;",
        "J",
        "Z"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

internal object LocketGoldAccessFingerprint : Fingerprint(
    definingClass = "Lko9;",
    name = "v",
    parameters = listOf("Lla5;", "Lzs6;"),
    returnType = "Lds6;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

internal object LocketCameraJpegQualityFingerprint : Fingerprint(
    definingClass = "Lja2;",
    filters = listOf(string("jpegQuality"))
)

internal object LocketCameraSettingsResolveFingerprint : Fingerprint(
    definingClass = "Lb12;",
    name = "a",
    parameters = listOf("I"),
    returnType = "Ldc4;",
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
    definingClass = "Luye;",
    name = "h",
    parameters = listOf(
        "Landroid/net/Uri;",
        "Ljye;"
    ),
    returnType = "Ld6g;",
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
    definingClass = "Lsf4;",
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
    definingClass = "Lhb2;",
    name = "a",
    parameters = listOf(
        "Lcb2;",
        "Z",
        "Z",
        "La5a;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lso6;",
        "I"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

internal object LocketUploadBitmapWriteFingerprint : Fingerprint(
    definingClass = "Lef7;",
    name = "d0",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Landroid/graphics/Bitmap;",
        "Lakd;"
    ),
    returnType = "Logd;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(string(".pending"))
)

internal object LocketDraftMediaWriteFingerprint : Fingerprint(
    definingClass = "Lv3e;",
    name = "c",
    parameters = listOf("Lsb9;", "Lzib;"),
    returnType = "Lu3e;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(string(".pending"))
)

// 2.5.2 CameraX preview surface-provider delegation: Lp92.b(Lqaf;)V fetches
// Liub.getSurfaceProvider() (field e holds the PreviewView).
internal object LocketPreviewProviderFetchFingerprint : Fingerprint(
    definingClass = "Lga2;",
    name = "b",
    parameters = listOf("Lvcf;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketPendingRecordingStartFingerprint : Fingerprint(
    definingClass = "Lds;",
    name = "G",
    parameters = listOf(
        "Ljava/util/concurrent/Executor;",
        "Lca2;"
    ),
    returnType = "Lhlc;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

internal object LocketWidgetPushHandlerFingerprint : Fingerprint(
    definingClass = "Lcom/locket/data/firebase/WidgetPushService;",
    name = "d",
    parameters = listOf("Ljava/util/Map;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)
