package app.template.patches.hogwartsmystery

import app.morphe.patcher.patch.intOption

@Suppress("unused")
val multiplyHogwartsCompanionXp = hogwartsPatch(
    name = "Friendship and romance experience multiplier",
    description = "Experimental. Multiplies the friendship and romance experience you earn with characters. Each has its own whole number.",
) {
    val friendship = intOption(
        key = "friendship",
        default = 10,
        values = mapOf("Unchanged" to 1, "No limit" to Int.MAX_VALUE),
        title = "Friendship multiplier",
        description = "Whole number from 1. With 10, 5 points become 50. One gain stops at the maximum level or, after it, at one friendship reward. \"No limit\" gets there every time.",
        required = true,
    ) { it != null && it >= 1 }

    val romance = intOption(
        key = "romance",
        default = 10,
        values = mapOf("Unchanged" to 1, "No limit" to Int.MAX_VALUE),
        title = "Romance multiplier",
        description = "Whole number from 1. One gain stops at the first romance level the story still locks, at the maximum level or, after it, at one romance reward. \"No limit\" gets there every time.",
        required = true,
    ) { it != null && it >= 1 }

    execute {
        // The added code ends with its two multipliers, little-endian integers.
        val multiplierBytes = listOf(friendship, romance).joinToString("") { "%08x".format(Integer.reverseBytes(it.value!!)) }

        // Compiled from native/companion_xp.c, placed in btGjkEpaSolver2::SignedDistance (sphere version), which nothing
        // refers to. Redirected calls, in this order: friendship in HPPlayer::applyRewardWithTracking, which grants the
        // experience, friendship activity result, friendship bar of a date, labels of a date, experience popup; romance in
        // applyRewardWithTracking, romance bar of a date, romance popup (twice); study session (twice).
        editPotterLibraries(
            arm64 = listOf(
                PotterEdit(0x031eca18, "0a875794", "7a265594"),
                PotterEdit(0x039fb188, "2e4d3794", "acec3494"),
                PotterEdit(0x02943c54, "7b2a7a94", "f9c97794"),
                PotterEdit(0x02940fd4, "9b357a94", "20d57794"),
                PotterEdit(0x0279f2dc, "cdd28094", "715c7e94"),
                PotterEdit(0x031ecbb4, "a3865794", "1a265594"),
                PotterEdit(0x02944064, "77297a94", "07c97794"),
                PotterEdit(0x027a7574, "8fb28094", "cf3c7e94"),
                PotterEdit(0x02da3b28, "22c16894", "624b6694"),
                PotterEdit(0x033d8634, "afa35094", "bc784d94"),
                PotterEdit(0x033ea1ec, "c15c5094", "ce314d94"),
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
                        "e728371e302a331e0028241e2128251e4228351eea9b02bdff9f02b9e9a302bdeba702bdecab02bd" +
                        "ffaf02b9ffdf00f9ff7f09a9eacb01b9ffa300b9a90317f8e6b302bde7b702bdf0bb02bdffbf02b9" +
                        "e0c302bde1c702bde2cb02bdffcf02b9fdb7803da88317f8e0030091e1430991a24302d11d570494" +
                        "88a3fef008b94bbd1f040071000f0054c0200035e8e340f9093140b989130034f6031f2aee03271e" +
                        "ef03271eeb03271ef303271ef403271eed03271e0949368bea2b41f9eb6f41f9015976f82c2140bd" +
                        "e86b41f940058b8bb44f392d6b000036090040f9286968f800013fd6081ca04e291ca14e4a1ca24e" +
                        "e8e340f9f603162aea2f41f9097976f8e86b41f92005402d230940bde96f41f90240211e2140211e" +
                        "6040211e4005898b69000036090040f9286968f8e36342bde67342bdf18342bde46742bde77742bd" +
                        "f28742bde56b42bdf07b42bd6308221ec608221e220a221ef18b42bd8408211ee708211e410a211e" +
                        "a508201e100a201e200a201e6328241ec428271e4128211e6228251e8328301e2028201ea20f2e2d" +
                        "a08317bcbfc317b8a14302d100013fd68409291ee69342bdf1a342bdef29241ee4b342bd85092a1e" +
                        "8309281ee79742bdf2a742bdce29251ee5b742bdf09b42bd6b29231ee3ab42bd0608261e1108311e" +
                        "0008241ee4bb42bd2708271e3208321e2108251ee8e340f94508301e4308231e4208241ec428271e" +
                        "0028211e8128251ee4c342bde5c742bd0028221ee2cb42bd262a321e093140b9b44f792dc328231e" +
                        "2128241e6328251e0028221ed60600118109211e8209231e8009201edf02096bad29211e942a221e" +
                        "732a201ec3f2ff542f000014c4420291e2430891e3430791e6030032e00314aae10315aae50313aa" +
                        "9e560494e01000366086402d628e422d640e40bd651e40bd0a38221e2938231e8838251e40092a1e" +
                        "2109291e0028211e0109281e0128211e",
                    "fd7bbfa9e3031aaa2400805237000094fa0301aafd7bc1a8c0035fd6fd7bbfa9e30314aa64008052" +
                        "30000094f40301aafd7bc1a8c0035fd6fd7bbfa9e30316aa0400805229000094f60301aafd7bc1a8" +
                        "c0035fd6fd7bbda9fa5301a9fb1300f9e3430091d7000094fa5341a9e11340f99402018b94021bcb" +
                        "fd7bc3a8c0035fd6fd7bbda9ff6301a9f91300f9e3430091cc000094f8e741a9fd7bc3a8c0035fd6" +
                        "fd7bbda9e80301a9e11300f9e00313aae11f40f9ed000094e11340f9e80341a9fd7bc3a853760214" +
                        "e80300aae00301aae10302aafc838117e80300aae00301aae10302aa0e848117fe5fbda9f65701a9" +
                        "f50301aaf70300aaf44f02a9f303042af40303aa4f60029400102e1e1600001260000036e00317aa" +
                        "f3347c97a0820091e10314aae2031faae303132a07000094e10300aae00316aaf44f42a9f65741a9" +
                        "fe5fc3a8c0035fd6ffc301d1687c0113e80b00fd1f2003d509200010fe6f02a93f0400f1fa6703a9" +
                        "f85f04a9f65705a9f44f06a9f30301aa36d968b8ab100054df0a00716b100054f50300aa1f2003d5" +
                        "e01d0010f403032a0840201ef70302aaff7f00a99c94aa97014444f9e0030091e20315aa54020837" +
                        "c4ffff97f50340f9950e00b40800b012e00315aa7f0208eb68b2889a197d169bb61e40f977b18097" +
                        "df0200ebea060054e00315aad5b58097a81240f9080008cb2c000014b7ffff97f50340f9750c00b4" +
                        "0800b012b88a40b9e00315aa7f0208eb68b2889a197d169b92b98097bb3a40f9f603002a1f03006b" +
                        "fa031faacb000054c10600718b000054e00315aa57b880971a1040f91f03166b7b03178b4a020054" +
                        "e00315aae103182ae4bc80970002003617070011e1060051e00315aa4bb880971a1040f9df02176b" +
                        "e0000054e00315aae103172ad9bc8097f7060011c0fe07370300001477031aebaa03005448031bcb" +
                        "0001629e01c1221e0018611e0800789e080500912a000014e00315aa28b08097a85240f9170008cb" +
                        "e00315aa51af8097f603002ad4000036a08204913eb3c597600000342800809203000014c87e4093" +
                        "080d00d1e802088b0001629e01c1221e0018611e0800789e15000014e00315aae103162ab5bc8097" +
                        "00020036e00315aaaeba80971f0400718b010054f803002ae90317cbe80ed89a0825189b1641208b" +
                        "74030036a042069123b3c597000300342800809217000014e8031faae90740f9c90000b429210091" +
                        "2afd5fc84a0500d12afd0bc8abffff353f0308eb28b3889a1f0113eb13c1939ae00313aaf44f46a9" +
                        "f65745a9e80b40fdf85f44a9fa6743a9fe6f42a9ffc30191c0035fd6080f00d1c802088bd1ffff17" +
                        "e80f1cfcf44f03a9f30303aa630040f9e4031f2afe5f01a9f40301aaf65702a9f70300aa41ffff97" +
                        "f50300aaf60301aaa00000b4e00317aa3b347c970840201e0200001408102e1e0041201e610640f9" +
                        "80820091e2031faa43008052760200f94affff970000229e610a40f9600600f98082009143008052" +
                        "0009201e0200389e0041201e41ffff97e80300aae00315aa680a00f9f44f43a9f65742a9fe5f41a9" +
                        "e80744fcc0035fd6fe0f1ef8f44f01a9f40300aa1f2003d5a0060010f30301aae593aa97886a41f9" +
                        "007c44f9e20313aa839e40f9e4031f2a010140f913ffff97819e00f9f44f41a9fe0742f8c0035fd6" +
                        "fe5fbda900102e1ef65701a9f703022af44f02a9f303042af40303aaf50301aaf60300aac4000036" +
                        "1f2003d580030010cd93aa97007c44f9ff337c97e17e4093e00315aae2031faa4300805213ffff97" +
                        "e20300aae00316aae10315aae30314aae403132af44f42a9f65741a9fe5fc3a8a4750214fe4fbfa9" +
                        "f30301aaf12a039400102e1ee10300aae00313aae2031faae3031f2afe4fc1a800ffff17636f6d70" +
                        "616e696f6e000000" +
                        multiplierBytes,
                ),
            ),
            x64 = listOf(
                PotterEdit(0x0319d4e9, "e8e2537601", "e862cd6c01"),
                PotterEdit(0x03a37d09, "e8c2abec00", "e87625e300"),
                PotterEdit(0x02869714, "e8b7910902", "e8850b0002"),
                PotterEdit(0x02865ed3, "e8f8c90902", "e8e0430002"),
                PotterEdit(0x026a175d, "e82e692602", "e8828b1c02"),
                PotterEdit(0x0319d6cb, "e800527601", "e89acb6c01"),
                PotterEdit(0x02869c93, "e8388c0902", "e838060002"),
                PotterEdit(0x026ab07b, "e8b0d12502", "e84bf61b02"),
                PotterEdit(0x02d190ec, "e83ff1be01", "e8da15b501"),
                PotterEdit(0x0339497f, "e89c0d5a01", "e8b15d4d01"),
                PotterEdit(0x033a8978, "e8a3cd5801", "e8b81d4c01"),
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
                        "660f3a21df280f119c24800300004c89e6ffd00f28a42480000000f30f16d4f30f1074242c0f28de" +
                        "f30f59dc0f28642470f30f58e30f29642470f30f59d60f285c2430f30f58da0f295c24300f289c24" +
                        "90000000f30f59de0f28542460f30f58d30f29542460f30f10942430030000f30f59d0f30f16d8f3" +
                        "0f10a42434030000f30f59e3f30f58e2f30f10942438030000f30f59d1f30f58d4f30f10a4244003" +
                        "0000f30f59e0f30f10ac2444030000f30f59ebf30f58ecf30f10a42448030000f30f59e1f30f58e5" +
                        "f30f10ac2450030000f30f59e8f30f599c2454030000f30f58ddf30f598c2458030000f30f58cbf3" +
                        "0f58942460030000f30f58a42464030000f30f588c2468030000f30f59d60f28442440f30f58c20f" +
                        "29442440f30f59e60f28442450f30f58c40f29442450f30f59ce0f28442410f30f58c10f29442410" +
                        "48ffc3488b8c24600200008b41304839c30f828efdffffe9db0000004c8d842430010000c7042401" +
                        "000000488d9424b0020000488d8c24700200004c89f74c89ee4d89f9e8f768110084c0f30f102519" +
                        "5302fd0f8490020000f2410f104704f2410f104f140f5cc1f3410f104f0c0f28d00f59d0f20f7cd2" +
                        "f3410f5c4f1c0f28d9f30f59d9f30f58da0f57e4f30f51e30f2e25e55102fd7222f30f1015af4f02" +
                        "fdf30f5ed4f30f12da0f59c3f30f59ca660f3a21c128410f1147240f5725fe74f3fce9220200000f" +
                        "57c00f294424400f57c00f294424500f57c00f294424100f57c00f294424700f57c00f294424300f" +
                        "57c00f294424600f286c2470f30f12c5f3410f104d00f3410f105504f3410f105d0866410f3a214d" +
                        "10100f59c80f28642430f30f12c466410f3a215514100f59d00f58d166410f3a215d18100f284c24" +
                        "60f30f12c10f59d8f3410f596d200f58daf3410f596524f30f58e5f3410f594d",
                    "4883ec084c89e941b801000000e89a0000004989d54883c408c34883ec084c89f941b803000000e8" +
                        "800000004989d74883c408c34883ec084c89f941b800000000e8660000004989d74883c408c34883" +
                        "ec084c89e941b800000000e84c0000004989d54883c408c341554154534889e1e8220300005b415c" +
                        "594901cc4d29ecc3415541546a004889e1e80903000059415c415dc35756524889df488b75b0e890" +
                        "0300005a5e5fe995dd0900cc55415741564154534489c34989ce4989f74989fce8bb85090089c583" +
                        "e501750af30f100534040000eb084c89e7e8a2fccbfd4189ec4983c7204c89ff4c89f631d289d9e8" +
                        "0f0000004889c24c89e05b415c415e415f5dc3554157415641554154534883ec284189cd4889f389" +
                        "c8d1f84898488d0df40300008b2c814885f60f8e5502000083fd020f8c4c0200004989d64989fff3" +
                        "0f110424660f57c0660f29442410488d3db7030000e826f091fe488bb08808000041f6c502755d4c" +
                        "8d7424104c89f74c89fae859f0e2fd4d8b364d85f60f8402020000b8ffffff7f4839c3480f4cc348" +
                        "0fafc54889c54d8b7e384c89f7e84e43dffd4c89f74939c70f8dfb000000e83d54dffd492b46200f" +
                        "57c0f2480f2ac0e9cf0000004c8d6424104c89e74c89fae84cf0e2fd4d8b3c244d85ff0f84a40100" +
                        "0044896c2404b8ffffff7f4839c3480f4cc34889442420458baf880000004c89ffe8ba62dffd4189" +
                        "c44d0377704c897424084531f64139c57c164585e47e11418d7424ff4c89ffe8e45ddffd4c8b7020" +
                        "488b442420480fafc54889c54539e57d3b4c89ff4489eee80470dffda801743641ffc5418d75ff4c" +
                        "89ffe8b15ddffd4c8b70204539ec74144c89ff4489eee8dd6fdffd41ffc5a80175d9eb0a4c8b6c24" +
                        "084d29f57d7f4c2b7424080f57c0f2490f2ac6f30f5a0c24f20f5ec1f2480f2cc048ffc0e9bf0000" +
                        "00e8e23ddffd4989c74d2bbea00000004c89f7e8003bdffd4189c441f6c501741a4981c620010000" +
                        "4c89f7e818f305ff48c7c1feffffff85c075074963cc4883c1fd4901cf0f57c0f2490f2ac7f30f5a" +
                        "0c24f20f5ec1f2480f2cc0eb634c89ff4489e6e8406fdffda80174524c89ffe8d466dffd85c07e46" +
                        "4189c64c89e8489949f7fe4d89f44929d4f644240401741a4981c7900100004c89ffe8a9f205ff48" +
                        "c7c1feffffff85c075074983c6fd4c89f14901cc0f57c0f2490f2ac4eb8f31c0488b4c24184885c9" +
                        "7405f048ff49084839c5480f4cc54839d8480f4fd84889d84883c4285b415c415d415e415f5dc341" +
                        "57415641554154534883ec104889cb4989f64989fd488b094531c0e8f4fcffff4989c74989d44885" +
                        "c0740a4c89efe8b5f9cbfdeb08f30f1005330100004c89234983c620488b73084c89f731d2f30f11" +
                        "44240cb902000000e80efdffff48894308f3480f2ac8488b7310f30f1044240cf30f59c8f3480f2c" +
                        "d14c89f7b902000000e8e5fcffff488943104c89f84883c4105b415c415d415e415fc34156535048" +
                        "89f34989fe488d3dc8000000e837ed91fe488bb8f8080000498b8e38010000498b86d0020000488b" +
                        "304889da4531c0e840fcffff498996380100004883c4085b415ec355415741564154534489c34989" +
                        "ce89d54989f74989fcf6c301750af30f10056a000000eb18488d3d65000000e8d4ec91fe488bb8f8" +
                        "080000e8c8f8cbfd4863f54c89ff31d2b902000000e839fcffff4c89e74c89fe89c24c89f14189d8" +
                        "5b415c415e415f5de9fbda0900534889f3e8e2af0c00f30f1005120000004889df4889c631d231c9" +
                        "5be9fdfbffffcccc0000803f636f6d70616e696f6e00cccc" +
                        multiplierBytes,
                ),
            ),
        )
    }
}
