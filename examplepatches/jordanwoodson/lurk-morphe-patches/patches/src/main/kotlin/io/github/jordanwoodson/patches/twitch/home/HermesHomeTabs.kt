package io.github.jordanwoodson.patches.twitch.home

import app.morphe.patcher.patch.PatchException
import io.github.jordanwoodson.patches.twitch.clips.feedTabModel
import io.github.jordanwoodson.patches.twitch.clips.pagerChildren
import io.github.jordanwoodson.patches.twitch.shared.HermesBundle
import io.github.jordanwoodson.patches.twitch.shared.HermesFunction
import io.github.jordanwoodson.patches.twitch.shared.hex

internal const val HIDE_LIVE_TAB = "hide_home_live"

/**
 * RN Home's tabs are positions: Following 0, Live 1, Clips 2, in the tab row (useFeedTabs), the pager's pages
 * (DiscoveryFeedContent's children array), FEED_TAB_INDEX and TABS, and the index comparisons of the feed. Hide Clips
 * drops the last position. Hiding Live removes the middle one, so Clips moves to 1: every structure loses its entry
 * 1 and every comparison with Clips' index compares with 1, while comparisons with Live's become false.
 *
 * Each structural edit removes entry 1 from whatever Hide Clips left (a length becomes its length minus one), on
 * bytes Hide Clips doesn't touch, so either switch works alone and with both on Home is Following only. Offsets,
 * registers and closures below are the compiler's for the supported version; every edit is checked by
 * HermesBundle.requireSafeEdit, and tests/twitch/HomeLiveTabProbe.kt runs the edited code in all four combinations.
 *
 * The added code reads and writes `length` by value (GetByVal, PutByValLoose), not by ID: an ID instruction's cache
 * index must be below the function's cache size, and index 255 is only the shared overflow entry of functions with
 * 256 entries. In a small function it reads and writes past the cache, which crashed the JS thread on a phone.
 */
internal fun HermesBundle.hideHomeLiveTab() {
    hideLiveTabIndex()
    hideLiveTabRow()
    hideLivePage()
    remapFeedIndexes()
    hideLiveButtons()
    hideLiveCover()
}

private fun fail(what: String): Nothing = throw PatchException("Twitch: unexpected $what for Hide Live tab")

private fun ByteArray.u32(at: Int) = (0..3).fold(0) { value, i -> value or ((this[at + i].toInt() and 255) shl (8 * i)) }

private fun addr32(value: Int) = ByteArray(4) { i -> (value ushr (8 * i)).toByte() }

private fun join(vararg parts: ByteArray) = parts.fold(ByteArray(0)) { all, part -> all + part }

/** A replacement of [size] bytes: [code], then Unreachable (0) after its last jump, which nothing reaches. */
private fun padded(code: ByteArray, size: Int, what: String): ByteArray {
    if (code.size > size) fail("$what (${code.size} bytes for $size)")
    return code.copyOf(size)
}

/**
 * `FEED_TAB_INDEX = {following: 0, live: 1, clips: 2}` is an object literal: a shape (its keys) and values. The shape
 * {following, clips}, which the bundle already has, reads the first two values: {following: 0, clips: 1}, and
 * `TABS = Object.keys(...)` becomes [following, clips]. Hide Clips then deletes clips: {following: 0}.
 */
private fun HermesBundle.hideLiveTabIndex() {
    val model = feedTabModel()
    // NewObjectWithBufferLong r5, shape, values; PutByIdLoose r2, r5, FEED_TAB_INDEX
    val store = find(model, hex("4a 02 05 00 ${id16("FEED_TAB_INDEX")}"))
    val literal = store - 10
    val body = model.body
    if (literal < 0 || body[literal].toInt() != 0x02 || body[literal + 1].toInt() != 5) fail("FEED_TAB_INDEX literal")
    val shape = body.u32(literal + 2)
    val values = body.u32(literal + 6)
    if (objectShapeKeys(shape) != listOf("following", "live", "clips") ||
        literalValues(values, 3).map { (it as? Number)?.toDouble() } != listOf(0.0, 1.0, 2.0)) {
        fail("FEED_TAB_INDEX keys or values")
    }
    val before = body.copyOfRange(literal, literal + 10)
    replaceAt(model, HIDE_LIVE_TAB, literal, before,
        join(byteArrayOf(0x02, 5), addr32(objectShape("following", "clips")), addr32(values)), defaultEnabled = false)
}

