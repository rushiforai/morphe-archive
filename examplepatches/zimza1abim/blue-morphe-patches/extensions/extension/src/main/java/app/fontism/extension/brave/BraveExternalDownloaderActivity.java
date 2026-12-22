package app.fontism.extension.brave;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.animation.ValueAnimator;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.text.InputType;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.animation.OvershootInterpolator;
import android.view.animation.PathInterpolator;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/**
 * Brave-styled dialogs for the external downloader: the downloader app setting, the minimum size
 * setting and the "Download with" picker for one download. The activity is translucent and draws
 * a dialog card with Brave's theme and color resources, taken from Brave's settings activity.
 */
public final class BraveExternalDownloaderActivity extends Activity {
    static final String EXTRA_MODE = "mode";
    static final String EXTRA_TOKEN = "token";
    static final String MODE_APP = "app";
    static final String MODE_SIZE = "size";
    static final String MODE_PICK = "pick";

    private static final String BRAVE_SETTINGS = "org.chromium.chrome.browser.settings.BraveSettingsActivity";

    private static final long[] SIZES = {
            0L,
            1024L * 1024L,
            5L * 1024L * 1024L,
            10L * 1024L * 1024L,
            50L * 1024L * 1024L,
            100L * 1024L * 1024L,
    };

    private static final int SCRIM_ALPHA = 0x80;
    /** Material 3 emphasized easing. */
    private static final PathInterpolator EMPHASIZED_DECELERATE = new PathInterpolator(0.05f, 0.7f, 0.1f, 1f);
    private static final PathInterpolator EMPHASIZED_ACCELERATE = new PathInterpolator(0.3f, 0f, 0.8f, 0.15f);

    private boolean dark;
    private boolean closing;
    private FrameLayout scrim;
    private LinearLayout sheet;
    private static final int TILE_DP = 80;
    private static final int SHEET_BOTTOM_DP = 12;

