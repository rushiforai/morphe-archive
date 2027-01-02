package app.lowmist.patches.telegramx.theme

import app.lowmist.patches.shared.Constants.EXTENSION_PACKAGE
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method

internal const val EXTENSION_CLASS = "$EXTENSION_PACKAGE/theme/MonetThemePatch;"

/**
 * Creates a map with the id of each color name. MonetThemePatch.java must not use the names here, or it also matches.
 */
internal object GetColorIdsFingerprint : Fingerprint(
    returnType = "Ljava/util/Map;",
    parameters = listOf(),
    filters = listOf(
        string("avatarSavedMessages"),
        string("nameInactive")
    )
)

/**
 * Creates a map with the id of each property name.
 */
internal object GetPropertyIdsFingerprint : Fingerprint(
    returnType = "Ljava/util/Map;",
    parameters = listOf(),
    filters = listOf(
        string("wallpaperId"),
        string("lightStatusBar")
    )
)

internal object GetColorIdsExtensionFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "getColorIds"
)

internal object GetPropertyIdsExtensionFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "getPropertyIds"
)

private val SWITCHES = setOf(Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH)

/**
 * The class that most of the themes of the app extend. Its source code is generated, and has one large switch with the
 * color of each id, and another with the value of each property:
 *
 *     int getColor(int colorId) { switch (colorId) { case ColorId.filling: return 0xffffffff; ... } }
 *     float getProperty(int propertyId) { switch (propertyId) { ... } }
 */
internal object BuiltInThemeFingerprint : Fingerprint(
    returnType = "I",
    parameters = listOf("I"),
    custom = { _, classDef ->
        // Classes that nothing extends are final.
        !AccessFlags.FINAL.isSet(classDef.accessFlags) && classDef.isBuiltInTheme()
    }
)

internal fun Method.isGetColor() = returnType == "I" && parameterTypes == listOf("I")
internal fun Method.isGetProperty() = returnType == "F" && parameterTypes == listOf("I")

/**
 * The theme of the user and an imported theme have no switch, as they get the colors from a file.
 */
internal fun ClassDef.isBuiltInTheme(): Boolean {
    val getColor = virtualMethods.singleOrNull { it.isGetColor() } ?: return false
    return virtualMethods.count { it.isGetProperty() } == 1
            && getColor.implementation?.instructions?.any { it.opcode in SWITCHES } == true
}
