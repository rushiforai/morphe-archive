package app.mapsvoice.extension.settings;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/**
 * A settings panel in the middle of the screen (Android's dialog colours): a header with a back arrow and the title,
 * then rows with a title and a summary, a switch, or a choice mark.
 * <p>
 * Pages stack: a row can open another page; back (the arrow or the car's back key) closes the top one, and the page
 * under it shows its rows again with their new values.
 */
public final class SettingsPage {
    /** What a row shows and does. */
    public static final class Row {
        static final int OPEN = 0, SWITCH = 1, CHOICE = 2, INFO = 3, MOVE = 4, HEADER = 5, SEGMENTED = 6, NOTE = 7;
        final int kind;
        final String title, summary;
        final boolean checked;
        Runnable action;
        /** A {@link #SEGMENTED} row's choices, the one chosen and what picks one. */
        private String[] labels;
        private int chosen;
        private java.util.function.IntConsumer pick;
        final SwitchAction toggle;
        /** A {@link #MOVE} row's buttons, null when it can't go further. */
        private Runnable up, down;

        private Row(int kind, String title, String summary, boolean checked, Runnable action, SwitchAction toggle) {
            this.kind = kind;
            this.title = title;
            this.summary = summary;
            this.checked = checked;
            this.action = action;
            this.toggle = toggle;
        }

        /** A row that opens something (a page, a test). */
        public static Row open(String title, String summary, Runnable action) {
            return new Row(OPEN, title, summary, false, action, null);
        }

        /** An on/off row. */
        public static Row toggle(String title, String summary, boolean on, SwitchAction toggle) {
            return new Row(SWITCH, title, summary, on, null, toggle);
        }

        /** One choice of a list (marked when [chosen]). */
        public static Row choice(String title, String summary, boolean chosen, Runnable action) {
            return new Row(CHOICE, title, summary, chosen, action, null);
        }

        /** A row with buttons to move it up and down a list; null: it is the first or last. */
        public static Row move(String title, String summary, Runnable up, Runnable down) {
            Row row = new Row(MOVE, title, summary, false, null, null);
            row.up = up;
            row.down = down;
            return row;
        }

        /** The choices side by side, as buttons (like BYD Destroyer Assistant's settings), instead of a list on a page. */
        public static Row segmented(String title, String summary, String[] labels, int chosen, java.util.function.IntConsumer pick) {
            Row row = new Row(SEGMENTED, title, summary, false, null, null);
            row.labels = labels;
            row.chosen = chosen;
            row.pick = pick;
            return row;
        }

        /** A short explanation under the rows above it. */
        public static Row note(String text) {
            return new Row(NOTE, null, text, false, null, null);
        }

        /** A {@link #MOVE} row that also opens something when tapped. */
        public Row opens(Runnable open) {
            action = open;
            return this;
        }

        /** A group's name above its rows (owner, 2026-12-18: one page in groups, easier to find things). */
        public static Row header(String title) {
            return new Row(HEADER, title, null, false, null, null);
        }

        /** Text only. */
        public static Row info(String title, String summary) {
            return new Row(INFO, title, summary, false, null, null);
        }
    }

    public interface SwitchAction {
        void set(boolean on);
    }

    /** The rows of a page, built again each time the page shows (after a page above it closes). */
    public interface Rows {
        List<Row> build();
    }

    /** Opens a page over [host]; [sample] is a view of Maps' Settings screen to copy its look from (or null). */
    public static Page open(Activity host, View sample, String title, Rows rows) {
        // A page above another keeps its look (Maps' screen is under them by then).
        Style style = STACK.isEmpty() ? Style.of(host, sample) : STACK.get(STACK.size() - 1).style;
        Page page = new Page(host, style, title, rows);
        page.show();
        return page;
    }

    /** A page with a list of choices, closed when one is picked. */
    public static void choose(Activity host, View sample, String title, String[] labels, int chosen,
                              java.util.function.IntConsumer picked) {
        final Page[] page = new Page[1];
        page[0] = open(host, sample, title, () -> {
            List<Row> list = new ArrayList<>();
            for (int i = 0; i < labels.length; i++) {
                final int index = i;
                String[] parts = labels[i].split(": ", 2);
                list.add(Row.choice(parts[0], parts.length > 1 ? parts[1] : null, i == chosen, () -> {
                    page[0].close();
                    picked.accept(index);
                }));
            }
            return list;
        });
    }

    /** The open pages, top last (main thread). */
    private static final List<Page> STACK = new ArrayList<>();

