package me.toidicakhia.patches.gnav.integrity

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableField
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import me.toidicakhia.patches.gnav.extractInvokeRegisters
import me.toidicakhia.patches.gnav.referencesString

private const val PROTOCOL_MESSAGE_TYPE = "Lcom/gnavigation/mobile/core/model/ProtocolMessage;"
private const val GNAV_DIRECT_DELEGATE_FIELD = "gnavDirectDelegate"
private const val GNAV_MAP_PROXY_FIELD = "gnavMapProxy"
private const val GNAV_GET_OR_CREATE_PROXY_METHOD = "gnavGetOrCreateMapProxy"
private const val GNAV_ON_DIRECT_CONNECTED_METHOD = "gnavOnDirectConnected"
private const val GNAV_ON_DIRECT_SENT_METHOD = "gnavOnDirectSent"
private const val FALLBACK_DIRECT_MAP_WATCH_VERSION = 122

internal data class XiaomiDirectMapSymbols(val directTransportType: String, val velaTransportType: String,
    val velaConfigType: String, val mapControllerType: String, val mapLauncherClassType: String,
    val mapLauncherMethodName: String, val hostType: String, val hostInitRef: String, val failureType: String,
    val failureInitRef: String, val exceptionType: String, val exceptionInitRef: String, val stateFlowType: String,
    val stateFlowSetMethodRef: String, val connectedStateFieldRef: String, val directContextFieldRef: String,
    val directStateFlowFieldRef: String, val directReadonlyStateFlowFieldRef: String,
    val directSharedFlowFieldRef: String, val directMutexFieldRef: String, val mutexIsLockedMethodRef: String,
    val directProfileFieldRef: String, val profileDeviceIdFieldRef: String, val directSendMethodName: String,
    val directSendMethodRef: String, val directConnectMethodName: String, val directLaunchMethodRef: String,
    val velaStateFlowFieldName: String, val velaStateFlowFieldRef: String, val velaReadonlyStateFlowFieldName: String,
    val velaReadonlyStateFlowFieldRef: String, val velaSharedFlowFieldNames: List<String>,
    val velaSharedFlowFieldRefs: List<String>, val velaHostFieldRef: String, val velaDeviceIdFieldRef: String,
    val velaConnectedAtFieldRef: String, val velaGenAtomicFieldRef: String, val velaRecordNavMethodRef: String,
    val velaSendMethodName: String, val velaSendTileMethodName: String, val velaLaunchInternalMethodName: String,
    val controllerTransportFieldRef: String, val controllerCachedVersionMethodName: String,
    val controllerVersionMethodName: String, val controllerReadyMethodName: String)

