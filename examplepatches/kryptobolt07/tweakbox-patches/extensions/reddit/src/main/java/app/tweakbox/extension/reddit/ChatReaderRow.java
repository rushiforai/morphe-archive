package app.tweakbox.extension.reddit;

import android.content.Context;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

import static app.tweakbox.extension.reddit.ChatSearchUi.*;

/** Lightweight receipt at the end of a message. Never splits a run of messages by the same sender. */
final class ChatReaderRow extends LinearLayout {
    private final TextView label;
    private ChatReceipts.Readers current;

    private ChatReaderRow(Context context) {
        super(context);
        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER_VERTICAL | Gravity.END);
        setPaddingRelative(dp(context, 16), dp(context, 2), dp(context, 16), dp(context, 2));
        label = text(context, "Meta");
        label.setTextColor(color(context, "rdt_meta_text_color"));
        addView(label);
    }

    static void render(Object composer, Object session, boolean group, ChatReceipts.Readers readers) {
        ChatSearch.renderFullWidthAndroidView(ChatReaderRow::new, view -> {
            ((ChatReaderRow) view).bind(session, group, readers);
            return null;
        }, composer);
    }

    private void bind(Object session, boolean group, ChatReceipts.Readers readers) {
        if (current == readers) return;
        current = readers;
        while (getChildCount() > 1) {
            ChatPeople.cancelImage((ChatAvatarView) getChildAt(1));
            removeViewAt(1);
        }
        Context context = getContext();
        int count = readers.people.size();
        label.setText(group || count > 1 ? context.getString(string(context, "seen_group"), count)
                : context.getString(string(context, "seen")));
        ChatCache cache = ChatSearch.HOME_STATE.directory.snapshot;
        if (!group || cache == null || !ChatSearch.HOME_STATE.owns(session)) return;
        for (String id : readers.people) {
            String url = ChatCache.lookupUserAvatar(cache.userAvatars, id);
            if (url == null || url.isEmpty()) continue;
            ChatAvatarView avatar = ChatPeople.createAvatarView(context);
            int size = dp(context, 18);
            LayoutParams params = new LayoutParams(size, size);
            params.setMarginStart(dp(context, getChildCount() == 1 ? 6 : -5));
            addView(avatar, params);
            ChatPeople.bindAvatar(avatar, session, url, false);
            if (getChildCount() == 4) break;
        }
    }
}
