/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/3579
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Ported to RVX by lavinhoque33, 2026-10-15.
 * Modified by lavin33, 2026-12-04.
 * Custom font file support inspired by Morphe's Custom font patch:
 * https://github.com/MorpheApp/morphe-patches/pull/3673
 */

package app.morphe.patches.youtube.layout.font

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.anyInstruction
import app.morphe.patcher.literal
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.layout.font.CUSTOM_FONT_EXTENSION_CLASS
import app.morphe.patches.shared.layout.font.FontEnumTypefaceFingerprint
import app.morphe.patches.shared.layout.font.FontResourceLoaderFingerprint
import app.morphe.patches.shared.layout.font.hookFontEnumTypeface
import app.morphe.patches.shared.layout.font.hookFontResourceLoader
import app.morphe.patches.shared.layout.font.hookPlatformTypefaces
import app.morphe.patches.shared.litho.context.conversionContextPatch
import app.morphe.patches.shared.textcomponent.hookTextComponent
import app.morphe.patches.shared.textcomponent.textComponentPatch
import app.morphe.patches.youtube.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patches.youtube.utils.extension.hooks.applicationInitHook
import app.morphe.patches.youtube.utils.extension.sharedExtensionPatch
import app.morphe.patches.youtube.utils.patch.PatchList.FORCE_SYSTEM_FONT
import app.morphe.patches.youtube.utils.playservice.is_21_32_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_45_or_greater
import app.morphe.patches.youtube.utils.playservice.versionCheckPatch
import app.morphe.patches.youtube.utils.settings.ResourceUtils.addPreference
import app.morphe.patches.youtube.utils.settings.settingsPatch
import app.morphe.util.Utils.printWarn
import app.morphe.util.getReference
import app.morphe.util.insertLiteralOverride
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val EXTENSION_CLASS = "Lapp/morphe/extension/youtube/patches/ForceSystemFontPatch;"
private val marqueeFlags = setOf(45819518L, 45820017L, 45830793L, 45837796L, 45837797L, 45857745L)

private object MarqueeFlags : Fingerprint(
    filters = listOf(anyInstruction(*marqueeFlags.map { literal(it) }.toTypedArray()))
)

private const val TYPEFACE = "Landroid/graphics/Typeface;"
private const val MARQUEE_ROLE_HOOK = "$EXTENSION_CLASS->getMarqueeRoleTypeface(I)$TYPEFACE"

@Suppress("unused")
val forceSystemFontPatch = bytecodePatch(
    name = FORCE_SYSTEM_FONT.title,
    description = FORCE_SYSTEM_FONT.summary,
) {
    dependsOn(
        sharedExtensionPatch,
        settingsPatch,
        versionCheckPatch,
        conversionContextPatch,
        textComponentPatch,
    )

    compatibleWith(COMPATIBILITY_YOUTUBE)

    execute {
        addPreference(
            arrayOf(
                "PREFERENCE_SCREEN: GENERAL",
                "SETTINGS: FORCE_SYSTEM_FONT",
                "SETTINGS: CUSTOM_FONT_FILE",
                "SETTINGS: CUSTOM_FONT_RESET"
            ),
            FORCE_SYSTEM_FONT
        )

        // The font is chosen before any view is created. The hook goes after the extension context
        // hook, which is at index 0.
        applicationInitHook.fingerprint.method.addInstruction(
            1,
            "invoke-static { p0 }, $CUSTOM_FONT_EXTENSION_CLASS->initialize(Landroid/content/Context;)V"
        )
        hookPlatformTypefaces()

        // Typeface registry does not exist before 21.32.
        if (is_21_32_or_greater) {
            hookTypefaceRegistry()
            val methods = MarqueeFlags.matchAll().map { it.method }.distinct()
            methods.forEach { method ->
                val instructions = method.implementation!!.instructions
                for (i in instructions.indices.reversed()) {
                    val flag = (instructions[i] as? WideLiteralInstruction)?.wideLiteral ?: continue
                    if (flag in marqueeFlags) method.insertLiteralOverride(i, "$EXTENSION_CLASS->useMarquee(Z)Z")
                }
            }
            if (methods.isNotEmpty()) addPreference(arrayOf("SETTINGS: RESTORE_OLD_YOUTUBE_FONT"))
        }

        // The Marquee heading and formatted-run paths are present in 21.45.90 and 21.49.128.
        if (is_21_45_or_greater) {
            hookMarqueeTypography()
            hookElementsMarqueeFontProvider()
            hookTextComponent(EXTENSION_CLASS, "restoreElementsHeadingWeight")
        }

        hookFontResourceLoader(
            FontResourceLoaderFingerprint.method,
            "$EXTENSION_CLASS->getSystemTypeface(Landroid/content/Context;II)$TYPEFACE"
        )

        hookFontEnumTypeface(
            FontEnumTypefaceFingerprint.method,
            "$EXTENSION_CLASS->getSystemTypeface(Ljava/lang/Enum;I)$TYPEFACE"
        )
    }
}

