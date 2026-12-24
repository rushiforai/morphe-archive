package app.template.patches.hogwartsmystery

import app.morphe.patcher.patch.intOption

@Suppress("unused")
val unlimitedHogwartsTimerToffees = hogwartsPatch(
    name = "Unlimited timer toffees",
    description = "Experimental. Regular, premium and add-time toffees are not used up. Opening a toffee screen tops up each kind to a minimum you choose, from 0 to 100.",
) {
    val minimum = intOption(
        key = "minimum",
        default = 1,
        title = "Minimum stock",
        description = "Whole number from 0 to 100. Opening a toffee screen tops up each kind of toffee to this number. 0 gives none.",
        required = true,
    ) { it != null && it in 0..100 }

    execute {
        // The compiled code ends with the minimum, a little-endian integer.
        val minimumBytes = "%08x".format(Integer.reverseBytes(minimum.value!!))

        // Four calls are redirected to code compiled from native/timer_toffees.c:
        // - HPPlayer::removeInventory, where every purchase paid with items takes them from the inventory;
        // - onViewLoaded of TimerSkipVC, CreatureExpeditionTimerSkipVC and TimerToffeeAddTimeVC, before they read the stock.
        // The code takes the place of duDebugDrawNavMeshPortals, a debug routine nothing refers to.
        editPotterLibraries(
            arm64 = listOf(
                PotterEdit(0x031e5858, "5e535894", "f4995394"),
                PotterEdit(0x03b163dc, "65b13294", "59d72e94"),
                PotterEdit(0x02832f90, "208e7e94", "a5647a94"),
                PotterEdit(0x03b22bac, "2d963294", "a4a52e94"),
                PotterEdit(
                    0x046cc028,
                    "802000b4ff4302d1e923026dfd7b03a9fc6f04a9fa6705a9f85f06a9f65707a9f44f08a9fdc30091" +
                        "f30300aae00301aaf40301aaa5fa05941f040071ab1d0054f5031f2af40300f90c000014680240f9" +
                        "e00313aa082540f900013fd6f40340f9f50f40b9e00314aab506001197fa0594bf02006bea1b0054" +
                        "e00314aae103152a96fa0594080440f9e8feffb4690240f90010201e094540bdf70300aae00313aa" +
                        "21008052281140f9f50f00b900013fd6e80640f9091940b93f0500718bfcff54f9031f2af70f00f9" +
                        "04000014390700113f230071c0fbff54091940b93f0500716bffff54ea031faa3b03113207000014" +
                        "e80640f9ea0b40f9091980b94a0500915f0109eb4afeff54e90a40f929150a8b3c7940393cffffb4" +
                        "f4031faa354100913a110091ea0b00f904000014940600919f021cebe0fdff54a87a74787f03086b" +
                        "61ffff54487b7478940600918b018052897e40929f021cebea0e40f9e903899a1829ab9b3f0f0071" +
                        "497b69781f2003d53629ab9b2c01005448e19a5268a4b7720001271ef90100343f0b007121fdff54" +
                        "f7830132530000143f1b0071800900543f13007161fcff5448e19a521710805268a4a7721710b072" +
                        "0001271e03000014171080521700b072010b402de00313aa680240f9e103172a0828211e4138291e" +
                        "020b40bd081940f90041201e00013fd6008b402de00313aa680240f9e103172a2129201e0041201e" +
                        "081940f900013fd6008b402de00313aa680240f9e103172a2129201e0041201e081940f900013fd6" +
                        "c08a402de00313aa680240f9e103172a2129201e0041201e",
                    "ffc301d1a91b0090f85f04a9f70300aa291d42f9f65705a9f50302aaf44f06a9f303042af40303aa" +
                        "f60301aaf80308aae8031faae12700a92d008052e9030091ea430091eb830091fe1b00f92f7968f8" +
                        "ec030d2aee0140398e000037cefd41d3ef05009102000014eebd40a9ed031f2a4e7928f86f7928f8" +
                        "280080528cfe0737e82741a91f0109eb01030054280200b4e92b42a92b0140394c0140397f010c6b" +
                        "410200542c008052eb030caa1f010cebc00000542c696b384d696b389f010d6b6c05009120ffff54" +
                        "7f0108ebe3000054e00317aae10316aae20315aa82aade971f0014eb94b29f9ae80318aae00317aa" +
                        "e10316aae20315aae30314aae403132af44f46a9fe1b40f9f65745a9f85f44a9ffc30191c99ede17" +
                        "fe0f1ef8f44f01a9f30301aaf40300aa06000094e00314aae10313aaf44f41a9fe0742f8a540d317" +
                        "ff8301d11f2003d5a0070010fe6702a9f85f03a9f65704a9f44f05a9a43dac97200400b4a81b00b0" +
                        "a91b00b00a1c00d0ab1b0090080d43f9291543f94a9144f9741d42f9f30300aaf6031faa17000090" +
                        "f8230091e8a700a9ea0f00f9f96e82b9156b76f8e00313aae10314aae20315aa4daade97230300cb" +
                        "7f0400f1eb00005400e4002fe00313aae10314aae20315aae4031f2a589cac97d6220091df6200f1" +
                        "e1fdff54f44f45a9f65744a9f85f43a9fe6742a9ff830191c0035fd6fe4fbfa9f30300aacfffff97" +
                        "e00313aafe4fc1a8357c8517fe0f1ef8f44f01a9f30301aaf40300aac7ffff97e00314aae10313aa" +
                        "f44f41a9fe0742f87466ac17746f666665657300" +
                        minimumBytes,
                ),
            ),
            x64 = listOf(
                PotterEdit(0x031949b1, "e88a9e7901", "e8fa2e6601"),
                PotterEdit(0x03b6911b, "e830dbd800", "e87ce8c800"),
                PotterEdit(0x0274267b, "e820841c02", "e8d7530b02"),
                PotterEdit(0x03b77cc1, "e86a4ad800", "e8a3fdc700"),
                PotterEdit(
                    0x047f78b0,
                    "554889e54157415641554154534883ec6848897db04885ff0f84650400004889f7488975a0e8c676" +
                        "1800488b5da085c00f8e4d04000031f6eb2e660f1f440000488b7db0488b07ff50484c8b7d8841ff" +
                        "c7488b5da04889dfe8937618004c89fe39c60f8d1b0400004889df48897588e88c761800488b4808" +
                        "4885c974cdf30f104144f30f1145d4488b7db0488b0f488945a8be01000000f30f1005517f09fdff" +
                        "5120488b75a8488b4608837818007e90c745cc00000000eb180f1f80000000008b4dccffc1894dcc" +
                        "83f9080f846fffffff837818007ee98b4dcc89cf81cf0080000089c948898d70ffffff31d2897dbc" +
                        "eb2266666666662e0f1f840000000000488b4608488b558048ffc2486348184839ca7dac4c8b4610" +
                        "4889d148c1e105450fb64c081e4d85c974de488955804901c831c04c8945904c894d98eb110f1f00" +
                        "48ffc04989c74c89f84d39cf74b2410fb74c401039cf75e84c8d78014d39cf4489fab90000000048" +
                        "0f45ca837dcc0677d5488b5e18410fb74440044c8d2440410fb74448044c8d2c40488d0d18643bfd" +
                        "488b8570ffffff486304814801c8ffe04c897dc041bf80000080f30f1005028009fdeb124c897dc0" +
                        "41bf80008080f30f10053a8309fdf3420f5804a3f3420f104ca304f3420f1054a308f30f5c4dd44c" +
                        "8b75b0498b064c89",
                    "554157415641554154534883ec384489cb4d89c74989cc4989d54889f54989fe488b0581cf370048" +
                        "8914244889442408b00131c9488b14cc0fb63240f6c6017507d1ee48ffc2eb08488b7208488b5210" +
                        "488974cc10488954cc20b901000000a801b80000000075cc488b442410483b442418754e4885c074" +
                        "32488b4c2420488b542428408a31403a327537bf010000004889fe4839f8740e448a0431488d7e01" +
                        "443a043274ea4839c672174889ef4c89ee4c89e2e8d7f96eff31c94c39f84c0f4df94c89f74889ee" +
                        "4c89ea4c89e14d89f84189d9e8a7c96eff4c89f04883c4385b415c415d415e415f5dc3cc41565350" +
                        "4889f34989fee8120000004c89f74889de4883c4085b415ee9e3f83fff4157415641554154534883" +
                        "ec20488d3dbb000000e8fa1999fe4885c0746e4889c3488b0553e0370048890424488b0558e03700" +
                        "4889442408488b054cb3380048894424104c8b3550ce37004531ed4c633d820000004e8b24ec4889" +
                        "df4c89f64c89e2e81cf96eff4929c77e170f57c04889df4c89f64c89e24c89f94531c0e850d09afe" +
                        "49ffc54983fd0375c24883c4205b415c415d415e415fc3534889fbe85dffffff4889df5be9072cf4" +
                        "fd415653504889f34989fee845ffffff4c89f74889de4883c4085b415ee9f6d299fecccc746f6666" +
                        "65657300" +
                        minimumBytes,
                ),
            ),
        )
    }
}
