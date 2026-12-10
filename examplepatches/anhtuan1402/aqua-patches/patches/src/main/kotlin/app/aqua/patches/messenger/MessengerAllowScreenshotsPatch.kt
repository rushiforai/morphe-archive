package app.aqua.patches.messenger

import app.aqua.patches.shared.Constants.COMPATIBILITY_MESSENGER
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val FLAG_SECURE = 8192L

// 1. Ephemeral / View Once media viewer dialog creation.
private object EphemeralViewerCreateDialogFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/messaging/media/ephemeralmedia/viewer/EphemeralMediaViewerFragment;",
    returnType = "Landroid/app/Dialog;",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        literal(FLAG_SECURE),
        methodCall(
            definingClass = "Landroid/view/Window;",
            name = "setFlags",
            parameters = listOf("I", "I"),
        ),
    ),
)

// 2. Ephemeral / View Once media viewer onResume (sets FLAG_SECURE on Activity & Dialog windows).
private object EphemeralViewerOnResumeFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/messaging/media/ephemeralmedia/viewer/EphemeralMediaViewerFragment;",
    name = "onResume",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        literal(FLAG_SECURE),
        methodCall(
            definingClass = "Landroid/view/Window;",
            name = "setFlags",
            parameters = listOf("I", "I"),
        ),
    ),
)

// 3. Quicksnap / Instants filter details sheet (sets FLAG_SECURE on Dialog & Activity windows).
private object QuicksnapSecureSheetFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/messaging/quicksnap/consumption/viewer/uicomponents/MsgrInstantsFilterDetailsSheet;",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        literal(FLAG_SECURE),
        methodCall(
            definingClass = "Landroid/view/Window;",
            name = "addFlags",
            parameters = listOf("I"),
        ),
    ),
)

// 4. Shared Window FLAG_SECURE helper used by disappearing / Vanish-mode threads (LX/5pf;->A00).
private object WindowSecureFlagHelperFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/view/Window;"),
    filters = listOf(
        fieldAccess(
            definingClass = "Landroid/view/WindowManager\$LayoutParams;",
            name = "flags",
        ),
        literal(FLAG_SECURE),
        methodCall(
            definingClass = "Landroid/view/Window;",
            name = "addFlags",
            parameters = listOf("I"),
        ),
    ),
)

// 5. Dynamic Window FLAG_SECURE toggle helper (LX/LmC;->A00).
private object DynamicWindowSecureToggleFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(
        "Landroid/view/Window;",
        "Lcom/facebook/auth/usersession/FbUserSession;",
        "Z",
    ),
    filters = listOf(
        literal(FLAG_SECURE),
        methodCall(
            definingClass = "Landroid/view/Window;",
            name = "addFlags",
            parameters = listOf("I"),
        ),
        methodCall(
            definingClass = "Landroid/view/Window;",
            name = "clearFlags",
            parameters = listOf("I"),
        ),
    ),
)

// 6. Chat Heads screenshot permission blocker broadcast (LX/Aq1;->A02).
private object ChatHeadsScreenshotBlockFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string("com.facebook.orca.chatheads.ACTION_SET_SCREENSHOT_PERMISSION"),
        string("com.facebook.orca.chatheads.EXTRA_SCREENSHOT_BLOCKED"),
        methodCall(
            definingClass = "Landroid/content/Intent;",
            name = "putExtra",
            parameters = listOf("Ljava/lang/String;", "Z"),
        ),
    ),
)

// 7. Video call screen capture restriction (LX/BPj;->onStart).
private object VideoCallSecureOnStartFingerprint : Fingerprint(
    name = "onStart",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        string("screen_capture_video_call"),
        literal(FLAG_SECURE),
        methodCall(
            definingClass = "Landroid/view/Window;",
            name = "setFlags",
            parameters = listOf("I", "I"),
        ),
        string("CALL_UI"),
    ),
)

