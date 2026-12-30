/**
 * The southstar21 Patches settings menu, for apps whose bar is the shared kit's
 * ({@link app.southstar21.extension.shared.bar}): the same menu as Instagram's and YouTube Music's.
 *
 * <h2>How an app gets it</h2>
 * <ol>
 *   <li>Build it: in the app's build.gradle.kts add {@code "../shared/src/bar/java"} and
 *   {@code "../shared/src/menu/java"} to the main source set and to {@code generateTranslations}'
 *   {@code code.from(...)}, and {@code "../shared/src/barTest/java"} and
 *   {@code "../shared/src/menuTest/java"} to the test one.</li>
 *   <li>Describe it: one {@link app.southstar21.extension.shared.menu.MenuApp}, made with the app's
 *   {@link app.southstar21.extension.shared.bar.BarApp} and its patches' version. That is enough for the
 *   whole menu; the rest is optional.</li>
 *   <li>Open it: {@code PatchesMenu.open(activity, menuApp, view)} on a tap, with the view tapped, which it
 *   grows out of (or null). It calls {@link app.southstar21.extension.shared.bar.BarKit#init} itself.</li>
 *   <li>Say hello after a restart from the menu: {@code PatchesMenu.afterRestart(activity, menuApp)} as the
 *   app's first activity is created. Without it the app just starts.</li>
 * </ol>
 *
 * <h2>What an app can add</h2>
 * <ul>
 *   <li>{@link app.southstar21.extension.shared.menu.MenuApp#overlaps}: the Compatibility page, one
 *   {@link app.southstar21.extension.shared.menu.Overlap} per thing another patch bundle also does. Null
 *   (the default) for no page.</li>
 *   <li>{@link app.southstar21.extension.shared.menu.MenuApp#rows}: rows of its own on the first page, each
 *   a {@link app.southstar21.extension.shared.menu.MenuRow}: a setting, or something that opens.</li>
 *   <li>{@link app.southstar21.extension.shared.menu.MenuApp#has}: which settings this build has; the menu leaves
 *   the rest out.</li>
 *   <li>{@link app.southstar21.extension.shared.menu.MenuApp#withoutEffect}: why a setting does nothing right now
 *   (another bundle does the same thing already), which its row then says.</li>
 *   <li>{@link app.southstar21.extension.shared.menu.PatchesMenu#restart}: a restart of the app as the menu does
 *   it, for a row of the app's own.</li>
 *   <li>{@link app.southstar21.extension.shared.menu.PatchesMenu#icon}: the icon for the app's own way in
 *   (a row on its settings page).</li>
 * </ul>
 *
 * <p>Settings an app makes itself are the kit's types
 * ({@link app.southstar21.extension.shared.bar.BooleanSetting} and the others): stored with the bar's, found by
 * search, counted by the restart bar and put back by Reset all.
 *
 * <p>Every word goes through {@link app.southstar21.extension.shared.settings.Tr}; give plain English. All calls
 * on the main thread. Nothing here may take the app down: opening catches what goes wrong and logs it.
 */
package app.southstar21.extension.shared.menu;
