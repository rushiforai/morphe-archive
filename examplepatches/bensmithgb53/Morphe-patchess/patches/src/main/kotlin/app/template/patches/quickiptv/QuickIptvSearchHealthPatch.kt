package app.template.patches.quickiptv

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_QUICK_IPTV

private const val EXTENSION_CLASS = "Lapp/template/extension/QuickIptvSearchChecker;"

@Suppress("unused")
val quickIptvSearchFavoritesHealthPatch = patch(
    name = "Search & Favorites Stream Health Checker",
    description = "Runs sequential, retry-safe Search (on IME close) and Favorites health checks with generation tracking. Adds up to 4 TV recent searches (clock icon, 0ms check, isolated Search button, and in-dialog list).",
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

        // Capture ViewModel (Lf63;) and Compose search text MutableState (Lem2;) in Lql;-><init>(Lf63;Lem2;B)V.
        val updaterInitMethod = SearchQueryUpdaterInitFingerprint.method
        val updaterInitLastIndex = updaterInitMethod.implementation!!.instructions.lastIndex
        updaterInitMethod.addInstructions(
            updaterInitLastIndex,
            """
                invoke-static {p1, p2}, $EXTENSION_CLASS->registerSearchState(Ljava/lang/Object;Ljava/lang/Object;)V
            """
        )

        // Render up to 4 recent searches directly underneath the left-side Search (magnifying glass) item in Llt4;->o.
        // Insert after `Llt4;.g(...)` + `move-object/from16 v14, v19` first so `sidebarSearchItemIndex` stays valid.
        val sidebarSearchItemIndex = SearchSidebarFingerprint.instructionMatches[1].index
        SearchSidebarFingerprint.method.addInstructions(
            sidebarSearchItemIndex + 2,
            """
                move-object/from16 v1, v48
                invoke-static {v14, v1, v13}, $EXTENSION_CLASS->renderRecentSearches(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/Object;)V
            """
        )
        // Before `Llt4;.g(...)`, suppress subtitle & blue highlight on Search when a recent-search chip is active,
        // and wrap Search's onClick so tapping Search after a recent chip clears the query first.
        SearchSidebarFingerprint.method.addInstructions(
            sidebarSearchItemIndex,
            """
                invoke-static/range {v15 .. v15}, $EXTENSION_CLASS->filterSearchSubtitle(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v15
                invoke-static/range {v17 .. v17}, $EXTENSION_CLASS->shouldHighlightSearchButton(Z)Z
                move-result v17
                invoke-static/range {v18 .. v18}, $EXTENSION_CLASS->wrapSearchButtonOnClick(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v18
                check-cast v18, Lde1;
            """
        )

        // Render up to 4 recent searches inside the open TV Search Dialog (Lc5;->invoke) right below the search bar Row.
        val dialogLupBIndex = SearchDialogFingerprint.instructionMatches.last().index
        SearchDialogFingerprint.method.addInstructions(
            dialogLupBIndex + 4,
            """
                move-object/from16 v1, p0
                iget-object v2, v1, Lc5;->c:Ljava/lang/String;
                iget-object v1, v1, Lc5;->i:Lde1;
                invoke-static {v7, v2, v1}, $EXTENSION_CLASS->renderRecentSearchesInDialog(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/Object;)V
            """
        )
    }
}
