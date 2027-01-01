/*
 * Rambler Bangla - Optional Bangla (Bangladesh) Akkhor keyboard layout patch for Gboard.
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
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import java.io.File
import java.io.StringWriter
import java.util.concurrent.atomic.AtomicReference
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.transform.OutputKeys
import javax.xml.transform.TransformerFactory
import javax.xml.transform.dom.DOMSource
import javax.xml.transform.stream.StreamResult
import org.w3c.dom.Document
import org.w3c.dom.Element

internal const val AKKHOR_VARIANT_NAME = "bengali_akkhor"
internal const val AKKHOR_LABEL_KEY = "rambler_layout_akkhor"
internal const val AKKHOR_SOFTKEYS_XML_NAME = "rambler_softkeys_bn_akkhor"
internal const val AKKHOR_KEYMAPPING_XML_NAME = "rambler_keymapping_bn_akkhor"
internal const val AKKHOR_KEYBOARD_XML_NAME = "rambler_keyboard_bn_akkhor"
internal const val AKKHOR_BODY_TAG = "rambler_akkhor_body"
internal const val AKKHOR_BODY_MARKER_ID_NAME = "rambler_bangla_body_marker"
internal const val AKKHOR_DEFAULT_ZWNJ_VIEW_ID = 0x7F0B0006
internal const val AKKHOR_BODY_TABLET_LAYOUT_NAME = "rambler_akkhor_body_tablet"
internal const val AKKHOR_BODY_SPLIT_DUP_LAYOUT_NAME = "rambler_akkhor_body_split_dup"
internal const val AKKHOR_BODY_SPLIT_NORMAL_LAYOUT_NAME = "rambler_akkhor_body_split_normal"
internal const val AKKHOR_BODY_PHONE_LAYOUT_NAME = "rambler_akkhor_body_phone"
private const val AKKHOR_MIN_HELPER_XMLS = 5
private const val XML_RES_TYPE_HIGH16 = 0x7f17

internal data class AkkhorKeySpec(
    val page: Int, val viewId: String, val dupViewId: String?, val softkeyIdName: String,
    val pressData: String, val pressIntent: String? = null,
)
private val AKKHOR_DUP_VIEWS = mapOf("D06" to "D06_dup", "C06" to "C06_dup", "B05" to "B05_dup")
private fun akkhorRow(page: Int, row: Char, vararg chars: String): List<AkkhorKeySpec> = chars.mapIndexed { i, ch ->
    val vid = "$row${(i + 1).toString().padStart(2, '0')}"
    AkkhorKeySpec(page, vid, AKKHOR_DUP_VIEWS[vid], "rambler_akkhor_p${page}_${vid.lowercase()}", ch, if (page == 2 && vid == "B01") "COMMIT" else null)
}

/** 62 NFC-normalized Akkhor layout keys (31 Page 1 + 31 Page 2, 11-11-9 rows). */
internal val AKKHOR_KEYS: List<AkkhorKeySpec> =
    akkhorRow(1, 'D', "\u09A7", "\u09A5", "\u09C7", "\u09B0", "\u09A4", "\u09AF\u09BC", "\u09C1", "\u09BF", "\u09CB", "\u09AA", "\u0986") +
        akkhorRow(1, 'C', "\u09BE", "\u09B8", "\u09A6", "\u09C3", "\u0997", "\u09CD", "\u099C", "\u0995", "\u09B2", "\u0987", "\u0989") +
        akkhorRow(1, 'B', "\u09AF", "\u09B7", "\u099A", "\u09AD", "\u09AC", "\u09A8", "\u09AE", "\u098F", "\u0993") +
        akkhorRow(2, 'D', "\u09A2", "\u09A0", "\u09C8", "\u09A1\u09BC", "\u099F", "\u099E", "\u09C2", "\u09C0", "\u09CC", "\u09AB", "\u098B") +
        akkhorRow(2, 'C', "\u0985", "\u09B6", "\u09A1", "\u09A2\u09BC", "\u0998", "\u09B9", "\u099D", "\u0996", "\u09CE", "\u0988", "\u098A") +
        akkhorRow(2, 'B', "\u0964", "\u0999", "\u099B", "\u0983", "\u0981", "\u09A3", "\u0982", "\u0990", "\u0994")

internal data class AkkhorDexAnchors(val bnBdXmlIds: Set<Int>, val ruRuXmlIds: Set<Int>)
internal data class AkkhorRuLayoutRefs(val tabletLayoutRef: String, val splitDupLayoutRef: String, val splitNormalLayoutRef: String, val phoneLayoutRef: String, val numberRowRef: String)
private val resolvedAkkhorDexAnchors = AtomicReference<AkkhorDexAnchors?>(null)

