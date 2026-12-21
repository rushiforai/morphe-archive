package me.toidicakhia.patches.gnav.integrity

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.TryBlock
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import me.toidicakhia.patches.gnav.*
import me.toidicakhia.patches.gnav.extractInvokeRegisters
import me.toidicakhia.patches.gnav.referencesDescriptorSubstring
import me.toidicakhia.patches.gnav.referencesString
import me.toidicakhia.patches.shared.Constants.GNAV_PACKAGE_NAME

/**
 * Dynamically resolved DEX descriptors needed to route Xiaomi watch communication through Direct BLE/SPP
 * when a saved pairing profile exists in the direct pairing store, falling back to Mi Fitness XMS otherwise.
 */
internal data class XiaomiDirectBleSymbols(val directTransportType: String, val directBleConfigType: String,
    val velaConfigType: String, val pairingStoreType: String, val lookupProfileMethodName: String,
    val activeLookupMethodName: String, val pairingProfileType: String, val pairingProfileAddressFieldName: String,
    val settingsStateType: String, val settingsDeviceAddressFieldName: String, val settingsDeviceIdFieldName: String)

internal fun BytecodePatchContext.resolveXiaomiDirectBleSymbols(): XiaomiDirectBleSymbols =
    resolveXiaomiDirectBleSymbolsFromClasses(directTransportClass = XiaomiDirectTransportFingerprint.classDef,
        directBleConfigClass = XiaomiDirectBleConfigFingerprint.classDef,
        velaConfigClass = XiaomiVelaConfigFingerprint.classDef,
        pairingStoreClass = XiaomiDirectPairingStoreFingerprint.classDef,
        pairingProfileClass = XiaomiPairingProfileFingerprint.classDef,
        settingsStateClass = DeviceSettingsStateFingerprint.classDef)

internal fun resolveXiaomiDirectBleSymbolsFromClasses(directTransportClass: ClassDef, directBleConfigClass: ClassDef,
    velaConfigClass: ClassDef, pairingStoreClass: ClassDef,
    pairingProfileClass: ClassDef, settingsStateClass: ClassDef): XiaomiDirectBleSymbols {
    val velaConfigType = resolveSingleStringInitType(velaConfigClass, "XiaomiVelaConfig")
    val directBleConfigType = resolveSingleStringInitType(directBleConfigClass, "XiaomiDirectBleConfig")

    val directTransportType = directTransportClass.type
    directTransportClass.methods.singleOrNull { m ->
        m.name == "<init>" &&
            m.returnType == "V" &&
            m.parameterTypes.size == 2 &&
            m.parameterTypes[0].toString() == "Landroid/content/Context;" &&
            m.parameterTypes[1].toString() == directBleConfigType
    } ?: throw PatchException(
        "Missing (Landroid/content/Context;$directBleConfigType)V constructor on $directTransportType",
    )

    val pairingProfileType = pairingProfileClass.type
    val pairingProfileAddressFieldName = resolvePairingProfileAddressField(pairingProfileClass)
    val (lookupProfileMethodName, activeLookupMethodName) =
        resolvePairingStoreLookupMethods(pairingStoreClass, pairingProfileType)
    val (settingsDeviceAddressFieldName, settingsDeviceIdFieldName) = resolveSettingsFields(settingsStateClass)

    return XiaomiDirectBleSymbols(directTransportType = directTransportType, directBleConfigType = directBleConfigType,
        velaConfigType = velaConfigType, pairingStoreType = pairingStoreClass.type,
        lookupProfileMethodName = lookupProfileMethodName, activeLookupMethodName = activeLookupMethodName,
        pairingProfileType = pairingProfileType, pairingProfileAddressFieldName = pairingProfileAddressFieldName,
        settingsStateType = settingsStateClass.type, settingsDeviceAddressFieldName = settingsDeviceAddressFieldName,
        settingsDeviceIdFieldName = settingsDeviceIdFieldName)
}

private fun resolveSingleStringInitType(classDef: ClassDef, label: String): String {
    classDef.methods.singleOrNull { m ->
        m.name == "<init>" &&
            m.returnType == "V" &&
            m.parameterTypes.size == 1 &&
            m.parameterTypes[0].toString() == "Ljava/lang/String;"
    } ?: throw PatchException("Missing (Ljava/lang/String;)V constructor on $label (${classDef.type})")
    return classDef.type
}

private fun resolvePairingProfileAddressField(pairingProfileClass: ClassDef): String {
    val profileType = pairingProfileClass.type
    val ctor = pairingProfileClass.methods.singleOrNull { m ->
        m.name == "<init>" && m.referencesString("XIAOMI_BLE_ADDRESS_INVALID")
    } ?: throw PatchException("Missing validating constructor on $profileType")
    val insns = ctor.implementation?.instructions?.toList()
        ?: throw PatchException("Missing implementation in $profileType-><init>")

    val toUpperIdx = insns.indexOfFirst { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref != null &&
            ref.definingClass == "Ljava/lang/String;" &&
            ref.name == "toUpperCase" &&
            ref.parameterTypes.size == 1 &&
            ref.parameterTypes[0].toString() == "Ljava/util/Locale;" &&
            ref.returnType == "Ljava/lang/String;"
    }
    if (toUpperIdx < 0) {
        throw PatchException("Missing String.toUpperCase(Locale) in $profileType-><init>")
    }

    val moveResultIdx = toUpperIdx + 1
    if (moveResultIdx > insns.lastIndex || insns[moveResultIdx].opcode != Opcode.MOVE_RESULT_OBJECT) {
        throw PatchException("Expected MOVE_RESULT_OBJECT after String.toUpperCase in $profileType-><init>")
    }
    val upperReg = (insns[moveResultIdx] as OneRegisterInstruction).registerA

    val addrField = ((moveResultIdx + 1)..minOf(moveResultIdx + 4, insns.lastIndex))
        .asSequence()
        .filter { idx -> insns[idx].opcode == Opcode.IPUT_OBJECT }
        .mapNotNull { idx ->
            val insn = insns[idx] as? TwoRegisterInstruction
            val ref = (insns[idx] as? ReferenceInstruction)?.reference as? FieldReference
            if (insn != null &&
                ref != null &&
                insn.registerA == upperReg &&
                ref.definingClass == profileType &&
                ref.type == "Ljava/lang/String;"
            ) {
                ref.name
            } else {
                null
            }
        }
        .firstOrNull()
        ?: throw PatchException("Missing normalized MAC address IPUT_OBJECT after toUpperCase in $profileType-><init>")

    return addrField
}

private fun resolvePairingStoreLookupMethods(pairingStoreClass: ClassDef,
    pairingProfileType: String): Pair<String, String> {
    val storeType = pairingStoreClass.type
    pairingStoreClass.methods.singleOrNull { m ->
        m.name == "<init>" &&
            m.returnType == "V" &&
            m.parameterTypes.size == 1 &&
            m.parameterTypes[0].toString() == "Landroid/content/Context;"
    } ?: throw PatchException("Missing (Landroid/content/Context;)V constructor on $storeType")

    val activeSetMethod = pairingStoreClass.methods.singleOrNull { m ->
        m.returnType == "Ljava/util/Set;" && m.parameterTypes.isEmpty() && m.referencesString("active_addresses")
    } ?: throw PatchException("Missing active_addresses Set getter on $storeType")

    val activeSetDescriptor = "$storeType->${activeSetMethod.name}()Ljava/util/Set;"
    val activeLookupMethod = pairingStoreClass.methods.singleOrNull { m ->
        m.returnType == pairingProfileType &&
            m.parameterTypes.size == 1 &&
            m.parameterTypes[0].toString() == "Ljava/lang/String;" &&
            m.referencesDescriptorSubstring(activeSetDescriptor)
    } ?: throw PatchException("Missing active pairing profile lookup ($pairingProfileType) on $storeType")

    // In v2.8+, "addresses" may live in a helper Set getter instead of being inlined into the lookup method.
    val savedSetMethod = pairingStoreClass.methods.singleOrNull { m ->
        m.returnType == "Ljava/util/Set;" && m.parameterTypes.isEmpty() && m.referencesString("addresses")
    }
    val savedSetDescriptor = savedSetMethod?.let { "$storeType->${it.name}()Ljava/util/Set;" }

    // Saved pairing profiles live under "addresses", whereas activeLookupMethod only reads
    // "active_addresses", which log import and connection-error handlers clear.
    val savedLookupMethod = pairingStoreClass.methods.singleOrNull { m ->
        m.returnType == pairingProfileType &&
            m.parameterTypes.size == 1 &&
            m.parameterTypes[0].toString() == "Ljava/lang/String;" &&
            !m.referencesDescriptorSubstring(activeSetDescriptor) &&
            (
                m.referencesString("addresses") ||
                    (savedSetDescriptor != null && m.referencesDescriptorSubstring(savedSetDescriptor))
                )
    } ?: throw PatchException("Missing saved pairing profile lookup ($pairingProfileType) on $storeType")

    return savedLookupMethod.name to activeLookupMethod.name
}

