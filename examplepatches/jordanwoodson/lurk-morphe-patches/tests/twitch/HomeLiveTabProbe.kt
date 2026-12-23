package io.github.jordanwoodson.patches.twitch.home

import io.github.jordanwoodson.patches.twitch.clips.feedTabModel
import io.github.jordanwoodson.patches.twitch.clips.hideClipDiscoveryTabs
import io.github.jordanwoodson.patches.twitch.clips.pagerChildren
import io.github.jordanwoodson.patches.twitch.clips.verifyClipNavigation
import io.github.jordanwoodson.patches.twitch.shared.Element
import io.github.jordanwoodson.patches.twitch.shared.Env
import io.github.jordanwoodson.patches.twitch.shared.Fn
import io.github.jordanwoodson.patches.twitch.shared.HermesBundle
import io.github.jordanwoodson.patches.twitch.shared.HermesFunction
import io.github.jordanwoodson.patches.twitch.shared.HermesMachine
import io.github.jordanwoodson.patches.twitch.shared.Hole
import io.github.jordanwoodson.patches.twitch.shared.JsArray
import io.github.jordanwoodson.patches.twitch.shared.JsObject
import io.github.jordanwoodson.patches.twitch.shared.Opaque
import io.github.jordanwoodson.patches.twitch.shared.Undefined
import io.github.jordanwoodson.patches.twitch.shared.hex
import java.io.File

/**
 * Hide Live tab (issue 73) with Hide Clips, in all four combinations: HermesMachine runs the edited RN Home code of the
 * pinned stock bundle and [HomeTabs] checks that the tab row, the pages, the indexes and everything that compares one
 * agree on the tabs that are left. Every site is found the way the patch finds it (the finders in
 * home/HermesHomeTabs.kt and clips/HermesInterface.kt), or the function is run from its entry: the probe names no
 * offset, register, environment slot or module number of its own.
 *
 * Usage: HomeLiveTabProbeKt <stock index.android.bundle>
 */
fun main(args: Array<String>) {
    val stock = File(args[0]).readBytes()
    val bundle = HermesBundle(stock)
    bundle.hideClipDiscoveryTabs()
    bundle.hideHomeLiveTab()
    check(bundle.edits.map { it.key }.toSet() == setOf("hide_clips", HIDE_LIVE_TAB))
    check(bundle.edits.filter { it.key == HIDE_LIVE_TAB }.none { it.defaultEnabled }) { "Hide Live tab must default off" }
    bundle.edits.filter { it.key == HIDE_LIVE_TAB }.forEach { checkNoPropertyCache(it.replacement) }
    HomeTabs(bundle, stock, listOf("following", "live", "clips")).constantsHold()
    for (clips in listOf(false, true)) for (live in listOf(false, true)) {
        val bytes = stock.copyOf()
        bundle.edits.filter { (it.key == "hide_clips" && clips) || (it.key == HIDE_LIVE_TAB && live) }
            .forEach { it.replacement.copyInto(bytes, it.offset) }
        val tabs = listOfNotNull("following", "live".takeUnless { live }, "clips".takeUnless { clips })
        HomeTabs(bundle, bytes, tabs).verify()
        println("PASS: Hide Clips ${if (clips) "on" else "off"}, Hide Live tab ${if (live) "on" else "off"}: $tabs")
    }
    // Each edit matters to a check: with any one of a switch's edits left out, the probe has to notice.
    for (key in listOf(HIDE_LIVE_TAB, "hide_clips")) {
        val edits = bundle.edits.filter { it.key == key }
        val unnoticed = edits.filter { missing ->
            val bytes = stock.copyOf()
            edits.filter { it !== missing }.forEach { it.replacement.copyInto(bytes, it.offset) }
            runCatching {
                if (key == HIDE_LIVE_TAB) HomeTabs(bundle, bytes, listOf("following", "clips")).verify()
                else verifyClipNavigation(bundle, bytes, stock)
            }.isSuccess
        }
        check(unnoticed.isEmpty()) {
            "$key edits no check needs: " + unnoticed.map { edit ->
                val function = bundle.functions[edit.functionId]
                "${function.name} #${function.id} at ${(edit.offset - function.offset).toString(16)}"
            }
        }
        println("ok   $key: leaving out any one of its ${edits.size} edits fails a check")
    }
    println("PASS: tab index, TABS, tab row (and its memo), pages and their themes, initial tab, the active, free-scroll, mount and scroll " +
        "comparisons, the feed, held subfeeds, Live realign, Following's Live buttons and the loading placeholder agree")
}

