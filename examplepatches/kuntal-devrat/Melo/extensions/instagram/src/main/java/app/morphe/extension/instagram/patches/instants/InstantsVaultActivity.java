/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.instagram.patches.instants;

import static app.morphe.extension.instagram.utils.IgStr.str;

import android.app.Activity;
import android.app.Application;
import android.content.DialogInterface;
import android.content.res.ColorStateList;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.format.DateFormat;
import android.util.LruCache;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import android.window.OnBackInvokedDispatcher;

import androidx.annotation.RequiresApi;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.morphe.extension.crimera.PikoUtils;
import app.morphe.extension.instagram.constants.UI;
import app.morphe.extension.instagram.db.PikoInstantsDb;
import app.morphe.extension.instagram.db.PikoInstantsDb.SavedInstant;
import app.morphe.extension.instagram.patches.download.DownloadFileNameFormatter;
import app.morphe.extension.instagram.patches.download.DownloadUtils;
import app.morphe.extension.instagram.settings.ActivityHook;
import app.morphe.extension.instagram.settings.preference.widgets.InstagramPreferenceStyle;
import app.morphe.extension.instagram.settings.preference.widgets.InstagramSearchStyle;
import app.morphe.extension.instagram.utils.MediaUrls;
import app.morphe.extension.instagram.utils.Pref;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.ui.SelectionCheck;

/**
 * Displays Instants captured by {@link InstantsDownloadHook}, grouped by sender in a recycled
 * {@link ListView}.
 */
public final class InstantsVaultActivity {

    private static final ExecutorService IO = Executors.newSingleThreadExecutor();
    private static final Map<Activity, Controller> controllers = new WeakHashMap<>();
    static final int COLUMNS = 3;
    private static final long SEARCH_DEBOUNCE_MS = 150L;
    private static final long DOOMED_BATCH_MS = 300L;

    private InstantsVaultActivity() {}

