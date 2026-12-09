/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-08.
 */
package app.morphe.extension.youtube.patches.general.offline;

import static app.morphe.extension.youtube.patches.general.offline.OfflineSheetViews.all;
import static app.morphe.extension.youtube.patches.general.offline.OfflineSheetViews.layout;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.Dialog;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.LinearLayout;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;

import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.CaptionTrack;
import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.CaptionTrackList;
import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.CaptionTranslationLanguage;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.Settings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34)
public class OfflineSubtitlePickerTest {
    /** Child positions of the options under the Include subtitles row: Languages, Auto-translated, Format. */
    private static final int LANGUAGES = 0;
    private static final int TRANSLATED = 1;

    private Activity activity;

    @Before
    public void setUp() {
        Utils.setContext(RuntimeEnvironment.getApplication());
        activity = Robolectric.buildActivity(Activity.class).create().get();
        Settings.OFFLINE_SHOW_OPTION_ICONS.save(false);
        Settings.OFFLINE_SUBTITLES_INCLUDE.save(true);
        Settings.OFFLINE_SUBTITLES_LANGUAGES.resetToDefault();
    }

    @After
    public void tearDown() {
        Settings.OFFLINE_SUBTITLES_INCLUDE.resetToDefault();
        Settings.OFFLINE_SUBTITLES_LANGUAGES.resetToDefault();
    }

    @Test
    public void languagesListsUploadedTracksAndAutoTranslatedOnlyTheTranslatedSubset() {
        LinearLayout picker = addPicker(catalog());

        List<CheckBox> languages = openList(picker, LANGUAGES);
        assertEquals(List.of("en", "fr", "de"), labels(languages));
        assertEquals(List.of(true, false, false), states(languages)); // English is preselected.

        List<CheckBox> translated = openList(picker, TRANSLATED);
        assertEquals(List.of("ar", "hi", "ja", "ko", "th", "vi"), labels(translated));
        assertEquals(List.of(false, false, false, false, false, false), states(translated));
    }

    @Test
    public void uploadedAndTranslatedTracksShareOneFiveTrackCap() {
        OfflineCaptions.Catalog catalog = catalog();
        LinearLayout picker = addPicker(catalog);
        fillFiveTracks(picker);

        List<CheckBox> translated = openList(picker, TRANSLATED);
        translated.get(2).performClick(); // The sixth track.

        assertFalse("The refused track stays unchecked", translated.get(2).isChecked());
        assertEquals(List.of(".en", ".fr", ".de", "translate:ar", "translate:hi"), new ArrayList<>(catalog.selected));
        assertEquals(String.join(",", catalog.selected), Settings.OFFLINE_SUBTITLES_LANGUAGES.get());
    }

    @Test
    public void uncheckingFreesASlotAndReopenedSheetsShowTheCurrentChecks() {
        OfflineCaptions.Catalog catalog = catalog();
        LinearLayout picker = addPicker(catalog);
        fillFiveTracks(picker);

        List<CheckBox> languages = openList(picker, LANGUAGES);
        assertEquals(List.of(true, true, true), states(languages));
        languages.get(1).performClick(); // Uncheck French.
        assertEquals(4, catalog.selected.size());

        List<CheckBox> translated = openList(picker, TRANSLATED);
        assertEquals(List.of(true, true, false, false, false, false), states(translated));
        translated.get(2).performClick();

        assertTrue(translated.get(2).isChecked());
        assertEquals(List.of(".en", ".de", "translate:ar", "translate:hi", "translate:ja"),
                new ArrayList<>(catalog.selected));
    }

    @Test
    public void backAfterTickingKeepsTheTrackAndItsSavedChoice() {
        OfflineCaptions.Catalog catalog = catalog();
        LinearLayout picker = addPicker(catalog);

        openList(picker, LANGUAGES).get(1).performClick();
        ShadowDialog.getLatestDialog().cancel();

        assertEquals(List.of(".en", ".fr"), new ArrayList<>(catalog.selected));
        assertEquals(".en,.fr", Settings.OFFLINE_SUBTITLES_LANGUAGES.get());
    }

    /** English (preselected), French and German, then the languages that YouTube can translate them to. */
    private static OfflineCaptions.Catalog catalog() {
        CaptionTrackList.Builder list = CaptionTrackList.newBuilder()
                .addCaptionTracks(track("en")).addCaptionTracks(track("fr")).addCaptionTracks(track("de"));
        for (String target : new String[]{"ar", "hi", "ja", "ko", "th", "vi"}) {
            list.addTranslationLanguages(CaptionTranslationLanguage.newBuilder().setLanguageCode(target));
        }
        return new OfflineCaptions.Catalog(OfflineCaptionChoices.from(list.build()));
    }

    private static CaptionTrack track(String language) {
        return CaptionTrack.newBuilder().setLanguageCode(language).setVssId("." + language)
                .setBaseUrl("https://www.youtube.com/api/timedtext?lang=" + language)
                .setIsTranslatable(true).build();
    }

    private LinearLayout addPicker(OfflineCaptions.Catalog catalog) {
        LinearLayout parent = new LinearLayout(activity);
        parent.setOrientation(LinearLayout.VERTICAL);
        OfflineSubtitlePicker.add(activity, parent, catalog, 0xFFFFFFFF);
        return parent;
    }

    /** Taps a row of the options like a user does, and returns the check boxes of the sheet that it opened. */
    private List<CheckBox> openList(LinearLayout picker, int option) {
        ViewGroup options = (ViewGroup) picker.getChildAt(1);
        options.getChildAt(option).performClick();

        Dialog sheet = ShadowDialog.getLatestDialog();
        return all(layout(sheet, 2000), CheckBox.class);
    }

    /** English plus French and German of the languages, then Arabic and Hindi of the translated ones. */
    private void fillFiveTracks(LinearLayout picker) {
        List<CheckBox> languages = openList(picker, LANGUAGES);
        languages.get(1).performClick();
        languages.get(2).performClick();

        List<CheckBox> translated = openList(picker, TRANSLATED);
        translated.get(0).performClick();
        translated.get(1).performClick();
    }

    private static List<String> labels(List<CheckBox> boxes) {
        List<String> labels = new ArrayList<>();
        for (CheckBox box : boxes) labels.add(box.getText().toString());
        return labels;
    }

    private static List<Boolean> states(List<CheckBox> boxes) {
        List<Boolean> states = new ArrayList<>();
        for (CheckBox box : boxes) states.add(box.isChecked());
        return states;
    }
}
