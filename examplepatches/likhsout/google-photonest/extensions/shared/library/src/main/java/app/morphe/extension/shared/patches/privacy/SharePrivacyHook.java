package app.morphe.extension.shared.patches.privacy;

import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentSender;
import android.net.Uri;
import android.os.Build;
import android.os.Parcelable;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;

/** Coordinates shared-link tracking-parameter stripping and lossless Clean Share EXIF scrubbing. */
public final class SharePrivacyHook {
    private static final String PREFS_NAME = "morphe_privacy_prefs";
    private static final String KEY_LINK_SANITIZER = "link_sanitizer_enabled";
    private static final String KEY_CLEAN_SHARE_EXIF = "clean_share_exif_enabled";
    private static volatile Boolean testPatchIncludedOverride;

    private SharePrivacyHook() {}

    public static boolean isPatchIncluded() {
        Boolean o = testPatchIncludedOverride;
        return o != null && o;
    }
    public static void setTestPatchIncludedOverride(Boolean override) { testPatchIncludedOverride = override; }

    private static boolean isPrefEnabled(Context context, String key) {
        if (!isPatchIncluded()) return false;
        Context ctx = context != null ? context : Utils.getContext();
        return ctx == null || ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getBoolean(key, true);
    }

    private static void setPrefEnabled(Context context, String key, boolean enabled) {
        Context ctx = context != null ? context : Utils.getContext();
        if (ctx != null) ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putBoolean(key, enabled).apply();
    }

    public static boolean isLinkSanitizerEnabled(Context c) { return isPrefEnabled(c, KEY_LINK_SANITIZER); }
    public static void setLinkSanitizerEnabled(Context c, boolean e) { setPrefEnabled(c, KEY_LINK_SANITIZER, e); }
    public static boolean isCleanShareExifEnabled(Context c) { return isPrefEnabled(c, KEY_CLEAN_SHARE_EXIF); }
    public static void setCleanShareExifEnabled(Context c, boolean e) { setPrefEnabled(c, KEY_CLEAN_SHARE_EXIF, e); }

    public static Intent onCreateChooser(Intent target) { return sanitizeOutgoingIntent(Utils.getContext(), target); }
    public static Intent createChooser(Intent target, CharSequence title) {
        return Intent.createChooser(sanitizeOutgoingIntent(Utils.getContext(), target), title);
    }
    public static Intent createChooser(Intent target, CharSequence title, IntentSender sender) {
        return Intent.createChooser(sanitizeOutgoingIntent(Utils.getContext(), target), title, sender);
    }

    public static void setPrimaryClip(ClipboardManager mgr, ClipData clip) {
        if (mgr != null) mgr.setPrimaryClip(sanitizeClipData(clip));
    }

    public static void sanitizeIntentInPlace(Intent intent) {
        if (intent == null || !isPatchIncluded()) return;
        String action = intent.getAction();
        if (Intent.ACTION_SEND.equals(action) || Intent.ACTION_SEND_MULTIPLE.equals(action) || Intent.ACTION_CHOOSER.equals(action)) {
            sanitizeOutgoingIntent(Utils.getContext(), intent);
        }
    }

    public static String sanitizeSharedUrl(String value) {
        return isLinkSanitizerEnabled(Utils.getContext()) ? SharedLinkSanitizer.sanitizeTextUrls(value) : value;
    }

    public static ClipData sanitizeClipData(ClipData clip) { return sanitizeClipDataInternal(clip, null); }

