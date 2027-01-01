package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.util.WeakHashMap

internal val TARGET_VERSIONS = listOf(
    AppTarget(
        version = "18.8.3.1022711984-release-arm64-v8a",
        isExperimental = false,
    ),
)

internal val COMPATIBILITY_GBOARD_18_8_3_RELEASE = Compatibility(
    name = "Gboard",
    packageName = "com.google.android.inputmethod.latin",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x1A73E8,
    targets = TARGET_VERSIONS,
)

internal const val VOICE_FIRST_RUNTIME_TYPE =
    "Ldev/abotmaker/ramblerenhancements/VoiceFirstRuntime;"
internal const val VOICE_FIRST_CONFIG_TYPE =
    "Ldev/abotmaker/ramblerenhancements/VoiceFirstConfig;"

internal const val VF_VERBATIM_MODE_KEY = "vf_verbatim_mode"
internal const val VF_VERBATIM_TITLE_NAME = "vf_verbatim_mode_title"
internal const val VF_VERBATIM_TITLE_TEXT = "Verbatim mode"
internal const val VF_VERBATIM_SUMMARY_NAME = "vf_verbatim_mode_summary"
internal const val VF_VERBATIM_SUMMARY_TEXT =
    "Commit exactly what you said; Cleaned up chip swaps AI text back"

internal const val DEFAULT_LABEL_CLEANED_UP = 0x7f140036
internal const val DEFAULT_LABEL_FULL_TRANSCRIPT = 0x7f140037

private const val SETTING_RAMBLER_VOICE_TYPING_XML = "res/xml/setting_rambler_voice_typing.xml"
private const val SETTING_JETSON_VOICE_XML = "res/xml/setting_jetson_voice.xml"

private val VERBATIM_ICON_CANDIDATES = listOf(
    "drawable_0x7f080411",
    "_0_resource_name_obfuscated_res_0x7f080411",
    "APKTOOL_DUMMYVAL_0x7f080411",
)

internal data class VerbatimResourceIds(
    val cleanedUpId: Int?,
    val fullTranscriptId: Int?,
)

private object VerbatimResourceStateStore {
    private val byContext = WeakHashMap<ResourcePatchContext, VerbatimResourceIds>()

    @Synchronized
    fun record(context: ResourcePatchContext, ids: VerbatimResourceIds) {
        byContext[context] = ids
    }

    @Synchronized
    fun peek(context: ResourcePatchContext): VerbatimResourceIds? = byContext[context]
}

@Suppress("unused")
internal val verbatimModeResourcesPatch = resourcePatch(
    description = "Add Verbatim mode preference and strings to Gboard Rambler voice typing screens.",
) {
    compatibleWith(COMPATIBILITY_GBOARD_18_8_3_RELEASE)

    execute {
        var resolvedCleanedId: Int? = null
        var resolvedFullTranscriptId: Int? = null

        document("res/values/strings.xml").use { doc ->
            val cleanedName = findStringNameByText(doc, "Cleaned up")
            val fullTranscriptName = findStringNameByText(doc, "Full transcript")
            ensureStringIfMissing(doc, VF_VERBATIM_TITLE_NAME, VF_VERBATIM_TITLE_TEXT)
            ensureStringIfMissing(doc, VF_VERBATIM_SUMMARY_NAME, VF_VERBATIM_SUMMARY_TEXT)

            if ((cleanedName != null || fullTranscriptName != null) && get("res/values/public.xml").isFile) {
                document("res/values/public.xml").use { pubDoc ->
                    if (cleanedName != null) {
                        resolvedCleanedId = findPublicStringId(pubDoc, cleanedName)
                    }
                    if (fullTranscriptName != null) {
                        resolvedFullTranscriptId = findPublicStringId(pubDoc, fullTranscriptName)
                    }
                }
            }
        }
        VerbatimResourceStateStore.record(
            this,
            VerbatimResourceIds(resolvedCleanedId, resolvedFullTranscriptId),
        )

        val iconRef = resolveVerbatimIconReference(this)

        if (get(SETTING_RAMBLER_VOICE_TYPING_XML).isFile) {
            document(SETTING_RAMBLER_VOICE_TYPING_XML).use { doc ->
                insertVerbatimInRamblerVoiceTypingXml(doc, iconRef)
            }
        }

        if (get(SETTING_JETSON_VOICE_XML).isFile) {
            document(SETTING_JETSON_VOICE_XML).use { doc ->
                insertVerbatimInJetsonVoiceXml(doc, iconRef)
            }
        }
    }
}

@Suppress("unused")
val fullTranscriptChipPatch = bytecodePatch(
    name = "Full Transcript Chip",
    description = "Shows the undoable Full transcript chip whenever Gboard AI rewrites dictated text, suppressing dead chips on lone trailing periods.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD_18_8_3_RELEASE)
    dependsOn(ramblerSharedExtensionPatch)

    execute {
        RamblerPatchStateStore.state(this).selectedFeatures.add(RamblerFeature.FULL_TRANSCRIPT_CHIP)
        val extensionClass = resolveAgenticExtensionClass(this)
        applyFullTranscriptChipHook(this, extensionClass)
    }
}

@Suppress("unused")
val verbatimModePatch = bytecodePatch(
    name = "Verbatim Mode",
    description = "Commits spoken ASR transcripts verbatim while keeping an undoable 'Cleaned up' chip for the AI-edited text and bypassing on-device Lite cleanup when enabled.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD_18_8_3_RELEASE)
    dependsOn(
        fullTranscriptChipPatch,
        verbatimModeResourcesPatch,
        ramblerSharedExtensionPatch,
    )

    execute {
        RamblerPatchStateStore.state(this).selectedFeatures.add(RamblerFeature.VERBATIM_MODE)
        val extensionClass = resolveAgenticExtensionClass(this)
        val extracted = applyVerbatimModeHooks(this, extensionClass)
        rewriteVoiceFirstConfigClinit(mutableClassDefBy(VOICE_FIRST_CONFIG_TYPE), extracted)
    }
}

// -----------------------------------------------------------------------------
// XML helpers (Section 5)
// -----------------------------------------------------------------------------

private fun resolveVerbatimIconReference(context: ResourcePatchContext): String? {
    for (candidate in VERBATIM_ICON_CANDIDATES) {
        if (context.get("res/drawable/$candidate.xml").isFile) {
            return "@drawable/$candidate"
        }
    }
    return null
}

private fun ensureStringIfMissing(doc: Document, name: String, value: String) {
    val resources = doc.documentElement
    val children = resources.childNodes
    for (i in 0 until children.length) {
        val node = children.item(i) as? Element ?: continue
        if (node.tagName == "string" && node.getAttribute("name") == name) {
            return
        }
    }
    val el = doc.createElement("string").apply {
        setAttribute("name", name)
        textContent = value
    }
    resources.appendChild(el)
}

private fun findStringNameByText(doc: Document, text: String): String? {
    val children = doc.documentElement.childNodes
    for (i in 0 until children.length) {
        val el = children.item(i) as? Element ?: continue
        if (el.tagName == "string" && el.textContent == text) {
            val name = el.getAttribute("name")
            if (name.isNotBlank()) return name
        }
    }
    return null
}

private fun findPublicStringId(pubDoc: Document, name: String): Int? {
    val children = pubDoc.documentElement.childNodes
    for (i in 0 until children.length) {
        val el = children.item(i) as? Element ?: continue
        if (el.tagName == "public" &&
            el.getAttribute("type") == "string" &&
            el.getAttribute("name") == name
        ) {
            val raw = el.getAttribute("id")
            if (raw.startsWith("0x", ignoreCase = true)) {
                return raw.substring(2).toLongOrNull(16)?.toInt()
            }
        }
    }
    return null
}

private fun createVerbatimSwitchPreference(doc: Document, iconRef: String?): Element =
    doc.createElement("SwitchPreferenceCompat").apply {
        if (iconRef != null) {
            setAttributeNS(ANDROID_NS, "android:icon", iconRef)
        }
        setAttributeNS(ANDROID_NS, "android:persistent", "true")
        setAttributeNS(ANDROID_NS, "android:defaultValue", "false")
        setAttributeNS(ANDROID_NS, "android:key", VF_VERBATIM_MODE_KEY)
        setAttributeNS(ANDROID_NS, "android:title", "@string/$VF_VERBATIM_TITLE_NAME")
        setAttributeNS(ANDROID_NS, "android:summary", "@string/$VF_VERBATIM_SUMMARY_NAME")
    }

