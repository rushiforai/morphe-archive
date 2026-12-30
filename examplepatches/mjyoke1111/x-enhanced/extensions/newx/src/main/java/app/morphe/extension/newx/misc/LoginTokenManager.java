package app.morphe.extension.newx.misc;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.app.Activity;
import android.app.Fragment;
import android.app.FragmentManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import app.morphe.extension.crimera.settings.SettingsActionHandler;
import app.morphe.extension.crimera.settings.SettingsUi;
import app.morphe.extension.crimera.ui.ButtonView;
import app.morphe.extension.crimera.ui.ChoiceRow;
import app.morphe.extension.crimera.ui.DialogView;
import app.morphe.extension.shared.StringRef;
import app.morphe.extension.shared.Utils;

/**
 * Settings action that exports and imports NewX OAuth login credentials stored in Android's
 * {@link AccountManager} using SAF (Storage Access Framework) JSON documents.
 *
 * <p>Verified against X 12.51 {@code AccountStorageKeys}:
 * <ul>
 *   <li>Account type: {@code account_type} string resource (default {@code com.twitter.android.auth.login})</li>
 *   <li>User data keys: {@code com.x.android.lite.version}, {@code account_user_id},
 *       {@code com.twitter.android.username}, {@code com.twitter.android.name}</li>
 *   <li>Auth token types: {@code com.twitter.android.oauth.token},
 *       {@code com.twitter.android.oauth.token.secret}</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class LoginTokenManager implements SettingsActionHandler {
    public static final int FORMAT_VERSION = 1;
    public static final String DEFAULT_ACCOUNT_TYPE = "com.twitter.android.auth.login";

    public static final String KEY_LITE_VERSION = "com.x.android.lite.version";
    public static final String LITE_VERSION_VALUE = "1";
    public static final String KEY_USER_ID = "account_user_id";
    public static final String KEY_USERNAME = "com.twitter.android.username";
    public static final String KEY_NAME = "com.twitter.android.name";
    public static final String KEY_LEGACY_USER_INFO = "account_user_info";
    public static final String TOKEN_OAUTH = "com.twitter.android.oauth.token";
    public static final String TOKEN_OAUTH_SECRET = "com.twitter.android.oauth.token.secret";

    private static final String SAF_FRAGMENT_TAG = "piko_newx_login_token_saf_bridge";
    private static final int REQUEST_EXPORT_TOKEN = 0x5101;
    private static final int REQUEST_IMPORT_TOKEN = 0x5102;
    private static final int MAX_IMPORT_BYTES = 256 * 1024;

    private static final Object PENDING_LOCK = new Object();
    @Nullable
    private static String pendingExportJson;

    /** Immutable representation of an exportable/importable NewX login token backup. */
    public static final class LoginTokenPayload {
        public final int version;
        @NonNull public final String accountName;
        @NonNull public final String accountType;
        @NonNull public final String userId;
        @NonNull public final String username;
        @NonNull public final String displayName;
        @NonNull public final String oauthToken;
        @NonNull public final String oauthTokenSecret;
        @NonNull public final Map<String, String> extraUserData;

        public LoginTokenPayload(
                int version,
                @NonNull String accountName,
                @NonNull String accountType,
                @NonNull String userId,
                @NonNull String username,
                @NonNull String displayName,
                @NonNull String oauthToken,
                @NonNull String oauthTokenSecret,
                @Nullable Map<String, String> extraUserData
        ) {
            this.version = version;
            this.accountName = accountName;
            this.accountType = accountType;
            this.userId = userId;
            this.username = username;
            this.displayName = displayName;
            this.oauthToken = oauthToken;
            this.oauthTokenSecret = oauthTokenSecret;
            if (extraUserData == null || extraUserData.isEmpty()) {
                this.extraUserData = Collections.emptyMap();
            } else {
                this.extraUserData = Collections.unmodifiableMap(new LinkedHashMap<>(extraUserData));
            }
        }
    }

    public LoginTokenManager() {}

    @Override
    public void run(@NonNull Activity activity) {
        if (activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        showActionChooserDialog(activity);
    }

    private static void showActionChooserDialog(@NonNull Activity activity) {
        DialogView dialog = new DialogView(activity)
                .setTitle(StringRef.str("piko_newx_login_token_title"))
                .setSubtitle(StringRef.str("piko_newx_login_token_chooser_message"));

        ButtonView cancelButton = SettingsUi.dialogButton(
                activity,
                StringRef.str("piko_newx_settings_cancel")
        );
        cancelButton.setOnClickListener(v -> dialog.dismiss());
        dialog.addButton(cancelButton);

        ButtonView importButton = SettingsUi.dialogButton(
                activity,
                StringRef.str("piko_newx_login_token_import")
        );
        importButton.setOnClickListener(v -> {
            dialog.dismiss();
            launchSafImport(activity);
        });
        dialog.addButton(importButton);

        ButtonView exportButton = SettingsUi.dialogButton(
                activity,
                StringRef.str("piko_newx_login_token_export")
        );
        exportButton.setButtonStyle(ButtonView.ButtonStyle.FILLED);
        exportButton.setOnClickListener(v -> {
            dialog.dismiss();
            showExportWarningDialog(activity);
        });
        dialog.addButton(exportButton);

        dialog.show();
    }

    private static void showExportWarningDialog(@NonNull Activity activity) {
        DialogView warning = new DialogView(activity)
                .setTitle(StringRef.str("piko_newx_login_token_export_warning_title"))
                .setSubtitle(StringRef.str("piko_newx_login_token_export_warning_message"));

        ButtonView cancelButton = SettingsUi.dialogButton(
                activity,
                StringRef.str("piko_newx_settings_cancel")
        );
        cancelButton.setOnClickListener(v -> warning.dismiss());
        warning.addButton(cancelButton);

        ButtonView proceedButton = SettingsUi.dialogButton(
                activity,
                StringRef.str("piko_newx_login_token_export_warning_confirm")
        );
        proceedButton.setButtonStyle(ButtonView.ButtonStyle.FILLED);
        proceedButton.setOnClickListener(v -> {
            warning.dismiss();
            startExportAccountSelection(activity);
        });
        warning.addButton(proceedButton);

        warning.show();
    }

    private static void startExportAccountSelection(@NonNull Activity activity) {
        String accountType = resolveAccountType(activity);
        Account[] accounts = getAccountsSafely(activity, accountType);
        if (accounts.length == 0) {
            showToast(activity, StringRef.str("piko_newx_login_token_no_accounts"));
            return;
        }
        if (accounts.length == 1) {
            prepareAndLaunchExport(activity, accounts[0], accountType);
            return;
        }
        showAccountPickerDialog(activity, accounts, accountType);
    }

    private static void showAccountPickerDialog(
            @NonNull Activity activity,
            @NonNull Account[] accounts,
            @NonNull String accountType
    ) {
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);

        final int[] selectedIndex = {0};
        ChoiceRow[] rows = new ChoiceRow[accounts.length];
        for (int i = 0; i < accounts.length; i++) {
            final int index = i;
            String label = accounts[i].name;
            ChoiceRow row = SettingsUi.choiceRow(activity, label, i == 0, false);
            row.setOnCheckedChangeListener(checked -> {
                if (!checked) {
                    return;
                }
                selectedIndex[0] = index;
                for (int j = 0; j < rows.length; j++) {
                    if (j != index && rows[j] != null) {
                        rows[j].setChecked(false);
                    }
                }
            });
            rows[i] = row;
            list.addView(row);
        }

        DialogView picker = new DialogView(activity)
                .setTitle(StringRef.str("piko_newx_login_token_select_account_title"))
                .setScrollableBodyView(list);

        ButtonView cancelButton = SettingsUi.dialogButton(
                activity,
                StringRef.str("piko_newx_settings_cancel")
        );
        cancelButton.setOnClickListener(v -> picker.dismiss());
        picker.addButton(cancelButton);

        ButtonView exportButton = SettingsUi.dialogButton(
                activity,
                StringRef.str("piko_newx_login_token_export")
        );
        exportButton.setButtonStyle(ButtonView.ButtonStyle.FILLED);
        exportButton.setOnClickListener(v -> {
            picker.dismiss();
            prepareAndLaunchExport(activity, accounts[selectedIndex[0]], accountType);
        });
        picker.addButton(exportButton);

        picker.show();
    }

    private static void prepareAndLaunchExport(
            @NonNull Activity activity,
            @NonNull Account account,
            @NonNull String accountType
    ) {
        try {
            LoginTokenPayload payload = readAccountPayload(activity, account, accountType);
            if (payload == null) {
                showToast(activity, StringRef.str("piko_newx_login_token_export_failed"));
                return;
            }
            String json = serializeTokenPayload(payload);
            synchronized (PENDING_LOCK) {
                pendingExportJson = json;
            }
            String safeName = sanitizeFilenameComponent(
                    !payload.username.isEmpty() ? payload.username : payload.accountName
            );
            String filename = "x_login_token_" + safeName + ".json";
            launchSafExport(activity, filename);
        } catch (Throwable t) {
            showToast(activity, StringRef.str("piko_newx_login_token_export_failed"));
        }
    }

    @Nullable
    private static LoginTokenPayload readAccountPayload(
            @NonNull Context context,
            @NonNull Account account,
            @NonNull String accountType
    ) {
        AccountManager am = AccountManager.get(context);
        String token = trimToEmpty(am.peekAuthToken(account, TOKEN_OAUTH));
        String secret = trimToEmpty(am.peekAuthToken(account, TOKEN_OAUTH_SECRET));
        if (token.isEmpty() || secret.isEmpty()) {
            return null;
        }
        String userId = trimToEmpty(am.getUserData(account, KEY_USER_ID));
        String username = trimToEmpty(am.getUserData(account, KEY_USERNAME));
        String displayName = trimToEmpty(am.getUserData(account, KEY_NAME));
        if (username.isEmpty()) {
            username = trimToEmpty(account.name);
        }
        Map<String, String> extra = new LinkedHashMap<>();
        String liteVersion = trimToEmpty(am.getUserData(account, KEY_LITE_VERSION));
        extra.put(KEY_LITE_VERSION, liteVersion.isEmpty() ? LITE_VERSION_VALUE : liteVersion);
        String legacyUserInfo = am.getUserData(account, KEY_LEGACY_USER_INFO);
        if (legacyUserInfo != null && !legacyUserInfo.isEmpty()) {
            extra.put(KEY_LEGACY_USER_INFO, legacyUserInfo);
        }
        return new LoginTokenPayload(
                FORMAT_VERSION,
                account.name,
                accountType,
                userId,
                username,
                displayName,
                token,
                secret,
                extra
        );
    }

    private static boolean installAccountPayload(
            @NonNull Context context,
            @NonNull LoginTokenPayload payload
    ) {
        String targetAccountType = resolveAccountType(context);
        String accountName = !payload.username.isEmpty()
                ? payload.username
                : (!payload.accountName.isEmpty() ? payload.accountName : "user-" + payload.userId);
        AccountManager am = AccountManager.get(context);
        Account target = new Account(accountName, targetAccountType);

        Bundle userData = new Bundle();
        userData.putString(KEY_LITE_VERSION, LITE_VERSION_VALUE);
        userData.putString(KEY_USER_ID, payload.userId);
        userData.putString(KEY_USERNAME, !payload.username.isEmpty() ? payload.username : accountName);
        if (!payload.displayName.isEmpty()) {
            userData.putString(KEY_NAME, payload.displayName);
        }
        for (Map.Entry<String, String> entry : payload.extraUserData.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            if (key != null && !key.isEmpty() && value != null && !userData.containsKey(key)) {
                userData.putString(key, value);
            }
        }

        boolean exists = false;
        for (Account existing : getAccountsSafely(context, targetAccountType)) {
            if (accountName.equals(existing.name)) {
                exists = true;
                break;
            }
        }
        if (exists) {
            for (String key : userData.keySet()) {
                am.setUserData(target, key, userData.getString(key));
            }
        } else {
            boolean added = am.addAccountExplicitly(target, null, userData);
            if (!added) {
                return false;
            }
        }

        am.setAuthToken(target, TOKEN_OAUTH, payload.oauthToken);
        am.setAuthToken(target, TOKEN_OAUTH_SECRET, payload.oauthTokenSecret);
        return true;
    }

    @NonNull
    public static String resolveAccountType(@NonNull Context context) {
        try {
            int resId = context.getResources().getIdentifier(
                    "account_type",
                    "string",
                    context.getPackageName()
            );
            if (resId != 0) {
                String resolved = trimToEmpty(context.getString(resId));
                if (!resolved.isEmpty()) {
                    return resolved;
                }
            }
        } catch (Throwable ignored) {
            // Fall back to default account type below.
        }
        return DEFAULT_ACCOUNT_TYPE;
    }

    @NonNull
    private static Account[] getAccountsSafely(
            @NonNull Context context,
            @NonNull String accountType
    ) {
        try {
            Account[] accounts = AccountManager.get(context).getAccountsByType(accountType);
            return accounts != null ? accounts : new Account[0];
        } catch (Throwable t) {
            return new Account[0];
        }
    }

    @SuppressWarnings("deprecation")
    private static void launchSafExport(@NonNull Activity activity, @NonNull String filename) {
        SafBridgeFragment bridge = ensureSafBridge(activity);
        if (bridge == null) {
            showToast(activity, StringRef.str("piko_newx_login_token_export_failed"));
            return;
        }
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/json");
        intent.putExtra(Intent.EXTRA_TITLE, filename);
        try {
            bridge.startActivityForResult(intent, REQUEST_EXPORT_TOKEN);
        } catch (Throwable t) {
            synchronized (PENDING_LOCK) {
                pendingExportJson = null;
            }
            showToast(activity, StringRef.str("piko_newx_login_token_export_failed"));
        }
    }

    @SuppressWarnings("deprecation")
    private static void launchSafImport(@NonNull Activity activity) {
        SafBridgeFragment bridge = ensureSafBridge(activity);
        if (bridge == null) {
            showToast(activity, StringRef.str("piko_newx_login_token_import_failed"));
            return;
        }
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"application/json", "text/plain"});
        try {
            bridge.startActivityForResult(intent, REQUEST_IMPORT_TOKEN);
        } catch (Throwable t) {
            showToast(activity, StringRef.str("piko_newx_login_token_import_failed"));
        }
    }

    @Nullable
    @SuppressWarnings("deprecation")
    private static SafBridgeFragment ensureSafBridge(@NonNull Activity activity) {
        if (activity.isFinishing() || activity.isDestroyed()) {
            return null;
        }
        FragmentManager fm = activity.getFragmentManager();
        if (fm == null) {
            return null;
        }
        Fragment existing = fm.findFragmentByTag(SAF_FRAGMENT_TAG);
        if (existing instanceof SafBridgeFragment) {
            return (SafBridgeFragment) existing;
        }
        SafBridgeFragment bridge = new SafBridgeFragment();
        fm.beginTransaction().add(bridge, SAF_FRAGMENT_TAG).commitAllowingStateLoss();
        fm.executePendingTransactions();
        return bridge;
    }

    static void handleSafResult(
            @NonNull Activity activity,
            int requestCode,
            int resultCode,
            @Nullable Intent data
    ) {
        if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null) {
            if (requestCode == REQUEST_EXPORT_TOKEN) {
                synchronized (PENDING_LOCK) {
                    pendingExportJson = null;
                }
            }
            return;
        }
        Uri uri = data.getData();
        if (requestCode == REQUEST_EXPORT_TOKEN) {
            String json;
            synchronized (PENDING_LOCK) {
                json = pendingExportJson;
                pendingExportJson = null;
            }
            if (json == null) {
                showToast(activity, StringRef.str("piko_newx_login_token_export_failed"));
                return;
            }
            try (OutputStream out = activity.getContentResolver().openOutputStream(uri, "wt")) {
                if (out == null) {
                    showToast(activity, StringRef.str("piko_newx_login_token_export_failed"));
                    return;
                }
                out.write(json.getBytes(StandardCharsets.UTF_8));
                out.flush();
                showToast(activity, StringRef.str("piko_newx_login_token_export_success"));
            } catch (Throwable t) {
                showToast(activity, StringRef.str("piko_newx_login_token_export_failed"));
            }
        } else if (requestCode == REQUEST_IMPORT_TOKEN) {
            try {
                String json = readUtf8Bounded(activity, uri);
                LoginTokenPayload payload = parseTokenPayload(json);
                boolean installed = installAccountPayload(activity, payload);
                if (!installed) {
                    showToast(activity, StringRef.str("piko_newx_login_token_import_failed"));
                    return;
                }
                showImportSuccessDialog(activity);
            } catch (Throwable t) {
                showToast(activity, StringRef.str("piko_newx_login_token_import_failed"));
            }
        }
    }

    private static void showImportSuccessDialog(@NonNull Activity activity) {
        if (activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        DialogView dialog = new DialogView(activity)
                .setTitle(StringRef.str("piko_newx_login_token_import_success_title"))
                .setSubtitle(StringRef.str("piko_newx_login_token_import_success_message"));

        ButtonView okButton = SettingsUi.dialogButton(
                activity,
                StringRef.str("piko_newx_settings_ok")
        );
        okButton.setButtonStyle(ButtonView.ButtonStyle.FILLED);
        okButton.setOnClickListener(v -> dialog.dismiss());
        dialog.addButton(okButton);
        dialog.show();
    }

    @NonNull
    private static String readUtf8Bounded(@NonNull Context context, @NonNull Uri uri)
            throws IOException {
        try (InputStream in = context.getContentResolver().openInputStream(uri)) {
            if (in == null) {
                throw new IOException("Could not open input stream");
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int total = 0;
            int read;
            while ((read = in.read(buf)) != -1) {
                total += read;
                if (total > MAX_IMPORT_BYTES) {
                    throw new IOException("Token file exceeds maximum supported size");
                }
                out.write(buf, 0, read);
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    private static void showToast(@NonNull Context context, @NonNull String message) {
        try {
            Toast.makeText(context.getApplicationContext(), message, Toast.LENGTH_LONG).show();
        } catch (Throwable ignored) {
            Utils.showToastShort(message);
        }
    }

    /**
     * Headless {@link Fragment} attached to {@code PikoSettingsActivity} to receive SAF
     * {@code onActivityResult} callbacks without modifying the host Activity class.
     */
    @SuppressWarnings("deprecation")
    public static final class SafBridgeFragment extends Fragment {
        public SafBridgeFragment() {}

        @Override
        public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
            super.onActivityResult(requestCode, resultCode, data);
            Activity activity = getActivity();
            if (activity != null) {
                handleSafResult(activity, requestCode, resultCode, data);
            }
        }
    }

    // -------------------------------------------------------------------------
    // Pure-JVM JSON serialization and parsing (zero org.json Android stub dependency)
    // -------------------------------------------------------------------------

    /**
     * Serializes a {@link LoginTokenPayload} into a deterministic JSON string compatible with both
     * NewX and legacy Piko login token importers.
     */
    @NonNull
    public static String serializeTokenPayload(@NonNull LoginTokenPayload payload) {
        StringBuilder sb = new StringBuilder(256);
        sb.append("{\n");
        appendJsonField(sb, "version", String.valueOf(payload.version), false);
        sb.append(",\n");
        appendJsonField(sb, "account_name", payload.accountName, true);
        sb.append(",\n");
        appendJsonField(sb, "account_type", payload.accountType, true);
        sb.append(",\n");
        appendJsonField(sb, "user_id", payload.userId, true);
        sb.append(",\n");
        appendJsonField(sb, "username", payload.username, true);
        sb.append(",\n");
        appendJsonField(sb, "display_name", payload.displayName, true);
        sb.append(",\n");
        appendJsonField(sb, "oauth_token", payload.oauthToken, true);
        sb.append(",\n");
        appendJsonField(sb, "oauth_token_secret", payload.oauthTokenSecret, true);

        Map<String, String> userData = new LinkedHashMap<>();
        userData.put(KEY_LITE_VERSION, LITE_VERSION_VALUE);
        if (!payload.userId.isEmpty()) {
            userData.put(KEY_USER_ID, payload.userId);
        }
        if (!payload.username.isEmpty()) {
            userData.put(KEY_USERNAME, payload.username);
        }
        if (!payload.displayName.isEmpty()) {
            userData.put(KEY_NAME, payload.displayName);
        }
        for (Map.Entry<String, String> entry : payload.extraUserData.entrySet()) {
            if (entry.getKey() != null && entry.getValue() != null) {
                userData.put(entry.getKey(), entry.getValue());
            }
        }
        sb.append(",\n  \"userdata\": ");
        appendStringMap(sb, userData);

        Map<String, String> tokens = new LinkedHashMap<>();
        tokens.put(TOKEN_OAUTH, payload.oauthToken);
        tokens.put(TOKEN_OAUTH_SECRET, payload.oauthTokenSecret);
        sb.append(",\n  \"tokens\": ");
        appendStringMap(sb, tokens);
        sb.append("\n}\n");
        return sb.toString();
    }

    /**
     * Parses and validates either a NewX login token JSON backup or a legacy Piko login token JSON
     * backup.
     *
     * @throws IllegalArgumentException if JSON is malformed or missing required OAuth / user ID fields.
     */
    @NonNull
    public static LoginTokenPayload parseTokenPayload(@Nullable String json) {
        if (json == null || trimToEmpty(json).isEmpty()) {
            throw new IllegalArgumentException("Empty login token JSON");
        }
        JsonParser parser = new JsonParser(json);
        Map<String, Object> root = parser.parseRootObject();

        Map<String, String> userData = asStringMap(root.get("userdata"));
        Map<String, String> tokens = asStringMap(root.get("tokens"));

        int version = parsePositiveInt(root.get("version"), FORMAT_VERSION);
        String accountName = firstNonEmpty(
                asString(root.get("account_name")),
                asString(root.get("name")),
                userData.get(KEY_USERNAME)
        );
        String accountType = firstNonEmpty(
                asString(root.get("account_type")),
                asString(root.get("type")),
                DEFAULT_ACCOUNT_TYPE
        );
        String userId = firstNonEmpty(
                asString(root.get("user_id")),
                userData.get(KEY_USER_ID),
                userData.get("user_id")
        );
        String username = firstNonEmpty(
                asString(root.get("username")),
                userData.get(KEY_USERNAME),
                accountName
        );
        String displayName = firstNonEmpty(
                asString(root.get("display_name")),
                userData.get(KEY_NAME)
        );
        String oauthToken = firstNonEmpty(
                asString(root.get("oauth_token")),
                tokens.get(TOKEN_OAUTH)
        );
        String oauthTokenSecret = firstNonEmpty(
                asString(root.get("oauth_token_secret")),
                tokens.get(TOKEN_OAUTH_SECRET)
        );

        if (oauthToken.isEmpty() || oauthTokenSecret.isEmpty()) {
            throw new IllegalArgumentException("Missing OAuth token or secret");
        }
        if (userId.isEmpty()) {
            throw new IllegalArgumentException("Missing numeric account_user_id");
        }
        try {
            long parsedId = Long.parseLong(userId);
            if (parsedId <= 0L) {
                throw new IllegalArgumentException("account_user_id must be positive");
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid numeric account_user_id", e);
        }

        if (accountName.isEmpty()) {
            accountName = !username.isEmpty() ? username : "user-" + userId;
        }
        if (username.isEmpty()) {
            username = accountName;
        }

        Map<String, String> extraUserData = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : userData.entrySet()) {
            String key = entry.getKey();
            if (!KEY_USER_ID.equals(key)
                    && !KEY_USERNAME.equals(key)
                    && !KEY_NAME.equals(key)) {
                extraUserData.put(key, entry.getValue());
            }
        }
        if (!extraUserData.containsKey(KEY_LITE_VERSION)) {
            extraUserData.put(KEY_LITE_VERSION, LITE_VERSION_VALUE);
        }

        return new LoginTokenPayload(
                version,
                accountName,
                accountType,
                userId,
                username,
                displayName,
                oauthToken,
                oauthTokenSecret,
                extraUserData
        );
    }

    @NonNull
    public static String sanitizeFilenameComponent(@Nullable String raw) {
        String value = trimToEmpty(raw);
        if (value.isEmpty()) {
            return "account";
        }
        StringBuilder sb = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if ((c >= 'a' && c <= 'z')
                    || (c >= 'A' && c <= 'Z')
                    || (c >= '0' && c <= '9')
                    || c == '_'
                    || c == '-') {
                sb.append(c);
            } else {
                sb.append('_');
            }
        }
        String sanitized = sb.toString();
        return sanitized.isEmpty() ? "account" : sanitized;
    }

    private static void appendJsonField(
            @NonNull StringBuilder sb,
            @NonNull String key,
            @NonNull String value,
            boolean quoteValue
    ) {
        sb.append("  ");
        appendJsonString(sb, key);
        sb.append(": ");
        if (quoteValue) {
            appendJsonString(sb, value);
        } else {
            sb.append(value);
        }
    }

    private static void appendStringMap(
            @NonNull StringBuilder sb,
            @NonNull Map<String, String> map
    ) {
        sb.append('{');
        boolean first = true;
        for (Map.Entry<String, String> entry : map.entrySet()) {
            if (!first) {
                sb.append(", ");
            }
            first = false;
            appendJsonString(sb, entry.getKey());
            sb.append(": ");
            appendJsonString(sb, entry.getValue());
        }
        sb.append('}');
    }

    private static void appendJsonString(@NonNull StringBuilder sb, @NonNull String value) {
        sb.append('"');
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"':
                    sb.append("\\\"");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\b':
                    sb.append("\\b");
                    break;
                case '\f':
                    sb.append("\\f");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                default:
                    if (c < 0x20) {
                        String hex = Integer.toHexString(c);
                        sb.append("\\u");
                        for (int pad = hex.length(); pad < 4; pad++) {
                            sb.append('0');
                        }
                        sb.append(hex);
                    } else {
                        sb.append(c);
                    }
                    break;
            }
        }
        sb.append('"');
    }

    @NonNull
    private static String firstNonEmpty(@Nullable String... values) {
        for (String v : values) {
            String trimmed = trimToEmpty(v);
            if (!trimmed.isEmpty()) {
                return trimmed;
            }
        }
        return "";
    }

    @NonNull
    private static String trimToEmpty(@Nullable String s) {
        return s == null ? "" : s.trim();
    }

    @Nullable
    private static String asString(@Nullable Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof String) {
            return (String) value;
        }
        if (value instanceof Number || value instanceof Boolean) {
            return String.valueOf(value);
        }
        return null;
    }

    private static int parsePositiveInt(@Nullable Object value, int fallback) {
        if (value instanceof Number) {
            int v = ((Number) value).intValue();
            return v > 0 ? v : fallback;
        }
        if (value instanceof String) {
            try {
                int v = Integer.parseInt(((String) value).trim());
                return v > 0 ? v : fallback;
            } catch (NumberFormatException ignored) {
                return fallback;
            }
        }
        return fallback;
    }

    @NonNull
    @SuppressWarnings("unchecked")
    private static Map<String, String> asStringMap(@Nullable Object value) {
        if (!(value instanceof Map<?, ?>)) {
            return Collections.emptyMap();
        }
        Map<?, ?> raw = (Map<?, ?>) value;
        Map<String, String> result = new LinkedHashMap<>();
        for (Map.Entry<?, ?> entry : raw.entrySet()) {
            if (entry.getKey() instanceof String) {
                String strVal = asString(entry.getValue());
                if (strVal != null) {
                    result.put((String) entry.getKey(), strVal);
                }
            }
        }
        return result;
    }

    /** Minimal RFC 8259 JSON parser supporting objects, strings, numbers, booleans, null, and arrays. */
    private static final class JsonParser {
        private final String src;
        private int pos;

        JsonParser(@NonNull String src) {
            this.src = src;
        }

        @NonNull
        Map<String, Object> parseRootObject() {
            skipWhitespace();
            Map<String, Object> obj = parseObject();
            skipWhitespace();
            if (pos != src.length()) {
                throw new IllegalArgumentException("Unexpected trailing JSON content at " + pos);
            }
            return obj;
        }

        @NonNull
        private Map<String, Object> parseObject() {
            expect('{');
            Map<String, Object> map = new LinkedHashMap<>();
            skipWhitespace();
            if (peek('}')) {
                pos++;
                return map;
            }
            while (true) {
                skipWhitespace();
                String key = parseString();
                skipWhitespace();
                expect(':');
                skipWhitespace();
                Object val = parseValue();
                map.put(key, val);
                skipWhitespace();
                if (peek(',')) {
                    pos++;
                } else if (peek('}')) {
                    pos++;
                    return map;
                } else {
                    throw new IllegalArgumentException("Expected ',' or '}' at " + pos);
                }
            }
        }

        @Nullable
        private Object parseValue() {
            skipWhitespace();
            if (pos >= src.length()) {
                throw new IllegalArgumentException("Unexpected end of JSON");
            }
            char c = src.charAt(pos);
            if (c == '{') {
                return parseObject();
            }
            if (c == '[') {
                skipArray();
                return null;
            }
            if (c == '"') {
                return parseString();
            }
            if (c == 't' && src.startsWith("true", pos)) {
                pos += 4;
                return Boolean.TRUE;
            }
            if (c == 'f' && src.startsWith("false", pos)) {
                pos += 5;
                return Boolean.FALSE;
            }
            if (c == 'n' && src.startsWith("null", pos)) {
                pos += 4;
                return null;
            }
            if (c == '-' || (c >= '0' && c <= '9')) {
                return parseNumber();
            }
            throw new IllegalArgumentException("Unexpected JSON token at " + pos);
        }

        private void skipArray() {
            expect('[');
            skipWhitespace();
            if (peek(']')) {
                pos++;
                return;
            }
            while (true) {
                parseValue();
                skipWhitespace();
                if (peek(',')) {
                    pos++;
                } else if (peek(']')) {
                    pos++;
                    return;
                } else {
                    throw new IllegalArgumentException("Expected ',' or ']' at " + pos);
                }
            }
        }

        @NonNull
        private String parseString() {
            expect('"');
            StringBuilder sb = new StringBuilder();
            while (pos < src.length()) {
                char c = src.charAt(pos++);
                if (c == '"') {
                    return sb.toString();
                }
                if (c == '\\') {
                    if (pos >= src.length()) {
                        throw new IllegalArgumentException("Unterminated escape sequence");
                    }
                    char esc = src.charAt(pos++);
                    switch (esc) {
                        case '"':
                            sb.append('"');
                            break;
                        case '\\':
                            sb.append('\\');
                            break;
                        case '/':
                            sb.append('/');
                            break;
                        case 'b':
                            sb.append('\b');
                            break;
                        case 'f':
                            sb.append('\f');
                            break;
                        case 'n':
                            sb.append('\n');
                            break;
                        case 'r':
                            sb.append('\r');
                            break;
                        case 't':
                            sb.append('\t');
                            break;
                        case 'u':
                            if (pos + 4 > src.length()) {
                                throw new IllegalArgumentException("Incomplete unicode escape");
                            }
                            String hex = src.substring(pos, pos + 4);
                            try {
                                sb.append((char) Integer.parseInt(hex, 16));
                            } catch (NumberFormatException e) {
                                throw new IllegalArgumentException("Invalid unicode escape", e);
                            }
                            pos += 4;
                            break;
                        default:
                            throw new IllegalArgumentException("Unknown escape: \\" + esc);
                    }
                } else {
                    sb.append(c);
                }
            }
            throw new IllegalArgumentException("Unterminated JSON string");
        }

        @NonNull
        private Number parseNumber() {
            int start = pos;
            if (peek('-')) {
                pos++;
            }
            while (pos < src.length() && isDigit(src.charAt(pos))) {
                pos++;
            }
            boolean floating = false;
            if (peek('.')) {
                floating = true;
                pos++;
                while (pos < src.length() && isDigit(src.charAt(pos))) {
                    pos++;
                }
            }
            if (peek('e') || peek('E')) {
                floating = true;
                pos++;
                if (peek('+') || peek('-')) {
                    pos++;
                }
                while (pos < src.length() && isDigit(src.charAt(pos))) {
                    pos++;
                }
            }
            String token = src.substring(start, pos);
            try {
                return floating ? Double.valueOf(token) : Long.valueOf(token);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid JSON number: " + token, e);
            }
        }

        private void skipWhitespace() {
            while (pos < src.length()) {
                char c = src.charAt(pos);
                if (c == ' ' || c == '\t' || c == '\r' || c == '\n') {
                    pos++;
                } else {
                    break;
                }
            }
        }

        private boolean peek(char expected) {
            return pos < src.length() && src.charAt(pos) == expected;
        }

        private void expect(char expected) {
            if (!peek(expected)) {
                throw new IllegalArgumentException("Expected '" + expected + "' at " + pos);
            }
            pos++;
        }

        private static boolean isDigit(char c) {
            return c >= '0' && c <= '9';
        }
    }
}
