package app.hagiahaya.extension.pepper;

import android.app.Activity;
import android.content.Context;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.Nullable;

import app.hagiahaya.extension.pepper.settings.Settings;

import java.net.HttpURLConnection;
import java.net.URL;

import app.hagiahaya.extension.shared.Logger;

@SuppressWarnings("unused")
public final class SanitizeDealLinksPatch {

    /**
     * Responses from 300 up to this are redirects.
     */
    private static final int HTTP_FIRST_CLIENT_ERROR = 400;

    private static final String VISIT_PATH_PREFIX = "/visit/";

    /**
     * Query parameter of Pepper's affiliate redirect holding the link to the store.
     */
    private static final String STORE_LINK_PARAMETER = "url";

    private static final int TIMEOUT_MILLISECONDS = 5000;

    private static final Handler mainThreadHandler = new Handler(Looper.getMainLooper());

    /**
     * Link the extension is opening with the original method, which must not be intercepted.
     * Only accessed on the main thread.
     */
    private static String linkBeingOpened;

    /**
     * Injection point. Called on the main thread before a link is opened in a Custom Tab.
     *
     * @return If the extension opens the link instead.
     */
    public static boolean openLinkInCustomTab(Context context, String link) {
        return openStoreLink(context, link, false, null);
    }

    /**
     * Injection point. Called on the main thread before a link is opened in a browser.
     *
     * @return If the extension opens the link instead.
     */
    public static boolean openLinkInBrowser(Context context, String link) {
        return openStoreLink(context, link, true, null);
    }

    /**
     * Injection point. Called when the screen that opens links to the website is created.
     * The app opens the links of the description and the comments of a deal with it.
     *
     * @return If the extension opens the link instead. It finishes the screen once the link is open.
     */
    public static boolean openDispatchedLink(Activity activity) {
        try {
            Uri link = activity.getIntent().getData();
            return link != null && openStoreLink(activity, link.toString(), true, activity::finish);
        } catch (Exception ex) {
            Logger.printException(() -> "openDispatchedLink failure", ex);
        }

        return false;
    }

    /**
     * Opens a link in a Custom Tab with the original method. Code is added during patching.
     */
    public static void openInCustomTab(Context context, String link) {
    }

    /**
     * Opens a link in a browser with the original method. Code is added during patching.
     */
    public static void openInBrowser(Context context, String link) {
    }

    /**
     * @param onOpened Runs on the main thread after the link is opened, or null.
     */
    private static boolean openStoreLink(Context context, String link, boolean inBrowser,
                                         @Nullable Runnable onOpened) {
        try {
            if (link == null || link.equals(linkBeingOpened)
                    || !Settings.isEnabled(Settings.SANITIZE_DEAL_LINKS)) {
                return false;
            }

            Uri uri = Uri.parse(link);
            String path = uri.getPath();
            if (!Links.isPepperLink(uri) || path == null || !path.startsWith(VISIT_PATH_PREFIX)) {
                return false;
            }

            // The query only identifies the user and tracks where the deal was opened from.
            String visitLink = uri.buildUpon().clearQuery().build().toString();

            new Thread(() -> {
                String storeLink = null;
                try {
                    storeLink = getStoreLink(visitLink);
                } catch (Exception ex) {
                    Logger.printException(() -> "Failed to get the store link of: " + visitLink, ex);
                }

                String linkToOpen = storeLink != null ? storeLink : visitLink;
                mainThreadHandler.post(() -> {
                    open(context, linkToOpen, inBrowser);
                    if (onOpened != null) {
                        onOpened.run();
                    }
                });
            }).start();

            return true;
        } catch (Exception ex) {
            Logger.printException(() -> "openStoreLink failure", ex);
        }

        return false;
    }

    /**
     * @return The link to the store Pepper's visit link redirects to,
     *         or null if it does not redirect to one.
     */
    @Nullable
    private static String getStoreLink(String visitLink) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(visitLink).openConnection();
        try {
            connection.setInstanceFollowRedirects(false);
            connection.setUseCaches(false);
            connection.setConnectTimeout(TIMEOUT_MILLISECONDS);
            connection.setReadTimeout(TIMEOUT_MILLISECONDS);
            // Pepper refuses requests without a user agent.
            connection.setRequestProperty("User-Agent", System.getProperty("http.agent"));

            final int responseCode = connection.getResponseCode();
            String location = connection.getHeaderField("Location");
            if (responseCode < HttpURLConnection.HTTP_MULT_CHOICE || responseCode >= HTTP_FIRST_CLIENT_ERROR || location == null) {
                return null;
            }

            // Pepper redirects to its affiliate redirect, such as
            // https://path.pepper.pl/pepper-pl/redirect?url=<store link>&product=<id>&tag=eugc,
            // which then adds the affiliate parameters to the store link.
            Uri locationUri = Uri.parse(location);
            String storeLink = Links.isPepperLink(locationUri)
                    ? locationUri.getQueryParameter(STORE_LINK_PARAMETER)
                    : location;

            return Links.sanitizeWebLink(storeLink);
        } finally {
            connection.disconnect();
        }
    }

    private static void open(Context context, String link, boolean inBrowser) {
        linkBeingOpened = link;
        try {
            if (inBrowser) {
                openInBrowser(context, link);
            } else {
                openInCustomTab(context, link);
            }
        } catch (Exception ex) {
            Logger.printException(() -> "Failed to open: " + link, ex);
        } finally {
            linkBeingOpened = null;
        }
    }
}
