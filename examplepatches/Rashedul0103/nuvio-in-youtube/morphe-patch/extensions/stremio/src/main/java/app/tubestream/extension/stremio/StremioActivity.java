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
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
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
import android.view.WindowInsets;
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
import java.net.HttpURLConnection;
import java.net.URL;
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
    private final ExecutorService tapExecutor = Executors.newFixedThreadPool(3);
    private final ExecutorService tapFanoutPool = Executors.newCachedThreadPool();
    private final ExecutorService streamExecutor = Executors.newFixedThreadPool(4);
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
    private int accentContainerColor;
    private int onAccentContainerColor;
    private boolean darkMode;
    private boolean materialMode;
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
    private RowPage activeRowPage;
    private LinearLayout rowPageGrid;
    private TextView rowPageStatus;
    private int rowPageShown;
    private DetailsPageState activeDetails = null;
    private int detailsGeneration = 0;
    private volatile int instantPlayGeneration = 0;
    private final List<Future<?>> activeDetailsFutures = new ArrayList<>();
    private final List<Future<?>> activeInstantPlayFutures = new ArrayList<>();
    private FrameLayout instantPlayOverlay;
    private TextView instantPlayStatusTv;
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
    private boolean[] episodeUnaired;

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
    // Home draws its hero behind the status bar; these float above the scroll view
    private boolean homeFullBleed;
    private View statusFade;
    private FrameLayout homeBack;
    private int heroCardHeight;
    private LinearLayout homeBannerSlot;

    private static final long HERO_INTERVAL_MS = 3000L;
    // +1 / -1 while the next hero card should slide in from that side
    private int heroSlideDir;
    private boolean heroTouched;

    // Keeps ticking from onResume to onPause, so a re-render can never leave the hero frozen
    private final Runnable heroAutoAdvance = new Runnable() {
        @Override
        public void run() {
            if (!heroTouched && "home".equals(activeTab) && activeDetails == null && activeAddonCollection == null
                    && heroSlot != null && heroSlot.isAttachedToWindow()
                    && heroItems.size() > 1 && libraryStore.getAutoRotateHero()
                    && (mainScroll == null || mainScroll.getScrollY() < heroCardHeight)) {
                showHero(heroIndex + 1, 1);
            }
            restartHeroTimer();
        }
    };

    private void restartHeroTimer() {
        main.removeCallbacks(heroAutoAdvance);
        main.postDelayed(heroAutoAdvance, HERO_INTERVAL_MS);
    }

    private void showHero(int index, int direction) {
        if (heroItems.isEmpty()) return;
        heroIndex = Math.floorMod(index, heroItems.size());
        heroSlideDir = direction;
        renderHeroCard();
    }

    /** Horizontal drags change the hero; taps still open it and vertical drags still scroll. */
    private void attachHeroSwipe(View card) {
        final float[] down = new float[2];
        final boolean[] swiping = {false};
        final int slop = android.view.ViewConfiguration.get(this).getScaledTouchSlop();
        card.setOnTouchListener((v, ev) -> {
            float dx = ev.getRawX() - down[0];
            switch (ev.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    down[0] = ev.getRawX();
                    down[1] = ev.getRawY();
                    swiping[0] = false;
                    heroTouched = true;
                    return false;
                case MotionEvent.ACTION_MOVE:
                    if (!swiping[0] && heroItems.size() > 1 && Math.abs(dx) > slop
                            && Math.abs(dx) > Math.abs(ev.getRawY() - down[1])) {
                        swiping[0] = true;
                        v.getParent().requestDisallowInterceptTouchEvent(true);
                        v.setPressed(false);
                        v.cancelLongPress();
                    }
                    if (swiping[0]) v.setTranslationX(dx * 0.35f);
                    return swiping[0];
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    heroTouched = false;
                    restartHeroTimer();
                    if (!swiping[0]) return false;
                    if (ev.getActionMasked() == MotionEvent.ACTION_UP && Math.abs(dx) > dp(48)) {
                        int dir = dx < 0 ? 1 : -1;
                        showHero(heroIndex + dir, dir);
                    } else {
                        v.animate().translationX(0f).setDuration(150).start();
                    }
                    return true;
                default:
                    return false;
            }
        });
    }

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

    private static final String CONTINUE_ROW = "cw";
    // Home's Continue watching section, redrawn on its own after playback
    private LinearLayout continueSlot;

    /** A row opened on its own page. Holds what has loaded so returning from details keeps it. */
    private static final class RowPage {
        final CatalogRef ref;
        final List<JSONObject> items = new ArrayList<>();
        final Set<String> seen = new HashSet<>();
        int received;
        boolean loading;
        boolean done;

        RowPage(CatalogRef ref) {
            this.ref = ref;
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
            libraryStore = LibraryStore.getInstance(this);
            client = new StremioClient(this);
            density = getResources().getDisplayMetrics().density;
            String themeMode = libraryStore.getThemeMode();
            materialMode = "material".equals(themeMode);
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

            if (materialMode) {
                if (darkMode) {
                    bgColor = Color.parseColor("#0D1016");
                    surfaceColor = Color.parseColor("#171B24");
                    surface2Color = Color.parseColor("#222836");
                    dividerColor = Color.argb(23, 226, 232, 240);
                    textPrimary = Color.parseColor("#EEF2F8");
                    textSecondary = Color.parseColor("#98A3B5");
                    accentColor = Color.parseColor("#0A84FF");
                    accentContainerColor = Color.argb(56, 10, 132, 255);
                    onAccentContainerColor = Color.parseColor("#A6D4FF");
                } else {
                    bgColor = Color.parseColor("#F5F7FB");
                    surfaceColor = Color.parseColor("#ECEFF6");
                    surface2Color = Color.parseColor("#E2E7F0");
                    dividerColor = Color.argb(20, 15, 23, 42);
                    textPrimary = Color.parseColor("#111318");
                    textSecondary = Color.parseColor("#5A6270");
                    accentColor = Color.parseColor("#007AFF");
                    accentContainerColor = Color.argb(36, 0, 122, 255);
                    onAccentContainerColor = Color.parseColor("#0055B3");
                }
            } else if ("amoled".equals(themeMode)) {
                bgColor = Color.parseColor("#000000");
                surfaceColor = Color.parseColor("#111113");
                surface2Color = Color.parseColor("#1D1D21");
                dividerColor = Color.argb(23, 255, 255, 255);
                textPrimary = Color.parseColor("#F5F5F7");
                textSecondary = Color.parseColor("#9797A0");
                accentColor = Color.parseColor("#FF0033");
                accentContainerColor = Color.argb(38, 255, 0, 51);
                onAccentContainerColor = accentColor;
            } else {
                bgColor = HostUiBridge.resolveBgColor(this, darkMode);
                surfaceColor = HostUiBridge.resolveSurfaceColor(this, darkMode);
                surface2Color = darkMode ? Color.parseColor("#232327") : Color.parseColor("#E9E9EE");
                textPrimary = HostUiBridge.resolveTextPrimary(this, darkMode);
                textSecondary = HostUiBridge.resolveTextSecondary(this, darkMode);
                dividerColor = HostUiBridge.resolveDividerColor(this, darkMode);
                accentColor = HostUiBridge.resolveAccentRed(this);
                accentContainerColor = darkMode ? Color.argb(38, 255, 0, 51) : Color.argb(24, 255, 0, 51);
                onAccentContainerColor = accentColor;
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

            headerTitle = label("TubeStream", 16, true, textPrimary);
            headerTitle.setLetterSpacing(-0.02f);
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
                maybeLoadMoreRowPage();
                updateHomeChrome();
            });
            scroll.setFillViewport(true);
            bodyContainer = new LinearLayout(this);
            bodyContainer.setOrientation(LinearLayout.VERTICAL);
            bodyContainer.setPadding(dp(12), dp(10), dp(12), dp(22));
            bodyContainer.setClipToPadding(false);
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

            statusFade = new View(this);
            statusFade.setBackgroundColor(bgColor);
            statusFade.setVisibility(View.GONE);
            pullWrapper.addView(statusFade, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, Gravity.TOP
            ));
            homeBack = new FrameLayout(this);
            GradientDrawable backCircle = new GradientDrawable();
            backCircle.setShape(GradientDrawable.OVAL);
            backCircle.setColor(Color.argb(110, 0, 0, 0));
            homeBack.setBackground(backCircle);
            homeBack.addView(HostUiBridge.createOverlayButton(
                this, HostUiBridge.ICON_BACK, "←", "Back", false, Color.WHITE, v -> onBackPressed()
            ), new FrameLayout.LayoutParams(dp(40), dp(40), Gravity.CENTER));
            homeBack.setVisibility(View.GONE);
            pullWrapper.addView(homeBack, new FrameLayout.LayoutParams(dp(40), dp(40), Gravity.TOP | Gravity.START));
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
            String tm = libraryStore.getThemeMode();
            if ("auto".equals(tm) || "material".equals(tm)) {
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
            } else if ("home".equals(activeTab) && continueSlot != null && continueSlot.isAttachedToWindow()) {
                continueSlot.removeAllViews();
                renderContinueWatching(continueSlot, libraryStore.getContinueWatching());
            }
            heroTouched = false;
            restartHeroTimer();
            PosterLoader.scheduleVisibilityCheck();
        } catch (Throwable t) {
            showStartupError(t);
        }
    }

    @Override
    public void onBackPressed() {
        if (instantPlayOverlay != null) {
            cancelInstantPlay();
            return;
        }
        if (activeDetails != null) {
            closeDetailsPage();
            return;
        }
        if (activeAddonCollection != null) {
            activeAddonCollection = null;
            renderActiveTab();
            return;
        }
        if (activeRowPage != null) {
            activeRowPage = null;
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
        PosterLoader.stopAllAnimated();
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
        cancelInstantPlay();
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
                String json = libraryStore.exportBackupJson(addonStore.getManifestUrls(), addonStore.getDisabledUrls());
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
        if (addons.isEmpty()) {
            bodyContainer.removeAllViews();
            bodyContainer.addView(label("Loading addons...", 13, false, textSecondary));
        }
        List<String> urls = addonStore.getManifestUrls();
        if (addonStore.consumeDecryptError() && !isFinishing() && !isDestroyed()) {
            new AlertDialog.Builder(this)
                .setTitle("Encrypted addon list unreadable")
                .setMessage("Android's encryption key for your saved addons is no longer available (for example, after restoring a backup or changing your device lock). Reset to restore Cinemeta or import a backup JSON in Settings.")
                .setPositiveButton("Reset addons", (d, w) -> {
                    addonStore.resetEncryptedStore();
                    reloadAddonsAndRender();
                })
                .setNegativeButton("Later", null)
                .show();
        }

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
        if (!redraw && (!"home".equals(activeTab) || activeDetails != null || activeAddonCollection != null
            || activeRowPage != null)) return;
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
        activeRowPage = null;
        settingsPage = null;
        if (!"library".equals(tab)) {
            main.removeCallbacks(downloadsPollRunnable);
        }
        PosterLoader.stopAllAnimated();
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
            int iconColor = active ? (materialMode ? onAccentContainerColor : accentColor) : textSecondary;
            int labelColor = active ? (materialMode ? textPrimary : accentColor) : textSecondary;
            float strokeW = active ? 2.4f : 1.75f;

            FrameLayout wrapper = new FrameLayout(this);
            HostUiBridge.applyHostRipple(wrapper);

            if (!materialMode) {
                // Crisp active top indicator hairline bar matching the Cinema Contrast web preview
                View indicator = new View(this);
                indicator.setBackground(roundedBg(active ? accentColor : Color.TRANSPARENT, 2, 0, 0));
                FrameLayout.LayoutParams indLp = new FrameLayout.LayoutParams(
                    dp(20), dp(2), Gravity.TOP | Gravity.CENTER_HORIZONTAL
                );
                wrapper.addView(indicator, indLp);
            }

            LinearLayout cell = new LinearLayout(this);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setGravity(Gravity.CENTER);
            cell.setPadding(dp(4), dp(materialMode ? 5 : 6), dp(4), dp(materialMode ? 5 : 6));

            Drawable iconDrawable;
            if ("search".equals(tab[0])) {
                iconDrawable = makeNavSearchDrawable(iconColor, strokeW);
            } else if ("library".equals(tab[0])) {
                iconDrawable = makeNavBookmarkDrawable(iconColor, strokeW);
            } else if ("settings".equals(tab[0])) {
                iconDrawable = makeNavSettingsDrawable(iconColor, strokeW);
            } else {
                iconDrawable = makeNavHomeDrawable(iconColor, strokeW);
            }

            ImageView iconIv = new ImageView(this);
            iconIv.setImageDrawable(iconDrawable);
            iconIv.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            if (materialMode) {
                FrameLayout pill = new FrameLayout(this);
                pill.setBackground(roundedBg(active ? accentContainerColor : Color.TRANSPARENT, 14, 0, 0));
                FrameLayout.LayoutParams ivLp = new FrameLayout.LayoutParams(dp(19), dp(19), Gravity.CENTER);
                pill.addView(iconIv, ivLp);
                LinearLayout.LayoutParams pillLp = new LinearLayout.LayoutParams(dp(56), dp(28));
                pillLp.gravity = Gravity.CENTER_HORIZONTAL;
                cell.addView(pill, pillLp);
            } else {
                LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(19), dp(19));
                iconLp.gravity = Gravity.CENTER_HORIZONTAL;
                cell.addView(iconIv, iconLp);
            }

            TextView text = label(tab[1], 10, active, labelColor);
            text.setTypeface(Typeface.create(active ? "sans-serif-medium" : "sans-serif", active ? Typeface.BOLD : Typeface.NORMAL));
            text.setIncludeFontPadding(false);
            text.setGravity(Gravity.CENTER_HORIZONTAL);
            text.setSingleLine(true);
            LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            );
            textLp.gravity = Gravity.CENTER_HORIZONTAL;
            textLp.topMargin = dp(materialMode ? 2 : 3);
            cell.addView(text, textLp);

            wrapper.addView(cell, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
            ));

            final String target = tab[0];
            wrapper.setOnClickListener(v -> {
                if (target.equals(activeTab) && activeDetails == null && activeAddonCollection == null && activeRowPage == null
                        && settingsPage == null) {
                    mainScroll.smoothScrollTo(0, 0);
                } else {
                    switchTab(target);
                }
            });
            bottomNav.addView(wrapper, new LinearLayout.LayoutParams(0, dp(52), 1f));
        }
    }

    private boolean isPullToRefreshEnabled() {
        return activeDetails != null || (activeAddonCollection == null && activeRowPage == null
            && "home".equals(activeTab) && !addons.isEmpty());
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
            StremioClient.clearStreamCache();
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
        String rp = activeRowPage != null ? activeRowPage.ref.addon.manifestUrl + activeRowPage.ref.type + activeRowPage.ref.id : "";
        return activeTab + "|" + settingsPage + "|" + ac + "|" + rp;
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
        heroTouched = false;
        PosterLoader.clearPending();
        String key = screenKey();
        if (renderedKey != null && mainScroll != null) scrollMemory.put(renderedKey, mainScroll.getScrollY());
        renderedKey = key;
        Integer saved = scrollMemory.get(key);
        userTouchedScroll = false;
        bodyContainer.removeAllViews();

        boolean isDetails = activeDetails != null;
        // Details and collection pages run edge to edge with their own back button
        boolean immersive = isDetails || activeAddonCollection != null || activeRowPage != null;
        setHomeFullBleed(false);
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
        if (activeRowPage != null) {
            renderRowPage(activeRowPage);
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

        // Hero slot (populated when first catalog loads)
        heroSlot = new FrameLayout(this);
        LinearLayout.LayoutParams heroLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        heroLp.setMargins(-dp(12), 0, -dp(12), dp(10));
        bodyContainer.addView(heroSlot, heroLp);

        // Offline / stale cache banner slot (below the hero, clear of the status bar)
        homeStaleBannerShown = false;
        homeBannerSlot = new LinearLayout(this);
        homeBannerSlot.setOrientation(LinearLayout.VERTICAL);
        bodyContainer.addView(homeBannerSlot);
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
            setHomeFullBleed(false);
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
        if (CONTINUE_ROW.equals(row.key)) {
            continueSlot = sectionSlot;
            renderContinueWatching(sectionSlot, libraryStore.getContinueWatching());
        } else if (row.group != null) {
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

        // Listed first and treated like a collection, so it starts at the top
        collectionKeys.add(CONTINUE_ROW);
        byKey.put(CONTINUE_ROW, new HomeRow(CONTINUE_ROW, "", "Continue watching", "Unfinished and next episodes", null, null));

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
        if (homeAppendingBatch || !"home".equals(activeTab) || activeAddonCollection != null || activeRowPage != null) return;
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
        // Auto-promote catalogs whose returned metas are Nuvio/Xperience collection folders
        List<LibraryStore.AddonCollectionFolder> detectedFolders = new ArrayList<>();
        for (JSONObject item : items) {
            if (isCollectionMeta(item, ref.type)) {
                LibraryStore.AddonCollectionFolder f = LibraryStore.parseCollectionFolder(item, ref.addon.manifestUrl);
                if (f != null) detectedFolders.add(f);
            }
        }
        if (!detectedFolders.isEmpty() && detectedFolders.size() * 2 >= items.size()) {
            sectionSlot.addView(sectionHeader(ref.label));
            renderAddonCollectionFolderRow(sectionSlot, detectedFolders);
        } else {
            sectionSlot.addView(openableRowHeader(ref));
            renderShelfItems(sectionSlot, items, ref.type);
        }
    }

    private View openableRowHeader(CatalogRef ref) {
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(0, dp(10), 0, dp(5));
        TextView title = sectionHeader(ref.label);
        title.setPadding(dp(2), 0, dp(8), 0);
        header.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView arrow = label("\u203A", 20, false, textSecondary);
        arrow.setGravity(Gravity.CENTER);
        arrow.setIncludeFontPadding(false);
        arrow.setPadding(dp(2), 0, 0, dp(3));
        arrow.setBackground(roundedBg(surfaceColor, 16, 0, 0));
        header.addView(arrow, new LinearLayout.LayoutParams(dp(32), dp(32)));
        header.setContentDescription("See all of " + ref.label);
        header.setOnClickListener(v -> {
            activeRowPage = new RowPage(ref);
            scrollMemory.remove("home|" + settingsPage + "||" + ref.addon.manifestUrl + ref.type + ref.id);
            renderActiveTab();
        });
        return header;
    }

    private void renderRowPage(RowPage page) {
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(14), dp(12), dp(14), 0);

        View back = HostUiBridge.createOverlayButton(
            this, HostUiBridge.ICON_BACK, "\u2190", "Back", false, textPrimary, v -> onBackPressed()
        );
        back.setBackground(roundedBg(surfaceColor, 20, 0, 0));
        content.addView(back, new LinearLayout.LayoutParams(dp(40), dp(40)));
        TextView title = label(page.ref.label, 26, true, textPrimary);
        title.setPadding(0, dp(14), 0, dp(2));
        content.addView(title);
        TextView from = label(page.ref.addon.name, 12, false, textSecondary);
        from.setPadding(0, 0, 0, dp(16));
        content.addView(from);

        rowPageGrid = new LinearLayout(this);
        rowPageGrid.setOrientation(LinearLayout.VERTICAL);
        content.addView(rowPageGrid);
        rowPageStatus = label("Loading...", 12, false, textSecondary);
        rowPageStatus.setGravity(Gravity.CENTER);
        rowPageStatus.setPadding(0, dp(10), 0, dp(10));
        content.addView(rowPageStatus);
        bodyContainer.addView(content);

        rowPageShown = 0;
        appendRowPageCards(page);
        if (page.items.isEmpty() && !page.done) loadRowPage(page);
    }

    /** Adds only full rows of three until the catalog ends, so later pages line up. */
    private void appendRowPageCards(RowPage page) {
        int end = page.done ? page.items.size() : page.items.size() - page.items.size() % 3;
        if (end > rowPageShown) {
            renderPosterGrid(rowPageGrid, page.items.subList(rowPageShown, end), page.ref.type, null);
            rowPageShown = end;
            PosterLoader.scheduleVisibilityCheck();
        }
        if (page.done) {
            rowPageStatus.setText("Nothing to show.");
            rowPageStatus.setVisibility(page.items.isEmpty() ? View.VISIBLE : View.GONE);
        }
    }

    private void maybeLoadMoreRowPage() {
        RowPage page = activeRowPage;
        if (page == null || activeDetails != null || page.loading || page.done || mainScroll == null) return;
        View child = mainScroll.getChildAt(0);
        if (child == null) return;
        if (child.getHeight() - (mainScroll.getScrollY() + mainScroll.getHeight()) < dp(600)) loadRowPage(page);
    }

    private void loadRowPage(RowPage page) {
        if (page.loading || page.done) return;
        page.loading = true;
        final int skip = page.received;
        safeCatalogExec(() -> {
            StremioClient.Result<JSONObject> res = skip == 0
                ? client.fetchCatalog(page.ref.addon.manifestUrl, page.ref.type, page.ref.id, null, null)
                : client.fetchCatalogPage(page.ref.addon.manifestUrl, page.ref.type, page.ref.id, skip);
            JSONArray metas = res.data != null ? res.data.optJSONArray("metas") : null;
            main.post(() -> {
                page.loading = false;
                if (isFinishing() || isDestroyed()) return;
                int added = 0;
                if (metas != null) {
                    page.received += metas.length();
                    for (JSONObject m : visibleMetas(metas)) {
                        String id = m.optString("id", "");
                        if (!id.isEmpty() && !page.seen.add(id)) continue;
                        page.items.add(m);
                        added++;
                    }
                }
                // Addons without paging repeat themselves or fail here, which ends the list
                page.done = added == 0 || page.items.size() >= 600;
                if (activeRowPage != page || activeDetails != null || !rowPageGrid.isAttachedToWindow()) return;
                appendRowPageCards(page);
                if (!page.done) rowPageGrid.post(this::maybeLoadMoreRowPage);
            });
        });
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

    private int statusBarHeight() {
        WindowInsets wi = getWindow().getDecorView().getRootWindowInsets();
        if (wi != null && wi.getSystemWindowInsetTop() > 0) return wi.getSystemWindowInsetTop();
        int res = getResources().getIdentifier("status_bar_height", "dimen", "android");
        return res != 0 ? getResources().getDimensionPixelSize(res) : dp(24);
    }

    /** Home with a hero hides the title bar and lets the artwork run behind a clear status bar. */
    private void setHomeFullBleed(boolean on) {
        if (statusFade == null || homeBack == null) return;
        boolean was = homeFullBleed;
        homeFullBleed = on;
        View decor = getWindow().getDecorView();
        int layoutFlags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
        statusFade.setVisibility(on ? View.VISIBLE : View.GONE);
        if (on) {
            topBar.setVisibility(View.GONE);
            topDivider.setVisibility(View.GONE);
            bodyContainer.setPadding(dp(12), 0, dp(12), dp(22));
            getWindow().setStatusBarColor(Color.TRANSPARENT);
            decor.setSystemUiVisibility(decor.getSystemUiVisibility() | layoutFlags);
        } else {
            homeBack.setVisibility(View.GONE);
            if (was) {
                decor.setSystemUiVisibility(decor.getSystemUiVisibility() & ~layoutFlags);
                HostUiBridge.syncSystemBars(this, bgColor, darkMode);
            }
        }
        int top = on ? statusBarHeight() : 0;
        FrameLayout.LayoutParams flp = (FrameLayout.LayoutParams) statusFade.getLayoutParams();
        flp.height = top;
        statusFade.setLayoutParams(flp);
        FrameLayout.LayoutParams blp = (FrameLayout.LayoutParams) homeBack.getLayoutParams();
        blp.setMargins(dp(10), top + dp(6), 0, 0);
        homeBack.setLayoutParams(blp);
        if (ptrIndicator != null) {
            FrameLayout.LayoutParams plp = (FrameLayout.LayoutParams) ptrIndicator.getLayoutParams();
            plp.topMargin = top;
            ptrIndicator.setLayoutParams(plp);
        }
        updateHomeChrome();
    }

    /** Fades the status bar back to solid, and the floating back button out, as the hero scrolls away. */
    private void updateHomeChrome() {
        if (!homeFullBleed || mainScroll == null || heroCardHeight <= 0) return;
        float p = Math.max(0f, Math.min(1f, mainScroll.getScrollY() / (heroCardHeight * 0.4f)));
        statusFade.setAlpha(p);
        homeBack.setAlpha(1f - p);
        homeBack.setVisibility(p < 1f ? View.VISIBLE : View.GONE);
        // Light icons over artwork; the theme's own icon color once the bar is solid
        View decor = getWindow().getDecorView();
        int flags = decor.getSystemUiVisibility();
        boolean darkIcons = p > 0.5f && !HostUiBridge.isColorDark(bgColor);
        int next = darkIcons ? flags | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
            : flags & ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        if (next != flags) decor.setSystemUiVisibility(next);
    }

    private void renderHeroCard() {
        if (heroSlot == null || heroItems.isEmpty()) return;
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
        card.setBackgroundColor(surfaceColor);
        int cardH = statusBarHeight() + dp(276);
        heroCardHeight = cardH;

        ImageView backdrop = new ImageView(this);
        backdrop.setScaleType(ImageView.ScaleType.CENTER_CROP);
        card.addView(backdrop, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, cardH));
        // Center-cropped 16:9 art is wider than the screen at this height, so size the decode by it
        int heroW = Math.max(getResources().getDisplayMetrics().widthPixels, cardH * 16 / 9);
        PosterLoader.load(backdrop, !bgUrl.isEmpty() ? bgUrl : poster, Math.min(heroW, 1280));

        // Measured multi-stop linear scrim for effortless legibility over bright posters (zero blur cost)
        View scrim = new View(this);
        scrim.setBackground(new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{
                Color.argb(150, 0, 0, 0),
                Color.argb(20, 0, 0, 0),
                Color.argb(118, 0, 0, 0),
                Color.argb(222, 10, 10, 12),
                Color.argb(246, 10, 10, 12)
            }
        ));
        card.addView(scrim, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, cardH));

        // In dark themes the artwork melts into the page instead of ending on a hard edge
        boolean melt = HostUiBridge.isColorDark(bgColor);
        if (melt) {
            View fade = new View(this);
            fade.setBackground(new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{bgColor & 0x00FFFFFF, bgColor}
            ));
            card.addView(fade, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(72), Gravity.BOTTOM
            ));
        }

        LinearLayout overlay = new LinearLayout(this);
        overlay.setOrientation(LinearLayout.VERTICAL);
        overlay.setGravity(Gravity.BOTTOM);
        overlay.setPadding(dp(16), dp(12), dp(16), dp(melt ? 18 : 14));

        TextView tView = label(title, 20, true, Color.WHITE);
        tView.setLetterSpacing(-0.025f);
        tView.setMaxLines(2);
        tView.setEllipsize(TextUtils.TruncateAt.END);
        overlay.addView(tView);

        StringBuilder metaLine = new StringBuilder();
        metaLine.append("series".equals(type) ? "Series" : "Movie");
        if (!year.isEmpty()) metaLine.append(" · ").append(year);
        if (!rating.isEmpty()) metaLine.append(" · IMDb ").append(rating);
        TextView mView = label(metaLine.toString(), 11, false, Color.argb(214, 240, 240, 244));
        mView.setFontFeatureSettings("tnum");
        mView.setPadding(0, dp(3), 0, dp(11));
        overlay.addView(mView);

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);

        Button watchBtn = primaryRoundedButton("▶  Watch");
        watchBtn.setBackground(roundedBg(accentColor, materialMode ? 999 : 8, 0, 0));
        watchBtn.setOnClickListener(v -> openCardTarget(id, type, title, poster, item, false, null, null));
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
        saveBtn.setBackground(roundedBg(Color.argb(156, 20, 20, 24), materialMode ? 999 : 8, Color.argb(46, 255, 255, 255), 1));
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
                dot.setBackground(roundedBg(active ? Color.WHITE : Color.argb(95, 255, 255, 255), 3, 0, 0));
                LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(active ? dp(16) : dp(5), dp(4));
                dlp.setMargins(0, 0, dp(5), 0);
                final int idx = i;
                dot.setOnClickListener(v -> {
                    showHero(idx, idx > heroIndex ? 1 : -1);
                    restartHeroTimer();
                });
                dots.addView(dot, dlp);
            }
            overlay.addView(dots);
        }

        card.addView(overlay, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, cardH));
        card.setOnClickListener(v -> openCardTarget(id, type, title, poster, item, false, null, null));
        card.setOnLongClickListener(v -> {
            openDetailsDialog(id, type, title, poster, item);
            return true;
        });
        attachHeroSwipe(card);
        heroSlot.addView(card);
        // Every new card gets a full interval, and the timer never depends on onResume alone
        restartHeroTimer();
        if (heroSlot.getParent() == bodyContainer) setHomeFullBleed(true);

        if (heroSlideDir != 0) {
            card.setTranslationX(heroSlideDir * getResources().getDisplayMetrics().widthPixels * 0.3f);
            card.setAlpha(0.3f);
            card.animate().translationX(0f).alpha(1f).setDuration(240).start();
            heroSlideDir = 0;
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
                if (catalogs.isEmpty()) return;
                int safeIdx = Math.max(0, Math.min(discoverCatalogIdx, catalogs.size() - 1));
                discoverCatalogIdx = safeIdx;
                loadDiscoverGrid(gridSlot, catalogs.get(safeIdx));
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
            final String errMsg = (res.data == null && res.error != null) ? res.error : null;
            main.post(() -> {
                if (isFinishing() || isDestroyed() || !"search".equals(activeTab)
                    || requestId != discoverGeneration) return;
                gridSlot.removeAllViews();
                if (list.isEmpty()) {
                    if (errMsg != null && !errMsg.isEmpty()) {
                        gridSlot.addView(label("Couldn't load " + ref.label + ": " + errMsg, 13, false, textSecondary));
                        Button retry = outlineButton("Retry");
                        retry.setOnClickListener(v -> loadDiscoverGrid(gridSlot, ref));
                        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT, dp(34)
                        );
                        rlp.setMargins(0, dp(8), 0, 0);
                        gridSlot.addView(retry, rlp);
                    } else {
                        gridSlot.addView(label("No titles found for this filter.", 13, false, textSecondary));
                    }
                    return;
                }
                renderPosterGrid(gridSlot, list.subList(0, Math.min(list.size(), 30)), ref.type, null);
            });
        });
    }

    // ==================== LIBRARY TAB ====================
    private void renderContinueWatching(LinearLayout parent, List<LibraryStore.ProgressItem> cw) {
        if (cw.isEmpty()) return;
        parent.addView(sectionHeader("Continue watching"));
        HorizontalScrollView hsv = new HorizontalScrollView(this);
        hsv.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (LibraryStore.ProgressItem p : cw) {
            int pct = p.durationMs > 0 ? (int) Math.min(100, (p.positionMs * 100L) / p.durationMs) : 0;
            boolean nextUp = p.positionMs == 0L;
            String episode = p.episodeLabel != null ? p.episodeLabel : "";
            JSONObject o = new JSONObject();
            try {
                o.put("id", p.metaId);
                o.put("type", p.type);
                o.put("name", p.name);
                o.put("poster", p.poster);
                o.put("releaseInfo", nextUp ? "Next: " + episode
                    : !episode.isEmpty() ? episode : pct + "% watched");
            } catch (Throwable ignored) {}
            FrameLayout cell = new FrameLayout(this);
            cell.addView(posterCardFromMeta(o, p.type, false, nextUp ? 0 : Math.max(4, pct), true, p.videoId, p.episodeLabel));
            TextView dismiss = label("×", 13, true, Color.WHITE);
            dismiss.setGravity(Gravity.CENTER);
            dismiss.setBackground(roundedBg(Color.argb(200, 18, 18, 22), 12, 0, 0));
            dismiss.setContentDescription("Remove " + p.name + " from Continue watching");
            dismiss.setOnClickListener(v -> {
                libraryStore.removeProgressOfTitle(p.metaId);
                renderActiveTab();
            });
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.TOP | Gravity.END);
            lp.setMargins(0, dp(4), dp(12), 0);
            cell.addView(dismiss, lp);
            row.addView(cell);
        }
        hsv.addView(row);
        parent.addView(hsv);
    }

    private void renderLibraryTab() {
        List<LibraryStore.ProgressItem> cw = libraryStore.getContinueWatching();
        renderContinueWatching(bodyContainer, cw);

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
        if ("material".equals(mode)) return "Material";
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
        allRows.removeIf(r -> CONTINUE_ROW.equals(r.key));
        int totalCatalogs = allRows.size();
        int visibleCatalogs = 0;
        for (HomeRow r : allRows) {
            if (!libraryStore.isCatalogHidden(r.key)) visibleCatalogs++;
        }

        // Top compact overview metrics card
        LinearLayout summaryCard = new LinearLayout(this);
        summaryCard.setOrientation(LinearLayout.HORIZONTAL);
        if (materialMode) {
            summaryCard.setBackground(roundedBg(accentContainerColor, 20, 0, 0));
        } else {
            GradientDrawable sumBg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                darkMode
                    ? new int[]{Color.parseColor("#211216"), surfaceColor}
                    : new int[]{Color.parseColor("#FFF2F4"), surfaceColor}
            );
            sumBg.setCornerRadius(dp(14));
            sumBg.setStroke(dp(1), dividerColor);
            summaryCard.setBackground(sumBg);
        }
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
        generalCard.addView(insetDivider(50));
        generalCard.addView(settingsNavRow(
            "⌂", "Home & Layout", "Shelf rows, hero and catalog visibility",
            libraryStore.getShelfRows() + (libraryStore.getShelfRows() == 1 ? " row" : " rows")
                + (totalCatalogs > 0 ? " · " + visibleCatalogs + "/" + totalCatalogs : ""),
            null, () -> openSettingsPage("home")
        ));
        generalCard.addView(insetDivider(50));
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
            "▶", "Playback & Player", "Instant play, stream sorting, seek step and buffering",
            (libraryStore.getInstantPlayEnabled() ? "Instant Play · " : "")
                + streamSortDisplay(libraryStore.getStreamSort()) + " · " + libraryStore.getDoubleTapSeekSec() + "s",
            null, () -> openSettingsPage("playback")
        ));
        playbackCard.addView(insetDivider(50));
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
        valTv.setFontFeatureSettings("tnum");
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

        TextView badge = label(iconGlyph, iconGlyph.length() > 1 ? 10 : 14, true, onAccentContainerColor);
        badge.setIncludeFontPadding(false);
        badge.setGravity(Gravity.CENTER);
        badge.setBackground(roundedBg(
            accentContainerColor,
            materialMode ? 17 : 10, 0, 0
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
            valTv.setFontFeatureSettings("tnum");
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
            new String[][]{
                {"auto", "Auto"}, {"dark", "Dark"}, {"amoled", "AMOLED"},
                {"light", "Light"}, {"material", "Material"}
            },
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
            "material".equals(libraryStore.getThemeMode())
                ? "Material 3 cool tonal surfaces with Apple blue accent (follows Dark/Light mode)."
                : "Auto follows YouTube's active theme (currently detected: " + (darkMode ? "Dark" : "Light") + ").",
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
        layoutCard.addView(spacer(10));
        layoutCard.addView(divider());
        layoutCard.addView(spacer(10));
        layoutCard.addView(label("Default library sort", 13, true, textPrimary));
        layoutCard.addView(spacer(6));
        layoutCard.addView(segmentedRow(
            new String[][]{{"recent", "Recent"}, {"title", "A–Z"}, {"year", "Year"}},
            libraryStore.getLibrarySort(),
            val -> libraryStore.setLibrarySort(val)
        ));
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

        int removedCount = libraryStore.getRemovedRowsCount();
        boolean hasCustomOrder = !libraryStore.getHomeOrder().isEmpty();
        if (removedCount > 0 || hasCustomOrder) {
            bodyContainer.addView(spacer(8));
            LinearLayout rowMaintenance = new LinearLayout(this);
            rowMaintenance.setOrientation(LinearLayout.HORIZONTAL);
            if (hasCustomOrder) {
                Button resetOrderBtn = outlineButton("Reset row order");
                resetOrderBtn.setOnClickListener(v -> {
                    libraryStore.setHomeOrder(new ArrayList<>());
                    resetHero();
                    Toast.makeText(this, "Home row order reset.", Toast.LENGTH_SHORT).show();
                    renderActiveTab();
                });
                rowMaintenance.addView(resetOrderBtn, marginRight(36, removedCount > 0 ? 8 : 0));
            }
            if (removedCount > 0) {
                Button restoreBtn = outlineButton("Restore deleted (" + removedCount + ")");
                restoreBtn.setOnClickListener(v -> {
                    libraryStore.restoreAllRemovedRows();
                    resetHero();
                    Toast.makeText(this, "Deleted Home rows restored.", Toast.LENGTH_SHORT).show();
                    renderActiveTab();
                });
                rowMaintenance.addView(restoreBtn, marginRight(36, 0));
            }
            bodyContainer.addView(rowMaintenance);
        }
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
            if (CONTINUE_ROW.equals(item.key)) delete.setVisibility(View.INVISIBLE);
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
        bodyContainer.addView(sectionHeader("Default track languages"));
        LinearLayout langCard = settingsCard();
        langCard.setPadding(dp(12), dp(4), dp(12), dp(4));
        langCard.addView(settingsNavRow(
            "♪", "Audio language", "Default audio track",
            languageLabel(libraryStore.getAudioLang()), null,
            () -> pickLanguage("Audio language", false)
        ));
        langCard.addView(divider());
        langCard.addView(settingsNavRow(
            "CC", "Subtitle language", "Default subtitle track",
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
        playCard.addView(spacer(10));
        playCard.addView(divider());
        playCard.addView(spacer(10));
        playCard.addView(label("Default aspect ratio", 13, true, textPrimary));
        playCard.addView(spacer(6));
        playCard.addView(segmentedRow(
            new String[][]{{"0", "Fit"}, {"1", "Fill"}, {"2", "Stretch"}},
            String.valueOf(libraryStore.getAspectMode()),
            val -> libraryStore.setAspectMode(Integer.parseInt(val))
        ));
        playCard.addView(spacer(5));
        playCard.addView(label("Applies when opening a video. Can also be changed inside the player.", 11, false, textSecondary));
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
        behCard.addView(toggleRow("Skip intro & outro button", "Asks IntroDB or AniSkip for times, sending the title's ID",
            libraryStore.getSkipIntro(), v -> libraryStore.setSkipIntro(v)));
        behCard.addView(divider());
        behCard.addView(toggleRow("Auto-open external player on error", "Launch VLC / MX / mpv if ExoPlayer fails",
            libraryStore.getAutoExternalOnError(), v -> libraryStore.setAutoExternalOnError(v)));
        behCard.addView(divider());
        behCard.addView(toggleRow("Wi-Fi only downloads", "Wait for Wi-Fi before downloading direct streams",
            libraryStore.getWifiOnlyDownloads(), v -> libraryStore.setWifiOnlyDownloads(v)));
        bodyContainer.addView(behCard);

        // Instant Play section: let users skip the details page under their own rules
        bodyContainer.addView(sectionHeader("Instant Play (Skip Details)"));
        LinearLayout instantCard = settingsCard();
        instantCard.setPadding(dp(12), dp(6), dp(12), dp(10));
        instantCard.addView(toggleRow(
            "Tap to play instantly",
            "Skip details & source list and launch the first matching stream",
            libraryStore.getInstantPlayEnabled(),
            v -> libraryStore.setInstantPlayEnabled(v)
        ));
        instantCard.addView(spacer(6));
        instantCard.addView(divider());
        instantCard.addView(spacer(8));

        instantCard.addView(label("When to apply", 13, true, textPrimary));
        instantCard.addView(spacer(6));
        instantCard.addView(segmentedRow(
            new String[][]{{"continue", "Continue"}, {"movies", "Movies + CW"}, {"all", "Everything"}},
            libraryStore.getInstantPlayScope(),
            val -> libraryStore.setInstantPlayScope(val)
        ));
        instantCard.addView(spacer(10));

        instantCard.addView(label("Applicable qualities", 13, true, textPrimary));
        instantCard.addView(spacer(6));
        LinearLayout qualWrap = new LinearLayout(this);
        qualWrap.setOrientation(LinearLayout.VERTICAL);
        String[][] qualOpts = {
            {"4k", "4K"}, {"1080p", "1080p"}, {"720p", "720p"},
            {"480p", "480p/SD"}, {"auto", "Auto"}, {"unknown", "Unknown"}
        };
        final List<String> selectedQuals = new ArrayList<>(libraryStore.getInstantPlayQualities());
        final List<Button> qualBtns = new ArrayList<>();
        final LinearLayout qualPriorityWrap = new LinearLayout(this);
        qualPriorityWrap.setOrientation(LinearLayout.VERTICAL);
        final TextView qualHint = label("", 11, false, textSecondary);
        qualHint.setPadding(0, dp(4), 0, 0);
        final Runnable[] renderQualUI = new Runnable[1];
        renderQualUI[0] = () -> {
            for (int i = 0; i < qualOpts.length; i++) {
                boolean active = selectedQuals.contains(qualOpts[i][0]);
                Button qb = qualBtns.get(i);
                qb.setTextColor(active ? Color.WHITE : textPrimary);
                qb.setBackground(active
                    ? roundedBg(accentColor, 8, 0, 0)
                    : roundedBg(bgColor, 8, dividerColor, 1));
            }
            qualPriorityWrap.removeAllViews();
            if (selectedQuals.isEmpty()) {
                qualHint.setText("Tap one or more qualities. All off = any quality.");
                qualPriorityWrap.setVisibility(View.GONE);
                return;
            }
            if (selectedQuals.size() == 1) {
                qualHint.setText("Tap 2+ qualities to prioritize order (1st wins).");
                qualPriorityWrap.setVisibility(View.GONE);
                return;
            }
            qualHint.setText("Quality priority (1st wins):");
            qualPriorityWrap.setVisibility(View.VISIBLE);
            for (int i = 0; i < selectedQuals.size(); i++) {
                final int idx = i;
                final String qKey = selectedQuals.get(i);
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setBackground(roundedBg(bgColor, 8, dividerColor, 1));
                row.setPadding(dp(8), dp(5), dp(6), dp(5));

                TextView numTv = label(String.valueOf(i + 1), 11, true, Color.WHITE);
                numTv.setGravity(Gravity.CENTER);
                numTv.setBackground(roundedBg(accentColor, 6, 0, 0));
                LinearLayout.LayoutParams nLp = new LinearLayout.LayoutParams(dp(22), dp(22));
                nLp.setMargins(0, 0, dp(8), 0);
                row.addView(numTv, nLp);

                TextView nameTv = label(instantPlayQualityLabel(qKey), 12, true, textPrimary);
                row.addView(nameTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                Button upBtn = flatButton("↑", idx == 0 ? textSecondary : textPrimary);
                upBtn.setEnabled(idx > 0);
                upBtn.setAlpha(idx == 0 ? 0.35f : 1f);
                upBtn.setOnClickListener(v -> {
                    if (idx <= 0) return;
                    Collections.swap(selectedQuals, idx, idx - 1);
                    libraryStore.setInstantPlayQualities(selectedQuals);
                    renderQualUI[0].run();
                });
                row.addView(upBtn, new LinearLayout.LayoutParams(dp(30), dp(28)));

                Button downBtn = flatButton("↓", idx == selectedQuals.size() - 1 ? textSecondary : textPrimary);
                downBtn.setEnabled(idx < selectedQuals.size() - 1);
                downBtn.setAlpha(idx < selectedQuals.size() - 1 ? 1f : 0.35f);
                downBtn.setOnClickListener(v -> {
                    if (idx >= selectedQuals.size() - 1) return;
                    Collections.swap(selectedQuals, idx, idx + 1);
                    libraryStore.setInstantPlayQualities(selectedQuals);
                    renderQualUI[0].run();
                });
                row.addView(downBtn, new LinearLayout.LayoutParams(dp(30), dp(28)));

                Button delBtn = flatButton("×", Color.rgb(255, 78, 69));
                delBtn.setTextSize(15f);
                delBtn.setOnClickListener(v -> {
                    selectedQuals.remove(idx);
                    libraryStore.setInstantPlayQualities(selectedQuals);
                    renderQualUI[0].run();
                });
                row.addView(delBtn, new LinearLayout.LayoutParams(dp(30), dp(28)));

                LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                );
                rLp.setMargins(0, dp(4), 0, 0);
                qualPriorityWrap.addView(row, rLp);
            }
        };
        LinearLayout curQualRow = null;
        for (int i = 0; i < qualOpts.length; i++) {
            int col = i % 3;
            if (col == 0) {
                curQualRow = new LinearLayout(this);
                curQualRow.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                );
                if (i > 0) rowLp.setMargins(0, dp(4), 0, 0);
                qualWrap.addView(curQualRow, rowLp);
            }
            final String qKey = qualOpts[i][0];
            final String qLabel = qualOpts[i][1];
            Button qb = new Button(this);
            qb.setText(qLabel);
            qb.setAllCaps(false);
            qb.setTextSize(10.5f);
            qb.setTypeface(null, Typeface.BOLD);
            qb.setSingleLine(true);
            qb.setPadding(dp(4), 0, dp(4), 0);
            qb.setMinimumWidth(0);
            qb.setMinWidth(0);
            qb.setStateListAnimator(null);
            qb.setOnClickListener(v -> {
                if (selectedQuals.contains(qKey)) selectedQuals.remove(qKey);
                else selectedQuals.add(qKey);
                libraryStore.setInstantPlayQualities(selectedQuals);
                renderQualUI[0].run();
            });
            qualBtns.add(qb);
            LinearLayout.LayoutParams qlp = new LinearLayout.LayoutParams(0, dp(34), 1f);
            qlp.setMargins(0, 0, col == 2 ? 0 : dp(4), 0);
            curQualRow.addView(qb, qlp);
        }
        instantCard.addView(qualWrap);
        instantCard.addView(qualHint);
        instantCard.addView(qualPriorityWrap);
        renderQualUI[0].run();
        instantCard.addView(spacer(10));

        instantCard.addView(label("Max file size", 13, true, textPrimary));
        instantCard.addView(spacer(6));
        double curMaxGb = libraryStore.getInstantPlayMaxSizeGbDouble();
        boolean isPresetSize = curMaxGb == 0.0 || curMaxGb == 2.0 || curMaxGb == 5.0 || curMaxGb == 15.0;
        String activeSizeKey = isPresetSize ? String.valueOf((int) Math.round(curMaxGb)) : "custom";
        final TextView customSizeReadout = label(
            isPresetSize ? "" : "Custom limit: ≤ " + formatSizeGb(curMaxGb) + " GB",
            11, true, accentColor
        );
        customSizeReadout.setVisibility(isPresetSize ? View.GONE : View.VISIBLE);
        customSizeReadout.setPadding(0, dp(4), 0, 0);

        String[][] sizeOpts = {
            {"0", "Any"}, {"2", "≤ 2 GB"}, {"5", "≤ 5 GB"}, {"15", "≤ 15 GB"}, {"custom", "Custom"}
        };
        LinearLayout sizeRow = new LinearLayout(this);
        sizeRow.setOrientation(LinearLayout.HORIZONTAL);
        final List<Button> sizeBtns = new ArrayList<>();
        final String[] sizeState = {activeSizeKey};
        Runnable refreshSizeButtons = () -> {
            for (int i = 0; i < sizeOpts.length; i++) {
                boolean active = sizeOpts[i][0].equals(sizeState[0]);
                Button sb = sizeBtns.get(i);
                sb.setTextColor(active ? Color.WHITE : textPrimary);
                sb.setBackground(active
                    ? roundedBg(accentColor, 8, 0, 0)
                    : roundedBg(bgColor, 8, dividerColor, 1));
            }
        };
        for (int i = 0; i < sizeOpts.length; i++) {
            final String sKey = sizeOpts[i][0];
            final String sLabel = sizeOpts[i][1];
            Button sb = new Button(this);
            sb.setText(sLabel);
            sb.setAllCaps(false);
            sb.setTextSize(10f);
            sb.setTypeface(null, Typeface.BOLD);
            sb.setSingleLine(true);
            sb.setPadding(dp(2), 0, dp(2), 0);
            sb.setMinimumWidth(0);
            sb.setMinWidth(0);
            sb.setStateListAnimator(null);
            sb.setOnClickListener(v -> {
                if ("custom".equals(sKey)) {
                    showCustomMaxSizeDialog(customSizeReadout, sizeState, refreshSizeButtons);
                } else {
                    double val = Double.parseDouble(sKey);
                    libraryStore.setInstantPlayMaxSizeGbDouble(val);
                    sizeState[0] = sKey;
                    customSizeReadout.setVisibility(View.GONE);
                    refreshSizeButtons.run();
                }
            });
            sizeBtns.add(sb);
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0, dp(34), 1f);
            slp.setMargins(0, 0, i == sizeOpts.length - 1 ? 0 : dp(4), 0);
            sizeRow.addView(sb, slp);
        }
        refreshSizeButtons.run();
        instantCard.addView(sizeRow);
        instantCard.addView(customSizeReadout);
        TextView sizeCapHint = label("When a size cap is set, streams with unknown size are skipped.", 11, false, textSecondary);
        sizeCapHint.setPadding(0, dp(4), 0, 0);
        instantCard.addView(sizeCapHint);
        instantCard.addView(spacer(10));
        instantCard.addView(divider());
        instantCard.addView(spacer(8));

        // Instant Play stream language priority queue
        LinearLayout langHead = new LinearLayout(this);
        langHead.setOrientation(LinearLayout.HORIZONTAL);
        langHead.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout langTexts = new LinearLayout(this);
        langTexts.setOrientation(LinearLayout.VERTICAL);
        langTexts.addView(label("Instant Play stream language", 13, true, textPrimary));
        langTexts.addView(label("Prioritized in order; falls back to others", 11, false, textSecondary));
        langHead.addView(langTexts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        Button addLangBtn = outlineButton("+ Add lang");
        addLangBtn.setTextSize(11f);
        addLangBtn.setPadding(dp(10), 0, dp(10), 0);
        langHead.addView(addLangBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(32)));
        instantCard.addView(langHead);
        instantCard.addView(spacer(6));

        final LinearLayout langPriorityWrap = new LinearLayout(this);
        langPriorityWrap.setOrientation(LinearLayout.VERTICAL);
        instantCard.addView(langPriorityWrap);
        final View requireLangRow = toggleRow(
            "Require preferred language",
            "Open Details if no stream matches a listed language",
            libraryStore.getInstantPlayRequireLang(),
            v -> libraryStore.setInstantPlayRequireLang(v)
        );
        instantCard.addView(requireLangRow);
        final TextView requireLangHint = label(
            "Add at least 1 language above for this rule to take effect.",
            10, false, textSecondary
        );
        requireLangHint.setPadding(0, 0, 0, dp(2));
        instantCard.addView(requireLangHint);
        final Runnable[] renderLangList = new Runnable[1];
        renderLangList[0] = () -> {
            langPriorityWrap.removeAllViews();
            List<String> list = new ArrayList<>(libraryStore.getInstantPlayLanguages());
            requireLangRow.setAlpha(list.isEmpty() ? 0.6f : 1f);
            requireLangHint.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
            if (list.isEmpty()) {
                TextView emptyTv = label("Any language (no language priority).", 11, false, textSecondary);
                emptyTv.setPadding(0, dp(2), 0, dp(4));
                langPriorityWrap.addView(emptyTv);
                return;
            }
            for (int i = 0; i < list.size(); i++) {
                final int idx = i;
                final String code = list.get(i);
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setBackground(roundedBg(bgColor, 8, dividerColor, 1));
                row.setPadding(dp(8), dp(6), dp(6), dp(6));

                TextView numTv = label(String.valueOf(i + 1), 11, true, Color.WHITE);
                numTv.setGravity(Gravity.CENTER);
                numTv.setBackground(roundedBg(accentColor, 6, 0, 0));
                LinearLayout.LayoutParams nLp = new LinearLayout.LayoutParams(dp(22), dp(22));
                nLp.setMargins(0, 0, dp(8), 0);
                row.addView(numTv, nLp);

                TextView nameTv = label(instantPlayLanguageLabel(code), 12, true, textPrimary);
                nameTv.setSingleLine(true);
                nameTv.setEllipsize(TextUtils.TruncateAt.END);
                row.addView(nameTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                Button upBtn = flatButton("↑", idx == 0 ? textSecondary : textPrimary);
                upBtn.setEnabled(idx > 0);
                upBtn.setAlpha(idx == 0 ? 0.35f : 1f);
                upBtn.setOnClickListener(v -> {
                    if (idx <= 0) return;
                    Collections.swap(list, idx, idx - 1);
                    libraryStore.setInstantPlayLanguages(list);
                    renderLangList[0].run();
                });
                row.addView(upBtn, new LinearLayout.LayoutParams(dp(30), dp(28)));

                Button downBtn = flatButton("↓", idx == list.size() - 1 ? textSecondary : textPrimary);
                downBtn.setEnabled(idx < list.size() - 1);
                downBtn.setAlpha(idx == list.size() - 1 ? 0.35f : 1f);
                downBtn.setOnClickListener(v -> {
                    if (idx >= list.size() - 1) return;
                    Collections.swap(list, idx, idx + 1);
                    libraryStore.setInstantPlayLanguages(list);
                    renderLangList[0].run();
                });
                row.addView(downBtn, new LinearLayout.LayoutParams(dp(30), dp(28)));

                Button delBtn = flatButton("×", Color.rgb(255, 78, 69));
                delBtn.setTextSize(15f);
                delBtn.setOnClickListener(v -> {
                    list.remove(idx);
                    libraryStore.setInstantPlayLanguages(list);
                    renderLangList[0].run();
                });
                row.addView(delBtn, new LinearLayout.LayoutParams(dp(30), dp(28)));

                LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                );
                rLp.setMargins(0, 0, 0, dp(5));
                langPriorityWrap.addView(row, rLp);
            }
        };
        renderLangList[0].run();
        addLangBtn.setOnClickListener(v -> showInstantPlayLanguagePicker(renderLangList[0]));

        instantCard.addView(spacer(4));
        instantCard.addView(divider());
        instantCard.addView(spacer(8));

        // Preferred addons priority queue
        LinearLayout addonHead = new LinearLayout(this);
        addonHead.setOrientation(LinearLayout.HORIZONTAL);
        addonHead.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout addonTexts = new LinearLayout(this);
        addonTexts.setOrientation(LinearLayout.VERTICAL);
        addonTexts.addView(label("Preferred addons", 13, true, textPrimary));
        addonTexts.addView(label("Prioritized in order; falls back to others", 11, false, textSecondary));
        addonHead.addView(addonTexts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        Button addAddonBtn = outlineButton("+ Add addon");
        addAddonBtn.setTextSize(11f);
        addAddonBtn.setPadding(dp(10), 0, dp(10), 0);
        addonHead.addView(addAddonBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(32)));
        instantCard.addView(addonHead);
        instantCard.addView(spacer(6));

        final LinearLayout priorityWrap = new LinearLayout(this);
        priorityWrap.setOrientation(LinearLayout.VERTICAL);
        instantCard.addView(priorityWrap);
        final Runnable[] renderPriorityList = new Runnable[1];
        renderPriorityList[0] = () -> {
            priorityWrap.removeAllViews();
            List<String> list = new ArrayList<>(libraryStore.getInstantPlayAddons());
            if (list.isEmpty()) {
                TextView emptyTv = label("Any enabled addon (uses Stream sorting).", 11, false, textSecondary);
                emptyTv.setPadding(0, dp(2), 0, dp(4));
                priorityWrap.addView(emptyTv);
                return;
            }
            for (int i = 0; i < list.size(); i++) {
                final int idx = i;
                final String aName = list.get(i);
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setBackground(roundedBg(bgColor, 8, dividerColor, 1));
                row.setPadding(dp(8), dp(6), dp(6), dp(6));

                TextView numTv = label(String.valueOf(i + 1), 11, true, Color.WHITE);
                numTv.setGravity(Gravity.CENTER);
                numTv.setBackground(roundedBg(accentColor, 6, 0, 0));
                LinearLayout.LayoutParams nLp = new LinearLayout.LayoutParams(dp(22), dp(22));
                nLp.setMargins(0, 0, dp(8), 0);
                row.addView(numTv, nLp);

                TextView nameTv = label(aName, 12, true, textPrimary);
                nameTv.setSingleLine(true);
                nameTv.setEllipsize(TextUtils.TruncateAt.END);
                row.addView(nameTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                Button upBtn = flatButton("↑", idx == 0 ? textSecondary : textPrimary);
                upBtn.setEnabled(idx > 0);
                upBtn.setAlpha(idx == 0 ? 0.35f : 1f);
                upBtn.setOnClickListener(v -> {
                    if (idx <= 0) return;
                    Collections.swap(list, idx, idx - 1);
                    libraryStore.setInstantPlayAddons(list);
                    renderPriorityList[0].run();
                });
                row.addView(upBtn, new LinearLayout.LayoutParams(dp(30), dp(28)));

                Button downBtn = flatButton("↓", idx == list.size() - 1 ? textSecondary : textPrimary);
                downBtn.setEnabled(idx < list.size() - 1);
                downBtn.setAlpha(idx == list.size() - 1 ? 0.35f : 1f);
                downBtn.setOnClickListener(v -> {
                    if (idx >= list.size() - 1) return;
                    Collections.swap(list, idx, idx + 1);
                    libraryStore.setInstantPlayAddons(list);
                    renderPriorityList[0].run();
                });
                row.addView(downBtn, new LinearLayout.LayoutParams(dp(30), dp(28)));

                Button delBtn = flatButton("×", Color.rgb(255, 78, 69));
                delBtn.setTextSize(15f);
                delBtn.setOnClickListener(v -> {
                    list.remove(idx);
                    libraryStore.setInstantPlayAddons(list);
                    renderPriorityList[0].run();
                });
                row.addView(delBtn, new LinearLayout.LayoutParams(dp(30), dp(28)));

                LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                );
                rLp.setMargins(0, 0, 0, dp(5));
                priorityWrap.addView(row, rLp);
            }
        };
        renderPriorityList[0].run();
        addAddonBtn.setOnClickListener(v -> showInstantPlayAddonPicker(renderPriorityList[0]));

        instantCard.addView(spacer(8));
        instantCard.addView(label("Stop searching after", 13, true, textPrimary));
        instantCard.addView(label("Longer gives slow addons more time. You can still cancel.", 11, false, textSecondary));
        instantCard.addView(spacer(6));
        instantCard.addView(segmentedRow(
            new String[][]{{"20", "20 s"}, {"35", "35 s"}, {"50", "50 s"}, {"75", "75 s"}},
            String.valueOf(libraryStore.getInstantPlayTimeoutSec()),
            val -> libraryStore.setInstantPlayTimeoutSec(Integer.parseInt(val))
        ));
        instantCard.addView(spacer(10));
        instantCard.addView(label("Wait for preferred addon", 13, true, textPrimary));
        instantCard.addView(label("After another addon already has a match.", 11, false, textSecondary));
        instantCard.addView(spacer(6));
        instantCard.addView(segmentedRow(
            new String[][]{{"3", "3 s"}, {"6", "6 s"}, {"12", "12 s"}, {"20", "20 s"}},
            String.valueOf(libraryStore.getInstantPlayPreferredWaitSec()),
            val -> libraryStore.setInstantPlayPreferredWaitSec(Integer.parseInt(val))
        ));
        instantCard.addView(spacer(8));

        instantCard.addView(spacer(2));
        instantCard.addView(divider());
        instantCard.addView(toggleRow(
            "Wi-Fi only",
            "On mobile data, open Details so you can pick a stream size",
            libraryStore.getInstantPlayWifiOnly(),
            v -> libraryStore.setInstantPlayWifiOnly(v)
        ));

        TextView instantNote = label(
            "Priority order: Preferred addons → Stream language → Quality priority → Stream sorting. If no stream meets your rules, or if Wi-Fi only blocks it, the details page opens automatically.",
            11, false, textSecondary
        );
        instantNote.setPadding(0, dp(4), 0, 0);
        instantCard.addView(instantNote);
        bodyContainer.addView(instantCard);
    }

    private String formatSizeGb(double gb) {
        if (gb <= 0.0) return "Any";
        if (Math.abs(gb - Math.rint(gb)) < 0.001) return String.valueOf((int) Math.rint(gb));
        return String.format(java.util.Locale.US, "%.2f", gb).replaceAll("0+$", "").replaceAll("\\.$", "");
    }

    private void showCustomMaxSizeDialog(TextView readout, String[] sizeState, Runnable refreshSizeButtons) {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setHint("e.g. 1.5");
        double cur = libraryStore.getInstantPlayMaxSizeGbDouble();
        if (cur > 0.0) input.setText(formatSizeGb(cur));
        input.setTextColor(textPrimary);
        input.setHintTextColor(textSecondary);
        input.setBackground(roundedBg(bgColor, 10, dividerColor, 1));
        input.setPadding(dp(12), dp(10), dp(12), dp(10));

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(8), dp(20), dp(4));
        box.addView(label("Enter max stream size in GB (decimals allowed, max 200 GB).", 12, false, textSecondary));
        box.addView(spacer(8));
        box.addView(input);

        new AlertDialog.Builder(this)
            .setTitle("Custom max file size")
            .setView(box)
            .setPositiveButton("Apply", (d, w) -> {
                String raw = input.getText().toString().trim().replace(',', '.');
                try {
                    double parsed = Double.parseDouble(raw);
                    if (parsed <= 0.0 || Double.isNaN(parsed) || Double.isInfinite(parsed)) {
                        Toast.makeText(this, "Enter a value greater than 0 GB.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    double clamped = Math.min(200.0, Math.round(parsed * 100.0) / 100.0);
                    libraryStore.setInstantPlayMaxSizeGbDouble(clamped);
                    if (clamped == 2.0 || clamped == 5.0 || clamped == 15.0) {
                        sizeState[0] = String.valueOf((int) Math.round(clamped));
                        readout.setVisibility(View.GONE);
                    } else {
                        sizeState[0] = "custom";
                        readout.setText("Custom limit: ≤ " + formatSizeGb(clamped) + " GB");
                        readout.setVisibility(View.VISIBLE);
                    }
                    refreshSizeButtons.run();
                } catch (Throwable t) {
                    Toast.makeText(this, "Enter a valid number like 1.5.", Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void showInstantPlayAddonPicker(Runnable onChanged) {
        List<String> existing = libraryStore.getInstantPlayAddons();
        Set<String> existingLower = new HashSet<>();
        for (String name : existing) existingLower.add(name.toLowerCase(java.util.Locale.US));

        List<String> available = new ArrayList<>();
        for (LoadedAddon addon : addons) {
            if (!addonStore.isEnabled(addon.manifestUrl)) continue;
            if (!StremioClient.supportsResource(addon.manifest, "stream", "movie", null)
                && !StremioClient.supportsResource(addon.manifest, "stream", "series", null)) continue;
            String n = addon.name != null ? addon.name.trim() : "";
            if (!n.isEmpty() && !existingLower.contains(n.toLowerCase(java.util.Locale.US)) && !available.contains(n)) {
                available.add(n);
            }
        }
        if (available.isEmpty()) {
            Toast.makeText(this, "All enabled stream addons are already prioritized.", Toast.LENGTH_SHORT).show();
            return;
        }
        CharSequence[] items = available.toArray(new CharSequence[0]);
        new AlertDialog.Builder(this)
            .setTitle("Add preferred addon")
            .setItems(items, (d, idx) -> {
                List<String> next = new ArrayList<>(libraryStore.getInstantPlayAddons());
                next.add(available.get(idx));
                libraryStore.setInstantPlayAddons(next);
                if (onChanged != null) onChanged.run();
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private static final String[][] INSTANT_PLAY_LANG_OPTIONS = {
        {"en", "English"},
        {"bn", "Bengali"},
        {"hi", "Hindi"},
        {"multi", "Multi / Dual Audio"},
        {"ta", "Tamil"},
        {"te", "Telugu"},
        {"ml", "Malayalam"},
        {"kn", "Kannada"},
        {"pa", "Punjabi"},
        {"ur", "Urdu"},
        {"ar", "Arabic"},
        {"tr", "Turkish"},
        {"ja", "Japanese"},
        {"ko", "Korean"},
        {"es", "Spanish"},
        {"fr", "French"},
        {"de", "German"},
        {"it", "Italian"},
        {"pt", "Portuguese"},
        {"ru", "Russian"},
        {"zh", "Chinese"},
        {"id", "Indonesian"},
        {"th", "Thai"},
        {"vi", "Vietnamese"},
        {"fa", "Persian"},
    };

    private static String instantPlayLanguageLabel(String code) {
        if (code == null) return "";
        String lower = code.trim().toLowerCase(java.util.Locale.US);
        for (String[] opt : INSTANT_PLAY_LANG_OPTIONS) {
            if (opt[0].equals(lower)) return opt[1];
        }
        return lower.toUpperCase(java.util.Locale.US);
    }

    private static String instantPlayQualityLabel(String qKey) {
        if ("4k".equals(qKey)) return "4K";
        if ("480p".equals(qKey)) return "480p/SD";
        if ("auto".equals(qKey)) return "Auto";
        if ("unknown".equals(qKey)) return "Unknown";
        return qKey != null ? qKey : "";
    }

    private void showInstantPlayLanguagePicker(Runnable onChanged) {
        List<String> existing = libraryStore.getInstantPlayLanguages();
        List<String[]> available = new ArrayList<>();
        for (String[] opt : INSTANT_PLAY_LANG_OPTIONS) {
            if (!existing.contains(opt[0])) available.add(opt);
        }
        if (available.isEmpty()) {
            Toast.makeText(this, "All languages are already prioritized.", Toast.LENGTH_SHORT).show();
            return;
        }
        CharSequence[] items = new CharSequence[available.size()];
        for (int i = 0; i < available.size(); i++) items[i] = available.get(i)[1];
        new AlertDialog.Builder(this)
            .setTitle("Add preferred language")
            .setItems(items, (d, idx) -> {
                List<String> next = new ArrayList<>(libraryStore.getInstantPlayLanguages());
                next.add(available.get(idx)[0]);
                libraryStore.setInstantPlayLanguages(next);
                if (onChanged != null) onChanged.run();
            })
            .setNegativeButton("Cancel", null)
            .show();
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
                if (changed && rowsOnScreen && activeAddonCollection == null && activeRowPage == null
                        && activeDetails == null) {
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
        // The cover fills the whole header. The backdrop is only used when there is no cover,
        // or behind a square or poster cover so that nothing gets cut off.
        boolean hasCover = col.coverImageUrl != null && !col.coverImageUrl.isEmpty();
        boolean hasBackdrop = col.heroBackdropUrl != null && !col.heroBackdropUrl.isEmpty();
        boolean wide = "LANDSCAPE".equals(col.tileShape);
        String base = hasCover && (wide || !hasBackdrop) ? col.coverImageUrl
            : hasBackdrop ? col.heroBackdropUrl : null;
        if (base != null) {
            ImageView iv = new ImageView(this);
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            iv.setContentDescription(col.title);
            hero.addView(iv, new FrameLayout.LayoutParams(heroW, heroH));
            PosterLoader.load(iv, base, Math.min(heroW, 1080), 0);
            if (wide && base.equals(col.coverImageUrl)) addAnimatedCover(hero, col, heroW, heroH);
        }
        if (hasCover && !wide) {
            View scrim = new View(this);
            scrim.setBackgroundColor(Color.argb(150, 0, 0, 0));
            hero.addView(scrim, new FrameLayout.LayoutParams(heroW, heroH));
            int coverW = "SQUARE".equals(col.tileShape) ? heroH : heroH * 2 / 3;
            FrameLayout front = new FrameLayout(this);
            ImageView frontIv = new ImageView(this);
            frontIv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            front.addView(frontIv, new FrameLayout.LayoutParams(coverW, heroH));
            PosterLoader.load(frontIv, col.coverImageUrl, Math.min(coverW, 720), 0);
            addAnimatedCover(front, col, coverW, heroH);
            hero.addView(front, new FrameLayout.LayoutParams(coverW, heroH, Gravity.CENTER_HORIZONTAL));
        }
        // Fade only the lower edge into the page so the cover stays clear
        View fade = new View(this);
        fade.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{Color.TRANSPARENT, bgColor}));
        FrameLayout.LayoutParams fadeLp = new FrameLayout.LayoutParams(heroW, heroH / 4, Gravity.BOTTOM);
        hero.addView(fade, fadeLp);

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
        // The name always sits above the tabs, even when the Home tile hides it
        listSlot.addView(label(col.title, 22, true, textPrimary));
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
        String title = (src.label != null && !src.label.isEmpty() && !src.label.equals(src.catalogId))
            ? src.label
            : CatalogNames.fromId(src.catalogId) + " · " + ("series".equals(src.type) ? "Series" : "Movies");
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
        String imdbId = "";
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
        final List<StremioClient.StreamCandidate> externals = new ArrayList<>();
        String preferredVideoId; // episode to select once the list arrives
        final java.util.Map<String, String> addonReport = new java.util.LinkedHashMap<>();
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

    // ==================== INSTANT PLAY (SKIP DETAILS UNDER USER RULES) ====================

    private void openCardTarget(
        String metaId, String type, String fallbackName, String fallbackPoster, JSONObject preview,
        boolean fromContinueWatching, String resumeVideoId, String resumeEpisodeLabel
    ) {
        String safeType = (type != null && !type.isEmpty()) ? type : "movie";
        if (shouldInstantPlay(safeType, fromContinueWatching)) {
            if (libraryStore.getInstantPlayWifiOnly() && !isOnUnmeteredNetwork()) {
                Toast.makeText(this, "Mobile data detected — opening Details (Wi-Fi only Instant Play).", Toast.LENGTH_SHORT).show();
                openDetailsDialog(metaId, safeType, fallbackName, fallbackPoster, preview);
                return;
            }
            startInstantPlay(metaId, safeType, fallbackName, fallbackPoster, preview, resumeVideoId, resumeEpisodeLabel);
            return;
        }
        openDetailsDialog(metaId, safeType, fallbackName, fallbackPoster, preview);
    }

    private boolean shouldInstantPlay(String type, boolean fromContinueWatching) {
        if (libraryStore == null || !libraryStore.getInstantPlayEnabled()) return false;
        String scope = libraryStore.getInstantPlayScope();
        if ("all".equals(scope)) return true;
        if ("movies".equals(scope)) return fromContinueWatching || !"series".equalsIgnoreCase(type);
        // "continue" (default)
        return fromContinueWatching;
    }

    private boolean isOnUnmeteredNetwork() {
        try {
            ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return true;
            Network active = cm.getActiveNetwork();
            if (active == null) return false;
            NetworkCapabilities caps = cm.getNetworkCapabilities(active);
            if (caps == null) return false;
            return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
                || caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                || caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET);
        } catch (Throwable ignored) {
            return true;
        }
    }

    private int instantPlayAddonPriority(String addonName, List<String> preferredAddons) {
        if (preferredAddons == null || preferredAddons.isEmpty()) return 0;
        String target = addonName != null ? addonName.trim().toLowerCase(java.util.Locale.US) : "";
        for (int i = 0; i < preferredAddons.size(); i++) {
            String p = preferredAddons.get(i);
            if (p != null && target.equals(p.trim().toLowerCase(java.util.Locale.US))) {
                return i;
            }
        }
        return Integer.MAX_VALUE;
    }

    private void sortInstantPlayCandidates(
        List<StremioClient.StreamCandidate> list,
        List<String> preferredAddons,
        List<String> preferredLanguages,
        List<String> allowedQualities
    ) {
        final String sortMode = libraryStore.getStreamSort();
        list.sort((a, b) -> {
            int pa = instantPlayAddonPriority(a.addonName, preferredAddons);
            int pb = instantPlayAddonPriority(b.addonName, preferredAddons);
            if (pa != pb) return Integer.compare(pa, pb);
            int la = InstantPlayRules.languagePriority(a.languages, preferredLanguages);
            int lb = InstantPlayRules.languagePriority(b.languages, preferredLanguages);
            if (la != lb) return Integer.compare(la, lb);
            int qa = InstantPlayRules.qualityPriority(a.quality, allowedQualities);
            int qb = InstantPlayRules.qualityPriority(b.quality, allowedQualities);
            if (qa != qb) return Integer.compare(qa, qb);
            if ("size".equals(sortMode)) {
                return Long.compare(
                    a.sizeBytes <= 0 ? Long.MAX_VALUE : a.sizeBytes,
                    b.sizeBytes <= 0 ? Long.MAX_VALUE : b.sizeBytes
                );
            } else if ("addon".equals(sortMode)) {
                String an = a.addonName != null ? a.addonName.toLowerCase(java.util.Locale.US) : "";
                String bn = b.addonName != null ? b.addonName.toLowerCase(java.util.Locale.US) : "";
                return an.compareTo(bn);
            } else {
                return Integer.compare(qualityRank(b.quality), qualityRank(a.quality));
            }
        });
    }

    private String describeInstantPlayRules() {
        List<String> parts = new ArrayList<>();
        List<String> quals = libraryStore.getInstantPlayQualities();
        if (!quals.isEmpty()) {
            List<String> qLabels = new ArrayList<>();
            for (String q : quals) qLabels.add(instantPlayQualityLabel(q));
            parts.add(TextUtils.join(" → ", qLabels));
        }
        List<String> langs = libraryStore.getInstantPlayLanguages();
        if (!langs.isEmpty()) {
            List<String> lLabels = new ArrayList<>();
            for (String l : langs) lLabels.add(l.toUpperCase(java.util.Locale.US));
            parts.add(TextUtils.join(" → ", lLabels) + (libraryStore.getInstantPlayRequireLang() ? " (req)" : ""));
        }
        double maxGb = libraryStore.getInstantPlayMaxSizeGbDouble();
        if (maxGb > 0.0) parts.add("≤ " + formatSizeGb(maxGb) + " GB");
        List<String> addonsPref = libraryStore.getInstantPlayAddons();
        if (!addonsPref.isEmpty()) parts.add(TextUtils.join(" → ", addonsPref));
        if (libraryStore.getInstantPlayWifiOnly()) parts.add("Wi-Fi");
        if (parts.isEmpty()) return "Best available stream";
        return TextUtils.join(" · ", parts);
    }

    private void showInstantPlayOverlay(
        String title, String subtitle, String metaId, String type, String fallbackName, String fallbackPoster, JSONObject preview
    ) {
        dismissInstantPlayOverlay();
        FrameLayout scrim = new FrameLayout(this);
        scrim.setBackgroundColor(Color.argb(198, 0, 0, 0));
        scrim.setClickable(true);
        scrim.setFocusable(true);
        scrim.setOnClickListener(v -> {}); // absorb background taps

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setPadding(dp(20), dp(18), dp(20), dp(14));
        card.setBackground(roundedBg(surfaceColor, materialMode ? 20 : 16, materialMode ? 0 : dividerColor, materialMode ? 0 : 1));

        ProgressBar spinner = new ProgressBar(this);
        spinner.setIndeterminateTintList(ColorStateList.valueOf(accentColor));
        LinearLayout.LayoutParams spLp = new LinearLayout.LayoutParams(dp(34), dp(34));
        spLp.bottomMargin = dp(12);
        card.addView(spinner, spLp);

        TextView head = label(
            "Instant Play · " + (title != null && !title.isEmpty() ? title : "Loading…"),
            14, true, textPrimary
        );
        head.setSingleLine(true);
        head.setEllipsize(TextUtils.TruncateAt.END);
        head.setGravity(Gravity.CENTER);
        card.addView(head);

        instantPlayStatusTv = label(
            subtitle != null && !subtitle.isEmpty() ? subtitle : describeInstantPlayRules(),
            11, false, textSecondary
        );
        instantPlayStatusTv.setGravity(Gravity.CENTER);
        instantPlayStatusTv.setPadding(0, dp(4), 0, dp(14));
        card.addView(instantPlayStatusTv);

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setGravity(Gravity.CENTER);

        Button detailsBtn = outlineButton("Open details");
        detailsBtn.setOnClickListener(v -> {
            cancelInstantPlay();
            openDetailsDialog(metaId, type, fallbackName, fallbackPoster, preview);
        });
        btnRow.addView(detailsBtn, marginRight(36, 8));

        Button cancelBtn = outlineButton("Cancel");
        cancelBtn.setOnClickListener(v -> cancelInstantPlay());
        btnRow.addView(cancelBtn, marginRight(36, 0));

        card.addView(btnRow);

        FrameLayout.LayoutParams cardLp = new FrameLayout.LayoutParams(
            Math.min(dp(320), getResources().getDisplayMetrics().widthPixels - dp(40)),
            ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.CENTER
        );
        scrim.addView(card, cardLp);

        instantPlayOverlay = scrim;
        addContentView(scrim, new ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ));
    }

    private void dismissInstantPlayOverlay() {
        if (instantPlayOverlay != null) {
            ViewGroup parent = (ViewGroup) instantPlayOverlay.getParent();
            if (parent != null) parent.removeView(instantPlayOverlay);
            instantPlayOverlay = null;
            instantPlayStatusTv = null;
        }
    }

    private void cancelInstantPlay() {
        instantPlayGeneration++;
        synchronized (activeInstantPlayFutures) {
            for (Future<?> f : activeInstantPlayFutures) {
                try { f.cancel(true); } catch (Throwable ignored) {}
            }
            activeInstantPlayFutures.clear();
        }
        dismissInstantPlayOverlay();
    }

    private void fallbackToDetailsFromInstantPlay(
        int gen, String reason, String metaId, String type, String fallbackName, String fallbackPoster, JSONObject preview
    ) {
        fallbackToDetailsFromInstantPlay(gen, reason, metaId, type, fallbackName, fallbackPoster, preview, null);
    }

    private void fallbackToDetailsFromInstantPlay(
        int gen, String reason, String metaId, String type, String fallbackName, String fallbackPoster,
        JSONObject preview, String videoId
    ) {
        main.post(() -> {
            if (gen != instantPlayGeneration || isFinishing() || isDestroyed()) return;
            cancelInstantPlay();
            if (reason != null && !reason.isEmpty()) {
                Toast.makeText(this, reason, Toast.LENGTH_LONG).show();
            }
            openDetailsDialog(metaId, type, fallbackName, fallbackPoster, preview);
            // Show the sources of the episode that was about to play, not the default one
            if (activeDetails != null) activeDetails.preferredVideoId = videoId;
        });
    }

    private void startInstantPlay(
        String metaId, String type, String fallbackName, String fallbackPoster, JSONObject preview,
        String resumeVideoId, String resumeEpisodeLabel
    ) {
        if (metaId == null || metaId.isEmpty()) return;
        cancelInstantPlay();
        final int gen = instantPlayGeneration;

        String title = preview != null ? preview.optString("name", fallbackName) : fallbackName;
        String poster = preview != null ? preview.optString("poster", fallbackPoster) : fallbackPoster;
        final List<String> allowedQuals = libraryStore.getInstantPlayQualities();
        final InstantPlayRules rules = new InstantPlayRules(libraryStore);
        final long searchLimitMs = libraryStore.getInstantPlayTimeoutSec() * 1000L;
        final long preferredWaitMs = libraryStore.getInstantPlayPreferredWaitSec() * 1000L;
        final List<String> prefAddons = libraryStore.getInstantPlayAddons();
        final List<String> prefLangs = libraryStore.getInstantPlayLanguages();

        showInstantPlayOverlay(
            title,
            "Finding stream · " + describeInstantPlayRules(),
            metaId, type, fallbackName, fallbackPoster, preview
        );

        safeStreamExec(() -> {
          try {
            String targetVideoId = (resumeVideoId != null && !resumeVideoId.isEmpty()) ? resumeVideoId : null;
            String targetEpisodeLabel = resumeEpisodeLabel;
            String targetNextVideoId = null;
            String targetImdbId = metaId.startsWith("tt") ? metaId
                : preview != null ? preview.optString("imdb_id", "") : "";
            String[] localEpIds = null;
            String[] localEpLabels = null;
            boolean[] localEpUnaired = null;
            Future<JSONObject> bgMetaFuture = null;

            // For series without a resume target, resolve episode list first
            if ("series".equals(type) && targetVideoId == null) {
                main.post(() -> {
                    if (gen == instantPlayGeneration && instantPlayStatusTv != null) {
                        instantPlayStatusTv.setText("Picking next episode…");
                    }
                });
                JSONObject meta = fetchBestMetaSyncForInstantPlay(metaId, type, gen);
                if (gen != instantPlayGeneration) return;
                if (meta == null) {
                    fallbackToDetailsFromInstantPlay(gen, "Couldn't load episodes — opening Details.", metaId, type, fallbackName, fallbackPoster, preview);
                    return;
                }
                String metaImdb = meta.optString("imdb_id", "");
                if (!metaImdb.isEmpty()) targetImdbId = metaImdb;
                JSONArray videos = meta.optJSONArray("videos");
                if (videos == null || videos.length() == 0) {
                    fallbackToDetailsFromInstantPlay(gen, "No episodes available — opening Details.", metaId, type, fallbackName, fallbackPoster, preview);
                    return;
                }
                List<JSONObject> eps = new ArrayList<>();
                for (int i = 0; i < videos.length(); i++) {
                    JSONObject o = videos.optJSONObject(i);
                    if (o == null) continue;
                    try {
                        if (!o.has("episode") && o.has("number")) o.put("episode", o.optInt("number"));
                        if (o.optString("id", "").isEmpty() && o.has("episode")) {
                            o.put("id", metaId + ":" + o.optInt("season", 1) + ":" + o.optInt("episode"));
                        }
                    } catch (Throwable ignored) {}
                    if (!o.optString("id", "").trim().isEmpty()) eps.add(o);
                }
                if (eps.isEmpty()) {
                    fallbackToDetailsFromInstantPlay(gen, "No playable episodes — opening Details.", metaId, type, fallbackName, fallbackPoster, preview);
                    return;
                }
                eps.sort((a, b) -> {
                    int sa = a.optInt("season", 1);
                    int sb = b.optInt("season", 1);
                    if (sa != sb) return Integer.compare(sa, sb);
                    return Integer.compare(a.optInt("episode", 0), b.optInt("episode", 0));
                });
                localEpIds = new String[eps.size()];
                localEpLabels = new String[eps.size()];
                localEpUnaired = new boolean[eps.size()];
                String today = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(new java.util.Date());
                int resumedIdx = -1;
                long resumedAt = 0L;
                int firstRegularAiredIdx = -1;
                int firstRegularAiredUnwatchedIdx = -1;
                int firstRegularIdx = -1;
                int firstRegularUnwatchedIdx = -1;
                int firstAiredUnwatchedIdx = -1;
                int firstUnwatchedIdx = -1;
                for (int i = 0; i < eps.size(); i++) {
                    JSONObject ep = eps.get(i);
                    int sNum = ep.optInt("season", 1);
                    int eNum = ep.optInt("episode", i + 1);
                    String eid = ep.optString("id", "");
                    localEpIds[i] = eid;
                    String released = ep.optString("released", "");
                    boolean unaired = released.length() >= 10 && released.substring(0, 10).compareTo(today) > 0;
                    localEpUnaired[i] = unaired;
                    localEpLabels[i] = "S" + sNum + "E" + eNum + " · " + ep.optString("title", "Episode " + eNum);
                    if (sNum > 0 && firstRegularIdx < 0) firstRegularIdx = i;
                    if (sNum > 0 && !unaired && firstRegularAiredIdx < 0) firstRegularAiredIdx = i;
                    if (!eid.isEmpty()) {
                        boolean watched = libraryStore.isWatched(eid);
                        long at = libraryStore.getProgressUpdatedAt(eid);
                        if (!watched && !unaired && at > resumedAt) { resumedIdx = i; resumedAt = at; }
                        if (!watched && firstUnwatchedIdx < 0) firstUnwatchedIdx = i;
                        if (!watched && !unaired && firstAiredUnwatchedIdx < 0) firstAiredUnwatchedIdx = i;
                        if (sNum > 0 && !watched && firstRegularUnwatchedIdx < 0) firstRegularUnwatchedIdx = i;
                        if (sNum > 0 && !watched && !unaired && firstRegularAiredUnwatchedIdx < 0) firstRegularAiredUnwatchedIdx = i;
                    }
                }
                int pickIdx = resumedIdx >= 0 ? resumedIdx
                    : (firstRegularAiredUnwatchedIdx >= 0 ? firstRegularAiredUnwatchedIdx
                    : (firstRegularAiredIdx >= 0 ? firstRegularAiredIdx
                    : (firstAiredUnwatchedIdx >= 0 ? firstAiredUnwatchedIdx
                    : (firstRegularUnwatchedIdx >= 0 ? firstRegularUnwatchedIdx
                    : (firstRegularIdx >= 0 ? firstRegularIdx
                    : (firstUnwatchedIdx >= 0 ? firstUnwatchedIdx : 0))))));
                targetVideoId = localEpIds[pickIdx];
                targetEpisodeLabel = localEpLabels[pickIdx];
                if (pickIdx + 1 < localEpIds.length) targetNextVideoId = localEpIds[pickIdx + 1];
            } else if ("series".equals(type) && targetVideoId != null && !tapExecutor.isShutdown()) {
                // Fetch series metadata in parallel so Skip Intro, Next Episode, and Episodes switcher work on resume
                try {
                    bgMetaFuture = tapExecutor.submit(() -> fetchBestMetaSyncForInstantPlay(metaId, type, gen));
                    synchronized (activeInstantPlayFutures) {
                        activeInstantPlayFutures.add(bgMetaFuture);
                    }
                } catch (Throwable ignored) {}
            } else if (targetVideoId == null) {
                targetVideoId = metaId;
            }

            if (targetVideoId == null || targetVideoId.isEmpty()) {
                if (bgMetaFuture != null) {
                    try { bgMetaFuture.cancel(true); } catch (Throwable ignored) {}
                    synchronized (activeInstantPlayFutures) { activeInstantPlayFutures.remove(bgMetaFuture); }
                }
                fallbackToDetailsFromInstantPlay(gen, "No playable ID — opening Details.", metaId, type, fallbackName, fallbackPoster, preview);
                return;
            }

            final List<LoadedAddon> lookup = addonsForLookup();
            if (targetImdbId.isEmpty() && !targetVideoId.startsWith("tt")) {
                JSONObject meta = fetchBestMetaSyncForInstantPlay(metaId, type, gen);
                if (meta != null) targetImdbId = meta.optString("imdb_id", "");
                if (gen != instantPlayGeneration) return;
            }
            final String imdbVideo = StremioClient.imdbVideoId(targetImdbId, type, targetVideoId, targetEpisodeLabel);
            List<LoadedAddon> streamAddons = new ArrayList<>();
            for (LoadedAddon addon : lookup) {
                if (!addonStore.isEnabled(addon.manifestUrl)) continue;
                if (!StremioClient.supportsResource(addon.manifest, "stream", type, targetVideoId)
                        && (imdbVideo == null
                        || !StremioClient.supportsResource(addon.manifest, "stream", type, imdbVideo))) continue;
                streamAddons.add(addon);
            }
            if (streamAddons.isEmpty()) {
                if (bgMetaFuture != null) {
                    try { bgMetaFuture.cancel(true); } catch (Throwable ignored) {}
                    synchronized (activeInstantPlayFutures) { activeInstantPlayFutures.remove(bgMetaFuture); }
                }
                fallbackToDetailsFromInstantPlay(
                    gen, "No stream addons match this title — opening Details.",
                    metaId, type, fallbackName, fallbackPoster, preview
                );
                return;
            }
            if (!prefAddons.isEmpty()) {
                streamAddons.sort((a, b) -> Integer.compare(
                    instantPlayAddonPriority(a.name, prefAddons),
                    instantPlayAddonPriority(b.name, prefAddons)
                ));
            }
            int top = Integer.MAX_VALUE;
            for (LoadedAddon addon : streamAddons) {
                top = Math.min(top, instantPlayAddonPriority(addon.name, prefAddons));
            }
            final int topPriority = top;
            int remainingTopAddons = 0;
            if (!prefAddons.isEmpty() && topPriority != Integer.MAX_VALUE) {
                for (LoadedAddon addon : streamAddons) {
                    if (instantPlayAddonPriority(addon.name, prefAddons) == topPriority) remainingTopAddons++;
                }
            }

            final String fVideoId = targetVideoId;
            final String fInitEpLabel = targetEpisodeLabel;

            main.post(() -> {
                if (gen == instantPlayGeneration && instantPlayStatusTv != null) {
                    String what = (fInitEpLabel != null && !fInitEpLabel.isEmpty()) ? fInitEpLabel + " · " : "";
                    instantPlayStatusTv.setText(what + "Searching " + streamAddons.size() + " addon" + (streamAddons.size() == 1 ? "" : "s") + "…");
                }
            });

            CompletionService<AddonStreamResult> ecs = new ExecutorCompletionService<>(streamFanoutPool);
            List<Future<AddonStreamResult>> futures = new ArrayList<>();
            for (LoadedAddon addon : streamAddons) {
                final String aName = addon.name;
                final String aUrl = addon.manifestUrl;
                final String askId = StremioClient.supportsResource(addon.manifest, "stream", type, fVideoId)
                    ? fVideoId : imdbVideo;
                final boolean takesImdb = imdbVideo != null && !imdbVideo.equals(askId)
                    && StremioClient.supportsResource(addon.manifest, "stream", type, imdbVideo);
                Future<AddonStreamResult> f = ecs.submit(() -> {
                    StremioClient.Result<StremioClient.StreamBatch> res =
                        client.fetchHttpStreamsWithRetry(aUrl, aName, type, askId);
                    if (takesImdb && res.data != null && res.data.httpStreams.isEmpty()) {
                        StremioClient.Result<StremioClient.StreamBatch> again =
                            client.fetchHttpStreams(aUrl, aName, type, imdbVideo);
                        if (again.data != null && !again.data.httpStreams.isEmpty()) res = again;
                    }
                    return new AddonStreamResult(aName, res);
                });
                futures.add(f);
                synchronized (activeInstantPlayFutures) {
                    activeInstantPlayFutures.add(f);
                }
            }

            List<StremioClient.StreamCandidate> matched = new ArrayList<>();
            int totalFound = 0;
            int addonErrorCount = 0;
            // Slow scrapers need as long here as on the details page
            long hardDeadline = System.currentTimeMillis() + searchLimitMs;
            long firstMatchAt = 0L;

            for (int i = 0; i < futures.size(); i++) {
                if (gen != instantPlayGeneration) break;
                long waitUntil = hardDeadline;
                if (firstMatchAt > 0L) {
                    // Give the preferred addon a fair chance before settling for another one
                    long grace = remainingTopAddons > 0 ? preferredWaitMs
                        : (prefAddons.isEmpty() && prefLangs.isEmpty() ? 1200L : 2500L);
                    waitUntil = Math.min(hardDeadline, firstMatchAt + grace);
                }
                long rem = waitUntil - System.currentTimeMillis();
                if (rem <= 0L) break;
                try {
                    Future<AddonStreamResult> done = ecs.poll(Math.max(60L, rem), TimeUnit.MILLISECONDS);
                    if (done == null) break;
                    AddonStreamResult wrapped = done.get();
                    if (wrapped != null) {
                        if (!prefAddons.isEmpty() && instantPlayAddonPriority(wrapped.addonName, prefAddons) == topPriority) {
                            remainingTopAddons = Math.max(0, remainingTopAddons - 1);
                        }
                        if (wrapped.result != null && wrapped.result.data != null) {
                            for (StremioClient.StreamCandidate sc : wrapped.result.data.httpStreams) {
                                totalFound++;
                                if (rules.accepts(sc)) {
                                    matched.add(sc);
                                }
                            }
                        } else if (wrapped.result != null && wrapped.result.error != null) {
                            addonErrorCount++;
                        }
                    }
                    if (!matched.isEmpty()) {
                        if (firstMatchAt == 0L) firstMatchAt = System.currentTimeMillis();
                        boolean hasTopAddonMatch = false;
                        if (!prefAddons.isEmpty() && remainingTopAddons == 0) {
                            for (StremioClient.StreamCandidate sc : matched) {
                                if (instantPlayAddonPriority(sc.addonName, prefAddons) == topPriority) {
                                    hasTopAddonMatch = true;
                                    break;
                                }
                            }
                        }
                        // The preferred addon has answered with a match: nothing better is coming
                        if (hasTopAddonMatch) break;
                    }
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (Throwable ignored) {
                    addonErrorCount++;
                }
            }

            for (Future<?> f : futures) {
                try { f.cancel(true); } catch (Throwable ignored) {}
            }
            synchronized (activeInstantPlayFutures) {
                activeInstantPlayFutures.removeAll(futures);
            }
            if (gen != instantPlayGeneration) {
                if (bgMetaFuture != null) {
                    try { bgMetaFuture.cancel(true); } catch (Throwable ignored) {}
                    synchronized (activeInstantPlayFutures) { activeInstantPlayFutures.remove(bgMetaFuture); }
                }
                return;
            }

            if (matched.isEmpty()) {
                if (bgMetaFuture != null) {
                    try { bgMetaFuture.cancel(true); } catch (Throwable ignored) {}
                    synchronized (activeInstantPlayFutures) { activeInstantPlayFutures.remove(bgMetaFuture); }
                }
                String reason = totalFound > 0
                    ? "No source passed your filters (" + rules.rejections() + "). Pick one below."
                    : (addonErrorCount > 0
                        ? "Stream lookup failed — opening Details."
                        : "No direct streams found — opening Details.");
                fallbackToDetailsFromInstantPlay(gen, reason, metaId, type, fallbackName, fallbackPoster, preview, fVideoId);
                return;
            }

            // Finish attaching parallel series metadata if resuming from Continue Watching
            if (bgMetaFuture != null) {
                try {
                    JSONObject meta = bgMetaFuture.get(1500L, TimeUnit.MILLISECONDS);
                    if (meta != null) {
                        String metaImdb = meta.optString("imdb_id", "");
                        if (!metaImdb.isEmpty()) targetImdbId = metaImdb;
                        JSONArray videos = meta.optJSONArray("videos");
                        if (videos != null && videos.length() > 0) {
                            List<JSONObject> eps = new ArrayList<>();
                            for (int i = 0; i < videos.length(); i++) {
                                JSONObject o = videos.optJSONObject(i);
                                if (o == null) continue;
                                try {
                                    if (!o.has("episode") && o.has("number")) o.put("episode", o.optInt("number"));
                                    if (o.optString("id", "").isEmpty() && o.has("episode")) {
                                        o.put("id", metaId + ":" + o.optInt("season", 1) + ":" + o.optInt("episode"));
                                    }
                                } catch (Throwable ignored) {}
                                if (!o.optString("id", "").trim().isEmpty()) eps.add(o);
                            }
                            eps.sort((a, b) -> {
                                int sa = a.optInt("season", 1);
                                int sb = b.optInt("season", 1);
                                if (sa != sb) return Integer.compare(sa, sb);
                                return Integer.compare(a.optInt("episode", 0), b.optInt("episode", 0));
                            });
                            if (!eps.isEmpty()) {
                                localEpIds = new String[eps.size()];
                                localEpLabels = new String[eps.size()];
                                localEpUnaired = new boolean[eps.size()];
                                String today = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(new java.util.Date());
                                int matchIdx = -1;
                                for (int i = 0; i < eps.size(); i++) {
                                    JSONObject ep = eps.get(i);
                                    int sNum = ep.optInt("season", 1);
                                    int eNum = ep.optInt("episode", i + 1);
                                    String eid = ep.optString("id", "");
                                    localEpIds[i] = eid;
                                    String released = ep.optString("released", "");
                                    localEpUnaired[i] = released.length() >= 10 && released.substring(0, 10).compareTo(today) > 0;
                                    localEpLabels[i] = "S" + sNum + "E" + eNum + " · " + ep.optString("title", "Episode " + eNum);
                                    if (targetVideoId.equals(eid)) matchIdx = i;
                                }
                                if (matchIdx >= 0) {
                                    if (targetEpisodeLabel == null || targetEpisodeLabel.isEmpty()) {
                                        targetEpisodeLabel = localEpLabels[matchIdx];
                                    }
                                    if (matchIdx + 1 < localEpIds.length) {
                                        targetNextVideoId = localEpIds[matchIdx + 1];
                                    }
                                }
                            }
                        }
                    }
                } catch (Throwable ignored) {
                    try { bgMetaFuture.cancel(true); } catch (Throwable ignored2) {}
                } finally {
                    synchronized (activeInstantPlayFutures) {
                        activeInstantPlayFutures.remove(bgMetaFuture);
                    }
                }
            }
            if (gen != instantPlayGeneration) return;

            sortInstantPlayCandidates(matched, prefAddons, prefLangs, allowedQuals);
            final StremioClient.StreamCandidate winner = matched.get(0);
            final String fEpLabel = targetEpisodeLabel;
            final String fNextVid = targetNextVideoId;
            final String fImdbId = targetImdbId;
            final String[] fEpIds = localEpIds;
            final String[] fEpLabels = localEpLabels;
            final boolean[] fEpUnaired = localEpUnaired;
            main.post(() -> {
                if (gen != instantPlayGeneration || isFinishing() || isDestroyed()) return;
                dismissInstantPlayOverlay();
                try {
                    Intent intent = new Intent(this, YouTubeStyledPlayerActivity.class);
                    intent.putExtra("stream_url", winner.url);
                    if (winner.proxyHeadersJson != null && !winner.proxyHeadersJson.isEmpty()) {
                        intent.putExtra("proxy_headers", winner.proxyHeadersJson);
                    }
                    intent.putExtra("meta_id", metaId);
                    intent.putExtra("media_type", type);
                    if (fImdbId != null && !fImdbId.isEmpty()) intent.putExtra("imdb_id", fImdbId);
                    intent.putExtra("video_id", fVideoId);
                    intent.putExtra("title", title != null ? title : fallbackName);
                    intent.putExtra("poster", poster != null ? poster : fallbackPoster);
                    if (fEpLabel != null && !fEpLabel.isEmpty()) intent.putExtra("episode_label", fEpLabel);
                    if (fNextVid != null && !fNextVid.isEmpty()) intent.putExtra("next_video_id", fNextVid);
                    if ("series".equals(type) && fEpIds != null) {
                        intent.putExtra("episode_ids", fEpIds);
                        intent.putExtra("episode_labels", fEpLabels);
                        intent.putExtra("episode_unaired", fEpUnaired);
                    }
                    intent.putExtra("instant_play", true);
                    intent.putExtra("stream_addon", winner.addonName);
                    intent.putExtra("stream_quality", winner.quality);
                    startActivity(intent);
                } catch (Throwable t) {
                    fallbackToDetailsFromInstantPlay(
                        gen, "Couldn't launch player — opening Details.",
                        metaId, type, fallbackName, fallbackPoster, preview
                    );
                }
            });
          } catch (Throwable t) {
            fallbackToDetailsFromInstantPlay(
                gen, "Instant Play couldn't start — opening Details.",
                metaId, type, fallbackName, fallbackPoster, preview
            );
          }
        });
    }

    private JSONObject fetchBestMetaSyncForInstantPlay(String metaId, String type, int gen) {
        List<LoadedAddon> metaAddons = new ArrayList<>();
        for (LoadedAddon addon : addonsForLookup()) {
            if (!addonStore.isEnabled(addon.manifestUrl)) continue;
            if (!StremioClient.supportsResource(addon.manifest, "meta", type, metaId)) continue;
            metaAddons.add(addon);
        }
        if (metaAddons.isEmpty()) return null;

        List<Future<StremioClient.Result<JSONObject>>> futures = new ArrayList<>();
        CompletionService<StremioClient.Result<JSONObject>> ecs = new ExecutorCompletionService<>(tapFanoutPool);
        for (LoadedAddon addon : metaAddons) {
            Future<StremioClient.Result<JSONObject>> f =
                ecs.submit(() -> client.fetchMeta(addon.manifestUrl, type, metaId));
            futures.add(f);
            synchronized (activeInstantPlayFutures) {
                activeInstantPlayFutures.add(f);
            }
        }
        JSONObject meta = null;
        long deadline = System.currentTimeMillis() + 10_000L;
        for (int i = 0; i < futures.size(); i++) {
            if (gen != instantPlayGeneration) break;
            long rem = deadline - System.currentTimeMillis();
            if (rem <= 0L) break;
            try {
                Future<StremioClient.Result<JSONObject>> done = ecs.poll(Math.max(50L, rem), TimeUnit.MILLISECONDS);
                if (done == null) break;
                StremioClient.Result<JSONObject> res = done.get();
                if (res != null && res.data != null) {
                    JSONObject m = res.data.optJSONObject("meta");
                    if (m != null && hasVideos(m)) { meta = m; break; }
                    if (meta == null) meta = m;
                }
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                break;
            } catch (Throwable ignored) {}
        }
        for (Future<?> f : futures) {
            try { f.cancel(true); } catch (Throwable ignored) {}
        }
        synchronized (activeInstantPlayFutures) {
            activeInstantPlayFutures.removeAll(futures);
        }
        return meta;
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
        if (metaId.startsWith("tt")) st.imdbId = metaId;
        else if (preview != null) st.imdbId = preview.optString("imdb_id", "");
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
                Color.argb(132, 0, 0, 0),
                Color.argb(34, 0, 0, 0),
                Color.argb(122, bgR, bgG, bgB),
                Color.argb(222, bgR, bgG, bgB),
                bgColor
            }
        );
        scrim.setBackground(scrimGrad);
        hero.addView(scrim, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, heroH));

        // Floating back button
        TextView backBtn = label("←", 18, true, Color.WHITE);
        backBtn.setIncludeFontPadding(false);
        backBtn.setGravity(Gravity.CENTER);
        backBtn.setBackground(roundedBg(Color.argb(176, 12, 12, 16), 20, Color.argb(40, 255, 255, 255), 1));
        HostUiBridge.applyHostRipple(backBtn);
        backBtn.setOnClickListener(v -> closeDetailsPage());
        FrameLayout.LayoutParams backLp = new FrameLayout.LayoutParams(dp(40), dp(40), Gravity.TOP | Gravity.START);
        backLp.setMargins(dp(12), dp(12), 0, 0);
        hero.addView(backBtn, backLp);

        // Bottom-left title + metadata inside hero
        LinearLayout heroMeta = new LinearLayout(this);
        heroMeta.setOrientation(LinearLayout.VERTICAL);
        heroMeta.setPadding(dp(14), 0, dp(14), dp(8));

        TextView titleTv = label(st.title.isEmpty() ? "Untitled" : st.title, 22, true, textPrimary);
        titleTv.setLetterSpacing(-0.02f);
        titleTv.setMaxLines(2);
        titleTv.setEllipsize(TextUtils.TruncateAt.END);
        heroMeta.addView(titleTv);
        st.titleTv = titleTv;

        TextView metaTv = label(buildDetailsMetaLine(st), 12, false, textSecondary);
        metaTv.setFontFeatureSettings("tnum");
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

    private static final String OFFLINE_ADDON_NAME = "Offline / unreachable addon";

    /**
     * Addons that were unreachable at startup have no resources listed, so they would never be
     * asked for sources. Fetch their manifests again. Call from a background thread.
     */
    private List<LoadedAddon> addonsForLookup() {
        List<LoadedAddon> out = new ArrayList<>(addons);
        // Addons still loading at this moment must not be left out
        Set<String> known = new HashSet<>();
        for (LoadedAddon addon : out) known.add(addon.manifestUrl);
        for (String url : addonStore.getManifestUrls()) {
            if (known.contains(url) || !addonStore.isEnabled(url)) continue;
            JSONObject manifest = client.fetchManifest(url).data;
            if (manifest != null) out.add(new LoadedAddon(url, manifest));
        }
        List<LoadedAddon> offline = new ArrayList<>();
        List<Future<StremioClient.Result<JSONObject>>> pending = new ArrayList<>();
        for (LoadedAddon old : out) {
            if (!OFFLINE_ADDON_NAME.equals(old.name) || !addonStore.isEnabled(old.manifestUrl)) continue;
            try {
                pending.add(manifestPool.submit(() -> client.fetchManifest(old.manifestUrl)));
                offline.add(old);
            } catch (Throwable ignored) {}
        }
        for (int i = 0; i < offline.size(); i++) {
            LoadedAddon old = offline.get(i);
            JSONObject manifest = null;
            try {
                manifest = pending.get(i).get().data;
            } catch (Throwable ignored) {}
            if (manifest == null) continue;
            LoadedAddon fresh = new LoadedAddon(old.manifestUrl, manifest);
            out.set(out.indexOf(old), fresh);
            main.post(() -> {
                int at = addons.indexOf(old);
                if (at >= 0) addons.set(at, fresh);
            });
        }
        return out;
    }

    private void startDetailsMetaLoad(DetailsPageState st, int gen) {
        st.metaLoading = true;
        safeTapExec(() -> {
            List<LoadedAddon> metaAddons = new ArrayList<>();
            for (LoadedAddon addon : addonsForLookup()) {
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
            long soft = System.currentTimeMillis() + 2500L;
            long hard = System.currentTimeMillis() + 22000L;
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
                    Future<StremioClient.Result<JSONObject>> done = ecs.poll(Math.min(250L, rem), TimeUnit.MILLISECONDS);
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
                    String metaImdbId = finalMeta.optString("imdb_id", finalMeta.optString("imdbId", ""));
                    if (!metaImdbId.isEmpty()) st.imdbId = metaImdbId;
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
                    if (st.selectedVideoId == null && finalMeta == null) {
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
        long resumedAt = 0L;
        int firstUnwatchedIdx = -1;
        String today = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(new java.util.Date());
        episodeUnaired = new boolean[st.sortedEpisodes.size()];
        int firstRegularIdx = -1;
        int firstRegularUnwatchedIdx = -1;
        for (int i = 0; i < st.sortedEpisodes.size(); i++) {
            JSONObject ep = st.sortedEpisodes.get(i);
            int sNum = ep.optInt("season", 1);
            int eNum = ep.optInt("episode", i + 1);
            String eid = ep.optString("id", "");
            episodeIds[i] = eid;
            String released = ep.optString("released", "");
            episodeUnaired[i] = released.length() >= 10 && released.substring(0, 10).compareTo(today) > 0;
            episodeLabels[i] = "S" + sNum + "E" + eNum + " · " + ep.optString("title", "Episode " + eNum);
            if (sNum > 0 && firstRegularIdx < 0) firstRegularIdx = i;
            if (!eid.isEmpty()) {
                boolean watched = libraryStore.isWatched(eid);
                long at = libraryStore.getProgressUpdatedAt(eid);
                if (!watched && at > resumedAt) {
                    resumedIdx = i;
                    resumedAt = at;
                }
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
            for (int i = 0; st.preferredVideoId != null && i < st.sortedEpisodes.size(); i++) {
                if (st.preferredVideoId.equals(st.sortedEpisodes.get(i).optString("id", ""))) pickIdx = i;
            }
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
        st.addonReport.clear();
        st.externals.clear();
        renderDetailsSources(st);

        safeStreamExec(() -> {
            List<LoadedAddon> streamAddons = new ArrayList<>();
            final String imdbVideo = StremioClient.imdbVideoId(st.imdbId, st.type, videoId, st.selectedEpisodeLabel);
            for (LoadedAddon addon : addonsForLookup()) {
                if (!addonStore.isEnabled(addon.manifestUrl)) continue;
                if (!StremioClient.supportsResource(addon.manifest, "stream", st.type, videoId)
                        && (imdbVideo == null
                        || !StremioClient.supportsResource(addon.manifest, "stream", st.type, imdbVideo))) continue;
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
                for (LoadedAddon addon : streamAddons) st.addonReport.put(addon.name, "waiting…");
                renderDetailsSources(st);
            });

            CompletionService<AddonStreamResult> ecs =
                new ExecutorCompletionService<>(streamFanoutPool);
            List<Future<AddonStreamResult>> futures = new ArrayList<>();
            try {
                for (LoadedAddon addon : streamAddons) {
                    final String aName = addon.name;
                    final String aUrl = addon.manifestUrl;
                    final boolean takesImdb = imdbVideo != null
                        && StremioClient.supportsResource(addon.manifest, "stream", st.type, imdbVideo);
                    final String askId = StremioClient.supportsResource(addon.manifest, "stream", st.type, videoId)
                        ? videoId : imdbVideo;
                    Future<AddonStreamResult> f = ecs.submit(() -> {
                        StremioClient.Result<StremioClient.StreamBatch> res =
                            client.fetchHttpStreamsWithRetry(aUrl, aName, st.type, askId);
                        if (takesImdb && !imdbVideo.equals(askId) && res != null && res.data != null
                                && res.data.httpStreams.isEmpty() && streamGen == st.streamRequestGen) {
                            StremioClient.Result<StremioClient.StreamBatch> again =
                                client.fetchHttpStreams(aUrl, aName, st.type, imdbVideo);
                            if (again.data != null && !again.data.httpStreams.isEmpty()) res = again;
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
            long deadline = System.currentTimeMillis() + 75000L;

            while (doneCount < futures.size()) {
                if (gen != detailsGeneration || streamGen != st.streamRequestGen) break;
                long rem = deadline - System.currentTimeMillis();
                if (rem <= 0L) {
                    hitDeadline = true;
                    break;
                }
                try {
                    Future<AddonStreamResult> done = ecs.poll(Math.min(250L, Math.max(80L, rem)), TimeUnit.MILLISECONDS);
                    if (done == null) {
                        continue;
                    }
                    doneCount++;
                    AddonStreamResult wrapped = done.get();
                    String addonName = wrapped != null ? wrapped.addonName : "Addon";
                    StremioClient.Result<StremioClient.StreamBatch> res = wrapped != null ? wrapped.result : null;
                    if (res != null) {
                        final String outcome = res.error != null ? res.error
                            : res.data == null || (res.data.httpStreams.isEmpty() && res.data.externalStreams.isEmpty())
                                ? "no direct streams"
                            : res.data.externalStreams.isEmpty() ? String.valueOf(res.data.httpStreams.size())
                            : res.data.httpStreams.size() + " + " + res.data.externalStreams.size() + " web";
                        main.post(() -> {
                            if (gen != detailsGeneration || streamGen != st.streamRequestGen) return;
                            st.addonReport.put(addonName, outcome);
                        });
                    }
                    if (res != null && res.error != null) {
                        errs.add(addonName + ": " + res.error);
                    } else if (res != null && res.data != null) {
                        final List<StremioClient.StreamCandidate> web = res.data.externalStreams;
                        if (!web.isEmpty()) main.post(() -> {
                            if (gen != detailsGeneration || streamGen != st.streamRequestGen) return;
                            st.externals.addAll(web);
                        });
                        skippedTotal += res.data.skippedNonHttp;
                        skippedTorrentsTotal += res.data.skippedTorrents;
                        skippedExternalTotal += res.data.skippedExternal;
                        for (StremioClient.StreamCandidate sc : res.data.httpStreams) {
                            // Merge only true repeats: same addon, link, headers, name and size
                            if (sc != null && sc.url != null && seenUrls.add(sc.addonName + '\n' + sc.url + '\n'
                                    + sc.proxyHeadersJson + '\n' + sc.title + '\n' + sc.sizeBytes)) {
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
                for (java.util.Map.Entry<String, String> e : st.addonReport.entrySet()) {
                    if ("waiting…".equals(e.getValue())) e.setValue("no reply in time");
                }
                st.streamsLoading = false;
                renderDetailsSources(st);
                finishPullToRefresh();
            });
        });
    }

    private boolean isTransientStreamError(String err) {
        if (err == null) return false;
        String lower = err.toLowerCase(java.util.Locale.US);
        return lower.contains("unreachable") || lower.contains("http 5"); // a timeout has already waited long enough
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
            } else if (!st.externals.isEmpty()) {
                status = st.externals.size() + (st.externals.size() == 1 ? " web link" : " web links");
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
        if (st.streams.isEmpty() && st.externals.isEmpty()) {
            LinearLayout emptyBox = new LinearLayout(this);
            emptyBox.setOrientation(LinearLayout.VERTICAL);
            emptyBox.setBackground(roundedBg(surfaceColor, 12, dividerColor, 1));
            emptyBox.setPadding(dp(14), dp(14), dp(14), dp(14));

            if (st.streamsLoading || ("series".equals(st.type) && st.metaLoading)) {
                emptyBox.addView(label("Finding playable sources…", 13, true, textPrimary));
                String progressMsg = "Querying your enabled addons for direct HTTP streams.";
                if (!st.addonReport.isEmpty()) {
                    StringBuilder liveReport = new StringBuilder();
                    for (java.util.Map.Entry<String, String> e : st.addonReport.entrySet()) {
                        if (liveReport.length() > 0) liveReport.append('\n');
                        liveReport.append(e.getKey()).append(": ").append(e.getValue());
                    }
                    progressMsg = liveReport.toString();
                }
                TextView sub = label(progressMsg, 11, false, textSecondary);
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
                    StremioClient.clearStreamCache();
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
        for (StremioClient.StreamCandidate sc : st.externals) {
            String flt = st.activeStreamFilter;
            if (!"All".equals(flt) && !flt.equals(sc.quality) && !flt.equals(sc.addonName)) continue;
            shown++;
            TextView web = label("↗ " + sc.addonName + " · " + sc.title + "\nOpens in browser", 12, false, textPrimary);
            web.setPadding(dp(4), dp(11), dp(4), dp(11));
            HostUiBridge.applyBoundedRipple(web);
            web.setOnClickListener(v -> ExternalLinks.open(this, sc.url));
            st.sourcesListWrap.addView(web);
            st.sourcesListWrap.addView(divider());
        }
        if (shown == 0) {
            TextView noMatch = label("No streams match this filter.", 12, false, textSecondary);
            noMatch.setPadding(0, dp(8), 0, dp(10));
            st.sourcesListWrap.addView(noMatch);
        } else {
            if (st.addonReport.size() > 1) {
                StringBuilder report = new StringBuilder();
                for (java.util.Map.Entry<String, String> e : st.addonReport.entrySet()) {
                    if (report.length() > 0) report.append('\n');
                    report.append(e.getKey()).append(": ").append(e.getValue());
                }
                TextView reportTv = label(report.toString(), 11, false, textSecondary);
                reportTv.setPadding(dp(4), dp(8), dp(4), dp(4));
                st.sourcesListWrap.addView(reportTv);
                Button again = outlineButton("Reload sources");
                again.setOnClickListener(v -> {
                    StremioClient.clearStreamCache();
                    startDetailsStreamLoad(st, detailsGeneration);
                });
                LinearLayout.LayoutParams againLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, dp(34));
                againLp.setMargins(0, dp(4), 0, dp(6));
                st.sourcesListWrap.addView(again, againLp);
            }
            TextView hint = label("Tap to play · Long-press to download or copy link", 11, false, textSecondary);
            hint.setGravity(Gravity.CENTER);
            hint.setPadding(0, dp(2), 0, dp(8));
            st.sourcesListWrap.addView(hint);
        }
    }

    private View buildNuvioStreamCard(DetailsPageState st, StremioClient.StreamCandidate sc) {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(dp(4), dp(11), dp(4), dp(11));
        row.setMinimumHeight(dp(54));
        HostUiBridge.applyBoundedRipple(row);

        // Top line: bold accent quality + addon name on left, quiet tabular size/tags on right
        LinearLayout topLine = new LinearLayout(this);
        topLine.setOrientation(LinearLayout.HORIZONTAL);
        topLine.setGravity(Gravity.CENTER_VERTICAL);

        String qText = (sc.quality != null && !sc.quality.isEmpty()) ? sc.quality : "Auto";
        TextView qTv = label(qText, 12, true, accentColor);
        qTv.setFontFeatureSettings("tnum");
        qTv.setIncludeFontPadding(false);
        qTv.setSingleLine(true);
        qTv.setPadding(0, 0, dp(6), 0);
        topLine.addView(qTv);

        TextView addonTv = label(sc.addonName != null ? sc.addonName : "", 13, true, textPrimary);
        addonTv.setIncludeFontPadding(false);
        addonTv.setSingleLine(true);
        addonTv.setEllipsize(TextUtils.TruncateAt.END);
        topLine.addView(addonTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        String sz = sc.formattedSize();
        StringBuilder rightMeta = new StringBuilder();
        if (!sz.isEmpty()) rightMeta.append(sz);
        if (sc.tags != null && !sc.tags.isEmpty()) {
            if (rightMeta.length() > 0) rightMeta.append(" · ");
            rightMeta.append(sc.tags);
        }
        if (rightMeta.length() > 0) {
            TextView metaTv = label(rightMeta.toString(), 11, false, textSecondary);
            metaTv.setFontFeatureSettings("tnum");
            metaTv.setIncludeFontPadding(false);
            metaTv.setSingleLine(true);
            metaTv.setPadding(dp(8), 0, 0, 0);
            topLine.addView(metaTv);
        }
        row.addView(topLine);

        if (sc.title != null && !sc.title.isEmpty()) {
            TextView subTv = label(sc.title, 11, false, textSecondary);
            subTv.setMaxLines(2);
            subTv.setEllipsize(TextUtils.TruncateAt.END);
            subTv.setPadding(0, dp(3), 0, 0);
            row.addView(subTv);
        }

        row.setOnClickListener(v -> launchStreamPlayer(st, sc));
        row.setLongClickable(true);
        row.setOnLongClickListener(v -> {
            showStreamActionDialog(st.title, st.selectedEpisodeLabel, sc);
            return true;
        });

        wrap.addView(row);
        wrap.addView(divider());
        return wrap;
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
        intent.putExtra("imdb_id", st.imdbId);
        intent.putExtra("video_id", vid);
        intent.putExtra("title", st.title);
        intent.putExtra("poster", st.poster);
        if (st.selectedEpisodeLabel != null) intent.putExtra("episode_label", st.selectedEpisodeLabel);
        if (st.selectedNextVideoId != null) intent.putExtra("next_video_id", st.selectedNextVideoId);
        if ("series".equals(st.type) && episodeIds != null) {
            intent.putExtra("episode_ids", episodeIds);
            intent.putExtra("episode_labels", episodeLabels);
            intent.putExtra("episode_unaired", episodeUnaired);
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
        String urlExt = detectVideoExtensionFromUrl(url);
        if (urlExt != null) {
            enqueueDownload(dm, sc, url, title, episodeLabel, urlExt);
            return;
        }
        Toast.makeText(this, "Checking file type…", Toast.LENGTH_SHORT).show();
        executor.execute(() -> {
            String detectedExt = probeVideoExtension(url, sc.proxyHeadersJson);
            if (detectedExt == null) detectedExt = detectVideoExtensionFromText(sc.title);
            final String finalExt = detectedExt != null ? detectedExt : ".mp4";
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                enqueueDownload(dm, sc, url, title, episodeLabel, finalExt);
            });
        });
    }

    private void enqueueDownload(
        DownloadManager dm,
        StremioClient.StreamCandidate sc,
        String url,
        String title,
        String episodeLabel,
        String resolvedExt
    ) {
        try {
            String fileName = buildDownloadFileName(title, episodeLabel, sc.quality, url, resolvedExt);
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

    private static String detectVideoExtensionFromUrl(String url) {
        if (url == null || url.isEmpty()) return null;
        try {
            Uri uri = Uri.parse(url);
            String path = uri.getPath();
            String fromPath = detectVideoExtensionFromPath(path);
            if (fromPath != null) return fromPath;
            for (String key : new String[]{"filename", "file", "name", "ext"}) {
                String val = uri.getQueryParameter(key);
                String fromParam = detectVideoExtensionFromPath(val);
                if (fromParam != null) return fromParam;
                if (val != null) {
                    String lv = val.trim().toLowerCase(java.util.Locale.US);
                    if (!lv.startsWith(".")) lv = "." + lv;
                    if (isKnownVideoExt(lv)) return lv;
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static String detectVideoExtensionFromPath(String raw) {
        if (raw == null || raw.isEmpty()) return null;
        String lp = raw.toLowerCase(java.util.Locale.US);
        int q = lp.indexOf('?');
        if (q >= 0) lp = lp.substring(0, q);
        for (String candidate : new String[]{".mkv", ".mp4", ".webm", ".avi", ".mov", ".ts"}) {
            if (lp.endsWith(candidate)) return candidate;
        }
        return null;
    }

    private static boolean isKnownVideoExt(String ext) {
        return ".mkv".equals(ext) || ".mp4".equals(ext) || ".webm".equals(ext)
            || ".avi".equals(ext) || ".mov".equals(ext) || ".ts".equals(ext);
    }

    private static String detectVideoExtensionFromText(String text) {
        if (text == null || text.isEmpty()) return null;
        java.util.regex.Matcher m = java.util.regex.Pattern
            .compile("\\.(mkv|mp4|webm|avi|mov|ts)(?![A-Za-z0-9])", java.util.regex.Pattern.CASE_INSENSITIVE)
            .matcher(text);
        if (m.find()) return "." + m.group(1).toLowerCase(java.util.Locale.US);
        return null;
    }

    private static String probeVideoExtension(String url, String proxyHeadersJson) {
        if (url == null || (!url.startsWith("https://") && !url.startsWith("http://"))) return null;
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setRequestMethod("HEAD");
            conn.setConnectTimeout(3000);
            conn.setReadTimeout(3000);
            conn.setInstanceFollowRedirects(false);
            if (proxyHeadersJson != null && !proxyHeadersJson.isEmpty()) {
                JSONObject headers = new JSONObject(proxyHeadersJson);
                Iterator<String> keys = headers.keys();
                while (keys.hasNext()) {
                    String k = keys.next();
                    if (k == null) continue;
                    String lk = k.trim().toLowerCase(java.util.Locale.US);
                    if (lk.isEmpty() || "host".equals(lk) || "content-length".equals(lk) || "connection".equals(lk)) {
                        continue;
                    }
                    String v = headers.optString(k, "");
                    if (!v.isEmpty()) conn.setRequestProperty(k.trim(), v);
                }
            }
            int code = conn.getResponseCode();
            if (code >= 200 && code < 300) {
                String disp = conn.getHeaderField("Content-Disposition");
                if (disp != null && !disp.isEmpty()) {
                    String fromDisp = detectVideoExtensionFromText(disp);
                    if (fromDisp != null) return fromDisp;
                }
                String ct = conn.getContentType();
                if (ct != null) {
                    String lct = ct.toLowerCase(java.util.Locale.US);
                    if (lct.contains("matroska") || lct.contains("mkv")) return ".mkv";
                    if (lct.contains("webm")) return ".webm";
                    if (lct.contains("quicktime")) return ".mov";
                    if (lct.contains("x-msvideo") || lct.contains("avi")) return ".avi";
                    if (lct.contains("mp2t")) return ".ts";
                    if (lct.contains("mp4")) return ".mp4";
                }
            }
        } catch (Throwable ignored) {
        } finally {
            if (conn != null) conn.disconnect();
        }
        return null;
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
        return buildDownloadFileName(title, episodeLabel, quality, url, null);
    }

    private static String buildDownloadFileName(
        String title,
        String episodeLabel,
        String quality,
        String url,
        String resolvedExt
    ) {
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

        String ext = (resolvedExt != null && isKnownVideoExt(resolvedExt))
            ? resolvedExt
            : detectVideoExtensionFromUrl(url);
        if (ext == null) ext = ".mp4";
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
                selected ? accentContainerColor : surfaceColor,
                materialMode ? 14 : 10,
                selected ? accentColor : (materialMode ? 0 : dividerColor),
                selected ? 1 : (materialMode ? 0 : 1)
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
        return posterCardFromMeta(m, fallbackType, fillWidth, progressPct, false, null, null);
    }

    private View posterCardFromMeta(
        JSONObject m, String fallbackType, boolean fillWidth, int progressPct,
        boolean fromContinueWatching, String resumeVideoId, String resumeEpisodeLabel
    ) {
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
        int posterRadiusDp = materialMode ? 14 : 10;
        frame.setBackground(roundedBg(surfaceColor, posterRadiusDp, 0, 0));
        ImageView img = new ImageView(this);
        img.setScaleType(ImageView.ScaleType.CENTER_CROP);
        frame.addView(img, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            fillWidth ? ViewGroup.LayoutParams.MATCH_PARENT : posterH
        ));
        PosterLoader.load(img, poster, fillWidth ? gridColW : dp(compact ? 96 : 112), dp(posterRadiusDp));

        if (progressPct > 0) {
            frame.setClipToOutline(true);
            View track = new View(this);
            track.setBackgroundColor(Color.argb(64, 255, 255, 255));
            frame.addView(track, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(3), Gravity.BOTTOM));
            LinearLayout fillWrap = new LinearLayout(this);
            fillWrap.setOrientation(LinearLayout.HORIZONTAL);
            View fill = new View(this);
            fill.setBackgroundColor(accentColor);
            fillWrap.addView(fill, new LinearLayout.LayoutParams(0, dp(3), progressPct));
            fillWrap.addView(new View(this), new LinearLayout.LayoutParams(0, dp(3), Math.max(0, 100 - progressPct)));
            frame.addView(fillWrap, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(3), Gravity.BOTTOM));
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
                    openCardTarget(id, type, name, poster, m, fromContinueWatching, resumeVideoId, resumeEpisodeLabel);
                }
            });
        } else {
            card.setOnClickListener(v -> openCardTarget(id, type, name, poster, m, fromContinueWatching, resumeVideoId, resumeEpisodeLabel));
            // Long press always opens the details page, even when a tap plays instantly
            card.setOnLongClickListener(v -> {
                openDetailsDialog(id, type, name, poster, m);
                return true;
            });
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
        final boolean wrapRows = options.length >= 5;
        final LinearLayout container = new LinearLayout(this);
        if (wrapRows) {
            container.setOrientation(LinearLayout.VERTICAL);
        } else {
            container.setOrientation(LinearLayout.HORIZONTAL);
            if (materialMode) {
                container.setBackground(roundedBg(surface2Color, 999, 0, 0));
            } else {
                container.setBackground(roundedBg(darkMode ? surface2Color : bgColor, 10, dividerColor, 1));
            }
            container.setPadding(dp(3), dp(3), dp(3), dp(3));
        }

        final TextView[] cells = new TextView[options.length];
        final String[] activeRef = {current};
        final int activeRadius = materialMode ? 999 : 8;
        final int inactiveBg = materialMode ? surface2Color : bgColor;

        Runnable applyStyles = () -> {
            for (int j = 0; j < cells.length; j++) {
                boolean nowActive = options[j][0].equals(activeRef[0]);
                cells[j].setTypeface(nowActive ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                cells[j].setTextColor(nowActive ? Color.WHITE : textPrimary);
                if (nowActive) {
                    cells[j].setBackground(roundedBg(accentColor, activeRadius, 0, 0));
                } else if (wrapRows) {
                    cells[j].setBackground(roundedBg(inactiveBg, activeRadius, materialMode ? 0 : dividerColor, materialMode ? 0 : 1));
                } else {
                    HostUiBridge.applyBoundedRipple(cells[j]);
                }
            }
        };

        LinearLayout currentRow = wrapRows ? null : container;
        for (int i = 0; i < options.length; i++) {
            if (wrapRows && (i == 0 || i == 3)) {
                currentRow = new LinearLayout(this);
                currentRow.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                );
                if (i > 0) rLp.topMargin = dp(6);
                container.addView(currentRow, rLp);
            }
            final String[] opt = options[i];
            TextView tv = new TextView(this);
            tv.setText(opt[1]);
            tv.setTextSize(12f);
            tv.setGravity(Gravity.CENTER);
            tv.setIncludeFontPadding(false);
            tv.setSingleLine(true);
            tv.setEllipsize(TextUtils.TruncateAt.END);
            tv.setPadding(dp(6), dp(9), dp(6), dp(9));
            tv.setClickable(true);
            cells[i] = tv;
            tv.setOnClickListener(v -> {
                if (opt[0].equals(activeRef[0])) return;
                activeRef[0] = opt[0];
                applyStyles.run();
                onSelect.onSelect(opt[0]);
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(36), 1f);
            if (wrapRows && i != 0 && i != 3) lp.leftMargin = dp(6);
            currentRow.addView(tv, lp);
        }
        applyStyles.run();
        return container;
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
        card.setBackground(roundedBg(surfaceColor, materialMode ? 20 : 14, materialMode ? 0 : dividerColor, materialMode ? 0 : 1));
        card.setPadding(dp(12), dp(12), dp(12), dp(12));
        return card;
    }

    private FrameLayout buildSwitch(boolean checked) {
        FrameLayout track = new FrameLayout(this);
        View thumb = new View(this);
        int thumbDp = materialMode ? 20 : 18;
        int marginDp = materialMode ? 4 : 3;
        FrameLayout.LayoutParams tLp = new FrameLayout.LayoutParams(dp(thumbDp), dp(thumbDp), Gravity.CENTER_VERTICAL | Gravity.START);
        tLp.setMargins(dp(marginDp), 0, dp(marginDp), 0);
        track.addView(thumb, tLp);
        setSwitchChecked(track, checked);
        return track;
    }

    private void setSwitchChecked(FrameLayout track, boolean checked) {
        if (track == null || track.getChildCount() == 0) return;
        track.setTag(checked);
        int offFill = materialMode ? surface2Color : (darkMode ? surface2Color : bgColor);
        int offStroke = materialMode ? 0 : 1;
        track.setBackground(roundedBg(
            checked ? accentColor : offFill,
            materialMode ? 14 : 13,
            checked ? 0 : dividerColor,
            checked ? 0 : offStroke
        ));
        View thumb = track.getChildAt(0);
        thumb.setBackground(roundedBg(checked ? Color.WHITE : textSecondary, materialMode ? 10 : 9, 0, 0));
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
        row.addView(sw, new LinearLayout.LayoutParams(dp(materialMode ? 46 : 44), dp(materialMode ? 28 : 26)));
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
        TextView tv = label(text, 13, true, textPrimary);
        tv.setLetterSpacing(-0.015f);
        tv.setPadding(dp(2), dp(16), 0, dp(7));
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
        b.setBackground(roundedBg(accentColor, materialMode ? 999 : 10, 0, 0));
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
        b.setBackground(roundedBg(surfaceColor, materialMode ? 999 : 10, materialMode ? 0 : dividerColor, materialMode ? 0 : 1));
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

    private View insetDivider(int startDp) {
        View v = new View(this);
        v.setBackgroundColor(dividerColor);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
        lp.setMargins(dp(startDp), 0, 0, 0);
        v.setLayoutParams(lp);
        return v;
    }

    private int qualityRank(String q) {
        if ("4K".equals(q)) return 5;
        if ("1080p".equals(q)) return 4;
        if ("720p".equals(q)) return 3;
        if ("576p".equals(q) || "480p".equals(q)) return 2;
        if ("360p".equals(q)) return 1;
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
