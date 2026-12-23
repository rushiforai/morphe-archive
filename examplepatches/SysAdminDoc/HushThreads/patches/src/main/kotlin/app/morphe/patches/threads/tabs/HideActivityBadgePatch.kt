/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 *
 * Found by reading 457.0.0.57.74 (2026-11-30). HushGram got the same ask for Instagram's heart.
 */
package app.morphe.patches.threads.tabs

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.threads.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.threads.misc.extension.classesNoted
import app.morphe.patches.threads.misc.extension.enableStatus
import app.morphe.patches.threads.misc.extension.holdsNote
import app.morphe.patches.threads.misc.extension.invokeStaticAt
import app.morphe.patches.threads.misc.extension.localRegisterCount
import app.morphe.patches.threads.misc.extension.parameterRegisterNumber
import app.morphe.patches.threads.misc.extension.requireParameterIntact
import app.morphe.patches.threads.misc.extension.requireStatusMethod
import app.morphe.patches.threads.misc.extension.requireThisIntact
import app.morphe.patches.threads.misc.extension.threadsExtensionPatch
import app.morphe.patches.threads.misc.extension.writeStub
import app.morphe.patches.threads.misc.settings.EXTENSION_ROOT
import app.morphe.patches.threads.misc.settings.settingsPatch
import app.morphe.util.findMutableMethodOf
import app.morphe.util.getReference
import app.morphe.util.singleOrPatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val PATCH = "Hide the Activity badge"
internal const val ACTIVITY_BADGE = "$EXTENSION_PACKAGE/tabs/ActivityBadge;"
internal const val BADGE_HOOK = "$ACTIVITY_BADGE->badge(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"

/** The note Compose keeps for the function that draws one tab of the bottom bar, its badge included. */
internal const val BDS_TAB_BAR_BUTTON = "com.instagram.barcelona.bds.components.navigation.tabbar.BdsTabBarButton (BdsTabBar.kt:96)"

/**
 * The Activity tab's screen name, one of the names Threads gives each tab of the bottom bar. 460
 * dropped the "activity_feed_tab" the patch went by up to 459, and gives each tab a route instead.
 */
internal const val ACTIVITY_TAB = "ig_text_newsfeed_you"

/** The other tabs' screen names in the same table, so the table found is the bar's own. */
internal val OTHER_TABS = listOf("ig_text_feed_timeline", "ig_text_feed_slide_inbox", "ig_text_feed_self_profile")

private const val STRING = "Ljava/lang/String;"

/**
 * What the hook needs from the bottom bar: the tab item interface [tab], its getter [idGetter] for
 * the tab's id of type [id], the id's field [nameField] holding names like [ACTIVITY_TAB], the badge
 * type [badge], the static field [none] holding Threads' "no badge", and the badge [getters] of the
 * tab items, each with the one `return-object` the hook goes in front of.
 */
internal class TabBadges(
    val tab: String,
    val idGetter: String,
    val id: String,
    val nameField: String,
    val badge: String,
    val none: String,
    val getters: List<Pair<Method, Int>>,
)

/**
 * Hides the red dot or count on the Activity (heart) tab (#33).
 *
 * Each tab of the bottom bar is an item Threads asks for its badge: a shared "no badge" object, a
 * dot, or a number. The function that draws one tab, BdsTabBarButton, takes that badge, and so do
 * the bar's long-press and accessibility code. The patch puts the extension at the end of every
 * tab item's badge getter, with the item, so every reader gets the same answer: Threads' own "no
 * badge" for the Activity tab while the switch is on, and the real badge for every other tab.
 *
 * The tab is told apart by its id, which holds the screen name Threads gives each tab in one table
 * ([ACTIVITY_TAB] and [OTHER_TABS]). Opening Activity still loads what's new. Tapping the
 * tab only reports a smaller badge count to Meta's tab-click logging.
 *
 * Everything is found by what it is: the table by its tab names, the id class by the table's
 * constructor call, the tab item interface by its getter for that id, the badge type by being both
 * one of that interface's answers and a parameter of the function carrying [BDS_TAB_BAR_BUTTON], and
 * "no badge" by being the badge with no fields of its own. Each getter has to be a plain getter with
 * `this` intact where it returns, or the patch refuses before anything changes.
 */
