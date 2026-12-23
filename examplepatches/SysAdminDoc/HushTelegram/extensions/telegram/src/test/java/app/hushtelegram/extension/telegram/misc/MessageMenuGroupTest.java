/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.SettingReadsForTests;
import app.hushtelegram.extension.telegram.settings.Settings;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

/** HushTelegram's message menu items on a second page behind one More row (#171). */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class MessageMenuGroupTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final int REPLY = 8;
    private static final int FORWARD = 2;
    private static final int COPY = 3;
    private static final int DELETE = 1;

    /** A row that keeps what Telegram's would show. */
    private static final class Row extends TextView {
        final boolean first;
        final boolean last;
        int icon;
        int dp = 48;
        boolean arrow;

        Row(Context context, boolean first, boolean last) {
            super(context);
            this.first = first;
            this.last = last;
        }

        @Override protected void onMeasure(int width, int height) {
            super.onMeasure(width, MeasureSpec.makeMeasureSpec(dp, MeasureSpec.EXACTLY));
        }
    }

    /** Telegram's popup, whose pages only exist when it was made with the flag for them. */
    private static final class Popup {
        final List<View> pages = new ArrayList<>(Arrays.asList((View) null));
        int open;
    }

    private static final class FakeHost implements MessageMenuGroup.Host {
        final List<Integer> chosen = new ArrayList<>();
        boolean ready = true;
        boolean broken;

        @Override public View row(Object chat, Context context, boolean first, boolean last) { return new Row(context, first, last); }
        @Override public void label(View row, int icon, CharSequence text) {
            ((Row) row).icon = icon;
            ((Row) row).setText(text);
        }
        @Override public void height(View row, int dp) { ((Row) row).dp = dp; }
        @Override public void arrow(View row) { ((Row) row).arrow = true; }
        @Override public View gap(Object chat, Context context) { return new View(context); }
        @Override public int add(Object popup, View page) {
            if (broken) throw new IllegalStateException("no pages");
            ((Popup) popup).pages.add(page);
            return ((Popup) popup).pages.size() - 1;
        }
        @Override public void open(Object popup, int page) { ((Popup) popup).open = page; }
        @Override public void close(Object popup) { ((Popup) popup).open = 0; }
        @Override public boolean ready(Object chat) { return ready; }
        @Override public void choose(Object chat, int option) { chosen.add(option); }
    }

    private final Object chat = new Object();
    private FakeHost fake;
    private ArrayList<Object> icons;
    private ArrayList<Object> items;
    private ArrayList<Object> options;

    @Before public void setUp() {
        restore();
        fake = new FakeHost();
        MessageMenuGroup.host = fake;
    }

    @After public void restore() {
        MessageMenuGroup.host = MessageMenuGroup.TELEGRAM;
        MessageMenuGroup.held = null;
        PauseForTests.resume();
        SettingReadsForTests.mend(Settings.MESSAGE_MENU_GROUP);
        Settings.MESSAGE_MENU_GROUP.resetToDefault();
        HookStatus.clear();
    }

    private void menu(int... numbers) {
        icons = new ArrayList<>();
        items = new ArrayList<>();
        options = new ArrayList<>();
        for (int number : numbers) {
            icons.add(number + 1000);
            items.add("item " + number);
            options.add(number);
        }
    }

    private void grouped() {
        MessageMenuGroup.group(icons, items, options);
    }

    /** Telegram's loop: a row and a click for each entry, then the hook. */
    private List<Row> rows(Popup popup, List<Integer> plain) {
        Context context = RuntimeEnvironment.getApplication();
        List<Row> rows = new ArrayList<>();
        for (int i = 0; i < options.size(); i++) {
            int option = (Integer) options.get(i);
            Row row = new Row(context, i == 0, i == options.size() - 1);
            row.setOnClickListener(view -> plain.add(option));
            rows.add(row);
            MessageMenuGroup.row(chat, popup, row, options, i);
        }
        return rows;
    }

    private static List<Row> held(View page) {
        ScrollView scroll = (ScrollView) ((ViewGroup) page).getChildAt(2);
        ViewGroup column = (ViewGroup) scroll.getChildAt(0);
        List<Row> rows = new ArrayList<>();
        for (int i = 0; i < column.getChildCount(); i++) rows.add((Row) column.getChildAt(i));
        return rows;
    }

    @Test public void offByDefaultAndTheMenuStaysAsItIs() {
        assertFalse(Settings.MESSAGE_MENU_GROUP.get());
        menu(REPLY, FORWARD, MessageMenu.REPEAT, MessageMenu.DETAILS);
        grouped();
        assertEquals(Arrays.asList(REPLY, FORWARD, MessageMenu.REPEAT, MessageMenu.DETAILS), options);
        assertEquals(0, MessageMenuGroup.flags(0));
    }

    @Test public void ourRowsLeaveForOneMoreRowWhereTheFirstOfThemWas() {
        Settings.MESSAGE_MENU_GROUP.save(true);
        menu(REPLY, FORWARD, MessageMenu.QUICK_FORWARD, MessageMenu.REPEAT, COPY, OutsideTranslate.MENU_OPTION, DELETE, MessageMenuTools.PLAIN, MessageMenu.DETAILS);
        grouped();
        assertEquals("Telegram's rows keep their order", Arrays.asList(REPLY, FORWARD, MessageMenuGroup.MORE, COPY, DELETE), options);
        assertEquals(Arrays.asList("item 8", "item 2", "More", "item 3", "item 1"), items);
        assertEquals("the lists stay in step", Arrays.asList(1008, 1002, MessageMenuGroup.moreIcon(), 1003, 1001), icons);
        assertEquals("ours keep their order", Arrays.asList(MessageMenu.QUICK_FORWARD, MessageMenu.REPEAT, OutsideTranslate.MENU_OPTION, MessageMenuTools.PLAIN,
                MessageMenu.DETAILS), MessageMenuGroup.held.options);
        assertEquals(5, MessageMenuGroup.held.items.size());
        assertEquals(5, MessageMenuGroup.held.icons.size());
        assertEquals("the popup gets its pages", 1, MessageMenuGroup.flags(0));
        assertEquals("beside the flags it had", 5, MessageMenuGroup.flags(4));
    }

    @Test public void oneRowOfOursOrNoneStaysAPlainRow() {
        Settings.MESSAGE_MENU_GROUP.save(true);
        menu(REPLY, FORWARD, MessageMenu.REPEAT, DELETE);
        grouped();
        assertEquals(Arrays.asList(REPLY, FORWARD, MessageMenu.REPEAT, DELETE), options);
        assertNull(MessageMenuGroup.held);
        assertEquals(0, MessageMenuGroup.flags(0));
        menu(REPLY, DELETE);
        grouped();
        assertEquals(Arrays.asList(REPLY, DELETE), options);
        assertEquals(0, MessageMenuGroup.flags(0));
    }

    @Test public void listsOutOfStepAreLeftAlone() {
        Settings.MESSAGE_MENU_GROUP.save(true);
        menu(REPLY, MessageMenu.REPEAT, MessageMenu.DETAILS);
        icons.remove(0);
        grouped();
        assertEquals(Arrays.asList(REPLY, MessageMenu.REPEAT, MessageMenu.DETAILS), options);
        assertNull(MessageMenuGroup.held);
        MessageMenuGroup.group(null, null, null);
        assertNull(MessageMenuGroup.held);
    }

    @Test public void aMenuTelegramFillsAgainGetsNoPages() {
        Settings.MESSAGE_MENU_GROUP.save(true);
        menu(REPLY, MessageMenu.REPEAT, MessageMenu.DETAILS);
        grouped();
        options.clear();
        options.add(REPLY);
        assertEquals("the More row is gone with the rest", 0, MessageMenuGroup.flags(0));
    }

    @Test public void theNextMenuForgetsWhatTheLastOneHeld() {
        Settings.MESSAGE_MENU_GROUP.save(true);
        menu(REPLY, MessageMenu.REPEAT, MessageMenu.DETAILS);
        grouped();
        assertNotNull(MessageMenuGroup.held);
        menu(REPLY, DELETE);
        grouped();
        assertNull(MessageMenuGroup.held);
    }

    @Test public void moreOpensThePageAndItsRowsReachTheChat() {
        Settings.MESSAGE_MENU_GROUP.save(true);
        menu(REPLY, MessageMenu.REPEAT, MessageMenu.DETAILS, DELETE);
        grouped();
        Popup popup = new Popup();
        List<Integer> plain = new ArrayList<>();
        List<Row> rows = rows(popup, plain);
        assertEquals("one page", 2, popup.pages.size());
        assertNull("nothing waits for the next menu", MessageMenuGroup.held);

        rows.get(0).performClick();
        rows.get(2).performClick();
        assertEquals("Telegram's rows keep Telegram's click", Arrays.asList(REPLY, DELETE), plain);
        Row more = rows.get(1);
        assertTrue(more.arrow);
        assertFalse(rows.get(0).arrow);
        more.performClick();
        assertEquals("More opens the page instead of choosing", 1, popup.open);
        assertEquals(2, plain.size());

        ViewGroup page = (ViewGroup) popup.pages.get(1);
        Row back = (Row) page.getChildAt(0);
        assertEquals("Back", back.getText().toString());
        assertTrue(back.first);
        assertFalse(back.last);
        assertEquals(44, back.dp);
        List<Row> held = held(page);
        assertEquals(2, held.size());
        assertEquals("item " + MessageMenu.REPEAT, held.get(0).getText().toString());
        assertEquals(MessageMenu.REPEAT + 1000, held.get(0).icon);
        assertFalse(held.get(0).last);
        assertTrue("the popup's bottom corners", held.get(1).last);
        held.get(1).performClick();
        held.get(0).performClick();
        assertEquals(Arrays.asList(MessageMenu.DETAILS, MessageMenu.REPEAT), fake.chosen);
        back.performClick();
        assertEquals(0, popup.open);
    }

    @Test public void aRowTappedAfterTheMenuLetGoOfItsMessageDoesNothing() {
        Settings.MESSAGE_MENU_GROUP.save(true);
        menu(MessageMenu.REPEAT, MessageMenu.DETAILS);
        grouped();
        Popup popup = new Popup();
        rows(popup, new ArrayList<>());
        fake.ready = false;
        held(popup.pages.get(1)).get(0).performClick();
        assertEquals(new ArrayList<>(), fake.chosen);
    }

    /** Twenty rows on a short screen: Back stays in sight and the rest scroll. */
    @Test public void aLongPageScrollsUnderBack() {
        Settings.MESSAGE_MENU_GROUP.save(true);
        int[] many = new int[20];
        for (int i = 0; i < many.length; i++) many[i] = 0x48544d01 + i;
        menu(many);
        grouped();
        Popup popup = new Popup();
        rows(popup, new ArrayList<>());
        View page = popup.pages.get(1);
        FrameLayout screen = new FrameLayout(RuntimeEnvironment.getApplication());
        screen.addView(page, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        screen.measure(View.MeasureSpec.makeMeasureSpec(600, View.MeasureSpec.AT_MOST), View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.AT_MOST));
        screen.layout(0, 0, screen.getMeasuredWidth(), screen.getMeasuredHeight());
        assertEquals("no taller than the screen", 400, page.getHeight());
        View scroll = ((ViewGroup) page).getChildAt(2);
        assertEquals("the rows end where the page does", 400, scroll.getBottom());
        assertTrue("and scroll", scroll.canScrollVertically(1));
        assertEquals(44, ((ViewGroup) page).getChildAt(0).getHeight());

        FrameLayout tall = new FrameLayout(RuntimeEnvironment.getApplication());
        screen.removeView(page);
        tall.addView(page, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        tall.measure(View.MeasureSpec.makeMeasureSpec(600, View.MeasureSpec.AT_MOST), View.MeasureSpec.makeMeasureSpec(5000, View.MeasureSpec.AT_MOST));
        tall.layout(0, 0, tall.getMeasuredWidth(), tall.getMeasuredHeight());
        assertFalse("a tall screen shows them all", scroll.canScrollVertically(1));
        assertEquals("and takes no more room than they need", 20 * 48, scroll.getHeight());
    }

    @Test public void aPopupWithoutPagesKeepsTheMenuUsable() {
        Settings.MESSAGE_MENU_GROUP.save(true);
        menu(REPLY, MessageMenu.REPEAT, MessageMenu.DETAILS);
        grouped();
        fake.broken = true;
        Popup popup = new Popup();
        List<Integer> plain = new ArrayList<>();
        List<Row> rows = rows(popup, plain);
        rows.get(0).performClick();
        rows.get(1).performClick();
        assertEquals("More says it couldn't rather than closing the menu", Arrays.asList(REPLY), plain);
        assertTrue(String.join("\n", HookStatus.report()).contains("grouped menu page"));
    }

    @Test public void pausedOrUnreadableMeansTelegramsMenu() {
        Settings.MESSAGE_MENU_GROUP.save(true);
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        menu(REPLY, MessageMenu.REPEAT, MessageMenu.DETAILS);
        grouped();
        assertEquals(3, options.size());
        PauseForTests.resume();
        SettingReadsForTests.breakReads(Settings.MESSAGE_MENU_GROUP);
        grouped();
        assertEquals(3, options.size());
        assertNull(MessageMenuGroup.held);
    }
}
