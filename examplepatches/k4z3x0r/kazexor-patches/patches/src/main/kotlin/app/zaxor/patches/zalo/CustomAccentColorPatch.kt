/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchFirst
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.anyInstruction
import app.morphe.patcher.checkCast
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.decode
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element

// Accent color: at build time every brand-blue color literal in Zalo's themes, drawables and
// layouts becomes a reference to an overridable color resource, and the on-accent foregrounds that
// share global white tokens get their own zaxor_* colors (defaults equal the originals). At runtime
// the extension builds a tiny resources.arsc with the user's colors for exactly the colors listed in
// the baked spec, and attaches it to Zalo's Resources with a ResourcesLoader (Android 11+).

private const val ACTION_BAR = "Lcom/zing/zalo/zview/actionbar/ActionBar;"
private const val ACTION_BAR_MENU = "Lcom/zing/zalo/zview/actionbar/ActionBarMenu;"
private const val ACTION_BAR_MENU_ITEM = "Lcom/zing/zalo/zview/actionbar/ActionBarMenuItem;"
private const val CHAT_VIEW = "Lcom/zing/zalo/ui/chat/ChatView;"
private const val CHAT_HEADER_BUTTON = "Lcom/zing/zalo/ui/chat/actionbar/ChatViewActionBarButton;"
private const val ZDS_ACTION_BAR = "Lcom/zing/zalo/zdesign/component/header/ZdsActionBar;"
private const val ZALO_WEB_VIEW = "Lcom/zing/zalo/ui/zviews/ZaloWebView;"
private const val MINIMIZABLE_ACTION_BAR = "Lcom/zing/zalo/zview/actionbar/MinimizableActionBar;"
private const val ROBOTO_TEXT_VIEW = "Lcom/zing/zalo/ui/widget/RobotoTextView;"
private const val PARSE_COLOR = "Landroid/graphics/Color;->parseColor(Ljava/lang/String;)I"
private const val RED_DOT_IMAGE_BUTTON = "Lcom/zing/zalo/uicomponents/reddot/RedDotImageButton;"
private const val ZOM_IMAGE = "Lcom/zing/zalo/zinstant/zom/node/ZOMImage;"
private const val CHAT_ROW_MSG_INFO = "Lcom/zing/zalo/ui/chat/chatrow/ChatRowMsgInfo;"

/** Indexes of the instructions that some branch, goto or switch case jumps to. */
private fun branchTargets(instructions: List<Instruction>): Set<Int> {
    val addresses = IntArray(instructions.size)
    var address = 0
    instructions.forEachIndexed { index, instruction ->
        addresses[index] = address
        address += instruction.codeUnits
    }
    val byAddress = addresses.withIndex().associate { (index, value) -> value to index }
    val targets = mutableSetOf<Int>()
    instructions.forEachIndexed { index, instruction ->
        if (instruction !is OffsetInstruction) return@forEachIndexed
        val target = addresses[index] + instruction.codeOffset
        val payload = byAddress[target]?.let { instructions[it] }
        if (payload is SwitchPayload) {
            payload.switchElements.forEach { element -> byAddress[addresses[index] + element.offset]?.let { targets += it } }
        } else {
            byAddress[target]?.let { targets += it }
        }
    }
    return targets
}

/** RGB of Zalo's brand blues (literal colors only; references follow their target). */
private val BRAND_RGB = setOf(
    0x0068ff, 0x0085ff, 0x0085fe, 0x1194ff, 0x1194fe, 0x006af5, 0x006eff, 0x00adf4, 0x00bbfa, 0x267aff,
    0x008cff, 0x0077d9, 0x00abff, 0x0091d9, 0x29a5ff, 0x5ca0ff, 0x297eff, 0x005ae0, 0x0045ad, 0x4c8ae5,
    0x66b3ff, 0x4c9dff, 0x5491e7, 0x3295f4, 0x248bc2, 0x1d79bc, 0x4184f2,
    0x1a98fe,
    // Group call bubble icon (ic_outgoing/incoming_group_call_bubble): camera glyph and circles.
    0x3386ff, 0xc0e2ff, 0xe5f0ff,
)

/** Zalo's brand palette, generated from the accent (b55 is where the accent sits). */
private val PALETTE = listOf("b10", "b15", "b20", "b25", "b30", "b40", "b50", "b55", "b60", "b70", "b80", "b85", "b90", "b95", "b100")

/** Light header gradient stops: the legacy layout_action_bar path and the ZDS blue header. */
private val HEADER_START = setOf("Light_HeaderStartColor", "Light_HeaderStartColor_alpha_70", "Light_GCallChatRowBGStart", "header_blue_light_start")
private val HEADER_END = setOf("Light_HeaderEndColor", "Light_HeaderEndColor_alpha_70", "Light_GCallChatRowBGEnd", "header_blue_light_end")

/**
 * Light sent-message bubbles (fills and borders: normal, pressed, jump, search, admin, secret): Zalo's
 * light blues, remapped onto the accent's palette like the brand literals. Dark bubbles are neutral.
 */
private const val LIGHT_SENT_BUBBLE = "Light_SenderBubbleChat"

/** Dedicated foreground colors drawn on the light header. */
private val ON_HEADER = setOf("Light_HeaderTitleColor", "Light_HeaderPrimaryButton")

/** Dedicated primary-button foregrounds (the primary button background is b55 in both themes). */
private val ON_ACCENT = setOf("light_button_primary_text", "light_button_primary_icon", "dark_button_primary_text", "dark_button_primary_icon")

/** New colors for retargeted on-accent foregrounds; the defaults are the original values. */
private val NEW_COLORS = listOf(
    Triple("zaxor_on_header", "@color/wht_a100", "oh"),
    Triple("zaxor_on_header_a60", "@color/wht_a60", "oh"),
    Triple("zaxor_on_header_a70", "@color/wht_a70", "oh"),
    Triple("zaxor_on_header_a90", "@color/wht_a90", "oh"),
    Triple("zaxor_on_accent", "@color/wht_a100", "oa"),
)

/** BaseThemeDefault.Light header/badge foregrounds, retargeted from the global white tokens. */
private val LIGHT_THEME_RETARGETS = mapOf(
    "header_blue_title" to "@color/zaxor_on_header",
    "header_blue_icon_title_1" to "@color/zaxor_on_header",
    "header_blue_icon_title_2" to "@color/zaxor_on_header_a60",
    "header_blue_subtitle" to "@color/zaxor_on_header_a70",
    "header_blue_badge_text" to "@color/zaxor_on_header_a90",
    "badge_content_2" to "@color/zaxor_on_accent",
)

/**
 * The transparent ZDS header shares the header_blue_* tokens but draws over content, so it keeps
 * the values those tokens have in both stock themes.
 */
private val TRANSPARENT_HEADER_PINS = mapOf(
    "middleTitleTextColor" to "?attr/text_on_color",
    "middleTitleIconTintColor" to "?attr/icon_on_color",
    "middleTitleIconTintColor2" to "@color/wht_a60",
    "middleSubtitleTextColor" to "@color/wht_a70",
)

private const val HEADER_BUTTON_STYLE = "ButtonLarge.TertiaryAlpha.ZaxorHeader"

