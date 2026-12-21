/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.patches.reddit.layout.clutter

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patches.reddit.AppCompatibility
import app.morphe.patches.reddit.misc.extension.redditExtensionPatch
import app.morphe.patches.reddit.shared.allClasses
import app.morphe.patches.reddit.shared.insns
import app.morphe.patches.reddit.shared.mutable
import app.morphe.patches.reddit.shared.params
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

internal const val RECENTLY_VISITED_PRESENTER = "Lcom/reddit/screens/drawer/community/recentlyvisited/a;"
internal const val COMMUNITY_DRAWER_RECENT_DELEGATE = "Lcom/reddit/screens/drawer/community/f;"
internal const val COMMUNITY_DRAWER_PRESENTER = "Lcom/reddit/screens/drawer/community/c;"
internal const val DRAWER_CLUTTER_HELPER = "Lapp/morphe/extension/reddit/DrawerClutterHelper;"
internal const val SETTINGS_CLASS = "Lapp/morphe/extension/reddit/RedditPatchSettings;"

internal data class HideClutterTargets(
    val recentlyVisitedLoad: Method,
    val drawerRecentRefresh: Method,
    val buildGamesSection: Method,
)

internal const val LOAD_RECENTLY_VISITED_LAMBDA =
    "Lcom/reddit/screens/drawer/community/recentlyvisited/RecentlyVisitedPresenter\$loadRecentlyVisited\$1;"

internal fun resolveHideClutterTargets(classes: Collection<ClassDef>): HideClutterTargets {
    val byType = classes.associateBy { it.type }

    // The ()V method that starts the loadRecentlyVisited coroutine.
    val rvPresenter = byType[RECENTLY_VISITED_PRESENTER]
        ?: throw PatchException("Missing RecentlyVisited presenter: $RECENTLY_VISITED_PRESENTER")
    val recentlyVisitedLoad = rvPresenter.methods.singleOrNull { m ->
        m.parameterTypes.isEmpty() && m.returnType == "V" && m.insns.any {
            it.opcode == Opcode.NEW_INSTANCE && (it as ReferenceInstruction).reference.toString() == LOAD_RECENTLY_VISITED_LAMBDA
        }
    } ?: throw PatchException("Expected unique RecentlyVisited load method in $RECENTLY_VISITED_PRESENTER")

    val drawerDelegate = byType[COMMUNITY_DRAWER_RECENT_DELEGATE]
        ?: throw PatchException("Missing community drawer recent delegate: $COMMUNITY_DRAWER_RECENT_DELEGATE")
    val drawerRecentRefresh = drawerDelegate.methods.singleOrNull {
        it.name == "a" && it.parameterTypes.isEmpty() && it.returnType == "V"
    } ?: throw PatchException("Expected unique drawer recent refresh method in $COMMUNITY_DRAWER_RECENT_DELEGATE")

    // (ListBuilder, boolean)V only adds the "Games on Reddit" drawer section: V in 2649050, U in 2650001.
    val drawerPresenter = byType[COMMUNITY_DRAWER_PRESENTER]
        ?: throw PatchException("Missing community drawer presenter: $COMMUNITY_DRAWER_PRESENTER")
    val buildGamesSection = drawerPresenter.methods.singleOrNull {
        it.params == listOf("Lkotlin/collections/builders/ListBuilder;", "Z") && it.returnType == "V"
    } ?: throw PatchException("Expected unique drawer Games section builder (ListBuilder, Z)V in $COMMUNITY_DRAWER_PRESENTER")

    return HideClutterTargets(recentlyVisitedLoad, drawerRecentRefresh, buildGamesSection)
}

@Suppress("unused")
val hideClutterPatch = patch(
    name = "Hide UI clutter",
    description = "Removes the Games on Reddit and Recently Visited sections from the community drawer. Can be switched " +
        "off in redditpatch settings.",
    default = true,
) {
    category("Layout")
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

        val targets = resolveHideClutterTargets(allClasses())
        mutable(targets.recentlyVisitedLoad).addInstructions(0, guardReturnVoid)
        mutable(targets.drawerRecentRefresh).addInstructions(0, guardReturnVoid)

        // The Games section builder exclusively populates the "Games on Reddit" drawer section;
        // returning immediately when Hide drawer clutter is enabled skips adding it safely.
        mutable(targets.buildGamesSection).addInstructions(0, guardReturnVoid)
    }
}
