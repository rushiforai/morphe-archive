package community.prism.vaporgram

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch

private val root = "L${PACKAGE.replace('.', '/')}/"
private val settingsBinding = "${root}databinding/ActivitySettingsPageBinding;"

private object SettingsContent : Fingerprint(
    definingClass = "${root}ui/activities/extra/SettingsPageActivity;",
    isStatic = false,
    parameters = emptyList(),
    returnType = "V",
    filters = listOf(
        methodCall(smali = "$settingsBinding->inflate(Landroid/view/LayoutInflater;)$settingsBinding"),
        methodCall(smali = "Landroid/app/Activity;->setContentView(Landroid/view/View;)V")
    )
)

@Suppress("unused")
val prismSettings = patch(
    name = "Prism settings",
    description = "Change the startup tab, wallpaper and share screen controls from Vaporgram Settings.",
    default = true
) {
    compatibleWith(vaporgram)
    dependsOn(tabHook, wallpaperHook, ratingHook, reminderHook)
    execute {
        requireSupportedVersion()
        setFallback("menuEnabled", 1)
        val match = SettingsContent.matchAll(1..1).single()
        match.method.addInstructions(match.instructionMatches.last().index + 1,
            "invoke-static {p0}, $PRISM->install(Landroid/app/Activity;)V")
    }
}
