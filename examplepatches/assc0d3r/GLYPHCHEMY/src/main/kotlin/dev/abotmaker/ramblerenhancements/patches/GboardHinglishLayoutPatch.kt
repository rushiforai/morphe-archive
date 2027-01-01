/*
 * Generalized Hinglish (Devanagari) direct keyboard layout patch for Gboard.
 *
 * Adds an optional two-page 11-11-9 Devanagari keyboard under Hindi, built on the
 * existing QWERTY body layouts, with a setting to hide/restore the stock Hindi
 * ZWNJ/ZWJ bottom-row key. Uses only Hindi, Hinglish and stock Gboard resources.
 */
package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.resource.PublicXmlManager
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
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

internal const val HINGLISH_VARIANT_NAME = "hinglish_devanagari"
internal const val HINGLISH_LABEL_KEY = "rambler_layout_hinglish"
internal const val HINGLISH_ROMAN_VARIANT_NAME = "hinglish_roman"
internal const val HINGLISH_ROMAN_LABEL_KEY = "rambler_layout_hinglish_roman"
internal const val HINGLISH_ROMAN_GROUP_XML_NAME = "rambler_keyboard_group_hi_hinglish_roman"
internal const val HINGLISH_SOFTKEYS_XML_NAME = "rambler_softkeys_hi_hinglish"
internal const val HINGLISH_KEYMAPPING_XML_NAME = "rambler_keymapping_hi_hinglish"
internal const val HINGLISH_KEYBOARD_XML_NAME = "rambler_keyboard_hi_hinglish"
internal const val HINGLISH_BODY_MARKER_ID_NAME = "rambler_hinglish_body_marker"
internal const val HINGLISH_DEFAULT_ZWNJ_VIEW_ID = 0x7F0B0006
internal const val HINGLISH_BODY_TABLET_LAYOUT_NAME = "rambler_hinglish_body_tablet"
internal const val HINGLISH_BODY_SPLIT_DUP_LAYOUT_NAME = "rambler_hinglish_body_split_dup"
internal const val HINGLISH_BODY_SPLIT_NORMAL_LAYOUT_NAME = "rambler_hinglish_body_split_normal"
internal const val HINGLISH_BODY_PHONE_LAYOUT_NAME = "rambler_hinglish_body_phone"
private const val HINGLISH_MIN_HELPER_XMLS = 5
private const val HINGLISH_XML_RES_TYPE_HIGH16 = 0x7f17
private const val HINGLISH_STOCK_VARIANT = "hindi_10key_a"
private const val HINGLISH_LANGUAGE_TAG = "hi-IN"

internal data class HinglishKeySpec(
    val page: Int,
    val viewId: String,
    val dupViewId: String?,
    val softkeyIdName: String,
    val pressData: String,
    val pressIntent: String? = null,
)

private val HINGLISH_DUP_VIEWS = mapOf("D06" to "D06_dup", "C06" to "C06_dup", "B05" to "B05_dup")

private fun hinglishRow(page: Int, row: Char, vararg chars: String): List<HinglishKeySpec> =
    chars.mapIndexed { i, ch ->
        val vid = "$row${(i + 1).toString().padStart(2, '0')}"
        HinglishKeySpec(
            page = page,
            viewId = vid,
            dupViewId = HINGLISH_DUP_VIEWS[vid],
            softkeyIdName = "rambler_hinglish_p${page}_${vid.lowercase()}",
            pressData = ch,
            pressIntent = if (page == 2 && ch == "\u0964") "COMMIT" else null,
        )
    }

/** 62 Devanagari layout keys (31 Page 1 + 31 Page 2, 11-11-9 rows). */
internal val HINGLISH_KEYS: List<HinglishKeySpec> =
    hinglishRow(1, 'D', "\u0915", "\u0916", "\u0917", "\u0918", "\u0919", "\u091A", "\u091B", "\u091C", "\u091D", "\u091E", "\u091F") +
        hinglishRow(1, 'C', "\u0920", "\u0921", "\u0922", "\u0923", "\u0924", "\u0925", "\u0926", "\u0927", "\u0928", "\u092A", "\u092B") +
        hinglishRow(1, 'B', "\u092C", "\u092D", "\u092E", "\u092F", "\u0930", "\u0932", "\u0935", "\u0936", "\u0937") +
        hinglishRow(2, 'D', "\u0905", "\u0906", "\u0907", "\u0908", "\u0909", "\u090A", "\u090B", "\u090F", "\u0910", "\u0913", "\u0911") +
        hinglishRow(2, 'C', "\u0914", "\u0905\u0902", "\u0905\u0903", "\u093E", "\u093F", "\u0940", "\u0941", "\u0942", "\u0947", "\u0948", "\u094B") +
        hinglishRow(2, 'B', "\u094C", "\u0902", "\u0903", "\u094D", "\u0943", "\u0945", "\u0949", "\u093C", "\u0964")

internal data class HinglishDexAnchors(val hiXmlIds: Set<Int>, val ruXmlIds: Set<Int>, val enXmlIds: Set<Int>)
private val resolvedHinglishDexAnchors = AtomicReference<HinglishDexAnchors?>(null)

private val HINGLISH_RETURN_OPCODES = setOf(
    Opcode.RETURN_VOID, Opcode.RETURN, Opcode.RETURN_WIDE, Opcode.RETURN_OBJECT, Opcode.THROW,
)
private val HINGLISH_MOVE_OPCODES = setOf(
    Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16,
    Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16,
)

internal fun resolveHinglishDexAnchors(context: BytecodePatchContext): HinglishDexAnchors {
    var provider: Method? = null
    context.classDefForEach { cls ->
        if (provider == null) {
            provider = cls.methods.firstOrNull { m ->
                !m.gboardIsStatic() && m.gboardContainsAllStrings(
                    "hi-IN", "hi-Latn-IN", "ru-RU", "russian", "qwerty",
                )
            }
        }
    }
    val method = provider ?: failGboardPatch(
        "FAIL-CLOSED: Could not find Gboard IME map method with hi-IN/hi-Latn-IN/ru-RU/russian anchors",
    )
    val hiXmlIds = hinglishResolveLanguageXmlIds(context, method, "hi-IN")
    val ruXmlIds = hinglishResolveLanguageXmlIds(context, method, "ru-RU")
    val enXmlIds = hinglishResolveLanguageXmlIds(context, method, "en-US")
    if (hiXmlIds.isEmpty() || ruXmlIds.isEmpty() || enXmlIds.isEmpty()) {
        failGboardPatch("FAIL-CLOSED: Resolved empty XML anchors (hi-IN=$hiXmlIds, ru-RU=$ruXmlIds, en-US=$enXmlIds)")
    }
    return HinglishDexAnchors(hiXmlIds, ruXmlIds, enXmlIds)
}