private fun BytecodePatchContext.hookElementsMarqueeFontProvider() {
    val provider = ElementsMarqueeFontProviderFingerprint.methodOrNull
    // One scratch local is enough; the resolver's four input registers must fit invoke-static.
    val locals = provider?.implementation?.registerCount?.minus(6) ?: 0
    if (provider == null || AccessFlags.STATIC.isSet(provider.accessFlags) || locals !in 1..10) {
        printWarn("Force system font: Elements formatted font provider not supported; keeping its requested weights.")
        return
    }

    val hook = "$EXTENSION_CLASS->getElementsMarqueeHeadlineTypeface(Ljava/lang/String;IZLjava/lang/String;)$TYPEFACE"
    provider.addInstructionsWithLabels(
        0,
        """
            invoke-static { p2, p3, p4, p5 }, $hook
            move-result-object v0
            if-eqz v0, :original
            return-object v0
        """,
        ExternalLabel("original", provider.getInstruction(0)),
    )
}

private fun BytecodePatchContext.hookMarqueeTypography() {
    val registry = TypefaceRegistryFingerprint.methodOrNull
    val role = TypographyRoleFingerprint.methodOrNull
    val legacyWeight = role?.let { it.implementation?.instructions?.roleField(", fontWeight=", it.definingClass) }
    val marqueeWeight = role?.let { it.implementation?.instructions?.roleField(", marqueeWeight=", it.definingClass) }
    if (registry == null || legacyWeight == null || marqueeWeight == null) {
        printWarn("Force system font: Marquee typography roles not found; keeping the requested font weights.")
        return
    }

    val native = NativeMarqueeTypographyFingerprint.methodOrNull
    if (native == null || !native.hookNativeMarqueeTypography(registry, legacyWeight, marqueeWeight)) {
        printWarn("Force system font: native Marquee resolver not supported; keeping its requested font weights.")
    }

    val elements = ElementsMarqueeTypographyFingerprint.methodOrNull
    if (elements == null || !elements.hookElementsMarqueeTypography(registry, legacyWeight, marqueeWeight)) {
        printWarn("Force system font: Elements Marquee resolver not supported; keeping its requested font weights.")
    }
}

private fun List<Instruction>.roleField(marker: String, owner: String): FieldReference? {
    val index = indexOfFirst { it.getReference<StringReference>()?.string == marker }
    if (index < 0) return null

    // The toString appends the marker, then reads the associated field.
    return getOrNull(index + 2)?.takeIf { it.opcode == Opcode.IGET }
        ?.getReference<FieldReference>()?.takeIf { it.definingClass == owner && it.type == "I" }
}

