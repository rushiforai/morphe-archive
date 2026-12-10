package app.geminipatch.extension;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.database.Cursor;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.OpenableColumns;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.format.DateFormat;
import android.text.format.Formatter;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Date;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Hybrid Google Drive file picker for microG-patched Google/Gemini clones.
 *
 * 1) Primary path (when stock Google Drive is installed and compatible):
 *    Launches stock Google Drive's public ACTION_GET_CONTENT picker seamlessly with no
 *    intermediate UI, then resolves the chosen URI via official Google Drive REST API v3
 *    (using the active microG account token) to return Gemini's exact GET_METADATA extras.
 * 2) Fallback path (when stock Drive is not installed, does not have the active microG
 *    account signed in, or folder selection is requested):
 *    Displays a built-in, localized (20+ languages) microG Drive picker with Recent,
 *    My Drive, Shared with me, and Starred tabs plus search and folder navigation.
 */
public final class DriveFilePickerActivity extends Activity {
    private static final String LOG_TAG = "MorpheDrivePicker";
    private static final String ACCOUNT_TYPE = "app.revanced";
    private static final String STOCK_DRIVE_PKG = "com.google.android.apps.docs";
    private static final String FOLDER_MIME = "application/vnd.google-apps.folder";
    private static final String SHORTCUT_MIME = "application/vnd.google-apps.shortcut";

    private static final String PREFS_NAME = "morphe_drive_picker_prefs";
    private static final String PREF_PREFER_INAPP_PREFIX = "prefer_inapp_";
    private static final String PREF_STOCK_VERIFIED_PREFIX = "stock_verified_";
    private static final int REQ_STOCK_DRIVE = 7001;
    private static final long FAST_CANCEL_THRESHOLD_MS = 1200L;
    private static final long MAX_MD5_BYTES = 32L * 1024L * 1024L;

    private static final String EXTRA_ACCOUNT_NAME = "accountName";
    private static final String EXTRA_SELECT_MODE = "com.google.android.apps.docs.SelectMode";
    private static final String EXTRA_MULTISELECT = "com.google.android.apps.docs.IsMultiselectEnabled";
    private static final String EXTRA_OWNED_ONLY = "com.google.android.apps.docs.SelectOwnedFilesOnly";
    private static final String EXTRA_ALLOWED_MIMES = "com.google.android.apps.docs.AllowedMimeTypes";
    private static final String EXTRA_PICKER_TITLE = "com.google.android.apps.docs.PickerTitle";

    private static final String RESULT_TITLE = "com.google.android.apps.docs.Title";
    private static final String RESULT_MIME = "com.google.android.apps.docs.MimeType";
    private static final String RESULT_ID = "com.google.android.apps.docs.ResourceId";
    private static final String RESULT_KEY = "com.google.android.apps.docs.ResourceKey";
    private static final String RESULT_URL = "com.google.android.apps.docs.Url";
    private static final String RESULT_OWNED = "com.google.android.apps.docs.IsOwnedByMe";

    private static final String RESULT_TITLE_LIST = "com.google.android.apps.docs.TitleList";
    private static final String RESULT_MIME_LIST = "com.google.android.apps.docs.MimeTypeList";
    private static final String RESULT_ID_LIST = "com.google.android.apps.docs.ResourceIdList";
    private static final String RESULT_KEY_LIST = "com.google.android.apps.docs.ResourceKeyList";
    private static final String RESULT_URL_LIST = "com.google.android.apps.docs.UrlList";
    private static final String RESULT_OWNED_LIST = "com.google.android.apps.docs.IsOwnedByMeList";

    private static final String[] DRIVE_SCOPES = new String[] {
        "oauth2:https://www.googleapis.com/auth/assistant https://www.googleapis.com/auth/drive https://www.googleapis.com/auth/calendar",
        "oauth2:https://www.googleapis.com/auth/drive.readonly",
        "oauth2:https://www.googleapis.com/auth/drive"
    };

    private static final String[] EXPORT_EXTENSIONS = new String[] {
        ".pdf", ".docx", ".xlsx", ".pptx", ".odt", ".ods", ".odp",
        ".txt", ".csv", ".tsv", ".rtf", ".html", ".epub", ".zip",
        ".svg", ".png", ".jpg", ".jpeg"
    };

    private static final int TAB_RECENT = 0;
    private static final int TAB_MY_DRIVE = 1;
    private static final int TAB_SHARED = 2;
    private static final int TAB_STARRED = 3;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final AtomicInteger requestSeq = new AtomicInteger(0);
    private final List<DriveItem> items = new ArrayList<>();
    private final Map<String, DriveItem> selected = new LinkedHashMap<>();
    private final Deque<FolderEntry> folderStack = new ArrayDeque<>();

    private String accountName;
    private String selectMode = "SELECT_FILES";
    private boolean isMultiselect;
    private boolean ownedOnly;
    private Set<String> allowedMimes;
    private String pickerTitle;

    private boolean stockDriveAvailable;
    private boolean inAppUiBuilt;
    private boolean launchedFromInAppButton;
    private long stockLaunchStartedAt;

    private int activeTab = TAB_RECENT;
    private boolean searchOpen;
    private String searchQuery = "";
    private String nextPageToken;
    private boolean loading;

    private DrivePickerStrings strings;
    private java.text.DateFormat localeDateFormat;

    private boolean isDark;
    private int colorBg;
    private int colorSurface;
    private int colorSelectedRow;
    private int colorTextPrimary;
    private int colorTextSecondary;
    private int colorAccent;
    private int colorAccentText;
    private int colorDivider;
    private int colorDisabledBg;
    private int colorDisabledText;
    private int colorBannerBg;

    private LinearLayout titleRow;
    private LinearLayout searchRow;
    private EditText searchInput;
    private HorizontalScrollView tabScroll;
    private LinearLayout tabBar;
    private TextView[] tabViews;
    private View[] tabIndicators;
    private LinearLayout noticeBannerBar;
    private TextView noticeBannerText;
    private LinearLayout breadcrumbBar;
    private TextView breadcrumbText;
    private ListView listView;
    private ProgressBar progressBar;
    private LinearLayout emptyContainer;
    private TextView emptyText;
    private Button retryButton;
    private Button selectButton;
    private Button loadMoreButton;
    private FileListAdapter adapter;
    private View resolvingOverlay;

    private static final class FolderEntry {
        final String id;
        final String name;

