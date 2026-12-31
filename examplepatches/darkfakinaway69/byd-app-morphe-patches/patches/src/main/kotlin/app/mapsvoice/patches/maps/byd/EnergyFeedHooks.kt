package app.mapsvoice.patches.maps.byd

import app.mapsvoice.patches.maps.CodeMap
import app.mapsvoice.patches.maps.arguments
import app.mapsvoice.patches.maps.atBaseContext
import app.mapsvoice.patches.maps.fieldRef
import app.mapsvoice.patches.maps.key
import app.mapsvoice.patches.maps.mapsClassesWhere
import app.mapsvoice.patches.maps.mapsMethodsWhere
import app.mapsvoice.patches.maps.methodRef
import app.mapsvoice.patches.maps.mutable
import app.mapsvoice.patches.maps.parameterNames
import app.mapsvoice.patches.maps.stringRef
import app.mapsvoice.patches.maps.written
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

// The car's battery for Maps' own electric-car planner (EnergyFeed in the extension).
//
// Maps for cars plans with a battery only when the car maker's software gives it an "energy model"; a BYD has none. Maps
// waits for one with a listener: it is made for an electric car, looks for the app that gives the model
// (content://google_maps_energy/model), and reads it from there whenever it changes. EnergyFeed takes that app's place:
// - the car: Maps believes what its own setting for demonstrations, demo_ev_connector_types, says about the car's plug. Where Maps
//   looks settings up, EnergyFeed.plug answers for that one;
// - the listener: made when EnergyFeed.planner says so, for the address and with the permission EnergyFeed gives;
// - the app: when Maps finds none at that address, EnergyFeed.provider names this app's own;
// - the model: asked for this app's address, EnergyFeed.model hands it over before Maps opens anything.
// EnergyFeed decides once, in Maps' very first call (attachBaseContext), and answers "as Maps has it" when its switch in
// BYD Settings is off. The places are known by the words Maps writes there. Anything not found fails the patch.

internal const val ENERGY_FEED = "Lapp/mapsvoice/extension/maps/byd/EnergyFeed;"
internal const val ENERGY_PROVIDER = "app.mapsvoice.extension.maps.byd.EnergyModelProvider"
/** After Maps' package name, as Live card: Now playing names its provider: must match EnergyFeed.AUTHORITY_SUFFIX. */
internal const val ENERGY_AUTHORITY_SUFFIX = ".mapsvoice.byd.energy"

private const val PLUG_SETTING = "demo_ev_connector_types"
private const val PERMISSION = "android.car.permission.CAR_ENERGY"
private const val NO_APP = "OEM has not provided a ContentProvider for authority: %s."
private const val NO_MODEL = "OEM ContentProvider returned null InputStream"
private const val TEXT = "Ljava/lang/String;"
private const val ADDRESS = "Landroid/net/Uri;"
private const val BUILD_ADDRESS = "Landroid/net/Uri\$Builder;->build()$ADDRESS"
private const val STREAM = "Ljava/io/InputStream;"
private const val APP = "Landroid/content/pm/ProviderInfo;"

private val logger = Logger.getLogger("app.mapsvoice.patches.maps.byd.EnergyFeedHooks")

internal fun feedEnergyModel(applicationClass: String) {
    val start = atBaseContext(applicationClass, "invoke-static { p1 }, $ENERGY_FEED->attach(Landroid/content/Context;)V")
    val plug = answerPlugSetting()
    val listener = redirectListener()
    val app = nameOwnApp()
    val model = handOverModel()
    logger.info("Energy feed: starts in $start; plug asked in $plug; listener made in $listener; app looked up in $app; model read by $model")
}

/** The one method of Maps that writes [words]. */
private fun whereMapsSays(words: String): CodeMap = mapsMethodsWhere { it.stringRef() == words }.singleOrNull()
    ?.let { (owner, method) -> CodeMap(owner, method) }
    ?: throw PatchException("Energy feed: Maps does not say \"$words\" in one place")

private fun CodeMap.only(what: String, test: (Instruction) -> Boolean): Int = code.indices.filter { test(code[it]) }.singleOrNull()
    ?: throw PatchException("Energy feed: expected one $what in $method")

private fun CodeMap.registerAt(index: Int) = (code[index] as OneRegisterInstruction).registerA

private fun FieldReference.isSame(other: FieldReference?) = definingClass == other?.definingClass && name == other.name

/** Puts [question]'s answer in place of a method's own when it has one (not null); v0 must be free there. */
private fun answerFirst(method: MutableMethod, question: String, before: String = "", unless: String = "") {
    method.addInstructionsWithLabels(
        0,
        """
            $before
            $unless
            $question
            move-result-object v0
            if-eqz v0, :maps
            return-object v0
        """,
        ExternalLabel("maps", method.implementation!!.instructions.first()),
    )
}

/** How many registers a method has beside its parameters. */
private fun MutableMethod.ownRegisters() = implementation!!.registerCount -
    com.android.tools.smali.dexlib2.util.MethodUtil.getParameterRegisterCount(this)

