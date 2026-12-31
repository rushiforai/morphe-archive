package dev.materialtidal.patches.tidal.theme.font

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.addFreeRegisters
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import dev.materialtidal.patches.shared.COMPATIBILITY_TIDAL
import dev.materialtidal.patches.shared.EXPRESSIVE_FONT_ENGINE_CLASS
import dev.materialtidal.patches.shared.EXTENSION_PATH
import dev.materialtidal.patches.shared.MATERIAL_YOU_CONFIG_CLASS

private val FONT_FAMILY_CHOICES = mapOf(
    "Google Sans Rounded" to "google_sans_rounded",
    "System default" to "system",
    "Sans-Serif (Roboto)" to "sans_serif",
    "Serif" to "serif",
    "Monospace" to "monospace",
    "Custom font file (.ttf/.otf)" to "custom",
    "TIDAL original (Nationale)" to "tidal",
)

private fun fontChoiceToCode(choice: String?): Int = when (choice) {
    "tidal" -> 0
    "system" -> 1
    "sans_serif" -> 2
    "serif" -> 3
    "monospace" -> 4
    "custom" -> 5
    "google_sans_rounded" -> 6
    else -> throw PatchException("Invalid fontFamily option value: $choice")
}

private fun copyBundledFontAsset(resourcePath: String, targetAssetPath: String) {
    val stream = object {}.javaClass.classLoader?.getResourceAsStream(resourcePath)
        ?: throw PatchException("Bundled font resource not found: $resourcePath")
    val outFile = app.morphe.patcher.patch.resourceFile(targetAssetPath, copy = false)
    outFile.parentFile?.mkdirs()
    stream.use { input ->
        outFile.outputStream().use { output ->
            input.copyTo(output)
        }
    }
}

private fun replaceFontEngineMethod(
    engineClass: MutableClass,
    methodName: String,
    registerCount: Int,
    smali: String,
) {
    val oldMethod = engineClass.methods.singleOrNull { it.name == methodName }
        ?: throw PatchException("Font engine stub not found: $EXPRESSIVE_FONT_ENGINE_CLASS->$methodName")

    val newMethod = ImmutableMethod(
        engineClass.type,
        oldMethod.name,
        oldMethod.parameters.map { ImmutableMethodParameter(it.type, it.annotations, it.name) },
        oldMethod.returnType,
        oldMethod.accessFlags,
        oldMethod.annotations,
        oldMethod.hiddenApiRestrictions,
        MutableMethodImplementation(registerCount),
    ).toMutable()

    newMethod.addInstructionsWithLabels(0, smali.trimIndent())
    engineClass.methods.remove(oldMethod)
    engineClass.methods.add(newMethod)
}