/** Layouts with inline brand literals (noti_custom_call_* are RemoteViews and stay as they are). */
private val LITERAL_LAYOUTS = listOf(
    "base_chat_media_viewer_bottom", "chat_base_image_viewer_bottom", "file_image_viewer_bottom",
    "file_media_viewer_bottom", "layout_image_viewer_feed", "layout_image_viewer_qr_scan",
    "voip_boost_volume_dialog", "event_attendee_bottom_button", "temp_share_via_view",
)

/** Illustrations, logos and the call-screen background keep Zalo's own colors. */
private fun isExcludedDrawable(name: String) = name.startsWith("$") || name.startsWith("img_") ||
    name.startsWith("zds_bil_") || name.startsWith("zds_ffic_") || name.startsWith("zds_oic_") ||
    "_il_" in name || "illus" in name || "logo" in name || name == "incall_actvitiy_background"

private val accentCompatibility = Compatibility(
    name = "Zalo",
    packageName = "com.zing.zalo",
    description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x0068FF,
    targets = listOf(AppTarget(version = "26.12.01", minSdk = 32), AppTarget(version = null, minSdk = 26, isExperimental = true)),
)

/**
 * `il1.a(darkStyle, lightStyle, contexts, firstSetup)`: Zalo's theme funnel, run for the app context
 * in MainApplication.onCreate and for every activity before setContentView. The run after the log
 * string is the color-cache clear: `il1.b.getValue()` (field at index - 1), `check-cast`, `trim(-1)`,
 * then `il1.c` the same way.
 */
private object AccentApplyThemeFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("I", "I", "Ljava/util/ArrayList;", "Z"),
    filters = listOf(
        string("SAVE_SETTING_THEME_SELECTED_POSITION"),
        methodCall(definingClass = "Landroid/content/Context;", name = "setTheme"),
        string("onFirstSetupThemeChanged %d->%d"),
        methodCall(name = "getValue", returnType = "Ljava/lang/Object;"),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        opcode(Opcode.CHECK_CAST, MatchAfterImmediately()),
        methodCall(parameters = listOf("I"), returnType = "V", location = MatchAfterImmediately()),
        opcode(Opcode.SGET_OBJECT, MatchAfterImmediately()),
        methodCall(name = "getValue", returnType = "Ljava/lang/Object;", location = MatchAfterImmediately()),
        string("onThemeChanged to theme %d"),
    ),
)

/** ActionBar.setTitle / setSubtitle: lazily creates the title view and applies the stored color. */
private class ActionBarTextFingerprint(method: String, viewId: String) : Fingerprint(
    definingClass = ACTION_BAR,
    name = method,
    returnType = "V",
    parameters = listOf("Ljava/lang/CharSequence;"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET, name = viewId, type = "I"),
        fieldAccess(opcode = Opcode.IGET, definingClass = ACTION_BAR, type = "I"),
        methodCall(definingClass = "Landroid/widget/TextView;", name = "setTextColor", parameters = listOf("I"),
            location = MatchAfterImmediately()),
    ),
)

private val ActionBarTitleFingerprint = ActionBarTextFingerprint("setTitle", "action_bar_title")
private val ActionBarSubtitleFingerprint = ActionBarTextFingerprint("setSubtitle", "action_bar_subtitle")

/** ActionBarMenu's common item factory: icon set by drawable or resource, then the item is returned. */
private object ActionBarMenuItemFingerprint : Fingerprint(
    definingClass = ACTION_BAR_MENU,
    returnType = ACTION_BAR_MENU_ITEM,
    parameters = listOf("I", "I", "I", "I", "Landroid/graphics/drawable/Drawable;", "I"),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = ACTION_BAR_MENU_ITEM, type = "Landroid/widget/ImageView;"),
        methodCall(definingClass = "Landroid/widget/ImageView;", name = "setImageDrawable"),
        methodCall(definingClass = "Landroid/widget/ImageView;", name = "setImageResource"),
        opcode(Opcode.RETURN_OBJECT),
    ),
)

/** ActionBar.setBackButtonImage(int): ends with `backButton.setImageResource(id)`. */
private object ActionBarBackButtonFingerprint : Fingerprint(
    definingClass = ACTION_BAR,
    name = "setBackButtonImage",
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        methodCall(definingClass = "Landroid/widget/ImageView;", name = "setImageResource"),
        opcode(Opcode.RETURN_VOID, MatchAfterImmediately()),
    ),
)

/**
 * RedDotImageButton's three constructors (super call, state field, init, return). The main tab
 * header builds its search button and inflates its notification bell with this class outside
 * ActionBarMenu's item factory, so those icons are tinted from here.
 */
private object RedDotImageButtonInitFingerprint : Fingerprint(
    definingClass = RED_DOT_IMAGE_BUTTON,
    name = "<init>",
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = "Lcom/androidquery/util/RecyclingImageView;", name = "<init>"),
        fieldAccess(opcode = Opcode.IPUT_OBJECT, definingClass = RED_DOT_IMAGE_BUTTON),
        methodCall(definingClass = RED_DOT_IMAGE_BUTTON, returnType = "V", location = MatchAfterImmediately()),
        opcode(Opcode.RETURN_VOID, MatchAfterImmediately()),
    ),
)

/**
 * ChatView's header styling (`Pb()`): picks the bar background (postfeed, gray `0xFF727D87`, chat
 * theme gradient or the accent `stencil_bg_action_bar`), then on the last three paths sets the title
 * white and the subtitle `0xB4FFFFFF` through `vc(int)`. The match runs from the first bar field read
 * (reused by the hook) through the gray path to its `vc`; the hook finds both `vc` sites by reference.
 */
private object ChatHeaderStyleFingerprint : Fingerprint(
    definingClass = CHAT_VIEW,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = ZDS_ACTION_BAR),
        literal(-0x4b000001),
        literal(-0x8d8279),
        methodCall(definingClass = "Landroid/view/View;", name = "setBackgroundColor", location = MatchAfterImmediately()),
        methodCall(definingClass = ZDS_ACTION_BAR, name = "getMiddleTitleItem"),
        methodCall(definingClass = "Landroid/widget/TextView;", name = "setTextColor", parameters = listOf("I")),
        methodCall(definingClass = CHAT_VIEW, parameters = listOf("I"), returnType = "V", location = MatchAfterImmediately()),
    ),
)

/**
 * ChatView's subtitle color setter (`vc(int)`), the one place the chat subtitle color is set (Pb, the
 * chip-end reset, typing/status chips): gets the subtitle (`a8()` = `ZdsActionBar.getMiddleSubTitleItem()`),
 * returns when null, else `setTextColor(color)` then `return-void`.
 */
private object ChatSubtitleColorFingerprint : Fingerprint(
    definingClass = CHAT_VIEW,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        anyInstruction(
            methodCall(definingClass = ZDS_ACTION_BAR, name = "getMiddleSubTitleItem"),
            methodCall(definingClass = CHAT_VIEW, parameters = emptyList(), returnType = ROBOTO_TEXT_VIEW),
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        methodCall(definingClass = "Landroid/widget/TextView;", name = "setTextColor", parameters = listOf("I")),
        opcode(Opcode.RETURN_VOID, MatchAfterImmediately()),
    ),
)

/**
 * ChatView's subtitle text setter (`tc(CharSequence, rx0)`): the group member count and chips. Starts
 * with the subtitle getter (`a8()`), then hands the text and background to an animated static helper
 * (`a410.a(RobotoTextView, CharSequence, rx0)`); no color is set.
 */
