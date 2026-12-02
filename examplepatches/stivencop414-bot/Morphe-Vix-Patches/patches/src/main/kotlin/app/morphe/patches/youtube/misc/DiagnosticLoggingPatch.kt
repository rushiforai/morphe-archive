package app.morphe.patches.youtube.misc

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstruction
import app.morphe.util.addInstructions
import app.morphe.util.getReference
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** Logcat tag of every message of this patch. */
internal const val DIAGNOSTIC_LOG_TAG = "PatchLab"

/** The `android:name` of `<application>` in the manifest of 21.46.523 and 21.46.524. */
private const val APPLICATION_CLASS = "Lcom/google/android/apps/youtube/app/YouTubeTikTokRoot_Application;"
private const val MAIN_ACTIVITY_CLASS = "Lcom/google/android/apps/youtube/app/watchwhile/MainActivity;"

/**
 * Adds a static method without parameters that logs [message] with [DIAGNOSTIC_LOG_TAG].
 * Calling a method without parameters needs no register, so it can be inserted anywhere.
 */
private fun MutableClass.addLogMethod(name: String, message: String) {
    val method = ImmutableMethod(
        type,
        name,
        emptyList(),
        "V",
        AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
        null,
        null,
        MutableMethodImplementation(2),
    ).toMutable()
    method.addInstructions(
        0,
        """
            const-string v0, "$DIAGNOSTIC_LOG_TAG"
            const-string v1, "$message"
            invoke-static { v0, v1 }, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
            return-void
        """.trimIndent(),
    )
    methods.add(method)
}

@Suppress("unused")
val diagnosticLoggingPatch = patch(
    name = "Diagnostic logging (temporary)",
    description = "Logs startup milestones and two samples of the MainActivity window to logcat with the tag " +
        "`$DIAGNOSTIC_LOG_TAG`. The samples include focus, view bounds, visibility and alpha. For troubleshooting.",
    default = false,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.youtube())
    extendWith(::startupViewDiagnosticsDex)

    execute {
        // 1. As early as possible: Application.onCreate(). The manifest's application class inherits a
        // final onCreate() from an obfuscated superclass, so walk up to the class that declares it.
        var applicationType: String? = APPLICATION_CLASS
        var onCreateClass: MutableClass? = null
        while (applicationType != null && applicationType != "Landroid/app/Application;") {
            val classDef = classDefByOrNull(applicationType)
                ?: throw PatchException("Application class $applicationType not found")
            if (classDef.methods.any { it.name == "onCreate" && it.returnType == "V" && it.parameterTypes.isEmpty() }) {
                onCreateClass = mutableClassDefBy(classDef)
                break
            }
            applicationType = classDef.superclass
        }
        val applicationClass = onCreateClass
            ?: throw PatchException("No onCreate() found in the superclasses of $APPLICATION_CLASS")

        applicationClass.addLogMethod("patchlab_logApplicationStart", "Application.onCreate() empieza")
        applicationClass.addLogMethod("patchlab_logApplicationCreated", "Application.onCreate() terminado")

        val applicationOnCreate = applicationClass.methods.first {
            it.name == "onCreate" && it.returnType == "V" && it.parameterTypes.isEmpty()
        }
        applicationOnCreate.addInstruction(
            0,
            "invoke-static { }, ${applicationClass.type}->patchlab_logApplicationStart()V",
        )
        applicationOnCreate.instructions.withIndex()
            .filter { (_, instruction) -> instruction.opcode == Opcode.RETURN_VOID }
            .map { (index, _) -> index }
            .asReversed()
            .forEach { index ->
                applicationOnCreate.addInstruction(
                    index,
                    "invoke-static { }, ${applicationClass.type}->patchlab_logApplicationCreated()V",
                )
            }

        // 2. MainActivity.onCreate(): start, after super.onCreate(), and end.
        val mainActivityOnCreate = MainActivityOnCreateFingerprint.method
        val mainActivity = MainActivityOnCreateFingerprint.classDef
        if (mainActivity.type != MAIN_ACTIVITY_CLASS) throw PatchException("Unexpected main activity ${mainActivity.type}")
        mainActivity.addLogMethod("patchlab_logOnCreateStart", "MainActivity.onCreate() empieza")
        mainActivity.addLogMethod("patchlab_logSuperOnCreateDone", "MainActivity: super.onCreate() terminado")
        mainActivity.addLogMethod("patchlab_logOnCreateEnd", "MainActivity.onCreate() terminado")

        mainActivityOnCreate.instructions.withIndex()
            .filter { (_, instruction) -> instruction.opcode == Opcode.RETURN_VOID }
            .map { (index, _) -> index }
            .asReversed()
            .forEach { index ->
                mainActivityOnCreate.addInstruction(index, "invoke-static { }, $MAIN_ACTIVITY_CLASS->patchlab_logOnCreateEnd()V")
            }
        val superOnCreateIndex = mainActivityOnCreate.indexOfFirstInstructionOrThrow {
            (opcode == Opcode.INVOKE_SUPER || opcode == Opcode.INVOKE_SUPER_RANGE) &&
                getReference<MethodReference>()?.name == "onCreate"
        }
        mainActivityOnCreate.addInstructions(
            superOnCreateIndex + 1,
            """
                invoke-static { }, $MAIN_ACTIVITY_CLASS->patchlab_logSuperOnCreateDone()V
                invoke-static/range { p0 .. p0 }, $STARTUP_VIEW_DIAGNOSTICS->schedule(Landroid/app/Activity;)V
            """.trimIndent(),
        )
        mainActivityOnCreate.addInstruction(0, "invoke-static { }, $MAIN_ACTIVITY_CLASS->patchlab_logOnCreateStart()V")
    }
}