internal fun resolveXiaomiDirectMapSymbols(symbols: XiaomiDirectBleSymbols,
    lifecycle: XiaomiDirectLifecycleSymbols): XiaomiDirectMapSymbols {
    val directType = symbols.directTransportType
    val directClass = classDefBy(directType)

    // 1. Locate Vela XMS transport (`Lsr9;` / `Lwp9;`) implementing the transport interface with "VELA_MAP_YIELD".
    val velaCandidates = mutableListOf<ClassDef>()
    classDefForEach { cls ->
        if (cls.type != directType &&
            cls.interfaces.contains(lifecycle.transportInterfaceType) &&
            cls.methods.any { it.referencesString("VELA_MAP_YIELD") }
        ) {
            velaCandidates.add(cls)
        }
    }
    val velaClass = velaCandidates.singleOrNull()
        ?: throw PatchException("Expected unique Vela XMS transport class, found ${velaCandidates.map { it.type }}")
    val velaType = velaClass.type

    // 2. Locate Xiaomi map controller (`Lsf8;` / `Loe8;`) and candidate map launchers (`Lat;->L()V`) in a single pass.
    val controllerCandidates = mutableListOf<ClassDef>()
    val launcherCandidates = mutableListOf<Triple<String, String, Set<String>>>()
    classDefForEach { cls ->
        if (cls.type != velaType &&
            cls.methods.any { m ->
                m.name == "<init>" &&
                    m.parameterTypes.size == 3 &&
                    m.parameterTypes[0].toString() == "Landroid/content/Context;" &&
                    m.parameterTypes[2].toString() == velaType
            } &&
            cls.methods.any { it.referencesString("VELA_MAP_YIELD") }
        ) {
            controllerCandidates.add(cls)
        }
        for (m in cls.methods) {
            val insns = m.implementation?.instructions ?: continue
            var hasInstanceOfVela = false
            var newInstanceTypes: MutableSet<String>? = null
            for (insn in insns) {
                if (insn.opcode == Opcode.NEW_INSTANCE) {
                    val type = ((insn as? ReferenceInstruction)?.reference as? TypeReference)?.type
                    if (type != null) {
                        (newInstanceTypes ?: mutableSetOf<String>().also { newInstanceTypes = it }).add(type)
                    }
                } else if (insn.opcode == Opcode.INSTANCE_OF &&
                    ((insn as? ReferenceInstruction)?.reference as? TypeReference)?.type == velaType
                ) {
                    hasInstanceOfVela = true
                }
            }
            val capturedTypes = newInstanceTypes
            if (hasInstanceOfVela && !capturedTypes.isNullOrEmpty()) {
                launcherCandidates.add(Triple(cls.type, m.name, capturedTypes))
            }
        }
    }
    val controllerClass = controllerCandidates.singleOrNull()
        ?: throw PatchException(
            "Expected unique Xiaomi map controller class, found ${controllerCandidates.map {
                it.type
            }}",
        )
    val controllerType = controllerClass.type

    val launcherMatches = launcherCandidates
        .filter { controllerType in it.third }
        .map { it.first to it.second }
    val (mapLauncherClassType, mapLauncherMethodName) = launcherMatches.singleOrNull()
        ?: throw PatchException("Expected unique map launcher method for $controllerType, found $launcherMatches")

    // 4. Resolve controller fields & methods (`v`, `e`, `h` on v3.0+).
    val (ctrlCachedVerMethod, ctrlVersionMethod, cachedVerLookupInsns, hostCheckInsns) =
        resolveControllerVersionAndHostMethods(controllerClass, velaType) { classDefByOrNull(it) }
    val ctrlCachedInsns = ctrlCachedVerMethod.implementation?.instructions?.toList()
        ?: throw PatchException("Missing implementation on $controllerType->${ctrlCachedVerMethod.name}")

    val controllerTransportField = ctrlCachedInsns
        .asSequence()
        .filter { it.opcode == Opcode.IGET_OBJECT }
        .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
        .firstOrNull { it.definingClass == controllerType && it.type == velaType }
        ?: throw PatchException("Missing transport field read on $controllerType->${ctrlCachedVerMethod.name}")
    val controllerTransportFieldRef = formatFieldRef(controllerTransportField)

    val velaDeviceIdField = cachedVerLookupInsns
        .asSequence()
        .filter { it.opcode == Opcode.IGET_OBJECT }
        .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
        .firstOrNull { it.definingClass == velaType && it.type == "Ljava/lang/String;" }
        ?: throw PatchException("Missing deviceId field read on $velaType for $controllerType->${ctrlCachedVerMethod.name}")

    val stateFlowType = lifecycle.stateFlowFieldRef.substringAfterLast(':')
    val velaStateFlowReadIdx = cachedVerLookupInsns.indexOfFirst { insn ->
        if (insn.opcode != Opcode.IGET_OBJECT) return@indexOfFirst false
        val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference ?: return@indexOfFirst false
        ref.definingClass == velaType && ref.type == stateFlowType
    }
    if (velaStateFlowReadIdx < 0) {
        throw PatchException("Missing StateFlow ($stateFlowType) field read on $velaType for $controllerType->${ctrlCachedVerMethod.name}")
    }
    val velaStateFlowField = (cachedVerLookupInsns[velaStateFlowReadIdx] as ReferenceInstruction).reference as FieldReference

    val connectedStateField = findConnectedStateField(cachedVerLookupInsns, velaStateFlowReadIdx)
        ?: throw PatchException("Missing Connected state singleton read after StateFlow read for $controllerType->${ctrlCachedVerMethod.name}")

    val velaHostField = hostCheckInsns
        .asSequence()
        .filter { it.opcode == Opcode.IGET_OBJECT }
        .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
        .firstOrNull { it.definingClass == velaType }
        ?: throw PatchException("Missing host companion field read on $velaType for $controllerType->${ctrlVersionMethod.name}")
    val hostType = velaHostField.type
    classDefBy(hostType).methods.singleOrNull { m ->
        m.name == "<init>" &&
            m.returnType == "V" &&
            m.parameterTypes.size == 3 &&
            m.parameterTypes[0].toString() == "Ljava/lang/String;" &&
            m.parameterTypes[1].toString() == "Ljava/lang/String;" &&
            m.parameterTypes[2].toString() == "Z"
    } ?: throw PatchException("Missing <init>(String, String, Z)V on $hostType")
    val hostInitRef = "$hostType-><init>(Ljava/lang/String;Ljava/lang/String;Z)V"

    val ctrlReadyMethod = controllerClass.methods.singleOrNull { m ->
        m.parameterTypes.size == 2 &&
            m.parameterTypes[0].toString() == "I" &&
            m.parameterTypes[1].toString() == "J" &&
            m.returnType == "Z" &&
            m.referencesString("targetsMapDevice")
    } ?: throw PatchException("Missing host readiness method (IJ)Z on $controllerType")
    val velaConnectedAtField = ctrlReadyMethod.implementation?.instructions
        ?.asSequence()
        ?.filter { it.opcode == Opcode.IGET_WIDE }
        ?.mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
        ?.firstOrNull { it.definingClass == velaType && it.type == "J" }
        ?: throw PatchException("Missing connectedAt (J) field read on $velaType in $controllerType->${ctrlReadyMethod.name}")

    // 5. Resolve ReadonlyStateFlow & MutableSharedFlow fields shared between directTransport and velaTransport.
    fun singleGetterField(m: Method): FieldReference? {
        val insns = m.implementation?.instructions?.toList() ?: return null
        if (insns.size != 2 || insns[0].opcode != Opcode.IGET_OBJECT) return null
        val fr = (insns[0] as? ReferenceInstruction)?.reference as? FieldReference ?: return null
        return if (fr.type == m.returnType) fr else null
    }
    val readonlyFlowGetterOnVela = velaClass.methods.singleOrNull { m ->
        m.parameterTypes.isEmpty() &&
            m.returnType.startsWith("L") &&
            singleGetterField(m) != null &&
            directClass.methods.any { dm ->
                dm.name == m.name &&
                    dm.parameterTypes.isEmpty() &&
                    dm.returnType == m.returnType &&
                    singleGetterField(dm) != null
            }
    } ?: throw PatchException("Missing shared 0-arg ReadonlyStateFlow getter on $velaType and $directType")
    val velaReadonlyFlowField = singleGetterField(readonlyFlowGetterOnVela)!!
    val directReadonlyFlowMethod = directClass.methods.single {
        it.name == readonlyFlowGetterOnVela.name && it.parameterTypes.isEmpty()
    }
    val directReadonlyFlowField = singleGetterField(directReadonlyFlowMethod)!!

    val velaFieldsByType = velaClass.instanceFields.groupBy { it.type }
    val directFieldsByType = directClass.instanceFields.groupBy { it.type }
    val sharedFlowTypes = velaFieldsByType.entries
        .filter { (type, velaFields) ->
            type.startsWith("L") &&
                type != "Ljava/lang/String;" &&
                type != stateFlowType &&
                velaFields.size == 2 &&
                directFieldsByType[type]?.size == 1 &&
                // Exclude Mutex (2 fields on both vela and direct) and StateFlow/ReadonlyStateFlow.
                type != velaReadonlyFlowField.type
        }
        .map { it.key }
    val sharedFlowType = sharedFlowTypes.singleOrNull()
        ?: throw PatchException("Expected unique SharedFlow type (2 fields on $velaType, 1 on $directType), found $sharedFlowTypes")
    val velaSharedFlowFields = velaFieldsByType.getValue(sharedFlowType)
    val directSharedFlowField = directFieldsByType.getValue(sharedFlowType).single()

    // 6. Resolve Vela send/tile/launch/recordNav methods & exception/failure types.
    val velaRecordNavMethod = velaClass.methods.singleOrNull { m ->
        m.parameterTypes.size == 2 &&
            m.parameterTypes[0].toString() == PROTOCOL_MESSAGE_TYPE &&
            m.parameterTypes[1].toString() == "J" &&
            m.returnType == "V"
    } ?: throw PatchException("Missing recordNav(ProtocolMessage, J)V on $velaType")
    val velaGenAtomicField = velaRecordNavMethod.implementation?.instructions
        ?.asSequence()
        ?.filter { it.opcode == Opcode.IGET_OBJECT }
        ?.mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
        ?.firstOrNull { it.definingClass == velaType && it.type == "Ljava/util/concurrent/atomic/AtomicLong;" }
        ?: throw PatchException("Missing AtomicLong generation field in $velaType->${velaRecordNavMethod.name}")

    val velaSendTileMethod = velaClass.methods.singleOrNull { m ->
        m.parameterTypes.size == 2 &&
            m.parameterTypes[0].toString() == PROTOCOL_MESSAGE_TYPE &&
            m.returnType == "Ljava/lang/Object;" &&
            m.referencesString("VELA_MAP_YIELD")
    } ?: throw PatchException("Missing MAP_TILE send method on $velaType")
    val sendTileInsns = velaSendTileMethod.implementation?.instructions?.toList()
        ?: throw PatchException("Missing implementation on $velaType->${velaSendTileMethod.name}")
    val yieldStrIdx = sendTileInsns.indexOfFirst { insn ->
        (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
            ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == "VELA_MAP_YIELD"
    }
    if (yieldStrIdx < 0) {
        throw PatchException("Missing VELA_MAP_YIELD string in $velaType->${velaSendTileMethod.name}")
    }
    val exInitRef = ((yieldStrIdx + 1)..minOf(yieldStrIdx + 4, sendTileInsns.lastIndex))
        .asSequence()
        .filter { sendTileInsns[it].opcode == Opcode.INVOKE_DIRECT }
        .mapNotNull { (sendTileInsns[it] as? ReferenceInstruction)?.reference as? MethodReference }
        .firstOrNull { ref ->
            ref.name == "<init>" &&
                ref.parameterTypes.size == 2 &&
                ref.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                ref.parameterTypes[1].toString() == "Z"
        } ?: throw PatchException("Missing exception <init>(String, Z)V after VELA_MAP_YIELD in $velaType->${velaSendTileMethod.name}")
    val failInitRef = ((yieldStrIdx + 2)..minOf(yieldStrIdx + 7, sendTileInsns.lastIndex))
        .asSequence()
        .filter { sendTileInsns[it].opcode == Opcode.INVOKE_DIRECT }
        .mapNotNull { (sendTileInsns[it] as? ReferenceInstruction)?.reference as? MethodReference }
        .firstOrNull { ref ->
            ref.name == "<init>" &&
                ref.parameterTypes.size == 1 &&
                ref.parameterTypes[0].toString() == "Ljava/lang/Throwable;"
        } ?: throw PatchException("Missing Failure <init>(Throwable)V after VELA_MAP_YIELD in $velaType->${velaSendTileMethod.name}")

    val directSendMethod = directClass.methods.singleOrNull { m ->
        m.parameterTypes.size == 2 &&
            m.parameterTypes[0].toString() == PROTOCOL_MESSAGE_TYPE &&
            m.returnType == "Ljava/lang/Object;" &&
            m.referencesString("XIAOMI_DIRECT_MESSAGE_TOO_LARGE")
    } ?: throw PatchException("Missing send(ProtocolMessage, Cont) on $directType")
    val velaSendMethod = velaClass.methods.singleOrNull { m ->
        m.name == directSendMethod.name &&
            m.parameterTypes.size == 2 &&
            m.parameterTypes[0].toString() == PROTOCOL_MESSAGE_TYPE &&
            m.returnType == "Ljava/lang/Object;"
    } ?: throw PatchException("Missing send method ${directSendMethod.name}(ProtocolMessage, Cont) on $velaType")

    val directLaunchMethod = directClass.methods.singleOrNull { m ->
        m.parameterTypes.size == 1 &&
            m.returnType == "Ljava/lang/Object;" &&
            m.referencesString("XIAOMI_DIRECT_LAUNCH_FAILED")
    } ?: throw PatchException("Missing launchWearApp(Cont) on $directType")
    val velaLaunchPublicMethod = velaClass.methods.singleOrNull { m ->
        m.name == directLaunchMethod.name && m.parameterTypes.size == 1 && m.returnType == "Ljava/lang/Object;"
    } ?: throw PatchException("Missing launchWearApp ${directLaunchMethod.name}(Cont) on $velaType")
    val velaLaunchInternalRef = velaLaunchPublicMethod.implementation?.instructions
        ?.asSequence()
        ?.filter { it.opcode == Opcode.INVOKE_VIRTUAL || it.opcode == Opcode.INVOKE_VIRTUAL_RANGE }
        ?.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        ?.lastOrNull { ref ->
            ref.definingClass == velaType && ref.parameterTypes.size == 2 && ref.returnType == "Ljava/lang/Object;"
        } ?: throw PatchException("Missing internal 2-arg launch method called from $velaType->${velaLaunchPublicMethod.name}")

    // 7. Resolve directTransport fields: Context, send mutex, profile & deviceId, connect method.
    val directContextField = directClass.instanceFields.singleOrNull { it.type == "Landroid/content/Context;" }
        ?: throw PatchException("Expected single Context field on $directType")

    val directConnectMethod = directClass.methods.singleOrNull { m ->
        m.parameterTypes.size == 1 &&
            m.returnType == "Ljava/lang/Object;" &&
            m.referencesString("XIAOMI_DIRECT_CONNECT_FAILED")
    } ?: throw PatchException("Missing connect method on $directType")

    val directSendInsns = directSendMethod.implementation?.instructions?.toList()
        ?: throw PatchException("Missing implementation on $directType->${directSendMethod.name}")
    val directMutexField = directSendInsns
        .asSequence()
        .filter { it.opcode == Opcode.IGET_OBJECT }
        .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
        .firstOrNull { fr ->
            fr.definingClass == directType &&
                classDefByOrNull(fr.type)?.methods?.any { it.name == "toString" && it.referencesString("[isLocked=") } == true
        } ?: throw PatchException("Missing send Mutex field read in $directType->${directSendMethod.name}")
    val mutexClass = classDefBy(directMutexField.type)
    val mutexToStringInsns = mutexClass.methods.singleOrNull { it.name == "toString" && it.parameterTypes.isEmpty() }
        ?.implementation?.instructions?.toList()
        ?: throw PatchException("Missing toString() on mutex class ${directMutexField.type}")
    val isLockedStrIdx = mutexToStringInsns.indexOfFirst { insn ->
        (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
            ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == "[isLocked="
    }
    if (isLockedStrIdx < 0) {
        throw PatchException("Missing '[isLocked=' in ${directMutexField.type}->toString()")
    }
    val mutexIsLockedRef = ((isLockedStrIdx + 1)..minOf(isLockedStrIdx + 5, mutexToStringInsns.lastIndex))
        .asSequence()
        .filter { mutexToStringInsns[it].opcode == Opcode.INVOKE_VIRTUAL }
        .mapNotNull { (mutexToStringInsns[it] as? ReferenceInstruction)?.reference as? MethodReference }
        .firstOrNull { ref ->
            ref.definingClass == directMutexField.type && ref.parameterTypes.isEmpty() && ref.returnType == "Z"
        } ?: throw PatchException("Missing isLocked()Z call after '[isLocked=' in ${directMutexField.type}->toString()")

    val directProfileField = directClass.instanceFields.singleOrNull { it.type == symbols.pairingProfileType }
        ?: throw PatchException("Expected single ${symbols.pairingProfileType} field on $directType")
    val profileDeviceIdFieldName = resolveProfileDeviceIdField(classDefBy(symbols.pairingProfileType))

    return XiaomiDirectMapSymbols(
        directTransportType = directType,
        velaTransportType = velaType,
        velaConfigType = symbols.velaConfigType,
        mapControllerType = controllerType,
        mapLauncherClassType = mapLauncherClassType,
        mapLauncherMethodName = mapLauncherMethodName,
        hostType = hostType,
        hostInitRef = hostInitRef,
        failureType = failInitRef.definingClass,
        failureInitRef = formatMethodRef(failInitRef),
        exceptionType = exInitRef.definingClass,
        exceptionInitRef = formatMethodRef(exInitRef),
        stateFlowType = stateFlowType,
        stateFlowSetMethodRef = lifecycle.stateFlowSetMethodRef,
        connectedStateFieldRef = formatFieldRef(connectedStateField),
        directContextFieldRef = "${directContextField.definingClass}->${directContextField.name}:${directContextField.type}",
        directStateFlowFieldRef = lifecycle.stateFlowFieldRef,
        directReadonlyStateFlowFieldRef = formatFieldRef(directReadonlyFlowField),
        directSharedFlowFieldRef = "${directSharedFlowField.definingClass}->${directSharedFlowField.name}:${directSharedFlowField.type}",
        directMutexFieldRef = formatFieldRef(directMutexField),
        mutexIsLockedMethodRef = formatMethodRef(mutexIsLockedRef),
        directProfileFieldRef = "${directProfileField.definingClass}->${directProfileField.name}:${directProfileField.type}",
        profileDeviceIdFieldRef = "${symbols.pairingProfileType}->$profileDeviceIdFieldName:Ljava/lang/String;",
        directSendMethodName = directSendMethod.name,
        directSendMethodRef = "$directType->${directSendMethod.name}(${directSendMethod.parameterTypes.joinToString(
            "",
        )})${directSendMethod.returnType}",
        directConnectMethodName = directConnectMethod.name,
        directLaunchMethodRef = "$directType->${directLaunchMethod.name}(${directLaunchMethod.parameterTypes.joinToString(
            "",
        )})${directLaunchMethod.returnType}",
        velaStateFlowFieldName = velaStateFlowField.name,
        velaStateFlowFieldRef = formatFieldRef(velaStateFlowField),
        velaReadonlyStateFlowFieldName = velaReadonlyFlowField.name,
        velaReadonlyStateFlowFieldRef = formatFieldRef(velaReadonlyFlowField),
        velaSharedFlowFieldNames = velaSharedFlowFields.map { it.name },
        velaSharedFlowFieldRefs = velaSharedFlowFields.map { "${it.definingClass}->${it.name}:${it.type}" },
        velaHostFieldRef = formatFieldRef(velaHostField),
        velaDeviceIdFieldRef = formatFieldRef(velaDeviceIdField),
        velaConnectedAtFieldRef = formatFieldRef(velaConnectedAtField),
        velaGenAtomicFieldRef = formatFieldRef(velaGenAtomicField),
        velaRecordNavMethodRef = "$velaType->${velaRecordNavMethod.name}(${PROTOCOL_MESSAGE_TYPE}J)V",
        velaSendMethodName = velaSendMethod.name,
        velaSendTileMethodName = velaSendTileMethod.name,
        velaLaunchInternalMethodName = velaLaunchInternalRef.name,
        controllerTransportFieldRef = controllerTransportFieldRef,
        controllerCachedVersionMethodName = ctrlCachedVerMethod.name,
        controllerVersionMethodName = ctrlVersionMethod.name,
        controllerReadyMethodName = ctrlReadyMethod.name,
    )
}

