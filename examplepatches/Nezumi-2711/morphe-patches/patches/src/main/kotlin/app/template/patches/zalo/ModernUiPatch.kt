package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.mutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val ZDS_ACTION_BAR = "Lcom/zing/zalo/zdesign/component/header/ZdsActionBar;"

/**
 * MessagesView.G7 (26.11.01): shows the label tab container and pads the Messages list by its height,
 * `if (list.getPaddingTop() != l7()) list.setPadding(left, l7(), right, bottom)`.
 */
private object MessagesListPaddingFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/maintab/msg/MessagesView;",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(definingClass = "Landroid/view/View;", name = "getTranslationY"),
        methodCall(definingClass = "Ljava/lang/Math;", name = "abs"),
        methodCall(definingClass = "Landroid/view/View;", name = "getPaddingTop"),
        methodCall(definingClass = "Landroid/view/View;", name = "setPadding"),
    ),
)

/**
 * SearchSettingView.f6 (26.12.01): builds the search box in code after inflation (a
 * SearchSettingTextInputLayout in the header's custom middle item), with white text, cursor, clear icon and
 * background for the blue header. The last setBackgroundResource call styles the box's parent; the join point
 * right after it is where `this` (p0) is still intact, since the return paths reuse that register.
 */
private object SearchSettingHeaderFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/zviews/SearchSettingView;",
    name = "f6",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(definingClass = ZDS_ACTION_BAR, name = "setCustomMiddleItem"),
        methodCall(definingClass = "Landroid/view/View;", name = "setBackgroundResource"),
    ),
)

@Suppress("unused")
val modernUiPatch = patch(
    name = "Modern UI",
    description = "Reskins the main and chat screens: flat header, floating chat header with a menu, floating chat composer, folding search bar, rounded joined bubbles and tighter spacing. The quick-react heart is hidden; double-tap a text message to react. Each part can be turned off.",
    // Off by default until it has had more testing on devices.
    default = false,
) {
    category("Appearance")

    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(nativeSignaturePatch, doubleTapReactPatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.MODERN_UI)

        // The pager also covers the action bar, so content can scroll behind the header.
        installPagerHeightHook(PatchId.MODERN_UI)
        // Dark status bar icons over the light header.
        installMainStatusBarHook(PatchId.MODERN_UI)
        // Background, search row and title row, before onCreateView returns MainTabFrameLayout.
        hookMainTabCreated(PatchId.MODERN_UI, "$MODERN_HEADER->install(Landroid/view/View;)V")

        hookSubScreenHeaders()
        hookSearchSettingHeader()
        hookMessagesListPadding()
        hookModernChat(PatchId.MODERN_UI)

        attachNezumiSettings("attachModernUi")
    }
}

/**
 * The Settings search screen puts its own white-on-blue search box into the header after the bar was
 * restyled white; [MODERN_HEADER]'s restyleSearchBox recolors it once Zalo has finished styling it.
 */
private fun hookSearchSettingHeader() {
    check(SearchSettingHeaderFingerprint.matchAll(1..1).size == 1) { "SearchSettingView.f6 did not match once" }
    val method = SearchSettingHeaderFingerprint.method
    val index = SearchSettingHeaderFingerprint.instructionMatches.last().index + 1
    check(method.getInstruction(index - 1).opcode == Opcode.INVOKE_VIRTUAL) { "SearchSettingView.f6: unexpected setBackgroundResource call" }
    method.addInstructions(index, "invoke-static {p0}, $MODERN_HEADER->restyleSearchBox(Ljava/lang/Object;)V")
    registerHooks(PatchId.MODERN_UI, method)
}

/**
 * Zalo re-pads the Messages list to the label tab height on every tab update (each list rebuild while
 * Conversation labels keeps the label tabs on). That dropped the header's extra top padding for a
 * frame, and the list jumped up and back. The padding now goes through the header, which keeps its share.
 */
private fun hookMessagesListPadding() {
    check(MessagesListPaddingFingerprint.matchAll(1..1).size == 1) { "MessagesView.G7 did not match once" }
    val method = MessagesListPaddingFingerprint.method
    val index = MessagesListPaddingFingerprint.instructionMatches.last().index
    val call = method.getInstruction<FiveRegisterInstruction>(index)
    check(call.registerCount == 5) { "MessagesView.G7: unexpected setPadding call" }
    method.replaceInstruction(index,
        "invoke-static {v${call.registerC}, v${call.registerD}, v${call.registerE}, v${call.registerF}, v${call.registerG}}, " +
            "$MODERN_HEADER->messagesListPadding(Landroid/view/View;IIII)V")
    registerHooks(PatchId.MODERN_UI, method)
}

/**
 * Sub-screen headers (settings, profile, ...): after ZdsActionBar(Context, AttributeSet), the
 * constructor layouts inflate with, a blue header is restyled with Zalo's white header style through
 * the bar's own style method f(Context, int), the one that applies a ZdsActionBar style resource.
 * Hooked here rather than at the end of the 3-argument constructor, whose registers no longer hold
 * `this` by then.
 */
private fun hookSubScreenHeaders() {
    val bar = mutableClassDefBy(ZDS_ACTION_BAR)
    val constructor = bar.methods.single {
        it.name == "<init>" && it.parameterTypes == listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;")
    }
    val restyle = bar.methods.single {
        it.parameterTypes == listOf("Landroid/content/Context;", "I") && it.returnType == "V" && it.name != "<init>"
    }
    val implementation = constructor.implementation!!
    val last = implementation.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
    // One free local; p0..p2 (this, context, attrs) are only read by this short constructor.
    check(last >= 0 && implementation.registerCount >= 4)
    constructor.addInstructionsWithLabels(last, """
        invoke-static {p0, p2}, $MODERN_HEADER->zdsHeaderStyle(Landroid/view/View;Landroid/util/AttributeSet;)I
        move-result v0
        if-eqz v0, :keep
        invoke-virtual {p0, p1, v0}, $ZDS_ACTION_BAR->${restyle.name}(Landroid/content/Context;I)V
        invoke-static {p0}, $MODERN_HEADER->restyleZdsButtons(Landroid/view/View;)V
        :keep
        nop
    """.trimIndent())
}
