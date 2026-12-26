/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.document
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import org.w3c.dom.Element

// AMOLED palette. Base surfaces are true black; elevated surfaces stay slightly
// lifted so sheets, popups and bubbles remain distinguishable on black.
private const val BLACK = "#ff000000"
private const val ELEVATED = "#ff121212"

/** Shared by headers and the bottom navigation bar: true AMOLED black so top bar blends seamlessly. */
private const val BAR = BLACK
private const val ELEVATED_2 = "#ff1a1a1a"
private const val BUBBLE = "#ff1f1f1f"
private const val PRESSED = "#ff1c1c1c"
private const val SELECTED = "#ff171717"
private const val SELECTED_ALT = "#ff262626"
private const val DIVIDER_SUBTLE = "#1affffff"
private const val DIVIDER_REGULAR = "#24ffffff"

/** Legacy `Dark_*` colors, referenced by `ThemeDefault.Dark`. */
private val legacyDarkColors = mapOf(
    // Page, list and header surfaces.
    "Dark_PrimaryBackgroundColor" to BLACK,
    "Dark_StoryPrimaryBackgroundColor" to BLACK,
    "Dark_CSCPrimaryBackground" to BLACK,
    "Dark_TimelinePrimaryBackgroundColor" to BLACK,
    "Dark_TabBackgroundColor" to BLACK,
    "Dark_FooterBackgroundColor" to BLACK,
    "Dark_ChatBarBackgroundColor" to BLACK,
    "Dark_HeaderStartColor" to BAR,
    "Dark_HeaderEndColor" to BAR,
    "Dark_HeaderFormColor" to BAR,
    "Dark_HeaderFormChatThemeColor" to BAR,
    "Dark_ProfileHeaderSolidColor" to BAR,
    "Dark_ActionBarInAppBrowserColor" to BAR,
    "Dark_BgEmoji" to BLACK,
    "Dark_indicator_bg_color" to BLACK,
    "Dark_feed_ads_footer_bg_color" to BLACK,
    "Dark_bg_feed_link" to ELEVATED,
    // Elevated surfaces.
    "Dark_BottomNav" to BAR,
    "Dark_ItemBackgroundPinChat" to BLACK,
    "Dark_SearchBackgroundColor" to BUBBLE,
    "Dark_PopupBackgroundColor" to ELEVATED_2,
    "Dark_PopupBackgroundShadowColor" to ELEVATED,
    "Dark_CSCSecondaryBackground" to ELEVATED_2,
    "Dark_BannerBackgroundColor1" to ELEVATED_2,
    "Dark_BannerBackgroundColor2" to ELEVATED_2,
    "Dark_BannerRemindSetPassBackupBG" to ELEVATED_2,
    "Dark_bg_bottom_sheet_suggestion_sticker" to ELEVATED,
    // Received chat bubbles.
    "Dark_ReceiverBubbleChatNormal" to BUBBLE,
    "Dark_ReceiverBubbleChatAdmin" to BUBBLE,
    "Dark_ReceiverBubbleChatHighlight" to BUBBLE,
    "Dark_ReceiverBubbleChatJump" to BUBBLE,
    "Dark_ReceiverBubbleChatSearch" to BUBBLE,
    "Dark_ReceiverBubbleChatSecret" to BUBBLE,
    "Dark_ReceiverBubbleChatPressed" to PRESSED,
)

/** Z-design semantic tokens, defined in `BaseThemeDefault.Dark` only. */
private val zdesignDarkTokens = mapOf(
    "layer_background" to BLACK,
    "layer_background_subtle" to BLACK,
    "layer_background_pressed" to PRESSED,
    "layer_background_selected" to SELECTED,
    "layer_background_selected_alt" to SELECTED_ALT,
    "layer_container" to ELEVATED,
    "layer_container_selected" to SELECTED_ALT,
    "header_white_container" to BAR,
    "header_blue_container" to BAR,
    "zstyle_header_background" to BAR,
    "zstyle_header_tabs_background" to BAR,
    "popover_container" to ELEVATED_2,
    "popover_menu_background" to ELEVATED_2,
    "bgCSC_Background" to BLACK,
    "bgCSC_ReceivedBubble_Normal" to BUBBLE,
    "social_background" to BLACK,
    "divider_subtle" to DIVIDER_SUBTLE,
    "divider_regular" to DIVIDER_REGULAR,
)