internal data class ControllerVersionAndHostResolution(
    val ctrlCachedVerMethod: Method,
    val ctrlVersionMethod: Method,
    val cachedVerLookupInsns: List<Instruction>,
    val hostCheckInsns: List<Instruction>,
)

internal fun resolveControllerVersionAndHostMethods(
    controllerClass: ClassDef,
    velaType: String,
    lookupClass: (String) -> ClassDef?,
): ControllerVersionAndHostResolution {
    val controllerType = controllerClass.type

    fun resolveStaticHelperCall(insn: Instruction): Method? {
        if (insn.opcode != Opcode.INVOKE_STATIC && insn.opcode != Opcode.INVOKE_STATIC_RANGE) return null
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return null
        if (ref.returnType != "I" ||
            ref.parameterTypes.size < 2 ||
            ref.parameterTypes[0].toString() != "Landroid/content/Context;" ||
            ref.parameterTypes[1].toString() != velaType
        ) {
            return null
        }
        val refParams = ref.parameterTypes.map { it.toString() }
        return lookupClass(ref.definingClass)?.methods?.firstOrNull { hm ->
            hm.name == ref.name &&
                hm.returnType == "I" &&
                hm.parameterTypes.map { it.toString() } == refParams
        }
    }

    fun Method.invokesStaticHelper(target: Method, targetParams: List<String>): Boolean =
        implementation?.instructions?.any { insn ->
            if (insn.opcode != Opcode.INVOKE_STATIC && insn.opcode != Opcode.INVOKE_STATIC_RANGE) return@any false
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@any false
            ref.definingClass == target.definingClass &&
                ref.name == target.name &&
                ref.returnType == target.returnType &&
                ref.parameterTypes.map { it.toString() } == targetParams
        } == true

    // Locate ()I callers invoking a static helper `(Context, velaType, ...)I` referencing "vela_direct_install".
    val helperCallers = controllerClass.methods.mapNotNull { m ->
        if (m.parameterTypes.isNotEmpty() || m.returnType != "I") return@mapNotNull null
        val helper = m.implementation?.instructions?.firstNotNullOfOrNull { insn ->
            resolveStaticHelperCall(insn)?.takeIf { it.referencesString("vela_direct_install") }
        } ?: return@mapNotNull null
        m to helper
    }
    val (ctrlCachedVerMethod, helperMethod) = helperCallers.singleOrNull { (m, _) ->
        !m.referencesString("com.xiaomi.wearable")
    } ?: throw PatchException("Missing cached watch-version method ()I on $controllerType")
    val cachedVerLookupInsns = helperMethod.implementation?.instructions?.toList()
        ?: throw PatchException("Missing implementation on ${helperMethod.definingClass}->${helperMethod.name}")
    val helperParams = helperMethod.parameterTypes.map { it.toString() }

    // v3.1 outlined the "com.xiaomi.wearable" / "HOST_UNAVAILABLE" check into a static wrapper calling helperMethod;
    // v3.0 kept that check inline on the controller's version ()I method alongside the direct helperMethod call.
    val versionCandidates = controllerClass.methods.mapNotNull { m ->
        if (m.name == ctrlCachedVerMethod.name || m.parameterTypes.isNotEmpty() || m.returnType != "I") {
            return@mapNotNull null
        }
        val wrapper = m.implementation?.instructions?.firstNotNullOfOrNull { insn ->
            resolveStaticHelperCall(insn)?.takeIf { w ->
                w.referencesString("com.xiaomi.wearable") && w.invokesStaticHelper(helperMethod, helperParams)
            }
        }
        when {
            wrapper != null -> m to wrapper
            m.referencesString("com.xiaomi.wearable") && m.invokesStaticHelper(helperMethod, helperParams) -> m to null
            else -> null
        }
    }
    val (ctrlVersionMethod, wrapperMethod) = versionCandidates.singleOrNull()
        ?: throw PatchException(
            "Missing watch-version wrapper ()I calling ${helperMethod.definingClass}->${helperMethod.name} on $controllerType",
        )
    val hostCheckOwner = wrapperMethod ?: ctrlVersionMethod
    val hostCheckInsns = hostCheckOwner.implementation?.instructions?.toList()
        ?: throw PatchException("Missing implementation on ${hostCheckOwner.definingClass}->${hostCheckOwner.name}")
    return ControllerVersionAndHostResolution(
        ctrlCachedVerMethod = ctrlCachedVerMethod,
        ctrlVersionMethod = ctrlVersionMethod,
        cachedVerLookupInsns = cachedVerLookupInsns,
        hostCheckInsns = hostCheckInsns,
    )
}

