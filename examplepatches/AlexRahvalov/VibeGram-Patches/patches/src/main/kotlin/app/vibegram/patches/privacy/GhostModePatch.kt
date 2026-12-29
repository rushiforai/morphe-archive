package app.vibegram.patches.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.vibegram.patches.settings.vibeGramSettingsPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * Adds a Privacy / Ghost Mode category to VibeGram Settings, selectively blocks
 * outgoing read-receipt, typing, story-view, and online-status MTProto requests
 * inside ConnectionsManager.sendRequestInternal, pushes an immediate offline
 * status on enable, optionally defers outgoing messages via Telegram's native
 * scheduleDate, and displays real last-seen activity time in self Profile.
 *
 * Verified against Telegram Android org.telegram.messenger 13.4.6 (build 74211).
 */
@Suppress("unused")
val ghostModePatch = patch(
    name = "Ghost Mode",
    description = "Hide read receipts, typing status, story views, and online status with optional deferred sending in VibeGram Settings.",
    default = true
) {
    compatibleWith(
        Compatibility(
            name = "Telegram Android",
            packageName = "org.telegram.messenger",
            targets = listOf(AppTarget(version = "13.4.6"))
        )
    )

    dependsOn(vibeGramSettingsPatch)

    execute {
        val appCreateMatch = ghostAppOnCreateFingerprint.matchAll(1..1).single()
        val initIndex = appCreateMatch.instructionMatches.first().index + 1
        appCreateMatch.method.addInstructions(
            initIndex,
            """
                invoke-static {p0}, LVibeGramGhostMode;->init(Landroid/content/Context;)V
            """
        )

        val sendRequestMatch = sendRequestInternalFingerprint.matchAll(1..1).single()
        // ConnectionsManager.sendRequestInternal has regs=26, ins=11 (v0..v14 locals, p0=v15, p1=v16).
        // Because p1 is v16 (>= 16), invoke-static/range is required.
        sendRequestMatch.method.addInstructions(
            0,
            """
                invoke-static/range {p1 .. p1}, LVibeGramGhostMode;->shouldBlockRequest(Lorg/telegram/tgnet/TLObject;)Z
                move-result v0
                if-eqz v0, :vg_ghost_allow
                return-void
                :vg_ghost_allow
            """
        )

        val formatStatusMatch = formatUserStatusFingerprint.matchAll(1..1).single()
        // Resolve R.string.Online dynamically from LocaleController.formatUserStatus (Ln76.d0)
        // before modifying it, avoiding any hardcoded resource ID literal.
        val onlineResId = resolveOnlineStringResourceId(
            formatStatusMatch.method.implementation!!.instructions
        )

        // Ln76.d0(int, TLRPC$User, boolean[], boolean[]) has regs=17, ins=4 (p0=v13, p1=v14, p2=v15).
        // Use invoke-static/range to remain safe regardless of register shifts.
        formatStatusMatch.method.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p2}, LVibeGramGhostMode;->getLocalSelfStatus(ILorg/telegram/tgnet/TLRPC${'$'}User;[Z)Ljava/lang/String;
                move-result-object v0
                if-eqz v0, :vg_ghost_default_status
                return-object v0
                :vg_ghost_default_status
            """
        )

        val sendMessageMatch = sendMessageParamsFingerprint.matchAll(1..1).single()
        // SendMessagesHelper.sendMessage(SendMessageParams) (Lh4a.q0(Lf4a;)V) has regs=112, ins=2
        // (p0=v110, p1=v111). Use invoke-static/range because parameter registers are >= 16.
        sendMessageMatch.method.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p1}, LVibeGramGhostMode;->applyDeferredSend(Lvc0;Lf4a;)V
            """
        )

        val openScheduledMatch = openScheduledMessagesFingerprint.matchAll(1..1).single()
        // ChatActivity.openScheduledMessages (Lvr1.za(IZ)V) has regs=8, ins=3 (v0..v4 locals).
        openScheduledMatch.method.addInstructions(
            0,
            """
                invoke-static {}, LVibeGramGhostMode;->shouldSuppressOpenScheduled()Z
                move-result v0
                if-eqz v0, :vg_ghost_open_scheduled
                return-void
                :vg_ghost_open_scheduled
            """
        )

        val profileMatch = profileUpdateDataFingerprint.matchAll(1..1).single()
        val instructions = profileMatch.method.implementation!!.instructions
        val onlineRegs = mutableSetOf<Int>()
        val hookSites = mutableListOf<Pair<Int, Int>>()

        for (i in instructions.indices) {
            val insn = instructions[i]
            if (insn is WideLiteralInstruction && insn is OneRegisterInstruction) {
                if (insn.wideLiteral == onlineResId) {
                    onlineRegs.add(insn.registerA)
                } else {
                    onlineRegs.remove(insn.registerA)
                }
            } else if (insn.opcode == Opcode.INVOKE_STATIC && insn is ReferenceInstruction && insn is FiveRegisterInstruction) {
                val ref = insn.reference as? MethodReference
                if (ref != null &&
                    ref.definingClass == "Ln76;" &&
                    ref.name == "M0" &&
                    ref.parameterTypes.size == 2 &&
                    ref.parameterTypes[0].toString() == "I" &&
                    ref.parameterTypes[1].toString() == "Ljava/lang/String;" &&
                    ref.returnType == "Ljava/lang/String;" &&
                    onlineRegs.contains(insn.registerC)
                ) {
                    val nextInsn = instructions.getOrNull(i + 1)
                    if (nextInsn != null && nextInsn.opcode == Opcode.MOVE_RESULT_OBJECT && nextInsn is OneRegisterInstruction) {
                        hookSites.add((i + 2) to nextInsn.registerA)
                    }
                }
            }
        }

        require(hookSites.isNotEmpty()) {
            "Expected at least one self-profile Online string lookup in ProfileActivity.o4(Z)V"
        }

        for ((insertIndex, resultReg) in hookSites.asReversed()) {
            profileMatch.method.addInstructions(
                insertIndex,
                """
                    invoke-static/range {v$resultReg .. v$resultReg}, LVibeGramGhostMode;->overrideLocalProfileOnline(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$resultReg
                """
            )
        }
    }
}