internal val amoledThemeResourcePatch = patch {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)

    execute {
        document("res/values/colors.xml").use { document ->
            val colors = document.getElementsByTagName("color")
            val found = mutableSetOf<String>()
            for (i in 0 until colors.length) {
                val color = colors.item(i) as Element
                val name = color.getAttribute("name")
                color.textContent = legacyDarkColors[name] ?: continue
                found += name
            }
            val missing = legacyDarkColors.keys - found
            check(missing.isEmpty()) { "Missing Zalo dark colors: $missing" }
        }

        document("res/values/styles.xml").use { document ->
            val styles = document.getElementsByTagName("style")
            val style = (0 until styles.length).map { styles.item(it) as Element }
                .single { it.getAttribute("name") == "BaseThemeDefault.Dark" }
            val items = style.getElementsByTagName("item")
            val found = mutableSetOf<String>()
            for (i in 0 until items.length) {
                val item = items.item(i) as Element
                val name = item.getAttribute("name")
                item.textContent = zdesignDarkTokens[name] ?: continue
                found += name
            }
            val missing = zdesignDarkTokens.keys - found
            check(missing.isEmpty()) { "Missing Zalo dark theme tokens: $missing" }

            // ZdesignThemeDefault.Dark defines pinned-row background (`list_item_background_pinned` = @color/ng90, #212121),
            // which painted pinned chats like My Documents dark grey instead of true AMOLED black (Issue #107).
            val zdesignStyle = (0 until styles.length).map { styles.item(it) as Element }
                .firstOrNull { it.getAttribute("name") == "ZdesignThemeDefault.Dark" }
            if (zdesignStyle != null) {
                val zItems = zdesignStyle.getElementsByTagName("item")
                for (i in 0 until zItems.length) {
                    val item = zItems.item(i) as Element
                    if (item.getAttribute("name") == "list_item_background_pinned") {
                        item.textContent = BLACK
                    }
                }
            }
        }
    }
}

private const val ZOM_BACKGROUND = "Lcom/zing/zalo/zinstant/zom/properties/ZOMBackground;"
private val ZINSTANT_COLOR_FIELDS = setOf("mColor", "mPressedColor")

/** Native layout results deliver Zinstant backgrounds through this setter. */
private object ZinstantBackgroundUpdateFingerprint : Fingerprint(
    definingClass = ZOM_BACKGROUND,
    name = "updateData",
    returnType = "V",
)

/** Cached Zinstant layouts are restored through this deserializer. */
private object ZinstantBackgroundZarcelFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/zinstant/zom/properties/ZOMBackground__Zarcel;",
    name = "createFromSerialized",
    returnType = "V",
)

private const val REMAP = "$AMOLED_THEME->zinstantBackground(I)I"

private const val BUNDLE = "Landroid/os/Bundle;"

/** 1:1 call screen: root `addView(call_backgroundTheme picture)`, followed by the video container. */
private object ZmInCallOnCreateFingerprint : Fingerprint(
    definingClass = "Lzm/voip/ui/incall/ZmInCallActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf(BUNDLE),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET, name = "call_backgroundTheme", type = "I"),
        methodCall(definingClass = "Landroid/view/ViewGroup;", name = "addView",
            parameters = listOf("Landroid/view/View;"), location = MatchAfterWithin(25)),
        fieldAccess(opcode = Opcode.SGET, name = "call_videoCallLayout", type = "I",
            location = MatchAfterWithin(5)),
    ),
)

