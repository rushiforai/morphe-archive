package app.template.patches.hogwartsmystery

import app.morphe.patcher.patch.intOption

@Suppress("unused")
val multiplyHogwartsDuelDamage = hogwartsPatch(
    name = "Duel damage and healing multiplier",
    description = "Experimental. Multiplies the damage your opponent takes and the health you recover in duels and other turn-based fights. The damage you take is unchanged.",
) {
    val multiplier = intOption(
        key = "multiplier",
        default = 10,
        values = mapOf("2" to 2, "5" to 5, "10" to 10, "No limit" to Int.MAX_VALUE),
        title = "Damage and healing multiplier",
        description = "Whole number from 1. With 3, a hit of 10 takes 30 health. A hit stops at the health your opponent has left, and healing at your maximum. \"No limit\" gets there every time.",
        required = true,
    ) { it != null && it >= 1 }

    execute {
        // The added code ends with the multiplier, a little-endian float.
        val multiplierBytes = "%08x".format(Integer.reverseBytes(multiplier.value!!.toFloat().toRawBits()))

        // Assembled from native/duel_damage.S, placed in btGeneric6DofConstraint::setAxis, which nothing refers to.
        // The other edits, in this order: your healing and your hits, in a helper of CombatEncounterProgress::chooseCombatAbility; the effects
        // that last several turns, in a helper of procStatusEffects; the amount of these effects shown on the screen.
        editPotterLibraries(
            arm64 = listOf(
                PotterEdit(0x027252d4, "404c201e", "2f707f94"),
                PotterEdit(0x0272530c, "40cc201e", "19707f94"),
                PotterEdit(0x02724c04, "0028211e", "f9717f94"),
                PotterEdit(0x02724c74, "499340bd", "e90340bd"),
                PotterEdit(
                    0x04701370,
                    "ff8302d1ef3b046ded33056deb2b066de923076df44f08a9fd7b09a9fd4302912838402d2a0840bd" +
                        "f40302aaf30300aa0009281ec1092e1e0028211e41092a1e0128211e20c0211e0020201e67000054" +
                        "201ca14e1ffe04948b32402d8d0a40bd0f102e1ee219201e60092b1e81092c1e0028211ea1092d1e" +
                        "0128211e20c0211e0609221ec909221e0020201e4a09221ea7000054201ca14ec81ca64e0dfe0494" +
                        "061da84e68a642a9e119201e6309211e8209211ea109211e4409221e2509211ec008211e4709231e" +
                        "3009231e",
                    "40cc201e810040bd0206001c0208221e2340211e0378231e4068231ec0035fd6404c201efd7bbda9" +
                        "e82701a9e12300bd810040bd801640f905000094e12340bde82741a9fd7bc3a8c0035fd6fd7bbea9" +
                        "e007022d018b8097e207422d0038211e0068221e2303001c4208231e0078221efd7bc2a8c0035fd6" +
                        "fd7bbda9e82701a9e12300bde97205919f0209ebc00000540820201eed000054e00317aaecffff97" +
                        "040000140820201e45000054d7ffff97e12340bde82741a9fd7bc3a8e00300bd0028211ec0035fd6" +
                        multiplierBytes,
                ),
            ),
            x64 = listOf(
                PotterEdit(0x0261c977, "f30f115010", "e81eb22102"),
                PotterEdit(0x0261c99f, "f30f115010", "e8d0b12102"),
                PotterEdit(0x0261c23a, "f3410f5806", "e8b4b92102"),
                PotterEdit(0x0261c2bf, "f30f108690000000", "f30f1045c00f1f00"),
                PotterEdit(
                    0x04837b74,
                    "5541574156534881ec080100004889fb64488b0425280000004889842400010000f20f100e0f28c1" +
                        "f30f59c1f30f16d10f28f10f28ca0f28eaf30f59caf30f58c8f30f1046080f28d0f30f59d0f30f58" +
                        "d10f57c9f30f51caf30f101d8c7a05fd0f28d3f30f5ed1f30f59f2f30f59eaf30f59d0440f28c2f2" +
                        "0f100a0f28c1f30f59c1f30f16e10f28f90f28ccf30f59ccf30f58c8f30f1042080f28d0f30f59d0" +
                        "f30f58d10f57c9f30f51caf30f5ed9f30f59fb0f28ccf30f59cbf30f59d8f30f111c24f3",
                    "f30f115010f30f5dc1f3410f10100f57dbf30f5cdaf30f5dd8f30f59059f000000f30f5fc3c3f30f" +
                        "115010f30f5fc1f3410f1010488b7b284883ec08e8080000004883c4080f57c9c34883ec18f30f11" +
                        "442408f30f1154240ce89e39defdf30f5c44240cf30f104c2408f30f5fc1f30f590d4a000000f30f" +
                        "5dc14883c418c357564883ec08f3410f10160f57c9488d875c0100004939c6740c0f2ec17611e8a6" +
                        "ffffffeb0a0f2ec87605e85fffffff4883c4085e5ff30f1145c0f3410f5806c3" +
                        multiplierBytes,
                ),
            ),
        )
    }
}
