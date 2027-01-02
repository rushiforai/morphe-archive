package io.github.kelsios.artistfix

import java.io.File
import java.net.URLClassLoader

/*
 * Reference case: the Greek rapper LEX. TIDAL split him over three profiles, two of them shared with
 * other artists called Lex. Profile 84245778 (IDs, barcodes, track counts) is what TIDAL returned on
 * 30 Dec 2026. The titles on the other two profiles are real as well, their IDs and barcodes are
 * made up. So are all tracks.
 *
 * This file checks what happens to the page once it is known what belongs there. How that is found
 * out is checked in VerifyArtistFinder.kt.
 */

private const val PKG = "io.github.kelsios.artistfix"
private const val MAIN = 24728914
private const val MIXED = 4001608
private const val MIXED_2 = 84245778
private const val API = "https://api.tidal.com/v2/"
private const val QUERY = "countryCode=GR&locale=en_US&deviceType=PHONE"

private data class Rel(
    val id: Int, val title: String, val type: String, val tracks: Int, val date: String,
    val artists: List<Int>, val upc: String = "0520${id}00".padEnd(13, '0'),
    val tags: List<String> = listOf("LOSSLESS"), val explicit: Boolean = true,
)

private val lexAlbums = listOf("MPASTARD0S", "G.T.K.", "Metro", "2XXX", "Tapeinoi Kai Peinasmenoi")
private val lexSingles = listOf(
    "EURO", "Spasmeni Fleva", "Varane", "Epiloges - Prod. By Skive", "Oxi Simera",
    "Tipota Ston Kosmo", "Paidia Tou Pagetou", "Matomeni Triti (Freestyle)",
)

private val gtk = Rel(399466218, "G.T.K.", "ALBUM", 11, "2024-11-22", listOf(MIXED_2), "198846727790")

private fun profiles(): MutableMap<Int, List<Rel>> = mutableMapOf(
    MAIN to listOf(
        Rel(101, "2XXX", "ALBUM", 9, "2018-05-15", listOf(MAIN)),
        Rel(102, "Tapeinoi Kai Peinasmenoi", "ALBUM", 14, "2014-11-11", listOf(MAIN)),
        Rel(103, "EURO", "SINGLE", 1, "2026-02-04", listOf(900, MAIN)),
        Rel(104, "Varane", "SINGLE", 1, "2023-06-13", listOf(901, MAIN)), // Apple says 2020
        Rel(105, "Epiloges - Prod. By Skive", "SINGLE", 1, "2022-12-22", listOf(900, MAIN)),
        Rel(106, "Oxi Simera", "SINGLE", 1, "2019-11-22", listOf(MAIN)),
        Rel(107, "Tipota Ston Kosmo", "SINGLE", 1, "2019-04-06", listOf(MAIN)),
        Rel(108, "Paidia Tou Pagetou", "SINGLE", 1, "2016-05-03", listOf(MAIN)),
        Rel(109, "Matomeni Triti (Freestyle)", "SINGLE", 1, "2015-09-15", listOf(MAIN)),
    ),
    MIXED to listOf(
        "Survival Instinct" to "2026", "how I hide from you" to "2025", "Roundtrip to Hell and back" to "2025",
        "047" to "2024", "Sin Azúcar Añadido (Sugar Free)" to "2024", "Logic 2" to "2024",
        "WASTELAND" to "2024", "Hyper" to "2023",
    ).mapIndexed { i, (t, y) -> Rel(200 + i, t, "ALBUM", 8 + i, "$y-01-0${i + 1}", listOf(MIXED)) } + listOf(
        "ROSEZ (feat. Kid Kreep)", "Nine Zeroes", "love is autumn", "\"Mixed Episodes\"", "Project '23",
        "DESVELO", "Potevi fare di più", "ENCORE ET ENCORE",
    ).mapIndexed { i, t -> Rel(220 + i, t, if (i == 3) "EP" else "SINGLE", if (i == 3) 5 else 1, "2026-03-0${i + 1}", listOf(MIXED)) },
    MIXED_2 to listOf(
        Rel(578010117, "MPASTARD0S", "ALBUM", 10, "2026-11-13", listOf(MIXED_2, 11988727), "711641046233", listOf("LOSSLESS", "HIRES_LOSSLESS")),
        Rel(471238348, "LEX WORLD", "ALBUM", 10, "2025-11-03", listOf(MIXED_2, 9144124), "3618023382989"),
        Rel(463748251, "Routine", "ALBUM", 6, "2025-10-03", listOf(MIXED_2), "199800654237"),
        gtk,
        Rel(323039612, "Emotional", "ALBUM", 13, "2023-11-23", listOf(MIXED_2), "197190235913"),
        Rel(227446482, "Metro", "ALBUM", 9, "2022-05-13", listOf(MIXED_2), "196626832627"),
        Rel(571952928, "SEM PRESSA", "SINGLE", 1, "2026-11-13", listOf(MIXED_2), "708208322367"),
        Rel(557295930, "SAACHITALE", "SINGLE", 1, "2026-09-11", listOf(8849878, 85263946, MIXED_2), "3618115627981"),
        Rel(539372182, "MAJA", "SINGLE", 1, "2026-07-10", listOf(8849878, 9144124, MIXED_2), "3618113255506"),
        Rel(509491225, "Empty Space", "SINGLE", 1, "2026-04-03", listOf(MIXED_2), "823000076871"),
        Rel(583676808, "Nicht perfekt", "SINGLE", 1, "2026-04-01", listOf(MIXED_2), "825626455108"),
        Rel(505813772, "KAATHAL MYNA", "SINGLE", 2, "2026-03-20", listOf(8849878, MIXED_2), "3618028814102"),
        Rel(467298672, "Spasmeni Fleva", "SINGLE", 1, "2025-10-24", listOf(MIXED_2, 19603187), "199806126226"),
        Rel(465401402, "NEEYAE.", "SINGLE", 1, "2025-10-17", listOf(9144124, MIXED_2, 8849878), "3618022024743"),
        Rel(449761145, "KAAMAATCHI (Lex's Version)", "SINGLE", 1, "2025-08-01", listOf(10475893, MIXED_2), "3617399033549"),
        Rel(299547916, "Boyfriend Application", "SINGLE", 1, "2023-06-30", listOf(MIXED_2, 40030075), "198025461323"),
    ),
)

private fun q(s: String) = "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

private fun json(r: Rel) = """{"type":"ALBUM","following":true,"latestRelease":false,"data":{"id":${r.id},"title":${q(r.title)},"artists":[""" +
    r.artists.joinToString(",") { """{"id":$it,"name":"Lex","handle":null,"main":true}""" } +
    """],"numberOfTracks":${r.tracks},"doublePopularity":0.${r.id % 89 + 10},"version":null,"releaseDate":"${r.date}",""" +
    """"type":"${r.type}","explicit":${r.explicit},"upc":"${r.upc}","mediaMetadata":{"tags":[${r.tags.joinToString(",") { q(it) }}]}}}"""

/** Two songs per release. The recording code follows the title, so quality versions share it. */
private fun tracks(releases: List<Rel>): List<String> = releases.flatMap { r -> (1..2).map { r to it } }
    .map { (r, n) -> popularityOf(r, n) to trackData(r, n) }.sortedByDescending { it.first }.map { it.second }

private fun popularityOf(r: Rel, n: Int) = (r.title.hashCode() and 0xffff) % 890 + 100 + n

private fun trackData(r: Rel, n: Int) =
    """{"id":${r.id}$n,"title":${q("${r.title} $n")},"album":{"id":${r.id},"title":${q(r.title)}},"duration":200,"doublePopularity":0.${popularityOf(r, n)},"isrc":"${r.title.hashCode()}-$n"}"""

private fun wrap(track: String) = """{"type":"TRACK","following":false,"data":$track}"""

private fun header(artist: Int, releases: List<Rel>) =
    """"header":{"type":"ARTIST","biography":null,"playableContent":{"play":true,"items":[${tracks(releases).take(3).joinToString(",")}],"url":"artist/$artist/playable","cursor":null}}"""

private fun row(module: String, title: String, artist: Int, items: List<String>, type: String = "HORIZONTAL_LIST") =
    """{"type":"$type","moduleId":"$module","title":${q(title)},"icons":[],"showQuickPlay":false,""" +
        """"viewAll":"artist/$module/view-all?artistId=$artist","subtitle":null,"items":[${items.joinToString(",")}]}"""

/** Row titles are translated on purpose: only the row IDs may matter. */
private fun page(artist: Int, releases: List<Rel>, limit: Int = 10, without: Set<String> = emptySet()): String {
    val (lp, sp) = releases.sortedByDescending { it.date }.partition { it.type == "ALBUM" }
    val appears = listOf(Rel(205, "Logic 2", "ALBUM", 13, "2024-01-06", listOf(MIXED)), Rel(500, "Vios Kai Aliteia", "ALBUM", 12, "2017-01-01", listOf(950)))
    val rows = listOf(
        "ARTIST_TOP_TRACKS" to row("ARTIST_TOP_TRACKS", "Κορυφαία", artist, tracks(releases).take(4).map(::wrap), "TRACK_LIST"),
        "ARTIST_ALBUMS" to row("ARTIST_ALBUMS", "Άλμπουμ", artist, lp.take(limit).map(::json)),
        "ARTIST_TOP_SINGLES" to row("ARTIST_TOP_SINGLES", "EP και Single", artist, sp.take(limit).map(::json)),
        "ARTIST_PLAYLIST" to row("ARTIST_PLAYLIST", "Λίστες", artist, listOf("""{"type":"PLAYLIST","data":{"id":399466218,"title":"same number as an album"}}""")),
        "ARTIST_APPEARS_ON" to row("ARTIST_APPEARS_ON", "Εμφανίζεται σε", artist, appears.map(::json)),
    ).filter { it.first !in without }
    val ids = rows.joinToString(",") { q(it.first) }
    return """{"type":"ARTIST",${header(artist, releases)},"item":{"type":"ARTIST","data":{"id":$artist,"name":"Lex"}},"items":[${rows.joinToString(",") { it.second }}],""" +
        """"sections":[{"type":"ALL","moduleIds":[$ids]},{"type":"ABOUT","moduleIds":["ARTIST_PLAYLIST"]}]}"""
}

