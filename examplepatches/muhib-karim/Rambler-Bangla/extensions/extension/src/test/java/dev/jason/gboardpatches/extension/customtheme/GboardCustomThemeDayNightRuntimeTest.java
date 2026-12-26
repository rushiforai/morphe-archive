package dev.jason.gboardpatches.extension.customtheme;
import static org.junit.Assert.*;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Build;
import android.os.UserManager;
import android.view.inputmethod.EditorInfo;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.*;
import org.robolectric.shadow.api.Shadow;
import org.robolectric.shadows.ShadowUserManager;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
@RunWith(RobolectricTestRunner.class) @Config(sdk = Build.VERSION_CODES.UPSIDE_DOWN_CAKE, manifest = Config.NONE) @ConscryptMode(ConscryptMode.Mode.OFF) public final class GboardCustomThemeDayNightRuntimeTest {
    private Context app;
    private SharedPreferences prefs;
    private ShadowUserManager shadowUserManager;
    private int originalUiMode;
    private final Set<File> tempFiles = new LinkedHashSet<>();
    @Before public void setUp() {
        GboardCustomThemeDayNightRuntime.resetForTesting(); app = RuntimeEnvironment.getApplication();
        originalUiMode = app.getResources().getConfiguration().uiMode; UserManager um = (UserManager) app.getSystemService(Context.USER_SERVICE);
        shadowUserManager = Shadow.extract(um); shadowUserManager.setUserUnlocked(true); prefs = GboardPatchesSettings.preferences(app);
        prefs.edit().clear().commit(); setSystemNightMode(false);
    }
    @After public void tearDown() {
        for (File file : tempFiles) {
            if (file.exists()) { file.delete(); }
        }
        tempFiles.clear();
        if (prefs != null) { prefs.edit().clear().commit(); }
        app.getResources().getConfiguration().uiMode = originalUiMode;
        if (shadowUserManager != null) { shadowUserManager.setUserUnlocked(true); }
        GboardCustomThemeDayNightRuntime.resetForTesting();
    }
    @Test public void disabledAndDirectBootLockedFailClosed() {
        assertFalse(GboardCustomThemeDayNightRuntime.isDayNightOverrideActive(app));
        assertNull(GboardCustomThemeDayNightRuntime.resolveSpecForEditor(app, editor("com.example.app", null)));
        assertEquals(-1, GboardCustomThemeDayNightRuntime.shouldResetInputViewOnEditorChange(app, editor("com.example.app", null)));
        assertEquals(-1, GboardCustomThemeDayNightRuntime.resolveKeyBorderOverride(app)); GboardCustomThemeSettings.writeEnabled(prefs, true);
        GboardCustomThemeSettings.writeDayNightEnabled(prefs, true);
        GboardCustomThemeSettings.writeSlotTheme(prefs, false, GboardCustomThemeSettings.SPEC_STOCK_SYSTEM_LIGHT, "Light", GboardCustomThemeSettings.KEY_BORDER_ON);
        assertTrue(GboardCustomThemeDayNightRuntime.isDayNightOverrideActive(app)); shadowUserManager.setUserUnlocked(false);
        assertFalse(GboardCustomThemeDayNightRuntime.isDayNightOverrideActive(app));
        assertNull(GboardCustomThemeDayNightRuntime.resolveSpecForEditor(app, editor("com.example.app", null)));
        assertEquals(-1, GboardCustomThemeDayNightRuntime.shouldResetInputViewOnEditorChange(app, editor("com.example.app", null)));
        assertEquals(-1, GboardCustomThemeDayNightRuntime.resolveKeyBorderOverride(app));
        assertFalse(GboardCustomThemeDayNightRuntime.isEffectiveDarkMode(app)); setSystemNightMode(true);
        assertTrue(GboardCustomThemeDayNightRuntime.isEffectiveDarkMode(app));
        assertTrue(GboardCustomThemeDayNightRuntime.isEffectiveDarkModeForDraw(app));
    }
    @Test public void systemDayAndNightSelectSlotsAndRejectInvalidFiles() throws Exception {
        File dayZip = createUserThemeFile("user_theme_day_test.zip"); File nightZip = createUserThemeFile("user_theme_night_test.zip");
        GboardCustomThemeSettings.writeEnabled(prefs, true); GboardCustomThemeSettings.writeDayNightEnabled(prefs, true);
        GboardCustomThemeSettings.writeSlotTheme(prefs, false, "files:" + dayZip.getName(), "Day", GboardCustomThemeSettings.KEY_BORDER_OFF);
        GboardCustomThemeSettings.writeSlotTheme(prefs, true, "files:" + nightZip.getName(), "Night", GboardCustomThemeSettings.KEY_BORDER_ON);
        setSystemNightMode(false);
        assertEquals("files:" + dayZip.getName(), GboardCustomThemeDayNightRuntime.resolveSpecForEditor(app, editor("com.example.day", null)));
        assertEquals(0, GboardCustomThemeDayNightRuntime.resolveKeyBorderOverride(app)); setSystemNightMode(true);
        assertEquals("files:" + nightZip.getName(), GboardCustomThemeDayNightRuntime.resolveSpecForEditor(app, editor("com.example.night", null)));
        assertEquals(1, GboardCustomThemeDayNightRuntime.resolveKeyBorderOverride(app));
        // Unset -> null, valid stock sentinel -> sentinel, traversal or missing file -> null.
        GboardCustomThemeSettings.writeSlotTheme(prefs, false, GboardCustomThemeSettings.SPEC_UNSET, "", GboardCustomThemeSettings.KEY_BORDER_DEFAULT);
        setSystemNightMode(false); assertNull(GboardCustomThemeDayNightRuntime.resolveSpecForEditor(app, editor("com.example.unset", null)));
        assertEquals(-1, GboardCustomThemeDayNightRuntime.resolveKeyBorderOverride(app));
        GboardCustomThemeSettings.writeSlotTheme(prefs, false, GboardCustomThemeSettings.SPEC_STOCK_DYNAMIC_LIGHT, "Dynamic Light", null);
        assertEquals(GboardCustomThemeSettings.KEY_BORDER_DEFAULT, GboardCustomThemeSettings.readSlotKeyBorder(prefs, false));
        assertEquals(GboardCustomThemeSettings.SPEC_STOCK_DYNAMIC_LIGHT, GboardCustomThemeDayNightRuntime.resolveSpecForEditor(app, editor("com.example.dyn", null)));
        GboardCustomThemeSettings.writeSlotTheme(prefs, true, "files:../evil.zip", "Bad", null);
        assertFalse(GboardCustomThemeDayNightRuntime.isValidUsableSpec(app, "files:../evil.zip"));
        assertFalse(GboardCustomThemeDayNightRuntime.isValidUsableSpec(app, "files:sub/dir.zip"));
        assertFalse(GboardCustomThemeDayNightRuntime.isValidUsableSpec(app, "files:nonexistent_theme.zip")); setSystemNightMode(true);
        assertNull(GboardCustomThemeDayNightRuntime.resolveSpecForEditor(app, editor("com.example.bad", null)));
    }

