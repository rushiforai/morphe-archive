package app.voidhack.extension.applemusic.tablet;

import android.content.Context;
import android.graphics.Rect;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.PopupWindow;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Coordinates the 5-button controls row across Now Playing Song, Lyrics, and Up Next screens,
 * and positions the pronunciation/translation popup menu above bottom-anchored buttons.
 */
public final class PlayerActionRow {
    public interface TranslationsHost {
        void voidhackOpenTranslationsMenu(View anchor);
    }

    private static final Set<ImageView> BOUND_BUTTONS =
            Collections.newSetFromMap(new WeakHashMap<>());

    private static volatile WeakReference<TranslationsHost> activeHost = new WeakReference<>(null);
    private static volatile WeakReference<View> pendingMenuAnchor = new WeakReference<>(null);
    private static volatile boolean pronAvailable;
    private static volatile boolean transAvailable;
    private static volatile boolean pronSelected;
    private static volatile boolean transSelected;
    private static volatile Boolean liveSelectedOverride;

    private static volatile boolean singLookupDone;
    private static volatile Method singAttachMethod;

    private PlayerActionRow() {}

    /** Binds the extra action buttons on Song and Up Next pages when the 5-button layout is active. */
    public static void bindPage(View root) {
        if (root == null) return;
        View view = namedView(root, "voidhack_translations_button");
        if (!(view instanceof ImageView button)) return;

        BOUND_BUTTONS.add(button);
        button.setOnClickListener(PlayerActionRow::openTranslationsMenu);
        applyState(button);
        attachSingControls(root);
    }

    /** Called after PlayerLyricsViewFragment updates translation/pronunciation availability for a track. */
    public static void onTranslationsUpdated(
            TranslationsHost host,
            View pageRoot,
            boolean isPreview,
            boolean pronAvail,
            boolean transAvail,
            boolean pronSel,
            boolean transSel) {
        if (host != null) {
            activeHost = new WeakReference<>(host);
        }
        pronAvailable = pronAvail;
        transAvailable = transAvail;
        pronSelected = pronSel;
        transSelected = transSel;
        liveSelectedOverride = null;

        if (isPreview) {
            LandscapeLyricsPreview.hideChrome(pageRoot);
        } else if (pageRoot != null && SplitControls.isInstalled(pageRoot)) {
            View nativeBtn = namedView(pageRoot, "translations_button");
            if (nativeBtn != null) {
                boolean available = isAvailable();
                nativeBtn.setVisibility(available || hasSing() ? View.VISIBLE : View.INVISIBLE);
                nativeBtn.setEnabled(available);
                nativeBtn.setSelected(available && isSelected());
            }
        }
        syncAllBoundButtons();
    }

    /** Called when PlayerLyricsViewModel's combined selection LiveData emits a new value. */
    public static void onSelectionLiveDataChanged(View pageRoot, Boolean selected) {
        boolean sel = Boolean.TRUE.equals(selected);
        liveSelectedOverride = sel;
        if (pageRoot != null && SplitControls.isInstalled(pageRoot)) {
            View nativeBtn = namedView(pageRoot, "translations_button");
            if (nativeBtn != null && !nativeBtn.isEnabled()) {
                nativeBtn.setSelected(false);
            }
        }
        syncAllBoundButtons();
    }

    /** Called immediately when the user toggles pronunciation in the translations popup menu. */
    public static void onPronunciationWasSelected(boolean wasSelected) {
        pronSelected = !wasSelected;
        liveSelectedOverride = null;
        syncAllBoundButtons();
    }

    /** Called immediately when the user toggles translation in the translations popup menu. */
    public static void onTranslationWasSelected(boolean wasSelected) {
        transSelected = !wasSelected;
        liveSelectedOverride = null;
        syncAllBoundButtons();
    }

