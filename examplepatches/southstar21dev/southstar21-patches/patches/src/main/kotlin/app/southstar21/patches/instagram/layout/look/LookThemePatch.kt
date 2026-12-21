package app.southstar21.patches.instagram.layout.look

import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.resourcePatch
import app.southstar21.util.optionalHook
import app.southstar21.util.reportHook
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.util.logging.Logger

private val log = Logger.getLogger("southstar21/Look")

/**
 * Theme attributes Look gives their own colors, as attribute name to the short name used in
 * look_&lt;short&gt;_&lt;l|d&gt;. Instagram's build merges colors of equal value, so one color
 * resource can be a background, a text and a camera color at once. These attributes are read by
 * the screens Look themes, so pointing each at a color of its own lets the runtime table change
 * them without touching anything shared. The runtime reads the names back in PaletteRoles.
 */
private val TARGETS = linkedMapOf(
    // The stops of the story ring. GradientPatternStyle's five are read by GradientSpinner. The
    // default ring spec ("default_brand_update") reads yellow, orange and pink through
    // igds_color_brand_ig_*, which point at these, and lavender directly.
    "igds_color_gradient_yellow" to "ring_yellow",
    "igds_color_gradient_orange" to "ring_orange",
    "igds_color_gradient_red" to "ring_red",
    "igds_color_gradient_pink" to "ring_pink",
    "igds_color_gradient_purple" to "ring_purple",
    "igds_color_gradient_lavender" to "ring_lavender",
    // Backgrounds, separators and strokes.
    "igds_color_primary_background" to "bg",
    "igds_color_secondary_background" to "bg2",
    "igds_color_tertiary_background" to "bg3",
    "igds_color_elevated_background" to "elev",
    "igds_color_elevated_highlight_background" to "elevhl",
    "igds_color_elevated_separator" to "elevsep",
    "igds_color_separator" to "sep",
    "igds_color_stroke" to "stroke",
    // Icons (tab bar, top bars, post buttons).
    "igds_color_primary_icon" to "icon",
    // Top bar glyphs and the like, comment, share and save buttons.
    "glyphColorPrimary" to "glyph",
    // The like heart and the red dots share this attribute.
    "igds_color_icon_badge" to "heart",
    // New and unread badges.
    "igds_color_new_badge" to "badge_new",
    "igds_color_list_badge" to "badge_list",
    "igds_color_dots_badge_and_carousel_dot" to "badge_dots",
    // Text and icons on colored buttons.
    "igds_color_text_on_color" to "oncolor",
    "igds_color_icon_on_color" to "oniconcolor",
    "igds_color_primary_button_icon" to "onbtn",
)

/**
 * A target whose value is ?X, with X not set in its own style, reads the other target here when
 * that one equals X after every style that sets X. In dark mode the glyph color is
 * ?igds_color_primary_text, and every style that sets the primary text also sets the primary icon
 * to it, so the glyph reads the icon color instead.
 */
private val FOLLOW = mapOf("glyphColorPrimary" to "igds_color_primary_icon")

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

private val STYLE_NAME = Regex("<style name=\"([^\"]+)\"")

/** One definition of a style, from res/values or res/values-night. */
private class Def(val el: Element, val night: Boolean) {
    val name: String = el.getAttribute("name")
    val parent: String? = styleParent(el)
    val items = LinkedHashMap<String, Element>()

    /** Modes this definition is applied in ('l', 'd'); empty when unknown. */
    val modes = LinkedHashSet<Char>()

    init {
        val kids = el.getElementsByTagName("item")
        for (k in 0 until kids.length) {
            val item = kids.item(k) as Element
            items[item.getAttribute("name")] = item
        }
    }

    fun raw(attr: String): String? = items[attr]?.textContent?.trim()

    override fun toString() = if (night) "$name (night)" else name
}

private fun styleParent(el: Element): String? {
    val p = el.getAttribute("parent")
    if (p.isNotEmpty()) return p.removePrefix("@style/").removePrefix("@").takeUnless { it.startsWith("android:") }
    val name = el.getAttribute("name")
    val dot = name.lastIndexOf('.')
    return if (dot > 0) name.substring(0, dot) else null
}