private object ChatSubtitleTextFingerprint : Fingerprint(
    definingClass = CHAT_VIEW,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Ljava/lang/CharSequence;", "L"),
    filters = listOf(
        methodCall(definingClass = CHAT_VIEW, parameters = emptyList(), returnType = ROBOTO_TEXT_VIEW, location = MatchFirst()),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        methodCall(definingClass = "Landroid/text/TextUtils;", name = "isEmpty"),
        methodCall(parameters = listOf(ROBOTO_TEXT_VIEW, "Ljava/lang/CharSequence;", "L"), returnType = "V"),
    ),
)

/**
 * ChatView's subtitle icon setter (`uc(int)`, the disappearing messages countdown or -1 for none):
 * starts with the subtitle getter, then `getDrawable`, `setCompoundDrawables`, `setCompoundDrawablePadding`.
 */
private object ChatSubtitleIconFingerprint : Fingerprint(
    definingClass = CHAT_VIEW,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        methodCall(definingClass = CHAT_VIEW, parameters = emptyList(), returnType = ROBOTO_TEXT_VIEW, location = MatchFirst()),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        methodCall(definingClass = "Landroid/content/Context;", name = "getDrawable"),
        methodCall(name = "setCompoundDrawables"),
        methodCall(definingClass = "Landroid/widget/TextView;", name = "setCompoundDrawablePadding"),
    ),
)

/**
 * ZdsActionBar.setMiddleTitleTextColor / setMiddleSubTitleTextColor: store the color in a field
 * first (`iput p1`; the lazily created views read it), then apply it to the view.
 */
private class ZdsHeaderTextColorFingerprint(method: String) : Fingerprint(
    definingClass = ZDS_ACTION_BAR,
    name = method,
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        opcode(Opcode.IPUT, MatchFirst()),
        methodCall(definingClass = "Landroid/widget/TextView;", name = "setTextColor", parameters = listOf("I")),
    ),
)

private val ZdsTitleColorFingerprint = ZdsHeaderTextColorFingerprint("setMiddleTitleTextColor")
private val ZdsSubtitleColorFingerprint = ZdsHeaderTextColorFingerprint("setMiddleSubTitleTextColor")

/**
 * In-app browser header styling (ZaloWebView `g9()`): ZDS header (`d3.a`) or legacy ActionBar (`I`,
 * inside MinimizableActionBar `Z2`), each with a white-page path (`ActionBarInAppBrowserColor`,
 * status bar request TRUE) and an accent path (`stencil_bg_action_bar`, white text, request FALSE).
 * Matched: the ZDS bar read, the ZDS accent path's `dsp.m(Boolean.FALSE)`, the legacy bar read, and
 * the legacy accent path's `dsp.m(Boolean.FALSE)`; both paths then reach `f6()` and `return-void`.
 */
private object WebHeaderStyleFingerprint : Fingerprint(
    definingClass = ZALO_WEB_VIEW,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = ZALO_WEB_VIEW, location = MatchFirst()),
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = ZDS_ACTION_BAR),
        methodCall(definingClass = ZDS_ACTION_BAR, name = "setMiddleTitleTextColor"),
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = "Ljava/lang/Boolean;", name = "FALSE"),
        methodCall(parameters = listOf("Ljava/lang/Boolean;"), returnType = "V", location = MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = ACTION_BAR),
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = MINIMIZABLE_ACTION_BAR),
        methodCall(definingClass = "Landroid/view/View;", name = "setBackgroundResource"),
        methodCall(definingClass = ACTION_BAR, name = "setSubTitleColor"),
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = "Ljava/lang/Boolean;", name = "FALSE"),
        methodCall(parameters = listOf("Ljava/lang/Boolean;"), returnType = "V", location = MatchAfterImmediately()),
    ),
)

/**
 * ChatViewActionBarButton.setIconDrawable / setIconResId (call, video, menu): set the icon, tint it
 * with `btn_icon_tertiary_alpha` (white), then `e()`, `requestLayout()`, `return-void`.
 */
private class ChatHeaderButtonIconFingerprint(method: String, parameter: String) : Fingerprint(
    definingClass = CHAT_HEADER_BUTTON,
    name = method,
    returnType = "V",
    parameters = listOf(parameter),
    filters = listOf(
        methodCall(definingClass = "Landroid/graphics/drawable/Drawable;", name = "setTint"),
        methodCall(definingClass = CHAT_HEADER_BUTTON, parameters = emptyList(), returnType = "V"),
        methodCall(definingClass = "Landroid/view/View;", name = "requestLayout", location = MatchAfterImmediately()),
        opcode(Opcode.RETURN_VOID, MatchAfterImmediately()),
    ),
)

private val ChatHeaderButtonDrawableFingerprint = ChatHeaderButtonIconFingerprint("setIconDrawable", "Landroid/graphics/drawable/Drawable;")
private val ChatHeaderButtonResIdFingerprint = ChatHeaderButtonIconFingerprint("setIconResId", "I")

/**
 * Zinstant image state update (`k7u.d(pdw)`): copies the node's scale type, then reads
 * `ZOMImage.mTintColor` into the state that is later applied as a SRC_ATOP color filter. The tint of
 * server-driven layouts (Me tab rows) is a literal from the layout, not a resource.
 */
private object ZinstantImageTintFingerprint : Fingerprint(
    returnType = "I",
    filters = listOf(
        checkCast(ZOM_IMAGE),
        fieldAccess(opcode = Opcode.IGET, definingClass = ZOM_IMAGE, name = "mImageScaleType"),
        fieldAccess(opcode = Opcode.IGET, definingClass = ZOM_IMAGE, name = "mTintColor"),
        fieldAccess(opcode = Opcode.IGET, definingClass = ZOM_IMAGE, name = "mPlaceholderColor"),
    ),
)

/**
 * ChatRowMsgInfo's icon draw (centered info rows such as "Group call ended"): the downloaded-icon
 * branch translates the canvas, loads the image holder and draws it with `holder.a(Canvas)`. The
 * avatar-group branch translates too, but draws straight from a register.
 */
private object InfoIconDrawFingerprint : Fingerprint(
    definingClass = CHAT_ROW_MSG_INFO,
    accessFlags = listOf(AccessFlags.PUBLIC), // the ChatRow draw override; the text helpers are final
    returnType = "V",
    parameters = listOf("Landroid/graphics/Canvas;"),
    filters = listOf(
        methodCall(definingClass = "Landroid/graphics/Canvas;", name = "translate"),
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = CHAT_ROW_MSG_INFO, location = MatchAfterImmediately()),
        methodCall(parameters = listOf("Landroid/graphics/Canvas;"), returnType = "V", location = MatchAfterImmediately()),
    ),
)

/**
 * Bottom-tab icon cache (`b4q.d(tab, state, context)`): each case loads the normal and selected
 * icons into a holder; the Messages case is last, then the holder is cached with SparseArray.put.
 * The selected Messages/Contacts/Group/More icons are density bitmaps, so they are tinted here.
 */