        FolderEntry(String id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    private static final class DriveItem {
        final String id;
        final String name;
        final String mimeType;
        final String url;
        final String resourceKey;
        final boolean ownedByMe;
        final String modifiedTime;
        final String viewedTime;
        final long sizeBytes;
        final String md5Checksum;
        final boolean isFolder;

        DriveItem(
                String id,
                String name,
                String mimeType,
                String url,
                String resourceKey,
                boolean ownedByMe,
                String modifiedTime,
                String viewedTime,
                long sizeBytes,
                String md5Checksum) {
            this.id = id;
            this.name = name;
            this.mimeType = mimeType;
            this.url = url;
            this.resourceKey = resourceKey;
            this.ownedByMe = ownedByMe;
            this.modifiedTime = modifiedTime;
            this.viewedTime = viewedTime;
            this.sizeBytes = sizeBytes;
            this.md5Checksum = md5Checksum;
            this.isFolder = FOLDER_MIME.equals(mimeType);
        }
    }

    private static final class FetchResult {
        final List<DriveItem> items;
        final String nextPageToken;
        final String errorMessage;

        FetchResult(List<DriveItem> items, String nextPageToken, String errorMessage) {
            this.items = items;
            this.nextPageToken = nextPageToken;
            this.errorMessage = errorMessage;
        }
    }

    private static final class PickedUriInfo {
        final Uri uri;
        final String displayName;
        final long sizeBytes;
        final String mimeType;

        PickedUriInfo(Uri uri, String displayName, long sizeBytes, String mimeType) {
            this.uri = uri;
            this.displayName = displayName;
            this.sizeBytes = sizeBytes;
            this.mimeType = mimeType;
        }
    }

    private static final class ResolveStockResult {
        final List<DriveItem> matched;
        final boolean hadApiError;

        ResolveStockResult(List<DriveItem> matched, boolean hadApiError) {
            this.matched = matched;
            this.hadApiError = hadApiError;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        parseIntentExtrasOnly(getIntent());
        stockDriveAvailable = resolveStockDriveIntent() != null;
        boolean tryStockFirst = savedInstanceState == null && shouldAutoLaunchStockDrive();
        setTheme(tryStockFirst
                ? android.R.style.Theme_Translucent_NoTitleBar
                : android.R.style.Theme_DeviceDefault_NoActionBar);
        super.onCreate(savedInstanceState);

        ensureAccountName();
        strings = DrivePickerStrings.resolve(this);
        localeDateFormat = DateFormat.getMediumDateFormat(this);
        initColors();

        if (tryStockFirst) {
            setContentView(buildTransparentOverlayView());
            launchedFromInAppButton = false;
            launchStockDrivePicker();
        } else {
            showInAppPicker(null);
        }
    }

    @Override
    protected void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        if (!inAppUiBuilt) {
            setResult(RESULT_CANCELED);
            super.onBackPressed();
            return;
        }
        if (searchOpen) {
            closeSearch();
            return;
        }
        if (!folderStack.isEmpty()) {
            folderStack.pop();
            selected.clear();
            updateBreadcrumb();
            updateSelectionUi();
            loadFiles(false);
            return;
        }
        setResult(RESULT_CANCELED);
        super.onBackPressed();
    }

    private void parseIntentExtrasOnly(Intent intent) {
        if (intent == null) return;
        accountName = intent.getStringExtra(EXTRA_ACCOUNT_NAME);
        String mode = intent.getStringExtra(EXTRA_SELECT_MODE);
        if (!TextUtils.isEmpty(mode)) {
            selectMode = mode;
        }
        isMultiselect = intent.getBooleanExtra(EXTRA_MULTISELECT, false);
        ownedOnly = intent.getBooleanExtra(EXTRA_OWNED_ONLY, false);
        String title = intent.getStringExtra(EXTRA_PICKER_TITLE);
        if (!TextUtils.isEmpty(title)) {
            pickerTitle = title.trim();
        }
        String[] mimes = intent.getStringArrayExtra(EXTRA_ALLOWED_MIMES);
        if (mimes != null && mimes.length > 0) {
            allowedMimes = new HashSet<>();
            for (String m : mimes) {
                if (!TextUtils.isEmpty(m)) {
                    allowedMimes.add(m.trim().toLowerCase(Locale.ROOT));
                }
            }
        }
    }

    private void ensureAccountName() {
        if (TextUtils.isEmpty(accountName)) {
            try {
                Account[] accounts = AccountManager.get(this).getAccountsByType(ACCOUNT_TYPE);
                if (accounts.length > 0) {
                    accountName = accounts[0].name;
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private SharedPreferences prefs() {
        return getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
    }

    private String accountPrefKey(String prefix) {
        String key = TextUtils.isEmpty(accountName) ? "_default_" : accountName.toLowerCase(Locale.ROOT);
        return prefix + key;
    }

    private boolean isPreferInApp() {
        try {
            return prefs().getBoolean(accountPrefKey(PREF_PREFER_INAPP_PREFIX), false);
        } catch (Throwable t) {
            return false;
        }
    }

    private void setPreferInApp(boolean prefer) {
        try {
            prefs().edit().putBoolean(accountPrefKey(PREF_PREFER_INAPP_PREFIX), prefer).apply();
        } catch (Throwable ignored) {
        }
    }

    private boolean isStockVerified() {
        try {
            return prefs().getBoolean(accountPrefKey(PREF_STOCK_VERIFIED_PREFIX), false);
        } catch (Throwable t) {
            return false;
        }
    }

    private void setStockVerified(boolean verified) {
        try {
            prefs().edit().putBoolean(accountPrefKey(PREF_STOCK_VERIFIED_PREFIX), verified).apply();
        } catch (Throwable ignored) {
        }
    }

    private boolean shouldAutoLaunchStockDrive() {
        if (!stockDriveAvailable) return false;
        if ("SELECT_FOLDERS".equals(selectMode)) return false;
        return !isPreferInApp();
    }

    private Intent buildStockDriveIntent() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setPackage(STOCK_DRIVE_PKG);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        if (isMultiselect) {
            intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        }
        if (!TextUtils.isEmpty(accountName)) {
            intent.putExtra(EXTRA_ACCOUNT_NAME, accountName);
        }
        return intent;
    }

    private Intent resolveStockDriveIntent() {
        try {
            Intent intent = buildStockDriveIntent();
            if (getPackageManager().resolveActivity(intent, 0) != null) {
                return intent;
            }
        } catch (Throwable t) {
            Log.w(LOG_TAG, "Failed to resolve stock Google Drive picker", t);
        }
        return null;
    }

    private void launchStockDrivePicker() {
        Intent stockIntent = resolveStockDriveIntent();
        if (stockIntent == null) {
            showInAppPicker(null);
            return;
        }
        try {
            stockLaunchStartedAt = SystemClock.elapsedRealtime();
            Log.i(LOG_TAG, "Launching stock Google Drive picker (account=" + accountName + ", multi=" + isMultiselect + ")");
            startActivityForResult(stockIntent, REQ_STOCK_DRIVE);
        } catch (Throwable t) {
            Log.w(LOG_TAG, "Failed to launch stock Google Drive picker; falling back", t);
            showInAppPicker(null);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQ_STOCK_DRIVE) return;

        long elapsedMs = SystemClock.elapsedRealtime() - stockLaunchStartedAt;
        Log.i(LOG_TAG, "Stock Drive returned resultCode=" + resultCode + " elapsedMs=" + elapsedMs);

        if (resultCode == RESULT_OK && data != null) {
            List<Uri> uris = extractReturnedUris(data);
            if (!uris.isEmpty()) {
                resolveStockSelectionAsync(uris);
                return;
            }
        }

        if (launchedFromInAppButton && inAppUiBuilt) {
            return;
        }

        if (elapsedMs < FAST_CANCEL_THRESHOLD_MS) {
            Log.i(LOG_TAG, "Stock Drive returned quickly without result; opening built-in microG picker");
            showInAppPicker(null);
            return;
        }

        if (isStockVerified()) {
            setResult(RESULT_CANCELED);
            finish();
            return;
        }

        showSwitchToInAppDialog();
    }

    private List<Uri> extractReturnedUris(Intent data) {
        List<Uri> out = new ArrayList<>();
        ClipData clip = data.getClipData();
        if (clip != null && clip.getItemCount() > 0) {
            for (int i = 0; i < clip.getItemCount(); i++) {
                ClipData.Item item = clip.getItemAt(i);
                if (item != null && item.getUri() != null) {
                    out.add(item.getUri());
                }
            }
        }
        if (out.isEmpty() && data.getData() != null) {
            out.add(data.getData());
        }
        return out;
    }

    private void showSwitchToInAppDialog() {
        String acct = TextUtils.isEmpty(accountName) ? "microG" : accountName;
        String msg;
        try {
            msg = String.format(strings.switchDialogMessage, acct);
        } catch (Throwable t) {
            msg = strings.switchDialogMessage;
        }
        try {
            new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(strings.switchDialogTitle)
                    .setMessage(msg)
                    .setPositiveButton(strings.openBuiltInPicker, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            setPreferInApp(true);
                            showInAppPicker(null);
                        }
                    })
                    .setNegativeButton(strings.cancel, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            setResult(RESULT_CANCELED);
                            finish();
                        }
                    })
                    .setOnCancelListener(new DialogInterface.OnCancelListener() {
                        @Override
                        public void onCancel(DialogInterface dialog) {
                            setResult(RESULT_CANCELED);
                            finish();
                        }
                    })
                    .show();
        } catch (Throwable t) {
            showInAppPicker(null);
        }
    }