internal fun resolveAkkhorDexAnchors(context: BytecodePatchContext): AkkhorDexAnchors {
    val provider = RamblerDynamicResolver.dexIndex(context).classesWithAllStrings("bn-BD", "bengali_bangladesh", "ru-RU", "russian")
        .firstNotNullOfOrNull { cls -> cls.methods.firstOrNull { !it.isStatic && it.containsAllStrings("bn-BD", "bengali_bangladesh", "ru-RU", "russian") } }
        ?: failPatch("FAIL-CLOSED: Could not find Gboard IME map method with bn-BD/ru-RU anchors")
    val bnBdXmlIds = resolveLanguageXmlIds(context, provider, "bn-BD", "bengali_bangladesh")
    val ruRuXmlIds = resolveLanguageXmlIds(context, provider, "ru-RU", "russian")
    if (bnBdXmlIds.isEmpty() || ruRuXmlIds.isEmpty()) failPatch("FAIL-CLOSED: Resolved empty XML anchors (bn-BD=$bnBdXmlIds, ru-RU=$ruRuXmlIds)")
    return AkkhorDexAnchors(bnBdXmlIds, ruRuXmlIds)
}

internal fun resolveLanguageXmlIds(context: BytecodePatchContext, provider: Method, languageTag: String, expectedVariant: String): Set<Int> {
    val insns = provider.insns
    val langIdx = insns.indices.firstOrNull { idx -> insns[idx].stringRefOrNull == languageTag && ((idx + 1) until minOf(insns.size, idx + 5)).any { insns[it].stringRefOrNull == expectedVariant } }
        ?: failPatch("FAIL-CLOSED: Language anchor '$languageTag'/'$expectedVariant' missing in ${provider.definingClass}->${provider.name}")
    val (helperClassType, caseId) = findNearestSupplierCtor(insns, langIdx) ?: failPatch("FAIL-CLOSED: Could not locate IME supplier constructor around '$languageTag'")
    return resolveSwitchCaseXmlIds(context.classDefBy(helperClassType), caseId)
}

private fun findNearestSupplierCtor(insns: List<Instruction>, langIdx: Int): Pair<String, Int>? {
    for (idx in ((langIdx - 1) downTo maxOf(0, langIdx - 12)) + ((langIdx + 1) until minOf(insns.size, langIdx + 12))) {
        val insn = insns[idx]; if (!insn.isInvokeDirect()) continue
        val ref = insn.methodRefIf(name = "<init>")?.takeIf { it.definingClass != TYPE_OBJECT } ?: continue
        val intArgPos = ref.parameterTypes.indexOfLast { it.toString() == "I" }.takeIf { it >= 0 } ?: continue
        val caseReg = insn.invokeArgRegister(1 + intArgPos) ?: continue
        val caseId = ((idx - 1) downTo maxOf(0, idx - 80)).firstOrNull { insns[it].writesRegister(caseReg) }?.let { insns[it].literalIntValue() } ?: continue
        return ref.definingClass to caseId
    }
    return null
}

private fun resolveSwitchCaseXmlIds(helperClass: ClassDef, caseId: Int): Set<Int> {
    val targetMethod = helperClass.methods.firstOrNull { m -> m.name != "<init>" && m.hasInstruction { it.opcode == Opcode.PACKED_SWITCH || it.opcode == Opcode.SPARSE_SWITCH } }
        ?: return buildSet { for (m in helperClass.methods) if (m.name != "<init>") m.implementation?.instructions?.forEach { insn -> insn.literalIntValue()?.takeIf { (it ushr 16) == XML_RES_TYPE_HIGH16 }?.let(::add) } }
    val insns = targetMethod.insns; val codeAddrs = insns.buildCodeAddresses()
    val switchIdx = insns.indexOfFirst { it.opcode == Opcode.PACKED_SWITCH || it.opcode == Opcode.SPARSE_SWITCH }
    val payloadIdx = insns.resolveBranchTargetIndex(codeAddrs, switchIdx) ?: failPatch("FAIL-CLOSED: Missing switch payload in ${helperClass.type}->${targetMethod.name}")
    val payload = insns[payloadIdx] as? SwitchPayload ?: failPatch("FAIL-CLOSED: Expected SwitchPayload at @$payloadIdx in ${helperClass.type}->${targetMethod.name}")
    val matchedEl = payload.switchElements.firstOrNull { it.key == caseId }
    val startIdx = if (matchedEl != null) {
        val targetAddr = codeAddrs[switchIdx] + matchedEl.offset
        codeAddrs.binarySearch(targetAddr).takeIf { it >= 0 } ?: failPatch("FAIL-CLOSED: Unmapped switch target addr=$targetAddr for case=$caseId in ${helperClass.type}")
    } else switchIdx + 1
    val result = linkedSetOf<Int>(); val visited = HashSet<Int>(); var idx = startIdx
    while (idx in insns.indices && visited.add(idx)) {
        val insn = insns[idx]
        when {
            insn.opcode in setOf(Opcode.RETURN_VOID, Opcode.RETURN, Opcode.RETURN_WIDE, Opcode.RETURN_OBJECT, Opcode.THROW) -> break
            insn.isGoto() -> idx = insns.resolveBranchTargetIndex(codeAddrs, idx) ?: break
            else -> { insn.literalIntValue()?.takeIf { (it ushr 16) == XML_RES_TYPE_HIGH16 }?.let(result::add); idx++ }
        }
    }
    return result
}

internal val ramblerBanglaAkkhorLayoutBytecodePatch = bytecodePatch(
    description = "Resolve Gboard bn-BD and ru-RU keyboard XML resource anchors for Bangla Akkhor and hook Bangla ZWNJ/ZWJ visibility toggle.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    execute {
        resolvedAkkhorDexAnchors.set(resolveAkkhorDexAnchors(this))
        installBanglaZwnjLayoutHook(this)
    }
}

