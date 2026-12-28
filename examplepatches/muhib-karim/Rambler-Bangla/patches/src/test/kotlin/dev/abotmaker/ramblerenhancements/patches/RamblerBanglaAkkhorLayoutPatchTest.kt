package dev.abotmaker.ramblerenhancements.patches

import java.text.Normalizer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element

class RamblerBanglaAkkhorLayoutPatchTest {
    @Test
    fun `all 62 Akkhor keys are unique NFC-normalized and match Issue 172 layout`() {
        assertEquals(62, AKKHOR_KEYS.size)
        val p1 = AKKHOR_KEYS.filter { it.page == 1 }
        val p2 = AKKHOR_KEYS.filter { it.page == 2 }
        assertEquals(31, p1.size)
        assertEquals(31, p2.size)
        assertEquals(62, AKKHOR_KEYS.map { it.softkeyIdName }.toSet().size)
        assertEquals(62, AKKHOR_KEYS.map { it.page to it.viewId }.toSet().size)

        for (k in AKKHOR_KEYS) {
            assertEquals("Expected NFC normalization on ${k.softkeyIdName}", Normalizer.normalize(k.pressData, Normalizer.Form.NFC), k.pressData)
            assertTrue(k.pressData.isNotEmpty())
        }
        assertEquals(
            listOf(
                "ধ", "থ", "ে", "র", "ত", "য়", "ু", "ি", "ো", "প", "আ",
                "া", "স", "দ", "ৃ", "গ", "্", "জ", "ক", "ল", "ই", "উ",
                "য", "ষ", "চ", "ভ", "ব", "ন", "ম", "এ", "ও",
            ),
            p1.map { it.pressData },
        )
        assertEquals(
            listOf(
                "ঢ", "ঠ", "ৈ", "ড়", "ট", "ঞ", "ূ", "ী", "ৌ", "ফ", "ঋ",
                "অ", "শ", "ড", "ঢ়", "ঘ", "হ", "ঝ", "খ", "ৎ", "ঈ", "ঊ",
                "।", "ঙ", "ছ", "ঃ", "ঁ", "ণ", "ং", "ঐ", "ঔ",
            ),
            p2.map { it.pressData },
        )
        assertEquals(listOf("D06_dup", "C06_dup", "B05_dup"), p1.mapNotNull { it.dupViewId })
        assertEquals(listOf("D06_dup", "C06_dup", "B05_dup"), p2.mapNotNull { it.dupViewId })
        assertEquals("COMMIT", p2.single { it.viewId == "B01" }.pressIntent)
        assertEquals(61, AKKHOR_KEYS.count { it.pressIntent == null })
    }

    @Test
    fun `generated softkeys keymapping and keyboard XMLs parse cleanly`() {
        val softkeysDoc = parseTestXml(buildAkkhorSoftkeysXml("@xml/xml_0x7f170ef1", "@id/id_0x7f0b2688", AKKHOR_KEYS), namespaceAware = false)
        assertEquals(62, softkeysDoc.getElementsByTagName("softkey").length)

        val kmDoc = parseTestXml(buildAkkhorKeymappingXml(AKKHOR_KEYS), namespaceAware = false)
        val mappings = kmDoc.getElementsByTagName("key_mapping")
        assertEquals(2, mappings.length)
        assertEquals("", (mappings.item(0) as Element).getAttribute("state"))
        assertEquals("SHIFT,CAPS", (mappings.item(1) as Element).getAttribute("state"))
        assertEquals(68, kmDoc.getElementsByTagName("mapping").length)

        val ruRefs = AkkhorRuLayoutRefs("@layout/layout_0x7f0e042e", "@layout/layout_0x7f0e0417", "@layout/layout_0x7f0e0418", "@layout/layout_0x7f0e0416", "@xml/xml_0x7f17076e")
        val keyboardXml = buildAkkhorKeyboardXml("@xml/xml_0x7f170493", "@xml/xml_0x7f170c04", ruRefs)
        val ifs = parseTestXml(keyboardXml, namespaceAware = false).getElementsByTagName("if")
        assertTrue((0 until ifs.length).any { (ifs.item(it) as Element).getAttribute("enable_number_row") == "true" })
        assertTrue(keyboardXml.contains("@xml/$AKKHOR_SOFTKEYS_XML_NAME"))
        assertTrue(keyboardXml.contains("@xml/$AKKHOR_KEYMAPPING_XML_NAME"))
    }

