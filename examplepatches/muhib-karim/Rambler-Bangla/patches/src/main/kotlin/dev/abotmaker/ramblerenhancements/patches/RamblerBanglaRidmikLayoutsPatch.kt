/*
 * Rambler Bangla - Avro Phonetic & Ridmik-style Bangla layouts patch for Gboard.
 *
 * Adds four opt-in layouts under Gboard Settings → Languages → Bangla (Bangladesh):
 *   - Avro (অভ্র) — deterministic OmicronLab Avro Phonetic 5 + smart suggestions
 *   - Probhat (প্রভাত) — OpenBangla GPL-3.0 fixed layout
 *   - Jatiya (2018) / জাতীয় (২০১৮) — classic UniJoy (m17n LGPL-2.1+) layout
 *   - Jatiya (জাতীয়) — OpenBangla GPL-3.0 National BDS 1738 layout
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
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.concurrent.atomic.AtomicReference
import org.w3c.dom.Document
import org.w3c.dom.Element

internal const val RIDMIK_AVRO_VARIANT = "bengali_avro"
internal const val RIDMIK_PROBHAT_VARIANT = "bengali_probhat"
internal const val RIDMIK_JATIYA_2018_VARIANT = "bengali_jatiya_2018"
internal const val RIDMIK_JATIYA_VARIANT = "bengali_jatiya"

internal val RIDMIK_FIXED_VARIANTS = listOf(RIDMIK_PROBHAT_VARIANT, RIDMIK_JATIYA_2018_VARIANT, RIDMIK_JATIYA_VARIANT)
internal val RIDMIK_ALL_VARIANTS = listOf(RIDMIK_AVRO_VARIANT) + RIDMIK_FIXED_VARIANTS

internal const val RIDMIK_AVRO_LABEL_KEY = "rambler_layout_avro"
internal const val RIDMIK_PROBHAT_LABEL_KEY = "rambler_layout_probhat"
internal const val RIDMIK_JATIYA_2018_LABEL_KEY = "rambler_layout_jatiya_2018"
internal const val RIDMIK_JATIYA_LABEL_KEY = "rambler_layout_jatiya"

internal const val RIDMIK_AVRO_GROUP_XML = "rambler_keyboard_group_bn_avro"
internal const val RIDMIK_FIXED_GROUP_XML = "rambler_keyboard_group_bn_fixed"

internal const val RIDMIK_BODY_TABLET_LAYOUT = "rambler_ridmik_body_tablet"
internal const val RIDMIK_BODY_SPLIT_DUP_LAYOUT = "rambler_ridmik_body_split_dup"
internal const val RIDMIK_BODY_SPLIT_NORMAL_LAYOUT = "rambler_ridmik_body_split_normal"
internal const val RIDMIK_BODY_PHONE_LAYOUT = "rambler_ridmik_body_phone"

internal const val RIDMIK_IME_RUNTIME_TYPE = "Ldev/abotmaker/ramblerenhancements/RamblerRidmikImeRuntime;"
private const val TYPE_LATIN_IME = "Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;"
private const val TYPE_KEYBOARD_GROUP_DEF = "Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;"
private const val TYPE_IME_DEF = "Lcom/google/android/libraries/inputmethod/metadata/ImeDef;"
private const val MIN_RIDMIK_HELPER_XMLS = 5

internal data class RidmikLayoutSpec(
    val variant: String,
    val labelKey: String,
    val labelEn: String,
    val labelBn: String,
    val softkeysXml: String,
    val keymappingXml: String,
    val keyboardXml: String,
    val keys: List<AkkhorKeySpec>,
)

private val RIDMIK_DUP_VIEWS = mapOf("D06" to "D06_dup", "C06" to "C06_dup", "B05" to "B05_dup")
private fun ridmikRow(prefix: String, page: Int, row: Char, vararg chars: String): List<AkkhorKeySpec> = chars.mapIndexed { i, ch ->
    val vid = "$row${(i + 1).toString().padStart(2, '0')}"
    AkkhorKeySpec(page, vid, RIDMIK_DUP_VIEWS[vid], "rambler_${prefix}_p${page}_${vid.lowercase()}", ch, if (ch == "\u0964") "COMMIT" else null)
}

/** OpenBangla GPL-3.0 Probhat layout adapted to Gboard's 11-11-9 two-page mobile grid. */
internal val PROBHAT_KEYS: List<AkkhorKeySpec> =
    ridmikRow("probhat", 1, 'D', "\u09A6", "\u09C2", "\u09C0", "\u09B0", "\u099F", "\u098F", "\u09C1", "\u09BF", "\u0993", "\u09AA", "\u09C7") +
        ridmikRow("probhat", 1, 'C', "\u09BE", "\u09B8", "\u09A1", "\u09A4", "\u0997", "\u09B9", "\u099C", "\u0995", "\u09B2", "\u09CB", "\u09CD") +
        ridmikRow("probhat", 1, 'B', "\u09AF\u09BC", "\u09B6", "\u099A", "\u0986", "\u09AC", "\u09A8", "\u09AE", "\u0964", "\u09C3") +
        ridmikRow("probhat", 2, 'D', "\u09A7", "\u098A", "\u0988", "\u09A1\u09BC", "\u09A0", "\u0990", "\u0989", "\u0987", "\u0994", "\u09AB", "\u09C8") +
        ridmikRow("probhat", 2, 'C', "\u0985", "\u09B7", "\u09A2", "\u09A5", "\u0998", "\u0983", "\u099D", "\u0996", "\u0982", "\u09CC", "\u0981") +
        ridmikRow("probhat", 2, 'B', "\u09AF", "\u09A2\u09BC", "\u099B", "\u098B", "\u09AD", "\u09A3", "\u0999", "\u09CE", "\u09F3")

/** Official m17n bn-unijoy.mim (LGPL-2.1+) Jatiya (2018) / UniJoy layout on Gboard's 11-11-9 grid. */
internal val JATIYA_2018_KEYS: List<AkkhorKeySpec> =
    ridmikRow("jatiya18", 1, 'D', "\u0999", "\u09AF", "\u09A1", "\u09AA", "\u099F", "\u099A", "\u099C", "\u09B9", "\u0997", "\u09A1\u09BC", "\u09CE") +
        ridmikRow("jatiya18", 1, 'C', "\u09C3", "\u09C1", "\u09BF", "\u09BE", "\u09CD", "\u09AC", "\u0995", "\u09A4", "\u09A6", "\u0981", "\u0983") +
        ridmikRow("jatiya18", 1, 'B', "\u09CD\u09B0", "\u09CB", "\u09C7", "\u09B0", "\u09A8", "\u09B8", "\u09AE", "\u0964", "\u0982") +
        ridmikRow("jatiya18", 2, 'D', "\u0982", "\u09AF\u09BC", "\u09A2", "\u09AB", "\u09A0", "\u099B", "\u099D", "\u099E", "\u0998", "\u09A2\u09BC", "\u0983") +
        ridmikRow("jatiya18", 2, 'C', "\u09B0\u09CD", "\u09C2", "\u09C0", "\u0985", "\u0964", "\u09AD", "\u0996", "\u09A5", "\u09A7", "\u09D7", "\u09CE") +
        ridmikRow("jatiya18", 2, 'B', "\u09CD\u09AF", "\u09CC", "\u09C8", "\u09B2", "\u09A3", "\u09B7", "\u09B6", "\u09F3", "\u0981")

