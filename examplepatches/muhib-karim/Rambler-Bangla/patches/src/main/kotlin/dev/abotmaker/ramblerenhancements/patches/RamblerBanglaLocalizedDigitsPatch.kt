/*
 * Rambler Bangla - Native Bengali digit & keypad localization patch for Gboard 18.5.4+.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.resource.PublicXmlManager
import java.util.concurrent.atomic.AtomicReference
import org.w3c.dom.Document
import org.w3c.dom.Element

internal const val BN_DIGITS_PAD_SOFTKEYS_XML_NAME = "rambler_softkeys_bn_digits_pad"
internal val BN_LOCALIZED_DIGIT_LANGS = listOf("bn-BD", "bn-IN", "bn-XU")
internal const val BN_LOCALIZED_DIGIT_LANG_EXPR = "bn-BD|bn-IN|bn-XU"
internal const val BN_PAD_DIGIT_TMPL_ID_NAME = "rambler_bn_pad_digit_tmpl"
internal const val BN_PAD_DIGIT_0_WIDE_ID_NAME = "rambler_bn_pad_digit_0_wide"
internal const val BN_PAD_DIGIT_0_TABLET_ID_NAME = "rambler_bn_pad_digit_0_tablet"

internal val BN_DIGIT_MAP: List<Pair<String, String>> = listOf(
    "1" to "\u09E7", "2" to "\u09E8", "3" to "\u09E9",
    "4" to "\u09EA", "5" to "\u09EB", "6" to "\u09EC",
    "7" to "\u09ED", "8" to "\u09EE", "9" to "\u09EF",
    "0" to "\u09E6",
)

internal fun bnPadDigitIdName(asciiDigit: String): String =
    if (asciiDigit == "0") BN_PAD_DIGIT_0_TABLET_ID_NAME else "rambler_bn_pad_digit_$asciiDigit"

internal val BN_PAD_DIGIT_ALL_ID_NAMES: List<String> = buildList {
    add(BN_PAD_DIGIT_TMPL_ID_NAME)
    for (d in 1..9) add("rambler_bn_pad_digit_$d")
    add(BN_PAD_DIGIT_0_TABLET_ID_NAME)
    add(BN_PAD_DIGIT_0_WIDE_ID_NAME)
}

private val resolvedBnDigitXmlIds = AtomicReference<Set<Int>?>(null)

internal data class BnDigitSoftkeyRefs(
    val digitLayoutRef: String,
    val wideZeroLayoutRef: String,
    val labelLocationRef: String,
    val asciiDigitKeyIds: Map<String, String>,
    val wideZeroKeyId: String,
)

private fun resolveBnDigitDexAnchors(context: BytecodePatchContext): Set<Int> {
    val provider = RamblerDynamicResolver.dexIndex(context)
        .classesWithAllStrings("bn-BD", "bengali_bangladesh", "ru-RU", "russian")
        .firstNotNullOfOrNull { cls ->
            cls.methods.firstOrNull { !it.isStatic && it.containsAllStrings("bn-BD", "bengali_bangladesh", "ru-RU", "russian") }
        } ?: failPatch("FAIL-CLOSED: Could not locate Gboard IME map method for Bengali localized digits")
    return resolveLanguageXmlIds(context, provider, "bn-BD", "bengali_bangladesh")
        .ifEmpty { failPatch("FAIL-CLOSED: Resolved empty bn-BD XML anchor set for Bengali localized digits") }
}

internal val ramblerBanglaLocalizedDigitsBytecodePatch = bytecodePatch(
    description = "Resolve Gboard bn-BD/bn-XU keyboard XML resource anchors for localized Bengali digits.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    execute { resolvedBnDigitXmlIds.set(resolveBnDigitDexAnchors(this)) }
}

internal val ramblerBanglaLocalizedDigitsResourcePatch = resourcePatch(
    description = "Localize Gboard 1234 digit keypad, number row, symbols top row, digit hints, ?123 key, and Taka key to Bengali for bn-BD, bn-IN, and bn-XU while keeping OTP/numeric fields ASCII.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(ramblerBanglaLocalizedDigitsBytecodePatch, ramblerSharedSettingsResourcePatch)
    execute {
        val anchors = resolvedBnDigitXmlIds.getAndSet(null)
            ?: failPatch("FAIL-CLOSED: Bengali localized digit DEX anchors were not resolved")
        decode("res/values/public.xml", "res/values/ids.xml")
        val idToXmlName = parsePublicXmlTypeEntries(this["res/values/public.xml", false], "xml")
        val candidatePaths = anchors.mapNotNull { idToXmlName[it]?.let { n -> "res/xml/$n.xml" } }.distinct()
            .ifEmpty { failPatch("FAIL-CLOSED: No XML resource paths matched bn-BD digit anchors $anchors") }
        decode(*candidatePaths.toTypedArray())

        val (bnGroupRef, bnMainDefRef) = resolveBnImeRefs(candidatePaths)
        val bnTranslitGroupRef = resolveBnXuGroupRef(candidatePaths)
        val bnGroupPath = xmlRefToResPath(bnGroupRef)
        val bnMainDefPath = xmlRefToResPath(bnMainDefRef)
        val bnTranslitGroupPath = xmlRefToResPath(bnTranslitGroupRef)
        decode(bnGroupPath, bnMainDefPath, bnTranslitGroupPath)

        val bnNonPrimeRef = parseXmlReadOnly(this[bnGroupPath, false]).documentElement.getAttribute("non_prime_def")
            .takeIf { it.startsWith("@xml/") }
            ?: failPatch("FAIL-CLOSED: Missing non_prime_def in $bnGroupPath")
        val bnTranslitGroupDoc = parseXmlReadOnly(this[bnTranslitGroupPath, false])
        val bnTranslitMainDefRef = findPrimeMergeDefRef(bnTranslitGroupDoc)
            ?: failPatch("FAIL-CLOSED: Missing prime <merge def=\"@xml/...\"> in $bnTranslitGroupPath")
        val bnTranslitNonPrimeRef = collectElementsByTag(bnTranslitGroupDoc.documentElement, "include")
            .firstOrNull { it.getAttribute("href").startsWith("@xml/") && it.getAttribute("href") != bnNonPrimeRef }
            ?.getAttribute("href")

        val bnNonPrimePath = xmlRefToResPath(bnNonPrimeRef)
        decode(bnNonPrimePath)
        val (phoneDigitRef, tabletDigitRef, phoneSymRef, tabletSymRef) = resolveNonPrimeKeyboardRefs(parseXmlReadOnly(this[bnNonPrimePath, false]))
        val phoneDigitPath = xmlRefToResPath(phoneDigitRef)
        val tabletDigitPath = xmlRefToResPath(tabletDigitRef)
        val phoneSymPath = xmlRefToResPath(phoneSymRef)
        val tabletSymPath = xmlRefToResPath(tabletSymRef)
        val bnTranslitMainDefPath = xmlRefToResPath(bnTranslitMainDefRef)
        decode(phoneDigitPath, tabletDigitPath, phoneSymPath, tabletSymPath, bnTranslitMainDefPath)

        // A. Localize LatinDigitsKeyboard (1234 keypad) without touching LatinNumberKeyboard (OTP/PIN/numeric).
        val digitGraphPaths = walkXmlGraph(listOf(phoneDigitPath, tabletDigitPath))
        val softkeyRefs = resolveDigitSoftkeyRefs(digitGraphPaths)
        this["res/xml/$BN_DIGITS_PAD_SOFTKEYS_XML_NAME.xml", false]
            .writeUtf8WithParents(buildBnDigitsPadSoftkeysXml(softkeyRefs.digitLayoutRef, softkeyRefs.wideZeroLayoutRef, softkeyRefs.labelLocationRef))
        document("res/values/ids.xml").use { ensureIdDeclarations(it, BN_PAD_DIGIT_ALL_ID_NAMES) }
        PublicXmlManager(this["res/values/public.xml"]).use { pub ->
            if (!pub.idExists("xml", BN_DIGITS_PAD_SOFTKEYS_XML_NAME)) pub.createPublicId("xml", BN_DIGITS_PAD_SOFTKEYS_XML_NAME)
            for (name in BN_PAD_DIGIT_ALL_ID_NAMES) if (!pub.idExists("id", name)) pub.createPublicId("id", name)
        }
        for (kbPath in listOf(phoneDigitPath, tabletDigitPath)) {
            document(kbPath).use { doc -> injectSoftkeysInclude(doc, "@xml/$BN_DIGITS_PAD_SOFTKEYS_XML_NAME") }
        }
        var digitKeymapUpdates = 0
        val asciiKeyIdSet = softkeyRefs.asciiDigitKeyIds.values.toHashSet()
        for (path in digitGraphPaths) {
            val file = this[path, false].takeIf { it.isFile } ?: continue
            val txt = file.readText(Charsets.UTF_8)
            if (asciiKeyIdSet.none { it in txt } && softkeyRefs.wideZeroKeyId !in txt) continue
            if ("<key_mapping" !in txt) continue
            var changed = 0
            document(path).use { doc -> changed = injectBnDigitsPadKeyMapping(doc, softkeyRefs.asciiDigitKeyIds, softkeyRefs.wideZeroKeyId) }
            if (changed > 0) digitKeymapUpdates++
        }
        if (digitKeymapUpdates < 5) {
            failPatch("FAIL-CLOSED: Expected at least 5 LatinDigitsKeyboard keymapping XMLs updated for Bengali digits, got $digitKeymapUpdates")
        }

        // B. Localize Number Row, Symbols Top Row, Top-Row Digit Hints, ?123 -> ?১২৩ switch keys, and bn-XU Taka ৳.
        val seeds = buildList {
            add(bnMainDefPath); add(phoneSymPath); add(tabletSymPath); add(bnTranslitMainDefPath)
            bnTranslitNonPrimeRef?.let { add(xmlRefToResPath(it)) }
        }.distinct()
        val symGraphPaths = walkXmlGraph(seeds)
        var numRowSymCount = 0
        var phoneSymTopRowCount = 0
        var digitHintCount = 0
        var currencyHintCount = 0
        var switchKeyCount = 0
        val currencyCandidatePaths = mutableListOf<String>()
        for (path in symGraphPaths) {
            val file = this[path, false].takeIf { it.isFile } ?: continue
            val txt = file.readText(Charsets.UTF_8)
            if ("ctg-BD" !in txt && "bn-BD" !in txt) continue
            document(path).use { doc ->
                val ps = appendLanguagesToMatchingElements(doc, setOf("bn-BD", "bn-IN", "ctg-BD", "as-IN"), listOf("bn-XU"), childTagRequired = "mapping")
                if (ps > 0) phoneSymTopRowCount++
                val nr = appendLanguagesToMatchingElements(doc, setOf("ctg-BD", "bpy-IN"), BN_LOCALIZED_DIGIT_LANGS, childTagRequired = "mapping")
                if (nr > 0) numRowSymCount++
                val dh = appendLanguagesToMatchingElements(doc, setOf("ctg-BD"), BN_LOCALIZED_DIGIT_LANGS, ancestorAttr = "show_secondary_digits" to "true", childTagRequired = "merge")
                if (dh > 0) digitHintCount++
                if ("enable_secondary_symbols" in txt && fixBengaliCurrencyHints(doc)) currencyHintCount++
                if ("ctg-BD" in txt && "bn-BD" in txt && "bn-IN" in txt) {
                    val sk = appendLanguagesToMatchingElements(doc, setOf("bn-BD", "bn-IN"), listOf("bn-XU"), childTagRequired = null)
                    if (sk > 0) switchKeyCount++
                }
            }
            if ("bengali_bangladesh" in txt && "bn-BD" in txt) currencyCandidatePaths.add(path)
        }
        var primaryCurrencyCount = 0
        var resolvedCurrencyIds: BnCurrencyIds? = null
        for (path in currencyCandidatePaths) {
            document(path).use { doc ->
                val ids = fixBengaliPrimaryCurrencyMappings(doc)
                if (ids != null) {
                    primaryCurrencyCount++
                    resolvedCurrencyIds = ids
                }
            }
        }
        val currencyIds = resolvedCurrencyIds
            ?: failPatch("FAIL-CLOSED: Expected primary Bengali currency XML (sXl.xml) with bn-BD Taka & Rupee mappings, got $primaryCurrencyCount")
        if (primaryCurrencyCount != 1) {
            failPatch("FAIL-CLOSED: Expected exactly 1 primary Bengali currency XML updated, got $primaryCurrencyCount")
        }
        var secondaryCurrencyCount = 0
        for (path in currencyCandidatePaths) {
            document(path).use { doc ->
                if (fixBengaliSecondaryCurrencyMappings(doc, currencyIds)) secondaryCurrencyCount++
            }
        }
        if (numRowSymCount < 2) failPatch("FAIL-CLOSED: Expected >=2 number-row/tablet-symbol XMLs updated (ctg-BD+bpy-IN), got $numRowSymCount")
        if (phoneSymTopRowCount < 1) failPatch("FAIL-CLOSED: Expected >=1 phone-symbol top-row XML updated (as-IN+bn-BD+bn-IN+ctg-BD), got $phoneSymTopRowCount")
        if (digitHintCount < 1) failPatch("FAIL-CLOSED: Expected >=1 show_secondary_digits hint XML updated, got $digitHintCount")
        if (currencyHintCount < 1) failPatch("FAIL-CLOSED: Missing Bengali long-press currency mapping")
        if (switchKeyCount < 2) failPatch("FAIL-CLOSED: Expected >=2 ?123->?১২৩ switch-key XMLs updated, got $switchKeyCount")
        if (secondaryCurrencyCount != 1) failPatch("FAIL-CLOSED: Expected exactly 1 secondary Bengali currency XML (SUB_CATEGORY_1) updated, got $secondaryCurrencyCount")
    }
}

private fun ResourcePatchContext.resolveBnImeRefs(candidates: List<String>): Pair<String, String> {
    val matches = candidates.mapNotNull { path ->
        val file = this[path, false].takeIf { it.isFile } ?: return@mapNotNull null
        val inc = parseXmlReadOnly(file).documentElement.childElements("ime")
            .firstOrNull { it.getAttribute("language") == "bn-BD" }
            ?.childElements("include")
            ?.firstOrNull { it.getAttribute("variant") == "bengali_bangladesh" } ?: return@mapNotNull null
        val href = inc.getAttribute("href"); val mainDef = inc.getAttribute("main_def")
        if (href.startsWith("@xml/") && mainDef.startsWith("@xml/")) href to mainDef else null
    }
    return matches.singleOrNull()
        ?: failPatch("FAIL-CLOSED: Expected unique bn-BD bengali_bangladesh IME among $candidates, got $matches")
}

private fun ResourcePatchContext.resolveBnXuGroupRef(candidates: List<String>): String {
    val matches = candidates.mapNotNull { path ->
        val file = this[path, false].takeIf { it.isFile } ?: return@mapNotNull null
        parseXmlReadOnly(file).documentElement.childElements("ime")
            .firstOrNull { it.getAttribute("language") == "bn-XU" }
            ?.childElements("include")
            ?.firstOrNull { it.getAttribute("href").startsWith("@xml/") }
            ?.getAttribute("href")
    }
    return matches.singleOrNull()
        ?: failPatch("FAIL-CLOSED: Expected unique bn-XU IME group ref among $candidates, got $matches")
}

private fun findPrimeMergeDefRef(groupDoc: Document): String? =
    collectElementsByTag(groupDoc.documentElement, "keyboard")
        .firstOrNull { it.getAttribute("type") == "prime" }
        ?.childElements("merge")
        ?.firstOrNull { it.getAttribute("def").startsWith("@xml/") }
        ?.getAttribute("def")

private data class NonPrimeRefs(val phoneDigit: String, val tabletDigit: String, val phoneSym: String, val tabletSym: String)

private fun resolveNonPrimeKeyboardRefs(doc: Document): NonPrimeRefs {
    val root = doc.documentElement
    val tabletBranch = root.childElements("if").firstOrNull { it.getAttribute("device") == "tablet" }
    val elseBranch = root.childElements("else").firstOrNull()
    fun Element?.kb(type: String) = this?.childElements("keyboard")?.firstOrNull { it.getAttribute("type") == type }?.getAttribute("def").orEmpty()
    val phoneDigit = elseBranch.kb("digit")
    val tabletDigit = tabletBranch.kb("digit")
    val phoneSym = elseBranch.kb("symbol")
    val tabletSym = tabletBranch.kb("symbol")
    if (listOf(phoneDigit, tabletDigit, phoneSym, tabletSym).any { !it.startsWith("@xml/") }) {
        failPatch("FAIL-CLOSED: Incomplete non_prime_def keyboard refs: digit=($phoneDigit, $tabletDigit), symbol=($phoneSym, $tabletSym)")
    }
    return NonPrimeRefs(phoneDigit, tabletDigit, phoneSym, tabletSym)
}

private fun ResourcePatchContext.walkXmlGraph(seedPaths: List<String>): List<String> {
    val decodable = listDecodableFiles("res/xml/").toHashSet()
    val visited = linkedSetOf<String>()
    val queue = ArrayDeque<String>()
    seedPaths.filter { visited.add(it) }.forEach(queue::addLast)
    while (queue.isNotEmpty()) {
        val batch = buildList { while (queue.isNotEmpty() && size < 64) add(queue.removeFirst()) }
        batch.filter { it in decodable }.takeIf { it.isNotEmpty() }?.let { decode(*it.toTypedArray()) }
        for (path in batch) {
            val file = this[path, false].takeIf { it.isFile } ?: continue
            val text = file.readText(Charsets.UTF_8)
            if ("@xml/" !in text) continue
            fun harvest(el: Element) {
                if (isPkSimulatorBranch(el)) return
                for (i in 0 until el.attributes.length) {
                    el.attributes.item(i).nodeValue?.takeIf { it.startsWith("@xml/") }
                        ?.let(::xmlRefToResPath)?.takeIf(visited::add)?.let(queue::addLast)
                }
                el.childElements().forEach(::harvest)
            }
            harvest(parseXmlReadOnly(file).documentElement)
        }
    }
    return visited.sorted()
}

private fun ResourcePatchContext.resolveDigitSoftkeyRefs(graphPaths: List<String>): BnDigitSoftkeyRefs {
    var digitLayoutRef = ""
    var labelLocationRef = ""
    val asciiIds = linkedMapOf<String, String>()
    var wideZeroKeyId = ""
    var wideZeroLayoutRef = ""

    for (path in graphPaths) {
        val file = this[path, false].takeIf { it.isFile } ?: continue
        val text = file.readText(Charsets.UTF_8)
        if ("KEYCODE_1" in text && asciiIds.isEmpty()) {
            val doc = parseXmlReadOnly(file)
            for (listEl in collectElementsByTag(doc.documentElement, "softkey_list")) {
                val keys = listEl.childElements("softkey")
                val hasKey1 = keys.any { it.getAttribute("param_data") == "1" && it.getAttribute("param_keycode") == "KEYCODE_1" }
                if (!hasKey1) continue
                val tmplId = listEl.getAttribute("template_id")
                val tmpl = collectElementsByTag(doc.documentElement, "softkey_template").firstOrNull { it.getAttribute("id") == tmplId } ?: continue
                digitLayoutRef = tmpl.getAttribute("layout")
                labelLocationRef = tmpl.childElements("label").firstOrNull()?.getAttribute("location").orEmpty()
                for (sk in keys) {
                    val d = sk.getAttribute("param_data")
                    val id = sk.getAttribute("id")
                    if (d.length == 1 && d[0] in '0'..'9' && id.startsWith("@id/")) asciiIds[d] = id
                }
                break
            }
        }
        if ("KEYCODE_0" in text && wideZeroKeyId.isEmpty()) {
            val doc = parseXmlReadOnly(file)
            for (sk in collectElementsByTag(doc.documentElement, "softkey")) {
                val hasZeroPress = sk.childElements("action").any {
                    it.getAttribute("type") == "PRESS" && it.getAttribute("data") == "0" && it.getAttribute("keycode") == "KEYCODE_0"
                }
                val id = sk.getAttribute("id")
                val layout = sk.getAttribute("layout")
                if (hasZeroPress && id.startsWith("@id/") && layout.startsWith("@layout/")) {
                    wideZeroKeyId = id
                    wideZeroLayoutRef = layout
                    break
                }
            }
        }
    }
    if (asciiIds.size != 10 || !digitLayoutRef.startsWith("@layout/") || !labelLocationRef.startsWith("@id/")) {
        failPatch("FAIL-CLOSED: Failed resolving ASCII digit softkeys (count=${asciiIds.size}, layout=$digitLayoutRef, labelLoc=$labelLocationRef)")
    }
    if (!wideZeroKeyId.startsWith("@id/") || !wideZeroLayoutRef.startsWith("@layout/")) {
        failPatch("FAIL-CLOSED: Failed resolving wide '0' softkey (id=$wideZeroKeyId, layout=$wideZeroLayoutRef)")
    }
    return BnDigitSoftkeyRefs(digitLayoutRef, wideZeroLayoutRef, labelLocationRef, asciiIds, wideZeroKeyId)
}

internal fun buildBnDigitsPadSoftkeysXml(digitLayoutRef: String, wideZeroLayoutRef: String, labelLocationRef: String): String = buildString {
    append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<framework>\n  <softkeys>\n")
    append("    <softkey_template id=\"@id/$BN_PAD_DIGIT_TMPL_ID_NAME\" layout=\"${escapeXmlAttr(digitLayoutRef)}\" multi_touch=\"false\">\n")
    append("      <action data=\"\$bn_data$\" intention=\"COMMIT\" keycode=\"PLAIN_TEXT\" type=\"PRESS\" />\n")
    append("      <action data=\"\$ascii_data$\" intention=\"COMMIT\" keycode=\"PLAIN_TEXT\" type=\"LONG_PRESS\" />\n")
    append("      <label location=\"${escapeXmlAttr(labelLocationRef)}\" value=\"\$bn_data$\" />\n")
    append("    </softkey_template>\n")
    append("    <softkey_list template_id=\"@id/$BN_PAD_DIGIT_TMPL_ID_NAME\">\n")
    for ((ascii, bn) in BN_DIGIT_MAP) {
        append("      <softkey id=\"@id/${bnPadDigitIdName(ascii)}\" bn_data=\"${escapeXmlAttr(bn)}\" ascii_data=\"$ascii\" />\n")
    }
    append("    </softkey_list>\n")
    append("    <softkey id=\"@id/$BN_PAD_DIGIT_0_WIDE_ID_NAME\" layout=\"${escapeXmlAttr(wideZeroLayoutRef)}\" multi_touch=\"false\">\n")
    append("      <action data=\"\u09E6\" intention=\"COMMIT\" keycode=\"PLAIN_TEXT\" type=\"PRESS\" />\n")
    append("      <action data=\"0\" intention=\"COMMIT\" keycode=\"PLAIN_TEXT\" type=\"LONG_PRESS\" />\n")
    append("      <label location=\"${escapeXmlAttr(labelLocationRef)}\" value=\"\u09E6\" />\n")
    append("    </softkey>\n")
    append("  </softkeys>\n</framework>\n")
}

internal fun injectSoftkeysInclude(doc: Document, softkeysHref: String): Boolean {
    val body = collectElementsByTag(doc.documentElement, "view").firstOrNull { it.getAttribute("type") == "body" }
        ?: failPatch("FAIL-CLOSED: Missing <view type=\"body\"> in digit keyboard XML")
    if (body.childElements("softkeys").any { it.getAttribute("href") == softkeysHref }) return false
    val el = doc.createElement("softkeys").apply { setAttribute("href", softkeysHref) }
    val lastSoftkeys = body.childElements("softkeys").lastOrNull()
    val next = lastSoftkeys?.nextSibling
    if (next != null) body.insertBefore(el, next) else body.appendChild(el)
    return true
}

internal fun injectBnDigitsPadKeyMapping(doc: Document, asciiDigitKeyIds: Map<String, String>, wideZeroKeyId: String): Int {
    val root = doc.documentElement
    if (root.childElements("if").any { it.getAttribute("language") == BN_LOCALIZED_DIGIT_LANG_EXPR }) return 0
    val keyIdToBnId = linkedMapOf<String, String>()
    for ((digit, keyId) in asciiDigitKeyIds) keyIdToBnId[keyId] = "@id/${bnPadDigitIdName(digit)}"
    keyIdToBnId[wideZeroKeyId] = "@id/$BN_PAD_DIGIT_0_WIDE_ID_NAME"
    val pairs = linkedSetOf<Pair<String, String>>()
    for (km in root.childElements("key_mapping")) {
        if (km.hasAttribute("state")) continue
        for (m in km.childElements("mapping")) {
            val bnId = keyIdToBnId[m.getAttribute("key_id")] ?: continue
            val viewId = m.getAttribute("view_id")
            if (viewId.isNotBlank()) pairs.add(bnId to viewId)
        }
    }
    if (pairs.isEmpty()) return 0
    val ifEl = doc.createElement("if").apply { setAttribute("language", BN_LOCALIZED_DIGIT_LANG_EXPR) }
    val kmEl = doc.createElement("key_mapping")
    for ((bnId, viewId) in pairs) {
        kmEl.appendChild(doc.createElement("mapping").apply {
            setAttribute("key_id", bnId)
            setAttribute("view_id", viewId)
        })
    }
    ifEl.appendChild(kmEl)
    root.appendChild(ifEl)
    return pairs.size
}

private fun hasAncestorWithAttr(el: Element, attr: String, expectedValue: String): Boolean {
    var cur = el.parentNode
    while (cur is Element) {
        if (cur.getAttribute(attr) == expectedValue) return true
        cur = cur.parentNode
    }
    return false
}

internal fun appendLanguagesToMatchingElements(
    doc: Document,
    requiredPresent: Set<String>,
    langsToAdd: List<String>,
    onlyWhenVariantEmpty: Boolean = true,
    ancestorAttr: Pair<String, String>? = null,
    childTagRequired: String? = null,
): Int {
    var updated = 0
    fun visit(el: Element) {
        if (el.tagName in setOf("if", "else_if", "cond")) {
            val langAttr = el.getAttribute("language")
            val variantOk = !onlyWhenVariantEmpty || el.getAttribute("variant").isEmpty()
            val ancOk = ancestorAttr == null || hasAncestorWithAttr(el, ancestorAttr.first, ancestorAttr.second)
            val childOk = childTagRequired == null || collectElementsByTag(el, childTagRequired).isNotEmpty()
            if (langAttr.isNotEmpty() && variantOk && ancOk && childOk) {
                val tokens = langAttr.split('|').map { it.trim() }.filter { it.isNotEmpty() }.toMutableList()
                val tokenSet = tokens.toSet()
                if (requiredPresent.all { it in tokenSet }) {
                    var added = false
                    for (lang in langsToAdd) {
                        if (lang !in tokens) { tokens.add(lang); added = true }
                    }
                    if (added) {
                        el.setAttribute("language", tokens.joinToString("|"))
                        updated++
                    }
                }
            }
        }
        el.childElements().forEach(::visit)
    }
    visit(doc.documentElement)
    return updated
}

// Letter-key hints have separate long-press softkeys, not the two Symbols pages' press IDs.
internal fun fixBengaliCurrencyHints(doc: Document): Boolean {
    val chain = doc.documentElement.childElements("if").singleOrNull { it.getAttribute("enable_secondary_symbols") == "true" }
        ?: return false
    val branches = chain.childElements("else_if")
    fun Element.languages() = getAttribute("language").split('|').map { it.trim() }
    fun Element.hint() = childElements("merge_key_mapping").singleOrNull()?.childElements("merge")?.singleOrNull()
    val taka = branches.singleOrNull { "ctg-BD" in it.languages() && "ccp-BD" in it.languages() }?.hint() ?: return false
    val latin = branches.singleOrNull { "bn-Latn" in it.languages() && "en-IN" in it.languages() } ?: return false
    val qwerty = branches.singleOrNull { it.getAttribute("variant") == "qwerty" && "bn-BD" in it.languages() && "bn-IN" in it.languages() } ?: return false
    val rupeeId = latin.hint()?.getAttribute("key_id") ?: return false
    val takaId = taka.getAttribute("key_id")
    if (takaId.isBlank() || rupeeId.isBlank() || takaId == rupeeId || qwerty.hint()?.getAttribute("key_id") != rupeeId) return false
    if (listOf(latin, qwerty).any { it.hint()?.getAttribute("view_id") != taka.getAttribute("view_id") }) return false

    // Split the shared branches so native Bangla and non-Bengali layouts keep their own hints.
    fun split(branch: Element, vararg languages: String) {
        val bengali = branch.cloneNode(true) as Element
        bengali.setAttribute("language", languages.joinToString("|"))
        bengali.hint()!!.setAttribute("key_id", takaId)
        chain.insertBefore(bengali, branch)
        val remaining = branch.languages().filterNot { it in languages }
        if (remaining.isEmpty()) chain.removeChild(branch) else branch.setAttribute("language", remaining.joinToString("|"))
    }
    split(latin, "bn-Latn", "bn-XU")
    split(qwerty, "bn-BD", "bn-IN")
    return true
}

internal data class BnCurrencyIds(val takaKeyId: String, val rupeeKeyId: String)

private val BENGALI_PRIMARY_TAKA_LANGS = listOf("bn-IN", "bn-Latn", "bn-XU")
private val BENGALI_PRIMARY_TAKA_LANG_EXPR = BENGALI_PRIMARY_TAKA_LANGS.joinToString("|")

/**
 * Ensures all Bengali keyboards (bn-BD bengali_bangladesh/akkhor/handwriting/qwerty, bn-IN, bn-Latn, bn-XU)
 * show Taka (৳) on the primary Symbols currency key (C03) instead of Indian Rupee (₹), while leaving
 * non-Bengali locales (such as en-IN and hi) untouched.
 */
