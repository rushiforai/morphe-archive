/*
 * Patches for tvQuickActions Pro.
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.tvqa.patches.tvquickactions

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.registersUsed
import app.tvqa.patches.shared.Constants.TVQUICKACTIONS
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/** The app's own package. Every "stop an app" action builds a shell command around one. */
private const val OWN_PACKAGE = "dev.vodik7.tvquickactions"

/** The action the service answers to when it is asked to run a command over ADB. */
private const val RUN_COMMAND = "$OWN_PACKAGE.RUN_COMMAND"

/**
 * The part of every command that stops the app: `am force-stop` followed by the package. Every
 * place that stops an app builds `am force-stop <package>`, so this substring identifies a command
 * that targets the app itself - whether it stops the app alone, or, as the restart action does,
 * follows the stop with a start.
 */
private const val STOP_COMMAND = "am force-stop $OWN_PACKAGE"

/** The broadcast the receiver answers to when its "stop recent apps" action runs. */
private const val STOP_RECENT_APPS = "$OWN_PACKAGE.STOP_RECENT_APPS"

private const val ADB_SERVICE = "Ldev/vodik7/tvquickactions/services/AdbLibService;"
private const val STRING = "Ljava/lang/String;"
private const val INTENT = "Landroid/content/Intent;"
private const val RECENT_APPS_LIST = "Ljava/util/concurrent/CopyOnWriteArrayList;"

/**
 * "Stop recent apps" stops every app in the recents list, and the app is in that list itself. With
 * an ADB connection up - which is exactly what makes the command work at all - the action stops
 * the app that issued it: it restarts, the action runs again, and the app loops every few seconds.
 *
 * Three things are patched, because the app stops apps by three routes:
 *
 * - Every built-in route ends in `am force-stop <package>` handed to AdbLibService, which runs it
 *   over ADB. The command runner drops a command that stops the app's own package, so no action -
 *   Stop recent apps, Restart app, Force stop app, or a button mapped to one - can stop the app.
 * - A custom "ADB command" action does not use AdbLibService: it goes through the shell helper
 *   `util.K.K`, which talks to the ADB connection directly. That helper drops the same command,
 *   and logs it, because an action can build the command from variables and only the resolved
 *   string is known there.
 * - When ADB is not in use the same action instead calls `killBackgroundProcesses` for each app in
 *   the recents list. The app is taken out of that list as well.
 *
 * The app only excludes the *foreground* app, and only when "Don't kill foreground app" is on, so
 * that preference is not enough on its own: a trigger that fires while the app is in the
 * background, or a stale foreground package, still lets the app stop itself.
 */
@Suppress("unused")
val neverStopItselfPatch = bytecodePatch(
    name = "Never stop itself",
    description = "Keeps the app from stopping its own package. Stop recent apps, Restart app and " +
            "Force stop app all end in `am force-stop <package>` run over ADB, and the app is in " +
            "the recents list it works from, so once an ADB connection is up the app stops " +
            "itself, restarts, and loops every few seconds. The app only skips the foreground " +
            "app, and only when the matching preference is enabled, so this covers what the " +
            "preference does not. Custom ADB command actions are covered too, and such a " +
            "command is logged under the TVQA-GUARD tag before it is dropped.",
    default = true
) {
    compatibleWith(TVQUICKACTIONS)

    execute {
        blockOwnStopCommand()
        blockOwnStopInShellHelpers()
        blockOwnPackageInRecentApps()
    }
}

/**
 * Drops a command that stops the app's own package before it reaches the shell.
 *
 * Every place that stops an app hands its command to this one method, so guarding it here covers
 * all of them at once.
 */
