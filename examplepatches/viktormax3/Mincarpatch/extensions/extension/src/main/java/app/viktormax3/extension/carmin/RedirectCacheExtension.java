package app.viktormax3.extension.carmin;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ProviderInfo;
import android.content.pm.Signature;
import android.content.res.Configuration;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Insets;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.Base64;
import android.util.TypedValue;
import android.view.DisplayCutout;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.GZIPInputStream;

@SuppressWarnings("unused")
public final class RedirectCacheExtension {

    private static final String TARGET_SUBFOLDER = "Carmin";
    private static final String PREFS_NAME = "carmin_patch_exports";
    private static final String SETTINGS_PREFS_NAME = "carmin_patch_settings";
    private static final String PREF_HIDE_BANNER_ADS = "hide_banner_ads";
    private static final String PREF_DISABLE_FULLSCREEN_ADS = "disable_fullscreen_ads";
    private static final String PREF_SKIP_CONSENT_DIALOG = "skip_consent_dialog";
    private static final String PREF_ENABLE_LONG_PRESS_MENU = "enable_long_press_menu";
    private static final String PREF_UNLOCK_PRO_SETTINGS = "unlock_pro_settings";
    private static final String SETTINGS_ACTIVITY_CLASS = "com.min.car.activity.SettingsActivity";
    private static final String SETTINGS_ENTRY_TAG = "carmin_patch_settings_entry";
    private static final int PATCH_MENU_ITEM_ID = 0x50415443;
    private static final String SHARED_SUBFOLDER = "shared_docs";
    private static final String CARMIN_PACKAGE_NAME = "com.min.car";
    private static final String CARMIN_PLAY_SIGNATURE_B64 =
        "MIIFhzCCA2+gAwIBAgIVAL7SDUaNvNi/ARUvgq5wztWvahFzMA0GCSqGSIb3DQEBCwUAMHQxCzAJBgNV"
            + "BAYTAlVTMRMwEQYDVQQIEwpDYWxpZm9ybmlhMRYwFAYDVQQHEw1Nb3VudGFpbiBWaWV3MRQwEgYD"
            + "VQQKEwtHb29nbGUgSW5jLjEQMA4GA1UECxMHQW5kcm9pZDEQMA4GA1UEAxMHQW5kcm9pZDAeFw0x"
            + "OTA0MjExNTIwMzhaFw00OTA0MjExNTIwMzhaMHQxCzAJBgNVBAYTAlVTMRMwEQYDVQQIEwpDYWxp"
            + "Zm9ybmlhMRYwFAYDVQQHEw1Nb3VudGFpbiBWaWV3MRQwEgYDVQQKEwtHb29nbGUgSW5jLjEQMA4G"
            + "A1UECxMHQW5kcm9pZDEQMA4GA1UEAxMHQW5kcm9pZDCCAiIwDQYJKoZIhvcNAQEBBQADggIPADCC"
            + "AgoCggIBAONMcXfh2U1Eaj8v2GRwFuOAaRXMEBHKmQBAZzU5eIzKVeGwVNHbcacbtBob8nF4O3sp"
            + "lUVFULYuGw2839ITHjepVSP80dHJ7969viZnd+U8SHfHzpcttqmvjlMNK0IJWyfd3MLxoSBhFK3E"
            + "6uwz1cBA6ERj2QgpVNQ0KW/Y1+9Oe2S+p/OHLblEdfb4mC1OLYcCqD+wZtpSd9EvMO9Tup4BJM6"
            + "w/SOuZyY/tyiqkQDG+guiHF73WzfL+igOShYab3eaj3+TkNQ1uHrhyIQeyaQMvULRv9uI1WomLN0"
            + "pwUGB9SCXZ2/038PeTN9NzVJk4Mi7jads0nX38pfyqIYxGqJ7LxWuJcSjf2gpNwDR4pT7Dv5CGqY"
            + "sRuXPUZ3ovMXjCpPpfHGpXaqnaI2rDzHu5sx6fl4KK2NljaL1TGMchp8OLGicUTx/x1wY3EZdOVW"
            + "yOi6uf3glMoNPh759wQ9R5bi8p3Awafhl+8CHlWhXo3zf2VGLt2OfUnOWu5ZSGiw31lS78yVO+mx"
            + "DuDl8nCfk+Gj/OkFV5fi2fl8MxGuLSsMdMhh8oOeadhtp91nWsuIkhsFYcrBaXp05zz2PDfLeFwY"
            + "02vIfKu2rr94dG/JEW/wNwj0tT2h8yKdWfPz9rGWmQ5SD55JE5hGy+sDgXcZzIxRUNPLS4DYcNQm"
            + "MyHQXrQLrAgMBAAGjEDAOMAwGA1UdEwQFMAMBAf8wDQYJKoZIhvcNAQELBQADggIBABJPaiOzO5Wh"
            + "+NbZmyXnyH74MrJM9/sPvUi03fIlNX6JMJbm6CylGgjrQyi2r0aCHtsIxd4kXJqrP7Mh6Em1OGSj"
            + "1sRMwJmDPdXfj8n8dRHqjU7+gf0d0qM9SYs4S4VEy0SQRzL9A7iHibXxMMlCnfcpoeAnRA1TSaFo"
            + "l2PC6FrBGfqVqkNaVrbPgzesQ/nyDuNjSc83+UwNBJ/EcSTOu7ZeOKj2sIdQXDnQjdOYkfSDnKlY"
            + "NVKCUMZ6+Jpoh9Wt/UlquLEmxYTAM5JKROYqe/H4dMX1XIsBzByTQHsonV2lmLc3Iy1mCDAl8/MY"
            + "qivbLoyEkAo4KkuxVSAROpnaJZJKL6kYC0UV1EKr/wlA6A8Gb5Pg4bGxufvj+ygIDk6uj/NBEPhqG"
            + "CAgg2hr6XusCbgawexjELMokSPvtp4vR+5INRk8xTZNltAO5t/Vs1o8JjSCcpjeJR0wVTwfyYNqu"
            + "FR2cgwMHR3aBlaoa9PcjwXZDAD1lzkZnUgt0XStY2NrJYfmxmvaBKNtOZ66EHI9YlWAWshpGFDCJ"
            + "QzTCUtYx2ZPaKhEXTGwKNXGnrImJggnKZgnUiE4ZdhwVe9bSJ8i2blhfOXQvyZ40bS2yP5KSRs6i"
            + "GHtx2x4e4eGrtihVvyY4BESZIeuZ9oe0/PIONNrAEqsCWV2rK0pdCYyQFvlI/FL";
    private static final int MAX_FILENAME_BASE_LENGTH = 120;
    private static final Pattern NUMERIC_ENTITY_PATTERN = Pattern.compile("&#(x?[0-9a-fA-F]+);");
    private static final ExecutorService EXPORT_EXECUTOR = Executors.newSingleThreadExecutor();
    private static final ConcurrentHashMap<String, String> DOCUMENT_NAMES = new ConcurrentHashMap<>();
    private static volatile Signature spoofedSignature;
    private static volatile Context cachedAppContext;
    private static volatile WeakReference<Activity> currentActivityRef = new WeakReference<>(null);
    private static volatile Method cachedBannerLoadMethod;
    private static volatile Method cachedInterstitialLoadMethod;
    private static volatile Method cachedInterstitialShowMethod;
    private static volatile Method cachedConsentRequestMethod;
    private static volatile Method cachedFileProviderGetUriMethod;

