/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/3673
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Ported to RVX by lavinhoque33, 2026-12-19.
 * Written by lavin33, 2026-12-04.
 */

package app.morphe.patches.shared.layout.font

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.util.getReference
import app.morphe.util.matchAllMethodIndicesForEach
import app.morphe.util.registersUsed
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal const val CUSTOM_FONT_EXTENSION_CLASS = "Lapp/morphe/extension/shared/patches/font/CustomFontPatch;"

/**
 * Text without a font of its own uses the default typefaces, whose fields are final and cannot be
 * replaced, so the app reads them through the extension. The system also uses the default typeface
 * for a font family that it does not have, so the app creates the typefaces of font families
 * through the extension too.
 */
internal fun BytecodePatchContext.hookPlatformTypefaces() {
    DefaultTypefaceReadFingerprint.matchAllMethodIndicesForEach { index ->
        val instruction = getInstruction<OneRegisterInstruction>(index)
        val getter = defaultTypefaceGetters.getValue(instruction.getReference<FieldReference>()!!.name)

        replaceInstruction(
            index,
            "invoke-static { }, $CUSTOM_FONT_EXTENSION_CLASS->$getter()$TYPEFACE_TYPE"
        )
        addInstruction(index + 1, "move-result-object v${instruction.registerA}")
    }

    FamilyTypefaceCreateFingerprint.matchAllMethodIndicesForEach { index ->
        val instruction = getInstruction(index)
        val (familyRegister, styleRegister) = instruction.registersUsed
        val invoke = if (instruction is RegisterRangeInstruction) {
            "invoke-static/range { v$familyRegister .. v$styleRegister }"
        } else {
            "invoke-static { v$familyRegister, v$styleRegister }"
        }

        replaceInstruction(
            index,
            "$invoke, $CUSTOM_FONT_EXTENSION_CLASS->createTypeface(Ljava/lang/String;I)$TYPEFACE_TYPE"
        )
    }
}

/**
 * Lets the extension replace the typeface of a font resource, which a bundled font such as YouTube Sans
 * is loaded from. The hook receives the context, the font resource id and the style, and returns the
 * typeface to use, or null to load the bundled font.
 *
 * @param loader The font resource loader: context, resource id, value, style, callback, flags.
 * @param hook The hook method, `(Landroid/content/Context;II)Landroid/graphics/Typeface;`.
 */
internal fun BytecodePatchContext.hookFontResourceLoader(loader: MutableMethod, hook: String) {
    loader.apply {
        val callbackSuccessMethod = Fingerprint(
            definingClass = parameterTypes[4].toString(),
            returnType = "V",
            parameters = listOf(TYPEFACE_TYPE),
            custom = { method, _ ->
                !AccessFlags.ABSTRACT.isSet(method.accessFlags)
            }
        ).originalMethod

        addInstructionsWithLabels(
            0,
            """
                invoke-static { p0, p1, p3 }, $hook
                move-result-object v0
                if-eqz v0, :original
                if-eqz p4, :callback_done
                invoke-virtual { p4, v0 }, $callbackSuccessMethod
                :callback_done
                return-object v0
            """,
            ExternalLabel("original", getInstruction(0))
        )
    }
}

/**
 * Lets the extension replace the typeface of the font enum of the app.
 *
 * @param typefaceMethod The typeface method of the enum: context, style.
 * @param hook The hook method, `(Ljava/lang/Enum;I)Landroid/graphics/Typeface;`.
 */
internal fun hookFontEnumTypeface(typefaceMethod: MutableMethod, hook: String) {
    typefaceMethod.addInstructionsWithLabels(
        0,
        """
            invoke-static { p0, p2 }, $hook
            move-result-object v0
            if-eqz v0, :original
            return-object v0
        """,
        ExternalLabel("original", typefaceMethod.getInstruction(0))
    )
}
