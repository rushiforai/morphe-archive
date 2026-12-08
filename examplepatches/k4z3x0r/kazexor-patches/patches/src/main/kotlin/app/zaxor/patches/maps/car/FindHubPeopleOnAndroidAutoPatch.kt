package app.zaxor.patches.maps.car

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.applicationStartHookPatch
import app.zaxor.patches.maps.ui.ownExtensionClass
import app.zaxor.patches.maps.ui.sharedExtensionPatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val EXT = "Lapp/danielthemaniel/patches/googlemaps/extension/FindHubOnCar;"
private const val OBJECT = "Ljava/lang/Object;"
private const val STRING = "Ljava/lang/String;"
private const val LIST = "Ljava/util/List;"
private const val IMMUTABLE_LIST = "Lcom/google/common/collect/ImmutableList;"
private const val CAR_LABELS_TRACE = "MapManager.onCreate() - personal place labels"
private const val GENERATOR_TRACE = "PersonalPlaceLabelGenerator.onUpdateLabels"

private class LocationSharingBuild(
    val name: String,
    val store: String,
    val storeValue: String,
    val optional: String,
    val account: String,
    val peopleState: String,
    val shownPeople: String,
    val share: String,
    val person: String,
    val personId: String,
    val locator: String,
    val location: String,
    val updater: String,
    val featureId: String,
    val latLng: String,
)

private val LOCATION_SHARING_BUILDS = listOf(
    LocationSharingBuild(
        "26.49.00.1032234246", store = "Lakhl;", storeValue = "Lakjw;", optional = "Lbwsl;", account = "Layzp;",
        peopleState = "Lakhf;", shownPeople = "Lakhb;", share = "Lakch;", person = "Lakcu;", personId = "Lakcf;",
        locator = "Lakfg;", location = "Lcefu;", updater = "Lakjh;", featureId = "Lbkal;", latLng = "Lbkas;",
    ),
    LocationSharingBuild(
        "26.47.00.1022347503", store = "Lakdg;", storeValue = "Lakfr;", optional = "Lbwqd;", account = "Layuh;",
        peopleState = "Lakcz;", shownPeople = "Lakcv;", share = "Lajyf;", person = "Lajyr;", personId = "Lajyd;",
        locator = "Lakba;", location = "Lcecd;", updater = "Lakfd;", featureId = "Lbjvy;", latLng = "Lbjwf;",
    ),
    LocationSharingBuild(
        "26.44.06.1006895251", store = "Lajro;", storeValue = "Lajtx;", optional = "Lbwgj;", account = "Layje;",
        peopleState = "Lajrh;", shownPeople = "Lajrc;", share = "Lajml;", person = "Lajmy;", personId = "Lajmj;",
        locator = "Lajpi;", location = "Lcdrm;", updater = "Lajtj;", featureId = "Lbjow;", latLng = "Lbjpd;",
    ),
)

/**
 * Draws the people sharing their location with you (Find Hub / location sharing) on the Android Auto
 * map with their profile photos, and optionally keeps them on the phone map during navigation when
 * combined with "Show all map icons while navigating". Opt-in (default = false).
 * Based on Dan1elTheMan1el/Morphe-Patches (GPL-3.0).
 */
@Suppress("unused")
val findHubPeopleOnCarPatch = bytecodePatch(
    name = "Find Hub people on Android Auto",
    description = "Optional: shows people sharing their location with you (Find Hub) on the Android Auto map " +
        "with high-res profile photo pins (for signed-in / microG builds).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, activityContextHookPatch, applicationStartHookPatch)

    val photoPinSize by intOption(
        key = "photoPinSize",
        default = 160,
        values = mapOf(
            "Maps' own (80 px)" to 80,
            "Medium (120 px)" to 120,
            "Large (160 px)" to 160,
            "Extra large (240 px)" to 240,
        ),
        title = "Photo pin size",
        description = "Pixel size Maps requests when loading profile and saved-list photo pins.",
        required = true,
    )

    execute {
        val b = selectLocationSharingBuild()
        checkLocationSharingAbi(b)
        val labels = resolveLabelGenerator()
        hookLocationSharing(b)
        hookCarController(labels)
        hookGenerator(labels)
        writeFindHubBridges(b, labels, resolvePlaceItems(b))
        resizePhotoPins(photoPinSize ?: 160)
    }
}

