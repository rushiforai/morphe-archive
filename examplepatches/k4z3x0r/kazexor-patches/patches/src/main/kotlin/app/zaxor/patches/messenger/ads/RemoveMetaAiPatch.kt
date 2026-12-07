/*
 * Dynamic Meta AI MobileConfig prefix technique adapted from De-Vanced / ReVanced (GPL-3.0).
 * Plugin gate integration adapted from HushMessenger (GPL-3.0).
 */
package app.zaxor.patches.messenger.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.OpcodesFilter
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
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

private const val MOBILE_CONFIG_UNSAFE_CONTEXT = "Lcom/facebook/mobileconfig/factory/MobileConfigUnsafeContext;"
private const val META_AI_KS_SUFFIX = "SearchAiagentImplementationsKillSwitch"

private val META_AI_DRAWER_PLUGINS = setOf(
    "com.facebook.messaging.navigation.plugins.aicreationfolder.folderitem.AiCreationFolderItem",
    "com.facebook.messaging.navigation.plugins.aihomefolder.folderitem.AiHomeFolderItem",
)

private val META_AI_PLUGIN_GATES = setOf(
    "com.facebook.messaging.inbox.tab.plugins.core.tabtoolbarbutton.aihomebutton.AiHomeButtonKillSwitch",
    "com.facebook.messaging.aibot.plugins.tab.tabcontent.MetaAiTabContentImplementation",
    "com.facebook.messaging.aiagent.plugins.tab.tabcontent.MuseTabContentImplementation",
    "com.facebook.messaging.search.aiagent.plugins.implementations.SearchAiagentImplementationsKillSwitch",
)

private fun Instruction.writesAnyRegister(targets: Set<Int>): Boolean {
    if (!opcode.setsRegister() || this !is OneRegisterInstruction) return false
    if (registerA in targets) return true
    return opcode.setsWideRegister() && (registerA + 1) in targets
}

internal object AiFabComponentFingerprint : Fingerprint(
    strings = listOf("AiFabComponent"),
    filters = OpcodesFilter.opcodesToFilters(Opcode.RETURN_OBJECT),
)

