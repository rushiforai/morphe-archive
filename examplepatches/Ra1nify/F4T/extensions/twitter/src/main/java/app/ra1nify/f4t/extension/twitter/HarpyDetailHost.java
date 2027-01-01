package app.ra1nify.f4t.extension.twitter;

import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import java.util.ArrayList;
import java.util.List;

/** Right-hand detail column for tablet two-pane layouts. */
final class HarpyDetailHost {

    interface Host {
        void onDetailHostChanged();
    }

    private final HarpyActivity activity;
    private final FrameLayout container;
    private final View divider;
    private final Host host;
    private final int topInsetPx;
    private final ArrayList<TweetDetailPage> stack = new ArrayList<>();
    private HarpyTheme theme;
    private boolean paneVisible;

    private final Runnable inlineBack = new Runnable() {
        @Override
        public void run() {
            handleBack();
        }
    };

    private final TweetDetailPage.Host detailPageHost = new TweetDetailPage.Host() {
        @Override
        public void onDetailBack() {
            handleBack();
        }

        @Override
        public void openTweetDetail(TweetModel model) {
            pushNested(model);
        }

        @Override
        public void openReply(TweetModel model) {
            activity.openReply(model);
        }

        @Override
        public void openQuote(TweetModel model) {
            activity.openQuote(model);
        }

        @Override
        public void openRetweeters(TweetModel model) {
            activity.openRetweeters(model);
        }

        @Override
        public void openArticle(String articleRestId) {
            activity.openArticle(articleRestId);
        }

        @Override
        public void openAuthor(TweetModel model) {
            activity.openAuthor(model);
        }
    };

    HarpyDetailHost(HarpyActivity activity, FrameLayout container, View divider,
                    Host host, HarpyTheme theme, int topInsetPx) {
        this.activity = activity;
        this.container = container;
        this.divider = divider;
        this.host = host;
        this.theme = theme;
        this.topInsetPx = topInsetPx;
        applyTheme();
        setPaneVisible(false);
    }

    private void applyTheme() {
        if (divider != null && theme != null) {
            divider.setBackgroundColor(theme.divider);
        }
    }

    boolean hasContent() {
        return !stack.isEmpty();
    }

    boolean isPaneVisible() {
        return paneVisible;
    }

    int depth() {
        return stack.size();
    }

    List<TweetModel> getModels() {
        List<TweetModel> models = new ArrayList<>();
        for (TweetDetailPage page : stack) {
            TweetModel model = page.getModel();
            if (model != null) models.add(model);
        }
        return models;
    }

    TweetModel getRootModel() {
        if (stack.isEmpty()) return null;
        return stack.get(0).getModel();
    }

    void showRoot(TweetModel model) {
        if (model == null) return;
        destroyPages();
        addPage(model);
        notifyChanged();
    }

    void pushNested(TweetModel model) {
        if (model == null) return;
        if (stack.isEmpty()) {
            showRoot(model);
            return;
        }
        TweetDetailPage current = stack.get(stack.size() - 1);
        View currentView = current.onCreateView();
        current.onHide();
        TweetDetailPage next = addPage(model);
        if (next != null) {
            animateSwap(currentView, next.onCreateView(), true, null);
        } else if (currentView != null) {
            currentView.setVisibility(View.GONE);
        }
        notifyChanged();
    }

    private TweetDetailPage addPage(TweetModel model) {
        TweetDetailPage page = new TweetDetailPage(activity, detailPageHost, model,
                theme, topInsetPx);
        page.setInlineBackHandler(inlineBack);
        View view = page.onCreateView();
        if (view == null) {
            try {
                page.onDestroy();
            } catch (Throwable ignored) {
            }
            return null;
        }
        if (view.getParent() instanceof ViewGroup) {
            ((ViewGroup) view.getParent()).removeView(view);
        }
        stack.add(page);
        container.addView(view, new FrameLayout.LayoutParams(-1, -1));
        view.setVisibility(View.VISIBLE);
        page.onShow();
        return page;
    }

    boolean handleBack() {
        if (stack.isEmpty()) return false;
        if (stack.size() == 1) {
            clear();
            return true;
        }
        final TweetDetailPage top = stack.remove(stack.size() - 1);
        top.onHide();
        final View topView = top.onCreateView();
        TweetDetailPage previous = stack.get(stack.size() - 1);
        View previousView = previous.onCreateView();
        if (previousView != null) {
            previousView.setVisibility(View.VISIBLE);
            previousView.bringToFront();
            if (topView != null) topView.bringToFront();
        }
        previous.onShow();
        boolean animated = animateSwap(topView, previousView, false, new Runnable() {
            @Override
            public void run() {
                dismissPage(top);
            }
        });
        if (!animated) {
            dismissPage(top);
        }
        notifyChanged();
        return true;
    }