private fun resolveSettingsFields(settingsStateClass: ClassDef): Pair<String, String> {
    val settingsType = settingsStateClass.type
    val toStringMethod = settingsStateClass.methods.singleOrNull { m ->
        m.name == "toString" && m.parameterTypes.isEmpty() && m.returnType == "Ljava/lang/String;"
    } ?: throw PatchException("Missing toString() in $settingsType")
    val insns = toStringMethod.implementation?.instructions?.toList()
        ?: throw PatchException("Missing implementation in $settingsType->toString")

    val addrField = findStringFieldAfterLabel(insns, settingsType, ", nearbyWatchDeviceAddress=")
    val idField = findStringFieldAfterLabel(insns, settingsType, ", xiaomiWatchDeviceId=")
    if (addrField == idField) {
        throw PatchException("Resolved identical field '$addrField' for device address and device ID in $settingsType")
    }
    return addrField to idField
}

private fun findStringFieldAfterLabel(insns: List<Instruction>, settingsType: String, label: String): String {
    val labelIdx = insns.indexOfFirst { insn ->
        (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
            ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == label
    }
    if (labelIdx < 0) {
        throw PatchException("Missing '$label' string in $settingsType->toString")
    }
    return ((labelIdx + 1)..minOf(labelIdx + 12, insns.lastIndex))
        .asSequence()
        .filter { idx -> insns[idx].opcode == Opcode.IGET_OBJECT }
        .mapNotNull { idx -> (insns[idx] as? ReferenceInstruction)?.reference as? FieldReference }
        .firstOrNull { fr -> fr.definingClass == settingsType && fr.type == "Ljava/lang/String;" }
        ?.name
        ?: throw PatchException("Missing String field read after '$label' in $settingsType->toString")
}

private data class FallbackTransportMatch(val index: Int, val fallbackTransportType: String, val destReg: Int,
    val scratchReg: Int, val ctxReg: Int)

/**
 * Rewrites direct-transport pairing store lookups inside the direct transport class to use the saved
 * `"addresses"` lookup while leaving RPK-install UI guards on the active lookup intact.
 */
internal fun patchXiaomiDirectTransportPairStoreLookups(methods: Collection<MutableMethod>,
    symbols: XiaomiDirectBleSymbols): Int {
    if (symbols.lookupProfileMethodName == symbols.activeLookupMethodName) {
        throw PatchException(
            "Saved and active pairing lookup methods collided on '${symbols.lookupProfileMethodName}' in ${symbols.pairingStoreType}",
        )
    }

    val newRef = ImmutableMethodReference(symbols.pairingStoreType, symbols.lookupProfileMethodName,
        listOf("Ljava/lang/String;"), symbols.pairingProfileType)
    var rewritten = 0

    for (method in methods) {
        val insns = method.implementation?.instructions?.toList() ?: continue
        val matches = insns.indices.filter { idx ->
            val insn = insns[idx]
            if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) {
                return@filter false
            }
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@filter false
            ref.definingClass == symbols.pairingStoreType &&
                ref.name == symbols.activeLookupMethodName &&
                ref.parameterTypes.size == 1 &&
                ref.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                ref.returnType == symbols.pairingProfileType
        }
        for (idx in matches) {
            val replacement = when (val insn = insns[idx]) {
                is FiveRegisterInstruction -> BuilderInstruction35c(insn.opcode, insn.registerCount, insn.registerC,
                    insn.registerD, insn.registerE, insn.registerF, insn.registerG, newRef)
                is RegisterRangeInstruction -> BuilderInstruction3rc(insn.opcode, insn.startRegister,
                    insn.registerCount, newRef)
                else -> throw PatchException(
                    "Unsupported invoke instruction ${insn.opcode} in ${method.definingClass}->${method.name} at $idx",
                )
            }
            method.replaceInstruction(idx, replacement)
            rewritten++
        }
    }

    return rewritten
}

/**
 * Rewrites the Xiaomi transport factory branch so it checks the direct pairing store first:
 * if a saved pairing profile exists, constructs Direct BLE/SPP transport, otherwise falls back
 * to the original Mi Fitness XMS transport.
 */
