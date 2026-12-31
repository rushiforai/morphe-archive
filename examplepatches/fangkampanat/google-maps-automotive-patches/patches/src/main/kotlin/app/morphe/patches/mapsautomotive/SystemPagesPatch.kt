package app.morphe.patches.mapsautomotive

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.util.logging.Logger

// Part of the main patch: Maps stays open when the car lacks a page outside Maps that Maps opens with a bare startActivity,
// which then throws ActivityNotFoundException (Sealion 7: the permissions row of Maps' Privacy center). These starts go to
// SystemPages.open. In 26.11.300005.E, found by the pages' names and the calls' shape, not by obfuscated names:
// - The location screen (grp.d) starts the app's page and the location page itself. It has disabled its button before and
//   enables it again when Maps resumes, so without a page Maps' own answer to a failed request (grp.c with true) follows.
// - Three screens (gtc, gxe, gxl) hand the app's page to one method of Maps' activity (ftd.g, in gmc).
// - The app store: the button of the "outdated" screen (gwj.a) and the Version row (iwp.run).
// Any other number of them fails the patch.

private const val SYSTEM_PAGES_CLASS = "Lapp/morphe/extension/mapsautomotive/patches/SystemPages;"
private const val SETTINGS_PAGE = "android.settings."
private const val STORE_PAGE = "https://play.google.com/store/apps/details"
private const val PAGE_CONTEXT = "Landroid/content/Context;"
private const val PAGE_INTENT = "Landroid/content/Intent;"
private val systemPagesLogger = Logger.getLogger("app.morphe.patches.mapsautomotive.SystemPagesPatch")

private class PageStart(val method: Method, val index: Int) {
    override fun toString() = "${method.definingClass}->${method.name} at $index"
}

internal fun BytecodePatchContext.keepMapsWithoutSystemPages() {
    requireExtensionMethod(SYSTEM_PAGES_CLASS, "open", listOf(PAGE_CONTEXT, PAGE_INTENT), "Z")
    val lockout = mutableListOf<PageStart>()
    val store = mutableListOf<PageStart>()
    val runnable = mutableListOf<PageStart>()
    val handOvers = mutableListOf<Pair<Method, MethodReference>>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/morphe/")) return@classDefForEach
        classDef.methods.forEach { method ->
            val code = method.implementation?.instructions?.toList() ?: return@forEach
            val starts by lazy { code.indices.filter { code[it].startsActivity() }.map { PageStart(method, it) } }
            when {
                code.any { it.string()?.startsWith(SETTINGS_PAGE) == true } -> {
                    lockout += starts
                    code.forEach { instruction -> instruction.handsOverIntent()?.let { handOvers += method to it } }
                }
                code.any { it.string() == STORE_PAGE } -> store += starts
                method.name == "run" && method.parameterTypes.isEmpty() && "Ljava/lang/Runnable;" in classDef.interfaces ->
                    runnable += starts.filter { code[it.index].methodReference()?.definingClass == PAGE_CONTEXT }
            }
        }
    }
    val opener = handOvers.map { it.second }.distinct().singleOrNull()
    if (lockout.size != 2 || lockout.map { it.method }.distinct().size != 1 || handOvers.size != 3 || opener == null ||
        store.size != 1 || runnable.size != 1
    ) {
        throw PatchException(
            "Unexpected starts of pages outside Maps: settings $lockout, store $store, runnables $runnable, " +
                "hand-overs ${handOvers.map { "${it.first} to ${it.second}" }}",
        )
    }

    // Maps' other activities (cluster, HUD) implement the method without doing anything.
    val activity = mutableListOf<PageStart>()
    classDefForEach { classDef ->
        if (opener.definingClass !in classDef.interfaces) return@classDefForEach
        classDef.methods.forEach { method ->
            if (method.name != opener.name || method.returnType != "V" || !method.takesIntentOnly()) return@forEach
            val code = method.implementation?.instructions?.toList() ?: return@forEach
            code.indices.filter { code[it].startsActivity() }.forEach { activity += PageStart(method, it) }
        }
    }
    if (activity.size != 1) throw PatchException("Expected one start behind $opener, found $activity")

    val requestFailed = requestFailedMethod(lockout.first().method)
    (activity + store + runnable).forEach { openThroughExtension(it) }
    lockout.sortedByDescending { it.index }.forEach { start ->
        val call = openThroughExtension(start)
        val method = mutableMethodOf(start.method)
        val after = method.implementation!!.instructions.getOrNull(start.index + 1)
        if (after?.opcode != Opcode.GOTO && after?.opcode != Opcode.GOTO_16 ||
            (after as BuilderOffsetInstruction).target.location.instruction?.opcode != Opcode.RETURN_VOID
        ) {
            throw PatchException("$start does not end the method")
        }
        // The method returns after the start, so the call's registers are free.
        val screen = call.registerC
        val failed = call.registerD
        method.addInstructionsWithLabels(
            start.index + 1,
            """
                move-result v$failed
                if-nez v$failed, :opened
                move-object/from16 v$screen, p0
                const/4 v$failed, 0x1
                invoke-virtual { v$screen, v$failed }, $requestFailed
            """.trimIndent(),
            ExternalLabel("opened", method.getInstruction(start.index + 1)),
        )
    }
    systemPagesLogger.info(
        "Pages outside Maps go through SystemPages.open: ${(lockout + activity + store + runnable).joinToString()}; " +
            "failed request $requestFailed",
    )
}

