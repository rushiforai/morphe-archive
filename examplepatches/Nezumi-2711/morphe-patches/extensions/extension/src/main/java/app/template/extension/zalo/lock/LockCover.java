package app.template.extension.zalo.lock;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * The cover over a locked chat (ALWAYS mode): an opaque full-screen dialog on the chat's activity, so it
 * works for the chat inside Zalo's main activity and for chat heads ({@code ZaloBubbleActivity}) alike, and
 * hides the chat from screenshots and the recents thumbnail. It launches the authentication prompt right
 * away. Success removes the cover; cancelling the prompt, or Back, closes the chat.
 */
final class LockCover {
    private LockCover() { }

    private static final String TAG = "LockCover";
    private static Dialog showing;
    private static String showingFor;

    static void show(Activity activity, String threadId, Runnable closeChat) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        if (showing != null && showing.isShowing() && threadId.equals(showingFor)) return;
        dismiss();
        boolean dark = ZaloUi.isDarkMode(activity);
        boolean vi = ZaloEnv.isVietnamese(Patch.LOCK_CHATS, activity);

        Dialog dialog = new Dialog(activity, android.R.style.Theme_DeviceDefault_NoActionBar);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        boolean[] closed = { false };
        Runnable cancel = () -> {
            if (closed[0]) return;
            closed[0] = true;
            dismiss();
            if (closeChat != null) closeChat.run();
        };

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setBackgroundColor(ZaloUi.surface(activity, dark));
        int pad = ZaloUi.px(activity, 32);
        box.setPadding(pad, pad, pad, pad);
        box.setClickable(true);

        ImageView icon = new ImageView(activity);
        Drawable lock = icon(activity, dark);
        if (lock != null) icon.setImageDrawable(lock);
        box.addView(icon, new LinearLayout.LayoutParams(ZaloUi.px(activity, 56), ZaloUi.px(activity, 56)));

        TextView title = ZaloUi.text(activity, vi ? "Cuộc trò chuyện đã khóa" : "This chat is locked", dark);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleParams.topMargin = ZaloUi.px(activity, 16);
        box.addView(title, titleParams);

        TextView unlock = ZaloUi.button(activity, vi ? "Mở khóa" : "Unlock", true, dark);
        unlock.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams unlockParams = new LinearLayout.LayoutParams(
            ZaloUi.px(activity, 200), ZaloUi.px(activity, 44));
        unlockParams.topMargin = ZaloUi.px(activity, 24);
        box.addView(unlock, unlockParams);
        TextView close = ZaloUi.button(activity, vi ? "Đóng" : "Close", false, dark);
        close.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams closeParams = new LinearLayout.LayoutParams(
            ZaloUi.px(activity, 200), ZaloUi.px(activity, 44));
        closeParams.topMargin = ZaloUi.px(activity, 12);
        box.addView(close, closeParams);

        Runnable prompt = () -> LockAuth.authenticate(activity, ChatLock.title(activity), () -> {
            ChatLock.unlock(threadId);
            dismiss();
        }, cancel);
        unlock.setOnClickListener(view -> prompt.run());
        close.setOnClickListener(view -> cancel.run());
        dialog.setOnCancelListener(d -> cancel.run());

        dialog.setContentView(box);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(ZaloUi.surface(activity, dark)));
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(false);
        try {
            dialog.show();
        } catch (RuntimeException failure) {
            // Cannot cover the chat: fail closed and leave it.
            NezumiLog.w(Patch.LOCK_CHATS, TAG, "cover could not be shown, closing the chat", failure);
            cancel.run();
            return;
        }
        showing = dialog;
        showingFor = threadId;
        prompt.run();
    }

    static void dismiss() {
        Dialog dialog = showing;
        showing = null;
        showingFor = null;
        if (dialog == null) return;
        try {
            if (dialog.isShowing()) dialog.dismiss();
        } catch (RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.LOCK_CHATS, TAG, "cover dismiss failed", failure);
        }
    }

    private static Drawable icon(Context context, boolean dark) {
        int id = context.getResources().getIdentifier("zds_ic_lock_solid_32", "drawable", context.getPackageName());
        if (id == 0) return null;
        try {
            Drawable drawable = context.getDrawable(id);
            if (drawable == null) return null;
            drawable = drawable.mutate();
            drawable.setTintList(ColorStateList.valueOf(ZaloUi.accentColor(dark)));
            return drawable;
        } catch (RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.LOCK_CHATS, TAG, "lock icon unavailable", failure);
            return null;
        }
    }
}