private fun Instruction.fhRef() = (this as? ReferenceInstruction)?.reference
private fun fhParams(m: Method) = m.parameterTypes.map(CharSequence::toString)
private fun isInstance(flags: Int) = !AccessFlags.STATIC.isSet(flags)
private fun publicFlags(flags: Int) =
    flags and (AccessFlags.PRIVATE.value or AccessFlags.PROTECTED.value).inv() or AccessFlags.PUBLIC.value

private fun BytecodePatchContext.openClass(
    type: String,
    methods: Set<String> = emptySet(),
    fields: Set<String> = emptySet(),
) {
    val c = mutableClassDefBy(type)
    c.accessFlags = publicFlags(c.accessFlags)
    c.methods.filter { it.name in methods }.forEach {
        if (AccessFlags.PRIVATE.isSet(it.accessFlags)) throw PatchException("$type->${it.name} is private")
        it.accessFlags = publicFlags(it.accessFlags)
    }
    c.fields.filter { it.name in fields }.forEach { it.accessFlags = publicFlags(it.accessFlags) }
}

private fun BytecodePatchContext.requireMethodSig(type: String, name: String, parameters: List<String>, returnType: String) {
    val c = classDefByOrNull(type) ?: throw PatchException("$type not found")
    if (c.methods.none { it.name == name && fhParams(it) == parameters && it.returnType == returnType }) {
        throw PatchException("$type->$name(${parameters.joinToString("")})$returnType not found")
    }
}

private fun BytecodePatchContext.requireFieldSig(type: String, name: String, fieldType: String) {
    val c = classDefByOrNull(type) ?: throw PatchException("$type not found")
    if (c.fields.none { it.name == name && it.type == fieldType }) {
        throw PatchException("$type->$name:$fieldType not found")
    }
}

private fun MutableMethod.beforeReturns(smali: String) {
    val returns = implementation!!.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
    if (returns.isEmpty()) throw PatchException("$definingClass->$name has no return-void")
    returns.sortedDescending().forEach { addInstructions(it, smali) }
}

private fun BytecodePatchContext.selectLocationSharingBuild(): LocationSharingBuild {
    fun matches(b: LocationSharingBuild): Boolean {
        val updater = classDefByOrNull(b.updater) ?: return false
        val share = classDefByOrNull(b.share) ?: return false
        val locator = classDefByOrNull(b.locator) ?: return false
        return updater.fields.any { it.name == "q" && it.type == "I" } &&
            updater.fields.any { it.name == "s" && it.type == b.account } &&
            share.fields.any { it.name == "a" && it.type == b.person } &&
            locator.methods.any { it.name == "a" && fhParams(it) == listOf(b.share, "J") && it.returnType == b.optional }
    }
    return LOCATION_SHARING_BUILDS.firstOrNull(::matches)
        ?: throw PatchException("Find Hub: unsupported Maps build (supported: ${LOCATION_SHARING_BUILDS.joinToString { it.name }})")
}

private fun BytecodePatchContext.classDefWithStrings(vararg strings: String): ClassDef {
    val found = mutableListOf<ClassDef>()
    classDefForEach { c ->
        if (ownExtensionClass(c.type)) return@classDefForEach
        val all = c.methods.flatMap { m ->
            m.implementation?.instructions?.mapNotNull { (it.fhRef() as? StringReference)?.string } ?: emptyList()
        }.toSet()
        if (strings.all { it in all }) found += c
    }
    return found.singleOrNull()
        ?: throw PatchException("expected one class with ${strings.toList()}, found ${found.map { it.type }}")
}

private fun BytecodePatchContext.checkLocationSharingAbi(b: LocationSharingBuild) {
    requireMethodSig(b.store, "f", listOf(b.optional, b.storeValue), "V")
    requireMethodSig(b.optional, "i", emptyList(), "Z")
    requireMethodSig(b.optional, "d", emptyList(), OBJECT)
    requireMethodSig(b.peopleState, "d", emptyList(), IMMUTABLE_LIST)
    requireFieldSig(b.shownPeople, "c", IMMUTABLE_LIST)
    requireFieldSig(b.share, "a", b.person)
    requireFieldSig(b.person, "a", b.personId)
    for (f in listOf("b", "c", "d", "e")) requireFieldSig(b.person, f, b.optional)
    requireMethodSig(b.locator, "a", listOf(b.share, "J"), b.optional)
    requireFieldSig(b.location, "c", "D")
    requireFieldSig(b.location, "d", "D")
    requireFieldSig(b.updater, "q", "I")
    requireFieldSig(b.updater, "s", b.account)
    requireMethodSig(b.updater, "b", listOf(b.account, "Z"), "Lcom/google/common/util/concurrent/ListenableFuture;")
    requireMethodSig(b.featureId, "<init>", listOf("J", "J"), "V")
    requireMethodSig(b.latLng, "<init>", listOf("D", "D"), "V")

    val card = classDefWithStrings("Expected profile to have a display name.", "Expected profile to have a display email.")
    val cardInit = card.methods.single { it.name == "<init>" }
    val read = cardInit.implementation!!.instructions.mapNotNull {
        (it.fhRef() as? FieldReference)?.takeIf { f -> f.definingClass == b.person }?.name
    }
    if (read.firstOrNull() != "b" || "d" !in read || "e" !in read) {
        throw PatchException("${b.person}'s name/photo fields moved (profile card reads $read)")
    }
}

