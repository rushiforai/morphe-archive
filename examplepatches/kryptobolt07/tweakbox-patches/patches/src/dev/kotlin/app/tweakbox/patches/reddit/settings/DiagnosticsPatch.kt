package app.tweakbox.patches.reddit.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.PatcherContext
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.tweakbox.patches.shared.Constants.COMPATIBILITY_REDDIT
import app.morphe.patcher.patch.readXml
import app.morphe.patcher.patch.resourceXml
import app.tweakbox.patches.reddit.chat.replaceBridge
import java.util.Base64
import java.util.logging.Logger

private const val DIAGNOSTICS = "Lapp/tweakbox/extension/reddit/Diagnostics;"
private object DiagnosticResources

@Suppress("unused")
val diagnosticsPatch = patch(
    name = "Patch diagnostics",
    description = "Adds optional in-memory diagnostics recording and a shareable report under Extra features. Recording starts off.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    extendWith("extensions/reddit.mpe")
    dependsOn(tweakboxSettingsPatch)
    execute { wireDiagnostics() }
}

private fun wireDiagnostics() {
    val source = checkNotNull(DiagnosticResources::class.java.getResourceAsStream("/reddit/diagnostics.xml"))
    source.use {
        readXml(it).use { strings ->
            resourceXml("res/values/strings.xml").use { destination ->
                strings.elements("string").forEach { destination.root.appendCopy(it) }
            }
        }
    }
    val encoded = Base64.getEncoder().encodeToString(selectedNames().toByteArray())
    replaceBridge(DIAGNOSTICS, "selection", 1) {
        """
            const-string/jumbo v0, "$encoded"
            return-object v0
        """
    }
    // Observe before Compose hit testing, including a tap that never reaches the AndroidView.
    Fingerprint(
        definingClass = "Landroidx/compose/ui/platform/",
        name = "dispatchTouchEvent",
        parameters = listOf("Landroid/view/MotionEvent;"),
        returnType = "Z",
    ).method.addInstruction(
        0,
        "invoke-static/range {p0 .. p1}, $DIAGNOSTICS->touch(Landroid/view/View;Landroid/view/MotionEvent;)V",
    )
}

// The patcher exposes no public selection API. Read only names, never options. Manager may
// shrink these internal accessors, so failure must leave the diagnostic build usable.
private fun selectedNames(): String = try {
    val companion = PatcherContext::class.java.getField("Companion").get(null)
    fun Any.property(name: String) = javaClass.methods.single {
        it.name.substringBefore('$') == name && it.parameterCount == 0
    }.invoke(this)
    val context = checkNotNull(companion.property("getCurrent"))
    val selected = context.property("getExecutablePatches") as Collection<*>
    val names = selected.filterIsInstance<Patch>().mapNotNull { it.name }
        .map { it.replace(Regex("[\\p{Cc}\\p{Cf}]"), " ").take(128) }.sorted()
    check(names.isNotEmpty())
    names.joinToString("\n").take(20000)
} catch (failure: Exception) {
    Logger.getLogger("Tweakbox").warning("Patch selection unavailable: ${failure.javaClass.simpleName}")
    "Unavailable"
}