/** LOGGED is how TIDAL 2.222.0 builds its tabs. The others make sure that small changes do no harm. */
private enum class Tabs { LOGGED, ROWS_IN_ITEMS, TYPED_TABS, WRAPPED_IN_DATA, POPULAR_ONLY, NAMES_ONLY }

private fun tabbedPage(artist: Int, releases: List<Rel>, tabs: Tabs): String {
    val newest = releases.sortedByDescending { it.date }
    val lists = listOf(
        "ARTIST_POPULAR_RELEASES" to newest.sortedByDescending { it.id % 89 }.take(4),
        "ARTIST_ALBUMS" to newest.filter { it.type == "ALBUM" }.take(4),
        "ARTIST_TOP_SINGLES" to newest.filter { it.type != "ALBUM" }.take(4),
        "ARTIST_LIVE_ALBUMS" to emptyList(),
    )
    val row = when (tabs) {
        Tabs.ROWS_IN_ITEMS -> """{"type":"DISCOGRAPHY_TABS","moduleId":"DISCOGRAPHY_TABS","title":"Δισκογραφία","items":[${lists.joinToString(",") { (m, r) -> row(m, "t", artist, r.map(::json)) }}]}"""
        Tabs.TYPED_TABS -> """{"type":"DISCOGRAPHY_TABS","moduleId":"ARTIST_DISCOGRAPHY","tabs":[${lists.joinToString(",") { (m, r) -> """{"type":"$m","title":"t","items":[${r.joinToString(",") { json(it) }}]}""" }}]}"""
        Tabs.WRAPPED_IN_DATA -> """{"type":"DISCOGRAPHY_TABS","moduleId":"DISCOGRAPHY_TABS","data":{"selected":0,"tabs":[${lists.joinToString(",") { (m, r) -> """{"title":"t","viewAll":"artist/$m/view-all?artistId=$artist","content":{"releases":[${r.joinToString(",") { json(it) }}]}}""" }}]}}"""
        Tabs.LOGGED -> """{"type":"DISCOGRAPHY_TABS","moduleId":"ARTIST_DISCOGRAPHY","title":"Δισκογραφία","icons":[],"viewAll":"artist/ARTIST_DISCOGRAPHY/view-all?artistId=$artist","tabs":[${lists.take(3).joinToString(",") { (m, r) -> """{"label":"t","sourceType":"t","selected":false,"showQuickPlay":false,"viewAll":"artist/$m/view-all?artistId=$artist","items":[${r.joinToString(",") { json(it) }}]}""" }}]}"""
        Tabs.POPULAR_ONLY -> """{"type":"DISCOGRAPHY_TABS","moduleId":"DISCOGRAPHY_TABS","items":[${row(lists[0].first, "t", artist, lists[0].second.map(::json))},${lists.drop(1).joinToString(",") { (m, _) -> """{"moduleId":"$m","title":"t","viewAll":"artist/$m/view-all?artistId=$artist"}""" }}]}"""
        Tabs.NAMES_ONLY -> """{"type":"DISCOGRAPHY_TABS","moduleId":"DISCOGRAPHY_TABS","tabs":[${lists.joinToString(",") { (m, _) -> """{"moduleId":"$m","title":"t"}""" }}]}"""
    }
    val tracks = row("ARTIST_TOP_TRACKS", "Κορυφαία", artist, tracks(releases).take(4).map(::wrap), "TRACK_LIST")
    val appears = row("ARTIST_APPEARS_ON", "x", artist, listOf(json(Rel(500, "Vios Kai Aliteia", "ALBUM", 12, "2017-01-01", listOf(950)))))
    return """{"type":"ARTIST",${header(artist, releases)},"item":{"type":"ARTIST","data":{"id":$artist,"name":"LEX"}},"items":[$tracks,$row,$appears],"sections":[{"type":"ALL","moduleIds":["ARTIST_TOP_TRACKS","DISCOGRAPHY_TABS"]}]}"""
}

private class Api(val loader: ClassLoader) {
    val urlCls: Class<*> = loader.loadClass("$PKG.ArtistPageUrl")
    private val pageCls: Class<*> = loader.loadClass("$PKG.ArtistPage")
    private val resolvedCls: Class<*> = loader.loadClass("$PKG.ArtistCorrection")
    private val jsonCls: Class<*> = loader.loadClass("io.github.kelsios.artistfix.Json")

    fun url(text: String?): Any? = urlCls.getMethod("parse", String::class.java).invoke(null, text)

    /** The right result for LEX, for the page of [opened]. [more] are songs from albums that are not on the profile. */
    fun correction(
        opened: Int = MAIN, p: Map<Int, List<Rel>> = profiles(), more: List<Rel> = emptyList(), strict: Boolean = false,
        credits: Map<Int, List<Song>>? = null, order: List<Song> = emptyList(), appearsOn: List<Rel> = emptyList(), emptyRows: Map<String, Any?> = emptyMap(),
    ): Any {
        val (own, foreign) = p.values.flatten().distinctBy { it.id }.partition { it.title in lexAlbums + lexSingles }
        val mine = tracks(own.filter { it in p.getValue(opened) } + more).map { parse(wrap(it)) }
        val recordings = mine.map { data(it)["isrc"] }
        val others = tracks(own.filter { it !in p.getValue(opened) }).map { parse(wrap(it)) }.filter { data(it)["isrc"] !in recordings }
        val sorted = pageCls.getDeclaredMethod("mostPopular", List::class.java).apply { isAccessible = true }.invoke(null, mine + others)
        return resolvedCls.declaredConstructors.single().apply { isAccessible = true }.newInstance(
            own.map { parse(json(it)) }, foreign.map { it.id.toString() }.toSet(), sorted, others.map { data(it)["id"].toString() }.toSet(),
            p.getValue(opened).any { it in foreign }, strict,
            credits.orEmpty().values.flatten().map { parse(it.new()) }, credits.orEmpty().map { (id, songs) -> "$id" to songs.map { "${it.id}" }.toSet() }.toMap(), order.mapIndexed { i, song -> "${song.id}" to i }.toMap(),
            appearsOn.map { parse(json(it)) }, credits != null, emptyRows, true, 0L,
        )
    }

    private val creditsCls = loader.loadClass("$PKG.ArtistCredits")
    fun credits(name: String, vararg args: Any?): Any? =
        creditsCls.declaredMethods.single { it.name == name && it.parameterCount == args.size && !it.isSynthetic }.apply { isAccessible = true }.invoke(null, *args)
    fun field(o: Any, name: String): Any? = o.javaClass.getDeclaredField(name).apply { isAccessible = true }.get(o)
    fun rewriteCredits(row: String, module: String, first: Boolean, resolved: Any) = rewriteRow(row, module, first, resolved)
    /** The whole list behind the older credits screen. */
    fun oldList(address: String, json: String, artist: Int, resolved: Any, choice: String = "", get: (String) -> String?) =
        credits("readOldList", address, json, choice, "$artist", resolved, java.util.function.Function<String, String?> { get(it) }, java.util.function.Consumer<List<String>> {})
    fun firstPart(list: Any, items: List<Any?>, total: Int) = list.javaClass.declaredMethods.single { it.name == "firstPart" }.apply { isAccessible = true }.invoke(list, items, total) as String
    fun oldPartWith(json: String, items: List<Any?>, offset: Int, total: Int) = credits("oldPartWith", json, items, offset, total) as String?
    fun ownEntries(json: String, resolved: Any) = credits("ownEntries", json, resolved) as List<Any?>?
    fun oldPageFor(address: String) = credits("oldPageFor", address) as String?
    fun oldPageOf(address: String) = credits("oldPageOf", address) as String?
    fun oldPartOf(address: String) = credits("oldPartOf", address) as String?
    fun showsOriginal(texts: List<String>, corrected: List<Any?>, original: List<Any?>) = credits("showsOriginal", texts, corrected, original) as Boolean?
    fun oldListOf(json: String?) = credits("oldListOf", json) as String?
    fun choiceOf(address: String) = credits("choiceOf", address) as String
    fun offsetOf(address: String) = credits("offsetOf", address) as Int
    fun withOffset(address: String, offset: Int) = credits("withOffset", address, offset) as String
    fun newParts(): Any = loader.loadClass("$PKG.ArtistParts").getDeclaredConstructor().apply { isAccessible = true }.newInstance()
    fun parts(parts: Any, name: String, vararg args: Any?): Any? =
        parts.javaClass.declaredMethods.single { it.name == name && !it.isSynthetic }.apply { isAccessible = true }.invoke(parts, *args)

