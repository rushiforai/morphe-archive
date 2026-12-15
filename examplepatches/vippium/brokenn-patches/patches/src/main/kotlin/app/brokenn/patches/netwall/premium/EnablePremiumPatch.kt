package app.brokenn.patches.netwall.premium

import app.brokenn.patches.netwall.shared.COMPATIBILITY_NETWALL
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val enablePremiumPatch = bytecodePatch(
    name = "Enable Premium",
    description = "Unlocks all features locked behind the subscription paywall.",
) {
    compatibleWith(COMPATIBILITY_NETWALL)

    execute {

        val markerAccessor = findMarkerAccessor()
        println("Enable Premium: marker accessor ${markerAccessor.definingClass}->${markerAccessor.name}")
        val markerInvoke = "invoke-static {}, ${markerAccessor.definingClass}->" +
            "${markerAccessor.name}(${markerAccessor.parameterTypes.joinToString("")})" +
            "${markerAccessor.returnType}"

        val premiumAccessor = findGateAccessor()
        val accessorMethod = mutableClassDefByOrNull(premiumAccessor.definingClass)
            ?.methods
            ?.firstOrNull {
                it.name == premiumAccessor.name &&
                    it.parameterTypes == premiumAccessor.parameterTypes
            }
            ?: error("Enable Premium: premium accessor body not found")

        val accessorSize = accessorMethod.implementation!!.instructions.count()
        accessorMethod.removeInstructions(0, accessorSize)
        accessorMethod.addInstructions(
            0,
            """
                $markerInvoke
                move-result v0
                return v0
            """,
        )

        var comparisons = 0

        classDefForEach { classDef ->
            val mutable = mutableClassDefBy(classDef)

            mutable.methods.toList().forEach { method ->
                val instructions = method.implementation?.instructions?.toList()
                    ?: return@forEach

                instructions.forEachIndexed { index, instruction ->
                    val invoke = instruction as? ReferenceInstruction ?: return@forEachIndexed
                    if (invoke.opcode != Opcode.INVOKE_STATIC) return@forEachIndexed

                    val reference = invoke.reference as? MethodReference ?: return@forEachIndexed
                    if (!sameMethod(reference, markerAccessor)) return@forEachIndexed

                    if (instructions.getOrNull(index + 1)?.opcode != Opcode.MOVE_RESULT) {
                        return@forEachIndexed
                    }

                    val branch = instructions.getOrNull(index + 2) ?: return@forEachIndexed
                    if (branch.opcode != Opcode.IF_NE) return@forEachIndexed

                    method.replaceInstruction(index + 2, BuilderInstruction10x(Opcode.NOP))
                    comparisons++
                }
            }
        }

        check(comparisons > 0) { "Enable Premium: no premium comparisons found" }

        runCatching {
            val rowClick = PremiumRowClickFingerprint.method
            val instructions = rowClick.implementation!!.instructions.toList()

            val branchIndex = instructions.indices.first { index ->
                instructions[index].opcode == Opcode.IF_GTZ &&
                    instructions.getOrNull(index - 1)?.opcode == Opcode.MOVE_RESULT
            }

            val stateRegister = (instructions[branchIndex] as OneRegisterInstruction).registerA
            rowClick.addInstructions(branchIndex, "const/16 v$stateRegister, 0x1")
        }.onFailure {
            println("Enable Premium: upsell-sheet suppression skipped (${it.message})")
        }
    }
}

private fun sameMethod(a: MethodReference, b: MethodReference): Boolean =
    a.definingClass == b.definingClass &&
        a.name == b.name &&
        a.returnType == b.returnType &&
        a.parameterTypes == b.parameterTypes

private fun app.morphe.patcher.patch.BytecodePatchContext.findMarkerAccessor(): MethodReference {
    var found: MethodReference? = null

    classDefForEach { classDef ->
        if (found != null) return@classDefForEach

        classDef.methods.forEach { method ->
            if (found != null) return@forEach

            val instructions = method.implementation?.instructions ?: return@forEach
            val references = instructions.filterIsInstance<ReferenceInstruction>()
                .mapNotNull { it.reference as? MethodReference }

            val truncates = references.any {
                it.parameterTypes == listOf("Ljava/lang/Iterable;", "I")
            }
            if (!truncates) return@forEach

            val list = instructions.toList()
            val compared = list.indices.firstNotNullOfOrNull { index ->
                val invoke = list[index] as? ReferenceInstruction ?: return@firstNotNullOfOrNull null
                if (invoke.opcode != Opcode.INVOKE_STATIC) return@firstNotNullOfOrNull null

                val reference = invoke.reference as? MethodReference
                    ?: return@firstNotNullOfOrNull null
                if (reference.parameterTypes.isNotEmpty() || reference.returnType != "I") {
                    return@firstNotNullOfOrNull null
                }

                val isCompared = list.getOrNull(index + 1)?.opcode == Opcode.MOVE_RESULT &&
                    list.getOrNull(index + 2)?.opcode == Opcode.IF_NE

                reference.takeIf { isCompared }
            } ?: return@forEach

            found = compared
        }
    }

    return found ?: error("Enable Premium: marker accessor not found")
}

private fun app.morphe.patcher.patch.BytecodePatchContext.findGateAccessor(): MethodReference {
    val gateOpcodes = setOf(Opcode.IF_LEZ, Opcode.IF_GTZ, Opcode.IF_LTZ, Opcode.IF_GEZ)
    val hits = mutableMapOf<String, Int>()
    val references = mutableMapOf<String, MethodReference>()

    classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            val instructions = method.implementation?.instructions?.toList() ?: return@forEach

            instructions.forEachIndexed { index, instruction ->
                val invoke = instruction as? ReferenceInstruction ?: return@forEachIndexed
                if (invoke.opcode != Opcode.INVOKE_STATIC) return@forEachIndexed

                val reference = invoke.reference as? MethodReference ?: return@forEachIndexed
                if (reference.parameterTypes.isNotEmpty() || reference.returnType != "I") {
                    return@forEachIndexed
                }

                if (instructions.getOrNull(index + 1)?.opcode != Opcode.MOVE_RESULT) {
                    return@forEachIndexed
                }
                val branch = instructions.getOrNull(index + 2) ?: return@forEachIndexed
                if (branch.opcode !in gateOpcodes) return@forEachIndexed

                val key = "${reference.definingClass}->${reference.name}"
                hits[key] = (hits[key] ?: 0) + 1
                references[key] = reference
            }
        }
    }

    val best = hits.maxByOrNull { it.value }
        ?: error("Enable Premium: premium accessor not found")
    println("Enable Premium: premium accessor ${best.key} used by ${best.value} gates")

    return references.getValue(best.key)
}