private fun hinglishResolveLanguageXmlIds(
    context: BytecodePatchContext,
    provider: Method,
    languageTag: String,
): Set<Int> {
    val insns = provider.gboardInsns()
    for (langIdx in insns.indices) {
        if (insns[langIdx].stringRefOrNull != languageTag) continue
        val (helperClassType, caseId) = hinglishFindNearestSupplierCtor(insns, langIdx) ?: continue
        val helperClass = context.classDefByOrNull(helperClassType) ?: continue
        val ids = hinglishResolveSwitchCaseXmlIds(helperClass, caseId)
        if (ids.isNotEmpty()) return ids
    }
    failGboardPatch("FAIL-CLOSED: Could not resolve switch XML ids for '$languageTag'")
}

private fun hinglishFindNearestSupplierCtor(
    insns: List<Instruction>,
    langIdx: Int,
): Pair<String, Int>? {
    val offsets = ((langIdx - 1) downTo maxOf(0, langIdx - 12)) +
        ((langIdx + 1) until minOf(insns.size, langIdx + 12))
    for (idx in offsets) {
        val insn = insns[idx]
        if (insn.opcode != Opcode.INVOKE_DIRECT && insn.opcode != Opcode.INVOKE_DIRECT_RANGE) continue
        val ref = insn.gboardMethodRefIf(name = "<init>")
            ?.takeIf { it.definingClass != GBOARD_DSL_TYPE_OBJECT } ?: continue
        val intArgPos = ref.parameterTypes.map { it.toString() }.indexOfLast { it == "I" }
        if (intArgPos < 0) continue
        val regs = insn.gboardInvokeRegisters() ?: continue
        val caseReg = regs.getOrNull(1 + intArgPos) ?: continue
        val caseId = hinglishResolveConstForRegister(insns, idx - 1, caseReg) ?: continue
        return ref.definingClass to caseId
    }
    return null
}

private fun hinglishResolveConstForRegister(
    insns: List<Instruction>,
    startIdx: Int,
    reg: Int,
    depth: Int = 0,
): Int? {
    if (depth > 8) return null
    val writerIdx = (startIdx downTo 0).firstOrNull { insns[it].gboardWritesRegister(reg) } ?: return null
    val insn = insns[writerIdx]
    insn.gboardLiteralIntValue()?.let { return it }
    if (insn.opcode in HINGLISH_MOVE_OPCODES) {
        val src = (insn as? TwoRegisterInstruction)?.registerB ?: return null
        return hinglishResolveConstForRegister(insns, writerIdx - 1, src, depth + 1)
    }
    return null
}

private fun hinglishResolveSwitchCaseXmlIds(helperClass: ClassDef, caseId: Int): Set<Int> {
    val targetMethod = helperClass.methods.firstOrNull { m ->
        m.name != "<init>" && m.gboardHasInstruction {
            it.opcode == Opcode.PACKED_SWITCH || it.opcode == Opcode.SPARSE_SWITCH
        }
    } ?: return buildSet {
        for (m in helperClass.methods) {
            if (m.name == "<init>") continue
            m.gboardInsns().forEach { insn ->
                insn.gboardLiteralIntValue()
                    ?.takeIf { (it ushr 16) == HINGLISH_XML_RES_TYPE_HIGH16 }
                    ?.let(::add)
            }
        }
    }
    val insns = targetMethod.gboardInsns()
    val codeAddrs = insns.gboardBuildCodeAddresses()
    val switchIdx = insns.indexOfFirst {
        it.opcode == Opcode.PACKED_SWITCH || it.opcode == Opcode.SPARSE_SWITCH
    }
    val payloadIdx = insns.gboardResolveBranchTargetIndex(codeAddrs, switchIdx)
        ?: failGboardPatch("FAIL-CLOSED: Missing switch payload in ${helperClass.type}->${targetMethod.name}")
    val payload = insns[payloadIdx] as? SwitchPayload
        ?: failGboardPatch("FAIL-CLOSED: Expected SwitchPayload at @$payloadIdx in ${helperClass.type}->${targetMethod.name}")
    val matchedEl = payload.switchElements.firstOrNull { it.key == caseId }
    val startIdx = if (matchedEl != null) {
        val targetAddr = codeAddrs[switchIdx] + matchedEl.offset
        val found = codeAddrs.binarySearch(targetAddr)
        if (found >= 0) found else failGboardPatch(
            "FAIL-CLOSED: Unmapped switch target addr=$targetAddr for case=$caseId in ${helperClass.type}",
        )
    } else {
        switchIdx + 1
    }
    val result = linkedSetOf<Int>()
    val visited = HashSet<Int>()
    var idx = startIdx
    while (idx in insns.indices && visited.add(idx)) {
        val insn = insns[idx]
        when {
            insn.opcode in HINGLISH_RETURN_OPCODES -> break
            insn.gboardIsGoto() -> idx = insns.gboardResolveBranchTargetIndex(codeAddrs, idx) ?: break
            else -> {
                insn.gboardLiteralIntValue()
                    ?.takeIf { (it ushr 16) == HINGLISH_XML_RES_TYPE_HIGH16 }
                    ?.let(result::add)
                idx++
            }
        }
    }
    return result
}

internal val gboardHinglishLayoutBytecodePatch = bytecodePatch(
    description = "Resolve Gboard hi-IN and ru-RU keyboard XML resource anchors for the Hinglish layout and hook the Hindi ZWNJ/ZWJ visibility toggle.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    execute {
        resolvedHinglishDexAnchors.set(resolveHinglishDexAnchors(this))
        installHinglishLayoutHooks(this)
        RamblerPatchStateStore.state(this).hinglishLayoutHooksInstalled = true
    }
}