/**
 * useFeedTabs builds each tab object (label and memo cache) in its own block, then `[following, live, clips]` as
 * NewArray r3, 3 and three DefineOwnInDenseArray. The Live block becomes a jump past it, which leaves r6 (its object,
 * read only by the memo check and the array) undefined, and a stub in its bytes that the array's first two
 * definitions jump to: following at 0, clips at 1, then `length -= 1` (3 to 2, or 2 to 1 with Hide Clips' shorter
 * array), and on after the third definition, which Hide Clips owns. The memo cache keeps the shortened array.
 */
private fun HermesBundle.hideLiveTabRow() {
    val tabs = function("useFeedTabs")
    val array = find(tabs, hex("09 03 03 00 5a 03 07 00 5a 03 06 01 5a 03 05 02"))
    // Each block starts by comparing its label's cache entry: GetByIndex r2, r4, 4 (Live) and 8 (Clips).
    val live = find(tabs, hex("5e 02 04 04 d6 0a 02 05"))
    val clips = find(tabs, hex("5e 02 04 08 d6 0a 02 05"))
    if (clips - live !in 40..127 || array < clips) fail("useFeedTabs blocks")
    val stub = live + 4
    val code = join(
        hex("93 06"), // LoadConstUndefined r6
        byteArrayOf(0xaf.toByte(), (clips - (live + 2)).toByte()), // Jmp to the Clips block
        hex("5a 03 07 00 5a 03 05 01"), // DefineOwnInDenseArray r3, r7, 0; r3, r5, 1
        // r2 = "length"; r0 = r3[r2]; r0--; r3[r2] = r0 (r0 is a number register, free until the memo saves).
        hex("90 02 ${id16("length")} 5d 00 03 02 2f 00 00 60 03 02 00"),
        hex("b0"), addr32(array + 16 - (stub + 23)), // JmpLong past the array's third definition
    )
    replaceAt(tabs, HIDE_LIVE_TAB, live, tabs.body.copyOfRange(live, clips), padded(code, clips - live, "tab row stub"),
        defaultEnabled = false)
    replaceAt(tabs, HIDE_LIVE_TAB, array + 4, tabs.body.copyOfRange(array + 4, array + 12),
        padded(join(hex("b0"), addr32(stub - (array + 4))), 8, "tab row jump"), defaultEnabled = false)
}

/**
 * DiscoveryFeedContent's pager children ([pagerChildren]): the Following page at 0, the Live page at 1, the Clips
 * page at 2, then the pager's props. The Live page's code becomes a stub: the two values it leaves for the Clips page
 * ("#000000" and "light", each in the register the Live page loads it into), `length -= 1`, and a jump to the Clips
 * page, whose first instruction is Hide Clips' jump to the props. The Clips page is defined at 1 (DefineOwnByIndex,
 * which doesn't need the array dense). The stub's scratch registers are the two each page writes before reading:
 * the page's value register and the one its component is read into.
 */
