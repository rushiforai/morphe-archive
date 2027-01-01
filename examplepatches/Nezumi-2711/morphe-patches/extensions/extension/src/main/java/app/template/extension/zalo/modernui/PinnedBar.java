package app.template.extension.zalo.modernui;

import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.navigation.liquidglass.LiquidGlassView;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * The pinned-message bar ({@code PinTopicBanner}) in the floating header's look. Zalo's banner stays where it is and
 * keeps working: it only loses its background, gets other margins and colours, and a glass block follows it from
 * behind, inside {@code holder}.
 *
 * <p>Never call {@code animate()} on the banner: Zalo's fade leaves its listener, which hides the banner, on that
 * animator.
 */
final class PinnedBar {
    private static final String TAG = "PinnedBar";
    private static final String BANNER_ID = "chat_layout_group_topic";
    /** The floating header's distance from the screen's edges. */
    private static final int EDGE_DP = 10;
    /** With the 2dp under the header's blocks, the 8dp gap between them. */
    private static final int TOP_DP = 6;
    private static final int RADIUS_DP = 22;
    private static final int DIVIDER_ALPHA = 0x40;

    private final FrameLayout holder;
    private final ViewGroup frame;
    private final View list;
    private final int bannerId;

    private View banner;
    private LiquidGlassView glass;
    private Drawable background;
    private int left;
    private int top;
    private int right;
    /** Null when the banner's contents are not as expected: they then keep Zalo's colours. */
    private Colours colours;

    PinnedBar(FrameLayout holder, ViewGroup frame, View list) {
        this.holder = holder;
        this.frame = frame;
        this.list = list;
        bannerId = holder.getResources().getIdentifier(BANNER_ID, "id", holder.getContext().getPackageName());
    }

    /** As often as {@link FloatingHeader#sync}; changes a view only when it is not as it should be. */
    void sync(ModernChat.Look look, boolean themed, boolean headerShown) {
        View found = find();
        if (found != banner) {
            release();
            if (found != null) take(found, look, themed);
        }
        if (banner == null) return;
        setMargins(dp(EDGE_DP), dp(TOP_DP), dp(EDGE_DP));
        colour(look);
        follow(headerShown);
    }

    /** Gives the banner back as Zalo had it. */
    void release() {
        if (banner == null) return;
        holder.removeView(glass);
        banner.setOnTouchListener(null);
        banner.setBackground(background);
        setMargins(left, top, right);
        restoreColours();
        banner = null;
        glass = null;
        background = null;
        colours = null;
    }

    /** Not findViewById: it would walk the whole chat before every frame. */
    private View find() {
        for (int index = 0; index < frame.getChildCount(); index++) {
            View child = frame.getChildAt(index);
            if (child.getId() == bannerId) return child;
        }
        return null;
    }

    private void take(View found, ModernChat.Look look, boolean themed) {
        if (!(found.getLayoutParams() instanceof FrameLayout.LayoutParams)) return;
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) found.getLayoutParams();
        LiquidGlassView created = HeaderSurface.create(holder.getContext(), look, frame, list, themed, false);
        // Once: every call redraws the glass.
        created.setCornerRadius(dp(RADIUS_DP));
        created.setVisibility(View.INVISIBLE);
        // Above the scrim, below the header's blocks.
        holder.addView(created, 1, new FrameLayout.LayoutParams(0, 0, Gravity.TOP | Gravity.LEFT));