internal fun installHinglishLayoutHooks(context: BytecodePatchContext) {
    val keyboardCls = context.classDefByOrNull("Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;")
        ?.let(context::mutableClassDefBy)
        ?: failGboardPatch("FAIL-CLOSED: Could not find SoftKeyboardView for Hinglish ZWNJ/ZWJ toggle")
    val onLayout = keyboardCls.methods.singleOrNull { m ->
        m.gboardMatchesSig(name = "onLayout", params = listOf("Z", "I", "I", "I", "I"), returnType = "V")
    }?.takeIf { it.implementation != null }
        ?: failGboardPatch("FAIL-CLOSED: ${keyboardCls.type}->onLayout(ZIIII)V")
    if (!onLayout.gboardHasMethodCall(HINGLISH_LAYOUT_RUNTIME_TYPE, "beforeKeyboardLayout")) {
        onLayout.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $HINGLISH_LAYOUT_RUNTIME_TYPE->beforeKeyboardLayout(Landroid/view/View;)V",
        )
    }
    val rowCls = context.classDefByOrNull("Lcom/google/android/libraries/inputmethod/widgets/ExpandedChildLinearLayout;")
        ?.let(context::mutableClassDefBy)
        ?: failGboardPatch("FAIL-CLOSED: Could not find ExpandedChildLinearLayout for Hinglish ZWNJ/ZWJ toggle")
    val onMeasure = rowCls.methods.singleOrNull { m ->
        m.gboardMatchesSig(name = "onMeasure", params = listOf("I", "I"), returnType = "V")
    }?.takeIf { it.implementation != null }
        ?: failGboardPatch("FAIL-CLOSED: ${rowCls.type}->onMeasure(II)V")
    if (!onMeasure.gboardHasMethodCall(HINGLISH_LAYOUT_RUNTIME_TYPE, "beforeBottomRowMeasure")) {
        onMeasure.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $HINGLISH_LAYOUT_RUNTIME_TYPE->beforeBottomRowMeasure(Landroid/view/View;)V",
        )
    }
}

internal val gboardHinglishLayoutResourcePatch = resourcePatch(
    description = "Inject optional Hinglish Devanagari layout resources and Hindi IME metadata.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardHinglishLayoutBytecodePatch, ramblerSharedSettingsResourcePatch)
    execute {
        RamblerResourceStateStore.markSelected(this, RamblerFeature.HINGLISH_LAYOUT)
        val anchors = resolvedHinglishDexAnchors.getAndSet(null)
            ?: failGboardPatch("FAIL-CLOSED: Hinglish layout DEX anchors were not resolved")
        decode("res/values/public.xml", "res/values/ids.xml", "res/values/strings.xml")

        val idToXmlName = hinglishParsePublicXmlTypeEntries(this["res/values/public.xml", false], "xml")
        val hiCandidatePaths = anchors.hiXmlIds.mapNotNull { idToXmlName[it]?.let { n -> "res/xml/$n.xml" } }
        val ruCandidatePaths = anchors.ruXmlIds.mapNotNull { idToXmlName[it]?.let { n -> "res/xml/$n.xml" } }
        val enCandidatePaths = anchors.enXmlIds.mapNotNull { idToXmlName[it]?.let { n -> "res/xml/$n.xml" } }
        val allCandidates = (hiCandidatePaths + ruCandidatePaths + enCandidatePaths).distinct()
            .ifEmpty { failGboardPatch("FAIL-CLOSED: No XML resource paths matched DEX anchors hi=$anchors") }
        decode(*allCandidates.toTypedArray())

        val (hiImePath, hiGroupRef, hiStockMainDefRef) = hinglishResolveHiImeDetails(hiCandidatePaths)
        val ruMainDefRef = hinglishResolveRuMainDefRef(ruCandidatePaths)
        val enRefs = hinglishResolveEnUsQwertyRefs(enCandidatePaths)
        val hiGroupPath = hinglishXmlRefToResPath(hiGroupRef)
        val hiStockMainDefPath = hinglishXmlRefToResPath(hiStockMainDefRef)
        val ruMainDefPath = hinglishXmlRefToResPath(ruMainDefRef)
        decode(hiGroupPath, hiStockMainDefPath, ruMainDefPath)

        val ruRefs = hinglishParseRuRefs(hinglishParseXmlReadOnly(this[ruMainDefPath, false]))
        decode(*ruRefs.bodyIncludeRefs.map(::hinglishXmlRefToResPath).toTypedArray())
        val bottomPunctRef = ruRefs.bodyIncludeRefs.singleOrNull { ref ->
            val file = this[hinglishXmlRefToResPath(ref), false]
            file.isFile && hinglishParseXmlReadOnly(file).documentElement.let { d ->
                d.childElements("if").any { it.getAttribute("device") == "tablet" } &&
                    d.childElements("else").isNotEmpty()
            }
        } ?: failGboardPatch(
            "FAIL-CLOSED: Expected unique bottom-row punctuation include in Russian main_def (from ${ruRefs.bodyIncludeRefs})",
        )

        val taggedRuRefs = hinglishWriteTaggedRuBodyLayouts(ruRefs)
        val stockHindiBodyLayoutNames = hinglishWriteTaggedStockHindiBodyLayouts(hiStockMainDefPath)

        val ruSoftkeysPath = hinglishXmlRefToResPath(ruRefs.softkeysRef)
        decode(ruSoftkeysPath)
        val softkeyTemplatesRef = hinglishParseXmlReadOnly(this[ruSoftkeysPath, false])
            .documentElement.childElements("include")
            .firstOrNull { it.getAttribute("href").startsWith("@xml/") }?.getAttribute("href")
            ?: failGboardPatch("FAIL-CLOSED: Missing <include href=\"@xml/...\"> in $ruSoftkeysPath")
        val softkeyTemplatesPath = hinglishXmlRefToResPath(softkeyTemplatesRef)
        decode(softkeyTemplatesPath)
        val simpleTemplateIdRef = hinglishFindSimpleAlphabetTemplateIdRef(
            hinglishParseXmlReadOnly(this[softkeyTemplatesPath, false]),
        ) ?: failGboardPatch(
            "FAIL-CLOSED: Could not find simple \$press_data\$ <softkey_template> in $softkeyTemplatesPath",
        )

        val extraGroupRefs = hinglishExtractNonPkKeyboardGroupRefs(
            hinglishParseXmlReadOnly(this[hiGroupPath, false]),
        )
        val helperXmlPaths = hinglishFindConditionalHelperXmls(
            (listOf(ruRefs.basePrimeRef, bottomPunctRef) + extraGroupRefs)
                .map(::hinglishXmlRefToResPath).distinct(),
            hiImePath,
        )
        if (helperXmlPaths.size < HINGLISH_MIN_HELPER_XMLS) {
            failGboardPatch(
                "FAIL-CLOSED: Expected at least $HINGLISH_MIN_HELPER_XMLS Hindi helper XMLs, found ${helperXmlPaths.size}: $helperXmlPaths",
            )
        }
        helperXmlPaths.forEach { path -> document(path).use(::hinglishAppendVariantToConditionalXml) }

        this["res/xml/$HINGLISH_SOFTKEYS_XML_NAME.xml", false]
            .hinglishWriteUtf8WithParents(hinglishBuildSoftkeysXml(softkeyTemplatesRef, simpleTemplateIdRef, HINGLISH_KEYS))
        this["res/xml/$HINGLISH_KEYMAPPING_XML_NAME.xml", false]
            .hinglishWriteUtf8WithParents(hinglishBuildKeymappingXml(HINGLISH_KEYS))
        this["res/xml/$HINGLISH_KEYBOARD_XML_NAME.xml", false]
            .hinglishWriteUtf8WithParents(hinglishBuildKeyboardXml(ruRefs.basePrimeRef, bottomPunctRef, taggedRuRefs))
        this["res/xml/$HINGLISH_ROMAN_GROUP_XML_NAME.xml", false]
            .hinglishWriteUtf8WithParents(hinglishBuildRomanGroupXml(enRefs))

        val idNameToId = hinglishParsePublicXmlTypeEntries(this["res/values/public.xml", false], "id")
            .entries.associate { (k, v) -> v to k }
        val zwnjViewRef = helperXmlPaths.firstNotNullOfOrNull {
            hinglishFindHiZwnjViewIdRef(hinglishParseXmlReadOnly(this[it, false]))
        } ?: failGboardPatch("FAIL-CLOSED: Could not locate Hindi ZWNJ/ZWJ mapping in helper XMLs")
        val zwnjIdName = zwnjViewRef.removePrefix("@id/")
        val resolvedId = idNameToId[zwnjIdName]
        if (resolvedId == null || resolvedId != HINGLISH_DEFAULT_ZWNJ_VIEW_ID) {
            failGboardPatch(
                "FAIL-CLOSED: Expected hi ZWNJ/ZWJ view_id 0x${HINGLISH_DEFAULT_ZWNJ_VIEW_ID.toString(16)}, found $zwnjViewRef (${resolvedId?.let { "0x" + it.toString(16) }})",
            )
        }

        document("res/values/strings.xml").use {
            ensureString(it, HINGLISH_LABEL_KEY, "Hinglish")
            ensureString(it, HINGLISH_ROMAN_LABEL_KEY, "Hinglish (Roman)")
        }
        document("res/values/ids.xml").use {
            ensureIdDeclarations(it, HINGLISH_KEYS.map { k -> k.softkeyIdName } + HINGLISH_BODY_MARKER_ID_NAME)
        }
        PublicXmlManager(this["res/values/public.xml"]).use { publicIds ->
            fun ensurePublic(type: String, name: String) {
                if (!publicIds.idExists(type, name)) publicIds.createPublicId(type, name)
            }
            ensurePublic("string", HINGLISH_LABEL_KEY)
            ensurePublic("string", HINGLISH_ROMAN_LABEL_KEY)
            listOf(
                HINGLISH_SOFTKEYS_XML_NAME,
                HINGLISH_KEYMAPPING_XML_NAME,
                HINGLISH_KEYBOARD_XML_NAME,
                HINGLISH_ROMAN_GROUP_XML_NAME,
            ).forEach { ensurePublic("xml", it) }
            listOf(
                HINGLISH_BODY_TABLET_LAYOUT_NAME,
                HINGLISH_BODY_SPLIT_DUP_LAYOUT_NAME,
                HINGLISH_BODY_SPLIT_NORMAL_LAYOUT_NAME,
                HINGLISH_BODY_PHONE_LAYOUT_NAME,
            ).forEach { ensurePublic("layout", it) }
            stockHindiBodyLayoutNames.forEach { ensurePublic("layout", it) }
            (HINGLISH_KEYS.map { it.softkeyIdName } + HINGLISH_BODY_MARKER_ID_NAME)
                .forEach { ensurePublic("id", it) }
        }
        document(hiImePath).use { hinglishInjectVariantsIntoImeDocument(it, hiGroupRef, enRefs) }
    }
}