internal fun patchXiaomiDirectBleTransport(method: MutableMethod, symbols: XiaomiDirectBleSymbols): Boolean {
    val impl = method.implementation
        ?: throw PatchException("Missing implementation in ${method.definingClass}->${method.name}")
    if (!AccessFlags.STATIC.isSet(method.accessFlags) ||
        method.parameterTypes.size != 1 ||
        method.parameterTypes[0].toString() != "Landroid/content/Context;"
    ) {
        throw PatchException(
            "Unexpected signature on Xiaomi transport factory ${method.definingClass}->${method.name}",
        )
    }

    val localRegLimit = minOf(16, impl.registerCount - 1)
    if (localRegLimit < 5) {
        throw PatchException(
            "Expected at least 5 local 4-bit registers in ${method.definingClass}->${method.name}, found limit $localRegLimit (total=${impl.registerCount})",
        )
    }

    val insns = impl.instructions
    val deviceIdGetIdx = insns.indices.filter { idx ->
        if (insns[idx].opcode != Opcode.IGET_OBJECT) {
            false
        } else {
            val fr = (insns[idx] as? ReferenceInstruction)?.reference as? FieldReference
            fr != null &&
                fr.definingClass == symbols.settingsStateType &&
                fr.name == symbols.settingsDeviceIdFieldName &&
                fr.type == "Ljava/lang/String;"
        }
    }.singleOrNull() ?: throw PatchException(
        "Expected single ${symbols.settingsStateType}->${symbols.settingsDeviceIdFieldName} read in ${method.definingClass}->${method.name}",
    )

    val deviceIdInsn = insns[deviceIdGetIdx] as TwoRegisterInstruction
    val deviceIdReg = deviceIdInsn.registerA
    val settingsReg = deviceIdInsn.registerB

    val fallbackMatch = findFallbackTransportMatch(insns, symbols, deviceIdReg, deviceIdGetIdx)
        ?: throw PatchException(
            "Failed to locate ${symbols.velaConfigType} Xiaomi XMS construction branch in ${method.definingClass}->${method.name}",
        )

    if (fallbackMatch.fallbackTransportType == symbols.directTransportType) {
        throw PatchException(
            "Xiaomi transport factory ${method.definingClass}->${method.name} already constructs ${symbols.directTransportType}",
        )
    }

    val fallbackIdx = fallbackMatch.index
    val brokerStrIdx = insns.indexOfFirst { insn ->
        (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
            ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == "broker:"
    }
    if (brokerStrIdx <= fallbackIdx + 4) {
        throw PatchException(
            "Expected 'broker:' string load after Xiaomi XMS construction in ${method.definingClass}->${method.name}",
        )
    }

    val touchedBeforeBroker = collectTouchedRegisters(insns, brokerStrIdx)
    val reservedRegs = setOf(fallbackMatch.ctxReg, settingsReg, deviceIdReg,
        fallbackMatch.destReg, fallbackMatch.scratchReg)
    // Choose a local register untouched on every path up to "broker:" so ART verification remains
    // consistent across all switch arms and no later read can observe an uninitialized register.
    val addrReg = (0 until localRegLimit).firstOrNull { reg ->
        reg !in touchedBeforeBroker && reg !in reservedRegs
    } ?: throw PatchException(
        "No free local register (< $localRegLimit) available for Xiaomi BLE address in ${method.definingClass}->${method.name}",
    )

    val allUsedRegs = listOf(fallbackMatch.ctxReg, settingsReg, deviceIdReg, fallbackMatch.destReg,
        fallbackMatch.scratchReg, addrReg)
    if (allUsedRegs.any { it !in 0 until localRegLimit }) {
        throw PatchException(
            "Registers must be in 0 until $localRegLimit in ${method.definingClass}->${method.name}, found $allUsedRegs",
        )
    }
    if (setOf(fallbackMatch.ctxReg, deviceIdReg, fallbackMatch.destReg, fallbackMatch.scratchReg, addrReg).size != 5
    ) {
        throw PatchException(
            "Expected distinct registers for ctx/deviceId/dest/scratch/addr in ${method.definingClass}->${method.name}, found $allUsedRegs",
        )
    }

    val ctxReg = fallbackMatch.ctxReg
    val destReg = fallbackMatch.destReg
    val scratchReg = fallbackMatch.scratchReg
    val xmsType = fallbackMatch.fallbackTransportType
    val storeType = symbols.pairingStoreType
    val profileType = symbols.pairingProfileType
    val directConfigType = symbols.directBleConfigType
    val directTransportType = symbols.directTransportType
    val velaConfigType = symbols.velaConfigType

    // Patch the switch target in-place first (fallbackIdx > deviceIdGetIdx) so packed-switch-payload retains its
    // MethodLocation target on fallbackIdx and deviceIdGetIdx stays unshifted for the subsequent insertion.
    method.replaceInstruction(fallbackIdx, "new-instance v$destReg, $storeType")
    method.replaceInstruction(fallbackIdx + 1,
        "invoke-direct {v$destReg, v$ctxReg}, $storeType-><init>(Landroid/content/Context;)V")
    method.replaceInstruction(
        fallbackIdx + 2,
        "invoke-virtual {v$destReg, v$addrReg}, $storeType->${symbols.lookupProfileMethodName}(Ljava/lang/String;)$profileType",
    )
    method.replaceInstruction(fallbackIdx + 3, "move-result-object v$destReg")
    method.addInstructionsWithLabels(
        fallbackIdx + 4,
        """
            if-eqz v$destReg, :fallback_xms
            iget-object v$destReg, v$destReg, $profileType->${symbols.pairingProfileAddressFieldName}:Ljava/lang/String;
            new-instance v$scratchReg, $directConfigType
            invoke-direct {v$scratchReg, v$destReg}, $directConfigType-><init>(Ljava/lang/String;)V
            new-instance v$destReg, $directTransportType
            invoke-direct {v$destReg, v$ctxReg, v$scratchReg}, $directTransportType-><init>(Landroid/content/Context;$directConfigType)V
            goto :done

            :fallback_xms
            new-instance v$destReg, $xmsType
            new-instance v$scratchReg, $velaConfigType
            invoke-direct {v$scratchReg, v$deviceIdReg}, $velaConfigType-><init>(Ljava/lang/String;)V
            invoke-direct {v$destReg, v$ctxReg, v$scratchReg}, $xmsType-><init>(Landroid/content/Context;$velaConfigType)V

            :done
            nop
        """.trimIndent(),
    )
    method.addInstruction(
        deviceIdGetIdx,
        "iget-object v$addrReg, v$settingsReg, ${symbols.settingsStateType}->${symbols.settingsDeviceAddressFieldName}:Ljava/lang/String;",
    )
    return true
}

private fun findFallbackTransportMatch(insns: List<Instruction>, symbols: XiaomiDirectBleSymbols,
    deviceIdReg: Int, deviceIdGetIdx: Int): FallbackTransportMatch? {
    val candidates = ArrayList<FallbackTransportMatch>()
    for (idx in (deviceIdGetIdx + 1)..(insns.size - 5)) {
        val xmsNew = insns[idx]
        val cfgNew = insns[idx + 1]
        val cfgInit = insns[idx + 2]
        val xmsInit = insns[idx + 3]
        val tailBranch = insns[idx + 4]

        if (xmsNew.opcode != Opcode.NEW_INSTANCE || cfgNew.opcode != Opcode.NEW_INSTANCE) continue
        if (tailBranch.opcode != Opcode.GOTO &&
            tailBranch.opcode != Opcode.GOTO_16 &&
            tailBranch.opcode != Opcode.GOTO_32
        ) {
            continue
        }

        val xmsType = ((xmsNew as? ReferenceInstruction)?.reference as? TypeReference)?.type ?: continue
        val cfgType = ((cfgNew as? ReferenceInstruction)?.reference as? TypeReference)?.type ?: continue
        if (cfgType != symbols.velaConfigType) continue

        val destReg = (xmsNew as OneRegisterInstruction).registerA
        val scratchReg = (cfgNew as OneRegisterInstruction).registerA

        if (cfgInit.opcode != Opcode.INVOKE_DIRECT && cfgInit.opcode != Opcode.INVOKE_DIRECT_RANGE) continue
        val cfgInitRef = (cfgInit as? ReferenceInstruction)?.reference as? MethodReference ?: continue
        if (cfgInitRef.definingClass != cfgType ||
            cfgInitRef.name != "<init>" ||
            cfgInitRef.returnType != "V" ||
            cfgInitRef.parameterTypes.size != 1 ||
            cfgInitRef.parameterTypes[0].toString() != "Ljava/lang/String;"
        ) {
            continue
        }
        val cfgArgs = extractInvokeRegisters(cfgInit) ?: continue
        if (cfgArgs != listOf(scratchReg, deviceIdReg)) continue

        if (xmsInit.opcode != Opcode.INVOKE_DIRECT && xmsInit.opcode != Opcode.INVOKE_DIRECT_RANGE) continue
        val xmsInitRef = (xmsInit as? ReferenceInstruction)?.reference as? MethodReference ?: continue
        if (xmsInitRef.definingClass != xmsType ||
            xmsInitRef.name != "<init>" ||
            xmsInitRef.returnType != "V" ||
            xmsInitRef.parameterTypes.size != 2 ||
            xmsInitRef.parameterTypes[0].toString() != "Landroid/content/Context;" ||
            xmsInitRef.parameterTypes[1].toString() != cfgType
        ) {
            continue
        }
        val xmsArgs = extractInvokeRegisters(xmsInit) ?: continue
        if (xmsArgs.size != 3 || xmsArgs[0] != destReg || xmsArgs[2] != scratchReg) continue

        candidates.add(
            FallbackTransportMatch(
                index = idx,
                fallbackTransportType = xmsType,
                destReg = destReg,
                scratchReg = scratchReg,
                ctxReg = xmsArgs[1],
            ),
        )
    }
    return candidates.singleOrNull()
}

private fun collectTouchedRegisters(insns: List<Instruction>, endInclusive: Int): Set<Int> {
    val touched = HashSet<Int>()
    for (idx in 0..endInclusive) {
        val insn = insns[idx]
        val opcodeName = insn.opcode.name
        val isWide = insn.opcode.setsWideRegister() ||
            opcodeName.contains("wide", ignoreCase = true) ||
            opcodeName.contains("long", ignoreCase = true) ||
            opcodeName.contains("double", ignoreCase = true)

        fun record(reg: Int) {
            touched.add(reg)
            if (isWide) touched.add(reg + 1)
        }

        when (insn) {
            is OneRegisterInstruction -> record(insn.registerA)
            is TwoRegisterInstruction -> {
                record(insn.registerA)
                record(insn.registerB)
            }
            is ThreeRegisterInstruction -> {
                record(insn.registerA)
                record(insn.registerB)
                record(insn.registerC)
            }
            is FiveRegisterInstruction -> {
                val regs = extractInvokeRegisters(insn).orEmpty()
                regs.forEach { touched.add(it) }
            }
            is RegisterRangeInstruction -> {
                val regs = extractInvokeRegisters(insn).orEmpty()
                regs.forEach { touched.add(it) }
            }
        }
    }
    return touched
}

internal data class XiaomiDirectLifecycleSymbols(val transportInterfaceType: String, val directScopeFieldRef: String,
    val coroutineLaunchMethodRef: String, val directCoroutineType: String, val directCoroutineInitRef: String,
    val directConnectCaseByte: Int, val directDisconnectMethodName: String, val clearProofMethodName: String,
    val stateFlowFieldRef: String, val stateFlowSetMethodRef: String, val unavailableStateFieldRef: String,
    val sessionCollectorType: String, val launchWatchCoroutineType: String,
    val launchWatchCoroutineInitRef: String, val launchWatchCoroutineCaseByte: Int)

internal fun BytecodePatchContext.resolveXiaomiDirectLifecycleSymbols(
    symbols: XiaomiDirectBleSymbols,
): XiaomiDirectLifecycleSymbols {
    val directClass = classDefBy(symbols.directTransportType)
    val transportInterfaceType = directClass.interfaces.singleOrNull()
        ?: throw PatchException(
            "Expected single transport interface on ${symbols.directTransportType}, found ${directClass.interfaces}",
        )

    val directInit = directClass.methods.singleOrNull { m ->
        m.name == "<init>" && m.parameterTypes.size == 2
    } ?: throw PatchException("Missing 2-arg <init> on ${symbols.directTransportType}")
    val initInsns = directInit.implementation?.instructions?.toList()
        ?: throw PatchException("Missing implementation on ${symbols.directTransportType}-><init>")

    // Locate the coroutine launcher `launch(scope, null, null, block, 3)` called inside directTransport.<init>.
    val launchMatch = initInsns.indices.firstNotNullOfOrNull { idx ->
        val insn = initInsns[idx]
        if (insn.opcode != Opcode.INVOKE_STATIC && insn.opcode != Opcode.INVOKE_STATIC_RANGE) {
            return@firstNotNullOfOrNull null
        }
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@firstNotNullOfOrNull null
        if (ref.parameterTypes.size == 5 && ref.parameterTypes[4].toString() == "I") {
            Triple(idx, insn, ref)
        } else {
            null
        }
    } ?: throw PatchException("Missing 5-arg coroutine launch call in ${symbols.directTransportType}-><init>")
    val (launchInsnIdx, launchInsn, launchRef) = launchMatch
    val coroutineLaunchMethodRef = formatMethodRef(launchRef)
    val coroutineScopeParamType = launchRef.parameterTypes[0].toString()

    val launchScopeReg = extractInvokeRegisters(launchInsn)?.firstOrNull()
        ?: throw PatchException("Unable to read scope register for $coroutineLaunchMethodRef")
    val directScopeField = ((launchInsnIdx - 1) downTo 0)
        .asSequence()
        .filter { initInsns[it].opcode == Opcode.IPUT_OBJECT }
        .mapNotNull { idx ->
            val insn = initInsns[idx]
            val two = insn as? TwoRegisterInstruction ?: return@mapNotNull null
            val fr = (insn as? ReferenceInstruction)?.reference as? FieldReference ?: return@mapNotNull null
            if (fr.definingClass != symbols.directTransportType || two.registerA != launchScopeReg) {
                return@mapNotNull null
            }
            val matchesScopeType = fr.type == coroutineScopeParamType ||
                classDefByOrNull(fr.type)?.interfaces?.contains(coroutineScopeParamType) == true
            if (matchesScopeType) fr else null
        }
        .firstOrNull()
        ?: throw PatchException(
            "Missing CoroutineScope ($coroutineScopeParamType) field write in ${symbols.directTransportType}-><init>",
        )
    val directScopeFieldRef = "${directScopeField.definingClass}->${directScopeField.name}:${directScopeField.type}"

    // Locate the unique direct-connect coroutine `<init>(directTransportType, Cont, B)V` across non-<init> 1-arg methods.
    val directCoroutineMatches = buildList {
        for (method in directClass.methods) {
            if (method.name == "<init>" || method.parameterTypes.size != 1) continue
            val insns = method.implementation?.instructions?.toList() ?: continue
            for (idx in insns.indices) {
                val insn = insns[idx]
                if (insn.opcode != Opcode.INVOKE_DIRECT && insn.opcode != Opcode.INVOKE_DIRECT_RANGE) continue
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (ref.name == "<init>" &&
                    ref.returnType == "V" &&
                    ref.parameterTypes.size == 3 &&
                    ref.parameterTypes[0].toString() == symbols.directTransportType &&
                    ref.parameterTypes[2].toString() == "B"
                ) {
                    val regs = extractInvokeRegisters(insn) ?: continue
                    if (regs.size != 4) continue
                    val caseReg = regs[3]
                    val caseVal = findPrecedingIntConst(insns, idx, caseReg) ?: continue
                    add(Triple(ref.definingClass, formatMethodRef(ref), caseVal))
                }
            }
        }
    }
    val (directCoroutineType, directCoroutineInitRef, directConnectCaseByte) = directCoroutineMatches.singleOrNull()
        ?: throw PatchException(
            "Expected unique direct connect coroutine in ${symbols.directTransportType}, found $directCoroutineMatches",
        )

    // Locate the session collector constructed inside the direct-connect coroutine.
    val directCoroutineClass = classDefBy(directCoroutineType)
    val sessionCollectorType = directCoroutineClass.methods
        .asSequence()
        .flatMap { m -> m.implementation?.instructions?.asSequence() ?: emptySequence() }
        .filter { it.opcode == Opcode.INVOKE_DIRECT || it.opcode == Opcode.INVOKE_DIRECT_RANGE }
        .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        .firstOrNull { ref ->
            ref.name == "<init>" &&
                ref.returnType == "V" &&
                ref.parameterTypes.size == 1 &&
                ref.parameterTypes[0].toString() == symbols.directTransportType
        }
        ?.definingClass
        ?: throw PatchException("Failed to resolve session collector constructed in $directCoroutineType")

    // Locate disconnect: 1-param Object-returning method on directTransportType that clears
    // proof via a 0-arg void method on directTransportType, calls session disconnect, and updates StateFlow.
    val disconnectMatch = directClass.methods.singleOrNull { m ->
        m.name != "<init>" &&
            m.parameterTypes.size == 1 &&
            m.returnType == "Ljava/lang/Object;" &&
            m.referencesString("call to 'resume' before 'invoke' with coroutine") &&
            !m.referencesString("XIAOMI_DIRECT_NOT_CONNECTED") &&
            !m.referencesString("XIAOMI_COMMS_OWNER_REQUIRED") &&
            !m.referencesString("XIAOMI_DIRECT_LAUNCH_FAILED") &&
            !m.referencesString("XIAOMI_WATCH_PACKAGE_MISSING") &&
            m.implementation?.instructions?.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                ref != null &&
                    ref.definingClass == symbols.directTransportType &&
                    ref.parameterTypes.isEmpty() &&
                    ref.returnType == "V"
            } == true
    } ?: throw PatchException("Failed to resolve disconnect method on ${symbols.directTransportType}")

    val discInsns = disconnectMatch.implementation?.instructions?.toList()
        ?: throw PatchException("Missing implementation on ${symbols.directTransportType}->${disconnectMatch.name}")
    val clearProofMethodName = discInsns
        .asSequence()
        .filter { it.opcode == Opcode.INVOKE_VIRTUAL || it.opcode == Opcode.INVOKE_VIRTUAL_RANGE }
        .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        .firstOrNull { ref ->
            ref.definingClass == symbols.directTransportType && ref.parameterTypes.isEmpty() && ref.returnType == "V"
        }
        ?.name
        ?: throw PatchException("Missing clear-proof helper call in ${symbols.directTransportType}->${disconnectMatch.name}")

    val stateFlowSetInsnIdx = discInsns.indexOfLast { insn ->
        if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) {
            return@indexOfLast false
        }
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@indexOfLast false
        ref.parameterTypes.size == 2 &&
            ref.parameterTypes[0].toString() == "Ljava/lang/Object;" &&
            ref.parameterTypes[1].toString() == "Ljava/lang/Object;" &&
            ref.returnType == "Z"
    }
    if (stateFlowSetInsnIdx < 0) {
        throw PatchException("Missing StateFlow update call in ${symbols.directTransportType}->${disconnectMatch.name}")
    }
    val stateFlowSetRef = (discInsns[stateFlowSetInsnIdx] as ReferenceInstruction).reference as MethodReference
    val stateFlowSetMethodRef = formatMethodRef(stateFlowSetRef)

    val stateFlowField = ((stateFlowSetInsnIdx - 1) downTo 0)
        .asSequence()
        .filter { discInsns[it].opcode == Opcode.IGET_OBJECT }
        .mapNotNull { (discInsns[it] as? ReferenceInstruction)?.reference as? FieldReference }
        .firstOrNull { fr -> fr.definingClass == symbols.directTransportType && fr.type == stateFlowSetRef.definingClass }
        ?: throw PatchException("Missing StateFlow field read in ${symbols.directTransportType}->${disconnectMatch.name}")
    val stateFlowFieldRef = "${stateFlowField.definingClass}->${stateFlowField.name}:${stateFlowField.type}"

    val unavailableStateField = ((stateFlowSetInsnIdx - 1) downTo 0)
        .asSequence()
        .filter { discInsns[it].opcode == Opcode.SGET_OBJECT }
        .mapNotNull { (discInsns[it] as? ReferenceInstruction)?.reference as? FieldReference }
        .firstOrNull()
        ?: throw PatchException("Missing unavailable state singleton read in ${symbols.directTransportType}->${disconnectMatch.name}")
    val unavailableStateFieldRef =
        "${unavailableStateField.definingClass}->${unavailableStateField.name}:${unavailableStateField.type}"

    // Locate `launchWearApp` method name on `directTransportType` (and therefore on `transportInterfaceType`).
    val launchWearMethod = directClass.methods.singleOrNull { m ->
        m.parameterTypes.size == 1 && m.referencesString("XIAOMI_DIRECT_LAUNCH_FAILED")
    } ?: throw PatchException("Missing launchWearApp method on ${symbols.directTransportType}")
    val launchWearMethodName = launchWearMethod.name

    // Locate the MainActivity coroutine wrapper and its switch case byte that invokes `launchWearApp`.
    val (launchWatchType, launchWatchInitRef, launchWatchCase) = resolveMainActivityLaunchCoroutine(
        transportInterfaceType, launchWearMethodName)

    return XiaomiDirectLifecycleSymbols(transportInterfaceType = transportInterfaceType,
        directScopeFieldRef = directScopeFieldRef, coroutineLaunchMethodRef = coroutineLaunchMethodRef,
        directCoroutineType = directCoroutineType, directCoroutineInitRef = directCoroutineInitRef,
        directConnectCaseByte = directConnectCaseByte, directDisconnectMethodName = disconnectMatch.name,
        clearProofMethodName = clearProofMethodName, stateFlowFieldRef = stateFlowFieldRef,
        stateFlowSetMethodRef = stateFlowSetMethodRef, unavailableStateFieldRef = unavailableStateFieldRef,
        sessionCollectorType = sessionCollectorType, launchWatchCoroutineType = launchWatchType,
        launchWatchCoroutineInitRef = launchWatchInitRef, launchWatchCoroutineCaseByte = launchWatchCase)
}

