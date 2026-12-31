// SPDX-License-Identifier: GPL-3.0-only
package app.lensenhanced;

import android.graphics.*;
import android.graphics.drawable.*;
import android.os.Build;
import android.text.TextUtils;
import android.view.*;
import android.widget.*;
import static app.lensenhanced.ReviewIcon.Symbol.*;

/** Photo first, with a fixed bottom sheet. Only the preview handles image gestures. */
final class ReviewScreen extends LinearLayout {
    private Appearance colors;
    private final TextView title;
    private boolean showingImage;
    private static final int MATCH = LayoutParams.MATCH_PARENT, WRAP = LayoutParams.WRAP_CONTENT;
    final CropView preview;
    final Pill action, provider, cancel;
    final ImageButton close, settings, gallery, camera, rotate;
    final CodeChip chip;
    final TextView status;
    private final LinearLayout sheet;
    private final TextView empty;
    private final boolean compact, blackDefault;
    private final int gap;

    ReviewScreen(SearchActivity activity, Choice.Flags flags) {
        super(activity);
        blackDefault = flags.enabled("black");
        compact = flags.enabled("compact");
        boolean hasCamera = flags.enabled("camera");
        gap = dp(compact || getResources().getConfiguration().screenHeightDp < 480 ? 4 : 12);
        setOrientation(VERTICAL);
        setWillNotDraw(false);
        LinearLayout bar = row(this);
        bar.setPadding(dp(8), gap / 2, dp(8), gap / 2);
        close = icon(bar, "Close");
        title = text(flags.enabled("delens") ? "DeLens" : "Lens Enhanced", 20);
        title.setTypeface(Appearance.MEDIUM);
        bar.addView(title, new LayoutParams(0, WRAP, 1));
        settings = icon(bar, "Settings");

        FrameLayout stage = new FrameLayout(activity);
        addView(stage, new LayoutParams(MATCH, 0, 1));
        preview = new CropView(activity);
        stage.addView(preview, new FrameLayout.LayoutParams(MATCH, MATCH));
        empty = text(compact ? "" : "Choose a photo to review", 16);
        empty.setCompoundDrawablePadding(dp(16));
        stage.addView(empty, new FrameLayout.LayoutParams(MATCH, WRAP, Gravity.CENTER));

        sheet = new LinearLayout(activity);
        sheet.setOrientation(VERTICAL);
        sheet.setGravity(Gravity.CENTER_HORIZONTAL);
        addView(sheet, new LayoutParams(MATCH, WRAP));
        sheet.setPadding(dp(16), gap, dp(16), gap);
        LinearLayout switches = row(sheet);
        switches.getLayoutParams().width = WRAP;
        gallery = icon(switches, "Choose another image");
        camera = icon(switches, "Local camera");
        camera.setVisibility(hasCamera ? VISIBLE : GONE);
        provider = pill(15);
        provider.setMinWidth(dp(156));
        provider.setMaxLines(1);
        provider.setEllipsize(TextUtils.TruncateAt.END);
        provider.setContentDescription("Search engine");
        LayoutParams pillParams = new LayoutParams(WRAP, dp(48), 1);
        pillParams.setMargins(dp(4),0,dp(4),0);
        switches.addView(provider, pillParams);
        rotate = icon(switches, "Rotate image");
        chip = new CodeChip(activity);
        FrameLayout.LayoutParams placement = new FrameLayout.LayoutParams(WRAP, WRAP, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        placement.setMargins(dp(12), 0, dp(12), dp(16));
        stage.addView(chip, placement);
        action = pill(16);
        action.setFilterTouchesWhenObscured(true);
        cancel = pill(16);
        cancel.setText("Cancel");
        cancel.setVisibility(GONE);
        for (Button button : new Button[]{action, cancel}) {
            LayoutParams lp = new LayoutParams(MATCH, WRAP);
            lp.topMargin = gap;
            button.setMinHeight(dp(compact ? 48 : 56));
            sheet.addView(button, lp);
        }
        status = text("", 12);
        status.setAccessibilityLiveRegion(ACCESSIBILITY_LIVE_REGION_POLITE);
        status.setPadding(0, gap, 0, 0);
        sheet.addView(status, new LayoutParams(MATCH, WRAP));

        Window window = activity.getWindow();
        if (Build.VERSION.SDK_INT >= 30) window.setDecorFitsSystemWindows(false);
        else window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        window.setStatusBarColor(Color.TRANSPARENT);
        window.setNavigationBarColor(Color.TRANSPARENT);
        setOnApplyWindowInsetsListener((v, insets) -> {
            setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                    insets.getSystemWindowInsetRight(), 0);
            sheet.setPadding(dp(16), gap, dp(16), gap + insets.getSystemWindowInsetBottom());
            return insets;
        });
        style(new Appearance(activity, blackDefault, flags.enabled("glass")));
    }