private fun BytecodePatchContext.hookLocationSharing(b: LocationSharingBuild) {
    openClass(b.store, methods = setOf("f"))
    openClass(b.peopleState, methods = setOf("d"))
    openClass(b.shownPeople, fields = setOf("c"))
    openClass(b.share, fields = setOf("a"))
    openClass(b.person, fields = setOf("a", "b", "c", "d"))
    openClass(b.optional, methods = setOf("i", "d"))
    openClass(b.locator, methods = setOf("a"))
    openClass(b.location, fields = setOf("c", "d"))
    openClass(b.updater, methods = setOf("b"), fields = setOf("q", "s"))
    openClass(b.featureId)
    openClass(b.latLng)

    mutableClassDefBy(b.store).methods.single { it.name == "f" && fhParams(it) == listOf(b.optional, b.storeValue) }
        .addInstructions(0, "invoke-static/range { p2 .. p2 }, $EXT->stored($OBJECT)V")

    mutableClassDefBy(b.updater).methods.filter { it.name == "<init>" }
        .ifEmpty { throw PatchException("${b.updater} has no constructor") }
        .forEach { it.beforeReturns("invoke-static/range { p0 .. p0 }, $EXT->updater($OBJECT)V") }
}

internal class PersonalPlaceLabels(
    val generator: String,
    val setter: String,
    val switch: String,
    val changed: String,
    val owner: String,
    val ownerHolder: String,
    val ownerGenerator: String,
    val accountPlaces: String,
    val controller: String,
    val controllerHolder: FieldReference,
    val controllerToggle: String,
)

