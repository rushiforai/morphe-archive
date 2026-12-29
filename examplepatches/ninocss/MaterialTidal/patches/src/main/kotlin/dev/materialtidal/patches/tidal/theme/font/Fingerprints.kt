package dev.materialtidal.patches.tidal.theme.font

import app.morphe.patcher.Fingerprint

internal object ComposeFontFamilyResolverFingerprint : Fingerprint(
    definingClass = "Landroidx/compose/ui/text/font/FontFamilyResolverImpl;",
    name = "resolve-DPcqOEQ",
    parameters = listOf(
        "Landroidx/compose/ui/text/font/FontFamily;",
        "Landroidx/compose/ui/text/font/FontWeight;",
        "I",
        "I",
    ),
    returnType = "Landroidx/compose/runtime/State;",
)

internal object ResourcesCompatLoadFontFingerprint : Fingerprint(
    definingClass = "Landroidx/core/content/res/ResourcesCompat;",
    name = "loadFont",
    parameters = listOf(
        "Landroid/content/Context;",
        "Landroid/content/res/Resources;",
        "Landroid/util/TypedValue;",
        "I",
        "I",
        "Landroidx/core/content/res/ResourcesCompat\$FontCallback;",
        "Landroid/os/Handler;",
        "Z",
        "Z",
    ),
    returnType = "Landroid/graphics/Typeface;",
)

internal object AppCompatTextHelperUpdateTypefaceFingerprint : Fingerprint(
    definingClass = "Landroidx/appcompat/widget/AppCompatTextHelper;",
    name = "updateTypefaceAndStyle",
    parameters = listOf(
        "Landroid/content/Context;",
        "Landroidx/appcompat/widget/TintTypedArray;",
    ),
    returnType = "V",
)
