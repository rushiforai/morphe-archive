package app.mapsvoice.patches

import app.mapsvoice.patches.maps.arguments
import app.mapsvoice.patches.maps.key
import app.mapsvoice.patches.maps.mapsClassesWhere
import app.mapsvoice.patches.maps.mapsMethodsWhere
import app.mapsvoice.patches.maps.methodRef
import app.mapsvoice.patches.maps.mutable
import app.mapsvoice.patches.maps.stringRef
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction

// The chosen engine gets the time it needs. Maps plays Google's recorded phrases instead of the device's voice when
// - a direction is due while the engine still makes it: Maps then looks at the unfinished file and counts it as failed;
// - the voice isn't there 2 seconds after the direction was due.

private const val COMPARE = "Ljava/util/Arrays;->equals([B[B)Z"
private const val SHUTDOWN = "Landroid/speech/tts/TextToSpeech;->shutdown()V"
private const val MILLIS = "Lj\$/time/Duration;->ofMillis(J)Lj\$/time/Duration;"

private fun Method.has(wanted: (Instruction) -> Boolean) = implementation?.instructions?.any(wanted) == true
private fun Method.calls(key: String) = has { it.methodRef()?.key() == key }
private fun ClassDef.calls(key: String) = methods.any { it.calls(key) }

/** [stillMaking] (text to boolean) and [waitFor] (long to long) are static methods of the extension; returns where they went. */
internal fun giveVoiceTime(stillMaking: String, waitFor: String): String {
    // Maps' check of a finished prompt: takes its id, reads the file and compares it with silence.
    val (voice, check) = mapsMethodsWhere { it.methodRef()?.key() == COMPARE }.singleOrNull { (_, method) ->
        method.returnType == "V" && method.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;") &&
            method.has { it.methodRef()?.key() == "Ljava/io/FileInputStream;->read([B)I" }
    } ?: throw PatchException("Maps' check of a spoken prompt not found")
    mutable(voice, check).addInstructionsWithLabels(
        0,
        """
            invoke-static/range { p1 .. p1 }, $stillMaking
            move-result v0
            if-eqz v0, :finished
            return-void
            :finished
            nop
        """,
    )

    // Where Maps starts a spoken alert: the class that also ends the voice and asks whether the screen is locked.
    val speaker = mapsClassesWhere { type -> type.calls(SHUTDOWN) && type.methods.any { m -> m.has { it.stringRef() == "keyguard" } } }
        .singleOrNull() ?: throw PatchException("Maps' speaker not found")
    val start = speaker.methods.singleOrNull { it.calls(MILLIS) } ?: throw PatchException("Maps' wait for its voice not found")
    val code = start.implementation!!.instructions.toList()
    val at = code.indices.singleOrNull { code[it].methodRef()?.key() == MILLIS } ?: throw PatchException("More than one wait in $start")
    val first = code[at].arguments.first()
    mutable(speaker, start).addInstructions(
        at,
        """
            invoke-static/range { v$first .. v${first + 1} }, $waitFor
            move-result-wide v$first
        """,
    )
    return "$check and $start"
}
