package io.github.kelsios.artistfix

import java.io.File
import java.lang.reflect.InvocationTargetException
import java.nio.file.Files
import java.util.function.Consumer
import java.util.function.Function
import java.lang.reflect.Proxy

/**
 * Replays artists that went wrong on TIDAL. Titles, dates, genres and copyright lines are what
 * Apple returned on 30 Dec 2026 (store: Greece). Barcodes and TIDAL IDs are made up, and so is
 * everything marked "assumed".
 */
private const val DAY = 24L * 60 * 60_000
/** 31 December 2026. */
private const val NOW = 20_818 * DAY
private const val QUERY = "countryCode=GR"

private class Apple(val artist: Long, val credit: String, val title: String, val tracks: Int, val date: String, val genre: String, val label: String, val stores: String = "gr us") {
    val upc = "%012d".format((artist.toString() + title).hashCode().toLong() and 0xffffffffL)
    val collection = upc.trimStart('0').toLong() + 7
}

private class Tidal(val title: String, val tracks: Int, val date: String, val label: String, val upc: String, val quality: String = "LOSSLESS") {
    val id = (title + upc).hashCode() and 0x7fffffff
}

/** The same release on TIDAL. */
private fun Apple.onTidal(title: String = this.title, label: String = this.label.replace("℗", "(C)")) =
    Tidal(title.removeSuffix(" - Single").removeSuffix(" - EP"), tracks, date, label, "0$upc")

private fun unknown(title: String, tracks: Int, date: String, label: String) = Tidal(title, tracks, date, label, "9%011d".format(title.hashCode() and 0x7fffffff))

/** A song on somebody else's record. [album] is what TIDAL calls that record. */
private class Guest(val title: String, val seconds: Int, val album: String = "Album of $title", vararg val by: Pair<Int, String> = arrayOf(950 to "Somebody"), val atmos: Boolean = false, val writes: Boolean = false, val popularity: Int = 50, val listed: Boolean = true) {
    val id = (title + album + atmos).hashCode() and 0x3fffffff
    val albumId = (album + atmos).hashCode() and 0x3fffffff
}

/** The same at Apple: whose record it is, and the credit. */
private class GuestAtApple(val title: String, val seconds: Int, val lead: Long, val credit: String, val genre: String = "Hip-Hop/Rap")

private enum class Format { NEW, OLD, UNKNOWN }

private fun apple(artist: Long, text: String) = text.trim().lines().map { it.trim().split(" | ") }.map { (credit, title, tracks, date, genre, label) ->
    Apple(credit.substringBefore(":", "").toLongOrNull() ?: artist, credit.substringAfter(":"), title, tracks.toInt(), date, genre, label)
}

private operator fun <T> List<T>.component6() = this[5]

private class World(
    /** Apple's artist ID to name, genre and catalogue. */
    val artists: Map<Long, Triple<String, String, List<Apple>>>,
    /** TIDAL's profile ID to name and releases. */
    val profiles: Map<Int, Pair<String, List<Tidal>>>,
) {
    val calls = mutableListOf<String>()
    val prepared = mutableListOf<String>()
    var appleCallsLeft = 1000
    /** Longer barcode lists are answered with nothing. */
    var mostBarcodes = 25
    var tidalDown = false
    var viewAllBroken = false
    var ignoresOffset = false
    var saved: Pair<Set<String>, Set<String>>? = null
    /** Other profiles of the same name: whose they are at Apple, and whether the user knows the artist. */
    var namesakes: (Any) -> List<Any?> = { emptyList() }
    /** Songs on a profile that belong to other people's records, with their length. */
    var guests: Map<Int, List<Pair<String, Int>>> = emptyMap()
    var guestsAtApple: Map<Long, List<Pair<String, Int>>> = emptyMap()
    /** What the credits of a profile list in front of its own songs. */
    var credits: Map<Int, List<Guest>> = emptyMap()
    var creditsAtApple: Map<Long, List<GuestAtApple>> = emptyMap()
    var creditsFormat = Format.NEW
    var mostSongs = 200
    var mostWithSongs = 6
    /** Apple does not answer when one of these is among the artists. */
    var noSongs: Set<String> = emptySet()
    var withoutCredits = -1
    var oldCreditsDown = false
    var searchDown = false
    var artistSearchDown = false
    /** Whether TIDAL's popular tracks go on with songs by others, in parts of 50. */
    var longTracks = false
    /** A second artist on a release, by its title. */
    var featured: Map<String, Pair<Int, String>> = emptyMap()
    /** Profiles whose page has songs but no releases. */
    var onlySongs: Set<Int> = emptySet()
    /** What an earlier check left behind. */
    var memory: Any? = null
    /** What Apple will most likely be asked for. */
    val applePrepared = mutableListOf<String>()
    /** Rows that TIDAL leaves out, as it does with empty ones. */
    var rows: Map<Int, String> = emptyMap()

    private fun q(s: String) = "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

    private fun json(a: Apple) = """{"wrapperType":"collection","collectionId":${a.collection},"artistId":${a.artist},"artistName":${q(a.credit)},"collectionName":${q(a.title)},"trackCount":${a.tracks},"releaseDate":"${a.date}T07:00:00Z","primaryGenreName":${q(a.genre)},"copyright":${q(a.label)}}"""

    fun release(profile: Int, t: Tidal): String {
        val artists = """{"id":$profile,"name":${q(profiles.getValue(profile).first)},"main":true}""" + featured[t.title]?.let { (id, name) -> """,{"id":$id,"name":${q(name)}}""" }.orEmpty()
        return """{"type":"ALBUM","latestRelease":false,"data":{"id":${t.id},"title":${q(t.title)},"type":"${if (t.tracks > 6) "ALBUM" else "SINGLE"}","numberOfTracks":${t.tracks},"duration":${seconds(t.title) * t.tracks},"releaseDate":"${t.date}","copyright":${q(t.label)},"upc":"${t.upc}","audioQuality":"${t.quality}","cover":"f60345e7-f3aa-4456-ac76-c7747a669e15","artists":[$artists],"popularity":${t.id % 90},"doublePopularity":0.${t.id % 90 + 10}}}"""
    }

    private fun seconds(title: String) = 150 + (title.hashCode() and 0xffff) % 200

    private fun track(t: Tidal) = """{"type":"TRACK","data":{"id":${t.id}1,"title":${q(t.title)},"duration":${seconds(t.title)},"isrc":"T${t.id}","album":{"id":${t.id},"title":${q(t.title)}},"doublePopularity":0.${t.id % 90 + 10}}}"""

    private fun guest(title: String, seconds: Int) = """{"type":"TRACK","data":{"id":${title.hashCode() and 0x7fffffff},"title":${q(title)},"duration":$seconds,"isrc":"G$title","album":{"id":${seconds}999,"title":"Somebody's album"},"doublePopularity":0.95}}"""

    private fun creditData(id: Int, g: Guest): String {
        val artists = (g.by.toList() + if (g.writes) emptyList() else listOf(id to profiles.getValue(id).first)).joinToString(",") { (i, n) -> """{"id":$i,"name":${q(n)}}""" }
        return """{"id":${g.id},"title":${q(g.title)},"duration":${g.seconds},"audioModes":["${if (g.atmos) "DOLBY_ATMOS" else "STEREO"}"],"artists":[$artists],"album":{"id":${g.albumId},"title":${q(g.album)}},"popularity":${g.popularity}}"""
    }

    private fun ownSong(id: Int, t: Tidal) = """{"id":${t.id}1,"title":${q(t.title)},"duration":${seconds(t.title)},"artists":[{"id":$id,"name":${q(profiles.getValue(id).first)}}],"album":{"id":${t.id},"title":${q(t.title)}},"popularity":40}"""

    private fun creditData(id: Int) = credits[id].orEmpty().map { creditData(id, it) } + profiles.getValue(id).second.map { ownSong(id, it) }

    private fun creditsPart(id: Int, from: Int): String? = when (creditsFormat) {
        Format.NEW -> """{"title":"x","items":[${creditData(id).drop(from).take(50).joinToString(",") { """{"type":"TRACK_CREDITS","following":false,"data":$it}""" }}]}"""
        Format.OLD -> null
        Format.UNKNOWN -> """{"entries":[{"secret":"title"}]}"""
    }

    private fun oldPart(id: Int, from: Int) = """{"dataApiPath":"pages/data/$id-x?artistId=$id","limit":50,"offset":$from,"totalNumberOfItems":${creditData(id).size},"items":[${creditData(id).drop(from).take(50).joinToString(",") { """{"item":$it,"type":"track","roles":[]}""" }}]}"""

    private fun appearsOn(id: Int) = credits[id].orEmpty().distinctBy { it.albumId }.map { g ->
        """{"type":"ALBUM","data":{"id":${g.albumId},"title":${q(g.album)},"type":"ALBUM","numberOfTracks":12,"releaseDate":"2024-01-01","upc":"1","artists":[${g.by.joinToString(",") { (i, n) -> """{"id":$i,"name":${q(n)}}""" }}]}}"""
    }

    /** Exactly the layout the Android app logged. */
    fun page(id: Int): String {
        val (name, all) = profiles.getValue(id)
        fun tab(module: String, of: List<Tidal>) = """{"label":"x","sourceType":"x","selected":false,"showQuickPlay":false,"viewAll":"artist/$module/view-all?artistId=$id","items":[${of.take(6).joinToString(",") { release(id, it) }}]}"""
        val listed = if (id in onlySongs) emptyList() else all
        val tabs = listOf(tab("ARTIST_POPULAR_RELEASES", listed), tab("ARTIST_ALBUMS", listed.filter { it.tracks > 6 }), tab("ARTIST_TOP_SINGLES", listed.filter { it.tracks <= 6 }))
        return """{"type":"ARTIST","header":{"type":"ARTIST","playableContent":{"play":true,"shuffle":true,"items":[],"url":"artist/$id/playable","cursor":null}},"item":{"type":"ARTIST","data":{"id":$id,"name":${q(name)}}},"items":[
            {"type":"TRACK_LIST","moduleId":"ARTIST_TOP_TRACKS","title":"t","icons":[],"items":[${all.take(4).joinToString(",", transform = ::track)}],"subtitle":null,"viewAll":"artist/ARTIST_TOP_TRACKS/view-all?artistId=$id"},
            {"type":"DISCOGRAPHY_TABS","moduleId":"ARTIST_DISCOGRAPHY","title":"t","icons":[],"viewAll":"artist/ARTIST_DISCOGRAPHY/view-all?artistId=$id","tabs":[${tabs.joinToString(",")}]}${rows[id].orEmpty()}],
            "sections":[{"type":"ALL","moduleIds":["ARTIST_TOP_TRACKS","ARTIST_DISCOGRAPHY"]}]}"""
    }

    val tidal = Function<String, String?> { url ->
        calls += url
        if (tidalDown) return@Function null
        Regex(".*/v2/artist/(\\d+)\\?$QUERY").matchEntire(url)?.let { return@Function page(it.groupValues[1].toInt()) }
        Regex(".*/v2/artist/(ARTIST_[A-Z_]+)/view-all\\?artistId=(\\d+)&$QUERY(&limit=50&offset=(\\d+))?").matchEntire(url)?.let {
            val id = it.groupValues[2].toInt()
            val all = profiles.getValue(id).second
            val from = if (ignoresOffset) 0 else it.groupValues[4].ifEmpty { "0" }.toInt()
            if (viewAllBroken) return@Function """{"error":"new format"}"""
            if (it.groupValues[1] == "ARTIST_CREDITS") return@Function if (id == withoutCredits) null else creditsPart(id, from)
            if (it.groupValues[1] == "ARTIST_APPEARS_ON") return@Function """{"title":"x","items":[${appearsOn(id).drop(from).take(50).joinToString(",")}]}"""
            return@Function """{"title":"x","subtitle":null,"itemLayout":"x","filters":[],"description":null,"items":[""" + when (it.groupValues[1]) {
                "ARTIST_ALBUMS" -> all.filter { r -> r.tracks > 6 }.drop(from).take(50).map { r -> release(id, r) }
                "ARTIST_TOP_SINGLES" -> all.filter { r -> r.tracks <= 6 }.drop(from).take(50).map { r -> release(id, r) }
                else -> if (longTracks) (all.map(::track) + credits[id].orEmpty().filter { !it.writes && it.listed }.map { """{"type":"TRACK","following":false,"data":${creditData(id, it)}}""" }).drop(from).take(50) else all.map(::track) + guests[id].orEmpty().map { (title, seconds) -> guest(title, seconds) } + """{"type":"TRACK","data":{"id":5,"title":"Guest on $id","isrc":"G$id","album":{"id":999,"title":"Compilation"},"doublePopularity":0.5}}"""
            }.joinToString(",") + "]}"
        }
        Regex(".*/v1/pages/contributor\\?artistId=(\\d+)&$QUERY").matchEntire(url)?.let {
            if (creditsFormat != Format.OLD || oldCreditsDown) return@Function null
            return@Function """{"rows":[{"modules":[{"type":"CONTRIBUTOR_HEADER"}]},{"modules":[{"type":"ITEM_LIST_WITH_ROLES","roleCategories":[],"pagedList":${oldPart(it.groupValues[1].toInt(), 0)}}]}]}"""
        }
        Regex(".*/v1/pages/data/(\\d+)-x\\?artistId=\\1&$QUERY&limit=50&offset=(\\d+)").matchEntire(url)?.let { return@Function oldPart(it.groupValues[1].toInt(), it.groupValues[2].toInt()) }
        check("/v1/search?types=" in url) { url }
        val text = java.net.URLDecoder.decode(url.substringAfter("query=").substringBefore("&"), "UTF-8")
        if ("types=ARTISTS" in url) {
            if (searchDown || artistSearchDown) return@Function null
            // TIDAL also finds similar names.
            val named = profiles.filter { (_, p) -> p.first.equals(text, ignoreCase = true) || p.first.startsWith(text, ignoreCase = true) }
            return@Function """{"artists":{"limit":50,"items":[${named.entries.joinToString(",") { (id, p) -> """{"id":$id,"name":${q(p.first)},"popularity":5}""" }}]}}"""
        }
        if ("types=TRACKS" in url) {
            if (searchDown) return@Function null
            val tracks = credits.flatMap { (id, all) -> all.filter { "${it.by.first().second} ${it.title.substringBefore(" (")}" == text }.map { creditData(id, it) } }
            return@Function """{"tracks":{"limit":20,"items":[${tracks.joinToString(",")}]}}"""
        }
        val hits = profiles.flatMap { (id, p) -> p.second.filter { t -> listOfNotNull(p.first, featured[t.title]?.second).any { text.equals("$it ${t.title}", ignoreCase = true) } }.map { t ->
            """{"id":${t.id},"title":${q(t.title)},"numberOfTracks":${t.tracks},"releaseDate":"${t.date}","artists":[{"id":$id,"name":${q(p.first)}}]}"""
        } }
        """{"albums":{"limit":20,"items":[${hits.joinToString(",")}]}}"""
    }

    val apple = Function<String, String?> { url ->
        calls += url
        if (appleCallsLeft-- <= 0) return@Function null
        check(url.startsWith("https://itunes.apple.com/lookup?") && Regex(".*&country=(gr|us)").matches(url)) { url }
        val store = url.takeLast(2)
        val value = url.substringAfter("=").substringBefore("&").split(",")
        val results = if ("lookup?upc=" in url) {
            check(value.size <= 25)
            artists.values.flatMap { it.third }.filter { value.size <= mostBarcodes && it.upc in value && store in it.stores }.distinctBy { it.collection }.map(::json)
        } else if ("&entity=song" in url) {
            check(value.size <= mostWithSongs) { "too much at once" }
            if (value.any { it in noSongs }) return@Function null
            value.map(String::toLong).flatMap { id ->
                listOf("""{"wrapperType":"artist","artistId":$id}""") + (artists.getValue(id).third.take(mostSongs).map { it.title.removeSuffix(" - Single") to seconds(it.onTidal().title) } + guestsAtApple[id].orEmpty())
                    .map { (title, seconds) -> """{"wrapperType":"track","artistId":$id,"trackName":${q(title)},"trackTimeMillis":${seconds * 1000 + 400}}""" } +
                    creditsAtApple[id].orEmpty().map { """{"wrapperType":"track","artistId":${it.lead},"artistName":${q(it.credit)},"trackName":${q(it.title)},"trackTimeMillis":${it.seconds * 1000 + 400},"primaryGenreName":${q(it.genre)}}""" }
            }
        } else {
            value.flatMap { id -> artists.getValue(id.toLong()).let { (name, genre, list) ->
                listOf("""{"wrapperType":"artist","artistId":$id,"artistName":${q(name)},"primaryGenreName":${q(genre)}}""") + list.filter { store in it.stores }.map(::json)
            } }
        }
        """{"results":[${results.joinToString(",")}]}"""
    }
}

private class Finder(classesDir: File) {
    private val loader = java.net.URLClassLoader(arrayOf(classesDir.toURI().toURL()))
    private fun cls(name: String) = loader.loadClass("io.github.kelsios.artistfix.$name")
    private fun <T> unwrap(block: () -> T): T = try { block() } catch (e: InvocationTargetException) { throw e.targetException }
    private fun make(name: String, vararg args: Any?): Any = unwrap { cls(name).declaredConstructors.single { it.parameterCount == args.size }.apply { isAccessible = true }.newInstance(*args) }
    fun call(o: Any, name: String, vararg args: Any?): Any? = unwrap { o.javaClass.declaredMethods.single { it.name == name && it.parameterCount == args.size && !it.isSynthetic }.apply { isAccessible = true }.invoke(o, *args) }
    fun get(o: Any, name: String): Any? = o.javaClass.getDeclaredField(name).apply { isAccessible = true }.get(o)

    fun static(type: String, name: String, vararg args: Any?): Any? = unwrap { cls(type).declaredMethods.single { it.name == name && it.parameterCount == args.size }.apply { isAccessible = true }.invoke(null, *args) }

    fun choice(shown: Set<String>, hidden: Set<String>?, show: Set<String> = emptySet(), hide: Set<String> = emptySet(), showSongs: Set<String> = emptySet(), hideSongs: Set<String> = emptySet()): Any =
        make("ArtistFinder\$Choice", shown, hidden, show, hide, showSongs, hideSongs)
    fun choose(book: Any, id: Int, artists: Set<String>, showSongs: Set<String> = emptySet(), hideSongs: Set<String> = emptySet()) =
        call(book, "choose", "$id", artists, emptySet<String>(), emptySet<String>(), showSongs, hideSongs)
    fun namesake(profile: Int, artists: Set<String>, certain: Boolean, onlySongs: Boolean = false): Any =
        make("ArtistBook\$Namesake", "$profile", artists, certain, onlySongs)
    fun batch(checks: Int, get: (String) -> String?): Any = make("AppleBatch", checks, Function<String, String?> { get(it) })
    fun name(text: String): Any = make("ArtistName", text)
    fun search(): Any = make("ArtistSearch")
    fun glance(world: World, profiles: List<*>, name: String): Any = static("ArtistGlance", "at", profiles, name,
        cls("ArtistPageUrl").getMethod("parse", String::class.java).invoke(null, "https://api.tidal.com/v2/artist/1?$QUERY"), "gr", world.tidal, Consumer<List<String>> { world.prepared += it }, world.apple)!!
    fun seen(glances: Any) = (glances as Map<*, *>).entries.associate { it.key as String to (get(it.value!!, "artist") as String to get(it.value!!, "releases") as Int) }

    private fun knowledge(world: World): Any = Proxy.newProxyInstance(loader, arrayOf(cls("ArtistFinder\$Knowledge"))) { _, method, args ->
        when (method.name) {
            "saved" -> world.saved?.let { (albums, tracks) -> make("ArtistLibrary\$Saved", albums, tracks) }
            "namesakes" -> world.namesakes(args[0])
            "memory" -> world.memory
            else -> null
        }
    }

    fun run(world: World, id: Int, choice: Any? = null, at: Long = NOW, batch: Any? = null): Any? =
        // Everything must survive being stored.
        runUnstored(world, id, choice, at, batch)?.let { finding ->
            unwrap { cls("ArtistFinding").getDeclaredMethod("fromJson", String::class.java).apply { isAccessible = true }.invoke(null, call(finding, "toJson")) }
        }

    @Suppress("UNCHECKED_CAST")
    fun runUnstored(world: World, id: Int, choice: Any? = null, at: Long = NOW, batch: Any? = null): Any? {
        val before = world.calls.size
        val finding = find(world, id, choice, at, batch)
        if (finding != null && world.memory == null && batch == null && get(finding, "complete") as Boolean) {
            repeatWithMemory(world, id, choice, at, finding, world.calls.drop(before))
        }
        return finding
    }

    /** Whatever an artist looks like: with what the first check left behind, the next one finds the same with fewer calls. */
    private fun repeatWithMemory(world: World, id: Int, choice: Any?, at: Long, first: Any, firstCalls: List<String>) {
        val lists = listOf(world.calls, world.prepared, world.applePrepared)
        val sizes = lists.map { it.size }
        val left = world.appleCallsLeft
        world.memory = reread(get(first, "memory")!!)
        world.appleCallsLeft = 1000
        val again = checkNotNull(find(world, id, choice, at + 1000, null))
        world.memory = null
        fun barcodes(calls: List<String>) = calls.filter { "upc=" in it }.flatMap { url -> url.substringAfter("upc=").substringBefore("&").split(",").map { it + url.takeLast(2) } }
        val askedAgain = barcodes(world.calls.drop(sizes[0])) intersect barcodes(firstCalls).toSet()
        // What Apple does not have yet has to be asked for again.
        if (askedAgain.isNotEmpty() && get(first, "unsettled") != true) differences += "$id asked again: $askedAgain"
        val calls = world.calls.drop(sizes[0]).count { "itunes" in it }
        val (then, now) = listOf(first, again).map { parse(call(it, "toJson") as String) as Map<*, *> }
        // On pages that are too long to look up everything at once, the next check goes on where this one stopped.
        val long = (then["groups"] as List<*>).sumOf { ((it as Map<*, *>)["releases"] as List<*>).size } > 100
        if (long && (hidden(first) - hidden(again)).isNotEmpty()) differences += "$id comes back: ${hidden(first) - hidden(again)}"
        for (key in then.keys - "at" - (if (long) setOf("groups") else emptySet())) {
            // Sets have no order of their own.
            fun plain(o: Any?) = if (key in setOf("ownSongs") && o is List<*>) o.map { "$it" }.toSet() else o
            if (plain(then[key]) != plain(now[key])) differences += "$id $key: ${"${then[key]}".replace(Regex("(cover|copyright|doublePopularity|latestRelease|audioQuality)=[^,}]*,? ?"), "").take(900)}\n  now ${"${now[key]}".replace(Regex("(cover|copyright|doublePopularity|latestRelease|audioQuality)=[^,}]*,? ?"), "").take(900)}"
        }
        repeated += Triple(id, firstCalls.count { "itunes" in it }, calls)
        lists.zip(sizes).forEach { (list, size) -> while (list.size > size) list.removeAt(list.size - 1) }
        world.appleCallsLeft = left
    }

    val differences = mutableListOf<String>()
    /** Artist, and calls to Apple the first and the second time. */
    val repeated = mutableListOf<Triple<Int, Int, Int>>()

    /** What is new on TIDAL since the memory was written, or null when TIDAL does not answer. */
    fun news(memory: Any, world: World, id: Int): String? = static("ArtistNews", "since", memory, "$id", world.profiles.getValue(id).first,
        cls("ArtistPageUrl").getMethod("parse", String::class.java).invoke(null, "https://api.tidal.com/v2/artist/$id?$QUERY"), world.tidal, Consumer<List<String>> { world.prepared += it }) as String?

    /** The way it comes back from storage. */
    fun reread(memory: Any): Any = static("ArtistMemory", "fromJson", call(memory, "toJson"))!!

    private fun find(world: World, id: Int, choice: Any?, at: Long, batch: Any?): Any? {
        val url = cls("ArtistPageUrl").getMethod("parse", String::class.java).invoke(null, "https://api.tidal.com/v2/artist/$id?$QUERY")
        return call(make("ArtistFinder", url, "gr", if (choice is Set<*>) choice(choice as Set<String>, null) else choice,
            knowledge(world),
            world.tidal, Consumer<List<String>> { world.prepared += it },
            if (batch == null) world.apple else Function<String, String?> { call(batch, "ask", it) as String? },
            Consumer<String> { world.applePrepared += it }, batch != null, at), "run")
    }

    fun book(dir: File) = make("ArtistBook", dir)
    fun library(file: File) = make("ArtistLibrary", file)

    @Suppress("UNCHECKED_CAST")
    private fun titles(o: Any?) = (o as List<Map<String, Any?>>).map { (it["data"] as Map<String, Any?>)["title"] as String }.toSet()

    @Suppress("UNCHECKED_CAST")
    fun groups(finding: Any) = (get(finding, "groups") as List<Any>).associate { get(it, "key") as String to (get(it, "shown") as Boolean to titles(get(it, "releases"))) }
    fun hidden(finding: Any) = groups(finding).values.filter { !it.first }.flatMap { it.second }.toSet()
    fun added(finding: Any) = titles(get(finding, "added"))
    @Suppress("UNCHECKED_CAST")
    fun hiddenOnPage(finding: Any): Set<String> {
        val ids = get(call(finding, "resolve")!!, "foreignIds") as Set<String>
        val all = (get(finding, "groups") as List<Any>).flatMap { get(it, "releases") as List<Map<String, Map<String, Any?>>> }
        return all.map { it.getValue("data") }.filter { "${it["id"]}" in ids }.map { it["title"] as String }.toSet()
    }
    fun mixed(finding: Any) = get(finding, "mixed") as Boolean
    fun complete(finding: Any) = get(finding, "complete") as Boolean
    fun songs(finding: Any) = titles(get(call(finding, "resolve")!!, "tracks"))
    private val jsonCls = loader.loadClass("io.github.kelsios.artistfix.Json")
    private fun parse(json: String) = jsonCls.getMethod("parseObject", String::class.java).invoke(null, json)
    fun stringify(o: Any?) = jsonCls.getMethod("stringify", Any::class.java).invoke(null, o) as String
    fun titlesOf(o: Any?) = titles(o)
    fun rewriteRow(json: String, module: String, first: Boolean, correction: Any): String {
        val row = parse(json)
        static("ArtistPage", "rewriteList", static("ArtistPage", "entriesOf", row, module), module, first, correction)
        return stringify(row)
    }
    fun credits(finding: Any) = titles(get(finding, "credits"))
    fun appearsOn(finding: Any) = titles(get(finding, "appearsOn"))
    @Suppress("UNCHECKED_CAST")
    fun creditIds(finding: Any) = (get(finding, "creditIds") as Map<String, Set<String>>).mapValues { it.value.toSet() }
    fun notes(finding: Any) = (get(finding, "notes") as List<*>).joinToString("; ")
    fun state(book: Any, id: Int) = call(book, "entry", "$id")?.let { get(it, "state").toString() }
}

