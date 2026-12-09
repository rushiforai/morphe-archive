// extensions/facebook/src/main/java/app/zaxor/extension/facebook/FacebookShareToChatsActivity.java
// Java / Android API 26+ / Share target forwarding Android shared links & media into Facebook's built-in Chats

package app.zaxor.extension.facebook;

import android.app.Activity;
import android.content.ClipData;
import android.content.Intent;
import android.content.pm.ProviderInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.widget.Toast;

@SuppressWarnings("unused")
public final class FacebookShareToChatsActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            FacebookSettings.init(this);
            if (!FacebookSettings.isFeatureActive(FacebookPatchFeature.SHARE_TO_FACEBOOK_CHATS)) {
                Toast.makeText(this,
                        FacebookI18n.t("Chia sẻ vào Chat Facebook đang tắt trong X0R Settings", "Share to Facebook Chats is disabled in X0R Settings"),
                        Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            // Respect App Lock before forwarding any external share into private Facebook Chats.
            if (FacebookAppLock.isCurrentlyLocked()) {
                Toast.makeText(this,
                        FacebookI18n.t("Mở khóa Facebook X0R trước khi chia sẻ vào Chat", "Unlock Facebook X0R before sharing to Chats"),
                        Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            Intent in = getIntent();
            if (in != null) {
                Intent chats = new Intent(Intent.ACTION_VIEW, Uri.parse("fb://messaging"));
                chats.setPackage(getPackageName());
                chats.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

                // Pass sanitized text via Intent extra without silently hijacking system clipboard.
                String text = in.getStringExtra(Intent.EXTRA_TEXT);
                if (text != null && !text.trim().isEmpty()) {
                    String clean = FacebookHooks.sanitizeSharedUrl(text.trim());
                    chats.putExtra(Intent.EXTRA_TEXT, clean);
                }

                // Confused-deputy defense: only forward external content:// URIs explicitly read-granted
                // by the caller in ClipData (AMS enforces caller read grants on ClipData, never EXTRA_STREAM)
                // and NEVER owned by Facebook's own package/authorities or using userId@ authority prefixes.
                Uri streamUri = extractStreamUri(in);
                boolean callerGrantedRead = (in.getFlags() & Intent.FLAG_GRANT_READ_URI_PERMISSION) != 0;
                if (streamUri != null
                        && callerGrantedRead
                        && isUriInClipData(in, streamUri)
                        && isSafeExternalContentUri(streamUri)) {
                    chats.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    chats.setClipData(ClipData.newRawUri("fb_chat_media", streamUri));
                    chats.putExtra(Intent.EXTRA_STREAM, streamUri);
                }
                startActivity(chats);
                Toast.makeText(this,
                        FacebookI18n.t("Đang mở Chat Facebook...", "Opening Facebook Chats..."),
                        Toast.LENGTH_SHORT).show();
                FacebookLogger.recordHit("share_to_fb_chats");
            }
        } catch (Throwable ignored) {}
        finish();
    }

    private Uri extractStreamUri(Intent in) {
        try {
            if (Build.VERSION.SDK_INT >= 33) {
                java.lang.reflect.Method m = Intent.class.getMethod("getParcelableExtra", String.class, Class.class);
                Object v = m.invoke(in, Intent.EXTRA_STREAM, Uri.class);
                return (v instanceof Uri) ? (Uri) v : null;
            }
            @SuppressWarnings("deprecation")
            android.os.Parcelable p = in.getParcelableExtra(Intent.EXTRA_STREAM);
            return (p instanceof Uri) ? (Uri) p : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean isUriInClipData(Intent in, Uri target) {
        if (in == null || target == null) return false;
        ClipData clip = in.getClipData();
        if (clip == null) return false;
        for (int i = 0; i < clip.getItemCount(); i++) {
            ClipData.Item item = clip.getItemAt(i);
            Uri u = item != null ? item.getUri() : null;
            if (target.equals(u)) return true;
        }
        return false;
    }

    private boolean isSafeExternalContentUri(Uri uri) {
        if (uri == null || !"content".equalsIgnoreCase(uri.getScheme())) return false;
        String userInfo = uri.getUserInfo();
        if (userInfo != null && !userInfo.isEmpty()) return false;
        String auth = uri.getAuthority();
        if (auth == null || auth.isEmpty() || auth.indexOf('@') >= 0) return false;
        String myPkg = getPackageName();
        if (auth.equalsIgnoreCase(myPkg) || auth.toLowerCase(java.util.Locale.ROOT).startsWith(myPkg.toLowerCase(java.util.Locale.ROOT) + ".")) {
            return false;
        }
        try {
            ProviderInfo pi = getPackageManager().resolveContentProvider(auth, 0);
            if (pi != null && myPkg.equals(pi.packageName)) {
                return false;
            }
        } catch (Throwable ignored) {
            return false;
        }
        return true;
    }
}
