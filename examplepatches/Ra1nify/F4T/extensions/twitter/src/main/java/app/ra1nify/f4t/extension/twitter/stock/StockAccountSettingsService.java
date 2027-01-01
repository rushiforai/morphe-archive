package app.ra1nify.f4t.extension.twitter.stock;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import app.ra1nify.f4t.extension.twitter.backend.BackendServices;
import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;

/** Account settings and security service backed by StockHttpJsonEngine. */
final class StockAccountSettingsService implements BackendServices.AccountSettingsService {

    private static final String ACCOUNT_SETTINGS_URL =
            "https://api.x.com/1.1/account/settings.json"
                    + "?include_universal_quality_filtering=true"
                    + "&include_nsfw_user_flag=true"
                    + "&include_alt_text_compose=true"
                    + "&include_ext_sso_connections=true";
    private static final String EMAIL_PHONE_INFO_URL =
            "https://api.x.com/1.1/users/email_phone_info.json";
    private static final String DELETE_PHONE_URL =
            "https://api.x.com/1.1/device/unregister.json";
    private static final String CHANGE_PASSWORD_URL =
            "https://api.x.com/i/account/change_password.json";
    private static final String BACKUP_CODE_URL =
            "https://api.x.com/1.1/account/backup_code.json";
    private static final String TAG = StockHarpyBackend.TAG;

    private final StockHarpyBackend.ActiveUserProvider env;

    StockAccountSettingsService(StockHarpyBackend.ActiveUserProvider env) {
        this.env = env;
    }

