package dev.materialtidal.cache

import java.io.File
import java.net.URLClassLoader
import java.nio.charset.StandardCharsets
import java.nio.file.Files

fun main(args: Array<String>) {
    require(args.isNotEmpty()) { "Usage: VerifyDynamicCacheKt <extensionsTidalClassesDir>" }
    val classesDir = File(args[0])
    require(classesDir.isDirectory) { "Missing compiled extension classes dir: $classesDir" }

    val loader = URLClassLoader(arrayOf(classesDir.toURI().toURL()), object {}.javaClass.classLoader)

    testBudgetScaling(loader)
    testHttpPolicyAllowAndDeny(loader)
    testHttpSwrStoreAndMutationInvalidation(loader)
    testCoverPaletteCacheAndThemeInvalidation(loader)
    testSyllableLyricsDiskCache(loader)
    testRegistryTrimAndClearAll(loader)

    println("ALL DYNAMIC CACHE UNIT TESTS PASSED.")
}

private fun testBudgetScaling(loader: ClassLoader) {
    val cfgCls = loader.loadClass("dev.materialtidal.extension.tidal.cache.DynamicCacheConfig")
    val compute = cfgCls.getMethod("computeBudgets", Int::class.javaPrimitiveType, Int::class.javaPrimitiveType)

    val consLow = compute.invoke(null, 128, 0)
    val balMid = compute.invoke(null, 256, 1)
    val aggHigh = compute.invoke(null, 512, 2)

    val bCls = consLow.javaClass
    val fHttpRam = bCls.getField("httpRamBytes")
    val fHttpDisk = bCls.getField("httpDiskBytes")
    val fPages = bCls.getField("parsedPageEntries")
    val fPlaylists = bCls.getField("parsedPlaylistEntries")
    val fPalRam = bCls.getField("paletteRamEntries")

    check(fHttpRam.getLong(consLow) < fHttpRam.getLong(balMid)) { "Balanced RAM should exceed Conservative low-RAM" }
    check(fHttpRam.getLong(balMid) < fHttpRam.getLong(aggHigh)) { "Aggressive high-RAM should exceed Balanced" }
    check(fHttpDisk.getLong(consLow) < fHttpDisk.getLong(balMid))
    check(fHttpDisk.getLong(balMid) < fHttpDisk.getLong(aggHigh))
    check(fPages.getInt(consLow) < fPages.getInt(balMid) && fPages.getInt(balMid) < fPages.getInt(aggHigh))
    check(fPlaylists.getInt(consLow) < fPlaylists.getInt(balMid) && fPlaylists.getInt(balMid) < fPlaylists.getInt(aggHigh))
    check(fPalRam.getInt(consLow) < fPalRam.getInt(balMid) && fPalRam.getInt(balMid) < fPalRam.getInt(aggHigh))
}

