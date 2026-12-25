package app.mapsvoice.patches.files

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import java.util.logging.Logger

// Installing an APK from Files (1.13458 names in brackets): Files copies it to an installer session (hzn), opens the
// system's confirmation screen, and cancels the session ("Canceling…") when that screen's result isn't OK
// (hvh.a, case 6: `if (result.code != RESULT_OK) peer.installer.b()`). Android's installer (Android 10's
// PackageInstallerActivity) tells the session the user's answer and closes without a result, which reads as
// "cancelled", so Files cancelled installs right after the user pressed Install. That one call goes to
// FilesInstall.confirmationClosed instead, which cancels only a session that got no answer.

private const val FILES_INSTALL = "Lapp/mapsvoice/extension/FilesInstall;"
private val installLogger = Logger.getLogger("app.mapsvoice.patches.files.FilesInstallPatch")

/** The install state listener (hyn): its only field is the install screen's peer (hyo). */
internal object InstallStateFingerprint : Fingerprint(
    filters = listOf(
        string("Failed to load the package installation state."),
    ),
)

/** Starts an install (juo.f): first tells the screen, with its own event (hxz). */
internal object StartInstallFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string("Failed to install the package."),
    ),
)

private val gotos = setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)

/** A call of a method that takes one boolean and returns nothing. */
private fun Instruction.isLock() = opcode == Opcode.INVOKE_VIRTUAL && getReference<MethodReference>()?.let {
    it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("Z")
} == true

private fun Method.takesNothing() = parameterTypes.isEmpty() && returnType == "V"

@Suppress("unused")
val filesInstallPatch = patch(
    name = "Install apps",
    description = "Fixes installing APKs from Files by Google on head units, where it stopped with \"Canceling…\" " +
        "right after Install was pressed.",
) {
    compatibleWith(COMPATIBILITY_FILES)
    extendWith("extensions/extension.mpe")

    execute {
        val listener = InstallStateFingerprint.method.definingClass
        val peer = classDefBy(listener).fields.singleOrNull { !AccessFlags.STATIC.isSet(it.accessFlags) }?.type
            ?: throw PatchException("Install apps: no install screen in $listener")

        // Files' installer (hya): the peer's field whose interface has install, cancel (the only one of its own
        // methods without parameters or result: b) and the confirmation (Intent, launcher).
        val (installer, cancel) = classDefBy(peer).fields.mapNotNull { field ->
            val type = runCatching { classDefBy(field.type) }.getOrNull() ?: return@mapNotNull null
            if (!AccessFlags.INTERFACE.isSet(type.accessFlags)) return@mapNotNull null
            if (type.methods.none { it.parameterTypes.firstOrNull()?.toString() == "Landroid/content/Intent;" }) {
                return@mapNotNull null
            }
            type.methods.singleOrNull { it.takesNothing() }?.let { field.type to it.name }
        }.singleOrNull() ?: throw PatchException("Install apps: no installer in $peer")

        // The confirmation screen's result: peer.installer.cancel().
        val found = mutableListOf<Triple<String, Method, Int>>()
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                val code = method.implementation?.instructions?.toList() ?: return@forEach
                for (i in 1 until code.size) {
                    if (code[i].opcode != Opcode.INVOKE_INTERFACE) continue
                    val call = code[i].getReference<MethodReference>() ?: continue
                    if (call.definingClass != installer || call.name != cancel ||
                        call.parameterTypes.isNotEmpty() || call.returnType != "V"
                    ) continue
                    val field = code[i - 1].getReference<FieldReference>() ?: continue
                    if (code[i - 1].opcode == Opcode.IGET_OBJECT && field.definingClass == peer && field.type == installer) {
                        found += Triple(classDef.type, method, i)
                    }
                }
            }
        }
        val (type, original, at) = found.singleOrNull()
            ?: throw PatchException("Install apps: ${found.size} cancels after the confirmation screen, expected 1")
        val method = mutableClassDefBy(type).methods.first {
            it.name == original.name && it.returnType == original.returnType &&
                it.parameterTypes.map(CharSequence::toString) == original.parameterTypes.map(CharSequence::toString)
        }
        val register = (method.instructions.toList()[at] as FiveRegisterInstruction).registerC
        method.replaceInstruction(
            at, "invoke-static { v$register }, $FILES_INSTALL->confirmationClosed(Ljava/lang/Object;)V",
        )

        mutableClassDefBy(FILES_INSTALL).methods.single { it.name == "cancel" }.addInstructions(
            0,
            """
                check-cast p0, $installer
                invoke-interface { p0 }, $installer->$cancel()V
                return-void
            """,
        )
        unlockAfterInstall()
        installLogger.info("Install apps: $installer->$cancel() after the confirmation screen replaced in $method")
    }
}