    void style(Appearance a) {
        colors = a;
        setBackgroundColor(a.base);
        int r = dp(28);
        GradientDrawable panel = a.reviewPanel(dp(1));
        panel.setCornerRadii(new float[]{r,r,r,r,0,0,0,0});
        sheet.setBackground(panel);
        title.setTextColor(a.text);
        status.setTextColor(a.muted);
        empty.setTextColor(a.muted);
        empty.setCompoundDrawables(null, glyph(PHOTO, a.primary, 48), null, null);
        tint(close, CLOSE, a.text);
        tint(settings, SETTINGS, a.text);
        tint(camera, CAMERA, a.muted);
        tint(gallery, PHOTO, a.muted);
        tint(rotate, ROTATE, a.muted);
        provider.setTextColor(a.onTone);
        provider.setBackground(a.control(a.tone, a.onTone, dp(32), dp(1)));
        stylePill(action, a.primary, a.onPrimary);
        stylePill(cancel, a.raised, a.text);
        chip.style(a);
        a.bars(((SearchActivity)getContext()).getWindow());
        invalidate();
    }

    private void tint(ImageButton button, ReviewIcon.Symbol symbol, int color) {
        button.setImageDrawable(glyph(symbol, color, 24));
        button.setBackground(Appearance.ripple(Color.TRANSPARENT, color, dp(28)));
    }

    private void stylePill(Button b, int base, int ink) {
        b.setTextColor(ink);
        b.setBackground(Appearance.ripple(base, ink, dp(32)));
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (colors.dark && !colors.black) preview.drawBackdrop(canvas, getWidth(), sheet.getTop() + dp(28));
        if (colors.glass && !colors.black && showingImage) {
            // The existing eight-pixel thumbnail supplies colour behind the sheet only.
            // Keep the original image, crop transform, AMOLED blacks and camera surface intact.
            canvas.save();
            canvas.clipRect(0, sheet.getTop(), getWidth(), getHeight());
            // Preserve image colour behind glass, with contrast for the active theme.
            preview.drawBackdrop(canvas, getWidth(), getHeight(),
                    colors.dark ? 0x6606090e : 0x66ffffff);
            canvas.restore();
        }
    }

    void render(boolean hasImage, Choice chosen, int engines, boolean enabled) {
        invalidate();
        if (hasImage && !showingImage) Appearance.enter(sheet);
        showingImage = hasImage;
        preview.setVisibility(hasImage ? VISIBLE : GONE);
        empty.setVisibility(hasImage ? GONE : VISIBLE);
        close.setContentDescription(hasImage ? "Clear image" : "Close");
        boolean open = !hasImage && chosen == Choice.TINEYE;
        gallery.setVisibility(hasImage || open ? VISIBLE : GONE);
        rotate.setVisibility(hasImage ? VISIBLE : GONE);
        boolean active = chosen != Choice.ASK && chosen != Choice.SCAN;
        String label = chosen == Choice.YANDEX ? "Yandex" : chosen == Choice.BING ? "Bing" :
                chosen == Choice.GOOGLE ? "Google Lens" : chosen == Choice.TINEYE ? "TinEye" : "Engine";
        provider.setVisibility(engines == 0 ? GONE : VISIBLE);
        provider.setText(label);
        provider.setContentDescription(active ? "Search engine, " + chosen.label : "Choose a search engine");
        boolean canSwitch = engines > 1 || !active;
        provider.setEnabled(canSwitch);
        provider.decorate(glyph(GLOBE, colors.onTone, 20), canSwitch ? glyph(DOWN, colors.onTone, 16) : null);
        String caption;
        ReviewIcon.Symbol symbol = SEARCH;
        if (!hasImage && !open) {
            caption = "Choose image";
            symbol = PHOTO;
        } else if (chosen == Choice.SCAN) {
            caption = "";
        } else if (chosen == Choice.TINEYE) caption = "Open TinEye website";
        else if (chosen == Choice.ASK) caption = "Choose search engine";
        else caption = "Search with " + label;
        action.setVisibility(hasImage && chosen == Choice.SCAN ? GONE : VISIBLE);
        action.setText(caption);
        action.setEnabled(enabled);
        action.setAlpha(enabled ? 1f : .5f);
        action.decorate(glyph(symbol, colors.onPrimary, 20), null);
        status.setText(!enabled ? "No provider or local tool selected." :
                !hasImage ? "Local images  ·  No automatic uploads" :
                chosen == Choice.TINEYE ? "Manual website only. No photo is sent." :
                chosen == Choice.SCAN ? "Automatic code detection  ·  On device" :
                chosen == Choice.GOOGLE ? "Search shares the selected area with the Google app." :
                chosen == Choice.ASK ? "Choose an engine before searching." :
                "Search shares the selected area and your IP.");
    }

