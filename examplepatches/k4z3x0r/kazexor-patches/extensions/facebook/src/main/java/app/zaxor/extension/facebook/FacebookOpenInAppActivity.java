// extensions/facebook/src/main/java/app/zaxor/extension/facebook/FacebookOpenInAppActivity.java
// Java / Android API 26+ / Share target routing shared facebook.com / fb.watch URLs into Facebook's IntentUriHandler

package app.zaxor.extension.facebook;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import java.util.Locale;

@SuppressWarnings("unused")
public final class FacebookOpenInAppActivity extends Activity {

    private static final String INTENT_URI_HANDLER = "com.facebook.katana.IntentUriHandler";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            String shared = extractFacebookUrl(getIntent());
            if (shared == null) {
                Toast.makeText(this,
                        FacebookI18n.t("Không tìm thấy liên kết Facebook hợp lệ", "No valid Facebook link found"),
                        Toast.LENGTH_SHORT).show();
            } else {
                String clean = FacebookHooks.sanitizeSharedUrl(shared);
                String verified = validateAndUpgradeFacebookUrl(clean);
                if (verified == null) {
                    Toast.makeText(this,
                            FacebookI18n.t("Không tìm thấy liên kết Facebook hợp lệ", "No valid Facebook link found"),
                            Toast.LENGTH_SHORT).show();
                } else {
                    Intent view = new Intent(Intent.ACTION_VIEW, Uri.parse(verified));
                    view.setClassName(getPackageName(), INTENT_URI_HANDLER);
                    view.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(view);
                    FacebookLogger.recordHit("open_in_facebook_share");
                }
            }
        } catch (Throwable ignored) {}
        finish();
    }

    static String validateAndUpgradeFacebookUrl(String cand) {
        if (cand == null || cand.isEmpty() || cand.length() > 2048) return null;
        if (cand.indexOf('\\') >= 0) return null;
        for (int i = 0; i < cand.length(); i++) {
            char c = cand.charAt(i);
            if (c < 0x20 || c == 0x7F) return null;
        }
        try {
            Uri u = Uri.parse(cand);
            String scheme = u.getScheme();
            if (!"https".equalsIgnoreCase(scheme) && !"http".equalsIgnoreCase(scheme)) return null;
            if (u.getUserInfo() != null && !u.getUserInfo().isEmpty()) return null;
            String host = u.getHost();
            if (host == null) return null;
            String hl = host.toLowerCase(Locale.ROOT);
            if (hl.equals("facebook.com") || hl.endsWith(".facebook.com")
                    || hl.equals("fb.watch") || hl.equals("fb.com") || hl.endsWith(".fb.com")) {
                if ("http".equalsIgnoreCase(scheme)) {
                    return "https" + cand.substring(4);
                }
                return cand;
            }
        } catch (Throwable ignored) {}
        return null;
    }

    static String extractFacebookUrl(Intent intent) {
        if (intent == null) return null;
        String text = intent.getStringExtra(Intent.EXTRA_TEXT);
        if (text == null || text.trim().isEmpty()) {
            Uri data = intent.getData();
            text = data != null ? data.toString() : null;
        }
        if (text == null) return null;
        int idx = 0;
        while ((idx = text.indexOf("http", idx)) >= 0) {
            int end = idx;
            while (end < text.length() && !Character.isWhitespace(text.charAt(end))) end++;
            String cand = text.substring(idx, end);
            String valid = validateAndUpgradeFacebookUrl(cand);
            if (valid != null) return valid;
            idx = end;
        }
        return null;
    }
}
