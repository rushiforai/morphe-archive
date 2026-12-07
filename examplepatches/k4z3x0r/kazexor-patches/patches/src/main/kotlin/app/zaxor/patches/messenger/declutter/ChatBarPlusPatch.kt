// patches/src/main/kotlin/app/zaxor/patches/messenger/declutter/ChatBarPlusPatch.kt
// Kotlin / Morphe Patcher 2.7 / Move composer buttons into the '+' menu (0 hardcoded MC IDs)

package app.zaxor.patches.messenger.declutter

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_DECLUTTER
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.INBOX_CHAT_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensureMsysChatViewCreatedHooked
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val MC_UNSAFE = "Lcom/facebook/mobileconfig/factory/MobileConfigUnsafeContext;"

@Suppress("unused")
val chatBarPlusPatch = bytecodePatch(
    name = "Chat bar buttons in + menu",
    description = "Consolidates extra composer bar buttons (camera, gallery, voice) cleanly into the '+' menu using structural flag discovery (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.CHAT_BAR_PLUS)
        val discoveredFlags = LinkedHashSet<Long>()

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                val impl = m.implementation ?: continue
                val strs = m.stringConstants()
                if ("upload_video_interstitial" in strs && "upload_audio_interstitial" in strs) {
                    val code = impl.instructions.toList()
                    for (ins in code) {
                        if (ins.opcode == Opcode.CONST_WIDE) {
                            val lit = (ins as WideLiteralInstruction).wideLiteral
                            if ((lit ushr 48) in setOf(0x0081L, 0x0101L)) {
                                discoveredFlags.add(lit)
                            }
                        } else {
                            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                            if (ref.returnType == "Z" && ref.parameterTypes.size <= 2) {
                                val helperM = classDefByOrNull(ref.definingClass)?.methods?.firstOrNull {
                                    it.name == ref.name && it.returnType == "Z" &&
                                        it.parameterTypes.map { p -> p.toString() } == ref.parameterTypes.map { p -> p.toString() }
                                }
                                val helperWides = helperM?.implementation?.instructions
                                    ?.filter { it.opcode == Opcode.CONST_WIDE }
                                    ?.map { (it as WideLiteralInstruction).wideLiteral }
                                    ?.filter { (it ushr 48) in setOf(0x0081L, 0x0101L) }
                                    .orEmpty()
                                if (helperWides.size == 1) {
                                    discoveredFlags.add(helperWides.first())
                                }
                            }
                        }
                    }
                }
            }
        }

        var hooked = 0
        if (discoveredFlags.isNotEmpty()) {
            val readers = LinkedHashSet<Pair<String, String>>()
            classDefForEach { cls ->
                if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
                for (m in cls.methods) {
                    val impl = m.implementation ?: continue
                    val hits = impl.instructions.any {
                        it.opcode == Opcode.CONST_WIDE && (it as WideLiteralInstruction).wideLiteral in discoveredFlags
                    }
                    if (hits) readers.add(cls.type to m.hookId())
                }
            }
            for ((clsType, methodId) in readers) {
                val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
                val code = m.implementation!!.instructions.toList()
                val sites = mutableListOf<Pair<Int, Int>>()
                for (i in code.indices) {
                    if (code[i].opcode != Opcode.CONST_WIDE ||
                        (code[i] as WideLiteralInstruction).wideLiteral !in discoveredFlags
                    ) continue
                    for (j in i + 1 until minOf(code.size - 1, i + 6)) {
                        val ref = (code[j] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                        val isMc = (ref.definingClass == MC_UNSAFE || ref.parameterTypes.lastOrNull()?.toString() == "J") &&
                            ref.returnType == "Z"
                        if (isMc && code[j + 1].opcode == Opcode.MOVE_RESULT) {
                            val r = (code[j + 1] as OneRegisterInstruction).registerA
                            sites.add((j + 2) to r)
                            break
                        }
                    }
                }
                for ((insertAt, r) in sites.sortedByDescending { it.first }) {
                    m.addInstructions(
                        insertAt,
                        """
                            invoke-static/range {v$r .. v$r}, $INBOX_CHAT_CLASS->chatBarPlusFlag(Z)Z
                            move-result v$r
                        """.trimIndent(),
                    )
                    hooked++
                }
            }
        }

        if (ensureMsysChatViewCreatedHooked()) hooked++
        if (hooked == 0) {
            throw PatchException("Messenger chatBarPlus: Could not hook composer '+' menu flags or MsysThreadViewFragment")
        }
    }
}
