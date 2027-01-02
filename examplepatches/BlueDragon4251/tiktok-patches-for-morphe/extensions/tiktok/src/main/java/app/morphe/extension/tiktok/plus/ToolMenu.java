package app.morphe.extension.tiktok.plus;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewConfiguration;
import android.widget.FrameLayout;
import android.widget.TextView;

import app.morphe.extension.tiktok.plus.comments.CommentTracker;
import app.morphe.extension.tiktok.plus.editor.ThemeEditor;
import app.morphe.extension.tiktok.plus.social.SocialTools;
import app.morphe.extension.tiktok.plus.video.VideoTools;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

final class ToolMenu {
    private static WeakReference<TextView> bubble = new WeakReference<>(null);

    private static WeakReference<AlertDialog> actionMenu = new WeakReference<>(null);

    static void configure(Activity a) {
        SharedPreferences prefs = BlueTools.preferences(a);
        List<String> keys = new ArrayList<>(), labels = new ArrayList<>();
        for (int i = 0; i < BlueTools.KEYS.length; i++) {
            String key = BlueTools.KEYS[i];
            if (!BlueTools.selected(key)) continue;
            keys.add(key);
            labels.add(BlueTools.LABELS[i]);
        }
        keys.add("hide");
        labels.add("Hide floating shortcut");
        boolean[] checked = new boolean[keys.size()];
        for (int i = 0; i < checked.length; i++) checked[i] = prefs.getBoolean(keys.get(i), false);
        show(new AlertDialog.Builder(a).setTitle("BlueIT tools")
                .setMultiChoiceItems(labels.toArray(new String[0]), checked, (d, i, value) -> checked[i] = value)
                .setPositiveButton("Save", (d, n) -> {
                    SharedPreferences.Editor change = prefs.edit();
                    for (int i = 0; i < keys.size(); i++) change.putBoolean(keys.get(i), checked[i]);
                    change.apply();
                    BlueTools.refresh();
                    if (prefs.getBoolean("hide", false)) detach();
                }).setNegativeButton("Cancel", null)
                .setNeutralButton("Manage", (d, i) -> actions(a)));
    }

    private static void show(AlertDialog.Builder builder) {
        AlertDialog dialog = builder.show();
        ToolDialog.style(dialog);
    }

    static AlertDialog actions(Activity a) {
        // A second activation can arrive before the first dialog takes window focus.
        AlertDialog current = actionMenu.get();
        if (current != null && current.isShowing() && current.getOwnerActivity() == a) return current;
        List<String> labels = new ArrayList<>();
        List<Runnable> jobs = new ArrayList<>();
        if (BlueTools.enabled("search")) {
            labels.add("Search this video's subtitles");
            jobs.add(() -> VideoTools.openSearch(a));
        }
        if (BlueTools.enabled("series")) {
            int n = VideoTools.partNumber();
            labels.add(n > 0 ? "Part " + n + " · " + VideoTools.relatedParts() + " related" : "Find other parts");
            jobs.add(() -> VideoTools.openSeries(a));
        }
        if (BlueTools.enabled("comments")) {
            labels.add("New comments & saved discussions");
            jobs.add(CommentTracker.menuAction(a));
        }
        if (BlueTools.enabled("share") || BlueTools.enabled("guard")) {
            String summary = SocialTools.videoSummary(a);
            labels.add(summary.isEmpty() ? "Share history & account guard" : summary + "\nShare history & account guard");
            jobs.add(() -> SocialTools.configure(a));
        }
        if (BlueTools.enabled("editor")) {
            labels.add("Pick a theme element");
            jobs.add(() -> ThemeEditor.start(a));
            labels.add("Manage, import or export theme rules");
            jobs.add(() -> ThemeEditor.configure(a));
        }
        labels.add("Tool settings");
        jobs.add(() -> configure(a));
        labels.add("Clear local data…");
        jobs.add(() -> clear(a));
        AlertDialog dialog = new ToolDialog(a).setTitle("BlueIT tools")
                .setItems(labels.toArray(new String[0]), (d, i) -> {
                    if (actionMenu.get() != d) return;
                    actionMenu.clear();
                    d.dismiss();
                    a.getWindow().getDecorView().post(() -> {
                        if (!a.isFinishing() && !a.isDestroyed()) jobs.get(i).run();
                    });
                }).setNegativeButton("Close", null).show();
        dialog.setOwnerActivity(a);
        actionMenu = new WeakReference<>(dialog);
        return dialog;
    }

    private static void clear(Activity a) {
        String[] labels = {"Share history", "Subtitle and parts session",
                "Comment visits and saved discussions", "Theme rules"};
        Runnable[] reset = {() -> SocialTools.clear(a), () -> VideoTools.clear(a),
                () -> CommentTracker.clear(a), () -> ThemeEditor.clear(a)};
        new ToolDialog(a).setTitle("Clear local data")
                .setItems(labels, (d, i) -> new ToolDialog(a).setTitle(labels[i])
                        .setMessage("Remove this data for all accounts on this device?")
                        .setPositiveButton("Clear", (dialog, button) -> reset[i].run())
                        .setNegativeButton("Cancel", null).show())
                .setNegativeButton("Cancel", null).show();
    }

    static void detach() {
        TextView view = bubble.get();
        if (view != null && view.getParent() instanceof ViewGroup) ((ViewGroup) view.getParent()).removeView(view);
        bubble.clear();
    }