internal fun BytecodePatchContext.resolveLabelGenerator(): PersonalPlaceLabels {
    val generators = mutableListOf<String>()
    classDefForEach { c ->
        if (ownExtensionClass(c.type)) return@classDefForEach
        if (c.methods.any { m ->
                m.implementation?.instructions?.any { (it.fhRef() as? StringReference)?.string == GENERATOR_TRACE } == true
            }
        ) generators += c.type
    }
    val generatorType = generators.singleOrNull()
        ?: throw PatchException("expected one personal place label generator, found $generators")
    val generator = mutableClassDefBy(generatorType)
    generator.accessFlags = publicFlags(generator.accessFlags)

    val setter = generator.methods.singleOrNull { it.returnType == "V" && fhParams(it) == listOf(IMMUTABLE_LIST) }
        ?: throw PatchException("$generatorType has no single place setter")
    val switch = generator.methods.singleOrNull { it.returnType == "Z" && fhParams(it) == listOf("Z") }
        ?: throw PatchException("$generatorType has no single on/off switch")

    val ownerType = generator.methods.filter { it.name == "<init>" }.singleOrNull()?.let { fhParams(it) }?.singleOrNull()
        ?.takeIf { it.startsWith("L") }
        ?: throw PatchException("$generatorType's constructor no longer takes its owner alone")
    val ownerHolder = generator.fields.singleOrNull { isInstance(it.accessFlags) && it.type == ownerType }
        ?: throw PatchException("$generatorType keeps no single $ownerType")
    ownerHolder.accessFlags = publicFlags(ownerHolder.accessFlags)
    val owner = mutableClassDefBy(ownerType)
    owner.accessFlags = publicFlags(owner.accessFlags)
    val ownerGenerator = owner.fields.singleOrNull { isInstance(it.accessFlags) && it.type == generatorType }
        ?: throw PatchException("$ownerType keeps no single $generatorType")
    val accountPlaces = owner.fields.singleOrNull { isInstance(it.accessFlags) && it.type == IMMUTABLE_LIST }
        ?: throw PatchException("$ownerType keeps no single place list")
    ownerGenerator.accessFlags = publicFlags(ownerGenerator.accessFlags)
    accountPlaces.accessFlags = publicFlags(accountPlaces.accessFlags)

    fun switchesTo(m: Method): Set<Long> {
        val code = m.implementation?.instructions?.toList() ?: return emptySet()
        val out = mutableSetOf<Long>()
        for (i in code.indices) {
            val call = code[i].fhRef() as? MethodReference ?: continue
            if (code[i].opcode != Opcode.INVOKE_VIRTUAL || call.definingClass != generatorType || call.name != switch.name) continue
            val register = (code[i] as FiveRegisterInstruction).registerD
            val source = (i - 1 downTo 0).map { code[it] }.firstOrNull {
                it.opcode.setsRegister() && (it as? OneRegisterInstruction)?.registerA == register
            }
            (source as? WideLiteralInstruction)?.let { out += it.wideLiteral }
        }
        return out
    }
    fun ownerSwitch(on: Long) = owner.methods.singleOrNull {
        it.returnType == "V" && it.parameterTypes.isEmpty() && switchesTo(it) == setOf(on)
    } ?: throw PatchException("$ownerType has no single method turning $generatorType ${if (on == 1L) "on" else "off"}")
    val enable = ownerSwitch(1).name
    val disable = ownerSwitch(0).name

    class Found(val type: String, val holder: FieldReference, val toggle: String)
    val controllers = mutableListOf<Found>()
    classDefForEach { c ->
        if (ownExtensionClass(c.type)) return@classDefForEach
        for (m in c.methods) {
            if (!isInstance(m.accessFlags) || m.returnType != "V" || fhParams(m) != listOf("Z")) continue
            val code = m.implementation?.instructions?.toList() ?: continue
            val calls = code.mapNotNull {
                (it.fhRef() as? MethodReference)?.takeIf { r -> r.definingClass == ownerType }
            }.map { it.name }.toSet()
            if (calls != setOf(enable, disable)) continue
            if (code.none { it.opcode == Opcode.CHECK_CAST && (it.fhRef() as TypeReference).type == ownerType }) continue
            val holder = code.mapNotNull { insn ->
                (insn.fhRef() as? FieldReference)?.takeIf { insn.opcode == Opcode.IGET_OBJECT && it.definingClass == c.type }
            }.distinct().singleOrNull() ?: continue
            controllers += Found(c.type, holder, m.name)
        }
    }
    val controller = controllers.singleOrNull()
        ?: throw PatchException("expected one $ownerType visibility toggle, found ${controllers.map { it.type }}")
    mutableClassDefBy(controller.type).let { it.accessFlags = publicFlags(it.accessFlags) }

    val changed = mutableSetOf<String>()
    classDefForEach { c ->
        if (ownExtensionClass(c.type)) return@classDefForEach
        for (m in c.methods) {
            val code = m.implementation?.instructions?.toList() ?: continue
            for (i in code.indices) {
                val call = code[i].fhRef() as? MethodReference ?: continue
                if (call.definingClass != generatorType || call.name != setter.name || code[i].opcode != Opcode.INVOKE_VIRTUAL) continue
                (i - 1 downTo maxOf(0, i - 6)).mapNotNull { code[it].fhRef() as? MethodReference }.firstOrNull {
                    it.definingClass == generatorType && it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("Z")
                }?.let { changed += it.name }
            }
        }
    }
    val changedFlag = changed.singleOrNull()
        ?: throw PatchException("$generatorType's changed flag is not clear: $changed")

    return PersonalPlaceLabels(
        generatorType, setter.name, switch.name, changedFlag, ownerType, ownerHolder.name, ownerGenerator.name,
        accountPlaces.name, controller.type, controller.holder, controller.toggle,
    )
}

