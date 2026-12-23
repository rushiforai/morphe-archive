/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 *
 * Found by reading 458 for #39 (2026-12-09).
 */
package app.morphe.patches.threads.feed.holdrepost

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.threads.feed.reaching
import app.morphe.patches.threads.feed.writes
import app.morphe.patches.threads.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.threads.misc.extension.enableStatus
import app.morphe.patches.threads.misc.extension.parameterRegisterNumber
import app.morphe.patches.threads.misc.extension.requireLocals
import app.morphe.patches.threads.misc.extension.requireStatusMethod
import app.morphe.patches.threads.misc.extension.threadsExtensionPatch
import app.morphe.patches.threads.misc.extension.writeStub
import app.morphe.patches.threads.misc.settings.EXTENSION_ROOT
import app.morphe.patches.threads.misc.settings.enumConstant
import app.morphe.patches.threads.misc.settings.settingsPatch
import app.morphe.util.ControlFlow
import app.morphe.util.argumentRegister
import app.morphe.util.findMutableMethodOf
import app.morphe.util.getReference
import app.morphe.util.singleOrPatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val PATCH = "Hold to repost"
internal const val HOLD_TO_REPOST = "$EXTENSION_PACKAGE/feed/HoldToRepost;"
internal const val HOLD = "$HOLD_TO_REPOST->hold(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;ZZ)Z"

/** What the repost button's tap logs, in the one handler every layout hands the button's tap and hold to. */
internal const val REPOST_BUTTON_TAP = "barcelona_organic_repost_button_tap"

/** What the hold logs the quote it starts as. */
internal const val QUOTE = "quote"

/** What the repost menu's model logs a tap on its Repost row as. */
internal const val REPOST_MENU_TAP = "barcelona_organic_repost_tap"

/** The repost menu's Repost row's tag, in the function that builds the menu's model. */
internal const val REPOST_MENU_ROW = "repost_menu_repost_button"

internal const val USER_SESSION = "Lcom/instagram/common/session/UserSession;"
internal const val POST_REPOSITORY = "Lcom/instagram/barcelona/feed/post/data/PostRepository;"
private const val STRING = "Ljava/lang/String;"
private const val ENUM = "Ljava/lang/Enum;"
private const val BOOLEAN_VALUE = "Ljava/lang/Boolean;->booleanValue()Z"

/** The names Threads gives the repost menu's Repost row, its Remove row, for a post you've reposted, and its greyed Repost. */
internal const val REPOST_ROW = "REPOST"
internal const val REMOVE_ROW = "REMOVE"
internal const val REPOST_OFF_ROW = "REPOST_DISABLED"

/**
 * Holding the repost button reposts the post instead of starting a quote (#39).
 *
 * Every layout's repost button hands its tap and its hold to one handler. Its tap logs
 * [REPOST_BUTTON_TAP] and opens the repost menu; its hold logs a [QUOTE] and opens the quote
 * composer when the post can be quoted. The hold asks the extension first thing, and when the
 * extension takes it, returns without quoting.
 *
 * The extension reposts through the repost menu's own model. The patch writes it the calls: the
 * menu's factory, found where the menu builds it, filled with the handler's session and analytics
 * module and the post's id, and asked for the model; the model's post, the flag that makes its
 * Repost row ask first, and the factory's own choice of the menu's repost row (Repost, Remove for a
 * post you've reposted, or a greyed Repost), made again from the post the way the factory makes it;
 * and the model's repost, the one static that takes the model alone and calls the post repository. Where
 * the menu would do more than repost, the extension calls the handler's tap instead, with the
 * arguments every layout's tap passes, and the menu opens. Since 459 the tap also takes a repost
 * snapshot, which it only logs its tap event from; the stub passes none, so the tap skips the event.
 *
 * Each part is found by the strings Threads logs and the shapes around them, has to be the only
 * one of its kind, or the patch refuses before anything changes.
 */