/**
 * Hide Live tab's replacements have no instruction with a property cache index (GetById, PutById and their kin): an
 * index must be below the function's cache size, and 255 is only the overflow entry of functions that have 256.
 */
private fun checkNoPropertyCache(code: ByteArray) {
    HermesMachine.decode(code).forEach { check(it.opcode !in 0x44..0x51 && it.opcode !in 0x56..0x57) {
        "opcode ${it.opcode.toString(16)} in a Hide Live tab replacement" } }
}

/** RN Home as [bytes] has it, which must be the tabs [tabs] in every structure and comparison. */
internal class HomeTabs(val bundle: HermesBundle, val bytes: ByteArray, val tabs: List<String>) {
    val machine = HermesMachine(bundle, bytes)
    val index = tabs.withIndex().associate { (i, tab) -> tab to i }
    val content = bundle.function("DiscoveryFeedContent")
    val flags = bundle.activeTabFlags(content)
    private val body = content.body
    private fun u8(function: HermesFunction, at: Int) = function.body[at].toInt() and 255
    private lateinit var exports: JsObject

    fun verify() {
        model()
        val row = row()
        check(row == tabs) { "tab row $row" }
        val pages = pages()
        check(pages == tabs.map { mapOf("following" to "FollowingPage", "live" to "LiveFeedPage", "clips" to "ClipsFeedPage")[it] }) { "pages $pages" }
        initialTab()
        themes()
        comparisons()
        mount()
        handlers()
        storiesShelf()
        feedData()
        heldSubfeeds()
        realign()
        buttons()
        cover()
    }

    /** The tabs module, run from its entry: FEED_TAB_INDEX, TABS and useFeedTabs as it exports them. */
    fun model() {
        exports = JsObject()
        machine.invoke(bundle.feedTabModel().function, Env(label = "global"), Opaque("global"), Opaque("require"), Opaque("importDefault"),
            Opaque("importAll"), Opaque("module"), exports, Opaque("dependencyMap"))
        val feedTabIndex = (exports["FEED_TAB_INDEX"] as JsObject).props.mapValues { machine.number(it.value).toInt() }
        check(feedTabIndex == index) { "FEED_TAB_INDEX $feedTabIndex" }
        check((exports["TABS"] as JsArray).items == tabs) { "TABS ${exports["TABS"]}" }
        machine.names["FEED_TAB_INDEX"] = exports["FEED_TAB_INDEX"]
        machine.names["TABS"] = exports["TABS"]
    }

    /** useFeedTabs, rendered twice: the tabs' keys and labels, and the same array from its memo cache. */
    fun row(): List<Any?> {
        val intl = JsObject("formatMessage" to Fn("formatMessage") { _, a -> (a[0] as JsObject)["defaultMessage"] })
        machine.names["useIntl"] = Fn("useIntl") { _, _ -> intl }
        val useFeedTabs = exports["useFeedTabs"] as Fn
        val first = useFeedTabs.call(Undefined, emptyList()) as JsArray
        val second = useFeedTabs.call(Undefined, emptyList())
        check(first === second) { "the tab row's memo cache misses" }
        val labels = mapOf("following" to "Following", "live" to "Live", "clips" to "Clips")
        first.items.forEach { val tab = it as JsObject; check(tab["label"] == labels[tab["key"]]) { "tab $tab" } }
        return first.items.map { (it as JsObject)["key"] }
    }

