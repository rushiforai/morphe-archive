package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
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

@Suppress("unused")
val modernUiPatch = patch(
    name = "Modern UI",
    description = "Modern reskin of Zalo's UI. Main screen: flat theme header (optional liquid glass), " +
        "the Zalo wordmark and a search bar that folds away while the list scrolls. " +
        "Chat screen: rounded message bubbles that join along a run, an accent fill with white text for " +
        "sent messages, tighter spacing and a narrower maximum width, the avatar on the last message of a run, " +
        "the sender name above the first one, restyled reply cards and bubbleless stickers, message times that appear " +
        "under a text bubble when it is tapped, the status of the last sent message and plain date separators. " +
        "Each part can be switched off in Nezumi Settings.",
    // Off by default until it has had more testing on devices.
    default = false,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(nativeSignaturePatch)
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
        hookMessagesListPadding()
        hookModernChat(PatchId.MODERN_UI)

        attachNezumiSettings("attachModernUi")
    }
}

/**
 * Zalo re-pads the Messages list to the label tab height on every tab update (each list rebuild while
 * Conversation folders keeps the label tabs on). That dropped the header's extra top padding for a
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