    static void openSize(Context context) {
        Intent intent = new Intent();
        intent.setClassName(context.getPackageName(), BraveExternalDownloaderActivity.class.getName());
        intent.putExtra(EXTRA_MODE, MODE_SIZE);
        if (!(context instanceof Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
    }

    /** Brave's light or dark setting applies to Brave's activities only; follow it here too. */
    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        Boolean night = BraveExternalDownloader.braveNight(base);
        if (night == null) return;
        Configuration override = new Configuration();
        override.uiMode = (base.getResources().getConfiguration().uiMode & ~Configuration.UI_MODE_NIGHT_MASK)
                | (night ? Configuration.UI_MODE_NIGHT_YES : Configuration.UI_MODE_NIGHT_NO);
        applyOverrideConfiguration(override);
    }

    @Override
    protected void onCreate(Bundle state) {
        applyBraveTheme();
        super.onCreate(state);
        dark = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        Window window = getWindow();
        // Brave's theme is opaque with a title; the manifest theme already made the activity
        // translucent, so keep the window transparent and untitled for the dialog card.
        window.requestFeature(Window.FEATURE_NO_TITLE);
        window.setFormat(PixelFormat.TRANSLUCENT);
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        // The sheet draws its own scrim so it can fade in with the slide.
        window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        window.setWindowAnimations(0);
        overridePendingTransition(0, 0);
        String mode = getIntent() == null ? MODE_APP : getIntent().getStringExtra(EXTRA_MODE);
        if (MODE_SIZE.equals(mode)) showSizes();
        else if (MODE_PICK.equals(mode)) showPicker();
        else showApps();
    }

    /** Brave's settings theme, so theme-backed Brave colors resolve as in Brave's own dialogs. */
    private void applyBraveTheme() {
        try {
            int theme = getPackageManager()
                    .getActivityInfo(new ComponentName(this, BRAVE_SETTINGS), 0)
                    .getThemeResource();
            if (theme == 0) theme = getApplicationInfo().theme;
            if (theme != 0) setTheme(theme);
        } catch (Throwable ignored) {
        }
    }

    @Override
    protected void onDestroy() {
        if (!isChangingConfigurations()) dismissPicker();
        super.onDestroy();
    }

    /** Closing the picker without a choice cancels the pending download. */
    private void dismissPicker() {
        Intent intent = getIntent();
        if (intent != null && MODE_PICK.equals(intent.getStringExtra(EXTRA_MODE))) {
            BraveExternalDownloader.dismissPending(intent.getStringExtra(EXTRA_TOKEN));
        }
    }

    private void showPicker() {
        final String token = getIntent() == null ? null : getIntent().getStringExtra(EXTRA_TOKEN);
        List<BraveExternalDownloader.AppChoice> apps = BraveExternalDownloader.pickerApps(this, token);
        List<View> tiles = new ArrayList<>();
        for (final BraveExternalDownloader.AppChoice app : apps) {
            tiles.add(tile(appIcon(app.packageName), app.label, false, () -> {
                BraveExternalDownloader.choosePending(token, app.packageName);
                finish();
            }));
        }
        View body = tiles.isEmpty()
                ? note(BraveStrings.get(this, "brave_external_downloader_none", "No downloader app found"))
                : grid(tiles);
        show(BraveStrings.get(this, "brave_external_downloader_chooser", "Download with"), body,
                "Brave", BraveStrings.get(this, "brave_external_downloader_keep", "Download in Brave"), false,
                () -> {
                    BraveExternalDownloader.keepInBrave(token);
                    finish();
                });
    }

    private void showApps() {
        String current = BraveExternalDownloader.chosenPackage(this);
        List<View> tiles = new ArrayList<>();
        tiles.add(tile(askIcon(), BraveStrings.get(this, "brave_external_downloader_ask", "Always ask"),
                current.isEmpty(), () -> savePackage("")));
        for (final BraveExternalDownloader.AppChoice app : BraveExternalDownloader.downloaders(this)) {
            tiles.add(tile(appIcon(app.packageName), app.label, current.equals(app.packageName),
                    () -> savePackage(app.packageName)));
        }
        LinearLayout body = column();
        body.addView(grid(tiles));
        if (tiles.size() == 1) {
            body.addView(note(BraveStrings.get(this, "brave_external_downloader_none", "No downloader app found")));
        }
        show(BraveStrings.get(this, "brave_external_downloader_app", "Downloader app"), body,
                null, null, false, null);
    }

    private void showSizes() {
        long current = BraveExternalDownloader.minSize(this);
        LinearLayout list = column();
        boolean preset = false;
        for (long size : SIZES) {
            final long value = size;
            String label = size == 0L
                    ? BraveStrings.get(this, "brave_external_downloader_size_all", "All files")
                    : (size / (1024L * 1024L)) + " MiB";
            preset |= size == current;
            list.addView(choiceRow(label, size == current, () -> saveSize(value)));
        }
        EditText custom = new EditText(this);
        custom.setInputType(InputType.TYPE_CLASS_NUMBER);
        custom.setSingleLine(true);
        custom.setHint(BraveStrings.get(this, "brave_external_downloader_size_custom", "Custom MiB"));
        if (!preset && current > 0 && current % (1024L * 1024L) == 0) {
            custom.setText(String.valueOf(current / (1024L * 1024L)));
        }
        styleField(custom);
        group(list);
        list.setPadding(dp(12), 0, dp(12), 0);
        LinearLayout.LayoutParams field = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        field.setMargins(0, dp(8), 0, 0);
        list.addView(custom, field);
        String saveLabel = BraveStrings.get(this, "brave_external_downloader_size_save", "Save");
        show(BraveStrings.get(this, "brave_external_downloader_size", "Minimum size"), list,
                saveLabel, saveLabel, true, () -> {
                    String text = custom.getText() == null ? "" : custom.getText().toString().trim();
                    if (text.isEmpty()) {
                        finish();
                        return;
                    }
                    try {
                        long mib = Long.parseLong(text);
                        if (mib < 0 || mib > 102400) return;
                        saveSize(mib * 1024L * 1024L);
                    } catch (NumberFormatException ignored) {
                    }
                });
    }

    private void savePackage(String packageName) {
        BraveExternalDownloader.prefs(this).edit()
                .putString(BraveExternalDownloader.KEY_PACKAGE, packageName)
                .apply();
        finish();
    }

    private void saveSize(long bytes) {
        BraveExternalDownloader.prefs(this).edit()
                .putLong(BraveExternalDownloader.KEY_MIN_SIZE, bytes)
                .apply();
        finish();
    }

    // ── Sheet ───────────────────────────────────────────────────────────────────────────────────

    /**
     * A bottom sheet on the screen's bottom edge, like the system share sheet: drag handle, a header row with the title and
     * an optional pill button, then the body (an app grid or a list). It slides up over a fading
     * scrim and slides down when it closes. Colors come from Brave's dialog and accent colors, light or dark as
     * Brave draws them.
     */
    private void show(String title, View body, String chip, String chipDescription, boolean filled,
            Runnable action) {
        scrim = new FrameLayout(this);
        scrim.setBackgroundColor(Color.BLACK);
        scrim.getBackground().setAlpha(0);
        scrim.setOnClickListener(v -> finish());

        sheet = new LinearLayout(this);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setClickable(true);
        GradientDrawable background = new GradientDrawable();
        background.setColor(sheetColor());
        float big = dp(28);
        background.setCornerRadii(new float[] {big, big, big, big, 0, 0, 0, 0});
        sheet.setBackground(background);
        sheet.setElevation(dp(8));
        sheet.setPadding(0, 0, 0, dp(SHEET_BOTTOM_DP));

        View handle = new View(this);
        GradientDrawable handleShape = new GradientDrawable();
        handleShape.setColor(withAlpha(textColor().getDefaultColor(), 0.4f));
        handleShape.setCornerRadius(dp(2));
        handle.setBackground(handleShape);
        LinearLayout.LayoutParams handleParams = new LinearLayout.LayoutParams(dp(32), dp(4));
        handleParams.gravity = Gravity.CENTER_HORIZONTAL;
        handleParams.setMargins(0, dp(8), 0, dp(6));
        sheet.addView(handle, handleParams);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setMinimumHeight(dp(48));
        header.setPadding(dp(20), 0, dp(16), 0);
        TextView heading = new TextView(this);
        heading.setText(title);
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        heading.setTypeface(weight(500));
        heading.setTextColor(textColor());
        heading.setSingleLine(true);
        heading.setEllipsize(TextUtils.TruncateAt.END);
        header.addView(heading, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (chip != null && action != null) {
            TextView button = new TextView(this);
            button.setText(chip);
            button.setContentDescription(chipDescription);
            button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            button.setTypeface(weight(500));
            button.setGravity(Gravity.CENTER);
            button.setMinHeight(dp(36));
            button.setPadding(dp(16), 0, dp(16), 0);
            int chipColor = filled ? accent() : blend(sheetColor(), accent(), dark ? 0.24f : 0.14f);
            int chipText = filled ? onAccent() : (dark ? accent() : blend(accent(), Color.BLACK, 0.25f));
            button.setTextColor(chipText);
            if (!filled) {
                DownloadArrow arrow = new DownloadArrow(chipText);
                arrow.setBounds(0, 0, dp(16), dp(16));
                button.setCompoundDrawablesRelative(arrow, null, null, null);
                button.setCompoundDrawablePadding(dp(4));
            }
            button.setBackground(new RippleDrawable(rippleColor(), shape(chipColor, 0, 0, true),
                    shape(Color.WHITE, 0, 0, true)));
            button.setOnClickListener(v -> action.run());
            squish(button);
            LinearLayout.LayoutParams chipParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, dp(36));
            chipParams.setMarginStart(dp(12));
            header.addView(button, chipParams);
        }
        sheet.addView(header);

        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroll.setClipToPadding(false);
        scroll.setPadding(0, dp(4), 0, 0);
        scroll.addView(body);
        sheet.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        // Attached to the bottom edge across the screen (up to tablet width), like the system
        // share sheet and Brave's own bottom sheets.
        DisplayMetrics metrics = getResources().getDisplayMetrics();
        int width = Math.min(metrics.widthPixels, dp(640));
        FrameLayout.LayoutParams sheetParams =
                new FrameLayout.LayoutParams(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        sheetParams.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        scrim.addView(sheet, sheetParams);
        // The window is edge to edge: the sheet runs under the navigation bar and pads its
        // content above it.
        scrim.setOnApplyWindowInsetsListener((view, insets) -> {
            int top;
            int bottom;
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
                top = bars.top;
                bottom = bars.bottom;
            } else {
                top = insets.getSystemWindowInsetTop();
                bottom = insets.getSystemWindowInsetBottom();
            }
            view.setPadding(0, top, 0, 0);
            sheet.setPadding(0, 0, 0, dp(SHEET_BOTTOM_DP) + bottom);
            return insets;
        });
        sheet.setVisibility(View.INVISIBLE);
        sheet.post(() -> {
            // Many apps scroll inside the sheet; it stays near half the screen like the share sheet.
            int max = Math.min(
                    scrim.getHeight() - scrim.getPaddingTop() - dp(56),
                    Math.round(scrim.getHeight() * 0.6f));
            if (max > 0 && sheet.getHeight() > max) {
                sheetParams.height = max;
                sheet.setLayoutParams(sheetParams);
            }
            sheet.setTranslationY(sheet.getHeight() + dp(32));
            sheet.setVisibility(View.VISIBLE);
            sheet.animate().translationY(0f).setDuration(450).setInterpolator(EMPHASIZED_DECELERATE).start();
            ValueAnimator fade = ValueAnimator.ofInt(0, SCRIM_ALPHA);
            fade.setDuration(300);
            fade.addUpdateListener(a -> scrim.getBackground().setAlpha((int) a.getAnimatedValue()));
            fade.start();
        });
        setContentView(scrim);
    }

    /** Slide the sheet down and fade the scrim, then close. */
    @Override
    public void finish() {
        if (closing) return;
        closing = true;
        dismissPicker();
        if (sheet == null || scrim == null || sheet.getHeight() == 0) {
            finishNow();
            return;
        }
        sheet.animate()
                .translationY(sheet.getHeight() + dp(32))
                .setDuration(220)
                .setInterpolator(EMPHASIZED_ACCELERATE)
                .withEndAction(this::finishNow)
                .start();
        ValueAnimator fade = ValueAnimator.ofInt(scrim.getBackground().getAlpha(), 0);
        fade.setDuration(220);
        fade.addUpdateListener(a -> scrim.getBackground().setAlpha((int) a.getAnimatedValue()));
        fade.start();
    }

    private void finishNow() {
        super.finish();
        overridePendingTransition(0, 0);
    }

    /** Tiles in one row that scrolls sideways; the sheet never grows taller with more apps. */
    private View grid(List<View> tiles) {
        android.widget.HorizontalScrollView scroller = new android.widget.HorizontalScrollView(this);
        scroller.setHorizontalScrollBarEnabled(false);
        scroller.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroller.setClipToPadding(false);
        scroller.setPadding(dp(8), 0, dp(8), 0);
        // Few apps sit centered; more than fit scroll sideways, the last one cut at the edge.
        scroller.setFillViewport(true);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_HORIZONTAL);
        for (View tile : tiles) {
            LinearLayout.LayoutParams cell = new LinearLayout.LayoutParams(dp(TILE_DP), ViewGroup.LayoutParams.WRAP_CONTENT);
            row.addView(tile, cell);
        }
        scroller.addView(row, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return scroller;
    }

    /** An app tile: icon above a name of up to two lines; a selected tile takes an accent background. */
    private View tile(View icon, String text, boolean selected, Runnable action) {
        LinearLayout tile = new LinearLayout(this);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.CENTER_HORIZONTAL);
        tile.setPadding(dp(4), dp(8), dp(4), dp(8));
        int color = selected ? blend(sheetColor(), accent(), dark ? 0.26f : 0.16f) : sheetColor();
        tile.setBackground(new RippleDrawable(rippleColor(), shape(color, dp(16), dp(16), false),
                shape(Color.WHITE, dp(16), dp(16), false)));
        tile.setOnClickListener(v -> action.run());
        tile.setContentDescription(text);
        if (selected) tile.setSelected(true);
        squish(tile);
        tile.addView(icon, new LinearLayout.LayoutParams(dp(52), dp(52)));
        TextView name = new TextView(this);
        name.setText(text);
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        name.setLineSpacing(0f, 1.1f);
        name.setTextColor(selected ? ColorStateList.valueOf(dark ? accent() : blend(accent(), Color.BLACK, 0.25f))
                : textColor());
        if (selected) name.setTypeface(weight(500));
        name.setGravity(Gravity.CENTER_HORIZONTAL);
        // Two lines for every tile keeps the row's height the same whatever the names are.
        name.setMinLines(2);
        name.setMaxLines(2);
        name.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nameParams.topMargin = dp(6);
        tile.addView(name, nameParams);
        return tile;
    }