    /** One part of a list that was begun, with [tidal] as TIDAL's own list. */
    fun part(parts: Any, offset: Int, tidal: (Int) -> List<Any?>?): Any = parts(parts, "part", "x", offset, java.util.function.IntFunction<List<Any?>?> { tidal(it) })!!
    fun total(part: Any, tidal: Int) = part.javaClass.getDeclaredMethod("total", Int::class.javaPrimitiveType).apply { isAccessible = true }.invoke(part, tidal) as Int

    fun songsAdded(resolved: Any) = pageCls.getDeclaredMethod("songsAdded", resolvedCls).apply { isAccessible = true }.invoke(null, resolved) as Int
    fun rewritePage(page: String, resolved: Any, opened: Int = MAIN, changes: MutableList<String> = mutableListOf()): String? =
        pageCls.getMethod("rewritePage", String::class.java, String::class.java, resolvedCls, List::class.java)
            .invoke(null, page, opened.toString(), resolved, changes) as String?

    @Suppress("UNCHECKED_CAST")
    fun rewriteRow(row: String, module: String, first: Boolean, resolved: Any): String? =
        if (module == "playable") page("rewriteQueue", row, first, resolved, mutableListOf<String>()) as String?
        else parse(row).let { all -> page("entriesOf", all, module)?.let { it as MutableList<Any?>
            if (first) page("rewriteList", it, module, true, resolved)
            else (page("ownEntries", it, module, resolved) as List<Any?>).let { own -> check(own.size == it.size); it.clear(); it.addAll(own.filterNotNull()) }
            jsonCls.getMethod("stringify", Any::class.java).invoke(null, all) as String } }
    private fun page(name: String, vararg args: Any?): Any? =
        pageCls.declaredMethods.single { it.name == name && it.parameterCount == args.size && !it.isSynthetic }.apply { isAccessible = true }.invoke(null, *args)

    private val limiterCls = loader.loadClass("$PKG.AppleLimiter")
    fun newLimiter(): Any = limiterCls.getDeclaredConstructor().apply { isAccessible = true }.newInstance()
    fun take(limiter: Any, now: Long) = limiterCls.getDeclaredMethod("take", Long::class.javaPrimitiveType).apply { isAccessible = true }.invoke(limiter, now) as Boolean
    fun waitFor(limiter: Any, calls: Int, now: Long) = limiterCls.getDeclaredMethod("waitFor", Int::class.javaPrimitiveType, Long::class.javaPrimitiveType)
        .apply { isAccessible = true }.invoke(limiter, calls, now) as Long

    fun outline(json: String) = pageCls.getDeclaredMethod("outline", String::class.java).apply { isAccessible = true }.invoke(null, json) as String

    @Suppress("UNCHECKED_CAST")
    fun parse(s: String) = jsonCls.getMethod("parseObject", String::class.java).invoke(null, s) as Map<String, Any?>
}

@Suppress("UNCHECKED_CAST")
private fun data(release: Map<String, Any?>) = release["data"] as Map<String, Any?>

@Suppress("UNCHECKED_CAST")
private fun rowsOf(page: Map<String, Any?>) = (page["items"] as List<Map<String, Any?>>).associateBy { it["moduleId"] as String }

@Suppress("UNCHECKED_CAST")
private fun itemsOf(row: Map<String, Any?>?) = checkNotNull(row) { "row is missing" }["items"] as List<Map<String, Any?>>

private fun titlesOf(row: Map<String, Any?>?) = itemsOf(row).map { data(it)["title"] as String }

fun main(args: Array<String>) {
    require(args.isNotEmpty()) { "Usage: VerifyArtistFixKt <extensionsTidalClassesDir>" }
    val classesDir = File(args[0])
    require(classesDir.isDirectory) { "Missing compiled extension classes dir: $classesDir" }
    val api = Api(URLClassLoader(arrayOf(classesDir.toURI().toURL()), object {}.javaClass.classLoader))

    val tests = listOf(
        "urls" to ::testUrls, "titles" to ::testTitles, "quality versions" to ::testVersions,
        "page rewriting" to ::testPage, "popular tracks" to ::testTracks, "play button" to ::testPlayButton, "Apple's limit" to ::testLimiter,
        "tabs of the Android app" to ::testTabs, "live albums" to ::testLiveAlbums, "page without release rows" to ::testMissingRows,
        "'view all' rewriting" to ::testViewAll, "unknown layouts" to ::testUnknown, "outline for the log" to ::testOutline,
        "credits and 'appears on'" to ::testCredits, "older credits screen" to ::testOldCredits, "long lists of credits" to ::testParts,
    )
    for ((name, test) in tests) {
        test(api)
        println("ok  $name")
    }
    verifyFinder(File(args[0]))
    println("ALL ARTIST FIX UNIT TESTS PASSED.")
}

private fun testUrls(api: Api) {
    val part = api.url("${API}artist/ARTIST_CREDITS/view-all?artistId=$MAIN&$QUERY&limit=50&offset=70")!!
    fun hidden(name: String, vararg args: Any?): Any? = api.urlCls.declaredMethods.single { it.name == name && it.parameterCount == args.size }.apply { isAccessible = true }.invoke(part, *args)
    check(hidden("offset") == 70 && hidden("at", 50) == "${API}artist/ARTIST_CREDITS/view-all?artistId=$MAIN&$QUERY&limit=50&offset=50")
    check(hidden("contributor", "7") == "https://api.tidal.com/v1/pages/contributor?artistId=7&$QUERY")
    check(hidden("partOf", "artist/X/view-all?artistId=7", 0) == "${API}artist/X/view-all?artistId=7&$QUERY&limit=50&offset=0")
    fun field(u: Any?, name: String) = api.urlCls.getField(name).get(checkNotNull(u))
    fun call(u: Any?, name: String, arg: String) = api.urlCls.getMethod(name, String::class.java).invoke(u, arg)

    val page = api.url("${API}artist/84245778?$QUERY")
    check(field(page, "artistId") == "84245778" && field(page, "moduleId") == null)
    check(call(page, "forArtist", "24728914") == "${API}artist/24728914?$QUERY")
    check(call(page, "rowOf", "artist/ARTIST_ALBUMS/view-all?artistId=1") == "${API}artist/ARTIST_ALBUMS/view-all?artistId=1&$QUERY")
    check(call(api.url("${API}artist/84245778"), "forArtist", "5") == "${API}artist/5")

    val all = api.url("${API}artist/ARTIST_ALBUMS/view-all?artistId=84245778&limit=50&offset=0&$QUERY")
    check(field(all, "artistId") == "84245778" && field(all, "moduleId") == "ARTIST_ALBUMS" && field(all, "firstPart") == true)
    check(call(all, "forArtist", "24728914") == "${API}artist/ARTIST_ALBUMS/view-all?artistId=24728914&$QUERY&limit=50&offset=0")
    check(call(all, "pageOf", "7") == "${API}artist/7?$QUERY") { "paging must not leak into page calls" }
    for (later in listOf("offset=50", "cursor=abc")) {
        check(field(api.url("${API}artist/ARTIST_ALBUMS/view-all?artistId=84245778&$later"), "firstPart") == false)
    }
    val play = api.url("${API}artist/84245778/playable?shuffle=true&$QUERY")
    check(field(play, "artistId") == "84245778" && field(play, "moduleId") == "playable")
    check(call(play, "forArtist", "24728914") == "${API}artist/24728914/playable?shuffle=true&$QUERY")
    for (bad in listOf(
        null, "", "https://api.tidal.com/", "https://api.tidal.com", "${API}artist/", "${API}artist/x/playable", "${API}artist/playable", "${API}artist/84245778/other", "${API}artist/@lex",
        "${API}artist/ARTIST_ALBUMS/view-all", "${API}artist/ARTIST_ALBUMS/view-all?artistId=x", "${API}artists/84245778", "${API}home/feed?x=/v2/artist/84245778",
        "https://api.tidal.com/v1/artists/84245778?a=b", "https://eviltidal.com/v2/artist/84245778", "https://x.com/v2/artist/84245778?h=.tidal.com",
    )) check(api.url(bad) == null) { "accepted $bad" }
}

private fun testTitles(api: Api) {
    val n = api.loader.loadClass("$PKG.ArtistAlbumMatcher").getMethod("normalizeTitle", String::class.java)
    fun same(a: String, b: String) = check(n.invoke(null, a) == n.invoke(null, b)) { "$a != $b" }
    same("Epiloges - Prod. By Skive", "Epiloges (Prod. By Skive) - Single")
    same("G.T.K.", "Γ.Τ.Κ.")
    same("Tapeinoi Kai Peinasmenoi", "Ταπεινοί Και Πεινασμένοι")
    same("ROSEZ (feat. Kid Kreep)", "Rosez - EP")
    check(n.invoke(null, "Metro") != n.invoke(null, "Metro 2"))
    check((n.invoke(null, "???") as String).isNotEmpty())
}