@Suppress("unused")
val hideActivityBadgePatch = patch(
    name = PATCH,
    description = "Takes the red dot or number off the Activity (heart) tab, so new replies and likes don't show a " +
        "badge every time you open Threads. Messages keep theirs. Starts off. Turn it on in HushThreads settings > " +
        "Appearance.",
) {
    category("Interface")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("hideActivityBadge")
        val tabs = tabBadges()
        // Read before the first change, so a refusal leaves Threads and the extension as they were.
        val hooks = tabs.getters.map { (getter, at) ->
            val self = getter.localRegisterCount()
            val answer = (getter.implementation!!.instructions.toList()[at] as OneRegisterInstruction).registerA
            Triple(getter, at, getter.invokeStaticAt("$PATCH: the badge getter", at, BADGE_HOOK, listOf(self, answer)) +
                "\nmove-result-object v$answer\ncheck-cast v$answer, ${tabs.badge}")
        }

        writeStub(
            ACTIVITY_BADGE, "tabName", 2,
            """
                instance-of v0, p0, ${tabs.tab}
                if-eqz v0, :none
                check-cast p0, ${tabs.tab}
                invoke-interface { p0 }, ${tabs.tab}->${tabs.idGetter}()${tabs.id}
                move-result-object v0
                if-eqz v0, :none
                iget-object v0, v0, ${tabs.nameField}
                return-object v0
                :none
                const/4 v0, 0x0
                return-object v0
            """,
        )
        writeStub(
            ACTIVITY_BADGE, "noBadge", 1,
            """
                sget-object v0, ${tabs.none}
                return-object v0
            """,
        )
        hooks.forEach { (getter, at, smali) ->
            mutableClassDefBy(getter.definingClass).findMutableMethodOf(getter).addInstructions(at, smali)
        }
        enableStatus("hideActivityBadge")
    }
}

