package app.morphe.extension.torque;

import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.os.Bundle;
import android.preference.CheckBoxPreference;
import android.preference.DialogPreference;
import android.preference.EditTextPreference;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.preference.PreferenceGroup;
import android.preference.PreferenceScreen;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.util.Log;
import android.widget.Toast;

import java.lang.reflect.Method;
import java.util.Locale;

/**
 * Changes the "Data Logging &amp; Upload" settings:
 * <ul>
 *     <li>Greys out Twitter and Facebook logging, which use APIs that no longer exist.</li>
 *     <li>Turns web upload on only once a webserver URL is entered.</li>
 * </ul>
 */
@SuppressWarnings({"unused", "deprecation"})
public final class UploadSettingsPatch {
    private static final String TAG = "morphe: torque";

    private static final String SETTINGS_ACTIVITY = "org.prowl.torque.TorqueSettings";
    private static final String TWITTER_LOGGING_KEY = "tlogtwit";
    private static final String UPLOAD_ENABLED_KEY = "Pupload";
    private static final String UPLOAD_URL_KEY = "PurlUpload";

    private static final String NOT_SUPPORTED = "Not supported";

    /** Mid grey, readable but dimmed on both light and dark themes. */
    private static final int DIMMED_TEXT = 0xFF808080;

    private static boolean registered;

    private UploadSettingsPatch() {
    }

    /** Replaced by the patch. */
    public static boolean isPatchIncluded() {
        return false;
    }

    static synchronized void register(Application application) {
        if (registered) return;
        registered = true;

        application.registerActivityLifecycleCallbacks(new Network.ActivityCallbacks() {
            @Override
            public void onActivityResumed(Activity activity) {
                if (SETTINGS_ACTIVITY.equals(activity.getClass().getName()) && activity instanceof PreferenceActivity) {
                    try {
                        apply((PreferenceActivity) activity);
                    } catch (Exception ex) {
                        Log.e(TAG, "Could not change the upload settings", ex);
                    }
                }
            }
        });
    }

    private static void apply(PreferenceActivity activity) {
        PreferenceScreen root = activity.getPreferenceScreen();
        if (root == null) return;

        disableSocialMedia(root);

        Preference upload = root.findPreference(UPLOAD_ENABLED_KEY);
        Preference url = root.findPreference(UPLOAD_URL_KEY);
        if (upload instanceof CheckBoxPreference && url instanceof EditTextPreference) {
            requireUrl(activity, (CheckBoxPreference) upload, (EditTextPreference) url);
        } else {
            Log.e(TAG, "Web upload settings not found");
        }
    }

    /** The Twitter section, and the Facebook section that follows it. */
    private static void disableSocialMedia(PreferenceScreen root) {
        Preference twitterLogging = root.findPreference(TWITTER_LOGGING_KEY);
        PreferenceGroup screen = twitterLogging == null ? null : parentOf(root, parentOf(root, twitterLogging));
        PreferenceGroup twitter = twitterLogging == null ? null : parentOf(root, twitterLogging);
        if (screen == null) {
            Log.e(TAG, "Twitter settings not found");
            return;
        }

        for (int i = 0; i < screen.getPreferenceCount(); i++) {
            if (screen.getPreference(i) != twitter) continue;

            disable(twitter);
            if (i + 1 < screen.getPreferenceCount() && screen.getPreference(i + 1) instanceof PreferenceGroup) {
                disable((PreferenceGroup) screen.getPreference(i + 1));
            }
            return;
        }
    }

    private static void disable(PreferenceGroup group) {
        for (int i = 0; i < group.getPreferenceCount(); i++) {
            Preference preference = group.getPreference(i);
            if (preference instanceof CheckBoxPreference) ((CheckBoxPreference) preference).setChecked(false);
            preference.setEnabled(false);
            // The theme's text colors do not change when disabled, so dim the text directly.
            preference.setTitle(dimmed(preference.getTitle()));
            preference.setSummary(dimmed(NOT_SUPPORTED));
        }
    }