private fun MutableMethod.hookNativeMarqueeTypography(
    registry: MethodReference,
    legacyWeight: FieldReference,
    marqueeWeight: FieldReference,
): Boolean {
    val code = implementation?.instructions ?: return false
    val lookupIndex = code.marqueeLookup(registry, familyOffset = 1) ?: return false
    val call = code[lookupIndex] as RegisterRangeInstruction

    val tokenRead = code.subList(0, lookupIndex).lastOrNull {
        it.getReference<FieldReference>() == marqueeWeight
    } as? TwoRegisterInstruction ?: return false
    val result = code.getOrNull(lookupIndex + 1)?.asOpcode<OneRegisterInstruction>(Opcode.MOVE_RESULT_OBJECT)
        ?: return false
    val returnValue = code.getOrNull(lookupIndex + 2)?.asOpcode<OneRegisterInstruction>(Opcode.RETURN_OBJECT)
        ?: return false
    if (tokenRead.opcode != Opcode.IGET || tokenRead.registerA != call.startRegister + 3 ||
        result.registerA != returnValue.registerA || result.registerA in call.startRegister until call.startRegister + 6
    ) {
        return false
    }

    val scratch = result.registerA
    val token = tokenRead.registerB
    if (scratch !in 0..15 || scratch == token) return false

    addInstructionsWithLabels(
        lookupIndex,
        """
            iget v$scratch, v$token, $legacyWeight
            invoke-static { v$scratch }, $MARQUEE_ROLE_HOOK
            move-result-object v$scratch
            if-eqz v$scratch, :original
            return-object v$scratch
        """,
        ExternalLabel("original", code[lookupIndex]),
    )
    return true
}

private fun MutableMethod.hookElementsMarqueeTypography(
    registry: MethodReference,
    legacyWeight: FieldReference,
    marqueeWeight: FieldReference,
): Boolean {
    if (parameterTypes[2] != legacyWeight.definingClass) return false

    val code = implementation?.instructions ?: return false
    val lookupIndex = code.marqueeLookup(registry, familyOffset = 2) ?: return false
    val weightIndex = code.indexOfFirst {
        it.opcode == Opcode.IGET && it.getReference<FieldReference>() == marqueeWeight
    }
    if (weightIndex < 2 || weightIndex >= lookupIndex) return false

    val token = (code[weightIndex] as TwoRegisterInstruction).registerB
    val hookIndex = weightIndex - 1
    val tokenCheck = code[hookIndex].asOpcode<OneRegisterInstruction>(Opcode.IF_EQZ) ?: return false
    val axesCheck = code[hookIndex - 1].asOpcode<BuilderOffsetInstruction>(Opcode.IF_EQZ) ?: return false
    val call = code[lookupIndex] as RegisterRangeInstruction
    if (tokenCheck.registerA != token ||
        (axesCheck as OneRegisterInstruction).registerA != call.startRegister + 5
    ) {
        return false
    }

    // On the no-token path, pass the same category and heavy flag as the stock legacy resolver.
    val fallbackIndex = axesCheck.target.location.index
    val flagCopy = code.getOrNull(fallbackIndex)?.asOpcode<TwoRegisterInstruction>(Opcode.MOVE)
    val legacyTokenIndex = fallbackIndex + if (flagCopy == null) 0 else 1
    val legacyTokenCheck = code.getOrNull(legacyTokenIndex)?.asOpcode<BuilderOffsetInstruction>(Opcode.IF_EQZ)
        ?: return false
    val legacyWeightRead = code.getOrNull(legacyTokenIndex + 1)
    if ((legacyTokenCheck as OneRegisterInstruction).registerA != token ||
        legacyWeightRead?.opcode != Opcode.IGET || legacyWeightRead.getReference<FieldReference>() != legacyWeight
    ) {
        return false
    }

    val legacyCall = code.getOrNull(legacyTokenCheck.target.location.index)
        ?.asOpcode<FiveRegisterInstruction>(Opcode.INVOKE_STATIC) ?: return false
    val resolver = legacyCall.getReference<MethodReference>() ?: return false
    if (resolver.definingClass != definingClass || resolver.returnType != "I" ||
        resolver.parameterTypes != listOf("I", "Z") ||
        (flagCopy != null && flagCopy.registerA != legacyCall.registerD)
    ) {
        return false
    }

    val category = legacyCall.registerC
    val heavy = flagCopy?.registerB ?: legacyCall.registerD
    // v0 is dead on the verified Marquee block, including its final return, once the axes are selected.
    val scratch = 0
    val exit = code.getOrNull(lookupIndex + 2)?.asOpcode<BuilderOffsetInstruction>(Opcode.GOTO) ?: return false
    val returnValue = code.getOrNull(exit.target.location.index)?.asOpcode<OneRegisterInstruction>(Opcode.RETURN_OBJECT)
        ?: return false
    if (scratch == category || scratch == heavy || scratch in call.startRegister until call.startRegister + 6 ||
        returnValue.registerA == scratch || code.subList(hookIndex, lookupIndex).any { instruction ->
            (instruction is OneRegisterInstruction && instruction.registerA == scratch) ||
                (instruction is TwoRegisterInstruction && instruction.registerB == scratch) ||
                (instruction is BuilderOffsetInstruction &&
                    instruction.target.location.index !in hookIndex..lookupIndex)
        }
    ) {
        return false
    }

    addInstructionsWithLabels(
        hookIndex,
        """
            if-eqz v$token, :no_token
            iget v$scratch, v$token, $legacyWeight
            goto :resolve
            :no_token
            invoke-static { v$category, v$heavy }, $resolver
            move-result v$scratch
            :resolve
            invoke-static { v$scratch }, $MARQUEE_ROLE_HOOK
            move-result-object v$scratch
            if-eqz v$scratch, :original
            return-object v$scratch
        """,
        ExternalLabel("original", code[hookIndex]),
    )
    return true
}

