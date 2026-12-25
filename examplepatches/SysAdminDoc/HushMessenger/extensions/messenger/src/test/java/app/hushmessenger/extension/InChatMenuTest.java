package app.hushmessenger.extension;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.os.Build;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.LooperMode;
import static org.junit.Assert.*;
import static org.junit.Assume.assumeTrue;
import static org.robolectric.Shadows.shadowOf;

/**
 * The menu a long press on a message opens inside the chat on 587 (#162, #176). Laid out the way the S22 showed it:
 * the menu covers the chat's own frame, the emoji row sits just over the pressed message, and Reply, Copy, Delete and
 * More are a bar across the bottom. Messenger hands the menu over while Litho still has it empty.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36}, qualifiers = "w360dp-h800dp-mdpi")
@LooperMode(LooperMode.Mode.PAUSED)
public class InChatMenuTest {
    private static final String[] LABELS = {"Reply", "Copy", "Delete", "More"};
    /** How far under its place the emoji row waits before sliding in. */
    private static final float PARKED = 56f;
    private final BiConsumer<View, Float> effect = MenuBlur.screenEffect;
    /** Every blur radius put on each view, 0 for a cleared one. */
    private final Map<View, List<Float>> effects = new HashMap<>();
    private Activity activity;
    private FrameLayout chat, menu, panel;
    private LinearLayout column, actions;
    private View message;

    @Before public void chat() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        Settings.activeAt.clear();
        CrashGuard.resetForTests();
        Settings.hookErrors.clear();
        MenuBlur.resetForTests();
        FloatingMenu.resetForTests();
        ChatDialogs.blur = context -> false;
        MenuBlur.screenEffect = (view, radius) -> effects.computeIfAbsent(view, v -> new ArrayList<>()).add(radius);
        activity = Robolectric.buildActivity(Activity.class).setup().get();

        chat = new FrameLayout(activity);
        column = new LinearLayout(activity);
        column.setOrientation(LinearLayout.VERTICAL);
        column.addView(new View(activity), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 200));
        // 587's bubbles take their long press through Litho, so they only say they take a tap.
        message = new View(activity);
        message.setClickable(true);
        column.addView(message, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 60));
        View older = new View(activity);
        older.setClickable(true);
        LinearLayout.LayoutParams gap = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 60);
        gap.topMargin = 120;
        column.addView(older, gap);
        chat.addView(column, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        activity.setContentView(chat);
        idle();
    }

    @After public void restore() {
        MenuBlur.screenEffect = effect;
        MenuBlur.resetForTests();
        FloatingMenu.resetForTests();
        ChatDialogs.blur = ChatDialogs::defaultBlur;
        MaterialYouTheme.forgetDarkModeAnswer();
        Settings.hookErrors.clear();
        Settings.hookErrorLogged.clear();
    }

    /** A few frames. Robolectric draws nothing, so each one is a layout pass, which is what brings a pre-draw. */
    private void idle() {
        for (int i = 0; i < 6; i++) frame();
    }

    private void frame() {
        chat.requestLayout();
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20));
    }

    /** The menu as ReactionsBarFragment's onViewCreated gets it: already in the chat, its bar not filled in yet. */
    private void open() {
        open(140);
    }

    /** The same, with the emoji row this far down the chat, ending 10 px over the pressed message. */
    private void open(int rowTop) {
        menu = new FrameLayout(activity);
        panel = new FrameLayout(activity);
        FrameLayout.LayoutParams row = new FrameLayout.LayoutParams(300, 50, Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        row.topMargin = rowTop;
        menu.addView(panel, row);
        actions = new LinearLayout(activity);
        menu.addView(actions, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 60, Gravity.BOTTOM));
        chat.addView(menu, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        MenuBlur.inChat(menu);
    }

    /** Litho mounting the bar's buttons a frame or more later. */
    private void fillIn() {
        for (String label : LABELS) {
            Button action = new Button(activity);
            action.setText(label);
            action.setClickable(true);
            actions.addView(action, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        }
    }

    private void openFilledIn() {
        open();
        idle();
        fillIn();
        idle();
    }

    private InChatMenu.Lift lift() {
        for (int i = 0; i < chat.getChildCount(); i++) {
            if (chat.getChildAt(i) instanceof InChatMenu.Lift) return (InChatMenu.Lift) chat.getChildAt(i);
        }
        return null;
    }

    private LinearLayout card() {
        for (int i = 0; i < chat.getChildCount(); i++) {
            View child = chat.getChildAt(i);
            if (child instanceof LinearLayout && child != column) return (LinearLayout) child;
        }
        return null;
    }

    private void on(String... keys) {
        android.content.SharedPreferences.Editor edit = Settings.preferences.edit();
        for (String key : keys) edit.putBoolean(key, true);
        edit.commit();
    }

    @Test public void theChatBlursUnderAShadeWithThePressedMessageSharpOnIt() {
        assumeTrue(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S);
        on(MenuBlur.KEY);

        openFilledIn();

        assertEquals(Arrays.asList(24f), effects.get(column));
        assertFalse("The menu itself stays sharp", effects.containsKey(menu));
        InChatMenu.Lift lift = lift();
        assertNotNull(lift);
        assertSame(message, lift.message);
        assertEquals(chat.indexOfChild(menu) - 1, chat.indexOfChild(lift));
        assertEquals(chat.getWidth(), lift.getWidth());
        assertEquals(chat.getHeight(), lift.getHeight());
        assertEquals("Without Floating message menu the bar stays", View.VISIBLE, actions.getVisibility());
        assertNull(card());
        assertTrue(Settings.hookErrors.isEmpty());
    }

    @Test public void nothingHappensUntilLithoHasFilledTheMenuIn() {
        assumeTrue(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S);
        on(MenuBlur.KEY);

        open();
        idle();
        assertTrue(effects.isEmpty());
        assertNull(lift());

        fillIn();
        idle();
        assertEquals(Arrays.asList(24f), effects.get(column));
        assertNotNull(lift());
    }

    /**
     * On the S22 the row waits 20 dp under its place, invisible, for a few frames before it slides up. Judged from there
     * the pressed message is too far off to be found, so the row counts from where it's going to rest.
     */
    @Test public void aRowParkedUnderItsPlaceStillFindsThePressedMessage() {
        assumeTrue(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S);
        on(MenuBlur.KEY);

        open();
        fillIn();
        panel.setTranslationY(PARKED);
        idle();

        assertNotNull(lift());
        assertSame(message, lift().message);
        for (float left = PARKED; left > 0; left -= 10) {
            panel.setTranslationY(left);
            frame();
        }
        panel.setTranslationY(0f);
        idle();
        assertSame("The slide changes nothing", message, lift().message);
        assertEquals(Arrays.asList(24f), effects.get(column));
    }

    /** #407: a long press on a reply keeps the reply sharp too, not only the quote of the earlier message over it. */
    @Test public void aReplyIsLiftedWithTheQuoteOverIt() {
        assumeTrue(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S);
        on(MenuBlur.KEY);
        column.removeView(message);
        FrameLayout line = new FrameLayout(activity);
        message = new View(activity);
        message.setClickable(true);
        line.addView(message, new FrameLayout.LayoutParams(200, 60, Gravity.END));
        View reply = new View(activity);
        reply.setClickable(true);
        FrameLayout.LayoutParams under = new FrameLayout.LayoutParams(250, 60, Gravity.END);
        under.topMargin = 64;
        line.addView(reply, under);
        column.addView(line, 1, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 130));
        idle();

        openFilledIn();

        assertSame(message, lift().message);
        assertEquals(Arrays.asList(message, reply), lift().parts);
    }

    @Test public void aMenuThatNeverFillsInIsLeftAsMessengerDrewIt() {
        assumeTrue(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S);
        on(MenuBlur.KEY, FloatingMenu.KEY);

        open();
        for (long waited = 0; waited <= InChatMenu.WAIT_MS; waited += 20) frame();
        fillIn();
        idle();

        assertTrue(effects.isEmpty());
        assertNull(lift());
        assertNull(card());
        assertEquals(View.VISIBLE, actions.getVisibility());
    }

    @Test public void everythingComesOffWhenTheMenuGoes() {
        assumeTrue(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S);
        on(MenuBlur.KEY, FloatingMenu.KEY);
        openFilledIn();
        InChatMenu.Lift lift = lift();
        LinearLayout card = card();
        assertNotNull(lift);
        assertNotNull(card);

        chat.removeView(menu);

        assertEquals(Arrays.asList(24f, 0f), effects.get(column));
        assertEquals(View.GONE, lift.getVisibility());
        assertEquals(View.GONE, card.getVisibility());
        idle();
        assertNull(lift.getParent());
        assertNull(card.getParent());
        assertEquals(1, chat.getChildCount());
        assertTrue(Settings.hookErrors.isEmpty());
    }

    @Test public void theActionsFloatUnderThePressedMessage() {
        on(MenuBlur.KEY, FloatingMenu.KEY);

        openFilledIn();

        LinearLayout card = card();
        assertNotNull(card);
        assertEquals(View.GONE, actions.getVisibility());
        assertEquals(LABELS.length, card.getChildCount());
        for (int i = 0; i < LABELS.length; i++) {
            assertEquals(LABELS[i], ((TextView) card.getChildAt(i)).getText().toString());
        }
        assertEquals("The card goes over the menu", chat.getChildCount() - 1, chat.indexOfChild(card));
        float density = activity.getResources().getDisplayMetrics().density;
        Rect pressed = FloatingMenu.on(message);
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) card.getLayoutParams();
        assertEquals(pressed.bottom + (int) (FloatingMenu.GAP_DP * density) - FloatingMenu.on(chat).top, params.topMargin);
        // Window blur needs Android 12, so older phones get the card alone.
        boolean blurs = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S;
        assertEquals(blurs, lift() != null);
        assertEquals(blurs, effects.containsKey(column));
    }

    /** Moves the pressed message down to the last line of the chat, 10 px off its bottom, and opens the menu on it. */
    private int openOnTheLastMessage() {
        int top = chat.getHeight() - 70;
        column.getChildAt(0).getLayoutParams().height = top;
        column.requestLayout();
        idle();
        open(top - 60);
        idle();
        fillIn();
        idle();
        return top;
    }

    @Test public void theLastMessageMovesUpWithItsEmojiRowToMakeRoomForTheCard() {
        assumeTrue(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S);
        on(MenuBlur.KEY, FloatingMenu.KEY);

        int top = openOnTheLastMessage();

        float density = activity.getResources().getDisplayMetrics().density;
        int gap = (int) (FloatingMenu.GAP_DP * density), edge = (int) (FloatingMenu.EDGE_DP * density);
        int height = FloatingMenu.height(LABELS.length, density);
        // Under the message the card needs its height and the gap; the chat ends 10 px under the message, past the edge.
        int rise = top + 60 + gap + height - (chat.getHeight() - edge);
        assertTrue(rise > 0);
        assertEquals(-rise, panel.getTranslationY(), 0f);
        assertEquals(rise, lift().rise);
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) card().getLayoutParams();
        assertEquals(top + 60 - rise + gap, params.topMargin);
        assertEquals(chat.getHeight() - edge, params.topMargin + params.height);
    }

    @Test public void theRaisedEmojiRowGoesStraightBackUpWhenMessengerMovesIt() {
        assumeTrue(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S);
        on(MenuBlur.KEY, FloatingMenu.KEY);
        openOnTheLastMessage();
        float raisedTo = panel.getTranslationY();
        assertTrue(raisedTo < 0);

        panel.setTranslationY(0f);
        frame();
        assertEquals(raisedTo, panel.getTranslationY(), 0f);

        chat.removeView(menu);
        assertEquals("Put back where Messenger had it", 0f, panel.getTranslationY(), 0f);
        assertTrue(Settings.hookErrors.isEmpty());
    }

    @Test public void theLastMessageRisesFromWhereItsRowRestsWhileTheRowIsStillParked() {
        assumeTrue(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S);
        on(MenuBlur.KEY, FloatingMenu.KEY);
        int top = chat.getHeight() - 70;
        column.getChildAt(0).getLayoutParams().height = top;
        column.requestLayout();
        idle();

        open(top - 60);
        panel.setTranslationY(PARKED);
        fillIn();
        idle();

        float density = activity.getResources().getDisplayMetrics().density;
        int gap = (int) (FloatingMenu.GAP_DP * density), edge = (int) (FloatingMenu.EDGE_DP * density);
        int rise = top + 60 + gap + FloatingMenu.height(LABELS.length, density) - (chat.getHeight() - edge);
        assertSame(message, lift().message);
        assertEquals(rise, lift().rise);
        assertEquals(-rise, panel.getTranslationY(), 0f);
        assertEquals(top + 60 - rise + gap, ((FrameLayout.LayoutParams) card().getLayoutParams()).topMargin);

        // Messenger's slide keeps writing the row until it ends.
        panel.setTranslationY(PARKED / 2);
        frame();
        assertEquals(-rise, panel.getTranslationY(), 0f);

        chat.removeView(menu);
        assertEquals("Back at its place, not where it was parked", 0f, panel.getTranslationY(), 0f);
    }

    /** Makes the pressed message a tall bubble on the right, like a video: 400 px high, starting 200 px down. */
    private void makeTheMessageTall(int height) {
        LinearLayout.LayoutParams tall = new LinearLayout.LayoutParams(200, height);
        tall.gravity = Gravity.END;
        message.setLayoutParams(tall);
        idle();
    }

    /**
     * On the S22 the emoji row lands across a photo or video rather than over it (#162). One that fits on the screen
     * with the card still gets the card under it, moving up as far as the card needs, so the card never covers it, and
     * the row moves on up off the photo.
     */
    @Test public void aPhotoTheRowLiesAcrossRisesWithTheCardUnderIt() {
        assumeTrue(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S);
        on(MenuBlur.KEY, FloatingMenu.KEY);
        makeTheMessageTall(400);

        open(300);
        idle();
        fillIn();
        idle();

        float density = activity.getResources().getDisplayMetrics().density;
        int gap = (int) (FloatingMenu.GAP_DP * density), edge = (int) (FloatingMenu.EDGE_DP * density);
        int card = FloatingMenu.height(LABELS.length, density);
        assertTrue("The fixture's photo fits with its card", 600 - 200 + gap + card <= chat.getHeight() - 2 * edge);
        int rise = Math.max(0, 600 + gap + card - (chat.getHeight() - edge));
        assertTrue("The fixture leaves the row room over the photo", 300 - rise - edge >= 350 - 200);
        assertSame(message, lift().message);
        assertEquals(rise, lift().rise);
        assertEquals("The row ends where the photo starts", -(rise + 350 - 200), panel.getTranslationY(), 0f);
        assertEquals("Under the photo, not over it", 600 - rise + gap, ((FrameLayout.LayoutParams) card().getLayoutParams()).topMargin);
    }

    /**
     * #162: with the row laid 12 px down a photo, as the S22 had it, the row moves up off the photo, past whatever the
     * card's room took, with or without the blur, and Messenger's slide doesn't put it back.
     */
    @Test public void theEmojiRowMovesUpOffThePhotoItLiesAcrossAndStaysThere() {
        on(MenuBlur.KEY, FloatingMenu.KEY);
        makeTheMessageTall(300);

        open(212);
        idle();
        fillIn();
        idle();

        float density = activity.getResources().getDisplayMetrics().density;
        int gap = (int) (FloatingMenu.GAP_DP * density), edge = (int) (FloatingMenu.EDGE_DP * density);
        int card = FloatingMenu.height(LABELS.length, density);
        // Only a photo drawn again over the blur can move up with the row to make room for the card.
        boolean blurs = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S;
        int rise = blurs ? Math.max(0, 500 + gap + card - (chat.getHeight() - edge)) : 0;
        assertTrue("The fixture leaves the row room over the photo", 212 - rise - edge >= 262 - 200);
        if (blurs) assertEquals(rise, lift().rise);
        int moved = rise + 262 - 200;
        assertEquals("The row ends where the photo starts", -moved, panel.getTranslationY(), 0f);
        assertEquals(Math.min(500 - rise + gap, chat.getHeight() - edge - card),
            ((FrameLayout.LayoutParams) card().getLayoutParams()).topMargin);

        panel.setTranslationY(0f);
        frame();
        assertEquals(-moved, panel.getTranslationY(), 0f);

        chat.removeView(menu);
        assertEquals(0f, panel.getTranslationY(), 0f);
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /** A video taller than the screen can share with the card keeps its place, and the card goes under the row. */
    @Test public void aMessageTooTallForTheRowKeepsItsPlaceWithTheCardUnderTheRow() {
        assumeTrue(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S);
        on(MenuBlur.KEY, FloatingMenu.KEY);
        makeTheMessageTall(chat.getHeight());

        open(300);
        idle();
        fillIn();
        idle();

        float density = activity.getResources().getDisplayMetrics().density;
        int gap = (int) (FloatingMenu.GAP_DP * density), edge = (int) (FloatingMenu.EDGE_DP * density);
        assertSame(message, lift().message);
        assertEquals(0, lift().rise);
        assertEquals(0f, panel.getTranslationY(), 0f);
        FrameLayout.LayoutParams placed = (FrameLayout.LayoutParams) card().getLayoutParams();
        assertEquals("Right under the row", 350 + gap, placed.topMargin);
        assertEquals("On the message's side", chat.getWidth() - edge - (int) (FloatingMenu.WIDTH_DP * density), placed.leftMargin);
    }

    /** Messenger's round Forward button sits beside a video, and can start right where the emoji row ends. */
    @Test public void aButtonBesideATallMessageIsNotThePressedMessage() {
        assumeTrue(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S);
        on(MenuBlur.KEY, FloatingMenu.KEY);
        makeTheMessageTall(400);
        View forward = new View(activity);
        forward.setClickable(true);
        FrameLayout.LayoutParams beside = new FrameLayout.LayoutParams(40, 40);
        beside.topMargin = 352;
        chat.addView(forward, beside);
        idle();

        open(300);
        idle();
        fillIn();
        idle();

        assertSame(message, lift().message);
    }

    /**
     * #313, #297, #278: an account whose emoji row Messenger anchors on the finger ends the row partway down the pressed
     * text, where the sender's avatar beside it starts closer to the row's edge than the text does. The text is what
     * gets drawn sharp over the blur, not the avatar.
     */
    @Test public void aRowAnchoredOnTheFingerLiftsTheTextNotTheAvatarBesideIt() {
        assumeTrue(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S);
        on(MenuBlur.KEY, FloatingMenu.KEY);
        LinearLayout.LayoutParams text = new LinearLayout.LayoutParams(200, 90);
        text.leftMargin = 44;
        message.setLayoutParams(text);
        View avatar = new View(activity);
        avatar.setClickable(true);
        FrameLayout.LayoutParams beside = new FrameLayout.LayoutParams(40, 40);
        beside.topMargin = 250;
        chat.addView(avatar, beside);
        idle();

        // The finger was 70 px down the text, and the row ends there.
        open(220);
        idle();
        fillIn();
        idle();

        assertSame(message, lift().message);
        float density = activity.getResources().getDisplayMetrics().density;
        assertEquals("The card goes under the text", FloatingMenu.on(message).bottom + (int) (FloatingMenu.GAP_DP * density)
            - FloatingMenu.on(chat).top, ((FrameLayout.LayoutParams) card().getLayoutParams()).topMargin);
    }

    @Test public void aWholeLineOfTheChatUnderTheRowIsNotThePressedMessage() {
        assumeTrue(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S);
        on(MenuBlur.KEY);
        message.getLayoutParams().height = 400;
        message.requestLayout();
        idle();

        open(300);
        idle();
        fillIn();
        idle();

        assertNull(lift().message);
    }

    @Test public void theCopyOfAMessageStopsWhereTheChatDoes() {
        assumeTrue(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S);
        on(MenuBlur.KEY);
        makeTheMessageTall(5000);
        open(300);
        idle();
        fillIn();
        idle();
        assertSame(message, lift().message);

        Rect[] clip = new Rect[1];
        lift().onDraw(new Canvas() {
            @Override public boolean clipRect(Rect rect) {
                clip[0] = new Rect(rect);
                return true;
            }
        });

        assertEquals(new Rect(0, 0, 200, chat.getHeight() - 200), clip[0]);
    }

    @Test public void theCopyOfAMessageKeepsTheLayerItDrawsOn() {
        assumeTrue(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S);
        on(MenuBlur.KEY);
        openFilledIn();
        assertSame(message, lift().message);

        int[] layers = {0};
        Canvas counting = new Canvas() {
            @Override public int saveLayer(float left, float top, float right, float bottom, android.graphics.Paint paint) {
                layers[0]++;
                return 1;
            }
        };
        lift().onDraw(counting);
        assertEquals(0, layers[0]);

        message.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        lift().onDraw(counting);
        assertEquals(1, layers[0]);
    }

    @Test public void aDressedMenuIsUpUntilItGoes() {
        assumeTrue(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S);
        on(MenuBlur.KEY);
        assertFalse(InChatMenu.isUp(chat));

        openFilledIn();
        assertTrue(InChatMenu.isUp(chat));

        chat.removeView(menu);
        assertFalse(InChatMenu.isUp(chat));
    }

    @Test public void withNoCopyOfTheMessageToMoveTheCardGoesOverTheEmojiRow() {
        on(FloatingMenu.KEY);

        int top = openOnTheLastMessage();

        float density = activity.getResources().getDisplayMetrics().density;
        int gap = (int) (FloatingMenu.GAP_DP * density);
        int height = FloatingMenu.height(LABELS.length, density);
        assertEquals(0f, panel.getTranslationY(), 0f);
        assertNull(lift());
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) card().getLayoutParams();
        assertEquals(top - 60 - gap - height, params.topMargin);
    }

    @Test public void theCardFloatsWithBlurBehindMenusOff() {
        on(FloatingMenu.KEY);

        openFilledIn();

        assertNotNull(card());
        assertNull(lift());
        assertTrue(effects.isEmpty());
    }

    @Test public void withBothSwitchesOffTheMenuIsLeftAlone() {
        openFilledIn();

        assertTrue(effects.isEmpty());
        assertNull(lift());
        assertNull(card());
        assertEquals(2, chat.getChildCount());
        assertEquals(View.VISIBLE, actions.getVisibility());
    }

    @Test public void aMenuWithNoChatAroundItIsLeftToTheDialogHook() {
        on(MenuBlur.KEY, FloatingMenu.KEY);

        MenuBlur.inChat(null);
        MenuBlur.inChat(new FrameLayout(activity));
        LinearLayout wrapper = new LinearLayout(activity);
        FrameLayout inside = new FrameLayout(activity);
        wrapper.addView(inside);
        MenuBlur.inChat(inside);
        idle();

        assertTrue(effects.isEmpty());
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /** #403, #407: non-clickable text bubble stays sharp over blur instead of lifting only the clickable sender avatar. */
    @Test public void nonClickableTextBubbleStaysSharpAboveBlurInsteadOfClickableAvatar() {
        assumeTrue(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S);
        on(MenuBlur.KEY, FloatingMenu.KEY);
        column.removeView(message);
        TextView textBubble = new TextView(activity);
        textBubble.setText("Long-pressed text on 590");
        textBubble.setClickable(false);
        textBubble.setLongClickable(false);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(200, 70);
        textParams.leftMargin = 48;
        column.addView(textBubble, 1, textParams);
        View avatar = new View(activity);
        avatar.setClickable(true);
        FrameLayout.LayoutParams avatarParams = new FrameLayout.LayoutParams(36, 36);
        avatarParams.topMargin = 225;
        chat.addView(avatar, avatarParams);
        idle();

        open(170);
        idle();
        fillIn();
        idle();

        assertSame("Text bubble must be lifted sharply, not the tiny avatar", textBubble, lift().message);
        assertNotNull(card());
        assertTrue(Settings.hookErrors.isEmpty());
    }
}
