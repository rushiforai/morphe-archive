/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.clone

import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.telegram.misc.maps.readResourceXml
import app.morphe.patches.telegram.misc.maps.withAndroidResourceXmlFactory
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.reandroid.apk.ApkModule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.w3c.dom.Document
import org.w3c.dom.Element
import org.xmlpull.v1.XmlPullParserFactory
import java.io.File
import java.io.StringWriter

/**
 * The copy's own names on every declared build: the manifest, the account files and the code. Each
 * check holds what the patch leaves alone to the original as closely as what it moves, since a name
 * moved by mistake (a class, an action Telegram listens for) breaks the copy as surely as one missed.
 */
class CloneInstallFixtureTest {
    @Rule
    @JvmField
    val temporary = TemporaryFolder()

    private val File.own: String
        get() = AppCompatibilities.telegram().mapNotNull { it.packageName }.single { name.startsWith("${Fixtures.prefix(it)}-") }

    @Test
    fun `the patch is optional and Morphe Manager can tell its build is a copy`() {
        assertFalse(cloneInstallPatch.default)
        // Manager reads this exact key off a picked patch before it files a build under its own card.
        assertEquals(setOf("packageName", "cloneAppName"), cloneInstallPatch.options.keys)
        assertEquals("Default", cloneInstallPatch.options["packageName"].default)
        assertTrue(cloneInstallPatch.options["packageName"].required)
        assertNull(cloneInstallPatch.options["cloneAppName"].default)
        assertFalse(cloneInstallPatch.options["cloneAppName"].required)
    }

    @Test
    fun `the app ID is the app's own with an ending unless a usable one is typed`() {
        for (left in listOf(null, "", "  ", "Default", " Default ")) {
            assertEquals("org.telegram.plus.hush", copyId(left, "org.telegram.plus"))
            assertTrue(isCopyIdOption(left))
        }
        assertEquals("org.telegram.messenger.web.hush", copyId("Default", "org.telegram.messenger.web"))
        assertEquals("com.example.Second_2", copyId(" com.example.Second_2 ", "org.telegram.plus"))
        val taken = listOf("org.telegram.messenger", "org.telegram.messenger.web", "org.telegram.messenger.beta",
            "org.telegram.plus", "org.telegram.plus.beta", "Org.Telegram.Plus")
        val malformed = listOf("telegram", "com..two", ".com.two", "com.two.", "com.2two", "com.two words", "com.two-three",
            "com.two\"", "com.two;x", "com." + "x".repeat(150))
        for (id in taken + malformed) {
            assertFalse(id, isCopyIdOption(id))
            refuses(id) { copyId(id, "org.telegram.plus") }
        }
        assertTrue(isCopyId("com." + "x".repeat(146)))
    }

    @Test
    fun `every declared build's manifest names the copy and nothing else changes`() = withAndroidResourceXmlFactory {
        for (build in Fixtures.declaredBuilds()) {
            val own = build.own
            val copy = "$own.hush"
            val stock = manifest(build)
            val renamed = manifest(build).also { it.renameForCopy(own, copy, null) }
            val changes = changes(stock.documentElement, renamed.documentElement)

            val declared = elements(stock).filter { it.tagName == "permission" }.map { it.getAttribute("android:name") }.toSet()
            assertTrue("${build.name}: Telegram declares its own permissions", declared.size >= 2 && declared.all { it.startsWith("$own.") })
            val expected = buildList {
                add(Change("manifest", "package", own, copy))
                for (element in elements(stock)) for (at in 0 until element.attributes.length) {
                    val attribute = element.attributes.item(at)
                    val value = attribute.nodeValue
                    val moved = when (attribute.nodeName) {
                        "android:authorities" -> if (value.startsWith("$own.")) copy + value.removePrefix(own) else value // Android Auto's, asked about in queries, stays.
                        "android:permission", "android:readPermission", "android:writePermission" ->
                            if (value in declared) copy + value.removePrefix(own) else value
                        "android:name" -> if (element.tagName.contains("permission") && value in declared) copy + value.removePrefix(own) else value
                        "android:taskAffinity" -> when {
                            value.isEmpty() -> value
                            value.startsWith("$own.") -> copy + value.removePrefix(own)
                            else -> "$copy.$value"
                        }
                        "android:mimeType" -> value.replace("vnd.${accountType(own)}.android.", "vnd.$copy.android.")
                        "android:label" -> if (element.tagName == "application") defaultCopyName(own) else value
                        else -> value
                    }
                    if (moved != value && element.tagName != "manifest") add(Change(element.tagName, attribute.nodeName, value, moved))
                }
            }
            assertEquals("${build.name}: only the copy's own names change", expected.map { it.toString() }.sorted(), changes.map { it.toString() }.sorted())

            // What the two installs would fight over: each kind is there to be moved, and none is left.
            val kinds = changes.groupingBy { it.attribute }.eachCount()
            assertEquals("${build.name}: every provider", if (own == AppCompatibilities.PLUS_PACKAGE) 10 else 6, kinds["android:authorities"])
            assertEquals("${build.name}: every contact entry", 3, kinds["android:mimeType"])
            assertEquals("${build.name}: every task", if (own == AppCompatibilities.PLUS_PACKAGE) 4 else 3, kinds["android:taskAffinity"])
            assertEquals("${build.name}: the name under the icon", 1, kinds["android:label"])
            for (provider in elements(renamed).filter { it.tagName == "provider" && (it.parentNode as Element).tagName == "application" }) {
                assertTrue(provider.getAttribute("android:authorities"), provider.getAttribute("android:authorities").startsWith("$copy."))
            }
        }
    }

