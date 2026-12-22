package app.tweakbox.extension.reddit;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.List;
import kotlin.jvm.functions.Function0;

/** Local unread reminders, NEW divider, and leading unread stripe inside Reddit's existing Compose surfaces. */
public final class ChatReadActions {
    private static WeakReference<Object> sheet = new WeakReference<>(null);
    private static WeakReference<Object> session = new WeakReference<>(null);
    private static SharedPreferences marks;
    private static Object changes;
    private static int version;
    private static volatile Room active;

    private ChatReadActions() {}

    static boolean anyEnabled() {
        return ExtraFeatures.chatUnread();
    }

    private static final class Room {
        final Object session;
        final String id;
        final View button;
        String marker;
        boolean attempted, dispatched;

        Room(ChatSearch.Snapshot snapshot, View view) {
            session = snapshot.session;
            id = snapshot.roomId;
            button = view;
        }
    }

    static void account(Object next, Context context) {
        if (next == null || context == null || session.get() == next) return;
        active = null;
        marks = null;
        String user = ChatCache.safeCurrentUserId(next);
        if (user == null || user.isEmpty()) return;
        String key = ArchiveStore.digest(user);
        if (key == null) return;
        marks = context.getSharedPreferences("tweakbox_unread_" + key, Context.MODE_PRIVATE);
        session = new WeakReference<>(next);
        changed();
    }

    private static void changed() {
        if (changes != null) ChatSearchHighlight.publish(changes, ++version);
    }

    private static void observe() {
        if (changes == null) changes = ChatSearchHighlight.create(version);
        ChatSearchHighlight.observe(changes);
    }

    static void bind(ChatSearch.Snapshot snapshot, View button, boolean explicit) {
        if (!anyEnabled()) {
            Room previous = active;
            if (previous != null) {
                boolean hadState = previous.marker != null;
                previous.marker = null;
                active = null;
                if (hadState) changed();
            }
            return;
        }
        Context context = button != null ? button.getContext() : AppContext.get();
        if (context == null) return;
        account(snapshot.session, context);
        if (marks == null || session.get() != snapshot.session) return;
        Room current = active;
        if (current == null || current.button != button || !current.id.equals(snapshot.roomId)) {
            active = current = new Room(snapshot, button);
            if (!explicit) current.marker = marks.getString(current.id, null);
            changed();
        }
        Room room = current;
        if (explicit) room.marker = null;
        if (room.marker == null || room.attempted || snapshot.messages.isEmpty()) return;
        room.attempted = true;
        Runnable jump = () -> {
            if (active != room || room.marker == null
                    || (button != null && !button.isAttachedToWindow())
                    || !ExtraFeatures.chatUnread()
                    || !room.marker.equals(marks.getString(room.id, null))) return;
            if (!ChatSearch.scrollTo(snapshot, room.marker)) {
                room.attempted = false;
                return;
            }
            room.dispatched = true;
            ChatSearch.follow(room.id, room.marker, ChatJump.BELOW);
            reached(room, snapshot);
        };
        if (button != null) button.post(jump);
        else new Handler(Looper.getMainLooper()).post(jump);
    }

    static void ready(ChatSearch.Snapshot snapshot) {
        Room room = active;
        if (room != null && room.dispatched && room.id.equals(snapshot.roomId) && room.session == snapshot.session) {
            reached(room, snapshot);
        }
    }

    private static void reached(Room room, ChatSearch.Snapshot snapshot) {
        if (room.marker == null || !room.marker.equals(marks.getString(room.id, null))) return;
        for (Object item : snapshot.messages) {
            ChatSearchIndex.VisibleEvent event = ChatSearchIndex.readMessage(item, room.id);
            if (event != null && room.marker.equals(event.id)) {
                room.dispatched = false;
                marks.edit().remove(room.id).apply();
                changed();
                return;
            }
        }
    }

    static void detach(View view) {
        if (active != null && active.button == view) {
            active = null;
        }
    }

    static void leaveRoom() {
        Room room = active;
        if (room != null && room.button == null) {
            active = null;
        }
    }

    public static void sheet(Object screen) {
        if (ExtraFeatures.chatUnread()) sheet = new WeakReference<>(screen);
    }

