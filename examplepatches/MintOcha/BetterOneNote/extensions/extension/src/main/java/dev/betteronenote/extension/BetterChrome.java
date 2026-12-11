package dev.betteronenote.extension;

import android.database.DataSetObserver;
import android.app.Activity;
import android.app.Dialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.InsetDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.PopupWindow;
import android.widget.ProgressBar;
import android.widget.TextView;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.WeakHashMap;

/**
 * Harmonizes OneNote's native chrome (status bar, AppBar, Toolbar, clean flat sidebars,
 * floating hamburger drawer sheet, non-blocking progress pill, Dialogs, and dropdown PopupWindows).
 */
@SuppressWarnings("unused")
public final class BetterChrome {
    public static final int DARK_HEADER = 0xFF141417;
    public static final int DARK_SIDEBAR = 0xFF141417;
    public static final int LIGHT_HEADER = 0xFFF2F2F7;
    public static final int LIGHT_SIDEBAR = 0xFFF2F2F7;

    private static final String[] SIDEBAR_IDS = {
        "nblist",
        "sectionlist",
        "pagelist",
        "recentPagelist",
        "searchhierarchy",
        "notesContainer"
    };

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final WeakHashMap<Activity, Boolean> appliedDarkTheme = new WeakHashMap<>();

    // Non-blocking floating Liquid Glass progress pill state (replaces blocking ONMProgressDialog!)
    private static LinearLayout progressPillView;
    private static TextView progressPillText;
    private static TextView progressCancelBtn;
    private static boolean progressRequireForce = false;
    private static boolean progressAllowUpdate = true;

    private BetterChrome() {}

    public static void onActivityDestroyed(Activity activity) {
        appliedDarkTheme.remove(activity);
        if (progressPillView != null && progressPillView.getContext() == activity) {
            removeProgressPillImmediate();
        }
    }

    /**
     * Applies studio chrome ONCE per activity / dark-mode transition (zero per-layout churn).
     */
    public static void applyChrome(Activity activity) {
        if (activity == null) return;
        boolean dark = TablePopups.isDark(activity);
        Boolean prev = appliedDarkTheme.get(activity);
        if (prev != null && prev == dark) return;
        appliedDarkTheme.put(activity, dark);

        int headerBg = dark ? DARK_HEADER : LIGHT_HEADER;
        int sidebarBg = dark ? DARK_SIDEBAR : LIGHT_SIDEBAR;

        // 1. Unify Window status bar & navigation bar with the studio header
        Window w = activity.getWindow();
        if (w != null) {
            w.setStatusBarColor(headerBg);
            w.setNavigationBarColor(headerBg);
        }

        // 2. Unify AppBarLayout & Toolbar into the exact same seamless surface
        View appbar = BetterRibbon.byName(activity, "appbar");
        if (appbar != null) {
            appbar.setBackgroundColor(headerBg);
            appbar.setElevation(0f);
        }
        View toolbar = BetterRibbon.byName(activity, "toolbar");
        if (toolbar != null) {
            toolbar.setBackgroundColor(headerBg);
            toolbar.setElevation(0f);
            polishToolbarTypography(toolbar);
        }

        // 3. Clean flat sidebar surface (no rounded card peeking out behind ListViews!)
        for (String idName : SIDEBAR_IDS) {
            View pane = BetterRibbon.byName(activity, idName);
            if (pane != null) {
                pane.setBackgroundColor(sidebarBg);
                polishSidebarLists(pane);
            }
        }

        // 4. Floating rounded Liquid Glass sheet for the slide-over hamburger navigation drawer
        styleNavigationDrawer(activity, dark);
    }

    private static void polishToolbarTypography(View toolbar) {
        if (!(toolbar instanceof ViewGroup)) return;
        ViewGroup vg = (ViewGroup) toolbar;
        for (int i = 0; i < vg.getChildCount(); i++) {
            View c = vg.getChildAt(i);
            if (c instanceof TextView) {
                ((TextView) c).setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            }
        }
    }

