package app.morphe.patches.googlephotos.misc.gms

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.registersUsed
import app.morphe.patches.googlephotos.misc.*
import app.morphe.util.findMutableMethodOf
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.MethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.reference.*
import java.util.logging.Logger

private const val BACKUP_HELPER = "Lapp/morphe/extension/shared/patches/backup/PhotosBackupHelper;"

internal fun BytecodePatchContext.applyGmsCoreBackup() {
    val logger = Logger.getLogger("GmsCoreBackup")
    val helperClass = mutableClassDefBy(BACKUP_HELPER)

    // 0. Bind AccountHandler / AccountStore / Account symbols
    var accountStoreImpl: ClassDef? = null
    classDefForEach { cd ->
        if (accountStoreImpl == null && cd.methods.any { it.referencesString("AccountStore#upgradeAccountCreated") }) {
            accountStoreImpl = cd
        }
    }
    accountStoreImpl?.let { storeImpl ->
        val storeIfaceType = storeImpl.interfaces.firstOrNull()
        val storeIface = storeIfaceType?.let(::classDefByOrNull)
        var accountIfaceType: String? = null
        var storeGetAccountMethod: String? = null
        var accountGetStringMethod: String? = null
        for (m in storeImpl.methods) {
            if (m.parameterTypes.toList() == listOf("I") && m.returnType.startsWith("L") && m.referencesString("No such account: ")) {
                val getStr = classDefByOrNull(m.returnType)?.methods?.firstOrNull {
                    it.parameterTypes.toList() == listOf("Ljava/lang/String;") && it.returnType == "Ljava/lang/String;"
                }
                if (getStr != null) {
                    accountIfaceType = m.returnType
                    storeGetAccountMethod = m.name
                    accountGetStringMethod = getStr.name
                    break
                }
            }
        }
        val storeListMethod = storeIface?.methods?.firstOrNull { it.parameterTypes.isEmpty() && it.returnType == "Ljava/util/List;" }?.name
        val storeIsValidMethod = storeImpl.methods.firstOrNull { m ->
            m.parameterTypes.toList() == listOf("I") && m.returnType == "Z" &&
                m.methodRefs().any { it.definingClass == "Landroid/util/SparseArray;" && it.name == "get" }
        }?.name

        var handlerIfaceType: String? = null
        var handlerGetIdMethod: String? = null
        if (accountIfaceType != null) {
            classDefForEach { cd ->
                if (handlerIfaceType != null || !AccessFlags.INTERFACE.isSet(cd.accessFlags)) return@classDefForEach
                val idM = cd.methods.firstOrNull { it.parameterTypes.isEmpty() && it.returnType == "I" }
                if (idM != null && cd.methods.any { it.parameterTypes.isEmpty() && it.returnType == "Z" } &&
                    cd.methods.any { it.parameterTypes.isEmpty() && it.returnType == accountIfaceType }
                ) {
                    handlerIfaceType = cd.type
                    handlerGetIdMethod = idM.name
                }
            }
        }

        helperClass.bindGetters(
            "getBoundAccountHandlerClass" to handlerIfaceType?.let(::descriptorToClassName),
            "getBoundAccountHandlerGetIdMethod" to handlerGetIdMethod,
            "getBoundAccountStoreClass" to storeIfaceType?.let(::descriptorToClassName),
            "getBoundAccountStoreListMethod" to storeListMethod,
            "getBoundAccountStoreIsValidMethod" to storeIsValidMethod,
            "getBoundAccountStoreGetAccountMethod" to storeGetAccountMethod,
            "getBoundAccountGetStringMethod" to accountGetStringMethod,
            strictMissingGetter = true,
        )
        logger.info("Bound PhotosBackupHelper account symbols (handler=$handlerIfaceType#$handlerGetIdMethod, store=$storeIfaceType#list=$storeListMethod,valid=$storeIsValidMethod,get=$storeGetAccountMethod, account=$accountIfaceType#$accountGetStringMethod)")
    }

    // 1. Backup Settings sanitization + GmsBackupSettings field binding
    GmsCoreBackupAccountSyncFingerprint.methodOrNull?.let { syncMethod ->
        val syncClassDef = classDefBy(syncMethod.definingClass)
        val mutableSyncMethod = mutableClassDefBy(syncClassDef).findMutableMethodOf(syncMethod)
        val instructions = syncMethod.implementation?.instructions?.toList()
        if (instructions != null) {
            val emailIgetInst = instructions.firstOrNull {
                it.opcode == Opcode.IGET_OBJECT && it.getReference<FieldReference>()?.type == "Ljava/lang/String;"
            }
            val checkCastType = emailIgetInst?.getReference<FieldReference>()?.definingClass
            val gmsSettingsReg = (emailIgetInst as? TwoRegisterInstruction)?.registerB
            val checkCastIndex = emailIgetInst?.let { instructions.indexOf(it) }?.let { idx ->
                checkCastType?.let { ct ->
                    (idx downTo 0).firstOrNull { instructions[it].opcode == Opcode.CHECK_CAST && instructions[it].getReference<TypeReference>()?.type == ct }
                }
            }
            val contextField = syncClassDef.fields.firstOrNull { it.type == "Landroid/content/Context;" }?.name
            val syncImpl = syncMethod.implementation!!
            val thisReg = syncImpl.registerCount - syncMethod.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 } - 1

            if (checkCastIndex != null && gmsSettingsReg != null && contextField != null && checkCastType != null) {
                extractCtorFieldOrder(checkCastType, 6)?.split(',')?.takeIf { it.size == 6 }?.let { f ->
                    helperClass.bindGetters(
                        "getBoundEmailFieldName" to f[0], "getBoundEnabledFieldName" to f[1], "getBoundCellularFieldName" to f[2],
                        "getBoundRoamingFieldName" to f[3], "getBoundSelectiveFieldName" to f[4], "getBoundFoldersFieldName" to f[5],
                        strictMissingGetter = true,
                    )
                    logger.info("Bound PhotosBackupHelper fields (class=$checkCastType, fields=${f.joinToString(",")})")
                }

                val deadLow = findDeadLowRegistersAt(syncImpl, checkCastIndex + 1).filter { it != thisReg && it != gmsSettingsReg }
                val scratchReg = deadLow.firstOrNull()
                val settingsArgReg = if (gmsSettingsReg < 16) gmsSettingsReg else deadLow.firstOrNull { it != scratchReg }
                if (scratchReg != null && settingsArgReg != null) {
                    val moveThis = if (thisReg < 16) "" else "move-object/from16 v$scratchReg, v$thisReg\n"
                    val srcThis = if (thisReg < 16) thisReg else scratchReg
                    val moveSettings = if (gmsSettingsReg < 16) "" else "move-object/from16 v$settingsArgReg, v$gmsSettingsReg\n"
                    mutableSyncMethod.addInstructions(
                        checkCastIndex + 1,
                        """
                            ${moveThis}iget-object v$scratchReg, v$srcThis, ${syncMethod.definingClass}->$contextField:Landroid/content/Context;
                            ${moveSettings}invoke-static {v$settingsArgReg, v$scratchReg}, $BACKUP_HELPER->sanitizeGmsBackupSettings(Ljava/lang/Object;Landroid/content/Context;)Ljava/lang/Object;
                            move-result-object v$gmsSettingsReg
                            check-cast v$gmsSettingsReg, $checkCastType
                        """.trimIndent(),
                    )
                } else {
                    logger.warning("Skipped sanitizeGmsBackupSettings: insufficient dead low registers at index ${checkCastIndex + 1}")
                }
            }

            // 2. Hook Luvh.a(Ludh, Boolean)Luvk entry
            val wMethod = syncClassDef.methods.firstOrNull { it.parameterTypes.size == 2 && it.parameterTypes[0] == "Ljava/lang/Boolean;" }
            val ludhClassName = wMethod?.parameterTypes?.getOrNull(1)
            val uvhRef = wMethod?.methodRefs()?.firstOrNull { ref ->
                wMethod.implementation?.instructions?.any { it.opcode == Opcode.INVOKE_STATIC && it.getReference<MethodReference>() == ref } == true
            }
            if (uvhRef != null && ludhClassName != null) {
                val uvhClass = mutableClassDefBy(uvhRef.definingClass)
                val uvhMethod = uvhClass.methods.first { it.name == uvhRef.name && it.parameterTypes == uvhRef.parameterTypes }
                val ludhReg = uvhMethod.implementation!!.registerCount - uvhMethod.parameters.size
                uvhMethod.addInstructions(
                    0,
                    """
                        invoke-static/range {v$ludhReg .. v${ludhReg + 1}}, $BACKUP_HELPER->onLuvhAEntry(Ljava/lang/Object;Ljava/lang/Boolean;)Ljava/lang/Object;
                        move-result-object v$ludhReg
                        check-cast v$ludhReg, $ludhClassName
                    """.trimIndent(),
                )
            }
        }
    }

    // 3. Observe & guard LaunchedEffect account chooser dialog
    BackupSettingsEntryLaunchedEffectFingerprint.methodOrNull?.let { effectMethod ->
        val mutableEffect = mutableClassDefBy(effectMethod.definingClass).findMutableMethodOf(effectMethod)
        val instructions = effectMethod.implementation?.instructions?.toList() ?: return@let
        val indices = instructions.indices.filter { idx ->
            instructions[idx].opcode == Opcode.INVOKE_INTERFACE &&
                instructions[idx].getReference<MethodReference>()?.let { it.parameterTypes.isEmpty() && it.returnType == "Z" } == true
        }
        for (idx in indices.reversed()) {
            val moveRel = instructions.drop(idx + 1).indexOfFirst { it.opcode == Opcode.MOVE_RESULT }
            if (moveRel != -1) {
                val reg = (instructions[idx + 1 + moveRel] as OneRegisterInstruction).registerA
                mutableEffect.addInstructions(idx + 2 + moveRel, "invoke-static {v$reg, p0}, $BACKUP_HELPER->onCheckBackupAccountLinked(ZLjava/lang/Object;)Z\nmove-result v$reg")
            }
        }
    }
}