    @Test
    fun `the name under the icon is the typed one, the icon patch's or Telegram Clone`() = withAndroidResourceXmlFactory {
        fun label(own: String, before: String, typed: String?): String {
            val manifest = document(manifestXml(own, label = before)).also { it.renameForCopy(own, "$own.hush", typed) }
            return elements(manifest).single { it.tagName == "application" }.getAttribute("android:label")
        }
        for (own in listOf(AppCompatibilities.TELEGRAM_PACKAGE, AppCompatibilities.TELEGRAM_WEB_PACKAGE)) {
            assertEquals("Telegram Clone", label(own, "@string/AppName", null))
        }
        assertEquals("Plus Clone", label(AppCompatibilities.PLUS_PACKAGE, "@string/AppName", null))
        assertEquals("Work", label(AppCompatibilities.PLUS_PACKAGE, "@string/AppName", "Work"))
        assertEquals("a name another patch wrote stays", "Hush", label(AppCompatibilities.PLUS_PACKAGE, "Hush", null))
        assertEquals("the copy's own name wins", "Work", label(AppCompatibilities.PLUS_PACKAGE, "Hush", "Work"))
    }

    @Test
    fun `a manifest the copy can't share a phone with is refused unchanged`() = withAndroidResourceXmlFactory {
        val own = AppCompatibilities.PLUS_PACKAGE
        val shapes = mapOf(
            "another app's manifest" to manifestXml("org.example.other"),
            "a provider named after another app" to manifestXml(own, extra = "<provider android:name=\"a.B\" android:authorities=\"$own.x;org.example.shared\" />"),
            "a provider without an address" to manifestXml(own, extra = "<provider android:name=\"a.B\" />"),
            "a provider that only starts like the app" to manifestXml(own, extra = "<provider android:name=\"a.B\" android:authorities=\"${own}x.y\" />"),
            "a permission named after another app" to manifestXml(own, outside = "<permission android:name=\"org.example.SHARED\" />"),
            "two applications" to manifestXml(own, outside = "<application />"),
        )
        for ((reason, xml) in shapes) {
            val manifest = document(xml)
            refuses(reason) { manifest.renameForCopy(own, "$own.hush", "Work") }
            assertEquals(reason, emptyList<Change>(), changes(document(xml).documentElement, manifest.documentElement))
        }
    }

