/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Written by lavin33, 2026-12-04
 */

package app.morphe.extension.shared.settings.search;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.Looper;
import android.preference.Preference;
import android.preference.PreferenceFragment;
import android.preference.PreferenceScreen;
import android.preference.SwitchPreference;
import android.text.Spanned;
import android.text.style.BackgroundColorSpan;
import android.view.KeyEvent;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Switch;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.morphe.extension.shared.settings.preference.UrlLinkPreference;
import app.morphe.extension.shared.utils.Utils;

@SuppressWarnings("deprecation")
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {26, 34})
public class SettingsSearchNavigationTest {
    @Test
    public void exactPageThenDescendantsMoveAheadOfGloballyOrderedMatchesExceptAtRoot() {
        try (var controller = Robolectric.buildActivity(Activity.class).setup()) {
            PreferenceFragment fragment = attachPreferences(controller.get());
            PreferenceScreen page = addPage(fragment, fragment.getPreferenceScreen(), "player");
            PreferenceScreen child = addPage(fragment, page, "captions");
            PreferenceScreen grandchild = addPage(fragment, child, "appearance");
            PreferenceScreen unrelated = addPage(fragment, fragment.getPreferenceScreen(), "player");

            BaseSearchResultItem rootMatch = result(fragment.getPreferenceScreen(), List.of(), "Home label");
            BaseSearchResultItem remoteMatch = result(unrelated, List.of(unrelated), "Other label");
            BaseSearchResultItem childMatch = result(child, List.of(page, child), "Child label");
            BaseSearchResultItem deepMatch = result(grandchild, List.of(page, child, grandchild), "Deep label");
            BaseSearchResultItem firstLocalMatch = result(page, List.of(page), "First label");
            BaseSearchResultItem secondLocalMatch = result(page, List.of(page), "Second label");
            List<BaseSearchResultItem> original =
                    List.of(remoteMatch, deepMatch, firstLocalMatch, childMatch, rootMatch, secondLocalMatch);
            List<BaseSearchResultItem> matches = new ArrayList<>(original);

            SettingsSearchRanking.currentPageFirst(matches, page);
            assertEquals(
                    List.of(firstLocalMatch, secondLocalMatch, deepMatch, childMatch, remoteMatch, rootMatch),
                    matches);

            matches = new ArrayList<>(original);
            SettingsSearchRanking.currentPageFirst(matches, null);
            assertEquals(original, matches);
        }
    }

    @Test
    public void assistantRowsUseLivePagePathsAndKeepOrdinaryMatchesInOrder() {
        try (var controller = Robolectric.buildActivity(Activity.class).setup()) {
            PreferenceFragment fragment = attachPreferences(controller.get());
            PreferenceScreen root = fragment.getPreferenceScreen();
            PreferenceScreen player = addPage(fragment, root, "player");
            PreferenceScreen buttons = addPage(fragment, player, "buttons");
            PreferenceScreen feed = addPage(fragment, root, "feed");

            Preference moved = new Preference(controller.get());
            moved.setTitle("Retain playback rate");
            var assistantHit = new BaseSearchResultItem.PreferenceSearchItem(moved, "Feed", List.of(feed));
            buttons.addPreference(moved);
            var indexedHit = new BaseSearchResultItem.PreferenceSearchItem(moved, "Player > Buttons",
                    List.of(player, buttons));

            BaseSearchResultItem currentPageMatch = result(feed, List.of(feed), "Speed in feed");
            BaseSearchResultItem globalMatch = result(root, List.of(), "Speed controls");
            BaseSearchResultItem removedMatch = result(root, List.of(), "Old speed control");
            List<BaseSearchResultItem> displayed = new ArrayList<>(List.of(currentPageMatch, globalMatch));

            View explanation = new TextView(controller.get());
            AssistantResultRows.prepend(displayed, List.of(indexedHit, globalMatch, currentPageMatch),
                    List.of(SearchAssistant.Row.setting(assistantHit, explanation),
                            SearchAssistant.Row.setting(removedMatch, new TextView(controller.get())),
                            SearchAssistant.Row.setting(globalMatch, new TextView(controller.get()))),
                    Pattern.compile("speed"));

            var header = (BaseSearchResultItem.GroupHeaderItem) displayed.get(0);
            assertEquals(List.of(player, buttons), header.screenPath);
            assertSame(indexedHit, displayed.get(1));
            assertSame(explanation, ((BaseSearchResultItem.ViewItem) displayed.get(2)).view);
            assertEquals(List.of(currentPageMatch, globalMatch), displayed.subList(3, displayed.size()));
        }
    }

