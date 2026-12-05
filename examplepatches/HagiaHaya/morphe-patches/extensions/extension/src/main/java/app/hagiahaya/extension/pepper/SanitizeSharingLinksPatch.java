package app.hagiahaya.extension.pepper;

import app.hagiahaya.extension.pepper.settings.Settings;

import app.hagiahaya.extension.shared.Logger;

@SuppressWarnings("unused")
public final class SanitizeSharingLinksPatch {

    /**
     * Injection point. Called when the link to share a thread is read from the API response.
     *
     * @param threadUrl     Address of the thread on the website.
     * @param shareableLink Link that redirects to the thread through the Adjust tracking service.
     * @return The thread address without tracking parameters,
     *         or the shareable link if the thread address is missing.
     */
    public static String getThreadShareUrl(String threadUrl, String shareableLink) {
        if (!Settings.isEnabled(Settings.SANITIZE_SHARING_LINKS)) {
            return shareableLink;
        }

        try {
            String sanitizedThreadUrl = Links.sanitizeWebLink(threadUrl);
            if (sanitizedThreadUrl != null) {
                return sanitizedThreadUrl;
            }
        } catch (Exception ex) {
            Logger.printException(() -> "getThreadShareUrl failure", ex);
        }

        return shareableLink;
    }
}