private fun answerPlugSetting(): String {
    // The setting is an object made with its name and kept in a static field.
    val names = whereMapsSays(PLUG_SETTING)
    val name = names.only("\"$PLUG_SETTING\"") { it.stringRef() == PLUG_SETTING }
    val made = (name until names.code.size).firstOrNull { names.registerAt(name) in names.code[it].arguments.drop(1) }
        ?: throw PatchException("Energy feed: the setting $PLUG_SETTING is not made from its name")
    val self = names.code[made].arguments.first()
    val setting = names.code.drop(made + 1).firstOrNull {
        it.opcode == Opcode.SPUT_OBJECT && (it as OneRegisterInstruction).registerA == self
    }?.fieldRef() ?: throw PatchException("Energy feed: the setting $PLUG_SETTING is not kept")

    // What Maps hands it to for a text: the settings' own question. Whoever answers that one, answers here.
    val questions = mapsMethodsWhere { it.opcode == Opcode.SGET_OBJECT && setting.isSame(it.fieldRef()) }.flatMap { (owner, method) ->
        val map = CodeMap(owner, method)
        map.code.indices.filter { map.code[it].opcode == Opcode.SGET_OBJECT && setting.isSame(map.code[it].fieldRef()) }.mapNotNull { at ->
            map.code.drop(at + 1).firstOrNull { map.registerAt(at) in it.arguments || it.written == map.registerAt(at) }?.methodRef()
        }
    }.filter { it.returnType == TEXT }.distinctBy { it.key() }
    val question = questions.singleOrNull() ?: throw PatchException("Energy feed: the settings are asked in ${questions.size} ways")
    val answers = mapsClassesWhere { question.definingClass in it.interfaces }.mapNotNull { store ->
        store.methods.firstOrNull { it.implementation != null && it.answers(question) }?.let { store to it }
    }
    if (answers.isEmpty()) throw PatchException("Energy feed: nobody answers ${question.key()}")
    answers.forEach { (store, answer) ->
        val asked = parameterNames(answer)[question.parameterTypes.indexOfFirst { it.toString() == setting.type }]
        val method = mutable(store, answer)
        if (method.ownRegisters() < 1 || method.implementation!!.registerCount > 16) {
            throw PatchException("Energy feed: unexpected registers in $answer")
        }
        answerFirst(
            method, "invoke-static { }, $ENERGY_FEED->plug()$TEXT",
            before = "sget-object v0, $setting", unless = "if-ne v0, $asked, :maps",
        )
    }
    return answers.joinToString { "${it.second}" }
}

private fun Method.answers(question: MethodReference) = name == question.name && returnType == question.returnType &&
    parameterTypes.map(CharSequence::toString) == question.parameterTypes.map(CharSequence::toString)

private fun redirectListener(): String {
    // The other places with this permission only ask for it; this one also writes the address.
    val map = mapsMethodsWhere { it.stringRef() == PERMISSION }.filter { (_, method) ->
        method.implementation!!.instructions.any { it.methodRef()?.key() == BUILD_ADDRESS }
    }.singleOrNull()?.let { (owner, method) -> CodeMap(owner, method) }
        ?: throw PatchException("Energy feed: the listener for the energy model not found")
    val permission = map.only("permission") { it.stringRef() == PERMISSION }
    val address = map.only("address") { it.methodRef()?.key() == BUILD_ADDRESS } + 1
    val makes = parameterNames(map.method).filterIndexed { i, _ -> map.method.parameterTypes[i].toString() == "Z" }.singleOrNull()
        ?: throw PatchException("Energy feed: ${map.method} is not told once whether to make a listener")
    val method = mutable(map.owner, map.method)

    /** [filter] sees what the register holds after the instruction at [index], and may change it. */
    fun pass(index: Int, filter: String, type: String) = map.registerAt(index).let { register ->
        method.addInstructions(
            index + 1,
            "invoke-static/range { v$register .. v$register }, $ENERGY_FEED->$filter($type)$type\nmove-result-object v$register",
        )
    }
    listOf(Triple(permission, "permission", TEXT), Triple(address, "address", ADDRESS)).sortedByDescending { it.first }
        .forEach { (index, filter, type) -> pass(index, filter, type) }
    method.addInstructions(0, "invoke-static/range { $makes .. $makes }, $ENERGY_FEED->planner(Z)Z\nmove-result $makes")
    return "${map.method}"
}

private fun nameOwnApp(): String {
    val map = whereMapsSays(NO_APP)
    val lookUp = map.only("search for an app") { it.methodRef()?.returnType == APP }
    val (_, name) = map.code[lookUp].arguments
    val found = map.registerAt(lookUp + 1)
    if (name > 15 || found > 15 || name == found) throw PatchException("Energy feed: unexpected registers in ${map.method}")
    mutable(map.owner, map.method).addInstructions(
        lookUp + 2,
        "invoke-static { v$found, v$name }, $ENERGY_FEED->provider($APP$TEXT)$APP\nmove-result-object v$found",
    )
    return "${map.method}"
}

private fun handOverModel(): String {
    val reader = whereMapsSays(NO_MODEL)
    val opener = reader.code[reader.only("way to open the model") { it.methodRef()?.returnType == STREAM }].methodRef()!!
    val owner: ClassDef = classDefByOrNull(opener.definingClass) ?: throw PatchException("Energy feed: no ${opener.definingClass}")
    val open = owner.methods.firstOrNull { it.answers(opener) } ?: throw PatchException("Energy feed: no ${opener.key()}")
    val asked = parameterNames(open)[open.parameterTypes.indexOfFirst { it.toString() == ADDRESS }]
    val method = mutable(owner, open)
    if (method.ownRegisters() < 1) throw PatchException("Energy feed: no register to spare in $open")
    answerFirst(method, "invoke-static/range { $asked .. $asked }, $ENERGY_FEED->model($ADDRESS)$STREAM")
    return "$open"
}