@Suppress("unused")
val holdToRepostPatch = patch(
    name = PATCH,
    description = "Holding the repost button under a post reposts it right away, the way Repost in the repost " +
        "menu does, instead of starting a quote. A tap still opens the menu, and so does a hold on a post you've " +
        "already reposted. Starts off. Turn it on in HushThreads settings > Posts.",
) {
    category("Posts")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("holdToRepost")
        val targets = holdToRepostTargets()
        val hold = mutableClassDefBy(targets.hold.definingClass).findMutableMethodOf(targets.hold)
        hold.requireLocals(PATCH, 5)
        writeHoldToRepostStubs(targets)
        // this, the kind, the post's id, whether Threads quotes, and the permalink flag.
        hold.addInstructions(
            0,
            """
                move-object/from16 v0, p0
                move-object/from16 v1, p1
                move-object/from16 v2, p2
                move/from16 v3, p5
                move/from16 v4, p6
                invoke-static { v0, v1, v2, v3, v4 }, $HOLD
                move-result v0
                if-eqz v0, :stock
                return-void
            """,
            ExternalLabel("stock", hold.getInstruction(0)),
        )
        enableStatus("holdToRepost")
    }
}

/**
 * What the hold and the extension's stubs use. [tap] and [hold] are the handler's. The factory is
 * built as [factory] with [factoryInit], given [factoryPostId], [factorySession] and [factoryModule]
 * from the handler's [handlerSession] and [handlerModule], through the constructor's parameters
 * where [factoryStores] says it keeps them, and asked by [create] for a [model], which
 * holds the post in [modelPost] and the ask-first flag in [modelAsksFirst] and reposts by [repost].
 * [row] picks the menu's repost row from the post.
 */
internal class HoldToRepostTargets(
    val tap: Method,
    val hold: Method,
    val handlerSession: FieldReference,
    val handlerModule: FieldReference,
    val factory: String,
    val factoryInit: MethodReference,
    val factoryStores: List<FieldReference?>,
    val create: MethodReference,
    val factoryPostId: FieldReference,
    val factorySession: FieldReference,
    val factoryModule: FieldReference,
    val model: String,
    val modelPost: FieldReference,
    val modelAsksFirst: FieldReference,
    val repost: MethodReference,
    val row: RowChoice,
)

/**
 * Smali that answers the menu's repost row for the post in p0, or null where the menu offers none:
 * [lines], with [locals] registers of its own.
 */
internal class RowChoice(val lines: List<String>, val locals: Int)

