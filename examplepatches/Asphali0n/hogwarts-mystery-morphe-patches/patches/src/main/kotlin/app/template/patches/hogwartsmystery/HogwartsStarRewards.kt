package app.template.patches.hogwartsmystery

import app.morphe.patcher.patch.intOption

@Suppress("unused")
val multiplyHogwartsStarRewards = hogwartsPatch(
    name = "Reward choice multiplier",
    description = "Experimental. Multiplies the reward you pick on the \"Choose your reward\" screen by a whole number you choose: stars of an activity, creatures, login cards, seasons, friendship and romance.",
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

        // Calls redirected to code compiled from native/star_rewards.c, in this order:
        // - InteractionActionState::afterCompleteScript, which adds the reward picked after a star;
        // - getRequirements, where amounts are shown: ActivityRewardVC (the three buttons), creature, season, stamp card;
        // - rewardForId, where the picked reward is granted: creature, stamp card, friendship, romance, season.
        // The code takes the place of duDebugDrawTileCacheContours, a debug routine nothing refers to.
        editPotterLibraries(
            arm64 = listOf(
                PotterEdit(0x03428f50, "14644e94", "84904a94"),
                PotterEdit(0x02324e78, "ea639294", "c3a08e94"),
                PotterEdit(0x02865608, "06627d94", "df9e7994"),
                PotterEdit(0x039ba12c, "3d0f3894", "164c3494"),
                PotterEdit(0x03526d04, "475c4a94", "12994694"),
                PotterEdit(0x031ea60c, "a1725794", "cc8a5394"),
                PotterEdit(0x03525fa8, "3a844a94", "659c4694"),
                PotterEdit(0x03622490, "00934694", "28ab4294"),
                PotterEdit(0x03622970, "c8914694", "f0a94294"),
                PotterEdit(0x0399b428, "1aaf3894", "42c73494"),
                PotterEdit(
                    0x046cd130,
                    "ff0303d1ef3b026ded33036deb2b046de923056dfd7b06a9fc6f07a9fa6708a9f85f09a9f6570aa9" +
                        "f44f0ba9fd830191080040f90940201e0010201ef50301aa210080522840201e081140f9f40302aa" +
                        "f30300aa00013fd6a80240b9f50700f91f0500712b0e005400102c1ef6031faaf9018052fa99feb0" +
                        "5a430591e81300bd2009201ee01f00bd06000014f50740f9d6060091a80280b9df0208eb6a0c0054" +
                        "09038052e003162ae11f8052a80640f91f2003d5db22099b1ef60594680340b91f0500714bfeff54" +
                        "c9020012f703002afc031faaf8031faa350500110f00001406e4002f8041201ee71f40bde141201e" +
                        "4241201ee00313aa6341201ea441201ec541201e1ff60594680380b99c1300911f0308ebcafbff54" +
                        "18070091861e402d090fc81ae103172a28e1081b690740f92a011c8b08751e534001403d4309403d" +
                        "2801088b4905403900d8217e0b0540390101403d0209403da802090b70d8217e",
                    "e10300aae00308aa2d000014e10300aae00308aaa20740f93f000014a10740f921000014e80300aa" +
                        "e00301aa5055c717fe4fbfa9f30300aaf656c797681240f909000090208d42bd00a10ed1fe4fc1a8" +
                        "a430c717fd0f1ef8fe4f01a9ffc30ed1e10300aae0030091f30308aa1a83759708000090e0030091" +
                        "008d42bd9930c797e0030091e80313aa712bc797e0030091a0067397ffc30e91fe4f41a9fd0742f8" +
                        "c0035fd68973ff9029a106913f0009eb40000054662bc717e7ffff17fe0f1ef8f44f01a9f30300aa" +
                        "e00301aaf40301aa1cfec697200100b4e10300aae00313aabaa4829708000090600e40f9008d42bd" +
                        "7c30c79704000014e00313aae10314aac9ffff97e00313aaf44f41a9fe0742f8c0035fd6fe4fbfa9" +
                        "c80cff9008513491f30300aa5f0008eb000100548873ff9008f106915f0008eb80000054e00313aa" +
                        "b9ffff9703000014e00313aadcffff97e00313aafe4fc1a8c0035fd6" +
                        multiplierBytes,
                ),
            ),
            x64 = listOf(
                PotterEdit(0x033eb54e, "e82dad5001", "e801d64001"),
                PotterEdit(0x021d565d, "e87eca7102", "e814356202"),
                PotterEdit(0x02778d42, "e899931702", "e82ffe0702"),
                PotterEdit(0x039f2b62, "e879f5ef00", "e80f60e000"),
                PotterEdit(0x034ffd42, "e899233f01", "e8028e2f01"),
                PotterEdit(0x0319a5b8, "e8b30d7601", "e883e56501"),
                PotterEdit(0x034feefe, "e86dc43f01", "e83d9c2f01"),
                PotterEdit(0x03612ec7, "e8a4842e01", "e8145d1e01"),
                PotterEdit(0x03613317, "e854802e01", "e8c4581e01"),
                PotterEdit(0x039d2d9e, "e8cd85f200", "e83d5ee200"),
                PotterEdit(
                    0x047f8b40,
                    "554889e54157415641554154534883ec684885ff0f84d80300004989f648899578fffffff30f1145" +
                        "d4f30f114dcc488b07f30f1005276d09fd48897db8be01000000ff502041833e004c8975880f8e52" +
                        "020000f30f1005d96c09fdf30f5945d4f30f1145d031ffeb1e0f1f8000000000488b7d8048ffc74c" +
                        "8b75884963064839c70f8d1e020000498b5e084c8d347f48897d80beff000000e8336318008945c0" +
                        "428b34f385f67ec84e8d24f3488b45804189c54183e50141ffc54531ffeb25900f57f64889df410f" +
                        "28c0410f28c90f28d7f30f107dd0e845631800496334244939f77d8c4c89f949ffc74489f899f7fe" +
                        "498b4424080fb63488450f57c0f3440f2ac6c1e202f30f1075d4f3440f59c6488bbd78fffffff30f" +
                        "100ff30f104704f3",
                    "488b5508e9df000000488b5508e96d000000cccc534889fbe813060dff48c7c758fcffff48037b20" +
                        "f30f1005ec0000005be9da4b0cff4156534881ecb80300004889fb4989e64c89f7e84255affdf30f" +
                        "1005c60000004c89f7e8b24b0cff4889df4c89f6e8e7350cff4c89f7e83f89a4fd4889d84881c4b8" +
                        "0300005b415ec3534889fb488d05fcf9d1fe4839c27407e8bc350cffeb05e89bffffff4889d85bc3" +
                        "415653504989f64889fb4889f7e84e5d0bff4889df4885c0741b4889c6e87ea9e7fd488b7b18f30f" +
                        "10054e000000e83d4b0cffeb084c89f6e813fe0cff4889d84883c4085b415ec3534889fb488d05e1" +
                        "07f8fd4839c27416488d059af9d1fe4839c2740a4889dfe8e4fd0cffeb084889dfe88affffff4889" +
                        "d85bc3cc" +
                        multiplierBytes,
                ),
            ),
        )
    }
}