    @Test
    fun `injectAkkhorVariantIntoImeDocument places Akkhor second without dynamic_layout and is idempotent`() {
        val doc = parseTestXml(
            """
            <?xml version='1.0' encoding='utf-8' ?>
            <framework>
              <ime language="bn-BD" string_id="ime_bengali_bangladesh">
                <include dynamic_layout="bengali_bangladesh" href="@xml/xml_0x7f1706c0" main_def="@xml/xml_0x7f1704b0" pk_language_tag="bn-Beng-BD" pk_layout_type="extended" variant="bengali_bangladesh" variant_label="@string/string_0x7f14143b" />
                <extra_values><item id="@id/id_0x7f0b02d7" value="। " /></extra_values>
              </ime>
            </framework>
            """,
            namespaceAware = false,
        )
        assertTrue(injectAkkhorVariantIntoImeDocument(doc, "@xml/xml_0x7f1706c0"))
        assertFalse(injectAkkhorVariantIntoImeDocument(doc, "@xml/xml_0x7f1706c0"))

        val ime = doc.documentElement.childElements("ime").single()
        val includes = ime.childElements("include")
        assertEquals(2, includes.size)
        assertEquals("bengali_bangladesh", includes[0].getAttribute("variant"))
        assertEquals(AKKHOR_VARIANT_NAME, includes[1].getAttribute("variant"))
        assertFalse(includes[1].hasAttribute("dynamic_layout"))
        assertEquals("@xml/$AKKHOR_KEYBOARD_XML_NAME", includes[1].getAttribute("main_def"))
        assertEquals("@string/$AKKHOR_LABEL_KEY", includes[1].getAttribute("variant_label"))
        assertNotNull(ime.childElements("extra_values").singleOrNull())
    }

    @Test
    fun `appendAkkhorVariantToConditionalXml updates all matching conditional tags once`() {
        val doc = parseTestXml(
            """
            <framework>
              <if language="bn" variant="bengali_bangladesh|bengali_india|handwriting" />
              <else_if language="bn-BD" variant="bengali_bangladesh" />
              <cond language="bn-IN" variant="bengali_india" />
              <cond variant="assamese|bengali_bangladesh|tibetan" />
            </framework>
            """,
            namespaceAware = false,
        )
        assertEquals(3, appendAkkhorVariantToConditionalXml(doc))
        assertEquals(0, appendAkkhorVariantToConditionalXml(doc))

        val root = doc.documentElement
        assertEquals("bengali_bangladesh|bengali_india|handwriting|bengali_akkhor", root.childElements("if").single().getAttribute("variant"))
        assertEquals("bengali_bangladesh|bengali_akkhor", root.childElements("else_if").single().getAttribute("variant"))
        val conds = root.childElements("cond")
        assertEquals("bengali_india", conds[0].getAttribute("variant"))
        assertEquals("assamese|bengali_bangladesh|tibetan|bengali_akkhor", conds[1].getAttribute("variant"))
        assertNull(findSimpleAlphabetTemplateIdRef(parseTestXml("<framework />", namespaceAware = false)))
    }

    @Test
    fun `tagAkkhorBodyLayout sets marker id without overriding the style tag or children`() {
        val doc = parseTestXml(
            """
            <com.google.android.libraries.inputmethod.widgets.SoftKeyboardView xmlns:android="http://schemas.android.com/apk/res/android" style="@style/kb">
              <LinearLayout><include layout="@layout/bottom_row" /></LinearLayout>
            </com.google.android.libraries.inputmethod.widgets.SoftKeyboardView>
            """,
            namespaceAware = true,
        )
        tagAkkhorBodyLayout(doc)
        val root = doc.documentElement
        assertFalse(root.hasAttributeNS(ANDROID_NS, "tag"))
        assertEquals("@id/$AKKHOR_BODY_MARKER_ID_NAME", root.getAttributeNS(ANDROID_NS, "id"))
        assertEquals("@layout/bottom_row", (root.getElementsByTagName("include").item(0) as Element).getAttribute("layout"))
    }

    @Test
    fun `findBnZwnjViewIdRef finds bn bengali_bangladesh mapping view id`() {
        val doc = parseTestXml(
            """
            <framework>
              <if language="bn" variant="bengali_bangladesh|bengali_india|handwriting|bengali_akkhor">
                <key_mapping>
                  <mapping key_id="@id/id_0x7f0b28e6" view_id="@id/id_0x7f0b0006" />
                </key_mapping>
              </if>
            </framework>
            """,
            namespaceAware = false,
        )
        assertEquals("@id/id_0x7f0b0006", findBnZwnjViewIdRef(doc))
        assertEquals("res/layout/layout_0x7f0e0416.xml", layoutRefToResPath("@layout/layout_0x7f0e0416"))
    }
}
