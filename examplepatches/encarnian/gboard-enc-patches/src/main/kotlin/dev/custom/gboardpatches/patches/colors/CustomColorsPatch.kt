package dev.custom.gboardpatches.patches.colors

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import dev.custom.gboardpatches.patches.shared.EncarnianSettingsHubRegistry
import dev.custom.gboardpatches.patches.shared.EncarnianSettingsSection
import dev.custom.gboardpatches.patches.shared.GboardCompatibility
import dev.custom.gboardpatches.patches.shared.encarnianSettingsHubPatch
import dev.custom.gboardpatches.patches.shared.gboardSettingsUiBridgePatch

private const val COLORS_RUNTIME_CLASS = "Ldev/custom/gboardpatches/ui/CustomColorsRuntime;"
private const val KEYBOARD_HOLDER_TYPE = "Lcom/google/android/libraries/inputmethod/widgets/KeyboardHolder;"

internal val customColorsSettingsPatch = resourcePatch(
    description = "Registers Custom Keyboard Colors pickers under Encarnian Patches."
) {
    compatibleWith(GboardCompatibility.GBOARD)
    dependsOn(encarnianSettingsHubPatch)

    execute {
        EncarnianSettingsHubRegistry.register(EncarnianSettingsSection.CUSTOM_COLORS)
    }
}

/**
 * Adds full HSV Color Wheel + Hex customization for Gboard's keyboard background, toolbar,
 * letter keys, modifier keys, spacebar, Enter/action key, and key labels/icons.
 *
 * Hooks Gboard's native StylePropertyManager ColorStateList appliers directly so custom colors
 * compose cleanly underneath Frosted Glass (or stock themes) with zero conflicts.
 *
 * 100% dynamic bytecode discovery across Gboard 18.8.3, 18.0.3, and future builds.
 */
