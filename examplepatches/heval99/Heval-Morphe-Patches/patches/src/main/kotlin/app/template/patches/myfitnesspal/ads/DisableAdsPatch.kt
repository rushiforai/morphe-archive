package app.template.patches.myfitnesspal.ads

import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.shared.Constants.COMPATIBILITY_MYFITNESSPAL
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val HELPER_NAME = "morpheHasFeature"

@Suppress("unused")
val disableAdsPatch = bytecodePatch(
    name = "Disable ads",
    description = "Removes ads.",
) {
    compatibleWith(COMPATIBILITY_MYFITNESSPAL)

    execute {
        // 1. Every ad decision asks the app whether the Ad-free feature is entitled. The check is a
        // two-register method (no free register for an inline test), so its body moves into a static
        // helper that answers true for Feature.AdFree and otherwise runs the stock lookup unchanged.
        // Every other feature is answered as before, so premium features, upsells and the entitlement
        // parsers are not touched; the server-side state stays as it is.
        val check = FeatureEntitledFingerprint.method
        val checkClass = FeatureEntitledFingerprint.classDef
        if (checkClass.methods.any { it.name == HELPER_NAME }) {
            throw PatchException("Disable ads: ${checkClass.type} already has $HELPER_NAME (applied twice?)")
        }

        val lookup = check.implementation!!.instructions
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            .singleOrNull { it.returnType == ENTITLEMENT && it.parameterTypes == listOf(FEATURE) }
            ?: throw PatchException("Disable ads: the entitlement lookup call was not found in ${check.name}")

        val helper = ImmutableMethod(
            checkClass.type,
            HELPER_NAME,
            listOf(
                ImmutableMethodParameter(checkClass.type, null, null),
                ImmutableMethodParameter(FEATURE, null, null),
            ),
            "Z",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(4),
        ).toMutable().apply {
            addInstructionsWithLabelsChecked(
                0,
                """
                    sget-object v0, $FEATURE->AdFree:$FEATURE
                    if-ne p1, v0, :stock
                    const/4 v0, 0x1
                    return v0
                    :stock
                    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;
                    invoke-virtual {p0, p1}, ${lookup.definingClass}->${lookup.name}(${FEATURE})${ENTITLEMENT}
                    move-result-object v0
                    sget-object v1, $ENTITLEMENT->Entitled:$ENTITLEMENT
                    if-ne v0, v1, :no
                    const/4 v0, 0x1
                    return v0
                    :no
                    const/4 v0, 0x0
                    return v0
                """.trimIndent(),
            )
        }
        checkClass.methods.add(helper)

        check.removeInstructions(0, check.implementation!!.instructions.count())
        check.addInstructionsChecked(
            0,
            """
                invoke-static {p0, p1}, ${checkClass.type}->$HELPER_NAME(${checkClass.type}${FEATURE})Z
                move-result p0
                return p0
            """.trimIndent(),
        )

        // 2. The ad-free state the banner gate collects is a Boolean flow mapped from the server's
        // feature map without the check above (`map[AdFree]?.entitlement == Entitled`). The "not
        // entitled" constant of that mapping becomes true, so the MfpActivity banner gate, the ad view
        // models and the food editor banner read as ad-free too.
        val emit = AdFreeFlowEmitFingerprint.method
        val insns = emit.implementation!!.instructions.toList()
        fun fieldName(i: Int) = ((insns[i] as? ReferenceInstruction)?.reference as? FieldReference)?.name
        val adFree = insns.indices.filter { insns[it].opcode == Opcode.SGET_OBJECT && fieldName(it) == "AdFree" }
        if (adFree.size != 1) throw PatchException("Disable ads: expected one Feature.AdFree read in the ad-free flow, found ${adFree.size}")
        val window = adFree.single() until minOf(insns.size, adFree.single() + 14)
        val entitled = window.firstOrNull { insns[it].opcode == Opcode.SGET_OBJECT && fieldName(it) == "Entitled" }
            ?: throw PatchException("Disable ads: Entitlement.Entitled not read after Feature.AdFree")
        val valueOf = (entitled + 1 until minOf(insns.size, entitled + 8)).firstOrNull {
            val ref = (insns[it] as? ReferenceInstruction)?.reference as? MethodReference
            insns[it].opcode == Opcode.INVOKE_STATIC && ref?.definingClass == "Ljava/lang/Boolean;" && ref.name == "valueOf"
        } ?: throw PatchException("Disable ads: Boolean.valueOf not found after the AdFree comparison")
        val falseConst = insns[valueOf - 1]
        val falseRegister = (falseConst as? OneRegisterInstruction)?.registerA
        if (falseConst.opcode != Opcode.CONST_4 || (falseConst as NarrowLiteralInstruction).narrowLiteral != 0 ||
            falseRegister == null || falseRegister > 15
        ) {
            throw PatchException("Disable ads: expected const/4 vN, 0x0 before Boolean.valueOf, found ${falseConst.opcode}")
        }
        emit.replaceInstruction(valueOf - 1, "const/4 v$falseRegister, 0x1")
    }
}
