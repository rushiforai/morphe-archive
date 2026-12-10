/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 *
 * Built on SysAdminDoc/Hushfacebook (GPL-3.0).
 */
package app.morphe.patches.threads.misc.externalbrowser

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.threads.feed.reaching
import app.morphe.patches.threads.misc.extension.enableStatus
import app.morphe.patches.threads.misc.extension.localRegisterCount
import app.morphe.patches.threads.misc.extension.requireLocals
import app.morphe.patches.threads.misc.extension.threadsExtensionPatch
import app.morphe.patches.threads.misc.settings.settingsPatch
import app.morphe.util.getReference
import app.morphe.util.singleOrPatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PATCH = "Open links in browser"

internal const val OPEN_LINK =
    "Lapp/morphe/extension/hushthreads/misc/ExternalBrowser;->open(Landroid/content/Context;Ljava/lang/String;)Z"

/** What the launcher logs when it can't hand the browser Threads' session. Only the launcher says it. */
internal const val LAUNCHER_MESSAGE = "ThreadsBrowserLauncher: cookie injection failed; system WebView unavailable"

/**
 * Threads' browser launcher. On 452 and earlier it is a static method taking the context, the ad
 * the link belongs to (or null), the session, where the tap came from, three strings and the link,
 * and a callback. On 453 it is an instance method that keeps the context and the link in fields of
 * its own class. 458 moves that method's work into a static method that takes the launcher first,
 * which the fingerprint finds, and leaves an instance method that runs it. Post links, link cards
 * and profile links all come through it, and it decides
 * whether the link shows in Threads' browser activity, in a sheet over the feed or in the immersive
 * browser screen.
 */
internal object BrowserLauncherFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(string(LAUNCHER_MESSAGE)),
)

/**
 * Opens the web links you tap in the phone's browser.
 *
 * The extension is asked first thing in Threads' browser launcher, before it picks how to show the
 * link, so one hook covers the browser activity, the sheet and the immersive screen. It answers
 * true when the link went out, and the launcher returns. Otherwise the launcher goes on as before:
 * for Meta's own sites, a link that isn't a web link, a phone with no browser, the switch off,
 * paused, or before the settings are ready.
 *
 * Found by reading 449 and 448 (2026-10-02): the launcher's first instructions move the link into a
 * register and parse it with java.net.URI, and that's how the hook finds which string is the link.
 * 453 (2026-10-26) reads the link from an instance field instead and keeps its context in another.
 * 458 (2026-12-08) reads the same fields in a static method, and the instance method its callers
 * run hands the link to another handler before calling it, so the hook goes first in that one.
 *
 * Two places make the browser's Intent without the launcher: the ad browser a call to action opens
 * and the media viewer's swipe up on an ad. 451 through 453 had a third, the lead form's link helper,
 * which 454 (2026-11-02) sends through the launcher. Each asks the extension the same way, with its
 * own context and link, right before its stock browser work, and goes on to its own ending for an
 * opened browser when the link went out. See [directBrowserSites].
 */
@Suppress("unused")
val openLinksExternallyPatch = bytecodePatch(
    name = "Open links in browser",
    description = "Opens links you tap in your regular browser instead of inside Threads, and skips Threads' link " +
        "tracking. Threads, Instagram and other Meta pages still open in Threads. On by default. Turn it " +
        "off in HushThreads settings > Privacy.",
    default = true,
) {
    category("Privacy")
    dependsOn(settingsPatch)
    compatibleWith(*AppCompatibilities.threads())
    dependsOn(threadsExtensionPatch)

    execute {
        val method = BrowserLauncherFingerprint.method
        // Every caller that skips the launcher is found and proven before anything changes.
        val direct = directBrowserSites(method)
        // 458 moved the instance launcher's body into a static method that takes the launcher first
        // and reads the same fields off it, so that one reads like the instance launcher. The
        // launcher's own method, which its callers run, makes an offer of its own before calling
        // it, so the hook goes first in that method instead.
        val holder = !AccessFlags.STATIC.isSet(method.accessFlags) ||
            method.parameterTypes.firstOrNull()?.toString() == method.definingClass
        val target = if (holder && AccessFlags.STATIC.isSet(method.accessFlags)) launcherEntry(method) else method
        // Nothing has run at the hooked method's first instruction, so no local holds anything yet.
        target.requireLocals(PATCH, if (holder) 3 else 2)
        val hook = if (!holder) {
            val linkIndex = method.linkParameter()
            val context = method.parameterRegister(0)
            val link = method.parameterRegister(linkIndex)
            """
                move-object/from16 v0, v$context
                move-object/from16 v1, v$link
            """
        } else {
            // 453 keeps the launcher's context and link in fields of its own class rather than in
            // parameters: the link is the String it parses, and the context is the class's one.
            // iget-object only reaches four-bit registers, so keep the launcher, `this`, in v2 and
            // read through it.
            val link = method.linkField()
            val context = method.contextField()
            """
                move-object/from16 v2, p0
                iget-object v0, v2, $context
                iget-object v1, v2, $link
            """
        }
        target.addInstructionsWithLabels(
            0,
            hook + """
                invoke-static { v0, v1 }, $OPEN_LINK
                move-result v0
                if-eqz v0, :launch
                return-void
            """,
            ExternalLabel("launch", target.getInstruction(0)),
        )
        direct.forEach { it.inject() }

        enableStatus("openLinksExternally")
    }
}

