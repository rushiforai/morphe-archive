package dev.roa.patches.github.trending

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import dev.roa.patches.github.misc.extension.sharedExtensionPatch
import dev.roa.patches.github.misc.settings.addSetting
import dev.roa.patches.github.misc.settings.settingsPatch
import dev.roa.patches.shared.Constants.COMPATIBILITY_GITHUB

private const val EMBEDDED_EXPLORE_CLASS = "Ldev/roa/extension/github/RoaEmbeddedExplore;"

internal object ExploreTrendingOnCreateViewFingerprint : Fingerprint(
    definingClass = "Lcom/github/android/explore/ExploreTrendingFragment;",
    name = "P2",
    returnType = "Landroid/view/View;",
    parameters = listOf(
        "Landroid/view/LayoutInflater;",
        "Landroid/view/ViewGroup;",
        "Landroid/os/Bundle;",
    ),
)

@Suppress("unused")
val trendingFeedPatch = patch(
    name = "Trending & Discovery Feed",
    description = "Integrates a daily/weekly/monthly multi-source trending feed (GitHub Trending, OSS Insight, GitHub Search, Hacker News) with live filtering directly inside GitHub's Explore -> Trending screen (trending+ | native | web hub).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GITHUB)

    dependsOn(sharedExtensionPatch, settingsPatch)

    execute {
        addSetting("roa_trending_enabled")

        val method = ExploreTrendingOnCreateViewFingerprint.method
        val insns = method.instructions
        val returnIdx = insns.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
        if (returnIdx == -1) {
            throw PatchException("Could not locate return-object in ExploreTrendingFragment.P2")
        }
        val viewReg = (insns[returnIdx] as OneRegisterInstruction).registerA
        method.addInstructions(
            returnIdx,
            """
                invoke-static { v$viewReg }, $EMBEDDED_EXPLORE_CLASS->wrapTrendingView(Landroid/view/View;)Landroid/view/View;
                move-result-object v$viewReg
            """.trimIndent(),
        )
    }
}
