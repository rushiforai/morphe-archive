package app.template.patches.hogwartsmystery

import app.morphe.patcher.patch.intOption

@Suppress("unused")
val multiplyHogwartsStarRewards = hogwartsPatch(
    name = "Star rewards multiplier",
    description = "Experimental. Multiplies the reward you choose after each star of an activity by a whole number you choose, on the choice screen and when it is granted.",
) {
    val multiplier = intOption(
        key = "multiplier",
        default = 10,
        title = "Multiplier",
        description = "Whole number from 1, with no upper limit. With 10, 1 courage point becomes 10. 1 keeps the original rewards.",
        required = true,
    ) { it != null && it >= 1 }

    execute {
        // The compiled code ends with its multiplier, a little-endian float.
        val multiplierBytes = "%08x".format(Integer.reverseBytes(multiplier.value!!.toFloat().toRawBits()))

        // Two calls are redirected to code compiled from native/star_rewards.c:
        // - InteractionActionState::afterCompleteScript, where the chosen reward is appended to the granted Reward;
        // - ActivityRewardVC::onViewLoaded, where the three buttons read their amounts. Other screens sharing this
        //   controller are recognised by their callback and keep the original amounts.
        // The code takes the place of duDebugDrawTileCachePolyMesh, a debug routine nothing refers to.
        editPotterLibraries(
            arm64 = listOf(
                PotterEdit(0x03428f50, "14644e94", "56914a94"),
                PotterEdit(0x02324e78, "ea639294", "b7a18e94"),
                PotterEdit(
                    0x046cd4a8,
                    "001100b4ff0303d1ed33036deb2b046de923056dfd7b06a9fc6f07a9fa6708a9f85f09a9f6570aa9" +
                        "f44f0ba9fd830191080040f90940201e00102e1ef50301aa370040b941008052081140f92840201e" +
                        "f40302aaf30300aa00013fd6a80a40b9f87a1f53f71300f91f050071f81f00b96b0f0054ff0a0071" +
                        "6d0d0054f9031f2afa031faae80a00d1dc008052e80300f909000014fae740a9a80a80b9f81f40b9" +
                        "f71340f95a0700913903180b5f0308eb6a0d0054a81640f9",
                    "fe4fbfa9f30300aa2456c797681240f909000090205d45bd00a10ed1fe4fc1a8d22fc717fd0f1ef8" +
                        "fe4f01a9ffc30ed12ad040f9e90300aaf30308aaca0000b4480140f98a1500904ac134911f010aeb" +
                        "e0000054e80313aae00309aaffc30e91fe4f41a9fd0742f89b2ac717e0030091e10309aa3a827597" +
                        "08000090e0030091005d45bdb92fc797e0030091e80313aa912ac797e0030091c0057397ffc30e91" +
                        "fe4f41a9fd0742f8c0035fd6e10314aaddffff17" +
                        multiplierBytes,
                ),
            ),
            x64 = listOf(
                PotterEdit(0x033eb54e, "e82dad5001", "e8fdd94001"),
                PotterEdit(0x021d565d, "e87eca7102", "e87e396202"),
                PotterEdit(
                    0x047f8f50,
                    "554889e54157415641554154534881ec880000004885ff0f84780200004989f54889fb48899578ff" +
                        "fffff30f1145d4f30f114dd08b06488945b0488b07f30f1005cb6609fdbe02000000ff5020418b45" +
                        "0885c04c896db80f8e80020000488b4db083f9020f8e3d020000448d340989c8488945904531ff45" +
                        "31e4448975cceb234c8b65a049ffc44c8b6db849634508448b75cc4c8b7d984501f74939c40f8d3a" +
                        "020000498b451848",
                    "534889fbe817020dff48c7c758fcffff48037b20f30f1005880000005be9de470cffcccc41565348" +
                        "81ecb80300004889fb488b82a00100004885c0740c488d0dec972b00483908740a4889dfe8ef310c" +
                        "ffeb2e4989e64c89f7e82251affdf30f10053e0000004c89f7e892470cff4889df4c89f6e8c7310c" +
                        "ff4c89f7e81f85a4fd4889d84881c4b80300005b415ec3cc488b9540feffff4881ea58010000e981" +
                        "ffffffcc" +
                        multiplierBytes,
                ),
            ),
        )
    }
}
