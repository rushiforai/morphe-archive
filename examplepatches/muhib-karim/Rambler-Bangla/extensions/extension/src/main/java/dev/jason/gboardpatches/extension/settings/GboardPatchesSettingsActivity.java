package dev.jason.gboardpatches.extension.settings;

import android.animation.*;
import android.annotation.SuppressLint;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.content.res.*;
import android.database.Cursor;
import android.graphics.*;
import android.graphics.drawable.*;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.*;
import android.provider.OpenableColumns;
import android.provider.Settings;
import android.speech.*;
import android.text.*;
import android.util.*;
import android.view.*;
import android.view.animation.*;
import android.view.inputmethod.*;
import android.widget.*;
import java.io.*;
import java.lang.ref.WeakReference;
import java.lang.reflect.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.*;

import dev.jason.gboardpatches.extension.BuildConfig;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.backuprestore.GboardExportFileNames;
import dev.jason.gboardpatches.extension.packagerename.GboardPackageIdentity;
import dev.jason.gboardpatches.extension.settings.keyboardpreview.GboardKeyboardPreviewController;
import dev.jason.gboardpatches.extension.settings.search.GboardSettingsSearchEngine;

public final class GboardPatchesSettingsActivity extends Activity implements GboardPatchesSettingsContract.Host {
    private static final String TAG = "GboardPatches";
    public static final String EXTRA_NAVIGATION_PATH = "dev.jason.gboardpatches.extension.extra.PATCHES_NAVIGATION_PATH";
    public static final String EXTRA_EXIT_ON_BACK = "dev.jason.gboardpatches.extension.extra.PATCHES_EXIT_ON_BACK";
    private static final String ENTER_PREF_HEADER_EXTRA = "ENTER_PREF_HEADER";
    private static final String GBOARD_SETTINGS_ACTIVITY_CLASS = "com.google.android.apps.inputmethod.latin.preference.SettingsActivity";
    private static final String SUPPORTED_DEVELOPER_OPTIONS_TARGET_VERSION = "18.5.4.993608717-release-arm64-v8a";
    private static final String LIVE_TRANSCRIBE_PACKAGE_NAME = "com.google.audio.hearing.visualization.accessibility.scribe";
    private static final String SPEECH_SERVICES_PACKAGE_NAME = "com.google.android.tts";
    private static final String SPEECH_SERVICES_RECOGNITION_SERVICE_CLASS_NAME = "com.google.android.apps.speech.tts.googletts.service.GoogleTTSRecognitionService";
    private static final String SPEECH_SERVICES_PLAY_STORE_URL = "https://play.google.com/store/apps/details?id=com.google.android.tts";
    private static final String LIVE_TRANSCRIBE_PLAY_STORE_URL = "https://play.google.com/store/apps/details?id=com.google.audio.hearing.visualization.accessibility.scribe";
    private static final String PLAY_STORE_PACKAGE_NAME = "com.android.vending";
    private static final long OFFLINE_SPEECH_LANGUAGE_QUERY_TIMEOUT_MS = 10_000L;
    private static final long RESTART_ICON_ROTATION_DURATION_MS = 700L, RESTART_DELAY_MS = 500L, RESTART_CRASH_RECOVERY_RESTORE_DELAY_MS = 2000L;
    private static final int REQUEST_CREATE_TEXT_DOCUMENT = 0x4742, REQUEST_OPEN_TEXT_DOCUMENT = 0x4743;
    private static final int REQUEST_OPEN_DOCUMENT_TREE = 0x4746, REQUEST_RUNTIME_PERMISSION = 0x4747;
    private static final int REQUEST_CREATE_BINARY_DOCUMENT = 0x4748, REQUEST_OPEN_BINARY_DOCUMENT = 0x4749;
    private static final int TOOLBAR_HEIGHT_DP = 56, TOOLBAR_SCROLLED_THRESHOLD_DP = 24, SEARCH_PILL_HEIGHT_DP = 44, SEARCH_PILL_GAP_DP = 4;
    private static final long TOOLBAR_SCROLL_TRANSITION_MS = 200L, SEARCH_MORPH_DURATION_MS = 320L, SEGMENT_PRESS_ANIMATION_MS = 180L;
    private static final float SEARCH_MORPH_FADE = 0.25f, DISABLED_CONTENT_ALPHA = 0.38f;
    private static final float PRESSED_ACCENT_FRACTION = 0.10f, RIPPLE_ACCENT_ALPHA = 0.08f, TOOLBAR_SCROLLED_ACCENT_FRACTION = 0.06f;
    private static final int SEARCH_HIGHLIGHT_TOP_MARGIN_DP = 96, SEARCH_HIGHLIGHT_ALPHA = 0x55;
    private static final long SEARCH_HIGHLIGHT_DELAY_MS = 350L, SEARCH_HIGHLIGHT_FADE_MS = 1400L;
    private static final int SEGMENT_OUTER_RADIUS_DP = 16, SEGMENT_INNER_RADIUS_DP = 2, SEGMENT_GAP_DP = 1;
    private static final int LARGE_TITLE_LONG_THRESHOLD = 14, NO_SCROLL_POSITION_REQUESTED = -1;
    private static final float LARGE_TITLE_SP = 28f, LARGE_TITLE_LONG_SP = 23f, ROW_TITLE_SP = 15.5f, ROW_SUMMARY_SP = 13f;
    private static final String TOOLBAR_TITLE_PATCHES = "Patches", DOCUMENT_TYPE_FALLBACK = "text/plain";
    private static final String ABOUT_AUTHOR_URL = "https://github.com/muhib-karim", ABOUT_PATCH_REPOSITORY_URL = "https://github.com/muhib-karim/Rambler-Bangla";
    private static final String DOCUMENT_PICKER_FAILED = "Unable to open file picker.", DOCUMENT_WRITE_FAILED = "Failed to export file.";
    private static final String DOCUMENT_READ_FAILED = "Failed to import file.", ACTION_UNAVAILABLE_FAILED = "This action is not available on this device.";
    private static final String STATE_NAVIGATION_PATH = "dev.jason.gboardpatches.extension.state.NAVIGATION_PATH";
    private static final String STATE_EXIT_ON_EMPTY_BACK_STACK = "dev.jason.gboardpatches.extension.state.EXIT_ON_EMPTY_BACK_STACK";
    private static final String STATE_PENDING_SAF_TOKEN = "dev.jason.gboardpatches.extension.state.PENDING_SAF_TOKEN";
    private static final Set<String> DETAILED_ROOT_FEATURE_CLASSES = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "dev.jason.gboardpatches.extension.keyboard.GboardWaveformAnimationSettingsFeature",
            "dev.jason.gboardpatches.extension.keyboard.GboardRamblerCustomInstructionsSettingsFeature",
            "dev.jason.gboardpatches.extension.keyboard.GboardAiVoiceSettingsGroupFeature",
            "dev.jason.gboardpatches.extension.languagemodels.GboardLanguageModelSettingsFeature",
            "dev.jason.gboardpatches.extension.keyboard.GboardKeyboardToolsSettingsGroupFeature",
            "dev.jason.gboardpatches.extension.keyboard.GboardAtMentionSettingsFeature",
            "dev.jason.gboardpatches.extension.swiftkey.GboardSwiftKeySettingsFeature",
            "dev.jason.gboardpatches.extension.lanftp.settings.GboardLanFtpSettingsFeature",
            "dev.jason.gboardpatches.extension.settingshomepage.GboardSettingsHomepageSettingsFeature",
            "dev.jason.gboardpatches.extension.keyboard.GboardLauncherIconSettingsFeature",
            "dev.jason.gboardpatches.extension.backuprestore.GboardBackupRestoreSettingsFeature",
            "dev.jason.gboardpatches.extension.developeroptions.GboardDeveloperOptionsSettingsFeature")));
    private static final int MAX_PENDING_SAF_OPERATIONS = 8, MAX_TEXT_DOCUMENT_BYTES = 16 * 1024 * 1024;
    private static final Map<String, PendingSafOperation> PENDING_SAF_OPERATIONS = new LinkedHashMap<>();
    private static volatile WeakReference<GboardPatchesSettingsActivity> activeInstanceRef = new WeakReference<>(null);

    private Palette palette;
    private LinearLayout toolbarView, toolbarActionsView, toolbarLeadingRow, searchPill, panelContainer, contentColumn, screenActionContainer;
    private TextView toolbarTitleView, restartBadgeView, headerBadgeView, headerTitleView, headerSummaryView;
    private View restartButton, searchHighlightTarget, headerCardView;
    private FrameLayout toolbarSearchArea;
    private ImageView searchToggleButton, searchClearButton;
    private EditText searchField;
    private ScrollView contentScrollView;
    private GboardKeyboardPreviewController keyboardPreviewController;
    private List<GboardPatchesSettingsContract.Feature> features;
    private final GboardPatchesSettingsOrchestrator<GboardPatchesSettingsContract.Feature, GboardPatchesSettingsContract.Intent> settingsOrchestrator = new GboardPatchesSettingsOrchestrator<>();
    private final GboardPatchesSettingsScrollState scrollState = new GboardPatchesSettingsScrollState();
    private final Set<Dialog> openDialogs = new LinkedHashSet<>();
    private final SearchResultsList searchResults = new SearchResultsList();
    private final Handler screenRefreshHandler = new Handler(Looper.getMainLooper());
    private final Runnable screenRefreshRunnable = this::refresh, deferredRenderRunnable = this::initializeFeaturesAndRenderSafely;
    private final GboardRestartPendingChanges.Listener restartPendingListener = pendingCount -> postToDecorView(() -> applyRestartPendingCount(pendingCount, true));
    private final ExecutorService screenBuildExecutor = daemonExecutor("GboardPatchesScreenBuild");
    private final ExecutorService backgroundStateExecutor = daemonExecutor("GboardPatchesBackgroundState");
    private final ExecutorService boundedDocumentExecutor = daemonExecutor("GboardPatchesDocumentRead");
    private final Object screenBuildLock = new Object();

    private ObjectAnimator restartButtonAnimator;
    private ValueAnimator searchMorphAnimator, toolbarColorAnimator;
    private GboardSettingsSearchFeature searchFeature;
    private String pendingSearchHighlightTitle, pendingSafToken;
    private int restartPendingCount, requestedScrollYOnNextScreenApply = 0, pendingBinaryDocumentLimit = Integer.MAX_VALUE, offlineSpeechLanguageQueryGeneration;
    private int scrollYBeforeScreenApply = NO_SCROLL_POSITION_REQUESTED, pendingScrollRestoreY = NO_SCROLL_POSITION_REQUESTED;
    private ViewTreeObserver.OnGlobalLayoutListener pendingScrollRestoreListener;
    private float searchMorphProgress;
    private boolean searchMorphOpen, toolbarScrolledState, toolbarTitleShown, toolbarTitleForced;
    private boolean featuresInitialized, initialFeatureFromIntentHandled, featureLifecycleEnabled;
    private Object backInvokedCallback;
    private ArrayList<String> savedNavigationPath;
    private boolean savedExitOnEmptyBackStack;
    private RebindableHost rebindableHost;
    private PendingSafOperation pendingTextWrite, pendingBinaryWrite;
    private GboardPatchesSettingsContract.StringValueConsumer pendingTextDocumentReader, pendingDocumentTreeConsumer;
    private GboardPatchesSettingsContract.BinaryDocumentConsumer pendingBinaryDocumentReader;
    private GboardPatchesSettingsContract.Feature lifecycleVisibleFeature;
    private GboardPatchesSettingsContract.BooleanValueConsumer pendingPermissionConsumer;
    private volatile GboardPatchesSettingsContract.OfflineSpeechLanguages offlineSpeechLanguages = GboardPatchesSettingsContract.OfflineSpeechLanguages.loading();
    private SpeechRecognizer offlineSpeechRecognizer;
    private Runnable offlineSpeechLanguageQueryTimeoutRunnable;

    private static ExecutorService daemonExecutor(String name) {
        return Executors.newSingleThreadExecutor(r -> { Thread t = new Thread(r, name); t.setDaemon(true); return t; });
    }

    @Override protected void attachBaseContext(Context newBase) { super.attachBaseContext(GboardSettingsLocaleManager.wrapContext(newBase)); }

    @Override protected void onCreate(Bundle savedInstanceState) {
        boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        setTheme(night ? android.R.style.Theme_DeviceDefault_NoActionBar : android.R.style.Theme_DeviceDefault_Light_NoActionBar);
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) {
            savedNavigationPath = savedInstanceState.getStringArrayList(STATE_NAVIGATION_PATH);
            savedExitOnEmptyBackStack = savedInstanceState.getBoolean(STATE_EXIT_ON_EMPTY_BACK_STACK, false);
            pendingSafToken = savedInstanceState.getString(STATE_PENDING_SAF_TOKEN);
        }
        activeInstanceRef = new WeakReference<>(this);
        Context appContext = getApplicationContext();
        rebindableHost = appContext != null ? new RebindableHost(appContext) : null;
        try {
            scheduleRestartCrashRecoveryGuardRestore();
            palette = Palette.forConfiguration(getResources().getConfiguration());
            features = Collections.emptyList(); featuresInitialized = false;
            configureWindow(); View contentView = buildContentView(); setContentView(contentView);
            installWindowInsetsHandling(contentView); registerBackCallback();
        } catch (Throwable throwable) { showFatalFallbackScreen("Failed to initialize patches settings activity", throwable); }
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent); setIntent(intent); setRestartButtonPending(false);
        boolean exitOnBack = intent != null && intent.getBooleanExtra(EXTRA_EXIT_ON_BACK, false);
        savedNavigationPath = null; savedExitOnEmptyBackStack = false; initialFeatureFromIntentHandled = false;
        settingsOrchestrator.accept(GboardPatchesSettingsOrchestrator.Event.setExitOnEmptyBackStack(exitOnBack));
        if (intent != null && (settingsOrchestrator.snapshot().getCurrent() != null || !intent.hasExtra(EXTRA_NAVIGATION_PATH))) {
            intent.removeExtra(EXTRA_EXIT_ON_BACK);
        }
        scheduleDeferredRender();
    }

    @Override protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        var state = settingsOrchestrator.snapshot();
        ArrayList<String> navPath = GboardPatchesNavigationPath.capture(state.getBackStack(), state.getCurrent());
        if (!navPath.isEmpty()) {
            outState.putStringArrayList(STATE_NAVIGATION_PATH, navPath);
            if (state.isExitOnEmptyBackStack()) outState.putBoolean(STATE_EXIT_ON_EMPTY_BACK_STACK, true);
        } else if (savedNavigationPath != null && !savedNavigationPath.isEmpty()) {
            outState.putStringArrayList(STATE_NAVIGATION_PATH, new ArrayList<>(savedNavigationPath));
            if (savedExitOnEmptyBackStack) outState.putBoolean(STATE_EXIT_ON_EMPTY_BACK_STACK, true);
        }
        if (pendingSafToken != null) outState.putString(STATE_PENDING_SAF_TOKEN, pendingSafToken);
    }

    @Override protected void onResume() {
        super.onResume(); activeInstanceRef = new WeakReference<>(this); featureLifecycleEnabled = true;
        GboardRestartPendingChanges.addListener(restartPendingListener);
        applyRestartPendingCount(GboardRestartPendingChanges.pendingCount(), false);
        applyOrchestration(settingsOrchestrator.accept(GboardPatchesSettingsOrchestrator.Event.resume()));
    }

    @Override protected void onPause() {
        featureLifecycleEnabled = false; GboardRestartPendingChanges.removeListener(restartPendingListener);
        applyOrchestration(settingsOrchestrator.accept(GboardPatchesSettingsOrchestrator.Event.pause()));
        cancelDeferredRender(); cancelOfflineSpeechLanguageQuery(); super.onPause();
    }

    @Override protected void onDestroy() {
        featureLifecycleEnabled = false; GboardRestartPendingChanges.removeListener(restartPendingListener);
        applyOrchestration(settingsOrchestrator.accept(GboardPatchesSettingsOrchestrator.Event.pause()));
        setRestartButtonPending(false);
        if (searchMorphAnimator != null) { searchMorphAnimator.cancel(); searchMorphAnimator = null; }
        if (toolbarColorAnimator != null) { toolbarColorAnimator.cancel(); toolbarColorAnimator = null; }
        dismissOpenDialogs(); cancelDeferredRender(); cancelOfflineSpeechLanguageQuery(); cancelPendingScrollRestore();
        unregisterBackCallback(); detachKeyboardPreviewSafely();
        screenBuildExecutor.shutdownNow(); backgroundStateExecutor.shutdownNow(); boundedDocumentExecutor.shutdownNow();
        if (isFinishing() && !isChangingConfigurations()) clearPendingSafToken();
        if (activeInstanceRef.get() == this) activeInstanceRef = new WeakReference<>(null);
        super.onDestroy();
    }

    @Override @SuppressLint("GestureBackNavigation") public void onBackPressed() { if (!navigateBack()) return; super.onBackPressed(); }
    @Override public Context getContext() { return this; }
    @Override public GboardPatchesSettingsContract.OfflineSpeechLanguages getOfflineSpeechLanguages() { return offlineSpeechLanguages; }
    @Override public void submit(GboardPatchesSettingsContract.Intent intent) { applyOrchestration(settingsOrchestrator.accept(GboardPatchesSettingsOrchestrator.Event.featureIntent(intent))); }
    @Override public void refresh() { if (Looper.myLooper() != Looper.getMainLooper()) { runOnUiThread(this::refresh); return; } initializeFeaturesAndRenderSafely(); }
    public void onManagedDialogShown() { if (Looper.myLooper() != Looper.getMainLooper()) { runOnUiThread(this::onManagedDialogShown); return; } applyOrchestration(settingsOrchestrator.accept(GboardPatchesSettingsOrchestrator.Event.modalShown())); }
    public void onManagedDialogDismissed() { if (Looper.myLooper() != Looper.getMainLooper()) { runOnUiThread(this::onManagedDialogDismissed); return; } applyOrchestration(settingsOrchestrator.accept(GboardPatchesSettingsOrchestrator.Event.modalDismissed())); }

    private void onKeyboardPreviewDismissed() {
        onManagedDialogDismissed();
        var feature = settingsOrchestrator.snapshot().getCurrent();
        if (feature != null && feature.updatesDuringKeyboardPreview()) refresh();
    }

    @Override public void openFeature(GboardPatchesSettingsContract.Feature feature) {
        if (feature == null) return;
        var state = settingsOrchestrator.snapshot();
        scrollState.enterFeature(state.getCurrent() == null, currentScrollY());
        requestScrollPositionOnNextScreenApply(0);
        applyOrchestration(settingsOrchestrator.accept(GboardPatchesSettingsOrchestrator.Event.open(feature)));
        // Starts the toolbar search morph with the tap rather than once the page is built.
        setSearchOpen(isSearching(), true);
    }

    @Override public void openTargetSettingsHeader(int headerKeyResourceId) {
        if (headerKeyResourceId == 0) return;
        String currentPackage = getPackageName();
        if (!GboardPackageIdentity.isSupported(this)) { showUnsupportedDeveloperOptionsPackageDialog(currentPackage, headerKeyResourceId); return; }
        if (tryLaunchTargetSettingsHeader(currentPackage, headerKeyResourceId, false)) return;
        Log.w(TAG, "No supported Gboard Developer options entry is available for " + currentPackage);
        Toast.makeText(this, GboardSettingsText.format(this, R.string.gboard_patches_developer_options_launch_failed,
                currentPackage == null ? "" : currentPackage), Toast.LENGTH_SHORT).show();
    }

    private boolean tryLaunchTargetSettingsHeader(String pkg, int headerKeyRes) { return tryLaunchTargetSettingsHeader(pkg, headerKeyRes, false); }

    private boolean tryLaunchTargetSettingsHeader(String packageName, int headerKeyResourceId, boolean allowUnknownVersion) {
        String targetVersionName = targetPackageVersionName(packageName);
        if (!allowUnknownVersion && !isSupportedDeveloperOptionsTargetVersion(targetVersionName)) return false;
        Intent intent = new Intent();
        intent.setComponent(new ComponentName(packageName, GBOARD_SETTINGS_ACTIVITY_CLASS));
        intent.putExtra(ENTER_PREF_HEADER_EXTRA, headerKeyResourceId);
        try { startActivity(intent); return true; } catch (ActivityNotFoundException | SecurityException ignored) { return false; }
    }

    private void showUnsupportedDeveloperOptionsPackageDialog(String packageName, int headerKeyResourceId) {
        String safePackage = packageName == null ? "" : packageName;
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(text(R.string.gboard_patches_developer_options_package_warning_title))
                .setMessage(GboardSettingsText.format(this, R.string.gboard_patches_developer_options_package_warning_message, safePackage))
                .setNegativeButton(text(R.string.gboard_patches_dialog_close), null)
                .setPositiveButton(text(R.string.gboard_patches_developer_options_try_anyway),
                        (ignored, which) -> tryLaunchUnverifiedDeveloperOptions(safePackage, headerKeyResourceId)).create();
        dialog.setOnDismissListener(ignored -> { openDialogs.remove(dialog); onManagedDialogDismissed(); });
        try { dialog.show(); openDialogs.add(dialog); onManagedDialogShown(); tintDialogButtons(dialog); }
        catch (Throwable throwable) { Log.w(TAG, "Unable to show unsupported Gboard package warning", throwable); showDeveloperOptionsLaunchFailure(safePackage); }
    }

    private void tryLaunchUnverifiedDeveloperOptions(String packageName, int headerKeyResourceId) {
        try { if (!tryLaunchTargetSettingsHeader(packageName, headerKeyResourceId, true)) showDeveloperOptionsLaunchFailure(packageName); }
        catch (Throwable throwable) { Log.w(TAG, "Unable to open Developer options for " + packageName, throwable); showDeveloperOptionsLaunchFailure(packageName); }
    }

    private void showDeveloperOptionsLaunchFailure(String pkg) {
        Toast.makeText(this, GboardSettingsText.format(this, R.string.gboard_patches_developer_options_launch_failed, pkg), Toast.LENGTH_LONG).show();
    }

    private String targetPackageVersionName(String packageName) {
        try { return getPackageManager().getPackageInfo(packageName, 0).versionName; }
        catch (PackageManager.NameNotFoundException | SecurityException ignored) { return null; }
    }

    private List<String> targetSettingsPackages() { return ownTargetSettingsPackages(getPackageName()); }

    static List<String> ownTargetSettingsPackages(String currentPackage) {
        return currentPackage != null && !currentPackage.isEmpty() ? new ArrayList<>(Collections.singletonList(currentPackage)) : new ArrayList<>();
    }

    static boolean isSupportedDeveloperOptionsTargetVersion(String versionName) { return SUPPORTED_DEVELOPER_OPTIONS_TARGET_VERSION.equals(versionName); }

    @Override public void showChoiceDialog(String title, String[] labels, String[] values, String currentValue,
            String customValue, Runnable customAction, GboardPatchesSettingsContract.StringValueConsumer valueConsumer) {
        int checkedIndex = -1;
        for (int i = 0; i < values.length; i++) if (values[i].equals(currentValue)) { checkedIndex = i; break; }
        final Runnable[] pendingAction = new Runnable[1];
        Dialog dialog = buildBottomSheetDialog(); LinearLayout sheet = buildBottomSheetContainer(title), options = vCol();
        for (int i = 0, n = Math.min(labels.length, values.length); i < n; i++) {
            String selectedValue = values[i]; boolean selected = i == checkedIndex;
            LinearLayout row = hRow(24, 14, 24, 14, 56, true); row.setSelected(selected);
            FrameLayout radio = new FrameLayout(this); radio.setBackground(ovalBg(Color.TRANSPARENT, selected ? palette.accent : palette.textSecondary, 2));
            if (selected) { View dot = new View(this); dot.setBackground(ovalBg(palette.accent, 0, 0)); radio.addView(dot, flp(dp(10), dp(10), Gravity.CENTER)); }
            row.addView(radio, lp(dp(20), dp(20), 0f, 0, 0, 16, 0));
            row.addView(tv(labels[i], palette.textPrimary, 16f, null), lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            row.setOnClickListener(view -> {
                pendingAction[0] = () -> runSafely("handle choice dialog selection", () -> {
                    if (customValue != null && customAction != null && customValue.equals(selectedValue)) customAction.run();
                    else { valueConsumer.accept(selectedValue); renderCurrentScreenSafely(); }
                });
                dialog.dismiss();
            });
            options.addView(row, lpWrapMatch());
        }
        sheet.addView(buildCappedScrollView(options, 0.6f)); attachSheetListeners(dialog, sheet, pendingAction, null);
        try { dialog.show(); openDialogs.add(dialog); onManagedDialogShown(); matchSheetWindow(dialog); }
        catch (Throwable throwable) { Log.w(TAG, "Failed to show choice dialog", throwable); }
    }

    @Override public void showMultiChoiceDialog(String title, String[] labels, String[] values,
            boolean[] initiallySelected, String positiveLabel, GboardPatchesSettingsContract.StringListConsumer valueConsumer) {
        if (labels == null || values == null || initiallySelected == null || labels.length != values.length
                || labels.length != initiallySelected.length || valueConsumer == null) return;
        boolean[] selected = initiallySelected.clone(); final Runnable[] pendingAction = new Runnable[1];
        Dialog dialog = buildBottomSheetDialog(); LinearLayout sheet = buildBottomSheetContainer(title), list = vCol();
        TextView positive = buildPrimaryActionButton(positiveLabel, true);
        Runnable refreshPositive = () -> { boolean any = false; for (boolean v : selected) any |= v; positive.setEnabled(any); positive.setAlpha(any ? 1f : DISABLED_CONTENT_ALPHA); };
        ColorStateList checkTint = new ColorStateList(new int[][] {{android.R.attr.state_checked}, {}}, new int[] {palette.accent, palette.textSecondary});
        for (int i = 0; i < labels.length; i++) {
            final int which = i; LinearLayout row = hRow(20, 12, 24, 12, 56, true);
            CheckBox cb = new CheckBox(this); cb.setButtonTintList(checkTint); cb.setChecked(selected[which]);
            cb.setClickable(false); cb.setFocusable(false); cb.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            row.addView(cb, lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0f, 0, 0, 8, 0));
            row.addView(tv(labels[which], palette.textPrimary, 16f, null), lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            row.setContentDescription(labels[which]); bindCheckableAccessibility(row, CheckBox.class.getName(), () -> selected[which]);
            row.setOnClickListener(view -> { selected[which] = !selected[which]; cb.setChecked(selected[which]); refreshPositive.run(); });
            list.addView(row, lpWrapMatch());
        }
        sheet.addView(buildCappedScrollView(list, 0.6f));
        LinearLayout buttons = hRow(24, 16, 24, 0, 0, false); buttons.setClickable(false); buttons.setFocusable(false);
        TextView cancel = tv(text(R.string.gboard_patches_dialog_cancel), palette.accent, ROW_TITLE_SP, mediumTypeface());
        cancel.setGravity(Gravity.CENTER); cancel.setMinHeight(dp(56)); cancel.setBackground(buildRippleDrawable(999));
        cancel.setClickable(true); cancel.setFocusable(true); cancel.setOnClickListener(v -> dialog.dismiss());
        buttons.addView(cancel, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f, 0, 0, 12, 0));
        buttons.addView(positive, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        sheet.addView(buttons);
        positive.setOnClickListener(view -> {
            List<String> chosen = new ArrayList<>();
            for (int i = 0; i < values.length; i++) if (selected[i]) chosen.add(values[i]);
            if (chosen.isEmpty()) return;
            pendingAction[0] = () -> runSafely("handle multi-choice dialog selection", () -> valueConsumer.accept(chosen));
            dialog.dismiss();
        });
        refreshPositive.run(); attachSheetListeners(dialog, sheet, pendingAction, null);
        try { dialog.show(); openDialogs.add(dialog); onManagedDialogShown(); matchSheetWindow(dialog); }
        catch (Throwable throwable) { Log.w(TAG, "Failed to show multi-choice dialog", throwable); }
    }

    @Override public void showPositiveIntegerDialog(String title, String hint, int initialValue,
            GboardPatchesSettingsContract.PositiveIntegerConsumer consumer) {
        EditText input = buildPromptInput(InputType.TYPE_CLASS_NUMBER, hint, Integer.toString(initialValue), false);
        final AlertDialog[] holder = new AlertDialog[1];
        AlertDialog dialog = createInputAlertDialog(title, input, view -> {
            int value = parsePositiveInteger(input.getText().toString());
            if (value <= 0) { input.setError(text(R.string.gboard_patches_dialog_error_positive)); return; }
            try { consumer.accept(value); holder[0].dismiss(); renderCurrentScreenSafely(); }
            catch (IllegalArgumentException exception) { input.setError(exception.getMessage()); }
            catch (Throwable throwable) { Log.w(TAG, "Failed to persist positive integer setting", throwable); input.setError(text(R.string.gboard_patches_dialog_error_save_failed)); }
        });
        holder[0] = dialog;
        try { dialog.show(); openDialogs.add(dialog); onManagedDialogShown(); input.requestFocus(); input.setSelection(input.getText().length()); }
        catch (Throwable throwable) { Log.w(TAG, "Failed to show positive integer dialog", throwable); }
    }

    @Override public void showTextInputDialog(String title, String hint, String initialValue,
            GboardPatchesSettingsContract.TextValueConsumer consumer) {
        EditText input = buildPromptInput(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS | InputType.TYPE_TEXT_FLAG_MULTI_LINE,
                hint, initialValue == null ? "" : initialValue, true);
        final AlertDialog[] holder = new AlertDialog[1];
        AlertDialog dialog = createInputAlertDialog(title, input, view -> {
            try { consumer.accept(input.getText() == null ? "" : input.getText().toString()); holder[0].dismiss(); renderCurrentScreenSafely(); }
            catch (IllegalArgumentException exception) { input.setError(exception.getMessage()); }
            catch (Throwable throwable) { Log.w(TAG, "Failed to persist text setting", throwable); input.setError(text(R.string.gboard_patches_dialog_error_save_failed)); }
        });
        holder[0] = dialog;
        try { dialog.show(); openDialogs.add(dialog); onManagedDialogShown(); input.requestFocus(); input.setSelection(input.getText().length()); }
        catch (Throwable throwable) { Log.w(TAG, "Failed to show text input dialog", throwable); }
    }

    @Override public void showPreviewDialog(GboardPatchesSettingsContract.PreviewSpec previewSpec) { showPreviewSheet(null, previewSpec); }

    private void showPreviewSheet(GboardPatchesSettingsContract.Row rowModel, GboardPatchesSettingsContract.PreviewSpec previewSpec) {
        if (previewSpec == null) return;
        Dialog dialog = buildBottomSheetDialog(); LinearLayout sheet = buildBottomSheetContainer(null);
        sheet.setPadding(0, 0, 0, 0); sheet.addView(buildBottomSheetHandle(dp(8)));
        LinearLayout head = hRow(24, 0, 8, 4, 0, false); head.setClickable(false); head.setFocusable(false);
        head.addView(tv(previewSpec.getTitle(), palette.textPrimary, 18f, mediumTypeface()), lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        ImageButton closeBtn = buildIconButton(GboardPatchesIcons.CLOSE, palette.textSecondary, text(R.string.gboard_patches_preview_viewer_close));
        closeBtn.setOnClickListener(v -> dialog.dismiss()); head.addView(closeBtn, lp(dp(48), dp(48))); sheet.addView(head);
        String msg = previewSpec.getMessage();
        if (!TextUtils.isEmpty(msg)) { TextView mv = tv(msg, palette.textSecondary, 14f, null); mv.setLineSpacing(0f, 1.15f); mv.setPadding(dp(24), 0, dp(24), dp(8)); sheet.addView(mv); }
        LinearLayout cards = vCol(); cards.setPadding(dp(20), dp(4), dp(20), dp(4));
        List<GboardPatchesSettingsContract.PreviewMedia> media = previewSpec.getMediaItems(); List<VideoView> videoViews = new ArrayList<>();
        boolean sideBySide = previewSpec.getLayout() == GboardPatchesSettingsContract.PreviewLayout.SIDE_BY_SIDE && media.size() > 1;
        for (int i = 0; i < media.size(); i += sideBySide ? 2 : 1) {
            final int firstIdx = i;
            View first = buildPreviewMediaCard(previewSpec.getTitle(), media.get(i), sideBySide, videoViews, () -> showFullScreenViewer(previewSpec, firstIdx, videoViews));
            if (!sideBySide) cards.addView(first, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0f, 0, i == 0 ? 0 : 12, 0, 0));
            else {
                LinearLayout row = new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL); row.setBaselineAligned(false);
                row.setLayoutParams(lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0f, 0, i == 0 ? 0 : 12, 0, 0));
                row.addView(first, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f, 0, 0, 6, 0));
                if (i + 1 < media.size()) {
                    final int rightIdx = i + 1;
                    row.addView(buildPreviewMediaCard(previewSpec.getTitle(), media.get(rightIdx), true, videoViews,
                            () -> showFullScreenViewer(previewSpec, rightIdx, videoViews)), lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f, 6, 0, 0, 0));
                } else row.addView(new View(this), lp(0, 0, 1f));
                cards.addView(row);
            }
        }
        sheet.addView(buildCappedScrollView(cards, 0.65f));
        LinearLayout foot = vCol(); foot.setPadding(dp(20), dp(16), dp(20), dp(24));
        TextView done = tv(text(R.string.gboard_patches_preview_done), palette.onMasterSwitchContainer, 15f, mediumTypeface());
        done.setGravity(Gravity.CENTER); done.setClickable(true); done.setFocusable(true);
        done.setOnClickListener(v -> dialog.dismiss());
        done.setBackground(roundedRipple(palette.masterSwitchContainer, 24, palette.pressedOverlay));
        foot.addView(done, lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(48))); sheet.addView(foot);
        attachSheetListeners(dialog, sheet, null, videoViews);
        try { dialog.show(); openDialogs.add(dialog); onManagedDialogShown(); matchSheetWindow(dialog); }
        catch (Throwable throwable) { Log.w(TAG, "Failed to show preview sheet", throwable); }
    }

    private void showFullScreenViewer(GboardPatchesSettingsContract.PreviewSpec previewSpec, int initialIndex, List<VideoView> parentVideoViews) {
        if (previewSpec == null || previewSpec.getMediaItems().isEmpty()) return;
        for (VideoView pv : parentVideoViews) { try { pv.pause(); } catch (Throwable ignored) {} }
        List<GboardPatchesSettingsContract.PreviewMedia> items = previewSpec.getMediaItems();
        int[] currentIndex = new int[] { Math.max(0, Math.min(initialIndex, items.size() - 1)) };
        Dialog viewer = new Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        if (viewer.getWindow() != null) viewer.getWindow().setBackgroundDrawable(new ColorDrawable(Color.BLACK));
        viewer.setOnShowListener(ignored -> matchSheetWindow(viewer));
        LinearLayout root = vCol(); root.setBackgroundColor(Color.BLACK);
        LinearLayout topBar = hRow(8, 8, 16, 8, 0, false); topBar.setClickable(false); topBar.setFocusable(false);
        ImageButton closeBtn = buildIconButton(GboardPatchesIcons.CLOSE, Color.WHITE, text(R.string.gboard_patches_preview_viewer_close));
        closeBtn.setOnClickListener(v -> viewer.dismiss()); topBar.addView(closeBtn, lp(dp(48), dp(48)));
        TextView tvTitle = tv(previewSpec.getTitle(), Color.WHITE, 16f, null);
        tvTitle.setSingleLine(true); tvTitle.setEllipsize(TextUtils.TruncateAt.END); tvTitle.setPadding(dp(8), 0, dp(8), 0);
        topBar.addView(tvTitle, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView pageView = tv(null, Color.argb(178, 255, 255, 255), 13f, null);
        topBar.addView(pageView); root.addView(topBar);
        FrameLayout stage = new FrameLayout(this); root.addView(stage, lp(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f, 12, 12, 12, 12));
        TextView captionView = tv(null, Color.WHITE, 14f, null); captionView.setGravity(Gravity.CENTER); captionView.setPadding(dp(20), dp(8), dp(20), dp(8));
        root.addView(captionView, lpWrapMatch());
        LinearLayout navBar = new LinearLayout(this); navBar.setOrientation(LinearLayout.HORIZONTAL); navBar.setGravity(Gravity.CENTER); navBar.setPadding(0, dp(8), 0, dp(32));
        ImageButton prevBtn = buildIconButton(GboardPatchesIcons.CHEVRON_LEFT, Color.WHITE, text(R.string.gboard_patches_preview_viewer_previous));
        ImageButton nextBtn = buildIconButton(GboardPatchesIcons.CHEVRON_RIGHT, Color.WHITE, text(R.string.gboard_patches_preview_viewer_next));
        for (ImageButton b : new ImageButton[] {prevBtn, nextBtn}) navBar.addView(b, lp(dp(48), dp(48), 0f, 20, 0, 20, 0));
        root.addView(navBar);
        List<VideoView> viewerVideos = new ArrayList<>();
        Runnable updateStage = () -> {
            stopPreviewVideos(viewerVideos); viewerVideos.clear(); stage.removeAllViews();
            int index = currentIndex[0], total = items.size();
            pageView.setText(total > 1 ? (index + 1) + " / " + total : "");
            pageView.setVisibility(total > 1 ? View.VISIBLE : View.GONE); navBar.setVisibility(total > 1 ? View.VISIBLE : View.GONE);
            prevBtn.setEnabled(index > 0); prevBtn.setAlpha(index > 0 ? 1f : 0.3f);
            nextBtn.setEnabled(index < total - 1); nextBtn.setAlpha(index < total - 1 ? 1f : 0.3f);
            var media = items.get(index); captionView.setText(media.getCaption() != null ? media.getCaption() : "");
            View content = null;
            if (media instanceof GboardPatchesSettingsContract.PreviewImage img) {
                Bitmap bmp = decodePreviewBitmap(img.getAssetPath());
                if (bmp != null) { ImageView iv = new ImageView(this); iv.setScaleType(ImageView.ScaleType.FIT_CENTER); iv.setImageBitmap(bmp); content = iv; }
            } else if (media instanceof GboardPatchesSettingsContract.PreviewVideo vid) content = buildPreviewVideoView(previewSpec.getTitle(), vid, false, viewerVideos);
            if (content != null) stage.addView(content, flp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT, Gravity.CENTER));
        };
        prevBtn.setOnClickListener(v -> { if (currentIndex[0] > 0) { currentIndex[0]--; runSafely("show previous preview", updateStage); } });
        nextBtn.setOnClickListener(v -> { if (currentIndex[0] < items.size() - 1) { currentIndex[0]++; runSafely("show next preview", updateStage); } });
        runSafely("show preview viewer page", updateStage);
        viewer.setContentView(root, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        viewer.setOnDismissListener(ignored -> {
            openDialogs.remove(viewer); stopPreviewVideos(viewerVideos);
            if (!isFinishing() && !isDestroyed()) for (VideoView pv : parentVideoViews) { try { pv.start(); } catch (Throwable ignoredResume) {} }
            onManagedDialogDismissed();
        });
        try { viewer.show(); openDialogs.add(viewer); onManagedDialogShown(); matchSheetWindow(viewer); }
        catch (Throwable throwable) { Log.w(TAG, "Failed to show preview viewer", throwable); }
    }

    @Override public void showManagedDialog(GboardPatchesSettingsContract.ManagedDialogAction action) {
        if (action == null) return;
        if (Looper.myLooper() != Looper.getMainLooper()) { runOnUiThread(() -> showManagedDialog(action)); return; }
        Throwable t = GboardManagedDialogRunner.run(action, this::onManagedDialogShown, this::onManagedDialogDismissed);
        if (t != null) Log.w(TAG, "Failed to show managed settings dialog", t);
    }

    private void showConfirmDialog(String title, String message, Runnable confirmAction) {
        AlertDialog dialog = new AlertDialog.Builder(this).setTitle(title).setMessage(message)
                .setPositiveButton(text(R.string.gboard_patches_confirm_action), (ignored, which) -> runSafely("confirm settings action", confirmAction))
                .setNegativeButton(text(R.string.gboard_patches_dialog_cancel), null).create();
        dialog.setOnDismissListener(ignored -> { openDialogs.remove(dialog); onManagedDialogDismissed(); });
        try { dialog.show(); openDialogs.add(dialog); onManagedDialogShown(); tintDialogButtons(dialog); }
        catch (Throwable throwable) { Log.w(TAG, "Failed to show confirmation dialog", throwable); }
    }

    private Dialog buildBottomSheetDialog() {
        Dialog dialog = new Dialog(this); dialog.requestWindowFeature(Window.FEATURE_NO_TITLE); dialog.setCanceledOnTouchOutside(true);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT)); window.setGravity(Gravity.BOTTOM);
            window.setDimAmount(0.36f); window.setWindowAnimations(android.R.style.Animation_InputMethod);
        }
        dialog.setOnShowListener(ignored -> matchSheetWindow(dialog));
        return dialog;
    }

    private LinearLayout buildBottomSheetContainer(String title) {
        LinearLayout sheet = vCol(); GradientDrawable bg = new GradientDrawable(); bg.setColor(palette.surface);
        float r = dp(28); bg.setCornerRadii(new float[] { r, r, r, r, 0f, 0f, 0f, 0f }); sheet.setBackground(bg);
        if (title != null) {
            sheet.setPadding(0, 0, 0, dp(24)); sheet.addView(buildBottomSheetHandle(dp(14)));
            TextView tvTitle = tv(title, palette.textPrimary, 18f, mediumTypeface());
            tvTitle.setPadding(dp(24), 0, dp(24), dp(10)); sheet.addView(tvTitle);
        }
        return sheet;
    }

    private void attachSheetListeners(Dialog dialog, LinearLayout sheet, Runnable[] pendingAction, List<VideoView> videos) {
        dialog.setContentView(sheet, lpWrapMatch());
        dialog.setOnDismissListener(ignored -> {
            openDialogs.remove(dialog); if (videos != null) stopPreviewVideos(videos);
            Runnable action = pendingAction != null ? pendingAction[0] : null; if (pendingAction != null) pendingAction[0] = null;
            onManagedDialogDismissed();
            if (action != null && !isFinishing() && !isDestroyed()) postToDecorView(action);
        });
    }

    private View buildBottomSheetHandle(int bottomMargin) {
        View h = new View(this); h.setBackground(roundedBg(palette.textTertiary, 2, 0, 0));
        LinearLayout.LayoutParams p = lp(dp(32), dp(4), 0f, 0, 10, 0, 0); p.bottomMargin = bottomMargin; p.gravity = Gravity.CENTER_HORIZONTAL;
        h.setLayoutParams(p); return h;
    }

    private ScrollView buildCappedScrollView(View content, float maxScreenFraction) {
        int maxH = Math.round(getResources().getDisplayMetrics().heightPixels * maxScreenFraction);
        ScrollView sv = new ScrollView(this) { @Override protected void onMeasure(int w, int h) { super.onMeasure(w, MeasureSpec.makeMeasureSpec(maxH, MeasureSpec.AT_MOST)); } };
        sv.setVerticalScrollBarEnabled(false); sv.setFillViewport(true); sv.addView(content); return sv;
    }

    private void matchSheetWindow(Dialog d) {
        Window w = d == null ? null : d.getWindow(); if (w == null) return;
        w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, (w.getAttributes().gravity & Gravity.BOTTOM) == Gravity.BOTTOM
                ? ViewGroup.LayoutParams.WRAP_CONTENT : ViewGroup.LayoutParams.MATCH_PARENT);
    }

    private EditText buildPromptInput(int inputType, String hint, String value, boolean multiline) {
        EditText input = new EditText(this); input.setInputType(inputType);
        if (multiline) { input.setSingleLine(false); input.setHorizontallyScrolling(false); input.setMaxLines(6); }
        if (hint != null && !hint.isEmpty()) input.setHint(hint);
        input.setText(value); input.setSelectAllOnFocus(true); return input;
    }

    private AlertDialog createInputAlertDialog(String title, EditText input, View.OnClickListener onPositive) {
        LinearLayout c = vCol(); c.setPadding(dp(24), dp(8), dp(24), 0); c.addView(input, lpWrapMatch());
        AlertDialog dialog = new AlertDialog.Builder(this).setTitle(title).setView(c)
                .setPositiveButton(text(R.string.gboard_patches_dialog_save), null)
                .setNegativeButton(text(R.string.gboard_patches_dialog_cancel), null).create();
        dialog.setOnShowListener(ignored -> { tintDialogButtons(dialog); dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(onPositive); });
        dialog.setOnDismissListener(ignored -> { openDialogs.remove(dialog); onManagedDialogDismissed(); });
        return dialog;
    }

    private void stopPreviewVideos(List<VideoView> videos) {
        for (VideoView v : videos) { try { v.stopPlayback(); } catch (Throwable t) { Log.w(TAG, "Failed to stop preview video playback", t); } }
    }

    private ImageButton buildIconButton(int icon, int color, String desc) {
        ImageButton btn = new ImageButton(this); btn.setImageDrawable(createIcon(icon, color)); btn.setScaleType(ImageView.ScaleType.CENTER);
        btn.setPadding(dp(12), dp(12), dp(12), dp(12)); btn.setBackground(buildRippleDrawable(dp(999))); btn.setContentDescription(desc); return btn;
    }

    @SuppressWarnings("deprecation")
    private void launchDocumentPicker(Intent intent, int requestCode, Runnable onFailure, String logMsg) {
        try { startActivityForResult(intent, requestCode); }
        catch (ActivityNotFoundException ignored) { onFailure.run(); clearPendingSafToken(); Toast.makeText(this, DOCUMENT_PICKER_FAILED, Toast.LENGTH_SHORT).show(); }
        catch (Throwable t) { onFailure.run(); clearPendingSafToken(); Log.w(TAG, logMsg, t); Toast.makeText(this, DOCUMENT_PICKER_FAILED, Toast.LENGTH_SHORT).show(); }
    }

    private Intent buildCreateDocIntent(String fileName, String mimeType) {
        Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
                .setType(mimeType != null && !mimeType.trim().isEmpty() ? mimeType.trim() : DOCUMENT_TYPE_FALLBACK);
        if (fileName != null && !fileName.trim().isEmpty()) i.putExtra(Intent.EXTRA_TITLE, GboardExportFileNames.timestamped(fileName.trim()));
        return i;
    }

    private Intent buildOpenDocIntent(String[] mimeTypes) {
        List<String> norm = new ArrayList<>();
        if (mimeTypes != null) for (String m : mimeTypes) if (m != null && !m.trim().isEmpty()) norm.add(m.trim());
        if (norm.isEmpty()) norm.add(DOCUMENT_TYPE_FALLBACK);
        String[] n = norm.toArray(new String[0]);
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                .putExtra(Intent.EXTRA_ALLOW_MULTIPLE, false).setType(n.length == 1 ? n[0] : "*/*");
        if (n.length > 1) i.putExtra(Intent.EXTRA_MIME_TYPES, n);
        return i;
    }

    @Override @SuppressWarnings("deprecation")
    public void createTextDocument(String fileName, String mimeType, String text, Runnable completionAction) {
        pendingTextWrite = PendingSafOperation.createText(text != null ? text : "", completionAction);
        registerPendingSafOperation(pendingTextWrite);
        launchDocumentPicker(buildCreateDocIntent(fileName, mimeType), REQUEST_CREATE_TEXT_DOCUMENT, () -> pendingTextWrite = null, "Failed to launch document create picker");
    }

    @Override @SuppressWarnings("deprecation")
    public void openTextDocument(String[] mimeTypes, GboardPatchesSettingsContract.StringValueConsumer valueConsumer) {
        if (valueConsumer == null) return;
        pendingTextDocumentReader = valueConsumer; registerPendingSafOperation(PendingSafOperation.openText(valueConsumer));
        launchDocumentPicker(buildOpenDocIntent(mimeTypes), REQUEST_OPEN_TEXT_DOCUMENT, () -> pendingTextDocumentReader = null, "Failed to launch document open picker");
    }

    @Override @SuppressWarnings("deprecation")
    public void createBinaryDocument(String fileName, String mimeType, byte[] data, Runnable completionAction) {
        pendingBinaryWrite = PendingSafOperation.createBinary(data == null ? new byte[0] : data.clone(), completionAction);
        registerPendingSafOperation(pendingBinaryWrite);
        launchDocumentPicker(buildCreateDocIntent(fileName, mimeType), REQUEST_CREATE_BINARY_DOCUMENT, () -> pendingBinaryWrite = null, "Failed to launch binary document create picker");
    }

    @Override @SuppressWarnings("deprecation")
    public void openBinaryDocument(String[] mimeTypes, GboardPatchesSettingsContract.BinaryDocumentConsumer documentConsumer) {
        openBinaryDocument(mimeTypes, Integer.MAX_VALUE, documentConsumer);
    }

    @Override @SuppressWarnings("deprecation")
    public void openBinaryDocument(String[] mimeTypes, int maxBytes, GboardPatchesSettingsContract.BinaryDocumentConsumer documentConsumer) {
        if (documentConsumer == null) return;
        if (maxBytes <= 0) throw new IllegalArgumentException("Document limit must be positive");
        pendingBinaryDocumentReader = documentConsumer; pendingBinaryDocumentLimit = maxBytes;
        registerPendingSafOperation(PendingSafOperation.openBinary(documentConsumer, maxBytes));
        launchDocumentPicker(buildOpenDocIntent(mimeTypes), REQUEST_OPEN_BINARY_DOCUMENT, () -> pendingBinaryDocumentReader = null, "Failed to launch binary document open picker");
    }

    @Override public void requestTargetRestart() {
        if (Looper.myLooper() != Looper.getMainLooper()) { runOnUiThread(this::requestTargetRestart); return; }
        try { requestGboardRestart(); } catch (Throwable unavailable) { handleRestartFailure("Failed to request target restart", unavailable); }
    }

    @Override @SuppressWarnings("deprecation")
    public void openDocumentTree(String initialTreeUri, GboardPatchesSettingsContract.StringValueConsumer valueConsumer) {
        if (valueConsumer == null) return;
        pendingDocumentTreeConsumer = valueConsumer; registerPendingSafOperation(PendingSafOperation.openTree(valueConsumer));
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION | Intent.FLAG_GRANT_PREFIX_URI_PERMISSION);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && initialTreeUri != null && initialTreeUri.startsWith("content://")) {
            try { intent.putExtra("android.provider.extra.INITIAL_URI", Uri.parse(initialTreeUri)); } catch (Throwable ignored) {}
        }
        launchDocumentPicker(intent, REQUEST_OPEN_DOCUMENT_TREE, () -> pendingDocumentTreeConsumer = null, "Failed to launch document tree picker");
    }

    @Override public void requestRuntimePermission(String permission, GboardPatchesSettingsContract.BooleanValueConsumer resultConsumer) {
        if (Looper.myLooper() != Looper.getMainLooper()) { runOnUiThread(() -> requestRuntimePermission(permission, resultConsumer)); return; }
        if (permission == null || permission.trim().isEmpty() || resultConsumer == null) return;
        if (checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED) { resultConsumer.accept(true); return; }
        if (pendingPermissionConsumer != null) { resultConsumer.accept(false); return; }
        pendingPermissionConsumer = resultConsumer;
        try { requestPermissions(new String[] { permission }, REQUEST_RUNTIME_PERMISSION); }
        catch (Throwable t) { pendingPermissionConsumer = null; Log.w(TAG, "Failed to request runtime permission " + permission, t); resultConsumer.accept(false); }
    }

    @Override public void openAllFilesAccessSettings(String msg) {
        openSettingsWithFallback(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION, msg, "all files access settings");
    }

    @Override public void openBatteryOptimizationSettings(String msg) {
        openSettingsWithFallback(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS, msg, "battery optimization settings");
    }

    private void openSettingsWithFallback(String primary, String fallback, String msg, String label) {
        if (Looper.myLooper() != Looper.getMainLooper()) { runOnUiThread(() -> openSettingsWithFallback(primary, fallback, msg, label)); return; }
        try { startActivity(new Intent(primary).setData(Uri.parse("package:" + getPackageName()))); return; }
        catch (ActivityNotFoundException ignored) {} catch (Throwable t) { Log.w(TAG, "Failed to launch app " + label, t); }
        try { startActivity(new Intent(fallback)); }
        catch (Throwable t) { Log.w(TAG, "Failed to launch " + label, t); Toast.makeText(this, msg == null ? "" : msg, Toast.LENGTH_LONG).show(); }
    }

    @Override public void showMessage(String message) {
        if (Looper.myLooper() != Looper.getMainLooper()) { runOnUiThread(() -> showMessage(message)); return; }
        Toast.makeText(this, message == null ? "" : message, Toast.LENGTH_LONG).show();
    }

    @Override @SuppressWarnings("deprecation")
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CREATE_TEXT_DOCUMENT) handleCreateDocumentResult(PendingSafOperation.Kind.CREATE_TEXT, resultCode, data);
        else if (requestCode == REQUEST_OPEN_TEXT_DOCUMENT) handleOpenTextDocumentResult(resultCode, data);
        else if (requestCode == REQUEST_OPEN_DOCUMENT_TREE) handleOpenDocumentTreeResult(resultCode, data);
        else if (requestCode == REQUEST_CREATE_BINARY_DOCUMENT) handleCreateDocumentResult(PendingSafOperation.Kind.CREATE_BINARY, resultCode, data);
        else if (requestCode == REQUEST_OPEN_BINARY_DOCUMENT) handleOpenBinaryDocumentResult(resultCode, data);
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != REQUEST_RUNTIME_PERMISSION) return;
        var c = pendingPermissionConsumer; pendingPermissionConsumer = null;
        if (c != null) c.accept(grantResults != null && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED);
    }

    private View buildPreviewMediaCard(String dialogTitle, GboardPatchesSettingsContract.PreviewMedia previewMedia,
            boolean compact, List<VideoView> previewVideoViews, Runnable onCardClick) {
        int cardRadius = compact ? 20 : 24, mediaRadius = compact ? 12 : 16, inset = dp(compact ? 8 : 12);
        LinearLayout card = vCol(); card.setGravity(Gravity.CENTER_HORIZONTAL); card.setPadding(inset, inset, inset, dp(compact ? 10 : 12));
        card.setBackground(roundedRipple(palette.previewCard, cardRadius, palette.pressedOverlay)); card.setClickable(true); card.setFocusable(true);
        card.setContentDescription(text(R.string.gboard_patches_preview_open_fullscreen));
        card.setOnClickListener(view -> runSafely("open preview viewer", onCardClick));
        View content = null;
        if (previewMedia instanceof GboardPatchesSettingsContract.PreviewImage previewImage) {
            Bitmap bmp = decodePreviewBitmap(previewImage.getAssetPath());
            if (bmp != null) {
                ImageView iv = new AspectFitImageView(this, compact ? dp(260) : dp(400)); iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
                iv.setImageBitmap(bmp); String cap = previewImage.getCaption();
                iv.setContentDescription(cap != null && !cap.isEmpty() ? cap : dialogTitle); content = iv;
            }
        } else if (previewMedia instanceof GboardPatchesSettingsContract.PreviewVideo previewVideo) content = buildPreviewVideoView(dialogTitle, previewVideo, compact, previewVideoViews);
        FrameLayout frame = new FrameLayout(this); frame.setBackground(roundedBg(palette.mediaBackground, mediaRadius, 0, 0));
        GradientDrawable outline = roundedBg(Color.TRANSPARENT, mediaRadius, 0, 0); outline.setStroke(Math.max(1, dp(1)), palette.previewMediaStroke);
        frame.setForeground(outline); frame.setClipToOutline(true);
        boolean isImage = content instanceof ImageView;
        if (content != null) {
            ViewGroup.LayoutParams pLp = content.getLayoutParams();
            frame.addView(content, flp(pLp != null || !isImage ? ViewGroup.LayoutParams.MATCH_PARENT : ViewGroup.LayoutParams.WRAP_CONTENT,
                    pLp != null ? pLp.height : ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        } else {
            TextView ev = tv(text(R.string.gboard_patches_preview_load_failed), Color.argb(200, 255, 255, 255), 13f, null);
            ev.setGravity(Gravity.CENTER); frame.addView(ev, flp(ViewGroup.LayoutParams.MATCH_PARENT, dp(compact ? 96 : 140), Gravity.CENTER));
        }
        card.addView(frame, lpG(isImage ? ViewGroup.LayoutParams.WRAP_CONTENT : ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0f, Gravity.CENTER_HORIZONTAL));
        String caption = previewMedia.getCaption();
        if (caption != null && !caption.isEmpty()) {
            TextView cv = tv(caption, palette.textPrimary, compact ? 13f : 14f, mediumTypeface());
            cv.setGravity(Gravity.CENTER_HORIZONTAL); cv.setLineSpacing(0f, 1.15f);
            card.addView(cv, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0f, 0, compact ? 8 : 10, 0, 0));
        }
        return card;
    }

    private View buildPreviewVideoView(String dialogTitle, GboardPatchesSettingsContract.PreviewVideo previewVideo,
            boolean compact, List<VideoView> previewVideoViews) {
        String path = previewVideo == null ? null : previewVideo.getAssetPath();
        File cacheFile = path == null || path.isEmpty() ? null : materializePreviewVideoAsset(path);
        if (cacheFile == null) return null;
        FrameLayout container = new FrameLayout(this); container.setForegroundGravity(Gravity.CENTER);
        container.setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, compact ? dp(160) : dp(240)));
        VideoView vv = new VideoView(this); vv.setVideoURI(Uri.fromFile(cacheFile)); vv.setContentDescription(dialogTitle);
        vv.setOnPreparedListener(mp -> {
            try { mp.setVolume(0f, 0f); mp.setLooping(true); updatePreviewVideoContainerHeight(container, mp.getVideoWidth(), mp.getVideoHeight(), compact); }
            catch (Throwable t) { Log.w(TAG, "Failed to configure preview video playback", t); }
            try { vv.start(); } catch (Throwable t) { Log.w(TAG, "Failed to start preview video playback", t); }
        });
        vv.setOnErrorListener((mp, what, extra) -> {
            Log.w(TAG, "Failed to prepare preview video asset: " + previewVideo.getAssetPath() + ", what=" + what + ", extra=" + extra);
            container.post(() -> {
                container.removeAllViews();
                TextView ev = tv(text(R.string.gboard_patches_preview_load_failed), Color.argb(200, 255, 255, 255), 13f, null);
                ev.setGravity(Gravity.CENTER); container.addView(ev, flp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
            });
            return true;
        });
        container.addView(vv, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        previewVideoViews.add(vv); return container;
    }

    private void updatePreviewVideoContainerHeight(FrameLayout c, int vw, int vh, boolean compact) {
        if (c == null || vw <= 0 || vh <= 0) return;
        int maxH = compact ? dp(220) : dp(420), minH = compact ? dp(96) : dp(140);
        c.post(() -> {
            int cw = c.getWidth();
            if (cw <= 0 && c.getParent() instanceof View p) cw = p.getWidth();
            if (cw <= 0) { int dw = c.getResources().getDisplayMetrics().widthPixels; cw = compact ? (dw - dp(50)) / 2 : dw - dp(40); }
            int targetH = Math.max(minH, Math.min(maxH, Math.round((float) cw * ((float) vh / vw))));
            ViewGroup.LayoutParams lp = c.getLayoutParams();
            if (lp == null || lp.height == targetH || lp.height == ViewGroup.LayoutParams.MATCH_PARENT) return;
            lp.height = targetH; c.setLayoutParams(lp);
            if (c.getParent() instanceof View p) p.requestLayout();
        });
    }

    private Bitmap decodePreviewBitmap(String assetPath) {
        try (InputStream in = getAssets().open(assetPath)) { return BitmapFactory.decodeStream(in); }
        catch (Throwable t) { Log.w(TAG, "Failed to load preview asset: " + assetPath, t); return null; }
    }

    private File materializePreviewVideoAsset(String assetPath) {
        if (assetPath == null || assetPath.isEmpty()) return null;
        try {
            File dir = new File(getCacheDir(), "preview-videos");
            if (!dir.exists() && !dir.mkdirs()) { Log.w(TAG, "Failed to create preview video cache directory: " + dir.getAbsolutePath()); return null; }
            File out = new File(dir, sanitizePreviewAssetFileName(assetPath, resolveAppLastUpdateTime()));
            if (out.isFile() && out.length() > 0L) return out;
            File tmp = File.createTempFile("preview-", ".tmp", dir);
            try {
                try (InputStream in = getAssets().open(assetPath); FileOutputStream fos = new FileOutputStream(tmp, false)) {
                    byte[] buf = new byte[8192]; int r; while ((r = in.read(buf)) >= 0) fos.write(buf, 0, r);
                    fos.flush();
                }
                if (tmp.length() <= 0L) { tmp.delete(); return null; }
                if (!tmp.renameTo(out)) { tmp.delete(); return out.isFile() && out.length() > 0L ? out : null; }
                return out;
            } catch (Throwable t) { tmp.delete(); throw t; }
        } catch (Throwable t) { Log.w(TAG, "Failed to materialize preview video asset: " + assetPath, t); return null; }
    }

    private long resolveAppLastUpdateTime() {
        try { PackageManager pm = getPackageManager(); return pm == null ? 0L : pm.getPackageInfo(getPackageName(), 0).lastUpdateTime; }
        catch (Throwable ignored) { return 0L; }
    }

    private static String sanitizePreviewAssetFileName(String assetPath) { return sanitizePreviewAssetFileName(assetPath, 0L); }

    private static String sanitizePreviewAssetFileName(String assetPath, long appUpdateTime) {
        String norm = assetPath.replace('\\', '/'); while (norm.startsWith("/")) norm = norm.substring(1);
        int slash = norm.lastIndexOf('/'); String raw = slash >= 0 ? norm.substring(slash + 1) : norm;
        StringBuilder leaf = new StringBuilder();
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            leaf.append(((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '.' || c == '_' || c == '-') ? c : '_');
        }
        while (leaf.length() > 0 && leaf.charAt(0) == '.') leaf.deleteCharAt(0);
        String name = leaf.length() == 0 ? "preview-video.mp4" : leaf.toString();
        if (name.length() > 64) name = name.substring(name.length() - 64);
        return sha256HexPrefix(appUpdateTime + "\0" + norm, 16) + "-" + name;
    }

    private static String sha256HexPrefix(String value, int hexChars) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(hexChars);
            for (int i = 0; i < d.length && hex.length() < hexChars; i++) {
                int u = d[i] & 0xff; hex.append(Character.forDigit(u >>> 4, 16));
                if (hex.length() < hexChars) hex.append(Character.forDigit(u & 0x0f, 16));
            }
            return hex.toString();
        } catch (Throwable ignored) { return Integer.toHexString(value.hashCode()); }
    }

    private void handleCreateDocumentResult(PendingSafOperation.Kind kind, int resultCode, Intent data) {
        PendingSafOperation restored = consumePendingSafOperation(kind);
        PendingSafOperation pending = kind == PendingSafOperation.Kind.CREATE_TEXT ? pendingTextWrite : pendingBinaryWrite;
        if (kind == PendingSafOperation.Kind.CREATE_TEXT) pendingTextWrite = null; else pendingBinaryWrite = null;
        if (pending == null) pending = restored;
        if (resultCode != RESULT_OK || data == null || data.getData() == null || pending == null) return;
        try (OutputStream out = getContentResolver().openOutputStream(data.getData(), "wt")) {
            if (out == null) throw new IOException("Content resolver returned null output stream.");
            out.write(pending.binaryData != null ? pending.binaryData : (pending.text != null ? pending.text : "").getBytes(StandardCharsets.UTF_8));
            out.flush(); if (pending.completionAction != null) pending.completionAction.run();
        } catch (Throwable t) { Log.w(TAG, "Failed to write selected document", t); Toast.makeText(this, DOCUMENT_WRITE_FAILED, Toast.LENGTH_SHORT).show(); }
    }

    private void handleOpenTextDocumentResult(int resultCode, Intent data) {
        PendingSafOperation restored = consumePendingSafOperation(PendingSafOperation.Kind.OPEN_TEXT);
        var reader = pendingTextDocumentReader; pendingTextDocumentReader = null;
        if (reader == null && restored != null) reader = restored.textReader;
        Uri uri = selectedDocumentUri(data);
        if (resultCode != RESULT_OK || uri == null || reader == null) return;
        var finalReader = reader;
        executeBoundedDocumentRead(() -> {
            try {
                if (isFinishing() || isDestroyed()) return;
                String content = readTextDocument(uri);
                if (Thread.currentThread().isInterrupted() || isFinishing() || isDestroyed()) return;
                runOnUiThread(() -> {
                    try { if (!isFinishing() && !isDestroyed()) finalReader.accept(content); }
                    catch (Throwable t) { Log.w(TAG, "Failed to handle selected document", t); Toast.makeText(this, DOCUMENT_READ_FAILED, Toast.LENGTH_SHORT).show(); }
                });
            } catch (Throwable t) { reportDocumentReadFailure("Failed to read selected document", t, false); }
        }, t -> reportDocumentReadFailure("Failed to read selected document", t, false));
    }

    private void handleOpenBinaryDocumentResult(int resultCode, Intent data) {
        PendingSafOperation restored = consumePendingSafOperation(PendingSafOperation.Kind.OPEN_BINARY);
        var reader = pendingBinaryDocumentReader; pendingBinaryDocumentReader = null;
        int maxBytes = pendingBinaryDocumentLimit; pendingBinaryDocumentLimit = Integer.MAX_VALUE;
        if (reader == null && restored != null) { reader = restored.binaryReader; maxBytes = restored.binaryMaxBytes; }
        Uri uri = selectedDocumentUri(data);
        if (resultCode != RESULT_OK || uri == null || reader == null) return;
        var finalReader = reader; int finalMax = maxBytes;
        Runnable read = () -> {
            try {
                if (finalMax != Integer.MAX_VALUE && (isFinishing() || isDestroyed())) return;
                var doc = new GboardPatchesSettingsContract.BinaryDocument(queryDisplayName(uri), getContentResolver().getType(uri), readBinaryDocument(uri, finalMax));
                if (finalMax != Integer.MAX_VALUE && (Thread.currentThread().isInterrupted() || isFinishing() || isDestroyed())) return;
                finalReader.accept(doc);
            } catch (Throwable t) { reportDocumentReadFailure("Failed to read selected binary document", t, true); }
        };
        if (finalMax == Integer.MAX_VALUE) read.run();
        else executeBoundedDocumentRead(read, t -> reportDocumentReadFailure("Failed to read selected binary document", t, true));
    }

    private void executeBoundedDocumentRead(Runnable readTask, java.util.function.Consumer<Throwable> onFailure) {
        try { if (!isFinishing() && !isDestroyed()) boundedDocumentExecutor.execute(readTask); } catch (Throwable failure) { onFailure.accept(failure); }
    }

    private void reportDocumentReadFailure(String logMessage, Throwable failure, boolean useShowMessage) {
        try { Log.w(TAG, logMessage, failure); } catch (Throwable ignored) {}
        try {
            runOnUiThread(() -> {
                try {
                    if (!isFinishing() && !isDestroyed()) {
                        if (useShowMessage) showMessage(DOCUMENT_READ_FAILED);
                        else Toast.makeText(this, DOCUMENT_READ_FAILED, Toast.LENGTH_SHORT).show();
                    }
                } catch (Throwable ignored) {}
            });
        } catch (Throwable ignored) {}
    }

    private static Uri selectedDocumentUri(Intent data) {
        if (data == null) return null;
        if (data.getData() != null) return data.getData();
        ClipData cd = data.getClipData();
        return cd != null && cd.getItemCount() > 0 && cd.getItemAt(0) != null ? cd.getItemAt(0).getUri() : null;
    }

    private String queryDisplayName(Uri uri) {
        try (Cursor c = getContentResolver().query(uri, new String[] { OpenableColumns.DISPLAY_NAME }, null, null, null)) {
            if (c != null && c.moveToFirst()) { int idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME); if (idx >= 0) return c.getString(idx); }
        } catch (Throwable ignored) {}
        return uri.getLastPathSegment();
    }

    private byte[] readUriBytes(Uri uri, int maxBytes, int bufferSize, String sizeMessage) throws IOException {
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            if (in == null) throw new IOException("Content resolver returned null input stream.");
            ByteArrayOutputStream out = new ByteArrayOutputStream(); byte[] buf = new byte[bufferSize]; int read;
            while ((read = in.read(buf)) >= 0) { if (read > maxBytes - out.size()) throw new IOException(sizeMessage); out.write(buf, 0, read); }
            return out.toByteArray();
        }
    }

    private byte[] readBinaryDocument(Uri uri, int maxBytes) throws IOException { return readUriBytes(uri, maxBytes, 8192, "Selected document exceeds size limit"); }
    private String readTextDocument(Uri uri) throws IOException { return readTextDocument(uri, MAX_TEXT_DOCUMENT_BYTES); }
    private String readTextDocument(Uri uri, int maxBytes) throws IOException { return new String(readUriBytes(uri, maxBytes, 4096, "Selected text document exceeds size limit."), StandardCharsets.UTF_8); }

    private void handleOpenDocumentTreeResult(int resultCode, Intent data) {
        PendingSafOperation restored = consumePendingSafOperation(PendingSafOperation.Kind.OPEN_TREE);
        var consumer = pendingDocumentTreeConsumer; pendingDocumentTreeConsumer = null;
        if (consumer == null && restored != null) consumer = restored.treeConsumer;
        if (resultCode != RESULT_OK || data == null || data.getData() == null || consumer == null) return;
        Uri treeUri = data.getData();
        int grant = data.getFlags() & (Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        if ((grant & Intent.FLAG_GRANT_READ_URI_PERMISSION) == 0) return;
        try { getContentResolver().takePersistableUriPermission(treeUri, grant); consumer.accept(treeUri.toString()); }
        catch (Throwable t) { Log.w(TAG, "Failed to persist selected document tree", t); Toast.makeText(this, DOCUMENT_PICKER_FAILED, Toast.LENGTH_SHORT).show(); }
    }

    private void configureWindow() {
        if (getActionBar() != null) getActionBar().hide();
        Window w = getWindow();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) w.setDecorFitsSystemWindows(false);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) { w.setStatusBarColor(palette.windowBackground); w.setNavigationBarColor(palette.windowBackground); }
        configureSystemBarsAppearance(w);
    }

    @Override public void onAttachedToWindow() {
        super.onAttachedToWindow();
        try { configureSystemBarsAppearance(getWindow()); } catch (Throwable t) { Log.w(TAG, "Failed to configure patches settings system bars", t); }
    }

    @SuppressWarnings("deprecation")
    private void configureSystemBarsAppearance(Window w) {
        if (w == null || palette == null) return;
        boolean light = !palette.nightMode;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && w.getInsetsController() != null) {
            int mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            w.getInsetsController().setSystemBarsAppearance(light ? mask : 0, mask);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            View dv = w.getDecorView(); int flags = dv.getSystemUiVisibility();
            int lf = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O ? View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR : 0);
            dv.setSystemUiVisibility(light ? flags | lf : flags & ~lf);
        }
    }

    private View buildContentView() {
        FrameLayout root = new FrameLayout(this); root.setBackgroundColor(palette.windowBackground);
        root.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        LinearLayout shell = vCol();
        shell.setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.addView(shell); shell.addView(buildToolbar());
        contentScrollView = new ScrollView(this); contentScrollView.setClipToPadding(false); contentScrollView.setFillViewport(true);
        contentScrollView.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS); contentScrollView.setLayoutParams(lp(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        contentColumn = vCol(); contentColumn.setPadding(dp(16), 0, dp(16), dp(16)); contentColumn.setLayoutParams(lpWrapMatch());
        headerCardView = buildLargeTitleBlock(); contentColumn.addView(headerCardView);
        panelContainer = vCol(); panelContainer.setLayoutParams(lpWrapMatch()); contentColumn.addView(panelContainer);
        contentScrollView.addView(contentColumn);
        contentScrollView.setOnScrollChangeListener((v, sx, sy, osx, osy) -> updateToolbarChrome(sy > dp(TOOLBAR_SCROLLED_THRESHOLD_DP)));
        contentScrollView.setOnTouchListener((v, event) -> { if (event.getActionMasked() == MotionEvent.ACTION_DOWN) cancelPendingScrollRestore(); return false; });
        shell.addView(contentScrollView);
        screenActionContainer = vCol(); screenActionContainer.setPadding(dp(16), dp(8), dp(16), dp(16)); screenActionContainer.setVisibility(View.GONE);
        screenActionContainer.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> updateScreenActionObstruction());
        shell.addView(screenActionContainer, lpWrapMatch());
        keyboardPreviewController = new GboardKeyboardPreviewController(this, this::targetSettingsPackages,
                this::onManagedDialogShown, this::onKeyboardPreviewDismissed, palette.accentContainer, palette.onAccentContainer);
        keyboardPreviewController.attachTo(root);
        return root;
    }

    private View buildToolbar() {
        toolbarView = hRow(4, 0, 12, 0, 0, false); toolbarView.setClickable(false); toolbarView.setFocusable(false);
        toolbarView.setBackgroundColor(palette.windowBackground); toolbarView.setLayoutParams(lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(TOOLBAR_HEIGHT_DP)));
        toolbarTitleView = tv(null, palette.textPrimary, 22f, Typeface.DEFAULT); toolbarTitleView.setSingleLine(true); toolbarTitleView.setEllipsize(TextUtils.TruncateAt.END);
        toolbarTitleView.setAlpha(0f); toolbarTitleView.setTranslationY(dp(6)); toolbarTitleView.setLayoutParams(lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        toolbarActionsView = new LinearLayout(this); toolbarActionsView.setOrientation(LinearLayout.HORIZONTAL); toolbarActionsView.setGravity(Gravity.CENTER_VERTICAL);
        toolbarSearchArea = new FrameLayout(this); toolbarSearchArea.setLayoutParams(lp(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        toolbarLeadingRow = new LinearLayout(this); toolbarLeadingRow.setOrientation(LinearLayout.HORIZONTAL); toolbarLeadingRow.setGravity(Gravity.CENTER_VERTICAL);
        toolbarLeadingRow.setPadding(0, 0, dp(48), 0);
        toolbarLeadingRow.addView(buildBackButton()); toolbarLeadingRow.addView(toolbarTitleView); toolbarLeadingRow.addView(toolbarActionsView);
        toolbarSearchArea.addView(toolbarLeadingRow, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        toolbarSearchArea.addView(buildSearchPill(), flp(ViewGroup.LayoutParams.MATCH_PARENT, dp(SEARCH_PILL_HEIGHT_DP), Gravity.CENTER_VERTICAL));
        toolbarSearchArea.addView(buildSearchToggleButton(), flp(dp(48), dp(48), Gravity.END | Gravity.CENTER_VERTICAL));
        toolbarSearchArea.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> { if (r - l != or - ol) v.post(() -> applySearchMorph(searchMorphProgress)); });
        toolbarView.addView(toolbarSearchArea); toolbarView.addView(buildRestartButton());
        return toolbarView;
    }

    private ImageView buildToolbarIcon(int icon, int color) {
        ImageView v = new ImageView(this); v.setImageDrawable(createIcon(icon, color)); v.setScaleType(ImageView.ScaleType.CENTER); return v;
    }

    private View buildSearchToggleButton() {
        searchToggleButton = buildToolbarIcon(GboardPatchesIcons.SEARCH, palette.textPrimary);
        searchToggleButton.setBackground(buildRippleDrawable(dp(24))); searchToggleButton.setClickable(true); searchToggleButton.setFocusable(true);
        String label = text(R.string.gboard_patches_search_hint);
        searchToggleButton.setContentDescription(label); searchToggleButton.setTooltipText(label);
        searchToggleButton.setOnClickListener(view -> { if (isSearching()) { hideSearchKeyboard(); navigateBack(); } else openSearch(); });
        return searchToggleButton;
    }

    private View buildSearchPill() {
        searchPill = new LinearLayout(this); searchPill.setOrientation(LinearLayout.HORIZONTAL); searchPill.setGravity(Gravity.CENTER_VERTICAL);
        searchPill.setPadding(dp(12), 0, dp(48 + SEARCH_PILL_GAP_DP), 0); searchPill.setBackground(roundedBg(palette.surface, 0, 0, 0));
        searchPill.setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View v, Outline o) {
                float circle = v.getHeight(), end = v.getWidth() - (dp(48) - circle) / 2f, p = searchMorphProgress;
                float far = circle + (end - circle) * p, near = (circle + dp(SEARCH_PILL_GAP_DP)) * p;
                o.setRoundRect(Math.round(end - far), 0, Math.round(end - near), v.getHeight(), circle / 2f);
            }
        });
        searchPill.setClipToOutline(true); searchPill.setVisibility(View.INVISIBLE);
        ImageView icon = buildToolbarIcon(GboardPatchesIcons.SEARCH, palette.textSecondary); icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        searchPill.addView(icon, lp(dp(24), dp(24)));
        searchField = new EditText(this); searchField.setSingleLine(true); searchField.setBackground(null); searchField.setPadding(dp(8), 0, dp(4), 0);
        searchField.setTextColor(palette.textPrimary); searchField.setHintTextColor(palette.textSecondary); searchField.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f);
        searchField.setHint(text(R.string.gboard_patches_search_hint)); searchField.setImeOptions(EditorInfo.IME_ACTION_SEARCH | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        searchField.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        searchField.setOnEditorActionListener((v, id, ev) -> { if (id == EditorInfo.IME_ACTION_SEARCH) { hideSearchKeyboard(); return true; } return false; });
        searchField.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { onSearchQueryChanged(s.toString()); }
        });
        searchPill.addView(searchField, lp(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        searchClearButton = buildToolbarIcon(GboardPatchesIcons.CLOSE, palette.textSecondary); searchClearButton.setBackground(buildRippleDrawable(dp(20)));
        searchClearButton.setClickable(true); searchClearButton.setFocusable(true); searchClearButton.setContentDescription(text(R.string.gboard_patches_search_clear));
        searchClearButton.setVisibility(View.GONE); searchClearButton.setOnClickListener(v -> { searchField.setText(""); showSearchKeyboard(); });
        searchPill.addView(searchClearButton, lp(dp(40), dp(40)));
        return searchPill;
    }

    private Paint strokePaint(float widthDp) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG); p.setStyle(Paint.Style.STROKE); p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeJoin(Paint.Join.ROUND);
        p.setStrokeWidth(getResources().getDisplayMetrics().density * widthDp); return p;
    }

    private View buildRestartButton() {
        String restartLabel = text(R.string.gboard_patches_restart_action);
        FrameLayout container = new FrameLayout(this); container.setLayoutParams(new LinearLayout.LayoutParams(dp(48), dp(48)));
        restartButton = new View(this) {
            private final Paint paint = strokePaint(1.8f); private final Path path = new Path();
            @Override protected void onDraw(Canvas canvas) {
                super.onDraw(canvas);
                float iconSize = getResources().getDisplayMetrics().density * 24f, l = (getWidth() - iconSize) / 2f, t = (getHeight() - iconSize) / 2f, s = iconSize / 24f;
                paint.setColor(restartPendingCount > 0 ? palette.restartPending : palette.accent);
                path.reset();
                path.moveTo(l + 4.48f * s, t + 14.5f * s);
                path.cubicTo(l + 5.6f * s, t + 17.7f * s, l + 8.65f * s, t + 20f * s, l + 12.25f * s, t + 20f * s);
                path.cubicTo(l + 16.8f * s, t + 20f * s, l + 20.5f * s, t + 16.3f * s, l + 20.5f * s, t + 11.75f * s);
                path.cubicTo(l + 20.5f * s, t + 7.2f * s, l + 16.8f * s, t + 3.5f * s, l + 12.25f * s, t + 3.5f * s);
                path.cubicTo(l + 8.55f * s, t + 3.5f * s, l + 5.55f * s, t + 5.95f * s, l + 4.5f * s, t + 9.5f * s);
                canvas.drawPath(path, paint);
                path.reset(); path.moveTo(l + 4.5f * s, t + 4.5f * s); path.lineTo(l + 4.5f * s, t + 9.5f * s); path.lineTo(l + 9.5f * s, t + 9.5f * s);
                canvas.drawPath(path, paint);
            }
        };
        restartButton.setContentDescription(restartLabel); restartButton.setBackground(buildRippleDrawable(dp(24)));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) restartButton.setTooltipText(restartLabel);
        else restartButton.setOnLongClickListener(v -> { try { Toast.makeText(this, String.valueOf(v.getContentDescription()), Toast.LENGTH_SHORT).show(); } catch (Throwable ignored) {} return true; });
        restartButton.setOnClickListener(view -> requestGboardRestart());
        container.addView(restartButton, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        restartBadgeView = tv(null, palette.onRestartPending, 10.5f, Typeface.create("sans-serif-medium", Typeface.BOLD));
        restartBadgeView.setGravity(Gravity.CENTER); restartBadgeView.setIncludeFontPadding(false);
        restartBadgeView.setMinWidth(dp(18)); restartBadgeView.setMinHeight(dp(18)); restartBadgeView.setPadding(dp(5), 0, dp(5), 0);
        restartBadgeView.setBackground(roundedBg(palette.restartPending, 9, palette.windowBackground, 2));
        restartBadgeView.setClickable(false); restartBadgeView.setFocusable(false);
        restartBadgeView.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO); restartBadgeView.setVisibility(View.GONE);
        FrameLayout.LayoutParams bLp = flp(ViewGroup.LayoutParams.WRAP_CONTENT, dp(18), Gravity.TOP | Gravity.END);
        bLp.topMargin = dp(5); bLp.setMarginEnd(dp(3)); container.addView(restartBadgeView, bLp);
        applyRestartPendingCount(GboardRestartPendingChanges.pendingCount(), false);
        return container;
    }

    private void applyRestartPendingCount(int pendingCount, boolean animate) {
        try {
            restartPendingCount = Math.max(0, pendingCount); if (restartButton == null || restartBadgeView == null) return;
            boolean hasPending = restartPendingCount > 0; restartButton.invalidate();
            String label = hasPending ? GboardSettingsText.quantity(this, R.plurals.gboard_patches_restart_action_pending, restartPendingCount) : text(R.string.gboard_patches_restart_action);
            restartButton.setContentDescription(label);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) restartButton.setTooltipText(label);
            boolean wasVisible = restartBadgeView.getVisibility() == View.VISIBLE;
            if (!hasPending) { restartBadgeView.animate().cancel(); restartBadgeView.setVisibility(View.GONE); return; }
            restartBadgeView.setText(restartPendingCount > 99 ? "99+" : Integer.toString(restartPendingCount)); restartBadgeView.setVisibility(View.VISIBLE);
            if (animate && !wasVisible) {
                restartBadgeView.setScaleX(0.4f); restartBadgeView.setScaleY(0.4f);
                restartBadgeView.animate().scaleX(1f).scaleY(1f).setDuration(180L).setInterpolator(new OvershootInterpolator(2f)).start();
            } else if (!animate) { restartBadgeView.setScaleX(1f); restartBadgeView.setScaleY(1f); }
        } catch (Throwable throwable) { Log.w(TAG, "Failed to update pending restart badge", throwable); }
    }

    private void scheduleRestartCrashRecoveryGuardRestore() {
        try {
            Context app = getApplicationContext(); Context restoreContext = app != null ? app : this;
            boolean scheduled = screenRefreshHandler.postDelayed(
                    () -> restoreRestartCrashRecoveryGuard(restoreContext), RESTART_CRASH_RECOVERY_RESTORE_DELAY_MS);
            if (!scheduled) Log.w(TAG, "Failed to schedule Gboard crash recovery cleanup restoration");
        } catch (Throwable t) { try { Log.w(TAG, "Failed to defer Gboard crash recovery cleanup restoration", t); } catch (Throwable ignored) {} }
    }

    private void restoreRestartCrashRecoveryGuard(Context c) {
        try { if (!GboardRestartCrashRecoveryGuard.restoreIfPending(c)) Log.w(TAG, "Failed to restore Gboard crash recovery cleanup setting"); }
        catch (Throwable t) { try { Log.w(TAG, "Failed to run Gboard crash recovery cleanup restoration", t); } catch (Throwable ignored) {} }
    }

    private void requestGboardRestart() {
        try {
            var state = settingsOrchestrator.snapshot();
            ArrayList<String> navPath = GboardPatchesNavigationPath.capture(state.getBackStack(), state.getCurrent());
            Context app = getApplicationContext(); Context restartContext = app != null ? app : this;
            if (!GboardRestartCrashRecoveryGuard.prepare(restartContext)) { handleRestartFailure("Failed to prepare safe Gboard restart", null); return; }
            setRestartButtonPending(true);
            if (!screenRefreshHandler.postDelayed(() -> {
                try {
                    Context context = restartContext;
                    Intent restartIntent = Intent.makeRestartActivityTask(new ComponentName(context, GboardPatchesSettingsActivity.class));
                    restartIntent.putStringArrayListExtra(EXTRA_NAVIGATION_PATH, navPath);
                    restartIntent.setPackage(context.getPackageName()); context.startActivity(restartIntent); System.exit(0);
                } catch (Throwable throwable) { handleRestartFailure("Failed to cold restart Gboard", throwable); }
            }, RESTART_DELAY_MS)) handleRestartFailure("Failed to schedule Gboard restart", null);
        } catch (Throwable throwable) { handleRestartFailure("Failed to request Gboard restart", throwable); }
    }

    private void setRestartButtonPending(boolean pending) {
        try {
            if (!pending) {
                if (restartButtonAnimator != null) { restartButtonAnimator.cancel(); restartButtonAnimator = null; }
                if (restartButton != null) restartButton.setRotation(0f);
            }
            if (restartButton == null) return;
            restartButton.setEnabled(!pending); restartButton.setAlpha(1f);
            if (pending) {
                if (restartButtonAnimator != null) restartButtonAnimator.cancel();
                restartButtonAnimator = ObjectAnimator.ofFloat(restartButton, View.ROTATION, 0f, -360f);
                restartButtonAnimator.setDuration(RESTART_ICON_ROTATION_DURATION_MS);
                restartButtonAnimator.setInterpolator(new LinearInterpolator());
                restartButtonAnimator.setRepeatCount(ValueAnimator.INFINITE);
                restartButtonAnimator.start();
            }
        } catch (Throwable t) { try { Log.w(TAG, "Failed to update Gboard restart action", t); } catch (Throwable ignored) {} }
    }

    private void handleRestartFailure(String message, Throwable throwable) {
        try { if (!GboardRestartCrashRecoveryGuard.restoreIfPending(this)) Log.w(TAG, "Failed to roll back Gboard restart guard"); }
        catch (Throwable ignored) {} // A restart failure must never escape into the host app.
        try { Log.w(TAG, message, throwable); } catch (Throwable ignored) {}
        setRestartButtonPending(false);
        try { Toast.makeText(this, text(R.string.gboard_patches_restart_failed), Toast.LENGTH_LONG).show(); }
        catch (Throwable nt) { try { Log.w(TAG, "Failed to show Gboard restart error", nt); } catch (Throwable ignored) {} }
    }

    private View buildBackButton() {
        View btn = new View(this) {
            private final Paint paint = strokePaint(2.15f); private final Path path = new Path();
            @Override protected void onDraw(Canvas canvas) {
                super.onDraw(canvas);
                float iconSize = getResources().getDisplayMetrics().density * 24f, l = (getWidth() - iconSize) / 2f, t = (getHeight() - iconSize) / 2f, s = iconSize / 24f;
                paint.setColor(palette.textPrimary); path.reset();
                path.moveTo(l + 19.5f * s, t + 12f * s); path.lineTo(l + 7.8f * s, t + 12f * s);
                path.moveTo(l + 12.9f * s, t + 7f * s); path.lineTo(l + 7.8f * s, t + 12f * s); path.lineTo(l + 12.9f * s, t + 17f * s);
                canvas.drawPath(path, paint);
            }
        };
        btn.setContentDescription(text(R.string.gboard_patches_navigate_up));
        btn.setLayoutParams(lp(dp(48), dp(48))); btn.setBackground(buildRippleDrawable(dp(24)));
        btn.setOnClickListener(view -> goBackOrFinish()); return btn;
    }

    private View buildLargeTitleBlock() {
        LinearLayout block = vCol(); block.setPadding(dp(20), dp(18), dp(20), dp(18));
        block.setLayoutParams(lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0f, 0, 8, 0, 6));
        headerBadgeView = tv(null, palette.accent, 11f, Typeface.create("sans-serif-medium", Typeface.BOLD));
        headerBadgeView.setAllCaps(true); headerBadgeView.setLetterSpacing(0.08f); headerBadgeView.setPadding(dp(10), dp(4), dp(10), dp(4));
        headerBadgeView.setLayoutParams(lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0f, 0, 0, 0, 10));
        headerTitleView = tv(null, palette.textPrimary, LARGE_TITLE_SP, Typeface.create("sans-serif-medium", Typeface.BOLD));
        headerTitleView.setLayoutParams(lpWrapMatch());
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) headerTitleView.setAccessibilityHeading(true);
        headerSummaryView = tv(null, palette.textSecondary, 13.5f, null); headerSummaryView.setLineSpacing(0f, 1.15f);
        headerSummaryView.setLayoutParams(lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0f, 0, 6, 0, 0));
        block.addView(headerBadgeView); block.addView(headerTitleView); block.addView(headerSummaryView); return block;
    }

    private void applyHeaderChrome(boolean rootScreen, String badgeText) {
        if (headerCardView == null || headerBadgeView == null || headerTitleView == null) return;
        if (rootScreen) {
            GradientDrawable hero = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[] { Color.parseColor("#FF0B1F3B"), Color.parseColor("#FF1B5E99") });
            hero.setCornerRadius(dp(20)); hero.setStroke(dp(1), Color.parseColor("#4D38BDF8"));
            headerCardView.setBackground(hero); headerCardView.setPadding(dp(20), dp(18), dp(20), dp(18));
            headerBadgeView.setText("RAMBLER BANGLA · v" + BuildConfig.PATCH_VERSION); headerBadgeView.setTextColor(Color.parseColor("#FFFCD34D"));
            headerBadgeView.setBackground(roundedBg(Color.parseColor("#29F59E0B"), 999, Color.parseColor("#73F59E0B"), 1));
            headerBadgeView.setVisibility(View.VISIBLE);
            headerTitleView.setTextColor(Color.WHITE); headerSummaryView.setTextColor(Color.parseColor("#FFCBD5E1"));
        } else {
            headerCardView.setBackground(null); headerCardView.setPadding(dp(4), dp(12), dp(4), dp(6));
            if (!TextUtils.isEmpty(badgeText)) {
                headerBadgeView.setText(badgeText); headerBadgeView.setTextColor(palette.accent);
                headerBadgeView.setBackground(roundedBg(palette.accentContainer, 999, 0, 0)); headerBadgeView.setVisibility(View.VISIBLE);
            } else headerBadgeView.setVisibility(View.GONE);
            headerTitleView.setTextColor(palette.textPrimary); headerSummaryView.setTextColor(palette.textSecondary);
        }
    }

    private boolean isShowingRootScreen() { return settingsOrchestrator.snapshot().getCurrent() == null; }
    List<GboardPatchesSettingsContract.Feature> searchRoots() { ensureFeaturesInitialized(); return features; }
    private boolean isSearching() { return searchFeature != null && settingsOrchestrator.snapshot().getCurrent() == searchFeature; }

    private void openSearch() {
        if (searchFeature == null) searchFeature = new GboardSettingsSearchFeature(this);
        searchFeature.resetEngine();
        var state = settingsOrchestrator.snapshot();
        int searchIndex = state.getBackStack().indexOf(searchFeature);
        if (searchIndex >= 0) {
            int restored = 0; for (int d = state.getBackStack().size(); d > searchIndex; d--) restored = scrollState.leaveFeature(false);
            requestScrollPositionOnNextScreenApply(restored);
            applyOrchestration(settingsOrchestrator.accept(GboardPatchesSettingsOrchestrator.Event.replacePath(new ArrayList<>(state.getBackStack().subList(0, searchIndex + 1)))));
        } else if (state.getCurrent() != searchFeature) {
            searchFeature.setQuery(""); searchField.setText(""); searchResults.clearCache(); openFeature(searchFeature);
        }
        setSearchOpen(true, true); showSearchKeyboard();
    }

    private void onSearchQueryChanged(String query) {
        if (searchFeature == null || !isSearching() || query.equals(searchFeature.getQuery())) return;
        searchFeature.setQuery(query); searchClearButton.setVisibility(query.isEmpty() ? View.GONE : View.VISIBLE); initializeFeaturesAndRenderSafely();
    }

    void openSearchResult(GboardSettingsSearchEngine.Result result) {
        List<GboardPatchesSettingsContract.Feature> path = result.getFeaturePath(); if (path.isEmpty()) return;
        hideSearchKeyboard(); var target = path.get(path.size() - 1); searchHighlightTarget = null;
        if (result.getEntry().isPage()) { pendingSearchHighlightTitle = null; runSafely("open search result", () -> target.openRootEntry(featureHost())); return; }
        pendingSearchHighlightTitle = result.getTitle(); openFeature(target);
    }

    private void setSearchOpen(boolean open, boolean animate) {
        if (searchPill == null || open == searchMorphOpen) return;
        searchMorphOpen = open;
        String label = text(open ? R.string.gboard_patches_search_close : R.string.gboard_patches_search_hint);
        searchToggleButton.setImageDrawable(createIcon(open ? GboardPatchesIcons.CLOSE : GboardPatchesIcons.SEARCH, palette.textPrimary));
        searchToggleButton.setContentDescription(label); searchToggleButton.setTooltipText(label);
        if (searchMorphAnimator != null) searchMorphAnimator.cancel();
        float target = open ? 1f : 0f;
        if (!animate) { applySearchMorph(target); return; }
        searchMorphAnimator = ValueAnimator.ofFloat(searchMorphProgress, target);
        searchMorphAnimator.setDuration(Math.round(SEARCH_MORPH_DURATION_MS * Math.abs(target - searchMorphProgress)));
        searchMorphAnimator.setInterpolator(new PathInterpolator(0.2f, 0f, 0f, 1f));
        searchMorphAnimator.addUpdateListener(a -> applySearchMorph((float) a.getAnimatedValue())); searchMorphAnimator.start();
    }

    private void applySearchMorph(float p) {
        searchMorphProgress = p; if (searchPill == null || toolbarSearchArea == null) return;
        int width = toolbarSearchArea.getWidth();
        searchPill.setVisibility(p > 0f ? View.VISIBLE : View.INVISIBLE); searchPill.setAlpha(Math.min(1f, p / SEARCH_MORPH_FADE)); searchPill.invalidateOutline();
        toolbarLeadingRow.setTranslationX(-p * Math.max(0, width - dp(48))); toolbarLeadingRow.setAlpha(1f - p);
        toolbarLeadingRow.setVisibility(p >= 1f ? View.INVISIBLE : View.VISIBLE);
    }

    private void syncSearchChrome() {
        if (searchField == null) return;
        boolean searching = isSearching(); setSearchOpen(searching, true);
        searchClearButton.setVisibility(searching && searchField.length() > 0 ? View.VISIBLE : View.GONE);
        if (searching) headerCardView.setVisibility(View.GONE);
        if (!searching && searchField.hasFocus()) hideSearchKeyboard();
    }

    private void noteRenderedRow(GboardPatchesSettingsContract.Row row, View rowView) {
        if (pendingSearchHighlightTitle == null || searchHighlightTarget != null || row == null || row.getTitle() == null) return;
        if (pendingSearchHighlightTitle.equals(row.getTitle().toString())) searchHighlightTarget = rowView;
    }

    private void applySearchHighlight() {
        View target = searchHighlightTarget; pendingSearchHighlightTitle = null; searchHighlightTarget = null;
        if (target == null || contentScrollView == null) return;
        ScrollView sv = contentScrollView;
        sv.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override public void onGlobalLayout() { sv.getViewTreeObserver().removeOnGlobalLayoutListener(this); sv.post(() -> scrollToAndFlash(sv, target)); }
        });
        sv.requestLayout();
    }

    private void scrollToAndFlash(ScrollView sv, View target) {
        if (!target.isAttachedToWindow()) return;
        Rect b = new Rect(); target.getDrawingRect(b); sv.offsetDescendantRectToMyCoords(target, b);
        sv.smoothScrollTo(0, Math.max(0, b.top - dp(SEARCH_HIGHLIGHT_TOP_MARGIN_DP)));
        GradientDrawable hl = roundedBg(palette.accent, 16, 0, 0); hl.setAlpha(SEARCH_HIGHLIGHT_ALPHA); target.setForeground(hl);
        ValueAnimator fade = ValueAnimator.ofInt(SEARCH_HIGHLIGHT_ALPHA, 0);
        fade.setStartDelay(SEARCH_HIGHLIGHT_DELAY_MS); fade.setDuration(SEARCH_HIGHLIGHT_FADE_MS);
        fade.addUpdateListener(a -> { int al = (int) a.getAnimatedValue(); hl.setAlpha(al); if (al == 0 && target.getForeground() == hl) target.setForeground(null); });
        fade.start();
    }

    private void showSearchKeyboard() {
        if (searchField == null) return;
        searchField.requestFocus(); searchField.setSelection(searchField.length());
        searchField.post(() -> { InputMethodManager imm = getSystemService(InputMethodManager.class); if (imm != null) imm.showSoftInput(searchField, InputMethodManager.SHOW_IMPLICIT); });
    }

    private void hideSearchKeyboard() {
        if (searchField == null) return;
        InputMethodManager imm = getSystemService(InputMethodManager.class); if (imm != null) imm.hideSoftInputFromWindow(searchField.getWindowToken(), 0);
        searchField.clearFocus();
    }

    private void updateToolbarChrome(boolean scrolled) {
        if (toolbarView == null || toolbarTitleView == null) return;
        boolean showTitle = scrolled || toolbarTitleForced;
        if (showTitle != toolbarTitleShown) {
            toolbarTitleShown = showTitle; toolbarTitleView.animate().cancel();
            toolbarTitleView.animate().alpha(showTitle ? 1f : 0f).translationY(showTitle ? 0f : dp(6)).setDuration(TOOLBAR_SCROLL_TRANSITION_MS).start();
        }
        if (scrolled == toolbarScrolledState) return;
        toolbarScrolledState = scrolled;
        if (toolbarColorAnimator != null) toolbarColorAnimator.cancel();
        toolbarColorAnimator = ValueAnimator.ofArgb(toolbarBg(!scrolled), toolbarBg(scrolled));
        toolbarColorAnimator.setDuration(TOOLBAR_SCROLL_TRANSITION_MS);
        toolbarColorAnimator.addUpdateListener(a -> {
            int color = (int) a.getAnimatedValue();
            if (toolbarView != null) toolbarView.setBackgroundColor(color);
            if (Build.VERSION.SDK_INT < 35) getWindow().setStatusBarColor(color);
        });
        toolbarColorAnimator.start();
    }

    private int toolbarBg(boolean scrolled) {
        return scrolled ? GboardPatchesSwitchDrawables.blend(palette.windowBackground, palette.accent, TOOLBAR_SCROLLED_ACCENT_FRACTION) : palette.windowBackground;
    }

    private void goBackOrFinish() { if (!navigateToRootIfNeeded()) finish(); }

    @Override public void openExternalUrl(String url) {
        if (url == null || url.trim().isEmpty()) return;
        try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url.trim())).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)); }
        catch (ActivityNotFoundException ignored) {} catch (Throwable t) { Log.w(TAG, "Failed to open external URL: " + url, t); }
    }

    @Override public void openSpeechRecognitionAndSynthesisStoreListing() {
        if (!openGooglePlayListing(SPEECH_SERVICES_PACKAGE_NAME, SPEECH_SERVICES_PLAY_STORE_URL)) {
            showSafeToast(R.string.gboard_patches_advanced_voice_speech_services_open_failed);
        }
    }

    @Override public void openLiveTranscribeLanguageManager() {
        Intent launchIntent = null;
        try { launchIntent = getPackageManager().getLaunchIntentForPackage(LIVE_TRANSCRIBE_PACKAGE_NAME); }
        catch (Throwable t) { Log.w(TAG, "Failed to resolve Live Transcribe launcher", t); }
        if (tryStartActivity(launchIntent) || openGooglePlayListing(LIVE_TRANSCRIBE_PACKAGE_NAME, LIVE_TRANSCRIBE_PLAY_STORE_URL)) return;
        showSafeToast(R.string.gboard_patches_advanced_voice_live_transcribe_open_failed);
    }

    private void showSafeToast(int resourceId) {
        try { String msg = GboardSettingsText.get(this, resourceId); Toast.makeText(this, msg, Toast.LENGTH_SHORT).show(); }
        catch (Throwable throwable) { try { Log.w(TAG, "Failed to show navigation error message", throwable); } catch (Throwable ignored) {} }
    }

    private boolean openGooglePlayListing(String pkg, String webUrl) {
        return tryStartActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + pkg)).setPackage(PLAY_STORE_PACKAGE_NAME))
                || tryStartActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(webUrl)));
    }

    private boolean tryStartActivity(Intent intent) {
        if (intent == null) return false;
        try { startActivity(intent); return true; }
        catch (ActivityNotFoundException | SecurityException e) { Log.w(TAG, "Activity navigation attempt failed: " + intent, e); return false; }
        catch (Throwable t) { Log.w(TAG, "Unexpected activity navigation failure: " + intent, t); return false; }
    }

    private void refreshOfflineSpeechLanguagesForCurrentFeature() {
        var current = settingsOrchestrator.snapshot().getCurrent();
        if (current != null && current.requiresOfflineSpeechLanguages()) queryOfflineSpeechLanguages(); else cancelOfflineSpeechLanguageQuery();
    }

    private void queryOfflineSpeechLanguages() {
        cancelOfflineSpeechLanguageQuery();
        offlineSpeechLanguages = GboardPatchesSettingsContract.OfflineSpeechLanguages.loading();
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) { offlineSpeechLanguages = GboardPatchesSettingsContract.OfflineSpeechLanguages.unsupported(); renderCurrentScreenSafely(); return; }
        ComponentName svc = new ComponentName(SPEECH_SERVICES_PACKAGE_NAME, SPEECH_SERVICES_RECOGNITION_SERVICE_CLASS_NAME);
        if (!isRecognitionServiceAvailable(svc)) { offlineSpeechLanguages = GboardPatchesSettingsContract.OfflineSpeechLanguages.unavailable(); renderCurrentScreenSafely(); return; }
        final int gen = offlineSpeechLanguageQueryGeneration;
        try {
            offlineSpeechRecognizer = SpeechRecognizer.createSpeechRecognizer(this, svc);
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                    .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    .putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true);
            offlineSpeechLanguageQueryTimeoutRunnable = () -> {
                if (gen != offlineSpeechLanguageQueryGeneration) return;
                Log.w(TAG, "Speech Services recognition support query timed out");
                completeOfflineSpeechLanguageQuery(gen, GboardPatchesSettingsContract.OfflineSpeechLanguages.error());
            };
            screenRefreshHandler.postDelayed(offlineSpeechLanguageQueryTimeoutRunnable, OFFLINE_SPEECH_LANGUAGE_QUERY_TIMEOUT_MS);
            offlineSpeechRecognizer.checkRecognitionSupport(intent, getMainExecutor(), new RecognitionSupportCallback() {
                @Override public void onSupportResult(RecognitionSupport support) {
                    if (gen != offlineSpeechLanguageQueryGeneration) return;
                    List<String> langs = support == null ? Collections.emptyList() : support.getInstalledOnDeviceLanguages();
                    Log.i(TAG, "Speech Services installed offline languages from " + svc.flattenToShortString() + ": " + langs);
                    completeOfflineSpeechLanguageQuery(gen, GboardPatchesSettingsContract.OfflineSpeechLanguages.available(langs));
                }
                @Override public void onError(int error) {
                    if (gen == offlineSpeechLanguageQueryGeneration) Log.w(TAG, "Speech Services recognition support callback reported error " + error + "; waiting for timeout or a later support result");
                }
            });
        } catch (Throwable t) { Log.w(TAG, "Failed to query installed on-device speech languages", t); completeOfflineSpeechLanguageQuery(gen, GboardPatchesSettingsContract.OfflineSpeechLanguages.error()); }
    }

    @SuppressWarnings("deprecation")
    private boolean isRecognitionServiceAvailable(ComponentName svc) {
        try { ServiceInfo si = getPackageManager().getServiceInfo(svc, 0); return si.enabled && si.applicationInfo != null && si.applicationInfo.enabled; }
        catch (PackageManager.NameNotFoundException e) { Log.w(TAG, "Speech Services recognition service is unavailable: " + svc.flattenToShortString()); return false; }
        catch (Throwable t) { Log.w(TAG, "Failed to inspect Speech Services recognition service: " + svc.flattenToShortString(), t); return false; }
    }

    private void completeOfflineSpeechLanguageQuery(int gen, GboardPatchesSettingsContract.OfflineSpeechLanguages result) {
        if (gen != offlineSpeechLanguageQueryGeneration) return;
        cancelOfflineSpeechLanguageQuery(); offlineSpeechLanguages = result; renderCurrentScreenSafely();
    }

    private void cancelOfflineSpeechLanguageQuery() {
        offlineSpeechLanguageQueryGeneration++;
        if (offlineSpeechLanguageQueryTimeoutRunnable != null) { screenRefreshHandler.removeCallbacks(offlineSpeechLanguageQueryTimeoutRunnable); offlineSpeechLanguageQueryTimeoutRunnable = null; }
        if (offlineSpeechRecognizer != null) {
            try { offlineSpeechRecognizer.destroy(); } catch (Throwable t) { Log.w(TAG, "Failed to destroy on-device speech recognizer", t); }
            finally { offlineSpeechRecognizer = null; }
        }
    }

    private boolean navigateToRootIfNeeded() { return !navigateBack(); }

    private boolean navigateBack() {
        var state = settingsOrchestrator.snapshot();
        boolean returningToRoot = state.getBackStack().isEmpty();
        if (state.getCurrent() != null && !(returningToRoot && state.isExitOnEmptyBackStack())) {
            requestScrollPositionOnNextScreenApply(scrollState.leaveFeature(returningToRoot));
        }
        boolean exit = applyOrchestration(settingsOrchestrator.accept(GboardPatchesSettingsOrchestrator.Event.back()));
        setSearchOpen(isSearching(), true);
        return exit;
    }

    private static final class BackInvokedBridge {
        static final boolean AVAILABLE; static final Class<?> CALLBACK_CLASS; static final Method GET_DISPATCHER, REGISTER, UNREGISTER; static final int PRIORITY_DEFAULT;
        static {
            Class<?> cb = null, disp = null; Method getD = null, reg = null, unreg = null; int prio = 0;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                try {
                    cb = Class.forName("android.window.OnBackInvokedCallback"); disp = Class.forName("android.window.OnBackInvokedDispatcher");
                    getD = Activity.class.getMethod("getOnBackInvokedDispatcher"); reg = disp.getMethod("registerOnBackInvokedCallback", int.class, cb);
                    unreg = disp.getMethod("unregisterOnBackInvokedCallback", cb); prio = disp.getField("PRIORITY_DEFAULT").getInt(null);
                } catch (Throwable ignored) { cb = null; }
            }
            CALLBACK_CLASS = cb; GET_DISPATCHER = getD; REGISTER = reg; UNREGISTER = unreg; PRIORITY_DEFAULT = prio;
            AVAILABLE = cb != null && getD != null && reg != null && unreg != null;
        }
    }

    private void registerBackCallback() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || !BackInvokedBridge.AVAILABLE) return;
        try {
            Object cb = Proxy.newProxyInstance(BackInvokedBridge.CALLBACK_CLASS.getClassLoader(), new Class<?>[] { BackInvokedBridge.CALLBACK_CLASS }, (p, m, a) -> {
                if (m.getDeclaringClass() == Object.class) {
                    if ("hashCode".equals(m.getName())) return System.identityHashCode(p);
                    if ("equals".equals(m.getName())) return p == (a != null && a.length > 0 ? a[0] : null);
                    if ("toString".equals(m.getName())) return "GboardPatchesOnBackInvokedCallbackProxy";
                }
                if ("onBackInvoked".equals(m.getName()) && !navigateToRootIfNeeded()) finish();
                return null;
            });
            Object disp = BackInvokedBridge.GET_DISPATCHER.invoke(this);
            if (disp != null) { BackInvokedBridge.REGISTER.invoke(disp, BackInvokedBridge.PRIORITY_DEFAULT, cb); backInvokedCallback = cb; }
        } catch (Throwable t) { Log.w(TAG, "Failed to register platform back callback", t); backInvokedCallback = null; }
    }

    private void unregisterBackCallback() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || backInvokedCallback == null || !BackInvokedBridge.AVAILABLE) return;
        try { Object disp = BackInvokedBridge.GET_DISPATCHER.invoke(this); if (disp != null) BackInvokedBridge.UNREGISTER.invoke(disp, backInvokedCallback); }
        catch (Throwable t) { Log.w(TAG, "Failed to unregister platform back callback", t); }
        backInvokedCallback = null;
    }

    private void installWindowInsetsHandling(View root) {
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            try {
                int top = resolveTopInset(insets), bottomInset = resolveBottomInset(insets);
                if (toolbarView != null) {
                    ViewGroup.LayoutParams tLp = toolbarView.getLayoutParams(); int th = dp(TOOLBAR_HEIGHT_DP) + top;
                    if (tLp.height != th) { tLp.height = th; toolbarView.setLayoutParams(tLp); }
                    toolbarView.setPadding(dp(4), top, dp(12), 0);
                }
                if (contentScrollView != null) contentScrollView.setPadding(0, 0, 0, keyboardPreviewController == null ? bottomInset : keyboardPreviewController.contentBottomPadding(bottomInset));
                if (screenActionContainer != null) screenActionContainer.setPadding(dp(16), dp(8), dp(16), dp(16) + bottomInset);
                if (keyboardPreviewController != null) keyboardPreviewController.updateSafeAreaInsets(resolveRightInset(insets), bottomInset);
            } catch (Throwable t) { try { Log.w(TAG, "Failed to apply patches settings insets", t); } catch (Throwable ignored) {} }
            return insets;
        });
        root.requestApplyInsets();
    }

    private void scheduleDeferredRender() {
        if (settingsOrchestrator.snapshot().isFatal()) return;
        View a = panelContainer != null ? panelContainer : getWindow().getDecorView();
        if (a == null) { initializeFeaturesAndRenderSafely(); return; }
        a.removeCallbacks(deferredRenderRunnable); a.post(deferredRenderRunnable);
    }

    private void cancelDeferredRender() { View a = panelContainer != null ? panelContainer : getWindow().getDecorView(); if (a != null) a.removeCallbacks(deferredRenderRunnable); }

    private void postToDecorView(Runnable action) {
        if (action == null) return;
        View a = panelContainer != null ? panelContainer : getWindow().getDecorView();
        if (a == null) action.run(); else a.post(action);
    }

    private void initializeFeaturesAndRenderSafely() { applyOrchestration(settingsOrchestrator.accept(GboardPatchesSettingsOrchestrator.Event.requestRender())); }

    private boolean applyOrchestration(GboardPatchesSettingsOrchestrator.Transition<GboardPatchesSettingsContract.Feature, GboardPatchesSettingsContract.Intent> transition) {
        boolean exitRequested = false;
        for (var effect : transition.getEffects()) {
            switch (effect.getKind()) {
                case REQUEST_RENDER:
                    try { screenBuildExecutor.execute(() -> buildAndApplyCurrentScreen(effect.getGeneration())); } catch (RejectedExecutionException ignored) {}
                    break;
                case REFRESH_DEPENDENCIES: refreshOfflineSpeechLanguagesForCurrentFeature(); break;
                case SCROLL_TO_TOP: if (requestedScrollYOnNextScreenApply == NO_SCROLL_POSITION_REQUESTED) requestScrollPositionOnNextScreenApply(0); break;
                case SCHEDULE_REFRESH: cancelScheduledScreenRefresh(); if (effect.getDelayMs() > 0L) screenRefreshHandler.postDelayed(screenRefreshRunnable, effect.getDelayMs()); break;
                case CANCEL_REFRESH: cancelScheduledScreenRefresh(); break;
                case CANCEL_PENDING_RENDER: cancelDeferredRender(); break;
                case EXECUTE_INTENT: GboardPatchesSettingsContract.Intent intent = effect.getPayload(); if (intent != null) intent.apply(this); break;
                case EXIT: exitRequested = true; break;
                default: break;
            }
        }
        syncVisibleFeatureLifecycle();
        return exitRequested;
    }

    private void syncVisibleFeatureLifecycle() {
        var target = featureLifecycleEnabled ? settingsOrchestrator.snapshot().getCurrent() : null;
        if (target == lifecycleVisibleFeature) return;
        var prev = lifecycleVisibleFeature; lifecycleVisibleFeature = target;
        if (prev != null) try { prev.onHidden(featureHost()); } catch (Throwable t) { Log.w(TAG, "Failed to hide settings feature", t); }
        if (target != null) try { target.onVisible(featureHost()); } catch (Throwable t) { Log.w(TAG, "Failed to show settings feature", t); }
    }

    private static boolean containsEffect(GboardPatchesSettingsOrchestrator.Transition<?, ?> t, GboardPatchesSettingsOrchestrator.EffectKind k) {
        for (var e : t.getEffects()) if (e.getKind() == k) return true;
        return false;
    }

    private void ensureFeaturesInitialized() {
        if (featuresInitialized) return;
        synchronized (screenBuildLock) {
            if (featuresInitialized) return;
            try { features = GboardPatchesSettingsFeatureRegistry.features(this); }
            catch (Throwable t) { throw new IllegalStateException("Failed to resolve patches settings features", t); }
            featuresInitialized = true;
        }
    }

    private void buildAndApplyCurrentScreen(int buildGeneration) {
        if (settingsOrchestrator.snapshot().isFatal()) return;
        GboardPatchesSettingsContract.Screen screen; var featureSnapshot = settingsOrchestrator.snapshot().getCurrent();
        try {
            ensureFeaturesInitialized();
            if (openInitialFeatureFromIntentIfNeeded()) return;
            featureSnapshot = settingsOrchestrator.snapshot().getCurrent();
            screen = featureSnapshot == null ? buildRootScreen() : featureSnapshot.buildScreen(featureHost());
        } catch (IllegalStateException ex) {
            runOnUiThread(() -> {
                if (buildGeneration != settingsOrchestrator.snapshot().getRenderGeneration() || settingsOrchestrator.snapshot().isFatal() || isFinishing()) return;
                showFatalFallbackScreen(ex.getMessage(), ex.getCause() == null ? ex : ex.getCause());
            });
            return;
        } catch (Throwable throwable) { Log.w(TAG, "Failed to render settings screen", throwable); screen = buildFeatureErrorScreen(settingsOrchestrator.snapshot().getCurrent()); }
        var appliedFeature = featureSnapshot; GboardPatchesSettingsContract.Screen finalScreen = screen;
        runOnUiThread(() -> {
            if (isFinishing() || (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1 && isDestroyed())) return;
            var renderTx = settingsOrchestrator.accept(GboardPatchesSettingsOrchestrator.Event.renderReady(buildGeneration, finalScreen.getRefreshIntervalMs()));
            if (!containsEffect(renderTx, GboardPatchesSettingsOrchestrator.EffectKind.APPLY_RENDER) || settingsOrchestrator.snapshot().isFatal()) return;
            try { applyScreen(finalScreen); applyOrchestration(renderTx); }
            catch (Throwable throwable) {
                Log.w(TAG, "Failed to apply settings screen", throwable);
                try {
                    var recTx = settingsOrchestrator.accept(GboardPatchesSettingsOrchestrator.Event.renderFailed(buildGeneration));
                    if (!containsEffect(recTx, GboardPatchesSettingsOrchestrator.EffectKind.APPLY_RECOVERY)) return;
                    var recScreen = buildFeatureErrorScreen(appliedFeature);
                    var recReady = settingsOrchestrator.accept(GboardPatchesSettingsOrchestrator.Event.recoveryReady(buildGeneration, recScreen.getRefreshIntervalMs()));
                    if (!containsEffect(recReady, GboardPatchesSettingsOrchestrator.EffectKind.APPLY_RECOVERY)) return;
                    applyScreen(recScreen); applyOrchestration(recReady);
                } catch (Throwable fb) {
                    Log.w(TAG, "Failed to apply feature error screen", fb);
                    try { fb.addSuppressed(throwable); } catch (Throwable ignored) {}
                    showFatalFallbackScreen("Failed to apply settings screen", fb);
                }
            }
        });
    }

    @SuppressWarnings("deprecation")
    private int resolveSystemInset(WindowInsets insets, int side) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Insets s = insets.getInsets(WindowInsets.Type.systemBars());
            return switch (side) { case 0 -> s.left; case 1 -> s.top; case 2 -> s.right; default -> s.bottom; };
        }
        return switch (side) { case 0 -> insets.getSystemWindowInsetLeft(); case 1 -> insets.getSystemWindowInsetTop();
            case 2 -> insets.getSystemWindowInsetRight(); default -> insets.getSystemWindowInsetBottom(); };
    }

    private int resolveTopInset(WindowInsets i) { return resolveSystemInset(i, 1); }
    private int resolveBottomInset(WindowInsets i) { return resolveSystemInset(i, 3); }
    private int resolveRightInset(WindowInsets i) { return resolveSystemInset(i, 2); }
    private void renderCurrentScreenSafely() { initializeFeaturesAndRenderSafely(); }

    private void applyScreen(GboardPatchesSettingsContract.Screen screen) {
        scrollYBeforeScreenApply = currentScrollY();
        syncSearchChrome();
        if (isSearching()) {
            toolbarTitleView.setText(screen.getToolbarTitle()); applyToolbarActions(screen.getToolbarActions());
            contentColumn.setPadding(dp(16), 0, dp(16), dp(16)); searchResults.apply(screen); toolbarTitleForced = false; finishScreenApply(); return;
        }
        searchResults.detach(); boolean rootScreen = isShowingRootScreen(), fullBleed = screen.isFullBleed();
        observeRestartRequiredRows(screen); toolbarTitleView.setText(screen.getToolbarTitle()); applyToolbarActions(screen.getToolbarActions());
        headerCardView.setVisibility(fullBleed ? View.GONE : View.VISIBLE);
        int pad = fullBleed ? 0 : dp(16); contentColumn.setPadding(pad, 0, pad, pad);
        applyHeaderChrome(rootScreen, screen.getHeaderBadge());
        CharSequence ht = TextUtils.isEmpty(screen.getHeaderTitle()) ? screen.getToolbarTitle() : screen.getHeaderTitle(), rht = ht == null ? "" : ht;
        boolean longTitle = Character.codePointCount(rht, 0, rht.length()) > LARGE_TITLE_LONG_THRESHOLD;
        headerTitleView.setText(rht); headerTitleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, longTitle ? LARGE_TITLE_LONG_SP : LARGE_TITLE_SP);
        headerTitleView.setLineSpacing(0f, longTitle ? 1.1f : 1.0f); headerSummaryView.setText(screen.getHeaderSummary());
        headerSummaryView.setVisibility(TextUtils.isEmpty(screen.getHeaderSummary()) ? View.GONE : View.VISIBLE);
        applyPanelStyle(screen.getPanelStyle()); panelContainer.removeAllViews();
        if (rootScreen) panelContainer.addView(buildMenuModeToggleCard());
        List<GboardPatchesSettingsContract.Section> sections = screen.getSections();
        var masterToggle = rootScreen ? null : findMasterToggle(sections);
        View masterCard = masterToggle == null ? null : buildMasterSwitchCard(masterToggle, screen.getToolbarTitle());
        noteRenderedRow(masterToggle, masterCard);
        if (masterCard != null && screen.isMasterToggleFirst()) panelContainer.addView(masterCard);
        for (var sb : screen.getStatusBlocks()) panelContainer.addView(createStatusBlockView(sb));
        if (masterCard != null && !screen.isMasterToggleFirst()) panelContainer.addView(masterCard);
        for (int i = 0; i < sections.size(); i++) {
            var s = sections.get(i);
            if (i == 0 && masterToggle != null) {
                List<GboardPatchesSettingsContract.Row> rest = new ArrayList<>(s.getItems()); rest.remove(0);
                if (!rest.isEmpty()) panelContainer.addView(createSectionView(new GboardPatchesSettingsContract.Section(
                        s.getTitle() == null || s.getTitle().isEmpty() ? text(R.string.gboard_patches_section_settings) : s.getTitle(), s.getDescription(), s.getStyle(), rest)));
            } else panelContainer.addView(createSectionView(s));
        }
        if (rootScreen) panelContainer.addView(buildRootVersionFooter());
        screenActionContainer.removeAllViews();
        var primaryAction = screen.getPrimaryAction();
        if (primaryAction == null) { screenActionContainer.setVisibility(View.GONE); updateScreenActionObstruction(); }
        else {
            TextView btn = buildPrimaryActionButton(primaryAction.getTitle(), primaryAction.isEnabled());
            if (primaryAction.getSummary() != null && !primaryAction.getSummary().isEmpty()) btn.setContentDescription(primaryAction.getTitle() + ". " + primaryAction.getSummary());
            btn.setOnClickListener(v -> {
                if (!primaryAction.isEnabled()) return;
                if (primaryAction instanceof GboardPatchesSettingsContract.DangerRow dr) showConfirmDialog(dr.getConfirmTitle(), dr.getConfirmMessage(), dr.getAction());
                else runSafely("handle primary action", primaryAction.getAction());
            });
            noteRenderedRow(primaryAction, btn); screenActionContainer.addView(btn); screenActionContainer.setVisibility(View.VISIBLE);
        }
        toolbarTitleForced = fullBleed; finishScreenApply();
    }

    private void finishScreenApply() {
        int requestedScrollY = consumeRequestedScrollPositionOnNextScreenApply();
        if (requestedScrollY >= 0) scrollContentToPositionAfterLayout(requestedScrollY);
        else if (scrollYBeforeScreenApply > 0) scrollContentToPositionAfterLayout(scrollYBeforeScreenApply);
        updateToolbarChrome(currentScrollY() > dp(TOOLBAR_SCROLLED_THRESHOLD_DP));
        applySearchHighlight();
    }

    private void observeRestartRequiredRows(GboardPatchesSettingsContract.Screen screen) {
        if (screen == null) return;
        String localeTag = currentLocaleTag();
        for (var section : screen.getSections()) for (var row : section.getItems()) {
            observeRestartRequiredRow(row, localeTag);
            var decoration = row.getDecoration();
            if (decoration != null) observeRestartRequiredRow(decoration.getEntryToggle(), localeTag);
        }
    }

    private static void observeRestartRequiredRow(GboardPatchesSettingsContract.Row row, String localeTag) {
        if (row != null && row.isRestartRequired()) GboardRestartPendingChanges.observe(row.getRestartKey(), restartValueOf(row), localeTag);
    }

    static String restartValueOf(GboardPatchesSettingsContract.Row row) {
        if (row instanceof GboardPatchesSettingsContract.ToggleRow r) return Boolean.toString(r.isChecked());
        if (row instanceof GboardPatchesSettingsContract.SwitchRow r) return Boolean.toString(r.isChecked());
        if (row instanceof GboardPatchesSettingsContract.SelectorRow r) return r.getCurrentValue() == null ? "" : r.getCurrentValue();
        return row instanceof GboardPatchesSettingsContract.SliderRow r ? Integer.toString(r.getValue()) : null;
    }

    private String currentLocaleTag() { try { return getResources().getConfiguration().getLocales().get(0).toLanguageTag(); } catch (Throwable ignored) { return ""; } }

    private static GboardPatchesSettingsContract.Row findMasterToggle(List<GboardPatchesSettingsContract.Section> sections) {
        if (sections.isEmpty() || sections.get(0).getItems().isEmpty()) return null;
        var row = sections.get(0).getItems().get(0); if (toggleActionOf(row) == null) return null;
        Boolean explicit = row.isMasterToggleExplicit(); return explicit == null || explicit ? row : null;
    }

    private View buildMasterSwitchCard(GboardPatchesSettingsContract.Row rowModel, String screenTitle) {
        int onColor = palette.onMasterSwitchContainer;
        LinearLayout card = hRow(20, 16, 20, 16, 76, false);
        card.setBackground(roundedRipple(palette.masterSwitchContainer, 28, blendAlpha(onColor, 0.10f)));
        card.setLayoutParams(lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0f, 0, 4, 0, 14));
        LinearLayout textCol = buildRowTextColumn(true);
        String title = rowModel.getTitle() == null ? "" : rowModel.getTitle().toString(), name = screenTitle == null ? "" : screenTitle;
        if (title.equals("啟用") || title.equals("启用")) title = "使用" + name;
        else if (title.startsWith("啟用") || title.startsWith("启用")) title = "使用" + title.substring(2);
        else if (title.equalsIgnoreCase("Enable") || title.equalsIgnoreCase("Enabled")) title = "Use " + name;
        else if (title.startsWith("Enable ")) title = "Use " + title.substring(7);
        textCol.addView(tv(title, onColor, 18f, mediumTypeface()));
        if (!TextUtils.isEmpty(rowModel.getSummary())) textCol.addView(tv(rowModel.getSummary(), blendAlpha(onColor, 0.80f), 14f, null),
                lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0f, 0, 2, 0, 0));
        if (buildPreviewButton(rowModel) instanceof LinearLayout pill) {
            pill.setBackground(roundedRipple(blendAlpha(onColor, 0.12f), 24, blendAlpha(onColor, 0.12f)));
            if (pill.getChildAt(0) instanceof ImageView iv) iv.setImageTintList(ColorStateList.valueOf(onColor));
            if (pill.getChildAt(1) instanceof TextView lv) lv.setTextColor(onColor);
            textCol.addView(pill);
        }
        card.addView(textCol);
        Switch sw = createConfiguredSwitch(true, isRowChecked(rowModel), rowModel.isEnabled()); card.addView(sw);
        card.setEnabled(rowModel.isEnabled()); card.setFocusable(rowModel.isEnabled()); card.setClickable(rowModel.isEnabled());
        bindCheckableAccessibility(card, Switch.class.getName(), sw::isChecked);
        card.setOnClickListener(v -> { if (rowModel.isEnabled()) { sw.toggle(); runToggleInBackground(rowModel, sw.isChecked(), "toggle master switch"); } });
        return card;
    }

    private void applyToolbarActions(List<GboardPatchesSettingsContract.ToolbarAction> actions) {
        if (toolbarActionsView == null) return;
        toolbarActionsView.removeAllViews();
        if (actions != null) for (var a : actions) if (a != null) toolbarActionsView.addView(buildToolbarActionButton(a));
    }

    private View buildToolbarActionButton(GboardPatchesSettingsContract.ToolbarAction action) {
        View button = new View(this) {
            private final Paint paint = strokePaint(1.8f);
            @Override protected void onDraw(Canvas canvas) {
                super.onDraw(canvas); if (action.getIcon() != GboardPatchesSettingsContract.ToolbarIcon.DELETE) return;
                float d = getResources().getDisplayMetrics().density, l = (getWidth() - d * 24f) / 2f, t = (getHeight() - d * 24f) / 2f;
                paint.setColor(palette.textPrimary);
                canvas.drawLine(l + 5f * d, t + 6f * d, l + 19f * d, t + 6f * d, paint);
                canvas.drawLine(l + 9f * d, t + 3.5f * d, l + 15f * d, t + 3.5f * d, paint);
                canvas.drawRoundRect(l + 7f * d, t + 8f * d, l + 17f * d, t + 21f * d, 1.5f * d, 1.5f * d, paint);
                canvas.drawLine(l + 10f * d, t + 11f * d, l + 10f * d, t + 18f * d, paint);
                canvas.drawLine(l + 14f * d, t + 11f * d, l + 14f * d, t + 18f * d, paint);
            }
        };
        button.setContentDescription(action.getContentDescription()); button.setLayoutParams(lp(dp(48), dp(48)));
        button.setBackground(buildRippleDrawable(dp(24)));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) button.setTooltipText(action.getContentDescription());
        button.setOnClickListener(view -> runSafely("handle toolbar action", action.getAction())); return button;
    }

    private void applyPanelStyle(GboardPatchesSettingsContract.PanelStyle p) { if (panelContainer != null) { panelContainer.setBackground(null); panelContainer.setPadding(0, 0, 0, 0); } }

    private void openFeaturePath(GboardPatchesSettingsContract.Feature... featurePath) {
        if (featurePath == null || featurePath.length == 0) return;
        List<GboardPatchesSettingsContract.Feature> sanitizedPath = new ArrayList<>();
        for (var f : featurePath) if (f != null) sanitizedPath.add(f);
        if (sanitizedPath.isEmpty()) return;
        scrollState.resetForDirectPath(sanitizedPath.size() - 1); requestScrollPositionOnNextScreenApply(0);
        applyOrchestration(settingsOrchestrator.accept(GboardPatchesSettingsOrchestrator.Event.replacePath(sanitizedPath)));
    }

    private boolean openInitialFeatureFromIntentIfNeeded() {
        if (initialFeatureFromIntentHandled) return false;
        initialFeatureFromIntentHandled = true;
        ArrayList<String> restoredPath = savedNavigationPath; savedNavigationPath = null;
        boolean restoredExitOnBack = savedExitOnEmptyBackStack; savedExitOnEmptyBackStack = false;
        if (settingsOrchestrator.snapshot().getCurrent() != null) return false;
        if (restoredPath != null && !restoredPath.isEmpty() && restoreNavigationPath(restoredPath, restoredExitOnBack)) return true;
        Intent intent = getIntent(); return intent != null && restoreNavigationPathFromIntent(intent);
    }

    private boolean restoreNavigationPath(ArrayList<String> pathIds, boolean exitOnEmptyBackStack) {
        var resolved = GboardPatchesNavigationPath.resolve(this, features, pathIds);
        if (pathIds == null || pathIds.isEmpty() || resolved.size() != pathIds.size()) return false;
        runOnUiThread(() -> {
            if (settingsOrchestrator.snapshot().getCurrent() != null) return;
            scrollState.resetForDirectPath(resolved.size() - 1); requestScrollPositionOnNextScreenApply(0);
            applyOrchestration(settingsOrchestrator.accept(GboardPatchesSettingsOrchestrator.Event.replacePath(resolved, exitOnEmptyBackStack)));
        });
        return true;
    }

    private boolean restoreNavigationPathFromIntent(Intent intent) {
        boolean exitOnBack = intent.getBooleanExtra(EXTRA_EXIT_ON_BACK, false);
        if (!intent.hasExtra(EXTRA_NAVIGATION_PATH)) { intent.removeExtra(EXTRA_EXIT_ON_BACK); return false; }
        ArrayList<String> pathIds = intent.getStringArrayListExtra(EXTRA_NAVIGATION_PATH);
        intent.removeExtra(EXTRA_NAVIGATION_PATH); intent.removeExtra(EXTRA_EXIT_ON_BACK);
        var resolvedPath = GboardPatchesNavigationPath.resolve(this, features, pathIds);
        if (pathIds == null || pathIds.isEmpty() || resolvedPath.size() != pathIds.size()) return false;
        runOnUiThread(() -> {
            scrollState.resetForDirectPath(resolvedPath.size() - 1); requestScrollPositionOnNextScreenApply(0);
            applyOrchestration(settingsOrchestrator.accept(GboardPatchesSettingsOrchestrator.Event.replacePath(resolvedPath, exitOnBack)));
        });
        return true;
    }

    private int currentScrollY() { return contentScrollView == null ? 0 : contentScrollView.getScrollY(); }
    private void requestScrollPositionOnNextScreenApply(int y) { requestedScrollYOnNextScreenApply = Math.max(0, y); }
    private int consumeRequestedScrollPositionOnNextScreenApply() { int y = requestedScrollYOnNextScreenApply; requestedScrollYOnNextScreenApply = NO_SCROLL_POSITION_REQUESTED; return y; }
    private void scrollContentToPositionAfterLayout(int scrollY) {
        if (contentScrollView == null) return;
        final ScrollView target = contentScrollView;
        pendingScrollRestoreY = Math.max(0, scrollY);
        target.scrollTo(0, pendingScrollRestoreY);
        detachPendingScrollRestoreListener();
        ViewTreeObserver.OnGlobalLayoutListener listener = () -> {
            if (target != contentScrollView || pendingScrollRestoreY < 0) return;
            target.scrollTo(0, pendingScrollRestoreY);
            View child = target.getChildCount() > 0 ? target.getChildAt(0) : null;
            if (child != null && child.getHeight() - target.getHeight() >= pendingScrollRestoreY) {
                pendingScrollRestoreY = NO_SCROLL_POSITION_REQUESTED;
                detachPendingScrollRestoreListener();
            }
        };
        pendingScrollRestoreListener = listener;
        target.getViewTreeObserver().addOnGlobalLayoutListener(listener);
        target.post(() -> { if (target == contentScrollView && pendingScrollRestoreY >= 0) target.scrollTo(0, pendingScrollRestoreY); });
    }

    private void detachPendingScrollRestoreListener() {
        ViewTreeObserver.OnGlobalLayoutListener listener = pendingScrollRestoreListener;
        pendingScrollRestoreListener = null;
        if (listener == null || contentScrollView == null) return;
        try { contentScrollView.getViewTreeObserver().removeOnGlobalLayoutListener(listener); } catch (Throwable ignored) {}
    }

    private void cancelPendingScrollRestore() {
        pendingScrollRestoreY = NO_SCROLL_POSITION_REQUESTED;
        detachPendingScrollRestoreListener();
    }
    private void cancelScheduledScreenRefresh() { screenRefreshHandler.removeCallbacks(screenRefreshRunnable); }

    private void showFatalFallbackScreen(String reason, Throwable throwable) {
        settingsOrchestrator.accept(GboardPatchesSettingsOrchestrator.Event.fatal()); cancelScheduledScreenRefresh(); setRestartButtonPending(false); Log.e(TAG, reason, throwable);
        detachKeyboardPreviewSafely(); if (palette == null) palette = Palette.forConfiguration(getResources().getConfiguration());
        toolbarView = null; toolbarTitleView = null; toolbarActionsView = null; restartButton = null; restartBadgeView = null;
        headerCardView = null; headerTitleView = null; headerSummaryView = null; panelContainer = null; contentScrollView = null; contentColumn = null; screenActionContainer = null;
        LinearLayout root = vCol(); root.setGravity(Gravity.CENTER); root.setBackgroundColor(palette.windowBackground);
        int pad = dp(24); root.setPadding(pad, pad, pad, pad); root.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        TextView tvTitle = tv(text(R.string.gboard_patches_fatal_fallback_title), palette.textPrimary, 22f, Typeface.DEFAULT_BOLD); tvTitle.setGravity(Gravity.CENTER_HORIZONTAL);
        TextView tvSum = tv(text(R.string.gboard_patches_fatal_fallback_summary), palette.textSecondary, 14f, null); tvSum.setGravity(Gravity.CENTER_HORIZONTAL); tvSum.setLineSpacing(0f, 1.15f);
        root.addView(tvTitle); root.addView(tvSum, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0f, 0, 12, 0, 0)); setContentView(root);
    }

    private void detachKeyboardPreviewSafely() {
        var c = keyboardPreviewController; keyboardPreviewController = null;
        if (c != null) try { c.detach(); } catch (Throwable t) { try { Log.w(TAG, "Failed to detach keyboard preview", t); } catch (Throwable ignored) {} }
    }

    static boolean isEasyRootFeature(GboardPatchesSettingsContract.Feature feature) {
        return feature != null && !DETAILED_ROOT_FEATURE_CLASSES.contains(feature.getClass().getName());
    }

    static int countEasyRootFeatures(List<? extends GboardPatchesSettingsContract.Feature> rootFeatures) {
        if (rootFeatures == null) return 0;
        int count = 0;
        for (var feature : rootFeatures) if (isEasyRootFeature(feature)) count++;
        return count;
    }

    private View buildMenuModeToggleCard() {
        boolean detailed = GboardPatchesSettings.readDetailedMenuEnabled(featureHost().getContext());
        List<GboardPatchesSettingsContract.Feature> available = features == null ? Collections.emptyList() : features;
        int easyCount = countEasyRootFeatures(available), totalCount = available.size() + 1;
        String title = text(R.string.gboard_patches_detailed_menu_title);
        String summary = detailed
                ? GboardSettingsText.format(this, R.string.gboard_patches_detailed_menu_detailed_summary, totalCount)
                : GboardSettingsText.format(this, R.string.gboard_patches_detailed_menu_easy_summary, easyCount, totalCount);
        View card = createToggleRow(new GboardPatchesSettingsContract.ToggleRow(
                title, summary, true, detailed,
                checked -> GboardPatchesSettings.writeDetailedMenuEnabled(featureHost().getContext(), checked)));
        card.setLayoutParams(lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0f, 0, 6, 0, 0));
        return card;
    }

    private GboardPatchesSettingsContract.Screen buildRootScreen() {
        boolean detailedMenu = GboardPatchesSettings.readDetailedMenuEnabled(featureHost().getContext());
        return createRootScreen(featureHost(), features, BuildConfig.PATCH_AUTHOR, BuildConfig.PATCH_VERSION,
                () -> openExternalUrl(ABOUT_AUTHOR_URL), () -> openExternalUrl(ABOUT_PATCH_REPOSITORY_URL), detailedMenu);
    }

    static GboardPatchesSettingsContract.Screen createRootScreen(GboardPatchesSettingsContract.FeatureHost host,
            List<? extends GboardPatchesSettingsContract.Feature> rootFeatures, String aboutAuthor, String patchVersion, Runnable authorAction, Runnable repoAction) {
        return createRootScreen(host, rootFeatures, aboutAuthor, patchVersion, authorAction, repoAction, true);
    }

    static GboardPatchesSettingsContract.Screen createRootScreen(GboardPatchesSettingsContract.FeatureHost host,
            List<? extends GboardPatchesSettingsContract.Feature> rootFeatures, String aboutAuthor, String patchVersion, Runnable authorAction, Runnable repoAction, boolean detailedMenu) {
        List<GboardPatchesSettingsContract.Row> kb = new ArrayList<>(), voice = new ArrayList<>(), clip = new ArrayList<>(), sys = new ArrayList<>();
        Context context = host == null ? null : host.getContext();
        for (var feature : rootFeatures) {
            if (!detailedMenu && !isEasyRootFeature(feature)) continue;
            String badge = null; if (!feature.showRootEntryToggle() && context != null) try { badge = feature.getEntryBadge(context); } catch (Throwable ignored) {}
            var navRow = new GboardPatchesSettingsContract.NavigationRow(feature.getEntryTitle(), feature.getEntrySummary(), badge, true, () -> feature.openRootEntry(host));
            var dec = feature.getEntryIcon() != GboardPatchesIcons.NONE ? new GboardPatchesSettingsContract.RowDecoration().leadingIcon(feature.getEntryIcon(), feature.getEntryTone()) : null;
            if (feature.showRootEntryToggle()) {
                var st = GboardFeatureEntryState.inspect(feature, host);
                if (st.getMasterToggle() != null) { if (dec == null) dec = new GboardPatchesSettingsContract.RowDecoration(); dec.entryToggle(st.getMasterToggle()); }
            }
            if (dec != null) navRow.setDecoration(dec);
            String key = feature.getRootSectionKey();
            if (GboardPatchesSettingsContract.ROOT_SECTION_VOICE_INPUT.equals(key)) voice.add(navRow);
            else if (GboardPatchesSettingsContract.ROOT_SECTION_CLIPBOARD_SHARING.equals(key)) clip.add(navRow);
            else if (GboardPatchesSettingsContract.ROOT_SECTION_SYSTEM.equals(key)) sys.add(navRow);
            else kb.add(navRow);
        }
        List<GboardPatchesSettingsContract.Row> sysAndPref = new ArrayList<>();
        if (detailedMenu) {
            sysAndPref.add(new GboardPatchesSettingsContract.SelectorRow(GboardSettingsText.get(context, R.string.gboard_patches_language_title),
                    GboardSettingsText.get(context, R.string.gboard_patches_language_summary), currentLanguageLabel(context), true, () -> showLanguageDialog(host))
                    .setDecoration(new GboardPatchesSettingsContract.RowDecoration().leadingIcon(GboardPatchesIcons.TRANSLATE, "slate")));
        }
        sysAndPref.addAll(sys);
        List<GboardPatchesSettingsContract.Section> sections = new ArrayList<>();
        addSectionIfNonEmpty(sections, context, R.string.gboard_patches_section_voice_input, voice);
        addSectionIfNonEmpty(sections, context, R.string.gboard_patches_section_keyboard, kb);
        addSectionIfNonEmpty(sections, context, R.string.gboard_patches_section_clipboard_sharing, clip);
        addSectionIfNonEmpty(sections, context, R.string.gboard_patches_section_system, sysAndPref);
        String rootTitle = GboardSettingsText.get(context, R.string.gboard_patches_activity_title);
        return new GboardPatchesSettingsContract.Screen(rootTitle, GboardSettingsText.get(context, R.string.gboard_patches_header_badge),
                rootTitle, GboardSettingsText.get(context, R.string.gboard_patches_header_summary), Collections.emptyList(), sections);
    }

    private static void addSectionIfNonEmpty(List<GboardPatchesSettingsContract.Section> s, Context c, int id, List<GboardPatchesSettingsContract.Row> r) {
        if (!r.isEmpty()) s.add(new GboardPatchesSettingsContract.Section(GboardSettingsText.get(c, id), r));
    }

    private static void showLanguageDialog(GboardPatchesSettingsContract.FeatureHost host) {
        if (host == null) return;
        Context c = host.getContext(); String[] sup = GboardSettingsLocaleManager.supportedLanguageTags(), l = new String[sup.length + 1], v = new String[sup.length + 1];
        l[0] = GboardSettingsText.get(c, R.string.gboard_patches_language_system_label); v[0] = GboardSettingsLocaleManager.LANGUAGE_SYSTEM;
        for (int i = 0; i < sup.length; i++) { v[i + 1] = sup[i]; l[i + 1] = languageLabelForTag(c, sup[i]); }
        GboardPatchesSettingsContract.showChoiceDialog(host, GboardSettingsText.get(c, R.string.gboard_patches_language_title), l, v,
                c == null ? GboardSettingsLocaleManager.LANGUAGE_SYSTEM : GboardSettingsLocaleManager.readLanguagePreference(GboardPatchesSettings.preferences(c)),
                "", () -> {}, value -> { if (c == null) return; GboardSettingsLocaleManager.writeLanguagePreference(c, value); if (c instanceof Activity a) a.recreate(); else GboardPatchesSettingsContract.refresh(host); });
    }

    private static String currentLanguageLabel(Context c) {
        String pref = GboardSettingsLocaleManager.readLanguagePreference(c == null ? null : GboardPatchesSettings.preferences(c));
        return !GboardSettingsLocaleManager.LANGUAGE_SYSTEM.equals(pref) ? languageLabelForTag(c, pref)
                : GboardSettingsText.format(c, R.string.gboard_patches_language_system_value, languageLabelForTag(c, GboardSettingsLocaleManager.resolveEffectiveLanguageTag(pref, Locale.getDefault())));
    }

    private static String languageLabelForTag(Context c, String tag) {
        if (GboardSettingsLocaleManager.LANGUAGE_ENGLISH.equals(tag)) return GboardSettingsText.get(c, R.string.gboard_patches_language_english_label);
        if (GboardSettingsLocaleManager.LANGUAGE_TRADITIONAL_CHINESE.equals(tag)) return GboardSettingsText.get(c, R.string.gboard_patches_language_traditional_chinese_label);
        return GboardSettingsLocaleManager.displayNameForLanguageTag(tag);
    }

    private GboardPatchesSettingsContract.Screen buildFeatureErrorScreen(GboardPatchesSettingsContract.Feature feature) {
        return new GboardPatchesSettingsContract.Screen(feature != null ? feature.getEntryTitle() : TOOLBAR_TITLE_PATCHES,
                text(R.string.gboard_patches_header_badge), text(R.string.gboard_patches_error_header_title), text(R.string.gboard_patches_error_header_summary),
                Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(text(R.string.gboard_patches_error_row_title),
                        text(R.string.gboard_patches_error_row_summary), GboardPatchesSettingsContract.StatusTone.WARNING)), Collections.emptyList());
    }

    private static final class StandardRowViews {
        final LinearLayout row, textColumn; final TextView titleView, summaryView;
        StandardRowViews(LinearLayout r, LinearLayout tc, TextView tv, TextView sv) { row = r; textColumn = tc; titleView = tv; summaryView = sv; }
    }

    private StandardRowViews buildStandardRow(GboardPatchesSettingsContract.Row rowModel, boolean includePreview) {
        LinearLayout row = buildRowContainer(LinearLayout.HORIZONTAL), textCol = buildRowTextColumn(true);
        TextView titleView = buildRowTitle(rowModel.getTitle()), summaryView = buildRowSummary(rowModel.getSummary(), false);
        textCol.addView(titleView); textCol.addView(summaryView);
        if (includePreview) addPreviewBelowSummary(textCol, rowModel);
        row.addView(textCol); return new StandardRowViews(row, textCol, titleView, summaryView);
    }

    private View createRowView(GboardPatchesSettingsContract.Row row) {
        if (row instanceof GboardPatchesSettingsContract.CustomViewRow r) return r.getViewFactory().create(featureHost());
        if (row instanceof GboardPatchesSettingsContract.ToggleRow r) return createToggleRow(r);
        if (row instanceof GboardPatchesSettingsContract.NavigationRow r) return createNavigationRow(r);
        if (row instanceof GboardPatchesSettingsContract.SelectorRow r) return createSelectorRow(r);
        if (row instanceof GboardPatchesSettingsContract.SliderRow r) return createSliderRow(r);
        if (row instanceof GboardPatchesSettingsContract.DetailRow r) return createDetailRow(r);
        if (row instanceof GboardPatchesSettingsContract.DangerRow r) return createDangerRow(r);
        if (row instanceof GboardPatchesSettingsContract.CommandRow r) return createCommandRow(r);
        if (row instanceof GboardPatchesSettingsContract.SwitchRow r) {
            var tr = new GboardPatchesSettingsContract.ToggleRow(r.getTitle(), r.getSummary(), r.isEnabled(), r.isChecked(), r.getToggleAction(), r.getPreviewSpec());
            tr.setDecoration(r.getDecoration()); return createToggleRow(tr);
        }
        if (row instanceof GboardPatchesSettingsContract.ActionRow r) {
            return r.shouldShowChevron() ? createNavigationRow(new GboardPatchesSettingsContract.NavigationRow(r.getTitle(), r.getSummary(), null, r.isEnabled(), r.getAction(), r.getPreviewSpec()))
                    : createCommandRow(new GboardPatchesSettingsContract.CommandRow(r.getTitle(), r.getSummary(), r.isEnabled(), r.getAction(), r.getPreviewSpec()));
        }
        if (row instanceof GboardPatchesSettingsContract.InfoRow r) return createDetailRow(new GboardPatchesSettingsContract.DetailRow(r.getTitle(), r.getSummary(), r.isEnabled(), isLikelyMonospace(r.getSummary())));
        throw new IllegalArgumentException("Unsupported row type: " + row.getClass().getName());
    }

    private Switch createConfiguredSwitch(boolean master, boolean checked, boolean enabled) {
        Switch sw = new Switch(this); sw.setShowText(false);
        var c = master ? new GboardPatchesSwitchDrawables.Colors(palette.masterSwitchTrackOn, palette.masterSwitchTrackOff, palette.masterSwitchOutlineOff,
                        palette.masterSwitchThumbOn, palette.masterSwitchOutlineOff, palette.masterSwitchTrackOn)
                : new GboardPatchesSwitchDrawables.Colors(palette.accent, GboardPatchesSwitchDrawables.blend(palette.surface, palette.textSecondary, 0.18f),
                        palette.textSecondary, palette.onAccent, palette.textSecondary, palette.accent);
        float d = getResources().getDisplayMetrics().density; sw.setSwitchMinWidth(dp(GboardPatchesSwitchDrawables.TRACK_WIDTH_DP));
        sw.setThumbDrawable(new GboardPatchesSwitchDrawables.ThumbDrawable(d, c)); sw.setTrackDrawable(new GboardPatchesSwitchDrawables.TrackDrawable(d, c));
        sw.setChecked(checked); sw.setEnabled(enabled); sw.setAlpha(enabled ? 1f : DISABLED_CONTENT_ALPHA);
        sw.setClickable(false); sw.setFocusable(false); sw.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO); return sw;
    }

    private static void bindCheckableAccessibility(View host, String className, java.util.function.BooleanSupplier isChecked) {
        host.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override public void onInitializeAccessibilityNodeInfo(View h, android.view.accessibility.AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(h, info); info.setClassName(className); info.setCheckable(true); info.setChecked(isChecked.getAsBoolean());
            }
        });
    }

    private View createToggleRow(GboardPatchesSettingsContract.ToggleRow rowModel) {
        StandardRowViews views = buildStandardRow(rowModel, true);
        Switch switchView = createConfiguredSwitch(false, rowModel.isChecked(), rowModel.isEnabled()); switchView.setShowText(false);
        switchView.setOnCheckedChangeListener((b, isChecked) -> runToggleInBackground(rowModel, isChecked, "toggle switch row"));
        views.row.addView(switchView, trailingLayoutParams(0)); bindCheckableAccessibility(views.row, Switch.class.getName(), switchView::isChecked);
        views.row.setOnClickListener(view -> { if (views.row.isEnabled()) runSafely("toggle switch row", switchView::toggle); });
        boolean en = rowModel.isEnabled(); views.row.setEnabled(en); views.row.setClickable(en); views.row.setFocusable(en); views.row.setAlpha(1f);
        views.titleView.setTextColor(primaryTextColor(en)); views.summaryView.setTextColor(secondaryTextColor(en)); return views.row;
    }

    private View createNavigationRow(GboardPatchesSettingsContract.NavigationRow rowModel) {
        var dec = rowModel.getDecoration();
        if (dec != null && dec.getEntryToggle() != null) return createSplitNavigationRow(rowModel, dec.getEntryToggle());
        StandardRowViews views = buildStandardRow(rowModel, true);
        TextView valueView = rowModel.getTrailingText() != null && !rowModel.getTrailingText().isEmpty() ? buildTrailingBadge(rowModel.getTrailingText()) : null;
        if (valueView != null) views.row.addView(valueView, trailingLayoutParams(dp(10)));
        ImageView chevronView = rowModel.shouldShowChevron() ? buildChevronView() : null; if (chevronView != null) views.row.addView(chevronView);
        bindActionRowState(views.row, views.titleView, views.summaryView, chevronView, rowModel.isEnabled());
        if (valueView != null) valueView.setAlpha(rowModel.isEnabled() ? 1f : DISABLED_CONTENT_ALPHA);
        views.row.setOnClickListener(view -> { if (views.row.isEnabled()) runSafely("handle navigation row", rowModel.getAction()); });
        return views.row;
    }

    private View createSplitNavigationRow(GboardPatchesSettingsContract.NavigationRow rowModel, GboardPatchesSettingsContract.ToggleRow entryToggle) {
        LinearLayout row = buildRowContainer(LinearLayout.HORIZONTAL); row.setPadding(0, 0, 0, 0);
        LinearLayout navPart = hRow(16, 16, 0, 16, 72, true); navPart.setLayoutParams(lpG(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f, Gravity.CENTER_VERTICAL));
        LinearLayout tc = buildRowTextColumn(true); tc.addView(buildRowTitle(rowModel.getTitle())); tc.addView(buildRowSummary(rowModel.getSummary(), false)); navPart.addView(tc);
        navPart.setOnClickListener(v -> { if (rowModel.isEnabled()) runSafely("navigate to feature", rowModel.getAction()); }); row.addView(navPart);
        View div = new View(this); div.setBackgroundColor(blendAlpha(palette.textSecondary, 0.3f)); row.addView(div, lpG(dp(1), dp(36), 0f, Gravity.CENTER_VERTICAL));
        LinearLayout switchPart = hRow(14, 0, 16, 0, 72, true); switchPart.setGravity(Gravity.CENTER);
        switchPart.setEnabled(entryToggle.isEnabled()); switchPart.setFocusable(entryToggle.isEnabled()); switchPart.setClickable(entryToggle.isEnabled());
        switchPart.setContentDescription(entryToggle.getTitle()); switchPart.setLayoutParams(lpG(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0f, Gravity.CENTER_VERTICAL));
        Switch sw = createConfiguredSwitch(false, entryToggle.isChecked(), entryToggle.isEnabled()); switchPart.addView(sw);
        bindCheckableAccessibility(switchPart, Switch.class.getName(), sw::isChecked);
        switchPart.setOnClickListener(v -> { if (entryToggle.isEnabled()) { sw.toggle(); runToggleInBackground(entryToggle, sw.isChecked(), "toggle feature entry switch"); } });
        row.addView(switchPart); return row;
    }

    private View createSelectorRow(GboardPatchesSettingsContract.SelectorRow rowModel) {
        StandardRowViews views = buildStandardRow(rowModel, false);
        LinearLayout textColumn = views.textColumn; addPreviewBelowSummary(textColumn, rowModel);
        TextView valueView = rowModel.getCurrentValue() != null && !rowModel.getCurrentValue().isEmpty() ? buildTrailingValue(rowModel.getCurrentValue()) : null;
        if (valueView != null) views.row.addView(valueView, trailingLayoutParams(dp(8)));
        ImageView chevronView = buildChevronView(); views.row.addView(chevronView);
        bindActionRowState(views.row, views.titleView, views.summaryView, chevronView, rowModel.isEnabled());
        if (valueView != null) valueView.setAlpha(rowModel.isEnabled() ? 1f : DISABLED_CONTENT_ALPHA);
        views.row.setOnClickListener(v -> { if (views.row.isEnabled()) runSafely("handle selector row", rowModel.getAction()); });
        return views.row;
    }

    private View createSliderRow(GboardPatchesSettingsContract.SliderRow rowModel) {
        var colors = new GboardPatchesSliderRowView.Colors(palette.surface, palette.textPrimary, palette.textSecondary, palette.textTertiary,
                palette.accent, palette.onAccent, palette.accentContainer, palette.onAccentContainer, palette.pressedOverlay);
        LinearLayout row = GboardPatchesSliderRowView.create(this, rowModel, colors, v -> {
            boolean req = rowModel.isRestartRequired(); String tag = req ? currentLocaleTag() : "";
            try {
                backgroundStateExecutor.execute(() -> {
                    try {
                        if (rowModel.getChangeAction() != null) rowModel.getChangeAction().accept(v);
                        if (req) { GboardRestartPendingChanges.observe(rowModel.getRestartKey(), Integer.toString(v), tag); postToDecorView(this::renderCurrentScreenSafely); }
                    } catch (Throwable t) { Log.w(TAG, "Failed to persist slider row value", t); }
                });
            } catch (RejectedExecutionException ignored) {}
        });
        addPreviewBelowSummary(row, rowModel); return row;
    }

    private View createDetailRow(GboardPatchesSettingsContract.DetailRow rowModel) {
        LinearLayout row = buildRowContainer(LinearLayout.VERTICAL);
        TextView title = buildRowTitle(rowModel.getTitle()), summary = buildRowSummary(rowModel.getSummary(), rowModel.isMonospace());
        row.addView(title); row.addView(summary);
        title.setTextColor(primaryTextColor(rowModel.isEnabled())); summary.setTextColor(secondaryTextColor(rowModel.isEnabled()));
        row.setEnabled(rowModel.isEnabled()); return row;
    }

    private View createCommandRow(GboardPatchesSettingsContract.CommandRow rowModel) {
        StandardRowViews views = buildStandardRow(rowModel, true);
        bindActionRowState(views.row, views.titleView, views.summaryView, null, rowModel.isEnabled());
        views.row.setOnClickListener(v -> { if (views.row.isEnabled()) runSafely("handle command row", rowModel.getAction()); });
        return views.row;
    }

    private View createDangerRow(GboardPatchesSettingsContract.DangerRow rowModel) {
        View row = createCommandRow(rowModel);
        row.setOnClickListener(v -> { if (row.isEnabled()) showConfirmDialog(rowModel.getConfirmTitle(), rowModel.getConfirmMessage(), rowModel.getAction()); });
        return row;
    }

    private View createStatusBlockView(GboardPatchesSettingsContract.StatusBlock block) {
        var tone = block.getTone(); boolean w = tone == GboardPatchesSettingsContract.StatusTone.WARNING, info = tone == GboardPatchesSettingsContract.StatusTone.INFO;
        LinearLayout card = vCol(); card.setPadding(dp(18), dp(16), dp(18), dp(16));
        card.setBackground(roundedBg(w ? palette.warningContainer : (info ? palette.accentContainer : palette.surface), SEGMENT_OUTER_RADIUS_DP, 0, 0));
        card.setLayoutParams(lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0f, 0, 12, 0, 0));
        TextView tvT = tv(block.getTitle(), w ? palette.warning : (info ? palette.onAccentContainer : palette.textPrimary), 16f, mediumTypeface());
        tvT.setVisibility(TextUtils.isEmpty(block.getTitle()) ? View.GONE : View.VISIBLE);
        TextView tvS = tv(block.getSummary(), w ? palette.warning : (info ? palette.onAccentContainer : palette.textSecondary), 14f, null);
        tvS.setLayoutParams(lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0f, 0, 4, 0, 0));
        tvS.setVisibility(TextUtils.isEmpty(block.getSummary()) ? View.GONE : View.VISIBLE);
        if (isLikelyMonospace(block.getSummary())) { tvS.setTypeface(Typeface.MONOSPACE); tvS.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f); }
        card.addView(tvT); card.addView(tvS); return card;
    }

    private View createSectionView(GboardPatchesSettingsContract.Section section) {
        boolean fb = section.getStyle() == GboardPatchesSettingsContract.SectionStyle.FULL_BLEED;
        LinearLayout container = fb ? vCol() : buildSectionColumn(); if (fb) container.setLayoutParams(lpWrapMatch());
        if (section.getTitle() != null && !section.getTitle().isEmpty()) {
            LinearLayout hRow = hRow(0, 0, 0, 0, 0, false); hRow.setClickable(false); hRow.setFocusable(false);
            hRow.setLayoutParams(lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0f, 6, 0, 6, 8));
            View bar = new View(this); bar.setBackground(roundedBg(palette.restartPending, 2, 0, 0));
            hRow.addView(bar, lp(dp(3), dp(13), 0f, 0, 0, 8, 0));
            hRow.addView(buildSectionTitleText(section.getTitle()), lpWrapMatch()); container.addView(hRow);
        }
        if (section.getDescription() != null && !section.getDescription().isEmpty()) container.addView(buildSectionSummary(section.getDescription()));
        List<GboardPatchesSettingsContract.Row> items = section.getItems();
        if (fb) { for (var item : items) container.addView(createRowView(item)); return container; }
        if (items.isEmpty()) return container;
        boolean adv = section.getStyle() == GboardPatchesSettingsContract.SectionStyle.ADVANCED;
        LinearLayout list = buildSegmentList();
        for (int i = 0; i < items.size(); i++) {
            var item = items.get(i); View rv = createRowView(item); noteRenderedRow(item, rv);
            if (!(item instanceof GboardPatchesSettingsContract.CustomViewRow)) rv.setBackground(buildSegmentBackground(i, items.size(), adv));
            applySegmentGap(rv, i);
            if (item instanceof GboardPatchesSettingsContract.SearchRow) rv.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(blendAlpha(palette.accent, RIPPLE_ACCENT_ALPHA)), roundedBg(palette.accentContainer, 28, blendAlpha(palette.accent, 0.6f), 1), null));
            list.addView(rv);
        }
        container.addView(list); return container;
    }

    private void runToggleInBackground(GboardPatchesSettingsContract.Row rowModel, boolean checked, String opName) {
        var action = toggleActionOf(rowModel); if (action == null) return;
        try {
            backgroundStateExecutor.execute(() -> {
                try { action.accept(checked); } catch (Throwable t) { Log.w(TAG, "Failed to " + opName, t); }
                postToDecorView(this::renderCurrentScreenSafely);
            });
        } catch (RejectedExecutionException ignored) {}
    }

    private static GboardPatchesSettingsContract.ToggleAction toggleActionOf(GboardPatchesSettingsContract.Row row) {
        if (row instanceof GboardPatchesSettingsContract.ToggleRow r) return r.getToggleAction();
        return row instanceof GboardPatchesSettingsContract.SwitchRow r ? r.getToggleAction() : null;
    }

    private static boolean isRowChecked(GboardPatchesSettingsContract.Row row) {
        if (row instanceof GboardPatchesSettingsContract.ToggleRow r) return r.isChecked();
        return row instanceof GboardPatchesSettingsContract.SwitchRow r && r.isChecked();
    }

    private void bindActionRowState(LinearLayout row, TextView tvTitle, TextView tvSum, View chevron, boolean en) {
        row.setEnabled(en); row.setClickable(en); row.setAlpha(1f);
        tvTitle.setTextColor(primaryTextColor(en)); tvSum.setTextColor(secondaryTextColor(en));
        if (chevron != null) chevron.setAlpha(en ? 0.7f : DISABLED_CONTENT_ALPHA);
    }

    private int primaryTextColor(boolean en) { return en ? palette.textPrimary : blendAlpha(palette.textPrimary, DISABLED_CONTENT_ALPHA); }
    private int secondaryTextColor(boolean en) { return en ? summaryTextColor() : blendAlpha(summaryTextColor(), DISABLED_CONTENT_ALPHA); }
    private int summaryTextColor() { return GboardPatchesSwitchDrawables.blend(palette.textSecondary, palette.textTertiary, 0.5f); }

    private void runSafely(String opName, Runnable action) {
        try { action.run(); }
        catch (Throwable t) {
            Log.w(TAG, "Failed to " + opName, t);
            if (t instanceof ActivityNotFoundException || t instanceof UnsupportedOperationException) Toast.makeText(this, ACTION_UNAVAILABLE_FAILED, Toast.LENGTH_SHORT).show();
            renderCurrentScreenSafely();
        }
    }

    private LinearLayout buildRowContainer(int orientation) {
        LinearLayout r = new LinearLayout(this); r.setOrientation(orientation); r.setGravity(Gravity.CENTER_VERTICAL);
        r.setMinimumHeight(dp(72)); r.setPadding(dp(16), dp(16), dp(16), dp(16));
        r.setBackground(buildSegmentBackground(0, 1, false)); r.setLayoutParams(lpWrapMatch()); return r;
    }

    private LinearLayout buildSectionColumn() {
        LinearLayout c = vCol(); c.setLayoutParams(lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0f, 0, 18, 0, 0)); return c;
    }

    private LinearLayout buildSegmentList() { LinearLayout l = vCol(); l.setLayoutParams(lpWrapMatch()); return l; }

    private void applySegmentGap(View rowView, int i) {
        LinearLayout.LayoutParams p = rowView.getLayoutParams() instanceof LinearLayout.LayoutParams l ? l : lpWrapMatch();
        p.topMargin = i == 0 ? 0 : dp(SEGMENT_GAP_DP); rowView.setLayoutParams(p);
    }

    private Drawable buildSegmentBackground(int index, int count, boolean advanced) {
        int base = advanced ? palette.advancedContainer : palette.surface;
        SegmentShapeDrawable shape = new SegmentShapeDrawable(base, GboardPatchesSwitchDrawables.blend(base, palette.accent, PRESSED_ACCENT_FRACTION),
                segmentRadii(index, count), dp(SEGMENT_OUTER_RADIUS_DP), SEGMENT_PRESS_ANIMATION_MS);
        shape.setStroke(dp(1), palette.surfaceStroke);
        return new RippleDrawable(ColorStateList.valueOf(blendAlpha(palette.accent, RIPPLE_ACCENT_ALPHA)), shape, null);
    }

    private float[] segmentRadii(int index, int count) {
        float o = dp(SEGMENT_OUTER_RADIUS_DP), i = dp(SEGMENT_INNER_RADIUS_DP), top = index <= 0 ? o : i, bot = index >= count - 1 ? o : i;
        return new float[] { top, top, top, top, bot, bot, bot, bot };
    }

    private LinearLayout buildRowTextColumn(boolean trailing) {
        LinearLayout col = vCol(); col.setLayoutParams(lpG(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f, Gravity.CENTER_VERTICAL));
        col.setPaddingRelative(0, 0, trailing ? dp(16) : 0, 0); return col;
    }

    private TextView buildRowTitle(CharSequence t) { TextView v = tv(t, palette.textPrimary, ROW_TITLE_SP, mediumTypeface()); v.setLayoutParams(lpWrapMatch()); return v; }

    private TextView buildRowSummary(String t, boolean mono) {
        TextView v = tv(t, summaryTextColor(), ROW_SUMMARY_SP, null); v.setLineSpacing(0f, 1.1f);
        v.setLayoutParams(lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0f, 0, 4, 0, 0));
        v.setVisibility(TextUtils.isEmpty(t) ? View.GONE : View.VISIBLE);
        if (mono || isLikelyMonospace(t)) { v.setTypeface(Typeface.MONOSPACE); v.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f); v.setLineSpacing(0f, 1.0f); }
        return v;
    }

    private TextView buildSectionTitleText(String t) {
        TextView v = tv(t, palette.accent, 11.5f, Typeface.create("sans-serif-medium", Typeface.BOLD)); v.setAllCaps(true); v.setLetterSpacing(0.09f); return v;
    }

    private TextView buildSectionSummary(String t) {
        TextView v = tv(t, palette.textSecondary, 14f, null);
        v.setLayoutParams(lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0f, 16, 0, 16, 10));
        v.setVisibility(TextUtils.isEmpty(t) ? View.GONE : View.VISIBLE);
        if (isLikelyMonospace(t)) { v.setTypeface(Typeface.MONOSPACE); v.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f); }
        return v;
    }

    private TextView buildTrailingValue(String t) {
        TextView v = tv(t, palette.accent, 13.5f, mediumTypeface());
        v.setGravity(Gravity.CENTER_VERTICAL); v.setSingleLine(true); v.setEllipsize(TextUtils.TruncateAt.END); v.setMaxWidth(dp(160)); return v;
    }

    private TextView buildTrailingBadge(String t) {
        TextView v = tv(t, palette.accent, 12f, mediumTypeface()); v.setGravity(Gravity.CENTER); v.setSingleLine(true); v.setEllipsize(TextUtils.TruncateAt.END);
        v.setMaxWidth(dp(132)); v.setPadding(dp(10), dp(4), dp(10), dp(4)); v.setBackground(roundedBg(blendAlpha(palette.accent, 0.13f), 12, 0, 0)); return v;
    }

    private View buildRootVersionFooter() {
        TextView f = tv("Rambler Bangla v" + BuildConfig.PATCH_VERSION + " · by " + BuildConfig.PATCH_AUTHOR + " (GPLv3)", palette.textSecondary, 12f, null);
        f.setGravity(Gravity.CENTER); f.setPadding(dp(16), dp(22), dp(16), dp(12)); f.setClickable(true); f.setFocusable(true);
        f.setBackground(buildRippleDrawable(dp(12))); f.setOnClickListener(v -> runSafely("open repository", () -> openExternalUrl(ABOUT_PATCH_REPOSITORY_URL)));
        f.setLayoutParams(lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0f, 0, 4, 0, 0)); return f;
    }

    private Drawable createIcon(int icon, int color) { return GboardPatchesIcons.create(icon, color, getResources().getDisplayMetrics().density); }

    private ImageView buildChevronView() {
        ImageView cv = new ImageView(this); Drawable d = createIcon(GboardPatchesIcons.CHEVRON_RIGHT, palette.textSecondary);
        if (d != null) {
            d.setAutoMirrored(true);
            if (!d.isAutoMirrored() && getResources().getConfiguration().getLayoutDirection() == View.LAYOUT_DIRECTION_RTL) {
                Drawable rtl = createIcon(GboardPatchesIcons.CHEVRON_LEFT, palette.textSecondary); if (rtl != null) d = rtl;
            }
        }
        cv.setImageDrawable(d); cv.setScaleType(ImageView.ScaleType.FIT_CENTER); cv.setAlpha(0.7f);
        cv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO); cv.setLayoutParams(lpG(dp(20), dp(20), 0f, Gravity.CENTER_VERTICAL)); return cv;
    }

    private void addPreviewBelowSummary(LinearLayout textColumn, GboardPatchesSettingsContract.Row rowModel) {
        View btn = buildPreviewButton(rowModel); if (btn != null) textColumn.addView(btn);
    }

    private View buildPreviewButton(GboardPatchesSettingsContract.Row rowModel) {
        var previewSpec = rowModel.getPreviewSpec(); if (previewSpec == null) return null;
        LinearLayout btn = hRow(12, 8, 14, 8, 48, false); btn.setMinimumWidth(dp(48));
        btn.setBackground(roundedRipple(blendAlpha(palette.accent, 0.13f), 24, palette.pressedOverlay));
        ImageView iv = new ImageView(this);
        iv.setImageDrawable(createIcon(previewSpec.hasVideo() ? GboardPatchesIcons.PLAY : GboardPatchesIcons.IMAGE, palette.accent));
        iv.setImageTintList(ColorStateList.valueOf(palette.accent)); btn.addView(iv, lp(dp(18), dp(18)));
        TextView lv = tv(text(R.string.gboard_patches_preview_label), palette.accent, 13f, mediumTypeface()); lv.setSingleLine(true);
        btn.addView(lv, lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0f, 6, 0, 0, 0));
        btn.setContentDescription(GboardSettingsText.format(this, R.string.gboard_patches_preview_row_description, rowModel.getTitle()));
        btn.setOnClickListener(v -> runSafely("show row preview", () -> showPreviewSheet(rowModel, previewSpec)));
        btn.setLayoutParams(lpG(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0f, Gravity.START));
        ((LinearLayout.LayoutParams) btn.getLayoutParams()).topMargin = dp(10); return btn;
    }

    private LinearLayout.LayoutParams trailingLayoutParams(int endMargin) {
        LinearLayout.LayoutParams p = lpG(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0f, Gravity.CENTER_VERTICAL);
        p.setMarginEnd(endMargin); return p;
    }

    private boolean isLikelyMonospace(String s) {
        return s != null && s.contains("\n") && (s.contains("|--") || s.contains("`--") || s.contains("├─")
                || s.contains("└─") || s.contains("\n  |") || s.startsWith("[PC]") || s.startsWith("[This device]") || s.startsWith("http://") || s.startsWith("https://"));
    }

    private static Typeface mediumTypeface() { return Typeface.create("sans-serif-medium", Typeface.NORMAL); }

    private void dismissOpenDialogs() {
        List<Dialog> dialogs = new ArrayList<>(openDialogs); openDialogs.clear();
        for (int i = dialogs.size() - 1; i >= 0; i--) {
            Dialog d = dialogs.get(i);
            if (d != null) try { if (d.isShowing()) d.dismiss(); } catch (Throwable t) { Log.w(TAG, "Failed to dismiss settings dialog during teardown", t); }
        }
    }

    private void tintDialogButtons(AlertDialog dialog) {
        for (int which : new int[] { AlertDialog.BUTTON_POSITIVE, AlertDialog.BUTTON_NEGATIVE, AlertDialog.BUTTON_NEUTRAL }) {
            TextView btn = dialog.getButton(which); if (btn != null) btn.setTextColor(palette.accent);
        }
    }

    private int parsePositiveInteger(String v) {
        if (v == null) return -1;
        try { int parsed = Integer.parseInt(v.trim()); return parsed > 0 ? parsed : -1; } catch (NumberFormatException ignored) { return -1; }
    }

    private void updateScreenActionObstruction() {
        if (keyboardPreviewController != null && screenActionContainer != null) {
            keyboardPreviewController.setBottomObstruction(screenActionContainer.getVisibility() == View.VISIBLE ? screenActionContainer.getHeight() : 0);
        }
    }

    private TextView buildPrimaryActionButton(CharSequence text, boolean en) {
        TextView btn = tv(text, en ? palette.onAccent : blendAlpha(palette.textPrimary, DISABLED_CONTENT_ALPHA), ROW_TITLE_SP, mediumTypeface());
        btn.setGravity(Gravity.CENTER); btn.setMinHeight(dp(56)); btn.setPadding(dp(24), dp(12), dp(24), dp(12)); btn.setMaxLines(2); btn.setEllipsize(TextUtils.TruncateAt.END);
        btn.setBackground(new RippleDrawable(ColorStateList.valueOf(blendAlpha(palette.onAccent, 0.16f)),
                roundedBg(en ? palette.accent : blendAlpha(palette.textPrimary, 0.12f), 999, 0, 0), roundedBg(Color.WHITE, 999, 0, 0)));
        btn.setEnabled(en); btn.setClickable(en); btn.setFocusable(en); btn.setLayoutParams(lpWrapMatch()); return btn;
    }

    private LinearLayout.LayoutParams lpWrapMatch() { return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT); }
    private LinearLayout.LayoutParams lp(int w, int h) { return new LinearLayout.LayoutParams(w, h); }
    private LinearLayout.LayoutParams lp(int w, int h, float weight) { return new LinearLayout.LayoutParams(w, h, weight); }
    private LinearLayout.LayoutParams lpG(int w, int h, float wt, int grav) { var p = new LinearLayout.LayoutParams(w, h, wt); p.gravity = grav; return p; }
    private LinearLayout.LayoutParams lp(int w, int h, float wt, int l, int t, int r, int b) {
        var p = new LinearLayout.LayoutParams(w, h, wt); p.setMargins(dp(l), dp(t), dp(r), dp(b)); p.setMarginStart(dp(l)); p.setMarginEnd(dp(r)); return p;
    }
    private static FrameLayout.LayoutParams flp(int w, int h, int grav) { return new FrameLayout.LayoutParams(w, h, grav); }
    private LinearLayout vCol() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l; }
    private LinearLayout hRow(int l, int t, int r, int b, int minH, boolean ripple) {
        LinearLayout row = new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL); row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPaddingRelative(dp(l), dp(t), dp(r), dp(b)); if (minH > 0) row.setMinimumHeight(dp(minH));
        row.setClickable(true); row.setFocusable(true); if (ripple) row.setBackground(buildRippleDrawable(0)); return row;
    }
    private TextView tv(CharSequence t, int c, float sp, Typeface tf) {
        TextView v = new TextView(this); if (t != null) v.setText(t);
        v.setTextColor(c); v.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp); if (tf != null) v.setTypeface(tf); return v;
    }
    private GradientDrawable roundedBg(int c, int rDp, int sc, int sDp) {
        GradientDrawable d = new GradientDrawable(); d.setColor(c); if (rDp > 0) d.setCornerRadius(dp(rDp)); if (sDp > 0) d.setStroke(dp(sDp), sc); return d;
    }
    private GradientDrawable ovalBg(int c, int sc, int sDp) { GradientDrawable d = roundedBg(c, 0, sc, sDp); d.setShape(GradientDrawable.OVAL); return d; }
    private Drawable roundedRipple(int fill, int rDp, int ripple) { return new RippleDrawable(ColorStateList.valueOf(ripple), roundedBg(fill, rDp, 0, 0), null); }
    private Drawable buildRippleDrawable(int rDp) { return new RippleDrawable(ColorStateList.valueOf(palette.pressedOverlay), null, roundedBg(Color.WHITE, rDp, 0, 0)); }
    private int blendAlpha(int c, float a) { return Color.argb(Math.round(Color.alpha(c) * a), Color.red(c), Color.green(c), Color.blue(c)); }
    private String text(int id) { return GboardSettingsText.get(this, id); }
    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }
    private GboardPatchesSettingsContract.FeatureHost featureHost() { return rebindableHost != null ? rebindableHost : this; }
    private static GboardPatchesSettingsActivity currentLiveActivity() { var a = activeInstanceRef.get(); return (a == null || a.isFinishing() || a.isDestroyed()) ? null : a; }

    private void registerPendingSafOperation(PendingSafOperation op) {
        clearPendingSafToken(); String token = UUID.randomUUID().toString();
        synchronized (PENDING_SAF_OPERATIONS) {
            while (PENDING_SAF_OPERATIONS.size() >= MAX_PENDING_SAF_OPERATIONS) {
                var it = PENDING_SAF_OPERATIONS.keySet().iterator(); if (!it.hasNext()) break; it.next(); it.remove();
            }
            PENDING_SAF_OPERATIONS.put(token, op);
        }
        pendingSafToken = token;
    }

    private PendingSafOperation consumePendingSafOperation(PendingSafOperation.Kind kind) {
        String token = pendingSafToken; pendingSafToken = null; if (token == null) return null;
        PendingSafOperation op; synchronized (PENDING_SAF_OPERATIONS) { op = PENDING_SAF_OPERATIONS.remove(token); }
        return (op == null || op.kind != kind) ? null : op;
    }

    private void clearPendingSafToken() {
        String token = pendingSafToken; pendingSafToken = null;
        if (token != null) synchronized (PENDING_SAF_OPERATIONS) { PENDING_SAF_OPERATIONS.remove(token); }
    }

    public static int pendingSafOperationCountForTesting() { synchronized (PENDING_SAF_OPERATIONS) { return PENDING_SAF_OPERATIONS.size(); } }
    public static void clearPendingSafOperationsForTesting() { synchronized (PENDING_SAF_OPERATIONS) { PENDING_SAF_OPERATIONS.clear(); } }

    private static final class RebindableHost implements GboardPatchesSettingsContract.Host {
        private final Context applicationContext;
        RebindableHost(Context appContext) { this.applicationContext = appContext; }
        private GboardPatchesSettingsActivity live() { return currentLiveActivity(); }
        @Override public Context getContext() { var a = live(); return a != null ? a : applicationContext; }
        @Override public GboardPatchesSettingsContract.OfflineSpeechLanguages getOfflineSpeechLanguages() { var a = live(); return a != null ? a.getOfflineSpeechLanguages() : GboardPatchesSettingsContract.OfflineSpeechLanguages.loading(); }
        @Override public void submit(GboardPatchesSettingsContract.Intent i) { var a = live(); if (a != null) a.submit(i); }
        @Override public void refresh() { var a = live(); if (a != null) a.refresh(); }
        @Override public void openFeature(GboardPatchesSettingsContract.Feature f) { var a = live(); if (a != null) a.openFeature(f); }
        @Override public void openExternalUrl(String u) { var a = live(); if (a != null) a.openExternalUrl(u); }
        @Override public void openSpeechRecognitionAndSynthesisStoreListing() { var a = live(); if (a != null) a.openSpeechRecognitionAndSynthesisStoreListing(); }
        @Override public void openLiveTranscribeLanguageManager() { var a = live(); if (a != null) a.openLiveTranscribeLanguageManager(); }
        @Override public void openTargetSettingsHeader(int id) { var a = live(); if (a != null) a.openTargetSettingsHeader(id); }
        @Override public void showChoiceDialog(String t, String[] l, String[] v, String c, String cv, Runnable ca, GboardPatchesSettingsContract.StringValueConsumer vc) { var a = live(); if (a != null) a.showChoiceDialog(t, l, v, c, cv, ca, vc); }
        @Override public void showMultiChoiceDialog(String t, String[] l, String[] v, boolean[] s, String p, GboardPatchesSettingsContract.StringListConsumer vc) { var a = live(); if (a != null) a.showMultiChoiceDialog(t, l, v, s, p, vc); }
        @Override public void showPositiveIntegerDialog(String t, String h, int iv, GboardPatchesSettingsContract.PositiveIntegerConsumer c) { var a = live(); if (a != null) a.showPositiveIntegerDialog(t, h, iv, c); }
        @Override public void showTextInputDialog(String t, String h, String iv, GboardPatchesSettingsContract.TextValueConsumer c) { var a = live(); if (a != null) a.showTextInputDialog(t, h, iv, c); }
        @Override public void showPreviewDialog(GboardPatchesSettingsContract.PreviewSpec s) { var a = live(); if (a != null) a.showPreviewDialog(s); }
        @Override public void showManagedDialog(GboardPatchesSettingsContract.ManagedDialogAction act) { var a = live(); if (a != null) a.showManagedDialog(act); }
        @Override public void createTextDocument(String f, String m, String t, Runnable c) { var a = live(); if (a != null) a.createTextDocument(f, m, t, c); }
        @Override public void openTextDocument(String[] m, GboardPatchesSettingsContract.StringValueConsumer c) { var a = live(); if (a != null) a.openTextDocument(m, c); }
        @Override public void createBinaryDocument(String f, String m, byte[] d, Runnable c) { var a = live(); if (a != null) a.createBinaryDocument(f, m, d, c); }
        @Override public void openBinaryDocument(String[] m, GboardPatchesSettingsContract.BinaryDocumentConsumer c) { var a = live(); if (a != null) a.openBinaryDocument(m, c); }
        @Override public void openBinaryDocument(String[] m, int maxBytes, GboardPatchesSettingsContract.BinaryDocumentConsumer c) { var a = live(); if (a != null) a.openBinaryDocument(m, maxBytes, c); }
        @Override public void requestTargetRestart() { var a = live(); if (a != null) a.requestTargetRestart(); }
        @Override public void openDocumentTree(String u, GboardPatchesSettingsContract.StringValueConsumer c) { var a = live(); if (a != null) a.openDocumentTree(u, c); }
        @Override public void requestRuntimePermission(String p, GboardPatchesSettingsContract.BooleanValueConsumer rc) { var a = live(); if (a != null) a.requestRuntimePermission(p, rc); else if (rc != null) rc.accept(false); }
        @Override public void openAllFilesAccessSettings(String m) { var a = live(); if (a != null) a.openAllFilesAccessSettings(m); }
        @Override public void openBatteryOptimizationSettings(String m) { var a = live(); if (a != null) a.openBatteryOptimizationSettings(m); }
        @Override public void showMessage(String msg) {
            var a = live(); if (a != null) a.showMessage(msg);
            else new Handler(Looper.getMainLooper()).post(() -> Toast.makeText(applicationContext, msg == null ? "" : msg, Toast.LENGTH_LONG).show());
        }
    }

    private static final class PendingSafOperation {
        enum Kind { CREATE_TEXT, OPEN_TEXT, CREATE_BINARY, OPEN_BINARY, OPEN_TREE }
        final Kind kind; final String text; final byte[] binaryData; final Runnable completionAction;
        final GboardPatchesSettingsContract.StringValueConsumer textReader, treeConsumer;
        final GboardPatchesSettingsContract.BinaryDocumentConsumer binaryReader; final int binaryMaxBytes;
        private PendingSafOperation(Kind k, String t, byte[] bd, Runnable ca, GboardPatchesSettingsContract.StringValueConsumer tr,
                GboardPatchesSettingsContract.BinaryDocumentConsumer br, int bm, GboardPatchesSettingsContract.StringValueConsumer tc) {
            kind = k; text = t; binaryData = bd; completionAction = ca; textReader = tr; binaryReader = br; binaryMaxBytes = bm; treeConsumer = tc;
        }
        static PendingSafOperation createText(String t, Runnable ca) { return new PendingSafOperation(Kind.CREATE_TEXT, t, null, ca, null, null, 0, null); }
        static PendingSafOperation openText(GboardPatchesSettingsContract.StringValueConsumer r) { return new PendingSafOperation(Kind.OPEN_TEXT, null, null, null, r, null, 0, null); }
        static PendingSafOperation createBinary(byte[] d, Runnable ca) { return new PendingSafOperation(Kind.CREATE_BINARY, null, d, ca, null, null, 0, null); }
        static PendingSafOperation openBinary(GboardPatchesSettingsContract.BinaryDocumentConsumer r, int m) { return new PendingSafOperation(Kind.OPEN_BINARY, null, null, null, null, r, m, null); }
        static PendingSafOperation openTree(GboardPatchesSettingsContract.StringValueConsumer c) { return new PendingSafOperation(Kind.OPEN_TREE, null, null, null, null, null, 0, c); }
    }

    private static final class Palette {
        final boolean nightMode;
        final int windowBackground, surface, surfaceStroke, warning, warningContainer, advancedContainer, textPrimary, textSecondary, textTertiary;
        final int accent, onAccent, accentContainer, onAccentContainer, pressedOverlay, mediaBackground, masterSwitchContainer, onMasterSwitchContainer;
        final int masterSwitchTrackOn, masterSwitchThumbOn, masterSwitchTrackOff, masterSwitchOutlineOff, previewCard, previewMediaStroke, restartPending, onRestartPending;
        private Palette(boolean nightMode) {
            this.nightMode = nightMode;
            windowBackground = pick("#FFF2F5F9", "#FF070C14"); surface = pick("#FFFFFFFF", "#FF101927");
            surfaceStroke = pick("#FFD6E0EC", "#FF1E304A"); textPrimary = pick("#FF0B172A", "#FFF1F5F9");
            textSecondary = pick("#FF475569", "#FF94A3B8"); textTertiary = pick("#FF64748B", "#FF64748B");
            accent = pick("#FF14568C", "#FF38BDF8"); onAccent = pick("#FFFFFFFF", "#FF062038");
            accentContainer = pick("#FFDCEBFA", "#FF143554"); onAccentContainer = pick("#FF0B2B4B", "#FFE0F2FE");
            pressedOverlay = pick("#1A14568C", "#1F38BDF8"); warning = pick("#FFB45309", "#FFFBBF24");
            warningContainer = pick("#FFFEF3C7", "#FF3B2606"); mediaBackground = pick("#FF0B1320", "#FF04070D");
            advancedContainer = pick("#FFF8FAFC", "#FF0D1522"); masterSwitchContainer = pick("#FF0F294A", "#FF132642");
            onMasterSwitchContainer = pick("#FFFFFFFF", "#FFE0F2FE"); masterSwitchTrackOn = pick("#FFF59E0B", "#FFF59E0B");
            masterSwitchThumbOn = pick("#FF0B1F3B", "#FF0B1F3B"); masterSwitchTrackOff = pick("#FF243B5C", "#FF1E3350");
            masterSwitchOutlineOff = pick("#FF94A3B8", "#FF64748B"); previewCard = pick("#FFEAF0F7", "#FF172233");
            previewMediaStroke = pick("#240B1F3B", "#3338BDF8"); restartPending = pick("#FFD97706", "#FFF59E0B"); onRestartPending = pick("#FFFFFFFF", "#FF0B1F3B");
        }
        static Palette forConfiguration(Configuration cfg) { return new Palette(cfg != null && (cfg.uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES); }
        private int pick(String light, String dark) { return Color.parseColor(nightMode ? dark : light); }
    }

    private final class SearchResultsList {
        private LinearLayout root, list; private GboardFoldFrame hintFrame, statusFrame, titleFrame; private TextView hintView, titleView;
        private final Map<String, View> rowCache = new HashMap<>(); private final Map<GboardFoldFrame, String> frameKeys = new HashMap<>();
        void clearCache() { rowCache.clear(); }
        void detach() {
            if (list != null) for (int i = 0; i < list.getChildCount(); i++) ((GboardFoldFrame) list.getChildAt(i)).cancelAnimations();
            for (var f : new GboardFoldFrame[] { hintFrame, statusFrame, titleFrame }) if (f != null) f.cancelAnimations();
            root = null; list = null; hintFrame = null; statusFrame = null; titleFrame = null; hintView = null; titleView = null; frameKeys.clear();
        }
        void apply(GboardPatchesSettingsContract.Screen screen) {
            boolean anim = root != null && root.getParent() == panelContainer && root.isAttachedToWindow();
            if (!anim) attach(screen);
            var s = screen.getSections().isEmpty() ? null : screen.getSections().get(0);
            List<GboardPatchesSettingsContract.Row> rows = s == null ? Collections.emptyList() : s.getItems();
            String hint = s != null && rows.isEmpty() ? s.getDescription() : null, title = rows.isEmpty() ? null : s.getTitle();
            var status = screen.getStatusBlocks().isEmpty() ? null : screen.getStatusBlocks().get(0);
            if (hint != null) hintView.setText(hint); hintFrame.fold(!TextUtils.isEmpty(hint), anim, null);
            if (status != null && !statusFrame.isOpen()) { LinearLayout h = vCol(); h.addView(createStatusBlockView(status)); statusFrame.setContent(h); }
            statusFrame.fold(status != null, anim, null);
            if (title != null) titleView.setText(title); titleFrame.fold(!TextUtils.isEmpty(title), anim, null);
            applyRows(rows, anim);
        }
        private void attach(GboardPatchesSettingsContract.Screen screen) {
            detach(); root = buildSectionColumn(); hintView = buildSectionSummary(""); hintView.setVisibility(View.VISIBLE);
            hintFrame = foldFrame(hintView); statusFrame = foldFrame(null); titleView = buildSectionTitleText("");
            titleView.setLayoutParams(lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0f, 10, 0, 10, 8));
            titleFrame = foldFrame(titleView); list = buildSegmentList();
            root.addView(hintFrame); root.addView(statusFrame); root.addView(titleFrame); root.addView(list);
            applyPanelStyle(screen.getPanelStyle()); panelContainer.removeAllViews(); panelContainer.addView(root);
            screenActionContainer.removeAllViews(); screenActionContainer.setVisibility(View.GONE); updateScreenActionObstruction();
        }
        private GboardFoldFrame foldFrame(View c) {
            var f = new GboardFoldFrame(GboardPatchesSettingsActivity.this);
            if (c != null) { LinearLayout h = vCol(); h.addView(c); f.setContent(h); }
            f.fold(false, false, null); f.setLayoutParams(lpWrapMatch()); return f;
        }
        private void applyRows(List<GboardPatchesSettingsContract.Row> rows, boolean anim) {
            List<String> newKeys = new ArrayList<>(rows.size()), keptOld = new ArrayList<>(), keptNew = new ArrayList<>();
            Map<String, GboardPatchesSettingsContract.Row> rowsByKey = new HashMap<>();
            for (var r : rows) { String k = r instanceof GboardSettingsSearchFeature.ResultRow rr ? rr.getKey() : String.valueOf(r.getTitle()); newKeys.add(k); rowsByKey.put(k, r); }
            Map<String, GboardFoldFrame> existing = new HashMap<>();
            for (int i = 0; i < list.getChildCount(); i++) {
                var f = (GboardFoldFrame) list.getChildAt(i); String k = frameKeys.get(f); existing.put(k, f);
                if (rowsByKey.containsKey(k)) keptOld.add(k);
            }
            for (String k : newKeys) if (existing.containsKey(k)) keptNew.add(k);
            if (!keptOld.equals(keptNew)) anim = false;
            if (!anim) { for (GboardFoldFrame f : existing.values()) f.cancelAnimations(); list.removeAllViews(); frameKeys.clear(); existing.clear(); }
            for (var e : existing.entrySet()) {
                GboardFoldFrame f = e.getValue();
                if (!rowsByKey.containsKey(e.getKey()) && f.isOpen()) f.fold(false, true, () -> { frameKeys.remove(f); if (list != null) list.removeView(f); });
            }
            int insertAt = 0; List<GboardFoldFrame> shown = new ArrayList<>(newKeys.size());
            for (String k : newKeys) {
                GboardFoldFrame f = existing.get(k);
                if (f == null) {
                    f = new GboardFoldFrame(GboardPatchesSettingsActivity.this);
                    f.setContent(rowCache.computeIfAbsent(k, ignored -> createRowView(rowsByKey.get(k))));
                    f.fold(false, false, null); frameKeys.put(f, k); list.addView(f, insertAt, lpWrapMatch());
                }
                if (!f.isOpen()) f.fold(true, anim, null);
                insertAt = list.indexOfChild(f) + 1; shown.add(f);
            }
            for (int i = 0; i < shown.size(); i++) {
                GboardFoldFrame f = shown.get(i); f.setGap(i == 0 ? 0 : dp(SEGMENT_GAP_DP), anim);
                View rv = f.getContent(); float[] radii = segmentRadii(i, shown.size());
                if (rv.getBackground() instanceof RippleDrawable rp && rp.getNumberOfLayers() > 0 && rp.getDrawable(0) instanceof SegmentShapeDrawable sh) {
                    sh.morphRadii(radii, anim ? GboardFoldFrame.DURATION_MS : 0L, GboardFoldFrame.EASING);
                } else rv.setBackground(buildSegmentBackground(i, shown.size(), false));
            }
        }
    }

    private static final class SegmentShapeDrawable extends GradientDrawable {
        private final float[] baseRadii, currentRadii = new float[8]; private final float pressedRadius;
        private final int baseColor, pressedColor; private final long durationMs;
        private ValueAnimator animator, radiiAnimator; private float progress; private boolean pressed;
        SegmentShapeDrawable(int baseColor, int pressedColor, float[] baseRadii, float pressedRadius, long durationMs) {
            this.baseColor = baseColor; this.pressedColor = pressedColor; this.baseRadii = baseRadii.clone(); this.pressedRadius = pressedRadius; this.durationMs = durationMs;
            setShape(RECTANGLE); applyProgress(0f);
        }
        @Override public boolean isStateful() { return true; }
        @Override protected boolean onStateChange(int[] state) {
            super.onStateChange(state); boolean next = false, en = false;
            if (state != null) for (int v : state) { if (v == android.R.attr.state_pressed) next = true; else if (v == android.R.attr.state_enabled) en = true; }
            next &= en; if (next == pressed) return false; pressed = next;
            if (animator != null) animator.cancel();
            animator = ValueAnimator.ofFloat(progress, pressed ? 1f : 0f); animator.setDuration(durationMs); animator.setInterpolator(new DecelerateInterpolator());
            animator.addUpdateListener(a -> applyProgress((float) a.getAnimatedValue())); animator.start(); return true;
        }
        void morphRadii(float[] target, long dur, TimeInterpolator easing) {
            if (radiiAnimator != null) { radiiAnimator.cancel(); radiiAnimator = null; }
            if (dur <= 0L) { System.arraycopy(target, 0, baseRadii, 0, baseRadii.length); applyProgress(progress); return; }
            float[] from = baseRadii.clone(); radiiAnimator = ValueAnimator.ofFloat(0f, 1f);
            radiiAnimator.setDuration(dur); radiiAnimator.setInterpolator(easing);
            radiiAnimator.addUpdateListener(a -> { float f = a.getAnimatedFraction(); for (int i = 0; i < baseRadii.length; i++) baseRadii[i] = from[i] + (target[i] - from[i]) * f; applyProgress(progress); });
            radiiAnimator.start();
        }
        private void applyProgress(float v) {
            progress = v;
            for (int i = 0; i < currentRadii.length; i++) currentRadii[i] = baseRadii[i] + ((pressedRadius - baseRadii[i]) * v);
            setCornerRadii(currentRadii.clone()); setColor(GboardPatchesSwitchDrawables.blend(baseColor, pressedColor, v));
        }
    }

    private static final class AspectFitImageView extends ImageView {
        private final int maxHeightPx;
        AspectFitImageView(Context context, int maxHeightPx) { super(context); this.maxHeightPx = maxHeightPx; }
        @Override protected void onMeasure(int wSpec, int hSpec) {
            Drawable d = getDrawable(); int availW = MeasureSpec.getSize(wSpec);
            if (d == null || d.getIntrinsicWidth() <= 0 || d.getIntrinsicHeight() <= 0 || MeasureSpec.getMode(wSpec) == MeasureSpec.UNSPECIFIED || availW <= 0) {
                super.onMeasure(wSpec, hSpec); return;
            }
            float ratio = (float) d.getIntrinsicHeight() / d.getIntrinsicWidth(); int w = availW, h = Math.round(w * ratio);
            if (maxHeightPx > 0 && h > maxHeightPx) { h = maxHeightPx; w = Math.max(1, Math.round(h / ratio)); }
            setMeasuredDimension(w, h);
        }
    }
}
