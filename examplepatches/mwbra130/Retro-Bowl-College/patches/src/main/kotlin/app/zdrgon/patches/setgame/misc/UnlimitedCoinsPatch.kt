package app.zdrgon.patches.setgame.misc

import java.util.logging.Logger

import app.morphe.patcher.patch.resourcePatch
import app.zdrgon.patches.setgame.shared.Constants.COMPATIBILITY_SET

@Suppress("unused")
val unlimitedCoinsPatch = resourcePatch(
    name = "Unlimited coins",
    description = "Your coin balance shows 999,999 everywhere the game checks it, so coin prices are always affordable. The shop's 10,000-coin pack button now just gives you the coins instead of opening the \$1.99 checkout, and you can tap it as often as you like. The app's over-the-air updates are turned off so an update cannot undo it.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SET)

    dependsOn(disableExpoOtaPatch)

    execute {
        val logger = Logger.getLogger(this::class.java.name)
        applyBundleEdits(
            get("assets/index.android.bundle"),
            listOf(

                BundleSite(
                    0x618e7f,
                    hexBytes("6c03017a0055000501030400"),
                    hexBytes("6f003f420f008e0b76007600"),
                    "coinsOf balance pin",
                ),

                BundleSite(
                    0x93b9c1,
                    hexBytes("2900002e02000203012e0000034001002a7f7300667f3f0100a632006400003dc94001006c7f760053000200015c00"),
                    hexBytes("2900002e0200012900012e010005760053000200015c00760076007600760076007600760076007600760076007600"),
                    "useBuyCoinsPack buy callback grant reroute",
                ),
            ),
            "Unlimited coins",
            logger,
        )
    }
}
