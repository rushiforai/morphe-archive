package app.aqua.extension.facebook.interaction;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

import app.aqua.extension.facebook.browser.FacebookExternalBrowser;
import app.aqua.extension.facebook.settings.FacebookPrefs;
import app.aqua.extension.facebook.shared.FacebookEnv;
import app.aqua.extension.facebook.shared.FacebookUi;

/**
 * Touch-level UX enhancements hooked into FbFragmentActivity.dispatchTouchEvent():
 * 1. Anti-Stalk Accident: intercepts taps on Like / Add Friend / Follow / Poke / Call controls
 *    and asks for confirmation before dispatching the click.
 * 2. Copy Everything: long-press any post, comment, or profile bio text to open a clean
 *    selectable copy sheet (even where Facebook disables text selection).
 */
@SuppressWarnings("unused")
public final class FacebookInteractions {
    private static final String TAG = "AquaFbInteract";
    private static final long LONG_PRESS_DELAY_MS = 560L;
    private static final long BYPASS_WINDOW_MS = 700L;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static volatile long bypassAntiStalkUntilMs;
    private static float downX;
    private static float downY;
    private static long downTimeMs;
    private static boolean movedBeyondSlop;
    private static boolean copySheetTriggered;
    private static Runnable pendingLongPress;
    private static WeakReference<Activity> activeTouchActivity = new WeakReference<>(null);

    private FacebookInteractions() { }

    /**
     * Hooked at the start of FbFragmentActivity.dispatchTouchEvent(MotionEvent).
     * Return true to consume the touch event (e.g. when showing Anti-Stalk confirm or Copy sheet).
     */
    public static boolean onDispatchTouchEvent(Activity activity, MotionEvent event) {
        if (activity == null || event == null) return false;
        try {
            boolean antiStalk = FacebookPrefs.bool(
                activity,
                FacebookPrefs.ANTI_STALK_CONFIRM,
                FacebookPrefs.DEFAULT_ANTI_STALK_CONFIRM
            );
            boolean copyEverything = FacebookPrefs.bool(
                activity,
                FacebookPrefs.COPY_EVERYTHING,
                FacebookPrefs.DEFAULT_COPY_EVERYTHING
            );
            if (!antiStalk && !copyEverything) return false;

            int action = event.getActionMasked();
            float rawX = event.getRawX();
            float rawY = event.getRawY();
            int slop = ViewConfiguration.get(activity).getScaledTouchSlop();

            if (action == MotionEvent.ACTION_DOWN) {
                cancelPendingLongPress();
                downX = rawX;
                downY = rawY;
                downTimeMs = SystemClock.uptimeMillis();
                movedBeyondSlop = false;
                copySheetTriggered = false;
                activeTouchActivity = new WeakReference<>(activity);

                if (copyEverything) {
                    scheduleCopyLongPress(activity, rawX, rawY);
                }
                return false;
            }

            if (action == MotionEvent.ACTION_MOVE) {
                if (Math.hypot(rawX - downX, rawY - downY) > slop * 1.25f) {
                    movedBeyondSlop = true;
                    cancelPendingLongPress();
                }
                return copySheetTriggered;
            }

            if (action == MotionEvent.ACTION_CANCEL) {
                cancelPendingLongPress();
                return false;
            }

            if (action == MotionEvent.ACTION_UP) {
                cancelPendingLongPress();
                if (copySheetTriggered) {
                    copySheetTriggered = false;
                    return true;
                }
                if (antiStalk && !movedBeyondSlop && SystemClock.uptimeMillis() > bypassAntiStalkUntilMs) {
                    long pressDuration = SystemClock.uptimeMillis() - downTimeMs;
                    if (pressDuration < 420L) {
                        String guardedAction = detectGuardedAction(activity, rawX, rawY);
                        if (guardedAction != null) {
                            // Cancel original press in Facebook's view hierarchy.
                            MotionEvent cancel = MotionEvent.obtain(event);
                            cancel.setAction(MotionEvent.ACTION_CANCEL);
                            bypassAntiStalkUntilMs = SystemClock.uptimeMillis() + 100L;
                            try {
                                activity.dispatchTouchEvent(cancel);
                            } finally {
                                cancel.recycle();
                                bypassAntiStalkUntilMs = 0L;
                            }
                            showAntiStalkConfirm(activity, guardedAction, rawX, rawY);
                            return true;
                        }
                    }
                }
            }
        } catch (Throwable failure) {
            Log.d(TAG, "Touch hook ignored", failure);
        }
        return false;
    }

    private static void cancelPendingLongPress() {
        Runnable r = pendingLongPress;
        if (r != null) {
            MAIN.removeCallbacks(r);
            pendingLongPress = null;
        }
    }