private fun testHttpPolicyAllowAndDeny(loader: ClassLoader) {
    val policyCls = loader.loadClass("dev.materialtidal.extension.tidal.cache.TidalHttpCachePolicy")
    val classify = policyCls.getMethod(
        "classify",
        String::class.java,
        String::class.java,
        Double::class.javaPrimitiveType,
    )
    val canonicalKey = policyCls.getMethod("canonicalKey", String::class.java, String::class.java)
    val analyzeMutation = policyCls.getMethod("analyzeMutation", String::class.java, String::class.java)

    fun catOf(method: String, url: String): String {
        val rule = classify.invoke(null, method, url, 1.0)
        val cat = rule.javaClass.getField("category").get(rule)
        return cat.toString()
    }

    // Allowed GETs
    check(catOf("GET", "https://api.tidal.com/v1/playlists/11111111-2222-3333-4444-555555555555/items?offset=0&limit=50") == "PLAYLIST")
    check(catOf("GET", "https://api.tidal.com/v1/pages/album?albumId=12345&countryCode=DE") == "ALBUM_ARTIST")
    check(catOf("GET", "https://api.tidal.com/v1/pages/artist?artistId=9988") == "ALBUM_ARTIST")
    check(catOf("GET", "https://api.tidal.com/v1/pages/explore?countryCode=DE") == "EXPLORE_MIX")
    check(catOf("GET", "https://api.tidal.com/v1/pages/mix?mixId=abc123") == "NONE")
    check(catOf("GET", "https://api.tidal.com/v1/mixes/abc123/items") == "NONE")
    check(catOf("GET", "https://api.tidal.com/v1/users/42/history") == "NONE")
    check(catOf("GET", "https://api.tidal.com/v1/pages/home?countryCode=DE") == "HOME")
    check(catOf("GET", "https://api.tidal.com/v1/users/42/playlists?offset=0&limit=50") == "COLLECTION")
    check(catOf("GET", "https://api.tidal.com/v2/search/results?query=daft") == "SEARCH")

    // Strict Denylist
    check(catOf("POST", "https://api.tidal.com/v1/playlists/abc/items") == "NONE")
    check(catOf("GET", "https://api.tidal.com/v1/tracks/123/playbackinfopostpaywall") == "NONE")
    check(catOf("GET", "https://api.tidal.com/v1/drm/licenses") == "NONE")
    check(catOf("GET", "https://auth.tidal.com/v1/oauth2/token") == "NONE")
    check(catOf("GET", "https://api.tidal.com/v1/sessions") == "NONE")
    check(catOf("GET", "https://api.tidal.com/v1/users/42/subscriptions") == "NONE")
    check(catOf("GET", "https://api.tidal.com/v1/cloudqueue/items") == "NONE")
    check(catOf("GET", "https://api.tidal.com/v1/tidalconnect/devices") == "NONE")
    check(catOf("GET", "https://resources.tidal.com/images/abcd/640x640.jpg") == "NONE")
    check(catOf("GET", "http://127.0.0.1:8080/playlists/123") == "NONE")

    // Canonical query ordering strips volatile params
    val k1 = canonicalKey.invoke(null, "GET", "https://api.tidal.com/v1/pages/home?b=2&ts=999&a=1") as String
    val k2 = canonicalKey.invoke(null, "GET", "https://api.tidal.com/v1/pages/home?a=1&b=2&traceId=xyz") as String
    check(k1 == k2) { "Canonical keys should match: $k1 vs $k2" }

    // Mutation scope extraction
    val scope = analyzeMutation.invoke(null, "POST", "https://api.tidal.com/v1/playlists/aaaa1111-bbbb-cccc-dddd-eeee22223333/items")
    check(scope.javaClass.getField("invalidateCollection").getBoolean(scope))
    check(scope.javaClass.getField("invalidateHome").getBoolean(scope))
    check(scope.javaClass.getField("entityToken").get(scope) == "aaaa1111-bbbb-cccc-dddd-eeee22223333")
}