private fun testVersions(api: Api) {
    // Same title, date and track count. Only ID, barcode, quality or the explicit flag differ.
    val metro = profiles().getValue(MIXED_2).single { it.title == "Metro" }
    val p = profiles()
    p[MAIN] = p.getValue(MAIN) + Rel(140, "2XXX", "ALBUM", 9, "2018-05-15", listOf(MAIN), tags = listOf("LOSSLESS", "HIRES_LOSSLESS"))
    p[MIXED_2] = p.getValue(MIXED_2) + listOf(
        metro.copy(id = 340, upc = "0000000000340", tags = listOf("LOSSLESS", "HIRES_LOSSLESS")),
        metro.copy(id = 341, upc = "0000000000341", tags = listOf("DOLBY_ATMOS")),
        metro.copy(id = 342, upc = "0000000000342", explicit = false),
        // Another album from the same day must not end up between the versions.
        Rel(343, "Tapeinoi Kai Peinasmenoi", "ALBUM", 14, metro.date, listOf(MIXED_2)),
    )
    val row = rowsOf(api.parse(api.rewritePage(page(MAIN, p.getValue(MAIN)), api.correction(p = p))!!))["ARTIST_ALBUMS"]
    check(titlesOf(row) == listOf("MPASTARD0S", "G.T.K.") + List(4) { "Metro" } +
        listOf("Tapeinoi Kai Peinasmenoi", "2XXX", "2XXX", "Tapeinoi Kai Peinasmenoi")) { titlesOf(row).toString() }
    val qualities = itemsOf(row).map(::data).filter { it["title"] == "Metro" }.map { (it["mediaMetadata"] as Map<*, *>)["tags"] to it["explicit"] }.toSet()
    check(qualities.size == 4) { "a version is missing or was altered: $qualities" }
}

private fun testPage(api: Api) {
    val original = page(MAIN, profiles().getValue(MAIN))
    val before = api.parse(original)
    val after = api.parse(api.rewritePage(original, api.correction())!!)
    val (b, a) = rowsOf(before) to rowsOf(after)
    check(titlesOf(a["ARTIST_ALBUMS"]) == lexAlbums) { titlesOf(a["ARTIST_ALBUMS"]).toString() }
    check(titlesOf(a["ARTIST_TOP_SINGLES"]) == lexSingles) { titlesOf(a["ARTIST_TOP_SINGLES"]).toString() }
    check(titlesOf(a["ARTIST_APPEARS_ON"]) == listOf("Vios Kai Aliteia")) { "other artists' albums must leave 'appears on' too" }
    check(a.keys.toList() == b.keys.toList())
    for (key in listOf("type", "item", "sections")) check(after[key] == before[key]) { "$key changed" }
    check(a["ARTIST_PLAYLIST"] == b["ARTIST_PLAYLIST"])
    for (id in a.keys) check(a.getValue(id) - "items" == b.getValue(id) - "items") { "settings of row $id changed" }
    // Entries must be TIDAL's own, down to the last field.
    val own = (profiles().values.flatten().map { api.parse(json(it)) }).associateBy { data(it)["id"] }
    for (item in itemsOf(a["ARTIST_ALBUMS"]) + itemsOf(a["ARTIST_TOP_SINGLES"])) check(item == own[data(item)["id"]])
}

private fun expectedSongs(): List<String> = profiles().values.flatten().filter { it.title in lexAlbums + lexSingles }
    .flatMap { r -> (1..2).map { popularityOf(r, it) to "${r.title} $it" } }.sortedByDescending { it.first }.map { it.second }

private fun testTracks(api: Api) {
    // A second quality of Metro brings the same recordings again.
    val p = profiles()
    val metro = p.getValue(MIXED_2).single { it.title == "Metro" }
    p[MIXED_2] = p.getValue(MIXED_2) + metro.copy(id = 340, upc = "0000000000340", tags = listOf("HIRES_LOSSLESS"))
    val resolved = api.correction(p = p)
    val after = api.parse(api.rewritePage(page(MAIN, p.getValue(MAIN)), resolved)!!)
    check(titlesOf(rowsOf(after)["ARTIST_TOP_TRACKS"]) == expectedSongs().take(4)) { titlesOf(rowsOf(after)["ARTIST_TOP_TRACKS"]).toString() }

    val full = """{"title":"t","items":[${tracks(p.getValue(MAIN)).joinToString(",", transform = ::wrap)}]}"""
    val all = titlesOf(api.parse(api.rewriteRow(full, "ARTIST_TOP_TRACKS", true, resolved)!!))
    check(all == expectedSongs()) { "$all\n${expectedSongs()}" }
    check(titlesOf(api.parse(api.rewriteRow(full, "ARTIST_TOP_TRACKS", false, resolved)!!)).isEmpty()) { "nothing twice in later parts" }

    // Songs from compilations and guest appearances stay where TIDAL shows them, except on a shared profile.
    val guest = Rel(777, "On A Compilation", "ALBUM", 9, "2020-01-01", listOf(1))
    val list = """{"items":[${tracks(listOf(guest)).joinToString(",", transform = ::wrap)}]}"""
    check(titlesOf(api.parse(api.rewriteRow(list, "ARTIST_TOP_TRACKS", false, resolved)!!)).size == 2)

    // Songs by the other artists must not come in, not even when they are more popular.
    val shared = api.correction(MIXED_2)
    check(titlesOf(api.parse(api.rewriteRow(list, "ARTIST_TOP_TRACKS", false, shared)!!)).isEmpty())
    val mixed = page(MIXED_2, profiles().getValue(MIXED_2))
    check(titlesOf(rowsOf(api.parse(api.rewritePage(mixed, shared, MIXED_2)!!))["ARTIST_TOP_TRACKS"]) == expectedSongs().take(4))
}

private fun testPlayButton(api: Api) {
    @Suppress("UNCHECKED_CAST")
    fun titles(items: Any?) = (items as List<Map<String, Any?>>).map { it["title"] as String }
    fun inHeader(page: Map<String, Any?>) = titles(((page["header"] as Map<*, *>)["playableContent"] as Map<*, *>)["items"])

    /** What ends up in the queue: the app plays the page's songs, then asks for more from "number of songs so far". */
    fun play(artist: Int, more: List<Rel> = emptyList()): List<String> {
        val resolved = api.correction(artist, more = more)
        val queue = inHeader(api.parse(api.rewritePage(page(artist, profiles().getValue(artist)), resolved, artist)!!)).toMutableList()
        val own = tracks(profiles().getValue(artist) + more)
        for (round in 1..100) {
            val asked = api.url("${API}artist/$artist/playable?offset=${queue.size}&$QUERY")!!
            val sent = asked.javaClass.getMethod("forArtist", String::class.java, Int::class.javaPrimitiveType).invoke(asked, "$artist", api.songsAdded(resolved)) as String
            val offset = Regex("offset=(\\d+)").find(sent)!!.groupValues[1].toInt()
            val answer = """{"items":[${own.drop(offset).take(6).joinToString(",")}],"cursor":${if (offset + 6 < own.size) "\"c\"" else "null"}}"""
            val part = api.parse(api.rewriteRow(answer, "playable", false, resolved)!!)
            val more = titles(part["items"])
            if (more.isEmpty()) {
                check(part["cursor"] == null) { "the app would keep asking" }
                return queue
            }
            queue += more
        }
        error("never ends")
    }
    val lex = play(MAIN)
    check(lex == expectedSongs()) { "$lex" }

    // More songs than fit into the first part: TIDAL's own list continues where it left off.
    val many = (1..80).map { Rel(5000 + it, "Song $it", "ALBUM", 9, "2020-01-01", listOf(MAIN)) }
    val all = play(MAIN, many)
    val header = inHeader(api.parse(api.rewritePage(page(MAIN, profiles().getValue(MAIN)), api.correction(more = many))!!))
    check(header.size == 3 + 8) { "a long list must not make the page heavy: ${header.size}" }
    check(all.size == all.toSet().size && all.toSet() == (expectedSongs() + (1..80).flatMap { listOf("Song $it 1", "Song $it 2") }).toSet()) { "lost or repeated songs: ${all.size}" }

    // The shared profile as the main one: nobody else's songs, and it ends.
    val shared = play(MIXED_2)
    check(shared.toSet() == expectedSongs().toSet() && shared.size == expectedSongs().size) { "$shared" }

    val resolved = api.correction()
    val main = tracks(profiles().getValue(MAIN))
    fun queue(items: List<String>) = api.rewriteRow("""{"items":[${items.joinToString(",")}],"cursor":"c"}""", "playable", true, resolved)?.let(api::parse)
    check(titlesOf(queue(main.map(::wrap))) == expectedSongs()) { "both shapes are possible" }
    val guest = trackData(profiles().getValue(MIXED_2).single { it.title == "Metro" }.copy(id = 77), 1)
    val shuffled = titles(queue((main + guest).shuffled(java.util.Random(5)))!!["items"])
    check(shuffled.toSet() == expectedSongs().toSet() && shuffled.size == expectedSongs().size && shuffled != expectedSongs()) { "shuffle must stay shuffled, without repeats: $shuffled" }
    check(queue(listOf("""{"id":1}""")) == null) { "unknown shapes are left alone" }
}

private fun testLimiter(api: Api) {
    val l = api.newLimiter()
    check(api.waitFor(l, 18, 0) == 0L)
    for (i in 0 until 18) check(api.take(l, i * 1000L))
    check(!api.take(l, 18_000)) { "the 19th call within a minute" }
    check(api.waitFor(l, 1, 18_000) == 42_000L && api.waitFor(l, 9, 18_000) == 50_000L)
    check(api.take(l, 60_000) && !api.take(l, 60_500))
    check(api.waitFor(l, 18, 500) == 0L) { "a clock that was moved back must not block lookups" }
    fun ahead(now: Long, opened: Long) = api.loader.loadClass("$PKG.AppleLimiter").getDeclaredMethod("neededAhead", java.lang.Long.TYPE, java.lang.Long.TYPE).apply { isAccessible = true }.invoke(null, now, opened) as Int
    val now = 1_800_000_000_000L
    check(ahead(now, now - 170_000) == 12 && ahead(now, now - 190_000) == 5 && ahead(now, 0) == 5) { "most calls are for the user, but only while there is one" }
}