    private static void scheduleCopyLongPress(Activity activity, float rawX, float rawY) {
        final float x = rawX;
        final float y = rawY;
        Runnable task = () -> {
            pendingLongPress = null;
            Activity host = activeTouchActivity.get();
            if (host == null || host != activity || host.isFinishing() || host.isDestroyed() || movedBeyondSlop) {
                return;
            }
            View hit = findDeepestViewAt(host.getWindow().getDecorView(), x, y);
            if (hit == null || isExcludedFromCopy(hit)) return;
            String extracted = extractReadableText(hit);
            if (extracted == null || extracted.length() < 4) return;
            copySheetTriggered = true;
            // Send ACTION_CANCEL to dismiss Facebook's touch highlight.
            long now = SystemClock.uptimeMillis();
            MotionEvent cancel = MotionEvent.obtain(now, now, MotionEvent.ACTION_CANCEL, x, y, 0);
            try {
                host.dispatchTouchEvent(cancel);
            } finally {
                cancel.recycle();
            }
            showCopyTextSheet(host, extracted);
        };
        pendingLongPress = task;
        MAIN.postDelayed(task, LONG_PRESS_DELAY_MS);
    }

    private static boolean isExcludedFromCopy(View view) {
        View cur = view;
        int depth = 0;
        while (cur != null && depth++ < 8) {
            if (cur instanceof EditText) return true;
            String cls = cur.getClass().getName();
            if (cls.contains("TabBarContainerLayout") || cls.contains("TabBar")) return true;
            CharSequence tag = cur.getTag() instanceof CharSequence ? (CharSequence) cur.getTag() : null;
            if (tag != null && tag.toString().startsWith("aqua_")) return true;
            cur = cur.getParent() instanceof View ? (View) cur.getParent() : null;
        }
        return false;
    }

