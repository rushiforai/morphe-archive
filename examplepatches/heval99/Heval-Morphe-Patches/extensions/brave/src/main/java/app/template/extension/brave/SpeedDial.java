package app.template.extension.brave;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.preference.PreferenceManager;
import android.text.TextUtils;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.Menu;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

/**
 * "Bookmark speed dial": a compact grid of the Mobile bookmarks folder on the new tab page, right
 * below the Most Visited tiles. The patch calls {@link #wrapTiles} from
 * BraveNewTabPageLayout.onFinishInflate once the tiles stub is inflated; the grid loads (and
 * reloads) itself whenever it is attached to the window again, becomes visible or the
 * configuration changes. Brave members with R8 names are reached through {@link SpeedDialHost}.
 */
public final class SpeedDial {
    private static final String TAG = "HevalSpeedDial";
    private static final Object VIEW_TAG = "heval_bookmark_speed_dial";

    private static final String INTENT_DISPATCHER = "com.google.android.apps.chrome.IntentDispatcher";
    private static final String BOOKMARK_ACTIVITY = "org.chromium.chrome.browser.app.bookmarks.BookmarkActivity";
    private static final String EXTRA_PARENT_COMPONENT = "org.chromium.chrome.browser.parent_component";
    private static final String EXTRA_CREATE_NEW_TAB = "create_new_tab"; // android.provider.Browser
    private static final String EXTRA_APPLICATION_ID = "com.android.browser.application_id"; // android.provider.Browser
    private static final String LARGE_ICON_CALLBACK =
            "org.chromium.components.favicon.LargeIconBridge$LargeIconCallback";
    private static final int TRANSITION_AUTO_BOOKMARK = 2;

    static final String HINT_EMPTY_ROOT = "Add bookmarks to Mobile bookmarks to see them here";
    static final String HINT_EMPTY_FOLDER = "This folder is empty";
    static final String BOOKMARKS_BAR = "Bookmarks bar";
    static final String OTHER_BOOKMARKS = "Other bookmarks";

    private static final int MENU_NEW_TAB = 1;
    private static final int MENU_DELETE = 2;
    private static final int MENU_MANAGER = 3;

    // One favicon bridge for the profile in use (its constructor allocates a native object).
    private static Object iconProfile;
    private static Object iconBridge;

    private SpeedDial() { }