// Replaces the start 1:1 and returns it: its registers are the context and the intent.
private fun BytecodePatchContext.openThroughExtension(start: PageStart): FiveRegisterInstruction {
    val method = mutableMethodOf(start.method)
    val call = method.getInstruction(start.index) as? FiveRegisterInstruction
        ?: throw PatchException("Unexpected start in $start")
    method.replaceInstruction(
        start.index,
        "invoke-static { v${call.registerC}, v${call.registerD} }, $SYSTEM_PAGES_CLASS->open($PAGE_CONTEXT$PAGE_INTENT)Z",
    )
    return call
}

// The location screen's public (Z)V method that stores its parameter first, then sets two more flags: the button on, no
// result awaited.
private fun BytecodePatchContext.requestFailedMethod(lockout: Method): String {
    val found = mutableListOf<Method>()
    classDefForEach { classDef ->
        if (classDef.type != lockout.definingClass) return@classDefForEach
        classDef.methods.forEach { method ->
            if (method.returnType != "V" || method.parameterTypes.map { it.toString() } != listOf("Z") ||
                !AccessFlags.PUBLIC.isSet(method.accessFlags)
            ) return@forEach
            val implementation = method.implementation ?: return@forEach
            val flags = implementation.instructions.filter { it.opcode == Opcode.IPUT_BOOLEAN }
            if (flags.size == 3 && (flags[0] as TwoRegisterInstruction).registerA == implementation.registerCount - 1) found += method
        }
    }
    val method = found.singleOrNull()
        ?: throw PatchException("Expected one failed-request method in ${lockout.definingClass}, found ${found.map { it.name }}")
    return "${method.definingClass}->${method.name}(Z)V"
}

private fun Instruction.string(): String? = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

private fun Instruction.methodReference(): MethodReference? = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun MethodReference.takesIntentOnly() = parameterTypes.map { it.toString() } == listOf(PAGE_INTENT)

private fun Method.takesIntentOnly() = parameterTypes.map { it.toString() } == listOf(PAGE_INTENT)

private fun Instruction.startsActivity(): Boolean = opcode == Opcode.INVOKE_VIRTUAL &&
    methodReference()?.let { it.name == "startActivity" && it.returnType == "V" && it.takesIntentOnly() } == true

private fun Instruction.handsOverIntent(): MethodReference? = methodReference()
    ?.takeIf { opcode == Opcode.INVOKE_INTERFACE && it.returnType == "V" && it.takesIntentOnly() }
