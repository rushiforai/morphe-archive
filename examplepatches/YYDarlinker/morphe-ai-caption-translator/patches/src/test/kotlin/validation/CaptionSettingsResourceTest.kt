package validation

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.patch.*
import kotlinx.coroutines.runBlocking
import org.w3c.dom.Element
import org.w3c.dom.Node
import java.io.File
import java.util.zip.ZipFile
import javax.xml.parsers.DocumentBuilderFactory

/** Real decode -> bundled resource patch -> compile -> decode contracts, without a YouTube fixture. */
object CaptionSettingsResourceTest {
    private const val NETWORK = "android:networkSecurityConfig"
    private const val SCREEN = "ai_caption_settings_screen"
    private const val DECLARATION = "morphe_addon_prefs.xml"
    private const val ANDROID = "http://schemas.android.com/apk/res/android"
    private const val TARGET = """key="morphe_captions_screen" after="morphe_captions_presentation""""
    private const val PEER = """<Preference android:key="third_party_caption" android:title="Other captions"/>"""
    private const val OTHER = """<screen key="other_screen"><Preference android:key="third_party_other"/></screen>"""

    private fun canonical(node: Node): String = when (node.nodeType) {
        Node.ELEMENT_NODE -> {
            val attrs = node.attributes
            val attributes = (0 until attrs.length).map { attrs.item(it) }
                .sortedBy { it.nodeName }.joinToString { "${it.nodeName}=${it.nodeValue}" }
            "<${node.nodeName} $attributes>" + (0 until node.childNodes.length)
                .joinToString("") { canonical(node.childNodes.item(it)) } + "</${node.nodeName}>"
        }
        Node.TEXT_NODE -> node.textContent.trim()
        else -> ""
    }

    private fun bindings(screen: Element): Map<String, Pair<String, String>> {
        val nodes = screen.getElementsByTagName("*")
        val rows = (0 until nodes.length).map { nodes.item(it) as Element }
        val byKey = rows.associate {
            val key = it.getAttribute("android:key")
            check(key.isNotEmpty()) { "Missing preference key: ${it.tagName}" }
            key to (it.tagName to it.getAttribute("android:title"))
        }
        check(rows.size == byKey.size) { "Duplicate settings keys" }
        return byKey
    }

    private val inflatedFixture by lazy {
        val file = File("extensions/extension/src/test/res/xml/caption_settings_fixture.xml")
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
        bindings(doc.documentElement)
    }

    private fun checkScreen(screen: Element) {
        check(screen.tagName == "PreferenceScreen")
        check(screen.getAttribute("android:title") == "@string/cap_ai_title")
        check(screen.getAttribute("android:summary") == "@string/cap_ai_summary")
        check(screen.getAttribute("android:singleLineTitle") == "false")
        check(screen.getAttribute("android:iconSpaceReserved") == "false")
        (0 until screen.childNodes.length).mapNotNull { screen.childNodes.item(it) as? Element }
            .forEach { check(it.getAttribute("android:iconSpaceReserved") == "false") }
        val actual = bindings(screen)
        val expected = inflatedFixture
        check(actual == expected) {
            "Patched XML differs from the expected settings: ${actual.entries - expected.entries} / ${expected.entries - actual.entries}"
        }
        val rows = screen.getElementsByTagName("*")
        val descendants = (0 until rows.length).map { rows.item(it) as Element }
        for (group in (listOf(screen) + descendants).filter {
            it.tagName == "PreferenceScreen" || it.tagName == "PreferenceCategory" || it.tagName.endsWith(".CaptionStyleCategory")
        }) {
            val orders = (0 until group.childNodes.length).mapNotNull { group.childNodes.item(it) as? Element }
                .map { it.getAttribute("android:order").toInt() }
            check(orders.zipWithNext().all { (before, after) -> before < after }) {
                "${group.getAttribute("android:key")} has out-of-order preferences: $orders"
            }
        }
        check(descendants.none { it.getAttribute("android:key") == "ai_caption_translation_source" })
        val reset = descendants.single { it.getAttribute("android:key") == "ai_caption_reset_position" }
        check(reset.getAttribute("android:selectable") != "false")
        run {
            val follow = (0 until rows.length).map { rows.item(it) as Element }.single {
                it.getAttribute("android:key") == "ai_caption_follow_official"
            }
            check(follow.getAttribute("android:summary") == "@string/cap_follow_official_summary")
            check(follow.getAttribute("android:selectable") == "false")
            check(follow.getAttribute("android:order") == "0" && reset.getAttribute("android:order") == "3")
        }
    }

