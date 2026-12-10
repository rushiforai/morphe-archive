package app.morphe.extension.syncforreddit.ui.search;

import android.annotation.SuppressLint;
import android.content.ClipData;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ProviderInfo;
import android.content.pm.ResolveInfo;
import android.content.pm.PackageInfo;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import android.os.Environment;

import androidx.annotation.Nullable;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import app.morphe.extension.shared.Logger;

/**
 * Opens Google's own Lens on a picture, rather than a page about it in a browser.
 *
 * <p><b>Lens is entered with a picture, never with an address.</b> Sending it a url was tried and
 * does not work at any level: {@code lens.google/uploadbyurl} matches no filter the Google app
 * declares, and on a device that host is not routed to the app at all — it reaches a browser and
 * redirects to a page describing Lens. See {@link ImageSearch} for that measurement.
 *
 * <p>What the app does declare is
 * {@code com.google.android.apps.photos.SEARCH_IMAGE} over {@code image/jpeg|png|heic}, which is
 * the same door Google Photos uses. <b>It is asked for by action, not by class name</b>: the
 * activity behind it is internal and can be renamed, while the action is the contract another
 * app is meant to use. Nothing here names a Google class.
 *
 * <p>The picture is fetched and written into the app's own external cache, which the manifest's
 * {@code FileProvider} already publishes as {@code external-cache-path} — so a content uri can be
 * handed over with a read grant and no manifest change at all. The authority is built from the
 * running package name, so a cloned copy works too.
 *
 * <p>Everything here is best-effort: anything at all going wrong leaves the caller to open the
 * browser exactly as it did before.
 *
 * @noinspection unused
 */
public final class NativeLens {
    /**
     * How Lens is reached, and the only door open to another app.
     *
     * <p>{@code com.google.android.apps.photos.SEARCH_IMAGE} was tried first and is a dead end:
     * the Google app declares it, accepts the intent, and then shows nothing and leaves no task
     * behind. It is named for Photos and appears to be honoured only for Google's own callers.
     * An ordinary {@code ACTION_SEND} of a picture is what the share sheet offers — it shows
     * there as <i>Search image</i> — and that opens Lens properly from this app.
     */
    private static final String SENDING = Intent.ACTION_SEND;

    private static final String THE_GOOGLE_APP = "com.google.android.googlequicksearchbox";

    /** The name both of the app's published paths carry in {@code provider_paths.xml}. */
    private static final String PUBLISHED_AS = "external_files";

    /** What the app declares, whatever the authority in front of it has been renamed to. */
    private static final String THE_FILE_PROVIDER = "androidx.core.content.FileProvider";

    /** What that door accepts. Anything else is left to the browser rather than guessed at. */
    private static final String[] TAKEN = {"image/jpeg", "image/png", "image/heic"};

    /** Enough for any picture worth searching, and a stop on anything absurd. */
    private static final int TOO_BIG = 24 * 1024 * 1024;

    private static final Executor FETCHING = Executors.newSingleThreadExecutor();

    private static final Handler MAIN = new Handler(Looper.getMainLooper());



    private NativeLens() {}

    /** What the caller does when Lens cannot be reached, which is the ordinary case. */
    public interface Otherwise {
        void open();
    }

    /**
     * Tries to put the picture in front of Lens, and falls back on its own.
     *
     * <p>The fetch is not on the drawing thread; the start is. Where the picture is of a kind
     * Lens does not take, nothing is fetched at all.
     */
    public static void searchFor(Context context, String address, Otherwise otherwise) {
        final String kind = kindOf(address);
        if (context == null || kind == null) {
            Logger.printDebug(() -> "lens: not a kind Lens takes, leaving it to the browser");
            otherwise.open();
            return;
        }
        // Asked before the picture is fetched rather than after, so a reader without the Google
        // app waits for the browser rather than for a download they are not going to use.
        final ComponentName lens = lensIn(context, kind);
        if (lens == null) {
            Logger.printDebug(() -> "lens: no Lens here, leaving it to the browser");
            otherwise.open();
            return;
        }
        FETCHING.execute(() -> {
            final Uri held = fetched(context, address, kind);
            MAIN.post(() -> {
                if (held == null || !handedOver(context, held, kind, lens)) {
                    otherwise.open();
                }
            });
        });
    }