private fun HermesBundle.hideLivePage() {
    val content = function("DiscoveryFeedContent")
    val pager = pagerChildren(content)
    val body = content.body
    val live = pager.live
    val second = pager.second
    fun u8(at: Int) = body[at].toInt() and 255
    // The Live page starts: GetByIdShort jsx; GetByIndex value; Call2 value; GetById component, value, ThemeRegion.
    if (u8(live + 5) != 0x5e || u8(live + 6) != pager.value || u8(live + 9) != 0x6e || u8(live + 10) != pager.value ||
        u8(live + 14) != 0x45 || u8(live + 16) != pager.value) fail("Live page start")
    val array = "%02x".format(pager.array)
    val value = "%02x".format(pager.value)
    val component = "%02x".format(u8(live + 15))
    // The Clips page starts the same way, so it writes both scratch registers before it reads them.
    val clips = pager.clips
    if (u8(clips + 5) != 0x5e || u8(clips + 6) != pager.value || u8(clips + 14) != 0x45 || u8(clips + 15) != u8(live + 15)) {
        fail("Clips page start")
    }
    val blackAt = findWild(content, "91 ?? " + addr32(stringId("#000000")).joinToString(" ") { "%02x".format(it.toInt() and 255) })
    val lightAt = findWild(content, "90 ?? ${id16("light")}")
    if (blackAt !in live until second || lightAt !in live until second) fail("Live page values")
    val black = body.copyOfRange(blackAt, blackAt + 6)
    val light = body.copyOfRange(lightAt, lightAt + 4)
    val code = join(black, light,
        // value = "length"; component = array[value]; component--; array[value] = component
        hex("90 $value ${id16("length")} 5d $component $array $value 2f $component $component 60 $array $value $component"),
        hex("b0"), addr32(clips - (live + 25)), // JmpLong to the Clips page (Hide Clips: to the props)
    )
    if (code.size != 30) fail("pager stub size")
    replaceAt(content, HIDE_LIVE_TAB, live, body.copyOfRange(live, second), padded(code, second - live, "pager stub"),
        defaultEnabled = false)
    replaceAt(content, HIDE_LIVE_TAB, pager.third, hex("5a $array $value 02"), hex("58 $array $value 01"), defaultEnabled = false)
}

/**
 * Clips' index (2) becomes 1; Live's (1) matches nothing. In DiscoveryFeedContent activeIndex has a register and an
 * environment slot of its own, both read from the code; r0 holds 2 and r1 holds 1 where the edits need them.
 * Since 32.3.0 a page's index also picks its theme ([pageThemes]).
 */
private fun HermesBundle.remapFeedIndexes() {
    val content = function("DiscoveryFeedContent")
    val body = content.body
    fun u8(at: Int) = body[at].toInt() and 255
    fun reg(value: Int) = "%02x".format(value)
    // clipsActive = activeIndex === 2 (r0 holds 2), a value that depends on it stored to the environment, then
    // liveActive = activeIndex === 1 with r1 = 1 loaded in between. Loading r1 first makes room:
    // clipsActive = activeIndex === 1, liveActive = false; r1 still ends up 1.
    val flags = activeTabFlags(content)
    val active = flags.at
    val activeIndex = reg(flags.index)
    replaceAt(content, HIDE_LIVE_TAB, active, body.copyOfRange(active, active + 30),
        join(hex("8b 01 01 17 ${reg(flags.clipsActive)} $activeIndex 01"), body.copyOfRange(active + 4, active + 23),
            hex("96 ${reg(flags.liveActive)} 96 ${reg(flags.liveActive)}")), defaultEnabled = false)
    // `flag && activeIndex === 1` (free scrolling on Live, and whether Live's chips row is the one on screen): each
    // loads r1 = 1 itself. The comparison becomes false.
    liveOnlyChecks(content, flags).forEach { at ->
        val flag = reg(u8(at + 4))
        replaceAt(content, HIDE_LIVE_TAB, at + 3, body.copyOfRange(at + 3, at + 7), hex("96 $flag 96 $flag"), defaultEnabled = false)
    }
    // useState(initialIndex === 2) (the Clips page mounted) and `activeIndex !== 2`, both after liveActive loaded
    // r1 = 1 and before anything reloads it: compare with r1.
    clipsIndexChecks(content, flags).forEach { at ->
        val compare = body.copyOfRange(at, at + 4)
        replaceAt(content, HIDE_LIVE_TAB, at, compare, compare.copyOf().also { it[3] = 1 }, defaultEnabled = false)
    }

    // Closures comparing activeIndex or a visible page with 2: LoadConstUInt8 2 becomes 1.
    clipsIndexLoads(content, flags).forEach { (function, offset) ->
        val load = function.body.copyOfRange(offset, offset + 3)
        if (load[0].toInt() and 255 != 0x8b || load[2].toInt() != 2) fail("Clips index load")
        replaceAt(function, HIDE_LIVE_TAB, offset, load, byteArrayOf(load[0], load[1], 1), defaultEnabled = false)
    }

    // The dark video test's `index === 2` is Clips: it compares with 1, and the Clips page's theme asks it with r1.
    val themes = pageThemes(content, flags)
    replaceAt(themes.test, HIDE_LIVE_TAB, themes.clipsIndex, hex("8b 00 02"), hex("8b 00 01"), defaultEnabled = false)
    val call = body.copyOfRange(themes.clipsPage, themes.clipsPage + 5)
    replaceAt(content, HIDE_LIVE_TAB, themes.clipsPage, call, call.copyOf().also { it[4] = 1 }, defaultEnabled = false)

    remapFeedData()
}