private fun Document.hasKeyAttr(key: String): Boolean {
    val all = getElementsByTagName("*")
    for (i in 0 until all.length) {
        val el = all.item(i) as? Element ?: continue
        val nsVal = el.getAttributeNS(ANDROID_NS, "key")
        val rawVal = el.getAttribute("android:key")
        if (nsVal == key || rawVal == key) return true
    }
    return false
}

internal fun insertVerbatimInRamblerVoiceTypingXml(doc: Document, iconRef: String?) {
    if (doc.hasKeyAttr(VF_VERBATIM_MODE_KEY)) return
    val root = doc.documentElement
    val categories = root.childElements().filter { it.tagName.endsWith("PreferenceCategory") }
    val targetCategory = categories.firstOrNull { category ->
        category.childElements().any { it.tagName == "SwitchPreferenceCompat" }
    } ?: categories.firstOrNull()
    val pref = createVerbatimSwitchPreference(doc, iconRef)
    if (targetCategory != null) {
        val firstSwitch = targetCategory.childElements().firstOrNull { it.tagName == "SwitchPreferenceCompat" }
        if (firstSwitch != null) {
            targetCategory.insertBefore(pref, firstSwitch.nextSibling)
        } else {
            targetCategory.appendChild(pref)
        }
    } else {
        root.appendChild(pref)
    }
}

internal fun insertVerbatimInJetsonVoiceXml(doc: Document, iconRef: String?) {
    if (doc.hasKeyAttr(VF_VERBATIM_MODE_KEY)) return
    val root = doc.documentElement
    val firstCategory = root.childElements().firstOrNull { it.tagName.endsWith("PreferenceCategory") }
        ?: throw PatchException("No PreferenceCategory found in $SETTING_JETSON_VOICE_XML")
    val pref = createVerbatimSwitchPreference(doc, iconRef)
    root.insertBefore(pref, firstCategory)
}

// -----------------------------------------------------------------------------
// Bytecode resolution & injection helpers (Section 4 & Section 6)
// -----------------------------------------------------------------------------

internal fun resolveAgenticExtensionClass(context: BytecodePatchContext): MutableClass {
    val matches = mutableListOf<MutableClass>()
    context.classDefForEach { cls ->
        val hasLogString = cls.methods.any {
            it.containsLiteralString(AGENTIC_EXTENSION_LOG_TAG)
        }
        if (!hasLogString) return@classDefForEach
        val hasBundleBuilder = cls.methods.any { m ->
            m.returnType == "Landroid/os/Bundle;" &&
                m.containsLiteralString("session_type") &&
                m.containsLiteralString("user_preferences")
        }
        val hasOnVoiceText = cls.methods.any { m ->
            m.returnType == "V" &&
                m.parameterTypes.size == 3 &&
                m.parameterTypes[2].toString() == "Ljava/lang/String;" &&
                m.containsLiteralString("onVoiceText")
        }
        if (hasBundleBuilder && hasOnVoiceText) {
            matches.add(context.mutableClassDefBy(cls.type))
        }
    }
    return matches.singleOrNull() ?: throw PatchException(
        "Expected single AgenticDictationExtension class owning session Bundle builder & onVoiceText, found ${matches.size}",
    )
}

internal fun applyFullTranscriptChipHook(
    context: BytecodePatchContext,
    extensionClass: MutableClass,
) {
    val candidates = extensionClass.methods.filter { method ->
        findRewriteChipBranch(method) != null
    }
    val targetMethod = candidates.singleOrNull() ?: throw PatchException(
        "Expected single FullTranscriptChip method in ${extensionClass.type}, found ${candidates.size}",
    )
    val impl = targetMethod.implementation
        ?: throw PatchException("${targetMethod.definingClass}->${targetMethod.name} has no body")
    val insns = impl.instructions.toList()
    if (insns.any { it.callsRuntimeMethod("shouldShowFullTranscriptForDictation") }) {
        return
    }
    val match = checkNotNull(findRewriteChipBranch(targetMethod))
    val branchInsn = insns[match.branchIdx]
    val skipIdx = targetOfBranch(insns, match.branchIdx)
        ?: throw PatchException("Could not resolve skip branch target at ${match.branchIdx}")
    val skipInsn = insns[skipIdx]

    val regCount = impl.registerCount
    val forbidden = setOf(match.actionReg, match.cleanedReg, match.boolReg)
    val scratch = findDeadLowRegister(
        instructions = insns,
        startIdx = match.branchIdx,
        maxRegister = minOf(15, regCount - 1),
        excludedRegisters = forbidden,
        failOnSwitch = true,
    ) ?: throw PatchException(
        "No verified dead low register (<=15) at FullTranscriptChip branch index ${match.branchIdx} in ${extensionClass.type}->${targetMethod.name}",
    )

    check(match.actionReg <= 15 && match.cleanedReg <= 15 && match.boolReg <= 15 && scratch <= 15) {
        "FullTranscriptChip registers exceed 4-bit invoke range: $match scratch=$scratch"
    }

    targetMethod.replaceInstruction(
        match.branchIdx,
        "iget-object v$scratch, v${match.actionReg}, ${match.actionClass}->${match.rawFieldName}:Ljava/lang/String;",
    )
    targetMethod.addInstructionsWithLabels(
        match.branchIdx + 1,
        """
        invoke-static {v$scratch, v${match.cleanedReg}, v${match.boolReg}}, $VOICE_FIRST_RUNTIME_TYPE->shouldShowFullTranscriptForDictation(Ljava/lang/String;Ljava/lang/String;Z)Z
        move-result v${match.boolReg}
        if-eqz v${match.boolReg}, :vf_ft_skip
        """.trimIndent(),
        ExternalLabel("vf_ft_skip", skipInsn),
    )
}

private data class RewriteChipBranch(
    val branchIdx: Int,
    val boolReg: Int,
    val cleanedReg: Int,
    val actionReg: Int,
    val actionClass: String,
    val rawFieldName: String,
)

private fun findRewriteChipBranch(method: Method): RewriteChipBranch? {
    val insns = method.implementation?.instructions?.toList() ?: return null
    for (idx in 0 until insns.size - 6) {
        val sget = insns[idx]
        if (sget.opcode != Opcode.SGET_OBJECT) continue
        val enumField = (sget as? ReferenceInstruction)?.reference as? FieldReference ?: continue
        // Pattern:
        //   [idx]   SGET_OBJECT vEnum, <IntentEnum>->d:<IntentEnum>
        //   [idx+1] IF_NE rIntent, vEnum, :zero
        //   [idx+2] CONST_4 vBool, 0x1
        //   [idx+3] GOTO :branch
        //   [idx+4] CONST_4 vBool, 0x0
        //   [idx+5] IF_EQZ vBool, :skip
        if (insns[idx + 1].opcode != Opcode.IF_NE) continue
        val c1 = insns[idx + 2]
        val gotoInsn = insns[idx + 3]
        val c0 = insns[idx + 4]
        val branch = insns[idx + 5]
        if (c1.opcode != Opcode.CONST_4 || (c1 as? NarrowLiteralInstruction)?.narrowLiteral != 1) continue
        if (gotoInsn.opcode != Opcode.GOTO && gotoInsn.opcode != Opcode.GOTO_16) continue
        if (c0.opcode != Opcode.CONST_4 || (c0 as? NarrowLiteralInstruction)?.narrowLiteral != 0) continue
        if (branch.opcode != Opcode.IF_EQZ) {
            // Full Transcript Chip may have already rewritten this IF_EQZ into an IGET_OBJECT plus
            // a shouldShowFullTranscriptForDictation guard. Recover the same action fields.
            if (branch.opcode == Opcode.IGET_OBJECT) {
                val fref = (branch as? ReferenceInstruction)?.reference as? FieldReference
                if (fref != null && fref.type == "Ljava/lang/String;" && fref.definingClass.startsWith("L")) {
                    val hookedBoolReg = (c1 as OneRegisterInstruction).registerA
                    val guard = (idx + 6 until minOf(insns.size, idx + 16)).any { j ->
                        val mref = (insns[j] as? ReferenceInstruction)?.reference as? MethodReference
                        mref?.name == "shouldShowFullTranscriptForDictation"
                    }
                    if (guard && (c0 as OneRegisterInstruction).registerA == hookedBoolReg) {
                        val cleanedReg = resolveCleanedRegisterBefore(insns, idx) ?: continue
                        return RewriteChipBranch(
                            branchIdx = idx + 5,
                            boolReg = hookedBoolReg,
                            cleanedReg = cleanedReg,
                            actionReg = (branch as TwoRegisterInstruction).registerB,
                            actionClass = fref.definingClass,
                            rawFieldName = fref.name,
                        )
                    }
                }
            }
            continue
        }

        val boolReg = (branch as OneRegisterInstruction).registerA
        if ((c1 as OneRegisterInstruction).registerA != boolReg ||
            (c0 as OneRegisterInstruction).registerA != boolReg
        ) {
            continue
        }
        val skipIdx = targetOfBranch(insns, idx + 5) ?: continue
        if (skipIdx <= idx + 5) continue

        // Inspect [idx+6 until skipIdx] for: IGET_OBJECT rRaw, rAction, <Action>->?:String followed later by BiConsumer.accept
        var foundActionReg: Int? = null
        var foundActionClass: String? = null
        var foundRawField: String? = null
        var foundBiConsumer = false
        for (j in (idx + 6) until skipIdx) {
            val insn = insns[j]
            if (foundRawField == null && insn.opcode == Opcode.IGET_OBJECT) {
                val fref = (insn as? ReferenceInstruction)?.reference as? FieldReference
                if (fref != null && fref.type == "Ljava/lang/String;" && fref.definingClass.startsWith("L")) {
                    foundActionReg = (insn as TwoRegisterInstruction).registerB
                    foundActionClass = fref.definingClass
                    foundRawField = fref.name
                }
            }
            if (insn is ReferenceInstruction && insn.reference is MethodReference) {
                val mref = insn.reference as MethodReference
                if (mref.parameterTypes.any { it.toString() == "Ljava/util/function/BiConsumer;" } ||
                    (mref.definingClass == "Ljava/util/function/BiConsumer;" && mref.name == "accept")
                ) {
                    foundBiConsumer = true
                }
            }
        }
        if (!foundBiConsumer || foundActionReg == null || foundActionClass == null || foundRawField == null) {
            continue
        }
        // Locate cleaned String register right before sget ([idx-1]: move-object v3, v9 or prior CheckCast)
        val cleanedReg = resolveCleanedRegisterBefore(insns, idx) ?: continue
        return RewriteChipBranch(
            branchIdx = idx + 5,
            boolReg = boolReg,
            cleanedReg = cleanedReg,
            actionReg = foundActionReg,
            actionClass = foundActionClass,
            rawFieldName = foundRawField,
        )
    }
    return null
}