internal fun fixBengaliPrimaryCurrencyMappings(doc: Document): BnCurrencyIds? {
    val root = doc.documentElement
    val topConds = root.childElements().filter { it.tagName in setOf("if", "else_if") }
    val bnBdMain = topConds.firstOrNull { el ->
        el.getAttribute("language") == "bn-BD"
            && el.getAttribute("variant").split('|').any { it.trim() == "bengali_bangladesh" }
            && el.childElements("key_mapping").any { !it.hasAttribute("state") }
    } ?: return null
    val mainMapping = collectElementsByTag(bnBdMain, "mapping").singleOrNull() ?: return null
    val takaKeyId = mainMapping.getAttribute("key_id")
    val viewId = mainMapping.getAttribute("view_id")
    if (takaKeyId.isBlank() || viewId.isBlank()) return null

    val bnBdQwerty = topConds.firstOrNull { el ->
        el.getAttribute("language") == "bn-BD" && el.getAttribute("variant") == "qwerty"
    } ?: return null
    val qwertyMapping = collectElementsByTag(bnBdQwerty, "mapping").singleOrNull() ?: return null
    val rupeeKeyId = qwertyMapping.getAttribute("key_id")
    if (rupeeKeyId.isBlank() || rupeeKeyId == takaKeyId) return null

    // Replace bn-BD qwerty ₹ -> ৳.
    qwertyMapping.setAttribute("key_id", takaKeyId)

    // Remove any legacy trailing <if language="bn-XU"> outside the if/else_if chain.
    root.childElements("if").filter { it.getAttribute("language") == "bn-XU" }.forEach { root.removeChild(it) }

    // Strip bn-IN / bn-Latn / bn-XU out of any ₹ branch so non-Bengali locales (e.g. en-IN, hi) keep ₹.
    val stripSet = BENGALI_PRIMARY_TAKA_LANGS.toSet()
    for (el in root.childElements().filter { it.tagName in setOf("if", "else_if") }) {
        if (el === bnBdMain || el === bnBdQwerty) continue
        if (el.getAttribute("variant").isNotEmpty()) continue
        val m = collectElementsByTag(el, "mapping").singleOrNull() ?: continue
        if (m.getAttribute("key_id") != rupeeKeyId || m.getAttribute("view_id") != viewId) continue
        val tokens = el.getAttribute("language").split('|').map { it.trim() }.filter { it.isNotEmpty() }
        if (tokens.any { it in stripSet }) {
            val remaining = tokens.filterNot { it in stripSet }
            if (remaining.isEmpty()) root.removeChild(el)
            else el.setAttribute("language", remaining.joinToString("|"))
        }
    }

    // Insert <else_if language="bn-IN|bn-Latn|bn-XU"> right after bn-BD qwerty (inside the chain).
    val alreadyHasChainEntry = root.childElements("else_if").any { it.getAttribute("language") == BENGALI_PRIMARY_TAKA_LANG_EXPR }
    if (!alreadyHasChainEntry) {
        val elseIfEl = doc.createElement("else_if").apply { setAttribute("language", BENGALI_PRIMARY_TAKA_LANG_EXPR) }
        val kmEl = doc.createElement("key_mapping")
        kmEl.appendChild(doc.createElement("mapping").apply {
            setAttribute("key_id", takaKeyId)
            setAttribute("view_id", viewId)
        })
        elseIfEl.appendChild(kmEl)
        val next = bnBdQwerty.nextSibling
        if (next != null) root.insertBefore(elseIfEl, next) else root.appendChild(elseIfEl)
    }
    return BnCurrencyIds(takaKeyId, rupeeKeyId)
}