/**
 * 458's launcher method: the one instance method of the launcher's class that calls [body], the
 * static method holding the launcher's work, with itself. Callers run it, and it makes an offer of
 * its own before that call. Anything but one such method stops the patch.
 */
internal fun BytecodePatchContext.launcherEntry(body: Method): MutableMethod {
    val parameters = body.parameterTypes.map(CharSequence::toString)
    return mutableClassDefBy(body.definingClass).methods.filter { method ->
        !AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" &&
            method.implementation?.instructions?.any { instruction ->
                instruction.getReference<MethodReference>()?.let {
                    it.definingClass == body.definingClass && it.name == body.name &&
                        it.parameterTypes.map(CharSequence::toString) == parameters
                } == true
            } == true
    }.singleOrPatchException("$PATCH: the launcher's own method that runs ${body.definingClass}->${body.name}")
}

/** The register the static method's parameter [index] arrives in. */
internal fun Method.parameterRegister(index: Int): Int {
    val widths = parameterTypes.map { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
    return localRegisterCount() + widths.take(index).sum()
}

/**
 * The String field the instance launcher parses with `java.net.URI`, followed back along every path
 * to the parse. 456 runs an offer of Meta's browser between the entry and the parse and jumps over
 * it, so the instructions right in front of the parse aren't the ones that ran before it.
 */
internal fun Method.linkField(): FieldReference {
    val instructions = implementation!!.instructions.toList()
    val parse = instructions.indexOfFirst { instruction ->
        instruction.opcode == Opcode.INVOKE_DIRECT &&
            instruction.getReference<MethodReference>()?.let {
                it.definingClass == "Ljava/net/URI;" && it.name == "<init>" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
            } == true
    }
    if (parse < 0) throw PatchException("$PATCH: $definingClass->$name never parses a link with java.net.URI")

    val fields = linkFields(instructions, parse, (instructions[parse] as FiveRegisterInstruction).registerD, mutableSetOf())
    return fields.singleOrNull()
        ?: throw PatchException("$PATCH: $definingClass->$name parses ${fields.size} different fields as its link")
}

/** The fields [register] was read from when the instruction at [at] runs, through any moves. */
private fun Method.linkFields(
    instructions: List<Instruction>,
    at: Int,
    register: Int,
    seen: MutableSet<Int>,
): Set<FieldReference> {
    val notAField = "$PATCH: $definingClass->$name parses a String that isn't one of its fields"
    val reach = reaching(at, setOf(register))
    if (reach.fromEntry) throw PatchException(notAField)
    return reach.writes.filter(seen::add).flatMap { write ->
        val instruction = instructions[write]
        when (instruction.opcode) {
            Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16 ->
                linkFields(instructions, write, (instruction as TwoRegisterInstruction).registerB, seen)
            Opcode.IGET_OBJECT -> {
                val field = instruction.getReference<FieldReference>()!!
                if (field.type != "Ljava/lang/String;" || field.definingClass != definingClass) throw PatchException(notAField)
                listOf(field)
            }
            else -> throw PatchException(
                "$PATCH: $definingClass->$name runs ${instruction.opcode.name} at $write before it parses the link",
            )
        }
    }.toSet()
}

/** The one Context field of the instance launcher's class. */
internal fun Method.contextField(): FieldReference =
    implementation!!.instructions.mapNotNull { it.getReference<FieldReference>() }.distinct()
        .singleOrNull { it.type == "Landroid/content/Context;" }
        ?: throw PatchException("$PATCH: $definingClass->$name reads no single Context field")

/**
 * Which of the launcher's parameters is the link: the string it parses with `java.net.URI` before
 * anything else, followed back through the register moves in front of that.
 */
internal fun Method.linkParameter(): Int {
    val instructions = implementation!!.instructions.toList()
    val parse = instructions.indexOfFirst { instruction ->
        instruction.opcode == Opcode.INVOKE_DIRECT &&
            instruction.getReference<MethodReference>()?.let {
                it.definingClass == "Ljava/net/URI;" && it.name == "<init>" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
            } == true
    }
    if (parse < 0) throw PatchException("$PATCH: $definingClass->$name never parses a link with java.net.URI")

    var register = (instructions[parse] as FiveRegisterInstruction).registerD
    for (at in parse - 1 downTo 0) {
        val instruction = instructions[at]
        when (instruction.opcode) {
            Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16 -> {
                val move = instruction as TwoRegisterInstruction
                if (move.registerA == register) register = move.registerB
            }
            Opcode.NEW_INSTANCE -> if ((instruction as OneRegisterInstruction).registerA == register) {
                throw PatchException("$PATCH: $definingClass->$name parses a new object, not a parameter")
            }
            else -> throw PatchException(
                "$PATCH: $definingClass->$name runs ${instruction.opcode.name} at $at before it parses the link",
            )
        }
    }

    val index = (parameterTypes.indices).singleOrNull { parameterRegister(it) == register }
        ?: throw PatchException("$PATCH: $definingClass->$name parses v$register, which no parameter arrives in")
    if (parameterTypes[index].toString() != "Ljava/lang/String;") {
        throw PatchException("$PATCH: $definingClass->$name parses parameter $index, a ${parameterTypes[index]}")
    }
    return index
}
