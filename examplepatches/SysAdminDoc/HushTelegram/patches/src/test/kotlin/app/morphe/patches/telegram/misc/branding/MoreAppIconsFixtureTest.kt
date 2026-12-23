/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.branding

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.maps.ANDROID_NAMESPACE
import app.morphe.patches.telegram.misc.maps.withAndroidResourceXmlFactory
import app.morphe.util.namedRegisters
import app.morphe.util.names.TelegramNames
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.reandroid.apk.ApkModule
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.w3c.dom.Document
import org.w3c.dom.Element
import org.w3c.dom.Node
import org.xmlpull.v1.XmlPullParserFactory
import java.io.File
import java.io.StringWriter
import javax.xml.parsers.DocumentBuilderFactory

/**
 * The added icons on every declared build: Telegram's list, the launcher entries and the pictures.
 * The three have to agree on every name, since Telegram turns a launcher entry on by the name in its
 * list and Android throws for one the manifest doesn't have.
 */
class MoreAppIconsFixtureTest {
    @Rule
    @JvmField
    val temporary = TemporaryFolder()

    @Test
    fun `the patch is optional and says what to do before leaving it out`() {
        assertFalse(moreAppIconsPatch.default)
        val description = moreAppIconsPatch.description.orEmpty()
        assertTrue(description, "go back to one of Telegram's icons" in description)
    }

    @Test
    fun `Telegram's list goes through the extension and everything it did before stays`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val icons = context.resolveIconList()
            val stock = icons.host.methods.associate { it.toString() to ImmutableMethod.of(it) }
            assertTrue("$name: Telegram's own icons", stock.values.single { it.name == "<clinit>" }.strings()
                .containsAll(listOf("DefaultIcon", "VintageIcon", "AquaIcon", "PremiumIcon", "TurboIcon", "NoxIcon")))
            context.addAppIcons(icons)

            val list = context.mutableClassDefBy(icons.type)
            assertTrue("$name: the extension can reach it", AccessFlags.PUBLIC.isSet(list.accessFlags))
            assertEquals("$name: no member comes or goes", stock.keys, list.methods.map { it.toString() }.toSet())
            for (method in list.methods) {
                val before = stock.getValue(method.toString())
                val after = method.controlBody().map { it.text() }
                if (method.name == "<clinit>") {
                    val own = before.controlBody().map { it.text() }
                    assertEquals("$name: Telegram's icons first", own.dropLast(1), after.take(own.size - 1))
                    val added = method.controlBody().drop(own.size - 1)
                    assertEquals(name, listOf(Opcode.SGET_OBJECT, Opcode.CONST_STRING, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT,
                        Opcode.CHECK_CAST, Opcode.SPUT_OBJECT, Opcode.RETURN_VOID), added.map { it.opcode })
                    assertEquals("$name: the list goes in", icons.all, added[0].raw())
                    assertEquals("$name: and comes back", icons.all, added[5].raw())
                    assertEquals(name, APP_ICONS_HOOK, added[2].raw())
                    assertEquals("$name: the list, then the colors", listOf(0, 1), added[2].namedRegisters())
                    val table = TelegramNames.of(context)
                    assertEquals("$name: every color with Telegram's own name for it",
                        AddedIcon.entries.map { it.color to "Lorg/telegram/messenger/R\$string;->${it.telegramName}:I" },
                        added[1].raw()!!.split(";").map { part -> part.split(":").let { (color, id) -> color to table.resourceField(id.toInt()) } })
                } else {
                    assertEquals("$name: ${method.name}", before.controlBody().map { it.text() }, after)
                }
                val access = if (method.name == "<init>" && method.parameterTypes.map { it.toString() } == ICON_PARAMETERS)
                    before.accessFlags and AccessFlags.PRIVATE.value.inv() or AccessFlags.PUBLIC.value else before.accessFlags
                assertEquals("$name: ${method.name}'s access", access, method.accessFlags)
            }