private fun BytecodePatchContext.hookCarController(labels: PersonalPlaceLabels) {
    var hooked = 0
    val managers = mutableListOf<String>()
    classDefForEach { c ->
        if (ownExtensionClass(c.type)) return@classDefForEach
        if (c.methods.any { m ->
                m.implementation?.instructions?.any { (it.fhRef() as? StringReference)?.string == CAR_LABELS_TRACE } == true
            }
        ) managers += c.type
    }
    val managerType = managers.singleOrNull()
        ?: throw PatchException("expected one car MapManager, found $managers")
    val manager = mutableClassDefBy(managerType)
    for (method in manager.methods) {
        val code = method.implementation?.instructions?.toList() ?: continue
        val at = code.indexOfFirst { (it.fhRef() as? StringReference)?.string == CAR_LABELS_TRACE }
        if (at < 0) continue
        val create = (at + 1 until code.size).firstOrNull { i ->
            val call = code[i].fhRef() as? MethodReference
            code[i].opcode == Opcode.INVOKE_VIRTUAL && call?.definingClass == labels.controller &&
                call.parameterTypes.isEmpty() && call.returnType == "V"
        } ?: throw PatchException("$managerType doesn't create ${labels.controller} after \"$CAR_LABELS_TRACE\"")
        val register = (code[create] as FiveRegisterInstruction).registerC
        method.addInstructions(create, "invoke-static/range { v$register .. v$register }, $EXT->carController($OBJECT)V")
        hooked++
    }
    if (hooked != 1) throw PatchException("expected one car personal-place create in $managerType, hooked $hooked")

    val holder = labels.controllerHolder
    mutableClassDefBy(labels.controller).methods.add(
        ImmutableMethod(
            labels.controller, "dtmGenerator", emptyList(), OBJECT,
            AccessFlags.PUBLIC.value, null, null, MutableMethodImplementation(3),
        ).toMutable().apply {
            addInstructions(
                0,
                """
                    iget-object v0, p0, ${holder.definingClass}->${holder.name}:${holder.type}
                    instance-of v1, v0, ${labels.owner}
                    if-eqz v1, :none
                    check-cast v0, ${labels.owner}
                    iget-object v0, v0, ${labels.owner}->${labels.ownerGenerator}:${labels.generator}
                    return-object v0
                    :none
                    const/4 v0, 0x0
                    return-object v0
                """,
            )
        },
    )
}

private fun BytecodePatchContext.hookGenerator(labels: PersonalPlaceLabels) {
    val generator = mutableClassDefBy(labels.generator)
    generator.methods.single { it.name == labels.setter && fhParams(it) == listOf(IMMUTABLE_LIST) && it.returnType == "V" }
        .addInstructions(
            0,
            """
                invoke-static/range { p0 .. p1 }, $EXT->withPeople($OBJECT$OBJECT)$OBJECT
                move-result-object p1
                check-cast p1, $IMMUTABLE_LIST
            """,
        )
    generator.methods.single { it.name == labels.switch && fhParams(it) == listOf("Z") && it.returnType == "Z" }
        .addInstructions(0, "invoke-static/range { p0 .. p1 }, $EXT->switched(${OBJECT}Z)V")
    generator.methods.add(
        ImmutableMethod(
            labels.generator, "dtmRefresh", emptyList(), "V",
            AccessFlags.PUBLIC.value, null, null, MutableMethodImplementation(3),
        ).toMutable().apply {
            addInstructions(
                0,
                """
                    const/4 v1, 0x1
                    invoke-virtual { p0, v1 }, ${labels.generator}->${labels.changed}(Z)V
                    iget-object v0, p0, ${labels.generator}->${labels.ownerHolder}:${labels.owner}
                    iget-object v0, v0, ${labels.owner}->${labels.accountPlaces}:$IMMUTABLE_LIST
                    invoke-virtual { p0, v0 }, ${labels.generator}->${labels.setter}($IMMUTABLE_LIST)V
                    return-void
                """,
            )
        },
    )
    generator.methods.filter { it.name == labels.changed || it.name == labels.setter }.forEach {
        if (!AccessFlags.PRIVATE.isSet(it.accessFlags)) it.accessFlags = publicFlags(it.accessFlags)
    }
}

private class PlaceItemsSpec(
    val item: String,
    val factory: String,
    val builder: String,
    val build: String,
    val listSetter: String,
    val starred: String,
    val info: String,
    val infoKind: String,
    val infoDescriptor: String,
)

