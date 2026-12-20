/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5578
 * Modified for bin0culars-patches.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.bin0culars.patches.reddit.layout.theme

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.anyInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal const val EXTENSION_CLASS = "Lapp/bin0culars/extension/reddit/ThemePatch;"

// Set at the start of execute; 2026.50.0+ splits each palette into stateful and immutable subclasses.
internal var hasImmutablePalettes = false

internal object NeutralPaletteToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    strings = listOf(
        "Neutral(background=",
        ", backgroundCanvas=",
        ", backgroundContainerStrong=",
        ", backgroundHovered=",
        ", backgroundStrong=",
        ", backgroundWeak=",
    ),
)

internal fun neutralPaletteType(): String {
    val classDef = NeutralPaletteToStringFingerprint.matchAll(1..2).first().originalClassDef
    return if (hasImmutablePalettes) classDef.superclass!! else classDef.type
}

internal class NeutralPaletteConstructorFingerprint(paletteClass: String) :
    Fingerprint(
        definingClass = paletteClass,
        name = "<init>",
        returnType = "V",
        parameters = List(25) { "J" },
    )

internal class UpstreamThemeHookFingerprint(paletteClass: String) :
    Fingerprint(
        definingClass = paletteClass,
        name = "<init>",
        returnType = "V",
        filters = listOf(methodCall(definingClass = "Lapp/morphe/extension/reddit/patches/ThemePatch;")),
    )

internal object SecondaryPaletteToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    strings = listOf("Secondary(background=", ", backgroundHovered=", ", backgroundSelected="),
)

// Before 2026.50.0 R8 merged other palettes into this class with a trailing int discriminator.
internal class SecondaryPaletteConstructorFingerprint(paletteClass: String) :
    Fingerprint(
        definingClass = paletteClass,
        name = "<init>",
        returnType = "V",
        parameters = List(7) { "J" } + if (hasImmutablePalettes) listOf() else listOf("I"),
    )

private object ProfileHeaderColorsToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    strings = listOf("ProfileHeaderColors(displayName=", ", bannerBackground=", ", collapsedTopAppBarBackground="),
)

internal object ProfileHeaderColorsConstructorFingerprint : Fingerprint(
    classFingerprint = ProfileHeaderColorsToStringFingerprint,
    name = "<init>",
    returnType = "V",
    parameters = List(9) { "J" },
)

private object ProfileBannerBoxFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("profile_banner_box"),
)

internal object ProfileBannerGradientFingerprint : Fingerprint(
    classFingerprint = ProfileBannerBoxFingerprint,
    returnType = "V",
    parameters = listOf("L", "L", "I"),
    filters = listOf(
        literal(0.1f),
        methodCall(
            smali = "Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;",
            location = MatchAfterWithin(3),
        ),
        fieldAccess(opcode = Opcode.SGET_WIDE, type = "J", location = MatchAfterWithin(5)),
        literal(0.9f),
        methodCall(
            smali = "Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;",
            location = MatchAfterWithin(3),
        ),
        fieldAccess(opcode = Opcode.SGET_WIDE, type = "J", location = MatchAfterWithin(5)),
    ),
)

internal object ModToolHighlightBackgroundFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/mod/tools/screen/",
    returnType = "V",
    strings = listOf("mod_tool_item"),
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_INTERFACE, parameters = listOf(), returnType = "Z"),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, MatchAfterWithin(3)),
        methodCall(
            definingClass = { neutralPaletteType() },
            parameters = listOf(),
            returnType = "J",
            location = MatchAfterWithin(15),
        ),
        opcode(Opcode.MOVE_RESULT_WIDE, MatchAfterImmediately()),
    ),
)

internal object CommunityDrawerOnCreateViewFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/screens/drawer/community/CommunityDrawerScreen;",
    returnType = "Landroid/view/View;",
    parameters = listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;"),
    filters = listOf(
        methodCall(definingClass = "Lcom/reddit/screen/BaseScreen;", returnType = "Landroid/view/View;"),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
    ),
)