/** Group call screen: root `setBackgroundResource(incall_actvitiy_background)` while it is still empty. */
private object GroupCallOnCreateFingerprint : Fingerprint(
    definingClass = "Lzm/voip/ui/incall/GroupCallActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf(BUNDLE),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET, name = "call_main_frame", type = "I"),
        fieldAccess(opcode = Opcode.SGET, name = "incall_actvitiy_background", type = "I",
            location = MatchAfterWithin(3)),
        methodCall(definingClass = "Landroid/view/View;", name = "setBackgroundResource",
            location = MatchAfterImmediately()),
    ),
)

@Suppress("unused")
val amoledThemePatch = patch(
    name = "True-Black OLED Static Theme",
    description = "[Opt-In] • Static resource-level True-Black #000000 dark mode backgrounds with subtly lifted sheets/bubbles and optional pure-black call screen",
    default = false,
) {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)
    category("04 · Appearance & Layout")
    dependsOn(amoledThemeResourcePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        check(ZinstantBackgroundUpdateFingerprint.matchAll(1..1).size == 1)
        check(ZinstantBackgroundZarcelFingerprint.matchAll(1..1).size == 1)
        check(ZmInCallOnCreateFingerprint.matchAll(1..1).size == 1)
        check(GroupCallOnCreateFingerprint.matchAll(1..1).size == 1)
        registerApplied(PatchId.AMOLED_DARK_THEME)
        // updateData(II...): p1 = color, p2 = pressed color. The method has no
        // spare locals, so remap the parameters in place before they are stored.
        val update = ZinstantBackgroundUpdateFingerprint.method
        check(update.parameterTypes.take(2).map { it.toString() } == listOf("I", "I"))
        update.addInstructions(0, """
            invoke-static {p1}, $REMAP
            move-result p1
            invoke-static {p2}, $REMAP
            move-result p2
        """)

        // createFromSerialized: remap the freshly read value before it is stored.
        // Later stores to the same fields only normalize a sentinel and are left alone.
        val zarcel = ZinstantBackgroundZarcelFingerprint.method
        val instructions = zarcel.implementation!!.instructions.toList()
        val stores = instructions.indices.filter { index ->
            val field = (instructions[index] as? ReferenceInstruction)?.reference as? FieldReference
            index > 0 && instructions[index - 1].opcode == Opcode.MOVE_RESULT &&
                instructions[index].opcode == Opcode.IPUT && field != null &&
                field.definingClass == ZOM_BACKGROUND && field.name in ZINSTANT_COLOR_FIELDS
        }
        check(stores.size == 2) { "Expected two Zinstant background color stores, found ${stores.size}" }
        stores.asReversed().forEach { index ->
            val register = (instructions[index] as OneRegisterInstruction).registerA
            zarcel.addInstructions(index, """
                invoke-static {v$register}, $REMAP
                move-result v$register
            """)
        }

        // Call screens: insert a dark scrim above the background layers, below video and controls.
        ZmInCallOnCreateFingerprint.let {
            val addView = it.instructionMatches[1]
            val call = addView.getInstruction<FiveRegisterInstruction>()
            check(call.registerC < 16 && call.registerD < 16) { "addView registers out of invoke range" }
            it.method.addInstruction(addView.index + 1,
                "invoke-static {v${call.registerC}, v${call.registerD}}, " +
                    "$AMOLED_THEME->dimCallBackground(Landroid/view/ViewGroup;Landroid/view/View;)V")
            registerHooks(PatchId.AMOLED_DARK_THEME, it.method)
        }
        GroupCallOnCreateFingerprint.let {
            val setBackground = it.instructionMatches[2]
            val root = setBackground.getInstruction<FiveRegisterInstruction>().registerC
            check(root < 16) { "setBackgroundResource register out of invoke range" }
            it.method.addInstruction(setBackground.index + 1,
                "invoke-static {v$root}, $AMOLED_THEME->dimCallBackground(Landroid/view/ViewGroup;)V")
            registerHooks(PatchId.AMOLED_DARK_THEME, it.method)
        }

        registerHooks(PatchId.AMOLED_DARK_THEME, update, zarcel)

        attachZaxorSettings("attachCallBackground")
    }
}
