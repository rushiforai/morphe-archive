package app.tdortman.patches.twitter.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.tdortman.patches.twitter.COMPATIBILITY_TWITTER

private const val EXTENSION_CLASS = "Lapp/tdortman/extension/twitter/DrawerItemFilterCache;"
private const val PIKO_DRAWER_ITEM_FILTER_CLASS = "Lapp/morphe/extension/newx/misc/DrawerItemFilter;"

/**
 * Piko's Customize drawer items extension calls Resources.getIdentifier() on every drawer row
 * for every hidden item on every recomposition. When Piko is applied in the same patching session,
 * this patch replaces matchesResourceOption with a cached lookup.
 */
internal object PikoDrawerItemFilterMatchesResourceOptionFingerprint : Fingerprint(
    definingClass = PIKO_DRAWER_ITEM_FILTER_CLASS,
    name = "matchesResourceOption",
    returnType = "Z",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Landroid/content/Context;",
        "Landroid/content/res/Resources;",
    ),
)

@Suppress("unused")
val cacheDrawerItemFilterPatch = patch(
    name = "Cache Piko drawer item lookups",
    description = "Caches string resource lookups in Piko's Customize drawer items extension " +
        "to avoid UI freezes during navigation and drawer swipes.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TWITTER)

    extendWith("extensions/twitter.mpe")

    // Run in finalize so Piko's extension classes are already merged when both bundles are used.
    finalize {
        PikoDrawerItemFilterMatchesResourceOptionFingerprint.matchOrNull()?.method?.addInstructions(
            0,
            """
                invoke-static { p0, p1, p2, p3 }, $EXTENSION_CLASS->matchesResourceOption(Ljava/lang/String;Ljava/lang/String;Landroid/content/Context;Landroid/content/res/Resources;)Z
                move-result t0
                return t0
            """,
        )
    }
}