// ---- Artists ----

private val toquel = apple(1449031762, """
TOQUEL | Ligo Parapano | 13 | 2015-07-22 | Hip-Hop/Rap | ℗ 2015 TOQUEL, Under exclusive license to Minos EMI SA / A Universal Music Group company
TOQUEL | Karolina - Single | 1 | 2018-01-14 | Hip-Hop/Rap | ℗ 2018 TOQUEL, Under Exclusive Dstribution To Minos EMI / A Universal Music Group Company
TOQUEL | G19 - Single | 1 | 2018-07-31 | R&B/Soul | ℗ 2018 Toquel
TOQUEL & Light | Stars - Single | 1 | 2019-05-04 | Hip-Hop/Rap | ℗ 2019 TOQUEL, Under exclusive license to Minos EMI SA / A Universal Music Group company
TOQUEL | Beverly Hills | 9 | 2022-05-27 | Hip-Hop/Rap | ℗ 2022 TOQUEL, Under Exclusive Dstribution To Minos EMI / A Universal Music Group Company
""")
private val toquelTwice = apple(1250981234, "Toquel & Dimension X | An Isouna Edo (feat. Andy Nicolas) - Single | 1 | 2016-04-19 | Pop | ℗ 2016 Cobalt Music - Helladisc S.A. (GR)")

private val snik = apple(486004586, """
SNIK & TAMTA | Senorita - Single | 1 | 2019-07-05 | Hip-Hop/Rap | ℗ 2019 SNIK / Minos EMI SA
SNIK | TOPBOY | 14 | 2020-05-22 | Hip-Hop/Rap | ℗ 2020 SNIK, Under Exclusive Disribution to Minos EMI SA / A Universal Music Company Group
SNIK | GANGSTA (feat. A.M SNiPER) - Single | 1 | 2018-10-17 | Hip-Hop/Rap | ℗ 2018 SNIK, Under exclusive license to Minos - EMI / A Universal Music Group company
SNIK | Kilo - Single | 1 | 2019-07-03 | Hip-Hop/Rap | ℗ 2019 SNIK, Under exclusive license to Minos EMI SA / A Universal Music Group
SNIK, Light & Mad Clip | Bosses - Single | 1 | 2020-07-31 | Hip-Hop/Rap | ℗ 2020 SNIK, Under Exclusive Disribution to Minos EMI SA / A Universal Music Company Group
SNIK | BIG MAN - Single | 1 | 2019-12-20 | Hip-Hop/Rap | ℗ 2019 SNIK, Under Exclusive License to Minos EMI SA / A Universal Music Group Company
SNIK, Guè & Noizy | Colpo Grosso (feat. Capo Plaza) - Single | 1 | 2019-10-18 | Hip-Hop/Rap | ℗ 2019 SNIK, Under exclusive license to Minos EMI SA / A Universal Music Group
SNIK, Trannos & FY | Lete Lete - Single | 1 | 2025-11-27 | Hip-Hop/Rap | ℗ 2025 SNIK, Under Exclusive Distribution To Minos EMI SA / A Universal Music Group Company
SNIK & Vlospa | Trafficante - Single | 1 | 2022-02-13 | Hip-Hop/Rap | ℗ 2022 SNIK, Under Exclusive Distribution to Minos EMI SA / A Universal Music Group Company
SNIK | Diamanti - Single | 1 | 2021-04-19 | Hip-Hop/Rap | ℗ 2021 SNIK, Under Exclusive Distribution To Minos EMI SA / A Universal Music Group Company
""")
private val snikDnb = apple(1459103044, """
Snik | Design - EP | 4 | 2012-05-03 | Electronic | ℗ Andrzej Litwinowicz
Snik | Alook Reborn - Single | 1 | 2024-11-14 | Electronic | ℗ 2024 SNIK
Snik | Ordinary Inspirations | 10 | 2019-04-10 | Downtempo | ℗ 2019 Absys Records
Snik & MC Fava | Run from You - Single | 1 | 2024-09-20 | Electronica | ℗ 2024 Absys Records
Snik & Hatti Vatti | Absence (Hatti Vatti Remix) - Single | 1 | 2022-06-07 | Electronic | ℗ 2022 Absys Records
""")
private val snikColdTear = apple(1895359585, """
SNIK | Amsterdam | 10 | 2026-04-20 | Electronic | ℗ 2026 Cold Tear Records
SNIK & MC Fava | Breathe - Single | 1 | 2026-05-18 | Electronic | ℗ 2026 Cold Tear Records
""")

private val rackGreek = apple(1552215699, """
RACK & Saske | NASA - Single | 1 | 2021-06-09 | Rap | ℗ 2021 Barcode Entertainment & OffBeat Records, under licensed distribution to Stay Independent
RACK & Oge | 9MM - Single | 1 | 2023-06-19 | Rap | ℗ 2023 Barcode Entertainment, under licensed distribution to Stay Independent
RACK | RACKATTACK 2 | 10 | 2022-07-14 | Rap | ℗ 2022 Barcode Entertainment, under licensed distribution to Stay Independent
RACK | UNIQUE - Single | 1 | 2022-11-23 | Rap | ℗ 2022 Barcode Entertainment, under licensed distribution to Stay Independent
RACK & DJ.Silence | Barcode - Single | 1 | 2020-07-08 | Hip-Hop/Rap | ℗ 2020 Def Jam Recordings Greece, Under Exclusive Distribution From Good Vybz Music
RACK | NAPOLI - Single | 1 | 2023-01-24 | Rap | ℗ 2023 Barcode Entertainment, under licensed distribution to Stay Independent
""")
private val rackAfro = apple(1554430981, """
rack | Reta - Single | 1 | 2026-02-13 | Hip-Hop/Rap | ℗ 2026 Rack
rack | Kāma Afropop - EP | 5 | 2024-12-05 | Afro-Pop | ℗ 2024 rack
rack | Ni Je - Single | 1 | 2026-05-04 | Hip-Hop/Rap | ℗ 2026 Ibwami
rack | Risk (feat. Chris MB) - Single | 1 | 2023-06-09 | Afrobeats | ℗ 2023 rack
rack | Ihiii ihii - Single | 1 | 2026-06-22 | Afro-fusion | ℗ 2026 Ibwami
rack & KDaGreat | Show Me Your Love (feat. Dj Katlous, Berry Music & Trippy Bleme) - Single | 1 | 2025-12-22 | Dance | ℗ 2025 Rack
rack | Vibe (feat. Berry music, Mow'kanzi, B-face & Dj zenobino) - Single | 1 | 2022-08-11 | Afro-Beat | ℗ 2022 Ibwami records
rack | Mukunzi - Single | 1 | 2025-06-08 | Dance | ℗ 2025 rack
rack | Pole (feat. Le F) - Single | 1 | 2021-12-08 | Afro-Pop | ℗ 2021 Ibwami Records
rack | Zung Za - Single | 1 | 2025-11-27 | Afro-fusion | ℗ 2025 Rack
rack | Isosi (feat. Rappy Boy & Trey Zo) - Single | 1 | 2023-03-07 | Hip-Hop/Rap | ℗ 2023 rack
""")
private val rackSpanish = apple(1745540415, """
RACK | CRISTAL | 14 | 2026-11-20 | Hip-Hop/Rap | ℗ 2026 RACKZTAR RECORDS
RACK & Aarfex | Blink - Single | 1 | 2025-07-11 | Hip-Hop/Rap | ℗ 2025 RACK RECORDS
RACK | Joyas - Single | 1 | 2025-02-28 | Hip-Hop/Rap | ℗ 2025 RACK RECORDS
""")
private val rackOnce = apple(1832354922, "Rack & Cheeba Cheeba Records | Walk Around - Single | 1 | 2025-08-31 | Hip-Hop/Rap | ℗ 2025 Cheeba Cheeba Records")

private val lp = apple(516169807, """
LP | Love Lines | 12 | 2023-09-29 | Alternative | ℗ 2023 Ukerazy Productions / BMG Rights Management (US) license
LP | Golden (Addal Remix) - Single | 1 | 2023-05-11 | Alternative | ℗ 2023 Ukerazy Productions / BMG Rights Management (US) license
LP | Heart Shaped Scar | 11 | 2001-07-24 | Rock | ℗ 2001 KOCH Records
""")
private val lpOther = apple(482538800, """
LP | Só pra Mim - Single | 1 | 2024-09-19 | Soul | ℗ 2024 Trappin LP
LP | Angel Dust - Single | 1 | 2019-07-04 | Hip-Hop/Rap | ℗ 2019 L.P
LP | Pink Blue & Green (feat. LV) - Single | 1 | 2025-09-30 | Hip-Hop/Rap | ℗ 2025 Trappin LP
""")

private val fy = apple(1445172211, """
FY | Mili - Single | 1 | 2022-07-29 | Hip-Hop/Rap | ℗ 2022 Capital Music by Yellowcake Music Group
FY | Me Ta Idia Matia - Single | 1 | 2020-02-02 | Hip-Hop/Rap | ℗ 2020 Capital Music by Yellowcake Music Group
FY | Fetos Ta Xristougenna - Single | 1 | 2025-12-19 | Hip-Hop/Rap | ℗ 2025 Panik Records
FY & Light | Patision - Single | 1 | 2023-03-24 | Hip-Hop/Rap | ℗ 2023 Capital Music by Yellowcake Music Group
1502480557:MC MN, FY & DJ FV | Viajar o Mundo - Single | 1 | 2026-08-06 | Baile Funk | ℗ 2026 DJM Musics / Só Mandelão Original
FY | Todo Amor | 10 | 2026-09-20 | Inspirational | ℗ 2026 Fy
FY | Deus Grande - Single | 1 | 2023-01-06 | Brazilian | ℗ 2023 Fy
1511094490:Thug Slime, FY & Tania Breazou | Mesa Sou - Single | 1 | 2023-06-26 | Hip-Hop/Rap | ℗ 2023 Capital Music by Yellowcake Music Group
""")

/** Another FY, not sold in Greece (assumed). */
private val fyChina = listOf(Apple(1700000001, "FY", "与蓉福 - Single", 1, "2024-05-01", "Mandopop", "℗ 2024 FY", stores = "us"))

private val sinBoy = apple(1029521262, """
Sin Boy | Ka Gu Ras - Single | 1 | 2018-05-01 | Hip-Hop/Rap | ℗ 2018 Sin Boy
Sin Boy | ZERO2HERO | 12 | 2020-05-01 | Hip-Hop/Rap | ℗ 2020 Sin Boy
Sin Boy | Superman - Single | 1 | 2025-05-01 | Hip-Hop/Rap | ℗ 2025 Sin Boy
Sin Boy | PRWIN - Single | 1 | 2025-06-01 | Hip-Hop/Rap | ℗ 2025 Sin Boy
Sin Boy | Hero2Villain | 11 | 2025-07-01 | Hip-Hop/Rap | ℗ 2025 Sin Boy
Sin Boy | Bloz - Single | 1 | 2025-08-01 | Hip-Hop/Rap | ℗ 2025 Sin Boy
""")
private val sinBoyOther = apple(1700000002, "Sin Boy | Namesake Song - Single | 1 | 2025-09-01 | Country | ℗ 2025 Nashville")

private val saske = apple(1364375344, """
Saske & Beyond | PADOU - Single | 1 | 2022-02-10 | Rap | ℗ 2022 OffBeat Records
Saske | Nixterino Kolimpi - Single | 1 | 2018-08-31 | Rap | ℗ 2018 OffBeat Records
Saske | Saskepticism Vol. 2 | 20 | 2022-04-21 | Rap | ℗ 2022 OffBeat Records
1610750542:Carrion GodBle${'$'}${'$'} & Saske | Ladies - Single | 1 | 2020-10-11 | Hip-Hop/Rap | ℗ 2020 Space Hammurabi
1620982549:Marcelus Airlinez, Saske & Reverie | Nonstop Flight - Single | 1 | 2025-04-03 | Hip-Hop/Rap | ℗ 2025 BUENOS HERMANOS
951807745:Alberdi, Saske & Kas Rules | Traición - Single | 1 | 2022-11-30 | Hip-Hop/Rap | ℗ 2022 ALBERDI
""")

private val lex = apple(1459892789, """
LEX | G.T.K. | 11 | 2024-11-22 | Hip-Hop/Rap | ℗ 2024 Lex, under licensed distribution to Stay Independent
LEX | Metro | 9 | 2022-05-12 | Hip-Hop/Rap | ℗ 2022 Lex, under licensed distribution to Stay Independent
LEX & Dof Twogee | MPASTARD0S | 10 | 2026-11-13 | Hip-Hop/Rap | ℗ 2026 Lex, under licensed distribution to Stay Independent
LEX & Kepler Is Free | Spasmeni Fleva - Single | 1 | 2025-10-24 | Hip-Hop/Rap | ℗ 2025 Veego Records
LEX | 2XXX | 9 | 2018-05-15 | Hip-Hop/Rap | ℗ 2018 Lex
LEX | Tapeinoi Kai Peinasmenoi | 14 | 2014-11-11 | Hip-Hop/Rap | ℗ 2014 Lex
LEX | Oxi Simera - Single | 1 | 2019-11-22 | Hip-Hop/Rap | ℗ 2019 Lex
1521885822:HGEMONA${'$'}, LEX & BTK 187 | EURO - Single | 1 | 2026-02-04 | Hip-Hop/Rap | ℗ 2026 HGEMONA${'$'}
""")
private val lexReps = apple(994263197, """
LEX | Empty Space - Single | 1 | 2026-04-03 | Dance | ℗ 2026 Alexis Reps
LEX | Routine - EP | 6 | 2025-10-03 | Dance | ℗ 2025 Alexis Reps
""")
private val lexDjb = apple(1805742269, """
LEX. | LEX WORLD | 10 | 2025-11-03 | Indian Pop | ℗ DJBRECORDS
LEX., Lingges & Dafrosty | NEEYAE. - Single | 1 | 2025-10-17 | Indian Pop | ℗ DJBRECORDS
""")

/** Some of the 29 artists on the third LEX profile, from the user's log. Dates, lengths and labels assumed. */
private val lexOthers = mapOf(
    1647398755L to Triple("LEX", "Alternative Rap", apple(1647398755, """
LEX | Survival Instinct | 12 | 2026-05-01 | Alternative Rap | ℗ 2026 MUDFACE Records
LEX | MUDFACE - Single | 1 | 2025-05-01 | Alternative Rap | ℗ 2025 MUDFACE Records
LEX | BULLY - Single | 1 | 2025-06-01 | Alternative Rap | ℗ 2025 MUDFACE Records
""")),
    1438473292L to Triple("LEX", "Hip-Hop/Rap", apple(1438473292, """
LEX | Logic 2 | 14 | 2024-05-01 | Hip-Hop/Rap | ℗ 2024 King Lex
LEX | King Of Everything | 11 | 2023-05-01 | Hip-Hop/Rap | ℗ 2023 King Lex
LEX | EURO - Single | 1 | 2026-02-01 | Hip-Hop/Rap | ℗ 2026 King Lex
""")),
    1456137643L to Triple("LEX", "Pop", apple(1456137643, """
LEX | Nocturno - Single | 1 | 2023-05-01 | Pop | ℗ 2023 Nocturno
LEX | DESVELO - Single | 1 | 2026-04-01 | Pop | ℗ 2026 Nocturno
""")),
)

private const val LEX = "1459892789"

/** Lengths as TIDAL and Apple give them. */
private fun World.withThirdLex() = World(artists + lexOthers, profiles + mapOf(
    4001608 to ("LEX" to lexOthers.values.flatMap { it.third }.map { it.onTidal() }))).apply {
    guests = mapOf(4001608 to listOf("Fyge" to 232, "Antigonidon" to 275, "Eftihismenes Imeres In C Minor" to 167, "Antigonidon (Remix)" to 350, "Somebody" to 200))
    guestsAtApple = mapOf(LEX.toLong() to listOf("Fyge (Reworks)" to 232, "Antigonidon" to 275, "Eftihismenes Imeres In C Minor" to 167, "CAPO DEI CAPI (feat. LEX)" to 276))
}

