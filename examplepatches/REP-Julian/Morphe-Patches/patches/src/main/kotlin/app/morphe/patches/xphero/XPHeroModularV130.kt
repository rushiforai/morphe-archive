package app.morphe.patches.xphero

import app.morphe.patches.xphero.shared.Constants.XP_HERO
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.patch.booleanOption
import java.security.MessageDigest

/** Experimental, version-pinned modules for XP Hero 26.2.0. */
private object XP130 {
    const val COST = "assets/bin/Data/c48bf6e962b374c2d829c84217571712"
    const val PRODUCTS = "assets/bin/Data/9724a45587522461cb852200a35b8362"
    // Original 27.0.0 XAPK, SHA-256 validated separately.
    const val COST_27 = "assets/bin/Data/179681ef212334eb2bbada9b18361707"
    const val PRODUCTS_27 = "assets/bin/Data/cb943993aad0a47aebbe7ec0a060976a"
    // Original 27.2.0 XAPK, SHA-256 validated separately.
    const val COST_27_2 = "assets/bin/Data/756d2c27ae42249faac90ee7cad59a5e"
    const val PRODUCTS_27_2 = "assets/bin/Data/96ad12508e68c4365aeb9bb3e82789c8"
    // Original 29.0.0 APKS, SHA-256 validated separately.
    const val COST_29 = "assets/bin/Data/f84d30701149946f38aaa662c3ad0ba5"
    const val PRODUCTS_29 = "assets/bin/Data/e7185b0955d864cccbdc1a9d324f862f"
    // Original 29.1.0 XAPK, SHA-256 validated separately.
    const val COST_29_1 = "assets/bin/Data/30bde28d024a14ee2b5b525ac413195f"
    const val PRODUCTS_29_1 = "assets/bin/Data/0e6708103ee714fdeb58bfeee6235f73"
    const val HERO_LEVEL = "assets/bin/Data/00199bb5af76d48728e982d6a69b40eb"
    const val HERO_LEVEL_29 = "assets/bin/Data/4dca17b90fa2140a8b45fec9aad17210"
    const val HERO_LEVEL_29_SHA = "9bbed5d9bf58ced7df654f25e9a74a23f444eca473bd619d0b7e18cf1e8670a6"
    const val HERO_STAR = "assets/bin/Data/02ce5273e9c794059afe2ada0670d172"
    const val HERO_STAR_27 = "assets/bin/Data/ad2670771b384455ebef2391d9ec5592"
    const val HERO_STAR_27_2 = "assets/bin/Data/2ede4b2afa6744863b5c68a80eaa98a4"
    const val HERO_STAR_29 = "assets/bin/Data/6f966f0046204416e94f3bf9bac46dbd"
    const val HERO_EVOLVE = "assets/bin/Data/c71e9b16a78284852b30650ca0ebbf2e"
    // Verified against the original XP Hero 27.0.0 base APK (93 data rows).
    const val HERO_EVOLVE_27 = "assets/bin/Data/f7768fb39186946c1becf3280715fc7b"
    const val HERO_EVOLVE_27_SHA = "b1b798d3f78de28869c7e40cf29751dfa12947221bd34fdc8b823ef96b5cfd5f"
    // Verified against the original XP Hero 29.0.0 base APK (94 data rows).
    const val HERO_EVOLVE_29 = "assets/bin/Data/7fcd50b2e78db44b0916dca5e07c734a"
    const val HERO_EVOLVE_29_SHA = "1ed392a45395517aa4ac05d93fbfa3043036c7e006d10da64481bffb1fba549e"