    @Test public void pickerThemeSpecTracksActiveSlotAndFallsBackForStockSentinels() throws Exception {
        assertNull(GboardCustomThemeDayNightRuntime.resolvePickerThemeSpec(app));
        File dayZip = createUserThemeFile("user_theme_picker_day.zip"); File nightZip = createUserThemeFile("user_theme_picker_night.zip");
        GboardCustomThemeSettings.writeEnabled(prefs, true); GboardCustomThemeSettings.writeDayNightEnabled(prefs, true);
        GboardCustomThemeSettings.writeSlotTheme(prefs, false, "files:" + dayZip.getName(), "Day", null);
        GboardCustomThemeSettings.writeSlotTheme(prefs, true, "files:" + nightZip.getName(), "Night", null);
        setSystemNightMode(false);
        assertEquals("files:" + dayZip.getName(), GboardCustomThemeDayNightRuntime.resolvePickerThemeSpec(app));
        assertNull(GboardCustomThemeDayNightRuntime.resolvePickerThemeItem(app));
        setSystemNightMode(true);
        assertEquals("files:" + nightZip.getName(), GboardCustomThemeDayNightRuntime.resolvePickerThemeSpec(app));
        GboardCustomThemeSettings.writeSlotTheme(prefs, true, GboardCustomThemeSettings.SPEC_STOCK_DYNAMIC_DARK, "Dyn", null);
        assertNull(GboardCustomThemeDayNightRuntime.resolvePickerThemeSpec(app));
        GboardCustomThemeSettings.writeDayNightEnabled(prefs, false);
        assertNull(GboardCustomThemeDayNightRuntime.resolvePickerThemeSpec(app));
        assertNull(GboardCustomThemeDayNightRuntime.resolvePickerThemeSpec(null));
    }
    @Test @Config(sdk = Build.VERSION_CODES.R) public void dynamicSentinelsFallBackToSystemOnPreAndroid12() {
        GboardCustomThemeSettings.writeEnabled(prefs, true); GboardCustomThemeSettings.writeDayNightEnabled(prefs, true);
        GboardCustomThemeSettings.writeSlotTheme(prefs, false, GboardCustomThemeSettings.SPEC_STOCK_DYNAMIC_LIGHT, "Dyn Light", null);
        GboardCustomThemeSettings.writeSlotTheme(prefs, true, GboardCustomThemeSettings.SPEC_STOCK_DYNAMIC_DARK, "Dyn Dark", null);
        setSystemNightMode(false);
        assertEquals(GboardCustomThemeSettings.SPEC_STOCK_SYSTEM_LIGHT, GboardCustomThemeDayNightRuntime.resolveSpecForEditor(app, editor("com.example.app", null)));
        setSystemNightMode(true);
        assertEquals(GboardCustomThemeSettings.SPEC_STOCK_SYSTEM_DARK, GboardCustomThemeDayNightRuntime.resolveSpecForEditor(app, editor("com.example.app", null)));
    }
    @Test public void editorHintsAndPerAppOverridesFollowPriorityAndStayExclusive() {
        GboardCustomThemeSettings.writeEnabled(prefs, true); GboardCustomThemeSettings.writeDayNightEnabled(prefs, true);
        GboardCustomThemeSettings.writeSlotTheme(prefs, false, GboardCustomThemeSettings.SPEC_STOCK_SYSTEM_LIGHT, "Day", null);
        GboardCustomThemeSettings.writeSlotTheme(prefs, true, GboardCustomThemeSettings.SPEC_STOCK_SYSTEM_DARK, "Night", null);
        String ownPkg = app.getPackageName(); setSystemNightMode(false);
        // Stock Gboard package hint works even for renamed packages.
        assertEquals(GboardCustomThemeSettings.SPEC_STOCK_SYSTEM_DARK, GboardCustomThemeDayNightRuntime.resolveSpecForEditor(app, editor("com.app.a", "com.google.android.inputmethod.latin.darkMode")));
        // Own package dark hint works.
        assertEquals(GboardCustomThemeSettings.SPEC_STOCK_SYSTEM_DARK, GboardCustomThemeDayNightRuntime.resolveSpecForEditor(app, editor("com.app.b", ownPkg + ".darkMode")));
        // lightMode wins over darkMode when both are present.
        setSystemNightMode(true);
        assertEquals(GboardCustomThemeSettings.SPEC_STOCK_SYSTEM_LIGHT, GboardCustomThemeDayNightRuntime.resolveSpecForEditor(app, editor("com.app.c", ownPkg + ".darkMode,com.google.android.inputmethod.latin.lightMode")));
        // Mutual exclusivity: moving pkg from Force Day to Force Night removes it from Force Day.
        GboardCustomThemeSettings.writeForceDayApps(prefs, Collections.singleton("com.termux"));
        assertTrue(GboardCustomThemeSettings.readForceDayApps(prefs).contains("com.termux"));
        GboardCustomThemeSettings.writeForceNightApps(prefs, new LinkedHashSet<>(Arrays.asList("com.termux", "org.mozilla.firefox")));
        assertFalse(GboardCustomThemeSettings.readForceDayApps(prefs).contains("com.termux"));
        assertTrue(GboardCustomThemeSettings.readForceNightApps(prefs).contains("com.termux"));
        // Per-app Force Night beats privateImeOptions lightMode and system Day mode.
        setSystemNightMode(false); EditorInfo termuxLightHint = editor("com.termux", ownPkg + ".lightMode");
        assertEquals(GboardCustomThemeSettings.SPEC_STOCK_SYSTEM_DARK, GboardCustomThemeDayNightRuntime.resolveSpecForEditor(app, termuxLightHint));
        assertTrue(GboardCustomThemeDayNightRuntime.isEffectiveDarkMode(app));
        assertTrue(GboardCustomThemeDayNightRuntime.isEffectiveDarkModeForDraw(app));
        // Null EditorInfo (Lrmu.a subview lookup) preserves active Force-Night app instead of clobbering it.
        assertEquals(GboardCustomThemeSettings.SPEC_STOCK_SYSTEM_DARK, GboardCustomThemeDayNightRuntime.resolveSpecForEditor(app, null));
        assertTrue(GboardCustomThemeDayNightRuntime.isEffectiveDarkModeForDraw(app));
        //parsePackageNames rejects invalid tokens and keeps valid reverse-DNS packages.
        Set<String> parsed = GboardCustomThemeSettings.parsePackageNames("com.example.one, bad..pkg.. , no_dot org.app_two;invalid!pkg");
        assertTrue(parsed.contains("com.example.one")); assertTrue(parsed.contains("org.app_two")); assertEquals(2, parsed.size());
    }
    @Test public void editorChangeResetContractHandlesSteadyStateTransitionAndDisableWithoutLooping() {
        GboardCustomThemeSettings.writeEnabled(prefs, true); GboardCustomThemeSettings.writeDayNightEnabled(prefs, true);
        GboardCustomThemeSettings.writeSlotTheme(prefs, false, GboardCustomThemeSettings.SPEC_STOCK_SYSTEM_LIGHT, "Day", GboardCustomThemeSettings.KEY_BORDER_ON);
        GboardCustomThemeSettings.writeSlotTheme(prefs, true, GboardCustomThemeSettings.SPEC_STOCK_SYSTEM_DARK, "Night", GboardCustomThemeSettings.KEY_BORDER_OFF);
        GboardCustomThemeSettings.writeForceNightApps(prefs, Collections.singleton("com.forced.night"));
        // Load initial state in Day system app -> returns 0 (handled, no reset needed yet).
        EditorInfo dayEditor = editor("com.plain.day", null);
        assertEquals(0, GboardCustomThemeDayNightRuntime.shouldResetInputViewOnEditorChange(app, dayEditor));
        assertEquals(GboardCustomThemeSettings.SPEC_STOCK_SYSTEM_LIGHT, GboardCustomThemeDayNightRuntime.resolveSpecForEditor(app, dayEditor));
        // Same Day app again -> steady state -> 0 (no reset, never delegates to stock Lpit.d).
        assertEquals(0, GboardCustomThemeDayNightRuntime.shouldResetInputViewOnEditorChange(app, dayEditor));
        // Switch into Force-Night app whose EditorInfo falsely carries lightMode -> must return 1 to reset!
        EditorInfo forcedNightEditor = editor("com.forced.night", "com.google.android.inputmethod.latin.lightMode");
        assertEquals(1, GboardCustomThemeDayNightRuntime.shouldResetInputViewOnEditorChange(app, forcedNightEditor));
        // Input view recreates and resolves Night theme.
        assertEquals(GboardCustomThemeSettings.SPEC_STOCK_SYSTEM_DARK, GboardCustomThemeDayNightRuntime.resolveSpecForEditor(app, forcedNightEditor));
        // Second call in same Force-Night app with lightMode hint returns 0 (does NOT delegate to stock Lpit.d).
        assertEquals(0, GboardCustomThemeDayNightRuntime.shouldResetInputViewOnEditorChange(app, forcedNightEditor));
        // Preference change marks state dirty so next editor start returns 1 once.
        GboardCustomThemeSettings.writeSlotKeyBorder(prefs, true, GboardCustomThemeSettings.KEY_BORDER_ON);
        assertEquals(1, GboardCustomThemeDayNightRuntime.shouldResetInputViewOnEditorChange(app, forcedNightEditor));
        assertEquals(GboardCustomThemeSettings.SPEC_STOCK_SYSTEM_DARK, GboardCustomThemeDayNightRuntime.resolveSpecForEditor(app, forcedNightEditor));
        assertEquals(0, GboardCustomThemeDayNightRuntime.shouldResetInputViewOnEditorChange(app, forcedNightEditor));
        // Turning Day/Night OFF after being active returns 1 once to hand back to stock, then -1 thereafter.
        GboardCustomThemeSettings.writeDayNightEnabled(prefs, false);
        assertEquals(1, GboardCustomThemeDayNightRuntime.shouldResetInputViewOnEditorChange(app, dayEditor));
        assertEquals(-1, GboardCustomThemeDayNightRuntime.shouldResetInputViewOnEditorChange(app, dayEditor));
    }
    @Test public void listInstalledUserThemeFilesOrdersNewestFirstAndFiltersOthers() throws Exception {
        File older = createUserThemeFile("user_theme_1000.zip"); File newer = createUserThemeFile("user_theme_2000.zip");
        older.setLastModified(1_000_000L); newer.setLastModified(2_000_000L); File ignored = new File(app.getFilesDir(), "other_file.zip");
        try(FileOutputStream out = new FileOutputStream(ignored)) { out.write("x".getBytes(StandardCharsets.UTF_8)); }
        tempFiles.add(ignored); List<String> files = GboardCustomThemeInstaller.listInstalledUserThemeFiles(app);
        assertTrue(files.indexOf(newer.getName()) >= 0); assertTrue(files.indexOf(older.getName()) > files.indexOf(newer.getName()));
        assertFalse(files.contains("other_file.zip"));
    }
    private File createUserThemeFile(String name) throws Exception {
        File file = new File(app.getFilesDir(), name);
        try(FileOutputStream out = new FileOutputStream(file)) {
            out.write(new byte[]{
                1, 2, 3, 4
            });
        }
        tempFiles.add(file); return file;
    }
    private void setSystemNightMode(boolean night) {
        Configuration cfg = app.getResources().getConfiguration();
        cfg.uiMode = (cfg.uiMode & ~Configuration.UI_MODE_NIGHT_MASK) | (night ? Configuration.UI_MODE_NIGHT_YES : Configuration.UI_MODE_NIGHT_NO);
    }
    private static EditorInfo editor(String packageName, String privateImeOptions) {
        EditorInfo info = new EditorInfo(); info.packageName = packageName; info.privateImeOptions = privateImeOptions; return info;
    }
}
