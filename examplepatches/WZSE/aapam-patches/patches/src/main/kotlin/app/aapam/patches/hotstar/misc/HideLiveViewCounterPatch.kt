package app.aapam.patches.hotstar.misc

import app.aapam.patches.hotstar.shared.Constants
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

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
        ctor.addInstruction(
            delegatePutIdx + 1,
            BuilderInstruction35c(
                Opcode.INVOKE_STATIC,
                2,
                delegateReg,
                ctor.p0Register,
                0,
                0,
                0,
                ImmutableMethodReference(
                    AAPAM_SETTINGS_CLASS,
                    "registerConcurrencyView",
                    listOf("Ljava/lang/Object;", "Landroid/view/View;"),
                    "V",
                ),
            ),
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
            val applyRef = ImmutableMethodReference(
                AAPAM_SETTINGS_CLASS,
                "applyConcurrencyVisibility",
                listOf("Ljava/lang/Object;"),
                "V",
            )
            for (idx in returnSites.asReversed()) {
                val p0 = method.p0Register
                val invokeInsn = if (p0 < 16) {
                    BuilderInstruction35c(Opcode.INVOKE_STATIC, 1, p0, 0, 0, 0, 0, applyRef)
                } else {
                    BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE, p0, 1, applyRef)
                }
                method.addInstruction(idx, invokeInsn)
            }
        }
    }
}

@Suppress("unused")
val hideLiveViewCounterPatch = patch(
    name = "Hide live view counter",
    description = "Hides the live viewer count during live matches on Android TV.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_HOTSTAR_TV)
    category("Android TV")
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
