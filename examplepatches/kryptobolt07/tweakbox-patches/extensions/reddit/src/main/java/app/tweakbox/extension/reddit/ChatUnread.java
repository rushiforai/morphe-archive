package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ChatSearchUi.dp;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;

import java.util.HashSet;
import java.util.Set;
import kotlin.jvm.functions.Function1;

/** One definition of unread for the native chat list, search rows and global search scope. */
final class ChatUnread {
    static final int WIDTH = 4;
    private static final int HEIGHT = 44;

    private ChatUnread() {}

    /** Search worker only. No timeline loads or per-room requests. */
    static Set<String> snapshot(Object session, SharedPreferences local) {
        Set<String> ids = new HashSet<>();
        if (local != null) ids.addAll(local.getAll().keySet());
        try (Cursor cursor = ChatCache.readSession(session,
                "SELECT roomId FROM room_summary WHERE isCountedInUnread=1")) {
            while (cursor != null && cursor.moveToNext()) ids.add(cursor.getString(0));
        } catch (RuntimeException failure) {
            ChatSearch.logFailure("Could not read chat badges", failure);
        }
        return ids;
    }

    static View stripe(Context context) {
        View view = new View(context);
        GradientDrawable bar = new GradientDrawable();
        bar.setColor(ChatSearchUi.accent(context));
        // Flush with the screen edge: square on the outer side, rounded on the side facing the row.
        float round = dp(context, WIDTH);
        boolean rtl = context.getResources().getConfiguration().getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        float start = rtl ? round : 0f, end = rtl ? 0f : round;
        bar.setCornerRadii(new float[]{start, start, end, end, end, end, start, start});
        view.setBackground(bar);
        view.setContentDescription(context.getString(ChatSearchUi.string(context, "status_unread")));
        view.setLayoutParams(new ViewGroup.LayoutParams(dp(context, WIDTH), dp(context, HEIGHT)));
        return view;
    }

    private static final Function1<Context, View> CREATE = new Function1<Context, View>() {
        @Override public View invoke(Context context) { return stripe(context); }
    };
    private static final Function1<View, Void> KEEP = new Function1<View, Void>() {
        @Override public Void invoke(View view) { return null; }
    };

    static void render(Object composer) {
        ChatSearch.renderAndroidView(CREATE, KEEP, composer);
    }
}