/** OpenBangla GPL-3.0 National (Jatiya BDS 1738) layout on Gboard's 11-11-9 grid. */
internal val JATIYA_KEYS: List<AkkhorKeySpec> =
    ridmikRow("jatiya", 1, 'D', "\u0999", "\u09AF", "\u09A1", "\u09AA", "\u099F", "\u099A", "\u099C", "\u09B9", "\u0997", "\u09A1\u09BC", "\u09CE") +
        ridmikRow("jatiya", 1, 'C', "\u09C3", "\u09C1", "\u09BF", "\u09AC", "\u09CD", "\u09BE", "\u0995", "\u09A4", "\u09A6", "\u0981", "\u0983") +
        ridmikRow("jatiya", 1, 'B', "\u0981", "\u09CB", "\u09C7", "\u09B0", "\u09A8", "\u09B8", "\u09AE", "\u0964", "\u0982") +
        ridmikRow("jatiya", 2, 'D', "\u0982", "\u09AF\u09BC", "\u09A2", "\u09AB", "\u09A0", "\u099B", "\u099D", "\u099E", "\u0998", "\u09A2\u09BC", "\u0983") +
        ridmikRow("jatiya", 2, 'C', "\u09D7", "\u09C2", "\u09C0", "\u09AD", "\u0964", "\u0985", "\u0996", "\u09A5", "\u09A7", "\u09B0\u09CD", "\u09CE") +
        ridmikRow("jatiya", 2, 'B', "\u0983", "\u09CC", "\u09C8", "\u09B2", "\u09A3", "\u09B7", "\u09B6", "\u09F3", "\u0981")

internal val RIDMIK_FIXED_LAYOUTS: List<RidmikLayoutSpec> = listOf(
    RidmikLayoutSpec(
        variant = RIDMIK_PROBHAT_VARIANT, labelKey = RIDMIK_PROBHAT_LABEL_KEY,
        labelEn = "Probhat", labelBn = "\u09AA\u09CD\u09B0\u09AD\u09BE\u09A4",
        softkeysXml = "rambler_softkeys_bn_probhat", keymappingXml = "rambler_keymapping_bn_probhat",
        keyboardXml = "rambler_keyboard_bn_probhat", keys = PROBHAT_KEYS,
    ),
    RidmikLayoutSpec(
        variant = RIDMIK_JATIYA_2018_VARIANT, labelKey = RIDMIK_JATIYA_2018_LABEL_KEY,
        labelEn = "Jatiya (2018)", labelBn = "\u099C\u09BE\u09A4\u09C0\u09AF\u09BC (\u09E8\u09E6\u09E7\u09EE)",
        softkeysXml = "rambler_softkeys_bn_jatiya_2018", keymappingXml = "rambler_keymapping_bn_jatiya_2018",
        keyboardXml = "rambler_keyboard_bn_jatiya_2018", keys = JATIYA_2018_KEYS,
    ),
    RidmikLayoutSpec(
        variant = RIDMIK_JATIYA_VARIANT, labelKey = RIDMIK_JATIYA_LABEL_KEY,
        labelEn = "Jatiya", labelBn = "\u099C\u09BE\u09A4\u09C0\u09AF\u09BC",
        softkeysXml = "rambler_softkeys_bn_jatiya", keymappingXml = "rambler_keymapping_bn_jatiya",
        keyboardXml = "rambler_keyboard_bn_jatiya", keys = JATIYA_KEYS,
    ),
)

internal data class RidmikDexAnchors(
    val bnBdXmlIds: Set<Int>,
    val ruRuXmlIds: Set<Int>,
    val enUsXmlIds: Set<Int>,
)

internal data class EnUsQwertyRefs(
    val langDefRef: String,
    val mainDefRef: String,
    val layoutThemeIncRef: String,
    val nonPrimeIncRef: String,
)

internal data class RidmikImeTargets(
    val imeContextField: String,
    val imeDelegateField: String,
    val imeDefField: String,
    val imeEditorInfoField: String,
    val imeDefGroupField: String,
    val kbdGroupVariantField: String,
    val kbdTypeNameField: String,
    val delegateSetComposing: String,
    val delegateCommitText: String,
    val delegateFinishComposing: String,
    val delegateTextCandidatesUpdated: String,
    val delegateAppendCandidates: String,
    val delegateBeforeCursor: String,
    val delegateAfterCursor: String,
    val delegateReplaceText: String,
)

private val resolvedRidmikDexAnchors = AtomicReference<RidmikDexAnchors?>(null)

internal fun resolveRidmikDexAnchors(context: BytecodePatchContext): RidmikDexAnchors {
    val provider = RamblerDynamicResolver.dexIndex(context).classesWithAllStrings("bn-BD", "bengali_bangladesh", "ru-RU", "russian")
        .firstNotNullOfOrNull { cls -> cls.methods.firstOrNull { !it.isStatic && it.containsAllStrings("bn-BD", "bengali_bangladesh", "ru-RU", "russian") } }
        ?: failPatch("FAIL-CLOSED: Could not find Gboard IME map method with bn-BD/ru-RU/en-US anchors")
    val bnBd = resolveLanguageXmlIds(context, provider, "bn-BD", "bengali_bangladesh")
    val ruRu = resolveLanguageXmlIds(context, provider, "ru-RU", "russian")
    val enUs = resolveLanguageXmlIds(context, provider, "en-US", "qwerty")
    if (bnBd.isEmpty() || ruRu.isEmpty() || enUs.isEmpty()) {
        failPatch("FAIL-CLOSED: Empty Ridmik XML anchors (bn-BD=$bnBd, ru-RU=$ruRu, en-US=$enUs)")
    }
    return RidmikDexAnchors(bnBd, ruRu, enUs)
}

internal fun resolveRidmikImeTargets(context: BytecodePatchContext): RidmikImeTargets {
    val dex = RamblerDynamicResolver.dexIndex(context)
    return resolveRidmikImeTargets(dex.byType, dex.allClasses)
}

