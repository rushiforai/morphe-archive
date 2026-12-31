package app.template.patches.pixelcamera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import com.android.tools.smali.dexlib2.AccessFlags

internal object CameraAppOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/camera/app/CameraApp;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf()
)

internal object CameraSettingsFragmentCreateFingerprint : Fingerprint(
    definingClass = "Lndi;",
    name = "aq",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        literal(0x7f160008L) // xml/camera_gm3_preferences
    )
)

internal object MediaSaverSaveStreamFingerprint : Fingerprint(
    definingClass = "Lrfa;",
    name = "g",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "J",
    parameters = listOf(
        "Ljava/io/InputStream;",
        "Lcom/google/android/libraries/camera/exif/ExifInterface;",
        "Lrci;"
    )
)

internal object MediaSaverSaveBytesWithExifFingerprint : Fingerprint(
    definingClass = "Lrfa;",
    name = "j",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "J",
    parameters = listOf(
        "[B",
        "Lcom/google/android/libraries/camera/exif/ExifInterface;",
        "Lrci;"
    )
)

internal object HdrPlusJpegWriteFingerprint : Fingerprint(
    definingClass = "Lmym;",
    name = "b",
    returnType = "V",
    parameters = listOf(
        "Ltsw;",
        "Ltsw;",
        "Z",
        "Ljava/lang/String;",
        "Ljava/io/OutputStream;"
    )
)

internal object MotionPhotoJpegWriteFingerprint : Fingerprint(
    definingClass = "Lkjj;",
    name = "b",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;")
)

internal object MetadataApplierProcessFingerprint : Fingerprint(
    definingClass = "Lkia;",
    name = "a",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Ljava/io/InputStream;",
    parameters = listOf("[B", "J", "Lkhz;")
)

internal object PortraitSegmenterInitFingerprint : Fingerprint(
    definingClass = "Lmkg;",
    name = "b",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(),
    strings = listOf("PortraitSegmenterManager#nativeInitialization")
)

internal object PhotosReviewLaunchFingerprint : Fingerprint(
    definingClass = "Liho;",
    name = "b",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Lj$/util/Optional;")
)
