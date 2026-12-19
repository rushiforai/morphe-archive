package app.aurorabackends.aurora

import app.fdroidbackends.COMPATIBILITY_FDROID_2
import app.fdroidbackends.hasExtensionHook
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.w3c.dom.Element

private val fdroidAppOnCreateFingerprint = Fingerprint(
    definingClass = "Lorg/fdroid/App;",
    name = "onCreate",
    returnType = "V",
)

private val fdroidContentThemeFingerprint = Fingerprint(
    definingClass = "Lorg/fdroid/ui/ThemeKt;",
    name = "FDroidContent",
    returnType = "V",
)

private val fdroidSettingsListFingerprint = Fingerprint(
    definingClass = "Lorg/fdroid/ui/settings/SettingsKt;",
    name = "Settings\$lambda\$1\$4\$1\$0",
)

private val customAccentResourcePatch = resourcePatch(
    name = "Custom accent color picker activity",
    default = true,
) {
    compatibleWith(COMPATIBILITY_AURORA, COMPATIBILITY_FDROID_2)

    execute {
        document("AndroidManifest.xml").use { document ->
            val packageName = document.documentElement.getAttribute("package")
            val activityClass = if (packageName == "org.fdroid.fdroid") {
                "app.fdroidbackends.settings.FDroidColorPickerActivity"
            } else {
                "app.aurorabackends.aurora.CustomColorPickerActivity"
            }
            val application = document.getElementsByTagName("application").item(0) as Element
            val existing = document.getElementsByTagName("activity")
            var hasPicker = false
            for (i in 0 until existing.length) {
                val el = existing.item(i) as? Element ?: continue
                val name = el.getAttributeNS(ANDROID_NS, "name").ifEmpty { el.getAttribute("android:name") }
                if (name == activityClass) {
                    hasPicker = true
                    break
                }
            }
            if (!hasPicker) {
                val activity = document.createElement("activity").apply {
                    setAttributeNS(ANDROID_NS, "android:name", activityClass)
                    setAttributeNS(ANDROID_NS, "android:excludeFromRecents", "true")
                    setAttributeNS(ANDROID_NS, "android:exported", "false")
                    setAttributeNS(ANDROID_NS, "android:theme", "@android:style/Theme.Translucent.NoTitleBar")
                }
                application.appendChild(activity)
            }
        }
    }
}

