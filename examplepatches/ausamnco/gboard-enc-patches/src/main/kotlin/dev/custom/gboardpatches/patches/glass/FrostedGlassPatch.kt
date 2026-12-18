/*
 * Frosted Glass lifecycle & Seamless Navigation Bar bytecode hooks.
 * Runtime engine ported from jasonwu1994/Gboard-patches (GPLv3):
 *   https://github.com/jasonwu1994/Gboard-patches
 * Adapted for Encarnian Gboard Patches under GNU General Public License v3.0
 * with 100% dynamic bytecode discovery across Gboard versions (18.8.3, 18.0.3, and future builds).
 */

package dev.custom.gboardpatches.patches.glass

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import dev.custom.gboardpatches.patches.shared.EncarnianSettingsHubRegistry
import dev.custom.gboardpatches.patches.shared.EncarnianSettingsSection
import dev.custom.gboardpatches.patches.shared.GboardCompatibility
import dev.custom.gboardpatches.patches.shared.encarnianSettingsHubPatch
import dev.custom.gboardpatches.patches.shared.gboardSettingsUiBridgePatch

private const val LIFECYCLE_RUNTIME_CLASS =
    "Ldev/custom/gboardpatches/ui/frostedglass/GboardFrostedGlassLifecycleRuntime;"
private const val SEAMLESS_NAV_RUNTIME_CLASS =
    "Ldev/custom/gboardpatches/ui/frostedglass/GboardSeamlessNavBarRuntime;"
private const val IMS_SUPERCLASS = "Landroid/inputmethodservice/InputMethodService;"
private const val OPTIONAL_INT_TYPE = "Lj$/util/OptionalInt;"

internal val frostedGlassSettingsPatch = resourcePatch(
    description = "Registers Frosted Glass controls under Encarnian Patches."
) {
    compatibleWith(GboardCompatibility.GBOARD)
    dependsOn(encarnianSettingsHubPatch)

    execute {
        EncarnianSettingsHubRegistry.register(EncarnianSettingsSection.FROSTED_GLASS)
    }
}

/**
 * Adds real-time behind-keyboard Frosted Glass blur and Seamless Navigation Bar to Gboard
 * on Android 12+ (ported from jasonwu1994/Gboard-patches under GPLv3), integrated natively
 * with Encarnian Rounded Panel & Top Toolbar Clearance and Custom Keyboard Colors.
 *
 * Uses 100% dynamic bytecode discovery across Gboard 18.8.3, 18.0.3, and future builds
 * with zero hardcoded obfuscated class/method/field names.
 */
