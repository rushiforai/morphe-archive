/*
 * Rambler Bangla - Optional Bangla (Bangladesh) Akkhor keyboard layout patch for Gboard.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.resource.PublicXmlManager
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.io.StringWriter
import java.util.concurrent.atomic.AtomicReference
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

private const val AKKHOR_MIN_HELPER_XMLS = 5
private const val XML_RES_TYPE_HIGH16 = 0x7f17

internal data class AkkhorKeySpec(
    val page: Int,
    val viewId: String,
    val dupViewId: String?,
    val softkeyIdName: String,
    val pressData: String,
    val pressIntent: String? = null,
)

private fun akkhorKey(
    page: Int,
    viewId: String,
    pressData: String,
    dupViewId: String? = null,
    pressIntent: String? = null,
) = AkkhorKeySpec(
    page = page,
    viewId = viewId,
    dupViewId = dupViewId,
    softkeyIdName = "rambler_akkhor_p${page}_${viewId.lowercase()}",
    pressData = pressData,
    pressIntent = pressIntent,
)

/** 62 NFC-normalized Akkhor layout keys (31 Page 1 + 31 Page 2, 11-11-9 rows). */
internal val AKKHOR_KEYS: List<AkkhorKeySpec> = listOf(
    // Page 1 — Unshifted Row D (11)
    akkhorKey(1, "D01", "\u09A7"), // ধ
    akkhorKey(1, "D02", "\u09A5"), // থ
    akkhorKey(1, "D03", "\u09C7"), // ে
    akkhorKey(1, "D04", "\u09B0"), // র
    akkhorKey(1, "D05", "\u09A4"), // ত
    akkhorKey(1, "D06", "\u09AF\u09BC", dupViewId = "D06_dup"), // য় (NFC)
    akkhorKey(1, "D07", "\u09C1"), // ু
    akkhorKey(1, "D08", "\u09BF"), // ি
    akkhorKey(1, "D09", "\u09CB"), // ো
    akkhorKey(1, "D10", "\u09AA"), // প
    akkhorKey(1, "D11", "\u0986"), // আ
    // Page 1 — Unshifted Row C (11)
    akkhorKey(1, "C01", "\u09BE"), // া
    akkhorKey(1, "C02", "\u09B8"), // স
    akkhorKey(1, "C03", "\u09A6"), // দ
    akkhorKey(1, "C04", "\u09C3"), // ৃ
    akkhorKey(1, "C05", "\u0997"), // গ
    akkhorKey(1, "C06", "\u09CD", dupViewId = "C06_dup"), // ্
    akkhorKey(1, "C07", "\u099C"), // জ
    akkhorKey(1, "C08", "\u0995"), // ক
    akkhorKey(1, "C09", "\u09B2"), // ল
    akkhorKey(1, "C10", "\u0987"), // ই
    akkhorKey(1, "C11", "\u0989"), // উ
    // Page 1 — Unshifted Row B (9)
    akkhorKey(1, "B01", "\u09AF"), // য
    akkhorKey(1, "B02", "\u09B7"), // ষ
    akkhorKey(1, "B03", "\u099A"), // চ
    akkhorKey(1, "B04", "\u09AD"), // ভ
    akkhorKey(1, "B05", "\u09AC", dupViewId = "B05_dup"), // ব
    akkhorKey(1, "B06", "\u09A8"), // ন
    akkhorKey(1, "B07", "\u09AE"), // ম
    akkhorKey(1, "B08", "\u098F"), // এ
    akkhorKey(1, "B09", "\u0993"), // ও
    // Page 2 — Shifted Row D (11)
    akkhorKey(2, "D01", "\u09A2"), // ঢ
    akkhorKey(2, "D02", "\u09A0"), // ঠ
    akkhorKey(2, "D03", "\u09C8"), // ৈ
    akkhorKey(2, "D04", "\u09A1\u09BC"), // ড় (NFC)
    akkhorKey(2, "D05", "\u099F"), // ট
    akkhorKey(2, "D06", "\u099E", dupViewId = "D06_dup"), // ঞ
    akkhorKey(2, "D07", "\u09C2"), // ূ
    akkhorKey(2, "D08", "\u09C0"), // ী
    akkhorKey(2, "D09", "\u09CC"), // ৌ
    akkhorKey(2, "D10", "\u09AB"), // ফ
    akkhorKey(2, "D11", "\u098B"), // ঋ
    // Page 2 — Shifted Row C (11)
    akkhorKey(2, "C01", "\u0985"), // অ
    akkhorKey(2, "C02", "\u09B6"), // শ
    akkhorKey(2, "C03", "\u09A1"), // ড
    akkhorKey(2, "C04", "\u09A2\u09BC"), // ঢ় (NFC)
    akkhorKey(2, "C05", "\u0998"), // ঘ
    akkhorKey(2, "C06", "\u09B9", dupViewId = "C06_dup"), // হ
    akkhorKey(2, "C07", "\u099D"), // ঝ
    akkhorKey(2, "C08", "\u0996"), // খ
    akkhorKey(2, "C09", "\u09CE"), // ৎ
    akkhorKey(2, "C10", "\u0988"), // ঈ
    akkhorKey(2, "C11", "\u098A"), // ঊ
    // Page 2 — Shifted Row B (9)
    akkhorKey(2, "B01", "\u0964", pressIntent = "COMMIT"), // ।
    akkhorKey(2, "B02", "\u0999"), // ঙ
    akkhorKey(2, "B03", "\u099B"), // ছ
    akkhorKey(2, "B04", "\u0983"), // ঃ
    akkhorKey(2, "B05", "\u0981", dupViewId = "B05_dup"), // ঁ
    akkhorKey(2, "B06", "\u09A3"), // ণ
    akkhorKey(2, "B07", "\u0982"), // ং
    akkhorKey(2, "B08", "\u0990"), // ঐ
    akkhorKey(2, "B09", "\u0994"), // ঔ
)