    /**
     * Called by the patched BraveNewTabPageLayout.onFinishInflate with the layout and the view the Most
     * Visited stub just inflated (the HorizontalScrollView mv_tiles_container), BEFORE the layout stores
     * it in its field; the patch stores the returned view instead. Brave's NTP adapter later takes that
     * field's view out of the (hidden) ntp_main_layout and shows it as a RecyclerView item (runtime,
     * 2026-11-30), so the grid must travel inside it: a vertical wrapper holds the tiles row and the grid.
     * Brave only uses the field as a ViewGroup (findViewById of mv_tiles_layout, layout listener, adapter
     * item view), which the wrapper satisfies. Never throws; on any failure the original view is returned
     * where it was.
     */
    public static View wrapTiles(ViewGroup newTabPage, View tiles) {
        ViewGroup parent = null;
        int index = -1;
        ViewGroup.LayoutParams original = null;
        try {
            if (newTabPage == null || tiles == null) {
                Log.w(TAG, "not added: no new tab page or tiles view");
                return tiles;
            }
            Context context = tiles.getContext();
            original = tiles.getLayoutParams();
            if (tiles.getParent() instanceof ViewGroup) {
                parent = (ViewGroup) tiles.getParent();
                index = parent.indexOfChild(tiles);
            }
            Wrapper wrapper = new Wrapper(context);
            wrapper.setOrientation(LinearLayout.VERTICAL);
            Grid grid = new Grid(context, newTabPage, tiles);
            grid.setTag(VIEW_TAG);
            if (parent != null) parent.removeViewAt(index);
            // The tiles row sits in a holder of its own: "Show top sites" off hides the holder, not the row,
            // whose visibility Chromium sets from the tile list.
            FrameLayout topSites = new FrameLayout(context);
            topSites.addView(tiles, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            wrapper.addView(topSites, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(context, 4);
            lp.bottomMargin = dp(context, 4);
            wrapper.addView(grid, lp);
            ViewGroup.LayoutParams outer = original != null ? original : new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (parent != null) parent.addView(wrapper, index, outer);
            else wrapper.setLayoutParams(outer);
            // From here on Brave's background and padding calls on the item view reach the tiles row only.
            wrapper.tiles = tiles;
            wrapper.topSites = topSites;
            Log.i(TAG, "added under " + tiles.getClass().getName());
            return wrapper;
        } catch (Throwable t) {
            Log.w(TAG, "speed dial not added", t);
            try {
                if (tiles != null && tiles.getParent() instanceof ViewGroup && tiles.getParent() != parent) {
                    ((ViewGroup) tiles.getParent()).removeView(tiles);
                }
                if (tiles != null && parent != null && tiles.getParent() == null) {
                    parent.addView(tiles, Math.max(0, Math.min(index, parent.getChildCount())), original);
                }
            } catch (Throwable ignored) {
                // nothing more to restore
            }
            return tiles;
        }
    }

    /**
     * The NTP item view that holds the tiles row and the grid. Brave treats the item view as the tiles row:
     * its adapter binds a translucent black card onto it (setBackgroundResource, every bind, any theme or
     * wallpaper) and onFinishInflate clears its padding. Both go to the tiles row, as in stock Brave, so the
     * card no longer spans the grid and the row keeps stock height. Until {@link #tiles} is set (during
     * construction) the calls apply to the wrapper itself.
     *
     * The patch makes Brave's NTP read "Show top sites" as always on, so this item (and the grid in it) stays;
     * the wrapper applies the real setting to the tiles row's holder, and follows changes while it is attached
     * (the settings switch and Brave's "Hide top sites" both write the same default SharedPreferences key).
     */
    static final class Wrapper extends LinearLayout implements SharedPreferences.OnSharedPreferenceChangeListener {
        static final String SHOW_TOP_SITES = "show_top_sites";

        View tiles;
        View topSites;
        private SharedPreferences prefs;

        Wrapper(Context context) {
            super(context);
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            try {
                // The same file Brave reads (PreferenceManager default, cached per process), so its writes reach
                // this listener. SharedPreferences keeps listeners weakly; the attached view holds itself.
                prefs = PreferenceManager.getDefaultSharedPreferences(getContext());
                prefs.registerOnSharedPreferenceChangeListener(this);
            } catch (Throwable t) {
                Log.w(TAG, "show top sites: not followed", t);
            }
            applyTopSites();
        }

        @Override
        protected void onDetachedFromWindow() {
            try {
                if (prefs != null) prefs.unregisterOnSharedPreferenceChangeListener(this);
            } catch (Throwable ignored) {
                // nothing to undo
            }
            super.onDetachedFromWindow();
        }

        @Override
        public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
            // key is null when the file is cleared (API 30+).
            if (key == null || SHOW_TOP_SITES.equals(key)) applyTopSites();
        }

        private void applyTopSites() {
            if (topSites == null) return;
            try {
                boolean show = prefs == null || prefs.getBoolean(SHOW_TOP_SITES, true);
                topSites.setVisibility(show ? VISIBLE : GONE);
            } catch (Throwable t) {
                Log.w(TAG, "show top sites", t);
            }
        }

        @Override
        @SuppressWarnings("deprecation")
        public void setBackgroundDrawable(Drawable background) {
            // setBackground and setBackgroundColor end here.
            if (tiles != null) tiles.setBackground(background);
            else super.setBackgroundDrawable(background);
        }

        @Override
        public void setBackgroundResource(int resid) {
            // Forwarded whole, not through setBackgroundDrawable: View remembers the last resource id and skips a
            // repeat, and that memory belongs on the tiles row (which really holds the drawable), not here.
            if (tiles != null) tiles.setBackgroundResource(resid);
            else super.setBackgroundResource(resid);
        }

        @Override
        public void setPadding(int left, int top, int right, int bottom) {
            if (tiles != null) tiles.setPadding(left, top, right, bottom);
            else super.setPadding(left, top, right, bottom);
        }
    }

    static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    private static boolean isDark(Context context) {
        return (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }

    private static Activity activityOf(Context context) {
        for (Context c = context; c != null; ) {
            if (c instanceof Activity) return (Activity) c;
            if (!(c instanceof ContextWrapper)) return null;
            Context base = ((ContextWrapper) c).getBaseContext();
            if (base == c) return null;
            c = base;
        }
        return null;
    }

    private static Object iconBridgeFor(Object profile) {
        if (profile == null) return null;
        if (iconBridge == null || iconProfile != profile) {
            iconBridge = SpeedDialHost.newLargeIconBridge(profile);
            iconProfile = iconBridge == null ? null : profile;
        }
        return iconBridge;
    }

    /** One bookmark or folder of the opened folder. */
    private static final class Entry {
        Object id;
        String title;
        String spec;
        Object gurl;
        boolean folder;
        boolean permanent; // Bookmarks bar / Other bookmarks: never offered for deletion
    }

    /** Receives LargeIconBridge results. */
    private interface IconResult {
        void onIcon(Bitmap icon, int fallbackColor, boolean isFallbackColorDefault);
    }

    /** A LargeIconCallback (kept Chromium interface) implemented with a dynamic proxy, or null. */
    private static Object iconCallback(ClassLoader loader, final IconResult result) {
        try {
            Class<?> callback = Class.forName(LARGE_ICON_CALLBACK, false, loader);
            InvocationHandler handler = (proxy, method, args) -> {
                String name = method.getName();
                if (method.getDeclaringClass() == Object.class) {
                    if ("equals".equals(name)) return args != null && args.length == 1 && proxy == args[0];
                    if ("hashCode".equals(name)) return System.identityHashCode(proxy);
                    if ("toString".equals(name)) return "SpeedDialIconCallback";
                    return null;
                }
                if ("onLargeIconAvailable".equals(name) && args != null && args.length >= 3) {
                    try {
                        Bitmap icon = args[0] instanceof Bitmap ? (Bitmap) args[0] : null;
                        int color = args[1] instanceof Integer ? (Integer) args[1] : 0;
                        boolean isDefault = !(args[2] instanceof Boolean) || (Boolean) args[2];
                        result.onIcon(icon, color, isDefault);
                    } catch (Throwable t) {
                        Log.w(TAG, "icon result", t);
                    }
                }
                return null;
            };
            return Proxy.newProxyInstance(callback.getClassLoader(), new Class<?>[] { callback }, handler);
        } catch (Throwable t) {
            return null;
        }
    }

    /** The speed dial itself: an optional back row, then rows of tiles or a hint. */
    static final class Grid extends LinearLayout {
        private final ViewGroup newTabPage;
        private final View tiles;
        private final SpeedDialLogic.FolderPath path = new SpeedDialLogic.FolderPath();
        private final Runnable refreshTask = this::refresh;
        private boolean attached;
        private int generation;
        private int profileRetries;

        Grid(Context context, ViewGroup newTabPage, View tiles) {
            super(context);
            this.newTabPage = newTabPage;
            this.tiles = tiles;
            setOrientation(VERTICAL);
            setVisibility(GONE);
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            attached = true;
            profileRetries = 0;
            scheduleRefresh();
        }

        @Override
        protected void onDetachedFromWindow() {
            attached = false;
            generation++;
            removeCallbacks(refreshTask);
            super.onDetachedFromWindow();
        }

        @Override
        protected void onWindowVisibilityChanged(int visibility) {
            super.onWindowVisibilityChanged(visibility);
            if (visibility == VISIBLE && attached) scheduleRefresh();
        }

        @Override
        protected void onConfigurationChanged(Configuration newConfig) {
            super.onConfigurationChanged(newConfig);
            if (attached) scheduleRefresh();
        }

        private void scheduleRefresh() {
            removeCallbacks(refreshTask);
            post(refreshTask);
        }

        private void refresh() {
            try {
                if (!attached) return;
                final int gen = ++generation;
                final Object profile = SpeedDialHost.profile(newTabPage);
                if (profile == null) {
                    // The layout gets its Profile while it is being attached; try again shortly.
                    if (profileRetries++ < 5) postDelayed(refreshTask, 300);
                    else Log.w(TAG, "hidden: the new tab page has no Profile");
                    return;
                }
                final Object model = SpeedDialHost.bookmarkModel(profile);
                if (model == null) {
                    Log.w(TAG, "hidden: no bookmark model for the profile");
                    setVisibility(GONE);
                    return;
                }
                SpeedDialHost.runAfterLoaded(model, () -> {
                    try {
                        if (gen == generation && attached) render(model, profile);
                    } catch (Throwable t) {
                        Log.w(TAG, "render", t);
                    }
                });
            } catch (Throwable t) {
                Log.w(TAG, "refresh", t);
            }
        }

        private static boolean isFolder(Object item) {
            return item != null && SpeedDialHost.itemIsFolder(item);
        }

        private Object mobileRoot(Object model) {
            Object root = SpeedDialHost.mobileFolder(model);
            if (root != null && isFolder(SpeedDialHost.item(model, root))) return root;
            root = SpeedDialHost.accountMobileFolder(model);
            if (root != null && isFolder(SpeedDialHost.item(model, root))) return root;
            return null;
        }

        private static void addTopFolder(List<Entry> entries, Object model, Object id, String fallbackTitle) {
            if (id == null) return;
            Object item = SpeedDialHost.item(model, id);
            if (!isFolder(item)) return;
            List<?> inside = SpeedDialHost.children(model, id);
            if (inside == null || inside.isEmpty()) return;
            Entry e = new Entry();
            e.id = id;
            e.folder = true;
            e.permanent = true;
            String title = SpeedDialHost.itemTitle(item);
            e.title = TextUtils.isEmpty(title) || title.trim().isEmpty() ? fallbackTitle : title;
            entries.add(e);
        }

        private void render(Object model, Object profile) {
            Object root = mobileRoot(model);
            if (root == null) {
                Log.w(TAG, "no Mobile bookmarks folder");
                setVisibility(GONE);
                return;
            }
            path.setRoot(root);
            // A folder that was deleted or moved away meanwhile: go up until one still exists.
            while (!path.atRoot() && !isFolder(SpeedDialHost.item(model, path.current()))) path.up();
            Object folder = path.current();

            List<Entry> entries = new ArrayList<>();
            List<?> ids = SpeedDialHost.children(model, folder);
            if (ids != null) {
                for (Object id : ids) {
                    Object item = id == null ? null : SpeedDialHost.item(model, id);
                    if (item == null) continue;
                    Entry e = new Entry();
                    e.id = id;
                    e.folder = SpeedDialHost.itemIsFolder(item);
                    e.title = SpeedDialHost.itemTitle(item);
                    e.gurl = e.folder ? null : SpeedDialHost.itemUrl(item);
                    e.spec = e.gurl == null ? null : SpeedDialHost.gurlSpec(e.gurl);
                    if (!e.folder && TextUtils.isEmpty(e.spec)) continue;
                    entries.add(e);
                }
            }
            if (path.atRoot()) {
                // Desktop-synced bookmarks: the Bookmarks bar and Other bookmarks as folders, when not empty.
                Object bar = SpeedDialHost.desktopFolder(model);
                if (bar == null) bar = SpeedDialHost.accountDesktopFolder(model);
                addTopFolder(entries, model, bar, BOOKMARKS_BAR);
                addTopFolder(entries, model, SpeedDialHost.otherFolder(model), OTHER_BOOKMARKS);
            }

            removeAllViews();
            Context context = getContext();
            ColorStateList textColors = textColors(context);
            if (!path.atRoot()) addView(backRow(context, path.currentTitle(), textColors, model, profile));
            if (entries.isEmpty()) {
                addView(hintRow(context, path.atRoot() ? HINT_EMPTY_ROOT : HINT_EMPTY_FOLDER, textColors));
            } else {
                addTiles(context, entries, textColors, model, profile);
            }
            setVisibility(VISIBLE);
        }

        private void addTiles(Context context, List<Entry> entries, ColorStateList textColors,
                              Object model, Object profile) {
            int widthPx = getWidth();
            if (widthPx <= 0 && getParent() instanceof View) widthPx = ((View) getParent()).getWidth();
            float density = context.getResources().getDisplayMetrics().density;
            int widthDp = widthPx > 0 ? Math.round(widthPx / density)
                    : context.getResources().getConfiguration().screenWidthDp - 32;
            int columns = SpeedDialLogic.columns(widthDp);
            LinearLayout row = null;
            for (int i = 0; i < entries.size(); i++) {
                if (i % columns == 0) {
                    row = new LinearLayout(context);
                    row.setOrientation(HORIZONTAL);
                    addView(row, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
                }
                row.addView(tile(context, entries.get(i), textColors, model, profile),
                        new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
            }
            int rest = entries.size() % columns;
            if (rest != 0 && row != null) {
                for (int i = rest; i < columns; i++) row.addView(new View(context), new LayoutParams(0, 0, 1f));
            }
        }

        private View tile(Context context, Entry entry, ColorStateList textColors, Object model, Object profile) {
            LinearLayout tile = new LinearLayout(context);
            tile.setOrientation(VERTICAL);
            tile.setGravity(Gravity.CENTER_HORIZONTAL);
            tile.setPadding(dp(context, 2), dp(context, 6), dp(context, 2), dp(context, 6));
            Drawable ripple = selectableBackground(context);
            if (ripple != null) tile.setBackground(ripple);

            final ImageView icon = new ImageView(context);
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            tile.addView(icon, new LayoutParams(dp(context, 40), dp(context, 40)));

            TextView label = new TextView(context);
            label.setText(SpeedDialLogic.tileTitle(entry.title, entry.spec));
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            label.setSingleLine(true);
            label.setEllipsize(TextUtils.TruncateAt.END);
            label.setGravity(Gravity.CENTER_HORIZONTAL);
            if (textColors != null) label.setTextColor(textColors);
            shadowLikeTiles(label);
            LayoutParams labelLp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            labelLp.topMargin = dp(context, 4);
            tile.addView(label, labelLp);

            boolean dark = isDark(context);
            if (entry.folder) {
                icon.setImageDrawable(new SpeedDialDrawables.Folder(dark ? 0xFF3C4043 : 0xFFE8EAED,
                        dark ? 0xFFE8EAED : 0xFF5F6368));
                tile.setContentDescription(SpeedDialLogic.tileTitle(entry.title, entry.spec));
                tile.setOnClickListener(v -> {
                    try {
                        path.open(entry.id, entry.title);
                        render(model, profile);
                    } catch (Throwable t) {
                        Log.w(TAG, "open folder", t);
                    }
                });
            } else {
                final String host = SpeedDialLogic.hostOf(entry.spec);
                final String letter = SpeedDialLogic.letterFor(entry.title, entry.spec);
                icon.setImageDrawable(new SpeedDialDrawables.Letter(letter,
                        SpeedDialLogic.colorFor(host != null ? host : entry.title)));
                requestFavicon(context, icon, entry, letter, profile, dark);
                tile.setOnClickListener(v -> openHere(entry));
            }
            tile.setOnLongClickListener(v -> {
                showMenu(v, entry, model, profile);
                return true;
            });
            return tile;
        }

        private void requestFavicon(Context context, final ImageView icon, Entry entry, final String letter,
                                    Object profile, boolean dark) {
            Object bridge = iconBridgeFor(profile);
            if (bridge == null || entry.gurl == null) return;
            final Object token = new Object();
            icon.setTag(token);
            final int bg = dark ? 0xFF3C4043 : 0xFFF1F3F4;
            final int pad = dp(context, 8);
            Object callback = iconCallback(newTabPage.getClass().getClassLoader(), (bitmap, color, isDefault) -> {
                if (icon.getTag() != token) return;
                if (bitmap != null) {
                    GradientDrawable circle = new GradientDrawable();
                    circle.setShape(GradientDrawable.OVAL);
                    circle.setColor(bg);
                    icon.setBackground(circle);
                    icon.setPadding(pad, pad, pad, pad);
                    icon.setImageBitmap(bitmap);
                } else if (!isDefault) {
                    icon.setImageDrawable(new SpeedDialDrawables.Letter(letter, color | 0xFF000000));
                }
            });
            if (callback == null) return;
            SpeedDialHost.largeIcon(bridge, entry.gurl, dp(context, 16), dp(context, 32), callback);
        }

        private void openHere(Entry entry) {
            Object tab = SpeedDialHost.tab(newTabPage);
            if (!TabBridge.load(tab, entry.spec, TRANSITION_AUTO_BOOKMARK)) {
                Log.w(TAG, "could not load the bookmark in this tab; opening a new tab");
                openInNewTab(getContext(), entry.spec);
            }
        }

        private void showMenu(View anchor, final Entry entry, final Object model, final Object profile) {
            final Context context = getContext();
            PopupMenu menu = new PopupMenu(context, anchor);
            Menu items = menu.getMenu();
            if (!entry.folder) items.add(Menu.NONE, MENU_NEW_TAB, 0, "Open in new tab");
            if (!entry.permanent) items.add(Menu.NONE, MENU_DELETE, 1, "Delete");
            items.add(Menu.NONE, MENU_MANAGER, 2, "Edit in bookmark manager");
            menu.setOnMenuItemClickListener(item -> {
                try {
                    switch (item.getItemId()) {
                        case MENU_NEW_TAB:
                            openInNewTab(context, entry.spec);
                            return true;
                        case MENU_DELETE:
                            delete(context, entry, model, profile);
                            return true;
                        case MENU_MANAGER:
                            openManager(context, entry.folder ? entry.id : path.current());
                            return true;
                        default:
                            return false;
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "menu action", t);
                    return true;
                }
            });
            menu.show();
        }

        private void delete(Context context, final Entry entry, final Object model, final Object profile) {
            if (!entry.folder) {
                SpeedDialHost.delete(model, entry.id);
                render(model, profile);
                return;
            }
            List<?> inside = SpeedDialHost.children(model, entry.id);
            int count = inside == null ? 0 : inside.size();
            String name = SpeedDialLogic.tileTitle(entry.title, null);
            String message = count == 0 ? "Delete the folder \"" + name + "\"?"
                    : "Delete the folder \"" + name + "\" and the " + count + (count == 1 ? " item" : " items") + " in it?";
            new AlertDialog.Builder(context)
                    .setMessage(message)
                    .setPositiveButton("Delete", (d, w) -> {
                        try {
                            SpeedDialHost.delete(model, entry.id);
                            if (attached) render(model, profile);
                        } catch (Throwable t) {
                            Log.w(TAG, "delete folder", t);
                        }
                    })
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
        }

        private View backRow(Context context, String title, ColorStateList textColors, Object model, Object profile) {
            TextView back = new TextView(context);
            back.setText("‹  " + (TextUtils.isEmpty(title) ? "Back" : title));
            back.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            back.setTypeface(Typeface.DEFAULT_BOLD);
            back.setSingleLine(true);
            back.setEllipsize(TextUtils.TruncateAt.END);
            if (textColors != null) back.setTextColor(textColors);
            shadowLikeTiles(back);
            back.setPadding(dp(context, 12), dp(context, 6), dp(context, 14), dp(context, 6));
            GradientDrawable chip = new GradientDrawable();
            chip.setCornerRadius(dp(context, 16));
            chip.setColor(isDark(context) ? 0x33FFFFFF : 0x14000000);
            back.setBackground(chip);
            back.setContentDescription("Up one folder");
            back.setOnClickListener(v -> {
                try {
                    path.up();
                    render(model, profile);
                } catch (Throwable t) {
                    Log.w(TAG, "folder up", t);
                }
            });
            FrameLayout holder = new FrameLayout(context);
            holder.setPadding(dp(context, 4), dp(context, 2), dp(context, 4), dp(context, 4));
            holder.addView(back, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT));
            return holder;
        }

        private View hintRow(Context context, String text, ColorStateList textColors) {
            TextView hint = new TextView(context);
            hint.setText(text);
            hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            hint.setGravity(Gravity.CENTER);
            hint.setAlpha(0.7f);
            if (textColors != null) hint.setTextColor(textColors);
            shadowLikeTiles(hint);
            hint.setPadding(dp(context, 12), dp(context, 8), dp(context, 12), dp(context, 8));
            return hint;
        }

        /** The Most Visited tile title colours (they follow the theme and the wallpaper), else the theme's. */
        private ColorStateList textColors(Context context) {
            TextView sample = firstTextView(tiles);
            if (sample != null) return sample.getTextColors();
            TypedValue value = new TypedValue();
            if (context.getTheme().resolveAttribute(android.R.attr.textColorPrimary, value, true)) {
                try {
                    if (value.resourceId != 0) return context.getResources().getColorStateList(value.resourceId, context.getTheme());
                    return ColorStateList.valueOf(value.data);
                } catch (Throwable ignored) {
                    // fall through
                }
            }
            return ColorStateList.valueOf(isDark(context) ? 0xFFE8EAED : 0xFF202124);
        }

        /**
         * The Most Visited titles get a text shadow when a background image is shown (Brave's tile view);
         * the grid has no card behind it, so its text copies that shadow to stay readable on the wallpaper.
         */
        private void shadowLikeTiles(TextView target) {
            TextView sample = firstTextView(tiles);
            if (sample == null || sample.getShadowRadius() <= 0f) return;
            target.setShadowLayer(sample.getShadowRadius(), sample.getShadowDx(), sample.getShadowDy(),
                    sample.getShadowColor());
        }

        private static TextView firstTextView(View view) {
            if (view instanceof TextView) return (TextView) view;
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = 0; i < group.getChildCount(); i++) {
                    TextView found = firstTextView(group.getChildAt(i));
                    if (found != null) return found;
                }
            }
            return null;
        }

        private static Drawable selectableBackground(Context context) {
            TypedValue value = new TypedValue();
            if (!context.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, value, true)
                    || value.resourceId == 0) return null;
            try {
                return context.getDrawable(value.resourceId);
            } catch (Throwable t) {
                return null;
            }
        }
    }

