package app.mapsvoice.patches.maps.byd

import app.mapsvoice.patches.maps.isMapsCode
import app.mapsvoice.patches.maps.key
import app.mapsvoice.patches.maps.methodRef
import app.mapsvoice.patches.maps.mutable
import app.mapsvoice.patches.maps.registerList
import app.mapsvoice.patches.maps.stringRef
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import java.util.logging.Logger

// The car's battery for Maps' own electric-car planner (EnergyFeed in the extension).
//
// The Automotive build plans for an electric car only when the car maker gives it an energy model: Maps' listener reads
// content://google_maps_energy/model (holding android.car.permission.CAR_ENERGY) and attaches the model to its routes. A
// BYD head unit has no such provider and Maps sees no electric car, so the planner never starts. These hooks connect it
// to EnergyFeed; each passes Maps' value through and gets Maps' own back while BYD Settings → EV/Hybrid is Off:
// - start: Maps' Application.attachBaseContext gives EnergyFeed the context, before any of Maps' code runs; the choice is
//   made there, once, so every hook below agrees for the whole process;
// - the car: Maps wraps its vehicle in its demo electric car when the demo_ev_connector_types setting is set. Every read
//   of that setting in Maps passes through EnergyFeed.connectorTypes;
// - the listener: the one method naming both google_maps_energy and CAR_ENERGY builds it, when its boolean parameter
//   says so. That parameter (at the method's start), the authority and the permission pass through EnergyFeed;
// - providers: Maps looks providers up among system apps only. Every resolveContentProvider call in Maps goes through
//   EnergyFeed.resolveProvider, which changes only the lookup of this app's own authority;
// - the read: the listener's read (the method logging "OEM ContentProvider returned null InputStream") opens the URI
//   through Maps' resolver, which refuses Maps' own package; for this app's URI EnergyFeed gives the stream instead.
// Places are found by the fixed names Maps itself uses. Nothing found, or found twice, fails the patch.

internal const val ENERGY_FEED = "Lapp/mapsvoice/extension/maps/byd/EnergyFeed;"
internal const val ENERGY_PROVIDER = "app.mapsvoice.extension.maps.byd.EnergyModelProvider"
/** After Maps' package name, as Live card: Now playing names its provider: must match EnergyFeed.AUTHORITY_SUFFIX. */
internal const val ENERGY_AUTHORITY_SUFFIX = ".mapsvoice.byd.energy"

private const val CONNECTORS_KEY = "demo_ev_connector_types"
private const val ENERGY_AUTHORITY_MAPS = "google_maps_energy"
private const val ENERGY_PERMISSION = "android.car.permission.CAR_ENERGY"
private const val NULL_STREAM_LOG = "OEM ContentProvider returned null InputStream"
private const val STRING = "Ljava/lang/String;"
private const val CONTEXT = "Landroid/content/Context;"
private const val URI = "Landroid/net/Uri;"
private const val INPUT_STREAM = "Ljava/io/InputStream;"
private const val PACKAGE_MANAGER = "Landroid/content/pm/PackageManager;"
private const val PROVIDER_INFO = "Landroid/content/pm/ProviderInfo;"
private const val RESOLVE_PROVIDER = "$PACKAGE_MANAGER->resolveContentProvider(${STRING}I)$PROVIDER_INFO"

private val logger = Logger.getLogger("app.mapsvoice.patches.maps.byd.EnergyFeedHooks")

private typealias Site = Pair<ClassDef, Method>

/** What one pass over Maps' code found. */
private class Found {
    val settingInits = mutableListOf<Site>()
    val listenerFactories = mutableListOf<Site>()
    val reads = mutableListOf<Site>()
    val lookups = mutableListOf<Pair<Site, Int>>()
}

private fun Site.code() = second.implementation!!.instructions.toList()

private fun Site.mutable() = mutable(first, second)

private fun Instruction.writes(register: Int) =
    opcode.setsRegister() && (this as? OneRegisterInstruction)?.registerA.let {
        it == register || (opcode.setsWideRegister() && it != null && it + 1 == register)
    }

/** Smali for calling [target] with the same registers [call] uses. */
private fun sameRegisters(call: Instruction, target: String): String {
    val registers = call.registerList()
    return if (call is RegisterRangeInstruction) {
        "invoke-static/range { v${registers.first()} .. v${registers.last()} }, $target"
    } else {
        "invoke-static { ${registers.joinToString(", ") { "v$it" }} }, $target"
    }
}