@Suppress("unused")
val customAccentColorPatch = bytecodePatch(
    name = "Custom accent color",
    description = "Adds a LocalSend-style custom accent color picker (15 presets + custom HEX code) with instant live theme updates to appearance settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_AURORA, COMPATIBILITY_FDROID_2)
    dependsOn(customAccentResourcePatch)
    extendWith("extensions/extension.mpe")

    execute {
        if (packageMetadata.packageName == "org.fdroid.fdroid") {
            applyFDroidCustomAccent()
            return@execute
        }

        ensureBridgeInitInAuroraApp()

        val auroraAppMutable = mutableClassDefBy("Lcom/aurora/store/AuroraApp;")
        val auroraOnCreate = auroraAppMutable.methods.first { it.name == "onCreate" }
        val auroraThemeMethod = auroraThemeFingerprint.method
        val auroraThemeInsns = auroraThemeMethod.instructions
        val csInfo = resolveAuroraColorScheme(auroraThemeMethod)
        val colorSchemeType = csInfo.colorSchemeType
        val colorSchemeMutable = mutableClassDefBy(colorSchemeType)

        val accentTokenFields = setOf(
            "primary",
            "onPrimary",
            "primaryContainer",
            "onPrimaryContainer",
            "inversePrimary",
            "secondary",
            "onSecondary",
            "secondaryContainer",
            "onSecondaryContainer",
            "tertiary",
            "onTertiary",
            "tertiaryContainer",
            "onTertiaryContainer",
            "surfaceTint",
            "primaryFixed",
            "primaryFixedDim",
            "onPrimaryFixed",
            "onPrimaryFixedVariant",
            "secondaryFixed",
            "secondaryFixedDim",
            "onSecondaryFixed",
            "onSecondaryFixedVariant",
            "tertiaryFixed",
            "tertiaryFixedDim",
            "onTertiaryFixed",
            "onTertiaryFixedVariant",
        )
        if (colorSchemeMutable.methods.none { it.name == "withCustomAccent" }) {
            val totalRegs = 4 + (csInfo.fieldsInOrder.size * 2) + 1
            val accentMethod = ImmutableMethod(
                colorSchemeType,
                "withCustomAccent",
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
            sb.appendLine("if-nez p0, :non_null_cs_accent")
            sb.appendLine("const/4 v0, 0x0")
            sb.appendLine("return-object v0")
            sb.appendLine(":non_null_cs_accent")
            sb.appendLine("invoke-static {}, $BRIDGE_CLASS->hasCustomAccentColor()Z")
            sb.appendLine("move-result v0")
            sb.appendLine("if-nez v0, :use_custom_accent")
            sb.appendLine("return-object p0")
            sb.appendLine(":use_custom_accent")
            sb.appendLine("move-object/from16 v0, p0")

            csInfo.fieldsInOrder.forEachIndexed { idx, fieldRef ->
                val targetReg = 4 + (idx * 2)
                sb.appendLine("iget-wide v1, v0, ${fieldRef.definingClass}->${fieldRef.name}:${fieldRef.type}")
                if (fieldRef.name in accentTokenFields) {
                    sb.appendLine("const-string v3, \"${fieldRef.name}\"")
                    sb.appendLine("invoke-static {v3, v1, v2}, $BRIDGE_CLASS->getCustomColorToken(Ljava/lang/String;J)J")
                    sb.appendLine("move-result-wide v1")
                }
                sb.appendLine("move-wide/from16 v$targetReg, v1")
            }
            val lastArgHighReg = 4 + (csInfo.fieldsInOrder.size * 2) - 1
            val initSig = "${csInfo.colorSchemeInit.definingClass}-><init>(${"J".repeat(csInfo.fieldsInOrder.size)})V"
            sb.appendLine("new-instance v3, $colorSchemeType")
            sb.appendLine("invoke-direct/range {v3 .. v$lastArgHighReg}, $initSig")
            sb.appendLine("return-object v3")
            accentMethod.replaceOrInit(sb.toString())
            colorSchemeMutable.methods.add(accentMethod)
        }

        val uiPrefMethodRef = uiPreferenceThemeStyleFingerprint.method
        val intStateImplClass = uiPrefMethodRef.instructions.firstNotNullOf { insn ->
            if (insn.opcode == Opcode.NEW_INSTANCE) {
                val t = ((insn as ReferenceInstruction).reference as TypeReference).type
                val cls = classDefBy(t)
                val sup = cls.superclass?.let { classDefBy(it) }
                if (sup != null &&
                    sup.methods.any { it.name == "<init>" && it.parameterTypes == listOf("I") } &&
                    sup.methods.any { it.name == "getIntValue" }
                ) {
                    sup
                } else {
                    null
                }
            } else {
                null
            }
        }
        val intStateSetterName = intStateImplClass.methods.first { m ->
            m.parameterTypes == listOf("I") && m.returnType == "V" && m.name != "<init>"
        }.name

        if (auroraAppMutable.fields.none { it.name == "themeTick" }) {
            auroraAppMutable.staticFields.add(
                ImmutableField(
                    "Lcom/aurora/store/AuroraApp;",
                    "themeTick",
                    intStateImplClass.type,
                    AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                    null,
                    emptySet(),
                    null,
                ).toMutable(),
            )
        }
        if (auroraAppMutable.methods.none { it.name == "readThemeTick" }) {
            val readMethod = ImmutableMethod(
                "Lcom/aurora/store/AuroraApp;",
                "readThemeTick",
                emptyList(),
                "I",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                emptySet(),
                null,
                MutableMethodImplementation(2).apply {
                    addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
                },
            ).toMutable()
            readMethod.replaceOrInit(
                """
                    sget-object v0, Lcom/aurora/store/AuroraApp;->themeTick:${intStateImplClass.type}
                    if-nez v0, :has_theme_tick
                    const/4 v0, 0x0
                    return v0
                    :has_theme_tick
                    invoke-virtual {v0}, ${intStateImplClass.type}->getIntValue()I
                    move-result v0
                    return v0
                """.trimIndent(),
            )
            auroraAppMutable.methods.add(readMethod)
        }
        if (auroraAppMutable.methods.none { it.name == "bumpThemeTick" }) {
            val bumpMethod = ImmutableMethod(
                "Lcom/aurora/store/AuroraApp;",
                "bumpThemeTick",
                emptyList(),
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                emptySet(),
                null,
                MutableMethodImplementation(3).apply {
                    addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
                },
            ).toMutable()
            bumpMethod.replaceOrInit(
                """
                    sget-object v0, Lcom/aurora/store/AuroraApp;->themeTick:${intStateImplClass.type}
                    if-nez v0, :has_theme_tick_bump
                    return-void
                    :has_theme_tick_bump
                    invoke-virtual {v0}, ${intStateImplClass.type}->getIntValue()I
                    move-result v1
                    add-int/lit8 v1, v1, 0x1
                    invoke-virtual {v0, v1}, ${intStateImplClass.type}->$intStateSetterName(I)V
                    return-void
                """.trimIndent(),
            )
            auroraAppMutable.methods.add(bumpMethod)
        }

        // Hook AuroraTheme BEFORE any AmoledThemePatch isCurrentThemeAmoled check so AMOLED black surfaces stay intact
        if (!hasMethodCall(auroraThemeMethod, colorSchemeType, "withCustomAccent")) {
            val colorSchemeReg = argRegister(auroraThemeInsns[csInfo.themeInvokeRangeIdx], 0)
            val amoledCheckIdx = auroraThemeInsns.indexOfFirst { insn ->
                val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
                mr?.definingClass == BRIDGE_CLASS && mr.name == "isCurrentThemeAmoled"
            }
            val insertIdx = if (amoledCheckIdx in 1 until csInfo.themeInvokeRangeIdx) {
                amoledCheckIdx
            } else {
                csInfo.themeInvokeRangeIdx
            }
            val accentSmali = if (colorSchemeReg <= 15) {
                """
                    invoke-static {}, Lcom/aurora/store/AuroraApp;->readThemeTick()I
                    invoke-static {v$colorSchemeReg}, $colorSchemeType->withCustomAccent($colorSchemeType)$colorSchemeType
                    move-result-object v$colorSchemeReg
                """.trimIndent()
            } else {
                """
                    invoke-static {}, Lcom/aurora/store/AuroraApp;->readThemeTick()I
                    move-object/from16 v4, v$colorSchemeReg
                    invoke-static {v4}, $colorSchemeType->withCustomAccent($colorSchemeType)$colorSchemeType
                    move-result-object v4
                    move-object/from16 v$colorSchemeReg, v4
                """.trimIndent()
            }
            auroraThemeMethod.addInstructions(insertIdx, accentSmali)
        }

        // Populate UIPreferenceScreen callbacks and insert "Accent color" item right after "Theme"
        val scaffoldLambdaClass = uiPrefMethodRef.instructions.firstNotNullOf { insn ->
            if (insn.opcode == Opcode.NEW_INSTANCE) {
                val t = ((insn as ReferenceInstruction).reference as TypeReference).type
                val cls = classDefByOrNull(t)
                val matches = cls?.methods?.any { m ->
                    m.implementation?.instructions?.any { inner ->
                        if (inner.opcode == Opcode.NEW_INSTANCE) {
                            val innerType = ((inner as ReferenceInstruction).reference as TypeReference).type
                            val innerCls = classDefByOrNull(innerType)
                            innerCls?.methods?.any { lm ->
                                lm.parameterTypes == listOf("Ljava/lang/Object;") &&
                                    lm.returnType == "Ljava/lang/Object;" &&
                                    (lm.implementation?.instructions?.count { li ->
                                        val mr = (li as? ReferenceInstruction)?.reference as? MethodReference
                                        mr != null &&
                                            mr.parameterTypes.size == 4 &&
                                            mr.parameterTypes[1].toString() == "Ljava/lang/String;" &&
                                            mr.parameterTypes[3].toString() == "I" &&
                                            mr.returnType == "V"
                                    } ?: 0) >= 5
                            } == true
                        } else {
                            false
                        }
                    } == true
                } == true
                if (matches) cls else null
            } else {
                null
            }
        }

        val lazyListLambdaClass = scaffoldLambdaClass.methods.firstNotNullOf { m ->
            m.implementation?.instructions?.firstNotNullOfOrNull { inner ->
                if (inner.opcode == Opcode.NEW_INSTANCE) {
                    val innerType = ((inner as ReferenceInstruction).reference as TypeReference).type
                    val innerCls = classDefByOrNull(innerType)
                    val isLazy = innerCls?.methods?.any { lm ->
                        lm.parameterTypes == listOf("Ljava/lang/Object;") &&
                            lm.returnType == "Ljava/lang/Object;" &&
                            (lm.implementation?.instructions?.count { li ->
                                val mr = (li as? ReferenceInstruction)?.reference as? MethodReference
                                mr != null &&
                                    mr.parameterTypes.size == 4 &&
                                    mr.parameterTypes[1].toString() == "Ljava/lang/String;" &&
                                    mr.parameterTypes[3].toString() == "I" &&
                                    mr.returnType == "V"
                            } ?: 0) >= 5
                    } == true
                    if (isLazy) innerCls else null
                } else {
                    null
                }
            }
        }

        val lazyListMethod = mutableClassDefBy(lazyListLambdaClass.type).methods.first {
            it.parameterTypes == listOf("Ljava/lang/Object;") && it.returnType == "Ljava/lang/Object;"
        }
        val lazyInsns = lazyListMethod.instructions
        val lazyItemCallIndices = lazyInsns.mapIndexedNotNull { idx, insn ->
            val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
            if (mr != null &&
                mr.parameterTypes.size == 4 &&
                mr.parameterTypes[1].toString() == "Ljava/lang/String;" &&
                mr.parameterTypes[3].toString() == "I" &&
                mr.returnType == "V"
            ) {
                idx
            } else {
                null
            }
        }
        require(lazyItemCallIndices.size >= 2) { "Expected >= 2 LazyListScope.item calls in UIPreferenceScreen" }
        val themeItemCallIdx = lazyItemCallIndices[1]
        val lazyItemRef = (lazyInsns[themeItemCallIdx] as ReferenceInstruction).reference as MethodReference
        val lazyListScopeType = lazyItemRef.parameterTypes[0].toString()
        val function3Type = lazyItemRef.parameterTypes[2].toString()

        val composableLambdaInitRef = (0 until themeItemCallIdx).reversed().firstNotNullOf { idx ->
            val mr = (lazyInsns[idx] as? ReferenceInstruction)?.reference as? MethodReference
            if (mr != null &&
                mr.name == "<init>" &&
                mr.parameterTypes.size == 3 &&
                mr.parameterTypes[0].toString() == "I" &&
                mr.parameterTypes[1].toString() == "Z"
            ) {
                mr
            } else {
                null
            }
        }
        val composableLambdaType = composableLambdaInitRef.definingClass
        val baseFuncType = composableLambdaInitRef.parameterTypes[2].toString()

        val themeItemLambdaType = (0 until themeItemCallIdx).reversed().firstNotNullOf { idx ->
            if (lazyInsns[idx].opcode == Opcode.NEW_INSTANCE) {
                val t = ((lazyInsns[idx] as ReferenceInstruction).reference as TypeReference).type
                if (t != composableLambdaType) t else null
            } else {
                null
            }
        }
        val themeItemMethod = classDefBy(themeItemLambdaType).methods.first {
            it.parameterTypes.size == 3 && it.returnType == "Ljava/lang/Object;"
        }
        val themeItemInsns = themeItemMethod.implementation!!.instructions.toList()

        val listItemRef = themeItemInsns.firstNotNullOf { insn ->
            val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
            if (mr != null && mr.parameterTypes.size == 11 && mr.returnType == "V" && mr.parameterTypes[10].toString() == "I") {
                mr
            } else {
                null
            }
        }
        val function2Type = listItemRef.parameterTypes[0].toString()
        val modifierType = listItemRef.parameterTypes[1].toString()
        val composerType = listItemRef.parameterTypes[8].toString()

        val clickableRef = themeItemInsns.firstNotNullOf { insn ->
            val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
            if (mr != null &&
                mr.returnType == modifierType &&
                mr.parameterTypes.size == 5 &&
                mr.parameterTypes[0].toString() == modifierType &&
                mr.parameterTypes[1].toString() == "Z" &&
                mr.parameterTypes[2].toString() == "Ljava/lang/String;" &&
                mr.parameterTypes[4].toString() == "I"
            ) {
                mr
            } else {
                null
            }
        }
        val function0Type = clickableRef.parameterTypes[3].toString()

        val clickableIdx = themeItemInsns.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? MethodReference) == clickableRef
        }
        val modifierCompanionField = (0 until clickableIdx).reversed().firstNotNullOf { idx ->
            if (themeItemInsns[idx].opcode == Opcode.SGET_OBJECT) {
                (themeItemInsns[idx] as ReferenceInstruction).reference as FieldReference
            } else {
                null
            }
        }

        val rememberLambdaRef = themeItemInsns.firstNotNullOf { insn ->
            val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
            if (mr != null &&
                mr.returnType == composableLambdaType &&
                mr.parameterTypes.size == 3 &&
                mr.parameterTypes[0].toString() == "I" &&
                mr.parameterTypes[1].toString() == baseFuncType &&
                mr.parameterTypes[2].toString() == composerType
            ) {
                mr
            } else {
                null
            }
        }

        val composerShouldExecuteRef = themeItemInsns.firstNotNullOf { insn ->
            val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
            if (mr != null &&
                mr.definingClass == composerType &&
                mr.parameterTypes.size == 2 &&
                mr.parameterTypes[0].toString() == "I" &&
                mr.parameterTypes[1].toString() == "Z" &&
                mr.returnType == "Z"
            ) {
                mr
            } else {
                null
            }
        }
        val scaffoldInsns = scaffoldLambdaClass.methods.flatMap {
            it.implementation?.instructions?.toList() ?: emptyList()
        }
        val composerSearchInsns = themeItemInsns + scaffoldInsns + uiPrefMethodRef.instructions
        val composerChangedObjRef = composerSearchInsns.firstNotNullOf { insn ->
            val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
            if (mr != null &&
                mr.definingClass == composerType &&
                mr.parameterTypes.size == 1 &&
                mr.parameterTypes[0].toString() == "Ljava/lang/Object;" &&
                mr.returnType == "Z"
            ) {
                mr
            } else {
                null
            }
        }
        val composerRememberedRef = composerSearchInsns.firstNotNullOf { insn ->
            val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
            if (mr != null &&
                mr.definingClass == composerType &&
                mr.parameterTypes.isEmpty() &&
                mr.returnType == "Ljava/lang/Object;"
            ) {
                mr
            } else {
                null
            }
        }
        val composerUpdateRememberedRef = composerSearchInsns.firstNotNullOf { insn ->
            val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
            if (mr != null &&
                mr.definingClass == composerType &&
                mr.parameterTypes.size == 1 &&
                mr.parameterTypes[0].toString() == "Ljava/lang/Object;" &&
                mr.returnType == "V"
            ) {
                mr
            } else {
                null
            }
        }
        val composerSkipToGroupEndRef = themeItemInsns.last { insn ->
            val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
            mr != null && mr.definingClass == composerType && mr.parameterTypes.isEmpty() && mr.returnType == "V"
        }.let { (it as ReferenceInstruction).reference as MethodReference }

        val rememberedIdx = themeItemInsns.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? MethodReference) == composerRememberedRef
        }
        val composerEmptyCallRef = ((rememberedIdx + 1) until themeItemInsns.size).firstNotNullOf { idx ->
            val mr = (themeItemInsns[idx] as? ReferenceInstruction)?.reference as? MethodReference
            if (mr != null && mr.definingClass != composerType && mr.parameterTypes.isEmpty() && mr.returnType == "Ljava/lang/Object;") {
                mr
            } else {
                null
            }
        }

        val unitFieldRef = (0 until themeItemInsns.size).reversed().firstNotNullOf { idx ->
            if (themeItemInsns[idx].opcode == Opcode.SGET_OBJECT) {
                (themeItemInsns[idx] as ReferenceInstruction).reference as FieldReference
            } else {
                null
            }
        }

        val textMethodRef = themeItemInsns.mapNotNull { insn ->
            if (insn.opcode == Opcode.NEW_INSTANCE) {
                val cls = classDefByOrNull(((insn as ReferenceInstruction).reference as TypeReference).type)
                cls?.methods?.firstNotNullOfOrNull { m ->
                    m.implementation?.instructions?.firstNotNullOfOrNull { inner ->
                        val mr = (inner as? ReferenceInstruction)?.reference as? MethodReference
                        if (mr != null &&
                            mr.parameterTypes.size >= 16 &&
                            mr.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                            mr.parameterTypes[1].toString() == modifierType &&
                            mr.parameterTypes[2].toString() == "J" &&
                            mr.parameterTypes[3].toString() == "J" &&
                            mr.returnType == "V"
                        ) {
                            mr
                        } else {
                            null
                        }
                    }
                }
            } else {
                null
            }
        }.first()

        val fn0MethodName = classDefBy(function0Type).methods.first {
            it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/Object;"
        }.name
        val fn2MethodName = classDefBy(function2Type).methods.first {
            it.parameterTypes.size == 2 && it.returnType == "Ljava/lang/Object;"
        }.name
        val fn3MethodName = classDefBy(function3Type).methods.first {
            it.parameterTypes.size == 3 && it.returnType == "Ljava/lang/Object;"
        }.name

        val itemCallbackType = "Lapp/aurorabackends/aurora/AccentItemCallback;"
        val clickCallbackType = "Lapp/aurorabackends/aurora/AccentClickCallback;"
        val textCallbackType = "Lapp/aurorabackends/aurora/AccentTextCallback;"

        val clickMutable = mutableClassDefBy(clickCallbackType)
        if (!clickMutable.interfaces.contains(function0Type)) {
            clickMutable.interfaces.add(function0Type)
        }
        if (clickMutable.methods.none { it.name == fn0MethodName && it.parameterTypes.isEmpty() }) {
            val fn0Method = ImmutableMethod(
                clickCallbackType,
                fn0MethodName,
                emptyList(),
                "Ljava/lang/Object;",
                AccessFlags.PUBLIC.value,
                emptySet(),
                null,
                MutableMethodImplementation(2).apply {
                    addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
                },
            ).toMutable()
            fn0Method.replaceOrInit(
                """
                    iget-object v0, p0, $clickCallbackType->context:Landroid/content/Context;
                    invoke-static {v0}, $BRIDGE_CLASS->openCustomColorPicker(Landroid/content/Context;)V
                    sget-object v0, ${unitFieldRef.definingClass}->${unitFieldRef.name}:${unitFieldRef.type}
                    return-object v0
                """.trimIndent(),
            )
            clickMutable.methods.add(fn0Method)
        }

        val textMutable = mutableClassDefBy(textCallbackType)
        if (!textMutable.interfaces.contains(function2Type)) {
            textMutable.interfaces.add(function2Type)
        }
        if (textMutable.methods.none { it.name == fn2MethodName && it.parameterTypes.size == 2 }) {
            val paramRegStart = 5
            var curReg = paramRegStart
            val paramTypes = textMethodRef.parameterTypes
            val paramRegByIdx = IntArray(paramTypes.size)
            for (i in paramTypes.indices) {
                paramRegByIdx[i] = curReg
                val t = paramTypes[i].toString()
                curReg += if (t == "J" || t == "D") 2 else 1
            }
            val lastTextReg = curReg - 1
            val totalRegs = curReg + 3

            val composerSlotIdx = paramTypes.indexOfFirst { it.toString() == composerType }
            require(composerSlotIdx >= 3) { "Unexpected Composer index in Text: $composerSlotIdx" }
            val textArgReg = paramRegByIdx[0]
            val colorArgReg = paramRegByIdx[2]
            val fontSizeArgReg = paramRegByIdx[3]
            val composerArgReg = paramRegByIdx[composerSlotIdx]
            val defaultMaskArgReg = paramRegByIdx[paramTypes.lastIndex]

            val zeroInitLines = StringBuilder()
            for (i in 1 until paramTypes.lastIndex) {
                if (i == 2 || i == 3 || i == composerSlotIdx) continue
                val t = paramTypes[i].toString()
                val r = paramRegByIdx[i]
                if (t == "J" || t == "D") {
                    zeroInitLines.appendLine("const-wide/16 v$r, 0x0")
                } else {
                    zeroInitLines.appendLine("const/16 v$r, 0x0")
                }
            }
            val textCallSig =
                "${textMethodRef.definingClass}->${textMethodRef.name}(${paramTypes.joinToString("")})${textMethodRef.returnType}"

            val fn2Method = ImmutableMethod(
                textCallbackType,
                fn2MethodName,
                listOf(
                    ImmutableMethodParameter("Ljava/lang/Object;", emptySet(), null),
                    ImmutableMethodParameter("Ljava/lang/Object;", emptySet(), null),
                ),
                "Ljava/lang/Object;",
                AccessFlags.PUBLIC.value,
                emptySet(),
                null,
                MutableMethodImplementation(totalRegs).apply {
                    addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
                },
            ).toMutable()
            fn2Method.replaceOrInit(
                """
                    move-object/from16 v3, p0
                    move-object/from16 v4, p1
                    check-cast v4, $composerType
                    move-object/from16 v0, p2
                    check-cast v0, Ljava/lang/Integer;
                    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I
                    move-result v0
                    and-int/lit8 v1, v0, 0x3
                    const/4 v2, 0x2
                    if-eq v1, v2, :eq_two
                    const/4 v2, 0x1
                    goto :check_exec
                    :eq_two
                    const/4 v2, 0x0
                    :check_exec
                    and-int/lit8 v0, v0, 0x1
                    invoke-interface {v4, v0, v2}, ${composerShouldExecuteRef.definingClass}->${composerShouldExecuteRef.name}(IZ)Z
                    move-result v0
                    if-eqz v0, :skip_text_fn2
                    ${zeroInitLines.toString().trimEnd()}
                    move-object/from16 v$composerArgReg, v4
                    iget v0, v3, $textCallbackType->mode:I
                    const/4 v1, 0x2
                    if-ne v0, v1, :check_mode_3
                    invoke-static {}, $BRIDGE_CLASS->getAccentColorTitle()Ljava/lang/String;
                    move-result-object v$textArgReg
                    const-wide/16 v$colorArgReg, 0x0
                    const-wide/16 v$fontSizeArgReg, 0x0
                    const v$defaultMaskArgReg, 0x3fffe
                    goto :call_text_fn2
                    :check_mode_3
                    const/4 v1, 0x3
                    if-ne v0, v1, :mode_4_dot
                    invoke-static {}, Lcom/aurora/store/AuroraApp;->readThemeTick()I
                    invoke-static {}, $BRIDGE_CLASS->getAccentColorSubtitle()Ljava/lang/String;
                    move-result-object v$textArgReg
                    const-wide/16 v$colorArgReg, 0x0
                    const-wide/16 v$fontSizeArgReg, 0x0
                    const v$defaultMaskArgReg, 0x3fffe
                    goto :call_text_fn2
                    :mode_4_dot
                    invoke-static {}, Lcom/aurora/store/AuroraApp;->readThemeTick()I
                    invoke-static {}, $BRIDGE_CLASS->getCustomAccentSwatchGlyph()Ljava/lang/String;
                    move-result-object v$textArgReg
                    invoke-static {}, $BRIDGE_CLASS->getCustomAccentComposeColor()J
                    move-result-wide v$colorArgReg
                    const-wide v$fontSizeArgReg, 0x141e00000L
                    const v$defaultMaskArgReg, 0x3fff2
                    :call_text_fn2
                    invoke-static/range {v$paramRegStart .. v$lastTextReg}, $textCallSig
                    goto :done_text_fn2
                    :skip_text_fn2
                    invoke-interface {v4}, ${composerSkipToGroupEndRef.definingClass}->${composerSkipToGroupEndRef.name}()V
                    :done_text_fn2
                    sget-object v0, ${unitFieldRef.definingClass}->${unitFieldRef.name}:${unitFieldRef.type}
                    return-object v0
                """.trimIndent(),
            )
            textMutable.methods.add(fn2Method)
        }

        val itemMutable = mutableClassDefBy(itemCallbackType)
        listOf("Ljava/lang/Runnable;", function3Type).forEach { iface ->
            if (!itemMutable.interfaces.contains(iface)) {
                itemMutable.interfaces.add(iface)
            }
        }
        if (itemMutable.methods.none { it.name == "run" && it.parameterTypes.isEmpty() }) {
            val runMethod = ImmutableMethod(
                itemCallbackType,
                "run",
                emptyList(),
                "V",
                AccessFlags.PUBLIC.value,
                emptySet(),
                null,
                MutableMethodImplementation(1).apply {
                    addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
                },
            ).toMutable()
            runMethod.replaceOrInit(
                """
                    invoke-static {}, Lcom/aurora/store/AuroraApp;->bumpThemeTick()V
                    return-void
                """.trimIndent(),
            )
            itemMutable.methods.add(runMethod)
        }
        if (itemMutable.methods.none { it.name == fn3MethodName && it.parameterTypes.size == 3 }) {
            val listItemSig =
                "${listItemRef.definingClass}->${listItemRef.name}(${listItemRef.parameterTypes.joinToString("")})${listItemRef.returnType}"
            val clickableSig =
                "${clickableRef.definingClass}->${clickableRef.name}(${clickableRef.parameterTypes.joinToString("")})${clickableRef.returnType}"
            val rememberLambdaSig =
                "${rememberLambdaRef.definingClass}->${rememberLambdaRef.name}(${rememberLambdaRef.parameterTypes.joinToString("")})${rememberLambdaRef.returnType}"

            val fn3Method = ImmutableMethod(
                itemCallbackType,
                fn3MethodName,
                listOf(
                    ImmutableMethodParameter("Ljava/lang/Object;", emptySet(), null),
                    ImmutableMethodParameter("Ljava/lang/Object;", emptySet(), null),
                    ImmutableMethodParameter("Ljava/lang/Object;", emptySet(), null),
                ),
                "Ljava/lang/Object;",
                AccessFlags.PUBLIC.value,
                emptySet(),
                null,
                MutableMethodImplementation(19).apply {
                    addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
                },
            ).toMutable()
            fn3Method.replaceOrInit(
                """
                    move-object/from16 v8, p2
                    check-cast v8, $composerType
                    move-object/from16 v14, p3
                    check-cast v14, Ljava/lang/Integer;
                    invoke-virtual {v14}, Ljava/lang/Integer;->intValue()I
                    move-result v13
                    and-int/lit8 v12, v13, 0x11
                    const/16 v14, 0x10
                    if-eq v12, v14, :item_eq_16
                    const/4 v12, 0x1
                    goto :item_check_exec
                    :item_eq_16
                    const/4 v12, 0x0
                    :item_check_exec
                    and-int/lit8 v13, v13, 0x1
                    invoke-interface {v8, v13, v12}, ${composerShouldExecuteRef.definingClass}->${composerShouldExecuteRef.name}(IZ)Z
                    move-result v12
                    if-eqz v12, :skip_item_fn3
                    iget-object v12, p0, $itemCallbackType->context:Landroid/content/Context;
                    invoke-interface {v8, v12}, ${composerChangedObjRef.definingClass}->${composerChangedObjRef.name}(Ljava/lang/Object;)Z
                    move-result v13
                    invoke-interface {v8}, ${composerRememberedRef.definingClass}->${composerRememberedRef.name}()Ljava/lang/Object;
                    move-result-object v14
                    if-nez v13, :create_click_fn3
                    invoke-static {}, ${composerEmptyCallRef.definingClass}->${composerEmptyCallRef.name}()Ljava/lang/Object;
                    move-result-object v13
                    if-ne v14, v13, :have_click_fn3
                    :create_click_fn3
                    new-instance v14, $clickCallbackType
                    invoke-direct {v14, v12}, $clickCallbackType-><init>(Landroid/content/Context;)V
                    invoke-interface {v8, v14}, ${composerUpdateRememberedRef.definingClass}->${composerUpdateRememberedRef.name}(Ljava/lang/Object;)V
                    :have_click_fn3
                    check-cast v14, $function0Type
                    const/16 v13, 0xf
                    sget-object v1, ${modifierCompanionField.definingClass}->${modifierCompanionField.name}:${modifierCompanionField.type}
                    const/4 v11, 0x0
                    const/4 v2, 0x0
                    invoke-static {v1, v11, v2, v14, v13}, $clickableSig
                    move-result-object v1
                    const/4 v13, 0x2
                    new-instance v14, $textCallbackType
                    invoke-direct {v14, v13, v12}, $textCallbackType-><init>(ILandroid/content/Context;)V
                    const v11, 0x51a3c702
                    invoke-static {v11, v14, v8}, $rememberLambdaSig
                    move-result-object v0
                    const/4 v13, 0x3
                    new-instance v14, $textCallbackType
                    invoke-direct {v14, v13, v12}, $textCallbackType-><init>(ILandroid/content/Context;)V
                    const v11, 0x51a3c703
                    invoke-static {v11, v14, v8}, $rememberLambdaSig
                    move-result-object v2
                    const/4 v13, 0x4
                    new-instance v14, $textCallbackType
                    invoke-direct {v14, v13, v12}, $textCallbackType-><init>(ILandroid/content/Context;)V
                    const v11, 0x51a3c704
                    invoke-static {v11, v14, v8}, $rememberLambdaSig
                    move-result-object v4
                    const/4 v3, 0x0
                    const/4 v5, 0x0
                    const/4 v6, 0x0
                    const/4 v7, 0x0
                    const/4 v9, 0x0
                    const/16 v10, 0x1d4
                    invoke-static/range {v0 .. v10}, $listItemSig
                    goto :done_item_fn3
                    :skip_item_fn3
                    invoke-interface {v8}, ${composerSkipToGroupEndRef.definingClass}->${composerSkipToGroupEndRef.name}()V
                    :done_item_fn3
                    sget-object v0, ${unitFieldRef.definingClass}->${unitFieldRef.name}:${unitFieldRef.type}
                    return-object v0
                """.trimIndent(),
            )
            itemMutable.methods.add(fn3Method)
        }

        if (!hasMethodCall(auroraOnCreate, BRIDGE_CLASS, "setThemeTickBumper")) {
            val superIdx = auroraOnCreate.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_SUPER
            }
            require(superIdx >= 0) { "invoke-super not found in AuroraApp.onCreate" }
            auroraOnCreate.addInstructions(
                superIdx + 1,
                """
                    const/4 v2, 0x0
                    new-instance v1, ${intStateImplClass.type}
                    invoke-direct {v1, v2}, ${intStateImplClass.type}-><init>(I)V
                    sput-object v1, Lcom/aurora/store/AuroraApp;->themeTick:${intStateImplClass.type}
                    const/4 v2, 0x0
                    new-instance v1, $itemCallbackType
                    invoke-direct {v1, v2}, $itemCallbackType-><init>(Landroid/content/Context;)V
                    invoke-static {v1}, $BRIDGE_CLASS->setThemeTickBumper(Ljava/lang/Runnable;)V
                """.trimIndent(),
            )
        }

        if (!hasMethodCall(lazyListMethod, itemCallbackType, "<init>")) {
            val contextField = lazyListLambdaClass.fields.first { it.type == "Landroid/content/Context;" }
            val lazyScopeReg = argRegister(lazyInsns[themeItemCallIdx], 0)
            val lazyItemSig =
                "${lazyItemRef.definingClass}->${lazyItemRef.name}(${lazyListScopeType}Ljava/lang/String;${function3Type}I)V"
            val composableInitSig =
                "$composableLambdaType-><init>(IZ$baseFuncType)V"
            lazyListMethod.addInstructions(
                themeItemCallIdx + 1,
                """
                    iget-object v0, p0, ${contextField.definingClass}->${contextField.name}:Landroid/content/Context;
                    new-instance v3, $itemCallbackType
                    invoke-direct {v3, v0}, $itemCallbackType-><init>(Landroid/content/Context;)V
                    new-instance v0, $composableLambdaType
                    const v4, 0x51a3c701
                    const/4 v6, 0x1
                    invoke-direct {v0, v4, v6, v3}, $composableInitSig
                    const/4 v3, 0x0
                    const/4 v4, 0x3
                    invoke-static {v$lazyScopeReg, v3, v0, v4}, $lazyItemSig
                """.trimIndent(),
            )
        }
    }
}

