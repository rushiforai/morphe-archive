/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/privacy/RecalledMessageVaultPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room 4-layer Recalled Message Vault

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
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.RECALLED_KEEPER_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.THREAD_SUMMARY_TYPE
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
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val ADAPTER_ANCHOR = "MailboxMessageListAdapter.adapt"
private const val ADAPTER_ERR_ANCHOR = "Unable to marshall message with id %s"
private const val CAPABILITIES_TYPE = "Lcom/facebook/xapp/messaging/capability/vector/Capabilities;"
private const val PHOTO_MODEL_TYPE = "Lcom/facebook/xapp/messaging/threadview/model/photo/Photo;"
private const val VIDEO_MODEL_TYPE = "Lcom/facebook/xapp/messaging/threadview/model/video/VideoAttachment;"
private const val VIDEO_DATA_SOURCE_TYPE = "Lcom/facebook/video/engine/api/VideoDataSource;"
private const val WAVEFORM_MODEL_TYPE = "Lcom/facebook/xapp/messaging/threadview/model/audio/WaveformData;"
private const val STICKER_MODEL_TYPE = "Lcom/facebook/stickers/model/Sticker;"
private const val USER_KEY_TYPE = "Lcom/facebook/user/model/UserKey;"
private const val LAST_SNIPPET_IMPL =
    "Lcom/facebook/messaging/threadlist/plugins/core/threadsnippet/lastmessage/LastMessageSnippetImpl;"
private const val NEW_MESSAGE_NOTIF =
    "Lcom/facebook/messaging/notify/type/NewMessageNotification;"
private const val DELTA_APPLICATOR_ANCHOR = "FbnDeleteMessageDeltaApplicator"
private const val DELTA_SENDER_MISMATCH = "message sender does not match delta sender"
private const val DELTA_USER_MISMATCH = "delta sender does not match current user"

private fun String.dexToJava(): String = removePrefix("L").removeSuffix(";").replace('/', '.')

private fun ClassDef.toStringConstants(): Set<String> =
    methods.firstOrNull { it.name == "toString" && it.parameterTypes.isEmpty() }
        ?.stringConstants()
        .orEmpty()

private fun extractT6nToT6mCopyPairs(t6mCtor: Method, t6nType: String, t6mType: String): String {
    val insns = t6mCtor.implementation?.instructions?.toList() ?: return ""
    val regToSrc = HashMap<Int, String>()
    val pairs = LinkedHashSet<String>()
    for (idx in insns.indices) {
        val ins = insns[idx]
        when (ins.opcode) {
            Opcode.IGET, Opcode.IGET_WIDE, Opcode.IGET_OBJECT, Opcode.IGET_BOOLEAN,
            Opcode.IGET_BYTE, Opcode.IGET_CHAR, Opcode.IGET_SHORT,
            -> {
                val ref = (ins as? ReferenceInstruction)?.reference as? FieldReference
                if (ref != null && ref.definingClass == t6nType) {
                    val dstReg = (ins as TwoRegisterInstruction).registerA
                    regToSrc[dstReg] = ref.name
                }
            }
            Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE -> {
                val regs = ins.invokeRegisters()
                val next = insns.getOrNull(idx + 1)
                if (regs.size == 1 && next != null && next.opcode == Opcode.MOVE_RESULT_OBJECT) {
                    val src = regToSrc[regs[0]]
                    if (src != null) {
                        val resReg = (next as OneRegisterInstruction).registerA
                        regToSrc[resReg] = src
                    }
                }
            }
            Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_HIGH16,
            Opcode.CONST_WIDE_16, Opcode.CONST_WIDE_32, Opcode.CONST_WIDE, Opcode.CONST_WIDE_HIGH16,
            Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO, Opcode.CONST_CLASS, Opcode.NEW_INSTANCE,
            -> {
                val dstReg = (ins as OneRegisterInstruction).registerA
                regToSrc.remove(dstReg)
            }
            Opcode.IPUT, Opcode.IPUT_WIDE, Opcode.IPUT_OBJECT, Opcode.IPUT_BOOLEAN,
            Opcode.IPUT_BYTE, Opcode.IPUT_CHAR, Opcode.IPUT_SHORT,
            -> {
                val ref = (ins as? ReferenceInstruction)?.reference as? FieldReference
                if (ref != null && ref.definingClass == t6mType) {
                    val valReg = (ins as TwoRegisterInstruction).registerA
                    val src = regToSrc[valReg]
                    if (src != null) {
                        pairs.add("$src>${ref.name}")
                    }
                }
            }
            else -> {}
        }
    }
    return pairs.joinToString(",")
}