private fun BytecodePatchContext.resolvePlaceItems(b: LocationSharingBuild): PlaceItemsSpec {
    fun isEnum(type: String) = classDefByOrNull(type)?.superclass == "Ljava/lang/Enum;"
    fun enumNames(type: String) = classDefByOrNull(type)?.methods?.firstOrNull { it.name == "<clinit>" }?.implementation
        ?.instructions?.mapNotNull { (it.fhRef() as? StringReference)?.string }?.toSet().orEmpty()

    class Factory(val owner: String, val name: String, val builder: String)
    val factories = mutableListOf<Factory>()
    classDefForEach { c ->
        if (ownExtensionClass(c.type)) return@classDefForEach
        for (m in c.methods) {
            if (!AccessFlags.STATIC.isSet(m.accessFlags) || !AccessFlags.PUBLIC.isSet(m.accessFlags)) continue
            if (fhParams(m) != listOf(b.featureId, b.latLng, STRING, STRING)) continue
            if (classDefByOrNull(m.returnType)?.methods?.any { it.parameterTypes.isEmpty() && it.returnType == c.type } == true) {
                factories += Factory(c.type, m.name, m.returnType)
            }
        }
    }
    val factory = factories.singleOrNull()
        ?: throw PatchException("expected one personal place factory, found ${factories.map { it.owner }}")
    val builderClass = classDefByOrNull(factory.builder)!!
    val build = builderClass.methods.single { it.parameterTypes.isEmpty() && it.returnType == factory.owner }
    val listSetter = builderClass.methods.singleOrNull { it.returnType == "V" && fhParams(it) == listOf("Ljava/util/Set;") }
        ?: throw PatchException("${factory.builder} has no single list setter")
    val factoryCode = classDefByOrNull(factory.owner)!!.methods.single {
        it.name == factory.name && fhParams(it) == listOf(b.featureId, b.latLng, STRING, STRING)
    }.implementation!!.instructions
    val starred = factoryCode.mapNotNull { it.fhRef() as? MethodReference }
        .filter { it.definingClass == factory.builder && it.parameterTypes.map(CharSequence::toString) == listOf("Z") }
        .map { it.name }.distinct().singleOrNull()
        ?: throw PatchException("${factory.builder}'s starred setter not found")

    class Info(val type: String, val kind: String, val descriptor: String)
    val infos = mutableListOf<Info>()
    classDefForEach { c ->
        if (ownExtensionClass(c.type)) return@classDefForEach
        for (m in c.methods) {
            if (m.name != "<init>" || !AccessFlags.PUBLIC.isSet(m.accessFlags)) continue
            val p = fhParams(m)
            if (p.size != 16 || p[0] != STRING || p[2] != "I" || p[3] != STRING || p.subList(4, 8).any { it != "Z" } || p[8] != "J") continue
            if (p.subList(10, 14).any { it != STRING } || p[14] != "Z" || p[15] != IMMUTABLE_LIST || !isEnum(p[1])) continue
            infos += Info(c.type, p[1], p.joinToString(""))
        }
    }
    val info = infos.singleOrNull()
        ?: throw PatchException("expected one saved list description, found ${infos.map { it.type }}")
    if (!enumNames(info.kind).containsAll(listOf("FAVORITES", "WANT_TO_GO", "CUSTOM"))) {
        throw PatchException("${info.kind} is not the saved list kind")
    }

    openClass(factory.owner, methods = setOf(factory.name))
    openClass(factory.builder, methods = setOf(build.name, listSetter.name, starred))
    openClass(info.type)
    openClass(info.kind)

    return PlaceItemsSpec(
        factory.owner, factory.name, factory.builder, build.name, listSetter.name, starred,
        info.type, info.kind, info.descriptor,
    )
}

