package app.ayufa.extension.twitch;

import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ImageView;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Runtime hook for hiding the empty gray band that appears above chat when the leaderboards
 * header has no visible content (for example while pinned/paid comments or Drops are shown and
 * leaderboards/Bits buttons are hidden).
 *
 * The band is the "leaderboards_with_extension_header" container. It is collapsed by setting its
 * layout height to 0 while neither the leaderboards row nor the extension icons row has visible
 * content. Twitch's header pager view may call setVisibility(VISIBLE) on this container again, so
 * height collapsing (rather than changing visibility) keeps the band gone without fighting it.
 *
 * Twitch sometimes leaves zero-height placeholder views (empty text rows / image widgets) inside
 * the leaderboards pager item; those views are technically VISIBLE and would otherwise be treated
 * as content, leaving only the item's vertical padding visible as an empty 12dp strip. To avoid
 * that, an expanded band is only kept open when some content view actually has a positive measured
 * height. When collapsed, the band is re-expanded only if the loose content signature changes
 * (real leaderboard/extension content appeared), so zero-height placeholders cannot make the band
 * oscillate between expanded and collapsed.
 */
@SuppressWarnings("unused")
public final class TwitchChatHeaderBand {
    private static final Map<View, BandWatcher> WATCHERS = new WeakHashMap<View, BandWatcher>();

    private TwitchChatHeaderBand() {
    }

    /** Bytecode hook: called at the start of the chat view delegate constructor with the chat root. */
    public static void attach(View root) {
        if (root == null) return;
        synchronized (WATCHERS) {
            if (WATCHERS.containsKey(root)) return;
            BandWatcher watcher = new BandWatcher(root);
            WATCHERS.put(root, watcher);
            root.addOnAttachStateChangeListener(watcher);
            if (root.isAttachedToWindow()) {
                watcher.onViewAttachedToWindow(root);
            }
        }
    }

    private static final class BandWatcher implements View.OnAttachStateChangeListener, ViewTreeObserver.OnGlobalLayoutListener {
        private final WeakReference<View> rootRef;
        private ViewTreeObserver observed;
        private boolean collapsed = false;
        private int savedHeight = ViewGroup.LayoutParams.WRAP_CONTENT;
        private int bandId;
        private int leaderboardsId;
        private int extensionsId;
        private long collapsedSignature;
        private boolean hasCollapsedSignature;

        BandWatcher(View root) {
            this.rootRef = new WeakReference<View>(root);
        }

        @Override
        public void onViewAttachedToWindow(View v) {
            View root = rootRef.get();
            if (root == null) return;
            ViewTreeObserver vto = root.getViewTreeObserver();
            if (observed != vto) {
                detachObserver();
                observed = vto;
                if (vto.isAlive()) {
                    vto.addOnGlobalLayoutListener(this);
                }
            }
            onGlobalLayout();
        }

        @Override
        public void onViewDetachedFromWindow(View v) {
            detachObserver();
        }

        private void detachObserver() {
            if (observed != null && observed.isAlive()) {
                observed.removeOnGlobalLayoutListener(this);
            }
            observed = null;
        }

        @Override
        public void onGlobalLayout() {
            try {
                View root = rootRef.get();
                if (root == null) return;
                View band = findCached(root, bandId, "leaderboards_with_extension_header");
                if (band == null) return;
                bandId = band.getId();
                collapseIfEmpty(root, band);
            } catch (Throwable ignored) {
            }
        }

        private View findCached(View root, int cachedId, String name) {
            try {
                int id = cachedId;
                if (id == 0) {
                    id = root.getResources().getIdentifier(name, "id", root.getContext().getPackageName());
                }
                return id == 0 ? null : root.findViewById(id);
            } catch (Throwable ignored) {
                return null;
            }
        }

        private void collapseIfEmpty(View root, View band) {
            ViewGroup.LayoutParams lp = band.getLayoutParams();
            if (lp == null) return;

            if (!TwitchSettings.isHideEmptyChatHeaderBandEnabled()) {
                if (collapsed) {
                    collapsed = false;
                    if (lp.height == 0) {
                        lp.height = savedHeight;
                        band.setLayoutParams(lp);
                    }
                }
                return;
            }

            View leaderboards = findCached(root, leaderboardsId, "leaderboards_container");
            if (leaderboards != null) leaderboardsId = leaderboards.getId();
            View extensions = findCached(root, extensionsId, "leaderboards_extensions_container");
            if (extensions != null) extensionsId = extensions.getId();

            boolean loose = hasLooseContent(leaderboards, false) || hasLooseContent(extensions, true);
            if (lp.height != 0) {
                // Band is currently expanded: keep it open only when real content has a measured size.
                boolean rendered = hasRenderedContent(leaderboards, false) || hasRenderedContent(extensions, true);
                if (!rendered) {
                    savedHeight = lp.height;
                    collapsed = true;
                    collapsedSignature = contentSignature(leaderboards, false) ^ (contentSignature(extensions, true) * 31L);
                    hasCollapsedSignature = true;
                    lp.height = 0;
                    band.setLayoutParams(lp);
                }
            } else if (loose) {
                // Band is collapsed: re-expand only if the loose content signature changed since
                // the last collapse, so zero-height placeholders cannot cause an expand/collapse loop.
                long sig = contentSignature(leaderboards, false) ^ (contentSignature(extensions, true) * 31L);
                if (!collapsed || !hasCollapsedSignature || sig != collapsedSignature) {
                    collapsed = false;
                    hasCollapsedSignature = false;
                    lp.height = savedHeight;
                    band.setLayoutParams(lp);
                }
            }
        }

