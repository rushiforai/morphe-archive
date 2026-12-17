package dev.custom.gboardpatches.patches.roundedpanel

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
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import dev.custom.gboardpatches.patches.shared.EncarnianSettingsHubRegistry
import dev.custom.gboardpatches.patches.shared.EncarnianSettingsSection
import dev.custom.gboardpatches.patches.shared.GboardCompatibility
import dev.custom.gboardpatches.patches.shared.encarnianSettingsHubPatch
import dev.custom.gboardpatches.patches.shared.gboardSettingsUiBridgePatch

private const val RUNTIME_CLASS = "Ldev/custom/gboardpatches/ui/RoundedPanelRuntime;"
private const val UI_BRIDGE_CLASS = "Ldev/custom/gboardpatches/ui/GlideTrailPreferences;"
private const val KEYBOARD_HOLDER_TYPE = "Lcom/google/android/libraries/inputmethod/widgets/KeyboardHolder;"

internal val roundedKeyboardPanelSettingsPatch = resourcePatch(
    description = "Registers Rounded Keyboard Panel + Top Toolbar Clearance controls under Encarnian Patches."
) {
    compatibleWith(GboardCompatibility.GBOARD)
    dependsOn(encarnianSettingsHubPatch)

    execute {
        EncarnianSettingsHubRegistry.register(EncarnianSettingsSection.ROUNDED_PANEL)
    }
}

/**
 * Adds customizable rounded corners to Gboard's main keyboard panel while automatically raising
 * the top toolbar inside KeyboardHolder proportionally to the top corner radius (plus optional
 * manual extra clearance) so curved corners never clip behind toolbar icons.
 *
 * 100% dynamic bytecode discovery across Gboard 18.0.3, 18.8.3, and future builds.
 */