    /**
     * The pager's children, from NewArray to the pager's props; the Following page is given, the others built. Every
     * register is something the probe doesn't model, except those the stock Live page writes, which are unset: a page
     * that reads one the skipped Live page used to set fails. Each child is a ThemeRegion around its page; the
     * register a built one takes its theme from is kept for [themes].
     */
    fun pages(): List<Any?> {
        val pager = bundle.pagerChildren(content)
        val r = machine.opaqueRegisters(content)
        machine.instructions(content).filter { it.offset >= pager.live && it.offset < pager.second }.mapNotNull { it.written }.forEach { r.remove(it) }
        val props = JsObject(LinkedHashMap((0..pager.slot).associate { "p$it" to Undefined }))
        r[pager.parent] = props
        r[pager.value] = Element(Opaque("ThemeRegion"), JsObject("theme" to Opaque("given"), "children" to Element(Opaque("FollowingPage"), null)))
        machine.run(content, pager.first, pager.props + 4, r, null)
        val children = props["p${pager.slot}"] as JsArray
        check(children === r[pager.array])
        pageTheme.clear()
        return children.items.map { child ->
            val region = child as Element
            check((region.type as Opaque).name.substringAfterLast('.') == "ThemeRegion") { "a page outside a ThemeRegion: $region" }
            val page = (((region.props as JsObject)["children"] as Element).type as Opaque).name.substringAfterLast('.')
            // `theme: register.name`, the register still the probe's own value for it.
            Regex("r(\\d+)\\.name").matchEntire((region.props["theme"] as Opaque).name)?.let { pageTheme[page] = it.groupValues[1].toInt() }
            page
        }
    }
    private val pageTheme = mutableMapOf<String, Int>()

    /**
     * The page themes. The dark video test, asked with each page's index, names Following and Clips by the pages now
     * there. And the theme of each page that is left is the test's answer for that page's index: the component's
     * three theme blocks run with a test that is true for one index only, which must give that page's ThemeRegion
     * the dark theme and every other one the ambient theme.
     */
    fun themes() {
        val themes = bundle.pageThemes(content, flags)
        var asked: JsObject? = null
        machine.names["showsDarkVideoFeed"] = Fn("showsDarkVideoFeed") { _, a -> asked = a[0] as JsObject; false }
        for (page in tabs.indices) {
            asked = null
            machine.invoke(themes.test, Env(Env(label = "module"), "content"), page)
            check(asked?.get("isFollowingTab") == (tabs[page] == "following") && asked?.get("isClipsTab") == (tabs[page] == "clips")) {
                "the dark video test takes ${tabs[page]} for $asked"
            }
        }
        machine.names.remove("showsDarkVideoFeed")
        val built = mapOf("LiveFeedPage" to "live", "ClipsFeedPage" to "clips")
        check(pageTheme.keys == built.filterValues { it in tabs }.keys) { "pages with a theme of their own: ${pageTheme.keys}" }
        // From the Following page's call to where the Clips page's theme is settled: the darkTheme read after its call.
        val dark = machine.instructions(content).first {
            it.offset > themes.clipsPage && it.opcode == 0x45 && bundle.strings[it.operands[3]] == "darkTheme"
        }
        machine.names["darkTheme"] = "dark"
        for (page in tabs.indices) {
            // r0 holds 2 and r1 holds 1 here ([constantsHold]).
            val r = machine.opaqueRegisters(content).also { it[flags.two] = 2; it[flags.one] = 1 }
            r[themes.register] = Fn("showsDarkVideo") { _, a -> machine.same(a[0], page) }
            machine.run(content, themes.pages[0], dark.offset + HermesMachine.length(dark.opcode), r, null)
            for ((name, register) in pageTheme) {
                val expected = index[built.getValue(name)] == page
                check((r[register] == "dark") == expected && (expected || r[register] is Opaque)) {
                    "$name's theme is ${r[register]} when only ${tabs[page]} shows dark video"
                }
            }
        }
        machine.names.remove("darkTheme")
    }