private fun resolveCleanedRegisterBefore(insns: List<Instruction>, sgetIdx: Int): Int? {
    for (i in (sgetIdx - 1) downTo maxOf(0, sgetIdx - 6)) {
        val insn = insns[i]
        if (insn.opcode == Opcode.MOVE_OBJECT || insn.opcode == Opcode.MOVE_OBJECT_FROM16) {
            return (insn as TwoRegisterInstruction).registerA
        }
        if (insn.opcode == Opcode.CHECK_CAST) {
            val typeRef = (insn as? ReferenceInstruction)?.reference as? TypeReference
            if (typeRef?.type == "Ljava/lang/String;") {
                return (insn as OneRegisterInstruction).registerA
            }
        }
    }
    return null
}

internal data class VoiceFirstExtractedBindings(
    val labelCleanedUp: Int = DEFAULT_LABEL_CLEANED_UP,
    val labelFullTranscript: Int = DEFAULT_LABEL_FULL_TRANSCRIPT,
    val surroundingHelperClass: String = "fhz",
    val surroundingHelperMethod: String = "a",
    val textOperatorClass: String = "pfg",
    val extensionSurroundingField: String = "j",
    val extensionOperatorMethod: String = "w",
    val surroundingBeforeMethod: String = "o",
    val surroundingSelectedMethod: String = "m",
    val surroundingAfterMethod: String = "n",
    val voiceTextSpansField: String = "b",
    val spanTextField: String = "c",
    val spanIsFinalField: String = "d",
    val spanActionField: String = "j",
    val actionFlagsField: String = "b",
    val actionIntentField: String = "c",
    val actionRawTextField: String = "d",
    val actionDiffField: String = "e",
    val diffFlagsField: String = "b",
    val diffPrefixField: String = "c",
    val diffMiddleField: String = "d",
    val diffSuffixField: String = "e",
    val s3InputRawField: String = "c",
    val s3OutputActionField: String = "j",
    val s3OutputActionRawField: String = "d",
)

internal fun applyVerbatimModeHooks(
    context: BytecodePatchContext,
    extensionClass: MutableClass,
): VoiceFirstExtractedBindings {
    // 1. Hook #2: Session Bundle builder (kov.u / Lfiu.u) — IN-PLACE RETURN_OBJECT replacement
    val bundleMethod = extensionClass.methods.singleOrNull { m ->
        m.returnType == "Landroid/os/Bundle;" &&
            m.containsLiteralString("session_type") &&
            m.containsLiteralString("user_preferences")
    } ?: throw PatchException("Could not locate session Bundle builder in ${extensionClass.type}")
    applySessionBundleReturnHook(bundleMethod)

    // 2. Hook #3: onVoiceText (kov.j / Lfiu.j)
    val onVoiceTextMethod = extensionClass.methods.singleOrNull { m ->
        m.returnType == "V" &&
            m.parameterTypes.size == 3 &&
            m.parameterTypes[2].toString() == "Ljava/lang/String;" &&
            m.containsLiteralString("onVoiceText")
    } ?: throw PatchException("Could not locate onVoiceText in ${extensionClass.type}")
    applyOnVoiceTextHook(onVoiceTextMethod)

    // 3. Hook #4: S3 final-result mapper (rii.apply / Lioh.apply)
    val s3ApplyMethod = resolveS3ApplyMethod(context)
    applyS3MapperHooks(s3ApplyMethod)

    // 4. Hook #5, #6, #7, #8: Reverse "Cleaned up" chip & labels
    val chipBuilderMethod = resolveChipBuilderMethod(context)
    val stateHolderInfo = applyChipBuilderHooks(context, chipBuilderMethod)
    val chipStateClass = context.mutableClassDefBy(stateHolderInfo.chipStateClassType)
    val revertHandlerMethod = resolveRevertHandlerMethod(context)

    val labelCleanedUp = applyCustomUndoLabelHook(chipStateClass)
    applyChipTeardownHook(chipStateClass, stateHolderInfo.integerFieldType)
    val revertLabelFull = applyRevertHandlerLabelHook(revertHandlerMethod)
    val rendererLabelCleaned = applyActionChipRendererHook(context, labelCleanedUp)

    check(stateHolderInfo.labelFullTranscript == revertLabelFull) {
        "Full transcript label ID mismatch: accept=0x${stateHolderInfo.labelFullTranscript.toString(16)}, revert=0x${revertLabelFull.toString(16)}"
    }
    check(labelCleanedUp == rendererLabelCleaned) {
        "Cleaned up label ID mismatch: undo=0x${labelCleanedUp.toString(16)}, renderer=0x${rendererLabelCleaned.toString(16)}"
    }

    // 5. Extract R8 reflection bindings structurally for VoiceFirstConfig
    return extractVoiceFirstBindings(
        context = context,
        extensionClass = extensionClass,
        onVoiceTextMethod = onVoiceTextMethod,
        s3ApplyMethod = s3ApplyMethod,
        labelCleanedUp = labelCleanedUp,
        labelFullTranscript = stateHolderInfo.labelFullTranscript,
    )
}

internal fun applySessionBundleReturnHook(bundleMethod: MutableMethod) {
    val insns = bundleMethod.implementation?.instructions?.toList()
        ?: throw PatchException("Session Bundle builder ${bundleMethod.name} has no body")
    if (insns.any { it.callsRuntimeMethod("applyVerbatimSessionPreferences") }) {
        return
    }
    val returnIndices = insns.indices.filter { insns[it].opcode == Opcode.RETURN_OBJECT }
    check(returnIndices.isNotEmpty()) {
        "Session Bundle builder has no RETURN_OBJECT instructions"
    }
    for (retIdx in returnIndices.asReversed()) {
        val retReg = (insns[retIdx] as OneRegisterInstruction).registerA
        check(retReg <= 15) {
            "RETURN_OBJECT register v$retReg exceeds 4-bit invoke range in ${bundleMethod.definingClass}->${bundleMethod.name}"
        }
        bundleMethod.replaceInstruction(
            retIdx,
            "invoke-static {v$retReg}, $VOICE_FIRST_RUNTIME_TYPE->applyVerbatimSessionPreferences(Landroid/os/Bundle;)Landroid/os/Bundle;",
        )
        bundleMethod.addInstructions(
            retIdx + 1,
            """
            move-result-object v$retReg
            return-object v$retReg
            """.trimIndent(),
        )
    }
}