private val world = World(
    artists = mapOf(
        1449031762L to Triple("TOQUEL", "Hip-Hop/Rap", toquel), 1250981234L to Triple("Toquel", "Hip-Hop/Rap", toquelTwice),
        486004586L to Triple("SNIK", "Hip-Hop/Rap", snik), 1459103044L to Triple("Snik", "Electronic", snikDnb), 1895359585L to Triple("SNIK", "Electronic", snikColdTear),
        1552215699L to Triple("RACK", "Rap", rackGreek), 1554430981L to Triple("rack", "Afro-Beat", rackAfro), 1745540415L to Triple("RACK", "Hip-Hop/Rap", rackSpanish), 1832354922L to Triple("Rack", "Hip-Hop/Rap", rackOnce),
        516169807L to Triple("LP", "Alternative", lp), 482538800L to Triple("LP", "Hip-Hop/Rap", lpOther),
        1445172211L to Triple("FY", "Hip-Hop/Rap", fy), 1364375344L to Triple("Saske", "Rap", saske),
        1700000001L to Triple("FY", "Mandopop", fyChina), 1029521262L to Triple("Sin Boy", "Hip-Hop/Rap", sinBoy), 1700000002L to Triple("Sin Boy", "Country", sinBoyOther),
        1459892789L to Triple("LEX", "Hip-Hop/Rap", lex), 994263197L to Triple("LEX", "Dance", lexReps), 1805742269L to Triple("LEX.", "Indian Pop", lexDjb),
    ),
    profiles = mapOf(
        8860773 to ("Toquel" to toquel.map { it.onTidal() } + toquelTwice.map { it.onTidal() }),
        // "Highway" is on nobody's list at Apple. Its label is assumed.
        4330373 to ("SNIK" to snik.map { it.onTidal() } + snikColdTear.map { it.onTidal() } +
            snikDnb.filter { it.title.startsWith("Alook") || it.title.startsWith("Absence") }.map { it.onTidal() } +
            snikDnb.single { it.title.startsWith("Run") }.onTidal("Run From You (Original Mix)", label = "(C) 2024 SNIK") +
            unknown("Highway", 1, "2017-03-01", "(C) 2017 SNIK / Minos EMI SA")),
        4763543 to ("Rack" to (rackGreek + rackAfro.take(2) + rackOnce + rackSpanish.filter { it.title.startsWith("Blink") }).map { it.onTidal() }),
        // Not in the Greek store, so Apple knows neither barcode. Labels assumed.
        3549458 to ("LP" to (lp.filter { it.title != "Heart Shaped Scar" } + lpOther.filter { it.title != "Angel Dust - Single" }).map { it.onTidal() } +
            unknown("Long Goodbye", 1, "2023-08-04", "(C) 2023 Ukerazy Productions / BMG Rights Management (US)") +
            unknown("Dayglow", 1, "2023-09-08", "(C) 2023 Ukerazy Productions / BMG Rights Management (US)") +
            unknown("One Like You", 1, "2023-06-08", "(C) 2023 Ukerazy Productions / BMG Rights Management (US)") +
            unknown("Sauna", 1, "2024-02-02", "(C) 2024 Trap Brasil")),
        10707524 to ("LP" to lp.filter { it.title == "Heart Shaped Scar" }.map { it.onTidal() } + unknown("Something Else", 9, "2010-01-01", "(C) Nobody")),
        // The Chinese titles are the ones from the user's log. Dates and labels assumed.
        4617767 to ("Fy" to (fy.take(4) + fyChina).map { it.onTidal() } + unknown("泪囚禁", 1, "2023-01-01", "(C) 2023 FY") + unknown("CANADA", 1, "2021-01-01", "(C) 2021 FY")),
        7151461 to ("Sin Boy" to sinBoy.take(2).map { it.onTidal() } + unknown("Freestyle", 1, "2019-01-01", "(C) 2019 Sin Boy")),
        // Also a release Apple does not know, one by a namesake, a second upload and a second quality.
        43721852 to ("Sin Boy" to sinBoy.drop(2).map { it.onTidal() } + sinBoyOther.map { it.onTidal() } + unknown("Bitchota", 1, "2025-10-01", "(C) 2025 Sin Boy") + Tidal("Freestyle", 1, "2019-01-01", "(C) 2019 Sin Boy", "9000000000003") +
            sinBoy[1].onTidal().let { Tidal(it.title, it.tracks, it.date, it.label, "9000000000001") } +
            sinBoy[1].onTidal().let { Tidal(it.title, it.tracks, it.date, it.label, "9000000000002", "HI_RES_LOSSLESS") }),
        83065185 to ("FY" to fy.filter { it.title.startsWith("Viajar") || it.title.startsWith("Todo") || it.title.startsWith("Deus") || it.title.startsWith("Mesa") }.map { it.onTidal() }),
        6778596 to ("Saske" to saske.take(3).map { it.onTidal() }),
        70989556 to ("Saske" to saske.drop(3).map { it.onTidal() }),
        24728914 to ("LEX" to lex.drop(4).map { it.onTidal() }),
        84245778 to ("Lex" to (lex.take(4) + lexReps + lexDjb).map { it.onTidal() }),
    ),
)

private const val SINGER = 4511717L
private const val DRUMMER = 1119665958L

/** Two musicians called Jim White. Apple's lists of 31 Dec 2026, without the drummer's records as a guest. */
private val jimSinger = apple(SINGER, """
    Jim White | If Jesus Drove a Motor Home (Live) - Single | 1 | 2020-07-09 | Americana | ℗ 2020 Loose Music
    Jim White | Wrong - Eyed Jesus! | 11 | 1997-01-01 | Folk | ℗ 1997 Luaka Bop Records
    Jim White | Presents Music from Searching for the Wrong Eyed Jesus | 15 | 2005-01-01 | Soundtrack | ℗ 2007 Luaka Bop Records
    Jim White & Trey Blake | Precious Bane | 10 | 2025-01-31 | Americana | ℗ 2024 Fluff and Gravy Records under license from Jim White and Trey Blake, distributed via Missing Piece Group
    Jim White | Misfit's Jubilee | 10 | 2020-10-30 | Country | ℗ 2020 Loose Music under exclusive license from Jim White
    Jim White | Where It Hits You | 11 | 2013-01-31 | Rock | ℗ 2012 Loose Music
    Jim White | Waffles, Triangles & Jesus | 11 | 2017-11-10 | Americana | ℗ 2017 Loose Music, under exclusive license from Jim White
    Jim White | No Such Place | 13 | 2001-02-13 | Pop | ℗ 2001 The Copyright in this sound recording is owned by Luaka Bop, Inc
    Jim White | Sounds of the Americans | 16 | 2013-01-31 | Rock | ℗ 2011 Loose Music
    Jim White | Transnormal Skiperoo | 12 | 2007-01-01 | Folk | ℗ 2007 Luaka Bop Records
    Jim White | Mama Lucky | 10 | 2009-01-01 | Folk | ℗ 2009 Jim White & Tucker Martine
    Jim White | Smart Ass Reply - Single | 1 | 2020-10-02 | Country | ℗ 2020 Loose Music under exclusive license from Jim White
    Jim White | A Funny Little Cross to Bear - Live Ep | 7 | 2008-01-01 | Rock | ℗ 2009 Luaka Bop Records
    Jim White | Drill a Hole in That Substrate and Tell Me What You See (Deluxe Version) | 14 | 2004-05-04 | Rock | ℗ 2024 Luaka Bop
    Jim White, Michael North, Levi Stubbs (of the Four Tops) & JWE Group | JWE Music Collection, Vol. 1 - EP | 5 | 2021-07-20 | Pop | ℗ 2021 JWE Music Group
    Jim White | Drill a Hole in That Substrate and Tell Me What You See | 11 | 2004-01-01 | Alternative | ℗ 2006 Luaka Bop Records
""")
private val jimDrummer = apple(DRUMMER, """
    Jim White & Marisa Anderson | Swallowtail | 6 | 2024-05-10 | Folk | ℗ 2024 Thrill Jockey
    Jim White & Mary Margaret O'Hara | And the Angels Sing (Rising: Singles Club) - Single | 1 | 2022-06-09 | Alternative | ℗ 2022 Jim White and Mary Margaret O'Hara
    1733352714:Beings | There Is a Garden (feat. Zoh Amba, Steve Gunn, Shahzad Ismaily & Jim White) | 9 | 2024-06-07 | Rock | ℗ 2024 No Quarter Records
    20120309:Nina Nastasia & Jim White | You Follow Me | 10 | 2007-05-28 | Alternative | ℗ 2022 Temporary Residence Ltd.
    Jim White & Marisa Anderson | Bitterroot Valley Suite I: Water - Single | 1 | 2024-03-05 | Folk | ℗ 2024 Thrill Jockey
    110590009:Ed Kuepper & Jim White | After the Flood | 8 | 2025-03-21 | Rock | ℗ 2025 Ed Kuepper & Jim White
    Jim White | All Hits: Memories | 13 | 2024-03-29 | Classical | ℗ 2024 Drag City
    Jim White | Inner Day | 13 | 2025-10-24 | Alternative | ℗ 2025 Drag City
    Jim White & Marisa Anderson | The Quickening | 10 | 2020-05-15 | Alternative | ℗ 2020 Thrill Jockey Records
    110590009:Ed Kuepper & Jim White | The Crying Dance - Single | 1 | 2025-01-22 | Singer/Songwriter | ℗ 2025 12XU
    Jim White & Marisa Anderson | Peregrine - EP | 1 | 2024-04-23 | Folk | ℗ 2024 Thrill Jockey
""")

/** The profiles as the user's log shows them. What the drummer's page lacks beyond that is assumed. */
private fun jimWhite(): World {
    fun of(list: List<Apple>, vararg titles: String) = list.filter { a -> titles.any { a.title.startsWith(it) } }.also { check(it.size == titles.size) { "$titles" } }
    val strays = of(jimDrummer, "And the Angels", "The Crying", "After the")
    val nastasia = of(jimDrummer, "You Follow").single()
    return World(
        mapOf(SINGER to Triple("Jim White", "Alternative", jimSinger), DRUMMER to Triple("Jim White", "Alternative", jimDrummer)),
        mapOf(
            37727159 to ("Jim White" to (jimSinger - of(jimSinger, "JWE").toSet() + strays).map { it.onTidal() } +
                jimSinger.filter { it.tracks == 11 || it.tracks == 10 }.map { a -> a.onTidal().let { Tidal(it.title, it.tracks, it.date, it.label, it.upc + "0", "HI_RES_LOSSLESS") } }),
            // TIDAL counts a video as a track, so title and barcode agree and the length does not.
            37727212 to ("Jim White" to of(jimSinger, "JWE").map { a -> a.onTidal().let { Tidal(it.title, 6, it.date, it.label, it.upc) } } + of(jimSinger, "Precious").single().onTidal()),
            45456646 to ("Jim White" to (jimDrummer - strays.toSet() - nastasia - of(jimDrummer, "There Is").toSet()).map { it.onTidal() } +
                unknown("I Don't Do / Grand Central", 2, "2025-08-19", "(C) 2025 Drag City") + unknown("Names Make The Name", 1, "2025-09-23", "(C) 2025 Drag City")),
            3607652 to ("Jim White" to emptyList()),
            7001 to ("Nina Nastasia" to listOf(nastasia.onTidal(), unknown("Dogs", 14, "2004-06-01", "(C) 2004 Touch and Go"))),
            7002 to ("Jim White Trio" to listOf(unknown("After the Flood", 8, "1999-01-01", "(C) 1999 Somebody"))),
        ),
    ).apply { featured = mapOf("After the Flood" to (7003 to "Ed Kuepper"), "The Crying Dance" to (7003 to "Ed Kuepper")) }
}

private fun testJimWhite(f: Finder) {
    val w = jimWhite()
    val drummer = checkNotNull(f.runUnstored(w, 45456646))
    check(!f.mixed(drummer) && f.hidden(drummer).isEmpty() && f.complete(drummer))
    check(f.added(drummer) == setOf("And the Angels Sing (Rising: Singles Club)", "The Crying Dance", "After the Flood", "You Follow Me")) { "${f.added(drummer)} ${f.notes(drummer)}" }
    val singer = checkNotNull(f.runUnstored(w, 37727159))
    check(f.hidden(singer) == setOf("And the Angels Sing (Rising: Singles Club)", "The Crying Dance", "After the Flood") && f.added(singer).isEmpty()) { "${f.hidden(singer)} ${f.added(singer)} ${f.notes(singer)}" }
    check(f.groups(singer).keys == setOf("$SINGER", "$DRUMMER"))
    // Everything else on profiles of this name can be added by hand, and what is nobody's by that name cannot.
    fun leftOut(finding: Any) = f.titlesOf(f.get(finding, "releasesLeftOut"))
    check("JWE Music Collection, Vol. 1" in leftOut(singer) && "Inner Day" in leftOut(singer) && listOf("After the Flood", "Precious Bane").none { it in leftOut(singer) }) { "it is on the page already, switched off: ${leftOut(singer)}" }
    check("Precious Bane" in leftOut(drummer) && leftOut(drummer).none { it in f.added(drummer) || it == "Dogs" }) { "${leftOut(drummer)}" }
    check(f.get(drummer, "emptyProfiles") == setOf("3607652") && f.get(singer, "emptyProfiles") == setOf("3607652") && f.get(drummer, "related") == setOf("37727159"))
    check(f.get(checkNotNull(f.run(w, 3607652)), "empty") == true && f.get(singer, "empty") == false && f.call(drummer, "own") == 8 && f.call(singer, "own") == 22) { "${f.call(drummer, "own")} ${f.call(singer, "own")}" }
    check(w.calls.none { "Trio" in it || "/7002" in it }) { "another name is another artist" }

    // One of them is added by hand: at once, and after the next check as well.
    @Suppress("UNCHECKED_CAST")
    val jwe = (f.get(singer, "releasesLeftOut") as List<Map<String, Map<String, Any?>>>).single { it.getValue("data")["title"] == "JWE Music Collection, Vol. 1" }.getValue("data")["id"].toString()
    val choice = f.choice(setOf("$SINGER"), emptySet(), show = setOf(jwe))
    for (finding in listOf(singer.also { f.call(it, "choose", choice) }, f.run(w, 37727159, choice)!!)) {
        check("JWE Music Collection, Vol. 1" in f.titlesOf(f.get(f.call(finding, "resolve")!!, "albums"))) { "${f.notes(finding)}" }
    }

    // Taken back: it goes at once, and can be chosen again.
    val taken = f.run(w, 45456646, f.choice(setOf("$DRUMMER"), emptySet(), show = (f.get(drummer, "releasesLeftOut") as List<*>).map { f.call(it!!, "get", "data").let { d -> (d as Map<*, *>) } }.filter { it["title"] == "Precious Bane" }.map { it["id"].toString() }.toSet()))!!
    check("Precious Bane" in f.titlesOf(f.get(f.call(taken, "resolve")!!, "albums")) && f.added(taken).containsAll(listOf("After the Flood", "Precious Bane"))) { "with its popular songs: ${f.added(taken)}" }
    f.call(taken, "choose", f.choice(setOf("$DRUMMER"), emptySet()))
    check("Precious Bane" !in f.titlesOf(f.get(f.call(taken, "resolve")!!, "albums")) && "Precious Bane" in leftOut(taken) && "After the Flood" in f.added(taken))

    // The whole way: a search before anything is known, both pages, and the search afterwards.
    val dir = Files.createTempDirectory("jim").toFile()
    try {
        val book = f.book(dir)
        val none = emptyList<String>()
        val names = linkedMapOf("3607652" to "Jim White", "37727212" to "Jim White", "37727159" to "Jim White", "7002" to "Jim White Trio", "45456646" to "Jim White")
        fun duplicates(b: Any = book, listed: Map<String, String> = names) = f.call(b, "duplicates", listed, none)
        fun items(vararg ids: String) = ids.joinToString(",") { """{"id":$it,"name":"${names[it]}"}""" }
        val address = "https://api.tidal.com/v2/search/?query=jim%20wh&types=ARTISTS"
        val answer = """{"artists":{"items":[${items(*names.keys.toTypedArray())}]},"topHits":[{"type":"ARTISTS","value":${items("37727159")}},{"type":"TRACKS","value":{"id":1,"name":"Jim White"}}]}"""
        val same = f.static("ArtistSearch", "sameNames", address, answer) as Map<*, *>
        check(same == mapOf("jimwhite" to listOf("3607652", "37727212", "37727159", "45456646"))) { "$same" }
        check((f.static("ArtistSearch", "sameNames", address.replace("jim%20wh", "blue"), answer) as Map<*, *>).isEmpty() && f.static("ArtistSearch", "sameNames", "https://api.tidal.com/v2/search/?types=ARTISTS", answer) == same)
        for ((typed, wanted) in listOf("ji" to false, "jim" to true, "Jim+White+inner+day" to true, "jimmy" to false, "%zz" to true)) check((f.static("ArtistSearch", "sameNames", address.replace("jim%20wh", typed), answer) as Map<*, *>).isNotEmpty() == wanted) { typed }
        check(duplicates() == emptyMap<String, String>())
        val quick = jimWhite()
        val profiles = same["jimwhite"] as List<*>
        check(profiles.all { f.call(book, "isWorthAGlance", it, NOW) == true })
        f.call(book, "putGlances", f.glance(quick, profiles, "jimwhite"), NOW)
        check(quick.calls.size == 5 && quick.calls.count { "itunes" in it } == 1) { "one call for each, and one to Apple: ${quick.calls}" }
        val two = mapOf("3607652" to "37727159", "37727212" to "37727159")
        check(f.call(book, "duplicates", names, listOf("37727212", "3607652")) == mapOf("37727159" to "37727212")) { "followed ones stay" }
        for (b in listOf(book, f.book(dir))) check(duplicates(b) == two && profiles.none { f.call(b, "isWorthAGlance", it, NOW) == true }) { "the two of them, and the trio: ${duplicates(b)}" }
        check(f.call(book, "isWorthAGlance", "37727159", NOW + 60 * DAY) == true)
        check(duplicates(listed = names.filterKeys { it == "3607652" || it == "7002" }) == emptyMap<String, String>()) { "an empty one stays if there is no other" }

        // Older versions did not write down that a profile is empty.
        val early = f.book(File(dir, "early"))
        f.call(early, "put", f.run(jimWhite(), 3607652))
        check(f.call(early, "isWorthAGlance", "3607652", NOW) == false)
        File(dir, "early/index.json").let { it.writeText(it.readText().replace("\"empty\":true", "\"empty\":false").replace(Regex("\"at\":[0-9]+"), "\"at\":0")) }
        val older = f.book(File(dir, "early"))
        check(f.call(older, "isWorthAGlance", "3607652", NOW) == true)
        f.call(older, "putGlances", f.glance(jimWhite(), listOf("3607652"), "jimwhite"), NOW)
        check(duplicates(older) == mapOf("3607652" to "37727212") && f.call(older, "isWorthAGlance", "3607652", NOW) == false) { "${duplicates(older)}" }
        // Songs alone are something, but do not say whose they are. No need to look again each time.
        check(f.seen(f.glance(jimWhite().apply { onlySongs = setOf(37727212) }, listOf("37727212", "3607652"), "jimwhite")) == mapOf("37727212" to ("" to 1), "3607652" to ("" to 0)))

        // The pages are opened one after the other.
        val open = jimWhite()
        fun check(id: Int) = f.call(book, "put", checkNotNull(f.run(open.apply { namesakes = { name -> f.call(book, "namesakes", "$id", name, none) as List<Any?> } }, id, f.call(book, "entry", "$id")?.let { f.get(it, "choice") })))
        for (id in listOf(37727212, 37727159, 45456646, 3607652)) check(id)
        while ((f.call(book, "toCheckAgain") as List<*>).isNotEmpty()) (f.call(book, "toCheckAgain") as List<*>).forEach { check((it as String).toInt()) }
        fun home(id: Int) = f.call(book, "homeOf", "$id", none)
        check(home(37727212) == "37727159" && home(37727159) == "37727159" && home(45456646) == "45456646" && home(3607652) == "3607652") { "the page with 22 records, not the one with one: ${home(37727159)}" }
        check(duplicates() == two && profiles.none { f.call(book, "isWorthAGlance", it, NOW) == true })
        val page = f.titlesOf(f.get(f.call(book, "page", "45456646")!!, "albums"))
        check(page.containsAll(listOf("Inner Day", "After the Flood", "The Crying Dance", "You Follow Me", "Swallowtail")) && page.none { it in listOf("Precious Bane", "JWE Music Collection, Vol. 1", "Dogs") }) { "$page" }
        val other = f.titlesOf(f.get(f.call(book, "page", "37727159")!!, "albums"))
        check("Precious Bane" in other && "After the Flood" !in other && "Inner Day" !in other) { "$other" }

        // Whoever is followed comes first, whatever TIDAL files where.
        check(f.call(book, "homeOf", "37727159", listOf("37727212")) == "37727212")

        // The user adds something to the drummer by hand. The singer's page has three of the drummer's records, and
        // it was handed over to the drummer for that. Every record of the singer's was gone.
        val hand = f.book(File(dir, "hand"))
        fun again(id: Int) = f.call(hand, "put", checkNotNull(f.run(open.apply { namesakes = { name -> f.call(hand, "namesakes", "$id", name, none) as List<Any?> } }, id, f.call(hand, "entry", "$id")?.let { f.get(it, "choice") })))
        fun rest() { while (true) (f.call(hand, "toCheckAgain") as List<*>).ifEmpty { return }.forEach { again((it as String).toInt()) } }
        for (id in listOf(37727212, 37727159, 45456646, 3607652)) again(id)
        rest()
        check(f.call(hand, "choose", "45456646", setOf("$DRUMMER"), setOf("1"), emptySet<String>(), emptySet<String>(), emptySet<String>()) == true)
        f.call(hand, "recheckAll")
        rest()
        val singers = f.titlesOf(f.get(f.call(hand, "page", "37727159")!!, "albums"))
        check(singers == other) { "$singers" }
        for ((id, of) in listOf("37727212" to "37727159", "37727159" to "37727159", "45456646" to "45456646")) check(f.call(hand, "homeOf", id, none) == of) { "still two artists: $id" }

        // Results of the version before do not say how many records are the artist's.
        val index = File(dir, "index.json")
        index.writeText(index.readText().replace(Regex("\"own\":[0-9]+,"), "").replace(Regex("\"method\":[0-9]+"), "\"method\":7"))
        val updated = f.book(dir)
        check(f.call(updated, "homeOf", "37727212", none) == "37727159" && f.get(f.call(updated, "entry", "37727159")!!, "own") == 22) { "${f.call(updated, "homeOf", "37727212", none)}" }
        f.call(updated, "clear", false)
        check(duplicates(updated) == emptyMap<String, String>())
    } finally {
        dir.deleteRecursively()
    }

    // TIDAL lists the same record on several profiles: it is offered once, and not at all if it is on the page.
    val elsewhere = unknown("Elsewhere", 3, "2001-01-01", "(C) 2001 Nobody")
    val shared = jimWhite().let { World(it.artists, it.profiles + mapOf(6 to ("Jim White" to listOf(elsewhere, it.profiles.getValue(45456646).second.single { t -> t.title.startsWith("Names") })), 8 to ("Jim White" to listOf(elsewhere)))) }
    val offered = (f.get(checkNotNull(f.run(shared, 45456646)), "releasesLeftOut") as List<*>).map { (f.call(it!!, "get", "data") as Map<*, *>)["title"] }
    check(offered.count { it == "Elsewhere" } == 1 && offered.none { "$it".startsWith("Names") }) { "$offered" }

    // Results of the version before know nothing of this list.
    val stored = f.call(drummer, "toJson") as String
    val before = stored.replace("\"releasesLeftOut\":", "\"x\":")
    check(before != stored && f.added(f.static("ArtistFinding", "fromJson", before)!!) == f.added(drummer))

    // Who is named first on joint records says nothing about the profile.
    val joint = jimWhite().let { World(it.artists, it.profiles + (5 to ("Jim White" to jimDrummer.filter { a -> a.title.startsWith("After") || a.title.startsWith("The Crying") || a.title == "Inner Day" }.map { a -> a.onTidal() }))) }
    check(f.seen(f.glance(joint, listOf("5"), "Jim White")) == mapOf("5" to ("$DRUMMER" to 3)))

    // Nothing is certain without Apple, except that there is nothing. And mixed pages are nobody's.
    val offline = jimWhite().apply { appleCallsLeft = 0 }
    check(f.seen(f.glance(offline, listOf("3607652", "37727159"), "Jim White")) == mapOf("3607652" to ("" to 0)))
    check(f.seen(f.glance(world.withThirdLex(), listOf("4001608", "24728914"), "LEX")).let { it.getValue("4001608").first == "" && it.getValue("24728914").first == LEX })

    // TIDAL cannot search for artists: the joint albums are still found one by one.
    val slow = jimWhite().apply { artistSearchDown = true }
    checkNotNull(f.runUnstored(slow, 45456646)).let { check(setOf("After the Flood", "You Follow Me").all { t -> t in f.added(it) } && f.complete(it)) { "${f.added(it)} ${f.notes(it)}" } }
}