@Suppress("unused")
val ramblerHinglishLayoutPatch = bytecodePatch(
    name = "Rambler Hinglish Keyboard Layout",
    description = "Adds an optional Hinglish Devanagari keyboard layout (11-11-9 two-page Shift layout) under Hindi in Gboard's language settings, based on the existing QWERTY key positions. Stays off by default so existing Hindi users keep their stock layout until they explicitly pick Hinglish. Also hides Gboard's stock Hindi ZWNJ/ZWJ key (slot A06) by default on the Hinglish and stock Hindi layouts; an optional toggle under Rambler Enhancements > Dictation behavior restores it.",
    default = true,
) {
    compatibleWith(FORK_COMPATIBILITY_GBOARD)
    dependsOn(
        ramblerSharedExtensionPatch,
        ramblerSharedSettingsResourcePatch,
        gboardHinglishLayoutResourcePatch,
    )
    execute {
        RamblerPatchStateStore.state(this).selectedFeatures.add(RamblerFeature.HINGLISH_LAYOUT)
    }
}

private data class HinglishRuRefs(
    val basePrimeRef: String,
    val softkeysRef: String,
    val bodyIncludeRefs: List<String>,
    val tabletLayoutRef: String,
    val splitDupLayoutRef: String,
    val splitNormalLayoutRef: String,
    val phoneLayoutRef: String,
    val numberRowRef: String,
)

