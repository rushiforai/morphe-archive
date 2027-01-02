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
    definingClass = "Lzh8;",
    name = "p",
    parameters = listOf(
        "Lxg4;",
        "Ljava/lang/String;",
    ),
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)

internal object LocketGoldBadgeStateFingerprint : Fingerprint(
    definingClass = "Lws6;",
    name = "<init>",
    parameters = listOf(
        "Ljava/lang/Boolean;",
        "Ljava/lang/Boolean;",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
)

internal object LocketOwnProfileGoldBadgeFingerprint : Fingerprint(
    definingClass = "Ljkd;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

internal object LocketHistoryPersonBadgeFingerprint : Fingerprint(
    definingClass = "Lv8;",
    name = "d",
    parameters = listOf("Ljava/lang/Object;", "Lem3;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

internal object LocketHistoryReactionSenderFingerprint : Fingerprint(name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"), returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL), filters = listOf(string("expanded_picker")))

internal object LocketReactToMomentRequestFingerprint : Fingerprint(
    definingClass = "Lkgc;",
    name = "<init>",
    parameters = listOf(
        "I",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Lhzg;",
        "Lhzg;",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
)

internal object LocketThemeInitFingerprint : Fingerprint(definingClass = "Lej9;", name = "<clinit>",
    parameters = emptyList(), returnType = "V")

internal object LocketPlayerVolumeFingerprint : Fingerprint(
    definingClass = "Lvt9;",
    name = "a",
    parameters = listOf(
        "I",
        "Ljava/lang/Object;",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

internal object LocketCallableInvokeFingerprint : Fingerprint(
    definingClass = "Lwr5;",
    name = "a",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Lem3;",
    ),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

internal object LocketAppCheckTokenFingerprint : Fingerprint(definingClass = "Lap5;", name = "H0",
    parameters = emptyList(), returnType = "Lcom/google/android/gms/tasks/Task;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL, AccessFlags.DECLARED_SYNCHRONIZED))

internal object LocketInteropAppCheckTokenFingerprint : Fingerprint(definingClass = "Lr24;", name = "c",
    parameters = listOf("Z"), returnType = "Lcom/google/android/gms/tasks/Task;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

internal object LocketAppCheckFetchTokenFingerprint : Fingerprint(definingClass = "Lr24;", name = "b",
    parameters = emptyList(), returnType = "Lcom/google/android/gms/tasks/Task;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

internal object LocketCameraBindFingerprint : Fingerprint(definingClass = "Lza2;", name = "w",
    parameters = listOf("Z", "Z"), returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

internal object LocketShareComposerFingerprint : Fingerprint(
    filters = listOf(string("Locket-share-")),
)

internal object LocketGroupMarkAsReadFingerprint : Fingerprint(
    definingClass = "Lgd;",
    name = "d",
    parameters = listOf(
        "Ljava/lang/String;",
        "J",
        "Lem3;",
    ),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

internal object LocketMarkMomentViewedFingerprint : Fingerprint(name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"), returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL), filters = listOf(string("markMomentAsViewed")))

val LocketCertificatePinnerCheckFingerprint = Fingerprint(
    definingClass = "Lokhttp3/CertificatePinner;",
    name = "b",
    parameters = listOf(
        "Ljava/lang/String;",
        "Lkotlin/jvm/functions/Function0;",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

val LocketCertDigestFingerprint = Fingerprint(
    definingClass = "Lo0h;",
    name = "y",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
    ),
    returnType = "[B",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)

internal object LocketGoldOptionsSectionFingerprint : Fingerprint(definingClass = "Laag;", name = "invoke",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"), returnType = "Ljava/lang/Object;")

internal object LocketProfilePrivacySectionFingerprint : Fingerprint(definingClass = "Lti4;", name = "invoke",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"), returnType = "Ljava/lang/Object;")

// Rows under "Danger Zone" in the profile menu: Delete account and Sign out.
internal object LocketDangerZoneSectionFingerprint : Fingerprint(definingClass = "Ljo8;", name = "invoke",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"), returnType = "Ljava/lang/Object;")

// Content of the signed-out welcome screen; its last two functions are "Create an account" and "Sign in".
internal object LocketWelcomeContentInitFingerprint : Fingerprint(definingClass = "Ljsg;", name = "<init>",
    parameters = listOf("Lv11;", "La60;", "Lc5b;", "Ljava/util/List;", "Z", "Lkotlin/jvm/functions/Function0;",
        "Z", "Lkotlin/jvm/functions/Function0;", "Lkotlin/jvm/functions/Function0;"), returnType = "V")

// Full-screen white light shown while the front camera shoots with flash (front flash on, photo in review).
internal object LocketFrontFlashOverlayFingerprint : Fingerprint(definingClass = "Ljo9;", name = "s",
    parameters = listOf("Z", "Z", "Lso6;", "I"), returnType = "V")

internal object LocketMainActivityOnResumeFingerprint : Fingerprint(definingClass = "Lcom/locket/app/MainActivity;",
    name = "onResume", parameters = emptyList(),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

// 🐉 fingerprints-c123b3
internal object LocketMainActivityOnCreateFingerprint : Fingerprint(definingClass = "Lcom/locket/app/MainActivity;",
    name = "onCreate", parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

internal object LocketMainActivityOnNewIntentFingerprint : Fingerprint(definingClass = "Lcom/locket/app/MainActivity;",
    name = "onNewIntent", parameters = listOf("Landroid/content/Intent;"),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

internal object LocketSentryAttachScreenshotFingerprint : Fingerprint(
    definingClass = "Lio/sentry/android/core/SentryAndroidOptions;", name = "setAttachScreenshot",
    parameters = listOf("Z"), returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC))

internal object LocketMainApplicationOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/locket/app/LocketApplication;", name = "onCreate", parameters = emptyList(),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

internal object LocketConfigSnapshotFingerprint : Fingerprint(definingClass = "Ldq0;", name = "z0",
    parameters = listOf("Lmv5;"), returnType = "Lla5;", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC))

internal object LocketWidgetAlarmScheduleFingerprint : Fingerprint(name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"), returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL), filters = listOf(string("widget_refresh_periodic")))

/**
 * Home-screen widget renderer entry (`Lkug.j`).
 * Takes `(Bundle, WidgetPresentation, WidgetImages, PendingIntent)` and returns
 * the built `RemoteViews`; `Lkug.a` holds the `Context`.
 */
internal object LocketWidgetRenderFingerprint : Fingerprint(
    definingClass = "Lkug;",
    name = "j",
    parameters = listOf(
        "Landroid/os/Bundle;",
        "Lptg;",
        "Lctg;",
        "Landroid/app/PendingIntent;",
    ),
    returnType = "Landroid/widget/RemoteViews;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

internal object LocketResourceFontFingerprint : Fingerprint(definingClass = "Ln00;", name = "d",
    parameters = listOf("Lo1d;"),
    returnType = "Landroid/graphics/Typeface;", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

internal object LocketCameraStateInitFingerprint : Fingerprint(
    definingClass = "Lt72;",
    name = "<init>",
    parameters = listOf(
        "Lw42;",
        "Lc42;",
        "I",
        "Z",
        "Z",
        "Z",
        "Z",
        "Ljava/lang/Boolean;",
        "Lcb2;",
        "Ljava/lang/Boolean;",
        "Z",
        "Lti2;",
        "Ljava/lang/Boolean;",
        "I",
        "I",
        "Z",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
)

internal object LocketCameraControllerInitFingerprint : Fingerprint(
    definingClass = "Lza2;",
    name = "<init>",
    parameters = listOf(
        "Landroid/content/Context;",
        "Z",
        "Lw32;",
        "Lpp0;",
        "Lc42;",
        "Z",
        "Laj2;",
        "Lti2;",
        "Ldc4;",
        "Lk72;",
        "Lqi;",
        "Lkotlin/jvm/functions/Function0;",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
)

internal object LocketFeatureGatesFingerprint : Fingerprint(definingClass = "Lko9;", name = "x",
    parameters = listOf("Lla5;"), returnType = "Ljava/util/LinkedHashMap;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL))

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
        "Z",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
)

internal object LocketRecordingDurationCheckFingerprint : Fingerprint(definingClass = "Lza2;",
    filters = listOf(literal(10001)))

internal object LocketCaptureTriggerDurationCheckFingerprint : Fingerprint(name = "invoke",
    parameters = listOf("Ljava/lang/Object;"), returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL), filters = listOf(literal(10001)))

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
        "Z",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
)

internal object LocketGoldAccessFingerprint : Fingerprint(definingClass = "Lko9;", name = "v",
    parameters = listOf("Lla5;", "Lzs6;"),
    returnType = "Lds6;", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL))

internal object LocketCameraJpegQualityFingerprint : Fingerprint(
    filters = listOf(string("jpegQuality")),
)

internal object LocketCameraConfigBuilderFingerprint : Fingerprint(definingClass = "Lq08;", name = "<init>",
    parameters = listOf("Lcea;", "B"),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR))

internal object LocketUseCaseCameraBindFingerprint : Fingerprint(definingClass = "Lx6g;", name = "b",
    parameters = listOf("Lq32;", "Lq32;", "Lz7g;", "Lz7g;"),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

internal object LocketCaptureFinalizeFingerprint : Fingerprint(definingClass = "Lpo4;", name = "c",
    parameters = listOf("Lmdb;", "Lkotlin/jvm/functions/Function1;"), returnType = "Lsb9;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL), filters = listOf(string("image.jpg")))

internal object LocketCameraSettingsResolveFingerprint : Fingerprint(definingClass = "Lb12;", name = "a",
    parameters = listOf("I"), returnType = "Ldc4;", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

internal object LocketCameraSetZoomRatioFingerprint : Fingerprint(definingClass = "Lj12;", name = "e",
    parameters = listOf("F"), returnType = "Lg99;", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

internal object LocketMessageActionInitFingerprint : Fingerprint(
    definingClass = "Lqz9;",
    name = "<init>",
    parameters = listOf(
        "Ljava/lang/String;",
        "I",
        "Ljava/lang/String;",
        "Z",
        "Z",
        "Lkotlin/jvm/functions/Function0;",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
)

internal object LocketAmplitudeTrackFingerprint : Fingerprint(
    definingClass = "Llv;",
    name = "j",
    parameters = listOf(
        "Llv;",
        "Ljava/lang/String;",
        "Ljava/util/Map;",
        "I",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)

internal object LocketAppsFlyerInitFingerprint : Fingerprint(
    definingClass = "Lcom/appsflyer/internal/AFa1ySDK;",
    name = "init",
    parameters = listOf(
        "Ljava/lang/String;",
        "Lcom/appsflyer/AppsFlyerConversionListener;",
        "Landroid/content/Context;",
    ),
    returnType = "Lcom/appsflyer/AppsFlyerLib;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

internal object LocketSentryAndroidInitFingerprint : Fingerprint(
    definingClass = "Lbg7;",
    name = "q",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Z",
        "Lhqa;",
        "Ljava/lang/String;",
        "D",
    ),
    returnType = "Lt7e;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)

internal object LocketStoragePutFileFingerprint : Fingerprint(
    definingClass = "Luye;",
    name = "h",
    parameters = listOf(
        "Landroid/net/Uri;",
        "Ljye;",
    ),
    returnType = "Ld6g;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

internal object LocketFriendRowSubtitleFingerprint : Fingerprint(
    definingClass = "Lwh3;",
    name = "i",
    parameters = listOf(
        "Ljk7;",
        "Lfk7;",
        "Z",
        "Lso6;",
        "I",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
)

internal object LocketGroupUpdateApplierFingerprint : Fingerprint(definingClass = "Lbb7;", name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

internal object LocketDirectMessageMapperFingerprint : Fingerprint(
    definingClass = "Ltq5;",
    name = "d",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/util/Map;",
    ),
    returnType = "Lxg4;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)

internal object LocketCaptionLimitValidatorFingerprint : Fingerprint(
    definingClass = "Lpt9;",
    name = "g",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "I",
        "Z",
        "Lkotlin/jvm/functions/Function0;",
    ),
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)

internal object LocketCaptionInputFilterFingerprint : Fingerprint(definingClass = "Lvhb;", name = "invoke",
    parameters = listOf("Ljava/lang/Object;"), returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL), filters = listOf(literal(200)))

internal object LocketDeletedMomentsQueryFingerprint : Fingerprint(definingClass = "Lsf4;", name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"), returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL), filters = listOf(string("deleted_moments")))

internal object LocketCameraControlVisibilityFingerprint : Fingerprint(
    definingClass = "Lo12;",
    name = "a",
    parameters = listOf(
        "Z",
        "La5a;",
        "Z",
        "Ldc3;",
        "Lso6;",
        "I",
        "I",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
)

internal object LocketZoomControllerInitFingerprint : Fingerprint(
    definingClass = "Lj12;",
    name = "<init>",
    parameters = listOf(
        "Lb52;",
        "Le25;",
        "Ls06;",
        "Lr46;",
        "Laye;",
        "Lwuf;",
        "Lmn9;",
        "Lz4h;",
        "Le5h;",
        "Lqx1;",
        "Lf8g;",
        "Lk8g;",
        "Lklg;",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
)

internal object LocketLibraryImportLaunchFingerprint : Fingerprint(definingClass = "Lw7;", name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

internal object LocketLibraryPickResultFingerprint : Fingerprint(definingClass = "Lhn;", name = "e",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

internal object LocketVideoMediaPrepCheckFingerprint : Fingerprint(definingClass = "Lv3e;", name = "d",
    parameters = listOf("Lsb9;", "Ljava/lang/String;"),
    returnType = "Lhig;", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

internal object LocketVideoUploadCheckFingerprint : Fingerprint(definingClass = "Lfe;", name = "l",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;", accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL))

internal object LocketVideoTransformFingerprint : Fingerprint(
    definingClass = "Lt9d;",
    name = "g",
    parameters = listOf(
        "Ljava/io/File;",
        "Ljava/io/File;",
        "Ljava/io/File;",
        "I",
        "Z",
        "Lfm3;",
    ),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

internal object LocketVideoCropOutputCheckFingerprint : Fingerprint(definingClass = "Lmg5;", name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

internal object LocketAudioEncoderFactoryFingerprint : Fingerprint(
    definingClass = "Lh24;",
    name = "e",
    parameters = listOf(
        "Ll86;",
        "Landroid/media/metrics/LogSessionId;",
    ),
    returnType = "Lq14;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

internal object LocketSendDurationCheckFingerprint : Fingerprint(
    filters = listOf(string("Gold access changed")),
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
        "I",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
)

internal object LocketUploadBitmapWriteFingerprint : Fingerprint(
    definingClass = "Lef7;",
    name = "d0",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Landroid/graphics/Bitmap;",
        "Lakd;",
    ),
    returnType = "Logd;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(string(".pending")),
)

internal object LocketDraftMediaWriteFingerprint : Fingerprint(definingClass = "Lv3e;", name = "c",
    parameters = listOf("Lsb9;", "Lzib;"), returnType = "Lu3e;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL), filters = listOf(string(".pending")))

// CameraX preview surface-provider delegation: Lga2.b(Lvcf;)V fetches
// PreviewView.getSurfaceProvider() (field e holds the PreviewView).
internal object LocketPreviewProviderFetchFingerprint : Fingerprint(definingClass = "Lga2;", name = "b",
    parameters = listOf("Lvcf;"), returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

internal object LocketPendingRecordingStartFingerprint : Fingerprint(
    definingClass = "Lds;",
    name = "G",
    parameters = listOf(
        "Ljava/util/concurrent/Executor;",
        "Lca2;",
    ),
    returnType = "Lhlc;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

internal object LocketRecorderStartFingerprint : Fingerprint(
    definingClass = "Lflc;",
    name = "L",
    parameters = listOf("Ll61;", "Z"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

internal object LocketRecordingFinalizeFingerprint : Fingerprint(
    definingClass = "Ll61;",
    name = "f",
    parameters = listOf("Landroid/net/Uri;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

internal object LocketWidgetPushHandlerFingerprint : Fingerprint(
    definingClass = "Lcom/locket/data/firebase/WidgetPushService;", name = "d", parameters = listOf("Ljava/util/Map;"),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

/**
 * Camera screen layout calculation (`Lxk2.a`, the BoxWithConstraints
 * content lambda): derives the preview side and the leftover spacing from
 * the maximum width/height budget. The Compact camera layout patch shrinks
 * the preview side when the budget goes negative on short cover displays.
 */
internal object LocketCameraLayoutFingerprint : Fingerprint(definingClass = "Lxk2;", name = "a",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

/**
 * Stock right-controls content (`Lhl2.a`): the flip /
 * captions / close column rendered inside the capture footer. The
 * Compact camera layout patch skips its compose body on cover screens
 * so the stock flip camera button (the duplicated rotate control at
 * the bottom-right) is not emitted at all; the constructor still runs
 * the callback captures the rail needs.
 */
internal object LocketRightControlsContentFingerprint : Fingerprint(definingClass = "Lhl2;", name = "a",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

/**
 * Camera viewfinder composable (`Lph7.a`, the synthetic
 * lambda invoked by the preview Box): its `AndroidView` modifier
 * clips the preview with a 60% `RoundedCornerShape`, which renders
 * as a circle on the square cover viewfinder. The Compact camera
 * layout patch lowers that corner percentage on cover screens so
 * the viewfinder is a rounded rectangle like the Split Studio
 * design (upstream `borderRadius = cameraWidth / 6.9`).
 */
internal object LocketPreviewShapeFingerprint : Fingerprint(definingClass = "Lph7;", name = "a",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL), filters = listOf(literal(0x42700000)))

/**
 * Capture footer content (`Ldl2.f`, the capture footer
 * AnimatedVisibility content): its root Column policy is created here.
 * The Compact camera layout patch flips the footer alignment to the
 * end edge on cover screens.
 */
internal object LocketCaptureFooterFingerprint : Fingerprint(
    definingClass = "Ldl2;",
    name = "f",
    parameters = listOf(
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
    ),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/**
 * Right-controls button construction (`Lhl2.<init>` with the
 * flip/captions callbacks). The Compact camera layout patch captures
 * the flip callback from here for its cover rail overlay.
 */
internal object LocketFlipButtonInitFingerprint : Fingerprint(
    definingClass = "Lhl2;",
    name = "<init>",
    parameters = listOf(
        "Z",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lwm2;",
        "Z",
        "Le3d;",
        "La60;",
        "La60;",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR, AccessFlags.SYNTHETIC),
)

/**
 * Host activity result callback (`Lp93.onActivityResult`, the
 * obfuscated ComponentActivity base of MainActivity). The Compact
 * camera layout patch intercepts the cover rail picker's request code
 * here and forwards the picked Uri to the captured stock callbacks.
 */
internal object LocketActivityResultFingerprint : Fingerprint(
    definingClass = "Lp93;",
    name = "onActivityResult",
    parameters = listOf(
        "I",
        "I",
        "Landroid/content/Intent;",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
)

/**
 * Preview-side controls construction (`Ljsg.<init>` carrying
 * the flash/retake/gallery callbacks). The Compact camera layout
 * patch captures those callbacks for its cover rail overlay.
 */
internal object LocketPreviewControlsInitFingerprint : Fingerprint(
    definingClass = "Ljsg;",
    name = "<init>",
    parameters = listOf(
        "Z",
        "Lwm2;",
        "Le3d;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Z",
        "Ljava/util/List;",
        "Lkotlin/jvm/functions/Function0;",
        "Li49;",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR, AccessFlags.SYNTHETIC),
)

/**
 * Picker result dispatcher constructions (`Lhn.<init>` merged
 * synthetic callbacks). The Compact camera layout patch captures the
 * mode 6 (camera library import) instance from these constructors so
 * its cover rail picker can deliver picks to the stock handler.
 */
internal object LocketGmObjectInitFingerprint : Fingerprint(
    definingClass = "Lhn;",
    name = "<init>",
    parameters = listOf(
        "Ljava/lang/Object;",
        "B",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR, AccessFlags.SYNTHETIC),
)

internal object LocketGmZuInitFingerprint : Fingerprint(
    definingClass = "Lhn;",
    name = "<init>",
    parameters = listOf(
        "Lfw;",
        "Ljava/lang/Object;",
        "B",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR, AccessFlags.SYNTHETIC),
)

/**
 * Root screen composables carrying an inlined copy of the bottom
 * navigation dock (`Ldu7.c` and `Lla4.l`, each sizing the dock
 * pill with a 203dp width constant). The Compact camera layout patch
 * zeroes that width on cover screens, hiding the dock.
 */
internal object LocketDockOq7Fingerprint : Fingerprint(
    definingClass = "Ldu7;",
    name = "c",
    parameters = listOf(
        "Let7;",
        "Lkotlin/jvm/functions/Function2;",
        "Lkotlin/jvm/functions/Function0;",
        "La5a;",
        "F",
        "Ljava/lang/Float;",
        "Lkotlin/jvm/functions/Function0;",
        "Z",
        "Z",
        "Z",
        "Lso6;",
        "I",
        "I",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
)

internal object LocketDockLg2Fingerprint : Fingerprint(
    definingClass = "Lla4;",
    name = "l",
    parameters = listOf(
        "La5a;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Z",
        "Ldc3;",
        "Z",
        "Z",
        "Lop7;",
        "Lso6;",
        "I",
        "I",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
)

/**
 * Capture footer construction (`Lil2.<init>` carrying the
 * compose slot). The Compact camera layout patch captures that slot
 * for its compose rail overlay.
 */
internal object LocketSendFooterInitFingerprint : Fingerprint(
    definingClass = "Lil2;",
    name = "<init>",
    parameters = listOf(
        "Z",
        "Z",
        "Lwm2;",
        "Ldc3;",
        "La5a;",
        "Z",
        "Lrve;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR, AccessFlags.SYNTHETIC),
)

/**
 * Send-action lambda construction (`Lv17.<init>` synthetic
 * five-arg constructor). Byte kind 22 is the stock send action whose
 * handler marks the send state and launches the upload pipeline.
 * The Compact camera layout patch captures that instance for its
 * compose rail overlay.
 */
internal object LocketSendActionInitFingerprint : Fingerprint(
    definingClass = "Lv17;",
    name = "<init>",
    parameters = listOf(
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "B",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR, AccessFlags.SYNTHETIC),
)

/**
 * Prepared-media state read (`Lyt7.h` casts the holder value
 * to `Lsb9`). The Compact camera layout patch captures that holder so
 * its compose rail overlay can read the live prepared media.
 */
internal object LocketPreparedMediaReadFingerprint : Fingerprint(definingClass = "Lyt7;", name = "h",
    parameters = listOf("Lsea;"),
    returnType = "Lsb9;", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL))

/**
 * Send reactor lambda construction (`Lig.<init>` synthetic
 * six-arg constructor). Byte kind 3 is the stock send reactor: it
 * marks the pending media, then invokes the send action with its
 * completion callback. The Compact camera layout patch captures
 * that instance for its compose rail overlay.
 */
internal object LocketSendReactorInitFingerprint : Fingerprint(
    definingClass = "Lig;",
    name = "<init>",
    parameters = listOf(
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "B",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR, AccessFlags.SYNTHETIC),
)

/**
 * Two-value effect construction (`Li6.<init>`). Byte kind 17 is the
 * camera screen's effect that reports its draft to the page around it,
 * which only loads the recipients while it holds one. Its first
 * argument is that report function. Quick snap captures it.
 */
internal object LocketDraftReportInitFingerprint : Fingerprint(
    definingClass = "Li6;",
    name = "<init>",
    parameters = listOf(
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "Lem3;",
        "B",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR, AccessFlags.SYNTHETIC),
)

/**
 * Video-mode sync effect construction (`Loj2.<init>`
 * carrying the capture-mode state holders). Its mode holder is
 * synced into the capture controller by a stock effect; the
 * Compact camera layout patch captures the instance so the cover
 * rail long-press can set the holder to VIDEO before switching.
 */
internal object LocketVideoModeEffectInitFingerprint : Fingerprint(
    definingClass = "Loj2;",
    name = "<init>",
    parameters = listOf(
        "Z",
        "Z",
        "Lwm2;",
        "Lfn2;",
        "Z",
        "Lza2;",
        "Lsea;",
        "Lsea;",
        "Lsea;",
        "Lep3;",
        "La60;",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR, AccessFlags.SYNTHETIC),
)

/**
 * Flash/retake button emit (`Ljsg.a`). On cover screens
 * the Compact camera layout patch skips it: the stock footer
 * column alignment leaves it peeking at the bottom-right corner
 * while the rail overlay already provides the flash toggle.
 */
internal object LocketFlashButtonFingerprint : Fingerprint(definingClass = "Ljsg;", name = "a",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

internal object LocketShutterRowFingerprint : Fingerprint(
    definingClass = "Lsm2;",
    name = "a",
    parameters = listOf(
        "F",
        "Lwm2;",
        "Lkotlin/jvm/functions/Function1;",
        "Lkotlin/jvm/functions/Function0;",
        "Llh2;",
        "Lkotlin/jvm/functions/Function1;",
        "Lkotlin/jvm/functions/Function2;",
        "Lkotlin/jvm/functions/Function0;",
        "Lso6;",
        "I",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
)

/**
 * Stock Photo/Video mode pill (tagged `"camera-mode-selector"` /
 * `"camera-mode-knob"`). Skipped on cover screens because the cover rail
 * overlay draws its own Photo/Video pill synced with tap-to-record.
 */
internal object LocketCameraModeSelectorFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    filters = listOf(
        string("camera-mode-selector"),
        string("camera-mode-knob"),
    ),
)

/**
 * History viewer BoxWithConstraints body (`Lno7.a`). Computes the card side
 * length (`cardSize`) from width only and places the reply/activity bar at
 * `navBar + 102dp`. On cover screens the Compact camera layout patch clamps
 * `cardSize` to the available height and tightens the reply bar offset.
 */
internal object LocketHistoryViewerLayoutFingerprint : Fingerprint(
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(
        string("history-viewer-pager"),
        string("history-reply-closed-bar"),
    ),
)

/**
 * History card composable (`Lgl7.c`, tagged `"history-card-photo"` and
 * `"history-card-byline"`). Reserves `navBar + 158dp` at the bottom of its
 * Column; on cover screens the Compact camera layout patch tightens this to
 * match the lowered reply bar.
 */
internal object LocketHistoryCardLayoutFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    filters = listOf(
        string("history-card-photo"),
        string("history-card-byline"),
    ),
)

internal object LocketHistoryZoomTransformFingerprint : Fingerprint(
    definingClass = "Lxh6;",
    name = "a",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

internal object LocketHistoryZoomResetFingerprint : Fingerprint(
    definingClass = "Ljd7;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

internal object LocketHistoryZoomLayerFingerprint : Fingerprint(
    definingClass = "Ls67;",
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/**
 * History bottom accessories row (`Lst7.a`, tagged `"home-history-accessories"`).
 * Renders the Gallery (view all lockets) and Share buttons at the bottom of the
 * History viewer. On Z Flip cover screens, the Compact camera layout patch moves
 * Share next to Gallery and adds a Move-to-top button on the right.
 */
internal object LocketHistoryAccessoriesFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    filters = listOf(
        string("home-history-accessories"),
    ),
)

/**
 * Primary shared Compose Avatar composable (`Lne7.k`, with callers
 * across history, activity, chats, friends, and profile). `p0` is the avatar URL `String`,
 * `p4` is the Compose `Modifier` (`La5a;`, defaulted when `p14 & 8 != 0`).
 */
internal object LocketAvatarComposableFingerprint : Fingerprint(
    definingClass = "Lne7;",
    name = "k",
    parameters = listOf(
        "Ljava/lang/String;",
        "F",
        "J",
        "La5a;",
        "F",
        "Ljava/util/List;",
        "F",
        "Lo76;",
        "J",
        "Lbn6;",
        "Lso6;",
        "I",
        "I",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
)

/**
 * Secondary remote image composable (`Ldw9.e`), used by group avatar
 * call sites (`group-byline-avatar`, `group-avatar-upload`). `p0` is the URL `String`, `p1` is
 * the key/tag `String`, and `p2` is the required Compose `Modifier` (`La5a;`).
 */
internal object LocketRemoteImageComposableFingerprint : Fingerprint(
    definingClass = "Ldw9;",
    name = "e",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "La5a;",
        "Lkotlin/jvm/functions/Function0;",
        "Z",
        "Lhl3;",
        "I",
        "Z",
        "Ljava/lang/Integer;",
        "Lkotlin/jvm/functions/Function0;",
        "Z",
        "Lv18;",
        "Lso6;",
        "I",
        "I",
        "I",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
)

/**
 * CaptureViewModel constructor (`Lfn2.<init>`).
 * Holds draft store (`b:Lpo4;`), session (`l:UUID;`), and `MutableStateFlow<Lum2>` (`m:Lrve;`).
 */
internal object LocketCaptureViewModelInitFingerprint : Fingerprint(
    definingClass = "Lfn2;",
    name = "<init>",
    parameters = listOf(
        "Lpo4;",
        "Lpp0;",
        "Lw32;",
        "Ldd4;",
        "Lk72;",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
)

/**
 * Birthday prompt presentation entry point in 2.5.2 (`Lqk1.f(Lml1;Ljava/time/MonthDay;)Z`).
 * Populates `MutableStateFlow Lqk1.e` with the birthday bottom sheet and emits Amplitude event
 * `"prompted_birthday"` with `"presentation_source"`.
 */
internal object LocketBirthdayPromptPresentFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Ldm1;", "Ljava/time/MonthDay;"),
    filters = listOf(
        string("presentation_source"),
        string("prompted_birthday"),
    ),
)

/**
 * Native Compose Captions picker bottom sheet in 2.5.2 (`Lst2.h`, `regs=55`, string
 * `"caption-picker"`). `p1` (`v45`) is `List<Lze2>` (`captionSections`), `p3` (`v47`) is
 * `Function1<String, Unit> onSelectCaption` (invoked with `Lfe2.a` overlay_id), and `p4` (`v48`)
 * is `Function0<Unit> onDismiss`.
 */
internal object LocketCaptionPickerSheetFingerprint : Fingerprint(
    parameters = listOf(
        "Z",
        "Ljava/util/List;",
        "Ljava/lang/String;",
        "Lkotlin/jvm/functions/Function1;",
        "Lkotlin/jvm/functions/Function0;",
        "J",
        "Ljava/time/LocalDate;",
        "Lkotlin/jvm/functions/Function1;",
        "Lso6;",
        "I",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    filters = listOf(string("caption-picker")),
)

/**
 * Chat screen auto-mark-as-read LaunchedEffect coroutine in 2.5.2 (`Ldg0.invokeSuspend`).
 * Tag 3 reads `Lr77` (`Ldg0.b`) + latest message timestamp (`Ldg0.c:J`) and launches
 * `Lm77(vm, ts, null, 0)` on `Lvy3.W(vm)` via `Lymd.L(..., 3)`.
 * Verified register layout in 2.5.2 `base.apk`: regs=19, locals=17, ins=2.
 */
internal object LocketChatMarkAsReadAutoFingerprint : Fingerprint(definingClass = "Lug0;", name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

/**
 * Chat ViewModel `onCleared()` override in 2.5.2 (`Lr77.d()V`).
 * Verified register layout in 2.5.2 `base.apk`: regs=3, locals=2, ins=1, `p0=v2`.
 */
internal object LocketChatViewModelClearedFingerprint : Fingerprint(definingClass = "Ld87;", name = "d",
    parameters = emptyList(), returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

/**
 * Chat ViewModel constructor in 2.5.2 (`Lr77.<init>`, extends `Lwjg;` `ViewModel`).
 * Holds `b:Ljava/lang/String;` (`conversationId`) and `c:Lzc7;` (`markAsRead` repo).
 * Verified register layout in 2.5.2 `base.apk`: regs=13, locals=0, ins=13, `p0=v0`.
 */
internal object LocketChatViewModelInitFingerprint : Fingerprint(
    definingClass = "Ld87;",
    name = "<init>",
    parameters = listOf(
        "Ljava/lang/String;",
        "Lkd7;",
        "Lun9;",
        "Lz27;",
        "Lkotlin/jvm/functions/Function0;",
        "Lavc;",
        "Lzf6;",
        "Lve5;",
        "Lehc;",
        "Li57;",
        "Lr57;",
        "Lta;",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
)

/**
 * Direct (1:1) chat ViewModel constructor in 2.6.2 (`Ltf4.<init>`). Takes the direct
 * command repo (`Lq8;`), session uid (`String`), peer uid (`String`), conversation id
 * (`String`), reactions repo (`Lehc;`), optional pending command (`Lve4;`) and defaults mask.
 * Fields: `b:Lq8;` repo, `c:String` own uid, `d:String` peer uid, `e:String` conversation id.
 */
internal object LocketDirectChatViewModelInitFingerprint : Fingerprint(
    definingClass = "Ltf4;",
    name = "<init>",
    parameters = listOf(
        "Lq8;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Lehc;",
        "Lve4;",
        "I",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
)

/** Direct (1:1) chat ViewModel `onCleared()` override in 2.6.2 (`Ltf4.d()V`). */
internal object LocketDirectChatViewModelClearedFingerprint : Fingerprint(
    definingClass = "Ltf4;",
    name = "d",
    parameters = emptyList(),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/**
 * Direct (1:1) chat READ receipt flow collector in 2.6.2 (`Lv8.a(Lxg4;Lem3;)Ljava/lang/Object;`).
 * Reads `v8.b:Ltf4;` (chat ViewModel) and `v8.c:Ljava/lang/String;` (conversation id), builds
 * `Lih4;` with kind `cf4.i` (READ) and calls `Lq8;.c(Lih4;Lem3;)`.
 */
internal object LocketDirectChatReadReceiptFingerprint : Fingerprint(
    definingClass = "Lv8;",
    name = "a",
    parameters = listOf("Lxg4;", "Lem3;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/** Direct (1:1) chat conversation composable in 2.6.2 (`Lkj4.a(Ltf4; ...)`). */
internal object LocketDirectConversationComposedFingerprint : Fingerprint(
    definingClass = "Lkj4;",
    name = "a",
    parameters = listOf(
        "Ltf4;", "Ljava/lang/String;", "Ljava/lang/String;", "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function1;", "Ljava/lang/String;", "Ljava/lang/String;",
        "Lkotlin/jvm/functions/Function1;", "Z", "Ldc3;", "Z", "Z", "Z", "Ldc3;",
        "Ljava/lang/String;", "Z", "Z", "Z", "Lso6;", "I",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
)

/** Group chat conversation composable in 2.6.2 (`Ld97.a(Ld87; ...)`). */
internal object LocketGroupConversationComposedFingerprint : Fingerprint(
    definingClass = "Ld97;",
    name = "a",
    parameters = listOf(
        "Ld87;", "Lkotlin/jvm/functions/Function0;", "Lkotlin/jvm/functions/Function1;",
        "Lkotlin/jvm/functions/Function1;", "Ljava/lang/String;", "Lso6;", "I",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
)

/**
 * Navigation state updater in 2.6.2 (`Lhk.j(Z)V`), called after any push/pop/tab change.
 * Reads the current route from `hk.j:Lnk;` via `Lnk.c()Le7;`: a conversation screen is
 * `Ld7;` wrapping `Lqpe;` (direct) or `Lspe;` (group).
 */
internal object LocketNavigationRouteChangedFingerprint : Fingerprint(
    definingClass = "Lhk;",
    name = "j",
    parameters = listOf("Z"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/**
 * History feed model constructor in 2.5.2 (`Lhq7.<init>(List<Lqi7>)V`).
 * Stores the ordered feed items and validates unique `Lqi7.a()` keys (throws
 * `"Failed requirement."` on duplicate keys).
 */
internal object LocketHistoryFeedInitFingerprint : Fingerprint(definingClass = "Ltq7;", name = "<init>",
    parameters = listOf("Ljava/util/List;"), returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR), filters = listOf(string("Failed requirement.")))

/**
 * 3-column History Grid BoxWithConstraints lambda in 2.5.2 (`Lun6.a`, tagged `"history-grid"`).
 * Caches `Lvn6` (the lazy grid items lambda calling `interceptGridPhotos`) in `remember(...)`.
 * Verified register layout in 2.5.2 `base.apk`: regs=33, ins=4, outs=14.
 */
internal object LocketHistoryGridHostFingerprint : Fingerprint(
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL), filters = listOf(string("history-grid")))

/**
 * 3-column History Grid lazy items lambda in 2.5.2 (`Lvn6.invoke(Object)Object`),
 * constructed by `Lun6.a` (`"history-grid"`). Reads `Leq7.a:List<Lwl7>` directly.
 */
internal object LocketHistoryGridItemsFingerprint : Fingerprint(definingClass = "Lho6;", name = "invoke",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

/**
 * History mark-moment-as-viewed entry point in 2.5.2 (`Lje.v(String)V`).
 * Launches `Lg9` tag 3 -> `Lie` (`HistoryMetadata` Room DB) -> `Let5.invokeSuspend`.
 * Verified register layout in 2.5.2 `base.apk`: regs=11, locals=9, ins=2, `p0=v9`, `p1=v10`.
 */
internal object LocketHistoryMarkMomentViewedEntryFingerprint : Fingerprint(definingClass = "Lxe;", name = "w",
    parameters = listOf("Ljava/lang/String;"),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

/**
 * History screen host composable in 2.5.2 (`Lza8.k`). Builds the `Lhq7` feed model inside
 * `remember(eq7.a, eq7.c) { Lgy5.I(eq7) }` and passes it into `Lgi7` -> `Lv94.u` -> `Lao7.a`.
 * Verified register layout in 2.5.2 `base.apk`: regs=97, ins=42, outs=44.
 */
internal object LocketHistoryScreenFingerprint : Fingerprint(
    definingClass = "Lpaa;",
    name = "d",
    parameters = listOf(
        "Lqq7;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function1;",
        "Lkotlin/jvm/functions/Function2;",
        "Lkotlin/jvm/functions/Function2;",
        "Lkotlin/jvm/functions/Function1;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function1;",
        "Lkotlin/jvm/functions/Function2;",
        "Lkotlin/jvm/functions/Function0;",
        "Z",
        "Z",
        "Z",
        "Lpl7;",
        "Lrn7;",
        "Ldc3;",
        "Lqd;",
        "Lkotlin/jvm/functions/Function1;",
        "Z",
        "Lkotlin/jvm/functions/Function1;",
        "Lkotlin/jvm/functions/Function1;",
        "Z",
        "Ldc3;",
        "Lkotlin/jvm/functions/Function0;",
        "Luh7;",
        "Lcn6;",
        "Lkotlin/jvm/functions/Function1;",
        "Lvyb;",
        "Z",
        "Z",
        "Ldc3;",
        "Liq7;",
        "Lkotlin/jvm/functions/Function1;",
        "Lso6;",
        "I",
        "I",
        "I",
        "I",
        "I",
        "I",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
)

/**
 * History ViewModel / controller constructor in 2.5.2 (`Lje.<init>`, implements `Lmn7;`).
 * Verified register layout in 2.5.2 `base.apk`: regs=42, locals=29, ins=13, `p0=v29` (`this`).
 */
internal object LocketHistoryViewModelInitFingerprint : Fingerprint(
    definingClass = "Lxe;",
    name = "<init>",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lvm;",
        "Lwo5;",
        "Lko5;",
        "Los8;",
        "Loa4;",
        "Liz5;",
        "Lpl;",
        "Lm9;",
        "Ldl1;",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
)

/**
 * Home vertical pager page host composable in 2.5.2 (`Lhu7.d`).
 * Computes `Lhu7.b` (`isCameraFocused = currentRoute == Lx6.a && foreground && hPage == 1 && vPage == 0`)
 * when composing the Camera page (`Lx6.a`).
 * Verified register layout in 2.5.2 `base.apk`: regs=20, locals=10, ins=10.
 */
internal object LocketHomePageContentFingerprint : Fingerprint(
    definingClass = "Lyu7;",
    name = "d",
    parameters = listOf(
        "Z",
        "Le7;",
        "Lf44;",
        "Lf44;",
        "Leud;",
        "Lzoe;",
        "Lrve;",
        "Ldc3;",
        "Le7;",
        "Lso6;",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
)

/**
 * Home pager host composable in 2.5.2 (`Lhu7.c`). Constructs the outer `"home-vertical-pager"`
 * `flingBehavior` (`Lmt7.x` with default mask `0x1e`) and passes it into `Lgu7(vPager, vFling)`.
 * Verified register layout in 2.5.2 `base.apk`: regs=86, locals=66, ins=20.
 */
internal object LocketHomePagerContainerFingerprint : Fingerprint(
    definingClass = "Lyu7;",
    name = "c",
    parameters = listOf(
        "Le7;",
        "Z",
        "Lkotlin/jvm/functions/Function1;",
        "Ljava/lang/Object;",
        "Z",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Ljava/lang/Boolean;",
        "Ldc3;",
        "Ldc3;",
        "Lpl;",
        "Lum3;",
        "La5a;",
        "Ljava/lang/Float;",
        "Le7;",
        "Ldc3;",
        "Lso6;",
        "I",
        "I",
        "I",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
)

/**
 * Outer `"home-vertical-pager"` `NestedScrollConnection.onPreFling` in 2.5.2 (`Lgu7.T`).
 * Compares `abs(vPager.currentPageOffsetFraction)` against `1e-4f` (`0x38d1b717`) before
 * delegating the fling to `vPager.scroll { performFling }` and consuming `Velocity(0, available.y)`.
 * Verified register layout in 2.5.2 `base.apk`: regs=14, locals=10, ins=4.
 */
internal object LocketHomePagerNestedScrollPreFlingFingerprint : Fingerprint(definingClass = "Lxu7;", name = "S",
    parameters = listOf("J", "Lem3;"),
    returnType = "Ljava/lang/Object;", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

/**
 * Home horizontal/vertical pager `snapshotFlow` settle collector in 2.5.2 (`Ldu7.a`).
 * Invoked inside `Lo72`'s `LaunchedEffect(hPager, vPager)` whenever `isScrolling` transitions;
 * holds `a:Lp34;` (`hPager`, 0=Profile, 1=Home, 2=Chat) and `c:Lp34;` (`vPager`, 0=Camera, 1=History).
 * Verified register layout in 2.5.2 `base.apk`: regs=9, locals=6, ins=3.
 */
internal object LocketHomePagerSettledCollectorFingerprint : Fingerprint(definingClass = "Luu7;", name = "a",
    parameters = listOf("Z", "Lem3;"),
    returnType = "Ljava/lang/Object;", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

/**
 * Compose `ScrollableNode.startDragImmediately()` in 2.5.2 (`Lhwd.F1()Z`).
 * Checks `scrollingLogic.scrollableState.isScrollInProgress` (`Lqwd.a.a()`) and overscroll
 * state (`Lqwd.b.c()`) during `PointerEventPass.Initial` to decide whether to consume `DOWN`
 * immediately. Hook 4 returns `false` when a vertical `Lp34` pager without active overscroll
 * (`Lqwd.b == null || !Lqwd.b.c()`) is settling toward `page > 0` (`Lz2b.r.h() > 0`) so an
 * immediate upward History swipe reaches `"history-viewer-pager"` without mid-settle `DOWN`
 * stealing or freezes.
 * Verified register layout in 2.5.2 `base.apk`: regs=2, locals=1, ins=1.
 */
internal object LocketScrollableStartDragImmediatelyFingerprint : Fingerprint(definingClass = "Lsxd;", name = "F1",
    parameters = emptyList(), returnType = "Z", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

/**
 * Send / Capture Review ViewModel constructor in 2.5.2 (`Ld1e.<init>`).
 * Holds `i:Liue;` (`MutableStateFlow<Ln3e>`) whose `Ln3e.q:List<Lze2>` feeds both the Capture
 * Review caption pager (`Ln3e.c()`) and the Captions picker bottom sheet (`Lst2.h`).
 * Verified register layout in 2.5.2 `base.apk`: regs=9, ins=5, p0=v4 (`this`).
 */
internal object LocketSendViewModelInitFingerprint : Fingerprint(
    definingClass = "Lr2e;",
    name = "<init>",
    parameters = listOf(
        "Lrm;",
        "La23;",
        "Lo8;",
        "Lwf;",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
)

/**
 * Collector that replaces the Send ViewModel's caption sections (`La5e.q`) in 2.6.2 (`Lk2e.d`).
 * Its `List` branch is the only place Locket writes sections, on every catalog emission.
 * Anchored on the state copy mask that replaces only the sections and the selected caption.
 */
internal object LocketSendCaptionSectionsCollectorFingerprint : Fingerprint(
    parameters = listOf("Ljava/lang/Object;", "L"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(literal(0x39ffff)),
)

/**
 * Compose `VerticalPager` wrapper in 2.5.2 (`Lju7.f`). Called by only two sites in the APK:
 * `"home-vertical-pager"` (`Lqt7.f`, passing `Lgu7` in `p8` with `(p15 & 0x800) == 0`) and
 * `"history-viewer-pager"` (`Lao7.a`, passing `null` with `(p15 & 0x800) != 0`).
 * Verified register layout in 2.5.2 `base.apk`: regs=38, locals=22, ins=16.
 */
internal object LocketVerticalPagerHelperFingerprint : Fingerprint(
    definingClass = "Lav7;",
    name = "f",
    parameters = listOf(
        "Lf44;",
        "La5a;",
        "Lf3b;",
        "Lj3b;",
        "Lni1;",
        "Lzhf;",
        "Z",
        "Lkotlin/jvm/functions/Function1;",
        "Ldia;",
        "Lcoe;",
        "Ls1b;",
        "Ld44;",
        "Ldc3;",
        "Lso6;",
        "I",
        "I",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
)

/**
 * Single Settings row composable in 2.6.2 (`Liag;.c`). Renders every row in the stock Settings
 * screen keyed by enum `Lc9g;` (`p0`, where `PHONE`, `EMAIL`, and `EDIT_NAME` are the sensitive
 * account rows) with the display subtitle/value in `p5`.
 * Verified register layout in 2.6.2 `base.apk`: regs=37, locals=23, ins=14 (`p0=v23`, `p5=v28`).
 */
internal object LocketSettingsRowFingerprint : Fingerprint(
    definingClass = "Liag;",
    name = "c",
    parameters = listOf(
        "Lc9g;",
        "I",
        "F",
        "F",
        "Lkotlin/jvm/functions/Function1;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "J",
        "Z",
        "Z",
        "Lso6;",
        "I",
        "I",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
)

/**
 * Top Settings sheet profile header composable lambda in 2.6.2 (`Lgag;.invoke`).
 * Reads `Lxj;->a:Ljava/lang/String;` (user display name) into a 4-bit register (`v1`) to render
 * the large profile title directly below `"profile-avatar"`.
 */
internal object LocketSettingsProfileHeaderFingerprint : Fingerprint(definingClass = "Lgag;", name = "invoke",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"), returnType = "Ljava/lang/Object;")

/**
 * Stock Compose zoom button content lambda in 2.6.2 (`Leb2;.a`).
 * Case 0 renders `[number, "×"]` inside a `Row` (`Lxpd;.a`) using `Ldu;->Y:Loi1;`
 * (`Alignment.Top`), causing `×` to float high next to Arabic-Indic digits (`×١`) in RTL.
 */
internal object LocketZoomLabelRowFingerprint : Fingerprint(definingClass = "Leb2;", name = "a",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

/** Friend directory state; the current friends are the first list (`p5`). */
internal object LocketFriendsStateInitFingerprint : Fingerprint(definingClass = "Llg6;", name = "<init>",
    parameters = listOf("Z", "Lhx3;", "Z", "Z", "Ljava/util/List;", "Ljava/util/List;", "Ljava/util/List;",
        "Ljava/util/List;", "Ljava/util/List;", "Ljava/util/Set;", "Ljava/util/Map;", "Ljava/util/Set;",
        "Ljava/util/Set;", "Lhc6;", "Z"), returnType = "V")

/** Chat inbox state; the rows are the first parameter. */
internal object LocketInboxStateInitFingerprint : Fingerprint(definingClass = "Lb78;", name = "<init>",
    parameters = listOf("Ljava/util/List;", "Ljava/util/List;", "Z", "Lhx3;", "Z", "Lhx3;", "Z", "Z", "Z", "Z",
        "Z", "Z", "Ljava/lang/String;", "Ljava/util/List;", "Lx68;", "Ls58;"), returnType = "V")

// Locket 2.6.2: retake resets the send model before the capture callback discards media.
internal object LocketReviewRetakeFingerprint : Fingerprint(
    definingClass = "Llka;", name = "invoke", parameters = emptyList(), returnType = "Ljava/lang/Object;",
)

// The capture observer drops the previous review on Back and other confirmed capture removals.
internal object LocketReviewRemovedFingerprint : Fingerprint(
    definingClass = "Ltf;", name = "invoke", parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
)

// This coroutine starts a new review when the capture UUID changes, not on recomposition.
internal object LocketReviewCaptureChangedFingerprint : Fingerprint(
    definingClass = "Laa;", name = "invokeSuspend", parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
)

internal object LocketReviewCaptionInitFingerprint : Fingerprint(
    definingClass = "Lr2e;", name = "d", parameters = emptyList(), returnType = "V",
)

internal object LocketReviewSendFingerprint : Fingerprint(
    definingClass = "Lv17;", name = "m", parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
)

// Host composition for the camera and its capture review.
internal object LocketCameraReviewContentFingerprint : Fingerprint(
    definingClass = "Lyt7;", name = "f", returnType = "V",
)

internal object LocketCameraReviewOwnerInitFingerprint : Fingerprint(
    definingClass = "Lq4e;", name = "<init>", parameters = listOf("Lu6;", "Lfae;", "Lwf;", "Lo8;"),
    returnType = "V",
)

/** Picture shown on the review screen: photo, live frame, failed, resolution, default mask. */
internal object LocketReviewImageInitFingerprint : Fingerprint(definingClass = "Lk5d;", name = "<init>",
    parameters = listOf("Landroid/graphics/Bitmap;", "Lw4c;", "Z", "I", "I"), returnType = "V")

/** Send screen state; recipients then the selected ids. */
internal object LocketSendStateInitFingerprint : Fingerprint(definingClass = "La5e;", name = "<init>",
    parameters = listOf("Ljava/util/List;", "Ljava/util/Set;", "Z", "Z", "Z", "Z", "Z", "Z", "Ljava/lang/String;",
        "I", "I", "J", "Ljava/time/LocalDate;", "Li5d;", "Lgpb;", "Z", "Ljava/util/List;", "Ljava/lang/String;",
        "Z", "Ljava/util/List;", "Ljava/lang/String;"), returnType = "V")

/** History screen state; the friend picker's people are `p14`. */
internal object LocketHistoryStateInitFingerprint : Fingerprint(definingClass = "Lqq7;", name = "<init>",
    parameters = listOf("Ljava/util/List;", "Ljava/util/List;", "Ljava/util/Map;", "Z", "Z", "Lcj7;", "Z", "Lhx3;",
        "Lhx3;", "Z", "Z", "Lhx3;", "Ljava/lang/String;", "Ljava/util/List;", "Ljava/lang/String;", "Z", "Z",
        "Ljava/util/Set;", "Lhx3;", "Ljh7;", "Ljava/util/Map;", "Ljava/util/Set;", "Ljava/util/Set;",
        "Ljava/util/Set;", "Ljava/util/Set;", "Ljava/util/Map;", "Ljava/util/Map;", "Z"), returnType = "V")

/** Shared friend row composable: person, flag, trailing, subtitle, subtitle style, modifier, ... */
internal object LocketFriendRowFingerprint : Fingerprint(definingClass = "Li12;", name = "d",
    parameters = listOf("Lgd6;", "Z", "Ldc3;", "Ljava/lang/String;", "Lcpf;", "La5a;", "F", "F", "J", "Z",
        "Ldc3;", "Lso6;", "I", "I"), returnType = "V")

/** Startup outbox recovery lambda; decides which queued uploads are resumed on launch. */
internal object LocketOutboxRecoveryFingerprint : Fingerprint(
    definingClass = "Lwod;", name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"), returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/** Full constructor of the queued upload: (6 strings, J, recipients, selfOnly, sentToAll, ...). */
internal object LocketQueuedUploadInitFingerprint : Fingerprint(definingClass = "Ly3e;", name = "<init>",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;",
        "Ljava/lang/String;", "Ljava/lang/String;", "J", "Ljava/util/List;", "Z", "Z", "Ljava/lang/String;",
        "Ljava/lang/String;", "Lt4e;", "Lt4e;", "Ljava/lang/String;", "Ljava/lang/String;", "Li3e;", "I", "I",
        "Ljava/lang/Long;", "Z", "Lj67;", "Ljava/lang/Long;", "Lhig;", "Ljava/lang/String;", "Lp6a;", "Z",
        "Lre2;", "Lzib;", "Z", "Lz39;", "Ljava/lang/Integer;", "Ln7e;", "Z"), returnType = "V")
