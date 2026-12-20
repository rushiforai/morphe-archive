package app.ayufa.patches.twitch.ads

import app.ayufa.patches.twitch.settings.twitchSettingsPatch
import app.ayufa.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import app.ayufa.patches.twitch.shared.TWITCH_AD_BLOCKER
import app.ayufa.util.localRegisterCount
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

@Suppress("unused")
val blockDisplayAdsPatch = bytecodePatch(
    name = "Block display & tracker ads",
    description = "Blocks display, feed, audio, and tracker ad requests by wrapping native ad API services and filtering React Native ad/tracker hosts.",
    default = true,
) {
    category("Twitch")
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch)

    execute {
        // 1. Wrap native Retrofit AdEdgeApi services
        val creators = AdEdgeApiCreatorFingerprint.matchAllOrNull().orEmpty()
        if (creators.isEmpty()) {
            throw PatchException("Twitch: no AdEdgeApi creators found")
        }
        creators.forEach { match ->
            val method = match.method
            val instructions = method.implementation!!.instructions.toList()
            val casts = instructions.indices.filter { index ->
                val type = ((instructions[index] as? ReferenceInstruction)?.reference as? TypeReference)?.type
                index >= 3 &&
                    type == AD_EDGE_API &&
                    instructions[index].opcode == Opcode.CHECK_CAST &&
                    instructions[index - 1].opcode == Opcode.MOVE_RESULT_OBJECT &&
                    instructions[index - 3].opcode == Opcode.CONST_CLASS &&
                    ((instructions[index - 3] as ReferenceInstruction).reference as TypeReference).type == AD_EDGE_API &&
                    ((instructions[index - 2] as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.parameterTypes.map { t -> t.toString() } == listOf("Ljava/lang/Class;") &&
                            it.returnType == "Ljava/lang/Object;"
                    } == true
            }
            val castIndex = casts.singleOrNull()
                ?: throw PatchException("Twitch: AdEdgeApi creation changed in ${method.definingClass}")
            val reg = (instructions[castIndex - 1] as OneRegisterInstruction).registerA
            method.addInstructions(
                castIndex,
                """
                    invoke-static/range { v$reg .. v$reg }, $TWITCH_AD_BLOCKER->wrapAdEdge(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$reg
                """,
            )
        }

        // 2. Block React Native ad & tracker hosts
        RnNetworkRequestFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p2 .. p2 }, $TWITCH_AD_BLOCKER->rnRequestUrl(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p2
            """,
        )
    }
}

@Suppress("unused")
val blockClientAdsPatch = bytecodePatch(
    name = "Decline client-side ads",
    description = "Declines native client-side ad eligibility requests so Twitch does not request or insert client-side video ads.",
    default = true,
) {
    category("Twitch")
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch)

    execute {
        // Decline native client ad eligibility when enabled
        val eligibility = ClientAdEligibilityFingerprint.method
        val instructions = eligibility.implementation!!.instructions.toList()
        val start = instructions.withIndex().filter { (_, instruction) ->
            instruction.opcode == Opcode.IGET_OBJECT &&
                ((instruction as? ReferenceInstruction)?.reference as? FieldReference)?.type ==
                "Landroid/content/SharedPreferences;"
        }.singleOrNull()?.index ?: throw PatchException("Twitch: no unique ad preferences read")

        if (start < 2 || instructions[start - 1].opcode != Opcode.CHECK_CAST || instructions[start - 2].opcode != Opcode.CHECK_CAST) {
            throw PatchException("Twitch: ad eligibility synthetic branch changed")
        }

        val emitter = eligibility.parameterTypes.single().toString()
        val onSuccess = instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            .filter {
                it.definingClass == emitter &&
                    it.returnType == "V" &&
                    it.parameterTypes.map { type -> type.toString() } == listOf("Ljava/lang/Object;")
            }
            .distinct()
            .singleOrNull() ?: throw PatchException("Twitch: ad eligibility emitter changed")

        val lowLocals = minOf(eligibility.localRegisterCount, 16)
        if (lowLocals < 3) {
            throw PatchException("Twitch: ad eligibility has too few low locals")
        }
        val iget = instructions[start] as? com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
            ?: throw PatchException("Twitch: unexpected ad preferences instruction")
        val dstReg = iget.registerA
        val objReg = iget.registerB
        val check1Reg = (instructions[start - 1] as? OneRegisterInstruction)?.registerA ?: -1
        val check2Reg = (instructions[start - 2] as? OneRegisterInstruction)?.registerA ?: -1
        val flag = when {
            dstReg < 16 && dstReg != objReg -> dstReg
            else -> (0 until lowLocals).firstOrNull { it != objReg && it != check1Reg && it != check2Reg }
                ?: throw PatchException("Twitch: no free register for client ad flag")
        }
        val others = (0 until lowLocals).filter { it != flag }.take(2)
        val value = others[0]
        val emitterCopy = others[1]

        eligibility.addInstructionsWithLabels(
            start,
            """
                invoke-static {}, $TWITCH_AD_BLOCKER->shouldBlockClientAds()Z
                move-result v$flag
                if-eqz v$flag, :ayufa_client_ads_off
                sget-object v$flag, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                new-instance v$value, Ltv/twitch/android/util/Optional;
                invoke-direct { v$value, v$flag }, Ltv/twitch/android/util/Optional;-><init>(Ljava/lang/Object;)V
                move-object/from16 v$emitterCopy, p1
                invoke-virtual { v$emitterCopy, v$value }, $onSuccess
                return-void
            """,
            ExternalLabel("ayufa_client_ads_off", eligibility.getInstruction(start)),
        )
    }
}
