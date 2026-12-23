package app.ra1nify.f4t.extension.twitter;

import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import java.util.ArrayList;
import java.util.List;

/**
 * Right-hand detail column used by tablet two-pane layouts.
 *
 * Keeps a small stack of {@link TweetDetailPage} instances while the primary list
 * stays visible on the left. Back pops nested details first and closes the root last;
 * width migrations move the stack between this column and full-page transient pages.
 */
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
        if (currentView != null) currentView.setVisibility(View.GONE);
        current.onHide();
        addPage(model);
        notifyChanged();
    }

    private void addPage(TweetModel model) {
        TweetDetailPage page = new TweetDetailPage(activity, detailPageHost, model,
                theme, topInsetPx);
        page.setInlineBackHandler(inlineBack);
        View view = page.onCreateView();
        if (view == null) {
            try {
                page.onDestroy();
            } catch (Throwable ignored) {
            }
            return;
        }
        if (view.getParent() instanceof ViewGroup) {
            ((ViewGroup) view.getParent()).removeView(view);
        }
        stack.add(page);
        container.addView(view, new FrameLayout.LayoutParams(-1, -1));
        view.setVisibility(View.VISIBLE);
        page.onShow();
    }

    boolean handleBack() {
        if (stack.isEmpty()) return false;
        if (stack.size() == 1) {
            clear();
            return true;
        }
        TweetDetailPage top = stack.remove(stack.size() - 1);
        dismissPage(top);
        TweetDetailPage previous = stack.get(stack.size() - 1);
        View previousView = previous.onCreateView();
        if (previousView != null) previousView.setVisibility(View.VISIBLE);
        previous.onShow();
        notifyChanged();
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
        for (TweetDetailPage page : new ArrayList<>(stack)) {
            dismissPage(page);
        }
        stack.clear();
        if (container != null) container.removeAllViews();
    }

    /**
     * Detaches every stacked detail page so the caller can promote them into the
     * full-page transient stack when the window becomes too narrow for two-pane.
     */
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

    /**
     * Adopts existing detail pages (e.g. full-page detail transients when widening)
     * without rebuilding them, preserving their loaded content and scroll position.
     */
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
