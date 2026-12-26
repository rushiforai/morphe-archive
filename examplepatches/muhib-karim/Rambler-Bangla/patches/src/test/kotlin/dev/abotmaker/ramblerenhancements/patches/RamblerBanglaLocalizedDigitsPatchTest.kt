package dev.abotmaker.ramblerenhancements.patches

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element

class RamblerBanglaLocalizedDigitsPatchTest {
    @Test
    fun `generated digit pad softkeys XML has all 11 Bengali digits with ASCII long-press`() {
        val xml = buildBnDigitsPadSoftkeysXml("@layout/d", "@layout/z", "@id/lbl")
        val doc = parseTestXml(xml, namespaceAware = false)
        assertEquals(1, doc.getElementsByTagName("softkey_template").length)
        val softkeys = (0 until doc.getElementsByTagName("softkey").length)
            .map { doc.getElementsByTagName("softkey").item(it) as Element }
        assertEquals(11, softkeys.size)
        for ((ascii, bn) in BN_DIGIT_MAP) {
            val match = softkeys.single { it.getAttribute("id") == "@id/${bnPadDigitIdName(ascii)}" }
            assertEquals(bn, match.getAttribute("bn_data"))
            assertEquals(ascii, match.getAttribute("ascii_data"))
        }
        val wideZero = softkeys.single { it.getAttribute("id") == "@id/$BN_PAD_DIGIT_0_WIDE_ID_NAME" }
        assertEquals("@layout/z", wideZero.getAttribute("layout"))
        val actions = wideZero.childElements("action")
        assertEquals("PRESS", actions[0].getAttribute("type"))
        assertEquals("\u09E6", actions[0].getAttribute("data"))
        assertEquals("COMMIT", actions[0].getAttribute("intention"))
        assertEquals("PLAIN_TEXT", actions[0].getAttribute("keycode"))
        assertEquals("LONG_PRESS", actions[1].getAttribute("type"))
        assertEquals("0", actions[1].getAttribute("data"))
    }

    @Test
    fun `injectBnDigitsPadKeyMapping overrides phone, split, and tablet digit mappings idempotently`() {
        val asciiIds = (0..9).associate { "$it" to "@id/ascii_$it" }
        val phoneDoc = parseTestXml(
            """
            <framework>
              <key_mapping>
                <mapping key_id="@id/ascii_1" view_id="@id/v1" />
                <mapping key_id="@id/wide_0" view_id="@id/v0" />
                <mapping key_id="@id/ascii_0" view_id="@id/vt0" />
              </key_mapping>
            </framework>
            """,
            namespaceAware = false,
        )
        assertEquals(3, injectBnDigitsPadKeyMapping(phoneDoc, asciiIds, "@id/wide_0"))
        assertEquals(0, injectBnDigitsPadKeyMapping(phoneDoc, asciiIds, "@id/wide_0"))
        val addedIf = phoneDoc.documentElement.childElements("if").single()
        assertEquals(BN_LOCALIZED_DIGIT_LANG_EXPR, addedIf.getAttribute("language"))
        val mapped = addedIf.childElements("key_mapping").single().childElements("mapping")
            .associate { it.getAttribute("view_id") to it.getAttribute("key_id") }
        assertEquals("@id/rambler_bn_pad_digit_1", mapped["@id/v1"])
        assertEquals("@id/$BN_PAD_DIGIT_0_WIDE_ID_NAME", mapped["@id/v0"])
        assertEquals("@id/$BN_PAD_DIGIT_0_TABLET_ID_NAME", mapped["@id/vt0"])
        // Original unconditional ASCII mapping stays intact for non-Bangla languages.
        assertEquals(3, phoneDoc.documentElement.childElements("key_mapping").single().childElements("mapping").size)
    }

