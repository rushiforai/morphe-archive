package app.voidhack.patches.applemusic.appearance

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.string
import app.voidhack.patches.applemusic.shared.appleMusicBytecodePatch
import app.voidhack.patches.applemusic.shared.appleMusicCompatibility
import app.voidhack.patches.applemusic.shared.appleMusicPlaybackExtension
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val REPLAY_HOOK = "Lapp/voidhack/extension/applemusic/replay/Replay2025Hook;"
private const val REPLAY_FRAGMENT = "Lcom/apple/android/music/replay/ReplayFragment;"
private const val REPLAY_VIEW_MODEL = "Lcom/apple/android/music/replay/ReplayViewModel;"

private object ReplayFragmentOnCreateView : Fingerprint(
    definingClass = REPLAY_FRAGMENT,
    name = "onCreateView",
    parameters = listOf(
        "Landroid/view/LayoutInflater;",
        "Landroid/view/ViewGroup;",
        "Landroid/os/Bundle;",
    ),
    returnType = "Landroid/view/View;",
    filters = listOf(
        string("metrics_page_url"),
        string("ReplayBridge"),
    ),
)

private object ReplayViewModelFetchPageData : Fingerprint(
    definingClass = REPLAY_VIEW_MODEL,
    name = "fetchPageData",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
    returnType = "V",
)

private object ReplayViewModelShareFromWebView : Fingerprint(
    definingClass = REPLAY_VIEW_MODEL,
    name = "shareFromWebView",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;"),
    returnType = "V",
)

@Suppress("unused")
val classicReplayReelPatch = appleMusicBytecodePatch(
    name = "Classic Replay highlight reel",
    description = "Renders Apple Music Replay 2026 (and newer) highlight reels in the classic 2025, 2024, or 2023 format—or the original 2026 format—via an in-Replay switcher with accurate year branding, localized strings, image/video sharing, and an optional toggle to apply the chosen format to earlier years (2022–2025).",
    default = false,
) {
    category("Appearance")
    dependsOn(appleMusicPlaybackExtension)

    compatibleWith(appleMusicCompatibility)

    execute {
        val onCreateView = ReplayFragmentOnCreateView.method
        val loadUrlIndex = onCreateView.instructions.indexOfFirst { instruction ->
            if (instruction.opcode != Opcode.INVOKE_VIRTUAL &&
                instruction.opcode != Opcode.INVOKE_VIRTUAL_RANGE
            ) {
                return@indexOfFirst false
            }
            val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                ?: return@indexOfFirst false
            ref.name == "loadUrl" &&
                ref.parameterTypes == listOf("Ljava/lang/String;") &&
                ref.returnType == "V"
        }
        check(loadUrlIndex >= 0) {
            "Expected WebView.loadUrl(String) call in ReplayFragment.onCreateView."
        }

        val loadUrlInstruction = onCreateView.instructions[loadUrlIndex]
        val prepareInvocation = when (loadUrlInstruction) {
            is FiveRegisterInstruction -> {
                val webViewReg = loadUrlInstruction.registerC
                val urlReg = loadUrlInstruction.registerD
                "invoke-static {v$webViewReg, v$urlReg}, $REPLAY_HOOK->prepareWebView(Landroid/webkit/WebView;Ljava/lang/String;)V"
            }

            is RegisterRangeInstruction -> {
                check(loadUrlInstruction.registerCount == 2) {
                    "Unexpected register count (${loadUrlInstruction.registerCount}) for ReplayFragment loadUrl."
                }
                val startReg = loadUrlInstruction.startRegister
                val endReg = startReg + 1
                "invoke-static/range {v$startReg .. v$endReg}, $REPLAY_HOOK->prepareWebView(Landroid/webkit/WebView;Ljava/lang/String;)V"
            }

            else -> error("Unsupported loadUrl instruction format: ${loadUrlInstruction.opcode}")
        }
        onCreateView.addInstruction(loadUrlIndex, prepareInvocation)

        ReplayViewModelFetchPageData.method.addInstruction(
            0,
            "invoke-static/range {p1 .. p2}, $REPLAY_HOOK->onFetchPageData(Ljava/lang/String;Ljava/lang/String;)V",
        )

        ReplayViewModelShareFromWebView.method.addInstruction(
            0,
            "invoke-static/range {p1 .. p3}, $REPLAY_HOOK->onShareFromWebView(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V",
        )
    }
}