internal fun installBanglaZwnjLayoutHook(context: BytecodePatchContext) {
    val dex = RamblerDynamicResolver.dexIndex(context)
    val keyboardCls = dex.byType[TYPE_SOFT_KEYBOARD_VIEW]
        ?.let(context::mutableClassDefBy)
        ?: failPatch("FAIL-CLOSED: Could not find $TYPE_SOFT_KEYBOARD_VIEW for Bangla ZWNJ/ZWJ toggle")
    val onLayout = keyboardCls.singleMethodOrFail("onLayout(ZIIII)V") { it.matchesSig("onLayout", listOf("Z", "I", "I", "I", "I"), "V") }
        .also { it.requireImpl("FAIL-CLOSED: ${keyboardCls.type}->onLayout(ZIIII)V") }
    onLayout.addEntryHookIfMissing(
        AKKHOR_LAYOUT_RUNTIME_TYPE, "beforeKeyboardLayout",
        "invoke-static/range {p0 .. p0}, $AKKHOR_LAYOUT_RUNTIME_TYPE->beforeKeyboardLayout(Landroid/view/View;)V",
        minRegs = 6, label = "SoftKeyboardView.onLayout Bangla ZWNJ toggle",
    )
    val rowCls = dex.byType[TYPE_EXPANDED_CHILD_LINEAR_LAYOUT]
        ?.let(context::mutableClassDefBy)
        ?: failPatch("FAIL-CLOSED: Could not find $TYPE_EXPANDED_CHILD_LINEAR_LAYOUT for Bangla ZWNJ/ZWJ toggle")
    val onMeasure = rowCls.singleMethodOrFail("onMeasure(II)V") { it.matchesSig("onMeasure", listOf("I", "I"), "V") }
        .also { it.requireImpl("FAIL-CLOSED: ${rowCls.type}->onMeasure(II)V") }
    onMeasure.addEntryHookIfMissing(
        AKKHOR_LAYOUT_RUNTIME_TYPE, "beforeBottomRowMeasure",
        "invoke-static/range {p0 .. p0}, $AKKHOR_LAYOUT_RUNTIME_TYPE->beforeBottomRowMeasure(Landroid/view/View;)V",
        minRegs = 3, label = "ExpandedChildLinearLayout.onMeasure Bangla ZWNJ toggle",
    )
}

