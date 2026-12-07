// patches/src/main/kotlin/app/zaxor/patches/spotify/ui/HomePullToRefreshPatch.kt
// Derived from sircoderin/morphe-patches (GPL-3.0), upgraded with live/restart SpotifySettings gate.

package app.zaxor.patches.spotify.ui

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_INTERFACE
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyConstants.RUNTIME_CLASS
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied
import app.zaxor.patches.spotify.shared.methodRefOrNull
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import java.util.logging.Logger

private object SpHomePageCtorFp : Fingerprint(
    name = "<init>",
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = "Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;", name = "setEnabled", parameters = listOf("Z"), returnType = "V"),
        methodCall(definingClass = "Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;", name = "setProgressBackgroundColorSchemeResource", parameters = listOf("I"), returnType = "V"),
        methodCall(definingClass = "Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;", name = "setOnRefreshListener"),
    ),
)

@Suppress("unused")
val homePullToRefreshPatch = bytecodePatch(
    name = "Home pull-to-refresh",
    description = "Enables Spotify's built-in SwipeRefreshLayout pull-to-refresh gesture on the Home feed (toggleable in Spotify X0R).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_INTERFACE)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.HOME_PULL_TO_REFRESH)
        val method = SpHomePageCtorFp.matchOrNull()?.method ?: run {
            Logger.getLogger("SpotifyHomePullRefresh").warning("HomePageConstructorFingerprint not found")
            return@execute
        }
        val insns = method.implementation!!.instructions.toList()
        val setEnabledIdx = insns.indices.firstOrNull { i ->
            insns[i].methodRefOrNull()?.let {
                it.definingClass == "Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;" && it.name == "setEnabled"
            } == true
        } ?: return@execute
        val flagReg = when (val setInsn = insns[setEnabledIdx]) {
            is FiveRegisterInstruction -> setInsn.registerD
            is RegisterRangeInstruction -> setInsn.startRegister + 1
            else -> return@execute
        }
        val moveIdx = (setEnabledIdx - 1 downTo 0).firstOrNull {
            insns[it].opcode == Opcode.MOVE_RESULT && (insns[it] as OneRegisterInstruction).registerA == flagReg
        } ?: return@execute
        val getter = insns.getOrNull(moveIdx - 1)?.methodRefOrNull() ?: return@execute
        if (getter.returnType != "Z" || getter.parameterTypes.isNotEmpty()) return@execute

        val results = insns.indices.filter { i ->
            i > 0 && insns[i].opcode == Opcode.MOVE_RESULT && insns[i - 1].methodRefOrNull()?.let {
                it.definingClass == getter.definingClass && it.name == getter.name && it.parameterTypes == getter.parameterTypes
            } == true
        }
        for (i in results.reversed()) {
            val reg = (insns[i] as OneRegisterInstruction).registerA
            method.addInstructions(
                i + 1,
                """
                    invoke-static/range { v$reg .. v$reg }, $RUNTIME_CLASS->shouldEnableHomePullToRefresh(Z)Z
                    move-result v$reg
                """.trimIndent(),
            )
        }
    }
}