private fun replaceWindowSecureCalls(method: MutableMethod) {
    val insns = method.implementation!!.instructions.toList()
    val targets = insns.withIndex().filter { (_, insn) ->
        if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) {
            return@filter false
        }
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@filter false
        ref.definingClass == "Landroid/view/Window;" &&
            (ref.name == "setFlags" || ref.name == "addFlags")
    }
    check(targets.isNotEmpty()) { "No Window.setFlags/addFlags found in $method" }

    targets.asReversed().forEach { (idx, insn) ->
        val windowReg = when (insn) {
            is FiveRegisterInstruction -> insn.registerC
            is RegisterRangeInstruction -> insn.startRegister
            else -> error("Unexpected invoke format at $idx in $method")
        }
        method.removeInstruction(idx)
        val invoke = if (windowReg < 16) {
            "invoke-static {v$windowReg}, $MESSENGER_SCREENSHOTS->applySecureFlag(Landroid/view/Window;)V"
        } else {
            "invoke-static/range {v$windowReg .. v$windowReg}, $MESSENGER_SCREENSHOTS->applySecureFlag(Landroid/view/Window;)V"
        }
        method.addInstructions(idx, invoke)
    }
}

@Suppress("unused")
val messengerAllowScreenshotsPatch = patch(
    name = "Allow screenshots & screen recording",
    description = "Removes FLAG_SECURE restrictions on ephemeral, disappearing, View Once, Quicksnap, and video-call viewers so screenshots and screen recordings work freely. Supports live toggling in Settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    extendWith("extensions/extension.mpe")

    execute {
        attachMessengerSettings("attachAllowScreenshots")

        // 1 & 2. Ephemeral / View Once media viewer
        check(EphemeralViewerCreateDialogFingerprint.matchAll(1..1).size == 1)
        replaceWindowSecureCalls(EphemeralViewerCreateDialogFingerprint.method)

        check(EphemeralViewerOnResumeFingerprint.matchAll(1..1).size == 1)
        replaceWindowSecureCalls(EphemeralViewerOnResumeFingerprint.method)

        // 3. Quicksnap / Instants viewer
        check(QuicksnapSecureSheetFingerprint.matchAll(1..1).size == 1)
        replaceWindowSecureCalls(QuicksnapSecureSheetFingerprint.method)

        // 4. Disappearing / Vanish-mode thread window FLAG_SECURE helper
        val helperMatches = WindowSecureFlagHelperFingerprint.matchAll(1..3)
        helperMatches.forEach { match ->
            val method = match.method
            method.addInstructions(
                0,
                """
                    invoke-static {p1}, $MESSENGER_SCREENSHOTS->applySecureFlag(Landroid/view/Window;)V
                    invoke-static {}, $MESSENGER_SCREENSHOTS->allowScreenshots()Z
                    move-result v0
                    if-eqz v0, :aqua_keep_secure
                    return-void
                    :aqua_keep_secure
                    nop
                """.trimIndent(),
            )
        }

        // 5. Dynamic Window FLAG_SECURE toggle helper (window, session, shouldBlock)
        check(DynamicWindowSecureToggleFingerprint.matchAll(1..1).size == 1)
        DynamicWindowSecureToggleFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p1, p3}, $MESSENGER_SCREENSHOTS->trackWindow(Landroid/view/Window;Z)V
                invoke-static {p3}, $MESSENGER_SCREENSHOTS->shouldBlockScreenshot(Z)Z
                move-result p3
            """.trimIndent(),
        )

        // 6. Chat Heads screenshot permission broadcast
        val chatHeadMatches = ChatHeadsScreenshotBlockFingerprint.matchAll(1..4)
        chatHeadMatches.forEach { match ->
            val method = match.method
            val insns = method.implementation!!.instructions.toList()
            val putIdx = insns.indexOfFirst { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == "Landroid/content/Intent;" &&
                    ref.name == "putExtra" &&
                    ref.parameterTypes == listOf("Ljava/lang/String;", "Z")
            }
            if (putIdx >= 0) {
                val putInsn = insns[putIdx] as FiveRegisterInstruction
                val boolReg = putInsn.registerE
                val overrideCall = if (boolReg < 16) {
                    """
                        invoke-static {v$boolReg}, $MESSENGER_SCREENSHOTS->shouldBlockScreenshot(Z)Z
                        move-result v$boolReg
                    """.trimIndent()
                } else {
                    """
                        invoke-static/range {v$boolReg .. v$boolReg}, $MESSENGER_SCREENSHOTS->shouldBlockScreenshot(Z)Z
                        move-result v$boolReg
                    """.trimIndent()
                }
                method.addInstructions(putIdx, overrideCall)
            }
        }

        // 7. Video call screen capture blocker
        check(VideoCallSecureOnStartFingerprint.matchAll(1..1).size == 1)
        replaceWindowSecureCalls(VideoCallSecureOnStartFingerprint.method)
    }
}