/** Returns low registers (`0..15`) provably dead across all normal and exception paths starting at [startIndex]. */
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
    fun bit(reg: Int): Int = if (reg in 0..30) 1 shl reg else 0

    val normalSuccs = Array(n) { ArrayList<Int>(2) }
    val exceptSuccs = Array(n) { ArrayList<Int>(2) }
    val defsMask = IntArray(n)
    val usesMask = IntArray(n)

    for (i in 0 until n) {
        val ins = insns[i]
        val op = ins.opcode
        if (op != Opcode.PACKED_SWITCH_PAYLOAD && op != Opcode.SPARSE_SWITCH_PAYLOAD && op != Opcode.ARRAY_PAYLOAD) {
            if (op !in TERMINAL_OPCODES && i + 1 < n) normalSuccs[i].add(i + 1)
            if (op == Opcode.PACKED_SWITCH || op == Opcode.SPARSE_SWITCH) {
                val payload = offsetToIdx[insnOffset[i] + (ins as OffsetInstruction).codeOffset]?.let { insns[it] as? SwitchPayload }
                payload?.switchElements?.forEach { elem -> offsetToIdx[insnOffset[i] + elem.offset]?.let(normalSuccs[i]::add) }
            } else if (ins is OffsetInstruction) {
                offsetToIdx[insnOffset[i] + ins.codeOffset]?.let(normalSuccs[i]::add)
            }
            for (tb in impl.tryBlocks) {
                if (insnOffset[i] in tb.startCodeAddress until (tb.startCodeAddress + tb.codeUnitCount)) {
                    for (eh in tb.exceptionHandlers) offsetToIdx[eh.handlerCodeAddress]?.let(exceptSuccs[i]::add)
                }
            }
        }
        when {
            op in NO_READ_DEF_OPCODES && ins is OneRegisterInstruction -> defsMask[i] = bit(ins.registerA)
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
                val isWide = op.setsWideRegister() || "WIDE" in op.name || "LONG" in op.name || "DOUBLE" in op.name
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
            for (s in normalSuccs[i]) normalOut = normalOut or liveIn[s]
            var exceptOut = 0
            for (s in exceptSuccs[i]) exceptOut = exceptOut or liveIn[s]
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

private val TERMINAL_OPCODES = setOf(Opcode.RETURN_VOID, Opcode.RETURN, Opcode.RETURN_WIDE, Opcode.RETURN_OBJECT, Opcode.THROW, Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)
private val NO_READ_DEF_OPCODES = setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_HIGH16, Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO, Opcode.CONST_CLASS, Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_OBJECT, Opcode.MOVE_EXCEPTION, Opcode.NEW_INSTANCE, Opcode.SGET, Opcode.SGET_BOOLEAN, Opcode.SGET_BYTE, Opcode.SGET_CHAR, Opcode.SGET_SHORT, Opcode.SGET_OBJECT)
private val REG_B_READ_DEF_OPCODES = setOf(Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16, Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16, Opcode.NEW_ARRAY, Opcode.IGET, Opcode.IGET_BOOLEAN, Opcode.IGET_BYTE, Opcode.IGET_CHAR, Opcode.IGET_SHORT, Opcode.IGET_OBJECT)
private val REG_BC_READ_DEF_OPCODES = setOf(Opcode.AGET, Opcode.AGET_BOOLEAN, Opcode.AGET_BYTE, Opcode.AGET_CHAR, Opcode.AGET_SHORT, Opcode.AGET_OBJECT)