    /**
     * `useState(Math.max(0, TABS.findIndex(tab => tab === (initialTab ?? "live"))))`: the component from its entry to
     * where it keeps activeIndex, for each initial tab a launch can ask for.
     */
    fun initialTab() {
        machine.names["useState"] = Fn("useState") { _, a -> JsArray(a[0], Fn("setState") { _, _ -> Undefined }) }
        val store = bundle.activeIndexStore(content, flags)
        for (initial in listOf("following", "live", "clips", null, Undefined)) {
            machine.unmount()
            val params = when (initial) { null -> JsObject(); Undefined -> Undefined; else -> JsObject("initialTab" to initial) }
            val r = mutableMapOf<Int, Any?>()
            machine.run(content, 0, store, r, Env(label = "module"), listOf(JsObject("params" to params)))
            val expected = index[initial as? String ?: "live"] ?: 0
            check(r[flags.index] == expected) { "initial tab $initial opens ${r[flags.index]}" }
        }
        machine.names.remove("useState")
        machine.unmount()
        // The setter of that useState is what onNavigateToLive calls: the slot after activeIndex's.
        val next = machine.instructions(content).dropWhile { it.offset <= store }.take(2)
        check(next[0].opcode == 0x5e && next[0].operands[2] == 1 && next[1].opcode == 0x37 && next[1].operands[2] == next[0].operands[0])
        setActiveIndexSlot = next[1].operands[1]
    }
    private var setActiveIndexSlot = -1

    /**
     * The component's comparisons of activeIndex with the Live and Clips pages: the two `flag && activeIndex === Live`,
     * which page's feed list is active, whether the Clips page starts mounted and `activeIndex !== Clips`. Each must
     * name the page now at that index.
     */
    fun comparisons() {
        val environment = u8(content, 4)
        val (mounted, notClips) = bundle.clipsIndexChecks(content, flags)
        for (page in tabs.indices) {
            val live = tabs[page] == "live"
            val clips = tabs[page] == "clips"
            for (at in bundle.liveOnlyChecks(content, flags)) {
                val a = machine.opaqueRegisters(content).also { it[flags.index] = page; it[flags.one] = 7 }
                machine.run(content, at, at + 7, a, null)
                check(a[u8(content, at + 4)] == live && a[flags.one] == 1) { "Live-only flag at ${at.toString(16)} on ${tabs[page]}" }
            }
            val b = machine.opaqueRegisters(content).also { it[flags.two] = 2; it[flags.one] = 7; it[flags.index] = page; it[environment] = Env() }
            machine.run(content, flags.at, flags.at + 30, b, null)
            check(b[flags.clipsActive] == clips) { "clipsActive on ${tabs[page]}" }
            check(b[flags.liveActive] == live) { "liveActive on ${tabs[page]}" }
            check(b[flags.one] == 1 && b[flags.two] == 2) { "the registers of 1 and 2 changed" }
            // From here on the two registers hold 2 and 1 ([constantsHold]).
            val c = machine.opaqueRegisters(content).also { it[flags.two] = 2; it[flags.one] = 1; it[u8(content, mounted + 2)] = page }
            machine.run(content, mounted, mounted + 4, c, null)
            check(c[u8(content, mounted + 1)] == clips) { "Clips page mounted with ${tabs[page]} the initial tab" }
            val d = machine.opaqueRegisters(content).also { it[flags.two] = 2; it[flags.one] = 1; it[flags.index] = page }
            machine.run(content, notClips, notClips + 4, d, null)
            check(d[u8(content, notClips + 1)] == !clips) { "activeIndex !== Clips on ${tabs[page]}" }
        }
    }

    /**
     * The edited comparisons read [ActiveTabFlags.one] where Twitch's read [ActiveTabFlags.two]. The patch checks that nothing writes the former between
     * `liveActive`'s load of 1 and each of them; this checks that the code in between is only reached through that
     * load: nothing outside jumps into it.
     */
    fun constantsHold() {
        val flow = bundle.controlFlow(content)
        val load = flags.oneLoaded - 3
        check(u8(content, load) == 0x8b && u8(content, load + 1) == flags.one && u8(content, load + 2) == 1)
        (bundle.clipsIndexChecks(content, flags) + bundle.pageThemes(content, flags).clipsPage).forEach { use ->
            val entries = flow.filter { (at, targets) -> (at < load || at > use) && targets.any { it > load && it <= use } }
            check(entries.isEmpty()) { "1 may not be loaded at ${use.toString(16)}: jumps from ${entries.map { it.first.toString(16) }}" }
        }
        println("ok   1 is loaded at the edited index comparisons: no jump into the code between its load and them")
    }