    @Test
    public void deepNavigationKeepsOnlySharedDialogAncestors() {
        try (var controller = Robolectric.buildActivity(Activity.class).setup()) {
            PreferenceFragment fragment = attachPreferences(controller.get());
            PreferenceScreen root = fragment.getPreferenceScreen();
            PreferenceScreen player = addPage(fragment, root, "player");
            PreferenceScreen buttons = addPage(fragment, player, "buttons");
            PreferenceScreen speed = addPage(fragment, buttons, "speed");
            PreferenceScreen save = addPage(fragment, buttons, "save");
            PreferenceScreen feed = addPage(fragment, root, "feed");
            PreferenceScreen otherButtons = addPage(fragment, feed, "buttons");
            PreferenceScreen otherSpeed = addPage(fragment, otherButtons, "speed");
            List<PreferenceScreen> current = List.of(player, buttons, speed);

            // Back to an ancestor, sideways at depth three, or to a different branch with the same labels/keys.
            assertEquals(1, SettingsSearchNavigation.commonPageDepth(current, List.of(player)));
            assertEquals(2, SettingsSearchNavigation.commonPageDepth(current, List.of(player, buttons, save)));
            assertEquals(0,
                    SettingsSearchNavigation.commonPageDepth(current, List.of(feed, otherButtons, otherSpeed)));
            assertEquals(0, SettingsSearchNavigation.commonPageDepth(current, List.of()));
        }
    }

    @Test
    public void highlightTargetsExactPreferenceEvenWhenKeysRepeatAndListHasHeader() {
        try (var controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            ListView list = new ListView(activity);
            list.addHeaderView(new View(activity));
            Preference wrong = new Preference(activity);
            wrong.setKey("repeat");
            Preference target = new Preference(activity);
            target.setKey("repeat");
            target.setEnabled(false);
            list.setAdapter(new ArrayAdapter<>(activity, android.R.layout.simple_list_item_1, List.of(wrong, target)));

            assertEquals(2, SettingsSearchNavigation.findPosition(list, target));
        }
    }

    @Test
    public void reducedMotionHighlightWaitsForSettledRowAndNeverMarksItsReplacement() {
        try (var controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            var list = new ListView(activity);
            var target = new Preference(activity);
            target.setTitle("Target");
            var replacement = new Preference(activity);
            replacement.setTitle("Replacement");
            List<Preference> rows = new ArrayList<>(List.of(target));
            list.setAdapter(new ArrayAdapter<>(activity, android.R.layout.simple_list_item_1, rows));
            activity.setContentView(list);
            list.measure(View.MeasureSpec.makeMeasureSpec(480, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY));
            list.layout(0, 0, 480, 400);

            var highlight = new SettingsSearchRowHighlight(list, target, 0, false, 0xFF8BB7FF);
            var canvas = new OutlineCapture();
            assertTrue(highlight.advance(1_000));
            list.getChildAt(0).offsetTopAndBottom(30);
            assertTrue(highlight.advance(1_100));
            assertTrue(highlight.advance(1_200));
            highlight.draw(canvas);
            assertEquals(0, canvas.outlines);

            // Still visible well after the settle interval, even with animator motion disabled.
            assertTrue(highlight.advance(2_200));
            highlight.draw(canvas);
            assertEquals(1, canvas.outlines);
            assertEquals(255, canvas.outlineAlpha);

            // The adapter can return a different preference while the former child is still present.
            rows.set(0, replacement);
            highlight.draw(canvas);
            assertEquals(1, canvas.outlines);

            rows.set(0, target);
            assertFalse(highlight.advance(4_000));
        }
    }

    private static final class OutlineCapture extends Canvas {
        int outlines;
        int outlineAlpha;

        @Override
        public void drawRoundRect(float left, float top, float right, float bottom, float radiusX, float radiusY,
                                  Paint paint) {
            if (paint.getStyle() == Paint.Style.STROKE) {
                outlines++;
                outlineAlpha = paint.getAlpha();
            }
        }
    }

    @Test
    public void stringArrayChoicesCanBeHighlightedOnceWithoutMutatingTheOriginal() {
        try (var controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            Utils.setContext(activity.getApplication());
            ListView list = new ListView(activity);
            activity.setContentView(list);
            Preference chosen = new Preference(activity);
            Preference other = new Preference(activity);
            Pattern query = Pattern.compile("match");

            String[] original = {"match match", "different"};
            SettingsSearchNavigation.offerEntryHighlight(list, chosen, query);
            CharSequence[] decorated = SettingsSearchNavigation.highlightDialogEntries(chosen, original);
            var highlighted = (Spanned) decorated[0];
            assertEquals(2, highlighted.getSpans(0, highlighted.length(), BackgroundColorSpan.class).length);
            assertEquals("match match", original[0]);
            assertSame(original[1], decorated[1]);
            assertSame(original, SettingsSearchNavigation.highlightDialogEntries(chosen, original));

            SettingsSearchNavigation.offerEntryHighlight(list, chosen, Pattern.compile("absent"));
            assertSame(original, SettingsSearchNavigation.highlightDialogEntries(chosen, original));

            SettingsSearchNavigation.offerEntryHighlight(list, chosen, query);
            assertSame(original, SettingsSearchNavigation.highlightDialogEntries(other, original));
            assertSame(original, SettingsSearchNavigation.highlightDialogEntries(chosen, original));

            assertTrue(list.isAttachedToWindow());
            SettingsSearchNavigation.offerEntryHighlight(list, chosen, query);
            activity.setContentView(new View(activity));
            assertSame(original, SettingsSearchNavigation.highlightDialogEntries(chosen, original));
        } finally {
            SettingsSearchNavigation.clearPendingEntryHighlight();
        }
    }