internal fun holdToRepostTargets(): HoldToRepostTargets {
    val tap = methodsLoading(REPOST_BUTTON_TAP)
        .singleOrPatchException("$PATCH: the repost button's handler, the method logging \"$REPOST_BUTTON_TAP\"")
    val tapTypes = tap.parameterTypes.map { it.toString() }
    if (AccessFlags.STATIC.isSet(tap.accessFlags) || tap.returnType != "V" || tapTypes.size != 10 ||
        listOf(0, 1).any { !tapTypes[it].startsWith("L") || tapTypes[it] == STRING } ||
        tapTypes.subList(2, 7).any { it != STRING } || tapTypes.subList(7, 10).any { it != "Z" }
    ) {
        throw PatchException("$PATCH: ${tap.descriptor()} isn't the tap's (kind, repost snapshot, five Strings, three booleans) void method")
    }
    // The stubs open the menu with no snapshot: the tap only logs its event from one, and skips the
    // event without it.
    if (!tap.skipsWithoutSnapshot()) {
        throw PatchException("$PATCH: ${tap.descriptor()} doesn't branch past its own work when it has no repost snapshot")
    }
    val handler = classDefBy(tap.definingClass)
    val holdTypes = listOf(tapTypes[0], STRING, STRING, STRING, "Z", "Z")
    val hold = handler.methods.filter {
        !AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "V" &&
            it.parameterTypes.map { type -> type.toString() } == holdTypes && it.loads(QUOTE)
    }.singleOrPatchException("$PATCH: the repost button's hold in ${handler.type}, the method logging \"$QUOTE\"")

    val handlerSession = handler.instanceFields(USER_SESSION)
        .singleOrPatchException("$PATCH: the session ${handler.type} holds")
    val (handlerModule, moduleType) = moduleRead(tap)

    val model = methodsLoading(REPOST_MENU_TAP).map { it.definingClass }.distinct()
        .singleOrPatchException("$PATCH: the repost menu's model, the class logging \"$REPOST_MENU_TAP\"")
    val (factory, factoryInit, create) = factoryOf(model)
    val code = create.code()

    // The factory asks whether the Repost row checks first, and reads the post, both by session and id.
    val asksFirstAt = code.indices.filter { at ->
        code.isSessionLookup(at) && code[at].getReference<MethodReference>()!!.returnType == "Z" &&
            code.getOrNull(at + 1)?.opcode == Opcode.MOVE_RESULT && code.storesResultIn(at, model, Opcode.IPUT_BOOLEAN)
    }.singleOrPatchException("$PATCH: the check ${create.descriptor()} keeps for the Repost row")
    val postAt = code.indices.filter { at ->
        code.isSessionLookup(at) && code[at].getReference<MethodReference>()!!.returnType.let { it.startsWith("L") && it != STRING } &&
            code.getOrNull(at + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT && code.storesResultIn(at, model, Opcode.IPUT_OBJECT)
    }.singleOrPatchException("$PATCH: the post ${create.descriptor()} reads")
    val modelAsksFirst = code[asksFirstAt + 2].getReference<FieldReference>()!!
    val modelPost = code[postAt + 2].getReference<FieldReference>()!!
    if (modelPost.type != code[postAt].getReference<MethodReference>()!!.returnType) {
        throw PatchException("$PATCH: ${create.descriptor()} keeps its post in ${modelPost.text()}, not one of the post's type")
    }

    val (factorySession, factoryPostId) = listOf(0, 1).map { argument -> create.factoryRead(code, asksFirstAt, argument, factory) }
    if (factorySession.type != USER_SESSION || factoryPostId.type != STRING ||
        listOf(0, 1).map { create.factoryRead(code, postAt, it, factory).text() } != listOf(factorySession.text(), factoryPostId.text())
    ) {
        throw PatchException("$PATCH: ${create.descriptor()} doesn't look the post up by its own session and id")
    }
    val factoryModule = classDefBy(factory).instanceFields(moduleType)
        .singleOrPatchException("$PATCH: the analytics module $factory holds")
    // Through 458 the menu set the three fields itself after a constructor taking nothing; 459's
    // fields are final and its constructor takes them, so the stub has to hand them over there.
    val factoryStores = constructorStores(factory, factoryInit)
    val needed = listOf(factoryPostId, factorySession, factoryModule)
    if (factoryInit.parameterTypes.isEmpty()) {
        val finals = needed.filter { field ->
            classDefBy(factory).fields.single { it.name == field.name && it.type == field.type }.accessFlags.let { AccessFlags.FINAL.isSet(it) }
        }
        if (finals.isNotEmpty()) {
            throw PatchException("$PATCH: $factory's ${finals.joinToString { it.text() }} are final, and ${factoryInit.descriptor()} doesn't take them")
        }
    } else {
        val missing = needed.filter { field -> factoryStores.count { it?.text() == field.text() } != 1 }
        if (missing.isNotEmpty()) {
            throw PatchException("$PATCH: ${factoryInit.descriptor()} doesn't take ${missing.joinToString { it.text() }} once each")
        }
    }

    val repost = classDefBy(model).methods.filter { method ->
        AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" &&
            method.parameterTypes.map { it.toString() } == listOf(model) &&
            method.implementation?.instructions?.any { it.usesPostRepository() } == true
    }.singleOrPatchException("$PATCH: the repost $model runs, its static taking the model alone that uses the post repository")

    return HoldToRepostTargets(
        tap = tap,
        hold = hold,
        handlerSession = handlerSession,
        handlerModule = handlerModule,
        factory = factory,
        factoryInit = factoryInit,
        factoryStores = factoryStores,
        create = create,
        factoryPostId = factoryPostId,
        factorySession = factorySession,
        factoryModule = factoryModule,
        model = model,
        modelPost = modelPost,
        modelAsksFirst = modelAsksFirst,
        repost = repost,
        row = repostRowChoice(create, code, postAt),
    )
}

/**
 * The handler's analytics module: the field of its own the tap reads the module's name from, and the
 * module's type, which declares getModuleName.
 */
private fun moduleRead(tap: Method): Pair<FieldReference, String> {
    val code = tap.code()
    return code.indices.mapNotNull { at ->
        val call = code[at].getReference<MethodReference>()
        if (code[at].opcode != Opcode.INVOKE_INTERFACE || call == null || call.name != "getModuleName" ||
            call.parameterTypes.isNotEmpty() || call.returnType != STRING
        ) return@mapNotNull null
        val read = tap.soleWrite(at, code[at].argumentRegister(0)!!)?.let { code[it] } ?: return@mapNotNull null
        val field = read.getReference<FieldReference>()
        if (read.opcode != Opcode.IGET_OBJECT || field == null || field.definingClass != tap.definingClass) return@mapNotNull null
        field to call.definingClass
    }.distinctBy { (field, type) -> field.text() + type }
        .singleOrPatchException("$PATCH: the analytics module ${tap.descriptor()} reads the module name from")
}

/**
 * The repost menu's factory: the class the menu's function builds, with its constructor call, whose
 * one no-argument method makes a [model]. The constructor is the first one called on the new object
 * or a copy of it, and 459's sheet copies it into a range first.
 */
private fun factoryOf(model: String): Triple<String, MethodReference, Method> =
    methodsLoading(REPOST_MENU_ROW).flatMap { sheet ->
        val code = sheet.code()
        code.indices.filter { code[it].opcode == Opcode.NEW_INSTANCE }.mapNotNull { at ->
            val type = code[at].getReference<TypeReference>()!!.type
            val create = classDefByOrNull(type)?.let { creatorOf(it, model) } ?: return@mapNotNull null
            val built = (code[at] as OneRegisterInstruction).registerA
            val init = code.constructorOf(at, built) ?: return@mapNotNull null
            Triple(type, init, create)
        }
    }.distinctBy { (type, init, create) -> type + init.descriptor() + create.descriptor() }
        .singleOrPatchException("$PATCH: the factory the repost menu builds its model with")

/**
 * The constructor called on the object [at] makes in [built], read straight down from there: the
 * first `<init>` handed that register or a copy of it still holding the object.
 */
private fun List<Instruction>.constructorOf(at: Int, built: Int): MethodReference? {
    val holders = mutableSetOf(built)
    for (next in at + 1 until size) {
        val instruction = this[next]
        val called = instruction.getReference<MethodReference>()
        if ((instruction.opcode == Opcode.INVOKE_DIRECT || instruction.opcode == Opcode.INVOKE_DIRECT_RANGE) &&
            called?.name == "<init>" && instruction.argumentRegister(0) in holders
        ) {
            return called
        }
        if (instruction.opcode in OBJECT_MOVES && (instruction as TwoRegisterInstruction).registerB in holders) {
            holders += instruction.registerA
        } else {
            holders.removeAll { instruction.writes(it) }
        }
    }
    return null
}

/**
 * Where each of [init]'s parameters lands in [factory]: the field the constructor stores it in
 * straight from the parameter's own register, or null for one it doesn't keep. Empty for a
 * constructor that isn't the factory's own, as Redex leaves `Object`'s for a trivial one.
 */
private fun constructorStores(factory: String, init: MethodReference): List<FieldReference?> {
    if (init.definingClass != factory) return emptyList()
    val constructor = classDefBy(factory).methods.singleOrNull { it.same(init) }
        ?: throw PatchException("$PATCH: ${init.descriptor()} isn't in $factory")
    val code = constructor.code()
    val self = constructor.implementation!!.registerCount - constructor.parameterTypes.sumOf { it.slots() } - 1
    return init.parameterTypes.indices.map { parameter ->
        val register = constructor.parameterRegisterNumber(parameter)
        val stores = code.indices.filter { at ->
            code[at].opcode in FIELD_STORES && (code[at] as TwoRegisterInstruction).let { it.registerA == register && it.registerB == self } &&
                code[at].getReference<FieldReference>()?.definingClass == factory
        }
        val store = stores.singleOrNull() ?: return@map null
        store.takeIf { constructor.reaching(it, setOf(register)).let { held -> held.fromEntry && held.writes.isEmpty() } }
            ?.let { code[it].getReference<FieldReference>() }
    }
}

/** The one instance method of [factory] taking nothing that makes a [model], or null. */
private fun creatorOf(factory: ClassDef, model: String): Method? = factory.methods.filter { method ->
    !AccessFlags.STATIC.isSet(method.accessFlags) && method.parameterTypes.isEmpty() && method.returnType.startsWith("L") &&
        method.implementation?.instructions?.any {
            it.opcode == Opcode.NEW_INSTANCE && it.getReference<TypeReference>()?.type == model
        } == true
}.singleOrNull()

/** The factory's field read into argument [argument] of the call at [at]. */
private fun Method.factoryRead(code: List<Instruction>, at: Int, argument: Int, factory: String): FieldReference {
    val read = soleWrite(at, code[at].argumentRegister(argument)!!)?.let { code[it] }
    val field = read?.getReference<FieldReference>()
    if (read?.opcode != Opcode.IGET_OBJECT || field == null || field.definingClass != factory) {
        throw PatchException("$PATCH: ${descriptor()} doesn't pass a field of its own as argument $argument at $at")
    }
    return field
}

/** Whether the instruction at [at] is a static call taking a session and an id. */
private fun List<Instruction>.isSessionLookup(at: Int): Boolean {
    val call = this[at].getReference<MethodReference>() ?: return false
    return (this[at].opcode == Opcode.INVOKE_STATIC || this[at].opcode == Opcode.INVOKE_STATIC_RANGE) &&
        call.parameterTypes.map { it.toString() } == listOf(USER_SESSION, STRING)
}

/** Whether the result the call at [at] moves out right after is stored by [store] into a field of [owner]. */
private fun List<Instruction>.storesResultIn(at: Int, owner: String, store: Opcode): Boolean {
    val result = (getOrNull(at + 1) as? OneRegisterInstruction)?.registerA ?: return false
    val put = getOrNull(at + 2) ?: return false
    return put.opcode == store && (put as TwoRegisterInstruction).registerA == result &&
        put.getReference<FieldReference>()?.definingClass == owner
}

/**
 * How the factory picks the menu's repost row, written again from the post the lookup at [postAt]
 * answered. The factory reads a Boolean off the post's repost data and adds no repost row when
 * anything on the way is null. True adds [REMOVE_ROW], for a post you've reposted. False asks one
 * static about the post, which picks [REPOST_OFF_ROW] or [REPOST_ROW]. Through 459 a static of the
 * model's did this. 460 has it in the factory, once for each place the row can take in the menu,
 * and both have to read the same.
 *
 * The Boolean is known by the rows its answer picks. Through 459's first retarget the patch took
 * another one off the same post (#39), which picks whether the menu offers Markup, is true on posts
 * nobody reposted, and made every hold open the menu.
 */
private fun repostRowChoice(create: Method, code: List<Instruction>, postAt: Int): RowChoice {
    // An enum's rows are its own static fields of its own type.
    val (remove, off, repost) = code.mapNotNull { instruction ->
        instruction.takeIf { it.opcode == Opcode.SGET_OBJECT }?.getReference<FieldReference>()?.takeIf { it.definingClass == it.type }?.type
    }.distinct().mapNotNull { classDefByOrNull(it) }.filter { it.superclass == ENUM }.mapNotNull { rows ->
        val names = rows.methods.singleOrNull { it.name == "<clinit>" } ?: return@mapNotNull null
        listOf(REMOVE_ROW, REPOST_OFF_ROW, REPOST_ROW).map { enumConstant(names, it) ?: return@mapNotNull null }
    }.singleOrPatchException("$PATCH: the enum ${create.descriptor()} picks $REMOVE_ROW, $REPOST_OFF_ROW and $REPOST_ROW from")

    val flow = ControlFlow.of(create)
    fun pastGotos(from: Int): Int {
        var at = from
        val seen = mutableSetOf<Int>()
        while (code[at].opcode in GOTOS && seen.add(at)) at = flow.normal[at].single()
        return at
    }
    /** Where the code goes on a yes and on a no from the call at [call], or null when it doesn't test the answer right away. */
    fun answers(call: Int): Pair<Int, Int>? {
        val result = code.getOrNull(call + 1)?.takeIf { it.opcode == Opcode.MOVE_RESULT } ?: return null
        val test = code.getOrNull(call + 2)?.takeIf { it.opcode == Opcode.IF_EQZ || it.opcode == Opcode.IF_NEZ } ?: return null
        if ((test as OneRegisterInstruction).registerA != (result as OneRegisterInstruction).registerA) return null
        val jump = flow.normal[call + 2].singleOrNull { it != call + 3 } ?: return null
        return if (test.opcode == Opcode.IF_NEZ) pastGotos(jump) to pastGotos(call + 3) else pastGotos(call + 3) to pastGotos(jump)
    }
    fun picks(at: Int, row: FieldReference) =
        code[at].opcode == Opcode.SGET_OBJECT && code[at].getReference<FieldReference>()?.text() == row.text()

    return code.indices.mapNotNull { at ->
        if (code[at].opcode != Opcode.INVOKE_VIRTUAL || code[at].getReference<MethodReference>()?.descriptor() != BOOLEAN_VALUE) return@mapNotNull null
        val (reposted, notReposted) = answers(at) ?: return@mapNotNull null
        if (!picks(reposted, remove)) return@mapNotNull null
        val ask = (notReposted until code.size).first { code[it].opcode !in CONSTANTS }
        if (code[ask].opcode != Opcode.INVOKE_STATIC || code[ask].getReference<MethodReference>()?.returnType != "Z") return@mapNotNull null
        val (turnedOff, open) = answers(ask) ?: return@mapNotNull null
        if (!picks(turnedOff, off) || !picks(open, repost)) return@mapNotNull null
        rowChoice(PostValues(create, code, postAt), at, ask, remove, off, repost)
    }.distinctBy { it.lines }
        .singleOrPatchException("$PATCH: how ${create.descriptor()} picks between $REMOVE_ROW, $REPOST_OFF_ROW and $REPOST_ROW")
}

/** The row picked by the Boolean the call at [reposted] unboxes and the static the call at [ask] asks. */
private fun rowChoice(
    values: PostValues,
    reposted: Int,
    ask: Int,
    remove: FieldReference,
    off: FieldReference,
    repost: FieldReference,
): RowChoice {
    val lines = values.lines
    val answer = values.arguments(reposted).single()
    lines += "invoke-virtual { $answer }, $BOOLEAN_VALUE"
    lines += "move-result v0"
    lines += "if-nez v0, :reposted"
    lines += values.call(ask, values.arguments(ask))
    lines += "move-result v0"
    lines += "if-nez v0, :off"
    for ((label, row) in listOf(null to repost, ":off" to off, ":reposted" to remove)) {
        if (label != null) lines += label
        lines += "sget-object v0, ${row.text()}"
        lines += "return-object v0"
    }
    lines += ":none"
    lines += "const/4 v0, 0x0"
    lines += "return-object v0"
    // p0 comes after the locals, and every call stays a non-range one.
    if (values.locals + 1 > 16) values.refuse("needs more registers than the stub's calls reach")
    return RowChoice(lines, values.locals)
}

/**
 * Values the factory [create] reads off the post, built again as smali in [lines] from the post
 * alone: each a constant, a string or a call's answer, with its arguments built the same way, down
 * to the post the lookup at [postAt] answered, which the stub has in p0. Each is built once, and a
 * null answer goes to `:none`. v0 is left free.
 */
private class PostValues(private val create: Method, private val code: List<Instruction>, private val postAt: Int) {
    val lines = mutableListOf<String>()
    var locals = 1
        private set
    private val built = mutableMapOf<Int, String>()

    fun refuse(why: String): Nothing =
        throw PatchException("$PATCH: ${create.descriptor()} $why, so the repost row can't be picked again from the post")

    /** The registers the arguments of the call at [at] end up in, `this` first. */
    fun arguments(at: Int, depth: Int = 0): List<String> {
        val method = code[at].getReference<MethodReference>()!!
        if (method.parameterTypes.any { it.slots() == 2 }) refuse("hands ${method.descriptor()} a wide argument at $at")
        val count = method.parameterTypes.size + if (code[at].opcode == Opcode.INVOKE_STATIC) 0 else 1
        return (0 until count).map { value(at, code[at].argumentRegister(it)!!, depth + 1) }
    }

    /** The call at [at], made on [arguments]. */
    fun call(at: Int, arguments: List<String>): String {
        val method = code[at].getReference<MethodReference>()
        val invoke = INVOKES[code[at].opcode]
        if (method == null || invoke == null) refuse("makes a call at $at the stub won't repeat")
        return "$invoke { ${arguments.joinToString()} }, ${method.descriptor()}"
    }

    private fun fresh() = "v${locals++}"

    private fun value(at: Int, register: Int, depth: Int): String {
        if (depth > 8) refuse("reads the repost row's value in more steps than the stub repeats")
        val write = create.soleWrite(at, register) ?: refuse("doesn't set v$register for instruction $at in one place")
        if (write == postAt + 1) return "p0"
        built[write]?.let { return it }
        val instruction = code[write]
        return when (instruction.opcode) {
            in OBJECT_MOVES -> value(write, (instruction as TwoRegisterInstruction).registerB, depth + 1)
            in CONSTANTS -> fresh().also { lines += "const $it, ${(instruction as NarrowLiteralInstruction).narrowLiteral}" }
            Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO -> {
                val text = instruction.getReference<StringReference>()!!.string
                if (text.any { it < ' ' || it > '~' || it == '"' || it == '\\' }) refuse("loads a string at $write the stub won't copy")
                fresh().also { lines += "const-string $it, \"$text\"" }
            }
            Opcode.MOVE_RESULT_OBJECT -> {
                val made = call(write - 1, arguments(write - 1, depth))
                fresh().also {
                    lines += made
                    lines += "move-result-object $it"
                    lines += "if-eqz $it, :none"
                }
            }
            else -> refuse("sets v$register at $write in a way the stub won't repeat")
        }.also { built[write] = it }
    }
}

private val GOTOS = setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)
private val CONSTANTS = setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_HIGH16)