    public static void setupOnActivity(Activity activity) {
        Controller controller = new Controller(activity);
        controllers.put(activity, controller);
        controller.setup();
        if (activity != null && activity.getApplication() != null) {
            activity.getApplication().registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override public void onActivityCreated(Activity a, Bundle b) {}
                @Override public void onActivityStarted(Activity a) {}
                @Override public void onActivityResumed(Activity a) {}
                @Override public void onActivityPaused(Activity a) {}
                @Override public void onActivityStopped(Activity a) {}
                @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
                @Override
                public void onActivityDestroyed(Activity a) {
                    if (a == activity) {
                        a.getApplication().unregisterActivityLifecycleCallbacks(this);
                        controller.onDestroy();
                        controllers.remove(activity);
                    }
                }
            });
        }
    }

    public static boolean handleBackPressed(Activity activity) {
        Controller controller = controllers.get(activity);
        if (controller == null || !controller.selectionMode) return false;
        controller.cancelSelection();
        return true;
    }

    static final class VaultRow {
        static final int TYPE_HEADER = 0;
        static final int TYPE_TILES = 1;

        final int type;
        final String header;
        final SavedInstant[] cells;
        final int count;

        private VaultRow(String header) {
            this.type = TYPE_HEADER;
            this.header = header;
            this.cells = null;
            this.count = 0;
        }

        private VaultRow(SavedInstant[] cells, int count) {
            this.type = TYPE_TILES;
            this.header = null;
            this.cells = cells;
            this.count = count;
        }

        static List<VaultRow> buildRows(List<SavedInstant> source, String fallbackUsername) {
            if (source == null || source.isEmpty()) return Collections.emptyList();
            Map<String, List<SavedInstant>> groups = new LinkedHashMap<>();
            for (SavedInstant row : source) {
                String userId = row.userId;
                String senderId = userId != null && !userId.isEmpty()
                        ? userId : "name:" + (row.username == null ? "" : row.username);
                List<SavedInstant> list = groups.get(senderId);
                if (list == null) {
                    list = new ArrayList<>();
                    groups.put(senderId, list);
                }
                list.add(row);
            }

            List<VaultRow> out = new ArrayList<>(groups.size() + (source.size() + COLUMNS - 1) / COLUMNS);
            for (List<SavedInstant> group : groups.values()) {
                String label = group.get(0).username;
                if (label == null || label.isEmpty()) label = fallbackUsername;
                out.add(new VaultRow(label));

                for (int i = 0; i < group.size(); i += COLUMNS) {
                    int count = Math.min(COLUMNS, group.size() - i);
                    SavedInstant[] cells = new SavedInstant[COLUMNS];
                    for (int j = 0; j < count; j++) {
                        cells[j] = group.get(i + j);
                    }
                    out.add(new VaultRow(cells, count));
                }
            }
            return out;
        }

        static int findAnchorPosition(List<VaultRow> nextRows, String anchorHeader,
                                      Set<String> anchorIds, int fallbackIndex) {
            if (nextRows == null || nextRows.isEmpty()) return 0;
            if (anchorHeader != null) {
                for (int i = 0; i < nextRows.size(); i++) {
                    VaultRow row = nextRows.get(i);
                    if (row.type == TYPE_HEADER && anchorHeader.equals(row.header)) return i;
                }
            }
            if (anchorIds != null && !anchorIds.isEmpty()) {
                for (int i = 0; i < nextRows.size(); i++) {
                    VaultRow row = nextRows.get(i);
                    if (row.type != TYPE_TILES) continue;
                    for (int j = 0; j < row.count; j++) {
                        SavedInstant cell = row.cells[j];
                        if (cell != null && anchorIds.contains(cell.mediaId)) return i;
                    }
                }
            }
            return Math.max(0, Math.min(fallbackIndex, nextRows.size() - 1));
        }
    }

    static List<SavedInstant> filterItems(List<SavedInstant> items, String normalizedQuery) {
        if (items == null || items.isEmpty()) return Collections.emptyList();
        if (normalizedQuery == null || normalizedQuery.isEmpty()) return new ArrayList<>(items);
        List<SavedInstant> out = new ArrayList<>();
        for (SavedInstant instant : items) {
            String username = instant.username;
            if (username != null && username.toLowerCase(Locale.ROOT).contains(normalizedQuery)) {
                out.add(instant);
            }
        }
        return out;
    }

    private static final class Controller {
        private final Activity activity;
        private final Handler ui = new Handler(Looper.getMainLooper());
        private final Set<String> selectedIds = new HashSet<>();
        /** Rows whose link came back dead, mapped to the failed URL so renewed rows aren't deleted. */
        private final Map<String, String> doomed = new HashMap<>();
        private final Runnable drainDoomed = this::forgetDoomed;
        private final Runnable applyPendingFilter = this::applyFilter;

        private List<SavedInstant> items = new ArrayList<>();
        private List<SavedInstant> displayedItems = Collections.emptyList();
        private List<VaultRow> rows = Collections.emptyList();
        private String filter = "";
        private String pendingFilter = "";
        private boolean loaded;
        private boolean destroyed;

        private FrameLayout content;
        private ListView listView;
        private TextView emptyView;
        private View noResultsView;
        private View loadingView;
        private VaultAdapter adapter;
        private EditText searchField;
        private View searchBar;
        private View backAction;
        private TextView toolbarTitle;
        private View selectAllAction;
        private SelectionCheck selectAllCheck;
        private View cancelSelectionAction;
        private Button deleteAction;
        private boolean selectionMode;
        private boolean selectionToolbarVisible;
        private float density;
        private int tileSize;
        private int gap;
        private ThumbLoader thumbs;

        private final View.OnLayoutChangeListener contentLayoutListener =
                (view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) ->
                        updateTileSize(right - left);

        Controller(Activity activity) {
            this.activity = activity;
        }

        private static final class HeaderHolder {
            final TextView title;

            HeaderHolder(TextView title) {
                this.title = title;
            }
        }

        private static final class TileSlot {
            final FrameLayout container;
            final ImageView image;
            final TextView unavailable;
            final TextView videoBadge;
            final SelectionCheck check;
            SavedInstant bound;

            TileSlot(FrameLayout container, ImageView image, TextView unavailable,
                     TextView videoBadge, SelectionCheck check) {
                this.container = container;
                this.image = image;
                this.unavailable = unavailable;
                this.videoBadge = videoBadge;
                this.check = check;
            }
        }

        private static final class RowHolder {
            final LinearLayout root;
            final TileSlot[] slots = new TileSlot[COLUMNS];

            RowHolder(LinearLayout root) {
                this.root = root;
            }
        }

        private final class VaultAdapter extends BaseAdapter {
            @Override
            public int getCount() {
                return rows.size();
            }

            @Override
            public VaultRow getItem(int position) {
                return rows.get(position);
            }

            @Override
            public long getItemId(int position) {
                return position;
            }

            @Override
            public int getViewTypeCount() {
                return 2;
            }

            @Override
            public int getItemViewType(int position) {
                return rows.get(position).type;
            }

            @Override
            public boolean isEnabled(int position) {
                return false;
            }

            @Override
            public boolean areAllItemsEnabled() {
                return false;
            }

            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                VaultRow row = rows.get(position);
                if (row.type == VaultRow.TYPE_HEADER) {
                    HeaderHolder holder;
                    if (convertView == null || !(convertView.getTag() instanceof HeaderHolder)) {
                        TextView tv = buildHeader();
                        holder = new HeaderHolder(tv);
                        tv.setTag(holder);
                        convertView = tv;
                    } else {
                        holder = (HeaderHolder) convertView.getTag();
                    }
                    holder.title.setText("@" + row.header);
                    return convertView;
                }

                RowHolder holder;
                if (convertView == null || !(convertView.getTag() instanceof RowHolder)) {
                    holder = buildRowHolder();
                    convertView = holder.root;
                    convertView.setTag(holder);
                } else {
                    holder = (RowHolder) convertView.getTag();
                }
                bindRow(holder, row);
                return convertView;
            }
        }

        void setup() {
            density = activity.getResources().getDisplayMetrics().density;
            gap = Math.max(1, dp(2));
            thumbs = new ThumbLoader();

            int screenW = activity.getResources().getDisplayMetrics().widthPixels;
            tileSize = Math.max(1, (screenW - gap * (COLUMNS + 1)) / COLUMNS);

            LinearLayout root = new LinearLayout(activity);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setBackgroundColor(InstagramPreferenceStyle.backgroundColor());
            InstagramPreferenceStyle.applySystemBarStyle(activity);
            root.addView(buildToolbar());

            searchBar = buildSearchField();
            searchBar.setVisibility(View.GONE);
            root.addView(searchBar);

            content = new FrameLayout(activity);
            content.addOnLayoutChangeListener(contentLayoutListener);

            adapter = new VaultAdapter();
            listView = new ListView(activity);
            listView.setDivider(null);
            listView.setDividerHeight(0);
            listView.setSelector(android.R.color.transparent);
            listView.setCacheColorHint(Color.TRANSPARENT);
            listView.setAdapter(adapter);
            listView.setVisibility(View.GONE);
            content.addView(listView, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

            emptyView = centeredMessage(str("piko_instants_vault_empty"));
            emptyView.setVisibility(View.GONE);
            content.addView(emptyView);

            noResultsView = InstagramSearchStyle.createNoResultsView(activity);
            noResultsView.setVisibility(View.GONE);
            content.addView(noResultsView);

            loadingView = buildLoadingView();
            content.addView(loadingView);

            root.addView(content, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));
            root.addView(buildDeleteAction());
            updateSelectionUi(false);

            root.setOnApplyWindowInsetsListener((v, insets) -> {
                v.setPadding(0, insets.getSystemWindowInsetTop(), 0,
                        insets.getSystemWindowInsetBottom());
                return insets;
            });

            boolean backRegistered = false;
            if (activity instanceof androidx.activity.ComponentActivity) {
                try {
                    ((androidx.activity.ComponentActivity) activity).getOnBackPressedDispatcher().addCallback(
                            (androidx.lifecycle.LifecycleOwner) activity,
                            new androidx.activity.OnBackPressedCallback(true) {
                                @Override
                                public void handleOnBackPressed() {
                                    handleBack();
                                }
                            }
                    );
                    backRegistered = true;
                } catch (Throwable ignored) {
                }
            }

            if (!backRegistered && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Api33BackHelper.register(activity, this::handleBack);
            }

            activity.setContentView(root);
            loadInitial();
        }

        private void loadInitial() {
            IO.execute(() -> {
                PikoInstantsDb db = PikoInstantsDb.getInstance(activity);
                db.purgeExpired();
                db.deduplicate();
                List<SavedInstant> loadedItems = db.getAll();
                pruneThumbCache(loadedItems);
                ui.post(() -> {
                    if (isGone()) return;
                    loaded = true;
                    items = new ArrayList<>(loadedItems);
                    refreshList(false);
                });
            });
        }

        private boolean isGone() {
            return destroyed || activity.isFinishing() || activity.isDestroyed();
        }

        void onDestroy() {
            destroyed = true;
            ui.removeCallbacksAndMessages(null);
            if (content != null) content.removeOnLayoutChangeListener(contentLayoutListener);
            if (thumbs != null) {
                thumbs.shutdown();
                thumbs = null;
            }
        }

        private View buildLoadingView() {
            FrameLayout wrap = new FrameLayout(activity);
            ProgressBar progress = new ProgressBar(activity);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT);
            lp.gravity = Gravity.CENTER;
            wrap.addView(progress, lp);
            wrap.setLayoutParams(new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
            return wrap;
        }

        private View buildSearchField() {
            LinearLayout bar = new LinearLayout(activity);
            bar.setGravity(Gravity.CENTER_VERTICAL);
            bar.setLayoutDirection(View.LAYOUT_DIRECTION_LOCALE);
            GradientDrawable background = new GradientDrawable();
            background.setColor(InstagramPreferenceStyle.searchBackgroundColor());
            background.setCornerRadius(dp(12));
            bar.setBackground(background);
            ImageView icon = new ImageView(activity);
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            icon.setPadding(dp(11), dp(14), dp(11), dp(14));
            UI.setThemedIcon(icon, UI.DRAWABLE_SEARCH, "igds_color_secondary_text");
            icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            bar.addView(icon, new LinearLayout.LayoutParams(dp(42), dp(48)));
            EditText search = new EditText(activity);
            searchField = search;
            search.setSingleLine(true);
            search.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
            search.setHint(str("piko_search_username"));
            search.setHintTextColor(themed("igds_color_secondary_text", 0xFFB0B0B0));
            search.setTextColor(themed("igds_color_primary_text", 0xFFFFFFFF));
            search.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            search.setBackgroundColor(Color.TRANSPARENT);
            search.setPaddingRelative(0, dp(10), dp(14), dp(10));
            search.setTextDirection(View.TEXT_DIRECTION_LOCALE);
            search.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
            InstagramSearchStyle.applyInputStyle(search);
            bar.addView(search, new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1));

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(dp(12), 0, dp(12), dp(8));
            bar.setLayoutParams(lp);

            search.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
                @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
                @Override public void afterTextChanged(Editable s) {
                    InstagramSearchStyle.removeBackgroundSpans(s);
                    if (selectionMode) cancelSelection();
                    pendingFilter = s.toString().trim().toLowerCase(Locale.ROOT);
                    ui.removeCallbacks(applyPendingFilter);
                    if (pendingFilter.isEmpty()) {
                        applyFilter();
                    } else {
                        ui.postDelayed(applyPendingFilter, SEARCH_DEBOUNCE_MS);
                    }
                }
            });
            return bar;
        }

        private void applyFilter() {
            if (isGone() || pendingFilter.equals(filter)) return;
            filter = pendingFilter;
            refreshList(true);
        }

        private void refreshList(boolean resetScroll) {
            if (!loaded) return;
            if (loadingView != null) loadingView.setVisibility(View.GONE);
            if (searchBar != null) searchBar.setVisibility(items.isEmpty() ? View.GONE : View.VISIBLE);
            if (items.isEmpty()) selectionMode = false;

            int anchorIndex = -1;
            int anchorOffset = 0;
            String anchorHeader = null;
            Set<String> anchorIds = null;
            if (!resetScroll && listView.getVisibility() == View.VISIBLE
                    && listView.getChildCount() > 0 && !rows.isEmpty()) {
                anchorIndex = listView.getFirstVisiblePosition();
                anchorOffset = listView.getChildAt(0).getTop();
                if (anchorIndex >= 0 && anchorIndex < rows.size()) {
                    VaultRow anchorRow = rows.get(anchorIndex);
                    if (anchorRow.type == VaultRow.TYPE_HEADER) {
                        anchorHeader = anchorRow.header;
                    } else if (anchorRow.type == VaultRow.TYPE_TILES) {
                        anchorIds = new HashSet<>();
                        for (int i = 0; i < anchorRow.count; i++) {
                            if (anchorRow.cells[i] != null && anchorRow.cells[i].mediaId != null) {
                                anchorIds.add(anchorRow.cells[i].mediaId);
                            }
                        }
                    }
                }
            }

            displayedItems = filterItems(items, filter);
            Set<String> visibleIds = new HashSet<>();
            for (SavedInstant instant : displayedItems) visibleIds.add(instant.mediaId);
            selectedIds.retainAll(visibleIds);
            rows = VaultRow.buildRows(displayedItems, str("piko_someone"));

            if (displayedItems.isEmpty()) {
                listView.setVisibility(View.GONE);
                emptyView.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
                noResultsView.setVisibility(items.isEmpty() ? View.GONE : View.VISIBLE);
            } else {
                emptyView.setVisibility(View.GONE);
                noResultsView.setVisibility(View.GONE);
                listView.setVisibility(View.VISIBLE);
            }
            adapter.notifyDataSetChanged();
            if (!displayedItems.isEmpty()) {
                if (resetScroll) {
                    listView.setSelectionFromTop(0, 0);
                } else if (anchorIndex >= 0) {
                    int nextPos = VaultRow.findAnchorPosition(rows, anchorHeader, anchorIds, anchorIndex);
                    listView.setSelectionFromTop(nextPos, anchorOffset);
                }
            }
            updateSelectionUi(false);
        }

        private void updateTileSize(int width) {
            int availableWidth = width - content.getPaddingLeft() - content.getPaddingRight();
            int size = (availableWidth - gap * (COLUMNS + 1)) / COLUMNS;
            if (size <= 0 || size == tileSize) return;
            tileSize = size;
            if (adapter != null) adapter.notifyDataSetChanged();
        }

        private void pruneThumbCache(List<SavedInstant> activeItems) {
            File dir = new File(activity.getCacheDir(), "instants_thumbs");
            if (!dir.isDirectory()) return;
            Set<String> activeIds = new HashSet<>();
            for (SavedInstant instant : activeItems) activeIds.add(instant.mediaId);
            File[] files = dir.listFiles();
            if (files == null) return;
            for (File f : files) {
                String name = f.getName();
                if (!name.endsWith(".jpg")) continue;
                String id = name.substring(0, name.length() - 4);
                if (!activeIds.contains(id)) f.delete();
            }
        }

        private File cacheFile(String mediaId) {
            if (mediaId == null || mediaId.isEmpty()) return null;
            return new File(new File(activity.getCacheDir(), "instants_thumbs"), mediaId + ".jpg");
        }

        private void forgetLater(String mediaId, String failedUrl) {
            doomed.put(mediaId, failedUrl);
            ui.removeCallbacks(drainDoomed);
            ui.postDelayed(drainDoomed, DOOMED_BATCH_MS);
        }

        private void forgetDoomed() {
            if (doomed.isEmpty() || isGone()) return;
            Map<String, String> batch = new HashMap<>(doomed);
            doomed.clear();
            IO.execute(() -> {
                PikoInstantsDb db = PikoInstantsDb.getInstance(activity);
                Set<String> removed = new HashSet<>();
                for (Map.Entry<String, String> entry : batch.entrySet()) {
                    String id = entry.getKey();
                    if (db.deleteIfThumbUrlMatches(id, entry.getValue())) {
                        File f = cacheFile(id);
                        if (f != null) f.delete();
                        removed.add(id);
                    }
                }
                if (removed.isEmpty()) return;
                ui.post(() -> {
                    if (isGone()) return;
                    boolean changed = false;
                    for (int i = items.size() - 1; i >= 0; i--) {
                        String id = items.get(i).mediaId;
                        if (removed.contains(id)) {
                            items.remove(i);
                            selectedIds.remove(id);
                            changed = true;
                        }
                    }
                    if (changed) refreshList(false);
                });
            });
        }

        private TextView centeredMessage(CharSequence text) {
            TextView tv = new TextView(activity);
            tv.setText(text);
            tv.setTextColor(themed("igds_color_secondary_text", 0xFFB0B0B0));
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            tv.setGravity(Gravity.CENTER);
            tv.setPadding(dp(24), dp(24), dp(24), dp(24));
            tv.setLayoutParams(new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
            return tv;
        }

        private TextView buildHeader() {
            TextView h = new TextView(activity);
            h.setTextColor(themed("igds_color_secondary_text", 0xFFB0B0B0));
            h.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            h.setTypeface(null, android.graphics.Typeface.BOLD);
            h.setPadding(dp(12), dp(16), dp(12), dp(6));
            return h;
        }

        private RowHolder buildRowHolder() {
            LinearLayout rowLayout = new LinearLayout(activity);
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);
            rowLayout.setPadding(gap, gap, 0, 0);
            RowHolder holder = new RowHolder(rowLayout);
            for (int i = 0; i < COLUMNS; i++) {
                TileSlot slot = buildTileSlot();
                holder.slots[i] = slot;
                rowLayout.addView(slot.container);
            }
            return holder;
        }

        private TileSlot buildTileSlot() {
            FrameLayout tile = new FrameLayout(activity);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(tileSize, tileSize);
            lp.rightMargin = gap;
            tile.setLayoutParams(lp);
            tile.setBackgroundColor(themed("igds_color_secondary_background", 0xFF262626));

            ImageView image = new ImageView(activity);
            image.setScaleType(ImageView.ScaleType.CENTER_CROP);
            tile.addView(image, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

            TextView unavailable = new TextView(activity);
            unavailable.setText("✕");
            unavailable.setTextColor(0xFF888888);
            unavailable.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
            unavailable.setGravity(Gravity.CENTER);
            unavailable.setVisibility(View.GONE);
            tile.addView(unavailable, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

            TextView badge = new TextView(activity);
            badge.setText("▶");
            badge.setTextColor(0xFFFFFFFF);
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            badge.setPadding(dp(4), 0, dp(4), 0);
            badge.setBackgroundColor(0x99000000);
            badge.setVisibility(View.GONE);
            FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT);
            blp.gravity = Gravity.BOTTOM | Gravity.END;
            blp.setMargins(0, 0, dp(4), dp(4));
            tile.addView(badge, blp);

            SelectionCheck check = new SelectionCheck(
                    InstagramPreferenceStyle.dialogContext(activity), selectionControlDrawable());
            check.setScaleType(ImageView.ScaleType.FIT_CENTER);
            check.setImageTintList(ColorStateList.valueOf(Color.WHITE));
            FrameLayout.LayoutParams checkParams = new FrameLayout.LayoutParams(dp(32), dp(32));
            checkParams.gravity = Gravity.TOP | Gravity.START;
            checkParams.setMargins(dp(4), dp(4), dp(4), dp(4));
            tile.addView(check, checkParams);

            TileSlot slot = new TileSlot(tile, image, unavailable, badge, check);
            bindSelectionAccessibility(tile, check);
            tile.setOnClickListener(v -> {
                SavedInstant row = slot.bound;
                if (row == null) return;
                if (selectionMode) {
                    if (!selectedIds.remove(row.mediaId)) selectedIds.add(row.mediaId);
                    updateSelectionUi(true);
                } else {
                    showOptions(row);
                }
            });
            tile.setOnLongClickListener(v -> {
                SavedInstant row = slot.bound;
                if (row == null) return false;
                selectionMode = true;
                if (searchField != null) {
                    searchField.clearFocus();
                    InputMethodManager keyboard = (InputMethodManager)
                            activity.getSystemService(Activity.INPUT_METHOD_SERVICE);
                    if (keyboard != null) keyboard.hideSoftInputFromWindow(searchField.getWindowToken(), 0);
                }
                selectedIds.add(row.mediaId);
                updateSelectionUi(true);
                return true;
            });
            return slot;
        }

        private void bindRow(RowHolder holder, VaultRow row) {
            for (int i = 0; i < COLUMNS; i++) {
                TileSlot slot = holder.slots[i];
                LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) slot.container.getLayoutParams();
                if (lp.width != tileSize || lp.height != tileSize) {
                    lp.width = tileSize;
                    lp.height = tileSize;
                    slot.container.setLayoutParams(lp);
                }
                if (i >= row.count) {
                    slot.bound = null;
                    slot.container.setVisibility(View.INVISIBLE);
                    slot.image.setImageBitmap(null);
                    slot.image.setTag(null);
                    slot.unavailable.setVisibility(View.GONE);
                    slot.videoBadge.setVisibility(View.GONE);
                    slot.check.setVisibility(View.GONE);
                    slot.container.setActivated(false);
                    continue;
                }

                SavedInstant instant = row.cells[i];
                slot.bound = instant;
                slot.container.setVisibility(View.VISIBLE);
                slot.unavailable.setVisibility(View.GONE);
                slot.videoBadge.setVisibility("1".equals(instant.videoFlag) ? View.VISIBLE : View.GONE);

                boolean checked = selectedIds.contains(instant.mediaId);
                slot.check.setVisibility(selectionMode ? View.VISIBLE : View.GONE);
                slot.check.setChecked(checked);
                slot.container.setActivated(checked);

                String thumbUrl = (instant.imageUrl != null && !instant.imageUrl.isEmpty())
                        ? instant.imageUrl : urlOf(instant);
                if (thumbs != null) {
                    thumbs.load(thumbUrl, instant.mediaId, slot.image, dead -> {
                        if (isGone() || slot.bound != instant) return;
                        boolean hasValidVideo = "1".equals(instant.videoFlag)
                                && instant.videoUrl != null && !instant.videoUrl.isEmpty()
                                && !MediaUrls.isExpired(instant.videoUrl);
                        if (dead && !hasValidVideo) forgetLater(instant.mediaId, thumbUrl);
                        else slot.unavailable.setVisibility(View.VISIBLE);
                    });
                }
            }
        }

        private LinearLayout buildToolbar() {
            LinearLayout bar = new LinearLayout(activity);
            bar.setBackgroundColor(InstagramPreferenceStyle.backgroundColor());

            ImageView back = new ImageView(activity);
            UI.setThemedIcon(back, UI.DRAWABLE_ARROW_BACK);
            back.setOnClickListener(v -> handleBack());
            backAction = back;

            TextView title = new TextView(activity);
            toolbarTitle = title;
            title.setText(str("piko_view_saved_instants"));
            title.setTextColor(InstagramPreferenceStyle.primaryTextColor());
            InstagramPreferenceStyle.applyToolbarLayout(activity, bar, back, title, false);
            bar.addView(back);
            LinearLayout selectAll = new LinearLayout(activity);
            selectAll.setOrientation(LinearLayout.VERTICAL);
            selectAll.setGravity(Gravity.CENTER);
            selectAll.setContentDescription(str("piko_all"));
            selectAllCheck = new SelectionCheck(
                    InstagramPreferenceStyle.dialogContext(activity), selectionControlDrawable());
            selectAllCheck.setImageTintList(ColorStateList.valueOf(InstagramPreferenceStyle.primaryTextColor()));
            selectAll.addView(selectAllCheck, new LinearLayout.LayoutParams(dp(48), dp(48)));
            TextView allLabel = new TextView(activity);
            allLabel.setText(str("piko_all"));
            allLabel.setTextColor(InstagramPreferenceStyle.primaryTextColor());
            allLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            labelParams.topMargin = -dp(10);
            selectAll.addView(allLabel, labelParams);
            selectAll.setOnClickListener(v -> toggleAll());
            bindSelectionAccessibility(selectAll, selectAllCheck);
            selectAllAction = selectAll;
            bar.addView(selectAll);
            bar.addView(title);
            TextView cancel = new TextView(activity);
            cancel.setText(str("piko_cancel"));
            cancel.setTextColor(InstagramPreferenceStyle.primaryTextColor());
            cancel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            cancel.setGravity(Gravity.CENTER);
            cancel.setMinWidth(dp(48));
            cancel.setPadding(dp(8), 0, dp(8), 0);
            cancel.setOnClickListener(v -> cancelSelection());
            cancelSelectionAction = cancel;
            bar.addView(cancel, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, dp(48)));
            bar.setBaselineAligned(false);
            return bar;
        }

        private View buildDeleteAction() {
            deleteAction = new Button(activity);
            deleteAction.setText(str("piko_delete"));
            deleteAction.setAllCaps(false);
            deleteAction.setTextColor(themed("igds_color_error_or_destructive", 0xFFFF5C5C));
            deleteAction.setBackgroundTintList(null);
            GradientDrawable background = new GradientDrawable();
            background.setColor(InstagramPreferenceStyle.pressedBackgroundColor());
            background.setCornerRadius(dp(24));
            deleteAction.setBackground(new RippleDrawable(ColorStateList.valueOf(
                    InstagramPreferenceStyle.secondaryTextColor() & 0x00ffffff | 0x24000000),
                    background, null));
            deleteAction.setStateListAnimator(null);
            deleteAction.setElevation(0);
            deleteAction.setMinHeight(dp(48));
            deleteAction.setMinimumHeight(dp(48));
            deleteAction.setOnClickListener(v -> confirmDeleteSelected());
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            params.setMargins(dp(16), dp(8), dp(16), dp(12));
            deleteAction.setLayoutParams(params);
            return deleteAction;
        }

        private void handleBack() {
            if (selectionMode) cancelSelection();
            else activity.finish();
        }

        private void cancelSelection() {
            if (!selectionMode && selectedIds.isEmpty()) return;
            selectionMode = false;
            selectedIds.clear();
            updateSelectionUi(true);
        }

        private void toggleAll() {
            boolean allSelected = !displayedItems.isEmpty() && selectedIds.size() == displayedItems.size();
            selectedIds.clear();
            if (!allSelected) {
                for (SavedInstant row : displayedItems) selectedIds.add(row.mediaId);
            }
            updateSelectionUi(true);
        }

        private void updateSelectionUi(boolean notifyRows) {
            if (selectionToolbarVisible != selectionMode) {
                LinearLayout toolbar = (LinearLayout) toolbarTitle.getParent();
                if (selectionMode) {
                    toolbar.setGravity(Gravity.TOP);
                    toolbar.setPadding(dp(16), toolbar.getPaddingTop(), dp(16), toolbar.getPaddingBottom());
                    toolbar.setMinimumHeight(dp(70));
                    toolbar.getLayoutParams().height = LinearLayout.LayoutParams.WRAP_CONTENT;
                    toolbar.requestLayout();
                    LinearLayout.LayoutParams titleParams =
                            (LinearLayout.LayoutParams) toolbarTitle.getLayoutParams();
                    titleParams.height = dp(48);
                    titleParams.gravity = Gravity.TOP;
                    titleParams.leftMargin = dp(10);
                    toolbarTitle.setGravity(Gravity.CENTER_VERTICAL);
                    toolbarTitle.setLayoutParams(titleParams);
                } else {
                    toolbar.setMinimumHeight(0);
                    InstagramPreferenceStyle.applyToolbarLayout(
                            activity, toolbar, (ImageView) backAction, toolbarTitle, false);
                }
                selectionToolbarVisible = selectionMode;
            }
            toolbarTitle.setText(selectionMode
                    ? String.format(Locale.getDefault(), str("piko_selected_count"), selectedIds.size())
                    : str("piko_view_saved_instants"));
            backAction.setVisibility(selectionMode ? View.GONE : View.VISIBLE);
            selectAllAction.setVisibility(selectionMode ? View.VISIBLE : View.GONE);
            selectAllCheck.setChecked(!displayedItems.isEmpty() && selectedIds.size() == displayedItems.size());
            cancelSelectionAction.setVisibility(selectionMode ? View.VISIBLE : View.GONE);
            deleteAction.setVisibility(selectionMode ? View.VISIBLE : View.GONE);
            deleteAction.setEnabled(!selectedIds.isEmpty());
            deleteAction.setAlpha(selectedIds.isEmpty() ? 0.5f : 1f);
            if (notifyRows && adapter != null) {
                adapter.notifyDataSetChanged();
            }
        }

        private Drawable selectionControlDrawable() {
            TypedArray attributes = InstagramPreferenceStyle.dialogContext(activity)
                    .obtainStyledAttributes(new int[]{android.R.attr.listChoiceIndicatorMultiple});
            try {
                return attributes.getDrawable(0);
            } finally {
                attributes.recycle();
            }
        }

        private void bindSelectionAccessibility(View view, SelectionCheck check) {
            view.setAccessibilityDelegate(new View.AccessibilityDelegate() {
                @Override
                public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                    super.onInitializeAccessibilityNodeInfo(host, info);
                    if (selectionMode) info.setClassName("android.widget.CheckBox");
                    info.setCheckable(selectionMode);
                    info.setChecked(selectionMode && check.isChecked());
                }
            });
        }

        private void confirmDeleteSelected() {
            List<String> ids = new ArrayList<>(selectedIds);
            if (ids.isEmpty()) return;
            confirm(String.format(Locale.getDefault(), str("piko_instants_delete_selected_confirm"), ids.size()),
                    str("piko_delete"), () -> {
                        Set<String> idSet = new HashSet<>(ids);
                        for (int i = items.size() - 1; i >= 0; i--) {
                            if (idSet.contains(items.get(i).mediaId)) items.remove(i);
                        }
                        selectionMode = false;
                        selectedIds.clear();
                        refreshList(false);
                        IO.execute(() -> {
                            PikoInstantsDb db = PikoInstantsDb.getInstance(activity);
                            for (String id : ids) {
                                db.delete(id);
                                File f = cacheFile(id);
                                if (f != null) f.delete();
                            }
                        });
                    });
        }

        /** The dialog keeps its default title if the capture time is nonpositive or cannot be formatted. */
        private CharSequence savedOn(SavedInstant row) {
            try {
                long ts = Long.parseLong(row.capturedAtMillis);
                if (ts <= 0) return null;
                Locale locale = activity.getResources().getConfiguration().getLocales().get(0);
                String skeleton = DateFormat.is24HourFormat(activity) ? "yMMMdHm" : "yMMMdhm";
                return str("piko_saved_on") + " " + new SimpleDateFormat(
                        DateFormat.getBestDateTimePattern(locale, skeleton), locale).format(new Date(ts));
            } catch (Exception e) {
                return null;
            }
        }

        private static String urlOf(SavedInstant row) {
            boolean isVideo = "1".equals(row.videoFlag);
            String video = row.videoUrl;
            String image = row.imageUrl;
            if (isVideo && video != null && !video.isEmpty()) return video;
            return image;
        }

        private void showOptions(SavedInstant row) {
            String url = urlOf(row);
            if (url == null || !url.startsWith("http")) {
                Toast.makeText(activity, str("piko_instants_link_unavailable"), Toast.LENGTH_SHORT).show();
                return;
            }
            boolean isVideo = "1".equals(row.videoFlag);
            boolean opensVideo = isVideo && row.videoUrl != null && !row.videoUrl.isEmpty();
            CharSequence[] options = new CharSequence[] {
                    str("piko_download_current_media"),
                    opensVideo ? str("piko_open_video_externally") : str("piko_open_image_externally"),
                    str("piko_copy_media_link"),
            };
            DialogInterface.OnClickListener onPick = (d, which) -> {
                try {
                    if (which == 0) {
                        long clickedAtMillis = System.currentTimeMillis();
                        download(row, url, opensVideo, clickedAtMillis);
                    } else if (which == 2) {
                        Utils.setClipboard(MediaUrls.forViewing(url));
                        Utils.showToastShort(str("piko_copied_media_link"));
                    } else {
                        ActivityHook.openMediaExternally(activity, url, opensVideo);
                    }
                } catch (Exception e) {
                    PikoUtils.logger(e);
                }
            };

            CharSequence saved = savedOn(row);
            new android.app.AlertDialog.Builder(InstagramPreferenceStyle.dialogContext(activity))
                    .setTitle(saved == null ? str("piko_download_options") : saved)
                    .setItems(options, onPick)
                    .show();
        }

        private void download(SavedInstant row, String url, boolean isVideo, long clickedAtMillis) throws Exception {
            long timestampMillis = clickedAtMillis;
            try {
                long takenAtMillis = Long.parseLong(row.takenAtMillis);
                if (takenAtMillis > 0) timestampMillis = takenAtMillis;
            } catch (NumberFormatException ignored) {
                // When the posting time is unavailable, use the click time, not the vault capture time.
            }
            DownloadFileNameFormatter.Values values = new DownloadFileNameFormatter.Values(
                    row.username, row.mediaId, row.shortcode, timestampMillis, clickedAtMillis,
                    isVideo ? "video" : "image", "instant", null, 0, ""
            );
            String fileName = DownloadFileNameFormatter.format(
                    Pref.downloadFileNameTemplate(), values, isVideo ? ".mp4" : ".jpg", ZoneId.systemDefault()
            );
            DownloadUtils.downloadMediaUrl(activity, url, DownloadUtils.getSubfolderName(row.username), fileName);
        }

        private void confirm(CharSequence message, String positiveText, Runnable onConfirm) {
            new android.app.AlertDialog.Builder(InstagramPreferenceStyle.dialogContext(activity))
                    .setMessage(message)
                    .setPositiveButton(positiveText, (d, w) -> onConfirm.run())
                    .setNegativeButton(str("piko_cancel"), null)
                    .show();
        }

        private int dp(int v) {
            return (int) (v * density);
        }

        private static int themed(String attr, int fallback) {
            try {
                return UI.getThemedColour(attr);
            } catch (Throwable t) {
                return fallback;
            }
        }

        private interface OnLoadFailed {
            void onFailed(boolean dead);
        }

        private final class ThumbLoader {
            private final ExecutorService pool = Executors.newFixedThreadPool(3);
            private final Handler main = new Handler(Looper.getMainLooper());
            private final LruCache<String, Bitmap> cache =
                    new LruCache<String, Bitmap>((int) (Runtime.getRuntime().maxMemory() / 8192)) {
                        @Override protected int sizeOf(String key, Bitmap b) {
                            return b.getByteCount() / 1024;
                        }
                    };

            void shutdown() {
                pool.shutdownNow();
                cache.evictAll();
            }

            Bitmap cached(String url) {
                return url == null ? null : cache.get(url);
            }

            private boolean stillBound(String url, ImageView view) {
                return url != null ? url.equals(view.getTag()) : view.getTag() == null;
            }

            void load(String url, String mediaId, ImageView view, OnLoadFailed onFailed) {
                view.setImageBitmap(null);
                view.setTag(url);

                Bitmap cached = cached(url);
                if (cached != null) {
                    view.setImageBitmap(cached);
                    return;
                }
                pool.execute(() -> {
                    if (!stillBound(url, view)) return;
                    Bitmap disk = readCached(mediaId);
                    if (disk != null) {
                        if (url != null) cache.put(url, disk);
                        main.post(() -> {
                            if (stillBound(url, view)) view.setImageBitmap(disk);
                        });
                        return;
                    }
                    if (!stillBound(url, view)) return;
                    if (url == null || !url.startsWith("http")) {
                        main.post(() -> {
                            if (stillBound(url, view)) onFailed.onFailed(true);
                        });
                        return;
                    }
                    boolean[] dead = new boolean[1];
                    Bitmap bmp = fetch(url, dead, mediaId);
                    if (bmp == null) {
                        main.post(() -> {
                            if (stillBound(url, view)) onFailed.onFailed(dead[0]);
                        });
                        return;
                    }
                    cache.put(url, bmp);
                    main.post(() -> {
                        if (stillBound(url, view)) view.setImageBitmap(bmp);
                    });
                });
            }

            private Bitmap readCached(String mediaId) {
                try {
                    File f = cacheFile(mediaId);
                    if (f == null || !f.isFile()) return null;
                    String path = f.getAbsolutePath();

                    BitmapFactory.Options o = new BitmapFactory.Options();
                    o.inJustDecodeBounds = true;
                    BitmapFactory.decodeFile(path, o);
                    o.inSampleSize = sampleSize(o.outWidth, o.outHeight, tileSize);
                    o.inJustDecodeBounds = false;
                    return BitmapFactory.decodeFile(path, o);
                } catch (Throwable t) {
                    return null;
                }
            }

            private void writeCached(String mediaId, Bitmap bmp) {
                try {
                    File f = cacheFile(mediaId);
                    if (f == null) return;
                    File dir = f.getParentFile();
                    if (dir != null && !dir.isDirectory() && !dir.mkdirs()) return;
                    try (FileOutputStream out = new FileOutputStream(f)) {
                        bmp.compress(Bitmap.CompressFormat.JPEG, 80, out);
                    }
                } catch (Throwable t) {
                }
            }

            private Bitmap fetch(String url, boolean[] dead, String mediaId) {
                HttpURLConnection conn = null;
                try {
                    conn = (HttpURLConnection) new URL(url).openConnection();
                    conn.setConnectTimeout(10000);
                    conn.setReadTimeout(15000);
                    conn.setInstanceFollowRedirects(true);

                    int code = conn.getResponseCode();
                    if (code != HttpURLConnection.HTTP_OK) {
                        dead[0] = code == HttpURLConnection.HTTP_FORBIDDEN
                                || code == HttpURLConnection.HTTP_NOT_FOUND
                                || code == HttpURLConnection.HTTP_GONE;
                        return null;
                    }
                    try (InputStream in = new BufferedInputStream(conn.getInputStream())) {
                        ByteArrayOutputStream bos = new ByteArrayOutputStream();
                        byte[] buf = new byte[8192];
                        int n;
                        while ((n = in.read(buf)) != -1) bos.write(buf, 0, n);
                        byte[] data = bos.toByteArray();

                        BitmapFactory.Options o = new BitmapFactory.Options();
                        o.inJustDecodeBounds = true;
                        BitmapFactory.decodeByteArray(data, 0, data.length, o);
                        o.inSampleSize = sampleSize(o.outWidth, o.outHeight, tileSize);
                        o.inJustDecodeBounds = false;
                        Bitmap bmp = BitmapFactory.decodeByteArray(data, 0, data.length, o);
                        if (bmp != null) writeCached(mediaId, bmp);
                        return bmp;
                    }
                } catch (Throwable t) {
                    return null;
                } finally {
                    if (conn != null) conn.disconnect();
                }
            }

            private int sampleSize(int w, int h, int reqPx) {
                int sample = 1;
                if (reqPx <= 0) return 1;
                while (w / sample > reqPx || h / sample > reqPx) sample *= 2;
                return sample;
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private static class Api33BackHelper {
        static void register(Activity activity, Runnable onBack) {
            try {
                activity.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                        OnBackInvokedDispatcher.PRIORITY_DEFAULT,
                        onBack::run
                );
            } catch (Throwable ignored) {
            }
        }
    }
}