    /** One open page. */
    public static final class Page {
        private final Activity host;
        private final Style style;
        private final Rows rows;
        private final Dialog dialog;
        private final LinearLayout list;

        private Page(Activity host, Style style, String title, Rows rows) {
            this.host = host;
            this.style = style;
            this.rows = rows;
            dialog = new Dialog(host, dialogTheme(host));
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

            // At most 90 % of the height Maps can use (1.1.12 cut the last row off: the window was shorter than
            // the list's own limit), and the list scrolls within it.
            android.graphics.Rect frame = new android.graphics.Rect();
            host.getWindow().getDecorView().getWindowVisibleDisplayFrame(frame);
            final int tallest = Math.round((frame.height() > 0 ? frame.height() : host.getResources().getDisplayMetrics().heightPixels) * 0.9f);
            LinearLayout root = new LinearLayout(host) {
                @Override
                protected void onMeasure(int widthSpec, int heightSpec) {
                    int size = MeasureSpec.getSize(heightSpec);
                    int max = MeasureSpec.getMode(heightSpec) == MeasureSpec.UNSPECIFIED ? tallest : Math.min(size, tallest);
                    super.onMeasure(widthSpec, MeasureSpec.makeMeasureSpec(max, MeasureSpec.AT_MOST));
                }
            };
            root.setOrientation(LinearLayout.VERTICAL);
            android.graphics.drawable.GradientDrawable panel = new android.graphics.drawable.GradientDrawable();
            panel.setColor(style.background);
            panel.setCornerRadius(style.dp(28));
            root.setBackground(panel);
            root.setClipToOutline(true);

            LinearLayout header = new LinearLayout(host);
            header.setOrientation(LinearLayout.HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);
            header.setPadding(style.headerInset, 0, style.margin, 0);
            ImageView back = new ImageView(host);
            back.setImageDrawable(new Arrow(style.titleColor, style.dp(24), 0));
            back.setScaleType(ImageView.ScaleType.CENTER);
            back.setContentDescription("Back");
            back.setBackground(ripple(host, true));
            back.setOnClickListener(v -> close());
            header.addView(back, new LinearLayout.LayoutParams(style.dp(64), style.dp(64)));
            TextView heading = new TextView(host);
            heading.setText(title);
            heading.setSingleLine(true);
            heading.setEllipsize(TextUtils.TruncateAt.END);
            heading.setTextColor(style.titleColor);
            heading.setTextSize(TypedValue.COMPLEX_UNIT_PX, style.headerSize);
            heading.setTypeface(style.headerFont);
            LinearLayout.LayoutParams headingParams = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            headingParams.leftMargin = style.dp(16);
            header.addView(heading, headingParams);
            root.addView(header, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, style.headerHeight));

            ScrollView scroll = new ScrollView(host);
            scroll.setVerticalScrollBarEnabled(false);
            list = new LinearLayout(host);
            list.setOrientation(LinearLayout.VERTICAL);
            list.setPadding(0, 0, 0, style.dp(24));
            scroll.addView(list, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            root.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));