private fun BytecodePatchContext.writeFindHubBridges(
    b: LocationSharingBuild,
    labels: PersonalPlaceLabels,
    items: PlaceItemsSpec,
) {
    val extension = mutableClassDefBy(EXT)
    fun replace(name: String, parameters: List<String>, returnType: String, registers: Int, smali: String) {
        val stub = extension.methods.singleOrNull { it.name == name && fhParams(it) == parameters && it.returnType == returnType }
            ?: throw PatchException("FindHub extension stub $name not found")
        extension.methods.remove(stub)
        extension.methods.add(
            ImmutableMethod(
                EXT, name, parameters.map { ImmutableMethodParameter(it, null, null) }, returnType,
                AccessFlags.STATIC.value, null, null, MutableMethodImplementation(registers),
            ).toMutable().apply { addInstructions(0, smali) },
        )
    }

    replace(
        "redraw", listOf(OBJECT), "V", 1,
        """
            check-cast p0, ${labels.generator}
            invoke-virtual { p0 }, ${labels.generator}->dtmRefresh()V
            return-void
        """,
    )
    replace(
        "immutable", listOf(LIST), OBJECT, 1,
        """
            invoke-static { p0 }, $IMMUTABLE_LIST->copyOf(Ljava/util/Collection;)$IMMUTABLE_LIST
            move-result-object p0
            return-object p0
        """,
    )
    replace(
        "generatorOf", listOf(OBJECT), OBJECT, 2,
        """
            instance-of v0, p0, ${labels.controller}
            if-eqz v0, :none
            check-cast p0, ${labels.controller}
            invoke-virtual { p0 }, ${labels.controller}->dtmGenerator()$OBJECT
            move-result-object v0
            return-object v0
            :none
            const/4 v0, 0x0
            return-object v0
        """,
    )
    replace("isPeopleState", listOf(OBJECT), "Z", 2, "instance-of v0, p0, ${b.peopleState}\nreturn v0")
    replace("isShownPeople", listOf(OBJECT), "Z", 2, "instance-of v0, p0, ${b.shownPeople}\nreturn v0")
    replace(
        "shares", listOf(OBJECT), LIST, 1,
        """
            check-cast p0, ${b.peopleState}
            invoke-virtual { p0 }, ${b.peopleState}->d()$IMMUTABLE_LIST
            move-result-object p0
            return-object p0
        """,
    )
    replace(
        "shownPeople", listOf(OBJECT), LIST, 1,
        """
            check-cast p0, ${b.shownPeople}
            iget-object p0, p0, ${b.shownPeople}->c:$IMMUTABLE_LIST
            return-object p0
        """,
    )
    replace("personOf", listOf(OBJECT), OBJECT, 1, "check-cast p0, ${b.share}\niget-object p0, p0, ${b.share}->a:${b.person}\nreturn-object p0")
    replace("personId", listOf(OBJECT), OBJECT, 1, "check-cast p0, ${b.person}\niget-object p0, p0, ${b.person}->a:${b.personId}\nreturn-object p0")
    replace(
        "personText", listOf(OBJECT, "I"), STRING, 4,
        """
            check-cast p0, ${b.person}
            if-nez p1, :not_name
            iget-object v0, p0, ${b.person}->b:${b.optional}
            goto :got
            :not_name
            const/4 v1, 0x1
            if-ne p1, v1, :photo
            iget-object v0, p0, ${b.person}->c:${b.optional}
            goto :got
            :photo
            iget-object v0, p0, ${b.person}->d:${b.optional}
            :got
            invoke-virtual { v0 }, ${b.optional}->i()Z
            move-result v1
            if-eqz v1, :none
            invoke-virtual { v0 }, ${b.optional}->d()$OBJECT
            move-result-object v0
            instance-of v1, v0, $STRING
            if-eqz v1, :none
            check-cast v0, $STRING
            return-object v0
            :none
            const/4 v0, 0x0
            return-object v0
        """,
    )
    replace(
        "location", listOf(OBJECT, "J"), "[D", 8,
        """
            check-cast p0, ${b.share}
            invoke-static { p0, p1, p2 }, ${b.locator}->a(${b.share}J)${b.optional}
            move-result-object v0
            invoke-virtual { v0 }, ${b.optional}->i()Z
            move-result v1
            if-eqz v1, :none
            invoke-virtual { v0 }, ${b.optional}->d()$OBJECT
            move-result-object v0
            instance-of v1, v0, ${b.location}
            if-eqz v1, :none
            check-cast v0, ${b.location}
            const/4 v1, 0x2
            new-array v1, v1, [D
            iget-wide v2, v0, ${b.location}->d:D
            const/4 v4, 0x0
            aput-wide v2, v1, v4
            iget-wide v2, v0, ${b.location}->c:D
            const/4 v4, 0x1
            aput-wide v2, v1, v4
            return-object v1
            :none
            const/4 v0, 0x0
            return-object v0
        """,
    )
    replace(
        "pollStart", listOf(OBJECT), "V", 4,
        """
            check-cast p0, ${b.updater}
            iget v0, p0, ${b.updater}->q:I
            add-int/lit8 v0, v0, 0x1
            iput v0, p0, ${b.updater}->q:I
            const/4 v1, 0x1
            if-ne v0, v1, :done
            iget-object v1, p0, ${b.updater}->s:${b.account}
            const/4 v2, 0x0
            invoke-virtual { p0, v1, v2 }, ${b.updater}->b(${b.account}Z)Lcom/google/common/util/concurrent/ListenableFuture;
            :done
            return-void
        """,
    )
    replace(
        "pollStop", listOf(OBJECT), "V", 2,
        """
            check-cast p0, ${b.updater}
            iget v0, p0, ${b.updater}->q:I
            if-lez v0, :done
            add-int/lit8 v0, v0, -0x1
            iput v0, p0, ${b.updater}->q:I
            :done
            return-void
        """,
    )
    replace(
        "listInfo", listOf(STRING, STRING, STRING, STRING), OBJECT, 22,
        """
            const-class v1, ${items.infoKind}
            const-string v2, "CUSTOM"
            invoke-static { v1, v2 }, Ljava/lang/Enum;->valueOf(Ljava/lang/Class;Ljava/lang/String;)Ljava/lang/Enum;
            move-result-object v2
            check-cast v2, ${items.infoKind}
            new-instance v0, ${items.info}
            move-object/from16 v1, p0
            const/4 v3, 0x4
            move-object/from16 v4, p1
            const/4 v5, 0x1
            const/4 v6, 0x0
            const/4 v7, 0x0
            const/4 v8, 0x0
            const-wide/16 v9, 0x0
            const/4 v11, 0x0
            const/4 v12, 0x0
            const/4 v13, 0x0
            move-object/from16 v14, p3
            move-object/from16 v15, p2
            const/16 v16, 0x0
            if-eqz v14, :no_photo
            const/16 v16, 0x1
            :no_photo
            invoke-static { }, $IMMUTABLE_LIST->of()$IMMUTABLE_LIST
            move-result-object v17
            invoke-direct/range { v0 .. v17 }, ${items.info}-><init>(${items.infoDescriptor})V
            return-object v0
        """,
    )
    replace(
        "item", listOf("D", "D", STRING, OBJECT), OBJECT, 10,
        """
            new-instance v0, ${b.featureId}
            const-wide/16 v2, 0x0
            invoke-direct { v0, v2, v3, v2, v3 }, ${b.featureId}-><init>(JJ)V
            new-instance v1, ${b.latLng}
            invoke-direct { v1, p0, p1, p2, p3 }, ${b.latLng}-><init>(DD)V
            invoke-static { v0, v1, p4, p4 }, ${items.item}->${items.factory}(${b.featureId}${b.latLng}$STRING$STRING)${items.builder}
            move-result-object v2
            if-eqz p5, :list_done
            invoke-static { p5 }, Ljava/util/Collections;->singleton($OBJECT)Ljava/util/Set;
            move-result-object v3
            invoke-virtual { v2, v3 }, ${items.builder}->${items.listSetter}(Ljava/util/Set;)V
            :list_done
            const/4 v3, 0x0
            invoke-virtual { v2, v3 }, ${items.builder}->${items.starred}(Z)V
            invoke-virtual { v2 }, ${items.builder}->${items.build}()${items.item}
            move-result-object v0
            return-object v0
        """,
    )
}

