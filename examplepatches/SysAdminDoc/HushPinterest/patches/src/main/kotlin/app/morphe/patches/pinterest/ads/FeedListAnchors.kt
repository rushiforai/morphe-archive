/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/**
 * The classes Pinterest hands a page of items to before anything is drawn: the feed, a paged API
 * response, a model list with a bookmark, and the page its newer lists are loaded as. Each is
 * renamed in every build, but each still describes itself in `toString()` with its Kotlin name, so
 * that text finds the class.
 *
 * In 14.39.0 the first three are `t52.d` (with two list constructors), `tu1.h0` and `zm2.b`. The same
 * three texts mark them in 14.23 to 14.34 according to the Pinterest patch sources in
 * sources/pinterest-sources.json.
 */
internal object FeedToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(string(", _items count:")),
)

internal object PagedResponseToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(string("PagedResponse(bookmark=")),
)

internal object ModelListToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(string("ModelListWithBookmark(models=")),
)

/**
 * The page a section of Pinterest's newer lists is loaded as (14.47.0's `tqv`), holding each screen's
 * own objects around the models. Visual search reads its answer straight into one, so its pins reach
 * none of the three above.
 */
internal object SectionPageToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(string("PagedResponse(items=")),
)

/** Views that Pinterest only ever builds to show an ad. Each name is kept, being a layout's view class. */
internal val AD_ONLY_VIEWS = listOf(
    "Lcom/pinterest/featurelibrary/textads/TextAdView;",
    "Lcom/pinterest/activity/pin/view/modules/LegacyPromotedCloseupActionButtonModule;",
    "Lcom/pinterest/feature/pin/closeup/view/PromotedPinCloseupFloatingActionBarModule;",
    "Lcom/pinterest/feature/board/detail/header/view/lego/BoardSponsoredCuratorView;",
)
