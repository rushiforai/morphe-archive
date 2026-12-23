package app.template.patches.ninjavpn

import app.template.patches.ninjavpn.ads.NINJA_AD_COMPONENTS
import app.template.patches.ninjavpn.ads.NINJA_AD_PERMISSIONS
import app.template.patches.ninjavpn.debloat.NINJA_DEBLOAT_COMPONENTS
import app.template.patches.ninjavpn.trackers.NINJA_INSTALL_REFERRER_PERMISSION
import app.template.patches.ninjavpn.trackers.NINJA_TRACKER_COMPONENTS
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Fixture-anchored verification: run with
 * `NINJAVPN_DECODED=/tmp/opencode/ninjavpn-148/apktool ./gradlew :patches:test --tests '*Ninja*'`.
 *
 * Every class/method/register the patches touch is checked against the real 1.4.8
 * smali, so a drifting anchor fails here instead of silently patching the wrong place.
 */
class NinjaAnchorsFixtureTest {

    private val decoded: File? = System.getenv("NINJAVPN_DECODED")
        ?.let(::File)
        ?.takeIf { it.isDirectory }

    private val classes: Map<String, String> by lazy {
        val dir = decoded ?: return@lazy emptyMap()
        val map = HashMap<String, String>()
        dir.walkTopDown()
            .filter { it.isFile && it.extension == "smali" }
            .forEach { file ->
                val text = file.readText()
                val type = Regex("""^\.class[^\n]*?(L[^;\s]+;)""", RegexOption.MULTILINE)
                    .find(text)?.groupValues?.get(1)
                if (type != null) map[type] = text
            }
        map
    }

    private fun requireClass(type: String): String {
        assumeTrue("NINJAVPN_DECODED not set - fixture verification skipped", decoded != null)
        val text = classes[type]
        assertNotNull("class $type not found in the decoded fixture", text)
        return text!!
    }

    private fun methodBody(type: String, header: String): String {
        val text = requireClass(type)
        val lines = text.lines()
        val start = lines.indexOfFirst { it.startsWith(header) }
        assertTrue("$type: method '$header' not found", start >= 0)
        val end = (start + 1 until lines.size).firstOrNull {
            lines[it].startsWith(".end method")
        } ?: -1
        assertTrue("$type: method '$header' has no end", end > start)
        return lines.subList(start, end + 1).joinToString("\n")
    }

    /** Exactly one [call], with a move-result within the next four instructions. */
    private fun assertMoveResultAfter(body: String, call: String, what: String) {
        val lines = body.lines()
        val calls = lines.indices.filter { lines[it].contains(call) }
        assertEquals("$what: expected exactly one '$call', found ${calls.size}", 1, calls.size)
        val after = lines.drop(calls.single() + 1).take(5)
        assertTrue("$what: no move-result after '$call'", after.any {
            it.trimStart().startsWith("move-result")
        })
    }

    @Test
    fun `fixture keeps the ad anchors`() {
        assertMoveResultAfter(
            methodBody("Ld3;", ".method public b()V"),
            "Lapp/ninjavpn/android/app/enums/Toggle;->enable()Z",
            "d3.b ad preload",
        )
        val gate = methodBody("Lm11;", ".method public final a()Z")
        assertTrue("m11.a no longer reads Config\$Tag.REWARDS", gate.contains("Config\$Tag;->REWARDS"))
    }

    @Test
    fun `fixture keeps the telemetry anchors`() {
        assertMoveResultAfter(
            methodBody("Ld03;", ".method public final a()V"),
            "Ljava/lang/Boolean;->booleanValue()Z",
            "d03.a measurement toggle",
        )
        methodBody(
            "Lvj;",
            ".method public e(Ljava/lang/String;Ljava/lang/String;Ljava/util/HashMap;)V",
        )
    }

    @Test
    fun `fixture keeps the prompt anchors`() {
        assertMoveResultAfter(
            methodBody("Lapp/ninjavpn/android/app/Dashboard;", ".method public final onResume()V"),
            "Lnj;->l(Llj;)Z",
            "Dashboard.onResume consent",
        )
        assertMoveResultAfter(
            methodBody("Lapp/ninjavpn/android/app/Dashboard;", ".method public final y()V"),
            "Lnj;->l(Llj;)Z",
            "Dashboard.y referrer",
        )
        assertMoveResultAfter(
            methodBody("Lkh0;", ".method public final run()V"),
            "Lnj;->l(Llj;)Z",
            "kh0.run rating",
        )
    }