    private void resolveStockSelectionAsync(final List<Uri> uris) {
        if (resolvingOverlay != null) {
            resolvingOverlay.setVisibility(View.VISIBLE);
        }
        executor.execute(new Runnable() {
            @Override
            public void run() {
                final ResolveStockResult res = resolveStockUris(uris);
                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        if (isFinishing() || isDestroyed()) return;
                        if (resolvingOverlay != null) {
                            resolvingOverlay.setVisibility(View.GONE);
                        }
                        if (res.matched != null && !res.matched.isEmpty()) {
                            setStockVerified(true);
                            setPreferInApp(false);
                            deliverItems(res.matched);
                            return;
                        }
                        if (!res.hadApiError && !isStockVerified()) {
                            setPreferInApp(true);
                        }
                        String banner = null;
                        if (!res.hadApiError) {
                            String acct = TextUtils.isEmpty(accountName) ? "microG" : accountName;
                            try {
                                banner = String.format(strings.mismatchBanner, acct);
                            } catch (Throwable t) {
                                banner = strings.mismatchBanner;
                            }
                        }
                        showInAppPicker(banner);
                    }
                });
            }
        });
    }

    private ResolveStockResult resolveStockUris(List<Uri> uris) {
        if (TextUtils.isEmpty(accountName)) {
            return new ResolveStockResult(null, true);
        }
        List<DriveItem> resolved = new ArrayList<>();
        for (Uri uri : uris) {
            PickedUriInfo info = readPickedUriInfo(uri);
            Log.i(LOG_TAG, "Picked URI authority=" + uri.getAuthority()
                    + " name=" + info.displayName
                    + " size=" + info.sizeBytes
                    + " mime=" + info.mimeType);
            if (TextUtils.isEmpty(info.displayName)) {
                return new ResolveStockResult(null, false);
            }
            FetchResult exact = queryDriveByCustom(
                    "trashed = false and name = '" + escapeDriveQuery(info.displayName) + "'",
                    "viewedByMeTime desc,modifiedTime desc",
                    25);
            if (exact.errorMessage != null) {
                return new ResolveStockResult(null, true);
            }
            List<DriveItem> candidates = new ArrayList<>(exact.items);

            if (candidates.isEmpty()) {
                String stripped = stripExportExtension(info.displayName);
                if (stripped != null) {
                    FetchResult exported = queryDriveByCustom(
                            "trashed = false and name = '" + escapeDriveQuery(stripped)
                                    + "' and mimeType contains 'application/vnd.google-apps.'",
                            "viewedByMeTime desc,modifiedTime desc",
                            25);
                    if (exported.errorMessage != null) {
                        return new ResolveStockResult(null, true);
                    }
                    candidates.addAll(exported.items);
                }
            }

            if (candidates.isEmpty()) {
                Log.w(LOG_TAG, "No Drive API match for picked file: " + info.displayName);
                return new ResolveStockResult(null, false);
            }
            DriveItem best = selectBestCandidate(candidates, info);
            if (best == null) {
                return new ResolveStockResult(null, false);
            }
            resolved.add(best);
            if (!isMultiselect) break;
        }
        return new ResolveStockResult(resolved, false);
    }

    private PickedUriInfo readPickedUriInfo(Uri uri) {
        String name = null;
        long size = -1L;
        String mime = null;
        try {
            mime = getContentResolver().getType(uri);
        } catch (Throwable ignored) {
        }
        Cursor cursor = null;
        try {
            cursor = getContentResolver().query(
                    uri,
                    new String[] {OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE},
                    null,
                    null,
                    null);
            if (cursor != null && cursor.moveToFirst()) {
                int nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (nameIdx >= 0 && !cursor.isNull(nameIdx)) {
                    name = cursor.getString(nameIdx);
                }
                int sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE);
                if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                    size = cursor.getLong(sizeIdx);
                }
            }
        } catch (Throwable t) {
            Log.w(LOG_TAG, "OpenableColumns query failed for " + uri, t);
        } finally {
            if (cursor != null) {
                try {
                    cursor.close();
                } catch (Throwable ignored) {
                }
            }
        }
        if (TextUtils.isEmpty(name)) {
            String seg = uri.getLastPathSegment();
            if (!TextUtils.isEmpty(seg)) {
                int slash = seg.lastIndexOf('/');
                if (slash >= 0 && slash + 1 < seg.length()) {
                    seg = seg.substring(slash + 1);
                }
                name = seg;
            }
        }
        return new PickedUriInfo(uri, name == null ? "" : name.trim(), size, mime == null ? "" : mime);
    }

    private DriveItem selectBestCandidate(List<DriveItem> candidates, PickedUriInfo info) {
        if (candidates.size() == 1) {
            return candidates.get(0);
        }
        int bestScore = Integer.MIN_VALUE;
        List<DriveItem> top = new ArrayList<>();
        for (DriveItem item : candidates) {
            int score = 0;
            if (info.sizeBytes > 0L && item.sizeBytes == info.sizeBytes) {
                score += 100;
            }
            if (!TextUtils.isEmpty(info.mimeType) && !TextUtils.isEmpty(item.mimeType)) {
                if (info.mimeType.equalsIgnoreCase(item.mimeType)) {
                    score += 30;
                } else if (isCompatibleWorkspaceExport(item.mimeType, info.mimeType)) {
                    score += 25;
                }
            }
            if (ownedOnly && item.ownedByMe) {
                score += 15;
            }
            if (!item.isFolder) {
                score += 5;
            }
            if (score > bestScore) {
                bestScore = score;
                top.clear();
                top.add(item);
            } else if (score == bestScore) {
                top.add(item);
            }
        }
        if (top.size() > 1 && info.sizeBytes > 0L && info.sizeBytes <= MAX_MD5_BYTES) {
            boolean anyMd5 = false;
            for (DriveItem item : top) {
                if (!TextUtils.isEmpty(item.md5Checksum)) {
                    anyMd5 = true;
                    break;
                }
            }
            if (anyMd5) {
                String uriMd5 = computeUriMd5(info.uri);
                if (!TextUtils.isEmpty(uriMd5)) {
                    for (DriveItem item : top) {
                        if (uriMd5.equalsIgnoreCase(item.md5Checksum)) {
                            return item;
                        }
                    }
                }
            }
        }
        return top.isEmpty() ? candidates.get(0) : top.get(0);
    }

    private String computeUriMd5(Uri uri) {
        InputStream in = null;
        try {
            in = getContentResolver().openInputStream(uri);
            if (in == null) return null;
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] buf = new byte[16384];
            long total = 0L;
            int n;
            while ((n = in.read(buf)) != -1) {
                total += n;
                if (total > MAX_MD5_BYTES) return null;
                md.update(buf, 0, n);
            }
            byte[] digest = md.digest();
            StringBuilder hex = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                hex.append(String.format(Locale.US, "%02x", b & 0xff));
            }
            return hex.toString();
        } catch (Throwable t) {
            Log.w(LOG_TAG, "MD5 check skipped", t);
            return null;
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    private static boolean isCompatibleWorkspaceExport(String driveMime, String pickedMime) {
        if ("application/vnd.google-apps.document".equals(driveMime)) {
            return pickedMime.contains("word") || "application/pdf".equals(pickedMime) || pickedMime.startsWith("text/");
        }
        if ("application/vnd.google-apps.spreadsheet".equals(driveMime)) {
            return pickedMime.contains("sheet") || pickedMime.contains("excel") || "application/pdf".equals(pickedMime) || "text/csv".equals(pickedMime);
        }
        if ("application/vnd.google-apps.presentation".equals(driveMime)) {
            return pickedMime.contains("presentation") || pickedMime.contains("powerpoint") || "application/pdf".equals(pickedMime);
        }
        return false;
    }

    private static String stripExportExtension(String name) {
        String lower = name.toLowerCase(Locale.ROOT);
        for (String ext : EXPORT_EXTENSIONS) {
            if (lower.endsWith(ext) && name.length() > ext.length()) {
                return name.substring(0, name.length() - ext.length());
            }
        }
        return null;
    }

    private static String escapeDriveQuery(String value) {
        return value.replace("\\", "\\\\").replace("'", "\\'");
    }

    private void initColors() {
        int nightMode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        isDark = (nightMode == Configuration.UI_MODE_NIGHT_YES);
        if (isDark) {
            colorBg = 0xFF131314;
            colorSurface = 0xFF1E1F20;
            colorSelectedRow = 0xFF283549;
            colorTextPrimary = 0xFFE3E3E3;
            colorTextSecondary = 0xFF9AA0A6;
            colorAccent = 0xFFA8C7FA;
            colorAccentText = 0xFF062E6F;
            colorDivider = 0xFF2D2E30;
            colorDisabledBg = 0xFF2B2C2E;
            colorDisabledText = 0xFF6B6E73;
            colorBannerBg = 0xFF252A34;
        } else {
            colorBg = 0xFFFFFFFF;
            colorSurface = 0xFFF0F4F9;
            colorSelectedRow = 0xFFD3E3FD;
            colorTextPrimary = 0xFF1F1F1F;
            colorTextSecondary = 0xFF5F6368;
            colorAccent = 0xFF0B57D0;
            colorAccentText = 0xFFFFFFFF;
            colorDivider = 0xFFE0E2E0;
            colorDisabledBg = 0xFFE3E3E3;
            colorDisabledText = 0xFF8E918F;
            colorBannerBg = 0xFFE8F0FE;
        }
    }

    private View buildTransparentOverlayView() {
        FrameLayout frame = new FrameLayout(this);
        frame.setBackgroundColor(0x00000000);

        LinearLayout pill = new LinearLayout(this);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setPadding(dp(20), dp(14), dp(22), dp(14));
        pill.setBackground(makePillDrawable(colorSurface, dp(24)));
        pill.setElevation(dp(6));

        ProgressBar pb = new ProgressBar(this);
        tintProgressBar(pb);
        pill.addView(pb, new LinearLayout.LayoutParams(dp(24), dp(24)));

        TextView tv = new TextView(this);
        tv.setText(strings.resolving);
        tv.setTextColor(colorTextPrimary);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        LinearLayout.LayoutParams tvLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tvLp.leftMargin = dp(12);
        pill.addView(tv, tvLp);

        FrameLayout.LayoutParams pillLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        pill.setVisibility(View.GONE);
        resolvingOverlay = pill;
        frame.addView(pill, pillLp);
        return frame;
    }

    private void showInAppPicker(String noticeBanner) {
        if (!inAppUiBuilt) {
            Window window = getWindow();
            if (window != null) {
                window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
                window.setStatusBarColor(colorBg);
                window.setNavigationBarColor(colorSurface);
            }
            setContentView(buildContentView());
            inAppUiBuilt = true;
            updateTabStyles();
            updateSelectionUi();
            loadFiles(false);
        }
        if (noticeBannerBar != null && noticeBannerText != null) {
            if (!TextUtils.isEmpty(noticeBanner)) {
                noticeBannerText.setText(noticeBanner);
                noticeBannerBar.setVisibility(View.VISIBLE);
            } else {
                noticeBannerBar.setVisibility(View.GONE);
            }
        }
    }

    private View buildContentView() {
        FrameLayout outer = new FrameLayout(this);
        outer.setBackgroundColor(colorBg);

        final LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(colorBg);
        root.setFitsSystemWindows(false);
        root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                v.setPadding(
                        insets.getSystemWindowInsetLeft(),
                        insets.getSystemWindowInsetTop(),
                        insets.getSystemWindowInsetRight(),
                        insets.getSystemWindowInsetBottom());
                return insets;
            }
        });
        outer.addView(root, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // Header bar
        FrameLayout headerContainer = new FrameLayout(this);
        headerContainer.setBackgroundColor(colorBg);
        root.addView(headerContainer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(60)));

        // Normal title row
        titleRow = new LinearLayout(this);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        titleRow.setPadding(dp(8), 0, dp(8), 0);
        headerContainer.addView(titleRow, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        TextView closeBtn = makeIconButton("\u2715");
        closeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setResult(RESULT_CANCELED);
                finish();
            }
        });
        titleRow.addView(closeBtn, new LinearLayout.LayoutParams(dp(44), dp(44)));

        LinearLayout titleCol = new LinearLayout(this);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        titleCol.setPadding(dp(6), 0, dp(6), 0);
        titleRow.addView(titleCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView titleView = new TextView(this);
        titleView.setText(TextUtils.isEmpty(pickerTitle) ? strings.title : pickerTitle);
        titleView.setTextColor(colorTextPrimary);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19f);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setSingleLine(true);
        titleView.setEllipsize(TextUtils.TruncateAt.END);
        titleCol.addView(titleView);

        if (!TextUtils.isEmpty(accountName)) {
            TextView accountView = new TextView(this);
            accountView.setText(accountName);
            accountView.setTextColor(colorTextSecondary);
            accountView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            accountView.setSingleLine(true);
            accountView.setEllipsize(TextUtils.TruncateAt.END);
            titleCol.addView(accountView);
        }

        // Optional shortcut to open stock Google Drive app directly
        if (stockDriveAvailable && !"SELECT_FOLDERS".equals(selectMode)) {
            TextView driveAppBtn = new TextView(this);
            driveAppBtn.setText(strings.driveAppBtn);
            driveAppBtn.setTextColor(colorAccent);
            driveAppBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            driveAppBtn.setTypeface(Typeface.DEFAULT_BOLD);
            driveAppBtn.setSingleLine(true);
            driveAppBtn.setGravity(Gravity.CENTER);
            driveAppBtn.setPadding(dp(10), dp(6), dp(10), dp(6));
            driveAppBtn.setBackground(makePillDrawable(colorSurface, dp(14)));
            driveAppBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    setPreferInApp(false);
                    launchedFromInAppButton = true;
                    launchStockDrivePicker();
                }
            });
            LinearLayout.LayoutParams daLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            daLp.rightMargin = dp(4);
            titleRow.addView(driveAppBtn, daLp);
        }

        TextView searchBtn = makeIconButton("\uD83D\uDD0D");
        searchBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
        searchBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openSearch();
            }
        });
        titleRow.addView(searchBtn, new LinearLayout.LayoutParams(dp(44), dp(44)));

        // Search input row
        searchRow = new LinearLayout(this);
        searchRow.setOrientation(LinearLayout.HORIZONTAL);
        searchRow.setGravity(Gravity.CENTER_VERTICAL);
        searchRow.setPadding(dp(8), 0, dp(8), 0);
        searchRow.setVisibility(View.GONE);
        headerContainer.addView(searchRow, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        TextView searchBack = makeIconButton("\u2190");
        searchBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                closeSearch();
            }
        });
        searchRow.addView(searchBack, new LinearLayout.LayoutParams(dp(44), dp(44)));

        searchInput = new EditText(this);
        searchInput.setHint(strings.searchHint);
        searchInput.setHintTextColor(colorTextSecondary);
        searchInput.setTextColor(colorTextPrimary);
        searchInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        searchInput.setSingleLine(true);
        searchInput.setBackground(null);
        searchInput.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        searchInput.setPadding(dp(8), dp(8), dp(8), dp(8));
        searchInput.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH
                        || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                    performSearch();
                    return true;
                }
                return false;
            }
        });
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                if (searchOpen && TextUtils.isEmpty(s)) {
                    searchQuery = "";
                    loadFiles(false);
                }
            }
        });
        searchRow.addView(searchInput, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView searchGo = makeIconButton("\u21B5");
        searchGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performSearch();
            }
        });
        searchRow.addView(searchGo, new LinearLayout.LayoutParams(dp(44), dp(44)));

        // Horizontally scrollable 4-tab bar (Recent / My Drive / Shared / Starred)
        tabScroll = new HorizontalScrollView(this);
        tabScroll.setHorizontalScrollBarEnabled(false);
        tabScroll.setFillViewport(true);
        tabScroll.setBackgroundColor(colorBg);
        root.addView(tabScroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(46)));

        tabBar = new LinearLayout(this);
        tabBar.setOrientation(LinearLayout.HORIZONTAL);
        tabBar.setBackgroundColor(colorBg);
        tabScroll.addView(tabBar, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));

        String[] tabLabels = new String[] {
            strings.tabRecent,
            strings.tabMyDrive,
            strings.tabShared,
            strings.tabStarred
        };
        tabViews = new TextView[tabLabels.length];
        tabIndicators = new View[tabLabels.length];
        for (int i = 0; i < tabLabels.length; i++) {
            final int tabIdx = i;
            LinearLayout tabItem = new LinearLayout(this);
            tabItem.setOrientation(LinearLayout.VERTICAL);
            tabItem.setGravity(Gravity.CENTER_HORIZONTAL);
            tabItem.setPadding(dp(14), 0, dp(14), 0);
            tabItem.setMinimumWidth(dp(76));
            tabItem.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (activeTab == tabIdx && folderStack.isEmpty()) return;
                    activeTab = tabIdx;
                    folderStack.clear();
                    selected.clear();
                    updateTabStyles();
                    updateBreadcrumb();
                    updateSelectionUi();
                    loadFiles(false);
                }
            });

            TextView tv = new TextView(this);
            tv.setText(tabLabels[i]);
            tv.setGravity(Gravity.CENTER);
            tv.setSingleLine(true);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            tv.setTypeface(Typeface.DEFAULT_BOLD);
            tabViews[i] = tv;
            tabItem.addView(tv, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, 0, 1f));

            View indicator = new View(this);
            tabIndicators[i] = indicator;
            LinearLayout.LayoutParams indLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(3));
            tabItem.addView(indicator, indLp);

            tabBar.addView(tabItem, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        }

        // Divider
        View topDivider = new View(this);
        topDivider.setBackgroundColor(colorDivider);
        root.addView(topDivider, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1));

        // Optional fallback notice banner
        noticeBannerBar = new LinearLayout(this);
        noticeBannerBar.setOrientation(LinearLayout.HORIZONTAL);
        noticeBannerBar.setGravity(Gravity.CENTER_VERTICAL);
        noticeBannerBar.setBackgroundColor(colorBannerBg);
        noticeBannerBar.setPadding(dp(14), dp(8), dp(10), dp(8));
        noticeBannerBar.setVisibility(View.GONE);

        noticeBannerText = new TextView(this);
        noticeBannerText.setTextColor(colorTextPrimary);
        noticeBannerText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        noticeBannerBar.addView(noticeBannerText, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView dismissBanner = makeIconButton("\u2715");
        dismissBanner.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        dismissBanner.setTextColor(colorTextSecondary);
        dismissBanner.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                noticeBannerBar.setVisibility(View.GONE);
            }
        });
        noticeBannerBar.addView(dismissBanner, new LinearLayout.LayoutParams(dp(28), dp(28)));
        root.addView(noticeBannerBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Folder breadcrumb bar
        breadcrumbBar = new LinearLayout(this);
        breadcrumbBar.setOrientation(LinearLayout.HORIZONTAL);
        breadcrumbBar.setGravity(Gravity.CENTER_VERTICAL);
        breadcrumbBar.setBackgroundColor(colorSurface);
        breadcrumbBar.setPadding(dp(12), dp(8), dp(16), dp(8));
        breadcrumbBar.setVisibility(View.GONE);
        breadcrumbBar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!folderStack.isEmpty()) {
                    folderStack.pop();
                    selected.clear();
                    updateBreadcrumb();
                    updateSelectionUi();
                    loadFiles(false);
                }
            }
        });
        breadcrumbText = new TextView(this);
        breadcrumbText.setTextColor(colorAccent);
        breadcrumbText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        breadcrumbText.setTypeface(Typeface.DEFAULT_BOLD);
        breadcrumbText.setSingleLine(true);
        breadcrumbText.setEllipsize(TextUtils.TruncateAt.END);
        breadcrumbBar.addView(breadcrumbText);
        root.addView(breadcrumbBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Body container (List + Loading + Empty/Error)
        FrameLayout body = new FrameLayout(this);
        root.addView(body, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        listView = new ListView(this);
        listView.setDivider(null);
        listView.setDividerHeight(0);
        listView.setClipToPadding(false);
        listView.setPadding(0, dp(4), 0, dp(8));
        adapter = new FileListAdapter();

        // Footer "Load more" button
        LinearLayout footerWrap = new LinearLayout(this);
        footerWrap.setGravity(Gravity.CENTER);
        footerWrap.setPadding(dp(16), dp(12), dp(16), dp(12));
        loadMoreButton = new Button(this);
        loadMoreButton.setText(strings.loadMore);
        loadMoreButton.setAllCaps(false);
        loadMoreButton.setTextColor(colorAccent);
        loadMoreButton.setBackgroundColor(0x00000000);
        loadMoreButton.setVisibility(View.GONE);
        loadMoreButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!loading && !TextUtils.isEmpty(nextPageToken)) {
                    loadFiles(true);
                }
            }
        });
        footerWrap.addView(loadMoreButton);
        listView.addFooterView(footerWrap, null, false);
        listView.setAdapter(adapter);
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (position < 0 || position >= items.size()) return;
                onDriveItemClicked(items.get(position));
            }
        });
        body.addView(listView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        progressBar = new ProgressBar(this);
        tintProgressBar(progressBar);
        body.addView(progressBar, new FrameLayout.LayoutParams(dp(40), dp(40), Gravity.CENTER));

        emptyContainer = new LinearLayout(this);
        emptyContainer.setOrientation(LinearLayout.VERTICAL);
        emptyContainer.setGravity(Gravity.CENTER);
        emptyContainer.setPadding(dp(28), dp(28), dp(28), dp(28));
        emptyContainer.setVisibility(View.GONE);

        emptyText = new TextView(this);
        emptyText.setText(strings.empty);
        emptyText.setTextColor(colorTextSecondary);
        emptyText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        emptyText.setGravity(Gravity.CENTER);
        emptyContainer.addView(emptyText);

        retryButton = new Button(this);
        retryButton.setText(strings.retry);
        retryButton.setAllCaps(false);
        retryButton.setTextColor(colorAccentText);
        retryButton.setBackground(makePillDrawable(colorAccent, dp(20)));
        retryButton.setPadding(dp(22), dp(8), dp(22), dp(8));
        retryButton.setVisibility(View.GONE);
        retryButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadFiles(false);
            }
        });
        LinearLayout.LayoutParams retryLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        retryLp.topMargin = dp(16);
        emptyContainer.addView(retryButton, retryLp);
        body.addView(emptyContainer, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // Bottom bar divider
        View bottomDivider = new View(this);
        bottomDivider.setBackgroundColor(colorDivider);
        root.addView(bottomDivider, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1));

        // Bottom action bar (Cancel / Select)
        LinearLayout bottomBar = new LinearLayout(this);
        bottomBar.setOrientation(LinearLayout.HORIZONTAL);
        bottomBar.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        bottomBar.setBackgroundColor(colorSurface);
        bottomBar.setPadding(dp(16), dp(10), dp(16), dp(10));
        root.addView(bottomBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        Button cancelBtn = new Button(this);
        cancelBtn.setText(strings.cancel);
        cancelBtn.setAllCaps(false);
        cancelBtn.setTextColor(colorAccent);
        cancelBtn.setBackgroundColor(0x00000000);
        cancelBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        cancelBtn.setTypeface(Typeface.DEFAULT_BOLD);
        cancelBtn.setMinWidth(dp(72));
        cancelBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setResult(RESULT_CANCELED);
                finish();
            }
        });
        bottomBar.addView(cancelBtn);

        selectButton = new Button(this);
        selectButton.setText(strings.select);
        selectButton.setAllCaps(false);
        selectButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        selectButton.setTypeface(Typeface.DEFAULT_BOLD);
        selectButton.setMinWidth(dp(84));
        selectButton.setPadding(dp(20), dp(8), dp(20), dp(8));
        selectButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                deliverSelection();
            }
        });
        LinearLayout.LayoutParams selLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(40));
        selLp.leftMargin = dp(8);
        bottomBar.addView(selectButton, selLp);

        // Resolving overlay (reused if user switches to stock Drive from the top-bar button)
        LinearLayout pill = new LinearLayout(this);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setPadding(dp(20), dp(14), dp(22), dp(14));
        pill.setBackground(makePillDrawable(colorSurface, dp(24)));
        pill.setElevation(dp(8));
        ProgressBar pb = new ProgressBar(this);
        tintProgressBar(pb);
        pill.addView(pb, new LinearLayout.LayoutParams(dp(24), dp(24)));
        TextView tv = new TextView(this);
        tv.setText(strings.resolving);
        tv.setTextColor(colorTextPrimary);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        LinearLayout.LayoutParams tvLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tvLp.leftMargin = dp(12);
        pill.addView(tv, tvLp);
        pill.setVisibility(View.GONE);
        resolvingOverlay = pill;
        outer.addView(pill, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));

        return outer;
    }

    private void tintProgressBar(ProgressBar pb) {
        try {
            Drawable d = pb.getIndeterminateDrawable();
            if (d != null) {
                d.mutate().setColorFilter(colorAccent, PorterDuff.Mode.SRC_IN);
            }
        } catch (Throwable ignored) {
        }
    }

    private TextView makeIconButton(String symbol) {
        TextView tv = new TextView(this);
        tv.setText(symbol);
        tv.setTextColor(colorTextPrimary);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
        tv.setGravity(Gravity.CENTER);
        return tv;
    }

    private GradientDrawable makePillDrawable(int color, int radiusPx) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radiusPx);
        return d;
    }

    private void openSearch() {
        searchOpen = true;
        titleRow.setVisibility(View.GONE);
        tabScroll.setVisibility(View.GONE);
        breadcrumbBar.setVisibility(View.GONE);
        searchRow.setVisibility(View.VISIBLE);
        searchInput.requestFocus();
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.showSoftInput(searchInput, InputMethodManager.SHOW_IMPLICIT);
        }
    }

    private void closeSearch() {
        searchOpen = false;
        searchQuery = "";
        searchInput.setText("");
        searchRow.setVisibility(View.GONE);
        titleRow.setVisibility(View.VISIBLE);
        tabScroll.setVisibility(View.VISIBLE);
        updateBreadcrumb();
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(searchInput.getWindowToken(), 0);
        }
        loadFiles(false);
    }

    private void performSearch() {
        searchQuery = searchInput.getText().toString().trim();
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(searchInput.getWindowToken(), 0);
        }
        selected.clear();
        updateSelectionUi();
        loadFiles(false);
    }

    private void updateTabStyles() {
        for (int i = 0; i < tabViews.length; i++) {
            boolean active = (i == activeTab);
            tabViews[i].setTextColor(active ? colorAccent : colorTextSecondary);
            tabIndicators[i].setBackgroundColor(active ? colorAccent : 0x00000000);
        }
    }

    private void updateBreadcrumb() {
        if (searchOpen || folderStack.isEmpty()) {
            breadcrumbBar.setVisibility(View.GONE);
            return;
        }
        FolderEntry top = folderStack.peek();
        breadcrumbText.setText("\u2190  " + top.name);
        breadcrumbBar.setVisibility(View.VISIBLE);
    }

    private void updateSelectionUi() {
        int count = selected.size();
        boolean enabled = count > 0;
        selectButton.setEnabled(enabled);
        selectButton.setText(isMultiselect && count > 0 ? (strings.select + " (" + count + ")") : strings.select);
        selectButton.setTextColor(enabled ? colorAccentText : colorDisabledText);
        selectButton.setBackground(makePillDrawable(enabled ? colorAccent : colorDisabledBg, dp(20)));
    }

    private boolean isItemSelectable(DriveItem item) {
        if ("SELECT_FOLDERS".equals(selectMode)) {
            return item.isFolder;
        }
        if (item.isFolder) {
            return "SELECT_FILES_AND_FOLDERS".equals(selectMode);
        }
        if (allowedMimes == null || allowedMimes.isEmpty()) {
            return true;
        }
        String mime = item.mimeType == null ? "" : item.mimeType.toLowerCase(Locale.ROOT);
        if (allowedMimes.contains(mime)) return true;
        int slash = mime.indexOf('/');
        if (slash > 0) {
            String wildcard = mime.substring(0, slash + 1) + "*";
            if (allowedMimes.contains(wildcard)) return true;
        }
        return false;
    }

    private void onDriveItemClicked(DriveItem item) {
        if (item.isFolder && !"SELECT_FOLDERS".equals(selectMode)) {
            folderStack.push(new FolderEntry(item.id, item.name));
            selected.clear();
            updateBreadcrumb();
            updateSelectionUi();
            loadFiles(false);
            return;
        }
        if (!isItemSelectable(item)) return;
        if (isMultiselect) {
            if (selected.containsKey(item.id)) {
                selected.remove(item.id);
            } else {
                selected.put(item.id, item);
            }
        } else {
            if (selected.containsKey(item.id)) {
                deliverSelection();
                return;
            }
            selected.clear();
            selected.put(item.id, item);
        }
        adapter.notifyDataSetChanged();
        updateSelectionUi();
    }

    private void deliverSelection() {
        if (selected.isEmpty()) return;
        deliverItems(new ArrayList<>(selected.values()));
    }

    private void deliverItems(List<DriveItem> chosen) {
        if (chosen == null || chosen.isEmpty()) return;
        Intent result = new Intent();
        DriveItem first = chosen.get(0);
        result.putExtra(RESULT_TITLE, first.name);
        result.putExtra(RESULT_MIME, first.mimeType);
        result.putExtra(RESULT_ID, first.id);
        if (!TextUtils.isEmpty(first.resourceKey)) {
            result.putExtra(RESULT_KEY, first.resourceKey);
        }
        result.putExtra(RESULT_URL, first.url);
        result.putExtra(RESULT_OWNED, first.ownedByMe);

        if (isMultiselect) {
            ArrayList<String> titles = new ArrayList<>(chosen.size());
            ArrayList<String> mimes = new ArrayList<>(chosen.size());
            ArrayList<String> ids = new ArrayList<>(chosen.size());
            ArrayList<String> keys = new ArrayList<>(chosen.size());
            ArrayList<String> urls = new ArrayList<>(chosen.size());
            boolean[] owned = new boolean[chosen.size()];
            for (int i = 0; i < chosen.size(); i++) {
                DriveItem item = chosen.get(i);
                titles.add(item.name);
                mimes.add(item.mimeType);
                ids.add(item.id);
                keys.add(item.resourceKey == null ? "" : item.resourceKey);
                urls.add(item.url);
                owned[i] = item.ownedByMe;
            }
            result.putStringArrayListExtra(RESULT_TITLE_LIST, titles);
            result.putStringArrayListExtra(RESULT_MIME_LIST, mimes);
            result.putStringArrayListExtra(RESULT_ID_LIST, ids);
            result.putStringArrayListExtra(RESULT_KEY_LIST, keys);
            result.putStringArrayListExtra(RESULT_URL_LIST, urls);
            result.putExtra(RESULT_OWNED_LIST, owned);
        }
        setResult(RESULT_OK, result);
        finish();
    }

    private void loadFiles(final boolean append) {
        final int seq = requestSeq.incrementAndGet();
        final String pageToken = append ? nextPageToken : null;
        final int tab = activeTab;
        final String folderId = folderStack.isEmpty() ? null : folderStack.peek().id;
        final boolean isSearch = searchOpen && !TextUtils.isEmpty(searchQuery);
        final String queryText = searchQuery;

        loading = true;
        if (!append) {
            items.clear();
            nextPageToken = null;
            adapter.notifyDataSetChanged();
            progressBar.setVisibility(View.VISIBLE);
            emptyContainer.setVisibility(View.GONE);
            loadMoreButton.setVisibility(View.GONE);
        } else {
            loadMoreButton.setEnabled(false);
        }

        executor.execute(new Runnable() {
            @Override
            public void run() {
                final FetchResult result = fetchDriveFiles(tab, folderId, isSearch, queryText, pageToken);
                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        if (isFinishing() || isDestroyed() || seq != requestSeq.get()) return;
                        loading = false;
                        progressBar.setVisibility(View.GONE);
                        loadMoreButton.setEnabled(true);

                        if (result.errorMessage != null) {
                            if (!append) {
                                emptyText.setText(result.errorMessage);
                                retryButton.setVisibility(View.VISIBLE);
                                emptyContainer.setVisibility(View.VISIBLE);
                            }
                            loadMoreButton.setVisibility(View.GONE);
                            return;
                        }

                        if (!append) {
                            items.clear();
                        }
                        items.addAll(result.items);
                        nextPageToken = result.nextPageToken;
                        adapter.notifyDataSetChanged();

                        if (items.isEmpty()) {
                            emptyText.setText(strings.empty);
                            retryButton.setVisibility(View.GONE);
                            emptyContainer.setVisibility(View.VISIBLE);
                        } else {
                            emptyContainer.setVisibility(View.GONE);
                        }
                        loadMoreButton.setVisibility(TextUtils.isEmpty(nextPageToken) ? View.GONE : View.VISIBLE);
                    }
                });
            }
        });
    }

    private FetchResult fetchDriveFiles(int tab, String folderId, boolean isSearch, String queryText, String pageToken) {
        String query = buildDriveQuery(tab, folderId, isSearch, queryText);
        String orderBy = buildOrderBy(tab, folderId, isSearch);
        return executeDriveQuery(query, orderBy, pageToken, 50);
    }

    private FetchResult queryDriveByCustom(String query, String orderBy, int pageSize) {
        return executeDriveQuery(query, orderBy, null, pageSize);
    }

    private FetchResult executeDriveQuery(String query, String orderBy, String pageToken, int pageSize) {
        if (TextUtils.isEmpty(accountName)) {
            return new FetchResult(new ArrayList<DriveItem>(), null, strings.noAccount);
        }
        String urlStr;
        try {
            StringBuilder sb = new StringBuilder("https://www.googleapis.com/drive/v3/files?pageSize=");
            sb.append(pageSize);
            sb.append("&supportsAllDrives=true&includeItemsFromAllDrives=true");
            sb.append("&fields=").append(URLEncoder.encode(
                    "nextPageToken,files(id,name,mimeType,webViewLink,resourceKey,ownedByMe,modifiedTime,viewedByMeTime,size,md5Checksum,shortcutDetails(targetId,targetMimeType,targetResourceKey))",
                    "UTF-8"));
            sb.append("&q=").append(URLEncoder.encode(query, "UTF-8"));
            if (!TextUtils.isEmpty(orderBy)) {
                sb.append("&orderBy=").append(URLEncoder.encode(orderBy, "UTF-8"));
            }
            if (!TextUtils.isEmpty(pageToken)) {
                sb.append("&pageToken=").append(URLEncoder.encode(pageToken, "UTF-8"));
            }
            urlStr = sb.toString();
        } catch (Throwable t) {
            return new FetchResult(new ArrayList<DriveItem>(), null, strings.loadFailed);
        }

        Account account = new Account(accountName, ACCOUNT_TYPE);
        AccountManager am = AccountManager.get(this);
        String lastError = strings.loadFailed;

        for (String scope : DRIVE_SCOPES) {
            String token = acquireToken(am, account, scope);
            if (TextUtils.isEmpty(token)) continue;

            for (int attempt = 0; attempt < 2; attempt++) {
                HttpURLConnection conn = null;
                try {
                    conn = (HttpURLConnection) new URL(urlStr).openConnection();
                    conn.setRequestMethod("GET");
                    conn.setConnectTimeout(15000);
                    conn.setReadTimeout(20000);
                    conn.setRequestProperty("Authorization", "Bearer " + token);
                    conn.setRequestProperty("Accept", "application/json");
                    int code = conn.getResponseCode();
                    if (code == 200) {
                        String body = readStream(conn.getInputStream());
                        return parseDriveResponse(body);
                    }
                    String errBody = readStream(conn.getErrorStream());
                    Log.w(LOG_TAG, "Drive API HTTP " + code + " (scope=" + scope + "): " + errBody);
                    lastError = strings.loadFailed + " (HTTP " + code + ")";
                    if (code == 401 && attempt == 0) {
                        am.invalidateAuthToken(ACCOUNT_TYPE, token);
                        token = acquireToken(am, account, scope);
                        if (TextUtils.isEmpty(token)) break;
                        continue;
                    }
                    if (code == 403) {
                        break; // Try next scope
                    }
                    return new FetchResult(new ArrayList<DriveItem>(), null, lastError);
                } catch (Throwable t) {
                    Log.w(LOG_TAG, "Drive API request failed", t);
                    lastError = strings.loadFailed;
                    break;
                } finally {
                    if (conn != null) conn.disconnect();
                }
            }
        }
        return new FetchResult(new ArrayList<DriveItem>(), null, lastError);
    }

    private String acquireToken(AccountManager am, Account account, String scope) {
        try {
            Bundle bundle = am.getAuthToken(account, scope, null, this, null, null)
                    .getResult(20L, TimeUnit.SECONDS);
            return bundle == null ? null : bundle.getString(AccountManager.KEY_AUTHTOKEN);
        } catch (Throwable t) {
            Log.w(LOG_TAG, "getAuthToken failed for scope " + scope + ": " + t.getMessage());
            return null;
        }
    }

    private String buildDriveQuery(int tab, String folderId, boolean isSearch, String queryText) {
        StringBuilder q = new StringBuilder("trashed = false");
        if (isSearch) {
            q.append(" and name contains '").append(escapeDriveQuery(queryText)).append("'");
        } else if (!TextUtils.isEmpty(folderId)) {
            String escapedId = folderId.replace("'", "");
            q.append(" and '").append(escapedId).append("' in parents");
        } else if (tab == TAB_RECENT) {
            q.append(" and mimeType != '").append(FOLDER_MIME).append("'");
        } else if (tab == TAB_MY_DRIVE) {
            q.append(" and 'root' in parents");
        } else if (tab == TAB_SHARED) {
            q.append(" and sharedWithMe = true");
        } else if (tab == TAB_STARRED) {
            q.append(" and starred = true");
        }
        if (ownedOnly && tab != TAB_SHARED) {
            q.append(" and 'me' in owners");
        }
        return q.toString();
    }

    private String buildOrderBy(int tab, String folderId, boolean isSearch) {
        if (isSearch) return "modifiedTime desc";
        if (!TextUtils.isEmpty(folderId)) return "folder,modifiedTime desc";
        if (tab == TAB_RECENT) return "viewedByMeTime desc,modifiedTime desc";
        if (tab == TAB_MY_DRIVE) return "folder,modifiedTime desc";
        if (tab == TAB_SHARED) return "sharedWithMeTime desc,modifiedTime desc";
        if (tab == TAB_STARRED) return "folder,viewedByMeTime desc,modifiedTime desc";
        return "modifiedTime desc";
    }

    private FetchResult parseDriveResponse(String jsonBody) {
        try {
            JSONObject root = new JSONObject(jsonBody);
            String nextToken = root.optString("nextPageToken", "");
            if (nextToken.isEmpty()) nextToken = null;
            JSONArray files = root.optJSONArray("files");
            List<DriveItem> out = new ArrayList<>();
            if (files != null) {
                for (int i = 0; i < files.length(); i++) {
                    JSONObject f = files.optJSONObject(i);
                    if (f == null) continue;
                    String id = f.optString("id", "");
                    String name = f.optString("name", "");
                    String mime = f.optString("mimeType", "application/octet-stream");
                    String key = f.optString("resourceKey", "");
                    String link = f.optString("webViewLink", "");
                    boolean owned = f.optBoolean("ownedByMe", false);
                    String modTime = f.optString("modifiedTime", "");
                    String viewTime = f.optString("viewedByMeTime", "");
                    String md5 = f.optString("md5Checksum", "");
                    long size = 0L;
                    String sizeStr = f.optString("size", "");
                    if (!sizeStr.isEmpty()) {
                        try {
                            size = Long.parseLong(sizeStr);
                        } catch (NumberFormatException ignored) {
                        }
                    }

                    if (SHORTCUT_MIME.equals(mime)) {
                        JSONObject sc = f.optJSONObject("shortcutDetails");
                        if (sc != null) {
                            String targetId = sc.optString("targetId", "");
                            String targetMime = sc.optString("targetMimeType", "");
                            String targetKey = sc.optString("targetResourceKey", "");
                            if (!targetId.isEmpty()) id = targetId;
                            if (!targetMime.isEmpty()) mime = targetMime;
                            if (!targetKey.isEmpty()) key = targetKey;
                        }
                    }
                    if (id.isEmpty() || name.isEmpty()) continue;
                    if (link.isEmpty()) {
                        link = fallbackUrl(id, mime);
                    }
                    out.add(new DriveItem(id, name, mime, link, key, owned, modTime, viewTime, size, md5));
                }
            }
            return new FetchResult(out, nextToken, null);
        } catch (Throwable t) {
            Log.w(LOG_TAG, "Failed to parse Drive JSON", t);
            return new FetchResult(new ArrayList<DriveItem>(), null, strings.loadFailed);
        }
    }

    private static String fallbackUrl(String id, String mime) {
        if ("application/vnd.google-apps.document".equals(mime)) {
            return "https://docs.google.com/document/d/" + id + "/edit";
        }
        if ("application/vnd.google-apps.spreadsheet".equals(mime)) {
            return "https://docs.google.com/spreadsheets/d/" + id + "/edit";
        }
        if ("application/vnd.google-apps.presentation".equals(mime)) {
            return "https://docs.google.com/presentation/d/" + id + "/edit";
        }
        if (FOLDER_MIME.equals(mime)) {
            return "https://drive.google.com/drive/folders/" + id;
        }
        return "https://drive.google.com/file/d/" + id + "/view";
    }

    private static String readStream(InputStream in) throws IOException {
        if (in == null) return "";
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) != -1) {
                baos.write(buf, 0, n);
            }
            return new String(baos.toByteArray(), StandardCharsets.UTF_8);
        } finally {
            try {
                in.close();
            } catch (IOException ignored) {
            }
        }
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics()));
    }

    private String formatDate(String iso) {
        if (TextUtils.isEmpty(iso) || iso.length() < 10) return "";
        try {
            if (iso.length() >= 19) {
                SimpleDateFormat parser = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US);
                parser.setTimeZone(TimeZone.getTimeZone("UTC"));
                Date parsed = parser.parse(iso.substring(0, 19));
                if (parsed != null && localeDateFormat != null) {
                    return localeDateFormat.format(parsed);
                }
            }
        } catch (Throwable ignored) {
        }
        return iso.substring(0, 10);
    }

    private String formatSize(long bytes) {
        if (bytes <= 0L) return "";
        try {
            return Formatter.formatShortFileSize(this, bytes);
        } catch (Throwable t) {
            if (bytes < 1024L) return bytes + " B";
            if (bytes < 1024L * 1024L) return String.format(Locale.US, "%.1f KB", bytes / 1024.0);
            if (bytes < 1024L * 1024L * 1024L) return String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0));
            return String.format(Locale.US, "%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0));
        }
    }

    private static int badgeColorForMime(String mime) {
        if (FOLDER_MIME.equals(mime)) return 0xFF5F6368;
        if ("application/vnd.google-apps.document".equals(mime)) return 0xFF4285F4;
        if ("application/vnd.google-apps.spreadsheet".equals(mime)) return 0xFF0F9D58;
        if ("application/vnd.google-apps.presentation".equals(mime)) return 0xFFF4B400;
        if ("application/pdf".equals(mime)) return 0xFFDB4437;
        if (mime != null && mime.startsWith("image/")) return 0xFFE91E63;
        if (mime != null && mime.startsWith("video/")) return 0xFF9C27B0;
        if (mime != null && mime.startsWith("audio/")) return 0xFFFF7043;
        if (mime != null && (mime.contains("zip") || mime.contains("compressed") || mime.contains("7z"))) {
            return 0xFF607D8B;
        }
        return 0xFF1A73E8;
    }

    private static String badgeLabelForMime(String mime) {
        if (FOLDER_MIME.equals(mime)) return "\uD83D\uDCC1";
        if ("application/vnd.google-apps.document".equals(mime)) return "DOC";
        if ("application/vnd.google-apps.spreadsheet".equals(mime)) return "XLS";
        if ("application/vnd.google-apps.presentation".equals(mime)) return "PPT";
        if ("application/pdf".equals(mime)) return "PDF";
        if (mime != null && mime.startsWith("image/")) return "IMG";
        if (mime != null && mime.startsWith("video/")) return "VID";
        if (mime != null && mime.startsWith("audio/")) return "AUD";
        if (mime != null && (mime.contains("zip") || mime.contains("compressed") || mime.contains("7z"))) {
            return "ZIP";
        }
        return "FILE";
    }

    private final class FileListAdapter extends BaseAdapter {
        @Override public int getCount() { return items.size(); }
        @Override public DriveItem getItem(int position) { return items.get(position); }
        @Override public long getItemId(int position) { return position; }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            RowHolder holder;
            if (convertView == null) {
                LinearLayout row = new LinearLayout(DriveFilePickerActivity.this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(16), dp(10), dp(16), dp(10));
                row.setLayoutParams(new AbsListView.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

                TextView badge = new TextView(DriveFilePickerActivity.this);
                badge.setGravity(Gravity.CENTER);
                badge.setTextColor(0xFFFFFFFF);
                badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
                badge.setTypeface(Typeface.DEFAULT_BOLD);
                row.addView(badge, new LinearLayout.LayoutParams(dp(36), dp(36)));

                LinearLayout textCol = new LinearLayout(DriveFilePickerActivity.this);
                textCol.setOrientation(LinearLayout.VERTICAL);
                textCol.setPadding(dp(14), 0, dp(8), 0);
                row.addView(textCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                TextView title = new TextView(DriveFilePickerActivity.this);
                title.setTextColor(colorTextPrimary);
                title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
                title.setSingleLine(true);
                title.setEllipsize(TextUtils.TruncateAt.END);
                textCol.addView(title);

                TextView subtitle = new TextView(DriveFilePickerActivity.this);
                subtitle.setTextColor(colorTextSecondary);
                subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
                subtitle.setSingleLine(true);
                subtitle.setEllipsize(TextUtils.TruncateAt.END);
                LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                subLp.topMargin = dp(2);
                textCol.addView(subtitle, subLp);

                TextView trailing = new TextView(DriveFilePickerActivity.this);
                trailing.setGravity(Gravity.CENTER);
                trailing.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
                trailing.setTypeface(Typeface.DEFAULT_BOLD);
                row.addView(trailing, new LinearLayout.LayoutParams(dp(28), dp(28)));

                holder = new RowHolder(row, badge, title, subtitle, trailing);
                row.setTag(holder);
                convertView = row;
            } else {
                holder = (RowHolder) convertView.getTag();
            }

            DriveItem item = getItem(position);
            boolean isSelected = selected.containsKey(item.id);
            boolean browsableFolder = item.isFolder && !"SELECT_FOLDERS".equals(selectMode);
            boolean selectable = isItemSelectable(item);

            holder.row.setBackgroundColor(isSelected ? colorSelectedRow : 0x00000000);
            holder.row.setAlpha((browsableFolder || selectable) ? 1.0f : 0.42f);

            holder.badge.setText(badgeLabelForMime(item.mimeType));
            holder.badge.setBackground(makePillDrawable(badgeColorForMime(item.mimeType), dp(8)));
            holder.title.setText(item.name);

            StringBuilder sub = new StringBuilder();
            if (item.isFolder) {
                sub.append(strings.folder);
                String d = formatDate(item.modifiedTime);
                if (!d.isEmpty()) sub.append(" \u00B7 ").append(strings.modifiedPrefix).append(d);
            } else {
                String d = activeTab == TAB_RECENT && !TextUtils.isEmpty(item.viewedTime)
                        ? strings.openedPrefix + formatDate(item.viewedTime)
                        : (!TextUtils.isEmpty(item.modifiedTime) ? strings.modifiedPrefix + formatDate(item.modifiedTime) : "");
                if (!d.isEmpty()) sub.append(d);
                String sz = formatSize(item.sizeBytes);
                if (!sz.isEmpty()) {
                    if (sub.length() > 0) sub.append(" \u00B7 ");
                    sub.append(sz);
                }
            }
            holder.subtitle.setText(sub.toString());

            if (isSelected) {
                holder.trailing.setText("\u2713");
                holder.trailing.setTextColor(colorAccent);
            } else if (browsableFolder) {
                holder.trailing.setText("\u203A");
                holder.trailing.setTextColor(colorTextSecondary);
            } else {
                holder.trailing.setText("");
            }
            return convertView;
        }
    }

    private static final class RowHolder {
        final LinearLayout row;
        final TextView badge;
        final TextView title;
        final TextView subtitle;
        final TextView trailing;

        RowHolder(LinearLayout row, TextView badge, TextView title, TextView subtitle, TextView trailing) {
            this.row = row;
            this.badge = badge;
            this.title = title;
            this.subtitle = subtitle;
            this.trailing = trailing;
        }
    }
}
