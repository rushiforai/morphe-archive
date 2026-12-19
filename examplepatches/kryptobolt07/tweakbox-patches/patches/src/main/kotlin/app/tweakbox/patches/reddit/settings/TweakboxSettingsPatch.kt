package app.tweakbox.patches.reddit.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.readXml
import app.morphe.patcher.patch.resourceXml

private const val SETTINGS = "Lapp/tweakbox/extension/reddit/TweakboxSettings;"
private const val BASE_SCREEN = "Lcom/reddit/screen/BaseScreen;"

private object SettingsResources

private object BaseScreenAttachFingerprint : Fingerprint(
    definingClass = BASE_SCREEN,
    parameters = listOf("Landroid/view/View;"),
    returnType = "V",
    strings = listOf("onAttach"),
)

private object BaseScreenDetachFingerprint : Fingerprint(
    definingClass = BASE_SCREEN,
    parameters = listOf("Landroid/view/View;"),
    returnType = "V",
    strings = listOf("onDetach"),
)

/**
 * Adds "Extra features" to Reddit's settings list and wires Reddit's own Compose components for every patch with UI.
 * It has no name, so it is never offered on its own. Every patch with options depends on it, and the patcher runs it
 * once.
 */
internal val tweakboxSettingsPatch = patch {
    extendWith("extensions/reddit.mpe")

    execute {
        checkNotNull(SettingsResources::class.java.getResourceAsStream("/reddit/settings/values/strings.xml")).use { source ->
            readXml(source).use { strings ->
                resourceXml("res/values/strings.xml").use { destination ->
                    strings.elements("string").forEach { destination.root.appendCopy(it) }
                }
            }
        }
        BaseScreenAttachFingerprint.match().method.addInstruction(
            0,
            "invoke-static {p0, p1}, $SETTINGS->onScreenAttached(Ljava/lang/Object;Landroid/view/View;)V",
        )
        BaseScreenDetachFingerprint.match().method.addInstruction(
            0,
            "invoke-static {p0, p1}, $SETTINGS->onScreenDetached(Ljava/lang/Object;Landroid/view/View;)V",
        )
        wireRedditCompose()
        installSettingsEntry()
    }
}
