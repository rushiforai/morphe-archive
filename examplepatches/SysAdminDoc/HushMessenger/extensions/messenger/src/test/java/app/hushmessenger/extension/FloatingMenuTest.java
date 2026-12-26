package app.hushmessenger.extension;

import android.app.Application;
import android.graphics.Rect;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

/**
 * The long-press menu's floating card (#176). The tree and every number in it are the Samsung S22's own, read off
 * Messenger 587 with the menu open on a message of my own: the emoji row at 112,196 to 969,374, the message under it at
 * 381,365 to 1057,466, and Reply, Copy, Delete and More in a bar across the bottom from 0,1959 to 1080,2274.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36}, qualifiers = "w360dp-h800dp-mdpi")
public class FloatingMenuTest {
    private final Map<View, Rect> screen = new HashMap<>();
    private Application app;
    private float density;
    private FrameLayout frame, overlay, host;
    private ViewGroup panel, actions;
    private final List<Button> pressed = new ArrayList<>();

    @Before public void chat() {
        app = RuntimeEnvironment.getApplication();
        Settings.initialize(app);
        Settings.preferences.edit().clear().commit();
        FloatingMenu.resetForTests();
        FloatingMenu.bounds = view -> screen.containsKey(view) ? new Rect(screen.get(view)) : new Rect();
        ChatDialogs.blur = context -> false;
        density = app.getResources().getDisplayMetrics().density;

        frame = at(new FrameLayout(app), 0, 75, 1080, 2274);
        overlay = at(new FrameLayout(app), 0, 75, 1080, 2274);
        frame.addView(overlay);
        View scrim = at(new View(app), 0, 75, 1080, 2274);
        scrim.setClickable(true);
        overlay.addView(scrim);

        panel = at(new FrameLayout(app), 112, 196, 969, 374);
        FrameLayout reactions = at(new FrameLayout(app), 128, 204, 953, 350);
        reactions.setClickable(true);
        panel.addView(reactions);
        // The emoji buttons take no tap of their own on this build; the row around them does.
        String[] faces = {"❤", "😆", "😮", "😢", "😠", "👍"};
        for (int i = 0; i < faces.length; i++) {
            Button face = at(new Button(app), 162 + i * 112, 232, 252 + i * 112, 322);
            face.setText(faces[i]);
            face.setClickable(false);
            reactions.addView(face);
        }
        overlay.addView(panel);

        actions = at(new LinearLayout(app), 0, 1959, 1080, 2274);
        String[] labels = {"Reply", "Copy", "Delete", "More"};
        for (int i = 0; i < labels.length; i++) {
            Button action = at(new Button(app), i * 270, 1959, (i + 1) * 270, 2274);
            action.setText(labels[i]);
            action.setClickable(true);
            action.setOnClickListener(view -> pressed.add((Button) view));
            actions.addView(action);
        }
        overlay.addView(actions);

        host = at(new FrameLayout(app), 0, 75, 1080, 2274);
        host.addView(bubble(381, 365, 1057, 466));
        host.addView(bubble(100, 700, 700, 801));
    }

    @After public void close() {
        FloatingMenu.resetForTests();
        ChatDialogs.blur = ChatDialogs::defaultBlur;
        MaterialYouTheme.forgetDarkModeAnswer();
    }

    private View bubble(int left, int top, int right, int bottom) {
        View bubble = at(new View(app), left, top, right, bottom);
        bubble.setLongClickable(true);
        return bubble;
    }

    private <T extends View> T at(T view, int left, int top, int right, int bottom) {
        screen.put(view, new Rect(left, top, right, bottom));
        view.layout(0, 0, right - left, bottom - top);
        return view;
    }

    private LinearLayout card() {
        for (int i = 0; i < frame.getChildCount(); i++) {
            if (frame.getChildAt(i) instanceof LinearLayout) return (LinearLayout) frame.getChildAt(i);
        }
        return null;
    }

    /** A switch left out of SUB_SWITCHES is written to no backup and comes back off on the next phone. */
    @Test public void theFloatingMenuSwitchIsBackedUpUnderBlurBehindMenus() {
        assertEquals(MenuBlur.KEY, Settings.SUB_SWITCHES.get(FloatingMenu.KEY));
    }

    @Test public void theActionsLeaveTheBottomOfTheScreenForACardUnderTheMessage() {
        FloatingMenu.dress(overlay, host);

        LinearLayout card = card();
        assertNotNull(card);
        assertEquals(View.GONE, actions.getVisibility());
        assertEquals(4, card.getChildCount());
        String[] expected = {"Reply", "Copy", "Delete", "More"};
        for (int i = 0; i < expected.length; i++) {
            assertEquals(expected[i], ((TextView) card.getChildAt(i)).getText().toString());
            assertEquals("#191: listed in Invisible buttons by its words", expected[i], InvisibleButtons.nameOf(card.getChildAt(i)));
        }
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) card.getLayoutParams();
        // Under the message, lined up with its right edge, since that message is on the right.
        assertEquals((int) (466 + FloatingMenu.GAP_DP * density) - 75, params.topMargin);
        assertEquals(1057 - (int) (FloatingMenu.WIDTH_DP * density), params.leftMargin);
        assertEquals(FloatingMenu.height(4, density), params.height);
    }

    @Test public void aTapOnARowIsThePressMessengersOwnButtonWouldHaveGot() {
        FloatingMenu.dress(overlay, host);

        card().getChildAt(2).performClick();

        assertEquals(1, pressed.size());
        assertEquals("Delete", pressed.get(0).getText().toString());
    }

    @Test public void theEmojiRowIsNeverTakenForTheBarOfActions() {
        assertSame(actions, FloatingMenu.actionBar(overlay));
        assertSame(panel, FloatingMenu.emojiRow(overlay, actions, new Rect(0, 75, 1080, 2274)));
    }

    @Test public void theMessageUnderTheEmojiRowIsTheOneTheCardGoesUnder() {
        Rect found = FloatingMenu.bubble(host, new Rect(112, 196, 969, 374), density);

        assertEquals(new Rect(381, 365, 1057, 466), found);
    }

    @Test public void aMenuWhoseActionsArentAllButtonsIsLeftAsMessengerDrewIt() {
        actions.addView(at(new View(app), 0, 1959, 60, 2274));
        FloatingMenu.dress(overlay, host);

        assertNull(card());
        assertEquals(View.VISIBLE, actions.getVisibility());
    }

    @Test public void aSheetWithNoEmojiRowOverAMessageKeepsMessengersOwnLayout() {
        overlay.removeView(panel);
        FloatingMenu.dress(overlay, host);

        assertNull(card());
        assertEquals(View.VISIBLE, actions.getVisibility());
    }

    @Test public void withoutTheSwitchNothingMoves() {
        assertFalse(FloatingMenu.wanted());

        Settings.preferences.edit().putBoolean(FloatingMenu.KEY, true).commit();

        assertTrue(Settings.installed.contains(MenuBlur.KEY));
        assertTrue(FloatingMenu.wanted());
    }

    @Test public void aMessageOnTheLeftGetsTheCardOnTheLeft() {
        Rect placed = FloatingMenu.place(new Rect(112, 196, 969, 374), new Rect(23, 365, 699, 466),
            new Rect(0, 75, 1080, 2274), 600, 200, 20, 12);

        assertEquals(new Rect(23, 486, 623, 686), placed);
    }

    @Test public void withNoRoomUnderTheLastMessageTheCardGoesOverTheEmojiRow() {
        Rect placed = FloatingMenu.place(new Rect(112, 1800, 969, 1978), new Rect(381, 1969, 1070, 2070),
            new Rect(0, 75, 1080, 2274), 600, 400, 20, 12);

        assertEquals(1800 - 20 - 400, placed.top);
        assertEquals(1080 - 12 - 600, placed.left);
    }

    @Test public void aCardWithRoomNeitherUnderNorOverStaysOnTheScreen() {
        Rect placed = FloatingMenu.place(new Rect(112, 300, 969, 478), new Rect(381, 469, 1070, 570),
            new Rect(0, 75, 1080, 2274), 600, 1900, 20, 12);

        assertEquals(2274 - 12 - 1900, placed.top);
    }

    @Test public void theLastMessageRisesJustEnoughForTheCardUnderIt() {
        Rect frame = new Rect(0, 75, 1080, 2274);
        Rect panel = new Rect(112, 1800, 969, 1978);

        assertEquals(2070 + 20 + 400 - (2274 - 12), FloatingMenu.rise(panel, new Rect(381, 1969, 1070, 2070), frame, 400, 20, 12));
        assertEquals(0, FloatingMenu.rise(new Rect(112, 196, 969, 374), new Rect(381, 365, 1057, 466), frame, 400, 20, 12));
        // Never past the top of the chat: the emoji row stops an edge under it.
        assertEquals(200 - (75 + 12), FloatingMenu.rise(new Rect(112, 200, 969, 378), new Rect(381, 369, 1070, 2070), frame, 400, 20, 12));
    }

    @Test public void aPhotoTheEmojiRowLiesAcrossStillGetsTheCardUnderIt() {
        // #162 on the S22: the newest photo sat at [372,1511][1057,2025] with Messenger's emoji row across its top, and
        // the card went under the row, over the photo, leaving a strip of it between the two.
        Rect frame = new Rect(0, 75, 1080, 2274);
        Rect panel = new Rect(112, 1480, 969, 1658);
        Rect photo = new Rect(372, 1511, 1057, 2025);

        int rise = FloatingMenu.rise(panel, photo, frame, 400, 20, 12);
        assertEquals(2025 + 20 + 400 - (2274 - 12), rise);
        panel.offset(0, -rise);
        photo.offset(0, -rise);
        Rect placed = FloatingMenu.place(panel, photo, frame, 600, 400, 20, 12);

        assertEquals(photo.bottom + 20, placed.top);
        assertTrue(placed.bottom <= 2274 - 12);
    }

    @Test public void aMessageTooTallToShareTheScreenWithTheCardKeepsItUnderTheEmojiRow() {
        Rect frame = new Rect(0, 75, 1080, 2274);
        Rect panel = new Rect(112, 1000, 969, 1178);
        Rect video = new Rect(381, 300, 1070, 2200);

        assertEquals(0, FloatingMenu.rise(panel, video, frame, 400, 20, 12));
        assertEquals(1178 + 20, FloatingMenu.place(panel, video, frame, 600, 400, 20, 12).top);
    }

    /**
     * #162 on the S22 (density 2.8125): Messenger put the emoji row 38 px down the newest photo, the photo rose 410 px
     * for the card, and the row still hid the photo's top third. The emoji in the row sat at [128,1557][953,1703].
     */
    @Test public void theEmojiRowMovesUpOffThePhotoItLiesAcross() {
        float s22 = 2.8125f;
        int gap = (int) (FloatingMenu.GAP_DP * s22), edge = (int) (FloatingMenu.EDGE_DP * s22);
        int width = (int) (FloatingMenu.WIDTH_DP * s22), height = FloatingMenu.height(4, s22);
        Rect frame = new Rect(0, 75, 1080, 2274);
        Rect panel = new Rect(112, 1549, 969, 1727);
        Rect photo = new Rect(372, 1511, 1057, 2025);

        int rise = FloatingMenu.rise(panel, photo, frame, height, gap, edge);
        assertEquals("What the S22 showed", 410, rise);
        panel.offset(0, -rise);
        photo.offset(0, -rise);
        int clear = FloatingMenu.clear(panel, photo, frame, height, gap, edge);
        assertEquals(1727 - 1511, clear);
        panel.offset(0, -clear);
        assertEquals("The row ends where the photo starts", photo.top, panel.bottom);
        assertEquals(photo.bottom + gap, FloatingMenu.place(panel, photo, frame, width, height, gap, edge).top);

        // The upper photo in that chat had room for the card already, and only its row moves.
        Rect upper = new Rect(372, 991, 1057, 1505);
        Rect row = new Rect(112, 1029, 969, 1207);
        assertEquals(0, FloatingMenu.rise(row, upper, frame, height, gap, edge));
        assertEquals(1207 - 991, FloatingMenu.clear(row, upper, frame, height, gap, edge));
    }

    @Test public void withoutTheBlurTheRowStillMovesOffThePhotoAndTheCardGoesOverIt() {
        Rect frame = new Rect(0, 75, 1080, 2274);
        Rect panel = new Rect(112, 1549, 969, 1727);
        Rect photo = new Rect(372, 1511, 1057, 2025);

        int clear = FloatingMenu.clear(panel, photo, frame, 600, 28, 33);
        assertEquals(1727 - 1511, clear);
        panel.offset(0, -clear);
        Rect placed = FloatingMenu.place(panel, photo, frame, 652, 600, 28, 33);

        assertEquals("Over the row, since it can't go under the photo", panel.top - 28 - 600, placed.top);
    }

    @Test public void onlyARowLaidAcrossAMessageMovesOffIt() {
        Rect frame = new Rect(0, 75, 1080, 2274);
        // A short message: Messenger puts the row over it, its padding just reaching the bubble.
        assertEquals(0, FloatingMenu.clear(new Rect(112, 196, 969, 374), new Rect(381, 365, 1057, 466), frame, 400, 20, 12));
        // A video too tall to share the screen with the row and the card keeps the row where the press was.
        assertEquals(0, FloatingMenu.clear(new Rect(112, 1000, 969, 1178), new Rect(381, 300, 1070, 2200), frame, 400, 20, 12));
        // So does one whose top is already off the screen.
        assertEquals(0, FloatingMenu.clear(new Rect(112, 300, 969, 478), new Rect(381, 40, 1070, 900), frame, 400, 20, 12));
        assertEquals(0, FloatingMenu.clear(new Rect(112, 1480, 969, 1658), null, frame, 400, 20, 12));
        // Near the top of the chat the row goes no higher than an edge under it.
        assertEquals(130 - (75 + 12), FloatingMenu.clear(new Rect(112, 130, 969, 308), new Rect(372, 120, 1057, 700), frame, 400, 20, 12));
    }

    /** #250 on the S22: a short message near the top of the chat had the emoji row's bottom edge over its top. */
    @Test public void nearTheTopTheRowMovesUpOffAShortMessageItReachesInto() {
        float s22 = 2.8125f;
        int gap = (int) (FloatingMenu.GAP_DP * s22), edge = (int) (FloatingMenu.EDGE_DP * s22);
        int height = FloatingMenu.height(4, s22);
        Rect frame = new Rect(0, 75, 1080, 2274);
        // Mid-screen Messenger ends the row's clear edge on the message, and the drawn row stops 17 px above it.
        assertEquals(0, FloatingMenu.clear(new Rect(112, 1160, 969, 1338), new Rect(789, 1338, 1057, 1437), frame, height, gap, edge));
        // Near the top it left the row 29 px into the message, and the drawn row covered the bubble's top edge.
        Rect row = new Rect(112, 421, 969, 599);
        Rect message = new Rect(789, 570, 1057, 671);
        int clear = FloatingMenu.clear(row, message, frame, height, gap, edge);
        assertEquals(599 - 570, clear);
        row.offset(0, -clear);
        assertEquals("The row ends where the message starts, as it does mid-screen", message.top, row.bottom);
        assertEquals("The card still goes under the message", message.bottom + gap,
                FloatingMenu.place(row, message, frame, (int) (FloatingMenu.WIDTH_DP * s22), height, gap, edge).top);
        // With no room above it the row goes no higher than an edge under the top.
        assertEquals(130 - (75 + edge), FloatingMenu.clear(new Rect(112, 130, 969, 308), new Rect(789, 260, 1057, 361), frame, height, gap, edge));
    }

    @Test public void aBubbleThatOnlySaysItTakesATapIsStillThePressedMessage() {
        View litho = at(new View(app), 23, 365, 699, 466);
        litho.setClickable(true);
        host.removeAllViews();
        host.addView(litho);

        assertEquals(new Rect(23, 365, 699, 466), FloatingMenu.bubble(host, new Rect(112, 196, 969, 374), density));
    }

    /**
     * #313, #297, #278: on some accounts Messenger anchors the emoji row on the finger instead of the message's top edge
     * (588's HWY.EnP uses the press's rawY when its V2 flag is off), so the row's bottom edge ends partway down the
     * pressed bubble. The avatar beside the bubble then starts closer to that edge than the bubble does, and the avatar
     * was lifted while the message blurred away.
     */
    @Test public void aRowAnchoredOnTheFingerStillFindsTheTextMessageUnderIt() {
        float s22 = 2.8125f;
        host.removeAllViews();
        View text = bubble(100, 900, 776, 1100);
        View avatar = at(new View(app), 23, 1021, 95, 1100);
        avatar.setClickable(true);
        host.addView(text);
        host.addView(avatar);
        host.addView(bubble(100, 1106, 600, 1207));

        assertSame(text, FloatingMenu.pressed(host, null, new Rect(112, 882, 969, 1060), s22));
    }

    /** The same with a longer message pressed near its bottom: the next message starts closer to the row's edge. */
    @Test public void aLongMessagePressedLowIsNotTakenForTheOneUnderIt() {
        float s22 = 2.8125f;
        host.removeAllViews();
        View text = bubble(100, 700, 776, 1000);
        host.addView(bubble(100, 500, 700, 601));
        host.addView(text);
        host.addView(bubble(100, 1006, 700, 1107));

        assertSame(text, FloatingMenu.pressed(host, null, new Rect(112, 802, 969, 980), s22));
    }

    /** #162: a press on an album lifts the whole album, not the one photo whose top was nearest the emoji row. */
    @Test public void aPhotoInAnAlbumBringsTheWholeAlbum() {
        float s22 = 2.8125f;
        host.removeAllViews();
        FrameLayout album = at(new FrameLayout(app), 372, 900, 1057, 1585);
        int[][] tiles = {{372, 900, 712, 1240}, {717, 900, 1057, 1240}, {372, 1245, 712, 1585}, {717, 1245, 1057, 1585}};
        for (int[] tile : tiles) {
            View photo = at(new View(app), tile[0], tile[1], tile[2], tile[3]);
            photo.setClickable(true);
            album.addView(photo);
        }
        host.addView(album);

        assertSame(album, FloatingMenu.pressed(host, null, new Rect(112, 760, 969, 938), s22));
    }

    /** Nothing as wide as a line of the chat is grown into, so a message stays its own size. */
    @Test public void aMessageIsNotGrownIntoTheWholeLineAroundIt() {
        float s22 = 2.8125f;
        host.removeAllViews();
        FrameLayout line = at(new FrameLayout(app), 0, 860, 1080, 1120);
        View text = bubble(381, 900, 1057, 1100);
        line.addView(text);
        host.addView(line);

        assertSame(text, FloatingMenu.pressed(host, null, new Rect(112, 760, 969, 938), s22));
    }

    /**
     * #407: a reply is the quote of the earlier message over the reply's own bubble, side by side in one line as wide as
     * the chat. The press finds the quote, and the bubble under it comes along, while the next message's line doesn't.
     */
    @Test public void aReplyBringsItsOwnBubbleWithTheQuoteOverIt() {
        float s22 = 2.8125f;
        host.removeAllViews();
        FrameLayout line = at(new FrameLayout(app), 0, 900, 1080, 1150);
        View quote = bubble(640, 900, 1057, 1040);
        quote.setClickable(true);
        View reply = bubble(460, 1030, 1057, 1140);
        line.addView(quote);
        line.addView(reply);
        host.addView(line);
        FrameLayout next = at(new FrameLayout(app), 0, 1150, 1080, 1270);
        next.addView(bubble(500, 1155, 1057, 1265));
        host.addView(next);
        Rect row = new Rect(112, 760, 969, 938);

        assertSame(quote, FloatingMenu.pressed(host, null, row, s22));
        assertEquals(Arrays.asList(quote, reply), FloatingMenu.parts(quote, host, null, s22));
        assertEquals("The card goes under the reply, not over it", new Rect(460, 900, 1057, 1140), FloatingMenu.bubble(host, row, s22));
    }

    /**
     * #293: Messenger tags its emoji row, and only the row and what holds it count as the row. Anything else short and
     * lower in the menu used to be taken for it, and the card went by that instead of the row it then covered.
     */
    @Test public void theRowMessengerTaggedIsTheEmojiRowEvenWithSomethingShortUnderIt() {
        View strip = at(new View(app), 0, 1800, 1080, 1900);
        overlay.addView(strip);
        Rect frame = new Rect(0, 75, 1080, 2274);
        assertSame("Untagged, the lowest short view still counts", strip, FloatingMenu.emojiRow(overlay, actions, frame));

        // The tag 588's Fw5.render puts on the row and ReactionsBarFragment.A1n looks it up by.
        panel.getChildAt(0).setTag("REACTIONS_BAR_VIEW_TAG");

        assertSame(panel, FloatingMenu.emojiRow(overlay, actions, frame));
        FloatingMenu.dress(overlay, host);
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) card().getLayoutParams();
        assertEquals("Under the message, as with nothing under the row", (int) (466 + FloatingMenu.GAP_DP * density) - 75, params.topMargin);
    }

    /**
     * #424 (Galaxy S23, 591): with a reaction already on the message, the message rose for the card but the emoji row
     * stayed where Messenger put it, under the card. Something small hanging under the row was taken for the row and
     * moved instead of it.
     */
    @Test public void somethingSmallUnderTheTaggedRowIsNeverTakenForTheRow() {
        ViewGroup reactions = (ViewGroup) panel.getChildAt(0);
        reactions.setTag(FloatingMenu.ROW_TAG);
        reactions.addView(at(new View(app), 274, 340, 364, 390));

        assertSame(panel, FloatingMenu.emojiRow(overlay, actions, new Rect(0, 75, 1080, 2274)));
    }

    /** The same with no tag on the row: a short thing lower in the menu that's nowhere near as wide as the row. */
    @Test public void somethingSmallUnderAnUntaggedRowIsNeverTakenForTheRow() {
        overlay.addView(at(new View(app), 900, 470, 1000, 520));

        assertSame(panel, FloatingMenu.emojiRow(overlay, actions, new Rect(0, 75, 1080, 2274)));
    }

    /**
     * #424: on 591 the bar of actions sits in a strip with its own dark background. Only the bar went, so the strip stayed
     * across the bottom of the screen behind the card.
     */
    @Test public void theStripHoldingTheBarOfActionsGoesWithIt() {
        overlay.removeView(actions);
        FrameLayout strip = at(new FrameLayout(app), 0, 1900, 1080, 2274);
        strip.setBackgroundColor(0xFF242526);
        strip.addView(actions);
        overlay.addView(strip);

        FloatingMenu.dress(overlay, host);

        assertNotNull(card());
        assertEquals(View.GONE, actions.getVisibility());
        assertNotEquals(View.VISIBLE, strip.getVisibility());
        assertEquals(View.VISIBLE, panel.getVisibility());
        card().getChildAt(0).performClick();
        assertEquals("Reply", pressed.get(0).getText().toString());
    }

    /**
     * #424: a sent "test" is small enough to be taken for an avatar, so the press came back as its whole row, as wide as
     * the chat. The card then lined up with the emoji row in the middle and went to the left edge, away from the message.
     */
    @Test public void aShortMessageOnTheRightKeepsTheCardOnTheRight() {
        host.removeAllViews();
        androidx.recyclerview.widget.RecyclerView list = at(new androidx.recyclerview.widget.RecyclerView(app), 0, 75, 1080, 2274);
        com.facebook.litho.LithoView row = at(new com.facebook.litho.LithoView(app), 0, 380, 1080, 470);
        View test = at(new View(app), 1010, 385, 1057, 420);
        test.setClickable(true);
        row.addView(test);
        list.addView(row);
        host.addView(list);

        FloatingMenu.dress(overlay, host);

        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) card().getLayoutParams();
        assertEquals("Lined up with the message's right edge", 1057 - (int) (FloatingMenu.WIDTH_DP * density), params.leftMargin);
    }

    @Test public void withNoWordOnWhereTheMessageIsTheCardGoesUnderTheEmojiRow() {
        Rect placed = FloatingMenu.place(new Rect(112, 196, 969, 374), null,
            new Rect(0, 75, 1080, 2274), 600, 200, 20, 12);

        assertEquals(394, placed.top);
    }

    /** #403, #407: on Messenger 590 a Litho text bubble may not set View clickable while the avatar beside it does. */
    @Test public void nonClickableTextBubbleBeatsClickableAvatarBesideIt() {
        float s22 = 2.8125f;
        host.removeAllViews();
        View avatar = at(new View(app), 24, 960, 114, 1050);
        avatar.setClickable(true);
        TextView text = at(new TextView(app), 130, 900, 820, 1050);
        text.setText("Hello from 590");
        text.setClickable(false);
        text.setLongClickable(false);
        host.addView(avatar);
        host.addView(text);

        assertSame(text, FloatingMenu.pressed(host, null, new Rect(112, 760, 969, 938), s22));
    }

    /** #407: outgoing non-clickable text/link/forwarded bubbles with no avatar still lift instead of blurring away. */
    @Test public void nonClickableOutgoingLinkOrForwardedBubbleIsFound() {
        float s22 = 2.8125f;
        host.removeAllViews();
        FrameLayout linkCard = at(new FrameLayout(app), 320, 900, 1050, 1180);
        linkCard.setBackgroundColor(0xFF222222);
        TextView preview = at(new TextView(app), 340, 920, 1030, 1160);
        preview.setText("https://example.com");
        linkCard.addView(preview);
        host.addView(linkCard);

        assertSame(linkCard, FloatingMenu.pressed(host, null, new Rect(112, 760, 969, 938), s22));
    }

    /** #407: a flattened Litho RecyclerView row with only a tiny clickable avatar lifts the whole row and aligns card with panel. */
    @Test public void flattenedRecyclerViewRowIsLiftedWhenNoSubLineBubbleExists() {
        float s22 = 2.8125f;
        host.removeAllViews();
        androidx.recyclerview.widget.RecyclerView list = at(new androidx.recyclerview.widget.RecyclerView(app), 0, 75, 1080, 2274);
        com.facebook.litho.LithoView row = at(new com.facebook.litho.LithoView(app), 0, 900, 1080, 1060);
        View avatar = at(new View(app), 24, 960, 114, 1050);
        avatar.setClickable(true);
        row.addView(avatar);
        list.addView(row);
        host.addView(list);

        assertSame(row, FloatingMenu.pressed(host, null, new Rect(112, 760, 969, 938), s22));
        // Full-width row aligns card horizontally using the emoji row's side rather than always left.
        Rect rightPanel = new Rect(400, 760, 1050, 938);
        Rect placed = FloatingMenu.place(rightPanel, new Rect(0, 900, 1080, 1060), new Rect(0, 75, 1080, 2274), 400, 200, 20, 12);
        assertEquals(rightPanel.right - 400, placed.left);
    }

    /** Equal distance tie-break prefers a real message bubble over a tiny clickable forward/avatar icon. */
    @Test public void equalDistanceTiePrefersBubbleOverSmallIcon() {
        float s22 = 2.8125f;
        host.removeAllViews();
        View bubble = bubble(140, 940, 820, 1120);
        View forward = at(new View(app), 840, 940, 920, 1020);
        forward.setClickable(true);
        host.addView(bubble);
        host.addView(forward);

        assertSame(bubble, FloatingMenu.pressed(host, null, new Rect(112, 760, 969, 938), s22));
    }

    /** A non-clickable pressed bubble directly under panel.bottom beats a neighboring clickable message below it. */
    @Test public void nonClickableUnderRowBeatsClickableNeighborBelow() {
        float s22 = 2.8125f;
        host.removeAllViews();
        TextView pressedText = at(new TextView(app), 140, 900, 820, 1000);
        pressedText.setText("Pressed text bubble");
        View neighborPhoto = bubble(140, 1006, 820, 1200);
        host.addView(pressedText);
        host.addView(neighborPhoto);

        assertSame(pressedText, FloatingMenu.pressed(host, null, new Rect(112, 772, 969, 950), s22));
    }

    /** A clickable bubble beats a slightly closer clickable side icon, and a real short text bubble isn't discarded. */
    @Test public void clickableBubbleBeatsCloserIconAndShortTextBubbleStaysPicked() {
        float s22 = 2.8125f;
        host.removeAllViews();
        View bubble = bubble(140, 945, 820, 1120);
        View forward = at(new View(app), 840, 940, 920, 1020);
        forward.setClickable(true);
        host.addView(forward);
        host.addView(bubble);
        assertSame(bubble, FloatingMenu.pressed(host, null, new Rect(112, 760, 969, 938), s22));

        // Short clickable text message ("Hi") inside a RecyclerView is kept rather than lifting the full row.
        host.removeAllViews();
        androidx.recyclerview.widget.RecyclerView list = at(new androidx.recyclerview.widget.RecyclerView(app), 0, 75, 1080, 2274);
        com.facebook.litho.LithoView row = at(new com.facebook.litho.LithoView(app), 0, 900, 1080, 1020);
        TextView hi = at(new TextView(app), 900, 920, 1020, 1000);
        hi.setText("Hi");
        hi.setClickable(true);
        row.addView(hi);
        list.addView(row);
        host.addView(list);
        assertSame(hi, FloatingMenu.pressed(host, null, new Rect(112, 760, 969, 938), s22));
    }

    /** A tall non-clickable multi-message container never beats a single non-clickable bubble inside it. */
    @Test public void multiMessageContainerNeverBeatsSingleBubbleInsideIt() {
        float s22 = 2.8125f;
        host.removeAllViews();
        FrameLayout column = at(new FrameLayout(app), 80, 100, 900, 2100);
        TextView single = at(new TextView(app), 120, 900, 760, 1020);
        single.setText("One message");
        column.addView(single);
        host.addView(column);

        assertSame(single, FloatingMenu.pressed(host, null, new Rect(112, 760, 969, 938), s22));
    }
}