    private static String extractReadableText(View hit) {
        Set<String> parts = new LinkedHashSet<>();
        collectTextFromView(hit, parts);
        if (parts.isEmpty() && hit.getParent() instanceof View) {
            View parent = (View) hit.getParent();
            collectTextFromView(parent, parts);
            if (parts.isEmpty() && parent instanceof ViewGroup && ((ViewGroup) parent).getChildCount() <= 8) {
                collectSubtreeText((ViewGroup) parent, parts, 0);
            }
        }
        if (parts.isEmpty()) return null;
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (sb.length() > 0) sb.append("\n\n");
            sb.append(p);
        }
        String result = sb.toString().trim();
        if (isShortUiLabel(result)) return null;
        return result;
    }

    private static void collectTextFromView(View view, Set<String> out) {
        if (view == null || view.getVisibility() != View.VISIBLE) return;
        if (view instanceof TextView) {
            CharSequence t = ((TextView) view).getText();
            addCandidate(t, out);
        }
        CharSequence desc = view.getContentDescription();
        addCandidate(desc, out);
    }

    private static void collectSubtreeText(ViewGroup group, Set<String> out, int depth) {
        if (depth > 3 || out.size() >= 6) return;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            collectTextFromView(child, out);
            if (child instanceof ViewGroup) {
                collectSubtreeText((ViewGroup) child, out, depth + 1);
            }
        }
    }

    private static void addCandidate(CharSequence cs, Set<String> out) {
        if (cs == null) return;
        String s = cs.toString().trim();
        if (s.length() < 4 || isShortUiLabel(s)) return;
        out.add(s);
    }

    private static boolean isShortUiLabel(String s) {
        if (s.length() > 28) return false;
        String lower = s.toLowerCase(Locale.ROOT);
        return lower.equals("like") || lower.equals("thích")
            || lower.equals("comment") || lower.equals("bình luận")
            || lower.equals("share") || lower.equals("chia sẻ")
            || lower.equals("send") || lower.equals("gửi")
            || lower.equals("menu") || lower.equals("home") || lower.equals("trang chủ")
            || lower.equals("reels") || lower.equals("video")
            || lower.equals("search") || lower.equals("tìm kiếm")
            || lower.equals("notifications") || lower.equals("thông báo");
    }

    private static String detectGuardedAction(Activity activity, float rawX, float rawY) {
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (decor == null) return null;
        View hit = findDeepestViewAt(decor, rawX, rawY);
        if (hit == null) return null;

        View cur = hit;
        int depth = 0;
        while (cur != null && depth++ < 4) {
            if (cur instanceof EditText) return null;
            String text = viewTextOrDesc(cur);
            if (text != null) {
                String match = matchGuardedKeyword(text, FacebookEnv.isVietnamese(activity));
                if (match != null) return match;
            }
            cur = cur.getParent() instanceof View ? (View) cur.getParent() : null;
        }
        return null;
    }

    private static String viewTextOrDesc(View v) {
        StringBuilder sb = new StringBuilder();
        if (v instanceof TextView && ((TextView) v).getText() != null) {
            sb.append(((TextView) v).getText()).append(' ');
        }
        if (v.getContentDescription() != null) {
            sb.append(v.getContentDescription());
        }
        String s = sb.toString().trim();
        return s.isEmpty() || s.length() > 48 ? null : s;
    }

    private static String matchGuardedKeyword(String label, boolean vi) {
        String lower = label.toLowerCase(Locale.ROOT).trim();
        if (lower.equals("like") || lower.equals("thích")
            || lower.startsWith("like button") || lower.startsWith("nút thích")
            || lower.equals("like, double tap")) {
            return vi ? "Thích (Like)" : "Like";
        }
        if (lower.equals("add friend") || lower.equals("thêm bạn bè") || lower.equals("kết bạn")
            || lower.startsWith("add friend")) {
            return vi ? "Thêm bạn bè" : "Add Friend";
        }
        if (lower.equals("follow") || lower.equals("theo dõi")) {
            return vi ? "Theo dõi" : "Follow";
        }
        if (lower.equals("poke") || lower.equals("chọc")) {
            return vi ? "Chọc" : "Poke";
        }
        if (lower.equals("audio call") || lower.equals("video call")
            || lower.equals("gọi thoại") || lower.equals("gọi video")) {
            return vi ? "Gọi điện" : "Call";
        }
        return null;
    }

    private static void showAntiStalkConfirm(Activity activity, String actionName, float rawX, float rawY) {
        boolean vi = FacebookEnv.isVietnamese(activity);
        String lower = actionName.toLowerCase(Locale.ROOT);
        String title;
        String msg;
        String confirmLabel;
        if (lower.contains("gọi") || lower.contains("call")) {
            title = vi ? "Bắt đầu cuộc gọi?" : "Start call?";
            msg = vi
                ? "Bạn có muốn thực hiện cuộc gọi này không?"
                : "Do you want to start this call?";
            confirmLabel = vi ? "Gọi" : "Call";
        } else if (lower.contains("thích") || lower.contains("like")) {
            title = vi ? "Thích nội dung này?" : "Like this post?";
            msg = vi
                ? "Xác nhận trước khi bày tỏ cảm xúc để tránh bấm nhầm."
                : "Confirm before reacting to avoid accidental taps.";
            confirmLabel = vi ? "Thích" : "Like";
        } else if (lower.contains("bạn bè") || lower.contains("friend")) {
            title = vi ? "Gửi lời mời kết bạn?" : "Send friend request?";
            msg = vi
                ? "Bạn có muốn gửi lời mời kết bạn tới người này không?"
                : "Do you want to send a friend request to this person?";
            confirmLabel = vi ? "Thêm bạn bè" : "Add Friend";
        } else if (lower.contains("theo dõi") || lower.contains("follow")) {
            title = vi ? "Theo dõi trang cá nhân này?" : "Follow this profile?";
            msg = vi
                ? "Bạn có muốn theo dõi người này không?"
                : "Do you want to follow this person?";
            confirmLabel = vi ? "Theo dõi" : "Follow";
        } else if (lower.contains("chọc") || lower.contains("poke")) {
            title = vi ? "Chọc người này?" : "Poke this person?";
            msg = vi
                ? "Bạn có chắc muốn chọc người này không?"
                : "Are you sure you want to poke this person?";
            confirmLabel = vi ? "Chọc" : "Poke";
        } else {
            title = vi ? "Xác nhận thao tác" : "Confirm action";
            msg = vi
                ? "Bạn có muốn thực hiện \"" + actionName + "\" không?"
                : "Do you want to perform \"" + actionName + "\"?";
            confirmLabel = vi ? "Tiếp tục" : "Continue";
        }
        FacebookUi.showConfirmDialog(
            activity,
            title,
            msg,
            confirmLabel,
            vi ? "Hủy" : "Cancel",
            () -> replayTap(activity, rawX, rawY)
        );
    }

    private static void replayTap(Activity activity, float rawX, float rawY) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        MAIN.postDelayed(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            bypassAntiStalkUntilMs = SystemClock.uptimeMillis() + BYPASS_WINDOW_MS;
            long down = SystemClock.uptimeMillis();
            MotionEvent evDown = MotionEvent.obtain(down, down, MotionEvent.ACTION_DOWN, rawX, rawY, 0);
            MotionEvent evUp = MotionEvent.obtain(down, down + 45L, MotionEvent.ACTION_UP, rawX, rawY, 0);
            try {
                activity.dispatchTouchEvent(evDown);
                activity.dispatchTouchEvent(evUp);
            } finally {
                evDown.recycle();
                evUp.recycle();
            }
        }, 60L);
    }

    private static void showCopyTextSheet(Activity activity, String text) {
        boolean dark = FacebookEnv.isDarkMode(activity);
        boolean vi = FacebookEnv.isVietnamese(activity);

        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);

        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(
            FacebookUi.dp(activity, 18),
            FacebookUi.dp(activity, 18),
            FacebookUi.dp(activity, 18),
            FacebookUi.dp(activity, 14)
        );
        card.setBackground(FacebookUi.roundedRect(dark ? 0xFF242526 : 0xFFFFFFFF, FacebookUi.dpF(activity, 20f)));

        card.addView(FacebookUi.label(
            activity,
            vi ? "Sao chép nội dung (Aqua)" : "Copy Text (Aqua)",
            16.5f,
            dark ? 0xFFE4E6EB : 0xFF050505,
            true
        ));

        ScrollView scroll = new ScrollView(activity);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        scrollLp.topMargin = FacebookUi.dp(activity, 10);
        scrollLp.bottomMargin = FacebookUi.dp(activity, 14);
        int maxH = Math.round(activity.getResources().getDisplayMetrics().heightPixels * 0.45f);

        TextView selectable = new TextView(activity);
        selectable.setText(text);
        selectable.setTextSize(14.5f);
        selectable.setTextColor(dark ? 0xFFE4E6EB : 0xFF1C1E21);
        selectable.setTextIsSelectable(true);
        selectable.setPadding(
            FacebookUi.dp(activity, 12),
            FacebookUi.dp(activity, 10),
            FacebookUi.dp(activity, 12),
            FacebookUi.dp(activity, 10)
        );
        selectable.setBackground(FacebookUi.roundedRect(dark ? 0xFF303134 : 0xFFF0F2F5, FacebookUi.dpF(activity, 12f)));
        scroll.addView(selectable);
        card.addView(scroll, scrollLp);
        scroll.post(() -> {
            if (scroll.getHeight() > maxH) {
                ViewGroup.LayoutParams lp = scroll.getLayoutParams();
                lp.height = maxH;
                scroll.setLayoutParams(lp);
            }
        });

        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.END);

        TextView closeBtn = FacebookUi.label(activity, vi ? "Đóng" : "Close", 14f, dark ? 0xFFE4E6EB : 0xFF050505, true);
        closeBtn.setPadding(FacebookUi.dp(activity, 14), FacebookUi.dp(activity, 10), FacebookUi.dp(activity, 14), FacebookUi.dp(activity, 10));
        closeBtn.setBackground(FacebookUi.roundedRect(dark ? 0xFF3A3B3C : 0xFFE4E6EB, FacebookUi.dpF(activity, 10f)));
        closeBtn.setOnClickListener(v -> dialog.dismiss());
        LinearLayout.LayoutParams closeLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        closeLp.rightMargin = FacebookUi.dp(activity, 8);
        actions.addView(closeBtn, closeLp);

        TextView copyAllBtn = FacebookUi.label(activity, vi ? "Sao chép tất cả" : "Copy all", 14f, Color.WHITE, true);
        copyAllBtn.setPadding(FacebookUi.dp(activity, 16), FacebookUi.dp(activity, 10), FacebookUi.dp(activity, 16), FacebookUi.dp(activity, 10));
        copyAllBtn.setBackground(FacebookUi.roundedRect(FacebookUi.accent(dark), FacebookUi.dpF(activity, 10f)));
        copyAllBtn.setOnClickListener(v -> {
            String cleaned = text.startsWith("http://") || text.startsWith("https://")
                ? FacebookExternalBrowser.cleanUrlIfEnabled(activity, text)
                : text;
            ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("Aqua Copy", cleaned));
                Toast.makeText(activity, vi ? "Đã sao chép!" : "Copied!", Toast.LENGTH_SHORT).show();
            }
            dialog.dismiss();
        });
        actions.addView(copyAllBtn);
        card.addView(actions);

        dialog.setContentView(card);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int width = Math.min(
                (int) (activity.getResources().getDisplayMetrics().widthPixels * 0.90f),
                FacebookUi.dp(activity, 380)
            );
            window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();
    }

    private static View findDeepestViewAt(View root, float rawX, float rawY) {
        if (root == null || root.getVisibility() != View.VISIBLE) return null;
        int[] loc = new int[2];
        root.getLocationOnScreen(loc);
        Rect rect = new Rect(loc[0], loc[1], loc[0] + root.getWidth(), loc[1] + root.getHeight());
        if (!rect.contains(Math.round(rawX), Math.round(rawY))) return null;

        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = vg.getChildCount() - 1; i >= 0; i--) {
                View hit = findDeepestViewAt(vg.getChildAt(i), rawX, rawY);
                if (hit != null) return hit;
            }
        }
        return root;
    }
}