@Suppress("unused")
val customFontPatch = patch(
    name = "Custom & system fonts",
    description = "Replaces TIDAL's font with Google Sans Rounded (default), the system font, Roboto, Serif, Monospace, or a custom .ttf/.otf file.",
    default = true,
) {
    category("Theme")
    compatibleWith(COMPATIBILITY_TIDAL)

    extendWith(EXTENSION_PATH)

    val fontFamilyOption by stringOption(
        key = "fontFamily",
        default = "google_sans_rounded",
        values = FONT_FAMILY_CHOICES,
        title = "Font family",
        description = "Font to use; defaults to bundled Google Sans Rounded, or choose System default / a custom .ttf/.otf file.",
        required = true,
    )

    val customFontPathOption by stringOption(
        key = "customFontPath",
        default = "",
        title = "Custom font file path",
        description = "Path to a .ttf/.otf file when Font family is Custom font file (e.g. /sdcard/Download/Inter.ttf).",
        required = false,
    )

    val preserveMonospaceOption by booleanOption(
        key = "preserveMonospace",
        default = true,
        title = "Preserve monospace font",
        description = "Keep monospace styling for technical specs, timers, and code labels.",
        required = true,
    )

    execute {
        // 1. Configure MaterialYouConfig font marker & defaults.
        val configClass = mutableClassDefBy(MATERIAL_YOU_CONFIG_CLASS)
        configClass.methods.single { it.name == "isCustomFontPatchInstalled" }.returnEarly(true)
        configClass.methods.single { it.name == "defaultFontFamily" }
            .returnEarly(fontChoiceToCode(fontFamilyOption))
        configClass.methods.single { it.name == "defaultCustomFontPath" }
            .returnEarly(customFontPathOption?.trim().orEmpty())
        configClass.methods.single { it.name == "defaultFontPreserveMonospace" }
            .returnEarly(preserveMonospaceOption ?: true)

        // 2. Populate Compose FontFamily native helpers on ExpressiveFontEngine.
        val fontEngineClass = mutableClassDefBy(EXPRESSIVE_FONT_ENGINE_CLASS)
        replaceFontEngineMethod(
            fontEngineClass,
            "nativeGetComposeDefault",
            registerCount = 2,
            """
                sget-object v0, Landroidx/compose/ui/text/font/FontFamily;->Companion:Landroidx/compose/ui/text/font/FontFamily${'$'}Companion;
                invoke-virtual { v0 }, Landroidx/compose/ui/text/font/FontFamily${'$'}Companion;->getDefault()Landroidx/compose/ui/text/font/SystemFontFamily;
                move-result-object v0
                return-object v0
            """,
        )
        replaceFontEngineMethod(
            fontEngineClass,
            "nativeGetComposeSansSerif",
            registerCount = 2,
            """
                sget-object v0, Landroidx/compose/ui/text/font/FontFamily;->Companion:Landroidx/compose/ui/text/font/FontFamily${'$'}Companion;
                invoke-virtual { v0 }, Landroidx/compose/ui/text/font/FontFamily${'$'}Companion;->getSansSerif()Landroidx/compose/ui/text/font/GenericFontFamily;
                move-result-object v0
                return-object v0
            """,
        )
        replaceFontEngineMethod(
            fontEngineClass,
            "nativeGetComposeSerif",
            registerCount = 2,
            """
                sget-object v0, Landroidx/compose/ui/text/font/FontFamily;->Companion:Landroidx/compose/ui/text/font/FontFamily${'$'}Companion;
                invoke-virtual { v0 }, Landroidx/compose/ui/text/font/FontFamily${'$'}Companion;->getSerif()Landroidx/compose/ui/text/font/GenericFontFamily;
                move-result-object v0
                return-object v0
            """,
        )
        replaceFontEngineMethod(
            fontEngineClass,
            "nativeGetComposeMonospace",
            registerCount = 2,
            """
                sget-object v0, Landroidx/compose/ui/text/font/FontFamily;->Companion:Landroidx/compose/ui/text/font/FontFamily${'$'}Companion;
                invoke-virtual { v0 }, Landroidx/compose/ui/text/font/FontFamily${'$'}Companion;->getMonospace()Landroidx/compose/ui/text/font/GenericFontFamily;
                move-result-object v0
                return-object v0
            """,
        )
        replaceFontEngineMethod(
            fontEngineClass,
            "nativeCreateComposeFontFamily",
            registerCount = 2,
            """
                invoke-static { p0 }, Landroidx/compose/ui/text/font/AndroidTypeface_androidKt;->FontFamily(Landroid/graphics/Typeface;)Landroidx/compose/ui/text/font/FontFamily;
                move-result-object v0
                return-object v0
            """,
        )
        replaceFontEngineMethod(
            fontEngineClass,
            "nativeGetComposeFontWeight",
            registerCount = 2,
            """
                check-cast p0, Landroidx/compose/ui/text/font/FontWeight;
                invoke-virtual { p0 }, Landroidx/compose/ui/text/font/FontWeight;->getWeight()I
                move-result v0
                return v0
            """,
        )

        // 2b. Bundle Google Sans Rounded variable font + OFL 1.1 license into APK assets.
        copyBundledFontAsset("fonts/google_sans_rounded.ttf", "assets/fonts/google_sans_rounded.ttf")
        copyBundledFontAsset("fonts/OFL-GoogleSansRounded.txt", "assets/fonts/OFL-GoogleSansRounded.txt")

        // 3. Hook Compose FontFamilyResolverImpl.resolve-DPcqOEQ right after interceptFontFamily,
        //    preserving FontWeight (p2) and FontStyle (p3) so variable fonts resolve true weights.
        ComposeFontFamilyResolverFingerprint.matchSingle().method.let { m ->
            val (cloned, added) = m.addFreeRegisters(3)
            val baseReg = cloned.implementation!!.registerCount - 3
            val savedWeightReg = baseReg + 1
            val savedStyleReg = baseReg + 2
            val p0After = cloned.p0Register - 3
            cloned.addInstructions(
                added,
                """
                    move-object/from16 v$savedWeightReg, v${p0After + 2}
                    move/from16 v$savedStyleReg, v${p0After + 3}
                """.trimIndent(),
            )
            val callIdx = cloned.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_INTERFACE &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Landroidx/compose/ui/text/font/PlatformResolveInterceptor;" &&
                            it.name == "interceptFontFamily"
                    } == true
            }
            if (callIdx < 0 || callIdx + 1 >= cloned.instructions.size) {
                throw PatchException("Missing interceptFontFamily call in ${cloned.definingClass}.${cloned.name}")
            }
            val moveInsn = cloned.getInstruction(callIdx + 1)
            if (moveInsn.opcode != Opcode.MOVE_RESULT_OBJECT) {
                throw PatchException("Expected move-result-object after interceptFontFamily in ${cloned.definingClass}.${cloned.name}")
            }
            val familyReg = (moveInsn as OneRegisterInstruction).registerA
            cloned.addInstructions(
                callIdx + 2,
                """
                    move-object/from16 v$baseReg, v$familyReg
                    invoke-static/range { v$baseReg .. v$savedStyleReg }, $EXPRESSIVE_FONT_ENGINE_CLASS->interceptComposeFontFamily(Ljava/lang/Object;Ljava/lang/Object;I)Ljava/lang/Object;
                    move-result-object v$familyReg
                    check-cast v$familyReg, Landroidx/compose/ui/text/font/FontFamily;
                """.trimIndent(),
            )
        }

        // 4. Hook ResourcesCompat.loadFont (static 9-arg) to intercept XML/bundled font loads
        //    while invoking FontCallback.callbackSuccessAsync when a callback is supplied.
        ResourcesCompatLoadFontFingerprint.matchSingle().method.let { m ->
            val p0 = m.p0Register
            if (p0 < 4) {
                throw PatchException("Need >= 4 local registers in ResourcesCompat.loadFont, got p0=$p0")
            }
            val resReg = p0 + 1       // Resources
            val idReg = p0 + 3        // int id
            val styleReg = p0 + 4     // int style
            val callbackReg = p0 + 5  // FontCallback
            val handlerReg = p0 + 6   // Handler
            m.addInstructionsWithLabels(
                0,
                """
                    move-object/from16 v0, v$resReg
                    move/from16 v1, v$idReg
                    move/from16 v2, v$styleReg
                    invoke-static { v0, v1, v2 }, $EXPRESSIVE_FONT_ENGINE_CLASS->interceptResourceFont(Landroid/content/res/Resources;II)Landroid/graphics/Typeface;
                    move-result-object v0
                    if-eqz v0, :mt_orig_load_font
                    move-object/from16 v1, v$callbackReg
                    if-eqz v1, :mt_ret_font
                    move-object/from16 v2, v$handlerReg
                    invoke-virtual { v1, v0, v2 }, Landroidx/core/content/res/ResourcesCompat${'$'}FontCallback;->callbackSuccessAsync(Landroid/graphics/Typeface;Landroid/os/Handler;)V
                    :mt_ret_font
                    return-object v0
                    :mt_orig_load_font
                    nop
                """.trimIndent(),
            )
        }

        // 5. Hook AppCompatTextHelper.updateTypefaceAndStyle so XML TextViews update their typeface.
        AppCompatTextHelperUpdateTypefaceFingerprint.matchSingle().method.let { m ->
            val (cloned, added) = m.addFreeRegisters(1)
            val saveReg = cloned.implementation!!.registerCount - 1
            val thisAfterPrologue = cloned.p0Register - 1
            cloned.addInstructions(
                added,
                "move-object/from16 v$saveReg, v$thisAfterPrologue",
            )
            val retIndices = cloned.instructions.withIndex()
                .filter { it.index > added && it.value.opcode == Opcode.RETURN_VOID }
                .map { it.index }
                .sortedDescending()
            if (retIndices.isEmpty()) {
                throw PatchException("No return-void found in ${cloned.definingClass}.${cloned.name}")
            }
            for (retIdx in retIndices) {
                cloned.replaceInstruction(
                    retIdx,
                    "invoke-static/range { v$saveReg .. v$saveReg }, $EXPRESSIVE_FONT_ENGINE_CLASS->onAppCompatTextHelperUpdated(Ljava/lang/Object;)V",
                )
                cloned.addInstructions(retIdx + 1, "return-void")
            }
        }
    }
}
