/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/privacy/HideReadReceiptsPatch.kt
// Kotlin / Morphe Patcher 2.7 / Hide read receipts across standard + E2EE MSYS chats

package app.zaxor.patches.messenger.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.FB_USER_SESSION
import app.zaxor.patches.messenger.shared.MessengerConstants.PRIVACY_CONTACTS_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.PRIVACY_SAFETY_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.RUNTIME_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.THREAD_KEY_TYPE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensureMessengerLifecycleHooked
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.invokeRegisters
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.parameterRegister
import app.zaxor.patches.messenger.shared.stringConstants
import app.zaxor.patches.messenger.shared.writesRegister
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val CHAT_SEEN_JOB = "MARK_THREAD_AS_SEEN_JOB"
private const val CHAT_SEEN_TRACE = "broadcast_message_seen_internal"
private const val SHIM_THREAD_WRITER = "Lcom/facebook/messengershimcqljava/SHIMThreadWriterQuery;"
private const val NATIVE_MARK_READ = "nativeSHIMTransportHybridThreadMarkThreadRead"
private const val MODULAR_MARK_READ_PROCESSOR = "MarkReadProcessor"
private const val MODULAR_MISSING_EXTRAS = "MARK_READ_MISSING_TRANSPORT_EXTRAS"
private const val MARK_READ_TRANSPORT_STR = "markAsReadThreadWithThreadIdentifier"
private const val KOTLIN_FN0 = "Lkotlin/jvm/functions/Function0;"