    /**
     * Finds Lens's own way in among the Google app's share handlers.
     *
     * <p>The package carries more than one: Lens, and <i>Save to Google</i>, which takes the same
     * kind of picture. Naming the package alone would leave the reader choosing between them, so
     * the one that is Lens is picked out by having <b>lens</b> somewhere in its class name.
     *
     * <p><b>That name is discovered here, never written down.</b> Google can rename the class
     * freely; what would have to change for this to stop finding it is Lens moving out of a
     * package called lens, and even then the caller simply falls back to the browser.
     *
     * <p>No {@code <queries>} entry of ours is needed to see any of this: the app already
     * declares one for {@code VIEW} over {@code https}, which the Google app matches many times
     * over, and that makes it visible for both querying and starting.
     *
     * @return Where to send the picture, or null where this device has no Lens to send it to.
     */
    // Lint asks for a <queries> declaration here. The app already carries one that covers this:
    // see the note above, and it is confirmed on a device, where the handler is both found and
    // started. Adding another would change the manifest for nothing.
    @SuppressLint("QueryPermissionsNeeded")
    @Nullable
    private static ComponentName lensIn(Context context, String kind) {
        try {
            Intent asking = new Intent(SENDING);
            asking.setType(kind);
            asking.setPackage(THE_GOOGLE_APP);
            for (ResolveInfo found
                    : context.getPackageManager().queryIntentActivities(asking, 0)) {
                if (found.activityInfo == null || found.activityInfo.name == null) {
                    continue;
                }
                if (found.activityInfo.name.toLowerCase(Locale.ROOT).contains("lens")) {
                    return new ComponentName(found.activityInfo.packageName,
                            found.activityInfo.name);
                }
            }
            Logger.printDebug(() -> "lens: the Google app shares pictures, but not to Lens");
            return null;
        } catch (Throwable ex) {
            Logger.printDebug(() -> "lens: could not ask about Lens (" + ex + ")");
            return null;
        }
    }

