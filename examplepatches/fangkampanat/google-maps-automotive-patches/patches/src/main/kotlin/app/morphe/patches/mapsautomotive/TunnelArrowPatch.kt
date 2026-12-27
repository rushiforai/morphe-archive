package app.morphe.patches.mapsautomotive

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import java.util.logging.Logger

// Tunnel arrow: no grey arrow, no "Searching for GPS..." and no "GPS signal lost" while the car's speed reaches Maps
// (WheelSpeed, patch "BYD motion sensors"), for up to 3 minutes after the last good fix. Maps decides all three from
// one location state (noc in 26.11.300005.E: a good fix within 1 min, none for 10 s, a third flag). Its location
// pipeline works the flags out in one check (ntd.l()), at every location input and every lackOfGps timer tick, and
// passes them to one method (ntd.g(ZZZ)V) that creates and posts a new state only when the flags differ from the last
// one. The check starts with TunnelArrow.tick, and at the start of the state method the first two flags pass through
// TunnelArrow, which decides (with the 3-minute cap) only right after a tick on the same thread: the pipeline's stop
// also calls the state method ("no fix"), and that state passes unchanged.
// The state class is found by structure (from PR #27): a (boolean, boolean, boolean) constructor in a class with two
// static Duration fields and exactly three boolean instance fields. The state method is the one instance (ZZZ)V method
// of another class that creates it; the check is the one method of that class that calls it once and reads both of
// the state's Durations, and no branch may lead to its first instruction.

private const val TUNNEL_ARROW = "Lapp/morphe/extension/mapsautomotive/patches/TunnelArrow;"
private val tunnelArrowLogger = Logger.getLogger("app.morphe.patches.mapsautomotive.TunnelArrowPatch")

@Suppress("unused")
val tunnelArrowPatch = bytecodePatch(
    name = "Tunnel arrow",
    description = "In tunnels, keeps the arrow normal (no grey arrow, no \"Searching for GPS\") for up to 3 minutes while " +
        "Maps gets the car's speed from BYD motion sensors. A switch in the Position and arrow row in Settings.",
    default = true,
) {
    compatibleWith(compatibility)
    dependsOn(automotiveMicroGPatch)

    execute {
        requireExtensionMethod(TUNNEL_ARROW, "tick", listOf(), "V")
        requireExtensionMethod(TUNNEL_ARROW, "recentFix", listOf("Z", "Z"), "Z")
        requireExtensionMethod(TUNNEL_ARROW, "noFix10s", listOf("Z"), "Z")
        val state = locationStateClass()
        val update = locationStateUpdate(state.type)
        val check = locationStateCheck(state, update)
        mutableMethodOf(check).addInstructions(0, "invoke-static { }, $TUNNEL_ARROW->tick()V")
        mutableMethodOf(update).addInstructions(
            0,
            """
                invoke-static/range { p1 .. p2 }, $TUNNEL_ARROW->recentFix(ZZ)Z
                move-result p1
                invoke-static/range { p2 .. p2 }, $TUNNEL_ARROW->noFix10s(Z)Z
                move-result p2
            """,
        )
        IncludedFeatures.features += "tunnel_arrow"
        addPositionArrowRow()
        tunnelArrowLogger.info(
            "Tunnel arrow: state ${state.type}, update ${update.definingClass}->${update.name}, check ${check.name}",
        )
    }
}

