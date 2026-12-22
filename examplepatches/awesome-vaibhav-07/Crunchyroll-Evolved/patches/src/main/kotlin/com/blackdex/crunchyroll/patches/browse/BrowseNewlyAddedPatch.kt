package com.blackdex.crunchyroll.patches.browse

import app.morphe.patcher.patch.patch
import com.blackdex.crunchyroll.patches.shared.Constants
import com.blackdex.crunchyroll.patches.shared.removeBeforeExtend

private val removeBrowseSortClasses = removeBeforeExtend(
    "Lcj0/c\$a;",
    "Lcj0/g;",
    "Lfl/e\$a;",
    "Ljl/o;",
    "Lwl/p\$e;",
    "Lbr0/n1\$a;",
    "Lbr0/o1;",
    "Lbr0/r2;",
    "Lcom/ellation/crunchyroll/presentation/main/browse/BrowseBottomBarActivity;",
    "Lcr0/f;",
    "Lhr0/c;",
    "Lmx0/d;",
    "Lnx0/b;",
    "Lss0/c\$a;",
    "Lss0/f;",
    "Lts0/a;",
    "Lus0/f;",
    "Lus0/h\$a;"
)

@Suppress("unused")
val browseNewlyAddedPatch = patch(
    name = "Browse Default Sort: Newly Added",
    description = "Changes default Browse & Category sort fallback from Popularity to NewlyAdded while keeping Popularity selectable in the sort picker.",
    default = true
) {
    category(Constants.CATEGORY_BROWSE)
    compatibleWith(Constants.COMPATIBILITY_CRUNCHYROLL)
    dependsOn(removeBrowseSortClasses)
    extendWith("extensions/ov_browse_sort.mpe")

    execute { }
}
