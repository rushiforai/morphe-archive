/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Modified by lavinhoque33, 2026-11-13
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.youtube.patches;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Build;
import android.os.IBinder;
import android.os.RemoteException;

import androidx.annotation.Nullable;

import java.util.Base64;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

import app.morphe.extension.shared.runtime.MusicTargetProtocol;
import app.morphe.extension.shared.runtime.RuntimeClient;
import app.morphe.extension.shared.runtime.RuntimeProtocol;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.utils.ProtoNode;
import app.morphe.extension.youtube.settings.Settings;

@SuppressWarnings("unused")
public class OverrideYouTubeMusicButtonsPatch {

    private static final String YOUTUBE_MUSIC_PACKAGE_NAME = "com.google.android.apps.youtube.music";
    private static final String HIJACK_FLAG = "morphe_hijacked";
    private static final String YOUTUBE_MUSIC_HOME = "https://music.youtube.com/";
    private static final int URI_GRANT_FLAGS = Intent.FLAG_GRANT_READ_URI_PERMISSION
            | Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
            | Intent.FLAG_GRANT_PREFIX_URI_PERMISSION;

    private static final Pattern VIDEO_ID_PATTERN = Pattern.compile("[A-Za-z0-9_-]{11}");

    private static MusicTargetConnection connection; // Main thread only.
    private static volatile IBinder musicTargetEndpoint;

    public static boolean isPatchIncluded() {
        return false; // Replaced by the patcher.
    }

    public static void runtimeReady(Context context) {
        if (connection != null || !RuntimeClient.status().discovery || !usesMountedDiscovery(context)
                || !RuntimeProtocol.trusted(context, RuntimeProtocol.PACKAGE)) return;

        Context application = context.getApplicationContext();
        MusicTargetConnection nextConnection = new MusicTargetConnection(application);
        Intent intent = new Intent()
                .setComponent(new ComponentName(RuntimeProtocol.PACKAGE, MusicTargetProtocol.SERVICE));
        try {
            if (application.bindService(intent, nextConnection, Context.BIND_AUTO_CREATE)) {
                connection = nextConnection;
            } else {
                application.unbindService(nextConnection);
            }
        } catch (SecurityException exception) {
            Logger.printDebug(() -> "Music target service could not be bound");
        }
    }

    private static final class MusicTargetConnection implements ServiceConnection {
        private final Context application;

        private MusicTargetConnection(Context application) {
            this.application = application;
        }

        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            if (connection == this) musicTargetEndpoint = service;
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            if (connection == this) musicTargetEndpoint = null;
        }

        @Override
        public void onBindingDied(ComponentName name) {
            if (close()) runtimeReady(application);
        }

        @Override
        public void onNullBinding(ComponentName name) {
            close();
        }