internal fun feedEnergyModel(applicationClass: String) {
    val found = Found()
    classDefForEach { classDef ->
        if (!isMapsCode(classDef.type)) return@classDefForEach
        classDef.methods.forEach { method ->
            val code = method.implementation?.instructions?.toList() ?: return@forEach
            val strings = code.mapNotNull { it.stringRef() }.toSet()
            val site = classDef to method
            if (method.name == "<clinit>" && CONNECTORS_KEY in strings) found.settingInits += site
            if (ENERGY_AUTHORITY_MAPS in strings && ENERGY_PERMISSION in strings) found.listenerFactories += site
            if (NULL_STREAM_LOG in strings) found.reads += site
            code.forEachIndexed { index, instruction ->
                if (instruction.opcode in setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE) &&
                    instruction.methodRef()?.key() == RESOLVE_PROVIDER
                ) {
                    found.lookups += site to index
                }
            }
        }
    }
    giveContext(applicationClass)
    declareElectricCar(found)
    redirectListener(found)
    acceptOwnProvider(found)
    readOwnModel(found)
}

// Application.attachBaseContext (Maps' Application or the nearest class above it that has one): EnergyFeed.attach first.
private fun giveContext(applicationClass: String) {
    var type: String? = applicationClass
    while (type != null) {
        val def = classDefByOrNull(type) ?: break
        if (def.methods.any { it.isAttachBaseContext() && it.implementation != null }) {
            mutableClassDefBy(type).methods.single { it.isAttachBaseContext() }
                .addInstructions(0, "invoke-static { p1 }, $ENERGY_FEED->attach($CONTEXT)V")
            logger.info("Energy feed: start in $type->attachBaseContext")
            return
        }
        type = def.superclass
    }
    throw PatchException("Energy feed: no attachBaseContext in Maps' code above $applicationClass")
}

private fun Method.isAttachBaseContext() = name == "attachBaseContext" && returnType == "V" &&
    parameterTypes.map(CharSequence::toString) == listOf(CONTEXT)

// The setting is a static field set in a <clinit> right after its name: const-string, new Setting(...), sput-object.
// Every read is: sget-object that field, a String getter called with it, move-result-object; the result is filtered.
private fun declareElectricCar(found: Found) {
    val fields = found.settingInits.flatMap { site ->
        val code = site.code()
        code.indices.filter { code[it].stringRef() == CONNECTORS_KEY }.mapNotNull { at ->
            code.subList(at + 1, minOf(code.size, at + 7)).firstOrNull { it.opcode == Opcode.SPUT_OBJECT }
                ?.let { (it as? ReferenceInstruction)?.reference as? FieldReference }
        }
    }.distinctBy { "${it.definingClass}->${it.name}" }
    val field = fields.singleOrNull() ?: throw PatchException("Expected one $CONNECTORS_KEY setting, found $fields")

    val reads = mutableMapOf<Site, MutableList<Int>>()
    classDefForEach { classDef ->
        if (!isMapsCode(classDef.type)) return@classDefForEach
        classDef.methods.forEach { method ->
            val code = method.implementation?.instructions?.toList() ?: return@forEach
            code.forEachIndexed { at, instruction ->
                val read = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                if (instruction.opcode != Opcode.SGET_OBJECT || read?.definingClass != field.definingClass ||
                    read.name != field.name
                ) {
                    return@forEachIndexed
                }
                val register = (instruction as OneRegisterInstruction).registerA
                val end = minOf(code.size - 1, at + 6)
                for (i in at + 1 until end) {
                    val call = code[i]
                    if (call.methodRef()?.returnType == STRING && register in call.registerList() &&
                        code[i + 1].opcode == Opcode.MOVE_RESULT_OBJECT
                    ) {
                        reads.getOrPut(classDef to method) { mutableListOf() } += i + 1
                        break
                    }
                    if (call.writes(register) || call.methodRef() != null) break
                }
            }
        }
    }
    if (reads.isEmpty()) throw PatchException("No read of the $CONNECTORS_KEY setting found")
    reads.forEach { (site, results) ->
        val method = site.mutable()
        results.sortedDescending().forEach { result ->
            val register = (method.instructions[result] as OneRegisterInstruction).registerA
            method.addInstructions(
                result + 1,
                """
                    invoke-static/range { v$register .. v$register }, $ENERGY_FEED->connectorTypes($STRING)$STRING
                    move-result-object v$register
                """.trimIndent(),
            )
        }
    }
    logger.info("Energy feed: $CONNECTORS_KEY ($field) read in ${reads.keys.joinToString { "${it.first.type}->${it.second.name}" }}")
}