val frostedGlassPatch = bytecodePatch(
    name = "Encarnian Frosted Glass",
    description = "Real-time behind-keyboard Frosted Glass blur with background & keycap transparency and Seamless Navigation Bar (ported from jasonwu1994/Gboard-patches, seamlessly integrated with Encarnian toolbar height fix & Custom Keyboard Colors).",
    default = true
) {
    compatibleWith(GboardCompatibility.GBOARD)
    dependsOn(frostedGlassSettingsPatch, gboardSettingsUiBridgePatch)

    execute {
        // =====================================================================
        // 1. Dynamically discover Gboard's InputMethodService subclass
        // =====================================================================
        var imsClassDef: ClassDef? = null
        classDefForEach { cls ->
            if (imsClassDef != null) return@classDefForEach
            if (cls.superclass == IMS_SUPERCLASS) {
                val hasLifecycle = cls.methods.any { it.name == "onConfigureWindow" } &&
                    cls.methods.any { it.name == "onWindowShown" } &&
                    cls.methods.any { it.name == "onWindowHidden" }
                if (hasLifecycle) {
                    imsClassDef = cls
                }
            }
        }

        val imsClass = mutableClassDefBy(
            imsClassDef?.type ?: error("Could not locate Gboard InputMethodService subclass")
        )

        // 1a. onWindowShown()V -> entry hook
        val onWindowShown = imsClass.methods.firstOrNull { m ->
            m.name == "onWindowShown" &&
                m.returnType == "V" &&
                m.parameterTypes.isEmpty() &&
                m.implementation != null
        } ?: error("Could not locate ${imsClass.type}->onWindowShown()V")

        if (!hasMethodCall(onWindowShown, LIFECYCLE_RUNTIME_CLASS, "onInputViewStarted")) {
            onWindowShown.addInstructions(
                0,
                "invoke-static/range {p0 .. p0}, $LIFECYCLE_RUNTIME_CLASS->onInputViewStarted(Ljava/lang/Object;)V"
            )
        }

        // 1b. onWindowHidden()V -> void-exit hook on ALL paths (branch-label safe)
        val onWindowHidden = imsClass.methods.firstOrNull { m ->
            m.name == "onWindowHidden" &&
                m.returnType == "V" &&
                m.parameterTypes.isEmpty() &&
                m.implementation != null
        } ?: error("Could not locate ${imsClass.type}->onWindowHidden()V")

        if (!hasMethodCall(onWindowHidden, LIFECYCLE_RUNTIME_CLASS, "onInputWindowHidden")) {
            hookAllVoidReturns(
                onWindowHidden,
                "invoke-static/range {p0 .. p0}, $LIFECYCLE_RUNTIME_CLASS->onInputWindowHidden(Ljava/lang/Object;)V"
            )
        }

        // 1c. onConfigureWindow(Landroid/view/Window;ZZ)V -> hook right after Window.setLayout(II)V
        //     Dynamically expand register count by +4 so original p0..p3 stay 100% untouched by stock body
        //     and p1..p3 are contiguous for invoke-static/range!
        val onConfigureWindow = imsClass.methods.firstOrNull { m ->
            m.name == "onConfigureWindow" &&
                m.returnType == "V" &&
                m.parameterTypes.size == 3 &&
                m.parameterTypes[0].toString() == "Landroid/view/Window;" &&
                m.parameterTypes[1].toString() == "Z" &&
                m.parameterTypes[2].toString() == "Z" &&
                m.implementation != null
        } ?: error("Could not locate ${imsClass.type}->onConfigureWindow(Landroid/view/Window;ZZ)V")

        if (!hasMethodCall(onConfigureWindow, LIFECYCLE_RUNTIME_CLASS, "afterConfigureWindow")) {
            val impl = onConfigureWindow.implementation!!
            val stockRegs = impl.registerCount
            check(stockRegs >= 4) { "Unexpected register count $stockRegs in onConfigureWindow" }
            val oldP0 = stockRegs - 4
            val oldP1 = stockRegs - 3
            val oldP2 = stockRegs - 2
            val oldP3 = stockRegs - 1
            val newRegs = stockRegs + 4

            val expanded = ImmutableMethod(
                onConfigureWindow.definingClass,
                onConfigureWindow.name,
                onConfigureWindow.parameters,
                onConfigureWindow.returnType,
                onConfigureWindow.accessFlags,
                onConfigureWindow.annotations,
                onConfigureWindow.hiddenApiRestrictions,
                ImmutableMethodImplementation(
                    newRegs,
                    impl.instructions,
                    impl.tryBlocks,
                    impl.debugItems
                )
            ).toMutable()

            expanded.addInstructions(
                0,
                """
                move-object/from16 v$oldP0, p0
                move-object/from16 v$oldP1, p1
                move/from16 v$oldP2, p2
                move/from16 v$oldP3, p3
                """.trimIndent()
            )

            val expandedInstrs = expanded.implementation!!.instructions.toList()
            val setLayoutIndices = expandedInstrs.indices.filter { idx ->
                val ins = expandedInstrs[idx]
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                ref != null &&
                    ref.definingClass == "Landroid/view/Window;" &&
                    ref.name == "setLayout" &&
                    ref.returnType == "V" &&
                    ref.parameterTypes.map { it.toString() } == listOf("I", "I")
            }
            check(setLayoutIndices.size == 1) {
                "Expected exactly 1 Window.setLayout(II)V call in ${imsClass.type}->onConfigureWindow, found ${setLayoutIndices.size}"
            }

            expanded.addInstructions(
                setLayoutIndices.single() + 1,
                "invoke-static/range {p1 .. p3}, $LIFECYCLE_RUNTIME_CLASS->afterConfigureWindow(Landroid/view/Window;ZZ)V"
            )

            check(imsClass.methods.remove(onConfigureWindow) && imsClass.methods.add(expanded)) {
                "Could not replace expanded onConfigureWindow in ${imsClass.type}"
            }
        }

        // =====================================================================
        // 2. Dynamically discover & hook Seamless Navigation Bar (NavModel + NavApply)
        // =====================================================================
        val navModelCandidates = mutableListOf<ClassDef>()
        classDefForEach { cls ->
            val hasNavCtor = cls.methods.any { m ->
                m.name == "<init>" &&
                    m.parameterTypes.size == 5 &&
                    m.parameterTypes[0].toString() == "I" &&
                    m.parameterTypes[1].toString() == "I" &&
                    m.parameterTypes[2].toString() == OPTIONAL_INT_TYPE &&
                    m.parameterTypes[3].toString() == OPTIONAL_INT_TYPE &&
                    m.parameterTypes[4].toString() == "Z"
            }
            if (!hasNavCtor) return@classDefForEach
            val finalInstanceFields = cls.instanceFields.filter { f ->
                (f.accessFlags and AccessFlags.STATIC.value) == 0 &&
                    (f.accessFlags and AccessFlags.FINAL.value) != 0
            }
            if (finalInstanceFields.size == 5) {
                navModelCandidates.add(cls)
            }
        }

        var hookedNavApply = false
        for (modelDef in navModelCandidates) {
            val modelType = modelDef.type
            var navOwnerType: String? = null
            var navMethodName: String? = null

            classDefForEach { cls ->
                if (navOwnerType != null) return@classDefForEach
                for (m in cls.methods) {
                    if ((m.accessFlags and AccessFlags.STATIC.value) != 0) continue
                    if (m.returnType != "V" || m.parameterTypes.size != 2) continue
                    if (m.parameterTypes[0].toString() != "Landroid/view/Window;") continue
                    if (m.parameterTypes[1].toString() != modelType) continue
                    val instrs = m.implementation?.instructions ?: continue
                    val setsNavColor = instrs.any { ins ->
                        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                        ref != null &&
                            ref.definingClass == "Landroid/view/Window;" &&
                            ref.name == "setNavigationBarColor"
                    }
                    if (setsNavColor) {
                        navOwnerType = cls.type
                        navMethodName = m.name
                        break
                    }
                }
            }

            if (navOwnerType != null && navMethodName != null) {
                // Extract exact field names from NavModel.<init>(I, I, OptionalInt, OptionalInt, Z)V
                val ctor = modelDef.methods.first { m ->
                    m.name == "<init>" && m.parameterTypes.size == 5
                }
                val ctorImpl = ctor.implementation!!
                val ctorParamBase = ctorImpl.registerCount - 6 // p0..p5
                val paramToField = mutableMapOf<Int, String>()
                for (ins in ctorImpl.instructions) {
                    if (ins is TwoRegisterInstruction && ins is ReferenceInstruction) {
                        val ref = ins.reference
                        if (ref is FieldReference && ref.definingClass == modelType) {
                            val srcReg = ins.registerA
                            val paramIdx = srcReg - ctorParamBase
                            if (paramIdx in 1..5 && !paramToField.containsKey(paramIdx)) {
                                paramToField[paramIdx] = ref.name
                            }
                        }
                    }
                }

                if (paramToField.size == 5) {
                    val navRuntimeClass = mutableClassDefBy(SEAMLESS_NAV_RUNTIME_CLASS)
                    val initMethod = navRuntimeClass.methods.firstOrNull { it.name == "initNavBindings" }
                    if (initMethod != null) {
                        val fNav = paramToField[1]!!
                        val fDiv = paramToField[2]!!
                        val fBody = paramToField[3]!!
                        val fHdr = paramToField[4]!!
                        val fLight = paramToField[5]!!
                        val patchedInit = ImmutableMethod(
                            initMethod.definingClass,
                            initMethod.name,
                            initMethod.parameters,
                            initMethod.returnType,
                            initMethod.accessFlags,
                            initMethod.annotations,
                            initMethod.hiddenApiRestrictions,
                            com.android.tools.smali.dexlib2.builder.MutableMethodImplementation(1)
                        ).toMutable().apply {
                            addInstructions(
                                0,
                                """
                                const-string v0, "$fNav"
                                sput-object v0, $SEAMLESS_NAV_RUNTIME_CLASS->FIELD_NAV:Ljava/lang/String;
                                const-string v0, "$fDiv"
                                sput-object v0, $SEAMLESS_NAV_RUNTIME_CLASS->FIELD_DIVIDER:Ljava/lang/String;
                                const-string v0, "$fBody"
                                sput-object v0, $SEAMLESS_NAV_RUNTIME_CLASS->FIELD_BODY:Ljava/lang/String;
                                const-string v0, "$fHdr"
                                sput-object v0, $SEAMLESS_NAV_RUNTIME_CLASS->FIELD_HEADER:Ljava/lang/String;
                                const-string v0, "$fLight"
                                sput-object v0, $SEAMLESS_NAV_RUNTIME_CLASS->FIELD_LIGHT:Ljava/lang/String;
                                return-void
                                """.trimIndent()
                            )
                        }
                        navRuntimeClass.methods.remove(initMethod)
                        navRuntimeClass.methods.add(patchedInit)
                    }
                }

                // Hook NavApply(Window, NavModel)V entry + void exits
                val ownerClass = mutableClassDefBy(navOwnerType!!)
                val navMethod = ownerClass.methods.first { m ->
                    m.name == navMethodName &&
                        m.parameterTypes.size == 2 &&
                        m.parameterTypes[0].toString() == "Landroid/view/Window;" &&
                        m.parameterTypes[1].toString() == modelType
                }
                if (!hasMethodCall(navMethod, LIFECYCLE_RUNTIME_CLASS, "onApplyNavBarEntry")) {
                    val navImpl = navMethod.implementation!!
                    val navInstrs = navImpl.instructions.toList()
                    val modelReg = navImpl.registerCount - 1
                    val p0Reg = navImpl.registerCount - 3

                    // Verify p2 (NavModel) is never overwritten before returning
                    val overwritesModel = navInstrs.any { ins ->
                        ins is OneRegisterInstruction && ins.opcode.setsRegister() &&
                            (ins.registerA == modelReg || (ins.opcode.setsWideRegister() && ins.registerA + 1 == modelReg))
                    }
                    check(!overwritesModel) {
                        "Navigation model register is overwritten in ${ownerClass.type}->${navMethod.name}"
                    }

                    if (modelReg < 16) {
                        navMethod.addInstructions(
                            0,
                            """
                            invoke-static {p1, p0, p2}, $LIFECYCLE_RUNTIME_CLASS->onApplyNavBarEntry(Landroid/view/Window;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                            move-result-object p2
                            check-cast p2, $modelType
                            """.trimIndent()
                        )
                    } else {
                        check(p0Reg >= 3) { "Need 3 low scratch registers in ${ownerClass.type}->${navMethod.name}" }
                        navMethod.addInstructions(
                            0,
                            """
                            move-object/from16 v0, p1
                            move-object/from16 v1, p0
                            move-object/from16 v2, p2
                            invoke-static {v0, v1, v2}, $LIFECYCLE_RUNTIME_CLASS->onApplyNavBarEntry(Landroid/view/Window;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                            move-result-object v0
                            check-cast v0, $modelType
                            move-object/from16 p2, v0
                            """.trimIndent()
                        )
                    }

                    hookAllVoidReturns(
                        navMethod,
                        "invoke-static/range {p2 .. p2}, $LIFECYCLE_RUNTIME_CLASS->onApplyNavBarExit(Ljava/lang/Object;)V"
                    )
                }

                hookedNavApply = true
                break
            }
        }

        if (!hookedNavApply) {
            error("Could not locate Gboard Seamless Navigation Bar apply(Window, NavModel)V method")
        }
    }
}

private fun hasMethodCall(method: MutableMethod, ownerType: String, methodName: String): Boolean {
    val instrs = method.implementation?.instructions ?: return false
    return instrs.any { ins ->
        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.definingClass == ownerType && ref.name == methodName
    }
}

/**
 * Inserts {@code invokeSmali} immediately before every RETURN_VOID on all control-flow paths
 * (replacing each RETURN_VOID with the invoke + appending RETURN_VOID so branch labels targeting
 * a merged return execute the delegate first).
 */
private fun hookAllVoidReturns(method: MutableMethod, invokeSmali: String) {
    val instrs = method.implementation!!.instructions.toList()
    val returns = instrs.indices.filter { instrs[it].opcode == Opcode.RETURN_VOID }
    check(returns.isNotEmpty()) { "No RETURN_VOID found in ${method.definingClass}->${method.name}" }
    for (retIdx in returns.sortedDescending()) {
        method.replaceInstruction(retIdx, invokeSmali)
        method.addInstructions(retIdx + 1, "return-void")
    }
}