    // Keep the shortcut below the native controls even for a position saved
    // before the header was reserved. Only a deliberate drag changes prefs.
    private static int statusInset(View root) {
        int top = root.getPaddingTop();
        if (android.os.Build.VERSION.SDK_INT >= 23) {
            android.view.WindowInsets insets = root.getRootWindowInsets();
            if (insets != null) {
                int status = android.os.Build.VERSION.SDK_INT >= 30
                        ? insets.getInsets(android.view.WindowInsets.Type.statusBars()
                                | android.view.WindowInsets.Type.displayCutout()).top
                        : insets.getSystemWindowInsetTop();
                top = Math.max(top, status);
            }
        }
        return top;
    }

    static float shortcutY(View root, int size, float target) {
        float dp = root.getResources().getDisplayMetrics().density;
        int bottom = Math.max(0, root.getHeight() - 2 * size);
        return Math.min(bottom, Math.max(statusInset(root) + Math.round(62 * dp), target));
    }

    // Both Shop pages have a heading immediately below the toolbar. Use the
    // empty space between Back and the title for a shortcut docked at top left.
    private static void shopSlot(Activity a, View root, TextView shortcut) {
        String page = a.getClass().getName();
        boolean inbox = page.endsWith(".ecommerce.base.messagecenter.MessageCenterActivity");
        if (!inbox && !page.equals("com.bytedance.hybrid.spark.page.SparkActivity")) return;
        float dp = root.getResources().getDisplayMetrics().density;
        if (shortcut.isPressed() || shortcut.getX() >= 52 * dp || root.getWidth() < 320 * dp
                || root != a.getWindow().getDecorView()) return;
        int status = statusInset(root);
        if (Math.abs(shortcut.getY() - status - 62 * dp) > 2 * dp) return;
        if (inbox) {
            View title = root.findViewById(0x7f0a5257);
            if (!(title instanceof TextView) || !"TikTok Shop".contentEquals(((TextView) title).getText())
                    || title.getWidth() <= 0 || (root.getWidth() - title.getWidth()) / 2f < 108 * dp) return;
        } else {
            View sheet = root.findViewById(0x7f0a072f);
            if (sheet == null || !sheet.isShown() || sheet.findViewById(0x7f0a177c) == null) return;
        }
        shortcut.setX(62 * dp);
        shortcut.setY(status + 5 * dp);
    }

    static void update(Activity a, View root) {
        SharedPreferences prefs = BlueTools.preferences(a);
        if (prefs.getBoolean("hide", false) || ToolDialog.owns(root) || !(root instanceof FrameLayout)
                || root.getHeight() < a.getResources().getDisplayMetrics().heightPixels * .76f
                || !root.hasWindowFocus() || a.getClass().getName().endsWith("AdPersonalizationActivity")) {
            detach();
            return;
        }
        TextView view = bubble.get();
        int n = BlueTools.enabled("series") ? VideoTools.partNumber() : 0;
        String label = n > 0 ? "P" + n : "BI";
        if (view != null && view.getParent() == root) {
            if (!label.contentEquals(view.getText())) view.setText(label);
            shopSlot(a, root, view);
            return;
        }
        detach();
        float dp = a.getResources().getDisplayMetrics().density;
        int size = Math.round(dp * 42);
        TextView v = new TextView(a);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xe0142434);
        bg.setStroke(Math.max(1, (int) dp), 0xff6bdff1);
        bg.setCornerRadius(size / 2f);
        v.setBackground(bg);
        v.setTextColor(Color.WHITE);
        v.setContentDescription("BlueIT tools");
        v.setText(label);
        v.setTextSize(12);
        v.setGravity(Gravity.CENTER);
        v.setElevation(12 * dp);
        v.setOnClickListener(clicked -> actions(a));
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(size, size, Gravity.LEFT | Gravity.TOP);
        ((FrameLayout) root).addView(v, lp);
        v.setX(prefs.getFloat("left", .025f) * (root.getWidth() - size));
        v.setY(shortcutY(root, size, prefs.getFloat("top", .36f) * (root.getHeight() - size)));
        shopSlot(a, root, v);
        v.setOnTouchListener(new View.OnTouchListener() {
            float x, y, startX, startY;
            boolean dragging;
            @Override public boolean onTouch(View target, MotionEvent event) {
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        v.setPressed(true);
                        x = event.getRawX(); y = event.getRawY();
                        startX = v.getX(); startY = v.getY();
                        dragging = false;
                        break;
                    case MotionEvent.ACTION_MOVE:
                        float dx = event.getRawX() - x, dy = event.getRawY() - y;
                        if (Math.hypot(dx, dy) > ViewConfiguration.get(a).getScaledTouchSlop()) dragging = true;
                        if (!dragging) break;
                        v.setX(Math.max(0, Math.min(root.getWidth() - size, startX + dx)));
                        v.setY(shortcutY(root, size, startY + dy));
                        break;
                    case MotionEvent.ACTION_UP:
                        v.setPressed(false);
                        if (!dragging) v.performClick();
                        else prefs.edit().putFloat("left", v.getX() / Math.max(1, root.getWidth() - size))
                                .putFloat("top", v.getY() / Math.max(1, root.getHeight() - size)).apply();
                        break;
                    case MotionEvent.ACTION_CANCEL:
                        v.setPressed(false);
                        break;
                    default: break;
                }
                return true;
            }
        });
        bubble = new WeakReference<>(v);
    }
}