    /** The pager's visible pages (first, last) mount the Clips page once it is the last visible one. */
    fun mount() {
        val (function, _) = bundle.clipsMount()
        for (last in tabs.indices) {
            val mounted = JsObject("following" to true, "clips" to false)
            machine.names["current"] = mounted
            machine.invoke(function, Env(label = "content"), 0, last)
            check(mounted["clips"] == (tabs[last] == "clips")) { "Clips mounted with ${tabs[last]} the last visible page" }
        }
        machine.names.remove("current")
    }

    /** The feed list's scroll handlers act on the Clips page only: each goes on past its test of activeIndex there. */
    fun handlers() {
        val slot = bundle.activeIndexSlot(content, flags)
        for ((function, at) in bundle.activeIndexHandlers(content, flags)) for (page in tabs.indices) {
            val r = machine.opaqueRegisters(function).also { it[u8(function, at + 2)] = Env().apply { slots[slot] = page } }
            val skip = at + 7 + function.body[at + 8]
            machine.run(function, at, setOf(at + 11, skip), r, null)
            check((machine.stopped == at + 11) == (tabs[page] == "clips")) { "${function.name} #${function.id} on ${tabs[page]}" }
        }
    }

    /**
     * useStoriesShelf's expand handler scrolls the feed list to the top except on the Clips page. Its other use of a
     * number that looks like a tab's, the callback it calls with 1: that argument is the shelf's target (1 expanded,
     * 0 collapsed), which the callback hands to Animated.timing as toValue, and every caller passes a constant.
     */
    fun storiesShelf() {
        val (expand, at) = bundle.storiesShelfExpand()
        for (page in tabs.indices) {
            val env = Env().apply { slots[u8(expand, at + 6)] = page }
            val skip = at + 14 + expand.body[at + 15]
            machine.run(expand, at, setOf(at + 17, skip), mutableMapOf(), env)
            check((machine.stopped == at + 17) == (tabs[page] != "clips")) { "stories shelf scroll to top on ${tabs[page]}" }
        }
        val shelf = bundle.function("useStoriesShelf")
        val code = machine.instructions(shelf)
        val environment = u8(shelf, 4)
        check(u8(shelf, 3) == 0x40)
        val closures = code.filter { it.opcode == 0x84 && it.operands[1] == environment }
        // The callback: the closure that compares its first parameter with 1 and keeps the result in a ref.
        val target = closures.map { bundle.functions[it.operands[2]] }.filter { f ->
            val steps = machine.instructions(f)
            val param = steps.firstOrNull { it.opcode == 0x89 && it.operands[1] == 1 }?.operands?.get(0)
            steps.zipWithNext().any { (a, b) -> a.opcode == 0x8b && a.operands[1] == 1 && b.opcode == 0x17 &&
                b.operands[1] == param && b.operands[2] == a.operands[0] }
        }.single()
        // It passes that parameter on as Animated.timing's toValue, through the closure it calls it with.
        val timing = closures.map { bundle.functions[it.operands[2]] }.filter { f ->
            bundle.findAllWild(f, "45 ?? ?? ?? ${bundle.id16("timing")}").isNotEmpty() &&
                bundle.objectShapeKeys(machine.instructions(f).first { it.opcode == 0x02 }.operands[1]).first() == "toValue"
        }.single()
        val slotOf = { function: HermesFunction ->
            val made = code.first { it.opcode == 0x84 && it.operands[2] == function.id }
            val holders = mutableSetOf(made.operands[0])
            code.dropWhile { it.offset <= made.offset }.firstNotNullOf { step ->
                if (step.opcode == 0x10 && step.operands[1] in holders) holders += step.operands[0]
                step.takeIf { it.opcode == 0x37 && it.operands[2] in holders }?.operands?.get(1)
            }
        }
        val targetSlot = slotOf(target)
        val timingSlot = slotOf(timing)
        var forwarded: List<Any?>? = null
        val shelfEnv = Env(label = "shelf").apply { slots[timingSlot] = Fn("animate") { _, a -> forwarded = a; Undefined } }
        machine.names["current"] = Opaque("ref.current")
        for (to in listOf(0, 1)) {
            forwarded = null
            machine.invoke(target, shelfEnv, to, Undefined, Undefined)
            check(forwarded?.first() == to) { "the stories shelf callback forwards $forwarded for $to" }
        }
        machine.names.remove("current")
        // Its callers: the hook's closures that take it from the environment and call it.
        var callers = 0
        for (closure in closures.map { bundle.functions[it.operands[2]] }.distinctBy { it.id }) {
            val steps = machine.instructions(closure)
            steps.forEachIndexed { i, load ->
                if (load.opcode != 0x3b || load.operands[2] != targetSlot) return@forEachIndexed
                val parent = steps.take(i).lastOrNull { it.written == load.operands[1] }
                if (parent?.opcode != 0x34 || parent.operands[1] != 0) return@forEachIndexed
                val call = steps.drop(i + 1).first { it.opcode in setOf(0x6e, 0x6f, 0x70) && it.operands[1] == load.operands[0] }
                val argument = steps.take(steps.indexOf(call)).last { it.written == call.operands[3] }
                check(argument.opcode == 0x97 || (argument.opcode == 0x8b && argument.operands[1] in 0..1)) {
                    "${closure.name} #${closure.id} calls the stories shelf callback with a value that is no constant 0 or 1"
                }
                callers++
            }
        }
        check(callers >= 2) { "found $callers callers of the stories shelf callback" }
    }

