/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The single source of r/all's look: palette, vector icons, and the shared controls (icon buttons,
 * action pills, vote bar) used by the feed, post view, comments, media viewer and video player.
 */
final class RAllUi {
    private RAllUi() {}

    // region Palette (set by RAllTheme when an r/all screen opens; Reddit's dark theme until then)

    static int BG, SURFACE, DIVIDER, TEXT, TEXT_2, PILL, PILL_ACTIVE, ACCENT, UPVOTE, DOWNVOTE, LINK, NSFW, SPOILER;
    static int MEDIA_BG, RIPPLE, INCOGNITO_BANNER, SIGN_IN_BANNER;
    static boolean DARK_THEME;
    static final int SCRIM = Color.parseColor("#99000000");

    static {
        setPalette(RAllTheme.DARK);
    }

    static void setPalette(RAllTheme.Palette p) {
        BG = p.bg;
        SURFACE = p.surface;
        DIVIDER = p.divider;
        TEXT = p.text;
        TEXT_2 = p.text2;
        PILL = p.pill;
        PILL_ACTIVE = p.pillActive;
        ACCENT = p.accent;
        UPVOTE = p.upvote;
        DOWNVOTE = p.downvote;
        LINK = p.link;
        NSFW = p.nsfw;
        SPOILER = p.spoiler;
        MEDIA_BG = p.mediaBg;
        RIPPLE = p.ripple;
        INCOGNITO_BANNER = p.incognitoBanner;
        SIGN_IN_BANNER = p.signInBanner;
        DARK_THEME = p.dark;
    }

    /** Alert dialog theme matching the r/all palette. */
    static int dialogTheme() {
        return DARK_THEME ? android.R.style.Theme_DeviceDefault_Dialog_Alert
            : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
    }

    // endregion

