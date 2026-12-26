package app.tubestream.extension.stremio;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DownloadManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletionService;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Compact, minimal TubeStream (Stremio/Nuvio-style) Activity matching the web preview.
 * Dynamically inherits YouTube's active theme (Morphe custom hex, AMOLED, Material You)
 * via HostUiBridge. Zero external JSON or image library dependencies.
 */
public final class StremioActivity extends Activity {
    private static final int REQ_EXPORT_BACKUP = 4101;
    private static final int REQ_IMPORT_BACKUP = 4102;
    private static final int REQ_IMPORT_COLLECTIONS = 4103;
    private String homeHeroRowKey = "";
    private boolean draggingRow;
    private static final int MAX_BACKUP_BYTES = 4 * 1024 * 1024;
    private static final int HOME_INITIAL_CATALOGS = 6;
    private static final int HOME_BATCH_CATALOGS = 5;
    private static final String[] DISCOVER_GENRES = {
        "All", "Action", "Adventure", "Animation", "Comedy", "Crime",
        "Documentary", "Drama", "Fantasy", "Horror", "Mystery", "Sci-Fi", "Thriller"
    };

    private final ExecutorService executor = Executors.newFixedThreadPool(3);
    private final ExecutorService catalogExecutor = Executors.newFixedThreadPool(3);
    private final ExecutorService tapExecutor = Executors.newFixedThreadPool(2);
    private final ExecutorService tapFanoutPool = Executors.newFixedThreadPool(4);
    private final ExecutorService streamExecutor = Executors.newFixedThreadPool(2);
    private final ExecutorService streamFanoutPool = Executors.newCachedThreadPool();
    private final ExecutorService searchExecutor = Executors.newSingleThreadExecutor();
    private final ExecutorService searchFanoutPool = Executors.newFixedThreadPool(6);
    private final ExecutorService manifestPool = Executors.newFixedThreadPool(4);
    private final Handler main = new Handler(Looper.getMainLooper());
    private StremioClient client;

    private AddonStore addonStore;
    private LibraryStore libraryStore;

    private int bgColor;
    private int surfaceColor;
    private int surface2Color;
    private int textPrimary;
    private int textSecondary;
    private int dividerColor;
    private int accentColor;
    private boolean darkMode;
    private float density = 1f;
    private volatile String cachedStorageSummary = "";
    private volatile String cachedPosterStats = "";
    private volatile String cachedCatalogStats = "";

    private final List<LoadedAddon> addons = new java.util.concurrent.CopyOnWriteArrayList<>();
    private final List<LibraryStore.AddonCollectionGroup> addonCollectionGroups = new java.util.concurrent.CopyOnWriteArrayList<>();
    private final List<HomeRow> homePendingRows = new ArrayList<>();
    private LinearLayout homeCatalogsSlot;
    private TextView homeLoadMoreBtn;
    private boolean homeAppendingBatch = false;
    private ScrollView mainScroll;
    private final Map<String, Integer> scrollMemory = new HashMap<>();
    private final Map<String, Integer> shelfScrollMemory = new HashMap<>();
    private String renderedKey;
    private boolean userTouchedScroll;
    private final List<JSONObject> heroItems = new ArrayList<>();
    private int heroIndex = 0;

    private String activeTab = "home";
    /** null = the settings category list. */
    private String settingsPage = null;
    private String discoverType = "all";
    private String discoverGenre = "All";
    private String discoverSort = "featured";
    private int discoverCatalogIdx = 0;
    private String lastSearchQuery = "";
    private LibraryStore.AddonCollectionFolder activeAddonCollection = null;
    private DetailsPageState activeDetails = null;
    private int detailsGeneration = 0;
    private final List<Future<?>> activeDetailsFutures = new ArrayList<>();
    private final List<Future<?>> activeSearchFutures = new ArrayList<>();
    private boolean homeStaleBannerShown = false;
    private final Map<String, String> addonTestStatus = new HashMap<>();
    private boolean addonInstalling = false;
    private String addonInstallError = "";
    private String addonDraftUrl = "";
    private LinearLayout libraryDownloadsWrap = null;
    private final Runnable downloadsPollRunnable = new Runnable() {
        @Override
        public void run() {
            if (!"library".equals(activeTab) || activeDetails != null || isFinishing() || isDestroyed()) {
                return;
            }
            if (refreshLibraryDownloads()) {
                main.postDelayed(this, 1500L);
            }
        }
    };
    private Runnable pendingSearchRunnable = null;
    private int reloadGeneration = 0;
    private int searchGeneration = 0;
    private int discoverGeneration = 0;
    private String[] episodeIds;
    private String[] episodeLabels;

    private LinearLayout topBar;
    private View topDivider;
    private LinearLayout bodyContainer;
    private TextView headerTitle;
    private LinearLayout bottomNav;
    private FrameLayout ptrIndicator;
    private ImageView ptrArrow;
    private ProgressBar ptrSpinner;
    private boolean ptrRefreshing = false;
    private final Runnable ptrTimeoutRunnable = this::finishPullToRefresh;
    private FrameLayout heroSlot;
    private LinearLayout homeBannerSlot;

    private final Runnable heroAutoAdvance = new Runnable() {
        @Override
        public void run() {
            if ("home".equals(activeTab) && heroItems.size() > 1 && libraryStore.getAutoRotateHero()) {
                heroIndex = (heroIndex + 1) % heroItems.size();
                renderHeroCard();
                main.postDelayed(this, 6500L);
            }
        }
    };

    private static final class LoadedAddon {
        final String manifestUrl;
        final String name;
        final JSONObject manifest;

        LoadedAddon(String manifestUrl, JSONObject manifest) {
            this.manifestUrl = manifestUrl;
            this.manifest = manifest;
            this.name = manifest.optString("name", "Addon");
        }
    }

    private static final class HomeRow {
        final String key;
        final String addonTag;
        final String title;
        final String subtitle;
        final CatalogRef ref;                              // null for a collection group
        final LibraryStore.AddonCollectionGroup group;     // null for a catalog

        HomeRow(String key, String addonTag, String title, String subtitle,
                CatalogRef ref, LibraryStore.AddonCollectionGroup group) {
            this.key = key;
            this.addonTag = addonTag;
            this.title = title;
            this.subtitle = subtitle;
            this.ref = ref;
            this.group = group;
        }
    }

    private static final class CatalogRef {
        final LoadedAddon addon;
        final String type;
        final String id;
        final String label;
        final boolean showInHome;

        CatalogRef(LoadedAddon addon, String type, String id, String label, boolean showInHome) {
            this.addon = addon;
            this.type = type;
            this.id = id;
            this.label = label;
            this.showInHome = showInHome;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            addonStore = AddonStore.getInstance(this);
            libraryStore = new LibraryStore(this);
            client = new StremioClient(this);
            density = getResources().getDisplayMetrics().density;
            String themeMode = libraryStore.getThemeMode();
            if ("light".equals(themeMode)) {
                darkMode = false;
            } else if ("dark".equals(themeMode) || "amoled".equals(themeMode)) {
                darkMode = true;
            } else if (getIntent() != null && getIntent().hasExtra("host_dark_mode")) {
                darkMode = getIntent().getBooleanExtra("host_dark_mode", true);
            } else {
                darkMode = StremioExtension.isDarkMode(this);
            }

            setTheme(darkMode ? android.R.style.Theme_DeviceDefault_NoActionBar
                : android.R.style.Theme_DeviceDefault_Light_NoActionBar);

            if ("amoled".equals(themeMode)) {
                bgColor = Color.parseColor("#000000");
                surfaceColor = Color.parseColor("#121212");
                surface2Color = Color.parseColor("#1E1E1E");
                dividerColor = Color.argb(26, 255, 255, 255);
                textPrimary = Color.parseColor("#F5F5F5");
                textSecondary = Color.parseColor("#9E9E9E");
                accentColor = Color.parseColor("#FF0033");
            } else {
                bgColor = HostUiBridge.resolveBgColor(this, darkMode);
                surfaceColor = HostUiBridge.resolveSurfaceColor(this, darkMode);
                surface2Color = darkMode ? Color.parseColor("#262626") : Color.parseColor("#E6E6E6");
                textPrimary = HostUiBridge.resolveTextPrimary(this, darkMode);
                textSecondary = HostUiBridge.resolveTextSecondary(this, darkMode);
                dividerColor = HostUiBridge.resolveDividerColor(this, darkMode);
                accentColor = HostUiBridge.resolveAccentRed(this);
                Integer hostBg = StremioExtension.hostBackgroundColor(this);
                if (hostBg != null && HostUiBridge.isColorDark(hostBg) == darkMode) {
                    int lift = darkMode ? Color.WHITE : Color.BLACK;
                    bgColor = hostBg;
                    surfaceColor = HostUiBridge.blendTowards(hostBg, lift, 0.07f);
                    surface2Color = HostUiBridge.blendTowards(hostBg, lift, 0.12f);
                }
            }
            if (getWindow() != null) {
                getWindow().setBackgroundDrawable(new ColorDrawable(bgColor));
            }
            HostUiBridge.syncSystemBars(this, bgColor, darkMode);

            LinearLayout root = new LinearLayout(this);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setBackgroundColor(bgColor);

            // Minimal top bar matching the Nuvio web preview
            topBar = new LinearLayout(this);
            topBar.setOrientation(LinearLayout.HORIZONTAL);
            topBar.setGravity(Gravity.CENTER_VERTICAL);
            topBar.setBackgroundColor(bgColor);
            topBar.setPadding(dp(8), dp(8), dp(14), dp(8));

            View backBtn = HostUiBridge.createOverlayButton(
                this, HostUiBridge.ICON_BACK, "←", "Back", false, textPrimary, v -> onBackPressed()
            );
            topBar.addView(backBtn);

            headerTitle = label("TubeStream", 17, true, textPrimary);
            headerTitle.setIncludeFontPadding(false);
            headerTitle.setPadding(dp(6), 0, 0, 0);
            topBar.addView(headerTitle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            root.addView(topBar);
            topDivider = divider();
            root.addView(topDivider);

            FrameLayout pullWrapper = new FrameLayout(this);

            PullRefreshScrollView scroll = new PullRefreshScrollView(this);
            mainScroll = scroll;
            scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
            scroll.setOnScrollChangeListener((v, sx, sy, ox, oy) -> {
                PosterLoader.scheduleVisibilityCheck();
                maybeAppendMoreHomeCatalogs();
            });
            scroll.setFillViewport(true);
            bodyContainer = new LinearLayout(this);
            bodyContainer.setOrientation(LinearLayout.VERTICAL);
            bodyContainer.setPadding(dp(12), dp(10), dp(12), dp(22));
            scroll.addView(bodyContainer);
            pullWrapper.addView(scroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
            ));

            // Sleek floating circular pull-to-refresh indicator (zero AndroidX SwipeRefreshLayout dep)
            ptrIndicator = new FrameLayout(this);
            ptrIndicator.setBackground(roundedBg(surfaceColor, 19, dividerColor, 1));
            ptrIndicator.setElevation(dp(6));
            ptrIndicator.setTranslationY(-dp(48));
            ptrIndicator.setAlpha(0f);
            ptrIndicator.setVisibility(View.GONE);

            ptrArrow = new ImageView(this);
            ptrArrow.setImageDrawable(makeNavRefreshDrawable(textSecondary));
            ptrArrow.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            ptrIndicator.addView(ptrArrow, new FrameLayout.LayoutParams(dp(18), dp(18), Gravity.CENTER));

            ptrSpinner = new ProgressBar(this);
            ptrSpinner.setIndeterminateTintList(ColorStateList.valueOf(accentColor));
            ptrSpinner.setVisibility(View.GONE);
            ptrIndicator.addView(ptrSpinner, new FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER));

            pullWrapper.addView(ptrIndicator, new FrameLayout.LayoutParams(
                dp(38), dp(38), Gravity.TOP | Gravity.CENTER_HORIZONTAL
            ));
            root.addView(pullWrapper, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

            root.addView(divider());
            bottomNav = new LinearLayout(this);
            bottomNav.setOrientation(LinearLayout.HORIZONTAL);
            bottomNav.setBackgroundColor(bgColor);
            bottomNav.setPadding(dp(4), dp(2), dp(4), dp(4));
            root.addView(bottomNav);

            setContentView(root);
            renderBottomNav();
            reloadAddonsAndRender();
        } catch (Throwable t) {
            showStartupError(t);
        }
    }