private fun hinglishParseRuRefs(doc: Document): HinglishRuRefs {
    val root = doc.documentElement
    val basePrimeRef = root.childElements("include")
        .firstOrNull { it.getAttribute("href").startsWith("@xml/") }?.getAttribute("href")
        ?: failGboardPatch("FAIL-CLOSED: Missing base prime <include> in Russian main_def XML")
    val kb = root.childElements("keyboard").firstOrNull()
        ?: failGboardPatch("FAIL-CLOSED: Missing <keyboard> in Russian main_def XML")
    val bodyView = kb.childElements("view").firstOrNull { view ->
        view.getAttribute("type") == "body" &&
            view.childElements("softkeys").any { it.getAttribute("href").startsWith("@xml/") }
    } ?: failGboardPatch("FAIL-CLOSED: Missing body <softkeys> view in Russian main_def XML")
    val softkeysRef = bodyView.childElements("softkeys")
        .firstOrNull { it.getAttribute("href").startsWith("@xml/") }?.getAttribute("href")
        ?: failGboardPatch("FAIL-CLOSED: Missing <softkeys href=\"@xml/...\"> in Russian main_def XML")
    val bodyIncludeRefs = bodyView.childElements("include")
        .map { it.getAttribute("href") }.filter { it.startsWith("@xml/") }
    fun Element?.bodyLayout() = this?.childElements("view")
        ?.firstOrNull { it.getAttribute("type") == "body" }?.getAttribute("layout").orEmpty()
    val tabletLayout = kb.childElements("if")
        .firstOrNull { it.getAttribute("device") == "tablet" && it.getAttribute("keyboard_mode") == "normal" }
        .bodyLayout()
    val splitBranch = kb.childElements("else_if")
        .firstOrNull { it.getAttribute("keyboard_mode") == "split" }
    val splitDupLayout = splitBranch?.childElements("if")
        ?.firstOrNull { it.getAttribute("split_with_duplicate_keys") == "true" }.bodyLayout()
    val splitNormalLayout = splitBranch?.childElements("else")?.firstOrNull().bodyLayout()
    val phoneLayout = kb.childElements("else").firstOrNull().bodyLayout()
    val numberRowRef = root.childElements("if")
        .firstOrNull { it.getAttribute("enable_number_row") == "true" }
        ?.childElements("include")?.firstOrNull()?.getAttribute("href").orEmpty()
    val missing = listOf(
        "tablet" to tabletLayout,
        "splitDup" to splitDupLayout,
        "splitNormal" to splitNormalLayout,
        "phone" to phoneLayout,
        "numberRow" to numberRowRef,
    ).filter { it.second.isBlank() }
    if (missing.isNotEmpty()) {
        failGboardPatch("FAIL-CLOSED: Missing Russian layout attributes in main_def: ${missing.map { it.first }}")
    }
    return HinglishRuRefs(
        basePrimeRef = basePrimeRef,
        softkeysRef = softkeysRef,
        bodyIncludeRefs = bodyIncludeRefs,
        tabletLayoutRef = tabletLayout,
        splitDupLayoutRef = splitDupLayout,
        splitNormalLayoutRef = splitNormalLayout,
        phoneLayoutRef = phoneLayout,
        numberRowRef = numberRowRef,
    )
}

private fun hinglishTagBodyLayout(doc: Document) {
    val root = doc.documentElement
    if (root.getAttribute("xmlns:android").isNullOrEmpty()) {
        root.setAttribute("xmlns:android", ANDROID_NS)
    }
    root.setAttributeNS(ANDROID_NS, "android:id", "@id/$HINGLISH_BODY_MARKER_ID_NAME")
}

private fun ResourcePatchContext.hinglishWriteTaggedRuBodyLayouts(refs: HinglishRuRefs): HinglishRuRefs {
    val srcPaths = listOf(
        refs.tabletLayoutRef,
        refs.splitDupLayoutRef,
        refs.splitNormalLayoutRef,
        refs.phoneLayoutRef,
    ).map(::hinglishLayoutRefToResPath).distinct()
    decode(*srcPaths.toTypedArray())
    fun cloneTagged(srcRef: String, dstName: String): String {
        val doc = hinglishParseXmlReadOnly(this[hinglishLayoutRefToResPath(srcRef), false])
        hinglishTagBodyLayout(doc)
        this["res/layout/$dstName.xml", false].hinglishWriteUtf8WithParents(hinglishDocumentToXmlString(doc))
        return "@layout/$dstName"
    }
    return refs.copy(
        tabletLayoutRef = cloneTagged(refs.tabletLayoutRef, HINGLISH_BODY_TABLET_LAYOUT_NAME),
        splitDupLayoutRef = cloneTagged(refs.splitDupLayoutRef, HINGLISH_BODY_SPLIT_DUP_LAYOUT_NAME),
        splitNormalLayoutRef = cloneTagged(refs.splitNormalLayoutRef, HINGLISH_BODY_SPLIT_NORMAL_LAYOUT_NAME),
        phoneLayoutRef = cloneTagged(refs.phoneLayoutRef, HINGLISH_BODY_PHONE_LAYOUT_NAME),
    )
}

private fun ResourcePatchContext.hinglishWriteTaggedStockHindiBodyLayouts(hiMainDefPath: String): List<String> {
    val mainDoc = hinglishParseXmlReadOnly(this[hiMainDefPath, false])
    val layoutRefs = hinglishCollectElementsByTag(mainDoc.documentElement, "view")
        .filter { it.getAttribute("type") == "body" && it.getAttribute("layout").startsWith("@layout/") }
        .map { it.getAttribute("layout") }
        .distinct()
    if (layoutRefs.isEmpty()) {
        failGboardPatch("FAIL-CLOSED: Missing stock Hindi body <view layout=...> in $hiMainDefPath")
    }
    decode(*layoutRefs.map(::hinglishLayoutRefToResPath).toTypedArray())
    val mapping = layoutRefs.mapIndexed { index, ref -> ref to "rambler_hindi_body_$index" }.toMap()
    for ((srcRef, dstName) in mapping) {
        val doc = hinglishParseXmlReadOnly(this[hinglishLayoutRefToResPath(srcRef), false])
        hinglishTagBodyLayout(doc)
        this["res/layout/$dstName.xml", false].hinglishWriteUtf8WithParents(hinglishDocumentToXmlString(doc))
    }
    document(hiMainDefPath).use { doc ->
        hinglishCollectElementsByTag(doc.documentElement, "view").forEach { view ->
            mapping[view.getAttribute("layout")]?.let { view.setAttribute("layout", "@layout/$it") }
        }
    }
    return mapping.values.toList()
}

private fun ResourcePatchContext.hinglishResolveHiImeDetails(candidates: List<String>): Triple<String, String, String> {
    val matches = candidates.mapNotNull { path ->
        val file = this[path, false].takeIf { it.isFile } ?: return@mapNotNull null
        val ime = hinglishParseXmlReadOnly(file).documentElement.childElements("ime")
            .firstOrNull { it.getAttribute("language") == "hi" } ?: return@mapNotNull null
        val inc = ime.childElements("include")
            .firstOrNull { it.getAttribute("variant") == HINGLISH_STOCK_VARIANT } ?: return@mapNotNull null
        val href = inc.getAttribute("href")
        val mainDef = inc.getAttribute("main_def")
        if (href.startsWith("@xml/") && mainDef.startsWith("@xml/")) Triple(path, href, mainDef) else null
    }
    return matches.singleOrNull()
        ?: failGboardPatch("FAIL-CLOSED: Expected unique hi $HINGLISH_STOCK_VARIANT <ime> among $candidates, got $matches")
}

