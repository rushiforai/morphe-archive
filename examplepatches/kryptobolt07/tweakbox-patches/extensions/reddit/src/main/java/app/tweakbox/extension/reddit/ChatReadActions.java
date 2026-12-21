package app.tweakbox.extension.reddit;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import kotlin.jvm.functions.Function0;

/** Local reminders and confirmed receipt labels inside Reddit's existing Compose surfaces. */
public final class ChatReadActions {
    private static WeakReference<Object> sheet = new WeakReference<>(null);
    private static WeakReference<Object> session = new WeakReference<>(null);
    private static SharedPreferences marks;
    private static Object changes;
    private static int version;
    private static volatile Room active;

    private ChatReadActions() {}

    private static final class Room {
        final Object session;
        final String id, me;
        final boolean group;
        final View button;
        final Runnable refresh = this::load;
        Map<String, ChatReceipts.Readers> seen = Collections.emptyMap();
        String marker;
        boolean attempted, dispatched;

        Room(ChatSearch.Snapshot snapshot, View view) {
            session = snapshot.session;
            id = snapshot.roomId;
            me = ChatCache.safeCurrentUserId(session);
            group = snapshot.group;
            button = view;
        }

        void load() {
            if (this != active || !ExtraFeatures.search()) return;
            ChatReceipts.request(session, id, me, next -> {
                if (this != active || !ExtraFeatures.search()) return;
                if (seen.isEmpty() && next.isEmpty()) return;
                seen = next;
                changed();
            });
        }
    }

    static void account(Object next, Context context) {
        if (next == null || session.get() == next) return;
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
        account(snapshot.session, button.getContext());
        if (marks == null || session.get() != snapshot.session) return;
        Room current = active;
        if (current == null || current.button != button || !current.id.equals(snapshot.roomId)) {
            active = current = new Room(snapshot, button);
            current.load();
            if (!explicit) current.marker = marks.getString(current.id, null);
            changed();
        }
        Room room = current;
        if (explicit) room.marker = null;
        if (room.marker == null || room.attempted || snapshot.messages.isEmpty()) return;
        room.attempted = true;
        button.post(() -> {
            if (active != room || room.marker == null || !button.isAttachedToWindow()
                    || !ExtraFeatures.search() || !room.marker.equals(marks.getString(room.id, null))) return;
            if (!ChatSearch.scrollTo(snapshot, room.marker)) {
                room.attempted = false;
                return;
            }
            room.dispatched = true;
            ChatSearch.follow(room.id, room.marker, ChatJump.BELOW);
            reached(room, snapshot);
        });
    }

    static void ready(ChatSearch.Snapshot snapshot) {
        if (active != null && active.dispatched && active.id.equals(snapshot.roomId)
                && active.session == snapshot.session) reached(active, snapshot);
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
            ChatReceipts.cancel(active.refresh);
            active = null;
        }
    }

    public static void received(String roomId) {
        Room room = active;
        if (room == null || !room.id.equals(roomId) || !ExtraFeatures.search()) return;
        try {
            ChatReceipts.schedule(room.refresh);
        } catch (RuntimeException failure) {
            ChatSearch.logFailure("Could not schedule receipt update", failure);
        }
    }

    public static void sheet(Object screen) {
        if (ExtraFeatures.search()) sheet = new WeakReference<>(screen);
    }

    public static void insert(List<Object> actions, Object message) {
        if (!ExtraFeatures.search()) return;
        try {
            Room room = active;
            Object screen = sheet.get();
            if (room == null || screen == null || marks == null) return;
            ChatSearchIndex.VisibleEvent row = ChatSearchIndex.readMessage(message, room.id);
            if (row == null || row.redacted || row.id == null || !row.id.startsWith("$")) return;
            boolean clear = row.id.equals(marks.getString(room.id, null));
            Context context = room.button.getContext();
            int icon = ChatSearchUi.icon(context, clear ? "icon_mark_read" : "icon_message");
            int label = ChatSearchUi.string(context, clear ? "unread_clear" : "unread_action");
            actions.add(Math.min(1, actions.size()), action(icon, label, () -> {
                try {
                    if (room != active || screen != sheet.get() || !ExtraFeatures.search()) return null;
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

    public static boolean unread(Object chat, boolean original) {
        if (original || !ExtraFeatures.search()) return original;
        try {
            observe();
            return marks != null && marks.contains(roomId(chat));
        } catch (RuntimeException failure) {
            ChatSearch.logFailure("Could not display unread indicator", failure);
            return original;
        }
    }

    public static void before(Object message, Object composer) {
        if (!ExtraFeatures.search()) return;
        try {
            observe();
            Room room = active;
            if (room != null && room.marker != null && room.marker.equals(ChatSearchHighlight.eventId(message)))
                divider(composer);
        } catch (RuntimeException failure) {
            ChatSearch.logFailure("Could not display local unread divider", failure);
        }
    }

    public static void footer(Object message, Object composer) {
        Room room = active;
        if (room == null || room.seen.isEmpty() || !ExtraFeatures.search()) return;
        try {
            ChatReceipts.Readers readers = room.seen.get(ChatSearchHighlight.eventId(message));
            if (readers != null) ChatReaderRow.render(composer, room.session, room.group, readers);
        } catch (RuntimeException failure) {
            ChatSearch.logFailure("Could not display chat read position", failure);
        }
    }

    private static void divider(Object composer) { throw new IllegalStateException(); }
    private static Object action(int icon, int label, Function0<Object> callback) { throw new IllegalStateException(); }
    private static void dismiss(Object screen) { throw new IllegalStateException(); }
    private static String roomId(Object chat) { throw new IllegalStateException(); }
}