    private static ClipData sanitizeClipDataInternal(ClipData clip, Map<Uri, Uri> scrubCache) {
        if (clip == null || clip.getItemCount() == 0) return clip;
        Context ctx = Utils.getContext();
        boolean sanLinks = isLinkSanitizerEnabled(ctx), scrubExif = isCleanShareExifEnabled(ctx);
        if (!sanLinks && !scrubExif) return clip;

        boolean changed = false;
        int n = clip.getItemCount();
        ClipData.Item[] newItems = new ClipData.Item[n];
        for (int i = 0; i < n; i++) {
            ClipData.Item item = clip.getItemAt(i);
            CharSequence newText = item.getText();
            if (sanLinks && newText != null) {
                String san = SharedLinkSanitizer.sanitizeTextUrls(newText.toString());
                if (!san.equals(newText.toString())) { newText = san; changed = true; }
            }
            String newHtml = item.getHtmlText();
            if (sanLinks && newHtml != null) {
                String sanH = SharedLinkSanitizer.sanitizeTextUrls(newHtml);
                if (!sanH.equals(newHtml)) { newHtml = sanH; changed = true; }
            }
            Uri uri = item.getUri(), newUri = uri;
            if (uri != null) {
                String scheme = uri.getScheme();
                if (scrubExif && "content".equalsIgnoreCase(scheme)) {
                    Uri scrubbed = scrubContentUri(ctx, uri, scrubCache);
                    if (scrubbed != null && !scrubbed.equals(uri)) { newUri = scrubbed; changed = true; }
                } else if (sanLinks && ("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme))) {
                    String sUrl = SharedLinkSanitizer.sanitizeUrl(uri.toString());
                    if (!sUrl.equals(uri.toString())) { newUri = Uri.parse(sUrl); changed = true; }
                }
            }
            newItems[i] = newHtml != null
                    ? new ClipData.Item(newText, newHtml, item.getIntent(), newUri)
                    : new ClipData.Item(newText, item.getIntent(), newUri);
        }
        if (!changed) return clip;
        ClipDescription orig = clip.getDescription();
        String[] mimes = new String[orig.getMimeTypeCount()];
        for (int i = 0; i < mimes.length; i++) mimes[i] = orig.getMimeType(i);
        ClipData result = new ClipData(orig.getLabel(), mimes, newItems[0]);
        for (int i = 1; i < n; i++) result.addItem(newItems[i]);
        return result;
    }

    public static Intent sanitizeOutgoingIntent(Context context, Intent intent) {
        if (intent == null || !isPatchIncluded()) return intent;
        Context ctx = context != null ? context : Utils.getContext();
        String action = intent.getAction();
        if (Intent.ACTION_CHOOSER.equals(action)) {
            Intent inner = intent.getParcelableExtra(Intent.EXTRA_INTENT);
            if (inner != null) sanitizeOutgoingIntent(ctx, inner);
            Parcelable[] initial = intent.getParcelableArrayExtra(Intent.EXTRA_INITIAL_INTENTS);
            if (initial != null) for (Parcelable p : initial) if (p instanceof Intent) sanitizeOutgoingIntent(ctx, (Intent) p);
            return intent;
        }
        if (!Intent.ACTION_SEND.equals(action) && !Intent.ACTION_SEND_MULTIPLE.equals(action)
                && !intent.hasExtra(Intent.EXTRA_STREAM)) return intent;

        if (isLinkSanitizerEnabled(ctx)) {
            CharSequence txt = intent.getCharSequenceExtra(Intent.EXTRA_TEXT);
            if (txt != null) {
                String clean = SharedLinkSanitizer.sanitizeTextUrls(txt.toString());
                if (!clean.equals(txt.toString())) intent.putExtra(Intent.EXTRA_TEXT, clean);
            }
            String html = intent.getStringExtra(Intent.EXTRA_HTML_TEXT);
            if (html != null) {
                String clean = SharedLinkSanitizer.sanitizeTextUrls(html);
                if (!clean.equals(html)) intent.putExtra(Intent.EXTRA_HTML_TEXT, clean);
            }
        }

        Map<Uri, Uri> scrubCache = new HashMap<>();
        if (isCleanShareExifEnabled(ctx) && ctx != null) {
            boolean scrubbed = false;
            if (Intent.ACTION_SEND.equals(action)) {
                Uri u = intent.getParcelableExtra(Intent.EXTRA_STREAM);
                Uri clean = u != null ? scrubContentUri(ctx, u, scrubCache) : null;
                if (clean != null && !clean.equals(u)) { intent.putExtra(Intent.EXTRA_STREAM, clean); scrubbed = true; }
            } else if (Intent.ACTION_SEND_MULTIPLE.equals(action)) {
                ArrayList<Uri> streams = intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM);
                if (streams != null && !streams.isEmpty()) {
                    ArrayList<Uri> updated = new ArrayList<>(streams.size());
                    boolean listChanged = false;
                    for (Uri u : streams) {
                        Uri clean = u != null ? scrubContentUri(ctx, u, scrubCache) : null;
                        if (clean != null && !clean.equals(u)) { updated.add(clean); listChanged = true; }
                        else updated.add(u);
                    }
                    if (listChanged) { intent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, updated); scrubbed = true; }
                }
            }
            if (scrubbed) intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
            ClipData clip = intent.getClipData();
            if (clip != null) {
                ClipData cleanClip = sanitizeClipDataInternal(clip, scrubCache);
                if (cleanClip != clip) intent.setClipData(cleanClip);
            }
        }
        return intent;
    }

    private static Uri scrubContentUri(Context context, Uri uri, Map<Uri, Uri> scrubCache) {
        if (context == null || uri == null) return uri;
        if (scrubCache != null && scrubCache.containsKey(uri)) return scrubCache.get(uri);
        String auth = uri.getAuthority();
        if (auth != null && (auth.endsWith(".morphe.cleanshare") || auth.endsWith(".morphe.diagnostics"))) return uri;
        ContentResolver cr = context.getContentResolver();
        if (cr == null) return uri;
        File cleanFile = null;
        boolean ok = false;
        try (InputStream raw = cr.openInputStream(uri)) {
            if (raw == null) return uri;
            BufferedInputStream bis = new BufferedInputStream(raw, 65536);
            bis.mark(8);
            byte[] hdr = new byte[4];
            int n = bis.read(hdr);
            bis.reset();
            if (!CleanShareScrubber.isJpegHeader(hdr, n)) return uri;
            cleanFile = CleanShareProvider.allocateCleanFile(context);
            try (FileOutputStream fos = new FileOutputStream(cleanFile)) { ok = CleanShareScrubber.scrubJpeg(bis, fos); }
            if (ok && cleanFile.exists() && cleanFile.length() > 0L) {
                Uri result = CleanShareProvider.uriForFile(context, cleanFile);
                if (scrubCache != null) scrubCache.put(uri, result);
                return result;
            }
        } catch (Throwable t) {
            Logger.printInfo(() -> String.format(Locale.ROOT, "CleanShare skipped for %s: %s", uri.getAuthority(), t.getMessage()));
        } finally {
            if (!ok && cleanFile != null && cleanFile.exists()) cleanFile.delete();
        }
        return uri;
    }
}
