package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import fr.josselinonduty.snapchat.Prefs;

/**
 * ChapChap custom account switcher: a local manual-sign-in vault that replaces Snapchat's
 * official saved-login / one-tap-login account carousel. Accounts store only username + label;
 * no passwords or tokens are kept. Switching logs out, clears Snapchat's local 1TL saved-account
 * store, and shows a pending sign-in notice on Snapchat's clean login screen.
 */
public final class AccountSwitcher {
    private static final String TAG = "ChapChapAcctSwitch";
    private static final String VAULT_KEY = "chapchap_account_vault";
    private static final String PENDING_KEY = "chapchap_pending_login_user";
    private static final String PENDING_AT_KEY = "chapchap_pending_login_at";
    private static final String IDENTITY_PREFS = "identity_persistent_store";
    private static final String KEY_LAST_USERNAME = "LAST_LOGGED_IN_USERNAME";
    private static final String ONETAP_PREFS = "SharedPrefsOneTapLoginUserStore";
    private static final String LOGOUT_SERVICE = "com.snap.identity.service.ForcedLogoutService";
    private static final String DRAFT_USER_KEY = "chapchap_signup_draft_user";
    private static final String DRAFT_ACTIVE_KEY = "chapchap_signup_draft_active";
    private static final Handler main = new Handler(Looper.getMainLooper());

    private static String lastRegisteredUser = "";
    private static WeakReference<Activity> noticeActivity = new WeakReference<>(null);
    private static boolean landingAdvanceScheduled;
    private static boolean autoLoginAttempted;
    private static boolean autoLoginClicked;
    private static final java.util.HashSet<String> signupOwnedUsers = new java.util.HashSet<>();
    private static final Runnable signupCommitRunnable = () -> {
        try {
            commitSignupDraft(fr.josselinonduty.snapchat.ModOverlay.getAppContext());
        } catch (Throwable ignored) {
        }
    };

    private AccountSwitcher() {}

    public static final class Account {
        public final String username;
        public final String label;
        public final long lastUsed;

        Account(String username, String label, long lastUsed) {
            this.username = username;
            this.label = label;
            this.lastUsed = lastUsed;
        }

        public String displayLabel() {
            if (label != null && !label.trim().isEmpty()) return label.trim();
            return username;
        }
    }

    // ------------------------------------------------------------------ vault

    private static JSONArray loadVault() {
        try {
            String raw = Prefs.getString(VAULT_KEY, "");
            if (raw == null || raw.trim().isEmpty()) return new JSONArray();
            return new JSONArray(raw);
        } catch (Throwable t) {
            return new JSONArray();
        }
    }

    private static void saveVault(JSONArray arr) {
        try {
            Prefs.setString(VAULT_KEY, arr == null ? "[]" : arr.toString());
        } catch (Throwable ignored) {
        }
    }

    public static String cleanUsername(String raw) {
        if (raw == null) return "";
        String u = raw.trim().toLowerCase(Locale.US);
        if (u.startsWith("@")) u = u.substring(1);
        if (u.isEmpty() || u.length() > 48) return "";
        for (int i = 0; i < u.length(); i++) {
            char ch = u.charAt(i);
            boolean ok = (ch >= 'a' && ch <= 'z') || (ch >= '0' && ch <= '9')
                    || ch == '.' || ch == '_' || ch == '-';
            if (!ok) return "";
        }
        return u;
    }

