package app.badfella.patches.wanderlog

import app.badfella.patches.util.Hermes98Bundle
import app.badfella.patches.util.Hermes98Edit
import app.badfella.patches.util.Hermes98Role
import app.badfella.patches.util.Hermes98Variant
import app.badfella.patches.util.hexBytes
import app.badfella.patches.util.writeIntLe

/*
 * Reviewed Wanderlog HBC98 contracts. Every entry binds a whole-function SHA-256 fingerprint
 * (2.227 through 2.233) to edit offsets relative to the function start. Builds that move code or
 * change these bodies fail closed instead of writing at a guessed absolute offset.
 */
private val roles = listOf(
    Hermes98Role("shouldShowSubscribeOrTrialModal", "shouldShowSubscribeOrTrialModal", listOf(
        Hermes98Variant(339, "675bc660a1b162adad8218c79fbf47d78a28895adff17cd13ea90aaab37ae68f", listOf(
            Hermes98Edit(57, hexBytes("6644"), hexBytes("d03e")),
            Hermes98Edit(177, hexBytes("6644"), hexBytes("d03e")),
            Hermes98Edit(327, hexBytes("17030503"), hexBytes("96039604")),
        )),
        Hermes98Variant(339, "f6334a5544bf687fdd5c9dd20b5d13fbb7130d50628ea4533762691940ad95d0", listOf(
            Hermes98Edit(57, hexBytes("5d44"), hexBytes("cd3e")),
            Hermes98Edit(177, hexBytes("5d44"), hexBytes("cd3e")),
            Hermes98Edit(327, hexBytes("17030503"), hexBytes("96039604")),
        )),
        Hermes98Variant(339, "3c2038ac09695c4e899418999a05d23f97a558bd90a6ec356ff4a93bfe4b62ea", listOf(
            Hermes98Edit(57, hexBytes("4644"), hexBytes("c13e")),
            Hermes98Edit(177, hexBytes("4644"), hexBytes("c13e")),
            Hermes98Edit(327, hexBytes("17030503"), hexBytes("96039604")),
        )),
        Hermes98Variant(339, "f1fe365954a50d302a6cd58c0e20964f847befdfeacff7daefd9f0b560336cbb", listOf(
            Hermes98Edit(57, hexBytes("4b4e"), hexBytes("0249")),
            Hermes98Edit(177, hexBytes("4b4e"), hexBytes("0249")),
            Hermes98Edit(327, hexBytes("17030503"), hexBytes("96039604")),
        )),
        Hermes98Variant(339, "35b60c97d4db42a780c1fb71962c9243e203d641e9495d5900a8ad6623f8e3cc", listOf(
            Hermes98Edit(57, hexBytes("ec4b"), hexBytes("ad46")),
            Hermes98Edit(177, hexBytes("ec4b"), hexBytes("ad46")),
            Hermes98Edit(327, hexBytes("17030503"), hexBytes("96039604")),
        )),
        Hermes98Variant(339, "791dff0db730f14e539214605d5598de1500339af069b9cfc687dc47be39fadc", listOf(
            Hermes98Edit(57, hexBytes("a84b"), hexBytes("8e45")),
            Hermes98Edit(177, hexBytes("a84b"), hexBytes("8e45")),
            Hermes98Edit(327, hexBytes("17030503"), hexBytes("96039604")),
        )),
    )),
    Hermes98Role("shouldShowUpgradeOrResubscribeModal", "shouldShowUpgradeOrResubscribeModal", listOf(
        Hermes98Variant(311, "4b09b04dec4ef2ee2ec94c1e69d3c5d9329ed207c49d426e143aae80f9dd2639", listOf(
            Hermes98Edit(39, hexBytes("6644"), hexBytes("d03e")),
            Hermes98Edit(161, hexBytes("6644"), hexBytes("d03e")),
        )),
        Hermes98Variant(311, "d92da194edcee05092770782bba14c2f9583f1dfd632be15dc43ed7426f74b3f", listOf(
            Hermes98Edit(39, hexBytes("5d44"), hexBytes("cd3e")),
            Hermes98Edit(161, hexBytes("5d44"), hexBytes("cd3e")),
        )),
        Hermes98Variant(311, "a7a7dfa08150b74f253677afeda8b40e8910f6ecd35e577ad7d2e46ca70b4b36", listOf(
            Hermes98Edit(39, hexBytes("4644"), hexBytes("c13e")),
            Hermes98Edit(161, hexBytes("4644"), hexBytes("c13e")),
        )),
        Hermes98Variant(311, "28312e1e7614107dfeafe6921c1f58f296d41624f442faa47465a04576808fae", listOf(
            Hermes98Edit(39, hexBytes("4b4e"), hexBytes("0249")),
            Hermes98Edit(161, hexBytes("4b4e"), hexBytes("0249")),
        )),
        Hermes98Variant(322, "85fffc4f0127f7b6d448b2e4422ee13f8f006e00a7a6c8a31bc94034b2f1f8e9", listOf(
            Hermes98Edit(47, hexBytes("ec4b"), hexBytes("ad46")),
            Hermes98Edit(169, hexBytes("ec4b"), hexBytes("ad46")),
        )),
        Hermes98Variant(322, "1a6bf9d1f00ac090a9e4c1930ea7c3c47c9ba55ce8269ebc96b757fa94b06250", listOf(
            Hermes98Edit(47, hexBytes("a84b"), hexBytes("8e45")),
            Hermes98Edit(169, hexBytes("a84b"), hexBytes("8e45")),
        )),
    )),
    Hermes98Role("shouldShowProBadge", "shouldShowProBadge", listOf(
        Hermes98Variant(318, "3664f06f95a5c148b5fdbffcf7bcc26f3149d4355fe02b7167a5be8074736e18", listOf(
            Hermes98Edit(46, hexBytes("6644"), hexBytes("d03e")),
            Hermes98Edit(168, hexBytes("6644"), hexBytes("d03e")),
        )),
        Hermes98Variant(318, "472d8678d6c290517fa2ba0aa93beec109cd28b8c10450abd96ef15851de82d2", listOf(
            Hermes98Edit(46, hexBytes("5d44"), hexBytes("cd3e")),
            Hermes98Edit(168, hexBytes("5d44"), hexBytes("cd3e")),
        )),
        Hermes98Variant(318, "a52cea4c1a384ff098bce025b752e992d8424865e2a036cf7971f05d5d178745", listOf(
            Hermes98Edit(46, hexBytes("4644"), hexBytes("c13e")),
            Hermes98Edit(168, hexBytes("4644"), hexBytes("c13e")),
        )),
        Hermes98Variant(318, "6a2411d4a32938f4d177cf4ddc9a6e6c211afb8340292886732adbde64eacad9", listOf(
            Hermes98Edit(46, hexBytes("4b4e"), hexBytes("0249")),
            Hermes98Edit(168, hexBytes("4b4e"), hexBytes("0249")),
        )),
        Hermes98Variant(322, "85fffc4f0127f7b6d448b2e4422ee13f8f006e00a7a6c8a31bc94034b2f1f8e9", listOf(
            Hermes98Edit(47, hexBytes("ec4b"), hexBytes("ad46")),
            Hermes98Edit(169, hexBytes("ec4b"), hexBytes("ad46")),
        )),
        Hermes98Variant(322, "1a6bf9d1f00ac090a9e4c1930ea7c3c47c9ba55ce8269ebc96b757fa94b06250", listOf(
            Hermes98Edit(47, hexBytes("a84b"), hexBytes("8e45")),
            Hermes98Edit(169, hexBytes("a84b"), hexBytes("8e45")),
        )),
    )),
    Hermes98Role("canUserStartSubscription", "canUserStartSubscription", listOf(
        Hermes98Variant(317, "80f020f35bf5a9280dcbd742d767f8eda0c10cdd81995e333d2930eb0ec11fe5", listOf(
            Hermes98Edit(33, hexBytes("6644"), hexBytes("d03e")),
            Hermes98Edit(155, hexBytes("6644"), hexBytes("d03e")),
        )),
        Hermes98Variant(317, "908d413423430074a88764318542200d8e7ea2cf71c37467017c6b39205ae3c3", listOf(
            Hermes98Edit(33, hexBytes("5d44"), hexBytes("cd3e")),
            Hermes98Edit(155, hexBytes("5d44"), hexBytes("cd3e")),
        )),
        Hermes98Variant(317, "f21c85c57eedb65ede180e157f27a6b761a38e6c635d06f86359f73f6e954045", listOf(
            Hermes98Edit(33, hexBytes("4644"), hexBytes("c13e")),
            Hermes98Edit(155, hexBytes("4644"), hexBytes("c13e")),
        )),
        Hermes98Variant(317, "fc165f3667d990c3170418ef69feafe1d650e0284d6bbcd466f0f99cb59e10f0", listOf(
            Hermes98Edit(33, hexBytes("4b4e"), hexBytes("0249")),
            Hermes98Edit(155, hexBytes("4b4e"), hexBytes("0249")),
        )),
        Hermes98Variant(317, "ec92d6a5b951ce0daff214198bad6ec0f0bce5b3aa97620b30fb481255d70a3d", listOf(
            Hermes98Edit(33, hexBytes("ec4b"), hexBytes("ad46")),
            Hermes98Edit(155, hexBytes("ec4b"), hexBytes("ad46")),
        )),
        Hermes98Variant(317, "62559fb01d2d000dcd4aa0a2f9b126f1f96966c36a546d93457c3294c067d41e", listOf(
            Hermes98Edit(33, hexBytes("a84b"), hexBytes("8e45")),
            Hermes98Edit(155, hexBytes("a84b"), hexBytes("8e45")),
        )),
    )),
    Hermes98Role("isTrialOrProUser", "isTrialOrProUser", listOf(
        Hermes98Variant(305, "e789ec94ea032c8c7775137151b25ec71faa9c161533310c89e5964dbb98aa48", listOf(
            Hermes98Edit(33, hexBytes("6644"), hexBytes("d03e")),
            Hermes98Edit(155, hexBytes("6644"), hexBytes("d03e")),
        )),
        Hermes98Variant(305, "b6c9e65e373ac2abc07acf3e08f0d2173da67aeb62a47edbaf1c5860fe9c229e", listOf(
            Hermes98Edit(33, hexBytes("5d44"), hexBytes("cd3e")),
            Hermes98Edit(155, hexBytes("5d44"), hexBytes("cd3e")),
        )),
        Hermes98Variant(305, "4da3f2057af05ba71d3e7bb3ed0f0d4d2ada1ed307a6b772500a5bfd6684d879", listOf(
            Hermes98Edit(33, hexBytes("4644"), hexBytes("c13e")),
            Hermes98Edit(155, hexBytes("4644"), hexBytes("c13e")),
        )),
        Hermes98Variant(305, "b2dc10a15d16fa21ee2eee14b63de1b0efda97fa82276a79430e52a39a1f364d", listOf(
            Hermes98Edit(33, hexBytes("4b4e"), hexBytes("0249")),
            Hermes98Edit(155, hexBytes("4b4e"), hexBytes("0249")),
        )),
        Hermes98Variant(305, "2aa7238ff79bb7352a76e41fe18b970591aaf8e6c31bc180f98316c3732957af", listOf(
            Hermes98Edit(33, hexBytes("ec4b"), hexBytes("ad46")),
            Hermes98Edit(155, hexBytes("ec4b"), hexBytes("ad46")),
        )),
        Hermes98Variant(305, "cbee6c94c80d2dbadb7667ae3cc36cd64a2a0319befb612f57b08513b00c8320", listOf(
            Hermes98Edit(33, hexBytes("a84b"), hexBytes("8e45")),
            Hermes98Edit(155, hexBytes("a84b"), hexBytes("8e45")),
        )),
    )),
    Hermes98Role("getUserTierFromLatestSubscription", "getUserTierFromLatestSubscription", listOf(
        Hermes98Variant(256, "1e7cfae8215431f4324ad9a830ca094c6d76e03e4b0f27ca38aba45fc811cb8a", listOf(
            Hermes98Edit(33, hexBytes("6644"), hexBytes("d03e")),
            Hermes98Edit(152, hexBytes("6644"), hexBytes("d03e")),
        )),
        Hermes98Variant(256, "b758cb10b1238843aa51d3b1af4d12712b92d6e63551eff6273c3523e642761f", listOf(
            Hermes98Edit(33, hexBytes("5d44"), hexBytes("cd3e")),
            Hermes98Edit(152, hexBytes("5d44"), hexBytes("cd3e")),
        )),
        Hermes98Variant(256, "a7067a58a040e11fe20956d73f92fb096a52904d204bd535224434f36edf4cf0", listOf(
            Hermes98Edit(33, hexBytes("4644"), hexBytes("c13e")),
            Hermes98Edit(152, hexBytes("4644"), hexBytes("c13e")),
        )),
        Hermes98Variant(256, "5f3aeb208f29498063755ae57bd2ce130c250864a918bdc9adc72da91a62e715", listOf(
            Hermes98Edit(33, hexBytes("4b4e"), hexBytes("0249")),
            Hermes98Edit(152, hexBytes("4b4e"), hexBytes("0249")),
        )),
        Hermes98Variant(256, "ef4072a547602ed9f98ada72243a987073891ef17b478df29d0d231076c4fb25", listOf(
            Hermes98Edit(33, hexBytes("ec4b"), hexBytes("ad46")),
            Hermes98Edit(152, hexBytes("ec4b"), hexBytes("ad46")),
        )),
        Hermes98Variant(256, "14876c1a158c7fd920830d0f56494faf3f45fb0b39a8a1d7cb71a2e7d59f6a09", listOf(
            Hermes98Edit(33, hexBytes("a84b"), hexBytes("8e45")),
            Hermes98Edit(152, hexBytes("a84b"), hexBytes("8e45")),
        )),
    )),
    Hermes98Role("RoundProButton", "RoundProButton", listOf(
        Hermes98Variant(549, "9177a98a0a239013429138728f08a0f6ea86f7a78c4ec68195de000d6466a880", listOf(
            Hermes98Edit(0, hexBytes("340700890301"), hexBytes("930076000000")),
        )),
        Hermes98Variant(549, "b2afb7a9948e9534b416a344c66630f3eb527d114b56515629ee310e686664b7", listOf(
            Hermes98Edit(0, hexBytes("340700890301"), hexBytes("930076000000")),
        )),
        Hermes98Variant(549, "53393fd06d7c33366b0995b59df2c5100c2d50320871efe8b137241a1aa2d883", listOf(
            Hermes98Edit(0, hexBytes("340700890301"), hexBytes("930076000000")),
        )),
        Hermes98Variant(549, "bbcaa15a7fbb8aed3e18ccdf485a2d140d9ae769fde41fa1be6539ef7e1b614f", listOf(
            Hermes98Edit(0, hexBytes("340700890301"), hexBytes("930076000000")),
        )),
        Hermes98Variant(541, "b625c7af0babd9d99c52068fe503c5e0a54f8ed6877f55c9b9aa00f70bae5f3e", listOf(
            Hermes98Edit(0, hexBytes("340700890301"), hexBytes("930076000000")),
        )),
        Hermes98Variant(549, "5a374dc256222eb162d4493889743496c2cd5c3d06f05d052c04ad5efadc780b", listOf(
            Hermes98Edit(0, hexBytes("340700890301"), hexBytes("930076000000")),
        )),
    )),
    Hermes98Role("canAutoShowSubscribeModal", "canAutoShowSubscribeModal", listOf(
        Hermes98Variant(259, "839db30872df4ee0890423f00ff9902b16b0042de8b203f7dca20d16fe0a1f4f", listOf(
            Hermes98Edit(0, hexBytes("340b00890601"), hexBytes("930076000000")),
        )),
        Hermes98Variant(259, "2ac22edbe28c2858dc5b60e5c211806db9389200c9c12fa3f900ef518f7a9a61", listOf(
            Hermes98Edit(0, hexBytes("340b00890601"), hexBytes("930076000000")),
        )),
        Hermes98Variant(259, "1621c8d5cd986c17ae052a7ad3c9fc22712f5144eccb2983f3fbb7b405661367", listOf(
            Hermes98Edit(0, hexBytes("340b00890601"), hexBytes("930076000000")),
        )),
        Hermes98Variant(258, "9171d0a786b6eed20d4456ce3138b32d2fd73b1469ea5dece6c91b8021219aca", listOf(
            Hermes98Edit(0, hexBytes("340b00890601"), hexBytes("930076000000")),
        )),
        Hermes98Variant(258, "a4e811cdf82a27823bb97ba6f31f3b9486b6f4d3dac8dfd749498f5bef994088", listOf(
            Hermes98Edit(0, hexBytes("340b00890601"), hexBytes("930076000000")),
        )),
        Hermes98Variant(258, "3a378ece5f672623a5d60afd85fa3652dffd31d9581959a2e199c3f594bd8c29", listOf(
            Hermes98Edit(0, hexBytes("340b00890601"), hexBytes("930076000000")),
        )),
    )),
    Hermes98Role("paywallGateA", "getCanAutoShowSubscribeModal_", listOf(
        Hermes98Variant(189, "f6f6deea8dfea57c88d7d79e565c8b6982e468d32522368da27333820fdf402f", listOf(
            Hermes98Edit(0, hexBytes("340400040389"), hexBytes("930076000000")),
        )),
        Hermes98Variant(189, "1cfb1c727104c6095c2cd3e22092533a4454121c717ec0895b08913d82af8e0d", listOf(
            Hermes98Edit(0, hexBytes("340400040389"), hexBytes("930076000000")),
        )),
        Hermes98Variant(189, "29ad7e405452b06858c6da96dbe86ded4f04e6cbedb6cc0e58d40af4be9b1865", listOf(
            Hermes98Edit(0, hexBytes("340400040389"), hexBytes("930076000000")),
        )),
        Hermes98Variant(188, "85d44238c83c05bf547e9a3f1eb157c9716d9a4329caba2ede60f32caa86548c", listOf(
            Hermes98Edit(0, hexBytes("340400040389"), hexBytes("930076000000")),
        )),
        Hermes98Variant(188, "42566eb614b43f6e9068ac6bd76c04c3024e51fd71c02fd3a095df2100319d6a", listOf(
            Hermes98Edit(0, hexBytes("340400040389"), hexBytes("930076000000")),
        )),
        Hermes98Variant(188, "8898a8f8ea61ecb7605ff1daac617b9a22aa2d03f21e7c9a0b14f2d4c744c508", listOf(
            Hermes98Edit(0, hexBytes("340400040389"), hexBytes("930076000000")),
        )),
    )),
    Hermes98Role("paywallGateB", "getCanAutoShowSubscribeModal_", listOf(
        Hermes98Variant(257, "a06e48f1758f81b9b552e24fc34be8a3fa8f06383b0bd02ec4db30cb5e2c7346", listOf(
            Hermes98Edit(0, hexBytes("340500340601"), hexBytes("930076000000")),
        )),
        Hermes98Variant(257, "0c7b1888fadf823a8341f1288bf976154edc1edb72fd2802c768b42e78015a6f", listOf(
            Hermes98Edit(0, hexBytes("340500340601"), hexBytes("930076000000")),
        )),
        Hermes98Variant(257, "a1b2e254f5cbedc82d006895e772a6e3edf4e49d0bbc5d67340ff1f731dc0676", listOf(
            Hermes98Edit(0, hexBytes("340500340601"), hexBytes("930076000000")),
        )),
        Hermes98Variant(257, "b2c6f740a0907927d038d2ea1a98209a6a66777b067d7a243102c40c5245fc1c", listOf(
            Hermes98Edit(0, hexBytes("340500340601"), hexBytes("930076000000")),
        )),
        Hermes98Variant(253, "f49c06fc9eea9ff87423cdfdd4414ad468cc50da716288528b1c2f341f49fb15", listOf(
            Hermes98Edit(0, hexBytes("340500340601"), hexBytes("930076000000")),
        )),
        Hermes98Variant(257, "f2f47aefa2c0f9b3d599668e6692a6aedd0f367bd7a1e2bcfdf5944218d01f0a", listOf(
            Hermes98Edit(0, hexBytes("340500340601"), hexBytes("930076000000")),
        )),
    )),
    Hermes98Role("DarkModeContextProvider", "DarkModeContextProvider", listOf(
        Hermes98Variant(297, "739b05e3096869916c618baf0fab4e0c6ec583b2d9c1087ed6b0d984adb62bb6", listOf(
            Hermes98Edit(190, hexBytes("b2510a"), hexBytes("b2030a")),
            Hermes98Edit(229, hexBytes("d32a0809"), hexBytes("d3040809")),
        )),
        Hermes98Variant(297, "f0793d00d9421da5e815edb9033cdc5ba7b3374002cd6d5afeb8cdf6e56e25a8", listOf(
            Hermes98Edit(190, hexBytes("b2510a"), hexBytes("b2030a")),
            Hermes98Edit(229, hexBytes("d32a0809"), hexBytes("d3040809")),
        )),
        Hermes98Variant(297, "8efbbec175a4cc0fd4eb9659cf1fa146929abc578082f6bd6a00c2d674574e68", listOf(
            Hermes98Edit(190, hexBytes("b2510a"), hexBytes("b2030a")),
            Hermes98Edit(229, hexBytes("d32a0809"), hexBytes("d3040809")),
        )),
        Hermes98Variant(296, "99bf9666f316270ca89fcccd501ebe608524270aab63c9376b01368ffdeaf38f", listOf(
            Hermes98Edit(189, hexBytes("b2510a"), hexBytes("b2030a")),
            Hermes98Edit(228, hexBytes("d32a0809"), hexBytes("d3040809")),
        )),
        Hermes98Variant(296, "a4d59d80a7291238c33d10ea5c8cfebff02b5a430b74afcb710dbe89e1cf7250", listOf(
            Hermes98Edit(189, hexBytes("b2510a"), hexBytes("b2030a")),
            Hermes98Edit(228, hexBytes("d32a0809"), hexBytes("d3040809")),
        )),
        Hermes98Variant(296, "703b1d0f7a07e310d8c9c0b67161be53d70daf7d2b207631bb1770523b5778f4", listOf(
            Hermes98Edit(189, hexBytes("b2510a"), hexBytes("b2030a")),
            Hermes98Edit(228, hexBytes("d32a0809"), hexBytes("d3040809")),
        )),
    )),
)

