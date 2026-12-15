package app.morphe.patches.googlephotos.misc.gms

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.registersUsed
import app.morphe.util.findMutableMethodOf
import app.morphe.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.MethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import java.util.logging.Logger

internal fun BytecodePatchContext.applyGmsCoreBackup() {
    // 0. Bind AccountHandler / AccountStore / Account symbols into PhotosBackupHelper at patch time
    var accountStoreImpl: ClassDef? = null
    classDefForEach { cd ->
        if (accountStoreImpl != null) return@classDefForEach
        if (cd.methods.any { m ->
                m.implementation?.instructions?.any { ins ->
                    ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                        "AccountStore#upgradeAccountCreated"
                } == true
            }
        ) {
            accountStoreImpl = cd
        }
    }
    accountStoreImpl?.let { storeImpl ->
        val storeIfaceType = storeImpl.interfaces.firstOrNull()
        val storeIface = storeIfaceType?.let { classDefByOrNull(it) }

        var accountIfaceType: String? = null
        var storeGetAccountMethod: String? = null
        var accountGetStringMethod: String? = null
        for (m in storeImpl.methods) {
            if (m.parameterTypes.size == 1 && m.parameterTypes[0] == "I" && m.returnType.startsWith("L")) {
                val hasNoSuchAccount = m.implementation?.instructions?.any { ins ->
                    ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string == "No such account: "
                } == true
                if (!hasNoSuchAccount) continue
                val retClass = classDefByOrNull(m.returnType) ?: continue
                val getStrM = retClass.methods.firstOrNull { rm ->
                    rm.parameterTypes.size == 1 &&
                        rm.parameterTypes[0] == "Ljava/lang/String;" &&
                        rm.returnType == "Ljava/lang/String;"
                }
                if (getStrM != null) {
                    accountIfaceType = m.returnType
                    storeGetAccountMethod = m.name
                    accountGetStringMethod = getStrM.name
                    break
                }
            }
        }

        val storeListMethod = storeIface?.methods?.firstOrNull {
            it.parameterTypes.isEmpty() && it.returnType == "Ljava/util/List;"
        }?.name

        val storeIsValidMethod = storeImpl.methods.firstOrNull { m ->
            m.parameterTypes.size == 1 &&
                m.parameterTypes[0] == "I" &&
                m.returnType == "Z" &&
                m.implementation?.instructions?.any { ins ->
                    val mr = (ins as? ReferenceInstruction)?.reference as? MethodReference
                    mr != null && mr.definingClass == "Landroid/util/SparseArray;" && mr.name == "get"
                } == true
        }?.name

        var handlerIfaceType: String? = null
        var handlerGetIdMethod: String? = null
        if (accountIfaceType != null) {
            classDefForEach { cd ->
                if (handlerIfaceType != null) return@classDefForEach
                if (!AccessFlags.INTERFACE.isSet(cd.accessFlags)) return@classDefForEach
                val idMethod = cd.methods.firstOrNull { it.parameterTypes.isEmpty() && it.returnType == "I" }
                val hasBool = cd.methods.any { it.parameterTypes.isEmpty() && it.returnType == "Z" }
                val hasAccount = cd.methods.any { it.parameterTypes.isEmpty() && it.returnType == accountIfaceType }
                if (idMethod != null && hasBool && hasAccount) {
                    handlerIfaceType = cd.type
                    handlerGetIdMethod = idMethod.name
                }
            }
        }

        val toJavaName: (String) -> String = { desc ->
            desc.removePrefix("L").removeSuffix(";").replace('/', '.')
        }
        val helperClass = mutableClassDefBy("Lapp/morphe/extension/shared/patches/backup/PhotosBackupHelper;")
        fun bindBackup(getter: String, value: String?) {
            if (!value.isNullOrEmpty()) {
                val target = helperClass.methods.firstOrNull { it.name == getter }
                    ?: throw PatchException("PhotosBackupHelper missing getter: $getter")
                target.returnEarly(value)
            }
        }
        bindBackup("getBoundAccountHandlerClass", handlerIfaceType?.let(toJavaName))
        bindBackup("getBoundAccountHandlerGetIdMethod", handlerGetIdMethod)
        bindBackup("getBoundAccountStoreClass", storeIfaceType?.let(toJavaName))
        bindBackup("getBoundAccountStoreListMethod", storeListMethod)
        bindBackup("getBoundAccountStoreIsValidMethod", storeIsValidMethod)
        bindBackup("getBoundAccountStoreGetAccountMethod", storeGetAccountMethod)
        bindBackup("getBoundAccountGetStringMethod", accountGetStringMethod)

        Logger.getLogger("GmsCoreBackup").info(
            "Bound PhotosBackupHelper account symbols (handler=$handlerIfaceType#$handlerGetIdMethod, store=$storeIfaceType#list=$storeListMethod,valid=$storeIsValidMethod,get=$storeGetAccountMethod, account=$accountIfaceType#$accountGetStringMethod)",
        )
    }

    // 1. Backup Settings: Sanitize GMS Core backup settings (uyc) on MicroG/non-certified devices
    GmsCoreBackupAccountSyncFingerprint.methodOrNull?.let { syncMethod ->
        val syncClassDef = classDefBy(syncMethod.definingClass)
        val mutableSyncClass = mutableClassDefBy(syncClassDef)
        val mutableSyncMethod = mutableSyncClass.findMutableMethodOf(syncMethod)
        val instructions = syncMethod.implementation?.instructions?.toList()
        if (instructions != null) {
            val emailIgetInst = instructions.mapNotNull { inst ->
                if (inst.opcode == Opcode.IGET_OBJECT &&
                    ((inst as? ReferenceInstruction)?.reference as? FieldReference)?.type == "Ljava/lang/String;"
                ) inst else null
            }.firstOrNull()

            val emailFr = (emailIgetInst as? ReferenceInstruction)?.reference as? FieldReference
            val checkCastType = emailFr?.definingClass
            val gmsSettingsReg = (emailIgetInst as? TwoRegisterInstruction)?.registerB

            val emailIgetIndex = emailIgetInst?.let { instructions.indexOf(it) } ?: -1
            val checkCastIndex = if (emailIgetIndex != -1 && checkCastType != null) {
                (emailIgetIndex downTo 0).firstOrNull {
                    instructions[it].opcode == Opcode.CHECK_CAST &&
                        ((instructions[it] as? ReferenceInstruction)?.reference as? TypeReference)?.type == checkCastType
                }
            } else null

            val contextField = syncClassDef.fields.firstOrNull { it.type == "Landroid/content/Context;" }?.name
            val syncImpl = syncMethod.implementation!!
            val syncParamRegs = syncMethod.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 }
            val thisReg = syncImpl.registerCount - syncParamRegs - 1

            if (checkCastIndex != null && gmsSettingsReg != null && contextField != null && checkCastType != null) {
                // Bind GmsBackupSettings (uyc/vci) constructor fields at patch time
                classDefByOrNull(checkCastType)?.let { settingsClassDef ->
                    val ctor = settingsClassDef.methods.firstOrNull { m ->
                        m.name == "<init>" && m.parameterTypes.toList() == listOf(
                            "Ljava/lang/String;", "Z", "Z", "Z", "Z", "Ljava/util/Set;",
                        )
                    }
                    val ctorImpl = ctor?.implementation
                    if (ctorImpl != null) {
                        val firstParamReg = ctorImpl.registerCount - 6
                        val thisCtorReg = firstParamReg - 1
                        val paramFieldNames = arrayOfNulls<String>(6)
                        for (ins in ctorImpl.instructions) {
                            if ((ins.opcode == Opcode.IPUT_OBJECT || ins.opcode == Opcode.IPUT_BOOLEAN) &&
                                ins is TwoRegisterInstruction && ins is ReferenceInstruction
                            ) {
                                val paramIdx = ins.registerA - firstParamReg
                                if (ins.registerB == thisCtorReg && paramIdx in 0..5) {
                                    paramFieldNames[paramIdx] = (ins.reference as? FieldReference)?.name
                                }
                            }
                        }
                        if (paramFieldNames.all { !it.isNullOrEmpty() }) {
                            val helperClass = mutableClassDefBy("Lapp/morphe/extension/shared/patches/backup/PhotosBackupHelper;")
                            val getters = listOf(
                                "getBoundEmailFieldName",
                                "getBoundEnabledFieldName",
                                "getBoundCellularFieldName",
                                "getBoundRoamingFieldName",
                                "getBoundSelectiveFieldName",
                                "getBoundFoldersFieldName",
                            )
                            getters.forEachIndexed { idx, getter ->
                                val target = helperClass.methods.firstOrNull { it.name == getter }
                                    ?: throw PatchException("PhotosBackupHelper missing getter: $getter")
                                target.returnEarly(paramFieldNames[idx]!!)
                            }
                            Logger.getLogger("GmsCoreBackup").info(
                                "Bound PhotosBackupHelper fields (class=$checkCastType, fields=${paramFieldNames.joinToString(",")})",
                            )
                        }
                    }
                }

                val deadLowCandidates = findDeadLowRegistersAt(syncImpl, checkCastIndex + 1).filter {
                    it != thisReg && it != gmsSettingsReg
                }
                val scratchReg = deadLowCandidates.firstOrNull()
                if (scratchReg != null) {
                    val setupThis = if (thisReg < 16) {
                        "iget-object v$scratchReg, v$thisReg, ${syncMethod.definingClass}->$contextField:Landroid/content/Context;"
                    } else {
                        """
                        move-object/from16 v$scratchReg, v$thisReg
                        iget-object v$scratchReg, v$scratchReg, ${syncMethod.definingClass}->$contextField:Landroid/content/Context;
                        """.trimIndent()
                    }
                    val callAndSave = if (gmsSettingsReg < 16) {
                        """
                        invoke-static {v$gmsSettingsReg, v$scratchReg}, Lapp/morphe/extension/shared/patches/backup/PhotosBackupHelper;->sanitizeGmsBackupSettings(Ljava/lang/Object;Landroid/content/Context;)Ljava/lang/Object;
                        move-result-object v$gmsSettingsReg
                        check-cast v$gmsSettingsReg, $checkCastType
                        """.trimIndent()
                    } else {
                        val settingsArgReg = deadLowCandidates.firstOrNull { it != scratchReg }
                        if (settingsArgReg != null) {
                            """
                            move-object/from16 v$settingsArgReg, v$gmsSettingsReg
                            invoke-static {v$settingsArgReg, v$scratchReg}, Lapp/morphe/extension/shared/patches/backup/PhotosBackupHelper;->sanitizeGmsBackupSettings(Ljava/lang/Object;Landroid/content/Context;)Ljava/lang/Object;
                            move-result-object v$gmsSettingsReg
                            check-cast v$gmsSettingsReg, $checkCastType
                            """.trimIndent()
                        } else null
                    }
                    if (callAndSave != null) {
                        mutableSyncMethod.addInstructions(
                            checkCastIndex + 1,
                            "$setupThis\n$callAndSave",
                        )
                    } else {
                        Logger.getLogger("GmsCoreBackup").warning(
                            "Skipped sanitizeGmsBackupSettings: no dead low registers available (thisReg=$thisReg, gmsSettingsReg=$gmsSettingsReg)",
                        )
                    }
                } else {
                    Logger.getLogger("GmsCoreBackup").warning(
                        "Skipped sanitizeGmsBackupSettings: no dead low scratch register available at index ${checkCastIndex + 1}",
                    )
                }
            }

            // 2. Backup Preferences & State: Dynamically resolve Ludh and Luvh, and sanitize + trace
            val wMethod = syncClassDef.methods.firstOrNull {
                it.parameterTypes.size == 2 && it.parameterTypes[0] == "Ljava/lang/Boolean;"
            }
            val ludhClassName = wMethod?.parameterTypes?.getOrNull(1)
            val uvhMethodRef = wMethod?.implementation?.instructions?.mapNotNull {
                if (it.opcode == Opcode.INVOKE_STATIC) {
                    (it as? ReferenceInstruction)?.reference as? MethodReference
                } else null
            }?.firstOrNull()

            // Hook Entry of Luvh.a(Ludh, Boolean)Luvk
            if (uvhMethodRef != null && ludhClassName != null) {
                val uvhClassDef = classDefBy(uvhMethodRef.definingClass)
                val mutableUvhClass = mutableClassDefBy(uvhClassDef)
                val uvhMethod = uvhClassDef.methods.first { it.name == uvhMethodRef.name && it.parameterTypes == uvhMethodRef.parameterTypes }
                val mutableUvhMethod = mutableUvhClass.findMutableMethodOf(uvhMethod)
                val ludhParamReg = uvhMethod.implementation!!.registerCount - uvhMethod.parameters.size
                val boolParamReg = ludhParamReg + 1
                mutableUvhMethod.addInstructions(
                    0,
                    """
                    invoke-static/range {v$ludhParamReg .. v$boolParamReg}, Lapp/morphe/extension/shared/patches/backup/PhotosBackupHelper;->onLuvhAEntry(Ljava/lang/Object;Ljava/lang/Boolean;)Ljava/lang/Object;
                    move-result-object v$ludhParamReg
                    check-cast v$ludhParamReg, $ludhClassName
                    """.trimIndent(),
                )
            }
        }
    }

    // 3. Backup Settings: Observe & organically guard LaunchedEffect account chooser dialog
    BackupSettingsEntryLaunchedEffectFingerprint.methodOrNull?.let { effectMethod ->
        val effectClass = mutableClassDefBy(effectMethod.definingClass)
        val mutableEffectMethod = effectClass.findMutableMethodOf(effectMethod)
        val instructions = effectMethod.implementation?.instructions?.toList()
        if (instructions != null) {
            val isBackupEnabledIndices = instructions.mapIndexedNotNull { idx, inst ->
                if (inst.opcode == Opcode.INVOKE_INTERFACE &&
                    ((inst as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                        ref.parameterTypes.isEmpty() && ref.returnType == "Z"
                    } == true
                ) idx else null
            }
            for (isBackupEnabledIndex in isBackupEnabledIndices.reversed()) {
                val moveResultRel = instructions.drop(isBackupEnabledIndex + 1).indexOfFirst {
                    it.opcode == Opcode.MOVE_RESULT
                }
                if (moveResultRel != -1) {
                    val moveResultIndex = isBackupEnabledIndex + 1 + moveResultRel
                    val reg = (instructions[moveResultIndex] as OneRegisterInstruction).registerA
                    mutableEffectMethod.addInstructions(
                        moveResultIndex + 1,
                        """
                        invoke-static {v$reg, p0}, Lapp/morphe/extension/shared/patches/backup/PhotosBackupHelper;->onCheckBackupAccountLinked(ZLjava/lang/Object;)Z
                        move-result v$reg
                        """.trimIndent(),
                    )
                }
            }
        }
    }
}