@Suppress("unused")
val removeMetaAiPatch = bytecodePatch(
    name = "Remove Meta AI",
    description = "Removes Meta AI surfaces (floating AI FAB, AI/MUSE bottom tabs, toolbar button, Create/Chat with AIs drawer items, and dynamic Meta AI MobileConfig flags). [Toggle in Settings: Live / Restart for tabs]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_ADS_AI)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.REMOVE_META_AI)
        var hooked = 0

        // 1) Dynamically extract the 7-digit Meta AI MobileConfig prefix & getter name from SearchAiagentImplementationsKillSwitch
        var extractedPrefix: String? = null
        var boolGetterName: String? = null
        classDefForEach { cls ->
            if (extractedPrefix != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                val code = m.implementation?.instructions?.toList() ?: continue
                if (m.stringConstants().none { it.endsWith(META_AI_KS_SUFFIX) }) continue
                var lastWide: Long? = null
                for (ins in code) {
                    if (ins.opcode == Opcode.CONST_WIDE) {
                        lastWide = (ins as WideLiteralInstruction).wideLiteral
                    } else if (ins.opcode == Opcode.INVOKE_INTERFACE) {
                        val ref = (ins as ReferenceInstruction).reference as? MethodReference ?: continue
                        if (ref.definingClass == MOBILE_CONFIG_UNSAFE_CONTEXT &&
                            ref.returnType == "Z" &&
                            ref.parameterTypes.map { it.toString() } == listOf("J") &&
                            lastWide != null
                        ) {
                            extractedPrefix = lastWide.toString().take(7)
                            boolGetterName = ref.name
                            break
                        }
                    }
                }
                if (extractedPrefix != null) break
            }
        }

        val prefix = extractedPrefix
            ?: throw PatchException("Messenger removeMetaAi: Could not extract Meta AI MobileConfig prefix from $META_AI_KS_SUFFIX")
        val getterName = boolGetterName
            ?: throw PatchException("Messenger removeMetaAi: Could not resolve MobileConfigUnsafeContext.(J)Z getter")

        val appOnCreate = ensureMessengerLifecycleHooked()
        if (appOnCreate.localRegisterCount() < 1) {
            throw PatchException("Messenger removeMetaAi: Application.onCreate needs >= 1 local register")
        }
        appOnCreate.addInstructions(
            0,
            """
                const-string v0, "$prefix"
                invoke-static {v0}, $RUNTIME_CLASS->setMetaAiFlagPrefix(Ljava/lang/String;)V
            """.trimIndent(),
        )

        // Resolve all concrete classes implementing MobileConfigUnsafeContext (directly or via interface/superclass hierarchy)
        val superMap = HashMap<String, String?>()
        val ifaceMap = HashMap<String, List<String>>()
        classDefForEach { cls ->
            superMap[cls.type] = cls.superclass
            ifaceMap[cls.type] = cls.interfaces.toList()
        }
        fun implementsMcUnsafe(type: String): Boolean {
            val visited = HashSet<String>()
            val queue = ArrayDeque<String>()
            queue.add(type)
            while (queue.isNotEmpty()) {
                val cur = queue.removeFirst()
                if (!visited.add(cur)) continue
                if (cur == MOBILE_CONFIG_UNSAFE_CONTEXT) return true
                ifaceMap[cur]?.forEach { queue.add(it) }
                superMap[cur]?.let { queue.add(it) }
            }
            return false
        }

        val mcTargets = mutableListOf<Pair<String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX) || AccessFlags.INTERFACE.isSet(cls.accessFlags)) return@classDefForEach
            if (!implementsMcUnsafe(cls.type)) return@classDefForEach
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
                val code = m.implementation!!.instructions.toList()
                val paramRegs = setOf(p1, p2)
                if (code.any { it.writesAnyRegister(paramRegs) }) continue
                val returns = code.indices.filter { code[it].opcode == Opcode.RETURN }
                if (returns.isEmpty()) continue
                val allReturnsSafe = returns.all { idx ->
                    val r = (code[idx] as OneRegisterInstruction).registerA
                    r <= 15 && r != p1 && r != p2
                }
                if (allReturnsSafe) {
                    mcTargets.add(cls.type to m.hookId())
                }
            }
        }
        if (mcTargets.isEmpty()) {
            throw PatchException("Messenger removeMetaAi: No concrete $MOBILE_CONFIG_UNSAFE_CONTEXT->$getterName(J)Z implementation matched")
        }

        for ((clsType, methodId) in mcTargets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val p1 = m.parameterRegister(1)
            val p2 = p1 + 1
            val code = m.implementation!!.instructions.toList()
            val returnIndices = code.indices.filter { code[it].opcode == Opcode.RETURN }.sortedDescending()
            for (retIdx in returnIndices) {
                val retReg = (code[retIdx] as OneRegisterInstruction).registerA
                // replaceInstruction keeps branch targets jumping to retIdx routed through our override!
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
            hooked++
        }

        // 2) Meta AI Floating Action Button (AiFabComponent render -> return null when enabled)
        AiFabComponentFingerprint.methodOrNull?.let { fabRender ->
            if (fabRender.localRegisterCount() >= 1) {
                fabRender.injectRuntimeGuard("shouldRemoveMetaAi", "const/4 v0, 0x0\nreturn-object v0")
                hooked++
            }
        }

        // 3) Drawer/Menu "Create an AI" & "Chat with AIs" visibility gates
        val drawerGateTargets = mutableListOf<Pair<String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.parameterTypes.isEmpty() && m.returnType == "Z" && m.implementation != null &&
                    m.stringConstants().any { it in META_AI_DRAWER_PLUGINS }
                ) {
                    drawerGateTargets.add(cls.type to m.hookId())
                }
            }
        }
        for ((clsType, methodId) in drawerGateTargets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            if (m.localRegisterCount() >= 1) {
                m.injectRuntimeGuard("shouldRemoveMetaAi", "const/4 v0, 0x0\nreturn v0")
                hooked++
            }
        }

        // 4) AI toolbar button & AI/MUSE bottom tab plugin composite gates + tab list filter
        hooked += hookPluginGates(MessengerFeatureId.REMOVE_META_AI, META_AI_PLUGIN_GATES, required = false)
        if (ensureTabConfigHooked()) hooked++

        // 5) Plain Search Hint ("Ask Meta AI or search" -> "Search" in inbox bar & search screen)
        var hintCheckRef: String? = null
        var plainId = 0
        var aiId = 0
        val hintTargets = LinkedHashSet<Pair<String, String>>()
        classDefForEach { cls ->
            if (hintCheckRef != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                val code = m.implementation?.instructions?.toList() ?: continue
                if ("search_bar" !in m.stringConstants()) continue
                for (i in 0 until (code.size - 6).coerceAtLeast(0)) {
                    val call = code[i]
                    val ref = (call as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (ref.returnType != "Z" || ref.parameterTypes.map { it.toString() } != listOf(FB_USER_SESSION)) continue
                    val mv = code[i + 1]
                    if (mv.opcode != Opcode.MOVE_RESULT) continue
                    val hReg = (mv as OneRegisterInstruction).registerA
                    val window = code.subList(i + 2, minOf(code.size, i + 12))
                    val hasGetStr = window.any { w ->
                        ((w as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                            it.definingClass == "Landroid/content/res/Resources;" && it.name == "getString"
                        } == true
                    }
                    val consts = window.filter { it.opcode == Opcode.CONST }.map { (it as NarrowLiteralInstruction).narrowLiteral }
                    val hasBranch = window.any { (it.opcode == Opcode.IF_EQZ || it.opcode == Opcode.IF_NEZ) && (it as OneRegisterInstruction).registerA == hReg }
                    if (hasGetStr && hasBranch && consts.size >= 2) {
                        hintCheckRef = "${ref.definingClass}->${ref.name}(${ref.parameterTypes.joinToString("")})${ref.returnType}"
                        plainId = consts[0]
                        aiId = consts[1]
                        hintTargets.add(cls.type to m.hookId())
                        break
                    }
                }
            }
        }
        val checkRefStr = hintCheckRef
        if (checkRefStr != null) {
            classDefForEach { cls ->
                if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
                for (m in cls.methods) {
                    val code = m.implementation?.instructions?.toList() ?: continue
                    val callsCheck = code.any { ins ->
                        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return@any false
                        "${ref.definingClass}->${ref.name}(${ref.parameterTypes.joinToString("")})${ref.returnType}" == checkRefStr
                    }
                    if (!callsCheck) continue
                    val consts = code.filter { it.opcode == Opcode.CONST }.map { (it as NarrowLiteralInstruction).narrowLiteral }.toSet()
                    if (plainId in consts && aiId in consts) {
                        hintTargets.add(cls.type to m.hookId())
                    }
                }
            }
            for ((clsType, methodId) in hintTargets) {
                val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
                val code = m.implementation!!.instructions.toList()
                val sites = code.indices.filter { idx ->
                    val ref = (code[idx] as? ReferenceInstruction)?.reference as? MethodReference ?: return@filter false
                    "${ref.definingClass}->${ref.name}(${ref.parameterTypes.joinToString("")})${ref.returnType}" == checkRefStr &&
                        code.getOrNull(idx + 1)?.opcode == Opcode.MOVE_RESULT
                }
                for (idx in sites.sortedDescending()) {
                    val reg = (code[idx + 1] as OneRegisterInstruction).registerA
                    if (reg < 16) {
                        m.addInstructions(
                            idx + 2,
                            """
                                invoke-static {v$reg}, $PRIVACY_SAFETY_CLASS->filterAiSearchHint(Z)Z
                                move-result v$reg
                            """.trimIndent(),
                        )
                        hooked++
                    }
                }
            }
        }

        // 6) Hide @ Mention AI plugins (supports both const-string and const-string/jumbo) & / AI commands
        val aiMentionTargets = setOf(
            "messaging.aibot.core.mentionai.MentionAiRowSupplier",
            "messaging.aibot.core.imagine.ImagineRowSupplier",
            "messaging.communitymessaging.ai.mentionrowsupplier.CommunityAiRowSupplier",
        )
        val mentionMethods = mutableListOf<Pair<String, String>>()
        val commandMethods = mutableListOf<Pair<String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                val code = m.implementation?.instructions?.toList() ?: continue
                val strs = m.stringConstants()
                if (m.returnType == "V" && "messaging.mentions.composer.MentionRowSupplierSpec" in strs &&
                    strs.any { it in aiMentionTargets }
                ) {
                    mentionMethods.add(cls.type to m.hookId())
                }
                if (AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "Ljava/util/List;" &&
                    m.parameterTypes.size == 2 &&
                    m.parameterTypes[1].toString() == THREAD_KEY_TYPE &&
                    code.any { ins ->
                        ins.opcode == Opcode.CHECK_CAST &&
                            ((ins as ReferenceInstruction).reference as? TypeReference)?.type ==
                            "Lcom/facebook/messaging/aibot/page/customcommand/AiPageCustomCommand;"
                    }
                ) {
                    commandMethods.add(cls.type to m.hookId())
                }
            }
        }
        // Also wire unified search-section filter so standalone RemoveMetaAi strips AI bots in Search
        if (ensureSearchSectionsHooked()) hooked++

        for ((clsType, methodId) in mentionMethods) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val code = m.implementation!!.instructions.toList()
            val eqIndices = code.indices.filter { idx ->
                if (code[idx].opcode != Opcode.IF_EQ) return@filter false
                val eq = code[idx] as TwoRegisterInstruction
                val stateReg = eq.registerA
                // Must be followed within 8 insns by one of the 3 Meta AI mention plugin class names
                val hitsAiTarget = (idx + 1 until minOf(code.size, idx + 8)).any { j ->
                    val op = code[j].opcode
                    (op == Opcode.CONST_STRING || op == Opcode.CONST_STRING_JUMBO) &&
                        ((code[j] as ReferenceInstruction).reference as? StringReference)?.string in aiMentionTargets
                }
                if (!hitsAiTarget) return@filter false
                // Confirm stateReg was loaded as an Object field (IGET_OBJECT), never a primitive int SGET
                val defIdx = (idx - 1 downTo maxOf(0, idx - 6)).firstOrNull { j ->
                    (code[j] as? OneRegisterInstruction)?.registerA == stateReg
                }
                defIdx != null && code[defIdx].opcode == Opcode.IGET_OBJECT
            }
            for (idx in eqIndices.sortedDescending()) {
                val eq = code[idx] as TwoRegisterInstruction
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
                    hooked++
                }
            }
        }
        for ((clsType, methodId) in commandMethods) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            if (m.localRegisterCount() >= 1) {
                m.injectStaticGuard(PRIVACY_SAFETY_CLASS, "shouldHideAiMentionsOrCommands", "const/4 v0, 0x0\nreturn-object v0")
                hooked++
            }
        }

        if (hooked == 0) {
            throw PatchException("Messenger removeMetaAi: Could not match any Meta AI surface")
        }
    }
}
