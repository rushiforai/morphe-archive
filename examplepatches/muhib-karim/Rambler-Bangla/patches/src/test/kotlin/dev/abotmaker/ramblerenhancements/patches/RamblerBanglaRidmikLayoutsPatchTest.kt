package dev.abotmaker.ramblerenhancements.patches

import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element

class RamblerBanglaRidmikLayoutsPatchTest {
    @Test
    fun `fixed Ridmik layout keymaps are complete unique and valid`() {
        assertEquals(3, RIDMIK_FIXED_LAYOUTS.size)
        val xmlNames = mutableSetOf<String>()
        val allIdNames = mutableSetOf<String>()
        for (spec in RIDMIK_FIXED_LAYOUTS) {
            assertEquals(62, spec.keys.size)
            assertEquals(31, spec.keys.count { it.page == 1 })
            assertEquals(31, spec.keys.count { it.page == 2 })
            assertEquals(62, spec.keys.map { it.softkeyIdName }.toSet().size)
            assertEquals(62, spec.keys.map { it.page to it.viewId }.toSet().size)
            assertTrue("Duplicate XML name ${spec.softkeysXml}", xmlNames.add(spec.softkeysXml))
            assertTrue("Duplicate XML name ${spec.keymappingXml}", xmlNames.add(spec.keymappingXml))
            assertTrue("Duplicate XML name ${spec.keyboardXml}", xmlNames.add(spec.keyboardXml))
            spec.keys.forEach { assertTrue("Duplicate id ${it.softkeyIdName}", allIdNames.add(it.softkeyIdName)) }
        }
        // Probhat page 1 B09 must hold rri-kar (ৃ), not duplicate ং.
        assertEquals("\u09C3", PROBHAT_KEYS.single { it.page == 1 && it.viewId == "B09" }.pressData)
        assertEquals("\u0982", PROBHAT_KEYS.single { it.page == 2 && it.viewId == "C09" }.pressData)
    }

    @Test
    fun `buildRidmikKeyboardXml references each layout's own softkeys and keymapping XML`() {
        val ruRefs = AkkhorRuLayoutRefs(
            "@layout/rambler_ridmik_body_tablet",
            "@layout/rambler_ridmik_body_split_dup",
            "@layout/rambler_ridmik_body_split_normal",
            "@layout/rambler_ridmik_body_phone",
            "@xml/xml_0x7f17076e",
        )
        for (spec in RIDMIK_FIXED_LAYOUTS) {
            val xml = buildRidmikKeyboardXml("@xml/xml_0x7f170493", spec.softkeysXml, spec.keymappingXml, "@xml/xml_0x7f170c04", ruRefs)
            val parsed = parseTestXml(xml, namespaceAware = false)
            assertTrue(xml.contains("@xml/${spec.softkeysXml}"))
            assertTrue(xml.contains("@xml/${spec.keymappingXml}"))
            assertFalse("Must not leak Akkhor softkeys into ${spec.variant}", xml.contains(AKKHOR_SOFTKEYS_XML_NAME))
            assertFalse("Must not leak Akkhor keymapping into ${spec.variant}", xml.contains(AKKHOR_KEYMAPPING_XML_NAME))
            assertTrue(parsed.getElementsByTagName("softkeys").length == 1)
        }
    }