    private const val PRODUCT_HASH = "ff0afd7f54a04fe9af0cdcbf3c9c149d8e7d867c7743a6d7399f50166e24ec22"
    private const val PRODUCT_HASH_27 = "1ccede689d592a34e60cea15a2d5a53d4c5f8f9b0fd27bbdfc25b38a0487d586"
    private const val PRODUCT_HASH_27_2 = "0a74abf8125ec3d9ea1c2ee87ba00de331355d393e78be695a2b61b227e08925"
    private const val PRODUCT_HASH_29 = "73818a2133d7adbaace41144fc7284d606d713bf4bfedcdad398d059d7852f6e"
    private const val PRODUCT_HASH_29_1 = "6550342f2c709c4596b1877db82d046cd2ef3659e5058ec3283c697c6c9ed4a0"
    // Hash calculated after zeroing only verified non-IAP, per-item cost fields.
    // Allows multiple independent store modules to modify this one Unity asset.
    private const val NORMALIZED_COST_HASH = "56bb8ae552d1a7cf39518c905dcabeaa5c2fa868ac0df75be7b0014adf763b49"
    private const val NORMALIZED_COST_HASH_27 = "cc3f32818330d55de11167fdde0eb58c32992acd978a9eaba40d2d910a14e7fb"
    private const val NORMALIZED_COST_HASH_27_2 = "3751bc8e01c103459a8c0222569c2416755cd3d456aa53fff87fee1efad9e876"
    private const val NORMALIZED_COST_HASH_29 = "b471fa24e32d9c1a180d5e4f6bbb4e9adc7122ab2eae9dd7914e7fc47cecab4b"
    private const val NORMALIZED_COST_HASH_29_1 = "679775962382c9ac8a90536bc6596db68a2c42406d9c86b837af147aa694c5d9"

    private val productPattern = Regex("""\{[^{}]*"category_id":"(\d+)","cost_group_id":"(\d+)"[^{}]*\}""")
    private val pricePattern = Regex("""\{"cost_param":"(\d+)","cost_type":"(\d+)","cost_value":"(\d+)","group_id":"(\d+)","id":"(\d+)","max_purchase_count":"(-?\d+)","org_price_iap":"(\d+)","priority":"(\d+)"\}""")

