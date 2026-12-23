/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckedTextView;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.telegram.settings.Settings;

/** The Regex and Match case buttons in a chat's search bar and in the chat list's. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class SearchBarTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** Telegram's top bar button for a search inside a chat: a frame with the field and a clear button in it. */
    public static class Item {
        final FrameLayout container;
        final EditText field;
        final List<Integer> keys = new ArrayList<>();
        View beside;

        Item(Activity activity) {
            container = new FrameLayout(activity);
            field = new EditText(activity);
            field.setTextColor(0xFFEEEEEE);
            field.setOnKeyListener((view, code, event) -> {
                keys.add(code);
                return true;
            });
            container.addView(field);
        }

        public EditText getSearchField() {
            return field;
        }

        public FrameLayout getSearchContainer() {
            return container;
        }

        public void setSearchAdditionalButton(View button) {
            beside = button;
        }
    }

    private ActivityController<Activity> host;
    private Activity activity;

    @Before public void setUp() {
        host = Robolectric.buildActivity(Activity.class).setup();
        activity = host.get();
        SearchBar.forget();
        Settings.ADVANCED_SEARCH.save(true);
        HookStatus.clear();
        ShadowToast.reset();
    }

    @After public void tearDown() {
        PauseForTests.resume();
        Settings.ADVANCED_SEARCH.resetToDefault();
        SearchBar.forget();
        HookStatus.clear();
        host.pause().stop().destroy();
    }

    private static CheckedTextView regex(LinearLayout buttons) {
        return (CheckedTextView) buttons.getChildAt(0);
    }

    private static CheckedTextView cased(LinearLayout buttons) {
        return (CheckedTextView) buttons.getChildAt(1);
    }

    private static void wait(int milliseconds) {
        ShadowLooper.idleMainLooper(milliseconds, TimeUnit.MILLISECONDS);
    }

    private Item chat() {
        Item item = new Item(activity);
        activity.setContentView(item.container);
        AdvancedSearch.inChat(item);
        return item;
    }

    @Test public void aChatsBarGetsBothButtonsBesideItsText() {
        Item item = chat();
        LinearLayout buttons = (LinearLayout) item.container.getChildAt(1);
        assertSame("Telegram keeps room for them", buttons, item.beside);
        assertEquals("Regex", regex(buttons).getContentDescription().toString());
        assertEquals("Match case", cased(buttons).getContentDescription().toString());
        FrameLayout.LayoutParams place = (FrameLayout.LayoutParams) buttons.getLayoutParams();
        assertTrue("Telegram's clear button stays clear of them", place.rightMargin > 0);
        assertTrue(HookStatus.report().toString(), HookStatus.report().toString().contains(SearchBar.SHOWN + " 1"));

        item.field.setText("Cat\\d");
        SearchBar.Typed plain = SearchBar.typed("Cat\\d");
        assertFalse(plain.regex || plain.cased);
        regex(buttons).performClick();
        assertTrue(regex(buttons).isChecked());
        assertFalse(cased(buttons).isChecked());
        assertTrue(SearchBar.typed("Cat\\d").regex);
        assertEquals("the search runs again with the button as it is now", KeyEvent.KEYCODE_ENTER, (int) item.keys.get(0));
        cased(buttons).performClick();
        assertTrue(SearchBar.typed("Cat\\d").cased);
        regex(buttons).performClick();
        assertFalse(SearchBar.typed("Cat\\d").regex);
    }

    @Test public void anEmptyBarSearchesForNothingWhenAButtonIsTapped() {
        Item item = chat();
        regex((LinearLayout) item.container.getChildAt(1)).performClick();
        assertTrue(item.keys.isEmpty());
    }

    @Test public void theNextPageOfASearchKeepsTheButtonsItStartedWith() {
        Item item = chat();
        item.field.setText("ca.");
        regex((LinearLayout) item.container.getChildAt(1)).performClick();
        assertTrue(SearchBar.typed("ca.").regex);
        item.field.setText("ca.t");
        assertTrue("the bar has gone on", SearchBar.typed("ca.").regex);
        assertFalse("and nobody typed this", SearchBar.typed("other").regex);
    }

    @Test public void aBadPatternTurnsTheButtonRedAndIsSaidOnceItsLeftAlone() {
        Item item = chat();
        LinearLayout buttons = (LinearLayout) item.container.getChildAt(1);
        item.field.setText("(cat");
        assertEquals("only a pattern can be bad", 0xEEEEEE, regex(buttons).getCurrentTextColor() & 0xFFFFFF);
        regex(buttons).performClick();
        assertEquals(SearchBar.BAD_COLOR, regex(buttons).getCurrentTextColor());
        assertEquals("Regex. That pattern can't be read. Check its brackets.", regex(buttons).getContentDescription().toString());
        SearchQuery bad = SearchQuery.parse("(cat", true, false);
        SearchBar.refused(bad);
        SearchBar.refused(bad);
        assertNull("still being typed", ShadowToast.getLatestToast());
        wait(1000);
        assertEquals("That pattern can't be read. Check its brackets.", ShadowToast.getTextOfLatestToast());
        assertEquals("once", 1, ShadowToast.shownToastCount());

        item.field.setText("(cat)");
        assertEquals(0xFFEEEEEE, regex(buttons).getCurrentTextColor());
        SearchBar.refused(bad);
        wait(1000);
        assertEquals("the bar holds a good one by now", 1, ShadowToast.shownToastCount());

        item.field.setText("(a+)+$");
        assertEquals("Regex. That pattern is too slow to use. Try a simpler one.", regex(buttons).getContentDescription().toString());
    }

    @Test public void offAChatsBarIsTelegramsOwn() {
        Settings.ADVANCED_SEARCH.save(false);
        Item item = chat();
        assertEquals(1, item.container.getChildCount());
        assertNull(item.beside);
    }

    @Test public void aBarWithoutAFieldIsLeftAloneAndCounted() {
        AdvancedSearch.inChat(new Object() {
            @Override public String toString() {
                return "a button of another kind";
            }
        });
        assertTrue(HookStatus.report().toString(), HookStatus.report().toString().contains("search buttons in a chat"));
    }

    /** The chat list: its top bar, and beside it a frame with the search field and a row of icons. */
    private final class ChatList {
        final FrameLayout root = new FrameLayout(activity);
        final FrameLayout bar = new FrameLayout(activity);
        final EditText field = new EditText(activity);
        final LinearLayout icons = new LinearLayout(activity);
        final List<String> searched = new ArrayList<>();

        ChatList() {
            FrameLayout around = new FrameLayout(activity);
            FrameLayout search = new FrameLayout(activity);
            search.addView(field);
            icons.addView(new View(activity));
            search.addView(icons);
            around.addView(search);
            root.addView(bar);
            root.addView(around);
            // Something else that takes the focus first.
            View first = new View(activity);
            first.setFocusableInTouchMode(true);
            root.addView(first, 0, new ViewGroup.LayoutParams(10, 10));
            activity.setContentView(root);
            first.requestFocus();
        }

        LinearLayout buttons() {
            return icons.getChildCount() == 1 ? null : (LinearLayout) icons.getChildAt(0);
        }
    }

    @Test public void theChatListsButtonsShowWhileItsSearched() {
        ChatList list = new ChatList();
        AdvancedSearch.onChatList(list.bar);
        wait(2000);
        assertEquals("one pair, however often it's looked for", 2, list.icons.getChildCount());
        assertEquals("nothing is searched for", View.GONE, list.buttons().getVisibility());
        list.field.requestFocus();
        assertEquals(View.VISIBLE, list.buttons().getVisibility());
        list.field.setText("From:Me Ca.");
        regex(list.buttons()).performClick();
        assertEquals("the text is searched again, unchanged", "From:Me Ca.", list.field.getText().toString());
        SearchBar.Typed lowered = SearchBar.typed("from:me ca.");
        assertEquals("the letters as they were typed", "From:Me Ca.", lowered.text);
        assertTrue(lowered.regex);
    }

    @Test public void offTheChatListShowsNoButtons() {
        Settings.ADVANCED_SEARCH.save(false);
        ChatList list = new ChatList();
        AdvancedSearch.onChatList(list.bar);
        wait(2000);
        list.field.requestFocus();
        list.field.setText("cat");
        assertEquals(View.GONE, list.buttons().getVisibility());
        Settings.ADVANCED_SEARCH.save(true);
        list.field.setText("cats");
        assertEquals("switched on, they're there without a restart", View.VISIBLE, list.buttons().getVisibility());
    }

    @Test public void aChatListWithoutASearchFieldIsCountedOnce() {
        FrameLayout root = new FrameLayout(activity);
        View bar = new View(activity);
        root.addView(bar);
        activity.setContentView(root);
        AdvancedSearch.onChatList(bar);
        wait(2000);
        assertEquals(1, root.getChildCount());
        assertTrue(HookStatus.report().toString(), HookStatus.report().toString().contains(SearchBar.NO_PLACE + " 1"));
    }
}
