/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/ads/RemoveMetaAiPatch.kt
// Kotlin / Morphe Patcher / Clean-Room KazeXor Meta AI surface & KillSwitch suppressor

package app.zaxor.patches.messenger.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.OpcodesFilter
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_ADS_AI
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.FB_USER_SESSION
import app.zaxor.patches.messenger.shared.MessengerConstants.PRIVACY_SAFETY_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.RUNTIME_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.THREAD_KEY_TYPE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensureMessengerLifecycleHooked
import app.zaxor.patches.messenger.shared.ensureSearchSectionsHooked
import app.zaxor.patches.messenger.shared.ensureTabConfigHooked
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.hookPluginGates
import app.zaxor.patches.messenger.shared.injectRuntimeGuard
import app.zaxor.patches.messenger.shared.injectStaticGuard
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.parameterRegister
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val TYPE_MOBILE_CONFIG_CTX = "Lcom/facebook/mobileconfig/factory/MobileConfigUnsafeContext;"
private const val KEY_AI_AGENT_KILLSWITCH = "SearchAiagentImplementationsKillSwitch"

private val AI_DRAWER_ENTRY_PLUGINS = setOf(
    "com.facebook.messaging.navigation.plugins.aicreationfolder.folderitem.AiCreationFolderItem",
    "com.facebook.messaging.navigation.plugins.aihomefolder.folderitem.AiHomeFolderItem",
)

private val AI_SURFACE_KILLSWITCH_PLUGINS = setOf(
    "com.facebook.messaging.inbox.tab.plugins.core.tabtoolbarbutton.aihomebutton.AiHomeButtonKillSwitch",
    "com.facebook.messaging.aibot.plugins.tab.tabcontent.MetaAiTabContentImplementation",
    "com.facebook.messaging.aiagent.plugins.tab.tabcontent.MuseTabContentImplementation",
    "com.facebook.messaging.search.aiagent.plugins.implementations.SearchAiagentImplementationsKillSwitch",
    "com.facebook.messaging.aiagent.groupchat.memberlist.plugins.AiagentGroupchatMemberlistKillSwitch",
    "com.facebook.messaging.aiagent.groupchat.omnipicker.plugins.AiagentGroupchatOmnipickerKillSwitch",
    "com.facebook.messaging.aiagent.plugins.core.AiagentCoreKillSwitch",
    "com.facebook.messaging.aiagent.plugins.tab.AiagentTabKillSwitch",
    "com.facebook.messaging.aibot.botpicker.ugcbot.creation.plugins.AibotBotpickerUgcbotCreationKillSwitch",
    "com.facebook.messaging.aibot.notify.plugins.AibotNotifyKillSwitch",
    "com.facebook.messaging.aibot.plugins.aiprofile.AibotAiprofileKillSwitch",
    "com.facebook.messaging.aibot.plugins.common.AiBotCommonKillSwitch",
    "com.facebook.messaging.aibot.plugins.core.AiBotKillSwitch",
    "com.facebook.messaging.aibot.plugins.inlinenux.AibotInlinenuxKillSwitch",
    "com.facebook.messaging.aibot.plugins.tab.AibotTabKillSwitch",
    "com.facebook.messaging.communitymessaging.ai.plugins.CommunitymessagingAiKillSwitch",
)

private val AI_MENTION_SUPPLIERS = setOf(
    "messaging.aibot.core.mentionai.MentionAiRowSupplier",
    "messaging.aibot.core.imagine.ImagineRowSupplier",
    "messaging.communitymessaging.ai.mentionrowsupplier.CommunityAiRowSupplier",
)

internal object FloatingAiFabFingerprint : Fingerprint(
    strings = listOf("AiFabComponent"),
    filters = OpcodesFilter.opcodesToFilters(Opcode.RETURN_OBJECT),
)

private fun Instruction.writesAnyRegister(regs: Set<Int>): Boolean {
    if (!opcode.setsRegister() || this !is OneRegisterInstruction) return false
    if (registerA in regs) return true
    return opcode.setsWideRegister() && (registerA + 1) in regs
}