    private boolean animateSwap(final View oldView, final View nextView,
                                boolean isPush, final Runnable onEnd) {
        if (theme == null || theme.performanceMode || container == null
                || oldView == null || nextView == null || oldView == nextView) {
            if (oldView != null && oldView != nextView) oldView.setVisibility(View.GONE);
            if (nextView != null) {
                nextView.setVisibility(View.VISIBLE);
                nextView.setAlpha(1f);
                nextView.setTranslationX(0f);
            }
            return false;
        }
        int width = container.getWidth();
        if (width <= 0) {
            oldView.setVisibility(View.GONE);
            nextView.setVisibility(View.VISIBLE);
            nextView.setAlpha(1f);
            nextView.setTranslationX(0f);
            return false;
        }
        oldView.animate().cancel();
        nextView.animate().cancel();
        android.view.animation.PathInterpolator easing =
                new android.view.animation.PathInterpolator(0.2f, 0f, 0f, 1f);
        nextView.setVisibility(View.VISIBLE);
        if (isPush) {
            nextView.setTranslationX(width * 0.16f);
            nextView.setAlpha(0f);
            nextView.animate()
                    .translationX(0f)
                    .alpha(1f)
                    .setDuration(220)
                    .setInterpolator(easing)
                    .start();
            oldView.animate()
                    .translationX(-width * 0.05f)
                    .alpha(0f)
                    .setDuration(160)
                    .setInterpolator(easing)
                    .withEndAction(new Runnable() {
                        @Override
                        public void run() {
                            oldView.setVisibility(View.GONE);
                            oldView.setAlpha(1f);
                            oldView.setTranslationX(0f);
                            if (onEnd != null) onEnd.run();
                        }
                    })
                    .start();
        } else {
            nextView.setTranslationX(-width * 0.05f);
            nextView.setAlpha(0.85f);
            nextView.animate()
                    .translationX(0f)
                    .alpha(1f)
                    .setDuration(180)
                    .setInterpolator(easing)
                    .start();
            oldView.animate()
                    .translationX(width * 0.20f)
                    .alpha(0f)
                    .setDuration(180)
                    .setInterpolator(easing)
                    .withEndAction(new Runnable() {
                        @Override
                        public void run() {
                            oldView.setVisibility(View.GONE);
                            oldView.setAlpha(1f);
                            oldView.setTranslationX(0f);
                            if (onEnd != null) onEnd.run();
                        }
                    })
                    .start();
        }
        return true;
    }

    private void dismissPage(TweetDetailPage page) {
        if (page == null) return;
        page.onHide();
        View view = page.onCreateView();
        if (view != null && view.getParent() instanceof ViewGroup) {
            ((ViewGroup) view.getParent()).removeView(view);
        }
        try {
            page.onDestroy();
        } catch (Throwable ignored) {
        }
    }

    void clear() {
        if (stack.isEmpty()) {
            if (paneVisible) setPaneVisible(false);
            return;
        }
        destroyPages();
        notifyChanged();
    }

    private void destroyPages() {
        if (container != null) {
            for (int i = 0; i < container.getChildCount(); i++) {
                container.getChildAt(i).animate().cancel();
            }
        }
        for (TweetDetailPage page : new ArrayList<>(stack)) {
            dismissPage(page);
        }
        stack.clear();
        if (container != null) container.removeAllViews();
    }

    /** Detaches stacked detail pages for transfer to the transient stack. */
    List<TweetDetailPage> detachAllAsPages() {
        List<TweetDetailPage> pages = new ArrayList<>(stack);
        for (TweetDetailPage page : pages) {
            page.onHide();
            page.setHost(activity);
            page.setInlineBackHandler(null);
            View view = page.onCreateView();
            if (view != null && view.getParent() instanceof ViewGroup) {
                ((ViewGroup) view.getParent()).removeView(view);
            }
        }
        stack.clear();
        if (container != null) container.removeAllViews();
        setPaneVisible(false);
        return pages;
    }

    /** Adopts existing detail pages into the column. */
    void adoptPages(List<TweetDetailPage> pages) {
        if (pages == null || pages.isEmpty()) return;
        destroyPages();
        int count = pages.size();
        for (int i = 0; i < count; i++) {
            TweetDetailPage page = pages.get(i);
            page.setHost(detailPageHost);
            page.setInlineBackHandler(inlineBack);
            View view = page.onCreateView();
            if (view == null) continue;
            if (view.getParent() instanceof ViewGroup) {
                ((ViewGroup) view.getParent()).removeView(view);
            }
            stack.add(page);
            container.addView(view, new FrameLayout.LayoutParams(-1, -1));
            view.setVisibility(i == count - 1 ? View.VISIBLE : View.GONE);
            if (i < count - 1) {
                page.onHide();
            } else {
                page.onShow();
            }
        }
        notifyChanged();
    }

    void onThemeChanged(HarpyTheme newTheme) {
        if (newTheme == null) return;
        theme = newTheme;
        applyTheme();
        for (TweetDetailPage page : new ArrayList<>(stack)) {
            try {
                page.onThemeChanged(theme);
            } catch (Throwable ignored) {
            }
        }
    }

    void setPaneVisible(boolean show) {
        boolean changed = paneVisible != show;
        paneVisible = show;
        if (container != null) {
            container.setVisibility(show ? View.VISIBLE : View.GONE);
        }
        if (divider != null) {
            divider.setVisibility(show ? View.VISIBLE : View.GONE);
        }
        if (changed && container != null && container.getParent() instanceof View) {
            ((View) container.getParent()).requestLayout();
        }
    }

    void destroy() {
        destroyPages();
        setPaneVisible(false);
    }

    private void notifyChanged() {
        if (host != null) host.onDetailHostChanged();
    }
}
