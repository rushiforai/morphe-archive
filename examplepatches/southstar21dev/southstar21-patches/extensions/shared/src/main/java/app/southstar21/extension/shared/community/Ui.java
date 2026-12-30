package app.southstar21.extension.shared.community;

import android.app.Activity;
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
import android.graphics.drawable.StateListDrawable;
import android.text.InputType;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.SystemColors;
import java.util.Locale;

import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.Tr;

/**
 * Community's look, from the menu's kit ({@link Fluid}): a flat page with a big title on the
 * left, solid rounded cards, pills in the app's accent, thin line icons and round buttons on a glass band.
 */
final class Ui {
    static final int GREEN = 0xFF2F9E5B;
    static final int RED = 0xFFE5484D;
    static final int ORANGE = 0xFFE8590C;
    /** Community's own color, as on its row in the menu. */
    static final int PURPLE = SystemColors.PURPLE_LIGHT;
    static final int GOLD = 0xFFF5B000;

    /** The top row of a page under the status bar: its round buttons, over the glass band. As the menu's. */
    static final int TOP_DP = 52;

    final Activity activity;
    final Fluid.Palette p;
    final boolean dark;
    final float density;
    /**
     * The page, its cards, a field's fill, words, quieter words, hints, lines between rows,
     * a press, lists inside a sheet, the accent, what is written on it, and the accent as words
     * (lighter in the dark).
     */
    final int background, card, field, text1, text2, text3, divider, pressed, inner, accent, onAccent, ink;
    /** The page runs on under the navigation bar too, so it leaves room for it. */
    private final boolean underNavigationBar;

    Ui(Activity activity) {
        this.activity = activity;
        CommunityApp app = CommunityApp.get();
        this.p = app.palette(activity);
        this.dark = p.dark;
        this.density = activity.getResources().getDisplayMetrics().density;
        background = p.bg;
        card = p.card;
        field = dark ? SystemColors.TRACK_DARK : SystemColors.TRACK_LIGHT;
        text1 = p.text;
        text2 = p.sub;
        text3 = dark ? 0xFF6E6E78 : 0xFF9A9AA4;
        divider = dark ? 0x14FFFFFF : 0x10000000;
        // The menu's press, so a row feels the same on both.
        pressed = dark ? 0x14FFFFFF : 0x1A78788C;
        inner = dark ? p.track : p.bg;
        accent = app.accent(p);
        onAccent = app.onAccent(p);
        ink = app.accentInk(p);
        underNavigationBar = app.underNavigationBar();
    }

    int dp(float value) {
        return Dims.dp(density, value);
    }

    // region Text

    TextView text(String value, float sp, int color, boolean bold) {
        TextView view = Fluid.text(activity, value, sp, color, bold ? Fluid.BOLD : Typeface.DEFAULT);
        view.setLineSpacing(0, 1.12f);
        return view;
    }

    TextView line(String value, float sp, int color, boolean bold) {
        TextView view = text(value, sp, color, bold);
        view.setSingleLine(true);
        view.setEllipsize(TextUtils.TruncateAt.END);
        return view;
    }

    /** The page's big title on the left, with a line under it if given. */
    View title(String title, String sub) {
        return title(title, sub, false);
    }

    /** A page's big title and the line under it, with the "Beta" badge after the title when {@code beta}. */
    View title(String title, String sub, boolean beta) {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(8), dp(4), dp(8), dp(6));
        TextView t = Fluid.title(activity, title, p);
        t.setTag("bar_anchor");
        if (beta) {
            LinearLayout line = new LinearLayout(activity);
            line.setGravity(Gravity.CENTER_VERTICAL);
            line.addView(t, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 0f);
            badgeLp.setMarginStart(dp(8));
            line.addView(Fluid.betaBadge(activity, p), badgeLp);
            box.addView(line, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
        } else {
            box.addView(t);
        }
        if (sub != null) {
            TextView s = text(sub, 14, text2, false);
            s.setPadding(0, dp(6), 0, 0);
            box.addView(s);
        }
        return box;
    }

    /** A small grey heading over a card, with a link on the right if given. */
    View heading(String title, String action, Runnable onAction) {
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPaddingRelative(dp(16), dp(22), dp(6), dp(10));
        row.addView(line(title, 14, text2, false), new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        ((TextView) row.getChildAt(0)).setTypeface(Fluid.MEDIUM);
        if (action != null) {
            TextView link = text(action, 14, ink, true);
            link.setPadding(dp(10), dp(4), dp(10), dp(4));
            link.setOnClickListener(v -> onAction.run());
            Fluid.press(link, 0.96f, 0.96f);
            row.addView(link);
        }
        return row;
    }

    View footer(String value) {
        TextView footer = text(value, 13, text2, false);
        footer.setLineSpacing(0, 1.2f);
        footer.setPadding(dp(16), dp(10), dp(16), 0);
        return footer;
    }

    // endregion

    // region Shapes and cards

    GradientDrawable round(int color, float radiusPx) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(radiusPx);
        return shape;
    }