private fun app.morphe.patcher.patch.BytecodePatchContext.blockOwnStopCommand() {
    val service = mutableClassDefBy(ADB_SERVICE)

    val startCommand = service.methods.firstOrNull { it.name == "onStartCommand" }
        ?: throw PatchException("Could not find AdbLibService.onStartCommand")

    val instructions = startCommand.implementation?.instructions?.toList()
        ?: throw PatchException("AdbLibService.onStartCommand has no body")

    val actionIndex = instructions.indexOfFirst { it.stringConstant() == RUN_COMMAND }
    if (actionIndex < 0) throw PatchException("Could not find the run command action")

    // The runner is reached through a different path in each build, and the two builds disagree in
    // two places at once:
    //   3.9.0  onStartCommand -> v(Intent) -> C(String)
    //   3.8.0  onStartCommand -> v(String)      (the Intent is read inline)
    // so try the direct call first and fall back to the Intent handler. Whichever branch exists,
    // only one of the two lookups can succeed.
    val branch = instructions.drop(actionIndex)

    val directRunner = branch.asSequence()
        .mapNotNull { it.methodCall() }
        .firstOrNull { call ->
            call.definingClass == ADB_SERVICE && call.returnType == "V" &&
                call.parameterTypes.map { it.toString() } == listOf(STRING)
        }

    val runReference = directRunner ?: run {
        val intentCall = branch.asSequence()
            .mapNotNull { it.methodCall() }
            .firstOrNull { call ->
                call.definingClass == ADB_SERVICE && call.returnType == "V" &&
                    call.parameterTypes.map { it.toString() } == listOf(INTENT)
            }
            ?: throw PatchException("Could not find the RUN_COMMAND handler")

        val handler = service.methods.firstOrNull { method ->
            method.name == intentCall.name &&
                method.returnType.toString() == intentCall.returnType &&
                method.parameterTypes.map { it.toString() } ==
                intentCall.parameterTypes.map { it.toString() }
        } ?: throw PatchException("Could not find the RUN_COMMAND handler body")

        val handlerCalls = handler.implementation?.instructions?.toList()
            ?: throw PatchException("The RUN_COMMAND handler has no body")

        // The handler reads the "command" extra and forwards it; that forward is the runner.
        handlerCalls.asSequence()
            .mapNotNull { it.methodCall() }
            .firstOrNull { call ->
                call.definingClass == ADB_SERVICE && call.returnType == "V" &&
                    call.parameterTypes.map { it.toString() } == listOf(STRING)
            }
            ?: throw PatchException("Could not find where AdbLibService runs a command")
    }

    val run = service.methods.firstOrNull { method ->
        method.name == runReference.name && method.returnType.toString() == runReference.returnType &&
            method.parameterTypes.map { it.toString() } ==
            runReference.parameterTypes.map { it.toString() }
    } ?: throw PatchException("Could not find the command runner")

    val implementation = run.implementation
        ?: throw PatchException("The command runner has no body")

    // The command is the last parameter, so it sits in the last register of the frame. v0/v1 are
    // locals that the body's first instructions overwrite, so they are free to compare with.
    val command = implementation.registerCount - 1
    if (command < 2) throw PatchException("The command runner has no register to compare in")

    run.addInstructions(
        0,
        """
            const-string v0, "$STOP_COMMAND"
            invoke-virtual {v$command, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :tvqa_run
            return-void
            :tvqa_run
        """.trimIndent()
    )
}

/**
 * Drops a command that stops the app's own package in the shell helper the app uses for custom
 * "ADB command" actions, and records it under the `TVQA-GUARD` tag.
 *
 * That helper (`util/Q.S` in 3.9.0, logged as `AdbShellHelper`) opens the ADB shell itself instead
 * of handing the command to AdbLibService, so the guard there never sees such a command. It also
 * runs after the app has substituted the `{...}` variables of the action, which is the only point
 * at which the command that will run is known.
 */
private fun app.morphe.patcher.patch.BytecodePatchContext.blockOwnStopInShellHelpers() {
    // The shell helper is obfuscated differently in every build (`util/K.K` in 3.8.0, `util/Q.S`
    // in 3.9.0), more than one class logs under AdbShellHelper, and the return type that identifies
    // it differs between the two (`LV3/j;` in 3.8.0, `LW3/k;` in 3.9.0). So match on the shape that
    // never changed: a static method taking (Context, String) whose body reads a command string and
    // returns an object. The name, the return type and the class are all resolved from the patch's
    // own view of the app, and the guard is added to whichever one matches.
    // A (Context, String) method that returns an object is not unique either: 3.10.0 keeps one that
    // loads a drawable next to the shell helper. The shell helper is the one that builds `sh -c`,
    // so the literal identifies it; the drawable loader has none.
    val commandSignature = listOf("Landroid/content/Context;", STRING)

    fun isCandidate(method: com.android.tools.smali.dexlib2.iface.Method) =
        method.returnType.toString().startsWith("L") &&
                method.parameterTypes.map { it.toString() } == commandSignature

    fun opensShell(method: com.android.tools.smali.dexlib2.iface.Method) =
        method.implementation?.instructions?.any { it.stringConstant() == "sh" } == true

    val candidates = classDefByStrings("AdbShellHelper", StringComparisonType.EQUALS)
        .flatMap { classDef -> classDef.methods.filter { isCandidate(it) } }

    val shellMethod = candidates.firstOrNull { opensShell(it) }
        ?: candidates.firstOrNull()
        ?: throw PatchException("Could not find the AdbShellHelper command runner")

    dropOwnStopCommands(
        owner = shellMethod.definingClass,
        name = shellMethod.name,
        parameters = listOf("Landroid/content/Context;", STRING),
        isStatic = true,
        tag = "TVQA-GUARD/AdbShellHelper",
    )
}

/**
 * Prepends the guard to a method that turns a command into a shell stream: a command that names
 * the app's own package after `am force-stop` is logged and answered with no stream, which every
 * caller already treats as "the shell is not available".
 */
