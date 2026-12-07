/*
 * Adapted from mnhqngl/quang-patches (GPL-3.0). See NOTICE and docs/messenger/THIRD_PARTY_NOTICES.md.
 */
package app.zaxor.patches.messenger.media

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.string
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_MEDIA
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val STOCK_PHOTOS_PKG = "com.google.android.apps.photos"
private val ANDROID_PACKAGE_REGEX = Regex("""^[a-zA-Z][a-zA-Z0-9_]*(\.[a-zA-Z][a-zA-Z0-9_]*)+$""")

internal object GooglePhotosPickerFingerprint : Fingerprint(
    returnType = "Ljava/util/List;",
    parameters = listOf(),
    filters = listOf(
        methodCall(definingClass = "Landroid/content/pm/PackageManager;", name = "queryIntentActivities"),
        string(STOCK_PHOTOS_PKG),
        methodCall(definingClass = "Ljava/lang/String;", name = "equals"),
        string("Google Photos"),
    ),
)

@Suppress("unused")
val changePhotosPickerPackagePatch = bytecodePatch(
    name = "Change Photos picker package",
    description = "Redirects Messenger's media-tray Google Photos shortcut to a custom patched Photos package name (e.g., app.morphe.android.apps.photos).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val photosPackage by stringOption(
        key = "photosPackage",
        default = "app.morphe.android.apps.photos",
        title = "Custom Photos package",
        description = "Target package name of your patched Google Photos app.",
        required = true,
    ) { it != null && ANDROID_PACKAGE_REGEX.matches(it.trim()) }

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.CHANGE_PHOTOS_PICKER_PACKAGE)
        val newPkg = photosPackage?.trim().orEmpty()
        if (!ANDROID_PACKAGE_REGEX.matches(newPkg)) {
            throw PatchException("Messenger changePhotosPickerPackage: Invalid Android package name '$newPkg'")
        }
        val match = GooglePhotosPickerFingerprint.methodOrNull
            ?: throw PatchException("Messenger changePhotosPickerPackage: Could not match Google Photos picker query")
        val idx = GooglePhotosPickerFingerprint.instructionMatches[1].index
        val reg = match.getInstruction<OneRegisterInstruction>(idx).registerA
        match.replaceInstruction(idx, "const-string v$reg, \"$newPkg\"")
    }
}