internal fun findConnectedStateField(
    insns: List<Instruction>,
    stateFlowReadIdx: Int,
): FieldReference? = ((stateFlowReadIdx + 1)..insns.lastIndex)
    .asSequence()
    .filter { insns[it].opcode == Opcode.SGET_OBJECT }
    .mapNotNull { (insns[it] as? ReferenceInstruction)?.reference as? FieldReference }
    .firstOrNull { it.definingClass == it.type }

internal fun resolveProfileDeviceIdField(profileClass: ClassDef): String {
    val toStringMethod = profileClass.methods.singleOrNull { m ->
        m.name == "toString" && m.parameterTypes.isEmpty() && m.returnType == "Ljava/lang/String;"
    } ?: throw PatchException("Missing toString() in ${profileClass.type}")
    val insns = toStringMethod.implementation?.instructions?.toList()
        ?: throw PatchException("Missing implementation in ${profileClass.type}->toString()")
    val labelIdx = insns.indexOfFirst { insn ->
        (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
            ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == ", deviceId="
    }
    if (labelIdx < 0) {
        throw PatchException("Missing ', deviceId=' in ${profileClass.type}->toString()")
    }
    return ((labelIdx + 1)..minOf(labelIdx + 8, insns.lastIndex))
        .asSequence()
        .filter { insns[it].opcode == Opcode.IGET_OBJECT }
        .mapNotNull { (insns[it] as? ReferenceInstruction)?.reference as? FieldReference }
        .firstOrNull { fr -> fr.definingClass == profileClass.type && fr.type == "Ljava/lang/String;" }
        ?.name
        ?: throw PatchException("Missing deviceId String field read after ', deviceId=' in ${profileClass.type}->toString()")
}

private fun formatFieldRef(ref: FieldReference): String = "${ref.definingClass}->${ref.name}:${ref.type}"

/**
 * Turns the Vela XMS transport (`Lsr9;` / `Lwp9;`) into a dual-mode shadow proxy when `gnavDirectDelegate != null`:
 * - Strips `ACC_FINAL` on the 4 flow fields so ART API 26+ verifies sharing the Direct transport's live flows.
 * - Adds `public gnavDirectDelegate` pointing to the Direct BLE/SPP transport.
 * - Redirects `send`, `sendTile` (with offline + send-mutex yield guards), and internal `launchWearApp` to Direct SPP.
 */
internal fun patchXiaomiDirectVelaTransportProxy(velaClass: MutableClass, mapSymbols: XiaomiDirectMapSymbols): Boolean {
    val fieldsToUnfinalize = buildSet {
        add(mapSymbols.velaStateFlowFieldName)
        add(mapSymbols.velaReadonlyStateFlowFieldName)
        addAll(mapSymbols.velaSharedFlowFieldNames)
    }
    var unfinalized = 0
    for (field in velaClass.fields) {
        if (field.name in fieldsToUnfinalize) {
            field.accessFlags = field.accessFlags and AccessFlags.FINAL.value.inv()
            unfinalized++
        }
    }
    for (field in velaClass.instanceFields) {
        if (field.name in fieldsToUnfinalize) {
            field.accessFlags = field.accessFlags and AccessFlags.FINAL.value.inv()
        }
    }
    if (unfinalized != fieldsToUnfinalize.size) {
        throw PatchException(
            "Expected to unfinalize ${fieldsToUnfinalize.size} flow fields on ${velaClass.type}, matched $unfinalized",
        )
    }

    addPublicInstanceField(velaClass, GNAV_DIRECT_DELEGATE_FIELD, mapSymbols.directTransportType)

    val delegateFieldRef = "${mapSymbols.velaTransportType}->$GNAV_DIRECT_DELEGATE_FIELD:${mapSymbols.directTransportType}"

    // 1. Redirect general send (`n(ProtocolMessage, Cont)`).
    val sendMethod = velaClass.methods.singleOrNull { m ->
        m.name == mapSymbols.velaSendMethodName &&
            m.parameterTypes.size == 2 &&
            m.parameterTypes[0].toString() == PROTOCOL_MESSAGE_TYPE
    } ?: throw PatchException("Missing ${mapSymbols.velaSendMethodName} on ${velaClass.type}")
    val sendImpl = sendMethod.implementation
        ?: throw PatchException("Missing implementation on ${velaClass.type}->${sendMethod.name}")
    if (sendImpl.registerCount < 6) {
        throw PatchException("Expected >= 6 registers on ${velaClass.type}->${sendMethod.name}, found ${sendImpl.registerCount}")
    }
    sendMethod.addInstructions(
        0,
        """
            move-object/from16 v0, p0
            iget-object v0, v0, $delegateFieldRef
            if-eqz v0, :normal_vela_send
            move-object/from16 v1, p1
            move-object/from16 v2, p2
            invoke-virtual {v0, v1, v2}, ${mapSymbols.directSendMethodRef}
            move-result-object v0
            return-object v0
            :normal_vela_send
            nop
        """.trimIndent(),
    )

    // 2. Redirect MAP_TILE send (`b0` / `X`) with Connected check and non-blocking mutex yield check.
    val sendTileMethod = velaClass.methods.singleOrNull { m ->
        m.name == mapSymbols.velaSendTileMethodName &&
            m.parameterTypes.size == 2 &&
            m.parameterTypes[0].toString() == PROTOCOL_MESSAGE_TYPE
    } ?: throw PatchException("Missing ${mapSymbols.velaSendTileMethodName} on ${velaClass.type}")
    val sendTileImpl = sendTileMethod.implementation
        ?: throw PatchException("Missing implementation on ${velaClass.type}->${sendTileMethod.name}")
    if (sendTileImpl.registerCount < 7) {
        throw PatchException("Expected >= 7 registers on ${velaClass.type}->${sendTileMethod.name}, found ${sendTileImpl.registerCount}")
    }
    sendTileMethod.addInstructions(
        0,
        """
            move-object/from16 v0, p0
            iget-object v0, v0, $delegateFieldRef
            if-eqz v0, :normal_vela_tile
            iget-object v1, v0, ${mapSymbols.directStateFlowFieldRef}
            invoke-virtual {v1}, ${mapSymbols.stateFlowType}->getValue()Ljava/lang/Object;
            move-result-object v1
            sget-object v2, ${mapSymbols.connectedStateFieldRef}
            if-eq v1, v2, :direct_tile_online
            new-instance v1, ${mapSymbols.exceptionType}
            const-string v2, "WATCH_OFFLINE"
            const/4 v3, 0x1
            invoke-direct {v1, v2, v3}, ${mapSymbols.exceptionInitRef}
            new-instance v2, ${mapSymbols.failureType}
            invoke-direct {v2, v1}, ${mapSymbols.failureInitRef}
            return-object v2
            :direct_tile_online
            iget-object v1, v0, ${mapSymbols.directMutexFieldRef}
            invoke-virtual {v1}, ${mapSymbols.mutexIsLockedMethodRef}
            move-result v1
            if-eqz v1, :direct_tile_send
            new-instance v1, ${mapSymbols.exceptionType}
            const-string v2, "VELA_MAP_YIELD"
            const/4 v3, 0x1
            invoke-direct {v1, v2, v3}, ${mapSymbols.exceptionInitRef}
            new-instance v2, ${mapSymbols.failureType}
            invoke-direct {v2, v1}, ${mapSymbols.failureInitRef}
            return-object v2
            :direct_tile_send
            move-object/from16 v1, p1
            move-object/from16 v2, p2
            invoke-virtual {v0, v1, v2}, ${mapSymbols.directSendMethodRef}
            move-result-object v0
            return-object v0
            :normal_vela_tile
            nop
        """.trimIndent(),
    )

    // 3. Redirect internal launchWearApp (`N` / `M`) to Direct SPP `launchWearApp`.
    val launchMethod = velaClass.methods.singleOrNull { m ->
        m.name == mapSymbols.velaLaunchInternalMethodName && m.parameterTypes.size == 2
    } ?: throw PatchException("Missing ${mapSymbols.velaLaunchInternalMethodName} on ${velaClass.type}")
    val launchImpl = launchMethod.implementation
        ?: throw PatchException("Missing implementation on ${velaClass.type}->${launchMethod.name}")
    if (launchImpl.registerCount < 5) {
        throw PatchException("Expected >= 5 registers on ${velaClass.type}->${launchMethod.name}, found ${launchImpl.registerCount}")
    }
    launchMethod.addInstructions(
        0,
        """
            move-object/from16 v0, p0
            iget-object v0, v0, $delegateFieldRef
            if-eqz v0, :normal_vela_launch
            move-object/from16 v1, p2
            invoke-virtual {v0, v1}, ${mapSymbols.directLaunchMethodRef}
            move-result-object v0
            return-object v0
            :normal_vela_launch
            nop
        """.trimIndent(),
    )
    return true
}

/**
 * Adds `gnavMapProxy` + 3 synthetic helpers on the Direct BLE/SPP transport (`Lbj9;` / `Lnh9;`),
 * and hooks its connect (`x`) and send (`n`) success sites so the shadow Vela proxy stays synchronized
 * with live connection timestamps, watch deviceId, and sent `NAVIGATION_UPDATE` metadata.
 */
internal fun patchXiaomiDirectTransportMapHooks(directClass: MutableClass,
    mapSymbols: XiaomiDirectMapSymbols): Boolean {
    val directType = mapSymbols.directTransportType
    val velaType = mapSymbols.velaTransportType
    val proxyFieldRef = "$directType->$GNAV_MAP_PROXY_FIELD:$velaType"
    val delegateFieldRef = "$velaType->$GNAV_DIRECT_DELEGATE_FIELD:$directType"

    addPublicInstanceField(directClass, GNAV_MAP_PROXY_FIELD, velaType, AccessFlags.VOLATILE.value)

    // 1. Add synthetic `gnavGetOrCreateMapProxy()Lv;` with double-checked synchronization.
    val getProxyMethod = createSyntheticMethod(
        definingClass = directType,
        name = GNAV_GET_OR_CREATE_PROXY_METHOD,
        parameterTypes = emptyList(),
        returnType = velaType,
        registerCount = 6,
        smaliBody = """
            iget-object v0, p0, $proxyFieldRef
            if-eqz v0, :sync_create_proxy
            return-object v0
            :sync_create_proxy
            monitor-enter p0
            iget-object v0, p0, $proxyFieldRef
            if-nez v0, :exit_proxy_lock
            new-instance v0, $velaType
            iget-object v1, p0, ${mapSymbols.directContextFieldRef}
            new-instance v2, ${mapSymbols.velaConfigType}
            const-string v3, ""
            invoke-direct {v2, v3}, ${mapSymbols.velaConfigType}-><init>(Ljava/lang/String;)V
            invoke-direct {v0, v1, v2}, $velaType-><init>(Landroid/content/Context;${mapSymbols.velaConfigType})V
            iput-object p0, v0, $delegateFieldRef
            iget-object v1, p0, ${mapSymbols.directStateFlowFieldRef}
            iput-object v1, v0, ${mapSymbols.velaStateFlowFieldRef}
            iget-object v1, p0, ${mapSymbols.directReadonlyStateFlowFieldRef}
            iput-object v1, v0, ${mapSymbols.velaReadonlyStateFlowFieldRef}
            iget-object v1, p0, ${mapSymbols.directSharedFlowFieldRef}
            iput-object v1, v0, ${mapSymbols.velaSharedFlowFieldRefs[0]}
            iput-object v1, v0, ${mapSymbols.velaSharedFlowFieldRefs[1]}
            new-instance v1, ${mapSymbols.hostType}
            const-string v2, "com.xiaomi.wearable"
            const-string v3, "direct"
            const/4 v4, 0x1
            invoke-direct {v1, v2, v3, v4}, ${mapSymbols.hostInitRef}
            iput-object v1, v0, ${mapSymbols.velaHostFieldRef}
            iget-object v1, p0, ${mapSymbols.directProfileFieldRef}
            if-eqz v1, :skip_proxy_did
            iget-object v1, v1, ${mapSymbols.profileDeviceIdFieldRef}
            iput-object v1, v0, ${mapSymbols.velaDeviceIdFieldRef}
            :skip_proxy_did
            iget-object v1, p0, ${mapSymbols.directStateFlowFieldRef}
            invoke-virtual {v1}, ${mapSymbols.stateFlowType}->getValue()Ljava/lang/Object;
            move-result-object v1
            sget-object v2, ${mapSymbols.connectedStateFieldRef}
            if-ne v1, v2, :skip_proxy_ts
            invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J
            move-result-wide v2
            iput-wide v2, v0, ${mapSymbols.velaConnectedAtFieldRef}
            :skip_proxy_ts
            iput-object v0, p0, $proxyFieldRef
            :exit_proxy_lock
            monitor-exit p0
            return-object v0
            :catch_all_proxy
            move-exception v1
            monitor-exit p0
            throw v1
        """.trimIndent(),
    )
    val getProxyImpl = getProxyMethod.implementation!!
    val getProxyInsns = getProxyImpl.instructions.toList()
    val monitorEnterIdx = getProxyInsns.indexOfFirst { it.opcode == Opcode.MONITOR_ENTER }
    val tryEndIdx = getProxyInsns.indexOfFirst { it.opcode == Opcode.MONITOR_EXIT }
    val catchIdx = getProxyInsns.indexOfFirst { it.opcode == Opcode.MOVE_EXCEPTION }
    if (monitorEnterIdx < 0 || tryEndIdx <= monitorEnterIdx + 1 || catchIdx <= tryEndIdx) {
        throw PatchException("Invalid monitor layout in synthetic $directType->$GNAV_GET_OR_CREATE_PROXY_METHOD")
    }
    getProxyImpl.addCatch(getProxyImpl.newLabelForIndex(monitorEnterIdx + 1),
        getProxyImpl.newLabelForIndex(tryEndIdx), getProxyImpl.newLabelForIndex(catchIdx))
    addSyntheticMethodIfAbsent(directClass, getProxyMethod)

    // 2. Add synthetic `gnavOnDirectConnected()V`.
    val onConnectedMethod = createSyntheticMethod(
        definingClass = directType,
        name = GNAV_ON_DIRECT_CONNECTED_METHOD,
        parameterTypes = emptyList(),
        returnType = "V",
        registerCount = 4,
        smaliBody = """
            invoke-virtual {p0}, $directType->$GNAV_GET_OR_CREATE_PROXY_METHOD()$velaType
            move-result-object v0
            invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J
            move-result-wide v1
            iput-wide v1, v0, ${mapSymbols.velaConnectedAtFieldRef}
            iget-object v1, p0, ${mapSymbols.directProfileFieldRef}
            if-eqz v1, :skip_conn_did
            iget-object v1, v1, ${mapSymbols.profileDeviceIdFieldRef}
            iput-object v1, v0, ${mapSymbols.velaDeviceIdFieldRef}
            :skip_conn_did
            return-void
        """.trimIndent(),
    )
    addSyntheticMethodIfAbsent(directClass, onConnectedMethod)

    // 3. Add synthetic `gnavOnDirectSent(ProtocolMessage)V`.
    val onSentMethod = createSyntheticMethod(
        definingClass = directType,
        name = GNAV_ON_DIRECT_SENT_METHOD,
        parameterTypes = listOf(PROTOCOL_MESSAGE_TYPE),
        returnType = "V",
        registerCount = 5,
        smaliBody = """
            invoke-virtual {p0}, $directType->$GNAV_GET_OR_CREATE_PROXY_METHOD()$velaType
            move-result-object v0
            iget-object v1, v0, ${mapSymbols.velaGenAtomicFieldRef}
            invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicLong;->get()J
            move-result-wide v1
            invoke-virtual {v0, p1, v1, v2}, ${mapSymbols.velaRecordNavMethodRef}
            return-void
        """.trimIndent(),
    )
    addSyntheticMethodIfAbsent(directClass, onSentMethod)

    // 4. Hook `direct.connectMethod` (`x`) right after `h.k(null, Connected)`.
    val connectMethod = directClass.methods.singleOrNull { m ->
        m.name == mapSymbols.directConnectMethodName && m.parameterTypes.size == 1
    } ?: throw PatchException("Missing connect method ${mapSymbols.directConnectMethodName} on $directType")
    val connInsns = connectMethod.implementation?.instructions?.toList()
        ?: throw PatchException("Missing implementation on $directType->${connectMethod.name}")
    val connectedReg = connInsns
        .asSequence()
        .filter { it.opcode == Opcode.SGET_OBJECT }
        .firstOrNull { insn ->
            ((insn as? ReferenceInstruction)?.reference as? FieldReference)
                ?.let { formatFieldRef(it) == mapSymbols.connectedStateFieldRef } == true
        }
        ?.let { (it as OneRegisterInstruction).registerA }
        ?: throw PatchException("Missing ${mapSymbols.connectedStateFieldRef} load in $directType->${connectMethod.name}")

    val connectSetIdx = connInsns.indices.singleOrNull { idx ->
        val insn = connInsns[idx]
        if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) {
            return@singleOrNull false
        }
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@singleOrNull false
        if (formatMethodRef(ref) != mapSymbols.stateFlowSetMethodRef) return@singleOrNull false
        val args = extractInvokeRegisters(insn) ?: return@singleOrNull false
        args.size == 3 && args[2] == connectedReg
    } ?: throw PatchException("Expected single Connected StateFlow update in $directType->${connectMethod.name}")

    val connThisReg = ((connectSetIdx - 1) downTo maxOf(0, connectSetIdx - 4))
        .asSequence()
        .filter { connInsns[it].opcode == Opcode.IGET_OBJECT }
        .firstOrNull { idx ->
            ((connInsns[idx] as? ReferenceInstruction)?.reference as? FieldReference)
                ?.let { formatFieldRef(it) == mapSymbols.directStateFlowFieldRef } == true
        }
        ?.let { (connInsns[it] as TwoRegisterInstruction).registerB }
        ?: throw PatchException("Missing direct StateFlow field read before Connected update in $directType->${connectMethod.name}")
    if (connThisReg !in 0 until 16) {
        throw PatchException("Expected receiver register < 16 in $directType->${connectMethod.name}, found v$connThisReg")
    }
    val connectHookIdx = if (connInsns.getOrNull(connectSetIdx + 1)?.opcode == Opcode.MOVE_RESULT) {
        connectSetIdx + 2
    } else {
        connectSetIdx + 1
    }
    connectMethod.addInstruction(connectHookIdx,
        "invoke-virtual {v$connThisReg}, $directType->$GNAV_ON_DIRECT_CONNECTED_METHOD()V")

    // 5. Hook `direct.sendMethod` (`n`) at both success receipt construction sites.
    val sendMethod = directClass.methods.singleOrNull { m ->
        m.name == mapSymbols.directSendMethodName &&
            m.parameterTypes.size == 2 &&
            m.parameterTypes[0].toString() == PROTOCOL_MESSAGE_TYPE
    } ?: throw PatchException("Missing send method ${mapSymbols.directSendMethodName} on $directType")
    val sendImpl = sendMethod.implementation
        ?: throw PatchException("Missing implementation on $directType->${sendMethod.name}")
    val sendInsns = sendImpl.instructions.toList()
    if (AccessFlags.STATIC.isSet(sendMethod.accessFlags)) {
        throw PatchException("Expected non-static send method $directType->${sendMethod.name}")
    }
    val sendParamWordCount = 1 + sendMethod.parameterTypes.sumOf { p ->
        if (p.toString() == "J" || p.toString() == "D") 2 else 1
    }
    val sendParamThisReg = sendImpl.registerCount - sendParamWordCount
    if (sendParamThisReg < 0) {
        throw PatchException("Invalid register count ${sendImpl.registerCount} for $directType->${sendMethod.name}")
    }
    val p0Overwritten = sendInsns.any { insn ->
        insn.opcode.setsRegister() &&
            insn is OneRegisterInstruction &&
            (insn.registerA == sendParamThisReg || (insn.opcode.setsWideRegister() && insn.registerA + 1 == sendParamThisReg))
    }
    if (p0Overwritten) {
        throw PatchException("Receiver register p0 (v$sendParamThisReg) is overwritten in $directType->${sendMethod.name}")
    }

    val successSites = sendInsns.indices.mapNotNull { idx ->
        if (idx == 0 || sendInsns[idx].opcode != Opcode.IGET_OBJECT) return@mapNotNull null
        if (sendInsns[idx - 1].opcode != Opcode.NEW_INSTANCE) return@mapNotNull null
        val fr = (sendInsns[idx] as? ReferenceInstruction)?.reference as? FieldReference ?: return@mapNotNull null
        if (fr.definingClass == PROTOCOL_MESSAGE_TYPE && fr.type == "Ljava/lang/String;") {
            val receiptReg = (sendInsns[idx - 1] as OneRegisterInstruction).registerA
            val msgReg = (sendInsns[idx] as TwoRegisterInstruction).registerB
            Triple(idx - 1, receiptReg, msgReg)
        } else {
            null
        }
    }
    if (successSites.size != 2) {
        throw PatchException("Expected 2 send-success receipt sites in $directType->${sendMethod.name}, found ${successSites.size}")
    }
    for ((insertIdx, receiptReg, msgReg) in successSites.asReversed()) {
        if (receiptReg !in 0 until 16 || msgReg !in 0 until 16 || receiptReg == msgReg) {
            throw PatchException(
                "Invalid send-success registers (receipt=v$receiptReg, msg=v$msgReg) at index $insertIdx in $directType->${sendMethod.name}",
            )
        }
        sendMethod.addInstructions(
            insertIdx,
            """
                move-object/from16 v$receiptReg, p0
                invoke-virtual {v$receiptReg, v$msgReg}, $directType->$GNAV_ON_DIRECT_SENT_METHOD($PROTOCOL_MESSAGE_TYPE)V
            """.trimIndent(),
        )
    }

    return true
}