    /** @return The content uri the picture was written to, or null where it could not be. */
    @Nullable
    private static Uri fetched(Context context, String address, String kind) {
        HttpURLConnection asking = null;
        try {
            File cache = context.getExternalCacheDir();
            if (cache == null) {
                Logger.printInfo(() -> "lens: no external cache to put the picture in");
                return null;
            }
            File where = new File(cache, "lens");
            if (!where.isDirectory() && !where.mkdirs()) {
                return null;
            }
            // One file, rewritten each time: a picture handed to Lens is of no use afterwards,
            // and this way nothing accumulates in the reader's storage.
            File file = new File(where, "search" + endingOf(kind));

            asking = (HttpURLConnection) new URL(address).openConnection();
            asking.setConnectTimeout(10000);
            asking.setReadTimeout(20000);
            asking.setInstanceFollowRedirects(true);
            final int answered = asking.getResponseCode();
            if (answered != HttpURLConnection.HTTP_OK) {
                Logger.printInfo(() -> "lens: " + address + " answered " + answered);
                return null;
            }

            long written = 0;
            try (InputStream reading = asking.getInputStream();
                 OutputStream writing = new FileOutputStream(file)) {
                byte[] block = new byte[16384];
                int read;
                while ((read = reading.read(block)) > 0) {
                    written += read;
                    if (written > TOO_BIG) {
                        Logger.printInfo(() -> "lens: the picture is too big to hand over");
                        return null;
                    }
                    writing.write(block, 0, read);
                }
            }

            final long size = written;
            Logger.printDebug(() -> "lens: " + size + " bytes ready for Lens");
            return shareable(context, file);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "lens: could not get the picture ready: " + ex);
            return null;
        } finally {
            if (asking != null) {
                asking.disconnect();
            }
        }
    }

    /**
     * Builds the content uri for a file the app's own {@code FileProvider} publishes.
     *
     * <p><b>{@code FileProvider.getUriForFile} cannot be called:</b> the app declares the
     * provider in its manifest but never calls that helper itself, so R8 stripped the static and
     * reaching for it throws {@code NoSuchMethodError} at runtime. The uri is therefore built by
     * hand, which is only a matter of knowing the published name and the path under its root.
     *
     * <p>The published paths are <code>external-cache-path</code> and <code>external-path</code>,
     * <b>both carrying the name {@code external_files}</b>, so which root that name resolves to
     * depends on the order androidx happens to load them in. Rather than reason about it, each
     * candidate is opened through the resolver before being offered — whichever actually answers
     * is the one handed over, and if neither does the caller falls back.
     *
     * @return A uri the provider answers for, or null where neither candidate resolves.
     */
    @Nullable
    public static Uri shareable(Context context, File file) {
        String authority = providerIn(context);
        if (authority == null) {
            Logger.printInfo(() -> "lens: the app publishes no file provider");
            return null;
        }
        File[] roots = {Environment.getExternalStorageDirectory(), context.getExternalCacheDir()};
        for (File root : roots) {
            Uri candidate = under(authority, root, file);
            if (candidate == null) {
                continue;
            }
            try (InputStream reading = context.getContentResolver()
                    .openInputStream(candidate)) {
                if (reading != null) {
                    Logger.printDebug(() -> "lens: the provider answers for " + candidate);
                    return candidate;
                }
            } catch (Throwable ex) {
                Logger.printDebug(() -> "lens: not " + candidate + " (" + ex + ")");
            }
        }
        return null;
    }

    /**
     * Finds the authority the app's own file provider answers for.
     *
     * <p><b>It is not safe to assume {@code getPackageName() + ".provider"}.</b> That holds for
     * the package the patches are written against, and stops holding the moment the package is
     * renamed without the provider being renamed with it — which a clone patch may or may not
     * do, and which another bundle's own package-name patch may do instead. The guess then names
     * an authority nothing answers for, every candidate uri fails, and the picture quietly goes
     * to a browser instead of to Lens. Measured: a build whose package had been changed fell back
     * every time while an unrenamed one worked.
     *
     * <p>So it is read off the manifest as it actually stands, by the provider's class rather
     * than by its authority, which is the thing being renamed.
     *
     * @return The authority, or null where there is no such provider to hand anything to.
     */
    @Nullable
    private static String providerIn(Context context) {
        try {
            PackageInfo about = context.getPackageManager().getPackageInfo(
                    context.getPackageName(), PackageManager.GET_PROVIDERS);
            ProviderInfo loosely = null;
            for (ProviderInfo provider : about.providers == null
                    ? new ProviderInfo[0] : about.providers) {
                if (provider == null || provider.authority == null || provider.name == null) {
                    continue;
                }
                if (THE_FILE_PROVIDER.equals(provider.name)) {
                    return provider.authority;
                }
                if (loosely == null && provider.name.endsWith("FileProvider")) {
                    loosely = provider;
                }
            }
            // A subclass of it, or one shaded under another name, rather than nothing at all.
            return loosely == null ? null : loosely.authority;
        } catch (Throwable ex) {
            Logger.printInfo(() -> "lens: could not read the file providers: " + ex);
            return null;
        }
    }

    /** @return That file addressed under the given root, or null where it is not beneath it. */
    @Nullable
    private static Uri under(String authority, @Nullable File root, File file) {
        if (root == null) {
            return null;
        }
        String beneath = root.getAbsolutePath();
        String whole = file.getAbsolutePath();
        if (!whole.startsWith(beneath.endsWith("/") ? beneath : beneath + "/")) {
            return null;
        }
        Uri.Builder built = new Uri.Builder().scheme("content").authority(authority)
                .appendPath(PUBLISHED_AS);
        for (String step : whole.substring(beneath.length()).split("/")) {
            if (!step.isEmpty()) {
                built.appendPath(step);
            }
        }
        return built.build();
    }

    /** @return Whether the Google app took it. */
    private static boolean handedOver(Context context, Uri held, String kind, ComponentName lens) {
        try {
            Intent toLens = new Intent(SENDING);
            toLens.setType(kind);
            toLens.setComponent(lens);
            // Exactly what the share sheet sends: the picture as the stream extra, and the same
            // uri as clip data, which is what carries the read grant across to the other app.
            toLens.putExtra(Intent.EXTRA_STREAM, held);
            toLens.setClipData(ClipData.newUri(context.getContentResolver(), "picture", held));
            toLens.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            toLens.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(toLens);
            Logger.printDebug(() -> "lens: handed the picture to " + lens.flattenToShortString());
            return true;
        } catch (Throwable ex) {
            // ActivityNotFoundException where the Google app is absent, too old to declare the
            // action, or not visible to us. All of them are ordinary rather than a failure.
            Logger.printInfo(() -> "lens: Lens would not take it (" + ex + ")");
            return false;
        }
    }

    /** @return The type Lens should be told, or null where it does not take this kind. */
    @Nullable
    private static String kindOf(String address) {
        if (address == null) {
            return null;
        }
        String path = address.toLowerCase(Locale.ROOT);
        int asks = path.indexOf('?');
        if (asks > 0) {
            path = path.substring(0, asks);
        }
        if (path.endsWith(".png")) {
            return "image/png";
        }
        if (path.endsWith(".jpg") || path.endsWith(".jpeg")) {
            return "image/jpeg";
        }
        if (path.endsWith(".heic")) {
            return "image/heic";
        }
        // A gif, a webp, or an address with no ending at all. Lens declares none of those, and
        // guessing would hand it something it refuses after the reader has already waited.
        return null;
    }

    private static String endingOf(String kind) {
        for (String taken : TAKEN) {
            if (taken.equals(kind)) {
                return "." + kind.substring("image/".length());
            }
        }
        return ".img";
    }
}