    private static void polishSidebarLists(View root) {
        if (root == null) return;
        if (root instanceof ListView) {
            ListView lv = (ListView) root;
            lv.setDivider(null);
            lv.setDividerHeight(TablePopups.dp(root.getContext(), 1));
        }
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                polishSidebarLists(vg.getChildAt(i));
            }
        }
    }

    private static void styleNavigationDrawer(Activity activity, boolean dark) {
        View dl = BetterRibbon.byName(activity, "navigation_drawer_layout");
        if (dl != null) {
            try {
                Method setScrim = dl.getClass().getMethod("setScrimColor", int.class);
                setScrim.invoke(dl, dark ? 0x40000000 : 0x26000000);
            } catch (Throwable ignored) {}
        }

        View drawer = BetterRibbon.byName(activity, "nav_view");
        if (drawer == null && dl instanceof ViewGroup && ((ViewGroup) dl).getChildCount() > 1) {
            drawer = ((ViewGroup) dl).getChildAt(1);
        }
        if (drawer == null) return;

        int inset = TablePopups.dp(activity, 10);
        LiquidGlassDrawable sheet = new LiquidGlassDrawable(activity, dark, LiquidGlassDrawable.Variant.POPUP, 22f);
        drawer.setBackground(new InsetDrawable(sheet, inset, inset, inset, inset));
        drawer.setElevation(TablePopups.dp(activity, 16));
        if (drawer.getPaddingLeft() < inset) {
            drawer.setPadding(inset + TablePopups.dp(activity, 6), inset + TablePopups.dp(activity, 6), inset + TablePopups.dp(activity, 6), inset + TablePopups.dp(activity, 6));
        }
        polishDrawerChildren(drawer);
    }

    private static void polishDrawerChildren(View v) {
        if (v == null) return;
        if (v instanceof ListView) {
            ((ListView) v).setDivider(null);
        }
        if (v instanceof TextView) {
            TextView tv = (TextView) v;
            CharSequence cs = tv.getText();
            if (cs != null) {
                String low = cs.toString().trim().toLowerCase(Locale.ROOT);
                if (low.contains("send feedback") || low.contains("feedback to microsoft") || low.equals("help & feedback")) {
                    View row = (v.getParent() instanceof View && ((View) v.getParent()).getHeight() < TablePopups.dp(v.getContext(), 90))
                        ? (View) v.getParent() : v;
                    row.setVisibility(View.GONE);
                    return;
                }
            }
            tv.setTypeface(Typeface.create("sans-serif-medium", tv.getTypeface() != null ? tv.getTypeface().getStyle() : Typeface.NORMAL));
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                polishDrawerChildren(vg.getChildAt(i));
            }
        }
    }

    // --- Non-blocking Floating Liquid Glass Progress Pill (replaces modal ONMProgressDialog) ---
    public static boolean showProgressPill(Object dialogManager, String message, boolean nonCancelable, boolean requireForce, boolean allowUpdate) {
        Activity activity = BetterWorkspace.getTopActivity();
        if (activity == null) return false;
        View content = activity.findViewById(android.R.id.content);
        if (!(content instanceof FrameLayout)) return false;

        final boolean allowCancel = readAndClearAllowCancellation(dialogManager) || !nonCancelable;
        final String text = (message != null && !message.trim().isEmpty()) ? message.trim() : "Loading…";
        progressRequireForce = requireForce;
        progressAllowUpdate = allowUpdate;

        Runnable r = () -> {
            FrameLayout root = (FrameLayout) content;
            boolean dark = TablePopups.isDark(activity);
            int fg = dark ? 0xFFF2F2F8 : 0xFF1A1A20;
            int accent = dark ? 0xFFB57BFF : 0xFF7719AA;

            if (progressPillView != null && progressPillView.getParent() == root) {
                if (progressPillText != null) progressPillText.setText(text);
                if (progressCancelBtn != null) progressCancelBtn.setVisibility(allowCancel ? View.VISIBLE : View.GONE);
                progressPillView.setVisibility(View.VISIBLE);
                progressPillView.setAlpha(1f);
                return;
            }
            removeProgressPillImmediate();

            LinearLayout pill = new LinearLayout(activity);
            pill.setOrientation(LinearLayout.HORIZONTAL);
            pill.setGravity(Gravity.CENTER_VERTICAL);
            int padH = TablePopups.dp(activity, 16);
            int padV = TablePopups.dp(activity, 10);
            pill.setPadding(padH, padV, padH, padV);
            pill.setBackground(new LiquidGlassDrawable(activity, dark, LiquidGlassDrawable.Variant.POPUP, 24f));
            pill.setElevation(TablePopups.dp(activity, 12));

            ProgressBar spinner = new ProgressBar(activity, null, android.R.attr.progressBarStyleSmall);
            spinner.setIndeterminate(true);
            spinner.setIndeterminateTintList(ColorStateList.valueOf(accent));
            int spSize = TablePopups.dp(activity, 18);
            LinearLayout.LayoutParams spLp = new LinearLayout.LayoutParams(spSize, spSize);
            spLp.setMarginEnd(TablePopups.dp(activity, 10));
            pill.addView(spinner, spLp);

            TextView tv = new TextView(activity);
            tv.setText(text);
            tv.setTextColor(fg);
            tv.setTextSize(13f);
            tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            tv.setSingleLine(true);
            pill.addView(tv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            TextView cancel = new TextView(activity);
            cancel.setText("×");
            cancel.setTextColor(dark ? 0xFFB0B0BE : 0xFF555562);
            cancel.setTextSize(18f);
            cancel.setGravity(Gravity.CENTER);
            cancel.setPadding(TablePopups.dp(activity, 10), 0, TablePopups.dp(activity, 2), 0);
            cancel.setVisibility(allowCancel ? View.VISIBLE : View.GONE);
            cancel.setOnClickListener(v -> {
                markCancellationRequested(dialogManager);
                removeProgressPillImmediate();
            });
            pill.addView(cancel, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            flp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
            flp.bottomMargin = TablePopups.dp(activity, 28);
            pill.setAlpha(0f);
            root.addView(pill, flp);
            pill.animate().alpha(1f).setDuration(150L).start();

            progressPillView = pill;
            progressPillText = tv;
            progressCancelBtn = cancel;
        };
        if (Looper.myLooper() == Looper.getMainLooper()) r.run(); else MAIN.post(r);
        return true;
    }

    public static boolean updateProgressPill(String message) {
        if (progressPillView == null) return false;
        if (!progressAllowUpdate || message == null || message.trim().isEmpty()) return true;
        final String text = message.trim();
        Runnable r = () -> {
            if (progressPillText != null) progressPillText.setText(text);
        };
        if (Looper.myLooper() == Looper.getMainLooper()) r.run(); else MAIN.post(r);
        return true;
    }

    public static boolean hideProgressPill(Object dialogManager, boolean force) {
        if (progressPillView == null) return false;
        if (progressRequireForce && !force) return true;
        clearCancellationRequested(dialogManager);
        Runnable r = BetterChrome::removeProgressPillImmediate;
        if (Looper.myLooper() == Looper.getMainLooper()) r.run(); else MAIN.post(r);
        return true;
    }

    private static void removeProgressPillImmediate() {
        LinearLayout pill = progressPillView;
        progressPillView = null;
        progressPillText = null;
        progressCancelBtn = null;
        progressRequireForce = false;
        if (pill != null && pill.getParent() instanceof ViewGroup) {
            ((ViewGroup) pill.getParent()).removeView(pill);
        }
    }

    private static boolean readAndClearAllowCancellation(Object dm) {
        if (dm == null) return false;
        try {
            Field f = dm.getClass().getDeclaredField("mAllowCancellation");
            f.setAccessible(true);
            boolean v = f.getBoolean(dm);
            f.setBoolean(dm, false);
            return v;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void markCancellationRequested(Object dm) {
        if (dm == null) return;
        try {
            Field f = dm.getClass().getDeclaredField("mIsCancellationRequested");
            f.setAccessible(true);
            f.setBoolean(dm, true);
        } catch (Throwable t) {
            android.util.Log.w("BetterOneNote", "markCancellationRequested failed", t);
        }
    }

    private static void clearCancellationRequested(Object dm) {
        if (dm == null) return;
        try {
            Field f = dm.getClass().getDeclaredField("mIsCancellationRequested");
            f.setAccessible(true);
            f.setBoolean(dm, false);
        } catch (Throwable t) {
            android.util.Log.w("BetterOneNote", "clearCancellationRequested failed", t);
        }
    }

    /**
     * Restyles OneNote's native dropdown PopupWindow content with our cohesive Liquid Glass popover card,
     * caps tall list popups (like Font) to a compact scrollable height, and adds live search for long font lists.
     */
    public static void styleNativePopup(Activity activity, PopupWindow popup) {
        if (activity == null || popup == null) return;
        try {
            View content = popup.getContentView();
            if (content == null) return;
            boolean dark = TablePopups.isDark(activity);
            int pad = TablePopups.dp(activity, 8);
            popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            popup.setElevation(TablePopups.dp(activity, 14));
            content.setBackground(new LiquidGlassDrawable(activity, dark, LiquidGlassDrawable.Variant.POPUP, 16f));
            content.setClipToOutline(true);
            content.setElevation(TablePopups.dp(activity, 14));
            if (content.getPaddingLeft() < pad) {
                content.setPadding(pad, pad, pad, pad);
            }
            stripOpaquePopupChildren(content, true);

            int searchableId = activity.getResources().getIdentifier(SEARCHABLE_LIST_ID, "id", activity.getPackageName());
            View searchable = searchableId != 0 ? content.findViewById(searchableId) : null;
            ListView lv = searchable instanceof ListView ? (ListView) searchable : findFirstListView(content);
            if (lv != null) {
                int screenH = activity.getResources().getDisplayMetrics().heightPixels;
                int maxH = Math.min(TablePopups.dp(activity, 340), Math.round(screenH * 0.48f));

                // Font list fills asynchronously, so identify it by id rather than by its current item count.
                // Shorter lists (Styles) keep native sizing, which already fits them.
                if (lv == searchable || content.findViewWithTag(FONT_SEARCH_TAG) != null) {
                    enhanceSearchableListPopup(activity, popup, content, lv, dark, maxH);
                }
            }
        } catch (Throwable t) {
            android.util.Log.w("BetterOneNote", "styleNativePopup failed", t);
        }
    }

    private static final String SEARCHABLE_LIST_ID = "fontFaceList";
    private static final String FONT_SEARCH_TAG = "better_font_search";

    private static ListView findFirstListView(View v) {
        if (v instanceof ListView) return (ListView) v;
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                ListView found = findFirstListView(vg.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private static void enhanceSearchableListPopup(
        Activity activity,
        PopupWindow popup,
        View content,
        ListView lv,
        boolean dark,
        int maxH
    ) {
        int targetW = TablePopups.dp(activity, 240);
        popup.setWidth(targetW);
        popup.setHeight(maxH);
        popup.setFocusable(true);
        popup.setInputMethodMode(PopupWindow.INPUT_METHOD_NEEDED);
        View existingSearch = content.findViewWithTag(FONT_SEARCH_TAG);
        if (existingSearch instanceof EditText) {
            ((EditText) existingSearch).setText("");
            return;
        }

        ListAdapter origAdapter = lv.getAdapter();
        if (origAdapter == null) return;

        final FilteredListAdapter wrappedAdapter = new FilteredListAdapter(origAdapter);
        final AdapterView.OnItemClickListener origClick = lv.getOnItemClickListener();
        lv.setAdapter(wrappedAdapter);
        if (origClick != null) {
            lv.setOnItemClickListener((parent, view, position, id) -> {
                int origPos = wrappedAdapter.originalIndex(position);
                if (origPos >= 0) {
                    origClick.onItemClick(parent, view, origPos, origAdapter.getItemId(origPos));
                }
            });
        }

        EditText search = popupInput(activity, dark, FONT_SEARCH_TAG, "Search fonts…");
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                wrappedAdapter.filter(s != null ? s.toString() : "");
            }
        });

        lv.setVerticalScrollBarEnabled(true);
        lv.setScrollbarFadingEnabled(false);
        placeInputAboveList(activity, popup, lv, search, dark, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
    }

    private static EditText popupInput(Activity activity, boolean dark, String tag, String hint) {
        EditText input = new EditText(activity);
        input.setTag(tag);
        input.setHint(hint);
        input.setHintTextColor(dark ? 0xFF8E8E9E : 0xFF70707E);
        input.setTextColor(dark ? 0xFFF2F2F8 : 0xFF1A1A20);
        input.setTextSize(13f);
        input.setSingleLine(true);
        input.setBackground(TablePopups.roundedBox(dark ? 0x26FFFFFF : 0x14000000, dark ? 0x33FFFFFF : 0x22000000, TablePopups.dp(activity, 10), 1));
        int hp = TablePopups.dp(activity, 10);
        int vp = TablePopups.dp(activity, 7);
        input.setPadding(hp, vp, hp, vp);
        return input;
    }

    /** Rebuilds the popup as a Liquid Glass card: input on top, the native list below with listParams. */
    private static void placeInputAboveList(Activity activity, PopupWindow popup, ListView lv, EditText input, boolean dark, LinearLayout.LayoutParams listParams) {
        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        int pad = TablePopups.dp(activity, 8);
        container.setPadding(pad, pad, pad, pad);
        container.setBackground(new LiquidGlassDrawable(activity, dark, LiquidGlassDrawable.Variant.POPUP, 16f));
        container.setClipToOutline(true);
        container.setElevation(TablePopups.dp(activity, 14));

        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ilp.bottomMargin = TablePopups.dp(activity, 6);
        container.addView(input, ilp);

        if (lv.getParent() instanceof ViewGroup) {
            ((ViewGroup) lv.getParent()).removeView(lv);
        }
        container.addView(lv, listParams);
        popup.setContentView(container);
    }

    private static String extractItemLabel(Object item) {
        if (item == null) return "";
        try {
            Method m = item.getClass().getMethod("getFontName");
            Object res = m.invoke(item);
            if (res instanceof String) return (String) res;
        } catch (Throwable ignored) {}
        return item.toString();
    }

    private static final class FilteredListAdapter extends BaseAdapter {
        private final ListAdapter delegate;
        private final List<Integer> visibleIndices = new ArrayList<>();
        private String query = "";

        FilteredListAdapter(ListAdapter delegate) {
            this.delegate = delegate;
            delegate.registerDataSetObserver(new DataSetObserver() {
                @Override public void onChanged() { refilter(); }
                @Override public void onInvalidated() { refilter(); }
            });
            refilter();
        }

        void filter(String query) {
            this.query = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
            refilter();
        }

        private void refilter() {
            visibleIndices.clear();
            for (int i = 0; i < delegate.getCount(); i++) {
                if (query.isEmpty() || extractItemLabel(delegate.getItem(i)).toLowerCase(Locale.ROOT).contains(query)) {
                    visibleIndices.add(i);
                }
            }
            notifyDataSetChanged();
        }

        int originalIndex(int pos) {
            return (pos >= 0 && pos < visibleIndices.size()) ? visibleIndices.get(pos) : -1;
        }

        @Override public int getCount() { return visibleIndices.size(); }
        @Override public Object getItem(int position) { return delegate.getItem(visibleIndices.get(position)); }
        @Override public long getItemId(int position) { return delegate.getItemId(visibleIndices.get(position)); }
        @Override public View getView(int position, View convertView, ViewGroup parent) {
            return delegate.getView(visibleIndices.get(position), convertView, parent);
        }
    }

    private static void stripOpaquePopupChildren(View v, boolean isRoot) {
        if (v == null) return;
        if (!isRoot) {
            if (v instanceof ListView) {
                ListView lv = (ListView) v;
                lv.setBackgroundColor(Color.TRANSPARENT);
                lv.setCacheColorHint(Color.TRANSPARENT);
                lv.setDivider(null);
            } else if (v instanceof ViewGroup && v.getBackground() instanceof ColorDrawable) {
                v.setBackgroundColor(Color.TRANSPARENT);
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                stripOpaquePopupChildren(vg.getChildAt(i), false);
            }
        }
    }

    /**
     * Hooked before Dialog.show() in OneNote UI classes to give native dialogs cohesive Liquid Glass cards.
     */
    public static void styleDialogBeforeShow(Dialog dialog) {
        if (dialog == null) return;
        try {
            Window w = dialog.getWindow();
            if (w == null) return;
            boolean dark = TablePopups.isDark(dialog.getContext());
            w.setBackgroundDrawable(new LiquidGlassDrawable(dialog.getContext(), dark, LiquidGlassDrawable.Variant.POPUP, 20f));
        } catch (Throwable t) {
            android.util.Log.w("BetterOneNote", "styleDialogBeforeShow failed", t);
        }
    }
}