        private static boolean hasLooseContent(View view, boolean extensionRow) {
            if (view == null || !view.isShown()) return false;
            if (extensionRow) return hasExtensionEntryPoints(view);
            return hasMeaningfulContent(view, false);
        }

        private static boolean hasRenderedContent(View view, boolean extensionRow) {
            if (view == null || !view.isShown()) return false;
            if (extensionRow) return hasExtensionEntryPoints(view) && view.getHeight() > 0;
            return hasMeaningfulContent(view, true);
        }

        /**
         * The extension row inflates extension_entry_point_icons, whose "default_button" (puzzle
         * icon) is visible in XML by default and only hidden once Twitch pushes an extension state
         * update. When no extension state ever arrives (common on channels without extensions),
         * that leftover button keeps the whole band measured even though nothing is actually shown.
         * Only treat the row as content when real extension icon children exist.
         */
        private static boolean hasExtensionEntryPoints(View extensions) {
            try {
                int iconsId = extensions.getResources().getIdentifier(
                        "extension_icons_container", "id", extensions.getContext().getPackageName());
                if (iconsId != 0) {
                    View icons = extensions.findViewById(iconsId);
                    if (icons instanceof ViewGroup) {
                        ViewGroup group = (ViewGroup) icons;
                        if (group.isShown() && group.getChildCount() > 0) return true;
                    }
                }
            } catch (Throwable ignored) {
            }
            return false;
        }

        private static long contentSignature(View view, boolean extensionRow) {
            long[] acc = new long[] { 17L };
            collectSignature(view, extensionRow, acc);
            return acc[0];
        }

        private static void collectSignature(View view, boolean extensionRow, long[] acc) {
            if (view == null || !view.isShown()) return;
            if (extensionRow) {
                if (!hasExtensionEntryPoints(view)) return;
                try {
                    int iconsId = view.getResources().getIdentifier(
                            "extension_icons_container", "id", view.getContext().getPackageName());
                    View icons = iconsId == 0 ? null : view.findViewById(iconsId);
                    if (icons instanceof ViewGroup) {
                        ViewGroup group = (ViewGroup) icons;
                        acc[0] = acc[0] * 31L + group.getChildCount();
                        for (int i = 0; i < group.getChildCount(); i++) {
                            acc[0] = acc[0] * 31L + System.identityHashCode(group.getChildAt(i));
                        }
                    }
                } catch (Throwable ignored) {
                }
                return;
            }
            if (view instanceof TextView) {
                CharSequence text = ((TextView) view).getText();
                if (text != null && text.toString().trim().length() > 0) {
                    acc[0] = acc[0] * 31L + System.identityHashCode(view);
                    acc[0] = acc[0] * 31L + text.toString().hashCode();
                }
                return;
            }
            if (view instanceof ImageView) {
                Drawable drawable = ((ImageView) view).getDrawable();
                if (drawable != null) {
                    acc[0] = acc[0] * 31L + System.identityHashCode(view);
                    acc[0] = acc[0] * 31L + System.identityHashCode(drawable);
                }
                return;
            }
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                if (isComposeView(view)) {
                    if (view.getWidth() > 0 && view.getHeight() > 0) {
                        acc[0] = acc[0] * 31L + System.identityHashCode(view);
                    }
                    return;
                }
                for (int i = 0; i < group.getChildCount(); i++) {
                    collectSignature(group.getChildAt(i), false, acc);
                }
                return;
            }
            CharSequence desc = view.getContentDescription();
            if (desc != null && desc.toString().trim().length() > 0) {
                acc[0] = acc[0] * 31L + System.identityHashCode(view);
                acc[0] = acc[0] * 31L + desc.toString().hashCode();
            }
        }

        private static boolean isComposeView(View view) {
            return view.getClass().getName().contains("Compose");
        }

        private static boolean hasMeaningfulContent(View view, boolean requireRenderedSize) {
            if (view == null || !view.isShown()) return false;
            if (view instanceof TextView) {
                CharSequence text = ((TextView) view).getText();
                if (text == null || text.toString().trim().length() == 0) return false;
                return !requireRenderedSize || (view.getWidth() > 0 && view.getHeight() > 0);
            }
            if (view instanceof ImageView) {
                if (((ImageView) view).getDrawable() == null) return false;
                return !requireRenderedSize || (view.getWidth() > 0 && view.getHeight() > 0);
            }
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                if (isComposeView(view)) {
                    return view.getWidth() > 0 && view.getHeight() > 0;
                }
                for (int i = 0; i < group.getChildCount(); i++) {
                    if (hasMeaningfulContent(group.getChildAt(i), requireRenderedSize)) return true;
                }
                return false;
            }
            CharSequence desc = view.getContentDescription();
            if (desc == null || desc.toString().trim().length() == 0) return false;
            return !requireRenderedSize || (view.getWidth() > 0 && view.getHeight() > 0);
        }
    }
}
