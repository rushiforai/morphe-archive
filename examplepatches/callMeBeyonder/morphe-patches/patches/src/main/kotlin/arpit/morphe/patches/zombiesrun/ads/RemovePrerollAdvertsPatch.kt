package arpit.morphe.patches.zombiesrun.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import arpit.morphe.patches.zombiesrun.shared.Constants.COMPATIBILITY_ZOMBIES_RUN

/**
 * Removes the pre-roll audio adverts from runs.
 *
 * There is no third-party ad SDK in this build (no AdMob/AppLovin/Unity Ads/ironSource and
 * no `ca-app-pub-…` id anywhere). The "ads" are first-party NCS `Advert` documents: the
 * backend ships them, they are cached in Room (`AdvertRecord`, including `preRollClips`),
 * and the run-queue builder attaches the next one to the following runnable episode.
 *
 * The patch makes [AdvertLoaderFingerprint] answer "no advert" by returning `null` from the
 * top of the method. That is the same result the method produces on its own early exits, and
 * the consumer already handles it: `Ls36;` stores the value in `Lwr8;` as a nullable
 * `Lk67;`, and `Ler3;` null-checks it before creating the `Advert` run block, so no
 * pre-roll block is emitted and the run starts with the episode audio. `check-cast` on
 * `null` is legal, so the patch cannot NPE.
 *
 * Notes:
 * - `Lwo6;` content unlocks are untouched, so the patch is independent of the membership
 *   patch. That patch already suppresses pre-rolls for members as a side effect (the
 *   loader returns early when the Zombies, Run! tier is `>= Subscriber`), but this one also
 *   works on its own.
 * - Post-run advert *cards* (`AdvertRecord.postRunCardMode`), the in-app promotional
 *   banners (`PromotionalBanner`) and the `AdvertRecord` sync are deliberately not touched:
 *   the sync is a generic document store, and the cards are a different surface than the
 *   pre-roll clips.
 * - In-method edit only: no method or class is added, which matters because the app's
 *   `classes.dex` sits at the 65,536 method-id limit.
 */
@Suppress("unused")
val removePrerollAdvertsPatch = bytecodePatch(
    name = "Remove pre-roll adverts",
    description = "Stops the first-party pre-roll audio advert from being attached to the next " +
        "runnable episode, so runs start without the promo clip. Post-run advert cards and " +
        "the in-app promotional banners are not touched. Unlocking the membership already " +
        "suppresses pre-rolls for members; this patch also works on its own.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ZOMBIES_RUN)

    execute {
        val advertLoader = AdvertLoaderFingerprint.method
        check((advertLoader.implementation?.registerCount ?: 0) >= 1) {
            "The ${advertLoader.definingClass} advert loader has no registers; cannot be " +
                "forced to return null."
        }

        // The original body already ends its "no advert" guards with `return-object v4`,
        // where `v4` was initialised to null. `v0` is a spare local of the static method
        // (11 registers, 5 parameters) and is dead at this point, so it is used instead of
        // hardcoding the original null register.
        advertLoader.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """,
        )
    }
}