@Suppress("UNCHECKED_CAST")
private fun lists(value: Any?): List<List<Map<String, Any?>>> = when (value) {
    is Map<*, *> -> value.values.flatMap(::lists)
    is List<*> -> if (value.any { (it as? Map<*, *>)?.get("type") == "ALBUM" }) listOf(value as List<Map<String, Any?>>) else value.flatMap(::lists)
    else -> emptyList()
}

private fun testTabs(api: Api) {
    val known = profiles().values.flatten().associate { it.id.toString() to api.parse(json(it)) }
    for (tabs in Tabs.entries) {
        val resolved = api.correction()
        val original = tabbedPage(MAIN, profiles().getValue(MAIN), tabs)
        val changes = mutableListOf<String>()
        val after = api.parse(api.rewritePage(original, resolved, changes = changes)!!)
        val shown = lists(after["items"]).map { list -> list.map { data(it)["title"] as String } }
        val expected = when (tabs) {
            Tabs.NAMES_ONLY -> emptyList()
            Tabs.POPULAR_ONLY -> listOf(null)
            else -> listOf(null, lexAlbums.toSet(), lexSingles.toSet())
        } + listOf(setOf("Vios Kai Aliteia"))
        check(shown.size == expected.size) { "$tabs: $shown" }
        for ((got, want) in shown.zip(expected)) {
            check(got.size == got.toSet().size) { "$tabs: twice in one list: $got" }
            if (want != null) check(got.toSet() == want) { "$tabs: $got" }
            else check(got.size == 10 && (lexAlbums + lexSingles).containsAll(got)) { "$tabs: popular $got" }
        }
        if (tabs == Tabs.NAMES_ONLY) {
            check(rowsOf(after)["DISCOGRAPHY_TABS"] == rowsOf(api.parse(original))["DISCOGRAPHY_TABS"]) { "nothing to correct here, the tabs load their own lists" }
            check("ARTIST_ALBUMS not on the page" in changes) { changes.toString() }
        }
        check(rowsOf(after).keys == rowsOf(api.parse(original)).keys) { "$tabs: no extra rows next to the tabs" }
        for (item in lists(after["items"]).flatten()) check(known[data(item)["id"].toString()]?.equals(item) ?: true)
    }
}

private fun testLiveAlbums(api: Api) {
    val (metro, theirs) = profiles().getValue(MIXED_2).let { p -> p.single { it.title == "Metro" } to p.single { it.title == "Routine" } }
    val live = row("ARTIST_LIVE_ALBUMS", "Live", MAIN, listOf(json(metro), json(theirs)))
    val original = page(MAIN, profiles().getValue(MAIN)).replaceFirst("}},\"items\":[", "}},\"items\":[$live,").also { check(live in it) }
    val after = api.parse(api.rewritePage(original, api.correction())!!)
    check(titlesOf(rowsOf(after)["ARTIST_LIVE_ALBUMS"]) == listOf("Metro")) { "only wrong releases may leave other rows" }
}

private fun testOutline(api: Api) {
    val text = api.outline(tabbedPage(MAIN, profiles().getValue(MAIN), Tabs.ROWS_IN_ITEMS))
    check("moduleId=ARTIST_POPULAR_RELEASES" in text && "viewAll=artist/ARTIST_ALBUMS/view-all?artistId=N" in text && "+upc" in text) { text }
    for (secret in listOf("LEX", "2XXX", "Tapeinoi", "Alitiki", "Δισκογραφία", "24728914")) check(secret !in text) { "$secret leaked: $text" }
    check(text.length < 3000) { "too long for the log: ${text.length}" }
    check(api.outline("<html>") .startsWith("not JSON") || api.outline("<html>") == "?")
}

private fun testMissingRows(api: Api) {
    val resolved = api.correction()
    for (without in listOf(setOf("ARTIST_ALBUMS"), setOf("ARTIST_TOP_SINGLES"), setOf("ARTIST_ALBUMS", "ARTIST_TOP_SINGLES"))) {
        val after = api.parse(api.rewritePage(page(MAIN, profiles().getValue(MAIN), without = without), resolved)!!)
        val order = listOf("ARTIST_TOP_TRACKS", "ARTIST_ALBUMS", "ARTIST_TOP_SINGLES", "ARTIST_PLAYLIST", "ARTIST_APPEARS_ON")
        check(rowsOf(after).keys.toList() == order) { "$without: ${rowsOf(after).keys}" }
        @Suppress("UNCHECKED_CAST")
        val all = (after["sections"] as List<Map<String, Any?>>)[0]["moduleIds"]
        check(all == order) { "the app only shows rows named here: $all" }
        check(titlesOf(rowsOf(after)["ARTIST_ALBUMS"]) == lexAlbums && titlesOf(rowsOf(after)["ARTIST_TOP_SINGLES"]) == lexSingles)
    }
}

private fun testViewAll(api: Api) {
    val resolved = api.correction()
    fun all(vararg r: Rel) = """{"title":"Albums","cursor":"abc","items":[${r.joinToString(",") { json(it) }}]}"""
    val (lp, sp) = profiles().getValue(MAIN).partition { it.type == "ALBUM" }
    val first = api.parse(api.rewriteRow(all(*lp.toTypedArray()), "ARTIST_ALBUMS", true, resolved)!!)
    check(titlesOf(first) == lexAlbums && first["cursor"] == "abc" && first["title"] == "Albums")
    check(titlesOf(api.parse(api.rewriteRow(all(*sp.toTypedArray()), "ARTIST_TOP_SINGLES", true, resolved)!!)) == lexSingles)
    val later = api.parse(api.rewriteRow(all(lp[1], profiles().getValue(MIXED)[0]), "ARTIST_ALBUMS", false, resolved)!!)
    check(titlesOf(later).isEmpty()) { "the app cannot show an entry twice, and the first part had all known ones" }
    val unseen = Rel(999, "Brand New", "ALBUM", 9, "2027-01-01", listOf(MAIN))
    check(titlesOf(api.parse(api.rewriteRow(all(lp[1], unseen), "ARTIST_ALBUMS", false, resolved)!!)) == listOf("Brand New"))
    val popular = titlesOf(api.parse(api.rewriteRow(all(lp[0]), "ARTIST_POPULAR_RELEASES", true, resolved)!!))
    check(popular.toSet() == (lexAlbums + lexSingles).toSet() && popular.size == 13) { popular.toString() }
}

private fun testUnknown(api: Api) {
    val resolved = api.correction()
    check(api.rewritePage("""{"id":24728914,"name":"LEX"}""", resolved) == null) { "plain artist data is not a page" }
    check(api.rewritePage("""{"rows":[]}""", resolved) == null)
    check(api.rewriteRow("""{"error":1}""", "ARTIST_ALBUMS", true, resolved) == null)
    check(api.rewriteCredits("""{"error":1}""", "ARTIST_CREDITS", true, api.correction(credits = emptyMap())) == null)
}

// ---- Credits ----

/** A song by somebody else with LEX on it. Titles and lengths of the first two are real. */
private class Song(val id: Int, val title: String, val popularity: Int, val album: Int = id * 10, val seconds: Int = 200) {
    private fun data(more: String) = """{"id":$id,"title":${q(title)},"duration":$seconds,"popularity":$popularity,"album":{"id":$album,"title":"x"},"artists":[{"id":1,"name":"Somebody"}]$more}"""
    fun new() = """{"type":"TRACK_CREDITS","following":false,"data":${data(""","credits":[{"artistId":$MIXED,"name":"LEX","role":"Performer","roleCategory":"PERFORMER"}]""")}}"""
    fun old() = """{"item":${data("")},"type":"track","roles":[{"name":"Vocals","category":"Performer","categoryId":11}]}"""
}

private val fyge = Song(71, "Fyge (Reworks)", 70, seconds = 232)
private val antigonidon = Song(72, "Antigonidon", 40, seconds = 275)
private val ownCredits = listOf(Song(61, "2XXX 1", 80, 101), Song(62, "2XXX 2", 60, 101), Song(63, "Euro", 50, 103), Song(64, "Oxi", 20, 106))
private val indian = Song(91, "Kaathal", 99, 471238348)

private fun creditsRow(artist: Int, songs: List<Song>) =
    """{"type":"ARTIST_TRACK_CREDITS_CARD","moduleId":"ARTIST_CREDITS","title":"Μνείες","icons":[],"viewAll":"artist/ARTIST_CREDITS/view-all?artistId=$artist","contributorId":"$artist","items":[${songs.joinToString(",") { it.new() }}]}"""