internal val ramblerBanglaAkkhorLayoutResourcePatch = resourcePatch(
    description = "Inject optional Bangla (Bangladesh) Akkhor layout resources and IME metadata.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(ramblerBanglaAkkhorLayoutBytecodePatch, ramblerSharedSettingsResourcePatch)
    execute {
        if (RamblerResourceStateStore.markSelected(this, RamblerFeature.BANGLA_AKKHOR_LAYOUT)) document("AndroidManifest.xml").use(::registerSettingsActivity)
        val anchors = resolvedAkkhorDexAnchors.getAndSet(null) ?: failPatch("FAIL-CLOSED: Akkhor DEX anchors were not resolved")
        val hasBnStrings = listDecodableFiles("res/values-bn/").any { it == "res/values-bn/strings.xml" }
        decode(*buildList { addAll(listOf("res/values/public.xml", "res/values/ids.xml", "res/values/strings.xml")); if (hasBnStrings) add("res/values-bn/strings.xml") }.toTypedArray())

        val idToXmlName = parsePublicXmlTypeEntries(this["res/values/public.xml", false], "xml")
        val bnCandidatePaths = anchors.bnBdXmlIds.mapNotNull { idToXmlName[it]?.let { n -> "res/xml/$n.xml" } }
        val ruCandidatePaths = anchors.ruRuXmlIds.mapNotNull { idToXmlName[it]?.let { n -> "res/xml/$n.xml" } }
        val allCandidates = (bnCandidatePaths + ruCandidatePaths).distinct().ifEmpty { failPatch("FAIL-CLOSED: No XML resource paths matched DEX anchors bn=$anchors") }
        decode(*allCandidates.toTypedArray())

        val (bnBdImePath, bnGroupRef, bnStockMainDefRef) = resolveBnBdImeDetails(bnCandidatePaths)
        val ruMainDefRef = resolveRuMainDefRef(ruCandidatePaths)
        val bnGroupPath = xmlRefToResPath(bnGroupRef); val bnStockMainDefPath = xmlRefToResPath(bnStockMainDefRef); val ruMainDefPath = xmlRefToResPath(ruMainDefRef)
        decode(bnGroupPath, bnStockMainDefPath, ruMainDefPath)

        val (basePrimeRef, bnSoftkeysRef, bottomPunctRef) = resolveBnMainDefRefs(bnStockMainDefPath)
        val ruLayoutRefs = parseRuLayoutRefs(parseXmlReadOnly(this[ruMainDefPath, false]))
        val taggedRuLayoutRefs = writeTaggedAkkhorBodyLayouts(ruLayoutRefs)
        val stockBanglaBodyLayoutNames = writeTaggedStockBanglaBodyLayouts(bnStockMainDefPath)
        val bnSoftkeysPath = xmlRefToResPath(bnSoftkeysRef); decode(bnSoftkeysPath)
        val softkeyTemplatesRef = parseXmlReadOnly(this[bnSoftkeysPath, false]).documentElement.childElements("include").firstOrNull { it.getAttribute("href").startsWith("@xml/") }?.getAttribute("href")
            ?: failPatch("FAIL-CLOSED: Missing <include href=\"@xml/...\"> in $bnSoftkeysPath")
        val softkeyTemplatesPath = xmlRefToResPath(softkeyTemplatesRef); decode(softkeyTemplatesPath)
        val simpleTemplateIdRef = findSimpleAlphabetTemplateIdRef(parseXmlReadOnly(this[softkeyTemplatesPath, false]))
            ?: failPatch("FAIL-CLOSED: Could not find simple \$press_data\$ <softkey_template> in $softkeyTemplatesPath")

        val extraGroupElseRefs = extractNonPkKeyboardGroupRefs(parseXmlReadOnly(this[bnGroupPath, false]))
        val helperXmlPaths = findConditionalHelperXmls((listOf(basePrimeRef, bottomPunctRef) + extraGroupElseRefs).map(::xmlRefToResPath).distinct(), bnBdImePath)
        if (helperXmlPaths.size < AKKHOR_MIN_HELPER_XMLS) failPatch("FAIL-CLOSED: Expected at least $AKKHOR_MIN_HELPER_XMLS bengali_bangladesh helper XMLs, found ${helperXmlPaths.size}: $helperXmlPaths")
        helperXmlPaths.forEach { path -> document(path).use(::appendAkkhorVariantToConditionalXml) }

        this["res/xml/$AKKHOR_SOFTKEYS_XML_NAME.xml", false].writeUtf8WithParents(buildAkkhorSoftkeysXml(softkeyTemplatesRef, simpleTemplateIdRef, AKKHOR_KEYS))
        this["res/xml/$AKKHOR_KEYMAPPING_XML_NAME.xml", false].writeUtf8WithParents(buildAkkhorKeymappingXml(AKKHOR_KEYS))
        this["res/xml/$AKKHOR_KEYBOARD_XML_NAME.xml", false].writeUtf8WithParents(buildAkkhorKeyboardXml(basePrimeRef, bottomPunctRef, taggedRuLayoutRefs))

        val idNameToId = parsePublicXmlTypeEntries(this["res/values/public.xml", false], "id").entries.associate { (k, v) -> v to k }
        val zwnjViewRef = helperXmlPaths.firstNotNullOfOrNull { findBnZwnjViewIdRef(parseXmlReadOnly(this[it, false])) }
        if (zwnjViewRef != null) {
            val zwnjIdName = zwnjViewRef.removePrefix("@id/")
            val resolvedId = idNameToId[zwnjIdName]
            if (resolvedId != null && resolvedId != AKKHOR_DEFAULT_ZWNJ_VIEW_ID) {
                failPatch("FAIL-CLOSED: Expected bn ZWNJ/ZWJ view_id 0x${AKKHOR_DEFAULT_ZWNJ_VIEW_ID.toString(16)}, found $zwnjViewRef (0x${resolvedId.toString(16)})")
            }
        }

        document("res/values/strings.xml").use { ensureString(it, AKKHOR_LABEL_KEY, "Akkhor") }
        if (hasBnStrings && this["res/values-bn/strings.xml", false].isFile) document("res/values-bn/strings.xml").use { ensureString(it, AKKHOR_LABEL_KEY, "\u0985\u0995\u09CD\u09B7\u09B0") }
        document("res/values/ids.xml").use { ensureIdDeclarations(it, AKKHOR_KEYS.map { k -> k.softkeyIdName } + AKKHOR_BODY_MARKER_ID_NAME) }
        PublicXmlManager(this["res/values/public.xml"]).use { publicIds ->
            fun ensurePublic(type: String, name: String) { if (!publicIds.idExists(type, name)) publicIds.createPublicId(type, name) }
            ensurePublic("string", AKKHOR_LABEL_KEY)
            listOf(AKKHOR_SOFTKEYS_XML_NAME, AKKHOR_KEYMAPPING_XML_NAME, AKKHOR_KEYBOARD_XML_NAME).forEach { ensurePublic("xml", it) }
            listOf(AKKHOR_BODY_TABLET_LAYOUT_NAME, AKKHOR_BODY_SPLIT_DUP_LAYOUT_NAME, AKKHOR_BODY_SPLIT_NORMAL_LAYOUT_NAME, AKKHOR_BODY_PHONE_LAYOUT_NAME).forEach { ensurePublic("layout", it) }
            stockBanglaBodyLayoutNames.forEach { ensurePublic("layout", it) }
            (AKKHOR_KEYS.map { it.softkeyIdName } + AKKHOR_BODY_MARKER_ID_NAME).forEach { ensurePublic("id", it) }
        }
        document(bnBdImePath).use { injectAkkhorVariantIntoImeDocument(it, bnGroupRef) }
    }
}

