package app.hushmessenger.extension;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipDescription;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;
import android.view.View;
import android.view.ViewParent;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A photo pasted into a chat waits in the chat instead of going out by itself (#180). Messenger hands pasted content to
 * the keyboard's own route, which sends the photo as it is: no preview, no caption, no HD, and the server decides on its
 * own whether it arrives as a photo or as a sticker. Here the paste takes the route a pick from the phone's gallery
 * takes, by handing the chat the same result that pick comes back as, so the photo sits in the chat with Send left to
 * tap. Anything else, text and a GIF from the keyboard included, goes Messenger's way.
 */
public final class PastePhoto {
    static final String KEY = "paste_photo";
    /** How many open chats are remembered. A chat's view tells which chat a paste happened in. */
    private static final int CHATS = 8;
    /** GIFs the keyboard inserts go Messenger's way: it has its own route for them, and they send as GIFs. */
    private static final String GIF = "image/gif";
    private static final String TAG = "HushMessenger";
    /** InputConnectionCompat's flag for a keyboard that hands over a read grant with its image. */
    private static final int GRANT_READ = 1;
    private static final List<Chat> chats = new ArrayList<>();
    /** What the keyboard sent that stayed Messenger's, each said once a run. */
    private static final Set<String> refusals = ConcurrentHashMap.newKeySet();
    /**
     * The keyboard's last image, held so its read grant lasts until the chat sends the photo. The phone takes the grant
     * back once nothing holds the keyboard's object any more.
     */
    private static volatile Object keyboardGrant;

    private PastePhoto() {}

    /** Forgets every chat, what was said and the held grant, for the tests. */
    static void resetForTests() {
        synchronized (chats) {
            chats.clear();
        }
        refusals.clear();
        keyboardGrant = null;
    }

    /** One open chat: the fragment that takes the result, and the view its composer sits in. */
    private static final class Chat {
        final WeakReference<Object> fragment;
        final WeakReference<View> view;

        Chat(Object fragment, View view) {
            this.fragment = new WeakReference<>(fragment);
            this.view = new WeakReference<>(view);
        }
    }

    /**
     * Every chat hands over itself and its view as it opens. A chat opened before the switch went on isn't remembered, so
     * a paste there goes Messenger's way until it's opened again.
     */
    public static void chatShown(Object fragment, View view) {
        try {
            if (fragment == null || view == null || !Settings.wouldUse(KEY)) return;
            synchronized (chats) {
                for (int i = chats.size() - 1; i >= 0; i--) {
                    Chat chat = chats.get(i);
                    Object had = chat.fragment.get();
                    if (had == null || chat.view.get() == null || had == fragment) chats.remove(i);
                }
                chats.add(new Chat(fragment, view));
                while (chats.size() > CHATS) chats.remove(0);
            }
        } catch (RuntimeException error) {
            Settings.hookFailedPrivately(KEY, "Couldn't follow the chat you opened", error);
        }
    }

    /**
     * The chat's text input asks this about every paste before Messenger reads it. True means the photo is already in the
     * chat and Messenger has nothing left to send. One photo the phone can read, pasted in a chat that's open, is all this
     * takes: several items, a GIF, text, a paste somewhere else and the switch off all go back to Messenger.
     */
    public static boolean pasted(View view, ClipData clip) {
        try {
            Context context = Settings.appContext;
            if (view == null || clip == null || context == null || clip.getItemCount() != 1 || !Settings.wouldUse(KEY)) {
                return false;
            }
            Uri item = clip.getItemAt(0).getUri();
            if (item == null || !"content".equals(item.getScheme())) return false;
            String type = context.getContentResolver().getType(item);
            if (type == null) return false;
            String lower = type.toLowerCase(Locale.ROOT);
            if (!lower.startsWith("image/") || lower.startsWith(GIF)) return false;
            Object chat = chatFor(view);
            if (chat == null || !Settings.enabled(KEY)) return false;
            return handOver(chat, GalleryPicker.chatItem(item, type));
        } catch (RuntimeException error) {
            Settings.hookFailed(KEY, "Couldn't put the pasted photo in the chat", error);
            return false;
        }
    }

    /**
     * The keyboard's own image insert (#180), from Messenger's message box before its sticker maker gets it. The Samsung
     * Keyboard's clipboard, and every keyboard's image insert, reaches the box through commitContent with an
     * InputContentInfoCompat: its content URI, the types the keyboard declares and a read grant to ask for when the flags
     * carry it. Messenger turns that into a sticker or sends it at once. True means the photo now waits in the chat the
     * keyboard typed into, the way a gallery pick does, and Messenger has nothing left to send. A GIF, a type that isn't
     * a photo, no open chat with the box in it, a grant the keyboard won't give, the switch off, Pause and safe mode all
     * answer false and the insert goes Messenger's way. Never throws.
     */
    public static boolean keyboardCommitted(Object content, int flags) {
        try {
            Context context = Settings.appContext;
            if (content == null || context == null || !Settings.wouldUse(KEY)) return false;
            Uri item = (Uri) content.getClass().getMethod("getContentUri").invoke(content);
            if (item == null || !"content".equals(item.getScheme())) return false;
            ClipDescription declared = (ClipDescription) content.getClass().getMethod("getDescription").invoke(content);
            String type = keyboardType(declared, context.getContentResolver().getType(item));
            if (type == null) {
                leftToMessenger(types(declared));
                return false;
            }
            Object chat = focusedChat();
            if (chat == null) {
                leftToMessenger("photo with no open chat");
                return false;
            }
            if (!Settings.enabled(KEY)) return false;
            if ((flags & GRANT_READ) != 0) content.getClass().getMethod("requestPermission").invoke(content);
            if (!handOver(chat, GalleryPicker.chatItem(item, type))) return false;
            keyboardGrant = content;
            Log.i(TAG, "paste_photo: the keyboard's photo waits in the chat");
            return true;
        } catch (ReflectiveOperationException | RuntimeException error) {
            Settings.hookFailedPrivately(KEY, "Couldn't put the keyboard's photo in the chat", error);
            return false;
        }
    }

    /**
     * The photo type of the keyboard's insert, or null when it isn't one: the first image type the keyboard declares that
     * names a format, else the type the keyboard's provider gives. A GIF anywhere in either, and anything that isn't an
     * image, is null.
     */
    static String keyboardType(ClipDescription declared, String provided) {
        String type = null;
        if (declared != null) {
            for (int i = 0; i < declared.getMimeTypeCount(); i++) {
                String each = declared.getMimeType(i);
                if (each == null) continue;
                String lower = each.toLowerCase(Locale.ROOT);
                if (lower.startsWith(GIF)) return null;
                if (type == null && lower.startsWith("image/") && !lower.equals("image/*")) type = each;
            }
        }
        if (provided != null) {
            String lower = provided.toLowerCase(Locale.ROOT);
            if (lower.startsWith(GIF)) return null;
            if (type == null && lower.startsWith("image/")) type = provided;
        }
        return type;
    }

    /**
     * The remembered chat whose view holds the focus, the message box the keyboard typed into. With none focused, the
     * newest chat still on screen. Null when no remembered chat is showing.
     */
    private static Object focusedChat() {
        Object shown = null;
        synchronized (chats) {
            for (int i = chats.size() - 1; i >= 0; i--) {
                Chat chat = chats.get(i);
                Object fragment = chat.fragment.get();
                View root = chat.view.get();
                if (fragment == null || root == null) {
                    chats.remove(i);
                    continue;
                }
                if (root.hasFocus()) return fragment;
                if (shown == null && root.isAttachedToWindow() && root.isShown()) shown = fragment;
            }
        }
        return shown;
    }

    /** The types the keyboard declares, joined, without its label. */
    private static String types(ClipDescription declared) {
        if (declared == null || declared.getMimeTypeCount() == 0) return "untyped item";
        StringBuilder all = new StringBuilder();
        for (int i = 0; i < declared.getMimeTypeCount(); i++) all.append(i == 0 ? "" : ",").append(declared.getMimeType(i));
        return all.toString();
    }

    /** Says once per kind what the keyboard sent that stayed Messenger's, so a report shows why. */
    private static void leftToMessenger(String kind) {
        if (refusals.add(kind)) Log.i(TAG, "paste_photo: left the keyboard's " + kind + " to Messenger");
    }

    /** The open chat the pasted view sits in, or null: a paste anywhere else is Messenger's. */
    private static Object chatFor(View pasted) {
        synchronized (chats) {
            for (int i = chats.size() - 1; i >= 0; i--) {
                Chat chat = chats.get(i);
                Object fragment = chat.fragment.get();
                View root = chat.view.get();
                if (fragment == null || root == null) {
                    chats.remove(i);
                    continue;
                }
                if (holds(root, pasted)) return fragment;
            }
        }
        return null;
    }

    /** Whether the chat's view holds the view that was pasted in. */
    private static boolean holds(View root, View pasted) {
        View step = pasted;
        while (step != null) {
            if (step == root) return true;
            ViewParent parent = step.getParent();
            step = parent instanceof View ? (View) parent : null;
        }
        return false;
    }

    /**
     * The chat reads a photo from another app through its own result handler, and that's where the photo goes: the same
     * request, the same result and the same one-item marker a pick from the phone's gallery comes back with. A chat that
     * can't take it leaves the paste to Messenger.
     */
    private static boolean handOver(Object chat, Intent one) {
        try {
            chat.getClass().getMethod("onActivityResult", int.class, int.class, Intent.class)
                .invoke(chat, CameraActivity.EXTERNAL_MEDIA_REQUEST, Activity.RESULT_OK, one);
            return true;
        } catch (ReflectiveOperationException | RuntimeException refused) {
            Settings.hookFailedPrivately(KEY, "Couldn't hand the pasted photo to the chat", refused);
            return false;
        }
    }
}