@Suppress("unused")
val hideReadReceiptsPatch = bytecodePatch(
    name = "Ghost read-receipt shield",
    description = "Prevents Messenger from sending 'Seen' read receipts in both standard and E2EE MSYS chats while preserving manual Mark as read and local unread clearing. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.HIDE_READ_RECEIPTS)

        val chatSeenTargets = mutableListOf<Pair<String, String>>()
        val e2eeCallerTargets = mutableListOf<Pair<String, String>>()
        val modularMarkReadTargets = mutableListOf<Pair<String, String>>()
        val transportMarkReadMethods = LinkedHashSet<String>()

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (method in cls.methods) {
                if (method.implementation == null) continue
                val strings = method.stringConstants()
                if (AccessFlags.STATIC.isSet(method.accessFlags) &&
                    method.returnType == "V" &&
                    method.parameterTypes.map { it.toString() } == listOf(FB_USER_SESSION, cls.type, "Ljava/lang/String;") &&
                    CHAT_SEEN_JOB in strings &&
                    CHAT_SEEN_TRACE in strings
                ) {
                    chatSeenTargets.add(cls.type to method.hookId())
                }

                val callsShimNative = method.implementation!!.instructions.any { ins ->
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                    ref != null && ref.definingClass == SHIM_THREAD_WRITER && ref.name == NATIVE_MARK_READ
                }
                if (callsShimNative && method.returnType == "V") {
                    e2eeCallerTargets.add(cls.type to method.hookId())
                }

                if (!AccessFlags.STATIC.isSet(method.accessFlags) &&
                    method.returnType == "V" &&
                    MARK_READ_TRANSPORT_STR in strings &&
                    method.parameterTypes.map { it.toString() } ==
                    listOf("Ljava/lang/Long;", "Ljava/lang/String;", "Ljava/lang/String;", KOTLIN_FN0, KOTLIN_FN0)
                ) {
                    transportMarkReadMethods.add(method.hookId())
                }

                if (!AccessFlags.STATIC.isSet(method.accessFlags) &&
                    method.returnType == "V" &&
                    MODULAR_MISSING_EXTRAS in strings
                ) {
                    modularMarkReadTargets.add(cls.type to method.hookId())
                }
            }
        }

        var hooked = 0
        val onCreate = ensureMessengerLifecycleHooked()
        val registeredChatSeenClasses = LinkedHashSet<String>()
        for ((clsType, methodId) in chatSeenTargets) {
            val mutCls = mutableClassDefBy(clsType)
            val m = mutCls.methods.first { it.hookId() == methodId }
            if (m.localRegisterCount() >= 1) {
                val p0 = m.parameterRegister(0)
                val p1 = m.parameterRegister(1)
                val p2 = m.parameterRegister(2)
                val javaCls = clsType.removePrefix("L").removeSuffix(";").replace('/', '.')
                if (registeredChatSeenClasses.add(javaCls) && onCreate.localRegisterCount() >= 1) {
                    onCreate.addInstructions(
                        0,
                        """
                            const-string v0, "$javaCls|${m.name}"
                            invoke-static {v0}, $PRIVACY_CONTACTS_CLASS->registerChatSeenMethod(Ljava/lang/String;)V
                        """.trimIndent(),
                    )
                }
                // Structurally resolve the handler's real ThreadKey field (p2 is messageId, NOT ThreadKey!)
                val tkFieldRef = m.implementation!!.instructions.asSequence()
                    .filter { it.opcode == Opcode.IGET_OBJECT }
                    .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
                    .firstOrNull { it.definingClass == clsType && it.type == THREAD_KEY_TYPE }
                    ?: mutCls.instanceFields.firstOrNull { it.type == THREAD_KEY_TYPE }

                val gateSmali = if (p0 < 16 && p1 < 16 && p2 < 16) {
                    val loadTk = if (tkFieldRef != null) {
                        "iget-object v0, v$p1, ${tkFieldRef.definingClass}->${tkFieldRef.name}:$THREAD_KEY_TYPE"
                    } else {
                        "const/4 v0, 0x0"
                    }
                    """
                        $loadTk
                        invoke-static {v$p0, v0, v$p1, v$p2}, $PRIVACY_CONTACTS_CLASS->onChatSeenBroadcast(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;)Z
                        move-result v0
                        if-eqz v0, :stock_chat_seen
                        return-void
                    """.trimIndent()
                } else if (m.localRegisterCount() >= 4) {
                    val loadTk = if (tkFieldRef != null) {
                        "iget-object v1, v2, ${tkFieldRef.definingClass}->${tkFieldRef.name}:$THREAD_KEY_TYPE"
                    } else {
                        "const/4 v1, 0x0"
                    }
                    """
                        move-object/from16 v0, v$p0
                        move-object/from16 v2, v$p1
                        move-object/from16 v3, v$p2
                        $loadTk
                        invoke-static {v0, v1, v2, v3}, $PRIVACY_CONTACTS_CLASS->onChatSeenBroadcast(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;)Z
                        move-result v0
                        if-eqz v0, :stock_chat_seen
                        return-void
                    """.trimIndent()
                } else {
                    """
                        invoke-static {}, $PRIVACY_CONTACTS_CLASS->isReplayingManualSeen()Z
                        move-result v0
                        if-nez v0, :stock_chat_seen
                        invoke-static {}, $RUNTIME_CLASS->shouldHideReadReceipts()Z
                        move-result v0
                        if-eqz v0, :stock_chat_seen
                        invoke-static/range {v$p0 .. v$p2}, $PRIVACY_CONTACTS_CLASS->recordHeldChatSeen(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;)V
                        return-void
                    """.trimIndent()
                }
                m.addInstructionsWithLabels(
                    0,
                    gateSmali,
                    ExternalLabel("stock_chat_seen", m.getInstruction(0)),
                )
                hooked++
            }
        }

        // Guard ModularSync MarkReadProcessor (bypasses broadcastSeenOnIdle and calls markAsReadThreadWithThreadIdentifier directly)
        for ((clsType, methodId) in modularMarkReadTargets) {
            val mutCls = mutableClassDefBy(clsType)
            val m = mutCls.methods.first { it.hookId() == methodId }
            val code = m.implementation!!.instructions.toList()
            val callIdx = code.indexOfFirst { ins ->
                (ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                    ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                        val sig = "${ref.definingClass}->${ref.name}(${ref.parameterTypes.joinToString("")})${ref.returnType}"
                        sig in transportMarkReadMethods || (
                            ref.returnType == "V" &&
                                ref.parameterTypes.map { it.toString() } ==
                                listOf("Ljava/lang/Long;", "Ljava/lang/String;", "Ljava/lang/String;", KOTLIN_FN0, KOTLIN_FN0)
                            )
                    } == true
            }
            if (callIdx >= 0) {
                val origRef = (code[callIdx] as ReferenceInstruction).reference as MethodReference
                val regs = code[callIdx].invokeRegisters()
                val contiguous = regs.size == 6 && (1 until regs.size).all { regs[it] == regs[it - 1] + 1 }
                if (contiguous) {
                    val helperName = "zaxorGuardModularMarkRead"
                    val paramTypes = listOf(
                        origRef.definingClass,
                        "Ljava/lang/Long;",
                        "Ljava/lang/String;",
                        "Ljava/lang/String;",
                        KOTLIN_FN0,
                        KOTLIN_FN0,
                    )
                    if (mutCls.methods.none { it.name == helperName }) {
                        val impl = MutableMethodImplementation(8)
                        val helper = ImmutableMethod(
                            clsType,
                            helperName,
                            paramTypes.map { ImmutableMethodParameter(it, null, null) },
                            "V",
                            AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                            null,
                            null,
                            impl,
                        ).toMutable()
                        helper.addInstructions(
                            0,
                            """
                                invoke-static {p1, p2, p4}, $PRIVACY_CONTACTS_CLASS->shouldSuppressModularMarkRead(Ljava/lang/Long;Ljava/lang/String;Ljava/lang/Object;)Z
                                move-result v0
                                if-eqz v0, :forward_modular_read
                                return-void
                                :forward_modular_read
                                invoke-virtual/range {p0 .. p5}, $origRef
                                return-void
                            """.trimIndent(),
                        )
                        mutCls.methods.add(helper)
                    }
                    m.replaceInstruction(
                        callIdx,
                        "invoke-static/range {v${regs.first()} .. v${regs.last()}}, $clsType->$helperName(${paramTypes.joinToString("")})V",
                    )
                    hooked++
                }
            }
        }

        // Best-effort capture of SDK threadId <-> ThreadKey converter used alongside markAsReadThreadWithThreadIdentifier
        if (transportMarkReadMethods.isNotEmpty()) {
            var converterRef: MethodReference? = null
            classDefForEach { cls ->
                if (converterRef != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
                for (method in cls.methods) {
                    val impl = method.implementation ?: continue
                    if (method.parameterTypes.firstOrNull()?.toString() != THREAD_KEY_TYPE) continue
                    val insns = impl.instructions.toList()
                    val callsTransport = insns.any { ins ->
                        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return@any false
                        "${ref.definingClass}->${ref.name}(${ref.parameterTypes.joinToString("")})${ref.returnType}" in transportMarkReadMethods
                    }
                    if (!callsTransport) continue
                    converterRef = insns.asSequence()
                        .filter { it.opcode == Opcode.INVOKE_VIRTUAL }
                        .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                        .firstOrNull {
                            it.returnType == "Ljava/lang/String;" &&
                                it.parameterTypes.map { p -> p.toString() } == listOf(THREAD_KEY_TYPE)
                        }
                    if (converterRef != null) break
                }
            }
            converterRef?.let { ref ->
                val convCls = classDefByOrNull(ref.definingClass)
                val convMethod = convCls?.let { mutableClassDefBy(it) }?.methods?.firstOrNull {
                    !AccessFlags.STATIC.isSet(it.accessFlags) &&
                        it.name == ref.name &&
                        it.returnType == "Ljava/lang/String;" &&
                        it.parameterTypes.map { p -> p.toString() } == listOf(THREAD_KEY_TYPE) &&
                        it.implementation != null
                }
                if (convMethod != null) {
                    val tkReg = convMethod.parameterRegister(1)
                    val code = convMethod.implementation!!.instructions.toList()
                    val tkWritten = code.any { ins -> ins.writesRegister(tkReg) }
                    if (!tkWritten && tkReg < 16) {
                        for (retIdx in code.indices.filter { code[it].opcode == Opcode.RETURN_OBJECT }.sortedDescending()) {
                            val retReg = (code[retIdx] as OneRegisterInstruction).registerA
                            if (retReg < 16 && retReg != tkReg) {
                                convMethod.replaceInstruction(
                                    retIdx,
                                    "invoke-static {v$tkReg, v$retReg}, $PRIVACY_CONTACTS_CLASS->registerSdkThreadMapping(Ljava/lang/Object;Ljava/lang/String;)V",
                                )
                                convMethod.addInstructions(retIdx + 1, "return-object v$retReg")
                            }
                        }
                    }
                }
            }
        }

        for ((clsType, methodId) in e2eeCallerTargets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            if (m.localRegisterCount() >= 1) {
                val idParamIdx = m.parameterTypes.indexOfFirst {
                    val pt = it.toString()
                    pt == THREAD_KEY_TYPE || pt == "Ljava/lang/String;"
                }
                val notifyLocalLine = if (idParamIdx >= 0) {
                    val paramOneBased = if (AccessFlags.STATIC.isSet(m.accessFlags)) idParamIdx else idParamIdx + 1
                    val idReg = m.parameterRegister(paramOneBased)
                    "invoke-static/range {v$idReg .. v$idReg}, $PRIVACY_SAFETY_CLASS->onReadReceiptSuppressed(Ljava/lang/Object;)V\n"
                } else {
                    ""
                }
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $PRIVACY_CONTACTS_CLASS->isReplayingManualSeen()Z
                        move-result v0
                        if-nez v0, :stock_e2ee_read
                        invoke-static {}, $RUNTIME_CLASS->shouldHideReadReceipts()Z
                        move-result v0
                        if-eqz v0, :stock_e2ee_read
                        invoke-static {}, $PRIVACY_CONTACTS_CLASS->recordHeldE2eeMarker()V
                        ${notifyLocalLine}return-void
                    """.trimIndent(),
                    ExternalLabel("stock_e2ee_read", m.getInstruction(0)),
                )
                hooked++
            }
        }

        if (hooked == 0) {
            throw PatchException("Messenger hideReadReceipts: Could not find read receipt hooks")
        }
    }
}