private fun ResourcePatchContext.hinglishResolveRuMainDefRef(candidates: List<String>): String {
    val matches = candidates.mapNotNull { path ->
        val file = this[path, false].takeIf { it.isFile } ?: return@mapNotNull null
        hinglishParseXmlReadOnly(file).documentElement.childElements("ime")
            .firstOrNull { it.getAttribute("language").let { l -> l == "ru" || l == "ru-RU" } }
            ?.childElements("include")
            ?.firstOrNull { it.getAttribute("variant") == "russian" }
            ?.getAttribute("main_def")?.takeIf { it.startsWith("@xml/") }
    }
    return matches.distinct().singleOrNull()
        ?: failGboardPatch("FAIL-CLOSED: Expected unique russian main_def among $candidates, got $matches")
}

private data class HinglishEnRefs(
    val langDefRef: String,
    val mainDefRef: String,
    val layoutThemeIncRef: String,
    val nonPrimeIncRef: String,
)

private fun ResourcePatchContext.hinglishResolveEnUsQwertyRefs(enCandidates: List<String>): HinglishEnRefs {
    val decodable = listDecodableFiles("res/xml/").toHashSet()
    var fallback: HinglishEnRefs? = null
    for (path in enCandidates) {
        val file = this[path, false].takeIf { it.isFile } ?: continue
        val includes = hinglishParseXmlReadOnly(file).documentElement.childElements("ime")
            .firstOrNull { it.getAttribute("language") == "en-US" }
            ?.childElements("include").orEmpty()
        for (inc in includes) {
            val incVariant = inc.getAttribute("variant")
            if (incVariant.isNotEmpty() && incVariant != "qwerty") continue
            var langDef = inc.getAttribute("lang_def").takeIf { it.startsWith("@xml/") }
            var mainDef = inc.getAttribute("main_def").takeIf { it.startsWith("@xml/") }
            var layoutThemeInc: String? = null
            var nonPrimeInc: String? = null
            var groupIsQwerty = incVariant == "qwerty"
            val href = inc.getAttribute("href").takeIf { it.startsWith("@xml/") }
            if (href != null) {
                val grpPath = hinglishXmlRefToResPath(href)
                val grpFile = this[grpPath, false].takeIf { it.isFile } ?: run {
                    if (grpPath in decodable) decode(grpPath)
                    this[grpPath, false].takeIf { it.isFile }
                }
                val grpRoot = grpFile?.let { hinglishParseXmlReadOnly(it).documentElement }
                if (grpRoot != null) {
                    val kbdGroup = grpRoot.childElements("keyboard_group").firstOrNull { it.getAttribute("variant") == "qwerty" }
                        ?: grpRoot.childElements("keyboard_group").firstOrNull()
                    if (kbdGroup != null) {
                        if (kbdGroup.getAttribute("variant") == "qwerty") groupIsQwerty = true
                        val children = kbdGroup.childElements()
                        val kbdIdx = children.indexOfFirst { it.tagName == "keyboard" && it.getAttribute("type") == "prime" }
                        val grpIncludes = children.mapIndexedNotNull { idx, el ->
                            if (el.tagName == "include") idx to el else null
                        }
                        layoutThemeInc = grpIncludes.firstOrNull { (_, el) -> el.getAttribute("support_a11y_keyboard") == "true" }
                            ?.second?.getAttribute("href")?.takeIf { it.startsWith("@xml/") }
                            ?: grpIncludes.firstOrNull { (idx, _) -> kbdIdx < 0 || idx < kbdIdx }
                                ?.second?.getAttribute("href")?.takeIf { it.startsWith("@xml/") }
                        nonPrimeInc = grpIncludes.firstOrNull { (idx, el) ->
                            !el.hasAttribute("support_a11y_keyboard") && (kbdIdx < 0 || idx > kbdIdx)
                        }?.second?.getAttribute("href")?.takeIf { it.startsWith("@xml/") }
                            ?: grpIncludes.lastOrNull { (_, el) -> !el.hasAttribute("support_a11y_keyboard") }
                                ?.second?.getAttribute("href")?.takeIf { it.startsWith("@xml/") }
                    }
                    if (langDef == null) {
                        langDef = grpRoot.getAttribute("lang_def").takeIf { it.startsWith("@xml/") }
                            ?: hinglishCollectElementsByTag(grpRoot, "keyboard")
                                .firstOrNull { it.getAttribute("type") == "prime" }
                                ?.getAttribute("def")?.takeIf { it.startsWith("@xml/") }
                    }
                    if (mainDef == null) {
                        mainDef = grpRoot.getAttribute("main_def").takeIf { it.startsWith("@xml/") }
                            ?: hinglishCollectElementsByTag(grpRoot, "keyboard")
                                .firstOrNull { it.getAttribute("type") == "prime" }
                                ?.childElements("merge")?.firstOrNull()
                                ?.getAttribute("def")?.takeIf { it.startsWith("@xml/") }
                    }
                }
            }
            if (langDef != null && mainDef != null && layoutThemeInc != null && nonPrimeInc != null) {
                val refs = HinglishEnRefs(langDef, mainDef, layoutThemeInc, nonPrimeInc)
                if (groupIsQwerty) return refs
                if (fallback == null) fallback = refs
            }
        }
    }
    return fallback ?: failGboardPatch(
        "FAIL-CLOSED: Could not resolve en-US QWERTY refs (lang_def/main_def/layoutThemeInc/nonPrimeInc) from $enCandidates",
    )
}

private fun hinglishFindSimpleAlphabetTemplateIdRef(templatesDoc: Document): String? =
    hinglishCollectElementsByTag(templatesDoc.documentElement, "softkey_template").singleOrNull { tmpl ->
        val pressAction = tmpl.childElements("action").singleOrNull() ?: return@singleOrNull false
        pressAction.getAttribute("type") == "PRESS" &&
            pressAction.getAttribute("data") == "\$press_data$" &&
            !pressAction.hasAttribute("popup_layout") &&
            tmpl.childElements("label").any { it.getAttribute("value") == "\$press_data$" }
    }?.getAttribute("id")?.takeIf { it.startsWith("@id/") }

private fun hinglishExtractNonPkKeyboardGroupRefs(groupDoc: Document): List<String> = buildList {
    val root = groupDoc.documentElement
    root.getAttribute("non_prime_def").takeIf { it.startsWith("@xml/") }?.let(::add)
    fun walk(el: Element) {
        if (hinglishIsPkSimulatorBranch(el)) return
        if (el.tagName == "include") {
            el.getAttribute("href").takeIf { it.startsWith("@xml/") }?.let(::add)
        }
        el.childElements().forEach(::walk)
    }
    walk(root)
}.distinct()