internal fun resolveRidmikImeTargets(byType: Map<String, ClassDef>, allClasses: List<ClassDef>): RidmikImeTargets {
    val latinDef = byType[TYPE_LATIN_IME]
        ?: failPatch("FAIL-CLOSED: Missing $TYPE_LATIN_IME for Avro/Ridmik layouts")
    val abstractType = latinDef.superclass ?: failPatch("FAIL-CLOSED: $TYPE_LATIN_IME has no superclass")
    val abstractDef = byType[abstractType]
        ?: failPatch("FAIL-CLOSED: Missing AbstractIme class $abstractType")
    val ctxField = abstractDef.instanceFields.singleOrNull { it.type == TYPE_CONTEXT }?.name
        ?: failPatch("FAIL-CLOSED: Ambiguous Context field on $abstractType")
    val editorField = abstractDef.instanceFields.singleOrNull { it.type == TYPE_EDITOR_INFO }?.name
        ?: failPatch("FAIL-CLOSED: Ambiguous EditorInfo field on $abstractType")
    val imeDefField = abstractDef.instanceFields.singleOrNull { it.type == TYPE_IME_DEF }?.name
        ?: failPatch("FAIL-CLOSED: Ambiguous ImeDef field on $abstractType")
    // AbstractIme owns two IImeDelegate fields (D, E); traverse superinterfaces because gc(III)Lpdx;
    // is declared on a superinterface (Loxj;) of IImeDelegate (Loxk;) in Gboard 18.5.4.
    fun interfaceHasMethod(startType: String, pred: (com.android.tools.smali.dexlib2.iface.Method) -> Boolean): Boolean {
        val visited = HashSet<String>()
        val queue = ArrayDeque<String>()
        queue.addLast(startType)
        while (queue.isNotEmpty()) {
            val t = queue.removeFirst()
            if (!visited.add(t)) continue
            val cls = byType[t] ?: continue
            if (cls.methods.any(pred)) return true
            cls.interfaces.forEach(queue::addLast)
            cls.superclass?.let(queue::addLast)
        }
        return false
    }
    val delegateFields = abstractDef.instanceFields.filter { f ->
        val fCls = byType[f.type] ?: return@filter false
        fCls.interfaces.isNotEmpty() && interfaceHasMethod(f.type) {
            it.matchesSig(params = listOf("I", "I", "I"), returnType = "Lpdx;") ||
                (it.parameterTypes.size == 3 && it.returnType.startsWith("L"))
        }
    }
    val delegateField = delegateFields.firstOrNull { it.name == "D" }?.name
        ?: delegateFields.firstOrNull()?.name
        ?: failPatch("FAIL-CLOSED: Could not find IImeDelegate field on $abstractType")
    val delegateIfaceType = abstractDef.instanceFields.first { it.name == delegateField }.type
    val imeDefCls = byType[TYPE_IME_DEF] ?: failPatch("FAIL-CLOSED: Missing $TYPE_IME_DEF")
    val grpField = imeDefCls.instanceFields.singleOrNull { it.type == TYPE_KEYBOARD_GROUP_DEF }?.name
        ?: failPatch("FAIL-CLOSED: Missing KeyboardGroupDef field on $TYPE_IME_DEF")
    val grpCls = byType[TYPE_KEYBOARD_GROUP_DEF] ?: failPatch("FAIL-CLOSED: Missing $TYPE_KEYBOARD_GROUP_DEF")
    val variantField = grpCls.instanceFields.firstOrNull { it.name == "c" && it.type == TYPE_STRING }?.name
        ?: grpCls.instanceFields.firstOrNull { it.type == TYPE_STRING }?.name
        ?: failPatch("FAIL-CLOSED: Missing variant String field on $TYPE_KEYBOARD_GROUP_DEF")

    val onKeyboardActivated = latinDef.methods.singleOrNull { it.name == "fC" && it.parameterTypes.size == 1 && it.returnType == "V" }
        ?: latinDef.methods.singleOrNull { m ->
            m.returnType == "V" && m.parameterTypes.size == 1 &&
                byType[m.parameterTypes[0].toString()]?.instanceFields?.singleOrNull { it.type == TYPE_STRING } != null
        } ?: failPatch("FAIL-CLOSED: Missing onKeyboardActivated(KeyboardType)V on $TYPE_LATIN_IME")
    val kbdTypeCls = byType[onKeyboardActivated.parameterTypes[0].toString()]
        ?: failPatch("FAIL-CLOSED: Missing KeyboardType class ${onKeyboardActivated.parameterTypes[0]}")
    val kbdTypeNameField = kbdTypeCls.instanceFields.singleOrNull { it.type == TYPE_STRING }?.name
        ?: failPatch("FAIL-CLOSED: Missing name String field on ${kbdTypeCls.type}")

    // Resolve getTextBeforeCursor (gh on 18.5.4) and getTextAfterCursor (gg on 18.5.4) from
    // InputConnectionWrapper trace markers instead of assuming obfuscated method names.
    val pcnCursorInfo = allClasses.mapNotNull { cls ->
        val beforeName = cls.methods.singleOrNull {
            it.paramTypeList == listOf("I") && it.returnType == TYPE_CHAR_SEQUENCE &&
                it.containsString("InputConnectionWrapper.getTextBeforeCursor")
        }?.name
        val afterName = cls.methods.singleOrNull {
            it.paramTypeList == listOf("I") && it.returnType == TYPE_CHAR_SEQUENCE &&
                it.containsString("InputConnectionWrapper.getTextAfterCursor")
        }?.name
        if (beforeName != null && afterName != null) Triple(cls, beforeName, afterName) else null
    }.singleOrNull()
        ?: failPatch("FAIL-CLOSED: Could not uniquely locate InputConnectionWrapper getTextBeforeCursor/getTextAfterCursor methods")
    val (pcgClass, pcnBeforeName, pcnAfterName) = pcnCursorInfo
    if (pcnBeforeName == pcnAfterName) {
        failPatch("FAIL-CLOSED: Resolved identical before/after cursor methods ($pcnBeforeName) on ${pcgClass.type}")
    }
    val pcnTypes = pcgClass.interfaces.toSet() + pcgClass.type
    fun invokesCursorMethod(m: Method, targetName: String): Boolean {
        if (m.paramTypeList != listOf("I") || m.returnType != TYPE_CHAR_SEQUENCE) return false
        val insns = m.implementation?.instructions ?: return false
        return insns.any { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@any false
            ref.name == targetName && ref.definingClass in pcnTypes &&
                ref.parameterTypes.map { it.toString() } == listOf("I") &&
                ref.returnType == TYPE_CHAR_SEQUENCE
        }
    }

    // Resolve concrete IImeDelegate methods across any direct or superclass-backed implementation of delegateIfaceType
    // (Gboard 18.5.4 has Lpbd; invoking Lpcn;->L for beforeCursor (gh) and Lpcn;->K for afterCursor (gg)).
    val delegateImpl = allClasses.firstOrNull { cls ->
        val implementsDelegate = delegateIfaceType in cls.interfaces ||
            (cls.superclass?.let { sup -> byType[sup]?.interfaces?.contains(delegateIfaceType) == true } == true)
        implementsDelegate &&
            cls.methods.any { it.matchesSig("t", listOf(TYPE_CHAR_SEQUENCE, "I"), "V") } &&
            cls.methods.any { it.matchesSig("e", listOf(TYPE_CHAR_SEQUENCE, "I"), "V") } &&
            cls.methods.any { it.matchesSig("j", emptyList(), "V") } &&
            cls.methods.any { it.matchesSig("w", listOf("Z"), "V") } &&
            cls.methods.any { m -> val p = m.paramTypeList; m.returnType == "V" && p.size == 3 && p[0] == "Ljava/util/List;" && p[1].startsWith("L") && p[2] == "Z" } &&
            cls.methods.singleOrNull { invokesCursorMethod(it, pcnBeforeName) } != null &&
            cls.methods.singleOrNull { invokesCursorMethod(it, pcnAfterName) } != null &&
            cls.methods.any { m -> m.returnType == "V" && m.paramTypeList == listOf("I", "I", TYPE_CHAR_SEQUENCE, "Z", "Z") }
    } ?: failPatch("FAIL-CLOSED: Could not find concrete IImeDelegate implementation for $delegateIfaceType with before/after cursor methods ($pcnBeforeName/$pcnAfterName)")
    fun reqDel(name: String, params: List<String>, ret: String): String =
        delegateImpl.methods.singleOrNull { it.matchesSig(name, params, ret) }?.name
            ?: failPatch("FAIL-CLOSED: Missing $name$params->$ret on ${delegateImpl.type}")
    val appendMethod = delegateImpl.methods.singleOrNull { m ->
        val p = m.paramTypeList
        m.returnType == "V" && p.size == 3 && p[0] == "Ljava/util/List;" && p[1].startsWith("L") && p[2] == "Z"
    }?.name ?: failPatch("FAIL-CLOSED: Missing appendTextCandidates on ${delegateImpl.type}")
    val beforeCursorMethod = delegateImpl.methods.singleOrNull { invokesCursorMethod(it, pcnBeforeName) }?.name
        ?: failPatch("FAIL-CLOSED: Missing getTextBeforeCursor(I)CharSequence on ${delegateImpl.type}")
    val afterCursorMethod = delegateImpl.methods.singleOrNull { invokesCursorMethod(it, pcnAfterName) }?.name
        ?: failPatch("FAIL-CLOSED: Missing getTextAfterCursor(I)CharSequence on ${delegateImpl.type}")
    if (beforeCursorMethod == afterCursorMethod) {
        failPatch("FAIL-CLOSED: Resolved identical delegate before/after cursor methods ($beforeCursorMethod) on ${delegateImpl.type}")
    }
    val replaceMethod = delegateImpl.methods.singleOrNull { m ->
        m.returnType == "V" && m.paramTypeList == listOf("I", "I", TYPE_CHAR_SEQUENCE, "Z", "Z")
    }?.name ?: failPatch("FAIL-CLOSED: Missing replaceText(IICharSequenceZZ)V on ${delegateImpl.type}")

    return RidmikImeTargets(
        imeContextField = ctxField,
        imeDelegateField = delegateField,
        imeDefField = imeDefField,
        imeEditorInfoField = editorField,
        imeDefGroupField = grpField,
        kbdGroupVariantField = variantField,
        kbdTypeNameField = kbdTypeNameField,
        delegateSetComposing = reqDel("t", listOf(TYPE_CHAR_SEQUENCE, "I"), "V"),
        delegateCommitText = reqDel("e", listOf(TYPE_CHAR_SEQUENCE, "I"), "V"),
        delegateFinishComposing = reqDel("j", emptyList(), "V"),
        delegateTextCandidatesUpdated = reqDel("w", listOf("Z"), "V"),
        delegateAppendCandidates = appendMethod,
        delegateBeforeCursor = beforeCursorMethod,
        delegateAfterCursor = afterCursorMethod,
        delegateReplaceText = replaceMethod,
    )
}