    @Test
    fun `clean 3-row keyboard groups omit Indic 5-row layout_theme and o2z override`() {
        val avroXml = buildAvroKeyboardGroupXml("@xml/G89", "@xml/jaz")
        val avroDoc = parseTestXml(avroXml, namespaceAware = false)
        assertEquals("true", avroDoc.documentElement.getAttribute("variant_name_mandatory"))
        assertFalse(avroXml.contains("layout_theme"))
        assertFalse(avroXml.contains("o2z"))
        val avroGrp = avroDoc.documentElement.childElements("keyboard_group").single()
        assertEquals("true", avroGrp.childElements("include")[0].getAttribute("support_a11y_keyboard"))
        assertEquals("@xml/G89", avroGrp.childElements("include")[0].getAttribute("href"))
        assertEquals("@xml/jaz", avroGrp.childElements("include")[1].getAttribute("href"))

        val fixedXml = buildFixedRidmikKeyboardGroupXml("@xml/fxB", "@xml/G89", "@xml/YoI")
        val fixedDoc = parseTestXml(fixedXml, namespaceAware = false)
        assertEquals("@xml/fxB", fixedDoc.documentElement.getAttribute("lang_def"))
        assertEquals("true", fixedDoc.documentElement.getAttribute("variant_name_mandatory"))
        assertFalse(fixedXml.contains("layout_theme"))
        val fixedGrp = fixedDoc.documentElement.childElements("keyboard_group").single()
        assertEquals("false", fixedGrp.childElements("include")[0].getAttribute("support_a11y_keyboard"))
        assertEquals("@xml/G89", fixedGrp.childElements("include")[0].getAttribute("href"))
        assertEquals("@xml/YoI", fixedGrp.childElements("include")[1].getAttribute("href"))
    }

    @Test
    fun `injectRidmikVariantsIntoImeDocument adds all 4 layouts alongside Akkhor and is idempotent`() {
        val doc = parseTestXml(
            """
            <framework>
              <ime language="bn-BD" string_id="ime_bengali_bangladesh">
                <include dynamic_layout="bengali_bangladesh" href="@xml/kop" main_def="@xml/z65" pk_language_tag="bn-Beng-BD" pk_layout_type="extended" variant="bengali_bangladesh" variant_label="@string/stock_bn" />
                <include href="@xml/kop" main_def="@xml/rambler_keyboard_bn_akkhor" pk_language_tag="bn-Beng-BD" pk_layout_type="extended" variant="bengali_akkhor" variant_label="@string/rambler_layout_akkhor" />
                <extra_values><item id="@id/dari" value="। " /></extra_values>
              </ime>
            </framework>
            """,
            namespaceAware = false,
        )
        assertEquals(4, injectRidmikVariantsIntoImeDocument(doc, "@xml/$RIDMIK_AVRO_GROUP_XML", "@xml/$RIDMIK_FIXED_GROUP_XML", "@xml/nY4", "@xml/PVV"))
        assertEquals(0, injectRidmikVariantsIntoImeDocument(doc, "@xml/$RIDMIK_AVRO_GROUP_XML", "@xml/$RIDMIK_FIXED_GROUP_XML", "@xml/nY4", "@xml/PVV"))

        val includes = doc.documentElement.childElements("ime").single().childElements("include")
        assertEquals(
            listOf("bengali_bangladesh", "bengali_akkhor", "bengali_avro", "bengali_probhat", "bengali_jatiya_2018", "bengali_jatiya"),
            includes.map { it.getAttribute("variant") },
        )
        val avro = includes[2]
        assertEquals("@xml/$RIDMIK_AVRO_GROUP_XML", avro.getAttribute("href"))
        assertEquals("@xml/nY4", avro.getAttribute("lang_def"))
        assertEquals("@xml/PVV", avro.getAttribute("main_def"))
        assertEquals("bn-Latn-BD", avro.getAttribute("pk_language_tag"))
        assertEquals("qwerty", avro.getAttribute("pk_layout_type"))
        assertFalse(avro.hasAttribute("dynamic_layout"))
        assertEquals("@xml/$RIDMIK_FIXED_GROUP_XML", includes[3].getAttribute("href"))
        assertEquals("@xml/rambler_keyboard_bn_probhat", includes[3].getAttribute("main_def"))
        assertEquals("@xml/$RIDMIK_FIXED_GROUP_XML", includes[4].getAttribute("href"))
        assertEquals("@xml/rambler_keyboard_bn_jatiya_2018", includes[4].getAttribute("main_def"))
        assertEquals("@xml/$RIDMIK_FIXED_GROUP_XML", includes[5].getAttribute("href"))
        assertEquals("@xml/rambler_keyboard_bn_jatiya", includes[5].getAttribute("main_def"))
    }

