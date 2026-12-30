// Based on SysAdminDoc/HushMessenger (GPL-3.0), extensions/messenger/src/main/java/app/hushmessenger/extension/SettingsUi.java:
// framework-only view builders (text, headings, cards, ripple + focus-ring backgrounds, 48 dp buttons, styled
// Switch); modified 2026-10-14: minSdk 23 guards (accessibility heading on API 28+), RTL-safe relative padding
// and alignment, Palette tokens, no field/pseudo-locale helpers. 2026-11-11 (readability): sentence-case
// 16 sp headings in the text colour, 14 sp two-line descriptions in Palette.secondary, the row "on" marker.

package app.template.extension.hevalcontrols.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

/** Framework-only view builders, so the screen needs no host resources. */
final class Views {
    final Context context;
    final Palette palette;

    Views(Context context, Palette palette) {
        this.context = context;
        this.palette = palette;
    }

    int dp(int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    LinearLayout column() {
        LinearLayout view = new LinearLayout(context);
        view.setOrientation(LinearLayout.VERTICAL);
        return view;
    }

    LinearLayout row() {
        LinearLayout view = new LinearLayout(context);
        view.setOrientation(LinearLayout.HORIZONTAL);
        view.setGravity(Gravity.CENTER_VERTICAL);
        return view;
    }

    TextView text(CharSequence value, int sizeSp, int color, boolean bold) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(sizeSp);
        view.setTextColor(color);
        view.setTypeface(Typeface.create(bold ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL));
        view.setIncludeFontPadding(false);
        view.setLineSpacing(dp(2), 1);
        view.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        view.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
        return view;
    }

    /**
     * A row description: 14 sp in the secondary colour. With {@code maxLines} above 0 it is cut
     * with an ellipsis; the row's spoken description must then carry the full text.
     */
    TextView description(CharSequence value, int maxLines) {
        TextView view = text(value, 14, palette.secondary, false);
        if (maxLines > 0) {
            view.setMaxLines(maxLines);
            view.setEllipsize(TextUtils.TruncateAt.END);
        }
        return view;
    }

    static void markHeading(View view) {
        if (Build.VERSION.SDK_INT >= 28) view.setAccessibilityHeading(true);
    }

    GradientDrawable shape(int fill, int border, int radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(fill);
        drawable.setCornerRadius(dp(radiusDp));
        if (border != 0) drawable.setStroke(dp(1), border);
        return drawable;
    }

    /** Ripple with a visible focus ring for keyboard and switch-access users. */
    Drawable interactive(int fill, int border, int radiusDp, int focus) {
        StateListDrawable states = new StateListDrawable();
        GradientDrawable focused = shape(fill, focus, radiusDp);
        focused.setStroke(dp(2), focus);
        states.addState(new int[] {android.R.attr.state_focused}, focused);
        states.addState(new int[] {}, shape(fill, border, radiusDp));
        return new RippleDrawable(ColorStateList.valueOf(palette.ripple), states, shape(0xffffffff, 0, radiusDp));
    }

    Button button(String title) {
        Button view = new Button(context);
        view.setText(title);
        view.setTextSize(14);
        view.setAllCaps(false);
        view.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        view.setTextColor(new ColorStateList(new int[][] {{-android.R.attr.state_enabled}, {}},
                new int[] {palette.muted, palette.accent}));
        view.setMinHeight(dp(48));
        view.setMinimumHeight(dp(48));
        view.setMinWidth(0);
        view.setMinimumWidth(0);
        view.setPaddingRelative(dp(14), dp(8), dp(14), dp(8));
        view.setBackground(interactive(palette.surface, palette.outline, 12, palette.accent));
        view.setStateListAnimator(null);
        return view;
    }

    Button primaryButton(String title) {
        Button view = button(title);
        view.setTextColor(palette.onAccent);
        view.setBackground(interactive(palette.accent, 0, 12, palette.outline));
        return view;
    }

