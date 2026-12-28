package app.polishapps.patches.polomarket.offers

import app.morphe.patcher.patch.resourcePatch
import app.polishapps.patches.polomarket.shared.CodeWord
import app.polishapps.patches.polomarket.shared.editDartLibrary
import app.polishapps.patches.polomarket.shared.replaceCode
import app.polishapps.patches.shared.Constants.COMPATIBILITY_POLOMARKET

@Suppress("unused")
val skipOfferOfTheDayAnimationPatch = resourcePatch(
    name = "Skip offer of the day animation",
    description = "Reveals the FriKasowa oferta dnia at once, without the video and shaking the phone.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_POLOMARKET)

    execute {
        editDartLibrary {
            // _showFrikasOfTheDayAnimation() marks the offer as revealed and returns when the campaign comes
            // without videos. Always take that way out.
            replaceCode(
                "offer of the day video check",
                listOf(
                    CodeWord(0x54000120), // b.eq +0x24 (no campaign)
                    CodeWord(0x6b16001f), // cmp w0, w22
                    CodeWord(0x540000e0), // b.eq +0x1c (no intro video)
                    CodeWord(0xb8407001), // ldur w1, [x0, #0x7]
                    CodeWord(0x340000a1), // cbz w1, +0x14
                    CodeWord(0x6b16005f), // cmp w2, w22
                    CodeWord(0x54000060), // b.eq +0xc (no main video)
                    CodeWord(0xb8407040), // ldur w0, [x2, #0x7]
                    CodeWord(0x35000220), // cbnz w0, <play the videos>
                ),
                0x14000009, // b +0x24
            )
        }
    }
}