    /** useFeedData from its entry: isClips, and with it the feed's name, for the active tab. */
    fun feedData() {
        val data = bundle.function("useFeedData")
        val test = bundle.feedDataClipsTest(data)
        // The first store after the test keeps the feed's name, "live" or "clips".
        val store = machine.instructions(data).first { it.offset > test.at && it.opcode == 0x37 }
        for (active in tabs.indices) {
            machine.unmount()
            val r = mutableMapOf<Int, Any?>()
            machine.run(data, 0, store.offset, r, Env(label = "module"), listOf(JsObject("activeTab" to active)))
            val clips = tabs[active] == "clips"
            check(r[test.isClips] == clips) { "useFeedData isClips at $active" }
            check(r[store.operands[2]] == if (clips) "clips" else "live") { "useFeedData feed ${r[store.operands[2]]} at $active" }
            check(r[u8(data, test.at - 2)] == 2) { "useFeedData's 2 changed" }
        }
        machine.unmount()
    }

    /**
     * useHeldSubfeeds from its entry: the chips of the tab on screen go to that tab's state and to no other, and the
     * Clips tab's preloaded chips go to its state from the other tabs.
     */
    fun heldSubfeeds() {
        val held = bundle.function("useHeldSubfeeds")
        for (page in tabs.indices) for (preloaded in listOf(false, true)) {
            machine.unmount()
            val states = listOf("live", "clips").map { JsObject("signature" to "", "chips" to JsArray(), "activeId" to "old", "loading" to false) }
            val set = mutableListOf<String>()
            var hook = 0
            machine.names["useState"] = Fn("useState") { _, _ ->
                val which = hook++
                JsArray(states[which], Fn("setState") { _, _ -> set += listOf("live", "clips")[which]; Undefined })
            }
            val preload = if (preloaded) JsObject("chips" to JsArray(JsObject("id" to "chip")), "activeId" to "chip", "loading" to false) else null
            val result = machine.invoke(held, Env(label = "module"), page, JsArray(), "new", false, preload) as JsObject
            check(hook == 2 && result["live"] === states[0] && result["clips"] === states[1]) { "useHeldSubfeeds returns $result" }
            val expected = listOfNotNull(tabs[page].takeIf { it != "following" }, "clips".takeIf { preloaded && tabs[page] != "clips" })
            check(set == expected) { "useHeldSubfeeds on ${tabs[page]}${if (preloaded) " with preloaded chips" else ""} sets $set" }
        }
        machine.names.remove("useState")
        machine.unmount()
    }

