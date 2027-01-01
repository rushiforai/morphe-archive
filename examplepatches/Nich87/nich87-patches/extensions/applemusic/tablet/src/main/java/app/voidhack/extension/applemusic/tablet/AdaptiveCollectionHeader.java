package app.voidhack.extension.applemusic.tablet;

import android.content.Context;
import android.graphics.Insets;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.Guideline;
import androidx.recyclerview.widget.RecyclerView;

/** Adapts the stock side-by-side collection binding without changing its touch coordinates. */
public final class AdaptiveCollectionHeader extends ConstraintLayout {
    private final int[] location = new int[2];
    private int viewportHeight;
    private boolean adapted;
    private WindowLayout.MiniPlayer mini;
    private Guideline begin, top;
    private View art, gutter, bottom, shuffle, play, action, captionRow, socialBadges;
    private TextView title, artist, caption, description;

    private final ViewTreeObserver.OnGlobalLayoutListener checkViewport = () -> {
        int height = visibleViewportHeight();
        if (height != viewportHeight) {
            viewportHeight = height;
            requestLayout();
        }
    };

    public AdaptiveCollectionHeader(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public AdaptiveCollectionHeader(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    private int id(String name) {
        return getResources().getIdentifier(name, "id", getContext().getPackageName());
    }

    @Override protected void onFinishInflate() {
        super.onFinishInflate();
        mini = new WindowLayout.MiniPlayer(getContext());
        begin = findViewById(id("cover_art_begin"));
        top = findViewById(id("cover_art_top"));
        art = findViewById(id("image_view_shadow_container"));
        gutter = findViewById(id("gutter"));
        bottom = findViewById(id("bottom_margin"));
        title = findViewById(id("collection_header_title"));
        artist = findViewById(id("collection_header_artist"));
        captionRow = findViewById(id("caption_and_audio_badges_flexbox"));
        socialBadges = findViewById(id("social_badges_container"));
        caption = findViewById(id("collection_header_caption"));
        description = findViewById(id("collection_header_desc"));
        // The hidden search-mode group reuses the same IDs.
        View buttons = findViewById(id("playback_buttons"));
        shuffle = buttons.findViewById(id("button_shuffle"));
        play = buttons.findViewById(id("button_play"));
        action = buttons.findViewById(id("button_action"));
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        getViewTreeObserver().addOnGlobalLayoutListener(checkViewport);
    }

    @Override protected void onDetachedFromWindow() {
        getViewTreeObserver().removeOnGlobalLayoutListener(checkViewport);
        super.onDetachedFromWindow();
    }

    // Keep the binding's unkeyed tag and the controller's animated root height untouched.
    private static final class Stock {
        final int width, height, start, end, top, bottom, lines;
        final float textSize;
        int visibility = -1;

        Stock(View view) {
            ViewGroup.MarginLayoutParams p = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
            width = p.width;
            height = p.height;
            start = p.getMarginStart();
            end = p.getMarginEnd();
            top = p.topMargin;
            bottom = p.bottomMargin;
            lines = view instanceof TextView text ? text.getMaxLines() : 0;
            textSize = view instanceof TextView text ? text.getTextSize() : 0;
        }
    }

    private Stock stock(View view) {
        if (view.getTag(getId()) instanceof Stock saved) return saved;
        Stock saved = new Stock(view);
        view.setTag(getId(), saved);
        return saved;
    }

    private int px(float dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        int width = MeasureSpec.getSize(widthSpec);
        if (width > 0 && getLayoutParams() instanceof ViewGroup.MarginLayoutParams params) {
            if (viewportHeight == 0) viewportHeight = visibleViewportHeight();
            float density = getResources().getDisplayMetrics().density;
            // RecyclerView has already subtracted the end margin from the width spec.
            int total = width + params.getMarginEnd();
            SplitControlsPolicy.HeaderFit fit = new SplitControlsPolicy.HeaderFit(
                    WindowLayout.wide(getContext()), total / density, viewportHeight / density);
            if (!fit.compact && !adapted) {
                super.onMeasure(widthSpec, heightSpec);
                return;
            }
            adapted = fit.compact;
            Stock root = stock(this);
            int edge = fit.compact ? px(fit.edge) : root.end;
            if (params.getMarginEnd() != edge) {
                params.setMarginEnd(edge);
                setLayoutParams(params);
            }
            begin.setGuidelineBegin(fit.compact ? edge : stock(gutter).width);
            top.setGuidelineBegin(fit.compact ? px(fit.top) : getResources().getDimensionPixelSize(
                    getResources().getIdentifier("header_non_uber_cover_art_margin_top", "dimen",
                            getContext().getPackageName())));
            size(art, fit.compact, px(fit.artwork), px(fit.artwork));
            size(gutter, fit.compact, edge, stock(gutter).height);
            size(bottom, fit.compact, stock(bottom).width, px(fit.bottom));
            int column = total - 3 * edge - px(fit.artwork);
            int diameter = px(fit.button), gap = px(fit.gap);
            boolean narrow = fit.compact && (column < px(288) || fit.button < 48);
            button(shuffle, narrow, diameter, diameter, 0, gap);
            button(action, narrow, diameter, diameter, gap, 0);
            button(play, narrow, Math.min(px(160), Math.max(1, column - 2 * diameter - 4 * gap)),
                    diameter, gap, gap);
            text(title, fit, fit.metadata < 100 ? 1 : 2, 19);
            text(artist, fit, 1, 16);
            text(caption, fit, 1, 12);
            text(description, fit, 1, 13);
            // Keep whole lines. Drop optional rows before they displace the action row.
            boolean titleOnly = fit.compact && fit.metadata < 50;
            collapse(artist, titleOnly);
            collapse(socialBadges, titleOnly);
            collapse(captionRow, fit.compact && fit.metadata < 74);
            collapse(description, fit.hideDescription);
            margins(artist, fit.compact, 1, 0);
            margins(captionRow, fit.compact, 2, 0);
            margins(description, fit.compact, 4, 4);
            // Large fonts and wrapped audio badges can exceed the nominal line heights.
            // Bound the measured stack without changing the controller's root layout params.
            if (fit.compact && MeasureSpec.getMode(heightSpec) == MeasureSpec.UNSPECIFIED) {
                heightSpec = MeasureSpec.makeMeasureSpec(viewportHeight, MeasureSpec.AT_MOST);
            }
        }
        super.onMeasure(widthSpec, heightSpec);
    }

    private void collapse(View view, boolean hide) {
        Stock saved = stock(view);
        if (hide && view.getVisibility() != GONE) {
            saved.visibility = view.getVisibility();
            view.setVisibility(GONE);
        } else if (!hide && saved.visibility != -1) {
            view.setVisibility(saved.visibility);
            saved.visibility = -1;
        }
    }

    private void margins(View view, boolean compact, int topDp, int bottomDp) {
        Stock saved = stock(view);
        ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
        int above = compact ? px(topDp) : saved.top;
        int below = compact ? px(bottomDp) : saved.bottom;
        if (lp.topMargin == above && lp.bottomMargin == below) return;
        lp.topMargin = above;
        lp.bottomMargin = below;
        view.setLayoutParams(lp);
    }

    private void size(View view, boolean compact, int width, int height) {
        Stock saved = stock(view);
        ViewGroup.LayoutParams lp = view.getLayoutParams();
        int w = compact ? width : saved.width;
        int h = compact ? height : saved.height;
        if (lp.width == w && lp.height == h) return;
        lp.width = w;
        lp.height = h;
        view.setLayoutParams(lp);
    }

    private void button(View view, boolean narrow, int width, int height, int start, int end) {
        size(view, narrow, width, height);
        ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
        int s = narrow ? start : stock(view).start;
        int e = narrow ? end : stock(view).end;
        if (lp.getMarginStart() == s && lp.getMarginEnd() == e) return;
        lp.setMarginStart(s);
        lp.setMarginEnd(e);
        view.setLayoutParams(lp);
    }

    private void text(TextView text, SplitControlsPolicy.HeaderFit fit, int lines, int maxSp) {
        Stock saved = stock(text);
        int max = fit.compact ? lines : saved.lines;
        float size = fit.tightText ? Math.min(saved.textSize, TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP, maxSp, getResources().getDisplayMetrics())) : saved.textSize;
        if (text.getMaxLines() != max) text.setMaxLines(max);
        if (Math.abs(text.getTextSize() - size) > .25f) text.setTextSize(TypedValue.COMPLEX_UNIT_PX, size);
    }

    private int visibleViewportHeight() {
        View root = getRootView();
        WindowInsets insets = getRootWindowInsets();
        Insets system = insets == null ? Insets.NONE
                : insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
        int height = root == this || root.getHeight() <= 0
                ? getContext().getSystemService(WindowManager.class).getCurrentWindowMetrics().getBounds().height()
                : root.getHeight();
        int listTop = 0;
        int windowBottom = height - system.bottom;
        // The list stays put while its header scrolls and PlaylistPageController animates.
        for (View v = this; v.getParent() instanceof View parent; v = parent) {
            if (parent instanceof RecyclerView && parent.getHeight() > 0) {
                parent.getLocationInWindow(location);
                listTop = location[1] + parent.getPaddingTop();
                windowBottom = Math.min(windowBottom, location[1] + parent.getHeight());
                break;
            }
        }
        return SplitControlsPolicy.headerViewportHeight(system.top + px(64), windowBottom, listTop, mini.top(root));
    }
}
