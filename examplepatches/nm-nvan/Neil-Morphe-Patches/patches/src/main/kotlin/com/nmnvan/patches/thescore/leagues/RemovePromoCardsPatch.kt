package com.nmnvan.patches.thescore.leagues

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.nmnvan.patches.thescore.shared.Constants.COMPATIBILITY_THESCORE

/**
 * Turns the active Spotlight promotions for a page into cards (SpotlightItem), or returns null
 * when there are none. Used by league and tournament score lists and league news feeds.
 */
internal object SpotlightCardsFingerprint : Fingerprint(
    returnType = "Ljava/util/ArrayList;",
    parameters = listOf("Ljava/util/List;"),
    filters = listOf(
        fieldAccess(
            type = "Lcom/thescore/repositories/data/spotlights/SpotlightFeatureImage;",
            opcode = Opcode.IGET_OBJECT,
        ),
    ),
)

@Suppress("unused")
val removePromoCardsPatch = bytecodePatch(
    name = "Remove league promo cards",
    description = "Removes the promo and news card at the top of league and tournament pages, " +
        "such as streaming ads and bracket links.",
    default = true
) {
    compatibleWith(COMPATIBILITY_THESCORE)

    execute {
        // Null is the app's own "no cards" result; every caller handles it.
        SpotlightCardsFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """
        )
    }
}