    @Test
    fun `every declared build's account files name the copy and nothing else changes`() = withAndroidResourceXmlFactory {
        for (build in Fixtures.declaredBuilds()) {
            val own = build.own
            val copy = "$own.hush"
            val files = accountFiles(build)
            assertEquals("${build.name}: the four files", ACCOUNT_FILES.keys, files.keys)
            for ((path, xml) in files) {
                val renamed = document(xml)
                assertEquals("${build.name}: $path", ACCOUNT_FILES.getValue(path), renamed.renameAccount(own, copy))
                val changes = changes(document(xml).documentElement, renamed.documentElement)
                assertEquals("${build.name}: $path", ACCOUNT_FILES.getValue(path), changes.size)
                for (change in changes) {
                    assertTrue("${build.name}: $change", change.attribute in setOf("android:accountType", "android:targetPackage", "android:mimeType"))
                    assertEquals("${build.name}: $path", change.before.replace(accountType(own), copy), change.after)
                }
            }
            // Contacts reads the account type off two files and the code; a mismatch drops the account.
            for (path in listOf("res/xml/auth.xml", "res/xml/sync_contacts.xml")) {
                val renamed = document(files.getValue(path)).also { it.renameAccount(own, copy) }
                assertEquals(copy, renamed.documentElement.getAttribute("android:accountType"))
            }
        }
    }

    @Test
    fun `every declared build's code names the copy where it names itself`() {
        for (build in Fixtures.declaredBuilds()) {
            val own = build.own
            val copy = "$own.hush"
            val stock = hosts(build)
            val context = PatchContexts.of(stock)
            context.moveOwnNames(own, copy)
            val patched = mutableMapOf<String, ClassDef>()
            context.classDefForEach { patched[it.type] = it }

            val moved = mutableListOf<Pair<String, String>>()
            val left = mutableListOf<String>()
            for (cls in stock) for (method in cls.methods) {
                val after = patched.getValue(cls.type).methods.single { it.toString() == method.toString() }
                val before = method.implementation?.instructions?.toList().orEmpty()
                val now = after.implementation?.instructions?.toList().orEmpty()
                assertEquals("${build.name}: $method keeps its code", before.map { it.opcode }, now.map { it.opcode })
                for ((old, new) in before.zip(now)) {
                    val was = old.text() ?: continue
                    val text = checkNotNull(new.text())
                    if (was == text) {
                        if (was.startsWith(own) || was.contains(accountType(own))) left += was
                        continue
                    }
                    assertEquals("${build.name}: $method", (old as OneRegisterInstruction).registerA, (new as OneRegisterInstruction).registerA)
                    moved += was to text
                }
            }
            for ((was, text) in moved) {
                val name = if (was.contains(own)) own else accountType(own)
                assertEquals("${build.name}: only the ID inside the name changes", was.replaceFirst(name, copy), text)
            }

            val plus = own == AppCompatibilities.PLUS_PACKAGE
            val providers = setOf("$own.provider", "$own.notification_image_provider") + if (plus) setOf("$own.plus_provider") else emptySet()
            val contacts = listOf("profile", "call", "call.video").map { "vnd.android.cursor.item/vnd.${accountType(own)}.android.$it" }
            val content = if (plus) listOf("theme", "uri", "name", "newname").map { "content://$own.android.provider.content/$it" } else emptyList()
            val page = if (plus) listOf("package:$own") else emptyList()
            assertEquals("${build.name}: every kind of name moves",
                (providers + contacts + content + page + own + accountType(own)).toSortedSet(), moved.map { it.first }.toSortedSet())

            // Nothing the manifest moved is still asked for by its old name.
            val gone = providers + contacts + content + page
            assertEquals("${build.name}: no old provider or contact entry", emptyList<String>(), left.filter { it in gone })
            // Plus tells its own server which app a Play purchase was made in; no other bare ID stays.
            assertEquals("${build.name}: the bare ID", if (plus) 2 else 0, left.count { it == own })
            val kept = left.filter { it != own }.toSet()
            for (text in kept) assertTrue("${build.name}: $text isn't the app's own name", STAYS.any { it.matches(text) })
        }
    }

    @Test
    fun `code without the names is refused and left alone`() {
        for (build in Fixtures.declaredBuilds()) {
            val own = build.own
            val stock = hosts(build)
            for (missing in listOf("$own.provider", "vnd.android.cursor.item/vnd.${accountType(own)}.android.profile")) {
                val rest = stock.filterNot { cls -> cls.methods.any { missing in it.texts() || missing.endsWith(".provider") && ".provider" in it.texts() } }
                assertTrue("${build.name}: $missing", rest.size < stock.size)
                val context = PatchContexts.of(rest)
                refuses("${build.name} without $missing") { context.moveOwnNames(own, "$own.hush") }
                context.classDefForEach { cls ->
                    val before = rest.single { it.type == cls.type }
                    assertEquals(before.methods.flatMap { it.texts() }.sorted(), cls.methods.flatMap { it.texts() }.sorted())
                }
            }
        }
    }

