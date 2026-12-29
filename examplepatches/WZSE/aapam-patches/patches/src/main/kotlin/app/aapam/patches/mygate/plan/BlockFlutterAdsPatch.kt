package app.aapam.patches.mygate.plan

import app.morphe.patcher.patch.resourceFile

internal fun blockFlutterAds() {
    val replacements = listOf(
        // --- Endpoints & Image CDN Sinkholes ---
        "https://cmp.mygate.com/".toByteArray(Charsets.UTF_8) to "http://127.0.0.1:9099//".toByteArray(Charsets.UTF_8),
        "https://classifieds-be.mygate.com/".toByteArray(Charsets.UTF_8) to "http://127.0.0.1:9099/blocked-ads/".toByteArray(Charsets.UTF_8),
        "https://cmp.mint-01.mgmaglev.xyz/".toByteArray(Charsets.UTF_8) to "http://127.0.0.1:9099/blocked/xyz".toByteArray(Charsets.UTF_8),
        "https://trill.mygate.com/".toByteArray(Charsets.UTF_8) to "http://127.0.0.1:9099////".toByteArray(Charsets.UTF_8),
        "/digital/campaign/".toByteArray(Charsets.UTF_8) to "/blocked/campaign/".toByteArray(Charsets.UTF_8),
        "/metrics/capture/campaign".toByteArray(Charsets.UTF_8) to "/blocked/capture/campaign".toByteArray(Charsets.UTF_8),

        // --- Feed Notice & Marketing Platform Sinkhole ---
        "mobile/noticeListing".toByteArray(Charsets.UTF_8) to "mobile/blockedNotice".toByteArray(Charsets.UTF_8),
        "/notice/unreadcount".toByteArray(Charsets.UTF_8) to "/notice/blocked_cnt".toByteArray(Charsets.UTF_8),

        // --- Feed Ad Card Type Neutralization ---
        "FEED_AD_CARD".toByteArray(Charsets.UTF_8) to "FEED_NO_CARD".toByteArray(Charsets.UTF_8),
        "FEED_AD_VIDEO".toByteArray(Charsets.UTF_8) to "FEED_NO_VIDEO".toByteArray(Charsets.UTF_8),
        "FEED_CARD_OVER_COVER".toByteArray(Charsets.UTF_8) to "FEED_CARD_NO_COVER__".toByteArray(Charsets.UTF_8),
        "FLOATING_HOMEPAGE_CARD".toByteArray(Charsets.UTF_8) to "FLOATING_HOMEPAGE_NONE".toByteArray(Charsets.UTF_8),
        "HOME_SCREEN_MASTHEAD_VIT".toByteArray(Charsets.UTF_8) to "HOME_SCREEN_MASTHEAD_OFF".toByteArray(Charsets.UTF_8),
        "COMMUNITY_SCREEN_MASTHEAD_VIT".toByteArray(Charsets.UTF_8) to "COMMUNITY_SCREEN_MASTHEAD_OFF".toByteArray(Charsets.UTF_8),
        "DAILY_HELP_MASTHEAD_VIT".toByteArray(Charsets.UTF_8) to "DAILY_HELP_MASTHEAD_OFF".toByteArray(Charsets.UTF_8),
        "GLOBAL_MASTHEAD_VIT".toByteArray(Charsets.UTF_8) to "GLOBAL_MASTHEAD_OFF".toByteArray(Charsets.UTF_8),
        // Dart one-byte string literals for feed ad content types (length prefix 0x86 = 3 * 2 | 0x80)
        byteArrayOf(0x86.toByte(), 'F'.code.toByte(), 'A'.code.toByte(), 'D'.code.toByte()) to
            byteArrayOf(0x86.toByte(), 'O'.code.toByte(), 'F'.code.toByte(), 'F'.code.toByte()),
        byteArrayOf(0x86.toByte(), 'P'.code.toByte(), 'U'.code.toByte(), 'L'.code.toByte()) to
            byteArrayOf(0x86.toByte(), 'N'.code.toByte(), 'O'.code.toByte(), 'P'.code.toByte()),

        // --- Spotlight Dynamic Widget Ads & Staging Metrics Sinkholes ---
        "/spotlight/widgets".toByteArray(Charsets.UTF_8) to "/blocklite/widgets".toByteArray(Charsets.UTF_8),
        "/spotlight/sgc/details".toByteArray(Charsets.UTF_8) to "/blocklite/sgc/details".toByteArray(Charsets.UTF_8),
        "/spotlight/kairos/widget/delete".toByteArray(Charsets.UTF_8) to "/blocklite/kairos/widget/delete".toByteArray(Charsets.UTF_8),
        "https://metrics.kappa.mgmaglev.xyz/".toByteArray(Charsets.UTF_8) to "http://127.0.0.1:9099/blocked/abcd/".toByteArray(Charsets.UTF_8),

        // --- Logical Plan & Tier Ad Banners ---
        // Prevent Dart feed repository and ad stores from evaluating user as Free/Ad-supported
        "SOCIETY_FREE_PLAN".toByteArray(Charsets.UTF_8) to "SOCIETY_DISA_PLAN".toByteArray(Charsets.UTF_8),
        "shouldShowAdTierBanner".toByteArray(Charsets.UTF_8) to "shouldHideAdTierBanner".toByteArray(Charsets.UTF_8),
        "ad_tag_enabled".toByteArray(Charsets.UTF_8) to "ad_tag_disable".toByteArray(Charsets.UTF_8),
        "adTagEnabled".toByteArray(Charsets.UTF_8) to "adTagDisabld".toByteArray(Charsets.UTF_8),
        "adTrackingDetails".toByteArray(Charsets.UTF_8) to "adTrackingBlocked".toByteArray(Charsets.UTF_8),

        // --- Feed Sponsored Notice Asset Neutralization ---
        "assets/images/svg/common/ic_notice_yellow.svg".toByteArray(Charsets.UTF_8) to "assets/images/svg/common/ic_notice_blockd.svg".toByteArray(Charsets.UTF_8),
    )

    listOf("lib/arm64-v8a/libapp.so", "lib/armeabi-v7a/libapp.so").forEach { entry ->
        try {
            val file = resourceFile(entry)
            if (file.exists()) {
                val bytes = file.readBytes()
                var modified = false
                val newBytes = bytes.clone()

                for ((target, replacement) in replacements) {
                    require(target.size == replacement.size) {
                        "Replacement length mismatch (${target.size} != ${replacement.size}) for ${target.decodeToString()}"
                    }
                    for (i in 0..(newBytes.size - target.size)) {
                        var match = true
                        for (j in target.indices) {
                            if (newBytes[i + j] != target[j]) {
                                match = false
                                break
                            }
                        }
                        if (match) {
                            for (j in replacement.indices) {
                                newBytes[i + j] = replacement[j]
                            }
                            modified = true
                        }
                    }
                }

                if (modified) {
                    file.writeBytes(newBytes)
                }
            }
        } catch (_: Exception) {
        }
    }
}
