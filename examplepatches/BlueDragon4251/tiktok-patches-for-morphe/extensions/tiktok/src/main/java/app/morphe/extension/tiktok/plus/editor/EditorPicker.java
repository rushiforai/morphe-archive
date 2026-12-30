package app.morphe.extension.tiktok.plus.editor;

import android.app.Activity;
import app.morphe.extension.tiktok.plus.ToolDialog;
import app.morphe.extension.tiktok.settings.preference.SettingsUi;
import android.app.AlertDialog;
import android.app.Dialog;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Locale;

import app.morphe.extension.tiktok.plus.BlueTools;
import app.morphe.extension.tiktok.theme.ThemeEngine;

/** A single modal app window consumes selection taps. It never forwards a tap to the target. */
final class EditorPicker extends FrameLayout {
    private final Activity host;
    private final Dialog dialog;
    private final View root;
    private final LinearLayout controls;
    private final TextView message;
    private final Button parent, child, edit;
    private static final int NAV_COLOR = 0xff091824;
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint navigation = new Paint();
    private final Rect navInsets = new Rect();
    private final int[] location = new int[2];
    private ArrayList<EditorSurface.Hit> hits = new ArrayList<>();
    private int selected;

    static Dialog show(Activity activity, View root) {
        Dialog picker = new Dialog(activity, android.R.style.Theme_Translucent_NoTitleBar);
        EditorPicker content = new EditorPicker(activity, picker, root);
        Window window = picker.getWindow();
        if (Build.VERSION.SDK_INT >= 30) window.setDecorFitsSystemWindows(false);
        picker.setContentView(content);
        window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND
                | WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION);
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setNavigationBarColor(NAV_COLOR);
        if (Build.VERSION.SDK_INT >= 28) window.setNavigationBarDividerColor(NAV_COLOR);
        if (Build.VERSION.SDK_INT >= 29) window.setNavigationBarContrastEnforced(false);
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        window.setLayout(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);
        picker.setCanceledOnTouchOutside(false);
        ToolDialog.register(picker);
        picker.show();
        // Keep light navigation glyphs on this dark dialog only. The underlying
        // TikTok window retains its own appearance when the picker is dismissed.
        if (Build.VERSION.SDK_INT >= 30) {
            android.view.WindowInsetsController bars = window.getInsetsController();
            if (bars != null) bars.setSystemBarsAppearance(0,
                    android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);
        } else if (Build.VERSION.SDK_INT >= 26) {
            View decor = window.getDecorView();
            decor.setSystemUiVisibility(decor.getSystemUiVisibility() & ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        }
        return picker;
    }