    @Test
    public void inlineSwitchAndSettingTitleCanBeActivatedSeparatelyByKeyboard() {
        try (var controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            Utils.setContext(activity.getApplication());
            PreferenceFragment fragment = attachPreferences(activity);
            PreferenceScreen page = addPage(fragment, fragment.getPreferenceScreen(), "player");
            var preference = new SwitchPreference(activity);
            preference.setTitle("Remember playback speed");
            page.addPreference(preference);
            var item = new BaseSearchResultItem.PreferenceSearchItem(preference, "Player", List.of(page));
            var adapter = new RevealRecordingAdapter(activity);

            var row = new LinearLayout(activity);
            var reveal = new LinearLayout(activity);
            var title = new TextView(activity);
            var summary = new TextView(activity);
            var toggle = new Switch(activity);
            reveal.addView(title);
            reveal.addView(summary);
            row.addView(reveal);
            row.addView(toggle);
            activity.setContentView(row);

            var holder = new BaseSearchResultsAdapter.SwitchViewHolder();
            holder.reveal = reveal;
            holder.titleView = title;
            holder.summaryView = summary;
            holder.switchWidget = toggle;
            adapter.bindSwitchViewHolder(item, holder, row);

            // ViewGroup drops key events until it has been laid out, even when requestFocus succeeds.
            int width = View.MeasureSpec.makeMeasureSpec(720, View.MeasureSpec.EXACTLY);
            int height = View.MeasureSpec.makeMeasureSpec(200, View.MeasureSpec.AT_MOST);
            row.measure(width, height);
            row.layout(0, 0, row.getMeasuredWidth(), row.getMeasuredHeight());

            enter(reveal);
            assertSame(item, adapter.revealed);
            assertFalse(preference.isChecked());
            assertFalse(toggle.isChecked());

            adapter.revealed = null;
            assertEquals("Remember playback speed", toggle.getContentDescription().toString());
            preference.setOnPreferenceChangeListener((ignored, value) -> false);
            enter(toggle);
            assertFalse(preference.isChecked());
            assertFalse(toggle.isChecked());

            preference.setOnPreferenceChangeListener((ignored, value) -> true);
            enter(toggle);
            assertTrue(preference.isChecked());
            assertTrue(toggle.isChecked());
            assertNull(adapter.revealed);
        }
    }

    @Test
    public void tappingLinkResultRevealsItWithoutOpeningTheUrlPreference() {
        try (var controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            Utils.setContext(activity.getApplication());
            PreferenceFragment fragment = attachPreferences(activity);
            PreferenceScreen page = addPage(fragment, fragment.getPreferenceScreen(), "about");
            var preference = new UrlLinkPreference(activity);
            var clicks = new AtomicInteger();
            preference.setTitle("Guidelines");
            preference.setOnPreferenceClickListener(ignored -> {
                clicks.incrementAndGet();
                return true;
            });
            page.addPreference(preference);

            var item = new BaseSearchResultItem.PreferenceSearchItem(preference, "About", List.of(page));
            var holder = new BaseSearchResultsAdapter.RegularViewHolder();
            holder.titleView = new TextView(activity);
            holder.summaryView = new TextView(activity);
            var adapter = new RevealRecordingAdapter(activity);
            var row = new View(activity);
            adapter.bindRegularViewHolder(item, holder, row);

            row.performClick();

            assertSame(item, adapter.revealed);
            assertEquals(0, clicks.get());
        }
    }

    private static void enter(View target) {
        assertTrue(target.requestFocusFromTouch());
        assertTrue(target.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_CENTER)));
        target.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_DPAD_CENTER));
        shadowOf(Looper.getMainLooper()).idle();
    }

    private static final class RevealRecordingAdapter extends BaseSearchResultsAdapter {
        BaseSearchResultItem revealed;

        RevealRecordingAdapter(Activity activity) {
            super(activity, new ArrayList<>(), null, null);
        }

        @Override
        public void navigateAndScrollToPreference(BaseSearchResultItem item) {
            revealed = item;
        }
    }

    private static PreferenceFragment attachPreferences(Activity activity) {
        var fragment = new TestPreferenceFragment();
        activity.getFragmentManager().beginTransaction().add(fragment, "preferences").commitNow();
        fragment.setPreferenceScreen(fragment.getPreferenceManager().createPreferenceScreen(activity));
        return fragment;
    }

    public static final class TestPreferenceFragment extends PreferenceFragment {
    }

    private static PreferenceScreen addPage(PreferenceFragment fragment, PreferenceScreen parent, String key) {
        PreferenceScreen page = fragment.getPreferenceManager().createPreferenceScreen(fragment.getActivity());
        page.setKey(key);
        page.setTitle(key);
        parent.addPreference(page);
        return page;
    }

    private static BaseSearchResultItem result(PreferenceScreen page, List<PreferenceScreen> path, String title) {
        Preference preference = new Preference(page.getContext());
        preference.setTitle(title);
        page.addPreference(preference);
        return new BaseSearchResultItem.PreferenceSearchItem(preference, "", path);
    }
}