    private static CharSequence dimmed(CharSequence text) {
        if (text == null) return null;
        SpannableString dimmed = new SpannableString(text.toString());
        dimmed.setSpan(new ForegroundColorSpan(DIMMED_TEXT), 0, dimmed.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return dimmed;
    }

    private static PreferenceGroup parentOf(PreferenceGroup group, Preference child) {
        if (child == null) return null;
        for (int i = 0; i < group.getPreferenceCount(); i++) {
            Preference preference = group.getPreference(i);
            if (preference == child) return group;
            if (preference instanceof PreferenceGroup) {
                PreferenceGroup parent = parentOf((PreferenceGroup) preference, child);
                if (parent != null) return parent;
            }
        }
        return null;
    }

    private static void requireUrl(Activity activity, CheckBoxPreference upload, EditTextPreference url) {
        if (upload.getOnPreferenceChangeListener() instanceof UploadListener) return;

        if (upload.isChecked() && isBlank(url.getText())) upload.setChecked(false);
        if (url.getEditText() != null) url.getEditText().setHint("https://example.com/torque.php");

        UploadListener listener = new UploadListener(activity, upload, url);
        upload.setOnPreferenceChangeListener(listener);
        url.setOnPreferenceChangeListener(listener.urlListener);
    }

    private static boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }

    private static boolean isWebUrl(String text) {
        try {
            java.net.URL url = new java.net.URL(text.trim());
            String protocol = url.getProtocol().toLowerCase(Locale.ROOT);
            return (protocol.equals("http") || protocol.equals("https")) && !url.getHost().isEmpty();
        } catch (Exception ex) {
            return false;
        }
    }

    private static final class UploadListener implements Preference.OnPreferenceChangeListener {
        private final Activity activity;
        private final CheckBoxPreference upload;
        private final EditTextPreference url;
        private final Preference.OnPreferenceChangeListener uploadOriginal;
        private final Preference.OnPreferenceChangeListener urlOriginal;

        /** Whether the URL dialog is open because web upload was turned on, which then turns it on. */
        private boolean pending;

        final Preference.OnPreferenceChangeListener urlListener = this::onUrlChange;

        UploadListener(Activity activity, CheckBoxPreference upload, EditTextPreference url) {
            this.activity = activity;
            this.upload = upload;
            this.url = url;
            this.uploadOriginal = upload.getOnPreferenceChangeListener();
            this.urlOriginal = url.getOnPreferenceChangeListener();
        }

        @Override
        public boolean onPreferenceChange(Preference preference, Object newValue) {
            if (Boolean.TRUE.equals(newValue) && isBlank(url.getText())) {
                Toast.makeText(activity, "Enter the webserver URL to upload to", Toast.LENGTH_SHORT).show();
                showUrlDialog();
                return false;
            }
            return uploadOriginal == null || uploadOriginal.onPreferenceChange(preference, newValue);
        }

        private boolean onUrlChange(Preference preference, Object newValue) {
            String text = newValue == null ? "" : newValue.toString().trim();
            if (!text.isEmpty() && !isWebUrl(text)) {
                Toast.makeText(activity, "Enter a URL that starts with http:// or https://", Toast.LENGTH_LONG).show();
                return false;
            }
            if (urlOriginal != null && !urlOriginal.onPreferenceChange(preference, newValue)) return false;

            boolean enable = pending;
            pending = false;

            if (text.isEmpty() && upload.isChecked()) {
                setUpload(false);
            } else if (!text.isEmpty() && enable && !upload.isChecked()) {
                setUpload(true);
            }
            return true;
        }

        private void setUpload(boolean enabled) {
            if (uploadOriginal == null || uploadOriginal.onPreferenceChange(upload, enabled)) {
                upload.setChecked(enabled);
            }
        }

        /** Opens the existing "Webserver URL" dialog. */
        private void showUrlDialog() {
            try {
                Method show = DialogPreference.class.getDeclaredMethod("showDialog", Bundle.class);
                show.setAccessible(true);
                show.invoke(url, (Object) null);

                Dialog dialog = url.getDialog();
                if (dialog == null) return;
                pending = true;
                // The preference listens itself. It reports the new URL before this clears the flag.
                dialog.setOnDismissListener(closed -> {
                    try {
                        url.onDismiss(closed);
                    } finally {
                        pending = false;
                    }
                });
            } catch (Exception ex) {
                Log.e(TAG, "Could not open the webserver URL dialog", ex);
            }
        }
    }
}
