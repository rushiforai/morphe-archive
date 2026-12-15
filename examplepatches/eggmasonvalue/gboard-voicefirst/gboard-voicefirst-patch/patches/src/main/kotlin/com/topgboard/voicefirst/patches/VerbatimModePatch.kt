package com.topgboard.voicefirst.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import org.w3c.dom.Element

private const val VF_ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val LABEL_CLEANED_UP = 0x7f140036
private const val LABEL_FULL_TRANSCRIPT = 0x7f140037

internal val verbatimModeResourcesPatch = resourcePatch(
    description = "Inject the Verbatim Mode switch into the Rambler voice typing settings.",
) {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)

    execute {
        addVerbatimStrings()
        addVerbatimSwitch("res/xml/setting_rambler_voice_typing.xml", rambler = true)
        addVerbatimSwitch("res/xml/setting_jetson_voice.xml", rambler = false)
    }
}

/**
 * Verbatim Mode (clean v2 architecture, NO kov.G register surgery):
 *  - Cloud S3 prompt: the session Bundle builder (kov.u) gets a strict verbatim
 *    directive injected into its "user_preferences" list (see
 *    VoiceFirstRuntime.applyVerbatimSessionPreferences).
 *  - Cloud raw commit: at onVoiceText entry (kov.j) the runtime rewrites the
 *    finalized span's proto (bbhu/bbht/bbjx) into a clean non-destructive
 *    append of the raw transcript (`bbht.d`), latching the AI-cleaned text and
 *    setting INTENT_REWRITE so kov.G enters its native chip branch; kof.accept
 *    then swaps its stored raw payload for the latched cleaned text, yielding a
 *    momentary reverse "Cleaned up" chip (three label sites + the vwm renderer
 *    are fixed up so tapping it shows Undo "Full transcript").
 *  - On-device MUSE_LITE: no bogus chip (raw == bbhu guard in the runtime) and the
 *    Lite cleanup pass is skipped via `jetson_lite_skip_cleanup_byte_threshold`
 *    (see VoiceFirstRuntime.applyFlagValue).
 */
val verbatimModePatch = bytecodePatch(
    name = "Verbatim Mode",
    description = "Verbatim Mode for Rambler: commits exactly what you said (raw transcript) instead of AI-rewritten text with a one-tap 'Cleaned up' chip to swap the AI version back, skips the on-device Lite cleanup pass, and adds a toggle switch in Rambler voice typing settings.",
) {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)
    dependsOn(
        verbatimModeResourcesPatch,
        voiceFirstExtensionCarrierPatch,
        voiceFirstFlagsPatch,
        fullTranscriptChipPatch,
    )

    execute {
        val kovClass = findAgenticDictationExtension()
        patchKovSessionBundle(kovClass)
        patchKovVoiceTextFilter(kovClass)
        patchRiiS3FinalResult()
        val kofDiscovery = patchKofAccept()
        patchKqj(kofDiscovery.kqjType)
        patchKqi(kofDiscovery.akbyType)
        patchVwmLabel()
    }
}

/**
 * Discovers AgenticDictationExtension (kov): the class tagged with the
 * AgenticDictationExtension string that owns BOTH the session Bundle builder
 * (return Bundle, "session_type" + "user_preferences") and onVoiceText
 * (3 params, void, last param String). Starts from the string-tagged class
 * and falls back to a predicate search, so a stray logger-tagged class can
 * never be mistaken for kov.
 */
context(context: BytecodePatchContext)
private fun findAgenticDictationExtension(): MutableClass = with(context) {
    fun MutableClass?.hasBothHooks(): Boolean =
        this != null && methods.any { m ->
            m.returnType == "Landroid/os/Bundle;" &&
                m.containsString("session_type") && m.containsString("user_preferences")
        } && methods.any { m ->
            m.returnType == "V" && m.parameterTypes.size == 3 &&
                m.parameterTypes[2].toString() == "Ljava/lang/String;" &&
                m.containsString("onVoiceText")
        }

    findClassByStringOrNull(
        "com/google/android/apps/inputmethod/libs/agenticdictation/extension/AgenticDictationExtension",
    )?.takeIf { it.hasBothHooks() }
        ?: findClassByPredicate("AgenticDictationExtension (kov)") { cls ->
            cls.methods.any { m ->
                m.returnType == "Landroid/os/Bundle;" &&
                    m.containsString("session_type") && m.containsString("user_preferences")
            } && cls.methods.any { m ->
                m.returnType == "V" && m.parameterTypes.size == 3 &&
                    m.parameterTypes[2].toString() == "Ljava/lang/String;" &&
                    m.containsString("onVoiceText")
            }
        }
}

