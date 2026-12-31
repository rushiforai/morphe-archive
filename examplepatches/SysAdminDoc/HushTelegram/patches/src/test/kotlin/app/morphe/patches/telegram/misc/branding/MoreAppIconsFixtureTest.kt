/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.branding

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.InternalApi
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.resource.ResourceMode
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.maps.ANDROID_NAMESPACE
import app.morphe.patches.telegram.misc.maps.withAndroidResourceXmlFactory
import app.morphe.util.namedRegisters
import app.morphe.util.names.TelegramNames
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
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
                    val handed = added[1].raw()!!.split(";").map { part -> part.split(":").let { (key, id) -> key to id.toInt() } }
                    assertEquals("$name: every color with Telegram's own name for it",
                        AddedIcon.entries.map { it.color to "Lorg/telegram/messenger/R\$string;->${it.telegramName}:I" },
                        handed.take(AddedIcon.entries.size).map { (color, id) -> color to table.resourceField(id) })
                    assertEquals("$name: then each plane with the number the extension names it by",
                        listOf("PlaneNavy" to -1, "PlaneSilver" to -2, "PlaneCrimson" to -3, "PlaneForest" to -4,
                            "PlaneEmber" to -5, "PlaneMocha" to -6), handed.drop(AddedIcon.entries.size))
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

    /**
     * The plane icons' names (#188): the picker and the note after a pick both read an icon's name
     * straight into one LocaleController lookup, and that lookup asks the extension first for any
     * negative number, which no string of Telegram's has.
     */
    @Test
    fun `every place Telegram shows an icon's name asks one lookup, which hands the extension the plane icons`() {
        val title = ExtensionDex.classes().single { it.type == APP_ICONS }.methods.single { it.name == "title" }
        assertEquals(APP_ICONS_TITLE, "${title.definingClass}->${title.name}(${title.parameterTypes.joinToString("")})${title.returnType}")
        assertTrue("the lookup can call it", AccessFlags.STATIC.isSet(title.accessFlags) && AccessFlags.PUBLIC.isSet(title.accessFlags))
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val list = hosts(build)
            val field = PatchContexts.of(ExtensionDex.classes() + list).resolveIconList().title
            val locale = checkNotNull(TelegramNames.forVersionCode(build.nameWithoutExtension.substringAfterLast('-'))) { name }
                .type("Lorg/telegram/messenger/LocaleController;")
            val readers = FixtureDex.classesWhere(build, { true }) { method ->
                method.definingClass == locale || method.controlBody().any { it.opcode == Opcode.IGET && it.raw() == field }
            }.filter { it.type != list.single().type }
            assertEquals("$name: the picker's rows and the note after a pick", 2, readers.count { it.type != locale })
            val context = PatchContexts.of(ExtensionDex.classes() + list + readers)
            val lookup = context.resolveIconTitles(context.resolveIconList())
            assertEquals("$name: LocaleController's own", locale, lookup.definingClass)
            assertEquals(name, listOf("I", "Ljava/lang/String;"), lookup.parameterTypes.map { it.toString() })
            val stock = lookup.controlBody().map { it.text() }

            nameOwnIcons(lookup)
            val body = lookup.controlBody()
            assertEquals(name, listOf(Opcode.IF_GEZ, Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT, Opcode.NOP),
                body.take(5).map { it.opcode })
            val id = lookup.implementation!!.registerCount - 2
            assertEquals("$name: only a negative number goes to the extension", listOf(id), body[0].namedRegisters())
            assertEquals("$name: Telegram's own strings go on to its lookup", 4,
                (body[0] as BuilderOffsetInstruction).target.location.index)
            assertEquals("$name: the number and the key", listOf(id, id + 1), body[1].namedRegisters())
            assertEquals(name, APP_ICONS_TITLE, body[1].raw())
            assertEquals(name, listOf(id + 1), body[2].namedRegisters())
            assertEquals(name, listOf(id + 1), body[3].namedRegisters())
            assertEquals("$name: and the lookup is Telegram's after that", stock, body.drop(5).map { it.text() })
        }
    }

    /**
     * The plane is Telegram's own picture (#188): the one Telegram's Nox draws over its dark color, on
     * Plus Messenger too, where the default icon is Plus's own. The themed shape is Telegram's as well.
     */
    @Test
    fun `the plane icons draw the plane Telegram's own Nox draws, on every declared build`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val start = hosts(build).single().methods.single { it.name == "<clinit>" }.controlBody()
            // Each icon is made by one call, its parts loaded into the registers it hands the constructor.
            val made = start.indices.filter { start[it].opcode == Opcode.INVOKE_DIRECT_RANGE }.mapNotNull { at ->
                val first = (start[at] as RegisterRangeInstruction).startRegister
                fun loaded(register: Int) = start.subList(0, at).lastOrNull { register in it.namedRegisters() }
                val entry = ((loaded(first + 3) as? ReferenceInstruction)?.reference as? StringReference)?.string
                val foreground = (loaded(first + 5) as? NarrowLiteralInstruction)?.narrowLiteral
                if (entry == null || foreground == null) null else entry to foreground
            }.toMap()
            val nox = checkNotNull(made["NoxIcon"]) { "$name: $made" }
            ApkModule.loadApkFile(build).use { module ->
                val table = module.tableBlock
                val plane = telegramPlane(module.androidManifest.packageName)
                assertEquals("$name: $plane", nox, checkNotNull(table.getResource(table.pickOne(), "mipmap", plane)) { "$name: no $plane" }.resourceId)
                assertTrue("$name: the themed shape", table.getResource(table.pickOne(), "drawable", THEMED_PLANE) != null)
            }
        }
    }

    /**
     * The whole resource side on the telegram.org build, whose resource files carry short random
     * names: the pictures go in, Morphe finds Telegram's plane by name, and the app builds again with
     * each plane icon drawing Telegram's own picture and themed shape.
     */
    @OptIn(InternalApi::class)
    @Test
    fun `the telegram org build gets the plane icons and builds again`() {
        val build = Fixtures.declaredBuilds().first { it.name.startsWith("telegram-web-") }
        val work = temporary.newFolder()
        val config = PatcherConfig(apkFile = build, temporaryFilesPath = File(work, "patcher"))
        val context = ResourcePatchContext::class.java.getConstructor(PatcherConfig::class.java).newInstance(config)
        fun call(on: Any, name: String, vararg mode: ResourceMode) =
            on.javaClass.getMethod("$name\$morphe_patcher", *mode.map { it.javaClass }.toTypedArray()).invoke(on, *mode)
        call(config, "initializeTemporaryFilesDirectories")
        call(config, "setResourceMode", ResourceMode.FULL)
        call(context, "decodeResources", ResourceMode.FULL)
        context.use {
            moreAppIconsResourcePatch.execute(context)
            requested = true
            moreAppIconsResourcePatch.finalize(context)
            val resources = checkNotNull(context.get()?.resourcesApk) { "no resources came out" }
            ApkModule.loadApkFile(resources).use { module ->
                val table = module.tableBlock
                for (icon in PlaneIcon.entries) {
                    val adaptive = checkNotNull(table.getResource(table.pickOne(), "drawable", icon.picture)) { "no ${icon.picture}" }
                        .asSequence().filterNot { it.isNull }.single { it.resConfig.qualifiers.startsWith("-v26") }.resValue.dataAsString
                    val root = module.xml(adaptive).documentElement
                    val layers = (0 until root.childNodes.length).map { root.childNodes.item(it) }.filterIsInstance<Element>()
                        .associate { it.tagName to it.getAttribute("android:drawable").substringAfter('@').substringAfter(':') }
                    assertEquals(icon.color, mapOf("background" to "drawable/${icon.picture}_background",
                        "foreground" to "mipmap/icon_foreground_sa", "monochrome" to "drawable/$THEMED_PLANE"), layers)
                }
                val xml = StringWriter()
                module.androidManifest.serialize(XmlPullParserFactory.newInstance().newSerializer().apply { setOutput(xml) })
                val entries = aliases(document(xml.toString())).map { it.getAttribute("android:name") }
                assertTrue(entries.toString(), entries.containsAll(LISTED_ICONS.map { it.entry }))
            }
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
            val added = aliases(result).filter { entry -> LISTED_ICONS.any { it.entry == entry.getAttribute("android:name") } }
            assertEquals(name, LISTED_ICONS.map { it.entry }, added.map { it.getAttribute("android:name") })
            assertEquals(name, 16, added.size)
            for ((icon, entry) in LISTED_ICONS.zip(added)) {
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
        assertEquals(PlaneIcon.MOCHA.entry, entry.getAttribute("android:name"))
        assertEquals("org.telegram.messenger.HushPlaneMochaIcon", entry.getAttribute("android:name"))
        assertFalse(entry.hasAttribute("android:label"))
        assertEquals("@drawable/hush_icon_planemocha", entry.getAttribute("android:icon"))
        assertEquals("the default entry stays on", "true", resolveLaunchers(manifest).second.getAttribute("android:enabled"))
    }

    @Test
    fun `a manifest this can't add to refuses unchanged`() {
        val taken = document(manifest().replace("org.telegram.messenger.VintageIcon", AddedIcon.GREEN.entry))
        val before = state(taken.documentElement)
        refuses("already has ${AddedIcon.GREEN.entry}") { taken.addIconEntries() }
        assertEquals(before, state(taken.documentElement))
        val plane = document(manifest().replace("org.telegram.messenger.VintageIcon", PlaneIcon.SILVER.entry))
        refuses("already has ${PlaneIcon.SILVER.entry}") { plane.addIconEntries() }
        refuses("") { document(manifest().replace(DEFAULT_ICON, "a.B")).addIconEntries() }
    }

    @Test
    fun `every picture a name stands for is written, for old and new launchers`() {
        val res = temporary.newFolder("res").apply { resolve("drawable").mkdirs(); resolve("drawable/stock.xml").writeText("stock") }
        writeIconFiles(res, "icon_foreground_sa")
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

        fun Element.gradient() = (getElementsByTagName("gradient").item(0) as Element).let { gradient ->
            listOf("angle", "startColor", "endColor").map { gradient.getAttribute("android:$it") }
        }
        fun Element.layers() = (0 until childNodes.length).map { childNodes.item(it) }.filterIsInstance<Element>()
            .map { it.tagName to it.getAttribute("android:drawable") }
        for (icon in PlaneIcon.entries) {
            val colors = listOf(icon.angle.toString(), icon.start, icon.end)
            val background = parsed("drawable/${icon.picture}_background.xml")
            assertEquals(listOf("shape", colors), listOf(background.tagName, background.gradient()))
            assertEquals("${icon.color}: Telegram's own plane, never a copy", listOf("item" to "@mipmap/icon_foreground_sa"),
                parsed("drawable/${icon.picture}_foreground.xml").layers())
            val old = parsed("drawable/${icon.picture}.xml")
            assertEquals(colors, old.gradient())
            assertEquals("@mipmap/icon_foreground_sa", old.layers().last().second)
            assertEquals(listOf("background" to "@drawable/${icon.picture}_background", "foreground" to "@mipmap/icon_foreground_sa",
                "monochrome" to "@drawable/icon_plane"), parsed("drawable-v26/${icon.picture}.xml").layers())
        }
        assertEquals("no two look alike", PlaneIcon.entries.size, PlaneIcon.entries.map { it.start to it.end }.toSet().size)
        assertEquals("Plus Messenger's plane is its Nox's", "icon_2_foreground_sa", telegramPlane("org.telegram.plus"))
        assertEquals("icon_foreground_sa", telegramPlane("org.telegram.messenger.web"))
        assertEquals("icon_foreground_sa", telegramPlane("org.telegram.messenger"))
    }

    /**
     * Policy (#188): none of the planes may pass for an icon Telegram sells or gives away. Telegram's
     * Premium icons are Premium, Turbo and Nox, and the brief rules out anything black, dark, gold or
     * close to them, so every plane background stays well lit and none is gold or violet.
     */
    @Test
    fun `no plane is dark, gold or violet, so none passes for a Premium icon`() {
        fun hsl(color: String): Triple<Double, Double, Double> {
            val (r, g, b) = listOf(3, 5, 7).map { color.substring(it, it + 2).toInt(16) / 255.0 }
            val max = maxOf(r, g, b)
            val min = minOf(r, g, b)
            val lightness = (max + min) / 2
            val saturation = if (max == min) 0.0 else (max - min) / (1 - kotlin.math.abs(2 * lightness - 1))
            val hue = when {
                max == min -> 0.0
                max == r -> 60 * (((g - b) / (max - min)).mod(6.0))
                max == g -> 60 * ((b - r) / (max - min) + 2)
                else -> 60 * ((r - g) / (max - min) + 4)
            }
            return Triple(hue, saturation, lightness)
        }
        // Nox, Telegram's Premium dark icon, is #142133: lightness 0.14.
        val nox = hsl("#FF142133").third
        for (icon in PlaneIcon.entries) {
            val (startHue, startSaturation, start) = hsl(icon.start)
            val (endHue, endSaturation, end) = hsl(icon.end)
            assertTrue("${icon.color} is lit well past Nox", (start + end) / 2 > nox + 0.15)
            for ((hue, saturation) in listOf(startHue to startSaturation, endHue to endSaturation)) {
                if (saturation < 0.15) continue
                assertFalse("${icon.color} isn't gold", hue in 40.0..65.0)
                assertFalse("${icon.color} isn't violet or pink like Premium and Turbo", hue in 250.0..340.0)
            }
        }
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

    /** A compiled XML file of [this] APK as text, its references named. */
    private fun ApkModule.xml(path: String): Document {
        val xml = StringWriter()
        val document = loadResXmlDocument(path)
        document.setPackageBlock(tableBlock.pickOne())
        document.serialize(XmlPullParserFactory.newInstance().newSerializer().apply { setOutput(xml) })
        return document(xml.toString())
    }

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
