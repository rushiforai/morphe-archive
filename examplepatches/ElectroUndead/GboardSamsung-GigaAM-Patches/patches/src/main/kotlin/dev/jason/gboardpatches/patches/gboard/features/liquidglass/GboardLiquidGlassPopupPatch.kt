package dev.jason.gboardpatches.patches.gboard.features.liquidglass

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.jason.gboardpatches.patches.gboard.shared.addHelperMethodIfMissing
import dev.jason.gboardpatches.patches.gboard.shared.applyVoidExitLifecycleDelegate
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.gboard.shared.mutableClass
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallEmitter
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

private val EXPLICIT_POPUP_CLASSES = setOf(
    "Lcom/google/android/libraries/inputmethod/popup/MaterialRectangularPopupView;",
    "Lcom/google/android/libraries/inputmethod/popup/SilkRectangularPopupView;",
    "Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointDragPopupView;",
)

private val VIEW_ROOT_TYPES = setOf(
    "Landroid/view/View;",
    "Landroid/view/ViewGroup;",
    "Landroid/widget/FrameLayout;",
    "Landroid/widget/LinearLayout;",
    "Landroid/widget/RelativeLayout;",
)

internal val gboardLiquidGlassPopupPatch = bytecodePatch(
    description = "Hooks Gboard key preview and long-press popup views for Liquid Glass styling.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPatchesExtensionCarrierPatch)

    execute {
        val allClasses = mutableListOf<ClassDef>()
        classDefForEach { allClasses.add(it) }
        val classByType = HashMap<String, ClassDef>(allClasses.size)
        allClasses.forEach { classByType[it.type] = it }

        fun isViewHierarchy(startType: String?): Boolean {
            var cur = startType
            var depth = 0
            while (cur != null && depth < 14) {
                if (cur in VIEW_ROOT_TYPES) return true
                cur = classByType[cur]?.superclass
                depth++
            }
            return false
        }

        val targetTypes = LinkedHashSet<String>()
        allClasses.forEach { classDef ->
            val flags = classDef.accessFlags
            if ((flags and (AccessFlags.ABSTRACT.value or AccessFlags.INTERFACE.value)) != 0) {
                return@forEach
            }
            val isGboardPopupView = (
                classDef.type.startsWith("Lcom/google/android/libraries/inputmethod/popup/") ||
                    (
                        classDef.type.startsWith("Lcom/google/android/") &&
                            (
                                classDef.type.contains("Popup") ||
                                    classDef.type.contains("Bubble") ||
                                    classDef.type.contains("Tooltip")
                            ) &&
                            !classDef.type.contains("Preference") &&
                            !classDef.type.contains("Dialog") &&
                            !classDef.type.contains("Candidates") &&
                            !classDef.type.contains("Proactive") &&
                            !classDef.type.contains("InputView") &&
                            !classDef.type.contains("KeyboardViewHolder") &&
                            !classDef.type.contains("KeyboardHolder") &&
                            !classDef.type.contains("SoftKeyboardView")
                    )
                ) && isViewHierarchy(classDef.superclass)
            if (classDef.type in EXPLICIT_POPUP_CLASSES || isGboardPopupView) {
                targetTypes.add(classDef.type)
                return@forEach
            }

            if (classDef.superclass != "Landroid/widget/LinearLayout;" &&
                classDef.superclass != "Landroid/widget/FrameLayout;"
            ) {
                return@forEach
            }
            val matchesPopupBind = classDef.methods.any { method ->
                val params = method.parameterTypes
                params.size >= 5 &&
                    params[0] == "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;" &&
                    params[4] == "Lcom/google/android/libraries/inputmethod/metadata/ActionDef;"
            }
            if (matchesPopupBind) {
                targetTypes.add(classDef.type)
            }
        }

        targetTypes.forEach { targetType ->
            val mutable = mutableClass(targetType)
            val existing = mutable.methods.firstOrNull {
                it.name == "onAttachedToWindow" &&
                    it.returnType == "V" &&
                    it.parameterTypes.isEmpty()
            }
            if (existing != null) {
                existing.applyVoidExitLifecycleDelegate(
                    RuntimeCallId.LIQUID_GLASS_RUNTIME_ON_POPUP_ATTACHED,
                    "p0",
                )
            } else {
                val superType = mutable.superclass ?: "Landroid/widget/FrameLayout;"
                mutable.addHelperMethodIfMissing(
                    name = "onAttachedToWindow",
                    parameterTypes = emptyList(),
                    returnType = "V",
                    accessFlags = AccessFlags.PROTECTED.value,
                    registerCount = 1,
                    body = """
                        invoke-super {p0}, $superType->onAttachedToWindow()V
                        ${RuntimeCallEmitter.invoke(RuntimeCallId.LIQUID_GLASS_RUNTIME_ON_POPUP_ATTACHED, "p0")}
                        return-void
                    """,
                )
            }
        }

        allClasses.forEach { classDef ->
            if (!classDef.type.startsWith("Lcom/google/android/")) return@forEach
            val hits = mutableListOf<Pair<Int, MutableList<Pair<Int, Int>>>>()
            classDef.methods.forEachIndexed { mIdx, method ->
                val impl = method.implementation ?: return@forEachIndexed
                val methodHits = mutableListOf<Pair<Int, Int>>()
                impl.instructions.forEachIndexed { idx, insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@forEachIndexed
                    if (ref.definingClass != "Landroid/widget/PopupWindow;") return@forEachIndexed
                    val isTargetCall = (ref.name == "setContentView" && ref.parameterTypes == listOf("Landroid/view/View;")) ||
                        (ref.name == "<init>" && ref.parameterTypes.firstOrNull() == "Landroid/view/View;")
                    if (!isTargetCall) return@forEachIndexed
                    val viewReg = when (insn) {
                        is FiveRegisterInstruction -> if (insn.registerCount >= 2) insn.registerD else -1
                        is RegisterRangeInstruction -> if (insn.registerCount >= 2) insn.startRegister + 1 else -1
                        else -> -1
                    }
                    if (viewReg >= 0) {
                        methodHits.add(idx to viewReg)
                    }
                }
                if (methodHits.isNotEmpty()) {
                    hits.add(mIdx to methodHits)
                }
            }
            if (hits.isNotEmpty()) {
                val mutable = mutableClass(classDef.type)
                hits.forEach { (mIdx, methodHits) ->
                    val m = mutable.methods.elementAt(mIdx)
                    methodHits.asReversed().forEach { (idx, viewReg) ->
                        m.addInstructions(
                            idx,
                            RuntimeCallEmitter.invoke(
                                RuntimeCallId.LIQUID_GLASS_RUNTIME_ON_POPUP_ATTACHED,
                                "v$viewReg",
                            ),
                        )
                    }
                }
            }
        }

        check(targetTypes.isNotEmpty()) {
            "No Gboard popup view classes found for Liquid Glass popup hook"
        }
    }
}
