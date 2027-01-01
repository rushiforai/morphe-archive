package app.mcpengu.extension.sbraccount;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * In-browser One UI Language Packs screen and downloader/installer for official Samsung NMT
 * translation language packs ({@code com.samsung.android.nmt.apps.t2t.languagepack.*}) via
 * Samsung's Galaxy Store stub download API ({@code vas.samsungapps.com/stub/stubDownload.as}).
 */
public final class SamsungLangPackDownloader {
    private static final String TAG = "app.mcpengu.sbr.LpDl";

    private static final String STUB_URL = "https://vas.samsungapps.com/stub/stubDownload.as";
    private static final String STUB_SALT = "kjk3syk6wkj5";
    private static final String FLAGSHIP_DEVICE_ID = "SM-S938B";
    private static final String FLAGSHIP_SDK_VER = "35";
    private static final String FLAGSHIP_ONE_UI_VER = "70000";

    private static final String PKG_PREFIX_ANDROID = "com.samsung.android.nmt.apps.t2t.languagepack.";
    private static final String PKG_PREFIX_SR = "com.samsung.sr.nmt.apps.t2t.languagepack.";
    private static final String ACTION_NATIVE_LANG_PACK_SETTINGS =
            "com.samsung.android.settings.action.LANGUAGE_PACK_SETTINGS";
    private static final String ACTION_NATIVE_LANG_PACK_DOWNLOAD =
            "com.samsung.android.settings.action.REQUEST_LANGUAGE_PACK_DOWNLOAD";
    private static final String PREFS_NAME = "ss_langpack_prefs";
    private static final String PREF_INSTALLED_EN_VARIANTS = "installed_en_variants";

    private static final long STALE_APK_AGE_MS = 2L * 60L * 60L * 1000L;
    private static final java.util.concurrent.ExecutorService sPool =
            new java.util.concurrent.ThreadPoolExecutor(
                    2, 4, 30L, java.util.concurrent.TimeUnit.SECONDS,
                    new java.util.concurrent.LinkedBlockingQueue<>(32),
                    r -> {
                        Thread t = new Thread(r, "sbx-langpack-dl");
                        t.setDaemon(true);
                        return t;
                    });
    private static final java.util.concurrent.ConcurrentHashMap<String, java.util.regex.Pattern> XML_TAG_PATTERNS =
            new java.util.concurrent.ConcurrentHashMap<>();
    private static volatile Handler sMain;

    private static volatile boolean sReceiverRegistered;
    private static volatile String sSessionStduk;
    private static volatile WeakReference<Object> sPendingCallback = new WeakReference<>(null);
    private static volatile WeakReference<Runnable> sActiveScreenRefresh = new WeakReference<>(null);

    /**
     * Canonical One UI language pack catalog entries matching Samsung's Language Packs screen.
     */
    private static final String[][] ONE_UI_LANGUAGE_CATALOG = {
            {"ar", "Arabic"},
            {"bg", "Bulgarian"},
            {"bn", "Bangla"},
            {"zh", "Chinese (China mainland)"},
            {"zhhk", "Chinese (Hong Kong)"},
            {"zhtw", "Chinese (Taiwan)"},
            {"hr", "Croatian"},
            {"cs", "Czech"},
            {"da", "Danish"},
            {"nl", "Dutch"},
            {"enau", "English (Australia)"},
            {"enin", "English (India)"},
            {"engb", "English (United Kingdom)"},
            {"en", "English (United States)"},
            {"fil", "Filipino"},
            {"fi", "Finnish"},
            {"fr", "French"},
            {"frca", "French (Canada)"},
            {"de", "German"},
            {"gu", "Gujarati"},
            {"he", "Hebrew"},
            {"hi", "Hindi"},
            {"hu", "Hungarian"},
            {"id", "Indonesian"},
            {"it", "Italian"},
            {"ja", "Japanese"},
            {"ko", "Korean"},
            {"mr", "Marathi"},
            {"no", "Norwegian"},
            {"pl", "Polish"},
            {"pt", "Portuguese"},
            {"ptbr", "Portuguese (Brazil)"},
            {"ro", "Romanian"},
            {"ru", "Russian"},
            {"sr", "Serbian"},
            {"es", "Spanish (Spain)"},
            {"esmx", "Spanish (Mexico)"},
            {"esus", "Spanish (United States)"},
            {"sv", "Swedish"},
            {"ta", "Tamil"},
            {"te", "Telugu"},
            {"th", "Thai"},
            {"tr", "Turkish"},
            {"vi", "Vietnamese"}
    };

    private static Handler mainHandler() {
        Handler h = sMain;
        if (h == null) {
            h = new Handler(Looper.getMainLooper());
            sMain = h;
        }
        return h;
    }

    private SamsungLangPackDownloader() {
    }

    static final class StubDownloadInfo {
        final String appId;
        final String resultCode;
        final String downloadUri;
        final long contentSize;
        final String versionName;
        final String productName;

        StubDownloadInfo(
                String appId,
                String resultCode,
                String downloadUri,
                long contentSize,
                String versionName,
                String productName) {
            this.appId = appId != null ? appId : "";
            this.resultCode = resultCode != null ? resultCode : "";
            this.downloadUri = downloadUri != null ? downloadUri : "";
            this.contentSize = contentSize;
            this.versionName = versionName != null ? versionName : "";
            this.productName = productName != null ? productName : "";
        }

        boolean isAvailable() {
            return "1".equals(resultCode) && !downloadUri.isEmpty();
        }
    }