private fun BytecodePatchContext.applyFDroidCustomAccent() {
    // 1. Preload saved custom accent color before the first Compose frame in org.fdroid.App.onCreate()
    val appOnCreate = fdroidAppOnCreateFingerprint.method
    if (!hasMethodCall(appOnCreate, "Lapp/fdroidbackends/extension/FDroidAccentHelper;", "ensureLoaded")) {
        val superIdx = appOnCreate.instructions.indexOfFirst { it.opcode == Opcode.INVOKE_SUPER }
        require(superIdx >= 0) { "invoke-super not found in org.fdroid.App.onCreate" }
        appOnCreate.addInstructions(
            superIdx + 1,
            "invoke-static {p0}, Lapp/fdroidbackends/extension/FDroidAccentHelper;->ensureLoaded(Landroid/content/Context;)V",
        )
    }

    // 2. Transform ColorScheme inside FDroidContent BEFORE ThemeHelper.maybeApplyAmoledColorScheme so AMOLED stays #000000
    val themeMethod = fdroidContentThemeFingerprint.method
    if (!hasMethodCall(themeMethod, "Lapp/fdroidbackends/extension/FDroidAccentHelper;", "maybeApplyCustomAccentColorScheme")) {
        val themeInsns = themeMethod.instructions
        val materialThemeIndex = themeInsns.indexOfFirst { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == "Landroidx/compose/material3/MaterialThemeKt;" && ref.name == "MaterialTheme"
        }
        require(materialThemeIndex > 0) { "MaterialTheme call not found in FDroidContent" }
        val mtInsn = themeInsns[materialThemeIndex] as Instruction3rc
        val colorSchemeReg = mtInsn.startRegister
        val amoledHookIdx = themeInsns.indexOfFirst { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == "Lapp/fdroidbackends/extension/ThemeHelper;" &&
                ref.name == "maybeApplyAmoledColorScheme"
        }
        val insertIdx = if (amoledHookIdx in 1 until materialThemeIndex) amoledHookIdx else materialThemeIndex
        themeMethod.addInstructions(
            insertIdx,
            """
                invoke-static {v$colorSchemeReg, p0}, Lapp/fdroidbackends/extension/FDroidAccentHelper;->maybeApplyCustomAccentColorScheme(Landroidx/compose/material3/ColorScheme;Z)Landroidx/compose/material3/ColorScheme;
                move-result-object v$colorSchemeReg
            """.trimIndent(),
        )
    }

    // 3. Insert "Accent color" preference immediately after "dynamicColors" (right before "languages")
    val settingsMethod = fdroidSettingsListFingerprint.method
    if (!hasMethodCall(settingsMethod, "Lapp/fdroidbackends/settings/SettingsHook;", "addAccentColorSetting")) {
        val insns = settingsMethod.instructions
        val languagesIdx = insns.indexOfFirst { insn ->
            ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == "languages"
        }
        require(languagesIdx > 0) { "languages item not found in SettingsKt" }
        val dynamicColorsIdx = insns.indexOfFirst { insn ->
            ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == "dynamicColors"
        }
        val insertIdx = if (dynamicColorsIdx in 0 until languagesIdx) {
            // Find the `goto` after dynamicColors' LazyListScope.item call and insert right after it (at the SDK>=33 check)
            val gotoAfterDynIdx = (dynamicColorsIdx until languagesIdx).firstOrNull { idx ->
                insns[idx].opcode == Opcode.GOTO || insns[idx].opcode == Opcode.GOTO_16
            }
            if (gotoAfterDynIdx != null) {
                val preLangIfIdx = (gotoAfterDynIdx + 1 until languagesIdx).firstOrNull { idx ->
                    insns[idx].opcode == Opcode.IF_LT
                }
                if (preLangIfIdx != null && preLangIfIdx > gotoAfterDynIdx + 1) preLangIfIdx - 1 else gotoAfterDynIdx + 1
            } else {
                val preLangIfIdx = (dynamicColorsIdx until languagesIdx).firstOrNull { idx ->
                    insns[idx].opcode == Opcode.IF_LT
                }
                if (preLangIfIdx != null) preLangIfIdx - 1 else languagesIdx
            }
        } else {
            languagesIdx
        }

        // Resolve local registers holding Context (p2) and LazyListScope (p7) dynamically from entry moves
        val totalRegs = settingsMethod.implementation!!.registerCount
        val paramStart = totalRegs - settingsMethod.parameterTypes.size
        val ctxParamIdx = settingsMethod.parameterTypes.indexOfFirst { it.toString() == "Landroid/content/Context;" }
        val scopeParamIdx = settingsMethod.parameterTypes.indexOfFirst { it.toString() == "Landroidx/compose/foundation/lazy/LazyListScope;" }
        require(ctxParamIdx >= 0 && scopeParamIdx >= 0) { "Expected Context and LazyListScope params in SettingsKt" }
        val ctxParamReg = paramStart + ctxParamIdx
        val scopeParamReg = paramStart + scopeParamIdx

        fun findMovedLocal(srcReg: Int): Int? =
            insns.take(16).firstNotNullOfOrNull { insn ->
                if (insn is com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction &&
                    (insn.opcode == Opcode.MOVE_OBJECT || insn.opcode == Opcode.MOVE_OBJECT_FROM16 || insn.opcode == Opcode.MOVE_OBJECT_16) &&
                    insn.registerB == srcReg &&
                    insn.registerA <= 15
                ) {
                    insn.registerA
                } else {
                    null
                }
            }

        val ctxLocalReg = findMovedLocal(ctxParamReg) ?: 0
        val scopeLocalReg = findMovedLocal(scopeParamReg) ?: 3
        val callSmali =
            "invoke-static {v$scopeLocalReg, v$ctxLocalReg}, Lapp/fdroidbackends/settings/SettingsHook;->addAccentColorSetting(Landroidx/compose/foundation/lazy/LazyListScope;Landroid/content/Context;)V"

        val gotoAfterDynIdx = if (dynamicColorsIdx in 0 until languagesIdx) {
            (dynamicColorsIdx until languagesIdx).firstOrNull { idx ->
                insns[idx].opcode == Opcode.GOTO || insns[idx].opcode == Opcode.GOTO_16
            }
        } else {
            null
        }
        // Insert bottom-to-top so indices remain exact.
        // Putting the call both before `goto` (SDK >= 31, right after dynamicColors) and before `if-lt SDK>=33`
        // (SDK < 31 fallthrough) guarantees every Android version shows the row once right below dynamicColors.
        settingsMethod.addInstructions(insertIdx, callSmali)
        if (gotoAfterDynIdx != null && gotoAfterDynIdx < insertIdx) {
            settingsMethod.addInstructions(gotoAfterDynIdx, callSmali)
        }
    }

    // 4. Strip Compose tooling markers removed by R8 in F-Droid 2.0+ (safe when applied standalone)
    val markerTargets = mutableListOf<String>()
    classDefForEach { cls ->
        if (cls.type.startsWith("Lapp/fdroidbackends/")) {
            val hasMarker = cls.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    ref?.definingClass == "Landroidx/compose/runtime/ComposerKt;" &&
                        (ref.name == "sourceInformationMarkerStart" || ref.name == "sourceInformationMarkerEnd")
                } == true
            }
            if (hasMarker) markerTargets.add(cls.type)
        }
    }
    for (type in markerTargets) {
        val mutableCls = mutableClassDefBy(type)
        for (method in mutableCls.methods) {
            val impl = method.implementation ?: continue
            val mInsns = impl.instructions
            for (i in mInsns.indices.reversed()) {
                val ref = (mInsns[i] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (ref.definingClass == "Landroidx/compose/runtime/ComposerKt;" &&
                    (ref.name == "sourceInformationMarkerStart" || ref.name == "sourceInformationMarkerEnd")
                ) {
                    method.removeInstruction(i)
                }
            }
        }
    }
}
