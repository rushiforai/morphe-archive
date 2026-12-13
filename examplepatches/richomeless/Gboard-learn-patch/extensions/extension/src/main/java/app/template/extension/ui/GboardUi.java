package app.template.extension.ui;

import android.app.Activity;
import android.app.Dialog;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/**
 * One look for every screen of this patch bundle, matching Gboard's own settings: the same
 * Material You colours as the phone's wallpaper palette (the same source Gboard uses), a large
 * title, and rows grouped in rounded cards (big outer corners, small corners between rows).
 *
 * Usage in an Activity:
 * <pre>
 *   GboardUi ui = GboardUi.begin(this);   // BEFORE super.onCreate
 *   super.onCreate(state);
 *   ui.configureWindow();
 *   LinearLayout root = ui.root("Title");
 *   ...
 *   setContentView(root);
 * </pre>
 * Text colours are always fully opaque theme colours (no alpha tricks), so all screens read the
 * same and nothing looks faded.
 */
public final class GboardUi {
    public static final int ICON_NONE = -1;
    public static final int ICON_BACK = 0;
    public static final int ICON_GLOBE = 1;
    public static final int ICON_WORDS = 2;
    public static final int ICON_UP = 3;
    public static final int ICON_DOWN = 4;
    public static final int ICON_LIST = 5;
    public static final int ICON_SEARCH = 6;

    public static final int KIND_SINGLE = 0;
    public static final int KIND_TOP = 1;
    public static final int KIND_MIDDLE = 2;
    public static final int KIND_BOTTOM = 3;

    public final Activity activity;
    public final boolean night;
    public final int background;
    public final int card;
    public final int textPrimary;
    public final int textSecondary;
    public final int iconColor;
    public final int accent;
    public final int ripple;

    private final Drawable.ConstantState[] backgrounds = new Drawable.ConstantState[4];

    private GboardUi(Activity activity, boolean night) {
        this.activity = activity;
        this.night = night;
        if (night) {
            background = color("system_neutral1_900", 0xFF261C1C);
            card = color("system_neutral2_800", 0xFF413737);
            textPrimary = color("system_neutral1_100", 0xFFEEDFDD);
            textSecondary = color("system_neutral2_200", 0xFFD8C2C0);
            accent = color("system_accent1_200", 0xFFFFB3AE);
        } else {
            background = color("system_neutral1_10", 0xFFFFFBFF);
            card = color("system_neutral1_50", 0xFFF6EDEB);
            textPrimary = color("system_neutral1_900", 0xFF201A1A);
            textSecondary = color("system_neutral2_700", 0xFF534341);
            accent = color("system_accent1_600", 0xFF904A45);
        }
        iconColor = textSecondary;
        ripple = (textPrimary & 0x00FFFFFF) | 0x1F000000;
    }

    /** Sets the theme and returns the helper. Call it BEFORE super.onCreate. */
    public static GboardUi begin(Activity activity) {
        boolean night = isNight(activity);
        activity.setTheme(night
                ? android.R.style.Theme_DeviceDefault_NoActionBar
                : android.R.style.Theme_DeviceDefault_Light_NoActionBar);
        return new GboardUi(activity, night);
    }

    public static boolean isNight(Activity activity) {
        return (activity.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    private int color(String name, int fallback) {
        if (Build.VERSION.SDK_INT >= 31) {
            try {
                int id = activity.getResources().getIdentifier(name, "color", "android");
                if (id != 0) {
                    return activity.getColor(id);
                }
            } catch (Throwable ignored) {
                // Use the fallback.
            }
        }
        return fallback;
    }

    public int dp(float value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                activity.getResources().getDisplayMetrics()));
    }

    // ---- Window ----