@Suppress("unused")
val ramblerBanglaAkkhorLayoutPatch = ramblerFeaturePatch(
    name = "Rambler Bangla Akkhor Keyboard Layout",
    description = "Adds the optional Akkhor Bengali keyboard layout (11-11-9 two-page Shift layout) under Bangla (Bangladesh) in Gboard's language settings. Stays unchecked/off by default so existing Bangla (Bangladesh) users keep their stock layout until they explicitly enable Akkhor. Hides the stock Bangla ZWNJ/ZWJ key (◀┆▶) by default on stock Bangla (Bangladesh) and Akkhor layouts; an optional toggle under Patches → Layout & Toolbar → Keyboard Layouts restores it. Verified on Gboard 18.5.4 (current GboardWu target); newer versions are best-effort and unverified.",
    feature = RamblerFeature.BANGLA_AKKHOR_LAYOUT,
    ramblerBanglaAkkhorLayoutBytecodePatch,
    ramblerBanglaAkkhorLayoutResourcePatch,
)

internal fun File.writeUtf8WithParents(text: String) {
    parentFile?.let { check(it.isDirectory || it.mkdirs()) { "Cannot create parent directory for $this" } }; writeText(text, Charsets.UTF_8)
}

internal fun layoutRefToResPath(ref: String): String { require(ref.startsWith("@layout/")) { "Expected @layout/ reference, got $ref" }; return "res/layout/${ref.removePrefix("@layout/")}.xml" }

internal fun tagAkkhorBodyLayout(doc: Document) {
    val root = doc.documentElement
    if (root.getAttribute("xmlns:android").isNullOrEmpty()) root.setAttribute("xmlns:android", ANDROID_NS)
    // Do not set android:tag here: SoftKeyboardView's style sets `.keyboard-body-area`,
    // which Gboard's styled inflater uses to apply the active theme's keyboard background.
    // An explicit tag would override that style tag and fall back to the default teal background.
    root.setAttributeNS(ANDROID_NS, "android:id", "@id/$AKKHOR_BODY_MARKER_ID_NAME")
}

internal fun findBnZwnjViewIdRef(doc: Document): String? {
    fun visit(el: Element): String? {
        if (el.tagName in setOf("if", "else_if", "cond") && el.getAttribute("language") == "bn" && "bengali_bangladesh" in el.getAttribute("variant").split('|')) {
            val mapping = collectElementsByTag(el, "mapping").singleOrNull()
            val viewId = mapping?.getAttribute("view_id")?.takeIf { it.startsWith("@id/") }
            if (viewId != null) return viewId
        }
        for (child in el.childElements()) visit(child)?.let { return it }
        return null
    }
    return visit(doc.documentElement)
}

private fun ResourcePatchContext.writeTaggedAkkhorBodyLayouts(ruRefs: AkkhorRuLayoutRefs): AkkhorRuLayoutRefs {
    val srcPaths = listOf(ruRefs.tabletLayoutRef, ruRefs.splitDupLayoutRef, ruRefs.splitNormalLayoutRef, ruRefs.phoneLayoutRef).map(::layoutRefToResPath).distinct()
    decode(*srcPaths.toTypedArray())
    fun cloneTagged(srcRef: String, dstName: String): String {
        val doc = parseXmlReadOnly(this[layoutRefToResPath(srcRef), false])
        tagAkkhorBodyLayout(doc)
        this["res/layout/$dstName.xml", false].writeUtf8WithParents(documentToXmlString(doc))
        return "@layout/$dstName"
    }
    return ruRefs.copy(
        tabletLayoutRef = cloneTagged(ruRefs.tabletLayoutRef, AKKHOR_BODY_TABLET_LAYOUT_NAME),
        splitDupLayoutRef = cloneTagged(ruRefs.splitDupLayoutRef, AKKHOR_BODY_SPLIT_DUP_LAYOUT_NAME),
        splitNormalLayoutRef = cloneTagged(ruRefs.splitNormalLayoutRef, AKKHOR_BODY_SPLIT_NORMAL_LAYOUT_NAME),
        phoneLayoutRef = cloneTagged(ruRefs.phoneLayoutRef, AKKHOR_BODY_PHONE_LAYOUT_NAME),
    )
}

private fun ResourcePatchContext.writeTaggedStockBanglaBodyLayouts(bnMainDefPath: String): List<String> {
    val mainDoc = parseXmlReadOnly(this[bnMainDefPath, false])
    val layoutRefs = collectElementsByTag(mainDoc.documentElement, "view")
        .filter { it.getAttribute("type") == "body" && it.getAttribute("layout").startsWith("@layout/") }
        .map { it.getAttribute("layout") }
        .distinct()
    if (layoutRefs.isEmpty()) failPatch("FAIL-CLOSED: Missing stock Bangla body <view layout=...> in $bnMainDefPath")
    decode(*layoutRefs.map(::layoutRefToResPath).toTypedArray())
    val mapping = layoutRefs.mapIndexed { index, ref -> ref to "rambler_bangla_body_$index" }.toMap()
    for ((srcRef, dstName) in mapping) {
        val doc = parseXmlReadOnly(this[layoutRefToResPath(srcRef), false])
        tagAkkhorBodyLayout(doc)
        this["res/layout/$dstName.xml", false].writeUtf8WithParents(documentToXmlString(doc))
    }
    document(bnMainDefPath).use { doc ->
        collectElementsByTag(doc.documentElement, "view").forEach { view ->
            val ref = view.getAttribute("layout")
            mapping[ref]?.let { view.setAttribute("layout", "@layout/$it") }
        }
    }
    return mapping.values.toList()
}
internal fun xmlRefToResPath(ref: String): String { require(ref.startsWith("@xml/")) { "Expected @xml/ reference, got $ref" }; return "res/xml/${ref.removePrefix("@xml/")}.xml" }
internal fun parseXmlReadOnly(xmlFile: File): Document { check(xmlFile.isFile) { "FAIL-CLOSED: Missing decoded $xmlFile" }; return DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xmlFile) }