    private EditorPicker(Activity activity, Dialog dialog, View root) {
        super(activity);
        this.host = activity;
        this.dialog = dialog;
        this.root = root;
        navigation.setColor(NAV_COLOR);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(dp(3));
        stroke.setColor(0xff56dcff);
        setClickable(true);
        controls = new LinearLayout(activity);
        controls.setOrientation(LinearLayout.VERTICAL);
        controls.setPadding(dp(10), dp(10), dp(10), dp(8));
        controls.setBackground(EditorSurface.background(0xf5091824, 18, this));
        LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM);
        params.setMargins(dp(10), dp(10), dp(10), dp(10));
        addView(controls, params);
        message = new TextView(activity);
        message.setTextColor(Color.WHITE);
        message.setTextSize(15);
        message.setGravity(Gravity.CENTER);
        message.setOnClickListener(v -> {
            LayoutParams params2 = (LayoutParams) controls.getLayoutParams();
            params2.gravity = params2.gravity == Gravity.TOP ? Gravity.BOTTOM : Gravity.TOP;
            controls.setLayoutParams(params2);
        });
        controls.addView(message);
        LinearLayout row = new LinearLayout(activity);
        controls.addView(row);
        child = button(row, "Inner", () -> select(selected - 1));
        parent = button(row, "Outer", () -> select(selected + 1));
        edit = button(row, "Edit", this::edit);
        button(row, "Cancel", dialog::dismiss);
        select(0);
    }

    // Keep the tap layer and outline in screen coordinates. FrameLayout positions the
    // controls inside this padding for both gravities, on every inset/rotation change.
    @Override public WindowInsets onApplyWindowInsets(WindowInsets insets) {
        if (Build.VERSION.SDK_INT >= 30) {
            android.graphics.Insets bars = insets.getInsets(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            android.graphics.Insets nav = insets.getInsets(WindowInsets.Type.navigationBars());
            navInsets.set(nav.left, nav.top, nav.right, nav.bottom);
            setPadding(bars.left, bars.top, bars.right, bars.bottom);
            invalidate();
        } else {
            int left = insets.getSystemWindowInsetLeft(), top = insets.getSystemWindowInsetTop();
            int right = insets.getSystemWindowInsetRight(), bottom = insets.getSystemWindowInsetBottom();
            if (Build.VERSION.SDK_INT >= 28 && insets.getDisplayCutout() != null) {
                android.view.DisplayCutout cutout = insets.getDisplayCutout();
                left = Math.max(left, cutout.getSafeInsetLeft());
                top = Math.max(top, cutout.getSafeInsetTop());
                right = Math.max(right, cutout.getSafeInsetRight());
                bottom = Math.max(bottom, cutout.getSafeInsetBottom());
            }
            setPadding(left, top, right, bottom);
        }
        return insets;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private Button button(LinearLayout row, String text, Runnable click) {
        Button b = new Button(host);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(14);
        b.setPadding(0, 0, 0, 0);
        b.setTextColor(Color.WHITE);
        b.setBackground(EditorSurface.background(0xff1e3d50, 12, this));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(44), 1f);
        p.setMargins(dp(3), dp(8), dp(3), 0);
        row.addView(b, p);
        b.setOnClickListener(v -> click.run());
        return b;
    }

    private void select(int level) {
        selected = level;
        boolean any = !hits.isEmpty();
        if (any) {
            EditorSurface.Hit h = hits.get(level);
            String type = h.view.getClass().getSimpleName();
            String id = "unlabelled";
            if ((h.view.getId() >>> 24) == 0x7f) {
                try { id = h.view.getResources().getResourceEntryName(h.view.getId()); }
                catch (RuntimeException missing) { id = Integer.toHexString(h.view.getId()); }
            }
            message.setText(type + " · " + id + "  (" + (level + 1) + "/" + hits.size() + ")  ↕");
            getLocationOnScreen(location);
            int position = h.bounds.centerY() - location[1] > getHeight() / 2 ? Gravity.TOP : Gravity.BOTTOM;
            LayoutParams p = (LayoutParams) controls.getLayoutParams();
            p.gravity = position;
            controls.setLayoutParams(p);
        } else message.setText("Tap a label or panel. Tap here to move these controls. ↕");
        child.setEnabled(any && level > 0);
        parent.setEnabled(any && level + 1 < hits.size());
        edit.setEnabled(any);
        for (Button b : new Button[]{child, parent, edit}) b.setAlpha(b.isEnabled() ? 1f : .45f);
        invalidate();
    }

    @Override public boolean onTouchEvent(MotionEvent event) {
        if (event.getActionMasked() == MotionEvent.ACTION_UP) {
            try {
                if (!EditorSurface.owned(host, root)) {
                    dialog.dismiss();
                    return true;
                }
                hits = EditorSurface.pick(host, root, (int) event.getRawX(), (int) event.getRawY());
                select(0);
                if (hits.isEmpty()) message.setText("No native element here. Tap here to move the controls. ↕");
            } catch (RuntimeException | LinkageError unavailable) {
                dialog.dismiss();
            }
        }
        return true;
    }

    @Override protected void dispatchDraw(Canvas canvas) {
        if (!hits.isEmpty()) {
            getLocationOnScreen(location);
            Rect b = hits.get(selected).bounds;
            canvas.drawRect(b.left - location[0], b.top - location[1],
                    b.right - location[0], b.bottom - location[1], stroke);
        }
        super.dispatchDraw(canvas);
        drawNavigation(canvas);
    }

    // Edge-to-edge Android can ignore Window.setNavigationBarColor. Back only
    // the navigation insets, never the status bar, cutout or entire dialog.
    void drawNavigation(Canvas canvas) {
        int w = getWidth(), h = getHeight();
        if (navInsets.bottom > 0) canvas.drawRect(0, h - navInsets.bottom, w, h, navigation);
        if (navInsets.left > 0) canvas.drawRect(0, 0, navInsets.left, h, navigation);
        if (navInsets.right > 0) canvas.drawRect(w - navInsets.right, 0, w, h, navigation);
    }

    private void edit() {
        EditorSurface.Hit hit = hits.get(selected);
        dialog.dismiss();
        if (!hit.view.isAttachedToWindow()
                || !hit.key.equals(EditorSurface.key(EditorSurface.scope(host, root), root, hit.view))) {
            ThemeEditor.toast(host, "The selected view changed. Pick it again.");
            return;
        }
        new Form(host, hit).show();
    }

    private static final class Form {
        final Activity activity;
        final EditorSurface.Hit hit;
        final ThemeRule previous;
        final LinearLayout column;
        final TextView sample, info, fillValue, radiusValue;
        final EditText fill, ink;
        final CheckBox paint, automatic, label;
        final SeekBar alpha, corners;
        final boolean textTarget;
        final int nativeColor, backdrop, ownBacking;

        Form(Activity activity, EditorSurface.Hit hit) {
            this.activity = activity;
            this.hit = hit;
            previous = ThemeEditor.load(activity).get(hit.key);
            textTarget = hit.view instanceof TextView;
            nativeColor = textTarget ? ((TextView) hit.view).getCurrentTextColor() : ThemeEngine.textColor(activity);
            backdrop = EditorSurface.behind(hit.view, false);
            ownBacking = EditorSurface.behind(hit.view, true);
            int gap = Math.round(18 * activity.getResources().getDisplayMetrics().density);
            column = new LinearLayout(activity);
            column.setOrientation(LinearLayout.VERTICAL);
            column.setPadding(gap, gap / 3, gap, gap / 2);
            note("Applies to matching elements, including repeated rows. The preview estimates the underlying color.");
            FrameLayout panel = new FrameLayout(activity);
            panel.setBackgroundColor(backdrop);
            column.addView(panel);
            sample = new TextView(activity);
            sample.setGravity(Gravity.CENTER);
            sample.setTextSize(18);
            sample.setPadding(gap, gap, gap, gap);
            sample.setText("Aa   Preview");
            panel.addView(sample, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
            info = note("");
            paint = check("Replace background", previous == null ? !textTarget : !previous.fill.isEmpty());
            fill = field("Background #RRGGBB", previous != null && !previous.fill.isEmpty()
                    ? previous.fill : ThemeRule.hex(ThemeEngine.surfaceColor(activity)));
            fillValue = note("");
            alpha = slider(100, previous == null ? 100 : previous.opacity);
            radiusValue = note("");
            corners = slider(64, previous == null ? 12 : previous.radius);
            label = check("Change text color", previous == null || !previous.text.isEmpty());
            automatic = check("Automatic contrast", previous == null || "auto".equals(previous.text));
            ink = field("Text #RRGGBB", previous != null && previous.text.startsWith("#")
                    ? previous.text : ThemeRule.hex(nativeColor));
            TextWatcher watch = new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
                @Override public void afterTextChanged(Editable s) { refresh(); }
            };
            for (EditText field : new EditText[]{fill, ink}) field.addTextChangedListener(watch);
            for (CheckBox toggle : new CheckBox[]{paint, automatic, label})
                toggle.setOnCheckedChangeListener((button, checked) -> refresh());
            SeekBar.OnSeekBarChangeListener changed = new SeekBar.OnSeekBarChangeListener() {
                @Override public void onProgressChanged(SeekBar bar, int value, boolean user) { refresh(); }
                @Override public void onStartTrackingTouch(SeekBar bar) {}
                @Override public void onStopTrackingTouch(SeekBar bar) {}
            };
            alpha.setOnSeekBarChangeListener(changed);
            corners.setOnSeekBarChangeListener(changed);
            refresh();
        }

        TextView note(String message) {
            TextView t = new TextView(activity);
            t.setText(message);
            t.setTextSize(14);
            column.addView(t);
            return t;
        }

        CheckBox check(String caption, boolean checked) {
            CheckBox box = new CheckBox(activity);
            box.setText(caption);
            box.setChecked(checked);
            column.addView(box);
            return box;
        }

        EditText field(String hint, String value) {
            EditText field = new EditText(activity);
            field.setHint(hint);
            field.setContentDescription(hint);
            field.setSingleLine(true);
            field.setText(value);
            column.addView(field);
            return field;
        }

        SeekBar slider(int max, int value) {
            SeekBar bar = new SeekBar(activity);
            bar.setMax(max);
            bar.setProgress(value);
            column.addView(bar);
            return bar;
        }

        ThemeRule read() {
            String surface = paint.isChecked() ? fill.getText().toString().trim() : "";
            String color = textTarget && label.isChecked()
                    ? (automatic.isChecked() ? "auto" : ink.getText().toString().trim()) : "";
            if (paint.isChecked() && surface.isEmpty() || textTarget && label.isChecked() && color.isEmpty())
                throw new IllegalArgumentException();
            return new ThemeRule(hit.key, surface, color, alpha.getProgress(), corners.getProgress());
        }

        void refresh() {
            for (View v : new View[]{fill, fillValue, alpha, radiusValue, corners})
                v.setVisibility(paint.isChecked() ? VISIBLE : GONE);
            label.setVisibility(textTarget ? VISIBLE : GONE);
            automatic.setVisibility(textTarget && label.isChecked() ? VISIBLE : GONE);
            ink.setVisibility(textTarget && label.isChecked() && !automatic.isChecked() ? VISIBLE : GONE);
            fillValue.setText("Opacity " + alpha.getProgress() + "%");
            radiusValue.setText("Corner radius " + corners.getProgress() + " dp");
            alpha.setContentDescription(fillValue.getText());
            corners.setContentDescription(radiusValue.getText());
            try {
                ThemeRule rule = read();
                int bg = rule.fill.isEmpty() ? ownBacking : ThemeRule.over(rule.background(), backdrop);
                int fg = rule.text.isEmpty() ? nativeColor : rule.ink(bg);
                sample.setBackground(EditorSurface.background(bg, rule.fill.isEmpty() ? 0 : rule.radius, sample));
                sample.setTextColor(fg);
                double ratio = ThemeRule.ratio(fg, bg);
                info.setText(textTarget ? String.format(Locale.ROOT, "Contrast %.1f:1%s", ratio,
                        ratio < 4.5 ? " · Low contrast" : "") : "Only this background changes.");
            } catch (IllegalArgumentException invalid) {
                info.setText("Choose a property and enter a color as #RRGGBB.");
            }
        }

        void show() {
            ScrollView scroll = new ScrollView(activity);
            scroll.addView(column);
            AlertDialog.Builder builder = new ToolDialog(activity)
                    .setTitle("Edit " + hit.view.getClass().getSimpleName())
                    .setView(scroll).setPositiveButton("Save", null)
                    .setNegativeButton(android.R.string.cancel, null);
            if (previous != null) builder.setNeutralButton("Reset", (d, w) -> ThemeEditor.remove(activity, hit.key));
            AlertDialog dialog = builder.show();
            SettingsUi.styleEditText(fill);
            SettingsUi.styleEditText(ink);
            android.content.res.ColorStateList accent = android.content.res.ColorStateList.valueOf(SettingsUi.accent());
            for (SeekBar bar : new SeekBar[]{alpha, corners}) {
                bar.setProgressTintList(accent);
                bar.setThumbTintList(accent);
            }
            // Standard dialog styling also visits the preview. Restore the selected colors.
            refresh();
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                if (!BlueTools.enabled("editor")) {
                    dialog.dismiss();
                    return;
                }
                try {
                    ThemeEditor.save(activity, read());
                    dialog.dismiss();
                } catch (IllegalArgumentException invalid) {
                    ThemeEditor.toast(activity, "Choose a property and enter a color as #RRGGBB.");
                }
            });
        }
    }
}