private fun hinglishIsPkSimulatorBranch(el: Element): Boolean =
    (el.tagName == "if" || el.tagName == "else_if") &&
        el.getAttribute("enable_pk_simulator") == "true"

private fun hinglishDocHasHindiVariant(doc: Document): Boolean {
    fun visit(el: Element): Boolean {
        if (el.tagName in setOf("if", "else_if", "cond")) {
            val tokens = el.getAttribute("variant").split('|')
            if ("hindi" in tokens || HINGLISH_STOCK_VARIANT in tokens) return true
        }
        for (child in el.childElements()) if (visit(child)) return true
        return false
    }
    return visit(doc.documentElement)
}

private fun hinglishFindHiZwnjViewIdRef(doc: Document): String? {
    fun visit(el: Element): String? {
        if (el.tagName in setOf("if", "else_if", "cond") &&
            el.getAttribute("language") == HINGLISH_LANGUAGE_TAG
        ) {
            val tokens = el.getAttribute("variant").split('|')
            if ("hindi" in tokens || HINGLISH_STOCK_VARIANT in tokens) {
                val mapping = hinglishCollectElementsByTag(el, "mapping").singleOrNull()
                val viewId = mapping?.getAttribute("view_id")?.takeIf { it.startsWith("@id/") }
                if (viewId != null) return viewId
            }
        }
        for (child in el.childElements()) visit(child)?.let { return it }
        return null
    }
    return visit(doc.documentElement)
}

private fun ResourcePatchContext.hinglishFindConditionalHelperXmls(
    seedPaths: List<String>,
    excludePath: String,
): List<String> {
    val decodable = listDecodableFiles("res/xml/").toHashSet()
    val visited = HashSet<String>()
    val queue = ArrayDeque<String>()
    val matched = mutableListOf<String>()
    seedPaths.filter { it != excludePath && visited.add(it) }.forEach(queue::addLast)
    while (queue.isNotEmpty()) {
        val batch = buildList { while (queue.isNotEmpty() && size < 64) add(queue.removeFirst()) }
        batch.filter { it in decodable }.takeIf { it.isNotEmpty() }?.let { decode(*it.toTypedArray()) }
        for (path in batch) {
            val file = this[path, false].takeIf { it.isFile } ?: continue
            val doc = hinglishParseXmlReadOnly(file)
            if (hinglishDocHasHindiVariant(doc)) matched.add(path)
            fun harvest(el: Element) {
                if (hinglishIsPkSimulatorBranch(el)) return
                for (i in 0 until el.attributes.length) {
                    el.attributes.item(i).nodeValue?.takeIf { it.startsWith("@xml/") }
                        ?.let(::hinglishXmlRefToResPath)
                        ?.takeIf { it != excludePath && visited.add(it) }?.let(queue::addLast)
                }
                el.childElements().forEach(::harvest)
            }
            harvest(doc.documentElement)
        }
    }
    return matched.sorted()
}

private fun hinglishAppendVariantToConditionalXml(doc: Document): Int {
    var updated = 0
    fun visit(el: Element) {
        if (el.tagName in setOf("if", "else_if", "cond")) {
            val variantAttr = el.getAttribute("variant")
            if (variantAttr.isNotEmpty()) {
                val variants = variantAttr.split('|')
                if (("hindi" in variants || HINGLISH_STOCK_VARIANT in variants) &&
                    HINGLISH_VARIANT_NAME !in variants
                ) {
                    el.setAttribute("variant", "$variantAttr|$HINGLISH_VARIANT_NAME")
                    updated++
                }
            }
        }
        el.childElements().forEach(::visit)
    }
    visit(doc.documentElement)
    return updated
}

private fun hinglishBuildSoftkeysXml(
    templatesHref: String,
    simpleTemplateIdRef: String,
    keys: List<HinglishKeySpec>,
): String = buildString {
    append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<framework>\n  <include href=\"")
    append(hinglishEscapeXmlAttr(templatesHref))
    append("\" />\n  <softkeys>\n    <softkey_list splitter=\",\" template_id=\"")
    append(hinglishEscapeXmlAttr(simpleTemplateIdRef))
    append("\">\n")
    for (k in keys) {
        append("      <softkey id=\"@id/${k.softkeyIdName}\" press_data=\"")
        append(hinglishEscapeXmlAttr(k.pressData))
        append("\"")
        k.pressIntent?.let { append(" press_intent=\"${hinglishEscapeXmlAttr(it)}\"") }
        append(" />\n")
    }
    append("    </softkey_list>\n  </softkeys>\n</framework>\n")
}

private fun hinglishBuildKeymappingXml(keys: List<HinglishKeySpec>): String = buildString {
    fun appendMappings(pageKeys: List<HinglishKeySpec>) {
        for (k in pageKeys) {
            append("    <mapping key_id=\"@id/${k.softkeyIdName}\" view_id=\"@id/${k.viewId}\" />\n")
            k.dupViewId?.let {
                append("    <mapping key_id=\"@id/${k.softkeyIdName}\" view_id=\"@id/$it\" />\n")
            }
        }
    }
    append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<framework>\n  <key_mapping>\n")
    appendMappings(keys.filter { it.page == 1 })
    append("  </key_mapping>\n  <key_mapping state=\"SHIFT,CAPS\">\n")
    appendMappings(keys.filter { it.page == 2 })
    append("  </key_mapping>\n</framework>\n")
}

private fun hinglishBuildKeyboardXml(
    basePrimeKeyboardRef: String,
    bottomPunctRef: String,
    ruRefs: HinglishRuRefs,
): String = """
    <?xml version="1.0" encoding="utf-8"?>
    <framework>
      <include href="${hinglishEscapeXmlAttr(basePrimeKeyboardRef)}" />
      <keyboard>
        <if device="tablet" device_size="large" keyboard_mode="normal">
          <view layout="${hinglishEscapeXmlAttr(ruRefs.tabletLayoutRef)}" type="body" />
        </if>
        <else_if keyboard_mode="split">
          <if split_with_duplicate_keys="true">
            <view layout="${hinglishEscapeXmlAttr(ruRefs.splitDupLayoutRef)}" type="body" />
          </if>
          <else>
            <view layout="${hinglishEscapeXmlAttr(ruRefs.splitNormalLayoutRef)}" type="body" />
          </else>
        </else_if>
        <else>
          <view layout="${hinglishEscapeXmlAttr(ruRefs.phoneLayoutRef)}" type="body" />
        </else>
        <view type="body">
          <softkeys href="@xml/$HINGLISH_SOFTKEYS_XML_NAME" />
          <include href="@xml/$HINGLISH_KEYMAPPING_XML_NAME" />
          <include href="${hinglishEscapeXmlAttr(bottomPunctRef)}" />
        </view>
      </keyboard>
      <if enable_number_row="true">
        <include href="${hinglishEscapeXmlAttr(ruRefs.numberRowRef)}" />
      </if>
    </framework>
""".trimIndent() + "\n"

