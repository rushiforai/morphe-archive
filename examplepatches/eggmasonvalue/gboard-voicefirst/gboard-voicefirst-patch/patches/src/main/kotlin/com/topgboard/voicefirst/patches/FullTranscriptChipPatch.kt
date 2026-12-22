package com.topgboard.voicefirst.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

val fullTranscriptChipPatch = bytecodePatch(
    name = "Full Transcript Suggestion Chip",
    description = "Surfaces Gboard's native momentary 'Full transcript' chip whenever Rambler AI altered what you said, backed by universal ThreadLocal raw-ASR segment capture.",
) {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)
    dependsOn(voiceFirstExtensionCarrierPatch, voiceFirstFlagsPatch)

    execute {
        patchCommitIntentRewriteHook()
        val s3Fields = patchS3FinalResultCapture()
        rewriteS3RuntimeBridges(s3Fields)
    }
}

context(context: BytecodePatchContext)
private fun patchCommitIntentRewriteHook() = with(context) {
    // Discover UserIntent enum's INTENT_REWRITE field dynamically
    val intentEnumClass = findClassByPredicate("Rambler UserIntent enum") { cls ->
        cls.containsString("INTENT_REWRITE") && cls.containsString("DEFAULT_INTENT_DICTATION")
    }
    val intentEnumClinit = intentEnumClass.findMethod("<clinit>") { it.name == "<clinit>" }
    val rewriteFieldRef = run {
        val insns = intentEnumClinit.implementation!!.instructions
        var found: String? = null
        for (i in insns.indices) {
            if (insns[i].stringLiteralOrNull() == "INTENT_REWRITE") {
                for (j in i + 1 until minOf(insns.size, i + 8)) {
                    val ref = insns[j].fieldRefOrNull()
                    if (insns[j].opcode == Opcode.SPUT_OBJECT && ref?.definingClass == intentEnumClass.type) {
                        found = ref.toString()
                        break
                    }
                }
            }
            if (found != null) break
        }
        found ?: error("INTENT_REWRITE field not found in ${intentEnumClass.type}")
    }

    // Discover AgenticDictationExtension and its text-commit method
    val extClass = findClassByPredicate("AgenticDictationExtension") { cls ->
        cls.containsString("com/google/android/apps/inputmethod/libs/agenticdictation/extension/AgenticDictationExtension") &&
            cls.methods.any { m ->
                m.implementation?.instructions?.any {
                    it.opcode == Opcode.SGET_OBJECT && it.fieldRefOrNull()?.toString() == rewriteFieldRef
                } == true
            }
    }
    val commitMethod = extClass.findMethod("AgenticDictationExtension.commitVoiceText") { m ->
        m.implementation?.instructions?.any {
            it.opcode == Opcode.SGET_OBJECT && it.fieldRefOrNull()?.toString() == rewriteFieldRef
        } == true
    }

    val insns = commitMethod.implementation!!.instructions
    val sgetIdx = insns.indexOfFirst {
        it.opcode == Opcode.SGET_OBJECT && it.fieldRefOrNull()?.toString() == rewriteFieldRef
    }
    check(sgetIdx >= 2) { "INTENT_REWRITE comparison not found in ${extClass.type}->${commitMethod.name}" }

    check(
        insns[sgetIdx + 1].opcode == Opcode.IF_NE &&
            insns[sgetIdx + 2].opcode == Opcode.CONST_4 &&
            insns[sgetIdx + 3].opcode == Opcode.GOTO &&
            insns[sgetIdx + 4].opcode == Opcode.CONST_4 &&
            insns[sgetIdx + 5].opcode == Opcode.IF_EQZ,
    ) { "Unexpected INTENT_REWRITE branch shape in ${extClass.type}->${commitMethod.name}" }

    val boolReg = (insns[sgetIdx + 5] as OneRegisterInstruction).registerA
    val committedReg = (insns[sgetIdx - 1] as TwoRegisterInstruction).registerA

    val moveAppended = insns.subList(maxOf(0, sgetIdx - 6), sgetIdx)
        .lastOrNull { it.opcode == Opcode.MOVE_FROM16 } as? TwoRegisterInstruction
        ?: error("Could not find isAppendedSpan register before INTENT_REWRITE")
    val appendedHighReg = moveAppended.registerA
    val scratchLowReg = moveAppended.registerB

    val rawFieldInstIdx = (sgetIdx + 6 until minOf(insns.size, sgetIdx + 30)).firstOrNull { idx ->
        insns[idx].opcode == Opcode.IGET_OBJECT &&
            insns[idx].fieldRefOrNull()?.type == "Ljava/lang/String;"
    } ?: error("Could not find action raw transcript field read after INTENT_REWRITE")
    val rawFieldInst = insns[rawFieldInstIdx] as TwoRegisterInstruction
    val actionReg = rawFieldInst.registerB
    val rawFieldRef = insns[rawFieldInstIdx].fieldRefOrNull()!!

    check(boolReg in 0..15) { "boolReg v$boolReg is not a low register" }
    check(committedReg in 0..15) { "committedReg v$committedReg is not a low register" }
    check(actionReg in 0..15) { "actionReg v$actionReg is not a low register" }
    check(scratchLowReg in 0..15) { "scratchLowReg v$scratchLowReg is not a low register" }
    checkRegisterDeadFrom(
        insns,
        sgetIdx + 5,
        scratchLowReg,
        "${extClass.type}->${commitMethod.name} isAppendedSpan scratch",
    )

    val targetIfEqz = insns[sgetIdx + 5]
    commitMethod.addInstructionsWithLabels(
        sgetIdx + 5,
        """
        if-nez v$boolReg, :vf_keep_rewrite
        iget-object v$boolReg, v$actionReg, $rawFieldRef
        move/from16 v$scratchLowReg, v$appendedHighReg
        invoke-static {v$boolReg, v$committedReg, v$scratchLowReg}, ${Constants.RUNTIME_CLASS}->shouldShowFullTranscriptForDictation(Ljava/lang/String;Ljava/lang/String;Z)Z
        move-result v$boolReg
        """.trimIndent(),
        ExternalLabel("vf_keep_rewrite", targetIfEqz),
    )
}

