package app.geminipatch.extension;

import android.content.res.Resources;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

/** Home and Gemini settings may run in different processes. Read again when Home regains focus. */
public final class HideDiscover implements View.OnAttachStateChangeListener,
        ViewTreeObserver.OnWindowFocusChangeListener {
    private final View home;
    private final View feed;
    private boolean hidden;
    private boolean refreshEnabled;
    private int visibility;

    private HideDiscover(View home, View feed) {
        this.home = home;
        this.feed = feed;
    }

    public static void onAttach(View root) {
        if (root.getId() == View.NO_ID) return;
        Resources res = root.getResources();
        try {
            // Only the outer home control, never an embedded list or the search results screen.
            if (!"googleapp_homescreen_container_view_id".equals(res.getResourceEntryName(root.getId()))) return;
            int id = res.getIdentifier("googleapp_homescreen_discover_fragment_view_id", "id",
                    res.getResourcePackageName(root.getId()));
            if (id == 0) return;
            View feed = root.findViewById(id);
            // The search header and account controls must have their own sibling view.
            if (feed == null || !(feed.getParent() instanceof ViewGroup)
                    || ((ViewGroup) feed.getParent()).getChildCount() < 2) return;
            HideDiscover binding = new HideDiscover(root, feed);
            root.addOnAttachStateChangeListener(binding);
            root.getViewTreeObserver().addOnWindowFocusChangeListener(binding);
            binding.update();
        } catch (Resources.NotFoundException ignored) {
            // Leave unfamiliar home layouts unchanged.
        }
    }

    private void update() {
        if (!GeminiHaptics.hideFeed(home.getContext())) {
            restore();
        } else if (!hidden) {
            visibility = feed.getVisibility();
            refreshEnabled = home.isEnabled();
            hidden = true;
            feed.setVisibility(View.GONE);
            home.setEnabled(false); // Suppress the pull-to-refresh spinner.
        }
    }

    private void restore() {
        if (!hidden) return;
        hidden = false;
        feed.setVisibility(visibility);
        home.setEnabled(refreshEnabled);
    }

    @Override public void onWindowFocusChanged(boolean focused) {
        if (focused) update();
    }

    @Override public void onViewAttachedToWindow(View view) {}

    @Override public void onViewDetachedFromWindow(View view) {
        view.removeOnAttachStateChangeListener(this);
        ViewTreeObserver observer = view.getViewTreeObserver();
        if (observer.isAlive()) observer.removeOnWindowFocusChangeListener(this);
        restore();
    }
}