            dialog.setContentView(root);
            Window window = dialog.getWindow();
            if (window != null) {
                // A panel in the middle of the screen, not the whole screen: at most 720 dp wide and 85 % high.
                window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                android.util.DisplayMetrics metrics = host.getResources().getDisplayMetrics();
                int width = Math.min(Math.round(metrics.widthPixels * 0.9f), style.dp(720));
                window.setLayout(width, WindowManager.LayoutParams.WRAP_CONTENT);
                root.setMinimumWidth(width);
            }
        }

        private void show() {
            refresh();
            dialog.setOnDismissListener(d -> {
                STACK.remove(this);
                if (!STACK.isEmpty()) STACK.get(STACK.size() - 1).refresh();   // its values may have changed
            });
            STACK.add(this);
            dialog.show();
        }

        public void close() {
            if (dialog.isShowing()) dialog.dismiss();
        }

        /** Shows the rows again (their values may have changed). */
        public void refresh() {
            list.removeAllViews();
            List<Row> built;
            try {
                built = rows.build();
            } catch (Throwable t) {
                built = new ArrayList<>();
                built.add(Row.info("Couldn't show these settings", String.valueOf(t)));
            }
            LinearLayout block = null;
            for (Row row : built) {
                if (row.kind == Row.HEADER) {
                    list.addView(rowView(row));
                    block = null;
                    continue;
                }
                if (block == null) {
                    block = new LinearLayout(host);
                    block.setOrientation(LinearLayout.VERTICAL);
                    android.graphics.drawable.GradientDrawable shape = new android.graphics.drawable.GradientDrawable();
                    shape.setColor(style.block);
                    shape.setCornerRadius(style.dp(24));
                    block.setBackground(shape);
                    block.setClipToOutline(true);
                    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT);
                    p.leftMargin = p.rightMargin = style.dp(16);
                    p.topMargin = style.dp(8);
                    list.addView(block, p);
                }
                block.addView(rowView(row));
            }
        }

        private View rowView(Row row) {
            Context c = host;
            if (row.kind == Row.HEADER) {
                TextView name = new TextView(c);
                name.setText(row.title);
                name.setTextColor(style.accent);
                name.setTextSize(TypedValue.COMPLEX_UNIT_PX, style.summarySize);
                name.setTypeface(style.headerFont);
                name.setPadding(style.margin + style.dp(8), list.getChildCount() == 0 ? style.dp(4) : style.dp(24), style.margin, style.dp(4));
                return name;
            }
            if (row.kind == Row.NOTE) {
                TextView note = new TextView(c);
                note.setText(row.summary);
                note.setTextColor(style.summaryColor);
                note.setTextSize(TypedValue.COMPLEX_UNIT_PX, style.summarySize);
                note.setTypeface(style.summaryFont);
                note.setPadding(style.margin, style.dp(4), style.margin, style.dp(16));
                return note;
            }
            if (row.kind == Row.SEGMENTED) return segmentedView(row);
            LinearLayout line = new LinearLayout(c);
            line.setOrientation(LinearLayout.HORIZONTAL);
            line.setGravity(Gravity.CENTER_VERTICAL);
            line.setMinimumHeight(style.rowHeight);
            line.setPadding(style.margin, style.dp(12), style.margin, style.dp(12));

            LinearLayout texts = new LinearLayout(c);
            texts.setOrientation(LinearLayout.VERTICAL);
            TextView title = new TextView(c);
            title.setText(row.title);
            title.setTextColor(style.titleColor);
            title.setTextSize(TypedValue.COMPLEX_UNIT_PX, style.titleSize);
            title.setTypeface(style.font);
            texts.addView(title);
            if (!TextUtils.isEmpty(row.summary)) {
                TextView summary = new TextView(c);
                summary.setText(row.summary);
                summary.setTextColor(style.summaryColor);
                summary.setTextSize(TypedValue.COMPLEX_UNIT_PX, style.summarySize);
                summary.setTypeface(style.summaryFont);
                LinearLayout.LayoutParams summaryParams = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                summaryParams.topMargin = style.dp(2);
                texts.addView(summary, summaryParams);
            }
            line.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            if (row.kind == Row.SWITCH) {
                M3Switch toggle = new M3Switch(c, row.checked);
                line.setOnTouchListener((v, e) -> {
                    int a = e.getActionMasked();
                    if (a == android.view.MotionEvent.ACTION_DOWN) toggle.setHeld(true);
                    else if (a == android.view.MotionEvent.ACTION_UP || a == android.view.MotionEvent.ACTION_CANCEL) {
                        toggle.setHeld(false);
                    }
                    return false;
                });
                LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
                p.leftMargin = style.dp(24);
                line.addView(toggle, p);
                line.setOnClickListener(v -> {
                    boolean on = !toggle.isChecked();
                    toggle.setChecked(on);
                    row.toggle.set(on);
                    line.postDelayed(this::refresh, 320);   // after the switch has moved
                });
            } else if (row.kind == Row.CHOICE) {
                RadioButton mark = new RadioButton(c);
                mark.setChecked(row.checked);
                mark.setClickable(false);
                mark.setFocusable(false);
                mark.setButtonTintList(android.content.res.ColorStateList.valueOf(
                        row.checked ? style.accent : style.summaryColor));
                LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
                p.rightMargin = style.dp(16);
                line.addView(mark, 0, p);
                line.setOnClickListener(v -> row.action.run());
            } else if (row.kind == Row.MOVE) {
                line.addView(moveButton("Move " + row.title + " up", 90, row.up));
                line.addView(moveButton("Move " + row.title + " down", -90, row.down));
                if (row.action != null) {
                    line.setOnClickListener(v -> row.action.run());
                    line.setBackground(ripple(c, false));
                }
            } else if (row.kind == Row.OPEN) {
                line.setOnClickListener(v -> row.action.run());
            }
            if (row.kind != Row.INFO && row.kind != Row.MOVE) line.setBackground(ripple(c, false));
            return line;
        }

        /** A title, then the choices as connected buttons: the chosen one filled. */
        private View segmentedView(Row row) {
            Context c = host;
            LinearLayout box = new LinearLayout(c);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding(style.margin, style.dp(14), style.margin, style.dp(16));
            TextView title = new TextView(c);
            title.setText(row.title);
            title.setTextColor(style.titleColor);
            title.setTextSize(TypedValue.COMPLEX_UNIT_PX, style.titleSize);
            title.setTypeface(style.font);
            box.addView(title);
            if (!TextUtils.isEmpty(row.summary)) {
                TextView summary = new TextView(c);
                summary.setText(row.summary);
                summary.setTextColor(style.summaryColor);
                summary.setTextSize(TypedValue.COMPLEX_UNIT_PX, style.summarySize);
                summary.setTypeface(style.summaryFont);
                box.addView(summary);
            }
            LinearLayout buttons = new LinearLayout(c);
            buttons.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, style.dp(56));
            bp.topMargin = style.dp(12);
            box.addView(buttons, bp);
            int n = row.labels.length;
            float round = style.dp(28), small = style.dp(6);
            for (int i = 0; i < n; i++) {
                final int index = i;
                boolean on = i == row.chosen;
                TextView b = new TextView(c);
                b.setText(row.labels[i]);
                b.setGravity(Gravity.CENTER);
                b.setSingleLine(true);
                b.setEllipsize(TextUtils.TruncateAt.END);
                b.setTextSize(TypedValue.COMPLEX_UNIT_PX, style.summarySize * 1.05f);
                b.setTypeface(style.headerFont);
                b.setTextColor(on ? style.background : style.titleColor);
                android.graphics.drawable.GradientDrawable shape = new android.graphics.drawable.GradientDrawable();
                float l = i == 0 ? round : small, r = i == n - 1 ? round : small;
                shape.setCornerRadii(new float[]{l, l, r, r, r, r, l, l});
                shape.setColor(on ? style.accent : (style.accent & 0x00FFFFFF) | 0x2A000000);
                android.graphics.drawable.RippleDrawable ripple = new android.graphics.drawable.RippleDrawable(
                        android.content.res.ColorStateList.valueOf((style.titleColor & 0x00FFFFFF) | 0x33000000), shape, null);
                b.setBackground(ripple);
                b.setContentDescription(row.title + ": " + row.labels[i] + (on ? ", chosen" : ""));
                b.setOnClickListener(v -> {
                    if (index != row.chosen) row.pick.accept(index);
                    refresh();
                });
                LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
                if (i > 0) p.leftMargin = style.dp(3);
                buttons.addView(b, p);
            }
            return box;
        }

        private View moveButton(String description, int angle, Runnable move) {
            ImageView button = new ImageView(host);
            button.setImageDrawable(new Arrow(style.titleColor, style.dp(24), angle));
            button.setScaleType(ImageView.ScaleType.CENTER);
            button.setContentDescription(description);
            button.setBackground(ripple(host, true));
            button.setEnabled(move != null);
            button.setAlpha(move != null ? 1f : 0.38f);
            if (move != null) button.setOnClickListener(v -> {
                move.run();
                refresh();
            });
            button.setLayoutParams(new LinearLayout.LayoutParams(style.dp(56), style.dp(56)));
            return button;
        }
    }

    private static Drawable ripple(Context c, boolean borderless) {
        TypedValue value = new TypedValue();
        int attr = borderless ? android.R.attr.selectableItemBackgroundBorderless : android.R.attr.selectableItemBackground;
        if (c.getTheme().resolveAttribute(attr, value, true) && value.resourceId != 0) {
            try {
                return c.getDrawable(value.resourceId);
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    /** Maps' Settings look, copied from its screen. */
    static final class Style {
        final float density;
        int background = 0xFF202124, titleColor = 0xFFE8EAED, summaryColor = 0xB3E8EAED, accent = 0xFF8AB4F8;
        /** A group's rounded block: the panel, a little toward the text colour. */
        int block = 0xFF2B2C30;
        float titleSize, summarySize, headerSize;
        Typeface font = Typeface.create("sans-serif", Typeface.NORMAL), summaryFont = font,
                headerFont = Typeface.create("sans-serif-medium", Typeface.NORMAL);
        int rowHeight, headerHeight, margin, headerInset;

        private Style(Context c) {
            density = c.getResources().getDisplayMetrics().density;
            titleSize = sp(c, 20);
            summarySize = sp(c, 16);
            headerSize = sp(c, 24);
            rowHeight = dp(72);
            headerHeight = dp(80);
            margin = dp(24);
            headerInset = dp(8);
        }

        private static int mix(int a, int b, float t) {
            int r = Math.round(Color.red(a) + (Color.red(b) - Color.red(a)) * t);
            int g = Math.round(Color.green(a) + (Color.green(b) - Color.green(a)) * t);
            int bl = Math.round(Color.blue(a) + (Color.blue(b) - Color.blue(a)) * t);
            return Color.rgb(r, g, bl);
        }

        int dp(float v) {
            return Math.round(v * density);
        }

        private static float sp(Context c, float v) {
            return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, v, c.getResources().getDisplayMetrics());
        }

        /** Android's dialog colours; [sample] is no longer used (kept for the callers). */
        static Style of(Activity host, View sample) {
            Style s = new Style(host);
            if (!systemDark(host)) {   // light defaults, if the theme can't be read
                s.background = 0xFFFFFFFF;
                s.titleColor = 0xFF1F1F1F;
                s.summaryColor = 0xFF5F6368;
                s.accent = 0xFF0B57D0;
            }
            try {
                TypedArray theme = new android.view.ContextThemeWrapper(host, dialogTheme(host)).getTheme().obtainStyledAttributes(new int[]{
                        android.R.attr.colorBackground, android.R.attr.colorAccent,
                        android.R.attr.textColorPrimary, android.R.attr.textColorSecondary});
                s.background = theme.getColor(0, s.background) | 0xFF000000;
                s.accent = theme.getColor(1, s.accent);
                s.titleColor = theme.getColor(2, s.titleColor);
                s.summaryColor = theme.getColor(3, s.summaryColor);
                theme.recycle();
            } catch (Throwable ignored) {
            }
            s.block = mix(s.background, s.titleColor, 0.06f);
            return s;
        }
    }

    /** The system's dark mode (Android's setting, not Maps' own day/night map). */
    public static boolean systemDark(Context c) {
        try {
            int night = android.content.res.Resources.getSystem().getConfiguration().uiMode
                    & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
            if (night == android.content.res.Configuration.UI_MODE_NIGHT_YES) return true;
            if (night == android.content.res.Configuration.UI_MODE_NIGHT_NO) return false;
            android.app.UiModeManager ui = (android.app.UiModeManager) c.getSystemService(Context.UI_MODE_SERVICE);
            return ui == null || ui.getNightMode() != android.app.UiModeManager.MODE_NIGHT_NO;
        } catch (Throwable t) {
            return true;
        }
    }

    /** Android's dialog theme in the system's mode: dark or light, so the switches and marks match too. */
    public static int dialogTheme(Context c) {
        return systemDark(c) ? android.R.style.Theme_DeviceDefault_Dialog_NoActionBar
                : android.R.style.Theme_DeviceDefault_Light_Dialog_NoActionBar;
    }

    /** Android's alert dialog theme in the system's mode. */
    public static int alertTheme(Context c) {
        return systemDark(c) ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
    }

    /** Material's back arrow, turned [angle] degrees clockwise (90: up, -90: down). */
    private static final class Arrow extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int size, angle;

        Arrow(int color, int size, int angle) {
            this.size = size;
            this.angle = angle;
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(size / 12f);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override
        public void draw(Canvas canvas) {
            float s = size, x = getBounds().exactCenterX() - s / 2, y = getBounds().exactCenterY() - s / 2;
            Path p = new Path();
            p.moveTo(x + s * 0.83f, y + s * 0.5f);
            p.lineTo(x + s * 0.17f, y + s * 0.5f);
            p.moveTo(x + s * 0.5f, y + s * 0.17f);
            p.lineTo(x + s * 0.17f, y + s * 0.5f);
            p.lineTo(x + s * 0.5f, y + s * 0.83f);
            canvas.save();
            canvas.rotate(angle, getBounds().exactCenterX(), getBounds().exactCenterY());
            canvas.drawPath(p, paint);
            canvas.restore();
        }

        @Override
        public int getIntrinsicWidth() {
            return size;
        }

        @Override
        public int getIntrinsicHeight() {
            return size;
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
            paint.setColorFilter(filter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    private SettingsPage() {
    }
}