internal fun parsePublicXmlTypeEntries(publicFile: File, targetType: String): Map<Int, String> =
    parseXmlReadOnly(publicFile).documentElement.childElements("public").mapNotNull { el ->
        if (el.getAttribute("type") != targetType) return@mapNotNull null
        val name = el.getAttribute("name"); val rawId = el.getAttribute("id")
        if (name.isNotBlank() && rawId.startsWith("0x")) rawId.removePrefix("0x").toLong(16).toInt() to name else null
    }.toMap()

private fun ResourcePatchContext.resolveBnBdImeDetails(candidates: List<String>): Triple<String, String, String> {
    val matches = candidates.mapNotNull { path ->
        val file = this[path, false].takeIf { it.isFile } ?: return@mapNotNull null
        val inc = parseXmlReadOnly(file).documentElement.childElements("ime").firstOrNull { it.getAttribute("language") == "bn-BD" }
            ?.childElements("include")?.firstOrNull { it.getAttribute("variant") == "bengali_bangladesh" } ?: return@mapNotNull null
        val href = inc.getAttribute("href"); val mainDef = inc.getAttribute("main_def")
        if (href.startsWith("@xml/") && mainDef.startsWith("@xml/")) Triple(path, href, mainDef) else null
    }
    return matches.singleOrNull() ?: failPatch("FAIL-CLOSED: Expected unique bn-BD bengali_bangladesh <ime> among $candidates, got $matches")
}

private fun ResourcePatchContext.resolveRuMainDefRef(candidates: List<String>): String {
    val matches = candidates.mapNotNull { path ->
        val file = this[path, false].takeIf { it.isFile } ?: return@mapNotNull null
        parseXmlReadOnly(file).documentElement.childElements("ime").firstOrNull { it.getAttribute("language").let { l -> l == "ru" || l == "ru-RU" } }
            ?.childElements("include")?.firstOrNull { it.getAttribute("variant") == "russian" }?.getAttribute("main_def")?.takeIf { it.startsWith("@xml/") }
    }
    return matches.distinct().singleOrNull() ?: failPatch("FAIL-CLOSED: Expected unique russian main_def among $candidates, got $matches")
}

private fun ResourcePatchContext.resolveBnMainDefRefs(bnMainDefPath: String): Triple<String, String, String> {
    val root = parseXmlReadOnly(this[bnMainDefPath, false]).documentElement
    val basePrimeRef = root.childElements("include").firstOrNull { it.getAttribute("href").startsWith("@xml/") }?.getAttribute("href")
        ?: failPatch("FAIL-CLOSED: Missing base prime <include> in $bnMainDefPath")
    val body = root.childElements("keyboard").firstOrNull()?.childElements("view")?.firstOrNull { it.getAttribute("type") == "body" }
    val softkeysRef = body?.childElements("softkeys")?.firstOrNull { it.getAttribute("href").startsWith("@xml/") }?.getAttribute("href")
        ?: failPatch("FAIL-CLOSED: Missing <softkeys> in $bnMainDefPath")
    val bodyIncludeRefs = body.childElements("include").map { it.getAttribute("href") }.filter { it.startsWith("@xml/") }
    if (bodyIncludeRefs.isNotEmpty()) decode(*bodyIncludeRefs.map(::xmlRefToResPath).toTypedArray())
    val bottomPunct = bodyIncludeRefs.singleOrNull { ref ->
        val file = this[xmlRefToResPath(ref), false]
        file.isFile && parseXmlReadOnly(file).documentElement.let { d -> d.childElements("if").any { it.getAttribute("device") == "tablet" } && d.childElements("else").isNotEmpty() }
    } ?: failPatch("FAIL-CLOSED: Expected unique bottom-row punctuation include in $bnMainDefPath (from $bodyIncludeRefs)")
    return Triple(basePrimeRef, softkeysRef, bottomPunct)
}

internal fun findSimpleAlphabetTemplateIdRef(templatesDoc: Document): String? =
    collectElementsByTag(templatesDoc.documentElement, "softkey_template").singleOrNull { tmpl ->
        val pressAction = tmpl.childElements("action").singleOrNull() ?: return@singleOrNull false
        pressAction.getAttribute("type") == "PRESS" && pressAction.getAttribute("data") == "\$press_data$" &&
            !pressAction.hasAttribute("popup_layout") && tmpl.childElements("label").any { it.getAttribute("value") == "\$press_data$" }
    }?.getAttribute("id")?.takeIf { it.startsWith("@id/") }

