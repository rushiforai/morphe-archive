/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.instagram.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.graphics.Color;
import android.preference.Preference;
import android.text.Spanned;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.morphe.extension.instagram.constants.Constants;
import app.morphe.extension.instagram.settings.preference.widgets.InstagramPreferenceStyle;
import app.morphe.extension.instagram.settings.preference.widgets.SearchResultPreference;
import app.morphe.extension.shared.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, manifest = Config.NONE)
public class AccountRiskWarningsTest {
    private Context context;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        Utils.setContext(context);
    }

    @Test
    public void marksServerVisibleFeaturesAndExcludesLocalUiSettings() {
        assertTrue(AccountRiskWarnings.isRiskyKey(Settings.TURN_ON_ALL_GHOST_MODES.key));
        assertTrue(AccountRiskWarnings.isRiskyKey(Settings.VIEW_STORIES_ANONYMOUSLY.key));
        assertTrue(AccountRiskWarnings.isRiskyKey(Settings.PAUSE_REELS_WATCH_HISTORY.key));
        assertTrue(AccountRiskWarnings.isRiskyKey(Settings.VIEW_LIVE_ANONYMOUSLY.key));
        assertTrue(AccountRiskWarnings.isRiskyKey(Settings.DISABLE_TYPING_STATUS.key));
        assertTrue(AccountRiskWarnings.isRiskyKey(Settings.DISABLE_SCREENSHOT_DETECTION.key));
        assertTrue(AccountRiskWarnings.isRiskyKey(Settings.VIEW_DM_ANONYMOUSLY.key));
        assertTrue(AccountRiskWarnings.isRiskyKey(Settings.MARK_AS_READ_AFTER_REPLY.key));

        assertTrue(AccountRiskWarnings.isRiskyKey(Settings.UNLIMITED_REPLAYS.key));
        assertTrue(AccountRiskWarnings.isRiskyKey(Settings.ENABLE_NOTES_CUSTOM_TEXT_COLOR.key));
        assertTrue(AccountRiskWarnings.isRiskyKey(Settings.INSTANTS_ALLOW_LONG_VIDEOS.key));
        assertTrue(AccountRiskWarnings.isRiskyKey(Settings.IMPROVE_IMAGE_VIEWING.key));
        assertTrue(AccountRiskWarnings.isRiskyKey(Settings.FIND_REEL_ORIGIN.key));
        assertTrue(AccountRiskWarnings.isRiskyKey(Settings.DEVELOPER_OPTIONS.key));
        assertTrue(AccountRiskWarnings.isRiskyKey(Settings.DIRECTLY_OPEN_METACONFIG.key));
        assertTrue(AccountRiskWarnings.isRiskyKey(Settings.LOCAL_PLUS.key));
        assertTrue(AccountRiskWarnings.isRiskyKey(Constants.PIKO_FRAGMENT_REC_FLAGS));

        assertFalse(AccountRiskWarnings.isRiskyKey(null));
        assertFalse(AccountRiskWarnings.isRiskyKey(Settings.DISABLE_ADS.key));
        assertFalse(AccountRiskWarnings.isRiskyKey(Settings.ENABLE_DOWNLOAD.key));
        assertFalse(AccountRiskWarnings.isRiskyKey(Settings.MATERIAL_YOU_THEME.key));
        assertFalse(AccountRiskWarnings.isRiskyKey(Settings.GLASS_NAVIGATION_BAR.key));
        assertFalse(AccountRiskWarnings.isRiskyKey(Settings.OPEN_LINKS_EXTERNALLY.key));
        assertFalse(AccountRiskWarnings.isRiskyKey(Settings.FOLLOW_BACK_INDICATOR.key));
        assertFalse(AccountRiskWarnings.isRiskyKey(Settings.SAVE_DELETED_MESSAGES.key));
    }

    @Test
    public void formatSummaryAppendsSingleRedWarningAtBottomWithoutDuplicating() {
        String plain = "Original setting description";
        assertSame(plain, AccountRiskWarnings.formatSummary(plain, false, AccountRiskWarnings.LIGHT_WARNING_COLOR));

        CharSequence withDescription = AccountRiskWarnings.formatSummary(
                plain, true, AccountRiskWarnings.DARK_WARNING_COLOR);
        assertEquals(plain + "\n" + AccountRiskWarnings.warningText(), withDescription.toString());
        assertTrue(withDescription instanceof Spanned);
        Spanned spanned = (Spanned) withDescription;
        AccountRiskWarnings.WarningSpan[] spans =
                spanned.getSpans(0, spanned.length(), AccountRiskWarnings.WarningSpan.class);
        assertEquals(1, spans.length);
        assertEquals(AccountRiskWarnings.DARK_WARNING_COLOR, spans[0].getForegroundColor());
        assertEquals(plain.length() + 1, spanned.getSpanStart(spans[0]));
        assertEquals(spanned.length(), spanned.getSpanEnd(spans[0]));

        // Re-formatting an already formatted summary must keep one warning line.
        CharSequence formattedTwice = AccountRiskWarnings.formatSummary(
                withDescription, true, AccountRiskWarnings.LIGHT_WARNING_COLOR);
        assertEquals(plain + "\n" + AccountRiskWarnings.warningText(), formattedTwice.toString());

        // Empty description (e.g. Ghost Mode switches) renders the red line without a leading blank line.
        CharSequence emptyDescription = AccountRiskWarnings.formatSummary(
                "", true, AccountRiskWarnings.LIGHT_WARNING_COLOR);
        assertEquals(AccountRiskWarnings.warningText(), emptyDescription.toString());
    }

    @Test
    public void warningColorAdaptsToThemeAndEnabledState() {
        assertEquals(AccountRiskWarnings.LIGHT_WARNING_COLOR, AccountRiskWarnings.warningColor(false, true));
        assertEquals(AccountRiskWarnings.DARK_WARNING_COLOR, AccountRiskWarnings.warningColor(true, true));

        int disabledDark = AccountRiskWarnings.warningColor(true, false);
        assertTrue(Color.alpha(disabledDark) < Color.alpha(AccountRiskWarnings.DARK_WARNING_COLOR));
        assertEquals(AccountRiskWarnings.DARK_WARNING_COLOR & 0x00FFFFFF, disabledDark & 0x00FFFFFF);
    }

    @Test
    public void bindTextShowsAndClearsRiskBadgeAcrossViewRecycling() {
        View row = InstagramPreferenceStyle.createPreferenceView(context, InstagramPreferenceStyle.TRAILING_CHEVRON);
        ImageView riskIcon = row.findViewWithTag(InstagramPreferenceStyle.TAG_RISK_ICON);
        TextView summaryView = row.findViewWithTag(InstagramPreferenceStyle.TAG_SUMMARY);
        assertNotNull(riskIcon);
        assertNotNull(summaryView);

        Preference riskyPref = new Preference(context);
        riskyPref.setKey(Settings.VIEW_STORIES_ANONYMOUSLY.key);
        riskyPref.setTitle("View stories anonymously");
        riskyPref.setSummary("");
        InstagramPreferenceStyle.bindText(riskyPref, row);

        assertEquals(View.VISIBLE, riskIcon.getVisibility());
        assertTrue(riskIcon.getDrawable() instanceof AccountRiskWarnings.WarningBadgeDrawable);
        assertEquals(View.VISIBLE, summaryView.getVisibility());
        assertEquals(AccountRiskWarnings.warningText(), summaryView.getText().toString());

        // Recycled view bound to a safe preference must hide the badge and restore plain summary.
        Preference safePref = new Preference(context);
        safePref.setKey(Settings.DISABLE_ADS.key);
        safePref.setTitle("Hide ads");
        safePref.setSummary("Removes sponsored items");
        InstagramPreferenceStyle.bindText(safePref, row);

        assertEquals(View.GONE, riskIcon.getVisibility());
        assertNull(riskIcon.getDrawable());
        assertEquals("Removes sponsored items", summaryView.getText().toString());
    }

    @Test
    public void searchResultPreferenceShowsRiskBadgeAndUnclippedWarningWithoutSettingKey() {
        SettingsSearchIndex.Result riskyResult = createSearchResult(
                "Allow long Instants",
                "Upload videos longer than 6.5 seconds",
                "Instants",
                Constants.PIKO_FRAGMENT_INSTANTS,
                Settings.INSTANTS_ALLOW_LONG_VIDEOS.key
        );
        SearchResultPreference pref = new SearchResultPreference(context, riskyResult);
        assertNull(pref.getKey());
        assertTrue(AccountRiskWarnings.isRisky(pref));

        View searchView = InstagramPreferenceStyle.createSearchResultView(context);
        InstagramPreferenceStyle.bindSearchResult(pref, searchView, "Instants", null);
        ImageView riskIcon = searchView.findViewWithTag(InstagramPreferenceStyle.TAG_RISK_ICON);
        TextView summaryView = searchView.findViewWithTag(InstagramPreferenceStyle.TAG_SUMMARY);
        assertEquals(View.VISIBLE, riskIcon.getVisibility());
        assertEquals(4, summaryView.getMaxLines());
        assertTrue(summaryView.getText().toString().endsWith("\n" + AccountRiskWarnings.warningText()));
    }

    private static SettingsSearchIndex.Result createSearchResult(
            String title,
            String summary,
            String parentTitle,
            String fragmentName,
            String preferenceKey
    ) {
        try {
            var constructor = SettingsSearchIndex.Result.class.getDeclaredConstructor(
                    String.class, String.class, String.class, String.class, String.class, String.class);
            constructor.setAccessible(true);
            return constructor.newInstance(title, summary, parentTitle, fragmentName, preferenceKey, null);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }
}