    @Test
    fun `appendRidmikVariantsToConditionalXml excludes bengali_avro and is idempotent`() {
        val doc = parseTestXml(
            """
            <framework>
              <if language="bn" variant="bengali_bangladesh|bengali_india|bengali_akkhor" />
              <cond variant="bengali_india" />
            </framework>
            """,
            namespaceAware = false,
        )
        assertEquals(1, appendRidmikVariantsToConditionalXml(doc, RIDMIK_FIXED_VARIANTS))
        assertEquals(0, appendRidmikVariantsToConditionalXml(doc, RIDMIK_FIXED_VARIANTS))
        val attr = (doc.getElementsByTagName("if").item(0) as Element).getAttribute("variant")
        assertEquals("bengali_bangladesh|bengali_india|bengali_akkhor|bengali_probhat|bengali_jatiya_2018|bengali_jatiya", attr)
        assertFalse(attr.contains("bengali_avro"))
    }

    @Test
    fun `resolveRidmikImeTargets traverses superinterfaces for IImeDelegate`() {
        val loxj = dexClass("Loxj;", DEX_PUB_ABSTRACT, methods = listOf(
            dexMethod("Loxj;", "gc", listOf("I", "I", "I"), "Lpdx;", DEX_PUB_ABSTRACT),
        ))
        val loxk = dexClass("Loxk;", DEX_PUB_ABSTRACT, interfaces = listOf("Loxh;", "Loxj;", "Loxl;"), methods = listOf(
            dexMethod("Loxk;", "Q", emptyList(), "Lwpa;", DEX_PUB_ABSTRACT),
        ))
        // Place a partial IImeDelegate wrapper (like Gboard 18.5.4's Lnnw;) before Lpbd; to ensure we skip incomplete wrappers.
        val loxn = dexClass("Loxn;", DEX_PUB, interfaces = listOf("Loxk;"), fields = listOf(dexField("Loxn;", "a", "Loxk;")))
        val lnnw = dexClass("Lnnw;", DEX_PUB, superClass = "Loxn;", methods = listOf(
            dexVoidMethod("Lnnw;", "t", listOf(TYPE_CHAR_SEQUENCE, "I")),
            dexVoidMethod("Lnnw;", "e", listOf(TYPE_CHAR_SEQUENCE, "I")),
            dexVoidMethod("Lnnw;", "j"),
            dexVoidMethod("Lnnw;", "w", listOf("Z")),
            dexVoidMethod("Lnnw;", "a", listOf("Ljava/util/List;", "Lowu;", "Z")),
        ))
        val lpcn = dexClass("Lpcn;", DEX_PUB_ABSTRACT, methods = listOf(
            dexMethod("Lpcn;", "L", listOf("I"), TYPE_CHAR_SEQUENCE, DEX_PUB_ABSTRACT),
            dexMethod("Lpcn;", "K", listOf("I"), TYPE_CHAR_SEQUENCE, DEX_PUB_ABSTRACT),
        ))
        val lpcg = dexClass("Lpcg;", DEX_PUB, interfaces = listOf("Lpcn;"), methods = listOf(
            dexMethod("Lpcg;", "L", listOf("I"), TYPE_CHAR_SEQUENCE, regs = 3, smali = """
                const-string v0, "InputConnectionWrapper.getTextBeforeCursor"
                const/4 v0, 0x0
                return-object v0
            """),
            dexMethod("Lpcg;", "K", listOf("I"), TYPE_CHAR_SEQUENCE, regs = 3, smali = """
                const-string v0, "InputConnectionWrapper.getTextAfterCursor"
                const/4 v0, 0x0
                return-object v0
            """),
        ))
        val lpbc = dexClass("Lpbc;", DEX_PUB, interfaces = listOf("Loxk;"), fields = listOf(dexField("Lpbc;", "a", "Lpbh;")))
        val lpbd = dexClass("Lpbd;", DEX_PUB, superClass = "Lpbc;", methods = listOf(
            dexVoidMethod("Lpbd;", "t", listOf(TYPE_CHAR_SEQUENCE, "I")),
            dexVoidMethod("Lpbd;", "e", listOf(TYPE_CHAR_SEQUENCE, "I")),
            dexVoidMethod("Lpbd;", "j"),
            dexVoidMethod("Lpbd;", "w", listOf("Z")),
            dexVoidMethod("Lpbd;", "a", listOf("Ljava/util/List;", "Lowu;", "Z")),
            dexMethod("Lpbd;", "gh", listOf("I"), TYPE_CHAR_SEQUENCE, regs = 3, smali = """
                const/4 v0, 0x0
                invoke-interface {v0, p1}, Lpcn;->L(I)Ljava/lang/CharSequence;
                move-result-object v0
                return-object v0
            """),
            dexMethod("Lpbd;", "gg", listOf("I"), TYPE_CHAR_SEQUENCE, regs = 3, smali = """
                const/4 v0, 0x0
                invoke-interface {v0, p1}, Lpcn;->K(I)Ljava/lang/CharSequence;
                move-result-object v0
                return-object v0
            """),
            dexVoidMethod("Lpbd;", "r", listOf("I", "I", TYPE_CHAR_SEQUENCE, "Z", "Z")),
        ))
        val imeDef = dexClass("Lcom/google/android/libraries/inputmethod/metadata/ImeDef;", DEX_PUB, fields = listOf(
            dexField("Lcom/google/android/libraries/inputmethod/metadata/ImeDef;", "h", "Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;"),
        ))
        val grpDef = dexClass("Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;", DEX_PUB, fields = listOf(
            dexField("Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;", "c", TYPE_STRING),
        ))
        val kbdType = dexClass("Lqch;", DEX_PUB, fields = listOf(dexField("Lqch;", "m", TYPE_STRING)))
        val absIme = dexClass("Lcom/google/android/libraries/inputmethod/ime/AbstractIme;", DEX_PUB, fields = listOf(
            dexField("Lcom/google/android/libraries/inputmethod/ime/AbstractIme;", "C", TYPE_CONTEXT),
            dexField("Lcom/google/android/libraries/inputmethod/ime/AbstractIme;", "D", "Loxk;"),
            dexField("Lcom/google/android/libraries/inputmethod/ime/AbstractIme;", "E", "Loxk;"),
            dexField("Lcom/google/android/libraries/inputmethod/ime/AbstractIme;", "F", "Lcom/google/android/libraries/inputmethod/metadata/ImeDef;"),
            dexField("Lcom/google/android/libraries/inputmethod/ime/AbstractIme;", "H", TYPE_EDITOR_INFO),
        ))
        val latin = dexClass("Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;", DEX_PUB, superClass = "Lcom/google/android/libraries/inputmethod/ime/AbstractIme;", methods = listOf(
            dexVoidMethod("Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;", "fC", listOf("Lqch;")),
        ))
        val classes = listOf(loxj, loxk, loxn, lnnw, lpcn, lpcg, lpbc, lpbd, imeDef, grpDef, kbdType, absIme, latin)
        val targets = resolveRidmikImeTargets(classes.associateBy { it.type }, classes)
        assertEquals("C", targets.imeContextField)
        assertEquals("D", targets.imeDelegateField)
        assertEquals("F", targets.imeDefField)
        assertEquals("H", targets.imeEditorInfoField)
        assertEquals("h", targets.imeDefGroupField)
        assertEquals("c", targets.kbdGroupVariantField)
        assertEquals("m", targets.kbdTypeNameField)
        assertEquals("t", targets.delegateSetComposing)
        assertEquals("e", targets.delegateCommitText)
        assertEquals("j", targets.delegateFinishComposing)
        assertEquals("w", targets.delegateTextCandidatesUpdated)
        assertEquals("a", targets.delegateAppendCandidates)
        assertEquals("gh", targets.delegateBeforeCursor)
        assertEquals("gg", targets.delegateAfterCursor)
        assertEquals("r", targets.delegateReplaceText)
    }

