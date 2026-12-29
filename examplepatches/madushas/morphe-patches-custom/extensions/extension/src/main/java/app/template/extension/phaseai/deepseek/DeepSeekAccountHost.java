package app.template.extension.phaseai.deepseek;

import android.content.Context;

import app.template.extension.phaseai.accounts.AccountHost;
import app.template.extension.phaseai.accounts.AccountSession;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Method;

/** DeepSeek host adapter over the default MMKV store key {@code key_user_info}. */
final class DeepSeekAccountHost implements AccountHost {
    static final String SESSION_KEY = "key_user_info";

    interface SessionStore {
        String read();

        boolean write(String value);

        boolean clear();
    }

    private final SessionStore session;

    DeepSeekAccountHost(SessionStore session) {
        this.session = session;
    }

    static DeepSeekAccountHost create(Context context) {
        return new DeepSeekAccountHost(new ReflectiveMmkvSession(context));
    }

    @Override
    public String namespace() {
        return DeepSeekAccounts.NAMESPACE;
    }

    @Override
    public AccountSession readCurrent() {
        return parseSession(session.read());
    }

    @Override
    public boolean restoreSession(AccountSession account) {
        if (account == null || !AccountSession.isValidId(account.id())) return false;
        AccountSession parsed = parseSession(account.payload());
        if (parsed == null || !account.id().equals(parsed.id())) return false;
        return session.write(account.payload());
    }

    @Override
    public boolean clearLiveSession() {
        return session.clear();
    }

    /**
     * Extracts the account id/label/session from DeepSeek's serialized KVAppUserInfo JSON.
     * Label order follows the host model: email, masked mobile, then first profile email/name.
     */
    static AccountSession parseSession(String session) {
        if (session == null || session.isEmpty()) return null;
        try {
            JSONObject user = new JSONObject(session);
            String id = stringField(user, "id");
            String token = stringField(user, "token");
            if (!AccountSession.isValidId(id) || token.isEmpty()) return null;
            return new AccountSession(id, label(user), session);
        } catch (JSONException failure) {
            return null;
        }
    }

    private static String label(JSONObject user) {
        String email = stringField(user, "email");
        if (!email.isEmpty()) return email;
        String mobile = stringField(user, "mobile_number");
        if (mobile.length() == 11) {
            return mobile.substring(0, 3) + "****" + mobile.substring(7);
        }
        JSONArray profiles = user.optJSONArray("id_profiles");
        JSONObject profile = profiles == null ? null : profiles.optJSONObject(0);
        if (profile != null) {
            for (String field : new String[]{"email", "name"}) {
                String value = stringField(profile, field);
                if (!value.isEmpty()) return value;
            }
        }
        return "";
    }

    private static String stringField(JSONObject object, String field) {
        if (object == null || object.isNull(field)) return "";
        Object value = object.opt(field);
        return value instanceof String ? (String) value : "";
    }

    private static final class ReflectiveMmkvSession implements SessionStore {
        private final Context context;

        ReflectiveMmkvSession(Context context) {
            this.context = context;
        }

        @Override
        public String read() {
            try {
                Object mmkv = mmkv();
                return (String) mmkv.getClass()
                        .getMethod("getString", String.class, String.class)
                        .invoke(mmkv, SESSION_KEY, null);
            } catch (Throwable failure) {
                return null;
            }
        }

        @Override
        public boolean write(String value) {
            try {
                Object mmkv = mmkv();
                Object editor = mmkv.getClass()
                        .getMethod("putString", String.class, String.class)
                        .invoke(mmkv, SESSION_KEY, value);
                sync(editor);
                Object readBack = mmkv.getClass()
                        .getMethod("getString", String.class, String.class)
                        .invoke(mmkv, SESSION_KEY, null);
                return value.equals(readBack);
            } catch (Throwable failure) {
                return false;
            }
        }

        @Override
        public boolean clear() {
            try {
                Object mmkv = mmkv();
                Object editor = mmkv.getClass()
                        .getMethod("remove", String.class)
                        .invoke(mmkv, SESSION_KEY);
                sync(editor);
                Object readBack = mmkv.getClass()
                        .getMethod("getString", String.class, String.class)
                        .invoke(mmkv, SESSION_KEY, null);
                return readBack == null;
            } catch (Throwable failure) {
                return false;
            }
        }

        private Object mmkv() throws Throwable {
            Object instance = DeepSeekHooks.defaultMmkv(context);
            if (instance == null) throw new IllegalStateException("MMKV is not initialized");
            return instance;
        }

        private static void sync(Object editor) throws Exception {
            if (editor == null) throw new IllegalStateException("MMKV editor is missing");
            Method apply = editor.getClass().getMethod("apply");
            apply.invoke(editor);
        }
    }
}