    /** Records the actual clicked button before Z.onClick builds and displays the popup menu. */
    public static void setPendingMenuAnchor(View anchor) {
        pendingMenuAnchor = new WeakReference<>(anchor);
    }

    /**
     * Shows the native pronunciation/translation PopupWindow. Opens above the anchor when there is
     * insufficient space below (such as the bottom controls row in landscape/tablet layouts), while
     * preserving stock drop-down placement in portrait.
     */
    public static void showTranslationsMenu(PopupWindow popup, View fallbackAnchor, int xoff, int yoff) {
        if (popup == null) return;
        View pending = pendingMenuAnchor.get();
        View anchor = (pending != null && pending.isAttachedToWindow()) ? pending : fallbackAnchor;
        if (anchor == null || !anchor.isAttachedToWindow()) return;

        int[] location = new int[2];
        anchor.getLocationOnScreen(location);
        Rect visible = new Rect();
        anchor.getWindowVisibleDisplayFrame(visible);
        int spaceBelow = visible.bottom - location[1] - anchor.getHeight();
        if (spaceBelow >= dp(anchor, 160f)) {
            popup.showAsDropDown(anchor, xoff, yoff);
            return;
        }

        // Anchor the menu's bottom edge so deferred text binding can change its wrap-content
        // height without moving it away from the button or revealing a provisional position.
        View root = anchor.getRootView();
        int[] rootLocation = new int[2];
        root.getLocationOnScreen(rootLocation);
        boolean rtl = anchor.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        int x = rtl ? rootLocation[0] + root.getWidth() - location[0] - anchor.getWidth()
                : location[0] - rootLocation[0];
        int y = rootLocation[1] + root.getHeight() - location[1] + dp(anchor, 8f);
        popup.showAtLocation(anchor, Gravity.BOTTOM | (rtl ? Gravity.RIGHT : Gravity.LEFT), x, y);
    }

    private static void openTranslationsMenu(View anchor) {
        if (!isAvailable() || anchor == null || !anchor.isAttachedToWindow()) return;
        TranslationsHost host = activeHost.get();
        if (host == null) return;
        try {
            host.voidhackOpenTranslationsMenu(anchor);
        } catch (Throwable ignored) {
        }
    }

    private static boolean isAvailable() {
        return pronAvailable || transAvailable;
    }

    private static boolean isSelected() {
        if (!isAvailable()) return false;
        Boolean override = liveSelectedOverride;
        if (override != null) return override;
        return (pronAvailable && pronSelected) || (transAvailable && transSelected);
    }

    private static void syncAllBoundButtons() {
        for (ImageView button : BOUND_BUTTONS) {
            if (button != null) {
                applyState(button);
            }
        }
    }

    private static void applyState(ImageView button) {
        boolean available = isAvailable();
        button.setVisibility(available || hasSing() ? View.VISIBLE : View.INVISIBLE);
        button.setEnabled(available);
        button.setSelected(available && isSelected());
    }

    private static boolean hasSing() {
        ensureSingLookup();
        return singAttachMethod != null;
    }

    private static void ensureSingLookup() {
        if (!singLookupDone) {
            singLookupDone = true;
            try {
                Class<?> cls = Class.forName("app.voidhack.extension.applemusic.sing.SingControls");
                singAttachMethod = cls.getMethod("attach", View.class);
            } catch (Throwable ignored) {
                singAttachMethod = null;
            }
        }
    }

    private static void attachSingControls(View root) {
        ensureSingLookup();
        Method attach = singAttachMethod;
        if (attach != null) {
            try {
                attach.invoke(null, root);
            } catch (Throwable ignored) {
            }
        }
    }

    private static int dp(View view, float dp) {
        return Math.round(dp * view.getResources().getDisplayMetrics().density);
    }

    private static View namedView(View root, String name) {
        Context context = root.getContext();
        int id = root.getResources().getIdentifier(name, "id", context.getPackageName());
        return id == 0 ? null : root.findViewById(id);
    }
}
