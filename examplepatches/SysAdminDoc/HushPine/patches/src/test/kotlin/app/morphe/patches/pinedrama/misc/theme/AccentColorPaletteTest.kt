package app.morphe.patches.pinedrama.misc.theme

import app.morphe.Fixtures
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.io.File
import java.util.zip.ZipFile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Which colors Accent color recolors, held to each declared build's fixture.
 *
 * <p>PineDrama's TUX token table (one obfuscated method, a chain of `"Name".equals(token)` checks
 * that each return an attr id) names the semantic attrs its views read. UIShapePrimary to
 * UIShapePrimary5, UITextPrimary and UITextPrimaryDisplay are the accent: the themes point each at
 * a palette token, one for the dark themes and one for the light ones, and the palette styles set
 * those tokens to PineDrama's red at several strengths. The patch rewrites the palette literals, so
 * every semantic attr that points at one changes with it, and only these seven may point there.
 */
class AccentColorPaletteTest {
    @Test
    fun `each declared build's accent tokens are what the token table's accent attrs point at`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val table = FixtureResourceTable(apk)
            val named = tokenTable(apk)
            val tokens = ACCENT_TOKENS.getValue(version)
            val accentAttrs = mutableSetOf<String>()
            for ((token, palette) in tokens) {
                val attr = table.attrNames[named[token] ?: error("$version: the token table has no $token")]
                    ?: error("$version: $token's attr isn't in the resource table")
                accentAttrs += attr
                // On 48.3.3 one theme (style afs) sends UIShapePrimary and UITextPrimaryDisplay to its own green, d2.
                assertEquals(
                    "$version: what the themes point $token ($attr) at",
                    setOf("?attr/${palette.first}", "?attr/${palette.second}"),
                    table.styleValues(attr).toSet() - "?attr/d2",
                )
            }

            val recolored = accentTokens(version)
            for (name in recolored) {
                val values = table.styleValues(name)
                assertTrue("$version: $name has no red to recolor: $values", values.any(::isRedLiteral))
                assertTrue(
                    "$version: $name holds a value that is neither red nor white: $values",
                    values.all { isRedLiteral(it) || it.equals("#ffffffff", ignoreCase = true) },
                )
            }

            // Only the seven accent attrs point at the recolored tokens.
            val pointing = table.styles.flatMap { style ->
                style.items.filter { it.type == FixtureResourceTable.TYPE_ATTRIBUTE && table.attrNames[it.data] in recolored }
                    .map { table.attrNames[it.attr] ?: Integer.toHexString(it.attr) }
            }.toSet()
            assertEquals("$version: attrs that point at an accent token", accentAttrs, pointing)

            // Warnings keep their red, and d2 keeps its green.
            val danger = table.attrNames.getValue(named.getValue("UIShapeDanger"))
            val dangerTokens = table.styleValues(danger).map { it.removePrefix("?attr/") }.toSet()
            assertTrue("$version: UIShapeDanger points at $dangerTokens", dangerTokens.isNotEmpty())
            assertTrue("$version: a danger token is recolored", dangerTokens.none { it in recolored })
            assertTrue("$version: d2 is recolored", "d2" !in recolored)
        }
    }

    /**
     * The count on the Inbox tab and the plain unread dot stayed PineDrama's red under the accent,
     * while the LIVE bubble over the tab took it. Each badge is an XML shape whose fill names a color
     * that holds PineDrama's red, and the bottom bar loads it through its drawable inflater.
     */
    @Test
    fun `each declared build's unread badges are red shapes the bottom bar loads`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val table = FixtureResourceTable(apk)
            for (name in accentBadges(version)) {
                val id = table.drawableIds[name] ?: error("$version: no drawable $name")
                val loaders = methodsLoading(apk, id).filter { method ->
                    method.implementation!!.instructions.any {
                        ((it as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass == PRE_DRAWABLE_INFLATE
                    }
                }
                assertTrue("$version: the bottom bar never loads $name", loaders.isNotEmpty())
                val paths = table.drawableFiles[name].orEmpty()
                assertTrue("$version: $name's files are $paths", paths.isNotEmpty() && paths.all { it.endsWith(".xml") })
                ZipFile(apk).use { zip ->
                    for (path in paths) {
                        val xml = zip.getInputStream(zip.getEntry(path)).use { it.readBytes() }
                        val fills = referencedIds(xml).mapNotNull { table.colorNames[it] }
                        assertEquals("$version: $path fills with $fills", 1, fills.size)
                        val literal = table.colorValues[fills.single()]
                        assertEquals("$version: $path's ${fills.single()}", "#fffe2c55", literal)
                    }
                }
            }
        }
    }

    /** The resource ids a compiled XML file's values point at: each Res_value of type reference. */
    private fun referencedIds(xml: ByteArray): Set<Int> {
        val buffer = java.nio.ByteBuffer.wrap(xml).order(java.nio.ByteOrder.LITTLE_ENDIAN)
        val ids = mutableSetOf<Int>()
        for (at in 0..xml.size - 8) {
            // size 8, res0 0, dataType 1 (reference), then the id.
            if (buffer.getShort(at).toInt() != 8 || xml[at + 2].toInt() != 0 || xml[at + 3].toInt() != 1) continue
            val id = buffer.getInt(at + 4)
            if (id ushr 24 == 0x7f) ids += id
        }
        return ids
    }

    /** The methods anywhere in the app that load [literal]. */
    private fun methodsLoading(apk: File, literal: Int): List<com.android.tools.smali.dexlib2.iface.Method> {
        val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
        return container.dexEntryNames.asSequence()
            .flatMap { container.getEntry(it)!!.dexFile.classes.asSequence() }
            .flatMap { it.methods.asSequence() }
            .filter { method ->
                method.implementation?.instructions?.any { (it as? NarrowLiteralInstruction)?.narrowLiteral == literal } == true
            }.toList()
    }

    /** The token table's name to attr id pairs: each name's string, then the id it returns. */
    private fun tokenTable(apk: File): Map<String, Int> {
        val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
        val methods = container.dexEntryNames.asSequence()
            .flatMap { container.getEntry(it)!!.dexFile.classes.asSequence() }
            .flatMap { it.methods.asSequence() }
            .filter { it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") && it.returnType == "Ljava/lang/Integer;" }
            .filter { method ->
                method.implementation?.instructions?.any {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "UIShapePrimary5"
                } == true
            }.toList()
        assertEquals("the token tables: ${methods.map { "${it.definingClass}->${it.name}" }}", 1, methods.size)
        val instructions = methods.single().implementation!!.instructions.toList()
        val names = HashMap<String, Int>()
        for ((index, instruction) in instructions.withIndex()) {
            val name = ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string ?: continue
            val id = instructions.subList(index + 1, minOf(index + 6, instructions.size))
                .takeWhile { (it as? ReferenceInstruction)?.reference !is StringReference }
                .firstNotNullOfOrNull { (it as? NarrowLiteralInstruction)?.narrowLiteral?.takeIf { value -> value ushr 24 == 0x7f } }
            if (id != null) names[name] = id
        }
        return names
    }

    private companion object {
        /** The bottom bar's drawable loader, which builds the tab badges in code. */
        const val PRE_DRAWABLE_INFLATE = "Lcom/ss/android/ugc/aweme/homepage/ui/inflate/PreDrawableInflate;"
    }
}
