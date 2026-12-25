package app.hushmessenger.patches.controls

import app.hushmessenger.patches.isExtension
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.lang.ref.WeakReference

internal const val HOST_SCREENS = "Lapp/hushmessenger/extension/HostScreens;"
internal const val BUNDLED_CONTROLS = "$HOST_SCREENS->bundledControls()Ljava/lang/String;"
internal const val ORIGINAL_BUILD = "$HOST_SCREENS->originalBuild()Ljava/lang/String;"
internal val FACTORY_TYPE = "L${APP_COMPONENT_FACTORY.replace('.', '/')};"
internal val INSTANTIATE_ACTIVITY =
    "$FACTORY_TYPE->instantiateActivity(Ljava/lang/ClassLoader;Ljava/lang/String;Landroid/content/Intent;)Landroid/app/Activity;"
internal val INSTANTIATE_APPLICATION =
    "$FACTORY_TYPE->instantiateApplication(Ljava/lang/ClassLoader;Ljava/lang/String;)Landroid/app/Application;"

/** Controls that applied in this run, written into HostScreens for installs that keep the stock manifest. */
internal val bundledControls = sortedSetOf<String>()

private fun factoryChanged(): Nothing = throw PatchException(
    "Messenger controls: the app component factory differs from the tested build. Start with an unmodified supported APK.",
)

internal fun validateFactory(activity: MutableMethod, application: MutableMethod) {
    if (activity.hookId() != INSTANTIATE_ACTIVITY || application.hookId() != INSTANTIATE_APPLICATION ||
        AccessFlags.STATIC.isSet(activity.accessFlags) || AccessFlags.STATIC.isSet(application.accessFlags)) factoryChanged()
    activity.validateScratch()
    val instructions = application.implementation?.instructions?.toList() ?: factoryChanged()
    // One straight-line exit, so a call placed just before it runs on every path.
    if (instructions.count { it.opcode == Opcode.RETURN_OBJECT } != 1 || instructions.any { it is OffsetInstruction }) factoryChanged()
}

/**
 * The factory creates every activity and the Application. It now asks HostScreens first, so a stock host started with
 * the screen extra becomes HushMessenger settings or restart, and it hands the new Application over for late setup.
 */
internal fun injectFactory(activity: MutableMethod, application: MutableMethod) {
    validateFactory(activity, application)
    activity.addInstructionsWithLabels(0, """
        invoke-static/range {p2 .. p3}, $HOST_SCREENS->activityFor(Ljava/lang/String;Landroid/content/Intent;)Landroid/app/Activity;
        move-result-object v0
        if-eqz v0, :stock_behavior
        return-object v0
    """.trimIndent(), ExternalLabel("stock_behavior", activity.getInstruction(0)))
    val exit = application.implementation!!.instructions.indexOfFirst { it.opcode == Opcode.RETURN_OBJECT }
    val app = application.getInstruction<OneRegisterInstruction>(exit).registerA
    application.addInstructions(exit, "invoke-static/range {v$app .. v$app}, $HOST_SCREENS->applicationCreated(Landroid/app/Application;)V")
}

internal fun MutableMethod.writeBundledControls(keys: Collection<String>) {
    val instructions = implementation?.instructions?.toList().orEmpty()
    val constant = instructions.getOrNull(0) as? OneRegisterInstruction
    val exit = instructions.getOrNull(1) as? OneRegisterInstruction
    if (hookId() != BUNDLED_CONTROLS || instructions.size != 2 || instructions[0].opcode != Opcode.CONST_STRING ||
        instructions[1].opcode != Opcode.RETURN_OBJECT || constant == null || constant.registerA != exit?.registerA ||
        (instructions[0] as? ReferenceInstruction)?.reference !is StringReference) {
        throw PatchException("Messenger controls: the extension's control list differs from this patch version")
    }
    replaceInstruction(0, "const-string v${constant.registerA}, \"${keys.sorted().joinToString(",")}\"")
}

