/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.text.Layout;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.style.URLSpan;
import android.util.SparseArray;
import android.view.View;
import android.view.ViewGroup;
import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.telegram.misc.ScreenshotPeople.Edit;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.PatchFamilyForTests;
import app.hushtelegram.extension.telegram.settings.Settings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executor;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowToast;

/**
 * Hide names and photos (#130): what the saved picture shows of a chat, that the chat's own rows
 * come back as they were whatever happens, and which rows are left out of it.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = {SelectionRedactionTest.Images.class, SelectionRedactionTest.Rows.class, SelectionRedactionTest.Picked.class,
        SelectionRedactionTest.Menu.class}, instrumentedPackages = "app.hushtelegram.extension.telegram.misc")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class SelectionRedactionTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final long SELF = 100;
    private static final int WIDTH = 480, ROW = 200;
    private static final int POLL = 17;

    // What the patch fills in, for the stand-in rows below.

    @Implements(value = SelectionRedaction.class, isInAndroidSdk = false)
    public static class Images {
        @Implementation protected static boolean ofPerson(Object image) { return ((Image) image).person; }
        @Implementation protected static float[] box(Object image) {
            Image drawn = (Image) image;
            return drawn.hidden ? null : new float[] {drawn.at.left, drawn.at.top, drawn.at.width(), drawn.at.height()};
        }
    }

    @Implements(value = SelectionScreenshot.class, isInAndroidSdk = false)
    public static class Rows {
        static View screen;

        @Implementation protected static View fragmentView(Object chat) { return screen; }
        @Implementation protected static Object cellMessage(Object view) { return view instanceof Row ? ((Row) view).message : null; }
    }

    @Implements(value = SelectBetween.class, isInAndroidSdk = false)
    public static class Picked {
        static SparseArray<Object>[] selection;

        @Implementation protected static SparseArray<Object>[] selected(Object chat) { return selection; }
        @Implementation protected static int messageId(Object message) { return ((Message) message).id; }
    }

    @Implements(value = MessageMenu.class, isInAndroidSdk = false)
    public static class Menu {
        @Implementation protected static boolean secret(long dialog) { return false; }
    }

    static final class Message {
        final int id;
        final long sender;
        int type;
        CharSequence text = "";
        Message reply;
        long forwardFrom;
        String forwardName;
        String author;
        boolean preview;
        boolean story;

        Message(int id, long sender, CharSequence text) {
            this.id = id;
            this.sender = sender;
            this.text = text;
        }
    }

    /** What Telegram would say of the messages above. */
    private static final class Answers extends SelectionRedaction.Facts {
        final Map<Long, String> names = new HashMap<>();
        final Set<View> dates = new HashSet<>();

        @Override boolean date(View row) { return dates.contains(row); }
        @Override Object photo(View row) { return ((Row) row).photo; }
        @Override int account(Object message) { return 0; }
        @Override long self(int account) { return SELF; }
        @Override String called(int account, long id) { return names.get(id); }
        @Override int type(Object message) { return ((Message) message).type; }
        @Override boolean mine(Object message) { return ((Message) message).sender == SELF; }
        @Override long sender(Object message) { return ((Message) message).sender; }
        @Override boolean forward(Object message) { return ((Message) message).forwardFrom != 0 || ((Message) message).forwardName != null; }
        @Override long forwardFrom(Object message) { return ((Message) message).forwardFrom; }
        @Override CharSequence forwardName(Object message) { return ((Message) message).forwardName; }
        @Override Object replyTo(Object message) { return ((Message) message).reply; }
        @Override CharSequence replyTitle(Object message) {
            Message reply = ((Message) message).reply;
            return reply == null ? null : names.get(reply.sender);
        }
        @Override CharSequence author(Object message) { return ((Message) message).author; }
        @Override boolean story(Object message) { return ((Message) message).story; }
        @Override boolean preview(Object message) { return ((Message) message).preview; }
        @Override List<CharSequence> texts(Object message) { return Collections.singletonList(((Message) message).text); }
    }

    /** A stand-in for Telegram's image: it asks the hook first, the way the patched one does. */
    static final class Image {
        final Rect at;
        final int color;
        final boolean person;
        boolean hidden;

        Image(Rect at, int color, boolean person) {
            this.at = at;
            this.color = color;
            this.person = person;
        }

        void draw(Canvas canvas) {
            if (SelectionRedaction.photo(this, canvas)) return;
            Paint paint = new Paint();
            paint.setColor(color);
            canvas.drawRect(at, paint);
        }
    }

    /** A message row that lays its lines out ahead of time and draws them from its fields. */
    static final class Row extends View {
        final Message message;
        final int stripe;
        StaticLayout nameLayout;
        final StaticLayout[] forwardedNameLayout = new StaticLayout[2];
        StaticLayout replyNameLayout;
        StaticLayout replyTextLayout;
        StaticLayout textLayout;
        StaticLayout timeLayout;
        Image photo;
        Image forwardPhoto;
        Image picture;
        final List<String> drawn = new ArrayList<>();
        RuntimeException breaks;
        Runnable alsoWhileDrawing;

        Row(Context context, Message message, int stripe) {
            super(context);
            this.message = message;
            this.stripe = stripe;
        }

        List<StaticLayout> layouts() {
            return Arrays.asList(nameLayout, forwardedNameLayout[0], forwardedNameLayout[1], replyNameLayout, replyTextLayout, textLayout, timeLayout);
        }

        @Override protected void onDraw(Canvas canvas) {
            drawn.clear();
            Paint paint = new Paint();
            paint.setColor(stripe);
            canvas.drawRect(0, 0, 4, getHeight(), paint);
            for (Image image : new Image[] {photo, forwardPhoto, picture}) if (image != null) image.draw(canvas);
            int y = 0;
            for (StaticLayout layout : layouts()) {
                if (layout == null) continue;
                drawn.add(layout.getText().toString());
                canvas.save();
                canvas.translate(70, y);
                layout.draw(canvas);
                canvas.restore();
                y += layout.getHeight();
            }
            if (alsoWhileDrawing != null) alsoWhileDrawing.run();
            if (breaks != null) throw breaks;
        }
    }

    /** A view that leaves its children where they're put. */
    private static final class Pane extends ViewGroup {
        Pane(Context context) { super(context); }
        @Override protected void onLayout(boolean changed, int left, int top, int right, int bottom) {}
    }

    private static TextPaint ink(int size) {
        TextPaint paint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        paint.setTextSize(size);
        paint.setColor(Color.BLACK);
        return paint;
    }

    private static StaticLayout laidOut(CharSequence text, TextPaint paint, int width) {
        return StaticLayout.Builder.obtain(text, 0, text.length(), paint, width).setIncludePad(false).build();
    }

    /** A chat screen with rows from top to bottom, each {@link #ROW} high. */
    private final class Chat {
        final Pane root = new Pane(RuntimeEnvironment.getApplication());
        final Pane list = new Pane(RuntimeEnvironment.getApplication());
        final List<Row> rows = new ArrayList<>();
        /** Telegram writes each kind of line with a paint of its own. */
        final TextPaint name = ink(22), forward = ink(20), replyName = ink(20), replyText = ink(20), text = ink(24), time = ink(20);

        Chat() {
            root.addView(list);
        }

        Row add(Message message) {
            return add(message, 0, rows.size() * ROW, WIDTH);
        }

        Row add(Message message, int left, int top, int right) {
            Row row = new Row(root.getContext(), message, 0xFF000000 | (0x123456 * (rows.size() + 1)));
            String sender = answers.names.get(message.sender);
            if (sender != null && message.sender != SELF) row.nameLayout = laidOut(sender, name, 400);
            if (message.forwardFrom != 0 || message.forwardName != null) {
                String from = message.forwardFrom != 0 ? answers.names.get(message.forwardFrom) : message.forwardName;
                row.forwardedNameLayout[0] = laidOut("Forwarded from", forward, 400);
                row.forwardedNameLayout[1] = laidOut(from, forward, 400);
            }
            if (message.reply != null) {
                row.replyNameLayout = laidOut(answers.names.get(message.reply.sender), replyName, 400);
                row.replyTextLayout = laidOut(message.reply.text, replyText, 400);
            }
            row.textLayout = laidOut(message.text, text, 400);
            row.timeLayout = laidOut(message.author == null ? "10:30 PM" : message.author + ", 10:30 PM", time, 400);
            list.addView(row);
            row.layout(left, top, right, top + ROW);
            rows.add(row);
            int bottom = 0;
            for (Row each : rows) bottom = Math.max(bottom, each.getBottom());
            list.layout(0, 0, WIDTH, bottom);
            root.layout(0, 0, WIDTH, bottom);
            return row;
        }

        SelectionRedaction.Shot shoot(Row... picked) throws ReflectiveOperationException {
            Set<Integer> ids = new HashSet<>();
            for (Row row : picked) ids.add(row.message.id);
            return SelectionRedaction.shoot(root, list, ids, new Rect(0, 0, WIDTH, root.getHeight()));
        }

        SelectionRedaction.Shot shootAll() throws ReflectiveOperationException {
            return shoot(rows.toArray(new Row[0]));
        }

        Bitmap plain() {
            Bitmap picture = Bitmap.createBitmap(WIDTH, root.getHeight(), Bitmap.Config.ARGB_8888);
            root.draw(new Canvas(picture));
            return picture;
        }
    }

    private final Answers answers = new Answers();
    private Executor work;
    private MediaArt.Sink sink;

    @Before public void setUp() {
        SelectionRedaction.facts = answers;
        answers.names.put(1L, "Ann Lee");
        answers.names.put(2L, "Bob");
        answers.names.put(SELF, "Matt P");
        work = MediaArt.work;
        sink = MediaArt.sink;
        MediaArt.work = Runnable::run;
    }

    @After public void restore() {
        SelectionRedaction.facts = new SelectionRedaction.Facts();
        MediaArt.work = work;
        MediaArt.sink = sink;
        Rows.screen = null;
        Picked.selection = null;
        PauseForTests.resume();
        Settings.SELECTION_REDACTION.resetToDefault();
        Settings.SELECTION_SCREENSHOT.resetToDefault();
        PatchFamilyForTests.resetCapabilities();
        HookStatus.clear();
        ShadowToast.reset();
    }

    @Test public void everyNameIsALabelInThePictureAndOnePersonKeepsOneNumber() throws Exception {
        Chat chat = new Chat();
        Message asked = new Message(10, 1, "Are you in?");
        chat.add(asked);
        Message answer = new Message(11, 2, "Yes");
        answer.reply = asked;
        Row bob = chat.add(answer);
        Message passed = new Message(12, SELF, "Look");
        passed.forwardFrom = 1;
        Row mine = chat.add(passed);
        Message about = new Message(13, 1, "See?");
        about.reply = passed;
        Row ann = chat.add(about);

        SelectionRedaction.Shot shot = chat.shootAll();
        assertNotNull(shot.picture);
        assertFalse(shot.leftOut);
        assertEquals(Arrays.asList("Person 1", "Are you in?", "10:30 PM"), chat.rows.get(0).drawn);
        assertEquals(Arrays.asList("Person 2", "Person 1", "Are you in?", "Yes", "10:30 PM"), bob.drawn);
        assertEquals(Arrays.asList("Forwarded from", "Person 1", "Look", "10:30 PM"), mine.drawn);
        assertEquals(Arrays.asList("Person 1", "Me", "Look", "See?", "10:30 PM"), ann.drawn);
    }

    @Test public void numbersFollowThePickedMessagesNotWhatElseShows() throws Exception {
        Chat chat = new Chat();
        Row other = chat.add(new Message(10, 1, "First on screen"));
        Row picked = chat.add(new Message(11, 2, "Picked"));
        chat.shoot(picked);
        assertEquals("Person 1", picked.drawn.get(0));
        assertEquals("Person 2", other.drawn.get(0));
    }

    /** Two chats that differ only in who's in them come out as the very same picture. */
    @Test public void nothingInThePictureTellsWhoItWas() throws Exception {
        Bitmap one = whoever("Ann Lee", "Bob", Color.RED, "Call 555-010-0123");
        Bitmap other = whoever("Christopher", "D", Color.BLUE, "Call 555-010-0132");
        assertTrue(one.sameAs(other));
    }

    private Bitmap whoever(String first, String second, int photo, String text) throws Exception {
        answers.names.put(1L, first);
        answers.names.put(2L, second);
        Chat chat = new Chat();
        Message asked = new Message(10, 1, text);
        Row row = chat.add(asked);
        row.photo = new Image(new Rect(10, 10, 60, 60), photo, false);
        Message answer = new Message(11, 2, "Will do");
        answer.reply = asked;
        answer.forwardFrom = 1;
        Row reply = chat.add(answer);
        reply.photo = new Image(new Rect(10, 10, 60, 60), photo, false);
        reply.forwardPhoto = new Image(new Rect(10, 80, 60, 130), photo, true);
        Bitmap shown = chat.plain();
        assertEquals("the chat itself shows the photo", photo, shown.getPixel(35, 35));
        Bitmap picture = chat.shootAll().picture;
        assertEquals("a plain circle", 0xFF9E9E9E, picture.getPixel(35, 35));
        assertNotEquals("with nothing of the photo at its corners", photo, picture.getPixel(12, 12));
        assertEquals("on the forward too", 0xFF9E9E9E, picture.getPixel(35, ROW + 105));
        return picture;
    }

    @Test public void picturesPeopleSentStay() throws Exception {
        Chat chat = new Chat();
        Row row = chat.add(new Message(10, 1, "Look"));
        row.photo = new Image(new Rect(10, 10, 60, 60), Color.RED, false);
        row.photo.hidden = true;
        row.picture = new Image(new Rect(300, 100, 400, 180), Color.GREEN, false);
        Bitmap picture = chat.shootAll().picture;
        assertEquals(Color.GREEN, picture.getPixel(350, 140));
        assertNotEquals("a hidden photo leaves no circle", 0xFF9E9E9E, picture.getPixel(35, 35));
        assertNotEquals(Color.RED, picture.getPixel(35, 35));
    }

    @Test public void anImageDrawnAnywhereElseIsTelegrams() {
        Image photo = new Image(new Rect(0, 0, 10, 10), Color.RED, true);
        assertFalse(SelectionRedaction.photo(photo, new Canvas()));
        assertFalse(SelectionRedaction.photo(photo, null));
    }

    @Test public void theRowsHaveTheirOwnLinesBackAfterwards() throws Exception {
        Chat chat = new Chat();
        Message asked = new Message(10, 1, "Are you in?");
        Message answer = new Message(11, 2, "Yes");
        answer.reply = asked;
        answer.forwardFrom = 1;
        answer.author = "Cy Dee";
        Row row = chat.add(answer);
        List<StaticLayout> before = new ArrayList<>(row.layouts());
        Bitmap shown = chat.plain();
        chat.shootAll();
        assertSameLayouts(before, row.layouts());
        assertTrue("the chat looks as it did", shown.sameAs(chat.plain()));
        assertEquals("Bob", row.nameLayout.getText().toString());
    }

    @Test public void theyDoEvenWhenDrawingFails() {
        Chat chat = new Chat();
        Row row = chat.add(new Message(10, 1, "Hi"));
        Row broken = chat.add(new Message(11, 2, "Oh"));
        broken.breaks = new IllegalStateException("can't draw");
        List<StaticLayout> first = new ArrayList<>(row.layouts()), second = new ArrayList<>(broken.layouts());
        assertThrows(IllegalStateException.class, chat::shootAll);
        assertSameLayouts(first, row.layouts());
        assertSameLayouts(second, broken.layouts());
    }

    private static void assertSameLayouts(List<StaticLayout> before, List<StaticLayout> after) {
        for (int i = 0; i < before.size(); i++) assertSame("line " + i, before.get(i), after.get(i));
    }

    @Test public void aLineTheRowMadeAnewMeanwhileIsKept() throws Exception {
        Chat chat = new Chat();
        Row row = chat.add(new Message(10, 1, "Hi"));
        StaticLayout remade = laidOut("Ann Lee", ink(22), 300);
        row.alsoWhileDrawing = () -> row.nameLayout = remade;
        chat.shootAll();
        assertSame(remade, row.nameLayout);
    }

    @Test public void aRowThatCantBeReadIsCutOutAndSaidSo() throws Exception {
        Chat chat = new Chat();
        chat.add(new Message(10, 1, "Before"));
        Message poll = new Message(11, 2, "Who's in?");
        poll.type = POLL;
        Row unread = chat.add(poll);
        Row last = chat.add(new Message(12, 2, "After"));
        SelectionRedaction.Shot shot = chat.shootAll();
        assertTrue(shot.leftOut);
        assertEquals("its place is gone", 2 * ROW, shot.picture.getHeight());
        assertEquals("the next one moves up", last.stripe, shot.picture.getPixel(1, ROW + 50));
        for (int y = 0; y < 2 * ROW; y++) assertNotEquals("nothing of it at " + y, unread.stripe, shot.picture.getPixel(1, y));
    }

    @Test public void aRowInBetweenThatWasntPickedGoesWithoutAWord() throws Exception {
        Chat chat = new Chat();
        Row first = chat.add(new Message(10, 1, "Before"));
        Row service = chat.add(new Message(11, 2, "Bob joined"));
        service.message.type = 11;
        Row last = chat.add(new Message(12, 2, "After"));
        SelectionRedaction.Shot shot = chat.shoot(first, last);
        assertFalse(shot.leftOut);
        assertEquals(2 * ROW, shot.picture.getHeight());
    }

    @Test public void withNothingReadableThereIsNoPicture() throws Exception {
        Chat chat = new Chat();
        Message poll = new Message(10, 1, "Who's in?");
        poll.type = POLL;
        chat.add(poll);
        SelectionRedaction.Shot shot = chat.shootAll();
        assertNull(shot.picture);
        assertTrue(shot.leftOut);
    }

    @Test public void repliesToStoriesAndPreviewsOfTelegramLinksAreLeftOut() throws Exception {
        Message story = new Message(10, 1, "Nice");
        story.story = true;
        assertLeftOut(story);
        Message link = new Message(11, 1, "See t.me/alice");
        link.preview = true;
        assertLeftOut(link);
        SpannableString hidden = new SpannableString("See this");
        hidden.setSpan(new URLSpan("https://t.me/alice"), 4, 8, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        Message behind = new Message(12, 1, hidden);
        behind.preview = true;
        assertLeftOut(behind);

        Message elsewhere = new Message(13, 1, "See https://example.com");
        elsewhere.preview = true;
        Chat chat = new Chat();
        chat.add(elsewhere);
        assertNotNull("another site's preview stays", chat.shootAll().picture);
        chat = new Chat();
        chat.add(new Message(14, 1, "See t.me/alice"));
        assertNotNull("a link without a preview is covered in place", chat.shootAll().picture);
    }

    private void assertLeftOut(Message message) throws Exception {
        Chat chat = new Chat();
        Row row = chat.add(message);
        assertNull(message.text.toString(), chat.shootAll().picture);
        assertTrue(row.drawn.isEmpty());
    }

    @Test public void anAlbumStaysOrGoesAsAWhole() throws Exception {
        Chat chat = new Chat();
        chat.add(new Message(10, 1, ""), 0, 0, WIDTH / 2);
        Message odd = new Message(11, 1, "");
        odd.type = POLL;
        chat.add(odd, WIDTH / 2, 0, WIDTH);
        chat.add(new Message(12, 2, "After"), 0, ROW, WIDTH);
        SelectionRedaction.Shot shot = chat.shootAll();
        assertTrue(shot.leftOut);
        assertEquals(ROW, shot.picture.getHeight());
    }

    @Test public void aRowAndroidKeepsAPictureOfIsLeftOut() throws Exception {
        Chat chat = new Chat();
        Row row = chat.add(new Message(10, 1, "Hi"));
        row.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        assertNull(chat.shootAll().picture);
    }

    @Test public void aSenderWhoHidesTheirAccountInForwardsGetsANumber() throws Exception {
        Chat chat = new Chat();
        Message passed = new Message(10, 1, "Look");
        passed.forwardName = "Hidden Person";
        Row row = chat.add(passed);
        chat.shootAll();
        assertEquals(Arrays.asList("Person 1", "Forwarded from", "Person 2", "Look", "10:30 PM"), row.drawn);
    }

    /** Someone written in the row's name style that nothing in the message explains still can't be shown. */
    @Test public void aNameNothingExplainsIsSwappedToo() throws Exception {
        Chat chat = new Chat();
        Row row = chat.add(new Message(10, 1, "Hi"));
        row.replyNameLayout = laidOut("Unknown Person", chat.name, 400);
        chat.shootAll();
        assertEquals(Arrays.asList("Person 1", "Person 2", "Hi", "10:30 PM"), row.drawn);
    }

    @Test public void theTimeStaysAtTheRightEdgeBehindASignature() {
        ScreenshotPeople people = new ScreenshotPeople(SELF);
        for (String author : new String[] {"Cy Dee", "Alexandra Constantinopoulos"}) {
            StaticLayout old = laidOut(author + ", 10:30 PM", ink(20), 400);
            Edit edit = new Edit(0, author.length(), people.person(0, author, false));
            StaticLayout made = SelectionRedaction.relabelled(old, Collections.singletonList(edit), true);
            assertTrue(made.getText().toString(), made.getText().toString().matches("Person \\d, 10:30 PM"));
            assertEquals(author, old.getPrimaryHorizontal(old.getText().length()), made.getPrimaryHorizontal(made.getText().length()), 1.5f);
            assertEquals("one line", 1, made.getLineCount());
            assertEquals(old.getLineBaseline(0), made.getLineBaseline(0));
        }
    }

    @Test public void aLabelStandsWhereARightToLeftNameDid() {
        String hebrew = new String(new char[] {0x05D0, 0x05D1, 0x05D2, 0x05D3});
        StaticLayout old = laidOut(hebrew, ink(20), 400);
        assertEquals(-1, old.getParagraphDirection(0));
        Edit edit = new Edit(0, hebrew.length(), new ScreenshotPeople(SELF).person(1, hebrew, false));
        StaticLayout made = SelectionRedaction.relabelled(old, Collections.singletonList(edit), false);
        assertEquals("Person 1", made.getText().toString());
        assertEquals(old.getLineLeft(0), made.getPrimaryHorizontal(0), 1.5f);
    }

    // The button

    @SuppressWarnings("unchecked")
    private int tap(Message... messages) {
        SparseArray<Object> picked = new SparseArray<>();
        for (Message message : messages) picked.put(message.id, message);
        Picked.selection = new SparseArray[] {picked, new SparseArray<>()};
        return SelectionScreenshot.clicked(new Object());
    }

    @Test public void aBuildThatCantHideNamesSaysSoAndSavesNothing() {
        assertFalse(Settings.SELECTION_REDACTION.get());
        Settings.SELECTION_SCREENSHOT.save(true);
        Settings.SELECTION_REDACTION.save(true);
        PatchFamilyForTests.installed(PatchFamily.Capability.SELECT_BETWEEN, PatchFamily.Capability.SELECTION_SCREENSHOT);
        assertEquals("the selection stays", SelectBetween.TAKEN, tap(new Message(10, 1, "Hi")));
        assertEquals("Can't hide the names in these messages", ShadowToast.getTextOfLatestToast());
        // With the switch off, or the build able to, it's only the missing screen that stops it.
        PatchFamilyForTests.installed(PatchFamily.Capability.SELECT_BETWEEN, PatchFamily.Capability.SELECTION_SCREENSHOT,
                PatchFamily.Capability.SELECTION_REDACTION);
        tap(new Message(10, 1, "Hi"));
        assertEquals("Scroll so they're all on screen", ShadowToast.getTextOfLatestToast());
    }

    @Test public void theFileNameSaysTheNamesAreHidden() {
        List<String> saved = new ArrayList<>();
        MediaArt.sink = (context, data, name, mime) -> saved.add(name + " " + mime);
        Chat chat = new Chat();
        Row row = chat.add(new Message(10, 1, "Hi"));
        Message poll = new Message(11, 1, "Who's in?");
        poll.type = POLL;
        chat.add(poll);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            controller.get().setContentView(chat.root);
            Rows.screen = chat.root;
            SelectionScreenshot.capture(new Object(), new HashSet<>(Arrays.asList(10)));
            assertTrue(saved.toString(), saved.get(0).matches("Telegram_\\d{8}_\\d{6}\\.png image/png"));
            assertEquals("Ann Lee", row.drawn.get(0));

            Settings.SELECTION_REDACTION.save(true);
            PatchFamilyForTests.installed(PatchFamily.Capability.SELECTION_SCREENSHOT, PatchFamily.Capability.SELECTION_REDACTION);
            SelectionScreenshot.capture(new Object(), new HashSet<>(Arrays.asList(10)));
            assertTrue(saved.toString(), saved.get(1).matches("Telegram_\\d{8}_\\d{6}-redacted\\.png image/png"));
            assertEquals("Person 1", row.drawn.get(0));
            assertEquals("Screenshot saved to Pictures", ShadowToast.getTextOfLatestToast());

            SelectionScreenshot.capture(new Object(), new HashSet<>(Arrays.asList(10, 11)));
            assertEquals(3, saved.size());
            assertEquals("Some messages were left out", ShadowToast.getTextOfLatestToast());

            SelectionScreenshot.capture(new Object(), new HashSet<>(Arrays.asList(11)));
            assertEquals("nothing to show, nothing saved", 3, saved.size());
            assertEquals("Can't hide the names in these messages", ShadowToast.getTextOfLatestToast());
        }
    }
}
