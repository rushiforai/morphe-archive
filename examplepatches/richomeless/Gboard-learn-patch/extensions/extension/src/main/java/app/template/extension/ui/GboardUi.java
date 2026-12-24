package app.template.extension.ui;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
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
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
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
import android.widget.AbsListView;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/**
 * One look for every screen of this patch bundle, built to match Gboard's own settings screens:
 * the same Material You surface colours Gboard uses (surface container background, bright cards),
 * a round tonal back button, a large title that shrinks into the top bar while you scroll,
 * accent section labels, rows grouped in rounded cards and Material 3 switches.
 *
 * Usage in an Activity with a plain column of rows:
 * <pre>
 *   GboardUi ui = GboardUi.begin(this);   // BEFORE super.onCreate
 *   super.onCreate(state);
 *   ui.configureWindow();
 *   LinearLayout root = ui.root("Title");
 *   LinearLayout column = ui.column();
 *   ...
 *   ui.addScrolling(root, column);        // adds the large title and the scrolling
 *   setContentView(root);
 * </pre>
 * Usage with a long list (a ListView):
 * <pre>
 *   LinearLayout root = ui.root("Title");
 *   LinearLayout header = ui.listHeader();  // holds the large title, add more views to it
 *   ListView list = new ListView(this);
 *   ui.attachList(root, list, header);      // BEFORE list.setAdapter
 *   list.setAdapter(adapter);
 * </pre>
 * Text colours are always fully opaque theme colours (no alpha tricks).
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
    public static final int ICON_DIGITS = 7;

    public static final int KIND_SINGLE = 0;
    public static final int KIND_TOP = 1;
    public static final int KIND_MIDDLE = 2;
    public static final int KIND_BOTTOM = 3;

    /** Height of the top bar (back button row), below the status bar. */
    private static final int TOOLBAR_DP = 60;
    /** The large title area is at least this tall, the title sits at its bottom. */
    private static final int TITLE_MIN_DP = 128;
    private static final int TITLE_BOTTOM_DP = 18;

    public final Activity activity;
    public final boolean night;
    /** Screen background (Material "surface container"). */
    public final int background;
    /** Rows and cards (Material "surface bright"). */
    public final int card;
    /** Round back button and other small controls (Material "surface container highest"). */
    public final int container;
    public final int textPrimary;
    public final int textSecondary;
    public final int outline;
    public final int iconColor;
    public final int accent;
    public final int onAccent;
    public final int ripple;

    private final Drawable.ConstantState[] backgrounds = new Drawable.ConstantState[4];

    private String titleText = "";
    private TextView smallTitle;
    private TextView largeTitle;
    private final List<View> bottomViews = new ArrayList<>();
    private final List<Integer> bottomExtras = new ArrayList<>();
    private int bottomInset;

    private GboardUi(Activity activity, boolean night) {
        this.activity = activity;
        this.night = night;
        // The same dynamic colours Gboard uses (Android 14+); fixed fallbacks otherwise.
        background = sys("surface_container", night ? 0xFF261C1C : 0xFFF9EBEA);
        card = sys("surface_bright", night ? 0xFF413634 : 0xFFFFF8F7);
        container = sys("surface_container_highest", night ? 0xFF3C3131 : 0xFFEFDFDE);
        textPrimary = sys("on_surface", night ? 0xFFF1DEDE : 0xFF231919);
        textSecondary = sys("on_surface_variant", night ? 0xFFD7C2C2 : 0xFF534342);
        outline = sys("outline", night ? 0xFFA08B8B : 0xFF857372);
        accent = sys("primary", night ? 0xFFFEB2B2 : 0xFF904A45);
        onAccent = sys("on_primary", night ? 0xFF670012 : 0xFFFFFFFF);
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

    private int sys(String name, int fallback) {
        if (Build.VERSION.SDK_INT >= 34) {
            try {
                String full = "system_" + name + (night ? "_dark" : "_light");
                int id = activity.getResources().getIdentifier(full, "color", "android");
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

    /** Edge-to-edge window: status bar in the screen's colour, see-through navigation bar. */
    @SuppressWarnings("deprecation")
    public void configureWindow() {
        Window window = activity.getWindow();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false);
        }
        window.setStatusBarColor(background);
        window.setNavigationBarColor(Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                ? Color.TRANSPARENT : background);
        if (Build.VERSION.SDK_INT >= 29) {
            window.setNavigationBarContrastEnforced(false);
        }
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

    /**
     * The top bar keeps clear of the status bar, the lists scroll under the navigation bar (their
     * bottom padding follows it) and the whole screen shrinks above the on-screen keyboard.
     */
    private void handleInsets(View root) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            return; // The system already keeps the content clear of the bars.
        }
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            android.graphics.Insets bars = insets.getInsets(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            android.graphics.Insets ime = insets.getInsets(WindowInsets.Type.ime());
            view.setPadding(bars.left, bars.top, bars.right, ime.bottom);
            bottomInset = ime.bottom > 0 ? 0 : bars.bottom;
            for (int i = 0; i < bottomViews.size(); i++) {
                applyBottom(bottomViews.get(i), bottomExtras.get(i));
            }
            return insets;
        });
    }

    private void applyBottom(View view, int extraDp) {
        view.setPadding(view.getPaddingLeft(), view.getPaddingTop(), view.getPaddingRight(),
                bottomInset + dp(extraDp));
    }

    private void registerBottom(View view, int extraDp) {
        bottomViews.add(view);
        bottomExtras.add(extraDp);
        applyBottom(view, extraDp);
    }

    // ---- Screen skeleton ----

    /**
     * Screen root: the top bar with the round back button and the small title (it fades in when
     * the large title has scrolled away). Add the content below it, or use addScrolling /
     * attachList, which also put the large title at the top of the scrolling content.
     */
    public LinearLayout root(String title) {
        titleText = title;
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(background);

        FrameLayout bar = new FrameLayout(activity);
        bar.setBackgroundColor(background);

        ImageView back = new ImageView(activity);
        back.setImageDrawable(icon(ICON_BACK));
        back.setScaleType(ImageView.ScaleType.CENTER);
        back.setContentDescription("Back");
        back.setBackground(new RippleDrawable(ColorStateList.valueOf(ripple),
                oval(container), oval(Color.WHITE)));
        back.setOnClickListener(v -> activity.finish());
        FrameLayout.LayoutParams backParams = new FrameLayout.LayoutParams(dp(36), dp(36));
        backParams.setMarginStart(dp(16));
        backParams.topMargin = dp(17);
        bar.addView(back, backParams);

        smallTitle = text(title, 20, textPrimary);
        smallTitle.setGravity(Gravity.CENTER_VERTICAL);
        smallTitle.setSingleLine(true);
        smallTitle.setEllipsize(TextUtils.TruncateAt.END);
        smallTitle.setAlpha(0f);
        FrameLayout.LayoutParams titleParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(36));
        titleParams.setMarginStart(dp(78));
        titleParams.setMarginEnd(dp(16));
        titleParams.topMargin = dp(17);
        bar.addView(smallTitle, titleParams);

        root.addView(bar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(TOOLBAR_DP)));

        handleInsets(root);
        return root;
    }

    /** The large screen title, at the bottom of a tall area, like Gboard's settings. */
    private TextView newLargeTitle(int startPaddingDp) {
        TextView title = text(titleText, 32, textPrimary);
        title.setGravity(Gravity.BOTTOM | Gravity.START);
        title.setMinHeight(dp(TITLE_MIN_DP));
        title.setPaddingRelative(dp(startPaddingDp), dp(8), dp(24), dp(TITLE_BOTTOM_DP));
        largeTitle = title;
        return title;
    }

    /** Fades the small title in once the large one has scrolled under the top bar. */
    private void onScrolled(int offset) {
        if (smallTitle == null || largeTitle == null) {
            return;
        }
        int height = largeTitle.getHeight();
        if (height == 0) {
            return;
        }
        float start = height - dp(TITLE_BOTTOM_DP) - dp(30);
        float alpha = (offset - start) / dp(24);
        smallTitle.setAlpha(alpha < 0f ? 0f : (alpha > 1f ? 1f : alpha));
    }

    /** Vertical column with the side margins of Gboard's settings. */
    public LinearLayout column() {
        LinearLayout column = new LinearLayout(activity);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPaddingRelative(dp(16), 0, dp(16), 0);
        return column;
    }

    /**
     * Puts a column into a scroll view that fills the rest of the screen, under the large title
     * (which scrolls away and turns into the small title in the top bar).
     */
    public void addScrolling(LinearLayout root, View content) {
        LinearLayout wrapper = new LinearLayout(activity);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        wrapper.addView(newLargeTitle(24), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        wrapper.addView(content, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        ScrollView scroll = new ScrollView(activity);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        scroll.setVerticalScrollBarEnabled(true);
        // Like Gboard's own settings: the scroll thumb hugs the screen edge, not the padding.
        scroll.setScrollBarStyle(View.SCROLLBARS_OUTSIDE_OVERLAY);
        scroll.addView(wrapper, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        scroll.setOnScrollChangeListener((v, scrollX, scrollY, oldX, oldY) -> onScrolled(scrollY));
        registerBottom(scroll, 24);
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
    }

    /** Header of a long list: starts with the large title; add the other header views to it. */
    public LinearLayout listHeader() {
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.VERTICAL);
        header.addView(newLargeTitle(8), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return header;
    }

    /**
     * Fills the rest of the screen with the list, the header scrolling with it. Call it before
     * list.setAdapter. The list gets the 16dp side margins, so rows need none of their own.
     */
    public void attachList(LinearLayout root, ListView list, View header) {
        list.addHeaderView(header, null, false);
        list.setPadding(dp(16), 0, dp(16), 0);
        list.setClipToPadding(false);
        list.setVerticalScrollBarEnabled(true);
        // Outside the 16dp side padding, on the screen edge like Gboard's own lists.
        list.setScrollBarStyle(View.SCROLLBARS_OUTSIDE_OVERLAY);
        list.setHeaderDividersEnabled(false);
        list.setFooterDividersEnabled(false);
        list.setDivider(new ColorDrawable(Color.TRANSPARENT));
        list.setDividerHeight(dp(2));
        list.setSelector(new ColorDrawable(Color.TRANSPARENT));
        list.setOnScrollListener(new AbsListView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(AbsListView view, int scrollState) {
            }

            @Override
            public void onScroll(AbsListView view, int first, int visible, int total) {
                if (first > 0) {
                    onScrolled(Integer.MAX_VALUE / 2);
                    return;
                }
                View top = view.getChildAt(0);
                onScrolled(top == null ? 0 : -top.getTop());
            }
        });
        registerBottom(list, 24);
        root.addView(list, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
    }

    /** Params for a direct child of a list header (the list already has the side margins). */
    public LinearLayout.LayoutParams headerParams(int topDp, int bottomDp) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(topDp);
        params.bottomMargin = dp(bottomDp);
        return params;
    }

    /** Params for a direct child of the screen root, with the 16dp side margins. */
    public LinearLayout.LayoutParams wrapParams(int topDp, int bottomDp) {
        LinearLayout.LayoutParams params = headerParams(topDp, bottomDp);
        params.setMarginStart(dp(16));
        params.setMarginEnd(dp(16));
        return params;
    }

    /** Params for a view that takes the rest of the screen, with the 16dp side margins. */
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

    /** Small accent label above a group of rows ("Suggestions", "Spelling & grammar"). */
    public TextView sectionHeader(CharSequence value) {
        TextView view = text(value, 12, accent);
        view.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        view.setPaddingRelative(dp(8), dp(24), dp(8), dp(10));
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
        row.setMinimumHeight(dp(64));
        row.setPaddingRelative(dp(16), dp(12), dp(16), dp(12));
        row.setClickable(true);

        if (iconType != ICON_NONE) {
            ImageView icon = new ImageView(activity);
            icon.setImageDrawable(icon(iconType));
            LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dp(24), dp(24));
            iconParams.setMarginEnd(dp(16));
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
        params.bottomMargin = dp(8);
        parent.addView(box, params);
        return new Group(box);
    }

    // ---- Switch ----

    /** Gboard's Material 3 switch: a pill with a thumb that carries a check or a cross. */
    public M3Switch switchView(boolean checked) {
        return new M3Switch(activity, checked, accent, onAccent, container, outline);
    }

    /** 52 x 32dp Material 3 switch. It does not handle taps itself: the row around it does. */
    public static final class M3Switch extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path mark = new Path();
        private final RectF rect = new RectF();
        private final int on;
        private final int onThumb;
        private final int off;
        private final int outline;
        private final float density;
        private boolean checked;
        private float progress;
        private ValueAnimator animator;

        M3Switch(Context context, boolean checked, int on, int onThumb, int off, int outline) {
            super(context);
            this.on = on;
            this.onThumb = onThumb;
            this.off = off;
            this.outline = outline;
            this.density = context.getResources().getDisplayMetrics().density;
            this.checked = checked;
            this.progress = checked ? 1f : 0f;
        }

        public boolean isChecked() {
            return checked;
        }

        public void setChecked(boolean value, boolean animate) {
            if (value == checked && animator == null) {
                return;
            }
            checked = value;
            if (animator != null) {
                animator.cancel();
                animator = null;
            }
            float target = value ? 1f : 0f;
            if (!animate) {
                progress = target;
                invalidate();
                return;
            }
            ValueAnimator anim = ValueAnimator.ofFloat(progress, target);
            anim.setDuration(160);
            anim.addUpdateListener(a -> {
                progress = (Float) a.getAnimatedValue();
                invalidate();
            });
            animator = anim;
            anim.start();
        }

        @Override
        protected void onDetachedFromWindow() {
            super.onDetachedFromWindow();
            if (animator != null) {
                animator.cancel();
                animator = null;
                progress = checked ? 1f : 0f;
            }
        }

        @Override
        protected void onMeasure(int widthSpec, int heightSpec) {
            setMeasuredDimension(Math.round(52 * density), Math.round(32 * density));
        }

        private static int mix(int from, int to, float t) {
            int a = Math.round(Color.alpha(from) + (Color.alpha(to) - Color.alpha(from)) * t);
            int r = Math.round(Color.red(from) + (Color.red(to) - Color.red(from)) * t);
            int g = Math.round(Color.green(from) + (Color.green(to) - Color.green(from)) * t);
            int b = Math.round(Color.blue(from) + (Color.blue(to) - Color.blue(from)) * t);
            return Color.argb(a, r, g, b);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            float radius = h / 2f;

            // Track.
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(mix(off, on, progress));
            rect.set(0, 0, w, h);
            canvas.drawRoundRect(rect, radius, radius, paint);
            if (progress < 1f) {
                float stroke = 2 * density;
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(stroke);
                paint.setColor(outline);
                paint.setAlpha(Math.round(255 * (1f - progress)));
                rect.set(stroke / 2, stroke / 2, w - stroke / 2, h - stroke / 2);
                canvas.drawRoundRect(rect, radius - stroke / 2, radius - stroke / 2, paint);
                paint.setAlpha(255);
            }

            // Thumb.
            float thumbRadius = 12 * density;
            float left = 4 * density + thumbRadius;
            float right = w - 4 * density - thumbRadius;
            float cx = left + (right - left) * progress;
            float cy = h / 2f;
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(mix(outline, onThumb, progress));
            canvas.drawCircle(cx, cy, thumbRadius, paint);

            // Cross (off) and check mark (on), cross-fading.
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2 * density);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            if (progress < 1f) {
                paint.setColor(off);
                paint.setAlpha(Math.round(255 * (1f - progress)));
                float s = 3.5f * density;
                canvas.drawLine(cx - s, cy - s, cx + s, cy + s, paint);
                canvas.drawLine(cx - s, cy + s, cx + s, cy - s, paint);
            }
            if (progress > 0f) {
                paint.setColor(on);
                paint.setAlpha(Math.round(255 * progress));
                mark.reset();
                mark.moveTo(cx - 4.5f * density, cy + 0.5f * density);
                mark.lineTo(cx - 1.5f * density, cy + 3.5f * density);
                mark.lineTo(cx + 4.5f * density, cy - 3f * density);
                canvas.drawPath(mark, paint);
            }
            paint.setAlpha(255);
        }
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
                case ICON_DIGITS:
                    paint.setStyle(Paint.Style.FILL);
                    paint.setTextSize(10f);
                    paint.setTextAlign(Paint.Align.CENTER);
                    paint.setFakeBoldText(true);
                    canvas.drawText("123", 12, 15.5f, paint);
                    paint.setFakeBoldText(false);
                    paint.setStyle(Paint.Style.STROKE);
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