internal fun parseRuLayoutRefs(ruMainDefDoc: Document): AkkhorRuLayoutRefs {
    val root = ruMainDefDoc.documentElement
    val kb = root.childElements("keyboard").firstOrNull() ?: failPatch("FAIL-CLOSED: Missing <keyboard> in Russian main_def XML")
    fun Element?.bodyLayout() = this?.childElements("view")?.firstOrNull { it.getAttribute("type") == "body" }?.getAttribute("layout").orEmpty()
    val tabletLayout = kb.childElements("if").firstOrNull { it.getAttribute("device") == "tablet" && it.getAttribute("keyboard_mode") == "normal" }.bodyLayout()
    val splitBranch = kb.childElements("else_if").firstOrNull { it.getAttribute("keyboard_mode") == "split" }
    val splitDupLayout = splitBranch?.childElements("if")?.firstOrNull { it.getAttribute("split_with_duplicate_keys") == "true" }.bodyLayout()
    val splitNormalLayout = splitBranch?.childElements("else")?.firstOrNull().bodyLayout()
    val phoneLayout = kb.childElements("else").firstOrNull().bodyLayout()
    val numberRowRef = root.childElements("if").firstOrNull { it.getAttribute("enable_number_row") == "true" }?.childElements("include")?.firstOrNull()?.getAttribute("href").orEmpty()
    val missing = listOf("tablet" to tabletLayout, "splitDup" to splitDupLayout, "splitNormal" to splitNormalLayout, "phone" to phoneLayout, "numberRow" to numberRowRef).filter { it.second.isBlank() }
    if (missing.isNotEmpty()) failPatch("FAIL-CLOSED: Missing Russian layout attributes in main_def: ${missing.map { it.first }}")
    return AkkhorRuLayoutRefs(tabletLayout, splitDupLayout, splitNormalLayout, phoneLayout, numberRowRef)
}

internal fun isPkSimulatorBranch(el: Element): Boolean = (el.tagName == "if" || el.tagName == "else_if") && el.getAttribute("enable_pk_simulator") == "true"

internal fun extractNonPkKeyboardGroupRefs(groupDoc: Document): List<String> = buildList {
    val root = groupDoc.documentElement
    root.getAttribute("non_prime_def").takeIf { it.startsWith("@xml/") }?.let(::add)
    fun walk(el: Element) { if (isPkSimulatorBranch(el)) return; if (el.tagName == "include") el.getAttribute("href").takeIf { it.startsWith("@xml/") }?.let(::add); el.childElements().forEach(::walk) }
    walk(root)
}.distinct()

private fun ResourcePatchContext.findConditionalHelperXmls(seedPaths: List<String>, excludePath: String): List<String> {
    val decodable = listDecodableFiles("res/xml/").toHashSet()
    val visited = HashSet<String>(); val queue = ArrayDeque<String>(); val matched = mutableListOf<String>()
    seedPaths.filter { it != excludePath && visited.add(it) }.forEach(queue::addLast)
    while (queue.isNotEmpty()) {
        val batch = buildList { while (queue.isNotEmpty() && size < 64) add(queue.removeFirst()) }
        batch.filter { it in decodable }.takeIf { it.isNotEmpty() }?.let { decode(*it.toTypedArray()) }
        for (path in batch) {
            val file = this[path, false].takeIf { it.isFile } ?: continue
            val text = file.readText(Charsets.UTF_8)
            if ("bengali_bangladesh" in text) matched.add(path)
            if ("@xml/" !in text) continue
            fun harvest(el: Element) {
                if (isPkSimulatorBranch(el)) return
                for (i in 0 until el.attributes.length) el.attributes.item(i).nodeValue?.takeIf { it.startsWith("@xml/") }?.let(::xmlRefToResPath)?.takeIf { it != excludePath && visited.add(it) }?.let(queue::addLast)
                el.childElements().forEach(::harvest)
            }
            harvest(parseXmlReadOnly(file).documentElement)
        }
    }
    return matched.sorted()
}

internal fun appendAkkhorVariantToConditionalXml(doc: Document): Int {
    var updated = 0
    fun visit(el: Element) {
        if (el.tagName in setOf("if", "else_if", "cond")) {
            val variantAttr = el.getAttribute("variant")
            if (variantAttr.isNotEmpty()) {
                val variants = variantAttr.split('|')
                if ("bengali_bangladesh" in variants && AKKHOR_VARIANT_NAME !in variants) { el.setAttribute("variant", "$variantAttr|$AKKHOR_VARIANT_NAME"); updated++ }
            }
        }
        el.childElements().forEach(::visit)
    }
    visit(doc.documentElement); return updated
}

internal fun buildAkkhorSoftkeysXml(templatesHref: String, simpleTemplateIdRef: String, keys: List<AkkhorKeySpec>): String = buildString {
    append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<framework>\n  <include href=\"${escapeXmlAttr(templatesHref)}\" />\n  <softkeys>\n    <softkey_list splitter=\",\" template_id=\"${escapeXmlAttr(simpleTemplateIdRef)}\">\n")
    for (k in keys) append("      <softkey id=\"@id/${k.softkeyIdName}\" press_data=\"${escapeXmlAttr(k.pressData)}\"${k.pressIntent?.let { " press_intent=\"${escapeXmlAttr(it)}\"" }.orEmpty()} />\n")
    append("    </softkey_list>\n  </softkeys>\n</framework>\n")
}