private fun redirectListener(found: Found) {
    val site = found.listenerFactories.singleOrNull()
        ?: throw PatchException("Expected one energy-model listener factory, found ${found.listenerFactories.size}")
    val (classDef, method) = site
    val code = site.code()
    fun one(value: String) = code.indices.singleOrNull { code[it].stringRef() == value }
        ?: throw PatchException("Expected one '$value' in $method")
    val filters = listOf(one(ENERGY_PERMISSION) to "energyPermission", one(ENERGY_AUTHORITY_MAPS) to "energyAuthority")

    // The one boolean parameter: its register at the method's start.
    val types = method.parameterTypes.map(CharSequence::toString)
    val index = types.indices.singleOrNull { types[it] == "Z" } ?: throw PatchException("Expected one boolean parameter in $method")
    val instance = if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1
    val sizes = types.map { if (it == "J" || it == "D") 2 else 1 }
    val first = method.implementation!!.registerCount - sizes.sum() - instance
    val switch = first + instance + sizes.take(index).sum()

    val m = mutable(classDef, method)
    filters.sortedByDescending { it.first }.forEach { (at, name) ->
        val register = (code[at] as OneRegisterInstruction).registerA
        m.addInstructions(
            at + 1,
            """
                invoke-static/range { v$register .. v$register }, $ENERGY_FEED->$name($STRING)$STRING
                move-result-object v$register
            """.trimIndent(),
        )
    }
    m.addInstructions(
        0,
        """
            invoke-static/range { v$switch .. v$switch }, $ENERGY_FEED->energyListener(Z)Z
            move-result v$switch
        """.trimIndent(),
    )
    logger.info("Energy feed: listener factory $method (switch v$switch)")
}

private fun acceptOwnProvider(found: Found) {
    if (found.lookups.isEmpty()) throw PatchException("No provider lookup in Maps")
    found.lookups.groupBy({ it.first }, { it.second }).forEach { (site, indices) ->
        val code = site.code()
        val m = site.mutable()
        indices.forEach { at ->
            m.replaceInstruction(at, sameRegisters(code[at], "$ENERGY_FEED->resolveProvider($PACKAGE_MANAGER${STRING}I)$PROVIDER_INFO"))
        }
    }
    logger.info("Energy feed: ${found.lookups.size} provider lookups go through EnergyFeed.resolveProvider")
}

private fun readOwnModel(found: Found) {
    val site = found.reads.singleOrNull() ?: throw PatchException("Expected one energy-model read, found ${found.reads.size}")
    val code = site.code()
    val open = code.indices.singleOrNull { i ->
        code[i].opcode in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE) && code[i].methodRef()?.let {
            it.returnType == INPUT_STREAM && it.parameterTypes.map(CharSequence::toString).take(2) == listOf(CONTEXT, URI)
        } == true
    } ?: throw PatchException("Expected one stream open in ${site.second}")
    val arguments = code[open].registerList()
    val uri = arguments[1]
    val result = code.getOrNull(open + 1) as? OneRegisterInstruction
    if (result == null || code[open + 1].opcode != Opcode.MOVE_RESULT_OBJECT || open + 2 >= code.size) {
        throw PatchException("Unexpected stream open in ${site.second} at $open")
    }
    val stream = result.registerA

    val m = site.mutable()
    val flag = m.getFreeRegisterProvider(open, 1, *(arguments + stream).toIntArray()).getFreeRegister4Bit()
    val instructions = m.instructions
    m.addInstructionsWithLabels(
        open,
        """
            invoke-static/range { v$uri .. v$uri }, $ENERGY_FEED->ownsEnergyModel($URI)Z
            move-result v$flag
            if-eqz v$flag, :maps_open
            invoke-static/range { v$uri .. v$uri }, $ENERGY_FEED->openEnergyModel($URI)$INPUT_STREAM
            move-result-object v$stream
            goto :opened
        """.trimIndent(),
        ExternalLabel("maps_open", instructions[open]),
        ExternalLabel("opened", instructions[open + 2]),
    )
    logger.info("Energy feed: model read in ${site.second} (open at $open)")
}