private val INVOKES = mapOf(
    Opcode.INVOKE_STATIC to "invoke-static",
    Opcode.INVOKE_VIRTUAL to "invoke-virtual",
    Opcode.INVOKE_INTERFACE to "invoke-interface",
)

/**
 * The repost menu's model, built the way the menu builds it: the handler's session and module and the
 * post's id go to the factory, through its constructor where it takes them (459) or into its fields
 * after a constructor taking nothing (through 458). Anything else the constructor takes is null, zero
 * or false, as the fields the stub left alone were before 459.
 */
private fun repostMenuModelSmali(targets: HoldToRepostTargets): String {
    val given = mapOf(
        targets.factoryPostId.text() to "p1",
        targets.factorySession.text() to "v0",
        targets.factoryModule.text() to "v1",
    )
    val parameters = targets.factoryInit.parameterTypes.map { it.toString() }
    val head = """
        check-cast p0, ${targets.tap.definingClass}
        iget-object v0, p0, ${targets.handlerSession.text()}
        iget-object v1, p0, ${targets.handlerModule.text()}
        new-instance v2, ${targets.factory}
    """
    val build = if (parameters.isEmpty()) {
        """
        invoke-direct { v2 }, ${targets.factoryInit.descriptor()}
        iput-object p1, v2, ${targets.factoryPostId.text()}
        iput-object v0, v2, ${targets.factorySession.text()}
        iput-object v1, v2, ${targets.factoryModule.text()}
        """
    } else {
        var register = 3
        val loads = parameters.mapIndexed { index, type ->
            val at = register
            register += type.slots()
            val source = targets.factoryStores[index]?.let { given[it.text()] }
            when {
                source != null -> "move-object/from16 v$at, $source"
                type == "J" || type == "D" -> "const-wide/16 v$at, 0x0"
                else -> "const/16 v$at, 0x0"
            }
        }
        loads.joinToString("\n") + "\ninvoke-direct/range { v2 .. v${register - 1} }, ${targets.factoryInit.descriptor()}\n"
    }
    return head + build + """
        invoke-virtual { v2 }, ${targets.create.descriptor()}
        move-result-object v0
        return-object v0
    """
}

