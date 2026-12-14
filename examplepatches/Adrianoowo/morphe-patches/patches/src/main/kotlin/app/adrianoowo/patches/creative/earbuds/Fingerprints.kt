package app.adrianoowo.patches.creative.earbuds

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal val DashboardSxfiClickFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf("L"),
    strings = listOf(
        "onSxfiClicked> both earbud needed for SXFI to be enabled",
        "bothEarbudsRequiredDialog",
    ),
    filters = listOf(
        methodCall(
            definingClass = "Lly/l;",
            name = "b",
            returnType = "Z",
        ),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
        string("onSxfiClicked> both earbud needed for SXFI to be enabled"),
    ),
)

internal val SxfiDetailsBothEarbudsFingerprint = Fingerprint(
    definingClass = "Lcom/creative/apps/creative/ui/device/module/sxfi/SXFIDetailsFragment;",
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, type = "Z"),
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, type = "Z"),
    ),
)

internal val AirohaEqMenuFingerprint = Fingerprint(
    definingClass = "Lcom/creative/apps/creative/ui/device/module/equalizer/airohaeq/AirohaEqFragment;",
    name = "onCreateOptionsMenu",
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = "Lpi/h;",
            name = "W",
            returnType = "Z",
        ),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        opcode(Opcode.CONST_4, MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
    ),
)

internal val AirohaEqObserverFingerprint = Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf("[dbg_EQ] IS_TWS_CONNECTED != true"),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, type = "Z"),
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, type = "Z"),
        methodCall(name = "setEnabled"),
        string("[dbg_EQ] IS_TWS_CONNECTED != true"),
    ),
)

internal val AirohaEqPresetsObserverFingerprint = Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf("coverDisabled", "eqPresetModel"),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, type = "Z"),
        methodCall(name = "setEnabled"),
        string("coverDisabled"),
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, type = "Z"),
    ),
)

internal val AirohaEqPresetsDeviceCapFingerprint = Fingerprint(
    definingClass = "Lcom/creative/apps/creative/ui/device/module/equalizer/airohaeq/AirohaEqPresetsFragment;",
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(
        methodCall(
            definingClass = "Lpi/h;",
            name = "W",
            returnType = "Z",
        ),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, type = "Z"),
    ),
)

internal val DashboardDeviceCapObserverFingerprint = Fingerprint(
    definingClass = "Lcom/creative/apps/creative/ui/device/dashboard/DashboardFragment;",
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(
        methodCall(
            definingClass = "Lpi/h;",
            name = "W",
            returnType = "Z",
        ),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, type = "Z"),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, type = "Z"),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
        opcode(Opcode.GOTO, MatchAfterImmediately()),
        opcode(Opcode.CONST_4, MatchAfterImmediately()),
        opcode(Opcode.GOTO, MatchAfterImmediately()),
        opcode(Opcode.CONST_4, MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IPUT_BOOLEAN, type = "Z"),
    ),
)