internal fun applyOnVoiceTextHook(onVoiceTextMethod: MutableMethod) {
    val insns = onVoiceTextMethod.implementation?.instructions?.toList()
        ?: throw PatchException("onVoiceText ${onVoiceTextMethod.name} has no body")
    if (insns.any { it.callsRuntimeMethod("filterVerbatimVoiceText") }) {
        return
    }
    onVoiceTextMethod.addInstructions(
        0,
        "invoke-static/range {p0 .. p1}, $VOICE_FIRST_RUNTIME_TYPE->filterVerbatimVoiceText(Ljava/lang/Object;Ljava/lang/Object;)V",
    )
}

private fun resolveS3ApplyMethod(context: BytecodePatchContext): MutableMethod {
    val matches = mutableListOf<MutableMethod>()
    context.classDefForEach { cls ->
        val hasMaybeEdited = cls.methods.any { it.containsLiteralString("maybeGetVoiceEditedText") }
        val hasEmptyFinal = cls.methods.any {
            it.containsLiteralString("The returned final result contains empty text [news3]")
        }
        if (hasMaybeEdited && hasEmptyFinal) {
            val m = cls.methods.singleOrNull {
                it.name == "apply" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/Object;") &&
                    it.returnType == "Ljava/lang/Object;"
            }
            if (m != null) {
                matches.add(context.mutableClassDefBy(cls.type).methods.first { it.name == m.name && it.parameterTypes == m.parameterTypes })
            }
        }
    }
    return matches.singleOrNull() ?: throw PatchException(
        "Expected single S3 final-result mapper apply(Object)Object, found ${matches.size}",
    )
}

private fun applyS3MapperHooks(applyMethod: MutableMethod) {
    val impl = applyMethod.implementation
        ?: throw PatchException("S3 mapper ${applyMethod.definingClass}->apply has no body")
    val insns = impl.instructions.toList()
    if (insns.any { it.callsRuntimeMethod("inspectS3FinalResult") }) {
        return
    }
    // apply(Object) is instance method: p1 is registerCount - 1
    val vParam = impl.registerCount - 1
    check(vParam in 0..15) {
        "S3 mapper param register v$vParam exceeds 4-bit invoke range (registerCount=${impl.registerCount})"
    }

    val returnIndices = insns.indices.filter { insns[it].opcode == Opcode.RETURN_OBJECT }
    check(returnIndices.isNotEmpty()) {
        "S3 mapper has no RETURN_OBJECT instructions"
    }
    for (retIdx in returnIndices.asReversed()) {
        val retReg = (insns[retIdx] as OneRegisterInstruction).registerA
        check(retReg <= 15) {
            "S3 mapper RETURN_OBJECT v$retReg exceeds 4-bit invoke range"
        }
        applyMethod.replaceInstruction(
            retIdx,
            "invoke-static {v$retReg}, $VOICE_FIRST_RUNTIME_TYPE->inspectS3FinalResult(Ljava/lang/Object;)Ljava/lang/Object;",
        )
        applyMethod.addInstructions(
            retIdx + 1,
            """
            move-result-object v$retReg
            return-object v$retReg
            """.trimIndent(),
        )
    }
    applyMethod.addInstructions(
        0,
        "invoke-static {v$vParam}, $VOICE_FIRST_RUNTIME_TYPE->stashS3RawSegment(Ljava/lang/Object;)V",
    )
}

private fun resolveChipBuilderMethod(context: BytecodePatchContext): MutableMethod {
    val matches = mutableListOf<MutableMethod>()
    context.classDefForEach { cls ->
        for (m in cls.methods) {
            if (m.name == "accept" &&
                m.parameterTypes.map { it.toString() } == listOf("Ljava/lang/Object;", "Ljava/lang/Object;") &&
                m.returnType == "V" &&
                m.containsLiteralString("makeUndoAndFullTranscriptChips")
            ) {
                matches.add(context.mutableClassDefBy(cls.type).methods.first { it.name == m.name && it.parameterTypes == m.parameterTypes })
            }
        }
    }
    return matches.singleOrNull() ?: throw PatchException(
        "Expected single chip builder accept(Object, Object)V with makeUndoAndFullTranscriptChips, found ${matches.size}",
    )
}

private data class ChipBuilderStateInfo(
    val chipStateClassType: String,
    val integerFieldType: String,
    val labelFullTranscript: Int,
)

private fun applyChipBuilderHooks(
    context: BytecodePatchContext,
    acceptMethod: MutableMethod,
): ChipBuilderStateInfo {
    val impl = acceptMethod.implementation
        ?: throw PatchException("Chip builder accept has no body")
    val insns = impl.instructions.toList()
    if (insns.any { it.callsRuntimeMethod("vfActionChipLabel") }) {
        throw PatchException("Chip builder accept already patched by VerbatimMode")
    }

    // Find first two consecutive String IPUT_OBJECTs on the same definingClass (Lfjp;->d, e)
    var firstIputIdx = -1
    var chipStateClassType = ""
    var arg1Reg = -1
    for (idx in 0 until insns.size - 1) {
        val i0 = insns[idx]
        val i1 = insns[idx + 1]
        if (i0.opcode != Opcode.IPUT_OBJECT || i1.opcode != Opcode.IPUT_OBJECT) continue
        val f0 = (i0 as? ReferenceInstruction)?.reference as? FieldReference ?: continue
        val f1 = (i1 as? ReferenceInstruction)?.reference as? FieldReference ?: continue
        if (f0.type == "Ljava/lang/String;" &&
            f1.type == "Ljava/lang/String;" &&
            f0.definingClass == f1.definingClass &&
            (i0 as TwoRegisterInstruction).registerB == (i1 as TwoRegisterInstruction).registerB
        ) {
            firstIputIdx = idx
            chipStateClassType = f0.definingClass
            arg1Reg = i0.registerA
            break
        }
    }
    check(firstIputIdx > 0) {
        "Could not locate consecutive String IPUT_OBJECT pair in ${acceptMethod.definingClass}->accept"
    }

    // Find integer field stored right after the two Strings (e.g. Lfjp;->b:Ljava/lang/Integer;)
    val integerFieldType = "Ljava/lang/Integer;"

    // Locate IF_NEZ guard jumping to firstIputIdx
    var guardIdx = -1
    var akbyReg = -1
    for (idx in (firstIputIdx - 1) downTo 0) {
        if (insns[idx].opcode == Opcode.IF_NEZ && targetOfBranch(insns, idx) == firstIputIdx) {
            guardIdx = idx
            akbyReg = (insns[idx] as OneRegisterInstruction).registerA
            break
        }
    }
    check(guardIdx >= 0) {
        "Could not locate IF_NEZ guard before first String IPUT_OBJECT at $firstIputIdx in accept"
    }

    // Locate LABEL_FULL_TRANSCRIPT const -> Integer.valueOf after firstIputIdx
    val fullTranscriptMatch = findConstBeforeIntegerValueOf(insns, fromIdx = firstIputIdx, expectedConst = DEFAULT_LABEL_FULL_TRANSCRIPT)
        ?: throw PatchException("Could not find LABEL_FULL_TRANSCRIPT Integer.valueOf in accept")
    check(fullTranscriptMatch.constIdx > guardIdx) {
        "Expected label injection index (${fullTranscriptMatch.constIdx}) > guardIdx ($guardIdx)"
    }

    // Apply in reverse order (5A first, then 5B) so earlier indices stay valid!
    val cReg = fullTranscriptMatch.valueReg
    check(cReg <= 15) { "Label register v$cReg exceeds 4-bit invoke range" }
    acceptMethod.addInstructions(
        fullTranscriptMatch.valueOfIdx,
        """
        invoke-static {v$cReg}, $VOICE_FIRST_RUNTIME_TYPE->vfActionChipLabel(I)I
        move-result v$cReg
        """.trimIndent(),
    )

    // 5B: Dead low register search at guardIdx; fallback to branch-free 2-arg vfResolveChipArg1 if all locals are live
    val deadTemp = findDeadLowRegister(
        instructions = insns,
        startIdx = guardIdx,
        maxRegister = minOf(15, impl.registerCount - 1),
        excludedRegisters = emptySet(),
        failOnSwitch = true,
    )
    check(akbyReg <= 15 && arg1Reg <= 15) {
        "accept registers out of range: akby=v$akbyReg arg1=v$arg1Reg"
    }
    val firstIputInsn = insns[firstIputIdx]
    if (deadTemp != null && deadTemp != akbyReg && deadTemp != arg1Reg) {
        acceptMethod.replaceInstruction(
            guardIdx,
            "invoke-static {}, $VOICE_FIRST_RUNTIME_TYPE->vfTakePendingCleaned()Ljava/lang/String;",
        )
        acceptMethod.addInstructionsWithLabels(
            guardIdx + 1,
            """
            move-result-object v$deadTemp
            if-eqz v$akbyReg, :vf_no_swap
            if-eqz v$deadTemp, :vf_no_swap
            move-object v$arg1Reg, v$deadTemp
            :vf_no_swap
            if-nez v$akbyReg, :vf_guard_pass
            """.trimIndent(),
            ExternalLabel("vf_guard_pass", firstIputInsn),
        )
    } else {
        check(akbyReg != arg1Reg) { "akbyReg == arg1Reg == v$akbyReg" }
        // Replace IF_NEZ IN-PLACE so any incoming branch targeting guardIdx still executes vfResolveChipArg1 first.
        acceptMethod.replaceInstruction(
            guardIdx,
            "invoke-static {v$akbyReg, v$arg1Reg}, $VOICE_FIRST_RUNTIME_TYPE->vfResolveChipArg1(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;",
        )
        acceptMethod.addInstructionsWithLabels(
            guardIdx + 1,
            """
            move-result-object v$arg1Reg
            if-nez v$akbyReg, :vf_guard_pass
            """.trimIndent(),
            ExternalLabel("vf_guard_pass", firstIputInsn),
        )
    }

    return ChipBuilderStateInfo(
        chipStateClassType = chipStateClassType,
        integerFieldType = integerFieldType,
        labelFullTranscript = fullTranscriptMatch.literalValue,
    )
}