/**
 * DiscoveryFeedContent's `clipsActive = activeIndex === 2` at [at] (r0 holds 2), into [clipsActive], and 26 bytes on
 * `liveActive = activeIndex === 1` into [liveActive], with r1 = 1 loaded just before it. [index] is activeIndex's
 * register.
 */
internal class ActiveTabFlags(val at: Int, val clipsActive: Int, val index: Int, val liveActive: Int) {
    /** From here r1 holds 1, which the later index comparisons rely on. */
    val oneLoaded get() = at + 26
}

internal fun HermesBundle.activeTabFlags(content: HermesFunction): ActiveTabFlags {
    val body = content.body
    fun u8(at: Int) = body[at].toInt() and 255
    val active = findWild(content, "17 ?? ?? 00 10 ?? ?? b3 06 ?? 10 ?? ?? b3 06 ?? 10 ?? ?? 37 ?? ?? ?? 8b 01 01 17 ?? ?? 01")
    val clipsActive = u8(active + 1)
    val index = u8(active + 2)
    if (u8(active + 9) != clipsActive || u8(active + 28) != index) fail("active tab flags")
    return ActiveTabFlags(active, clipsActive, index, u8(active + 27))
}

/**
 * DiscoveryFeedContent's two `flag && activeIndex === 1`: each `LoadConstUInt8 r1, 1; StrictEq flag, activeIndex, r1`,
 * the comparison three bytes in.
 */
internal fun HermesBundle.liveOnlyChecks(content: HermesFunction, flags: ActiveTabFlags): List<Int> {
    val liveOnly = findAllWild(content, "8b 01 01 17 ?? %02x 01".format(flags.index)).filter { it != flags.at + 23 }
    if (liveOnly.size != 2) fail("${liveOnly.size} Live tab checks")
    return liveOnly
}

/**
 * DiscoveryFeedContent's comparisons with Clips' index in r0 that come after [ActiveTabFlags.oneLoaded], with r1
 * not reloaded in between: `StrictEq mounted, initialIndex, r0` (useState's argument) and
 * `StrictNeq notClips, activeIndex, r0`.
 */
internal fun HermesBundle.clipsIndexChecks(content: HermesFunction, flags: ActiveTabFlags): List<Int> {
    val body = content.body
    fun u8(at: Int) = body[at].toInt() and 255
    val mounted = findWild(content, "17 ?? ?? 00 6e ?? ?? ?? ??")
    if (u8(mounted + 8) != u8(mounted + 1)) fail("Clips page mount")
    val notClips = findWild(content, "19 ?? %02x 00".format(flags.index))
    return listOf(mounted, notClips).onEach { at ->
        if (at < flags.at + 30) fail("index comparison before r1 holds 1")
        requireConstantKept(content, 1, flags.oneLoaded, at, "Hide Live tab")
    }
}

/**
 * The page themes (since 32.3.0): [test] is DiscoveryFeedContent's closure `index => showsDarkVideoFeed({
 * lightModeEnabled, isLoggedIn, isFollowingTab: index === 0, isClipsTab: index === 2})`, with the `LoadConstUInt8 r0, 2`
 * at [clipsIndex]. The component asks it for the index the screen's chrome follows (the page nearest while the pager
 * moves, else activeIndex) and, behind a memo check each, for the three pages in turn, at [pages]: `Call2 dark, test,
 * this, index`, the index in the register that holds 0, then r1 and r0.
 */