val roundedKeyboardPanelPatch = bytecodePatch(
    name = "Rounded Keyboard Panel + Toolbar Clearance",
    description = "Adds customizable top/bottom rounded keyboard corners (0–80 dp) with true hardware child clipping and automatic/manual top toolbar clearance so rounded top corners never clip or step behind toolbar icons.",
    default = true
) {
    compatibleWith(GboardCompatibility.GBOARD)
    dependsOn(roundedKeyboardPanelSettingsPatch, gboardSettingsUiBridgePatch)

    execute {
        // =====================================================================
        // 1. Discover & hook ThemeFlags rounded-keyboard admission (Context)Z
        // =====================================================================
        var themeFlagsClassDef: ClassDef? = null
        var roundedFlagFieldName: String? = null

        classDefForEach { cls ->
            if (themeFlagsClassDef != null) return@classDefForEach
            val clinit = cls.methods.firstOrNull { it.name == "<clinit>" } ?: return@classDefForEach
            val instrs = clinit.implementation?.instructions?.toList() ?: return@classDefForEach
            val hasThemeFlagsMarker = instrs.any { ins ->
                ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string
                    ?.contains("ThemeFlags") == true
            }
            if (!hasThemeFlagsMarker) return@classDefForEach
            val belkaIdx = instrs.indexOfFirst { ins ->
                ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string == "belka_rounded_keyboard"
            }
            if (belkaIdx < 0) return@classDefForEach

            for (i in (belkaIdx + 1) until minOf(belkaIdx + 12, instrs.size)) {
                val ins = instrs[i]
                if (ins.opcode == Opcode.SPUT_OBJECT) {
                    val fr = (ins as? ReferenceInstruction)?.reference as? FieldReference
                    if (fr != null && fr.definingClass == cls.type) {
                        themeFlagsClassDef = cls
                        roundedFlagFieldName = fr.name
                        break
                    }
                }
            }
        }

        val themeFlagsDef = themeFlagsClassDef
            ?: error("Could not locate ThemeFlags class (belka_rounded_keyboard)")
        val flagField = roundedFlagFieldName
            ?: error("Could not locate belka_rounded_keyboard static field on ${themeFlagsDef.type}")

        val themeFlagsMutable = mutableClassDefBy(themeFlagsDef.type)
        val admissionMethod = themeFlagsMutable.methods.firstOrNull { m ->
            (m.accessFlags and AccessFlags.STATIC.value) != 0 &&
                m.returnType == "Z" &&
                m.parameterTypes.size == 1 &&
                m.parameterTypes[0].toString() == "Landroid/content/Context;" &&
                m.implementation?.instructions?.any { ins ->
                    ins.opcode == Opcode.SGET_OBJECT &&
                        ((ins as? ReferenceInstruction)?.reference as? FieldReference)?.let { fr ->
                            fr.definingClass == themeFlagsDef.type && fr.name == flagField
                        } == true
                } == true
        } ?: error("Could not locate ThemeFlags rounded-keyboard admission method (Context)Z on ${themeFlagsDef.type}")

        val admissionInstrs = admissionMethod.implementation!!.instructions.toList()
        val admissionReturns = admissionInstrs.indices.filter { admissionInstrs[it].opcode == Opcode.RETURN }
        if (admissionReturns.isEmpty()) {
            error("No RETURN instructions found in ${themeFlagsDef.type}->${admissionMethod.name}")
        }

        // Replace RETURN instructions in descending order so branch targets stay intact
        for (retIdx in admissionReturns.sortedDescending()) {
            val retReg = (admissionInstrs[retIdx] as OneRegisterInstruction).registerA
            val invokeLine = if (retReg < 16) {
                "invoke-static {v$retReg}, $RUNTIME_CLASS->applyThemeAdmission(Z)Z"
            } else {
                "invoke-static/range {v$retReg .. v$retReg}, $RUNTIME_CLASS->applyThemeAdmission(Z)Z"
            }
            admissionMethod.replaceInstruction(retIdx, invokeLine)
            admissionMethod.addInstructions(
                retIdx + 1,
                """
                move-result v$retReg
                return v$retReg
                """.trimIndent()
            )
        }

        // Cache Context at entry before p0 is overwritten
        val admissionRegCount = admissionMethod.implementation!!.registerCount
        val p0Abs = admissionRegCount - 1
        val cacheCtxLine = if (p0Abs < 16) {
            "invoke-static {p0}, $UI_BRIDGE_CLASS->rememberContext(Landroid/content/Context;)V"
        } else {
            "invoke-static/range {p0 .. p0}, $UI_BRIDGE_CLASS->rememberContext(Landroid/content/Context;)V"
        }
        admissionMethod.addInstructions(0, cacheCtxLine)

        // =====================================================================
        // 2. Discover Radii (Lruq/Lrbb) and RadiiWrapper (Lrtq/Lraa) classes
        // =====================================================================
        var radiiClassDef: ClassDef? = null
        classDefForEach { cls ->
            if (radiiClassDef != null) return@classDefForEach
            val hasFloatArrayField = cls.fields.any { it.type == "[F" }
            if (!hasFloatArrayField) return@classDefForEach
            val has4FloatCtor = cls.methods.any { m ->
                m.name == "<init>" &&
                    m.parameterTypes.size == 4 &&
                    m.parameterTypes.all { it.toString() == "F" }
            }
            if (!has4FloatCtor) return@classDefForEach
            val hasGradientDrawableMethod = cls.methods.any { m ->
                m.returnType == "V" &&
                    m.parameterTypes.size == 1 &&
                    m.parameterTypes[0].toString() == "Landroid/graphics/drawable/GradientDrawable;"
            }
            if (!hasGradientDrawableMethod) return@classDefForEach
            val hasRadiiToString = cls.methods.any { m ->
                m.name == "toString" &&
                    m.implementation?.instructions?.any { ins ->
                        ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string == "Radii("
                    } == true
            }
            if (hasRadiiToString) {
                radiiClassDef = cls
            }
        }
        val radiiType = radiiClassDef?.type
            ?: error("Could not locate Gboard Radii class")

        var wrapperClassDef: ClassDef? = null
        var wrapperFloatField1: String? = null
        var wrapperFloatField2: String? = null

        classDefForEach { cls ->
            if (wrapperClassDef != null) return@classDefForEach
            val has1ArgCtor = cls.methods.any { m ->
                m.name == "<init>" &&
                    m.parameterTypes.size == 1 &&
                    m.parameterTypes[0].toString() == radiiType
            }
            val threeArgCtor = cls.methods.firstOrNull { m ->
                m.name == "<init>" &&
                    m.parameterTypes.size == 3 &&
                    m.parameterTypes[0].toString() == radiiType &&
                    m.parameterTypes[1].toString() == "F" &&
                    m.parameterTypes[2].toString() == "F"
            }
            if (has1ArgCtor && threeArgCtor != null) {
                val floatFieldsInOrder = threeArgCtor.implementation?.instructions?.mapNotNull { ins ->
                    if (ins.opcode == Opcode.IPUT_OBJECT) {
                        val fr = (ins as? ReferenceInstruction)?.reference as? FieldReference
                        if (fr != null && fr.definingClass == cls.type && fr.type == "Ljava/lang/Float;") {
                            fr.name
                        } else null
                    } else null
                }?.distinct() ?: emptyList()

                if (floatFieldsInOrder.size >= 2) {
                    wrapperClassDef = cls
                    wrapperFloatField1 = floatFieldsInOrder[0]
                    wrapperFloatField2 = floatFieldsInOrder[1]
                }
            }
        }

        val wrapperType = wrapperClassDef?.type
            ?: error("Could not locate Gboard RadiiWrapper class wrapping $radiiType")
        val floatField1 = wrapperFloatField1!!
        val floatField2 = wrapperFloatField2!!

        // =====================================================================
        // 3. Discover & hook StylePropertyManager.b(String, List)List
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

        // Inject helper method encarnianApplyRoundedRadii([FLjava/util/List;)Ljava/util/List;
        val helperName = "encarnianApplyRoundedRadii"
        if (styleMgrClass.methods.none { it.name == helperName }) {
            val helperBody = """
                if-eqz p0, :cond_ret_orig
                if-eqz p1, :cond_ret_orig
                array-length v0, p0
                const/4 v1, 0x4
                if-ne v0, v1, :cond_ret_orig

                new-instance v0, Ljava/util/ArrayList;
                invoke-direct {v0, p1}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

                const/4 v1, 0x0
                aget v2, p0, v1
                const/4 v1, 0x1
                aget v3, p0, v1
                const/4 v1, 0x2
                aget v4, p0, v1
                const/4 v1, 0x3
                aget v5, p0, v1

                new-instance v6, $radiiType
                invoke-direct {v6, v2, v3, v4, v5}, $radiiType-><init>(FFFF)V

                invoke-virtual {v0}, Ljava/util/ArrayList;->size()I
                move-result v7
                const/4 v8, 0x0
                const/4 v9, 0x0

                :loop_start
                if-ge v8, v7, :loop_end
                invoke-virtual {v0, v8}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;
                move-result-object v10
                instance-of v11, v10, $wrapperType
                if-eqz v11, :loop_next

                check-cast v10, $wrapperType
                const/4 v9, 0x1
                iget-object v1, v10, $wrapperType->$floatField1:Ljava/lang/Float;
                if-eqz v1, :cond_no_floats
                iget-object v11, v10, $wrapperType->$floatField2:Ljava/lang/Float;
                if-eqz v11, :cond_no_floats

                invoke-virtual {v1}, Ljava/lang/Float;->floatValue()F
                move-result v1
                invoke-virtual {v11}, Ljava/lang/Float;->floatValue()F
                move-result v11
                new-instance v10, $wrapperType
                invoke-direct {v10, v6, v1, v11}, $wrapperType-><init>(${radiiType}FF)V
                goto :cond_set_item

                :cond_no_floats
                new-instance v10, $wrapperType
                invoke-direct {v10, v6}, $wrapperType-><init>(${radiiType})V

                :cond_set_item
                invoke-virtual {v0, v8, v10}, Ljava/util/ArrayList;->set(ILjava/lang/Object;)Ljava/lang/Object;

                :loop_next
                add-int/lit8 v8, v8, 0x1
                goto :loop_start

                :loop_end
                if-eqz v9, :cond_ret_orig
                return-object v0

                :cond_ret_orig
                return-object p1
            """.trimIndent()

            styleMgrClass.methods.add(
                ImmutableMethod(
                    styleMgrClass.type,
                    helperName,
                    listOf(
                        ImmutableMethodParameter("[F", null, null),
                        ImmutableMethodParameter("Ljava/util/List;", null, null)
                    ),
                    "Ljava/util/List;",
                    AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                    null,
                    null,
                    MutableMethodImplementation(14)
                ).toMutable().apply {
                    addInstructions(0, helperBody)
                    val impl = implementation!!
                    val instrCount = impl.instructions.size
                    // Guard instructions are indices 0..4; body is 5..(instrCount - 2); fallback return-object p1 is (instrCount - 1)
                    if (instrCount > 6) {
                        impl.addCatch(
                            "Ljava/lang/Throwable;",
                            impl.newLabelForIndex(5),
                            impl.newLabelForIndex(instrCount - 1),
                            impl.newLabelForIndex(instrCount - 1)
                        )
                    }
                }
            )
        }

        // Hook every RETURN_OBJECT in descending order (covers cache-hit returns too!)
        val propInstrs = resolvePropsMethod.implementation!!.instructions.toList()
        val propReturns = propInstrs.indices.filter { propInstrs[it].opcode == Opcode.RETURN_OBJECT }
        if (propReturns.isEmpty()) {
            error("No RETURN_OBJECT found in ${styleMgrClass.type}->${resolvePropsMethod.name}")
        }

        val propTotalRegs = resolvePropsMethod.implementation!!.registerCount
        val localLimit = maxOf(2, propTotalRegs - 3)

        for (retIdx in propReturns.sortedDescending()) {
            val retReg = (propInstrs[retIdx] as OneRegisterInstruction).registerA
            val tmpReg = (0 until minOf(16, localLimit)).firstOrNull { it != retReg }
                ?: error("No scratch register available in ${styleMgrClass.type}->${resolvePropsMethod.name}")

            resolvePropsMethod.replaceInstruction(
                retIdx,
                "invoke-static/range {p1 .. p1}, $RUNTIME_CLASS->resolveEffectiveRadiiPx(Ljava/lang/String;)[F"
            )
            if (retReg < 16) {
                resolvePropsMethod.addInstructions(
                    retIdx + 1,
                    """
                    move-result-object v$tmpReg
                    invoke-static {v$tmpReg, v$retReg}, ${styleMgrClass.type}->$helperName([FLjava/util/List;)Ljava/util/List;
                    move-result-object v$retReg
                    return-object v$retReg
                    """.trimIndent()
                )
            } else {
                // Move high retReg into a second low scratch register if needed
                val listTmp = (0 until minOf(16, localLimit)).first { it != tmpReg }
                resolvePropsMethod.addInstructions(
                    retIdx + 1,
                    """
                    move-result-object v$tmpReg
                    move-object/from16 v$listTmp, v$retReg
                    invoke-static {v$tmpReg, v$listTmp}, ${styleMgrClass.type}->$helperName([FLjava/util/List;)Ljava/util/List;
                    move-result-object v$listTmp
                    return-object v$listTmp
                    """.trimIndent()
                )
            }
        }

        // =====================================================================
        // 4. Hook KeyboardHolder.onMeasure(II)V for Top Toolbar Clearance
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
            val omRegs = existingOnMeasure.implementation!!.registerCount
            val omP0 = omRegs - 3
            val callLine = if (omP0 < 16) {
                "invoke-static {p0}, $RUNTIME_CLASS->applyTopToolbarClearance(Landroid/view/View;)V"
            } else {
                "invoke-static/range {p0 .. p0}, $RUNTIME_CLASS->applyTopToolbarClearance(Landroid/view/View;)V"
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
                    invoke-static {p0}, $RUNTIME_CLASS->applyTopToolbarClearance(Landroid/view/View;)V
                    invoke-super {p0, p1, p2}, $superType->onMeasure(II)V
                    return-void
                    """.trimIndent()
                )
            }
            keyboardHolderClass.methods.add(onMeasureMethod)
        }
    }
}
