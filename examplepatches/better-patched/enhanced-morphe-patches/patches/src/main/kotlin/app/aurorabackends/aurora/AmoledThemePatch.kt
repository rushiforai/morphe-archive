package app.aurorabackends.aurora

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private val uiPreferenceThemeStyleFingerprint = Fingerprint(
    returnType = "V",
    strings = listOf(
        "PREFERENCE_THEME_STYLE",
        "PREFERENCE_DEFAULT_SELECTED_TAB",
        "PREFERENCE_FOR_YOU",
        "PREFERENCE_DYNAMIC_COLORS",
    ),
    custom = { method, _ ->
        method.parameterTypes.size == 2 && method.parameterTypes[1].toString() == "I"
    },
)

private val auroraThemeFingerprint = Fingerprint(
    returnType = "V",
    strings = listOf(
        "PREFERENCE_THEME_STYLE",
        "PREFERENCE_DYNAMIC_COLORS",
    ),
    custom = { method, _ ->
        method.parameterTypes.size == 3 &&
            method.implementation?.instructions?.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == "Landroid/view/View;" && ref.name == "isInEditMode"
            } == true
    },
)

private val themeClickLambdaFingerprint = Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf("PREFERENCE_THEME_STYLE"),
    custom = { method, _ ->
        method.implementation?.instructions?.any { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            ref != null &&
                ref.parameterTypes.size == 3 &&
                ref.parameterTypes[0].toString() == "I" &&
                ref.parameterTypes[1].toString() == "Landroid/content/Context;" &&
                ref.parameterTypes[2].toString() == "Ljava/lang/String;" &&
                ref.returnType == "V"
        } == true
    },
)