internal class PageThemes(val test: HermesFunction, val clipsIndex: Int, val register: Int, val pages: List<Int>) {
    /** The Clips page's call, which passes r0. */
    val clipsPage get() = pages[2]
}

internal fun HermesBundle.pageThemes(content: HermesFunction, flags: ActiveTabFlags): PageThemes {
    val (test, literal) = functionsWith("02 03 ?? ?? ?? ?? ?? ?? ?? ?? 3b 07 06 ?? 52 03 07 00 3b 06 06 ?? 52 03 06 01 " +
        "97 00 17 02 05 00 52 03 02 02 8b 00 02 17 02 05 00 52 03 02 03 6e 03 04 01 03 76 03").singleOrNull() ?: fail("dark video test")
    val code = test.body
    if (literal + 54 != code.size || test.id > 65535 || find(test, hex("89 05 01")) != 3 ||
        find(test, hex("45 04 03 00 ${id16("showsDarkVideoFeed")}")) != literal - 6 ||
        objectShapeKeys(code.u32(literal + 2)) != listOf("lightModeEnabled", "isLoggedIn", "isFollowingTab", "isClipsTab")) {
        fail("dark video test's arguments")
    }
    val body = content.body
    fun u8(at: Int) = body[at].toInt() and 255
    if (u8(3) != 0x40) fail("function environment")
    // The closure, its three memo stores, then `Mov test, closure`.
    val made = findWild(content, "84 ?? %02x %02x %02x 8b ?? ?? 60 ?? ?? ?? 8b ?? ?? 60 ?? ?? ?? 8b ?? ?? 60 ?? ?? ?? 10 ?? ??"
        .format(u8(4), test.id and 255, test.id ushr 8))
    if (u8(made + 28) != u8(made + 1) || u8(made + 25) != u8(made + 1)) fail("dark video test's register")
    val register = u8(made + 27)
    // Each page's call follows its memo check, which ends comparing the cached test with this one.
    val pages = findAllWild(content, "d6 0a ?? %02x 5e ?? ?? ?? af ?? 6e ?? %02x ?? ??".format(register, register)).map { it + 10 }
    if (pages.size != 3 || pages[0] < made || pages.map { u8(it + 3) }.toSet().size != 1 ||
        u8(pages[0] + 4) in 0..1 || u8(pages[1] + 4) != 1 || u8(pages[2] + 4) != 0) fail("page theme calls")
    // r0 still holds Clips' index there and r1 Live's, as at the active tab flags.
    requireConstantKept(content, 0, flags.at, pages[2], "Hide Live tab")
    requireConstantKept(content, 1, flags.oneLoaded, pages[2], "Hide Live tab")
    return PageThemes(test, literal + 36, register, pages)
}

/** Where DiscoveryFeedContent stores activeIndex, fresh from useState, into its function environment. */
internal fun HermesBundle.activeIndexStore(content: HermesFunction, flags: ActiveTabFlags): Int {
    val body = content.body
    if ((body[3].toInt() and 255) != 0x40) fail("function environment")
    return findWild(content, "37 %02x ?? %02x".format(body[4].toInt() and 255, flags.index))
}

/** The slot of DiscoveryFeedContent's function environment that its closures read activeIndex from. */
internal fun HermesBundle.activeIndexSlot(content: HermesFunction, flags: ActiveTabFlags): Int =
    content.body[activeIndexStore(content, flags) + 2].toInt() and 255

/** The pager's visible pages callback, from `LoadParam last; LoadConstUInt8 r0, 2`, which mounts the Clips page. */
internal fun HermesBundle.clipsMount(): Pair<HermesFunction, Int> =
    functionsWith("89 05 02 8b 00 02 d6 ?? 05 00 45 05 04 ?? ${id16("clips")}").singleOrNull() ?: fail("Clips mount")