            val made = context.mutableClassDefBy(APP_ICONS).methods.single { it.name == "icon" }.controlBody()
            assertEquals("$name: Telegram's own class makes them", "${icons.type}-><init>(${ICON_PARAMETERS.joinToString("")})V",
                made.single { it.opcode == Opcode.INVOKE_DIRECT_RANGE }.raw())
            val premium = made.single { it is WideLiteralInstruction }
            assertEquals("$name: never a Premium icon", listOf(7) to 0L, premium.namedRegisters() to (premium as WideLiteralInstruction).wideLiteral)
        }
    }

    /** The order the extension's stub hands Telegram an icon's two pictures and its name in. */
    @Test
    fun `the picker draws the first picture under the second and shows the name`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val list = PatchContexts.of(ExtensionDex.classes() + hosts(build)).resolveIconList().host
            val maker = list.methods.single { it.name == "<init>" }
            val stores = maker.controlBody().filter { it.opcode in setOf(Opcode.IPUT, Opcode.IPUT_OBJECT, Opcode.IPUT_BOOLEAN) }
                .associate { it.namedRegisters()[0] to it.raw()!! }
            // What the constructor is given sits at the end of its registers, in order.
            val first = maker.implementation!!.registerCount - ICON_PARAMETERS.size
            val (entry, background, foreground) = listOf(2, 3, 4).map { stores.getValue(first + it) }
            val title = stores.getValue(first + 5)
            assertTrue("$name: $entry", entry.endsWith(":Ljava/lang/String;"))
            val rows = FixtureDex.methodsWhere(build, { true }) { method ->
                val read = method.implementation?.instructions?.mapNotNull { it.raw() }?.toSet() ?: emptySet()
                read.containsAll(listOf(background, foreground, title)) && read.any { it.endsWith(SET_PICTURE) }
            }
            assertEquals("$name: one kind of row draws an icon", 1, rows.size)
            val row = rows.single().controlBody()
            assertTrue("$name: under, ${row.firstCallWith(background)}", row.firstCallWith(background).endsWith(SET_PICTURE))
            assertTrue("$name: over, ${row.firstCallWith(foreground)}", row.firstCallWith(foreground).endsWith("->setForeground(I)V"))
        }
    }

    @Test
    fun `every declared build's manifest gains a switched off entry for each icon and nothing else changes`() = withAndroidResourceXmlFactory {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val xml = fixtureManifest(build)
            val stock = document(xml)
            val result = document(xml).also { it.addIconEntries() }
            val default = resolveLaunchers(stock).second
            val added = aliases(result).filter { entry -> AddedIcon.entries.any { it.entry == entry.getAttribute("android:name") } }
            assertEquals(name, AddedIcon.entries.map { it.entry }, added.map { it.getAttribute("android:name") })
            for ((icon, entry) in AddedIcon.entries.zip(added)) {
                assertEquals("$name: off until it's picked", "false", entry.getAttribute("android:enabled"))
                assertEquals("@drawable/${icon.picture}", entry.getAttribute("android:icon"))
                assertEquals("@drawable/${icon.picture}", entry.getAttribute("android:roundIcon"))
                assertFalse("$name: the app's own name", entry.hasAttribute("android:label"))
                assertEquals("$name: opens Telegram", default.getAttribute("android:targetActivity"), entry.getAttribute("android:targetActivity"))
                assertEquals("$name: the same launcher filter and shortcuts", state(default)[2], state(entry)[2])
            }
            added.forEach { it.parentNode.removeChild(it) }
            assertEquals("$name: the rest", state(stock.documentElement), state(result.documentElement))
        }
    }

    @Test
    fun `the entries go in after the icon patch's and take the app's new name`() {
        val manifest = document(manifest(alias = "android:label=\"@string/AppName\" android:enabled=\"true\""))
        showIcon(manifest, "Hush")
        manifest.addIconEntries()
        val entry = aliases(manifest).last()
        assertEquals(AddedIcon.entries.last().entry, entry.getAttribute("android:name"))
        assertFalse(entry.hasAttribute("android:label"))
        assertEquals("@drawable/hush_icon_black", entry.getAttribute("android:icon"))
        assertEquals("the default entry stays on", "true", resolveLaunchers(manifest).second.getAttribute("android:enabled"))
    }

    @Test
    fun `a manifest this can't add to refuses unchanged`() {
        val taken = document(manifest().replace("org.telegram.messenger.VintageIcon", AddedIcon.GREEN.entry))
        val before = state(taken.documentElement)
        refuses("already has ${AddedIcon.GREEN.entry}") { taken.addIconEntries() }
        assertEquals(before, state(taken.documentElement))
        refuses("") { document(manifest().replace(DEFAULT_ICON, "a.B")).addIconEntries() }
    }

    @Test
    fun `every picture a name stands for is written, for old and new launchers`() {
        val res = temporary.newFolder("res").apply { resolve("drawable").mkdirs(); resolve("drawable/stock.xml").writeText("stock") }
        writeIconFiles(res)
        assertEquals("stock", res.resolve("drawable/stock.xml").readText())
        for (density in ICON_DENSITIES) {
            assertArrayEquals(density, bundledIconPictures().getValue("mipmap-$density/${ICON}_monochrome.png"),
                res.resolve("mipmap-$density/$ICON_SHAPE.png").readBytes())
        }
        fun parsed(path: String) = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(res.resolve(path)).documentElement
        fun Element.solid() = (getElementsByTagName("solid").item(0) as Element).getAttribute("android:color")
        for (icon in AddedIcon.entries) {
            assertNotEquals("${icon.color}: the plane shows", icon.background, icon.glyph)
            val background = parsed("drawable/${icon.picture}_background.xml")
            assertEquals("shape", background.tagName)
            assertEquals(icon.background, background.solid())
            val foreground = parsed("drawable/${icon.picture}_foreground.xml")
            assertEquals("bitmap", foreground.tagName)
            assertEquals(icon.glyph, foreground.getAttribute("android:tint"))
            assertEquals("@mipmap/$ICON_SHAPE", foreground.getAttribute("android:src"))
            val old = parsed("drawable/${icon.picture}.xml")
            assertEquals("layer-list", old.tagName)
            assertEquals(icon.background, old.solid())
            val new = parsed("drawable-v26/${icon.picture}.xml")
            assertEquals("adaptive-icon", new.tagName)
            val layers = (0 until new.childNodes.length).map { new.childNodes.item(it) }.filterIsInstance<Element>()
            assertEquals(listOf("background" to "@drawable/${icon.picture}_background", "foreground" to "@drawable/${icon.picture}_foreground",
                "monochrome" to "@mipmap/$ICON_SHAPE"), layers.map { it.tagName to it.getAttribute("android:drawable") })
            for (root in listOf(background, foreground, old, new)) assertEquals(ANDROID_NAMESPACE, root.getAttribute("xmlns:android"))
        }
        assertEquals("no two look alike", AddedIcon.entries.size, AddedIcon.entries.map { it.background }.toSet().size)
    }

    @Test
    fun `a list of another shape refuses`() {
        val list = hosts(Fixtures.declaredBuilds().first()).single() as FixtureDex.FixtureClassDef
        val shorter = list.methods.map { method ->
            if (method.name != "<init>") method else ImmutableMethod(method.definingClass, method.name, method.parameters.dropLast(1),
                method.returnType, method.accessFlags, method.annotations, method.hiddenApiRestrictions, method.implementation)
        }
        val other = FixtureDex.FixtureClassDef(list.versionCode, ImmutableClassDef(list.type, list.accessFlags, list.superclass,
            list.interfaces, list.sourceFile, list.annotations, list.fields, shorter))
        refuses("from other parts") { PatchContexts.of(ExtensionDex.classes() + other).resolveIconList() }
        refuses("missing or ambiguous") { PatchContexts.of(ExtensionDex.classes()).resolveIconList() }
    }

    /** Telegram's icon list, which is all the patch reads of the app's code. */
    private fun hosts(build: File): List<ClassDef> = FixtureDex.classesWhere(build, { true }) { method ->
        method.name == "<clinit>" && method.strings().containsAll(listOf("DefaultIcon", "VintageIcon"))
    }

    private fun Method.strings() = controlBody().mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }.toSet()
    private fun Instruction.text() = listOf(opcode, namedRegisters(), controlRef(), (this as? WideLiteralInstruction)?.wideLiteral)

    /** What an instruction names, as this build's dex holds it, or the text it loads. */
    private fun Instruction.raw(): String? = (this as? ReferenceInstruction)?.reference?.let { (it as? StringReference)?.string ?: it.toString() }

    /** The first call that takes the number read from [field]. */
    private fun List<Instruction>.firstCallWith(field: String): String {
        val read = indexOfFirst { it.raw() == field }
        val register = this[read].namedRegisters().first()
        return drop(read + 1).first { (it as? ReferenceInstruction)?.reference is MethodReference && register in it.namedRegisters() }.raw()!!
    }

    private fun refuses(why: String, action: () -> Unit) {
        try {
            action()
        } catch (expected: PatchException) {
            assertTrue(expected.message.orEmpty(), why in expected.message.orEmpty())
            return
        }
        fail("accepted: $why")
    }

    private fun aliases(manifest: Document) =
        manifest.getElementsByTagName("activity-alias").let { nodes -> (0 until nodes.length).map { nodes.item(it) as Element } }

    private fun fixtureManifest(build: File): String = ApkModule.loadApkFile(build).use { module ->
        module.tableBlock // Attach the resource package the manifest decoder names references with.
        val xml = StringWriter()
        module.androidManifest.serialize(XmlPullParserFactory.newInstance().newSerializer().apply { setOutput(xml) })
        xml.toString()
    }

    private fun document(xml: String): Document =
        DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml.byteInputStream())

    private fun manifest(alias: String = "") = "<manifest xmlns:android=\"$ANDROID_NAMESPACE\" package=\"org.telegram.messenger.web\">" +
        "<application android:label=\"Telegram\" android:icon=\"@mipmap/ic_launcher\">" +
        "<activity android:name=\"org.telegram.ui.LaunchActivity\" />" +
        "<activity-alias android:name=\"$DEFAULT_ICON\" android:targetActivity=\"org.telegram.ui.LaunchActivity\" $alias />" +
        "<activity-alias android:name=\"org.telegram.messenger.VintageIcon\" android:targetActivity=\"org.telegram.ui.LaunchActivity\" />" +
        "</application></manifest>"

    private fun state(node: Node): List<Any?> {
        val attributes = (0 until (node.attributes?.length ?: 0)).map { node.attributes.item(it) }
            .map { it.nodeName to it.nodeValue }.sortedBy { it.first }
        val children = (0 until node.childNodes.length).map { node.childNodes.item(it) }.filter { it.nodeType == Node.ELEMENT_NODE }
        return listOf(node.nodeName, attributes, children.map { state(it) })
    }

    private companion object {
        const val SET_PICTURE = "->setImageResource(I)V"
    }
}
