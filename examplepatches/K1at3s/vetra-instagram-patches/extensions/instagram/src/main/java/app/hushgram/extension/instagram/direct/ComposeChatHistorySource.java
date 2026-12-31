/* Copyright 2026 Vetra contributors */
package app.hushgram.extension.instagram.direct;

import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;

import java.util.Collections;
import java.util.List;
import java.util.Locale;

import app.hushgram.extension.instagram.settings.FamilyNames;
import app.hushgram.extension.shared.diagnostics.HookStatus;

/** Reads the rows and scrolls the LazyColumn used by Instagram 459's Compose chat. */
final class ComposeChatHistorySource implements ChatPager.Source {
    private static final String HOST = "direct_thread_lazy_column_host";
    private static final String LOOKUP_TAG = "direct_thread_row_anchor_lookup";
    private static final String MESSAGE_KEY = "DIRECT_THREAD_MESSAGE_LIST:DIRECT_THREAD_MESSAGE_ROW:";

    private final View host;
    private final Object anchors;
    private List<ChatHistory.Entry> entries = Collections.emptyList();
    private int indexOffset;

    private ComposeChatHistorySource(View host, Object anchors) {
        this.host = host;
        this.anchors = anchors;
    }

    static ComposeChatHistorySource find(View root) {
        View host = ChatPager.nearest(root, HOST);
        int tag = MessagesLock.id(root.getContext(), LOOKUP_TAG);
        if (host == null || !host.isShown() || tag == 0) return null;
        Object anchors = host.getTag(tag);
        return anchors != null && anchors.getClass().getName().equals("X.04ZY")
                ? new ComposeChatHistorySource(host, anchors) : null;
    }

    @Override public int count() {
        return messages().size();
    }

    @Override public List<ChatHistory.Entry> entries() {
        List<?> rows = messages();
        entries = ChatHistory.read(rows, rows.size(), ChatHistory.LIVE);
        return entries;
    }

    private List<?> messages() {
        try {
            Object itemProvider = field(anchors, "A01");
            return asList(field(itemProvider, "A01"));
        } catch (ReflectiveOperationException e) {
            HookStatus.threw(FamilyNames.CHAT_HISTORY, "Compose message rows", e);
            return Collections.emptyList();
        }
    }

    @Override public void toOldest() {
        scrollTo(oldestAtStart() ? 0 : count() - 1);
    }

    @Override public void toNewest() {
        scrollTo(oldestAtStart() ? count() - 1 : 0);
    }

    private boolean oldestAtStart() {
        return entries.size() > 1 && entries.get(0).position < entries.get(entries.size() - 1).position;
    }

    @Override public int end() {
        if (hasVisibleSpinner(host)) return ChatPager.END_LOADING;
        try {
            Object state = field(anchors, "A00");
            if (state == null) return ChatPager.END_NONE;
            Object layout = state.getClass().getMethod("A03").invoke(state);
            for (Object item : asList(field(layout, "A0E"))) {
                Object key = field(item, "A0F");
                if (key == null) continue;
                String name = key.toString().toUpperCase(Locale.ROOT);
                if (name.contains("LOAD") || name.contains("SHIMMER")
                        || name.contains("SPINNER") || name.contains("PROGRESS")) {
                    return ChatPager.END_LOADING;
                }
            }
        } catch (ReflectiveOperationException ignored) {
        }
        return ChatPager.END_NONE;
    }

    @Override public boolean atOldest() {
        if (entries.isEmpty() || end() != ChatPager.END_NONE) return false;
        try {
            Object state = field(anchors, "A00");
            if (state == null) return false;
            if (oldestAtStart()) {
                int firstIdx = (int) state.getClass().getMethod("A01").invoke(state);
                int firstOffset = (int) state.getClass().getMethod("A02").invoke(state);
                return firstIdx == 0 && firstOffset == 0;
            }
            Object layout = state.getClass().getMethod("A03").invoke(state);
            List<?> visible = asList(field(layout, "A0E"));
            if (visible.isEmpty()) return false;
            Object itemProvider = field(anchors, "A01");
            List<?> keys = asList(field(itemProvider, "A00"));
            if (keys.isEmpty()) return false;
            updateIndexOffset(state);
            Object last = visible.get(visible.size() - 1);
            int lastIdx = (int) last.getClass().getMethod("getIndex").invoke(last);
            return lastIdx >= keys.size() + indexOffset - 1;
        } catch (ReflectiveOperationException ignored) {
            return false;
        }
    }

    private static boolean hasVisibleSpinner(View view) {
        if (view == null || !view.isShown()) return false;
        if (view instanceof ProgressBar) return true;
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                if (hasVisibleSpinner(group.getChildAt(i))) return true;
            }
        }
        return false;
    }

    @Override public void scrollTo(int position) {
        if (position < 0) return;
        try {
            Object state = field(anchors, "A00");
            if (state == null) return;
            updateIndexOffset(state);
            state.getClass().getMethod("A06", int.class, int.class)
                    .invoke(state, Math.max(0, position + indexOffset), 0);
        } catch (ReflectiveOperationException e) {
            HookStatus.threw(FamilyNames.CHAT_HISTORY, "Compose history scroll", e);
        }
    }

    /** Compose can insert items ahead of Instagram's rows, so match a visible row by its key. */
    private void updateIndexOffset(Object state) {
        try {
            Object layout = state.getClass().getMethod("A03").invoke(state);
            List<?> visible = asList(field(layout, "A0E"));
            Object itemProvider = field(anchors, "A01");
            List<?> keys = asList(field(itemProvider, "A00"));
            for (Object item : visible) {
                Object key = field(item, "A0F");
                if (!(key instanceof String messageKey) || !messageKey.startsWith(MESSAGE_KEY)) continue;
                int position = keys.indexOf(messageKey.substring(MESSAGE_KEY.length()));
                if (position < 0) continue;
                int index = (int) item.getClass().getMethod("getIndex").invoke(item);
                indexOffset = index - position;
                return;
            }
        } catch (ReflectiveOperationException e) {
            HookStatus.threw(FamilyNames.CHAT_HISTORY, "Compose row indexes", e);
        }
    }

    private static Object field(Object owner, String name) throws ReflectiveOperationException {
        return owner == null ? null : owner.getClass().getField(name).get(owner);
    }

    private static List<?> asList(Object value) {
        return value instanceof List<?> list ? list : Collections.emptyList();
    }
}
