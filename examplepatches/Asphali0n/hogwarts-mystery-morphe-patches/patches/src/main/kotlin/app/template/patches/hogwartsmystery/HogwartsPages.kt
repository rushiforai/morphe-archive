package app.template.patches.hogwartsmystery

@Suppress("unused")
val noHogwartsPageConsumption = hogwartsPatch(
    name = "No page consumption",
    description = "Experimental. Keeps your pages when you replay an event in the Memory Book or exchange pages for notebooks. Memory Book events can be started at any balance.",
) {
    execute {
        // Three calls are redirected to code compiled from native/keep_pages.c: the affordability check
        // (HPPlayer::canAfford), the debit (HPPlayer::spend) and the exchange of pages for notebooks.
        // The code takes the place of duDebugDrawTileCacheLayerAreas, a debug routine nothing refers to.
        editPotterLibraries(
            arm64 = listOf(
                PotterEdit(0x031e1d4c, "20013fd6", "adaa5394"),
                PotterEdit(0x0363b818, "464c4694", "29444294"),
                PotterEdit(0x031e1860, "30635894", "2aac5394"),
                PotterEdit(
                    0x046cc800,
                    "ff0303d1ee1300fded33036deb2b046de923056dfd7b06a9fc6f07a9fa6708a9f85f09a9f6570aa9" +
                        "f44f0ba9fd830191360040f9f30301aaf40300aae11f80522840201e0940201ec81240b9d7c24039" +
                        "d8c640390005001182f80594680240f9c61640bd0100b052015c0033f503002ae00314aa00c9403d" +
                        "01d1403d09cd403908d540392905001100d8217e22d8217e080500112301221e0401221ec116432d" +
                        "0018091f4214091f6318091f0610201e8514091fc42640bd72f80594880240f900102e1ee00314aa" +
                        "61008052081140f900013fd6f80700f9381300b417130034aa3e0853ac5e1053ed1b8052e90b9e52" +
                        "af7e1853a81e0012517d0d1be90da072f9031faa807d0d1bf0031faa4e7d091b0a0083520b7d091b" +
                        "2a020a0bef7d0d1be04705294a3d0012897d091b0cfc8352311090520c000c0b4a7d111bce7d0f53" +
                        "8c3d0012ef1f00b9ef0120118c7d111b51208052ef3d00123100a072297d07534a7d0f53ef7d111b" +
                        "ce1d18126b7d1753087d0d1b8c7d1753291d10124a211812c901092a4a410c2a29010b2ae81b00b9" +
                        "e81d08126b01082a3801082a5a010b2a06000014e8c340a93903178b100600911f0208eb400c0054" +
                        "0e02221efc031faaf00b00f92e000014680700118003221ec41e40bd0101221ec28e422dcc11091f",
                    "fe0f1cf8f85f01a9f80300aae00302aaf65702a9f703042af60301aaf44f03a9f30303aaf40302aa" +
                        "f50308aa490000940003003400e4006fe00315aae10316aabf2a00f9a08200ada08201ada002803d" +
                        "fa1b0294a0620091e10314aaf71b0294481c0090e10314aae20313aa002541f928008052e3031faa" +
                        "a8120139f44f43a9f65742a9f85f41a9fe0744f8473ed317e80315aae00318aae10316aae20314aa" +
                        "e30313aae403172af44f43a9f65742a9f85f41a9fe0744f8d763ac17fe0f1df8f65701a9f50300aa" +
                        "e00301aaf44f02a9f30302aaf40301aaf60308aaf59db897e10300aae80316aae00315aae20314aa" +
                        "e30313aae4031f2af44f42a9f65741a9fe0743f8bfffff17fe57bea9f50300aae00302aaf44f01a9" +
                        "f30302aaf40301aa0c000094a0000034f44f41a9e0bb40b2fe57c2a8c0035fd6e10314aae20313aa" +
                        "e00315aaf44f41a9fe57c2a870a8de17081c00d00b004039098d44f96b00003768fd41d302000014" +
                        "080440f92c014039ec0000378afd41d3eb0000360b0840f9ec000036290940f9060000142a0540f9" +
                        "6bff07370b0400916cff073729050091e0031f2a880100b41f010aeb41010054290500d16a0500d1" +
                        "080100b44b6968382c696838080500d17f010c6b60ffff54e0031f2ac0035fd620008052c0035fd6",
                ),
            ),
            x64 = listOf(
                PotterEdit(0x0319042b, "ff90e8000000", "e8b07c660190"),
                PotterEdit(0x0362eb00, "e8bb402d01", "e87f961c01"),
                PotterEdit(0x0318fe1a, "e871e97901", "e8a9836601"),
                PotterEdit(
                    0x047f80e0,
                    "554889e54157415641554154534883ec78f30f114dc8f30f1145d44989f74989fe488b1e0fb64330" +
                        "488945b8440fb663318b7b10ffc7beff000000e8f06d1800498b170fb64a320f57c0f30f2ac1f30f" +
                        "107dd4f30f59c7f30f106314f30f104b18f30f58c4f30f10731c0fb64a34f30f2ad1f30f59d7f30f" +
                        "58d60fb64a33ffc1f30f2ad9f30f59dff30f58dc48899d68fffffff30f10632489c30fb64235ffc0" +
                        "f30f2ae8f30f59eff30f58ee89de81e6ffffff0081ce00000080f30f1035fe7609fd4c89f7e8866d" +
                        "1800498b06f30f1005ab7409fd4c89f7be03000000ff50204c8965984d85e40f84b002000048837d" +
                        "b8000f84a502000089dac1ea1089d9c1e9180fb6c369c0df0000008945b469c081800000c1e8170f" +
                        "b6f769f6df00000069fe818000000fb6d24469c2df0000004169d08180000069c9df00000048894d" +
                        "8881c1000800000fb7c9c1ef0f81e700ff0100c1ea0781e20000ff0109c709d769c90201010081e1" +
                        "000000ff09cf897dac4889b578ffffff8d96001800000fb7d269f2818000004c894580418d90e01f" +
                        "00000fb7d269d281800000c1",
                    "55415741564155415453504489cd4d89c64989cf4989d44989f54889fb4889cfe80301000085c074" +
                        "4f0f57c00f1143400f1143300f1143200f1143100f110348c74350000000004889df4c89e6e8fe03" +
                        "0900488d7b184c89fee8f2030900c6434401488b3d270539004c89fe4c89f231c9e81aef3fffeb17" +
                        "4889df4c89ee4c89e24c89f94d89f04189e9e811c899fe4889d84883c4085b415c415d415e415f5d" +
                        "c3cccccc41574156415453504889cb4989d64989f74989fc4889d7e87009cdfe4c89e74c89fe4889" +
                        "c24c89f14989d84531c9e829ffffff4c89e04883c4085b415c415e415fc3cccc41574156534889d3" +
                        "4989f64989ff4889d7e82a00000085c0741048b8ffffffffff7f00005b415e415fc34c89ff4c89f6" +
                        "4889da5b415e415fe93bf16effcccccc488b0d31ab38000fb607a801750689c2d1eaeb04488b5708" +
                        "440fb60141f6c00175074489c6d1eeeb04488b7108a801750548ffc7eb04488b7f1041f6c0017505" +
                        "48ffc1eb04488b491031c04885d2741d4839f275184889d64883ee017210448a4417ff443a4411ff" +
                        "4889f274ebc3b801000000c3",
                ),
            ),
        )
    }
}