    private data class Change(val tag: String, val attribute: String, val before: String, val after: String)

    /** Every attribute that differs between two documents of one shape. */
    private fun changes(before: Element, after: Element): List<Change> {
        assertEquals(before.tagName, after.tagName)
        fun Element.values() = (0 until attributes.length).map { attributes.item(it) }.associate { it.nodeName to it.nodeValue }
        fun Element.inside() = (0 until childNodes.length).map { childNodes.item(it) }.filterIsInstance<Element>()
        val was = before.values()
        val now = after.values()
        assertEquals(before.tagName, was.keys, now.keys)
        assertEquals(before.tagName, before.inside().size, after.inside().size)
        return was.keys.filter { was[it] != now[it] }.map { Change(before.tagName, it, was.getValue(it), now.getValue(it)) } +
            before.inside().zip(after.inside()).flatMap { (a, b) -> changes(a, b) }
    }

    private fun elements(document: Document): List<Element> =
        document.getElementsByTagName("*").let { nodes -> (0 until nodes.length).map { nodes.item(it) as Element } }

    private fun refuses(what: String, action: () -> Unit) {
        try {
            action()
        } catch (expected: PatchException) {
            assertTrue(expected.message.orEmpty(), expected.message.orEmpty().endsWith("Nothing was changed."))
            return
        }
        fail("accepted: $what")
    }

    private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.text() =
        ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

    private fun Method.texts(): List<String> = implementation?.instructions?.mapNotNull { it.text() } ?: emptyList()

    /** The classes with a string that holds the app's own ID or its account type. */
    private fun hosts(build: File): List<ClassDef> {
        val names = setOf(build.own, accountType(build.own))
        fun named(text: String) = names.any { it in text }
        return FixtureDex.classesWhere(build, { dex -> dex.stringSection.any(::named) }) { method -> method.texts().any(::named) }
    }

    private fun manifest(build: File): Document = ApkModule.loadApkFile(build).use { module ->
        module.tableBlock // Attach the resource package the manifest decoder names references with.
        val xml = StringWriter()
        module.androidManifest.serialize(XmlPullParserFactory.newInstance().newSerializer().apply { setOutput(xml) })
        document(xml.toString())
    }

    /** The account files as Morphe lays them out, by resource name: telegram.org's build shortens the real paths. */
    private fun accountFiles(build: File): Map<String, String> = ApkModule.loadApkFile(build).use { module ->
        module.tableBlock
        module.listResFiles().filter { it.pickOne().typeName == "xml" && "res/xml/${it.pickOne().name}.xml" in ACCOUNT_FILES }
            .associate { file ->
                "res/xml/${file.pickOne().name}.xml" to file.readAsXmlDocument().apply { setPackageBlock(file.packageBlock) }.serializeToXml()
            }
    }

    private fun document(xml: String): Document = readResourceXml(temporary.newFile().apply { writeText(xml) }, "copy")

    private fun manifestXml(own: String, label: String = "@string/AppName", extra: String = "", outside: String = "") =
        "<manifest xmlns:android=\"http://schemas.android.com/apk/res/android\" package=\"$own\">" +
            "<permission android:name=\"$own.permission.MAPS_RECEIVE\" />$outside" +
            "<application android:label=\"$label\"><provider android:name=\"a.A\" android:authorities=\"$own.provider\" />$extra</application></manifest>"

    private companion object {
        /** What names Telegram rather than this install: its store pages, actions, classes, the beta and the shared folder name. */
        val STAYS = listOf(
            Regex("https://play\\.google\\.com/store/.*"),
            Regex("org\\.telegram\\.(messenger|plus)\\.[A-Z][A-Z_]*\\.?"),
            Regex("org\\.telegram\\.messenger\\."),
            Regex("org\\.telegram\\.(messenger|plus)\\.beta"),
            Regex("org\\.telegram\\.messenger\\.web"),
            Regex("/data/data/org\\.telegram\\.messenger/files"),
        )
    }
}