internal data class AkkhorDexAnchors(
    val bnBdXmlIds: Set<Int>,
    val ruRuXmlIds: Set<Int>,
)

internal data class AkkhorRuLayoutRefs(
    val tabletLayoutRef: String,
    val splitDupLayoutRef: String,
    val splitNormalLayoutRef: String,
    val phoneLayoutRef: String,
    val numberRowRef: String,
)

private val resolvedAkkhorDexAnchors = AtomicReference<AkkhorDexAnchors?>(null)

internal fun resolveAkkhorDexAnchors(context: BytecodePatchContext): AkkhorDexAnchors {
    var providerMethod: Method? = null
    context.classDefForEach { cls ->
        if (providerMethod != null) return@classDefForEach
        providerMethod = cls.methods.firstOrNull { m ->
            !m.isStatic && m.containsAllStrings("bn-BD", "bengali_bangladesh", "ru-RU", "russian")
        }
    }
    val provider = providerMethod
        ?: throw PatchException("FAIL-CLOSED: Could not find Gboard IME map method with bn-BD/ru-RU anchors")

    val bnBdXmlIds = resolveLanguageXmlIds(context, provider, "bn-BD", "bengali_bangladesh")
    val ruRuXmlIds = resolveLanguageXmlIds(context, provider, "ru-RU", "russian")
    if (bnBdXmlIds.isEmpty() || ruRuXmlIds.isEmpty()) {
        throw PatchException(
            "FAIL-CLOSED: Resolved empty XML anchors (bn-BD=$bnBdXmlIds, ru-RU=$ruRuXmlIds)",
        )
    }
    return AkkhorDexAnchors(bnBdXmlIds = bnBdXmlIds, ruRuXmlIds = ruRuXmlIds)
}

private fun resolveLanguageXmlIds(
    context: BytecodePatchContext,
    provider: Method,
    languageTag: String,
    expectedVariant: String,
): Set<Int> {
    val insns = provider.insns
    var langIdx = -1
    for (idx in insns.indices) {
        if (insns[idx].stringRefOrNull != languageTag) continue
        val hasVariantNearby = ((idx + 1) until minOf(insns.size, idx + 5))
            .any { insns[it].stringRefOrNull == expectedVariant }
        if (hasVariantNearby) {
            langIdx = idx
            break
        }
    }
    if (langIdx < 0) {
        throw PatchException("FAIL-CLOSED: Language anchor '$languageTag'/'$expectedVariant' missing in ${provider.definingClass}->${provider.name}")
    }

    // Supplier constructor (<init>(..., I)V or <init>(I)V) may precede the const-string args
    // or sit shortly after them; inspect both windows closest to langIdx.
    val helperSpec = findNearestSupplierCtor(insns, langIdx)
        ?: throw PatchException("FAIL-CLOSED: Could not locate IME supplier constructor around '$languageTag'")

    val helperClass = context.classDefBy(helperSpec.first)
    return resolveSwitchCaseXmlIds(helperClass, helperSpec.second)
}

private fun findNearestSupplierCtor(insns: List<Instruction>, langIdx: Int): Pair<String, Int>? {
    val searchOrder = ((langIdx - 1) downTo maxOf(0, langIdx - 12)) +
        ((langIdx + 1) until minOf(insns.size, langIdx + 12))
    for (idx in searchOrder) {
        val insn = insns[idx]
        if (insn.opcode != Opcode.INVOKE_DIRECT && insn.opcode != Opcode.INVOKE_DIRECT_RANGE) continue
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
        if (ref.name != "<init>" || ref.definingClass == "Ljava/lang/Object;") continue
        val params = ref.parameterTypes.map { it.toString() }
        val intArgPos = params.indexOfLast { it == "I" }
        if (intArgPos < 0) continue
        val caseReg = insn.invokeArgRegister(1 + intArgPos) ?: continue
        val caseId = findLatestIntWrite(insns, idx, caseReg) ?: continue
        return ref.definingClass to caseId
    }
    return null
}