/** Finds and checks everything the hook needs, changing nothing. */
internal fun tabBadges(): TabBadges {
    val tables = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith(EXTENSION_ROOT)) return@classDefForEach
        val strings = classDef.methods.singleOrNull { it.name == "<clinit>" }?.strings() ?: return@classDefForEach
        // Threads also numbers its screens by the same names, in a map it hands each name to a
        // helper for. Only the bar's table makes something of its own out of the name.
        if (ACTIVITY_TAB in strings && OTHER_TABS.all { it in strings } && classDef.activityIdCall() != null) tables += classDef
    }
    val table = tables.map { it.type }
        .singleOrPatchException("$PATCH: the table of the bottom bar's tabs, the class naming \"$ACTIVITY_TAB\" and ${OTHER_TABS.joinToString()}")
    val (id, nameField) = activityIdName(classDefBy(table))

    val button = classesNoted(BDS_TAB_BAR_BUTTON)
        .flatMap { it.methods }
        .filter { it.holdsNote(BDS_TAB_BAR_BUTTON) }
        .distinctBy { "${it.definingClass}->${it.name}${it.parameterTypes.joinToString("")}${it.returnType}" }
        .singleOrPatchException("$PATCH: the tab button, the method holding \"$BDS_TAB_BAR_BUTTON\"")
    // The badge is an interface the button takes; the button's booleans and ints aren't badges,
    // and some builds' tab item interface has getters answering those too.
    val buttonTakes = button.parameterTypes.map { it.toString() }.toSet()
        .filter { type -> classDefByOrNull(type)?.let { AccessFlags.INTERFACE.isSet(it.accessFlags) } == true }
        .toSet()
    fun Method.answersTheButton() =
        parameterTypes.isEmpty() && AccessFlags.ABSTRACT.isSet(accessFlags) && returnType in buttonTakes

    // Some builds have a second interface with a getter for the tab id (the same name, so Redex
    // renamed them together); only the tab item's own also answers a type the tab button takes.
    val interfaces = mutableListOf<Pair<String, String>>()
    val subInterfaces = mutableMapOf<String, List<String>>()
    classDefForEach { classDef ->
        if (!AccessFlags.INTERFACE.isSet(classDef.accessFlags) || classDef.type.startsWith(EXTENSION_ROOT)) return@classDefForEach
        subInterfaces[classDef.type] = classDef.interfaces.toList()
        if (classDef.methods.none { it.answersTheButton() }) return@classDefForEach
        classDef.methods.filter { it.parameterTypes.isEmpty() && it.returnType == id && AccessFlags.ABSTRACT.isSet(it.accessFlags) }
            .forEach { interfaces += classDef.type to it.name }
    }
    val (tab, idGetter) = interfaces.singleOrPatchException(
        "$PATCH: the tab item interface, the one with a getter for the tab id $id and one answering a type the tab button takes",
    )
    // The tab item interface and every interface extending it, however deep.
    val tabTypes = mutableSetOf(tab)
    while (true) {
        val more = subInterfaces.filter { (type, supers) -> type !in tabTypes && supers.any { it in tabTypes } }.keys
        if (more.isEmpty()) break
        tabTypes += more
    }

    val badgeGetter = classDefBy(tab).methods.filter { it.answersTheButton() }
        .singleOrPatchException("$PATCH: the tab item's badge getter, the one answering an interface the tab button takes")
    val badge = badgeGetter.returnType
    if (classDefByOrNull(badge)?.let { AccessFlags.INTERFACE.isSet(it.accessFlags) } != true) {
        throw PatchException("$PATCH: the badge type $badge isn't an interface")
    }

    val badgeKinds = mutableListOf<ClassDef>()
    val items = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith(EXTENSION_ROOT)) return@classDefForEach
        if (badge in classDef.interfaces) badgeKinds += classDef
        if (!AccessFlags.INTERFACE.isSet(classDef.accessFlags) && classDef.interfaces.any { it in tabTypes }) items += classDef
    }
    val none = badgeKinds.mapNotNull { it.noneField() }
        .singleOrPatchException("$PATCH: \"no badge\", the badge kind with no fields of its own, kept in a static field")
    if (items.isEmpty()) throw PatchException("$PATCH: nothing implements the tab item interface $tab")

    val getters = items.sortedBy { it.type }.map { item ->
        val getter = item.methods.singleOrNull {
            it.name == badgeGetter.name && it.parameterTypes.isEmpty() && it.returnType == badge && it.implementation != null
        } ?: throw PatchException("$PATCH: the tab item ${item.type} has no badge getter ${badgeGetter.name}() of its own")
        getter to getter.returnAt()
    }
    return TabBadges(tab, idGetter, id, nameField, badge, none, getters)
}

/**
 * Where this table's static initializer loads [ACTIVITY_TAB] and the constructor call it hands the
 * name to, or null when the first thing it calls after the load isn't a constructor.
 */
private fun ClassDef.activityIdCall(): Pair<Int, Int>? {
    val body = methods.singleOrNull { it.name == "<clinit>" }?.implementation?.instructions?.toList() ?: return null
    val named = body.indices.singleOrNull {
        body[it].opcode == Opcode.CONST_STRING && body[it].getReference<StringReference>()?.string == ACTIVITY_TAB
    } ?: return null
    val called = (named + 1 until body.size).firstOrNull { body[it].getReference<MethodReference>() != null } ?: return null
    if (body[called].opcode != Opcode.INVOKE_DIRECT || body[called].getReference<MethodReference>()?.name != "<init>") return null
    return named to called
}

