package app.template.extension.zalo.chat;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.inputmethod.InputMethodManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * "Read-only": a switch in a chat's options that puts a line with an unlock button in place of its message box.
 *
 * <p>The box is only hidden, so the unsent text stays in it, and everything that does not use the box (reactions,
 * calls, notification replies, auto-replies, scheduled messages) works as before. Zalo's chat screen and mini chat
 * use the same input bar.
 */
@SuppressWarnings("unused")
public final class ReadOnlyChat {
    private ReadOnlyChat() { }

    private static final String TAG = "ReadOnlyChat";
    /** ChatInfo row id; native ids stay below 100, 0x4e7a..0x4e85 are taken by the other Nezumi rows. */
    private static final int ROW_ID = 0x4e86;
    private static final int TYPE_DISBANDED_GROUP = 6;
    /** ChatInputBar's mode while it shows the message box; the others show the photo row or why chatting is off. */
    private static final int MODE_INPUT = 0;

    /** Input bars on screen or kept by Zalo, to update when the switch changes. Main thread only. */
    private static final Set<View> BARS = Collections.newSetFromMap(new WeakHashMap<>());

    // ==================== the switch ====================

    static String key(String account, String chatId) {
        return NezumiPrefs.READ_ONLY_CHAT + (account == null ? "" : account) + ":" + chatId;
    }

    private static boolean isReadOnly(Context context, String chatId) {
        if (context == null || chatId == null || chatId.isEmpty()) return false;
        return NezumiPrefs.of(context).getBoolean(key(ZaloEnv.currentAccount(Patch.READ_ONLY_CHATS), chatId), false);
    }

    private static void setReadOnly(Context context, String chatId, boolean readOnly) {
        String key = key(ZaloEnv.currentAccount(Patch.READ_ONLY_CHATS), chatId);
        SharedPreferences.Editor editor = NezumiPrefs.of(context).edit();
        if (readOnly) editor.putBoolean(key, true);
        else editor.remove(key);
        editor.apply();
        for (View bar : BARS) bar.requestLayout();
    }

    /** Called through the shared ChatInfo rows registry when the patch is applied. */
    public static void registerChatInfoRows() {
        ChatInfoRows.register(new ChatInfoRows.Feature() {
            @Override
            public Patch patch() {
                return Patch.READ_ONLY_CHATS;
            }

            @Override
            public int[] ids() {
                return new int[] { ROW_ID };
            }

            @Override
            public void addRows(ChatInfoRows.Chat chat, List<ChatInfoRows.Row> rows) {
                Context context = ZaloEnv.appContext(Patch.READ_ONLY_CHATS);
                if (context == null || chat.type == TYPE_DISBANDED_GROUP) return;
                boolean vi = ZaloEnv.isVietnamese(Patch.READ_ONLY_CHATS, context);
                String pkg = context.getPackageName();
                int icon = context.getResources().getIdentifier("zds_ic_lock_message_line_24", "drawable", pkg);
                int tint = icon == 0 ? 0 : context.getResources().getIdentifier("TextColor2", "attr", pkg);
                rows.add(new ChatInfoRows.Row(ROW_ID, icon, tint, vi ? "Chỉ đọc" : "Read-only",
                    vi ? "Khóa ô nhập để tránh gửi nhầm" : "Locks the message box against sending by mistake",
                    isReadOnly(context, chat.uid)));
            }

            @Override
            public boolean onClick(int id, ChatInfoRows.Chat chat) {
                Context context = ZaloEnv.appContext(Patch.READ_ONLY_CHATS);
                if (context == null) return false;
                setReadOnly(context, chat.uid, !isReadOnly(context, chat.uid));
                return true;
            }
        });
    }

    // ==================== the input bar ====================

    /**
     * Start of {@code ChatInputBar.onMeasure}: {@code mode} is what the bar shows and {@code chatId} its chat. Zalo
     * shows the message box again from several places and animations, and each of them asks for a new layout.
     */
    public static void beforeMeasure(FrameLayout bar, int mode, String chatId) {
        try {
            BARS.add(bar);
            Line line = lineOf(bar);
            boolean readOnly = isReadOnly(bar.getContext(), chatId);
            if (!readOnly && line == null) return;
            if (line == null) {
                ViewGroup box = messageBox(bar);
                if (box == null) {
                    NezumiLog.w(Patch.READ_ONLY_CHATS, TAG, "message box not found, leaving the chat writable");
                    return;
                }
                line = new Line(bar.getContext(), bar, box, chatId);
                bar.addView(line, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }
            line.update(readOnly, mode == MODE_INPUT);
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.READ_ONLY_CHATS, TAG, "read-only line failed", failure);
        }
    }

    private static Line lineOf(ViewGroup bar) {
        for (int index = bar.getChildCount() - 1; index >= 0; index--) {
            if (bar.getChildAt(index) instanceof Line) return (Line) bar.getChildAt(index);
        }
        return null;
    }

    /** The child of the bar that holds the text field and its buttons. */
    private static ViewGroup messageBox(ViewGroup bar) {
        Context context = bar.getContext();
        View view = bar.findViewById(
            context.getResources().getIdentifier("chatinput_text", "id", context.getPackageName()));
        while (view != null) {
            ViewParent parent = view.getParent();
            if (parent == bar) return view instanceof ViewGroup ? (ViewGroup) view : null;
            view = parent instanceof View ? (View) parent : null;
        }
        return null;
    }

    private static final class Line extends LinearLayout {
        private final ViewGroup box;
        private final int focusability;
        private boolean readOnly;

        Line(Context context, View bar, ViewGroup box, String chatId) {
            super(context);
            this.box = box;
            focusability = box.getDescendantFocusability();
            boolean vi = ZaloEnv.isVietnamese(Patch.READ_ONLY_CHATS, context);
            boolean dark = ZaloUi.isDarkMode(context, bar);
            setGravity(Gravity.CENTER_VERTICAL);
            setPadding(ZaloUi.px(context, 16), ZaloUi.px(context, 6), ZaloUi.px(context, 12), ZaloUi.px(context, 6));
            setMinimumHeight(bar.getMinimumHeight());
            setVisibility(GONE);
            TextView label = ZaloUi.text(context, vi ? "Chỉ đọc" : "Read-only", dark);
            label.setTextColor(ZaloUi.secondaryText(dark));
            addView(label, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1));
            TextView unlock = ZaloUi.button(context, vi ? "Mở khóa" : "Unlock", false, dark);
            unlock.setOnClickListener(view -> setReadOnly(context, chatId, false));
            addView(unlock);
        }

        void update(boolean readOnly, boolean inputMode) {
            boolean changed = this.readOnly != readOnly;
            this.readOnly = readOnly;
            if (changed) {
                // Zalo asks for the keyboard when a message is swiped to reply.
                box.setDescendantFocusability(readOnly ? FOCUS_BLOCK_DESCENDANTS : focusability);
                if (readOnly) {
                    ((InputMethodManager) getContext().getSystemService(Context.INPUT_METHOD_SERVICE))
                        .hideSoftInputFromWindow(box.getWindowToken(), 0);
                }
            }
            show(this, readOnly && inputMode);
            if (inputMode && (readOnly || changed)) show(box, !readOnly);
        }

        private static void show(View view, boolean visible) {
            int visibility = visible ? VISIBLE : GONE;
            if (view.getVisibility() != visibility) view.setVisibility(visibility);
        }
    }
}
