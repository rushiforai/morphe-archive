/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.navigation;

import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.view.ViewTreeObserver;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.ui.ZaloUi;

import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

/** Styles the host conversation popover without replacing its children or action listeners. */
public final class ConversationGlass {
    private static final String TAG = "ConversationGlass";
    private static final WeakHashMap<View, WeakReference<Surface>> SURFACES = new WeakHashMap<>();

    private ConversationGlass() { }

    public static void attach(View popup) {
        if (popup == null) return;
        try {
            Object main = popup.getClass().getMethod("getMainPopupView").invoke(popup);
            if (!(main instanceof View content)) return;
            View options = ChatScreenGlass.find(content, "rv_popover_options");
            if (options == null || options == content) return;

            WeakReference<Surface> existing = SURFACES.get(content);
            if (existing != null && existing.get() != null) return;
            Surface surface = new Surface(content, options);
            SURFACES.put(content, new WeakReference<>(surface));
            content.addOnAttachStateChangeListener(surface);
            if (content.isAttachedToWindow()) surface.onViewAttachedToWindow(content);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            ZaxorLog.swallowedOnce(Patch.CONVERSATION_GLASS_MENU, TAG, "conversation glass attach skipped", failure);
        }
    }

    private static final class Surface implements View.OnAttachStateChangeListener, ViewTreeObserver.OnPreDrawListener {
        private final View content;
        private final MenuStyle style;
        private ViewTreeObserver observer;

        Surface(View content, View options) {
            this.content = content;
            style = new MenuStyle(content, options);
        }

        @Override public void onViewAttachedToWindow(View view) {
            if (observer != null && observer.isAlive()) observer.removeOnPreDrawListener(this);
            observer = view.getViewTreeObserver();
            observer.addOnPreDrawListener(this);
        }

        @Override public void onViewDetachedFromWindow(View view) {
            if (observer != null && observer.isAlive()) observer.removeOnPreDrawListener(this);
            observer = null;
            style.restore();
        }

        @Override public boolean onPreDraw() {
            try {
                if (!content.isShown() || !LiquidGlassNav.isEnabled(content.getContext())) {
                    style.restore();
                } else {
                    style.apply(ZaloUi.isDarkMode(content.getContext(), content),
                        LiquidGlassNav.isAndroid18M3Style(content.getContext()));
                }
            } catch (RuntimeException | LinkageError failure) {
                if (observer != null && observer.isAlive()) observer.removeOnPreDrawListener(this);
                observer = null;
                style.restore();
                ZaxorLog.swallowedOnce(Patch.CONVERSATION_GLASS_MENU, TAG, "popover styling reverted", failure);
            }
            return true;
        }
    }

    static final class MenuStyle {
        private final View content;
        private final View options;
        private final SearchScreenGlass.SearchBackgrounds backgrounds = new SearchScreenGlass.SearchBackgrounds();
        private Drawable hostBackground;
        private GradientDrawable applied;
        private ViewOutlineProvider hostOutline;
        private boolean changedOutline;
        private boolean changedClip;
        private boolean dark, material;

        MenuStyle(View content, View options) {
            this.content = content;
            this.options = options;
        }

        void apply(boolean dark, boolean material) {
            Drawable current = content.getBackground();
            if (applied == null || current != applied || dark != this.dark || material != this.material) {
                if (applied == null || current != applied) hostBackground = current;
                float density = content.getResources().getDisplayMetrics().density;
                GradientDrawable card = new GradientDrawable();
                card.setCornerRadius((material ? 24f : 22f) * density);
                card.setColor(material ? (dark ? 0xFF1D2330 : 0xFFF2F6FC) : (dark ? 0xF51C2230 : 0xFAFFFFFF));
                card.setStroke(Math.max(1, Math.round(density)),
                    material ? (dark ? 0xFF333F52 : 0xFFCDD9EB) : (dark ? 0x3DFFFFFF : 0x240F172A));
                applied = card;
                this.dark = dark;
                this.material = material;
                SearchScreenGlass.setBackgroundPreservingPadding(content, card);
            }
            if (content.getOutlineProvider() != ViewOutlineProvider.BACKGROUND) {
                hostOutline = content.getOutlineProvider();
                content.setOutlineProvider(ViewOutlineProvider.BACKGROUND);
                changedOutline = true;
            }
            if (!content.getClipToOutline()) {
                content.setClipToOutline(true);
                changedClip = true;
            }
            backgrounds.clear(options);
        }

        void restore() {
            boolean ownedBackground = applied != null && content.getBackground() == applied;
            if (ownedBackground) SearchScreenGlass.setBackgroundPreservingPadding(content, hostBackground);
            if (changedOutline && content.getOutlineProvider() == ViewOutlineProvider.BACKGROUND)
                content.setOutlineProvider(hostOutline);
            if (changedClip && content.getClipToOutline()) content.setClipToOutline(false);
            backgrounds.restore();
            applied = null;
            hostBackground = null;
            hostOutline = null;
            changedOutline = false;
            changedClip = false;
        }
    }
}
