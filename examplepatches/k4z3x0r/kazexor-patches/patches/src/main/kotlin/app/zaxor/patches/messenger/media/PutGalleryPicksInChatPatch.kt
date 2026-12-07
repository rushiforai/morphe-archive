// patches/src/main/kotlin/app/zaxor/patches/messenger/media/PutGalleryPicksInChatPatch.kt
// Kotlin / Morphe Patcher 2.7 / Place external gallery picks directly into composer attachment tray

package app.zaxor.patches.messenger.media

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_MEDIA
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.MEDIA_MENUS_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val BASE_COMPOSER_CFG = "BaseXappComposerConfigurationFactory;"
private const val INSERT_PREVIEW_EVENT = "InsertAttachmentPreviewEvent;"

@Suppress("unused")
val putGalleryPicksInChatPatch = bytecodePatch(
    name = "Put gallery picks in chat",
    description = "Forces Messenger's composer attachment preview tray enabled so photos and videos picked from your gallery land cleanly inside the chat input bar. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    dependsOn(messengerSettingsMenuPatch, openGalleryAppPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.PUT_GALLERY_PICKS_IN_CHAT)
        var baseFactoryType: String? = null
        val trayPluginTypes = LinkedHashSet<String>()

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (cls.type.endsWith(BASE_COMPOSER_CFG)) {
                baseFactoryType = cls.type
            }
            val handlesPreview = cls.methods.any { m ->
                m.returnType == "Ljava/util/Set;" && m.parameterTypes.isEmpty() &&
                    m.implementation?.instructions?.any { ins ->
                        ins.opcode == Opcode.CONST_CLASS &&
                            ((ins as ReferenceInstruction).reference as? TypeReference)?.type?.endsWith(INSERT_PREVIEW_EVENT) == true
                    } == true
            }
            if (handlesPreview) trayPluginTypes.add(cls.type)
        }

        val baseType = baseFactoryType
            ?: throw PatchException("Messenger putGalleryPicksInChat: Could not find BaseXappComposerConfigurationFactory")
        val gateMethods = LinkedHashSet<Pair<String, String>>()

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (cls.superclass != baseType && cls.type != baseType) return@classDefForEach
            for (m in cls.methods) {
                val impl = m.implementation ?: continue
                if (AccessFlags.STATIC.isSet(m.accessFlags)) continue
                val code = impl.instructions.toList()
                val touchesTray = code.any { ins ->
                    val t = ((ins as? ReferenceInstruction)?.reference as? TypeReference)?.type
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                    (t != null && t in trayPluginTypes) || (ref != null && ref.definingClass in trayPluginTypes)
                }
                if (!touchesTray) continue
                for (ins in code) {
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (ref.returnType == "Z" && ref.parameterTypes.isEmpty() &&
                        (ref.definingClass == baseType || ref.definingClass == cls.type)
                    ) {
                        gateMethods.add(ref.definingClass to "${ref.definingClass}->${ref.name}()Z")
                    }
                }
            }
        }

        var hooked = 0
        for ((clsType, methodId) in gateMethods) {
            val mutCls = mutableClassDefBy(clsType)
            val m = mutCls.methods.firstOrNull { it.hookId() == methodId && it.implementation != null } ?: continue
            val code = m.implementation!!.instructions.toList()
            for (retIdx in code.indices.filter { code[it].opcode == Opcode.RETURN }.sortedDescending()) {
                val r = (code[retIdx] as OneRegisterInstruction).registerA
                m.replaceInstruction(
                    retIdx,
                    "invoke-static/range {v$r .. v$r}, $MEDIA_MENUS_CLASS->forceGalleryTrayEnabled(Z)Z",
                )
                m.addInstructions(
                    retIdx + 1,
                    """
                        move-result v$r
                        return v$r
                    """.trimIndent(),
                )
                hooked++
            }
        }
        if (hooked == 0) {
            throw PatchException("Messenger putGalleryPicksInChat: Could not match BaseXappComposerConfigurationFactory tray gate")
        }
    }
}