    @Test
    fun `appendLanguagesToMatchingElements handles padded whitespace and is idempotent`() {
        val doc = parseTestXml(
            """
            <framework>
              <if show_secondary_digits="true">
                <else_if language="ctg-BD|grt-Beng">
                  <merge_key_mapping><merge key_id="@id/a" view_id="@id/b" /></merge_key_mapping>
                </else_if>
              </if>
              <else_if language="as-IN | bn-BD | bpy-IN | ctg-BD ">
                <key_mapping><mapping key_id="@id/c" view_id="@id/d" /></key_mapping>
              </else_if>
              <else_if language="bn-BD|bn-IN" variant="qwerty">
                <key_mapping><mapping key_id="@id/e" view_id="@id/f" /></key_mapping>
              </else_if>
            </framework>
            """,
            namespaceAware = false,
        )
        assertEquals(1, appendLanguagesToMatchingElements(doc, setOf("ctg-BD", "bpy-IN"), BN_LOCALIZED_DIGIT_LANGS, childTagRequired = "mapping"))
        assertEquals(0, appendLanguagesToMatchingElements(doc, setOf("ctg-BD", "bpy-IN"), BN_LOCALIZED_DIGIT_LANGS, childTagRequired = "mapping"))
        assertEquals(1, appendLanguagesToMatchingElements(doc, setOf("ctg-BD"), BN_LOCALIZED_DIGIT_LANGS, ancestorAttr = "show_secondary_digits" to "true", childTagRequired = "merge"))
        assertEquals(0, appendLanguagesToMatchingElements(doc, setOf("ctg-BD"), BN_LOCALIZED_DIGIT_LANGS, ancestorAttr = "show_secondary_digits" to "true", childTagRequired = "merge"))

        val elseIfs = doc.documentElement.childElements("else_if")
        assertEquals("as-IN|bn-BD|bpy-IN|ctg-BD|bn-IN|bn-XU", elseIfs[0].getAttribute("language"))
        assertEquals("bn-BD|bn-IN", elseIfs[1].getAttribute("language"))
        val hintEl = doc.documentElement.childElements("if").single().childElements("else_if").single()
        assertEquals("ctg-BD|grt-Beng|bn-BD|bn-IN|bn-XU", hintEl.getAttribute("language"))
    }

    @Test
    fun `long press currency uses Taka on mixed layouts without changing other languages or native variants`() {
        for (view in listOf("C03", "D03")) {
            val doc = parseTestXml(
                """
                <framework><if enable_secondary_symbols="true">
                  <if language="other" />
                  <else_if language="bn-Latn|en-IN|hi"><merge_key_mapping exclude_state="ALT,CTRL"><merge view_id="@id/$view" key_id="@id/rupeeHint"/></merge_key_mapping></else_if>
                  <else_if language="as-IN|bn-BD|bn-IN" variant="qwerty"><merge_key_mapping exclude_state="ALT,CTRL"><merge view_id="@id/$view" key_id="@id/rupeeHint"/></merge_key_mapping></else_if>
                  <else_if language="ccp-BD|ctg-BD"><merge_key_mapping><merge view_id="@id/$view" key_id="@id/takaHint"/></merge_key_mapping></else_if>
                  <else />
                </if></framework>
                """, namespaceAware = false,
            )
            assertTrue(fixBengaliCurrencyHints(doc))
            assertFalse(fixBengaliCurrencyHints(doc))
            val rules = doc.documentElement.childElements("if").single().childElements("else_if")
            fun hint(lang: String, variant: String = "qwerty"): String? {
                val rule = rules.singleOrNull { lang in it.getAttribute("language").split('|') &&
                    (!it.hasAttribute("variant") || it.getAttribute("variant") == variant) } ?: return null
                val mapping = rule.childElements("merge_key_mapping").single()
                assertEquals("ALT,CTRL", mapping.getAttribute("exclude_state"))
                val merge = mapping.childElements("merge").single()
                assertEquals("@id/$view", merge.getAttribute("view_id"))
                return merge.getAttribute("key_id")
            }
            for (lang in listOf("bn-BD", "bn-IN", "bn-Latn", "bn-XU")) assertEquals("@id/takaHint", hint(lang))
            for (lang in listOf("en-IN", "hi", "as-IN")) assertEquals("@id/rupeeHint", hint(lang))
            assertEquals(null, hint("bn-BD", "bengali_bangladesh"))
        }
    }