internal fun buildAkkhorKeymappingXml(keys: List<AkkhorKeySpec>): String = buildString {
    fun appendMappings(pageKeys: List<AkkhorKeySpec>) {
        for (k in pageKeys) {
            append("    <mapping key_id=\"@id/${k.softkeyIdName}\" view_id=\"@id/${k.viewId}\" />\n")
            k.dupViewId?.let { append("    <mapping key_id=\"@id/${k.softkeyIdName}\" view_id=\"@id/$it\" />\n") }
        }
    }
    append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<framework>\n  <key_mapping>\n")
    appendMappings(keys.filter { it.page == 1 })
    append("  </key_mapping>\n  <key_mapping state=\"SHIFT,CAPS\">\n")
    appendMappings(keys.filter { it.page == 2 })
    append("  </key_mapping>\n</framework>\n")
}

internal fun buildAkkhorKeyboardXml(basePrimeKeyboardRef: String, bottomPunctRef: String, ruRefs: AkkhorRuLayoutRefs): String = """
    <?xml version="1.0" encoding="utf-8"?>
    <framework>
      <include href="${escapeXmlAttr(basePrimeKeyboardRef)}" />
      <keyboard>
        <if device="tablet" device_size="large" keyboard_mode="normal">
          <view layout="${escapeXmlAttr(ruRefs.tabletLayoutRef)}" type="body" />
        </if>
        <else_if keyboard_mode="split">
          <if split_with_duplicate_keys="true">
            <view layout="${escapeXmlAttr(ruRefs.splitDupLayoutRef)}" type="body" />
          </if>
          <else>
            <view layout="${escapeXmlAttr(ruRefs.splitNormalLayoutRef)}" type="body" />
          </else>
        </else_if>
        <else>
          <view layout="${escapeXmlAttr(ruRefs.phoneLayoutRef)}" type="body" />
        </else>
        <view type="body">
          <softkeys href="@xml/$AKKHOR_SOFTKEYS_XML_NAME" />
          <include href="@xml/$AKKHOR_KEYMAPPING_XML_NAME" />
          <include href="${escapeXmlAttr(bottomPunctRef)}" />
        </view>
      </keyboard>
      <if enable_number_row="true">
        <include href="${escapeXmlAttr(ruRefs.numberRowRef)}" />
      </if>
    </framework>
""".trimIndent() + "\n"

internal fun ensureIdDeclarations(idsDoc: Document, idNames: Collection<String>) {
    val root = idsDoc.documentElement; val existing = root.childElements().mapNotNull { it.getAttribute("name").takeIf(String::isNotBlank) }.toHashSet()
    for (name in idNames) if (existing.add(name)) root.appendChild(idsDoc.createElement("id").apply { setAttribute("name", name) })
}

internal fun injectAkkhorVariantIntoImeDocument(imeDoc: Document, bnKeyboardGroupRef: String): Boolean {
    val ime = imeDoc.documentElement.childElements("ime").firstOrNull { it.getAttribute("language") == "bn-BD" } ?: failPatch("FAIL-CLOSED: Missing <ime language=\"bn-BD\"> in IME document")
    if (ime.childElements("include").any { it.getAttribute("variant") == AKKHOR_VARIANT_NAME }) return false
    val stockInclude = ime.childElements("include").firstOrNull { it.getAttribute("variant") == "bengali_bangladesh" } ?: failPatch("FAIL-CLOSED: Missing stock bengali_bangladesh <include> in bn-BD IME document")
    val akkhorInclude = imeDoc.createElement("include").apply {
        setAttribute("href", bnKeyboardGroupRef); setAttribute("main_def", "@xml/$AKKHOR_KEYBOARD_XML_NAME"); setAttribute("pk_language_tag", "bn-Beng-BD")
        setAttribute("pk_layout_type", "extended"); setAttribute("variant", AKKHOR_VARIANT_NAME); setAttribute("variant_label", "@string/$AKKHOR_LABEL_KEY")
    }
    stockInclude.nextSibling?.let { ime.insertBefore(akkhorInclude, it) } ?: ime.appendChild(akkhorInclude)
    return true
}

internal fun collectElementsByTag(root: Element, tagName: String): List<Element> = buildList {
    fun walk(el: Element) { if (el.tagName == tagName) add(el); el.childElements().forEach(::walk) }; walk(root)
}
internal fun escapeXmlAttr(value: String): String = buildString(value.length) {
    for (ch in value) when (ch) { '&' -> append("&amp;"); '<' -> append("&lt;"); '>' -> append("&gt;"); '"' -> append("&quot;"); else -> append(ch) }
}
internal fun documentToXmlString(doc: Document): String = StringWriter().also { sw ->
    TransformerFactory.newInstance().newTransformer().apply { setOutputProperty(OutputKeys.ENCODING, "UTF-8") }.transform(DOMSource(doc), StreamResult(sw))
}.toString()