val customColorsPatch = bytecodePatch(
    name = "Custom Keyboard Colors",
    description = "Customize keyboard background, toolbar, letter keys, modifier keys, spacebar, Enter key, and label/icon colors with an HSV Color Wheel + Hex picker (stacks cleanly with Frosted Glass).",
    default = true
) {
    compatibleWith(GboardCompatibility.GBOARD)
    dependsOn(customColorsSettingsPatch, gboardSettingsUiBridgePatch)

    execute {
        // =====================================================================
        // 1. Dynamically locate Background & Foreground ColorStateList appliers
        // =====================================================================
        var bgApplierType: String? = null
        var fgApplierType: String? = null

        classDefForEach { cls ->
            if (bgApplierType != null && fgApplierType != null) return@classDefForEach

            val hasCslCtor = cls.methods.any { m ->
                m.name == "<init>" &&
                    m.parameterTypes.size == 1 &&
                    m.parameterTypes[0].toString() == "Landroid/content/res/ColorStateList;"
            }
            if (!hasCslCtor) return@classDefForEach

            for (m in cls.methods) {
                val instrs = m.implementation?.instructions ?: continue
                var hasBgMarker = false
                var hasTextColor = false
                var hasIndetTint = false

                for (ins in instrs) {
                    if (ins is ReferenceInstruction) {
                        val ref = ins.reference
                        if (ref is StringReference &&
                            ref.string.contains("Pressed / hovered colors conflict with ripple color")
                        ) {
                            hasBgMarker = true
                        } else if (ref is MethodReference) {
                            if (ref.definingClass == "Landroid/widget/TextView;" && ref.name == "setTextColor") {
                                hasTextColor = true
                            } else if (ref.definingClass == "Landroid/widget/ProgressBar;" && ref.name == "setIndeterminateTintList") {
                                hasIndetTint = true
                            }
                        }
                    }
                }

                if (bgApplierType == null && hasBgMarker) {
                    bgApplierType = cls.type
                }
                if (fgApplierType == null && hasTextColor && hasIndetTint) {
                    fgApplierType = cls.type
                }
            }
        }

        val bgType = bgApplierType
            ?: error("Could not locate Gboard background ColorStateList style applier")
        val fgType = fgApplierType
            ?: error("Could not locate Gboard foreground/text ColorStateList style applier")

        // =====================================================================
        // 2. Discover & hook StylePropertyManager.b(String, List)List
        // =====================================================================
        var styleMgrDef: ClassDef? = null
        classDefForEach { cls ->
            if (styleMgrDef != null) return@classDefForEach
            val matches = cls.methods.any { m ->
                m.implementation?.instructions?.any { ins ->
                    ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                        "StylePropertyManager.parseTagImpl"
                } == true
            }
            if (matches) styleMgrDef = cls
        }
        val styleMgrClass = mutableClassDefBy(
            styleMgrDef?.type ?: error("Could not locate StylePropertyManager class")
        )

        val resolvePropsMethod = styleMgrClass.methods.firstOrNull { m ->
            (m.accessFlags and AccessFlags.STATIC.value) == 0 &&
                m.returnType == "Ljava/util/List;" &&
                m.parameterTypes.size == 2 &&
                m.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                m.parameterTypes[1].toString() == "Ljava/util/List;" &&
                m.implementation != null
        } ?: error("Could not locate StylePropertyManager.(String, List)List method on ${styleMgrClass.type}")

        val helperName = "encarnianApplyCustomColors"
        if (styleMgrClass.methods.none { it.name == helperName }) {
            // 13 registers: v0..v9 locals, p0=v10 (selector), p1=v11 (ancestors), p2=v12 (stockList)
            val helperBody = """
                if-eqz p0, :cond_ret_orig
                if-eqz p2, :cond_ret_orig

                invoke-static {p0, p1}, $COLORS_RUNTIME_CLASS->resolveColorOverrides(Ljava/lang/String;Ljava/util/List;)[Landroid/content/res/ColorStateList;
                move-result-object v0
                if-eqz v0, :cond_ret_orig
                array-length v1, v0
                const/4 v2, 0x2
                if-ne v1, v2, :cond_ret_orig

                const/4 v1, 0x0
                aget-object v2, v0, v1
                const/4 v1, 0x1
                aget-object v3, v0, v1

                new-instance v4, Ljava/util/ArrayList;
                invoke-direct {v4, p2}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V
                invoke-virtual {v4}, Ljava/util/ArrayList;->size()I
                move-result v5
                const/4 v6, 0x0
                const/4 v7, 0x0

                :loop_start
                if-ge v6, v5, :loop_end
                invoke-virtual {v4, v6}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;
                move-result-object v8

                if-eqz v2, :cond_check_fg
                instance-of v9, v8, $bgType
                if-eqz v9, :cond_check_fg
                new-instance v1, $bgType
                invoke-direct {v1, v2}, $bgType-><init>(Landroid/content/res/ColorStateList;)V
                invoke-virtual {v4, v6, v1}, Ljava/util/ArrayList;->set(ILjava/lang/Object;)Ljava/lang/Object;
                const/4 v7, 0x1
                goto :loop_next

                :cond_check_fg
                if-eqz v3, :cond_loop_next_label
                instance-of v9, v8, $fgType
                if-eqz v9, :cond_loop_next_label
                new-instance v1, $fgType
                invoke-direct {v1, v3}, $fgType-><init>(Landroid/content/res/ColorStateList;)V
                invoke-virtual {v4, v6, v1}, Ljava/util/ArrayList;->set(ILjava/lang/Object;)Ljava/lang/Object;
                const/4 v7, 0x1

                :cond_loop_next_label
                :loop_next
                add-int/lit8 v6, v6, 0x1
                goto :loop_start

                :loop_end
                if-eqz v7, :cond_ret_orig
                return-object v4

                :cond_ret_orig
                return-object p2
            """.trimIndent()

            styleMgrClass.methods.add(
                ImmutableMethod(
                    styleMgrClass.type,
                    helperName,
                    listOf(
                        ImmutableMethodParameter("Ljava/lang/String;", null, null),
                        ImmutableMethodParameter("Ljava/util/List;", null, null),
                        ImmutableMethodParameter("Ljava/util/List;", null, null)
                    ),
                    "Ljava/util/List;",
                    AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                    null,
                    null,
                    MutableMethodImplementation(13)
                ).toMutable().apply {
                    addInstructions(0, helperBody)
                    val impl = implementation!!
                    val instrCount = impl.instructions.size
                    // Guard checks are indices 0..7; try-protected body starts at index 8; fallback return-object p2 is instrCount - 1
                    if (instrCount > 9) {
                        impl.addCatch(
                            "Ljava/lang/Throwable;",
                            impl.newLabelForIndex(8),
                            impl.newLabelForIndex(instrCount - 1),
                            impl.newLabelForIndex(instrCount - 1)
                        )
                    }
                }
            )
        }

        // Hook every RETURN_OBJECT in descending order (chains cleanly with RoundedKeyboardPanelPatch!)
        val propInstrs = resolvePropsMethod.implementation!!.instructions.toList()
        val propReturns = propInstrs.indices.filter { propInstrs[it].opcode == Opcode.RETURN_OBJECT }
        if (propReturns.isEmpty()) {
            error("No RETURN_OBJECT found in ${styleMgrClass.type}->${resolvePropsMethod.name}")
        }

        val propTotalRegs = resolvePropsMethod.implementation!!.registerCount
        val localLimit = maxOf(3, propTotalRegs - 3)

        for (retIdx in propReturns.sortedDescending()) {
            val retReg = (propInstrs[retIdx] as OneRegisterInstruction).registerA
            val lowScratch = (0 until minOf(16, localLimit)).filter { it != retReg }
            if (lowScratch.size < 2) {
                error("Need 2 scratch registers in ${styleMgrClass.type}->${resolvePropsMethod.name}")
            }
            val selTmp = lowScratch[0]
            val ancTmp = lowScratch[1]

            resolvePropsMethod.replaceInstruction(retIdx, "move-object/from16 v$selTmp, p1")
            if (retReg < 16) {
                resolvePropsMethod.addInstructions(
                    retIdx + 1,
                    """
                    move-object/from16 v$ancTmp, p2
                    invoke-static {v$selTmp, v$ancTmp, v$retReg}, ${styleMgrClass.type}->$helperName(Ljava/lang/String;Ljava/util/List;Ljava/util/List;)Ljava/util/List;
                    move-result-object v$retReg
                    return-object v$retReg
                    """.trimIndent()
                )
            } else {
                val listTmp = lowScratch[2]
                resolvePropsMethod.addInstructions(
                    retIdx + 1,
                    """
                    move-object/from16 v$ancTmp, p2
                    move-object/from16 v$listTmp, v$retReg
                    invoke-static {v$selTmp, v$ancTmp, v$listTmp}, ${styleMgrClass.type}->$helperName(Ljava/lang/String;Ljava/util/List;Ljava/util/List;)Ljava/util/List;
                    move-result-object v$listTmp
                    return-object v$listTmp
                    """.trimIndent()
                )
            }
        }

        // =====================================================================
        // 3. Hook KeyboardHolder.onMeasure(II)V for instant live preview sync
        // =====================================================================
        val keyboardHolderClass = mutableClassDefBy(KEYBOARD_HOLDER_TYPE)
        val existingOnMeasure = keyboardHolderClass.methods.firstOrNull { m ->
            m.name == "onMeasure" &&
                m.returnType == "V" &&
                m.parameterTypes.size == 2 &&
                m.parameterTypes[0].toString() == "I" &&
                m.parameterTypes[1].toString() == "I" &&
                m.implementation != null
        }

        if (existingOnMeasure != null) {
            val omP0 = existingOnMeasure.implementation!!.registerCount - 3
            val callLine = if (omP0 < 16) {
                "invoke-static {p0}, $COLORS_RUNTIME_CLASS->onKeyboardMeasure(Landroid/view/View;)V"
            } else {
                "invoke-static/range {p0 .. p0}, $COLORS_RUNTIME_CLASS->onKeyboardMeasure(Landroid/view/View;)V"
            }
            existingOnMeasure.addInstructions(0, callLine)
        } else {
            val superType = keyboardHolderClass.superclass ?: "Landroid/widget/LinearLayout;"
            val onMeasureMethod = ImmutableMethod(
                keyboardHolderClass.type,
                "onMeasure",
                listOf(
                    ImmutableMethodParameter("I", null, null),
                    ImmutableMethodParameter("I", null, null)
                ),
                "V",
                AccessFlags.PROTECTED.value,
                null,
                null,
                MutableMethodImplementation(3)
            ).toMutable().apply {
                addInstructions(
                    0,
                    """
                    invoke-static {p0}, $COLORS_RUNTIME_CLASS->onKeyboardMeasure(Landroid/view/View;)V
                    invoke-super {p0, p1, p2}, $superType->onMeasure(II)V
                    return-void
                    """.trimIndent()
                )
            }
            keyboardHolderClass.methods.add(onMeasureMethod)
        }
    }
}