    @Override
    public void fetchSettings(final BackendTypes.Callback<BackendTypes.AccountSettings> callback) {
        final long uid = env.getActiveUserId();
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeRestGet(uid, ACCOUNT_SETTINGS_URL);
                    if (!res.ok) {
                        StockHttpJsonEngine.postError(callback,
                                StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback,
                            TwitterJsonParser.parseAccountSettings(res.json));
                } catch (Throwable t) {
                    Log.w(TAG, "fetchSettings failed", t);
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                }
            }
        });
    }

    @Override
    public void updateBooleanSetting(String key, boolean value,
                                     BackendTypes.Callback<BackendTypes.AccountSettings> callback) {
        updateStringSetting(key, value ? "true" : "false", callback);
    }

    @Override
    public void updateStringSetting(final String key, final String value,
                                    final BackendTypes.Callback<BackendTypes.AccountSettings> callback) {
        Map<String, String> params = new HashMap<String, String>();
        params.put(key, value);
        updateSettings(params, callback);
    }

    @Override
    public void updateSettings(final Map<String, String> params,
                               final BackendTypes.Callback<BackendTypes.AccountSettings> callback) {
        final long uid = env.getActiveUserId();
        final Map<String, String> bodyParams = params != null
                ? new HashMap<String, String>(params) : new HashMap<String, String>();
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeRestPostForm(
                                    uid, ACCOUNT_SETTINGS_URL, bodyParams);
                    if (!res.ok) {
                        StockHttpJsonEngine.postError(callback, toDetailedRestError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback,
                            TwitterJsonParser.parseAccountSettings(res.json));
                } catch (Throwable t) {
                    Log.w(TAG, "updateSettings failed", t);
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                }
            }
        });
    }

    @Override
    public void fetchEmailPhoneInfo(
            final BackendTypes.Callback<BackendTypes.AccountEmailPhoneInfo> callback) {
        final long uid = env.getActiveUserId();
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeRestGet(uid, EMAIL_PHONE_INFO_URL);
                    if (!res.ok) {
                        StockHttpJsonEngine.postError(callback, toDetailedRestError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback,
                            TwitterJsonParser.parseEmailPhoneInfo(res.json));
                } catch (Throwable t) {
                    Log.w(TAG, "fetchEmailPhoneInfo failed", t);
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                }
            }
        });
    }

    @Override
    public void deletePhoneNumber(final BackendTypes.Callback<Boolean> callback) {
        final long uid = env.getActiveUserId();
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeRestPostForm(
                                    uid, DELETE_PHONE_URL, Collections.<String, String>emptyMap());
                    if (!StockHarpyBackend.isRestSuccess(res)) {
                        Log.w(TAG, "deletePhoneNumber failed code=" + res.code);
                        StockHttpJsonEngine.postError(callback, toDetailedRestError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, Boolean.TRUE);
                } catch (Throwable t) {
                    Log.w(TAG, "deletePhoneNumber failed", t);
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                }
            }
        });
    }

    @Override
    public void changePassword(final String currentPassword,
                               final String newPassword,
                               final String confirmPassword,
                               final BackendTypes.Callback<Boolean> callback) {
        final long uid = env.getActiveUserId();
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                    Map<String, String> params = new HashMap<String, String>();
                    params.put("current_password", currentPassword != null ? currentPassword : "");
                    params.put("password", newPassword != null ? newPassword : "");
                    params.put("password_confirmation",
                            confirmPassword != null ? confirmPassword : "");
                    params.put("send_error_codes", "true");
                    String castleToken = tryCreateCastleToken();
                    if (castleToken != null && !castleToken.isEmpty()) {
                        params.put("castle_token", castleToken);
                    }
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeRestPostForm(
                                    uid, CHANGE_PASSWORD_URL, params);
                    if (!StockHarpyBackend.isRestSuccess(res)) {
                        Log.w(TAG, "changePassword failed code=" + res.code);
                        StockHttpJsonEngine.postError(callback, toDetailedRestError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, Boolean.TRUE);
                } catch (Throwable t) {
                    Log.w(TAG, "changePassword failed: " + t.getClass().getSimpleName());
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                }
            }
        });
    }

    @Override
    public void fetchTwoFactorStatus(
            final BackendTypes.Callback<BackendTypes.TwoFactorAuthStatus> callback) {
        final long uid = env.getActiveUserId();
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPostRead(
                                    uid, "twoFactorAuthSettings", new JSONObject());
                    if (!res.ok) {
                        StockHttpJsonEngine.postError(callback,
                                StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    if (StockHarpyBackend.hasGraphqlErrors(res.json)) {
                        StockHttpJsonEngine.postError(callback,
                                StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback,
                            TwitterJsonParser.parseTwoFactorAuthStatus(res.json));
                } catch (Throwable t) {
                    Log.w(TAG, "fetchTwoFactorStatus failed", t);
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                }
            }
        });
    }

    @Override
    public void fetchBackupCode(final BackendTypes.Callback<String> callback) {
        final long uid = env.getActiveUserId();
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeRestGet(uid, BACKUP_CODE_URL);
                    if (!res.ok) {
                        StockHttpJsonEngine.postError(callback, toDetailedRestError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback,
                            TwitterJsonParser.parseBackupCode(res.json));
                } catch (Throwable t) {
                    Log.w(TAG, "fetchBackupCode failed", t);
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                }
            }
        });
    }

    @Override
    public void regenerateBackupCode(final BackendTypes.Callback<String> callback) {
        final long uid = env.getActiveUserId();
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeRestPostJson(uid, BACKUP_CODE_URL, "{}");
                    if (!res.ok) {
                        StockHttpJsonEngine.postError(callback, toDetailedRestError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback,
                            TwitterJsonParser.parseBackupCode(res.json));
                } catch (Throwable t) {
                    Log.w(TAG, "regenerateBackupCode failed", t);
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                }
            }
        });
    }

    @Override
    public void fetchPasskeys(
            final BackendTypes.Callback<List<BackendTypes.PasskeyItem>> callback) {
        final long uid = env.getActiveUserId();
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                    JSONObject vars = new JSONObject();
                    vars.put("rest_id", String.valueOf(uid));
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPostRead(uid, "getPasskeys", vars);
                    if (!res.ok) {
                        StockHttpJsonEngine.postError(callback,
                                StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    if (StockHarpyBackend.hasGraphqlErrors(res.json)) {
                        StockHttpJsonEngine.postError(callback,
                                StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback,
                            TwitterJsonParser.parsePasskeys(res.json));
                } catch (Throwable t) {
                    Log.w(TAG, "fetchPasskeys failed", t);
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                }
            }
        });
    }

    private static String tryCreateCastleToken() {
        try {
            ClassLoader cl = StockAccountSettingsService.class.getClassLoader();
            Class<?> castleCls = Class.forName("io.castle.Castle", false, cl);
            Field instField = castleCls.getField("INSTANCE");
            Object instance = instField.get(null);
            if (instance == null) return null;
            Method create = castleCls.getMethod("createRequestToken");
            Object token = create.invoke(instance);
            if (token instanceof String) {
                String trimmed = ((String) token).trim();
                return trimmed.isEmpty() ? null : trimmed;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static BackendTypes.Error toDetailedRestError(StockHttpJsonEngine.HttpJsonResult res) {
        if (res != null && res.json != null) {
            JSONArray errs = res.json.optJSONArray("errors");
            if (errs != null && errs.length() > 0) {
                JSONObject first = errs.optJSONObject(0);
                if (first != null) {
                    int apiCode = first.optInt("code", 0);
                    String msg = first.optString("message", "").trim();
                    if (!msg.isEmpty()) {
                        BackendTypes.Error base = StockHttpJsonEngine.toBackendError(res);
                        return new BackendTypes.Error(base.kind, res.code, apiCode, msg);
                    }
                }
            }
            String err = res.json.optString("error", "").trim();
            if (!err.isEmpty()) {
                BackendTypes.Error base = StockHttpJsonEngine.toBackendError(res);
                return new BackendTypes.Error(base.kind, res.code, base.apiCode, err);
            }
        }
        return StockHarpyBackend.toRestBackendError(res);
    }
}
