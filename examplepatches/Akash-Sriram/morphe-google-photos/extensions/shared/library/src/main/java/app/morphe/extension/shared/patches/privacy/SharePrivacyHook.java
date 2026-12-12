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
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Coordinates Shared Link tracking-parameter stripping and lossless Clean Share EXIF scrubbing
 * across outgoing share Intents and clipboard copies.
 */
public final class SharePrivacyHook {
    private static final String PREFS_NAME = "morphe_privacy_prefs";
    private static final String KEY_LINK_SANITIZER = "link_sanitizer_enabled";
    private static final String KEY_CLEAN_SHARE_EXIF = "clean_share_exif_enabled";

    private static volatile Boolean testPatchIncludedOverride = null;

    private SharePrivacyHook() {}

    /** Replaced at patch time by PhotosPrivacyPatch. */
    public static boolean isPatchIncluded() {
        Boolean override = testPatchIncludedOverride;
        if (override != null) return override;
        return false;
    }

    public static void setTestPatchIncludedOverride(Boolean override) {
        testPatchIncludedOverride = override;
    }

    public static boolean isLinkSanitizerEnabled(Context context) {
        if (!isPatchIncluded()) return false;
        Context ctx = context != null ? context : Utils.getContext();
        if (ctx == null) return true;
        return ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_LINK_SANITIZER, true);
    }

    public static void setLinkSanitizerEnabled(Context context, boolean enabled) {
        Context ctx = context != null ? context : Utils.getContext();
        if (ctx == null) return;
        ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_LINK_SANITIZER, enabled)
                .apply();
    }

    public static boolean isCleanShareExifEnabled(Context context) {
        if (!isPatchIncluded()) return false;
        Context ctx = context != null ? context : Utils.getContext();
        if (ctx == null) return true;
        return ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_CLEAN_SHARE_EXIF, true);
    }

    public static void setCleanShareExifEnabled(Context context, boolean enabled) {
        Context ctx = context != null ? context : Utils.getContext();
        if (ctx == null) return;
        ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_CLEAN_SHARE_EXIF, enabled)
                .apply();
    }

    public static Intent onCreateChooser(Intent target) {
        return sanitizeOutgoingIntent(Utils.getContext(), target);
    }

    public static Intent createChooser(Intent target, CharSequence title) {
        return Intent.createChooser(sanitizeOutgoingIntent(Utils.getContext(), target), title);
    }

    public static Intent createChooser(Intent target, CharSequence title, IntentSender sender) {
        return Intent.createChooser(sanitizeOutgoingIntent(Utils.getContext(), target), title, sender);
    }

    public static void setPrimaryClip(ClipboardManager mgr, ClipData clip) {
        if (mgr == null) return;
        mgr.setPrimaryClip(sanitizeClipData(clip));
    }

    public static void sanitizeIntentInPlace(Intent intent) {
        if (intent == null || !isPatchIncluded()) return;
        String action = intent.getAction();
        if (Intent.ACTION_SEND.equals(action)
                || Intent.ACTION_SEND_MULTIPLE.equals(action)
                || Intent.ACTION_CHOOSER.equals(action)) {
            sanitizeOutgoingIntent(Utils.getContext(), intent);
        }
    }

    public static String sanitizeSharedUrl(String value) {
        Context ctx = Utils.getContext();
        if (!isLinkSanitizerEnabled(ctx)) return value;
        return SharedLinkSanitizer.sanitizeTextUrls(value);
    }

    public static ClipData sanitizeClipData(ClipData clip) {
        return sanitizeClipDataInternal(clip, null);
    }

    private static ClipData sanitizeClipDataInternal(ClipData clip, Map<Uri, Uri> scrubCache) {
        if (clip == null || clip.getItemCount() == 0) return clip;
        Context ctx = Utils.getContext();
        boolean sanitizeLinks = isLinkSanitizerEnabled(ctx);
        boolean scrubExif = isCleanShareExifEnabled(ctx);
        if (!sanitizeLinks && !scrubExif) return clip;

        boolean changed = false;
        int n = clip.getItemCount();
        ClipData.Item[] newItems = new ClipData.Item[n];
        for (int i = 0; i < n; i++) {
            ClipData.Item item = clip.getItemAt(i);
            CharSequence text = item.getText();
            String html = item.getHtmlText();
            Uri uri = item.getUri();
            Intent subIntent = item.getIntent();

            CharSequence newText = text;
            if (sanitizeLinks && text != null) {
                String sanitized = SharedLinkSanitizer.sanitizeTextUrls(text.toString());
                if (!sanitized.equals(text.toString())) {
                    newText = sanitized;
                    changed = true;
                }
            }
            String newHtml = html;
            if (sanitizeLinks && html != null) {
                String sanitizedHtml = SharedLinkSanitizer.sanitizeTextUrls(html);
                if (!sanitizedHtml.equals(html)) {
                    newHtml = sanitizedHtml;
                    changed = true;
                }
            }
            Uri newUri = uri;
            if (uri != null) {
                if (scrubExif && "content".equalsIgnoreCase(uri.getScheme())) {
                    Uri scrubbed = scrubContentUri(ctx, uri, scrubCache);
                    if (scrubbed != null && !scrubbed.equals(uri)) {
                        newUri = scrubbed;
                        changed = true;
                    }
                } else if (sanitizeLinks && ("http".equalsIgnoreCase(uri.getScheme())
                        || "https".equalsIgnoreCase(uri.getScheme()))) {
                    String sUrl = SharedLinkSanitizer.sanitizeUrl(uri.toString());
                    if (!sUrl.equals(uri.toString())) {
                        newUri = Uri.parse(sUrl);
                        changed = true;
                    }
                }
            }
            if (newHtml != null) {
                newItems[i] = new ClipData.Item(newText, newHtml, subIntent, newUri);
            } else {
                newItems[i] = new ClipData.Item(newText, subIntent, newUri);
            }
        }
        if (!changed) return clip;
        ClipDescription origDesc = clip.getDescription();
        String[] mimes = new String[origDesc.getMimeTypeCount()];
        for (int i = 0; i < mimes.length; i++) {
            mimes[i] = origDesc.getMimeType(i);
        }
        ClipData result = new ClipData(origDesc.getLabel(), mimes, newItems[0]);
        for (int i = 1; i < n; i++) {
            result.addItem(newItems[i]);
        }
        return result;
    }

    public static Intent sanitizeOutgoingIntent(Context context, Intent intent) {
        if (intent == null || !isPatchIncluded()) return intent;
        Context ctx = context != null ? context : Utils.getContext();
        String action = intent.getAction();

        if (Intent.ACTION_CHOOSER.equals(action)) {
            Intent inner = intent.getParcelableExtra(Intent.EXTRA_INTENT);
            if (inner != null) {
                sanitizeOutgoingIntent(ctx, inner);
            }
            Parcelable[] initial = intent.getParcelableArrayExtra(Intent.EXTRA_INITIAL_INTENTS);
            if (initial != null) {
                for (Parcelable p : initial) {
                    if (p instanceof Intent) {
                        sanitizeOutgoingIntent(ctx, (Intent) p);
                    }
                }
            }
            return intent;
        }

        boolean isSend = Intent.ACTION_SEND.equals(action) || Intent.ACTION_SEND_MULTIPLE.equals(action);
        if (!isSend && !intent.hasExtra(Intent.EXTRA_STREAM)) {
            return intent;
        }

        if (isLinkSanitizerEnabled(ctx)) {
            CharSequence extraText = intent.getCharSequenceExtra(Intent.EXTRA_TEXT);
            if (extraText != null) {
                String clean = SharedLinkSanitizer.sanitizeTextUrls(extraText.toString());
                if (!clean.equals(extraText.toString())) {
                    intent.putExtra(Intent.EXTRA_TEXT, clean);
                }
            }
            String html = intent.getStringExtra(Intent.EXTRA_HTML_TEXT);
            if (html != null) {
                String cleanHtml = SharedLinkSanitizer.sanitizeTextUrls(html);
                if (!cleanHtml.equals(html)) {
                    intent.putExtra(Intent.EXTRA_HTML_TEXT, cleanHtml);
                }
            }
        }

        Map<Uri, Uri> scrubCache = new HashMap<>();
        if (isCleanShareExifEnabled(ctx) && ctx != null) {
            boolean scrubbedAny = false;
            if (Intent.ACTION_SEND.equals(action)) {
                Uri streamUri = intent.getParcelableExtra(Intent.EXTRA_STREAM);
                if (streamUri != null) {
                    Uri cleanUri = scrubContentUri(ctx, streamUri, scrubCache);
                    if (cleanUri != null && !cleanUri.equals(streamUri)) {
                        intent.putExtra(Intent.EXTRA_STREAM, cleanUri);
                        scrubbedAny = true;
                    }
                }
            } else if (Intent.ACTION_SEND_MULTIPLE.equals(action)) {
                ArrayList<Uri> streams = intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM);
                if (streams != null && !streams.isEmpty()) {
                    ArrayList<Uri> updated = new ArrayList<>(streams.size());
                    boolean listChanged = false;
                    for (Uri u : streams) {
                        Uri clean = u != null ? scrubContentUri(ctx, u, scrubCache) : null;
                        if (clean != null && !clean.equals(u)) {
                            updated.add(clean);
                            listChanged = true;
                        } else {
                            updated.add(u);
                        }
                    }
                    if (listChanged) {
                        intent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, updated);
                        scrubbedAny = true;
                    }
                }
            }
            if (scrubbedAny) {
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
            ClipData clip = intent.getClipData();
            if (clip != null) {
                ClipData cleanClip = sanitizeClipDataInternal(clip, scrubCache);
                if (cleanClip != clip) {
                    intent.setClipData(cleanClip);
                }
            }
        }
        return intent;
    }

    private static Uri scrubContentUri(Context context, Uri uri, Map<Uri, Uri> scrubCache) {
        if (context == null || uri == null) return uri;
        if (scrubCache != null && scrubCache.containsKey(uri)) {
            return scrubCache.get(uri);
        }
        String auth = uri.getAuthority();
        if (auth != null && (auth.endsWith(".morphe.cleanshare") || auth.endsWith(".morphe.diagnostics"))) {
            return uri;
        }
        ContentResolver cr = context.getContentResolver();
        if (cr == null) return uri;
        File cleanFile = null;
        boolean ok = false;
        try (InputStream raw = cr.openInputStream(uri)) {
            if (raw == null) return uri;
            BufferedInputStream bis = new BufferedInputStream(raw, 65536);
            bis.mark(8);
            byte[] header = new byte[4];
            int hRead = bis.read(header);
            bis.reset();
            if (!CleanShareScrubber.isJpegHeader(header, hRead)) {
                return uri;
            }
            cleanFile = CleanShareProvider.allocateCleanFile(context);
            try (FileOutputStream fos = new FileOutputStream(cleanFile)) {
                ok = CleanShareScrubber.scrubJpeg(bis, fos);
            }
            if (ok && cleanFile.exists() && cleanFile.length() > 0L) {
                Uri result = CleanShareProvider.uriForFile(context, cleanFile);
                if (scrubCache != null) scrubCache.put(uri, result);
                return result;
            }
        } catch (Throwable t) {
            Logger.printInfo(() -> String.format(Locale.ROOT,
                    "CleanShare skipped for %s: %s", uri.getAuthority(), t.getMessage()));
        } finally {
            if (!ok && cleanFile != null && cleanFile.exists()) {
                cleanFile.delete();
            }
        }
        return uri;
    }
}
