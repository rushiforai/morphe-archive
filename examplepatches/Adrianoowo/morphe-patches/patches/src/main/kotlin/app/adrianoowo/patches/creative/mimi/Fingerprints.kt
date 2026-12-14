package app.adrianoowo.patches.creative.mimi

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal val MimiFragmentOnViewCreatedFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
    strings = listOf("null cannot be cast to non-null type com.creative.apps.creative.mimi.MimiProcessingManager"),
    filters = listOf(
        methodCall(
            definingClass = "Lqg/a8;",
            name = "e",
            returnType = "Z",
        ),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
    ),
    custom = { _, classDef ->
        classDef.type == "Lcom/creative/apps/creative/ui/device/module/mimi/MimiFragment;"
    },
)

internal val MimiSetEnabledFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf("Z"),
    strings = listOf("[dbg_Mimi] setEnabled> creative user account is logout"),
    filters = listOf(
        methodCall(
            definingClass = "Lqg/a8;",
            name = "f",
            returnType = "Z",
        ),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        opcode(Opcode.IF_NEZ, MatchAfterImmediately()),
    ),
)

internal val MimiSetIntensityFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/Double;"),
    strings = listOf("[dbg_Mimi] setIntensity> creative user account is logout"),
    filters = listOf(
        methodCall(
            definingClass = "Lqg/a8;",
            name = "f",
            returnType = "Z",
        ),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        opcode(Opcode.IF_NEZ),
    ),
)

internal val MimiPresetApplicatorFingerprint = Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf(
        "[dbg_Mimi] setClearPreset> creative user account is logout",
        "[dbg_Mimi] setPreset> creative user account is logout",
    ),
)