    public static void insert(List<Object> actions, Object message) {
        if (!ExtraFeatures.chatUnread()) return;
        try {
            Room room = active;
            Object screen = sheet.get();
            if (room == null || screen == null || marks == null) return;
            ChatSearchIndex.VisibleEvent row = ChatSearchIndex.readMessage(message, room.id);
            if (row == null || row.redacted || row.id == null || !row.id.startsWith("$")) return;
            boolean clear = row.id.equals(marks.getString(room.id, null));
            Context context = room.button != null ? room.button.getContext() : AppContext.get();
            if (context == null) return;
            int icon = ChatSearchUi.icon(context, clear ? "icon_mark_read" : "icon_message");
            int label = ChatSearchUi.string(context, clear ? "unread_clear" : "unread_action");
            actions.add(Math.min(1, actions.size()), action(icon, label, () -> {
                try {
                    if (room != active || screen != sheet.get() || !ExtraFeatures.chatUnread()) return null;
                    room.marker = null;
                    marks.edit().putString(room.id, clear ? null : row.id).apply();
                    changed();
                    dismiss(screen);
                    if (!clear) Toast.makeText(context, ChatSearchUi.string(context, "unread_note"), Toast.LENGTH_SHORT).show();
                } catch (RuntimeException failure) {
                    ChatSearch.logFailure("Could not update local unread marker", failure);
                }
                return null;
            }));
        } catch (RuntimeException failure) {
            ChatSearch.logFailure("Could not bind unread action", failure);
        }
    }

    private static boolean counted(Object chat) { throw new IllegalStateException(); }

    /** Reddit's trailing dot, for chats it counts as unread and, by choice, chats marked unread here. */
    public static boolean trailing(Object chat, boolean original) {
        if (!ExtraFeatures.chatUnread()) return original;
        try {
            observe();
            return ChatUnreadStyle.dot(ChatUnreadStyle.mark(), original || marked(chat));
        } catch (RuntimeException failure) {
            ChatSearch.logFailure("Could not display unread dot", failure);
            return original;
        }
    }

    /** Reddit's bold name and preview, for unread chats and chats marked unread here, or for none. */
    public static boolean bold(Object chat, boolean original) {
        if (!ExtraFeatures.chatUnread()) return original;
        try {
            observe();
            return ChatUnreadStyle.bold(ChatUnreadStyle.bold(), original || marked(chat));
        } catch (RuntimeException failure) {
            ChatSearch.logFailure("Could not display unread weight", failure);
            return original;
        }
    }

    private static boolean marked(Object chat) {
        SharedPreferences store = marks;
        return store != null && store.contains(roomId(chat));
    }

    /** The host row inserts 5 dp between children. Borrow that and the stripe from avatar padding. */
    public static float leading(Object chat, Object composer, float padding) {
        if (!ExtraFeatures.chatUnread()) return padding;
        try {
            observe();
            if (ChatUnreadStyle.bar(ChatUnreadStyle.mark(), counted(chat) || marked(chat))) {
                ChatUnread.render(composer);
                return padding - ChatUnread.WIDTH - 5;
            }
        } catch (RuntimeException failure) {
            ChatSearch.logFailure("Could not display unread indicator", failure);
        }
        return padding;
    }

    static SharedPreferences reminders(Object owner) {
        return ExtraFeatures.chatUnread() && session.get() == owner ? marks : null;
    }

    public static void before(Object message, Object composer) {
        if (!ExtraFeatures.chatUnread()) return;
        try {
            observe();
            Room room = active;
            if (room != null && room.marker != null && room.marker.equals(ChatSearchHighlight.eventId(message)))
                divider(composer);
        } catch (RuntimeException failure) {
            ChatSearch.logFailure("Could not display local unread divider", failure);
        }
    }

    private static void divider(Object composer) { throw new IllegalStateException(); }
    private static Object action(int icon, int label, Function0<Object> callback) { throw new IllegalStateException(); }
    private static void dismiss(Object screen) { throw new IllegalStateException(); }
    private static String roomId(Object chat) { throw new IllegalStateException(); }
}