    /** Opens the URL in a new Brave tab through Brave's own intent dispatcher. */
    static void openInNewTab(Context context, String spec) {
        if (context == null || TextUtils.isEmpty(spec)) return;
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(spec));
            intent.setClassName(context.getPackageName(), INTENT_DISPATCHER);
            intent.putExtra(EXTRA_CREATE_NEW_TAB, true);
            intent.putExtra(EXTRA_APPLICATION_ID, context.getPackageName());
            if (activityOf(context) == null) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Throwable t) {
            Log.w(TAG, "open in new tab", t);
        }
    }

    /** Opens Brave's bookmark manager at the folder (or just the manager if that fails). */
    static void openManager(Context context, Object folderId) {
        if (context == null) return;
        Activity activity = activityOf(context);
        Intent intent = new Intent();
        intent.setClassName(context.getPackageName(), BOOKMARK_ACTIVITY);
        if (activity != null) intent.putExtra(EXTRA_PARENT_COMPONENT, activity.getComponentName());
        else intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            if (folderId != null) intent.setData(Uri.parse(SpeedDialLogic.folderUrl(folderId.toString())));
            context.startActivity(intent);
        } catch (Throwable t) {
            try {
                intent.setData(null);
                context.startActivity(intent);
            } catch (Throwable t2) {
                Log.w(TAG, "open bookmark manager", t2);
            }
        }
    }
}