/** The attribute a ?reference points at; ?android:attr/x and ?android:x are both android:x. */
private fun refName(value: String): String? {
    if (!value.startsWith("?")) return null
    val v = value.substring(1)
    return if (v.startsWith("android:")) "android:" + v.removePrefix("android:").removePrefix("attr/") else v.removePrefix("attr/")
}

private fun isColor(v: String) = v.startsWith("#") || v.startsWith("@color/") || v.startsWith("@android:color/")

private fun nameMode(name: String): Char? = when {
    name.endsWith("Dark") || name.endsWith("DarkMode") -> 'd'
    name.endsWith("Light") || name.endsWith("LightMode") -> 'l'
    else -> null
}

private class Styles(val values: LinkedHashMap<String, Def>, val night: LinkedHashMap<String, Def>) {
    fun def(name: String, dark: Boolean): Def? = if (dark) night[name] ?: values[name] else values[name]

    fun all(): List<Def> = values.values + night.values

    /** The raw value of [attr] in [d] or its parents, as applied in mode [m]. */
    fun bag(d: Def, attr: String, m: Char): String? = holder(d, attr, m)?.raw(attr)

    /** The definition [d] takes [attr] from in mode [m]: itself or a parent. */
    fun holder(d: Def, attr: String, m: Char): Def? {
        var cur: Def? = d
        var hops = 0
        while (cur != null && hops++ < 40) {
            if (attr in cur.items) return cur
            cur = cur.parent?.let { def(it, m == 'd') }
        }
        return null
    }

    /**
     * Works out the modes each definition is applied in. A values-night definition is dark, the
     * values definition of a style that also has one is light, otherwise the name says. A parent
     * is applied in every mode its children are: the alias IgdsPrismRedOverrides points at
     * IgdsPrismRedOverridesDark in both configurations, so that style is light as well.
     */
    fun findModes() {
        val queue = ArrayDeque<Pair<Def, Char>>()
        fun add(d: Def, m: Char) {
            if (d.modes.add(m)) queue.add(d to m)
        }
        for (d in night.values) add(d, 'd')
        for (d in values.values) {
            if (d.name in night) add(d, 'l') else nameMode(d.name)?.let { add(d, it) }
        }
        while (queue.isNotEmpty()) {
            val (d, m) = queue.removeFirst()
            d.parent?.let { def(it, m == 'd') }?.let { add(it, m) }
        }
        // A style nothing above reaches takes the mode its parents' names give.
        for (d in values.values) {
            if (d.modes.isNotEmpty()) continue
            var p = d.parent
            var hops = 0
            while (p != null && hops++ < 12) {
                val m = nameMode(p)
                if (m != null) {
                    d.modes.add(m)
                    break
                }
                p = values[p]?.parent
            }
        }
    }
}

/**
 * A color state list Look can copy: its items as pressed ('p'), disabled ('x') and default (' '),
 * and the namespaces its root declares, by prefix.
 */
private class StateList(val items: List<Pair<Char, Element>>, val xmlns: Map<String, String>)

private fun escape(v: String) = v.replace("&", "&amp;").replace("\"", "&quot;").replace("<", "&lt;")

/** The look colors to add, by short name, mode and original value. */
private class Colors(private val stateLists: Map<String, StateList>) {
    val values = linkedMapOf<String, String>()

    /** selector name -> file text */
    val lists = linkedMapOf<String, String>()
    private val byValue = HashMap<String, String?>()
    private val counts = HashMap<String, Int>()