        private boolean close() {
            if (connection != this) return false;

            musicTargetEndpoint = null;
            connection = null;
            application.unbindService(this);
            return true;
        }
    }

    private static boolean usesMountedDiscovery(@Nullable Context context) {
        return Build.VERSION.SDK_INT >= 30 && context != null && RuntimeClient.isMounted(context)
                && RuntimeProtocol.YOUTUBE.equals(context.getPackageName());
    }

    private static String getTargetPackageName() {
        return Settings.MORPHE_MUSIC_PACKAGE_NAME.get().trim();
    }

    private static Intent hijackIntent(Intent intent) {
        Context context = Utils.getContext();
        if (usesMountedDiscovery(context)) {
            Uri data = intent.getData();
            if (data != null && !MusicTargetProtocol.isMusicLink(data.toString())) data = null;
            return hijackMountedIntent(context, intent, data);
        }

        String target = getTargetPackageName();
        PackageManager pm = context.getPackageManager();
        Intent launchIntent = pm.getLaunchIntentForPackage(target);

        if (launchIntent == null) {
            intent.setData(Uri.parse(YOUTUBE_MUSIC_HOME));
            intent.setPackage(null);
            intent.setComponent(null);
            return intent;
        }

        Uri data = intent.getData();
        String uriString = data != null ? data.toString() : "";
        boolean isPlayStoreLink = uriString.contains("play.google.com") || uriString.startsWith("market://");
        if (isPlayStoreLink) {
            data = null;
        }

        String action = launchIntent.getAction();
        ComponentName component = launchIntent.getComponent();

        if (data != null) {
            ComponentName linkHandler = resolveLinkHandler(pm, target, data);
            if (linkHandler == null) {
                // Third-party clients usually only handle regular YouTube Music links.
                Uri watchUri = getWatchUri(data);
                if (watchUri != null) {
                    Logger.printDebug(() -> "Rewriting link to: " + watchUri);
                    data = watchUri;
                    linkHandler = resolveLinkHandler(pm, target, data);
                }
            }

            // Some clients only read the link of a view intent.
            action = Intent.ACTION_VIEW;
            if (linkHandler != null) {
                component = linkHandler;
            }
        }

        intent.setAction(action);
        intent.setComponent(component);
        intent.setPackage(target);
        intent.putExtra(HIJACK_FLAG, true);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.setData(data);

        return intent;
    }

    private static Intent hijackMountedIntent(Context context, Intent intent, @Nullable Uri data) {
        String originalUrl = data == null ? null : data.toString();
        Uri watch = data == null ? null : getWatchUri(data);
        if (watch == null && data != null && "vnd.youtube.music".equals(data.getScheme())
                && "/watch".equals(data.getPath())) {
            String videoId = data.getQueryParameter("v");
            if (videoId != null && VIDEO_ID_PATTERN.matcher(videoId).matches()) {
                watch = Uri.parse(MusicTargetProtocol.WATCH_URL + videoId);
            }
        }
        String watchUrl = watch == null || watch.equals(data) ? null : watch.toString();

        MusicTargetProtocol.Target target = null;
        String packageName = getTargetPackageName();
        if (MusicTargetProtocol.isTargetPackage(packageName)) {
            target = MusicTargetProtocol.find(context.getPackageManager(), packageName, originalUrl, watchUrl);
            IBinder endpoint = musicTargetEndpoint;
            if (target == null && endpoint != null && RuntimeClient.status().discovery) {
                try {
                    target = MusicTargetProtocol.lookup(endpoint, packageName, originalUrl, watchUrl);
                } catch (RemoteException | SecurityException exception) {
                    Logger.printDebug(() -> "Music target lookup unavailable");
                }
            }
        }

        return applyMountedRoute(intent, data, watch, target);
    }

    static Intent applyMountedRoute(
            Intent intent, @Nullable Uri original, @Nullable Uri watch, @Nullable MusicTargetProtocol.Target target) {
        // Resolve with the same action, data and categories used for the scoped lookup.
        intent.setSelector(null);
        Set<String> categories = intent.getCategories();
        if (categories != null) {
            for (String category : categories.toArray(new String[0])) intent.removeCategory(category);
        }
        intent.setClipData(null);
        intent.setFlags((intent.getFlags() & ~URI_GRANT_FLAGS) | Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.putExtra(HIJACK_FLAG, true);

        if (target == null) {
            Uri browserLink = original != null && "https".equals(original.getScheme()) ? original : watch;
            return intent.setComponent(null).setPackage(null).setAction(Intent.ACTION_VIEW)
                    .setData(browserLink == null ? Uri.parse(YOUTUBE_MUSIC_HOME) : browserLink);
        }

        intent.setPackage(target.launcher.getPackageName());
        if (!target.handlesLink()) {
            // Modern Android can reject an explicit VIEW intent that does not match the launcher's filter.
            intent.setComponent(target.launcher);
            return intent.setAction(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setData(null);
        }

        // Keep link matches implicit within the selected app so Android can show its resolver.
        return intent.setComponent(null).setAction(Intent.ACTION_VIEW)
                .setData(target.useWatchLink() ? watch : original);
    }

    private static boolean isMusicStoreListing(Uri uri) {
        String authority = uri.getEncodedAuthority();
        if (("market".equals(uri.getScheme()) && "details".equals(authority))
                || ("https".equals(uri.getScheme()) && "play.google.com".equals(authority)
                && "/store/apps/details".equals(uri.getEncodedPath()))) {
            return YOUTUBE_MUSIC_PACKAGE_NAME.equals(uri.getQueryParameter("id"));
        }
        return false;
    }

    /**
     * @return The activity of the package that handles the link, or null if none or several do.
     */
    @Nullable
    private static ComponentName resolveLinkHandler(PackageManager pm, String packageName, Uri data) {
        Intent viewIntent = new Intent(Intent.ACTION_VIEW, data);
        viewIntent.setPackage(packageName);
        ResolveInfo resolveInfo = pm.resolveActivity(viewIntent, PackageManager.MATCH_DEFAULT_ONLY);
        if (resolveInfo == null || resolveInfo.activityInfo == null
                || !packageName.equals(resolveInfo.activityInfo.packageName)) {
            return null;
        }

        return new ComponentName(resolveInfo.activityInfo.packageName, resolveInfo.activityInfo.name);
    }

    /**
     * YouTube links to a song as 'vnd.youtube.music://music.youtube.com/?ybp=...',
     * where 'ybp' is a Base64 encoded proto message containing the video id.
     *
     * @return The regular YouTube Music link of the song, or null if the link has no video id.
     */
    @Nullable
    private static Uri getWatchUri(Uri data) {
        try {
            if (!data.isHierarchical()) return null;
            String ybp = data.getQueryParameter("ybp");
            if (ybp == null) return null;

            String videoId = decodeVideoId(ybp);
            if (videoId != null) {
                return Uri.parse(MusicTargetProtocol.WATCH_URL + videoId);
            }
        } catch (Exception ex) {
            Logger.printException(() -> "getWatchUri failure", ex);
        }

        return null;
    }

    @Nullable
    static String decodeVideoId(String ybp) {
        try {
            // Both alphabets occur in links. Unpadded Base64 is valid too.
            byte[] bytes = Base64.getDecoder().decode(ybp.replace('-', '+').replace('_', '/'));
            List<ProtoNode> message = ProtoNode.parse(bytes);
            if (message == null) return null;

            for (ProtoNode node : ProtoNode.textNodes(message)) {
                String text = node.getText();
                if (text != null && VIDEO_ID_PATTERN.matcher(text).matches()) {
                    return text;
                }
            }
        } catch (IllegalArgumentException ex) {
            return null;
        }
        return null;
    }

    /**
     * Injection point.
     * <p>
     * Before Android 11, YouTube opens a YouTube Music link only if YouTube Music is installed,
     * and otherwise opens the Play Store page of YouTube Music. The target app is reported as
     * YouTube Music, so the link is opened and then redirected to the target app.
     */
    public static ApplicationInfo getApplicationInfo(PackageManager packageManager, String packageName, int flags)
            throws PackageManager.NameNotFoundException {
        if (Settings.OVERRIDE_YOUTUBE_MUSIC_BUTTONS.get() && YOUTUBE_MUSIC_PACKAGE_NAME.equals(packageName)) {
            String target = getTargetPackageName();
            if (packageManager.getLaunchIntentForPackage(target) != null) {
                return packageManager.getApplicationInfo(target, flags);
            }
        }

        return packageManager.getApplicationInfo(packageName, flags);
    }

    public static Intent overrideSetPackage(Intent intent, String packageName) {
        if (intent == null) return null;

        if (!Settings.OVERRIDE_YOUTUBE_MUSIC_BUTTONS.get()) {
            return intent.setPackage(packageName);
        }

        if (intent.getBooleanExtra(HIJACK_FLAG, false)) {
            return intent;
        }

        if (YOUTUBE_MUSIC_PACKAGE_NAME.equals(packageName)) {
            return hijackIntent(intent);
        }

        return intent.setPackage(packageName);
    }

    public static Intent overrideSetData(Intent intent, Uri uri) {
        if (intent == null) return null;

        boolean redirected = intent.getBooleanExtra(HIJACK_FLAG, false);
        if (uri == null) {
            return redirected && usesMountedDiscovery(Utils.getContext()) ? intent : intent.setData(null);
        }
        if (!Settings.OVERRIDE_YOUTUBE_MUSIC_BUTTONS.get()) return intent.setData(uri);

        String url = uri.toString();
        boolean musicReference = url.contains(YOUTUBE_MUSIC_PACKAGE_NAME) || url.contains("music.youtube.com");
        if (!musicReference) return redirected ? intent : intent.setData(uri);

        Context context = Utils.getContext();
        if (usesMountedDiscovery(context)) {
            // Some stock paths set the package before supplying the link.
            if (MusicTargetProtocol.isMusicLink(url) && (!redirected || !uri.equals(intent.getData()))) {
                return hijackMountedIntent(context, intent, uri);
            }
            if (!redirected && isMusicStoreListing(uri)) return hijackMountedIntent(context, intent, null);

            return redirected ? intent : intent.setData(uri);
        }

        return redirected ? intent : hijackIntent(intent.setData(uri));
    }

    public static Intent overrideSetComponent(Intent intent, ComponentName component) {
        if (intent == null) return null;

        if (!Settings.OVERRIDE_YOUTUBE_MUSIC_BUTTONS.get()) {
            return intent.setComponent(component);
        }

        if (intent.getBooleanExtra(HIJACK_FLAG, false)) {
            return intent;
        }

        if (component != null && YOUTUBE_MUSIC_PACKAGE_NAME.equals(component.getPackageName())) {
            intent.setComponent(component);
            return hijackIntent(intent);
        }

        return intent.setComponent(component);
    }
}
