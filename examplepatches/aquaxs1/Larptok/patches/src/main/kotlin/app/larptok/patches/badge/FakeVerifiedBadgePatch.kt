package app.larptok.patches.badge

import app.larptok.patches.hub.larptokHubPatch
import app.larptok.patches.shared.Constants.COMPATIBILITY_TIKTOK
import app.larptok.patches.shared.addInstructionsAtControlFlowLabel
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch

private const val BADGE = "Lapp/larptok/extension/badge/FakeVerifiedBadge;"

/**
 * Hooks the profile's render layer, not the account model: right where the profile header and
 * its title bar have looked up their badge, the result passes FakeVerifiedBadge, which keeps a
 * real badge and adds the blue one on your own profile. Conflicts with the reference patch
 * "Show follow status", which rewrites the same methods; patch with -d "Show follow status".
 */
@Suppress("unused")
val fakeVerifiedBadgePatch = bytecodePatch(
    name = "Fake verified badge",
    description = "Shows TikTok's blue verified badge on your own profile, only on this phone. " +
        "Turn it off in the Larptok Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TIKTOK)
    dependsOn(larptokHubPatch)
    extendWith("extensions/extension.mpe")

    execute {
        var hooked = 0
        listOf(NICKNAME_HEADER, NICKNAME_NAVBAR).forEach { type ->
            val owner = mutableClassDefBy(type)
            owner.methods.filter { it.badgeSites().isNotEmpty() }.forEach { method ->
                // From the last site back, so earlier indices stay valid.
                method.badgeSites().sortedByDescending { it.index }.forEach { site ->
                    method.addInstructionsAtControlFlowLabel(
                        site.index,
                        """
                            invoke-static/range { p0 .. p0 }, $BADGE->viewing(Ljava/lang/Object;)V
                            invoke-static/range { v${site.register} .. v${site.register} }, $BADGE->badgeResource(Ljava/lang/Integer;)Ljava/lang/Integer;
                            move-result-object v${site.register}
                        """,
                    )
                    hooked++
                }
            }
        }
        if (hooked == 0) {
            throw PatchException("Fake verified badge: no badge lookup found in the profile nickname classes.")
        }
        hookUserVerify()
        hookUsernameBadge()
    }
}
