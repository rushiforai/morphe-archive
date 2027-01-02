package app.lowmist.patches.telegramx.theme

import app.lowmist.patches.shared.Constants.COMPATIBILITY_TELEGRAM_X
import app.lowmist.patches.telegramx.misc.settings.addSetting
import app.lowmist.patches.telegramx.misc.settings.settingsPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.util.cloneMutable
import com.android.tools.smali.dexlib2.AccessFlags

@Suppress("unused")
val monetAccentThemePatch = patch(
    name = "Monet accent theme",
    description = "Adds an option to use the wallpaper colors of Android for the themes of Telegram X. Needs Android 12 or later."
) {
    compatibleWith(COMPATIBILITY_TELEGRAM_X)

    dependsOn(settingsPatch)

    execute {
        addSetting(
            key = "lowmist_monet_theme",
            title = "Wallpaper colors",
            summary = "Uses the colors of your wallpaper for the themes of Telegram X. " +
                    "Themes that you created or installed keep their own colors."
        )
        addSetting(
            key = "lowmist_monet_black_background",
            title = "Black background",
            summary = "Dark themes with wallpaper colors have a black background"
        )

        // Give the extension the ids of this version of the app.
        fun Fingerprint.returnResultOf(appMethod: Fingerprint) = method.addInstructions(
            0,
            """
                invoke-static { }, ${appMethod.originalMethod}
                move-result-object t0
                return-object t0
            """
        )
        GetColorIdsExtensionFingerprint.returnResultOf(GetColorIdsFingerprint)
        GetPropertyIdsExtensionFingerprint.returnResultOf(GetPropertyIdsFingerprint)

        val baseTheme = BuiltInThemeFingerprint.originalClassDef
        val themeInterface = baseTheme.interfaces.single()
        // The app uses this to know if a theme is dark. It's a default method of the interface.
        val isDark = classDefBy(themeInterface).virtualMethods.single { it.returnType == "Z" && it.parameterTypes.isEmpty() }

        val themes = mutableSetOf(baseTheme.type)
        classDefForEach { classDef ->
            if (classDef.superclass == baseTheme.type
                // Night Black does not extend the class above.
                || themeInterface in classDef.interfaces && classDef.isBuiltInTheme()
            ) {
                themes += classDef.type
            }
        }
        if (themes.size < 3) throw PatchException("Found only ${themes.size} themes")

        themes.forEach { type ->
            mutableClassDefBy(type).apply {
                replaceResult(virtualMethods.single { it.isGetColor() }, isDark.toString(), "Color", "I")
                virtualMethods.singleOrNull { it.isGetProperty() }?.let {
                    replaceResult(it, isDark.toString(), "Property", "F")
                }
            }
        }
    }
}

/**
 * Moves the code of a method to a new method, and changes what the original method returns:
 *
 *     int getColor(int colorId) {
 *         int color = patch_getColor(colorId);
 *         return overrideColor(colorId) ? MonetThemePatch.getColor(color, colorId, isDark()) : color;
 *     }
 *
 * The method has a return for each color, so this is easier than changing all of them.
 */
private fun MutableClass.replaceResult(method: MutableMethod, isDark: String, name: String, type: String) {
    // Private, because a virtual call from a parent class would call the method of the child class, and never end.
    val original = method.cloneMutable(
        name = "patch_get$name",
        accessFlags = AccessFlags.PRIVATE.value or AccessFlags.FINAL.value
    )
    methods.add(original)

    method.addInstructions(
        0,
        """
            invoke-direct { p0, p1 }, $original
            move-result t0
            invoke-static { p1 }, $EXTENSION_CLASS->override$name(I)Z
            move-result t1
            if-eqz t1, :original
            invoke-interface { p0 }, $isDark
            move-result t1
            invoke-static { t0, p1, t1 }, $EXTENSION_CLASS->get$name(${type}IZ)$type
            move-result t0
            :original
            return t0
        """
    )
}
