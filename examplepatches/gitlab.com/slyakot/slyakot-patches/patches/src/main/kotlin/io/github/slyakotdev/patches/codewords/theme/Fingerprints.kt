package io.github.slyakotdev.patches.codewords.theme

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

/**
 * `Lx12;->onCreate()V` in 4.12, where the built-in theme list is created: a
 * nine-element array of theme descriptors (`Lnp1;` = internal name, style
 * resource, title string resource) for `light`, `nightlife`,
 * `autumn_leaves`, `polar_winter`, `pink`, `rosewood`, `island`, `provence`
 * and `christmas`, handed to the tagged theme holder (`Lcr2;`, tag 13). The
 * patch extends this array with the True Black OLED theme (see
 * `TrueBlackOledPatch`); the two theme-name strings pin the construction.
 */
object ThemesArrayOnCreateFingerprint : Fingerprint(
    definingClass = "Lx12;",
    name = "onCreate",
    parameters = listOf(),
    returnType = "V",
    filters = listOf(
        string("nightlife"),
        string("christmas"),
    ),
)

/**
 * `Lrh1;->X(Ljava/lang/String;)V` in 4.12: the Settings fragment's
 * preference-screen builder. It fills the Theme ListPreference entries/values
 * from the theme array, but copies only the first nine descriptors into its
 * list (loop bound is a register holding the constant 9, shared with the
 * nine-language loop above it, so it cannot simply be bumped). The patch
 * recomputes that bound from the array length at the theme loop head. The
 * `_default` language-entry value pins the method.
 */
object ThemeListBuilderFingerprint : Fingerprint(
    definingClass = "Lrh1;",
    name = "X",
    parameters = listOf("Ljava/lang/String;"),
    returnType = "V",
    filters = listOf(
        string("_default"),
    ),
)

/**
 * `AppActivity.w()Lnp1;` in 4.12 (`net.lrstudios.wordgameslib.activities`):
 * resolves the stored `app_theme` preference against the theme array and
 * returns the match (or the first theme). Its scan loop is bounded by the
 * same hardcoded 9, so a tenth theme would never be selected; the patch
 * replaces that constant with the array length.
 */
/**
 * `MainActivity.onCreate(Bundle)` in 4.12
 * (`net.lrstudios.wordgameslib.activities`): after inflating the main screen
 * it sets the window background drawable from the `card_container_background`
 * color resource in code, bypassing the theme's `windowBackground`. The patch
 * routes that color through the extension helper (pure black only when the
 * True Black OLED theme is selected). The ColorDrawable construction pins it.
 */
object MainWindowBackgroundFingerprint : Fingerprint(
    definingClass = "Lnet/lrstudios/wordgameslib/activities/MainActivity;",
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = "Landroid/graphics/drawable/ColorDrawable;", name = "<init>"),
    ),
)

/**
 * `AboutActivity.onCreate(Bundle)` in 4.12
 * (`net.lrstudios.commonlib.helpers`): the About screen extends `LRActivity`
 * directly, so it never gets `AppActivity`'s `setTheme(w())` and always shows
 * the manifest Light theme. The patch applies the selected theme here (and
 * darkens the light page/panel surfaces via the extension helper). The
 * `icon_resid` intent extra pins the method.
 */
object AboutOnCreateFingerprint : Fingerprint(
    definingClass = "Lnet/lrstudios/commonlib/helpers/AboutActivity;",
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
    filters = listOf(
        string("icon_resid"),
    ),
)

/**
 * `LRActivity.setContentView(I)V` in 4.12: after inflating a layout that
 * includes the shared toolbar, it wires the toolbar as the support action
 * bar. The toolbar layout pins a light popup theme, so overflow menus stay
 * white in dark themes; the patch switches the popup theme to AppCompat's
 * dark overlay when True Black OLED is selected. The back-invoked-callback
 * call on the toolbar pins the insertion point.
 */
object ToolbarSetupFingerprint : Fingerprint(
    definingClass = "Lnet/lrstudios/commonlib/ui/LRActivity;",
    name = "setContentView",
    parameters = listOf("I"),
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = "Landroidx/appcompat/widget/Toolbar;", name = "setBackInvokedCallbackEnabled"),
    ),
)

/**
 * `Lhx;->Y()Landroid/app/Dialog;` in 4.12: builds the daily-stats dialog
 * (chart + spinner). The MPAndroidChart axes/data keep their default black
 * colors, invisible on the dark dialog; the patch recolors them via the
 * extension helper after the chart is wired up.
 */
object DailyStatsDialogFingerprint : Fingerprint(
    definingClass = "Lhx;",
    name = "Y",
    parameters = listOf(),
    returnType = "Landroid/app/Dialog;",
    filters = listOf(
        methodCall(definingClass = "Landroid/widget/AdapterView;", name = "setOnItemSelectedListener"),
    ),
)

/**
 * `Lcm1;->M(Landroid/view/View;Landroid/os/Bundle;)V` in 4.12: the store
 * fragment's view-created handler. Its layout uses light hardcoded
 * backgrounds; the patch darkens light surfaces in the inflated tree (list,
 * header panel) via the extension helper.
 */
object StoreViewCreatedFingerprint : Fingerprint(
    definingClass = "Lcm1;",
    name = "M",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = "Landroid/widget/ListView;", name = "addHeaderView"),
    ),
)

object CurrentThemeFingerprint : Fingerprint(
    definingClass = "Lnet/lrstudios/wordgameslib/activities/AppActivity;",
    name = "w",
    isStatic = true,
    parameters = listOf(),
    returnType = "Lnp1;",
    filters = listOf(
        methodCall(definingClass = "Lvw;", name = "x"),
    ),
)
