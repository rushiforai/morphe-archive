/*
 * Ported and adapted for KazeXor Patches (Threads X0R) from
 * https://github.com/SysAdminDoc/HushThreads (GPL-3.0).
 * Original upstream copyright and license notices preserved below.
 */
/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 *
 * Found by reading 457.0.0.57.74 (2026-11-30). HushGram got the same ask for Instagram's heart.
 */
package app.zaxor.patches.threads.tabs

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.threads.compat.AppCompatibilities
import app.zaxor.patches.threads.misc.extension.EXTENSION_PACKAGE
import app.zaxor.patches.threads.misc.extension.classesNoted
import app.zaxor.patches.threads.misc.extension.enableStatus
import app.zaxor.patches.threads.misc.extension.holdsNote
import app.zaxor.patches.threads.misc.extension.invokeStaticAt
import app.zaxor.patches.threads.misc.extension.localRegisterCount
import app.zaxor.patches.threads.misc.extension.parameterRegisterNumber
import app.zaxor.patches.threads.misc.extension.requireParameterIntact
import app.zaxor.patches.threads.misc.extension.requireStatusMethod
import app.zaxor.patches.threads.misc.extension.requireThisIntact
import app.zaxor.patches.threads.misc.extension.threadsExtensionPatch
import app.zaxor.patches.threads.misc.extension.writeStub
import app.zaxor.patches.threads.misc.settings.EXTENSION_ROOT
import app.zaxor.patches.threads.misc.settings.settingsPatch
import app.zaxor.patches.threads.util.findMutableMethodOf
import app.zaxor.patches.threads.util.getReference
import app.zaxor.patches.threads.util.singleOrPatchException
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

/** The Activity tab's id, the first of the names Threads gives each tab of the bottom bar. */
internal const val ACTIVITY_TAB = "activity_feed_tab"

/** The other tabs the same table names, so the table found is the bar's own. */
internal val OTHER_TABS = listOf("home_tab", "inbox_tab", "my_profile_tab")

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
 * The tab is told apart by its id, the first of four names Threads gives each tab in one table
 * ([ACTIVITY_TAB], "inbox_tab" and the rest). Opening Activity still loads what's new. Tapping the
 * tab only reports a smaller badge count to Meta's tab-click logging.
 *
 * Everything is found by what it is: the table by its tab names, the id class by the table's
 * constructor call, the tab item interface by its getter for that id, the badge type by being both
 * one of that interface's answers and a parameter of the function carrying [BDS_TAB_BAR_BUTTON], and
 * "no badge" by being the badge with no fields of its own. Each getter has to be a plain getter with
 * `this` intact where it returns, or the patch refuses before anything changes.
 */
@Suppress("unused")
val hideActivityBadgePatch = bytecodePatch(
    name = PATCH,
    description = "Takes the red dot or number off the Activity (heart) tab, so new replies and likes don't show a " +
        "badge every time you open Threads. Messages keep theirs. Starts off. Turn it on in Threads X0R settings > " +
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
internal fun BytecodePatchContext.tabBadges(): TabBadges {
    val tables = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith(EXTENSION_ROOT)) return@classDefForEach
        val strings = classDef.methods.singleOrNull { it.name == "<clinit>" }?.strings() ?: return@classDefForEach
        if (ACTIVITY_TAB in strings && OTHER_TABS.all { it in strings }) tables += classDef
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
 * The Activity tab's id type and the field holding its first name: [table]'s static initializer
 * puts [ACTIVITY_TAB] in a register and passes it as the first argument of the next constructor it
 * calls, and that constructor stores its first argument in one String field.
 */
private fun BytecodePatchContext.activityIdName(table: ClassDef): Pair<String, String> {
    val init = table.methods.single { it.name == "<clinit>" }
    val body = init.implementation!!.instructions.toList()
    val named = body.indices.filter {
        body[it].opcode == Opcode.CONST_STRING && body[it].getReference<StringReference>()?.string == ACTIVITY_TAB
    }.singleOrPatchException("$PATCH: the load of \"$ACTIVITY_TAB\" in ${table.type}")
    val register = (body[named] as OneRegisterInstruction).registerA
    val made = (named + 1 until body.size).firstOrNull {
        body[it].opcode == Opcode.INVOKE_DIRECT && body[it].getReference<MethodReference>()?.name == "<init>"
    } ?: throw PatchException("$PATCH: ${table.type} makes no tab id after loading \"$ACTIVITY_TAB\"")
    val call = body[made] as FiveRegisterInstruction
    val constructor = body[made].getReference<MethodReference>()!!
    val written = (named + 1 until made).any { (body[it] as? OneRegisterInstruction)?.registerA == register && body[it].opcode.setsRegister() }
    if (call.registerCount < 2 || call.registerD != register || written || constructor.parameterTypes.firstOrNull()?.toString() != STRING) {
        throw PatchException("$PATCH: ${table.type} doesn't pass \"$ACTIVITY_TAB\" as the first name of a tab id")
    }
    val id = constructor.definingClass
    val init2 = classDefBy(id).methods.singleOrNull {
        it.name == "<init>" && it.parameterTypes.map { type -> type.toString() } == constructor.parameterTypes.map { type -> type.toString() }
    } ?: throw PatchException("$PATCH: the tab id $id has no constructor ${constructor.parameterTypes}")
    val first = init2.parameterRegisterNumber(0)
    val stores = init2.implementation!!.instructions.withIndex().filter { (_, instruction) ->
        instruction.opcode == Opcode.IPUT_OBJECT && (instruction as TwoRegisterInstruction).registerA == first &&
            instruction.getReference<FieldReference>()?.let { it.definingClass == id && it.type == STRING } == true
    }
    val store = stores.singleOrPatchException("$PATCH: the tab id's field for its first name")
    init2.requireParameterIntact("$PATCH: the tab id's constructor", 0, listOf(store.index))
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