private fun applyCustomUndoLabelHook(chipStateClass: MutableClass): Int {
    val candidates = chipStateClass.methods.mapNotNull { method ->
        if (method.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;", "I") &&
            method.returnType == "V"
        ) {
            val insns = method.implementation?.instructions?.toList() ?: return@mapNotNull null
            val match = findConstBeforeIntegerValueOf(insns, fromIdx = 0, expectedConst = DEFAULT_LABEL_CLEANED_UP)
                ?: return@mapNotNull null
            method to match
        } else {
            null
        }
    }
    val (targetMethod, match) = candidates.singleOrNull() ?: throw PatchException(
        "Expected single undo label method (String, I)V in ${chipStateClass.type}, found ${candidates.size}",
    )
    check(match.valueReg <= 15) { "Undo label reg v${match.valueReg} exceeds 4-bit range" }
    targetMethod.addInstructions(
        match.valueOfIdx,
        """
        invoke-static {v${match.valueReg}}, $VOICE_FIRST_RUNTIME_TYPE->vfCustomUndoLabel(I)I
        move-result v${match.valueReg}
        """.trimIndent(),
    )
    return match.literalValue
}

private fun applyChipTeardownHook(chipStateClass: MutableClass, integerFieldType: String) {
    val teardown = chipStateClass.methods.singleOrNull { m ->
        if (m.name == "<init>" || !m.parameterTypes.isEmpty() || m.returnType != "V") {
            return@singleOrNull false
        }
        val insns = m.implementation?.instructions?.toList() ?: return@singleOrNull false
        val hasIget = insns.any { insn ->
            insn.opcode == Opcode.IGET_OBJECT &&
                ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.definingClass == chipStateClass.type
        }
        val hasIntegerIput = insns.any { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
            insn.opcode == Opcode.IPUT_OBJECT &&
                ref?.definingClass == chipStateClass.type &&
                ref.type == integerFieldType
        }
        hasIget && hasIntegerIput
    } ?: throw PatchException(
        "Could not uniquely locate chip teardown ()V on ${chipStateClass.type}",
    )
    teardown.addInstructions(
        0,
        "invoke-static {}, $VOICE_FIRST_RUNTIME_TYPE->vfClearReversedChip()V",
    )
}

private fun resolveRevertHandlerMethod(context: BytecodePatchContext): MutableMethod {
    val matches = mutableListOf<MutableMethod>()
    context.classDefForEach { cls ->
        for (m in cls.methods) {
            if (m.returnType == "V" &&
                m.parameterTypes.size == 2 &&
                m.parameterTypes[0].toString() == m.parameterTypes[1].toString() &&
                m.containsLiteralString("User reverted from Full Transcript to Cleaned up text.")
            ) {
                matches.add(context.mutableClassDefBy(cls.type).methods.first { it.name == m.name && it.parameterTypes == m.parameterTypes })
            }
        }
    }
    return matches.singleOrNull() ?: throw PatchException(
        "Expected single revert handler method containing 'User reverted from Full Transcript to Cleaned up text.', found ${matches.size}",
    )
}

private fun applyRevertHandlerLabelHook(revertMethod: MutableMethod): Int {
    val insns = revertMethod.implementation?.instructions?.toList()
        ?: throw PatchException("Revert handler has no body")
    val match = findConstBeforeIntegerValueOf(insns, fromIdx = 0, expectedConst = DEFAULT_LABEL_FULL_TRANSCRIPT)
        ?: throw PatchException("Could not find LABEL_FULL_TRANSCRIPT Integer.valueOf in revert handler")
    check(match.valueReg <= 15) {
        "Revert label register v${match.valueReg} exceeds 4-bit invoke range"
    }
    revertMethod.addInstructions(
        match.valueOfIdx,
        """
        invoke-static {v${match.valueReg}}, $VOICE_FIRST_RUNTIME_TYPE->vfActionChipLabel(I)I
        move-result v${match.valueReg}
        """.trimIndent(),
    )
    return match.literalValue
}