    /** A solid card of the kit: rounded, a thin light edge, its rows' presses kept inside it. */
    LinearLayout card() {
        // As the menu's cards: a little room above the first row and below the last, inside them.
        LinearLayout card = new Fluid.RowCard(activity, dp(4), dp(4));
        card.setBackground(Fluid.card(activity, p, 24));
        return card;
    }

    /** A list inside a sheet: a rounded panel a shade off the sheet. */
    LinearLayout panel() {
        LinearLayout panel = new LinearLayout(activity);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackground(round(inner, dp(20)));
        panel.setClipToOutline(true);
        return panel;
    }

    View hairline(int indentDp) {
        View line = new View(activity);
        line.setBackgroundColor(divider);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Math.max(1, dp(1)));
        lp.setMarginStart(dp(indentDp));
        lp.setMarginEnd(dp(20));
        line.setLayoutParams(lp);
        return line;
    }

    /** A soft shade while pressed, fading out after: the cards' rows. */
    Drawable highlight() {
        StateListDrawable d = new StateListDrawable();
        d.addState(new int[]{android.R.attr.state_pressed}, new ColorDrawable(pressed));
        d.addState(new int[]{}, new ColorDrawable(Color.TRANSPARENT));
        d.setExitFadeDuration(200);
        return d;
    }

    LinearLayout row(int minHeightDp) {
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(minHeightDp));
        row.setPaddingRelative(dp(20), dp(8), dp(18), dp(8));
        row.setBackground(highlight());
        return row;
    }

    /**
     * A card's row: a thin line icon (or none), its name and a line under it, then {@code end}
     * (a value, a chevron) if given. Where its divider starts: {@link #indent}.
     */
    LinearLayout iconRow(String icon, int iconColor, String name, int nameColor, String sub, View end) {
        LinearLayout row = row(sub != null ? 62 : 56);
        if (icon != null) {
            row.addView(iconView(icon, iconColor, 22));
        }
        LinearLayout words = new LinearLayout(activity);
        words.setOrientation(LinearLayout.VERTICAL);
        words.setPaddingRelative(icon != null ? dp(14) : 0, 0, dp(8), 0);
        TextView n = line(name, 16, nameColor, true);
        words.addView(n);
        if (sub != null) {
            TextView s = text(sub, 13, text2, false);
            s.setMaxLines(2);
            s.setEllipsize(TextUtils.TruncateAt.END);
            s.setPadding(0, dp(3), 0, 0);
            words.addView(s);
        }
        row.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (end != null) row.addView(end);
        return row;
    }

    /**
     * A row that explains: its icon at the top, its name, and every word of {@code body} under it
     * (rows of the privacy policy, of what a sheet deletes). Pressable only if {@code onClick}.
     */
    LinearLayout infoRow(String icon, int iconColor, String name, int nameColor, CharSequence body,
                         Runnable onClick) {
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.TOP);
        row.setMinimumHeight(dp(56));
        // Its icon lines up with iconRow's, and its words with the hairline under it.
        row.setPaddingRelative(dp(20), dp(13), dp(18), dp(13));
        ImageView i = iconView(icon, iconColor, 22);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(22), dp(22));
        iconLp.topMargin = dp(1);
        row.addView(i, iconLp);
        LinearLayout words = new LinearLayout(activity);
        words.setOrientation(LinearLayout.VERTICAL);
        words.setPaddingRelative(dp(14), 0, 0, 0);
        words.addView(text(name, 16, nameColor, true));
        if (body != null) {
            TextView b = text("", 13, text2, false);
            b.setText(Tr.t(body));
            b.setLineSpacing(0, 1.2f);
            b.setPadding(0, dp(3), 0, 0);
            words.addView(b);
        }
        row.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (onClick != null) {
            row.setBackground(highlight());
            row.setClickable(true);
            row.setOnClickListener(v -> onClick.run());
        }
        return row;
    }

    /** Where a row's divider starts: after its icon, or at its words. */
    static int indent(boolean icon) {
        return icon ? 56 : 20;
    }

    /** A thin chevron at the end of a row that opens something. */
    View chevron() {
        return iconView(CHEVRON, p.off, 16);
    }

    // endregion

    // region Buttons

    static final int PRIMARY = 0, SECONDARY = 1, OUTLINE = 2, BLACK = 3, DESTRUCTIVE = 4, CARD = 5;

    /** A pill button: the accent, soft grey, a field's grey, black (white in the dark), red or a card's color. */
    TextView button(String label, int kind, Runnable onClick) {
        TextView b = text(label, 16, Color.WHITE, true);
        b.setLineSpacing(0, 1f);
        b.setGravity(Gravity.CENTER);
        b.setSingleLine(true);
        b.setEllipsize(TextUtils.TruncateAt.END);
        b.setPadding(dp(18), 0, dp(18), 0);
        if (kind == CARD) {
            GradientDrawable bg = Fluid.card(activity, p, 26);
            bg.setCornerRadius(10000f);
            b.setBackground(bg);
        } else {
            b.setBackground(Fluid.pill(buttonColor(kind)));
        }
        b.setTextColor(buttonInk(kind));
        b.setClickable(true);
        b.setFocusable(true);
        if (onClick != null) b.setOnClickListener(v -> onClick.run());
        Fluid.press(b, 0.96f, 0.96f);
        return b;
    }

    private int buttonColor(int kind) {
        switch (kind) {
            case SECONDARY:
                return dark ? SystemColors.TRACK_DARK : SystemColors.TRACK_LIGHT;
            case OUTLINE:
                return field;
            case BLACK:
                return dark ? Color.WHITE : SystemColors.INK_ON_LIGHT;
            case DESTRUCTIVE:
                return RED;
            default:
                return accent;
        }
    }

    private int buttonInk(int kind) {
        switch (kind) {
            case SECONDARY:
            case OUTLINE:
            case CARD:
                return text1;
            case BLACK:
                return dark ? SystemColors.INK_ON_LIGHT : Color.WHITE;
            case DESTRUCTIVE:
                return Color.WHITE;
            default:
                return onAccent;
        }
    }

    /** A pill button with an icon before its label (sign-in with Google or GitHub). */
    View iconButton(String label, Drawable icon, int kind, Runnable onClick) {
        LinearLayout b = new LinearLayout(activity);
        b.setGravity(Gravity.CENTER);
        b.setBackground(Fluid.pill(buttonColor(kind)));
        ImageView i = new ImageView(activity);
        i.setImageDrawable(icon);
        b.addView(i, new LinearLayout.LayoutParams(dp(20), dp(20)));
        TextView t = text(label, 16, buttonInk(kind), true);
        t.setSingleLine(true);
        t.setPaddingRelative(dp(10), 0, 0, 0);
        b.addView(t);
        b.setClickable(true);
        b.setContentDescription(Tr.t(label));
        b.setOnClickListener(v -> onClick.run());
        Fluid.press(b, 0.96f, 0.96f);
        return b;
    }

    LinearLayout.LayoutParams buttonLp(float weight) {
        return weight > 0
                ? new LinearLayout.LayoutParams(0, dp(52), weight)
                : new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
    }

    /** A small pill button, as wide as its word: Try, Edit, Copy. */
    TextView smallButton(String label, boolean primary, Runnable onClick) {
        TextView b = text(label, 14, primary ? onAccent : text1, true);
        b.setLineSpacing(0, 1f);
        b.setGravity(Gravity.CENTER);
        b.setSingleLine(true);
        b.setPadding(dp(16), 0, dp(16), 0);
        b.setBackground(Fluid.pill(primary ? accent : inner));
        b.setMinHeight(dp(36));
        b.setClickable(true);
        if (onClick != null) b.setOnClickListener(v -> onClick.run());
        Fluid.press(b, 0.96f, 0.96f);
        return b;
    }

    /**
     * A round button for the top of a page, as the kit's: a light fill and a bright edge on the
     * glass band.
     */
    View roundButton(Drawable icon, String description, Runnable action) {
        FrameLayout b = new FrameLayout(activity);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(p.glassFill);
        bg.setStroke(Math.max(1, dp(1)), p.glassRim);
        b.setBackground(bg);
        ImageView i = new ImageView(activity);
        i.setImageDrawable(icon);
        b.addView(i, new FrameLayout.LayoutParams(dp(21), dp(21), Gravity.CENTER));
        b.setContentDescription(Tr.t(description));
        b.setClickable(true);
        b.setFocusable(true);
        b.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            action.run();
        });
        Fluid.press(b, 0.92f, 0.92f);
        return b;
    }

    // endregion

    /**
     * A top button's icon: the menu's own line icon of {@code kind} ("back", "share", "person"),
     * so they match the buttons on its other pages.
     */
    Drawable topIcon(String kind) {
        Drawable d = CommunityIcons.line(kind, p.icon, density, 21, 2.1f);
        return d != null ? d : icon(kind, p.icon);
    }

    // region Small pieces

    /** A small colored label: Live, In review, Top 10, a badge. */
    TextView pill(String label, int color) {
        TextView t = text(label, 12, dark ? lighter(color) : color, true);
        t.setLineSpacing(0, 1f);
        t.setSingleLine(true);
        t.setPadding(dp(9), dp(4), dp(9), dp(4));
        t.setBackground(Fluid.pill((color & 0x00FFFFFF) | (dark ? 0x33000000 : 0x1F000000)));
        return t;
    }

    private static int lighter(int color) {
        int r = Color.red(color), g = Color.green(color), b = Color.blue(color);
        return Color.rgb(r + (255 - r) * 35 / 100, g + (255 - g) * 35 / 100, b + (255 - b) * 35 / 100);
    }

    ImageView avatar(int index, int sizeDp) {
        ImageView a = new ImageView(activity);
        a.setImageDrawable(Avatars.drawable(index));
        a.setLayoutParams(new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp)));
        return a;
    }

    /** A text field as a pill, ringed in the accent while typing. */
    EditText field(String hint) {
        EditText f = new EditText(activity);
        f.setHint(Tr.t(hint));
        f.setTextColor(text1);
        f.setHintTextColor(text3);
        f.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 16);
        f.setSingleLine(true);
        f.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        GradientDrawable idle = Fluid.pill(field);
        GradientDrawable focused = Fluid.pill(field);
        focused.setStroke(Math.max(1, dp(1.5f)), accent);
        f.setBackground(idle);
        f.setOnFocusChangeListener((v, has) -> f.setBackground(has ? focused : idle));
        f.setPadding(dp(18), 0, dp(18), 0);
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            GradientDrawable cursor = round(accent, dp(1));
            cursor.setSize(dp(2), dp(20));
            f.setTextCursorDrawable(cursor);
        }
        return f;
    }

    /** Waiting for the server: a small spinner and what's loading. */
    View loading(String what) {
        LinearLayout box = new LinearLayout(activity);
        box.setGravity(Gravity.CENTER);
        box.setPadding(0, dp(28), 0, dp(28));
        ProgressBar spinner = new ProgressBar(activity);
        spinner.setIndeterminateTintList(android.content.res.ColorStateList.valueOf(accent));
        box.addView(spinner, new LinearLayout.LayoutParams(dp(20), dp(20)));
        TextView t = text(what, 14, text2, false);
        t.setPaddingRelative(dp(10), 0, 0, 0);
        box.addView(t);
        return box;
    }

    /** It didn't work: why, and a way to try again. */
    View problem(String message, Runnable retry) {
        return problem(message, "Try again", retry);
    }

    /** A message where a list would be, with a button to load it again if that could help. */
    View problem(String message, String action, Runnable retry) {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        box.setPadding(dp(24), dp(22), dp(24), dp(22));
        TextView t = text(message, 14, text2, false);
        t.setGravity(Gravity.CENTER);
        box.addView(t);
        if (retry != null) {
            TextView again = smallButton(action, false, retry);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(36));
            lp.topMargin = dp(12);
            box.addView(again, lp);
        }
        return box;
    }

    static String count(int n) {
        if (n < 1000) return String.valueOf(n);
        if (n < 100_000) {
            String s = String.format(Locale.ROOT, "%.1f", n / 1000f);
            return (s.endsWith(".0") ? s.substring(0, s.length() - 2) : s) + "k";
        }
        if (n < 1_000_000) return (n / 1000) + "k";
        String s = String.format(Locale.ROOT, "%.1f", n / 1_000_000f);
        return (s.endsWith(".0") ? s.substring(0, s.length() - 2) : s) + "M";
    }

    static String rating(float r) {
        return String.format(Locale.ROOT, "%.1f", r);
    }

    // endregion

    // region The page

    /** A page's list: the cards 16dp from the edges, room under the top row and at the bottom. */
    LinearLayout list() {
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(dp(16), 0, dp(16), dp(104));
        return list;
    }

    /**
     * A page of the kit: {@code content} scrolling on the flat page, under a glass band that shows
     * once it has scrolled, with a round back button on the left and {@code right}'s buttons on the
     * right. {@code smallTitle} fades in at the top once the big title (tagged "bar_anchor") has
     * gone under it.
     */
    View page(String smallTitle, LinearLayout content, Runnable back, View... right) {
        View[] parts = new View[3];
        // The menu runs its pages on under the status bar: the top row and the band go below it,
        // as on the menu's own pages, once the window says how tall it is.
        FrameLayout page = new FrameLayout(activity) {
            private int inset = -1;

            @Override
            protected void onAttachedToWindow() {
                super.onAttachedToWindow();
                fit();
            }

            @Override
            protected void onLayout(boolean changed, int l, int t, int r, int b) {
                super.onLayout(changed, l, t, r, b);
                if (changed) post(this::fit);
            }

            private void fit() {
                android.view.WindowInsets in = getRootWindowInsets();
                int top = in != null ? in.getSystemWindowInsetTop() : dp(24);
                // Already clear of the status bar (laid out under it or not): nothing to add.
                int[] at = new int[2];
                getLocationInWindow(at);
                top = Math.max(0, top - Math.max(0, at[1]));
                if (top == inset || parts[0] == null) return;
                inset = top;
                ((FrameLayout.LayoutParams) parts[0].getLayoutParams()).topMargin = top + dp(4);
                parts[1].getLayoutParams().height = top + dp(TOP_DP + 28);
                parts[2].setPadding(0, top + dp(TOP_DP), 0, underNavigationBar && in != null ? in.getSystemWindowInsetBottom() : 0);
                requestLayout();
            }
        };
        page.setBackgroundColor(background);
        page.setClickable(true); // Don't let touches fall through to the page underneath.

        // The scroll view is the page's own child: the menu finds it there to keep where it was.
        ScrollView scroll = new ScrollView(activity);
        scroll.setClipToPadding(false);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        scroll.addView(content);
        page.addView(scroll, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        Fluid.Glass band = new Fluid.Glass(activity, p, Fluid.Glass.BAND);
        band.setSource(scroll);
        page.addView(band, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(TOP_DP + 28),
                Gravity.TOP));
        scroll.setPadding(0, dp(TOP_DP), 0, 0);

        FrameLayout row = new FrameLayout(activity);
        row.setPadding(dp(14), 0, dp(14), 0);
        row.addView(roundButton(topIcon("back"), "Back", back),
                new FrameLayout.LayoutParams(dp(44), dp(44), Gravity.START | Gravity.CENTER_VERTICAL));
        int rightCount = 0;
        if (right != null && right.length > 0) {
            LinearLayout tools = new LinearLayout(activity);
            tools.setGravity(Gravity.CENTER_VERTICAL);
            for (View b : right) {
                if (b == null) continue;
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(44), dp(44));
                if (rightCount > 0) lp.setMarginStart(dp(8));
                tools.addView(b, lp);
                rightCount++;
            }
            row.addView(tools, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(44),
                    Gravity.END | Gravity.CENTER_VERTICAL));
        }
        TextView small = null;
        if (smallTitle != null) {
            small = line(smallTitle, 17, text1, true);
            small.setGravity(Gravity.CENTER);
            small.setAlpha(0f);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
            // Centered, clear of the buttons on both sides (the row's padding already counted).
            int rightWidth = rightCount == 0 ? 0 : rightCount * 44 + (rightCount - 1) * 8;
            lp.leftMargin = lp.rightMargin = dp(Math.max(44, rightWidth) + 8);
            row.addView(small, lp);
        }
        page.addView(row, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48), Gravity.TOP));
        parts[0] = row;
        parts[1] = band;
        parts[2] = scroll;

        TextView titleView = small;
        View anchor = content.findViewWithTag("bar_anchor");
        if (titleView != null && anchor == null) titleView.setAlpha(1f);
        scroll.setOnScrollChangeListener((v, x, y, oldX, oldY) -> {
            if (titleView == null || anchor == null) return;
            int bottom = anchor.getBottom();
            for (View at = (View) anchor.getParent(); at != null && at != content; at = (View) at.getParent()) {
                bottom += at.getTop();
            }
            float f = Math.max(0f, Math.min(1f, (y - bottom + dp(6)) / (float) dp(22)));
            titleView.setAlpha(f);
            titleView.setTranslationY((1f - f) * dp(6));
        });
        return page;
    }

    // endregion

    // region Icons

    static final String TROPHY = "trophy", PERSON = "person", SHARE = "share", STAR = "star", STAR_OUTLINE = "star_o",
            SEARCH = "search", COPY = "copy", FLAG = "flag", PLUS = "plus", GOOGLE = "google", GITHUB = "github",
            LINK = "link", SEND = "send", CHEVRON = "chevron", CHECK = "check", INFO = "info", SHIELD = "shield",
            OUT = "out", TRASH = "trash", CLOSE = "close", PLUS_SMALL = "plus_s";

    Drawable icon(String kind, int color) {
        return new IconDrawable(kind, color);
    }

    /** Community's own icons; any other kind is one of the menu's line icons (shield, code, lock). */
    private static final java.util.Set<String> OWN = new java.util.HashSet<>(java.util.Arrays.asList(TROPHY, PERSON,
            SHARE, STAR, STAR_OUTLINE, SEARCH, COPY, FLAG, PLUS, GOOGLE, GITHUB, LINK, SEND, CHEVRON, CHECK, INFO,
            SHIELD, OUT, TRASH, CLOSE, PLUS_SMALL));

    ImageView iconView(String kind, int color, int sizeDp) {
        ImageView i = new ImageView(activity);
        Drawable line = OWN.contains(kind) ? null
                : CommunityIcons.line(kind, color, density, sizeDp);
        i.setImageDrawable(line != null ? line : icon(kind, color));
        i.setLayoutParams(new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp)));
        return i;
    }

    /** A thin line icon drawn in a 24 unit box, like the menu's rows. */
    static final class IconDrawable extends Drawable {
        private final String kind;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        IconDrawable(String kind, int color) {
            this.kind = kind;
            paint.setColor(color);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            float size = Math.min(b.width(), b.height());
            canvas.save();
            canvas.translate(b.exactCenterX() - size / 2f, b.exactCenterY() - size / 2f);
            canvas.scale(size / 24f, size / 24f);
            // The chevron points the way the page goes on: back the other way right to left.
            if (CHEVRON.equals(kind) && getLayoutDirection() == android.view.View.LAYOUT_DIRECTION_RTL) {
                canvas.translate(24f, 0f);
                canvas.scale(-1f, 1f);
            }
            Path p = new Path();
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(1.7f);
            switch (kind) {
                case TROPHY:
                    p.moveTo(7.5f, 4.5f);
                    p.lineTo(16.5f, 4.5f);
                    p.lineTo(16.5f, 9);
                    p.cubicTo(16.5f, 11.8f, 14.5f, 13.8f, 12, 13.8f);
                    p.cubicTo(9.5f, 13.8f, 7.5f, 11.8f, 7.5f, 9);
                    p.close();
                    p.moveTo(7.5f, 6.5f);
                    p.lineTo(4.5f, 6.5f);
                    p.cubicTo(4.5f, 9, 5.8f, 10.2f, 7.8f, 10.6f);
                    p.moveTo(16.5f, 6.5f);
                    p.lineTo(19.5f, 6.5f);
                    p.cubicTo(19.5f, 9, 18.2f, 10.2f, 16.2f, 10.6f);
                    p.moveTo(12, 13.8f);
                    p.lineTo(12, 17.5f);
                    p.moveTo(8.5f, 19.5f);
                    p.lineTo(15.5f, 19.5f);
                    break;
                case PERSON:
                    p.addCircle(12, 8.6f, 3.8f, Path.Direction.CW);
                    p.moveTo(5, 19.6f);
                    p.cubicTo(6, 15.6f, 8.8f, 14.2f, 12, 14.2f);
                    p.cubicTo(15.2f, 14.2f, 18, 15.6f, 19, 19.6f);
                    break;
                case SHARE:
                    p.moveTo(12, 3.8f);
                    p.lineTo(12, 14.5f);
                    p.moveTo(8.3f, 7.5f);
                    p.lineTo(12, 3.8f);
                    p.lineTo(15.7f, 7.5f);
                    p.moveTo(8.5f, 10.5f);
                    p.lineTo(7.2f, 10.5f);
                    p.cubicTo(6.3f, 10.5f, 5.5f, 11.3f, 5.5f, 12.2f);
                    p.lineTo(5.5f, 18.3f);
                    p.cubicTo(5.5f, 19.2f, 6.3f, 20, 7.2f, 20);
                    p.lineTo(16.8f, 20);
                    p.cubicTo(17.7f, 20, 18.5f, 19.2f, 18.5f, 18.3f);
                    p.lineTo(18.5f, 12.2f);
                    p.cubicTo(18.5f, 11.3f, 17.7f, 10.5f, 16.8f, 10.5f);
                    p.lineTo(15.5f, 10.5f);
                    break;
                case STAR:
                case STAR_OUTLINE:
                    p.moveTo(12, 3.8f);
                    p.lineTo(14.5f, 9);
                    p.lineTo(20.2f, 9.6f);
                    p.lineTo(15.9f, 13.5f);
                    p.lineTo(17.1f, 19.2f);
                    p.lineTo(12, 16.3f);
                    p.lineTo(6.9f, 19.2f);
                    p.lineTo(8.1f, 13.5f);
                    p.lineTo(3.8f, 9.6f);
                    p.lineTo(9.5f, 9);
                    p.close();
                    if (STAR.equals(kind)) paint.setStyle(Paint.Style.FILL_AND_STROKE);
                    paint.setStrokeWidth(1.6f);
                    break;
                case SEARCH:
                    p.addCircle(10.8f, 10.8f, 6, Path.Direction.CW);
                    p.moveTo(15.3f, 15.3f);
                    p.lineTo(19.8f, 19.8f);
                    break;
                case COPY:
                    p.addRoundRect(new RectF(8.5f, 8.5f, 19.5f, 19.5f), 3, 3, Path.Direction.CW);
                    p.moveTo(15.5f, 5.5f);
                    p.cubicTo(15.2f, 4.6f, 14.4f, 4.5f, 13.5f, 4.5f);
                    p.lineTo(7.5f, 4.5f);
                    p.cubicTo(5.8f, 4.5f, 4.5f, 5.8f, 4.5f, 7.5f);
                    p.lineTo(4.5f, 13.5f);
                    p.cubicTo(4.5f, 14.4f, 4.6f, 15.2f, 5.5f, 15.5f);
                    break;
                case FLAG:
                    p.moveTo(6, 20.5f);
                    p.lineTo(6, 4.5f);
                    p.lineTo(17.5f, 4.5f);
                    p.lineTo(15, 8.5f);
                    p.lineTo(17.5f, 12.5f);
                    p.lineTo(6, 12.5f);
                    break;
                case PLUS:
                    p.addCircle(12, 12, 8.4f, Path.Direction.CW);
                    p.moveTo(12, 8.4f);
                    p.lineTo(12, 15.6f);
                    p.moveTo(8.4f, 12);
                    p.lineTo(15.6f, 12);
                    break;
                case PLUS_SMALL:
                    p.moveTo(12, 5.5f);
                    p.lineTo(12, 18.5f);
                    p.moveTo(5.5f, 12);
                    p.lineTo(18.5f, 12);
                    paint.setStrokeWidth(2.4f);
                    break;
                case LINK:
                    p.moveTo(10, 14);
                    p.lineTo(14, 10);
                    p.moveTo(11, 6.5f);
                    p.lineTo(12.8f, 4.7f);
                    p.cubicTo(14.8f, 2.7f, 19.3f, 7.2f, 17.3f, 9.2f);
                    p.lineTo(15.5f, 11);
                    p.moveTo(8.5f, 13);
                    p.lineTo(6.7f, 14.8f);
                    p.cubicTo(4.7f, 16.8f, 9.2f, 21.3f, 11.2f, 19.3f);
                    p.lineTo(13, 17.5f);
                    break;
                case SEND:
                    p.moveTo(4.5f, 11.5f);
                    p.lineTo(19.5f, 4.5f);
                    p.lineTo(13.5f, 19.5f);
                    p.lineTo(11, 13.5f);
                    p.close();
                    break;
                case CHECK:
                    p.moveTo(5.5f, 12.5f);
                    p.lineTo(10, 17);
                    p.lineTo(18.5f, 7.5f);
                    paint.setStrokeWidth(2.2f);
                    break;
                case CHEVRON:
                    p.moveTo(9, 5);
                    p.lineTo(16, 12);
                    p.lineTo(9, 19);
                    paint.setStrokeWidth(2.4f);
                    break;
                case CLOSE:
                    p.moveTo(6.5f, 6.5f);
                    p.lineTo(17.5f, 17.5f);
                    p.moveTo(17.5f, 6.5f);
                    p.lineTo(6.5f, 17.5f);
                    paint.setStrokeWidth(2.2f);
                    break;
                case INFO:
                    p.addCircle(12, 12, 8.4f, Path.Direction.CW);
                    p.moveTo(12, 11);
                    p.lineTo(12, 16);
                    canvas.drawCircle(12, 7.9f, 1.1f, fill());
                    break;
                case SHIELD:
                    p.moveTo(12, 3.2f);
                    p.lineTo(19, 5.9f);
                    p.lineTo(19, 11.4f);
                    p.cubicTo(19, 15.9f, 16, 19.4f, 12, 21.3f);
                    p.cubicTo(8, 19.4f, 5, 15.9f, 5, 11.4f);
                    p.lineTo(5, 5.9f);
                    p.close();
                    p.moveTo(8.9f, 12.1f);
                    p.lineTo(11.1f, 14.3f);
                    p.lineTo(15.2f, 9.9f);
                    break;
                case OUT:
                    p.moveTo(13.5f, 4.5f);
                    p.lineTo(7, 4.5f);
                    p.cubicTo(5.6f, 4.5f, 4.5f, 5.6f, 4.5f, 7);
                    p.lineTo(4.5f, 17);
                    p.cubicTo(4.5f, 18.4f, 5.6f, 19.5f, 7, 19.5f);
                    p.lineTo(13.5f, 19.5f);
                    p.moveTo(10, 12);
                    p.lineTo(20, 12);
                    p.moveTo(16.5f, 8.5f);
                    p.lineTo(20, 12);
                    p.lineTo(16.5f, 15.5f);
                    break;
                case TRASH:
                    p.moveTo(4.5f, 6.8f);
                    p.lineTo(19.5f, 6.8f);
                    p.moveTo(9.5f, 6.8f);
                    p.lineTo(9.5f, 4.5f);
                    p.lineTo(14.5f, 4.5f);
                    p.lineTo(14.5f, 6.8f);
                    p.moveTo(6.5f, 6.8f);
                    p.lineTo(7.4f, 18.2f);
                    p.cubicTo(7.5f, 19, 8.2f, 19.6f, 9, 19.6f);
                    p.lineTo(15, 19.6f);
                    p.cubicTo(15.8f, 19.6f, 16.5f, 19, 16.6f, 18.2f);
                    p.lineTo(17.5f, 6.8f);
                    p.moveTo(10.3f, 10.5f);
                    p.lineTo(10.6f, 16);
                    p.moveTo(13.7f, 10.5f);
                    p.lineTo(13.4f, 16);
                    break;
                case GOOGLE:
                    drawGoogle(canvas);
                    canvas.restore();
                    return;
                case GITHUB:
                    paint.setStyle(Paint.Style.FILL);
                    p.addCircle(12, 12, 10, Path.Direction.CW);
                    Path cat = new Path();
                    cat.moveTo(9.5f, 21);
                    cat.lineTo(9.5f, 18);
                    cat.cubicTo(6.5f, 18, 5.5f, 16, 5.5f, 13.5f);
                    cat.cubicTo(5.5f, 12, 6, 11, 6.8f, 10.2f);
                    cat.cubicTo(6.5f, 9, 6.6f, 7.8f, 7, 6.8f);
                    cat.cubicTo(8.2f, 6.8f, 9.3f, 7.5f, 10, 8);
                    cat.cubicTo(11.3f, 7.6f, 12.7f, 7.6f, 14, 8);
                    cat.cubicTo(14.7f, 7.5f, 15.8f, 6.8f, 17, 6.8f);
                    cat.cubicTo(17.4f, 7.8f, 17.5f, 9, 17.2f, 10.2f);
                    cat.cubicTo(18, 11, 18.5f, 12, 18.5f, 13.5f);
                    cat.cubicTo(18.5f, 16, 17.5f, 18, 14.5f, 18);
                    cat.lineTo(14.5f, 21);
                    cat.close();
                    p.op(cat, Path.Op.DIFFERENCE);
                    break;
                default:
                    break;
            }
            canvas.drawPath(p, paint);
            canvas.restore();
        }

        private Paint fill() {
            Paint f = new Paint(paint);
            f.setStyle(Paint.Style.FILL);
            return f;
        }

        /** Google's G, in its four colors. */
        private void drawGoogle(Canvas c) {
            Paint arc = new Paint(Paint.ANTI_ALIAS_FLAG);
            arc.setStyle(Paint.Style.STROKE);
            arc.setStrokeWidth(4f);
            RectF r = new RectF(4, 4, 20, 20);
            arc.setColor(0xFFEA4335);
            c.drawArc(r, -150, 105, false, arc);
            arc.setColor(0xFFFBBC05);
            c.drawArc(r, 150, 65, false, arc);
            arc.setColor(0xFF34A853);
            c.drawArc(r, 45, 105, false, arc);
            arc.setColor(0xFF4285F4);
            c.drawArc(r, -45, 90, false, arc);
            Paint bar = new Paint(Paint.ANTI_ALIAS_FLAG);
            bar.setColor(0xFF4285F4);
            c.drawRect(12, 10, 20.5f, 14, bar);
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

    // endregion
}