/**
 * Session Bundle hook (kov.u): run the Bundle through
 * VoiceFirstRuntime.applyVerbatimSessionPreferences(Bundle) on EVERY path
 * to the return. This must REPLACE the return-object instruction in place
 * (reverse order for multiple returns): stock branches may target the
 * return index directly — in 18.8.3 the `arrayList.isEmpty()` check at
 * 0171 (`if-nez v9, returnIdx`) jumps straight to the return-object, so an
 * addInstructions(retIdx, ...) insertion lands AFTER that branch target
 * and is bypassed whenever user_preferences starts out empty (the common
 * case!). Replacing the instruction at returnIdx puts the invoke-static
 * exactly at the branch target, so fallthrough and branch paths alike run
 * it before the re-emitted return-object. Only vRet is passed (the runtime
 * resolves its own context); vRet must be a low register for the
 * non-range invoke (18.8.3: vRet=v1, regs=11).
 */
context(context: BytecodePatchContext)
private fun patchKovSessionBundle(kovClass: MutableClass) = with(context) {
    val runtime = Constants.RUNTIME_CLASS
    val bundleMethod = kovClass.findMethod("AgenticDictationExtension session Bundle builder (kov.u)") { m ->
        m.returnType == "Landroid/os/Bundle;" &&
            m.containsString("user_preferences") && m.containsString("session_type")
    }
    val insns = bundleMethod.implementation!!.instructions
    val retIndices = bundleMethod.returnIndices().filter { idx ->
        insns[idx].opcode == Opcode.RETURN_OBJECT
    }
    check(retIndices.isNotEmpty()) {
        "No RETURN_OBJECT found in ${kovClass.type}->${bundleMethod.name}"
    }
    for (retIdx in retIndices.asReversed()) {
        val retReg = (insns[retIdx] as OneRegisterInstruction).registerA
        check(retReg in 0..15) {
            "kov.u return register v$retReg is not a low register for invoke-static"
        }
        bundleMethod.replaceInstruction(
            retIdx,
            "invoke-static {v$retReg}, $runtime->applyVerbatimSessionPreferences(Landroid/os/Bundle;)Landroid/os/Bundle;",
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

/**
 * onVoiceText hook (kov.j): at method entry, hand (this, voiceTextProto) to
 * VoiceFirstRuntime.filterVerbatimVoiceText, which rewrites the finalized
 * span proto in place before any stock processing sees it.
 */
context(context: BytecodePatchContext)
private fun patchKovVoiceTextFilter(kovClass: MutableClass) = with(context) {
    val runtime = Constants.RUNTIME_CLASS
    val voiceTextMethod = kovClass.findMethod("AgenticDictationExtension.onVoiceText (kov.j)") { m ->
        m.returnType == "V" && m.parameterTypes.size == 3 &&
            m.parameterTypes[2].toString() == "Ljava/lang/String;" &&
            m.containsString("onVoiceText")
    }
    voiceTextMethod.addInstructions(
        0,
        "invoke-static/range {p0 .. p1}, $runtime->filterVerbatimVoiceText(Ljava/lang/Object;Ljava/lang/Object;)V",
    )
}

/**
 * S3 final-result hook (rii.apply, the Function mapping each bbis segment
 * to a bbhu inside S3ResponseProcessor.processFinalRecognitionResults):
 *  - entry (index 0): stashS3RawSegment(bbisParam) captures bbis.c (true ASR
 *    segment text) — the parameter register is overwritten well before the
 *    return, so it cannot be read at the return site;
 *  - return (in-place replace, like kov.u): inspectS3FinalResult(bbhu)
 *    logs bbis/span/raw/intent and, when Verbatim is ON and bbis.c differs
 *    from bbht.d (bblu.e editedHistoryTextWithCursor, already edited),
 *    restores bbht.d = bbis.c so kov.j and the chip payload see spoken words.
 * Both registers are verified <= 15 for non-range invokes (18.8.3:
 * regs=13, ins=2 -> this=v11, bbis param=v12, return vRet=v11, single
 * RETURN_OBJECT).
 */
context(context: BytecodePatchContext)
private fun patchRiiS3FinalResult() = with(context) {
    val runtime = Constants.RUNTIME_CLASS
    val riiClass = findClassByPredicate("S3 final-result mapper (rii.apply)") { cls ->
        cls.methods.any { m ->
            m.containsString("maybeGetVoiceEditedText") &&
                m.containsString("The returned final result contains empty text [news3]")
        }
    }
    val applyMethod = riiClass.findMethod("rii.apply(Object) S3 final mapper") { m ->
        m.name == "apply" && m.parameterTypes.size == 1 &&
            m.parameterTypes[0].toString() == "Ljava/lang/Object;" &&
            m.returnType == "Ljava/lang/Object;" &&
            m.containsString("maybeGetVoiceEditedText") &&
            m.containsString("The returned final result contains empty text [news3]")
    }
    // Entry stash: bbis parameter register (registerCount - param words).
    var paramWords = 1 // this
    for (paramType in applyMethod.parameterTypes) {
        val t = paramType.toString()
        paramWords += if (t == "J" || t == "D") 2 else 1
    }
    // First declared parameter register = param start + width of `this` (1).
    // (18.8.3: regs=13, ins=2 -> this=v11, bbis param=v12.)
    val bbisReg = applyMethod.implementation!!.registerCount - paramWords + 1
    check(bbisReg in 0..15) {
        "rii.apply bbis parameter register v$bbisReg is not a low register for invoke-static"
    }
    applyMethod.addInstructions(
        0,
        "invoke-static {v$bbisReg}, $runtime->stashS3RawSegment(Ljava/lang/Object;)V",
    )
    // Return hook (indices recomputed after the entry insertion).
    val insns = applyMethod.implementation!!.instructions
    val retIndices = applyMethod.returnIndices().filter { idx ->
        insns[idx].opcode == Opcode.RETURN_OBJECT
    }
    check(retIndices.isNotEmpty()) {
        "No RETURN_OBJECT found in ${riiClass.type}->${applyMethod.name}"
    }
    for (retIdx in retIndices.asReversed()) {
        val retReg = (insns[retIdx] as OneRegisterInstruction).registerA
        check(retReg in 0..15) {
            "rii.apply return register v$retReg is not a low register for invoke-static"
        }
        applyMethod.replaceInstruction(
            retIdx,
            "invoke-static {v$retReg}, $runtime->inspectS3FinalResult(Ljava/lang/Object;)Ljava/lang/Object;",
        )
        applyMethod.addInstructions(
            retIdx + 1,
            """
            move-result-object v$retReg
            return-object v$retReg
            """.trimIndent(),
        )
    }
}

private data class KofDiscovery(val kqjType: String, val akbyType: String)

context(context: BytecodePatchContext)
private fun patchKofAccept(): KofDiscovery = with(context) {
    val runtime = Constants.RUNTIME_CLASS
    val kofClass = findClassByString("makeUndoAndFullTranscriptChips")
    val acceptMethod = kofClass.findMethod("kof.accept(Object, Object)") { m ->
        m.returnType == "V" &&
            m.parameterTypes.map { it.toString() } ==
            listOf("Ljava/lang/Object;", "Ljava/lang/Object;")
    }

    // Action-chip label: const 0x7f140037 ("Full transcript") -> valueOf. Inserted
    // first (highest index) so the earlier swap insertion cannot shift it; the
    // const is reached by fallthrough on every path that dispatches the chip.
    run {
        val insns = acceptMethod.implementation!!.instructions
        val constIdx = insns.withIndex().firstOrNull { (_, insn) ->
            insn.opcode == Opcode.CONST &&
                (insn as? NarrowLiteralInstruction)?.narrowLiteral == LABEL_FULL_TRANSCRIPT
        }?.index ?: -1
        check(constIdx >= 0) { "Full-transcript label const not found in ${kofClass.type}->${acceptMethod.name}" }
        val constReg = (insns[constIdx] as OneRegisterInstruction).registerA
        val nextRef = insns[constIdx + 1].methodRefOrNull()
        check(
            nextRef?.definingClass == "Ljava/lang/Integer;" && nextRef.name == "valueOf",
        ) { "Integer.valueOf after label const not found in ${kofClass.type}->${acceptMethod.name}" }
        check(
            (insns[constIdx + 1] as FiveRegisterInstruction).registerC == constReg,
        ) { "Label const register mismatch in ${kofClass.type}->${acceptMethod.name}" }
        acceptMethod.addInstructions(
            constIdx + 1,
            """
            invoke-static {v$constReg}, $runtime->vfActionChipLabel(I)I
            move-result v$constReg
            """.trimIndent(),
        )
    }

    val insns = acceptMethod.implementation!!.instructions
    val stringIputIndices = insns.indices.filter { idx ->
        insns[idx].opcode == Opcode.IPUT_OBJECT &&
            insns[idx].fieldRefOrNull()?.type == "Ljava/lang/String;"
    }
    check(stringIputIndices.size >= 2) {
        "kqj String iputs not found in ${kofClass.type}->${acceptMethod.name}"
    }
    val rawIputIdx = stringIputIndices[0]
    val committedIputIdx = stringIputIndices[1]
    val rawFieldRef = insns[rawIputIdx].fieldRefOrNull()!!
    val committedFieldRef = insns[committedIputIdx].fieldRefOrNull()!!
    val kqjType = rawFieldRef.definingClass
    check(committedFieldRef.definingClass == kqjType) {
        "kqj field type mismatch in ${kofClass.type}->${acceptMethod.name}"
    }
    val arg1Reg = (insns[rawIputIdx] as TwoRegisterInstruction).registerA
    val arg2Reg = (insns[committedIputIdx] as TwoRegisterInstruction).registerA
    val kqjReg = (insns[rawIputIdx] as TwoRegisterInstruction).registerB
    check((insns[committedIputIdx] as TwoRegisterInstruction).registerB == kqjReg) {
        "kqj register mismatch in ${kofClass.type}->${acceptMethod.name}"
    }

    // The latestUndoRange (akby) iget + its if-nez guard branch to the raw iput.
    // A block inserted directly before that iput would be skipped by the guard
    // branch (the iput is only reachable via that branch), so the swap block is
    // placed before the guard itself. The pending latch is consumed
    // UNCONDITIONALLY first (even on the akby == null path, where no swap
    // happens and the guard logs + returns) so a stale cleaned text can
    // never leak into a later utterance's chip; only the swap itself is
    // conditioned on akby != null.
    val gIgetIdx = (0 until rawIputIdx).firstOrNull { idx ->
        val ref = insns[idx].fieldRefOrNull()
        insns[idx].opcode == Opcode.IGET_OBJECT &&
            ref?.definingClass == kqjType && ref?.type != "Ljava/lang/String;" &&
            ref?.type != "Ljava/lang/Integer;" &&
            (insns[idx] as TwoRegisterInstruction).registerB == kqjReg
    } ?: error("latestUndoRange iget not found in ${kofClass.type}->${acceptMethod.name}")
    val akbyType = insns[gIgetIdx].fieldRefOrNull()!!.type
    val akbyReg = (insns[gIgetIdx] as TwoRegisterInstruction).registerA
    val guardIdx = (gIgetIdx until rawIputIdx).firstOrNull { idx ->
        insns[idx].opcode == Opcode.IF_NEZ &&
            (insns[idx] as OneRegisterInstruction).registerA == akbyReg
    } ?: error("latestUndoRange guard branch not found in ${kofClass.type}->${acceptMethod.name}")

    val excluded = setOf(arg1Reg, arg2Reg, kqjReg, akbyReg)
    val tempReg = (0 until acceptMethod.implementation!!.registerCount).firstOrNull { cand ->
        cand <= 15 && cand !in excluded &&
            runCatching {
                checkRegisterDeadFrom(insns, guardIdx, cand, "kof.accept verbatim swap temp")
            }.isSuccess
    } ?: error("No dead temp register in ${kofClass.type}->${acceptMethod.name}")

    acceptMethod.addInstructionsWithLabels(
        guardIdx,
        """
        invoke-static {}, $runtime->vfTakePendingCleaned()Ljava/lang/String;
        move-result-object v$tempReg
        if-eqz v$akbyReg, :vf_no_swap
        if-eqz v$tempReg, :vf_no_swap
        move-object v$arg1Reg, v$tempReg
        """.trimIndent(),
        ExternalLabel("vf_no_swap", insns[guardIdx]),
    )
    KofDiscovery(kqjType, akbyType)
}

context(context: BytecodePatchContext)
private fun patchKqj(kqjType: String) = with(context) {
    val runtime = Constants.RUNTIME_CLASS
    val kqjClass = mutableClassDefBy(kqjType)

    // Custom-undo label in kqj.a(String, I): const 0x7f140036 ("Cleaned up") -> valueOf.
    val aMethod = kqjClass.findMethod("kqj.a(String, I)") { m ->
        m.returnType == "V" &&
            m.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;", "I") &&
            (m.implementation?.instructions?.any {
                it.opcode == Opcode.CONST &&
                    (it as? NarrowLiteralInstruction)?.narrowLiteral == LABEL_CLEANED_UP
            } == true)
    }
    run {
        val insns = aMethod.implementation!!.instructions
        val constIdx = insns.withIndex().firstOrNull { (_, insn) ->
            insn.opcode == Opcode.CONST &&
                (insn as? NarrowLiteralInstruction)?.narrowLiteral == LABEL_CLEANED_UP
        }?.index ?: -1
        check(constIdx >= 0) { "Cleaned-up label const not found in ${kqjClass.type}->${aMethod.name}" }
        val constReg = (insns[constIdx] as OneRegisterInstruction).registerA
        val nextRef = insns[constIdx + 1].methodRefOrNull()
        check(
            nextRef?.definingClass == "Ljava/lang/Integer;" && nextRef.name == "valueOf",
        ) { "Integer.valueOf after label const not found in ${kqjClass.type}->${aMethod.name}" }
        check((insns[constIdx + 1] as FiveRegisterInstruction).registerC == constReg) {
            "Label const register mismatch in ${kqjClass.type}->${aMethod.name}"
        }
        aMethod.addInstructions(
            constIdx + 1,
            """
            invoke-static {v$constReg}, $runtime->vfCustomUndoLabel(I)I
            move-result v$constReg
            """.trimIndent(),
        )
    }

    // Session teardown kqj.c(): the ()V method that reads the akca field and
    // nulls the Integer chunk field (b() has no iget, so this is unambiguous).
    val cMethod = kqjClass.findMethod("kqj.c teardown") { m ->
        m.returnType == "V" && m.parameterTypes.isEmpty() &&
            (m.implementation?.instructions?.any {
                it.opcode == Opcode.IGET_OBJECT &&
                    it.fieldRefOrNull()?.definingClass == kqjType
            } == true) &&
            (m.implementation?.instructions?.any {
                it.opcode == Opcode.IPUT_OBJECT &&
                    it.fieldRefOrNull()?.definingClass == kqjType &&
                    it.fieldRefOrNull()?.type == "Ljava/lang/Integer;"
            } == true)
    }
    cMethod.addInstructions(
        0,
        "invoke-static {}, $runtime->vfClearReversedChip()V",
    )
}

context(context: BytecodePatchContext)
private fun patchKqi(akbyType: String) = with(context) {
    val runtime = Constants.RUNTIME_CLASS
    val kqiClass = findClassByString("User reverted from Full Transcript to Cleaned up text.")
    val aMethod = kqiClass.findMethod("kqi.a(akby, akby)") { m ->
        m.returnType == "V" &&
            m.parameterTypes.map { it.toString() } == listOf(akbyType, akbyType) &&
            (m.implementation?.instructions?.any {
                it.opcode == Opcode.CONST &&
                    (it as? NarrowLiteralInstruction)?.narrowLiteral == LABEL_FULL_TRANSCRIPT
            } == true)
    }
    val insns = aMethod.implementation!!.instructions
    val constIdx = insns.withIndex().firstOrNull { (_, insn) ->
        insn.opcode == Opcode.CONST &&
            (insn as? NarrowLiteralInstruction)?.narrowLiteral == LABEL_FULL_TRANSCRIPT
    }?.index ?: -1
    check(constIdx >= 0) { "Full-transcript label const not found in ${kqiClass.type}->${aMethod.name}" }
    val constReg = (insns[constIdx] as OneRegisterInstruction).registerA
    val nextRef = insns[constIdx + 1].methodRefOrNull()
    check(
        nextRef?.definingClass == "Ljava/lang/Integer;" && nextRef.name == "valueOf",
    ) { "Integer.valueOf after label const not found in ${kqiClass.type}->${aMethod.name}" }
    check((insns[constIdx + 1] as FiveRegisterInstruction).registerC == constReg) {
        "Label const register mismatch in ${kqiClass.type}->${aMethod.name}"
    }
    aMethod.addInstructions(
        constIdx + 1,
        """
        invoke-static {v$constReg}, $runtime->vfActionChipLabel(I)I
        move-result v$constReg
        """.trimIndent(),
    )
}

private fun hasVwmLabelPattern(rawInsns: Iterable<Instruction>): Boolean {
    val insns = rawInsns.toList()
    return (0 until insns.size - 2).any { i ->
        val ref = insns[i].methodRefOrNull()
        insns[i].opcode == Opcode.INVOKE_VIRTUAL &&
            ref?.definingClass == "Ljava/lang/Integer;" && ref.name == "intValue" &&
            ref.returnType == "I" &&
            insns[i + 1].opcode == Opcode.CONST &&
            (insns[i + 1] as? NarrowLiteralInstruction)?.narrowLiteral == LABEL_CLEANED_UP &&
            insns[i + 2].methodRefOrNull()?.name == "getString"
    }
}

context(context: BytecodePatchContext)
private fun patchVwmLabel() = with(context) {
    val vwmClass = findClassByPredicate("vwm action-chip renderer") { cls ->
        cls.methods.any { m ->
            m.returnType == "V" && m.parameterTypes.isEmpty() &&
                (m.implementation?.instructions?.let { hasVwmLabelPattern(it) } == true)
        }
    }
    val tMethod = vwmClass.findMethod("vwm label method") { m ->
        m.returnType == "V" && m.parameterTypes.isEmpty() &&
            (m.implementation?.instructions?.let { hasVwmLabelPattern(it) } == true)
    }
    val insns = tMethod.implementation!!.instructions
    val invokeIdx = (0 until insns.size - 2).firstOrNull { i ->
        val ref = insns[i].methodRefOrNull()
        insns[i].opcode == Opcode.INVOKE_VIRTUAL &&
            ref?.definingClass == "Ljava/lang/Integer;" && ref.name == "intValue" &&
            ref.returnType == "I" &&
            insns[i + 1].opcode == Opcode.CONST &&
            (insns[i + 1] as? NarrowLiteralInstruction)?.narrowLiteral == LABEL_CLEANED_UP &&
            insns[i + 2].methodRefOrNull()?.name == "getString"
    } ?: error("vwm label pattern not found in ${vwmClass.type}->${tMethod.name}")
    val constIdx = invokeIdx + 1
    val constReg = (insns[constIdx] as OneRegisterInstruction).registerA
    check((insns[invokeIdx] as FiveRegisterInstruction).registerC == constReg) {
        "vwm intValue() receiver register mismatch in ${vwmClass.type}->${tMethod.name}"
    }
    check((insns[constIdx + 1] as FiveRegisterInstruction).registerD == constReg) {
        "vwm getString() argument register mismatch in ${vwmClass.type}->${tMethod.name}"
    }
    // Stock discards the intValue() result and hardcodes LABEL_CLEANED_UP in the
    // const that immediately overwrites the same register. Replacing that const
    // with the move-result makes the renderer honor the dynamic label resource
    // (stock behavior is preserved: stock always supplies LABEL_CLEANED_UP).
    tMethod.replaceInstruction(constIdx, "move-result v$constReg")
}

// ---------------------------------------------------------------------------
// Dead-register verification (fail-loud; never guess a scratch register)
// ---------------------------------------------------------------------------

private val PURE_WRITE_ONE_REGISTER = setOf(
    Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_WIDE, Opcode.MOVE_RESULT_OBJECT,
    Opcode.MOVE_EXCEPTION,
    Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_HIGH16,
    Opcode.CONST_WIDE_16, Opcode.CONST_WIDE_32, Opcode.CONST_WIDE, Opcode.CONST_WIDE_HIGH16,
    Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO, Opcode.CONST_CLASS,
    Opcode.SGET, Opcode.SGET_WIDE, Opcode.SGET_OBJECT, Opcode.SGET_BOOLEAN,
    Opcode.SGET_BYTE, Opcode.SGET_CHAR, Opcode.SGET_SHORT,
    Opcode.NEW_INSTANCE, Opcode.NEW_ARRAY,
)

private val PURE_WRITE_TWO_REGISTERS = setOf(
    Opcode.MOVE, Opcode.MOVE_WIDE, Opcode.MOVE_OBJECT,
    Opcode.MOVE_FROM16, Opcode.MOVE_WIDE_FROM16, Opcode.MOVE_OBJECT_FROM16,
    Opcode.MOVE_16, Opcode.MOVE_WIDE_16, Opcode.MOVE_OBJECT_16,
    Opcode.IGET, Opcode.IGET_WIDE, Opcode.IGET_OBJECT, Opcode.IGET_BOOLEAN,
    Opcode.IGET_BYTE, Opcode.IGET_CHAR, Opcode.IGET_SHORT,
    Opcode.ARRAY_LENGTH, Opcode.CHECK_CAST, Opcode.INSTANCE_OF,
)

private fun registersOf(insn: Instruction): List<Int> = when (insn) {
    is RegisterRangeInstruction ->
        (insn.startRegister until insn.startRegister + insn.registerCount).toList()
    is FiveRegisterInstruction ->
        listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG)
    is ThreeRegisterInstruction ->
        listOf(insn.registerA, insn.registerB, insn.registerC)
    is TwoRegisterInstruction ->
        listOf(insn.registerA, insn.registerB)
    is OneRegisterInstruction ->
        listOf(insn.registerA)
    else -> emptyList()
}

private fun isPureWriteTo(insn: Instruction, reg: Int): Boolean = when (insn) {
    is RegisterRangeInstruction, is FiveRegisterInstruction -> false
    is ThreeRegisterInstruction ->
        insn.registerA == reg && insn.registerB != reg && insn.registerC != reg
    is TwoRegisterInstruction ->
        insn.registerA == reg && insn.registerB != reg && insn.opcode in PURE_WRITE_TWO_REGISTERS
    is OneRegisterInstruction ->
        insn.registerA == reg && insn.opcode in PURE_WRITE_ONE_REGISTER
    else -> false
}

/**
 * Fails unless [reg] is dead at [fromIdx]: its first mention at/after [fromIdx]
 * (linear scan) must be a pure write, and no branch in the method may target a
 * later read of the register (which could skip that write). Switch payloads
 * make target analysis unreliable, so their presence fails loud.
 */
private fun checkRegisterDeadFrom(
    insns: List<Instruction>,
    fromIdx: Int,
    reg: Int,
    description: String,
) {
    check(fromIdx in insns.indices) { "$description: insertion index $fromIdx out of range" }
    val addresses = IntArray(insns.size)
    val indexByAddress = HashMap<Int, Int>()
    var address = 0
    for (i in insns.indices) {
        addresses[i] = address
        indexByAddress[address] = i
        address += insns[i].codeUnits
    }
    var written = false
    val readIndices = mutableListOf<Int>()
    for (i in fromIdx until insns.size) {
        val insn = insns[i]
        check(
            insn.opcode != Opcode.PACKED_SWITCH_PAYLOAD &&
                insn.opcode != Opcode.SPARSE_SWITCH_PAYLOAD,
        ) { "$description: switch payload present, cannot verify v$reg liveness" }
        if (reg !in registersOf(insn)) continue
        if (isPureWriteTo(insn, reg)) {
            written = true
        } else {
            check(written) {
                "$description: v$reg is read before it is written at instruction $i (${insn.opcode})"
            }
            readIndices.add(i)
        }
    }
    if (readIndices.isEmpty()) return
    val readSet = readIndices.toSet()
    for (i in insns.indices) {
        val insn = insns[i] as? OffsetInstruction ?: continue
        val targetIdx = indexByAddress[addresses[i] + insn.codeOffset] ?: continue
        check(targetIdx !in readSet) {
            "$description: branch at instruction $i targets read of v$reg at $targetIdx"
        }
    }
}

// ---------------------------------------------------------------------------
// Settings resources
// ---------------------------------------------------------------------------

context(context: ResourcePatchContext)
private fun addVerbatimStrings() = with(context) {
    document("res/values/strings.xml").use { doc ->
        val resources = doc.documentElement
        val existing = mutableSetOf<String>()
        val strings = resources.getElementsByTagName("string")
        for (i in 0 until strings.length) {
            (strings.item(i) as? Element)?.getAttribute("name")?.let { existing.add(it) }
        }
        for ((name, value) in listOf(
            "vf_verbatim_mode_title" to "Verbatim mode",
            "vf_verbatim_mode_summary" to "Commit exactly what you said; Cleaned up chip swaps AI text back",
        )) {
            if (name !in existing) {
                val title = doc.createElement("string")
                title.setAttribute("name", name)
                title.textContent = value
                resources.appendChild(title)
            }
        }
    }
}

context(context: ResourcePatchContext)
private fun addVerbatimSwitch(path: String, rambler: Boolean) = with(context) {
    val file = get(path, false)
    check(file.exists()) { "Settings XML not found: $path" }
    document(path).use { doc ->
        val screen = doc.documentElement
        val all = screen.getElementsByTagName("*")
        for (i in 0 until all.length) {
            val el = all.item(i) as? Element ?: continue
            val key = el.getAttributeNS(VF_ANDROID_NS, "android:key")
                .ifBlank { el.getAttribute("android:key") }
            if (key == "vf_verbatim_mode") return@use
        }
        val row = doc.createElement("SwitchPreferenceCompat")
        row.setAttributeNS(VF_ANDROID_NS, "android:key", "vf_verbatim_mode")
        row.setAttributeNS(VF_ANDROID_NS, "android:title", "@string/vf_verbatim_mode_title")
        row.setAttributeNS(VF_ANDROID_NS, "android:summary", "@string/vf_verbatim_mode_summary")
        row.setAttributeNS(VF_ANDROID_NS, "android:persistent", "true")
        row.setAttributeNS(VF_ANDROID_NS, "android:defaultValue", "false")
        // Icon: every stock row in these screens carries a drawable icon, and
        // SwitchPreferenceCompat aligns its title/summary to that icon slot;
        // without one the Verbatim row sits flush left, misaligned with
        // Contact names / Remember corrected words. Reuse the transcript
        // document drawable (id 0x7f080411 in 18.8.3) only when that resource
        // actually exists in the decoded tree — the literal name
        // `drawable_0x7f080411` does not exist in the 18.8.3 resource table
        // (its entry is `_0_resource_name_obfuscated_res_0x7f080411`), so try
        // both spellings and otherwise keep the row icon-less rather than
        // breaking the aapt2 link with a dangling reference.
        for (iconName in listOf(
            "drawable_0x7f080411",
            "_0_resource_name_obfuscated_res_0x7f080411",
        )) {
            val iconExists = runCatching {
                get("res/drawable/$iconName.xml", false).exists()
            }.getOrDefault(false)
            if (iconExists) {
                row.setAttributeNS(VF_ANDROID_NS, "android:icon", "@drawable/$iconName")
                break
            }
        }
        if (rambler) {
            // Category #1, right after the stock SwitchPreferenceCompat row
            // (found by tag within the first PreferenceCategory, not by raw
            // index: DOM whitespace text nodes make indices fragile).
            var stockSwitch: Element? = null
            val categories = screen.getElementsByTagName("*")
            for (i in 0 until categories.length) {
                val el = categories.item(i) as? Element ?: continue
                if (!el.tagName.endsWith("PreferenceCategory")) continue
                for (j in 0 until el.childNodes.length) {
                    val child = el.childNodes.item(j) as? Element ?: continue
                    if (child.tagName == "SwitchPreferenceCompat") {
                        stockSwitch = child
                        break
                    }
                }
                if (stockSwitch != null) break
            }
            val stock = stockSwitch
                ?: error("Stock SwitchPreferenceCompat not found in $path")
            val parent = stock.parentNode
                ?: error("Stock SwitchPreferenceCompat has no parent in $path")
            parent.insertBefore(row, stock.nextSibling)
        } else {
            var category: Element? = null
            for (j in 0 until screen.childNodes.length) {
                val child = screen.childNodes.item(j) as? Element ?: continue
                if (child.tagName.endsWith("PreferenceCategory")) {
                    category = child
                    break
                }
            }
            val cat = category ?: error("PreferenceCategory not found in $path")
            screen.insertBefore(row, cat)
        }
    }
}
