package app.template.extension.zalo.update;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.HashMap;
import java.util.Map;

import app.template.extension.zalo.modernui.ModernHeader;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.settings.SearchIndex;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * A drawn stand-in of a Zalo screen for the What's new carousel, drawn after real screenshots: Zalo's
 * own line icons ({@code zds_ic_*}) and the colours of the real code where Nezumi owns them. It
 * references no Zalo view, so it never breaks with a Zalo update. Screens come in the classic look or
 * Modern UI's ({@link #build} with {@code modern}); every part a step can point at is registered under
 * its {@link WhatsNew.Mock} slot name. The screens live in {@link ChatMock} and {@link MediaMock}; this
 * class holds the frame, the slots and the parts they share.
 *
 * <p><b>Adding a screen:</b> a {@link WhatsNew.Mock} constant with its slots, a method drawing it in
 * the subclass of its kind (or a new subclass), and a case in that subclass's {@link #draw}.
 */
abstract class MockScreen {
    static final int HEIGHT_DP = 220;

    final FrameLayout root;
    final Spotlight spotlight;
    final Map<String, View> slots = new HashMap<>();
    final Context context;
    final boolean dark;
    final boolean vietnamese;
    /** Modern UI look for the chat and viewer screens. */
    final boolean modern;

    MockScreen(Context context, boolean dark, boolean vietnamese, boolean modern) {
        this.context = context;
        this.dark = dark;
        this.vietnamese = vietnamese;
        this.modern = modern;
        root = new FrameLayout(context);
        root.setBackgroundColor(ZaloUi.surface(context, dark));
        ZaloUi.clipRounded(root, px(12));
        // Decorative: the caption under it carries the meaning for screen readers.
        root.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        spotlight = new Spotlight(context, dark);
    }

    /** Draws {@code mock} into {@code content}, a full-size column. */
    abstract void draw(WhatsNew.Mock mock, LinearLayout content);

    /** {@code mock} in the look the user has now. */
    static MockScreen build(Context context, WhatsNew.Mock mock, boolean dark, boolean vietnamese) {
        boolean chat = mock == WhatsNew.Mock.FILE_CHAT;
        return build(context, mock, dark, vietnamese, chat ? modernChatOn(context) : modernHeaderOn(context));
    }

    static MockScreen build(Context context, WhatsNew.Mock mock, boolean dark, boolean vietnamese, boolean modern) {
        MockScreen screen;
        switch (mock) {
            case FILE_CHAT:
            case TIME_CHAT:
                // Revealing the time is Modern UI only: always in its look.
                screen = new ChatMock(context, dark, vietnamese, modern || mock == WhatsNew.Mock.TIME_CHAT);
                break;
            default:
                screen = new MediaMock(context, dark, vietnamese, modern);
        }
        LinearLayout content = screen.column();
        screen.draw(mock, content);
        screen.root.addView(content, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT));
        screen.root.addView(screen.spotlight, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT));
        return screen;
    }

    private static boolean modernChatOn(Context context) {
        try {
            return SearchIndex.isApplied("modern_ui_chat") && NezumiPrefs.bool(context, NezumiPrefs.MODERN_UI_CHAT, true);
        } catch (RuntimeException | LinkageError failure) {
            return false;
        }
    }

    private static boolean modernHeaderOn(Context context) {
        try {
            return ModernHeader.pagesUseFlatHeader(context);
        } catch (RuntimeException | LinkageError failure) {
            return false;
        }
    }

    // ==================== shared parts ====================

    /** The view of {@code slot}, or null for a slot this screen does not have. */
    View slot(String slot) {
        return slots.get(slot);
    }
    /** A text stand-in of a fixed size; added without params, it keeps its own (a bare View fills WRAP_CONTENT). */
    View bar(int widthDp, int heightDp, int color, int alpha, int topMarginDp) {
        View bar = new View(context);
        bar.setBackground(round((color & 0x00FFFFFF) | (alpha << 24), heightDp / 2f));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(px(widthDp), px(heightDp));
        params.topMargin = px(topMarginDp);
        bar.setLayoutParams(params);
        return bar;
    }
    View circle(int color, int sizeDp) {
        View circle = new View(context);
        circle.setBackground(oval(color));
        circle.setMinimumWidth(px(sizeDp));
        circle.setMinimumHeight(px(sizeDp));
        return circle;
    }
    TextView label(String value, int sp, int color) {
        TextView text = ZaloUi.text(context, value, dark);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        text.setTextColor(color);
        text.setSingleLine(true);
        return text;
    }
    LinearLayout column() {
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }
    LinearLayout row() {
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.HORIZONTAL);
        layout.setGravity(Gravity.CENTER_VERTICAL);
        return layout;
    }
    GradientDrawable round(int color, float radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(px(radiusDp));
        return drawable;
    }
    GradientDrawable oval(int color) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.OVAL);
        drawable.setColor(color);
        return drawable;
    }
    static LinearLayout.LayoutParams wrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }
    static LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }
    static LinearLayout.LayoutParams alignedWrap(int gravity) {
        LinearLayout.LayoutParams params = wrap();
        params.gravity = gravity;
        return params;
    }
    int px(float dp) {
        return ZaloUi.px(context, dp);
    }
    /**
     * A screen header: Zalo's classic one (accent fill, white ink) or Modern UI's flat one with a hairline.
     * {@code avatar}: the 32dp round avatar Modern UI adds in one-to-one chats. {@code icons}: zds icon names.
     */
    LinearLayout screenHeader(String title, boolean avatar, String[] icons) {
        LinearLayout header = row();
        header.setPadding(px(4), 0, px(6), 0);
        header.setMinimumHeight(px(48));
        int ink = headerInk();
        if (modern) {
            GradientDrawable fill = new GradientDrawable();
            fill.setColor(ZaloUi.flatHeader(context, dark)[0]);
            header.setBackground(fill);
            header.setElevation(px(1));
        } else {
            int[] colors = ZaloUi.classicHeader(context, dark);
            header.setBackground(new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                new int[] { colors[0], colors[1] }));
        }
        header.addView(zds("arrow_left", ink), new LinearLayout.LayoutParams(px(40), px(40)));
        if (avatar && modern) {
            View face = circle(dark ? 0xFF3A3D42 : 0xFFD5DAE1, 28);
            LinearLayout.LayoutParams faceParams = new LinearLayout.LayoutParams(px(28), px(28));
            faceParams.rightMargin = px(8);
            header.addView(face, faceParams);
        }
        TextView name = label(title, 16, ink);
        if (!modern) name.setTypeface(Typeface.DEFAULT_BOLD);
        header.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        if (icons != null) {
            for (String icon : icons) header.addView(zds(icon, ink), new LinearLayout.LayoutParams(px(36), px(40)));
        }
        slots.put("header", header);
        return header;
    }
    int headerInk() {
        return modern ? ZaloUi.flatHeader(context, dark)[1] : ZaloUi.classicHeader(context, dark)[2];
    }
    /** Zalo's own line icon {@code zds_ic_<name>_line_24}, tinted {@code color}; blank when missing. */
    View zds(String name, int color) {
        ImageView view = new ImageView(context);
        Drawable drawable = ZaloUi.zdsIcon(context, name, dark);
        if (drawable != null) {
            drawable.setTint(color);
            view.setImageDrawable(drawable);
        }
        // At its 24dp size, smaller only in a smaller box.
        view.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        return view;
    }
}