internal fun installRidmikLatinImeHooks(context: BytecodePatchContext) =
    installRidmikLatinImeHooksOnClass(context.mutableClassDefBy(TYPE_LATIN_IME))

internal fun installRidmikLatinImeHooksOnClass(latinCls: MutableClass) {
    val kbdTypeDescriptor = latinCls.methods.singleOrNull { it.name == "fC" && it.parameterTypes.size == 1 && it.returnType == "V" }
        ?.parameterTypes?.single()?.toString()
        ?: failPatch("FAIL-CLOSED: Could not find KeyboardType param on $TYPE_LATIN_IME->fC")

    // handle(Event)Z — wrap via private helper so afterStockHandleEvent runs on every stock exit path.
    val handleMethod = latinCls.singleMethodOrFail("p(Event)Z") {
        it.name == "p" && it.returnType == "Z" && it.parameterTypes.size == 1
    }
    val eventDescriptor = handleMethod.parameterTypes.single().toString()
    latinCls.wrapMethodWithHelper(
        original = handleMethod,
        helperName = "ramblerRidmikStockHandle",
        wrapperRegisters = 5,
        withLabels = true,
        body = """
            invoke-static {p0, p1}, $RIDMIK_IME_RUNTIME_TYPE->handleEvent(Ljava/lang/Object;Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :rambler_ridmik_stock_handle
            const/4 v0, 0x1
            return v0
            :rambler_ridmik_stock_handle
            invoke-direct {p0, p1}, $TYPE_LATIN_IME->ramblerRidmikStockHandle($eventDescriptor)Z
            move-result v0
            invoke-static {p0, p1, v0}, $RIDMIK_IME_RUNTIME_TYPE->afterStockHandleEvent(Ljava/lang/Object;Ljava/lang/Object;Z)Z
            move-result v0
            return v0
        """,
    )

    // onActivate(EditorInfo, Z, KeyboardType)V — regs=30 -> use /range!
    val activateMethod = latinCls.singleMethodOrFail("fw(EditorInfo,Z,KeyboardType)V") {
        it.matchesSig("fw", listOf(TYPE_EDITOR_INFO, "Z", kbdTypeDescriptor), "V")
    }
    activateMethod.addEntryHookIfMissing(
        RIDMIK_IME_RUNTIME_TYPE, "onActivate",
        "invoke-static/range {p0 .. p3}, $RIDMIK_IME_RUNTIME_TYPE->onActivate(Ljava/lang/Object;Landroid/view/inputmethod/EditorInfo;ZLjava/lang/Object;)V",
        minRegs = 4, label = "LatinIme.onActivate",
    )

    // onDeactivate()V
    val deactivateMethod = latinCls.singleMethodOrFail("a()V") { it.matchesSig("a", emptyList(), "V") }
    deactivateMethod.addEntryHookIfMissing(
        RIDMIK_IME_RUNTIME_TYPE, "onDeactivate",
        "invoke-static/range {p0 .. p0}, $RIDMIK_IME_RUNTIME_TYPE->onDeactivate(Ljava/lang/Object;)V",
        minRegs = 1, label = "LatinIme.onDeactivate",
    )

    // onKeyboardActivated(KeyboardType)V
    val kbdActivatedMethod = latinCls.singleMethodOrFail("fC(KeyboardType)V") {
        it.matchesSig("fC", listOf(kbdTypeDescriptor), "V")
    }
    kbdActivatedMethod.addEntryHookIfMissing(
        RIDMIK_IME_RUNTIME_TYPE, "onKeyboardActivated",
        "invoke-static/range {p0 .. p1}, $RIDMIK_IME_RUNTIME_TYPE->onKeyboardActivated(Ljava/lang/Object;Ljava/lang/Object;)V",
        minRegs = 2, label = "LatinIme.onKeyboardActivated",
    )

    // onSelectionChanged(SelectionReason, I, I, I, I)V — regs=31 -> use /range!
    val selChangedMethod = latinCls.singleMethodOrFail("fE(Reason,IIII)V") {
        it.name == "fE" && it.returnType == "V" && it.parameterTypes.size == 5 &&
            it.paramTypeList.drop(1) == listOf("I", "I", "I", "I")
    }
    selChangedMethod.addEntryHookIfMissing(
        RIDMIK_IME_RUNTIME_TYPE, "onSelectionChanged",
        "invoke-static/range {p0 .. p5}, $RIDMIK_IME_RUNTIME_TYPE->onSelectionChanged(Ljava/lang/Object;Ljava/lang/Object;IIII)V",
        minRegs = 6, label = "LatinIme.onSelectionChanged",
    )

    // finishComposing()V
    val finishMethod = latinCls.singleMethodOrFail("fz()V") { it.matchesSig("fz", emptyList(), "V") }
    finishMethod.addEntryHookIfMissing(
        RIDMIK_IME_RUNTIME_TYPE, "onFinishComposing",
        "invoke-static/range {p0 .. p0}, $RIDMIK_IME_RUNTIME_TYPE->onFinishComposing(Ljava/lang/Object;)V",
        minRegs = 1, label = "LatinIme.finishComposing",
    )

    // requestCandidates(I, Z)V
    val reqCandMethod = latinCls.singleMethodOrFail("l(IZ)V") { it.matchesSig("l", listOf("I", "Z"), "V") }
    reqCandMethod.prependGuardedHookIfMissing(
        "LatinIme.requestCandidates", "rambler_ridmik_stock_req_cands",
        "invoke-static/range {p0 .. p2}, $RIDMIK_IME_RUNTIME_TYPE->requestCandidates(Ljava/lang/Object;IZ)Z\nmove-result v0\nif-eqz v0, :rambler_ridmik_stock_req_cands\nreturn-void",
        minRegs = 4, guardRefSubstr = "RamblerRidmikImeRuntime;->requestCandidates",
    )

    // selectTextCandidate(Candidate, Z)V — real text-candidate click dispatch (oys case 10, generation i).
    val selectTextCandMethod = latinCls.singleMethodOrFail("t(Candidate,Z)V") {
        it.name == "t" && it.returnType == "V" && it.parameterTypes.size == 2 && it.paramTypeList[1] == "Z"
    }
    selectTextCandMethod.prependGuardedHookIfMissing(
        "LatinIme.selectTextCandidate", "rambler_ridmik_stock_select_cand_t",
        "invoke-static/range {p0 .. p2}, $RIDMIK_IME_RUNTIME_TYPE->selectTextCandidate(Ljava/lang/Object;Ljava/lang/Object;Z)Z\nmove-result v0\nif-eqz v0, :rambler_ridmik_stock_select_cand_t\nreturn-void",
        minRegs = 4, guardRefSubstr = "RamblerRidmikImeRuntime;->selectTextCandidate",
    )

    // selectReadingTextCandidate(Candidate, Z)V — reading-text path (oys case 9, generation j); keep guarded too.
    val selectReadingCandMethod = latinCls.singleMethodOrFail("s(Candidate,Z)V") {
        it.name == "s" && it.returnType == "V" && it.parameterTypes.size == 2 && it.paramTypeList[1] == "Z"
    }
    selectReadingCandMethod.prependGuardedHookIfMissing(
        "LatinIme.selectReadingTextCandidate", "rambler_ridmik_stock_select_cand",
        "invoke-static/range {p0 .. p2}, $RIDMIK_IME_RUNTIME_TYPE->selectTextCandidate(Ljava/lang/Object;Ljava/lang/Object;Z)Z\nmove-result v0\nif-eqz v0, :rambler_ridmik_stock_select_cand\nreturn-void",
        minRegs = 4, guardRefSubstr = "RamblerRidmikImeRuntime;->selectTextCandidate",
    )
}

