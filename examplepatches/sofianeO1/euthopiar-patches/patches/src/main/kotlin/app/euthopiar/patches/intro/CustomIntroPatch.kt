package app.euthopiar.patches.intro

import app.euthopiar.patches.branding.COMPATIBILITY_EUTHOPIAR
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode

private const val MAIN_ACTIVITY = "Lcom/euthopiar/MainActivity;"
private const val EXTENSION_CLASS = "Lapp/euthopiar/extension/SplashVideo;"
private const val VIDEO_RESOURCE = "/euthopiar/euth_splash_anim.webp"

private val introVideoResourcePatch = resourcePatch {
    execute {
        val video = object {}.javaClass.getResourceAsStream(VIDEO_RESOURCE)
            ?: throw IllegalStateException("Video dell'intro non trovato nelle patch")

        val target = resourceFile("res/raw/euth_splash_anim.webp", false)
        target.parentFile.mkdirs()
        video.use { input -> target.outputStream().use { input.copyTo(it) } }
    }
}

@Suppress("unused")
val customIntroPatch = bytecodePatch(
    name = "Custom intro",
    description = "Sostituisce l'animazione di avvio con l'intro animata SF.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_EUTHOPIAR)

    dependsOn(introVideoResourcePatch)

    extendWith("extensions/extension.mpe")

    execute {
        val onCreate = mutableClassDefBy(MAIN_ACTIVITY).methods.first {
            it.name == "onCreate" && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/os/Bundle;")
        }

        // Before every return of onCreate, so the app content already exists under the video.
        val returnIndices = onCreate.implementation!!.instructions
            .mapIndexedNotNull { index, instruction ->
                index.takeIf { instruction.opcode == Opcode.RETURN_VOID }
            }
            .reversed()

        check(returnIndices.isNotEmpty()) { "onCreate senza return-void" }

        returnIndices.forEach { index ->
            onCreate.addInstruction(
                index,
                "invoke-static/range { p0 .. p1 }, $EXTENSION_CLASS->show(Landroid/app/Activity;Landroid/os/Bundle;)V"
            )
        }
    }
}