    public static String DOC_FIELD_SPEC = "__DOC_FIELD_SPEC__";
    public static String DEFAULT_FEATURE_FLAGS = "__DEFAULT_FLAGS__";

    private RedirectCacheExtension() {
    }

    private static void rememberContext(Context context) {
        if (context == null || cachedAppContext != null) {
            return;
        }
        Context app = context.getApplicationContext();
        if (app == null) {
            return;
        }
        cachedAppContext = app;
        if (app instanceof Application) {
            ((Application) app).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override public void onActivityCreated(Activity a, Bundle b) { currentActivityRef = new WeakReference<>(a); }
                @Override public void onActivityStarted(Activity a) { currentActivityRef = new WeakReference<>(a); }
                @Override public void onActivityResumed(Activity a) { currentActivityRef = new WeakReference<>(a); }
                @Override public void onActivityPaused(Activity a) {}
                @Override public void onActivityStopped(Activity a) {}
                @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
                @Override public void onActivityDestroyed(Activity a) {}
            });
        }
    }

    private static boolean getFeatureFlag(Context context, String key, int defaultIndex) {
        rememberContext(context);
        Context ctx = context != null ? context : cachedAppContext;
        boolean fallback = parseDefaultFlag(defaultIndex);
        if (ctx == null) {
            return fallback;
        }
        SharedPreferences prefs = ctx.getSharedPreferences(SETTINGS_PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getBoolean(key, fallback);
    }

    private static boolean parseDefaultFlag(int index) {
        String spec = DEFAULT_FEATURE_FLAGS;
        if (spec == null || spec.startsWith("__")) {
            return true;
        }
        String[] parts = spec.split("\\|");
        if (index >= 0 && index < parts.length) {
            return "1".equals(parts[index]);
        }
        return true;
    }

    private static boolean isSpanishLocale() {
        return "es".equalsIgnoreCase(Locale.getDefault().getLanguage());
    }

    public static void loadBannerAd(View adView, Object adRequest) {
        if (adView == null) {
            return;
        }
        if (getFeatureFlag(adView.getContext(), PREF_HIDE_BANNER_ADS, 0)) {
            adView.setVisibility(View.GONE);
            if (adView.getParent() instanceof View) {
                ((View) adView.getParent()).setVisibility(View.GONE);
            }
            return;
        }
        if (adRequest == null) {
            return;
        }
        try {
            Method method = cachedBannerLoadMethod;
            if (method == null) {
                for (Method candidate : adView.getClass().getMethods()) {
                    Class<?>[] params = candidate.getParameterTypes();
                    if (candidate.getReturnType() == void.class
                        && params.length == 1
                        && params[0].getName().equals("com.google.android.gms.ads.AdRequest")) {
                        method = candidate;
                        cachedBannerLoadMethod = candidate;
                        break;
                    }
                }
            }
            if (method != null) {
                method.invoke(adView, adRequest);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void loadInterstitialAd(
        Context context,
        String adUnitId,
        Object adRequest,
        Object loadCallback
    ) {
        if (getFeatureFlag(context, PREF_DISABLE_FULLSCREEN_ADS, 1)) {
            return;
        }
        if (context == null || adRequest == null || loadCallback == null) {
            return;
        }
        try {
            Method method = cachedInterstitialLoadMethod;
            if (method == null) {
                Class<?> adClass = Class.forName("com.google.android.gms.ads.interstitial.InterstitialAd");
                for (Method candidate : adClass.getMethods()) {
                    Class<?>[] params = candidate.getParameterTypes();
                    if (candidate.getReturnType() == void.class
                        && params.length == 4
                        && params[0] == Context.class
                        && params[1] == String.class
                        && params[2].getName().endsWith("AdRequest")
                        && params[3].getName().endsWith("InterstitialAdLoadCallback")) {
                        method = candidate;
                        cachedInterstitialLoadMethod = candidate;
                        break;
                    }
                }
            }
            if (method != null) {
                method.invoke(null, context, adUnitId, adRequest, loadCallback);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void showInterstitialAd(Object interstitialAd, Activity activity) {
        if (interstitialAd == null || activity == null) {
            return;
        }
        if (getFeatureFlag(activity, PREF_DISABLE_FULLSCREEN_ADS, 1)) {
            return;
        }
        try {
            Method method = cachedInterstitialShowMethod;
            if (method == null) {
                for (Method candidate : interstitialAd.getClass().getMethods()) {
                    Class<?>[] params = candidate.getParameterTypes();
                    if (candidate.getReturnType() == void.class
                        && params.length == 1
                        && params[0] == Activity.class) {
                        method = candidate;
                        cachedInterstitialShowMethod = candidate;
                        break;
                    }
                }
            }
            if (method != null) {
                method.invoke(interstitialAd, activity);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void requestConsentInfoUpdate(
        Object consentInfo,
        Activity activity,
        Object params,
        Object successListener,
        Object failureListener
    ) {
        if (consentInfo == null || activity == null) {
            return;
        }
        if (getFeatureFlag(activity, PREF_SKIP_CONSENT_DIALOG, 2)
            && invokeConsentFailureCallback(failureListener)) {
            return;
        }
        try {
            Method method = cachedConsentRequestMethod;
            if (method == null) {
                for (Method candidate : consentInfo.getClass().getMethods()) {
                    Class<?>[] paramTypes = candidate.getParameterTypes();
                    if (candidate.getReturnType() == void.class
                        && paramTypes.length == 4
                        && Activity.class.isAssignableFrom(paramTypes[0])
                        && paramTypes[1].getName().endsWith("ConsentRequestParameters")) {
                        method = candidate;
                        cachedConsentRequestMethod = candidate;
                        break;
                    }
                }
            }
            if (method != null) {
                method.invoke(consentInfo, activity, params, successListener, failureListener);
            }
        } catch (Throwable ignored) {
        }
    }

    private static boolean invokeConsentFailureCallback(Object failureListener) {
        if (failureListener == null) {
            return false;
        }
        try {
            Class<?> formErrorClass = Class.forName("com.google.android.ump.FormError");
            Object formError = formErrorClass
                .getConstructor(int.class, String.class)
                .newInstance(0, "Consent skipped");
            Method targetMethod = null;
            for (Method candidate : failureListener.getClass().getMethods()) {
                Class<?>[] paramTypes = candidate.getParameterTypes();
                if (candidate.getReturnType() == void.class
                    && paramTypes.length == 1
                    && paramTypes[0] == formErrorClass) {
                    candidate.setAccessible(true);
                    targetMethod = candidate;
                    break;
                }
            }
            if (targetMethod == null) {
                return false;
            }
            final Method callback = targetMethod;
            new Handler(Looper.getMainLooper()).post(() -> {
                try {
                    callback.invoke(failureListener, formError);
                } catch (Throwable ignored) {
                }
            });
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void bindDocumentRow(
        View rowView,
        View.OnClickListener clickListener,
        Object documentDto
    ) {
        if (rowView == null) {
            return;
        }
        if (clickListener != null) {
            rowView.setOnClickListener(clickListener);
        }
        Context context = rowView.getContext();
        rememberContext(context);
        if (documentDto == null) {
            rowView.setOnLongClickListener(null);
            return;
        }
        rowView.setOnLongClickListener(v -> {
            if (!getFeatureFlag(v.getContext(), PREF_ENABLE_LONG_PRESS_MENU, 3)) {
                return false;
            }
            showDocumentQuickMenu(v.getContext(), documentDto);
            return true;
        });
    }

    private static void showDocumentQuickMenu(Context viewContext, Object documentDto) {
        String[] doc = extractDocumentFields(documentDto);
        if (doc == null) {
            return;
        }
        String docId = doc[0];
        String docName = doc[1];
        String docExt = doc[2];
        String docUrl = doc[3];

        String displayTitle = !docName.isEmpty() ? unescapeHtmlEntities(docName).trim() : docId;
        boolean isVideo = "video".equalsIgnoreCase(docExt);
        boolean es = isSpanishLocale();

        Context uiContext = resolveUiContext(viewContext);
        String[] items = es
            ? new String[] { "Compartir", "Abrir con..." }
            : new String[] { "Share", "Open with..." };

        new AlertDialog.Builder(uiContext)
            .setTitle(displayTitle)
            .setItems(items, (dialog, which) -> {
                boolean openExternal = (which == 1);
                if (isVideo) {
                    handleVideoAction(uiContext, displayTitle, docUrl, openExternal);
                } else {
                    handleFileAction(uiContext, docId, displayTitle, docExt, docUrl, openExternal);
                }
            })
            .show();
    }

    private static Context resolveUiContext(Context context) {
        Context current = context;
        while (current instanceof ContextWrapper) {
            if (current instanceof Activity) {
                return current;
            }
            current = ((ContextWrapper) current).getBaseContext();
        }
        return context;
    }

    private static String[] extractDocumentFields(Object documentDto) {
        String spec = DOC_FIELD_SPEC;
        if (spec == null || spec.startsWith("__")) {
            return null;
        }
        String[] names = spec.split("\\|");
        if (names.length < 4) {
            return null;
        }
        try {
            Class<?> cls = documentDto.getClass();
            String id = readStringField(cls, documentDto, names[0]);
            String name = readStringField(cls, documentDto, names[1]);
            String ext = readStringField(cls, documentDto, names[2]);
            String url = readStringField(cls, documentDto, names[3]);
            if (id.isEmpty() && url.isEmpty()) {
                return null;
            }
            return new String[] { id, name, ext, url };
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String readStringField(Class<?> cls, Object instance, String fieldName)
        throws Exception {
        Field field = cls.getDeclaredField(fieldName);
        field.setAccessible(true);
        Object val = field.get(instance);
        return val instanceof String ? (String) val : "";
    }

    private static void handleVideoAction(
        Context context,
        String title,
        String rawUrlOrId,
        boolean openExternal
    ) {
        if (rawUrlOrId == null || rawUrlOrId.trim().isEmpty()) {
            return;
        }
        String trimmed = rawUrlOrId.trim();
        String videoUrl = (trimmed.startsWith("http://") || trimmed.startsWith("https://"))
            ? trimmed
            : "https://www.youtube.com/watch?v=" + trimmed;

        boolean es = isSpanishLocale();
        try {
            if (openExternal) {
                Intent viewIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(videoUrl));
                viewIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(
                    Intent.createChooser(viewIntent, es ? "Abrir video con..." : "Open video with...")
                );
            } else {
                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("text/plain");
                shareIntent.putExtra(Intent.EXTRA_SUBJECT, title);
                shareIntent.putExtra(Intent.EXTRA_TEXT, title + "\n" + videoUrl);
                shareIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(
                    Intent.createChooser(shareIntent, es ? "Compartir video" : "Share video")
                );
            }
        } catch (Throwable ignored) {
        }
    }

    private static void handleFileAction(
        Context context,
        String docId,
        String docName,
        String docExt,
        String docUrl,
        boolean openExternal
    ) {
        if (docId.isEmpty() || docExt.isEmpty()) {
            return;
        }
        registerDocumentName(docId, docName);

        File cacheDir = getCustomCacheDir(context);
        File cachedFile = new File(cacheDir, docId + "." + docExt);
        boolean alreadyCached = cachedFile.exists() && cachedFile.isFile() && cachedFile.length() > 0L;
        boolean es = isSpanishLocale();
        Handler mainHandler = new Handler(Looper.getMainLooper());

        if (!alreadyCached) {
            if (docUrl == null || docUrl.trim().isEmpty()) {
                Toast.makeText(
                    context,
                    es ? "No hay enlace de descarga disponible" : "Download URL unavailable",
                    Toast.LENGTH_SHORT
                ).show();
                return;
            }
            Toast.makeText(
                context,
                es ? "Descargando archivo..." : "Downloading file...",
                Toast.LENGTH_SHORT
            ).show();
        }

        final Context appContext = context.getApplicationContext();
        EXPORT_EXECUTOR.execute(() -> {
            try {
                if (!cachedFile.exists() || cachedFile.length() <= 0L) {
                    downloadToFile(docUrl, cachedFile);
                }
                if (!cachedFile.exists() || cachedFile.length() <= 0L) {
                    mainHandler.post(() -> Toast.makeText(
                        context,
                        es ? "Error al descargar el archivo" : "Failed to download file",
                        Toast.LENGTH_SHORT
                    ).show());
                    return;
                }

                exportFile(appContext, cachedFile);
                File shareFile = prepareShareableFile(appContext, cachedFile, docId, docName, docExt);
                Uri uri = resolveShareUri(appContext, shareFile, cachedFile);
                String mime = resolveMimeType(shareFile.getName());

                if (uri == null) {
                    mainHandler.post(() -> Toast.makeText(
                        context,
                        es ? "No se pudo preparar el archivo" : "Unable to prepare file",
                        Toast.LENGTH_SHORT
                    ).show());
                    return;
                }

                mainHandler.post(() -> launchFileIntent(context, uri, mime, shareFile.getName(), openExternal));
            } catch (Throwable ignored) {
                mainHandler.post(() -> Toast.makeText(
                    context,
                    es ? "Error al preparar el archivo" : "Failed to prepare file",
                    Toast.LENGTH_SHORT
                ).show());
            }
        });
    }

    private static void downloadToFile(String urlString, File targetFile) throws Exception {
        File parent = targetFile.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        File tempFile = new File(parent, targetFile.getName() + ".part");
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlString);
            conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(30000);
            conn.setInstanceFollowRedirects(true);
            conn.connect();
            if (conn.getResponseCode() < 200 || conn.getResponseCode() >= 400) {
                throw new IllegalStateException("HTTP " + conn.getResponseCode());
            }
            try (InputStream in = conn.getInputStream(); OutputStream out = new FileOutputStream(tempFile)) {
                copyStream(in, out);
            }
            if (targetFile.exists()) {
                targetFile.delete();
            }
            if (!tempFile.renameTo(targetFile)) {
                try (InputStream in = new FileInputStream(tempFile); OutputStream out = new FileOutputStream(targetFile)) {
                    copyStream(in, out);
                }
                tempFile.delete();
            }
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
            if (tempFile.exists()) {
                tempFile.delete();
            }
        }
    }

    private static File prepareShareableFile(
        Context context,
        File sourceFile,
        String docId,
        String rawName,
        String docExt
    ) throws Exception {
        File shareDir = new File(getCustomCacheDir(context), SHARED_SUBFOLDER);
        if (!shareDir.exists()) {
            shareDir.mkdirs();
        }

        // Clean older shared copies so app storage never grows unbounded.
        File[] existing = shareDir.listFiles();
        if (existing != null && existing.length > 10) {
            for (File old : existing) {
                old.delete();
            }
        }

        String sanitized = sanitizeFileName(unescapeHtmlEntities(rawName != null ? rawName : ""));
        String baseName = !sanitized.isEmpty() ? sanitized : docId;
        boolean isSvgz = "svgz".equalsIgnoreCase(docExt);
        String outExt = isSvgz ? "svg" : docExt;
        File shareFile = new File(shareDir, baseName + "." + outExt);

        if (isSvgz) {
            try (
                InputStream fis = new FileInputStream(sourceFile);
                InputStream gzis = new GZIPInputStream(fis);
                OutputStream out = new FileOutputStream(shareFile)
            ) {
                copyStream(gzis, out);
                return shareFile;
            } catch (Throwable ignored) {
                // Fall back to raw copy if the file wasn't actually gzipped.
            }
        }

        try (InputStream in = new FileInputStream(sourceFile); OutputStream out = new FileOutputStream(shareFile)) {
            copyStream(in, out);
        }
        return shareFile;
    }

    private static Uri resolveShareUri(Context context, File file, File cachedFile) {
        String authority = resolveFileProviderAuthority(context);
        if (file != null) {
            try {
                Method getUri = cachedFileProviderGetUriMethod;
                if (getUri == null) {
                    Class<?> fpClass = Class.forName("androidx.core.content.FileProvider");
                    getUri = fpClass.getMethod("getUriForFile", Context.class, String.class, File.class);
                    cachedFileProviderGetUriMethod = getUri;
                }
                return (Uri) getUri.invoke(null, context, authority, file);
            } catch (Throwable ignored) {
                // R8 strips FileProvider.getUriForFile when unused by the app; fall back to the
                // GenericFileProvider (<external-path name="external_files" path="." />) route.
            }

            try {
                File externalRoot = Environment.getExternalStorageDirectory();
                if (externalRoot != null) {
                    String rootPath = externalRoot.getCanonicalPath();
                    String filePath = file.getCanonicalPath();
                    String prefix = rootPath.endsWith(File.separator) ? rootPath : rootPath + File.separator;
                    if (filePath.startsWith(prefix)) {
                        String relativePath = filePath.substring(prefix.length()).replace(File.separatorChar, '/');
                        Uri candidateUri = new Uri.Builder()
                            .scheme("content")
                            .authority(authority)
                            .encodedPath("/external_files/" + Uri.encode(relativePath, "/"))
                            .build();
                        try {
                            context.getContentResolver().getType(candidateUri);
                            return candidateUri;
                        } catch (IllegalArgumentException ignored) {
                            // Provider paths did not accept this route; fall through to MediaStore.
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        if (cachedFile != null) {
            try {
                SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                String savedUri = prefs.getString(cachedFile.getName(), null);
                if (savedUri != null) {
                    Uri mediaUri = Uri.parse(savedUri);
                    if (mediaStoreEntryExists(context.getContentResolver(), mediaUri)) {
                        return mediaUri;
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static String resolveFileProviderAuthority(Context context) {
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(
                context.getPackageName(),
                PackageManager.GET_PROVIDERS
            );
            if (info != null && info.providers != null) {
                for (ProviderInfo provider : info.providers) {
                    if (provider.name != null && provider.name.endsWith("GenericFileProvider")
                        && provider.authority != null && !provider.authority.isEmpty()) {
                        return provider.authority;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return context.getPackageName() + ".provider";
    }

    private static void launchFileIntent(
        Context context,
        Uri uri,
        String mimeType,
        String title,
        boolean openExternal
    ) {
        boolean es = isSpanishLocale();
        try {
            Intent intent;
            String chooserTitle;
            if (openExternal) {
                intent = new Intent(Intent.ACTION_VIEW);
                intent.setDataAndType(uri, mimeType);
                chooserTitle = es ? "Abrir con..." : "Open with...";
            } else {
                intent = new Intent(Intent.ACTION_SEND);
                intent.setType(mimeType);
                intent.putExtra(Intent.EXTRA_STREAM, uri);
                intent.putExtra(Intent.EXTRA_SUBJECT, title);
                chooserTitle = es ? "Compartir archivo" : "Share file";
            }
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
            Intent chooser = Intent.createChooser(intent, chooserTitle);
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(chooser);
        } catch (Throwable ignored) {
            Toast.makeText(
                context,
                es ? "No hay ninguna app compatible instalada" : "No compatible app installed",
                Toast.LENGTH_SHORT
            ).show();
        }
    }

    /**
     * Spoofs Carmin's own signing certificate so its backend AES-128 key/IV derivation
     * and Firebase installation cert hash keep matching the official Play Store release
     * after re-signing, without altering other packages' signatures.
     */
    @SuppressWarnings("deprecation")
    public static PackageInfo getPackageInfo(PackageManager pm, String packageName, int flags)
        throws PackageManager.NameNotFoundException {
        PackageInfo info = pm.getPackageInfo(packageName, flags);
        if (info != null && CARMIN_PACKAGE_NAME.equals(info.packageName)) {
            Signature sig = getSpoofedSignature();
            if (info.signatures != null && info.signatures.length > 0) {
                info.signatures[0] = sig;
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && info.signingInfo != null) {
                Signature[] signers = info.signingInfo.getApkContentsSigners();
                if (signers != null && signers.length > 0) {
                    signers[0] = sig;
                }
            }
        }
        return info;
    }

    private static Signature getSpoofedSignature() {
        Signature cached = spoofedSignature;
        if (cached == null) {
            cached = new Signature(Base64.decode(CARMIN_PLAY_SIGNATURE_B64, Base64.DEFAULT));
            spoofedSignature = cached;
        }
        return cached;
    }

    public static boolean shouldUnlockProSettings(Context context) {
        return getFeatureFlag(context, PREF_UNLOCK_PRO_SETTINGS, 4);
    }

    public static void inflateToolbarMenu(MenuInflater inflater, int menuRes, Menu menu) {
        if (inflater != null && menu != null) {
            inflater.inflate(menuRes, menu);
        }
        if (menu == null) {
            return;
        }
        new Handler(Looper.getMainLooper()).post(() -> {
            Activity activity = currentActivityRef.get();
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            if (shouldUnlockProSettings(activity)) {
                unlockAppSettingsMenuItem(activity, menu);
            }
            if (menu.findItem(PATCH_MENU_ITEM_ID) != null) {
                return;
            }
            boolean es = isSpanishLocale();
            MenuItem item = menu.add(
                Menu.NONE,
                PATCH_MENU_ITEM_ID,
                Menu.CATEGORY_SECONDARY,
                es ? "Opciones del parche" : "Patch settings"
            );
            item.setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
            item.setOnMenuItemClickListener(clicked -> {
                Activity target = currentActivityRef.get();
                if (target != null && !target.isFinishing() && !target.isDestroyed()) {
                    showPatchSettingsDialog(target);
                }
                return true;
            });
        });
    }

    private static void unlockAppSettingsMenuItem(Activity activity, Menu menu) {
        try {
            for (int i = 0; i < menu.size(); i++) {
                MenuItem item = menu.getItem(i);
                if (item == null || item.getItemId() == PATCH_MENU_ITEM_ID) {
                    continue;
                }
                boolean isSettingsItem = false;
                int itemId = item.getItemId();
                if (itemId != 0 && itemId != Menu.NONE) {
                    try {
                        String entryName = activity.getResources().getResourceEntryName(itemId);
                        if ("action_settings".equals(entryName)) {
                            isSettingsItem = true;
                        }
                    } catch (Throwable ignored) {
                    }
                }
                if (!isSettingsItem && item.getTitle() != null
                    && "Settings".equalsIgnoreCase(item.getTitle().toString().trim())) {
                    isSettingsItem = true;
                }
                if (isSettingsItem) {
                    item.setVisible(true);
                    break;
                }
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Fixes Android 15 edge-to-edge and fullscreen mode so content is never covered by
     * the display cutout (notch) or navigation bar.
     */
    public static void fixDisplayAndInsets(Activity activity) {
        if (activity == null) {
            return;
        }
        rememberContext(activity);
        currentActivityRef = new WeakReference<>(activity);
        // Post onto the main Looper so requestWindowFeature() and setContentView() in onCreate()
        // complete first before touching DecorView or AppCompat's root container.
        new Handler(Looper.getMainLooper()).post(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            if (SETTINGS_ACTIVITY_CLASS.equals(activity.getClass().getName())) {
                attachPatchSettingsEntry(activity);
            }
            Window window = activity.getWindow();
            if (window == null) {
                return;
            }
            boolean isFullscreen = activity
                .getSharedPreferences("Carmin", Context.MODE_PRIVATE)
                .getBoolean("fullscreen-mode", false);
            applyWindowInsetsFix(activity, window, window.getDecorView(), isFullscreen);
        });
    }

    private static void attachPatchSettingsEntry(Activity activity) {
        try {
            View content = activity.findViewById(android.R.id.content);
            if (content == null || content.findViewWithTag(SETTINGS_ENTRY_TAG) != null) {
                return;
            }
            LinearLayout container = findSettingsLinearLayout(content);
            if (container == null) {
                return;
            }

            boolean es = isSpanishLocale();
            int textColor = findPrimaryTextColor(container, activity);
            int dp16 = Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 16f, activity.getResources().getDisplayMetrics()
            ));
            int dp12 = Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 12f, activity.getResources().getDisplayMetrics()
            ));
            int dp1 = Math.max(1, Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 1f, activity.getResources().getDisplayMetrics()
            )));

            View divider = new View(activity);
            divider.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp1
            ));
            divider.setBackgroundColor(Color.argb(40, Color.red(textColor), Color.green(textColor), Color.blue(textColor)));
            container.addView(divider);

            LinearLayout row = new LinearLayout(activity);
            row.setTag(SETTINGS_ENTRY_TAG);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(dp16, dp12, dp16, dp12);
            row.setClickable(true);
            row.setFocusable(true);
            TypedValue ripple = new TypedValue();
            if (activity.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, ripple, true)) {
                row.setBackgroundResource(ripple.resourceId);
            }

            TextView titleView = new TextView(activity);
            titleView.setText(es ? "Opciones del parche (Carmin)" : "Patch settings (Carmin)");
            titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
            titleView.setTextColor(textColor);

            TextView subtitleView = new TextView(activity);
            subtitleView.setText(es
                ? "Anuncios, consentimiento, menú rápido y ajustes Pro"
                : "Ads, consent, quick menu, and Pro settings");
            subtitleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            subtitleView.setTextColor(Color.argb(
                170, Color.red(textColor), Color.green(textColor), Color.blue(textColor)
            ));

            row.addView(titleView);
            row.addView(subtitleView);
            row.setOnClickListener(v -> showPatchSettingsDialog(activity));
            container.addView(row);
        } catch (Throwable ignored) {
        }
    }

    private static LinearLayout findSettingsLinearLayout(View root) {
        if (root == null) {
            return null;
        }
        String className = root.getClass().getName();
        if ((root instanceof ScrollView || className.contains("ScrollView")) && root instanceof ViewGroup) {
            ViewGroup sv = (ViewGroup) root;
            if (sv.getChildCount() > 0 && sv.getChildAt(0) instanceof LinearLayout) {
                return (LinearLayout) sv.getChildAt(0);
            }
        }
        if (root instanceof LinearLayout) {
            LinearLayout ll = (LinearLayout) root;
            if (ll.getOrientation() == LinearLayout.VERTICAL && ll.getChildCount() >= 3) {
                return ll;
            }
        }
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                LinearLayout found = findSettingsLinearLayout(vg.getChildAt(i));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static int findPrimaryTextColor(ViewGroup container, Activity activity) {
        for (int i = 0; i < container.getChildCount(); i++) {
            View child = container.getChildAt(i);
            if (child instanceof TextView) {
                return ((TextView) child).getCurrentTextColor();
            }
            if (child instanceof ViewGroup) {
                int nested = findPrimaryTextColor((ViewGroup) child, activity);
                if (nested != 0) {
                    return nested;
                }
            }
        }
        boolean isNight = (activity.getResources().getConfiguration().uiMode
            & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        return isNight ? Color.WHITE : Color.BLACK;
    }

    private static void showPatchSettingsDialog(Activity activity) {
        boolean es = isSpanishLocale();
        String[] keys = new String[] {
            PREF_HIDE_BANNER_ADS,
            PREF_DISABLE_FULLSCREEN_ADS,
            PREF_SKIP_CONSENT_DIALOG,
            PREF_ENABLE_LONG_PRESS_MENU,
            PREF_UNLOCK_PRO_SETTINGS,
        };
        CharSequence[] labels = es
            ? new CharSequence[] {
                "Ocultar banners",
                "Ocultar anuncios pantalla completa",
                "Omitir diálogo de consentimiento",
                "Menú rápido al mantener pulsado un archivo",
                "Desbloquear ajustes Pro y cuadrícula",
            }
            : new CharSequence[] {
                "Hide banner ads",
                "Disable fullscreen ads",
                "Skip consent dialog",
                "Quick share/open menu on file long-press",
                "Unlock Pro Settings & grid layout",
            };

        boolean[] checked = new boolean[keys.length];
        for (int i = 0; i < keys.length; i++) {
            checked[i] = getFeatureFlag(activity, keys[i], i);
        }

        SharedPreferences prefs = activity.getSharedPreferences(SETTINGS_PREFS_NAME, Context.MODE_PRIVATE);
        new AlertDialog.Builder(activity)
            .setTitle(es ? "Opciones del parche (Carmin)" : "Patch settings (Carmin)")
            .setMultiChoiceItems(labels, checked, (dialog, which, isChecked) -> {
                checked[which] = isChecked;
                prefs.edit().putBoolean(keys[which], isChecked).apply();
            })
            .setPositiveButton(es ? "Aplicar ahora" : "Apply now", (dialog, which) -> activity.recreate())
            .setNegativeButton(es ? "Cerrar" : "Close", null)
            .show();
    }

    private static void applyWindowInsetsFix(
        Activity activity,
        Window window,
        View decorView,
        boolean isFullscreen
    ) {
        View target = (decorView instanceof ViewGroup && ((ViewGroup) decorView).getChildCount() > 0)
            ? ((ViewGroup) decorView).getChildAt(0)
            : activity.findViewById(android.R.id.content);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false);

            WindowInsetsController controller = window.getInsetsController();
            if (controller != null) {
                if (isFullscreen) {
                    controller.hide(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
                    controller.setSystemBarsBehavior(
                        WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                    );
                } else {
                    controller.show(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
                    boolean isNight = (activity.getResources().getConfiguration().uiMode
                        & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
                    int appearance = isNight
                        ? 0
                        : (WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                            | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);
                    controller.setSystemBarsAppearance(
                        appearance,
                        WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                            | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
                    );
                }
            }

            if (target != null) {
                target.setOnApplyWindowInsetsListener((v, windowInsets) -> {
                    Insets insets = windowInsets.getInsets(
                        WindowInsets.Type.systemBars()
                            | WindowInsets.Type.displayCutout()
                            | WindowInsets.Type.ime()
                    );
                    v.setPadding(insets.left, insets.top, insets.right, insets.bottom);
                    return WindowInsets.CONSUMED;
                });
                target.requestApplyInsets();
            }
        } else if (isFullscreen) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                WindowManager.LayoutParams lp = window.getAttributes();
                lp.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
                window.setAttributes(lp);
            }
            @SuppressWarnings("deprecation")
            int flags = View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
            decorView.setSystemUiVisibility(flags);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && target != null) {
                target.setOnApplyWindowInsetsListener((v, windowInsets) -> {
                    DisplayCutout cutout = windowInsets.getDisplayCutout();
                    if (cutout != null) {
                        v.setPadding(
                            cutout.getSafeInsetLeft(),
                            cutout.getSafeInsetTop(),
                            cutout.getSafeInsetRight(),
                            cutout.getSafeInsetBottom()
                        );
                    }
                    return windowInsets.consumeDisplayCutout();
                });
                target.requestApplyInsets();
            }
        }
    }

    /**
     * Uses app-specific external files dir (no permissions required on Android 5-15),
     * keeping downloaded documents separate from internal cache auto-cleanup.
     */
    public static File getCustomCacheDir(Context context) {
        File extDir = context.getExternalFilesDir(null);
        if (extDir != null && (extDir.exists() || extDir.mkdirs())) {
            return extDir;
        }
        return context.getCacheDir();
    }

    /**
     * Records the human-readable document title for a document ID before download finishes.
     */
    public static void registerDocumentName(String docId, String rawName) {
        if (docId == null || docId.isEmpty() || rawName == null) {
            return;
        }
        String sanitized = sanitizeFileName(unescapeHtmlEntities(rawName));
        if (!sanitized.isEmpty()) {
            DOCUMENT_NAMES.put(docId, sanitized);
        }
    }

    /**
     * Copies a downloaded/cached document to /sdcard/Download/Carmin using MediaStore.Downloads
     * on Android 10+ (requires zero storage permissions).
     */
    public static void exportToDownloadsAsync(Context context, Object result) {
        if (context == null || !(result instanceof File)) {
            return;
        }
        final File sourceFile = (File) result;
        if (!sourceFile.exists() || !sourceFile.isFile() || sourceFile.length() <= 0L) {
            return;
        }
        final Context appContext = context.getApplicationContext();
        EXPORT_EXECUTOR.execute(() -> exportFile(appContext, sourceFile));
    }

    private static void exportFile(Context context, File sourceFile) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                exportWithMediaStore(context, sourceFile);
            } else {
                exportLegacy(sourceFile);
            }
        } catch (Throwable ignored) {
            // Never crash document viewing if export fails.
        }
    }

    private static void exportWithMediaStore(Context context, File sourceFile) throws Exception {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return;
        }

        ContentResolver resolver = context.getContentResolver();
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String sourceKey = sourceFile.getName();

        String savedUriString = prefs.getString(sourceKey, null);
        if (savedUriString != null && mediaStoreEntryExists(resolver, Uri.parse(savedUriString))) {
            return;
        }

        String relativePath = Environment.DIRECTORY_DOWNLOADS + File.separator + TARGET_SUBFOLDER;
        Uri collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);
        String targetDisplayName = buildTargetDisplayName(sourceKey, (candidate) ->
            mediaStoreDisplayNameExists(resolver, collection, candidate, relativePath)
        );

        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, targetDisplayName);
        values.put(MediaStore.MediaColumns.MIME_TYPE, resolveMimeType(sourceKey));
        values.put(MediaStore.MediaColumns.RELATIVE_PATH, relativePath);
        values.put(MediaStore.MediaColumns.IS_PENDING, 1);

        Uri itemUri = resolver.insert(collection, values);
        if (itemUri == null) {
            return;
        }

        boolean copied = false;
        try (
            InputStream in = new FileInputStream(sourceFile);
            OutputStream out = resolver.openOutputStream(itemUri)
        ) {
            if (out != null) {
                copyStream(in, out);
                copied = true;
            }
        } finally {
            if (copied) {
                ContentValues done = new ContentValues();
                done.put(MediaStore.MediaColumns.IS_PENDING, 0);
                resolver.update(itemUri, done, null, null);
                prefs.edit().putString(sourceKey, itemUri.toString()).apply();
            } else {
                resolver.delete(itemUri, null, null);
            }
        }
    }

    private static void exportLegacy(File sourceFile) throws Exception {
        @SuppressWarnings("deprecation")
        File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        File targetDir = new File(downloadsDir, TARGET_SUBFOLDER);
        if ((targetDir.exists() || targetDir.mkdirs()) && targetDir.canWrite()) {
            String sourceName = sourceFile.getName();
            String targetName = buildTargetDisplayName(sourceName, (candidate) -> {
                File f = new File(targetDir, candidate);
                return f.exists() && f.length() != sourceFile.length();
            });
            File dest = new File(targetDir, targetName);
            if (dest.exists() && dest.length() == sourceFile.length()) {
                return;
            }
            try (
                InputStream in = new FileInputStream(sourceFile);
                OutputStream out = new FileOutputStream(dest)
            ) {
                copyStream(in, out);
            }
        }
    }

    private interface NameConflictChecker {
        boolean exists(String displayName);
    }

    private static String buildTargetDisplayName(String sourceFileName, NameConflictChecker conflictChecker) {
        int dot = sourceFileName.lastIndexOf('.');
        String docId = dot > 0 ? sourceFileName.substring(0, dot) : sourceFileName;
        String ext = dot > 0 ? sourceFileName.substring(dot) : "";

        String readable = DOCUMENT_NAMES.get(docId);
        if (readable == null || readable.isEmpty()) {
            return sourceFileName;
        }

        String preferred = readable + ext;
        if (!conflictChecker.exists(preferred)) {
            return preferred;
        }

        String disambiguated = readable + " (" + docId + ")" + ext;
        if (!conflictChecker.exists(disambiguated)) {
            return disambiguated;
        }
        return sourceFileName;
    }

    private static boolean mediaStoreEntryExists(ContentResolver resolver, Uri uri) {
        try (Cursor cursor = resolver.query(uri, new String[] { MediaStore.MediaColumns._ID }, null, null, null)) {
            return cursor != null && cursor.moveToFirst();
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean mediaStoreDisplayNameExists(
        ContentResolver resolver,
        Uri collection,
        String displayName,
        String relativePath
    ) {
        String[] projection = new String[] { MediaStore.MediaColumns._ID };
        String selection = MediaStore.MediaColumns.DISPLAY_NAME + "=? AND "
            + MediaStore.MediaColumns.RELATIVE_PATH + " LIKE ?";
        String[] selectionArgs = new String[] { displayName, relativePath + "%" };
        try (Cursor cursor = resolver.query(collection, projection, selection, selectionArgs, null)) {
            return cursor != null && cursor.moveToFirst();
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static String unescapeHtmlEntities(String input) {
        String result = input
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&apos;", "'")
            .replace("&#39;", "'")
            .replace("&nbsp;", " ");
        Matcher matcher = NUMERIC_ENTITY_PATTERN.matcher(result);
        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            String code = matcher.group(1);
            String replacement = "";
            try {
                int cp = code.startsWith("x") || code.startsWith("X")
                    ? Integer.parseInt(code.substring(1), 16)
                    : Integer.parseInt(code, 10);
                if (cp > 0 && Character.isValidCodePoint(cp)) {
                    replacement = new String(Character.toChars(cp));
                }
            } catch (NumberFormatException ignored) {
            }
            matcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    private static String sanitizeFileName(String raw) {
        String cleaned = raw
            .replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]+", " ")
            .replaceAll("\\s+", " ")
            .trim();
        while (cleaned.startsWith(".")) {
            cleaned = cleaned.substring(1).trim();
        }
        while (cleaned.endsWith(".")) {
            cleaned = cleaned.substring(0, cleaned.length() - 1).trim();
        }
        if (cleaned.length() > MAX_FILENAME_BASE_LENGTH) {
            cleaned = cleaned.substring(0, MAX_FILENAME_BASE_LENGTH).trim();
        }
        return cleaned;
    }

    private static void copyStream(InputStream in, OutputStream out) throws Exception {
        byte[] buffer = new byte[16 * 1024];
        int read;
        while ((read = in.read(buffer)) != -1) {
            out.write(buffer, 0, read);
        }
        out.flush();
    }

    private static String resolveMimeType(String fileName) {
        String lower = fileName.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".pdf")) return "application/pdf";
        if (lower.endsWith(".svg")) return "image/svg+xml";
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
        return "application/octet-stream";
    }
}
