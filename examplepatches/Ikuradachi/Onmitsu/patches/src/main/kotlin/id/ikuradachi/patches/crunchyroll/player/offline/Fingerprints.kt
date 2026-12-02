package id.ikuradachi.patches.crunchyroll.player.offline

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.checkCast
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

object PlaybackExceptionHandlerOnPlayerErrorFingerprint : Fingerprint(
    name = "onPlayerError",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(
        methodCall(
            definingClass = "Ljava/lang/System;",
            name = "currentTimeMillis",
            parameters = emptyList(),
            returnType = "J",
        ),
        opcode(Opcode.CMP_LONG),
        opcode(Opcode.IF_GEZ, InstructionLocation.MatchAfterImmediately()),
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            type = "Ljava/lang/Long;",
            location = InstructionLocation.MatchAfterImmediately(),
        ),
        opcode(Opcode.IF_NEZ, InstructionLocation.MatchAfterImmediately()),
        literal(0x3a98L, location = InstructionLocation.MatchAfterImmediately()),
    ),
)

object PlayerEventListenerOnPlayWhenReadyChangedFingerprint : Fingerprint(
    name = "onPlayWhenReadyChanged",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Z", "I"),
    filters = listOf(
        string("\$this\$set"),
        methodCall(name = "isPlaying", returnType = "Z"),
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = "Landroidx/media3/ui/PlayerView;"),
        methodCall(
            definingClass = "Landroid/view/View;",
            name = "setKeepScreenOn",
            parameters = listOf("Z"),
            returnType = "V",
        ),
    ),
)

fun createBasePlayerIsPlayingFingerprint(basePlayerClass: String) = Fingerprint(
    definingClass = basePlayerClass,
    name = "isPlaying",
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        methodCall(returnType = "I"),
        opcode(Opcode.MOVE_RESULT, InstructionLocation.MatchAfterImmediately()),
        literal(3, location = InstructionLocation.MatchAfterImmediately()),
        opcode(Opcode.IF_NE, InstructionLocation.MatchAfterImmediately()),
        methodCall(returnType = "Z", location = InstructionLocation.MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT, InstructionLocation.MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, InstructionLocation.MatchAfterImmediately()),
        methodCall(returnType = "I", location = InstructionLocation.MatchAfterImmediately()),
    ),
)

object PlaybackStateCompanionMapFingerprint : Fingerprint(
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "Companion"),
        methodCall(
            definingClass = "Ljava/lang/Object;",
            name = "getClass",
            parameters = emptyList(),
            returnType = "Ljava/lang/Class;",
            location = InstructionLocation.MatchAfterImmediately(),
        ),
        methodCall(
            parameters = listOf("I"),
            location = InstructionLocation.MatchAfterImmediately(),
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, InstructionLocation.MatchAfterImmediately()),
    ),
)

fun createPlaybackStatePlayerFieldFingerprint(playerClass: String) = Fingerprint(
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = playerClass),
    ),
)

fun createPlaybackStateComparisonFingerprint(
    playbackStateClass: String,
    enumFieldName: String,
    maxDistance: Int,
) = Fingerprint(
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = playbackStateClass,
            name = enumFieldName,
            type = playbackStateClass,
        ),
        opcode(Opcode.IF_NE, InstructionLocation.MatchAfterWithin(maxDistance)),
    ),
)

object CellularControllerConstructorFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    filters = listOf(
        string("coroutineScope"),
        string("networkUtil"),
        string("playerSettingsStorage"),
    ),
)

fun createCellularControllerCanStreamFingerprint(definingClass: String) = Fingerprint(
    definingClass = definingClass,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        methodCall(returnType = "Z"),
        opcode(Opcode.MOVE_RESULT, InstructionLocation.MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, InstructionLocation.MatchAfterImmediately()),
        methodCall(returnType = "Z"),
        opcode(Opcode.MOVE_RESULT, InstructionLocation.MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, InstructionLocation.MatchAfterImmediately()),
    ),
)

fun createCellularControllerPlayerFieldFingerprint(
    cellularControllerClass: String,
    playerImplClass: String,
) = Fingerprint(
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IPUT_OBJECT,
            definingClass = cellularControllerClass,
            type = playerImplClass,
        ),
    ),
)

object PlayerImplConstructorFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    filters = listOf(
        string("castStateProvider"),
        string("playerConfiguration"),
        string("playerLoggerFactory"),
        string("doNotSellVerificationProvider"),
    ),
)

fun createPlayerImplGetStateFingerprint(playerImplClass: String) = Fingerprint(
    definingClass = playerImplClass,
    name = "getState",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        opcode(Opcode.IGET_OBJECT),
        opcode(Opcode.RETURN_OBJECT, InstructionLocation.MatchAfterImmediately()),
    ),
)

fun createStateFlowGetValueFingerprint(
    stateFlowType: String,
    videoPlayerStateClass: String,
) = Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = stateFlowType,
            name = "getValue",
            parameters = emptyList(),
            returnType = "Ljava/lang/Object;",
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, InstructionLocation.MatchAfterImmediately()),
        checkCast(videoPlayerStateClass, InstructionLocation.MatchAfterWithin(2)),
    ),
)

object VideoMetaContentPlaybackSourceFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        string("VideoMetaContent(id="),
        string(", playbackSource="),
        fieldAccess(opcode = Opcode.IGET_OBJECT, location = InstructionLocation.MatchAfterWithin(8)),
        methodCall(
            definingClass = "Ljava/lang/StringBuilder;",
            name = "append",
            parameters = listOf("Ljava/lang/Object;"),
            returnType = "Ljava/lang/StringBuilder;",
            location = InstructionLocation.MatchAfterImmediately(),
        ),
    ),
)

fun createPlaybackSourceClinitFingerprint(sourceEnumClass: String) = Fingerprint(
    definingClass = sourceEnumClass,
    name = "<clinit>",
    returnType = "V",
    filters = listOf(
        string("LOCAL"),
        fieldAccess(
            opcode = Opcode.SPUT_OBJECT,
            definingClass = sourceEnumClass,
            name = "LOCAL",
            type = sourceEnumClass,
        ),
    ),
)

fun createVideoPlayerStateMetadataFingerprint(videoMetaContentClass: String) = Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        string("VideoPlayerState(isPlaying="),
        string(", contentMetadata="),
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            type = videoMetaContentClass,
            location = InstructionLocation.MatchAfterWithin(4),
        ),
    ),
)
