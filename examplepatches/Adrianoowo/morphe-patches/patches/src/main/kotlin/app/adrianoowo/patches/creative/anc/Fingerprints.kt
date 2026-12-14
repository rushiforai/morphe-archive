package app.adrianoowo.patches.creative.anc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal val EarDetectionInfoInitFingerprint = Fingerprint(
    classFingerprint = Fingerprint(
        name = "toString",
        strings = listOf("EarDetectionInfo(isOn=", ", state="),
    ),
    name = "<init>",
    parameters = listOf("Z", "I"),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IPUT,
            definingClass = "this",
            type = "I",
        ),
    ),
)

internal val NoiseControlObserverFingerprint = Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf("coverAmbientControls"),
    filters = listOf(
        string("coverAmbientControls"),
        methodCall(name = "popBackStack"),
    ),
)

internal val DashboardEarDetectionCardFingerprint = Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf("\$this\$to"),
    filters = listOf(
        string("\$this\$to"),
        fieldAccess(
            opcode = Opcode.IGET_BOOLEAN,
            definingClass = "this",
            type = "Z",
        ),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
        fieldAccess(
            opcode = Opcode.IGET_BOOLEAN,
            definingClass = "this",
            type = "Z",
        ),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
        opcode(Opcode.CONST_4, MatchAfterImmediately()),
        opcode(Opcode.GOTO, MatchAfterImmediately()),
        opcode(Opcode.CONST_4, MatchAfterImmediately()),
        fieldAccess(
            opcode = Opcode.IPUT_BOOLEAN,
            type = "Z",
        ),
    ),
)

internal val DashboardNoiseControlTileUpdateFingerprint = Fingerprint(
    definingClass = "Lcom/creative/apps/creative/ui/device/dashboard/DashboardFragment;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf(
        "Lcom/creative/apps/creative/ui/device/dashboard/DashboardFragment;",
        "L",
        "L",
        "I",
    ),
    filters = listOf(
        methodCall(
            definingClass = "Lpi/h;",
            name = "W",
            returnType = "Z",
        ),
        fieldAccess(
            opcode = Opcode.IGET_BOOLEAN,
            type = "Z",
        ),
        fieldAccess(
            opcode = Opcode.IGET_BOOLEAN,
            type = "Z",
        ),
        opcode(Opcode.CONST_4),
        fieldAccess(
            opcode = Opcode.IPUT_BOOLEAN,
            type = "Z",
        ),
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            name = "MegapodsP2",
        ),
    ),
)

internal val DashboardAirohaObserverFingerprint = Fingerprint(
    definingClass = "Lcom/creative/apps/creative/ui/device/dashboard/DashboardFragment;",
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            name = "MegapodsP1",
        ),
        methodCall(
            definingClass = "Lpi/h;",
            name = "W",
            returnType = "Z",
        ),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
        fieldAccess(
            opcode = Opcode.IGET_BOOLEAN,
            type = "Z",
        ),
    ),
)

internal val NoiseControlSeekBarStopFingerprint = Fingerprint(
    classFingerprint = Fingerprint(
        name = "onProgressChanged",
        parameters = listOf("Landroid/widget/SeekBar;", "I", "Z"),
        filters = listOf(
            fieldAccess(
                opcode = Opcode.SGET_OBJECT,
                name = "MegapodsP2",
            ),
            fieldAccess(
                opcode = Opcode.SGET_OBJECT,
                name = "ADAPTIVE_ANC",
            ),
        ),
    ),
    name = "onStopTrackingTouch",
    parameters = listOf("Landroid/widget/SeekBar;"),
    returnType = "V",
)
