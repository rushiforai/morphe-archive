package app.zaxor.extension.zalo.chat;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Per-conversation accidental-send guard. When a conversation is marked protected (via Chat Info
 * or Conversation long-press menu), tapping Send pops a 1-tap confirmation dialog before actually
 * dispatching the message, with an optional 60-second temporary unlock for rapid replies.
 */
public final class ConfirmSendGuard {
    private static final String TAG = "ConfirmSendGuard";
    public static final int MENU_ITEM_ID = 0x5A585347; // "ZXSG"
    public static final int CHAT_INFO_ROW_ID = 0x4e80;
    public static final long TEMP_UNLOCK_MS = 60_000L;

    private static final ThreadLocal<Boolean> BYPASS_ONCE = new ThreadLocal<>();
    private static final Map<String, Long> TEMP_UNLOCKED_UNTIL = new ConcurrentHashMap<>();

    private ConfirmSendGuard() { }

    public static String bakedSendMethodName() { return "u7"; }
    public static String bakedConvIdMethodName() { return "g2"; }
    public static String bakedViewFieldName() { return "a"; }
    public static String bakedComposerTextMethod() { return "v8"; }

    private static String accountSuffix() {
        String acct = ZaloEnv.currentAccount(Patch.CONFIRM_SEND_GUARD);
        return (acct == null || acct.isEmpty()) ? "default" : acct;
    }

    private static String prefsKey() {
        return ZaxorPrefs.SEND_GUARD_CHAT_IDS + accountSuffix();
    }

    private static String unlockKey(String convId) {
        return accountSuffix() + ":" + convId;
    }

    public static Set<String> guardedChats(Context context) {
        if (context == null) return Collections.emptySet();
        Set<String> stored = ZaxorPrefs.of(context).getStringSet(prefsKey(), null);
        return stored == null ? Collections.emptySet() : new HashSet<>(stored);
    }

    public static boolean isChatGuarded(Context context, String convId) {
        if (context == null || convId == null || convId.isEmpty()) return false;
        return guardedChats(context).contains(convId);
    }

    public static boolean toggleChatGuarded(Context context, String convId) {
        if (context == null || convId == null || convId.isEmpty()) return false;
        Set<String> set = new HashSet<>(guardedChats(context));
        boolean added;
        if (set.contains(convId)) {
            set.remove(convId);
            TEMP_UNLOCKED_UNTIL.remove(unlockKey(convId));
            added = false;
        } else {
            set.add(convId);
            added = true;
        }
        ZaxorPrefs.of(context).edit().putStringSet(prefsKey(), set).apply();
        return added;
    }

    public static void clearAll(Context context) {
        TEMP_UNLOCKED_UNTIL.clear();
        if (context == null) return;
        ZaxorPrefs.of(context).edit().remove(prefsKey()).apply();
    }

    /** Pure decision helper for unit tests. */
    public static boolean shouldPromptConfirmation(boolean guarded, boolean bypassOnce, long unlockedUntilMs, long nowMs) {
        if (!guarded || bypassOnce) return false;
        return unlockedUntilMs <= 0L || nowMs >= unlockedUntilMs;
    }

