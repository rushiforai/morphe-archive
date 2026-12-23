/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import android.content.Context;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.SettingReadsForTests;
import app.hushtelegram.extension.shared.ui.Dim;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.PatchFamilyForTests;
import app.hushtelegram.extension.telegram.settings.Settings;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

/** The floating Search and Media buttons in a chat (#161). */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class ChatButtonsTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final int WIDTH = 1080;
    private static final int HEIGHT = 1920;
    private static final int FIELD = 150;

    /** Telegram's side, as a chat with dialog [dialog] that records what the buttons ask for. */
    private static final class FakeHost implements ChatButtons.Host {
        Object chat = new Object();
        View screen;
        boolean selecting;
        boolean searching;
        long dialog = -1001234567890L;
        int searches;
        Bundle media;

        @Override public Object chatOf(View enterView) { return chat; }
        @Override public View screenOf(Object open) { return screen; }
        @Override public boolean selectingIn(Object open) { return selecting; }
        @Override public boolean searchingIn(Object open) { return searching; }
        @Override public void searchIn(Object open) { assertSame(chat, open); searches++; }
        @Override public long dialogOf(Object open) { return dialog; }
        @Override public void mediaOf(Object open, Bundle args) { assertSame(chat, open); media = args; }
    }

    private FakeHost fake;
    private FrameLayout screen;
    private View field;
    private View round;

    @Before public void setUp() {
        restore();
        PatchFamilyForTests.installed(PatchFamily.Capability.CHAT_BUTTONS);
        fake = new FakeHost();
        ChatButtons.host = fake;
        Context context = RuntimeEnvironment.getApplication();
        screen = new FrameLayout(context);
        field = new View(context);
        screen.addView(field, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, FIELD, Gravity.BOTTOM));
        // Telegram's scroll-down button, a round view on the right just above the message field.
        round = new View(context);
        FrameLayout.LayoutParams roundParams = new FrameLayout.LayoutParams(Dim.dp(52), Dim.dp(52), Gravity.BOTTOM | Gravity.RIGHT);
        roundParams.bottomMargin = FIELD + Dim.dp(8);
        roundParams.rightMargin = Dim.dp(7);
        screen.addView(round, roundParams);
        lay();
    }

    @After public void restore() {
        ChatButtons.host = ChatButtons.TELEGRAM;
        ChatButtons.forget();
        PauseForTests.resume();
        SettingReadsForTests.mend(Settings.CHAT_SEARCH_BUTTON);
        SettingReadsForTests.mend(Settings.CHAT_MEDIA_BUTTON);
        Settings.CHAT_SEARCH_BUTTON.resetToDefault();
        Settings.CHAT_MEDIA_BUTTON.resetToDefault();
        PatchFamilyForTests.resetCapabilities();
        HookStatus.clear();
    }

    private void lay() {
        screen.measure(View.MeasureSpec.makeMeasureSpec(WIDTH, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(HEIGHT, View.MeasureSpec.EXACTLY));
        screen.layout(0, 0, WIDTH, HEIGHT);
    }

    private ViewGroup column() {
        return (ViewGroup) ChatButtons.columnIn(screen);
    }

    private float bottomOf(View view) {
        return view.getY() + view.getHeight();
    }

    private String report() {
        return String.join("\n", HookStatus.report());
    }

    private ViewGroup shown(boolean search, boolean media) {
        Settings.CHAT_SEARCH_BUTTON.save(search);
        Settings.CHAT_MEDIA_BUTTON.save(media);
        ChatButtons.attached(field);
        lay();
        ChatButtons.placeNow(screen);
        ViewGroup column = column();
        assertNotNull(column);
        return column;
    }

    @Test public void bothSwitchesStartOffAndAddNothing() {
        assertFalse(Settings.CHAT_SEARCH_BUTTON.get());
        assertFalse(Settings.CHAT_MEDIA_BUTTON.get());
        ChatButtons.attached(field);
        assertNull(column());
        assertEquals(2, screen.getChildCount());
    }

    @Test public void searchAloneSitsAboveTelegramsRoundButtonAndOpensTheChatsSearch() {
        ViewGroup column = shown(true, false);
        assertEquals(View.VISIBLE, column.getVisibility());
        assertEquals(View.VISIBLE, column.getChildAt(0).getVisibility());
        assertEquals(View.GONE, column.getChildAt(1).getVisibility());
        assertEquals(round.getY() - Dim.dp(8), bottomOf(column), 1f);
        assertEquals("centered on Telegram's button", round.getX() + round.getWidth() / 2f,
                column.getX() + column.getWidth() / 2f, 1f);
        assertTrue(report(), report().contains("chat buttons shown"));

        column.getChildAt(0).performClick();
        assertEquals(1, fake.searches);
        assertTrue(report(), report().contains("chat search opened"));
    }

    @Test public void theColumnMovesWithTelegramsRoundButtons() {
        ViewGroup column = shown(true, true);
        assertEquals("Search this chat", String.valueOf(column.getChildAt(0).getContentDescription()));
        assertEquals("This chat's media", String.valueOf(column.getChildAt(1).getContentDescription()));
        assertEquals(round.getY() - Dim.dp(8), bottomOf(column), 1f);

        round.setVisibility(View.INVISIBLE);
        ChatButtons.placeNow(screen);
        assertEquals("down to the message field once the button goes", field.getY() - Dim.dp(8), bottomOf(column), 1f);

        round.setVisibility(View.VISIBLE);
        round.setTranslationY(-Dim.dp(60));
        ChatButtons.placeNow(screen);
        assertEquals("and up again as it rises", round.getY() - Dim.dp(8), bottomOf(column), 1f);

        round.setTranslationY(Dim.dp(300));
        ChatButtons.placeNow(screen);
        assertEquals("a button slid away under the field doesn't count", field.getY() - Dim.dp(8), bottomOf(column), 1f);
    }

    /** 13.4 keeps its round buttons in a column of their own, which hid them from ours (#174). */
    @Test public void theColumnStaysAboveTheButtons134KeepsInAColumnOfTheirOwn() {
        screen.removeView(round);
        FrameLayout rounds = new FrameLayout(screen.getContext());
        screen.addView(rounds, 0, new FrameLayout.LayoutParams(Dim.dp(57), Dim.dp(300), Gravity.BOTTOM | Gravity.RIGHT));
        rounds.setTranslationY(-FIELD - Dim.dp(5));
        ViewGroup column = shown(true, true);
        float empty = column.getX();
        assertEquals("nothing in it yet", field.getY() - Dim.dp(8), bottomOf(column), 1f);

        View down = new View(screen.getContext()), mention = new View(screen.getContext());
        for (View each : new View[]{down, mention}) {
            rounds.addView(each, new FrameLayout.LayoutParams(Dim.dp(56), Dim.dp(64), Gravity.BOTTOM | Gravity.LEFT));
        }
        mention.setVisibility(View.GONE);
        lay();
        // It comes up from 80 dp lower while it fades in, and ours keeps out of its way all along.
        float before = Float.MAX_VALUE;
        for (int shown = 1; shown <= 10; shown++) {
            down.setAlpha(shown / 10f);
            down.setTranslationY(Dim.dp(80) * (1 - shown / 10f));
            ChatButtons.placeNow(screen);
            float edge = Math.min(field.getY(), rounds.getY() + down.getY());
            assertEquals("at " + shown, edge - Dim.dp(8), bottomOf(column), 1f);
            assertTrue("never back down at " + shown, bottomOf(column) <= before);
            before = bottomOf(column);
        }
        assertEquals("clear of the arrow", rounds.getY() + down.getTop() - Dim.dp(8), bottomOf(column), 1f);
        assertEquals("centered on the arrow", rounds.getX() + Dim.dp(28), column.getX() + column.getWidth() / 2f, 1f);
        assertEquals("and there from the start, so it only moves up and down", empty, column.getX(), 1f);

        // A second one stacks on the first.
        mention.setVisibility(View.VISIBLE);
        lay();
        mention.setTranslationY(-Dim.dp(54));
        ChatButtons.placeNow(screen);
        assertEquals(rounds.getY() + mention.getY() - Dim.dp(8), bottomOf(column), 1f);

        down.setVisibility(View.GONE);
        mention.setVisibility(View.GONE);
        ChatButtons.placeNow(screen);
        assertEquals("back down once they go", field.getY() - Dim.dp(8), bottomOf(column), 1f);
    }

    @Test public void selectingOrSearchingPutsTheButtonsAway() {
        ViewGroup column = shown(true, true);
        fake.selecting = true;
        ChatButtons.placeNow(screen);
        assertEquals(View.GONE, column.getVisibility());
        fake.selecting = false;
        ChatButtons.placeNow(screen);
        assertEquals(View.VISIBLE, column.getVisibility());
        fake.searching = true;
        ChatButtons.placeNow(screen);
        assertEquals(View.GONE, column.getVisibility());
    }

    @Test public void aPanelThatRaisesTheFieldPutsTheButtonsAway() {
        ViewGroup column = shown(true, true);
        field.getLayoutParams().height = HEIGHT / 2;
        field.requestLayout();
        lay();
        ChatButtons.placeNow(screen);
        assertEquals(View.GONE, column.getVisibility());
    }

    @Test public void aChannelsBarTakesTheFieldsPlace() {
        round.setVisibility(View.GONE);
        field.setVisibility(View.INVISIBLE);
        View mute = new View(screen.getContext());
        screen.addView(mute, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 100, Gravity.BOTTOM));
        ViewGroup column = shown(false, true);
        assertEquals(View.VISIBLE, column.getVisibility());
        assertEquals(mute.getY() - Dim.dp(8), bottomOf(column), 1f);
    }

    @Test public void mediaOpensTheSharedMediaOfTheChatsDialog() {
        ViewGroup column = shown(false, true);
        assertEquals(View.GONE, column.getChildAt(0).getVisibility());
        column.getChildAt(1).performClick();
        assertNotNull(fake.media);
        assertEquals(fake.dialog, fake.media.getLong("dialog_id"));
        assertTrue(report(), report().contains("chat media opened"));

        fake.media = null;
        fake.dialog = 0;
        column.getChildAt(1).performClick();
        assertNull("no dialog, nothing opens", fake.media);
    }

    @Test public void aFieldOutsideAChatGetsNoButtons() {
        fake.chat = null;
        Settings.CHAT_SEARCH_BUTTON.save(true);
        ChatButtons.attached(field);
        assertNull(column());
    }

    @Test public void aBuildWithoutThePatchsPartAddsNothing() {
        PatchFamilyForTests.installed();
        Settings.CHAT_SEARCH_BUTTON.save(true);
        ChatButtons.attached(field);
        assertNull(column());
    }

    @Test public void turningBothOffPutsTheColumnAwayTheNextTimeTheChatComesUp() {
        ViewGroup column = shown(true, true);
        Settings.CHAT_SEARCH_BUTTON.save(false);
        Settings.CHAT_MEDIA_BUTTON.save(false);
        ChatButtons.attached(field);
        ChatButtons.placeNow(screen);
        assertEquals(View.GONE, column.getVisibility());
        assertSame("the same column, never a second one", column, column());
        assertEquals(3, screen.getChildCount());
    }

    @Test public void pausingOrAnUnreadableSwitchAddsNothing() {
        Settings.CHAT_SEARCH_BUTTON.save(true);
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            ChatButtons.attached(field);
            assertNull(reason.name(), column());
            PauseForTests.resume();
        }
        SettingReadsForTests.breakReads(Settings.CHAT_SEARCH_BUTTON);
        ChatButtons.attached(field);
        assertNull(column());
        assertFalse(HookStatus.missing(FamilyNames.MESSAGE_MENU_REPEAT).isEmpty());
    }

    @Test public void nestedBottomIslandContainerShowsButtonsInRegularChatsAndChannels() {
        Context context = RuntimeEnvironment.getApplication();
        FrameLayout root = new FrameLayout(context);
        FrameLayout wrapper = new FrameLayout(context);
        FrameLayout island = new FrameLayout(context);
        View nestedField = new View(context);
        island.addView(nestedField, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, FIELD, Gravity.BOTTOM));
        wrapper.addView(island, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, FIELD, Gravity.BOTTOM));
        root.addView(wrapper, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        View nestedRound = new View(context);
        FrameLayout.LayoutParams roundParams = new FrameLayout.LayoutParams(Dim.dp(52), Dim.dp(52), Gravity.BOTTOM | Gravity.RIGHT);
        roundParams.bottomMargin = FIELD + Dim.dp(8);
        roundParams.rightMargin = Dim.dp(7);
        root.addView(nestedRound, roundParams);

        Runnable layoutRoot = () -> {
            root.measure(View.MeasureSpec.makeMeasureSpec(WIDTH, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(HEIGHT, View.MeasureSpec.EXACTLY));
            root.layout(0, 0, WIDTH, HEIGHT);
        };
        layoutRoot.run();
        // Verify the 13.4.6 layout bug setup: field.getY() is 0 inside the small island container.
        assertEquals(0f, nestedField.getY(), 0.1f);
        assertEquals(FIELD, island.getHeight());

        fake.screen = root;
        Settings.CHAT_SEARCH_BUTTON.save(true);
        Settings.CHAT_MEDIA_BUTTON.save(true);
        ChatButtons.attached(nestedField);
        layoutRoot.run();
        ChatButtons.placeNow(root);

        ViewGroup column = (ViewGroup) ChatButtons.columnIn(root);
        assertNotNull("column should attach to fragmentView, not the bottom island", column);
        assertNull("column must not attach to the small bottom island", ChatButtons.columnIn(island));
        assertEquals(View.VISIBLE, column.getVisibility());
        assertEquals(nestedRound.getY() - Dim.dp(8), bottomOf(column), 1f);

        // Without round buttons, column sits above the nested message field in root coordinates.
        nestedRound.setVisibility(View.GONE);
        ChatButtons.placeNow(root);
        assertEquals(View.VISIBLE, column.getVisibility());
        assertEquals(island.getY() - Dim.dp(8), bottomOf(column), 1f);

        // Raising the island above 60% of the screen hides the buttons (emoji/bot keyboard).
        island.getLayoutParams().height = HEIGHT / 2;
        nestedField.getLayoutParams().height = HEIGHT / 2;
        island.requestLayout();
        nestedField.requestLayout();
        layoutRoot.run();
        ChatButtons.placeNow(root);
        assertEquals(View.GONE, column.getVisibility());

        // Read-only channel: nestedField invisible, Mute bar resting at bottom inside island.
        island.getLayoutParams().height = FIELD;
        nestedField.getLayoutParams().height = FIELD;
        island.requestLayout();
        nestedField.requestLayout();
        nestedField.setVisibility(View.INVISIBLE);
        View mute = new View(context);
        island.addView(mute, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 100, Gravity.BOTTOM));
        layoutRoot.run();
        ChatButtons.placeNow(root);
        assertEquals(View.VISIBLE, column.getVisibility());
        assertEquals(island.getY() + mute.getY() - Dim.dp(8), bottomOf(column), 1f);

        // Turning both switches off hides the column attached to root.
        Settings.CHAT_SEARCH_BUTTON.save(false);
        Settings.CHAT_MEDIA_BUTTON.save(false);
        ChatButtons.attached(nestedField);
        ChatButtons.placeNow(root);
        assertEquals(View.GONE, column.getVisibility());
    }
}
