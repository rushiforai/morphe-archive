package app.template.patches.hogwartsmystery

import app.morphe.patcher.patch.intOption

@Suppress("unused")
val multiplyHogwartsFriendshipXp = hogwartsPatch(
    name = "Friendship experience multiplier",
    description = "Experimental. Multiplies the friendship experience you earn with characters by a whole number you choose. Romance experience is not changed.",
) {
    val multiplier = intOption(
        key = "multiplier",
        default = 10,
        values = mapOf("No limit" to Int.MAX_VALUE),
        title = "Multiplier",
        description = "Whole number from 1. With 10, 5 points become 50. One gain stops at the maximum level or, after it, at one friendship reward. \"No limit\" gets there every time. 1 keeps the original experience.",
        required = true,
    ) { it != null && it >= 1 }

    execute {
        // The added code ends with its multiplier, a little-endian integer.
        val multiplierBytes = "%08x".format(Integer.reverseBytes(multiplier.value!!))

        // Compiled from native/friendship_xp.c, placed in btGjkEpaSolver2::SignedDistance (sphere version), which nothing
        // refers to. Redirected calls, in this order: HPPlayer::applyRewardWithTracking, which grants the experience, then the
        // screens that announce it: friendship activity, date (twice), experience popup and study session (twice).
        editPotterLibraries(
            arm64 = listOf(
                PotterEdit(0x031eca18, "0a875794", "7a265594"),
                PotterEdit(0x039fb188, "2e4d3794", "a5ec3494"),
                PotterEdit(0x02943c54, "7b2a7a94", "f2c97794"),
                PotterEdit(0x02940fd4, "9b357a94", "19d57794"),
                PotterEdit(0x0279f2dc, "cdd28094", "5e5c7e94"),
                PotterEdit(0x033d8634, "afa35094", "14784d94"),
                PotterEdit(0x033ea1ec, "c15c5094", "26314d94"),
                PotterEdit(
                    0x04736400,
                    "ed33016deb2b026de923036dfc2300f9f85f05a9f65706a9f44f07a9fd7b08a9fd030291ffc30bd1" +
                        "f60300aae0430891f30303aaf50302aaf40301aa081ca04ef7430791f84308911a550494e81b0932" +
                        "00e4006fe8d301b9e042803ce8e701b9e082813ca91900d0292940f9e8ff00f9e83b02bde84b02bd" +
                        "29410091e90b01f9e9031d32e91b02b9c102c03df303271ea91900d0f6030091e183803d7f2200b9" +
                        "600200adf42b01f9f82f01f9a006402da30a422db70a40bdb81a40bde6d341bde7e341bdf1d741bd" +
                        "f2e741bdf4db41bdf5eb41bda416442d1d0b331ee80a331e0908261e6a08271e0b08311e6c08321e" +
                        "0d08341e6e08351eef2a3d1e1829381e1d293d1ed708211e28292a1ee908221e6a292c1e2b0a211e" +
                        "ac292e1e4d0a221e7908331ee92a291e970a211e6b292d1ead0a221e9a08331e5b08331e1e08331e" +
                        "ed2a2d1e1728391eb62a40bdf0f341bdbc08331e3f08331ed92b391ede2b231eee2a3a1e37283b1e" +
                        "da2b3a1efb2b3b1efe2b221eff2a3c1ef7f741bdd30a331eb62b361e9d08301edc2b3c1efe29331e" +
                        "182b331e1d293d1e8808371e392b241e7b2b251e4829281eee6302bdff6702bdfe6b02bdff6f02b9" +
                        "fa7302bdfc7702bdf87b02bdff7f02b9f98302bdfb8702bdf68b02bdff8f02b9f3fb41bdb662462d" +
                        "b93a40bdba0a40bdbb1a40bdbc2a40bdfd9302bde89702bd297d41f9fe0342bdff0742bde80b42bd" +
                        "8a08331e8a292a1e0c0a251ed63b361ef83b381ec6083a1ee7083b1e310a3a1e520a3b1e940a3a1e" +
                        "b50a3b1e29292c1eec0a251e1939391ec628271e272a321e912a351ec00a201e030b231ec10a211e" +
                        "020b221ed20a3a1e140b3b1e6b292c1e6c0a251efd0f084e100a3c1ef70a3c1e730a3c1e240b241e" +
                        "250b251e350b3c1e0028231e2128221e422a341eac292c1eea031f323d1d084ee91b09b2c628301e" +
                        "e728371e302a331e0028241e2128251e",
                    "fd7bbfa9e3031aaa2400805220000094fa0301aafd7bc1a8c0035fd6fd7bbfa9e30316aa04008052" +
                        "19000094f60301aafd7bc1a8c0035fd6fd7bbfa9e3031aaa0400805212000094fa0301aafd7bc1a8" +
                        "c0035fd6fd7bbda9e80301a9e11300f9e00313aae11f40f975000094e11340f9e80341a9fd7bc3a8" +
                        "66760214e80300aae00301aae10302aa0f848117fe5fbda9f65701a9f50301aaf70300aaf44f02a9" +
                        "f303042af40303aa6660029400102e1e1600001260000036e00317aa0a357c97a0820091e10314aa" +
                        "e203132a07000094e10300aae00316aaf44f42a9f65741a9fe5fc3a8c0035fd6ff4301d1e80b00fd" +
                        "080000903f0400f1fe0f00f9f85f02a9f65703a9f44f04a9f30301aa16b546b96b080054df0a0071" +
                        "2b080054f50300aa1f2003d5200c0010f403022a0840201eff7f00a9b894aa97014444f9e0030091" +
                        "e20315aaceffff97e00340f9800600b40800b012171c40f97f0208eb75b2889a96b18097e80300aa" +
                        "e00340f9ff0208eb6a010054f3b58097e80340f901c1221e081140f9080008cb0001629e0018611e" +
                        "0800789e080500911500001472b08097e80340f9095140f9170009cbe00308aa9aaf8097080c0051" +
                        "187d4093f4000034e80340f90081049185b3c597280080921f0000711803889ae802188b01c1221e" +
                        "0001629e0018611e0800789ea97e169bea0740f9ca0000b44a2100914bfd5fc86b0500d14bfd0cc8" +
                        "acffff353f0108eb28b1889a1f0113eb13c1939ae00313aaf44f44a9f65743a9fe0f40f9f85f42a9" +
                        "e80b40fdff430191c0035fd6fe0f1ef8f44f01a9f40300aa1f2003d5e0020010f30301aa7094aa97" +
                        "886a41f9007c44f9e20313aa839e40f9e4031f2a010140f987ffff97819e00f9f44f41a9fe0742f8" +
                        "c0035fd6fe4fbfa9f30301aa992b039400102e1ee10300aae00313aae2031f2afe4fc1a891ffff17" +
                        "667269656e64736869700000" +
                        multiplierBytes,
                ),
            ),
            x64 = listOf(
                PotterEdit(0x0319d4e9, "e8e2537601", "e862cd6c01"),
                PotterEdit(0x03a37d09, "e8c2abec00", "e85c25e300"),
                PotterEdit(0x02869714, "e8b7910902", "e86b0b0002"),
                PotterEdit(0x02865ed3, "e8f8c90902", "e8c6430002"),
                PotterEdit(0x026a175d, "e82e692602", "e8568b1c02"),
                PotterEdit(0x0339497f, "e89c0d5a01", "e82d5b4d01"),
                PotterEdit(0x033a8978, "e8a3cd5801", "e8341b4c01"),
                PotterEdit(
                    0x0486a250,
                    "554154534881ec980300004989cf4989d54989f6f30f114424104989fc64488b0425280000004889" +
                        "842490030000488d9c24b00200004889dfe8925e1100488b05336233004883c010488903c7430808" +
                        "000000f30f10442410f30f114328f30f1143380f2805c65bf3fc488db424a00000000f2906488dbc" +
                        "2470020000e8ae581100410f100424488d8c24700200000f11413031ed892c24488d9424b0020000" +
                        "488d9c24f00200004c89f74c89ee4d89f84989d9e8e6e8ffff488dbc24a000000048c787b8010000" +
                        "000000000f57c00f118790000000c787c80100000200000089afa00000000f2805837ef3fc488d94" +
                        "24800300000f11024889dee8f06b1100f30f1025245602fd83f8010f84cb02000085c00f85900500" +
                        "00488b8c2460020000837930000f845c0300000f57c00f2944246031db4c8da424800300000f57c0" +
                        "0f294424300f57c00f294424700f57c00f294424100f57c00f294424500f57c00f29442440f30f10" +
                        "449920f30f1144242c488b34d9488bbc24f0020000488b8424700300004803bc2478030000a80174" +
                        "08488b0f488b4408ffffd0488b842460020000488b04d8f30f1010f30f107004f30f1078080f281d" +
                        "c477f3fc0f57d30f57f30f57fb488bbc24f8020000488b8424700300004803bc2478030000a8010f" +
                        "298c24900000000f298424800000007408488b0f488b4408fff30f109c2400030000f30f59daf30f" +
                        "10a42404030000f30f59e6f30f58e3f30f109c2408030000f30f59dff30f58dcf30f10a424100300" +
                        "00f30f59e2f30f10ac2414030000f30f59eef30f58ecf30f10a42418030000f30f59e7f30f58e566" +
                        "0f3a21dc10f30f59942420030000f30f59b42424030000f30f59bc2428030000f30f58f2f30f58fe" +
                        "660f3a21df280f119c24800300004c89e6ffd00f",
                    "4883ec084c89e941b801000000e86e0000004989d54883c408c34883ec084c89f941b800000000e8" +
                        "540000004989d74883c408c34883ec084c89e941b800000000e83a0000004989d54883c408c34883" +
                        "ec084c89e141b800000000e8200000004989d44883c408c35756524889df488b75b0e8a20100005a" +
                        "5e5fe9c1dd0900cc55415741564154534489c34989ce4989f74989fce8e785090089c583e501750a" +
                        "f30f1005d8010000eb084c89e7e8cefccbfd4189ec4983c7204c89ff4c89f689dae80f0000004889" +
                        "c24c89e05b415c415e415f5dc3554157415641554154534883ec284889f3448b25a30100004885f6" +
                        "0f8e110100004183fc020f8c0701000089d54989fef30f1144240c660f57c04c8d7c241066410f29" +
                        "07488d3d64010000e85bf091fe488bb0880800004c89ff4c89f2e899f0e2fd498b3f4885ff0f84c4" +
                        "00000041bfffffff7f4c39fb4c0f4cfb4c8b7738e89743dffd488b7c24104939c67d2ae88854dffd" +
                        "488b4c2410482b41200f57c0f2480f2ac0f30f5a4c240cf20f5ec1f2480f2cc048ffc0eb59e8fe3e" +
                        "dffd4989c6488b7c24104c2bb7a0000000e81a3cdffd83c0fd4c63e885ed741cbf2001000048037c" +
                        "2410e831f405ff85c048c7c0feffffff4c0f45e84d01ee0f57c0f2490f2ac6f30f5a4c240cf20f5e" +
                        "c1f2480f2cc04d0faffc488b4c24184885c97405f048ff49084939c7490f4cc74839d8480f4fd848" +
                        "89d84883c4285b415c415d415e415f5dc3415653504889f34989fe488d3d5a000000e851ef91fe48" +
                        "8bb8f8080000498b8e38010000498b86d0020000488b304889da4531c0e82efeffff498996380100" +
                        "004883c4085b415ec3534889f3e866b20c00f30f10050e0000004889df4889c631d25be955feffff" +
                        "0000803f667269656e647368697000cc" +
                        multiplierBytes,
                ),
            ),
        )
    }
}