private object TabIconFingerprint : Fingerprint(
    returnType = "Landroid/graphics/drawable/Drawable;",
    parameters = listOf("I", "I", "Landroid/content/Context;"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET, name = "icn_tab_contact_o", type = "I"),
        fieldAccess(opcode = Opcode.SGET, name = "icn_tab_message_o", type = "I"),
        methodCall(returnType = "Landroid/graphics/drawable/Drawable;", location = MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IPUT_OBJECT, type = "Landroid/graphics/drawable/Drawable;", location = MatchAfterImmediately()),
        methodCall(definingClass = "Landroid/util/SparseArray;", name = "put"),
    ),
)

/**
 * ZaloLauncherActivity's system-bar state: a null light-status request defaults to false (white
 * icons over the blue header). The run is `Boolean.valueOf(lightNav)`, then `if-eqz lightStatus`.
 */
private object LauncherStatusBarFingerprint : Fingerprint(
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        opcode(Opcode.CHECK_CAST),
        fieldAccess(definingClass = "Lcom/zing/zalo/ui/ZaloLauncherActivity;", name = "Companion"),
        fieldAccess(name = "PrimaryBackgroundColor", type = "I"),
        methodCall(definingClass = "Ljava/lang/Boolean;", name = "valueOf"),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
        methodCall(definingClass = "Ljava/lang/Boolean;", name = "booleanValue", location = MatchAfterImmediately()),
    ),
    custom = { method, _ ->
        method.implementation?.instructions?.any {
            it.opcode == Opcode.CHECK_CAST &&
                (it as ReferenceInstruction).reference.toString() == "Lcom/zing/zalo/ui/ZaloLauncherActivity;"
        } == true
    },
)

/** Media picker HD chip drawable: stroke color 0068FF, then the gray off color. */
private object QualityChipFingerprint : Fingerprint(
    name = "<init>",
    parameters = emptyList(),
    filters = listOf(
        literal(-0xff9701),
        opcode(Opcode.IPUT, MatchAfterImmediately()),
        literal(-0x262627),
    ),
    custom = { _, classDef -> classDef.superclass == "Landroid/graphics/drawable/Drawable;" },
)

/** Feed upload progress bar: progress color 1194FF, then the track color. */
private object FeedProgressFingerprint : Fingerprint(
    name = "<init>",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        literal(-0xee6b01),
        opcode(Opcode.IPUT, MatchAfterImmediately()),
        literal(-0x655b58),
    ),
)

/** Incoming-call notification: the brand title of the RemoteViews is `parseColor("#0068FF")`. */
private object CallNotificationTitleFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET, name = "title_branch", type = "I"),
        string("#0068FF", location = MatchAfterImmediately()),
        methodCall(definingClass = "Landroid/graphics/Color;", name = "parseColor", location = MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        methodCall(definingClass = "Landroid/widget/RemoteViews;", name = "setTextColor", location = MatchAfterImmediately()),
    ),
)

@Suppress("unused")
val customAccentColorPatch = patch(
    name = "Custom accent color",
    description = "Choose Zalo's accent color and light header gradient in Zaxor Settings (Android 11+). " +
        "Buttons, links, tabs, checkmarks and the header follow it, with white or black text picked for contrast. " +
        "Applied after restarting Zalo.",
    default = false,
) {
    compatibleWith(accentCompatibility)
    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.CUSTOM_ACCENT_COLOR)
        val spec = normalizeResources()
        bakeStringStub(ACCENT_COLOR, "spec", spec.entries.joinToString("\n") { "${it.key}=${it.value}" })

        check(AccentApplyThemeFingerprint.matchAll(1..1).size == 1)
        check(ActionBarTitleFingerprint.matchAll(1..1).size == 1)
        check(ActionBarSubtitleFingerprint.matchAll(1..1).size == 1)
        check(ActionBarMenuItemFingerprint.matchAll(1..1).size == 1)
        check(ActionBarBackButtonFingerprint.matchAll(1..1).size == 1)
        check(LauncherStatusBarFingerprint.matchAll(1..1).size == 1)
        check(QualityChipFingerprint.matchAll(1..1).size == 1)
        check(FeedProgressFingerprint.matchAll(1..1).size == 1)
        check(CallNotificationTitleFingerprint.matchAll(1..1).size == 1)
        check(RedDotImageButtonInitFingerprint.matchAll(3..3).size == 3)
        check(ChatHeaderStyleFingerprint.matchAll(1..1).size == 1)
        check(ChatSubtitleColorFingerprint.matchAll(1..1).size == 1)
        check(ChatSubtitleTextFingerprint.matchAll(1..1).size == 1)
        check(ChatSubtitleIconFingerprint.matchAll(1..1).size == 1)
        check(ZdsTitleColorFingerprint.matchAll(1..1).size == 1)
        check(ZdsSubtitleColorFingerprint.matchAll(1..1).size == 1)
        check(WebHeaderStyleFingerprint.matchAll(1..1).size == 1)
        check(ChatHeaderButtonDrawableFingerprint.matchAll(1..1).size == 1)
        check(ChatHeaderButtonResIdFingerprint.matchAll(1..1).size == 1)
        check(ZinstantImageTintFingerprint.matchAll(1..1).size == 1)
        check(TabIconFingerprint.matchAll(1..1).size == 1)
        check(InfoIconDrawFingerprint.matchAll(1..1).size == 1)

        hookThemeFunnel()
        hookActionBar()
        hookHeaderButtons()
        hookChatHeader()
        hookZdsHeaderText()
        hookWebHeader()
        hookZinstantTint()
        hookTabIcons()
        hookInfoIcon()
        hookStatusBar()
        hookLiteralSites()
        attachZaxorSettings("attachAccentColor")
    }
}

/** Attaches the accent loader at the start of il1.a; when newly attached, clears Zalo's color caches. */
private fun hookThemeFunnel() {
    val matches = AccentApplyThemeFingerprint.instructionMatches
    val method = AccentApplyThemeFingerprint.method
    val original = AccentApplyThemeFingerprint.originalMethod.implementation!!.instructions.toList()
    val firstGetter = matches[3]
    val cacheB = original[firstGetter.index - 1]
    check(cacheB.opcode == Opcode.SGET_OBJECT) { "Accent color: theme cache field not found before getValue" }
    val cacheC = matches[7].instruction
    val getter = firstGetter.instruction
    val castType = (matches[5].instruction as ReferenceInstruction).reference.toString()
    val trim = (matches[6].instruction as ReferenceInstruction).reference as MethodReference
    check(trim.parameterTypes.single().toString() == "I")
    val getterOpcode = when (getter.opcode) {
        Opcode.INVOKE_VIRTUAL -> "invoke-virtual"
        Opcode.INVOKE_INTERFACE -> "invoke-interface"
        else -> error("Accent color: unexpected cache getter ${getter.opcode}")
    }
    check(matches[6].instruction.opcode == Opcode.INVOKE_VIRTUAL)
    check(method.implementation!!.registerCount - method.parameterTypes.size >= 2)

    fun clear(field: Instruction) = """
        sget-object v0, ${(field as ReferenceInstruction).reference}
        $getterOpcode {v0}, ${(getter as ReferenceInstruction).reference}
        move-result-object v0
        check-cast v0, $castType
        const/4 v1, -0x1
        invoke-virtual {v0, v1}, $trim
    """.trimIndent()

    val first = method.implementation!!.instructions.first()
    method.addInstructionsWithLabels(0, """
        invoke-static {p2}, $ACCENT_COLOR->onApplyTheme(Ljava/util/ArrayList;)Z
        move-result v0
        if-eqz v0, :zaxor_accent_ready
    """.trimIndent() + "\n" + clear(cacheB) + "\n" + clear(cacheC),
        ExternalLabel("zaxor_accent_ready", first))
    registerHooks(PatchId.CUSTOM_ACCENT_COLOR, method)
}