    /**
     * Returns {@code true} when the in-app One UI Language Packs screen/downloader should intercept
     * Samsung's native Language Pack Settings intents.
     *
     * <p>Native Galaxy AI flagships, Awesome Intelligence devices, and ANS10001639-listed devices
     * on One UI 7+ (API 35+) open Samsung's native System Settings Language Packs directly even on
     * non-root re-signed builds (neither {@code LANGUAGE_PACK_SETTINGS} nor
     * {@code REQUEST_LANGUAGE_PACK_DOWNLOAD} requires a {@code signature|privileged} permission),
     * falling back to the in-app UI only if the native Settings activity cannot be resolved.
     * Older partial-AI devices on One UI 6.1 (such as S21 / Z Fold3 / Z Flip3 on API 34, where
     * Samsung's stub server rejects NMT packs) stay on the in-app downloader.
     */
    static boolean shouldUseInAppLangPackUi(Context ctx, String nativeAction) {
        if (!SamsungAiBinderBridge.isNativeLangPackSettingsCapable()) {
            return true;
        }
        if (ctx == null || TextUtils.isEmpty(nativeAction)) {
            return false;
        }
        try {
            Intent intent = new Intent(nativeAction);
            return intent.resolveActivity(ctx.getPackageManager()) == null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    // -------------------------------------------------------------------------
    // Public Hook Entry Points
    // -------------------------------------------------------------------------

    /**
     * Hook for {@code LangPackManager.openLangpackSetting(...)}.
     * Used by both "Translate -> Language packs for translation" and
     * "Read highlights aloud -> Language packs for read highlights aloud".
     */
    public static boolean handleOpenLangpackSetting(
            Context ctx, String title, String desc, String type, String intentAction) {
        if (!shouldUseInAppLangPackUi(ctx, ACTION_NATIVE_LANG_PACK_SETTINGS)) {
            return false;
        }
        Activity activity = findActivity(ctx);
        if (activity == null) {
            return false;
        }
        Context appCtx = activity.getApplicationContext();
        ensurePackageReceiverRegistered(appCtx);
        showOneUiLanguagePacksDialog(activity, title, desc);
        return true;
    }

    /**
     * Hook for {@code LangPackManager.showDownloadLangpackDialog(...)}.
     */
    public static boolean handleShowDownloadLangpackDialog(
            Context ctx,
            boolean isOndevice,
            String function,
            String source,
            String target,
            String eventId,
            String mode,
            Object callback) {
        if (!shouldUseInAppLangPackUi(ctx, ACTION_NATIVE_LANG_PACK_DOWNLOAD)) {
            return false;
        }
        Activity activity = findActivity(ctx);
        if (activity == null) {
            return false;
        }
        Context appCtx = activity.getApplicationContext();
        ensurePackageReceiverRegistered(appCtx);

        String src = normalizeOrEmpty(source);
        String dst = normalizeOrEmpty(target);
        if (src.isEmpty() && dst.isEmpty()) {
            showOneUiLanguagePacksDialog(activity, null, null);
            return true;
        }
        if (src.isEmpty() || dst.isEmpty()) {
            String single = !src.isEmpty() ? src : dst;
            if (isEnglishVariant(single)) {
                String def = SamsungAiBinderBridge.normalizePackCode(Locale.getDefault().getLanguage());
                if (def.isEmpty() || isEnglishVariant(def)) {
                    showOneUiLanguagePacksDialog(activity, null, null);
                    return true;
                }
                src = def;
                dst = "en";
            } else {
                src = single;
                dst = "en";
            }
        }
        if (src.equals(dst)) {
            showOneUiLanguagePacksDialog(activity, null, null);
            return true;
        }

        final String finalSrc = src;
        final String finalDst = dst;
        final AlertDialog checking = new AlertDialog.Builder(activity)
                .setTitle("Language packs")
                .setMessage("Checking Samsung servers for "
                        + formatLangName(finalSrc) + "...")
                .setCancelable(true)
                .create();
        checking.show();

        sPool.execute(new Runnable() {
            @Override
            public void run() {
                final SamsungAiBinderBridge.InstalledLangPacks packs =
                        SamsungAiBinderBridge.detectInstalledLangPacks(appCtx, true);
                final boolean alreadyInstalled =
                        SamsungAiBinderBridge.resolveOfflineLangPackRoute(
                                packs.directPairToPkg, finalSrc, finalDst) != null;
                final List<StubDownloadInfo> needed = alreadyInstalled
                        ? Collections.<StubDownloadInfo>emptyList()
                        : resolvePacksForDirection(appCtx, finalSrc, finalDst);

                mainHandler().post(new Runnable() {
                    @Override
                    public void run() {
                        dismissQuietly(checking);
                        if (activity.isFinishing() || activity.isDestroyed()) {
                            return;
                        }
                        if (alreadyInstalled) {
                            SamsungAiBinderBridge.invalidateInstalledLangsCache();
                            invokePopupCallback(callback, true);
                            Toast.makeText(appCtx, "Language pack is already installed", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        if (needed.isEmpty()) {
                            showUnavailablePairDialog(activity, finalSrc, finalDst, callback);
                            return;
                        }
                        startDownloadAndInstall(activity, needed, callback);
                    }
                });
            }
        });
        return true;
    }

    /**
     * Hook for {@code DownloadLanguageDialog.onClick(DialogInterface, int)}.
     */
    public static boolean handleDownloadLanguageDialogClick(
            Object dialogFragment, DialogInterface dialog, int whichButton) {
        if (whichButton != DialogInterface.BUTTON_POSITIVE || dialogFragment == null) {
            return false;
        }
        try {
            Field fAct = dialogFragment.getClass().getDeclaredField("mActivity");
            fAct.setAccessible(true);
            Object actObj = fAct.get(dialogFragment);
            if (!(actObj instanceof Activity)) {
                return false;
            }
            Activity activity = (Activity) actObj;
            if (!shouldUseInAppLangPackUi(activity, ACTION_NATIVE_LANG_PACK_SETTINGS)) {
                return false;
            }
            String lang = null;
            try {
                Field fLang = dialogFragment.getClass().getDeclaredField("mLanguage");
                fLang.setAccessible(true);
                Object langObj = fLang.get(dialogFragment);
                if (langObj instanceof String) {
                    lang = (String) langObj;
                }
            } catch (Throwable ignored) {
            }
            if (dialog != null) {
                dialog.dismiss();
            }
            if (TextUtils.isEmpty(lang)) {
                return handleOpenLangpackSetting(activity, null, null, null, null);
            }
            return handleShowDownloadLangpackDialog(activity, true, null, lang, null, null, null, null);
        } catch (Throwable t) {
            Log.w(TAG, "handleDownloadLanguageDialogClick failed", t);
            return false;
        }
    }

    // -------------------------------------------------------------------------
    // One UI Full-Screen "Language packs" Dialog
    // -------------------------------------------------------------------------

    private static final class LanguageRowItem {
        final String code;
        final String displayName;
        final boolean installed;
        final String installedPkg;

        LanguageRowItem(String code, String displayName, boolean installed, String installedPkg) {
            this.code = code;
            this.displayName = displayName;
            this.installed = installed;
            this.installedPkg = installedPkg;
        }
    }

    private static void showOneUiLanguagePacksDialog(
            final Activity activity, final String customTitle, final String customDesc) {
        final Context appCtx = activity.getApplicationContext();
        final boolean isNight = (activity.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;

        final int bgPage = isNight ? 0xFF000000 : 0xFFF2F2F7;
        final int bgCard = isNight ? 0xFF1C1C1E : 0xFFFFFFFF;
        final int colorTextPrimary = isNight ? 0xFFF5F5F7 : 0xFF1C1C1E;
        final int colorTextDesc = isNight ? 0xFFE5E5EA : 0xFF3A3A3C;
        final int colorSectionHeader = isNight ? 0xFF98989F : 0xFF6C6C70;
        final int colorDivider = isNight ? 0xFF2C2C2E : 0xFFE5E5EA;
        final int colorCircleBtn = isNight ? 0xFF323236 : 0xFFE8E8ED;
        final int colorIconStroke = isNight ? 0xFFFCFCFF : 0xFF1C1C1E;
        final int colorDeleteBadge = 0xFFFF453A;

        final String resolvedTitle = !TextUtils.isEmpty(customTitle)
                ? customTitle
                : getSBrowserString(activity, "language_fragment_title", "Language packs");
        final String resolvedDesc = !TextUtils.isEmpty(customDesc)
                ? customDesc
                : getSBrowserString(activity, "language_pack_download_description",
                        "Download language packs for translation.");
        final String headerInstalled = getSBrowserString(
                activity, "language_fragment_header_installed", "Installed");
        final String headerAvailable = getSBrowserString(
                activity, "language_fragment_secondary", "Available to download");

        int themeRes = isNight
                ? android.R.style.Theme_DeviceDefault_NoActionBar
                : android.R.style.Theme_DeviceDefault_Light_NoActionBar;
        final Dialog dialog = new Dialog(activity, themeRes);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        final AtomicBoolean deleteMode = new AtomicBoolean(false);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(bgPage);
        root.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // Top App Bar: [ < ] [ Language packs ] ... [ Delete ]
        LinearLayout topBar = new LinearLayout(activity);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setPadding(dp(activity, 12), dp(activity, 14), dp(activity, 20), dp(activity, 10));

        BackChevronView backBtn = new BackChevronView(activity, colorTextPrimary);
        LinearLayout.LayoutParams backLp = new LinearLayout.LayoutParams(dp(activity, 40), dp(activity, 40));
        backLp.rightMargin = dp(activity, 4);
        backBtn.setLayoutParams(backLp);
        setSelectableItemBackground(activity, backBtn);

        final TextView titleView = new TextView(activity);
        titleView.setText(resolvedTitle);
        titleView.setTextColor(colorTextPrimary);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21f);
        titleView.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        titleView.setLayoutParams(titleLp);

        final TextView deleteBtn = new TextView(activity);
        deleteBtn.setText("Delete");
        deleteBtn.setTextColor(colorTextPrimary);
        deleteBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16.5f);
        deleteBtn.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        deleteBtn.setPadding(dp(activity, 12), dp(activity, 8), dp(activity, 8), dp(activity, 8));
        setSelectableItemBackground(activity, deleteBtn);

        topBar.addView(backBtn);
        topBar.addView(titleView);
        topBar.addView(deleteBtn);
        root.addView(topBar);

        // Scrollable content area
        ScrollView scrollView = new ScrollView(activity);
        scrollView.setFillViewport(true);
        scrollView.setVerticalScrollBarEnabled(false);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        scrollView.setLayoutParams(scrollLp);

        final LinearLayout contentCol = new LinearLayout(activity);
        contentCol.setOrientation(LinearLayout.VERTICAL);
        contentCol.setPadding(0, 0, 0, dp(activity, 36));
        scrollView.addView(contentCol);
        root.addView(scrollView);

        final Runnable[] renderRef = new Runnable[1];
        renderRef[0] = new Runnable() {
            @Override
            public void run() {
                if (activity.isFinishing() || activity.isDestroyed() || !dialog.isShowing()) {
                    return;
                }
                contentCol.removeAllViews();

                SamsungAiBinderBridge.InstalledLangPacks packs =
                        SamsungAiBinderBridge.detectInstalledLangPacks(appCtx, true);
                List<LanguageRowItem> allItems = buildOneUiLanguageRows(appCtx, packs);
                List<LanguageRowItem> installedList = new ArrayList<>();
                List<LanguageRowItem> availableList = new ArrayList<>();
                boolean hasRemovable = false;
                for (LanguageRowItem item : allItems) {
                    if (item.installed) {
                        installedList.add(item);
                        if (item.installedPkg != null) {
                            hasRemovable = true;
                        }
                    } else {
                        availableList.add(item);
                    }
                }

                if (!hasRemovable) {
                    deleteMode.set(false);
                }
                final boolean inDelete = deleteMode.get();
                titleView.setText(inDelete ? "Delete language packs" : resolvedTitle);
                deleteBtn.setVisibility(hasRemovable ? View.VISIBLE : View.GONE);
                deleteBtn.setText(inDelete ? "Done" : "Delete");

                // Description paragraph
                TextView descView = new TextView(activity);
                descView.setText(inDelete
                        ? "Tap an installed language pack below to uninstall it."
                        : resolvedDesc);
                descView.setTextColor(colorTextDesc);
                descView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
                descView.setLineSpacing(dp(activity, 2), 1.05f);
                descView.setPadding(dp(activity, 24), dp(activity, 6), dp(activity, 24), dp(activity, 18));
                contentCol.addView(descView);

                // Section 1: Installed
                if (!installedList.isEmpty()) {
                    contentCol.addView(createSectionHeader(activity, headerInstalled, colorSectionHeader, 4));
                    LinearLayout installedCard = createRoundedCard(activity, bgCard);
                    for (int i = 0; i < installedList.size(); i++) {
                        final LanguageRowItem item = installedList.get(i);
                        View row = createLanguageRow(
                                activity,
                                item,
                                true,
                                inDelete,
                                colorTextPrimary,
                                colorSectionHeader,
                                colorCircleBtn,
                                colorIconStroke,
                                colorDeleteBadge,
                                new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        handleInstalledLanguageRowClick(
                                                activity, appCtx, item, packs, inDelete, renderRef[0]);
                                    }
                                });
                        installedCard.addView(row);
                        if (i < installedList.size() - 1) {
                            installedCard.addView(createDivider(activity, colorDivider));
                        }
                    }
                    contentCol.addView(installedCard);
                }

                // Section 2: Available to download
                if (!inDelete && !availableList.isEmpty()) {
                    contentCol.addView(createSectionHeader(activity, headerAvailable, colorSectionHeader, 22));
                    LinearLayout availCard = createRoundedCard(activity, bgCard);
                    for (int i = 0; i < availableList.size(); i++) {
                        final LanguageRowItem item = availableList.get(i);
                        View row = createLanguageRow(
                                activity,
                                item,
                                false,
                                false,
                                colorTextPrimary,
                                colorSectionHeader,
                                colorCircleBtn,
                                colorIconStroke,
                                colorDeleteBadge,
                                new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        handleAvailableLanguageRowClick(activity, item, renderRef[0]);
                                    }
                                });
                        availCard.addView(row);
                        if (i < availableList.size() - 1) {
                            availCard.addView(createDivider(activity, colorDivider));
                        }
                    }
                    contentCol.addView(availCard);
                }
            }
        };

        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (deleteMode.get()) {
                    deleteMode.set(false);
                    renderRef[0].run();
                } else {
                    dialog.dismiss();
                }
            }
        });

        deleteBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                deleteMode.set(!deleteMode.get());
                renderRef[0].run();
            }
        });

        dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface d) {
                sActiveScreenRefresh = new WeakReference<>(null);
                refreshSBrowserTranslationState(activity);
            }
        });

        dialog.setContentView(root);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            window.setBackgroundDrawable(new GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM, new int[]{bgPage, bgPage}));
            if (Build.VERSION.SDK_INT >= 21) {
                window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
                window.setStatusBarColor(bgPage);
                window.setNavigationBarColor(bgPage);
            }
        }
        sActiveScreenRefresh = new WeakReference<>(renderRef[0]);
        dialog.show();
        renderRef[0].run();
    }

    private static List<LanguageRowItem> buildOneUiLanguageRows(
            Context appCtx, SamsungAiBinderBridge.InstalledLangPacks packs) {
        Map<String, String> langToPkg = new HashMap<>();
        boolean anyEnPackInstalled = false;
        for (String pkg : packs.packageNames) {
            String[] pair = SamsungAiBinderBridge.parseLangPackPackageSuffix(pkg);
            if (pair != null) {
                for (String code : pair) {
                    if ("en".equals(code)) {
                        anyEnPackInstalled = true;
                    } else if (!langToPkg.containsKey(code)) {
                        langToPkg.put(code, pkg);
                    }
                }
            }
            List<String[]> dirs = SamsungLangPackNmtEngine.discoverSupportedDirections(appCtx, pkg);
            for (String[] dir : dirs) {
                for (String raw : dir) {
                    String code = SamsungAiBinderBridge.normalizePackCode(raw);
                    if ("en".equals(code)) {
                        anyEnPackInstalled = true;
                    } else if (!code.isEmpty() && !langToPkg.containsKey(code)) {
                        langToPkg.put(code, pkg);
                    }
                }
            }
        }

        Set<String> installedEnVariants = getInstalledEnglishVariants(appCtx);
        String firstEnPkg = null;
        for (String pkg : packs.packageNames) {
            if (pkg.contains(".en") || pkg.endsWith("en")) {
                firstEnPkg = pkg;
                break;
            }
        }
        if (firstEnPkg == null && !packs.packageNames.isEmpty()) {
            firstEnPkg = packs.packageNames.get(0);
        }

        Map<String, String> catalog = new LinkedHashMap<>();
        for (String[] entry : ONE_UI_LANGUAGE_CATALOG) {
            catalog.put(entry[0], entry[1]);
        }
        for (String lang : packs.languages) {
            if (!catalog.containsKey(lang)) {
                catalog.put(lang, formatLangName(lang));
            }
        }

        List<LanguageRowItem> out = new ArrayList<>(catalog.size());
        for (Map.Entry<String, String> e : catalog.entrySet()) {
            String code = e.getKey();
            String name = e.getValue();
            boolean isInstalled;
            String pkgForRow = null;
            if ("en".equals(code)) {
                isInstalled = anyEnPackInstalled || installedEnVariants.contains("en");
                pkgForRow = firstEnPkg;
            } else if (isEnglishVariant(code)) {
                isInstalled = anyEnPackInstalled && installedEnVariants.contains(code);
                pkgForRow = isInstalled ? firstEnPkg : null;
            } else {
                pkgForRow = langToPkg.get(code);
                isInstalled = pkgForRow != null || packs.languages.contains(code);
            }
            out.add(new LanguageRowItem(code, name, isInstalled, pkgForRow));
        }

        Collections.sort(out, new Comparator<LanguageRowItem>() {
            @Override
            public int compare(LanguageRowItem a, LanguageRowItem b) {
                return a.displayName.compareToIgnoreCase(b.displayName);
            }
        });
        return out;
    }

    private static void handleInstalledLanguageRowClick(
            final Activity activity,
            final Context appCtx,
            final LanguageRowItem item,
            final SamsungAiBinderBridge.InstalledLangPacks packs,
            boolean inDeleteMode,
            final Runnable refreshUi) {
        if (isEnglishVariant(item.code) && !"en".equals(item.code)) {
            removeInstalledEnglishVariant(appCtx, item.code);
            if (refreshUi != null) refreshUi.run();
            Toast.makeText(appCtx, "Removed " + item.displayName, Toast.LENGTH_SHORT).show();
            return;
        }
        final String pkg = item.installedPkg != null
                ? item.installedPkg
                : (!packs.packageNames.isEmpty() ? packs.packageNames.get(0) : null);
        if (pkg == null) {
            return;
        }
        if (inDeleteMode) {
            launchPackageUninstall(activity, pkg);
            return;
        }
        new AlertDialog.Builder(activity)
                .setTitle(item.displayName)
                .setMessage("Package: " + pkg + "\nInstalled for offline translation.")
                .setPositiveButton("Delete", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        launchPackageUninstall(activity, pkg);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private static void launchPackageUninstall(Activity activity, String pkg) {
        try {
            Intent del = new Intent(Intent.ACTION_DELETE, Uri.parse("package:" + pkg));
            activity.startActivity(del);
            SamsungAiBinderBridge.invalidateInstalledLangsCache();
        } catch (Throwable t) {
            Toast.makeText(activity, "Unable to uninstall " + pkg, Toast.LENGTH_SHORT).show();
        }
    }

    private static void handleAvailableLanguageRowClick(
            final Activity activity, final LanguageRowItem item, final Runnable refreshUi) {
        final Context appCtx = activity.getApplicationContext();
        String targetCode = item.code;
        if (isEnglishVariant(targetCode)) {
            SamsungAiBinderBridge.InstalledLangPacks packs =
                    SamsungAiBinderBridge.detectInstalledLangPacks(appCtx, true);
            boolean hasAnyEn = false;
            for (String lang : packs.languages) {
                if ("en".equals(lang)) {
                    hasAnyEn = true;
                    break;
                }
            }
            if (hasAnyEn) {
                addInstalledEnglishVariant(appCtx, targetCode);
                SamsungAiBinderBridge.invalidateInstalledLangsCache();
                if (refreshUi != null) refreshUi.run();
                Toast.makeText(appCtx, item.displayName + " enabled", Toast.LENGTH_SHORT).show();
                return;
            }
            addInstalledEnglishVariant(appCtx, targetCode);
            String sysLang = SamsungAiBinderBridge.normalizePackCode(Locale.getDefault().getLanguage());
            targetCode = (!sysLang.isEmpty() && !isEnglishVariant(sysLang)) ? sysLang : "ko";
        }
        probeAndDownloadSingleLanguage(activity, targetCode, item.displayName);
    }

    private static void probeAndDownloadSingleLanguage(
            final Activity activity, final String langCode, final String displayLabel) {
        final Context appCtx = activity.getApplicationContext();
        final AlertDialog checking = new AlertDialog.Builder(activity)
                .setTitle(displayLabel)
                .setMessage("Preparing download for " + displayLabel + "...")
                .setCancelable(true)
                .create();
        checking.show();

        sPool.execute(new Runnable() {
            @Override
            public void run() {
                final StubDownloadInfo info = resolvePackForPair(appCtx, langCode, "en");
                mainHandler().post(new Runnable() {
                    @Override
                    public void run() {
                        dismissQuietly(checking);
                        if (activity.isFinishing() || activity.isDestroyed()) return;
                        if (info == null || !info.isAvailable()) {
                            showUnavailablePairDialog(activity, langCode, "en", null);
                            return;
                        }
                        startDownloadAndInstall(
                                activity, Collections.singletonList(info), null);
                    }
                });
            }
        });
    }

    private static TextView createSectionHeader(
            Activity activity, String text, int color, int topMarginDp) {
        TextView tv = new TextView(activity);
        tv.setText(text);
        tv.setTextColor(color);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        tv.setPadding(dp(activity, 28), dp(activity, topMarginDp), dp(activity, 28), dp(activity, 8));
        return tv;
    }

    private static LinearLayout createRoundedCard(Activity activity, int bgCard) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setCornerRadius(dp(activity, 26));
        bg.setColor(bgCard);
        card.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = dp(activity, 12);
        lp.rightMargin = dp(activity, 12);
        card.setLayoutParams(lp);
        return card;
    }

    private static View createDivider(Activity activity, int colorDivider) {
        FrameLayout wrap = new FrameLayout(activity);
        wrap.setPadding(dp(activity, 20), 0, dp(activity, 20), 0);
        View line = new View(activity);
        line.setBackgroundColor(colorDivider);
        line.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(activity, 1) / 2)));
        wrap.addView(line);
        return wrap;
    }

    private static View createLanguageRow(
            Activity activity,
            LanguageRowItem item,
            boolean installed,
            boolean inDeleteMode,
            int colorTextPrimary,
            int colorSubtle,
            int colorCircleBtn,
            int colorIconStroke,
            int colorDeleteBadge,
            View.OnClickListener clickListener) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(activity, 58));
        row.setPadding(dp(activity, 20), dp(activity, 15), dp(activity, 18), dp(activity, 15));
        setSelectableItemBackground(activity, row);
        row.setOnClickListener(clickListener);

        TextView label = new TextView(activity);
        label.setText(item.displayName);
        label.setTextColor(colorTextPrimary);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f);
        label.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        LinearLayout.LayoutParams labelLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        label.setLayoutParams(labelLp);
        row.addView(label);

        if (!installed) {
            DownloadCircleButtonView dlBtn = new DownloadCircleButtonView(
                    activity, colorCircleBtn, colorIconStroke, false);
            LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                    dp(activity, 32), dp(activity, 32));
            btnLp.leftMargin = dp(activity, 12);
            dlBtn.setLayoutParams(btnLp);
            row.addView(dlBtn);
        } else if (inDeleteMode && item.installedPkg != null) {
            DownloadCircleButtonView delBtn = new DownloadCircleButtonView(
                    activity, colorDeleteBadge, 0xFFFFFFFF, true);
            LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                    dp(activity, 28), dp(activity, 28));
            btnLp.leftMargin = dp(activity, 12);
            delBtn.setLayoutParams(btnLp);
            row.addView(delBtn);
        }
        return row;
    }

    /**
     * Exact One UI circular download icon matching {@code SecSettings.apk}'s
     * {@code langpack_circle_btn_bg.xml} and {@code langpack_download.xml}
     * (28x28 viewport: tray line + downward arrow).
     */
    private static final class DownloadCircleButtonView extends View {
        private final Paint circlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path iconPath = new Path();
        private final boolean isDeleteMinus;

        DownloadCircleButtonView(Context context, int circleColor, int strokeColor, boolean isDeleteMinus) {
            super(context);
            this.isDeleteMinus = isDeleteMinus;
            circlePaint.setStyle(Paint.Style.FILL);
            circlePaint.setColor(circleColor);

            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setColor(strokeColor);
            strokePaint.setStrokeCap(Paint.Cap.ROUND);
            strokePaint.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            if (w <= 0 || h <= 0) return;
            float cx = w / 2f;
            float cy = h / 2f;
            float r = Math.min(w, h) / 2f;
            canvas.drawCircle(cx, cy, r, circlePaint);

            float scale = Math.min(w, h) / 28f;
            strokePaint.setStrokeWidth(Math.max(2f, 1.45f * scale));
            iconPath.reset();
            if (isDeleteMinus) {
                iconPath.moveTo(9.0f * scale, 14.0f * scale);
                iconPath.lineTo(19.0f * scale, 14.0f * scale);
            } else {
                // Horizontal tray line: M9.833,19.333 L18.167,19.333
                iconPath.moveTo(9.833f * scale, 19.333f * scale);
                iconPath.lineTo(18.167f * scale, 19.333f * scale);
                // Downward arrow shaft: M14,8.333 L14,16.878
                iconPath.moveTo(14.0f * scale, 8.333f * scale);
                iconPath.lineTo(14.0f * scale, 16.878f * scale);
                // Downward arrow chevron: M10.561,13.719 L14,17.0 L17.439,13.719
                iconPath.moveTo(10.561f * scale, 13.719f * scale);
                iconPath.lineTo(14.0f * scale, 17.0f * scale);
                iconPath.lineTo(17.439f * scale, 13.719f * scale);
            }
            canvas.drawPath(iconPath, strokePaint);
        }
    }

    /**
     * Crisp One UI back chevron {@code <} view.
     */
    private static final class BackChevronView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        BackChevronView(Context context, int color) {
            super(context);
            paint.setStyle(Paint.Style.STROKE);
            paint.setColor(color);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            if (w <= 0 || h <= 0) return;
            paint.setStrokeWidth(Math.max(3f, w * 0.055f));
            path.reset();
            path.moveTo(w * 0.60f, h * 0.28f);
            path.lineTo(w * 0.36f, h * 0.50f);
            path.lineTo(w * 0.60f * 1.0f, h * 0.72f);
            canvas.drawPath(path, paint);
        }
    }

    private static void showUnavailablePairDialog(
            final Activity activity, String src, String dst, final Object callback) {
        new AlertDialog.Builder(activity)
                .setTitle("Language pack unavailable")
                .setMessage("Could not find a downloadable language pack for "
                        + formatLangName(src)
                        + ". Please check your network connection.")
                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        invokePopupCallback(callback, false);
                    }
                })
                .show();
    }

    // -------------------------------------------------------------------------
    // Download & Package Installer
    // -------------------------------------------------------------------------

    private static void startDownloadAndInstall(
            final Activity activity, final List<StubDownloadInfo> queue, final Object callback) {
        if (queue == null || queue.isEmpty()) return;
        final StubDownloadInfo info = queue.get(0);
        sPendingCallback = new WeakReference<>(callback);

        final Context appCtx = activity.getApplicationContext();
        if (!SamsungAiBinderBridge.hasValidPackPackageName(info.appId)) {
            Log.w(TAG, "Refusing invalid language pack id");
            invokePopupCallback(callback, false);
            return;
        }
        if (info.downloadUri == null || !info.downloadUri.toLowerCase(Locale.US).startsWith("https://")) {
            Log.w(TAG, "Refusing non-HTTPS language pack download URI");
            invokePopupCallback(callback, false);
            return;
        }
        final File downloadDir = new File(appCtx.getFilesDir(), "Download");
        if (!downloadDir.exists()) {
            downloadDir.mkdirs();
        }
        sPool.execute(() -> cleanupStaleApks(downloadDir));

        final File targetApk;
        try {
            targetApk = new File(downloadDir, "langpack_" + info.appId + ".apk");
            String dirCanon = downloadDir.getCanonicalPath();
            if (!targetApk.getCanonicalPath().startsWith(dirCanon + File.separator)) {
                throw new SecurityException("Unsafe APK path");
            }
        } catch (Throwable t) {
            invokePopupCallback(callback, false);
            return;
        }
        if (targetApk.exists() && info.contentSize > 0 && targetApk.length() == info.contentSize
                && verifyDownloadedPackApk(appCtx, targetApk, info.appId)) {
            launchApkInstaller(activity, targetApk, info);
            return;
        }

        final AtomicBoolean cancelled = new AtomicBoolean(false);
        final String displayTitle = !info.productName.isEmpty() ? info.productName : info.appId;
        final AlertDialog progressDialog = new AlertDialog.Builder(activity)
                .setTitle("Downloading language pack")
                .setMessage("Starting download of " + displayTitle + "...")
                .setCancelable(false)
                .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        cancelled.set(true);
                        invokePopupCallback(callback, false);
                    }
                })
                .create();
        progressDialog.show();

        sPool.execute(new Runnable() {
            @Override
            public void run() {
                File partFile = null;
                javax.net.ssl.HttpsURLConnection conn = null;
                try {
                    partFile = File.createTempFile("langpack_", ".apk.part", downloadDir);
                    URL url = new URL(info.downloadUri);
                    conn = (javax.net.ssl.HttpsURLConnection) url.openConnection();
                    conn.setInstanceFollowRedirects(true);
                    conn.setConnectTimeout(15_000);
                    conn.setReadTimeout(30_000);
                    int status = conn.getResponseCode();
                    URL finalUrl = conn.getURL();
                    if (finalUrl == null || !"https".equalsIgnoreCase(finalUrl.getProtocol())) {
                        throw new SecurityException("Download redirected to non-HTTPS URL");
                    }
                    if (status < 200 || status >= 300) {
                        throw new IllegalStateException("HTTP " + status);
                    }
                    long total = conn.getContentLengthLong();
                    if (total <= 0) total = info.contentSize;
                    final long finalTotal = total;

                    byte[] buf = new byte[32 * 1024];
                    long downloaded = 0L;
                    long lastUiMs = 0L;
                    try (InputStream in = new BufferedInputStream(conn.getInputStream());
                         FileOutputStream out = new FileOutputStream(partFile, false)) {
                        int read;
                        while ((read = in.read(buf)) != -1) {
                            if (cancelled.get()) {
                                partFile.delete();
                                return;
                            }
                            out.write(buf, 0, read);
                            downloaded += read;
                            long now = SystemClock.uptimeMillis();
                            if (now - lastUiMs >= 250L) {
                                lastUiMs = now;
                                final long doneSnap = downloaded;
                                mainHandler().post(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (progressDialog.isShowing()) {
                                            progressDialog.setMessage(formatProgressText(
                                                    displayTitle, info.versionName, doneSnap, finalTotal));
                                        }
                                    }
                                });
                            }
                        }
                        out.getFD().sync();
                    }

                    if (cancelled.get()) {
                        partFile.delete();
                        return;
                    }
                    if (partFile.length() <= 0 || (info.contentSize > 0 && partFile.length() != info.contentSize)) {
                        partFile.delete();
                        throw new IllegalStateException("Downloaded APK size mismatch");
                    }
                    if (!verifyDownloadedPackApk(appCtx, partFile, info.appId)) {
                        partFile.delete();
                        throw new SecurityException("Downloaded APK failed package/signature verification");
                    }
                    if (targetApk.exists()) {
                        targetApk.delete();
                    }
                    if (!partFile.renameTo(targetApk)) {
                        throw new IllegalStateException("Failed to rename downloaded APK");
                    }

                    mainHandler().post(new Runnable() {
                        @Override
                        public void run() {
                            dismissQuietly(progressDialog);
                            if (!activity.isFinishing() && !activity.isDestroyed()) {
                                launchApkInstaller(activity, targetApk, info);
                            }
                        }
                    });
                } catch (final Throwable t) {
                    Log.e(TAG, "Language pack download failed for " + info.appId, t);
                    if (partFile != null) partFile.delete();
                    mainHandler().post(new Runnable() {
                        @Override
                        public void run() {
                            dismissQuietly(progressDialog);
                            invokePopupCallback(callback, false);
                            if (!activity.isFinishing() && !activity.isDestroyed()) {
                                new AlertDialog.Builder(activity)
                                        .setTitle("Download failed")
                                        .setMessage("Failed to download " + displayTitle + ". Please try again later.")
                                        .setPositiveButton("OK", null)
                                        .show();
                            }
                        }
                    });
                } finally {
                    if (conn != null) conn.disconnect();
                }
            }
        });
    }

    private static void launchApkInstaller(
            final Activity activity, final File apkFile, final StubDownloadInfo info) {
        final Context appCtx = activity.getApplicationContext();
        if (Build.VERSION.SDK_INT >= 26 && !appCtx.getPackageManager().canRequestPackageInstalls()) {
            new AlertDialog.Builder(activity)
                    .setTitle("Allow app installs")
                    .setMessage("To install the downloaded language pack directly, enable \"Install unknown apps\" for Samsung Browser, then press Back.")
                    .setPositiveButton("Open Settings", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface d, int w) {
                            try {
                                Intent permIntent = new Intent(
                                        Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                                        Uri.parse("package:" + appCtx.getPackageName()));
                                activity.startActivity(permIntent);
                                showRetryInstallDialog(activity, apkFile, info);
                            } catch (Throwable t) {
                                Toast.makeText(activity, "Open Settings -> Install unknown apps manually", Toast.LENGTH_LONG).show();
                            }
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            return;
        }

        Uri contentUri = getFileProviderUri(appCtx, apkFile);
        SamsungAiBinderBridge.invalidateInstalledLangsCache();
        try {
            Intent install = new Intent(Intent.ACTION_VIEW);
            install.setDataAndType(contentUri, "application/vnd.android.package-archive");
            install.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
            activity.startActivity(install);
        } catch (Throwable t) {
            Log.e(TAG, "Failed to launch package installer for " + apkFile, t);
            Toast.makeText(activity, "Unable to open installer: " + t.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private static void showRetryInstallDialog(
            final Activity activity, final File apkFile, final StubDownloadInfo info) {
        mainHandler().postDelayed(new Runnable() {
            @Override
            public void run() {
                if (activity.isFinishing() || activity.isDestroyed() || !apkFile.exists()) {
                    return;
                }
                String titleName = !info.productName.isEmpty() ? info.productName : info.appId;
                new AlertDialog.Builder(activity)
                        .setTitle("Ready to install")
                        .setMessage("Install " + titleName + " now?")
                        .setPositiveButton("Install Now", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface d, int w) {
                                launchApkInstaller(activity, apkFile, info);
                            }
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            }
        }, 500L);
    }

    private static Uri getFileProviderUri(Context appCtx, File apkFile) {
        String authority = appCtx.getPackageName() + ".FileProvider";
        try {
            Class<?> fpClass = Class.forName(
                    "androidx.core.content.FileProvider", false, appCtx.getClassLoader());
            Method getUri = fpClass.getMethod("getUriForFile", Context.class, String.class, File.class);
            Object res = getUri.invoke(null, appCtx, authority, apkFile);
            if (res instanceof Uri) {
                return (Uri) res;
            }
        } catch (Throwable t) {
            Log.w(TAG, "FileProvider reflection fallback", t);
        }
        return new Uri.Builder()
                .scheme("content")
                .authority(authority)
                .appendPath("Download")
                .appendPath(apkFile.getName())
                .build();
    }

    // -------------------------------------------------------------------------
    // Package Install/Uninstall BroadcastReceiver
    // -------------------------------------------------------------------------

    private static void ensurePackageReceiverRegistered(final Context appCtx) {
        if (sReceiverRegistered || appCtx == null) return;
        synchronized (SamsungLangPackDownloader.class) {
            if (sReceiverRegistered) return;
            BroadcastReceiver receiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    if (intent == null || intent.getData() == null) return;
                    String pkg = intent.getData().getSchemeSpecificPart();
                    if (!SamsungAiBinderBridge.hasValidPackPackageName(pkg)) return;
                    final String action = intent.getAction();
                    Log.i(TAG, "Language pack package event (" + action + "): " + pkg);
                    SamsungAiBinderBridge.invalidateInstalledLangsCache();
                    File apk = new File(new File(appCtx.getFilesDir(), "Download"), "langpack_" + pkg + ".apk");
                    if (apk.exists()) {
                        apk.delete();
                    }
                    final boolean removed = Intent.ACTION_PACKAGE_REMOVED.equals(action);
                    if (!removed) {
                        Object cb = sPendingCallback.get();
                        sPendingCallback = new WeakReference<>(null);
                        invokePopupCallback(cb, true);
                    }
                    mainHandler().post(new Runnable() {
                        @Override
                        public void run() {
                            Runnable refresh = sActiveScreenRefresh.get();
                            if (refresh != null) {
                                refresh.run();
                            }
                            Toast.makeText(
                                    appCtx,
                                    removed
                                            ? "Language pack uninstalled"
                                            : "Language pack installed — ready for offline translation",
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            };
            IntentFilter filter = new IntentFilter();
            filter.addAction(Intent.ACTION_PACKAGE_ADDED);
            filter.addAction(Intent.ACTION_PACKAGE_REPLACED);
            filter.addAction(Intent.ACTION_PACKAGE_REMOVED);
            filter.addDataScheme("package");
            try {
                if (Build.VERSION.SDK_INT >= 33) {
                    Method reg = Context.class.getMethod(
                            "registerReceiver", BroadcastReceiver.class, IntentFilter.class, int.class);
                    reg.invoke(appCtx, receiver, filter, 0x4); // RECEIVER_NOT_EXPORTED
                } else {
                    appCtx.registerReceiver(receiver, filter);
                }
                sReceiverRegistered = true;
            } catch (Throwable t) {
                Log.w(TAG, "Failed to register package receiver", t);
            }
        }
    }

    // -------------------------------------------------------------------------
    // Samsung Galaxy Store Stub API Client
    // -------------------------------------------------------------------------

    static List<StubDownloadInfo> resolvePacksForDirection(Context ctx, String src, String dst) {
        SamsungAiBinderBridge.InstalledLangPacks installed =
                SamsungAiBinderBridge.detectInstalledLangPacks(ctx, true);
        if (SamsungAiBinderBridge.resolveOfflineLangPackRoute(installed.directPairToPkg, src, dst) != null) {
            return Collections.emptyList();
        }
        StubDownloadInfo direct = resolvePackForPair(ctx, src, dst);
        if (direct != null) {
            return Collections.singletonList(direct);
        }
        String s = SamsungAiBinderBridge.normalizePackCode(src);
        String d = SamsungAiBinderBridge.normalizePackCode(dst);
        if (!"en".equals(s) && !"en".equals(d)) {
            List<StubDownloadInfo> pivot = new ArrayList<>(2);
            if (SamsungAiBinderBridge.resolveOfflineLangPackRoute(installed.directPairToPkg, s, "en") == null) {
                StubDownloadInfo leg1 = resolvePackForPair(ctx, s, "en");
                if (leg1 == null) return Collections.emptyList();
                pivot.add(leg1);
            }
            if (SamsungAiBinderBridge.resolveOfflineLangPackRoute(installed.directPairToPkg, "en", d) == null) {
                StubDownloadInfo leg2 = resolvePackForPair(ctx, "en", d);
                if (leg2 == null) return Collections.emptyList();
                pivot.add(leg2);
            }
            return pivot;
        }
        return Collections.emptyList();
    }

    static StubDownloadInfo resolvePackForPair(Context ctx, String langA, String langB) {
        List<String> candidates = buildCandidatePackageIds(langA, langB);
        for (String pkg : candidates) {
            StubDownloadInfo info = queryStubDownload(ctx, pkg);
            if (info != null && info.isAvailable()) {
                return info;
            }
        }
        return null;
    }

    static List<String> buildCandidatePackageIds(String langA, String langB) {
        String a = SamsungAiBinderBridge.normalizePackCode(langA);
        String b = SamsungAiBinderBridge.normalizePackCode(langB);
        if (isEnglishVariant(a)) a = "en";
        if (isEnglishVariant(b)) b = "en";
        if (a.isEmpty() || b.isEmpty() || a.equals(b)) {
            return Collections.emptyList();
        }

        List<String> primarySuffixes = orderedPairSuffixes(a, b);
        Set<String> out = new LinkedHashSet<>();
        for (String s : primarySuffixes) {
            out.add(PKG_PREFIX_ANDROID + s);
        }
        for (String s : primarySuffixes) {
            out.add(PKG_PREFIX_SR + s);
        }

        String baseA = basePackCode(a);
        String baseB = basePackCode(b);
        if (!baseA.equals(a) || !baseB.equals(b)) {
            List<String> fallbackSuffixes = orderedPairSuffixes(baseA, baseB);
            for (String s : fallbackSuffixes) {
                out.add(PKG_PREFIX_ANDROID + s);
            }
            for (String s : fallbackSuffixes) {
                out.add(PKG_PREFIX_SR + s);
            }
        }
        return new ArrayList<>(out);
    }

    private static List<String> orderedPairSuffixes(String a, String b) {
        List<String> list = new ArrayList<>(2);
        if ("en".equals(b) && !"en".equals(a)) {
            list.add("en" + a);
            list.add(a + "en");
        } else if ("ko".equals(b) && !"ko".equals(a) && !"en".equals(a)) {
            list.add("ko" + a);
            list.add(a + "ko");
        } else {
            list.add(a + b);
            list.add(b + a);
        }
        return list;
    }

    private static String basePackCode(String code) {
        if ("ptbr".equals(code)) return "pt";
        if ("esmx".equals(code) || "esus".equals(code)) return "es";
        if ("frca".equals(code)) return "fr";
        if ("zhtw".equals(code) || "zhhk".equals(code)) return "zh";
        if (isEnglishVariant(code)) return "en";
        return code;
    }

    static StubDownloadInfo queryStubDownload(Context ctx, String appId) {
        HttpURLConnection conn = null;
        try {
            String urlStr = buildStubRequestUrl(ctx, appId);
            conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setRequestMethod("GET");
            conn.setInstanceFollowRedirects(true);
            conn.setConnectTimeout(10_000);
            conn.setReadTimeout(15_000);
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                Log.w(TAG, "Stub query HTTP " + code + " for " + appId);
                return null;
            }
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            try (InputStream in = new BufferedInputStream(conn.getInputStream())) {
                int total = 0;
                int r;
                while ((r = in.read(buf)) != -1) {
                    total += r;
                    if (total > 512 * 1024) {
                        throw new IllegalStateException("Stub XML response exceeds 512 KiB");
                    }
                    baos.write(buf, 0, r);
                }
            }
            String xml = new String(baos.toByteArray(), StandardCharsets.UTF_8);
            return parseStubDownloadXml(appId, xml);
        } catch (Throwable t) {
            Log.w(TAG, "Stub query failed for " + appId + ": " + t.getMessage());
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static String buildStubRequestUrl(Context ctx, String appId) throws Exception {
        String stduk = getSessionStduk();
        String extuk = getExtuk(ctx);
        String abi = (Build.SUPPORTED_64_BIT_ABIS != null && Build.SUPPORTED_64_BIT_ABIS.length > 0)
                ? "64" : "32";
        long systemId = Math.max(1L, System.currentTimeMillis() - SystemClock.elapsedRealtime());

        return STUB_URL
                + "?appId=" + URLEncoder.encode(appId, "UTF-8")
                + "&callerId=com.android.settings"
                + "&stduk=" + stduk
                + "&extuk=" + URLEncoder.encode(extuk, "UTF-8")
                + "&deviceId=" + FLAGSHIP_DEVICE_ID
                + "&mcc=450&mnc=05&cc=NONE&csc=KOO"
                + "&sdkVer=" + FLAGSHIP_SDK_VER
                + "&systemId=" + systemId
                + "&abiType=" + abi
                + "&oneUiVersion=" + FLAGSHIP_ONE_UI_VER
                + "&isAutoUpdate=0&updateType=ond&pd=0";
    }

    private static String getSessionStduk() {
        String cached = sSessionStduk;
        if (cached != null) return cached;
        String input = UUID.randomUUID().toString() + STUB_SALT;
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format(Locale.US, "%02x", b & 0xff));
            }
            sSessionStduk = sb.toString();
        } catch (Throwable ignored) {
            sSessionStduk = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";
        }
        return sSessionStduk;
    }

    private static String getExtuk(Context ctx) {
        try {
            if (ctx != null) {
                String id = Settings.Secure.getString(
                        ctx.getContentResolver(), Settings.Secure.ANDROID_ID);
                if (!TextUtils.isEmpty(id)) return id;
            }
        } catch (Throwable ignored) {
        }
        return "0123456789abcdef";
    }

    static StubDownloadInfo parseStubDownloadXml(String appId, String xml) {
        if (xml == null || xml.isEmpty()) return null;
        String resultCode = extractXmlTag(xml, "resultCode");
        String downloadUri = extractXmlTag(xml, "downloadURI").replace("&amp;", "&");
        String contentSizeStr = extractXmlTag(xml, "contentSize");
        String versionName = extractXmlTag(xml, "versionName");
        String productName = extractXmlTag(xml, "productName");
        long contentSize = 0L;
        if (!contentSizeStr.isEmpty()) {
            try {
                contentSize = Long.parseLong(contentSizeStr);
            } catch (NumberFormatException ignored) {
            }
        }
        return new StubDownloadInfo(appId, resultCode, downloadUri, contentSize, versionName, productName);
    }

    @SuppressWarnings("deprecation")
    private static boolean verifyDownloadedPackApk(Context appCtx, File apkFile, String expectedPkg) {
        try {
            android.content.pm.PackageManager pm = appCtx.getPackageManager();
            int flags = Build.VERSION.SDK_INT >= 28
                    ? android.content.pm.PackageManager.GET_SIGNING_CERTIFICATES
                    : android.content.pm.PackageManager.GET_SIGNATURES;
            android.content.pm.PackageInfo pi = pm.getPackageArchiveInfo(apkFile.getAbsolutePath(), flags);
            if (pi == null || !expectedPkg.equals(pi.packageName)) return false;
            return SamsungAiBinderBridge.isTrustedSamsungPackageInfo(appCtx, pi);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static String extractXmlTag(String xml, String tag) {
        if (xml == null || tag == null) return "";
        Pattern p = XML_TAG_PATTERNS.get(tag);
        if (p == null) {
            p = Pattern.compile("<" + tag + ">(.*?)</" + tag + ">", Pattern.DOTALL);
            XML_TAG_PATTERNS.putIfAbsent(tag, p);
        }
        Matcher m = p.matcher(xml);
        if (!m.find()) return "";
        String val = m.group(1);
        if (val == null) return "";
        val = val.trim();
        if (val.startsWith("<![CDATA[") && val.endsWith("]]>")) {
            val = val.substring(9, val.length() - 3).trim();
        }
        return val;
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private static boolean isEnglishVariant(String code) {
        if (code == null) return false;
        String c = code.toLowerCase(Locale.US);
        return "en".equals(c) || "enau".equals(c) || "engb".equals(c)
                || "enin".equals(c) || c.startsWith("en-") || c.startsWith("en_");
    }

    private static Set<String> getInstalledEnglishVariants(Context appCtx) {
        Set<String> out = new HashSet<>();
        out.add("en");
        try {
            SharedPreferences sp = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            String raw = sp.getString(PREF_INSTALLED_EN_VARIANTS, "en");
            if (raw != null) {
                for (String part : raw.split(",")) {
                    String trimmed = part.trim();
                    if (!trimmed.isEmpty()) out.add(trimmed);
                }
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    private static void addInstalledEnglishVariant(Context appCtx, String code) {
        try {
            Set<String> cur = getInstalledEnglishVariants(appCtx);
            cur.add(code);
            appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putString(PREF_INSTALLED_EN_VARIANTS, TextUtils.join(",", cur))
                    .apply();
        } catch (Throwable ignored) {
        }
    }

    private static void removeInstalledEnglishVariant(Context appCtx, String code) {
        try {
            Set<String> cur = getInstalledEnglishVariants(appCtx);
            cur.remove(code);
            appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putString(PREF_INSTALLED_EN_VARIANTS, TextUtils.join(",", cur))
                    .apply();
        } catch (Throwable ignored) {
        }
    }

    private static void refreshSBrowserTranslationState(Activity activity) {
        try {
            SamsungAiBinderBridge.invalidateInstalledLangsCache();
            ClassLoader cl = activity.getClassLoader();
            Class<?> ttmCls = Class.forName(
                    "com.sec.android.app.sbrowser.artificial_intelligence.translate.TextTranslateManager",
                    false, cl);
            Object ttm = ttmCls.getMethod("getInstance").invoke(null);
            Object translator = ttmCls.getMethod("getTranslator").invoke(ttm);
            if (translator != null) {
                translator.getClass().getMethod("refresh").invoke(translator);
            }
        } catch (Throwable ignored) {
        }
    }

    private static String getSBrowserString(Context ctx, String resName, String fallback) {
        try {
            int id = ctx.getResources().getIdentifier(resName, "string", ctx.getPackageName());
            if (id != 0) {
                String s = ctx.getString(id);
                if (!TextUtils.isEmpty(s)) return s;
            }
        } catch (Throwable ignored) {
        }
        return fallback;
    }

    private static void setSelectableItemBackground(Context ctx, View view) {
        try {
            TypedValue outValue = new TypedValue();
            if (ctx.getTheme().resolveAttribute(
                    android.R.attr.selectableItemBackground, outValue, true)) {
                view.setBackgroundResource(outValue.resourceId);
            }
        } catch (Throwable ignored) {
        }
    }

    private static int dp(Context ctx, int dp) {
        DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
        return Math.round(dp * dm.density);
    }

    private static Activity findActivity(Context ctx) {
        Context cur = ctx;
        for (int i = 0; i < 8 && cur != null; i++) {
            if (cur instanceof Activity) {
                Activity act = (Activity) cur;
                return (!act.isFinishing() && !act.isDestroyed()) ? act : null;
            }
            if (cur instanceof ContextWrapper) {
                cur = ((ContextWrapper) cur).getBaseContext();
            } else {
                break;
            }
        }
        return null;
    }

    private static String normalizeOrEmpty(String lang) {
        if (lang == null) return "";
        String trimmed = lang.trim();
        if (trimmed.isEmpty() || "auto".equalsIgnoreCase(trimmed)) return "";
        String lower = trimmed.toLowerCase(Locale.US);
        if ("en-au".equals(lower) || "en_au".equals(lower) || "enau".equals(lower)) return "enau";
        if ("en-gb".equals(lower) || "en_gb".equals(lower) || "engb".equals(lower)) return "engb";
        if ("en-in".equals(lower) || "en_in".equals(lower) || "enin".equals(lower)) return "enin";
        return SamsungAiBinderBridge.normalizePackCode(trimmed);
    }

    private static String formatLangName(String code) {
        if (code == null || code.isEmpty()) return "";
        for (String[] entry : ONE_UI_LANGUAGE_CATALOG) {
            if (entry[0].equalsIgnoreCase(code)) {
                return entry[1];
            }
        }
        Locale loc = Locale.forLanguageTag(code);
        String name = loc.getDisplayLanguage(Locale.ENGLISH);
        if (name == null || name.isEmpty() || name.equalsIgnoreCase(code)) {
            return code.toUpperCase(Locale.US);
        }
        return name;
    }

    private static String formatSizeMb(long bytes) {
        return String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0));
    }

    private static String formatProgressText(String title, String ver, long done, long total) {
        StringBuilder sb = new StringBuilder("Downloading ").append(title);
        if (ver != null && !ver.isEmpty()) {
            sb.append(" (v").append(ver).append(")");
        }
        sb.append("...\n");
        if (total > 0) {
            int pct = (int) Math.min(100L, (done * 100L) / total);
            sb.append(pct).append("% (")
                    .append(formatSizeMb(done)).append(" / ").append(formatSizeMb(total)).append(")");
        } else {
            sb.append(formatSizeMb(done));
        }
        return sb.toString();
    }

    private static void cleanupStaleApks(File dir) {
        File[] files = dir.listFiles();
        if (files == null) return;
        long cutoff = System.currentTimeMillis() - STALE_APK_AGE_MS;
        for (File f : files) {
            if (f.isFile() && f.getName().startsWith("langpack_")
                    && (f.getName().endsWith(".part") || f.lastModified() < cutoff)) {
                f.delete();
            }
        }
    }

    private static void dismissQuietly(AlertDialog dialog) {
        try {
            if (dialog != null && dialog.isShowing()) {
                dialog.dismiss();
            }
        } catch (Throwable ignored) {
        }
    }

    private static void invokePopupCallback(final Object callback, final boolean success) {
        if (callback == null) return;
        mainHandler().post(new Runnable() {
            @Override
            public void run() {
                try {
                    Method m = callback.getClass().getMethod(success ? "onSuccess" : "onFailed");
                    m.setAccessible(true);
                    m.invoke(callback);
                } catch (Throwable ignored) {
                }
            }
        });
    }
}
