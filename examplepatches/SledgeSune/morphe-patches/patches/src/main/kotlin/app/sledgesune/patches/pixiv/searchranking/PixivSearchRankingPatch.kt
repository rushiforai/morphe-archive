// From Piracola/Pixiv-Patched v1.9.4 (https://github.com/Piracola/Pixiv-Patched), GPL-3.0.
// Modified for SledgeSune patches since 2026-12-25.
package app.sledgesune.patches.pixiv.searchranking

import app.sledgesune.patches.pixiv.popularsearch.pixivPopularSearchPatch
import app.sledgesune.patches.pixiv.shared.installInterceptor
import app.sledgesune.patches.shared.Constants.COMPATIBILITY_PIXIV

import app.morphe.patcher.patch.BytecodePatch
import app.morphe.patcher.patch.bytecodePatch

/**
 * Gives the Popular search tab something to show on accounts Pixiv will not rank for.
 *
 * `/v1/search/illust?sort=popular_desc` (and the novel equivalent) is answered with the plain date
 * order for a non-premium account, so the tab looks exactly like "Newest". Instead of fighting the
 * server, the extension intercepts that single request (all other traffic is untouched) and serves
 * Pixiv's free popularity preview of around thirty works.
 *
 * The interceptor is installed from `OkHttpClient.<init>(Builder)`, not from `Builder.build()`:
 * Retrofit's default call factory is `new OkHttpClient()`, whose builder never goes through
 * `build()`, and that is the client the app's API actually ends up with. Every OkHttpClient is built
 * through this constructor, so hooking it catches both paths. The switch lives in the
 * Pixiv-Patched page (off / on).
 */
val pixivSearchRankingPatch: BytecodePatch = bytecodePatch(
    name = "Pixiv Search Ranking",
    description = "Fills the Popular search tab on a free account with Pixiv's free popularity " +
        "preview (about 30 illusts or novels), for both illust and novel search. " +
        "Adjustable in the Pixiv-Patched page.",
    default = true
) {
    compatibleWith(COMPATIBILITY_PIXIV)

    // Without this the app never asks for `sort=popular_desc` on a free account: it quietly keeps
    // the newest-works request, so there is nothing for the interceptor to rewrite. The bookmark
    // threshold is installed by SearchRankingHelper itself, so it is not a patch dependency.
    dependsOn(pixivPopularSearchPatch)

    extendWith("extensions/pixiv.mpe")

    execute {
        installInterceptor("Lapp/sledgesune/extension/pixiv/search/SearchRankingHelper;")
    }
}