private data class S3ProtoFields(
    val segmentType: String,
    val segmentTextField: String,
    val finalResultType: String,
    val spanTextField: String,
    val actionField: String,
    val actionType: String,
    val actionRawField: String,
    val actionIntentField: String,
)

/**
 * Hooks the S3ResponseProcessor final-result mapper Function.apply(Object)Object:
 *  - Entry (index 0): stashS3RawSegment(segmentParam) captures raw ASR segment text in a ThreadLocal.
 *  - Every RETURN_OBJECT (in-place replace): inspectS3FinalResult(result) restores raw ASR text
 *    into the action proto (preserving leading whitespace) in both Faithful Mode and stock mode.
 *
 * Also discovers all obfuscated S3 proto field references straight from apply's bytecode so
 * VoiceFirstRuntime bridge methods have zero hardcoded R8 names.
 */
context(context: BytecodePatchContext)
private fun patchS3FinalResultCapture(): S3ProtoFields = with(context) {
    val runtime = Constants.RUNTIME_CLASS
    val mapperClass = findClassByPredicate("S3 final-result mapper") { cls ->
        cls.methods.any { m ->
            m.containsString("maybeGetVoiceEditedText") &&
                m.containsString("The returned final result contains empty text [news3]")
        }
    }
    val applyMethod = mapperClass.findMethod("S3 final-result mapper apply(Object)") { m ->
        m.name == "apply" && m.parameterTypes.size == 1 &&
            m.parameterTypes[0].toString() == "Ljava/lang/Object;" &&
            m.returnType == "Ljava/lang/Object;" &&
            m.containsString("maybeGetVoiceEditedText") &&
            m.containsString("The returned final result contains empty text [news3]")
    }

    val insns = applyMethod.implementation!!.instructions

    // 1. Discover segment proto type (first CHECK_CAST at entry) and its String text field
    val segmentCast = insns.firstOrNull { it.opcode == Opcode.CHECK_CAST } as? ReferenceInstruction
        ?: error("Segment CHECK_CAST not found in ${mapperClass.type}->${applyMethod.name}")
    val segmentType = (segmentCast.reference as TypeReference).type
    val segmentTextField = insns.firstNotNullOfOrNull { insn ->
        val ref = insn.fieldRefOrNull()
        if (insn.opcode == Opcode.IGET_OBJECT &&
            ref != null &&
            ref.definingClass == segmentType &&
            ref.type == "Ljava/lang/String;"
        ) {
            ref.toString()
        } else {
            null
        }
    } ?: error("Raw segment String field on $segmentType not found in ${mapperClass.type}->${applyMethod.name}")

    // 2. Discover final-result proto type (CHECK_CAST before RETURN_OBJECT)
    val lastRetIdx = applyMethod.returnIndices().lastOrNull { insns[it].opcode == Opcode.RETURN_OBJECT }
        ?: error("No RETURN_OBJECT found in ${mapperClass.type}->${applyMethod.name}")
    val finalCast = (lastRetIdx - 1 downTo 0).firstNotNullOfOrNull { idx ->
        val insn = insns[idx]
        if (insn.opcode == Opcode.CHECK_CAST) {
            (insn as ReferenceInstruction).reference as? TypeReference
        } else {
            null
        }
    } ?: error("Final-result CHECK_CAST not found in ${mapperClass.type}->${applyMethod.name}")
    val finalResultType = finalCast.type

    // 3. First String IPUT_OBJECT on finalResultType is the span text field (proto field 1)
    val spanTextField = insns.firstNotNullOfOrNull { insn ->
        val ref = insn.fieldRefOrNull()
        if (insn.opcode == Opcode.IPUT_OBJECT &&
            ref != null &&
            ref.definingClass == finalResultType &&
            ref.type == "Ljava/lang/String;"
        ) {
            ref.toString()
        } else {
            null
        }
    } ?: error("Span text field on $finalResultType not found in ${mapperClass.type}->${applyMethod.name}")

    // 4. Non-String IPUT_OBJECT on finalResultType is the action proto field
    val actionFieldRef = insns.firstNotNullOfOrNull { insn ->
        val ref = insn.fieldRefOrNull()
        if (insn.opcode == Opcode.IPUT_OBJECT &&
            ref != null &&
            ref.definingClass == finalResultType &&
            ref.type != "Ljava/lang/String;"
        ) {
            ref
        } else {
            null
        }
    } ?: error("Action field on $finalResultType not found in ${mapperClass.type}->${applyMethod.name}")
    val actionType = actionFieldRef.type

    // 5. String IPUT_OBJECT on actionType is the raw-transcript field
    val actionRawField = insns.firstNotNullOfOrNull { insn ->
        val ref = insn.fieldRefOrNull()
        if (insn.opcode == Opcode.IPUT_OBJECT &&
            ref != null &&
            ref.definingClass == actionType &&
            ref.type == "Ljava/lang/String;"
        ) {
            ref.toString()
        } else {
            null
        }
    } ?: error("Raw transcript field on $actionType not found in ${mapperClass.type}->${applyMethod.name}")

    // 6. Int IPUT on actionType right after an INVOKE_VIRTUAL returning I is the intent field
    val actionIntentField = (2 until insns.size).firstNotNullOfOrNull { idx ->
        val insn = insns[idx]
        val ref = insn.fieldRefOrNull()
        if (insn.opcode == Opcode.IPUT &&
            ref != null &&
            ref.definingClass == actionType &&
            ref.type == "I" &&
            insns[idx - 1].opcode == Opcode.MOVE_RESULT &&
            insns[idx - 2].methodRefOrNull()?.returnType == "I"
        ) {
            ref.toString()
        } else {
            null
        }
    } ?: error("Intent field on $actionType not found in ${mapperClass.type}->${applyMethod.name}")

    // Entry stash hook: param register = registerCount - (1 + paramWords) + 1
    var paramWords = 1
    for (paramType in applyMethod.parameterTypes) {
        val t = paramType.toString()
        paramWords += if (t == "J" || t == "D") 2 else 1
    }
    val segmentParamReg = applyMethod.implementation!!.registerCount - paramWords + 1
    check(segmentParamReg in 0..15) {
        "${mapperClass.type}->${applyMethod.name} segment param v$segmentParamReg is not a low register"
    }
    applyMethod.addInstructions(
        0,
        "invoke-static {v$segmentParamReg}, $runtime->stashS3RawSegment(Ljava/lang/Object;)V",
    )

    // In-place return hook (recompute indices after entry insertion)
    val updatedInsns = applyMethod.implementation!!.instructions
    val retIndices = applyMethod.returnIndices().filter { idx ->
        updatedInsns[idx].opcode == Opcode.RETURN_OBJECT
    }
    check(retIndices.isNotEmpty()) {
        "No RETURN_OBJECT found in ${mapperClass.type}->${applyMethod.name}"
    }
    for (retIdx in retIndices.asReversed()) {
        val retReg = (updatedInsns[retIdx] as OneRegisterInstruction).registerA
        check(retReg in 0..15) {
            "${mapperClass.type}->${applyMethod.name} return reg v$retReg is not a low register"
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

    S3ProtoFields(
        segmentType = segmentType,
        segmentTextField = segmentTextField,
        finalResultType = finalResultType,
        spanTextField = spanTextField,
        actionField = actionFieldRef.toString(),
        actionType = actionType,
        actionRawField = actionRawField,
        actionIntentField = actionIntentField,
    )
}

context(context: BytecodePatchContext)
private fun rewriteS3RuntimeBridges(fields: S3ProtoFields) = with(context) {
    val runtimeClass = mutableClassDefBy(Constants.RUNTIME_CLASS)

    // static String readS3SegmentTextHost(Object bbis)
    val readSeg = runtimeClass.findMethod("readS3SegmentTextHost") {
        it.name == "readS3SegmentTextHost" && it.parameterTypes.size == 1
    }
    replaceMethodBody(
        runtimeClass,
        readSeg,
        registerCount = 2,
        smali = """
            instance-of v0, p0, ${fields.segmentType}
            if-eqz v0, :ret_null
            check-cast p0, ${fields.segmentType}
            iget-object v0, p0, ${fields.segmentTextField}
            return-object v0
            :ret_null
            const/4 v0, 0x0
            return-object v0
        """.trimIndent(),
    )

    // static String readS3ActionRawHost(Object bbhu)
    val readRaw = runtimeClass.findMethod("readS3ActionRawHost") {
        it.name == "readS3ActionRawHost" && it.parameterTypes.size == 1
    }
    replaceMethodBody(
        runtimeClass,
        readRaw,
        registerCount = 2,
        smali = """
            instance-of v0, p0, ${fields.finalResultType}
            if-eqz v0, :ret_null
            check-cast p0, ${fields.finalResultType}
            iget-object v0, p0, ${fields.actionField}
            if-eqz v0, :ret_null
            iget-object v0, v0, ${fields.actionRawField}
            return-object v0
            :ret_null
            const/4 v0, 0x0
            return-object v0
        """.trimIndent(),
    )

    // static void writeS3ActionRawHost(Object bbhu, String text)
    val writeRaw = runtimeClass.findMethod("writeS3ActionRawHost") {
        it.name == "writeS3ActionRawHost" && it.parameterTypes.size == 2
    }
    replaceMethodBody(
        runtimeClass,
        writeRaw,
        registerCount = 3,
        smali = """
            instance-of v0, p0, ${fields.finalResultType}
            if-eqz v0, :done
            check-cast p0, ${fields.finalResultType}
            iget-object v0, p0, ${fields.actionField}
            if-eqz v0, :done
            iput-object p1, v0, ${fields.actionRawField}
            :done
            return-void
        """.trimIndent(),
    )

    // static String readS3SpanTextHost(Object bbhu)
    val readSpan = runtimeClass.findMethod("readS3SpanTextHost") {
        it.name == "readS3SpanTextHost" && it.parameterTypes.size == 1
    }
    replaceMethodBody(
        runtimeClass,
        readSpan,
        registerCount = 2,
        smali = """
            instance-of v0, p0, ${fields.finalResultType}
            if-eqz v0, :ret_null
            check-cast p0, ${fields.finalResultType}
            iget-object v0, p0, ${fields.spanTextField}
            return-object v0
            :ret_null
            const/4 v0, 0x0
            return-object v0
        """.trimIndent(),
    )

    // static int readS3IntentHost(Object bbhu)
    val readIntent = runtimeClass.findMethod("readS3IntentHost") {
        it.name == "readS3IntentHost" && it.parameterTypes.size == 1
    }
    replaceMethodBody(
        runtimeClass,
        readIntent,
        registerCount = 2,
        smali = """
            instance-of v0, p0, ${fields.finalResultType}
            if-eqz v0, :ret_zero
            check-cast p0, ${fields.finalResultType}
            iget-object v0, p0, ${fields.actionField}
            if-eqz v0, :ret_zero
            iget v0, v0, ${fields.actionIntentField}
            return v0
            :ret_zero
            const/4 v0, 0x0
            return v0
        """.trimIndent(),
    )
}