private fun findLatestIntWrite(insns: List<Instruction>, beforeIdx: Int, reg: Int): Int? {
    for (i in (beforeIdx - 1) downTo maxOf(0, beforeIdx - 80)) {
        val insn = insns[i]
        if (!insn.writesRegister(reg)) continue
        return insn.literalIntValue()
    }
    return null
}

private fun resolveSwitchCaseXmlIds(helperClass: ClassDef, caseId: Int): Set<Int> {
    val targetMethod = helperClass.methods.firstOrNull { m ->
        m.name != "<init>" && m.implementation?.instructions?.any {
            it.opcode == Opcode.PACKED_SWITCH || it.opcode == Opcode.SPARSE_SWITCH
        } == true
    }
    if (targetMethod == null) {
        val direct = linkedSetOf<Int>()
        for (m in helperClass.methods) {
            if (m.name == "<init>") continue
            m.implementation?.instructions?.forEach { insn ->
                val v = insn.literalIntValue() ?: return@forEach
                if ((v ushr 16) == XML_RES_TYPE_HIGH16) direct.add(v)
            }
        }
        return direct
    }

    val insns = targetMethod.insns
    val codeAddrs = insns.buildCodeAddresses()
    val switchIdx = insns.indexOfFirst {
        it.opcode == Opcode.PACKED_SWITCH || it.opcode == Opcode.SPARSE_SWITCH
    }
    val payloadIdx = insns.resolveBranchTargetIndex(codeAddrs, switchIdx)
        ?: throw PatchException("FAIL-CLOSED: Missing switch payload in ${helperClass.type}->${targetMethod.name}")
    val payload = insns[payloadIdx] as? SwitchPayload
        ?: throw PatchException("FAIL-CLOSED: Expected SwitchPayload at @$payloadIdx in ${helperClass.type}->${targetMethod.name}")

    val matchedEl = payload.switchElements.firstOrNull { it.key == caseId }
    val startIdx = if (matchedEl != null) {
        val targetAddr = codeAddrs[switchIdx] + matchedEl.offset
        codeAddrs.binarySearch(targetAddr).takeIf { it >= 0 }
            ?: throw PatchException("FAIL-CLOSED: Unmapped switch target addr=$targetAddr for case=$caseId in ${helperClass.type}")
    } else {
        switchIdx + 1
    }

    val result = linkedSetOf<Int>()
    val visited = HashSet<Int>()
    var idx = startIdx
    while (idx in insns.indices && visited.add(idx)) {
        val insn = insns[idx]
        when (insn.opcode) {
            Opcode.RETURN_VOID, Opcode.RETURN, Opcode.RETURN_WIDE, Opcode.RETURN_OBJECT, Opcode.THROW -> break
            Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32 -> {
                idx = insns.resolveBranchTargetIndex(codeAddrs, idx) ?: break
                continue
            }
            else -> {
                val v = insn.literalIntValue()
                if (v != null && (v ushr 16) == XML_RES_TYPE_HIGH16) result.add(v)
                idx++
            }
        }
    }
    return result
}

internal val ramblerBanglaAkkhorLayoutBytecodePatch = bytecodePatch(
    description = "Resolve Gboard bn-BD and ru-RU keyboard XML resource anchors for Bangla Akkhor.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    execute { resolvedAkkhorDexAnchors.set(resolveAkkhorDexAnchors(this)) }
}