internal object ProfileAboutInflateFingerprint : Fingerprint(
    filters = listOf(
        resourceLiteral(ResourceType.LAYOUT, "profile_account"),
        methodCall(
            smali = "Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;",
            location = MatchAfterWithin(3),
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
    ),
)

internal object CommunityAboutWidgetInflateFingerprint : Fingerprint(
    returnType = "L",
    parameters = listOf("Landroid/view/ViewGroup;", "I"),
    filters = listOf(
        resourceLiteral(ResourceType.LAYOUT, "widget_rule_v2"),
        resourceLiteral(ResourceType.LAYOUT, "widget_header_v2"),
        methodCall(
            parameters = listOf("Landroid/view/ViewGroup;", "I", "Landroid/view/ViewGroup;", "Z"),
            returnType = "Landroid/view/View;",
        ),
    ),
)

internal object CommunityAboutDividerFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/screens/about/SubredditAboutScreen;",
    returnType = "Landroid/view/View;",
    parameters = listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;"),
    filters = listOf(
        resourceLiteral(ResourceType.ATTR, "rdt_horizontal_divider_listing_large_drawable"),
        methodCall(
            parameters = listOf("Landroid/content/Context;", "I"),
            returnType = "Landroid/graphics/drawable/Drawable;",
            location = MatchAfterWithin(3),
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
    ),
)

internal object LegacyOptionSheetFrameFingerprint : Fingerprint(
    returnType = "Landroid/view/View;",
    parameters = listOf("Landroid/view/View;"),
    filters = listOf(
        resourceLiteral(ResourceType.LAYOUT, "bottomsheet_frame"),
        resourceLiteral(ResourceType.ID, "bottomsheet_frame"),
        methodCall(
            smali = "Landroid/view/View;->findViewById(I)Landroid/view/View;",
            location = MatchAfterWithin(3),
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
    ),
)

internal object SheetBackgroundFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/ui/sheet/BottomSheetLayout;",
    name = "setSheetBackground",
    returnType = "V",
    parameters = listOf("Landroid/graphics/drawable/Drawable;"),
)

internal object SheetIndicatorConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/ui/sheet/SheetIndicatorView;",
    name = "<init>",
    parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;", "I"),
    filters = listOf(
        methodCall(smali = "Landroid/content/Context;->getColor(I)I"),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        methodCall(
            smali = "Landroid/graphics/drawable/GradientDrawable;->setColor(I)V",
            location = MatchAfterWithin(3),
        ),
    ),
)

internal sealed class LogoFingerprint(val drawableName: String) :
    Fingerprint(
        filters = listOf(
            resourceLiteral(ResourceType.DRAWABLE, drawableName),
        ),
    )

internal object BrandFullColorLogoFingerprint : LogoFingerprint("icon_brand_full_color")

internal object SnooLogoFingerprint : LogoFingerprint("icon_snoo_logo")

internal object SearchSnooLogoFingerprint : LogoFingerprint("icon_global_search_snoo")

internal object ThemeDelegateOnCreateFingerprint : Fingerprint(
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        string("RedditThemeDelegate.onPreCreate"),
        methodCall(definingClass = "Landroid/content/Context;", name = "setTheme"),
    ),
)

internal object IsAccentSupportedFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "isAccentSupported",
    returnType = "Z",
    parameters = listOf(),
)

internal object IsPatchIncludedFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "isPatchIncluded",
    returnType = "Z",
    parameters = listOf(),
)

internal object ColorPaletteFingerprint : Fingerprint(
    name = "<clinit>",
    returnType = "V",
    filters = listOf(
        literal(0xFFF7F8FDL),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("J"),
            returnType = "J",
            location = MatchAfterWithin(3),
        ),
        literal(0xFF1870F4L),
        literal(0xFFFF4500L),
    ),
)

internal object BrandColorsToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    filters = listOf(
        string("Brand(background="),
    ),
)

internal class BrandColorGetterFingerprint(paletteClass: String) :
    Fingerprint(
        definingClass = paletteClass,
        isStatic = false,
        returnType = "J",
        parameters = listOf(),
        filters = listOf(
            anyInstruction(
                methodCall(name = "getValue", returnType = "Ljava/lang/Object;"),
                fieldAccess(opcode = Opcode.IGET_WIDE, definingClass = "this"),
            ),
            opcode(Opcode.RETURN_WIDE),
        ),
    )

internal object PrimaryColorsToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    filters = listOf(
        methodCall(
            opcodes = listOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE),
            definingClass = "this",
            parameters = listOf(),
            returnType = "J",
        ),
        string("Primary(background="),
    ),
)

internal object ImmutablePrimaryColorsToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_WIDE,
            definingClass = "this",
        ),
        string("Primary(background="),
    ),
)

internal object ImmutablePrimaryColorGetterFingerprint : Fingerprint(
    classFingerprint = ImmutablePrimaryColorsToStringFingerprint,
    isStatic = false,
    returnType = "J",
    parameters = listOf(),
    filters = listOf(
        fieldAccess(reference = { ImmutablePrimaryColorsToStringFingerprint.instructionMatches.first().fieldReference }),
        opcode(Opcode.RETURN_WIDE, location = MatchAfterImmediately()),
    ),
)

private fun tabIndicatorColorFilter() = anyInstruction(
    methodCall(opcode = Opcode.INVOKE_VIRTUAL, parameters = listOf(), returnType = "J"),
    methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf("L", "L", "Z"), returnType = "J"),
)

internal object TabIndicatorFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("I", "L", "L", "Z"),
    filters = listOf(
        tabIndicatorColorFilter(),
        opcode(Opcode.MOVE_RESULT_WIDE, location = MatchAfterImmediately()),
        tabIndicatorColorFilter(),
        opcode(Opcode.MOVE_RESULT_WIDE, location = MatchAfterImmediately()),
        literal(1.0f),
        literal(2.0f),
    ),
)

private val themeButtonColorFilters = listOf(
    methodCall(opcode = Opcode.INVOKE_VIRTUAL, parameters = listOf(), returnType = "J"),
    opcode(Opcode.MOVE_RESULT_WIDE, location = MatchAfterImmediately()),
    // +2 for ThemePatch's hook after the selected move-result-wide.
    methodCall(
        opcode = Opcode.INVOKE_VIRTUAL,
        parameters = listOf(),
        returnType = "J",
        location = MatchAfterWithin(10),
    ),
    opcode(Opcode.MOVE_RESULT_WIDE, location = MatchAfterImmediately()),
)

internal object ThemeBottomNavButtonColorFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    filters = listOf(string("bottom_nav_button")) + themeButtonColorFilters + listOf(
        methodCall(opcode = Opcode.INVOKE_DIRECT, name = "<init>"),
        opcode(Opcode.CONST, location = MatchAfterImmediately()),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            returnType = "Landroidx/compose/runtime/internal/a;",
            location = MatchAfterImmediately(),
        ),
    ),
)

internal class ThemeBottomNavButtonLabelFingerprint(labelClass: String) :
    Fingerprint(
        definingClass = labelClass,
        name = "invoke",
        returnType = "Ljava/lang/Object;",
        parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
        filters = themeButtonColorFilters,
    )

internal object ThemeTopTabContentColorFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, parameters = listOf(), returnType = "J"),
        opcode(Opcode.MOVE_RESULT_WIDE, location = MatchAfterImmediately()),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            parameters = listOf(),
            returnType = "J",
            location = MatchAfterWithin(8),
        ),
        opcode(Opcode.MOVE_RESULT_WIDE, location = MatchAfterImmediately()),
        // +2 for ThemePatch's hook after the selected move-result-wide.
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            parameters = listOf(),
            returnType = "J",
            location = MatchAfterWithin(10),
        ),
        opcode(Opcode.MOVE_RESULT_WIDE, location = MatchAfterImmediately()),
        methodCall(definingClass = "Lcom/reddit/ui/compose/ds/TabSize;", returnType = "F"),
    ),
)

internal object TopAppBarNavigationIconFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string("main_top_app_bar_navigation_icon"),
        resourceLiteral(ResourceType.STRING, "community_menu_icon_content_description"),
        methodCall(
            opcode = Opcode.INVOKE_STATIC_RANGE,
            parameters = listOf("L", "Ljava/lang/String;", "L", "J", "Z", "L", "I", "I"),
            returnType = "V",
        ),
    ),
)

internal object NavigationAvatarRingFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    filters = listOf(
        literal(28f),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("L", "F"),
            returnType = "L",
            location = MatchAfterImmediately(),
        ),
        // 2026.50.0+ gets the palette with a getter, which is further away.
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            parameters = listOf(),
            returnType = "J",
            location = MatchAfterWithin(10),
        ),
        opcode(Opcode.MOVE_RESULT_WIDE, location = MatchAfterImmediately()),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("L", "J", "L"),
            returnType = "L",
            location = MatchAfterWithin(2),
        ),
    ),
)