/** Writes the extension's stubs: the model built and read, its repost, and the handler's tap. */
internal fun writeHoldToRepostStubs(targets: HoldToRepostTargets) {
    val handler = targets.tap.definingClass
    writeStub(HOLD_TO_REPOST, "repostMenuModel", 3 + targets.factoryInit.parameterTypes.sumOf { it.slots() } + 2,
        repostMenuModelSmali(targets))
    writeStub(HOLD_TO_REPOST, "post", 2, """
        check-cast p0, ${targets.model}
        iget-object v0, p0, ${targets.modelPost.text()}
        return-object v0
    """)
    writeStub(HOLD_TO_REPOST, "asksFirst", 2, """
        check-cast p0, ${targets.model}
        iget-boolean v0, p0, ${targets.modelAsksFirst.text()}
        return v0
    """)
    // The repost row the factory would pick for the post, picked again the same way.
    writeStub(HOLD_TO_REPOST, "offeredRow", targets.row.locals + 1, """
        check-cast p0, ${targets.modelPost.type}
        ${targets.row.lines.joinToString("\n")}
    """)
    writeStub(HOLD_TO_REPOST, "repostWith", 1, """
        check-cast p0, ${targets.model}
        invoke-static { p0 }, ${targets.repost.descriptor()}
        return-void
    """)
    // The tap's arguments as every layout passes them: kind, no repost snapshot, id, four nulls, and
    // the two flags it opens the menu on, then the permalink flag the hold had.
    writeStub(HOLD_TO_REPOST, "openMenu", 15, """
        move-object v0, p0
        check-cast v0, $handler
        move-object v1, p1
        check-cast v1, ${targets.tap.parameterTypes[0]}
        const/4 v2, 0x0
        move-object v3, p2
        const/4 v4, 0x0
        const/4 v5, 0x0
        const/4 v6, 0x0
        const/4 v7, 0x0
        const/4 v8, 0x1
        const/4 v9, 0x1
        move v10, p3
        invoke-virtual/range { v0 .. v10 }, ${targets.tap.descriptor()}
        return-void
    """)
}

