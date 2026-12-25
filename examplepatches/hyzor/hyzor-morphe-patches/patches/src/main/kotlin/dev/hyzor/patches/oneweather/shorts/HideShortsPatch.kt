/*
 * Copyright 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 *
 * Ported from the 1Weather patches in hxreborn/morphe-patches (GPL-3.0-only),
 * re-resolved for 13.2.0.
 */

package dev.hyzor.patches.oneweather.shorts

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import dev.hyzor.patches.oneweather.shared.Constants.ONE_WEATHER
import dev.hyzor.patches.oneweather.shared.Constants.TODAY_CARDS_ORDER
import dev.hyzor.patches.shared.signature.spoofCertificateHeaderPatch

@Suppress("unused")
val hideShortsPatch = patch(
    name = "Hide Shorts",
    description = "Hides the 1Weather Shorts card from the Today screen.",
) {
    compatibleWith(ONE_WEATHER)
    dependsOn(spoofCertificateHeaderPatch)

    execute {
        // The remote-config map of card ids -> order; the getter is patched to return a
        // defensive copy with the SHORTS key removed.
        val todayCards = classDefBy(TODAY_CARDS_ORDER).instanceFields
            .singleOrNull { it.type == "Ljava/util/Map;" }
            ?: throw PatchException("$TODAY_CARDS_ORDER has no card map field")

        TodayCardsFingerprint.method.addInstructions(
            0,
            """
                iget-object v0, p0, $TODAY_CARDS_ORDER->${todayCards.name}:Ljava/util/Map;
                new-instance p0, Ljava/util/LinkedHashMap;
                invoke-direct { p0, v0 }, Ljava/util/LinkedHashMap;-><init>(Ljava/util/Map;)V
                const-string v0, "SHORTS"
                invoke-virtual { p0, v0 }, Ljava/util/LinkedHashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;
                return-object p0
            """,
        )
    }
}