internal val ramblerBanglaAkkhorLayoutResourcePatch = resourcePatch(
    description = "Inject optional Bangla (Bangladesh) Akkhor layout resources and IME metadata.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(ramblerBanglaAkkhorLayoutBytecodePatch, ramblerSharedSettingsResourcePatch)

    execute {
        if (RamblerResourceStateStore.markSelected(this, RamblerFeature.BANGLA_AKKHOR_LAYOUT)) {
            document("AndroidManifest.xml").use(::registerSettingsActivity)
        }

        val anchors = resolvedAkkhorDexAnchors.getAndSet(null)
            ?: throw PatchException("FAIL-CLOSED: Akkhor DEX anchors were not resolved")

        val hasBnStrings = listDecodableFiles("res/values-bn/").any { it == "res/values-bn/strings.xml" }
        val baseValues = mutableListOf("res/values/public.xml", "res/values/ids.xml", "res/values/strings.xml")
        if (hasBnStrings) baseValues.add("res/values-bn/strings.xml")
        decode(*baseValues.toTypedArray())

        val idToXmlName = parsePublicXmlTypeEntries(this["res/values/public.xml", false], "xml")
        val bnCandidatePaths = anchors.bnBdXmlIds.mapNotNull { idToXmlName[it]?.let { name -> "res/xml/$name.xml" } }
        val ruCandidatePaths = anchors.ruRuXmlIds.mapNotNull { idToXmlName[it]?.let { name -> "res/xml/$name.xml" } }
        val allCandidates = (bnCandidatePaths + ruCandidatePaths).distinct()
        if (allCandidates.isEmpty()) {
            throw PatchException("FAIL-CLOSED: No XML resource paths matched DEX anchors bn=$anchors")
        }
        decode(*allCandidates.toTypedArray())

        val (bnBdImePath, bnGroupRef, bnStockMainDefRef) = resolveBnBdImeDetails(bnCandidatePaths)
        val ruMainDefRef = resolveRuMainDefRef(ruCandidatePaths)

        val bnGroupPath = xmlRefToResPath(bnGroupRef)
        val bnStockMainDefPath = xmlRefToResPath(bnStockMainDefRef)
        val ruMainDefPath = xmlRefToResPath(ruMainDefRef)
        decode(bnGroupPath, bnStockMainDefPath, ruMainDefPath)

        val (basePrimeRef, bnSoftkeysRef, bottomPunctRef) = resolveBnMainDefRefs(bnStockMainDefPath)
        val ruLayoutRefs = parseRuLayoutRefs(parseXmlReadOnly(this[ruMainDefPath, false]))

        val bnSoftkeysPath = xmlRefToResPath(bnSoftkeysRef)
        decode(bnSoftkeysPath)
        val softkeyTemplatesRef = parseXmlReadOnly(this[bnSoftkeysPath, false]).documentElement
            .childElements("include")
            .firstOrNull { it.getAttribute("href").startsWith("@xml/") }
            ?.getAttribute("href")
            ?: throw PatchException("FAIL-CLOSED: Missing <include href=\"@xml/...\"> in $bnSoftkeysPath")

        val softkeyTemplatesPath = xmlRefToResPath(softkeyTemplatesRef)
        decode(softkeyTemplatesPath)
        val simpleTemplateIdRef = findSimpleAlphabetTemplateIdRef(parseXmlReadOnly(this[softkeyTemplatesPath, false]))
            ?: throw PatchException("FAIL-CLOSED: Could not find simple \$press_data\$ <softkey_template> in $softkeyTemplatesPath")

        val extraGroupElseRefs = extractNonPkKeyboardGroupRefs(parseXmlReadOnly(this[bnGroupPath, false]))
        val bfsSeeds = (listOf(basePrimeRef, bottomPunctRef) + extraGroupElseRefs)
            .map(::xmlRefToResPath)
            .distinct()
        val helperXmlPaths = findConditionalHelperXmls(bfsSeeds, excludePath = bnBdImePath)
        if (helperXmlPaths.size < AKKHOR_MIN_HELPER_XMLS) {
            throw PatchException(
                "FAIL-CLOSED: Expected at least $AKKHOR_MIN_HELPER_XMLS bengali_bangladesh helper XMLs, found ${helperXmlPaths.size}: $helperXmlPaths",
            )
        }
        for (helperPath in helperXmlPaths) {
            document(helperPath).use(::appendAkkhorVariantToConditionalXml)
        }

        // Write 3 new Akkhor XML files
        this["res/xml/$AKKHOR_SOFTKEYS_XML_NAME.xml", false].writeUtf8WithParents(
            buildAkkhorSoftkeysXml(softkeyTemplatesRef, simpleTemplateIdRef, AKKHOR_KEYS),
        )
        this["res/xml/$AKKHOR_KEYMAPPING_XML_NAME.xml", false].writeUtf8WithParents(
            buildAkkhorKeymappingXml(AKKHOR_KEYS),
        )
        this["res/xml/$AKKHOR_KEYBOARD_XML_NAME.xml", false].writeUtf8WithParents(
            buildAkkhorKeyboardXml(basePrimeRef, bottomPunctRef, ruLayoutRefs),
        )

        // Add strings, IDs, and public resource table entries
        document("res/values/strings.xml").use { ensureString(it, AKKHOR_LABEL_KEY, "Akkhor") }
        if (hasBnStrings && this["res/values-bn/strings.xml", false].isFile) {
            document("res/values-bn/strings.xml").use { ensureString(it, AKKHOR_LABEL_KEY, "\u0985\u0995\u09CD\u09B7\u09B0") }
        }
        document("res/values/ids.xml").use { ensureIdDeclarations(it, AKKHOR_KEYS.map { k -> k.softkeyIdName }) }

        PublicXmlManager(this["res/values/public.xml"]).use { publicIds ->
            if (!publicIds.idExists("string", AKKHOR_LABEL_KEY)) {
                publicIds.createPublicId("string", AKKHOR_LABEL_KEY)
            }
            for (xmlName in listOf(AKKHOR_SOFTKEYS_XML_NAME, AKKHOR_KEYMAPPING_XML_NAME, AKKHOR_KEYBOARD_XML_NAME)) {
                if (!publicIds.idExists("xml", xmlName)) {
                    publicIds.createPublicId("xml", xmlName)
                }
            }
            for (key in AKKHOR_KEYS) {
                if (!publicIds.idExists("id", key.softkeyIdName)) {
                    publicIds.createPublicId("id", key.softkeyIdName)
                }
            }
        }

        // Register optional unchecked-by-default variant under Bangla (Bangladesh) only
        document(bnBdImePath).use { imeDoc ->
            injectAkkhorVariantIntoImeDocument(imeDoc, bnGroupRef)
        }
    }
}