    private void showStartupError(Throwable t) {
        try {
            android.util.Log.e("TubeStream", "StremioActivity failed to start", t);
            ScrollView sv = new ScrollView(this);
            sv.setBackgroundColor(Color.parseColor("#0F0F0F"));
            LinearLayout box = new LinearLayout(this);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding(dp(18), dp(28), dp(18), dp(24));
            TextView title = new TextView(this);
            title.setText("TubeStream failed to open");
            title.setTextColor(Color.WHITE);
            title.setTextSize(18f);
            title.setTypeface(Typeface.DEFAULT_BOLD);
            box.addView(title);
            TextView detail = new TextView(this);
            String msg = t.getClass().getName() + (t.getMessage() != null ? (": " + t.getMessage()) : "");
            detail.setText(msg);
            detail.setTextColor(Color.parseColor("#FF8A80"));
            detail.setTextSize(13f);
            detail.setPadding(0, dp(10), 0, dp(16));
            box.addView(detail);
            Button closeBtn = new Button(this);
            closeBtn.setText("Close");
            closeBtn.setOnClickListener(v -> finish());
            box.addView(closeBtn);
            sv.addView(box);
            setContentView(sv);
        } catch (Throwable ignored) {
            finish();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (bodyContainer == null || headerTitle == null || addonStore == null) return;
        try {
            if ("auto".equals(libraryStore.getThemeMode())) {
                boolean latestDark = StremioExtension.isDarkMode(this);
                if (getIntent() != null && getIntent().hasExtra("host_dark_mode")) {
                    latestDark = getIntent().getBooleanExtra("host_dark_mode", latestDark);
                }
                if (latestDark != darkMode) {
                    recreate();
                    return;
                }
            }
            if (activeDetails != null) {
                refreshDetailsActionRow(activeDetails);
            } else if ("library".equals(activeTab) || ("home".equals(activeTab) && libraryStore.getHideWatched())) {
                renderActiveTab();
            } else if ("home".equals(activeTab) && heroItems.size() > 1 && libraryStore.getAutoRotateHero()) {
                main.removeCallbacks(heroAutoAdvance);
                main.postDelayed(heroAutoAdvance, 6500L);
            }
            PosterLoader.scheduleVisibilityCheck();
        } catch (Throwable t) {
            showStartupError(t);
        }
    }

    @Override
    public void onBackPressed() {
        if (activeDetails != null) {
            closeDetailsPage();
            return;
        }
        if (activeAddonCollection != null) {
            activeAddonCollection = null;
            renderActiveTab();
            return;
        }
        if ("settings".equals(activeTab) && settingsPage != null) {
            settingsPage = null;
            renderActiveTab();
            return;
        }
        if ("search".equals(activeTab) && !lastSearchQuery.isEmpty()) {
            searchGeneration++;
            discoverGeneration++;
            if (pendingSearchRunnable != null) {
                main.removeCallbacks(pendingSearchRunnable);
                pendingSearchRunnable = null;
            }
            lastSearchQuery = "";
            renderActiveTab();
            return;
        }
        if (!"home".equals(activeTab)) {
            switchTab("home");
            return;
        }
        super.onBackPressed();
    }

    @Override
    protected void onPause() {
        super.onPause();
        main.removeCallbacks(heroAutoAdvance);
        main.removeCallbacks(downloadsPollRunnable);
        if (pendingSearchRunnable != null) {
            main.removeCallbacks(pendingSearchRunnable);
            pendingSearchRunnable = null;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        reloadGeneration++;
        searchGeneration++;
        discoverGeneration++;
        cancelActiveDetailsRequests();
        cancelActiveSearchRequests();
        main.removeCallbacks(heroAutoAdvance);
        main.removeCallbacks(downloadsPollRunnable);
        main.removeCallbacks(ptrTimeoutRunnable);
        if (pendingSearchRunnable != null) {
            main.removeCallbacks(pendingSearchRunnable);
            pendingSearchRunnable = null;
        }
        executor.shutdownNow();
        catalogExecutor.shutdownNow();
        tapExecutor.shutdownNow();
        tapFanoutPool.shutdownNow();
        streamExecutor.shutdownNow();
        streamFanoutPool.shutdownNow();
        searchExecutor.shutdownNow();
        searchFanoutPool.shutdownNow();
        manifestPool.shutdownNow();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();

        if (requestCode == REQ_EXPORT_BACKUP) {
            safeExec(() -> {
                String json = libraryStore.exportBackupJson(addonStore.getManifestUrls());
                boolean ok = false;
                try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                    if (out != null) {
                        out.write(json.getBytes(StandardCharsets.UTF_8));
                        out.flush();
                        ok = true;
                    }
                } catch (Throwable ignored) {}
                final boolean saved = ok;
                main.post(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    Toast.makeText(
                        this,
                        saved ? "Backup exported." : "Could not write backup file.",
                        Toast.LENGTH_SHORT
                    ).show();
                });
            });
        } else if (requestCode == REQ_IMPORT_BACKUP) {
            safeExec(() -> {
                String raw = readUriBounded(uri, MAX_BACKUP_BYTES);
                boolean ok = raw != null && libraryStore.importBackupJson(raw, addonStore);
                main.post(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    Toast.makeText(
                        this,
                        ok ? "Backup imported." : "Invalid or oversized backup file.",
                        Toast.LENGTH_LONG
                    ).show();
                    if (ok) reloadAddonsAndRender();
                });
            });
        } else if (requestCode == REQ_IMPORT_COLLECTIONS) {
            safeExec(() -> {
                String raw = readUriBounded(uri, MAX_BACKUP_BYTES);
                List<LibraryStore.AddonCollectionGroup> parsed =
                    LibraryStore.parseNuvioCollectionsJson(raw, "Imported Collections", "", "imported");
                if (!parsed.isEmpty()) libraryStore.addImportedCollectionGroups(parsed);
                main.post(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    if (parsed.isEmpty()) {
                        Toast.makeText(this, "No valid collections found in file.", Toast.LENGTH_LONG).show();
                    } else {
                        int folders = 0;
                        for (LibraryStore.AddonCollectionGroup g : parsed) folders += g.folders.size();
                        Toast.makeText(this, "Imported " + folders + " collection covers.", Toast.LENGTH_SHORT).show();
                        renderActiveTab();
                    }
                });
            });
        }
    }

    private String readUriBounded(Uri uri, int maxBytes) {
        try (InputStream in = getContentResolver().openInputStream(uri);
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            if (in == null) return null;
            byte[] buf = new byte[8192];
            int total = 0;
            int n;
            while ((n = in.read(buf)) != -1) {
                total += n;
                if (total > maxBytes) return null;
                out.write(buf, 0, n);
            }
            return out.toString("UTF-8");
        } catch (Throwable t) {
            return null;
        }
    }

    private void reloadAddonsAndRender() {
        final int requestId = ++reloadGeneration;
        main.removeCallbacks(heroAutoAdvance);
        if (addons.isEmpty()) {
            bodyContainer.removeAllViews();
            bodyContainer.addView(label("Loading addons...", 13, false, textSecondary));
        }
        List<String> urls = addonStore.getManifestUrls();

        safeExec(() -> {
            // 1. Draw straight away from saved manifests when every addon has one
            List<LoadedAddon> saved = new ArrayList<>();
            StringBuilder savedSignature = new StringBuilder();
            for (String url : urls) {
                JSONObject manifest = client.peekManifest(url);
                if (manifest == null) break;
                saved.add(new LoadedAddon(url, manifest));
                savedSignature.append(manifestSignature(url, manifest));
            }
            final boolean drewSaved = !urls.isEmpty() && saved.size() == urls.size();
            if (drewSaved) main.post(() -> applyAddons(requestId, saved, true));

            // 2. Refresh all addons at once, not one after another
            List<Future<StremioClient.Result<JSONObject>>> pending = new ArrayList<>();
            try {
                for (String url : urls) pending.add(manifestPool.submit(() -> client.fetchManifest(url)));
            } catch (Throwable ignored) {
                return; // screen closed
            }
            List<LoadedAddon> loaded = new ArrayList<>();
            StringBuilder signature = new StringBuilder();
            for (int i = 0; i < urls.size(); i++) {
                JSONObject manifest = null;
                try {
                    manifest = pending.get(i).get().data;
                } catch (Throwable ignored) {}
                if (manifest == null) {
                    // Keep unreachable addons in the list so Settings indices stay 1:1 with AddonStore
                    manifest = new JSONObject();
                    try {
                        manifest.put("name", "Offline / unreachable addon");
                        manifest.put("catalogs", new JSONArray());
                    } catch (Throwable ignored) {}
                }
                loaded.add(new LoadedAddon(urls.get(i), manifest));
                signature.append(manifestSignature(urls.get(i), manifest));
            }
            if (drewSaved && signature.toString().equals(savedSignature.toString())) {
                main.post(this::finishPullToRefresh);
                return;
            }
            main.post(() -> {
                applyAddons(requestId, loaded, !drewSaved);
                finishPullToRefresh();
            });
        });
    }

    private String manifestSignature(String url, JSONObject m) {
        JSONArray cats = m.optJSONArray("catalogs");
        JSONArray res = m.optJSONArray("resources");
        int colSig = (m.has("collections") ? 1 : 0) + (m.has("folders") ? 2 : 0)
            + (m.has("nuvioCollections") ? 4 : 0) + (m.has("homeCollections") ? 8 : 0)
            + (m.has("collectionGroups") ? 16 : 0) + (m.has("collectionsUrl") ? 32 : 0);
        return url + "|" + m.optString("id", "") + "|" + m.optString("name", "")
            + "|" + m.optString("version", "") + "|" + (cats != null ? cats.length() : 0)
            + "|" + (res != null ? res.length() : 0) + "|" + colSig + ";";
    }

    private String metasSignature(JSONArray metas) {
        int len = metas.length();
        if (len == 0) return "0";
        JSONObject first = metas.optJSONObject(0);
        JSONObject last = metas.optJSONObject(len - 1);
        return len + "|" + (first != null ? first.optString("id", "") : "")
            + "|" + (last != null ? last.optString("id", "") : "");
    }

    private void forceRefresh() {
        client.expireCached();
        Toast.makeText(this, "Refreshing...", Toast.LENGTH_SHORT).show();
        reloadAddonsAndRender();
    }

    private void applyAddons(int requestId, List<LoadedAddon> loaded, boolean redraw) {
        if (isFinishing() || isDestroyed() || requestId != reloadGeneration) return;
        List<String> order = addonStore.getManifestUrls();
        List<LoadedAddon> current = new ArrayList<>(loaded);
        current.removeIf(a -> !order.contains(a.manifestUrl));
        current.sort(Comparator.comparingInt(a -> order.indexOf(a.manifestUrl)));
        addons.clear();
        addons.addAll(current);
        refreshAddonCollectionsAsync(requestId);
        // A background update must not wipe what the user is doing on another tab or detail view
        if (!redraw && (!"home".equals(activeTab) || activeDetails != null || activeAddonCollection != null)) return;
        searchGeneration++;
        discoverGeneration++;
        heroItems.clear();
        heroIndex = 0;
        renderActiveTab();
    }

    private void switchTab(String tab) {
        if (!"search".equals(tab)) {
            searchGeneration++;
            discoverGeneration++;
            cancelActiveSearchRequests();
            if (pendingSearchRunnable != null) {
                main.removeCallbacks(pendingSearchRunnable);
                pendingSearchRunnable = null;
            }
        }
        activeTab = tab;
        cancelActiveDetailsRequests();
        activeDetails = null;
        activeAddonCollection = null;
        settingsPage = null;
        if (!"library".equals(tab)) {
            main.removeCallbacks(downloadsPollRunnable);
        }
        main.removeCallbacks(heroAutoAdvance);
        finishPullToRefresh();
        renderBottomNav();
        renderActiveTab();
    }

    // Clean 4-tab bottom bar matching the web preview: Home · Search · Library · Settings
    private void renderBottomNav() {
        bottomNav.removeAllViews();
        bottomNav.setBackgroundColor(bgColor);
        String[][] tabs = {
            {"home", "Home"},
            {"search", "Search"},
            {"library", "Library"},
            {"settings", "Settings"}
        };
        for (String[] tab : tabs) {
            boolean active = tab[0].equals(activeTab);
            int color = active ? accentColor : textSecondary;
            float strokeW = active ? 2.25f : 1.75f;

            LinearLayout cell = new LinearLayout(this);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setGravity(Gravity.CENTER);
            cell.setPadding(dp(4), dp(6), dp(4), dp(6));
            HostUiBridge.applyHostRipple(cell);

            Drawable iconDrawable;
            if ("search".equals(tab[0])) {
                iconDrawable = makeNavSearchDrawable(color, strokeW);
            } else if ("library".equals(tab[0])) {
                iconDrawable = makeNavBookmarkDrawable(color, strokeW);
            } else if ("settings".equals(tab[0])) {
                iconDrawable = makeNavSettingsDrawable(color, strokeW);
            } else {
                iconDrawable = makeNavHomeDrawable(color, strokeW);
            }

            ImageView iconIv = new ImageView(this);
            iconIv.setImageDrawable(iconDrawable);
            iconIv.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(19), dp(19));
            iconLp.gravity = Gravity.CENTER_HORIZONTAL;
            cell.addView(iconIv, iconLp);

            TextView text = label(tab[1], 10, active, color);
            text.setTypeface(Typeface.create(active ? "sans-serif-medium" : "sans-serif", active ? Typeface.BOLD : Typeface.NORMAL));
            text.setIncludeFontPadding(false);
            text.setGravity(Gravity.CENTER_HORIZONTAL);
            text.setSingleLine(true);
            LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            );
            textLp.gravity = Gravity.CENTER_HORIZONTAL;
            textLp.topMargin = dp(3);
            cell.addView(text, textLp);

            final String target = tab[0];
            cell.setOnClickListener(v -> {
                if (target.equals(activeTab) && activeDetails == null && activeAddonCollection == null && settingsPage == null) {
                    mainScroll.smoothScrollTo(0, 0);
                } else {
                    switchTab(target);
                }
            });
            bottomNav.addView(cell, new LinearLayout.LayoutParams(0, dp(52), 1f));
        }
    }

    private boolean isPullToRefreshEnabled() {
        return activeDetails != null || (activeAddonCollection == null && "home".equals(activeTab) && !addons.isEmpty());
    }

    private void startPullToRefresh() {
        if (ptrRefreshing || ptrIndicator == null) return;
        ptrRefreshing = true;
        ptrIndicator.setVisibility(View.VISIBLE);
        ptrIndicator.animate().cancel();
        ptrIndicator.animate().translationY(dp(16)).alpha(1f).setDuration(180).start();
        if (ptrArrow != null) ptrArrow.setVisibility(View.GONE);
        if (ptrSpinner != null) {
            ptrSpinner.setIndeterminateTintList(ColorStateList.valueOf(accentColor));
            ptrSpinner.setVisibility(View.VISIBLE);
        }
        main.removeCallbacks(ptrTimeoutRunnable);
        main.postDelayed(ptrTimeoutRunnable, 6000L);

        if (activeDetails != null) {
            DetailsPageState st = activeDetails;
            if ("series".equals(st.type) && st.selectedVideoId == null) {
                startDetailsMetaLoad(st, detailsGeneration);
            } else {
                startDetailsStreamLoad(st, detailsGeneration);
            }
        } else {
            client.expireCached();
            reloadAddonsAndRender();
        }
    }

    private void finishPullToRefresh() {
        main.removeCallbacks(ptrTimeoutRunnable);
        if (!ptrRefreshing && (ptrIndicator == null || ptrIndicator.getVisibility() == View.GONE)) return;
        ptrRefreshing = false;
        if (ptrSpinner != null) ptrSpinner.setVisibility(View.GONE);
        if (ptrArrow != null) {
            ptrArrow.setVisibility(View.VISIBLE);
            ptrArrow.setColorFilter(textSecondary);
            ptrArrow.setRotation(0f);
        }
        if (ptrIndicator != null) {
            ptrIndicator.animate().cancel();
            ptrIndicator.animate()
                .translationY(-dp(48))
                .alpha(0f)
                .setDuration(200)
                .withEndAction(() -> {
                    if (!ptrRefreshing && ptrIndicator != null) {
                        ptrIndicator.setVisibility(View.GONE);
                    }
                })
                .start();
        }
    }

    private void resetPtrIndicator() {
        if (ptrRefreshing || ptrIndicator == null) return;
        ptrIndicator.animate().cancel();
        ptrIndicator.animate()
            .translationY(-dp(48))
            .alpha(0f)
            .setDuration(180)
            .withEndAction(() -> {
                if (!ptrRefreshing && ptrIndicator != null) {
                    ptrIndicator.setVisibility(View.GONE);
                }
            })
            .start();
    }

    private final class PullRefreshScrollView extends ScrollView {
        private final int touchSlop;
        private float downX;
        private float downY;
        private boolean pulling;
        private float pullOffset;

        PullRefreshScrollView(android.content.Context context) {
            super(context);
            touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        }

        @Override
        public boolean onInterceptTouchEvent(MotionEvent ev) {
            int action = ev.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                userTouchedScroll = true;
                downX = ev.getX();
                downY = ev.getY();
                pulling = false;
                pullOffset = 0f;
            } else if (action == MotionEvent.ACTION_MOVE && !ptrRefreshing && isPullToRefreshEnabled() && getScrollY() <= 0) {
                float dx = ev.getX() - downX;
                float dy = ev.getY() - downY;
                if (dy > touchSlop && dy > Math.abs(dx) * 1.35f) {
                    pulling = true;
                    return true;
                }
            }
            return super.onInterceptTouchEvent(ev);
        }

        @Override
        public boolean onTouchEvent(MotionEvent ev) {
            if (!isPullToRefreshEnabled() || ptrRefreshing) {
                return super.onTouchEvent(ev);
            }
            int action = ev.getActionMasked();
            if (action == MotionEvent.ACTION_MOVE) {
                float dy = ev.getY() - downY;
                if (!pulling && getScrollY() <= 0 && dy > touchSlop && dy > Math.abs(ev.getX() - downX) * 1.35f) {
                    pulling = true;
                }
                if (pulling) {
                    if (dy <= 0f) {
                        pulling = false;
                        pullOffset = 0f;
                        resetPtrIndicator();
                        return super.onTouchEvent(ev);
                    }
                    float trigger = dp(64);
                    float maxPull = dp(104);
                    pullOffset = Math.min(maxPull, Math.max(0f, (dy - touchSlop) * 0.48f));
                    if (ptrIndicator != null) {
                        if (ptrIndicator.getVisibility() != View.VISIBLE) {
                            ptrIndicator.animate().cancel();
                            ptrIndicator.setVisibility(View.VISIBLE);
                        }
                        if (ptrSpinner != null) ptrSpinner.setVisibility(View.GONE);
                        if (ptrArrow != null) {
                            ptrArrow.setVisibility(View.VISIBLE);
                            ptrArrow.setRotation(pullOffset * 3.8f);
                            ptrArrow.setColorFilter(pullOffset >= trigger ? accentColor : textSecondary);
                        }
                        ptrIndicator.setTranslationY(-dp(44) + pullOffset);
                        ptrIndicator.setAlpha(Math.min(1f, pullOffset / dp(36)));
                    }
                    return true;
                }
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                if (pulling) {
                    boolean triggered = action == MotionEvent.ACTION_UP && pullOffset >= dp(64);
                    pulling = false;
                    pullOffset = 0f;
                    if (triggered) {
                        startPullToRefresh();
                    } else {
                        resetPtrIndicator();
                    }
                    return true;
                }
            }
            return super.onTouchEvent(ev);
        }
    }

    private interface NavVectorPainter {
        void draw(Canvas canvas, Paint stroke);
    }

    private Drawable makeNavVector(final int color, final float strokeWidth, final NavVectorPainter painter) {
        return new Drawable() {
            private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);

            {
                stroke.setColor(color);
                stroke.setStyle(Paint.Style.STROKE);
                stroke.setStrokeWidth(strokeWidth);
                stroke.setStrokeCap(Paint.Cap.ROUND);
                stroke.setStrokeJoin(Paint.Join.ROUND);
            }

            @Override
            public void draw(Canvas canvas) {
                float w = getBounds().width();
                float h = getBounds().height();
                if (w <= 0f || h <= 0f) return;
                float scale = Math.min(w, h) / 24f;
                float ox = getBounds().left + (w - 24f * scale) * 0.5f;
                float oy = getBounds().top + (h - 24f * scale) * 0.5f;
                canvas.save();
                canvas.translate(ox, oy);
                canvas.scale(scale, scale);
                painter.draw(canvas, stroke);
                canvas.restore();
            }

            @Override public void setAlpha(int alpha) { stroke.setAlpha(alpha); }
            @Override public void setColorFilter(ColorFilter cf) { stroke.setColorFilter(cf); }
            @Override @SuppressWarnings("deprecation") public int getOpacity() { return PixelFormat.TRANSLUCENT; }
        };
    }

    private Drawable makeNavHomeDrawable(int color, float strokeWidth) {
        return makeNavVector(color, strokeWidth, (canvas, stroke) -> {
            Path house = new Path();
            house.moveTo(3f, 10f);
            house.lineTo(12f, 3f);
            house.lineTo(21f, 10f);
            house.lineTo(21f, 20f);
            house.quadTo(21f, 21f, 20f, 21f);
            house.lineTo(4f, 21f);
            house.quadTo(3f, 21f, 3f, 20f);
            house.close();
            canvas.drawPath(house, stroke);
            Path door = new Path();
            door.moveTo(9f, 21f);
            door.lineTo(9f, 13f);
            door.lineTo(15f, 13f);
            door.lineTo(15f, 21f);
            canvas.drawPath(door, stroke);
        });
    }

    private Drawable makeNavSearchDrawable(int color, float strokeWidth) {
        return makeNavVector(color, strokeWidth, (canvas, stroke) -> {
            canvas.drawCircle(11f, 11f, 7.5f, stroke);
            canvas.drawLine(20.5f, 20.5f, 16.4f, 16.4f, stroke);
        });
    }

    private Drawable makeNavBookmarkDrawable(int color, float strokeWidth) {
        return makeNavVector(color, strokeWidth, (canvas, stroke) -> {
            Path p = new Path();
            p.moveTo(19f, 21f);
            p.lineTo(12f, 16f);
            p.lineTo(5f, 21f);
            p.lineTo(5f, 5f);
            p.quadTo(5f, 3f, 7f, 3f);
            p.lineTo(17f, 3f);
            p.quadTo(19f, 3f, 19f, 5f);
            p.close();
            canvas.drawPath(p, stroke);
        });
    }

    private Drawable makeNavSettingsDrawable(int color, float strokeWidth) {
        return makeNavVector(color, strokeWidth, (canvas, stroke) -> {
            canvas.drawCircle(12f, 12f, 3f, stroke);
            canvas.drawCircle(12f, 12f, 6.8f, stroke);
            for (int i = 0; i < 8; i++) {
                double a = i * Math.PI / 4.0;
                float x1 = 12f + (float) Math.cos(a) * 6.9f;
                float y1 = 12f + (float) Math.sin(a) * 6.9f;
                float x2 = 12f + (float) Math.cos(a) * 9.6f;
                float y2 = 12f + (float) Math.sin(a) * 9.6f;
                canvas.drawLine(x1, y1, x2, y2, stroke);
            }
        });
    }

    private Drawable makeNavRefreshDrawable(int color) {
        return makeNavVector(color, 2.2f, (canvas, stroke) -> {
            RectF arc = new RectF(4f, 4f, 20f, 20f);
            canvas.drawArc(arc, -40f, 290f, false, stroke);
            Path head = new Path();
            head.moveTo(20f, 4f);
            head.lineTo(20f, 10f);
            head.lineTo(14f, 10f);
            canvas.drawPath(head, stroke);
        });
    }

    private String screenKey() {
        if (activeDetails != null) {
            return "details|" + activeDetails.type + "|" + activeDetails.metaId;
        }
        String ac = activeAddonCollection != null ? activeAddonCollection.id : "";
        return activeTab + "|" + settingsPage + "|" + ac;
    }

    /** Scrolls back once late-loading content is tall enough, unless the user takes over. */
    private void restoreScroll(String key, int y, int attempts) {
        if (mainScroll == null || userTouchedScroll || !key.equals(screenKey())) return;
        mainScroll.scrollTo(0, y);
        if (mainScroll.getScrollY() < y && attempts > 0) {
            main.postDelayed(() -> restoreScroll(key, y, attempts - 1), 50L);
        }
    }

    private void renderActiveTab() {
        main.removeCallbacks(heroAutoAdvance);
        PosterLoader.clearPending();
        String key = screenKey();
        if (renderedKey != null && mainScroll != null) scrollMemory.put(renderedKey, mainScroll.getScrollY());
        renderedKey = key;
        Integer saved = scrollMemory.get(key);
        userTouchedScroll = false;
        bodyContainer.removeAllViews();

        boolean isDetails = activeDetails != null;
        // Details and collection pages run edge to edge with their own back button
        boolean immersive = isDetails || activeAddonCollection != null;
        if (topBar != null) topBar.setVisibility(immersive ? View.GONE : View.VISIBLE);
        if (topDivider != null) topDivider.setVisibility(immersive ? View.GONE : View.VISIBLE);
        bodyContainer.setPadding(
            immersive ? 0 : dp(12),
            immersive ? 0 : dp(10),
            immersive ? 0 : dp(12),
            isDetails ? dp(24) : dp(22)
        );

        main.post(() -> {
            restoreScroll(key, isDetails ? 0 : (saved != null ? saved : 0), 20);
            PosterLoader.scheduleVisibilityCheck();
        });
        if (isDetails) {
            renderDetailsPage(activeDetails);
            return;
        }
        if (activeAddonCollection != null) {
            headerTitle.setText(activeAddonCollection.title);
            renderAddonCollectionView(activeAddonCollection);
            return;
        }
        switch (activeTab) {
            case "search":
                headerTitle.setText("Search");
                renderSearchTab();
                break;
            case "library":
                headerTitle.setText("Library");
                renderLibraryTab();
                break;
            case "settings":
                headerTitle.setText(settingsHeaderTitle(settingsPage));
                renderSettingsTab();
                break;
            default:
                headerTitle.setText("TubeStream");
                renderHomeTab();
                break;
        }
    }

    // ==================== HOME TAB ====================
    private void renderHomeTab() {
        if (addons.isEmpty() && !addonStore.getManifestUrls().isEmpty()) {
            bodyContainer.addView(label("Loading addons...", 13, false, textSecondary));
            return;
        }
        if (addons.isEmpty()) {
            LinearLayout heroEmpty = new LinearLayout(this);
            heroEmpty.setOrientation(LinearLayout.VERTICAL);
            GradientDrawable heroBg = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                darkMode
                    ? new int[]{Color.parseColor("#241116"), surfaceColor}
                    : new int[]{Color.parseColor("#FFF1F3"), surfaceColor}
            );
            heroBg.setCornerRadius(dp(16));
            heroBg.setStroke(dp(1), dividerColor);
            heroEmpty.setBackground(heroBg);
            heroEmpty.setPadding(dp(18), dp(22), dp(18), dp(20));

            TextView eyebrow = label("TUBESTREAM", 11, true, accentColor);
            eyebrow.setIncludeFontPadding(false);
            eyebrow.setLetterSpacing(0.12f);
            heroEmpty.addView(eyebrow);

            TextView heading = label("Connect your first addon", 20, true, textPrimary);
            heading.setPadding(0, dp(6), 0, 0);
            heroEmpty.addView(heading);

            TextView msg = label(
                "Load Cinemeta for instant movie & series catalogs, or paste your own manifest.json link in Settings to browse and stream direct HTTP/debrid links.",
                13, false, textSecondary
            );
            msg.setLineSpacing(dp(2), 1f);
            msg.setPadding(0, dp(8), 0, dp(16));
            heroEmpty.addView(msg);

            LinearLayout btnRow = new LinearLayout(this);
            btnRow.setOrientation(LinearLayout.HORIZONTAL);
            btnRow.setGravity(Gravity.CENTER_VERTICAL);

            Button loadCinemeta = primaryRoundedButton("▶  Load Cinemeta");
            loadCinemeta.setOnClickListener(v -> {
                Toast.makeText(this, "Installing Cinemeta...", Toast.LENGTH_SHORT).show();
                addonStore.addManifestUrl("https://v3-cinemeta.strem.io/manifest.json");
                reloadAddonsAndRender();
            });
            LinearLayout.LayoutParams cinLp = new LinearLayout.LayoutParams(0, dp(40), 1.15f);
            cinLp.setMargins(0, 0, dp(8), 0);
            btnRow.addView(loadCinemeta, cinLp);

            Button goSettings = outlineButton("Open Settings");
            goSettings.setOnClickListener(v -> switchTab("settings"));
            btnRow.addView(goSettings, new LinearLayout.LayoutParams(0, dp(40), 1f));

            heroEmpty.addView(btnRow);
            bodyContainer.addView(heroEmpty);

            bodyContainer.addView(spacer(12));

            LinearLayout guideCard = settingsCard();
            TextView gTitle = label("Quick start", 13, true, textPrimary);
            gTitle.setPadding(0, 0, 0, dp(8));
            guideCard.addView(gTitle);

            String[][] steps = {
                {"1", "Load Cinemeta or paste a manifest.json URL"},
                {"2", "Browse Home, Search & your Library"},
                {"3", "Stream HTTP/debrid links in ExoPlayer or VLC / MX"}
            };
            for (int i = 0; i < steps.length; i++) {
                LinearLayout stepRow = new LinearLayout(this);
                stepRow.setOrientation(LinearLayout.HORIZONTAL);
                stepRow.setGravity(Gravity.CENTER_VERTICAL);
                stepRow.setPadding(0, dp(5), 0, dp(5));

                TextView badge = label(steps[i][0], 11, true, Color.WHITE);
                badge.setIncludeFontPadding(false);
                badge.setGravity(Gravity.CENTER);
                badge.setBackground(roundedBg(accentColor, 11, 0, 0));
                LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(dp(22), dp(22));
                bLp.setMargins(0, 0, dp(10), 0);
                stepRow.addView(badge, bLp);

                TextView sText = label(steps[i][1], 12, false, textSecondary);
                stepRow.addView(sText, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                guideCard.addView(stepRow);
            }
            bodyContainer.addView(guideCard);
            return;
        }

        if (collectCatalogs("all").isEmpty() && getAllCollectionGroups().isEmpty()) {
            LinearLayout disabledCard = settingsCard();
            disabledCard.addView(label("No enabled catalog addons", 15, true, textPrimary));
            TextView msg = label("Enable or add a Stremio catalog addon in Settings to populate Home.", 12, false, textSecondary);
            msg.setPadding(0, dp(6), 0, dp(12));
            disabledCard.addView(msg);
            Button goSettings = primaryRoundedButton("Open Settings");
            goSettings.setOnClickListener(v -> switchTab("settings"));
            disabledCard.addView(goSettings, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(38)));
            bodyContainer.addView(disabledCard);
            return;
        }

        // Offline / stale cache banner slot
        homeStaleBannerShown = false;
        homeBannerSlot = new LinearLayout(this);
        homeBannerSlot.setOrientation(LinearLayout.VERTICAL);
        bodyContainer.addView(homeBannerSlot);

        // Hero slot (populated when first catalog loads)
        heroSlot = new FrameLayout(this);
        LinearLayout.LayoutParams heroLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        heroLp.setMargins(0, 0, 0, dp(10));
        bodyContainer.addView(heroSlot, heroLp);
        if (!heroItems.isEmpty()) renderHeroCard();

        renderCollectionImportHint();

        // Collections and catalogs in one user-ordered list, loaded in batches
        homePendingRows.clear();
        homeCatalogsSlot = new LinearLayout(this);
        homeCatalogsSlot.setOrientation(LinearLayout.VERTICAL);
        bodyContainer.addView(homeCatalogsSlot);
        homeLoadMoreBtn = null;

        List<HomeRow> rows = homeRows();
        rows.removeIf(r -> libraryStore.isCatalogHidden(r.key));
        HomeRow heroRow = null;
        for (HomeRow r : rows) {
            if (r.ref != null && !isCollectionType(r.ref.type)) { heroRow = r; break; }
        }
        homeHeroRowKey = heroRow != null ? heroRow.key : "";
        if (rows.isEmpty()) {
            heroItems.clear();
            heroSlot.removeAllViews();
            if (!addons.isEmpty()) {
                bodyContainer.addView(label("No rows to show. Turn some on in Settings → Home.", 12, false, textSecondary));
            }
            return;
        }

        int initialCount = Math.min(rows.size(), HOME_INITIAL_CATALOGS);
        for (int i = 0; i < initialCount; i++) appendHomeRow(rows.get(i));
        if (rows.size() > initialCount) {
            homePendingRows.addAll(rows.subList(initialCount, rows.size()));
            renderHomeLoadMoreControl();
        }
    }

    private void appendHomeRow(HomeRow row) {
        if (homeCatalogsSlot == null) return;
        final LinearLayout sectionSlot = new LinearLayout(this);
        sectionSlot.setOrientation(LinearLayout.VERTICAL);
        homeCatalogsSlot.addView(sectionSlot);
        if (row.group != null) {
            sectionSlot.addView(sectionHeader(row.title));
            renderAddonCollectionFolderRow(sectionSlot, row.group.folders);
        } else if (isCollectionType(row.ref.type)) {
            loadCollectionCatalogShelf(sectionSlot, row.ref);
        } else {
            loadHomeCatalogShelf(sectionSlot, row.ref, row.key.equals(homeHeroRowKey));
        }
    }

    /** Every row that can appear on Home, in the user's order. Deleted rows are left out. */
    private List<HomeRow> homeRows() {
        Map<String, HomeRow> byKey = new java.util.LinkedHashMap<>();
        Set<String> collectionKeys = new java.util.HashSet<>();

        List<LibraryStore.AddonCollectionGroup> groups = getAllCollectionGroups();
        groups.sort((x, y) -> Boolean.compare(y.pinToTop, x.pinToTop));
        for (LibraryStore.AddonCollectionGroup g : groups) {
            if (g.folders.isEmpty()) continue;
            boolean imported = "imported".equals(g.source);
            String url = g.addonManifestUrl != null ? g.addonManifestUrl : "";
            String key = "g:" + Integer.toHexString((g.source + "|" + url + "|" + g.id).hashCode());
            String tag = addonTag(url);
            if (!imported && libraryStore.isRowRemoved(tag, key)) continue;
            collectionKeys.add(key);
            byKey.put(key, new HomeRow(key, tag, g.title,
                "Collection · " + g.folders.size() + (g.folders.size() == 1 ? " cover" : " covers"), null, g));
        }

        List<CatalogRef> catalogs = collectCatalogs("all");
        for (boolean collectionPass : new boolean[]{true, false}) {
            for (CatalogRef ref : catalogs) {
                boolean isCollection = isCollectionType(ref.type);
                // Catalogs the addon hides from Home only appear inside its collections
                if (isCollection != collectionPass || (!isCollection && !ref.showInHome)) continue;
                String key = catalogKey(ref);
                String tag = addonTag(ref.addon.manifestUrl);
                if (libraryStore.isRowRemoved(tag, key)) continue;
                if (isCollection) collectionKeys.add(key);
                byKey.put(key, new HomeRow(key, tag, ref.label,
                    isCollection ? "Collection · " + ref.addon.name : ref.addon.name, ref, null));
            }
        }

        List<HomeRow> out = new ArrayList<>();
        for (String key : HomeRowOrder.apply(libraryStore.getHomeOrder(),
                new ArrayList<>(byKey.keySet()), collectionKeys)) {
            out.add(byKey.get(key));
        }
        return out;
    }

    private static String addonTag(String manifestUrl) {
        return Integer.toHexString(manifestUrl.hashCode());
    }

    private void renderHomeLoadMoreControl() {
        if (homeLoadMoreBtn != null && homeLoadMoreBtn.getParent() instanceof ViewGroup vg) {
            vg.removeView(homeLoadMoreBtn);
            homeLoadMoreBtn = null;
        }
        if (homePendingRows.isEmpty() || homeCatalogsSlot == null) return;
        TextView more = label("Load more rows (" + homePendingRows.size() + " remaining)", 12, true, textPrimary);
        more.setGravity(Gravity.CENTER);
        more.setBackground(roundedBg(surfaceColor, 10, dividerColor, 1));
        more.setPadding(dp(12), dp(10), dp(12), dp(10));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(12), 0, dp(6));
        more.setOnClickListener(v -> appendNextHomeCatalogBatch());
        homeLoadMoreBtn = more;
        homeCatalogsSlot.addView(more, lp);
    }

    private void maybeAppendMoreHomeCatalogs() {
        if (homeAppendingBatch || !"home".equals(activeTab) || activeAddonCollection != null) return;
        if (homePendingRows.isEmpty() || mainScroll == null) return;
        View child = mainScroll.getChildAt(0);
        if (child == null) return;
        int distToBottom = child.getHeight() - (mainScroll.getScrollY() + mainScroll.getHeight());
        if (distToBottom < dp(500)) {
            appendNextHomeCatalogBatch();
        }
    }

    private void appendNextHomeCatalogBatch() {
        if (homeAppendingBatch || homePendingRows.isEmpty() || homeCatalogsSlot == null) return;
        homeAppendingBatch = true;
        try {
            if (homeLoadMoreBtn != null && homeLoadMoreBtn.getParent() instanceof ViewGroup vg) {
                vg.removeView(homeLoadMoreBtn);
                homeLoadMoreBtn = null;
            }
            int take = Math.min(HOME_BATCH_CATALOGS, homePendingRows.size());
            List<HomeRow> batch = new ArrayList<>(homePendingRows.subList(0, take));
            homePendingRows.subList(0, take).clear();
            for (HomeRow row : batch) appendHomeRow(row);
            renderHomeLoadMoreControl();
            PosterLoader.scheduleVisibilityCheck();
        } finally {
            homeAppendingBatch = false;
        }
    }

    private void loadHomeCatalogShelf(LinearLayout sectionSlot, CatalogRef ref, boolean seedHero) {
        sectionSlot.removeAllViews();
        sectionSlot.addView(sectionHeader(ref.label));
        TextView placeholder = label("Loading...", 12, false, textSecondary);
        placeholder.setGravity(Gravity.CENTER);
        placeholder.setBackground(roundedBg(surfaceColor, 10, 0, 0));
        sectionSlot.addView(placeholder, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            dp(libraryStore.getCompactPosters() ? 158 : 182)));
        safeCatalogExec(() -> {
            JSONObject saved = client.peekCatalog(ref.addon.manifestUrl, ref.type, ref.id);
            JSONArray savedMetas = saved != null ? saved.optJSONArray("metas") : null;
            final String shown = savedMetas != null ? metasSignature(savedMetas) : null;
            if (savedMetas != null) {
                List<JSONObject> items = visibleMetas(savedMetas);
                main.post(() -> showHomeShelf(sectionSlot, ref, items, seedHero));
            }

            StremioClient.Result<JSONObject> res = client.fetchCatalog(ref.addon.manifestUrl, ref.type, ref.id, null, null);
            JSONArray metas = res.data != null ? res.data.optJSONArray("metas") : null;
            if (res.error != null || metas == null) {
                if (shown != null) return;
                final String errMsg = res.error != null ? res.error : "Could not load catalog.";
                main.post(() -> showShelfError(sectionSlot, ref, seedHero, errMsg));
                return;
            }
            if (res.fromStaleCache) main.post(this::showStaleBanner);
            if (metasSignature(metas).equals(shown)) return;
            List<JSONObject> items = visibleMetas(metas);
            main.post(() -> showHomeShelf(sectionSlot, ref, items, seedHero));
        });
    }

    private List<JSONObject> visibleMetas(JSONArray metas) {
        List<JSONObject> out = new ArrayList<>();
        boolean hideWatched = libraryStore.getHideWatched();
        for (int i = 0; i < metas.length(); i++) {
            JSONObject m = metas.optJSONObject(i);
            if (m == null) continue;
            String id = m.optString("id", "");
            if (hideWatched && !id.isEmpty() && libraryStore.isWatched(id)) continue;
            out.add(m);
        }
        return out;
    }

    private void showHomeShelf(LinearLayout sectionSlot, CatalogRef ref, List<JSONObject> items, boolean seedHero) {
        if (isFinishing() || isDestroyed() || !"home".equals(activeTab) || !sectionSlot.isAttachedToWindow()) return;
        sectionSlot.removeAllViews();
        if (items.isEmpty()) return;
        if (seedHero && heroSlot != null && heroSlot.isAttachedToWindow()) {
            heroItems.clear();
            heroItems.addAll(items.subList(0, Math.min(items.size(), 5)));
            renderHeroCard();
        }
        sectionSlot.addView(sectionHeader(ref.label));
        // Auto-promote catalogs whose returned metas are Nuvio/Xperience collection folders
        List<LibraryStore.AddonCollectionFolder> detectedFolders = new ArrayList<>();
        for (JSONObject item : items) {
            if (isCollectionMeta(item, ref.type)) {
                LibraryStore.AddonCollectionFolder f = LibraryStore.parseCollectionFolder(item, ref.addon.manifestUrl);
                if (f != null) detectedFolders.add(f);
            }
        }
        if (!detectedFolders.isEmpty() && detectedFolders.size() * 2 >= items.size()) {
            renderAddonCollectionFolderRow(sectionSlot, detectedFolders);
        } else {
            renderShelfItems(sectionSlot, items, ref.type);
        }
    }

    private void showShelfError(LinearLayout sectionSlot, CatalogRef ref, boolean seedHero, String errMsg) {
        if (isFinishing() || isDestroyed() || !"home".equals(activeTab) || !sectionSlot.isAttachedToWindow()) return;
        sectionSlot.removeAllViews();
        LinearLayout errRow = new LinearLayout(this);
        errRow.setOrientation(LinearLayout.HORIZONTAL);
        errRow.setGravity(Gravity.CENTER_VERTICAL);
        errRow.setBackground(roundedBg(surfaceColor, 10, dividerColor, 1));
        errRow.setPadding(dp(12), dp(8), dp(8), dp(8));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(8), 0, 0);
        errRow.addView(label(ref.label + " · " + errMsg, 11, false, textSecondary),
            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        Button retry = flatButton("Retry", accentColor);
        retry.setTextSize(11f);
        retry.setOnClickListener(v -> loadHomeCatalogShelf(sectionSlot, ref, seedHero));
        errRow.addView(retry);
        sectionSlot.addView(errRow, lp);
    }

    private void showStaleBanner() {
        if (isFinishing() || isDestroyed() || !"home".equals(activeTab)) return;
        if (homeStaleBannerShown || homeBannerSlot == null) return;
        homeStaleBannerShown = true;
        LinearLayout banner = new LinearLayout(this);
        banner.setOrientation(LinearLayout.HORIZONTAL);
        banner.setGravity(Gravity.CENTER_VERTICAL);
        banner.setBackground(roundedBg(surfaceColor, 10, accentColor, 1));
        banner.setPadding(dp(12), dp(7), dp(8), dp(7));
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.setMargins(0, 0, 0, dp(8));
        banner.addView(label("Offline · Showing cached catalogs", 11, false, textPrimary),
            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        Button refreshNow = flatButton("Refresh", accentColor);
        refreshNow.setTextSize(11f);
        refreshNow.setOnClickListener(v -> forceRefresh());
        banner.addView(refreshNow);
        homeBannerSlot.addView(banner, blp);
    }

    private void renderHeroCard() {
        if (heroSlot == null || heroItems.isEmpty()) return;
        main.removeCallbacks(heroAutoAdvance);
        heroSlot.removeAllViews();

        JSONObject item = heroItems.get(heroIndex % heroItems.size());
        String id = item.optString("id", "");
        String type = item.optString("type", "movie");
        String title = item.optString("name", "Featured");
        String poster = item.optString("poster", "");
        String bgUrl = item.optString("background", poster);
        String year = item.optString("releaseInfo", "");
        String rating = item.optString("imdbRating", "");

        FrameLayout card = new FrameLayout(this);
        card.setClipToOutline(true);
        card.setBackground(roundedBg(surfaceColor, 14, dividerColor, 1));
        int cardH = dp(200);

        ImageView backdrop = new ImageView(this);
        backdrop.setScaleType(ImageView.ScaleType.CENTER_CROP);
        card.addView(backdrop, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, cardH));
        PosterLoader.load(backdrop, !bgUrl.isEmpty() ? bgUrl : poster, Math.min(getResources().getDisplayMetrics().widthPixels, 720), dp(14));

        // Dark gradient scrim for crisp text contrast on any YouTube/Morphe theme
        View scrim = new View(this);
        scrim.setBackground(new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{Color.TRANSPARENT, Color.argb(120, 0, 0, 0), Color.argb(235, 8, 8, 10)}
        ));
        card.addView(scrim, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, cardH));

        LinearLayout overlay = new LinearLayout(this);
        overlay.setOrientation(LinearLayout.VERTICAL);
        overlay.setGravity(Gravity.BOTTOM);
        overlay.setPadding(dp(14), dp(12), dp(14), dp(12));

        TextView tView = label(title, 19, true, Color.WHITE);
        tView.setMaxLines(2);
        tView.setEllipsize(TextUtils.TruncateAt.END);
        overlay.addView(tView);

        StringBuilder metaLine = new StringBuilder();
        metaLine.append("series".equals(type) ? "Series" : "Movie");
        if (!year.isEmpty()) metaLine.append(" · ").append(year);
        if (!rating.isEmpty()) metaLine.append(" · ★ ").append(rating);
        TextView mView = label(metaLine.toString(), 11, false, Color.argb(220, 235, 235, 235));
        mView.setPadding(0, dp(3), 0, dp(10));
        overlay.addView(mView);

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);

        Button watchBtn = primaryRoundedButton("▶  Watch");
        watchBtn.setOnClickListener(v -> openDetailsDialog(id, type, title, poster, item));
        actions.addView(watchBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(36)));

        boolean saved = libraryStore.isSaved(id, type);
        Button saveBtn = new Button(this);
        saveBtn.setText(saved ? "✓ Saved" : "+ Save");
        saveBtn.setAllCaps(false);
        saveBtn.setTextSize(12f);
        saveBtn.setTextColor(Color.WHITE);
        saveBtn.setIncludeFontPadding(false);
        saveBtn.setGravity(Gravity.CENTER);
        saveBtn.setMinHeight(0);
        saveBtn.setMinimumHeight(0);
        saveBtn.setMinWidth(0);
        saveBtn.setMinimumWidth(0);
        saveBtn.setPadding(dp(14), dp(6), dp(14), dp(6));
        saveBtn.setBackground(roundedBg(Color.argb(140, 24, 24, 28), 10, Color.argb(90, 255, 255, 255), 1));
        saveBtn.setOnClickListener(v -> {
            LibraryStore.SavedItem si = new LibraryStore.SavedItem();
            si.id = id; si.type = type; si.name = title; si.poster = poster; si.year = year;
            si.rating = rating.isEmpty() ? "" : "IMDb " + rating;
            libraryStore.toggleSaved(si);
            renderHeroCard();
        });
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(36));
        slp.setMargins(dp(8), 0, 0, 0);
        actions.addView(saveBtn, slp);

        overlay.addView(actions);

        // Minimal carousel dots
        if (heroItems.size() > 1) {
            LinearLayout dots = new LinearLayout(this);
            dots.setOrientation(LinearLayout.HORIZONTAL);
            dots.setGravity(Gravity.CENTER_VERTICAL);
            dots.setPadding(0, dp(10), 0, 0);
            for (int i = 0; i < heroItems.size(); i++) {
                View dot = new View(this);
                boolean active = i == (heroIndex % heroItems.size());
                dot.setBackground(roundedBg(active ? accentColor : Color.argb(130, 255, 255, 255), 3, 0, 0));
                LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(active ? dp(18) : dp(6), dp(4));
                dlp.setMargins(0, 0, dp(5), 0);
                final int idx = i;
                dot.setOnClickListener(v -> {
                    heroIndex = idx;
                    renderHeroCard();
                });
                dots.addView(dot, dlp);
            }
            overlay.addView(dots);
        }

        card.addView(overlay, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, cardH));
        card.setOnClickListener(v -> openDetailsDialog(id, type, title, poster, item));
        heroSlot.addView(card);

        if (heroItems.size() > 1 && libraryStore.getAutoRotateHero()) {
            main.postDelayed(heroAutoAdvance, 6500L);
        }
    }

    private void renderShelfItems(LinearLayout parent, List<JSONObject> items, String fallbackType) {
        int shelfRows = libraryStore.getShelfRows();
        if (shelfRows <= 1) {
            HorizontalScrollView hsv = new HorizontalScrollView(this);
            hsv.setHorizontalScrollBarEnabled(false);
            hsv.setNestedScrollingEnabled(false);
            hsv.setOverScrollMode(View.OVER_SCROLL_NEVER);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            int limit = Math.min(items.size(), 16);
            for (int i = 0; i < limit; i++) {
                row.addView(posterCardFromMeta(items.get(i), fallbackType, false, 0));
            }
            hsv.addView(row);
            parent.addView(hsv);
            if (!items.isEmpty()) {
                String shelfKey = activeTab + "|" + fallbackType + "|" + items.get(0).optString("id", "");
                Integer x = shelfScrollMemory.get(shelfKey);
                if (x != null && x > 0) hsv.post(() -> hsv.scrollTo(x, 0));
                final int[] lastSavedX = {x != null ? x : 0};
                hsv.setOnScrollChangeListener((v, sx, sy, ox, oy) -> {
                    if (Math.abs(sx - lastSavedX[0]) > 24) {
                        lastSavedX[0] = sx;
                        shelfScrollMemory.put(shelfKey, sx);
                    }
                    PosterLoader.scheduleVisibilityCheck();
                });
            }
        } else {
            int maxItems = Math.min(items.size(), shelfRows * 3);
            renderPosterGrid(parent, items.subList(0, maxItems), fallbackType, null);
        }
    }

    // ==================== SEARCH & DISCOVER TAB ====================
    private void renderSearchTab() {
        LinearLayout searchBar = new LinearLayout(this);
        searchBar.setOrientation(LinearLayout.HORIZONTAL);
        searchBar.setGravity(Gravity.CENTER_VERTICAL);
        searchBar.setBackground(roundedBg(surfaceColor, 12, dividerColor, 1));
        searchBar.setPadding(dp(12), dp(4), dp(6), dp(4));

        EditText input = new EditText(this);
        input.setHint("Search movies, series...");
        input.setText(lastSearchQuery);
        input.setSingleLine(true);
        input.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        input.setTextSize(14f);
        input.setTextColor(textPrimary);
        input.setHintTextColor(textSecondary);
        input.setBackgroundColor(Color.TRANSPARENT);
        searchBar.addView(input, new LinearLayout.LayoutParams(0, dp(38), 1f));

        TextView clearBtn = label("×", 18, true, textSecondary);
        clearBtn.setPadding(dp(8), 0, dp(8), 0);
        clearBtn.setVisibility(lastSearchQuery.isEmpty() ? View.GONE : View.VISIBLE);
        searchBar.addView(clearBtn);

        Button goBtn = primaryRoundedButton("Go");
        goBtn.setTextSize(12f);
        goBtn.setPadding(dp(14), 0, dp(14), 0);
        searchBar.addView(goBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34)));

        bodyContainer.addView(searchBar);

        LinearLayout recentSlot = new LinearLayout(this);
        recentSlot.setOrientation(LinearLayout.VERTICAL);
        bodyContainer.addView(recentSlot);

        LinearLayout contentSlot = new LinearLayout(this);
        contentSlot.setOrientation(LinearLayout.VERTICAL);
        bodyContainer.addView(contentSlot);

        final boolean[] suppressWatcher = {false};
        final Runnable renderRecents = () -> {
            recentSlot.removeAllViews();
            if (!lastSearchQuery.isEmpty()) return;
            List<String> recents = libraryStore.getRecentSearches();
            if (recents.isEmpty()) return;
            LinearLayout rHead = new LinearLayout(this);
            rHead.setOrientation(LinearLayout.HORIZONTAL);
            rHead.setGravity(Gravity.CENTER_VERTICAL);
            rHead.setPadding(0, dp(10), 0, dp(4));
            rHead.addView(label("Recent searches", 12, true, textSecondary),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            Button clearRec = flatButton("Clear", textSecondary);
            clearRec.setTextSize(11f);
            clearRec.setOnClickListener(v -> {
                libraryStore.clearRecentSearches();
                recentSlot.removeAllViews();
            });
            rHead.addView(clearRec, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(28)));
            recentSlot.addView(rHead);

            HorizontalScrollView hsv = new HorizontalScrollView(this);
            hsv.setHorizontalScrollBarEnabled(false);
            LinearLayout chips = new LinearLayout(this);
            chips.setOrientation(LinearLayout.HORIZONTAL);
            for (String term : recents) {
                Button chip = outlineButton(term);
                chip.setTextSize(11f);
                chip.setOnClickListener(v -> {
                    suppressWatcher[0] = true;
                    input.setText(term);
                    input.setSelection(term.length());
                    suppressWatcher[0] = false;
                    lastSearchQuery = term;
                    libraryStore.addRecentSearch(term);
                    clearBtn.setVisibility(View.VISIBLE);
                    recentSlot.removeAllViews();
                    executeSearch(contentSlot, term);
                });
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(30));
                clp.setMargins(0, 0, dp(6), 0);
                chips.addView(chip, clp);
            }
            hsv.addView(chips);
            recentSlot.addView(hsv);
        };

        clearBtn.setOnClickListener(v -> {
            if (pendingSearchRunnable != null) main.removeCallbacks(pendingSearchRunnable);
            suppressWatcher[0] = true;
            input.setText("");
            suppressWatcher[0] = false;
            lastSearchQuery = "";
            clearBtn.setVisibility(View.GONE);
            renderRecents.run();
            renderDiscoverSection(contentSlot);
        });

        goBtn.setOnClickListener(v -> {
            if (pendingSearchRunnable != null) main.removeCallbacks(pendingSearchRunnable);
            hideKeyboard(input);
            String q = input.getText().toString().trim();
            if (q.isEmpty()) {
                lastSearchQuery = "";
                cancelActiveSearchRequests();
                clearBtn.setVisibility(View.GONE);
                renderRecents.run();
                renderDiscoverSection(contentSlot);
                return;
            }
            lastSearchQuery = q;
            libraryStore.addRecentSearch(q);
            clearBtn.setVisibility(View.VISIBLE);
            recentSlot.removeAllViews();
            executeSearch(contentSlot, q);
        });

        input.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                goBtn.performClick();
                return true;
            }
            return false;
        });

        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                if (suppressWatcher[0]) return;
                searchGeneration++;
                discoverGeneration++;
                if (pendingSearchRunnable != null) {
                    main.removeCallbacks(pendingSearchRunnable);
                    pendingSearchRunnable = null;
                }
                String q = s.toString().trim();
                clearBtn.setVisibility(q.isEmpty() ? View.GONE : View.VISIBLE);
                if (q.isEmpty()) {
                    lastSearchQuery = "";
                    renderRecents.run();
                    renderDiscoverSection(contentSlot);
                    return;
                }
                if (q.length() < 2) {
                    lastSearchQuery = "";
                    // Keep Discover & recents visible instead of flashing an empty warning on 1 character.
                    if (recentSlot.getChildCount() == 0) renderRecents.run();
                    if (contentSlot.getChildCount() == 0) renderDiscoverSection(contentSlot);
                    return;
                }
                pendingSearchRunnable = () -> {
                    if (!"search".equals(activeTab)) return;
                    lastSearchQuery = q;
                    recentSlot.removeAllViews();
                    executeSearch(contentSlot, q);
                };
                main.postDelayed(pendingSearchRunnable, 450L);
            }
        });

        if (!lastSearchQuery.isEmpty()) {
            executeSearch(contentSlot, lastSearchQuery);
        } else {
            renderRecents.run();
            renderDiscoverSection(contentSlot);
        }
    }

    private void cancelActiveSearchRequests() {
        synchronized (activeSearchFutures) {
            for (Future<?> f : activeSearchFutures) {
                try { f.cancel(true); } catch (Throwable ignored) {}
            }
            activeSearchFutures.clear();
        }
    }

    private void hideKeyboard(View view) {
        try {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null && view != null) imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        } catch (Throwable ignored) {}
    }

    private void executeSearch(LinearLayout target, String query) {
        final int requestId = ++searchGeneration;
        cancelActiveSearchRequests();
        target.removeAllViews();

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(0, dp(10), 0, dp(6));
        top.addView(label("Results for \"" + query + "\"", 14, true, textPrimary),
            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        Button backBtn = flatButton("Back to Discover", accentColor);
        backBtn.setTextSize(11f);
        backBtn.setOnClickListener(v -> {
            cancelActiveSearchRequests();
            lastSearchQuery = "";
            renderActiveTab();
        });
        top.addView(backBtn);
        target.addView(top);

        List<CatalogRef> searchRefs = collectSearchCatalogs();
        if (searchRefs.isEmpty()) {
            target.addView(label(
                "No enabled addon supports search. Install or enable a catalog addon like Cinemeta in Settings.",
                12, false, textSecondary
            ));
            return;
        }

        final TextView statusTv = label("Searching " + searchRefs.size() + " catalog" + (searchRefs.size() == 1 ? "" : "s") + "...", 12, false, textSecondary);
        statusTv.setPadding(0, 0, 0, dp(6));
        target.addView(statusTv);

        final LinearLayout resultsBox = new LinearLayout(this);
        resultsBox.setOrientation(LinearLayout.VERTICAL);
        target.addView(resultsBox);

        if (isFinishing() || isDestroyed() || searchExecutor.isShutdown()) return;
        searchExecutor.execute(() -> {
            CompletionService<StremioClient.Result<JSONObject>> ecs =
                new ExecutorCompletionService<>(searchFanoutPool);
            List<Future<StremioClient.Result<JSONObject>>> futures = new ArrayList<>();
            try {
                for (CatalogRef ref : searchRefs) {
                    Future<StremioClient.Result<JSONObject>> f = ecs.submit(() ->
                        client.fetchCatalog(ref.addon.manifestUrl, ref.type, ref.id, null, query)
                    );
                    futures.add(f);
                    synchronized (activeSearchFutures) {
                        activeSearchFutures.add(f);
                    }
                }
            } catch (Throwable ignored) {
                return;
            }

            List<JSONObject> found = new ArrayList<>();
            Set<String> seenIds = new HashSet<>();
            int failed = 0;
            int done = 0;
            long deadline = System.currentTimeMillis() + 5500L;

            for (int i = 0; i < futures.size(); i++) {
                if (requestId != searchGeneration || isFinishing() || isDestroyed()) break;
                long rem = Math.max(80L, deadline - System.currentTimeMillis());
                if (System.currentTimeMillis() >= deadline) break;
                Future<StremioClient.Result<JSONObject>> completed = null;
                try {
                    completed = ecs.poll(rem, TimeUnit.MILLISECONDS);
                } catch (InterruptedException ie) {
                    break;
                }
                if (completed == null) break;
                done++;
                StremioClient.Result<JSONObject> res = null;
                try { res = completed.get(); } catch (Throwable ignored) {}
                if (res == null || res.data == null) {
                    failed++;
                    continue;
                }
                JSONArray metas = res.data.optJSONArray("metas");
                if (metas == null) continue;
                int addedNow = 0;
                for (int j = 0; j < metas.length(); j++) {
                    JSONObject m = metas.optJSONObject(j);
                    if (m == null) continue;
                    String id = m.optString("id", "");
                    String identity = m.optString("type", "movie") + ":" + id;
                    if (!id.isEmpty() && !seenIds.add(identity)) continue;
                    found.add(m);
                    addedNow++;
                }
                if (addedNow > 0) {
                    final List<JSONObject> snapshot = new ArrayList<>(found.subList(0, Math.min(found.size(), 36)));
                    final int fDone = done;
                    final int fTotal = futures.size();
                    main.post(() -> {
                        if (isFinishing() || isDestroyed() || !"search".equals(activeTab)
                            || requestId != searchGeneration) return;
                        statusTv.setText(fDone < fTotal
                            ? ("Found " + snapshot.size() + " · checking remaining addons...")
                            : (snapshot.size() + " result" + (snapshot.size() == 1 ? "" : "s")));
                        resultsBox.removeAllViews();
                        renderPosterGrid(resultsBox, snapshot, "movie", null);
                    });
                }
            }

            synchronized (activeSearchFutures) {
                activeSearchFutures.removeAll(futures);
            }
            for (Future<?> f : futures) {
                try { f.cancel(true); } catch (Throwable ignored) {}
            }

            final List<JSONObject> finalList = new ArrayList<>(found.subList(0, Math.min(found.size(), 36)));
            final int finalFailed = failed;
            final int finalTotal = futures.size();
            main.post(() -> {
                if (isFinishing() || isDestroyed() || !"search".equals(activeTab)
                    || requestId != searchGeneration) return;
                if (finalList.isEmpty()) {
                    statusTv.setVisibility(View.GONE);
                    resultsBox.removeAllViews();
                    boolean isTimeoutOrFail = finalFailed >= finalTotal && finalTotal > 0;
                    String msg = isTimeoutOrFail
                        ? "Search timed out or addons were unreachable. Check your connection or try again."
                        : "No matches found across your addons.";
                    resultsBox.addView(label(msg, 13, false, textSecondary));
                    if (isTimeoutOrFail) {
                        Button retryBtn = outlineButton("Retry search");
                        retryBtn.setOnClickListener(v -> executeSearch(target, query));
                        LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT, dp(36)
                        );
                        rLp.setMargins(0, dp(10), 0, 0);
                        resultsBox.addView(retryBtn, rLp);
                    }
                    return;
                }
                statusTv.setText(finalList.size() + " result" + (finalList.size() == 1 ? "" : "s"));
                if (resultsBox.getChildCount() == 0) {
                    renderPosterGrid(resultsBox, finalList, "movie", null);
                }
            });
        });
    }

    private void renderDiscoverSection(LinearLayout target) {
        target.removeAllViews();
        target.addView(sectionHeader("Discover"));

        if (addons.isEmpty()) {
            target.addView(label("Install a Stremio addon in Settings to browse Discover catalogs.", 13, false, textSecondary));
            return;
        }

        // Dynamic catalog type filter (All / Movies / Series + any custom addon types like Anime, TV)
        List<String> extraTypes = new ArrayList<>();
        for (CatalogRef cr : collectCatalogs("all", true)) {
            if (!"movie".equals(cr.type) && !"series".equals(cr.type) && !extraTypes.contains(cr.type)) {
                extraTypes.add(cr.type);
            }
        }
        List<String[]> typeOpts = new ArrayList<>();
        typeOpts.add(new String[]{"all", "All"});
        typeOpts.add(new String[]{"movie", "Movies"});
        typeOpts.add(new String[]{"series", "Series"});
        for (String et : extraTypes) {
            String cap = et.length() > 1 ? Character.toUpperCase(et.charAt(0)) + et.substring(1) : et.toUpperCase();
            typeOpts.add(new String[]{et, cap});
        }
        target.addView(segmentedRow(
            typeOpts.toArray(new String[0][]),
            discoverType,
            val -> {
                discoverType = val;
                discoverCatalogIdx = 0;
                renderDiscoverSection(target);
            }
        ));

        List<CatalogRef> catalogs = collectCatalogs(discoverType);
        if (catalogs.isEmpty()) {
            target.addView(label("No matching catalogs for this filter.", 13, false, textSecondary));
            return;
        }
        if (discoverCatalogIdx >= catalogs.size()) discoverCatalogIdx = 0;

        // Catalog Source & Sort spinners side-by-side
        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        controls.setPadding(0, dp(8), 0, dp(6));

        String[] sourceNames = new String[catalogs.size()];
        for (int i = 0; i < catalogs.size(); i++) sourceNames[i] = catalogs.get(i).label;
        Spinner sourceSpinner = styledSpinner(sourceNames, discoverCatalogIdx);
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(0, dp(38), 1.35f);
        sLp.setMargins(0, 0, dp(6), 0);
        controls.addView(sourceSpinner, sLp);

        final String[] sortKeys = {"featured", "rating", "newest"};
        final String[] sortLabels = {"Featured", "Top rated", "Newest"};
        int sortIdx = "rating".equals(discoverSort) ? 1 : ("newest".equals(discoverSort) ? 2 : 0);
        Spinner sortSpinner = styledSpinner(sortLabels, sortIdx);
        controls.addView(sortSpinner, new LinearLayout.LayoutParams(0, dp(38), 1f));
        target.addView(controls);

        // Genre chips row
        HorizontalScrollView genreScroll = new HorizontalScrollView(this);
        genreScroll.setHorizontalScrollBarEnabled(false);
        genreScroll.setPadding(0, dp(2), 0, dp(8));
        LinearLayout genreRow = new LinearLayout(this);
        genreRow.setOrientation(LinearLayout.HORIZONTAL);
        for (String g : DISCOVER_GENRES) {
            boolean active = g.equals(discoverGenre);
            Button chip = new Button(this);
            chip.setText(g);
            chip.setAllCaps(false);
            chip.setTextSize(11f);
            chip.setTextColor(active ? Color.WHITE : textPrimary);
            chip.setIncludeFontPadding(false);
            chip.setGravity(Gravity.CENTER);
            chip.setMinHeight(0);
            chip.setMinimumHeight(0);
            chip.setMinWidth(0);
            chip.setMinimumWidth(0);
            chip.setPadding(dp(12), dp(5), dp(12), dp(5));
            chip.setBackground(roundedBg(active ? accentColor : surfaceColor, 10, active ? 0 : dividerColor, active ? 0 : 1));
            chip.setOnClickListener(v -> {
                discoverGenre = g;
                renderDiscoverSection(target);
            });
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(30));
            clp.setMargins(0, 0, dp(6), 0);
            genreRow.addView(chip, clp);
        }
        genreScroll.addView(genreRow);
        target.addView(genreScroll);

        LinearLayout gridSlot = new LinearLayout(this);
        gridSlot.setOrientation(LinearLayout.VERTICAL);
        target.addView(gridSlot);

        CatalogRef chosen = catalogs.get(discoverCatalogIdx);
        loadDiscoverGrid(gridSlot, chosen);

        sourceSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            boolean init = true;
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                if (init) { init = false; return; }
                discoverCatalogIdx = pos;
                loadDiscoverGrid(gridSlot, catalogs.get(pos));
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        sortSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            boolean init = true;
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                if (init) { init = false; return; }
                discoverSort = sortKeys[pos];
                loadDiscoverGrid(gridSlot, catalogs.get(discoverCatalogIdx));
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void loadDiscoverGrid(LinearLayout gridSlot, CatalogRef ref) {
        final int requestId = ++discoverGeneration;
        gridSlot.removeAllViews();
        gridSlot.addView(label("Loading " + ref.label + "...", 12, false, textSecondary));
        final String genre = "All".equals(discoverGenre) ? null : discoverGenre;
        final String sort = discoverSort;

        safeExec(() -> {
            StremioClient.Result<JSONObject> res =
                client.fetchCatalog(ref.addon.manifestUrl, ref.type, ref.id, genre, null);
            JSONArray metas = res.data != null ? res.data.optJSONArray("metas") : null;
            List<JSONObject> list = new ArrayList<>();
            if (metas != null) {
                for (int i = 0; i < metas.length(); i++) {
                    JSONObject m = metas.optJSONObject(i);
                    if (m != null) list.add(m);
                }
            }
            if ("rating".equals(sort)) {
                list.sort((a, b) -> Double.compare(parseRating(b.optString("imdbRating", "0")), parseRating(a.optString("imdbRating", "0"))));
            } else if ("newest".equals(sort)) {
                list.sort((a, b) -> Integer.compare(parseYear(b.optString("releaseInfo", "0")), parseYear(a.optString("releaseInfo", "0"))));
            }
            main.post(() -> {
                if (isFinishing() || isDestroyed() || !"search".equals(activeTab)
                    || requestId != discoverGeneration) return;
                gridSlot.removeAllViews();
                if (list.isEmpty()) {
                    gridSlot.addView(label("No titles found for this filter.", 13, false, textSecondary));
                    return;
                }
                renderPosterGrid(gridSlot, list.subList(0, Math.min(list.size(), 30)), ref.type, null);
            });
        });
    }

    // ==================== LIBRARY TAB ====================
    private void renderLibraryTab() {
        // Continue Watching moved to Library top row with progress bar
        List<LibraryStore.ProgressItem> cw = libraryStore.getContinueWatching();
        if (!cw.isEmpty()) {
            bodyContainer.addView(sectionHeader("Continue watching"));
            HorizontalScrollView hsv = new HorizontalScrollView(this);
            hsv.setHorizontalScrollBarEnabled(false);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (LibraryStore.ProgressItem p : cw) {
                int pct = p.durationMs > 0 ? (int) Math.min(100, (p.positionMs * 100L) / p.durationMs) : 0;
                JSONObject o = new JSONObject();
                try {
                    o.put("id", p.metaId);
                    o.put("type", p.type);
                    o.put("name", p.name);
                    o.put("poster", p.poster);
                    o.put("releaseInfo", p.episodeLabel != null && !p.episodeLabel.isEmpty() ? p.episodeLabel : pct + "% watched");
                } catch (Throwable ignored) {}
                FrameLayout cwCell = new FrameLayout(this);
                View cwCard = posterCardFromMeta(o, p.type, false, Math.max(4, pct));
                cwCell.addView(cwCard);
                TextView dismissBtn = label("×", 13, true, Color.WHITE);
                dismissBtn.setGravity(Gravity.CENTER);
                dismissBtn.setBackground(roundedBg(Color.argb(200, 18, 18, 22), 12, 0, 0));
                final String rmVideoId = p.videoId;
                dismissBtn.setOnClickListener(v -> {
                    libraryStore.removeProgress(rmVideoId);
                    renderActiveTab();
                });
                FrameLayout.LayoutParams dLp = new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.TOP | Gravity.END);
                dLp.setMargins(0, dp(4), dp(12), 0);
                cwCell.addView(dismissBtn, dLp);
                row.addView(cwCell);
            }
            hsv.addView(row);
            bodyContainer.addView(hsv);
        }

        // Downloads tracker & Wi-Fi only safeguard inside Library tab
        LinearLayout dlHdr = new LinearLayout(this);
        dlHdr.setOrientation(LinearLayout.HORIZONTAL);
        dlHdr.setGravity(Gravity.CENTER_VERTICAL);
        dlHdr.setPadding(0, dp(cw.isEmpty() ? 4 : 14), 0, dp(7));
        dlHdr.addView(label("Downloads", 14, true, textPrimary),
            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final boolean wifiOnly = libraryStore.getWifiOnlyDownloads();
        Button wifiChip = outlineButton(wifiOnly ? "Wi-Fi only: ON" : "Wi-Fi only: OFF");
        wifiChip.setTextSize(11f);
        wifiChip.setTextColor(wifiOnly ? accentColor : textSecondary);
        wifiChip.setPadding(dp(10), 0, dp(10), 0);
        wifiChip.setOnClickListener(v -> {
            boolean next = !libraryStore.getWifiOnlyDownloads();
            libraryStore.setWifiOnlyDownloads(next);
            Toast.makeText(
                this,
                next ? "New downloads will wait for Wi-Fi" : "New downloads allowed on mobile data",
                Toast.LENGTH_SHORT
            ).show();
            renderActiveTab();
        });
        dlHdr.addView(wifiChip, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(30)));
        bodyContainer.addView(dlHdr);

        libraryDownloadsWrap = new LinearLayout(this);
        libraryDownloadsWrap.setOrientation(LinearLayout.VERTICAL);
        bodyContainer.addView(libraryDownloadsWrap);
        main.removeCallbacks(downloadsPollRunnable);
        if (refreshLibraryDownloads()) {
            main.postDelayed(downloadsPollRunnable, 1500L);
        }

        // Saved Library 3-column grid with sort controls
        List<LibraryStore.SavedItem> saved = new ArrayList<>(libraryStore.getSavedItems());
        String libSort = libraryStore.getLibrarySort();
        if ("title".equals(libSort)) {
            saved.sort((a, b) -> (a.name != null ? a.name : "").compareToIgnoreCase(b.name != null ? b.name : ""));
        } else if ("year".equals(libSort)) {
            saved.sort((a, b) -> Integer.compare(parseYear(b.year != null ? b.year : "0"), parseYear(a.year != null ? a.year : "0")));
        }

        LinearLayout savedHeader = new LinearLayout(this);
        savedHeader.setOrientation(LinearLayout.HORIZONTAL);
        savedHeader.setGravity(Gravity.CENTER_VERTICAL);
        savedHeader.setPadding(0, dp(14), 0, dp(7));
        savedHeader.addView(label("Saved library (" + saved.size() + ")", 14, true, textPrimary),
            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        bodyContainer.addView(savedHeader);

        if (!saved.isEmpty()) {
            bodyContainer.addView(segmentedRow(
                new String[][]{{"recent", "Recent"}, {"title", "A–Z"}, {"year", "Year"}},
                libSort,
                val -> {
                    libraryStore.setLibrarySort(val);
                    renderActiveTab();
                }
            ));
            bodyContainer.addView(spacer(8));
        }

        if (saved.isEmpty()) {
            bodyContainer.addView(label("No saved titles yet. Tap + Save on any movie or series.", 13, false, textSecondary));
            return;
        }
        List<JSONObject> metas = new ArrayList<>();
        for (LibraryStore.SavedItem si : saved) {
            try {
                JSONObject o = new JSONObject();
                o.put("id", si.id);
                o.put("type", si.type);
                o.put("name", si.name);
                o.put("poster", si.poster);
                o.put("releaseInfo", si.year != null ? si.year : "");
                metas.add(o);
            } catch (Throwable ignored) {}
        }
        renderPosterGrid(bodyContainer, metas, "movie", null);
    }

    /** Refreshes the Downloads list inside Library tab. Returns true if any download is still active. */
    private boolean refreshLibraryDownloads() {
        if (libraryDownloadsWrap == null) return false;
        libraryDownloadsWrap.removeAllViews();

        List<LibraryStore.DownloadRecord> records = libraryStore.getDownloads();
        if (records.isEmpty()) {
            LinearLayout emptyCard = settingsCard();
            emptyCard.setPadding(dp(12), dp(10), dp(12), dp(10));
            emptyCard.addView(label("No downloads yet. Long-press any source on a Details page to save it offline.", 12, false, textSecondary));
            libraryDownloadsWrap.addView(emptyCard);
            return false;
        }

        DownloadManager dm = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
        boolean hasActive = false;

        for (LibraryStore.DownloadRecord rec : records) {
            int status = -1;
            long downloaded = 0L;
            long total = -1L;
            int reason = 0;
            if (dm != null) {
                Cursor c = null;
                try {
                    DownloadManager.Query q = new DownloadManager.Query().setFilterById(rec.downloadId);
                    c = dm.query(q);
                    if (c != null && c.moveToFirst()) {
                        status = c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS));
                        downloaded = c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR));
                        total = c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES));
                        reason = c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_REASON));
                    }
                } catch (Throwable ignored) {
                } finally {
                    if (c != null) try { c.close(); } catch (Throwable ignored) {}
                }
            }

            boolean isActive = status == DownloadManager.STATUS_RUNNING
                || status == DownloadManager.STATUS_PENDING
                || status == DownloadManager.STATUS_PAUSED;
            if (isActive) hasActive = true;

            LinearLayout card = settingsCard();
            card.setPadding(dp(12), dp(10), dp(12), dp(10));
            LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            );
            cLp.setMargins(0, 0, 0, dp(8));
            card.setLayoutParams(cLp);

            LinearLayout topRow = new LinearLayout(this);
            topRow.setOrientation(LinearLayout.HORIZONTAL);
            topRow.setGravity(Gravity.CENTER_VERTICAL);
            TextView titleTv = label(
                rec.title != null && !rec.title.isEmpty() ? rec.title : rec.fileName,
                13, true, textPrimary
            );
            titleTv.setSingleLine(true);
            titleTv.setEllipsize(TextUtils.TruncateAt.END);
            topRow.addView(titleTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            String statusLabel;
            int statusColor = textSecondary;
            int pct = (total > 0L) ? (int) Math.min(100L, (downloaded * 100L) / total) : -1;
            if (status == DownloadManager.STATUS_SUCCESSFUL) {
                statusLabel = "Completed";
                statusColor = Color.rgb(74, 222, 128);
            } else if (status == DownloadManager.STATUS_RUNNING) {
                statusLabel = pct >= 0 ? ("Downloading " + pct + "%") : "Downloading…";
                statusColor = accentColor;
            } else if (status == DownloadManager.STATUS_PENDING) {
                statusLabel = "Queued";
            } else if (status == DownloadManager.STATUS_PAUSED) {
                statusLabel = (reason == DownloadManager.PAUSED_QUEUED_FOR_WIFI)
                    ? "Waiting for Wi-Fi"
                    : "Paused";
            } else if (status == DownloadManager.STATUS_FAILED) {
                statusLabel = "Failed";
                statusColor = Color.rgb(248, 113, 113);
            } else {
                statusLabel = "Removed";
            }
            TextView stTv = label(statusLabel, 11, true, statusColor);
            stTv.setPadding(dp(8), 0, 0, 0);
            topRow.addView(stTv);
            card.addView(topRow);

            String meta = (rec.quality != null && !rec.quality.isEmpty() ? rec.quality + " · " : "")
                + (rec.addonName != null && !rec.addonName.isEmpty() ? rec.addonName : "HTTP");
            if (downloaded > 0L || total > 0L) {
                meta += " · " + formatDownloadBytes(downloaded)
                    + (total > 0L ? (" / " + formatDownloadBytes(total)) : "");
            }
            TextView metaTv = label(meta, 11, false, textSecondary);
            metaTv.setSingleLine(true);
            metaTv.setEllipsize(TextUtils.TruncateAt.END);
            metaTv.setPadding(0, dp(2), 0, dp(6));
            card.addView(metaTv);

            if (isActive) {
                ProgressBar bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
                bar.setMax(100);
                bar.setIndeterminate(pct < 0);
                if (pct >= 0) bar.setProgress(pct);
                bar.setProgressTintList(ColorStateList.valueOf(accentColor));
                bar.setProgressBackgroundTintList(ColorStateList.valueOf(dividerColor));
                LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(6));
                bLp.setMargins(0, 0, 0, dp(8));
                card.addView(bar, bLp);
            }

            LinearLayout actions = new LinearLayout(this);
            actions.setOrientation(LinearLayout.HORIZONTAL);
            actions.setGravity(Gravity.END);
            if (status == DownloadManager.STATUS_SUCCESSFUL && dm != null) {
                final long dlId = rec.downloadId;
                Button playBtn = primaryRoundedButton("Play");
                playBtn.setTextSize(11f);
                playBtn.setPadding(dp(14), 0, dp(14), 0);
                playBtn.setOnClickListener(v -> openCompletedDownload(dm, dlId));
                LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(30));
                pLp.setMargins(0, 0, dp(6), 0);
                actions.addView(playBtn, pLp);
            }
            final long rmId = rec.downloadId;
            final boolean rmCancel = isActive;
            Button rmBtn = outlineButton(rmCancel ? "Cancel" : "Remove");
            rmBtn.setTextSize(11f);
            rmBtn.setPadding(dp(12), 0, dp(12), 0);
            rmBtn.setOnClickListener(v -> {
                if (dm != null) {
                    try { dm.remove(rmId); } catch (Throwable ignored) {}
                }
                libraryStore.removeDownload(rmId);
                refreshLibraryDownloads();
            });
            actions.addView(rmBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(30)));
            card.addView(actions);
            libraryDownloadsWrap.addView(card);
        }
        return hasActive;
    }

    private void openCompletedDownload(DownloadManager dm, long downloadId) {
        try {
            Uri uri = dm.getUriForDownloadedFile(downloadId);
            if (uri == null) {
                Toast.makeText(this, "Downloaded file not found.", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent view = new Intent(Intent.ACTION_VIEW);
            view.setDataAndType(uri, "video/*");
            view.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(view);
        } catch (Throwable t) {
            Toast.makeText(this, "No video app found to open this file.", Toast.LENGTH_SHORT).show();
        }
    }

    private static String formatDownloadBytes(long bytes) {
        if (bytes <= 0L) return "0 MB";
        double mb = bytes / (1024.0 * 1024.0);
        if (mb >= 1024.0) return String.format(java.util.Locale.US, "%.2f GB", mb / 1024.0);
        if (mb >= 10.0) return Math.round(mb) + " MB";
        return String.format(java.util.Locale.US, "%.1f MB", mb);
    }

    // ==================== SETTINGS TAB (ORGANIZED HUB + 6 SUB-PAGES) ====================
    private String settingsHeaderTitle(String page) {
        if (page == null) return "Settings";
        switch (page) {
            case "appearance": return "Appearance";
            case "home": return "Home & Layout";
            case "addons": return "Addons & Sources";
            case "playback": return "Playback & Player";
            case "languages": return "Audio & Subtitles";
            case "data": return "Data & Storage";
            default: return "Settings";
        }
    }

    private String formatBytes(long bytes) {
        if (bytes < 1024L) return bytes + " B";
        double kb = bytes / 1024.0;
        if (kb < 1024.0) return String.format(java.util.Locale.US, "%.0f KB", kb);
        return String.format(java.util.Locale.US, "%.1f MB", kb / 1024.0);
    }

    private String themeDisplayName(String mode) {
        if ("dark".equals(mode)) return "Dark";
        if ("amoled".equals(mode)) return "AMOLED";
        if ("light".equals(mode)) return "Light";
        return "Auto (" + (darkMode ? "Dark" : "Light") + ")";
    }

    private String streamSortDisplay(String sort) {
        if ("size".equals(sort)) return "Smallest";
        if ("addon".equals(sort)) return "Addon";
        return "Quality";
    }

    private void refreshCacheStatsAsync(Runnable onDone) {
        safeExec(() -> {
            long[] p = PosterLoader.getCacheStats(this);
            long[] c = StremioClient.getCacheStats(this);
            cachedPosterStats = p[0] + " files · " + formatBytes(p[1]);
            cachedCatalogStats = c[0] + " files · " + formatBytes(c[1]);
            cachedStorageSummary = formatBytes(p[1] + c[1]);
            main.post(() -> {
                if (!isFinishing() && !isDestroyed() && onDone != null) onDone.run();
            });
        });
    }

    private void renderSettingsTab() {
        if (settingsPage == null) {
            renderSettingsRoot();
            return;
        }
        switch (settingsPage) {
            case "appearance": renderAppearancePage(); break;
            case "home": renderHomePage(); break;
            case "addons": renderAddonsPage(); break;
            case "playback": renderPlaybackPage(); break;
            case "languages": renderLanguagePage(); break;
            default: renderDataPage(); break;
        }
    }

    private void openSettingsPage(String page) {
        settingsPage = page;
        scrollMemory.remove(screenKey());
        renderActiveTab();
        if (mainScroll != null) mainScroll.scrollTo(0, 0);
    }

    private void renderSettingsRoot() {
        int enabledAddons = 0;
        for (LoadedAddon a : addons) {
            if (addonStore.isEnabled(a.manifestUrl)) enabledAddons++;
        }
        int savedCount = libraryStore.getSavedCount();
        List<HomeRow> allRows = homeRows();
        int totalCatalogs = allRows.size();
        int visibleCatalogs = 0;
        for (HomeRow r : allRows) {
            if (!libraryStore.isCatalogHidden(r.key)) visibleCatalogs++;
        }

        // Top compact overview metrics card
        LinearLayout summaryCard = new LinearLayout(this);
        summaryCard.setOrientation(LinearLayout.HORIZONTAL);
        GradientDrawable sumBg = new GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            darkMode
                ? new int[]{Color.parseColor("#211216"), surfaceColor}
                : new int[]{Color.parseColor("#FFF2F4"), surfaceColor}
        );
        sumBg.setCornerRadius(dp(14));
        sumBg.setStroke(dp(1), dividerColor);
        summaryCard.setBackground(sumBg);
        summaryCard.setPadding(dp(10), dp(14), dp(10), dp(14));

        final TextView cacheStatTv = label(cachedStorageSummary.isEmpty() ? "…" : cachedStorageSummary, 16, true, textPrimary);
        summaryCard.addView(statTile(String.valueOf(enabledAddons), "Addons", null));
        summaryCard.addView(statDivider());
        summaryCard.addView(statTile(String.valueOf(savedCount), "Saved", null));
        summaryCard.addView(statDivider());
        summaryCard.addView(statTile(null, "Cache", cacheStatTv));
        bodyContainer.addView(summaryCard);

        final TextView storageRowValue = label(cachedStorageSummary.isEmpty() ? "View" : cachedStorageSummary, 11, false, textSecondary);
        refreshCacheStatsAsync(() -> {
            if ("settings".equals(activeTab) && settingsPage == null) {
                cacheStatTv.setText(cachedStorageSummary);
                storageRowValue.setText(cachedStorageSummary);
            }
        });

        // Group 1: General
        bodyContainer.addView(sectionHeader("General"));
        LinearLayout generalCard = settingsCard();
        generalCard.setPadding(dp(12), dp(4), dp(12), dp(4));
        generalCard.addView(settingsNavRow(
            "◐", "Appearance", "Theme and poster density",
            themeDisplayName(libraryStore.getThemeMode()) + " · " + (libraryStore.getCompactPosters() ? "Compact" : "Standard"),
            null, () -> openSettingsPage("appearance")
        ));
        generalCard.addView(divider());
        generalCard.addView(settingsNavRow(
            "⌂", "Home & Layout", "Shelf rows, hero and catalog visibility",
            libraryStore.getShelfRows() + (libraryStore.getShelfRows() == 1 ? " row" : " rows")
                + (totalCatalogs > 0 ? " · " + visibleCatalogs + "/" + totalCatalogs : ""),
            null, () -> openSettingsPage("home")
        ));
        generalCard.addView(divider());
        generalCard.addView(settingsNavRow(
            "⊞", "Addons & Sources", "Install, reorder and test manifest links",
            enabledAddons + " active",
            null, () -> openSettingsPage("addons")
        ));
        bodyContainer.addView(generalCard);

        // Group 2: Playback
        bodyContainer.addView(sectionHeader("Playback"));
        LinearLayout playbackCard = settingsCard();
        playbackCard.setPadding(dp(12), dp(4), dp(12), dp(4));
        playbackCard.addView(settingsNavRow(
            "▶", "Playback & Player", "Stream sorting, seek step and buffering",
            streamSortDisplay(libraryStore.getStreamSort()) + " · " + libraryStore.getDoubleTapSeekSec() + "s",
            null, () -> openSettingsPage("playback")
        ));
        playbackCard.addView(divider());
        playbackCard.addView(settingsNavRow(
            "CC", "Audio & Subtitles", "Languages, text size, color and preview",
            languageLabel(libraryStore.getSubLang()),
            null, () -> openSettingsPage("languages")
        ));
        bodyContainer.addView(playbackCard);

        // Group 3: Storage & Info
        bodyContainer.addView(sectionHeader("Storage & Info"));
        LinearLayout storageCard = settingsCard();
        storageCard.setPadding(dp(12), dp(4), dp(12), dp(4));
        storageCard.addView(settingsNavRow(
            "⛁", "Data & Storage", "Backup, restore, cache cleanup and reset",
            null, storageRowValue, () -> openSettingsPage("data")
        ));
        bodyContainer.addView(storageCard);

        TextView footer = label("TubeStream for YouTube · Target YT 21.35.448", 11, false, textSecondary);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(16), 0, dp(6));
        bodyContainer.addView(footer);
    }

    private View statTile(String value, String caption, TextView customValueView) {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER);
        TextView valTv = customValueView != null ? customValueView : label(value, 16, true, textPrimary);
        valTv.setIncludeFontPadding(false);
        col.addView(valTv);
        TextView capTv = label(caption, 11, false, textSecondary);
        capTv.setIncludeFontPadding(false);
        capTv.setPadding(0, dp(3), 0, 0);
        col.addView(capTv);
        col.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return col;
    }

    private View statDivider() {
        View v = new View(this);
        v.setBackgroundColor(dividerColor);
        v.setLayoutParams(new LinearLayout.LayoutParams(1, dp(28)));
        return v;
    }

    private View settingsNavRow(
        String iconGlyph, String title, String sub, String valueText, TextView customValue, Runnable onClick
    ) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(56));
        row.setPadding(dp(4), dp(11), dp(4), dp(11));
        HostUiBridge.applyBoundedRipple(row);

        TextView badge = label(iconGlyph, iconGlyph.length() > 1 ? 10 : 14, true, accentColor);
        badge.setIncludeFontPadding(false);
        badge.setGravity(Gravity.CENTER);
        badge.setBackground(roundedBg(
            darkMode ? Color.argb(38, 255, 0, 51) : Color.argb(24, 255, 0, 51),
            10, 0, 0
        ));
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(dp(34), dp(34));
        bLp.setMargins(0, 0, dp(12), 0);
        row.addView(badge, bLp);

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(label(title, 13, true, textPrimary));
        TextView subTv = label(sub, 11, false, textSecondary);
        subTv.setSingleLine(true);
        subTv.setEllipsize(TextUtils.TruncateAt.END);
        subTv.setPadding(0, dp(1), 0, 0);
        texts.addView(subTv);
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView valTv = customValue != null ? customValue : (valueText != null ? label(valueText, 11, false, textSecondary) : null);
        if (valTv != null) {
            valTv.setIncludeFontPadding(false);
            valTv.setSingleLine(true);
            valTv.setPadding(dp(8), 0, dp(6), 0);
            row.addView(valTv);
        }

        TextView chev = label("›", 18, false, textSecondary);
        chev.setIncludeFontPadding(false);
        row.addView(chev);

        row.setOnClickListener(v -> onClick.run());
        return row;
    }

    private void renderAppearancePage() {
        bodyContainer.addView(sectionHeader("Theme & Display"));
        LinearLayout appCard = settingsCard();
        appCard.addView(label("Theme", 13, true, textPrimary));
        appCard.addView(spacer(6));
        appCard.addView(segmentedRow(
            new String[][]{{"auto", "Auto"}, {"dark", "Dark"}, {"amoled", "AMOLED"}, {"light", "Light"}},
            libraryStore.getThemeMode(),
            val -> {
                if (!val.equals(libraryStore.getThemeMode())) {
                    libraryStore.setThemeMode(val);
                    recreate();
                }
            }
        ));
        appCard.addView(spacer(5));
        appCard.addView(label(
            "Auto follows YouTube's active theme (currently detected: " + (darkMode ? "Dark" : "Light") + ").",
            11, false, textSecondary
        ));
        appCard.addView(spacer(10));
        appCard.addView(divider());
        appCard.addView(spacer(10));
        appCard.addView(label("Poster size", 13, true, textPrimary));
        appCard.addView(spacer(6));
        appCard.addView(segmentedRow(
            new String[][]{{"standard", "Standard"}, {"compact", "Compact"}},
            libraryStore.getCompactPosters() ? "compact" : "standard",
            val -> libraryStore.setCompactPosters("compact".equals(val))
        ));
        appCard.addView(spacer(5));
        appCard.addView(label("Compact fits more posters per shelf on smaller screens.", 11, false, textSecondary));
        appCard.addView(spacer(10));
        appCard.addView(divider());
        appCard.addView(toggleRow("Show poster titles", "Display title text under each poster",
            libraryStore.getShowPosterTitles(), v -> libraryStore.setShowPosterTitles(v)));
        appCard.addView(divider());
        appCard.addView(toggleRow("Show poster year", "Display release year under each poster",
            libraryStore.getShowPosterYear(), v -> libraryStore.setShowPosterYear(v)));
        bodyContainer.addView(appCard);
    }

    private void renderHomePage() {
        bodyContainer.addView(sectionHeader("Layout"));
        LinearLayout layoutCard = settingsCard();
        layoutCard.addView(label("Shelf rows per catalog", 13, true, textPrimary));
        layoutCard.addView(spacer(6));
        layoutCard.addView(segmentedRow(
            new String[][]{{"1", "1"}, {"2", "2"}, {"3", "3"}, {"4", "4"}},
            String.valueOf(libraryStore.getShelfRows()),
            val -> libraryStore.setShelfRows(Integer.parseInt(val))
        ));
        layoutCard.addView(spacer(6));
        layoutCard.addView(toggleRow("Hide watched titles", "Skip completed items on Home",
            libraryStore.getHideWatched(), v -> libraryStore.setHideWatched(v)));
        layoutCard.addView(divider());
        layoutCard.addView(toggleRow("Auto-rotate hero", "Cycle featured titles automatically on Home",
            libraryStore.getAutoRotateHero(), v -> libraryStore.setAutoRotateHero(v)));
        layoutCard.addView(divider());
        layoutCard.addView(spacer(10));
        layoutCard.addView(label("Inside collections", 13, true, textPrimary));
        layoutCard.addView(spacer(6));
        layoutCard.addView(segmentedRow(
            new String[][]{{"auto", "Auto"}, {"tabs", "Tabs"}, {"rows", "Rows"}},
            libraryStore.getFolderView(),
            val -> libraryStore.setFolderView(val)
        ));
        layoutCard.addView(spacer(5));
        layoutCard.addView(label("Auto uses the view saved in each collection.", 11, false, textSecondary));
        bodyContainer.addView(layoutCard);

        renderRowEditor();
    }

    /** One list for collections and catalogs: on/off, drag, type a position, delete. */
    private void renderRowEditor() {
        List<HomeRow> rows = homeRows();
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setPadding(0, dp(14), 0, dp(3));
        head.addView(label("Rows on Home (" + rows.size() + ")", 14, true, textPrimary),
            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (!rows.isEmpty()) {
            for (boolean show : new boolean[]{true, false}) {
                Button all = flatButton(show ? "Show all" : "Hide all", show ? accentColor : textSecondary);
                all.setTextSize(11f);
                all.setOnClickListener(v -> {
                    List<String> keys = new ArrayList<>();
                    for (HomeRow r : homeRows()) keys.add(r.key);
                    libraryStore.setManyCatalogsHidden(keys, !show);
                    resetHero();
                    renderActiveTab();
                });
                head.addView(all);
            }
        }
        bodyContainer.addView(head);
        bodyContainer.addView(label("Drag ≡ to move a row, or tap its number to type a new position.",
            11, false, textSecondary));
        bodyContainer.addView(spacer(6));

        LinearLayout card = settingsCard();
        card.setPadding(dp(6), dp(4), dp(6), dp(4));
        if (rows.isEmpty()) {
            card.setPadding(dp(12), dp(12), dp(12), dp(12));
            card.addView(label("No rows yet. Add an addon in Addons & Sources first.", 12, false, textSecondary));
        } else {
            fillRowEditor(card, rows);
        }
        bodyContainer.addView(card);

        bodyContainer.addView(spacer(10));
        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        Button importBtn = primaryRoundedButton("+ Import collections");
        importBtn.setOnClickListener(v -> showImportCollectionsDialog());
        buttons.addView(importBtn, marginRight(36, 8));
        Button refresh = outlineButton("↻ Refresh");
        refresh.setOnClickListener(v -> forceRefresh());
        buttons.addView(refresh, marginRight(36, 0));
        bodyContainer.addView(buttons);
    }

    private void fillRowEditor(LinearLayout card, List<HomeRow> rows) {
        card.removeAllViews();
        draggingRow = false;
        for (int i = 0; i < rows.size(); i++) {
            HomeRow item = rows.get(i);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(dp(54));

            TextView handle = label("≡", 20, false, textSecondary);
            handle.setGravity(Gravity.CENTER);
            handle.setContentDescription("Drag to move " + item.title);
            attachRowDrag(handle, row, card, rows);
            row.addView(handle, new LinearLayout.LayoutParams(dp(34), dp(48)));

            TextView number = label(String.valueOf(i + 1), 12, true, textPrimary);
            number.setGravity(Gravity.CENTER);
            number.setBackground(roundedBg(darkMode ? surface2Color : bgColor, 8, dividerColor, 1));
            number.setContentDescription("Change position of " + item.title);
            number.setOnClickListener(v -> askRowPosition(card, rows, rows.indexOf(item)));
            row.addView(number, new LinearLayout.LayoutParams(dp(32), dp(30)));

            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.setPadding(dp(10), 0, dp(6), 0);
            TextView title = label(item.title, 13, false, textPrimary);
            title.setSingleLine(true);
            title.setEllipsize(TextUtils.TruncateAt.END);
            texts.addView(title);
            TextView sub = label(item.subtitle, 11, false, textSecondary);
            sub.setSingleLine(true);
            sub.setEllipsize(TextUtils.TruncateAt.END);
            texts.addView(sub);
            row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            FrameLayout sw = buildSwitch(!libraryStore.isCatalogHidden(item.key));
            sw.setContentDescription("Show " + item.title + " on Home");
            sw.setOnClickListener(v -> {
                boolean next = !Boolean.TRUE.equals(sw.getTag());
                setSwitchChecked(sw, next);
                libraryStore.setCatalogHidden(item.key, !next);
                resetHero();
            });
            row.addView(sw, new LinearLayout.LayoutParams(dp(44), dp(26)));

            TextView delete = label("✕", 14, false, textSecondary);
            delete.setGravity(Gravity.CENTER);
            delete.setContentDescription("Delete " + item.title);
            delete.setOnClickListener(v -> confirmDeleteRow(item));
            row.addView(delete, new LinearLayout.LayoutParams(dp(36), dp(48)));

            card.addView(row);
        }
    }

    private void resetHero() {
        heroItems.clear();
        heroIndex = 0;
    }

    private void moveRow(LinearLayout card, List<HomeRow> rows, int from, int to) {
        HomeRowOrder.move(rows, from, to);
        List<String> keys = new ArrayList<>();
        for (HomeRow r : rows) keys.add(r.key);
        libraryStore.setHomeOrder(HomeRowOrder.merge(libraryStore.getHomeOrder(), keys));
        resetHero();
        fillRowEditor(card, rows);
    }

    private void askRowPosition(LinearLayout card, List<HomeRow> rows, int from) {
        if (from < 0) return;
        EditText input = new EditText(this);
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        input.setText(String.valueOf(from + 1));
        input.setSelectAllOnFocus(true);
        input.setPadding(dp(16), dp(12), dp(16), dp(12));
        AlertDialog dialog = new AlertDialog.Builder(this)
            .setTitle("Move “" + rows.get(from).title + "” to (1–" + rows.size() + ")")
            .setView(input)
            .setPositiveButton("Move", (d, w) -> {
                try {
                    int position = Integer.parseInt(input.getText().toString().trim());
                    moveRow(card, rows, from, position - 1);
                } catch (NumberFormatException ignored) {}
            })
            .setNegativeButton("Cancel", null)
            .create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setSoftInputMode(
                android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        }
        dialog.show();
        input.requestFocus();
    }

    /** Drag by the handle; the other rows make room and the page scrolls near its edges. */
    private void attachRowDrag(View handle, View row, LinearLayout card, List<HomeRow> rows) {
        final float[] startY = new float[1];
        final float[] lastY = new float[1];
        final int[] startScroll = new int[1];
        final int[] from = new int[1];
        final int[] to = new int[1];
        final Runnable follow = () -> {
            float dy = lastY[0] - startY[0] + mainScroll.getScrollY() - startScroll[0];
            row.setTranslationY(dy);
            float center = row.getTop() + row.getHeight() / 2f + dy;
            int target = 0;
            for (int i = 0; i < card.getChildCount(); i++) {
                View other = card.getChildAt(i);
                if (other == row) continue;
                if (other.getTop() + other.getHeight() / 2f < center) target++;
            }
            to[0] = target;
            for (int i = 0; i < card.getChildCount(); i++) {
                View other = card.getChildAt(i);
                if (other == row) continue;
                float shift = 0;
                if (i > from[0] && i <= target) shift = -row.getHeight();
                else if (i < from[0] && i >= target) shift = row.getHeight();
                other.setTranslationY(shift);
            }
        };
        final Runnable autoScroll = new Runnable() {
            @Override
            public void run() {
                if (!draggingRow || !row.isAttachedToWindow()) return;
                int[] location = new int[2];
                mainScroll.getLocationOnScreen(location);
                int step = 0;
                float pulled = lastY[0] - startY[0]; // scroll only toward where the row is being pulled
                if (pulled < -dp(8) && lastY[0] < location[1] + dp(72)) step = -dp(9);
                else if (pulled > dp(8) && lastY[0] > location[1] + mainScroll.getHeight() - dp(72)) step = dp(9);
                if (step != 0) {
                    mainScroll.scrollBy(0, step);
                    follow.run();
                }
                main.postDelayed(this, 16L);
            }
        };
        handle.setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    if (draggingRow) return false;
                    draggingRow = true;
                    startY[0] = lastY[0] = event.getRawY();
                    startScroll[0] = mainScroll.getScrollY();
                    from[0] = to[0] = card.indexOfChild(row);
                    v.getParent().requestDisallowInterceptTouchEvent(true);
                    row.setBackground(roundedBg(darkMode ? surface2Color : bgColor, 10, accentColor, 1));
                    row.setElevation(dp(6));
                    main.post(autoScroll);
                    return true;
                case MotionEvent.ACTION_MOVE:
                    lastY[0] = event.getRawY();
                    follow.run();
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    draggingRow = false;
                    main.removeCallbacks(autoScroll);
                    for (int i = 0; i < card.getChildCount(); i++) card.getChildAt(i).setTranslationY(0);
                    row.setBackground(null);
                    row.setElevation(0);
                    if (event.getActionMasked() == MotionEvent.ACTION_UP && to[0] != from[0]) {
                        moveRow(card, rows, from[0], to[0]);
                    }
                    return true;
                default:
                    return false;
            }
        });
    }

    private void confirmDeleteRow(HomeRow item) {
        final boolean imported = item.group != null && "imported".equals(item.group.source);
        new AlertDialog.Builder(this)
            .setTitle("Delete “" + item.title + "”?")
            .setMessage(imported
                ? "This deletes the collection from the app. To get it back, import your collections file again."
                : "This deletes the row from Home. To get it back, remove the addon and add it again.")
            .setPositiveButton("Delete", (d, w) -> {
                if (imported) libraryStore.removeImportedCollectionGroup(item.group.id);
                else libraryStore.removeRow(item.addonTag, item.key);
                if (item.group != null) libraryStore.turnImportHintOff();
                resetHero();
                renderActiveTab();
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    /** Hashed so private addon URLs are not copied into plain preferences. */
    private String catalogKey(CatalogRef ref) {
        return Integer.toHexString((ref.addon.manifestUrl + "|" + ref.type + "|" + ref.id).hashCode());
    }

    private void renderLanguagePage() {
        bodyContainer.addView(sectionHeader("Preferred languages"));
        LinearLayout langCard = settingsCard();
        langCard.setPadding(dp(12), dp(4), dp(12), dp(4));
        langCard.addView(settingsNavRow(
            "♪", "Audio language", "Default track when multiple languages exist",
            languageLabel(libraryStore.getAudioLang()), null,
            () -> pickLanguage("Audio language", false)
        ));
        langCard.addView(divider());
        langCard.addView(settingsNavRow(
            "CC", "Subtitle language", "Auto-selected track & addon subtitle order",
            languageLabel(libraryStore.getSubLang()), null,
            () -> pickLanguage("Subtitle language", true)
        ));
        bodyContainer.addView(langCard);

        bodyContainer.addView(sectionHeader("Subtitle style & preview"));
        LinearLayout subCard = settingsCard();

        // Live preview box
        int sizeIdx = libraryStore.getSubSizeIdx();
        int colorIdx = libraryStore.getSubColorIdx();
        boolean boldSub = libraryStore.getSubBold();
        boolean bgSub = libraryStore.getSubBackground();
        float[] spMap = {12f, 15f, 19f, 22f};
        int[] colorMap = {Color.WHITE, Color.parseColor("#FFE066"), Color.parseColor("#66E5FF")};

        FrameLayout previewBox = new FrameLayout(this);
        previewBox.setBackground(roundedBg(Color.parseColor("#111318"), 10, dividerColor, 1));
        previewBox.setPadding(dp(12), dp(18), dp(12), dp(18));
        TextView previewTv = new TextView(this);
        previewTv.setText("Sample subtitle line");
        previewTv.setTextSize(spMap[Math.max(0, Math.min(3, sizeIdx))]);
        previewTv.setTextColor(colorMap[Math.max(0, Math.min(2, colorIdx))]);
        previewTv.setTypeface(boldSub ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        previewTv.setGravity(Gravity.CENTER);
        previewTv.setIncludeFontPadding(false);
        previewTv.setPadding(dp(10), dp(4), dp(10), dp(4));
        if (bgSub) previewTv.setBackground(roundedBg(Color.argb(190, 0, 0, 0), 6, 0, 0));
        previewBox.addView(previewTv, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER
        ));
        subCard.addView(previewBox);

        final Runnable refreshPreview = () -> {
            int sIdx = Math.max(0, Math.min(3, libraryStore.getSubSizeIdx()));
            int cIdx = Math.max(0, Math.min(2, libraryStore.getSubColorIdx()));
            boolean bSub = libraryStore.getSubBold();
            boolean gSub = libraryStore.getSubBackground();
            previewTv.setTextSize(spMap[sIdx]);
            previewTv.setTextColor(colorMap[cIdx]);
            previewTv.setTypeface(bSub ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            previewTv.setBackground(gSub ? roundedBg(Color.argb(190, 0, 0, 0), 6, 0, 0) : null);
        };

        subCard.addView(spacer(10));
        subCard.addView(label("Size", 13, true, textPrimary));
        subCard.addView(spacer(6));
        subCard.addView(segmentedRow(
            new String[][]{{"0", "Small"}, {"1", "Normal"}, {"2", "Large"}, {"3", "XL"}},
            String.valueOf(sizeIdx),
            val -> { libraryStore.setSubSizeIdx(Integer.parseInt(val)); refreshPreview.run(); }));
        subCard.addView(spacer(10));
        subCard.addView(label("Color", 13, true, textPrimary));
        subCard.addView(spacer(6));
        subCard.addView(segmentedRow(
            new String[][]{{"0", "White"}, {"1", "Yellow"}, {"2", "Cyan"}},
            String.valueOf(colorIdx),
            val -> { libraryStore.setSubColorIdx(Integer.parseInt(val)); refreshPreview.run(); }));
        subCard.addView(spacer(6));
        subCard.addView(toggleRow("Bold text", "Heavier subtitle font",
            boldSub, v -> { libraryStore.setSubBold(v); refreshPreview.run(); }));
        subCard.addView(divider());
        subCard.addView(toggleRow("Background box", "Dark translucent backdrop behind text",
            bgSub, v -> { libraryStore.setSubBackground(v); refreshPreview.run(); }));
        bodyContainer.addView(subCard);
    }

    private String languageLabel(String code) {
        if (code.isEmpty()) return "Default";
        if ("off".equals(code)) return "Off";
        String name = java.util.Locale.forLanguageTag(code).getDisplayLanguage(java.util.Locale.ENGLISH);
        return name.isEmpty() ? code : name;
    }

    private void pickLanguage(String heading, boolean subtitles) {
        List<String> codes = new ArrayList<>();
        codes.add("");
        if (subtitles) codes.add("off");
        Collections.addAll(codes, "en", "bn", "hi", "ar", "tr", "ur", "ja", "ko", "es", "fr");
        CharSequence[] labels = new CharSequence[codes.size()];
        for (int i = 0; i < labels.length; i++) labels[i] = languageLabel(codes.get(i));
        new AlertDialog.Builder(this)
            .setTitle(heading)
            .setItems(labels, (d, idx) -> {
                if (subtitles) libraryStore.setSubLang(codes.get(idx));
                else libraryStore.setAudioLang(codes.get(idx));
                renderActiveTab();
            })
            .show();
    }

    private void renderPlaybackPage() {
        bodyContainer.addView(sectionHeader("Streams & Controls"));
        LinearLayout playCard = settingsCard();
        playCard.addView(label("Stream sorting", 13, true, textPrimary));
        playCard.addView(spacer(6));
        playCard.addView(segmentedRow(
            new String[][]{{"quality", "Quality"}, {"size", "Smallest"}, {"addon", "Addon"}},
            libraryStore.getStreamSort(),
            val -> libraryStore.setStreamSort(val)
        ));
        playCard.addView(spacer(10));
        playCard.addView(label("Double-tap seek step", 13, true, textPrimary));
        playCard.addView(spacer(6));
        playCard.addView(segmentedRow(
            new String[][]{{"5", "5s"}, {"10", "10s"}, {"15", "15s"}, {"30", "30s"}},
            String.valueOf(libraryStore.getDoubleTapSeekSec()),
            val -> libraryStore.setDoubleTapSeekSec(Integer.parseInt(val))
        ));
        playCard.addView(spacer(10));
        playCard.addView(label("Buffer preset", 13, true, textPrimary));
        playCard.addView(spacer(6));
        playCard.addView(segmentedRow(
            new String[][]{{"0", "Less data"}, {"1", "Balanced"}, {"2", "Fewer pauses"}},
            String.valueOf(libraryStore.getBufferMode()),
            val -> libraryStore.setBufferMode(Integer.parseInt(val))
        ));
        TextView note = label(
            "Less data saves mobile data. Fewer pauses buffers further ahead for smoother playback. Applies to the next video.",
            11, false, textSecondary
        );
        note.setPadding(0, dp(6), 0, 0);
        playCard.addView(note);
        bodyContainer.addView(playCard);

        bodyContainer.addView(sectionHeader("Behavior"));
        LinearLayout behCard = settingsCard();
        behCard.setPadding(dp(12), dp(4), dp(12), dp(4));
        behCard.addView(toggleRow("Auto-play next episode", "Show countdown banner before episode ends",
            libraryStore.getAutoplayNext(), v -> libraryStore.setAutoplayNext(v)));
        behCard.addView(divider());
        behCard.addView(toggleRow("Remember watch progress", "Sync Continue Watching resume times",
            libraryStore.getRememberProgress(), v -> libraryStore.setRememberProgress(v)));
        behCard.addView(divider());
        behCard.addView(toggleRow("Auto-open external player on error", "Launch VLC / MX / mpv if ExoPlayer fails",
            libraryStore.getAutoExternalOnError(), v -> libraryStore.setAutoExternalOnError(v)));
        behCard.addView(divider());
        behCard.addView(toggleRow("Wi-Fi only downloads", "Wait for Wi-Fi before downloading direct streams",
            libraryStore.getWifiOnlyDownloads(), v -> libraryStore.setWifiOnlyDownloads(v)));
        bodyContainer.addView(behCard);
    }

    private void renderAddonsPage() {
        bodyContainer.addView(sectionHeader("Addons & Sources"));
        LinearLayout addonCard = settingsCard();
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_TEXT_VARIATION_URI);
        input.setHint("https://.../manifest.json");
        input.setSingleLine(true);
        input.setTextSize(13f);
        input.setTextColor(textPrimary);
        input.setHintTextColor(textSecondary);
        input.setBackground(roundedBg(bgColor, 10, dividerColor, 1));
        input.setPadding(dp(12), dp(9), dp(12), dp(9));
        if (!addonDraftUrl.isEmpty()) input.setText(addonDraftUrl);
        input.setEnabled(!addonInstalling);
        addonCard.addView(input);

        LinearLayout installRow = new LinearLayout(this);
        installRow.setOrientation(LinearLayout.HORIZONTAL);
        installRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40));
        btnLp.setMargins(0, dp(8), 0, dp(8));

        Button addBtn = primaryRoundedButton(addonInstalling ? "Checking manifest..." : "Install addon");
        addBtn.setEnabled(!addonInstalling);
        addBtn.setAlpha(addonInstalling ? 0.7f : 1f);
        installRow.addView(addBtn, new LinearLayout.LayoutParams(0, dp(40), 1f));

        if (addonInstalling) {
            ProgressBar spin = new ProgressBar(this);
            spin.setIndeterminateTintList(ColorStateList.valueOf(accentColor));
            LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(dp(22), dp(22));
            sLp.setMargins(dp(10), 0, dp(4), 0);
            installRow.addView(spin, sLp);
        }
        addonCard.addView(installRow, btnLp);

        if (addonInstallError != null && !addonInstallError.isEmpty()) {
            LinearLayout errBanner = new LinearLayout(this);
            errBanner.setOrientation(LinearLayout.HORIZONTAL);
            errBanner.setGravity(Gravity.CENTER_VERTICAL);
            errBanner.setBackground(roundedBg(Color.argb(38, 248, 113, 113), 10, Color.argb(110, 248, 113, 113), 1));
            errBanner.setPadding(dp(10), dp(8), dp(8), dp(8));
            TextView errTv = label(addonInstallError, 11, false, Color.rgb(252, 165, 165));
            errBanner.addView(errTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            Button dismissBtn = flatButton("×", Color.rgb(252, 165, 165));
            dismissBtn.setTextSize(15f);
            dismissBtn.setOnClickListener(v -> {
                addonInstallError = "";
                renderActiveTab();
            });
            errBanner.addView(dismissBtn, new LinearLayout.LayoutParams(dp(30), dp(28)));
            LinearLayout.LayoutParams eLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            );
            eLp.setMargins(0, 0, 0, dp(8));
            addonCard.addView(errBanner, eLp);
        }

        addonCard.addView(label(
            "Manifest links stay stored privately on your device inside encrypted app storage.",
            11, false, textSecondary
        ));

        addBtn.setOnClickListener(v -> {
            if (addonInstalling) return;
            String raw = input.getText().toString().trim();
            if (raw.isEmpty()) {
                addonInstallError = "Paste a manifest.json URL first.";
                renderActiveTab();
                return;
            }
            addonDraftUrl = raw;
            addonInstallError = "";
            addonInstalling = true;
            hideKeyboard(input);
            renderActiveTab();
            safeExec(() -> {
                StremioClient.Result<JSONObject> res = client.fetchManifest(raw);
                main.post(() -> {
                    addonInstalling = false;
                    if (isFinishing() || isDestroyed()) return;
                    if (res.error != null || res.data == null) {
                        addonInstallError = res.error != null ? res.error : "Invalid manifest URL or unreachable addon.";
                        if ("settings".equals(activeTab) && "addons".equals(settingsPage)) {
                            renderActiveTab();
                        }
                        return;
                    }
                    String installedName = res.data.optString("name", "Addon");
                    addonStore.addManifestUrl(raw);
                    addonDraftUrl = "";
                    addonInstallError = "";
                    Toast.makeText(this, "Installed " + installedName, Toast.LENGTH_SHORT).show();
                    reloadAddonsAndRender();
                });
            });
        });

        for (int i = 0; i < addons.size(); i++) {
            LoadedAddon addon = addons.get(i);
            final int idx = i;
            boolean enabled = addonStore.isEnabled(addon.manifestUrl);
            addonCard.addView(spacer(8));
            addonCard.addView(divider());
            addonCard.addView(spacer(8));

            LinearLayout titleRow = new LinearLayout(this);
            titleRow.setOrientation(LinearLayout.HORIZONTAL);
            titleRow.setGravity(Gravity.CENTER_VERTICAL);
            titleRow.setPadding(dp(2), dp(4), dp(2), dp(4));
            HostUiBridge.applyBoundedRipple(titleRow);
            TextView aName = label(addon.name + (enabled ? "" : " (paused)"), 13, true, enabled ? textPrimary : textSecondary);
            titleRow.addView(aName, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            FrameLayout addonSw = buildSwitch(enabled);
            titleRow.addView(addonSw, new LinearLayout.LayoutParams(dp(44), dp(26)));
            final boolean[] enState = {enabled};
            titleRow.setOnClickListener(v -> {
                enState[0] = !enState[0];
                addonStore.setEnabled(addon.manifestUrl, enState[0]);
                setSwitchChecked(addonSw, enState[0]);
                aName.setText(addon.name + (enState[0] ? "" : " (paused)"));
                aName.setTextColor(enState[0] ? textPrimary : textSecondary);
                heroItems.clear();
                heroIndex = 0;
            });
            addonCard.addView(titleRow);

            String status = addonTestStatus.get(addon.manifestUrl);
            if (status != null && !status.isEmpty()) {
                addonCard.addView(label(status, 10, false, status.startsWith("OK") ? Color.rgb(74, 222, 128) : accentColor));
            }

            HorizontalScrollView btnScroll = new HorizontalScrollView(this);
            btnScroll.setHorizontalScrollBarEnabled(false);
            LinearLayout rowBtns = new LinearLayout(this);
            rowBtns.setOrientation(LinearLayout.HORIZONTAL);

            Button upBtn = flatButton("↑", idx > 0 ? textPrimary : textSecondary);
            upBtn.setTextSize(12f);
            upBtn.setEnabled(idx > 0);
            upBtn.setOnClickListener(v -> {
                addonStore.moveManifestUrl(idx, idx - 1);
                Collections.swap(addons, idx, idx - 1);
                heroItems.clear();
                heroIndex = 0;
                renderActiveTab();
            });
            rowBtns.addView(upBtn, new LinearLayout.LayoutParams(dp(34), dp(32)));

            Button dnBtn = flatButton("↓", idx < addons.size() - 1 ? textPrimary : textSecondary);
            dnBtn.setTextSize(12f);
            dnBtn.setEnabled(idx < addons.size() - 1);
            dnBtn.setOnClickListener(v -> {
                addonStore.moveManifestUrl(idx, idx + 1);
                Collections.swap(addons, idx, idx + 1);
                heroItems.clear();
                heroIndex = 0;
                renderActiveTab();
            });
            rowBtns.addView(dnBtn, new LinearLayout.LayoutParams(dp(34), dp(32)));

            Button testBtn = flatButton("Test", textPrimary);
            testBtn.setTextSize(11f);
            testBtn.setOnClickListener(v -> {
                addonTestStatus.put(addon.manifestUrl, "Testing...");
                renderActiveTab();
                final long startMs = System.currentTimeMillis();
                safeExec(() -> {
                    StremioClient.Result<JSONObject> tRes = client.testManifestConnection(addon.manifestUrl);
                    long elapsed = Math.max(1L, System.currentTimeMillis() - startMs);
                    String msg = (tRes.error == null && tRes.data != null)
                        ? "OK · " + elapsed + " ms"
                        : "Failed · " + (tRes.error != null ? tRes.error : "Unreachable");
                    main.post(() -> {
                        if (isFinishing() || isDestroyed()) return;
                        addonTestStatus.put(addon.manifestUrl, msg);
                        if ("settings".equals(activeTab)) renderActiveTab();
                    });
                });
            });
            rowBtns.addView(testBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(32)));

            Button copyBtn = flatButton("Copy", textSecondary);
            copyBtn.setTextSize(11f);
            copyBtn.setOnClickListener(v -> {
                try {
                    ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText("Addon manifest URL", addon.manifestUrl));
                        Toast.makeText(this, "Copied manifest URL", Toast.LENGTH_SHORT).show();
                    }
                } catch (Throwable ignored) {}
            });
            rowBtns.addView(copyBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(32)));

            Button remove = flatButton("Remove", accentColor);
            remove.setTextSize(11f);
            remove.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Remove addon?")
                .setMessage("Remove \"" + addon.name + "\" from your installed addons?")
                .setPositiveButton("Remove", (d, w) -> {
                    addonStore.removeManifestUrl(addon.manifestUrl);
                    libraryStore.restoreRowsOfAddon(addonTag(addon.manifestUrl));
                    addonTestStatus.remove(addon.manifestUrl);
                    addons.removeIf(a -> a.manifestUrl.equals(addon.manifestUrl));
                    heroItems.clear();
                    heroIndex = 0;
                    renderActiveTab();
                    reloadAddonsAndRender();
                })
                .setNegativeButton("Cancel", null)
                .show());
            rowBtns.addView(remove, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(32)));

            btnScroll.addView(rowBtns);
            addonCard.addView(btnScroll);
        }
        bodyContainer.addView(addonCard);
    }

    private void renderDataPage() {
        bodyContainer.addView(sectionHeader("Cache usage"));
        LinearLayout cacheCard = settingsCard();
        final TextView posterLine = label(
            cachedPosterStats.isEmpty() ? "Calculating..." : cachedPosterStats, 12, true, textPrimary
        );
        final TextView catalogLine = label(
            cachedCatalogStats.isEmpty() ? "Calculating..." : cachedCatalogStats, 12, true, textPrimary
        );
        LinearLayout pStatRow = new LinearLayout(this);
        pStatRow.setOrientation(LinearLayout.HORIZONTAL);
        pStatRow.setPadding(0, dp(2), 0, dp(6));
        pStatRow.addView(label("Posters cache", 12, false, textSecondary),
            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        pStatRow.addView(posterLine);
        cacheCard.addView(pStatRow);

        LinearLayout cStatRow = new LinearLayout(this);
        cStatRow.setOrientation(LinearLayout.HORIZONTAL);
        cStatRow.setPadding(0, dp(2), 0, dp(8));
        cStatRow.addView(label("Catalog & metadata cache", 12, false, textSecondary),
            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        cStatRow.addView(catalogLine);
        cacheCard.addView(cStatRow);

        Button clearCacheBtn = outlineButton("Clear image & catalog cache");
        clearCacheBtn.setOnClickListener(v -> {
            PosterLoader.clearCache(this);
            StremioClient.clearCache(this);
            cachedPosterStats = "0 files · 0 B";
            cachedCatalogStats = "0 files · 0 B";
            cachedStorageSummary = "0 B";
            posterLine.setText(cachedPosterStats);
            catalogLine.setText(cachedCatalogStats);
            Toast.makeText(this, "Cache cleared.", Toast.LENGTH_SHORT).show();
        });
        cacheCard.addView(clearCacheBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(38)));
        bodyContainer.addView(cacheCard);

        refreshCacheStatsAsync(() -> {
            if ("settings".equals(activeTab) && "data".equals(settingsPage)) {
                posterLine.setText(cachedPosterStats);
                catalogLine.setText(cachedCatalogStats);
            }
        });

        bodyContainer.addView(sectionHeader("Backup & Restore"));
        LinearLayout backupCard = settingsCard();
        LinearLayout backupRow = new LinearLayout(this);
        backupRow.setOrientation(LinearLayout.HORIZONTAL);
        Button exportBtn = primaryRoundedButton("Export backup");
        exportBtn.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("application/json");
            intent.putExtra(Intent.EXTRA_TITLE, "tubestream-backup.json");
            try { startActivityForResult(intent, REQ_EXPORT_BACKUP); }
            catch (Throwable t) { Toast.makeText(this, "No file picker available.", Toast.LENGTH_SHORT).show(); }
        });
        backupRow.addView(exportBtn, new LinearLayout.LayoutParams(0, dp(40), 1f));

        View gap = new View(this);
        backupRow.addView(gap, new LinearLayout.LayoutParams(dp(8), 1));

        Button importBtn = outlineButton("Import backup");
        importBtn.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("application/json");
            try { startActivityForResult(intent, REQ_IMPORT_BACKUP); }
            catch (Throwable t) { Toast.makeText(this, "No file picker available.", Toast.LENGTH_SHORT).show(); }
        });
        backupRow.addView(importBtn, new LinearLayout.LayoutParams(0, dp(40), 1f));
        backupCard.addView(backupRow);

        TextView bNote = label(
            "Saves addons, library, Home row layout, progress & settings (including theme) via Android's built-in file picker.",
            11, false, textSecondary
        );
        bNote.setPadding(0, dp(8), 0, 0);
        backupCard.addView(bNote);
        bodyContainer.addView(backupCard);

        bodyContainer.addView(sectionHeader("Cleanup"));
        LinearLayout cleanCard = settingsCard();
        cleanCard.setPadding(dp(12), dp(4), dp(12), dp(4));
        cleanCard.addView(actionRow("Clear continue watching", "Removes saved resume timestamps", () ->
            new AlertDialog.Builder(this)
                .setTitle("Clear continue watching?")
                .setMessage("All saved resume timestamps will be removed. Saved library items stay intact.")
                .setPositiveButton("Clear", (d, w) -> {
                    libraryStore.clearContinueWatching();
                    Toast.makeText(this, "Continue watching cleared.", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show()
        ));
        cleanCard.addView(divider());
        cleanCard.addView(actionRow("Clear watched history", "Watched items: " + libraryStore.getWatchedCount(), () ->
            new AlertDialog.Builder(this)
                .setTitle("Clear watched history?")
                .setMessage("All watched checkmarks on movies and episodes will be reset.")
                .setPositiveButton("Clear", (d, w) -> {
                    libraryStore.clearWatched();
                    Toast.makeText(this, "Watched history cleared.", Toast.LENGTH_SHORT).show();
                    renderActiveTab();
                })
                .setNegativeButton("Cancel", null)
                .show()
        ));
        cleanCard.addView(divider());
        cleanCard.addView(actionRow("Reset settings to defaults", "Keeps addons & saved library intact", () ->
            new AlertDialog.Builder(this)
                .setTitle("Reset settings?")
                .setMessage("Theme, layout, playback, and subtitle preferences will return to defaults. Your addons and library are kept.")
                .setPositiveButton("Reset", (d, w) -> {
                    libraryStore.resetSettings();
                    Toast.makeText(this, "Settings reset.", Toast.LENGTH_SHORT).show();
                    recreate();
                })
                .setNegativeButton("Cancel", null)
                .show()
        ));
        bodyContainer.addView(cleanCard);
    }

    // ==================== ADDON & NUVIO COLLECTIONS ====================
    private boolean isCollectionType(String type) {
        if (type == null) return false;
        String t = type.trim().toLowerCase(java.util.Locale.US);
        return "collection".equals(t) || "collections".equals(t) || "folder".equals(t) || "folders".equals(t);
    }

    private boolean isCollectionMeta(JSONObject m, String fallbackType) {
        if (m == null) return false;
        String t = m.optString("type", fallbackType);
        if (isCollectionType(t)) return true;
        if (m.optJSONArray("catalogSources") != null || m.optJSONArray("sources") != null
            || m.optJSONArray("catalogs") != null || m.optJSONArray("lists") != null
            || m.optJSONObject("catalogSource") != null) {
            return true;
        }
        JSONObject bh = m.optJSONObject("behaviorHints");
        if (bh != null) {
            if (bh.optBoolean("isCollection", false)) return true;
            String vm = bh.optString("viewMode", "");
            if ("collection".equalsIgnoreCase(vm) || "collections".equalsIgnoreCase(vm)) return true;
        }
        return false;
    }

    private List<LibraryStore.AddonCollectionGroup> getAllCollectionGroups() {
        List<LibraryStore.AddonCollectionGroup> out = new ArrayList<>();
        out.addAll(addonCollectionGroups);
        out.addAll(libraryStore.getImportedCollectionGroups());
        return out;
    }

    private boolean manifestDeclaresEmbeddedCollections(JSONObject manifest) {
        if (manifest == null) return false;
        if (manifest.has("collections") || manifest.has("folders")
            || manifest.has("nuvioCollections") || manifest.has("homeCollections")
            || manifest.has("collectionGroups")) {
            return true;
        }
        JSONObject bh = manifest.optJSONObject("behaviorHints");
        if (bh != null && (bh.has("collections") || bh.has("folders") || bh.has("nuvioCollections"))) {
            return true;
        }
        return false;
    }

    private String manifestCollectionsUrl(JSONObject manifest) {
        if (manifest == null) return "";
        String[] keys = {"collectionsUrl", "collections_url", "xperienceCollectionsUrl"};
        for (String k : keys) {
            String url = manifest.optString(k, "").trim();
            if (!url.isEmpty()) return url;
        }
        JSONObject bh = manifest.optJSONObject("behaviorHints");
        if (bh != null) {
            for (String k : keys) {
                String url = bh.optString(k, "").trim();
                if (!url.isEmpty()) return url;
            }
        }
        return "";
    }

    private void refreshAddonCollectionsAsync(int requestId) {
        final List<LoadedAddon> snap = new ArrayList<>(addons);
        safeExec(() -> {
            List<LibraryStore.AddonCollectionGroup> found = new ArrayList<>();
            for (LoadedAddon addon : snap) {
                if (!addonStore.isEnabled(addon.manifestUrl)) continue;
                int beforeCount = found.size();
                // 1. Embedded collections/folders inside manifest.json (including Nuvio/Xperience aliases)
                if (manifestDeclaresEmbeddedCollections(addon.manifest)) {
                    found.addAll(LibraryStore.parseNuvioCollectionsJson(
                        addon.manifest.toString(),
                        addon.name + " Collections",
                        addon.manifestUrl,
                        "addon"
                    ));
                }
                // 2. Fetch /collections.json, /nuvio/collections.json, or manifest.collectionsUrl
                //    (accepts both JSON objects and arrays; negative-cached for 30 min so zero 404 spam)
                if (found.size() == beforeCount) {
                    String explicitUrl = manifestCollectionsUrl(addon.manifest);
                    boolean declaresCollectionRes = StremioClient.supportsResource(addon.manifest, "collection")
                        || StremioClient.supportsResource(addon.manifest, "collections");
                    JSONArray cats = addon.manifest.optJSONArray("catalogs");
                    boolean hasCatalogs = cats != null && cats.length() > 0;
                    if (!explicitUrl.isEmpty() || declaresCollectionRes || hasCatalogs) {
                        StremioClient.Result<String> res = client.fetchCollectionsRaw(addon.manifestUrl, explicitUrl);
                        if (res != null && res.data != null) {
                            found.addAll(LibraryStore.parseNuvioCollectionsJson(
                                res.data,
                                addon.name + " Collections",
                                addon.manifestUrl,
                                "addon"
                            ));
                        }
                    }
                }
            }
            main.post(() -> {
                if (isFinishing() || isDestroyed() || requestId != reloadGeneration) return;
                boolean changed = found.size() != addonCollectionGroups.size();
                if (!changed) {
                    for (int i = 0; i < found.size(); i++) {
                        LibraryStore.AddonCollectionGroup a = found.get(i);
                        LibraryStore.AddonCollectionGroup b = addonCollectionGroups.get(i);
                        if (!a.id.equals(b.id) || !a.title.equals(b.title)
                            || a.folders.size() != b.folders.size()) {
                            changed = true;
                            break;
                        }
                        for (int j = 0; j < a.folders.size(); j++) {
                            String ca = a.folders.get(j).coverImageUrl != null ? a.folders.get(j).coverImageUrl : "";
                            String cb = b.folders.get(j).coverImageUrl != null ? b.folders.get(j).coverImageUrl : "";
                            if (!ca.equals(cb) || a.folders.get(j).hideTitle != b.folders.get(j).hideTitle) {
                                changed = true;
                                break;
                            }
                        }
                        if (changed) break;
                    }
                }
                addonCollectionGroups.clear();
                addonCollectionGroups.addAll(found);
                boolean rowsOnScreen = "home".equals(activeTab)
                    || ("settings".equals(activeTab) && "home".equals(settingsPage) && !draggingRow);
                if (changed && rowsOnScreen && activeAddonCollection == null && activeDetails == null) {
                    renderActiveTab();
                }
            });
        });
    }

    /** Xperience keeps collections outside the addon link, so say how to bring them in. */
    private void renderCollectionImportHint() {
        if (!getAllCollectionGroups().isEmpty() || libraryStore.isImportHintOff()) return;
        boolean xperience = false;
        for (LoadedAddon a : addons) {
            if (!addonStore.isEnabled(a.manifestUrl)) continue;
            String who = (a.name + " " + a.manifest.optString("id", "")).toLowerCase(java.util.Locale.US);
            if (who.contains("xperience")) { xperience = true; break; }
        }
        if (!xperience) return;
        LinearLayout card = settingsCard();
        card.addView(label("Show your collections", 14, true, textPrimary));
        TextView msg = label("The Xperience addon link does not include collections. In Xperience, "
            + "finish step 4 and download collections.json, then import it here.", 12, false, textSecondary);
        msg.setPadding(0, dp(4), 0, dp(10));
        card.addView(msg);
        Button importBtn = primaryRoundedButton("Import collections.json");
        importBtn.setOnClickListener(v -> showImportCollectionsDialog());
        card.addView(importBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(38)));
        bodyContainer.addView(card);
    }

    private void renderAddonCollectionFolderRow(LinearLayout parent, List<LibraryStore.AddonCollectionFolder> folders) {
        HorizontalScrollView hsv = new HorizontalScrollView(this);
        hsv.setHorizontalScrollBarEnabled(false);
        hsv.setNestedScrollingEnabled(false);
        hsv.setOverScrollMode(View.OVER_SCROLL_NEVER);
        hsv.setOnScrollChangeListener((v, sx, sy, ox, oy) -> PosterLoader.scheduleVisibilityCheck());

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (LibraryStore.AddonCollectionFolder f : folders) {
            row.addView(buildAddonCollectionCard(f));
        }
        hsv.addView(row);
        parent.addView(hsv);
    }

    private View buildAddonCollectionCard(LibraryStore.AddonCollectionFolder f) {
        String shape = f.tileShape != null ? f.tileShape : "LANDSCAPE";
        int wDp;
        int hDp;
        if ("POSTER".equals(shape)) {
            wDp = 112; hDp = 166;
        } else if ("SQUARE".equals(shape)) {
            wDp = 122; hDp = 122;
        } else {
            wDp = 196; hDp = 110;
        }
        int cardW = dp(wDp);
        int cardH = dp(hDp);
        boolean hasCover = f.coverImageUrl != null && !f.coverImageUrl.isEmpty();
        boolean cleanLogoTile = f.hideTitle && hasCover;

        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(cardW, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, dp(10), dp(4));
        wrap.setLayoutParams(lp);

        FrameLayout frame = new FrameLayout(this);
        frame.setBackground(roundedBg(surfaceColor, 12, 0, 0));
        frame.setClipToOutline(true); // the cover takes the tile's rounded corners
        if (hasCover) {
            ImageView img = new ImageView(this);
            img.setScaleType(ImageView.ScaleType.CENTER_CROP);
            frame.addView(img, new FrameLayout.LayoutParams(cardW, cardH));
            PosterLoader.load(img, f.coverImageUrl, Math.min(cardW + dp(48), 460));
            addAnimatedCover(frame, f, cardW, cardH);
        } else if (f.coverEmoji != null && !f.coverEmoji.isEmpty()) {
            TextView emoji = label(f.coverEmoji, 34, false, textPrimary);
            emoji.setGravity(Gravity.CENTER);
            frame.addView(emoji, new FrameLayout.LayoutParams(cardW, cardH));
        }

        // Only draw scrim + title overlay when hideTitle is false or cover art is missing
        if (!cleanLogoTile) {
            View scrim = new View(this);
            scrim.setBackground(new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Color.TRANSPARENT, Color.argb(190, 0, 0, 0)}
            ));
            frame.addView(scrim, new FrameLayout.LayoutParams(cardW, cardH));

            TextView tOverlay = label(f.title, 13, true, Color.WHITE);
            tOverlay.setMaxLines(2);
            tOverlay.setEllipsize(TextUtils.TruncateAt.END);
            tOverlay.setPadding(dp(10), 0, dp(10), dp(8));
            frame.addView(tOverlay, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM
            ));

            // Small catalog count pill only on titled cards (never covers clean brand logos)
            int count = f.sources != null ? f.sources.size() : 0;
            if (count > 0) {
                TextView badge = label(count + (count == 1 ? " list" : " lists"), 9, true, Color.WHITE);
                badge.setIncludeFontPadding(false);
                badge.setPadding(dp(6), dp(3), dp(6), dp(3));
                badge.setBackground(roundedBg(Color.argb(190, 15, 15, 18), 6, 0, 0));
                FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.END
                );
                blp.setMargins(0, dp(6), dp(6), 0);
                frame.addView(badge, blp);
            }
        }

        wrap.addView(frame, new LinearLayout.LayoutParams(cardW, cardH));
        if (!f.hideTitle) {
            TextView cap = label(f.title, 11, true, textPrimary);
            cap.setSingleLine(true);
            cap.setEllipsize(TextUtils.TruncateAt.END);
            cap.setPadding(dp(2), dp(4), dp(2), 0);
            wrap.addView(cap);
        }

        wrap.setOnClickListener(v -> {
            activeAddonCollection = f;
            renderActiveTab();
        });
        return wrap;
    }

    /** Lays the folder's GIF (or a GIF cover) over the still image. */
    private void addAnimatedCover(FrameLayout frame, LibraryStore.AddonCollectionFolder f, int w, int h) {
        String url = f.focusGifEnabled && f.focusGifUrl != null && !f.focusGifUrl.isEmpty()
            ? f.focusGifUrl : null;
        if (url == null && f.coverImageUrl != null
            && f.coverImageUrl.toLowerCase(java.util.Locale.US).contains(".gif")) url = f.coverImageUrl;
        if (url == null) return;
        ImageView anim = new ImageView(this);
        anim.setScaleType(ImageView.ScaleType.CENTER_CROP);
        frame.addView(anim, new FrameLayout.LayoutParams(w, h));
        PosterLoader.loadAnimated(anim, url, Math.min(w, 640));
    }

    private void loadCollectionCatalogShelf(LinearLayout slot, CatalogRef colRef) {
        slot.removeAllViews();
        slot.addView(sectionHeader(colRef.label));
        safeCatalogExec(() -> {
            StremioClient.Result<JSONObject> res = client.fetchCatalog(colRef.addon.manifestUrl, colRef.type, colRef.id, null, null);
            JSONArray metas = (res != null && res.data != null) ? res.data.optJSONArray("metas") : null;
            if (metas == null || metas.length() == 0) {
                main.post(() -> slot.setVisibility(View.GONE));
                return;
            }
            List<LibraryStore.AddonCollectionFolder> folders = new ArrayList<>();
            for (int i = 0; i < metas.length(); i++) {
                JSONObject m = metas.optJSONObject(i);
                if (m == null) continue;
                LibraryStore.AddonCollectionFolder f = LibraryStore.parseCollectionFolder(m, colRef.addon.manifestUrl);
                if (f != null) {
                    folders.add(f);
                } else {
                    // Fallback: meta-based collection cover whose nested catalogs come from /meta/
                    LibraryStore.AddonCollectionFolder mf = new LibraryStore.AddonCollectionFolder();
                    mf.id = m.optString("id", colRef.id + "_" + i);
                    mf.title = m.optString("name", m.optString("title", "Collection"));
                    mf.coverImageUrl = m.optString("poster", m.optString("background", ""));
                    mf.tileShape = "LANDSCAPE".equalsIgnoreCase(m.optString("posterShape", "")) ? "LANDSCAPE" : "POSTER";
                    mf.addonManifestUrl = colRef.addon.manifestUrl;
                    mf.description = m.optString("description", "");
                    LibraryStore.CatalogSourceRef metaStub = new LibraryStore.CatalogSourceRef();
                    metaStub.addonUrl = colRef.addon.manifestUrl;
                    metaStub.catalogId = "__meta__:" + colRef.type + ":" + mf.id;
                    metaStub.type = colRef.type;
                    metaStub.label = mf.title;
                    mf.sources.add(metaStub);
                    folders.add(mf);
                }
            }
            main.post(() -> {
                if (isFinishing() || isDestroyed() || !slot.isAttachedToWindow()) return;
                if (folders.isEmpty()) slot.setVisibility(View.GONE);
                else renderAddonCollectionFolderRow(slot, folders);
            });
        });
    }

    private static String normalizeIdToken(String s) {
        if (s == null) return "";
        return s.toLowerCase(java.util.Locale.US).replaceAll("[^a-z0-9]", "");
    }

    private String resolveAddonUrlForSource(LibraryStore.CatalogSourceRef src, String fallbackAddonUrl) {
        if (src.addonUrl != null && !src.addonUrl.isEmpty()) return src.addonUrl;
        if (src.addonId != null && !src.addonId.isEmpty()) {
            String target = src.addonId.toLowerCase(java.util.Locale.US);
            String targetNorm = normalizeIdToken(src.addonId);
            for (LoadedAddon a : addons) {
                if (!addonStore.isEnabled(a.manifestUrl)) continue;
                String aid = a.manifest.optString("id", "").toLowerCase(java.util.Locale.US);
                String aidNorm = normalizeIdToken(aid);
                String aname = a.name != null ? a.name.toLowerCase(java.util.Locale.US) : "";
                String anameNorm = normalizeIdToken(aname);
                if (aid.equals(target) || aid.contains(target) || (!aid.isEmpty() && target.contains(aid))
                    || aname.contains(target)
                    || (!targetNorm.isEmpty() && (aidNorm.equals(targetNorm)
                        || aidNorm.contains(targetNorm)
                        || (!aidNorm.isEmpty() && targetNorm.contains(aidNorm))
                        || anameNorm.contains(targetNorm)))) {
                    return a.manifestUrl;
                }
            }
        }
        // Smart match: find any enabled addon whose manifest declares this exact catalogId
        if (src.catalogId != null && !src.catalogId.isEmpty() && !src.catalogId.startsWith("__meta__:")) {
            String fallbackMatch = "";
            boolean anyType = src.type == null || src.type.isEmpty() || "all".equalsIgnoreCase(src.type);
            for (LoadedAddon a : addons) {
                if (!addonStore.isEnabled(a.manifestUrl)) continue;
                JSONArray cats = a.manifest.optJSONArray("catalogs");
                if (cats == null) continue;
                for (int i = 0; i < cats.length(); i++) {
                    JSONObject c = cats.optJSONObject(i);
                    if (c == null) continue;
                    if (src.catalogId.equals(c.optString("id", ""))) {
                        if (anyType || src.type.equalsIgnoreCase(c.optString("type", ""))) {
                            return a.manifestUrl;
                        }
                        if (fallbackMatch.isEmpty()) fallbackMatch = a.manifestUrl;
                    }
                }
            }
            if (!fallbackMatch.isEmpty()) return fallbackMatch;
        }
        if (fallbackAddonUrl != null && !fallbackAddonUrl.isEmpty()) return fallbackAddonUrl;
        for (LoadedAddon a : addons) {
            if (addonStore.isEnabled(a.manifestUrl)) return a.manifestUrl;
        }
        return "";
    }

    private List<LibraryStore.CatalogSourceRef> expandSourceRef(LibraryStore.CatalogSourceRef src, String addonUrl) {
        List<LibraryStore.CatalogSourceRef> out = new ArrayList<>();
        boolean anyType = src.type == null || src.type.isEmpty() || "all".equalsIgnoreCase(src.type);
        if (!anyType || src.catalogId == null || src.catalogId.startsWith("__meta__:")) {
            out.add(src);
            return out;
        }
        for (LoadedAddon a : addons) {
            if (!a.manifestUrl.equals(addonUrl)) continue;
            JSONArray cats = a.manifest.optJSONArray("catalogs");
            if (cats == null) break;
            for (int i = 0; i < cats.length(); i++) {
                JSONObject c = cats.optJSONObject(i);
                if (c == null || !src.catalogId.equals(c.optString("id", ""))) continue;
                String t = c.optString("type", "").trim();
                if (t.isEmpty()) continue;
                LibraryStore.CatalogSourceRef expanded = new LibraryStore.CatalogSourceRef();
                expanded.addonId = src.addonId;
                expanded.addonUrl = addonUrl;
                expanded.catalogId = src.catalogId;
                expanded.type = t;
                expanded.label = c.optString("name", src.label);
                expanded.genre = src.genre;
                out.add(expanded);
            }
            break;
        }
        if (out.isEmpty()) {
            LibraryStore.CatalogSourceRef m = new LibraryStore.CatalogSourceRef();
            m.addonId = src.addonId; m.addonUrl = addonUrl; m.catalogId = src.catalogId;
            m.type = "movie"; m.label = src.label; m.genre = src.genre;
            LibraryStore.CatalogSourceRef s = new LibraryStore.CatalogSourceRef();
            s.addonId = src.addonId; s.addonUrl = addonUrl; s.catalogId = src.catalogId;
            s.type = "series"; s.label = src.label; s.genre = src.genre;
            out.add(m);
            out.add(s);
        }
        return out;
    }

    private void renderAddonCollectionView(LibraryStore.AddonCollectionFolder col) {
        int heroW = getResources().getDisplayMetrics().widthPixels;
        int heroH = Math.round(heroW * 9f / 16f);
        FrameLayout hero = new FrameLayout(this);
        hero.setBackgroundColor(surfaceColor);
        String art = col.heroBackdropUrl != null && !col.heroBackdropUrl.isEmpty()
            ? col.heroBackdropUrl : col.coverImageUrl;
        boolean hasArt = art != null && !art.isEmpty();
        if (hasArt) {
            ImageView iv = new ImageView(this);
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            hero.addView(iv, new FrameLayout.LayoutParams(heroW, heroH));
            PosterLoader.load(iv, art, Math.min(heroW, 1080));
            if (art.equals(col.coverImageUrl)) addAnimatedCover(hero, col, heroW, heroH);
        }
        // Fade the artwork into the page so there is no boxed edge
        View fade = new View(this);
        fade.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{Color.TRANSPARENT, Color.TRANSPARENT, bgColor}));
        hero.addView(fade, new FrameLayout.LayoutParams(heroW, heroH));

        View back = HostUiBridge.createOverlayButton(
            this, HostUiBridge.ICON_BACK, "←", "Back", false, Color.WHITE, v -> onBackPressed()
        );
        back.setBackground(roundedBg(Color.argb(120, 0, 0, 0), 20, 0, 0));
        FrameLayout.LayoutParams backLp = new FrameLayout.LayoutParams(dp(40), dp(40), Gravity.TOP | Gravity.START);
        backLp.setMargins(dp(12), dp(12), 0, 0);
        hero.addView(back, backLp);
        bodyContainer.addView(hero, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, heroH));

        final LinearLayout listSlot = new LinearLayout(this);
        listSlot.setOrientation(LinearLayout.VERTICAL);
        listSlot.setPadding(dp(12), 0, dp(12), 0);
        // Logo artwork already shows the name, so only repeat it when the cover does not
        if (!col.hideTitle || !hasArt) listSlot.addView(label(col.title, 22, true, textPrimary));
        if (col.description != null && !col.description.isEmpty()) {
            listSlot.addView(label(col.description, 12, false, textSecondary));
        }
        bodyContainer.addView(listSlot);

        if (col.sources == null || col.sources.isEmpty()) {
            listSlot.addView(label("No catalogs linked inside this collection.", 12, false, textSecondary));
            return;
        }

        LibraryStore.AddonCollectionGroup group = groupOfFolder(col);
        if (useTabbedView(col, group)) {
            renderFolderTabs(listSlot, col, group == null || group.showAllTab);
            return;
        }

        for (LibraryStore.CatalogSourceRef rawSrc : col.sources) {
            String targetUrl = resolveAddonUrlForSource(rawSrc, col.addonManifestUrl);
            if (targetUrl.isEmpty()) {
                listSlot.addView(label("Missing addon for catalog " + rawSrc.catalogId, 12, false, textSecondary));
                continue;
            }
            if (rawSrc.catalogId.startsWith("__meta__:")) {
                final LinearLayout secSlot = new LinearLayout(this);
                secSlot.setOrientation(LinearLayout.VERTICAL);
                listSlot.addView(secSlot);
                String[] parts = rawSrc.catalogId.split(":", 3);
                String mType = parts.length > 1 ? parts[1] : rawSrc.type;
                String mId = parts.length > 2 ? parts[2] : col.id;
                secSlot.addView(label("Loading collection items...", 12, false, textSecondary));
                safeTapExec(() -> {
                    StremioClient.Result<JSONObject> res = client.fetchMeta(targetUrl, mType, mId);
                    JSONObject meta = (res != null && res.data != null) ? res.data.optJSONObject("meta") : null;
                    main.post(() -> {
                        if (isFinishing() || isDestroyed() || !secSlot.isAttachedToWindow()) return;
                        secSlot.removeAllViews();
                        if (meta == null) {
                            secSlot.addView(label("Could not load collection details.", 12, false, textSecondary));
                            return;
                        }
                        JSONArray nested = meta.optJSONArray("catalogSources");
                        if (nested == null) nested = meta.optJSONArray("sources");
                        if (nested == null) nested = meta.optJSONArray("catalogs");
                        if (nested != null && nested.length() > 0) {
                            for (int i = 0; i < nested.length(); i++) {
                                JSONObject so = nested.optJSONObject(i);
                                if (so == null) continue;
                                LibraryStore.CatalogSourceRef ns = new LibraryStore.CatalogSourceRef();
                                ns.addonId = so.optString("addonId", "");
                                ns.addonUrl = so.optString("addonUrl", so.optString("manifestUrl", ""));
                                ns.catalogId = so.optString("catalogId", so.optString("id", ""));
                                ns.type = so.optString("type", "all");
                                ns.label = so.optString("label", so.optString("name", ns.catalogId));
                                ns.genre = so.optString("genre", "");
                                if ("none".equalsIgnoreCase(ns.genre)) ns.genre = "";
                                if (!ns.catalogId.isEmpty()) {
                                    String resolved = resolveAddonUrlForSource(ns, targetUrl);
                                    for (LibraryStore.CatalogSourceRef exp : expandSourceRef(ns, resolved)) {
                                        LinearLayout inner = new LinearLayout(this);
                                        inner.setOrientation(LinearLayout.VERTICAL);
                                        secSlot.addView(inner);
                                        loadSourceCatalogIntoSlot(inner, exp, resolved);
                                    }
                                }
                            }
                        } else {
                            JSONArray videos = meta.optJSONArray("videos");
                            if (videos != null && videos.length() > 0) {
                                List<JSONObject> items = new ArrayList<>();
                                for (int i = 0; i < videos.length(); i++) {
                                    JSONObject v = videos.optJSONObject(i);
                                    if (v != null) items.add(v);
                                }
                                renderPosterGrid(secSlot, items, "movie", null);
                            } else {
                                secSlot.addView(label("This collection has no linked catalogs yet.", 12, false, textSecondary));
                            }
                        }
                    });
                });
            } else {
                for (LibraryStore.CatalogSourceRef src : expandSourceRef(rawSrc, targetUrl)) {
                    final LinearLayout secSlot = new LinearLayout(this);
                    secSlot.setOrientation(LinearLayout.VERTICAL);
                    listSlot.addView(secSlot);
                    loadSourceCatalogIntoSlot(secSlot, src, targetUrl);
                }
            }
        }
    }

    private String sourceTitle(LibraryStore.CatalogSourceRef src, String addonUrl, boolean withAddon) {
        String title = (src.label != null && !src.label.isEmpty())
            ? src.label
            : (("series".equals(src.type) ? "Series" : "Movies") + " · " + src.catalogId);
        // Improve label using matching addon manifest if available
        for (LoadedAddon a : addons) {
            if (!a.manifestUrl.equals(addonUrl)) continue;
            JSONArray cats = a.manifest.optJSONArray("catalogs");
            for (int i = 0; cats != null && i < cats.length(); i++) {
                JSONObject c = cats.optJSONObject(i);
                if (c != null && src.catalogId.equals(c.optString("id", "")) && src.type.equals(c.optString("type", ""))) {
                    title = c.optString("name", title) + (withAddon ? " · " + a.name : "");
                    break;
                }
            }
            break;
        }
        return src.genre != null && !src.genre.isEmpty() ? title + " · " + src.genre : title;
    }

    // ---- Tabbed collection view ----
    private static final int FOLDER_PAGE = 30;
    private final java.util.Map<String, Integer> folderTabChoice = new java.util.HashMap<>();

    private static final class FolderTab {
        String label;
        List<JSONObject> items = new ArrayList<>();
        String error;
        boolean loading = true;
    }

    private LibraryStore.AddonCollectionGroup groupOfFolder(LibraryStore.AddonCollectionFolder col) {
        for (LibraryStore.AddonCollectionGroup g : getAllCollectionGroups()) {
            for (LibraryStore.AddonCollectionFolder f : g.folders) {
                if (f == col || (f.id != null && f.id.equals(col.id))) return g;
            }
        }
        return null;
    }

    private boolean useTabbedView(LibraryStore.AddonCollectionFolder col, LibraryStore.AddonCollectionGroup group) {
        for (LibraryStore.CatalogSourceRef src : col.sources) {
            if (src.catalogId.startsWith("__meta__:")) return false; // these list their catalogs later
        }
        String choice = libraryStore.getFolderView();
        if ("tabs".equals(choice)) return true;
        if ("rows".equals(choice)) return false;
        String mode = group != null && group.viewMode != null ? group.viewMode : "";
        // Nuvio's default is the tabbed grid
        return !"ROWS".equalsIgnoreCase(mode) && !"FOLLOW_LAYOUT".equalsIgnoreCase(mode);
    }

    private void renderFolderTabs(LinearLayout parent, LibraryStore.AddonCollectionFolder col, boolean showAll) {
        List<FolderTab> tabs = new ArrayList<>();
        List<LibraryStore.CatalogSourceRef> sources = new ArrayList<>();
        List<String> urls = new ArrayList<>();
        for (LibraryStore.CatalogSourceRef raw : col.sources) {
            String url = resolveAddonUrlForSource(raw, col.addonManifestUrl);
            if (url.isEmpty()) continue;
            for (LibraryStore.CatalogSourceRef src : expandSourceRef(raw, url)) {
                sources.add(src);
                urls.add(url);
                FolderTab tab = new FolderTab();
                tab.label = sourceTitle(src, url, false);
                tabs.add(tab);
            }
        }
        if (tabs.isEmpty()) {
            parent.addView(label("Enable the addon this collection uses.", 12, false, textSecondary));
            return;
        }
        // Movie and series lists often share a name, so say which is which
        List<String> names = new ArrayList<>();
        for (FolderTab tab : tabs) names.add(tab.label);
        for (int i = 0; i < tabs.size(); i++) {
            if (java.util.Collections.frequency(names, names.get(i)) > 1) {
                tabs.get(i).label += "series".equals(sources.get(i).type) ? " · Series" : " · Movies";
            }
        }

        final boolean hasAll = showAll && tabs.size() > 1;
        final int count = tabs.size() + (hasAll ? 1 : 0);
        final String key = col.id != null ? col.id : col.title;
        Integer remembered = folderTabChoice.get(key);
        final int[] selected = {remembered != null && remembered < count ? remembered : 0};
        final int[] limit = {FOLDER_PAGE};

        HorizontalScrollView hsv = new HorizontalScrollView(this);
        hsv.setHorizontalScrollBarEnabled(false);
        hsv.setNestedScrollingEnabled(false);
        LinearLayout bar = new LinearLayout(this);
        bar.setPadding(0, dp(8), 0, dp(12));
        hsv.addView(bar);
        parent.addView(hsv);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        parent.addView(content);

        TextView[] chips = new TextView[count];
        Runnable[] show = new Runnable[1];
        show[0] = () -> {
            for (int i = 0; i < count; i++) {
                boolean on = i == selected[0];
                chips[i].setTextColor(on ? bgColor : textPrimary);
                chips[i].setBackground(roundedBg(on ? textPrimary : surfaceColor, 18, 0, 0));
            }
            content.removeAllViews();
            List<JSONObject> items;
            boolean loading = false;
            String error = null;
            if (hasAll && selected[0] == 0) {
                List<List<JSONObject>> lists = new ArrayList<>();
                for (FolderTab tab : tabs) {
                    lists.add(tab.items);
                    loading |= tab.loading;
                    if (error == null) error = tab.error;
                }
                items = roundRobin(lists);
            } else {
                FolderTab tab = tabs.get(selected[0] - (hasAll ? 1 : 0));
                items = tab.items;
                loading = tab.loading;
                error = tab.error;
            }
            if (items.isEmpty()) {
                String message = loading ? "Loading..."
                    : (error != null ? "Could not load (" + error + ")." : "Nothing here yet.");
                TextView note = label(message, 12, false, textSecondary);
                note.setGravity(Gravity.CENTER);
                content.addView(note, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(164)));
                return;
            }
            renderPosterGrid(content, items.subList(0, Math.min(limit[0], items.size())), "movie", null);
            if (items.size() > limit[0]) {
                Button more = outlineButton("Show more");
                more.setOnClickListener(v -> {
                    limit[0] += FOLDER_PAGE;
                    show[0].run();
                });
                content.addView(more, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40)));
            }
            PosterLoader.scheduleVisibilityCheck();
        };

        for (int i = 0; i < count; i++) {
            final int index = i;
            TextView chip = label(hasAll && i == 0 ? "All" : tabs.get(i - (hasAll ? 1 : 0)).label, 12, true, textPrimary);
            chip.setPadding(dp(14), dp(9), dp(14), dp(9));
            chip.setOnClickListener(v -> {
                if (selected[0] == index) return;
                selected[0] = index;
                limit[0] = FOLDER_PAGE;
                folderTabChoice.put(key, index);
                show[0].run();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, dp(8), 0);
            bar.addView(chip, lp);
            chips[i] = chip;
        }
        show[0].run();

        final int[] pending = {tabs.size()};
        for (int i = 0; i < tabs.size(); i++) {
            final int tabIndex = i;
            final FolderTab tab = tabs.get(i);
            final LibraryStore.CatalogSourceRef src = sources.get(i);
            final String url = urls.get(i);
            safeCatalogExec(() -> {
                String genre = src.genre != null && !src.genre.isEmpty() ? src.genre : null;
                StremioClient.Result<JSONObject> res = client.fetchCatalog(url, src.type, src.catalogId, genre, null);
                JSONArray metas = (res != null && res.data != null) ? res.data.optJSONArray("metas") : null;
                main.post(() -> {
                    if (isFinishing() || isDestroyed() || !content.isAttachedToWindow()) return;
                    tab.loading = false;
                    pending[0]--;
                    if (metas != null) {
                        for (JSONObject m : visibleMetas(metas)) {
                            try {
                                if (m.optString("type", "").isEmpty()) m.put("type", src.type);
                            } catch (org.json.JSONException ignored) {}
                            tab.items.add(m);
                        }
                    } else if (res != null) {
                        tab.error = res.error;
                    }
                    // "All" mixes every list, so redraw it once they are in rather than on each one
                    boolean onAll = hasAll && selected[0] == 0;
                    if (onAll ? (pending[0] == 0 || content.getChildCount() <= 1 && !tab.items.isEmpty())
                        : selected[0] - (hasAll ? 1 : 0) == tabIndex) {
                        show[0].run();
                    }
                });
            });
        }
    }

    /** One item from each list in turn, without repeats, like Nuvio's "All" tab. */
    private static List<JSONObject> roundRobin(List<List<JSONObject>> lists) {
        List<JSONObject> out = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        boolean more = true;
        for (int i = 0; more; i++) {
            more = false;
            for (List<JSONObject> list : lists) {
                if (i >= list.size()) continue;
                more = true;
                JSONObject m = list.get(i);
                if (seen.add(m.optString("type", "") + ":" + m.optString("id", ""))) out.add(m);
            }
        }
        return out;
    }

    private void loadSourceCatalogIntoSlot(LinearLayout slot, LibraryStore.CatalogSourceRef src, String addonUrl) {
        final String genre = src.genre != null && !src.genre.isEmpty() ? src.genre : null;
        final String displayTitle = sourceTitle(src, addonUrl, true);
        slot.removeAllViews();
        slot.addView(sectionHeader(displayTitle));
        TextView placeholder = label("Loading...", 12, false, textSecondary);
        placeholder.setGravity(Gravity.CENTER);
        placeholder.setBackground(roundedBg(surfaceColor, 10, 0, 0));
        slot.addView(placeholder, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(164)));

        safeCatalogExec(() -> {
            StremioClient.Result<JSONObject> res = client.fetchCatalog(addonUrl, src.type, src.catalogId, genre, null);
            JSONArray metas = (res != null && res.data != null) ? res.data.optJSONArray("metas") : null;
            main.post(() -> {
                if (isFinishing() || isDestroyed() || !slot.isAttachedToWindow()) return;
                slot.removeAllViews();
                if (res != null && res.error != null && (metas == null || metas.length() == 0)) {
                    slot.addView(sectionHeader(displayTitle));
                    slot.addView(label("Could not load catalog (" + res.error + "). Check that the matching addon is enabled.", 11, false, textSecondary));
                    return;
                }
                if (metas == null || metas.length() == 0) {
                    slot.setVisibility(View.GONE);
                    return;
                }
                slot.addView(sectionHeader(displayTitle));
                List<JSONObject> items = visibleMetas(metas);
                renderShelfItems(slot, items, src.type);
                PosterLoader.scheduleVisibilityCheck();
            });
        });
    }

    private void showImportCollectionsDialog() {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setPadding(dp(16), dp(12), dp(16), dp(4));

        wrap.addView(label("Paste a Collections JSON URL or raw JSON text, or pick a .json file:", 12, false, textSecondary));
        wrap.addView(spacer(8));

        EditText input = new EditText(this);
        input.setHint("https://.../collections.json  or  [ { \"title\": ... } ]");
        input.setMinLines(3);
        input.setMaxLines(6);
        input.setTextSize(12f);
        input.setTextColor(textPrimary);
        input.setHintTextColor(textSecondary);
        input.setBackground(roundedBg(surfaceColor, 10, dividerColor, 1));
        input.setPadding(dp(10), dp(8), dp(10), dp(8));
        wrap.addView(input);

        AlertDialog d = new AlertDialog.Builder(this)
            .setTitle("Import Collections")
            .setView(wrap)
            .setPositiveButton("Import", (dlg, w) -> {
                String text = input.getText().toString().trim();
                if (text.isEmpty()) return;
                if (text.startsWith("https://") || text.startsWith("http://")) {
                    Toast.makeText(this, "Fetching collections...", Toast.LENGTH_SHORT).show();
                    safeTapExec(() -> {
                        StremioClient.Result<String> res = client.fetchRawJsonUrl(text);
                        List<LibraryStore.AddonCollectionGroup> parsed = (res.data != null)
                            ? LibraryStore.parseNuvioCollectionsJson(res.data, "Imported Collections", "", "imported")
                            : new ArrayList<>();
                        if (!parsed.isEmpty()) libraryStore.addImportedCollectionGroups(parsed);
                        main.post(() -> {
                            if (isFinishing() || isDestroyed()) return;
                            if (res.error != null) {
                                Toast.makeText(this, res.error, Toast.LENGTH_LONG).show();
                            } else if (parsed.isEmpty()) {
                                Toast.makeText(this, "No valid collections found at URL.", Toast.LENGTH_LONG).show();
                            } else {
                                int n = 0;
                                for (LibraryStore.AddonCollectionGroup g : parsed) n += g.folders.size();
                                Toast.makeText(this, "Imported " + n + " collection covers!", Toast.LENGTH_SHORT).show();
                                renderActiveTab();
                            }
                        });
                    });
                } else {
                    List<LibraryStore.AddonCollectionGroup> parsed =
                        LibraryStore.parseNuvioCollectionsJson(text, "Imported Collections", "", "imported");
                    if (parsed.isEmpty()) {
                        Toast.makeText(this, "Invalid collections JSON.", Toast.LENGTH_LONG).show();
                    } else {
                        libraryStore.addImportedCollectionGroups(parsed);
                        int n = 0;
                        for (LibraryStore.AddonCollectionGroup g : parsed) n += g.folders.size();
                        Toast.makeText(this, "Imported " + n + " collection covers!", Toast.LENGTH_SHORT).show();
                        renderActiveTab();
                    }
                }
            })
            .setNeutralButton("Pick file", (dlg, w) -> {
                try {
                    Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                    i.addCategory(Intent.CATEGORY_OPENABLE);
                    i.setType("*/*");
                    startActivityForResult(i, REQ_IMPORT_COLLECTIONS);
                } catch (Throwable t) {
                    Toast.makeText(this, "File picker unavailable.", Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("Cancel", null)
            .create();
        d.show();
    }

    // ==================== DETAILS PAGE (NUVIO STYLE) & COLLECTIONS ====================
    private static final class AddonStreamResult {
        final String addonName;
        final StremioClient.Result<StremioClient.StreamBatch> result;

        AddonStreamResult(String addonName, StremioClient.Result<StremioClient.StreamBatch> result) {
            this.addonName = addonName;
            this.result = result;
        }
    }

    private static final class DetailsPageState {
        final String metaId;
        final String type;
        String title;
        String poster;
        String background;
        String year;
        String rating;
        String runtime = "";
        String description;
        final List<String> genres = new ArrayList<>();
        final List<JSONObject> sortedEpisodes = new ArrayList<>();
        final List<Integer> seasons = new ArrayList<>();
        int selectedSeason = 1;
        String selectedVideoId;
        String selectedEpisodeLabel;
        String selectedNextVideoId;
        boolean synopsisExpanded = false;
        boolean metaLoading = true;

        int streamRequestGen = 0;
        boolean streamsLoading = false;
        int skippedNonHttp = 0;
        int skippedTorrents = 0;
        int skippedExternal = 0;
        int streamAddonsTotal = 0;
        int streamAddonsDone = 0;
        String activeStreamFilter = "All";
        final List<StremioClient.StreamCandidate> streams = new ArrayList<>();
        final List<String> streamErrors = new ArrayList<>();
        final List<Future<?>> activeStreamFutures = new ArrayList<>();

        // Active view handles (rebuilt on renderDetailsPage)
        ImageView backdropIv;
        TextView titleTv;
        TextView metaTv;
        LinearLayout genreRow;
        TextView descTv;
        Button saveBtn;
        Button watchMarkBtn;
        TextView sourcesEpTag;
        TextView sourcesStatusTv;
        HorizontalScrollView filterChipScroll;
        LinearLayout filterChipRow;
        LinearLayout sourcesListWrap;
        LinearLayout episodesSlot;

        DetailsPageState(String metaId, String type, String title, String poster, String background,
                         String year, String rating, String description) {
            this.metaId = metaId;
            this.type = type != null && !type.isEmpty() ? type : "movie";
            this.title = title != null ? title : "";
            this.poster = poster != null ? poster : "";
            this.background = background != null ? background : "";
            this.year = year != null ? year : "";
            this.rating = rating != null ? rating : "";
            this.description = description != null ? description : "";
            this.selectedVideoId = "series".equals(this.type) ? null : metaId;
        }
    }

    private void cancelActiveDetailsRequests() {
        detailsGeneration++;
        synchronized (activeDetailsFutures) {
            for (Future<?> f : activeDetailsFutures) {
                try { f.cancel(true); } catch (Throwable ignored) {}
            }
            activeDetailsFutures.clear();
        }
        DetailsPageState st = activeDetails;
        if (st != null) cancelDetailsStreamRequests(st);
    }

    private void cancelDetailsStreamRequests(DetailsPageState st) {
        if (st == null) return;
        st.streamRequestGen++;
        synchronized (st.activeStreamFutures) {
            for (Future<?> f : st.activeStreamFutures) {
                try { f.cancel(true); } catch (Throwable ignored) {}
            }
            st.activeStreamFutures.clear();
        }
    }

    private void closeDetailsPage() {
        cancelActiveDetailsRequests();
        finishPullToRefresh();
        activeDetails = null;
        renderActiveTab();
    }

    private void openDetailsDialog(String metaId, String type, String fallbackName, String fallbackPoster) {
        openDetailsDialog(metaId, type, fallbackName, fallbackPoster, null);
    }

    /**
     * Opens a full-page Nuvio-style Details screen immediately with preview data
     * and auto-loads available HTTP stream sources right on the page (no popup or extra Play tap).
     */
    private void openDetailsDialog(String metaId, String type, String fallbackName, String fallbackPoster, JSONObject preview) {
        if (metaId == null || metaId.isEmpty()) return;
        cancelActiveDetailsRequests();

        String safeType = (type != null && !type.isEmpty()) ? type : "movie";
        String initTitle = preview != null ? preview.optString("name", fallbackName) : fallbackName;
        String initPoster = preview != null ? preview.optString("poster", fallbackPoster) : fallbackPoster;
        String initBg = preview != null ? preview.optString("background", "") : "";
        String initYear = preview != null ? preview.optString("releaseInfo", "") : "";
        String initRating = (preview != null && preview.has("imdbRating") && !preview.optString("imdbRating").isEmpty())
            ? "IMDb " + preview.optString("imdbRating") : "";
        String initDesc = preview != null ? preview.optString("description", "") : "";

        DetailsPageState st = new DetailsPageState(metaId, safeType, initTitle, initPoster, initBg, initYear, initRating, initDesc);
        if (preview != null) {
            JSONArray previewGenres = preview.optJSONArray("genres");
            if (previewGenres != null) {
                for (int i = 0; i < Math.min(4, previewGenres.length()); i++) {
                    String g = previewGenres.optString(i, "").trim();
                    if (!g.isEmpty()) st.genres.add(g);
                }
            }
        }
        activeDetails = st;
        renderActiveTab();

        final int gen = detailsGeneration;
        startDetailsMetaLoad(st, gen);
        if (!"series".equals(st.type)) {
            startDetailsStreamLoad(st, gen);
        }
    }

    private void renderDetailsPage(DetailsPageState st) {
        if (st == null) return;
        int screenW = getResources().getDisplayMetrics().widthPixels;
        int heroH = dp(228);

        // Full-bleed Nuvio hero backdrop
        FrameLayout hero = new FrameLayout(this);
        hero.setBackgroundColor(surfaceColor);

        ImageView backdrop = new ImageView(this);
        backdrop.setScaleType(ImageView.ScaleType.CENTER_CROP);
        String heroUrl = !st.background.isEmpty() ? st.background : st.poster;
        if (!heroUrl.isEmpty()) {
            PosterLoader.load(backdrop, heroUrl, Math.min(screenW, 720), 0);
        }
        hero.addView(backdrop, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, heroH));
        st.backdropIv = backdrop;

        int bgR = Color.red(bgColor);
        int bgG = Color.green(bgColor);
        int bgB = Color.blue(bgColor);
        View scrim = new View(this);
        GradientDrawable scrimGrad = new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{
                Color.argb(120, 0, 0, 0),
                Color.argb(28, 0, 0, 0),
                Color.argb(205, bgR, bgG, bgB),
                bgColor
            }
        );
        scrim.setBackground(scrimGrad);
        hero.addView(scrim, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, heroH));

        // Floating back button
        TextView backBtn = label("←", 18, true, Color.WHITE);
        backBtn.setIncludeFontPadding(false);
        backBtn.setGravity(Gravity.CENTER);
        backBtn.setBackground(roundedBg(Color.argb(148, 0, 0, 0), 18, Color.argb(45, 255, 255, 255), 1));
        HostUiBridge.applyHostRipple(backBtn);
        backBtn.setOnClickListener(v -> closeDetailsPage());
        FrameLayout.LayoutParams backLp = new FrameLayout.LayoutParams(dp(36), dp(36), Gravity.TOP | Gravity.START);
        backLp.setMargins(dp(12), dp(12), 0, 0);
        hero.addView(backBtn, backLp);

        // Bottom-left title + metadata inside hero
        LinearLayout heroMeta = new LinearLayout(this);
        heroMeta.setOrientation(LinearLayout.VERTICAL);
        heroMeta.setPadding(dp(14), 0, dp(14), dp(8));

        TextView titleTv = label(st.title.isEmpty() ? "Untitled" : st.title, 22, true, textPrimary);
        titleTv.setMaxLines(2);
        titleTv.setEllipsize(TextUtils.TruncateAt.END);
        heroMeta.addView(titleTv);
        st.titleTv = titleTv;

        TextView metaTv = label(buildDetailsMetaLine(st), 12, false, textSecondary);
        metaTv.setPadding(0, dp(4), 0, 0);
        heroMeta.addView(metaTv);
        st.metaTv = metaTv;

        FrameLayout.LayoutParams heroMetaLp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM
        );
        hero.addView(heroMeta, heroMetaLp);
        bodyContainer.addView(hero, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, heroH));

        // Inner padded body below hero
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(14), dp(4), dp(14), dp(16));
        bodyContainer.addView(content, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        // Genre chips row
        LinearLayout genreRow = new LinearLayout(this);
        genreRow.setOrientation(LinearLayout.HORIZONTAL);
        st.genreRow = genreRow;
        content.addView(genreRow);
        populateDetailsGenres(st);

        // Action pills row (+ Save · Mark watched)
        HorizontalScrollView actionScroll = new HorizontalScrollView(this);
        actionScroll.setHorizontalScrollBarEnabled(false);
        actionScroll.setNestedScrollingEnabled(false);
        actionScroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LinearLayout btns = new LinearLayout(this);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        btns.setPadding(0, dp(8), 0, dp(10));

        Button saveBtn = outlineButton(libraryStore.isSaved(st.metaId, st.type) ? "✓ Saved" : "+ Save");
        saveBtn.setOnClickListener(v -> {
            LibraryStore.SavedItem si = makeSavedItem(st.metaId, st.type, st.title, st.poster, st.year, st.rating);
            libraryStore.toggleSaved(si);
            refreshDetailsActionRow(st);
        });
        btns.addView(saveBtn, marginRight(34, 8));
        st.saveBtn = saveBtn;

        Button watchMarkBtn = outlineButton(libraryStore.isWatched(st.metaId) ? "Watched ✓" : "Mark watched");
        watchMarkBtn.setOnClickListener(v -> {
            boolean next = !libraryStore.isWatched(st.metaId);
            libraryStore.setWatched(st.metaId, next);
            refreshDetailsActionRow(st);
        });
        btns.addView(watchMarkBtn, marginRight(34, 0));
        st.watchMarkBtn = watchMarkBtn;

        actionScroll.addView(btns);
        content.addView(actionScroll);

        // Collapsible synopsis
        TextView descTv = label(
            !st.description.isEmpty() ? st.description : (st.metaLoading ? "Loading details…" : "No description available."),
            12, false, textSecondary
        );
        descTv.setMaxLines(st.synopsisExpanded ? 30 : 2);
        descTv.setEllipsize(TextUtils.TruncateAt.END);
        descTv.setLineSpacing(dp(2), 1.0f);
        descTv.setPadding(0, 0, 0, dp(12));
        descTv.setOnClickListener(v -> {
            st.synopsisExpanded = !st.synopsisExpanded;
            descTv.setMaxLines(st.synopsisExpanded ? 30 : 2);
        });
        content.addView(descTv);
        st.descTv = descTv;

        content.addView(divider());

        // ==================== INLINE SOURCES PANEL ====================
        LinearLayout srcHeader = new LinearLayout(this);
        srcHeader.setOrientation(LinearLayout.HORIZONTAL);
        srcHeader.setGravity(Gravity.CENTER_VERTICAL);
        srcHeader.setPadding(0, dp(12), 0, dp(6));

        TextView srcTitle = label("Sources", 16, true, textPrimary);
        srcHeader.addView(srcTitle);

        TextView srcEpTag = label("", 11, true, accentColor);
        srcEpTag.setPadding(dp(8), 0, dp(8), 0);
        srcEpTag.setSingleLine(true);
        srcEpTag.setEllipsize(TextUtils.TruncateAt.END);
        srcHeader.addView(srcEpTag, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        st.sourcesEpTag = srcEpTag;

        TextView srcStatus = label("", 11, false, textSecondary);
        srcStatus.setSingleLine(true);
        srcHeader.addView(srcStatus);
        st.sourcesStatusTv = srcStatus;

        content.addView(srcHeader);

        HorizontalScrollView chipScroll = new HorizontalScrollView(this);
        chipScroll.setHorizontalScrollBarEnabled(false);
        chipScroll.setNestedScrollingEnabled(false);
        chipScroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LinearLayout chipRow = new LinearLayout(this);
        chipRow.setOrientation(LinearLayout.HORIZONTAL);
        chipRow.setPadding(0, 0, 0, dp(8));
        chipScroll.addView(chipRow);
        content.addView(chipScroll);
        st.filterChipScroll = chipScroll;
        st.filterChipRow = chipRow;

        LinearLayout sourcesWrap = new LinearLayout(this);
        sourcesWrap.setOrientation(LinearLayout.VERTICAL);
        content.addView(sourcesWrap);
        st.sourcesListWrap = sourcesWrap;

        // ==================== SERIES EPISODES SECTION ====================
        LinearLayout epSlot = new LinearLayout(this);
        epSlot.setOrientation(LinearLayout.VERTICAL);
        content.addView(epSlot);
        st.episodesSlot = epSlot;

        renderDetailsSources(st);
        if ("series".equals(st.type)) {
            renderDetailsEpisodes(st);
        }
    }

    private String buildDetailsMetaLine(DetailsPageState st) {
        StringBuilder sb = new StringBuilder();
        sb.append("series".equals(st.type) ? "Series" : "Movie");
        if (!st.year.isEmpty()) sb.append(" · ").append(st.year);
        if (!st.rating.isEmpty()) sb.append(" · ").append(st.rating);
        if (!st.runtime.isEmpty()) sb.append(" · ").append(st.runtime);
        return sb.toString();
    }

    private void populateDetailsGenres(DetailsPageState st) {
        if (st.genreRow == null) return;
        st.genreRow.removeAllViews();
        if (st.genres.isEmpty()) {
            st.genreRow.setVisibility(View.GONE);
            return;
        }
        st.genreRow.setVisibility(View.VISIBLE);
        st.genreRow.setPadding(0, dp(4), 0, dp(2));
        for (int i = 0; i < Math.min(4, st.genres.size()); i++) {
            TextView pill = label(st.genres.get(i), 10, false, textSecondary);
            pill.setIncludeFontPadding(false);
            pill.setPadding(dp(8), dp(4), dp(8), dp(4));
            pill.setBackground(roundedBg(surfaceColor, 8, dividerColor, 1));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            );
            lp.setMargins(0, 0, dp(6), 0);
            st.genreRow.addView(pill, lp);
        }
    }

    private void refreshDetailsActionRow(DetailsPageState st) {
        if (st == null || activeDetails != st) return;
        if (st.saveBtn != null) {
            st.saveBtn.setText(libraryStore.isSaved(st.metaId, st.type) ? "✓ Saved" : "+ Save");
        }
        if (st.watchMarkBtn != null) {
            st.watchMarkBtn.setText(libraryStore.isWatched(st.metaId) ? "Watched ✓" : "Mark watched");
        }
        if ("series".equals(st.type) && !st.sortedEpisodes.isEmpty()) {
            renderDetailsEpisodes(st);
        }
    }

    private void startDetailsMetaLoad(DetailsPageState st, int gen) {
        st.metaLoading = true;
        safeTapExec(() -> {
            List<LoadedAddon> metaAddons = new ArrayList<>();
            for (LoadedAddon addon : addons) {
                if (!addonStore.isEnabled(addon.manifestUrl)) continue;
                if (!StremioClient.supportsResource(addon.manifest, "meta", st.type, st.metaId)) continue;
                metaAddons.add(addon);
            }
            if (metaAddons.isEmpty()) {
                main.post(() -> {
                    if (gen != detailsGeneration || activeDetails != st || isFinishing() || isDestroyed()) return;
                    st.metaLoading = false;
                    if (st.descTv != null && st.description.isEmpty()) st.descTv.setText("No description available.");
                    if ("series".equals(st.type) && st.selectedVideoId == null) {
                        st.selectedVideoId = st.metaId;
                        st.selectedEpisodeLabel = null;
                        st.selectedNextVideoId = null;
                        startDetailsStreamLoad(st, gen);
                    }
                    if ("series".equals(st.type)) renderDetailsEpisodes(st);
                    if (!st.streamsLoading) finishPullToRefresh();
                });
                return;
            }

            List<Future<StremioClient.Result<JSONObject>>> futures = new ArrayList<>();
            CompletionService<StremioClient.Result<JSONObject>> ecs =
                new ExecutorCompletionService<>(tapFanoutPool);
            try {
                for (LoadedAddon addon : metaAddons) {
                    Future<StremioClient.Result<JSONObject>> f =
                        ecs.submit(() -> client.fetchMeta(addon.manifestUrl, st.type, st.metaId));
                    futures.add(f);
                    synchronized (activeDetailsFutures) {
                        activeDetailsFutures.add(f);
                    }
                }
            } catch (Throwable ignored) {
                return;
            }

            // Episode ids differ between addons, so prefer the first addon in the user's order
            long soft = System.currentTimeMillis() + 4500L;
            long hard = System.currentTimeMillis() + 15000L;
            boolean wantVideos = "series".equals(st.type);
            JSONObject[] answers = new JSONObject[futures.size()];
            boolean[] finished = new boolean[futures.size()];
            int finishedCount = 0;
            JSONObject meta = null;
            while (gen == detailsGeneration) {
                JSONObject best = null;
                boolean waitingOnEarlier = false;
                for (int i = 0; i < answers.length && best == null; i++) {
                    if (!finished[i]) waitingOnEarlier = true;
                    else if (answers[i] != null && (!wantVideos || hasVideos(answers[i]))) best = answers[i];
                }
                long now = System.currentTimeMillis();
                if (best != null && (!waitingOnEarlier || now >= soft)) { meta = best; break; }
                long rem = (best != null ? soft : hard) - now;
                if (finishedCount >= answers.length || rem <= 0L) { meta = best; break; }
                try {
                    Future<StremioClient.Result<JSONObject>> done = ecs.poll(rem, TimeUnit.MILLISECONDS);
                    if (done == null) continue;
                    int idx = futures.indexOf(done);
                    finished[idx] = true;
                    finishedCount++;
                    StremioClient.Result<JSONObject> res = done.get();
                    if (res != null && res.data != null) answers[idx] = res.data.optJSONObject("meta");
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (Throwable ignored) {}
            }
            for (int i = 0; i < answers.length && meta == null; i++) meta = answers[i];
            for (Future<?> f : futures) {
                try { f.cancel(true); } catch (Throwable ignored) {}
            }
            synchronized (activeDetailsFutures) {
                activeDetailsFutures.removeAll(futures);
            }

            final JSONObject finalMeta = meta;
            main.post(() -> {
                if (gen != detailsGeneration || activeDetails != st || isFinishing() || isDestroyed()) return;
                st.metaLoading = false;
                if (finalMeta != null) {
                    String newTitle = finalMeta.optString("name", "");
                    if (!newTitle.isEmpty()) st.title = newTitle;
                    String newPoster = finalMeta.optString("poster", "");
                    if (!newPoster.isEmpty()) st.poster = newPoster;
                    String newBg = finalMeta.optString("background", "");
                    boolean heroChanged = false;
                    if (!newBg.isEmpty() && !newBg.equals(st.background)) {
                        st.background = newBg;
                        heroChanged = true;
                    } else if (st.background.isEmpty() && !newPoster.isEmpty() && st.backdropIv != null) {
                        heroChanged = true;
                    }
                    String newYear = finalMeta.optString("releaseInfo", "");
                    if (!newYear.isEmpty()) st.year = newYear;
                    String newRating = finalMeta.optString("imdbRating", "");
                    if (!newRating.isEmpty()) st.rating = "IMDb " + newRating;
                    String newRuntime = finalMeta.optString("runtime", "");
                    if (!newRuntime.isEmpty()) st.runtime = newRuntime;
                    String newDesc = finalMeta.optString("description", "");
                    if (!newDesc.isEmpty()) st.description = newDesc;

                    JSONArray gArr = finalMeta.optJSONArray("genres");
                    if (gArr != null && gArr.length() > 0) {
                        st.genres.clear();
                        for (int i = 0; i < Math.min(4, gArr.length()); i++) {
                            String g = gArr.optString(i, "").trim();
                            if (!g.isEmpty()) st.genres.add(g);
                        }
                    }

                    if (st.titleTv != null) st.titleTv.setText(st.title.isEmpty() ? "Untitled" : st.title);
                    if (st.metaTv != null) st.metaTv.setText(buildDetailsMetaLine(st));
                    if (st.descTv != null) {
                        st.descTv.setText(!st.description.isEmpty() ? st.description : "No description available.");
                    }
                    populateDetailsGenres(st);
                    if (heroChanged && st.backdropIv != null) {
                        String heroUrl = !st.background.isEmpty() ? st.background : st.poster;
                        if (!heroUrl.isEmpty()) {
                            int screenW = getResources().getDisplayMetrics().widthPixels;
                            PosterLoader.load(st.backdropIv, heroUrl, Math.min(screenW, 720), 0);
                        }
                    }

                    if ("series".equals(st.type)) {
                        JSONArray videos = finalMeta.optJSONArray("videos");
                        if (videos != null && videos.length() > 0) {
                            populateDetailsEpisodesData(st, videos);
                            renderDetailsEpisodes(st);
                            if (st.selectedVideoId != null) {
                                startDetailsStreamLoad(st, gen);
                            }
                            return;
                        }
                    }
                } else if (st.descTv != null && st.description.isEmpty()) {
                    st.descTv.setText("No description available.");
                }

                if ("series".equals(st.type)) {
                    if (st.selectedVideoId == null && finalMeta == null && st.metaId.startsWith("tt")) {
                        st.streamErrors.clear();
                        st.streamErrors.add("Couldn't load the episode list. Tap Retry sources.");
                        renderDetailsSources(st);
                    } else if (st.selectedVideoId == null) {
                        st.selectedVideoId = st.metaId;
                        st.selectedEpisodeLabel = null;
                        st.selectedNextVideoId = null;
                        startDetailsStreamLoad(st, gen);
                    }
                    renderDetailsEpisodes(st);
                }
                if (!st.streamsLoading) finishPullToRefresh();
            });
        });
    }

    private static boolean hasVideos(JSONObject meta) {
        JSONArray videos = meta.optJSONArray("videos");
        return videos != null && videos.length() > 0;
    }

    private void populateDetailsEpisodesData(DetailsPageState st, JSONArray videos) {
        st.sortedEpisodes.clear();
        Set<Integer> seasonsSet = new HashSet<>();
        for (int i = 0; i < videos.length(); i++) {
            JSONObject o = videos.optJSONObject(i);
            if (o != null) {
                try {
                    if (!o.has("episode") && o.has("number")) o.put("episode", o.optInt("number"));
                    if (o.optString("id", "").isEmpty() && o.has("episode")) {
                        o.put("id", st.metaId + ":" + o.optInt("season", 1) + ":" + o.optInt("episode"));
                    }
                } catch (org.json.JSONException ignored) {}
                st.sortedEpisodes.add(o);
                seasonsSet.add(o.optInt("season", 1));
            }
        }
        st.sortedEpisodes.sort((a, b) -> {
            int sa = a.optInt("season", 1);
            int sb = b.optInt("season", 1);
            if (sa != sb) return Integer.compare(sa, sb);
            return Integer.compare(a.optInt("episode", 0), b.optInt("episode", 0));
        });
        st.seasons.clear();
        st.seasons.addAll(seasonsSet);
        Collections.sort(st.seasons);

        episodeIds = new String[st.sortedEpisodes.size()];
        episodeLabels = new String[st.sortedEpisodes.size()];
        int resumedIdx = -1;
        int firstUnwatchedIdx = -1;
        int firstRegularIdx = -1;
        int firstRegularUnwatchedIdx = -1;
        for (int i = 0; i < st.sortedEpisodes.size(); i++) {
            JSONObject ep = st.sortedEpisodes.get(i);
            int sNum = ep.optInt("season", 1);
            int eNum = ep.optInt("episode", i + 1);
            String eid = ep.optString("id", "");
            episodeIds[i] = eid;
            episodeLabels[i] = "S" + sNum + "E" + eNum + " · " + ep.optString("title", "Episode " + eNum);
            if (sNum > 0 && firstRegularIdx < 0) firstRegularIdx = i;
            if (!eid.isEmpty()) {
                boolean watched = libraryStore.isWatched(eid);
                long pos = libraryStore.getPositionMs(eid);
                if (!watched && pos > 5000L && resumedIdx < 0) resumedIdx = i;
                if (!watched && firstUnwatchedIdx < 0) firstUnwatchedIdx = i;
                if (sNum > 0 && !watched && firstRegularUnwatchedIdx < 0) firstRegularUnwatchedIdx = i;
            }
        }

        if (!st.sortedEpisodes.isEmpty()) {
            // Prefer regular seasons (> 0) over Season 0 (Specials) for default selection
            int pickIdx = resumedIdx >= 0 ? resumedIdx
                : (firstRegularUnwatchedIdx >= 0 ? firstRegularUnwatchedIdx
                : (firstRegularIdx >= 0 ? firstRegularIdx
                : (firstUnwatchedIdx >= 0 ? firstUnwatchedIdx : 0)));
            JSONObject ep = st.sortedEpisodes.get(pickIdx);
            st.selectedSeason = ep.optInt("season", st.seasons.isEmpty() ? 1 : st.seasons.get(0));
            st.selectedVideoId = ep.optString("id", st.metaId);
            int eNum = ep.optInt("episode", pickIdx + 1);
            st.selectedEpisodeLabel = "S" + st.selectedSeason + "E" + eNum + " · " + ep.optString("title", "Episode " + eNum);
            st.selectedNextVideoId = (pickIdx + 1 < st.sortedEpisodes.size())
                ? st.sortedEpisodes.get(pickIdx + 1).optString("id", null) : null;
        }
    }

    private void startDetailsStreamLoad(DetailsPageState st, int gen) {
        final String videoId = st.selectedVideoId;
        if (videoId == null || videoId.isEmpty()) return;

        cancelDetailsStreamRequests(st);
        final int streamGen = st.streamRequestGen;
        st.streamsLoading = true;
        st.skippedNonHttp = 0;
        st.skippedTorrents = 0;
        st.skippedExternal = 0;
        st.streamAddonsTotal = 0;
        st.streamAddonsDone = 0;
        st.activeStreamFilter = "All";
        st.streams.clear();
        st.streamErrors.clear();
        renderDetailsSources(st);

        safeStreamExec(() -> {
            List<LoadedAddon> streamAddons = new ArrayList<>();
            for (LoadedAddon addon : addons) {
                if (!addonStore.isEnabled(addon.manifestUrl)) continue;
                if (!StremioClient.supportsResource(addon.manifest, "stream", st.type, videoId)) continue;
                streamAddons.add(addon);
            }
            if (streamAddons.isEmpty()) {
                main.post(() -> {
                    if (gen != detailsGeneration || streamGen != st.streamRequestGen || activeDetails != st) return;
                    st.streamsLoading = false;
                    renderDetailsSources(st);
                });
                return;
            }

            main.post(() -> {
                if (gen != detailsGeneration || streamGen != st.streamRequestGen || activeDetails != st) return;
                st.streamAddonsTotal = streamAddons.size();
                renderDetailsSources(st);
            });

            CompletionService<AddonStreamResult> ecs =
                new ExecutorCompletionService<>(streamFanoutPool);
            List<Future<AddonStreamResult>> futures = new ArrayList<>();
            try {
                for (LoadedAddon addon : streamAddons) {
                    final String aName = addon.name;
                    final String aUrl = addon.manifestUrl;
                    Future<AddonStreamResult> f = ecs.submit(() -> {
                        StremioClient.Result<StremioClient.StreamBatch> res =
                            client.fetchHttpStreams(aUrl, aName, st.type, videoId);
                        // One automatic quick retry on cold timeout / unreachable socket error
                        if (res != null && res.error != null && !Thread.currentThread().isInterrupted()
                            && gen == detailsGeneration && streamGen == st.streamRequestGen
                            && isTransientStreamError(res.error)) {
                            try { Thread.sleep(350L); } catch (InterruptedException ie) {
                                Thread.currentThread().interrupt();
                                return new AddonStreamResult(aName, res);
                            }
                            if (gen == detailsGeneration && streamGen == st.streamRequestGen) {
                                res = client.fetchHttpStreams(aUrl, aName, st.type, videoId);
                            }
                        }
                        return new AddonStreamResult(aName, res);
                    });
                    futures.add(f);
                    synchronized (st.activeStreamFutures) {
                        st.activeStreamFutures.add(f);
                    }
                }
            } catch (Throwable ignored) {
                main.post(() -> {
                    if (gen != detailsGeneration || streamGen != st.streamRequestGen || activeDetails != st) return;
                    st.streamsLoading = false;
                    renderDetailsSources(st);
                });
                return;
            }

            List<StremioClient.StreamCandidate> collected = new ArrayList<>();
            Set<String> seenUrls = new HashSet<>();
            List<String> errs = new ArrayList<>();
            int skippedTotal = 0;
            int skippedTorrentsTotal = 0;
            int skippedExternalTotal = 0;
            int doneCount = 0;
            boolean hitDeadline = false;
            long deadline = System.currentTimeMillis() + 40000L;

            for (int i = 0; i < futures.size(); i++) {
                if (gen != detailsGeneration || streamGen != st.streamRequestGen) break;
                long rem = deadline - System.currentTimeMillis();
                if (rem <= 0L) {
                    hitDeadline = true;
                    break;
                }
                try {
                    Future<AddonStreamResult> done = ecs.poll(Math.max(80L, rem), TimeUnit.MILLISECONDS);
                    if (done == null) {
                        hitDeadline = true;
                        break;
                    }
                    doneCount++;
                    AddonStreamResult wrapped = done.get();
                    String addonName = wrapped != null ? wrapped.addonName : "Addon";
                    StremioClient.Result<StremioClient.StreamBatch> res = wrapped != null ? wrapped.result : null;
                    if (res != null && res.error != null) {
                        errs.add(addonName + ": " + res.error);
                    } else if (res != null && res.data != null) {
                        skippedTotal += res.data.skippedNonHttp;
                        skippedTorrentsTotal += res.data.skippedTorrents;
                        skippedExternalTotal += res.data.skippedExternal;
                        for (StremioClient.StreamCandidate sc : res.data.httpStreams) {
                            if (sc != null && sc.url != null && seenUrls.add(sc.url)) {
                                collected.add(sc);
                            }
                        }
                    }
                } catch (Throwable ignored) {
                    doneCount++;
                }

                // Sort snapshot and push live update as soon as each addon finishes
                List<StremioClient.StreamCandidate> snapshot = new ArrayList<>(collected);
                sortStreamCandidates(snapshot);
                final int fDone = doneCount;
                final int fSkipped = skippedTotal;
                final int fSkippedTorrents = skippedTorrentsTotal;
                final int fSkippedExternal = skippedExternalTotal;
                final List<String> fErrs = new ArrayList<>(errs);
                main.post(() -> {
                    if (gen != detailsGeneration || streamGen != st.streamRequestGen || activeDetails != st) return;
                    st.streams.clear();
                    st.streams.addAll(snapshot);
                    st.streamErrors.clear();
                    st.streamErrors.addAll(fErrs);
                    st.skippedNonHttp = fSkipped;
                    st.skippedTorrents = fSkippedTorrents;
                    st.skippedExternal = fSkippedExternal;
                    st.streamAddonsDone = fDone;
                    renderDetailsSources(st);
                });
            }

            if (hitDeadline && collected.isEmpty() && errs.isEmpty()) {
                errs.add("Addons took too long to respond on first load. Tap Retry sources.");
            }

            for (Future<?> f : futures) {
                try { f.cancel(true); } catch (Throwable ignored) {}
            }
            synchronized (st.activeStreamFutures) {
                st.activeStreamFutures.removeAll(futures);
            }

            final List<String> finalErrs = new ArrayList<>(errs);
            main.post(() -> {
                if (gen != detailsGeneration || streamGen != st.streamRequestGen || activeDetails != st) return;
                st.streamErrors.clear();
                st.streamErrors.addAll(finalErrs);
                st.streamsLoading = false;
                renderDetailsSources(st);
                finishPullToRefresh();
            });
        });
    }

    private boolean isTransientStreamError(String err) {
        if (err == null) return false;
        String lower = err.toLowerCase(java.util.Locale.US);
        return lower.contains("unreachable") || lower.contains("http 5"); // a timeout already waited 30 s
    }

    private void sortStreamCandidates(List<StremioClient.StreamCandidate> list) {
        String sortMode = libraryStore.getStreamSort();
        if ("size".equals(sortMode)) {
            list.sort((a, b) -> Long.compare(
                a.sizeBytes <= 0 ? Long.MAX_VALUE : a.sizeBytes,
                b.sizeBytes <= 0 ? Long.MAX_VALUE : b.sizeBytes
            ));
        } else if ("addon".equals(sortMode)) {
            list.sort(Comparator.comparing(s -> s.addonName.toLowerCase()));
        } else {
            list.sort((a, b) -> Integer.compare(qualityRank(b.quality), qualityRank(a.quality)));
        }
    }

    private void renderDetailsSources(DetailsPageState st) {
        if (st == null || activeDetails != st || st.sourcesListWrap == null) return;

        // Show selected episode label next to "Sources" for series
        if (st.sourcesEpTag != null) {
            if ("series".equals(st.type) && st.selectedEpisodeLabel != null && !st.selectedEpisodeLabel.isEmpty()) {
                String compact = st.selectedEpisodeLabel;
                int sep = compact.indexOf(" · ");
                if (sep > 0) compact = compact.substring(0, sep);
                st.sourcesEpTag.setText(compact);
                st.sourcesEpTag.setVisibility(View.VISIBLE);
            } else {
                st.sourcesEpTag.setText("");
                st.sourcesEpTag.setVisibility(View.GONE);
            }
        }

        // Header status text
        if (st.sourcesStatusTv != null) {
            String status;
            if (st.streamsLoading) {
                if (st.streamAddonsTotal > 0) {
                    status = st.streams.isEmpty()
                        ? ("Searching " + st.streamAddonsDone + "/" + st.streamAddonsTotal + "…")
                        : (st.streams.size() + " found · " + st.streamAddonsDone + "/" + st.streamAddonsTotal);
                } else {
                    status = "Searching…";
                }
            } else if (!st.streams.isEmpty()) {
                String skippedNote = StremioClient.formatSkippedSummary(st.skippedTorrents, st.skippedExternal);
                status = st.streams.size() + (st.streams.size() == 1 ? " source" : " sources")
                    + (!skippedNote.isEmpty() ? " · " + skippedNote : "");
            } else if ("series".equals(st.type) && st.metaLoading) {
                status = "Loading episodes…";
            } else {
                status = "0 sources";
            }
            st.sourcesStatusTv.setText(status);
        }

        // Filter chips (All · 4K · 1080p · 720p · Addons)
        if (st.filterChipScroll != null && st.filterChipRow != null) {
            st.filterChipRow.removeAllViews();
            if (st.streams.size() > 1) {
                st.filterChipScroll.setVisibility(View.VISIBLE);
                List<String> filterChips = new ArrayList<>();
                filterChips.add("All");
                for (String q : new String[]{"4K", "1080p", "720p", "480p"}) {
                    for (StremioClient.StreamCandidate sc : st.streams) {
                        if (q.equals(sc.quality)) { filterChips.add(q); break; }
                    }
                }
                Set<String> seenAddons = new HashSet<>();
                for (StremioClient.StreamCandidate sc : st.streams) {
                    if (seenAddons.add(sc.addonName) && seenAddons.size() <= 4) {
                        filterChips.add(sc.addonName);
                    }
                }
                if (!filterChips.contains(st.activeStreamFilter)) st.activeStreamFilter = "All";

                for (String f : filterChips) {
                    boolean active = f.equals(st.activeStreamFilter);
                    Button cb = new Button(this);
                    cb.setText(f);
                    cb.setAllCaps(false);
                    cb.setTextSize(11f);
                    cb.setTypeface(active ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                    cb.setTextColor(active ? Color.WHITE : textPrimary);
                    cb.setIncludeFontPadding(false);
                    cb.setGravity(Gravity.CENTER);
                    cb.setMinHeight(0);
                    cb.setMinimumHeight(0);
                    cb.setMinWidth(0);
                    cb.setMinimumWidth(0);
                    cb.setPadding(dp(11), dp(5), dp(11), dp(5));
                    cb.setBackground(roundedBg(active ? accentColor : surfaceColor, 10, active ? 0 : dividerColor, active ? 0 : 1));
                    cb.setOnClickListener(v -> {
                        st.activeStreamFilter = f;
                        renderDetailsSources(st);
                    });
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, dp(29)
                    );
                    lp.setMargins(0, 0, dp(6), 0);
                    st.filterChipRow.addView(cb, lp);
                }
            } else {
                st.filterChipScroll.setVisibility(View.GONE);
            }
        }

        // Source cards list
        st.sourcesListWrap.removeAllViews();
        if (st.streams.isEmpty()) {
            LinearLayout emptyBox = new LinearLayout(this);
            emptyBox.setOrientation(LinearLayout.VERTICAL);
            emptyBox.setBackground(roundedBg(surfaceColor, 12, dividerColor, 1));
            emptyBox.setPadding(dp(14), dp(14), dp(14), dp(14));

            if (st.streamsLoading || ("series".equals(st.type) && st.metaLoading)) {
                emptyBox.addView(label("Finding playable sources…", 13, true, textPrimary));
                TextView sub = label("Querying your enabled addons for direct HTTP streams.", 11, false, textSecondary);
                sub.setPadding(0, dp(3), 0, 0);
                emptyBox.addView(sub);
            } else {
                emptyBox.addView(label("No direct HTTP streams returned", 13, true, textPrimary));
                String skippedNote = StremioClient.formatSkippedSummary(st.skippedTorrents, st.skippedExternal);
                String msg = !skippedNote.isEmpty()
                    ? ("Skipped non-direct entries (" + skippedNote + "). Only direct HTTP/debrid streams are playable.")
                    : "Try refreshing or enable another stream addon in Settings.";
                if (!st.streamErrors.isEmpty()) {
                    msg += "\n" + TextUtils.join("\n", st.streamErrors);
                }
                TextView sub = label(msg, 11, false, textSecondary);
                sub.setPadding(0, dp(4), 0, dp(10));
                emptyBox.addView(sub);

                Button retry = outlineButton("Retry sources");
                retry.setOnClickListener(v -> {
                    if ("series".equals(st.type) && st.selectedVideoId == null) {
                        startDetailsMetaLoad(st, detailsGeneration);
                    } else {
                        startDetailsStreamLoad(st, detailsGeneration);
                    }
                });
                emptyBox.addView(retry, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34)));
            }
            LinearLayout.LayoutParams eLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            );
            eLp.setMargins(0, 0, 0, dp(10));
            st.sourcesListWrap.addView(emptyBox, eLp);
            return;
        }

        int shown = 0;
        for (StremioClient.StreamCandidate sc : st.streams) {
            String flt = st.activeStreamFilter;
            if (!"All".equals(flt) && !flt.equals(sc.quality) && !flt.equals(sc.addonName)) continue;
            shown++;
            st.sourcesListWrap.addView(buildNuvioStreamCard(st, sc));
        }
        if (shown == 0) {
            TextView noMatch = label("No streams match this filter.", 12, false, textSecondary);
            noMatch.setPadding(0, dp(8), 0, dp(10));
            st.sourcesListWrap.addView(noMatch);
        } else {
            TextView hint = label("Tap to play · Long-press to download or copy link", 11, false, textSecondary);
            hint.setGravity(Gravity.CENTER);
            hint.setPadding(0, dp(2), 0, dp(8));
            st.sourcesListWrap.addView(hint);
        }
    }

    private View buildNuvioStreamCard(DetailsPageState st, StremioClient.StreamCandidate sc) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackground(roundedBg(surfaceColor, 12, dividerColor, 1));
        card.setPadding(dp(10), dp(10), dp(12), dp(10));
        HostUiBridge.applyHostRipple(card);

        // Left quality badge pill (Nuvio style)
        String qText = (sc.quality != null && !sc.quality.isEmpty()) ? sc.quality : "Auto";
        int qBg;
        int qFg;
        if ("4K".equals(qText)) {
            qBg = darkMode ? Color.argb(60, 245, 158, 11) : Color.parseColor("#FEF3C7");
            qFg = darkMode ? Color.parseColor("#FBBF24") : Color.parseColor("#B45309");
        } else if ("1080p".equals(qText)) {
            qBg = darkMode ? Color.argb(60, 59, 130, 246) : Color.parseColor("#DBEAFE");
            qFg = darkMode ? Color.parseColor("#60A5FA") : Color.parseColor("#1D4ED8");
        } else if ("720p".equals(qText)) {
            qBg = darkMode ? Color.argb(60, 16, 185, 129) : Color.parseColor("#D1FAE5");
            qFg = darkMode ? Color.parseColor("#34D399") : Color.parseColor("#047857");
        } else {
            qBg = surface2Color;
            qFg = textPrimary;
        }
        LinearLayout badge = new LinearLayout(this);
        badge.setOrientation(LinearLayout.VERTICAL);
        badge.setGravity(Gravity.CENTER);
        badge.setBackground(roundedBg(qBg, 9, 0, 0));
        badge.setPadding(dp(6), dp(6), dp(6), dp(6));

        TextView qTv = label(qText, 12, true, qFg);
        qTv.setIncludeFontPadding(false);
        qTv.setSingleLine(true);
        badge.addView(qTv);

        String sz = sc.formattedSize();
        if (!sz.isEmpty()) {
            TextView szTv = label(sz, 9, false, qFg);
            szTv.setIncludeFontPadding(false);
            szTv.setSingleLine(true);
            szTv.setPadding(0, dp(2), 0, 0);
            badge.addView(szTv);
        }
        card.addView(badge, new LinearLayout.LayoutParams(dp(58), ViewGroup.LayoutParams.WRAP_CONTENT));

        // Center metadata column
        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);
        info.setPadding(dp(11), 0, dp(8), 0);

        String topLine = sc.addonName + (sc.tags != null && !sc.tags.isEmpty() ? " · " + sc.tags : "");
        TextView headTv = label(topLine, 12, true, textPrimary);
        headTv.setSingleLine(true);
        headTv.setEllipsize(TextUtils.TruncateAt.END);
        info.addView(headTv);

        TextView subTv = label(sc.title != null ? sc.title : "", 11, false, textSecondary);
        subTv.setMaxLines(2);
        subTv.setEllipsize(TextUtils.TruncateAt.END);
        subTv.setPadding(0, dp(2), 0, 0);
        info.addView(subTv);
        card.addView(info, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        // Right play indicator
        TextView playTv = label("▶", 13, true, accentColor);
        playTv.setIncludeFontPadding(false);
        card.addView(playTv);

        card.setOnClickListener(v -> launchStreamPlayer(st, sc));
        card.setLongClickable(true);
        card.setOnLongClickListener(v -> {
            showStreamActionDialog(st.title, st.selectedEpisodeLabel, sc);
            return true;
        });

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        lp.setMargins(0, 0, 0, dp(8));
        card.setLayoutParams(lp);
        return card;
    }

    private void launchStreamPlayer(DetailsPageState st, StremioClient.StreamCandidate sc) {
        Intent intent = new Intent(this, YouTubeStyledPlayerActivity.class);
        intent.putExtra("stream_url", sc.url);
        if (sc.proxyHeadersJson != null && !sc.proxyHeadersJson.isEmpty()) {
            intent.putExtra("proxy_headers", sc.proxyHeadersJson);
        }
        String vid = (st.selectedVideoId != null && !st.selectedVideoId.isEmpty()) ? st.selectedVideoId : st.metaId;
        intent.putExtra("meta_id", st.metaId);
        intent.putExtra("media_type", st.type);
        intent.putExtra("video_id", vid);
        intent.putExtra("title", st.title);
        intent.putExtra("poster", st.poster);
        if (st.selectedEpisodeLabel != null) intent.putExtra("episode_label", st.selectedEpisodeLabel);
        if (st.selectedNextVideoId != null) intent.putExtra("next_video_id", st.selectedNextVideoId);
        if ("series".equals(st.type) && episodeIds != null) {
            intent.putExtra("episode_ids", episodeIds);
            intent.putExtra("episode_labels", episodeLabels);
        }
        intent.putExtra("stream_addon", sc.addonName);
        intent.putExtra("stream_quality", sc.quality);
        startActivity(intent);
    }

    private void showStreamActionDialog(String title, String episodeLabel, StremioClient.StreamCandidate sc) {
        if (sc == null || sc.url == null || sc.url.trim().isEmpty()) return;
        boolean wifiOnly = libraryStore.getWifiOnlyDownloads();
        String[] options = {
            wifiOnly ? "Download (Wi-Fi only)" : "Download (Wi-Fi + mobile)",
            "Copy stream link"
        };
        String header = (sc.quality != null && !sc.quality.isEmpty() ? sc.quality + " · " : "") + sc.addonName;
        new AlertDialog.Builder(this)
            .setTitle(header)
            .setItems(options, (d, which) -> {
                if (which == 0) {
                    enqueueStreamDownload(title, episodeLabel, sc);
                } else {
                    try {
                        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                        if (cm != null) {
                            cm.setPrimaryClip(ClipData.newPlainText("Stream URL", sc.url));
                            Toast.makeText(this, "Copied stream link", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Throwable ignored) {}
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void enqueueStreamDownload(String title, String episodeLabel, StremioClient.StreamCandidate sc) {
        String url = sc.url != null ? sc.url.trim() : "";
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            Toast.makeText(this, "Only direct HTTP/HTTPS streams can be downloaded.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (isAdaptivePlaylistUrl(url)) {
            new AlertDialog.Builder(this)
                .setTitle("HLS / DASH stream")
                .setMessage("This source is a streaming playlist (.m3u8 / .mpd) rather than a single video file. Android's built-in downloader cannot merge playlists without heavy tools like FFmpeg. Pick a direct MP4/MKV source instead, or copy the link.")
                .setPositiveButton("Copy link", (d, w) -> {
                    try {
                        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                        if (cm != null) {
                            cm.setPrimaryClip(ClipData.newPlainText("Stream URL", url));
                            Toast.makeText(this, "Copied stream link", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Throwable ignored) {}
                })
                .setNegativeButton("Close", null)
                .show();
            return;
        }
        DownloadManager dm = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
        if (dm == null) {
            Toast.makeText(this, "Download manager unavailable on this device.", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            String fileName = buildDownloadFileName(title, episodeLabel, sc.quality, url);
            DownloadManager.Request req = new DownloadManager.Request(Uri.parse(url));
            req.setTitle(fileName);
            req.setDescription(sc.addonName != null && !sc.addonName.isEmpty() ? sc.addonName : "TubeStream download");
            req.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            boolean wifiOnly = libraryStore.getWifiOnlyDownloads();
            req.setAllowedOverMetered(!wifiOnly);
            req.setAllowedNetworkTypes(wifiOnly
                ? DownloadManager.Request.NETWORK_WIFI
                : (DownloadManager.Request.NETWORK_WIFI | DownloadManager.Request.NETWORK_MOBILE));
            req.setAllowedOverRoaming(false);

            if (sc.proxyHeadersJson != null && !sc.proxyHeadersJson.isEmpty()) {
                try {
                    JSONObject headers = new JSONObject(sc.proxyHeadersJson);
                    Iterator<String> keys = headers.keys();
                    while (keys.hasNext()) {
                        String k = keys.next();
                        if (k == null) continue;
                        String lk = k.trim().toLowerCase();
                        if (lk.isEmpty() || "host".equals(lk) || "content-length".equals(lk) || "connection".equals(lk)) {
                            continue;
                        }
                        String v = headers.optString(k, "");
                        if (!v.isEmpty()) req.addRequestHeader(k.trim(), v);
                    }
                } catch (Throwable ignored) {}
            }

            boolean usedAppFolder = false;
            try {
                req.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName);
            } catch (SecurityException se) {
                usedAppFolder = true;
                req.setDestinationInExternalFilesDir(this, Environment.DIRECTORY_DOWNLOADS, fileName);
            }
            long downloadId = dm.enqueue(req);
            LibraryStore.DownloadRecord rec = new LibraryStore.DownloadRecord();
            rec.downloadId = downloadId;
            rec.fileName = fileName;
            rec.title = title != null && !title.trim().isEmpty()
                ? (title.trim() + (episodeLabel != null && !episodeLabel.trim().isEmpty() ? " · " + episodeLabel.trim() : ""))
                : fileName;
            rec.quality = sc.quality != null ? sc.quality : "";
            rec.addonName = sc.addonName != null ? sc.addonName : "";
            rec.url = url;
            rec.usedAppFolder = usedAppFolder;
            rec.startedAtMs = System.currentTimeMillis();
            libraryStore.addDownload(rec);
            Toast.makeText(
                this,
                (wifiOnly ? "Queued (Wi-Fi only) · Track in Library: " : "Downloading · Track in Library: ") + fileName,
                Toast.LENGTH_LONG
            ).show();
        } catch (Throwable t) {
            Toast.makeText(this, "Could not start download. Try copying the link instead.", Toast.LENGTH_LONG).show();
        }
    }

    private static boolean isAdaptivePlaylistUrl(String url) {
        String lower = url.toLowerCase();
        int q = lower.indexOf('?');
        if (q >= 0) lower = lower.substring(0, q);
        int h = lower.indexOf('#');
        if (h >= 0) lower = lower.substring(0, h);
        return lower.endsWith(".m3u8") || lower.endsWith(".mpd") || lower.contains("/playlist.m3u8");
    }

    private static String buildDownloadFileName(String title, String episodeLabel, String quality, String url) {
        StringBuilder name = new StringBuilder();
        name.append(title != null && !title.trim().isEmpty() ? title.trim() : "video");
        if (episodeLabel != null && !episodeLabel.trim().isEmpty()) {
            String compact = episodeLabel.trim();
            int sep = compact.indexOf(" · ");
            if (sep > 0) compact = compact.substring(0, sep);
            name.append(" - ").append(compact);
        }
        if (quality != null && !quality.trim().isEmpty() && !"Auto".equalsIgnoreCase(quality.trim())) {
            name.append(" - ").append(quality.trim());
        }
        String sanitized = name.toString()
            .replaceAll("[\\\\/:*?\"<>|\\r\\n\\t]+", " ")
            .replaceAll("\\s+", " ")
            .trim();
        if (sanitized.length() > 80) sanitized = sanitized.substring(0, 80).trim();
        if (sanitized.isEmpty()) sanitized = "video";

        String ext = ".mp4";
        try {
            String path = Uri.parse(url).getPath();
            if (path != null) {
                String lp = path.toLowerCase();
                for (String candidate : new String[]{".mkv", ".mp4", ".webm", ".avi", ".mov", ".ts"}) {
                    if (lp.endsWith(candidate)) {
                        ext = candidate;
                        break;
                    }
                }
            }
        } catch (Throwable ignored) {}
        return sanitized + ext;
    }

    private void renderDetailsEpisodes(DetailsPageState st) {
        if (st == null || activeDetails != st || st.episodesSlot == null) return;
        st.episodesSlot.removeAllViews();
        if (!"series".equals(st.type)) return;

        if (st.sortedEpisodes.isEmpty()) {
            if (st.metaLoading) {
                TextView loading = label("Loading episodes…", 12, false, textSecondary);
                loading.setPadding(0, dp(8), 0, dp(8));
                st.episodesSlot.addView(loading);
            }
            return;
        }

        st.episodesSlot.addView(divider());
        st.episodesSlot.addView(sectionHeader("Episodes"));

        // Season pills
        HorizontalScrollView seasonBar = new HorizontalScrollView(this);
        seasonBar.setHorizontalScrollBarEnabled(false);
        seasonBar.setNestedScrollingEnabled(false);
        seasonBar.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LinearLayout seasonRow = new LinearLayout(this);
        seasonRow.setOrientation(LinearLayout.HORIZONTAL);
        for (int s : st.seasons) {
            boolean active = s == st.selectedSeason;
            Button sb = new Button(this);
            sb.setText(s == 0 ? "Specials" : ("Season " + s));
            sb.setAllCaps(false);
            sb.setTextSize(11f);
            sb.setTypeface(active ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            sb.setTextColor(active ? Color.WHITE : textPrimary);
            sb.setIncludeFontPadding(false);
            sb.setGravity(Gravity.CENTER);
            sb.setMinHeight(0);
            sb.setMinimumHeight(0);
            sb.setMinWidth(0);
            sb.setMinimumWidth(0);
            sb.setPadding(dp(12), dp(5), dp(12), dp(5));
            sb.setBackground(roundedBg(active ? accentColor : surfaceColor, 10, active ? 0 : dividerColor, active ? 0 : 1));
            sb.setOnClickListener(v -> {
                st.selectedSeason = s;
                renderDetailsEpisodes(st);
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(32)
            );
            lp.setMargins(0, 0, dp(6), dp(8));
            seasonRow.addView(sb, lp);
        }
        seasonBar.addView(seasonRow);
        st.episodesSlot.addView(seasonBar);

        // Bulk mark season watched toggle
        List<String> seasonEpIds = new ArrayList<>();
        boolean allSeasonWatched = true;
        for (JSONObject ep : st.sortedEpisodes) {
            if (ep.optInt("season", 1) != st.selectedSeason) continue;
            String eid = ep.optString("id", "");
            if (!eid.isEmpty()) {
                seasonEpIds.add(eid);
                if (!libraryStore.isWatched(eid)) allSeasonWatched = false;
            }
        }
        if (!seasonEpIds.isEmpty()) {
            final boolean markTarget = !allSeasonWatched;
            Button bulkBtn = outlineButton(allSeasonWatched ? "Unmark season watched" : "Mark season watched");
            bulkBtn.setTextSize(11f);
            bulkBtn.setOnClickListener(v -> {
                libraryStore.setManyWatched(seasonEpIds, markTarget);
                renderDetailsEpisodes(st);
            });
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(32)
            );
            blp.setMargins(0, 0, 0, dp(8));
            st.episodesSlot.addView(bulkBtn, blp);
        }

        // Episode cards — tapping switches active episode and loads its sources inline
        for (int i = 0; i < st.sortedEpisodes.size(); i++) {
            JSONObject ep = st.sortedEpisodes.get(i);
            if (ep.optInt("season", 1) != st.selectedSeason) continue;
            final String epId = ep.optString("id", "");
            final int sNum = ep.optInt("season", 1);
            final int eNum = ep.optInt("episode", i + 1);
            final String eTitle = ep.optString("title", "Episode " + eNum);
            final String epLabel = "S" + sNum + "E" + eNum + " · " + eTitle;
            final String nextVideoId = (i + 1 < st.sortedEpisodes.size())
                ? st.sortedEpisodes.get(i + 1).optString("id", null) : null;

            long posMs = libraryStore.getPositionMs(epId);
            boolean watched = libraryStore.isWatched(epId);
            boolean selected = epId.equals(st.selectedVideoId);

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setBackground(roundedBg(
                selected ? (darkMode ? Color.argb(45, 255, 0, 51) : Color.parseColor("#FFF1F2")) : surfaceColor,
                10,
                selected ? accentColor : dividerColor,
                selected ? 1 : 1
            ));
            row.setPadding(dp(12), dp(10), dp(12), dp(10));
            HostUiBridge.applyHostRipple(row);

            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            TextView epTitleTv = label((watched ? "✓ " : "") + epLabel, 12, true, selected ? accentColor : textPrimary);
            epTitleTv.setMaxLines(1);
            epTitleTv.setEllipsize(TextUtils.TruncateAt.END);
            texts.addView(epTitleTv);

            String sub = selected ? "Showing sources above"
                : (watched ? "Watched" : (posMs > 5000L ? "Resume at " + formatMs(posMs) : "Tap to load sources"));
            TextView epSubTv = label(sub, 10, false, textSecondary);
            epSubTv.setPadding(0, dp(2), 0, 0);
            texts.addView(epSubTv);
            row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView badge = label(selected ? "ACTIVE" : "SOURCES", 9, true, selected ? accentColor : textSecondary);
            badge.setPadding(dp(8), 0, 0, 0);
            row.addView(badge);

            row.setOnClickListener(v -> {
                if (activeDetails != st) return;
                st.selectedVideoId = epId;
                st.selectedEpisodeLabel = epLabel;
                st.selectedNextVideoId = nextVideoId;
                renderDetailsEpisodes(st);
                startDetailsStreamLoad(st, detailsGeneration);
                if (mainScroll != null) mainScroll.smoothScrollTo(0, dp(160));
            });

            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            );
            rlp.setMargins(0, 0, 0, dp(6));
            st.episodesSlot.addView(row, rlp);
        }
    }

    // ==================== UI HELPERS ====================
    private List<CatalogRef> collectCatalogs(String filterType) {
        return collectCatalogs(filterType, true);
    }

    private List<CatalogRef> collectCatalogs(String filterType, boolean excludeSearchOnly) {
        List<CatalogRef> out = new ArrayList<>();
        for (LoadedAddon addon : addons) {
            if (!addonStore.isEnabled(addon.manifestUrl)) continue;
            JSONArray cats = addon.manifest.optJSONArray("catalogs");
            if (cats == null) continue;
            for (int i = 0; i < cats.length(); i++) {
                JSONObject c = cats.optJSONObject(i);
                if (c == null) continue;
                String t = c.optString("type", "").trim();
                String id = c.optString("id", "").trim();
                String name = c.optString("name", t);
                if (t.isEmpty() || id.isEmpty()) continue;
                if (!"all".equals(filterType) && !filterType.equals(t)) continue;
                if (excludeSearchOnly && isSearchOnlyCatalog(c)) continue;
                boolean showInHome = c.optBoolean("showInHome", true);
                out.add(new CatalogRef(addon, t, id, formatCatalogHeading(name, t), showInHome));
            }
        }
        return out;
    }

    private static String formatCatalogHeading(String rawName, String type) {
        String name = rawName != null ? rawName.trim() : "";
        String t = type != null ? type.trim().toLowerCase(java.util.Locale.US) : "";
        if (name.isEmpty()) {
            if ("movie".equals(t)) return "Movies";
            if ("series".equals(t)) return "Series";
            return t.isEmpty() ? "Catalog" : (Character.toUpperCase(t.charAt(0)) + t.substring(1));
        }
        String lower = name.toLowerCase(java.util.Locale.US);
        if ("movie".equals(t)) {
            if (!lower.contains("movie") && !lower.contains("film")) return name + " Movies";
            return name;
        }
        if ("series".equals(t)) {
            if (!lower.contains("series") && !lower.contains("show") && !lower.contains("tv")) return name + " Series";
            return name;
        }
        if (!t.isEmpty() && !lower.contains(t)) {
            return name + " " + Character.toUpperCase(t.charAt(0)) + t.substring(1);
        }
        return name;
    }

    private List<CatalogRef> collectSearchCatalogs() {
        List<CatalogRef> preferred = new ArrayList<>();
        List<CatalogRef> other = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (LoadedAddon addon : addons) {
            if (!addonStore.isEnabled(addon.manifestUrl)) continue;
            JSONArray cats = addon.manifest.optJSONArray("catalogs");
            if (cats == null) continue;
            for (int i = 0; i < cats.length(); i++) {
                JSONObject c = cats.optJSONObject(i);
                if (c == null || !catalogSupportsSearch(c)) continue;
                String t = c.optString("type", "").trim();
                String id = c.optString("id", "").trim();
                String name = c.optString("name", t);
                if (t.isEmpty() || id.isEmpty()) continue;
                String key = addon.manifestUrl + "|" + t + "|" + id;
                if (!seen.add(key)) continue;
                CatalogRef ref = new CatalogRef(addon, t, id, formatCatalogHeading(name, t), false);
                if ("movie".equals(t) || "series".equals(t)) {
                    preferred.add(ref);
                } else {
                    other.add(ref);
                }
            }
        }
        List<CatalogRef> out = new ArrayList<>(preferred);
        out.addAll(other);
        return out.size() > 8 ? out.subList(0, 8) : out;
    }

    private boolean catalogSupportsSearch(JSONObject catalog) {
        JSONArray extra = catalog.optJSONArray("extra");
        if (extra != null) {
            for (int i = 0; i < extra.length(); i++) {
                JSONObject e = extra.optJSONObject(i);
                if (e != null && "search".equals(e.optString("name", ""))) {
                    return true;
                }
            }
        }
        JSONArray extraSupported = catalog.optJSONArray("extraSupported");
        if (extraSupported != null) {
            for (int i = 0; i < extraSupported.length(); i++) {
                if ("search".equals(extraSupported.optString(i, ""))) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean isSearchOnlyCatalog(JSONObject catalog) {
        JSONArray extra = catalog.optJSONArray("extra");
        if (extra == null) return false;
        for (int i = 0; i < extra.length(); i++) {
            JSONObject e = extra.optJSONObject(i);
            if (e != null && "search".equals(e.optString("name", "")) && e.optBoolean("isRequired", false)) {
                return true;
            }
        }
        return false;
    }

    private interface OnMetaAction {
        void onAction(JSONObject item);
    }

    private void renderPosterGrid(LinearLayout parent, List<JSONObject> items, String fallbackType, OnMetaAction removeAction) {
        LinearLayout row = null;
        for (int i = 0; i < items.size(); i++) {
            if (i % 3 == 0) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rlp.setMargins(0, 0, 0, dp(10));
                parent.addView(row, rlp);
            }
            JSONObject item = items.get(i);
            FrameLayout cell = new FrameLayout(this);
            View card = posterCardFromMeta(item, fallbackType, true, 0);
            cell.addView(card, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            if (removeAction != null) {
                TextView rm = label("×", 14, true, Color.WHITE);
                rm.setGravity(Gravity.CENTER);
                rm.setBackground(roundedBg(Color.argb(200, 18, 18, 22), 12, 0, 0));
                rm.setOnClickListener(v -> removeAction.onAction(item));
                FrameLayout.LayoutParams xlp = new FrameLayout.LayoutParams(dp(24), dp(24), Gravity.TOP | Gravity.END);
                xlp.setMargins(0, dp(4), dp(4), 0);
                cell.addView(rm, xlp);
            }
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            clp.setMargins(i % 3 == 0 ? 0 : dp(4), 0, i % 3 == 2 ? 0 : dp(4), 0);
            row.addView(cell, clp);
        }
        int rem = items.size() % 3;
        if (row != null && rem != 0) {
            for (int j = rem; j < 3; j++) {
                LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0, 1, 1f);
                slp.setMargins(j % 3 == 0 ? 0 : dp(4), 0, j % 3 == 2 ? 0 : dp(4), 0);
                row.addView(new View(this), slp);
            }
        }
    }

    private View posterCardFromMeta(JSONObject m, String fallbackType, boolean fillWidth, int progressPct) {
        String id = m.optString("id", "");
        String type = m.optString("type", fallbackType);
        String name = m.optString("name", "Untitled");
        String poster = m.optString("poster", "");
        String sub = m.optString("releaseInfo", "");

        boolean compact = libraryStore.getCompactPosters();
        int cardW = fillWidth ? ViewGroup.LayoutParams.MATCH_PARENT : dp(compact ? 94 : 110);
        final int gridColW = Math.max(dp(96), (getResources().getDisplayMetrics().widthPixels - dp(40)) / 3);
        final int posterH = fillWidth ? Math.round(gridColW * 1.5f) : dp(compact ? 140 : 164);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        if (!fillWidth) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(cardW, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, dp(8), 0);
            card.setLayoutParams(lp);
        }

        // Flat container + pre-rounded Bitmap corners (exact 2:3 aspect ratio on fluid 3-col grids)
        FrameLayout frame = fillWidth ? new FrameLayout(this) {
            @Override
            protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                int w = MeasureSpec.getSize(widthMeasureSpec);
                int h = w > 0 ? Math.round(w * 1.5f) : posterH;
                super.onMeasure(
                    MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(h, MeasureSpec.EXACTLY)
                );
            }
        } : new FrameLayout(this);
        frame.setBackground(roundedBg(surfaceColor, 10, 0, 0));
        ImageView img = new ImageView(this);
        img.setScaleType(ImageView.ScaleType.CENTER_CROP);
        frame.addView(img, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            fillWidth ? ViewGroup.LayoutParams.MATCH_PARENT : posterH
        ));
        PosterLoader.load(img, poster, fillWidth ? gridColW : dp(compact ? 96 : 112), dp(10));

        if (progressPct > 0) {
            View track = new View(this);
            track.setBackgroundColor(Color.argb(170, 0, 0, 0));
            frame.addView(track, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(4), Gravity.BOTTOM));
            LinearLayout fillWrap = new LinearLayout(this);
            fillWrap.setOrientation(LinearLayout.HORIZONTAL);
            View fill = new View(this);
            fill.setBackgroundColor(accentColor);
            fillWrap.addView(fill, new LinearLayout.LayoutParams(0, dp(4), progressPct));
            fillWrap.addView(new View(this), new LinearLayout.LayoutParams(0, dp(4), Math.max(0, 100 - progressPct)));
            frame.addView(fillWrap, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(4), Gravity.BOTTOM));
        }
        card.addView(frame, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            fillWidth ? ViewGroup.LayoutParams.WRAP_CONTENT : posterH
        ));

        if (libraryStore.getShowPosterTitles()) {
            TextView t = label(name, 11, true, textPrimary);
            t.setSingleLine(true);
            t.setEllipsize(TextUtils.TruncateAt.END);
            t.setPadding(dp(1), dp(4), dp(1), 0);
            card.addView(t);
        }

        if (libraryStore.getShowPosterYear() && !sub.isEmpty()) {
            TextView s = label(sub, 10, false, textSecondary);
            s.setSingleLine(true);
            s.setEllipsize(TextUtils.TruncateAt.END);
            s.setPadding(dp(1), libraryStore.getShowPosterTitles() ? 0 : dp(4), dp(1), 0);
            card.addView(s);
        }

        if (isCollectionMeta(m, fallbackType)) {
            card.setOnClickListener(v -> {
                LibraryStore.AddonCollectionFolder f = LibraryStore.parseCollectionFolder(m, "");
                if (f != null) {
                    activeAddonCollection = f;
                    renderActiveTab();
                } else {
                    openDetailsDialog(id, type, name, poster, m);
                }
            });
        } else {
            card.setOnClickListener(v -> openDetailsDialog(id, type, name, poster, m));
        }
        return card;
    }

    private interface StringCallback {
        void onSelect(String value);
    }

    private interface BoolCallback {
        void onToggle(boolean value);
    }

    private View segmentedRow(String[][] options, String current, StringCallback onSelect) {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setBackground(roundedBg(darkMode ? surface2Color : bgColor, 10, dividerColor, 1));
        bar.setPadding(dp(3), dp(3), dp(3), dp(3));
        final TextView[] cells = new TextView[options.length];
        final String[] activeRef = {current};
        for (int i = 0; i < options.length; i++) {
            final String[] opt = options[i];
            boolean active = opt[0].equals(current);
            TextView tv = new TextView(this);
            tv.setText(opt[1]);
            tv.setTextSize(12f);
            tv.setTypeface(active ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            tv.setTextColor(active ? Color.WHITE : textPrimary);
            tv.setGravity(Gravity.CENTER);
            tv.setIncludeFontPadding(false);
            tv.setSingleLine(true);
            tv.setEllipsize(TextUtils.TruncateAt.END);
            tv.setPadding(dp(4), dp(9), dp(4), dp(9));
            tv.setClickable(true);
            if (active) tv.setBackground(roundedBg(accentColor, 8, 0, 0));
            else HostUiBridge.applyBoundedRipple(tv);
            cells[i] = tv;
            tv.setOnClickListener(v -> {
                if (opt[0].equals(activeRef[0])) return;
                activeRef[0] = opt[0];
                for (int j = 0; j < cells.length; j++) {
                    boolean nowActive = options[j][0].equals(activeRef[0]);
                    cells[j].setTypeface(nowActive ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                    cells[j].setTextColor(nowActive ? Color.WHITE : textPrimary);
                    if (nowActive) cells[j].setBackground(roundedBg(accentColor, 8, 0, 0));
                    else HostUiBridge.applyBoundedRipple(cells[j]);
                }
                onSelect.onSelect(opt[0]);
            });
            bar.addView(tv, new LinearLayout.LayoutParams(0, dp(38), 1f));
        }
        return bar;
    }

    private Spinner styledSpinner(String[] items, int selectedIdx) {
        Spinner sp = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, items) {
            @Override
            public View getView(int pos, View convertView, ViewGroup parent) {
                TextView tv = (TextView) super.getView(pos, convertView, parent);
                tv.setTextColor(textPrimary);
                tv.setTextSize(12f);
                tv.setSingleLine(true);
                tv.setEllipsize(TextUtils.TruncateAt.END);
                tv.setPadding(dp(10), 0, dp(6), 0);
                return tv;
            }
            @Override
            public View getDropDownView(int pos, View convertView, ViewGroup parent) {
                TextView tv = (TextView) super.getDropDownView(pos, convertView, parent);
                tv.setTextColor(textPrimary);
                tv.setBackgroundColor(surfaceColor);
                tv.setPadding(dp(12), dp(10), dp(12), dp(10));
                return tv;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sp.setAdapter(adapter);
        sp.setSelection(Math.max(0, Math.min(items.length - 1, selectedIdx)));
        sp.setBackground(roundedBg(surfaceColor, 10, dividerColor, 1));
        return sp;
    }

    private LinearLayout settingsCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(roundedBg(surfaceColor, 12, dividerColor, 1));
        card.setPadding(dp(12), dp(12), dp(12), dp(12));
        return card;
    }

    private FrameLayout buildSwitch(boolean checked) {
        FrameLayout track = new FrameLayout(this);
        View thumb = new View(this);
        FrameLayout.LayoutParams tLp = new FrameLayout.LayoutParams(dp(18), dp(18), Gravity.CENTER_VERTICAL | Gravity.START);
        tLp.setMargins(dp(3), 0, dp(3), 0);
        track.addView(thumb, tLp);
        setSwitchChecked(track, checked);
        return track;
    }

    private void setSwitchChecked(FrameLayout track, boolean checked) {
        if (track == null || track.getChildCount() == 0) return;
        track.setTag(checked);
        track.setBackground(roundedBg(
            checked ? accentColor : (darkMode ? surface2Color : bgColor),
            13,
            checked ? 0 : dividerColor,
            checked ? 0 : 1
        ));
        View thumb = track.getChildAt(0);
        thumb.setBackground(roundedBg(checked ? Color.WHITE : textSecondary, 9, 0, 0));
        if (thumb.getLayoutParams() instanceof FrameLayout.LayoutParams tLp) {
            tLp.gravity = Gravity.CENTER_VERTICAL | (checked ? Gravity.END : Gravity.START);
            thumb.setLayoutParams(tLp);
        }
    }

    private View toggleRow(String title, String sub, boolean checked, BoolCallback onToggle) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(50));
        row.setPadding(dp(4), dp(10), dp(4), dp(10));
        HostUiBridge.applyBoundedRipple(row);

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setPadding(0, 0, dp(12), 0);
        texts.addView(label(title, 13, false, textPrimary));
        texts.addView(label(sub, 11, false, textSecondary));
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        FrameLayout sw = buildSwitch(checked);
        row.addView(sw, new LinearLayout.LayoutParams(dp(44), dp(26)));
        row.setTag(sw);

        row.setOnClickListener(v -> {
            boolean cur = Boolean.TRUE.equals(sw.getTag());
            boolean next = !cur;
            setSwitchChecked(sw, next);
            onToggle.onToggle(next);
        });
        return row;
    }

    private View actionRow(String title, String sub, Runnable action) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setMinimumHeight(dp(48));
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(4), dp(9), dp(4), dp(9));
        HostUiBridge.applyBoundedRipple(row);
        row.addView(label(title, 13, false, textPrimary));
        row.addView(label(sub, 11, false, textSecondary));
        row.setOnClickListener(v -> action.run());
        return row;
    }

    private View listRow(String title, String sub, View.OnClickListener click) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(dp(4), dp(10), dp(4), dp(10));
        HostUiBridge.applyBoundedRipple(row);
        row.addView(label(title, 13, true, textPrimary));
        if (sub != null && !sub.isEmpty()) row.addView(label(sub, 11, false, textSecondary));
        row.setOnClickListener(click);
        row.addView(divider());
        return row;
    }

    private LibraryStore.SavedItem makeSavedItem(String id, String type, String name, String poster, String year, String rating) {
        LibraryStore.SavedItem si = new LibraryStore.SavedItem();
        si.id = id; si.type = type; si.name = name; si.poster = poster; si.year = year; si.rating = rating;
        return si;
    }

    private TextView sectionHeader(String text) {
        TextView tv = label(text, 14, true, textPrimary);
        tv.setPadding(0, dp(14), 0, dp(7));
        return tv;
    }

    private TextView label(String text, int sp, boolean bold, int color) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(sp);
        tv.setTextColor(color);
        if (bold) tv.setTypeface(Typeface.DEFAULT_BOLD);
        return tv;
    }

    private Button primaryRoundedButton(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(12f);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setTextColor(Color.WHITE);
        b.setIncludeFontPadding(false);
        b.setGravity(Gravity.CENTER);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setSingleLine(true);
        b.setEllipsize(TextUtils.TruncateAt.END);
        b.setPadding(dp(14), dp(8), dp(14), dp(8));
        b.setBackground(roundedBg(accentColor, 10, 0, 0));
        return b;
    }

    private Button outlineButton(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(12f);
        b.setTextColor(textPrimary);
        b.setIncludeFontPadding(false);
        b.setGravity(Gravity.CENTER);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setSingleLine(true);
        b.setEllipsize(TextUtils.TruncateAt.END);
        b.setPadding(dp(12), dp(8), dp(12), dp(8));
        b.setBackground(roundedBg(surfaceColor, 10, dividerColor, 1));
        return b;
    }

    private Button flatButton(String text, int color) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextColor(color);
        b.setIncludeFontPadding(false);
        b.setGravity(Gravity.CENTER);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setPadding(dp(8), dp(4), dp(8), dp(4));
        b.setBackgroundColor(Color.TRANSPARENT);
        HostUiBridge.applyHostRipple(b);
        return b;
    }

    private GradientDrawable roundedBg(int fill, int radiusDp, int strokeColor, int strokeDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(dp(radiusDp));
        if (strokeDp > 0 && strokeColor != 0) d.setStroke(dp(strokeDp), strokeColor);
        return d;
    }

    private LinearLayout.LayoutParams marginRight(int heightDp, int rightDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            heightDp > 0 ? dp(heightDp) : dp(34)
        );
        lp.setMargins(0, 0, dp(rightDp), 0);
        return lp;
    }

    private View spacer(int dpVal) {
        View v = new View(this);
        v.setLayoutParams(new LinearLayout.LayoutParams(1, dp(dpVal)));
        return v;
    }

    private View divider() {
        View v = new View(this);
        v.setBackgroundColor(dividerColor);
        v.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1));
        return v;
    }

    private int qualityRank(String q) {
        if ("4K".equals(q)) return 4;
        if ("1080p".equals(q)) return 3;
        if ("720p".equals(q)) return 2;
        if ("480p".equals(q)) return 1;
        return 0;
    }

    private double parseRating(String s) {
        try { return Double.parseDouble(s.replaceAll("[^0-9.]", "")); } catch (Throwable t) { return 0.0; }
    }

    private int parseYear(String s) {
        try {
            String digits = s.replaceAll("[^0-9]", "");
            return digits.length() >= 4 ? Integer.parseInt(digits.substring(0, 4)) : 0;
        } catch (Throwable t) { return 0; }
    }

    private String formatMs(long ms) {
        long sec = Math.max(0L, ms / 1000L);
        long h = sec / 3600L;
        long m = (sec % 3600L) / 60L;
        long s = sec % 60L;
        if (h > 0) return String.format(java.util.Locale.US, "%d:%02d:%02d", h, m, s);
        return String.format(java.util.Locale.US, "%d:%02d", m, s);
    }

    private void safeExec(Runnable task) {
        if (task == null || isFinishing() || isDestroyed() || executor.isShutdown()) return;
        try {
            executor.execute(task);
        } catch (Throwable ignored) {}
    }

    private void safeCatalogExec(Runnable task) {
        if (task == null || isFinishing() || isDestroyed() || catalogExecutor.isShutdown()) return;
        try {
            catalogExecutor.execute(task);
        } catch (Throwable ignored) {}
    }

    private void safeTapExec(Runnable task) {
        if (task == null || isFinishing() || isDestroyed() || tapExecutor.isShutdown()) return;
        try {
            tapExecutor.execute(task);
        } catch (Throwable ignored) {}
    }

    private void safeStreamExec(Runnable task) {
        if (task == null || isFinishing() || isDestroyed() || streamExecutor.isShutdown()) return;
        try {
            streamExecutor.execute(task);
        } catch (Throwable ignored) {}
    }

    private int dp(int value) {
        return Math.round(value * density);
    }
}
