package slick.android

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.BytecodePatchBuilder
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal val SLACK =
    Compatibility(
        name = "Slack",
        packageName = "com.Slack",
        targets = listOf(AppTarget(version = "26.12.30.0"), AppTarget(version = "26.12.20.0")),
    )

private const val SELECTION_ERROR =
    "Slick cannot be applied twice. Start with an unpatched Slack APK and enable only one Slick source. Do not combine Slick Android with individual patches. For a custom build, deselect Slick Android in Expert mode."

// The two entry points share implementations. Morphe executes each selection guard once per bundle.
internal fun selectionGuard() =
    resourcePatch {
        execute {
            check(!get("assets/slick/Lexend.ttf").exists()) { SELECTION_ERROR }
            checkSelection()
        }
    }

internal val expertSelection = selectionGuard()

// Older bundles have no guard of their own. On Morphe versions exposing the current run,
// check explicit selections before an older source can attempt to patch Slick a second time.
private fun checkSelection() {
    val selected =
        try {
            val type = Class.forName("app.morphe.patcher.PatcherContext")
            val context = type.getMethod("access\$getCurrent\$cp").invoke(null) ?: return
            type.getMethod("getExecutablePatches\$morphe_patcher").invoke(context) as? Set<*> ?: return
        } catch (_: ReflectiveOperationException) {
            return
        }
    val patches = selected.filterIsInstance<Patch<*>>()
    val aggregates = patches.count { it.name == "Slick Android" }
    if (aggregates > 1) error(SELECTION_ERROR)
    if (aggregates == 1) {
        val individual = patches.firstOrNull { selectedPatch -> slickFeatures.any { it.name == selectedPatch.name } }
        if (individual != null) {
            error("Slick Android already includes ${individual.name}. Deselect ${individual.name}, or deselect Slick Android to use individual patches in Expert mode.")
        }
    }
}

internal fun slackPatch(
    name: String,
    description: String,
    vararg settings: String,
    block: BytecodePatchBuilder.() -> Unit,
) = bytecodePatch(name = name, description = description, default = false) {
    compatibleWith(SLACK)
    dependsOn(
        expertSelection,
        bytecodePatch {
            dependsOn(modMenu)
            block()
            finalize {
                // Keep availability in this APK, rather than in preferences left by an older install.
                method("Lslick/android/Settings;", "patched").run {
                    val previous = code.mapNotNull { (it.ref as? StringReference)?.string }.single()
                    val value = previous + settings.joinToString("") { "$it|" }
                    removeInstructions(0, code.size)
                    addInstructions(0, "const-string v0, \"$value\"\nreturn-object v0")
                }
            }
        },
    )
}
