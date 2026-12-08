package app.morphe.patches.vtmgo

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val videoQualityPatch = patch(
    name = "Force max quality & resolution selector",
    description = "Forces the highest available bitrate/resolution or lets you pick a manual " +
            "resolution cap (Auto, Force Max, 1080p, 720p, 480p, 360p) from the player or settings."
) {
    compatibleWith(Constants.COMPATIBILITY_VTM_GO)
    dependsOn(vtmGoSettingsPatch)

    execute {
        // Register active ExoPlayerPlayer so live quality changes trigger updateTrackSelection()
        ExoPlayerPlayerActualPlayFingerprint.method.addInstruction(
            0,
            "invoke-static {p0}, $VTMGO_EXTENSION_PLAYER->onExoPlayerPlay(Ljava/lang/Object;)V"
        )

        val setupMethod = ExoPlayerPlayerSetupTrackSelectorParametersFingerprint.method
        val updateMethod = ExoPlayerPlayerUpdateTrackSelectionFingerprint.method
        val paramsType = setupMethod.returnType

        // Discover the R8-obfuscated field names on TrackSelectionParameters.Builder directly
        // from updateTrackSelection(), which sets maxVideoWidth (I), maxVideoHeight (I), and
        // forceHighestSupportedBitrate (Z) in sequence.
        val updateIns = updateMethod.implementation?.instructions?.toList()
            ?: throw PatchException("updateTrackSelection has no implementation")
        val intIputs = mutableListOf<String>()
        var forceMaxField: String? = null
        for (ins in updateIns) {
            if (ins is ReferenceInstruction) {
                val fieldRef = ins.reference as? FieldReference ?: continue
                if (ins.opcode == Opcode.IPUT && fieldRef.type == "I" && intIputs.size < 2) {
                    if (!intIputs.contains(fieldRef.name)) intIputs.add(fieldRef.name)
                } else if (ins.opcode == Opcode.IPUT_BOOLEAN && fieldRef.type == "Z" && intIputs.size == 2 && forceMaxField == null) {
                    forceMaxField = fieldRef.name
                }
            }
        }
        if (intIputs.size < 2 || forceMaxField == null) {
            throw PatchException(
                "Could not resolve track builder fields in updateTrackSelection " +
                    "(intFields=$intIputs, forceMax=$forceMaxField)"
            )
        }
        val maxWidthField = intIputs[0]
        val maxHeightField = intIputs[1]

        // Hook both setupTrackSelectorParameters() and updateTrackSelection() right before
        // Parameters.<init>(Builder) is called (zero scratch registers clobbered), and store
        // the discovered field names at method entry where v0 is dead.
        hookTrackParametersBuilder(setupMethod, paramsType, maxWidthField, maxHeightField, forceMaxField)
        hookTrackParametersBuilder(updateMethod, paramsType, maxWidthField, maxHeightField, forceMaxField)
    }
}

private fun hookTrackParametersBuilder(
    method: MutableMethod,
    paramsType: String,
    maxWidthField: String,
    maxHeightField: String,
    forceMaxField: String
) {
    val instructions = method.implementation?.instructions?.toList()
        ?: throw PatchException("${method.name} has no implementation")
    val initIdx = instructions.indexOfFirst {
        it is ReferenceInstruction && run {
            val ref = it.reference as? MethodReference ?: return@run false
            ref.name == "<init>" &&
                ref.definingClass == paramsType &&
                ref.parameterTypes.size == 1
        }
    }
    if (initIdx == -1) {
        throw PatchException("$paramsType.<init>(Builder) not found in ${method.name}")
    }
    val invoke = instructions[initIdx] as? FiveRegisterInstruction
        ?: throw PatchException("Unexpected invoke format in ${method.name}")
    val builderReg = invoke.registerD

    // Insert the single-register call first (before prepending at index 0 shifts indices)
    method.addInstruction(
        initIdx,
        "invoke-static {v$builderReg}, $VTMGO_EXTENSION_PLAYER->applyQualityToTrackBuilder(Ljava/lang/Object;)V"
    )

    // Store discovered R8 field names at entry where v0 is dead
    method.addInstructions(
        0,
        """
            const-string v0, "$maxWidthField"
            sput-object v0, $VTMGO_EXTENSION_PLAYER->trackMaxWidthField:Ljava/lang/String;
            const-string v0, "$maxHeightField"
            sput-object v0, $VTMGO_EXTENSION_PLAYER->trackMaxHeightField:Ljava/lang/String;
            const-string v0, "$forceMaxField"
            sput-object v0, $VTMGO_EXTENSION_PLAYER->trackForceMaxBitrateField:Ljava/lang/String;
        """
    )
}