@Suppress("unused")
val ramblerBanglaAkkhorLayoutPatch = ramblerFeaturePatch(
    name = "Rambler Bangla Akkhor Keyboard Layout",
    description = "Adds the optional Akkhor Bengali keyboard layout (11-11-9 two-page Shift " +
        "layout) under Bangla (Bangladesh) in Gboard's language settings. Stays unchecked/off " +
        "by default so existing Bangla (Bangladesh) users keep their stock layout until they " +
        "explicitly enable Akkhor. Verified on Gboard 18.5.4 (current GboardWu target); newer " +
        "versions are best-effort and unverified.",
    feature = RamblerFeature.BANGLA_AKKHOR_LAYOUT,
    ramblerBanglaAkkhorLayoutBytecodePatch,
    ramblerBanglaAkkhorLayoutResourcePatch,
)

private fun java.io.File.writeUtf8WithParents(text: String) {
    parentFile?.let { check(it.isDirectory || it.mkdirs()) { "Cannot create parent directory for $this" } }
    writeText(text, Charsets.UTF_8)
}

private fun xmlRefToResPath(ref: String): String {
    require(ref.startsWith("@xml/")) { "Expected @xml/ reference, got $ref" }
    return "res/xml/${ref.removePrefix("@xml/")}.xml"
}

private fun parseXmlReadOnly(xmlFile: java.io.File): Document {
    check(xmlFile.isFile) { "FAIL-CLOSED: Missing decoded $xmlFile" }
    val factory = javax.xml.parsers.DocumentBuilderFactory.newInstance()
    return factory.newDocumentBuilder().parse(xmlFile)
}

private fun parsePublicXmlTypeEntries(publicFile: java.io.File, targetType: String): Map<Int, String> {
    val doc = parseXmlReadOnly(publicFile)
    val map = HashMap<Int, String>()
    for (el in doc.documentElement.childElements("public")) {
        if (el.getAttribute("type") != targetType) continue
        val name = el.getAttribute("name")
        val rawId = el.getAttribute("id")
        if (name.isNotBlank() && rawId.startsWith("0x")) {
            val id = rawId.removePrefix("0x").toLong(16).toInt()
            map[id] = name
        }
    }
    return map
}

private fun ResourcePatchContext.resolveBnBdImeDetails(candidates: List<String>): Triple<String, String, String> {
    val matches = mutableListOf<Triple<String, String, String>>()
    for (path in candidates) {
        val file = this[path, false]
        if (!file.isFile) continue
        val doc = parseXmlReadOnly(file)
        val ime = doc.documentElement.childElements("ime")
            .firstOrNull { it.getAttribute("language") == "bn-BD" } ?: continue
        val stockInclude = ime.childElements("include")
            .firstOrNull { it.getAttribute("variant") == "bengali_bangladesh" } ?: continue
        val href = stockInclude.getAttribute("href")
        val mainDef = stockInclude.getAttribute("main_def")
        if (href.startsWith("@xml/") && mainDef.startsWith("@xml/")) {
            matches.add(Triple(path, href, mainDef))
        }
    }
    return matches.singleOrNull()
        ?: throw PatchException("FAIL-CLOSED: Expected unique bn-BD bengali_bangladesh <ime> among $candidates, got $matches")
}

private fun ResourcePatchContext.resolveRuMainDefRef(candidates: List<String>): String {
    val matches = mutableListOf<String>()
    for (path in candidates) {
        val file = this[path, false]
        if (!file.isFile) continue
        val doc = parseXmlReadOnly(file)
        val ime = doc.documentElement.childElements("ime")
            .firstOrNull {
                val lang = it.getAttribute("language")
                lang == "ru" || lang == "ru-RU"
            } ?: continue
        val ruInclude = ime.childElements("include")
            .firstOrNull { it.getAttribute("variant") == "russian" } ?: continue
        val mainDef = ruInclude.getAttribute("main_def")
        if (mainDef.startsWith("@xml/")) matches.add(mainDef)
    }
    return matches.distinct().singleOrNull()
        ?: throw PatchException("FAIL-CLOSED: Expected unique russian main_def among $candidates, got $matches")
}

