package com.waze.gw;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

import java.io.InputStream;
import java.util.HashMap;

import static android.view.ViewGroup.LayoutParams.MATCH_PARENT;
import static android.view.ViewGroup.LayoutParams.WRAP_CONTENT;

/** Shared controls for both panes, including keyboard, touch and accessibility feedback. */
final class SettingsRows {
    static final int ROW_GAP = 6;
    static final int BLOCK_GAP = 12;
    static final int INNER_RADIUS = 8;

    private final Context context;
    final SettingsTheme theme;
    private final HashMap<String, Bitmap> icons = new HashMap<>();

    SettingsRows(Context context, SettingsTheme theme) {
        this.context = context;
        this.theme = theme;
    }

    private int dp(int v) { return theme.dp(v); }

    LinearLayout layout(boolean horizontal) {
        LinearLayout view = new LinearLayout(context);
        view.setOrientation(horizontal ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        if (horizontal) view.setGravity(Gravity.CENTER_VERTICAL);
        return view;
    }

    TextView label(CharSequence text, int size, int color, boolean medium) {
        TextView view = new TextView(context);
        view.setText(text);
        view.setTextColor(color);
        view.setTextSize(size);
        view.setLineSpacing(dp(2),1f);
        if (medium) view.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return view;
    }

    private ImageView iconView(int size) {
        ImageView view = new ImageView(context);
        view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        view.setScaleType(ImageView.ScaleType.FIT_CENTER);
        view.setLayoutParams(new LinearLayout.LayoutParams(dp(size),dp(size)));
        return view;
    }

    private Bitmap iconAsset(String path, int sampleSize) {
        if (!icons.containsKey(path)) {
            try (InputStream stream = context.getAssets().open(path)) {
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inSampleSize = sampleSize;
                icons.put(path, BitmapFactory.decodeStream(stream, null, options));
            } catch (java.io.IOException ignored) { }
        }
        return icons.get(path);
    }

    ImageView icon(String name, int size, int color) {
        ImageView view = iconView(size);
        Bitmap bitmap = iconAsset("settings_ui/" + name + ".png", 1);
        if (bitmap != null) view.setImageBitmap(bitmap);
        else view.setImageResource(android.R.drawable.ic_menu_preferences);
        view.setColorFilter(color);
        return view;
    }

    // Both the category list and search use the original full-color partner logos.
    ImageView pageIcon(String name, int tint) {
        if ("android_auto".equals(name) || "xadas".equals(name)) {
            ImageView logo = iconView(38);
            int pad = dp(4);
            logo.setPadding(pad,pad,pad,pad);
            if ("xadas".equals(name)) {
                int resource = Gateway.xadasLogoRes();
                if (resource != 0) {
                    logo.setImageResource(resource);
                    logo.setOutlineProvider(new android.view.ViewOutlineProvider() {
                        @Override public void getOutline(View v, android.graphics.Outline outline) {
                            outline.setRoundRect(pad,pad,v.getWidth()-pad,v.getHeight()-pad,dp(8));
                        }
                    });
                    logo.setClipToOutline(true);
                    return logo;
                }
            } else {
                Bitmap bitmap = iconAsset("wz_ui_icon/icons-android_auto.png", 4);
                if (bitmap != null) {
                    logo.setImageBitmap(bitmap);
                    return logo;
                }
            }
            logo.setImageBitmap(iconAsset("wz_ui_icon/icons-fallback.png", 1));
            return logo;
        }
        ImageView icon = icon(name,38,tint);
        icon.setPadding(dp(8),dp(8),dp(8),dp(8));
        icon.setBackground(theme.shape(SettingsTheme.blend(theme.surface,tint,.12f),19,19));
        return icon;
    }

    void ripple(View view, int color, int top, int bottom) {
        GradientDrawable fill = theme.shape(color, top, bottom);
        view.setBackground(new RippleDrawable(ColorStateList.valueOf(
                AmbientTheme.withAlpha(theme.primary, 52)), fill, theme.shape(-1, top, bottom)));
    }

    ImageView iconButton(String name, String description, View.OnClickListener listener) {
        ImageView button = icon(name, 48, theme.text);
        button.setPadding(dp(12),dp(12),dp(12),dp(12));
        button.setContentDescription(description);
        button.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        button.setFocusable(true);
        ripple(button, 0, 24, 24);
        button.setOnClickListener(listener);
        return button;
    }

    LinearLayout toolbar(String title, View.OnClickListener back, boolean showBack) {
        LinearLayout bar = layout(true);
        bar.setBackgroundColor(theme.background);
        bar.setPadding(dp(6),dp(6),dp(12),dp(6));
        if (showBack) bar.addView(iconButton("arrow_back", I18n.tr("hud_link.back"), back));
        TextView t = label(title, 21, theme.text, true);
        t.setPadding(dp(showBack ? 4 : 12),dp(6),0,dp(6));
        t.setAccessibilityHeading(true);
        bar.addView(t, new LinearLayout.LayoutParams(0,WRAP_CONTENT,1));
        return bar;
    }

    void section(LinearLayout parent, String title) {
        TextView t = label(title,14,theme.primary,true);
        t.setAccessibilityHeading(true);
        t.setPadding(dp(12),dp(24),dp(8),dp(BLOCK_GAP));
        parent.addView(t, MATCH_PARENT, WRAP_CONTENT);
    }

    static final class Item extends LinearLayout {
        Item(Context context) { super(context); }
    }

    Item item(LinearLayout root, boolean horizontal) {
        Item row = new Item(context);
        row.setOrientation(horizontal ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPaddingRelative(dp(16),dp(14),dp(16),dp(14));
        row.setMinimumHeight(dp(58));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT);
        root.addView(row, lp);
        ripple(row, theme.surface, 18, 18);
        return row;
    }

    LinearLayout row(LinearLayout root, String name) {
        Item row = item(root, true);
        TextView label = label(name,16,theme.text,false);
        label.setPaddingRelative(0,0,dp(12),0);
        row.addView(label, new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1));
        return row;
    }

