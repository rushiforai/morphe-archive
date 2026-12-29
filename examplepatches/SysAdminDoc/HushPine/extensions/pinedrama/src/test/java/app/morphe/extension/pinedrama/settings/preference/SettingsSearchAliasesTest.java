package app.morphe.extension.pinedrama.settings.preference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.os.Looper;
import android.preference.Preference;
import android.preference.PreferenceScreen;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.pinedrama.settings.L10n;
import app.morphe.extension.pinedrama.settings.Settings;
import app.morphe.extension.pinedrama.settings.SettingsStatus;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;

/**
 * Search read only titles, summaries and a few keywords, so the names people use for a feature
 * ("autoplay", "AI") found nothing, and a choice row was findable only by the choice it was set
 * to: "a smaller file" answered nothing while Sound format was set to anything else.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
@SuppressWarnings("deprecation")
public class SettingsSearchAliasesTest {
    private final Map<Field, Boolean> statuses = new LinkedHashMap<>();
    private ActivityController<Activity> owner;

    @Before public void setUp() throws Exception {
        Utils.setContext(RuntimeEnvironment.getApplication());
        for (Field field : SettingsStatus.class.getDeclaredFields()) {
            if (field.getType() == boolean.class && Modifier.isStatic(field.getModifiers())) {
                field.setAccessible(true);
                statuses.put(field, field.getBoolean(null));
                field.setBoolean(null, true);
            }
        }
        Settings.DOWNLOAD_SOUND_FORMAT.resetToDefault();
    }

    @After public void tearDown() throws Exception {
        if (owner != null) owner.pause().stop().destroy();
        Settings.DOWNLOAD_SOUND_FORMAT.resetToDefault();
        for (Map.Entry<Field, Boolean> entry : statuses.entrySet()) {
            entry.getKey().setBoolean(null, entry.getValue());
        }
        statuses.clear();
    }

    @Test public void commonFeatureNamesFindTheirRows() throws Exception {
        PineDramaPreferenceFragment search = attachSearch();
        assertFinds(search, "autoplay", "Stop search results playing on their own");
        assertFinds(search, "auto play", "Stop search results playing on their own");
        assertFinds(search, "search suggestions", "Hide suggestions on the search page");
        assertFinds(search, "ai", "Hide the Tako chat");
        assertFinds(search, "ai", "Hide suggested replies");
        assertFinds(search, "save photos", "Download original photos");
        // The patches' own names in Morphe.
        assertFinds(search, "telemetry", "Stop analytics and tracking");
        assertFinds(search, "avatar rings", "Remove story rings");
        assertFinds(search, "avatar rings", "Remove the LIVE ring");
        assertFinds(search, "sanitize", "Clean up shared links");
    }

    /**
     * Morphe lists patches by name and their rows rarely repeat it: Look like the store app's switch
     * is Pass PineDrama's install checks, and the patch's name found nothing (#16). Every patch's name
     * typed whole finds a row of a setting it owns, after the rows that show the words.
     */
    @Test public void everyPatchNameFindsItsRows() throws Exception {
        PineDramaPreferenceFragment search = attachSearch();
        assertFinds(search, "Look like the store app", "Pass PineDrama's install checks");

        Method indexed = PineDramaPreferenceFragment.class.getDeclaredMethod("searchableRows", android.content.Context.class);
        indexed.setAccessible(true);
        Map<String, String> titles = new java.util.HashMap<>();
        for (Object row : (List<?>) indexed.invoke(search, owner.get())) {
            SettingsSearchController.SearchResult result = (SettingsSearchController.SearchResult) row;
            titles.put(result.key, result.title);
        }
        org.json.JSONObject patches = new org.json.JSONObject(new String(java.nio.file.Files.readAllBytes(
                repositoryFile("patches/settings-defaults-owners.json").toPath()),
                java.nio.charset.StandardCharsets.UTF_8)).getJSONObject("patches");
        List<String> missed = new ArrayList<>();
        for (java.util.Iterator<String> names = patches.keys(); names.hasNext(); ) {
            String name = names.next();
            org.json.JSONArray fields = patches.getJSONArray(name);
            List<String> rows = new ArrayList<>();
            for (int index = 0; index < fields.length(); index++) {
                String title = titles.get(settingKey(fields.getString(index)));
                if (title != null) rows.add(title);
            }
            List<String> found = search(search, name);
            if (Collections.disjoint(found, rows)) missed.add(name + " owns " + rows + " and found " + found);
        }
        assertTrue("patch names that find none of their rows:\n" + String.join("\n", missed), missed.isEmpty());
    }

    private static String settingKey(String field) throws Exception {
        for (Class<?> owner : new Class<?>[]{Settings.class, app.morphe.extension.shared.settings.BaseSettings.class}) {
            try {
                return ((app.morphe.extension.shared.settings.Setting<?>) owner.getField(field).get(null)).key;
            } catch (NoSuchFieldException notHere) {
                // The other class declares it.
            }
        }
        throw new AssertionError("settings-defaults-owners.json names " + field + ", which no settings class declares");
    }

    private static java.io.File repositoryFile(String name) {
        for (String candidate : new String[]{name, "../../" + name, "../../../" + name}) {
            java.io.File file = new java.io.File(candidate);
            if (file.isFile()) return file;
        }
        throw new AssertionError("could not find " + name + " from " + new java.io.File(".").getAbsolutePath());
    }

    @Test public void anUnselectedChoiceFindsItsRowOnceAndOpensTheChoices() throws Exception {
        PineDramaPreferenceFragment search = attachSearch();
        String label = "Opus (.ogg), a smaller file";
        List<String> titles = search(search, label);
        assertEquals("Sound format should be listed once: " + titles, 1, Collections.frequency(titles, "Sound format"));

        Preference result = result(search, "Sound format");
        assertTrue(result.getOnPreferenceClickListener().onPreferenceClick(result));
        settle();
        AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
        assertNotNull("the choices did not open", dialog);
        assertTrue(dialog.isShowing());
        assertEquals("Sound format", Shadows.shadowOf(dialog).getTitle().toString());
        assertEquals("opening the choices changed the setting", app.morphe.extension.pinedrama.download.SoundFormat.ORIGINAL, Settings.DOWNLOAD_SOUND_FORMAT.get());
    }

    @Test public void theChosenValueOpensThePageWithoutTheDialog() throws Exception {
        PineDramaPreferenceFragment search = attachSearch();
        // The row's summary shows the chosen label, so this match is already visible.
        Preference result = result(search, "As PineDrama sent it (M4A or MP3)", "Sound format");
        assertNotNull(result);
        assertTrue(result.getOnPreferenceClickListener().onPreferenceClick(result));
        settle();
        AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
        assertTrue("a match on the chosen value opened the choices", dialog == null || !dialog.isShowing());
    }

    @Test public void exactTitlesStillRankFirst() throws Exception {
        PineDramaPreferenceFragment search = attachSearch();
        assertEquals("Sound format", search(search, "sound format").get(0));
        // Two rows whose titles sit whole inside the title of the switch above them.
        assertEquals("Default playback speed", search(search, "default playback speed").get(0));
        assertEquals("Offline videos limit", search(search, "offline videos limit").get(0));
    }

    @Test @Config(sdk = 28, qualifiers = "de")
    public void aTranslatedAliasFindsTheTranslatedRow() throws Exception {
        PineDramaPreferenceFragment search = attachSearch();
        String photos = L10n.t(owner.get(), "Download original photos").toString();
        assertTrue("Fotos speichern did not find " + photos, search(search, "Fotos speichern").contains(photos));
    }

    /** Morphe lists the patches in English, whatever language HushPine's settings are in. */
    @Test @Config(sdk = 28, qualifiers = "de")
    public void anEnglishNameFindsTheTranslatedRow() throws Exception {
        PineDramaPreferenceFragment search = attachSearch();
        for (String name : new String[]{"Automatic Clear display", "Keep captions in Clear display"}) {
            String shown = L10n.t(owner.get(), name).toString();
            assertNotEquals("the fixture isn't translated", name, shown);
            List<String> found = search(search, name);
            assertTrue(name + " did not find " + shown + ": " + found, found.contains(shown));
            assertEquals("a whole title isn't the first result: " + found, shown, found.get(0));
        }
        // Part of a name, in small letters, the way people type it.
        assertTrue(search(search, "clear display")
                .contains(L10n.t(owner.get(), "Automatic Clear display").toString()));
    }

    /** The English names aren't on the screen, so a row that shows what was typed comes first. */
    @Test @Config(sdk = 28, qualifiers = "de")
    public void aShownTitleComesBeforeRowsFoundByTheirEnglishNames() throws Exception {
        PineDramaPreferenceFragment search = attachSearch();
        String archive = L10n.t(owner.get(), "Hide archive").toString();
        String englishOnly = L10n.t(owner.get(), "Keep the search button").toString();
        List<String> found = search(search, "arch");
        assertEquals("the row about the archive isn't first: " + found, archive, found.get(0));
        assertTrue("arch no longer finds " + englishOnly + " by its English name: " + found,
                found.contains(englishOnly));
        // Its English title sits whole inside the one of the switch above it.
        assertEquals(L10n.t(owner.get(), "Default playback speed").toString(),
                search(search, "default playback speed").get(0));
    }

    /** A tap opens the choices only when nothing else about the row, its English name included, has the query. */
    @Test public void aRowFoundByItsEnglishNameOpensItsPage() {
        SettingsSearchController.SearchResult row = new SettingsSearchController.SearchResult(
                PineDramaPreferenceFragment.Section.BEHAVIOR, "store", "Aussehen", "", "App", "", "Store app, Tablet");
        assertTrue("the choice alone has it", row.foundByChoiceOnly("store app"));
        row.alsoFoundBy("Look like the store app");
        assertFalse("its English name has it too", row.foundByChoiceOnly("store app"));
        assertTrue("only the choices have this one", row.foundByChoiceOnly("tablet"));
    }

    private static void assertFinds(PineDramaPreferenceFragment search, String query, String title) throws Exception {
        List<String> titles = search(search, query);
        assertTrue("\"" + query + "\" did not find " + title + ": " + titles, titles.contains(title));
    }

    private static List<String> search(PineDramaPreferenceFragment fragment, String query) throws Exception {
        Method update = PineDramaPreferenceFragment.class.getDeclaredMethod("updateSearchResults", String.class);
        update.setAccessible(true);
        update.invoke(fragment, query);
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        Field rows = PineDramaPreferenceFragment.class.getDeclaredField("searchRows");
        rows.setAccessible(true);
        List<String> titles = new ArrayList<>();
        for (Object row : (List<?>) rows.get(fragment)) {
            Preference result = (Preference) row;
            if (result.isSelectable()) titles.add(String.valueOf(result.getTitle()));
        }
        return titles;
    }

    private static Preference result(PineDramaPreferenceFragment search, String title) {
        PreferenceScreen screen = search.getPreferenceScreen();
        for (int index = 0; index < screen.getPreferenceCount(); index++) {
            Preference row = screen.getPreference(index);
            if (row.isSelectable() && row.getTitle() != null && title.contentEquals(row.getTitle())) return row;
        }
        return null;
    }

    private static Preference result(PineDramaPreferenceFragment search, String query, String title) throws Exception {
        search(search, query);
        return result(search, title);
    }

    private PineDramaPreferenceFragment attachSearch() {
        owner = Robolectric.buildActivity(Activity.class).setup().visible();
        PineDramaPreferenceFragment fragment = new PineDramaPreferenceFragment();
        Bundle arguments = new Bundle();
        arguments.putBoolean("morphe_settings_search", true);
        fragment.setArguments(arguments);
        owner.get().getFragmentManager().beginTransaction().replace(android.R.id.content, fragment).commit();
        settle();
        return fragment;
    }

    private void settle() {
        if (owner != null) owner.get().getFragmentManager().executePendingTransactions();
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }
}
