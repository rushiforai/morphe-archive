/*
 * Copyright (C) 2026 AbShaheen184
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.monet.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.BuilderTryBlock
import com.android.tools.smali.dexlib2.builder.Label
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderPackedSwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private const val CERT_HASH = "4bec386a6baae56f0694d3be54f67e0625b973109e0dbb947df2a5d0254975e0"

private val AUTHENTICITY_REPLACEMENT_OPCODES = listOf(
    Opcode.CONST_4,
    Opcode.INVOKE_STATIC,
    Opcode.MOVE_RESULT_OBJECT,
    Opcode.RETURN_OBJECT,
)

private fun labelIndex(label: Label): Int = label.location.index

private fun MutableMethodImplementation.mutableTryBlocks(): MutableList<BuilderTryBlock> {
    val field = MutableMethodImplementation::class.java.getDeclaredField("tryBlocks")
    field.isAccessible = true
    @Suppress("UNCHECKED_CAST")
    return field.get(this) as MutableList<BuilderTryBlock>
}

private fun isDurationWrite(instruction: Instruction, classType: String): Boolean {
    if (instruction.opcode != Opcode.IPUT_WIDE) return false
    val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference ?: return false
    return field.definingClass == classType && field.name == "V" && field.type == "J"
}

private fun validateSurgicalRegion(
    impl: MutableMethodImplementation,
    interior: IntRange,
    payload: BuilderPackedSwitchPayload,
) {
    val interiorIndices = interior.toSet()

    // No branch from outside the region may target an instruction/label inside it.
    impl.instructions.forEachIndexed { index, instruction ->
        if (index in interiorIndices) return@forEachIndexed
        if (instruction is BuilderOffsetInstruction) {
            check(labelIndex(instruction.target) !in interiorIndices) {
                "Monet 1.1.10 authenticity region is entered from outside at instruction $index"
            }
        }
    }

    // Switch cases other than the patched k=0 case must not point into the region.
    payload.switchElements.forEach { element ->
        check(labelIndex(element.target) !in interiorIndices) {
            "Monet 1.1.10 packed-switch case ${element.key} targets the authenticity region interior"
        }
    }

    // A try block may be fully inside the region (removed with it) or fully outside.
    impl.getTryBlocks().forEach { block ->
        val labelIndices = listOf(
            labelIndex(block.start),
            labelIndex(block.end),
        ) + block.exceptionHandlers.map { labelIndex(it.handler) }
        val inside = labelIndices.count { it in interiorIndices }
        check(inside == 0 || inside == labelIndices.size) {
            "Monet 1.1.10 authenticity region straddles a try/catch block"
        }
    }
}

/**
 * Replace only the interior of Monet 1.1.10's k=0 case (`:pswitch_5` up to the
 * packed-switch payload) with `return Boolean.TRUE`.
 *
 * The packed-switch has six cases; cases such as k=3/k=4 return billing or
 * collection objects, so replacing the whole method body crashes callers with
 * a ClassCastException. Keeping the boundary labels preserves the switch table
 * and all other cases, and the contained `.catchall` try block is dropped with
 * the instructions it protected.
 */
private fun patchAuthenticitySurgical(method: MutableMethod) {
    val impl = method.implementation
        ?: error("Monet 1.1.10 authenticity method has no mutable implementation")
    val instructions = impl.instructions

    val packedSwitch = instructions
        .filterIsInstance<BuilderInstruction31t>()
        .singleOrNull { it.opcode == Opcode.PACKED_SWITCH }
        ?: error("Monet 1.1.10 authenticity method has no unique packed-switch")

    val payload = packedSwitch.target.location.instruction as? BuilderPackedSwitchPayload
        ?: error("Monet 1.1.10 authenticity packed-switch does not point to a packed-switch payload")
    val payloadIndex = payload.location.index

    val zeroCaseTarget = payload.switchElements.firstOrNull { it.key == 0 }?.target
        ?: error("Monet 1.1.10 authenticity packed-switch has no k=0 case")
    val regionStartIndex = labelIndex(zeroCaseTarget)
    val interior = (regionStartIndex + 1) until payloadIndex
    check(regionStartIndex in 0 until payloadIndex - 1 && interior.first <= interior.last) {
        "Monet 1.1.10 authenticity k=0 region has an unexpected range"
    }

    validateSurgicalRegion(impl, interior, payload)

    // Remove try blocks wholly contained in the region before deleting their instructions.
    val interiorIndices = interior.toSet()
    val tryBlocks = impl.mutableTryBlocks()
    tryBlocks.removeAll { block ->
        val labelIndices = listOf(
            labelIndex(block.start),
            labelIndex(block.end),
        ) + block.exceptionHandlers.map { labelIndex(it.handler) }
        labelIndices.all { it in interiorIndices }
    }

    val scratchRegister = impl.registerCount - 1
    check(scratchRegister >= 0) { "Monet 1.1.10 authenticity method has no registers" }

    // Keep the :pswitch_5 label on the first replacement instruction.
    impl.replaceInstruction(
        regionStartIndex,
        BuilderInstruction11n(Opcode.CONST_4, scratchRegister, 1),
    )
    repeat(payloadIndex - regionStartIndex - 1) {
        impl.removeInstruction(regionStartIndex + 1)
    }

    impl.addInstruction(
        regionStartIndex + 1,
        BuilderInstruction35c(
            Opcode.INVOKE_STATIC,
            1,
            scratchRegister,
            0,
            0,
            0,
            0,
            ImmutableMethodReference(
                "Ljava/lang/Boolean;",
                "valueOf",
                listOf("Z"),
                "Ljava/lang/Boolean;",
            ),
        ),
    )
    impl.addInstruction(
        regionStartIndex + 2,
        BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, scratchRegister),
    )
    impl.addInstruction(
        regionStartIndex + 3,
        BuilderInstruction11x(Opcode.RETURN_OBJECT, scratchRegister),
    )

    // Reading the instructions triggers dexlib2's fixInstructions(), which repairs
    // dangling labels, branch widths and payload alignment (inserting a nop if needed).
    val updated = impl.instructions
    val replacementOpcodes = updated
        .subList(regionStartIndex, regionStartIndex + AUTHENTICITY_REPLACEMENT_OPCODES.size)
        .map { it.opcode }
    check(replacementOpcodes == AUTHENTICITY_REPLACEMENT_OPCODES) {
        "Monet 1.1.10 authenticity surgical replacement failed verification"
    }
    check(payload.location.instruction === payload) {
        "Monet 1.1.10 authenticity packed-switch payload was lost"
    }
    check(payload.location.codeAddress % 2 == 0) {
        "Monet 1.1.10 authenticity packed-switch payload is misaligned"
    }
}

