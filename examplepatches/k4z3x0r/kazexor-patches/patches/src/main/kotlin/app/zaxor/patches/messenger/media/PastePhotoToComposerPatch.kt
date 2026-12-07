// patches/src/main/kotlin/app/zaxor/patches/messenger/media/PastePhotoToComposerPatch.kt
package app.zaxor.patches.messenger.media

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_MEDIA
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.VOICE_STORY_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.parameterRegister
import app.zaxor.patches.messenger.shared.redexOriginalName
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val TEXT_INPUT_VIEW = "Lcom/facebook/primitive/textinput/TextInputView;"

@Suppress("unused")
val pastePhotoToComposerPatch = bytecodePatch(
    name = "Paste photo into composer",
    description = "Routes photos pasted from your keyboard or clipboard into Messenger's editor instead of sending immediately so you can review or caption them. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.PASTE_PHOTO_TO_COMPOSER)

        // 1) Hook MsysThreadViewFragment.onViewCreated to track owning chat fragment -> root View
        var chatFragType: String? = null
        classDefForEach { cls ->
            if (chatFragType != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (cls.redexOriginalName() == "MsysThreadViewFragment") {
                chatFragType = cls.type
            }
        }
        val fragCls = chatFragType?.let { mutableClassDefBy(it) }
            ?: throw PatchException("Messenger pastePhoto: Missing MsysThreadViewFragment")
        val onViewCreated = fragCls.methods.firstOrNull {
            it.name == "onViewCreated" &&
                it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/view/View;", "Landroid/os/Bundle;") &&
                it.implementation != null
        } ?: throw PatchException("Messenger pastePhoto: Missing MsysThreadViewFragment.onViewCreated")
        val p0Frag = onViewCreated.parameterRegister(0)
        val p1View = onViewCreated.parameterRegister(1)
        onViewCreated.addInstruction(
            0,
            "invoke-static/range {v$p0Frag .. v$p1View}, $VOICE_STORY_CLASS->onChatViewCreated(Ljava/lang/Object;Landroid/view/View;)V",
        )

        // 2) Find OnReceiveContentListener allocated inside TextInputView.onCreateInputConnection
        val inputViewCls = classDefByOrNull(TEXT_INPUT_VIEW)
            ?: throw PatchException("Messenger pastePhoto: Missing $TEXT_INPUT_VIEW")
        val onCreateIc = inputViewCls.methods.firstOrNull {
            it.name == "onCreateInputConnection" && it.implementation != null
        } ?: throw PatchException("Messenger pastePhoto: Missing TextInputView.onCreateInputConnection")

        val newTypes = onCreateIc.implementation!!.instructions.mapNotNull { ins ->
            if (ins.opcode == Opcode.NEW_INSTANCE) {
                ((ins as ReferenceInstruction).reference as? TypeReference)?.type
            } else null
        }.distinct()

        var listenerTarget: Triple<String, String, Pair<FieldReference, MethodReference>>? = null
        for (t in newTypes) {
            val candCls = classDefByOrNull(t) ?: continue
            if (candCls.interfaces.size != 1) continue
            if (candCls.fields.none { it.type == "Ljava/lang/ref/WeakReference;" }) continue
            val m = candCls.methods.firstOrNull { cand ->
                !AccessFlags.STATIC.isSet(cand.accessFlags) &&
                    cand.parameterTypes.size == 2 &&
                    cand.parameterTypes[0].toString() == "Landroid/view/View;" &&
                    cand.parameterTypes[1].toString() == cand.returnType &&
                    cand.implementation != null
            } ?: continue
            val payloadType = m.returnType
            val code = m.implementation!!.instructions.toList()
            val clipField = code.mapNotNull { ins ->
                if (ins.opcode != Opcode.IGET_OBJECT) return@mapNotNull null
                val ref = (ins as ReferenceInstruction).reference as? FieldReference ?: return@mapNotNull null
                if (ref.definingClass == payloadType) ref else null
            }.firstOrNull()
            val clipGetter = code.mapNotNull { ins ->
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return@mapNotNull null
                if (ref.returnType == "Landroid/content/ClipData;" && ref.parameterTypes.isEmpty()) ref else null
            }.firstOrNull()
            if (clipField != null && clipGetter != null) {
                listenerTarget = Triple(t, m.hookId(), clipField to clipGetter)
                break
            }
        }

        val (listenerClsType, listenerMethodId, clipSpec) = listenerTarget
            ?: throw PatchException("Messenger pastePhoto: Could not resolve TextInputView receive-content listener")

        val lm = mutableClassDefBy(listenerClsType).methods.first { it.hookId() == listenerMethodId }
        if (lm.localRegisterCount() < 2) {
            throw PatchException("Messenger pastePhoto: Receive-content listener needs >= 2 locals")
        }
        val viewReg = lm.parameterRegister(1)
        val payloadReg = lm.parameterRegister(2)
        val (clipField, clipGetter) = clipSpec
        val invokeOp = if (classDefByOrNull(clipGetter.definingClass)?.let {
                AccessFlags.INTERFACE.isSet(it.accessFlags)
            } == true
        ) "invoke-interface" else "invoke-virtual"

        lm.addInstructionsWithLabels(
            0,
            """
                move-object/from16 v0, v$payloadReg
                if-eqz v0, :stock_paste
                iget-object v0, v0, $clipField
                if-eqz v0, :stock_paste
                $invokeOp {v0}, $clipGetter
                move-result-object v1
                move-object/from16 v0, v$viewReg
                invoke-static {v0, v1}, $VOICE_STORY_CLASS->onPhotoPasted(Landroid/view/View;Landroid/content/ClipData;)Z
                move-result v0
                if-eqz v0, :stock_paste
                const/4 v0, 0x0
                return-object v0
            """.trimIndent(),
            ExternalLabel("stock_paste", lm.getInstruction(0)),
        )
    }
}
