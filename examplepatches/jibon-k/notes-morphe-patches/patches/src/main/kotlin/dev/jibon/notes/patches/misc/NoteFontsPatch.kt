package dev.jibon.notes.patches.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import dev.jibon.notes.patches.compat.elements
import dev.jibon.notes.patches.compat.frameworkCompatPatch
import dev.jibon.notes.patches.shared.Constants.COMPATIBILITY_NOTES

private const val NOTE_FONTS = "Lsamsungcompat/NoteFonts;"

private object SetSystemFontPathFingerprint : Fingerprint(
    definingClass = "Lcom/samsung/android/sdk/pen/text/SpenFontManager;",
    name = "setSystemFontPath",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
)

private object InitFormatButtonsFingerprint : Fingerprint(
    definingClass = "Lcom/samsung/android/support/senl/nt/composer/main/base/view/menu/toolbar/richtext/manager/RtToolbarMenuItemManager;",
    name = "initTableAndFormatButtons",
    returnType = "V",
    parameters = listOf(),
)

/** Declares the font picker activity and adds libnotesfonts.so (registers imported fonts with the text engine). */
private val noteFontsResourcePatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.documentElement.elements("application").first()
            val activity = document.createElement("activity").apply {
                setAttribute("android:name", "samsungcompat.FontPickerActivity")
                setAttribute("android:exported", "false")
                setAttribute("android:excludeFromRecents", "true")
                setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
            }
            application.appendChild(activity)
        }
        listOf("arm64-v8a", "armeabi-v7a").forEach { abi ->
            val lib = object {}.javaClass.classLoader.getResourceAsStream("notes/native/$abi/libnotesfonts.so")
                ?.use { it.readBytes() } ?: throw PatchException("notes/native/$abi/libnotesfonts.so not found")
            get("lib/$abi/libnotesfonts.so", false).apply { parentFile.mkdirs() }.writeBytes(lib)
        }
    }
}

@Suppress("unused")
val noteFontsPatch = bytecodePatch(
    name = "Note fonts",
    description = "Adds a Font button to the text toolbar: system fonts for note text, and your own .ttf/.otf " +
        "fonts imported into the app.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NOTES)
    dependsOn(frameworkCompatPatch, noteFontsResourcePatch)

    execute {
        SetSystemFontPathFingerprint.method.addInstructions(
            0,
            "invoke-static { p0 }, $NOTE_FONTS->onFontEngine(Landroid/content/Context;)V",
        )
        InitFormatButtonsFingerprint.method.addInstructions(
            0,
            "invoke-static { p0 }, $NOTE_FONTS->onToolbar(Ljava/lang/Object;)V",
        )
    }
}
