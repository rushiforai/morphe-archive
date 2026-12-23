package app.template.patches.shima.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.SHIMA_COMPATIBILITY
import app.template.patches.shared.getReference
import app.template.patches.shared.patchLog
import app.template.patches.shared.requireProgress
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * Unlocks Shima+ Pro.
 *
 * ## How the entitlement works
 *
 * **0.5.1** (legacy): a single lifetime product, and every "is Pro?" decision is
 * an owned-products membership test on `"pro_unlock"` (10 sites). The legacy
 * branch below forces each `contains("pro_unlock")` result to `true`.
 *
 * **0.7.0** (current): the entitlement is centralised in a Pro state store.
 * There are two Play products — `"pro_monthly"` (subscription) and
 * `"pro_unlock"` (lifetime in-app) — represented by a plan enum, and the store
 * exposes `isPro()` (31 call sites) plus a `StateFlow<Plan?>` that the Pro UI
 * observes. The store derives its status from the `"island_pro"` purchase JSON,
 * which is HMAC-SHA256-sealed with an AndroidKeyStore key (`island.pro.seal`);
 * `ProRecheckJob` only re-queries Play for a monthly subscription. There is no
 * Shima server and no server-side entitlement: every decision is local.
 *
 * The 0.7.0 branch forces the store's status to `0` (owned) and its plan state
 * to the lifetime plan, both at construction and in every state update. That
 * unlocks features and the Pro UI coherently without forging the signed
 * purchase blob and without touching Google Play's purchase flow.
 */
@Suppress("unused")
val shimaUnlockProPatch = bytecodePatch(
    name = "Unlock Pro",
    description = "Unlocks Shima+ Pro locally: forces the 0.7.0 Pro state store to the " +
        "lifetime plan (and the 0.5.1 pro_unlock membership tests to true). The signed " +
        "purchase store and Google Play billing are left untouched.",
    default = true,
) {
    compatibleWith(SHIMA_COMPATIBILITY)

    val unlockPro by booleanOption(
        key = "shimaUnlockPro",
        default = true,
        title = "Unlock Pro",
        description = "Unlock every client-side Pro gate.",
    )

    execute {
        if (unlockPro != true) return@execute

        val classes = ArrayList<ClassDef>()
        classDefForEach { classes += it }

        val plan = resolveShimaPlanAnchor(classes)
        if (plan == null) {
            if (classes.any { classDef ->
                    classDef.methods.any { method ->
                        method.implementation?.instructions?.any { instruction ->
                            instruction.getReference<StringReference>()?.string == SHIMA_PRO_MONTHLY
                        } == true
                    }
                }
            ) {
                throw PatchException(
                    "Shima Pro: pro_monthly is present but the plan enum anchor was not found. Re-audit.",
                )
            }
            patchLog("[shimaUnlockPro] 0.7.0 plan mechanism absent; using the legacy pro_unlock scan")
            applyLegacyMembershipUnlock()
            return@execute
        }

        val anchor = resolveShimaProStoreAnchor(classes, plan)
        val store = mutableClassDefBy(anchor.storeType)
        val constructor = store.methods.first {
            it.name == anchor.constructor.name &&
                it.parameterTypes == anchor.constructor.parameterTypes &&
                it.returnType == anchor.constructor.returnType
        }
        val updater = store.methods.first {
            it.name == anchor.updateMethod.name &&
                it.parameterTypes == anchor.updateMethod.parameterTypes &&
                it.returnType == anchor.updateMethod.returnType
        }

        val lifetime =
            "sget-object v%REG%, ${plan.enumType}->${plan.lifetimeField}:${plan.enumType}"

        // Higher index first: an insertion must never shift a pending edit.
        constructor.addInstructions(
            anchor.constructorPlanFactoryIndex,
            lifetime.replace("%REG%", anchor.constructorPlanFactoryRegister.toString()),
        )
        constructor.addInstructions(
            anchor.constructorStatusIndex,
            zeroConstant(anchor.constructorStatusRegister),
        )
        updater.addInstructions(
            anchor.updatePlanIndex,
            lifetime.replace("%REG%", anchor.updatePlanRegister.toString()),
        )
        updater.addInstructions(
            anchor.updateStatusIndex,
            zeroConstant(anchor.updateStatusRegister),
        )

        fun lifetimeWrites(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod): Int =
            method.implementation?.instructions?.count { instruction ->
                val field = instruction.getReference<FieldReference>()
                instruction.opcode == Opcode.SGET_OBJECT &&
                    field?.definingClass == plan.enumType && field.name == plan.lifetimeField
            } ?: 0

        fun statusForced(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod): Boolean {
            val instructions = method.implementation?.instructions?.toList().orEmpty()
            val index = instructions.indexOfFirst { instruction ->
                val field = instruction.getReference<FieldReference>()
                instruction.opcode == Opcode.IPUT &&
                    field?.definingClass == anchor.storeType && field.name == anchor.statusField
            }
            if (index <= 0) return false
            val valueRegister = (instructions[index] as? TwoRegisterInstruction)?.registerA
                ?: return false
            val previous = instructions[index - 1]
            return previous.opcode in setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST) &&
                (previous as OneRegisterInstruction).registerA == valueRegister
        }

        val verified = lifetimeWrites(constructor) + lifetimeWrites(updater) +
            (if (statusForced(constructor)) 1 else 0) + (if (statusForced(updater)) 1 else 0)
        patchLog(
            "[shimaUnlockPro] 0.7.0 store ${anchor.storeType}: status=${anchor.statusField} " +
                "plan=${anchor.planStateField}; forced edits=$verified/4",
        )
        requireProgress(4, verified, "shima 0.7.0 pro state edits")
        if (verified != 4) {
            throw PatchException("shima 0.7.0 Pro: verified $verified/4 state edits. Re-audit.")
        }
    }
}

