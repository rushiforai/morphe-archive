package app.template.patches.esewa.theme

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall

/*
 * ThemeUtil.setTheme decides the night mode and calls AppCompatDelegate.m(I).
 * The enum switch mapping field and the call pin the method.
 */
object ThemeUtilSetThemeFingerprint : Fingerprint(
    definingClass = "Lcom/esewa/uikit/theme/ThemeUtil;",
    name = "setTheme",
    returnType = "Lcom/esewa/uikit/theme/ThemeType;",
    parameters = listOf("Lcom/esewa/uikit/theme/ThemeType;"),
    filters = listOf(
        fieldAccess(
            definingClass = "Lcom/esewa/uikit/theme/ThemeUtil\$WhenMappings;",
            name = "\$EnumSwitchMapping\$0",
            type = "[I",
        ),
        methodCall(
            definingClass = "Landroidx/appcompat/app/AppCompatDelegate;",
            name = "m",
            parameters = listOf("I"),
        ),
    ),
)