    @Test
    fun `fixBengaliPrimaryCurrencyMappings switches Bengali layouts to Taka inside chain and preserves en-IN`() {
        val doc = parseTestXml(
            """
            <framework>
              <else_if language="bn-BD" variant="bengali_bangladesh|handwriting|bengali_akkhor">
                <key_mapping><mapping key_id="@id/taka" view_id="@id/c03" /></key_mapping>
              </else_if>
              <else_if language="bn-BD" variant="qwerty">
                <key_mapping><mapping key_id="@id/rupee" view_id="@id/c03" /></key_mapping>
              </else_if>
              <else_if language="bn-IN|bn-Latn|en-IN|hi">
                <key_mapping><mapping key_id="@id/rupee" view_id="@id/c03" /></key_mapping>
              </else_if>
              <if language="bn-XU">
                <key_mapping><mapping key_id="@id/taka" view_id="@id/c03" /></key_mapping>
              </if>
            </framework>
            """,
            namespaceAware = false,
        )
        val ids = fixBengaliPrimaryCurrencyMappings(doc)
        assertEquals(BnCurrencyIds("@id/taka", "@id/rupee"), ids)
        // Idempotent on second run because bn-BD qwerty is no longer mapped to rupee.
        assertEquals(null, fixBengaliPrimaryCurrencyMappings(doc))
        assertTrue(doc.documentElement.childElements("if").none { it.getAttribute("language") == "bn-XU" })
        val elseIfs = doc.documentElement.childElements("else_if")
        assertEquals(4, elseIfs.size)
        assertEquals("@id/taka", elseIfs[0].childElements("key_mapping").single().childElements("mapping").single().getAttribute("key_id"))
        assertEquals("bn-BD", elseIfs[1].getAttribute("language"))
        assertEquals("qwerty", elseIfs[1].getAttribute("variant"))
        assertEquals("@id/taka", elseIfs[1].childElements("key_mapping").single().childElements("mapping").single().getAttribute("key_id"))
        assertEquals("bn-IN|bn-Latn|bn-XU", elseIfs[2].getAttribute("language"))
        assertEquals("@id/taka", elseIfs[2].childElements("key_mapping").single().childElements("mapping").single().getAttribute("key_id"))
        assertEquals("en-IN|hi", elseIfs[3].getAttribute("language"))
        assertEquals("@id/rupee", elseIfs[3].childElements("key_mapping").single().childElements("mapping").single().getAttribute("key_id"))
    }

    @Test
    fun `fixBengaliSecondaryCurrencyMappings replaces Rupee with Taka, keeps Dollar, and adds bn-XU`() {
        val doc = parseTestXml(
            """
            <framework>
              <if language="bn-BD" variant="bengali_bangladesh|handwriting">
                <key_mapping state="SUB_CATEGORY_1">
                  <mapping key_id="@id/dollar" view_id="@id/c03" />
                  <mapping key_id="@id/rupee" view_id="@id/c04" />
                </key_mapping>
              </if>
              <if language="bn-IN|bn-Latn">
                <key_mapping state="SUB_CATEGORY_1">
                  <mapping key_id="@id/dollar" view_id="@id/c03" />
                  <mapping key_id="@id/taka" view_id="@id/c04" />
                </key_mapping>
              </if>
            </framework>
            """,
            namespaceAware = false,
        )
        val ids = BnCurrencyIds("@id/taka", "@id/rupee")
        assertTrue(fixBengaliSecondaryCurrencyMappings(doc, ids))
        assertFalse(fixBengaliSecondaryCurrencyMappings(doc, ids))
        val bnBdMap = doc.documentElement.childElements("if").first { it.getAttribute("language") == "bn-BD" }
            .childElements("key_mapping").single().childElements("mapping").associate { it.getAttribute("view_id") to it.getAttribute("key_id") }
        assertEquals("@id/dollar", bnBdMap["@id/c03"])
        assertEquals("@id/taka", bnBdMap["@id/c04"])
        val bnXuMap = doc.documentElement.childElements("if").single { it.getAttribute("language") == "bn-XU" }
            .childElements("key_mapping").single().childElements("mapping").associate { it.getAttribute("view_id") to it.getAttribute("key_id") }
        assertEquals("@id/dollar", bnXuMap["@id/c03"])
        assertEquals("@id/taka", bnXuMap["@id/c04"])
    }
}