/**
 * Ensures the secondary symbols page (SUB_CATEGORY_1, "=\<") shows $ and ৳ (never ₹) across
 * bn-BD (all variants), bn-IN, bn-Latn, and bn-XU.
 */
internal fun fixBengaliSecondaryCurrencyMappings(doc: Document, ids: BnCurrencyIds): Boolean {
    val root = doc.documentElement
    val topConds = root.childElements().filter { it.tagName in setOf("if", "else_if") }
    val bnBdMain = topConds.firstOrNull { el ->
        el.getAttribute("language") == "bn-BD"
            && el.getAttribute("variant").split('|').any { it.trim() == "bengali_bangladesh" }
            && el.childElements("key_mapping").any { it.getAttribute("state") == "SUB_CATEGORY_1" }
    } ?: return false
    var changed = false
    for (el in topConds) {
        val langs = el.getAttribute("language").split('|').map { it.trim() }.toSet()
        if ("bn-BD" !in langs && "bn-IN" !in langs && "bn-Latn" !in langs && "bn-XU" !in langs) continue
        for (km in el.childElements("key_mapping")) {
            if (km.getAttribute("state") != "SUB_CATEGORY_1") continue
            for (m in km.childElements("mapping")) {
                if (m.getAttribute("key_id") == ids.rupeeKeyId) {
                    m.setAttribute("key_id", ids.takaKeyId)
                    changed = true
                }
            }
        }
    }
    if (root.childElements("if").none { it.getAttribute("language") == "bn-XU" }) {
        val srcKm = bnBdMain.childElements("key_mapping").first { it.getAttribute("state") == "SUB_CATEGORY_1" }
        val ifEl = doc.createElement("if").apply { setAttribute("language", "bn-XU") }
        val kmClone = srcKm.cloneNode(true)
        ifEl.appendChild(kmClone)
        root.appendChild(ifEl)
        changed = true
    }
    return changed
}