// The check: the one method of the state method's class that calls the state method once and reads both of the
// state's static Durations (ntd.l() in 26.11.300005.E). An instance void method whose first instruction no branch
// reaches, so every run of it passes the tick inserted there.
internal fun BytecodePatchContext.locationStateCheck(state: ClassDef, update: Method): Method {
    val owner = classDefByOrNull(update.definingClass)
        ?: throw PatchException("Tunnel arrow: no class ${update.definingClass}")
    val durations = state.staticFields.filter { it.type.endsWith("/time/Duration;") }
        .map { "${it.definingClass}->${it.name}:${it.type}" }.toSet()
    if (durations.size != 2) throw PatchException("Tunnel arrow: expected two Durations in ${state.type}, found $durations")
    val updateKey = "${update.definingClass}->${update.name}(ZZZ)V"
    val found = owner.methods.filter { method ->
        val code = method.implementation?.instructions?.toList() ?: return@filter false
        val calls = code.count { instruction ->
            val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            ref != null && "${ref.definingClass}->${ref.name}(${ref.parameterTypes.joinToString("")})${ref.returnType}" == updateKey
        }
        val reads = code.mapNotNull { instruction ->
            if (instruction.opcode != Opcode.SGET_OBJECT) return@mapNotNull null
            ((instruction as ReferenceInstruction).reference as FieldReference).let { "${it.definingClass}->${it.name}:${it.type}" }
        }.toSet()
        calls == 1 && reads.containsAll(durations)
    }
    val check = found.singleOrNull()
        ?: throw PatchException("Tunnel arrow: expected one location check in ${owner.type}, found ${found.joinToString { it.name }}")
    if (AccessFlags.STATIC.isSet(check.accessFlags) || check.returnType != "V") {
        throw PatchException("Tunnel arrow: the location check ${owner.type}->${check.name} is not an instance void method")
    }
    val code = check.implementation!!.instructions.toList()
    val addresses = IntArray(code.size)
    var address = 0
    code.forEachIndexed { i, instruction ->
        addresses[i] = address
        address += instruction.codeUnits
    }
    val indexAt = code.indices.associateBy { addresses[it] }
    val toStart = code.indices.any { i ->
        val instruction = code[i] as? OffsetInstruction ?: return@any false
        val target = addresses[i] + instruction.codeOffset
        if (instruction.opcode == Opcode.PACKED_SWITCH || instruction.opcode == Opcode.SPARSE_SWITCH) {
            val payload = indexAt[target]?.let { code[it] } as? SwitchPayload
                ?: throw PatchException("Tunnel arrow: no switch payload at $target in ${owner.type}->${check.name}")
            payload.switchElements.any { addresses[i] + it.offset == 0 }
        } else {
            target == 0
        }
    } || check.implementation!!.tryBlocks.any { block -> block.exceptionHandlers.any { it.handlerCodeAddress == 0 } }
    if (toStart) throw PatchException("Tunnel arrow: a branch leads to the start of ${owner.type}->${check.name}")
    return check
}

internal fun BytecodePatchContext.locationStateClass(): ClassDef {
    val found = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/morphe/")) return@classDefForEach
        val durations = classDef.staticFields.count { it.type == "Lj\$/time/Duration;" || it.type == "Ljava/time/Duration;" }
        if (durations != 2) return@classDefForEach
        if (classDef.instanceFields.count() != 3 || classDef.instanceFields.any { it.type != "Z" }) return@classDefForEach
        if (classDef.methods.any { it.name == "<init>" && it.parameterTypes.map { p -> p.toString() } == listOf("Z", "Z", "Z") }) {
            found += classDef
        }
    }
    return found.singleOrNull()
        ?: throw PatchException("Tunnel arrow: expected one location state class, found ${found.joinToString { it.type }}")
}

// The one instance method (ZZZ)V that creates the state (new-instance and its (ZZZ) constructor).
internal fun BytecodePatchContext.locationStateUpdate(stateType: String): Method {
    val found = mutableListOf<Method>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/morphe/") || classDef.type == stateType) return@classDefForEach
        classDef.methods.forEach { method ->
            val code = method.implementation?.instructions?.toList() ?: return@forEach
            val creates = code.any {
                it.opcode == Opcode.NEW_INSTANCE && ((it as ReferenceInstruction).reference as TypeReference).type == stateType
            }
            if (!creates) return@forEach
            val constructs = code.any {
                val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
                it.opcode == Opcode.INVOKE_DIRECT && ref != null && ref.definingClass == stateType && ref.name == "<init>" &&
                    ref.parameterTypes.map { p -> p.toString() } == listOf("Z", "Z", "Z")
            }
            if (!constructs) return@forEach
            if (AccessFlags.STATIC.isSet(method.accessFlags) || method.returnType != "V" ||
                method.parameterTypes.map { it.toString() } != listOf("Z", "Z", "Z")
            ) {
                throw PatchException("Tunnel arrow: ${method.definingClass}->${method.name} creates the state but is not an instance (ZZZ)V method")
            }
            found += method
        }
    }
    return found.singleOrNull()
        ?: throw PatchException("Tunnel arrow: expected one method that creates the state, found ${found.joinToString { "${it.definingClass}->${it.name}" }}")
}