private data class SwitchSite(val switchAddr: Int, val payloadTargetAddr: Int, val readsByteField: Boolean)

private fun BytecodePatchContext.resolveMainActivityLaunchCoroutine(transportInterfaceType: String,
    launchWearMethodName: String): Triple<String, String, Int> {
    val matches = mutableListOf<Triple<String, String, Int>>()

    classDefForEach { cls ->
        matchMainActivityLaunchCoroutine(cls, transportInterfaceType, launchWearMethodName)?.let {
            matches.add(it)
        }
    }

    return matches.singleOrNull()
        ?: throw PatchException(
            "Expected unique MainActivity launchWearApp coroutine calling $transportInterfaceType->$launchWearMethodName, found $matches",
        )
}

internal fun matchMainActivityLaunchCoroutine(cls: ClassDef,
    transportInterfaceType: String, launchWearMethodName: String): Triple<String, String, Int>? {
    val mainActivityType = GNAV_MAIN_ACTIVITY_DESCRIPTOR
    if (cls.instanceFields.none { it.type == mainActivityType }) return null
    val ctor = cls.methods.firstOrNull { m ->
        m.name == "<init>" &&
            m.returnType == "V" &&
            m.parameterTypes.size == 3 &&
            m.parameterTypes[0].toString() == mainActivityType &&
            m.parameterTypes[2].toString() == "B"
    } ?: return null
    val invokeSuspend = cls.methods.firstOrNull { m ->
        m.parameterTypes.size == 1 &&
            m.parameterTypes[0].toString() == "Ljava/lang/Object;" &&
            m.returnType == "Ljava/lang/Object;"
    } ?: return null
    val insns = invokeSuspend.implementation?.instructions?.toList() ?: return null

    val callOffsets = mutableListOf<Int>()
    val switches = mutableListOf<SwitchSite>()
    val payloadByAddr = HashMap<Int, SwitchPayload>()
    var addr = 0
    for (idx in insns.indices) {
        val insn = insns[idx]
        when {
            insn.opcode == Opcode.PACKED_SWITCH || insn.opcode == Opcode.SPARSE_SWITCH -> {
                val switchReg = (insn as OneRegisterInstruction).registerA
                val readsByteField = isLoadedFromByteField(insns, idx, switchReg)
                switches.add(
                    SwitchSite(
                        switchAddr = addr,
                        payloadTargetAddr = addr + (insn as OffsetInstruction).codeOffset,
                        readsByteField = readsByteField,
                    ),
                )
            }
            insn is SwitchPayload -> {
                payloadByAddr[addr] = insn
            }
            insn.opcode == Opcode.INVOKE_INTERFACE || insn.opcode == Opcode.INVOKE_INTERFACE_RANGE -> {
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                if (ref != null &&
                    ref.definingClass == transportInterfaceType &&
                    ref.name == launchWearMethodName &&
                    ref.parameterTypes.size == 1 &&
                    ref.returnType == "Ljava/lang/Object;"
                ) {
                    callOffsets.add(addr)
                }
            }
        }
        addr += insn.codeUnits
    }
    if (callOffsets.size != 1 || switches.isEmpty()) return null
    val callAddr = callOffsets[0]

    val coveringMatches = switches.mapNotNull { site ->
        val payload = payloadByAddr[site.payloadTargetAddr] ?: return@mapNotNull null
        val caseElement = payload.switchElements
            .filter { site.switchAddr + it.offset <= callAddr }
            .maxByOrNull { site.switchAddr + it.offset }
            ?: return@mapNotNull null
        Triple(site.readsByteField, site.switchAddr + caseElement.offset, caseElement.key)
    }
    if (coveringMatches.isEmpty()) return null

    val preferred = coveringMatches.filter { it.first }.ifEmpty { coveringMatches }
    val chosenCase = preferred.maxByOrNull { it.second }?.third ?: return null

    return Triple(cls.type, "${cls.type}-><init>(${ctor.parameterTypes.joinToString("")})V", chosenCase)
}

