package app.windowshopper.extension.amazon;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public final class SettingsUi {
    private static final String ENTRY_TAG = "window-shopper-amazon-settings";
    private static final int INK = 0xFF0F1111, MUTED = 0xFF565959, TEAL = 0xFF007185;
    private static final String[] CATEGORIES = {"Search and layout", "Shopping", "Tab bar"};

    private SettingsUi() {}

    static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    public static void addMenuEntry(Object fragment, View root) {
        try {
            addMenuEntry(root, (String) fragment.getClass().getMethod("getLaunchFeatureName").invoke(fragment));
        } catch (ReflectiveOperationException error) {
            Log.e("WindowShopper", "Could not identify Amazon Menu", error);
            Toast.makeText(root.getContext(), "Could not add Morphe settings to Menu", Toast.LENGTH_LONG).show();
        }
    }

    static void addMenuEntry(View root, String feature) {
        if (!"mshophamburgertabrn".equals(feature) && !"businessmshophamburgerrnmodule".equals(feature)) return;
        if (root.findViewWithTag(ENTRY_TAG) != null) return;
        int id = root.getResources().getIdentifier("layoutSwitcher", "id", root.getContext().getPackageName());
        View content = root.findViewById(id);
        if (!(root instanceof FrameLayout) || content == null
                || !(content.getLayoutParams() instanceof FrameLayout.LayoutParams)
                || root.getResources().getIdentifier("react_test_id", "id", root.getContext().getPackageName()) == 0) {
            Log.e("WindowShopper", "Amazon Menu layout unavailable for Morphe settings");
            Toast.makeText(root.getContext(), "Could not add Morphe settings to Menu", Toast.LENGTH_LONG).show();
            return;
        }
        MenuEntry entry = new MenuEntry((FrameLayout) root, content);
        entry.setTag(ENTRY_TAG);
        entry.setFocusable(true);
        entry.setOnClickListener(view -> {
            Context context = root.getContext();
            while (context instanceof ContextWrapper && !(context instanceof Activity)) {
                context = ((ContextWrapper) context).getBaseContext();
            }
            if (context instanceof Activity) show((Activity) context);
            else {
                Log.e("WindowShopper", "Amazon Menu has no Activity context");
                Toast.makeText(root.getContext(), "Could not open Morphe settings", Toast.LENGTH_LONG).show();
            }
        });
        ((FrameLayout) root).addView(entry,
            new FrameLayout.LayoutParams(-2, dp(root.getContext(), 48), Gravity.TOP | Gravity.LEFT));
    }

    private static final class MenuEntry extends TextView implements ViewTreeObserver.OnPreDrawListener {
        private final FrameLayout menu;
        private final View content;
        private final int testId, bottomMargin;
        private final Rect visible = new Rect();
        private View first, last;
        private ViewGroup strip;
        private float originalTranslation;

        MenuEntry(FrameLayout menu, View content) {
            super(menu.getContext());
            this.menu = menu;
            this.content = content;
            testId = getResources().getIdentifier("react_test_id", "id", getContext().getPackageName());
            bottomMargin = ((FrameLayout.LayoutParams) content.getLayoutParams()).bottomMargin;
            setText("Morphe");
            setTextSize(14);
            setTextColor(INK);
            setGravity(Gravity.CENTER);
            setPadding(dp(getContext(), 12), 0, dp(getContext(), 12), dp(getContext(), 8));
            setBackground(new InsetDrawable(background(Color.WHITE, 8, getContext()),
                0, 0, 0, dp(getContext(), 8)));
            setVisibility(INVISIBLE);
        }

        @Override protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            // React can mount the footer without another Fragment layout pass.
            getViewTreeObserver().addOnPreDrawListener(this);
        }

        @Override protected void onDetachedFromWindow() {
            getViewTreeObserver().removeOnPreDrawListener(this);
            if (strip != null) strip.setTranslationX(originalTranslation);
            FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) content.getLayoutParams();
            if (params.bottomMargin != bottomMargin) {
                params.bottomMargin = bottomMargin;
                content.setLayoutParams(params);
            }
            setVisibility(INVISIBLE);
            super.onDetachedFromWindow();
        }

        @Override public boolean onPreDraw() {
            if (menu.getWidth() == 0) return true;
            // Match the visible button boxes, not React's larger touch wrappers.
            if (first == null || !first.isAttachedToWindow()) first = findShortcut(content, "yo");
            if (last == null || !last.isAttachedToWindow()) last = findShortcut(content, "wl");
            if (first == null || last == null || first.getWidth() == 0 || last.getWidth() == 0
                    || !first.getLocalVisibleRect(visible)) return true;
            ViewGroup row = null;
            for (ViewParent p = first.getParent(); p instanceof ViewGroup && p != content; p = p.getParent()) {
                for (ViewParent q = last.getParent(); q != null; q = q.getParent()) {
                    if (p == q) { row = (ViewGroup) p; break; }
                }
                if (row != null) break;
            }
            if (row == null) {
                Log.e("WindowShopper", "Amazon Menu shortcut row unavailable");
                return true;
            }
            if (strip != row) {
                if (strip != null) strip.setTranslationX(originalTranslation);
                // Leave React's child ownership and the native shortcut click handlers untouched.
                strip = row;
                originalTranslation = row.getTranslationX();
            }
            int[] origin = new int[2], start = new int[2], end = new int[2];
            menu.getLocationInWindow(origin);
            first.getLocationInWindow(start);
            last.getLocationInWindow(end);
            int applied = Math.round(strip.getTranslationX() - originalTranslation);
            int left = Math.min(start[0], end[0]) - origin[0] - applied;
            int right = Math.max(start[0] + first.getWidth(), end[0] + last.getWidth()) - origin[0] - applied;
            int width = Math.max(dp(getContext(), 64), (int) Math.ceil(getPaint().measureText("Morphe"))
                + getPaddingLeft() + getPaddingRight());
            int height = Math.max(dp(getContext(), 48), visible.height());
            int gap = dp(getContext(), 8);
            int total = right - left + gap + width;
            FrameLayout.LayoutParams body = (FrameLayout.LayoutParams) content.getLayoutParams();
            FrameLayout.LayoutParams entry = (FrameLayout.LayoutParams) getLayoutParams();
            int x, y, reserved;
            if (total <= menu.getWidth()) {
                boolean rtl = menu.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
                int groupStart = (menu.getWidth() - total) / 2;
                strip.setTranslationX(originalTranslation + groupStart + (rtl ? width + gap : 0) - left);
                x = rtl ? groupStart : groupStart + right - left + gap;
                y = start[1] + visible.top - origin[1];
                reserved = bottomMargin;
            } else {
                // Keep native touch targets intact when larger fonts or a narrow screen need another row.
                strip.setTranslationX(originalTranslation);
                x = (menu.getWidth() - width) / 2;
                y = menu.getHeight() - bottomMargin - height;
                reserved = bottomMargin + height;
            }
            if (body.bottomMargin != reserved) {
                body.bottomMargin = reserved;
                content.setLayoutParams(body);
            }
            if (entry.leftMargin != x || entry.topMargin != y || entry.width != width || entry.height != height) {
                entry.leftMargin = x;
                entry.topMargin = y;
                entry.width = width;
                entry.height = height;
                setLayoutParams(entry);
                layout(x, y, x + width, y + height);
            }
            setVisibility(VISIBLE);
            return true;
        }

        private View findShortcut(View view, String name) {
            if (name.equals(view.getTag(testId))) return view;
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = 0; i < group.getChildCount(); i++) {
                    View found = findShortcut(group.getChildAt(i), name);
                    if (found != null) return found;
                }
            }
            return null;
        }
    }

    static Dialog show(Activity activity) {
        Dialog dialog = new Dialog(activity, android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            return insets;
        });
        LinearLayout header = new LinearLayout(activity);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setBackground(new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
            new int[] {0xFFD5F9F6, 0xFFE3F8F3}));
        Button back = new Button(activity);
        back.setText("Back");
        back.setTextColor(TEAL);
        back.setBackgroundColor(Color.TRANSPARENT);
        back.setOnClickListener(view -> dialog.dismiss());
        header.addView(back, new LinearLayout.LayoutParams(dp(activity, 72), -1));
        header.addView(text(activity, "Morphe settings", 20, INK, true));
        root.addView(header, new LinearLayout.LayoutParams(-1, dp(activity, 56)));

        FrameLayout body = new FrameLayout(activity);
        ScrollView scroll = new ScrollView(activity);
        LinearLayout rows = new LinearLayout(activity);
        rows.setOrientation(LinearLayout.VERTICAL);
        rows.setPadding(0, 0, 0, dp(activity, 24));
        scroll.addView(rows);
        body.addView(scroll);
        Button apply = new Button(activity);
        apply.setText("Apply & reopen Amazon");
        apply.setTextColor(INK);
        apply.setAllCaps(false);
        apply.setBackground(background(0xFFFFD814, 28, activity));
        apply.setPadding(dp(activity, 24), 0, dp(activity, 24), 0);
        apply.setElevation(dp(activity, 6));
        apply.setVisibility(View.GONE);
        FrameLayout.LayoutParams applyParams = new FrameLayout.LayoutParams(-2, dp(activity, 56),
            Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        applyParams.bottomMargin = dp(activity, 24);
        body.addView(apply, applyParams);
        root.addView(body, new LinearLayout.LayoutParams(-1, 0, 1));
        Runnable changed = () -> {
            rows.setPadding(0, 0, 0, dp(activity, 104));
            apply.setVisibility(View.VISIBLE);
        };
        if (Settings.pendingChanges()) changed.run();
        for (int category = 0; category < CATEGORIES.length; category++) {
            TextView title = text(activity, CATEGORIES[category], 18, INK, true);
            title.setAccessibilityHeading(true);
            title.setPadding(dp(activity, 16), dp(activity, 24), dp(activity, 16), dp(activity, 8));
            rows.addView(title);
            for (Settings.Feature feature : Settings.Feature.values()) {
                if (feature.category == category) rows.addView(featureRow(activity, feature, changed));
            }
        }
        TextView note = text(activity, "Settings are saved on this device. Apply & reopen Amazon after a change. "
            + "Options not included in this patched APK are unavailable.", 13, MUTED, false);
        note.setPadding(dp(activity, 16), dp(activity, 16), dp(activity, 16), dp(activity, 16));
        rows.addView(note);
        apply.setOnClickListener(view -> {
            try {
                Class<?> type = Class.forName("com.amazon.mShop.bottomTabs.BottomTabService");
                Object service = Class.forName("com.amazon.platform.service.ShopKitProvider")
                    .getMethod("getService", Class.class).invoke(null, type);
                type.getMethod("invalidateConfiguredTabs").invoke(service);
                Search.applySettings();
                type.getMethod("resetBottomTabs", Context.class).invoke(service, activity);
                Settings.applied();
                dialog.dismiss();
            } catch (ReflectiveOperationException | IllegalStateException error) {
                Log.e("WindowShopper", "Could not reset Amazon navigation", error);
                Toast.makeText(activity, "Could not apply settings; close and reopen Amazon manually", Toast.LENGTH_LONG).show();
            }
        });
        dialog.setContentView(root);
        Window window = dialog.getWindow();
        if (window == null) throw new IllegalStateException("Morphe settings window unavailable");
        window.setStatusBarColor(0xFFD5F9F6);
        window.setNavigationBarColor(Color.WHITE);
        window.getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        dialog.show();
        window.setLayout(-1, -1);
        root.requestApplyInsets();
        return dialog;
    }

    private static View featureRow(Activity activity, Settings.Feature feature, Runnable changed) {
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(activity, 16), dp(activity, 12), dp(activity, 16), dp(activity, 12));
        row.setMinimumHeight(dp(activity, 72));
        LinearLayout labels = new LinearLayout(activity);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.addView(text(activity, feature.title, 16, INK, false));
        labels.addView(text(activity, feature.available() ? feature.summary : "Not included in this patched APK",
            13, MUTED, false));
        row.addView(labels, new LinearLayout.LayoutParams(0, -2, 1));
        Switch toggle = new Switch(activity);
        toggle.setContentDescription(feature.title);
        toggle.setThumbTintList(new ColorStateList(new int[][] {new int[] {android.R.attr.state_checked}, new int[0]},
            new int[] {TEAL, 0xFFF0F2F2}));
        toggle.setTrackTintList(ColorStateList.valueOf(0xFFB7C9CC));
        toggle.setPadding(dp(activity, 16), 0, 0, 0);
        toggle.setMinimumHeight(dp(activity, 48));
        toggle.setChecked(Settings.enabled(feature));
        toggle.setEnabled(feature.available());
        toggle.setOnClickListener(view -> {
            if (Settings.save(feature, toggle.isChecked())) changed.run();
            else {
                toggle.setChecked(!toggle.isChecked());
                Toast.makeText(activity, "Could not save setting", Toast.LENGTH_LONG).show();
            }
        });
        row.addView(toggle);
        row.setEnabled(feature.available());
        row.setOnClickListener(view -> toggle.performClick());
        return row;
    }

    private static TextView text(Context context, String value, int size, int color, boolean bold) {
        TextView text = new TextView(context);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(color);
        if (bold) text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return text;
    }

    private static RippleDrawable background(int color, int radius, Context context) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(context, radius));
        shape.setStroke(dp(context, 1), 0xFFD5D9D9);
        return new RippleDrawable(ColorStateList.valueOf(0x22007185), shape, null);
    }
}
