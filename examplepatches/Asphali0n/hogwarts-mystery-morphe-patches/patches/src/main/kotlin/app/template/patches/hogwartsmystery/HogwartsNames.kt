package app.template.patches.hogwartsmystery

@Suppress("unused")
val allowAnyHogwartsName = hogwartsPatch(
    name = "Allow any name",
    description = "Experimental. Accepts the first names, last names and pet names that the game's banned list refuses. Empty names, unsupported characters and names that are too long are still refused.",
) {
    execute {
        // Compiled from native/allow_name.c over the two NameFilter::allowName functions: one name, then first and last name.
        editPotterLibraries(
            arm64 = listOf(
                PotterEdit(
                    0x035f851c,
                    "ffc305d1fd7b11a9fc6f12a9fa6713a9f85f14a9f65715a9f44f16a9fd43049148d03bd5e80b00f9" +
                        "081540f9a8031ff828004039220440f909fd41d31f0100722901829a090100b4fa0300aa08010037" +
                        "2000c03d",
                    "29004039a900003728fd41d3a9000036290840f904000014280440f9a9ff0737290400910afda88a" +
                        "ec031faaeb030caa5f010ceba00000542c696b389f8500716c05009143ffff547f0108ebe0a79f1a" +
                        "c0035fd6",
                ),
                PotterEdit(
                    0x035f787c,
                    "ff8307d1fd7b18a9fc6f19a9fa671aa9f85f1ba9f6571ca9f44f1da9fd03069148d03bd5f40302aa" +
                        "e81700f9081540f9a8031ff828004039220440f909fd41d31f0100722901829ac90100b489024039" +
                        "8a0640f92bfd41d33f01007269018a9a090100b4f30300aaa80100372000c03d280840f9a0039a3c" +
                        "a8031bf80b000014f3031f2ae81740f9081540f9a9035ff81f0109eb20500054",
                    "28004039a800003709fd41d3a8000036280840f904000014290440f9a8ff07372804009129fda98a" +
                        "690100b40a154038290500d15f85007183ffff5449004039e900003728fd41d3e9000036490840f9" +
                        "06000014e0031f2ac0035fd6480440f969ff0737490400910afda88aec031faaeb030caa5f010ceb" +
                        "a00000542c696b389f8500716c05009143ffff547f0108ebe0a79f1ac0035fd6",
                ),
            ),
            x64 = listOf(
                PotterEdit(
                    0x035e5910,
                    "554889e54157415641554154534881eca80000004889bd58ffffff64488b042528000000488945d0" +
                        "0fb60689c1d1e9a801488b5608480f45ca4885c97415a8017518488b461048",
                    "0fb606a801750689c1d1e9eb04488b4e08a801750548ffc6eb04488b761031ff4885c9b800000000" +
                        "480f4fc14889fa4839f8740a488d7a01803c162172ee31c04839ca0f9cc0c3",
                ),
                PotterEdit(
                    0x035e4aa0,
                    "554889e54157415641554154534881ec080100004989d64889bdf0feffff64488b04252800000048" +
                        "8945d00fb60689c1d1e9a801488b5608480f45ca4885c9742e410fb60ef6c101741e498b4e084885" +
                        "c9741ca8017532488b4610488945900f10060f294580eb2ed1e94885c975e431db64488b04252800" +
                        "0000483b45d00f",
                    "0fb606a801750689c1d1e9eb04488b4e08a801750548ffc6eb04488b761031c04885c9480f4ec831" +
                        "ff4839f97450803c3e21488d7f0172f10fb602a801750689c1d1e9eb04488b4a08a801750548ffc2" +
                        "eb04488b521031ff4885c9b800000000480f4fc14889fe4839f8740a488d7e01803c322172ee31c0" +
                        "4839ce0f9cc0c3",
                ),
            ),
        )
    }
}