private fun hookActionBar() {
    // Title/subtitle text color: the hardcoded white defaults follow the on-header color, but only
    // when the bar is drawn with the accent header gradient (media viewers keep their white).
    for ((fingerprint, setter) in listOf(ActionBarTitleFingerprint to "setTitleColor", ActionBarSubtitleFingerprint to "setSubTitleColor")) {
        val load = fingerprint.instructionMatches[1]
        val field = load.getInstruction<ReferenceInstruction>().reference as FieldReference
        val stored = mutableClassDefBy(ACTION_BAR).methods.single {
            it.name == setter && it.parameterTypes == listOf("I")
        }.implementation!!.instructions.first { it.opcode == Opcode.IPUT }
        check(((stored as ReferenceInstruction).reference as FieldReference).name == field.name) {
            "Accent color: ActionBar.${fingerprint.method.name} reads ${field.name}, not the $setter field"
        }
        val register = load.getInstruction<OneRegisterInstruction>().registerA
        val self = fingerprint.method.implementation!!.registerCount - fingerprint.method.parameterTypes.size - 1
        check(register < 16 && self < 16)
        fingerprint.method.addInstructions(load.index + 1, """
            invoke-static {v$self, v$register}, $ACCENT_COLOR->headerTextColor(Landroid/view/View;I)I
            move-result v$register
        """.trimIndent())
        registerHooks(PatchId.CUSTOM_ACCENT_COLOR, fingerprint.method)
    }

    // Menu item icons (search, add, settings...) are bitmaps: tint them on the accent header.
    ActionBarMenuItemFingerprint.let {
        val image = it.instructionMatches[0].getInstruction<ReferenceInstruction>().reference as FieldReference
        val ret = it.instructionMatches[3]
        val item = ret.getInstruction<OneRegisterInstruction>().registerA
        val scratch = it.method.implementation!!.registerCount - it.method.parameterTypes.size // p1, dead here
        check(item < 16 && scratch < 16 && scratch != item)
        it.method.addInstructions(ret.index, """
            iget-object v$scratch, v$item, $image
            invoke-static {p0, v$scratch}, $ACCENT_COLOR->tintHeaderIcon(Landroid/view/View;Landroid/widget/ImageView;)V
        """.trimIndent())
        registerHooks(PatchId.CUSTOM_ACCENT_COLOR, it.method)
    }
    ActionBarBackButtonFingerprint.let {
        val set = it.instructionMatches[0]
        val view = set.getInstruction<FiveRegisterInstruction>().registerC
        check(view < 16)
        it.method.addInstructions(it.instructionMatches[1].index,
            "invoke-static {v$view}, $ACCENT_COLOR->tintHeaderIcon(Landroid/widget/ImageView;)V")
        registerHooks(PatchId.CUSTOM_ACCENT_COLOR, it.method)
    }
}

/**
 * RedDotImageButton icons (main tab search button, notification bell): tinted with the on-header
 * color once the button sits on the accent ActionBar, like ActionBarMenu items. Other uses of the
 * class are left alone by the same check.
 */
private fun hookHeaderButtons() {
    RedDotImageButtonInitFingerprint.matchAll(3..3).forEach { match ->
        val method = match.method
        method.addInstructions(match.instructionMatches[3].index,
            "invoke-static {p0}, $ACCENT_COLOR->tintHeaderIcon(Landroid/widget/ImageView;)V")
        registerHooks(PatchId.CUSTOM_ACCENT_COLOR, method)
    }
}

/**
 * Chat header (a ZdsActionBar, which the ActionBar hooks above never see): after Pb has styled the
 * bar, AccentColor.syncHeader gives the back button, title, subtitle and trailing icons one
 * foreground. Trailing chat buttons are created later too, so their icon setters sync themselves.
 */
private fun hookChatHeader() {
    val method = ChatHeaderStyleFingerprint.method
    val bar = ChatHeaderStyleFingerprint.instructionMatches[0].getInstruction<ReferenceInstruction>().reference as FieldReference
    val subtitleColor = ChatHeaderStyleFingerprint.instructionMatches[6].getInstruction<ReferenceInstruction>().reference
    val original = ChatHeaderStyleFingerprint.originalMethod.implementation!!.instructions.toList()
    val sites = original.indices.filter {
        original[it].opcode == Opcode.INVOKE_VIRTUAL && (original[it] as ReferenceInstruction).reference == subtitleColor
    }
    check(sites.size == 2) { "Accent color: expected 2 subtitle color calls in ChatView.${method.name}, found ${sites.size}" }
    // v0 is free right after each site: the next call's move-result-object overwrites it.
    for (site in sites.reversed()) {
        val next = original[site + 2]
        check(next.opcode == Opcode.MOVE_RESULT_OBJECT && (next as OneRegisterInstruction).registerA == 0) {
            "Accent color: v0 is not free after ChatView.${method.name} index $site"
        }
        method.addInstructions(site + 1, """
            iget-object v0, p0, $bar
            invoke-static {v0}, $ACCENT_COLOR->syncHeader(Landroid/view/View;)V
        """.trimIndent())
    }
    registerHooks(PatchId.CUSTOM_ACCENT_COLOR, method)

    // Subtitle color: every vc(color) goes through the same rule, so the chip-end reset to white
    // follows the header too. setTextColor is a branch target (after the null check), so it is
    // replaced in place (keeping the label) and re-added after the helper's result.
    ChatSubtitleColorFingerprint.let {
        val set = it.instructionMatches[2]
        val call = set.getInstruction<FiveRegisterInstruction>()
        val view = call.registerC
        val color = call.registerD
        check(view < 16 && color < 16)
        it.method.replaceInstruction(set.index,
            "invoke-static {v$view, v$color}, $ACCENT_COLOR->chatSubtitleColor(Landroid/widget/TextView;I)I")
        it.method.addInstructions(set.index + 1, """
            move-result v$color
            invoke-virtual {v$view, v$color}, ${(call as ReferenceInstruction).reference}
        """.trimIndent())
        registerHooks(PatchId.CUSTOM_ACCENT_COLOR, it.method)
    }

    // Subtitle text (tc) and icon (uc) change without vc: sync after them, posted from their start.
    // Both begin with the subtitle getter outside any branch, so its result register is free at 0.
    for (fingerprint in listOf(ChatSubtitleTextFingerprint, ChatSubtitleIconFingerprint)) {
        val getter = fingerprint.instructionMatches[0]
        val result = fingerprint.instructionMatches[1].getInstruction<OneRegisterInstruction>().registerA
        val original = fingerprint.originalMethod.implementation!!.instructions.toList()
        check(getter.index == 0 && getter.instruction.opcode == Opcode.INVOKE_VIRTUAL && result < 16 && 0 !in branchTargets(original)) {
            "Accent color: ChatView.${fingerprint.method.name} does not start with the subtitle getter"
        }
        fingerprint.method.addInstructions(0, """
            invoke-virtual {p0}, ${getter.getInstruction<ReferenceInstruction>().reference}
            move-result-object v$result
            invoke-static {v$result}, $ACCENT_COLOR->syncChatSubtitle(Landroid/widget/TextView;)V
        """.trimIndent())
        registerHooks(PatchId.CUSTOM_ACCENT_COLOR, fingerprint.method)
    }

    for (fingerprint in listOf(ChatHeaderButtonDrawableFingerprint, ChatHeaderButtonResIdFingerprint)) {
        fingerprint.method.addInstructions(fingerprint.instructionMatches[3].index,
            "invoke-static {p0}, $ACCENT_COLOR->tintChatHeaderButton(Landroid/widget/TextView;)V")
        registerHooks(PatchId.CUSTOM_ACCENT_COLOR, fingerprint.method)
    }
}