internal val ramblerBanglaRidmikLayoutsBytecodePatch = bytecodePatch(
    description = "Resolve Gboard bn-BD/ru-RU/en-US XML anchors and install LatinIme hooks for Avro Phonetic, Probhat, Jatiya (2018), and Jatiya.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    execute {
        resolvedRidmikDexAnchors.set(resolveRidmikDexAnchors(this))
        val targets = resolveRidmikImeTargets(this)
        RamblerPatchStateStore.state(this).ridmikImeTargets = targets
        installRidmikLatinImeHooks(this)
    }
}

internal val ramblerBanglaRidmikLayoutsResourcePatch = resourcePatch(
    description = "Inject optional Avro (অভ্র), Probhat (প্রভাত), Jatiya (2018) / UniJoy, and Jatiya (জাতীয়) layouts under Bangla (Bangladesh).",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(ramblerBanglaRidmikLayoutsBytecodePatch, ramblerSharedSettingsResourcePatch)
    execute {
        if (RamblerResourceStateStore.markSelected(this, RamblerFeature.BANGLA_RIDMIK_LAYOUTS)) {
            document("AndroidManifest.xml").use(::registerSettingsActivity)
        }
        val anchors = resolvedRidmikDexAnchors.getAndSet(null)
            ?: failPatch("FAIL-CLOSED: Ridmik DEX anchors were not resolved")
        val hasBnStrings = listDecodableFiles("res/values-bn/").any { it == "res/values-bn/strings.xml" }
        decode(*buildList {
            addAll(listOf("res/values/public.xml", "res/values/ids.xml", "res/values/strings.xml"))
            if (hasBnStrings) add("res/values-bn/strings.xml")
        }.toTypedArray())

        val idToXmlName = parsePublicXmlTypeEntries(this["res/values/public.xml", false], "xml")
        val bnCandidates = anchors.bnBdXmlIds.mapNotNull { idToXmlName[it]?.let { n -> "res/xml/$n.xml" } }
        val ruCandidates = anchors.ruRuXmlIds.mapNotNull { idToXmlName[it]?.let { n -> "res/xml/$n.xml" } }
        val enCandidates = anchors.enUsXmlIds.mapNotNull { idToXmlName[it]?.let { n -> "res/xml/$n.xml" } }
        val allCandidates = (bnCandidates + ruCandidates + enCandidates).distinct()
            .ifEmpty { failPatch("FAIL-CLOSED: No XML resource paths matched Ridmik anchors $anchors") }
        decode(*allCandidates.toTypedArray())

        val (bnBdImePath, bnGroupRef, bnStockMainDefRef) = resolveRidmikBnBdImeDetails(bnCandidates)
        val ruMainDefRef = resolveRidmikRuMainDefRef(ruCandidates)
        val enRefs = resolveEnUsQwertyRefs(enCandidates)
        val bnGroupPath = xmlRefToResPath(bnGroupRef)
        val bnStockMainDefPath = xmlRefToResPath(bnStockMainDefRef)
        val ruMainDefPath = xmlRefToResPath(ruMainDefRef)
        decode(bnGroupPath, bnStockMainDefPath, ruMainDefPath)

        val bnGroupDoc = parseXmlReadOnly(this[bnGroupPath, false])
        val bnGroupRoot = bnGroupDoc.documentElement
        val bnLangDefRef = bnGroupRoot.getAttribute("lang_def").takeIf { it.startsWith("@xml/") }
            ?: failPatch("FAIL-CLOSED: Missing lang_def attr on $bnGroupPath")
        val bnNonPrimeRef = bnGroupRoot.getAttribute("non_prime_def").takeIf { it.startsWith("@xml/") }
            ?: failPatch("FAIL-CLOSED: Missing non_prime_def attr on $bnGroupPath")

        val (basePrimeRef, bnSoftkeysRef, bottomPunctRef) = resolveRidmikBnMainDefRefs(bnStockMainDefPath)
        val ruLayoutRefs = parseRuLayoutRefs(parseXmlReadOnly(this[ruMainDefPath, false]))
        val taggedRuLayoutRefs = writeTaggedRidmikBodyLayouts(ruLayoutRefs)
        val bnSoftkeysPath = xmlRefToResPath(bnSoftkeysRef); decode(bnSoftkeysPath)
        val softkeyTemplatesRef = parseXmlReadOnly(this[bnSoftkeysPath, false]).documentElement.childElements("include")
            .firstOrNull { it.getAttribute("href").startsWith("@xml/") }?.getAttribute("href")
            ?: failPatch("FAIL-CLOSED: Missing <include href=\"@xml/...\"> in $bnSoftkeysPath")
        val softkeyTemplatesPath = xmlRefToResPath(softkeyTemplatesRef); decode(softkeyTemplatesPath)
        val simpleTemplateIdRef = findSimpleAlphabetTemplateIdRef(parseXmlReadOnly(this[softkeyTemplatesPath, false]))
            ?: failPatch("FAIL-CLOSED: Could not find simple \$press_data\$ <softkey_template> in $softkeyTemplatesPath")

        // Append fixed variants to bengali_bangladesh conditional helper XMLs (including ZWNJ/Dari/currency).
        // Do NOT append bengali_avro to ZWNJ/bottom-row key XMLs so Avro's QWERTY bottom row stays clean.
        val extraGroupElseRefs = extractNonPkKeyboardGroupRefs(bnGroupDoc)
        val helperXmlPaths = findRidmikConditionalHelperXmls((listOf(basePrimeRef, bottomPunctRef) + extraGroupElseRefs).map(::xmlRefToResPath).distinct(), bnBdImePath)
        if (helperXmlPaths.size < MIN_RIDMIK_HELPER_XMLS) {
            failPatch("FAIL-CLOSED: Expected at least $MIN_RIDMIK_HELPER_XMLS bengali_bangladesh helper XMLs, found ${helperXmlPaths.size}: $helperXmlPaths")
        }
        helperXmlPaths.forEach { path -> document(path).use { appendRidmikVariantsToConditionalXml(it, RIDMIK_FIXED_VARIANTS) } }

        // Write clean 3-row keyboard groups (no Indic 5-row layout_theme=0x7f15038e / o2z.xml override)
        // so Avro matches stock English QWERTY button geometry and Number Row behavior pixel-for-pixel.
        this["res/xml/$RIDMIK_AVRO_GROUP_XML.xml", false].writeUtf8WithParents(
            buildAvroKeyboardGroupXml(enRefs.layoutThemeIncRef, enRefs.nonPrimeIncRef),
        )
        this["res/xml/$RIDMIK_FIXED_GROUP_XML.xml", false].writeUtf8WithParents(
            buildFixedRidmikKeyboardGroupXml(bnLangDefRef, enRefs.layoutThemeIncRef, bnNonPrimeRef),
        )

        // Write fixed-layout softkeys, keymappings, and keyboard XMLs.
        val allNewIds = mutableListOf<String>()
        val allNewXmls = mutableListOf(RIDMIK_AVRO_GROUP_XML, RIDMIK_FIXED_GROUP_XML)
        for (spec in RIDMIK_FIXED_LAYOUTS) {
            this["res/xml/${spec.softkeysXml}.xml", false].writeUtf8WithParents(
                buildAkkhorSoftkeysXml(softkeyTemplatesRef, simpleTemplateIdRef, spec.keys),
            )
            this["res/xml/${spec.keymappingXml}.xml", false].writeUtf8WithParents(
                buildAkkhorKeymappingXml(spec.keys),
            )
            this["res/xml/${spec.keyboardXml}.xml", false].writeUtf8WithParents(
                buildRidmikKeyboardXml(basePrimeRef, spec.softkeysXml, spec.keymappingXml, bottomPunctRef, taggedRuLayoutRefs),
            )
            allNewXmls += listOf(spec.softkeysXml, spec.keymappingXml, spec.keyboardXml)
            allNewIds += spec.keys.map { it.softkeyIdName }
        }
        allNewIds += AKKHOR_BODY_MARKER_ID_NAME

        document("res/values/strings.xml").use { doc ->
            ensureString(doc, RIDMIK_AVRO_LABEL_KEY, "Avro")
            RIDMIK_FIXED_LAYOUTS.forEach { ensureString(doc, it.labelKey, it.labelEn) }
        }
        if (hasBnStrings && this["res/values-bn/strings.xml", false].isFile) {
            document("res/values-bn/strings.xml").use { doc ->
                ensureString(doc, RIDMIK_AVRO_LABEL_KEY, "\u0985\u09AD\u09CD\u09B0")
                RIDMIK_FIXED_LAYOUTS.forEach { ensureString(doc, it.labelKey, it.labelBn) }
            }
        }
        document("res/values/ids.xml").use { ensureIdDeclarations(it, allNewIds.distinct()) }
        PublicXmlManager(this["res/values/public.xml"]).use { pub ->
            fun ensurePublic(type: String, name: String) { if (!pub.idExists(type, name)) pub.createPublicId(type, name) }
            (listOf(RIDMIK_AVRO_LABEL_KEY) + RIDMIK_FIXED_LAYOUTS.map { it.labelKey }).forEach { ensurePublic("string", it) }
            allNewXmls.forEach { ensurePublic("xml", it) }
            listOf(RIDMIK_BODY_TABLET_LAYOUT, RIDMIK_BODY_SPLIT_DUP_LAYOUT, RIDMIK_BODY_SPLIT_NORMAL_LAYOUT, RIDMIK_BODY_PHONE_LAYOUT).forEach { ensurePublic("layout", it) }
            allNewIds.distinct().forEach { ensurePublic("id", it) }
        }
        document(bnBdImePath).use { doc ->
            injectRidmikVariantsIntoImeDocument(doc, "@xml/$RIDMIK_AVRO_GROUP_XML", "@xml/$RIDMIK_FIXED_GROUP_XML", enRefs.langDefRef, enRefs.mainDefRef)
        }
    }
}