/**
 * Monet 1.1.10's premium feature flag `te0.N` is only written in a billing
 * teardown method that never runs on a normal session. Force it to true right
 * after the constructor's unique final `V:J` field write, where v9 is still
 * `this` and v0 is dead.
 */
private fun injectPremiumStateFlag(method: MutableMethod) {
    val classType = method.definingClass
    val impl = method.implementation
        ?: error("Monet 1.1.10 premium-state constructor has no mutable implementation")
    val anchors = impl.instructions.withIndex().filter { (_, instruction) ->
        isDurationWrite(instruction, classType)
    }
    check(anchors.size == 1) {
        "Monet 1.1.10 premium-state constructor has ${anchors.size} V:J writes (expected 1)"
    }
    val anchorIndex = anchors.single().index
    method.addInstructions(
        anchorIndex + 1,
        """
            const/4 v0, 0x1
            iput-boolean v0, v9, $classType->N:Z
        """.trimIndent(),
    )
}

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks all Premium features in Monet.",
    default = true,
) {
    compatibleWith(AppCompatibilities.MONET)

    execute {
        // 1. Cached entitlement gate: replace the whole body with `return true`.
        CachedEntitlementFingerprint.method.apply {
            removeInstructions(0, instructions.size)
            addInstructions(0, "const/4 p0, 0x1\nreturn p0")
        }

        // 2. Computed entitlement gate: replace the whole body with `return true`.
        //    Static no-arg method → address v0 directly, not p0 (p0 maps past the
        //    register file here and triggers a TV dex2oat VerifyError). The inline
        //    smali compiler already emits the method's .registers directive.
        ComputedEntitlementFingerprint.method.apply {
            removeInstructions(0, instructions.size)
            addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        }

        // 3. Monet 1.1.10 license-flow getter: force it true so te0's premium
        //    StateFlow is seeded with true from construction.
        LicenseFlowFingerprint.methodOrNull?.apply {
            removeInstructions(0, instructions.size)
            addInstructions(0, "const/4 p0, 0x1\nreturn p0")
        }

        // 4. Build-authenticity gate for Monet 1.1.2 - 1.1.9: in 1.1.9, k is
        //    always 0 so packed-switch dispatches to :pswitch_5 (not the default
        //    case). :pswitch_5 returns false (auth check). Replace the entire method
        //    body with `return Boolean.TRUE` — all cases converge on a boolean
        //    return, so this is safe for those releases.
        AuthenticityFingerprint.methodOrNull?.apply {
            removeInstructions(0, instructions.size)
            addInstructions(
                0,
                """
                    const/4 p0, 0x1
                    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
                    move-result-object p0
                    return-object p0
                """.trimIndent(),
            )
        }

        // 5. Build-authenticity gate for Monet 1.1.10: patch only the k=0
        //    :pswitch_5 case so the other switch cases stay intact.
        AuthenticitySurgicalFingerprint.methodOrNull?.let { method ->
            patchAuthenticitySurgical(method)
        }

        // 6. Monet 1.1.10 premium feature flag: force te0.N = true at construction.
        PremiumStateInitFingerprint.methodOrNull?.let { method ->
            injectPremiumStateFlag(method)
        }
    }
}
