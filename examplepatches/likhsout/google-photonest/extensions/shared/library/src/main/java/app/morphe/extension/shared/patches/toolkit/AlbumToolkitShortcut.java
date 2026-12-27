package app.morphe.extension.shared.patches.toolkit;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.ImageView;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.MorpheUiPrimitives;
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme;

/**
 * Optional Toolkit icon in the top bar of the Photos album screen. One tap opens the Toolkit on the Albums
 * source with that album ticked. OFF by default: while off, the album screen is left untouched
 * and this class does nothing beyond reading one preference.
 */
public final class AlbumToolkitShortcut {

    private static final String PREFS = "morphe_settings", KEY_ENABLED = "morphe_album_toolkit_shortcut";
    private static final String BUTTON_TAG = "morphe_album_toolkit_button";
    /** Extras the album screen is opened with (Google Photos 8.x). */
    private static final String[] KEY_EXTRAS = {"envelope_media_key", "album_media_key"};
    private static final String COLLECTION_EXTRA = "com.google.android.apps.photos.core.media_collection";
    private static final int MAX_TEXTS = 200, MAX_DEPTH = 3;
    private static final int MENU_ITEM_ID = 0x6d74626b;
    private static final long FALLBACK_AFTER_MS = 2500;
    /** Photos' top bar (its class name is kept), plus the usual names in case that changes. */
    private static final String[] TOP_BAR_CLASSES = {"android.support.v7.widget.Toolbar",
            "androidx.appcompat.widget.Toolbar", "android.widget.Toolbar"};
    /** Views that exist only while a single photo or video is open (Google Photos 8.x). */
    private static final String[] VIEWER_VIEW_IDS = {"photo_pager", "photo_pager_container", "media_pager_container_view"};
    private static final String[] STOCK_ICONS = {"gs_construction_vd_theme_24", "gs_build_vd_theme_24"};

    private AlbumToolkitShortcut() {}