/**
 * "591.1.0.72.94|348119500|base": the build being patched and the mapping its hooks come from ("base", or the lowest
 * version code of the builds that share another profile). Settings' reports show it, since Spoof package version changes
 * Android's version code and a Root Mount install has no patched manifest to read. A name or code of any other shape
 * gives "", which the reports show as unknown; a report line never stops a patch.
 */
internal fun originalBuild(versionName: String?, versionCode: String?, profiles: Map<Int, ControlProfile> = controlProfilesInUse): String {
    if (versionName?.matches(Regex("[0-9][0-9A-Za-z.]{0,31}")) != true || versionCode?.matches(Regex("[1-9][0-9]{0,9}")) != true ||
        versionCode.toLongOrNull()?.let { it > Int.MAX_VALUE } != false) return ""
    val profile = controlProfileFor(versionCode, profiles)
    val mapping = if (profile === BASE_PROFILE) "base" else profiles.filterValues { it === profile }.keys.min().toString()
    return "$versionName|$versionCode|$mapping"
}

/** Writes [value] as what HostScreens.originalBuild returns. Its stock body is one constant string and the return. */
internal fun MutableMethod.writeOriginalBuild(value: String) {
    val instructions = implementation?.instructions?.toList().orEmpty()
    val constant = instructions.getOrNull(0) as? OneRegisterInstruction
    val exit = instructions.getOrNull(1) as? OneRegisterInstruction
    if (hookId() != ORIGINAL_BUILD || instructions.size != 2 || instructions[0].opcode != Opcode.CONST_STRING ||
        instructions[1].opcode != Opcode.RETURN_OBJECT || constant == null || constant.registerA != exit?.registerA ||
        (instructions[0] as? ReferenceInstruction)?.reference !is StringReference) {
        throw PatchException("Messenger controls: the extension's build record differs from this patch version")
    }
    replaceInstruction(0, "const-string v${constant.registerA}, \"$value\"")
}

/** Records an applied control in the patched code, which Root Mount installs read instead of the manifest. */
internal fun recordControl(key: String) {
    bundledControls.add(key)
    mutableClassDefBy(HOST_SCREENS).methods.single { it.hookId() == BUNDLED_CONTROLS }.writeBundledControls(bundledControls)
}

internal fun hookScreenHosts() {
    val factory = runCatching { mutableClassDefBy(FACTORY_TYPE) }.getOrElse { factoryChanged() }
    val activity = factory.methods.singleOrNull { it.hookId() == INSTANTIATE_ACTIVITY } ?: factoryChanged()
    val application = factory.methods.singleOrNull { it.hookId() == INSTANTIATE_APPLICATION } ?: factoryChanged()
    injectFactory(activity, application)
}

private const val SHORTCUT_MANAGER = "Landroid/content/pm/ShortcutManager;"

/** Messenger's launcher shortcut writes, each with the HostScreens call that makes it and then puts the pair back on top. */
internal val SHORTCUT_WRITES = mapOf(
    "$SHORTCUT_MANAGER->pushDynamicShortcut(Landroid/content/pm/ShortcutInfo;)V" to
        "$HOST_SCREENS->messengerPushed(${SHORTCUT_MANAGER}Landroid/content/pm/ShortcutInfo;)V",
    "$SHORTCUT_MANAGER->addDynamicShortcuts(Ljava/util/List;)Z" to "$HOST_SCREENS->messengerAdded(${SHORTCUT_MANAGER}Ljava/util/List;)Z",
    "$SHORTCUT_MANAGER->setDynamicShortcuts(Ljava/util/List;)Z" to "$HOST_SCREENS->messengerSet(${SHORTCUT_MANAGER}Ljava/util/List;)Z",
)

/** SHORTCUT_WRITES by reference, so the scan of every method only builds an id for a call with one of their names. */
private val shortcutWriteCalls = MemberTable(SHORTCUT_WRITES)

