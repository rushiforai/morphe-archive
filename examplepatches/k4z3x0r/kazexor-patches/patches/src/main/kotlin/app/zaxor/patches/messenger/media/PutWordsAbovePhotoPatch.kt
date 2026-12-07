// patches/src/main/kotlin/app/zaxor/patches/messenger/media/PutWordsAbovePhotoPatch.kt
// Kotlin / Morphe Patcher 2.7 / Send typed composer caption before media so words appear above the photo

package app.zaxor.patches.messenger.media

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_MEDIA
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.IMMUTABLE_LIST
import app.zaxor.patches.messenger.shared.MessengerConstants.MEDIA_MENUS_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.invokeRegisters
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val putWordsAbovePhotoPatch = bytecodePatch(
    name = "Put words above photo",
    description = "Sends your typed composer caption ahead of attached photos and videos so your text message lands above the media bubble. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.PUT_WORDS_ABOVE_PHOTO)
        var sendClickedTarget: Pair<String, String>? = null
        var editorSendFound = false

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.implementation == null) continue
                val strs = m.stringConstants()
                if (sendClickedTarget == null && "ComposeFragment.onSendClicked" in strs) {
                    sendClickedTarget = cls.type to m.hookId()
                }
                if (!editorSendFound && "Unknown media resource type being sent from Camera" in strs) {
                    editorSendFound = true
                }
            }
        }
        val (clsType, methodId) = sendClickedTarget
            ?: throw PatchException("Messenger putWordsAbovePhoto: Missing ComposeFragment.onSendClicked anchor")
        if (!editorSendFound) {
            throw PatchException("Messenger putWordsAbovePhoto: Missing Camera media send anchor")
        }

        val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
        val code = m.implementation!!.instructions.toList()
        // Locate static textSend(Self, ImmutableList, ImmutableMap, String, List)V inside onSendClicked
        val textSendIdx = code.indexOfFirst { ins ->
            (ins.opcode == Opcode.INVOKE_STATIC || ins.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                ((ins as ReferenceInstruction).reference as? MethodReference)?.let { ref ->
                    ref.returnType == "V" &&
                        ref.parameterTypes.size == 5 &&
                        ref.parameterTypes[0].toString() == clsType &&
                        ref.parameterTypes[1].toString() == IMMUTABLE_LIST &&
                        ref.parameterTypes[3].toString() == "Ljava/lang/String;" &&
                        ref.parameterTypes[4].toString() == "Ljava/util/List;"
                } == true
        }
        // Locate static mediaSend ending in List preceding textSend
        val mediaSendIdx = if (textSendIdx > 0) {
            (0 until textSendIdx).lastOrNull { idx ->
                val ins = code[idx]
                (ins.opcode == Opcode.INVOKE_STATIC || ins.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                    ((ins as ReferenceInstruction).reference as? MethodReference)?.let { ref ->
                        ref.returnType == "V" && ref.parameterTypes.lastOrNull()?.toString() == "Ljava/util/List;" &&
                            ref.parameterTypes.size != 5
                    } == true
            }
        } else null

        if (textSendIdx < 0 || mediaSendIdx == null) {
            throw PatchException("Messenger putWordsAbovePhoto: Missing mediaSend ($mediaSendIdx) or textSend ($textSendIdx)")
        }

        val textRef = (code[textSendIdx] as ReferenceInstruction).reference as MethodReference
        val selfReg = code[textSendIdx].invokeRegisters().firstOrNull()
            ?: throw PatchException("Messenger putWordsAbovePhoto: Missing self register on textSend")

        // Find isComposerEmpty()Z call on selfReg and RegularImmutableMap empty map sget-object feeding textSend
        val isEmptyIdx = (textSendIdx - 1 downTo maxOf(0, textSendIdx - 12)).firstOrNull { idx ->
            code[idx].opcode == Opcode.INVOKE_VIRTUAL &&
                code[idx].invokeRegisters().firstOrNull() == selfReg &&
                ((code[idx] as ReferenceInstruction).reference as? MethodReference)?.let {
                    it.returnType == "Z" && it.parameterTypes.isEmpty()
                } == true
        } ?: throw PatchException("Messenger putWordsAbovePhoto: Missing isEmpty()Z guard before textSend")
        val isEmptyRef = (code[isEmptyIdx] as ReferenceInstruction).reference as MethodReference

        val emptyMapRef = (textSendIdx - 1 downTo isEmptyIdx).firstNotNullOfOrNull { idx ->
            if (code[idx].opcode == Opcode.SGET_OBJECT) {
                val f = (code[idx] as ReferenceInstruction).reference as? FieldReference
                if (f != null && f.type == "Lcom/google/common/collect/ImmutableMap;") f else null
            } else null
        } ?: throw PatchException("Messenger putWordsAbovePhoto: Missing empty ImmutableMap field before textSend")

        // Text block starts immediately after `if-nez v0` following isEmptyIdx
        val textBranchIdx = (isEmptyIdx + 1 until textSendIdx).firstOrNull {
            code[it].opcode == Opcode.IF_NEZ || code[it].opcode == Opcode.IF_EQZ
        } ?: throw PatchException("Messenger putWordsAbovePhoto: Missing branch after isEmpty()Z")
        val textBlockStart = textBranchIdx + 1
        val textCondReg = (code[textBranchIdx] as OneRegisterInstruction).registerA

        // Optional flagReg from `if-eqz v5` guarding the non-HDr path immediately before isEmptyIdx
        val flagGuardReg = (isEmptyIdx - 1 downTo maxOf(mediaSendIdx + 1, isEmptyIdx - 4)).firstNotNullOfOrNull { idx ->
            if (code[idx].opcode == Opcode.IF_EQZ) (code[idx] as OneRegisterInstruction).registerA else null
        }

        // Media setup starts immediately after `if-nez v0` guarding mediaSendIdx
        val mediaBranchIdx = (mediaSendIdx - 1 downTo maxOf(0, mediaSendIdx - 14)).firstOrNull {
            code[it].opcode == Opcode.IF_NEZ || code[it].opcode == Opcode.IF_EQZ
        } ?: throw PatchException("Messenger putWordsAbovePhoto: Missing branch guarding mediaSend")
        val mediaSetupIdx = mediaBranchIdx + 1
        val mediaCondReg = (code[mediaBranchIdx] as OneRegisterInstruction).registerA

        // Collect dead scratch registers (written before read inside [mediaSetupIdx, mediaSendIdx))
        val readBeforeWrite = HashSet<Int>()
        val deadRegs = LinkedHashSet<Int>()
        for (idx in mediaSetupIdx until mediaSendIdx) {
            val ins = code[idx]
            when (ins.opcode) {
                Opcode.SGET_OBJECT, Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST -> {
                    val dst = (ins as OneRegisterInstruction).registerA
                    if (dst !in readBeforeWrite) deadRegs.add(dst)
                }
                Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE -> {
                    val tw = ins as TwoRegisterInstruction
                    if (tw.registerB !in deadRegs) readBeforeWrite.add(tw.registerB)
                    if (tw.registerA !in readBeforeWrite) deadRegs.add(tw.registerA)
                }
                else -> Unit
            }
        }
        val usableScratch = deadRegs.filter {
            it < 16 && it != selfReg && it != mediaCondReg && it != flagGuardReg
        }
        if (usableScratch.size < 3 || selfReg >= 16 || mediaCondReg >= 16 || textCondReg >= 16) {
            throw PatchException(
                "Messenger putWordsAbovePhoto: Insufficient verified scratch regs (scratch=$usableScratch, self=$selfReg)",
            )
        }
        val nullScratch = usableScratch[0]
        val mapScratch = usableScratch[1]
        val listScratch = usableScratch[2]

        // 1) Hook trailing text block FIRST (higher index) to skip duplicate A0S when caption was already sent ahead
        val afterTextSend = m.getInstruction(textSendIdx + 1)
        m.addInstructionsWithLabels(
            textBlockStart,
            """
                invoke-static {}, $MEDIA_MENUS_CLASS->consumeCaptionSentAhead()Z
                move-result v$textCondReg
                if-nez v$textCondReg, :zaxor_skip_dup_text
            """.trimIndent(),
            ExternalLabel("zaxor_skip_dup_text", afterTextSend),
        )

        // 2) Hook media setup (lower index) using strictly verified dead scratch registers -> 0 VerifyErrors
        val origMediaSetup = m.getInstruction(mediaSetupIdx)
        val flagGuardLine = if (flagGuardReg != null) "if-nez v$flagGuardReg, :zaxor_media_first\n" else ""
        m.addInstructionsWithLabels(
            mediaSetupIdx,
            """
                ${flagGuardLine}const-string v$mediaCondReg, "image"
                invoke-static {v$mediaCondReg}, $MEDIA_MENUS_CLASS->shouldSendCaptionBeforeMedia(Ljava/lang/String;)Z
                move-result v$mediaCondReg
                if-eqz v$mediaCondReg, :zaxor_media_first
                invoke-virtual {v$selfReg}, $isEmptyRef
                move-result v$mediaCondReg
                if-nez v$mediaCondReg, :zaxor_media_first
                new-instance v$listScratch, Ljava/util/ArrayList;
                invoke-direct {v$listScratch}, Ljava/util/ArrayList;-><init>()V
                sget-object v$mapScratch, $emptyMapRef
                const/4 v$nullScratch, 0x0
                invoke-static {v$selfReg, v$nullScratch, v$mapScratch, v$nullScratch, v$listScratch}, $textRef
                invoke-static {}, $MEDIA_MENUS_CLASS->markCaptionSentAhead()V
            """.trimIndent(),
            ExternalLabel("zaxor_media_first", origMediaSetup),
        )
    }
}