/**
 * DiscoveryFeedContent's closures that read activeIndex from its environment and compare it with 2, each with the
 * offset of its LoadFromEnvironment: the feed list's scroll handler, its paged-snap timeout and its scroll-end
 * handler on the Clips page.
 */
internal fun HermesBundle.activeIndexHandlers(content: HermesFunction, flags: ActiveTabFlags): List<Pair<HermesFunction, Int>> {
    val handlers = functionsWith("3b ?? ?? %02x 8b ?? 02 d6 ?? ?? ?? 3b".format(activeIndexSlot(content, flags)))
    if (handlers.size != 3) fail("${handlers.size} activeIndex handlers")
    handlers.forEach { (function, at) ->
        val code = function.body
        if (code[at + 9] != code[at + 1] || code[at + 10] != code[at + 5]) fail("activeIndex handler comparison")
    }
    return handlers
}

/**
 * useStoriesShelf's expand handler, which scrolls the feed list to the top except on the Clips page: it starts
 * `activeTab = environment[0]; LoadConstUInt8 r0, 2; StrictNeq r3, activeTab, r0`.
 */
internal fun HermesBundle.storiesShelfExpand(): Pair<HermesFunction, Int> =
    functionsWith("34 04 00 3b 05 04 00 8b 00 02 19 03 05 00 b3 ?? 03").singleOrNull() ?: fail("stories shelf scroll")

/** Every `LoadConstUInt8 register, 2` that a closure compares activeIndex or a visible page with: function and offset. */
internal fun HermesBundle.clipsIndexLoads(content: HermesFunction, flags: ActiveTabFlags): List<Pair<HermesFunction, Int>> =
    listOf(clipsMount().let { (function, at) -> function to at + 3 }) +
        activeIndexHandlers(content, flags).map { (function, at) -> function to at + 4 } +
        storiesShelfExpand().let { (function, at) -> function to at + 7 }

/**
 * The hooks DiscoveryFeedContent hands activeIndex to, which tell Live (1) and Clips (2) apart themselves.
 */
private fun HermesBundle.remapFeedData() {
    fun reg(value: Int) = "%02x".format(value)
    // useFeedData: `isClips = activeTab === 2` picks the Clips feed's location and its "clips" state instead of
    // Live's. r0 has to stay 2 (it is an argument and a memo slot later), and nothing holds 1 here, so with Clips at
    // 1 the test becomes `activeTab > false`, false being the register the hook has just loaded it into: true for 1,
    // false for 0 (Following).
    val data = function("useFeedData")
    val test = feedDataClipsTest(data)
    replaceAt(data, HIDE_LIVE_TAB, test.at, data.body.copyOfRange(test.at, test.at + 4),
        hex("1c ${reg(test.isClips)} ${reg(test.activeTab)} ${reg(test.no)}"), defaultEnabled = false)

    // useHeldSubfeeds(activeIndex, ...) keeps the chips row of the tab on screen: `isLive = activeIndex === 1`, then
    // `isLive || activeIndex === 2` and later `activeIndex !== 2`. isLive becomes false and both Clips tests compare
    // with the register that holds 1 (it is a memo slot number afterwards, so it keeps its value until the end).
    val held = function("useHeldSubfeeds")
    val tests = heldSubfeedsTests(held)
    val code = held.body
    replaceAt(held, HIDE_LIVE_TAB, tests.live + 3, code.copyOfRange(tests.live + 3, tests.live + 7),
        hex("96 ${reg(tests.isLive)} 96 ${reg(tests.isLive)}"), defaultEnabled = false)
    listOf(tests.live + 10, tests.later).forEach { at ->
        val jump = code.copyOfRange(at, at + 7)
        replaceAt(held, HIDE_LIVE_TAB, at, jump, jump.copyOf().also { it[6] = tests.one.toByte() }, defaultEnabled = false)
    }

    // useRealignLiveOnChipsToggle's effect starts `if (activeTab !== 1) return`: with Live gone it always returns.
    val effect = liveRealignEffect()
    val exit = 10 + effect.body[11] // JStrictNotEqual's target, the `return undefined`.
    if (exit - 7 !in 2..127) fail("Live realign effect's return")
    replaceAt(effect, HIDE_LIVE_TAB, 7, effect.body.copyOfRange(7, 14),
        padded(byteArrayOf(0xaf.toByte(), (exit - 7).toByte()), 7, "Live realign jump"), defaultEnabled = false)
}

