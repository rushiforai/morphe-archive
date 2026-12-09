package app.hushmessenger.extension;

import android.app.Activity;
import android.app.Application;
import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

/**
 * #180: a photo pasted into a chat goes into that chat's tray the way a pick from the phone's gallery does, instead of
 * being sent on its own. Everything the chat can't take that way is left to Messenger untouched.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
public class PastePhotoTest {
    private static final String AUTHORITY = "com.example.pasted";
    private Application app;

    /** The app a photo is pasted from, which knows each item's type. */
    public static class PastedProvider extends ContentProvider {
        @Override public boolean onCreate() { return true; }
        @Override public String getType(Uri uri) {
            String path = uri.getPath();
            if (path.startsWith("/gif")) return "image/gif";
            if (path.startsWith("/text")) return "text/plain";
            if (path.startsWith("/unknown")) return null;
            if (path.startsWith("/shouting")) return "IMAGE/PNG";
            return "image/jpeg";
        }
        @Override public Cursor query(Uri uri, String[] columns, String selection, String[] arguments, String order) { return null; }
        @Override public Uri insert(Uri uri, ContentValues values) { return null; }
        @Override public int delete(Uri uri, String selection, String[] arguments) { return 0; }
        @Override public int update(Uri uri, ContentValues values, String selection, String[] arguments) { return 0; }
    }

    /** The chat fragment, which takes a photo from another app through its own result handler. */
    public static class Chat {
        final List<int[]> requests = new ArrayList<>();
        final List<Intent> taken = new ArrayList<>();
        public void onActivityResult(int request, int result, Intent data) {
            requests.add(new int[] {request, result});
            taken.add(data);
        }
    }

    /** A chat fragment Messenger's own result handler isn't on, so the paste has nowhere to go. */
    public static class ChatWithoutResults {}

    /** A chat fragment whose result handler throws, as one torn down mid-paste would. */
    public static class RefusingChat {
        public void onActivityResult(int request, int result, Intent data) {
            throw new IllegalStateException("this chat is gone");
        }
    }

    @Before public void reset() {
        app = RuntimeEnvironment.getApplication();
        Settings.initialize(app);
        Settings.preferences.edit().clear().commit();
        Settings.activeAt.clear();
        Settings.hookErrors.clear();
        CrashGuard.resetForTests();
        PastePhoto.resetForTests();
        Robolectric.setupContentProvider(PastedProvider.class, AUTHORITY);
    }

    /**
     * The keyboard's image as Messenger's message box gets it, shaped like androidx's InputContentInfoCompat: the content
     * URI, the types the keyboard declares, and the read grant to ask for.
     */
    public static class KeyboardImage {
        final Uri uri;
        final ClipDescription description;
        int grantsAsked;

        KeyboardImage(Uri uri, String... types) {
            this.uri = uri;
            this.description = new ClipDescription("keyboard", types);
        }

        public Uri getContentUri() { return uri; }
        public ClipDescription getDescription() { return description; }
        public void requestPermission() { grantsAsked++; }
    }

    /** A keyboard image whose grant the keyboard won't give, the way a keyboard that's gone answers. */
    public static class RefusedImage extends KeyboardImage {
        RefusedImage(Uri uri, String... types) {
            super(uri, types);
        }

        @Override public void requestPermission() {
            throw new SecurityException("the keyboard took its grant back");
        }
    }

    /** A chat whose message box holds the focus, as it does while the keyboard types into it. */
    private View focusedChat(Object fragment) {
        View input = openChat(fragment);
        input.setFocusable(true);
        input.setFocusableInTouchMode(true);
        assertTrue(input.requestFocus());
        return input;
    }

    private static void on() {
        Settings.preferences.edit().putBoolean(PastePhoto.KEY, true).commit();
    }

    private static Uri item(String path) {
        return Uri.parse("content://" + AUTHORITY + path);
    }

    private static ClipData clip(Uri... items) {
        ClipData pasted = ClipData.newRawUri("pasted", items[0]);
        for (int i = 1; i < items.length; i++) pasted.addItem(new ClipData.Item(items[i]));
        return pasted;
    }

    /** A chat on screen: its own view with the text input inside it, handed over as the chat opens. */
    private View openChat(Object fragment) {
        FrameLayout root = new FrameLayout(app);
        FrameLayout column = new FrameLayout(app);
        View input = new View(app);
        column.addView(input, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 60));
        root.addView(column);
        PastePhoto.chatShown(fragment, root);
        return input;
    }

    @Test public void aPastedPhotoGoesIntoTheChatItWasPastedIn() {
        on();
        Chat chat = new Chat();
        View input = openChat(chat);
        Uri photo = item("/image/7");
        assertTrue(PastePhoto.pasted(input, clip(photo)));
        assertEquals(1, chat.taken.size());
        assertArrayEquals(new int[] {1112, Activity.RESULT_OK}, chat.requests.get(0));
        Intent one = chat.taken.get(0);
        assertEquals(photo, one.getData());
        assertEquals("image/jpeg", one.getType());
        // The same one-item result a pick from the phone's gallery comes back as, so the chat's tray takes it.
        assertTrue(one.getBooleanExtra(GalleryPicker.ONE_ITEM, false));
        assertTrue(one.getBooleanExtra(GalleryPicker.RESULT_PREPARED, false));
        assertNotEquals(0, one.getFlags() & Intent.FLAG_GRANT_READ_URI_PERMISSION);
        assertNull(one.getClipData());
        assertTrue(Settings.lastActive(PastePhoto.KEY) > 0);
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /** A type in capitals is still a photo, and the chat gets the type the phone gave, not a lowered copy. */
    @Test public void aTypeInCapitalsIsStillAPhoto() {
        on();
        Chat chat = new Chat();
        View input = openChat(chat);
        assertTrue(PastePhoto.pasted(input, clip(item("/shouting/8"))));
        assertEquals("IMAGE/PNG", chat.taken.get(0).getType());
    }

    @Test public void everythingElsePastedIsLeftToMessenger() {
        on();
        Chat chat = new Chat();
        View input = openChat(chat);
        ClipData text = ClipData.newPlainText("pasted", "hello");
        for (ClipData each : new ClipData[] {
            text,
            clip(item("/gif/7")),
            clip(item("/text/7")),
            clip(item("/unknown/7")),
            clip(item("/image/7"), item("/image/8")),
            clip(Uri.parse("file:///sdcard/DCIM/a.jpg")),
            clip(Uri.parse("https://example.com/photo.jpg")),
            null,
        }) assertFalse(String.valueOf(each), PastePhoto.pasted(input, each));
        assertFalse(PastePhoto.pasted(null, clip(item("/image/7"))));
        assertTrue(chat.taken.isEmpty());
        assertTrue(Settings.hookErrors.isEmpty());
    }

    @Test public void aPasteSomewhereElseOrInAChatThatWasntHandedOverStaysMessengers() {
        on();
        Chat chat = new Chat();
        openChat(chat);
        // The same clip, pasted in a view no chat holds.
        assertFalse(PastePhoto.pasted(new View(app), clip(item("/image/7"))));
        assertTrue(chat.taken.isEmpty());

        // A chat that opened before the switch went on isn't remembered, so its paste is Messenger's until it opens again.
        Settings.preferences.edit().clear().commit();
        Chat early = new Chat();
        View input = openChat(early);
        on();
        assertFalse(PastePhoto.pasted(input, clip(item("/image/7"))));
        assertTrue(early.taken.isEmpty());
        assertTrue(PastePhoto.pasted(openChat(early), clip(item("/image/7"))));
        assertEquals(1, early.taken.size());
        assertTrue(Settings.hookErrors.isEmpty());
    }

    @Test public void theSwitchOffAndPauseBothLeaveThePasteAlone() {
        on();
        Chat chat = new Chat();
        View input = openChat(chat);
        Settings.preferences.edit().putBoolean(PastePhoto.KEY, false).commit();
        assertFalse(PastePhoto.pasted(input, clip(item("/image/7"))));
        on();
        Settings.preferences.edit().putBoolean("paused", true).commit();
        assertFalse("Pause leaves it to Messenger", PastePhoto.pasted(input, clip(item("/image/7"))));
        assertTrue(chat.taken.isEmpty());
        assertEquals(0, Settings.lastActive(PastePhoto.KEY));
        assertTrue(Settings.hookErrors.isEmpty());
    }

    /** A chat that can't take the result keeps its own paste, and the control says it's broken instead of eating it. */
    @Test public void aChatThatCantTakeThePhotoLeavesThePasteToMessenger() {
        on();
        View without = openChat(new ChatWithoutResults());
        assertFalse(PastePhoto.pasted(without, clip(item("/image/7"))));
        assertTrue(Settings.hookErrors.containsKey(PastePhoto.KEY));

        Settings.hookErrors.clear();
        View refusing = openChat(new RefusingChat());
        assertFalse(PastePhoto.pasted(refusing, clip(item("/image/7"))));
        assertTrue(Settings.hookErrors.containsKey(PastePhoto.KEY));

        // A chat that can take it still works, with the broken one still remembered.
        Chat chat = new Chat();
        assertTrue(PastePhoto.pasted(openChat(chat), clip(item("/image/7"))));
        assertEquals(1, chat.taken.size());
    }

    @Test public void onlyTheChatsStillOpenAreRememberedAndNeverTwice() {
        on();
        List<Chat> chats = new ArrayList<>();
        List<View> inputs = new ArrayList<>();
        for (int i = 0; i < 9; i++) {
            Chat chat = new Chat();
            chats.add(chat);
            inputs.add(openChat(chat));
        }
        // The ninth chat pushes the first one out, so a paste there goes Messenger's way.
        assertFalse(PastePhoto.pasted(inputs.get(0), clip(item("/image/7"))));
        for (int i = 1; i < 9; i++) assertTrue("chat " + i, PastePhoto.pasted(inputs.get(i), clip(item("/image/7"))));

        // The same chat opened again replaces its old view instead of taking a second place.
        Chat again = chats.get(8);
        View moved = openChat(again);
        assertFalse("The chat's old view is forgotten", PastePhoto.pasted(inputs.get(8), clip(item("/image/7"))));
        assertTrue(PastePhoto.pasted(moved, clip(item("/image/7"))));
        assertEquals(2, again.taken.size());
        assertTrue(Settings.hookErrors.isEmpty());
    }

    @Test public void aChatHandedOverWithNothingIsIgnored() {
        on();
        PastePhoto.chatShown(null, new FrameLayout(app));
        PastePhoto.chatShown(new Chat(), null);
        assertFalse(PastePhoto.pasted(new View(app), clip(item("/image/7"))));
        assertTrue(Settings.hookErrors.isEmpty());
    }

    // #180 on 0.32.0: the Samsung Keyboard's clipboard hands its screenshot to the message box through commitContent, which
    // Messenger's composer gives to its sticker maker and sends at once. The paste route above never sees it.
    @Test public void theKeyboardsImageWaitsInTheChatTheKeyboardTypedIn() {
        on();
        Chat other = new Chat();
        openChat(other);
        Chat chat = new Chat();
        focusedChat(chat);
        openChat(new Chat());
        KeyboardImage screenshot = new KeyboardImage(item("/image/9"), "image/png");
        assertTrue(PastePhoto.keyboardCommitted(screenshot, 1));
        assertEquals(1, chat.taken.size());
        assertTrue("Only the chat holding the focus takes it", other.taken.isEmpty());
        assertArrayEquals(new int[] {1112, Activity.RESULT_OK}, chat.requests.get(0));
        Intent one = chat.taken.get(0);
        assertEquals(screenshot.uri, one.getData());
        assertEquals("The keyboard's own type wins", "image/png", one.getType());
        assertTrue(one.getBooleanExtra(GalleryPicker.ONE_ITEM, false));
        assertEquals("The grant is asked for once, before the chat reads it", 1, screenshot.grantsAsked);
        assertTrue(Settings.lastActive(PastePhoto.KEY) > 0);
        assertTrue(Settings.hookErrors.isEmpty());
    }

    @Test public void theGrantIsOnlyAskedForWhenTheKeyboardOffersOne() {
        on();
        Chat chat = new Chat();
        focusedChat(chat);
        KeyboardImage image = new KeyboardImage(item("/image/9"), "image/jpeg");
        assertTrue(PastePhoto.keyboardCommitted(image, 0));
        assertEquals(1, chat.taken.size());
        assertEquals(0, image.grantsAsked);
    }

    @Test public void withNoChatHoldingTheFocusTheNewestChatOnScreenTakesIt() {
        on();
        Chat hidden = new Chat();
        openChat(hidden);
        Chat shown = new Chat();
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        FrameLayout root = new FrameLayout(activity);
        activity.setContentView(root);
        PastePhoto.chatShown(shown, root);
        assertTrue(PastePhoto.keyboardCommitted(new KeyboardImage(item("/image/9"), "image/png"), 1));
        assertEquals(1, shown.taken.size());
        assertTrue(hidden.taken.isEmpty());
    }

    @Test public void theKeyboardsDeclaredTypeWinsAndTheProvidersFillsIn() {
        assertEquals("image/png", PastePhoto.keyboardType(new ClipDescription("k", new String[] {"image/png"}), "image/jpeg"));
        assertEquals("image/png", PastePhoto.keyboardType(new ClipDescription("k", new String[] {"image/png"}), null));
        assertEquals("image/webp", PastePhoto.keyboardType(new ClipDescription("k", new String[] {"text/plain", "image/webp"}), null));
        assertEquals("IMAGE/PNG", PastePhoto.keyboardType(new ClipDescription("k", new String[] {"IMAGE/PNG"}), null));
        // "image/*" names no format, so the provider's type is used.
        assertEquals("image/jpeg", PastePhoto.keyboardType(new ClipDescription("k", new String[] {"image/*"}), "image/jpeg"));
        assertEquals("image/jpeg", PastePhoto.keyboardType(new ClipDescription("k", new String[] {"application/octet-stream"}), "image/jpeg"));
        assertEquals("image/jpeg", PastePhoto.keyboardType(null, "image/jpeg"));
        // A GIF anywhere, or nothing that's a photo, stays Messenger's.
        assertNull(PastePhoto.keyboardType(new ClipDescription("k", new String[] {"image/gif"}), "image/gif"));
        assertNull(PastePhoto.keyboardType(new ClipDescription("k", new String[] {"image/png"}), "image/gif"));
        assertNull(PastePhoto.keyboardType(new ClipDescription("k", new String[] {"image/gif", "image/png"}), null));
        assertNull(PastePhoto.keyboardType(new ClipDescription("k", new String[] {"image/*"}), null));
        assertNull(PastePhoto.keyboardType(new ClipDescription("k", new String[] {"text/plain"}), "text/plain"));
        assertNull(PastePhoto.keyboardType(null, null));
    }

    @Test public void gifsTextAndAnythingElseFromTheKeyboardStayMessengers() {
        on();
        Chat chat = new Chat();
        focusedChat(chat);
        KeyboardImage[] refused = {
            new KeyboardImage(item("/gif/1"), "image/gif"),
            new KeyboardImage(item("/image/1"), "image/gif"),
            new KeyboardImage(item("/text/1"), "text/plain"),
            new KeyboardImage(item("/unknown/1")),
            new KeyboardImage(Uri.parse("file:///sdcard/1.png"), "image/png"),
            new KeyboardImage(null, "image/png"),
        };
        for (KeyboardImage image : refused) {
            assertFalse(String.valueOf(image.uri), PastePhoto.keyboardCommitted(image, 1));
            assertEquals(String.valueOf(image.uri), 0, image.grantsAsked);
        }
        assertFalse(PastePhoto.keyboardCommitted(null, 1));
        assertTrue(chat.taken.isEmpty());
        assertTrue(Settings.hookErrors.isEmpty());
    }

    @Test public void withNoChatOnScreenTheKeyboardsImageStaysMessengers() {
        on();
        KeyboardImage image = new KeyboardImage(item("/image/9"), "image/png");
        assertFalse(PastePhoto.keyboardCommitted(image, 1));
        Chat closed = new Chat();
        openChat(closed);
        assertFalse("A chat that isn't on screen and doesn't hold the focus isn't the one typed in",
            PastePhoto.keyboardCommitted(image, 1));
        assertTrue(closed.taken.isEmpty());
        assertEquals(0, image.grantsAsked);
        assertTrue(Settings.hookErrors.isEmpty());
    }

    @Test public void offPauseAndSafeModeLeaveTheKeyboardsImageWithoutAskingForTheGrant() {
        for (String state : new String[] {"off", "paused", "safe"}) {
            Settings.preferences.edit().clear().putBoolean(PastePhoto.KEY, !state.equals("off"))
                .putBoolean("paused", state.equals("paused")).putBoolean("safe_mode", state.equals("safe")).commit();
            CrashGuard.resetForTests();
            CrashGuard.onProcessStart(app);
            Chat chat = new Chat();
            focusedChat(chat);
            KeyboardImage image = new KeyboardImage(item("/image/9"), "image/png");
            assertFalse(state, PastePhoto.keyboardCommitted(image, 1));
            assertTrue(state, chat.taken.isEmpty());
            assertEquals(state, 0, image.grantsAsked);
            assertTrue(state, Settings.hookErrors.isEmpty());
        }
    }

    @Test public void aKeyboardObjectOfAnotherShapeOrARefusedGrantIsRecordedAndTheInsertGoesOn() {
        on();
        Chat chat = new Chat();
        focusedChat(chat);
        assertFalse(PastePhoto.keyboardCommitted(new Object(), 1));
        assertTrue(Settings.hookErrorAt(PastePhoto.KEY) > 0);
        Settings.hookErrors.clear();
        assertFalse(PastePhoto.keyboardCommitted(new RefusedImage(item("/image/9"), "image/png"), 1));
        assertTrue(Settings.hookErrorAt(PastePhoto.KEY) > 0);
        assertTrue(chat.taken.isEmpty());
    }
}