private fun applyActionChipRendererHook(
    context: BytecodePatchContext,
    labelCleanedUp: Int,
): Int {
    data class Hit(val method: MutableMethod, val constIdx: Int, val reg: Int)
    val hits = mutableListOf<Hit>()
    context.classDefForEach { cls ->
        for (m in cls.methods) {
            if (!m.parameterTypes.isEmpty() || m.returnType != "V") continue
            val insns = m.implementation?.instructions?.toList() ?: continue
            for (idx in 0 until insns.size - 2) {
                val invInt = insns[idx]
                val cst = insns[idx + 1]
                val invGet = insns[idx + 2]
                if (invInt.opcode != Opcode.INVOKE_VIRTUAL) continue
                val intRef = (invInt as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (intRef.definingClass != "Ljava/lang/Integer;" || intRef.name != "intValue" || intRef.returnType != "I") {
                    continue
                }
                if (cst.opcode != Opcode.CONST) continue
                val lit = (cst as? NarrowLiteralInstruction)?.narrowLiteral ?: continue
                if (lit != labelCleanedUp) continue
                val reg = (cst as OneRegisterInstruction).registerA
                if (invGet.opcode != Opcode.INVOKE_VIRTUAL) continue
                val getRef = (invGet as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (getRef.definingClass == "Landroid/content/Context;" &&
                    getRef.name == "getString" &&
                    getRef.parameterTypes.map { it.toString() } == listOf("I") &&
                    (invGet as? FiveRegisterInstruction)?.registerD == reg
                ) {
                    val mutableMethod = context.mutableClassDefBy(cls.type)
                        .methods.first { it.name == m.name && it.parameterTypes == m.parameterTypes }
                    hits.add(Hit(mutableMethod, idx + 1, reg))
                }
            }
        }
    }
    val hit = hits.singleOrNull() ?: throw PatchException(
        "Expected single action-chip renderer ()V sequence [Integer.intValue -> CONST 0x${labelCleanedUp.toString(16)} -> Context.getString], found ${hits.size}",
    )
    hit.method.replaceInstruction(hit.constIdx, "move-result v${hit.reg}")
    return labelCleanedUp
}

private data class ConstBeforeValueOf(
    val constIdx: Int,
    val valueOfIdx: Int,
    val valueReg: Int,
    val literalValue: Int,
)

private fun findConstBeforeIntegerValueOf(
    insns: List<Instruction>,
    fromIdx: Int,
    expectedConst: Int,
): ConstBeforeValueOf? {
    for (idx in fromIdx until insns.size - 1) {
        val c = insns[idx]
        val v = insns[idx + 1]
        if (c.opcode != Opcode.CONST) continue
        val lit = (c as? NarrowLiteralInstruction)?.narrowLiteral ?: continue
        if (lit != expectedConst) continue
        if (v.opcode != Opcode.INVOKE_STATIC) continue
        val mref = (v as? ReferenceInstruction)?.reference as? MethodReference ?: continue
        if (mref.definingClass == "Ljava/lang/Integer;" &&
            mref.name == "valueOf" &&
            mref.parameterTypes.map { it.toString() } == listOf("I") &&
            (v as? FiveRegisterInstruction)?.registerC == (c as OneRegisterInstruction).registerA
        ) {
            return ConstBeforeValueOf(idx, idx + 1, c.registerA, lit)
        }
    }
    return null
}

// -----------------------------------------------------------------------------
// Dead-register analyzer (CFG liveness + branch-target + switch-payload guard)
// -----------------------------------------------------------------------------

internal fun findDeadLowRegister(
    instructions: List<Instruction>,
    startIdx: Int,
    maxRegister: Int,
    excludedRegisters: Set<Int> = emptySet(),
    failOnSwitch: Boolean = true,
): Int? {
    if (instructions.isEmpty() || startIdx !in instructions.indices || maxRegister < 0) {
        return null
    }
    if (instructions.any {
            it.opcode == Opcode.PACKED_SWITCH_PAYLOAD ||
                it.opcode == Opcode.SPARSE_SWITCH_PAYLOAD ||
                it.opcode == Opcode.PACKED_SWITCH ||
                it.opcode == Opcode.SPARSE_SWITCH
        }
    ) {
        if (failOnSwitch) {
            throw PatchException("Switch payload/instruction present in method; refusing speculative dead-register scan")
        }
        return null
    }

    val offsetByIndex = IntArray(instructions.size)
    val indexByOffset = HashMap<Int, Int>(instructions.size)
    var cu = 0
    for (i in instructions.indices) {
        offsetByIndex[i] = cu
        indexByOffset[cu] = i
        cu += instructions[i].codeUnits
    }

    fun resolveTarget(idx: Int): Int? =
        targetOfBranch(instructions, idx, offsetByIndex, indexByOffset)?.takeIf { it in instructions.indices }

    val succs = Array(instructions.size) { mutableListOf<Int>() }
    for (i in instructions.indices) {
        val op = instructions[i].opcode
        val fallsThrough = when (op) {
            Opcode.RETURN_VOID, Opcode.RETURN, Opcode.RETURN_WIDE, Opcode.RETURN_OBJECT,
            Opcode.THROW, Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32, -> false
            else -> true
        }
        if (fallsThrough && i + 1 < instructions.size) {
            succs[i].add(i + 1)
        }
        resolveTarget(i)?.let { target ->
            if (target !in succs[i]) succs[i].add(target)
        }
    }

    // BFS reachable indices from startIdx
    val reachable = BooleanArray(instructions.size)
    val queue = ArrayDeque<Int>()
    reachable[startIdx] = true
    queue.add(startIdx)
    while (queue.isNotEmpty()) {
        val cur = queue.removeFirst()
        for (nxt in succs[cur]) {
            if (nxt !in instructions.indices) continue
            if (!reachable[nxt]) {
                reachable[nxt] = true
                queue.add(nxt)
            }
        }
    }

    // Backward liveness over all reachable instructions for v0..vMaxRegister
    val liveIn = Array(instructions.size) { linkedSetOf<Int>() }
    val liveOut = Array(instructions.size) { linkedSetOf<Int>() }
    var changed = true
    while (changed) {
        changed = false
        for (i in (instructions.size - 1) downTo 0) {
            if (!reachable[i]) continue
            val newOut = linkedSetOf<Int>()
            for (nxt in succs[i]) {
                if (nxt in liveIn.indices) newOut.addAll(liveIn[nxt])
            }
            val (reads, writes) = instructionReadsAndWrites(instructions[i], instructions.getOrNull(i + 1))
            val newIn = linkedSetOf<Int>()
            newIn.addAll(newOut)
            newIn.removeAll(writes)
            newIn.addAll(reads)
            if (newOut != liveOut[i] || newIn != liveIn[i]) {
                liveOut[i] = newOut
                liveIn[i] = newIn
                changed = true
            }
        }
    }

    val liveAtStart = liveIn[startIdx]
    for (r in 0..maxRegister) {
        if (r !in excludedRegisters && r !in liveAtStart) {
            return r
        }
    }
    return null
}

internal fun hasIncomingBranch(instructions: List<Instruction>, targetIdx: Int): Boolean {
    val offsetByIndex = IntArray(instructions.size)
    val indexByOffset = HashMap<Int, Int>(instructions.size)
    var cu = 0
    for (i in instructions.indices) {
        offsetByIndex[i] = cu
        indexByOffset[cu] = i
        cu += instructions[i].codeUnits
    }
    for (i in instructions.indices) {
        if (targetOfBranch(instructions, i, offsetByIndex, indexByOffset) == targetIdx) {
            return true
        }
    }
    return false
}

private fun targetOfBranch(instructions: List<Instruction>, idx: Int): Int? {
    val offsetByIndex = IntArray(instructions.size)
    val indexByOffset = HashMap<Int, Int>(instructions.size)
    var cu = 0
    for (i in instructions.indices) {
        offsetByIndex[i] = cu
        indexByOffset[cu] = i
        cu += instructions[i].codeUnits
    }
    return targetOfBranch(instructions, idx, offsetByIndex, indexByOffset)
}

private fun targetOfBranch(
    instructions: List<Instruction>,
    idx: Int,
    offsetByIndex: IntArray,
    indexByOffset: Map<Int, Int>,
): Int? {
    val insn = instructions[idx]
    if (insn is com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction) {
        return insn.target.location.index
    }
    val oi = insn as? OffsetInstruction ?: return null
    return indexByOffset[offsetByIndex[idx] + oi.codeOffset]
}

private fun instructionReadsAndWrites(
    insn: Instruction,
    next: Instruction?,
): Pair<Set<Int>, Set<Int>> {
    val reads = linkedSetOf<Int>()
    val writes = linkedSetOf<Int>()
    val op = insn.opcode

    when (insn) {
        is FiveRegisterInstruction -> {
            val count = insn.registerCount
            if (count >= 1) reads.add(insn.registerC)
            if (count >= 2) reads.add(insn.registerD)
            if (count >= 3) reads.add(insn.registerE)
            if (count >= 4) reads.add(insn.registerF)
            if (count >= 5) reads.add(insn.registerG)
            return reads to writes
        }
        is RegisterRangeInstruction -> {
            val s = insn.startRegister
            for (r in s until (s + insn.registerCount)) {
                reads.add(r)
            }
            return reads to writes
        }
    }

    // Opcode.name is lowercase hyphen/slash form in dexlib2 (e.g. "if-nez", "sub-int/2addr").
    val opName = op.name.uppercase().replace('-', '_').replace('/', '_')
    if (opName.startsWith("IPUT") || opName.startsWith("APUT") || opName.startsWith("SPUT")) {
        if (insn is OneRegisterInstruction) {
            reads.add(insn.registerA)
            if (opName.contains("WIDE")) reads.add(insn.registerA + 1)
        }
        if (insn is TwoRegisterInstruction) reads.add(insn.registerB)
        if (insn is ThreeRegisterInstruction) reads.add(insn.registerC)
        return reads to writes
    }
    if (opName.startsWith("IF_") || opName.startsWith("RETURN") && op != Opcode.RETURN_VOID ||
        op == Opcode.THROW || op == Opcode.MONITOR_ENTER || op == Opcode.MONITOR_EXIT
    ) {
        if (insn is OneRegisterInstruction) {
            reads.add(insn.registerA)
            if (opName.contains("WIDE")) reads.add(insn.registerA + 1)
        }
        if (insn is TwoRegisterInstruction) reads.add(insn.registerB)
        return reads to writes
    }
    if (opName.startsWith("CHECK_CAST") || opName.startsWith("FILL_ARRAY_DATA") ||
        opName.endsWith("_2ADDR")
    ) {
        if (insn is OneRegisterInstruction) {
            reads.add(insn.registerA)
            if (opName.contains("WIDE")) reads.add(insn.registerA + 1)
            if (opName.endsWith("_2ADDR")) writes.add(insn.registerA)
        }
        if (insn is TwoRegisterInstruction) {
            reads.add(insn.registerB)
            if (opName.contains("WIDE")) reads.add(insn.registerB + 1)
        }
        return reads to writes
    }

    // Standard single-destination instructions (CONST*, MOVE*, IGET*, SGET*, AGET*, unary/binary, MOVE_RESULT*)
    if (insn is TwoRegisterInstruction) {
        reads.add(insn.registerB)
        if (opName.contains("WIDE")) reads.add(insn.registerB + 1)
    }
    if (insn is ThreeRegisterInstruction) {
        reads.add(insn.registerB)
        reads.add(insn.registerC)
    }
    if (insn is OneRegisterInstruction) {
        writes.add(insn.registerA)
        if (opName.contains("WIDE")) writes.add(insn.registerA + 1)
    }
    return reads to writes
}

// -----------------------------------------------------------------------------
// Structural DEX binding extraction & VoiceFirstConfig.<clinit> rewriting
// -----------------------------------------------------------------------------

private fun extractVoiceFirstBindings(
    context: BytecodePatchContext,
    extensionClass: MutableClass,
    onVoiceTextMethod: MutableMethod,
    s3ApplyMethod: MutableMethod,
    labelCleanedUp: Int,
    labelFullTranscript: Int,
): VoiceFirstExtractedBindings {
    val onVoiceInsns = onVoiceTextMethod.implementation!!.instructions.toList()
    // 1. VOICE_TEXT_SPANS_FIELD on param[0]
    val voiceTextProtoType = onVoiceTextMethod.parameterTypes[0].toString()
    val spansField = onVoiceInsns.firstNotNullOfOrNull { insn ->
        val f = (insn as? ReferenceInstruction)?.reference as? FieldReference
        if (insn.opcode == Opcode.IGET_OBJECT && f?.definingClass == voiceTextProtoType) f.name else null
    } ?: throw PatchException("Could not extract VOICE_TEXT_SPANS_FIELD on $voiceTextProtoType")

    // 2. Operator method on extension (0-arg returning interface/class before static surrounding helper call)
    var extOpMethod = "w"
    var textOpDesc = "Lpfg;"
    var surrHelperDesc = "Lfhz;"
    var surrHelperMethod = "a"
    var surrStateDesc = "Lpgo;"
    for (idx in 0 until onVoiceInsns.size - 2) {
        val inv = onVoiceInsns[idx]
        if (inv.opcode != Opcode.INVOKE_VIRTUAL) continue
        val mref = (inv as? ReferenceInstruction)?.reference as? MethodReference ?: continue
        if (mref.definingClass != extensionClass.type || mref.parameterTypes.isNotEmpty() || !mref.returnType.startsWith("L")) {
            continue
        }
        // Scan next few instructions for INVOKE_STATIC (retType, Z) -> surrStateDesc
        for (j in (idx + 1) until minOf(onVoiceInsns.size, idx + 14)) {
            val s = onVoiceInsns[j]
            if (s.opcode != Opcode.INVOKE_STATIC) continue
            val sref = (s as? ReferenceInstruction)?.reference as? MethodReference ?: continue
            if (sref.parameterTypes.map { it.toString() } == listOf(mref.returnType, "Z") &&
                sref.returnType.startsWith("L")
            ) {
                extOpMethod = mref.name
                textOpDesc = mref.returnType
                surrHelperDesc = sref.definingClass
                surrHelperMethod = sref.name
                surrStateDesc = sref.returnType
                break
            }
        }
    }
    val extSurrField = extensionClass.instanceFields.singleOrNull { it.type == surrStateDesc }?.name
        ?: throw PatchException("Could not extract EXTENSION_SURROUNDING_FIELD of type $surrStateDesc on ${extensionClass.type}")

    // 3. Before/Selected/After methods on surrStateDesc (verified from Fiu.G + Fix.f)
    val GMethod = extensionClass.methods.firstOrNull { findRewriteChipBranch(it) != null }
        ?: throw PatchException("Could not find FullTranscript method on ${extensionClass.type} for surrounding extraction")
    val gInsns = GMethod.implementation!!.instructions.toList()
    // Extract Fix helper from Lfix;->f(surrStateDesc, String, diffDesc)Optional
    var beforeMethod = "o"
    var selectedMethod = "m"
    var afterMethod = "n"
    val surrCharSeqMethods = mutableListOf<String>()
    for (insn in gInsns) {
        val mref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
        if (mref.definingClass == surrStateDesc &&
            mref.parameterTypes.isEmpty() &&
            mref.returnType == "Ljava/lang/CharSequence;" &&
            mref.name !in surrCharSeqMethods
        ) {
            surrCharSeqMethods.add(mref.name)
        }
    }
    // Check Lfix;->f(surrStateDesc, String, diff)Optional to confirm selected/after/before order
    val fixF = gInsns.firstNotNullOfOrNull { insn ->
        val mref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        if (insn.opcode == Opcode.INVOKE_STATIC &&
            mref != null &&
            mref.parameterTypes.size == 3 &&
            mref.parameterTypes[0].toString() == surrStateDesc &&
            mref.parameterTypes[1].toString() == "Ljava/lang/String;" &&
            mref.returnType == "Lj$/util/Optional;"
        ) {
            context.classDefByOrNull(mref.definingClass)?.methods?.firstOrNull {
                it.name == mref.name && it.parameterTypes == mref.parameterTypes
            }
        } else {
            null
        }
    }
    if (fixF != null) {
        val calls = fixF.implementation?.instructions?.mapNotNull { insn ->
            val mref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            if (mref?.definingClass == surrStateDesc && mref.returnType == "Ljava/lang/CharSequence;") mref.name else null
        }.orEmpty()
        if (calls.size >= 3) {
            selectedMethod = calls[0]
            afterMethod = calls[1]
            beforeMethod = calls[2]
        }
    }

    // 4. Span / Action / Diff / S3 fields from GMethod + s3ApplyMethod
    val spanDesc = GMethod.parameterTypes[2].toString()
    val actionDesc = gInsns.firstNotNullOfOrNull { insn ->
        val f = (insn as? ReferenceInstruction)?.reference as? FieldReference
        if (insn.opcode == Opcode.IGET_OBJECT &&
            f != null &&
            f.definingClass == spanDesc &&
            f.type.startsWith("L") &&
            f.type != "Ljava/lang/String;" &&
            gInsns.any { i2 ->
                val f2 = (i2 as? ReferenceInstruction)?.reference as? FieldReference
                i2.opcode == Opcode.IGET_OBJECT && f2?.definingClass == f.type && f2.type == "Ljava/lang/String;"
            } &&
            gInsns.any { i2 ->
                val f2 = (i2 as? ReferenceInstruction)?.reference as? FieldReference
                i2.opcode == Opcode.IGET && f2?.definingClass == f.type
            }
        ) {
            f
        } else {
            null
        }
    } ?: throw PatchException("Could not locate span->action field on $spanDesc in ${GMethod.name}")
    val spanActionField = actionDesc.name
    val actionTypeDesc = actionDesc.type

    // Span isFinal & text fields
    val spanDef = context.classDefByOrNull(spanDesc)
        ?: throw PatchException("Missing span class $spanDesc")
    val spanIsFinalField = onVoiceInsns.firstNotNullOfOrNull { insn ->
        val f = (insn as? ReferenceInstruction)?.reference as? FieldReference
        if (insn.opcode == Opcode.IGET_BOOLEAN && f?.definingClass == spanDesc) f.name else null
    } ?: spanDef.instanceFields.first { it.type == "Z" }.name
    val spanTextField = onVoiceInsns.firstNotNullOfOrNull { insn ->
        val f = (insn as? ReferenceInstruction)?.reference as? FieldReference
        if (insn.opcode == Opcode.IGET_OBJECT && f?.definingClass == spanDesc && f.type == "Ljava/lang/String;") f.name else null
    } ?: spanDef.instanceFields.first { it.type == "Ljava/lang/String;" }.name

    // Action flags (bit 0x10), intent, raw, diff
    val rewriteMatch = checkNotNull(findRewriteChipBranch(GMethod))
    val actionRawTextField = rewriteMatch.rawFieldName
    var actionFlagsField = "b"
    var actionIntentField = "c"
    var actionDiffField = "e"
    for (idx in 0 until gInsns.size - 1) {
        val insn = gInsns[idx]
        val f = (insn as? ReferenceInstruction)?.reference as? FieldReference ?: continue
        if (f.definingClass != actionTypeDesc) continue
        if (insn.opcode == Opcode.IGET && gInsns[idx + 1].opcode == Opcode.AND_INT_LIT8 &&
            (gInsns[idx + 1] as? NarrowLiteralInstruction)?.narrowLiteral == 16
        ) {
            actionFlagsField = f.name
        } else if (insn.opcode == Opcode.IGET && gInsns[idx + 1].opcode == Opcode.INVOKE_STATIC) {
            val mref = (gInsns[idx + 1] as? ReferenceInstruction)?.reference as? MethodReference
            if (mref?.parameterTypes?.map { it.toString() } == listOf("I")) {
                actionIntentField = f.name
            }
        } else if (insn.opcode == Opcode.IGET_OBJECT && f.type != "Ljava/lang/String;") {
            actionDiffField = f.name
        }
    }

    val diffTypeDesc = context.classDefByOrNull(actionTypeDesc)?.instanceFields
        ?.firstOrNull { it.name == actionDiffField }?.type
        ?: throw PatchException("Missing diff field $actionDiffField on $actionTypeDesc")
    val diffDef = context.classDefByOrNull(diffTypeDesc)
        ?: throw PatchException("Missing diff class $diffTypeDesc")
    val diffFlagsField = diffDef.instanceFields.first { it.type == "I" }.name
    val diffStrings = gInsns.mapNotNull { insn ->
        val f = (insn as? ReferenceInstruction)?.reference as? FieldReference
        if (insn.opcode == Opcode.IGET_OBJECT && f?.definingClass == diffTypeDesc && f.type == "Ljava/lang/String;") f.name else null
    }.distinct()
    val diffPrefixField = diffStrings.getOrElse(0) { "c" }
    val diffMiddleField = diffStrings.getOrElse(1) { "d" }
    val diffSuffixField = diffStrings.getOrElse(2) { "e" }

    // S3 input raw field (first String IGET_OBJECT on param0 class in s3Apply)
    val s3Insns = s3ApplyMethod.implementation!!.instructions.toList()
    val s3InputType = s3Insns.firstNotNullOfOrNull { insn ->
        if (insn.opcode == Opcode.CHECK_CAST) {
            ((insn as? ReferenceInstruction)?.reference as? TypeReference)?.type
        } else {
            null
        }
    } ?: throw PatchException("Missing S3 input CHECK_CAST in ${s3ApplyMethod.definingClass}->apply")
    val s3InputRawField = s3Insns.firstNotNullOfOrNull { insn ->
        val f = (insn as? ReferenceInstruction)?.reference as? FieldReference
        if (insn.opcode == Opcode.IGET_OBJECT && f?.definingClass == s3InputType && f.type == "Ljava/lang/String;") f.name else null
    } ?: "c"
    val s3OutputActionField = s3Insns.firstNotNullOfOrNull { insn ->
        val f = (insn as? ReferenceInstruction)?.reference as? FieldReference
        if (insn.opcode == Opcode.IPUT_OBJECT && f?.definingClass == spanDesc && f.type == actionTypeDesc) f.name else null
    } ?: spanActionField

    return VoiceFirstExtractedBindings(
        labelCleanedUp = labelCleanedUp,
        labelFullTranscript = labelFullTranscript,
        surroundingHelperClass = dexToJavaClassName(surrHelperDesc),
        surroundingHelperMethod = surrHelperMethod,
        textOperatorClass = dexToJavaClassName(textOpDesc),
        extensionSurroundingField = extSurrField,
        extensionOperatorMethod = extOpMethod,
        surroundingBeforeMethod = beforeMethod,
        surroundingSelectedMethod = selectedMethod,
        surroundingAfterMethod = afterMethod,
        voiceTextSpansField = spansField,
        spanTextField = spanTextField,
        spanIsFinalField = spanIsFinalField,
        spanActionField = spanActionField,
        actionFlagsField = actionFlagsField,
        actionIntentField = actionIntentField,
        actionRawTextField = actionRawTextField,
        actionDiffField = actionDiffField,
        diffFlagsField = diffFlagsField,
        diffPrefixField = diffPrefixField,
        diffMiddleField = diffMiddleField,
        diffSuffixField = diffSuffixField,
        s3InputRawField = s3InputRawField,
        s3OutputActionField = s3OutputActionField,
        s3OutputActionRawField = actionRawTextField,
    )
}

private fun dexToJavaClassName(desc: String): String =
    desc.removePrefix("L").removeSuffix(";").replace('/', '.')

private fun rewriteVoiceFirstConfigClinit(
    configClass: MutableClass,
    bindings: VoiceFirstExtractedBindings,
) {
    configClass.methods.removeAll { it.name == "<clinit>" }
    val clinit = ImmutableMethod(
        configClass.type,
        "<clinit>",
        emptyList(),
        "V",
        AccessFlags.STATIC.value or AccessFlags.CONSTRUCTOR.value,
        emptySet(),
        emptySet(),
        MutableMethodImplementation(2),
    ).toMutable()

    val sb = StringBuilder()
    fun putInt(name: String, value: Int) {
        sb.appendLine("const v0, 0x${value.toString(16)}")
        sb.appendLine("sput v0, $VOICE_FIRST_CONFIG_TYPE->$name:I")
    }
    fun putStr(name: String, value: String) {
        val escaped = value.replace("\\", "\\\\").replace("\"", "\\\"")
        sb.appendLine("const-string v0, \"$escaped\"")
        sb.appendLine("sput-object v0, $VOICE_FIRST_CONFIG_TYPE->$name:Ljava/lang/String;")
    }

    putInt("LABEL_CLEANED_UP", bindings.labelCleanedUp)
    putInt("LABEL_FULL_TRANSCRIPT", bindings.labelFullTranscript)
    putStr("SURROUNDING_HELPER_CLASS", bindings.surroundingHelperClass)
    putStr("SURROUNDING_HELPER_METHOD", bindings.surroundingHelperMethod)
    putStr("TEXT_OPERATOR_CLASS", bindings.textOperatorClass)
    putStr("EXTENSION_SURROUNDING_FIELD", bindings.extensionSurroundingField)
    putStr("EXTENSION_OPERATOR_METHOD", bindings.extensionOperatorMethod)
    putStr("SURROUNDING_BEFORE_METHOD", bindings.surroundingBeforeMethod)
    putStr("SURROUNDING_SELECTED_METHOD", bindings.surroundingSelectedMethod)
    putStr("SURROUNDING_AFTER_METHOD", bindings.surroundingAfterMethod)
    putStr("VOICE_TEXT_SPANS_FIELD", bindings.voiceTextSpansField)
    putStr("SPAN_TEXT_FIELD", bindings.spanTextField)
    putStr("SPAN_IS_FINAL_FIELD", bindings.spanIsFinalField)
    putStr("SPAN_ACTION_FIELD", bindings.spanActionField)
    putStr("ACTION_FLAGS_FIELD", bindings.actionFlagsField)
    putStr("ACTION_INTENT_FIELD", bindings.actionIntentField)
    putStr("ACTION_RAW_TEXT_FIELD", bindings.actionRawTextField)
    putStr("ACTION_DIFF_FIELD", bindings.actionDiffField)
    putStr("DIFF_FLAGS_FIELD", bindings.diffFlagsField)
    putStr("DIFF_PREFIX_FIELD", bindings.diffPrefixField)
    putStr("DIFF_MIDDLE_FIELD", bindings.diffMiddleField)
    putStr("DIFF_SUFFIX_FIELD", bindings.diffSuffixField)
    putStr("S3_INPUT_RAW_FIELD", bindings.s3InputRawField)
    putStr("S3_OUTPUT_ACTION_FIELD", bindings.s3OutputActionField)
    putStr("S3_OUTPUT_ACTION_RAW_FIELD", bindings.s3OutputActionRawField)
    sb.appendLine("return-void")

    clinit.addInstructions(0, sb.toString().trimIndent())
    configClass.methods.add(clinit)
}

private fun Method.containsLiteralString(needle: String): Boolean =
    implementation?.instructions?.any { insn ->
        ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == needle
    } == true

private fun Instruction.callsRuntimeMethod(methodName: String): Boolean {
    val mref = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return mref.definingClass == VOICE_FIRST_RUNTIME_TYPE && mref.name == methodName
}

private const val AGENTIC_EXTENSION_LOG_TAG = "com/google/android/apps/inputmethod/libs/agenticdictation/extension/AgenticDictationExtension"
