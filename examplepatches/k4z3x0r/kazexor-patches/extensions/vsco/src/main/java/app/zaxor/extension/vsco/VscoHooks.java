// extensions/vsco/src/main/java/app/zaxor/extension/vsco/VscoHooks.java
package app.zaxor.extension.vsco;

import android.app.DownloadManager;
import android.content.Context;
import android.net.Uri;
import android.os.Environment;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@SuppressWarnings("unused")
public final class VscoHooks {
    private static final Set<String> UPSELL_ID_NAMES = new HashSet<>(Arrays.asList(
            "edit_upsell_banner", "upsell_banner_cta_button", "preset_promo_button",
            "suggested_users_carousel", "suggestions_from_follow_list",
            "recipes_manager_upsell_layout", "studio_upsell_background", "btn_start_membership"
    ));

    private static volatile String lastMediaUrl = "";
    private static volatile String lastProfileUrl = "";

    private VscoHooks() {}

    public static boolean isDownloadPostsActive() {
        return VscoSettings.isFeatureActive(VscoPatchFeature.DOWNLOAD_POSTS);
    }

    public static boolean isDownloadProfileActive() {
        return VscoSettings.isFeatureActive(VscoPatchFeature.DOWNLOAD_PROFILE_PHOTOS);
    }

    public static boolean isHideUpsellsActive() {
        return VscoSettings.isFeatureActive(VscoPatchFeature.HIDE_UPSELLS_SUGGESTIONS);
    }

    public static String getLastMediaUrl() { return lastMediaUrl; }
    public static String getLastProfileUrl() { return lastProfileUrl; }

    public static void onMediaDetailBound(Object detailView, Object imageModel) {
        if (!isDownloadPostsActive() || imageModel == null) return;
        String url = extractOriginalMediaUrl(imageModel);
        if (url != null && !url.isEmpty()) {
            lastMediaUrl = normalizeOriginalUrl(url);
            VscoLogger.info("Captured VSCO media URL");
        }
    }

    public static void onBottomMenuShown(Object detailView, Object menuState) {
        if (!isDownloadPostsActive() || !(detailView instanceof View)) return;
        String url = lastMediaUrl;
        if (url != null && !url.isEmpty()) {
            Context ctx = ((View) detailView).getContext();
            if (ctx != null) {
                enqueueDownload(ctx, url, "vsco_x0r_" + System.currentTimeMillis() + ".jpg");
            }
        }
    }

    public static void onProfileHeaderBound(Object holder, Object userOrUrl) {
        if (!isDownloadProfileActive() || userOrUrl == null) return;
        String url = userOrUrl instanceof String ? (String) userOrUrl : extractOriginalMediaUrl(userOrUrl);
        if (url != null && !url.isEmpty()) {
            lastProfileUrl = normalizeOriginalUrl(url);
        }
    }

    public static String normalizeOriginalUrl(String raw) {
        if (raw == null || raw.isEmpty()) return "";
        String url = raw.trim();
        if (url.startsWith("//")) url = "https:" + url;
        else if (!url.startsWith("http://") && !url.startsWith("https://")) url = "https://" + url;
        int q = url.indexOf('?');
        return q > 0 ? url.substring(0, q) : url;
    }

    private static String extractOriginalMediaUrl(Object model) {
        for (String name : new String[]{"getResponsiveUrl", "getImageUrl", "getUrl", "getProfileImageUrl", "getAvatarUrl"}) {
            try {
                Method m = model.getClass().getMethod(name);
                Object v = m.invoke(model);
                if (v instanceof String && !((String) v).isEmpty()) return (String) v;
            } catch (Throwable ignored) {}
        }
        return null;
    }

    public static boolean enqueueDownload(Context ctx, String url, String filename) {
        if (ctx == null || url == null || url.isEmpty()) return false;
        try {
            DownloadManager dm = (DownloadManager) ctx.getSystemService(Context.DOWNLOAD_SERVICE);
            if (dm == null) return false;
            DownloadManager.Request req = new DownloadManager.Request(Uri.parse(url));
            req.setTitle(filename);
            req.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            req.setDestinationInExternalPublicDir(Environment.DIRECTORY_PICTURES, "VSCO_X0R/" + filename);
            dm.enqueue(req);
            Toast.makeText(ctx, VscoI18n.t("Downloading original media...", "Đang tải ảnh gốc..."), Toast.LENGTH_SHORT).show();
            return true;
        } catch (Throwable e) {
            VscoLogger.warn("Download enqueue failed", e);
            return false;
        }
    }

    public static void hideUpsellViews(View root) {
        if (root == null || !isHideUpsellsActive()) return;
        try {
            Context ctx = root.getContext();
            if (ctx == null || ctx.getResources() == null) return;
            String pkg = ctx.getPackageName();
            for (String idName : UPSELL_ID_NAMES) {
                int id = ctx.getResources().getIdentifier(idName, "id", pkg);
                if (id != 0) {
                    View target = root.findViewById(id);
                    if (target != null && target.getVisibility() != View.GONE) {
                        target.setVisibility(View.GONE);
                    }
                }
            }
        } catch (Throwable ignored) {}
    }
}