private fun ResourcePatchContext.resolveBnMainDefRefs(bnMainDefPath: String): Triple<String, String, String> {
    val doc = parseXmlReadOnly(this[bnMainDefPath, false])
    val root = doc.documentElement
    val basePrimeRef = root.childElements("include")
        .firstOrNull { it.getAttribute("href").startsWith("@xml/") }
        ?.getAttribute("href")
    val kb = root.childElements("keyboard").firstOrNull()
    val body = kb?.childElements("view")?.firstOrNull { it.getAttribute("type") == "body" }
    val softkeysRef = body?.childElements("softkeys")
        ?.firstOrNull { it.getAttribute("href").startsWith("@xml/") }
        ?.getAttribute("href")
    val bodyIncludeRefs = body?.childElements("include")
        ?.map { it.getAttribute("href") }
        ?.filter { it.startsWith("@xml/") }
        .orEmpty()

    val base = basePrimeRef ?: throw PatchException("FAIL-CLOSED: Missing base prime <include> in $bnMainDefPath")
    val softkeys = softkeysRef ?: throw PatchException("FAIL-CLOSED: Missing <softkeys> in $bnMainDefPath")
    val includePaths = bodyIncludeRefs.map(::xmlRefToResPath)
    if (includePaths.isNotEmpty()) decode(*includePaths.toTypedArray())

    val bottomPunctMatches = bodyIncludeRefs.filter { ref ->
        val file = this[xmlRefToResPath(ref), false]
        file.isFile && parseXmlReadOnly(file).documentElement.let { d ->
            d.childElements("if").any { it.getAttribute("device") == "tablet" } &&
                d.childElements("else").isNotEmpty()
        }
    }
    val bottomPunct = bottomPunctMatches.singleOrNull()
        ?: throw PatchException("FAIL-CLOSED: Expected unique bottom-row punctuation include in $bnMainDefPath, got $bottomPunctMatches (from $bodyIncludeRefs)")
    return Triple(base, softkeys, bottomPunct)
}

internal fun findSimpleAlphabetTemplateIdRef(templatesDoc: Document): String? {
    val templates = collectElementsByTag(templatesDoc.documentElement, "softkey_template")
    val matches = templates.filter { tmpl ->
        val actions = tmpl.childElements("action")
        val pressAction = actions.singleOrNull() ?: return@filter false
        pressAction.getAttribute("type") == "PRESS" &&
            pressAction.getAttribute("data") == "\$press_data$" &&
            !pressAction.hasAttribute("popup_layout") &&
            tmpl.childElements("label").any { it.getAttribute("value") == "\$press_data$" }
    }
    return matches.singleOrNull()?.getAttribute("id")?.takeIf { it.startsWith("@id/") }
}

internal fun parseRuLayoutRefs(ruMainDefDoc: Document): AkkhorRuLayoutRefs {
    val root = ruMainDefDoc.documentElement
    val kb = root.childElements("keyboard").firstOrNull()
        ?: throw PatchException("FAIL-CLOSED: Missing <keyboard> in Russian main_def XML")

    val tabletLayout = kb.childElements("if")
        .firstOrNull {
            it.getAttribute("device") == "tablet" &&
                it.getAttribute("keyboard_mode") == "normal"
        }
        ?.childElements("view")?.firstOrNull { it.getAttribute("type") == "body" }
        ?.getAttribute("layout")
        .orEmpty()

    val splitBranch = kb.childElements("else_if")
        .firstOrNull { it.getAttribute("keyboard_mode") == "split" }
    val splitDupLayout = splitBranch?.childElements("if")
        ?.firstOrNull { it.getAttribute("split_with_duplicate_keys") == "true" }
        ?.childElements("view")?.firstOrNull { it.getAttribute("type") == "body" }
        ?.getAttribute("layout")
        .orEmpty()
    val splitNormalLayout = splitBranch?.childElements("else")
        ?.firstOrNull()
        ?.childElements("view")?.firstOrNull { it.getAttribute("type") == "body" }
        ?.getAttribute("layout")
        .orEmpty()

    val phoneLayout = kb.childElements("else")
        .firstOrNull()
        ?.childElements("view")?.firstOrNull { it.getAttribute("type") == "body" }
        ?.getAttribute("layout")
        .orEmpty()

    val numberRowRef = root.childElements("if")
        .firstOrNull { it.getAttribute("enable_number_row") == "true" }
        ?.childElements("include")?.firstOrNull()
        ?.getAttribute("href")
        .orEmpty()

    val missing = listOf(
        "tablet" to tabletLayout,
        "splitDup" to splitDupLayout,
        "splitNormal" to splitNormalLayout,
        "phone" to phoneLayout,
        "numberRow" to numberRowRef,
    ).filter { it.second.isBlank() }
    if (missing.isNotEmpty()) {
        throw PatchException("FAIL-CLOSED: Missing Russian layout attributes in main_def: ${missing.map { it.first }}")
    }
    return AkkhorRuLayoutRefs(
        tabletLayoutRef = tabletLayout,
        splitDupLayoutRef = splitDupLayout,
        splitNormalLayoutRef = splitNormalLayout,
        phoneLayoutRef = phoneLayout,
        numberRowRef = numberRowRef,
    )
}

