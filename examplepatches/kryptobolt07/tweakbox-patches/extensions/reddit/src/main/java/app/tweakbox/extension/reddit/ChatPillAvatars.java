package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ChatSearchUi.dp;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Reuse bound chat and sender images while switching between a stack and individual pills. */
final class ChatPillAvatars {
    private final Map<String, ChatAvatarView> views = new HashMap<>();

    private final Map<String, String> sources = new HashMap<>();

    private void bind(Context context, Object session, String id, String url, boolean group) {
        String key = (group ? "group:" : "user:") + url;
        if (key.equals(sources.get(id))) return;
        ChatAvatarView avatar = views.computeIfAbsent(id, unused -> ChatPeople.createAvatarView(context));
        ChatPeople.bindAvatar(avatar, session, url, group);
        sources.put(id, key);
    }

    void sync(Context context, Object session, List<ChatSearchIndex.SenderOption> senders, Map<String, ChatPeople.Member> rooms,
              ChatSelections selected, boolean expanded) {
        List<String> visible = new ArrayList<>(selected.ids());
        if (!expanded && visible.size() > 3) visible = visible.subList(visible.size() - 3, visible.size());
        for (String id : new ArrayList<>(views.keySet())) {
            if (!selected.contains(id) || (!expanded && !visible.contains(id))) {
                ChatPeople.cancelImage(views.remove(id));
                sources.remove(id);
            }
        }
        if (visible.isEmpty()) return;
        if (rooms != null) {
            for (String id : visible) {
                ChatPeople.Member room = rooms.get(id);
                if (room != null) bind(context, session, id, room.avatar, room.group);
            }
            return;
        }
        for (ChatSearchIndex.SenderOption sender : senders) {
            if (!selected.contains(sender.id)
                    || (!expanded && !visible.contains(sender.id))) continue;
            bind(context, session, sender.id, sender.avatar, false);
        }
    }

    View take(Context context, ChatSelections selected, String individual) {
        FrameLayout stack = new FrameLayout(context);
        int count = 0;
        for (String id : individual == null ? selected.ids() : Collections.singleton(individual)) {
            ChatAvatarView avatar = views.get(id);
            if (avatar == null) continue;
            if (avatar.getParent() instanceof ViewGroup) ((ViewGroup) avatar.getParent()).removeView(avatar);
            int size = dp(context, 20);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(size, size, Gravity.START | Gravity.CENTER_VERTICAL);
            lp.setMarginStart(dp(context, 11 * count++));
            stack.addView(avatar, lp);
        }
        return count == 0 ? null : stack;
    }

    void clear() {
        for (ChatAvatarView avatar : views.values()) ChatPeople.cancelImage(avatar);
        views.clear();
        sources.clear();
    }
}