/**
 * useFeedData's `StrictEq isClips, activeTab, two` at [at], after `LoadConstUInt8 two, 2`. [no] is a register the
 * hook has just loaded false into, which nothing in between writes.
 */
internal class FeedDataTest(val at: Int, val isClips: Int, val activeTab: Int, val no: Int)

internal fun HermesBundle.feedDataClipsTest(data: HermesFunction): FeedDataTest {
    val test = findWild(data, "96 ?? 96 ?? d4 ?? ?? ?? 10 ?? ?? 96 ?? d4 ?? ?? ?? 10 ?? ?? 8b ?? 02 17 ?? ?? ??")
    val feed = data.body
    fun d(at: Int) = feed[test + at].toInt() and 255
    val no = d(1)
    if (d(26) != d(21) || no in setOf(d(3), d(9), d(12), d(18), d(21), d(24))) fail("useFeedData's Clips test")
    findWild(data, "45 %02x ?? ?? ${id16("activeTab")}".format(d(25))) // The compared register is the activeTab prop.
    return FeedDataTest(test + 23, d(24), d(25), no)
}

/**
 * useHeldSubfeeds' tab tests: at [live] `LoadConstUInt8 one, 1; StrictEq isLive, index, one; JmpTrue isLive;
 * JStrictNotEqualLong index, two`, and at [later] `JStrictEqualLong index, two`. [one] keeps 1 between them.
 */
internal class HeldSubfeedsTests(val live: Int, val later: Int, val one: Int, val isLive: Int, val index: Int, val two: Int)

internal fun HermesBundle.heldSubfeedsTests(held: HermesFunction): HeldSubfeedsTests {
    val live = findWild(held, "8b ?? 01 17 ?? ?? ?? b1 ?? ?? d7 ?? ?? ?? ?? ?? ??")
    val code = held.body
    fun h(at: Int) = code[live + at].toInt() and 255
    val one = h(1)
    val isLive = h(4)
    val index = h(5)
    val two = h(16)
    if (h(6) != one || h(9) != isLive || h(15) != index || two == one) fail("useHeldSubfeeds' tab tests")
    val later = findWild(held, "d5 ?? ?? ?? ?? %02x %02x".format(index, two))
    if (later < live) fail("useHeldSubfeeds' second Clips test")
    requireConstantKept(held, one, live + 3, later, "Hide Live tab")
    return HeldSubfeedsTests(live, later, one, isLive, index, two)
}

/** useRealignLiveOnChipsToggle's effect, which starts `if (activeTab !== 1) return`, activeTab read from its environment. */
internal fun HermesBundle.liveRealignEffect(): HermesFunction {
    val realign = function("useRealignLiveOnChipsToggle")
    val (effect, at) = functionsWith("34 02 00 3b 03 02 ?? 8b 00 01 d6 ?? 03 00 3b 07 02 ??").singleOrNull()
        ?: fail("Live realign effect")
    if (at != 0 || effect.id > 65535 ||
        findAllWild(realign, "84 ?? ?? %02x %02x".format(effect.id and 255, effect.id ushr 8)).size != 1) fail("Live realign effect's owner")
    return effect
}

/**
 * Following's empty states offer buttons that open the Live tab (onNavigateToLive, `setActiveIndex(1)`): "Explore
 * Live" when no followed channel is live and "Let's Go!" when the account follows no one. Each is one element of its
 * parent's children array; that definition repeats the one before it instead, which leaves a hole React renders as
 * nothing. The callback itself selects Following (0).
 */