@Suppress("unused")
val recalledMessageVaultPatch = bytecodePatch(
    name = "Recalled message vault (keep all unsent messages)",
    description = "Keeps recalled text, photos, videos, voice notes, stickers, files, and links visible in-chat with a crimson [Recalled] badge, restores inbox previews, and archives recalled items into a searchable on-device Vault Studio. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.RECALLED_MESSAGE_VAULT)

        val bridge = LinkedHashMap<String, String>()
        var hookedLayers = 0

        // ── Layer 1: Universal ThreadView Marshaller (MailboxMessageListAdapter) ──
        var marshallClsType: String? = null
        var marshallMethodId: String? = null
        classDefForEach { cls ->
            if (marshallClsType != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hasAnchor = cls.methods.any { m ->
                val strs = m.stringConstants()
                ADAPTER_ANCHOR in strs && ADAPTER_ERR_ANCHOR in strs
            }
            if (!hasAnchor) return@classDefForEach
            val target = cls.methods.firstOrNull { m ->
                AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.implementation != null &&
                    m.parameterTypes.size == 8 &&
                    m.parameterTypes[1].toString() == CAPABILITIES_TYPE &&
                    m.parameterTypes[2].toString() == cls.type &&
                    m.parameterTypes[6].toString() == "I" &&
                    m.parameterTypes[7].toString() == "I" &&
                    m.returnType.startsWith("L")
            }
            if (target != null) {
                marshallClsType = cls.type
                marshallMethodId = target.hookId()
            }
        }

        val mClsType = marshallClsType
            ?: throw PatchException("Messenger recalledMessageVault: Could not resolve MailboxMessageListAdapter marshaller")
        val mMutCls = mutableClassDefBy(mClsType)
        val marshallMethod = mMutCls.methods.first { it.hookId() == marshallMethodId }
        val vsbType = marshallMethod.returnType
        val marshallInsns = marshallMethod.implementation!!.instructions.toList()

        // Structurally resolve T6M base builder, T6M.A00 build(), T6M.A01 metaPut(), and C6lF metadata populator
        var t6mType: String? = null
        var t6mBuildName = ""
        var t6mMetaPutName = ""
        var c6lFType: String? = null
        var c6lFMethodName = ""
        for (ins in marshallInsns) {
            if (ins.opcode != Opcode.INVOKE_VIRTUAL && ins.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
            if (ref.parameterTypes.isEmpty() && ref.returnType == vsbType && !ref.definingClass.startsWith(EXTENSION_PREFIX)) {
                t6mType = ref.definingClass
                t6mBuildName = ref.name
            } else if (ref.returnType == "V" && ref.parameterTypes.size == 8 &&
                ref.parameterTypes[6].toString() == "I" && ref.parameterTypes[7].toString() == "I"
            ) {
                c6lFType = ref.definingClass
                c6lFMethodName = ref.name
            }
        }
        val resolvedT6mType = t6mType
            ?: throw PatchException("Messenger recalledMessageVault: Could not resolve base message builder type")
        for (ins in marshallInsns) {
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
            if (ref.definingClass == resolvedT6mType && ref.returnType == "V" && ref.parameterTypes.size == 2) {
                t6mMetaPutName = ref.name
                break
            }
        }
        val t6mCls = classDefByOrNull(resolvedT6mType)
            ?: throw PatchException("Messenger recalledMessageVault: Missing T6M class definition")
        val t6mCopyCtor = t6mCls.methods.firstOrNull { m ->
            m.name == "<init>" && m.parameterTypes.size == 1 && m.parameterTypes[0].toString().startsWith("L")
        } ?: throw PatchException("Messenger recalledMessageVault: Missing T6M copy constructor")
        val t6nType = t6mCopyCtor.parameterTypes[0].toString()
        val t6nCls = classDefByOrNull(t6nType)
            ?: throw PatchException("Messenger recalledMessageVault: Missing T6N base class definition")

        bridge["t6mBase"] = resolvedT6mType.dexToJava()
        bridge["t6nBase"] = t6nType.dexToJava()
        bridge["t6mBuild"] = t6mBuildName
        bridge["t6mMetaPut"] = t6mMetaPutName
        bridge["copyPairs"] = extractT6nToT6mCopyPairs(t6mCopyCtor, t6nType, resolvedT6mType)

        // Resolve T6N base getters: getId, offlineId, sender (C6jq), timestampMs, isSelf
        val c6lFMethod = c6lFType?.let { classDefByOrNull(it) }?.methods?.firstOrNull { it.name == c6lFMethodName }
        val c6lFWrites = c6lFMethod?.implementation?.instructions
            ?.filter { it.opcode in setOf(Opcode.IPUT, Opcode.IPUT_WIDE, Opcode.IPUT_OBJECT, Opcode.IPUT_BOOLEAN) }
            ?.mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
            ?.filter { it.definingClass == resolvedT6mType }
            .orEmpty()
        val firstLongFieldOnT6m = c6lFWrites.firstOrNull { it.type == "J" }?.name.orEmpty()
        val firstBoolFieldOnT6m = c6lFWrites.firstOrNull { it.type == "Z" }?.name.orEmpty()
        val firstStrFieldOnT6m = c6lFWrites.firstOrNull { it.type == "Ljava/lang/String;" }?.name.orEmpty()
        val copyPairMap = bridge["copyPairs"]!!.split(",")
            .mapNotNull { tok ->
                val i = tok.indexOf('>')
                if (i > 0) tok.substring(i + 1) to tok.substring(0, i) else null
            }.toMap()
        val tsFieldOnT6n = copyPairMap[firstLongFieldOnT6m].orEmpty()
        val isSelfFieldOnT6n = copyPairMap[firstBoolFieldOnT6m].orEmpty()
        val offlineFieldOnT6n = copyPairMap[firstStrFieldOnT6m].orEmpty()

        fun findT6nGetterReading(fieldName: String, returnType: String): String {
            if (fieldName.isEmpty()) return ""
            return t6nCls.methods.firstOrNull { m ->
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.parameterTypes.isEmpty() &&
                    m.returnType == returnType &&
                    m.implementation?.instructions?.any { ins ->
                        val ref = (ins as? ReferenceInstruction)?.reference as? FieldReference
                        ref != null && ref.definingClass == t6nType && ref.name == fieldName
                    } == true
            }?.name.orEmpty()
        }

        val senderMethod = t6nCls.methods.firstOrNull { m ->
            !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.parameterTypes.isEmpty() &&
                m.returnType.startsWith("L") &&
                classDefByOrNull(m.returnType)?.instanceFields?.any { it.type == USER_KEY_TYPE } == true
        }
        val senderType = senderMethod?.returnType.orEmpty()
        bridge["t6nGetId"] = t6nCls.methods.firstOrNull { it.name == "getId" && it.parameterTypes.isEmpty() }?.name ?: "getId"
        bridge["t6nOfflineId"] = findT6nGetterReading(offlineFieldOnT6n, "Ljava/lang/String;").ifEmpty {
            t6nCls.methods.firstOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.isEmpty() &&
                    it.returnType == "Ljava/lang/String;" &&
                    it.name !in setOf("getId", "getLoggingId", "toString")
            }?.name.orEmpty()
        }
        bridge["t6nSender"] = senderMethod?.name.orEmpty()
        bridge["t6nTimestamp"] = findT6nGetterReading(tsFieldOnT6n, "J")
        bridge["t6nIsSelf"] = findT6nGetterReading(isSelfFieldOnT6n, "Z")
        t6nCls.methods.firstOrNull { m ->
            !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.parameterTypes.size == 2 &&
                m.returnType == vsbType &&
                m.parameterTypes.all { it.toString().startsWith("L") }
        }?.let { bridge["t6nWithMeta"] = it.name }

        // Resolve senderIdField (read on C6jq inside C6lF.A00)
        if (senderType.isNotEmpty() && c6lFMethod != null) {
            val senderIdField = c6lFMethod.implementation?.instructions?.asSequence()
                ?.filter { it.opcode == Opcode.IGET_OBJECT }
                ?.mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
                ?.firstOrNull { it.definingClass == senderType && it.type == "Ljava/lang/String;" }
                ?.name.orEmpty()
            if (senderIdField.isNotEmpty()) bridge["senderIdField"] = senderIdField
        }

        // Resolve all Vsb subclasses (1-hop or 2-hop subclasses of T6N)
        val t6nDirectChildren = HashSet<String>()
        classDefForEach { cls ->
            if (cls.superclass == t6nType) t6nDirectChildren.add(cls.type)
        }
        var textMsgType = ""
        var tombstoneBuilderType = ""
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val isT6nSub = cls.superclass == t6nType || cls.superclass in t6nDirectChildren
            if (!isT6nSub) return@classDefForEach
            val toStr = cls.toStringConstants()
            val fieldTypes = cls.instanceFields.map { it.type }.toSet()
            val singleCtorParam = cls.methods.firstOrNull {
                it.name == "<init>" && it.parameterTypes.size == 1
            }?.parameterTypes?.get(0)?.toString().orEmpty()

            when {
                toStr.any { it.contains("[TombstoneMessage") } -> {
                    bridge["tombstoneMsg"] = cls.type.dexToJava()
                    bridge["tombstoneText"] = cls.instanceFields.firstOrNull { it.type == "Ljava/lang/String;" }?.name.orEmpty()
                    tombstoneBuilderType = singleCtorParam
                }
                "Ljava/lang/CharSequence;" in fieldTypes && "Ljava/lang/String;" in fieldTypes &&
                    singleCtorParam.isNotEmpty() &&
                    classDefByOrNull(singleCtorParam)?.superclass == resolvedT6mType &&
                    classDefByOrNull(singleCtorParam)?.instanceFields?.any { it.type == "Ljava/lang/CharSequence;" } == true -> {
                    textMsgType = cls.type
                    bridge["textMsg"] = cls.type.dexToJava()
                    bridge["textBuilder"] = singleCtorParam.dexToJava()
                    bridge["textMsgStr"] = cls.instanceFields.first { it.type == "Ljava/lang/String;" }.name
                    bridge["textMsgCharSeq"] = cls.instanceFields.first { it.type == "Ljava/lang/CharSequence;" }.name
                    bridge["textBuilderCharSeq"] = classDefByOrNull(singleCtorParam)!!
                        .instanceFields.first { it.type == "Ljava/lang/CharSequence;" }.name
                }
                VIDEO_MODEL_TYPE in fieldTypes -> {
                    bridge["videoMsg"] = cls.type.dexToJava()
                    if (singleCtorParam.isNotEmpty()) bridge["videoBuilder"] = singleCtorParam.dexToJava()
                }
                WAVEFORM_MODEL_TYPE in fieldTypes && "Landroid/net/Uri;" in fieldTypes -> {
                    bridge["audioMsg"] = cls.type.dexToJava()
                    if (singleCtorParam.isNotEmpty()) bridge["audioBuilder"] = singleCtorParam.dexToJava()
                }
                STICKER_MODEL_TYPE in fieldTypes -> {
                    bridge["stickerMsg"] = cls.type.dexToJava()
                }
                toStr.any { it.contains("[StickerAssetMessage") } -> {
                    bridge["stickerAssetMsg"] = cls.type.dexToJava()
                }
                toStr.any { it.contains("[AttachmentMessage") } -> {
                    bridge["attachmentMsg"] = cls.type.dexToJava()
                }
                toStr.any { it.contains("[XmaMessage") } -> {
                    bridge["xmaMsg"] = cls.type.dexToJava()
                }
                toStr.any { it.contains("[PhotoMessage") } ||
                    ("Lcom/google/common/collect/ImmutableList;" in fieldTypes &&
                        cls.methods.any { m ->
                            m.implementation?.instructions?.any { ins ->
                                ((ins as? ReferenceInstruction)?.reference as? TypeReference)?.type == PHOTO_MODEL_TYPE
                            } == true
                        }) -> {
                    bridge["photoMsg"] = cls.type.dexToJava()
                    if (singleCtorParam.isNotEmpty()) bridge["photoBuilder"] = singleCtorParam.dexToJava()
                }
            }
        }
        // Fallback PhotoMessage check via builder referencing Photo
        if ("photoMsg" !in bridge) {
            classDefForEach { cls ->
                if ("photoMsg" in bridge || cls.superclass != t6nType) return@classDefForEach
                if ("Lcom/google/common/collect/ImmutableList;" !in cls.instanceFields.map { it.type }) return@classDefForEach
                val ctorParam = cls.methods.firstOrNull { it.name == "<init>" && it.parameterTypes.size == 1 }
                    ?.parameterTypes?.get(0)?.toString() ?: return@classDefForEach
                val builderCls = classDefByOrNull(ctorParam) ?: return@classDefForEach
                if (builderCls.superclass == resolvedT6mType &&
                    builderCls.instanceFields.any { it.type == "Lcom/google/common/collect/ImmutableList;" } &&
                    cls.methods.any { m -> m.name == "toString" }
                ) {
                    bridge["photoMsg"] = cls.type.dexToJava()
                    bridge["photoBuilder"] = ctorParam.dexToJava()
                }
            }
        }

        // Structurally resolve Photo item builder (X.7F6) and its fields from Photo.toString() + Photo.<init>(builder)
        classDefByOrNull(PHOTO_MODEL_TYPE)?.let { photoCls ->
            val pbCtor = photoCls.methods.firstOrNull {
                it.name == "<init>" && it.parameterTypes.size == 1 && it.parameterTypes[0].toString().startsWith("L")
            }
            val pbType = pbCtor?.parameterTypes?.get(0)?.toString().orEmpty()
            val toStrM = photoCls.methods.firstOrNull { it.name == "toString" && it.parameterTypes.isEmpty() }
            if (pbType.isNotEmpty() && pbCtor != null && toStrM?.implementation != null) {
                bridge["photoItemBuilder"] = pbType.dexToJava()
                // Map Photo field -> PhotoBuilder field via Photo.<init>(pb)
                val photoToPb = HashMap<String, String>()
                val pbInsns = pbCtor.implementation!!.instructions.toList()
                val pbReg = HashMap<Int, String>()
                for (ins in pbInsns) {
                    when (ins.opcode) {
                        Opcode.IGET, Opcode.IGET_WIDE, Opcode.IGET_OBJECT, Opcode.IGET_BOOLEAN -> {
                            val ref = (ins as? ReferenceInstruction)?.reference as? FieldReference
                            if (ref != null && ref.definingClass == pbType) {
                                pbReg[(ins as TwoRegisterInstruction).registerA] = ref.name
                            }
                        }
                        Opcode.IPUT, Opcode.IPUT_WIDE, Opcode.IPUT_OBJECT, Opcode.IPUT_BOOLEAN -> {
                            val ref = (ins as? ReferenceInstruction)?.reference as? FieldReference
                            if (ref != null && ref.definingClass == PHOTO_MODEL_TYPE) {
                                val src = pbReg[(ins as TwoRegisterInstruction).registerA]
                                if (src != null) photoToPb[ref.name] = src
                            }
                        }
                        else -> {}
                    }
                }
                // Map label -> Photo field from Photo.toString() ("..., photoUri=", sb.append(reg))
                val tsInsns = toStrM.implementation!!.instructions.toList()
                val tsReg = HashMap<Int, Pair<String, String>>()
                val labelToBridgeKey = mapOf(
                    ", id=" to ("pId" to "Ljava/lang/String;"),
                    ", messageId=" to ("pMsgId" to "Ljava/lang/String;"),
                    ", mimeType=" to ("pMime" to "Ljava/lang/String;"),
                    ", photoUri=" to ("pUri" to "Ljava/lang/String;"),
                    ", thumbnailUri=" to ("pThumbUri" to "Ljava/lang/String;"),
                    ", photoWidthPx=" to ("pW" to "I"),
                    ", photoHeightPx=" to ("pH" to "I"),
                    ", thumbnailWidthPx=" to ("pThumbW" to "I"),
                    ", thumbnailHeightPx=" to ("pThumbH" to "I"),
                )
                var pendingKey: Pair<String, String>? = null
                for (ins in tsInsns) {
                    when (ins.opcode) {
                        Opcode.IGET, Opcode.IGET_WIDE, Opcode.IGET_OBJECT, Opcode.IGET_BOOLEAN -> {
                            val ref = (ins as? ReferenceInstruction)?.reference as? FieldReference
                            val dst = (ins as TwoRegisterInstruction).registerA
                            if (ref != null && ref.definingClass == PHOTO_MODEL_TYPE) {
                                tsReg[dst] = ref.name to ref.type
                            } else {
                                tsReg.remove(dst)
                            }
                        }
                        Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16 -> {
                            val t = ins as TwoRegisterInstruction
                            val srcVal = tsReg[t.registerB]
                            if (srcVal != null) tsReg[t.registerA] = srcVal else tsReg.remove(t.registerA)
                        }
                        Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO -> {
                            val dstReg = (ins as OneRegisterInstruction).registerA
                            tsReg.remove(dstReg)
                            val s = ((ins as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.StringReference)?.string
                            if (s != null && s in labelToBridgeKey) {
                                pendingKey = labelToBridgeKey[s]
                            }
                        }
                        Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE -> {
                            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                            if (pendingKey != null && ref != null &&
                                ref.definingClass == "Ljava/lang/StringBuilder;" &&
                                ref.name == "append" &&
                                ref.parameterTypes.size == 1 &&
                                ref.parameterTypes[0].toString() == pendingKey.second
                            ) {
                                val regs = ins.invokeRegisters()
                                if (regs.size == 2) {
                                    val pair = tsReg[regs[1]]
                                    if (pair != null && pair.second == pendingKey.second) {
                                        val pbField = photoToPb[pair.first]
                                        if (pbField != null) {
                                            bridge[pendingKey.first] = pbField
                                            pendingKey = null
                                        }
                                    }
                                }
                            }
                        }
                        else -> {}
                    }
                }
            }
        }

        if (textMsgType.isEmpty() || "tombstoneMsg" !in bridge) {
            throw PatchException("Messenger recalledMessageVault: Could not resolve TextMessage ($textMsgType) or TombstoneMessage")
        }

        // Structurally resolve VideoAttachment constructor parameter indices + VideoDataSource builder fields
        classDefByOrNull(VIDEO_MODEL_TYPE)?.let { vaCls ->
            val bigCtor = vaCls.methods
                .filter { it.name == "<init>" && it.implementation != null && it.parameterTypes.size >= 15 }
                .maxByOrNull { it.parameterTypes.size }
            val toStrM = vaCls.methods.firstOrNull { it.name == "toString" && it.parameterTypes.isEmpty() && it.implementation != null }
            if (bigCtor != null && toStrM != null) {
                // Map parameter index -> register number (accounting for 2-slot wide J/D params)
                val impl = bigCtor.implementation!!
                var totalParamRegs = 1 // 'this'
                for (pt in bigCtor.parameterTypes) {
                    val s = pt.toString()
                    totalParamRegs += if (s == "J" || s == "D") 2 else 1
                }
                val firstParamReg = impl.registerCount - totalParamRegs
                val regToParamIdx = HashMap<Int, Int>()
                var curReg = firstParamReg + 1 // skip 'this'
                for (pIdx in bigCtor.parameterTypes.indices) {
                    regToParamIdx[curReg] = pIdx
                    val s = bigCtor.parameterTypes[pIdx].toString()
                    curReg += if (s == "J" || s == "D") 2 else 1
                }
                val vaFieldToParamIdx = HashMap<String, Int>()
                for (ins in impl.instructions) {
                    when (ins.opcode) {
                        Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16,
                        Opcode.MOVE_WIDE, Opcode.MOVE_WIDE_FROM16, Opcode.MOVE_WIDE_16,
                        Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16,
                        -> {
                            val t = ins as TwoRegisterInstruction
                            val srcP = regToParamIdx[t.registerB]
                            if (srcP != null) regToParamIdx[t.registerA] = srcP else regToParamIdx.remove(t.registerA)
                        }
                        Opcode.IPUT, Opcode.IPUT_WIDE, Opcode.IPUT_OBJECT, Opcode.IPUT_BOOLEAN,
                        Opcode.IPUT_BYTE, Opcode.IPUT_CHAR, Opcode.IPUT_SHORT,
                        -> {
                            val ref = (ins as? ReferenceInstruction)?.reference as? FieldReference
                            if (ref != null && ref.definingClass == VIDEO_MODEL_TYPE) {
                                val pIdx = regToParamIdx[(ins as TwoRegisterInstruction).registerA]
                                if (pIdx != null) vaFieldToParamIdx[ref.name] = pIdx
                            }
                        }
                        else -> {}
                    }
                }
                // Walk VideoAttachment.toString() to bind semantic labels -> field -> param index
                val vaLabelMap = mapOf(
                    ", durationMs=" to ("vaDurIdx" to "J"),
                    ", endPositionMs=" to ("vaEndPosIdx" to "J"),
                    ", startPositionMs=" to ("vaStartPosIdx" to "J"),
                    ", height=" to ("vaHeightIdx" to "I"),
                    ", id=" to ("vaIdIdx" to "Ljava/lang/String;"),
                    ", thumbnailUri=" to ("vaThumbIdx" to "Landroid/net/Uri;"),
                )
                var vaPending: Pair<String, String>? = null
                var sawEndPos = false
                var sawHdBitrate = false
                var sawVideoSources = false
                var endPosFieldName = ""
                val vaTsReg = HashMap<Int, Pair<String, String>>()
                for (ins in toStrM.implementation!!.instructions) {
                    when (ins.opcode) {
                        Opcode.IGET, Opcode.IGET_WIDE, Opcode.IGET_OBJECT, Opcode.IGET_BOOLEAN -> {
                            val ref = (ins as? ReferenceInstruction)?.reference as? FieldReference
                            val dst = (ins as TwoRegisterInstruction).registerA
                            if (ref != null && ref.definingClass == VIDEO_MODEL_TYPE) {
                                vaTsReg[dst] = ref.name to ref.type
                                if (sawEndPos && !sawHdBitrate && ref.type == "J" &&
                                    endPosFieldName.isNotEmpty() && ref.name != endPosFieldName &&
                                    "vaFileSizeIdx" !in bridge
                                ) {
                                    vaFieldToParamIdx[ref.name]?.let { bridge["vaFileSizeIdx"] = it.toString() }
                                }
                                if (sawVideoSources && ref.type == "I") {
                                    vaFieldToParamIdx[ref.name]?.let { bridge["vaWidthIdx"] = it.toString() }
                                }
                            } else {
                                vaTsReg.remove(dst)
                            }
                        }
                        Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO -> {
                            vaTsReg.remove((ins as OneRegisterInstruction).registerA)
                            val s = ((ins as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.StringReference)?.string
                            if (s != null) {
                                if (s == ", endPositionMs=") sawEndPos = true
                                if (s == ", hdBitrate=") sawHdBitrate = true
                                if (s == ", videoSources=") sawVideoSources = true
                                if (s in vaLabelMap) vaPending = vaLabelMap[s]
                            }
                        }
                        Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE -> {
                            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                            if (vaPending != null && ref != null &&
                                ref.definingClass == "Ljava/lang/StringBuilder;" &&
                                ref.name == "append" &&
                                ref.parameterTypes.size == 1
                            ) {
                                val expectedAppendParam = if (vaPending.second.startsWith("L")) {
                                    if (vaPending.second == "Ljava/lang/String;") "Ljava/lang/String;" else "Ljava/lang/Object;"
                                } else {
                                    vaPending.second
                                }
                                if (ref.parameterTypes[0].toString() == expectedAppendParam) {
                                    val regs = ins.invokeRegisters()
                                    if (regs.size >= 2) {
                                        val pair = vaTsReg[regs[1]]
                                        if (pair != null && pair.second == vaPending.second) {
                                            val pIdx = vaFieldToParamIdx[pair.first]
                                            if (pIdx != null) {
                                                bridge[vaPending.first] = pIdx.toString()
                                                if (vaPending.first == "vaDurIdx") {
                                                    bridge["vaDurField"] = pair.first
                                                }
                                                if (vaPending.first == "vaEndPosIdx") {
                                                    endPosFieldName = pair.first
                                                }
                                                vaPending = null
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        else -> {}
                    }
                }
            }
        }
        classDefByOrNull(VIDEO_DATA_SOURCE_TYPE)?.let { vdsCls ->
            val vdsBuilderCtor = vdsCls.methods.firstOrNull {
                it.name == "<init>" && it.implementation != null && it.parameterTypes.size == 1 &&
                    it.parameterTypes[0].toString().startsWith("L") &&
                    it.parameterTypes[0].toString() != "Landroid/os/Parcel;"
            }
            val vdsToStr = vdsCls.methods.firstOrNull { it.name == "toString" && it.parameterTypes.isEmpty() && it.implementation != null }
            val vdsBuilderType = vdsBuilderCtor?.parameterTypes?.get(0)?.toString().orEmpty()
            val vdsBuilderCls = if (vdsBuilderType.isNotEmpty()) classDefByOrNull(vdsBuilderType) else null
            if (vdsBuilderCtor != null && vdsBuilderCls != null && vdsToStr != null) {
                bridge["vdsBuilder"] = vdsBuilderType.dexToJava()
                // Primary Uri field on VideoDataSource is the first Uri field read in toString()
                val primaryVdsUriField = vdsToStr.implementation!!.instructions.asSequence()
                    .filter { it.opcode == Opcode.IGET_OBJECT }
                    .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
                    .firstOrNull { it.definingClass == VIDEO_DATA_SOURCE_TYPE && it.type == "Landroid/net/Uri;" }
                    ?.name.orEmpty()
                // Map primaryVdsUriField back to vdsBuilder field via VideoDataSource.<init>(builder)
                val vdsReg = HashMap<Int, String>()
                for (ins in vdsBuilderCtor.implementation!!.instructions) {
                    when (ins.opcode) {
                        Opcode.IGET_OBJECT -> {
                            val ref = (ins as? ReferenceInstruction)?.reference as? FieldReference
                            if (ref != null && ref.definingClass == vdsBuilderType) {
                                vdsReg[(ins as TwoRegisterInstruction).registerA] = ref.name
                            }
                        }
                        Opcode.IPUT_OBJECT -> {
                            val ref = (ins as? ReferenceInstruction)?.reference as? FieldReference
                            if (ref != null && ref.definingClass == VIDEO_DATA_SOURCE_TYPE && ref.name == primaryVdsUriField) {
                                vdsReg[(ins as TwoRegisterInstruction).registerA]?.let { bridge["vdsUriField"] = it }
                            }
                        }
                        else -> {}
                    }
                }
                // StreamSourceType enum field on vdsBuilder (read in VideoDataSource.toString())
                val streamEnumType = vdsToStr.implementation!!.instructions.asSequence()
                    .filter { it.opcode == Opcode.IGET_OBJECT }
                    .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
                    .firstOrNull { ref ->
                        ref.definingClass == VIDEO_DATA_SOURCE_TYPE &&
                            ref.type != "Landroid/net/Uri;" &&
                            classDefByOrNull(ref.type)?.superclass == "Ljava/lang/Enum;"
                    }?.type.orEmpty()
                if (streamEnumType.isNotEmpty()) {
                    vdsBuilderCls.instanceFields.firstOrNull { it.type == streamEnumType }?.let {
                        bridge["vdsStreamTypeField"] = it.name
                    }
                }
            }
        }

        // Resolve senderNameField (the String field on C6jq read inside Tombstone C6WI builder C6WV.A6q)
        if (tombstoneBuilderType.isNotEmpty() && senderType.isNotEmpty()) {
            classDefForEach { cls ->
                if ("senderNameField" in bridge || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
                for (m in cls.methods) {
                    if (m.returnType != resolvedT6mType || m.parameterTypes.size != 8) continue
                    val insns = m.implementation?.instructions?.toList() ?: continue
                    val createsTombstoneBuilder = insns.any { ins ->
                        ins.opcode == Opcode.NEW_INSTANCE &&
                            ((ins as ReferenceInstruction).reference as? TypeReference)?.type == tombstoneBuilderType
                    }
                    if (!createsTombstoneBuilder) continue
                    val nameField = insns.asSequence()
                        .filter { it.opcode == Opcode.IGET_OBJECT }
                        .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
                        .firstOrNull { it.definingClass == senderType && it.type == "Ljava/lang/String;" }
                        ?.name.orEmpty()
                    if (nameField.isNotEmpty()) {
                        bridge["senderNameField"] = nameField
                        break
                    }
                }
            }
        }

        // Resolve Spannable metadata key/value (C7GB.A00 / C7GC(Spannable)) used by TextMessage decorator (C6cD / 7G9)
        val textBuilderType = "L${bridge["textBuilder"]!!.replace('.', '/')};"
        classDefForEach { cls ->
            if ("spanKey" in bridge || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                val instantiatesTextBuilder = insns.any { ins ->
                    ins.opcode == Opcode.NEW_INSTANCE &&
                        ((ins as ReferenceInstruction).reference as? TypeReference)?.type == textBuilderType
                }
                if (!instantiatesTextBuilder) continue
                val spanValCtor = insns.asSequence()
                    .filter { it.opcode == Opcode.INVOKE_DIRECT }
                    .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                    .firstOrNull { ref ->
                        ref.name == "<init>" &&
                            ref.parameterTypes.map { it.toString() } == listOf("Landroid/text/Spannable;")
                    } ?: continue
                val metaCallIdx = insns.indexOfFirst { ins ->
                    (ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                        ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                            ref.definingClass == resolvedT6mType && ref.name == t6mMetaPutName
                        } == true
                }
                val spanKeyRef = (0 until (if (metaCallIdx > 0) metaCallIdx else insns.size)).asSequence()
                    .map { insns[it] }
                    .filter { it.opcode == Opcode.SGET_OBJECT }
                    .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
                    .lastOrNull { it.type == it.definingClass }
                if (spanKeyRef != null) {
                    bridge["spanKey"] = spanKeyRef.definingClass.dexToJava()
                    bridge["spanKeyField"] = spanKeyRef.name
                    bridge["spanVal"] = spanValCtor.definingClass.dexToJava()
                    break
                }
            }
        }

        // Resolve universal MustacheMetadata and hook its ThreadView renderer dynamically
        // so ALL recalled media types (photo, view-once photo, video, audio, sticker, file, link) display a crimson [Đã thu hồi] label.
        var mustacheValType = ""
        classDefForEach { cls ->
            if (mustacheValType.isNotEmpty() || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (cls.toStringConstants().any { it.contains("MustacheMetadata(text=") }) {
                mustacheValType = cls.type
                bridge["mustacheVal"] = cls.type.dexToJava()
            }
        }
        var mustacheKeyType = ""
        var mustacheKeyFieldName = ""
        if (mustacheValType.isNotEmpty()) {
            classDefForEach { cls ->
                if (mustacheKeyType.isNotEmpty() || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
                for (m in cls.methods) {
                    val insns = m.implementation?.instructions?.toList() ?: continue
                    val newIdx = insns.indexOfFirst { ins ->
                        ins.opcode == Opcode.NEW_INSTANCE &&
                            ((ins as ReferenceInstruction).reference as? TypeReference)?.type == mustacheValType
                    }
                    if (newIdx <= 0) continue
                    val hasMetaPut = insns.any { ins ->
                        (ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                            ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                                ref.definingClass == resolvedT6mType && ref.name == t6mMetaPutName
                            } == true
                    }
                    if (!hasMetaPut) continue
                    val keyRef = (0 until newIdx).asSequence()
                        .map { insns[it] }
                        .filter { it.opcode == Opcode.SGET_OBJECT }
                        .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
                        .lastOrNull { it.type == it.definingClass }
                    if (keyRef != null) {
                        mustacheKeyType = keyRef.definingClass
                        mustacheKeyFieldName = keyRef.name
                        bridge["mustacheKey"] = keyRef.definingClass.dexToJava()
                        bridge["mustacheKeyField"] = keyRef.name
                        break
                    }
                }
            }
        }
        if (mustacheValType.isNotEmpty() && mustacheKeyType.isNotEmpty()) {
            var mustacheRenderer: Pair<String, String>? = null
            classDefForEach { cls ->
                if (mustacheRenderer != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
                for (m in cls.methods) {
                    if (AccessFlags.STATIC.isSet(m.accessFlags) || m.implementation == null) continue
                    if (m.parameterTypes.size != 2 || !m.returnType.startsWith("L")) continue
                    val insns = m.implementation!!.instructions.toList()
                    val readsKey = insns.any { ins ->
                        ins.opcode == Opcode.SGET_OBJECT &&
                            ((ins as ReferenceInstruction).reference as? FieldReference)?.let { ref ->
                                ref.definingClass == mustacheKeyType && ref.name == mustacheKeyFieldName
                            } == true
                    }
                    if (!readsKey) continue
                    val castsVal = insns.any { ins ->
                        ins.opcode == Opcode.CHECK_CAST &&
                            ((ins as ReferenceInstruction).reference as? TypeReference)?.type == mustacheValType
                    }
                    if (!castsVal) continue
                    val buildsReturnWithCharSeq = insns.any { ins ->
                        ins.opcode == Opcode.INVOKE_DIRECT &&
                            ((ins as ReferenceInstruction).reference as? MethodReference)?.let { ref ->
                                ref.definingClass == m.returnType &&
                                    ref.name == "<init>" &&
                                    ref.parameterTypes.size == 4 &&
                                    ref.parameterTypes[1].toString() == "Ljava/lang/CharSequence;"
                            } == true
                    }
                    if (buildsReturnWithCharSeq) {
                        mustacheRenderer = cls.type to m.hookId()
                        break
                    }
                }
            }
            mustacheRenderer?.let { (rClsType, rMethodId) ->
                val rMut = mutableClassDefBy(rClsType)
                val rm = rMut.methods.first { it.hookId() == rMethodId }
                val insns = rm.implementation!!.instructions.toList()
                // Find the register reading MustacheMetadata.text (first String field read on mustacheValType)
                val textReadIdx = insns.indexOfFirst { ins ->
                    ins.opcode == Opcode.IGET_OBJECT &&
                        ((ins as ReferenceInstruction).reference as? FieldReference)?.let { ref ->
                            ref.definingClass == mustacheValType && ref.type == "Ljava/lang/String;"
                        } == true
                }
                val uwmInitIdx = insns.indexOfFirst { ins ->
                    ins.opcode == Opcode.INVOKE_DIRECT &&
                        ((ins as ReferenceInstruction).reference as? MethodReference)?.let { ref ->
                            ref.definingClass == rm.returnType &&
                                ref.name == "<init>" &&
                                ref.parameterTypes.size == 4 &&
                                ref.parameterTypes[1].toString() == "Ljava/lang/CharSequence;"
                        } == true
                }
                val mcIdx = insns.indexOfFirst { ins ->
                    ins.opcode == Opcode.INVOKE_STATIC &&
                        ((ins as ReferenceInstruction).reference as? MethodReference)?.definingClass ==
                        "Lcom/facebook/mobileconfig/factory/MobileConfigUnsafeContext;"
                }
                if (textReadIdx >= 0 && uwmInitIdx > textReadIdx) {
                    val textReg = (insns[textReadIdx] as TwoRegisterInstruction).registerA
                    val uwmRegs = insns[uwmInitIdx].invokeRegisters()
                    val charSeqArgReg = if (uwmRegs.size >= 3) uwmRegs[2] else textReg
                    // Insert in descending index order so indices stay exact
                    rm.addInstructions(
                        uwmInitIdx,
                        """
                            invoke-static/range {v$charSeqArgReg .. v$charSeqArgReg}, $RECALLED_KEEPER_CLASS->styleMustacheText(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;
                            move-result-object v$charSeqArgReg
                        """.trimIndent(),
                    )
                    if (mcIdx in (textReadIdx + 1) until uwmInitIdx &&
                        insns.getOrNull(mcIdx + 1)?.opcode == Opcode.MOVE_RESULT
                    ) {
                        val flagReg = (insns[mcIdx + 1] as OneRegisterInstruction).registerA
                        if (textReg <= 15 && flagReg <= 15) {
                            rm.addInstructions(
                                mcIdx + 2,
                                """
                                    invoke-static {v$textReg, v$flagReg}, $RECALLED_KEEPER_CLASS->shouldSuppressMustache(Ljava/lang/String;Z)Z
                                    move-result v$flagReg
                                """.trimIndent(),
                            )
                        }
                    }
                    bridge["mustacheHooked"] = "1"
                }
            }
        }

        // Inject Layer 1 hook on every RETURN_OBJECT in MailboxMessageListAdapter marshaller
        val marshallReturns = marshallInsns.indices.filter { marshallInsns[it].opcode == Opcode.RETURN_OBJECT }
        for (retIdx in marshallReturns.sortedDescending()) {
            val retReg = (marshallInsns[retIdx] as OneRegisterInstruction).registerA
            marshallMethod.replaceInstruction(
                retIdx,
                "invoke-static/range {v$retReg .. v$retReg}, $RECALLED_KEEPER_CLASS->onMessageMarshalled(Ljava/lang/Object;)Ljava/lang/Object;",
            )
            marshallMethod.addInstructions(
                retIdx + 1,
                """
                    move-result-object v$retReg
                    check-cast v$retReg, $vsbType
                    return-object v$retReg
                """.trimIndent(),
            )
        }
        if (marshallReturns.isNotEmpty()) hookedLayers++

        // ── Layer 2: ModularSync Delete Delta Applicator (FbnDeleteMessageDeltaApplicator) ──
        var deltaTarget: Pair<String, String>? = null
        classDefForEach { cls ->
            if (deltaTarget != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (AccessFlags.STATIC.isSet(m.accessFlags) || m.implementation == null) continue
                if (m.parameterTypes.size != 2 || m.parameterTypes[1].toString() != "Ljava/lang/String;") continue
                val strs = m.stringConstants()
                if (DELTA_APPLICATOR_ANCHOR in strs && DELTA_SENDER_MISMATCH in strs && DELTA_USER_MISMATCH in strs) {
                    deltaTarget = cls.type to m.hookId()
                    break
                }
            }
        }
        deltaTarget?.let { (clsType, methodId) ->
            val mutCls = mutableClassDefBy(clsType)
            val m = mutCls.methods.first { it.hookId() == methodId }
            val code = m.implementation!!.instructions.toList()
            val payloadField = mutCls.instanceFields.firstOrNull()
            val payloadCls = payloadField?.let { classDefByOrNull(it.type) }
            val syncStateType = m.parameterTypes[0].toString()
            val syncStateCls = classDefByOrNull(syncStateType)

            fun isSubtypeOf(typeDesc: String, ancestorDesc: String): Boolean {
                var cur: String? = typeDesc
                var depth = 0
                while (cur != null && depth++ < 6) {
                    if (cur == ancestorDesc) return true
                    val cd = classDefByOrNull(cur) ?: return false
                    if (ancestorDesc in cd.interfaces) return true
                    cur = cd.superclass
                }
                return false
            }

            val failFactoryRef = code.asSequence()
                .filter { it.opcode == Opcode.INVOKE_STATIC }
                .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                .lastOrNull { ref ->
                    ref.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;", "Ljava/lang/String;") &&
                        isSubtypeOf(ref.returnType, m.returnType)
                }

            if (payloadField != null && payloadCls != null && failFactoryRef != null && m.localRegisterCount() >= 2) {
                bridge["deltaPayloadField"] = payloadField.name
                val replacementField = payloadCls.instanceFields.firstOrNull {
                    it.type.startsWith("L") && it.type != "Ljava/lang/String;"
                }
                if (replacementField != null) bridge["deltaReplacementField"] = replacementField.name
                val threadMapField = code.asSequence()
                    .filter { it.opcode == Opcode.IGET_OBJECT }
                    .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
                    .firstOrNull { it.definingClass == syncStateType && it.type == "Ljava/util/Map;" }
                    ?.name
                    ?: syncStateCls?.instanceFields?.firstOrNull { it.type == "Ljava/util/Map;" }?.name
                if (threadMapField != null) bridge["deltaThreadMapField"] = threadMapField

                // Extract threadId, msgId, senderId fields on Dli & msgMap field on C94r directly from CcT bytecode
                val dliReads = code.asSequence()
                    .filter { it.opcode == Opcode.IGET_OBJECT }
                    .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
                    .filter { it.definingClass == payloadField.type && it.type == "Ljava/lang/String;" }
                    .map { it.name }
                    .toList()
                if (dliReads.size >= 2) {
                    bridge["deltaThreadField"] = dliReads[0]
                    bridge["deltaMsgIdField"] = dliReads[1]
                }
                // Sender field is compared with equals(currentUserId) or ZGV.areEqual
                val equalsIdx = code.indexOfFirst { ins ->
                    ins.opcode == Opcode.INVOKE_VIRTUAL &&
                        ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                            it.definingClass == "Ljava/lang/String;" && it.name == "equals"
                        } == true
                }
                if (equalsIdx > 0) {
                    val senderRead = (0 until equalsIdx).asSequence()
                        .map { code[it] }
                        .filter { it.opcode == Opcode.IGET_OBJECT }
                        .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
                        .lastOrNull { it.definingClass == payloadField.type && it.type == "Ljava/lang/String;" }
                    if (senderRead != null) bridge["deltaSenderField"] = senderRead.name
                }
                val msgMapRead = code.asSequence()
                    .filter { it.opcode == Opcode.IGET_OBJECT }
                    .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
                    .firstOrNull { it.definingClass != syncStateType && it.type == "Ljava/util/Map;" }
                if (msgMapRead != null) bridge["deltaMsgMapField"] = msgMapRead.name

                val p0 = m.parameterRegister(0)
                val p2 = m.parameterRegister(2)
                if (p2 == p0 + 2) {
                    m.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static/range {v$p0 .. v$p2}, $RECALLED_KEEPER_CLASS->shouldBlockModularUnsend(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;)Z
                            move-result v0
                            if-eqz v0, :stock_modular_unsend
                            const-string v0, "$DELTA_APPLICATOR_ANCHOR"
                            const-string v1, "zaxor_recalled_kept"
                            invoke-static {v0, v1}, $failFactoryRef
                            move-result-object v0
                            return-object v0
                        """.trimIndent(),
                        ExternalLabel("stock_modular_unsend", m.getInstruction(0)),
                    )
                    hookedLayers++
                }
            }
        }

        // ── Layer 3: Inbox Last-Message Snippet Restoration (LastMessageSnippetImpl) ──
        classDefByOrNull(LAST_SNIPPET_IMPL)?.let { snippetCls ->
            val mutCls = mutableClassDefBy(snippetCls)
            val target = mutCls.methods.firstOrNull { m ->
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.implementation != null &&
                    m.parameterTypes.map { it.toString() } == listOf(THREAD_SUMMARY_TYPE) &&
                    m.returnType.startsWith("L")
            }
            if (target != null && target.localRegisterCount() >= 2) {
                val p1 = target.parameterRegister(1)
                val code = target.implementation!!.instructions.toList()
                val p1Written = code.any { it.writesRegister(p1) }
                val retType = target.returnType
                val boxCls = classDefByOrNull(retType)
                if (!p1Written && boxCls != null) {
                    bridge["snippetBox"] = retType.dexToJava()
                    bridge["snippetField"] = boxCls.instanceFields
                        .firstOrNull { it.type == "Ljava/lang/CharSequence;" }?.name.orEmpty()
                    val rets = code.indices.filter { code[it].opcode == Opcode.RETURN_OBJECT }
                    for (retIdx in rets.sortedDescending()) {
                        val retReg = (code[retIdx] as OneRegisterInstruction).registerA
                        target.replaceInstruction(retIdx, "move-object/from16 v1, v$retReg")
                        target.addInstructions(
                            retIdx + 1,
                            """
                                move-object/from16 v0, v$p1
                                invoke-static {v0, v1}, $RECALLED_KEEPER_CLASS->onInboxSnippetBuilt(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                                move-result-object v0
                                check-cast v0, $retType
                                return-object v0
                            """.trimIndent(),
                        )
                    }
                    if (rets.isNotEmpty()) hookedLayers++
                }
            }
        }

        // ── Layer 4: Background Notification Capture (NewMessageNotification.<init>) ──
        classDefByOrNull(NEW_MESSAGE_NOTIF)?.let { notifCls ->
            val mutCls = mutableClassDefBy(notifCls)
            val ctor = mutCls.methods.firstOrNull { m ->
                m.name == "<init>" && m.implementation != null && m.parameterTypes.size >= 5
            }
            if (ctor != null) {
                val p0 = ctor.parameterRegister(0)
                val code = ctor.implementation!!.instructions.toList()
                val p0Written = code.any { it.writesRegister(p0) }
                if (!p0Written) {
                    val rets = code.indices.filter { code[it].opcode == Opcode.RETURN_VOID }
                    for (retIdx in rets.sortedDescending()) {
                        ctor.replaceInstruction(
                            retIdx,
                            "invoke-static/range {v$p0 .. v$p0}, $RECALLED_KEEPER_CLASS->onNewMessageNotification(Ljava/lang/Object;)V",
                        )
                        ctor.addInstructions(retIdx + 1, "return-void")
                    }
                    if (rets.isNotEmpty()) hookedLayers++
                }
            }
        }

        // Resolve ThreadSummary's primary threadKey field structurally via <init> ("threadKey" check -> IPUT_OBJECT)
        // so inbox snippet lookup never collides on parent/community/folder ThreadKey fields (#245).
        classDefByOrNull("Lcom/facebook/messaging/model/threads/ThreadSummary;")?.let { summaryCls ->
            var primaryTkField: String? = null
            for (m in summaryCls.methods) {
                if (m.name != "<init>" || m.implementation == null) continue
                val insns = m.implementation!!.instructions.toList()
                for (idx in insns.indices) {
                    val ref = (insns[idx] as? ReferenceInstruction)?.reference
                    if (ref is com.android.tools.smali.dexlib2.iface.reference.StringReference && ref.string == "threadKey") {
                        for (j in (idx + 1) until minOf(insns.size, idx + 6)) {
                            if (insns[j].opcode == Opcode.IPUT_OBJECT) {
                                val fRef = (insns[j] as? ReferenceInstruction)?.reference as? FieldReference
                                if (fRef != null && fRef.definingClass == summaryCls.type &&
                                    fRef.type == "Lcom/facebook/messaging/model/threadkey/ThreadKey;"
                                ) {
                                    primaryTkField = fRef.name
                                    break
                                }
                            }
                        }
                        if (primaryTkField != null) break
                    }
                }
                if (primaryTkField != null) break
            }
            if (primaryTkField != null) {
                bridge["summaryThreadKeyField"] = primaryTkField
            }
        }

        // Bake structurally resolved bridge metadata into MessengerApplication.onCreate
        val spec = bridge.entries
            .filter { it.value.isNotEmpty() }
            .joinToString(";") { "${it.key}=${it.value}" }
        val onCreate = ensureMessengerLifecycleHooked()
        if (onCreate.localRegisterCount() >= 1 && spec.isNotEmpty()) {
            onCreate.addInstructions(
                0,
                """
                    const-string v0, "$spec"
                    invoke-static {v0}, $RECALLED_KEEPER_CLASS->configureBridge(Ljava/lang/String;)V
                """.trimIndent(),
            )
        }

        if (hookedLayers == 0) {
            throw PatchException("Messenger recalledMessageVault: Failed to install any recall interception layer")
        }
    }
}
