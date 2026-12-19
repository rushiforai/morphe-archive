package io.github.showfor.morphe.telegram.bandwidth

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

object ApplicationLoaderImplFingerprint : Fingerprint(
    definingClass = "Lorg/telegram/messenger/ApplicationLoaderImpl;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    parameters = emptyList(),
)

object ApplicationLoaderFingerprint : Fingerprint(
    definingClass = "Lorg/telegram/messenger/ApplicationLoader;",
    name = "onCreate",
    parameters = emptyList(),
    returnType = "V",
)

/**
 * Root FileLoadOperation class fingerprint — immune to literal reordering in updateParams()
 * and immune to third-party patches modifying updateParams().
 * Matches FileLoadOperation.startDownloadRequest(int) across Telegram 12.10.1, 13.4.6, and future builds.
 */
object FileLoadOperationStartDownloadFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        newInstance("Lorg/telegram/tgnet/TLRPC\$TL_upload_getFile;"),
    ),
)

/**
 * Matches FileLoadOperation.updateParams() inside the resolved FileLoadOperation class.
 * Uses only the single invariant DEFAULT_MAX_FILE_SIZE (2097152000L = 2000 * 1024 * 1024)
 * so branch/literal ordering differences between 12.10.1 (512K before 128K) and 13.4.6 (128K before 512K) never break matching.
 */
object FileLoadOperationUpdateParamsFingerprint : Fingerprint(
    classFingerprint = FileLoadOperationStartDownloadFingerprint,
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        literal(2097152000L),
    ),
)

/**
 * Matches FileLoadOperation.processRequestResult(RequestInfo, TLRPC.TL_error).
 */
object FileLoadOperationProcessResultFingerprint : Fingerprint(
    classFingerprint = FileLoadOperationStartDownloadFingerprint,
    returnType = "Z",
    parameters = listOf("L", "Lorg/telegram/tgnet/TLRPC\$TL_error;"),
    filters = listOf(
        methodCall(
            definingClass = "Lorg/telegram/tgnet/NativeByteBuffer;",
            name = "limit",
        ),
    ),
)

/**
 * Fallback if R8 reorders processRequestResult parameters to (TL_error, RequestInfo).
 */
object FileLoadOperationProcessResultSwappedFingerprint : Fingerprint(
    classFingerprint = FileLoadOperationStartDownloadFingerprint,
    returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$TL_error;", "L"),
    filters = listOf(
        methodCall(
            definingClass = "Lorg/telegram/tgnet/NativeByteBuffer;",
            name = "limit",
        ),
    ),
)

/**
 * Matches FileStreamLoadOperation.open(DataSpec) via its invariant FileLog prefix.
 */
object FileStreamOpenFingerprint : Fingerprint(
    name = "open",
    returnType = "J",
    filters = listOf(
        string("FileStreamLoadOperation "),
    ),
)

object FileStreamReadFingerprint : Fingerprint(
    classFingerprint = FileStreamOpenFingerprint,
    name = "read",
    parameters = listOf("[B", "I", "I"),
    returnType = "I",
)

object FileStreamCloseFingerprint : Fingerprint(
    classFingerprint = FileStreamOpenFingerprint,
    name = "close",
    parameters = emptyList(),
    returnType = "V",
)

/**
 * Matches Media3 DefaultLoadControl.shouldContinueLoading(Parameters) in Telegram 13+.
 */
object DefaultLoadControlMedia3Fingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("L"),
    filters = listOf(
        literal(500000L),
        string("DefaultLoadControl"),
    ),
)

/**
 * Matches ExoPlayer2 DefaultLoadControl.shouldContinueLoading(long, long, float) in Telegram 12.10.1.
 */
object DefaultLoadControlExo2Fingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("J", "J", "F"),
    filters = listOf(
        literal(500000L),
        string("DefaultLoadControl"),
    ),
)

/**
 * Unobfuscated DataSettingsActivity.createView(Context) -> View.
 */
object DataSettingsCreateViewFingerprint : Fingerprint(
    definingClass = "Lorg/telegram/ui/DataSettingsActivity;",
    name = "createView",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "Landroid/view/View;",
)

/**
 * PhotoViewer.updatePlayerState(boolean playWhenReady, int playbackState) — original source & Telegram 12.10.1 order.
 */
object PhotoViewerUpdatePlayerStateZIFingerprint : Fingerprint(
    definingClass = "Lorg/telegram/ui/PhotoViewer;",
    returnType = "V",
    parameters = listOf("Z", "I"),
    filters = listOf(
        methodCall(name = "setKeepScreenOn"),
        literal(128),
    ),
)

/**
 * PhotoViewer.updatePlayerState(int playbackState, boolean playWhenReady) — R8-reordered in Telegram 13.4.6.
 */
object PhotoViewerUpdatePlayerStateIZFingerprint : Fingerprint(
    definingClass = "Lorg/telegram/ui/PhotoViewer;",
    returnType = "V",
    parameters = listOf("I", "Z"),
    filters = listOf(
        methodCall(name = "setKeepScreenOn"),
        literal(128),
    ),
)