private fun isLoadedFromByteField(insns: List<Instruction>, switchIdx: Int, switchReg: Int): Boolean {
    for (idx in (switchIdx - 1) downTo maxOf(0, switchIdx - 6)) {
        val insn = insns[idx]
        if (insn.opcode.setsRegister() && insn is OneRegisterInstruction && insn.registerA == switchReg) {
            return insn.opcode == Opcode.IGET_BYTE
        }
    }
    return false
}

internal fun formatMethodRef(ref: MethodReference): String =
    "${ref.definingClass}->${ref.name}(${ref.parameterTypes.joinToString("")})${ref.returnType}"

private fun findPrecedingIntConst(insns: List<Instruction>, beforeIndex: Int, targetReg: Int): Int? {
    for (idx in (beforeIndex - 1) downTo maxOf(0, beforeIndex - 8)) {
        val insn = insns[idx]
        if (insn is OneRegisterInstruction && insn is NarrowLiteralInstruction && insn.registerA == targetReg) {
            return insn.narrowLiteral
        }
    }
    return null
}

/**
 * Rewrites the Direct BLE/SPP watch launch URI from `"/pages/index"` to
 * `"com.gnavigation.mobile"` (matching the stock Mi Fitness XMS `launchWearApp` URI) so Xiaomi VelaOS
 * watches actually open `Gnavi` on `20/4 launchApp`.
 */
internal fun patchXiaomiDirectWatchPageUri(configMethods: Collection<MutableMethod>): Boolean {
    val ctor = configMethods
        .singleOrNull { m ->
            m.name == "<init>" && m.parameterTypes.size == 1 && m.parameterTypes[0].toString() == "Ljava/lang/String;"
        }
        ?: throw PatchException("Missing 1-arg <init>(String) on direct BLE config class")
    return patchXiaomiDirectWatchPageUri(ctor)
}

internal fun patchXiaomiDirectWatchPageUri(ctor: MutableMethod): Boolean {
    val insns = ctor.implementation?.instructions?.toList()
        ?: throw PatchException("Missing implementation in ${ctor.definingClass}->${ctor.name}")
    val pageIdx = insns.indices.singleOrNull { idx ->
        (insns[idx].opcode == Opcode.CONST_STRING || insns[idx].opcode == Opcode.CONST_STRING_JUMBO) &&
            ((insns[idx] as? ReferenceInstruction)?.reference as? StringReference)?.string == "/pages/index"
    } ?: throw PatchException("Expected single '/pages/index' string load in ${ctor.definingClass}-><init>")

    val pageReg = (insns[pageIdx] as OneRegisterInstruction).registerA
    ctor.replaceInstruction(pageIdx, "const-string v$pageReg, \"${GNAV_PACKAGE_NAME}\"")
    return true
}

/**
 * Updates the watch-app status helper so that when Direct BLE/SPP is connected and no
 * explicit watch-app absence check has failed, it reports `"WATCH_APP_INSTALLED"` (matching stock Mi Fitness
 * XMS) instead of `"WATCH_APP_UNVERIFIED"`. Still reports `"WATCH_APP_MISSING"` when verified absent.
 */
internal fun patchXiaomiDirectWatchAppStatus(method: MutableMethod): Boolean {
    val insns = method.implementation?.instructions?.toList()
        ?: throw PatchException("Missing implementation in ${method.definingClass}->${method.name}")
    val missingStrIdx = insns.indices.singleOrNull { idx ->
        (insns[idx].opcode == Opcode.CONST_STRING || insns[idx].opcode == Opcode.CONST_STRING_JUMBO) &&
            ((insns[idx] as? ReferenceInstruction)?.reference as? StringReference)?.string == "WATCH_APP_MISSING"
    } ?: throw PatchException("Expected single 'WATCH_APP_MISSING' string in ${method.definingClass}->${method.name}")

    if (missingStrIdx + 2 >= insns.size || insns[missingStrIdx + 1].opcode != Opcode.RETURN_OBJECT) {
        throw PatchException("Unexpected instruction layout after 'WATCH_APP_MISSING' in ${method.definingClass}->${method.name}")
    }
    val fallbackStartIdx = missingStrIdx + 2
    val fallbackInsn = insns[fallbackStartIdx]
    val fallbackString = if (fallbackInsn.opcode == Opcode.CONST_STRING || fallbackInsn.opcode == Opcode.CONST_STRING_JUMBO) {
        ((fallbackInsn as? ReferenceInstruction)?.reference as? StringReference)?.string
    } else {
        null
    }
    if (fallbackString != "WATCH_APP_UNVERIFIED") {
        throw PatchException(
            "Expected 'WATCH_APP_UNVERIFIED' string at index $fallbackStartIdx after 'WATCH_APP_MISSING' in ${method.definingClass}->${method.name}, found ${fallbackString ?: fallbackInsn.opcode}",
        )
    }
    val reg = (insns[missingStrIdx] as OneRegisterInstruction).registerA
    method.replaceInstruction(fallbackStartIdx, "const-string v$reg, \"WATCH_APP_INSTALLED\"")
    method.addInstruction(fallbackStartIdx + 1, "return-object v$reg")
    return true
}

/**
 * Injects an asynchronous `20/4 launchApp` call right before `"Test connection"` sends `HELLO`
 * when using Direct BLE/SPP, so tapping `"Test connection"` opens `Gnavi` on the watch screen.
 */