/**
 * Returns low registers (`0..15`) that are provably dead across all normal and exception paths
 * starting at [startIndex] using backward control-flow liveness.
 */
internal fun findDeadLowRegistersAt(impl: MethodImplementation, startIndex: Int): List<Int> {
    val insns = impl.instructions.toList()
    if (startIndex !in insns.indices) return emptyList()

    val n = insns.size
    val insnOffset = IntArray(n)
    val offsetToIdx = HashMap<Int, Int>(n * 2)
    var pc = 0
    for (i in 0 until n) {
        insnOffset[i] = pc
        offsetToIdx[pc] = i
        pc += insns[i].codeUnits
    }

    val normalSuccs = Array(n) { ArrayList<Int>(2) }
    val exceptSuccs = Array(n) { ArrayList<Int>(2) }
    val usesMask = IntArray(n)
    val defsMask = IntArray(n)

    fun bit(r: Int): Int = if (r in 0..15) (1 shl r) else 0

    for (i in 0 until n) {
        val ins = insns[i]
        val op = ins.opcode

        val isPayload = op == Opcode.PACKED_SWITCH_PAYLOAD ||
            op == Opcode.SPARSE_SWITCH_PAYLOAD || op == Opcode.ARRAY_PAYLOAD
        if (!isPayload) {
            val isTerminator = op == Opcode.RETURN_VOID || op == Opcode.RETURN ||
                op == Opcode.RETURN_WIDE || op == Opcode.RETURN_OBJECT ||
                op == Opcode.THROW || op == Opcode.GOTO || op == Opcode.GOTO_16 || op == Opcode.GOTO_32
            if (!isTerminator && i + 1 < n) {
                normalSuccs[i].add(i + 1)
            }
            if (op == Opcode.PACKED_SWITCH || op == Opcode.SPARSE_SWITCH) {
                val payloadIdx = offsetToIdx[insnOffset[i] + (ins as OffsetInstruction).codeOffset]
                val payload = payloadIdx?.let { insns[it] as? SwitchPayload }
                payload?.switchElements?.forEach { elem ->
                    offsetToIdx[insnOffset[i] + elem.offset]?.let { normalSuccs[i].add(it) }
                }
            } else if (ins is OffsetInstruction) {
                offsetToIdx[insnOffset[i] + ins.codeOffset]?.let { normalSuccs[i].add(it) }
            }
            for (tb in impl.tryBlocks) {
                if (insnOffset[i] in tb.startCodeAddress until (tb.startCodeAddress + tb.codeUnitCount)) {
                    for (eh in tb.exceptionHandlers) {
                        // A throwing instruction aborts before writing its destination register,
                        // so catch-handler liveness flows across the pre-instruction state.
                        offsetToIdx[eh.handlerCodeAddress]?.let { exceptSuccs[i].add(it) }
                    }
                }
            }
        }

        when {
            op in NO_READ_DEF_OPCODES && ins is OneRegisterInstruction -> {
                defsMask[i] = bit(ins.registerA)
            }
            op in REG_B_READ_DEF_OPCODES && ins is TwoRegisterInstruction -> {
                defsMask[i] = bit(ins.registerA)
                usesMask[i] = bit(ins.registerB)
            }
            op in REG_BC_READ_DEF_OPCODES && ins is ThreeRegisterInstruction -> {
                defsMask[i] = bit(ins.registerA)
                usesMask[i] = bit(ins.registerB) or bit(ins.registerC)
            }
            else -> {
                var u = 0
                val isWide = op.setsWideRegister() || op.name.contains("WIDE") ||
                    op.name.contains("LONG") || op.name.contains("DOUBLE")
                for (r in ins.registersUsed) {
                    u = u or bit(r)
                    if (isWide) u = u or bit(r + 1)
                }
                usesMask[i] = u
            }
        }
    }

    val liveIn = IntArray(n)
    var changed = true
    while (changed) {
        changed = false
        for (i in n - 1 downTo 0) {
            var normalOut = 0
            for (s in normalSuccs[i]) {
                normalOut = normalOut or liveIn[s]
            }
            var exceptOut = 0
            for (s in exceptSuccs[i]) {
                exceptOut = exceptOut or liveIn[s]
            }
            val inMask = usesMask[i] or exceptOut or (normalOut and defsMask[i].inv())
            if (inMask != liveIn[i]) {
                liveIn[i] = inMask
                changed = true
            }
        }
    }

    val liveAtStart = liveIn[startIndex]
    return (0 until minOf(16, impl.registerCount)).filter { (liveAtStart and (1 shl it)) == 0 }
}

private val NO_READ_DEF_OPCODES = setOf(
    Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_HIGH16,
    Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO, Opcode.CONST_CLASS,
    Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_OBJECT, Opcode.MOVE_EXCEPTION,
    Opcode.NEW_INSTANCE,
    Opcode.SGET, Opcode.SGET_BOOLEAN, Opcode.SGET_BYTE, Opcode.SGET_CHAR,
    Opcode.SGET_SHORT, Opcode.SGET_OBJECT,
)

private val REG_B_READ_DEF_OPCODES = setOf(
    Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16,
    Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16,
    Opcode.NEW_ARRAY,
    Opcode.IGET, Opcode.IGET_BOOLEAN, Opcode.IGET_BYTE, Opcode.IGET_CHAR,
    Opcode.IGET_SHORT, Opcode.IGET_OBJECT,
)

private val REG_BC_READ_DEF_OPCODES = setOf(
    Opcode.AGET, Opcode.AGET_BOOLEAN, Opcode.AGET_BYTE, Opcode.AGET_CHAR,
    Opcode.AGET_SHORT, Opcode.AGET_OBJECT,
)