/**
 * ZDS title/subtitle colors set in code (in-app browser on the accent header sets white): the color
 * goes through the header rule before the setter stores it.
 */
private fun hookZdsHeaderText() {
    for (fingerprint in listOf(ZdsTitleColorFingerprint, ZdsSubtitleColorFingerprint)) {
        val method = fingerprint.method
        val color = method.implementation!!.registerCount - 1 // p1
        val store = fingerprint.instructionMatches[0].getInstruction<com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction>()
        check(fingerprint.instructionMatches[0].index == 0 && store.registerA == color && color < 16 &&
            0 !in branchTargets(fingerprint.originalMethod.implementation!!.instructions.toList())) {
            "Accent color: ZdsActionBar.${method.name} does not start by storing p1"
        }
        method.addInstructions(0, """
            invoke-static {p0, p1}, $ACCENT_COLOR->zdsHeaderTextColor(Landroid/view/View;I)I
            move-result p1
        """.trimIndent())
        registerHooks(PatchId.CUSTOM_ACCENT_COLOR, method)
    }
}

/**
 * In-app browser header on the accent: both accent paths' status bar request (FALSE, white icons)
 * goes through the header rule, and the legacy path syncs its bar (title/subtitle set white on the
 * views, white icons set in code). The ZDS path's text and buttons are covered by the ZDS setters.
 */
private fun hookWebHeader() {
    val method = WebHeaderStyleFingerprint.method
    val matches = WebHeaderStyleFingerprint.instructionMatches
    val original = WebHeaderStyleFingerprint.originalMethod.implementation!!.instructions.toList()
    fun field(index: Int) = matches[index].getInstruction<ReferenceInstruction>().reference as FieldReference
    // Scratch: the highest local (FeatureId / text colors earlier), dead at both sites: each request is
    // followed directly by f6() (its own copy per path) and return-void.
    val scratch = method.implementation!!.registerCount - 2
    val targets = branchTargets(original)
    val finish = original[original.size - 2] as ReferenceInstruction // f6(), then return-void
    check(scratch < 16 && original.last().opcode == Opcode.RETURN_VOID && finish.opcode == Opcode.INVOKE_VIRTUAL) {
        "Accent color: ZaloWebView.${method.name} no longer ends with f6() and return-void"
    }

    // Filter indexes: legacy FALSE request (9) with its bar I (5); ZDS FALSE request (3) with d3.a (0, 1).
    // Legacy first: it is the higher index.
    for ((request, bar) in listOf(9 to listOf(5), 3 to listOf(0, 1))) {
        val flag = matches[request].getInstruction<OneRegisterInstruction>().registerA
        val call = matches[request + 1]
        val next = original[call.index + 1]
        check(call.getInstruction<FiveRegisterInstruction>().registerD == flag && call.index !in targets &&
            (next as? ReferenceInstruction)?.reference == finish.reference) {
            "Accent color: unexpected status bar request in ZaloWebView.${method.name} at ${call.index}"
        }
        val smali = bar.mapIndexed { step, index ->
            "iget-object v$scratch, ${if (step == 0) "p0" else "v$scratch"}, ${field(index)}"
        } + listOfNotNull(
            "invoke-static {v$scratch}, $ACCENT_COLOR->syncActionBar(Landroid/view/View;)V".takeIf { request == 9 },
            "invoke-static {v$scratch, v$flag}, $ACCENT_COLOR->lightStatusBarOnHeader(Landroid/view/View;Ljava/lang/Boolean;)Ljava/lang/Boolean;",
            "move-result-object v$flag",
        )
        method.addInstructions(call.index, smali.joinToString("\n"))
    }
    registerHooks(PatchId.CUSTOM_ACCENT_COLOR, method)
}

/** Zinstant image tints: brand blues follow the accent. */
private fun hookZinstantTint() {
    val read = ZinstantImageTintFingerprint.instructionMatches[2]
    val register = read.getInstruction<com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction>().registerA
    check(register < 16)
    ZinstantImageTintFingerprint.method.addInstructions(read.index + 1, """
        invoke-static {v$register}, $ACCENT_COLOR->zinstantTint(I)I
        move-result v$register
    """.trimIndent())
    registerHooks(PatchId.CUSTOM_ACCENT_COLOR, ZinstantImageTintFingerprint.method)
}

/**
 * Selected bottom-tab icons: once a tab's holder is filled (every case falls through to the cache
 * put), its selected drawable goes through the accent. The register that held the null default is
 * free here (the null path branches away before the put).
 */
private fun hookTabIcons() {
    val method = TabIconFingerprint.method
    val store = TabIconFingerprint.instructionMatches[4].getInstruction<com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction>()
    val selected = (store as ReferenceInstruction).reference as FieldReference
    val put = TabIconFingerprint.instructionMatches[5]
    val call = put.getInstruction<FiveRegisterInstruction>()
    val holder = call.registerE
    val original = TabIconFingerprint.originalMethod.implementation!!.instructions.toList()
    // The holder null-check right before the put, and a scratch register that is not the holder.
    check(original[put.index - 1].opcode == Opcode.IF_EQZ)
    val scratch = (0 until 16).first { it != holder && it != call.registerC && it != call.registerD &&
        it < method.implementation!!.registerCount - method.parameterTypes.size - 1 }
    check(holder < 16)
    method.addInstructions(put.index, """
        iget-object v$scratch, v$holder, $selected
        invoke-static {v$scratch}, $ACCENT_COLOR->tabIcon(Landroid/graphics/drawable/Drawable;)Landroid/graphics/drawable/Drawable;
        move-result-object v$scratch
        iput-object v$scratch, v$holder, $selected
    """.trimIndent())
    registerHooks(PatchId.CUSTOM_ACCENT_COLOR, method)
}

/**
 * Chat info row icons: right before the image holder draws, its current drawable (the only plain
 * Drawable field of the holder) goes through the accent. The translate's x register is dead here.
 */