private fun extractNonPkKeyboardGroupRefs(groupDoc: Document): List<String> {
    val out = mutableListOf<String>()
    val root = groupDoc.documentElement
    val nonPrimeDef = root.getAttribute("non_prime_def")
    if (nonPrimeDef.startsWith("@xml/")) out.add(nonPrimeDef)

    fun walkSkippingPkSim(el: Element) {
        if (isPkSimulatorBranch(el)) return
        if (el.tagName == "include") {
            val href = el.getAttribute("href")
            if (href.startsWith("@xml/")) out.add(href)
        }
        for (child in el.childElements()) walkSkippingPkSim(child)
    }
    walkSkippingPkSim(root)
    return out.distinct()
}

private fun isPkSimulatorBranch(el: Element): Boolean =
    (el.tagName == "if" || el.tagName == "else_if") &&
        el.getAttribute("enable_pk_simulator") == "true"

private fun ResourcePatchContext.findConditionalHelperXmls(
    seedPaths: List<String>,
    excludePath: String,
): List<String> {
    val decodable = listDecodableFiles("res/xml/").toHashSet()
    val visited = HashSet<String>()
    val queue = ArrayDeque<String>()
    for (p in seedPaths) {
        if (p != excludePath && visited.add(p)) queue.addLast(p)
    }
    val matched = mutableListOf<String>()

    while (queue.isNotEmpty()) {
        val batch = mutableListOf<String>()
        while (queue.isNotEmpty() && batch.size < 64) {
            batch.add(queue.removeFirst())
        }
        val toDecode = batch.filter { it in decodable }
        if (toDecode.isNotEmpty()) decode(*toDecode.toTypedArray())

        for (path in batch) {
            val file = this[path, false]
            if (!file.isFile) continue
            val text = file.readText(Charsets.UTF_8)
            if ("bengali_bangladesh" in text) matched.add(path)
            if ("@xml/" !in text) continue

            val doc = parseXmlReadOnly(file)
            fun harvestXmlRefs(el: Element) {
                if (isPkSimulatorBranch(el)) return
                val attrs = el.attributes
                for (i in 0 until attrs.length) {
                    val v = attrs.item(i).nodeValue ?: continue
                    if (v.startsWith("@xml/")) {
                        val nextPath = xmlRefToResPath(v)
                        if (nextPath != excludePath && visited.add(nextPath)) {
                            queue.addLast(nextPath)
                        }
                    }
                }
                for (child in el.childElements()) harvestXmlRefs(child)
            }
            harvestXmlRefs(doc.documentElement)
        }
    }
    return matched.sorted()
}

internal fun appendAkkhorVariantToConditionalXml(doc: Document): Int {
    var updated = 0
    fun visit(el: Element) {
        if (el.tagName == "if" || el.tagName == "else_if" || el.tagName == "cond") {
            val variantAttr = el.getAttribute("variant")
            if (variantAttr.isNotEmpty()) {
                val variants = variantAttr.split('|')
                if ("bengali_bangladesh" in variants && AKKHOR_VARIANT_NAME !in variants) {
                    el.setAttribute("variant", "$variantAttr|$AKKHOR_VARIANT_NAME")
                    updated++
                }
            }
        }
        for (child in el.childElements()) visit(child)
    }
    visit(doc.documentElement)
    return updated
}

internal fun buildAkkhorSoftkeysXml(
    templatesHref: String,
    simpleTemplateIdRef: String,
    keys: List<AkkhorKeySpec>,
): String = buildString {
    append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n")
    append("<framework>\n")
    append("  <include href=\"").append(escapeXmlAttr(templatesHref)).append("\" />\n")
    append("  <softkeys>\n")
    append("    <softkey_list splitter=\",\" template_id=\"").append(escapeXmlAttr(simpleTemplateIdRef)).append("\">\n")
    for (k in keys) {
        append("      <softkey id=\"@id/").append(k.softkeyIdName).append("\" press_data=\"")
            .append(escapeXmlAttr(k.pressData)).append('"')
        if (k.pressIntent != null) {
            append(" press_intent=\"").append(escapeXmlAttr(k.pressIntent)).append('"')
        }
        append(" />\n")
    }
    append("    </softkey_list>\n")
    append("  </softkeys>\n")
    append("</framework>\n")
}

internal fun buildAkkhorKeymappingXml(keys: List<AkkhorKeySpec>): String = buildString {
    fun appendMappings(indent: String, pageKeys: List<AkkhorKeySpec>) {
        for (k in pageKeys) {
            append(indent).append("<mapping key_id=\"@id/").append(k.softkeyIdName)
                .append("\" view_id=\"@id/").append(k.viewId).append("\" />\n")
            if (k.dupViewId != null) {
                append(indent).append("<mapping key_id=\"@id/").append(k.softkeyIdName)
                    .append("\" view_id=\"@id/").append(k.dupViewId).append("\" />\n")
            }
        }
    }

    append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n")
    append("<framework>\n")
    append("  <key_mapping>\n")
    appendMappings("    ", keys.filter { it.page == 1 })
    append("  </key_mapping>\n")
    append("  <key_mapping state=\"SHIFT,CAPS\">\n")
    appendMappings("    ", keys.filter { it.page == 2 })
    append("  </key_mapping>\n")
    append("</framework>\n")
}

