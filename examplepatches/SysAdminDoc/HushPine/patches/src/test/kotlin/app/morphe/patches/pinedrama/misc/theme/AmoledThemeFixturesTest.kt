/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.patches.pinedrama.misc.theme

import app.morphe.Fixtures
import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import java.io.ByteArrayInputStream
import java.io.File
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import javax.xml.parsers.DocumentBuilderFactory
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.w3c.dom.Document
import org.w3c.dom.Element

/**
 * AMOLED dark theme held to the declared build: which colors and style literals it paints, read
 * off the fixture's own resources and PineDrama's TUX token table, the resources the switch in
 * HushPine settings adds, through the patcher's real decode and encode, and the Compose cards and
 * comment bar the bytecode side paints.
 */
class AmoledThemeFixturesTest {
    @get:Rule val temporary = TemporaryFolder()

    /**
     * The dark app themes set a block of color tokens, the attrs PineDrama's views read for their
     * surfaces. The block opens with the run TikTok's does, an 8% white overlay, the grays #252525,
     * #121212, #252525 and #2e2e2e, then 12% and 4% white overlays, and the background grays are
     * the block's opaque dark colors other than pure black. The styles that set that run are the
     * dark blocks, the grays they point at have to be exactly the build's entry in
     * [DARK_BACKGROUND_COLORS], and no other style may point at one, since the patch rewrites the
     * color itself and a light theme sharing it would go dark too.
     */
    @Test
    fun `each fixture's background grays are the ones its dark token block sets`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val table = FixtureResourceTable(apk)
            val blocks = table.styles.filter { style ->
                table.colorReferences(style).map { table.colorValues[it] }
                    .windowed(OPENING_RUN.size).any { it == OPENING_RUN }
            }
            assertTrue("$version: no style sets the dark token block", blocks.isNotEmpty())
            val grays = blocks.flatMap { table.colorReferences(it) }.filter { name ->
                table.colorValues[name]?.let { isDarkOpaqueLiteral(it) && it != BLACK } == true
            }.toSet()
            val palette = darkBackgroundColors(version)
            assertEquals("$version: the dark token block's grays", grays, palette)

