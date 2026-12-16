/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/3579
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Ported to RVX by lavinhoque33, 2026-10-15.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.patches.youtube.layout.font

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * Typeface registry lookup: context, font type, weight, style, font settings.
 */
internal object TypefaceRegistryFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Landroid/graphics/Typeface;",
    parameters = listOf("Landroid/content/Context;", "I", "I", "I", "Ljava/lang/String;"),
    filters = listOf(
        // Font provider lookup: context, weight, style, font settings.
        methodCall(
            opcode = Opcode.INVOKE_INTERFACE,
            parameters = listOf("Landroid/content/Context;", "I", "I", "Ljava/lang/String;"),
            returnType = "Landroid/graphics/Typeface;"
        ),
        // Registry fallback maps the numeric provider to its family name.
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("I"),
            returnType = "Ljava/lang/String;"
        )
    )
)

/** Typography token that records both the legacy and Marquee weights. */
internal object TypographyRoleFingerprint : Fingerprint(
    name = "toString",
    strings = listOf(", fontWeight=", ", marqueeWeight=", ", marqueeVariationSettings="),
)

// 21.45 includes an extra ROND axis on some roles. These two tuples are shared by both versions.
private val marqueeRoleAxes = listOf(
    "'opsz' 24, 'wdth' 25, 'wght' 600",
    "'opsz' 24, 'wdth' 100, 'wght' 400",
)

/** Native text appearance resolver: context, appearance resource ID. */
internal object NativeMarqueeTypographyFingerprint : Fingerprint(
    returnType = "Landroid/graphics/Typeface;",
    parameters = listOf("Landroid/content/Context;", "I"),
    strings = marqueeRoleAxes,
)

/** Elements typestack resolver: context, family, optional typography token, size, heavy. */
internal object ElementsMarqueeTypographyFingerprint : Fingerprint(
    returnType = "Landroid/graphics/Typeface;",
    parameters = listOf("Landroid/content/Context;", "I", "L", "I", "Z"),
    strings = marqueeRoleAxes,
)

/** Elements font provider used by individual formatted-text runs, without a typography token. */
internal object ElementsMarqueeFontProviderFingerprint : Fingerprint(
    returnType = "Landroid/graphics/Typeface;",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;", "I", "Z", "Ljava/lang/String;"),
    strings = listOf("YouTubeMarquee"),
    filters = listOf(methodCall(opcode = Opcode.INVOKE_VIRTUAL, name = "startsWith")),
)

/**
 * ResourcesCompat font resource loader: context, resource id, value, style, callback, flags.
 */
internal object FontResourceLoaderFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Landroid/graphics/Typeface;",
    parameters = listOf("Landroid/content/Context;", "I", "Landroid/util/TypedValue;", "I", "L", "Z", "Z"),
    strings = listOf("Font resource ID #0x")
)

/**
 * Typeface of the YouTube Sans and Roboto font enum: context, style.
 */
internal object FontEnumTypefaceFingerprint : Fingerprint(
    classFingerprint = Fingerprint(
        strings = listOf("YOUTUBE_SANS_REGULAR", "ROBOTO_REGULAR")
    ),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Landroid/graphics/Typeface;",
    parameters = listOf("Landroid/content/Context;", "I")
)