@Suppress("unused")
val ramblerBanglaRidmikLayoutsPatch = ramblerFeaturePatch(
    name = "Rambler Bangla Avro & Ridmik Layouts",
    description = "Adds four optional Ridmik-style Bangla layouts under Bangla (Bangladesh): Avro (অভ্র, deterministic OmicronLab Avro Phonetic 5 with live composing & smart suggestions), Probhat (প্রভাত), Jatiya (2018) / UniJoy (জাতীয় ২০১৮), and Jatiya (জাতীয়). All stay off by default until enabled in Gboard Languages, and default to Pure Bangla voice typing. Verified on Gboard 18.5.4; newer versions are best-effort and unverified.",
    feature = RamblerFeature.BANGLA_RIDMIK_LAYOUTS,
    ramblerBanglaRidmikLayoutsBytecodePatch,
    ramblerBanglaRidmikLayoutsResourcePatch,
)

private fun ResourcePatchContext.resolveRidmikBnBdImeDetails(candidates: List<String>): Triple<String, String, String> {
    val matches = candidates.mapNotNull { path ->
        val file = this[path, false].takeIf { it.isFile } ?: return@mapNotNull null
        val inc = parseXmlReadOnly(file).documentElement.childElements("ime").firstOrNull { it.getAttribute("language") == "bn-BD" }
            ?.childElements("include")?.firstOrNull { it.getAttribute("variant") == "bengali_bangladesh" } ?: return@mapNotNull null
        val href = inc.getAttribute("href"); val mainDef = inc.getAttribute("main_def")
        if (href.startsWith("@xml/") && mainDef.startsWith("@xml/")) Triple(path, href, mainDef) else null
    }
    return matches.singleOrNull() ?: failPatch("FAIL-CLOSED: Expected unique bn-BD bengali_bangladesh <ime> among $candidates, got $matches")
}