/**
 * Whether the tap, handed no repost snapshot, never touches it: from the entry, following only the
 * null side of each test of the snapshot (or a copy of it), nothing reads it but those tests and
 * the copies themselves.
 */
private fun Method.skipsWithoutSnapshot(): Boolean {
    val flow = ControlFlow.of(this)
    val code = flow.instructions
    val start = 0 to setOf(parameterRegisterNumber(1))
    val seen = mutableSetOf(start)
    val pending = ArrayDeque(listOf(start))
    while (pending.isNotEmpty()) {
        val (at, holders) = pending.removeFirst()
        val instruction = code[at]
        val read = instruction.objectsRead() intersect holders
        var next = flow.normal[at]
        var after = holders.filterNot { instruction.writes(it) }.toSet()
        when {
            read.isEmpty() -> Unit
            // A null passes any cast and stays null.
            instruction.opcode == Opcode.CHECK_CAST -> after = holders
            instruction.opcode in OBJECT_MOVES -> after = after + (instruction as OneRegisterInstruction).registerA
            instruction.opcode == Opcode.IF_EQZ || instruction.opcode == Opcode.IF_NEZ -> {
                val jump = next.singleOrNull { it != at + 1 } ?: return false
                next = listOf(if (instruction.opcode == Opcode.IF_EQZ) jump else at + 1)
            }
            else -> return false
        }
        for (target in next) {
            val state = target to after
            if (seen.add(state)) pending += state
        }
    }
    return true
}

