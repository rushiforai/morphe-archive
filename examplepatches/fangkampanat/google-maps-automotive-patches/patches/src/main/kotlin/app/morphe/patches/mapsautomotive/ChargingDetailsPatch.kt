package app.morphe.patches.mapsautomotive

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// Charging networks and station details. Four of Google's switches hide features that this build of Maps has; each is read
// once, and the patch passes that read through ChargingDetails (true while the feature is on, else Google's value):
// - networks: the driver chooses charging networks. Read in "switch and the car is electric" (iuf.g in 26.11.300005.E),
//   which the "EV payment filters" row of Maps' Settings asks, found from there. The EV map filters, the search and the
//   route requests ask the same method.
// - stationNetworks: the networks on a station's page (klf.e), read before the class that lists them is made.
// - directions, photos: how to find a charger (lld), asked for in the request for a place and shown on its page. The
//   class that shows them asks Maps' interface of car switches (hih) for each, "switch and there is data".
// Every one of them shows only what Google sends for the station or the country; without data Maps shows nothing.
// Required: a missing anchor, an ambiguity, a second read or an unknown layout fails the patch.

private const val CHARGING_DETAILS = "Lapp/morphe/extension/mapsautomotive/patches/ChargingDetails;"
private const val NETWORKS_ROW = "CAR_SETTINGS_EV_PAYMENT_NETWORKS"
private const val MORE_NETWORKS = "CAR_PLACE_DETAILS_ADDITIONAL_EV_PAYMENT_METHODS_COUNT"
private const val PHOTO_COUNT = "CAR_EVCS_LAST_MILE_GUIDANCE_PHOTOS_COUNT"
// "switch() && photos != null", and "switch() && text != null || showsPhotos()".
private val SHOWS_PHOTOS = listOf(
    Opcode.IGET_OBJECT, Opcode.INVOKE_INTERFACE, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.IGET_OBJECT, Opcode.IF_EQZ,
    Opcode.CONST_4, Opcode.GOTO, Opcode.CONST_4, Opcode.RETURN,
)
private val SHOWS_ANYTHING = listOf(
    Opcode.IGET_OBJECT, Opcode.INVOKE_INTERFACE, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.IGET_OBJECT, Opcode.IF_NEZ,
    Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT, Opcode.IF_NEZ, Opcode.CONST_4, Opcode.GOTO, Opcode.CONST_4, Opcode.RETURN,
)

@Suppress("unused")
val chargingDetailsPatch = bytecodePatch(
    name = "Charging networks and station details",
    description = "Turns on parts of Maps that Google keeps off on some cars: choosing your charging networks " +
        "(EV payment filters in Settings), the networks a station takes, and how to find the charger, with photos. " +
        "Each shows only where Google has the data.",
    default = true,
) {
    compatibleWith(compatibility)
    dependsOn(automotiveMicroGPatch)

    execute {
        val hooks = listOf("networks", "stationNetworks", "directions", "photos")
        hooks.forEach { requireExtensionMethod(CHARGING_DETAILS, it, listOf("Z"), "Z") }
        val networks = networksRead()
        val stationNetworks = stationNetworksRead(networks.field.definingClass)
        val (directions, photos) = findingReads()
        passFlagReads(
            "Charging details",
            listOf(networks, stationNetworks, directions, photos).zip(hooks) { read, hook -> read to "$CHARGING_DETAILS->$hook" }.toMap(),
        )
        IncludedFeatures.features += "charging_details"
    }
}

private fun unknown(message: String): Nothing = throw PatchException("Charging details: $message")
private fun Method.lines(): List<Instruction> = implementation?.instructions?.toList() ?: emptyList()
private fun Instruction.called() = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun Instruction.isLiteral(id: Long) = (this as? NarrowLiteralInstruction)?.narrowLiteral?.toLong() == id
private fun MethodReference.asksSwitch() = returnType == "Z" && parameterTypes.isEmpty()

private fun BytecodePatchContext.mapsMethods(filter: (ClassDef, Method, List<Instruction>) -> Boolean): List<Method> {
    val found = mutableListOf<Method>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/morphe/extension/")) return@classDefForEach
        classDef.methods.filterTo(found) { filter(classDef, it, it.lines()) }
    }
    return found
}