/**
 * The storage screen (hvn) locks itself when an install starts (hub.a, on the event hxz: `screen.H(true)`), and is
 * unlocked when it hears that the install ended, which it can miss. FilesInstall.screenLocked watches the install too
 * and unlocks the screen; lockChanged (every H) tells it when Files did so itself, or locked it for something else.
 */
private fun unlockAfterInstall() {
    fun fail(what: String): Nothing = throw PatchException("Install apps: $what")
    val event = StartInstallFingerprint.method.instructions.firstOrNull { it.opcode == Opcode.NEW_INSTANCE }
        ?.getReference<TypeReference>()?.type ?: fail("no install event")

    val found = mutableListOf<Pair<String, Method>>()
    classDefForEach { classDef ->
        classDef.methods.filter { method ->
            val code = method.implementation?.instructions ?: return@filter false
            code.any { it.getReference<StringReference>()?.string == "AppInstallationProgress" } &&
                code.any { it.opcode == Opcode.CHECK_CAST && it.getReference<TypeReference>()?.type == event } &&
                code.any { it.isLock() }
        }.forEach { found += classDef.type to it }
    }
    val (type, original) = found.singleOrNull() ?: fail("${found.size} screens locked by an install, expected 1")
    val method = mutableClassDefBy(type).methods.first {
        it.name == original.name && it.returnType == original.returnType &&
            it.parameterTypes.map(CharSequence::toString) == original.parameterTypes.map(CharSequence::toString)
    }
    // From the event on, along the jumps (the method handles many events), to the lock.
    val code = method.instructions.toList()
    val start = code.indexOfFirst { it.opcode == Opcode.CHECK_CAST && it.getReference<TypeReference>()?.type == event }
    var at = start
    var steps = 0
    while (!code[at].isLock()) {
        if (++steps > 60 || code[at].opcode in setOf(Opcode.RETURN_OBJECT, Opcode.THROW)) fail("no lock after the event in $method")
        at = if (code[at].opcode in gotos) (code[at] as BuilderOffsetInstruction).target.location.index else at + 1
    }
    val call = code[at]
    // It locks (true), not unlocks: the value is one of the constants set at the start of the method.
    val value = (call as FiveRegisterInstruction).registerD
    val constant = code.take(start).lastOrNull {
        it is NarrowLiteralInstruction && it is OneRegisterInstruction && it.registerA == value
    } as? NarrowLiteralInstruction
    if (constant?.narrowLiteral != 1) fail("the screen isn't locked at $at in $method")
    val lock = call.getReference<MethodReference>()!!
    val screen = call.registerC
    method.addInstructions(at + 1, "invoke-static { v$screen }, $FILES_INSTALL->screenLocked(Ljava/lang/Object;)V")

    val set = mutableClassDefBy(lock.definingClass).methods.single {
        it.name == lock.name && it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("Z")
    }
    // The extension, in another package, calls it.
    set.accessFlags = (set.accessFlags or AccessFlags.PUBLIC.value) and
        AccessFlags.PRIVATE.value.inv() and AccessFlags.PROTECTED.value.inv()
    set.addInstructions(0, "invoke-static/range { p0 .. p0 }, $FILES_INSTALL->lockChanged(Ljava/lang/Object;)V")
    mutableClassDefBy(FILES_INSTALL).methods.single { it.name == "unlock" }.addInstructions(
        0,
        """
            check-cast p0, ${lock.definingClass}
            const/4 v0, 0x0
            invoke-virtual { p0, v0 }, ${lock.definingClass}->${lock.name}(Z)V
            return-void
        """,
    )
    installLogger.info("Install apps: ${lock.definingClass}->${lock.name}(false) after an install, from $method")
}
