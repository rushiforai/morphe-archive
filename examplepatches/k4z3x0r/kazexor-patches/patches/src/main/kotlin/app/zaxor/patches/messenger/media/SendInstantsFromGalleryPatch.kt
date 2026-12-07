// patches/src/main/kotlin/app/zaxor/patches/messenger/media/SendInstantsFromGalleryPatch.kt
// Kotlin / Morphe Patcher 2.7 / Replace Quicksnap / Instants captured camera bitmap on 588 & 589+ (0 LX/* pins)

package app.zaxor.patches.messenger.media

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_MEDIA
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.GALLERY_ACTIVITY_NAME
import app.zaxor.patches.messenger.shared.MessengerConstants.MEDIA_MENUS_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensureManifestActivity
import app.zaxor.patches.messenger.shared.ensureQueriesIntent
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

@Suppress("unused")
val sendInstantsFromGalleryPatch = patch(
    name = "Send Instants from gallery",
    description = "Hooks Quicksnap / Instants capture frame decoding (588 direct callback & 589 refactored pipeline) so you can pick and center-crop any EXIF-oriented gallery photo as an Instant. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.SEND_INSTANTS_FROM_GALLERY)
        val bitmapMethods = LinkedHashSet<Pair<String, String>>()

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                val impl = m.implementation ?: continue
                if ("photo_copy" !in m.stringConstants()) continue
                val code = impl.instructions.toList()
                val hasBitmap = code.any { ins ->
                    (ins.opcode == Opcode.CHECK_CAST &&
                        ((ins as ReferenceInstruction).reference as? TypeReference)?.type == "Landroid/graphics/Bitmap;") ||
                        ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.returnType == "Landroid/graphics/Bitmap;"
                }
                if (hasBitmap) {
                    bitmapMethods.add(cls.type to m.hookId())
                } else {
                    // 589+: photo_copy wrapper delegates Bitmap extraction into a direct static callee
                    for (ins in code) {
                        if (ins.opcode != Opcode.INVOKE_STATIC && ins.opcode != Opcode.INVOKE_STATIC_RANGE) continue
                        val ref = (ins as ReferenceInstruction).reference as? MethodReference ?: continue
                        val calleeCls = classDefByOrNull(ref.definingClass) ?: continue
                        val callee = calleeCls.methods.firstOrNull {
                            it.name == ref.name && it.returnType == ref.returnType &&
                                it.parameterTypes.map { p -> p.toString() } == ref.parameterTypes.map { p -> p.toString() } &&
                                it.implementation != null
                        } ?: continue
                        val calleeHasBitmap = callee.implementation!!.instructions.any { ci ->
                            ci.opcode == Opcode.CHECK_CAST &&
                                ((ci as ReferenceInstruction).reference as? TypeReference)?.type == "Landroid/graphics/Bitmap;"
                        }
                        if (calleeHasBitmap) {
                            bitmapMethods.add(calleeCls.type to callee.hookId())
                        }
                    }
                }
            }
        }

        if (bitmapMethods.isEmpty()) {
            throw PatchException("Messenger sendInstantsFromGallery: Could not locate Quicksnap photo_copy Bitmap extractor")
        }

        var hooked = 0
        for ((clsType, methodId) in bitmapMethods) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val code = m.implementation!!.instructions.toList()
            val sites = mutableListOf<Pair<Int, Int>>()
            for (i in code.indices) {
                val ins = code[i]
                if (ins.opcode == Opcode.CHECK_CAST &&
                    ((ins as ReferenceInstruction).reference as? TypeReference)?.type == "Landroid/graphics/Bitmap;"
                ) {
                    val reg = (ins as OneRegisterInstruction).registerA
                    sites.add((i + 1) to reg)
                }
            }
            for ((at, reg) in sites.sortedByDescending { it.first }) {
                m.addInstructions(
                    at,
                    """
                        invoke-static/range {v$reg .. v$reg}, $MEDIA_MENUS_CLASS->replaceInstantFrameIfReady(Landroid/graphics/Bitmap;)Landroid/graphics/Bitmap;
                        move-result-object v$reg
                    """.trimIndent(),
                )
                hooked++
            }
        }
        if (hooked == 0) {
            throw PatchException("Messenger sendInstantsFromGallery: Matched photo_copy extractor but found 0 Bitmap cast sites")
        }

        document("AndroidManifest.xml").use { doc ->
            doc.ensureManifestActivity(
                name = GALLERY_ACTIVITY_NAME,
                exported = false,
                attrs = mapOf("android:theme" to "@android:style/Theme.Translucent.NoTitleBar"),
            )
            doc.ensureQueriesIntent("android.intent.action.PICK", "image/*")
        }
    }
}