private const val BILLING_HEADLINE = "Pro guides you from idea to itinerary"
private const val BILLING_REPLACEMENT = "Pro is Activated by BadFella for you!"
private const val PROFILE_KEY = "Get Pro"
private const val PROFILE_LABEL = "Pro Activated"
private const val PROFILE_STORAGE = "faRedditSquare"

internal fun patchWanderlogBundle(stock: ByteArray): ByteArray {
    val bundle = Hermes98Bundle.parse(stock)
    val result = bundle.patchRoles(roles)

    // The billing screen headline lives in a longer "{{siteName}} ..." translation string.
    val headline = bundle.findContainingEntry(BILLING_HEADLINE)
    val headlineText = bundle.string(headline)
    check(headlineText.indexOf(BILLING_HEADLINE) == headlineText.lastIndexOf(BILLING_HEADLINE)) {
        "Wanderlog billing headline is ambiguous"
    }
    check(BILLING_HEADLINE.length == BILLING_REPLACEMENT.length) { "Wanderlog billing headline length changed" }
    BILLING_REPLACEMENT.toByteArray(Charsets.ISO_8859_1).copyInto(
        result, bundle.rawOffset(headline) + headlineText.indexOf(BILLING_HEADLINE),
    )

    // Repoint the profile "Get Pro" label at the unused faRedditSquare storage.
    val keyEntry = bundle.findExactEntry(PROFILE_KEY)
    val labelEntry = bundle.findExactEntry(PROFILE_STORAGE)
    val labelOffset = bundle.rawOffset(labelEntry) - bundle.storageOffset
    check(labelOffset >= 0 && labelOffset < (1 shl 23)) { "Wanderlog profile label storage is invalid" }
    PROFILE_LABEL.toByteArray(Charsets.ISO_8859_1).copyInto(result, bundle.rawOffset(labelEntry))
    writeIntLe(result, bundle.entryOffset(keyEntry), (PROFILE_LABEL.length shl 24) or (labelOffset shl 1))

    bundle.seal(result)
    return result
}