    private fun digest(data: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(data).joinToString("") { "%02x".format(it) }

    private fun zero(m: MatchResult): String {
        val old = m.groupValues[3]
        return m.value.replace("\"cost_value\":\"$old\"", "\"cost_value\":\"${"0".repeat(old.length)}\"")
    }

    /**
     * XP Hero 27.0.0 rebuilds Unity Data filenames. Locate the evolution
     * table by its existing fields instead of assuming the 26.2.0 asset name.
     * Reject ambiguous/partial matches; never modify an unverified file.
     */
    fun patchHeroEvolve(pinned: java.io.File) {
        val legacyHash = "f66705315246f8b730793a6964a6d148deb9b86a119bb1d232b801bd7201ffb9"
        val fields = arrayOf("Cost_Amount1", "Cost_Amount2", "Cost_Piece")

        // Keep the original 26.2.0 path + hash behavior unchanged.
        if (pinned.isFile) {
            val original = pinned.readBytes()
            if (digest(original) == legacyHash) {
                pinned.writeBytes(hero(original, legacyHash, 92, *fields))
                return
            }
        }

        val directory = pinned.parentFile
        check(directory != null && directory.isDirectory) {
            "XP Hero Unity Data directory was not found: ${pinned.parent}"
        }
        val patterns = fields.map { field -> Regex("\"" + Regex.escape(field) + "\":\"[0-9]+\"") }
        val candidates = directory.walkTopDown().maxDepth(2)
            .filter { it.isFile && it.length() in 1L..(32L * 1024 * 1024) }
            .mapNotNull { file ->
                val bytes = runCatching { file.readBytes() }.getOrNull() ?: return@mapNotNull null
                val data = String(bytes, Charsets.ISO_8859_1)
                val counts = patterns.map { it.findAll(data).count() }
                if (counts.all { it >= 92 && it <= 512 } && counts.distinct().size == 1) {
                    Triple(file, bytes, counts.first())
                } else null
            }.take(2).toList()
        check(candidates.size == 1) {
            "Expected exactly one XP Hero evolution asset; found ${candidates.size}. No files changed."
        }
        val (file, bytes, rowCount) = candidates.single()
        // Existing hero() field matching, exact row-count checks and
        // in-place byte-length validation remain untouched.
        file.writeBytes(hero(bytes, digest(bytes), rowCount, *fields))
    }

    fun store(costBytes: ByteArray, productBytes: ByteArray, categoryIds: Set<Int>,
              expectedRowCount: Int, other: Boolean = false): ByteArray {
        val productDigest = digest(productBytes)
        val v291 = productDigest == PRODUCT_HASH_29_1
        val v29 = productDigest == PRODUCT_HASH_29
        val v272 = productDigest == PRODUCT_HASH_27_2
        val v27 = productDigest == PRODUCT_HASH_27
        require(v291 || v29 || v272 || v27 || productDigest == PRODUCT_HASH) { "Unsupported XP Hero product asset" }
        val products = productPattern.findAll(String(productBytes, Charsets.ISO_8859_1)).toList()
        val expectedProducts = when {
            v291 -> 852
            v29 -> 848
            v272 -> 809
            v27 -> 801
            else -> 777
        }
        check(products.size == expectedProducts) { "Unexpected product table" }
        val selectedGroups = products.filter {
            val category = it.groupValues[1].toInt()
            if (other) category !in categoryIds else category in categoryIds
        }.map { it.groupValues[2].toInt() }.toSet()

        val original = String(costBytes, Charsets.ISO_8859_1)
        val expectedPrices = when {
            v291 || v29 -> 906
            v272 -> 865
            v27 -> 855
            else -> 829
        }
        check(pricePattern.findAll(original).count() == expectedPrices) {
            "Unexpected shop price table"
        }
        val normalized = pricePattern.replace(original) {
            if (it.groupValues[2] == "1" && it.groupValues[7] == "0") zero(it) else it.value
        }
        val expectedCostHash = when {
            v291 -> NORMALIZED_COST_HASH_29_1
            v29 -> NORMALIZED_COST_HASH_29
            v272 -> NORMALIZED_COST_HASH_27_2
            v27 -> NORMALIZED_COST_HASH_27
            else -> NORMALIZED_COST_HASH
        }
        require(digest(normalized.toByteArray(Charsets.ISO_8859_1)) == expectedCostHash) {
            "Unexpected differences in game cost table"
        }
        var visited = 0
        val resultText = pricePattern.replace(original) {
            if (it.groupValues[4].toInt() in selectedGroups &&
                it.groupValues[2] == "1" && it.groupValues[7] == "0") {
                visited++
                zero(it)
            } else it.value
        }
        check(visited == expectedRowCount) { "Unexpected shop cost count $visited" }
        val result = resultText.toByteArray(Charsets.ISO_8859_1)
        check(result.size == costBytes.size) { "Shop resource size changed" }
        return result
    }

    fun hero(data: ByteArray, expectedHash: String, expectedRows: Int, vararg fields: String): ByteArray {
        require(digest(data) == expectedHash) { "Unexpected hero data asset" }
        var value = String(data, Charsets.ISO_8859_1)
        for (field in fields) {
            val expression = Regex("(\"" + Regex.escape(field) + "\":\")([0-9]+)(\")")
            val matches = expression.findAll(value).count()
            check(matches == expectedRows) { "Unexpected $field count: $matches" }
            value = expression.replace(value) {
                it.groupValues[1] + "0".repeat(it.groupValues[2].length) + it.groupValues[3]
            }
        }
        val result = value.toByteArray(Charsets.ISO_8859_1)
        check(result.size == data.size) { "Hero asset size changed" }
        return result
    }

    /**
     * Diagnostic fallback for hero star upgrades that display a zero cost
     * yet do not complete. Use INSTEAD of the zero-piece Hero Upgrade patch.
     * This intentionally costs ONE hero piece, so it is not a free upgrade.
     * It helps distinguish game logic rejecting zero from other validation.
     */
    fun heroUpgradeOnePiece(data: ByteArray): ByteArray {
        val sha = digest(data)
        val v29 = sha == "ec26100e82df65999ba6df8898a873314ec27344c699aa8a74152796d6bd69af"
        val v27 = sha == "4ad3a365ac10ec3ae2314f0c089ba5803bb4a4fb1265c8eb868be765987f90e1" ||
            sha == "b35d09c60a891cd1cae20514e20b8bed401514508cdd4c2f8ccabacb62855e33"
        require(v29 || v27 || sha == "818570c2ec087bab93583352fbe6e6ff9dd859b5f06cd14b9d1995842467df87") {
            "Unsupported hero star-upgrade asset"
        }
        val text = String(data, Charsets.ISO_8859_1)
        val price = Regex("(\\\"Cost1_Amount\\\":\\\")([0-9]+)(\\\")")
        val expectedRows = when {
            v29 -> 168
            v27 -> 156
            else -> 144
        }
        check(price.findAll(text).count() == expectedRows) {
            "Unexpected star upgrade row count"
        }
        val rewritten = price.replace(text) { match ->
            match.groupValues[1] + "0".repeat(match.groupValues[2].length - 1) +
                "1" + match.groupValues[3]
        }
        val bytes = rewritten.toByteArray(Charsets.ISO_8859_1)
        check(bytes.size == data.size) { "Asset length changed" }
        return bytes
    }
}

// Non-IAP shop categories; the optional modules may be enabled together.







/**
 * One Morphe module with six independent on/off switches.
 * All eligible records are non-IAP. Exact asset hashes and category row
 * counts are validated by the tested XP130.store editor.
 */
@Suppress("unused")
val xpHeroFreeShops = rawResourcePatch(
    name = "XP Hero | Free Shops",
    description = "Choose which shop categories have zero in-game currency prices. Open patch settings for six toggles.",
    default = false,
) {
    compatibleWith(XP_HERO)

    val dailyGems = booleanOption(
        key = "dailyGemShop", default = true, title = "Daily Gem Shop",
        description = "Zero 300 non-IAP Daily Gem Shop prices.",
    )
    val chests = booleanOption(
        key = "chestShops", default = true, title = "Chest Shops",
        description = "Zero 20 chest shop prices.",
    )
    val tokens = booleanOption(
        key = "tokenShop", default = true, title = "Token Shop",
        description = "Zero 27 red-token shop prices.",
    )
    val invasion = booleanOption(
        key = "invasionShop", default = true, title = "Invasion Shop",
        description = "Zero 38 Invasion Shop prices.",
    )
    val exchange = booleanOption(
        key = "exchangeShop", default = true, title = "Exchange Shop",
        description = "Zero the 24 in-game material Exchange prices.",
    )
    val otherShops = booleanOption(
        key = "otherShops", default = true, title = "Other Shops",
        description = "Zero 27 additional local non-IAP shop prices.",
    )

    execute {
        val v291Costs = get(XP130.COST_29_1)
        val v291Products = get(XP130.PRODUCTS_29_1)
        val v291 = v291Costs.isFile && v291Products.isFile
        val v29Costs = get(XP130.COST_29)
        val v29Products = get(XP130.PRODUCTS_29)
        val v29 = !v291 && v29Costs.isFile && v29Products.isFile
        val v272Costs = get(XP130.COST_27_2)
        val v272Products = get(XP130.PRODUCTS_27_2)
        val v272 = !v291 && !v29 && v272Costs.isFile && v272Products.isFile
        val v27Costs = get(XP130.COST_27)
        val v27Products = get(XP130.PRODUCTS_27)
        val v27 = !v291 && !v29 && !v272 && v27Costs.isFile && v27Products.isFile
        val selected = listOf(
            Triple(dailyGems.value == true, setOf(15), 300),
            Triple(chests.value == true, setOf(4, 8), when { v291 || v29 -> 28; v272 || v27 -> 24; else -> 20 }),
            Triple(tokens.value == true, setOf(34), if (v291 || v29) 32 else 27),
            Triple(invasion.value == true, setOf(9), if (v291 || v29 || v272) 39 else 38),
            Triple(exchange.value == true, setOf(6, 7), 24),
        )
        val extra = otherShops.value == true
        if (selected.any { it.first } || extra) {
            val shopCosts = when {
                v291 -> v291Costs
                v29 -> v29Costs
                v272 -> v272Costs
                v27 -> v27Costs
                else -> get(XP130.COST)
            }
            val productData = (when {
                v291 -> v291Products
                v29 -> v29Products
                v272 -> v272Products
                v27 -> v27Products
                else -> get(XP130.PRODUCTS)
            }).readBytes()
            var bytes = shopCosts.readBytes()
            for ((enabled, categories, expected) in selected) {
                if (enabled) bytes = XP130.store(bytes, productData, categories, expected)
            }
            if (extra) {
                bytes = XP130.store(bytes, productData,
                    setOf(15, 4, 8, 34, 9, 6, 7), when { v291 || v29 -> 37; v272 -> 31; else -> 27 }, true)
            }
            shopCosts.writeBytes(bytes)
        }
    }
}

@Suppress("unused")
val xp130FreeHeroLevel = rawResourcePatch(
    name = "XP Hero | Free Hero Level Up", description = "Experimental: zero hero level-up resource costs.", default = false,
) {
    compatibleWith(XP_HERO)
    execute {
        val v29 = get(XP130.HERO_LEVEL_29)
        if (v29.isFile) {
            v29.writeBytes(XP130.hero(v29.readBytes(), XP130.HERO_LEVEL_29_SHA, 1068, "Cost_Amount_1"))
        } else {
            val file = get(XP130.HERO_LEVEL)
            file.writeBytes(XP130.hero(file.readBytes(),
                "8d0ca15a7aaf9971fdebb962199af037f7493ed14002ee2565e16dded89c2e0b", 126, "Cost_Amount_1"))
        }
    }
}


@Suppress("unused")
val xp130FreeHeroEvolve = rawResourcePatch(
    name = "XP Hero | Free Hero Evolve", description = "Experimental: zero hero evolution materials and pieces.", default = false,
) {
    compatibleWith(XP_HERO)
    execute {
        val v29 = get(XP130.HERO_EVOLVE_29)
        val v27 = get(XP130.HERO_EVOLVE_27)
        when {
            v29.isFile -> {
                v29.writeBytes(XP130.hero(v29.readBytes(), XP130.HERO_EVOLVE_29_SHA, 94,
                    "Cost_Amount1", "Cost_Amount2", "Cost_Piece"))
            }
            v27.isFile -> {
                // Exact v27 path, hash and row count. No heuristic scanning needed.
                v27.writeBytes(XP130.hero(v27.readBytes(), XP130.HERO_EVOLVE_27_SHA, 93,
                    "Cost_Amount1", "Cost_Amount2", "Cost_Piece"))
            }
            else -> {
                // Preserve the original v26.2.0 implementation and fallback.
                XP130.patchHeroEvolve(get(XP130.HERO_EVOLVE))
            }
        }
    }
}


/**
 * Confirmed in-game: hero upgrades for one shard. The abandoned zero-cost
 * variant was removed because its Upgrade button did nothing.
 */
@Suppress("unused")
val xp131OnePieceHeroUpgradeTest = rawResourcePatch(
    name = "XP Hero | Hero Upgrade (1 Shard - Fallback)",
    description = "Confirmed working fallback; costs one shard. Disable when selecting Free Hero Upgrade (0 Shards).",
    default = false,
) {
    compatibleWith(XP_HERO)
    execute {
        val v29 = get(XP130.HERO_STAR_29)
        val v272 = get(XP130.HERO_STAR_27_2)
        val v27 = get(XP130.HERO_STAR_27)
        val file = when {
            v29.isFile -> v29
            v272.isFile -> v272
            v27.isFile -> v27
            else -> get(XP130.HERO_STAR)
        }
        file.writeBytes(XP130.heroUpgradeOnePiece(file.readBytes()))
    }
}