    // The existing external Custom Tab requests a dark toolbar and white close icon.
    int surfaceColor() { return colors.black ? Color.BLACK : 0xff202329; }

    void searching(Choice choice) {
        // Keep Search in place. A second touch at the same location must not cancel or resubmit.
        cancel.setVisibility(GONE);
        action.setVisibility(VISIBLE);
        action.setEnabled(false);
        action.setAlpha(.85f);
        action.setText(choice == Choice.YANDEX ? "Searching Yandex…" : "Searching Bing…");
        Drawable progress = new ProgressBar(getContext(), null,
                android.R.attr.progressBarStyleSmall).getIndeterminateDrawable();
        if (progress != null) {
            progress = progress.mutate();
            progress.setBounds(0, 0, dp(20), dp(20));
            progress.setTint(colors.onPrimary);
        }
        action.decorate(progress, null);
        close.setContentDescription("Cancel search");
        close.setEnabled(true);
    }

    void busy(boolean value) {
        enable(this, !value);
        action.setVisibility(value ? GONE : VISIBLE);
        cancel.setVisibility(value ? VISIBLE : GONE);
        cancel.setEnabled(true);
        if (value) empty.setVisibility(GONE);
    }

    private static void enable(ViewGroup group, boolean enabled) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            child.setEnabled(enabled);
            if (child instanceof ViewGroup) enable((ViewGroup) child, enabled);
        }
    }

    private LinearLayout row(LinearLayout parent) {
        LinearLayout row = new LinearLayout(getContext());
        row.setGravity(Gravity.CENTER);
        parent.addView(row, new LayoutParams(MATCH, WRAP));
        return row;
    }
    private TextView text(String value, int size) {
        TextView view = new TextView(getContext());
        view.setGravity(Gravity.CENTER);
        view.setTextSize(size);
        view.setText(value);
        return view;
    }
    private ReviewIcon glyph(ReviewIcon.Symbol s, int tint, int size) {
        return new ReviewIcon(s, tint, dp(size));
    }
    private ImageButton icon(LinearLayout parent, String description) {
        ImageButton view = new ImageButton(getContext());
        view.setContentDescription(description);
        view.setScaleType(ImageView.ScaleType.CENTER);
        Appearance.press(view);
        parent.addView(view, new LayoutParams(dp(48), dp(48)));
        return view;
    }
    // Group the glyphs with the text. Drop decorative icons before truncating an engine name.
    final class Pill extends Button {
        private Drawable start, end;
        Pill() { super(ReviewScreen.this.getContext()); }
        void decorate(Drawable first, Drawable last) {
            if (start instanceof Animatable) ((Animatable) start).stop();
            start = first;
            end = last;
            requestLayout();
        }
        private int space(Drawable icon) {
            return icon == null ? 0 : icon.getIntrinsicWidth() + getCompoundDrawablePadding();
        }
        @Override protected void onMeasure(int widthSpec, int heightSpec) {
            int width = MeasureSpec.getSize(widthSpec);
            if (MeasureSpec.getMode(widthSpec) != MeasureSpec.EXACTLY)
                width = Math.min(getMinWidth(), width);
            int free = width - (int) Math.ceil(getPaint().measureText(getText().toString())) - dp(4);
            Drawable first = free >= space(start) + space(end) + dp(12) ? start : null;
            Drawable last = free >= space(end) + dp(12) ? end : null;
            Drawable[] current = getCompoundDrawablesRelative();
            if (current[0] != first || current[2] != last) {
                setCompoundDrawablesRelative(first, null, last, null);
                if (first instanceof Animatable) ((Animatable) first).start();
            }
            int padding = Math.max(dp(6), (free - space(first) - space(last)) / 2);
            setPadding(padding, dp(4), padding, dp(4));
            super.onMeasure(widthSpec, heightSpec);
        }
    }
    private Pill pill(int size) {
        Pill b = new Pill();
        b.setAllCaps(false);
        b.setGravity(Gravity.CENTER);
        b.setTextSize(size);
        b.setTypeface(Appearance.MEDIUM);
        b.setLetterSpacing(0);
        Appearance.press(b);
        b.setMinWidth(0);
        b.setBackgroundTintList(null);
        b.setPadding(dp(12), dp(4), dp(12), dp(4));
        b.setCompoundDrawablePadding(dp(8));
        return b;
    }
    private int dp(float value) { return Math.round(value * getResources().getDisplayMetrics().density); }
}