private fun List<Instruction>.marqueeLookup(registry: MethodReference, familyOffset: Int): Int? =
    indices.singleOrNull { index ->
        val call = this[index].asOpcode<RegisterRangeInstruction>(Opcode.INVOKE_VIRTUAL_RANGE)
            ?: return@singleOrNull false
        val family = getOrNull(index - familyOffset)?.asOpcode<OneRegisterInstruction>(Opcode.CONST_4)
            ?: return@singleOrNull false
        call.registerCount == 6 && call.getReference<MethodReference>() == registry &&
            family.registerA == call.startRegister + 2 && (family as NarrowLiteralInstruction).narrowLiteral == 4
    }

private inline fun <reified T : Instruction> Instruction.asOpcode(expected: Opcode): T? =
    (this as? T)?.takeIf { opcode == expected }

private fun BytecodePatchContext.hookTypefaceRegistry() {
    val fingerprint = TypefaceRegistryFingerprint
    val registry = fingerprint.methodOrNull
    val familyName = registry?.getInstruction<Instruction>(fingerprint.instructionMatches.last().index)
        ?.getReference<MethodReference>()
    val locals = registry?.implementation?.registerCount?.minus(6) ?: 0
    if (registry == null || familyName == null || locals !in 1..10) {
        printWarn("Force system font: typeface registry not supported; keeping its original fonts.")
        return
    }

    val registryHook = "$EXTENSION_CLASS->getRegistryTypeface(Ljava/lang/String;IILjava/lang/String;)$TYPEFACE"
    registry.addInstructionsWithLabels(
        0,
        """
            invoke-static { p2 }, $familyName
            move-result-object v0
            invoke-static { v0, p3, p4, p5 }, $registryHook
            move-result-object v0
            if-eqz v0, :original
            return-object v0
        """,
        ExternalLabel("original", registry.getInstruction(0))
    )

    val ready = Fingerprint(
        definingClass = registry.definingClass,
        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
        returnType = "Z",
        parameters = listOf("Landroid/content/Context;", "I")
    ).methodOrNull

    // This registry method has no free local. The family parameter dies at the first stock reset of that register.
    val readyCode = ready?.implementation?.instructions
    val familyRegister = ready?.implementation?.registerCount?.minus(1) ?: -1
    val resetIndex = readyCode?.indexOfFirst {
        it.opcode == Opcode.CONST_4 && (it as OneRegisterInstruction).registerA == familyRegister &&
                (it as NarrowLiteralInstruction).narrowLiteral == 0
    } ?: -1
    if (ready == null || resetIndex < 0 || familyRegister !in 0..15) {
        if (is_21_45_or_greater) {
            printWarn("Force system font: typeface readiness hook not found; keeping stock font load timing.")
        }
        return
    }

    // Formatted text queries readiness before choosing between an immediate span and an asynchronous font load.
    val readyHook = "$EXTENSION_CLASS->isRegistryTypefaceAvailable(Ljava/lang/String;)Z"
    ready.addInstructionsWithLabels(
        resetIndex,
        """
            invoke-static { p2 }, $familyName
            move-result-object p2
            invoke-static { p2 }, $readyHook
            move-result p2
            if-eqz p2, :original
            return p2
        """,
        ExternalLabel("original", ready.getInstruction(resetIndex))
    )
}