internal fun patchXiaomiDirectLaunchOnTestConnection(method: MutableMethod,
    symbols: XiaomiDirectBleSymbols, lifecycle: XiaomiDirectLifecycleSymbols): Boolean {
    val impl = method.implementation
        ?: throw PatchException("Missing implementation in ${method.definingClass}->${method.name}")
    val insns = impl.instructions.toList()

    val getTransportRef = insns
        .asSequence()
        .filter { it.opcode == Opcode.INVOKE_VIRTUAL || it.opcode == Opcode.INVOKE_VIRTUAL_RANGE }
        .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        .firstOrNull { ref ->
            ref.definingClass == GNAV_MAIN_ACTIVITY_DESCRIPTOR &&
                ref.parameterTypes.isEmpty() &&
                ref.returnType == lifecycle.transportInterfaceType
        }
        ?: throw PatchException(
            "Missing MainActivity transport getter returning ${lifecycle.transportInterfaceType} in ${method.definingClass}->${method.name}",
        )

    val callHelloIdx = insns.indices.lastOrNull { idx ->
        if (insns[idx].opcode != Opcode.INVOKE_STATIC && insns[idx].opcode != Opcode.INVOKE_STATIC_RANGE) {
            return@lastOrNull false
        }
        val ref = (insns[idx] as? ReferenceInstruction)?.reference as? MethodReference ?: return@lastOrNull false
        ref.definingClass == method.definingClass &&
            ref.parameterTypes.size == 3 &&
            ref.parameterTypes[0].toString() == GNAV_MAIN_ACTIVITY_DESCRIPTOR &&
            ref.parameterTypes[1].toString() == "Z" &&
            ref.returnType == "Ljava/lang/Object;"
    } ?: throw PatchException("Missing HELLO dispatch call in ${method.definingClass}->${method.name}")

    val helloRegs = extractInvokeRegisters(insns[callHelloIdx])
        ?.takeIf { it.size == 3 }
        ?: throw PatchException("Unable to inspect HELLO call registers in ${method.definingClass}->${method.name}")
    val mainActivityReg = helloRegs[0]
    if (mainActivityReg !in 0 until 16) {
        throw PatchException(
            "Expected MainActivity register < 16 before HELLO in ${method.definingClass}->${method.name}, found v$mainActivityReg",
        )
    }
    val contReg = helloRegs[2]

    if (callHelloIdx + 2 >= insns.size ||
        insns[callHelloIdx + 1].opcode != Opcode.MOVE_RESULT_OBJECT ||
        insns[callHelloIdx + 2].opcode != Opcode.IF_NE
    ) {
        throw PatchException(
            "Expected MOVE_RESULT_OBJECT + IF_NE after HELLO call in ${method.definingClass}->${method.name}",
        )
    }
    val moveResultReg = (insns[callHelloIdx + 1] as OneRegisterInstruction).registerA
    val ifNeInsn = insns[callHelloIdx + 2] as TwoRegisterInstruction
    val suspendedReg = when (moveResultReg) {
        ifNeInsn.registerA -> ifNeInsn.registerB
        ifNeInsn.registerB -> ifNeInsn.registerA
        else -> throw PatchException(
            "Expected IF_NE after HELLO call to compare MOVE_RESULT_OBJECT register v$moveResultReg in ${method.definingClass}->${method.name}",
        )
    }

    // Find 4 scratch registers (< 16) distinct from live regs across the entire post-HELLO tail
    // (including `mainActivityReg`, `helloRegs[1]`, `contReg`, the coroutine suspended sentinel, and any
    // state tag written at `callHelloIdx - 1`).
    val stateConstReg = if (callHelloIdx > 0) {
        (insns[callHelloIdx - 1] as? TwoRegisterInstruction)?.registerA ?: -1
    } else {
        -1
    }
    val liveness = computeLiveness(insns, impl.tryBlocks)
    val liveRegs = liveness.liveIn[callHelloIdx] +
        setOf(mainActivityReg, helloRegs[1], contReg, stateConstReg, suspendedReg)
    val localLimit = minOf(16, impl.registerCount - method.parameterTypes.size)
    val freeRegs = (0 until localLimit).filter { it !in liveRegs }
    if (freeRegs.size < 4) {
        throw PatchException(
            "Expected at least 4 free local registers before HELLO in ${method.definingClass}->${method.name}, found $freeRegs",
        )
    }
    val rTransport = freeRegs[0]
    val rFlag = freeRegs[1]
    val rCoroutine = freeRegs[2]
    val rConst = freeRegs[3]

    method.addInstructionsWithLabels(
        callHelloIdx,
        """
            invoke-virtual {v$mainActivityReg}, ${formatMethodRef(getTransportRef)}
            move-result-object v$rTransport
            instance-of v$rFlag, v$rTransport, ${symbols.directTransportType}
            if-eqz v$rFlag, :skip_direct_watch_launch
            check-cast v$rTransport, ${symbols.directTransportType}
            iget-object v$rTransport, v$rTransport, ${lifecycle.directScopeFieldRef}
            new-instance v$rCoroutine, ${lifecycle.launchWatchCoroutineType}
            const/4 v$rFlag, 0x0
            const/16 v$rConst, ${lifecycle.launchWatchCoroutineCaseByte}
            invoke-direct {v$rCoroutine, v$mainActivityReg, v$rFlag, v$rConst}, ${lifecycle.launchWatchCoroutineInitRef}
            const/4 v$rConst, 0x3
            invoke-static {v$rTransport, v$rFlag, v$rFlag, v$rCoroutine, v$rConst}, ${lifecycle.coroutineLaunchMethodRef}
            :skip_direct_watch_launch
            nop
        """.trimIndent(),
    )
    return true
}

/**
 * Keeps Direct SPP connected alongside unmodified Mi Fitness:
 * 1. In intentional disconnect, marks state unavailable BEFORE closing the transport so intentional
 *    disconnects never trigger auto-reclaim.
 * 2. In the unexpected transport-close collector while state was `Connected` (e.g. Mi Fitness's 2s/4s/8s backoff
 *    probes), triggers one immediate reconnect on the direct transport's scope. Once Mi Fitness steps
 *    into its 60s/300s backoff, GNav holds RFCOMM channel 5 cleanly; if the watch is out of range, the single
 *    reconnect fails with state != Connected and stops automatically.
 */
internal fun patchXiaomiDirectSppAutoReclaim(directMethods: Collection<MutableMethod>,
    collectorMethods: Collection<MutableMethod>, lifecycle: XiaomiDirectLifecycleSymbols): Boolean {
    val disconnectMethod = directMethods.singleOrNull { m ->
        m.name == lifecycle.directDisconnectMethodName && m.parameterTypes.size == 1
    } ?: throw PatchException(
        "Missing disconnect method ${lifecycle.directDisconnectMethodName} on direct transport class",
    )

    val collectorMethod = collectorMethods.singleOrNull { m ->
        m.parameterTypes.size == 2 &&
            m.parameterTypes[0].toString() == "Ljava/lang/Object;" &&
            m.returnType == "Ljava/lang/Object;"
    } ?: throw PatchException("Missing emit(Object, Continuation) method on ${lifecycle.sessionCollectorType}")

    return patchXiaomiDirectSppAutoReclaim(disconnectMethod, collectorMethod, lifecycle)
}