private fun hinglishBuildRomanGroupXml(refs: HinglishEnRefs): String = """
    <?xml version="1.0" encoding="utf-8"?>
    <framework lang_def="" main_def="" pk_language_tag="" pk_layout_type="" variant="" variant_label="" variant_name_mandatory="true">
      <keyboard_group pk_language_tag="{pk_language_tag}" pk_layout_type="{pk_layout_type}" supports_one_handed_mode="true" supports_split_mode="true" variant="{variant}" variant_label="{variant_label}" variant_name_mandatory="{variant_name_mandatory}">
        <include href="${hinglishEscapeXmlAttr(refs.layoutThemeIncRef)}" support_a11y_keyboard="true" />
        <keyboard def="${hinglishEscapeXmlAttr(refs.langDefRef)}" type="prime">
          <merge def="${hinglishEscapeXmlAttr(refs.mainDefRef)}" />
        </keyboard>
        <include href="${hinglishEscapeXmlAttr(refs.nonPrimeIncRef)}" />
      </keyboard_group>
    </framework>
""".trimIndent() + "\n"

private fun hinglishInjectVariantsIntoImeDocument(
    imeDoc: Document,
    hiKeyboardGroupRef: String,
    enRefs: HinglishEnRefs,
): Int {
    val ime = imeDoc.documentElement.childElements("ime")
        .firstOrNull { it.getAttribute("language") == "hi" }
        ?: failGboardPatch("FAIL-CLOSED: Missing <ime language=\"hi\"> in IME document")
    val existingVariants = ime.childElements("include").map { it.getAttribute("variant") }.toHashSet()
    val stockInclude = ime.childElements("include")
        .firstOrNull { it.getAttribute("variant") == HINGLISH_STOCK_VARIANT }
        ?: failGboardPatch("FAIL-CLOSED: Missing stock $HINGLISH_STOCK_VARIANT <include> in hi IME document")
    var insertAfter = stockInclude
    var added = 0
    fun addInclude(variant: String, build: Element.() -> Unit) {
        if (variant in existingVariants) return
        val el = imeDoc.createElement("include").apply(build)
        insertAfter.nextSibling?.let { ime.insertBefore(el, it) } ?: ime.appendChild(el)
        insertAfter = el
        added++
    }
    addInclude(HINGLISH_VARIANT_NAME) {
        setAttribute("href", hiKeyboardGroupRef)
        setAttribute("main_def", "@xml/$HINGLISH_KEYBOARD_XML_NAME")
        setAttribute("pk_language_tag", "hi-Deva-IN")
        setAttribute("pk_layout_type", "extended")
        setAttribute("variant", HINGLISH_VARIANT_NAME)
        setAttribute("variant_label", "@string/$HINGLISH_LABEL_KEY")
    }
    addInclude(HINGLISH_ROMAN_VARIANT_NAME) {
        setAttribute("href", "@xml/$HINGLISH_ROMAN_GROUP_XML_NAME")
        setAttribute("lang_def", enRefs.langDefRef)
        setAttribute("main_def", enRefs.mainDefRef)
        setAttribute("pk_language_tag", "hi-Latn-IN")
        setAttribute("pk_layout_type", "qwerty")
        setAttribute("variant", HINGLISH_ROMAN_VARIANT_NAME)
        setAttribute("variant_label", "@string/$HINGLISH_ROMAN_LABEL_KEY")
    }
    return added
}

private fun File.hinglishWriteUtf8WithParents(text: String) {
    parentFile?.let { check(it.isDirectory || it.mkdirs()) { "Cannot create parent directory for $this" } }
    writeText(text, Charsets.UTF_8)
}

private fun hinglishLayoutRefToResPath(ref: String): String {
    require(ref.startsWith("@layout/")) { "Expected @layout/ reference, got $ref" }
    return "res/layout/${ref.removePrefix("@layout/")}.xml"
}

private fun hinglishXmlRefToResPath(ref: String): String {
    require(ref.startsWith("@xml/")) { "Expected @xml/ reference, got $ref" }
    return "res/xml/${ref.removePrefix("@xml/")}.xml"
}

private fun hinglishParseXmlReadOnly(xmlFile: File): Document {
    check(xmlFile.isFile) { "FAIL-CLOSED: Missing decoded $xmlFile" }
    return DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xmlFile)
}

private fun hinglishParsePublicXmlTypeEntries(publicFile: File, targetType: String): Map<Int, String> =
    hinglishParseXmlReadOnly(publicFile).documentElement.childElements("public").mapNotNull { el ->
        if (el.getAttribute("type") != targetType) return@mapNotNull null
        val name = el.getAttribute("name")
        val rawId = el.getAttribute("id")
        if (name.isNotBlank() && rawId.startsWith("0x")) {
            rawId.removePrefix("0x").toLong(16).toInt() to name
        } else {
            null
        }
    }.toMap()

private fun ensureIdDeclarations(idsDoc: Document, idNames: Collection<String>) {
    val root = idsDoc.documentElement
    val existing = root.childElements().mapNotNull {
        it.getAttribute("name").takeIf(String::isNotBlank)
    }.toHashSet()
    for (name in idNames) {
        if (existing.add(name)) {
            root.appendChild(idsDoc.createElement("id").apply { setAttribute("name", name) })
        }
    }
}

private fun hinglishCollectElementsByTag(root: Element, tagName: String): List<Element> = buildList {
    fun walk(el: Element) {
        if (el.tagName == tagName) add(el)
        el.childElements().forEach(::walk)
    }
    walk(root)
}

private fun hinglishEscapeXmlAttr(value: String): String = buildString(value.length) {
    for (ch in value) when (ch) {
        '&' -> append("&amp;")
        '<' -> append("&lt;")
        '>' -> append("&gt;")
        '"' -> append("&quot;")
        else -> append(ch)
    }
}

private fun hinglishDocumentToXmlString(doc: Document): String = StringWriter().also { sw ->
    TransformerFactory.newInstance().newTransformer()
        .apply { setOutputProperty(OutputKeys.ENCODING, "UTF-8") }
        .transform(DOMSource(doc), StreamResult(sw))
}.toString()