internal fun buildAkkhorKeyboardXml(
    basePrimeKeyboardRef: String,
    bottomPunctRef: String,
    ruRefs: AkkhorRuLayoutRefs,
): String = buildString {
    append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n")
    append("<framework>\n")
    append("  <include href=\"").append(escapeXmlAttr(basePrimeKeyboardRef)).append("\" />\n")
    append("  <keyboard>\n")
    append("    <if device=\"tablet\" device_size=\"large\" keyboard_mode=\"normal\">\n")
    append("      <view layout=\"").append(escapeXmlAttr(ruRefs.tabletLayoutRef)).append("\" type=\"body\" />\n")
    append("    </if>\n")
    append("    <else_if keyboard_mode=\"split\">\n")
    append("      <if split_with_duplicate_keys=\"true\">\n")
    append("        <view layout=\"").append(escapeXmlAttr(ruRefs.splitDupLayoutRef)).append("\" type=\"body\" />\n")
    append("      </if>\n")
    append("      <else>\n")
    append("        <view layout=\"").append(escapeXmlAttr(ruRefs.splitNormalLayoutRef)).append("\" type=\"body\" />\n")
    append("      </else>\n")
    append("    </else_if>\n")
    append("    <else>\n")
    append("      <view layout=\"").append(escapeXmlAttr(ruRefs.phoneLayoutRef)).append("\" type=\"body\" />\n")
    append("    </else>\n")
    append("    <view type=\"body\">\n")
    append("      <softkeys href=\"@xml/").append(AKKHOR_SOFTKEYS_XML_NAME).append("\" />\n")
    append("      <include href=\"@xml/").append(AKKHOR_KEYMAPPING_XML_NAME).append("\" />\n")
    append("      <include href=\"").append(escapeXmlAttr(bottomPunctRef)).append("\" />\n")
    append("    </view>\n")
    append("  </keyboard>\n")
    append("  <if enable_number_row=\"true\">\n")
    append("    <include href=\"").append(escapeXmlAttr(ruRefs.numberRowRef)).append("\" />\n")
    append("  </if>\n")
    append("</framework>\n")
}

internal fun ensureIdDeclarations(idsDoc: Document, idNames: Collection<String>) {
    val root = idsDoc.documentElement
    val existing = root.childElements()
        .mapNotNull { it.getAttribute("name").takeIf { n -> n.isNotBlank() } }
        .toHashSet()
    for (name in idNames) {
        if (existing.add(name)) {
            root.appendChild(idsDoc.createElement("id").apply { setAttribute("name", name) })
        }
    }
}

internal fun injectAkkhorVariantIntoImeDocument(imeDoc: Document, bnKeyboardGroupRef: String): Boolean {
    val ime = imeDoc.documentElement.childElements("ime")
        .firstOrNull { it.getAttribute("language") == "bn-BD" }
        ?: throw PatchException("FAIL-CLOSED: Missing <ime language=\"bn-BD\"> in IME document")
    if (ime.childElements("include").any { it.getAttribute("variant") == AKKHOR_VARIANT_NAME }) {
        return false
    }
    val stockInclude = ime.childElements("include")
        .firstOrNull { it.getAttribute("variant") == "bengali_bangladesh" }
        ?: throw PatchException("FAIL-CLOSED: Missing stock bengali_bangladesh <include> in bn-BD IME document")

    val akkhorInclude = imeDoc.createElement("include").apply {
        setAttribute("href", bnKeyboardGroupRef)
        setAttribute("main_def", "@xml/$AKKHOR_KEYBOARD_XML_NAME")
        setAttribute("pk_language_tag", "bn-Beng-BD")
        setAttribute("pk_layout_type", "extended")
        setAttribute("variant", AKKHOR_VARIANT_NAME)
        setAttribute("variant_label", "@string/$AKKHOR_LABEL_KEY")
    }
    val nextSibling = stockInclude.nextSibling
    if (nextSibling != null) {
        ime.insertBefore(akkhorInclude, nextSibling)
    } else {
        ime.appendChild(akkhorInclude)
    }
    return true
}

private fun collectElementsByTag(root: Element, tagName: String): List<Element> {
    val out = mutableListOf<Element>()
    fun walk(el: Element) {
        if (el.tagName == tagName) out.add(el)
        for (child in el.childElements()) walk(child)
    }
    walk(root)
    return out
}

private fun escapeXmlAttr(value: String): String = buildString(value.length) {
    for (ch in value) {
        when (ch) {
            '&' -> append("&amp;")
            '<' -> append("&lt;")
            '>' -> append("&gt;")
            '"' -> append("&quot;")
            else -> append(ch)
        }
    }
}

internal fun documentToXmlString(doc: Document): String = StringWriter().also { sw ->
    TransformerFactory.newInstance().newTransformer().apply {
        setOutputProperty(OutputKeys.ENCODING, "UTF-8")
    }.transform(DOMSource(doc), StreamResult(sw))
}.toString()