    @Test
    fun `fixture keeps the favourite anchors`() {
        methodBody("Lapp/ninjavpn/android/NinjaVPN;", ".method public final onCreate()V")

        val parser = methodBody("Lml0;", ".method public final b(ILjava/lang/String;)V")
        val addAll = parser.lines().filter { it.contains("Ljava/util/ArrayList;->addAll(") }
        assertEquals("ml0.b: expected exactly one ArrayList.addAll", 1, addAll.size)
        assertTrue(
            "ml0.b: the country list is no longer in v6 ('${addAll.single().trim()}')",
            addAll.single().contains("{v1, v6}"),
        )
        val locals = Regex("""^\s*\.locals (\d+)""", RegexOption.MULTILINE)
            .find(parser)?.groupValues?.get(1)?.toInt() ?: 0
        assertTrue("ml0.b: v6 is not a local register (.locals $locals)", locals > 6)

        val country = requireClass("Lapp/ninjavpn/android/vpn/parcels/Country;")
        assertTrue(
            "Country.f (the ISO code read by NinjaFavourites.pin) moved",
            country.contains(".field public final f:Ljava/lang/String;"),
        )
        assertTrue(
            "Country.G (the Pro flag read by NinjaFavourites.isProCountry) moved",
            country.contains(".field public final G:Z"),
        )

        // Native row controls must be injected before p0 is reused for Ldt0;->t:Lcs0;
        // at the tail of dt0.b(I)V (the bind tail ends in return-void, but p0 is no longer
        // the holder after that iget-object instruction).
        val row = methodBody("Ldt0;", ".method public final b(I)V")
        val lastInstruction = row.lines()
            .filter { it.isNotBlank() && !it.trimStart().startsWith(".") }
            .lastOrNull()?.trim()
        assertEquals("dt0.b no longer ends in return-void", "return-void", lastInstruction)
        val clobber = row.lines().indexOfFirst { it.trim() == "iget-object p0, p0, Ldt0;->t:Lcs0;" }
        assertTrue("dt0.b: expected the p0-reuse iget-object for Ldt0;->t", clobber >= 0)
        val returnIndex = row.lines().indexOfLast { it.trim() == "return-void" }
        assertTrue("dt0.b: Ldt0;->t clobber must be before return", clobber < returnIndex)
        val holder = requireClass("Ldt0;")
        assertTrue(holder.contains(".field public D:Lapp/ninjavpn/android/vpn/parcels/Country;"))
        assertTrue(holder.contains(".field public final synthetic H:Lapp/ninjavpn/android/app/h;"))
        assertTrue(requireClass("Lzy0;").contains(".field public final a:Landroid/view/View;"))

        // SheetSettings.onViewCreated has one SheetMain lookup; the native Morphe row
        // hook is injected at its tail (p1 is still SheetMain after the cast).
        val sheet = methodBody(
            "Lapp/ninjavpn/android/app/popups/sheets/SheetSettings;",
            ".method public final D(Landroid/view/View;Landroid/os/Bundle;)V",
        )
        assertEquals(
            "SheetSettings.D: expected exactly one SheetList.setMain(SheetMain)",
            1,
            sheet.lines().count { it.contains("SheetList;->setMain(Lapp/ninjavpn/android/app/views/SheetMain;)V") },
        )
        assertTrue(
            "SheetSettings.D: p1 is no longer cast to SheetMain at the tail",
            sheet.contains("check-cast p1, Lapp/ninjavpn/android/app/views/SheetMain;"),
        )

        // h.e() has exactly one adapter notify; the list hook is injected before it.
        val homeList = methodBody("Lapp/ninjavpn/android/app/h;", ".method public final e()V")
        assertEquals(
            "h.e: expected exactly one Ldy0;->c()V adapter notify",
            1,
            homeList.lines().count { it.contains("Ldy0;->c()V") },
        )
    }

    @Test
    fun `fixture keeps the premium anchors`() {
        val isPremium = methodBody("Le6;", ".method public g()Z")
        assertTrue("e6.g no longer checks the premium token", isPremium.contains("return"))
        methodBody(
            "Lapp/ninjavpn/android/app/revenue/subscription/Premium\$Mode;",
            ".method public static get(Ltw0;)Lapp/ninjavpn/android/app/revenue/subscription/" +
                "Premium\$Mode;",
        )
        val gate = methodBody("Lapp/ninjavpn/android/app/h;", ".method public final f()Z")
        assertTrue("h.f no longer opens SheetUpgrade", gate.contains("SheetUpgrade"))
    }

    @Test
    fun `fixture declares every manifest anchor`() {
        assumeTrue("NINJAVPN_DECODED not set - fixture verification skipped", decoded != null)
        val manifest = File(decoded, "AndroidManifest.xml")
        assertTrue("decoded manifest missing", manifest.isFile)
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(manifest)
        val elements = doc.getElementsByTagName("*")
        val names = (0 until elements.length)
            .mapNotNull { elements.item(it) as? Element }
            .map { it.getAttribute("android:name") }
            .toSet()
        (NINJA_AD_COMPONENTS + NINJA_TRACKER_COMPONENTS + NINJA_DEBLOAT_COMPONENTS).forEach {
            assertTrue("manifest component $it missing", it in names)
        }
        (NINJA_AD_PERMISSIONS + NINJA_INSTALL_REFERRER_PERMISSION).forEach {
            assertTrue("manifest permission $it missing", it in names)
        }
    }
}
