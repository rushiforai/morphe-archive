package app.voidhack.patches.applemusic.appearance

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.voidhack.patches.applemusic.shared.appleMusicBytecodePatch
import app.voidhack.patches.applemusic.shared.appleMusicCompatibility
import app.voidhack.patches.applemusic.shared.appleMusicFontExtension
import app.voidhack.patches.applemusic.shared.enableSettingsEntry
import app.voidhack.patches.applemusic.shared.settingsStrings
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val FONT_CONTROLLER = "Lapp/voidhack/extension/applemusic/font/FontController;"

private val customFontResources = settingsStrings("font", "voidhack_custom_font")

private object SfTypefaceBuild : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Landroid/graphics/Typeface;",
    filters = listOf(
        string("wght"),
        string("opsz"),
    ),
    custom = { method, _ ->
        method.parameterTypes.size == 4 &&
            method.parameterTypes[0] == "Landroid/content/Context;"
    },
)

private object SfLetterSpacing : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "F",
    filters = listOf(
        string("getSfLetterSpacing(): calculated letter spacing is null. This should never happen!"),
    ),
    custom = { method, _ ->
        method.parameterTypes.size == 5 &&
            method.parameterTypes[0] == "Landroid/content/Context;"
    },
)

private object SfTextViewApply : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = "Landroid/widget/TextView;",
            name = "setTypeface",
            returnType = "V",
        ),
        methodCall(
            definingClass = "Landroid/widget/TextView;",
            name = "setLetterSpacing",
            returnType = "V",
        ),
    ),
    custom = { method, _ ->
        method.parameterTypes.size == 5 &&
            method.parameterTypes[0] == "Landroid/widget/TextView;"
    },
)

@Suppress("unused")
val customFontPatch = appleMusicBytecodePatch(
    name = "Custom font",
    description = "Replaces Apple Music's font across views, Compose screens, and lyrics using imported .ttf/.otf/.ttc files or system fonts, with optional SF Pro Latin preservation and per-scope settings.",
) {
    category("Appearance")
    dependsOn(appleMusicFontExtension)

    dependsOn(customFontResources)
    compatibleWith(appleMusicCompatibility)

    execute {
        // The SF spacing diagnostic identifies the typography class even after obfuscation.
        val fontClass = SfLetterSpacing.classDef
        val spacingMethod = SfLetterSpacing.method
        val buildMethod = SfTypefaceBuild.match(fontClass).method
        val applyMethod = SfTextViewApply.match(fontClass).method
        val origBuildName = buildMethod.name
        val origBuildAccess = buildMethod.accessFlags
        val buildDesc = buildMethod.parameterTypes.joinToString("")
        val nativeBuildName = "voidhackNativeBuildTypeface"
        buildMethod.name = nativeBuildName

        val buildWrapper = ImmutableMethod(
            fontClass.type,
            origBuildName,
            buildMethod.parameters,
            "Landroid/graphics/Typeface;",
            origBuildAccess,
            null,
            null,
            MutableMethodImplementation(5),
        ).toMutable()
        buildWrapper.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p3}, ${fontClass.type}->$nativeBuildName($buildDesc)Landroid/graphics/Typeface;
                move-result-object v0
                invoke-static {p0, v0}, $FONT_CONTROLLER->resolveTypeface(Landroid/content/Context;Landroid/graphics/Typeface;)Landroid/graphics/Typeface;
                move-result-object v0
                return-object v0
            """,
        )
        fontClass.methods.add(buildWrapper)

        // Wrap the SF letter-spacing calculator.
        val origSpacingName = spacingMethod.name
        val origSpacingAccess = spacingMethod.accessFlags
        val spacingDesc = spacingMethod.parameterTypes.joinToString("")
        val nativeSpacingName = "voidhackNativeLetterSpacing"
        spacingMethod.name = nativeSpacingName

        val spacingWrapper = ImmutableMethod(
            fontClass.type,
            origSpacingName,
            spacingMethod.parameters,
            "F",
            origSpacingAccess,
            null,
            null,
            MutableMethodImplementation(6),
        ).toMutable()
        spacingWrapper.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p4}, ${fontClass.type}->$nativeSpacingName($spacingDesc)F
                move-result v0
                invoke-static {p0, v0}, $FONT_CONTROLLER->adjustLetterSpacing(Landroid/content/Context;F)F
                move-result v0
                return v0
            """,
        )
        fontClass.methods.add(spacingWrapper)

        // Tag lyrics TextViews in ThreadLocal scope.
        val origApplyName = applyMethod.name
        val origApplyAccess = applyMethod.accessFlags
        val applyDesc = applyMethod.parameterTypes.joinToString("")
        val nativeApplyName = "voidhackNativeApplyTextView"
        applyMethod.name = nativeApplyName

        val applyWrapper = ImmutableMethod(
            fontClass.type,
            origApplyName,
            applyMethod.parameters,
            "V",
            origApplyAccess,
            null,
            null,
            MutableMethodImplementation(6),
        ).toMutable()
        applyWrapper.addInstructions(
            0,
            """
                invoke-static {p0}, $FONT_CONTROLLER->enterTextView(Landroid/widget/TextView;)V
                invoke-static/range {p0 .. p4}, ${fontClass.type}->$nativeApplyName($applyDesc)V
                invoke-static {}, $FONT_CONTROLLER->exitTextView()V
                return-void
            """,
        )
        fontClass.methods.add(applyWrapper)

        enableSettingsEntry("customFont")
    }
}
