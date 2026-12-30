package com.blackdex.crunchyroll.patches.browse

import app.morphe.patcher.patch.patch
import com.blackdex.crunchyroll.patches.shared.Constants
import com.blackdex.crunchyroll.patches.shared.removeBeforeExtend

private val removeBrowseSortClasses = removeBeforeExtend(
    "Lcom/ellation/crunchyroll/presentation/main/browse/BrowseBottomBarActivity;",
    "Ler0/g1\$a;",
    "Ler0/h1;",
    "Ler0/l2;",
    "Lfj0/c\$a;",
    "Lfj0/g;",
    "Lfr0/f;",
    "Lhl/e\$a;",
    "Lkr0/c;",
    "Lll/o;",
    "Lpx0/d;",
    "Lqx0/b;",
    "Lvs0/c\$a;",
    "Lvs0/f;",
    "Lws0/a;",
    "Lxs0/f;",
    "Lxs0/h\$a;",
    "Lyl/q\$e;"
)

@Suppress("unused")
val browseNewlyAddedPatch = patch(
    name = "Browse Default Sort: Newly Added",
    description = "Changes default Browse & Category sort fallback from Popularity to NewlyAdded while keeping Popularity selectable in the sort picker.",
    default = true
) {
    category(Constants.CATEGORY_HOME)
    compatibleWith(Constants.COMPATIBILITY_CRUNCHYROLL)
    dependsOn(removeBrowseSortClasses)
    extendWith("extensions/ov_browse_sort.mpe")

    execute { }
}