private fun hookInfoIcon() {
    val method = InfoIconDrawFingerprint.method
    val matches = InfoIconDrawFingerprint.instructionMatches
    val translate = matches[0].getInstruction<FiveRegisterInstruction>()
    val load = matches[1].getInstruction<com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction>()
    val draw = matches[2]
    val holderType = (draw.instruction as ReferenceInstruction).reference.let { (it as MethodReference).definingClass }
    check(draw.getInstruction<FiveRegisterInstruction>().registerC == load.registerA) { "Accent color: info icon holder register" }
    val field = mutableClassDefBy(holderType).fields.single { it.type == "Landroid/graphics/drawable/Drawable;" }
    val holder = load.registerA
    val scratch = translate.registerD
    check(scratch != holder && scratch < 16 && holder < 16) { "Accent color: info icon registers" }
    method.addInstructions(draw.index, """
        iget-object v$scratch, v$holder, $holderType->${field.name}:Landroid/graphics/drawable/Drawable;
        invoke-static {v$scratch}, $ACCENT_COLOR->infoIcon(Landroid/graphics/drawable/Drawable;)V
    """.trimIndent())
    registerHooks(PatchId.CUSTOM_ACCENT_COLOR, method)
}

/** Main screen status bar: dark icons by default when the light header is light. */
private fun hookStatusBar() {
    val method = LauncherStatusBarFingerprint.method
    val branch = LauncherStatusBarFingerprint.instructionMatches[5]
    val read = LauncherStatusBarFingerprint.instructionMatches[6]
    val next = method.getInstruction<OneRegisterInstruction>(read.index + 1)
    check(next.opcode == Opcode.MOVE_RESULT)
    val result = next.registerA
    check(result < 16)
    method.addInstructions(branch.index, """
        invoke-static {v$result}, $ACCENT_COLOR->defaultLightStatusBar(Z)Z
        move-result v$result
    """.trimIndent())
    registerHooks(PatchId.CUSTOM_ACCENT_COLOR, method)
}

private fun hookLiteralSites() {
    // Int literals: remap right after the const, before it is stored or used.
    for (fingerprint in listOf(QualityChipFingerprint, FeedProgressFingerprint)) {
        val constant = fingerprint.instructionMatches[0]
        val register = constant.getInstruction<OneRegisterInstruction>().registerA
        check(register < 16)
        fingerprint.method.addInstructions(constant.index + 1, """
            invoke-static {v$register}, $ACCENT_COLOR->color(I)I
            move-result v$register
        """.trimIndent())
        registerTouched(PatchId.CUSTOM_ACCENT_COLOR, fingerprint.method)
    }

    // Call notification title: the Custom app icon color wins over the accent.
    val notification = CallNotificationTitleFingerprint.method
    val notificationCall = CallNotificationTitleFingerprint.instructionMatches[2]
    val notificationRegister = notificationCall.getInstruction<FiveRegisterInstruction>().registerC
    notification.replaceInstruction(notificationCall.index,
        "invoke-static {v$notificationRegister}, $ACCENT_COLOR->notificationBrandColor(Ljava/lang/String;)I")
    registerTouched(PatchId.CUSTOM_ACCENT_COLOR, notification)

    // Brand literals parsed with Color.parseColor. Skipped: the call notification (above), story
    // decorations (user content), and fallbacks reached through a branch (user palettes).
    val notificationType = CallNotificationTitleFingerprint.originalClassDef.type
    val sites = mutableListOf<Triple<com.android.tools.smali.dexlib2.iface.ClassDef, com.android.tools.smali.dexlib2.iface.Method, List<Int>>>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith(EXTENSION_DESCRIPTOR_PREFIX) || classDef.type == notificationType ||
            classDef.type.startsWith("Lcom/zing/zalo/social/storydecoration/")) return@classDefForEach
        classDef.methods.forEach { method ->
            val instructions = method.implementation?.instructions?.toList() ?: return@forEach
            val indexes = instructions.indices.filter { index ->
                val constant = instructions[index]
                val call = instructions.getOrNull(index + 1) ?: return@filter false
                val value = ((constant as? ReferenceInstruction)?.reference as? StringReference)?.string
                (constant.opcode == Opcode.CONST_STRING || constant.opcode == Opcode.CONST_STRING_JUMBO) &&
                    value != null && isBrandLiteral(value) &&
                    call.opcode == Opcode.INVOKE_STATIC && (call as ReferenceInstruction).reference.toString() == PARSE_COLOR &&
                    (call as FiveRegisterInstruction).registerC == (constant as OneRegisterInstruction).registerA
            }
            if (indexes.isEmpty()) return@forEach
            // A parseColor that is also reached by a jump parses a non-literal too (user palette fallbacks).
            val targets = branchTargets(instructions)
            val literalOnly = indexes.filter { it + 1 !in targets }
            if (literalOnly.isNotEmpty()) sites += Triple(classDef, method, literalOnly)
        }
    }
    for ((classDef, method, indexes) in sites) {
        val mutable = mutableClassDefBy(classDef).methods.single {
            it.name == method.name && it.parameterTypes == method.parameterTypes && it.returnType == method.returnType
        }
        indexes.forEach { index ->
            val register = mutable.getInstruction<FiveRegisterInstruction>(index + 1).registerC
            mutable.replaceInstruction(index + 1,
                "invoke-static {v$register}, $ACCENT_COLOR->parseColor(Ljava/lang/String;)I")
        }
        registerTouched(PatchId.CUSTOM_ACCENT_COLOR, mutable)
    }
    val siteCount = sites.sumOf { it.third.size }
    // ScanQrButton, chat input dot, sticker indicator, VoIP tip, ZVideo illustration, story bar, ...
    check(siteCount in 14..20) {
        "Accent color: expected 14-20 brand parseColor sites, found $siteCount in ${sites.map { "${it.first.type}->${it.second.name}" }}"
    }
}

private fun parseHex(value: String): Long? {
    val hex = value.trim().removePrefix("#").takeIf { value.trim().startsWith("#") } ?: return null
    if (hex.any { it !in "0123456789abcdefABCDEF" }) return null
    val expanded = when (hex.length) {
        3, 4 -> hex.map { "$it$it" }.joinToString("")
        6, 8 -> hex
        else -> return null
    }
    val argb = expanded.toLong(16)
    return if (expanded.length == 6) argb or 0xff000000L else argb
}

private fun isBrandLiteral(value: String): Boolean {
    val argb = parseHex(value) ?: return false
    return (argb and 0xffffffL).toInt() in BRAND_RGB
}

private fun Element.childElements(): List<Element> {
    val nodes = childNodes
    return (0 until nodes.length).mapNotNull { nodes.item(it) as? Element }
}

private fun Element.allElements(): List<Element> = listOf(this) + childElements().flatMap { it.allElements() }

/**
 * Normalizes brand literals into color references and retargets the on-accent foregrounds.
 * Returns the runtime spec: color name to role (p = generated from the palette curve, hs/he =
 * header start/end, oh = on-header foreground, oa = on-accent foreground).
 */