    private View appIcon(String packageName) {
        ImageView icon = new ImageView(this);
        try {
            icon.setImageDrawable(getPackageManager().getApplicationIcon(packageName));
        } catch (PackageManager.NameNotFoundException ignored) {
        }
        icon.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dp(16));
            }
        });
        icon.setClipToOutline(true);
        return icon;
    }

    /** "Always ask": a question mark on an accent-tinted square, the size of an app icon. */
    private View askIcon() {
        TextView icon = new TextView(this);
        icon.setText("?");
        icon.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24);
        icon.setTypeface(weight(500));
        icon.setGravity(Gravity.CENTER);
        icon.setTextColor(dark ? accent() : blend(accent(), Color.BLACK, 0.25f));
        icon.setBackground(shape(blend(sheetColor(), accent(), dark ? 0.24f : 0.16f), dp(16), dp(16), false));
        return icon;
    }

    /** Download arrow drawn as rounded strokes, for the "Brave" button. */
    private final class DownloadArrow extends android.graphics.drawable.Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Path path = new android.graphics.Path();

        DownloadArrow(int color) {
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override
        public void draw(Canvas canvas) {
            android.graphics.Rect b = getBounds();
            float u = Math.min(b.width(), b.height()) / 24f;
            float cx = b.exactCenterX();
            float cy = b.exactCenterY();
            paint.setStrokeWidth(2.4f * u);
            path.reset();
            path.moveTo(cx, cy - 8f * u);
            path.lineTo(cx, cy + 4f * u);
            path.moveTo(cx - 5f * u, cy - u);
            path.lineTo(cx, cy + 4f * u);
            path.lineTo(cx + 5f * u, cy - u);
            path.moveTo(cx - 7f * u, cy + 9f * u);
            path.lineTo(cx + 7f * u, cy + 9f * u);
            canvas.drawPath(path, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(android.graphics.ColorFilter filter) {
            paint.setColorFilter(filter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    private LinearLayout column() {
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        return list;
    }

    /** Rounds a group's rows: large outer corners, small inner ones, as in Material 3 lists. */
    private void group(LinearLayout list) {
        int count = list.getChildCount();
        int index = 0;
        for (int i = 0; i < count; i++) {
            View child = list.getChildAt(i);
            if (!(child.getTag() instanceof Row)) continue;
            Row row = (Row) child.getTag();
            boolean first = index == 0;
            boolean last = i == count - 1 || !(list.getChildAt(i + 1).getTag() instanceof Row);
            int top = first ? dp(18) : dp(4);
            int bottom = last ? dp(18) : dp(4);
            int color = row.selected ? blend(rowColor(), accent(), dark ? 0.26f : 0.16f) : rowColor();
            child.setBackground(new RippleDrawable(rippleColor(), shape(color, top, bottom, false),
                    shape(Color.WHITE, top, bottom, false)));
            if (!first) ((LinearLayout.LayoutParams) child.getLayoutParams()).topMargin = dp(2);
            index++;
        }
    }

    private View choiceRow(String text, boolean selected, Runnable action) {
        LinearLayout row = rowContainer(selected, action);
        row.addView(label(text), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(radio(selected));
        return row;
    }

    private static final class Row {
        final boolean selected;

        Row(boolean selected) {
            this.selected = selected;
        }
    }

    private LinearLayout rowContainer(boolean selected, Runnable action) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(50));
        row.setPadding(dp(14), dp(8), dp(16), dp(8));
        row.setTag(new Row(selected));
        row.setOnClickListener(v -> action.run());
        row.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        squish(row);
        return row;
    }

    private View radio(boolean selected) {
        RadioMark mark = new RadioMark(this, selected, accent(), withAlpha(textColor().getDefaultColor(), 0.6f));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(20), dp(20));
        params.setMarginStart(dp(12));
        mark.setLayoutParams(params);
        return mark;
    }

    private TextView label(String text) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        view.setTypeface(weight(500));
        view.setTextColor(textColor());
        view.setSingleLine(true);
        view.setEllipsize(TextUtils.TruncateAt.END);
        return view;
    }

    private TextView note(String text) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        view.setTextColor(secondaryTextColor());
        view.setGravity(Gravity.CENTER_HORIZONTAL);
        view.setPadding(dp(16), dp(16), dp(16), dp(16));
        return view;
    }

    /** A filled text field with a rounded outline, Material 3 style. */
    private void styleField(EditText field) {
        field.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        field.setTextColor(textColor());
        field.setHintTextColor(secondaryTextColor());
        field.setPadding(dp(16), dp(12), dp(16), dp(12));
        GradientDrawable box = new GradientDrawable();
        box.setColor(rowColor());
        box.setCornerRadius(dp(16));
        box.setStroke(dp(1), withAlpha(textColor().getDefaultColor(), 0.25f));
        GradientDrawable focused = new GradientDrawable();
        focused.setColor(rowColor());
        focused.setCornerRadius(dp(16));
        focused.setStroke(dp(2), accent());
        android.graphics.drawable.StateListDrawable states = new android.graphics.drawable.StateListDrawable();
        states.addState(new int[] {android.R.attr.state_focused}, focused);
        states.addState(new int[0], box);
        field.setBackground(states);
        if (Build.VERSION.SDK_INT >= 29) field.setTextCursorDrawable(null);
    }

    /** Pressed views shrink a little and spring back, as Material 3 Expressive controls do. */
    @SuppressWarnings("ClickableViewAccessibility")
    private void squish(View view) {
        view.setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    v.animate().scaleX(0.97f).scaleY(0.97f).setDuration(120)
                            .setInterpolator(EMPHASIZED_DECELERATE).start();
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    v.animate().scaleX(1f).scaleY(1f).setDuration(350)
                            .setInterpolator(new OvershootInterpolator(2.5f)).start();
                    break;
                default:
                    break;
            }
            return false;
        });
    }

    private GradientDrawable shape(int color, int top, int bottom, boolean pill) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        if (pill) {
            drawable.setCornerRadius(dp(100));
        } else {
            drawable.setCornerRadii(new float[] {top, top, top, top, bottom, bottom, bottom, bottom});
        }
        return drawable;
    }

    private Typeface weight(int weight) {
        if (Build.VERSION.SDK_INT >= 28) return Typeface.create(Typeface.DEFAULT, weight, false);
        return weight >= 500 ? Typeface.create("sans-serif-medium", Typeface.NORMAL) : Typeface.DEFAULT;
    }

    /** Material 3 radio indicator: a ring, filled with a dot when selected. */
    private static final class RadioMark extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final boolean selected;
        private final int on;
        private final int off;

        RadioMark(Context context, boolean selected, int on, int off) {
            super(context);
            this.selected = selected;
            this.on = on;
            this.off = off;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float size = Math.min(getWidth(), getHeight());
            float u = size / 24f;
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2f * u);
            paint.setColor(selected ? on : off);
            canvas.drawCircle(cx, cy, 9f * u, paint);
            if (selected) {
                paint.setStyle(Paint.Style.FILL);
                canvas.drawCircle(cx, cy, 5f * u, paint);
            }
        }
    }

    // ── Colors ──────────────────────────────────────────────────────────────────────────────────

    /** Brave's dialog surface: the sheet itself. */
    private int sheetColor() {
        ColorStateList color = braveColor("dialog_bg_color");
        int base = color != null ? color.getDefaultColor() : (dark ? 0xff1b1b1f : 0xfff7f7fb);
        // Light sheets take a faint accent tint so the white rows stand out from them.
        return dark ? base : blend(base, accent(), 0.06f);
    }

    /** Row containers: a step brighter than the sheet in dark mode, Brave's surface in light. */
    private int rowColor() {
        ColorStateList color = braveColor("dialog_bg_color");
        int base = color != null ? color.getDefaultColor() : (dark ? 0xff1b1b1f : 0xffffffff);
        return dark ? blend(base, Color.WHITE, 0.08f) : blend(base, Color.WHITE, 0.7f);
    }

    private ColorStateList rippleColor() {
        return ColorStateList.valueOf(withAlpha(textColor().getDefaultColor(), 0.12f));
    }

    private ColorStateList textColor() {
        ColorStateList color = braveColor("default_text_color_list_baseline");
        return color != null ? color : ColorStateList.valueOf(dark ? 0xffe6e1e5 : 0xff1c1b1f);
    }

    private ColorStateList secondaryTextColor() {
        ColorStateList color = braveColor("default_text_color_secondary_list_baseline");
        return color != null ? color : ColorStateList.valueOf(dark ? 0xffcac4d0 : 0xff49454f);
    }

    /** Brave's accent, which follows the system's dynamic colors like Brave's own dialogs. */
    private int accent() {
        ColorStateList color = braveColor("default_text_color_accent1_tint_list");
        return color != null ? color.getDefaultColor() : (dark ? 0xffa8c7fa : 0xff0b57d0);
    }

    /** Text on a filled accent button: dark on a light accent, white on a deep one. */
    private int onAccent() {
        int a = accent();
        double luminance = (0.299 * Color.red(a) + 0.587 * Color.green(a) + 0.114 * Color.blue(a)) / 255d;
        return luminance > 0.6 ? blend(a, Color.BLACK, 0.8f) : Color.WHITE;
    }

    private static int blend(int from, int to, float amount) {
        float keep = 1f - amount;
        return Color.argb(
                Color.alpha(from),
                Math.round(Color.red(from) * keep + Color.red(to) * amount),
                Math.round(Color.green(from) * keep + Color.green(to) * amount),
                Math.round(Color.blue(from) * keep + Color.blue(to) * amount));
    }

    private static int withAlpha(int color, float alpha) {
        return (color & 0x00ffffff) | (Math.round(alpha * 255) << 24);
    }

    /** A Brave color resource by name, resolved against Brave's theme; null when it is missing. */
    private ColorStateList braveColor(String name) {
        try {
            int id = getResources().getIdentifier(name, "color", getPackageName());
            if (id == 0) return null;
            return getResources().getColorStateList(id, getTheme());
        } catch (Throwable ignored) {
            return null;
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