    /** useRealignLiveOnChipsToggle's effect goes past its test of the active tab on the Live tab only. */
    fun realign() {
        val effect = bundle.liveRealignEffect()
        val skip = 10 + effect.body[11]
        for (page in tabs.indices) {
            val env = Env(label = "realign").apply { slots[u8(effect, 6)] = page }
            machine.run(effect, 0, setOf(14, skip), mutableMapOf(), env)
            check((machine.stopped == 14) == (tabs[page] == "live")) { "Live realign effect on ${tabs[page]}" }
        }
    }

    /** Following's buttons to the Live tab: there with Live, a hole without it; onNavigateToLive opens Live, else Following. */
    fun buttons() {
        val live = "live" in index
        val following = bundle.function("FollowingTabContent")
        val back = bundle.exploreLiveParent(following)
        val a = machine.opaqueRegisters(following)
        machine.run(following, back, back + 20, a, null)
        val four = (a[u8(following, back + 1)] as JsArray).items
        check(four.take(3) == (0..2).map { a[u8(following, back + 6 + 4 * it)] } &&
            four[3] === if (live) a[u8(following, back + 18)] else Hole) { "They'll be back! children $four" }
        val empty = bundle.letsGoParent(following).at + 20
        val b = machine.opaqueRegisters(following)
        val eight = JsArray(MutableList(8) { Hole })
        b[u8(following, empty + 1)] = eight
        machine.run(following, empty, empty + 12, b, null)
        check(eight.items[4] === b[u8(following, empty + 2)] && eight.items[6] === b[u8(following, empty + 10)] &&
            eight.items[5] === if (live) b[u8(following, empty + 6)] else Hole) { "empty state children $eight" }

        val navigate = bundle.navigateToLive()
        check(u8(navigate, 6) == setActiveIndexSlot) { "onNavigateToLive doesn't call activeIndex's setter" }
        // Since 32.3.0 it also clears the theme the feed chrome took from the page nearest while swiping.
        var opened: Any? = null
        var theme: Any? = Undefined
        val env = Env().apply {
            slots[setActiveIndexSlot] = Fn("setActiveIndex") { _, x -> opened = x.single(); Undefined }
            slots[u8(navigate, 20)] = Fn("setChromeThemeIndex") { _, x -> theme = x.single(); Undefined }
        }
        check(u8(navigate, 20) != setActiveIndexSlot) { "onNavigateToLive sets activeIndex twice" }
        machine.invoke(navigate, env)
        check(opened == (index["live"] ?: 0) && theme == null) { "onNavigateToLive opens $opened with chrome theme $theme" }
    }

    /**
     * The loading placeholder marks `FEED_TAB_INDEX[initialTab ?? "live"]` in its tab row, or Following with Live
     * hidden: FeedCoverPlaceholder from its entry to that read, which must give a tab that exists.
     */
    fun cover() {
        val cover = bundle.function("FeedCoverPlaceholder")
        val tab = bundle.coverTab(cover)
        val name = u8(cover, tab + 1)
        val read = machine.instructions(cover).zipWithNext().single { (a, b) ->
            a.opcode == 0x45 && bundle.strings[a.operands[3]] == "FEED_TAB_INDEX" && b.opcode == 0x5d && b.operands[1] == a.operands[0] && b.operands[2] == name
        }.second
        for (initial in listOf("live", "following", null)) {
            machine.unmount()
            val props = if (initial == null) JsObject() else JsObject("initialTab" to initial)
            val r = mutableMapOf<Int, Any?>()
            machine.run(cover, 0, read.offset + HermesMachine.length(read.opcode), r, Env(label = "module"), listOf(props))
            val expected = if ("live" in index) initial ?: "live" else "following"
            check(r[name] == expected) { "placeholder tab ${r[name]} for $initial" }
            check(r[read.operands[0]] == index.getValue(expected)) { "placeholder marks ${r[read.operands[0]]} for $initial" }
        }
        machine.unmount()
    }
}
