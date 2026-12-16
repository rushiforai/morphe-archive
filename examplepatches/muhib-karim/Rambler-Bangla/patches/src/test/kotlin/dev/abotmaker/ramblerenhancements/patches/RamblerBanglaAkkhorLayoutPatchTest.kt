package dev.abotmaker.ramblerenhancements.patches

import java.io.ByteArrayInputStream
import java.text.Normalizer
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RamblerBanglaAkkhorLayoutPatchTest {
    private fun parseXml(xml: String) =
        DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(ByteArrayInputStream(xml.toByteArray(Charsets.UTF_8)))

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
            assertEquals(
                "Expected NFC normalization on ${k.softkeyIdName}",
                Normalizer.normalize(k.pressData, Normalizer.Form.NFC),
                k.pressData,
            )
            assertTrue(k.pressData.isNotEmpty())
        }

        val expectedP1 = listOf(
            "ধ", "থ", "ে", "র", "ত", "য়", "ু", "ি", "ো", "প", "আ",
            "া", "স", "দ", "ৃ", "গ", "্", "জ", "ক", "ল", "ই", "উ",
            "য", "ষ", "চ", "ভ", "ব", "ন", "ম", "এ", "ও",
        )
        val expectedP2 = listOf(
            "ঢ", "ঠ", "ৈ", "ড়", "ট", "ঞ", "ূ", "ী", "ৌ", "ফ", "ঋ",
            "অ", "শ", "ড", "ঢ়", "ঘ", "হ", "ঝ", "খ", "ৎ", "ঈ", "ঊ",
            "।", "ঙ", "ছ", "ঃ", "ঁ", "ণ", "ং", "ঐ", "ঔ",
        )
        assertEquals(expectedP1, p1.map { it.pressData })
        assertEquals(expectedP2, p2.map { it.pressData })

        assertEquals(listOf("D06_dup", "C06_dup", "B05_dup"), p1.mapNotNull { it.dupViewId })
        assertEquals(listOf("D06_dup", "C06_dup", "B05_dup"), p2.mapNotNull { it.dupViewId })
        assertEquals("COMMIT", p2.single { it.viewId == "B01" }.pressIntent)
        assertEquals(61, AKKHOR_KEYS.count { it.pressIntent == null })
    }

    @Test
    fun `generated softkeys keymapping and keyboard XMLs parse cleanly`() {
        val softkeysXml = buildAkkhorSoftkeysXml("@xml/xml_0x7f170ef1", "@id/id_0x7f0b2688", AKKHOR_KEYS)
        val softkeysDoc = parseXml(softkeysXml)
        val softkeys = softkeysDoc.getElementsByTagName("softkey")
        assertEquals(62, softkeys.length)

        val keymappingXml = buildAkkhorKeymappingXml(AKKHOR_KEYS)
        val kmDoc = parseXml(keymappingXml)
        val mappings = kmDoc.getElementsByTagName("key_mapping")
        assertEquals(2, mappings.length)
        assertEquals("", (mappings.item(0) as org.w3c.dom.Element).getAttribute("state"))
        assertEquals("SHIFT,CAPS", (mappings.item(1) as org.w3c.dom.Element).getAttribute("state"))
        assertEquals(68, kmDoc.getElementsByTagName("mapping").length)

        val ruRefs = AkkhorRuLayoutRefs(
            tabletLayoutRef = "@layout/layout_0x7f0e042e",
            splitDupLayoutRef = "@layout/layout_0x7f0e0417",
            splitNormalLayoutRef = "@layout/layout_0x7f0e0418",
            phoneLayoutRef = "@layout/layout_0x7f0e0416",
            numberRowRef = "@xml/xml_0x7f17076e",
        )
        val keyboardXml = buildAkkhorKeyboardXml("@xml/xml_0x7f170493", "@xml/xml_0x7f170c04", ruRefs)
        val kbDoc = parseXml(keyboardXml)
        val ifs = kbDoc.getElementsByTagName("if")
        assertTrue(
            (0 until ifs.length).any {
                (ifs.item(it) as org.w3c.dom.Element).getAttribute("enable_number_row") == "true"
            },
        )
        assertTrue(keyboardXml.contains("@xml/$AKKHOR_SOFTKEYS_XML_NAME"))
        assertTrue(keyboardXml.contains("@xml/$AKKHOR_KEYMAPPING_XML_NAME"))
    }

    @Test
    fun `injectAkkhorVariantIntoImeDocument places Akkhor second without dynamic_layout and is idempotent`() {
        val sampleIme = """
            <?xml version='1.0' encoding='utf-8' ?>
            <framework>
              <ime language="bn-BD" string_id="ime_bengali_bangladesh">
                <include dynamic_layout="bengali_bangladesh"
                         href="@xml/xml_0x7f1706c0"
                         main_def="@xml/xml_0x7f1704b0"
                         pk_language_tag="bn-Beng-BD"
                         pk_layout_type="extended"
                         variant="bengali_bangladesh"
                         variant_label="@string/string_0x7f14143b" />
                <extra_values>
                  <item id="@id/id_0x7f0b02d7" value="। " />
                </extra_values>
              </ime>
            </framework>
        """.trimIndent()
        val doc = parseXml(sampleIme)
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
        val sampleCond = """
            <framework>
              <if language="bn" variant="bengali_bangladesh|bengali_india|handwriting" />
              <else_if language="bn-BD" variant="bengali_bangladesh" />
              <cond language="bn-IN" variant="bengali_india" />
              <cond variant="assamese|bengali_bangladesh|tibetan" />
            </framework>
        """.trimIndent()
        val doc = parseXml(sampleCond)
        assertEquals(3, appendAkkhorVariantToConditionalXml(doc))
        assertEquals(0, appendAkkhorVariantToConditionalXml(doc))

        val root = doc.documentElement
        assertEquals(
            "bengali_bangladesh|bengali_india|handwriting|bengali_akkhor",
            root.childElements("if").single().getAttribute("variant"),
        )
        assertEquals(
            "bengali_bangladesh|bengali_akkhor",
            root.childElements("else_if").single().getAttribute("variant"),
        )
        val conds = root.childElements("cond")
        assertEquals("bengali_india", conds[0].getAttribute("variant"))
        assertEquals("assamese|bengali_bangladesh|tibetan|bengali_akkhor", conds[1].getAttribute("variant"))
        assertNull(findSimpleAlphabetTemplateIdRef(parseXml("<framework />")))
    }
}
