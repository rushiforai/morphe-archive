package app.czyeru.patches.tasks.misc.theme

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Tasks.org 15.14.1 (generic) keeps its class names, so these fingerprints match by name. The
 * settings theme's content block is an R8-merged lambda, so it only matches this build.
 */

internal const val TASKS_THEME_KT = "Lorg/tasks/themes/TasksThemeKt;"
internal const val THEME_BASE = "Lorg/tasks/themes/ThemeBase;"
internal const val COLOR_SCHEME = "Landroidx/compose/material3/ColorScheme;"

/** `TasksTheme(theme, primary, content)`: builds the color scheme and calls `MaterialTheme`. */
object TasksThemeFingerprint : Fingerprint(
    definingClass = TASKS_THEME_KT,
    name = "TasksTheme",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(
        "I",
        "I",
        "Landroidx/compose/runtime/internal/ComposableLambdaImpl;",
        "Landroidx/compose/runtime/Composer;",
        "I",
        "I",
    ),
)

/**
 * The lambdas R8 merged into one class. Case 0 is `TasksSettingsTheme`'s content: it copies the
 * scheme with the settings surface and card colors and calls `MaterialTheme` again.
 */
object TasksSettingsThemeContentFingerprint : Fingerprint(
    definingClass = "Lorg/tasks/themes/TasksThemeKt\$\$ExternalSyntheticLambda2;",
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
)

/** The window background of the settings screens. */
object GetSettingsSurfaceColorFingerprint : Fingerprint(
    definingClass = THEME_BASE,
    name = "getSettingsSurfaceColor",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroidx/fragment/app/FragmentActivity;"),
)

/** The 48-color constructor. Its field writes give the parameter order. */
object ColorSchemeConstructorFingerprint : Fingerprint(
    definingClass = COLOR_SCHEME,
    name = "<init>",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes.size == 48 },
)