internal fun verifyFinder(classesDir: File) {
    val f = Finder(classesDir)
    fun expect(what: String, got: Any?, want: Any?) = check(got == want) { "$what: got $got, want $want" }
    fun outcome(id: Int, hidden: Set<String>, added: Set<String> = emptySet()): Any {
        world.calls.clear()
        world.prepared.clear()
        val finding = checkNotNull(f.run(world, id))
        expect("$id mixed", f.mixed(finding), false)
        expect("$id hidden", f.hidden(finding), hidden)
        expect("$id added", f.added(finding), added)
        check(f.complete(finding))
        return finding
    }
    val tests = listOf<Pair<String, () -> Unit>>(
        "Jim White: two artists, joint albums, three more profiles" to { testJimWhite(f) },
        "Toquel: listed twice at Apple, keep everything" to { outcome(8860773, emptySet()) },
        "SNIK: two electronic acts out, unknown single stays" to {
            val finding = outcome(4330373, setOf("Amsterdam", "Breathe", "Alook Reborn", "Absence (Hatti Vatti Remix)", "Run From You (Original Mix)"))
            expect("songs", f.songs(finding), snik.map { it.onTidal().title }.toSet() + "Highway" + "Guest on 4330373")
            check("Run From You (Original Mix)" in f.groups(finding).getValue("1459103044").second) { "the barcode settles it, although the titles differ" }
        },
        "Rack: afro and Spanish namesakes out, doubtful single stays" to { outcome(4763543, setOf("Reta", "Kāma Afropop", "Blink")) },
        "LP: absent from the store is no proof, a foreign label is" to {
            outcome(3549458, setOf("Só pra Mim", "Pink Blue & Green (feat. LV)", "Sauna"), setOf("Heart Shaped Scar"))
        },
        "FY and Saske: Apple's own mix-ups are not copied" to { outcome(4617767, setOf("与蓉福", "泪囚禁"), setOf("Mesa Sou")); outcome(6778596, emptySet()) },
        "FY: proven in another country's store, or never used that writing" to {
            val groups = f.groups(checkNotNull(f.run(world, 4617767)))
            expect("other store", groups["1700000001"], false to setOf("与蓉福"))
            expect("writing", groups["!"], false to setOf("泪囚禁"))
            expect("no evidence", groups["?"], true to setOf("CANADA"))
            check(world.calls.any { "upc=" in it && it.endsWith("us") })
        },
        "Sin Boy: a second profile that is clearly his comes along as a whole" to {
            val finding = checkNotNull(f.run(world, 7151461))
            expect("added", f.added(finding), setOf("Superman", "PRWIN", "Hero2Villain", "Bloz", "Bitchota", "ZERO2HERO"))
            @Suppress("UNCHECKED_CAST")
            val zero = (f.get(finding, "added") as List<Map<String, Map<String, Any?>>>).filter { it.getValue("data")["title"] == "ZERO2HERO" }
            expect("only the other quality, not the second upload", zero.map { it.getValue("data")["audioQuality"] }, listOf("HI_RES_LOSSLESS"))
        },
        "nothing is added without a barcode, date or label to back it" to {
            // Same title, length and year on another profile, but Apple says the barcode is somebody else's.
            val other = Apple(77, "LEX", "Metro", 9, "2022-01-01", "Hip-Hop/Rap", "℗ 2022 X")
            val w = World(world.artists + (77L to Triple("LEX", "Hip-Hop/Rap", listOf(other))),
                world.profiles - 84245778 + (55 to ("Lex" to listOf(other.onTidal()))) + (56 to ("Lex" to listOf(unknown("G.T.K.", 11, "2024-01-01", "(C) Nobody")))))
            expect("added", f.added(checkNotNull(f.run(w, 24728914))), emptySet<String>())
        },
        "LEX: main profile gets its four missing releases" to {
            val finding = outcome(24728914, emptySet(), setOf("G.T.K.", "Metro", "MPASTARD0S", "Spasmeni Fleva"))
            check("Metro" in f.songs(finding) && "LEX WORLD" !in f.songs(finding))
            check("Guest on 24728914" in f.songs(finding) && "Guest on 84245778" !in f.songs(finding)) { "guest songs on a shared profile may be anybody's" }
            check(world.calls.size <= 15) { world.calls.joinToString("\n") }
            val wasted = world.prepared - world.calls.toSet()
            check(wasted.size <= 1 && wasted.all { "search" in it }) { "loaded in advance for nothing: $wasted" }
        },
        "shared profile: asks, then shows and completes the chosen artist" to {
            val open = checkNotNull(f.run(world, 84245778))
            expect("mixed", f.mixed(open), true)
            expect("nothing hidden before the choice", f.hidden(open), emptySet<String>())
            expect("groups", f.groups(open).keys, setOf("1459892789", "994263197", "1805742269"))
            val chosen = checkNotNull(f.run(world, 84245778, setOf("1459892789")))
            expect("hidden", f.hidden(chosen), setOf("Empty Space", "Routine", "LEX WORLD", "NEEYAE."))
            expect("added", f.added(chosen), setOf("2XXX", "Tapeinoi Kai Peinasmenoi", "Oxi Simera", "EURO"))
            check("Metro" in f.songs(chosen) && "2XXX" in f.songs(chosen) && f.songs(chosen).none { it.startsWith("Guest") || it == "LEX WORLD" }) { "${f.songs(chosen)}" }
            val both = checkNotNull(f.run(world, 84245778, setOf("994263197", "1805742269")))
            expect("several can be chosen", f.hidden(both), setOf("G.T.K.", "Metro", "MPASTARD0S", "Spasmeni Fleva"))
        },
        "mixed page: the user's own library answers the question" to {
            fun withSaved(albums: Set<String>, tracks: Set<String>) = checkNotNull(f.run(World(world.artists, world.profiles).apply { saved = albums to tracks }, 84245778))
            val gtk = lex.first().onTidal().id.toString()
            val theirs = lexDjb.first().onTidal().id.toString()
            for (finding in listOf(withSaved(setOf(gtk, "1"), emptySet()), withSaved(emptySet(), setOf(gtk + "1")))) {
                expect("hidden", f.hidden(finding), setOf("Empty Space", "Routine", "LEX WORLD", "NEEYAE."))
                expect("added", f.added(finding), setOf("2XXX", "Tapeinoi Kai Peinasmenoi", "Oxi Simera", "EURO"))
                expect("from library", f.get(finding, "fromLibrary"), true)
            }
            for (finding in listOf(withSaved(setOf(gtk, theirs), emptySet()), withSaved(setOf("1"), setOf("2")))) {
                expect("still a question", f.get(finding, "fromLibrary"), false)
                expect("nothing hidden", f.hidden(finding), emptySet<String>())
            }
        },
        "nobody whose music was saved is hidden without asking" to {
            fun snikWith(vararg titles: String): Any {
                val saved = world.profiles.getValue(4330373).second.filter { it.title in titles }.map { it.id.toString() }.toSet()
                return checkNotNull(f.run(World(world.artists, world.profiles).apply { this.saved = saved to emptySet() }, 4330373))
            }
            val strays = setOf("Amsterdam", "Breathe", "Alook Reborn", "Absence (Hatti Vatti Remix)", "Run From You (Original Mix)")
            expect("his own", f.hidden(snikWith("TOPBOY")), strays)
            snikWith("TOPBOY", "Amsterdam").let { expect("both", f.mixed(it) to f.hidden(it), true to emptySet<String>()) }
            check("TOPBOY" in f.hidden(snikWith("Amsterdam"))) { "only the electronic SNIK is in the library" }
        },
        "a real second artist is not just a stray" to {
            // Twelve by one LEX, four by the other: three quarters is not enough to hide the rest.
            val reps = (1..12).map { Apple(994263197, "LEX", "Dance $it", 1, "2025-01-01", "Dance", "℗ 2025 Alexis Reps") }
            val w = World(world.artists + (994263197L to Triple("LEX", "Dance", reps)), world.profiles + (84245778 to ("Lex" to (lex.take(4) + reps).map { it.onTidal() })))
            val finding = checkNotNull(f.run(w, 84245778))
            expect("asks", f.mixed(finding) to f.hidden(finding), true to emptySet<String>())
        },
        "a choice holds, and artists that turn up later are judged normally" to {
            val kept = f.choice(setOf("486004586", "1895359585"), setOf("?"))
            val finding = checkNotNull(f.run(world, 4330373, kept))
            expect("hidden", f.hidden(finding), setOf("Alook Reborn", "Absence (Hatti Vatti Remix)", "Run From You (Original Mix)"))
            val song = "An Isouna Edo (feat. Andy Nicolas)"
            expect("not there when choosing", f.hidden(checkNotNull(f.run(world, 8860773, f.choice(setOf("1449031762"), setOf("5"))))), emptySet<String>())
            expect("turned off", f.hidden(checkNotNull(f.run(world, 8860773, f.choice(setOf("1449031762"), setOf("1250981234"))))), setOf(song))
        },
        "complete lists unreadable: uses the page and tries again soon" to {
            val finding = checkNotNull(f.run(World(world.artists, world.profiles).apply { viewAllBroken = true }, 4330373))
            check(!f.complete(finding) && f.hidden(finding).isNotEmpty())
        },
        "library" to { testLibrary(f) },
        "third LEX profile: shows the artist from the user's other profiles" to {
            val w = world.withThirdLex()
            val alone = checkNotNull(f.run(w, 4001608))
            check(f.mixed(alone) && f.hidden(alone).isEmpty() && LEX !in f.groups(alone)) { "on its own it can only ask" }

            w.namesakes = { listOf(f.namesake(24728914, setOf(LEX), true), f.namesake(84245778, setOf(LEX), false)) }
            val finding = checkNotNull(f.run(w, 4001608))
            check(f.get(finding, "fromLibrary") == true && f.complete(finding))
            expect("all others hidden", f.hidden(finding).size, 8)
            expect("his music from both profiles", f.added(finding).size, lex.size)
            check("EURO" in f.added(finding)) { "although somebody else here has a song of that title" }
            val songs = f.songs(finding)
            check(songs.containsAll(listOf("Fyge", "Antigonidon", "Eftihismenes Imeres In C Minor"))) { "guest songs stay: $songs" }
            check("Somebody" !in songs && "Antigonidon (Remix)" !in songs && "Logic 2" !in songs) { "but only his: $songs" }
        },
        "third LEX profile: offers him if it is not certain, and a choice works" to {
            val w = world.withThirdLex()
            w.namesakes = { listOf(f.namesake(24728914, setOf(LEX), false)) }
            val finding = checkNotNull(f.run(w, 4001608))
            check(f.mixed(finding) && f.get(finding, "fromLibrary") == false && f.added(finding).isEmpty())
            val first = (f.get(finding, "groups") as List<*>).first()!!
            check(f.get(first, "key") == LEX && f.get(first, "elsewhere") == true && f.get(first, "shown") == false && (f.get(first, "examples") as List<*>).isNotEmpty())
            val chosen = checkNotNull(f.run(w, 4001608, f.choice(setOf(LEX), setOf("1647398755"))))
            check(f.added(chosen).size == lex.size && f.hidden(chosen).size == 8) { "${f.added(chosen)}" }
            val other = checkNotNull(f.run(w, 4001608, f.choice(setOf("1438473292"), setOf(LEX, "1647398755", "1456137643"))))
            check(f.added(other).isEmpty() && "Logic 2" !in f.hidden(other) && "BULLY" in f.hidden(other)) { "somebody else can be meant" }
            // Two artists the user knows: no guessing.
            w.namesakes = { listOf(f.namesake(24728914, setOf(LEX), true), f.namesake(5, setOf("1456137643"), true)) }
            check(f.get(checkNotNull(f.run(w, 4001608)), "fromLibrary") == false)
        },
        "a clear profile is not turned into somebody else, but completed" to {
            val w = World(world.artists, world.profiles).apply { namesakes = { listOf(f.namesake(5, setOf("999"), true)) } }
            check(f.get(checkNotNull(f.run(w, 8860773)), "fromLibrary") == false)
            w.guests = mapOf(84245778 to listOf("Fyge" to 232, "Somebody" to 200))
            w.guestsAtApple = mapOf(LEX.toLong() to listOf("Fyge (Reworks)" to 232))
            w.namesakes = { listOf(f.namesake(84245778, setOf(LEX), true)) }
            val finding = checkNotNull(f.run(w, 24728914))
            check(f.added(finding).size == 4 && "Fyge" in f.songs(finding) && "Somebody" !in f.songs(finding))
            check(w.calls.none { "types=ALBUMS" in it || "types=TRACKS" in it }) { "a known profile needs no search for single releases" }
        },
        "names in Greek and in Latin letters" to {
            fun same(a: String, b: String) = check(f.call(f.name(a), "is", b) == true && f.call(f.name(b), "is", a) == true) { "$a = $b" }
            same("Vasilis Papakonstantinou", "Βασίλης Παπακωνσταντίνου"); same("I Balades Tou Vasili", "Οι Μπαλάντες Του Βασίλη"); same("Fovame", "Φοβάμαι"); same("Sfedona", "Σφεντόνα")
            same("Haris Alexiou", "Χάρις Αλεξίου"); same("Giannis Aggelakas", "Γιάννης Αγγελάκας"); same("Hronia Polla", "Χρόνια Πολλά"); same("LEX", "lex")
            for ((a, b) in listOf("Max" to "Mah", "Boy" to "Voi", "Lex" to "Λεχού", "Rack" to "Rak")) check(f.call(f.name(a), "is", b) == false) { "$a is not $b" }
            check(f.call(f.name("Lex"), "isCredited", "LEX & Dof Twogee") == true && f.call(f.name("Lex"), "isCredited", "Dof Twogee & LEX") == false)
            for ((credit, wanted) in listOf("Dof Twogee & LEX" to true, "HGEMONA${'$'}, LEX & BTK 187" to true, "Lex" to true, "X feat. LEX" to true, "Lex Luger & X" to false, "Alexa and Bob" to false, "Beings" to false)) check(f.call(f.name("Lex"), "isPartOf", credit) == wanted) { credit }
            check(f.call(f.name("Jim White"), "othersIn", "Ed Kuepper & Jim White") == setOf("edkuepper") && f.call(f.name("Florence and the Machine"), "othersIn", "Florence and the Machine") == emptySet<String>())
        },
        "single releases by hand" to {
            fun ids(vararg titles: String) = world.profiles.getValue(4330373).second.filter { it.title in titles }.map { "${it.id}" }.toSet().also { check(it.size == titles.size) }
            val choice = f.choice(setOf("486004586", "?"), setOf("1895359585", "1459103044"), ids("Alook Reborn"), ids("Highway"))
            val finding = checkNotNull(f.run(world, 4330373, choice))
            val hidden = f.hiddenOnPage(finding)
            check("Highway" in hidden && "Alook Reborn" !in hidden && "Absence (Hatti Vatti Remix)" in hidden) { "$hidden" }
            check("Highway" !in f.songs(finding) && "Alook Reborn" in f.songs(finding))
        },
        "search: every artist once" to { testSearch(f) },
        "very long page: ends, and is not repeated every hour" to {
            val long = World(world.artists, mapOf(3 to ("SNIK" to snik.map { it.onTidal() } + (1..150).map { unknown("Remix $it", 1, "2020-01-01", "(C) $it Remixes") })))
            val finding = checkNotNull(f.run(long, 3))
            expect("hidden", f.hidden(finding), emptySet<String>())
            check(f.complete(finding) && long.calls.count { "itunes" in it } <= 9) { "${long.calls.count { "itunes" in it }} calls" }
        },
        "few calls to Apple, because they are limited" to {
            fun calls(id: Int, most: Int): Pair<Int, Set<String>> {
                val w = World(world.artists, world.profiles).apply { mostBarcodes = most }
                val hidden = f.hidden(checkNotNull(f.run(w, id)))
                return w.calls.count { "itunes" in it } to hidden
            }
            for (id in listOf(8860773, 4330373, 3549458, 6778596, 7151461)) {
                val (normal, hidden) = calls(id, 25)
                check(normal <= 7) { "$id: $normal calls" }
                // Should Apple ever refuse long lists, the result stays the same.
                val (short, hiddenThen) = calls(id, 10)
                expect("$id with short lists", hiddenThen, hidden)
                check(short in normal..normal + 6) { "$id: $short calls with short lists, $normal without" }
            }
            // A star's page: Apple writes most titles differently, so only barcodes help.
            val star = (1..100).map { Apple(77, "Star", "Song number $it", if (it % 2 == 0) 9 else 1, "2020-01-%02d".format(it % 28 + 1), "Dance", "\u2117 $it Records") }
            val stray = Apple(78, "Star", "Someone else", 1, "2021-05-05", "Jazz", "\u2117 Jazz")
            val page = star.mapIndexed { i, a -> a.onTidal(if (i % 5 < 3) "Remixed ${i}x" else a.title) } + stray.onTidal()
            for (most in listOf(25, 10)) {
                val w = World(mapOf(77L to Triple("Star", "Dance", star), 78L to Triple("Star", "Jazz", listOf(stray))), mapOf(4 to ("Star" to page))).apply { mostBarcodes = most }
                expect("stray found", f.hidden(checkNotNull(f.run(w, 4))), setOf("Someone else"))
                val n = w.calls.count { "itunes" in it }
                check(n <= (if (most == 25) 8 else 13)) { "$n calls for 100 releases with $most barcodes each" }
            }
        },
        "long lists: TIDAL sends 50 at a time" to {
            val many = (1..130).map { Apple(77, "Many", "Song number $it", 1, "2020-01-01", "Dance", "\u2117 Many Records") }
            val stray = Apple(78, "Many", "Someone else", 1, "2021-05-05", "Jazz", "\u2117 Jazz")
            val w = World(mapOf(77L to Triple("Many", "Dance", many), 78L to Triple("Many", "Jazz", listOf(stray))), mapOf(4 to ("Many" to (many + stray).map { it.onTidal() })))
            val finding = checkNotNull(f.run(w, 4))
            expect("read to the end", f.hidden(finding), setOf("Someone else"))
            expect("parts", w.calls.count { "SINGLES/view-all" in it }, 3)
            // A server that does not know "offset" must not be asked for ever.
            val stuck = World(w.artists, mapOf(4 to ("Many" to many.take(50).map { it.onTidal() }))).apply { ignoresOffset = true }
            check(f.complete(checkNotNull(f.run(stuck, 4))) && stuck.calls.count { "SINGLES/view-all" in it } == 2)
        },
        "more releases than can be asked for" to {
            val strays = (1..3).map { Apple(78, "Many", "Someone else $it", 1, "2021-05-05", "Jazz", "\u2117 Jazz") }
            val mine = (1..200).map { Apple(77, "Many", "Song number $it", 1, "2020-01-01", "Dance", "\u2117 Many Records") }
            val unheard = (1..200).map { unknown("Unheard $it", 1, "2022-02-02", "(C) $it Tapes") }
            val artists = mapOf(77L to Triple("Many", "Dance", mine), 78L to Triple("Many", "Jazz", strays))
            val clear = checkNotNull(f.run(World(artists, mapOf(4 to ("Many" to (mine + strays).map { it.onTidal() } + unheard))), 4))
            check(f.groups(clear).getValue("77").second.count { "Unheard" in it } in 60..140) { "the owner of a page gets the benefit of the doubt" }
            val shared = checkNotNull(f.run(World(artists, mapOf(4 to ("Many" to (mine.take(5) + strays).map { it.onTidal() } + unheard))), 4))
            check(f.mixed(shared) && f.groups(shared).getValue("77").second.none { "Unheard" in it }) { "but nobody does on a mixed one" }
        },
        "two artists of a name on one label" to {
            val mine = (1..40).map { Apple(77, "Twin", "Song number $it", 1, "2020-01-01", "Dance", "\u2117 Same Records") }
            val twin = listOf(Apple(78, "Twin", "Another one", 1, "2021-05-05", "Jazz", "\u2117 Jazz"), Apple(78, "Twin", "Last one", 1, "2021-06-06", "Jazz", "\u2117 Same Records"), Apple(78, "Twin", "More", 1, "2021-07-07", "Jazz", "\u2117 Jazz"))
            val page = mine.map { it.onTidal() } + twin[0].onTidal() + twin[1].onTidal("Written differently")
            val w = World(mapOf(77L to Triple("Twin", "Dance", mine), 78L to Triple("Twin", "Jazz", twin)), mapOf(4 to ("Twin" to page)))
            check(f.groups(checkNotNull(f.run(w, 4))).getValue("78").second == setOf("Another one", "Written differently")) { "the barcode decides, not the label" }
        },
        "mixed profile: only what is known to be the artist's" to {
            val w = world.withThirdLex()
            w.namesakes = { listOf(f.namesake(24728914, setOf(LEX), true)) }
            val correction = f.call(checkNotNull(f.run(w, 4001608)), "resolve")!!
            check(f.get(correction, "strict") == true)
            fun view(module: String, first: Boolean, vararg extra: Tidal): String {
                val rows = (w.profiles.getValue(4001608).second + extra).joinToString(",") { w.release(4001608, it) }
                return f.rewriteRow("""{"title":"x","subtitle":null,"itemLayout":"x","filters":[],"items":[$rows],"description":null}""", module, first, correction)
            }
            // Released or listed since the last check, so nobody has looked at it yet.
            val unknown = unknown("San Junipero", 1, "2026-06-01", "(C) 2026 Somebody")
            for (module in listOf("ARTIST_POPULAR_RELEASES", "ARTIST_TOP_SINGLES", "ARTIST_ALBUMS")) {
                val first = view(module, true, unknown)
                check("San Junipero" !in first && "Logic 2" !in first && ("G.T.K." in first || module == "ARTIST_TOP_SINGLES")) { first }
                check("San Junipero" !in view(module, false, unknown)) { "nor further down" }
            }
            val page = w.page(4001608).replaceFirst(""""items":[{"type":"ALBUM"""", """"items":[${w.release(4001608, unknown)},{"type":"ALBUM"""")
                .replace(""""sections":[{""", """"sections":[{""").replace("""],
            "sections"""", """,{"type":"HORIZONTAL_LIST","moduleId":"ARTIST_COMPILATIONS","title":"t","icons":[],"viewAll":"artist/ARTIST_COMPILATIONS/view-all?artistId=4001608","items":[${w.release(4001608, unknown)}]}],
            "sections"""")
            check("ARTIST_COMPILATIONS" in page && "San Junipero" in page)
            val fixed = f.static("ArtistPage", "rewritePage", page, "4001608", correction, mutableListOf<String>()) as String
            check("San Junipero" !in fixed && "\"moduleId\":\"ARTIST_COMPILATIONS\"" !in fixed && "G.T.K." in fixed) { fixed }
            // On a profile with a clear owner, something new is most likely the owner's.
            val clear = f.call(checkNotNull(f.run(world, 4330373)), "resolve")!!
            check(f.get(clear, "strict") == false && "San Junipero" in f.rewriteRow("""{"title":"x","items":[${w.release(4001608, unknown)}]}""", "ARTIST_TOP_SINGLES", true, clear))
        },
        "guest songs: the followed profile gets those that TIDAL filed elsewhere" to { testGuestSongs(f) },
        "guest songs: a profile that nobody knew is found" to { testUnknownProfile(f) },
        "remixes and singles that Apple files under a namesake stay" to { testVersions(f) },
        "whoever else Apple names is no other artist of the name" to { testWhoIsOther(f) },
        "songs are asked for early" to { testEarlyQuestions(f) },
        "choices go to another device" to { testChoices(f) },
        "results of the fork are taken over" to { testTakeover(f) },
        "several checks share their calls to Apple" to { testBatch(f) },
        "search in the settings" to {
            fun matches(name: String, search: String) = f.static("ArtistBook", "matches", name, search) as Boolean
            check(matches("Tiësto", "tiesto") && matches("ΛΕΞ", "λεξ") && matches("Βασίλης Παπακωνσταντίνου", "παπακωνσταντινου ΒΑΣΙΛΗΣ"))
            check(matches("Scott Bradlee's Postmodern Jukebox", " juke  scott ") && matches("LEX", "") && matches("P!nk", "p!"))
            check(!matches("LEX", "lexi") && !matches("Sin Boy", "boy snik"))
        },
        "problems: no guessing" to {
            for (left in 0..8) {
                val w = World(world.artists, world.profiles).apply { appleCallsLeft = left }
                val snikThen = checkNotNull(f.run(w, 4330373))
                val wrong = f.hidden(snikThen) intersect (snik.map { it.onTidal().title } + "Highway").toSet()
                check(wrong.isEmpty()) { "after $left calls: hid $wrong" }
                if (left < 3) check(!f.complete(snikThen)) { "must be tried again soon" }
            }
            check(f.run(World(world.artists, world.profiles).apply { tidalDown = true }, 4330373) == null)
            val nobody = World(emptyMap(), mapOf(9 to ("Nobody" to listOf(unknown("A", 9, "2020-01-01", "x")))))
            expect("unknown at Apple", f.hidden(checkNotNull(f.run(nobody, 9))), emptySet<String>())
        },
        "memory" to { testBook(f) },
        "three profiles of one artist" to { testNamesakes(f) },
        "storage" to { testStorage(f) },
        "titles in writing the artist never uses" to {
            // From the user's log: Apple had just given the Chinese Vinai an entry of his own, but still listed his songs for the other one.
            val dance = (1..20).map { Apple(628448830, "VINAI", "Parade $it - Single", 1, "2020-01-${it + 10}", "Dance", "\u2117 2020 VINAI") }
            val mandarin = listOf("假装没爱过" to "2025-02-11", "怎么能忘记" to "2025-02-13").map { (title, date) -> Apple(6846967830, "Vinai", "$title - Single", 1, date, "Mandopop", "\u2117 2025 海绵音乐") }
            val misfiled = Apple(6846967830, "Vinai", "Do It Again - Single", 1, "2025-12-25", "Dance", "\u2117 2025 Somebody")
            val apple = mapOf(628448830L to Triple("VINAI", "Dance", dance), 6846967830L to Triple("Vinai", "", mandarin + misfiled))
            val w = World(apple, mapOf(5006351 to ("VINAI" to (dance + mandarin + misfiled).map { it.onTidal() })))
            fun seconds(title: String) = 150 + (title.hashCode() and 0xffff) % 200
            w.guestsAtApple = mapOf(628448830L to (mandarin + misfiled).map { it.onTidal().title to seconds(it.onTidal().title) })
            val finding = checkNotNull(f.runUnstored(w, 5006351))
            check(f.hidden(finding) == setOf("假装没爱过", "怎么能忘记") && "Do It Again" in f.notes(finding)) { "${f.hidden(finding)}, ${f.notes(finding)}" }
        },
        "artists that Apple only has in another country" to {
            val w = World(world.artists, world.profiles)
            w.memory = f.reread(f.get(f.runUnstored(w, 4617767)!!, "memory")!!)
            w.calls.clear()
            f.run(w, 4617767)
            w.memory = null
            check(w.calls.count { "id=1700000001&entity=album" in it && it.endsWith("us") } == 1 && w.calls.none { "1700000001" in it && it.endsWith("gr") && "entity=album" in it }) { "${w.calls.filter { "itunes" in it }}" }
        },
        "new releases are noticed, wherever TIDAL files them" to { testNews(f) },
        "what is remembered, and for how long" to { testMemory(f) },
        "a second check finds the same with fewer calls" to {
            check(f.differences.isEmpty()) { f.differences.map { it.substringAfter(" ").substringBefore(":") }.groupingBy { it }.eachCount().toString() + f.differences.filter { "releasesLeftOut" !in it.take(40) }.take(9).joinToString("\n\n") + "\n\n${f.differences.size} of ${f.repeated.size}" }
            val (first, second) = f.repeated.sumOf { it.second } to f.repeated.sumOf { it.third }
            check(f.repeated.size > 60 && f.repeated.all { it.third <= it.second } && second * 10 < first * 7) { "$first, then $second calls: ${f.repeated}" }
            println("    ${f.repeated.size} artists checked twice: $first calls to Apple, then $second")
        },
    )
    for ((name, test) in tests) {
        test()
        println("ok  $name")
    }
}

/** The case from the user's phone: the songs and lengths are real, the crowd around them is made up. */
private fun World.withGuestSongs(crowd: Int = 70) = withThirdLex().apply {
    val hawk = 1000 to "Bloody Hawk"
    val twogee = 1001 to "Dof Twogee"
    val sinLaurent = 1002 to "Sin Laurent"
    val others = (1..crowd).map { Guest("Crowd $it", 100 + it, "Crowd album ${it / 3}", 2000 + it to "Rapper $it") }
    credits = mapOf(
        24728914 to listOf(Guest("Mesanyxta", 189, "Mektoub 2", 1003 to "Vlospa"), Guest("DRAKOS", 214, "Beats", twogee), Guest("Vios", 222, "Now 0", 2935 to "Various Artists")),
        4001608 to others.take(60) + listOf(
            Guest("Fyge (Reworks)", 232, "Reworks", 1004 to "Haris Alexiou"),
            Guest("Antigonidon", 275, "Fthina Tricks 3", hawk),
            Guest("Antigonidon", 275, "Fthina Tricks 3", hawk, atmos = true),
            // Written by him, and not on Apple's list. The people around him show it.
            Guest("Interlude", 61, "Fthina Tricks 3 (Deluxe)", hawk),
            Guest("Mesanyxta", 189, "Mektoub 2", 1003 to "Vlospa"),
            Guest("Antigonidon", 190, "Some other song", 2001 to "Rapper 1"),
            Guest("Compilation hit", 200, "Now 1", 2935 to "Various Artists"),
        ) + others.drop(60),
        84245778 to listOf(Guest("Top Boys", 246, "Golgothas", 1005 to "Sadam", twogee), Guest("DREAM!", 170, "DREAM!", 1006 to "Only U"), Guest("Now 2", 200, "Now 2", 2935 to "Various Artists"), Guest("Nihon", 111, "Nihon", sinLaurent),
            Guest("DRAKOS", 214, "Beats", twogee, atmos = true), Guest("DRAKOS", 214, "Beats, second upload", twogee)),
    )
    creditsAtApple = mapOf(LEX.toLong() to listOf(
        GuestAtApple("Fyge (Reworks)", 232, 39701368, "Haris Alexiou & LEX", "Pop"), GuestAtApple("Antigonidon", 275, 1246126096, "Bloody Hawk & LEX"),
        GuestAtApple("Mesanyxta", 189, 1446885694, "Vlospa, LEX & Oge"), GuestAtApple("Top Boys", 246, 1417178932, "Sadam, LEX & Dof Twogee"),
        GuestAtApple("Vios", 222, 39701369, "Papazo & LEX"),
    ))
}

/** What his own profile lacks. It has "DRAKOS", but not in Dolby Atmos. */
private val guestSongs = setOf("Fyge (Reworks)", "Antigonidon", "Interlude", "Top Boys", "DRAKOS")
private val guestAlbums = setOf("Reworks", "Fthina Tricks 3", "Fthina Tricks 3 (Deluxe)", "Golgothas", "Beats", "Beats, second upload")

private fun testGuestSongs(f: Finder) {
    fun expect(what: String, got: Any?, want: Any?) = check(got == want) { "$what: got $got, want $want" }
    val both = { w: World, a: Int, b: Int -> w.namesakes = { listOf(f.namesake(a, setOf(LEX), true, a == 4001608), f.namesake(b, setOf(LEX), true, b == 4001608)) } }
    for (format in listOf(Format.NEW, Format.OLD)) {
        val w = world.withGuestSongs().apply { creditsFormat = format }
        both(w, 4001608, 84245778)
        val main = checkNotNull(f.run(w, 24728914))
        check(f.complete(main) && !f.mixed(main))
        expect("$format: from two profiles", f.creditIds(main), mapOf(
            "4001608" to w.credits.getValue(4001608).filter { it.title in guestSongs && it.seconds != 190 }.map { "${it.id}" }.toSet(),
            // Its own songs on the four releases that come from there are credits as well.
            "84245778" to lex.take(4).map { "${it.onTidal().id}1" }.toSet() + "${w.credits.getValue(84245778)[0].id}" + "${w.credits.getValue(84245778)[4].id}"))
        // The older kind of entry is not stored, because the page needs the newer one.
        expect("$format: entries", f.credits(main), if (format == Format.NEW) guestSongs + lex.take(4).map { it.onTidal().title } else emptySet<String>())
        expect("$format: both qualities", f.creditIds(main).getValue("4001608").size, 4)
        expect("$format: albums", f.appearsOn(main), guestAlbums)
        check(w.calls.count { "itunes" in it } <= 5) { w.calls.filter { "itunes" in it }.joinToString("\n") }

        both(w, 24728914, 84245778)
        val mixed = checkNotNull(f.run(w, 4001608))
        expect("$format: only his on the mixed one", f.creditIds(mixed).getValue("4001608").size, 5)
        val own = setOf("DRAKOS", "Vios") + lex.map { it.onTidal().title }
        if (format == Format.NEW) expect("mixed", f.credits(mixed), guestSongs + "Mesanyxta" + own)
        expect("$format: albums on the mixed one", f.appearsOn(mixed), guestAlbums + "Mektoub 2" + "Now 0")
        val correction = f.call(mixed, "resolve")!!
        check(f.get(correction, "strict") == true && f.get(correction, "creditsKnown") == true)
    }
    // Longer than what is read: the most popular ones come first, and it ends.
    val long = world.withGuestSongs(1500)
    both(long, 4001608, 84245778)
    check(f.creditIds(checkNotNull(f.run(long, 24728914))).size == 2)
    check(long.calls.count { "ARTIST_CREDITS/view-all?artistId=4001608" in it } == 12)
    check(long.calls.count { "ARTIST_APPEARS_ON/view-all?artistId=4001608" in it } == 1) { "hundreds of albums, but his are on the first part" }

    // Who also works with a namesake proves nothing.
    val shared = world.withGuestSongs().apply { featured = mapOf("Logic 2" to (1000 to "Bloody Hawk")) }
    both(shared, 24728914, 84245778)
    val less = f.credits(checkNotNull(f.run(shared, 4001608)))
    check("Interlude" !in less && "Antigonidon" in less) { "$less" }

    // His songs are far down among those of a thousand others. What is missing makes the check go on.
    val deep = world.withGuestSongs().apply {
        val his = credits.getValue(4001608).filter { !it.title.startsWith("Crowd") }
        credits = credits + (4001608 to (1..900).map { Guest("Other $it", 100 + it % 90, "Other album $it", 9000 + it to "Rapper $it") } + his)
    }
    both(deep, 4001608, 84245778)
    checkNotNull(f.runUnstored(deep, 24728914)).let { check(f.credits(it).containsAll(guestSongs)) { "${guestSongs - f.credits(it)} ${f.notes(it)} ${deep.calls.filter { "CREDITS" in it }.map { it.takeLast(40) }}" } }
    check(deep.calls.count { "ARTIST_CREDITS/view-all?artistId=4001608" in it } in 19..21)
    both(deep, 24728914, 84245778)
    check(f.credits(checkNotNull(f.run(deep, 4001608))).containsAll(guestSongs))
    // A profile without credits, but with one of the songs among the popular ones: no need to search for that.
    val heardOf = world.withGuestSongs().apply { withoutCredits = 4001608 }
    both(heardOf, 4001608, 84245778)
    f.run(heardOf, 24728914)
    check(heardOf.calls.none { "types=TRACKS" in it }) { "${heardOf.calls.filter { "types=TRACKS" in it }} ${heardOf.guests}" }
    // Something that TIDAL does not have at all. It is searched for, the list is read to its end, and the log says so.
    val gone = world.withGuestSongs(1500).apply { creditsAtApple = creditsAtApple.mapValues { it.value + GuestAtApple("Nowhere", 99, 7, "X & LEX") + GuestAtApple("Party [Mixed]", 98, 8, "DJ & LEX") + GuestAtApple("Party (Mixed)", 98, 8, "DJ & LEX") } }
    both(gone, 4001608, 84245778)
    f.notes(checkNotNull(f.runUnstored(gone, 24728914))).let { check("searched for and not found on TIDAL: [X & LEX: Nowhere]" in it) { it } }
    check(gone.calls.count { "ARTIST_CREDITS/view-all?artistId=4001608" in it } == 24 && gone.calls.count { "types=TRACKS" in it } == 1) { gone.calls.filter { "ARTIST_CREDITS" in it || "TRACKS" in it }.joinToString("\n") }

    gone.searchDown = true
    f.notes(checkNotNull(f.runUnstored(gone, 24728914))).let { check("not found on TIDAL" !in it) { "nobody knows: $it" } }

    // What he performs is among the popular songs as well, what he only wrote is not. One order for all.
    val popular = world.withGuestSongs().apply {
        longTracks = true
        credits = credits + (4001608 to credits.getValue(4001608) + Guest("Written for a friend", 180, "Fthina Tricks 4", 1000 to "Bloody Hawk", writes = true, popularity = 49) + Guest("The least popular", 181, "Fthina Tricks 4", 1000 to "Bloody Hawk", popularity = 45)
            + Guest("Not listed", 182, "Fthina Tricks 4", 1000 to "Bloody Hawk", popularity = 46, listed = false)
            + (1..200).map { Guest("Tail $it", 100 + it, "Tail", 8000 + it to "Rapper $it", popularity = 20) })
    }
    both(popular, 4001608, 84245778)
    val whole = checkNotNull(f.run(popular, 24728914))
    check(f.credits(whole).containsAll(guestSongs + "Written for a friend" + "The least popular"))
    val heard = f.songs(whole)
    check(heard.containsAll(guestSongs + "The least popular") && "Written for a friend" !in heard && heard.none { it.startsWith("Crowd") || it.startsWith("Tail") }) { "$heard" }
    check(popular.calls.count { "ARTIST_TOP_TRACKS/view-all?artistId=4001608&$QUERY&limit" in it } <= 3) { "not further than the least popular one" }
    val creditOrder = (f.get(whole, "creditOrder") as Collection<*>).toList()
    check(popular.credits.getValue(24728914).all { "${it.id}" in creditOrder }) { "his own ones, too" }
    check(creditOrder.size == creditOrder.toSet().size && f.creditIds(whole).values.flatten().all { it in creditOrder } && creditOrder.last() !in f.creditIds(whole).getValue("4001608")) { "$creditOrder" }
    val written = world.withGuestSongs().apply { longTracks = true; credits = credits + (4001608 to listOf(Guest("Written", 180, "Friend", 1001 to "Dof Twogee", writes = true))) }
    both(written, 4001608, 84245778)
    check("Written" in f.credits(checkNotNull(f.run(written, 24728914))) && written.calls.none { "ARTIST_TOP_TRACKS/view-all?artistId=4001608&$QUERY&limit" in it })
    both(popular, 24728914, 84245778)
    val same = f.songs(checkNotNull(f.run(popular, 4001608)))
    check(same == heard) { "the other profile has the same songs: ${same - heard} ${heard - same}" }

    // Neither format: albums and popular songs are still corrected, and the log learns the layout.
    val unknown = world.withGuestSongs().apply { creditsFormat = Format.UNKNOWN }
    both(unknown, 24728914, 84245778)
    val finding = checkNotNull(f.runUnstored(unknown, 4001608))
    check(f.get(finding, "creditsKnown") == false && f.added(finding).size == lex.size)
    val layout = f.get(finding, "unknownLayout") as String
    check("entries" in layout && "secret" !in layout.replace("{secret}", "") || "title" !in layout) { layout }

    // No list at all for his own profile: the others still have theirs. And without any, nothing is touched.
    val none = world.withGuestSongs().apply { withoutCredits = 24728914 }
    both(none, 4001608, 84245778)
    check(f.credits(checkNotNull(f.run(none, 24728914))).containsAll(guestSongs + "Mesanyxta"))
    val silent = world.withGuestSongs().apply { creditsFormat = Format.OLD; oldCreditsDown = true }
    both(silent, 24728914, 84245778)
    check(f.call(checkNotNull(f.run(silent, 4001608)), "resolve")!!.let { f.get(it, "creditsKnown") == false && f.get(it, "strict") == true })

    // Everybody on the page was chosen, so their songs stay.
    val open = world.withGuestSongs()
    val everybody = checkNotNull(f.run(open, 4001608, f.choice(f.groups(checkNotNull(f.run(open, 4001608))).keys, emptySet())))
    check(f.credits(everybody).containsAll(listOf("Crowd 1", "Crowd 70", "Interlude"))) { "${f.credits(everybody).size}" }

    // A row that this page lacks comes from the other one.
    val rows = world.withGuestSongs().apply { rows = mapOf(4001608 to """,{"type":"GRID_CARD","moduleId":"ARTIST_APPEARS_ON","title":"t","viewAll":"v","items":[{"type":"ALBUM","data":{"id":5}}]}""") }
    both(rows, 4001608, 84245778)
    val row = (f.get(checkNotNull(f.run(rows, 24728914)), "emptyRows") as Map<*, *>)
    check(row.keys == setOf("ARTIST_APPEARS_ON") && ((row["ARTIST_APPEARS_ON"] as Map<*, *>)["items"] as List<*>).isEmpty()) { "$row" }

    // What may be somebody else's is left out, but the user can look through it and decide.
    val options = world.withGuestSongs()
    both(options, 4001608, 84245778)
    val plain = checkNotNull(f.run(options, 24728914))
    @Suppress("UNCHECKED_CAST")
    val leftOut = (f.get(plain, "leftOut") as List<Map<String, Any?>>).associateBy { it["title"] as String }
    check(leftOut.keys.count { it.startsWith("Crowd") } == 70 && "Compilation hit" in leftOut && "Interlude" !in leftOut && leftOut.getValue("Crowd 7").let { it["by"] == "Rapper 7" && it["profile"] == "4001608" }) { "${leftOut.size} ${leftOut.keys.filter { !it.startsWith("Crowd") }}" }
    val wantedSong = leftOut.getValue("Crowd 7")["id"] as String
    val unpopular = f.call((f.get(plain, "tracks") as List<*>)[0]!!, "get", "data").let { (it as Map<*, *>)["id"].toString() }
    val unwanted = "${options.credits.getValue(4001608).first { it.title == "Fyge (Reworks)" }.id}"
    f.call(plain, "choose", f.choice(setOf(LEX), emptySet(), showSongs = setOf(wantedSong), hideSongs = setOf(unwanted)))
    val atOnce = f.call(plain, "resolve")!!
    f.call(plain, "choose", f.choice(setOf(LEX), emptySet(), hideSongs = setOf(unpopular)))
    f.stringify(f.get(f.call(plain, "resolve")!!, "tracks")).let { check("\"id\":$unpopular," !in it && it.length > 100) { "one of his own popular songs is hidden" } }
    check((f.get(atOnce, "creditIds") as Map<*, *>)["4001608"].let { wantedSong in (it as Set<*>) && unwanted !in it } && "Fyge (Reworks)" !in f.titlesOf(f.get(atOnce, "credits")))
    check(f.titlesOf(f.get(atOnce, "tracks")).none { it.startsWith("Fyge") && it != "Fyge" }) { "${f.titlesOf(f.get(atOnce, "tracks"))}" }
    val checkedAgain = checkNotNull(f.run(options, 24728914, f.choice(setOf(LEX), emptySet(), showSongs = setOf(wantedSong), hideSongs = setOf(unwanted))))
    val settled = f.call(checkedAgain, "resolve")!!
    check("Crowd 7" in f.titlesOf(f.get(settled, "credits")) && "Fyge (Reworks)" !in f.titlesOf(f.get(settled, "credits")) && "Fyge (Reworks)" in f.credits(checkedAgain)) { "still listed, so it can be turned on again" }

    // The user hides one of the albums by hand.
    val w = world.withGuestSongs()
    both(w, 4001608, 84245778)
    val reworks = "${w.credits.getValue(4001608).single { it.album == "Reworks" }.albumId}"
    val chosen = f.call(checkNotNull(f.run(w, 24728914, f.choice(setOf(LEX), emptySet(), emptySet(), setOf(reworks)))), "resolve")!!
    val fyge = "${w.credits.getValue(4001608).single { it.album == "Reworks" }.id}"
    check((f.get(chosen, "creditIds") as Map<*, *>).values.none { fyge in (it as Set<*>) }) { "nor on the older screen" }
    check("Fyge (Reworks)" !in f.titlesOf(f.get(chosen, "credits")) && "Reworks" !in f.titlesOf(f.get(chosen, "appearsOn")) && "Antigonidon" in f.titlesOf(f.get(chosen, "credits")))
}

private fun testUnknownProfile(f: Finder) {
    // Everything is where it belongs except two guest songs, on a profile that has nothing else of his.
    val saskeId = 1364375344L
    val w = World(world.artists, world.profiles.filterKeys { it != 70989556 } + (555 to ("Saske" to listOf(unknown("Naruto", 9, "2020-01-01", "(C) Nobody"))))).apply {
        val light = 1100 to "Light"
        credits = mapOf(6778596 to listOf(Guest("Known", 180, by = arrayOf(light))), 555 to listOf(Guest("Lost", 200, by = arrayOf(light)), Guest("Lost too", 210, by = arrayOf(1101 to "Moose")), Guest("Anime", 90, by = arrayOf(1102 to "Kakashi"))))
        creditsAtApple = mapOf(saskeId to listOf(GuestAtApple("Known", 180, 5, "Light & Saske"), GuestAtApple("Lost (feat. Saske)", 200, 5, "Light"), GuestAtApple("Lost too", 210, 6, "Moose, Saske"), GuestAtApple("Not on TIDAL", 99, 7, "X & Saske")))
    }
    val finding = checkNotNull(f.run(w, 6778596))
    check(f.credits(finding) == setOf("Lost", "Lost too") && f.creditIds(finding).keys == setOf("555")) { "${f.credits(finding)}" }
    check(f.added(finding).isEmpty() && f.hidden(finding).isEmpty() && f.call(finding, "resolve") != null)
    check(w.calls.count { "types=TRACKS" in it } == 3)
    fun profiles(finding: Any) = f.get(finding, "aliases") to f.get(finding, "related")
    check(profiles(finding) == emptySet<String>() to setOf("555")) { "it has somebody else's album: ${profiles(finding)}" }
    // The same without that album, and with mostly his songs: nothing gets lost if it leads to the main profile.
    val his = World(w.artists, w.profiles + (555 to ("Saske" to emptyList()))).apply { credits = w.credits; creditsAtApple = w.creditsAtApple }
    check(profiles(checkNotNull(f.run(his, 6778596))) == setOf("555") to emptySet<String>())
    his.credits = his.credits + (555 to his.credits.getValue(555) + (1..5).map { Guest("Anime $it", 90, by = arrayOf(1102 to "Kakashi")) })
    check(profiles(checkNotNull(f.run(his, 6778596))) == emptySet<String>() to setOf("555")) { "mostly somebody else's songs" }
    // It may be known that the profile is somebody else's. Then Apple is wrong.
    w.namesakes = { listOf(f.namesake(555, setOf("77"), false)) }
    check(f.creditIds(checkNotNull(f.run(w, 6778596))).isEmpty())
    // Nothing missing: a look at the credits, and no search.
    val fine = World(world.artists, w.profiles).apply { credits = w.credits; creditsAtApple = mapOf(saskeId to w.creditsAtApple.getValue(saskeId).take(1)) }
    check(f.call(checkNotNull(f.run(fine, 6778596)), "resolve") == null)
    check(fine.calls.none { "types=TRACKS" in it } && fine.calls.count { "ARTIST_CREDITS" in it } == 1)
    // No guest songs at all: not even that.
    val none = World(world.artists, w.profiles)
    check(f.call(checkNotNull(f.run(none, 6778596)), "resolve") == null && none.calls.none { "CREDITS" in it || "contributor" in it })
}

private fun testVersions(f: Finder) {
    // From the user's log. Apple has this remix under a Fy that is a collection of several artists.
    val other = apple(422917225, """
Fy | Habibi (feat. Ricky Rich) [Greek Remix] - Single | 1 | 2023-02-12 | Hip-Hop/Rap | \u2117 2023 FY
Fy | Uncertainty - EP | 4 | 2023-10-09 | Downtempo | \u2117 2023 3661193 Records DK
Fy | Funky (DJ Timo Remix) - Single | 1 | 2023-10-09 | Alternative | \u2117 2023 X
Fy | Guest single - Single | 1 | 2023-10-09 | Alternative | \u2117 2023 X
""")
    // This one is on his own list, and the remix was hidden because it is "Alternative" there.
    val funky = Apple(1445172211, "FY & DISPLAY", "Funky - Single", 1, "2021-07-09", "Rap", "\u2117 2021 Babydisco Music")
    val habibi = Apple(1445172211, "FY", "Habibi (feat. Ricky Rich) - Single", 1, "2022-06-01", "Hip-Hop/Rap", "\u2117 2022 FY")
    fun hidden(own: List<Apple>, guests: List<GuestAtApple>, songs: Int = 200, onPage: Boolean = true): Set<String> {
        val more = (1..5).flatMap { n -> fy.take(4).map { Apple(it.artist, it.credit, "${it.title.removeSuffix(" - Single")} $n", it.tracks, it.date, it.genre, it.label) } }
        val w = World(world.artists + (1445172211L to Triple("FY", "Hip-Hop/Rap", more + own)) + (422917225L to Triple("Fy", "Hip-Hop/Rap", other)),
            mapOf(4617767 to ("Fy" to (more + (if (onPage) own else emptyList()) + other.filter { it.tracks == 1 }).map { it.onTidal() })))
        w.creditsAtApple = mapOf(1445172211L to guests)
        w.mostSongs = songs
        return f.hidden(checkNotNull(f.run(w, 4617767)))
    }
    val none = hidden(emptyList(), emptyList())
    check("Habibi (feat. Ricky Rich) [Greek Remix]" in none && none.size == 3) { "without the original there is no reason to keep it: $none" }
    check(hidden(listOf(funky), emptyList()) == setOf("Habibi (feat. Ricky Rich) [Greek Remix]", "Guest single"))
    check(hidden(listOf(habibi, funky), emptyList()) == setOf("Guest single"))
    check(hidden(listOf(habibi, funky), emptyList(), 0) == setOf("Guest single")) { "his list of songs may be too long to have them all" }
    check(hidden(listOf(habibi, funky), emptyList(), 0, false) == setOf("Guest single")) { "nor is everything on TIDAL" }
    fun version(release: String, original: String) = f.static("ArtistSongs", "isVersionOf", release, original) as Boolean
    check(version("Funky (DJ Timo Remix)", "Funky") && version("Alive (Live)", "Alive") && version("Baby [2020 Mix]", "Baby (feat. X)") && version("Baby (feat. X) [Remix]", "Baby"))
    check(!version("Funky (feat. DJ Timo)", "Funky") && !version("Olive (feat. Mixer)", "Olive") && !version("Go (Remix)", "Go") && !version("Funky", "Funky") && !version("Funky (Remix)", "Funky Town"))
    check("Habibi (feat. Ricky Rich) [Greek Remix]" !in hidden(emptyList(), listOf(GuestAtApple("Habibi", 170, 9, "Ricky Rich & FY"))))
    val length = 150 + ("Guest single".hashCode() and 0xffff) % 200
    check("Guest single" !in hidden(emptyList(), listOf(GuestAtApple("Guest Single", length, 9, "X & FY")))) { "on Apple's list of his songs with the same length" }
}

/** What Apple really has under this Fy: at least four different ones. The remix is by the Greek one and was a hit. */
private val fyPile = apple(422917225, """
Fy | Habibi (feat. Ricky Rich) [Greek Remix] - Single | 1 | 2023-02-12 | Hip-Hop/Rap | Under exclusive license to Warner Music Group Germany Holding GmbH, ℗ 2023 FY
Fy | GEL ETME - Single | 1 | 2026-07-30 | Worldwide | ℗ 2026 C-VOİCE REC
Fy | ELİMİ TUT YETERLİ - Single | 1 | 2026-07-30 | Alternative | ℗ 2026 C-VOİCE REC
Fy | Uncertainty - EP | 4 | 2023-10-09 | Downtempo | ℗ 2023 3661193 Records DK
Fy | de-stress - Single | 3 | 2022-01-31 | Downtempo | ℗ 2022 3661193 Records DK
Fy | DUR ARTIK YÜREĞİM - Single | 1 | 2026-07-17 | Alternative | ℗ 2026 C-VOİCE REC
1480453963:Juicy Jane & Fy | Whole Lotta - Single | 1 | 2019-09-14 | Hip-Hop/Rap | ℗ 2019 M.E.E
Fy | STELKUB (feat. Al Zabran) - Single | 1 | 2026-01-18 | Hip-Hop/Rap | ℗ 2026 TRVPPVCHE
Fy | F.Y-NELER OLDU BİZE - Single | 1 | 2026-07-04 | Alternative | ℗ 2026 C-VOİCE REC
Fy | we will be free (feat. Dyah Fazriya) - Single | 1 | 2023-12-25 | Singer/Songwriter | ℗ 2023 3661193 Records DK
""")

/** From the user's log: releases that were hidden because Apple's ID was taken for another artist of the name. */
private fun testWhoIsOther(f: Finder) {
    val rap = (1..5).flatMap { n -> fy.take(4).map { Apple(it.artist, it.credit, "${it.title.removeSuffix(" - Single")} $n", it.tracks, it.date, it.genre, it.label) } }
    fun fyWith(pile: List<Apple>, vararg titles: String) = World(world.artists + (1445172211L to Triple("FY", "Hip-Hop/Rap", rap)) + (422917225L to Triple("Fy", "Hip-Hop/Rap", pile)),
        mapOf(4617767 to ("Fy" to (rap + pile.filter { a -> titles.any { a.title.startsWith(it) } }).map { it.onTidal() })))
    val habibi = "Habibi (feat. Ricky Rich) [Greek Remix]"
    val kept = checkNotNull(f.run(fyWith(fyPile, "Habibi"), 4617767))
    check(f.hidden(kept).isEmpty()) { "a pile proves nothing about his own genre: ${f.hidden(kept)} ${f.notes(kept)}" }
    // The Rack from Rwanda has many genres, too, but also many records on that page.
    check(habibi in f.hidden(checkNotNull(f.run(fyWith(fyPile, "Habibi", "GEL", "Uncertainty"), 4617767)))) { "several records here are one person's" }
    fun hides(pile: List<Apple>) = habibi in f.hidden(checkNotNull(f.run(fyWith(pile, "Habibi"), 4617767)))
    check(hides(fyPile.map { Apple(it.artist, it.credit, it.title, it.tracks, it.date, "Hip-Hop/Rap", it.label) })) { "one rapper is not a pile" }
    check(hides(fyPile.map { Apple(it.artist, it.credit, it.title, it.tracks, it.date, it.genre, "℗ 2023 Same Label") })) { "nor is one label" }
    check(hides(fyPile.take(4))) { "too little to tell" }
    check(hides(fyPile.map { if (it.title.startsWith("Habibi")) Apple(it.artist, it.credit, it.title, it.tracks, it.date, "Alternative", it.label) else it })) { "not his genre" }

    // Apple files other editions of the same two songs under Scooter.
    val timmy = apple(270602804, """
Timmy Trumpet | Mad World - Single | 1 | 2022-02-01 | Dance | ℗ 2022 Sinphony
Timmy Trumpet | Freaks | 1 | 2014-01-01 | Dance | ℗ 2014 Hussle Recordings
Timmy Trumpet | Cold - Single | 1 | 2021-02-01 | Dance | ℗ 2021 Sinphony
Timmy Trumpet & Scooter | Paul Is Dead - Single | 1 | 2020-11-27 | Dance | ℗ 2020 Sheffield Tunes
""")
    val scooter = apple(4994301, """
Timmy Trumpet & Scooter | Paul Is Dead - Single | 1 | 2020-11-27 | Dance | ℗ 2020 Sheffield Tunes
Timmy Trumpet & Scooter | For Those About To Rave - Single | 1 | 2023-07-21 | Dance | ℗ 2023 Sheffield Tunes
Scooter | Maria (I Like It Loud) | 1 | 2003-01-01 | Dance | ℗ 2003 Sheffield Tunes
Scooter | God Save the Rave | 15 | 2021-04-16 | Dance | ℗ 2021 Sheffield Tunes
""")
    val metal = apple(8001, (1..3).joinToString("\n") { "Timmy Trumpet | Iron $it | 9 | 200$it-01-01 | Metal | ℗ 200$it Forge" })
    // More than fits on the page, so the second one turns up later than the first.
    val more = (1..9).map { Apple(270602804, "Timmy Trumpet", "Horn $it - Single", 1, "2019-0$it-01", "Dance", "℗ 2019 Sinphony") }
    fun timmyWith(others: List<Apple>, second: String = "Scooter") = World(mapOf(270602804L to Triple("Timmy Trumpet", "Dance", timmy + more), 4994301L to Triple(second, "Dance", scooter), 8001L to Triple("Timmy Trumpet", "Metal", metal)),
        mapOf(4720480 to ("Timmy Trumpet" to (timmy.take(3) + scooter[0] + more + scooter[1] + others).map { it.onTidal() })))
    val both = setOf("Paul Is Dead", "For Those About To Rave")
    for (others in listOf(emptyList(), metal.take(1), metal.take(2))) {
        val w = timmyWith(others)
        val finding = checkNotNull(f.run(w, 4720480))
        val shown = f.groups(finding).filterValues { it.first }.flatMap { it.value.second }.toSet()
        check(!f.mixed(finding) && f.groups(finding).keys.none { it == "4994301" } && "Paul Is Dead" in shown && w.calls.count { "4994301" in it } == 1) { "Scooter is no Timmy Trumpet: ${f.groups(finding)}" }
        // Nothing but the credit speaks for the other one, so next to many strays it is in doubt.
        if (others.size < 2) check(f.hidden(finding) == others.map { it.title }.toSet() && both.all { it in shown }) { "${f.groups(finding)}" }
    }
    check("4994301" in f.groups(checkNotNull(f.run(timmyWith(emptyList(), "TIMMY TRUMPET"), 4720480)))) { "but another entry of the same name is" }
    fun other(name: String, artist: String, credit: String) = f.call(f.name(name), "isOther", artist, credit) as Boolean
    check(other("Timmy Trumpet", "Scooter", "Timmy Trumpet & Scooter") && other("Fy", "Light", "FY, Light"))
    check(!other("Timmy Trumpet", "", "Timmy Trumpet & Scooter") && !other("LP", "LP & The Vinyl", "LP & The Vinyl") && !other("LEX", "Λεξ", "LEX & Λεξ") && !other("LP", "L.P. Smith", "LP"))
}

/** The same world after something has come out. */
private fun World.after(profile: Int, name: String, vararg new: Tidal, atApple: List<Apple> = emptyList()) = World(
    artists.mapValues { (id, a) -> Triple(a.first, a.second, atApple.filter { it.artist == id } + a.third) },
    profiles + (profile to (name to new.toList() + profiles[profile]?.second.orEmpty())))

private fun testNews(f: Finder) {
    fun <T> expect(what: String, actual: T, wanted: T) = check(actual == wanted) { "$what: $actual instead of $wanted" }
    val snikId = 4330373
    val minos = "℗ 2026 SNIK, Under Exclusive Distribution To Minos EMI SA / A Universal Music Group Company"
    val his = Apple(486004586, "SNIK", "Neos Dromos - Single", 1, "2026-12-30", "Hip-Hop/Rap", minos)
    val other = Apple(1895359585, "SNIK", "Frost - Single", 1, "2026-12-30", "Electronic", "℗ 2026 Cold Tear Records")
    // A profile of the same name with nothing of his.
    val older = (1..12).map { Apple(486004586, "SNIK", "Palio $it - Single", 1, "2016-01-${it + 10}", "Hip-Hop/Rap", "℗ 2016 SNIK / Minos EMI SA") }
    val before = world.after(snikId, "SNIK", *older.map { it.onTidal() }.toTypedArray(), atApple = older).run { World(artists, profiles + (555 to ("SNIK" to listOf(unknown("Naruto", 9, "2020-01-01", "(C) 2020 Somebody"))))) }

    /** Checks, waits for something to come out, looks for news and checks again. */
    fun follow(then: World, now: World, id: Int, expected: String): Any {
        val first = checkNotNull(f.run(then, id)) { "no page" }
        val memory = f.reread(f.get(f.runUnstored(then, id)!!, "memory")!!)
        then.calls.clear()
        expect("nothing new", f.news(memory, then, id), "")
        check(then.calls.none { "itunes" in it } && then.calls.size <= 1 + then.profiles.count { it.value.first.equals(then.profiles.getValue(id).first, ignoreCase = true) }) { "one small call for each profile and one search: ${then.calls}" }
        expect("news", f.news(memory, now, id), expected)
        expect("told once", f.news(memory, now, id), "")
        now.memory = f.reread(memory)
        now.calls.clear()
        val second = checkNotNull(f.runUnstored(now, id))
        val calls = now.calls.count { "itunes" in it }
        check(calls <= if (now.artists.values.sumOf { it.third.size } > then.artists.values.sumOf { it.third.size }) 3 else 4) { "only what is new is looked up: $calls calls, ${now.calls.filter { "itunes" in it }}" }
        check(f.complete(second) && (f.hidden(first) - f.hidden(second)).isEmpty() && (f.added(first) - f.added(second)).isEmpty()) { "$id, complete ${f.complete(second)}, calls $calls: ${f.groups(first)} then ${f.groups(second)}; ${f.notes(second)}" }
        expect("the check has seen everything", f.news(f.reread(f.get(second, "memory")!!), now, id), "")
        return second
    }

    val own = follow(before, before.after(snikId, "SNIK", his.onTidal(), atApple = listOf(his)), snikId, "1 on the page")
    check("Neos Dromos" in f.groups(own).getValue("486004586").second && "Neos Dromos" !in f.hidden(own) && f.get(own, "unsettled") == false)

    val namesakes = follow(before, before.after(snikId, "SNIK", other.onTidal(), atApple = listOf(other)), snikId, "1 on the page")
    check("Frost" in f.hidden(namesakes)) { "filed on the wrong page: ${f.groups(namesakes)}" }

    val misfiled = follow(before, before.after(555, "SNIK", his.onTidal(), atApple = listOf(his)), snikId, "1 on profile 555")
    expect("filed on another profile that had nothing of his", f.added(misfiled), setOf("Neos Dromos"))

    val guest: (Any) -> List<Any?> = { listOf(f.namesake(555, setOf("486004586"), certain = false, onlySongs = true)) }
    val onlyGuest = follow(before.after(1, "Nobody").apply { this.namesakes = guest }, before.after(555, "SNIK", his.onTidal(), atApple = listOf(his)).apply { this.namesakes = guest }, snikId, "1 on profile 555")
    expect("filed on a profile where he was only a guest so far", f.added(onlyGuest), setOf("Neos Dromos"))

    val fresh = follow(before, before.after(556, "SNIK", his.onTidal(), atApple = listOf(his)), snikId, "new profile 556")
    expect("filed on a profile that did not exist before", f.added(fresh), setOf("Neos Dromos"))

    val lps = Apple(516169807, "LP", "Good With You - Single", 1, "2026-12-29", "Alternative", lp.first().label)
    val alias = follow(world, world.after(10707524, "LP", lps.onTidal(), atApple = listOf(lps)), 3549458, "1 on profile 10707524")
    expect("filed on the artist's second profile", f.added(alias), setOf("Heart Shaped Scar", "Good With You"))

    // Apple gets it a day later than TIDAL.
    for ((release, label) in listOf(his to "℗ 2026 Somebody new", other to "℗ 2026 Somebody else")) {
        val early = before.after(snikId, "SNIK", release.onTidal(label = label))
        val unclear = follow(before, early, snikId, "1 on the page")
        val title = release.onTidal().title
        check(title !in f.hidden(unclear) && f.get(unclear, "unsettled") == true) { "shown for now, although there are strays: ${f.groups(unclear)}" }
        val later = before.after(snikId, "SNIK", release.onTidal(label = label), atApple = listOf(release))
        later.memory = f.reread(f.get(unclear, "memory")!!)
        val settled = checkNotNull(f.run(later, snikId, at = NOW + DAY))
        check((title in f.hidden(settled)) == (release === other)) { "a day later: ${f.groups(settled)}" }
        check(f.get(f.runUnstored(later, snikId, at = NOW + DAY)!!, "unsettled") == false)
        check(f.get(f.runUnstored(early.apply { memory = later.memory }, snikId, at = NOW + 20 * DAY)!!, "unsettled") == false) { "nobody waits for Apple forever" }
    }

    // Somebody else's new album with him on it.
    val guestRow = { titles: List<String> -> mapOf(snikId to """,{"type":"HORIZONTAL_LIST","moduleId":"ARTIST_APPEARS_ON","title":"t","icons":[],"viewAll":"artist/ARTIST_APPEARS_ON/view-all?artistId=$snikId","items":[${titles.joinToString(",") { before.release(555, unknown(it, 9, "2026-12-30", "(C) 2026 Somebody")) }}]}""") }
    val albums = World(before.artists, before.profiles).apply { rows = guestRow(listOf("Old Album")) }
    val seenAlbums = f.reread(f.get(f.runUnstored(albums, snikId)!!, "memory")!!)
    expect("his guest songs", f.news(seenAlbums, albums, snikId) to f.news(seenAlbums, World(before.artists, before.profiles).apply { rows = guestRow(listOf("New Album", "Old Album")) }, snikId), "" to "1 on the page")

    // A page that is too long to look up everything, and what is new on it.
    val mine = (1..200).map { Apple(77, "Many", "Song number $it", 1, "2020-01-01", "Dance", "\u2117 Many Records") }
    val strays = (1..3).map { Apple(78, "Many", "Someone else $it", 1, "2021-05-05", "Jazz", "\u2117 Jazz") }
    val unheard = (1..200).map { unknown("Unheard $it", 1, "2022-02-02", "(C) $it Tapes") }
    val many = World(mapOf(77L to Triple("Many", "Dance", mine), 78L to Triple("Many", "Jazz", strays)), mapOf(4 to ("Many" to (mine + strays).map { it.onTidal() } + unheard)))
    val newStray = Apple(78, "Many", "Someone else 4", 1, "2026-12-30", "Jazz", "\u2117 Jazz")
    val onLongPage = many.after(4, "Many", newStray.onTidal("Written another way"), atApple = listOf(newStray)).apply { this.memory = f.reread(f.get(f.runUnstored(many, 4)!!, "memory")!!) }
    onLongPage.calls.clear()
    val longPage = checkNotNull(f.run(onLongPage, 4))
    val barcodes = onLongPage.calls.filter { "upc=" in it && it.endsWith("gr") }.flatMap { it.substringAfter("upc=").substringBefore("&").split(",") }
    expect("only the new one is looked up", barcodes, listOf(newStray.onTidal().upc.removePrefix("0")))
    check(!f.mixed(longPage) && "Unheard 7" !in f.groups(longPage)["78"]?.second.orEmpty()) { "the page stays the way it was" }

    check(f.news(f.reread(f.get(f.runUnstored(before, snikId)!!, "memory")!!), World(before.artists, before.profiles).apply { tidalDown = true }, snikId) == null) { "no connection is not the same as nothing new" }
    val memory = f.reread(f.get(f.runUnstored(before, snikId)!!, "memory")!!)
    @Suppress("UNCHECKED_CAST")
    check((f.get(memory, "profiles") as Set<String>) == setOf("$snikId", "555") && f.call(memory, "others", "$snikId") == listOf("555"))
    val blind = World(before.artists, before.profiles).apply { artistSearchDown = true; this.memory = memory }
    check(f.call(f.get(f.runUnstored(blind, snikId)!!, "memory")!!, "others", "$snikId") == listOf("555")) { "what was known stays known" }
    expect("search does not work", f.news(memory, World(before.artists, before.profiles).apply { artistSearchDown = true }, snikId), "")
}

private fun testMemory(f: Finder) {
    fun memory(world: World, id: Int, at: Long = NOW) = f.reread(f.get(f.runUnstored(world, id, at = at)!!, "memory")!!)
    fun calls(world: World, id: Int, at: Long, memory: Any?): Int {
        world.memory = memory
        world.calls.clear()
        checkNotNull(f.run(world, id, at = at))
        world.memory = null
        return world.calls.count { "itunes" in it }
    }
    val w = World(world.artists, world.profiles)
    val kept = memory(w, 4330373)
    val anew = calls(w, 4330373, NOW, null)
    val quick = calls(w, 4330373, NOW + 59 * DAY, kept)
    check(quick * 2 <= anew && calls(w, 4330373, NOW + 60 * DAY, kept) == anew) { "after two months everything is looked up again: $quick of $anew" }
    // A check in between does not make the old answers any younger.
    w.memory = kept
    val passedOn = memory(w, 4330373, NOW + 40 * DAY)
    check(calls(w, 4330373, NOW + 59 * DAY, passedOn) == quick && calls(w, 4330373, NOW + 60 * DAY, passedOn) == anew)
    f.call(kept, "toJson").toString().let { check(it.length < 9000 && it.replace("\"store\":\"gr\"", "\"store\":\"us\"") != it) { it.length } }
    val abroad = f.static("ArtistMemory", "fromJson", f.call(kept, "toJson").toString().replace("\"store\":\"gr\"", "\"store\":\"us\""))
    check(calls(w, 4330373, NOW, abroad) == anew) { "another country, another store" }

    fun isNew(date: String) = f.static("ArtistMemory", "isNew", date, NOW) as Boolean
    check(isNew("2026-12-31") && isNew("2026-12-22T08:00:00Z") && isNew("2027-02-01") && !isNew("2026-12-20") && !isNew("2016-12-31") && !isNew("") && !isNew("2026"))
    val seen = f.static("ArtistMemory", "after", null, "gr", NOW)!!
    fun see(vararg ids: String) = f.call(seen, "see", "1", ids.toList())
    check(see("a", "b") == 2 && see("b", "c") == 1 && see("a", "b", "c") == 0) { "what was gone for a while is not new" }
    check(f.call(seen, "see", "1", (1..500).map { "$it" }) == 500 && see("a") == 1) { "but not everything can be kept" }

    val dir = Files.createTempDirectory("artistmemory").toFile()
    try {
        var book = f.book(dir)
        fun time(at: Long, id: Int = 4330373) = f.call(book, "isTimeToLook", "$id", at, 2 * DAY / 24) as Boolean
        fun due(at: Long) = f.call(book, "isDue", "4330373", at) as Boolean
        check(!time(NOW)) { "nobody knows the artist" }
        f.call(book, "put", f.run(world, 4330373))
        f.call(book, "remember", "4330373", kept)
        check(!time(NOW + DAY / 24) && time(NOW + DAY / 12) && !due(NOW + DAY / 12))
        f.call(book, "looked", "4330373", false, NOW + DAY)
        book = f.book(dir)
        check(!time(NOW + DAY) && time(NOW + 2 * DAY) && !due(NOW + 2 * DAY) && f.call(book, "isUnfinished", "4330373") == false) { "nothing new" }
        f.call(book, "looked", "4330373", true, NOW + 2 * DAY)
        book = f.book(dir)
        check(due(NOW + 2 * DAY) && f.call(book, "isUnfinished", "4330373") == true && f.call(book, "page", "4330373") != null) { "something new: the old page is used until it has been checked, also on mobile data" }
        f.call(book, "put", f.run(world, 4330373, at = NOW + 2 * DAY))
        check(!due(NOW + 2 * DAY) && f.call(book, "isUnfinished", "4330373") == false && !time(NOW + 2 * DAY))

        check(f.call(f.call(book, "memory", "4330373")!!, "toJson") == f.call(kept, "toJson"))
        @Suppress("UNCHECKED_CAST")
        val sizes = f.call(book, "sizes") as List<Map.Entry<String, Long>>
        check(sizes.single().value == dir.listFiles()!!.filter { it.name.startsWith("4330373") }.sumOf { it.length() }) { "counted in the settings" }
        f.call(book, "forgetMemories")
        check(f.call(book, "memory", "4330373") == null && f.call(book, "page", "4330373") != null)
        f.call(book, "remember", "4330373", kept)
        f.call(book, "clear", true)
        check(dir.list()!!.toList() == listOf("index.json")) { dir.list()!!.toList() }

        // Something came out that Apple does not have yet: once a day until that is clear.
        val early = world.after(4330373, "SNIK", unknown("Neos Dromos", 1, "2026-12-30", "(C) 2026 Somebody new"))
        f.call(book, "put", f.runUnstored(early, 4330373))
        book = f.book(dir)
        check(!due(NOW + DAY / 2) && due(NOW + DAY)) { "unsettled" }
    } finally {
        dir.deleteRecursively()
    }
}

/** What the fork stored is copied as a whole or not at all, and stays where it is. */
private fun testTakeover(f: Finder) {
    val root = Files.createTempDirectory("copy").toFile()
    try {
        val from = File(root, "old")
        File(from, "artists").mkdirs()
        File(from, "library.json").writeText("library")
        File(from, "artists/1.gz").writeBytes(byteArrayOf(1, 2, 3))
        File(from, "artists/2.gz.tmp").writeText("unfinished")
        // Left over from an attempt that was interrupted.
        File(root, "new.tmp/artists").mkdirs()
        File(root, "new.tmp/artists/9.gz").writeText("old attempt")
        f.static("FileCopy", "copyAll", from, File(root, "new"))
        val copied = File(root, "new").walk().filter { it.isFile }.map { it.relativeTo(root).path to it.length() }.toSet()
        check(copied == setOf("new/library.json" to 7L, "new/artists/1.gz" to 3L)) { copied }
        check(File(from, "artists/2.gz.tmp").isFile && File(from, "artists/1.gz").isFile && root.list()!!.toSet() == setOf("old", "new"))
        val failed = runCatching { f.static("FileCopy", "copyAll", File(root, "nothing"), File(root, "other")) }
        check(failed.isFailure && root.list()!!.toSet() == setOf("old", "new"))
    } finally {
        root.deleteRecursively()
    }
}

/** Export on one device, import on another one that knows nothing, or something else. */
private fun testChoices(f: Finder) {
    val dir = Files.createTempDirectory("choices").toFile()
    try {
        val w = jimWhite()
        fun book(name: String) = f.book(File(dir, name))
        fun check(book: Any, id: Int, world: World = w) = f.call(book, "put", checkNotNull(f.run(world.apply { namesakes = { name -> f.call(book, "namesakes", "$id", name, emptyList<String>()) as List<Any?> } }, id, f.call(book, "entry", "$id")?.let { f.get(it, "choice") })))
        fun page(book: Any, id: Int) = f.call(book, "page", "$id")?.let { f.titlesOf(f.get(it, "albums")) }
        fun again(book: Any) = (f.call(book, "toCheckAgain") as List<*>).toSet()
        fun export(book: Any, settings: Map<String, Boolean> = mapOf("hints" to false)) = f.static("ArtistChoices", "write", f.call(book, "choices"), settings, "2026-12-31T19:53:00Z") as String
        fun read(text: String?) = f.static("ArtistChoices", "read", text)!!
        fun import(book: Any, text: String) = f.call(book, "adopt", f.get(read(text), "artists")) as List<*>

        // On the first device: one release added and one removed by hand for the drummer, and the right LEX chosen.
        val old = book("old")
        val lexes = World(world.artists, world.profiles)
        check(old, 45456646)
        check(old, 84245778, lexes)
        check(old, 4330373, lexes)
        check((f.call(old, "choices") as List<*>).isEmpty()) { "what was only found out is not a choice" }
        fun id(title: String) = w.profiles.values.flatMap { it.second }.first { it.title == title }.id.toString()
        val quick = id("Precious Bane")
        val inner = id("Inner Day")
        f.call(old, "choose", "45456646", setOf("$DRUMMER"), setOf(quick), setOf(inner), setOf("77"), setOf("88"))
        f.choose(old, 84245778, setOf(LEX))
        check(old, 45456646)
        check(old, 84245778, lexes)
        val expected = page(old, 45456646)!!
        check("Precious Bane" in expected && "Inner Day" !in expected) { "$expected" }
        val file = export(old)
        check(file.contains("Jim White") && !file.contains("SNIK") && !file.contains("Precious Bane") && file.length < 2000) { file }

        // A new device.
        val fresh = book("new")
        check(import(fresh, file).toSet() == setOf("45456646", "84245778") && again(fresh) == setOf("45456646", "84245778"))
        for (b in listOf(fresh, book("new"))) {
            check(f.call(b, "isUnfinished", "45456646") == true && f.call(b, "isDue", "45456646", NOW) == true && f.call(b, "isDueAhead", "84245778", NOW) == true && page(b, 45456646) == null) { "checked right away, also on mobile data and after a restart" }
        }
        check(fresh, 45456646)
        check(fresh, 84245778, lexes)
        check(page(fresh, 45456646) == expected && page(fresh, 84245778) == page(old, 84245778) && again(fresh).isEmpty()) { "${page(fresh, 45456646)}" }
        check(export(fresh) == file) { "nothing got lost on the way" }
        check(import(fresh, file).isEmpty() && again(fresh).isEmpty()) { "the same again changes nothing" }

        // A device that knows these artists. Its page changes at once, and its other choices stay.
        val other = book("other")
        check(other, 45456646)
        check(other, 4330373, lexes)
        f.choose(other, 4330373, setOf("486004586", "1895359585"))
        check(other, 4330373, lexes)
        check("Inner Day" in page(other, 45456646)!!)
        check(import(other, file).size == 2)
        check("Inner Day" !in page(other, 45456646)!! && "Amsterdam" in page(other, 4330373)!!) { "${page(other, 45456646)}" }
        check(again(other) == setOf("45456646", "84245778"))
        check((f.call(other, "choices") as List<*>).size == 3)

        // Artists that nobody knew of when choosing are judged normally on the new device.
        val unsure = file.replace(Regex(",\"rejected\":\\[[^]]*]"), "")
        check(unsure != file && f.get(f.get((f.get(read(unsure), "artists") as List<*>).first()!!, "choice")!!, "hidden") == null)
        check(f.get(read(file), "settings") == mapOf("hints" to false))

        // Nothing but such a file is accepted, and then nothing at all of it.
        val before = export(other)
        val wrong = listOf(null, "", "[]", "{}", "not json", "{\"format\":\"tidal-artist-fix\"}", file.dropLast(5), file.replace("\"version\":1", "\"version\":2"),
            file.replace("tidal-artist-fix", "other"), file.replace("\"id\":\"45456646\"", "\"id\":\"../../x\""), file.replace("\"id\":\"45456646\"", "\"id\":\"\""),
            file.replace("[\"$quick\"]", "[\"<b>\"]"), file.replace("\"choice\"", "\"x\""), file.replace("Jim White", ""), file.replace("Jim White", "x".repeat(400)))
        for (text in wrong) {
            check(text != file) { "not changed" }
            check(try { import(other, text ?: "null"); false } catch (e: IllegalArgumentException) { true }) { "accepted: $text" }
        }
        check(export(other) == before)
        check(import(book("windows"), "\uFEFF" + file).size == 2) { "some editors put a mark at the beginning" }
        check(import(book("none"), export(book("empty"))).isEmpty())
    } finally {
        dir.deleteRecursively()
    }
}

/** Songs are asked for early, and that must be the same question. */
private fun testEarlyQuestions(f: Finder) {
    fun early(id: Int): Pair<List<String>, List<String>> {
        val w = World(world.artists, world.profiles)
        f.run(w, id)
        return w.applePrepared to w.calls.filter { "entity=song" in it }
    }
    for (id in listOf(24728914, 7151461, 6778596)) early(id).let { (told, asked) -> check(told.size == 1 && asked == told) { "$id: $told $asked" } }
    check(early(84245778).first.isEmpty()) { "not on a shared page" }
}

/** All artists above at once: the same results as one by one, with far fewer calls. */
private fun testBatch(f: Finder) {
    val ids = listOf(8860773, 4330373, 4763543, 3549458, 4617767, 7151461, 6778596, 24728914, 84245778)
    fun result(finding: Any) = Triple(f.mixed(finding), f.hidden(finding), f.added(finding).toSet())
    var single = 0
    val alone = ids.map { id ->
        val w = World(world.artists, world.profiles)
        result(checkNotNull(f.run(w, id))).also { single += w.calls.count { "itunes" in it } }
    }
    val worlds = ids.map { World(world.artists, world.profiles) }
    val apple = World(world.artists, world.profiles)
    val batch = f.batch(ids.size) { url -> synchronized(apple) { apple.apple.apply(url) } }
    val together = arrayOfNulls<Any>(ids.size)
    ids.mapIndexed { i, id -> kotlin.concurrent.thread {
        try { together[i] = result(checkNotNull(f.run(worlds[i], id, batch = batch))) } finally { f.call(batch, "leave") }
    } }.forEach { it.join(20_000); check(!it.isAlive) { "they wait for each other forever" } }
    ids.forEachIndexed { i, id -> check(together[i] == alone[i]) { "$id: together ${together[i]}, alone ${alone[i]}" } }
    val calls = apple.calls.size
    check(calls * 2 <= single) { "$calls calls together, $single one by one: ${apple.calls}" }
    check(apple.calls.all { "upc=" !in it || it.substringAfter("upc=").substringBefore("&").split(",").size <= 25 })
    println("    $calls calls to Apple for ${ids.size} artists together, $single one by one")

    // Apple needs long for songs, so only few artists at a time, and one that fails does not spoil the others.
    val some = World(world.artists, world.profiles).apply { mostWithSongs = 3; noSongs = setOf("486004586") }
    val songs = f.batch(4) { url -> synchronized(some) { some.apple.apply(url) } }
    val asked = listOf("1459892789", "486004586", "1029521262", "1364375344").map { id -> java.util.concurrent.CompletableFuture.supplyAsync({ try { f.call(songs, "ask", "https://itunes.apple.com/lookup?id=$id&entity=song&limit=200&country=gr") as String? } finally { f.call(songs, "leave") } }, { kotlin.concurrent.thread { it.run() } }) }.map { it.get(10, java.util.concurrent.TimeUnit.SECONDS) }
    check(asked.map { it != null } == listOf(true, false, true, true)) { "$asked" }
    check(some.calls.size in 3..5) { "${some.calls}" }

    // The same title, length and year by two artists who are asked for together.
    val alpha = Apple(91, "Alpha", "Intro", 1, "2020-01-01", "Dance", "\u2117 A")
    val beta = Apple(92, "Beta", "Intro", 1, "2020-01-01", "Rock", "\u2117 B")
    val pair = World(mapOf(91L to Triple("Alpha", "Dance", listOf(alpha)), 92L to Triple("Beta", "Rock", listOf(beta))), mapOf(1 to ("Alpha" to listOf(alpha.onTidal())), 2 to ("Beta" to listOf(beta.onTidal()))))
    val two = f.batch(2) { url -> synchronized(pair) { pair.apple.apply(url) } }
    val found = java.util.concurrent.ConcurrentHashMap<Int, Set<String>>()
    listOf(1, 2).map { id -> kotlin.concurrent.thread { try { found[id] = f.groups(checkNotNull(f.run(World(pair.artists, pair.profiles), id, batch = two))).keys } finally { f.call(two, "leave") } } }.forEach { it.join(20_000) }
    check(found == mapOf(1 to setOf("91"), 2 to setOf("92"))) { "each gets their own: $found" }

    // Apple fails, or one check breaks: the others still come to an end.
    val broken = f.batch(3) { null }
    val answers = (1..2).map { n -> java.util.concurrent.CompletableFuture.supplyAsync { try { f.call(broken, "ask", "https://itunes.apple.com/lookup?id=$n&entity=album&limit=200&country=gr") } finally { f.call(broken, "leave") } } }
    Thread.sleep(50)
    check(answers.none { it.isDone }) { "waits for the third" }
    f.call(broken, "leave")
    check(answers.all { it.get(5, java.util.concurrent.TimeUnit.SECONDS) == null })
}

private fun testStorage(f: Finder) {
    val dir = Files.createTempDirectory("storage").toFile()
    try {
        val book = f.book(dir)
        for (id in listOf(4330373, 8860773, 84245778, 6778596)) f.call(book, "put", f.run(world, id))
        f.choose(book, 84245778, setOf(LEX), setOf("71"), setOf("72"))
        val file = File(dir, "4330373.json.gz")
        val text = f.static("ArtistBook", "read", file) as String
        check(file.length() * 4 < text.length) { "${file.length()} bytes for ${text.length}" }
        // Files of older versions are read, and replaced with the next result.
        val old = File(dir, "4330373.json").apply { writeText(text) }
        file.delete()
        check(f.call(f.book(dir), "page", "4330373") != null)
        f.call(book, "put", f.run(world, 4330373))
        check(!old.exists() && file.exists())

        f.call(book, "put", f.run(world, 84245778, f.get(f.call(book, "entry", "84245778")!!, "choice")))
        f.call(book, "forgetOld", listOf("8860773"), NOW + 200 * DAY)
        check((f.call(book, "size") as Int) == 2) { "followed ones and choices are kept" }
        for (id in listOf(4330373, 6778596)) f.call(book, "put", f.run(world, id))

        f.call(book, "clear", false)
        check(dir.list()!!.toList() == listOf("index.json") && f.call(book, "size") == 1) { "only the choice is left: ${dir.list()!!.toList()}" }
        val choice = f.get(f.call(f.book(dir), "entry", "84245778")!!, "choice")!!
        check(f.get(choice, "shownSongs") == setOf("71") && f.get(choice, "hiddenSongs") == setOf("72"))
        check(f.get(choice, "shown") == setOf(LEX) && f.call(book, "isDue", "84245778", NOW) == true && f.call(book, "page", "84245778") == null)
        check((f.call(book, "list") as List<*>).map { f.get(it!!, "artistId") } == listOf("84245778")) { "the choice can still be seen" }
        check(f.call(book, "put", f.run(world, 84245778, choice)) == true && f.state(book, 84245778) == "CORRECTED") { "found again, without asking" }
        f.call(book, "clear", true)
        check(f.call(book, "size") == 0 && f.call(f.book(dir), "size") == 0)
    } finally {
        dir.deleteRecursively()
    }
}

private fun testSearch(f: Finder) {
    fun artist(id: Int, name: String) = """{"id":$id,"name":"$name","popularity":5}"""
    val search = f.search()
    val same = Function<Map<String, String>, Map<String, String>> { ids -> if ("24728914" in ids) (ids.keys intersect setOf("84245778", "4001608")).associateWith { "24728914" } else emptyMap() }
    val base = "https://api.tidal.com/v2/search/?query=lex&limit=5&types=ARTISTS"
    val list = listOf(artist(84245778, "Lex"), artist(1, "Lexa"), artist(24728914, "LEX"), artist(4001608, "LEX"), artist(2, "Lex Luger"))
    val top = """[{"type":"ARTISTS","value":${list[0]}},{"type":"TRACKS","value":{"id":24728914,"title":"x","artists":[${list[0]},${list[2]}]}},{"type":"ARTISTS","value":${list[2]}}]"""
    val answer = """{"artists":{"limit":5,"offset":0,"totalNumberOfItems":9,"items":[${list.joinToString(",")}]},"tracks":{"items":[{"id":4001608,"artists":[${list[0]},${list[3]}]}]},"topHits":$top}"""
    val out = f.call(search, "rewrite", "$base&offset=0", answer, same) as String
    fun count(text: String, id: Int) = Regex("\"id\":$id,\"name\"").findAll(text).count()
    val artists = out.substringBefore("\"tracks\":{")
    check(count(artists, 24728914) == 1 && count(artists, 84245778) == 0 && count(artists, 4001608) == 0 && count(artists, 1) == 1 && count(artists, 2) == 1) { out }
    check(artists.indexOf("24728914") < artists.indexOf("Lexa")) { "takes the first place" }
    check(count(out.substringAfter("\"tracks\":{"), 84245778) == 2 && count(out.substringAfter("\"tracks\":{"), 4001608) == 1) { "songs keep their artists: $out" }
    val hits = out.substringAfter("\"topHits\":")
    check(Regex("\"type\":\"ARTISTS\"").findAll(hits).count() == 1 && Regex("\"type\":\"TRACKS\"").findAll(hits).count() == 1) { "only artists are merged: $hits" }
    check(f.call(search, "next", "$base&offset=3") == "$base&offset=5") { "the app received 3 of 5" }
    check(f.call(search, "next", "$base&offset=5") == "$base&offset=5" && f.call(search, "next", "$base&offset=0") == "$base&offset=0")
    check(f.call(search, "next", "https://api.tidal.com/v2/search/?query=other&offset=3") == "https://api.tidal.com/v2/search/?query=other&offset=3")
    check(f.call(search, "rewrite", "$base&offset=5", """{"artists":{"items":[${artist(3, "A")},${artist(4, "B")}]}}""", same) == null)
    check(f.call(search, "next", "$base&offset=5") == "$base&offset=7") { "and 2 more" }
    check(f.call(search, "rewrite", "$base&offset=0", """{"artists":[],"x":{"items":3}}""", same) == null)
    fun meant(typed: String, json: String = answer) = f.static("ArtistSearch", "meant", base.replace("lex", typed), json)
    check(meant("lex") == "84245778" && meant("LEX+") == "84245778" && meant("lex%20luger") == "2" && meant("%CE%BB%CE%B5%CE%BE") == "84245778") { "the first one with exactly this name" }
    check(meant("le") == null && meant("lex+l") == null && meant("l", """{"artists":{"items":[${artist(9, "L")}]}}""") == null && meant("x", "{}") == null && meant("%zz") == null)
    check(f.static("ArtistSearch", "meant", "https://api.tidal.com/v2/search/?types=ARTISTS", answer) == null)
    check(meant("lex", """{"topHits":[{"type":"TRACKS","value":{"id":5,"name":"LEX"}},{"type":"ARTISTS","value":${artist(6, "Lex")}}]}""") == "6") { "also in a mixed list, but only artists" }
    for ((address, wanted) in listOf(base to true, "https://api.tidal.com/v1/search?query=a" to true, "https://api.tidal.com/v1/search/top-hits?query=a" to true, "https://api.tidal.com/v1/searches?x" to false, "https://api.tidal.com/v2/artist/1?q=/search" to false)) {
        check(f.static("ArtistSearch", "isSearch", address) == wanted) { address }
    }
}

/** The whole way: three profiles of one artist, checked one after the other. */
@Suppress("UNCHECKED_CAST")
private fun testNamesakes(f: Finder) {
    val dir = Files.createTempDirectory("namesakes").toFile()
    try {
        val book = f.book(dir)
        val followed = listOf("24728914")
        val w = world.withThirdLex()
        fun check(id: Int) = f.call(book, "put", checkNotNull(f.run(w.apply { namesakes = { name -> f.call(book, "namesakes", "$id", name, followed) as List<Any?> } }, id,
            f.call(book, "entry", "$id")?.let { f.get(it, "choice") })))
        fun again() = (f.call(book, "toCheckAgain") as List<*>).toSet()
        check(4001608)
        check(f.state(book, 4001608) == "MIXED" && again().isEmpty())
        check(24728914)
        check(again() == setOf("4001608")) { "now it is known who he is" }
        check(check(4001608) == true && f.state(book, 4001608) == "CORRECTED")
        check(again() == setOf("24728914")) { "and the other one can get his guest songs" }
        check(f.call(book, "hasEverything", "24728914") == ("4001608" in (f.get(f.call(book, "entry", "24728914")!!, "related") as Set<*>) + (f.get(f.call(book, "entry", "24728914")!!, "aliases") as Set<*>)))
        check(24728914)
        check(again().isEmpty()) { "but this must come to an end: ${again()}" }
        check(84245778)
        check(f.state(book, 84245778) == "CORRECTED") { "decided by the followed profile" }
        var rounds = 0
        while (again().isNotEmpty()) { again().forEach { check((it as String).toInt()) }; check(++rounds < 3) }

        val all = mapOf("1" to "Lexa", "84245778" to "Lex", "4001608" to "LEX", "24728914" to "LEX")
        check(f.call(book, "duplicates", all, followed) == mapOf("84245778" to "24728914", "4001608" to "24728914"))
        check((f.call(book, "listByArtist") as List<*>).map { (it as List<*>).size } == listOf(3))
        check(f.call(book, "mentionsDuplicates", """{"id":84245778,"x":{"id":4001608}}""") == true && f.call(book, "mentionsDuplicates", """{"id":84245778}""") == false)
        // One profile stands for all three: the followed one, or else the one with the least to hide.
        fun home(id: Int, follows: List<String> = followed) = f.call(book, "homeOf", "$id", follows)
        check(listOf(4001608, 84245778, 24728914).map { home(it) }.toSet() == setOf("24728914") && home(5) == "5")
        check(home(24728914, emptyList()) == "24728914" && home(4001608, listOf("4001608")) == "4001608" && home(24728914, listOf("84245778")) == "84245778")
        fun ready(id: Int, of: Any = book) = f.call(of, "hasEverything", "$id") as Boolean
        check(ready(24728914) && !ready(5))
        f.call(book, "recheckAll")
        check(ready(24728914) && f.call(book, "isDue", "24728914", NOW) == true) { "it can stand for the others while it is checked again" }
        val late = Files.createTempDirectory("late").toFile()
        try {
            // The main profile is checked first, and what the others have is not included yet.
            val young = f.book(late)
            f.call(young, "put", f.run(World(world.artists, world.profiles), 24728914).also { found -> listOf("aliases", "related").forEach { (f.get(found!!, it) as MutableCollection<*>).clear() } })
            check(ready(24728914, young))
            f.call(young, "put", f.run(world.withThirdLex().apply { namesakes = { name -> f.call(young, "namesakes", "4001608", name, followed) as List<Any?> } }, 4001608))
            check(!ready(24728914, young) && !ready(24728914, f.book(late))) { "so it has to wait, also after a restart" }
            check(f.get(f.call(young, "entry", "24728914")!!, "complete") == true && f.call(young, "isUnfinished", "24728914") == true) { "and is worth mobile data" }
            f.call(young, "recheckAll")
            check(!ready(24728914, young))
            f.call(young, "put", f.run(World(world.artists, world.profiles), 24728914))
            check(ready(24728914, young))
        } finally {
            late.deleteRecursively()
        }
        val sizes = f.call(book, "sizes") as List<Map.Entry<String, Long>>
        check(sizes.map { it.key }.toSet() == setOf("LEX", "Lex") && sizes.sumOf { it.value } == dir.listFiles()!!.filter { it.name.endsWith(".gz") }.sumOf { it.length() } && sizes[0].value >= sizes[1].value) { "$sizes" }
        // A profile that nobody has opened yet, but that turned out to be his while checking another one.
        val dirs = Files.createTempDirectory("aliases").toFile()
        try {
            val lone = f.book(dirs)
            val found = checkNotNull(f.run(World(world.artists, world.profiles), 24728914))
            (f.get(found, "aliases") as MutableCollection<Any?>).apply { clear(); add("777") }
            (f.get(found, "related") as MutableCollection<Any?>).apply { clear(); add("888"); add("84245778") }
            f.call(lone, "put", found)
            check(f.call(lone, "relatedUnknown") == listOf("888", "84245778"))
            f.call(lone, "put", f.run(World(world.artists, world.profiles), 84245778))
            for (b in listOf(lone, f.book(dirs))) {
                check(f.call(b, "homeOf", "777", emptyList<String>()) == "24728914" && f.call(b, "homeOf", "888", emptyList<String>()) == "888")
                check(f.call(b, "duplicates", mapOf("777" to "LEX", "5" to "LEX", "24728914" to "LEX"), emptyList<String>()) == mapOf("777" to "24728914"))
                check(f.call(b, "mentionsDuplicates", """{"id":777,"x":{"id":24728914}}""") == true && f.call(b, "mentionsDuplicates", """{"id":777,"x":{"id":888}}""") == false)
                check(f.call(b, "relatedUnknown") == listOf("888"))
            }
            f.choose(lone, 84245778, setOf(LEX))
            check(f.call(lone, "homeOf", "84245778", emptyList<String>()) == "24728914" && f.call(lone, "isDue", "24728914", NOW) == true && f.call(lone, "hasEverything", "24728914") == true) { "its songs were on the main profile before anybody chose" }
        } finally {
            dirs.deleteRecursively()
        }
        // Another of the 29 is chosen: no longer the same artist.
        f.choose(book, 4001608, setOf("1438473292"))
        check(f.call(book, "duplicates", all, followed) == mapOf("84245778" to "24728914"))
        check(home(4001608) == "4001608" && home(84245778) == "24728914")
        // Back again: something to see at once, before the rest has been loaded.
        f.choose(book, 4001608, setOf(LEX))
        check(home(4001608) == "24728914" && f.call(book, "isDue", "24728914", NOW) == true) { "it is his again, and the main profile is checked for what is new" }
        check((f.get(f.call(book, "page", "4001608")!!, "albums") as List<*>).isNotEmpty())
        val same = mapOf("84245778" to "24728914", "4001608" to "24728914")
        check(f.call(f.book(dir), "duplicates", all, followed) == same) { "survives a restart" }
        // Written by the version before, which did not say whose page it is.
        val index = File(dir, "index.json")
        val old = index.readText().replace(Regex("\"method\":[0-9]+"), "\"method\":2").replace(Regex("\"artists\":\\[(\"[0-9]+\",?)*],\"certain\":(true|false),"), "")
        check("certain" !in old) { old }
        index.writeText(old)
        val updated = f.book(dir)
        check(f.call(updated, "duplicates", all, followed) == same && (f.call(updated, "toCheckAgain") as List<*>).size == 3) { "known at once after an update" }
    } finally {
        dir.deleteRecursively()
    }
}

private fun testBook(f: Finder) {
    val dir = Files.createTempDirectory("artistbook").toFile()
    try {
        var book = f.book(dir)
        fun due(id: Int, at: Long) = f.call(book, "isDue", "$id", at) as Boolean
        fun page(id: Int) = f.call(book, "page", "$id")
        check(due(4330373, NOW) && page(4330373) == null)
        check(f.call(book, "put", f.run(world, 4330373)) == true) { "a first correction is news" }
        check(f.call(book, "put", f.run(world, 4330373)) == false) { "the same result again is not" }
        check(f.call(book, "put", f.run(world, 8860773)) == false) { "nor is a page that was fine all along" }
        check(f.call(book, "put", f.run(world, 6778596)) == false)
        check(f.call(book, "put", f.run(world, 84245778)) == true) { "a question is news" }
        check(f.state(book, 84245778) == "MIXED" && page(84245778) == null) { "nothing changes before the choice" }

        book = f.book(dir)
        check(f.state(book, 4330373) == "CORRECTED" && f.state(book, 8860773) == "FINE" && f.state(book, 84245778) == "MIXED") { "must survive a restart" }
        check(page(4330373) != null && page(8860773) == null)
        check(!due(4330373, NOW + 13 * DAY) && due(4330373, NOW + 15 * DAY) && !due(8860773, NOW + 20 * DAY) && due(8860773, NOW + 31 * DAY))
        check(dir.listFiles()!!.map { it.name }.toSet() == setOf("index.json", "4330373.json.gz", "84245778.json.gz", "8860773.json.gz")) { "no files for pages that are fine: ${dir.list()!!.toList()}" }

        check(f.choose(book, 84245778, setOf("1459892789")) == true)
        check(f.state(book, 84245778) == "CORRECTED" && page(84245778) != null) { "the choice must work at once" }
        check(due(84245778, NOW)) { "and be completed with the next opening" }
        book = f.book(dir)
        val choice = f.get(f.call(book, "entry", "84245778")!!, "choice")!!
        check(f.get(choice, "shown") == setOf("1459892789") && f.get(choice, "hidden") == setOf("994263197", "1805742269"))
        check(f.call(book, "put", f.run(world, 84245778, choice)) == true && f.state(book, 84245778) == "CORRECTED")
        check(f.added(f.call(book, "finding", "84245778")!!).size == 4)

        // A bad connection must not undo a good result.
        val gaps = World(world.artists, world.profiles).apply { appleCallsLeft = 1 }
        check(f.call(book, "put", f.run(gaps, 4330373, at = NOW + 4 * DAY)) == false && page(4330373) != null)
        check(f.call(book, "put", f.run(World(world.artists, world.profiles).apply { appleCallsLeft = 1 }, 8860773, at = NOW + 31 * DAY)) == false)
        check(f.get(f.call(book, "entry", "8860773")!!, "complete") == true && !due(8860773, NOW + 31 * DAY) && due(8860773, NOW + 31 * DAY + DAY / 90)) { "nor one that found nothing to correct" }
        check(!due(4330373, NOW + 4 * DAY) && !due(4330373, NOW + 4 * DAY + DAY / 144) && due(4330373, NOW + 4 * DAY + DAY / 90)) { "but try again after a quarter of an hour" }

        // On mobile data only what nobody has looked at, or what has gaps.
        fun unfinished(id: Int, b: Any = book) = f.call(b, "isUnfinished", "$id") as Boolean
        val road = f.book(File(dir, "road"))
        check(unfinished(6778596, road) && f.call(road, "put", f.run(World(world.artists, world.profiles).apply { appleCallsLeft = 1 }, 6778596)) != null && unfinished(6778596, road))
        check(!(f.call(road, "isDueAhead", "6778596", NOW + DAY / 5) as Boolean) && f.call(road, "isDueAhead", "6778596", NOW + DAY / 3) as Boolean) { "gaps are filled the same day" }
        f.call(road, "put", f.run(world, 6778596))
        f.call(road, "put", f.run(world, 84245778))
        f.call(road, "recheckAll")
        check(!unfinished(6778596, road) && !unfinished(84245778, road)) { "checking everybody again can wait for Wi-Fi" }
        f.choose(road, 84245778, setOf("1459892789"))
        check(unfinished(84245778, road)) { "a choice has to be completed" }
        File(dir, "road").deleteRecursively()

        // This version only decides differently about pages on which something was hidden.
        val now = File(dir, "index.json").readText()
        File(dir, "index.json").writeText(now.replace(Regex("\"method\":[0-9]+"), "\"method\":8"))
        check((f.call(f.book(dir), "toCheckAgain") as List<*>).toSet() == setOf("4330373", "8860773", "84245778")) { "${f.call(f.book(dir), "toCheckAgain")}" }
        File(dir, "index.json").writeText(now.replace(Regex("\"method\":[0-9]+"), "\"method\":7"))
        check((f.call(f.book(dir), "toCheckAgain") as List<*>).size == 4)
        File(dir, "index.json").writeText(now)

        // Results from before the last improvement are used until they have been checked again.
        val index = File(dir, "index.json")
        index.writeText(index.readText().replace(Regex("\"method\":[0-9]+,"), "").replace(Regex(",\"rejected\":\\[[^]]*]"), "").also { check("rejected" !in it && "method" !in it) { it } })
        book = f.book(dir)
        check(due(4330373, NOW + 4 * DAY) && due(6778596, NOW + 4 * DAY) && page(4330373) != null && page(84245778) != null)
        check(f.call(book, "put", f.run(world, 84245778, f.get(f.call(book, "entry", "84245778")!!, "choice"))) == false) { "an old choice still means the same" }
        check(!(f.call(book, "isDueAhead", "4330373", NOW) as Boolean) || due(4330373, NOW))

        fun again() = (f.call(book, "toCheckAgain") as List<*>).toSet()
        val known = f.call(book, "size") as Int
        check(again().size < known)
        f.call(book, "recheckAll")
        check(f.call(book, "put", f.run(gaps.apply { appleCallsLeft = 1 }, 4330373, at = NOW + 9 * DAY)) == false && page(4330373) != null && "4330373" in again()) { "waiting to be checked again, and no connection: it still waits" }
        check(f.get(f.call(book, "entry", "4330373")!!, "complete") == true)
        check(f.call(book, "size") == known && again().size == known) { "everyone is checked again: ${again()} of $known" }
        f.call(book, "put", f.run(world, 6778596))
        check("6778596" !in again() && again().size == known - 1)
        check(due(4330373, NOW) && due(8860773, NOW) && page(84245778) != null) { "choices stay" }
        @Suppress("UNCHECKED_CAST")
        val list = (f.call(book, "list") as List<Any>).map { f.get(it, "artistId") as String }
        check(list.toSet() == setOf("4330373", "84245778", "8860773")) { "corrected or doubtful artists can be changed in the settings: $list" }
        File(dir, "index.json").writeText("{broken")
        book = f.book(dir)
        check(due(4330373, NOW) && page(4330373) == null) { "a damaged index only means looking again" }
    } finally {
        dir.deleteRecursively()
    }
}

private fun testLibrary(f: Finder) {
    val file = Files.createTempFile("library", ".json").toFile().apply { delete() }
    try {
        val session = """{"sessionId":"x","userId":42,"countryCode":"GR"}"""
        val calls = mutableListOf<String>()
        fun tidal(vararg answers: Pair<String, String?>) = Function<String, String?> { url -> calls += url; answers.firstOrNull { it.first in url }?.second }
        fun refresh(library: Any, get: Function<String, String?>, at: Long) = f.call(library, "refresh", get, at) as Boolean

        val library = f.library(file)
        check(f.call(library, "isDue", NOW) == true && !refresh(library, tidal(), NOW) && !refresh(library, tidal("sessions" to "<html>"), NOW))
        calls.clear()
        check(refresh(library, tidal("sessions" to session, "favorites/ids" to """{"TRACK":["5","6"],"ARTIST":["84245778",12],"ALBUM":[7],"PLAYLIST":["a-b"]}"""), NOW))
        check(calls == listOf("https://api.tidal.com/v1/sessions", "https://api.tidal.com/v1/users/42/favorites/ids?countryCode=GR")) { "$calls" }
        val again = f.library(file).also { f.call(it, "load") }
        for (l in listOf(library, again)) {
            check(f.call(l, "artists") == listOf("84245778", "12") && f.call(l, "country") == "gr" && f.call(l, "isDue", NOW + DAY / 2) == false && f.call(l, "isDue", NOW + DAY) == true)
        }
        val saved = f.call(again, "saved")!!
        check(f.get(saved, "albums") == setOf("7") && f.get(saved, "tracks") == setOf("5", "6"))

        // Without the short list: page by page.
        fun page(from: Int, n: Int) = """{"totalNumberOfItems":130,"items":[${(from until from + n).joinToString(",") { """{"created":"x","item":{"id":${1000 + it},"name":"A"}}""" }}]}"""
        check(refresh(library, tidal("sessions" to session, "offset=0" to page(0, 100), "offset=100" to page(100, 30)), NOW))
        check((f.call(library, "artists") as List<*>).size == 130)
        check(!refresh(library, tidal("sessions" to session), NOW + DAY) && (f.call(library, "artists") as List<*>).size == 130) { "what is known must stay" }
    } finally {
        file.delete()
    }
}