private fun normalizeResources(): LinkedHashMap<String, String> {
    val literals = sortedSetOf<Long>()
    fun reference(value: String): String? {
        if (!isBrandLiteral(value)) return null
        val argb = parseHex(value)!!
        literals += argb
        return "@color/zaxor_lit_%08x".format(argb)
    }

    // Styles and themes (values and the v27/v28 theme copies).
    var themeRetargets = 0
    var transparentPins = 0
    var buttonStyles = 0
    var styleLiterals = 0
    for (path in listDecodableFiles("res/values*/styles.xml").sorted()) {
        document(path).use { document ->
            val root = document.documentElement
            for (style in root.childElements().filter { it.tagName == "style" }) {
                val name = style.getAttribute("name")
                for (item in style.childElements().filter { it.tagName == "item" }) {
                    val attr = item.getAttribute("name")
                    val value = item.textContent.trim()
                    when {
                        name == "BaseThemeDefault.Light" && attr in LIGHT_THEME_RETARGETS -> {
                            item.textContent = LIGHT_THEME_RETARGETS.getValue(attr)
                            themeRetargets++
                        }
                        name == "TransparentZdsActionBar" && attr in TRANSPARENT_HEADER_PINS -> {
                            item.textContent = TRANSPARENT_HEADER_PINS.getValue(attr)
                            transparentPins++
                        }
                        name == "BlueZdsActionBar" && (attr == "iconButtonStyle" || attr == "textButtonStyle") -> {
                            check(value.endsWith("style/ButtonLarge.TertiaryAlpha")) { "Accent color: BlueZdsActionBar $attr is $value" }
                            item.textContent = "@style/$HEADER_BUTTON_STYLE"
                            buttonStyles++
                        }
                        else -> reference(value)?.let {
                            item.textContent = it
                            styleLiterals++
                        }
                    }
                }
            }
            if (path == "res/values/styles.xml") {
                // Header buttons: white by default, on-header color on the light accent header.
                val style = document.createElement("style")
                style.setAttribute("name", HEADER_BUTTON_STYLE)
                style.setAttribute("parent", "@style/ButtonLarge.TertiaryAlpha")
                for ((attr, value) in listOf("android:textColor" to "@color/zaxor_header_btn_text",
                        "btnSupportiveIconTint" to "@color/zaxor_header_btn_icon")) {
                    style.appendChild(document.createElement("item").also {
                        it.setAttribute("name", attr)
                        it.textContent = value
                    })
                }
                root.appendChild(style)
            }
        }
    }
    check(themeRetargets == LIGHT_THEME_RETARGETS.size) { "Accent color: retargeted $themeRetargets BaseThemeDefault.Light items" }
    check(transparentPins == TRANSPARENT_HEADER_PINS.size) { "Accent color: pinned $transparentPins TransparentZdsActionBar items" }
    check(buttonStyles == 2) { "Accent color: BlueZdsActionBar button styles not found" }
    check(styleLiterals >= 8) { "Accent color: expected theme brand literals (B300, halos, hyperlinks), found $styleLiterals" }

    // Header button colors: theme attributes, so the dark header keeps its stock white. Disabled
    // is 20% (wht_a20), like the stock tertiary-alpha lists.
    for ((file, attr) in listOf("zaxor_header_btn_text" to "?header_blue_title", "zaxor_header_btn_icon" to "?header_blue_icon_title_1")) {
        resourceFile("res/color").mkdirs()
        resourceFile("res/color/$file.xml").writeText("""
            <?xml version="1.0" encoding="utf-8"?>
            <selector xmlns:android="http://schemas.android.com/apk/res/android">
                <item android:state_enabled="false" android:color="$attr" android:alpha="0.2" />
                <item android:color="$attr" />
            </selector>
        """.trimIndent() + "\n")
    }

    // Main search hint on the header: white_50 (7FFFFFFF) through a theme attribute that is white in
    // both stock themes and the on-header color in the accented light theme.
    document("res/color/search_tab_text_colors.xml").use { document ->
        val items = document.documentElement.childElements().filter { it.tagName == "item" }
        check(items.size == 2 && items.all { it.getAttribute("android:color").endsWith("color/white_50") }) {
            "Accent color: search_tab_text_colors.xml changed (${items.map { it.getAttribute("android:color") }})"
        }
        items.forEach {
            it.setAttribute("android:color", "?header_blue_icon_title_1")
            it.setAttribute("android:alpha", "0.498")
        }
    }

    // ZDS blue header: the gradient literals become the existing header_blue_light_* colors.
    document("res/drawable/header_blue_container.xml").use { document ->
        val gradient = document.documentElement.allElements().single { it.tagName == "gradient" }
        val start = gradient.getAttribute("android:startColor")
        val end = gradient.getAttribute("android:endColor")
        check(parseHex(start) == 0xff0085ffL && parseHex(end) == 0xff00adf4L) {
            "Accent color: header_blue_container.xml changed ($start, $end)"
        }
        gradient.setAttribute("android:startColor", "@color/header_blue_light_start")
        gradient.setAttribute("android:endColor", "@color/header_blue_light_end")
    }

    // Drawables and the listed layouts: brand literals in any attribute become references.
    var drawableFiles = 0
    val brandPattern = Regex("#(?:[0-9a-fA-F]{2})?(${BRAND_RGB.joinToString("|") { "%06x".format(it) }})\\b", RegexOption.IGNORE_CASE)
    val drawables = decode("res/drawable/*.xml")
    val layouts = LITERAL_LAYOUTS.map { "res/layout/$it.xml" }
    for (path in drawables.filter { !isExcludedDrawable(it.substringAfterLast('/').removeSuffix(".xml")) } + layouts) {
        val file = resourceFile(path)
        if (!file.isFile || !brandPattern.containsMatchIn(file.readText())) {
            check(path !in layouts) { "Accent color: no brand literal in $path" }
            continue
        }
        var changed = 0
        document(path).use { document ->
            for (element in document.documentElement.allElements()) {
                val attributes = element.attributes
                for (index in 0 until attributes.length) {
                    val attribute = attributes.item(index)
                    reference(attribute.nodeValue)?.let {
                        attribute.nodeValue = it
                        changed++
                    }
                }
            }
        }
        if (changed > 0) drawableFiles++
    }
    check(drawableFiles >= 60) { "Accent color: expected brand literals in the UI drawables, found $drawableFiles files" }

    // Colors: the palette, every literal brand color, the header stops and the on-accent tokens.
    val spec = LinkedHashMap<String, String>()
    document("res/values/colors.xml").use { document ->
        val root = document.documentElement
        val colors = root.childElements().filter { it.tagName == "color" }
        val names = colors.map { it.getAttribute("name") }.toSet()
        for (color in colors) {
            val name = color.getAttribute("name")
            val role = when (name) {
                in HEADER_START -> "hs"
                in HEADER_END -> "he"
                in ON_HEADER -> "oh"
                in ON_ACCENT -> "oa"
                in PALETTE -> "p"
                else -> if (name.startsWith(LIGHT_SENT_BUBBLE) || isBrandLiteral(color.textContent)) "p" else null
            } ?: continue
            spec[name] = role
        }
        check(spec.keys.count { it.startsWith(LIGHT_SENT_BUBBLE) } >= 10) { "Accent color: light sent-bubble colors not found" }
        val missing = (PALETTE + HEADER_START + HEADER_END + ON_HEADER + ON_ACCENT).filter { it !in spec }
        check(missing.isEmpty()) { "Accent color: colors not found: $missing" }
        fun add(name: String, value: String) {
            check(name !in names) { "Accent color: color/$name already exists; applied twice?" }
            root.appendChild(document.createElement("color").also {
                it.setAttribute("name", name)
                it.textContent = value
            })
        }
        for (argb in literals) {
            val name = "zaxor_lit_%08x".format(argb)
            add(name, "#%08x".format(argb))
            spec[name] = "p"
        }
        for ((name, value, role) in NEW_COLORS) {
            add(name, value)
            spec[name] = role
        }
    }
    check(spec.size in 150..400) { "Accent color: unexpected number of accent colors: ${spec.size}" }
    return spec
}