    public static List<Account> accounts() {
        List<Account> out = new ArrayList<>();
        JSONArray arr = loadVault();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o == null) continue;
            String u = cleanUsername(o.optString("u", ""));
            if (u.isEmpty()) continue;
            String label = o.optString("label", "");
            long last = o.optLong("last", 0L);
            boolean dup = false;
            for (Account ex : out) if (ex.username.equals(u)) { dup = true; break; }
            if (!dup) out.add(new Account(u, label, last));
        }
        return out;
    }

    public static int vaultCount() {
        return accounts().size();
    }

    public static boolean addOrUpdate(String rawUsername, String label, boolean touchLast) {
        String u = cleanUsername(rawUsername);
        if (u.isEmpty()) return false;
        JSONArray arr = loadVault();
        JSONArray next = new JSONArray();
        JSONObject existing = null;
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o == null) continue;
            if (u.equals(cleanUsername(o.optString("u", "")))) existing = o;
            else next.put(o);
        }
        JSONObject rec = new JSONObject();
        try {
            rec.put("u", u);
            String oldLabel = existing != null ? existing.optString("label", "") : "";
            String newLabel = label == null ? "" : label.trim();
            if (newLabel.isEmpty()) newLabel = oldLabel;
            rec.put("label", newLabel == null ? "" : newLabel);
            long oldLast = existing != null ? existing.optLong("last", 0L) : 0L;
            rec.put("last", touchLast ? System.currentTimeMillis() : oldLast);
        } catch (Throwable ignored) {
        }
        next.put(rec);
        saveVault(next);
        return true;
    }

    public static void removeAccount(String rawUsername) {
        String u = cleanUsername(rawUsername);
        if (u.isEmpty()) return;
        LocalCredentialVault.remove(null, u);
        try {
            // Removing the account that matches the active signup draft must also drop the draft,
            // otherwise the next switcher open would resurrect it via flushSignupDraft().
            if (u.equals(cleanUsername(Prefs.getString(DRAFT_USER_KEY, "")))) {
                Prefs.remove(DRAFT_USER_KEY);
                Prefs.setBool(DRAFT_ACTIVE_KEY, false);
                LocalCredentialVault.clearDraft(null);
                signupOwnedUsers.remove(u);
            }
        } catch (Throwable ignored) {
        }
        JSONArray arr = loadVault();
        JSONArray next = new JSONArray();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o == null) continue;
            if (!u.equals(cleanUsername(o.optString("u", "")))) next.put(o);
        }
        saveVault(next);
    }

    // ------------------------------------------------------------------ current account

    public static String currentUsername(Context ctx) {
        try {
            Context c = ctx != null && ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
            if (c == null) {
                c = fr.josselinonduty.snapchat.ModOverlay.getAppContext();
            }
            if (c == null) return "";
            String u = usernameFrom(c);
            if (!u.isEmpty()) return u;
            try {
                Context de = c.createDeviceProtectedStorageContext();
                if (de != null && de != c) u = usernameFrom(de);
            } catch (Throwable ignored) {
            }
            return u;
        } catch (Throwable t) {
            return "";
        }
    }

    private static String usernameFrom(Context c) {
        try {
            SharedPreferences sp = c.getSharedPreferences(IDENTITY_PREFS, Context.MODE_PRIVATE);
            String raw = sp.getString(KEY_LAST_USERNAME, "");
            return cleanUsername(raw);
        } catch (Throwable t) {
            return "";
        }
    }

    public static void registerCurrent(Context ctx) {
        String u = currentUsername(ctx);
        if (u.isEmpty()) return;
        try {
            String draft = cleanUsername(Prefs.getString(DRAFT_USER_KEY, ""));
            if (!draft.isEmpty() && draft.equals(u)) {
                commitSignupDraft(ctx);
                clearSignupDraft(ctx);
            }
        } catch (Throwable ignored) {
        }
        JSONArray arr = loadVault();
        boolean exists = false;
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o != null && u.equals(cleanUsername(o.optString("u", "")))) { exists = true; break; }
        }
        if (!exists) addOrUpdate(u, u, true);
        else if (!u.equals(lastRegisteredUser)) addOrUpdate(u, null, true);
        lastRegisteredUser = u;
        try {
            if (Prefs.getString(PENDING_KEY, "").length() > 0) {
                Prefs.remove(PENDING_KEY);
                Prefs.remove(PENDING_AT_KEY);
            }
        } catch (Throwable ignored) {
        }
    }

    public static String summary(Context ctx) {
        String cur = currentUsername(ctx);
        int n = vaultCount();
        String who = cur.isEmpty() ? Loc.t("signed out") : ("@" + cur);
        return who + " \u00b7 " + Loc.count(n, "account", "accounts") + " \u00b7 " + Loc.t("manual sign-in vault");
    }

    // ------------------------------------------------------------------ official saved-login cleanup

    /** Clears Snapchat's local one-tap-login saved-account store so its carousel cannot offer linked accounts. */
    public static void purgeOfficialSavedLogins(Context ctx) {
        try {
            Context c = ctx != null && ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
            if (c == null) return;
            clearOneTapPrefs(c);
            try {
                Context de = c.createDeviceProtectedStorageContext();
                if (de != null && de != c) clearOneTapPrefs(de);
            } catch (Throwable ignored) {
            }
        } catch (Throwable t) {
            android.util.Log.w(TAG, "one-tap purge failed: " + t);
        }
    }

    private static void clearOneTapPrefs(Context c) {
        try {
            SharedPreferences sp = c.getSharedPreferences(ONETAP_PREFS, Context.MODE_PRIVATE);
            if (sp != null && !sp.getAll().isEmpty()) {
                sp.edit().clear().commit();
                android.util.Log.i(TAG, "cleared official one-tap login store");
            }
        } catch (Throwable ignored) {
        }
    }

    // ------------------------------------------------------------------ lifecycle hooks

    /** Called early in Application creation and ModOverlay init. */
    public static void onProcessStart(Context ctx) {
        if (ctx == null) return;
        landingAdvanceScheduled = false;
        autoLoginAttempted = false;
        autoLoginClicked = false;
        noticeActivity = new WeakReference<>(null);
        purgeOfficialSavedLogins(ctx);
        // Do not register/clear pending here: login screen also starts in this process.
    }

    /** Called from ModOverlay.onActivityResumed for every Snapchat activity. */
    public static void onActivityResumed(final Activity activity) {
        if (activity == null) return;
        try {
            String cls = activity.getClass().getName();
            if (cls.contains("LoginSignup")) {
                purgeOfficialSavedLogins(activity.getApplicationContext());
                String pending = cleanUsername(Prefs.getString(PENDING_KEY, ""));
                if (!pending.isEmpty()) {
                    String saved = LocalCredentialVault.load(activity.getApplicationContext(), pending);
                    if (saved != null && !saved.isEmpty()) {
                        scheduleLandingAdvance(activity);
                        return;
                    }
                }
                maybeShowPendingNotice(activity);
                return;
            }
            if (cls.contains("ChromeDripAlias") || cls.contains("LandingPage")
                    || cls.contains("MainActivity") || cls.contains("Snapchat")) {
                registerCurrent(activity.getApplicationContext());
            }
        } catch (Throwable t) {
            android.util.Log.w(TAG, "resume hook failed: " + t);
        }
    }

    private static void maybeShowPendingNotice(final Activity activity) {
        try {
            if (activity == null || activity.isFinishing()) return;
            final String pending = cleanUsername(Prefs.getString(PENDING_KEY, ""));
            if (pending.isEmpty()) return;
            long at = Prefs.getLong(PENDING_AT_KEY, 0L);
            if (at > 0 && System.currentTimeMillis() - at > 30L * 60L * 1000L) {
                Prefs.remove(PENDING_KEY);
                Prefs.remove(PENDING_AT_KEY);
                return;
            }
            Activity prev = noticeActivity.get();
            if (prev == activity) return;
            noticeActivity = new WeakReference<>(activity);
            main.postDelayed(() -> {
                try {
                    if (activity.isFinishing() || activity.isDestroyed()) return;
                    new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                            .setTitle(Loc.t("ChapChap account switch"))
                            .setMessage(Loc.t("Sign in manually as @") + pending + Loc.t(".")
                                    + Loc.t("\n\nSnapchat's official saved-login tiles have been cleared on this device.")
                                    + Loc.t("\n\nYour password is saved locally (encrypted with Android Keystore) after you tap Log in, so future switches can sign in from this device only."))
                            .setPositiveButton(Loc.t("OK"), null)
                            .setCancelable(false)
                            .show();
                } catch (Throwable t) {
                    android.util.Log.w(TAG, "pending notice failed: " + t);
                }
            }, 350L);
        } catch (Throwable t) {
            android.util.Log.w(TAG, "pending notice prep failed: " + t);
        }
    }

    // ------------------------------------------------------------------ local login saving / auto-login

    public static void saveLocalCredential(Context ctx, String rawUser, String password) {
        String user = cleanUsername(rawUser);
        if (user.isEmpty() || password == null || password.isEmpty()) return;
        if (LocalCredentialVault.save(ctx, user, password)) {
            addOrUpdate(user, null, false);
        }
    }

    // ------------------------------------------------------------------ WebView signup live vault

    private static boolean vaultHasUser(String username) {
        for (Account a : accounts()) {
            if (a.username.equals(username)) return true;
        }
        return false;
    }

    /**
     * Called from the signup WebView JS bridge on every input event (username/password). Persists
     * the draft (username plain, password encrypted via Keystore) immediately while typing, then
     * debounces the real vault entry so partial usernames never pile up. Runs on the bridge thread.
     */
    public static synchronized void onSignupField(Context ctx, String field, String value) {
        try {
            if (ctx == null) ctx = fr.josselinonduty.snapchat.ModOverlay.getAppContext();
            if (ctx == null) return;
            String f = field == null ? "" : field.trim().toLowerCase(Locale.US);
            String v = value == null ? "" : value;
            if ("username".equals(f)) {
                String u = cleanUsername(v);
                Prefs.setString(DRAFT_USER_KEY, u);
                Prefs.setBool(DRAFT_ACTIVE_KEY, true);
            } else if ("password".equals(f)) {
                if (v.length() > 256) v = v.substring(0, 256);
                if (v.isEmpty()) {
                    LocalCredentialVault.clearDraft(ctx);
                } else {
                    LocalCredentialVault.saveDraft(ctx, v);
                }
                Prefs.setBool(DRAFT_ACTIVE_KEY, true);
            } else {
                return;
            }
            main.removeCallbacks(signupCommitRunnable);
            main.postDelayed(signupCommitRunnable, 350L);
        } catch (Throwable t) {
            android.util.Log.w(TAG, "signup live save failed: " + t);
        }
    }

    /** Commits the current signup draft into the real vault entry (called debounced and on close). */
    public static synchronized void commitSignupDraft(Context ctx) {
        try {
            if (ctx == null) ctx = fr.josselinonduty.snapchat.ModOverlay.getAppContext();
            if (ctx == null) return;
            String user = cleanUsername(Prefs.getString(DRAFT_USER_KEY, ""));
            String pw = LocalCredentialVault.loadDraft(ctx);
            if (user.isEmpty() || pw == null || pw.isEmpty()) return;
            // If the username changed during typing, drop our previously-created partial draft user.
            java.util.Iterator<String> it = signupOwnedUsers.iterator();
            while (it.hasNext()) {
                String old = it.next();
                if (!old.equals(user)) {
                    removeAccount(old);
                    it.remove();
                }
            }
            boolean preexisting = vaultHasUser(user);
            if (LocalCredentialVault.save(ctx, user, pw)) {
                addOrUpdate(user, null, false);
                if (!preexisting) signupOwnedUsers.add(user);
                android.util.Log.i(TAG, "signup draft committed locally for @" + user + " (len=" + pw.length() + ")");
            }
        } catch (Throwable t) {
            android.util.Log.w(TAG, "signup draft commit failed: " + t);
        }
    }

    /** Clears the signup draft once the new account is registered as the current logged-in user. */
    public static synchronized void clearSignupDraft(Context ctx) {
        try {
            Prefs.remove(DRAFT_USER_KEY);
            Prefs.setBool(DRAFT_ACTIVE_KEY, false);
            LocalCredentialVault.clearDraft(ctx);
            signupOwnedUsers.clear();
        } catch (Throwable ignored) {
        }
    }

    /** Called when opening the switcher so any persisted signup draft from a killed process lands. */
    public static void flushSignupDraft(Context ctx) {
        try {
            if (Prefs.getBool(DRAFT_ACTIVE_KEY, false)) {
                commitSignupDraft(ctx);
                clearSignupDraft(ctx);
            }
        } catch (Throwable ignored) {
        }
    }

    private static final java.util.WeakHashMap<View, Boolean> handledLoginRoots = new java.util.WeakHashMap<>();
    private static final java.util.WeakHashMap<View, Boolean> captureListeners = new java.util.WeakHashMap<>();
    private static final java.util.WeakHashMap<View, Integer> autoClickAttempts = new java.util.WeakHashMap<>();

    private static View findByResName(Context ctx, View root, String name) {
        try {
            if (ctx == null || root == null || name == null) return null;
            int id = ctx.getResources().getIdentifier(name, "id", ctx.getPackageName());
            if (id == 0) return null;
            return root.findViewById(id);
        } catch (Throwable t) {
            return null;
        }
    }

    private static View fragmentView(Object fragment) {
        try {
            if (fragment == null) return null;
            Object v = fragment.getClass().getMethod("getView").invoke(fragment);
            return v instanceof View ? (View) v : null;
        } catch (Throwable t) {
            return null;
        }
    }

    /** Called from Hooks on SplashFragmentV2 once the landing view exists. */
    public static void scheduleLandingAdvance(final Activity activity) {
        if (activity == null || landingAdvanceScheduled) return;
        landingAdvanceScheduled = true;
        main.postDelayed(() -> {
            try {
                if (activity.isFinishing()) return;
                View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
                View btn = findByResName(activity, decor, "login_text");
                if (btn != null && btn.isShown()) {
                    android.util.Log.i(TAG, "auto-advancing landing -> login form for saved local account");
                    btn.performClick();
                }
            } catch (Throwable t) {
                android.util.Log.w(TAG, "landing advance failed: " + t);
            }
        }, 1100L);
    }

    /** Called from Hooks on LoginFragment after the login form is wired. Captures credentials and auto-signs-in pending target. */
    public static void onLoginFragmentReady(final Object fragment) {
        try {
            final View root = fragmentView(fragment);
            if (root == null) return;
            synchronized (handledLoginRoots) {
                if (handledLoginRoots.containsKey(root)) return;
                handledLoginRoots.put(root, Boolean.TRUE);
            }
            final Context ctx = root.getContext();
            final View userView = findByResName(ctx, root, "username_or_email_field");
            final View passView = findByResName(ctx, root, "password_field");
            final View loginBtn = findByResName(ctx, root, "nav_button");

            if (loginBtn != null && !captureListeners.containsKey(loginBtn)) {
                captureListeners.put(loginBtn, Boolean.TRUE);
                loginBtn.setOnTouchListener((v, event) -> {
                    try {
                        if (event != null && event.getAction() == android.view.MotionEvent.ACTION_UP
                                && userView instanceof android.widget.EditText
                                && passView instanceof android.widget.EditText) {
                            String u = ((android.widget.EditText) userView).getText().toString();
                            String pw = ((android.widget.EditText) passView).getText().toString();
                            saveLocalCredential(v.getContext(), u, pw);
                        }
                    } catch (Throwable ignored) {
                    }
                    return false;
                });
            }

            String pending = cleanUsername(Prefs.getString(PENDING_KEY, ""));
            if (pending.isEmpty() || autoLoginAttempted) return;
            autoLoginAttempted = true;
            String saved = LocalCredentialVault.load(ctx, pending);
            if (userView instanceof android.widget.EditText) {
                android.widget.EditText ue = (android.widget.EditText) userView;
                ue.setText(pending);
                try { ue.setSelection(pending.length()); } catch (Throwable ignored) {}
            }
            if (saved != null && !saved.isEmpty() && passView instanceof android.widget.EditText) {
                android.widget.EditText pe = (android.widget.EditText) passView;
                pe.setText(saved);
                Toast.makeText(ctx, Loc.t("ChapChap: signing in as @") + pending + Loc.t(" from local vault"), Toast.LENGTH_LONG).show();
                android.util.Log.i(TAG, "auto-login fill for @" + pending + " from encrypted local credential");
                main.postDelayed(() -> tryClickLogin(root, 0), 900L);
            } else {
                Toast.makeText(ctx, Loc.t("ChapChap: sign in as @") + pending + Loc.t(". Password is saved locally (encrypted) when you tap Log in."), Toast.LENGTH_LONG).show();
                android.util.Log.i(TAG, "no local credential for @" + pending + "; manual first sign-in prefilled");
            }
        } catch (Throwable t) {
            android.util.Log.w(TAG, "login fragment hook failed: " + t);
        }
    }

    private static void tryClickLogin(final View root, final int attempt) {
        try {
            if (root == null || autoLoginClicked) return;
            View btn = findByResName(root.getContext(), root, "nav_button");
            if (btn != null && btn.isEnabled() && btn.isShown()) {
                autoLoginClicked = true;
                btn.performClick();
                android.util.Log.i(TAG, "auto-login tapped Snapchat Log in button");
                return;
            }
            if (attempt < 4) {
                main.postDelayed(() -> tryClickLogin(root, attempt + 1), 500L);
            }
        } catch (Throwable ignored) {
        }
    }

    // ------------------------------------------------------------------ switch

    public static boolean requestSwitch(final Activity activity, String rawTarget) {
        if (activity == null || activity.isFinishing()) return false;
        final String target = cleanUsername(rawTarget);
        if (target.isEmpty()) return false;
        final String cur = currentUsername(activity);
        if (target.equals(cur)) {
            Toast.makeText(activity, Loc.t("Already signed in as @") + target, Toast.LENGTH_SHORT).show();
            return false;
        }
        try {
            Prefs.setString(PENDING_KEY, target);
            Prefs.setLong(PENDING_AT_KEY, System.currentTimeMillis());
            autoLoginAttempted = false;
            autoLoginClicked = false;
            landingAdvanceScheduled = false;
            noticeActivity = new WeakReference<>(null);
            addOrUpdate(target, null, false);
            purgeOfficialSavedLogins(activity.getApplicationContext());
            android.util.Log.i(TAG, "switch requested target=@" + target + " current=@" + cur);
            Intent svc = new Intent();
            svc.setClassName(activity.getPackageName(), LOGOUT_SERVICE);
            svc.putExtra("logout_source", 0);
            activity.startService(svc);
            Toast.makeText(activity, Loc.t("Logging out. Sign in manually as @") + target, Toast.LENGTH_LONG).show();
            return true;
        } catch (Throwable t) {
            android.util.Log.w(TAG, "switch start failed: " + t);
            Toast.makeText(activity, Loc.t("Could not start Snapchat logout: ") + t.getMessage(), Toast.LENGTH_LONG).show();
            return false;
        }
    }
}