private fun ResourcePatchContext.resolveRidmikRuMainDefRef(candidates: List<String>): String {
    val matches = candidates.mapNotNull { path ->
        val file = this[path, false].takeIf { it.isFile } ?: return@mapNotNull null
        parseXmlReadOnly(file).documentElement.childElements("ime").firstOrNull { it.getAttribute("language").let { l -> l == "ru" || l == "ru-RU" } }
            ?.childElements("include")?.firstOrNull { it.getAttribute("variant") == "russian" }?.getAttribute("main_def")?.takeIf { it.startsWith("@xml/") }
    }
    return matches.distinct().singleOrNull() ?: failPatch("FAIL-CLOSED: Expected unique russian main_def among $candidates, got $matches")
}

private fun ResourcePatchContext.resolveEnUsQwertyRefs(enCandidates: List<String>): EnUsQwertyRefs {
    var fallback: EnUsQwertyRefs? = null
    for (path in enCandidates) {
        val file = this[path, false].takeIf { it.isFile } ?: continue
        val includes = parseXmlReadOnly(file).documentElement.childElements("ime")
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
                val grpPath = xmlRefToResPath(href)
                decode(grpPath)
                val grpRoot = parseXmlReadOnly(this[grpPath, false]).documentElement
                val kbdGroup = grpRoot.childElements("keyboard_group").firstOrNull { it.getAttribute("variant") == "qwerty" }
                    ?: grpRoot.childElements("keyboard_group").firstOrNull()
                if (kbdGroup != null) {
                    if (kbdGroup.getAttribute("variant") == "qwerty") groupIsQwerty = true
                    val children = kbdGroup.childElements()
                    val kbdIdx = children.indexOfFirst { it.tagName == "keyboard" && it.getAttribute("type") == "prime" }
                    val grpIncludes = children.mapIndexedNotNull { idx, el -> if (el.tagName == "include") idx to el else null }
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
                if (langDef == null) langDef = grpRoot.getAttribute("lang_def").takeIf { it.startsWith("@xml/") }
                    ?: collectElementsByTag(grpRoot, "keyboard").firstOrNull { it.getAttribute("type") == "prime" }?.getAttribute("def")?.takeIf { it.startsWith("@xml/") }
                if (mainDef == null) mainDef = grpRoot.getAttribute("main_def").takeIf { it.startsWith("@xml/") }
                    ?: collectElementsByTag(grpRoot, "keyboard").firstOrNull { it.getAttribute("type") == "prime" }?.childElements("merge")?.firstOrNull()?.getAttribute("def")?.takeIf { it.startsWith("@xml/") }
            }
            if (langDef != null && mainDef != null && layoutThemeInc != null && nonPrimeInc != null) {
                val refs = EnUsQwertyRefs(langDef, mainDef, layoutThemeInc, nonPrimeInc)
                if (groupIsQwerty) return refs
                if (fallback == null) fallback = refs
            }
        }
    }
    return fallback ?: failPatch("FAIL-CLOSED: Could not resolve en-US QWERTY refs (lang_def/main_def/layoutThemeInc/nonPrimeInc) from $enCandidates")
}

internal fun buildAvroKeyboardGroupXml(layoutThemeIncRef: String, nonPrimeIncRef: String): String = """
    <?xml version="1.0" encoding="utf-8"?>
    <framework lang_def="" main_def="" pk_language_tag="" pk_layout_type="" variant="" variant_label="" variant_name_mandatory="true">
      <keyboard_group pk_language_tag="{pk_language_tag}" pk_layout_type="{pk_layout_type}" supports_one_handed_mode="true" supports_split_mode="true" variant="{variant}" variant_label="{variant_label}" variant_name_mandatory="{variant_name_mandatory}">
        <include href="${escapeXmlAttr(layoutThemeIncRef)}" support_a11y_keyboard="true" />
        <keyboard def="{lang_def}" type="prime">
          <merge def="{main_def}" />
        </keyboard>
        <include href="${escapeXmlAttr(nonPrimeIncRef)}" />
      </keyboard_group>
    </framework>
""".trimIndent() + "\n"