private fun HermesBundle.hideLiveButtons() {
    val following = function("FollowingTabContent")
    // "They'll be back!": the one four-entry array, with the Explore Live view last.
    val back = exploreLiveParent(following)
    val code = following.body
    replaceAt(following, HIDE_LIVE_TAB, back + 16, code.copyOfRange(back + 16, back + 20), code.copyOfRange(back + 8, back + 12),
        defaultEnabled = false)
    // The empty state: NewArray r23, 8 with the Let's Go! view (r16) at 5.
    replace(following, HIDE_LIVE_TAB, hex(LETS_GO_PARENT), hex("5a 17 11 04 5a 17 11 04 5a 17 0f 06"), defaultEnabled = false)
    // DiscoveryFeedContent's onNavigateToLive, which starts `setActiveIndex(1)`: a closure made in the component's
    // function environment.
    replaceAt(navigateToLive(), HIDE_LIVE_TAB, 7, hex("8b 00 01"), hex("8b 00 00"), defaultEnabled = false)
}

/** FollowingTabContent's "They'll be back!" children: `NewArray array, 4` and four definitions, Explore Live last. */
internal fun HermesBundle.exploreLiveParent(following: HermesFunction): Int {
    val back = findWild(following, "09 ?? 04 00 5a ?? ?? 00 5a ?? ?? 01 5a ?? ?? 02 5a ?? ?? 03")
    val code = following.body
    if ((1..4).any { code[back + 1 + 4 * it] != code[back + 1] }) fail("Explore Live's parent")
    return back
}

/** FollowingTabContent's empty state: the definitions of its children 4, 5 (the Let's Go! view) and 6 of eight, in r23. */
internal const val LETS_GO_PARENT = "5a 17 11 04 5a 17 10 05 5a 17 0f 06"

/**
 * DiscoveryFeedContent's onNavigateToLive: `setActiveIndex(1)` with `LoadConstUInt8 r0, 1` at 7, then (since 32.3.0)
 * a second state setter of the component called with null. 30 bytes.
 */
internal fun HermesBundle.navigateToLive(): HermesFunction {
    val content = function("DiscoveryFeedContent")
    if ((content.body[3].toInt() and 255) != 0x40) fail("function environment")
    val env = "%02x".format(content.body[4].toInt() and 255)
    return functionsWith("34 03 00 3b 04 03 ?? 8b 00 01 93 01 6e 04 04 01 00 3b 03 03 ?? 94 02 6e 03 03 01 02 76 01")
        .map { it.first }.singleOrNull {
        it.body.size == 30 && it.id <= 65535 &&
            findAllWild(content, "84 ?? $env %02x %02x".format(it.id and 255, it.id ushr 8)).size == 1
    } ?: fail("onNavigateToLive")
}

/**
 * The placeholder shown while the feed loads marks `FEED_TAB_INDEX[initialTab ?? "live"]` in its tab row, and a plain
 * launch passes initialTab "live". With Live gone that is no tab at all, so it marks following: the jump skips taking
 * initialTab (a requested Clips tab shows Following marked until the feed is there).
 */
private fun HermesBundle.hideLiveCover() {
    val cover = function("FeedCoverPlaceholder")
    val tab = coverTab(cover)
    val body = cover.body
    val name = "%02x".format(body[tab + 1].toInt() and 255)
    replaceAt(cover, HIDE_LIVE_TAB, tab, body.copyOfRange(tab, tab + 11),
        join(hex("90 $name ${id16("following")} af 07 00 00"), body.copyOfRange(tab + 8, tab + 11)), defaultEnabled = false)
}

/**
 * FeedCoverPlaceholder's `tab = initialTab ?? "live"`, 11 bytes: `LoadConstString tab, "live"; JStrictEqual +7,
 * initialTab, undefined; Mov tab, initialTab`.
 */
internal fun HermesBundle.coverTab(cover: HermesFunction): Int {
    val at = findWild(cover, "90 ?? ${id16("live")} d4 07 ?? ?? 10 ?? ??")
    val body = cover.body
    if (body[at + 9] != body[at + 1] || body[at + 10] != body[at + 6]) fail("loading placeholder's tab")
    findWild(cover, "45 %02x ?? ?? ${id16("initialTab")}".format(body[at + 6].toInt() and 255)) // The moved register is the prop.
    return at
}
