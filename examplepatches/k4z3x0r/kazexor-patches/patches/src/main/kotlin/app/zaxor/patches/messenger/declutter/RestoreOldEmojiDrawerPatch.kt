// patches/src/main/kotlin/app/zaxor/patches/messenger/declutter/RestoreOldEmojiDrawerPatch.kt
package app.zaxor.patches.messenger.declutter

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.APPEARANCE_NAV_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_DECLUTTER
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.branchTarget
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.invokeRegisters
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val MC_UNSAFE = "Lcom/facebook/mobileconfig/factory/MobileConfigUnsafeContext;"

@Suppress("unused")
val restoreOldEmojiDrawerPatch = bytecodePatch(
    name = "Restore old emoji drawer",
    description = "Disables Meta's redesigned emoji drawer using structural flag discovery (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.RESTORE_OLD_EMOJI_DRAWER)
        var drawerFlag: Long? = null
        var drawerGateTarget: Pair<String, String>? = null
        classDefForEach { cls ->
            if (drawerFlag != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                val code = m.implementation?.instructions?.toList() ?: continue
                val strIdx = code.indexOfFirst { ins ->
                    ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                        "Cannot render redesigned drawer with search icon "
                }
                if (strIdx < 0) continue
                for (i in 0 until strIdx) {
                    val ref = (code[i] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (ref.returnType != "Z" || ref.parameterTypes.isNotEmpty()) continue
                    val defCls = classDefByOrNull(ref.definingClass) ?: continue
                    val gateM = defCls.methods.firstOrNull {
                        it.name == ref.name && it.returnType == "Z" && it.parameterTypes.isEmpty() && it.implementation != null
                    } ?: continue
                    val wides = gateM.implementation!!.instructions.filter { it.opcode == Opcode.CONST_WIDE }
                        .map { (it as WideLiteralInstruction).wideLiteral }
                        .filter { (it ushr 48) in setOf(0x0081L, 0x0101L) }
                    if (wides.isNotEmpty()) {
                        drawerFlag = wides.first()
                        drawerGateTarget = defCls.type to gateM.hookId()
                        break
                    }
                }
                if (drawerFlag == null) {
                    val firstFlag = code.take(strIdx).firstOrNull { ins ->
                        ins.opcode == Opcode.CONST_WIDE &&
                            ((ins as WideLiteralInstruction).wideLiteral ushr 48) in setOf(0x0081L, 0x0101L)
                    } as? WideLiteralInstruction
                    if (firstFlag != null) drawerFlag = firstFlag.wideLiteral
                }
                if (drawerFlag != null) break
            }
        }
        var drawerHooks = 0
        drawerGateTarget?.let { (clsType, methodId) ->
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val code = m.implementation!!.instructions.toList()
            for (retIdx in code.indices.filter { code[it].opcode == Opcode.RETURN }.sortedDescending()) {
                val r = (code[retIdx] as OneRegisterInstruction).registerA
                m.replaceInstruction(
                    retIdx,
                    "invoke-static/range {v$r .. v$r}, $APPEARANCE_NAV_CLASS->filterRedesignedEmojiDrawer(Z)Z",
                )
                m.addInstructions(
                    retIdx + 1,
                    """
                        move-result v$r
                        return v$r
                    """.trimIndent(),
                )
                drawerHooks++
            }
        }
        val flagId = drawerFlag
        if (flagId != null) {
            val readers = LinkedHashSet<Pair<String, String>>()
            classDefForEach { cls ->
                if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
                for (m in cls.methods) {
                    if (cls.type to m.hookId() == drawerGateTarget) continue
                    val code = m.implementation?.instructions?.toList() ?: continue
                    if (code.any { it.opcode == Opcode.CONST_WIDE && (it as WideLiteralInstruction).wideLiteral == flagId }) {
                        readers.add(cls.type to m.hookId())
                    }
                }
            }
            for ((clsType, methodId) in readers) {
                val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
                val code = m.implementation!!.instructions.toList()
                val sites = mutableListOf<Pair<Int, Int>>()
                for (i in code.indices) {
                    if (code[i].opcode != Opcode.CONST_WIDE || (code[i] as WideLiteralInstruction).wideLiteral != flagId) continue
                    for (j in i + 1 until minOf(code.size - 1, i + 6)) {
                        val ref = (code[j] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                        val isDirectMc = ref.definingClass == MC_UNSAFE && ref.returnType == "Z"
                        val isStaticMcWrapper = code[j].opcode == Opcode.INVOKE_STATIC &&
                            ref.returnType == "Z" &&
                            ref.parameterTypes.lastOrNull()?.toString() == "J" &&
                            classDefByOrNull(ref.definingClass)?.methods?.firstOrNull { wm ->
                                wm.name == ref.name &&
                                    wm.parameterTypes.map { it.toString() } == ref.parameterTypes.map { it.toString() }
                            }?.implementation?.instructions?.any { wi ->
                                ((wi as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass == MC_UNSAFE
                            } == true
                        if ((isDirectMc || isStaticMcWrapper) && code[j + 1].opcode == Opcode.MOVE_RESULT) {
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
                            invoke-static/range {v$r .. v$r}, $APPEARANCE_NAV_CLASS->filterRedesignedEmojiDrawer(Z)Z
                            move-result v$r
                        """.trimIndent(),
                    )
                    drawerHooks++
                }
            }
        }
        if (drawerHooks == 0) {
            throw PatchException("Messenger restoreOldEmojiDrawer: Hooked 0 redesigned emoji drawer gates")
        }
    }
}

@Suppress("unused")
val keepEmojiSearchPatch = bytecodePatch(
    name = "Keep emoji search on emoji",
    description = "Prevents typing in Messenger's emoji search box from jumping over to sticker search. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.KEEP_EMOJI_SEARCH)
        var emojiSearchTarget: Pair<String, String>? = null
        classDefForEach { cls ->
            if (emojiSearchTarget != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (AccessFlags.STATIC.isSet(m.accessFlags) || m.returnType != "V" || m.implementation == null) continue
                if (m.parameterTypes.map { it.toString() } != listOf("Landroid/text/Editable;", "Z")) continue
                val strs = m.stringConstants()
                if ("afterTextChanged" in strs && "expression" in strs) {
                    emojiSearchTarget = cls.type to m.hookId()
                    break
                }
            }
        }
        var hooked = 0
        emojiSearchTarget?.let { (clsType, methodId) ->
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val code = m.implementation!!.instructions.toList()
            val exprIdx = code.indexOfFirst { ins ->
                ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string == "expression"
            }
            if (exprIdx >= 0) {
                val gotoIdx = (exprIdx + 1 until minOf(code.size, exprIdx + 5)).firstOrNull { j ->
                    val op = code[j].opcode
                    op == Opcode.GOTO || op == Opcode.GOTO_16 || op == Opcode.GOTO_32
                }
                if (gotoIdx != null) {
                    val callIdx = code.branchTarget(gotoIdx)
                    if (callIdx > 0 && callIdx < code.size) {
                        val ref = (code[callIdx] as? ReferenceInstruction)?.reference as? MethodReference
                        val modeReg = code[callIdx].invokeRegisters().getOrNull(1)
                        if (ref != null && ref.returnType == "V" &&
                            ref.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;") &&
                            modeReg != null
                        ) {
                            val prev = code[callIdx - 1]
                            if (prev.opcode == Opcode.MOVE_RESULT_OBJECT &&
                                (prev as OneRegisterInstruction).registerA == modeReg
                            ) {
                                m.addInstructions(
                                    callIdx,
                                    """
                                        invoke-static/range {v$modeReg .. v$modeReg}, $APPEARANCE_NAV_CLASS->filterEmojiSearchMode(Ljava/lang/String;)Ljava/lang/String;
                                        move-result-object v$modeReg
                                    """.trimIndent(),
                                )
                                hooked++
                            }
                        }
                    }
                }
            }
        }
        if (hooked == 0) {
            throw PatchException("Messenger keepEmojiSearch: Could not match emoji search mode handoff")
        }
    }
}