private val OBJECT_MOVES = setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16)

/**
 * The registers this instruction reads, as far as object registers go: a two-register arithmetic
 * op that also reads its destination never takes an object.
 */
private fun Instruction.objectsRead(): Set<Int> = when {
    opcode == Opcode.CHECK_CAST -> setOf((this as OneRegisterInstruction).registerA)
    else -> objectsReadByFormat()
}

private fun Instruction.objectsReadByFormat(): Set<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount).toSet()
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toSet()
    is ThreeRegisterInstruction -> setOfNotNull(registerB, registerC, registerA.takeUnless { opcode.setsRegister() })
    is TwoRegisterInstruction -> setOfNotNull(registerB, registerA.takeUnless { opcode.setsRegister() })
    is OneRegisterInstruction -> setOfNotNull(registerA.takeUnless { opcode.setsRegister() })
    else -> emptySet()
}

/** Methods outside the extension that load [value], each once. */
private fun methodsLoading(value: String): List<Method> =
    classDefByStrings(value, StringComparisonType.EQUALS)
        .filterNot { it.type.startsWith(EXTENSION_ROOT) }
        .flatMap { it.methods }
        .filter { it.loads(value) }
        .distinctBy { it.descriptor() }

private fun ClassDef.instanceFields(type: String): List<FieldReference> =
    fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == type }

