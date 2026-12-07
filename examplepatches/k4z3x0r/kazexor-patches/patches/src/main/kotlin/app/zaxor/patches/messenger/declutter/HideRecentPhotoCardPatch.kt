// patches/src/main/kotlin/app/zaxor/patches/messenger/declutter/HideRecentPhotoCardPatch.kt
package app.zaxor.patches.messenger.declutter

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_DECLUTTER
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.VOICE_STORY_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.injectStaticGuard
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val QUICK_SEND_EVENT =
    "Lcom/facebook/xapp/messaging/composer/recentmedia/quicksend/event/QuickSendShowEvent;"

@Suppress("unused")
val hideRecentPhotoCardPatch = bytecodePatch(
    name = "Hide recent photo card",
    description = "Stops the quick-send card above the message box that suggests sending your latest screenshot or photo. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.HIDE_RECENT_PHOTO_CARD)

        var target: Pair<String, String>? = null
        classDefForEach { cls ->
            if (target != null || cls.type.startsWith(EXTENSION_PREFIX) || cls.type == QUICK_SEND_EVENT) {
                return@classDefForEach
            }
            for (m in cls.methods) {
                if (!AccessFlags.STATIC.isSet(m.accessFlags) || m.returnType != "V" || m.implementation == null) continue
                if (QUICK_SEND_EVENT in m.parameterTypes.map { it.toString() }) continue
                val code = m.implementation!!.instructions.toList()
                val createsEvent = code.any { ins ->
                    ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == QUICK_SEND_EVENT && it.returnType == QUICK_SEND_EVENT
                    } == true
                }
                val readsMediaStore = code.any { ins ->
                    ins.opcode == Opcode.SGET_OBJECT &&
                        ((ins as ReferenceInstruction).reference as? FieldReference)?.toString() ==
                        "Landroid/provider/MediaStore\$Images\$Media;->EXTERNAL_CONTENT_URI:Landroid/net/Uri;"
                }
                if (createsEvent && readsMediaStore && m.localRegisterCount() >= 1) {
                    target = cls.type to m.hookId()
                    break
                }
            }
        }
        val (clsType, methodId) = target
            ?: throw PatchException("Messenger hideRecentPhotoCard: Could not locate QuickSendShowEvent MediaStore loader")

        val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
        m.injectStaticGuard(VOICE_STORY_CLASS, "shouldHideRecentMedia", "return-void")
    }
}