/** 0.7.0 methods have register counts above 15 on no path we touch, but stay safe. */
private fun zeroConstant(register: Int): String =
    if (register <= 0xff) "const/16 v$register, 0x0" else "const v$register, 0x0"

/**
 * 0.5.1 fallback: force every `contains("pro_unlock")` boolean result to true.
 *
 * Kept verbatim in behaviour from the 0.5.1-verified patch. On 0.7.0 this branch
 * is unreachable because the plan enum resolves first.
 */
private fun app.morphe.patcher.patch.BytecodePatchContext.applyLegacyMembershipUnlock() {
    data class Target(val classDef: ClassDef, val method: Method, val index: Int)

    val targets = ArrayList<Target>()
    classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            val impl = method.implementation ?: return@forEach
            val insns = impl.instructions.toList()
            for (i in insns.indices) {
                val ref = (insns[i] as? ReferenceInstruction)?.reference
                if (ref is StringReference && ref.string == SHIMA_PRO_UNLOCK) {
                    // The const-string feeds a contains(...) call whose boolean result
                    // lands in the move-result right after the invoke.
                    for (j in i + 1..minOf(i + 4, insns.size - 1)) {
                        val insn = insns[j]
                        if (insn.opcode == Opcode.INVOKE_VIRTUAL ||
                            insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE ||
                            insn.opcode == Opcode.INVOKE_INTERFACE ||
                            insn.opcode == Opcode.INVOKE_INTERFACE_RANGE
                        ) {
                            val mref = (insn as? ReferenceInstruction)?.reference
                                as? MethodReference ?: break
                            if (mref.name != "contains") break
                            val after = insns.getOrNull(j + 1)
                            if (after?.opcode == Opcode.MOVE_RESULT) {
                                targets.add(Target(classDef, method, j + 1))
                            }
                            break
                        }
                    }
                    break
                }
            }
        }
    }

    var forced = 0
    for (t in targets) {
        val mutableClass = mutableClassDefBy(t.classDef)
        val mm = mutableClass.methods.firstOrNull {
            it.name == t.method.name && it.returnType == t.method.returnType &&
                it.parameterTypes == t.method.parameterTypes
        } ?: continue
        val impl = mm.implementation ?: continue
        val insn = impl.instructions.toList().getOrNull(t.index)
            as? OneRegisterInstruction ?: continue
        mm.replaceInstruction(t.index, "const/4 v${insn.registerA}, 0x1")
        forced++
    }
    patchLog("[shimaUnlockPro] legacy pro_unlock checks forced: $forced (of ${targets.size} found)")
    requireProgress(targets.size, forced, "shima pro_unlock checks")
}