    /** The reference to use for [value] as [short] in mode [m], or null when it can't have one. */
    fun get(short: String, m: Char, value: String): String? = byValue.getOrPut("$short|$m|$value") {
        if (!isColor(value)) return@getOrPut null
        val list = if (value.startsWith("@color/")) stateLists[value.removePrefix("@color/")] else null
        val base = "look_${short}_$m"
        val n = (counts[base] ?: 0) + 1
        counts[base] = n
        val full = if (n == 1) base else "$base$n"
        if (list == null) {
            values[full] = value
            return@getOrPut "@color/$full"
        }
        // look_<short>p_<l|d> is the pressed color, look_<short>x_<l|d> the disabled one.
        val tail = full.removePrefix("look_$short")
        fun nameOf(kind: Char) = if (kind == ' ') full else "look_$short$kind$tail"
        val sb = StringBuilder("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<selector")
        for ((prefix, uri) in list.xmlns) sb.append(" xmlns:$prefix=\"${escape(uri)}\"")
        sb.append(">\n")
        for ((kind, item) in list.items) {
            values[nameOf(kind)] = item.getAttribute("android:color")
            sb.append("    <item")
            val attrs = item.attributes
            for (i in 0 until attrs.length) {
                val a = attrs.item(i)
                if (a.nodeName != "android:color") sb.append(" ${a.nodeName}=\"${escape(a.nodeValue)}\"")
            }
            sb.append(" android:color=\"@color/${nameOf(kind)}\" />\n")
        }
        sb.append("</selector>\n")
        lists["${full}_sel"] = sb.toString()
        "@color/${full}_sel"
    }
}

/**
 * Reads [path] as a state list, or returns null when it is not one Look can copy: a selector of
 * plain colors with a pressed, a disabled and a default item, every attribute in a namespace its
 * root declares.
 */
private fun ResourcePatchContext.readStateList(path: String): StateList? = try {
    document(path).use { doc ->
        val root = doc.documentElement
        if (root.tagName != "selector") return@use null
        val xmlns = sortedMapOf<String, String>()
        val rootAttrs = root.attributes
        for (k in 0 until rootAttrs.length) {
            val a = rootAttrs.item(k)
            if (!a.nodeName.startsWith("xmlns:")) return@use null
            xmlns[a.nodeName.removePrefix("xmlns:")] = a.nodeValue
        }
        if (xmlns["android"] != ANDROID_NS) return@use null
        val out = mutableListOf<Pair<Char, Element>>()
        val kids = root.childNodes
        for (i in 0 until kids.length) {
            val item = kids.item(i) as? Element ?: continue
            if (item.tagName != "item" || item.getElementsByTagName("*").length != 0) return@use null
            val states = mutableListOf<String>()
            val attrs = item.attributes
            for (k in 0 until attrs.length) {
                val name = attrs.item(k).nodeName
                if (name.substringBefore(':', "") !in xmlns) return@use null
                if (name.startsWith("android:state_")) states += "$name=${attrs.item(k).nodeValue}"
            }
            val kind = when (states) {
                listOf("android:state_pressed=true") -> 'p'
                listOf("android:state_enabled=false") -> 'x'
                emptyList<String>() -> ' '
                else -> return@use null
            }
            if (!isColor(item.getAttribute("android:color"))) return@use null
            out += kind to item.cloneNode(true) as Element
        }
        val kinds = out.map { it.first }
        if (kinds.toSet().size != kinds.size || ' ' !in kinds) null else StateList(out, xmlns)
    }
} catch (e: Exception) {
    log.info("Look theme: $path not read: $e")
    null
}

/**
 * The decoded files of the colors in [names] that are files, by color directory. Instagram's build
 * shares one file between colors of equal content (text_on_color_internal and
 * mock_participants_icon_on_color), and the decoder writes it out under one of the names, picked
 * anew each run. The other name goes into that configuration's colors.xml with the file's path as
 * its value, so both places are looked at.
 */
private fun ResourcePatchContext.colorFiles(names: Set<String>): Map<String, Map<String, String>> {
    val out = HashMap<String, MutableMap<String, String>>()
    val pathValue = Regex("<color name=\"([^\"]+)\"[^>]*>\\s*(res/[^<\\s]+\\.xml)\\s*</color>")
    for (path in decode("res/values*/colors.xml")) {
        val dir = path.split('/').getOrNull(1) ?: continue
        for (m in pathValue.findAll(get(path).readText())) {
            val name = m.groupValues[1]
            if (name in names) out.getOrPut(name) { sortedMapOf() }["color" + dir.removePrefix("values")] = m.groupValues[2]
        }
    }
    val aliases = out.values.flatMap { it.values }
    // decode() only lists the files it decodes now, so the workspace is checked after it.
    decode(*(names.map { "res/color*/$it.xml" } + aliases).toTypedArray())
    val dirs = get("res").listFiles { f -> f.isDirectory && f.name.startsWith("color") }.orEmpty().map { it.name }.sorted()
    for (name in names) {
        for (dir in dirs) {
            if (get("res/$dir/$name.xml").exists()) out.getOrPut(name) { sortedMapOf() }[dir] = "res/$dir/$name.xml"
        }
    }
    return out
}

