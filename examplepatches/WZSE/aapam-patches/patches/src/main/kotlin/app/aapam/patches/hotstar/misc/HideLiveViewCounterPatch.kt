package app.aapam.patches.hotstar.misc

import app.aapam.patches.hotstar.shared.Constants
import app.aapam.patches.util.returnEarly
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val AAPAM_SETTINGS_CLASS = "Lapp/aapam/extension/hotstar/AapamSettings;"
private const val CONCURRENCY_VIEW_TYPE = "Lcom/hotstar/widget/player/PlayerConcurrencyUiView;"
private const val CONCURRENCY_VIEW_PREFIX = "Lcom/hotstar/widget/player/PlayerConcurrencyUiView$"
private const val CONCURRENCY_DELEGATE_TYPE = "Lcom/hotstar/widget/player/PlayerConcurrencyUiView\$a;"

private fun methodCallsHelper(insns: Iterable<com.android.tools.smali.dexlib2.iface.instruction.Instruction>, helperName: String): Boolean =
    insns.any { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == AAPAM_SETTINGS_CLASS && ref.name == helperName
    }

/**
 * Idempotently hooks {@code PlayerConcurrencyUiView} so both "Hide live view counter" and
 * "Hide live brand badge" can be selected independently or together without duplicate hooks.
 */
internal fun hookPlayerConcurrencyUiView() {
    val viewClass = mutableClassDefBy(CONCURRENCY_VIEW_TYPE)
    val ctor = viewClass.methods.firstOrNull {
        it.name == "<init>" &&
            it.parameterTypes == listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;")
    } ?: error("<init>(Context, AttributeSet) not found in $CONCURRENCY_VIEW_TYPE")

    val ctorInsns = ctor.implementation?.instructions?.toList()
        ?: error("No instructions in $CONCURRENCY_VIEW_TYPE-><init>")
    if (!methodCallsHelper(ctorInsns, "registerConcurrencyView")) {
        val delegatePutIdx = ctorInsns.indexOfLast { insn ->
            insn.opcode == Opcode.IPUT_OBJECT &&
                ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.type == CONCURRENCY_DELEGATE_TYPE
        }
        check(delegatePutIdx >= 0) {
            "Delegate field assignment ($CONCURRENCY_DELEGATE_TYPE) not found in $CONCURRENCY_VIEW_TYPE-><init>"
        }
        val delegateReg = (ctorInsns[delegatePutIdx] as TwoRegisterInstruction).registerA
        ctor.addInstructions(
            delegatePutIdx + 1,
            "invoke-static { v$delegateReg, p0 }, $AAPAM_SETTINGS_CLASS->registerConcurrencyView(Ljava/lang/Object;Landroid/view/View;)V",
        )
    }

    classDefForEach { classDef ->
        if (!classDef.type.startsWith(CONCURRENCY_VIEW_PREFIX)) return@classDefForEach
        if (classDef.type == CONCURRENCY_DELEGATE_TYPE) return@classDefForEach
        val mutable = mutableClassDefBy(classDef)
        for (method in mutable.methods) {
            if (method.name == "<init>" || method.returnType != "V") continue
            val insns = method.implementation?.instructions?.toList() ?: continue
            if (methodCallsHelper(insns, "applyConcurrencyVisibility")) continue
            val returnSites = insns.mapIndexedNotNull { idx, insn ->
                if (insn.opcode == Opcode.RETURN_VOID) idx else null
            }
            for (idx in returnSites.asReversed()) {
                method.addInstructions(
                    idx,
                    "invoke-static { p0 }, $AAPAM_SETTINGS_CLASS->applyConcurrencyVisibility(Ljava/lang/Object;)V",
                )
            }
        }
    }
}

@Suppress("unused")
val hideLiveViewCounterPatch = patch(
    name = "Hide live view counter",
    description = "Hides the live viewer count (e.g. Views) during live matches.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_HOTSTAR_TV)
    extendWith("extensions/extension.mpe")

    execute {
        val settingsClass = mutableClassDefBy(AAPAM_SETTINGS_CLASS)
        val flagMethod = settingsClass.methods.firstOrNull {
            it.name == "isHideLiveViewCounterPatchEnabled" && it.parameterTypes.isEmpty()
        } ?: error("isHideLiveViewCounterPatchEnabled() not found in $AAPAM_SETTINGS_CLASS")
        flagMethod.returnEarly(true)

        hookPlayerConcurrencyUiView()
    }
}