/**
 * The Activity tab's id type and the field holding its screen name: [table]'s static initializer
 * puts [ACTIVITY_TAB] in a register and passes it to the next constructor it calls, and that
 * constructor stores the argument in one String field.
 */
private fun activityIdName(table: ClassDef): Pair<String, String> {
    val init = table.methods.single { it.name == "<clinit>" }
    val body = init.implementation!!.instructions.toList()
    val (named, made) = table.activityIdCall()
        ?: throw PatchException("$PATCH: ${table.type} makes no tab id after loading \"$ACTIVITY_TAB\"")
    val register = (body[named] as OneRegisterInstruction).registerA
    val call = body[made] as? FiveRegisterInstruction
        ?: throw PatchException("$PATCH: ${table.type} hands a tab id more names than the patch knows")
    val constructor = body[made].getReference<MethodReference>()!!
    val written = (named + 1 until made).any { (body[it] as? OneRegisterInstruction)?.registerA == register && body[it].opcode.setsRegister() }
    // The new id itself comes first, then one register for each parameter, none of them wide.
    val takes = constructor.parameterTypes.map { it.toString() }
    val handed = listOf(call.registerD, call.registerE, call.registerF, call.registerG).take(call.registerCount - 1)
    val slot = handed.indexOf(register)
    if (written || takes.any { it == "J" || it == "D" } || handed.size != takes.size || slot < 0 || takes[slot] != STRING) {
        throw PatchException("$PATCH: ${table.type} doesn't pass \"$ACTIVITY_TAB\" as a name of a tab id")
    }
    val id = constructor.definingClass
    val init2 = classDefBy(id).methods.singleOrNull {
        it.name == "<init>" && it.parameterTypes.map { type -> type.toString() } == takes
    } ?: throw PatchException("$PATCH: the tab id $id has no constructor ${constructor.parameterTypes}")
    val name = init2.parameterRegisterNumber(slot)
    val stores = init2.implementation!!.instructions.withIndex().filter { (_, instruction) ->
        instruction.opcode == Opcode.IPUT_OBJECT && (instruction as TwoRegisterInstruction).registerA == name &&
            instruction.getReference<FieldReference>()?.let { it.definingClass == id && it.type == STRING } == true
    }
    val store = stores.singleOrPatchException("$PATCH: the tab id's field for its screen name")
    init2.requireParameterIntact("$PATCH: the tab id's constructor", slot, listOf(store.index))
    val field = store.value.getReference<FieldReference>()!!
    return id to "$id->${field.name}:${field.type}"
}

/** This badge kind's static field holding its one instance, when it's a kind with no fields of its own. */
private fun ClassDef.noneField(): String? {
    if (fields.any { !AccessFlags.STATIC.isSet(it.accessFlags) }) return null
    val field = fields.singleOrNull { AccessFlags.STATIC.isSet(it.accessFlags) && it.type == type } ?: return null
    return "$type->${field.name}:${field.type}"
}

/**
 * The index of a badge getter's one `return-object`, refused unless the getter runs straight
 * through to it with `this` intact. Code put in front of an instruction a branch lands on would be
 * jumped over, so a getter with a branch, a switch or a try block is refused too.
 */
private fun Method.returnAt(): Int {
    val implementation = implementation!!
    val body = implementation.instructions.toList()
    val returns = body.indices.filter { body[it].opcode == Opcode.RETURN_OBJECT }
    val at = returns.singleOrPatchException("$PATCH: the return of $definingClass->$name")
    if (body.any { it is OffsetInstruction } || implementation.tryBlocks.isNotEmpty()) {
        throw PatchException("$PATCH: $definingClass->$name isn't a plain getter, it branches or catches")
    }
    requireThisIntact("$PATCH: the badge getter", listOf(at))
    return at
}

private fun Method.strings(): Set<String> =
    implementation?.instructions?.mapNotNull { it.getReference<StringReference>()?.string }?.toSet().orEmpty()