/**
 * Updates the Xiaomi map controller launcher (`Lat;->L()V`) so Direct BLE/SPP transport instances are
 * unwrapped to their shadow Vela proxy right before `instance-of Lsr9;` / `new Lsf8;`.
 */
internal fun patchXiaomiDirectMapLauncher(launcherMethod: MutableMethod, mapSymbols: XiaomiDirectMapSymbols): Boolean {
    val insns = launcherMethod.implementation?.instructions?.toList()
        ?: throw PatchException("Missing implementation on ${launcherMethod.definingClass}->${launcherMethod.name}")
    val instanceOfIdx = insns.indices.singleOrNull { idx ->
        insns[idx].opcode == Opcode.INSTANCE_OF &&
            ((insns[idx] as? ReferenceInstruction)?.reference as? TypeReference)?.type == mapSymbols.velaTransportType
    } ?: throw PatchException(
        "Expected single instance-of ${mapSymbols.velaTransportType} in ${launcherMethod.definingClass}->${launcherMethod.name}",
    )

    val instInsn = insns[instanceOfIdx] as TwoRegisterInstruction
    val flagReg = instInsn.registerA
    val transportReg = instInsn.registerB
    if (flagReg !in 0 until 16 || transportReg !in 0 until 16 || flagReg == transportReg) {
        throw PatchException(
            "Invalid launcher registers (flag=v$flagReg, transport=v$transportReg) in ${launcherMethod.definingClass}->${launcherMethod.name}",
        )
    }

    launcherMethod.addInstructions(
        instanceOfIdx,
        """
            instance-of v$flagReg, v$transportReg, ${mapSymbols.directTransportType}
            if-eqz v$flagReg, :not_direct_map_transport
            check-cast v$transportReg, ${mapSymbols.directTransportType}
            invoke-virtual {v$transportReg}, ${mapSymbols.directTransportType}->$GNAV_GET_OR_CREATE_PROXY_METHOD()${mapSymbols.velaTransportType}
            move-result-object v$transportReg
            :not_direct_map_transport
            nop
        """.trimIndent(),
    )
    return true
}