/**
 * Adds one color per target attribute, mode and original value (look_&lt;short&gt;_l or _d, with a
 * number when a mode has more than one value) and points the theme styles at them. With Look off
 * every theme Instagram stacks resolves exactly as before:
 *  - a ?X value is frozen only when X is set in the style itself or its parents, and then every
 *    other style that sets X gets the target too, holding its own X, so the target still follows X
 *    when Instagram lays an overlay such as IgdsPrismGrayOverrides on top;
 *  - a values style applied in both modes hands its light colors down to the light styles that
 *    inherit it, or else is split into a values and a values-night definition; neither is done
 *    when the style also has a definition in another values directory;
 *  - a ?X whose X isn't in the style reads another target only as described at FOLLOW.
 * Anything unexpected is logged and left as it was.
 */
internal val lookThemePatch = resourcePatch {
    execute {
        val started = System.nanoTime()
        val applied = try {
            document("res/values-night/styles.xml").use { nightDoc ->
                document("res/values/styles.xml").use { dayDoc ->
                    rewriteThemes(dayDoc, nightDoc)
                }
            }
        } catch (e: Exception) {
            reportHook(LOOK_PATCH, "theme", false, e.toString())
            return@execute
        }
        reportHook(LOOK_PATCH, "theme", applied, "no theme attribute found, nothing added")
        log.info("Look theme: ${(System.nanoTime() - started) / 1_000_000} ms")
    }
}