    static int dp(Context ctx, float value) {
        return Math.round(TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, value, ctx.getResources().getDisplayMetrics()));
    }

    // region Icons

    enum Icon {
        UP("S:M12 3.8 L4.2 12.4 H8.8 V20 H15.2 V12.4 H19.8 Z"),
        UP_FILLED("F:M12 3.8 L4.2 12.4 H8.8 V20 H15.2 V12.4 H19.8 Z"),
        DOWN("S:M12 20.2 L4.2 11.6 H8.8 V4 H15.2 V11.6 H19.8 Z"),
        DOWN_FILLED("F:M12 20.2 L4.2 11.6 H8.8 V4 H15.2 V11.6 H19.8 Z"),
        COMMENT("S:M12 4 C7 4 3.5 7.3 3.5 11.5 C3.5 13.3 4.1 14.9 5.2 16.2 L4.2 20 L8.3 18.6 "
            + "C9.4 19.1 10.7 19.4 12 19.4 C17 19.4 20.5 16 20.5 11.7 C20.5 7.4 17 4 12 4 Z"),
        SHARE("S:M14 5 L20 11 L14 17 M20 11 H11.5 C7.3 11 4.5 13.6 4.5 18.5"),
        REPLY("S:M10 5 L4 11 L10 17 M4 11 H12.5 C16.7 11 19.5 13.6 19.5 18.5"),
        BACK("S:M20 12 H4.8 M11 5.5 L4.5 12 L11 18.5"),
        CLOSE("S:M6 6 L18 18 M18 6 L6 18"),
        REFRESH("S:M19.5 12 C19.5 16.1 16.1 19.5 12 19.5 C7.9 19.5 4.5 16.1 4.5 12 C4.5 7.9 7.9 4.5 12 4.5 "
            + "C14.4 4.5 16.5 5.6 17.9 7.4 M18.2 3.6 V7.6 H14.2"),
        MORE("F:O12 5.5 1.8 O12 12 1.8 O12 18.5 1.8"),
        INCOGNITO("F:M3.5 11.2 H20.5 L18.3 10 L16.6 4.6 L13.6 5.9 H10.4 L7.4 4.6 L5.7 10 Z",
            "S:O7.6 16.2 2.6 O16.4 16.2 2.6 M10.2 16 C11.4 15.1 12.6 15.1 13.8 16"),
        PLAY("F:M8 4.8 L19.2 12 L8 19.2 Z"),
        PAUSE("F:M6.5 5 H10.2 V19 H6.5 Z M13.8 5 H17.5 V19 H13.8 Z"),
        VOLUME_ON("F:M3.5 9 H7.5 L12.5 4.8 V19.2 L7.5 15 H3.5 Z",
            "S:M15.8 9 C17.2 10.5 17.2 13.5 15.8 15 M18.4 6.4 C21.2 9.4 21.2 14.6 18.4 17.6"),
        VOLUME_OFF("F:M3.5 9 H7.5 L12.5 4.8 V19.2 L7.5 15 H3.5 Z",
            "S:M15.5 9.5 L20.5 14.5 M20.5 9.5 L15.5 14.5"),
        FULLSCREEN("S:M4 9 V4 H9 M15 4 H20 V9 M20 15 V20 H15 M9 20 H4 V15"),
        FULLSCREEN_EXIT("S:M9 4 V9 H4 M20 9 H15 V4 M15 20 V15 H20 M4 15 H9 V20"),
        OPEN_EXTERNAL("S:M14 4 H20 V10 M20 4 L11 13 M18 14 V20 H4 V6 H10"),
        SEND("F:M3 20.5 L21.5 12 L3 3.5 L5.6 12 Z"),
        GALLERY("S:M7 7 H20 V20 H7 Z M4 17 V4 H17");

        final String[] parts;

        Icon(String... parts) {
            this.parts = parts;
        }
    }

    private static final Pattern TOKEN = Pattern.compile("[A-Za-z]|-?\\d*\\.?\\d+");
    private static final Map<Icon, List<Object[]>> PARSED = new EnumMap<>(Icon.class);

    /** Parsed once per icon: list of {Path, Boolean fill}. */
    private static synchronized List<Object[]> shapes(Icon icon) {
        List<Object[]> cached = PARSED.get(icon);
        if (cached != null) return cached;
        List<Object[]> out = new ArrayList<>();
        for (String part : icon.parts) {
            boolean fill = part.startsWith("F:");
            out.add(new Object[]{parsePath(part.substring(2)), fill});
        }
        PARSED.put(icon, out);
        return out;
    }

    /** Minimal SVG path parser: absolute M L H V C Z, plus "O cx cy r" for circles. */
    static Path parsePath(String d) {
        List<String> t = new ArrayList<>();
        Matcher m = TOKEN.matcher(d);
        while (m.find()) t.add(m.group());
        Path p = new Path();
        float cx = 0, cy = 0, sx = 0, sy = 0;
        char cmd = 'M';
        int i = 0;
        while (i < t.size()) {
            String s = t.get(i);
            if (Character.isLetter(s.charAt(0))) {
                cmd = s.charAt(0);
                i++;
                if (cmd == 'Z' || cmd == 'z') {
                    p.close();
                    cx = sx;
                    cy = sy;
                }
                continue;
            }
            switch (cmd) {
                case 'M':
                    cx = f(t, i);
                    cy = f(t, i + 1);
                    p.moveTo(cx, cy);
                    sx = cx;
                    sy = cy;
                    i += 2;
                    cmd = 'L';
                    break;
                case 'L':
                    cx = f(t, i);
                    cy = f(t, i + 1);
                    p.lineTo(cx, cy);
                    i += 2;
                    break;
                case 'H':
                    cx = f(t, i);
                    p.lineTo(cx, cy);
                    i++;
                    break;
                case 'V':
                    cy = f(t, i);
                    p.lineTo(cx, cy);
                    i++;
                    break;
                case 'C':
                    p.cubicTo(f(t, i), f(t, i + 1), f(t, i + 2), f(t, i + 3), f(t, i + 4), f(t, i + 5));
                    cx = f(t, i + 4);
                    cy = f(t, i + 5);
                    i += 6;
                    break;
                case 'O':
                    p.addCircle(f(t, i), f(t, i + 1), f(t, i + 2), Path.Direction.CW);
                    i += 3;
                    break;
                default:
                    i++;
            }
        }
        return p;
    }

    private static float f(List<String> t, int i) {
        return i < t.size() ? Float.parseFloat(t.get(i)) : 0f;
    }

    /** A 24×24-viewport vector icon that scales to its bounds. */
    static final class IconDrawable extends Drawable {
        private final List<Object[]> shapes;
        private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);

        IconDrawable(Icon icon, int color) {
            shapes = shapes(icon);
            stroke.setStyle(Paint.Style.STROKE);
            stroke.setStrokeWidth(1.9f);
            stroke.setStrokeCap(Paint.Cap.ROUND);
            stroke.setStrokeJoin(Paint.Join.ROUND);
            fill.setStyle(Paint.Style.FILL);
            setColor(color);
        }

        void setColor(int color) {
            stroke.setColor(color);
            fill.setColor(color);
            invalidateSelf();
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) return;
            int save = canvas.save();
            canvas.translate(b.left, b.top);
            canvas.scale(b.width() / 24f, b.height() / 24f);
            for (Object[] s : shapes) canvas.drawPath((Path) s[0], (Boolean) s[1] ? fill : stroke);
            canvas.restoreToCount(save);
        }

        @Override public void setAlpha(int alpha) {
            stroke.setAlpha(alpha);
            fill.setAlpha(alpha);
        }

        @Override public void setColorFilter(ColorFilter cf) {
            stroke.setColorFilter(cf);
            fill.setColorFilter(cf);
        }

        @Override public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    static ImageView icon(Context ctx, Icon icon, int color) {
        ImageView v = new ImageView(ctx);
        v.setImageDrawable(new IconDrawable(icon, color));
        v.setScaleType(ImageView.ScaleType.FIT_CENTER);
        return v;
    }

    static void setIcon(ImageView v, Icon icon, int color) {
        v.setImageDrawable(new IconDrawable(icon, color));
    }

    // endregion

    // region Backgrounds

    static GradientDrawable pill(Context ctx, int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(ctx, 20));
        return d;
    }

    static GradientDrawable rounded(Context ctx, int color, int radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(ctx, radiusDp));
        return d;
    }

    static GradientDrawable circle(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(color);
        return d;
    }

    /** Pressed feedback over a shaped background (or a borderless ripple when {@code content} is null). */
    static Drawable ripple(Drawable content) {
        Drawable mask = null;
        if (content != null && content.getConstantState() != null) {
            mask = content.getConstantState().newDrawable().mutate();
        }
        return new RippleDrawable(ColorStateList.valueOf(RIPPLE), content, mask);
    }

    // endregion

    // region Controls

    /** 44dp round touch target with a 24dp icon. */
    static ImageView iconButton(Context ctx, Icon icon, int color) {
        ImageView v = icon(ctx, icon, color);
        int pad = dp(ctx, 10);
        v.setPadding(pad, pad, pad, pad);
        v.setBackground(ripple(null));
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(ctx, 44), dp(ctx, 44)));
        return v;
    }

    static TextView text(Context ctx, float sp, int color, boolean bold) {
        TextView t = new TextView(ctx);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    /** Icon + label in a pill, e.g. comments / share / reply. */
    static final class ActionPill extends LinearLayout {
        final ImageView iconView;
        final TextView label;

        ActionPill(Context ctx, Icon icon, String text, boolean filled) {
            super(ctx);
            setOrientation(HORIZONTAL);
            setGravity(Gravity.CENTER_VERTICAL);
            setPadding(dp(ctx, 10), 0, dp(ctx, 12), 0);
            setBackground(ripple(pill(ctx, filled ? PILL : Color.TRANSPARENT)));
            iconView = icon(ctx, icon, TEXT);
            addView(iconView, new LayoutParams(dp(ctx, 18), dp(ctx, 18)));
            label = text(ctx, 12, TEXT, true);
            LayoutParams lp = new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.leftMargin = dp(ctx, 6);
            addView(label, lp);
            setText(text);
        }

        void setText(String text) {
            label.setText(text);
            label.setVisibility(text == null || text.isEmpty() ? GONE : VISIBLE);
        }
    }

    interface VoteHandler {
        void onVote(int dir);
    }

    /**
     * ⬆ score ⬇. The pill style (posts) turns orange/purple when voted, like Reddit;
     * the flat style (comments) colours the arrows and score instead.
     */
    static final class VoteBar extends LinearLayout {
        private final boolean pillStyle;
        private final ImageView up;
        private final ImageView down;
        private final TextView score;
        private int likes;
        private VoteHandler handler;

        VoteBar(Context ctx, boolean pillStyle) {
            super(ctx);
            this.pillStyle = pillStyle;
            setOrientation(HORIZONTAL);
            setGravity(Gravity.CENTER_VERTICAL);
            int arrow = dp(ctx, pillStyle ? 32 : 30);
            int pad = dp(ctx, 7);
            up = icon(ctx, Icon.UP, TEXT);
            up.setPadding(pad, pad, pad, pad);
            up.setBackground(ripple(null));
            down = icon(ctx, Icon.DOWN, TEXT);
            down.setPadding(pad, pad, pad, pad);
            down.setBackground(ripple(null));
            score = text(ctx, 12, TEXT, true);
            score.setGravity(Gravity.CENTER);
            score.setMinWidth(dp(ctx, 18));
            addView(up, new LayoutParams(arrow, arrow));
            addView(score, new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            addView(down, new LayoutParams(arrow, arrow));
            up.setOnClickListener(v -> {
                if (handler != null) handler.onVote(likes == 1 ? 0 : 1);
            });
            down.setOnClickListener(v -> {
                if (handler != null) handler.onVote(likes == -1 ? 0 : -1);
            });
        }

        void bind(int scoreValue, int likesValue, boolean hidden, VoteHandler h) {
            likes = likesValue;
            handler = h;
            score.setText(hidden ? "Vote" : RAllFormat.formatCount(scoreValue));
            int active = likes > 0 ? UPVOTE : likes < 0 ? DOWNVOTE : 0;
            if (pillStyle) {
                setBackground(pill(getContext(), active != 0 ? active : PILL));
                int fg = active != 0 ? Color.WHITE : TEXT;
                setIcon(up, likes > 0 ? Icon.UP_FILLED : Icon.UP, fg);
                setIcon(down, likes < 0 ? Icon.DOWN_FILLED : Icon.DOWN, fg);
                score.setTextColor(fg);
            } else {
                setIcon(up, likes > 0 ? Icon.UP_FILLED : Icon.UP, likes > 0 ? UPVOTE : TEXT_2);
                setIcon(down, likes < 0 ? Icon.DOWN_FILLED : Icon.DOWN, likes < 0 ? DOWNVOTE : TEXT_2);
                score.setTextColor(active != 0 ? active : TEXT_2);
            }
        }
    }

    /** Standard top bar: back/close icon, title, and room for trailing icon buttons. */
    static LinearLayout topBar(Context ctx, Icon navIcon, String title, View.OnClickListener onNav, int bg) {
        return topBar(ctx, navIcon, title, onNav, bg, TEXT);
    }

    /** Top bar with its own icon and title color, such as white over the image viewer and video player. */
    static LinearLayout topBar(Context ctx, Icon navIcon, String title, View.OnClickListener onNav, int bg, int fg) {
        LinearLayout bar = new LinearLayout(ctx);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(ctx, 4), 0, dp(ctx, 4), 0);
        bar.setBackgroundColor(bg);
        ImageView nav = iconButton(ctx, navIcon, fg);
        nav.setOnClickListener(onNav);
        bar.addView(nav);
        TextView t = text(ctx, 16, fg, true);
        t.setText(title);
        t.setSingleLine(true);
        t.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.leftMargin = dp(ctx, 4);
        bar.addView(t, lp);
        bar.setMinimumHeight(dp(ctx, 56));
        return bar;
    }

    static View divider(Context ctx) {
        View d = new View(ctx);
        d.setBackgroundColor(DIVIDER);
        d.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(ctx, 1) / 2)));
        return d;
    }

    // endregion
}
