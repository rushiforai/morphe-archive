package app.tweakbox.extension.reddit;

import android.os.Handler;
import android.widget.ListView;

import java.util.ArrayList;
import java.util.List;

/** Chats that rest on screen show their last message. Chats that only scroll past ask for nothing. */
final class ChatSearchGlance {
    interface Host {
        /** The screen is closing, navigating or still loading. */
        boolean paused();

        ListView list();

        ChatSearchRows rows();
    }

    private static final long GLANCE_MS = 250;

    private final Handler ui;
    private final ChatDirectory directory;
    private final boolean global;
    private final Host host;
    private final Runnable glance = this::glance;

    ChatSearchGlance(Handler ui, ChatDirectory directory, boolean global, Host host) {
        this.ui = ui;
        this.directory = directory;
        this.global = global;
        this.host = host;
    }

    void soon() {
        if (!global) return;
        ui.removeCallbacks(glance);
        ui.postDelayed(glance, GLANCE_MS);
    }

    private void glance() {
        ListView list = host.list();
        if (host.paused() || !list.isShown()) return;
        ChatSearchRows rows = host.rows();
        List<String> visible = new ArrayList<>();
        int last = Math.min(list.getLastVisiblePosition(), rows.getCount() - 1);
        for (int i = Math.max(0, list.getFirstVisiblePosition()); i <= last; i++) {
            ChatSearchRows.Item item = rows.getItem(i);
            if (item.type == ChatSearchRows.TYPE_PERSON && item.person.readable) visible.add(item.person.id);
        }
        directory.glance(visible);
    }
}