/** Rewrites the theme styles. False when no theme attribute was found, so nothing changed. */
private fun ResourcePatchContext.rewriteThemes(dayDoc: Document, nightDoc: Document): Boolean {
    fun read(doc: Document, night: Boolean): LinkedHashMap<String, Def> {
        val out = LinkedHashMap<String, Def>()
        val nodes = doc.getElementsByTagName("style")
        for (i in 0 until nodes.length) {
            val d = Def(nodes.item(i) as Element, night)
            out[d.name] = d
        }
        return out
    }
    val styles = Styles(read(dayDoc, false), read(nightDoc, true))
    styles.findModes()

    // Styles with a definition in another values directory (values-v31, values-land and so on).
    // A values-night copy of one of those would win over that definition in dark mode.
    // Without them no style is split.
    val qualified: Set<String>? = optionalHook(LOOK_PATCH, "theme qualified styles") {
        val out = HashSet<String>()
        for (path in decode("res/values-*/styles.xml")) {
            if (path == "res/values-night/styles.xml") continue
            for (m in STYLE_NAME.findAll(get(path).readText())) out += m.groupValues[1]
        }
        out
    }
    fun splittable(name: String) = qualified != null && name !in qualified

    // A values style applied in both modes that holds a target of its own gets a definition per
    // mode. IgdsPrismRedOverridesDark is a dark style that IgdsPrismRedOverrides points at in both
    // configurations. Its light colors go into IgdsPrismRedOverrides instead of a split, so
    // LongformVideoActivity, which applies the dark style directly on its forced dark screen in
    // light mode, keeps the dark colors. Other styles are split; the copy is only added at the end.
    val clones = mutableListOf<Def>()
    // light style -> items handed down to it, added at the end
    val handed = LinkedHashMap<Def, MutableList<Element>>()
    for (d in styles.values.values.toList()) {
        if (d.modes.size != 2 || d.name in styles.night) continue
        val own = TARGETS.keys.filter { a -> d.raw(a)?.let { refName(it) !in TARGETS } == true }
        if (own.isEmpty()) continue
        if (!splittable(d.name)) {
            log.info("Look theme: left $d in both modes, it has another qualified definition")
            continue
        }
        val light = styles.all().filter { it.parent == d.name && 'l' in it.modes }
        if (nameMode(d.name) == 'd' && light.isNotEmpty() && light.all { !it.night && it.modes.size == 1 && splittable(it.name) }) {
            for (t in light) {
                for (attr in own) {
                    if (attr in t.items) continue
                    val item = t.el.ownerDocument.createElement("item")
                    item.setAttribute("name", attr)
                    item.textContent = d.raw(attr)
                    t.items[attr] = item
                    handed.getOrPut(t) { mutableListOf() } += item
                }
            }
            d.modes.remove('l')
            continue
        }
        val copy = Def(nightDoc.importNode(d.el, true) as Element, true)
        copy.modes.add('d')
        d.modes.remove('d')
        styles.night[copy.name] = copy
        clones += copy
    }

    // State lists among the values a look color can get (the targets and what they refer to).
    val involved = HashSet<String>(TARGETS.keys)
    for (d in styles.all()) for (attr in TARGETS.keys) d.raw(attr)?.let(::refName)?.let { involved += it }
    val names = HashSet<String>()
    for (d in styles.all()) {
        for (attr in involved) {
            val raw = d.raw(attr) ?: continue
            if (raw.startsWith("@color/")) names += raw.removePrefix("@color/")
        }
    }
    // A color whose file can't be found or isn't a list Look can copy gets a look color holding a
    // plain reference to it: the same states with Look off, and the runtime replaces it as one color.
    val files = optionalHook(LOOK_PATCH, "theme color files") { colorFiles(names) } ?: emptyMap()
    val stateLists = HashMap<String, StateList>()
    for (name in names.sorted()) {
        val byDir = files[name] ?: continue
        val list = if (byDir.keys == setOf("color")) readStateList(byDir.getValue("color")) else null
        if (list != null) stateLists[name] = list
        if (list == null) {
            log.info("Look theme: $name is not a state list Look can copy (${byDir.values})")
        } else {
            log.info("Look theme: state list $name read from ${byDir.getValue("color")}")
        }
    }

    val colors = Colors(stateLists)
    val reroutes = LinkedHashMap<Element, String>()
    val additions = LinkedHashMap<Def, MutableList<Pair<String, String>>>()
    // (target, X): a ?X value was frozen
    val followed = LinkedHashSet<Pair<String, String>>()
    val deferred = mutableListOf<Pair<Def, String>>()
    var skipped = 0

    fun skip(d: Def, attr: String, why: String) {
        skipped++
        log.info("Look theme: left $d / $attr, $why")
    }

    for (d in styles.all()) {
        for ((attr, short) in TARGETS) {
            val raw = d.raw(attr) ?: continue
            val ref = refName(raw)
            if (ref != null && ref in TARGETS) continue // follows a target already
            if (ref != null && attr in FOLLOW) {
                deferred += d to attr
                continue
            }
            if (d.modes.size != 1) {
                skip(d, attr, if (d.modes.isEmpty()) "light or dark unknown" else "used in both modes")
                continue
            }
            val m = d.modes.first()
            val value = if (ref == null) raw else styles.bag(d, ref, m)
            if (value == null || refName(value) != null) {
                skip(d, attr, "$raw is not set in the style")
                continue
            }
            val to = colors.get(short, m, value)
            if (to == null) {
                skip(d, attr, "$value is not a plain color")
                continue
            }
            reroutes[d.items.getValue(attr)] = to
            if (ref != null) followed += attr to ref
        }
    }

    // Every other style that sets X gets the frozen target too, unless it sets the target itself
    // or inherits it as something other than ?X. A style that inherits it as ?X needs it as well.
    val complete = HashMap<Pair<String, String>, Boolean>()
    for ((attr, ref) in followed) {
        var ok = true
        for (t in styles.all()) {
            val x = t.raw(ref) ?: continue
            val own = t.raw(attr)
            if (own != null) {
                if (refName(own) != ref) ok = false
                continue
            }
            val inherited = t.modes.ifEmpty { setOf('l', 'd') }.mapNotNull { styles.bag(t, attr, it) }
            if (inherited.any { refName(it) != ref }) {
                ok = false
                skip(t, attr, "sets $ref but inherits $attr as ${inherited.toSet()}")
                continue
            }
            val m = t.modes.singleOrNull()
            val value = if (m != null && refName(x) == null) colors.get(TARGETS.getValue(attr), m, x) ?: x else x
            additions.getOrPut(t) { mutableListOf() } += attr to value
        }
        complete[attr to ref] = ok
    }

    // (style, target) -> its original ?X, where the target now reads the other target
    val rewritten = HashMap<Pair<Def, String>, String>()
    for ((d, attr) in deferred) {
        val raw = d.raw(attr)!!
        val ref = refName(raw)!!
        val other = FOLLOW.getValue(attr)
        if (complete[other to ref] == true) {
            reroutes[d.items.getValue(attr)] = "?attr/$other"
            rewritten[d to attr] = raw
        } else {
            skip(d, attr, "$other doesn't follow $ref in every style")
        }
    }
    // A style that sets the other target to a value of its own (EffectDarkMode has a fixed icon
    // color) and inherits a rewritten target keeps the original ?X, in the mode it inherits it in.
    // For a values style with no values-night definition that takes a copy of it there. When that
    // copy can't be made, the target's rewrites are undone.
    val nightCopies = LinkedHashMap<Def, MutableList<Pair<String, String>>>()
    for ((attr, other) in FOLLOW) {
        // (style, goes into a night copy, original ?X)
        val keep = mutableListOf<Triple<Def, Boolean, String>>()
        var blocked: Def? = null
        for (t in styles.all()) {
            val own = t.raw(other) ?: continue
            if (attr in t.items) continue
            for (m in if (t.night) listOf('d') else listOf('l', 'd')) {
                if ((if (m == 'd') styles.def(t.name, true) else t) !== t) continue
                val orig = styles.holder(t, attr, m)?.let { rewritten[it to attr] } ?: continue
                if (refName(own) == refName(orig)) continue
                val copy = m == 'd' && !t.night
                if (copy && !splittable(t.name)) blocked = t
                keep += Triple(t, copy, orig)
            }
        }
        if (blocked != null) {
            for ((d, a) in rewritten.keys.filter { it.second == attr }) {
                reroutes.remove(d.items.getValue(a))
                skip(d, a, "$blocked needs a values-night copy but has another qualified definition")
            }
            continue
        }
        for ((t, copy, orig) in keep) {
            val list = if (copy) nightCopies.getOrPut(t) { mutableListOf() } else additions.getOrPut(t) { mutableListOf() }
            if (list.none { it.first == attr }) list += attr to orig
        }
    }

    if (reroutes.isEmpty() && additions.isEmpty()) return false

    // Colors first, then the state lists that use them, then the styles: a failure never leaves a
    // style or a list pointing at a color that isn't there.
    document("res/values/colors.xml").use { cdoc ->
        for ((name, value) in colors.values) {
            val c = cdoc.createElement("color")
            c.setAttribute("name", name)
            c.textContent = value
            cdoc.documentElement.appendChild(c)
        }
    }
    for ((name, xml) in colors.lists) get("res/color/$name.xml").writeText(xml)

    for (copy in clones) nightDoc.documentElement.appendChild(copy.el)
    for ((t, items) in handed) for (item in items) t.el.appendChild(item)
    for ((item, text) in reroutes) item.textContent = text
    var added = 0
    for ((t, list) in additions) {
        for ((attr, value) in list) {
            val item = t.el.ownerDocument.createElement("item")
            item.setAttribute("name", attr)
            item.textContent = value
            t.el.appendChild(item)
            added++
        }
    }
    // Copied last, so they carry the changes above.
    for ((t, list) in nightCopies) {
        val copy = nightDoc.importNode(t.el, true) as Element
        for ((attr, value) in list) {
            val item = nightDoc.createElement("item")
            item.setAttribute("name", attr)
            item.textContent = value
            copy.appendChild(item)
            added++
        }
        nightDoc.documentElement.appendChild(copy)
    }
    log.info(
        "Look theme: ${colors.values.size} colors, ${colors.lists.size} state lists, ${reroutes.size} items " +
            "rerouted, $added added, ${clones.size + nightCopies.size} styles split by mode " +
            "${(clones.map { it.name } + nightCopies.keys.map { it.name })}, ${handed.values.sumOf { it.size }} " +
            "handed down to ${handed.keys.map { it.name }}, $skipped left alone",
    )
    return true
}