private fun testHttpSwrStoreAndMutationInvalidation(loader: ClassLoader) {
    val tempDir = Files.createTempDirectory("mt-http-swr-test").toFile()
    try {
        val storeCls = loader.loadClass("dev.materialtidal.extension.tidal.cache.TidalHttpSwrStore")
        val entryCls = loader.loadClass("dev.materialtidal.extension.tidal.cache.TidalHttpSwrStore\$CachedEntry")
        val catCls = loader.loadClass("dev.materialtidal.extension.tidal.cache.TidalHttpCachePolicy\$Category")
        val policyCls = loader.loadClass("dev.materialtidal.extension.tidal.cache.TidalHttpCachePolicy")

        val catPlaylist = java.lang.Enum.valueOf(catCls as Class<out Enum<*>>, "PLAYLIST")
        val catCollection = java.lang.Enum.valueOf(catCls, "COLLECTION")

        val store = storeCls.getConstructor(
            Long::class.javaPrimitiveType,
            Long::class.javaPrimitiveType,
            File::class.java,
        ).newInstance(2L * 1024L * 1024L, 5L * 1024L * 1024L, tempDir)

        val put = storeCls.getMethod("put", entryCls, Boolean::class.javaPrimitiveType)
        val get = storeCls.getMethod("get", String::class.java, Boolean::class.javaPrimitiveType, Long::class.javaPrimitiveType)
        val tryBegin = storeCls.getMethod("tryBeginSwrRefresh", String::class.java)
        val finish = storeCls.getMethod("finishSwrRefresh", String::class.java)
        val invalidateByScope = storeCls.getMethod("invalidateByScope", loader.loadClass("dev.materialtidal.extension.tidal.cache.TidalHttpCachePolicy\$MutationScope"))

        val entryCtor = entryCls.getConstructor(
            String::class.java,
            catCls,
            Int::class.javaPrimitiveType,
            String::class.java,
            String::class.java,
            Long::class.javaPrimitiveType,
            Long::class.javaPrimitiveType,
            Long::class.javaPrimitiveType,
            ByteArray::class.java,
        )

        val t0 = 1_000_000L
        val pl1Key = "GET https://api.tidal.com/v1/playlists/uuid-11111111/items"
        val pl2Key = "GET https://api.tidal.com/v1/playlists/uuid-22222222/items"
        val colKey = "GET https://api.tidal.com/v1/users/1/playlists"

        val e1 = entryCtor.newInstance(pl1Key, catPlaylist, 200, "application/json", "\"e1\"", t0, 10_000L, 60_000L, "{\"id\":1}".toByteArray(StandardCharsets.UTF_8))
        val e2 = entryCtor.newInstance(pl2Key, catPlaylist, 200, "application/json", "\"e2\"", t0, 10_000L, 60_000L, "{\"id\":2}".toByteArray(StandardCharsets.UTF_8))
        val eCol = entryCtor.newInstance(colKey, catCollection, 200, "application/json", "\"ec\"", t0, 10_000L, 60_000L, "{\"col\":1}".toByteArray(StandardCharsets.UTF_8))

        put.invoke(store, e1, false)
        put.invoke(store, e2, false)
        put.invoke(store, eCol, false)

        // Fresh at t0 + 5_000
        val freshRes = get.invoke(store, pl1Key, true, t0 + 5_000L)
        check(freshRes.javaClass.getField("status").get(freshRes).toString() == "FRESH")

        // Stale at t0 + 25_000
        val staleRes = get.invoke(store, pl1Key, true, t0 + 25_000L)
        check(staleRes.javaClass.getField("status").get(staleRes).toString() == "STALE")

        // Deduplicated SWR refresh
        check(tryBegin.invoke(store, pl1Key) as Boolean)
        check(!(tryBegin.invoke(store, pl1Key) as Boolean))
        finish.invoke(store, pl1Key)
        check(tryBegin.invoke(store, pl1Key) as Boolean)
        finish.invoke(store, pl1Key)

        // Expired past fresh+swr -> MISS
        val expiredRes = get.invoke(store, pl1Key, true, t0 + 80_000L)
        check(expiredRes.javaClass.getField("status").get(expiredRes).toString() == "MISS")

        // Re-insert pl1Key and verify disk fallback on a fresh store instance
        put.invoke(store, e1, false)
        val store2 = storeCls.getConstructor(
            Long::class.javaPrimitiveType,
            Long::class.javaPrimitiveType,
            File::class.java,
        ).newInstance(2L * 1024L * 1024L, 5L * 1024L * 1024L, tempDir)
        val diskRes = get.invoke(store2, pl1Key, true, t0 + 3_000L)
        check(diskRes.javaClass.getField("status").get(diskRes).toString() == "FRESH") { "Disk fallback should return FRESH" }

        // Targeted mutation invalidation on uuid-11111111 invalidates pl1 & col, leaves pl2 intact!
        val analyzeMutation = policyCls.getMethod("analyzeMutation", String::class.java, String::class.java)
        val mutScope = analyzeMutation.invoke(null, "POST", "https://api.tidal.com/v1/playlists/uuid-11111111/items")
        invalidateByScope.invoke(store2, mutScope)

        val pl1After = get.invoke(store2, pl1Key, true, t0 + 3_000L)
        val colAfter = get.invoke(store2, colKey, true, t0 + 3_000L)
        val pl2After = get.invoke(store2, pl2Key, true, t0 + 3_000L)
        check(pl1After.javaClass.getField("status").get(pl1After).toString() == "MISS") { "Mutated playlist must invalidate" }
        check(colAfter.javaClass.getField("status").get(colAfter).toString() == "MISS") { "Collection must invalidate on playlist mutation" }
        check(pl2After.javaClass.getField("status").get(pl2After).toString() == "FRESH") { "Unrelated playlist must remain cached" }

        // Oversized entry (> 2 MB) must be skipped safely
        val hugeBody = ByteArray(2 * 1024 * 1024 + 64) { 1 }
        val hugeKey = "GET https://api.tidal.com/v1/playlists/uuid-huge/items"
        val hugeEntry = entryCtor.newInstance(hugeKey, catPlaylist, 200, "application/json", null, t0, 10_000L, 60_000L, hugeBody)
        put.invoke(store2, hugeEntry, false)
        val hugeRes = get.invoke(store2, hugeKey, true, t0 + 100L)
        check(hugeRes.javaClass.getField("status").get(hugeRes).toString() == "MISS")
    } finally {
        tempDir.deleteRecursively()
    }
}