        banner = found;
        glass = created;
        background = found.getBackground();
        left = params.leftMargin;
        top = params.topMargin;
        right = params.rightMargin;
        colours = Colours.of(found);
        found.setBackground(null);
        found.setOnTouchListener((view, event) -> FloatingHeader.press(event, created, null));
    }

    private void setMargins(int newLeft, int newTop, int newRight) {
        if (!(banner.getLayoutParams() instanceof FrameLayout.LayoutParams)) return;
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) banner.getLayoutParams();
        if (params.leftMargin == newLeft && params.topMargin == newTop && params.rightMargin == newRight) return;
        params.setMargins(newLeft, newTop, newRight, params.bottomMargin);
        banner.setLayoutParams(params);
    }

    /** Puts the glass where the banner is and shows as much of it. */
    private void follow(boolean headerShown) {
        int width = banner.getWidth();
        int height = banner.getHeight();
        boolean laidOut = width > 0 && height > 0;
        if (laidOut) place(width, height);
        int visibility = laidOut && headerShown && banner.getVisibility() == View.VISIBLE ? View.VISIBLE : View.INVISIBLE;
        if (glass.getVisibility() != visibility) glass.setVisibility(visibility);
        if (glass.getAlpha() != banner.getAlpha()) glass.setAlpha(banner.getAlpha());
    }

    /** The negative margins cancel size and place, so that the wrapping holder does not grow around the glass. */
    private void place(int width, int height) {
        int x = Math.round(banner.getX() - holder.getX()) - holder.getPaddingLeft();
        int y = Math.round(banner.getY() - holder.getY()) - holder.getPaddingTop();
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) glass.getLayoutParams();
        if (params.width == width && params.height == height && params.leftMargin == x && params.topMargin == y) return;
        params.width = width;
        params.height = height;
        params.setMargins(x, y, -(x + width), -(y + height));
        glass.setLayoutParams(params);
    }

    private void colour(ModernChat.Look look) {
        if (colours == null) return;
        try {
            colours.apply(look.headerTitle, look.headerSubtitle);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            failed(failure);
            restoreColours();
            colours = null;
        }
    }

    private void restoreColours() {
        if (colours == null) return;
        try {
            colours.restore();
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            failed(failure);
        }
    }

    private static void failed(Throwable failure) {
        NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "the pinned message bar keeps Zalo's colours", failure);
    }

    private int dp(int value) {
        return ZaloUi.px(holder.getContext(), value);
    }

    /**
     * The banner's contents are not Views but drawn modules, named as in 26.12.01: texts {@code dmq} with colour
     * {@code B1}, set by {@code I0(int)}; the divider, a plain {@code t3h}, with colour {@code G}, set by {@code W(int)}.
     */
    private static final class Colours {
        private Object title;
        private Object subtitle;
        /** "+N". */
        private Object count;
        private Object divider;
        private Field textColour;
        private Method setTextColour;
        private Field dividerColour;
        private Method setDividerColour;
        private int stockTitle;
        private int stockSubtitle;
        private int stockDivider;
        /** The subtitle colour given by {@link #apply}, which the count may have too. */
        private int applied;

        /** Looks everything up before anything is changed. Null when something is missing. */
        static Colours of(View banner) {
            try {
                Class<?> type = banner.getClass();
                Colours found = new Colours();
                found.title = type.getField("z").get(banner);
                found.subtitle = type.getField("A").get(banner);
                found.count = type.getField("D").get(banner);
                found.textColour = found.title.getClass().getField("B1");
                found.setTextColour = found.title.getClass().getMethod("I0", int.class);
                for (Object module : (List<?>) type.getMethod("getModules").invoke(banner)) {
                    if ("t3h".equals(module.getClass().getName())) found.divider = module;
                }
                found.dividerColour = found.divider.getClass().getField("G");
                found.setDividerColour = found.divider.getClass().getMethod("W", int.class);
                found.stockTitle = found.textColour.getInt(found.title);
                found.stockSubtitle = found.applied = found.textColour.getInt(found.subtitle);
                found.stockDivider = found.dividerColour.getInt(found.divider);
                return found;
            } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
                failed(failure);
                return null;
            }
        }

        void apply(int newTitle, int newSubtitle) throws ReflectiveOperationException {
            text(title, newTitle);
            text(subtitle, newSubtitle);
            // Zalo recolours the count on every refresh: the subtitle's colour, or the primary one for news, which stays.
            int now = textColour.getInt(count);
            if (now == stockSubtitle || now == applied) text(count, newSubtitle);
            applied = newSubtitle;
            divider(newSubtitle & 0x00FFFFFF | DIVIDER_ALPHA << 24);
        }

        void restore() throws ReflectiveOperationException {
            text(title, stockTitle);
            text(subtitle, stockSubtitle);
            if (textColour.getInt(count) == applied) text(count, stockSubtitle);
            divider(stockDivider);
        }

        private void text(Object module, int colour) throws ReflectiveOperationException {
            if (textColour.getInt(module) != colour) setTextColour.invoke(module, colour);
        }

        private void divider(int colour) throws ReflectiveOperationException {
            if (dividerColour.getInt(divider) != colour) setDividerColour.invoke(divider, colour);
        }
    }
}