// The Settings row "EV payment filters" shows when a method "Google's switch and the car is electric" says so.
private fun BytecodePatchContext.networksRead(): FlagRead {
    val title = resourceId(ResourceType.STRING, NETWORKS_ROW)
    val rows = mapsMethods { _, _, code -> code.any { it.isLiteral(title) } }
    val rowsMethod = rows.singleOrNull() ?: unknown("expected one method with the $NETWORKS_ROW row, found $rows")
    val code = rowsMethod.lines()
    val asked = code.take(code.indexOfFirst { it.isLiteral(title) }).filter { it.opcode == Opcode.INVOKE_VIRTUAL }
        .mapNotNull { it.called() }.filter { it.asksSwitch() }.distinctBy { "${it.definingClass}->${it.name}" }
    val reads = asked.mapNotNull { call ->
        val method = classDefByOrNull(call.definingClass)?.methods
            ?.singleOrNull { it.name == call.name && it.returnType == "Z" && it.parameterTypes.isEmpty() } ?: return@mapNotNull null
        // "switch && car.isElectric()": the read, then one more question to an interface.
        val read = flagReadOf(method) ?: return@mapNotNull null
        val after = method.lines().drop(read.index + 1)
        read.takeIf { after.any { it.opcode == Opcode.IF_EQZ } && after.count { it.opcode == Opcode.INVOKE_INTERFACE && it.called()?.asksSwitch() == true } == 1 }
    }
    return reads.singleOrNull() ?: unknown("expected one switch for the $NETWORKS_ROW row, found ${reads.map { it.method }}")
}

// The station's page: a switch of the same group, tested at once, before the list of networks is made.
private fun BytecodePatchContext.stationNetworksRead(group: String): FlagRead {
    val more = resourceId(ResourceType.PLURALS, MORE_NETWORKS)
    val lists = mapsMethods { _, method, code -> method.name == "<init>" && code.any { it.isLiteral(more) } }
    val list = lists.singleOrNull() ?: unknown("expected one constructor with $MORE_NETWORKS, found $lists")
    val made = "${list.definingClass}-><init>${list.parameterTypes.joinToString("", "(", ")")}V"
    val pages = mapsMethods { _, _, code -> code.any { memberKey(it) == made } }
    val page = pages.singleOrNull() ?: unknown("expected one page that makes $made, found $pages")
    val code = page.lines()
    val reads = code.indices.mapNotNull { flagReadAt(page, code, it) }.filter { it.field.definingClass == group }
    val read = reads.singleOrNull() ?: unknown("expected one switch of $group in $page, found ${reads.size}")
    val test = code[read.index + 1]
    if (test.opcode != Opcode.IF_EQZ || (test as OneRegisterInstruction).registerA != (code[read.index] as TwoRegisterInstruction).registerA ||
        code.indexOfFirst { memberKey(it) == made } < read.index
    ) {
        unknown("the switch in $page is not tested before the networks")
    }
    return read
}

// How to find a charger: the class with the two "switch and data" methods that also makes the list of photos.
private fun BytecodePatchContext.findingReads(): Pair<FlagRead, FlagRead> {
    val count = resourceId(ResourceType.STRING, PHOTO_COUNT)
    val photoLists = mapsMethods { _, _, code -> code.any { it.isLiteral(count) } }.map { it.definingClass }.toSet()
    class Shows(val type: String, val directions: MethodReference, val photos: MethodReference)
    val shows = mutableListOf<Shows>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/morphe/extension/")) return@classDefForEach
        val asking = classDef.methods.filter { it.returnType == "Z" && it.parameterTypes.isEmpty() && !AccessFlags.STATIC.isSet(it.accessFlags) }
        val any = asking.filter { method -> method.lines().map { it.opcode } == SHOWS_ANYTHING }
        any.forEach { method ->
            val code = method.lines()
            val photos = asking.singleOrNull { it.name == code[6].called()?.name && code[6].called()?.definingClass == classDef.type }
                ?.takeIf { shown -> shown.lines().map { it.opcode } == SHOWS_PHOTOS } ?: return@forEach
            val makesPhotos = classDef.methods.any { maker ->
                maker.name == "<init>" && maker.lines().any { it.opcode == Opcode.INVOKE_DIRECT && it.called()?.definingClass in photoLists }
            }
            val (first, second) = code[1].called()!! to photos.lines()[1].called()!!
            if (makesPhotos && first.asksSwitch() && second.asksSwitch() && first.definingClass == second.definingClass && first.name != second.name) {
                shows += Shows(classDef.type, first, second)
            }
        }
    }
    val show = shows.singleOrNull() ?: unknown("expected one class that shows how to find a charger, found ${shows.map { it.type }}")
    // The request asks the same two switches, so Google sends the data.
    val requests = mapsMethods { classDef, _, code ->
        classDef.type != show.type && code.any { memberKey(it) == switchKey(show.directions) } && code.any { memberKey(it) == switchKey(show.photos) }
    }
    if (requests.size != 1) unknown("expected one request that asks for the text and the photos, found $requests")
    val switches = mutableListOf<ClassDef>()
    classDefForEach { classDef -> if (show.directions.definingClass in classDef.interfaces) switches += classDef }
    val implementation = switches.singleOrNull() ?: unknown("expected one ${show.directions.definingClass}, found ${switches.map { it.type }}")
    fun read(call: MethodReference) = implementation.methods.single { it.name == call.name && it.returnType == "Z" && it.parameterTypes.isEmpty() }
        .let { flagReadOf(it) ?: unknown("$it reads no switch") }
    return read(show.directions) to read(show.photos)
}

private fun switchKey(method: MethodReference) = "${method.definingClass}->${method.name}()Z"