private fun app.morphe.patcher.patch.BytecodePatchContext.dropOwnStopCommands(
    owner: String,
    name: String,
    parameters: List<String>,
    isStatic: Boolean,
    tag: String,
) {
    val classDef = mutableClassDefBy(owner)
    val method = classDef.methods.firstOrNull { method ->
        method.name == name &&
            method.returnType.toString().startsWith("L") &&
            method.parameterTypes.map { it.toString() } == parameters
    } ?: throw PatchException("Could not find $owner->$name")

    val implementation = method.implementation
        ?: throw PatchException("$owner->$name has no body")

    // The command is the last parameter; the parameters sit at the top of the frame, so the last
    // register of the frame is the command and every register below it is a local. The guard needs
    // two locals for the comparison, and the body's first instructions overwrite them anyway.
    val parameterCount = parameters.size + if (isStatic) 0 else 1
    if (implementation.registerCount - parameterCount < 2) {
        throw PatchException("$owner->$name has no local registers to compare in")
    }

    val command = implementation.registerCount - 1

    method.addInstructions(
        0,
        """
            const-string v0, "$STOP_COMMAND"
            invoke-virtual {v$command, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
            move-result v1
            if-eqz v1, :tvqa_guard
            const-string v0, "$tag"
            invoke-static {v0, v$command}, Landroid/util/Log;->d(Ljava/lang/String;Ljava/lang/String;)I
            const/4 v0, 0x0
            return-object v0
            :tvqa_guard
        """.trimIndent()
    )
}

/**
 * Takes the app out of the list of recent apps its own "stop recent apps" action works from, which
 * is the route the action takes when ADB is not in use.
 *
 * The list is built as `new CopyOnWriteArrayList(SOMETHING)` and then shrunk before it is
 * iterated: `remove(pkg)` for the foreground app and `removeAll(V.P1)` for the ones the user
 * excluded. The app's own package is inserted as one more `remove` right before the first
 * `removeAll`, so it never survives into the iteration.
 */
private fun app.morphe.patcher.patch.BytecodePatchContext.blockOwnPackageInRecentApps() {
    // Several classes carry the broadcast literal - the receiver, the preference screen and the
    // action launcher all name it - and only one of them also builds the recents list. Walk every
    // candidate and take the method that does both, instead of trusting the first class that
    // mentions it: in 3.10.0 that first class is `util.k2`, which has the literal and no list.
    val stopRecentApps = classDefByStrings(STOP_RECENT_APPS)
        .mapNotNull { classDef ->
            mutableClassDefBy(classDef.type).methods.firstOrNull { method ->
                method.buildsRecentAppsList()
            }
        }
        .firstOrNull()
        ?: throw PatchException(
            "Could not find the code that stops recent apps: no class carrying the broadcast " +
                    "also builds the recents list."
        )

    val implementation = stopRecentApps.implementation
        ?: throw PatchException("The recent apps code has no body")

    val instructions = implementation.instructions.toList()

    // The list is the register of the CopyOnWriteArrayList constructor call.
    val listCtorIndex = instructions.indexOfFirst { instruction ->
        (instruction.methodCall()?.let {
            it.name == "<init>" && it.definingClass == RECENT_APPS_LIST
        } == true)
    }
    if (listCtorIndex < 0) throw PatchException("Could not find the recent apps list")

    val list = instructions[listCtorIndex].registersUsed.firstOrNull()
        ?: throw PatchException("Could not find the register holding the recent apps")

    // Insert before the first removeAll (the excluded apps), or before the iteration.
    val removeAllIndex = instructions.withIndex().firstOrNull { (index, instruction) ->
        index > listCtorIndex && (instruction.methodCall()?.let {
            it.name == "removeAll" && it.definingClass == RECENT_APPS_LIST
        } == true)
    }?.index
        ?: instructions.withIndex().firstOrNull { (index, instruction) ->
            index > listCtorIndex && (instruction.methodCall()?.let {
                it.name == "iterator" && it.definingClass == RECENT_APPS_LIST
            } == true)
        }?.index
        ?: throw PatchException("Could not find where the recent apps are iterated")

    // The guard must not claim a register the method is still using - A3.z.a(Context, Intent) of
    // 3.8.0 keeps Context in v0 for its whole body, and writing a string there makes the verifier
    // reject the class with "type=Conflict". Here only the list is live, so the package string goes
    // into the last two registers of the frame, which are dead locals and never parameters.
    val lastLocal = implementation.registerCount - 1
    val secondLocal = implementation.registerCount - 2
    if (secondLocal < 0 || secondLocal == list || lastLocal == list) {
        throw PatchException("The recent apps code has no free local register")
    }

    stopRecentApps.addInstructions(
        removeAllIndex,
        """
            const-string v$secondLocal, "$OWN_PACKAGE"
            invoke-virtual {v$list, v$secondLocal}, $RECENT_APPS_LIST->remove(Ljava/lang/Object;)Z
            move-result v$lastLocal
        """.trimIndent()
    )
}


private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.stringConstant() =
    ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.methodCall() =
    (this as? ReferenceInstruction)?.reference as? MethodReference

/** True for the method that names the broadcast and builds the list it works from. */
private fun com.android.tools.smali.dexlib2.iface.Method.buildsRecentAppsList(): Boolean {
    val body = implementation?.instructions ?: return false
    var namesBroadcast = false
    var allocatesList = false

    for (instruction in body) {
        if (instruction.stringConstant() == STOP_RECENT_APPS) namesBroadcast = true

        val call = instruction.methodCall()
        if (call != null && call.name == "<init>" && call.definingClass == RECENT_APPS_LIST) {
            allocatesList = true
        }
    }

    return namesBroadcast && allocatesList
}