internal fun buildFixedRidmikKeyboardGroupXml(bnLangDefRef: String, layoutThemeIncRef: String, bnNonPrimeRef: String): String = """
    <?xml version="1.0" encoding="utf-8"?>
    <framework lang_def="${escapeXmlAttr(bnLangDefRef)}" main_def="" pk_language_tag="" pk_layout_type="" variant="" variant_label="" variant_name_mandatory="true">
      <keyboard_group pk_language_tag="{pk_language_tag}" pk_layout_type="{pk_layout_type}" supports_one_handed_mode="true" supports_split_mode="true" variant="{variant}" variant_label="{variant_label}" variant_name_mandatory="{variant_name_mandatory}">
        <include href="${escapeXmlAttr(layoutThemeIncRef)}" support_a11y_keyboard="false" />
        <keyboard def="{lang_def}" type="prime">
          <merge def="{main_def}" />
        </keyboard>
        <include href="${escapeXmlAttr(bnNonPrimeRef)}" />
      </keyboard_group>
    </framework>
""".trimIndent() + "\n"

internal fun buildRidmikKeyboardXml(
    basePrimeKeyboardRef: String,
    softkeysXmlName: String,
    keymappingXmlName: String,
    bottomPunctRef: String,
    ruRefs: AkkhorRuLayoutRefs,
): String = """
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
          <softkeys href="@xml/${escapeXmlAttr(softkeysXmlName)}" />
          <include href="@xml/${escapeXmlAttr(keymappingXmlName)}" />
          <include href="${escapeXmlAttr(bottomPunctRef)}" />
        </view>
      </keyboard>
      <if enable_number_row="true">
        <include href="${escapeXmlAttr(ruRefs.numberRowRef)}" />
      </if>
    </framework>
""".trimIndent() + "\n"

private fun ResourcePatchContext.resolveRidmikBnMainDefRefs(bnMainDefPath: String): Triple<String, String, String> {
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
    } ?: failPatch("FAIL-CLOSED: Expected unique bottom-row punctuation include in $bnMainDefPath")
    return Triple(basePrimeRef, softkeysRef, bottomPunct)
}

private fun ResourcePatchContext.writeTaggedRidmikBodyLayouts(ruRefs: AkkhorRuLayoutRefs): AkkhorRuLayoutRefs {
    val srcPaths = listOf(ruRefs.tabletLayoutRef, ruRefs.splitDupLayoutRef, ruRefs.splitNormalLayoutRef, ruRefs.phoneLayoutRef).map(::layoutRefToResPath).distinct()
    decode(*srcPaths.toTypedArray())
    fun cloneTagged(srcRef: String, dstName: String): String {
        val doc = parseXmlReadOnly(this[layoutRefToResPath(srcRef), false])
        tagAkkhorBodyLayout(doc)
        this["res/layout/$dstName.xml", false].writeUtf8WithParents(documentToXmlString(doc))
        return "@layout/$dstName"
    }
    return ruRefs.copy(
        tabletLayoutRef = cloneTagged(ruRefs.tabletLayoutRef, RIDMIK_BODY_TABLET_LAYOUT),
        splitDupLayoutRef = cloneTagged(ruRefs.splitDupLayoutRef, RIDMIK_BODY_SPLIT_DUP_LAYOUT),
        splitNormalLayoutRef = cloneTagged(ruRefs.splitNormalLayoutRef, RIDMIK_BODY_SPLIT_NORMAL_LAYOUT),
        phoneLayoutRef = cloneTagged(ruRefs.phoneLayoutRef, RIDMIK_BODY_PHONE_LAYOUT),
    )
}

private fun ResourcePatchContext.findRidmikConditionalHelperXmls(seedPaths: List<String>, excludePath: String): List<String> {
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
                for (i in 0 until el.attributes.length) {
                    el.attributes.item(i).nodeValue?.takeIf { it.startsWith("@xml/") }?.let(::xmlRefToResPath)
                        ?.takeIf { it != excludePath && visited.add(it) }?.let(queue::addLast)
                }
                el.childElements().forEach(::harvest)
            }
            harvest(parseXmlReadOnly(file).documentElement)
        }
    }
    return matched.sorted()
}

internal fun appendRidmikVariantsToConditionalXml(doc: Document, variantsToAdd: List<String>): Int {
    var updated = 0
    fun visit(el: Element) {
        if (el.tagName in setOf("if", "else_if", "cond")) {
            val variantAttr = el.getAttribute("variant")
            if (variantAttr.isNotEmpty()) {
                val existing = variantAttr.split('|').toMutableList()
                if ("bengali_bangladesh" in existing) {
                    var changed = false
                    for (v in variantsToAdd) {
                        if (v !in existing) { existing.add(v); changed = true }
                    }
                    if (changed) { el.setAttribute("variant", existing.joinToString("|")); updated++ }
                }
            }
        }
        el.childElements().forEach(::visit)
    }
    visit(doc.documentElement)
    return updated
}

internal fun injectRidmikVariantsIntoImeDocument(
    imeDoc: Document,
    avroGroupRef: String,
    fixedGroupRef: String,
    enLangDefRef: String,
    enMainDefRef: String,
): Int {
    val ime = imeDoc.documentElement.childElements("ime").firstOrNull { it.getAttribute("language") == "bn-BD" }
        ?: failPatch("FAIL-CLOSED: Missing <ime language=\"bn-BD\"> in IME document")
    val existingVariants = ime.childElements("include").map { it.getAttribute("variant") }.toHashSet()
    val anchor = ime.childElements("include").firstOrNull { it.getAttribute("variant") == AKKHOR_VARIANT_NAME }
        ?: ime.childElements("include").firstOrNull { it.getAttribute("variant") == "bengali_bangladesh" }
        ?: failPatch("FAIL-CLOSED: Missing stock bengali_bangladesh <include> in bn-BD IME document")
    var insertAfter = anchor
    var added = 0

    fun addInclude(build: Element.() -> Unit, variant: String) {
        if (variant in existingVariants) return
        val el = imeDoc.createElement("include").apply(build)
        insertAfter.nextSibling?.let { ime.insertBefore(el, it) } ?: ime.appendChild(el)
        insertAfter = el
        added++
    }

    addInclude({
        setAttribute("href", avroGroupRef)
        setAttribute("lang_def", enLangDefRef)
        setAttribute("main_def", enMainDefRef)
        setAttribute("pk_language_tag", "bn-Latn-BD")
        setAttribute("pk_layout_type", "qwerty")
        setAttribute("variant", RIDMIK_AVRO_VARIANT)
        setAttribute("variant_label", "@string/$RIDMIK_AVRO_LABEL_KEY")
    }, RIDMIK_AVRO_VARIANT)

    for (spec in RIDMIK_FIXED_LAYOUTS) {
        addInclude({
            setAttribute("href", fixedGroupRef)
            setAttribute("main_def", "@xml/${spec.keyboardXml}")
            setAttribute("pk_language_tag", "bn-Beng-BD")
            setAttribute("pk_layout_type", "extended")
            setAttribute("variant", spec.variant)
            setAttribute("variant_label", "@string/${spec.labelKey}")
        }, spec.variant)
    }
    return added
}