    TextView choice(LinearLayout parent, String title, java.util.function.Consumer<TextView> click) {
        Item row = item(parent, true);
        LinearLayout labels = layout(false);
        labels.addView(label(title,16,theme.text,false));
        TextView value = label("",14,theme.primary,true);
        value.setPadding(0,dp(5),0,0);
        labels.addView(value);
        labels.setPaddingRelative(0,0,dp(8),0);
        row.addView(labels,new LinearLayout.LayoutParams(0,WRAP_CONTENT,1));
        row.addView(icon("chevron_right",22,theme.secondary));
        row.setOnClickListener(v -> click.accept(value));
        row.setFocusable(true);
        return value;
    }

    void group(LinearLayout root) {
        View previous = null;
        boolean first = true;
        for (int i=0; i<=root.getChildCount(); i++) {
            View view = root.getChildAt(i);
            if (view != null && view.getVisibility()==View.GONE) continue;
            Item current = view instanceof Item ? (Item)view : null;
            if (previous instanceof Item) {
                ripple(previous, theme.surface, first ? 20 : INNER_RADIUS, current == null ? 20 : INNER_RADIUS);
            }
            // Skip hidden rows when deciding where a preview ends and a group begins.
            if (current != null) {
                int gap = dp(ROW_GAP);
                if (previous == null || previous.isAccessibilityHeading()) {
                    gap = 0;
                } else if (!(previous instanceof Item) && !(previous instanceof TextView)) {
                    ViewGroup.MarginLayoutParams above = (ViewGroup.MarginLayoutParams) previous.getLayoutParams();
                    gap = Math.max(0, dp(BLOCK_GAP) - above.bottomMargin);
                }
                LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) current.getLayoutParams();
                if (lp.topMargin != gap) {
                    lp.topMargin = gap;
                    current.setLayoutParams(lp);
                }
            }
            first = !(previous instanceof Item);
            previous = view;
        }
    }

    private GradientDrawable track(boolean on) {
        GradientDrawable d = theme.shape(on ? theme.primary : theme.raised,16,16);
        if (!on) d.setStroke(dp(2), theme.secondary);
        d.setSize(dp(52),dp(32));
        d.setPadding(dp(4),0,dp(4),0);
        return d;
    }

    // Keep identical intrinsic dimensions in both states. Switch uses them for dragging
    // and for its travel range. Only the circle itself changes size.
    private android.graphics.drawable.Drawable thumb(boolean on) {
        android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        paint.setColor(on ? theme.onPrimary : theme.secondary);
        return new android.graphics.drawable.ShapeDrawable() {
            @Override public int getIntrinsicWidth() { return dp(22); }
            @Override public int getIntrinsicHeight() { return dp(32); }
            @Override public void draw(android.graphics.Canvas canvas) {
                android.graphics.Rect bounds = getBounds();
                canvas.drawCircle(bounds.exactCenterX(),bounds.exactCenterY(),dp(on ? 11 : 8),paint);
            }
        };
    }

    Switch toggle() {
        Switch control = new Switch(context);
        control.setShowText(false);
        control.setSplitTrack(false);
        control.setSwitchMinWidth(dp(52));
        control.setMinHeight(dp(48));
        control.setBackground(null);
        StateListDrawable tracks = new StateListDrawable(), thumbs = new StateListDrawable();
        for (boolean on : new boolean[]{true,false}) {
            int[] state = on ? new int[]{android.R.attr.state_checked} : new int[0];
            tracks.addState(state, track(on));
            thumbs.addState(state, thumb(on));
        }
        control.setTrackTintList(null);
        control.setThumbTintList(null);
        control.setTrackDrawable(tracks);
        control.setThumbDrawable(thumbs);
        return control;
    }

    void bindSwitch(LinearLayout row, Switch control) {
        row.setOnClickListener(v -> { if (control.isEnabled()) control.performClick(); });
        row.setFocusable(true);
        control.setFocusable(false);
        control.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        row.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override public void onInitializeAccessibilityNodeInfo(View v, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(v, info);
                info.setClassName(Switch.class.getName());
                info.setEnabled(control.isEnabled());
                if (row.getChildAt(0) instanceof TextView)
                    info.setText(((TextView) row.getChildAt(0)).getText());
                info.setCheckable(true);
                info.setChecked(control.isChecked());
            }
        });
    }

    /** Search targets are resolved on the live page, after conditional rows and translations. */
    static void reveal(android.widget.ScrollView page, String target) {
        ViewGroup root = (ViewGroup)page.getChildAt(0);
        String folded = SettingsCatalog.fold(target);
        for (int i=0; i<root.getChildCount(); i++) {
            View row = root.getChildAt(i);
            if (!hasLabel(row,folded)) continue;
            page.scrollTo(0,Math.max(0,row.getTop()-page.getHeight()/4));
            row.setPressed(true);
            row.postDelayed(() -> row.setPressed(false),350);
            row.sendAccessibilityEvent(android.view.accessibility.AccessibilityEvent.TYPE_VIEW_FOCUSED);
            return;
        }
        page.scrollTo(0,0);
    }

    private static boolean hasLabel(View view, String target) {
        if (view.getVisibility() != View.VISIBLE) return false;
        if (view instanceof TextView)
            return SettingsCatalog.fold(((TextView)view).getText().toString()).equals(target);
        if (view instanceof ViewGroup) {
            ViewGroup parent = (ViewGroup)view;
            for (int i=0; i<parent.getChildCount(); i++)
                if (hasLabel(parent.getChildAt(i),target)) return true;
        }
        return false;
    }
}