private fun resolveOnlineStringResourceId(instructions: Iterable<Instruction>): Long {
    val intRegs = mutableMapOf<Int, Long>()
    val stringRegs = mutableMapOf<Int, String>()

    for (insn in instructions) {
        when {
            insn is WideLiteralInstruction && insn is OneRegisterInstruction -> {
                intRegs[insn.registerA] = insn.wideLiteral
                stringRegs.remove(insn.registerA)
            }
            (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
                insn is ReferenceInstruction && insn is OneRegisterInstruction -> {
                val str = (insn.reference as? StringReference)?.string
                if (str != null) {
                    stringRegs[insn.registerA] = str
                    intRegs.remove(insn.registerA)
                }
            }
            insn.opcode == Opcode.INVOKE_STATIC && insn is ReferenceInstruction && insn is FiveRegisterInstruction -> {
                val ref = insn.reference as? MethodReference
                if (ref != null &&
                    ref.definingClass == "Ln76;" &&
                    ref.name == "M0" &&
                    ref.parameterTypes.size == 2 &&
                    ref.parameterTypes[0].toString() == "I" &&
                    ref.parameterTypes[1].toString() == "Ljava/lang/String;" &&
                    ref.returnType == "Ljava/lang/String;" &&
                    stringRegs[insn.registerD] == "Online"
                ) {
                    val resId = intRegs[insn.registerC]
                    if (resId != null) {
                        return resId
                    }
                }
            }
            insn.opcode.setsRegister() && insn is OneRegisterInstruction -> {
                intRegs.remove(insn.registerA)
                stringRegs.remove(insn.registerA)
            }
        }
    }

    error("Could not dynamically resolve R.string.Online resource ID from Ln76.d0")
}

private val ghostAppOnCreateFingerprint = Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Landroid/app/Application;",
            name = "onCreate",
            parameters = emptyList(),
            returnType = "V"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lorg/telegram/messenger/a;" &&
            method.name == "onCreate" &&
            method.parameterTypes.isEmpty() &&
            method.returnType == "V"
    }
)

private val sendRequestInternalFingerprint = Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Lorg/telegram/tgnet/ConnectionsManager;",
            name = "native_sendRequest",
            parameters = listOf("I", "J", "I", "I", "I", "Z", "I", "I"),
            returnType = "V"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lorg/telegram/tgnet/ConnectionsManager;" &&
            method.name == "sendRequestInternal" &&
            method.parameterTypes.firstOrNull()?.toString() == "Lorg/telegram/tgnet/TLObject;" &&
            method.returnType == "V"
    }
)

private val formatUserStatusFingerprint = Fingerprint(
    filters = listOf(
        string("Online")
    ),
    custom = { method, classDef ->
        classDef.type == "Ln76;" &&
            method.name == "d0" &&
            method.parameterTypes.size == 4 &&
            method.parameterTypes[0].toString() == "I" &&
            method.parameterTypes[1].toString() == "Lorg/telegram/tgnet/TLRPC\$User;" &&
            method.parameterTypes[2].toString() == "[Z" &&
            method.parameterTypes[3].toString() == "[Z" &&
            method.returnType == "Ljava/lang/String;"
    }
)

private val profileUpdateDataFingerprint = Fingerprint(
    filters = listOf(
        string("OnlineCount")
    ),
    custom = { method, classDef ->
        classDef.type == "Lorg/telegram/ui/ProfileActivity;" &&
            method.name == "o4" &&
            method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString() == "Z" &&
            method.returnType == "V"
    }
)

private val sendMessageParamsFingerprint = Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Lorg/telegram/tgnet/TLRPC\$TL_messages_sendMessage;",
            name = "<init>",
            parameters = emptyList(),
            returnType = "V"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lh4a;" &&
            method.name == "q0" &&
            method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString() == "Lf4a;" &&
            method.returnType == "V"
    }
)

private val openScheduledMessagesFingerprint = Fingerprint(
    filters = listOf(
        string("chatMode"),
        string("converting_toast")
    ),
    custom = { method, classDef ->
        classDef.type == "Lvr1;" &&
            method.name == "za" &&
            method.parameterTypes.size == 2 &&
            method.parameterTypes[0].toString() == "I" &&
            method.parameterTypes[1].toString() == "Z" &&
            method.returnType == "V"
    }
)