/** The shortcut writes in this method by index, each with its replacement on the same registers. */
internal fun Method.shortcutWrites(): Map<Int, String> {
    val writes = linkedMapOf<Int, String>()
    for ((index, instruction) in implementation?.instructions?.toList().orEmpty().withIndex()) {
        if (instruction.opcode != Opcode.INVOKE_VIRTUAL && instruction.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
        val helper = shortcutWriteCalls[(instruction as ReferenceInstruction).reference] ?: continue
        writes[index] = when (instruction) {
            is RegisterRangeInstruction ->
                "invoke-static/range {v${instruction.startRegister} .. v${instruction.startRegister + instruction.registerCount - 1}}, $helper"
            is FiveRegisterInstruction -> "invoke-static {v${instruction.registerC}, v${instruction.registerD}}, $helper"
            else -> continue
        }
    }
    return writes
}

/** Each shortcut write in this method goes through HostScreens instead. The call keeps its size, so nothing moves. */
internal fun MutableMethod.followShortcutWrites(): Int {
    val writes = shortcutWrites()
    for ((index, call) in writes) replaceInstruction(index, call)
    return writes.size
}

/**
 * Messenger pushes a conversation shortcut on top of its icon for each message, in the background too, and the pair
 * slipped down until Messenger next left the screen. Every write outside the extension now puts it back right after.
 * A build without any still patches, and the pair then goes back on top at each start and leave as before.
 */
internal fun followShortcutWrites(classes: Iterable<ClassDef>) {
    var count = 0
    for ((type, writers) in shortcutWritersFor(classes))
        for (method in mutableClassDefBy(type).methods) if (method.hookId() in writers) count += method.followShortcutWrites()
    java.util.logging.Logger.getLogger("").info("Launcher shortcuts: $count of Messenger's writes keep the pair on top")
}

/** The methods outside the extension that write launcher shortcuts, by class. HostScreens' own writes stay as they are. */
internal fun shortcutWriters(classes: Iterable<ClassDef>): Map<String, Set<String>> =
    writersOf(classes.filterNot { it.isExtension() }.flatMap { cls -> cls.methods.map { cls to it } })

/**
 * [shortcutWriters] of the classes findControls walked, which it found from the few methods its walk said may call one,
 * so they aren't all read again; null for any other classes. Kept for one patch run and only weakly tied to the classes.
 */
internal var walkedShortcutWriters: Pair<WeakReference<Iterable<ClassDef>>, Map<String, Set<String>>>? = null

/** Called in findControls' walk. Nothing that runs before followShortcutWrites adds or drops a shortcut write. */
internal fun keepShortcutWriters(classes: Iterable<ClassDef>) {
    walkedShortcutWriters = WeakReference(classes) to writersOf(codeReferrers(classes, methods = SHORTCUT_WRITES.keys))
}

/** What findControls' walk kept for [classes], used once, or [shortcutWriters] when it walked other classes or none. */
internal fun shortcutWritersFor(classes: Iterable<ClassDef>): Map<String, Set<String>> {
    val walked = walkedShortcutWriters
    walkedShortcutWriters = null
    return walked?.takeIf { it.first.get() === classes }?.second ?: shortcutWriters(classes)
}

/** The writers among [sites], by class type in class order, as shortcutWriters always listed them. */
private fun writersOf(sites: List<Pair<ClassDef, Method>>): Map<String, Set<String>> {
    val runs = mutableListOf<Pair<ClassDef, MutableSet<String>>>()
    for ((cls, method) in sites) {
        if (cls.isExtension() || method.shortcutWrites().isEmpty()) continue
        if (runs.lastOrNull()?.first !== cls) runs.add(cls to mutableSetOf())
        runs.last().second.add(method.hookId())
    }
    return runs.associate { (cls, writers) -> cls.type to writers }
}