private fun testCoverPaletteCacheAndThemeInvalidation(loader: ClassLoader) {
    val tempDir = Files.createTempDirectory("mt-palette-cache-test").toFile()
    try {
        val palCls = loader.loadClass("dev.materialtidal.extension.tidal.cache.CoverPaletteCache")
        palCls.getMethod("setCacheRootDir", File::class.java).invoke(null, tempDir)
        palCls.getMethod("clearAll").invoke(null)

        val buildKey = palCls.getMethod("buildCacheKey", Int::class.javaPrimitiveType, Int::class.javaPrimitiveType, String::class.java)
        val put = palCls.getMethod("put", String::class.java, IntArray::class.java, Boolean::class.javaPrimitiveType)
        val get = palCls.getMethod("get", String::class.java)
        val invalidateTheme = palCls.getMethod("invalidateTheme", Int::class.javaPrimitiveType)
        val getRamCount = palCls.getMethod("getRamCount")

        val kGen1 = buildKey.invoke(null, 1, 0, "cover_abc") as String
        val colors = IntArray(14) { i -> 0xFF000000.toInt() or (i * 0x010101) }
        put.invoke(null, kGen1, colors, false)

        val hit = get.invoke(null, kGen1) as IntArray?
        check(hit != null && hit.contentEquals(colors)) { "Palette cache should return stored colors" }
        check((getRamCount.invoke(null) as Int) == 1)

        // Theme generation bump invalidates gen 1 entries
        invalidateTheme.invoke(null, 2)
        check(get.invoke(null, kGen1) == null) { "Theme generation change must invalidate old palettes" }

        val kGen2 = buildKey.invoke(null, 2, 0, "cover_abc") as String
        put.invoke(null, kGen2, colors, false)
        palCls.getMethod("trimRam", Float::class.javaPrimitiveType).invoke(null, 0f)
        check((getRamCount.invoke(null) as Int) == 0)

        // Disk mirror still serves kGen2 and repopulates RAM!
        val diskHit = get.invoke(null, kGen2) as IntArray?
        check(diskHit != null && diskHit.contentEquals(colors)) { "Disk palette mirror should serve after RAM trim" }
        check((getRamCount.invoke(null) as Int) == 1)

        palCls.getMethod("clearAll").invoke(null)
    } finally {
        tempDir.deleteRecursively()
    }
}