internal fun patchXiaomiDirectSppAutoReclaim(disconnectMethod: MutableMethod,
    collectorMethod: MutableMethod, lifecycle: XiaomiDirectLifecycleSymbols): Boolean {
    // 1. Intentional disconnect: set StateFlow to unavailable BEFORE calling session disconnect.
    val discImpl = disconnectMethod.implementation
        ?: throw PatchException("Missing implementation in ${disconnectMethod.definingClass}->${disconnectMethod.name}")
    val discInsns = discImpl.instructions.toList()
    val clearIdx = discInsns.indices.singleOrNull { idx ->
        if (discInsns[idx].opcode != Opcode.INVOKE_VIRTUAL && discInsns[idx].opcode != Opcode.INVOKE_VIRTUAL_RANGE) {
            return@singleOrNull false
        }
        val ref = (discInsns[idx] as? ReferenceInstruction)?.reference as? MethodReference ?: return@singleOrNull false
        ref.definingClass == disconnectMethod.definingClass &&
            ref.name == lifecycle.clearProofMethodName &&
            ref.parameterTypes.isEmpty() && ref.returnType == "V"
    } ?: throw PatchException(
        "Missing ${lifecycle.clearProofMethodName}() call in ${disconnectMethod.definingClass}->${disconnectMethod.name}",
    )
    val stateSetIdx = discInsns.indices.lastOrNull { idx ->
        (discInsns[idx].opcode == Opcode.INVOKE_VIRTUAL || discInsns[idx].opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
            ((discInsns[idx] as? ReferenceInstruction)?.reference as? MethodReference)
                ?.let { formatMethodRef(it) == lifecycle.stateFlowSetMethodRef } == true
    } ?: throw PatchException(
        "Missing ${lifecycle.stateFlowSetMethodRef} call in ${disconnectMethod.definingClass}->${disconnectMethod.name}",
    )
    if (stateSetIdx <= clearIdx) {
        throw PatchException(
            "Expected ${lifecycle.stateFlowSetMethodRef} after ${lifecycle.clearProofMethodName}() in ${disconnectMethod.definingClass}->${disconnectMethod.name}",
        )
    }

    val clearArgs = extractInvokeRegisters(discInsns[clearIdx])
        ?.takeIf { it.size == 1 }
        ?: throw PatchException(
            "Unable to inspect ${lifecycle.clearProofMethodName}() receiver register in ${disconnectMethod.definingClass}->${disconnectMethod.name}",
        )
    val thisReg = clearArgs[0]

    val stateSetArgs = extractInvokeRegisters(discInsns[stateSetIdx])
        ?.takeIf { it.size == 3 }
        ?: throw PatchException(
            "Unable to inspect ${lifecycle.stateFlowSetMethodRef} registers in ${disconnectMethod.definingClass}->${disconnectMethod.name}",
        )
    val nullReg = stateSetArgs[1]

    val nullWrittenBetween = ((clearIdx + 1) until stateSetIdx).any { idx ->
        val insn = discInsns[idx]
        if (!insn.opcode.setsRegister()) return@any false
        val destReg = (insn as? OneRegisterInstruction)?.registerA ?: return@any false
        destReg == nullReg || (insn.opcode.setsWideRegister() && destReg + 1 == nullReg)
    }
    if (nullWrittenBetween) {
        throw PatchException(
            "Expected null register v$nullReg to remain unmodified between clearProof and stateFlowSet in ${disconnectMethod.definingClass}->${disconnectMethod.name}",
        )
    }

    if (clearIdx + 1 >= discInsns.size || discInsns[clearIdx + 1].opcode != Opcode.IGET_OBJECT) {
        throw PatchException(
            "Expected IGET_OBJECT after clearProof in ${disconnectMethod.definingClass}->${disconnectMethod.name}",
        )
    }
    val nextAfterClear = discInsns[clearIdx + 1] as TwoRegisterInstruction
    if (nextAfterClear.registerB != thisReg) {
        throw PatchException(
            "Expected IGET_OBJECT on receiver v$thisReg after clearProof in ${disconnectMethod.definingClass}->${disconnectMethod.name}, found v${nextAfterClear.registerB}",
        )
    }
    val nextOverwriteReg = nextAfterClear.registerA

    // State tag register is dead after the coroutine switch (`if-ne` before `clearIdx`).
    val switchReg = ((clearIdx - 1) downTo 0)
        .asSequence()
        .filter { discInsns[it].opcode == Opcode.IF_NE }
        .mapNotNull { (discInsns[it] as? TwoRegisterInstruction)?.registerA }
        .firstOrNull()
        ?: throw PatchException("Missing coroutine state branch before clearProof in ${disconnectMethod.definingClass}->${disconnectMethod.name}")
    val discRegLimit = minOf(16, discImpl.registerCount)
    if (setOf(thisReg, nullReg, nextOverwriteReg, switchReg).size != 4 ||
        listOf(thisReg, nullReg, nextOverwriteReg, switchReg).any { it !in 0 until discRegLimit }
    ) {
        throw PatchException(
            "Invalid disconnect scratch registers ($thisReg, $nullReg, $nextOverwriteReg, $switchReg) in ${disconnectMethod.definingClass}->${disconnectMethod.name}",
        )
    }
    val discLiveness = computeLiveness(discInsns, discImpl.tryBlocks)
    if (switchReg in discLiveness.liveOut[clearIdx]) {
        throw PatchException(
            "Disconnect scratch register switchReg=v$switchReg is still live after clearProof in ${disconnectMethod.definingClass}->${disconnectMethod.name}",
        )
    }
    disconnectMethod.addInstructions(
        clearIdx + 1,
        """
            iget-object v$switchReg, v$thisReg, ${lifecycle.stateFlowFieldRef}
            sget-object v$nextOverwriteReg, ${lifecycle.unavailableStateFieldRef}
            invoke-virtual {v$switchReg, v$nullReg, v$nextOverwriteReg}, ${lifecycle.stateFlowSetMethodRef}
        """.trimIndent(),
    )

    // 2. Unexpected transport close collector: save direct transport into a free local, then launch reconnect coroutine.
    val colImpl = collectorMethod.implementation
        ?: throw PatchException("Missing implementation in ${collectorMethod.definingClass}->${collectorMethod.name}")
    val colInsns = colImpl.instructions.toList()
    val getDirectIdx = colInsns.indices.singleOrNull { idx ->
        colInsns[idx].opcode == Opcode.IGET_OBJECT &&
            ((colInsns[idx] as? ReferenceInstruction)?.reference as? FieldReference)?.let { fr ->
                fr.definingClass == collectorMethod.definingClass && fr.type == disconnectMethod.definingClass
            } == true
    } ?: throw PatchException(
        "Expected single ${disconnectMethod.definingClass} field read in ${collectorMethod.definingClass}->${collectorMethod.name}",
    )
    val colStateSetIdx = colInsns.indices.singleOrNull { idx ->
        (colInsns[idx].opcode == Opcode.INVOKE_VIRTUAL || colInsns[idx].opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
            ((colInsns[idx] as? ReferenceInstruction)?.reference as? MethodReference)
                ?.let { formatMethodRef(it) == lifecycle.stateFlowSetMethodRef } == true
    } ?: throw PatchException(
        "Expected single ${lifecycle.stateFlowSetMethodRef} call in ${collectorMethod.definingClass}->${collectorMethod.name}",
    )
    if (colStateSetIdx <= getDirectIdx) {
        throw PatchException(
            "Expected ${lifecycle.stateFlowSetMethodRef} after direct transport field read in ${collectorMethod.definingClass}->${collectorMethod.name}",
        )
    }
    val directReg = (colInsns[getDirectIdx] as TwoRegisterInstruction).registerA
    val setArgs = extractInvokeRegisters(colInsns[colStateSetIdx])
        ?.takeIf { it.size == 3 }
        ?: throw PatchException("Unable to inspect StateFlow call registers in ${collectorMethod.definingClass}->${collectorMethod.name}")
    val flowReg = setArgs[0]
    val colNullReg = setArgs[1]
    val stateReg = setArgs[2]
    val colRegLimit = minOf(16, colImpl.registerCount)
    if (directReg !in 0 until colRegLimit ||
        listOf(flowReg, colNullReg, stateReg).any { it !in 0 until colRegLimit } ||
        setOf(flowReg, colNullReg, stateReg).size != 3
    ) {
        throw PatchException(
            "Invalid collector registers (direct=$directReg, setArgs=$setArgs) in ${collectorMethod.definingClass}->${collectorMethod.name}",
        )
    }
    val colNullInitIdx = ((colStateSetIdx - 1) downTo 0).firstOrNull { idx ->
        val op = colInsns[idx].opcode
        if (op == Opcode.RETURN_VOID ||
            op == Opcode.RETURN ||
            op == Opcode.RETURN_WIDE ||
            op == Opcode.RETURN_OBJECT || op == Opcode.THROW
        ) {
            return@firstOrNull true
        }
        colNullReg in instructionWrittenRegisters(colInsns[idx])
    }
    val colNullInsn = colNullInitIdx?.let { colInsns[it] }
    val colNullInitializedZero = colNullInsn != null &&
        colNullInsn.opcode == Opcode.CONST_4 &&
        (colNullInsn as? OneRegisterInstruction)?.registerA == colNullReg &&
        (colNullInsn as? NarrowLiteralInstruction)?.narrowLiteral == 0
    if (!colNullInitializedZero) {
        throw PatchException(
            "Expected colNullReg=v$colNullReg to be initialized to const/4 v$colNullReg, 0x0 before stateFlowSet in ${collectorMethod.definingClass}->${collectorMethod.name}",
        )
    }

    val colLiveness = computeLiveness(colInsns, colImpl.tryBlocks)
    val liveAfterColStateSet = colLiveness.liveOut[colStateSetIdx]
    if (stateReg in liveAfterColStateSet || flowReg in liveAfterColStateSet) {
        throw PatchException(
            "Collector scratch registers (state=v$stateReg, flow=v$flowReg) are live after stateFlowSet (live=$liveAfterColStateSet) in ${collectorMethod.definingClass}->${collectorMethod.name}",
        )
    }

    val clobberedBetween = buildSet {
        for (idx in (getDirectIdx + 1) until colStateSetIdx) {
            addAll(instructionWrittenRegisters(colInsns[idx]))
        }
    }
    val localUpper = minOf(16, colImpl.registerCount - collectorMethod.parameterTypes.size - 1)
    val saveReg = (0 until localUpper).firstOrNull { r ->
        r !in setOf(flowReg, colNullReg, stateReg) &&
            r !in clobberedBetween &&
            r !in colLiveness.liveOut[getDirectIdx] &&
            r !in liveAfterColStateSet
    } ?: throw PatchException(
        "No free dead save register in ${collectorMethod.definingClass}->${collectorMethod.name} (setArgs=$setArgs, clobbered=$clobberedBetween, liveAfterSet=$liveAfterColStateSet)",
    )

    // Apply higher index first so `getDirectIdx` remains valid.
    collectorMethod.addInstructions(
        colStateSetIdx + 1,
        """
            new-instance v$stateReg, ${lifecycle.directCoroutineType}
            const/16 v$flowReg, ${lifecycle.directConnectCaseByte}
            invoke-direct {v$stateReg, v$saveReg, v$colNullReg, v$flowReg}, ${lifecycle.directCoroutineInitRef}
            iget-object v$saveReg, v$saveReg, ${lifecycle.directScopeFieldRef}
            const/4 v$flowReg, 0x3
            invoke-static {v$saveReg, v$colNullReg, v$colNullReg, v$stateReg, v$flowReg}, ${lifecycle.coroutineLaunchMethodRef}
        """.trimIndent(),
    )
    collectorMethod.addInstructions(getDirectIdx + 1, "move-object v$saveReg, v$directReg")
    return true
}

internal data class MethodLiveness(val liveIn: Array<Set<Int>>, val liveOut: Array<Set<Int>>)

internal fun computeLiveness(insns: List<Instruction>, tryBlocks: List<TryBlock<*>> = emptyList()): MethodLiveness {
    val count = insns.size
    if (count == 0) return MethodLiveness(emptyArray(), emptyArray())

    val codeOffsets = IntArray(count + 1)
    val offsetToIdx = HashMap<Int, Int>(count * 2)
    for (i in 0 until count) {
        offsetToIdx[codeOffsets[i]] = i
        codeOffsets[i + 1] = codeOffsets[i] + insns[i].codeUnits
    }

    val readRegs = Array(count) { i -> instructionReadRegisters(insns[i]) }
    val writtenRegs = Array(count) { i -> instructionWrittenRegisters(insns[i]) }

    val tryHandlersByAddr = tryBlocks.map { tb ->
        val start = tb.startCodeAddress
        val end = start + tb.codeUnitCount
        val handlers = tb.exceptionHandlers.mapNotNull { h -> offsetToIdx[h.handlerCodeAddress] }
        Triple(start, end, handlers)
    }

    val succs = Array(count) { i ->
        val insn = insns[i]
        val op = insn.opcode
        if (op == Opcode.PACKED_SWITCH_PAYLOAD || op == Opcode.SPARSE_SWITCH_PAYLOAD || op == Opcode.ARRAY_PAYLOAD) {
            return@Array emptyList<Int>()
        }
        buildList {
            when (op) {
                Opcode.RETURN_VOID, Opcode.RETURN, Opcode.RETURN_WIDE, Opcode.RETURN_OBJECT, Opcode.THROW -> Unit
                Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32 -> {
                    val target = offsetToIdx[codeOffsets[i] + (insn as OffsetInstruction).codeOffset]
                    if (target != null && target in 0 until count) add(target)
                }
                Opcode.IF_EQ, Opcode.IF_NE, Opcode.IF_LT, Opcode.IF_GE, Opcode.IF_GT, Opcode.IF_LE,
                Opcode.IF_EQZ, Opcode.IF_NEZ, Opcode.IF_LTZ, Opcode.IF_GEZ, Opcode.IF_GTZ, Opcode.IF_LEZ,
                -> {
                    if (i + 1 < count) add(i + 1)
                    val target = offsetToIdx[codeOffsets[i] + (insn as OffsetInstruction).codeOffset]
                    if (target != null && target in 0 until count) add(target)
                }
                Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH -> {
                    if (i + 1 < count) add(i + 1)
                    val payloadIdx = offsetToIdx[codeOffsets[i] + (insn as OffsetInstruction).codeOffset]
                    val payload = payloadIdx?.let { insns[it] as? SwitchPayload }
                    if (payload != null) {
                        for (element in payload.switchElements) {
                            val target = offsetToIdx[codeOffsets[i] + element.offset]
                            if (target != null && target in 0 until count) add(target)
                        }
                    }
                }
                else -> {
                    if (i + 1 < count) add(i + 1)
                }
            }
            val addr = codeOffsets[i]
            for ((start, end, handlers) in tryHandlersByAddr) {
                if (addr in start until end) {
                    addAll(handlers)
                }
            }
        }
    }

    val liveIn = Array(count) { mutableSetOf<Int>() }
    val liveOut = Array(count) { mutableSetOf<Int>() }
    var changed = true
    while (changed) {
        changed = false
        for (i in count - 1 downTo 0) {
            val newOut = HashSet<Int>()
            for (s in succs[i]) {
                newOut.addAll(liveIn[s])
            }
            val newIn = HashSet<Int>(newOut)
            newIn.removeAll(writtenRegs[i])
            newIn.addAll(readRegs[i])
            if (newOut != liveOut[i]) {
                liveOut[i].clear()
                liveOut[i].addAll(newOut)
                changed = true
            }
            if (newIn != liveIn[i]) {
                liveIn[i].clear()
                liveIn[i].addAll(newIn)
                changed = true
            }
        }
    }

    return MethodLiveness(
        liveIn = Array(count) { i -> liveIn[i] },
        liveOut = Array(count) { i -> liveOut[i] },
    )
}

internal fun instructionReadRegisters(insn: Instruction): Set<Int> {
    val op = insn.opcode
    return when (insn) {
        is FiveRegisterInstruction -> buildSet {
            val count = insn.registerCount
            if (count > 0) add(insn.registerC)
            if (count > 1) add(insn.registerD)
            if (count > 2) add(insn.registerE)
            if (count > 3) add(insn.registerF)
            if (count > 4) add(insn.registerG)
        }
        is RegisterRangeInstruction -> (insn.startRegister until (insn.startRegister + insn.registerCount)).toSet()
        is ThreeRegisterInstruction -> buildSet {
            val wide = isWideSourceOpcode(op)
            if (!op.setsRegister()) {
                add(insn.registerA)
                if (op == Opcode.APUT_WIDE) add(insn.registerA + 1)
                add(insn.registerB)
                add(insn.registerC)
            } else {
                add(insn.registerB)
                if (wide) add(insn.registerB + 1)
                add(insn.registerC)
                if (wide && !isLongShiftOpcode(op)) add(insn.registerC + 1)
            }
        }
        is TwoRegisterInstruction -> buildSet {
            val wide = isWideSourceOpcode(op)
            if (!op.setsRegister()) {
                add(insn.registerA)
                if (op == Opcode.IPUT_WIDE) add(insn.registerA + 1)
                add(insn.registerB)
            } else if (isTwoAddrOpcode(op)) {
                add(insn.registerA)
                if (wide) add(insn.registerA + 1)
                add(insn.registerB)
                if (wide && !isLongShiftOpcode(op)) add(insn.registerB + 1)
            } else {
                add(insn.registerB)
                if (wide) add(insn.registerB + 1)
            }
        }
        is OneRegisterInstruction -> when {
            op == Opcode.CHECK_CAST -> setOf(insn.registerA)
            op.setsRegister() -> emptySet()
            op == Opcode.RETURN_WIDE || op == Opcode.SPUT_WIDE -> setOf(insn.registerA, insn.registerA + 1)
            else -> setOf(insn.registerA)
        }
        else -> emptySet()
    }
}

internal fun instructionWrittenRegisters(insn: Instruction): Set<Int> {
    val op = insn.opcode
    if (op == Opcode.CHECK_CAST) return emptySet()
    if (!op.setsRegister() || insn !is OneRegisterInstruction) return emptySet()
    return if (op.setsWideRegister()) setOf(insn.registerA, insn.registerA + 1) else setOf(insn.registerA)
}

private fun isTwoAddrOpcode(op: Opcode): Boolean = when (op) {
    Opcode.ADD_INT_2ADDR, Opcode.SUB_INT_2ADDR, Opcode.MUL_INT_2ADDR, Opcode.DIV_INT_2ADDR, Opcode.REM_INT_2ADDR,
    Opcode.AND_INT_2ADDR, Opcode.OR_INT_2ADDR, Opcode.XOR_INT_2ADDR,
    Opcode.SHL_INT_2ADDR, Opcode.SHR_INT_2ADDR, Opcode.USHR_INT_2ADDR,
    Opcode.ADD_LONG_2ADDR, Opcode.SUB_LONG_2ADDR, Opcode.MUL_LONG_2ADDR, Opcode.DIV_LONG_2ADDR, Opcode.REM_LONG_2ADDR,
    Opcode.AND_LONG_2ADDR, Opcode.OR_LONG_2ADDR, Opcode.XOR_LONG_2ADDR,
    Opcode.SHL_LONG_2ADDR, Opcode.SHR_LONG_2ADDR, Opcode.USHR_LONG_2ADDR,
    Opcode.ADD_FLOAT_2ADDR, Opcode.SUB_FLOAT_2ADDR, Opcode.MUL_FLOAT_2ADDR, Opcode.DIV_FLOAT_2ADDR, Opcode.REM_FLOAT_2ADDR,
    Opcode.ADD_DOUBLE_2ADDR, Opcode.SUB_DOUBLE_2ADDR, Opcode.MUL_DOUBLE_2ADDR, Opcode.DIV_DOUBLE_2ADDR, Opcode.REM_DOUBLE_2ADDR,
    -> true
    else -> false
}

private fun isLongShiftOpcode(op: Opcode): Boolean = when (op) {
    Opcode.SHL_LONG, Opcode.SHR_LONG, Opcode.USHR_LONG,
    Opcode.SHL_LONG_2ADDR, Opcode.SHR_LONG_2ADDR, Opcode.USHR_LONG_2ADDR,
    -> true
    else -> false
}

private fun isWideSourceOpcode(op: Opcode): Boolean = when (op) {
    Opcode.MOVE_WIDE, Opcode.MOVE_WIDE_FROM16, Opcode.MOVE_WIDE_16,
    Opcode.CMPL_DOUBLE, Opcode.CMPG_DOUBLE, Opcode.CMP_LONG,
    Opcode.ADD_LONG, Opcode.SUB_LONG, Opcode.MUL_LONG, Opcode.DIV_LONG, Opcode.REM_LONG,
    Opcode.AND_LONG, Opcode.OR_LONG, Opcode.XOR_LONG,
    Opcode.SHL_LONG, Opcode.SHR_LONG, Opcode.USHR_LONG,
    Opcode.ADD_DOUBLE, Opcode.SUB_DOUBLE, Opcode.MUL_DOUBLE, Opcode.DIV_DOUBLE, Opcode.REM_DOUBLE,
    Opcode.ADD_LONG_2ADDR, Opcode.SUB_LONG_2ADDR, Opcode.MUL_LONG_2ADDR, Opcode.DIV_LONG_2ADDR, Opcode.REM_LONG_2ADDR,
    Opcode.AND_LONG_2ADDR, Opcode.OR_LONG_2ADDR, Opcode.XOR_LONG_2ADDR,
    Opcode.SHL_LONG_2ADDR, Opcode.SHR_LONG_2ADDR, Opcode.USHR_LONG_2ADDR,
    Opcode.ADD_DOUBLE_2ADDR, Opcode.SUB_DOUBLE_2ADDR, Opcode.MUL_DOUBLE_2ADDR, Opcode.DIV_DOUBLE_2ADDR, Opcode.REM_DOUBLE_2ADDR,
    Opcode.NEG_LONG, Opcode.NOT_LONG, Opcode.NEG_DOUBLE,
    Opcode.LONG_TO_INT, Opcode.LONG_TO_FLOAT, Opcode.LONG_TO_DOUBLE,
    Opcode.DOUBLE_TO_INT, Opcode.DOUBLE_TO_LONG, Opcode.DOUBLE_TO_FLOAT,
    -> true
    else -> false
}
