package app.sessionsync.extension;

import android.app.AlertDialog;
import android.content.Context;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceFragment;
import android.preference.PreferenceGroup;
import android.preference.PreferenceScreen;
import android.preference.SwitchPreference;
import android.text.InputType;
import android.util.Log;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

/**
 * Dynamically inserts Cross-device Session Sync settings directly beneath
 * "Continue watching on startup" inside Morphe's Miniplayer screen WITHOUT
 * removing/re-adding Morphe's own preferences (which would detach them and
 * reset their persisted switch state).
 */
@SuppressWarnings({"deprecation", "unused"})
public final class SessionSyncSettingsUi {
    private static final String TAG = "YtSessionSync";
    private static final String ANCHOR_PREF_KEY = "morphe_miniplayer_restore_session";
    private static final String CATEGORY_KEY = "morphe_session_sync_category";

    private SessionSyncSettingsUi() {}

    public static void attachPreferences(PreferenceFragment fragment) {
        try {
            if (fragment == null) return;
            PreferenceScreen root = fragment.getPreferenceScreen();
            if (root == null) return;
            if (root.findPreference(CATEGORY_KEY) != null) return;

            PreferenceGroup hostGroup = findParentGroup(root, ANCHOR_PREF_KEY);
            if (hostGroup == null) {
                Log.w(TAG, "Anchor preference not found: " + ANCHOR_PREF_KEY);
                return;
            }

            Context ctx = fragment.getActivity();
            if (ctx == null) return;

            // Assign strictly monotonic orders IN PLACE (never call removeAll()!) so
            // Collections.binarySearch inside hostGroup.addPreference(cat) places our
            // category immediately after "Continue watching on startup" while leaving
            // every Morphe preference attached to PreferenceManager("morphe_prefs").
            int count = hostGroup.getPreferenceCount();
            int anchorIdx = -1;
            for (int i = 0; i < count; i++) {
                Preference p = hostGroup.getPreference(i);
                if (ANCHOR_PREF_KEY.equals(p.getKey())) {
                    anchorIdx = i;
                    break;
                }
            }

            int insertOrder;
            if (anchorIdx >= 0) {
                for (int i = 0; i < count; i++) {
                    Preference p = hostGroup.getPreference(i);
                    p.setOrder(i <= anchorIdx ? i * 10 : (i + 2) * 10);
                }
                insertOrder = (anchorIdx + 1) * 10;
            } else {
                insertOrder = (count + 1) * 10;
            }

            PreferenceCategory cat = new PreferenceCategory(ctx);
            cat.setKey(CATEGORY_KEY);
            cat.setTitle("Cross-device session sync (v" + SessionSyncConfig.VERSION + ")");
            cat.setOrder(insertOrder);
            hostGroup.addPreference(cat);

            Preference urlPref = new Preference(ctx);
            urlPref.setTitle("Sync URL");
            updateUrlSummary(ctx, urlPref);
            urlPref.setOnPreferenceClickListener(p -> {
                showInputDialog(ctx, "Sync URL", "https://example.com/api/session",
                        SessionSyncConfig.getSyncUrl(ctx), false, val -> {
                            SessionSyncConfig.setSyncUrl(ctx, val);
                            updateUrlSummary(ctx, urlPref);
                        });
                return true;
            });
            cat.addPreference(urlPref);

            Preference authPref = new Preference(ctx);
            authPref.setTitle("Authorization token / header");
            updateAuthSummary(ctx, authPref);
            authPref.setOnPreferenceClickListener(p -> {
                showInputDialog(ctx, "Authorization token or header", "Bearer <token> or raw token",
                        SessionSyncConfig.getRawAuth(ctx), true, val -> {
                            SessionSyncConfig.setRawAuth(ctx, val);
                            updateAuthSummary(ctx, authPref);
                        });
                return true;
            });
            cat.addPreference(authPref);

            Preference devPref = new Preference(ctx);
            devPref.setTitle("Device name");
            devPref.setSummary(SessionSyncConfig.getDeviceName(ctx));
            devPref.setOnPreferenceClickListener(p -> {
                showInputDialog(ctx, "Device name", "Device model (blank = auto)",
                        SessionSyncConfig.getDeviceName(ctx), false, val -> {
                            SessionSyncConfig.setDeviceName(ctx, val);
                            devPref.setSummary(SessionSyncConfig.getDeviceName(ctx));
                        });
                return true;
            });
            cat.addPreference(devPref);

            SwitchPreference ignoreShortsPref = new SwitchPreference(ctx);
            ignoreShortsPref.setTitle("Ignore Shorts");
            ignoreShortsPref.setSummary("Keep your saved video and queue when opening Shorts");
            ignoreShortsPref.setChecked(SessionSyncConfig.isIgnoreShortsEnabled(ctx));
            ignoreShortsPref.setPersistent(false);
            ignoreShortsPref.setOnPreferenceChangeListener((pref, newValue) -> {
                SessionSyncConfig.setIgnoreShortsEnabled(ctx, Boolean.TRUE.equals(newValue));
                return true;
            });
            cat.addPreference(ignoreShortsPref);

            Preference statusPref = new Preference(ctx);
            statusPref.setTitle("Test sync now");
            updateStatusSummary(ctx, statusPref);
            statusPref.setOnPreferenceClickListener(p -> {
                statusPref.setSummary("Testing connection...");
                SessionSyncManager.testSyncNow(ctx, result -> {
                    Toast.makeText(ctx, result, Toast.LENGTH_LONG).show();
                    updateStatusSummary(ctx, statusPref);
                });
                return true;
            });
            cat.addPreference(statusPref);

            Log.i(TAG, "Attached Cross-device session sync UI v" + SessionSyncConfig.VERSION
                    + " in-place at order " + insertOrder);
        } catch (Throwable t) {
            Log.e(TAG, "attachPreferences failure", t);
        }
    }