/** The one instruction whose write [register] still holds at [at], or null when several can, or the method's entry. */
private fun Method.soleWrite(at: Int, register: Int): Int? =
    reaching(at, setOf(register)).takeIf { !it.fromEntry }?.writes?.singleOrNull()

private fun Method.loads(value: String): Boolean =
    implementation?.instructions?.any { it.getReference<StringReference>()?.string == value } == true

private fun Method.code(): List<Instruction> =
    implementation?.instructions?.toList() ?: throw PatchException("$PATCH: ${descriptor()} has no body")

private fun MethodReference.descriptor() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

private fun MethodReference.same(other: MethodReference) = descriptor() == other.descriptor()

/** Whether this calls the post repository or, since 460 inlined the repost's call, reads its session. */
private fun Instruction.usesPostRepository(): Boolean =
    (getReference<MethodReference>()?.definingClass ?: getReference<FieldReference>()?.definingClass) == POST_REPOSITORY

private fun FieldReference.text() = "$definingClass->$name:$type"

/** The registers a value of this type takes: two for a long or a double. */
private fun CharSequence.slots(): Int = if (toString() == "J" || toString() == "D") 2 else 1

private val FIELD_STORES = setOf(
    Opcode.IPUT, Opcode.IPUT_WIDE, Opcode.IPUT_OBJECT, Opcode.IPUT_BOOLEAN, Opcode.IPUT_BYTE, Opcode.IPUT_CHAR, Opcode.IPUT_SHORT,
)
