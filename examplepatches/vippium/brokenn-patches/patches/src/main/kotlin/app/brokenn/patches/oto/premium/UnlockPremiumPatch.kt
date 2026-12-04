package app.brokenn.patches.oto.premium

import app.brokenn.patches.oto.integrity.bypassSignatureCheckPatch
import app.brokenn.patches.oto.shared.Constants.COMPATIBILITY_OTO
import app.brokenn.patches.shared.instrs
import app.brokenn.patches.shared.isStatic
import app.brokenn.patches.shared.stringConstants
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PREMIUMABLE = "Lcom/piyush/music/models/Premiumable;"
private const val UNKNOWN_PRODUCT = "Unknown product "
private const val PURCHASED_STATE = "SKU_STATE_PURCHASED_AND_ACKNOWLEDGED"

@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock premium",
    description = "Unlocks AutoEq, the 32-band equalizer, custom decoders, tags & covers and now playing themes."
) {
    compatibleWith(COMPATIBILITY_OTO)
    dependsOn(bypassSignatureCheckPatch)

    execute {
        val gate = premiumGate()
        gate.returnEarly(true)

        gate.zCalls().forEach { flag -> mutableMethod(flag).returnEarly(true) }

        unlockMarkedItems()
        forcePurchasedState()
    }
}

private fun BytecodePatchContext.unlockMarkedItems() {
    var patched = 0
    classDefForEach { classDef ->
        if (PREMIUMABLE !in classDef.interfaces) return@classDefForEach
        mutableClassDefBy(classDef).methods
            .filter { it.name == "isPremium" && it.parameterTypes.isEmpty() && it.returnType == "Z" }
            .forEach { method ->
                method.returnEarly(false)
                patched++
            }
    }
    if (patched == 0) throw PatchException("No premium marked items found")
}

private fun BytecodePatchContext.premiumGate(): MutableMethod {
    val candidates = mutableListOf<MutableMethod>()
    classDefForEach { classDef ->
        mutableClassDefBy(classDef).methods.forEach { method ->
            if (!method.isStatic() || method.parameterTypes.isNotEmpty() || method.returnType != "Z") {
                return@forEach
            }
            val calls = method.zCalls()
            if (calls.size != 2) return@forEach
            val storedFlag = calls.firstOrNull { it.parameterTypes.isEmpty() } ?: return@forEach
            val override = calls.firstOrNull { it.parameterTypes.size == 1 } ?: return@forEach
            val store = runCatching { mutableClassDefBy(storedFlag.definingClass) }.getOrNull()
                ?: return@forEach
            val accepted = buildSet {
                add(storedFlag.definingClass)
                addAll(store.interfaces.map { it.toString() })
            }
            if (override.parameterTypes.single().toString() !in accepted) return@forEach
            candidates += method
        }
    }
    return candidates.singleOrNull()
        ?: throw PatchException("Expected one premium check, found ${candidates.size}")
}

private fun BytecodePatchContext.forcePurchasedState() {
    val candidates = mutableListOf<Pair<MutableMethod, String>>()
    classDefForEach { classDef ->
        mutableClassDefBy(classDef).methods.forEach { method ->
            if (UNKNOWN_PRODUCT !in method.stringConstants()) return@forEach
            if (method.parameterTypes.size != 2 || method.returnType != "V") return@forEach
            val stateType = method.parameterTypes[1].toString()
            val purchased = runCatching { mutableClassDefBy(stateType) }.getOrNull()?.fields
                ?.firstOrNull { PURCHASED_STATE in it.name }
                ?: return@forEach
            candidates += method to "$stateType->${purchased.name}:$stateType"
        }
    }
    val (store, purchasedField) = candidates.singleOrNull()
        ?: throw PatchException("Expected one purchase state store, found ${candidates.size}")

    val stateRegister = store.implementation!!.registerCount - 1
    store.addInstructions(0, "sget-object v$stateRegister, $purchasedField")
}

private fun MutableMethod.zCalls(): List<MethodReference> =
    instrs().mapNotNull { ((it as? ReferenceInstruction)?.reference) as? MethodReference }
        .filter { it.returnType == "Z" }

private fun BytecodePatchContext.mutableMethod(reference: MethodReference): MutableMethod =
    mutableClassDefBy(reference.definingClass).methods.firstOrNull { method ->
        method.name == reference.name &&
            method.returnType == reference.returnType &&
            method.parameterTypes.toList() == reference.parameterTypes.toList()
    } ?: throw PatchException("Method not found: ${reference.definingClass}->${reference.name}")