    /** Edge-to-edge window with system bars in the screen's background colour. */
    @SuppressWarnings("deprecation")
    public void configureWindow() {
        Window window = activity.getWindow();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false);
        }
        window.setStatusBarColor(background);
        window.setNavigationBarColor(background);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                // getDecorView() makes sure the window is set up: without it the controller of
                // the window is not there yet and getInsetsController() crashes.
                window.getDecorView();
                WindowInsetsController controller = window.getInsetsController();
                if (controller != null) {
                    int mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                            | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                    controller.setSystemBarsAppearance(night ? 0 : mask, mask);
                }
            } catch (Throwable ignored) {
                // Only the colour of the status bar icons; the screen works without it.
            }
        } else if (!night && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            View decor = window.getDecorView();
            int flags = decor.getSystemUiVisibility() | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
            decor.setSystemUiVisibility(flags);
        }
    }

    private void handleInsets(View root) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            return; // The system already keeps the content clear of the bars.
        }
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars()
                    | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
    }

    // ---- Screen skeleton ----

    /** Screen root: background, back arrow and the large title. Add the content below it. */
    public LinearLayout root(String title) {
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(background);

        ImageView back = new ImageView(activity);
        back.setImageDrawable(icon(ICON_BACK));
        back.setScaleType(ImageView.ScaleType.CENTER);
        back.setContentDescription("Back");
        back.setBackground(new RippleDrawable(ColorStateList.valueOf(ripple), null, oval(Color.WHITE)));
        back.setOnClickListener(v -> activity.finish());
        LinearLayout.LayoutParams backParams = new LinearLayout.LayoutParams(dp(48), dp(48));
        backParams.setMargins(dp(12), dp(8), 0, 0);
        root.addView(back, backParams);

        TextView heading = text(title, 28, textPrimary);
        heading.setPaddingRelative(dp(24), dp(12), dp(24), dp(16));
        root.addView(heading, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        handleInsets(root);
        return root;
    }

    /** Vertical column with the side margins of Gboard's settings. */
    public LinearLayout column() {
        LinearLayout column = new LinearLayout(activity);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPaddingRelative(dp(16), 0, dp(16), dp(24));
        return column;
    }

    /** Puts a column into a scroll view that fills the rest of the screen. */
    public void addScrolling(LinearLayout root, View content) {
        ScrollView scroll = new ScrollView(activity);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.addView(content, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
    }

    /** Params for a direct child of the screen root, with the 16dp side margins. */
    public LinearLayout.LayoutParams wrapParams(int topDp, int bottomDp) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMarginStart(dp(16));
        params.setMarginEnd(dp(16));
        params.topMargin = dp(topDp);
        params.bottomMargin = dp(bottomDp);
        return params;
    }

    /** Params for a list/grid that takes the rest of the screen, with the 16dp side margins. */
    public LinearLayout.LayoutParams fillParams() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        params.setMarginStart(dp(16));
        params.setMarginEnd(dp(16));
        return params;
    }

    // ---- Text ----

    public TextView text(CharSequence value, int sp, int color) {
        TextView view = new TextView(activity);
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        view.setTextColor(color);
        return view;
    }

    /** Explanation paragraph (14sp, secondary colour, aligned with the title). */
    public TextView hint(CharSequence value) {
        TextView view = text(value, 14, textSecondary);
        view.setPaddingRelative(dp(8), 0, dp(8), dp(16));
        view.setLineSpacing(0f, 1.1f);
        return view;
    }

    // ---- Cards and rows ----

    public GradientDrawable shape(int color, float radiusPx) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radiusPx);
        return drawable;
    }

    private GradientDrawable oval(int color) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.OVAL);
        drawable.setColor(color);
        return drawable;
    }

    private Drawable buildBackground(int kind) {
        float big = dp(24);
        float small = dp(4);
        float top = (kind == KIND_SINGLE || kind == KIND_TOP) ? big : small;
        float bottom = (kind == KIND_SINGLE || kind == KIND_BOTTOM) ? big : small;
        float[] radii = {top, top, top, top, bottom, bottom, bottom, bottom};
        GradientDrawable fill = new GradientDrawable();
        fill.setColor(card);
        fill.setCornerRadii(radii);
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadii(radii);
        return new RippleDrawable(ColorStateList.valueOf(ripple), fill, mask);
    }

    /** Card background for a row of the given kind (cached, safe to call for every list row). */
    public Drawable rowBackground(int kind) {
        if (backgrounds[kind] == null) {
            Drawable built = buildBackground(kind);
            Drawable.ConstantState state = built.getConstantState();
            if (state == null) {
                return built;
            }
            backgrounds[kind] = state;
        }
        return backgrounds[kind].newDrawable();
    }

    /** A rounded card for free content (for example a big number). */
    public LinearLayout card() {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(24), dp(20), dp(24), dp(20));
        card.setBackground(shape(this.card, dp(24)));
        return card;
    }

    /** A settings row: optional icon, title, optional summary. */
    public LinearLayout row(int iconType, CharSequence title, CharSequence summary) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(72));
        row.setPaddingRelative(dp(20), dp(14), dp(20), dp(14));
        row.setClickable(true);

        if (iconType != ICON_NONE) {
            ImageView icon = new ImageView(activity);
            icon.setImageDrawable(icon(iconType));
            LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dp(24), dp(24));
            iconParams.setMarginEnd(dp(24));
            row.addView(icon, iconParams);
        }

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(text(title, 16, textPrimary));
        if (summary != null && summary.length() > 0) {
            TextView summaryView = text(summary, 14, textSecondary);
            LinearLayout.LayoutParams summaryParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            summaryParams.topMargin = dp(2);
            texts.addView(summaryView, summaryParams);
        }
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return row;
    }

    /** Rows stacked in one rounded group, like the groups of Gboard's settings. */
    public final class Group {
        private final LinearLayout box;
        private final List<View> rows = new ArrayList<>();

        private Group(LinearLayout box) {
            this.box = box;
        }

        public Group add(View row) {
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (!rows.isEmpty()) {
                params.topMargin = dp(2);
            }
            box.addView(row, params);
            rows.add(row);
            restyle();
            return this;
        }

        private void restyle() {
            int count = rows.size();
            for (int i = 0; i < count; i++) {
                int kind = count == 1 ? KIND_SINGLE
                        : i == 0 ? KIND_TOP
                        : i == count - 1 ? KIND_BOTTOM : KIND_MIDDLE;
                rows.get(i).setBackground(rowBackground(kind));
            }
        }
    }

    public Group group(LinearLayout parent) {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(24);
        parent.addView(box, params);
        return new Group(box);
    }

    // ---- Search field, dialogs ----

    public EditText searchField(String hint) {
        EditText field = new EditText(activity);
        field.setHint(hint);
        field.setSingleLine(true);
        field.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        field.setTextColor(textPrimary);
        field.setHintTextColor(textSecondary);
        field.setBackground(shape(card, dp(28)));
        field.setPaddingRelative(dp(20), dp(14), dp(20), dp(14));
        field.setCompoundDrawablesRelativeWithIntrinsicBounds(
                icon(ICON_SEARCH), null, null, null);
        field.setCompoundDrawablePadding(dp(12));
        return field;
    }

    public int dialogTheme() {
        return night
                ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
    }

    /** Rounded dialog window in the card colour. Call right after dialog.show(). */
    public void styleDialog(Dialog dialog) {
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(shape(card, dp(28)));
        }
    }

    // ---- Icons ----

    public Drawable icon(int type) {
        return new Glyph(type, iconColor, dp(24));
    }

    /** Simple line icons drawn in code, so no resources are needed. 24x24 grid, 2 unit stroke. */
    private static final class Glyph extends Drawable {
        private final int type;
        private final int size;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        Glyph(int type, int color, int size) {
            this.type = type;
            this.size = size;
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2f);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override
        public int getIntrinsicWidth() {
            return size;
        }

        @Override
        public int getIntrinsicHeight() {
            return size;
        }

        private void poly(Canvas canvas, float... points) {
            Path path = new Path();
            path.moveTo(points[0], points[1]);
            for (int i = 2; i + 1 < points.length; i += 2) {
                path.lineTo(points[i], points[i + 1]);
            }
            canvas.drawPath(path, paint);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            if (bounds.isEmpty()) {
                return;
            }
            int save = canvas.save();
            canvas.translate(bounds.left, bounds.top);
            float scale = bounds.width() / 24f;
            canvas.scale(scale, scale);
            switch (type) {
                case ICON_BACK:
                    poly(canvas, 20, 12, 4, 12);
                    poly(canvas, 11, 5, 4, 12, 11, 19);
                    break;
                case ICON_GLOBE:
                    canvas.drawCircle(12, 12, 9, paint);
                    canvas.drawLine(3, 12, 21, 12, paint);
                    canvas.drawOval(new RectF(7.5f, 3, 16.5f, 21), paint);
                    break;
                case ICON_WORDS:
                    canvas.drawRoundRect(new RectF(3, 4, 21, 17), 3, 3, paint);
                    poly(canvas, 8, 17, 8, 21, 12, 17);
                    canvas.drawLine(7, 9, 17, 9, paint);
                    canvas.drawLine(7, 13, 13, 13, paint);
                    break;
                case ICON_UP:
                    canvas.drawLine(12, 16, 12, 4, paint);
                    poly(canvas, 6, 10, 12, 4, 18, 10);
                    canvas.drawLine(4, 20, 20, 20, paint);
                    break;
                case ICON_DOWN:
                    canvas.drawLine(12, 4, 12, 16, paint);
                    poly(canvas, 6, 10, 12, 16, 18, 10);
                    canvas.drawLine(4, 20, 20, 20, paint);
                    break;
                case ICON_LIST:
                    canvas.drawLine(9, 7, 20, 7, paint);
                    canvas.drawLine(9, 12, 20, 12, paint);
                    canvas.drawLine(9, 17, 20, 17, paint);
                    paint.setStyle(Paint.Style.FILL);
                    canvas.drawCircle(5, 7, 1.3f, paint);
                    canvas.drawCircle(5, 12, 1.3f, paint);
                    canvas.drawCircle(5, 17, 1.3f, paint);
                    paint.setStyle(Paint.Style.STROKE);
                    break;
                case ICON_SEARCH:
                    canvas.drawCircle(10, 10, 6, paint);
                    canvas.drawLine(14.5f, 14.5f, 20, 20, paint);
                    break;
                default:
                    break;
            }
            canvas.restoreToCount(save);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
            paint.setColorFilter(filter);
            invalidateSelf();
        }

        @Override
        @SuppressWarnings("deprecation")
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /** Shortens long single-line labels the same way everywhere. */
    public static void ellipsize(TextView view) {
        view.setSingleLine(true);
        view.setEllipsize(TextUtils.TruncateAt.END);
    }
}