    /** Hooked at entry of {@code ChatPresenter.u7()V}. Returns true when intercepted for confirmation. */
    public static boolean interceptSend(Object presenter) {
        if (presenter == null) return false;
        if (Boolean.TRUE.equals(BYPASS_ONCE.get())) return false;
        try {
            Context appContext = ZaloEnv.appContext(Patch.CONFIRM_SEND_GUARD);
            String convId = extractConvId(presenter);
            if (convId == null || convId.isEmpty()) return false;
            boolean guarded = isChatGuarded(appContext, convId);
            Long untilObj = TEMP_UNLOCKED_UNTIL.get(unlockKey(convId));
            long until = untilObj != null ? untilObj : 0L;
            if (!shouldPromptConfirmation(guarded, false, until, SystemClock.elapsedRealtime())) {
                return false;
            }
            Activity activity = ZaloEnv.topActivity(appContext);
            if (activity == null) return false;
            String preview = extractComposerText(presenter);
            if (preview != null && preview.trim().isEmpty()) {
                // Empty composer (e.g., voice hold / no text): don't block empty clicks.
                return false;
            }
            Hits.confirmSendGuard();
            showConfirmDialog(activity, presenter, convId, preview);
            return true;
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CONFIRM_SEND_GUARD, TAG, "interceptSend failed", failure);
            return false;
        }
    }

    private static void showConfirmDialog(Activity activity, Object presenter, String convId, String preview) {
        boolean darkMode = ZaloUi.isDarkMode(activity,
            activity.getWindow() == null ? null : activity.getWindow().getDecorView());
        boolean vi = ZaloEnv.isVietnamese(Patch.CONFIRM_SEND_GUARD, activity);
        String snippet = (preview == null || preview.trim().isEmpty())
            ? ""
            : (preview.trim().length() > 100 ? preview.trim().substring(0, 100) + "…" : preview.trim());
        String msg = (vi
            ? "Đoạn chat này đang bật Chốt chống gửi nhầm.\n\nNội dung: \"" + snippet + "\"\n\nBạn có chắc chắn muốn gửi?"
            : "This conversation has Accidental Send Guard active.\n\nMessage: \"" + snippet + "\"\n\nSend anyway?");

        // Custom dialog where Back press, outside tap, and Cancel are strict NO-OPs (never sends!).
        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(ZaloUi.px(activity, 20), ZaloUi.px(activity, 18),
            ZaloUi.px(activity, 20), ZaloUi.px(activity, 14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(ZaloUi.dialogColor(activity, darkMode));
        bg.setCornerRadius(ZaloUi.px(activity, 16));
        box.setBackground(bg);

        TextView title = ZaloUi.text(activity, vi ? "Xác nhận gửi tin nhắn?" : "Confirm sending message?", darkMode);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        box.addView(title);

        TextView body = ZaloUi.text(activity, msg, darkMode);
        body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        body.setTextColor(ZaloUi.secondaryText(darkMode));
        body.setPadding(0, ZaloUi.px(activity, 8), 0, ZaloUi.px(activity, 14));
        box.addView(body);

        addDialogButton(activity, box, darkMode, vi ? "Gửi tin nhắn này" : "Send this message",
            ZaloUi.accentColor(darkMode), () -> {
                dialog.dismiss();
                invokeOriginalSend(presenter);
            });
        addDialogButton(activity, box, darkMode, vi ? "Mở khóa 60 giây & Gửi" : "Unlock 60s & Send",
            ZaloUi.primaryText(activity, darkMode), () -> {
                dialog.dismiss();
                TEMP_UNLOCKED_UNTIL.put(unlockKey(convId), SystemClock.elapsedRealtime() + TEMP_UNLOCK_MS);
                invokeOriginalSend(presenter);
            });
        addDialogButton(activity, box, darkMode, vi ? "Hủy (không gửi)" : "Cancel (do not send)",
            0xFFE53935, dialog::dismiss);

        dialog.setContentView(box);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            int width = (int) (activity.getResources().getDisplayMetrics().widthPixels * 0.88f);
            dialog.getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();
    }

    private static void addDialogButton(Activity activity, LinearLayout parent, boolean darkMode,
            String label, int color, Runnable action) {
        TextView btn = new TextView(activity);
        btn.setText(label);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setTextColor(color);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(ZaloUi.px(activity, 14), ZaloUi.px(activity, 11),
            ZaloUi.px(activity, 14), ZaloUi.px(activity, 11));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(darkMode ? 0xFF20252E : 0xFFF2F4F8);
        bg.setCornerRadius(ZaloUi.px(activity, 10));
        btn.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = ZaloUi.px(activity, 8);
        btn.setOnClickListener(v -> action.run());
        parent.addView(btn, lp);
    }

    /** Opens a management sheet in Zaxor Settings listing protected chats with 1-tap unguard. */
    public static void showGuardedChatsDialog(Context context, boolean darkMode, boolean vi, Runnable onChanged) {
        Activity activity = ZaloEnv.topActivity(context);
        if (activity == null) return;
        Dialog page = ZaloUi.page(activity, vi ? "Hội thoại đang bật chốt gửi" : "Protected chats (Send guard)", darkMode);
        LinearLayout list = page.findViewById(android.R.id.content).findViewWithTag("zaxor-list");
        Runnable[] render = new Runnable[1];
        render[0] = () -> {
            list.removeAllViews();
            Set<String> ids = guardedChats(activity);
            if (ids.isEmpty()) {
                TextView empty = ZaloUi.text(activity,
                    vi ? "Chưa có hội thoại nào bật chốt chống gửi nhầm.\nMở Tùy chọn (⋮) trong nhóm/người cần bảo vệ hoặc nhấn giữ hội thoại để bật."
                        : "No protected chats yet.\nOpen any chat's Options or long-press a conversation to enable Confirm before send.",
                    darkMode);
                empty.setTextColor(ZaloUi.secondaryText(darkMode));
                empty.setPadding(ZaloUi.px(activity, 20), ZaloUi.px(activity, 24),
                    ZaloUi.px(activity, 20), ZaloUi.px(activity, 24));
                list.addView(empty);
                return;
            }
            for (String cid : ids) {
                LinearLayout card = new LinearLayout(activity);
                card.setOrientation(LinearLayout.HORIZONTAL);
                card.setGravity(Gravity.CENTER_VERTICAL);
                card.setPadding(ZaloUi.px(activity, 14), ZaloUi.px(activity, 12),
                    ZaloUi.px(activity, 14), ZaloUi.px(activity, 12));
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(darkMode ? 0xFF1D2026 : 0xFFF7F8FA);
                bg.setCornerRadius(ZaloUi.px(activity, 12));
                card.setBackground(bg);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.setMargins(ZaloUi.px(activity, 16), ZaloUi.px(activity, 5),
                    ZaloUi.px(activity, 16), ZaloUi.px(activity, 5));

                TextView label = ZaloUi.text(activity, cid, darkMode);
                label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                label.setTypeface(Typeface.DEFAULT_BOLD);
                card.addView(label, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                TextView remove = new TextView(activity);
                remove.setText(vi ? "Gỡ chốt" : "Remove");
                remove.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                remove.setTypeface(Typeface.DEFAULT_BOLD);
                remove.setTextColor(0xFFE53935);
                remove.setPadding(ZaloUi.px(activity, 10), ZaloUi.px(activity, 6),
                    ZaloUi.px(activity, 4), ZaloUi.px(activity, 6));
                remove.setOnClickListener(v -> {
                    toggleChatGuarded(activity, cid);
                    render[0].run();
                    if (onChanged != null) onChanged.run();
                });
                card.addView(remove);
                list.addView(card, lp);
            }
        };
        if (onChanged != null) page.setOnDismissListener(d -> onChanged.run());
        render[0].run();
        page.show();
        if (page.getWindow() != null) {
            page.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }
    }

    private static void invokeOriginalSend(Object presenter) {
        BYPASS_ONCE.set(Boolean.TRUE);
        try {
            Method m = findNoArgMethod(presenter.getClass(), bakedSendMethodName());
            if (m != null) m.invoke(presenter);
        } catch (Throwable failure) {
            ZaxorLog.e(Patch.CONFIRM_SEND_GUARD, TAG, "re-dispatch send failed", failure);
        } finally {
            BYPASS_ONCE.remove();
        }
    }

    private static String extractConvId(Object presenter) {
        try {
            Method m = findNoArgMethod(presenter.getClass(), bakedConvIdMethodName());
            if (m == null) return null;
            Object val = m.invoke(presenter);
            return val instanceof String ? (String) val : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String extractComposerText(Object presenter) {
        try {
            Field viewField = findField(presenter.getClass(), bakedViewFieldName());
            if (viewField == null) return null;
            Object view = viewField.get(presenter);
            if (view == null) return null;
            Method m = findNoArgMethod(view.getClass(), bakedComposerTextMethod());
            if (m == null) return null;
            Object txt = m.invoke(view);
            return txt instanceof String ? (String) txt : null;
        } catch (Throwable ignored) { }
        return null;
    }

    private static Method findNoArgMethod(Class<?> cls, String name) {
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Method m = c.getDeclaredMethod(name);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) { }
        }
        return null;
    }

    private static Field findField(Class<?> cls, String name) {
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) { }
        }
        return null;
    }

    public static void registerConversationMenu() {
        ConversationMenuRegistry.register(new ConversationMenuRegistry.Contributor() {
            @Override
            public void appendItems(List<Object> items, Object menuView, Context context, String convId, Object row) {
                try {
                    boolean vi = ZaloEnv.isVietnamese(Patch.CONFIRM_SEND_GUARD, context);
                    boolean guarded = isChatGuarded(context, convId);
                    Drawable icon = ZaloUi.zdsIcon(context, "shield", ZaloUi.isDarkMode(context, null));
                    String title = guarded
                        ? (vi ? "Tắt chốt chống gửi nhầm" : "Disable send confirmation guard")
                        : (vi ? "Bật chốt chống gửi nhầm" : "Protect against accidental send");
                    items.add(ConversationMenuRegistry.createItem(menuView, MENU_ITEM_ID, icon, title));
                } catch (Exception failure) {
                    ZaxorLog.swallowedOnce(Patch.CONFIRM_SEND_GUARD, TAG, "append conv menu failed", failure);
                }
            }

            @Override
            public boolean handleClick(int itemId, Object menuView, Context context, String convId, Object row) {
                if (itemId != MENU_ITEM_ID) return false;
                if (context != null) {
                    boolean added = toggleChatGuarded(context, convId);
                    boolean vi = ZaloEnv.isVietnamese(Patch.CONFIRM_SEND_GUARD, context);
                    Toast.makeText(context,
                        added
                            ? (vi ? "Đã bật chốt chống gửi nhầm cho hội thoại này" : "Accidental send guard enabled")
                            : (vi ? "Đã tắt chốt chống gửi nhầm" : "Accidental send guard disabled"),
                        Toast.LENGTH_SHORT).show();
                }
                return true;
            }
        });
    }

    public static void registerChatInfoRows() {
        ChatInfoRows.register(new ChatInfoRows.Feature() {
            @Override public Patch patch() { return Patch.CONFIRM_SEND_GUARD; }
            @Override public int[] ids() { return new int[] { CHAT_INFO_ROW_ID }; }

            @Override
            public void addRows(ChatInfoRows.Chat chat, List<ChatInfoRows.Row> rows) {
                Context context = ZaloEnv.appContext(Patch.CONFIRM_SEND_GUARD);
                if (context == null) return;
                boolean vi = ZaloEnv.isVietnamese(Patch.CONFIRM_SEND_GUARD, context);
                boolean guarded = isChatGuarded(context, chat.uid);
                String pkg = context.getPackageName();
                int icon = MessageMenuRegistry.resolveDrawableId(context, "zds_ic_shield_line_24", "zds_ic_lock_line_24");
                int tint = icon == 0 ? 0 : context.getResources().getIdentifier("TextColor2", "attr", pkg);
                rows.add(new ChatInfoRows.Row(CHAT_INFO_ROW_ID, icon, tint,
                    vi ? "Chốt chống gửi nhầm (X0R)" : "Confirm before send (X0R)",
                    vi ? "Hỏi xác nhận trước khi gửi tin nhắn vào đoạn chat này"
                        : "Ask confirmation before sending messages to this chat",
                    guarded));
            }

            @Override
            public boolean onClick(int id, ChatInfoRows.Chat chat) {
                Context context = ZaloEnv.appContext(Patch.CONFIRM_SEND_GUARD);
                if (context != null) toggleChatGuarded(context, chat.uid);
                return true;
            }
        });
    }
}