private fun BytecodePatchContext.resizePhotoPins(size: Int) {
    if (size !in 32..512) throw PatchException("photo pin size must be 32-512 px, not $size")
    if (size == 80) return
    class Site(val type: String, val method: Method, val constIndex: Int, val register: Int)
    val sites = mutableListOf<Site>()
    classDefForEach { c ->
        if (ownExtensionClass(c.type)) return@classDefForEach
        for (m in c.methods) {
            val code = m.implementation?.instructions?.toList() ?: continue
            for (i in code.indices) {
                if (code[i].opcode != Opcode.INVOKE_VIRTUAL && code[i].opcode != Opcode.INVOKE_INTERFACE) continue
                val call = code[i].fhRef() as? MethodReference ?: continue
                if (call.returnType != STRING ||
                    call.parameterTypes.map(CharSequence::toString) != listOf(STRING, "I", "I", "Landroid/widget/ImageView\$ScaleType;")
                ) continue
                val args = code[i] as FiveRegisterInstruction
                if (args.registerE != args.registerF) continue
                val constAt = (i - 1 downTo maxOf(0, i - 6)).firstOrNull {
                    code[it].opcode.setsRegister() && (code[it] as? OneRegisterInstruction)?.registerA == args.registerE
                } ?: continue
                if ((code[constAt] as? WideLiteralInstruction)?.wideLiteral != 80L) continue
                val icon = (i + 1 until minOf(code.size, i + 30)).any { (code[it] as? WideLiteralInstruction)?.wideLiteral == 22L }
                if (icon) sites += Site(c.type, m, constAt, args.registerE)
            }
        }
    }
    val site = sites.singleOrNull()
        ?: throw PatchException("expected one photo pin picture size, found ${sites.size}")
    mutableClassDefBy(site.type).methods.single {
        it.name == site.method.name && it.returnType == site.method.returnType && fhParams(it) == fhParams(site.method)
    }.replaceInstruction(site.constIndex, "const/16 v${site.register}, $size")
}