    private fun checkDeclaration(output: File, seeded: Boolean) {
        val file = resourceFile(DECLARATION)
        file.copyTo(output.resolve(DECLARATION))
        val root = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file).documentElement
        check(root.tagName == "morphe-add-on-preferences")
        val nodes = root.getElementsByTagName("*")
        val elements = (0 until nodes.length).map { nodes.item(it) as Element }
        val screen = elements.single { it.getAttribute("android:key") == SCREEN }
        val target = screen.parentNode as Element
        check(target.parentNode == root && target.tagName == "screen")
        check(target.getAttribute("key") == "morphe_captions_screen")
        check(target.getAttribute("after") == "morphe_captions_presentation")
        checkScreen(screen)
        if (seeded) {
            val peer = elements.single { it.getAttribute("android:key") == "third_party_caption" }
            check(peer.parentNode == target && peer.getAttribute("android:title") == "Other captions")
            val other = elements.single { it.getAttribute("android:key") == "third_party_other" }
            check((other.parentNode as Element).getAttribute("key") == "other_screen")
        }
    }

    private data class Snapshot(val manifest: String, val network: String?, val reference: String, val rows: Int,
                                val hostPages: Map<String, String>)

    private fun snapshot(output: File, composed: Boolean): Snapshot {
        output.mkdirs()
        var reference = ""
        val manifest = document("AndroidManifest.xml").use { doc ->
            reference = (doc.getElementsByTagName("application").item(0) as Element).getAttribute(NETWORK)
            canonical(doc.documentElement)
        }
        resourceFile("AndroidManifest.xml").copyTo(output.resolve("AndroidManifest.xml"))
        val network = if (reference.startsWith("@xml/")) {
            val path = "res/xml/${reference.removePrefix("@xml/")}.xml"
            val content = document(path).use { canonical(it.documentElement) }
            resourceFile(path).copyTo(output.resolve("network-security.xml"))
            content
        } else null
        var rows = 0
        val hostPages = mutableMapOf<String, String>()
        val pages = listDecodableFiles("res/xml/*").filter {
            File(it).nameWithoutExtension in listOf("settings_fragment", "settings_fragment_cairo",
                "morphe_prefs", "morphe_prefs_icons", "morphe_prefs_icons_bold")
        }
        check(pages.isNotEmpty())
        for (path in pages) {
            document(path).use { doc ->
                val nodes = doc.getElementsByTagName("*")
                val elements = (0 until nodes.length).mapNotNull { nodes.item(it) as? Element }
                val screens = elements.filter { it.getAttribute("android:key") == SCREEN }
                if (composed && path.startsWith("res/xml/morphe_prefs")) check(screens.size == 1)
                if (screens.isNotEmpty()) {
                    check(screens.size == 1)
                    val screen = screens.single()
                    checkScreen(screen)
                    if (composed) {
                        check(path.startsWith("res/xml/morphe_prefs"))
                        val parent = screen.parentNode as Element
                        check(parent.getAttribute("android:key") == "morphe_captions_screen")
                        val previous = generateSequence(screen.previousSibling) { it.previousSibling }
                            .filterIsInstance<Element>().first()
                        check(previous.getAttribute("android:key") == "morphe_captions_presentation")
                        check(!screen.hasAttribute("android:icon"))
                    } else {
                        check(path.startsWith("res/xml/settings_fragment"))
                        check(screen.parentNode == doc.documentElement)
                    }
                    rows++
                }
                val host = doc.documentElement.cloneNode(true) as Element
                val cloned = host.getElementsByTagName("*")
                val additions = (0 until cloned.length).mapNotNull { cloned.item(it) as? Element }
                    .filter { it.getAttribute("android:key") == SCREEN }
                additions.forEach { it.parentNode.removeChild(it) }
                hostPages[path] = canonical(host)
            }
            resourceFile(path).copyTo(output.resolve(File(path).name))
        }
        return Snapshot(manifest, network, reference, rows, hostPages)
    }

    private fun read(apk: File, output: File, composed: Boolean = false): Snapshot {
        var result: Snapshot? = null
        val probe = patch { execute { result = snapshot(output.resolve("decoded"), composed) } }
        Patcher(PatcherConfig(apkFile = apk, temporaryFilesPath = output.resolve("session"))).use { patcher ->
            patcher += setOf(probe)
            runBlocking { patcher().collect { check(it.exception == null) { it.exception.toString() } } }
        }
        return checkNotNull(result)
    }

    @JvmStatic fun main(args: Array<String>) {
        val values = args.toList().chunked(2).associate { it[0].removePrefix("--") to it[1] }
        val input = File(values.getValue("input")).canonicalFile
        val output = File(values.getValue("output")).canonicalFile
        check(!output.exists()) { "Preserve prior evidence" }; output.mkdirs()
        val composed = values.getValue("expect") == "composed"
        val before = read(input, output.resolve("before"), composed)
        if (composed) {
            check(before.rows == 3)
            ZipFile(input).use { check(it.getEntry(DECLARATION) == null) }
            output.resolve("result.txt").writeText("PASS\nsettings_pages=${before.rows}\n")
            println("CAPTION_SETTINGS_COMPOSITION_PASS ${input.name} pages=${before.rows}")
            return
        }
        if (values.getValue("expect") == "snapshot") {
            output.resolve("result.txt").writeText("SNAPSHOT\nnetwork=${before.reference}\nsettings_pages=${before.rows}\n")
            println("CAPTION_RESOURCE_SNAPSHOT ${input.name} network=${before.reference} pages=${before.rows}")
            return
        }
        val addon = File(values.getValue("addon")).canonicalFile
        val patches = loadPatchesFromJar(setOf(addon)).byPatchesFile.getValue(addon)
        val all = patches.toMutableSet()
        val pending = ArrayDeque(patches)
        while (pending.isNotEmpty()) {
            pending.removeFirst().dependencies.forEach { if (all.add(it)) pending.add(it) }
        }
        val settings = all.single { it.description == "Adds the AI caption screen to the settings of Morphe." }
        val seeded = before.hostPages.containsKey("res/xml/morphe_prefs.xml")
        val peer = patch {
            execute {
                if (seeded) {
                    resourceFile(DECLARATION).writeText(
                        """<morphe-add-on-preferences xmlns:android="$ANDROID">
                            <screen $TARGET>$PEER<PreferenceScreen android:key="$SCREEN"/></screen>
                            $OTHER
                            <screen key="stale"><PreferenceScreen android:key="$SCREEN"/></screen>
                            </morphe-add-on-preferences>""".trimIndent(),
                    )
                }
            }
        }
        val inspect = patch {
            dependsOn(peer, settings)
            execute { checkDeclaration(output, seeded) }
        }
        val patched = output.resolve("patched-unsigned.apk")
        Patcher(PatcherConfig(apkFile = input, temporaryFilesPath = output.resolve("patch-session"))).use { patcher ->
            patcher += setOf(inspect)
            runBlocking { patcher().collect { check(it.exception == null) { it.exception.toString() } } }
            patcher.writeApk(patched)
        }
        val after = read(patched, output.resolve("after"))
        val expectedRows = if (seeded) 0 else before.hostPages.keys.count { it.startsWith("res/xml/settings_fragment") }
        check(before.rows == 0 && after.rows == expectedRows) { "Incorrect stock fallback: ${after.rows}, expected $expectedRows" }
        check(before.hostPages == after.hostPages) { "Existing settings rows changed" }
        ZipFile(input).use { original -> ZipFile(patched).use { result ->
            original.entries().asSequence().filter { it.name.startsWith("res/raw/") }.forEach { entry ->
                check(original.getInputStream(entry).readBytes().contentEquals(
                    result.getInputStream(checkNotNull(result.getEntry(entry.name))).readBytes())) { "Certificate bytes changed" }
            }
        } }
        if (values.getValue("expect") == "preserved") {
            check(before.manifest == after.manifest) { "Host manifest policy changed" }
            check(before.network == after.network) { "Host network policy changed" }
            ZipFile(patched).use { zip -> check(zip.getEntry("res/xml/ai_caption_network_security.xml") == null) }
        } else {
            check(values.getValue("expect") == "legacy")
            check(after.network?.contains("127.0.0.1") == true)
            check(before.network != after.network) { "Legacy positive control did not mutate policy" }
        }
        output.resolve("result.txt").writeText("PASS\nnetwork_before=${before.reference}\nnetwork_after=${after.reference}\nsettings_pages=${after.rows}\nexpect=${values.getValue("expect")}\n")
        println("CAPTION_SETTINGS_RESOURCE_PASS ${input.name} ${values.getValue("expect")} pages=${after.rows}")
    }
}