private fun withCredits(page: String, row: String) =
    page.replace("""{"type":"HORIZONTAL_LIST","moduleId":"ARTIST_APPEARS_ON"""", """$row,{"type":"HORIZONTAL_LIST","moduleId":"ARTIST_APPEARS_ON"""")

private fun testCredits(api: Api) {
    val guestAlbum = Rel(720, "Fthina Tricks 3", "ALBUM", 12, "2025-05-29", listOf(950))
    val plain = page(MAIN, profiles().getValue(MAIN))
    val resolved = api.correction(credits = mapOf(MIXED to listOf(fyge, antigonidon)), appearsOn = listOf(guestAlbum))
    fun rows(json: String, r: Any = resolved, opened: Int = MAIN) = rowsOf(api.parse(api.rewritePage(json, r, opened)!!))

    val card = rows(withCredits(plain, creditsRow(MAIN, ownCredits)))
    check(titlesOf(card["ARTIST_CREDITS"]) == listOf("2XXX 1", "Fyge (Reworks)", "2XXX 2", "Euro")) { "as many as before, most popular first: ${titlesOf(card["ARTIST_CREDITS"])}" }
    check(titlesOf(card["ARTIST_APPEARS_ON"]) == listOf("Fthina Tricks 3", "Vios Kai Aliteia")) { "newest first, without the namesake's: ${titlesOf(card["ARTIST_APPEARS_ON"])}" }
    // Entries are exactly what TIDAL sent.
    check(itemsOf(card["ARTIST_CREDITS"])[1] == api.parse(fyge.new()))

    val twice = plain.replace(""""items":[${json(Rel(205, "Logic 2", "ALBUM", 13, "2024-01-06", listOf(MIXED)))}""", """"items":[${json(gtk)}""")
    check(twice != plain && titlesOf(rows(twice)["ARTIST_APPEARS_ON"]) == listOf("Fthina Tricks 3", "Vios Kai Aliteia")) { "what is among his albums is not a guest appearance" }

    // Before the credits have been looked at, they stay as they are.
    val unknown = rows(withCredits(page(MIXED_2, profiles().getValue(MIXED_2)), creditsRow(MIXED_2, ownCredits)), api.correction(MIXED_2, strict = true), MIXED_2)
    check(titlesOf(unknown["ARTIST_CREDITS"]) == ownCredits.map { it.title })
    val before = rows(withCredits(plain, creditsRow(MAIN, ownCredits)), api.correction())
    check(titlesOf(before["ARTIST_CREDITS"]) == ownCredits.map { it.title })

    val row = """{"title":"x","items":[${ownCredits.joinToString(",") { it.new() }},{"type":"ELSE","data":{}}]}"""
    val first = api.parse(api.rewriteCredits(row, "ARTIST_CREDITS", true, resolved)!!)
    check(itemsOf(first).map { (it["data"] as Map<*, *>)["title"] } == listOf("2XXX 1", "Fyge (Reworks)", "2XXX 2", "Euro", "Antigonidon", "Oxi", null)) { "$first" }
    val later = api.parse(api.rewriteCredits("""{"items":[${fyge.new()},${Song(65, "More", 10).new()}]}""", "ARTIST_CREDITS", false, resolved)!!)
    check(titlesOf(later) == listOf("More")) { "nothing twice" }
    // An order that is not understood is kept.
    val shuffled = api.parse(api.rewriteCredits("""{"items":[${ownCredits.reversed().joinToString(",") { it.new() }}]}""", "ARTIST_CREDITS", true, resolved)!!)
    check(titlesOf(shuffled) == ownCredits.reversed().map { it.title } + listOf("Fyge (Reworks)", "Antigonidon"))

    // Mixed profile: only what is known to be his.
    val strict = api.correction(MIXED_2, strict = true, credits = mapOf(MIXED_2 to listOf(ownCredits[0]), MIXED to listOf(fyge)), appearsOn = listOf(guestAlbum))
    val mixedPage = withCredits(page(MIXED_2, profiles().getValue(MIXED_2)), creditsRow(MIXED_2, listOf(indian, ownCredits[0], ownCredits[1], antigonidon)))
    val mixed = rows(mixedPage, strict, MIXED_2)
    check(titlesOf(mixed["ARTIST_CREDITS"]) == listOf("2XXX 1", "Fyge (Reworks)") && titlesOf(mixed["ARTIST_APPEARS_ON"]) == listOf("Fthina Tricks 3")) { "$mixed" }
    val nothing = rows(mixedPage, api.correction(MIXED_2, strict = true, credits = emptyMap()), MIXED_2)
    check("ARTIST_CREDITS" !in nothing && "ARTIST_APPEARS_ON" !in nothing) { "no empty rows" }
    // Songs on hidden releases go, also on a profile with a clear owner.
    val stray = rows(withCredits(plain, creditsRow(MAIN, listOf(indian) + ownCredits)), api.correction(credits = emptyMap()))
    check(titlesOf(stray["ARTIST_CREDITS"]) == ownCredits.map { it.title })

    // TIDAL leaves out rows it has nothing for. They come from another profile's page then.
    val bare = page(MAIN, profiles().getValue(MAIN), without = setOf("ARTIST_APPEARS_ON"))
    val templates = mapOf(
        "ARTIST_CREDITS" to api.parse(creditsRow(MIXED, emptyList())),
        "ARTIST_APPEARS_ON" to api.parse("""{"type":"GRID_CARD","moduleId":"ARTIST_APPEARS_ON","title":"Εμφανίζεται","icons":[],"viewAll":"artist/ARTIST_APPEARS_ON/view-all?artistId=$MIXED","subtitle":null,"items":[]}"""),
    )
    val filled = api.parse(api.rewritePage(bare, api.correction(credits = mapOf(MIXED to listOf(fyge)), appearsOn = listOf(guestAlbum), emptyRows = templates))!!)
    val order = listOf("ARTIST_TOP_TRACKS", "ARTIST_ALBUMS", "ARTIST_TOP_SINGLES", "ARTIST_PLAYLIST", "ARTIST_CREDITS", "ARTIST_APPEARS_ON")
    check(rowsOf(filled).keys.toList() == order) { "${rowsOf(filled).keys}" }
    @Suppress("UNCHECKED_CAST")
    check((filled["sections"] as List<Map<String, Any?>>)[0]["moduleIds"] == order)
    val added = rowsOf(filled).getValue("ARTIST_CREDITS")
    check(added["contributorId"] == "$MAIN" && added["viewAll"] == "artist/ARTIST_CREDITS/view-all?artistId=$MAIN" && titlesOf(added) == listOf("Fyge (Reworks)")) { "$added" }
    check(rowsOf(filled).getValue("ARTIST_APPEARS_ON")["type"] == "GRID_CARD")
}

private const val OLD = "https://api.tidal.com/v1/pages/contributor?artistId=$MAIN&countryCode=GR&deviceType=PHONE"

/** Built like the answers that two open TIDAL clients document. */
private fun oldList(artist: Int, songs: List<Song>, offset: Int, total: Int = songs.size, short: Int = 0) =
    """{"dataApiPath":"pages/data/$artist-abc?artistId=$artist","limit":50,"offset":$offset,"totalNumberOfItems":$total,"items":[${songs.drop(offset).take(50 - short).joinToString(",") { it.old() }}]}"""

private fun oldPage(artist: Int, songs: List<Song>, roles: String = """{"id":11,"name":"Performer"}""", short: Int = 0) =
    """{"title":"Credits","rows":[{"modules":[{"type":"CONTRIBUTOR_HEADER","title":"Credits for LEX","artist":{"id":$artist}}]},""" +
        """{"modules":[{"type":"ITEM_LIST_WITH_ROLES","title":"Credits","roleCategories":[$roles],"pagedList":${oldList(artist, songs, 0, short = short)}}]}]}"""

@Suppress("UNCHECKED_CAST")
private fun oldModule(page: Map<String, Any?>) = ((page["rows"] as List<Map<String, Any?>>)[1]["modules"] as List<Map<String, Any?>>)[0]

@Suppress("UNCHECKED_CAST")
private fun oldTitles(list: Map<String, Any?>) = (list["items"] as List<Map<String, Map<String, Any?>>>).map { it.getValue("item")["title"] as String }

@Suppress("UNCHECKED_CAST")
private fun testOldCredits(api: Api) {
    check(api.oldPageOf(OLD) == "$MAIN" && api.oldPageOf("https://api.tidal.com/v1/pages/contributor?countryCode=GR&artistId=7") == "7")
    for (other in listOf("https://api.tidal.com/v1/pages/contributor?countryCode=GR", "https://api.tidal.com/v1/pages/home?artistId=7", "https://evil.com/api.tidal.com/v1/pages/contributor?artistId=7", "https://api.tidal.com/v2/artist/7")) check(api.oldPageOf(other) == null) { other }
    check(api.oldPartOf("https://api.tidal.com/v1/pages/data/a-b?artistId=7&limit=50&offset=50") == "pages/data/a-b?artistId=7" && api.oldPartOf("https://api.tidal.com/v1/pages/data/a-b?limit=50&artistId=8") == "pages/data/a-b?artistId=8" && api.oldPartOf(OLD) == null) { "TIDAL may use the same path for every artist" }
    check(api.choiceOf("https://api.tidal.com/v1/pages/data/a-b?artistId=7&countryCode=GR&locale=el_GR&deviceType=PHONE&order=NAME&limit=50&x=1&offset=0") == "&order=NAME&x=1" && api.choiceOf("https://api.tidal.com/v1/pages/data/a-b?artistId=7&limit=50&offset=50") == "")
    check(api.offsetOf("https://x/y?limit=50&offset=170&z=1") == 170 && api.withOffset("https://x/y?limit=50&offset=170&z=1", 50) == "https://x/y?limit=50&offset=50&z=1")

    // His songs are far down among those of all the others.
    val crowd = (1..130).map { Song(1000 + it, "Somebody $it", 95) }
    val theirs = crowd + fyge + antigonidon + Song(1200, "Last", 1)
    val asked = mutableListOf<String>()
    val get = { url: String ->
        asked += url
        when {
            "contributor?artistId=$MIXED&countryCode=GR&deviceType=PHONE" in url -> oldPage(MIXED, theirs, """{"id":11,"name":"Performer"},{"id":2,"name":"Songwriter"}""")
            url.startsWith("https://api.tidal.com/v1/pages/data/$MIXED-abc?artistId=$MIXED&countryCode=GR&deviceType=PHONE&limit=50&offset=") ->
                oldList(MIXED, theirs, api.offsetOf(url), theirs.size)
            else -> error(url)
        }
    }
    val many = ownCredits + (1..76).map { Song(2000 + it, "Mine $it", 15) }
    val withOwn = { url: String -> if ("pages/data/$MAIN-abc" in url) oldList(MAIN, many, api.offsetOf(url), many.size).also { asked += url } else get(url) }
    val resolved = api.correction(credits = mapOf(MIXED to listOf(fyge, antigonidon)))
    fun titles(list: Any) = oldTitles(mapOf("items" to api.field(list, "items")))
    val page = oldPage(MAIN, many)
    val result = checkNotNull(api.oldList(OLD, page, MAIN, resolved, get = withOwn))
    val list = titles(result)
    check(list.take(6) == listOf("2XXX 1", "Fyge (Reworks)", "2XXX 2", "Euro", "Antigonidon", "Oxi") && list.size == 82) { "$list" }
    check(api.field(result, "tidalStart") == -1 && api.field(result, "total") == 80 && api.field(result, "path") == "pages/data/$MAIN-abc?artistId=$MAIN" && api.oldListOf(page) == "pages/data/$MAIN-abc?artistId=$MAIN" && api.oldListOf("{}") == null && asked.size == 4) { "$asked" }
    check(api.field(result, "others") == listOf("2 Fyge (Reworks)", "5 Antigonidon")) { "the log names what was added, and where" }
    val module = oldModule(api.parse(api.firstPart(result, (api.field(result, "items") as List<*>).take(50), 82)))
    check((module["roleCategories"] as List<*>).size == 2) { "the filter needs their roles, too" }
    check((module["pagedList"] as Map<String, Any?>).let { (it["items"] as List<*>).size == 50 && (it["items"] as List<*>)[1] == api.parse(fyge.old()) && "${it["totalNumberOfItems"]}" == "82" && "${it["limit"]}" == "50" })

    // Further down in TIDAL's own list: what is wrong or has been shown leaves a gap.
    val further = listOf(ownCredits[0], fyge, Song(68, "Somebody else's", 3, 471238348))
    check(api.ownEntries(oldList(MAIN, further, 0), resolved) == listOf(api.parse(ownCredits[0].old()), null, null))
    check(api.ownEntries(page, resolved) == null && api.ownEntries("""{"other":1}""", resolved) == null)
    val sliced = api.parse(api.oldPartWith(oldList(MAIN, many, 0), listOf(api.parse(fyge.old())), 50, 51)!!)
    check(oldTitles(sliced) == listOf("Fyge (Reworks)") && "${sliced["offset"]}" == "50" && "${sliced["totalNumberOfItems"]}" == "51" && sliced["dataApiPath"] != null)
    check(api.oldPartWith(page, emptyList(), 50, 51) == null)
    check(api.oldPageFor("https://api.tidal.com/v1/pages/data/a-b?artistId=7&order=NAME&countryCode=GR&limit=50&offset=50") == "https://api.tidal.com/v1/pages/contributor?artistId=7&countryCode=GR")
    check(api.oldPageFor("https://api.tidal.com/v1/pages/data/a-b?countryCode=GR") == null && api.oldPageFor(OLD) == null)

    // From the user's phone: the page showed other songs first than the list behind it, because the older
    // answer has another idea of what is popular. Now both follow the order that was found during the check.
    val odd = listOf(Song(64, "Oxi", 3), Song(61, "2XXX 1", 1), Song(66, "Brand new", 2), Song(62, "2XXX 2", 9), Song(63, "Euro", 5))
    val order = listOf(ownCredits[0], fyge, ownCredits[1], ownCredits[2], antigonidon, ownCredits[3])
    val ranked = api.correction(credits = mapOf(MIXED to listOf(antigonidon, fyge)), order = order)
    val inOrder = titles(checkNotNull(api.oldList(OLD, oldPage(MAIN, odd), MAIN, ranked, get = get)))
    check(inOrder == listOf("2XXX 1", "Brand new", "Fyge (Reworks)", "2XXX 2", "Euro", "Antigonidon", "Oxi")) { "$inOrder" }
    val card = rowsOf(api.parse(api.rewritePage(withCredits(page(MAIN, profiles().getValue(MAIN)), creditsRow(MAIN, ownCredits)), ranked)!!))
    check(titlesOf(card["ARTIST_CREDITS"]) == inOrder.filter { it != "Brand new" }.take(4)) { "the same songs in front: ${titlesOf(card["ARTIST_CREDITS"])}" }

    // Which list is on the screen shows in the songs that only one of them has.
    val own = api.field(result, "original") as List<Any?>
    val put = api.field(result, "items") as List<Any?>
    check(oldTitles(mapOf("items" to own)) == many.take(50).map { it.title })
    val tidals = listOf(api.parse(Song(1, "Old song", 5, 5).old()), api.parse(Song(2, "Fyge", 5, 5).old()))
    val ours = listOf(api.parse(Song(3, "Fyge (Reworks)", 5, 5).old()), api.parse(Song(2, "Fyge", 5, 5).old()))
    fun old(vararg texts: String) = api.showsOriginal(texts.toList(), ours, tidals)
    check(old("LEX", "Old song", "Performer") == true && old("old song (Remix) [Live]", "Fyge") == true && old("Fyge (Reworks)") == false && old(" Fyge (Reworks) ", "LEX") == false)
    check(old() == null && old("Fyge", "LEX") == null && old("Fyge (feat. X)") == null && old("(Remix)", "") == null && api.showsOriginal(listOf("Old song"), put, put) == null)

    // The screen can be sorted and limited to some roles. How the app asks for that does not matter.
    val name = { song: Song -> song.title.lowercase() }
    val sorts = mapOf<String, (List<Song>) -> List<Song>>(
        "NAME" to { l -> l.sortedBy(name) }, "NAME&dir=DESC" to { l -> l.sortedByDescending(name) }, "POPULAR&dir=ASC" to { l -> l.sortedBy { it.popularity } },
        "ROLE" to { l -> l.filter { it.id % 2 == 0 }.sortedByDescending { it.popularity } }, "USUAL" to { l -> l }, "MIXED_UP" to { l -> l.sortedBy { it.id * 7919 % 1000 } },
    )
    for ((sort, change) in sorts) {
        val fetched = mutableListOf<String>()
        val sorted = checkNotNull(api.oldList(OLD, page, MAIN, resolved, "&order=$sort") { url ->
            fetched += url
            val (artist, songs) = if ("artistId=$MIXED" in url) MIXED to theirs else MAIN to many
            if ("contributor" in url) oldPage(artist, songs).also { check("order" !in url) }
            else oldList(artist, if ("&order=$sort&" in url) change(songs) else songs, api.offsetOf(url), if ("&order=$sort&" in url) change(songs).size else songs.size)
        })
        val got = titles(sorted)
        val all = many + fyge + antigonidon
        when (sort) {
            "USUAL" -> check(got == list) { "the usual order: $got" }
            "MIXED_UP" -> check(got == change(many).map { it.title } + listOf("Fyge (Reworks)", "Antigonidon").sortedBy { t -> change(theirs).indexOfFirst { it.title == t } }) { "an order nobody knows: $got" }
            else -> check(got.toSet() == change(all).map { it.title }.toSet() && got.size == got.toSet().size) { "$sort: $got" }
        }
        if (sort.startsWith("NAME")) check(got == change(all).map { it.title }) { "$sort: $got" }
        if (sort == "ROLE") check(got.size < 60 && got.contains("Antigonidon") == (antigonidon.id % 2 == 0)) { "$got" }
        if (sort != "USUAL") check("order=$sort" in api.field(sorted, "partAddress") as String && api.field(sorted, "total") == change(many).size)
        check(fetched.size <= 10) { "$sort: ${fetched.size} calls" }
    }

    // Mixed profile: his songs from its own list, wherever they are, and from the others.
    asked.clear()
    val strict = api.correction(MIXED, strict = true, credits = mapOf(MIXED to listOf(fyge, antigonidon), MAIN to listOf(ownCredits[0])))
    val mixed = checkNotNull(api.oldList(OLD.replace("$MAIN", "$MIXED"), oldPage(MIXED, theirs), MIXED, strict) { url -> if ("artistId=$MAIN" in url) oldPage(MAIN, many).also { asked += url } else get(url) })
    check(titles(mixed) == listOf("2XXX 1", "Fyge (Reworks)", "Antigonidon") && api.field(mixed, "tidalStart") == -1) { "${titles(mixed)}" }
    check(asked.size == 3) { "his own first part is there already: $asked" }
    check(api.ownEntries(oldList(MIXED, theirs, 50), strict)!!.all { it == null })

    // Whatever goes wrong with another profile, his own songs stay.
    val alone = checkNotNull(api.oldList(OLD, oldPage(MAIN, many), MAIN, resolved) { null })
    check(titles(alone).size == 50 && api.field(alone, "tidalStart") == 50) { "TIDAL's own list goes on where it stopped" }
    // TIDAL's list has moved on between two parts.
    val moved = checkNotNull(api.oldList(OLD, oldPage(MAIN, many), MAIN, resolved) { url -> if ("pages/data/$MAIN" in url) oldList(MAIN, many, 45, many.size) else get(url) })
    check(titles(moved).let { it.size == it.toSet().size })
    for (unknown in listOf("""{"rows":[]}""", """{"rows":[{"modules":[{"type":"TRACK_LIST","pagedList":{"items":[],"totalNumberOfItems":0}}]}]}""", """{"items":[]}""")) {
        check(api.oldList(OLD, unknown, MAIN, resolved, get = get) == null) { unknown }
    }
}

/**
 * What the user saw on the phone: 88 songs were sent at once, and those past 50 were never on the screen.
 * So the apps here only take what fits into a part, and go on by the number of parts or of entries.
 */
private fun testParts(api: Api) {
    for (size in listOf(30, 50, 53, 230, 300, 430, 460)) for (byPart in listOf(false, true)) for (gaps in listOf(0, 3)) scroll(api, size, byPart, gaps)
    val parts = api.newParts()
    val none = { _: Int -> error("not needed") }
    fun part(offset: Int, tidal: (Int) -> List<Any?>? = none) = api.part(parts, offset, tidal)
    fun items(part: Any) = api.field(part, "items") as List<*>
    api.parts(parts, "begin", "x", "7", (1..88).toList(), -1, 50)
    check(items(part(0)) == (1..50).toList() && items(part(50)) == (51..88).toList() && items(part(88)) == emptyList<Any>() && items(part(100)) == emptyList<Any>())
    check(listOf(0, 50, 88, 100).all { api.parts(parts, "tidalOffset", "x", it) == -1 }) { "nothing of TIDAL's own list is needed" }
    check(api.total(part(0), 53) == 88 && api.total(part(50), 53) == 88 && api.parts(parts, "artistOf", "x") == "7" && api.parts(parts, "size", "x") == 88)

    // Five were added to the first 50. The second part is filled up, so that it does not look like the end.
    val tidal = { at: Int -> (at until minOf(at + 50, 180)).map { 1000 + it } }
    api.parts(parts, "begin", "x", "7", (1..55).toList(), 50, 50)
    val second = part(50, tidal)
    check(items(second) == (51..55).toList() + (1050..1094).toList() && api.total(second, 180) == 185) { "${items(second)}" }
    check(api.parts(parts, "tidalOffset", "x", 50) == -1 && api.parts(parts, "tidalOffset", "x", 100) == 100) { "each part takes one call" }
    check(items(part(100, tidal)) == (1095..1144).toList() && items(part(150, tidal)) == (1145..1179).toList())
    check(items(part(100, tidal)) == (1095..1144).toList()) { "the app may ask for a part again" }
    // Most of what TIDAL has there is wrong: reads on, but not forever.
    var calls = 0
    api.parts(parts, "begin", "x", "7", (1..50).toList(), 50, 50)
    check(items(part(50) { at -> calls++; List(50) { i -> if (i < 12) at + i else null } }).size == 36 && calls == 3)
    check(api.total(part(50) { at -> List(50) { i -> if (i < 12) at + i else null } }, 300) == 200) { "more than are shown, so that the app asks again: 50, a part, and 100 to come" }
    calls = 0
    check(items(part(50) { calls++; List<Any?>(50) { null } }).isEmpty() && calls == 3)
    // It cannot be reached: what is known is shown, and the next try begins at the same place.
    api.parts(parts, "begin", "x", "7", (1..55).toList(), 50, 50)
    check(items(part(50) { null }) == (51..55).toList() && api.parts(parts, "tidalOffset", "x", 55) == 50 && api.parts(parts, "tidalOffset", "x", 100) == 50)
    // The user removes 3, 60 and adds 200 while the first part is on the screen: 3 stays there until it is loaded again.
    val key = java.util.function.Function<Any?, String> { "$it" }
    fun follow(shown: List<Int>?, list: String = "x") = api.parts(parts, "follow", list, shown?.map { "$it" }, key)
    api.parts(parts, "begin", "x", "7", (1..88).toList(), -1, 50)
    api.parts(parts, "outdate", "8")
    check(api.parts(parts, "artistOf", "x") == "7")
    api.parts(parts, "outdate", "7")
    check(api.parts(parts, "artistOf", "x") == null && items(part(50)) == (51..88).toList())
    api.parts(parts, "begin", "x", "7", listOf(1, 200) + (2..88).filter { it != 3 && it != 60 }, -1, 50)
    follow((1..50).toList())
    check(items(part(50)) == listOf(200) + (51..88).filter { it != 60 } && api.parts(parts, "artistOf", "x") == "7")
    check(items(part(0)) == listOf(1, 200) + (2..50).filter { it != 3 }) { "from the beginning, it is the new one" }

    // The app first shows TIDAL's own beginning and later the corrected one: nothing is missing, and nothing comes twice.
    api.parts(parts, "begin", "x", "7", listOf(201, 202) + (1..53), -1, 50)
    api.parts(parts, "begin", "x&order=NAME", "7", (1..60).toList(), -1, 50)
    check(api.parts(parts, "first", "x") == listOf(201, 202) + (1..48) && (api.parts(parts, "startingWith", "x") as List<*>).toSet() == setOf("x", "x&order=NAME"))
    repeat(2) {
        follow((1..50).toList())
        check(items(part(50)) == listOf(201, 202, 51, 52, 53))
        for (shown in listOf(null, emptyList(), listOf(201, 202) + (1..48))) {
            follow(shown)
            check(items(part(50)) == (49..53).toList()) { "$shown: ${items(part(50))}" }
        }
    }
    follow(listOf(1), "nobody's")

    // The version tag says which songs the app has.
    val songs = listOf(MAIN, 5, 999999999).map { api.parse(Song(it, "x", 1, 1).old()) }
    val tag = api.credits("tagOf", "{}", songs) as String
    check(tag.startsWith("\"mt") && api.credits("idsInTag", tag) == listOf("$MAIN", "5", "999999999") && api.credits("idsInTag", "W/$tag") == api.credits("idsInTag", tag)) { tag }
    check(tag != api.credits("tagOf", "{} ", songs) && tag != api.credits("tagOf", "{}", songs.reversed()))
    for (other in listOf(null, "", "\"abc\"", "\"mt5f3a1b\"", "W/\"0a1.2.3\"", "\"mt12.<\"")) check(api.credits("idsInTag", other) == null) { "$other" }

    // The app goes on where it was before it was started anew.
    val anew = api.newParts()
    check(api.parts(anew, "tidalOffset", "x", 70) == 70 && api.parts(anew, "artistOf", "x") == null && (api.field(api.part(anew, 70, tidal), "items") as List<*>).first() == 1070)
}

/** @param gaps entries that TIDAL leaves out of each part, for example because of the country */
private fun scroll(api: Api, size: Int, byPart: Boolean, gaps: Int) {
    val many = (1..size).map { Song(3000 + it, "Mine $it", 90 - it / 6, if (it % 40 == 0) 471238348 else 5) }
    val left = many.filterIndexed { i, _ -> i % 50 < 50 - gaps }
    val own = left.filter { it.album == 5 }.map { it.title }
    val guests = (1..40).map { Song(5000 + it, "Guest $it", 2 * it) }
    val resolved = api.correction(credits = mapOf(MIXED to guests))
    val parts = api.newParts()
    val seen = mutableListOf<String>()
    var offset = 0
    var total = 1
    var calls = 0
    while (offset < total && calls++ < 20) {
        fun tidal(at: Int): List<Any?>? = if (at >= size) emptyList() else api.ownEntries(oldList(MAIN, many, at, size, gaps), resolved)
        val whole = if (offset > 0) null else checkNotNull(api.oldList(OLD, oldPage(MAIN, many, short = gaps), MAIN, resolved) { url -> if ("$MAIN" in url) oldList(MAIN, many, api.offsetOf(url), size, gaps) else oldPage(MIXED, guests) })
        if (whole != null) api.parts(parts, "begin", "x", "$MAIN", api.field(whole, "items"), api.field(whole, "tidalStart"), 50)
        val part = api.part(parts, offset, ::tidal)
        val items = api.field(part, "items") as List<Any?>
        @Suppress("UNCHECKED_CAST")
        val list = if (whole != null) oldModule(api.parse(api.firstPart(whole, items, api.total(part, api.field(whole, "total") as Int))))["pagedList"] as Map<String, Any?>
        else api.parse(api.oldPartWith(oldList(MAIN, many, 0), items, offset, api.total(part, size))!!)
        val sent = oldTitles(list)
        check(sent.size <= 50) { "$size: ${sent.size} at once" }
        seen += sent
        total = "${list["totalNumberOfItems"]}".toInt()
        if (gaps == 0 && offset == 0) check(total == api.parts(parts, "size", "x") as Int + maxOf(0, size - 300)) { "$size: total $total" }
        check(sent.size >= 30 || seen.size >= own.size + guests.size) { "$size by part $byPart: a part of ${sent.size} looks like the end" }
        offset += if (byPart) 50 else sent.size
        if (sent.isEmpty()) break
    }
    val want = own + guests.map { it.title }
    check(seen.size == seen.toSet().size) { "$size by part $byPart: something twice" }
    check(seen.toSet() == want.toSet()) { "$size by part $byPart, $gaps gaps: ${want - seen.toSet()} missing, ${seen - want.toSet()} too many" }
}
