package app.template.extension.zalo.navigation;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.view.MotionEvent;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.HorizontalScrollView;
import android.widget.ScrollView;
import android.widget.TextView;
import android.graphics.drawable.GradientDrawable;
import android.view.Window;

import app.template.extension.zalo.ui.ZaloUi;

import app.template.extension.zalo.shared.ZaloEnv;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class ConversationFolders {
    private static final String TAB_STRIP = "zen_folders";
    private static final int ALL = -2;
    private static final int COUNT = 8;
    private static final java.util.WeakHashMap<Object, Integer> ACTIVE = new java.util.WeakHashMap<>();
    private static java.lang.ref.WeakReference<Object> messageScreen = new java.lang.ref.WeakReference<>(null);

    private ConversationFolders() {}

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("zen_conversation_folders", Context.MODE_PRIVATE);
    }

    private static String name(SharedPreferences prefs, int index) {
        return prefs.getString("folder:" + index, "Tùy chọn " + (index + 1));
    }

    private static final String ENABLED_KEY = "zen_conversation_tabs_enabled";
    private static volatile boolean enabledForProcess;
    private static Boolean startupEnabled;

    private static synchronized boolean startupEnabled(Context context) {
        if (startupEnabled == null) startupEnabled = isEnabled(context);
        return startupEnabled;
    }

    public static boolean isEnabled(Context context) {
        boolean enabled = prefs(context).getBoolean(ENABLED_KEY, true);
        app.template.extension.zalo.settings.RestartPrompt.track(ENABLED_KEY, enabled);
        return enabled;
    }

    public static void setEnabled(Context context, boolean enabled) {
        startupEnabled(context);
        prefs(context).edit().putBoolean(ENABLED_KEY, enabled).apply();
        app.template.extension.zalo.settings.RestartPrompt.changed(ENABLED_KEY, enabled);
    }

    public static void attachTabs(Object screen) {
        messageScreen = new java.lang.ref.WeakReference<>(screen);
        try {
            View bar = (View) screen.getClass().getField("M1").get(screen);
            if (bar == null || !(bar.getParent() instanceof View)) return;
            View container = (View) bar.getParent();
            if (!(container.getParent() instanceof LinearLayout)) return;
            LinearLayout strip = (LinearLayout) container.getParent();
            View previous = strip.findViewWithTag(TAB_STRIP);
            if (previous != null) {
                updateTabSelection(screen, (LinearLayout) ((HorizontalScrollView) previous).getChildAt(0));
                return;
            }
            if (!(container.getLayoutParams() instanceof LinearLayout.LayoutParams)) return;
            Context context = bar.getContext();
            app.template.extension.zalo.settings.NezumiSettings.attachConversationFolders(bar, bar);
            enabledForProcess = startupEnabled(context);
            if (!enabledForProcess) return;
            SharedPreferences prefs = prefs(context);
            HorizontalScrollView scroller = new HorizontalScrollView(context);
            scroller.setTag(TAB_STRIP);
            scroller.setHorizontalScrollBarEnabled(false);
            scroller.setOnScrollChangeListener((view, x, y, oldX, oldY) -> {
                if (x != oldX && view.getParent() != null
                        && view.getParent().getParent() instanceof TabDockGlass) {
                    ((TabDockGlass) view.getParent().getParent()).invalidate();
                }
            });
            scroller.setFillViewport(true);
            scroller.setClipToPadding(true);
            scroller.setHorizontalFadingEdgeEnabled(true);
            scroller.setFadingEdgeLength(dp(context, 14));
            scroller.setOverScrollMode(View.OVER_SCROLL_NEVER);
            watchUnread(scroller, screen, prefs);
            LinearLayout tabs = new LinearLayout(context);
            tabs.setGravity(android.view.Gravity.CENTER_VERTICAL);
            tabs.setClipChildren(true);
            scroller.addView(tabs, new android.widget.FrameLayout.LayoutParams(-2, -1));
            LinearLayout tabBar = new LinearLayout(context);
            tabBar.setClipChildren(true);
            tabBar.setGravity(android.view.Gravity.CENTER_VERTICAL);
            FolderTab all = new FolderTab(context);
            all.setAllCaps(false);
            all.setText("Tất cả");
            all.setTag(ALL);
            all.setMinWidth(0);


            all.setOnClickListener(view -> {
                all.sparkle();
                selectFolder(screen, ALL);
                updateTabSelection(screen, tabs);
                rebindColors(screen);
            });
            bindManage(all, prefs, ALL, () -> populateTabs(context, screen, prefs, tabs));
            LinearLayout.LayoutParams allPlacement = new LinearLayout.LayoutParams(dp(context, 108), dp(context, 28));
            allPlacement.setMargins(dp(context, 2), 0, dp(context, 2), 0);
            tabBar.addView(all, allPlacement);
            tabBar.addView(scroller, new LinearLayout.LayoutParams(0, -1, 1));
            Button add = new Button(context, null, android.R.attr.borderlessButtonStyle);
            add.setText("+");
            add.setContentDescription("Thêm tab tùy chỉnh");
            add.setMinWidth(0);
            add.setPadding(0, 0, 0, 0);
            add.setOnClickListener(view -> {
                int count = visibleCount(prefs);
                if (count >= COUNT) return;
                Set<Integer> used = new HashSet<>();
                for (int index = 0; index < count; index++) used.add(colorIndex(prefs, index));
                int color = 0;
                while (color < COUNT - 1 && used.contains(color)) color++;
                prefs.edit().putInt("visible_count", count + 1).putInt("color:" + count, color).apply();
                populateTabs(context, screen, prefs, tabs);
                scroller.post(() -> scroller.smoothScrollTo(tabs.getWidth(), 0));
            });
            tabBar.addView(add, new LinearLayout.LayoutParams(dp(context, 44), -1));
            ACTIVE.put(screen, ALL);
            populateTabs(context, screen, prefs, tabs);
            View tabSurface = tabBar;
            if (app.template.extension.zalo.settings.NezumiPrefs.bool(context,
                    app.template.extension.zalo.settings.NezumiPrefs.LIQUID_GLASS_NAV, true)) {
                TabDockGlass glass = new TabDockGlass(context);
                allPlacement.setMarginStart(dp(context, 8));
                strip.setBackground(null);
                strip.setForeground(null);
                strip.setClipChildren(false);
                strip.setClipToPadding(false);
                try {
                    Object list = screen.getClass().getField("n2").get(screen);
                    if (list instanceof View) {
                        ((View) list).setOverScrollMode(View.OVER_SCROLL_NEVER);
                        glass.setConversationBackdrop((View) list);
                        glass.setSampleBelowSource(true);
                        glass.setDynamicBackground(true);
                    }
                } catch (ReflectiveOperationException ignored) { }
                glass.addView(tabBar, new android.widget.FrameLayout.LayoutParams(-1, -1));
                tabSurface = glass;
            }
            LinearLayout.LayoutParams dockPlacement = new LinearLayout.LayoutParams(0, dp(context, 36), 6);
            if (tabSurface instanceof TabDockGlass) {
                dockPlacement.setMarginStart(dp(context, 8));
                dockPlacement.setMarginEnd(dp(context, 8));
            }
            strip.addView(tabSurface, strip.indexOfChild(container) + 1, dockPlacement);
            LinearLayout.LayoutParams placement = (LinearLayout.LayoutParams) container.getLayoutParams();
            placement.width = 0;
            placement.weight = 0;
            container.setLayoutParams(placement);
            bar.setVisibility(View.INVISIBLE);
            compactFilter(screen, strip);
            updateTabSelection(screen, tabs);
            strip.setTranslationZ(Math.max(strip.getTranslationZ(), dp(context, 2)));


        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) { }
    }

    private static void compactFilter(Object screen, LinearLayout strip) throws ReflectiveOperationException {
        View filter = (View) screen.getClass().getField("S1").get(screen);
        if (filter == null || !(filter.getParent() instanceof View)) return;
        View filterFrame = (View) filter.getParent();
        if (!(filterFrame.getParent() instanceof LinearLayout)) return;
        LinearLayout filterRow = (LinearLayout) filterFrame.getParent();
        if (!(filterRow.getParent() instanceof LinearLayout)) return;
        LinearLayout controls = (LinearLayout) filterRow.getParent();
        if (controls.getParent() != strip) return;
        filterFrame.setVisibility(View.GONE);
        if (!(filterRow.getLayoutParams() instanceof LinearLayout.LayoutParams)
                || !(controls.getLayoutParams() instanceof LinearLayout.LayoutParams)) return;

        // The original filter column reserves four of the ten layout weight units.
        LinearLayout.LayoutParams rowParams = (LinearLayout.LayoutParams) filterRow.getLayoutParams();
        rowParams.width = ViewGroup.LayoutParams.WRAP_CONTENT;
        filterRow.setLayoutParams(rowParams);
        LinearLayout.LayoutParams columnParams = (LinearLayout.LayoutParams) controls.getLayoutParams();
        columnParams.width = ViewGroup.LayoutParams.WRAP_CONTENT;
        columnParams.weight = 0;
        controls.setLayoutParams(columnParams);
    }

    private static final int[] UNDERLINES = {0xFF2868C5, 0xFF24754D, 0xFFA55718, 0xFF784BB5, 0xFF9A4265, 0xFF16727A, 0xFF76600C, 0xFF53647A};
    private static final int[] BACKGROUNDS = {0xFFDFEDFF, 0xFFE0F4E8, 0xFFFFEAD5, 0xFFF1E4FD, 0xFFFFE5EF, 0xFFDDF5F6, 0xFFFFF3C8, 0xFFE4EAF3};

    private static int visibleCount(SharedPreferences prefs) {
        return Math.max(0, Math.min(COUNT, prefs.getInt("visible_count", 1)));
    }

    private static int colorIndex(SharedPreferences prefs, int folder) {
        return Math.max(0, Math.min(COUNT - 1, prefs.getInt("color:" + folder, folder)));
    }

    private static void writeFolder(SharedPreferences.Editor edit, SharedPreferences prefs, int from, int to) {
        edit.putString("folder:" + to, name(prefs, from));
        edit.putStringSet("members:" + to, members(prefs, from));
        edit.putInt("color:" + to, colorIndex(prefs, from));
    }

    private static void bindManage(View tab, SharedPreferences prefs, int folder, Runnable refresh) {
        tab.setOnLongClickListener(view -> {
            Activity activity = ZaloEnv.activityOf(tab.getContext());
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return false;
            rename(activity, prefs, folder, refresh);
            return true;
        });
    }

    private static void populateSortRows(Activity activity, SharedPreferences prefs, Runnable refresh,
                                         ScrollView scroll, LinearLayout rows, Set<Integer> selected,
                                         Button selectAll, Button delete, int[] editing) {
        selectAll.setVisibility(selected.isEmpty() ? View.GONE : View.VISIBLE);
        delete.setVisibility(selected.isEmpty() ? View.GONE : View.VISIBLE);
        LinearLayout footer = (LinearLayout) delete.getParent();
        footer.getChildAt(3).setVisibility(selected.isEmpty() ? View.VISIBLE : View.GONE);
        rows.removeAllViews();
        int count = visibleCount(prefs);
        for (int index = 0; index < count; index++) {
            final int folder = index;
            LinearLayout row = new LinearLayout(activity);
            row.setGravity(android.view.Gravity.CENTER_VERTICAL);
            boolean dark = ZaloUi.isDarkMode(activity);
            int color = colorIndex(prefs, folder);
            row.setBackground(frostedGlass(activity, UNDERLINES[color], selected.contains(folder), dark, false));
            TextView label = new TextView(activity);
            label.setText(name(prefs, folder));
            label.setTextSize(15);
            label.setTextColor(dark ? BACKGROUNDS[color] : 0xFF22334A);
            label.setSingleLine(true);
            label.setEllipsize(android.text.TextUtils.TruncateAt.END);
            label.setPadding(dp(activity, 12), 0, 0, 0);
            TextView handle = new TextView(activity);
            handle.setText("☰");
            handle.setTextColor(dark ? 0xFFDCE9FA : 0xFF354457);
            handle.setTextSize(22);
            handle.setGravity(android.view.Gravity.CENTER);
            handle.setContentDescription("Kéo để sắp xếp " + name(prefs, folder));
            row.addView(handle, new LinearLayout.LayoutParams(dp(activity, 48), -1));
            LinearLayout.LayoutParams placement = new LinearLayout.LayoutParams(-1, dp(activity, 48));
            placement.bottomMargin = dp(activity, 4);
            row.addView(label, new LinearLayout.LayoutParams(0, -2, 1));
            rows.addView(row, placement);
            if (!selected.isEmpty()) {
                android.widget.CheckBox tick = new android.widget.CheckBox(activity);
                tick.setButtonDrawable(0);
                tick.setText(selected.contains(folder) ? "●" : "○");
                tick.setTextSize(22);
                tick.setContentDescription("Chọn " + name(prefs, folder));
                tick.setChecked(selected.contains(folder));
                row.addView(tick, new LinearLayout.LayoutParams(dp(activity, 48), -1));
                tick.setOnClickListener(view -> {
                    if (tick.isChecked()) selected.add(folder); else selected.remove(folder);
                    rows.post(() -> populateSortRows(activity, prefs, refresh, scroll, rows, selected, selectAll, delete, editing));
                });
                continue;
            }
            label.setOnLongClickListener(view -> {
                selected.add(folder);
                rows.post(() -> populateSortRows(activity, prefs, refresh, scroll, rows, selected, selectAll, delete, editing));
                return true;
            });

            handle.setOnTouchListener(new View.OnTouchListener() {
                float startY;
                int target;
                int startScroll;

                @Override public boolean onTouch(View view, MotionEvent event) {
                    switch (event.getActionMasked()) {
                        case MotionEvent.ACTION_DOWN:
                            scroll.requestDisallowInterceptTouchEvent(true);
                            startY = event.getRawY();
                            startScroll = scroll.getScrollY();
                            target = folder;
                            row.setTranslationZ(dp(activity, 8));
                            return true;
                        case MotionEvent.ACTION_MOVE:
                            int[] bounds = new int[2];
                            scroll.getLocationOnScreen(bounds);
                            int edge = dp(activity, 24);
                            if (event.getRawY() < bounds[1] + edge) scroll.scrollBy(0, -edge);
                            else if (event.getRawY() > bounds[1] + scroll.getHeight() - edge) {
                                scroll.scrollBy(0, edge);
                            }
                            float shift = event.getRawY() - startY + scroll.getScrollY() - startScroll;
                            int stride = dp(activity, 48) + dp(activity, 4);
                            target = Math.max(0, Math.min(count - 1, folder + Math.round(shift / stride)));
                            row.setTranslationY(Math.max(-folder * stride, Math.min((count - 1 - folder) * stride, shift)));
                            for (int i = 0; i < count; i++) {
                                if (i == folder) continue;
                                int offset = i > folder && i <= target ? -stride : i < folder && i >= target ? stride : 0;
                                rows.getChildAt(i).setTranslationY(offset);
                            }
                            return true;
                        case MotionEvent.ACTION_CANCEL:
                        case MotionEvent.ACTION_UP:
                            scroll.requestDisallowInterceptTouchEvent(false);
                            row.setTranslationZ(0);
                            for (int i = 0; i < rows.getChildCount(); i++) {
                                rows.getChildAt(i).setTranslationY(0);
                            }
                            if (event.getActionMasked() == MotionEvent.ACTION_UP && target != folder) {
                                if (editing[0] == folder) editing[0] = target;
                                else if (editing[0] >= Math.min(folder, target) && editing[0] <= Math.max(folder, target)) {
                                    editing[0] += target > folder ? -1 : 1;
                                }
                                moveFolder(prefs, folder, target, refresh);
                                // Removing the touched row can dispatch ACTION_CANCEL inside ACTION_UP.
                                rows.post(() -> {
                                    if (rows.isAttachedToWindow()) {
                                        populateSortRows(activity, prefs, refresh, scroll, rows, selected, selectAll, delete, editing);
                                    }
                                });
                            }
                            return true;
                        default:
                            return true;
                    }
                }
            });
        }
    }

    private static void moveFolder(SharedPreferences prefs, int folder, int target, Runnable refresh) {
        if (target == folder) return;
        int step = target > folder ? 1 : -1;
        SharedPreferences.Editor edit = prefs.edit();
        for (int index = folder; index != target; index += step) {
            writeFolder(edit, prefs, index + step, index);
        }
        writeFolder(edit, prefs, folder, target);
        edit.apply();

        Object screen = messageScreen.get();
        Integer active = ACTIVE.get(screen);
        if (active != null && active == folder) {
            ACTIVE.put(screen, target);
        } else if (active != null && active >= Math.min(folder, target)
                && active <= Math.max(folder, target)) {
            ACTIVE.put(screen, active - step);
        }
        refresh.run();
    }

    private static void populateTabs(Context context, Object screen, SharedPreferences prefs, LinearLayout tabs) {
        tabs.removeAllViews();
        int count = visibleCount(prefs);
        float density = context.getResources().getDisplayMetrics().density;
        for (int index = 0; index < count; index++) {
            final int folder = index;
            FolderTab tab = new FolderTab(context);
            tab.setAllCaps(false);
            tab.setMinWidth(0);
            tab.setMaxLines(1);
            tab.setHorizontallyScrolling(false);
            tab.setMaxWidth(dp(context, 116));
            tab.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
            tab.setContentDescription(name(prefs, folder));

            tab.setTextColor(0xFF22334A);
            tab.setText(name(prefs, folder));
            tab.setTag(folder + 2);
            tab.setOnClickListener(view -> {
                Activity activity = ZaloEnv.activityOf(context);
                if (activity != null && !activity.isFinishing()) {
                    tab.sparkle();
                    selectFolder(screen, folder);
                    rebindColors(screen);
                    updateTabSelection(screen, tabs);
                }
            });
            bindManage(tab, prefs, folder, () -> populateTabs(context, screen, prefs, tabs));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(context, 108), dp(context, 28));
            params.setMargins(dp(context, 2), Math.round(5 * density),
                dp(context, 2), Math.round(5 * density));
            tabs.addView(tab, params);
        }
        addNativeTab(context, screen, tabs, "Ưu tiên", 0);
        if (tabs.getParent() instanceof HorizontalScrollView
                && tabs.getParent().getParent() instanceof LinearLayout) {
            LinearLayout bar = (LinearLayout) tabs.getParent().getParent();
            Button add = (Button) bar.getChildAt(2);
            add.setVisibility(count < COUNT ? View.VISIBLE : View.GONE);
            add.setTextColor(ZaloUi.isDarkMode(context, bar) ? 0xFFE3E9F2 : 0xFF354457);
        }
        updateTabSelection(screen, tabs);
        tabs.post(() -> refreshMessages(screen));
    }

    private static void addNativeTab(Context context, Object screen, LinearLayout tabs, String name, int index) {
        FolderTab tab = new FolderTab(context);
        tab.setAllCaps(false);
        tab.setMinWidth(0);
        tab.setMaxLines(1);
        tab.setHorizontallyScrolling(false);

        tab.setText(name);
        tab.setTag(index);
        tab.setOnClickListener(view -> {
            try {
                View bar = (View) screen.getClass().getField("M1").get(screen);
                if (!bar.isEnabled()) return;
                java.lang.reflect.Method select = screen.getClass().getMethod("H7", int.class);
                boolean wasInFolder = ACTIVE.remove(screen) != null;
                tab.sparkle();
                select.invoke(screen, index);
                if (wasInFolder) {
                    refreshMessages(screen);
                    rebindColors(screen);
                }
                updateTabSelection(screen, tabs);
            } catch (ReflectiveOperationException | RuntimeException ignored) { }
        });
        bindManage(tab, prefs(context), index == 0 ? -3 : -4, () -> populateTabs(context, screen, prefs(context), tabs));
        LinearLayout.LayoutParams placement = new LinearLayout.LayoutParams(dp(context, 108), dp(context, 28));
        placement.setMargins(dp(context, 2), 0, dp(context, 2), 0);
        tabs.addView(tab, placement);
    }

    private static void updateTabSelection(Object screen, LinearLayout tabs) {
        Integer folder = ACTIVE.get(screen);
        int selected = folder == null ? 0 : folder == ALL ? ALL : folder + 2;
        if (folder == null) {
            try {
                selected = (Integer) screen.getClass().getMethod("m7").invoke(screen);
            } catch (ReflectiveOperationException | RuntimeException ignored) { }
        }
        boolean dark = ZaloUi.isDarkMode(tabs.getContext());
        for (int index = -1; index < tabs.getChildCount(); index++) {
            if (index == -1 && (!(tabs.getParent() instanceof View)
                    || !(((View) tabs.getParent()).getParent() instanceof LinearLayout))) continue;
            Button tab = index == -1 ? (Button) ((LinearLayout) ((View) tabs.getParent()).getParent()).getChildAt(0)
                : (Button) tabs.getChildAt(index);
            if (!(tab.getTag() instanceof Integer)) continue;
            int key = (Integer) tab.getTag();
            boolean active = key == selected;
            tab.setSelected(active);
            if (active && tabs.getParent() != null && tabs.getParent().getParent() != null
                    && tabs.getParent().getParent().getParent() instanceof TabDockGlass) {
                ((TabDockGlass) tabs.getParent().getParent().getParent()).select(tab);
            }
            ((FolderTab) tab).applyFrost(key, active, dark);
            tab.setForeground(null);
            tab.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.NORMAL), active ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
            boolean liquid = app.template.extension.zalo.settings.NezumiPrefs.bool(
                tabs.getContext(), app.template.extension.zalo.settings.NezumiPrefs.LIQUID_GLASS_NAV, true);
            if (!dark) tab.setTextColor(android.graphics.Color.BLACK);
            else if (active && liquid) tab.setTextColor(0xFFFFFFFF);
            else if (key == ALL) tab.setTextColor(!liquid ? 0xFFFFFFFF
                : dark ? 0xFFE3E9F2 : 0xFF354457);
            else if (key >= 2) tab.setTextColor(dark ? BACKGROUNDS[colorIndex(prefs(tabs.getContext()), key - 2)] : 0xFF22334A);
            else if (key < 2) tab.setTextColor(active ? (dark ? 0xFF83BFFF : 0xFF0058BC)
                : (dark ? 0xFFE3E9F2 : 0xFF354457));
        }
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    private static GradientDrawable rounded(Context context, int color, int radius) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(color);
        background.setCornerRadius(dp(context, radius));
        return background;
    }

    private static void rename(Activity activity, SharedPreferences prefs, int folder, Runnable refresh) {
        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        boolean dark = ZaloUi.isDarkMode(activity);
        int foreground = dark ? 0xFFE8EFFA : 0xFF14243C;
        int card = dark ? 0xFF273448 : 0xFFF1F6FE;
        int accent = dark ? 0xFF8ABFFF : 0xFF005CC8;

        LinearLayout panel = folderDialogPanel(activity, "Tuỳ chọn", dark);

        LinearLayout options = new LinearLayout(activity);
        options.setOrientation(LinearLayout.VERTICAL);
        options.setPadding(dp(activity, 16), dp(activity, 14), dp(activity, 16), dp(activity, 12));
        options.setFocusableInTouchMode(true);
        EditText nameInput = new EditText(activity);
        nameInput.setSingleLine(true);
        nameInput.setSelectAllOnFocus(true);
        nameInput.setFilters(new android.text.InputFilter[] {new android.text.InputFilter.LengthFilter(24)});
        int[] editing = {folder};
        nameInput.setText(folder >= 0 ? name(prefs, folder) : folder == ALL ? "Tất cả" : folder == -3 ? "Ưu tiên" : "Khác");
        nameInput.setEnabled(folder >= 0);
        nameInput.setHint("Tên tab");
        nameInput.setTextColor(foreground);
        nameInput.setHintTextColor(dark ? 0xFFAABAD1 : 0xFF526782);
        nameInput.setTextSize(16);
        nameInput.setMinHeight(dp(activity, 48));
        nameInput.setPadding(dp(activity, 12), dp(activity, 8), dp(activity, 12), dp(activity, 8));
        nameInput.setBackground(rounded(activity, card, 8));
        options.addView(nameInput, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout rows = new LinearLayout(activity);
        rows.setOrientation(LinearLayout.VERTICAL);
        rows.setPadding(0, dp(activity, 8), 0, 0);
        options.addView(rows);
        ScrollView scroll = new ScrollView(activity);
        scroll.addView(options);
        panel.addView(scroll, new LinearLayout.LayoutParams(-1, -2, 1));

        LinearLayout actions = new LinearLayout(activity);
        actions.setGravity(android.view.Gravity.END);
        actions.setPadding(dp(activity, 8), 0, dp(activity, 8), dp(activity, 6));
        Button cancel = dialogAction(activity, "Hủy", foreground);
        Button save = dialogAction(activity, "Lưu", accent);
        Button selectAll = dialogAction(activity, "Chọn tất cả", accent);
        Button delete = dialogAction(activity, "Xóa", dark ? 0xFFFF9B9B : 0xFFB52231);
        Set<Integer> selected = new HashSet<>();
        actions.addView(selectAll);
        actions.addView(delete);
        actions.addView(cancel);
        actions.addView(save);
        panel.addView(actions, new LinearLayout.LayoutParams(-1, dp(activity, 54)));
        selectAll.setSingleLine(true);
        delete.setSingleLine(true);
        save.setText(folder < 0 ? "Xong" : "Lưu");
        populateSortRows(activity, prefs, refresh, scroll, rows, selected, selectAll, delete, editing);
        cancel.setOnClickListener(view -> {
            if (selected.isEmpty()) dialog.dismiss();
            else {
                selected.clear();
                populateSortRows(activity, prefs, refresh, scroll, rows, selected, selectAll, delete, editing);
            }
        });
        selectAll.setOnClickListener(view -> {
            for (int index = 0; index < visibleCount(prefs); index++) selected.add(index);
            populateSortRows(activity, prefs, refresh, scroll, rows, selected, selectAll, delete, editing);
        });
        delete.setOnClickListener(view -> new AlertDialog.Builder(activity).setTitle("Xóa các tab đã chọn?")
            .setMessage("Hội thoại vẫn hiện trong Tất cả.")
            .setNegativeButton("Hủy", null).setPositiveButton("Xóa", (confirm, which) -> {
                int count = visibleCount(prefs);
                int destination = 0;
                SharedPreferences.Editor changes = prefs.edit();
                for (int index = 0; index < count; index++) {
                    if (!selected.contains(index)) writeFolder(changes, prefs, index, destination++);
                }
                for (int index = destination; index < count; index++) {
                    changes.remove("folder:" + index).remove("members:" + index).remove("color:" + index);
                }
                changes.putInt("visible_count", destination).apply();
                ACTIVE.put(messageScreen.get(), ALL);
                refresh.run();
                rebindColors(messageScreen.get());
                dialog.dismiss();
            }).show());
        save.setOnClickListener(view -> {
            if (editing[0] < 0) {
                dialog.dismiss();
                return;
            }
            String value = nameInput.getText().toString().trim();
            if (value.isEmpty()) {
                nameInput.setError("Nhập tên tab");
                return;
            }
            prefs.edit().putString("folder:" + editing[0], value).apply();
            refresh.run();
            dialog.dismiss();
        });
        dialog.setContentView(panel);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawableResource(android.R.color.transparent);
            window.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                | android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        }
        options.requestFocus();
        dialog.show();
        sizeFolderDialog(activity, window);
    }

    private static LinearLayout folderDialogPanel(Activity activity, String heading, boolean dark) {
        LinearLayout panel = new LinearLayout(activity);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackground(rounded(activity, dark ? 0xFF20262E : 0xFFFFFFFF, 12));
        panel.setClipToOutline(true);
        TextView title = new TextView(activity);
        title.setText(heading);
        title.setTextSize(16);
        title.setTextColor(0xFFFFFFFF);
        title.setGravity(android.view.Gravity.CENTER_VERTICAL);
        title.setPadding(dp(activity, 16), 0, dp(activity, 16), 0);
        title.setBackgroundColor(dark ? 0xFF173C65 : 0xFF0063D3);
        panel.addView(title, new LinearLayout.LayoutParams(-1, dp(activity, 48)));
        return panel;
    }

    private static void sizeFolderDialog(Activity activity, Window window) {
        if (window == null) return;
        int available = activity.getWindow().getDecorView().getWidth();
        if (available <= 0) available = activity.getResources().getDisplayMetrics().widthPixels;
        window.setLayout(Math.min(available - dp(activity, 32), dp(activity, 390)), -2);
    }

    private static Button dialogAction(Context context, String label, int color) {
        Button button = new Button(context, null, android.R.attr.borderlessButtonStyle);
        button.setAllCaps(false);
        button.setText(label);
        button.setTextColor(color);
        button.setMinHeight(dp(context, 48));
        return button;
    }

    private static final class SortIcon extends android.graphics.drawable.Drawable {
        private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final int size;

        SortIcon(Context context, int color) {
            size = dp(context, 20);
            paint.setColor(color);
            paint.setStrokeWidth(1.8f);
            paint.setStrokeCap(android.graphics.Paint.Cap.ROUND);
        }

        @Override public void draw(android.graphics.Canvas canvas) {
            android.graphics.Rect box = getBounds();
            int save = canvas.save();
            canvas.translate(box.left, box.top);
            canvas.scale(box.width() / 24f, box.height() / 24f);
            canvas.drawLine(4, 6, 20, 6, paint);
            canvas.drawLine(4, 12, 16, 12, paint);
            canvas.drawLine(4, 18, 12, 18, paint);
            canvas.restoreToCount(save);
        }

        @Override public int getIntrinsicWidth() { return size; }
        @Override public int getIntrinsicHeight() { return size; }
        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override public void setColorFilter(android.graphics.ColorFilter filter) { paint.setColorFilter(filter); }
        @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
    }

    private static final class FolderIcon extends android.graphics.drawable.Drawable {
        private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final int size;

        FolderIcon(Context context) {
            size = dp(context, 22);
            paint.setColor(ZaloUi.isDarkMode(context) ? 0xFFE3E9F2 : 0xFF354457);
            paint.setStyle(android.graphics.Paint.Style.STROKE);
            paint.setStrokeWidth(1.7f);
            paint.setStrokeCap(android.graphics.Paint.Cap.ROUND);
            paint.setStrokeJoin(android.graphics.Paint.Join.ROUND);
        }

        @Override public void draw(android.graphics.Canvas canvas) {
            android.graphics.Rect box = getBounds();
            int save = canvas.save();
            canvas.translate(box.left, box.top);
            canvas.scale(box.width() / 24f, box.height() / 24f);
            android.graphics.Path path = new android.graphics.Path();
            path.moveTo(3, 7);
            path.lineTo(9, 7);
            path.lineTo(11.5f, 9.5f);
            path.lineTo(21, 9.5f);
            path.lineTo(21, 19.5f);
            path.lineTo(3, 19.5f);
            path.close();
            canvas.drawPath(path, paint);
            canvas.drawLine(10, 14.5f, 15, 14.5f, paint);
            canvas.drawLine(12.5f, 12, 12.5f, 17, paint);
            canvas.restoreToCount(save);
        }

        @Override public int getIntrinsicWidth() { return size; }
        @Override public int getIntrinsicHeight() { return size; }
        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override public void setColorFilter(android.graphics.ColorFilter filter) { paint.setColorFilter(filter); }
        @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
    }

    private static final String MENU_ACTION = "zen_conversation_folders";

    @SuppressWarnings("unchecked")
    public static java.util.List<?> addMenuAction(java.util.List<?> items, Object screen, Object model) {
        if (!enabledForProcess || items == null || model == null || !screen.getClass().getName().equals(
                "com.zing.zalo.ui.maintab.msg.TabMsgContextMenuView")) return items;
        try {
            ClassLoader loader = screen.getClass().getClassLoader();
            Class<?> type = Class.forName("o7j", false, loader);
            Class<?> details = Class.forName("ly8", false, loader);
            Class<?> item = Class.forName("l7j", false, loader);
            Object view = screen.getClass().getField("M1").get(screen);
            Object owner = messageScreen.get();
            if (!(view instanceof View) && owner != null) view = owner.getClass().getField("M1").get(owner);
            FolderIcon icon = view instanceof View ? new FolderIcon(((View) view).getContext()) : null;
            Object action = item.getConstructor(int.class, android.graphics.drawable.Drawable.class,
                CharSequence.class, CharSequence.class, boolean.class, type, String.class, details)
                .newInstance(-1, icon,
                    "Chuyển sang tab…", "", false, type.getField("NORMAL").get(null),
                    MENU_ACTION, null);
            java.util.List<Object> result = new ArrayList<>(items);
            result.add(0, action);
            return result;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            return items;
        }
    }

    public static boolean handleMenuAction(Object screen) {
        if (!enabledForProcess) return false;
        try {
            Object item = screen.getClass().getField("I1").get(screen);
            if (item == null || !MENU_ACTION.equals(item.getClass().getMethod("b").invoke(item))) return false;
            Object model = screen.getClass().getField("E1").get(screen);
            if (model == null) return false;
            String contact = (String) model.getClass().getMethod("e").invoke(model);
            long thread = (Long) model.getClass().getMethod("f").invoke(model);
            String id = conversationId(model);
            if (id.isEmpty()) id = contact != null && !contact.isEmpty() ? contact : thread > 0 ? Long.toString(thread) : "";
            final String conversation = id;
            Object popup = screen.getClass().getField("M1").get(screen);
            if (id == null || id.isEmpty() || !(popup instanceof View)) return false;
            Activity activity = ZaloEnv.activityOf(((View) popup).getContext());
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return false;
            classify(activity, (View) popup, screen, conversation);
            return true;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            return false;
        }
    }

    public static boolean hideNativeMoveAction() {
        return enabledForProcess;
    }

    private static void classify(Activity activity, View anchor, Object menu, String id) {
        SharedPreferences prefs = prefs(activity);
        int count = visibleCount(prefs);
        boolean dark = ZaloUi.isDarkMode(activity);
        LinearLayout panel = folderDialogPanel(activity, "Chuyển sang tab…", dark);
        LinearLayout choices = new LinearLayout(activity);
        choices.setOrientation(LinearLayout.VERTICAL);
        choices.setPadding(dp(activity, 12), dp(activity, 10), dp(activity, 12), dp(activity, 8));
        ScrollView scroll = new ScrollView(activity);
        scroll.addView(choices);
        panel.addView(scroll, new LinearLayout.LayoutParams(-1, -2, 1));

        View decor = activity.getWindow().getDecorView();
        android.graphics.Rect usable = new android.graphics.Rect();
        decor.getWindowVisibleDisplayFrame(usable);
        int margin = dp(activity, 8);
        int width = Math.min(dp(activity, 250), usable.width() - 2 * margin);
        int height = Math.min(dp(activity, 66 + 54 * Math.max(1, count)), usable.height() - 2 * margin);
        if (width <= 0 || height <= 0) return;
        FolderPopup popup = new FolderPopup(panel, choices, width, height);
        popup.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
        popup.setElevation(dp(activity, 10));
        popup.setOutsideTouchable(true);
        if (android.os.Build.VERSION.SDK_INT >= 29) popup.setTouchModal(true);
        int current = assignedFolder(prefs, id);
        for (int index = 0; index < count; index++) {
            final int destination = index;
            int color = colorIndex(prefs, index);
            Button choice = dialogAction(activity, name(prefs, index), dark ? BACKGROUNDS[color] : 0xFF22334A);
            choice.setGravity(android.view.Gravity.START | android.view.Gravity.CENTER_VERTICAL);
            choice.setPadding(dp(activity, 12), 0, dp(activity, 12), 0);
            choice.setSingleLine(true);
            choice.setEllipsize(android.text.TextUtils.TruncateAt.END);
            choice.setSelected(index == current);
            choice.setBackground(frostedGlass(activity, UNDERLINES[color], index == current, dark, false));
            choice.setCompoundDrawablesRelativeWithIntrinsicBounds(new FolderIcon(activity), null, null, null);
            choice.setCompoundDrawablePadding(dp(activity, 8));
            LinearLayout.LayoutParams row = new LinearLayout.LayoutParams(-1, dp(activity, 48));
            row.bottomMargin = dp(activity, 6);
            choices.addView(choice, row);
            choice.setOnClickListener(view -> {
                if (popup.closing) return;
                SharedPreferences.Editor edit = prefs.edit();
                for (int folder = 0; folder < visibleCount(prefs); folder++) {
                    Set<String> members = members(prefs, folder);
                    if (folder == destination) members.add(id); else members.remove(id);
                    edit.putStringSet("members:" + folder, members);
                }
                edit.apply();
                popup.setOnDismissListener(() -> {
                    try {
                        menu.getClass().getMethod("J4").invoke(menu);
                    } catch (ReflectiveOperationException | RuntimeException ignored) { }
                    Object screen = messageScreen.get();
                    refreshMessages(screen);
                    rebindColors(screen);
                });
                popup.dismiss();
            });
        }
        if (count == 0) {
            TextView empty = new TextView(activity);
            empty.setText("Chưa có tab tùy chỉnh");
            empty.setTextColor(dark ? 0xFFE8EFFA : 0xFF14243C);
            empty.setPadding(dp(activity, 8), dp(activity, 10), dp(activity, 8), 0);
            choices.addView(empty);
        }

        int[] position = new int[2];
        anchor.getLocationOnScreen(position);
        int right = position[0] + anchor.getWidth() + margin;
        int x = Math.max(usable.left + margin, Math.min(right, usable.right - width - margin));
        int y = Math.max(usable.top + margin, Math.min(position[1], usable.bottom - height - margin));
        int[] root = new int[2];
        decor.getLocationOnScreen(root);
        popup.open(decor, x - root[0], y - root[1]);
    }

    private static final class FolderPopup extends android.widget.PopupWindow {
        private final View panel;
        private final LinearLayout choices;
        private final boolean animate;
        private boolean closing;
        private final Runnable finishDismiss = () -> FolderPopup.super.dismiss();

        FolderPopup(View panel, LinearLayout choices, int width, int height) {
            super(panel, width, height, true);
            this.panel = panel;
            this.choices = choices;
            animate = android.animation.ValueAnimator.areAnimatorsEnabled();
            setAnimationStyle(0);
            setEnterTransition(null);
            setExitTransition(null);
        }

        void open(View decor, int x, int y) {
            float offset = dp(panel.getContext(), 12);
            if (animate) {
                panel.setAlpha(0f);
                panel.setTranslationX(-offset);
                panel.setScaleX(.96f);
                panel.setScaleY(.96f);
                for (int index = 0; index < choices.getChildCount(); index++) {
                    View row = choices.getChildAt(index);
                    row.setAlpha(0f);
                    row.setTranslationX(-offset * .55f);
                }
            }
            showAtLocation(decor, android.view.Gravity.TOP | android.view.Gravity.LEFT, x, y);
            if (!animate) return;
            panel.post(() -> {
                if (closing || !isShowing()) return;
                panel.setPivotX(0);
                panel.setPivotY(panel.getHeight() * .22f);
                panel.animate().alpha(1f).translationX(0f).scaleX(1f).scaleY(1f)
                    .setDuration(240).setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
                for (int index = 0; index < choices.getChildCount(); index++) {
                    View row = choices.getChildAt(index);
                    row.animate().alpha(1f).translationX(0f).setStartDelay(Math.min(index, 5) * 26L)
                        .setDuration(170).setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
                }
            });
        }

        @Override public void dismiss() {
            if (closing || !isShowing()) return;
            closing = true;
            if (!animate || !panel.isAttachedToWindow()) {
                super.dismiss();
                return;
            }
            for (int index = 0; index < choices.getChildCount(); index++) {
                choices.getChildAt(index).animate().cancel();
            }
            panel.animate().cancel();
            panel.animate().alpha(0f).translationX(-dp(panel.getContext(), 10)).scaleX(.97f).scaleY(.97f)
                .setDuration(155).setInterpolator(new android.view.animation.AccelerateInterpolator())
                .withEndAction(finishDismiss).start();
        }
    }

    private static Set<String> members(SharedPreferences prefs, int folder) {
        return new HashSet<>(prefs.getStringSet("members:" + folder, Collections.emptySet()));
    }

    private static int assignedFolder(SharedPreferences prefs, String id) {
        for (int index = 0; index < visibleCount(prefs); index++) {
            if (members(prefs, index).contains(id)) return index;
        }
        return -1;
    }

    private static void selectFolder(Object screen, int folder) {
        ACTIVE.put(screen, folder);
        refreshMessages(screen);
    }

    private static void refreshMessages(Object screen) {
        if (screen == null) return;
        try {
            screen.getClass().getMethod("T6").invoke(screen);
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
    }

    public static List<?> filterRows(Object adapter, List<?> original) {
        if (!enabledForProcess) return original;
        try {
            Object screen = adapter.getClass().getField("i").get(adapter);
            if (screen == null || screen != messageScreen.get()) return original;
            Context context = (Context) screen.getClass().getMethod("L4").invoke(screen);
            if (context == null) return original;
            SharedPreferences prefs = prefs(context);
            int active = ACTIVE.getOrDefault(screen, -1);
            java.util.Map<String, Integer> assignments = folderAssignments(prefs);
            if (active == ALL) {
                List<?> all = allRows(screen);
                if (all.isEmpty()) return original;
                List<Object> merged = new ArrayList<>();
                Set<String> seen = new HashSet<>();
                for (Object row : all) {
                    String id = conversationId(row);
                    if (!id.isEmpty() && seen.add(id)) merged.add(row);
                }
                for (Object row : original) {
                    String id = conversationId(row);
                    if (id.isEmpty() || seen.add(id)) merged.add(row);
                }
                return merged;
            }
            if (assignments.isEmpty() && active < 0) return original;
            if (active < 0) {
                List<Object> result = new ArrayList<>(original.size());
                for (Object row : original) {
                    if (!assignments.containsKey(conversationId(row))) result.add(row);
                }
                return result;
            }
            java.util.LinkedHashMap<String, Object> matching = new java.util.LinkedHashMap<>();
            for (Object row : original) addMatching(row, active, assignments, matching);
            if (!assignments.isEmpty()) {
                for (Object row : allRows(screen)) addMatching(row, active, assignments, matching);
            }
            return new ArrayList<>(matching.values());
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            return original;
        }
    }

    private static List<?> allRows(Object screen) {
        try {
            ClassLoader loader = screen.getClass().getClassLoader();
            Object manager = Class.forName("s76", false, loader).getMethod("a").invoke(null);
            Object all = manager.getClass().getMethod("m").invoke(manager);
            return all instanceof List<?> ? (List<?>) all : Collections.emptyList();
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return Collections.emptyList();
        }
    }

    private static void watchUnread(HorizontalScrollView strip, Object screen, SharedPreferences prefs) {
        Runnable update = new Runnable() {
            @Override public void run() {
                if (!strip.isAttachedToWindow()) return;
                if (strip.isShown() && strip.getWindowVisibility() == View.VISIBLE) {
                    try {
                        applyUnreadCounts(strip, unreadTotals(screen, folderAssignments(prefs)));
                    } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) { }
                }
                strip.postDelayed(this, 1600);
            }
        };
        strip.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View view) { strip.post(update); }
            @Override public void onViewDetachedFromWindow(View view) { strip.removeCallbacks(update); }
        });
    }

    private static java.util.Map<String, Integer> folderAssignments(SharedPreferences prefs) {
        java.util.Map<String, Integer> assignments = new java.util.HashMap<>();
        for (int index = 0; index < visibleCount(prefs); index++) {
            for (String id : members(prefs, index)) assignments.putIfAbsent(id, index);
        }
        return assignments;
    }

    private static void applyUnreadCounts(HorizontalScrollView strip, int[] totals) {
        LinearLayout tabs = (LinearLayout) strip.getChildAt(0);
        LinearLayout bar = (LinearLayout) strip.getParent();
        ((FolderTab) bar.getChildAt(0)).setUnread(totals[COUNT + 2]);
        for (int index = 0; index < tabs.getChildCount(); index++) {
            if (!(tabs.getChildAt(index) instanceof FolderTab)) continue;
            FolderTab tab = (FolderTab) tabs.getChildAt(index);
            Object tag = tab.getTag();
            if (!(tag instanceof Integer)) continue;
            int key = (Integer) tag;
            if (key >= 0 && key < COUNT + 2) tab.setUnread(totals[key < 2 ? COUNT + key : key - 2]);
        }
    }

    private static android.graphics.drawable.Drawable frostedGlass(
            Context context, int color, boolean selected, boolean dark, boolean brightBlue) {
        int rgb = color & 0x00FFFFFF;
        int[] shade;
        if (brightBlue) {
            shade = dark ? new int[] {0xFF18365C, 0xFF102640}
                : new int[] {0xE60057D7, 0xF2004DBE};
        } else {
            int bottom = selected ? (dark ? 0x52000000 : 0x40000000) : (dark ? 0x36000000 : 0x26000000);
            shade = new int[] {(dark ? 0x1A000000 : 0x0C000000) | rgb, bottom | rgb};
        }
        GradientDrawable glass = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, shade);
        glass.setCornerRadius(dp(context, 18));
        glass.setStroke(dp(context, 1), dark ? (brightBlue ? 0x406EAAEF : 0x38000000 | rgb)
            : brightBlue ? 0x42FFFFFF : 0x39000000 | rgb);
        return new android.graphics.drawable.RippleDrawable(
            android.content.res.ColorStateList.valueOf(dark || brightBlue ? 0x26FFFFFF : 0x19000000),
            glass, null);
    }

    private static final class TabDockGlass extends app.template.extension.zalo.navigation.liquidglass.LiquidGlassView {
        private final android.graphics.Paint lens = new android.graphics.Paint(3);
        private final android.graphics.Rect target = new android.graphics.Rect();
        private final android.graphics.Rect viewportBounds = new android.graphics.Rect();
        private final int[] dockPosition = new int[2];
        private final int[] childPosition = new int[2];

        private void locate(View child, android.graphics.Rect bounds) {
            getLocationInWindow(dockPosition);
            child.getLocationInWindow(childPosition);
            int left = childPosition[0] - dockPosition[0];
            int top = childPosition[1] - dockPosition[1];
            bounds.set(left, top, left + child.getWidth(), top + child.getHeight());
        }
        private final android.graphics.RectF previous = new android.graphics.RectF();
        private final android.graphics.RectF current = new android.graphics.RectF();
        private View selected;
        private View conversationBackdrop;
        private boolean sampling;

        void setConversationBackdrop(View backdrop) {
            conversationBackdrop = backdrop;
        }
        private long changedAt;
        private final android.view.ViewTreeObserver.OnPreDrawListener syncBackdrop = () -> {
            boolean shouldSample = conversationBackdrop != null && conversationBackdrop.canScrollVertically(-1);
            if (sampling != shouldSample) {
                sampling = shouldSample;
                setBackdropSource(sampling ? conversationBackdrop : null);
            }
            return true;
        };

        void select(View tab) {
            if (selected == tab) return;
            previous.set(current);
            selected = tab;
            changedAt = android.os.SystemClock.uptimeMillis();
            if (tab.getParent() != null && tab.getParent().getParent() instanceof HorizontalScrollView) {
                tab.requestRectangleOnScreen(new android.graphics.Rect(0, 0, tab.getWidth(), tab.getHeight()), false);
            }
            invalidate();
        }

        @Override protected void onDraw(android.graphics.Canvas canvas) {
            super.onDraw(canvas);
            if (selected == null || selected.getWidth() == 0 || !selected.isShown()) return;
            locate(selected, target);
            float progress = previous.isEmpty() || !android.animation.ValueAnimator.areAnimatorsEnabled()
                ? 1f : Math.min(1f, (android.os.SystemClock.uptimeMillis() - changedAt) / 340f);
            float eased = 1f - (1f - progress) * (1f - progress) * (1f - progress);
            current.set(previous.left + (target.left - previous.left) * eased, target.top,
                previous.right + (target.right - previous.right) * eased, target.bottom);
            int state = canvas.save();
            if (progress == 1f && selected.getParent().getParent() instanceof HorizontalScrollView) {
                View viewport = (View) selected.getParent().getParent();
                locate(viewport, viewportBounds);
                canvas.clipRect(viewportBounds);
            }
            boolean dark = ZaloUi.isDarkMode(getContext());
            float radius = current.height() / 2f;
            lens.setStyle(android.graphics.Paint.Style.FILL);
            lens.setColor(dark ? 0xB00755BE : 0x990068FF);
            if (progress < 1f) {
                lens.setColor(dark ? 0x337DC0FF : 0x553B95EC);
                canvas.drawRoundRect(current.left, current.top + dp(getContext(), 2),
                    current.right, current.bottom + dp(getContext(), 2), radius, radius, lens);
                lens.setColor(dark ? 0xB00755BE : 0x990068FF);
            }
            canvas.drawRoundRect(current, radius, radius, lens);
            lens.setStyle(android.graphics.Paint.Style.STROKE);
            lens.setStrokeWidth(dp(getContext(), 1));
            lens.setColor(dark ? 0x99A9D7FF : 0xBB99D0FF);
            canvas.drawRoundRect(current, radius, radius, lens);
            canvas.restoreToCount(state);
            if (progress < 1f) postInvalidateOnAnimation();
        }

        TabDockGlass(Context context) {
            super(context);
            setCornerRadius(dp(context, 18));
        }

        @Override protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            LiquidGlassNav.registerHeader(this);
            LiquidGlassNav.applyThemeEdge(this, ZaloUi.isDarkMode(getContext()));
            getViewTreeObserver().addOnPreDrawListener(syncBackdrop);
        }

        @Override protected void onDetachedFromWindow() {
            getViewTreeObserver().removeOnPreDrawListener(syncBackdrop);
            super.onDetachedFromWindow();
        }
    }

    private static final class FolderTab extends Button {
        private static final int LABEL_PADDING_DP = 6;
        private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private String badge = "";

        private long sparkleStart = -1;
        private final android.graphics.Path star = new android.graphics.Path();

        FolderTab(Context context) {
            super(context, null, android.R.attr.borderlessButtonStyle);
            setGravity(android.view.Gravity.CENTER);
            setSingleLine(true);
            setEllipsize(android.text.TextUtils.TruncateAt.END);
            int contactSize = context.getResources().getIdentifier("f5", "dimen", context.getPackageName());
            if (contactSize != 0) setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,
                context.getResources().getDimension(contactSize));
            else setTextSize(13);
            int inset = dp(context, LABEL_PADDING_DP);
            setPadding(inset, 0, inset, 0);
        }

        void applyFrost(int key, boolean selected, boolean dark) {
            Context context = getContext();
            boolean liquid = app.template.extension.zalo.settings.NezumiPrefs.bool(context,
                app.template.extension.zalo.settings.NezumiPrefs.LIQUID_GLASS_NAV, true);
            int color = key == ALL ? (liquid ? 0xFF8793A3 : 0xFF0068FF) : key < 2 ? 0xFF53647A
                : UNDERLINES[colorIndex(prefs(context), key - 2)];
            if (selected && liquid) {
                setBackgroundColor(android.graphics.Color.TRANSPARENT);
                return;
            }
            setBackground(frostedGlass(context, color, selected, dark, key == ALL && !liquid));
        }

        void setUnread(int unread) {
            String value = unread == 0 ? "" : unread > 99 ? "99+" : Integer.toString(unread);
            if (badge.equals(value)) return;
            badge = value;
            setContentDescription(unread == 0 ? getText() : getText() + ", " + unread + " tin nhắn chưa đọc");
            int inset = badge.isEmpty() ? dp(getContext(), LABEL_PADDING_DP) : dp(getContext(), 28) + 3;
            setPadding(inset, getPaddingTop(), inset, getPaddingBottom());
            invalidate();
        }

        void sparkle() {
            if (!android.animation.ValueAnimator.areAnimatorsEnabled()) return;
            sparkleStart = android.os.SystemClock.uptimeMillis();
            postInvalidateOnAnimation();
        }

        private void drawSparkles(android.graphics.Canvas canvas) {
            if (sparkleStart < 0) return;
            long elapsed = android.os.SystemClock.uptimeMillis() - sparkleStart;
            if (elapsed >= 3000) {
                sparkleStart = -1;
                return;
            }
            float available = getWidth() - (badge.isEmpty() ? 0 : dp(getContext(), 24));
            for (int index = 0; index < 3; index++) {
                float pulse = (float) (0.45 + 0.55 * Math.pow(Math.sin((elapsed + 130 * index) / 180.0), 2));
                float radius = dp(getContext(), index == 1 ? 6 : 4) * pulse;
                float x = available * (0.18f + 0.30f * index);
                float y = getHeight() * (index == 1 ? 0.77f : 0.23f);
                star.reset();
                for (int point = 0; point < 8; point++) {
                    double angle = point * Math.PI / 4;
                    float length = (point % 2 == 0) ? radius : radius * 0.35f;
                    float px = x + (float) Math.cos(angle) * length;
                    float py = y + (float) Math.sin(angle) * length;
                    if (point == 0) star.moveTo(px, py); else star.lineTo(px, py);
                }
                star.close();
                paint.setColor(index == 1 ? 0xFFFFC127 : 0xFFFFDA63);
                paint.setAlpha((int) (255 * pulse * Math.min(1f, (3000 - elapsed) / 240f)));
                canvas.drawPath(star, paint);
            }
            postInvalidateOnAnimation();
        }

        @Override protected void onDraw(android.graphics.Canvas canvas) {
            super.onDraw(canvas);
            int state = canvas.save();
            canvas.translate(getScrollX(), getScrollY());
            drawSparkles(canvas);
            if (badge.isEmpty()) {
                canvas.restoreToCount(state);
                return;
            }
            float radius = dp(getContext(), 9);
            float x = getWidth() - radius - dp(getContext(), 4) - 3, y = getHeight() / 2f;
            paint.setColor(0xFFD91F36);
            canvas.drawCircle(x, y, radius, paint);
            paint.setColor(0xFFFFFFFF);
            paint.setTextAlign(android.graphics.Paint.Align.CENTER);
            paint.setTextSize(dp(getContext(), badge.length() > 2 ? 8 : 10));
            canvas.drawText(badge, x, y - (paint.ascent() + paint.descent()) / 2, paint);
            canvas.restoreToCount(state);
        }
    }

    private static void rebindColors(Object screen) {
        if (screen == null) return;
        try {
            Object adapter = screen.getClass().getField("y2").get(screen);
            if (adapter != null) adapter.getClass().getMethod("s").invoke(adapter);
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
    }

    private static final java.util.WeakHashMap<View, java.lang.ref.WeakReference<android.graphics.drawable.Drawable>> MARKS =
        new java.util.WeakHashMap<>();

    public static void bindFolderColor(View row, Object model) {
        if (!enabledForProcess) return;
        java.lang.ref.WeakReference<android.graphics.drawable.Drawable> reference = MARKS.remove(row);
        android.graphics.drawable.Drawable previous = reference == null ? null : reference.get();
        if (previous != null) row.getOverlay().remove(previous);
        Object screen = messageScreen.get();
        if (screen == null || ACTIVE.getOrDefault(screen, -1) != ALL) return;
        String id = conversationId(model);
        if (id.isEmpty()) return;
        SharedPreferences prefs = prefs(row.getContext());
        int folder = assignedFolder(prefs, id);
        if (folder < 0) return;
        int color = UNDERLINES[colorIndex(prefs, folder)];
        android.graphics.drawable.Drawable mark = new android.graphics.drawable.Drawable() {
            final android.graphics.Paint paint = new android.graphics.Paint();
            @Override public void draw(android.graphics.Canvas canvas) {
                paint.setColor((color & 0x00FFFFFF) | 0x11000000);
                int state = canvas.save();
                canvas.clipRect(0, 0, row.getWidth(), row.getHeight());
                canvas.drawRect(0, 0, row.getWidth(), row.getHeight(), paint);
                paint.setColor(color);
                canvas.drawRect(0, 0, dp(row.getContext(), 3), row.getHeight(), paint);
                canvas.restoreToCount(state);
            }
            @Override public void setAlpha(int alpha) {}
            @Override public void setColorFilter(android.graphics.ColorFilter filter) {}
            @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
        };
        mark.setBounds(0, 0, Math.max(1, row.getWidth()), Math.max(1, row.getHeight()));
        row.getOverlay().add(mark);
        MARKS.put(row, new java.lang.ref.WeakReference<>(mark));
    }

    private static int[] unreadTotals(Object screen, java.util.Map<String, Integer> assignments)
            throws ReflectiveOperationException {
        int[] totals = new int[COUNT + 3];
        ClassLoader loader = screen.getClass().getClassLoader();
        Object unreadStore = Class.forName("war", false, loader).getMethod("b").invoke(null);
        java.util.Map<?, ?> unread = (java.util.Map<?, ?>) unreadStore.getClass().getField("e").get(unreadStore);
        if (unread.isEmpty()) return totals;

        Object manager = Class.forName("s76", false, loader).getMethod("a").invoke(null);
        java.lang.reflect.Method nativeRows = manager.getClass().getMethod("v", int.class);
        java.util.Map<String, Integer> groups = new java.util.HashMap<>(assignments);
        for (int nativeIndex = 0; nativeIndex < 2; nativeIndex++) {
            Object result = nativeRows.invoke(manager, nativeIndex);
            if (!(result instanceof List<?>)) continue;
            for (Object row : (List<?>) result) {
                String id = conversationId(row);
                if (!id.isEmpty()) groups.putIfAbsent(id, COUNT + nativeIndex);
            }
        }

        for (java.util.Map.Entry<?, ?> entry : unread.entrySet()) {
            if (!(entry.getValue() instanceof Integer)) continue;
            int count = (Integer) entry.getValue();
            if (count <= 0) continue;
            Integer tab = groups.get(entry.getKey());
            if (tab == null) continue;
            totals[tab] = (int) Math.min(Integer.MAX_VALUE, (long) totals[tab] + count);
            totals[COUNT + 2] = (int) Math.min(Integer.MAX_VALUE, (long) totals[COUNT + 2] + count);
        }
        return totals;
    }

    private static void addMatching(Object row, int active, java.util.Map<String, Integer> assignments,
                                    java.util.Map<String, Object> result) {
        String id = conversationId(row);
        if (assignments.getOrDefault(id, -1) == active) result.putIfAbsent(id, row);
    }

    private static String conversationId(Object row) {
        if (row == null || !row.getClass().getName().equals("r24")) return "";
        try {
            Object item = row.getClass().getField("f").get(row);
            if (item != null) {
                String key = (String) item.getClass().getField("b").get(item);
                if (key != null && !key.isEmpty()) return key;
            }
            String profile = (String) row.getClass().getMethod("e").invoke(row);
            return profile == null ? "" : profile;
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return "";
        }
    }
}