    @Test
    fun `resolveRidmikImeTargets resolves obfuscated before and after cursor names from trace strings`() {
        val loxj = dexClass("Loxj;", DEX_PUB_ABSTRACT, methods = listOf(
            dexMethod("Loxj;", "gc", listOf("I", "I", "I"), "Lpdx;", DEX_PUB_ABSTRACT),
        ))
        val loxk = dexClass("Loxk;", DEX_PUB_ABSTRACT, interfaces = listOf("Loxh;", "Loxj;", "Loxl;"))
        val lpcn = dexClass("Lxpcn;", DEX_PUB_ABSTRACT, methods = listOf(
            dexMethod("Lxpcn;", "bMethod", listOf("I"), TYPE_CHAR_SEQUENCE, DEX_PUB_ABSTRACT),
            dexMethod("Lxpcn;", "aMethod", listOf("I"), TYPE_CHAR_SEQUENCE, DEX_PUB_ABSTRACT),
        ))
        val lpcg = dexClass("Lxpcg;", DEX_PUB, interfaces = listOf("Lxpcn;"), methods = listOf(
            dexMethod("Lxpcg;", "bMethod", listOf("I"), TYPE_CHAR_SEQUENCE, regs = 3, smali = """
                const-string v0, "InputConnectionWrapper.getTextBeforeCursor"
                const/4 v0, 0x0
                return-object v0
            """),
            dexMethod("Lxpcg;", "aMethod", listOf("I"), TYPE_CHAR_SEQUENCE, regs = 3, smali = """
                const-string v0, "InputConnectionWrapper.getTextAfterCursor"
                const/4 v0, 0x0
                return-object v0
            """),
        ))
        val lpbd = dexClass("Lxpbd;", DEX_PUB, interfaces = listOf("Loxk;"), methods = listOf(
            dexVoidMethod("Lxpbd;", "t", listOf(TYPE_CHAR_SEQUENCE, "I")),
            dexVoidMethod("Lxpbd;", "e", listOf(TYPE_CHAR_SEQUENCE, "I")),
            dexVoidMethod("Lxpbd;", "j"),
            dexVoidMethod("Lxpbd;", "w", listOf("Z")),
            dexVoidMethod("Lxpbd;", "a", listOf("Ljava/util/List;", "Lowu;", "Z")),
            dexMethod("Lxpbd;", "xBefore", listOf("I"), TYPE_CHAR_SEQUENCE, regs = 3, smali = """
                const/4 v0, 0x0
                invoke-interface {v0, p1}, Lxpcn;->bMethod(I)Ljava/lang/CharSequence;
                move-result-object v0
                return-object v0
            """),
            dexMethod("Lxpbd;", "yAfter", listOf("I"), TYPE_CHAR_SEQUENCE, regs = 3, smali = """
                const/4 v0, 0x0
                invoke-interface {v0, p1}, Lxpcn;->aMethod(I)Ljava/lang/CharSequence;
                move-result-object v0
                return-object v0
            """),
            dexVoidMethod("Lxpbd;", "r", listOf("I", "I", TYPE_CHAR_SEQUENCE, "Z", "Z")),
        ))
        val imeDef = dexClass("Lcom/google/android/libraries/inputmethod/metadata/ImeDef;", DEX_PUB, fields = listOf(
            dexField("Lcom/google/android/libraries/inputmethod/metadata/ImeDef;", "h", "Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;"),
        ))
        val grpDef = dexClass("Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;", DEX_PUB, fields = listOf(
            dexField("Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;", "c", TYPE_STRING),
        ))
        val kbdType = dexClass("Lqch;", DEX_PUB, fields = listOf(dexField("Lqch;", "m", TYPE_STRING)))
        val absIme = dexClass("Lcom/google/android/libraries/inputmethod/ime/AbstractIme;", DEX_PUB, fields = listOf(
            dexField("Lcom/google/android/libraries/inputmethod/ime/AbstractIme;", "C", TYPE_CONTEXT),
            dexField("Lcom/google/android/libraries/inputmethod/ime/AbstractIme;", "D", "Loxk;"),
            dexField("Lcom/google/android/libraries/inputmethod/ime/AbstractIme;", "F", "Lcom/google/android/libraries/inputmethod/metadata/ImeDef;"),
            dexField("Lcom/google/android/libraries/inputmethod/ime/AbstractIme;", "H", TYPE_EDITOR_INFO),
        ))
        val latin = dexClass("Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;", DEX_PUB, superClass = "Lcom/google/android/libraries/inputmethod/ime/AbstractIme;", methods = listOf(
            dexVoidMethod("Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;", "fC", listOf("Lqch;")),
        ))
        val classes = listOf(loxj, loxk, lpcn, lpcg, lpbd, imeDef, grpDef, kbdType, absIme, latin)
        val targets = resolveRidmikImeTargets(classes.associateBy { it.type }, classes)
        assertEquals("xBefore", targets.delegateBeforeCursor)
        assertEquals("yAfter", targets.delegateAfterCursor)
    }