/**
 * Updates the Xiaomi map controller (`Lsf8;` / `Loe8;`) so when backed by a Direct BLE/SPP shadow proxy:
 * 1. `q()I` reads cached watch-app version (`b()I`), falling back to 122 while Connected if uncached so
 *    externally-installed `Gnavi` still receives maps while cached `195` enables WIDE tiles automatically.
 * 2. `e(IJ)Z` bypasses the Mi Fitness host snapshot check (`Lbx4;`) and compares `q() >= minVersion`.
 */
internal fun patchXiaomiDirectMapController(controllerMethods: Collection<MutableMethod>,
    mapSymbols: XiaomiDirectMapSymbols): Boolean {
    val controllerType = mapSymbols.mapControllerType
    val velaType = mapSymbols.velaTransportType
    val delegateFieldRef = "$velaType->$GNAV_DIRECT_DELEGATE_FIELD:${mapSymbols.directTransportType}"

    val versionMethod = controllerMethods.singleOrNull { m ->
        m.name == mapSymbols.controllerVersionMethodName && m.parameterTypes.isEmpty() && m.returnType == "I"
    } ?: throw PatchException("Missing ${mapSymbols.controllerVersionMethodName}()I on $controllerType")
    val verImpl = versionMethod.implementation
        ?: throw PatchException("Missing implementation on $controllerType->${versionMethod.name}")
    if (verImpl.registerCount < 3) {
        throw PatchException("Expected >= 3 registers on $controllerType->${versionMethod.name}, found ${verImpl.registerCount}")
    }
    versionMethod.addInstructions(
        0,
        """
            move-object/from16 v0, p0
            iget-object v0, v0, ${mapSymbols.controllerTransportFieldRef}
            iget-object v1, v0, $delegateFieldRef
            if-eqz v1, :normal_watch_ver
            move-object/from16 v1, p0
            invoke-virtual {v1}, $controllerType->${mapSymbols.controllerCachedVersionMethodName}()I
            move-result v1
            if-gtz v1, :return_direct_ver
            iget-object v0, v0, ${mapSymbols.velaStateFlowFieldRef}
            invoke-virtual {v0}, ${mapSymbols.stateFlowType}->getValue()Ljava/lang/Object;
            move-result-object v0
            sget-object v1, ${mapSymbols.connectedStateFieldRef}
            if-eq v0, v1, :direct_ver_fallback
            const/4 v1, 0x0
            return v1
            :direct_ver_fallback
            const/16 v1, $FALLBACK_DIRECT_MAP_WATCH_VERSION
            :return_direct_ver
            return v1
            :normal_watch_ver
            nop
        """.trimIndent(),
    )

    val readyMethod = controllerMethods.singleOrNull { m ->
        m.name == mapSymbols.controllerReadyMethodName &&
            m.parameterTypes.size == 2 &&
            m.parameterTypes[0].toString() == "I" &&
            m.parameterTypes[1].toString() == "J" &&
            m.returnType == "Z"
    } ?: throw PatchException("Missing ${mapSymbols.controllerReadyMethodName}(IJ)Z on $controllerType")
    val readyImpl = readyMethod.implementation
        ?: throw PatchException("Missing implementation on $controllerType->${readyMethod.name}")
    if (readyImpl.registerCount < 6) {
        throw PatchException("Expected >= 6 registers on $controllerType->${readyMethod.name}, found ${readyImpl.registerCount}")
    }
    readyMethod.addInstructions(
        0,
        """
            move-object/from16 v0, p0
            iget-object v1, v0, ${mapSymbols.controllerTransportFieldRef}
            iget-object v1, v1, $delegateFieldRef
            if-eqz v1, :normal_host_ready
            invoke-virtual {v0}, $controllerType->${mapSymbols.controllerVersionMethodName}()I
            move-result v0
            move/from16 v1, p1
            if-lt v0, v1, :direct_ver_too_low
            const/4 v0, 0x1
            return v0
            :direct_ver_too_low
            const/4 v0, 0x0
            return v0
            :normal_host_ready
            nop
        """.trimIndent(),
    )
    return true
}

