package app.template.patches.quickiptv

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_QUICK_IPTV

private const val EXTENSION_CLASS = "Lapp/template/extension/QuickIptvSearchChecker;"

@Suppress("unused")
val quickIptvSearchFavoritesHealthPatch = patch(
    name = "Search & Favorites Stream Health Checker",
    description = "Automatically checks matching channels when the on-screen keyboard closes on Search (or immediately when opening Favorites) using sequential, rate-safe probing with retry and generation tracking so playable streams aren't falsely marked failed and rows don't get stuck on \"Not checked yet\".",
    default = true
) {
    compatibleWith(COMPATIBILITY_QUICK_IPTV)

    extendWith("extensions/extension.mpe")

    execute {
        // Hook filtered search / favorites output in Ld63;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;
        // Right after Ly30;-><init>(...)V and `move-object v3, v12`, before `return-object v3`.
        val resultInitIndex = SearchFilterCombineFingerprint.instructionMatches.last().index
        val insertIndex = resultInitIndex + 2
        SearchFilterCombineFingerprint.method.addInstructions(
            insertIndex,
            """
                move-object/from16 v0, p0
                invoke-static {v0, v4, v5, v9}, $EXTENSION_CLASS->onSearchOrFavoritesFiltered(Ljava/lang/Object;Ljava/lang/String;ZLjava/util/List;)V
            """
        )
    }
}