    public static boolean isEnabled(Context context) {
        try {
            return context != null && context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_ENABLED, false);
        } catch (Throwable t) { return false; }
    }

    public static void setEnabled(Context context, boolean enabled) {
        if (context == null) return;
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_ENABLED, enabled).apply();
    }

    /** Injected at the start of the album screen's {@code onCreate}. */
    public static void onAlbumCreate(Activity activity) {
        try {
            if (activity == null || !ToolkitBindings.isPatchIncluded() || !isEnabled(activity)) return;
            // The screen has no content yet; start once this launch has been laid out.
            new Handler(Looper.getMainLooper()).post(() -> new Placer(activity).start());
        } catch (Throwable ignored) {}
    }

    /**
     * Keeps one Toolkit icon in the album screen's own top bar, beside Photos' icons. Photos
     * rebuilds that bar's menu whenever the album changes, so the icon is put back when it is
     * missing. Only if the screen has no such bar does a small round button appear instead.
     */
    private static final class Placer implements ViewTreeObserver.OnGlobalLayoutListener, Runnable {
        private final Activity activity;
        private final Handler handler = new Handler(Looper.getMainLooper());
        private final long startedAt = SystemClock.uptimeMillis();
        private View content;
        private boolean queued, barSeen;
        private int[] viewerIds;

        Placer(Activity activity) { this.activity = activity; }

        void start() {
            try {
                content = activity.findViewById(android.R.id.content);
                if (content == null) return;
                content.getViewTreeObserver().addOnGlobalLayoutListener(this);
                handler.postDelayed(this, FALLBACK_AFTER_MS + 100);
                queue();
            } catch (Throwable ignored) {}
        }

        @Override public void onGlobalLayout() { queue(); }

        /** Layout passes come in bursts; look at most once per burst, and never inside a pass. */
        private void queue() {
            if (queued) return;
            queued = true;
            handler.postDelayed(this, 120);
        }

        @Override public void run() {
            queued = false;
            try {
                if (activity.isDestroyed()) {
                    content.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                    return;
                }
                if (activity.isFinishing() || !isEnabled(activity)) return;
                View fallback = content.findViewWithTag(BUTTON_TAG);
                if (viewerIsOpen(content)) {
                    // A single photo or video is on screen: the shortcut is about the album, so it
                    // leaves both the viewer's bar and the full-screen picture alone.
                    removeFromTopBars(content);
                    remove(fallback);
                } else if (addToTopBar(content)) {
                    barSeen = true;
                    remove(fallback);
                } else if (!barSeen && fallback == null && content instanceof FrameLayout && content.getHeight() > 0
                        && SystemClock.uptimeMillis() - startedAt >= FALLBACK_AFTER_MS) {
                    // Only for a screen that never had a top bar; a bar that is merely hidden
                    // (scrolled away) must not bring the round button out.
                    addFallbackButton((FrameLayout) content);
                }
            } catch (Throwable ignored) {}
        }

        /** True while Photos' single photo / video viewer is showing on top of the album. */
        private boolean viewerIsOpen(View root) {
            if (viewerIds == null) {
                viewerIds = new int[VIEWER_VIEW_IDS.length];
                for (int i = 0; i < viewerIds.length; i++) {
                    viewerIds[i] = activity.getResources().getIdentifier(VIEWER_VIEW_IDS[i], "id", activity.getPackageName());
                }
            }
            for (int id : viewerIds) {
                View view = id != 0 ? root.findViewById(id) : null;
                if (view == null || !view.isShown() || view.getWidth() == 0 || view.getHeight() == 0) continue;
                // An empty holder that is always in the layout does not count as an open viewer.
                if (!(view instanceof ViewGroup) || ((ViewGroup) view).getChildCount() > 0) return true;
            }
            return false;
        }

        private void removeFromTopBars(View root) {
            List<View> bars = new ArrayList<>();
            findTopBars(root, bars);
            for (View bar : bars) {
                Menu menu = menuOf(bar);
                if (menu != null && menu.findItem(MENU_ITEM_ID) != null) menu.removeItem(MENU_ITEM_ID);
            }
        }

        private void remove(View fallback) {
            if (fallback != null && fallback.getParent() instanceof ViewGroup) ((ViewGroup) fallback.getParent()).removeView(fallback);
        }

        /** True when a visible top bar now holds the Toolkit icon. */
        private boolean addToTopBar(View root) {
            List<View> bars = new ArrayList<>();
            findTopBars(root, bars);
            for (View bar : bars) {
                Menu menu = menuOf(bar);
                if (menu == null) continue;
                if (menu.findItem(MENU_ITEM_ID) != null) return true;
                MenuItem item = menu.add(Menu.NONE, MENU_ITEM_ID, 0, "Toolkit");
                item.setIcon(expressiveButton(activity, 32, 20));
                item.setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
                item.setOnMenuItemClickListener(clicked -> { open(activity); return true; });
                return true;
            }
            return false;
        }

        private void addFallbackButton(FrameLayout frame) {
            float d = activity.getResources().getDisplayMetrics().density;
            int size = MorpheUiPrimitives.dp(d, 56);
            ImageView button = new ImageView(activity);
            button.setTag(BUTTON_TAG);
            button.setContentDescription("Open this album in the Toolkit");
            button.setImageDrawable(expressiveButton(activity, 56, 24));
            button.setElevation(3 * d);
            button.setOnClickListener(v -> open(activity));
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(size, size, Gravity.BOTTOM | Gravity.END);
            lp.setMarginEnd(MorpheUiPrimitives.dp(d, 16));
            lp.bottomMargin = MorpheUiPrimitives.dp(d, 24) + navigationBarOverlap(activity, frame);
            frame.addView(button, lp);
        }
    }

    private static void findTopBars(View view, List<View> out) {
        if (view == null || view.getVisibility() != View.VISIBLE) return;
        if (isTopBar(view.getClass())) {
            if (view.getWidth() > 0 && view.getHeight() > 0) out.add(view);
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) findTopBars(group.getChildAt(i), out);
        }
    }

    private static boolean isTopBar(Class<?> type) {
        for (Class<?> c = type; c != null && c != ViewGroup.class && c != Object.class; c = c.getSuperclass()) {
            for (String name : TOP_BAR_CLASSES) if (name.equals(c.getName())) return true;
        }
        return false;
    }

    /** The bar's menu. Its getter is renamed in Photos, so it is found by what it returns. */
    private static Menu menuOf(View bar) {
        try {
            if (bar instanceof android.widget.Toolbar) return ((android.widget.Toolbar) bar).getMenu();
            for (Class<?> c = bar.getClass(); c != null && c != ViewGroup.class; c = c.getSuperclass()) {
                for (Method method : c.getDeclaredMethods()) {
                    if (method.getReturnType() == Menu.class && method.getParameterTypes().length == 0
                            && Modifier.isPublic(method.getModifiers()) && !Modifier.isStatic(method.getModifiers())) {
                        return (Menu) method.invoke(bar);
                    }
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    /**
     * A Material 3 Expressive filled icon button: the theme's primary colour as a solid round
     * container that turns into a rounded square while pressed, with the icon in the on-primary
     * colour. Album covers can be any colour, so it carries its own contrast instead of the
     * bar's tint.
     */
    private static Drawable expressiveButton(Activity activity, int containerDp, int iconDp) {
        float d = activity.getResources().getDisplayMetrics().density;
        Theme theme = Theme.get(activity);
        int size = (int) (containerDp * d), icon = (int) (iconDp * d);
        StateListDrawable button = new StateListDrawable();
        button.setExitFadeDuration(180);
        button.setEnterFadeDuration(90);
        button.addState(new int[] {android.R.attr.state_pressed}, face(activity, theme, size, icon, size * 0.28f));
        button.addState(new int[0], face(activity, theme, size, icon, size / 2f));
        return button;
    }

    private static Drawable face(Activity activity, Theme theme, int size, int icon, float cornerRadius) {
        GradientDrawable container = new GradientDrawable();
        container.setShape(GradientDrawable.RECTANGLE);
        container.setCornerRadius(cornerRadius);
        container.setColor(theme.primary);
        container.setSize(size, size);
        LayerDrawable face = new LayerDrawable(new Drawable[] {container, glyph(activity, icon, theme.onPrimary)});
        int inset = (size - icon) / 2;
        face.setLayerInset(1, inset, inset, inset, inset);
        return face;
    }

    /** Photos' own tools icon in the given colour; else our gear. */
    private static Drawable glyph(Context context, int size, int color) {
        try {
            for (String name : STOCK_ICONS) {
                int id = context.getResources().getIdentifier(name, "drawable", context.getPackageName());
                Drawable stock = id != 0 ? context.getDrawable(id) : null;
                if (stock != null) {
                    stock = stock.mutate();
                    stock.setTint(color);
                    return stock;
                }
            }
        } catch (Throwable ignored) {}
        return new MorpheUiPrimitives.MaterialVectorDrawable(MorpheUiPrimitives.MaterialVectorDrawable.TYPE_TOOLKIT, color) {
            @Override public int getIntrinsicWidth() { return size; }
            @Override public int getIntrinsicHeight() { return size; }
        };
    }

    /** How much of the bottom of {@code content} sits under the navigation bar, in pixels. */
    private static int navigationBarOverlap(Activity activity, View content) {
        try {
            WindowInsets insets = content.getRootWindowInsets();
            View decor = activity.getWindow().getDecorView();
            if (insets == null || decor.getHeight() == 0) return 0;
            int[] at = new int[2];
            content.getLocationInWindow(at);
            int gapBelowContent = decor.getHeight() - (at[1] + content.getHeight());
            return Math.max(0, insets.getSystemWindowInsetBottom() - gapBelowContent);
        } catch (Throwable t) { return 0; }
    }

    private static void open(Activity activity) {
        if (activity.isFinishing() || activity.isDestroyed() || !isEnabled(activity)) return;
        List<String> texts = albumTexts(activity);
        Context app = activity.getApplicationContext();
        Utils.runOnBackgroundThread(() -> {
            String found = null;
            try {
                StorageScanner.AccountInfo account = StorageScanner.getActiveAccount(app);
                List<String> keys = new ArrayList<>();
                for (StorageScanner.AlbumInfo album : StorageScanner.getAvailableAlbums(account)) keys.add(album.mediaKey);
                found = AlbumSearch.pickKey(keys, texts);
            } catch (Throwable ignored) {}
            String key = found;
            Utils.runOnMainThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                if (key == null) MorpheUiPrimitives.toast(activity, "Could not tell which album this is. Pick it under Select Albums.", true);
                NativeToolkitDialog.showForAlbum(activity, key);
            });
        });
    }

    /** Every string the album screen was opened with: the key extras first, then whatever its collection object holds. */
    private static List<String> albumTexts(Activity activity) {
        List<String> out = new ArrayList<>();
        try {
            Intent intent = activity.getIntent();
            if (intent == null) return out;
            intent.setExtrasClassLoader(activity.getClassLoader());
            Bundle extras = intent.getExtras();
            if (extras == null) return out;
            for (String name : KEY_EXTRAS) {
                String value = extras.getString(name);
                if (value != null && !value.isEmpty()) out.add(value);
            }
            Object collection = extras.get(COLLECTION_EXTRA);
            if (collection != null) {
                out.add(String.valueOf(collection));
                collectStrings(collection, 0, out, new IdentityHashMap<>());
            }
        } catch (Throwable ignored) {}
        return out;
    }

    private static void collectStrings(Object value, int depth, List<String> out, Map<Object, Boolean> seen) {
        if (value == null || depth > MAX_DEPTH || out.size() >= MAX_TEXTS || seen.put(value, Boolean.TRUE) != null) return;
        for (Class<?> c = value.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            String owner = c.getName();
            if (owner.startsWith("java.") || owner.startsWith("android.") || owner.startsWith("kotlin.")) return;
            for (Field field : c.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.getType().isPrimitive()) continue;
                try {
                    field.setAccessible(true);
                    Object inner = field.get(value);
                    if (inner instanceof String) {
                        if (!((String) inner).isEmpty() && out.size() < MAX_TEXTS) out.add((String) inner);
                    } else {
                        collectStrings(inner, depth + 1, out, seen);
                    }
                } catch (Throwable ignored) {}
            }
        }
    }
}