    /** Adds [child] full width below the previous one. */
    void add(LinearLayout parent, View child, int topDp) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(topDp);
        parent.addView(child, params);
    }

    /**
     * A round thumb of {@code sizeDp}, centred in the 32 dp height of the track, with an optional icon on it.
     * Layer insets, not an InsetDrawable: that one reports its insets as optical insets, and Switch then
     * shrinks the track by them.
     */
    private Drawable thumb(int sizeDp, int color, Drawable icon) {
        GradientDrawable circle = shape(color, 0, sizeDp / 2);
        circle.setSize(dp(sizeDp), dp(sizeDp));
        LayerDrawable layers = new LayerDrawable(icon == null ? new Drawable[] {circle} : new Drawable[] {circle, icon});
        int inset = (dp(32) - dp(sizeDp)) / 2;
        layers.setLayerInset(0, inset, inset, inset, inset);
        if (icon != null) {
            int iconInset = (dp(32) - dp(16)) / 2;
            layers.setLayerInset(1, iconInset, iconInset, iconInset, iconInset);
        }
        return layers;
    }

    private Drawable track(int fill, int border) {
        GradientDrawable track = shape(fill, 0, 16);
        track.setStroke(dp(2), border);
        track.setSize(dp(52), dp(32));
        return track;
    }

    /** A row's background on the row surface with its own corner sizes, a ripple and a focus ring. */
    Drawable tile(int topDp, int bottomDp) {
        StateListDrawable states = new StateListDrawable();
        GradientDrawable focused = corners(palette.surface, topDp, bottomDp);
        focused.setStroke(dp(2), palette.accent);
        states.addState(new int[] {android.R.attr.state_focused}, focused);
        states.addState(new int[] {}, corners(palette.surface, topDp, bottomDp));
        return new RippleDrawable(ColorStateList.valueOf(palette.ripple), states, corners(0xffffffff, topDp, bottomDp));
    }

    GradientDrawable corners(int fill, int topDp, int bottomDp) {
        GradientDrawable drawable = shape(fill, 0, 0);
        float top = dp(topDp), bottom = dp(bottomDp);
        drawable.setCornerRadii(new float[] {top, top, top, top, bottom, bottom, bottom, bottom});
        return drawable;
    }

    /** An icon on a 40 dp circle; {@code hue} (0 to 359) gives it its own colour, -1 a neutral one. */
    ImageView badge(String icon, int hue) {
        ImageView view = new ImageView(context);
        view.setImageDrawable(Icons.of(icon, hue < 0 ? palette.text : palette.badgeIcon(hue), dp(22)));
        view.setScaleType(ImageView.ScaleType.CENTER);
        view.setBackground(shape(hue < 0 ? palette.surfaceVariant : palette.badge(hue), 0, 20));
        view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return view;
    }

    /** A Switch drawn from palette shapes, with a check mark while on; not focusable on its own (its row is). */
    @SuppressWarnings("deprecation")
    Switch toggle(boolean checked) {
        Switch view = new Switch(context);
        view.setShowText(false);
        view.setSplitTrack(false);
        view.setSwitchMinWidth(dp(52));
        view.setMinWidth(dp(52));
        view.setMinHeight(dp(48));
        view.setThumbTintList(null);
        view.setTrackTintList(null);
        int[] disabled = {-android.R.attr.state_enabled}, on = {android.R.attr.state_checked}, off = {};
        StateListDrawable thumbs = new StateListDrawable();
        thumbs.addState(disabled, thumb(16, palette.muted, null));
        thumbs.addState(on, thumb(24, palette.onAccent, Icons.of(Icons.CHECK, palette.accent, dp(16))));
        thumbs.addState(off, thumb(16, palette.outline, null));
        view.setThumbDrawable(thumbs);
        StateListDrawable tracks = new StateListDrawable();
        tracks.addState(on, track(palette.accent, palette.accent));
        tracks.addState(off, track(palette.surfaceVariant, palette.outline));
        view.setTrackDrawable(tracks);
        view.setChecked(checked);
        // The row carries focus, the click and the spoken description.
        view.setFocusable(false);
        view.setClickable(false);
        view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return view;
    }
}
