/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.patches.reddit.layout.clutter

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.reddit.AppCompatibility
import app.morphe.patches.reddit.misc.extension.redditExtensionPatch
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method

internal const val RECENTLY_VISITED_PRESENTER = "Lcom/reddit/screens/drawer/community/recentlyvisited/a;"
internal const val COMMUNITY_DRAWER_RECENT_DELEGATE = "Lcom/reddit/screens/drawer/community/f;"
internal const val COMMUNITY_DRAWER_PRESENTER = "Lcom/reddit/screens/drawer/community/c;"
internal const val DRAWER_CLUTTER_HELPER = "Lapp/morphe/extension/reddit/DrawerClutterHelper;"
internal const val SETTINGS_CLASS = "Lapp/morphe/extension/reddit/RedditPatchSettings;"

internal data class HideClutterTargets(
    val recentlyVisitedLoad: Method,
    val drawerRecentRefresh: Method,
)

internal fun resolveHideClutterTargets(classes: Collection<ClassDef>): HideClutterTargets {
    val byType = classes.associateBy { it.type }

    val rvPresenter = byType[RECENTLY_VISITED_PRESENTER]
        ?: throw PatchException("Missing RecentlyVisited presenter: $RECENTLY_VISITED_PRESENTER")
    val recentlyVisitedLoad = rvPresenter.methods.singleOrNull {
        it.name == "O" && it.parameterTypes.isEmpty() && it.returnType == "V"
    } ?: throw PatchException("Expected unique RecentlyVisited load method in $RECENTLY_VISITED_PRESENTER")

    val drawerDelegate = byType[COMMUNITY_DRAWER_RECENT_DELEGATE]
        ?: throw PatchException("Missing community drawer recent delegate: $COMMUNITY_DRAWER_RECENT_DELEGATE")
    val drawerRecentRefresh = drawerDelegate.methods.singleOrNull {
        it.name == "a" && it.parameterTypes.isEmpty() && it.returnType == "V"
    } ?: throw PatchException("Expected unique drawer recent refresh method in $COMMUNITY_DRAWER_RECENT_DELEGATE")

    return HideClutterTargets(recentlyVisitedLoad, drawerRecentRefresh)
}

@Suppress("unused")
val hideClutterPatch = patch(
    name = "Hide UI clutter",
    description = "Removes the Games on Reddit and Recently Visited sections from the community drawer. Can be switched " +
        "off in redditpatch settings.",
    default = true,
) {
    compatibleWith(AppCompatibility.Reddit)
    dependsOn(redditExtensionPatch)

    execute {
        val guardReturnVoid = """
            invoke-static {}, $SETTINGS_CLASS->isHideDrawerClutterEnabled()Z
            move-result v0
            if-eqz v0, :allow_drawer_clutter
            return-void
            :allow_drawer_clutter
            nop
        """.trimIndent()

        val rvPresenter = mutableClassDefBy(RECENTLY_VISITED_PRESENTER)
        val rvMethod = rvPresenter.methods.firstOrNull {
            it.name == "O" && it.parameterTypes.isEmpty() && it.returnType == "V"
        } ?: throw PatchException("Could not find RecentlyVisited load method in $RECENTLY_VISITED_PRESENTER")
        rvMethod.addInstructions(0, guardReturnVoid)

        val drawerDelegate = mutableClassDefBy(COMMUNITY_DRAWER_RECENT_DELEGATE)
        val drawerMethod = drawerDelegate.methods.firstOrNull {
            it.name == "a" && it.parameterTypes.isEmpty() && it.returnType == "V"
        } ?: throw PatchException("Could not find drawer recent refresh method in $COMMUNITY_DRAWER_RECENT_DELEGATE")
        drawerMethod.addInstructions(0, guardReturnVoid)

        val drawerPresenter = mutableClassDefBy(COMMUNITY_DRAWER_PRESENTER)
        val buildGamesSection = drawerPresenter.methods.firstOrNull {
            it.name == "V" &&
                it.parameterTypes.size == 2 &&
                it.parameterTypes[0].toString() == "Lkotlin/collections/builders/ListBuilder;" &&
                it.returnType == "V"
        } ?: throw PatchException("Could not find drawer Games section builder V(ListBuilder, Z)V in $COMMUNITY_DRAWER_PRESENTER")

        // V(ListBuilder, boolean) exclusively populates the "Games on Reddit" drawer section;
        // returning immediately when Hide drawer clutter is enabled skips adding it safely.
        buildGamesSection.addInstructions(0, guardReturnVoid)
    }
}