private fun testSyllableLyricsDiskCache(loader: ClassLoader) {
    val tempDir = Files.createTempDirectory("mt-lyrics-disk-test").toFile()
    try {
        val diskCls = loader.loadClass("dev.materialtidal.extension.tidal.player.lyrics.SyllableLyricsDiskCache")
        val modelsCls = loader.loadClass("dev.materialtidal.extension.tidal.player.lyrics.SyllableLyricsModels")
        val docCls = loader.loadClass("dev.materialtidal.extension.tidal.player.lyrics.SyllableLyricsModels\$SyllableLyricsDocument")
        val lineCls = loader.loadClass("dev.materialtidal.extension.tidal.player.lyrics.SyllableLyricsModels\$LyricLineData")
        val wordCls = loader.loadClass("dev.materialtidal.extension.tidal.player.lyrics.SyllableLyricsModels\$WordGroup")
        val spanCls = loader.loadClass("dev.materialtidal.extension.tidal.player.lyrics.SyllableLyricsModels\$SyllableSpan")

        diskCls.getMethod("setCacheRootDir", File::class.java).invoke(null, tempDir)
        diskCls.getMethod("clearAll").invoke(null)

        val put = diskCls.getMethod("put", String::class.java, docCls, Long::class.javaPrimitiveType)
        val get = diskCls.getMethod("get", String::class.java, Long::class.javaPrimitiveType)

        val span = spanCls.getConstructor(String::class.java, Long::class.javaPrimitiveType, Long::class.javaPrimitiveType)
            .newInstance("Hel", 1000L, 1250L)
        val word = wordCls.getConstructor(
            String::class.java,
            Boolean::class.javaPrimitiveType,
            List::class.java,
            Long::class.javaPrimitiveType,
            Long::class.javaPrimitiveType,
            Boolean::class.javaPrimitiveType,
        ).newInstance("Hello", true, listOf(span), 1000L, 1500L, false)
        val line = lineCls.getConstructor(
            String::class.java,
            Long::class.javaPrimitiveType,
            Long::class.javaPrimitiveType,
            List::class.java,
            List::class.java,
            Boolean::class.javaPrimitiveType,
            Boolean::class.javaPrimitiveType,
        ).newInstance("Hello", 1000L, 1500L, listOf(word), emptyList<Any>(), false, false)
        val doc = docCls.getConstructor(
            String::class.java,
            Boolean::class.javaPrimitiveType,
            Boolean::class.javaPrimitiveType,
            Boolean::class.javaPrimitiveType,
            List::class.java,
        ).newInstance("lrc.red", true, true, false, listOf(line))

        val t0 = 5_000_000L
        put.invoke(null, "id:101|hello", doc, t0)

        val res = get.invoke(null, "id:101|hello", t0 + 1000L)
        check(res.javaClass.getField("hit").getBoolean(res))
        val outDoc = res.javaClass.getField("document").get(res)
        check(outDoc != null)
        check(docCls.getField("providerName").get(outDoc) == "lrc.red")
        val outLines = docCls.getField("lines").get(outDoc) as List<*>
        check(outLines.size == 1)

        // Negative cache entry (null doc)
        put.invoke(null, "id:999|missing", null, t0)
        val negFresh = get.invoke(null, "id:999|missing", t0 + 3600_000L)
        check(negFresh.javaClass.getField("hit").getBoolean(negFresh))
        check(negFresh.javaClass.getField("document").get(negFresh) == null)

        // Negative cache expires after 24h
        val negExpired = get.invoke(null, "id:999|missing", t0 + 25L * 3600_000L)
        check(!negExpired.javaClass.getField("hit").getBoolean(negExpired))

        diskCls.getMethod("clearAll").invoke(null)
    } finally {
        tempDir.deleteRecursively()
    }
}

private fun testRegistryTrimAndClearAll(loader: ClassLoader) {
    val tempDir = Files.createTempDirectory("mt-registry-test").toFile()
    try {
        val regCls = loader.loadClass("dev.materialtidal.extension.tidal.cache.DynamicCacheRegistry")
        regCls.getMethod("setCacheRootDir", File::class.java).invoke(null, tempDir)
        regCls.getMethod("clearAll").invoke(null)

        val ptrMark = regCls.getMethod("markPullToRefresh", String::class.java)
        val ptrActive = regCls.getMethod("isPullToRefreshActive", String::class.java)
        ptrMark.invoke(null, "HOME")
        check(ptrActive.invoke(null, "HOME") as Boolean)

        val stats = regCls.getMethod("formatStatsSummary", Boolean::class.javaPrimitiveType).invoke(null, false) as String
        check(stats.contains("Data hit rate:")) { "Unexpected stats summary: $stats" }

        regCls.getMethod("onLowMemory").invoke(null)
        regCls.getMethod("clearAll").invoke(null)
    } finally {
        tempDir.deleteRecursively()
    }
}
