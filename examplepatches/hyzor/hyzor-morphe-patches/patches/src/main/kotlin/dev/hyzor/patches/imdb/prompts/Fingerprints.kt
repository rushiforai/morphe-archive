/*
 * Ported from JoFSlash/morphe-patches (https://github.com/JoFSlash/morphe-patches),
 * GPLv3, and re-resolved for IMDb 9.3.8.109380300.
 */

package dev.hyzor.patches.imdb.prompts

import app.morphe.patcher.Fingerprint
import dev.hyzor.patches.imdb.shared.Constants.RATE_APP_DIALOG

/**
 * `RateAppDialog.shouldAlwaysShow()Z` — the "Like the IMDb app?" dialog (I love it! / I have
 * some feedback / Dismiss) is a startup dialog. `show()` displays it when `shouldAlwaysShow()`
 * or `wantToShow()` is true, and otherwise just calls `onDismissed`, which lets the next startup
 * dialog run.
 */
internal object ShouldAlwaysShowFingerprint : Fingerprint(
    definingClass = RATE_APP_DIALOG,
    name = "shouldAlwaysShow",
    returnType = "Z",
    parameters = emptyList(),
)

/** `RateAppDialog.wantToShow()Z` — the second condition in `show()`. */
internal object WantToShowFingerprint : Fingerprint(
    definingClass = RATE_APP_DIALOG,
    name = "wantToShow",
    returnType = "Z",
    parameters = emptyList(),
)