private fun addPublicInstanceField(targetClass: MutableClass, name: String, type: String, extraAccessFlags: Int = 0) {
    val field = MutableField(
        ImmutableField(
            targetClass.type,
            name,
            type,
            AccessFlags.PUBLIC.value or extraAccessFlags,
            null,
            emptySet(),
            emptySet(),
        ),
    )
    if (targetClass.fields.none { it.name == name }) {
        targetClass.fields.add(field)
    }
    if (targetClass.instanceFields.none { it.name == name }) {
        targetClass.instanceFields.add(field)
    }
}

private fun addSyntheticMethodIfAbsent(targetClass: MutableClass, method: MutableMethod) {
    val targetParams = method.parameterTypes.map { it.toString() }
    if (targetClass.methods.none { it.name == method.name && it.parameterTypes.map { p -> p.toString() } == targetParams }) {
        targetClass.methods.add(method)
    }
}

private fun createSyntheticMethod(definingClass: String, name: String, parameterTypes: List<String>, returnType: String,
    registerCount: Int, smaliBody: String): MutableMethod {
    val method = MutableMethod(
        ImmutableMethod(
            definingClass,
            name,
            parameterTypes.map { ImmutableMethodParameter(it, emptySet(), null) },
            returnType,
            AccessFlags.PUBLIC.value,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(
                registerCount,
                listOf(ImmutableInstruction10x(Opcode.NOP)),
                emptyList(),
                emptyList(),
            ),
        ),
    )
    method.addInstructions(0, smaliBody)
    val lastIdx = method.implementation!!.instructions.lastIndex
    method.removeInstruction(lastIdx)
    return method
}