            val blockNames = blocks.map { it.name }.toSet()
            val elsewhere = table.styles.filter { it.name !in blockNames && table.colorReferences(it).any(palette::contains) }
            assertTrue("$version: other styles point at the palette: ${elsewhere.map { it.name }}", elsewhere.isEmpty())
        }
    }

    /**
     * PineDrama's sheets, panels, pages and cards fill with TUX tokens, and PineDrama carries the
     * table that answers each token's attr by name. Every token here sends its dark themes to a
     * dark literal the patch rewrites and its light ones to a value that stays light, so the
     * sheets (comments, share, the long-press panel and its cards, toasts and popovers), the full
     * pages and the cards on them all take the AMOLED color, and light mode doesn't move.
     */
    @Test
    fun `the TUX surface tokens send the dark themes to the literals the patch rewrites`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val table = FixtureResourceTable(apk)
            val tokens = tuxTokenTable(apk)
            val rewritten = surfaceStyleItems(version)
            val raised = RAISED_STYLE_ITEMS.getValue(version)
            for ((token, dark) in SURFACE_TOKENS) {
                val id = tokens[token] ?: error("$version: the token table has no $token")
                val attr = table.attrNames[id] ?: error("$version: $token's attr ${Integer.toHexString(id)} has no name")
                val values = table.styleValues(attr).toSet()
                assertEquals("$version: $token ($attr) is set twice, dark and light: $values", 2, values.size)
                assertTrue("$version: $token ($attr) reaches $dark: $values", "?attr/$dark" in values)
                val light = (values - "?attr/$dark").single().removePrefix("?attr/")
                val ceiling = if (dark in raised) RAISED_SURFACE_CEILING else 0x40
                val darkValues = table.styleValues(dark)
                assertTrue(
                    "$version: $dark is a dark opaque literal wherever it is set: $darkValues",
                    darkValues.isNotEmpty() && darkValues.all { isOpaqueLiteralUnder(it, ceiling) },
                )
                assertTrue("$version: $light stays light", table.styleValues(light).none { isOpaqueLiteralUnder(it, ceiling) })
                assertTrue("$version: the patch rewrites $dark", dark in rewritten)
            }
            val toasts = table.styleValues(SURFACE_TOKENS.getValue("UISheetFlat3"))
            assertTrue("$version: one palette's toast gray is over the plain gate: $toasts", !toasts.all(::isDarkOpaqueLiteral))
            assertTrue("$version: a dark theme's page is pure black before patching", "#ff000000" in table.styleValues(SURFACE_TOKENS.getValue("UIPageFlat1")))
            assertEquals("$version: what the patch rewrites", SURFACE_TOKENS.values.toSet() + PAGE_LITERALS.keys, rewritten)
        }
    }

    /**
     * The older app themes give the page background and its sheet sibling literals of their own,
     * #121212 and #252525 dark and white light, which notification lists and the playlist panel
     * load by id rather than through a token.
     */
    @Test
    fun `the page literals the notification lists load go dark only in a dark theme`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val table = FixtureResourceTable(apk)
            val idOf = { name: String -> table.attrNames.entries.single { it.value == name }.key }
            for ((attr, loader) in PAGE_LITERALS) {
                val (type, method) = loader
                assertTrue("$version: $type loads $attr", loadsConstant(apk, type, method, idOf(attr)))
                val values = table.styleValues(attr)
                assertTrue("$version: $attr is a literal in every theme: $values", values.isNotEmpty() && values.none { it.startsWith("?") })
                assertTrue("$version: $attr is dark in a dark theme: $values", values.any(::isDarkOpaqueLiteral))
                assertTrue("$version: $attr is light in a light theme: $values", !values.all(::isDarkOpaqueLiteral))
            }
        }
    }

    @Test
    fun `dark sheet literals take the colour and the light and translucent ones stay`() {
        val styles = parse(
            """
            <resources>
              <style name="a9z"><item name="afq">#ff282828</item><item name="ay">#FF252525</item></style>
              <style name="zb"><item name="afq">#ff1e1e1e</item><item name="ay">#ffffffff</item></style>
              <style name="z6"><item name="dy">#1effffff</item><item name="afq">?attr/aut</item></style>
              <style name="a_0"><item name="afq">#1d2026</item></style>
              <style name="zf"><item name="ahg">#ff1e1e1e</item><item name="axl">#ffffffff</item></style>
              <style name="zl"><item name="ahm">#ff1e1e1e</item><item name="aho">#ff2c2c2c</item><item name="aft">#ff1e1e1e</item></style>
              <style name="zd"><item name="as">#ff121212</item></style>
              <style name="zo"><item name="as">#ffffffff</item><item name="axz">#fff5f5f5</item><item name="avy">#ffffffff</item></style>
              <style name="a_d"><item name="aft">#1a1e24</item></style>
            </resources>
            """,
        )

        val changed = rewriteDarkStyleItems(styles, surfaceStyleItems("48.3.3"), "#000000")

        assertEquals(setOf("afq", "ay", "ahg", "ahm", "aho", "as", "aft"), changed)
        assertEquals(
            listOf(
                "#000000", "#000000", "#000000", "#ffffffff", "#1effffff", "?attr/aut", "#000000", "#000000", "#ffffffff",
                "#000000", "#000000", "#000000", "#000000", "#ffffffff", "#fff5f5f5", "#ffffffff", "#000000",
            ),
            values(styles),
        )
    }

    /** The pages' own tokens are #000000 in the dark themes, and a picked color reaches them too. */
    @Test
    fun `a picked color reaches the pages, black ones included, and light pages stay`() {
        val styles = parse(
            """
            <resources>
              <style name="zo"><item name="afl">#ff000000</item><item name="afr">#ff000000</item><item name="afn">#ff1e1e1e</item></style>
              <style name="a_k"><item name="afl">#ff0c0e12</item><item name="afr">#ff0c0e12</item><item name="afn">#ff16191d</item></style>
              <style name="a_b"><item name="afm">#ff1e1e1e</item><item name="afs">#ff1e1e1e</item></style>
              <style name="z6"><item name="auy">#ffffffff</item><item name="av4">#fff3f5f6</item><item name="av0">#fff7f8f9</item></style>
            </resources>
            """,
        )

        val changed = rewriteDarkStyleItems(styles, surfaceStyleItems("48.3.3"), "#181825")

        assertEquals(setOf("afl", "afm", "afn", "afr", "afs"), changed)
        assertEquals(
            listOf(
                "#181825", "#181825", "#181825",
                "#181825", "#181825", "#181825",
                "#181825", "#181825",
                "#ffffffff", "#fff3f5f6", "#fff7f8f9",
            ),
            values(styles),
        )
    }

    /**
     * Toasts and popover menus fill with UISheetFlat3, which the default palette sets to #3A3A3A
     * and another to #484848. A raised item goes black in all of them, the same gray on a plain
     * item stays, and so does a gray past the raised ceiling.
     */
    @Test
    fun `a raised surface item goes black in every dark palette and nothing lighter moves`() {
        val styles = parse(
            """
            <resources>
              <style name="zo"><item name="ahk">#ff3a3a3a</item></style>
              <style name="a_b"><item name="ahk">#ff484848</item><item name="aho">#ff484848</item></style>
              <style name="a_k"><item name="ahk">#ff363a41</item></style>
              <style name="x"><item name="ahk">#ff505050</item><item name="ahk">#80202020</item></style>
            </resources>
            """,
        )

        val changed = rewriteDarkStyleItems(styles, surfaceStyleItems("48.3.3"), "#000000", RAISED_STYLE_ITEMS.getValue("48.3.3"))

        assertEquals(setOf("ahk"), changed)
        assertEquals(
            listOf("#000000", "#000000", "#ff484848", "#000000", "#ff505050", "#80202020"),
            values(styles),
        )
        assertFalse(isOpaqueLiteralUnder("#ff484848", 0x40))
        assertTrue(isOpaqueLiteralUnder("#ff484848", RAISED_SURFACE_CEILING))
    }

    @Test
    fun `nothing dark to rewrite is reported as nothing changed`() {
        val styles = parse("""<resources><style name="zb"><item name="ay">#ffffffff</item></style></resources>""")
        assertTrue(rewriteDarkStyleItems(styles, surfaceStyleItems("48.3.3"), "#000000").isEmpty())
    }

    /**
     * The patch rewrites every sheet item and refuses a build whose palette it hasn't read, so the
     * palette has to be read for exactly the declared builds: a declared build without one would
     * be refused, and an undeclared one with one would get names nobody checked.
     */
    @Test
    fun `the palette is read for exactly the declared builds`() {
        assertEquals(setOf("48.3.3"), declaredVersions())
        assertEquals(declaredVersions(), DARK_BACKGROUND_COLORS.keys)
        assertEquals(declaredVersions(), SURFACE_STYLE_ITEMS.keys)
        assertEquals(declaredVersions(), RAISED_STYLE_ITEMS.keys)
        RAISED_STYLE_ITEMS.forEach { (version, raised) ->
            assertTrue("$version's raised items are surface items", SURFACE_STYLE_ITEMS.getValue(version).containsAll(raised))
        }
    }

    /** Each build moves the grays to new names, and an older build's names can be an accent or an overlay. */
    @Test
    fun `the palette is each build's own and a build never read is refused`() {
        assertEquals(setOf("yz", "z1", "z2", "z4", "zb"), darkBackgroundColors("48.3.3"))
        listOf("47.1.4", "48.1.5", "48.2.3", "48.2.4").forEach { version ->
            assertRefused { darkBackgroundColors(version) }
            assertRefused { surfaceStyleItems(version) }
        }
        assertRefused { darkBackgroundColors(null) }
        assertRefused { surfaceStyleItems(null) }
        val refusal = unreadPaletteRefusal("47.1.4")
        assertTrue(refusal, refusal.contains("PineDrama 47.1.4") && refusal.contains("nothing was changed"))
        assertTrue(refusal, refusal.endsWith("The palette is known for PineDrama 48.3.3."))
        assertTrue(unreadPaletteRefusal(null).contains("this PineDrama build"))
    }

    @Test
    fun `a dark opaque literal is six or eight hex digits with every channel under 40`() {
        assertTrue(isDarkOpaqueLiteral("#282828"))
        assertTrue(isDarkOpaqueLiteral("#FF161823"))
        assertTrue(isDarkOpaqueLiteral(" #ff3f3f3f "))
        assertFalse(isDarkOpaqueLiteral("#404040"))
        assertFalse(isDarkOpaqueLiteral("#80000000"))
        assertFalse(isDarkOpaqueLiteral("#fff"))
        assertFalse(isDarkOpaqueLiteral("@color/a40"))
        assertFalse(isDarkOpaqueLiteral("?attr/ags"))
    }

    @Test
    fun `the switch is patched in unless its option is turned off`() {
        val option = amoledThemePatch.options["inAppSwitch"]
        assertEquals(true, option.default)
        assertEquals(false, option.required)
        assertTrue(option.description!!.contains("32-bit"))
    }

    @Test
    fun `the restorable attributes are the surfaces and every item naming a repainted color`() {
        val styles = parse(
            """
            <resources>
              <style name="Dark"><item name="g5d">@color/a2c</item><item name="zz">@color/other</item><item name="android:colorBackground">@color/a2e</item></style>
              <style name="Light"><item name="agp">#ffffffff</item><item name="g62">?attr/agp</item></style>
            </resources>
            """,
        )

        assertEquals(
            listOf("agp", "aif", "android:colorBackground", "g5d"),
            restorableAttributes(listOf(styles), setOf("aif", "agp"), setOf("a2c", "a2e")),
        )
    }

    @Test
    fun `the twins, siblings, attributes and restore styles each say PineDrama's value`() {
        val colors = parse("""<resources><color name="a2c">#ff121212</color><color name="x">#ffffffff</color></resources>""")
        assertEquals(1, addTwinColors(colors, setOf("a2c", "a2e")))
        assertEquals(
            listOf("a2c" to "#ff121212", "x" to "#ffffffff", "hushpine_amoled_twin_a2c" to "#ff121212"),
            colors.elements("color").map { it.getAttribute("name") to it.textContent },
        )

        val styles = parse(
            """
            <resources>
              <style name="Dark"><item name="agp">#ff282828</item><item name="g5d">@color/a2c</item><item name="other">?attr/agp</item></style>
              <style name="Light"><item name="agp">#ffffffff</item></style>
            </resources>
            """,
        )
        val restorable = listOf("agp", "g5d")
        assertEquals(3, addStockSiblings(styles, restorable, setOf("a2c")))
        assertEquals(
            listOf(
                "agp" to "#ff282828", "hushpine_amoled_stock_0" to "#ff282828",
                "g5d" to "@color/a2c", "hushpine_amoled_stock_1" to "@color/hushpine_amoled_twin_a2c",
                "other" to "?attr/agp",
            ),
            styles.items("Dark"),
        )
        assertEquals(listOf("agp" to "#ffffffff", "hushpine_amoled_stock_0" to "#ffffffff"), styles.items("Light"))

        addRestoreStyles(styles, restorable)
        assertEquals(listOf("agp" to "?attr/hushpine_amoled_stock_0"), styles.items("hushpine_amoled_restore_0"))
        assertEquals(listOf("g5d" to "?attr/hushpine_amoled_stock_1"), styles.items("hushpine_amoled_restore_1"))
        assertEquals(
            listOf("agp" to "?attr/hushpine_amoled_stock_0", "g5d" to "?attr/hushpine_amoled_stock_1"),
            styles.items(RESTORE_ALL_STYLE),
        )

        val attrs = parse(
            """
            <resources>
              <attr name="agp" format="color"/>
              <declare-styleable name="S"><attr name="g5d"/></declare-styleable>
            </resources>
            """,
        )
        declareStockAttributes(attrs, listOf("agp", "g5d", "android:colorBackground"))
        assertEquals(
            listOf(
                "hushpine_amoled_stock_0" to "color",
                "hushpine_amoled_stock_1" to "reference|color",
                "hushpine_amoled_stock_2" to "reference|color",
            ),
            attrs.elements("attr").drop(2).map { it.getAttribute("name") to it.getAttribute("format") },
        )
    }

    /** An APK that already has the switch's names was patched before, and patching it again is refused. */
    @Test
    fun `a name the switch adds that's already taken is found in attrs, colors and styles`() {
        val clean = parse("""<resources><color name="a2c">#ff121212</color><style name="x"/><attr name="agp" format="color"/></resources>""")
        assertTrue(restoreNamesTaken(listOf(clean)).isEmpty())
        val patched = parse(
            """
            <resources>
              <attr name="hushpine_amoled_stock_0" format="color"/>
              <color name="hushpine_amoled_twin_a2c">#ff121212</color>
              <style name="hushpine_amoled_restore_all"/>
              <string name="hushpine_amoled_note">x</string>
            </resources>
            """,
        )
        assertEquals(
            listOf("hushpine_amoled_stock_0", "hushpine_amoled_twin_a2c", "hushpine_amoled_restore_all"),
            restoreNamesTaken(listOf(clean, patched)),
        )
    }

    /**
     * The declared build through the patcher's own decode and encode: every resource keeps its
     * number, the added names all carry the switch's prefix, the twins hold PineDrama's grays while
     * the palette turns black, each style's stock items hold what that style gave the attribute,
     * and the restore styles point every attribute at its stock item. Patching the result again is
     * refused.
     */
    @Test
    fun `the declared build keeps PineDrama's grays and every id`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val before = FixtureResourceTable(apk)
            var restorable = emptyList<String>()
            var again: Throwable? = null
            val probe = patch(name = "amoled restore probe") {
                execute {
                    restorable = paintAmoledResources("#000000")
                    again = runCatching { paintAmoledResources("#000000") }.exceptionOrNull()
                }
            }
            val encoded = File(temporary.newFolder(), "resources.apk")
            Patcher(PatcherConfig(apk, temporary.newFolder())).use { patcher ->
                patcher += setOf(probe)
                runBlocking { patcher().collect { result -> result.exception?.let { throw it } } }
                requireNotNull(patcher.get().resources.resourcesApk) { "the patcher encoded no resources APK" }.copyTo(encoded)
            }
            assertTrue("$version: patching twice is refused, not $again", again is PatchException && again!!.message.orEmpty().contains("already has resources named"))
            val after = FixtureResourceTable(encoded)

            val palette = darkBackgroundColors(version)
            assertTrue("$version: every surface is restorable", restorable.containsAll(surfaceStyleItems(version)))
            assertTrue("$version: the dark token block's palette items, $restorable", restorable.containsAll(PALETTE_ITEMS))

            assertTrue("$version: attrs moved", before.attrNames.filter { (id, name) -> after.attrNames[id] != name }.isEmpty())
            assertTrue("$version: colors moved", before.colorNames.filter { (id, name) -> after.colorNames[id] != name }.isEmpty())
            assertTrue("$version: styles moved", before.styleIds.filter { (name, id) -> after.styleIds[name] != id }.isEmpty())
            assertEquals("$version: drawables", before.drawableIds, after.drawableIds)

            val addedAttrs = after.attrNames.values.toSet() - before.attrNames.values.toSet()
            val addedColors = after.colorNames.values.toSet() - before.colorNames.values.toSet()
            val addedStyles = after.styleIds.keys - before.styleIds.keys
            assertEquals("$version: the stock attributes", restorable.indices.map(::stockAttribute).toSet(), addedAttrs)
            assertEquals("$version: the twins", palette.map(::twinColor).toSet(), addedColors)
            assertEquals(
                "$version: the restore styles",
                restorable.indices.map(::restoreStyleName).toSet() + RESTORE_ALL_STYLE,
                addedStyles,
            )
            assertTrue("$version: only the switch's names", (addedAttrs + addedColors + addedStyles).all { it.startsWith(AMOLED_RESTORE_PREFIX) })

            val colorIds = after.colorNames.entries.associate { it.value to it.key }
            palette.forEach { name ->
                val gray = before.colorValues[name]
                assertNotNull("$version: PineDrama's $name", gray)
                assertTrue("$version: $name is a dark gray, $gray", isDarkOpaqueLiteral(gray!!))
                assertEquals("$version: $name's twin", gray, after.colorValues[twinColor(name)])
                assertEquals("$version: $name is repainted", "#ff000000", after.colorValues[name])
            }

            // A style's stock item holds what the style gave the attribute; a repainted color is named by its twin.
            val twinOf = palette.associate { name ->
                reference(colorIds.getValue(name)) to reference(colorIds.getValue(twinColor(name)))
            }
            val attrIds = after.attrNames.entries.associate { it.value to it.key }
            restorable.forEachIndexed { index, name ->
                val stockValues = after.styleValues(stockAttribute(index))
                assertTrue("$version: $name's stock items", stockValues.isNotEmpty())
                if (name.contains(':')) return@forEachIndexed
                assertEquals(
                    "$version: $name's stock items hold PineDrama's values",
                    before.styleValues(name).map { twinOf[it] ?: it }.sorted(),
                    stockValues.sorted(),
                )
            }

            restorable.forEachIndexed { index, name ->
                val style = after.styles.single { it.name == restoreStyleName(index) }
                val item = style.items.single()
                assertEquals("$version: ${style.name} reads the stock item", FixtureResourceTable.TYPE_ATTRIBUTE, item.type)
                assertEquals("$version: ${style.name} reads the stock item", attrIds.getValue(stockAttribute(index)), item.data)
                if (!name.contains(':')) assertEquals("$version: ${style.name} sets $name", attrIds.getValue(name), item.attr)
            }
            val all = after.styles.single { it.name == RESTORE_ALL_STYLE }
            assertEquals("$version: restore_all sets every attribute", restorable.size, all.items.size)
            assertTrue("$version: restore_all reads stock items", all.items.all { it.type == FixtureResourceTable.TYPE_ATTRIBUTE })
            assertEquals(
                "$version: restore_all reads each stock item",
                restorable.indices.map { attrIds.getValue(stockAttribute(it)) }.toSet(),
                all.items.map { it.data }.toSet(),
            )
        }
    }

    @Test
    fun `PineDrama's own short paths never clash, merged by Manager or shipped whole`() {
        // Manager's merge and the universal APK keep paths like res/b/cfz.xml; the decoder writes
        // res/layout/ceo.xml. No archive folder is a decoded folder, so nothing is looked up.
        val aliases = mapOf("res/b/cfz.xml" to "res/layout/ceo.xml", "res/a/a0.xml" to "res/drawable/ac.xml")
        var lookups = 0
        val clashes = renamedPathCollisions(
            entries = aliases.keys,
            decodedDirectories = setOf("res/layout", "res/drawable"),
            aliasOf = { lookups++; aliases.getValue(it) },
            isDecoded = { true },
        )
        assertEquals(emptyList<String>(), clashes)
        assertEquals(0, lookups)
    }

    @Test
    fun `a file kept at its own path is not a clash`() {
        val clashes = renamedPathCollisions(
            entries = listOf("res/xml/splits0.xml"),
            decodedDirectories = setOf("res/xml"),
            aliasOf = { it },
            isDecoded = { true },
        )
        assertEquals(emptyList<String>(), clashes)
    }

    @Test
    fun `the desktop merge's layout clashes and is refused`() {
        // Entry ac's file moved to res/drawable/a0.xml, where entry a0's file decodes; entry a0's
        // own file, now at res/drawable/o.xml, decodes to res/drawable/a0.xml.
        val aliases = mapOf(
            "res/drawable/a0.xml" to "res/drawable/ac.xml",
            "res/drawable/o.xml" to "res/drawable/a0.xml",
            "res/layout/zz.xml" to "res/layout/ceo.xml",
        )
        val decoded = aliases.values.toSet()
        val clashes = renamedPathCollisions(
            entries = aliases.keys,
            decodedDirectories = setOf("res/drawable", "res/layout"),
            aliasOf = { aliases.getValue(it) },
            isDecoded = { it in decoded },
        )
        assertEquals(listOf("res/drawable/a0.xml"), clashes)
        val message = renamedPathsRefusal(clashes.size)
        assertTrue(message, message.contains("Nothing was changed"))
        assertTrue(message, message.contains("Morphe Manager"))
        assertTrue(message, message.contains(" 1 of their paths "))
        val clean = renamedPathCollisions(
            entries = listOf("res/drawable/a0.xml"),
            decodedDirectories = setOf("res/drawable"),
            aliasOf = { "res/drawable/ac.xml" },
            isDecoded = { false },
        )
        assertEquals("a renamed path with nothing decoded at it", emptyList<String>(), clean)
    }

    @Test
    fun `every decoded package directory is searched and a clash in a second package is found`() {
        val resources = Files.createTempDirectory("amoled-roots").toFile()
        try {
            val main = resources.resolve("package_14").apply { resolve("res/layout").mkdirs() }
            val other = resources.resolve("package_03")
            other.resolve("res/anim").mkdirs()
            other.resolve("res/anim/a4.xml").writeText("<set/>")
            resources.resolve("package_99").mkdirs()
            resources.resolve("stray.json").writeText("{}")
            val roots = decodedPackageRoots(main)
            assertEquals(main, roots.first())
            assertEquals(setOf(main, other), roots.toSet())
            assertEquals(2, roots.size)
            val directories = decodedResourceDirectories(roots)
            assertEquals(setOf("res/layout", "res/anim"), directories)
            val clashes = renamedPathCollisions(
                entries = listOf("res/anim/a4.xml"),
                decodedDirectories = directories,
                aliasOf = { "res/anim/ae.xml" },
                isDecoded = { name -> roots.any { it.resolve(name).isFile } },
            )
            assertEquals(listOf("res/anim/a4.xml"), clashes)
        } finally {
            resources.deleteRecursively()
        }
    }

    /**
     * The Compose half: the palette labels its UIPageGrouped2 field in toString, exactly one
     * palette builder starts that field at PineDrama's dark gray, every card color that builder
     * writes is a dark gray packed by one static `(J)J` (a shift left by 32, the Compose Color
     * packing), and after the repaint each of those writes stores what the switch answers for
     * PineDrama's packed color, with PineDrama's own instructions in order.
     */
    @Test
    fun `the declared build has one dark palette builder whose cards the patch repaints`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val classes = classesOf(apk)

            val field = classes.composeCardField()
            assertNotNull("$version: no palette labels $PAGE_GROUPED_2_LABEL", field)
            field!!

            val builders = classes.flatMap { classDef ->
                classDef.methods.filter {
                    it.parameterTypes.isEmpty() && it.returnType == field.definingClass && it.cardWrites(field) != null
                }
            }
            assertTrue("$version: the light and dark palettes are separate builders, found ${builders.size}", builders.size >= 2)
            val dark = builders.filter { it.isDarkPaletteBuilder(field) }
            assertEquals("$version: dark palette builders: ${dark.map { "${it.definingClass}->${it.name}" }}", 1, dark.size)

            val builder = dark.single()
            val writes = builder.cardWrites(field)!!
            writes.forEach { write ->
                val literal = builder.cardLiteral(write)
                assertNotNull("$version: a card color at ${write.index} isn't a literal", literal)
                assertTrue("$version: ${literal!!.toString(16)} isn't a dark opaque gray", isDarkOpaqueLiteral("#" + literal.toString(16)))
            }
            assertEquals("$version: PineDrama's own dark card", DARK_CARD_GRAY, builder.cardLiteral(writes.first()))
            builders.filter { it !== builder }.forEach { other ->
                assertTrue(
                    "$version: ${other.name} starts its cards at PineDrama's dark gray too",
                    other.cardLiteral(other.cardWrites(field)!!.first()) != DARK_CARD_GRAY,
                )
            }
            assertShiftsBy32(version, classes, writes.first().conversion)

            val before = builder.implementation!!.instructions.toList()
            val painted = MutableMethod(builder)
            painted.paintCards(field)
            val after = painted.implementation!!.instructions.toList()
            assertEquals("$version: two instructions per card color", before.size + 2 * writes.size, after.size)
            val added = mutableSetOf<Int>()
            after.forEachIndexed { index, instruction ->
                val target = instruction.getReference<FieldReference>()
                if (instruction.opcode != Opcode.IPUT_WIDE || target?.name != field.name ||
                    target.definingClass != field.definingClass
                ) {
                    return@forEachIndexed
                }
                val register = (instruction as OneRegisterInstruction).registerA
                // PineDrama's packed color goes through the switch, which answers the AMOLED one
                // while it's on and PineDrama's own while it's off.
                val call = after[index - 2]
                assertEquals(Opcode.INVOKE_STATIC_RANGE, call.opcode)
                assertEquals(register, (call as RegisterRangeInstruction).startRegister)
                assertEquals(2, call.registerCount)
                assertEquals("$AMOLED_THEME_EXTENSION->composeCard(J)J", call.getReference<MethodReference>()!!.toString())
                assertEquals(Opcode.MOVE_RESULT_WIDE, after[index - 1].opcode)
                assertEquals(register, (after[index - 1] as OneRegisterInstruction).registerA)
                // PineDrama's own conversion still packs the color right before.
                val conversion = after[index - 4].getReference<MethodReference>()!!
                assertEquals(writes.first().conversion.definingClass, conversion.definingClass)
                assertEquals(writes.first().conversion.name, conversion.name)
                added += index - 2
                added += index - 1
            }
            assertEquals("$version: every card color goes through the switch", 2 * writes.size, added.size)
            assertEquals(
                "$version: PineDrama's own instructions keep their order",
                before.map { it.opcode },
                after.filterIndexed { index, _ -> index !in added }.map { it.opcode },
            )
        }
    }

    @Test
    fun `the chosen color goes in opaque and is written as baksmali writes it`() {
        assertEquals(0xff000000L, composeArgb("#000000"))
        assertEquals(0xff181825L, composeArgb("#181825"))
        assertEquals(0xff121212L, composeArgb("#FF121212"))
        assertEquals("#000000", amoledColor("#000000"))
        assertEquals("-0x1000000", smaliInt(0xff000000.toInt()))
        assertEquals("-0xe7e7db", smaliInt(0xff181825.toInt()))
        assertEquals("0x0", smaliInt(0))
    }

    /**
     * The comment bar half: the detail page's bar keeps one ConstraintLayout, the row it found by
     * id, a subclass reaches the same setup through super, and after the patch every return of
     * that setup first hands the row and the chosen color to the extension, with PineDrama's own
     * instructions in order.
     */
    @Test
    fun `the declared build's comment bar row is handed to the extension before every return`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val classes = classesOf(apk)

            val bar = classes.firstOrNull { it.type == DETAIL_BOTTOM_FAKE_INPUT }
            assertNotNull("$version: no $DETAIL_BOTTOM_FAKE_INPUT", bar)
            val setup = bar!!.methods.singleOrNull { it.detailBarRowField() != null }
            assertNotNull("$version: the bar's onViewCreated keeps no single ConstraintLayout", setup)
            val row = setup!!.detailBarRowField()!!

            // The row is a view the setup found by id, not one it built.
            val before = setup.implementation!!.instructions.toList()
            val store = before.indexOfFirst {
                it.opcode == Opcode.IPUT_OBJECT && it.getReference<FieldReference>()?.name == row.name
            }
            assertEquals(Opcode.CHECK_CAST, before[store - 1].opcode)
            assertEquals("Landroidx/constraintlayout/widget/ConstraintLayout;", before[store - 1].getReference<TypeReference>()!!.type)
            assertEquals(Opcode.MOVE_RESULT_OBJECT, before[store - 2].opcode)
            assertEquals("findViewById", before[store - 3].getReference<MethodReference>()!!.name)

            // A subclass that sets itself up goes through this setup first.
            classes.filter { it.superclass == DETAIL_BOTTOM_FAKE_INPUT }.forEach { subclass ->
                subclass.methods.filter { it.name == setup.name && it.parameterTypes == setup.parameterTypes }
                    .forEach { override ->
                        assertTrue(
                            "$version: ${subclass.type} sets itself up without the bar's own setup",
                            override.implementation!!.instructions.any {
                                it.opcode == Opcode.INVOKE_SUPER &&
                                    it.getReference<MethodReference>()?.definingClass == DETAIL_BOTTOM_FAKE_INPUT
                            },
                        )
                    }
            }

            val returns = before.count { it.opcode == Opcode.RETURN_VOID }
            assertTrue("$version: the setup never returns", returns > 0)
            val painted = MutableMethod(setup)
            painted.paintDetailBar(row, 0xff000000.toInt())
            val after = painted.implementation!!.instructions.toList()
            assertEquals("$version: four instructions per return", before.size + 4 * returns, after.size)
            val added = mutableSetOf<Int>()
            after.forEachIndexed { index, instruction ->
                if (instruction.opcode != Opcode.RETURN_VOID) return@forEachIndexed
                assertEquals(Opcode.MOVE_OBJECT_FROM16, after[index - 4].opcode)
                assertEquals(Opcode.IGET_OBJECT, after[index - 3].opcode)
                assertEquals(row.name, after[index - 3].getReference<FieldReference>()!!.name)
                assertEquals(-0x1000000, (after[index - 2] as NarrowLiteralInstruction).narrowLiteral)
                val call = after[index - 1].getReference<MethodReference>()!!
                assertEquals(AMOLED_INPUT_BAR_EXTENSION, call.definingClass)
                assertEquals("paint", call.name)
                added += (index - 4 until index)
            }
            assertEquals("$version: every return was hooked", 4 * returns, added.size)
            // A goto the added instructions push out of reach is widened, which is the same jump.
            fun Opcode.width() = if (this == Opcode.GOTO_16 || this == Opcode.GOTO_32) Opcode.GOTO else this
            assertEquals(
                "$version: PineDrama's own instructions keep their order",
                before.map { it.opcode.width() },
                after.filterIndexed { index, _ -> index !in added }.map { it.opcode.width() },
            )
        }
    }

    /** The conversion is Compose's Color(Long): the ARGB value shifted into the top 32 bits. */
    private fun assertShiftsBy32(version: String, classes: List<ClassDef>, conversion: MethodReference) {
        val method: Method? = classes.firstOrNull { it.type == conversion.definingClass }
            ?.methods?.firstOrNull { it.name == conversion.name && it.parameterTypes.map(Any::toString) == listOf("J") }
        assertNotNull("$version: ${conversion.definingClass}->${conversion.name} is missing", method)
        val instructions = method!!.implementation!!.instructions.toList()
        assertTrue("$version: the conversion doesn't shift a long", instructions.any { it.opcode == Opcode.SHL_LONG || it.opcode == Opcode.SHL_LONG_2ADDR })
        assertTrue("$version: the conversion doesn't shift by 32", instructions.any { it is NarrowLiteralInstruction && it.narrowLiteral == 32 })
    }

    private fun classesOf(apk: File): List<ClassDef> {
        val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
        val classes = mutableListOf<ClassDef>()
        for (entry in container.dexEntryNames) classes += container.getEntry(entry)!!.dexFile.classes
        return classes
    }

    /**
     * PineDrama's TUX token table: the static `(String)Integer` method that answers each token's
     * attr id by name, a run of `const-string` name, `const` id pairs.
     */
    private fun tuxTokenTable(apk: File): Map<String, Int> {
        val methods = classesOf(apk).flatMap { it.methods }.filter { method ->
            AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "Ljava/lang/Integer;" &&
                method.parameterTypes.map(Any::toString) == listOf("Ljava/lang/String;") &&
                method.implementation?.instructions?.any { it.getReference<StringReference>()?.string == "UISheetFlat1" } == true
        }
        assertEquals("the TUX token tables: ${methods.map { "${it.definingClass}->${it.name}" }}", 1, methods.size)
        val table = LinkedHashMap<String, Int>()
        var name: String? = null
        for (instruction in methods.single().implementation!!.instructions) {
            instruction.getReference<StringReference>()?.let { name = it.string }
            val literal = (instruction as? NarrowLiteralInstruction)?.narrowLiteral ?: continue
            if (literal ushr 24 == 0x7f && name != null) {
                table.putIfAbsent(name, literal)
                name = null
            }
        }
        return table
    }

    private fun loadsConstant(apk: File, type: String, method: String?, value: Int): Boolean {
        val classDef = classesOf(apk).firstOrNull { it.type == type } ?: return false
        return classDef.methods.filter { method == null || it.name == method }.any { candidate ->
            candidate.implementation?.instructions?.any { (it as? NarrowLiteralInstruction)?.narrowLiteral == value } == true
        }
    }

    private fun assertRefused(check: () -> Unit) {
        try {
            check()
        } catch (refusal: PatchException) {
            return
        }
        fail("the check accepted what it should have refused")
    }

    /** A reference as FixtureResourceTable shows a style value. */
    private fun reference(id: Int) = "0x" + Integer.toHexString(FixtureResourceTable.TYPE_REFERENCE) + ":" + Integer.toHexString(id)

    private fun parse(xml: String): Document = DocumentBuilderFactory.newInstance().newDocumentBuilder()
        .parse(ByteArrayInputStream(xml.trimIndent().toByteArray(StandardCharsets.UTF_8)))

    private fun values(styles: Document): List<String> = styles.elements("item").map { it.textContent }

    private fun Document.elements(tag: String): List<Element> {
        val list = getElementsByTagName(tag)
        return (0 until list.length).map { list.item(it) as Element }
    }

    private fun Document.items(style: String): List<Pair<String, String>> {
        val element = elements("style").single { it.getAttribute("name") == style }
        val list = element.getElementsByTagName("item")
        return (0 until list.length).map { (list.item(it) as Element).let { item -> item.getAttribute("name") to item.textContent } }
    }

    private companion object {
        val OPENING_RUN = listOf("#14ffffff", "#ff252525", "#ff121212", "#ff252525", "#ff2e2e2e", "#1fffffff", "#0affffff")
        const val BLACK = "#ff000000"

        /** Each TUX surface token and the dark literal its dark themes send it to on 48.3.3. */
        val SURFACE_TOKENS = linkedMapOf(
            "UISheetFlat1" to "ahg",
            "UISheetFlat2" to "ahi",
            "UISheetFlat3" to "ahk",
            "UISheetGrouped1" to "ahm",
            "UISheetGrouped2" to "aho",
            "UIPageFlat1" to "afl",
            "UIPageFlat1Elevated" to "afm",
            "UIPageFlat2" to "afn",
            "UIPageFlat3Elevated" to "afq",
            "UIPageGrouped1" to "afr",
            "UIPageGrouped1Elevated" to "afs",
            "UIPageGrouped2" to "aft",
        )

        /** The older themes' page literals on 48.3.3, and a named page that loads each by id. */
        val PAGE_LITERALS = linkedMapOf(
            "as" to ("Lcom/ss/android/ugc/aweme/notification/SocialAvatarLikeListFragment;" to "onViewCreated"),
            "ay" to ("Lcom/ss/android/ugc/aweme/mix/choose/PlaylistChoosePanelNavbarAssem;" to "onViewCreated"),
        )

        /** The dark token block's items that name the repainted grays on 48.3.3. */
        val PALETTE_ITEMS = setOf("fzf", "fzg", "fzh", "fzi", "g04")
    }
}