    @Test
    fun `installRidmikLatinImeHooksOnClass installs all 9 hooks once idempotently`() {
        val owner = "Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;"
        val latin = dexMutableClass(owner, DEX_PUB, "Lcom/google/android/libraries/inputmethod/ime/AbstractIme;", methods = listOf(
            dexMethod(owner, "p", listOf("Lohe;"), "Z", regs = 35, smali = "const/4 v0, 0x0\nreturn v0"),
            dexVoidMethod(owner, "fw", listOf(TYPE_EDITOR_INFO, "Z", "Lqch;"), regs = 30, smali = "return-void"),
            dexVoidMethod(owner, "a", emptyList(), regs = 4, smali = "return-void"),
            dexVoidMethod(owner, "fC", listOf("Lqch;"), regs = 13, smali = "return-void"),
            dexVoidMethod(owner, "fE", listOf("Lpdl;", "I", "I", "I", "I"), regs = 31, smali = "return-void"),
            dexVoidMethod(owner, "fz", emptyList(), regs = 10, smali = "return-void"),
            dexVoidMethod(owner, "l", listOf("I", "Z"), regs = 7, smali = "return-void"),
            dexVoidMethod(owner, "t", listOf("Lowu;", "Z"), regs = 10, smali = "return-void"),
            dexVoidMethod(owner, "s", listOf("Lowu;", "Z"), regs = 10, smali = "return-void"),
        ))
        repeat(2) { installRidmikLatinImeHooksOnClass(latin) }
        val pWrapper = latin.methods.single { it.name == "p" }
        assertTrue("Expected wrapped helper ramblerRidmikStockHandle", latin.methods.any { it.name == "ramblerRidmikStockHandle" })
        for (hookName in listOf("handleEvent", "afterStockHandleEvent")) {
            val pCalls = pWrapper.implementation!!.instructions.count {
                it is ReferenceInstruction && it.reference is MethodReference &&
                    (it.reference as MethodReference).let { mr ->
                        mr.definingClass == RIDMIK_IME_RUNTIME_TYPE && mr.name == hookName
                    }
            }
            assertEquals("Hook p -> $hookName should be installed once", 1, pCalls)
        }
        val expected = mapOf(
            "fw" to "onActivate",
            "a" to "onDeactivate",
            "fC" to "onKeyboardActivated",
            "fE" to "onSelectionChanged",
            "fz" to "onFinishComposing",
            "l" to "requestCandidates",
            "t" to "selectTextCandidate",
            "s" to "selectTextCandidate",
        )
        for ((mName, hookName) in expected) {
            val m = latin.methods.single { it.name == mName }
            val calls = m.implementation!!.instructions.count {
                it is ReferenceInstruction && it.reference is MethodReference &&
                    (it.reference as MethodReference).let { mr ->
                        mr.definingClass == RIDMIK_IME_RUNTIME_TYPE && mr.name == hookName
                    }
            }
            assertEquals("Hook $mName -> $hookName should be installed once", 1, calls)
        }
    }
}