    private static PreferenceGroup findParentGroup(PreferenceGroup group, String targetKey) {
        int count = group.getPreferenceCount();
        for (int i = 0; i < count; i++) {
            Preference child = group.getPreference(i);
            if (targetKey.equals(child.getKey())) {
                return group;
            }
            if (child instanceof PreferenceGroup) {
                PreferenceGroup found = findParentGroup((PreferenceGroup) child, targetKey);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static void updateUrlSummary(Context ctx, Preference pref) {
        String url = SessionSyncConfig.getSyncUrl(ctx);
        pref.setSummary(url.isEmpty() ? "Not configured (sync disabled)" : url);
    }

    private static void updateAuthSummary(Context ctx, Preference pref) {
        String raw = SessionSyncConfig.getRawAuth(ctx);
        pref.setSummary(raw.isEmpty() ? "Not set" : "Configured (" + raw.length() + " chars, hidden)");
    }

    private static void updateStatusSummary(Context ctx, Preference pref) {
        pref.setSummary("Pull: " + SessionSyncConfig.getLastPullStatus(ctx)
                + " | Push: " + SessionSyncConfig.getLastPushStatus(ctx));
    }

    private interface OnValueSaved {
        void onSave(String value);
    }

    private static void showInputDialog(
            Context ctx, String title, String hint, String current, boolean secret, OnValueSaved cb) {
        EditText input = new EditText(ctx);
        input.setHint(hint);
        input.setText(current);
        input.setSingleLine(true);
        if (secret) {
            input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        } else {
            input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        }

        LinearLayout container = new LinearLayout(ctx);
        int pad = (int) (20 * ctx.getResources().getDisplayMetrics().density);
        container.setPadding(pad, pad / 2, pad, 0);
        container.addView(input, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        new AlertDialog.Builder(ctx)
                .setTitle(title)
                .setView(container)
                .setPositiveButton("Save", (d, w) -> cb.onSave(input.getText().toString()))
                .setNeutralButton("Clear", (d, w) -> cb.onSave(""))
                .setNegativeButton("Cancel", null)
                .show();
    }
}