@Suppress("unused")
val amoledThemePatch = bytecodePatch(
    name = "AMOLED theme",
    description = "Adds Dark (AMOLED) option to Aurora Store theme settings with pure #000000 black surfaces (supports Dynamic Colors and English/Russian).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_AURORA)
    extendWith("extensions/extension.mpe")

    execute {
        ensureBridgeInitInAuroraApp()

        val auroraAppMutable = mutableClassDefBy("Lcom/aurora/store/AuroraApp;")
        val auroraOnCreate = auroraAppMutable.methods.first { it.name == "onCreate" }
        val auroraThemeMethod = auroraThemeFingerprint.method
        val auroraThemeInsns = auroraThemeMethod.instructions

        val getIntCalls = auroraThemeInsns.mapIndexedNotNull { idx, insn ->
            val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
            if (mr?.name == "getIntValue" && mr.returnType == "I") idx else null
        }
        require(getIntCalls.size >= 2) { "Expected >= 2 getIntValue() calls in AuroraTheme" }

        val themeInvokeRangeIdx = auroraThemeInsns.indexOfLast { insn ->
            val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
            if (mr != null && mr.parameterTypes.size == 4 && mr.parameterTypes[3].toString() == "I" && mr.returnType == "V") {
                val cs = classDefByOrNull(mr.parameterTypes[0].toString())
                cs?.fields?.any { it.name == "background" && it.type == "J" } == true &&
                    cs.fields.any { it.name == "surfaceContainerLowest" && it.type == "J" }
            } else {
                false
            }
        }
        require(themeInvokeRangeIdx > 0) { "Could not locate MaterialExpressiveTheme call in AuroraTheme" }
        val themeCallRef = (auroraThemeInsns[themeInvokeRangeIdx] as ReferenceInstruction).reference as MethodReference
        val colorSchemeType = themeCallRef.parameterTypes[0].toString()
        val colorSchemeClass = classDefBy(colorSchemeType)
        val colorSchemeInit = colorSchemeClass.methods.first {
            it.name == "<init>" && it.parameterTypes.size >= 40 && it.parameterTypes.all { p -> p.toString() == "J" }
        }
        val colorSchemeFieldsInOrder = colorSchemeInit.implementation!!.instructions.mapNotNull { insn ->
            if (insn.opcode == Opcode.IPUT_WIDE) {
                (insn as ReferenceInstruction).reference as FieldReference
            } else {
                null
            }
        }
        require(colorSchemeFieldsInOrder.size == colorSchemeInit.parameterTypes.size) {
            "ColorScheme field count mismatch: ${colorSchemeFieldsInOrder.size} vs ${colorSchemeInit.parameterTypes.size}"
        }

        // Inject toAmoledColorScheme inside ColorScheme itself so private/package fields are accessible
        val colorSchemeMutable = mutableClassDefBy(colorSchemeType)
        if (colorSchemeMutable.methods.none { it.name == "toAmoledColorScheme" }) {
            val totalRegs = 4 + (colorSchemeFieldsInOrder.size * 2) + 1
            val amoledMethod = ImmutableMethod(
                colorSchemeType,
                "toAmoledColorScheme",
                listOf(ImmutableMethodParameter(colorSchemeType, emptySet(), null)),
                colorSchemeType,
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                emptySet(),
                null,
                MutableMethodImplementation(totalRegs).apply {
                    addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
                },
            ).toMutable()

            val sb = StringBuilder()
            sb.appendLine("if-nez p0, :non_null_cs")
            sb.appendLine("const/4 v0, 0x0")
            sb.appendLine("return-object v0")
            sb.appendLine(":non_null_cs")
            sb.appendLine("move-object/from16 v0, p0")

            fun composeColorConst(argb: Long): String = "${argb shl 32}L"
            val blackOverrides = mapOf(
                "background" to composeColorConst(0xFF000000L),
                "surface" to composeColorConst(0xFF000000L),
                "surfaceDim" to composeColorConst(0xFF000000L),
                "surfaceContainerLowest" to composeColorConst(0xFF000000L),
                "scrim" to composeColorConst(0xFF000000L),
                "surfaceContainerLow" to composeColorConst(0xFF080808L),
                "surfaceContainer" to composeColorConst(0xFF101010L),
                "surfaceContainerHigh" to composeColorConst(0xFF161616L),
                "surfaceContainerHighest" to composeColorConst(0xFF1E1E1EL),
                "surfaceBright" to composeColorConst(0xFF202020L),
            )
            colorSchemeFieldsInOrder.forEachIndexed { idx, fieldRef ->
                val targetReg = 4 + (idx * 2)
                val overrideConst = blackOverrides[fieldRef.name]
                if (overrideConst != null) {
                    sb.appendLine("const-wide v1, $overrideConst")
                } else {
                    sb.appendLine("iget-wide v1, v0, ${fieldRef.definingClass}->${fieldRef.name}:${fieldRef.type}")
                }
                sb.appendLine("move-wide/from16 v$targetReg, v1")
            }
            val lastArgHighReg = 4 + (colorSchemeFieldsInOrder.size * 2) - 1
            val initSig = "${colorSchemeInit.definingClass}-><init>(${"J".repeat(colorSchemeFieldsInOrder.size)})V"
            sb.appendLine("new-instance v3, $colorSchemeType")
            sb.appendLine("invoke-direct/range {v3 .. v$lastArgHighReg}, $initSig")
            sb.appendLine("return-object v3")
            amoledMethod.replaceOrInit(sb.toString())
            colorSchemeMutable.methods.add(amoledMethod)
        }

        // 1. AuroraApp.onCreate(): map themeStyle=3 -> MODE_NIGHT_YES
        if (!hasMethodCall(auroraOnCreate, BRIDGE_CLASS, "normalizeDarkThemeStyle")) {
            val onCreateInsns = auroraOnCreate.instructions
            val themeStrIdx = onCreateInsns.indexOfFirst { insn ->
                ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == "PREFERENCE_THEME_STYLE"
            }
            require(themeStrIdx >= 0) { "PREFERENCE_THEME_STYLE not found in AuroraApp.onCreate" }
            val moveResultIdx = (themeStrIdx + 1 until onCreateInsns.size).first { idx ->
                onCreateInsns[idx].opcode == Opcode.MOVE_RESULT
            }
            val themeReg = (onCreateInsns[moveResultIdx] as OneRegisterInstruction).registerA
            auroraOnCreate.addInstructions(
                moveResultIdx + 1,
                """
                    invoke-static {v$themeReg}, $BRIDGE_CLASS->normalizeDarkThemeStyle(I)I
                    move-result v$themeReg
                """.trimIndent(),
            )
        }

        // 2. UIPreferenceScreen: append Dark (AMOLED) to PREFERENCE_THEME_STYLE list
        val uiPrefMethod = uiPreferenceThemeStyleFingerprint.method
        if (!hasBridgeHook(uiPrefMethod)) {
            val insns = uiPrefMethod.instructions
            val firstStringArrayIdx = insns.indexOfFirst { insn ->
                val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
                mr?.returnType == "[Ljava/lang/String;"
            }
            require(firstStringArrayIdx >= 0) { "stringArrayResource call not found in UIPreferenceScreen" }
            val moveResIdx = firstStringArrayIdx + 1
            val arrReg = (insns[moveResIdx] as OneRegisterInstruction).registerA
            val ctxCastIdx = insns.indexOfFirst { insn ->
                insn.opcode == Opcode.CHECK_CAST &&
                    ((insn as ReferenceInstruction).reference as TypeReference).type == "Landroid/content/Context;"
            }
            require(ctxCastIdx >= 0) { "Context check-cast not found in UIPreferenceScreen" }
            val ctxReg = (insns[ctxCastIdx] as OneRegisterInstruction).registerA
            uiPrefMethod.addInstructions(
                moveResIdx + 1,
                """
                    move-object/from16 v2, v$arrReg
                    move-object/from16 v3, v$ctxReg
                    invoke-static {v3, v2}, $BRIDGE_CLASS->appendAmoledOption(Landroid/content/Context;[Ljava/lang/String;)[Ljava/lang/String;
                    move-result-object v2
                    move-object/from16 v$arrReg, v2
                """.trimIndent(),
            )
        }

        // 3. UIPreferenceScreen Theme Click Lambda: normalize 3 -> 2 before setDefaultNightMode
        val themeClickMethod = themeClickLambdaFingerprint.method
        if (!hasBridgeHook(themeClickMethod)) {
            val insns = themeClickMethod.instructions
            val setIntPrefIdx = insns.indexOfFirst { insn ->
                val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
                mr != null &&
                    mr.parameterTypes.size == 3 &&
                    mr.parameterTypes[0].toString() == "I" &&
                    mr.parameterTypes[1].toString() == "Landroid/content/Context;" &&
                    mr.returnType == "V"
            }
            require(setIntPrefIdx >= 0) { "setIntPref call not found in themeClickLambda" }
            val themeValReg = (insns[setIntPrefIdx] as Instruction35c).registerC
            themeClickMethod.addInstructions(
                setIntPrefIdx + 1,
                """
                    invoke-static {v$themeValReg}, $BRIDGE_CLASS->normalizeDarkThemeStyle(I)I
                    move-result v$themeValReg
                """.trimIndent(),
            )
        }

        // 4. AuroraTheme: normalize 3 -> 2 for dark branch & apply AMOLED ColorScheme
        if (!hasBridgeHook(auroraThemeMethod)) {
            val colorSchemeReg = argRegister(auroraThemeInsns[themeInvokeRangeIdx], 0)
            val amoledSmali = if (colorSchemeReg <= 15) {
                """
                    invoke-static {}, $BRIDGE_CLASS->isCurrentThemeAmoled()Z
                    move-result v4
                    if-eqz v4, :skip_amoled_scheme
                    invoke-static {v$colorSchemeReg}, $colorSchemeType->toAmoledColorScheme($colorSchemeType)$colorSchemeType
                    move-result-object v$colorSchemeReg
                    :skip_amoled_scheme
                """.trimIndent()
            } else {
                """
                    invoke-static {}, $BRIDGE_CLASS->isCurrentThemeAmoled()Z
                    move-result v4
                    if-eqz v4, :skip_amoled_scheme
                    move-object/from16 v4, v$colorSchemeReg
                    invoke-static {v4}, $colorSchemeType->toAmoledColorScheme($colorSchemeType)$colorSchemeType
                    move-result-object v4
                    move-object/from16 v$colorSchemeReg, v4
                    :skip_amoled_scheme
                """.trimIndent()
            }
            auroraThemeMethod.addInstructions(themeInvokeRangeIdx, amoledSmali)

            for (getIntIdx in getIntCalls.take(2).reversed()) {
                val moveIdx = getIntIdx + 1
                val reg = (auroraThemeInsns[moveIdx] as OneRegisterInstruction).registerA
                auroraThemeMethod.addInstructions(
                    moveIdx + 1,
                    """
                        invoke-static {v$reg}, $BRIDGE_CLASS->normalizeDarkThemeStyle(I)I
                        move-result v$reg
                    """.trimIndent(),
                )
            }
        }
    }
}