@Suppress("unused")
val removeMetaAiPatch = bytecodePatch(
    name = "Purge Meta AI surfaces & KillSwitches",
    description = "Suppresses Meta AI floating FAB, AI/MUSE tabs, toolbar entry, drawer shortcuts, @mention/slash AI suppliers, search hint promos, and dynamic Meta AI MobileConfig flags. [Toggle in Settings: Live / Restart for tabs]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_ADS_AI)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.REMOVE_META_AI)
        var hookCount = 0

        // 1) Resolve dynamic 7-digit Meta AI MobileConfig prefix & boolean getter
        var discoveredPrefix: String? = null
        var discoveredGetter: String? = null
        classDefForEach { cls ->
            if (discoveredPrefix != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                if (m.stringConstants().none { it.endsWith(KEY_AI_AGENT_KILLSWITCH) }) continue
                var pendingSpec: Long? = null
                for (ins in insns) {
                    when (ins.opcode) {
                        Opcode.CONST_WIDE -> pendingSpec = (ins as WideLiteralInstruction).wideLiteral
                        Opcode.INVOKE_INTERFACE -> {
                            val ref = (ins as ReferenceInstruction).reference as? MethodReference ?: continue
                            if (ref.definingClass == TYPE_MOBILE_CONFIG_CTX &&
                                ref.returnType == "Z" &&
                                ref.parameterTypes.map { it.toString() } == listOf("J") &&
                                pendingSpec != null
                            ) {
                                discoveredPrefix = pendingSpec.toString().take(7)
                                discoveredGetter = ref.name
                                break
                            }
                        }
                        else -> Unit
                    }
                }
                if (discoveredPrefix != null) break
            }
        }

        val prefix = discoveredPrefix
            ?: throw PatchException("Messenger removeMetaAi: Failed to resolve Meta AI MobileConfig prefix")
        val getterName = discoveredGetter
            ?: throw PatchException("Messenger removeMetaAi: Failed to resolve MobileConfigUnsafeContext.(J)Z getter")

        val appOnCreate = ensureMessengerLifecycleHooked()
        if (appOnCreate.localRegisterCount() < 1) {
            throw PatchException("Messenger removeMetaAi: Application.onCreate requires >= 1 local register")
        }
        appOnCreate.addInstructions(
            0,
            """
                const-string v0, "$prefix"
                invoke-static {v0}, $RUNTIME_CLASS->setMetaAiFlagPrefix(Ljava/lang/String;)V
            """.trimIndent(),
        )

        // Build type hierarchy map to locate every concrete MobileConfigUnsafeContext implementation
        val superTypes = HashMap<String, String?>()
        val ifaceTypes = HashMap<String, List<String>>()
        classDefForEach { cls ->
            superTypes[cls.type] = cls.superclass
            ifaceTypes[cls.type] = cls.interfaces.toList()
        }
        fun isMobileConfigImpl(startType: String): Boolean {
            val seen = HashSet<String>()
            val work = ArrayDeque<String>()
            work.add(startType)
            while (work.isNotEmpty()) {
                val cur = work.removeFirst()
                if (!seen.add(cur)) continue
                if (cur == TYPE_MOBILE_CONFIG_CTX) return true
                ifaceTypes[cur]?.forEach { work.add(it) }
                superTypes[cur]?.let { work.add(it) }
            }
            return false
        }

        val mcTargets = mutableListOf<Pair<String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX) || AccessFlags.INTERFACE.isSet(cls.accessFlags)) return@classDefForEach
            if (!isMobileConfigImpl(cls.type)) return@classDefForEach
            for (m in cls.methods) {
                if (AccessFlags.STATIC.isSet(m.accessFlags) ||
                    m.name != getterName ||
                    m.returnType != "Z" ||
                    m.parameterTypes.map { it.toString() } != listOf("J") ||
                    m.implementation == null
                ) continue
                val p1 = m.parameterRegister(1)
                val p2 = p1 + 1
                if (p2 > 15) continue
                val insns = m.implementation!!.instructions.toList()
                val paramRegs = setOf(p1, p2)
                if (insns.any { it.writesAnyRegister(paramRegs) }) continue
                val rets = insns.indices.filter { insns[it].opcode == Opcode.RETURN }
                if (rets.isNotEmpty() && rets.all { idx ->
                        val r = (insns[idx] as OneRegisterInstruction).registerA
                        r <= 15 && r != p1 && r != p2
                    }
                ) {
                    mcTargets += cls.type to m.hookId()
                }
            }
        }
        if (mcTargets.isEmpty()) {
            throw PatchException("Messenger removeMetaAi: No concrete $TYPE_MOBILE_CONFIG_CTX->$getterName(J)Z target matched")
        }

        for ((clsType, methodId) in mcTargets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val p1 = m.parameterRegister(1)
            val p2 = p1 + 1
            val insns = m.implementation!!.instructions.toList()
            val retIndices = insns.indices.filter { insns[it].opcode == Opcode.RETURN }.sortedDescending()
            for (retIdx in retIndices) {
                val retReg = (insns[retIdx] as OneRegisterInstruction).registerA
                m.replaceInstruction(
                    retIdx,
                    "invoke-static {v$p1, v$p2, v$retReg}, $RUNTIME_CLASS->overrideMetaAiFlag(JZ)Z",
                )
                m.addInstructions(
                    retIdx + 1,
                    """
                        move-result v$retReg
                        return v$retReg
                    """.trimIndent(),
                )
            }
            hookCount++
        }

        // 2) Floating AI FAB suppression
        FloatingAiFabFingerprint.methodOrNull?.let { fab ->
            if (fab.localRegisterCount() >= 1) {
                fab.injectRuntimeGuard("shouldRemoveMetaAi", "const/4 v0, 0x0\nreturn-object v0")
                hookCount++
            }
        }

        // 3) Drawer AI folder visibility gates
        val drawerGates = mutableListOf<Pair<String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.parameterTypes.isEmpty() && m.returnType == "Z" && m.implementation != null &&
                    m.stringConstants().any { it in AI_DRAWER_ENTRY_PLUGINS }
                ) {
                    drawerGates += cls.type to m.hookId()
                }
            }
        }
        for ((clsType, methodId) in drawerGates) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            if (m.localRegisterCount() >= 1) {
                m.injectRuntimeGuard("shouldRemoveMetaAi", "const/4 v0, 0x0\nreturn v0")
                hookCount++
            }
        }

        // 4) Toolbar & bottom tab plugin gates + unified tab/search filters
        hookCount += hookPluginGates(MessengerFeatureId.REMOVE_META_AI, AI_SURFACE_KILLSWITCH_PLUGINS, required = false)
        if (ensureTabConfigHooked()) hookCount++
        if (ensureSearchSectionsHooked()) hookCount++

        // 5) Plain Search Hint override ("Ask Meta AI or search" -> "Search")
        var hintCheckSig: String? = null
        var plainResId = 0
        var aiResId = 0
        val hintMethods = LinkedHashSet<Pair<String, String>>()
        classDefForEach { cls ->
            if (hintCheckSig != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                if ("search_bar" !in m.stringConstants()) continue
                for (i in 0 until (insns.size - 6).coerceAtLeast(0)) {
                    val ref = (insns[i] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (ref.returnType != "Z" || ref.parameterTypes.map { it.toString() } != listOf(FB_USER_SESSION)) continue
                    if (insns[i + 1].opcode != Opcode.MOVE_RESULT) continue
                    val flagReg = (insns[i + 1] as OneRegisterInstruction).registerA
                    val slice = insns.subList(i + 2, minOf(insns.size, i + 12))
                    val callsGetString = slice.any { w ->
                        ((w as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                            it.definingClass == "Landroid/content/res/Resources;" && it.name == "getString"
                        } == true
                    }
                    val constIds = slice.filter { it.opcode == Opcode.CONST }.map { (it as NarrowLiteralInstruction).narrowLiteral }
                    val branchesOnFlag = slice.any {
                        (it.opcode == Opcode.IF_EQZ || it.opcode == Opcode.IF_NEZ) &&
                            (it as OneRegisterInstruction).registerA == flagReg
                    }
                    if (callsGetString && branchesOnFlag && constIds.size >= 2) {
                        hintCheckSig = "${ref.definingClass}->${ref.name}(${ref.parameterTypes.joinToString("")})${ref.returnType}"
                        plainResId = constIds[0]
                        aiResId = constIds[1]
                        hintMethods += cls.type to m.hookId()
                        break
                    }
                }
            }
        }
        val sig = hintCheckSig
        if (sig != null) {
            classDefForEach { cls ->
                if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
                for (m in cls.methods) {
                    val insns = m.implementation?.instructions?.toList() ?: continue
                    val hasCall = insns.any { ins ->
                        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return@any false
                        "${ref.definingClass}->${ref.name}(${ref.parameterTypes.joinToString("")})${ref.returnType}" == sig
                    }
                    if (!hasCall) continue
                    val ids = insns.filter { it.opcode == Opcode.CONST }.map { (it as NarrowLiteralInstruction).narrowLiteral }.toSet()
                    if (plainResId in ids && aiResId in ids) {
                        hintMethods += cls.type to m.hookId()
                    }
                }
            }
            for ((clsType, methodId) in hintMethods) {
                val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
                val insns = m.implementation!!.instructions.toList()
                val sites = insns.indices.filter { idx ->
                    val ref = (insns[idx] as? ReferenceInstruction)?.reference as? MethodReference ?: return@filter false
                    "${ref.definingClass}->${ref.name}(${ref.parameterTypes.joinToString("")})${ref.returnType}" == sig &&
                        insns.getOrNull(idx + 1)?.opcode == Opcode.MOVE_RESULT
                }
                for (idx in sites.sortedDescending()) {
                    val reg = (insns[idx + 1] as OneRegisterInstruction).registerA
                    if (reg < 16) {
                        m.addInstructions(
                            idx + 2,
                            """
                                invoke-static {v$reg}, $PRIVACY_SAFETY_CLASS->filterAiSearchHint(Z)Z
                                move-result v$reg
                            """.trimIndent(),
                        )
                        hookCount++
                    }
                }
            }
        }

        // 6) Suppress @Mention AI & slash-command AI suppliers
        val mentionMethods = mutableListOf<Pair<String, String>>()
        val commandMethods = mutableListOf<Pair<String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                val strs = m.stringConstants()
                if (m.returnType == "V" && "messaging.mentions.composer.MentionRowSupplierSpec" in strs &&
                    strs.any { it in AI_MENTION_SUPPLIERS }
                ) {
                    mentionMethods += cls.type to m.hookId()
                }
                if (AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "Ljava/util/List;" &&
                    m.parameterTypes.size == 2 &&
                    m.parameterTypes[1].toString() == THREAD_KEY_TYPE &&
                    insns.any { ins ->
                        ins.opcode == Opcode.CHECK_CAST &&
                            ((ins as ReferenceInstruction).reference as? TypeReference)?.type ==
                            "Lcom/facebook/messaging/aibot/page/customcommand/AiPageCustomCommand;"
                    }
                ) {
                    commandMethods += cls.type to m.hookId()
                }
            }
        }
        for ((clsType, methodId) in mentionMethods) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val insns = m.implementation!!.instructions.toList()
            val eqSites = insns.indices.filter { idx ->
                if (insns[idx].opcode != Opcode.IF_EQ) return@filter false
                val eq = insns[idx] as TwoRegisterInstruction
                val stateReg = eq.registerA
                val hitsAi = (idx + 1 until minOf(insns.size, idx + 8)).any { j ->
                    val op = insns[j].opcode
                    (op == Opcode.CONST_STRING || op == Opcode.CONST_STRING_JUMBO) &&
                        ((insns[j] as ReferenceInstruction).reference as? StringReference)?.string in AI_MENTION_SUPPLIERS
                }
                if (!hitsAi) return@filter false
                val defIdx = (idx - 1 downTo maxOf(0, idx - 6)).firstOrNull { j ->
                    (insns[j] as? OneRegisterInstruction)?.registerA == stateReg
                }
                defIdx != null && insns[defIdx].opcode == Opcode.IGET_OBJECT
            }
            for (idx in eqSites.sortedDescending()) {
                val eq = insns[idx] as TwoRegisterInstruction
                val stateReg = eq.registerA
                val sentinelReg = eq.registerB
                if (stateReg < 16 && sentinelReg < 16) {
                    m.addInstructions(
                        idx,
                        """
                            invoke-static {v$stateReg, v$sentinelReg}, $PRIVACY_SAFETY_CLASS->filterAiMentionState(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                            move-result-object v$stateReg
                        """.trimIndent(),
                    )
                    hookCount++
                }
            }
        }
        for ((clsType, methodId) in commandMethods) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            if (m.localRegisterCount() >= 1) {
                m.injectStaticGuard(PRIVACY_SAFETY_CLASS, "shouldHideAiMentionsOrCommands", "const/4 v0, 0x0\nreturn-object v0")
                hookCount++
            }
        }

        if (hookCount == 0) {
            throw PatchException("Messenger removeMetaAi: No Meta AI surfaces matched")
        }
    }
}
