// patches/src/main/kotlin/app/zaxor/patches/messenger/privacy/SeenMessageBordersPatch.kt
// Kotlin / Morphe Patcher 2.7 / 589 Grouped-Litho subtle vector Seen & Deleted message markers (100% Non-Root)

package app.zaxor.patches.messenger.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.PRIVACY_CONTACTS_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.parameterRegister
import app.zaxor.patches.messenger.shared.stringConstants
import app.zaxor.patches.shared.insertSafeReturnVoidHook
import app.zaxor.patches.shared.isParamRegisterClobbered
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val COMPONENT_HOST = "Lcom/facebook/litho/ComponentHost;"

@Suppress("unused")
val seenMessageBordersPatch = bytecodePatch(
    name = "Seen & deleted message markers",
    description = "Draws subtle vector indicators beside incoming message bubbles whose Seen receipt is still held back (blue eye) or messages unsent by the sender (orange bubble) on 589 grouped Litho rows. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.SEEN_MESSAGE_BORDERS)
        var drawHooked = 0
        var watermarkHooked = 0

        // 1) ComponentHost.dispatchDraw(Canvas)V -> replace return-void so branch targets always hit hook
        classDefByOrNull(COMPONENT_HOST)?.let { hostCls ->
            val dispatchDraw = hostCls.methods.firstOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.name == "dispatchDraw" &&
                    it.returnType == "V" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/graphics/Canvas;") &&
                    it.implementation != null
            }
            if (dispatchDraw != null) {
                val m = mutableClassDefBy(hostCls).methods.first { it.hookId() == dispatchDraw.hookId() }
                if (!isParamRegisterClobbered(m, 0, 1)) {
                    drawHooked += insertSafeReturnVoidHook(
                        m,
                        "invoke-static/range {p0 .. p1}, $PRIVACY_CONTACTS_CLASS->onComponentHostDispatchDraw(Landroid/view/View;Landroid/graphics/Canvas;)V",
                        "MessengerSeenMessageBorders",
                        0,
                        1,
                    )
                } else {
                    m.addInstruction(
                        0,
                        "invoke-static/range {p0 .. p1}, $PRIVACY_CONTACTS_CLASS->onComponentHostDispatchDraw(Landroid/view/View;Landroid/graphics/Canvas;)V",
                    )
                    drawHooked++
                }
            }
        }

        // 2) Confirmed read watermark update on markAsReadThreadWithThreadIdentifier (handles high param regs >= 16)
        val watermarkTargets = LinkedHashSet<Pair<String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.implementation == null) continue
                val strs = m.stringConstants()
                if ("markAsReadThreadWithThreadIdentifier" in strs &&
                    m.parameterTypes.any { it.toString() == "Ljava/lang/String;" }
                ) {
                    watermarkTargets.add(cls.type to m.hookId())
                }
            }
        }
        for ((clsType, methodId) in watermarkTargets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val isStatic = AccessFlags.STATIC.isSet(m.accessFlags)
            val strIdx = m.parameterTypes.indexOfFirst { it.toString() == "Ljava/lang/String;" }
            if (strIdx >= 0) {
                val strReg = m.parameterRegister(if (isStatic) strIdx else strIdx + 1)
                if (strReg < 16 && m.localRegisterCount() >= 2) {
                    m.addInstructions(
                        0,
                        """
                            invoke-static {}, Ljava/lang/System;->currentTimeMillis()J
                            move-result-wide v0
                            invoke-static {v$strReg, v0, v1}, $PRIVACY_CONTACTS_CLASS->onConfirmedReadWatermark(Ljava/lang/String;J)V
                        """.trimIndent(),
                    )
                    watermarkHooked++
                } else if (m.localRegisterCount() >= 3) {
                    m.addInstructions(
                        0,
                        """
                            move-object/from16 v2, v$strReg
                            invoke-static {}, Ljava/lang/System;->currentTimeMillis()J
                            move-result-wide v0
                            invoke-static {v2, v0, v1}, $PRIVACY_CONTACTS_CLASS->onConfirmedReadWatermark(Ljava/lang/String;J)V
                        """.trimIndent(),
                    )
                    watermarkHooked++
                }
            }
        }

        if (drawHooked == 0 || watermarkHooked == 0) {
            throw PatchException(
                "Messenger seenMessageBorders: Incomplete hook (dispatchDraw=$drawHooked, watermark=$watermarkHooked)",
            )
        }
    }
}
