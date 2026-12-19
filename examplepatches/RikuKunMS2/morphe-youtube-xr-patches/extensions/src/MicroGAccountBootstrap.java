package app.ytvr.extension;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.accounts.AccountManagerCallback;
import android.content.ContentProviderClient;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Parcelable;
import android.util.Log;

/**
 * Android XR only: the phone-parity account bridge between the clone and microG.
 *
 * <p>Why this exists (all measured on the Puck, MicroG RE 7.3.1 + its own decompiled services.jar,
 * 2026-11-20): the app's sign-in gate ({@code klz}) enumerates through {@code
 * AccountManager.getAccountsByTypeForPackage(type, pkg)}, which this OS HARD-GATES to empty for any
 * caller that is not uid 1000 and does not share the authenticator's signature — before any
 * visibility lookup, so no row, toggle or permission can ever satisfy it for a foreign-signed
 * clone. And this image ships no account picker at all (no PICK_ACCOUNT resolver, no API-33 {@code
 * newChooseAccountIntent} overload), so the platform UI that normally writes the per-package
 * visibility row does not exist here. Working phone ReVanced/Morphe setups never hit that call:
 * phone YouTube enumerates through the GMS auth-accounts provider, which our GmsCore redirect
 * routes to microG — microG answers under its own uid as the {@code app.revanced} authenticator,
 * visibility-free. Hence the shipped mechanism: the patch rewrites every {@code
 * getAccountsByTypeForPackage} call site to {@link #accounts(AccountManager, String)} below
 * (provider first, {@code getAccountsByType} fallback). Zero user taps.
 *
 * <p>The bootstrap itself now only: captures the app Context the helper needs, runs the one-shot
 * enumeration diagnostics line, and — until the gate is first satisfied — keeps the legacy
 * token-worker as a last resort (it cannot mint for the spoofed XR identity, Google answers {@code
 * UNREGISTERED_ON_API_CONSOLE}; it stays only as the historic path for exotic setups).
 *
 * <p>On Quest (no microG) {@link Context#getContentResolver()} finds no such authority and the
 * client is null: everything here is a silent no-op there. All failures are swallowed — this must
 * never be able to break startup, mirroring every other Application.onCreate rider in this bundle.
 */
public final class MicroGAccountBootstrap {
    private static final String TAG = "YtvrMicroGAcct";
    private static final String AUTHORITY = "app.revanced.android.gms.auth.accounts";
    private static final String METHOD = "get_accounts";
    private static final String EXTRA_ACCOUNTS = "accounts";
    private static final String ACCOUNT_TYPE = "app.revanced";

    /** Ungated tag for the xr.27p identity probe build only (never in a ship build). */
    private static final String IDENT_TAG = "YtvrIdent";

    /** Counts Lokm; (accounts_list RPC descriptor) constructions; log first 3 + every 10th. */
    private static final java.util.concurrent.atomic.AtomicInteger RPC_BUILDS =
            new java.util.concurrent.atomic.AtomicInteger();

    /**
     * YouTube's OAuth2 scope, requested the way the GMS/ReVanced ecosystem does (microG maps
     * oauth2: scopes through its own endpoint handling). Note the legacy audience:server:client_id:
     * form expects a Web OAuth client ID, never a package name.
     */
    private static final String TOKEN_TYPE = "oauth2:https://www.googleapis.com/auth/youtube";

    /**
     * The preference file these screens' widgets use (see the settings-storage note in AGENTS.md).
     */
    private static final String PREFS = "youtube";

    private static final String PREF_DONE = "ytvr_mod_microg_bootstrap_done";

    private static boolean attempted = false;

    /**
     * Captured at bootstrap (Application.onCreate): the klz call-site helper below needs a Context
     * for the provider call and the app's own call sites pass no one.
     */
    private static volatile Context sApp;

    /**
     * Phone-parity account enumeration for the app's own gate sites (Fix P, 2026-11-20). Measured
     * device truth (decompiled /system/framework/services.jar, sdk 36): {@code
     * AccountManager.getAccountsByTypeForPackage} HARD-GATES to empty for any caller that is not
     * system and does not share the authenticator's signature — no visibility row, toggle, or
     * permission can satisfy it for a foreign-signed clone. Working phone ReVanced/Morphe setups
     * never hit that call: phone YouTube enumerates through the GMS auth-accounts provider ({@code
     * call("get_accounts", <type>)}), which microG answers under its own uid as the type's
     * authenticator — visibility-free. So this helper replaces the gated platform call: provider
     * first (works with zero taps even if the microG visibility toggle is OFF), and {@code
     * getAccountsByType} as fallback (honours the "Allow apps to find accounts" wildcard — measured
     * 1 account — and the silent no-op when microG RE is absent, returning empty). Never null,
     * never throws.
     */
    public static Account[] accounts(AccountManager accountManager, String accountType) {
        Context app = sApp;
        if (app != null && accountType != null) {
            try {
                ContentProviderClient client =
                        app.getContentResolver().acquireUnstableContentProviderClient(AUTHORITY);
                if (client != null) {
                    try {
                        Bundle result = client.call(METHOD, accountType, null);
                        Parcelable[] raw =
                                result == null ? null : result.getParcelableArray(EXTRA_ACCOUNTS);
                        if (raw != null && raw.length > 0) {
                            Account[] out = new Account[raw.length];
                            int n = 0;
                            for (Parcelable p : raw) {
                                if (p instanceof Account) {
                                    out[n++] = (Account) p;
                                }
                            }
                            if (n > 0) {
                                if (n < out.length) {
                                    Account[] trimmed = new Account[n];
                                    System.arraycopy(out, 0, trimmed, 0, n);
                                    out = trimmed;
                                }
                                Log.i(TAG, "gate enumeration via provider: " + n + " account(s)");
                                return out;
                            }
                        }
                    } finally {
                        client.close();
                    }
                }
            } catch (Throwable t) {
                Log.i(TAG, "gate enumeration provider failed (" + t + "), platform fallback");
            }
        }
        try {
            Account[] fallback = accountManager.getAccountsByType(accountType);
            Log.i(
                    TAG,
                    "gate enumeration via getAccountsByType: " + fallback.length + " account(s)");
            return fallback;
        } catch (Throwable t) {
            Log.i(TAG, "gate enumeration fallback failed: " + t);
            return new Account[0];
        }
    }

    /**
     * Sign-in-flow enumeration for the app's own account service (xr.24, G11 follow-up). The
     * account screen's aggregator ({@code lwk.b()} / {@code lst}) asks the GMS session manager
     * ({@code gyh.l()}) for the signed-in accounts, and its modern branch routes through the GMS
     * GoogleAuthClient API — which MicroG RE 7.3.1 does not implement AT ALL: every method of its
     * {@code GoogleAuthServiceImpl} logs "Not yet implemented" and answers {@code INTERNAL_ERROR +
     * emptyList}. That path therefore always returns 0 accounts, and the UI falls through to {@code
     * gfj.b() → AccountManager.addAccount → microG LoginActivity} even when an account exists
     * (measured on-device 2026-11-20: {@code START …/LoginActivity … from uid (clone)}). The patch
     * redirects every {@code gyh.l()} call site here — the same provider-first enumeration the gate
     * helper uses, from {@code sApp}, zero-register so the 35c call sites swap 1:1 without size
     * change. An empty array (no microG, no account, or before Application.onCreate captured a
     * Context) is the app's existing 0-account branch, which correctly offers "Add account". Never
     * null, never throws.
     */
    public static Account[] accountsForSignin() {
        Context app = sApp;
        if (app == null) {
            Log.i(TAG, "sign-in enumeration: no Application context yet, returning 0 accounts");
            return new Account[0];
        }
        try {
            Account[] result = accounts(AccountManager.get(app), ACCOUNT_TYPE);
            Log.i(
                    TAG,
                    "sign-in enumeration: "
                            + result.length
                            + " account(s)"
                            + (result.length > 0 ? " [" + result[0] + "]" : ""));
            return result;
        } catch (Throwable t) {
            Log.i(TAG, "sign-in enumeration failed: " + t);
            return new Account[0];
        }
    }

    private MicroGAccountBootstrap() {}

    public static void bootstrap(final Context appContext) {
        synchronized (MicroGAccountBootstrap.class) {
            if (attempted) {
                return;
            }
            attempted = true;
        }
        try {
            sApp = appContext.getApplicationContext();
            // xr.27p2 discriminator: once-per-process identity dump anchored HERE (extension
            // code — zero dex-patch risk) instead of the first huu.b call: on XR the app never
            // executes huu at all (probe build 27p: zero hits), so hypothesis A (stale
            // user_signed_out) was never actually measured. Delayed so the app's own account
            // layer has initialized before we read its files.
            new android.os.Handler(android.os.Looper.getMainLooper())
                    .postDelayed(
                            new Runnable() {
                                @Override
                                public void run() {
                                    Context a = sApp;
                                    if (a != null) {
                                        logIdentity(a);
                                        dumpAccountsDb(a);
                                    }
                                }
                            },
                            6000L);
            final SharedPreferences prefs =
                    appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            final AccountManager accountManager = AccountManager.get(appContext);
            // Dev diagnostic: enumerates the raw platform paths asynchronously so startup is not
            // blocked.
            new Thread(
                            new Runnable() {
                                @Override
                                public void run() {
                                    try {
                                        int n1 =
                                                accountManager.getAccountsByType(ACCOUNT_TYPE)
                                                        .length;
                                        int n2;
                                        try {
                                            n2 =
                                                    accountManager.getAccountsByTypeForPackage(
                                                                    ACCOUNT_TYPE,
                                                                    appContext.getPackageName())
                                                            .length;
                                        } catch (Throwable t) {
                                            n2 = -1;
                                            Log.i(TAG, "getAccountsByTypeForPackage threw: " + t);
                                        }
                                        String n3;
                                        try {
                                            Account[] all =
                                                    accountManager.getAccountsByTypeForPackage(
                                                            null, appContext.getPackageName());
                                            StringBuilder sb = new StringBuilder();
                                            for (Account a : all) {
                                                if (sb.length() > 0) {
                                                    sb.append(',');
                                                }
                                                sb.append(a.name).append('/').append(a.type);
                                            }
                                            n3 = all.length + "[" + sb + "]";
                                        } catch (Throwable t) {
                                            n3 = "threw " + t;
                                        }
                                        String vis;
                                        try {
                                            vis =
                                                    String.valueOf(
                                                            accountManager
                                                                    .getAccountsAndVisibilityForPackage(
                                                                            appContext
                                                                                    .getPackageName(),
                                                                            ACCOUNT_TYPE));
                                        } catch (Throwable t) {
                                            vis = "threw " + t;
                                        }
                                        Log.i(
                                                TAG,
                                                "ENUMERATION probe: getAccountsByType="
                                                        + n1
                                                        + " getAccountsByTypeForPackage(type)="
                                                        + n2
                                                        + " getAccountsByTypeForPackage(null)="
                                                        + n3
                                                        + " visibilityMap="
                                                        + vis);
                                    } catch (Throwable t) {
                                        Log.i(TAG, "ENUMERATION probe failed: " + t);
                                    }
                                }
                            },
                            "ytvr-enum-probe")
                    .start();
            Account[] curAccounts = accounts(accountManager, ACCOUNT_TYPE);
            if (curAccounts.length > 0) {
                seedPrimordialIdentity(appContext, curAccounts[0], curAccounts);
            }
            if (prefs.getBoolean(PREF_DONE, false)) {
                return;
            }
            // The app's own gate (klz — rewritten by the patch to call accounts() below) enumerates
            // provider-first with a getAccountsByType fallback, so THIS count is the sign-in gate's
            // answer now: non-empty means the modal renders the account with zero taps, whatever
            // the
            // OS visibility system thinks (measured 2026-11-20: the raw ForPackage(type) call the
            // gate used before is hard-gated to 0 on this OS even with the microG wildcard row).
            if (curAccounts.length > 0) {
                Log.i(TAG, "app-gate enumeration non-empty — sign-in gate will pass, done");
                prefs.edit().putBoolean(PREF_DONE, true).apply();
                return;
            }
            final Context context = appContext.getApplicationContext();
            Thread worker =
                    new Thread(
                            new Runnable() {
                                @Override
                                public void run() {
                                    try {
                                        ContentProviderClient client =
                                                context.getContentResolver()
                                                        .acquireUnstableContentProviderClient(
                                                                AUTHORITY);
                                        if (client == null) {
                                            Log.i(TAG, "no microG auth-accounts authority — no-op");
                                            return; // no microG here (Quest) — silent no-op
                                        }
                                        Account account;
                                        try {
                                            Bundle result = client.call(METHOD, ACCOUNT_TYPE, null);
                                            Parcelable[] raw =
                                                    result == null
                                                            ? null
                                                            : result.getParcelableArray(
                                                                    EXTRA_ACCOUNTS);
                                            if (raw == null
                                                    || raw.length == 0
                                                    || !(raw[0] instanceof Account)) {
                                                Log.i(TAG, "provider returned no accounts");
                                                return; // no account in microG yet
                                            }
                                            account = (Account) raw[0];
                                        } finally {
                                            client.close();
                                        }
                                        Log.i(TAG, "found " + account + ", requesting token");
                                        seedPrimordialIdentity(context, account);
                                        // Ask for the token the callback way: a
                                        // stored/expired-then-
                                        // refreshed token answers directly (microG records the
                                        // visibility
                                        // grant for the caller when it issues), while the "needs
                                        // consent"
                                        // branch hands back the authenticator's
                                        // AskPermissionActivity —
                                        // for a foreign-signed clone that dialog (Allow ->
                                        // setPermitted
                                        // -> setAccountVisibility(caller, 1)) is the only
                                        // sanctioned
                                        // visibility writer, so launch it for a one-tap grant.
                                        final java.util.concurrent.CountDownLatch latch =
                                                new java.util.concurrent.CountDownLatch(1);
                                        final Bundle[] out = new Bundle[1];
                                        accountManager.getAuthToken(
                                                account,
                                                TOKEN_TYPE,
                                                null,
                                                true,
                                                new AccountManagerCallback<Bundle>() {
                                                    @Override
                                                    public void run(
                                                            android.accounts.AccountManagerFuture<
                                                                            Bundle>
                                                                    future) {
                                                        try {
                                                            out[0] = future.getResult();
                                                        } catch (Throwable t) {
                                                            // AuthenticatorException wraps the
                                                            // failure
                                                            // bundle in getMessage(); nothing to
                                                            // drive here.
                                                            Log.i(TAG, "authenticator error: " + t);
                                                        }
                                                        latch.countDown();
                                                    }
                                                },
                                                null);
                                        latch.await(60, java.util.concurrent.TimeUnit.SECONDS);
                                        Bundle result = out[0];
                                        if (result != null) {
                                            Log.i(
                                                    TAG,
                                                    "getAuthToken bundle keys: " + result.keySet());
                                            if (result.containsKey("authtoken")) {
                                                Log.i(TAG, "token issued directly");
                                            } else {
                                                android.app.PendingIntent pi =
                                                        result.getParcelable("intent");
                                                if (pi != null) {
                                                    try {
                                                        pi.send();
                                                        Log.i(
                                                                TAG,
                                                                "launched consent/permission UI");
                                                    } catch (Throwable t) {
                                                        Log.i(
                                                                TAG,
                                                                "consent UI could not start: " + t);
                                                    }
                                                } else {
                                                    Log.i(TAG, "no token and no resolution intent");
                                                }
                                            }
                                        } else {
                                            Log.i(
                                                    TAG,
                                                    "no token result (authenticator error above)");
                                        }
                                        if (accountManager.getAccountsByType(ACCOUNT_TYPE).length
                                                > 0) {
                                            Log.i(
                                                    TAG,
                                                    "account now visible — logging bootstrap done");
                                            prefs.edit().putBoolean(PREF_DONE, true).apply();
                                        } else {
                                            // Nothing visible through any path (provider empty AND
                                            // the
                                            // generic API empty) — microG has no account, or the
                                            // provider refused; retry next launch. (The historic
                                            // platform-chooser fallback was removed 2026-11-20:
                                            // this
                                            // image ships no account picker at all.)
                                            Log.i(TAG, "no account visible via any path yet");
                                        }
                                    } catch (Throwable t) {
                                        // Any authenticator/network failure just means "try again
                                        // next launch".
                                        Log.i(TAG, "bootstrap failed: " + t);
                                    }
                                }
                            },
                            "ytvr-microg-bootstrap");
            worker.setDaemon(true);
            worker.start();
        } catch (Throwable ignored) {
            // The bootstrap must never break startup.
        }
    }

    // ---- xr.27p identity probes (diagnostic build only; removed for the ship build) -----------

    /**
     * Dumps what the app itself persists about identity, from inside its own process (no root, no
     * run-as needed): every file in shared_prefs/ and no_backup_files/, plus every key of every
     * preference file whose name or key suggests identity. Research brief 2 pins the commit point
     * at `youtube.xml` keys (`user_account` / `user_signed_out` / `datasync_id`); whatever this
     * prints is ground truth for whether the identity commit ever happened.
     */
    public static void logIdentity(Context context) {
        try {
            java.io.File dataDir = new java.io.File(context.getApplicationInfo().dataDir);
            StringBuilder files = new StringBuilder();
            java.io.File[] prefsDir = new java.io.File(dataDir, "shared_prefs").listFiles();
            if (prefsDir != null) {
                for (java.io.File f : prefsDir) {
                    files.append(f.getName()).append('(').append(f.length()).append(") ");
                }
            }
            Log.i(IDENT_TAG, "shared_prefs: " + files);
            java.io.File nb = new java.io.File(dataDir, "no_backup_files");
            java.io.File[] nbFiles = nb.listFiles();
            if (nbFiles != null && nbFiles.length > 0) {
                StringBuilder sb = new StringBuilder();
                for (java.io.File f : nbFiles) {
                    sb.append(f.getName()).append('(').append(f.length()).append(") ");
                }
                Log.i(IDENT_TAG, "no_backup_files: " + sb);
            }
            java.io.File[] all = prefsDir == null ? new java.io.File[0] : prefsDir;
            for (java.io.File f : all) {
                String name = f.getName().replace(".xml", "");
                if (!name.contains("youtube")
                        && !name.contains("account")
                        && !name.contains("identity")) {
                    continue;
                }
                try {
                    SharedPreferences p = context.getSharedPreferences(name, Context.MODE_PRIVATE);
                    StringBuilder dump = new StringBuilder();
                    for (String key : p.getAll().keySet()) {
                        String lower = key.toLowerCase(java.util.Locale.ROOT);
                        if (lower.contains("account")
                                || lower.contains("sign")
                                || lower.contains("user")
                                || lower.contains("gaia")
                                || lower.contains("datasync")
                                || lower.contains("identity")
                                || lower.contains("channel")) {
                            dump.append(key).append('=').append(p.getAll().get(key)).append("; ");
                        }
                    }
                    Log.i(IDENT_TAG, "prefs[" + name + "] identity keys: " + dump);
                } catch (Throwable perFile) {
                    Log.i(IDENT_TAG, "prefs[" + name + "] unreadable: " + perFile);
                }
            }
        } catch (Throwable t) {
            Log.i(IDENT_TAG, "logIdentity failed: " + t);
        }
    }

    /** huu.b entry: dumps identity once, then logs every auth op against its scope. */
    public static void logIdentityOnce() {
        if (identityDumped) {
            return;
        }
        Context app = sApp;
        if (app == null) {
            // The rider sets sApp in Application.onCreate too; if this auth op won the race,
            // stay armed so the next op performs the dump instead of losing it.
            return;
        }
        identityDumped = true;
        logIdentity(app);
    }

    private static volatile boolean identityDumped = false;

    /** huu.b entry: one auth op against a scope string (oauth2:/weblogin:/^^_account_id_^^ …). */
    public static void logAuthScope(String op, String scope) {
        try {
            Log.i(IDENT_TAG, "auth op " + op + " scope=" + scope);
        } catch (Throwable ignored) {
            // probe must never break the caller
        }
    }

    /** huu.b entry (27p2 form): one auth op against its scope string. */
    public static void logAuthScopeB(String scope) {
        try {
            Log.i(IDENT_TAG, "huu.b auth op scope=" + scope);
        } catch (Throwable ignored) {
            // probe must never break the caller
        }
    }

    /** huu.c entry: token op for an account with a scope. */
    public static void logAuthAccount(Object account, String scope) {
        try {
            Log.i(IDENT_TAG, "auth token op account=" + account + " scope=" + scope);
        } catch (Throwable ignored) {
            // probe must never break the caller
        }
    }

    /** Lokm; construction (accounts_list RPC descriptor): did the client build the RPC at all? */
    public static void logRpcBuild() {
        try {
            int n = RPC_BUILDS.incrementAndGet();
            if (n <= 3 || n % 10 == 0) {
                Log.i(IDENT_TAG, "accounts_list RPC descriptor built (#" + n + ")");
            }
        } catch (Throwable ignored) {
            // probe must never break the caller
        }
    }

    /**
     * lsq.b entry — the ONLY caller of the accounts_list builder. Static read of its gate (XR dex
     * smali_classes3/lsq.smali): builds the RPC only when field {@code c} (map of local accounts,
     * Lltl;) has an entry whose Lqhn-session has a non-null {@code b()} (Lqhm; = the RPC's account
     * id). Null session with the panel spinning = chicken-and-egg: no accounts_list without a
     * committed identity, no identity without accounts_list.
     */
    public static void logLsqB(Object lsq) {
        try {
            java.lang.reflect.Field c = lsq.getClass().getDeclaredField("c");
            c.setAccessible(true);
            Object map = c.get(lsq);
            java.lang.reflect.Field e = lsq.getClass().getDeclaredField("e");
            e.setAccessible(true);
            Object session = e.get(lsq);
            String sessionB = "no-session";
            if (session != null) {
                try {
                    sessionB = String.valueOf(session.getClass().getMethod("b").invoke(session));
                } catch (Throwable t) {
                    sessionB = "b() threw " + t;
                }
            }
            String keys = "-";
            String size = String.valueOf(map);
            if (map instanceof java.util.Map) {
                java.util.Map<?, ?> m = (java.util.Map<?, ?>) map;
                size = String.valueOf(m.size());
                keys = String.valueOf(m.keySet());
                if (keys.length() > 300) {
                    keys = keys.substring(0, 300) + "...";
                }
            }
            Log.i(
                    IDENT_TAG,
                    "lsq.b entry: localAccounts="
                            + size
                            + " keys="
                            + keys
                            + " session="
                            + (session == null ? "null" : session.getClass().getName())
                            + " session.b()="
                            + sessionB);
        } catch (Throwable t) {
            Log.i(IDENT_TAG, "lsq.b entry (reflection failed, call still proof): " + t);
        }
    }

    /** lvg.b(Lqhm;) — DefaultSignInController sign-in flow start. */
    public static void logSigninB(Object qhm) {
        try {
            Log.i(IDENT_TAG, "lvg.b SIGN-IN FLOW START arg=" + trim(qhm));
        } catch (Throwable ignored) {
            // probe must never break the caller
        }
    }

    /** Degraded site (register past the assembler's v15 ceiling): call-trace only. */
    public static void logSigninBBare() {
        try {
            Log.i(IDENT_TAG, "lvg.b SIGN-IN FLOW START (arg unavailable)");
        } catch (Throwable ignored) {
            // probe must never break the caller
        }
    }

    /** lvg.f(Llvj;Lxni;) — sign-in UI invocation. */
    public static void logSigninF(Object lvj) {
        try {
            Log.i(IDENT_TAG, "lvg.f sign-in ui arg=" + trim(lvj));
        } catch (Throwable ignored) {
            // probe must never break the caller
        }
    }

    /** Degraded site (register past the assembler's v15 ceiling): call-trace only. */
    public static void logSigninFBare() {
        try {
            Log.i(IDENT_TAG, "lvg.f sign-in ui (arg unavailable)");
        } catch (Throwable ignored) {
            // probe must never break the caller
        }
    }

    /** lvg.g(Loki;Lqhz;) — the accounts_list RESPONSE handler (RCA's Llvg.g commit path). */
    public static void logSigninG(Object oki) {
        try {
            Log.i(IDENT_TAG, "lvg.g ACCOUNTS_LIST RESPONSE: " + trim(oki));
        } catch (Throwable ignored) {
            // probe must never break the caller
        }
    }

    /** Degraded site (register past the assembler's v15 ceiling): call-trace only. */
    public static void logSigninGBare() {
        try {
            Log.i(IDENT_TAG, "lvg.g ACCOUNTS_LIST RESPONSE (arg unavailable)");
        } catch (Throwable ignored) {
            // probe must never break the caller
        }
    }

    /** lvg.d(Lltl;Llul;Lxni;) — channel commit (the 1-tap row tap on phones). */
    public static void logSigninD(Object ltl) {
        try {
            Log.i(IDENT_TAG, "lvg.d CHANNEL COMMIT item=" + trim(ltl));
        } catch (Throwable ignored) {
            // probe must never break the caller
        }
    }

    /** Degraded site (register past the assembler's v15 ceiling): call-trace only. */
    public static void logSigninDBare() {
        try {
            Log.i(IDENT_TAG, "lvg.d CHANNEL COMMIT (arg unavailable)");
        } catch (Throwable ignored) {
            // probe must never break the caller
        }
    }

    /** lvg.h(ZZ) — sign-in controller state poke. */
    public static void logSigninH(int z1, int z2) {
        try {
            Log.i(IDENT_TAG, "lvg.h(" + z1 + "," + z2 + ")");
        } catch (Throwable ignored) {
            // probe must never break the caller
        }
    }

    /** Degraded site (register past the assembler's v15 ceiling): call-trace only. */
    public static void logSigninHBare() {
        try {
            Log.i(IDENT_TAG, "lvg.h sign-in controller state (args unavailable)");
        } catch (Throwable ignored) {
            // probe must never break the caller
        }
    }

    /** huu.b entry degraded (scope arg unreachable): still proof the auth op ran. */
    public static void logAuthScopeBBare() {
        try {
            Log.i(IDENT_TAG, "huu.b auth op (scope unavailable)");
        } catch (Throwable ignored) {
            // probe must never break the caller
        }
    }

    /** huu.c entry degraded: still proof the token op ran. */
    public static void logAuthAccountBare() {
        try {
            Log.i(IDENT_TAG, "huu.c token op (account/scope unavailable)");
        } catch (Throwable ignored) {
            // probe must never break the caller
        }
    }

    /** lsq.b entry degraded (this-ref unreachable): still proof the fetcher ran. */
    public static void logLsqBBare() {
        try {
            Log.i(IDENT_TAG, "lsq.b accounts_list fetcher invoked (gate unreadable)");
        } catch (Throwable ignored) {
            // probe must never break the caller
        }
    }

    /** lty.h entry degraded: still proof the identity store was written. */
    public static void logIdentityWriteBare() {
        try {
            Log.i(IDENT_TAG, "lty.h IDENTITY-STORE WRITE (item unavailable)");
        } catch (Throwable ignored) {
            // probe must never break the caller
        }
    }

    /** lty.h(Lltl;) — the identity SQL store's account-row WRITE. */
    public static void logIdentityWrite(Object ltl) {
        try {
            Log.i(IDENT_TAG, "lty.h IDENTITY-STORE WRITE item=" + trim(ltl));
        } catch (Throwable ignored) {
            // probe must never break the caller
        }
    }

    /** lty.a() — identity store read (future). */
    public static void logIdentityReadA() {
        try {
            Log.i(IDENT_TAG, "lty.a identity-store read");
        } catch (Throwable ignored) {
            // probe must never break the caller
        }
    }

    /** lty.b() — identity store read (future). */
    public static void logIdentityReadB() {
        try {
            Log.i(IDENT_TAG, "lty.b identity-store read");
        } catch (Throwable ignored) {
            // probe must never break the caller
        }
    }

    private static String trim(Object o) {
        String s = String.valueOf(o);
        return s.length() > 600 ? s.substring(0, 600) + "...(" + s.length() + ")" : s;
    }

    /**
     * Lists databases/ and, read-only, every table of every DB; any table carrying a {@code
     * datasync_id} column (the identity store lty's schema, smali_classes3/lty.smali:
     * is_persona/page_id/delegation_type/datasync_id) is counted and sampled. Answers hypothesis
     * A's real question on XR: brief-2's "commit to youtube.xml" is actually a SQL row here.
     */
    public static void dumpAccountsDb(Context context) {
        try {
            java.io.File dbDir =
                    new java.io.File(context.getApplicationInfo().dataDir, "databases");
            java.io.File[] dbs = dbDir.listFiles();
            if (dbs == null || dbs.length == 0) {
                Log.i(IDENT_TAG, "databases: (none)");
                return;
            }
            StringBuilder names = new StringBuilder();
            for (java.io.File f : dbs) {
                names.append(f.getName()).append('(').append(f.length()).append(") ");
            }
            Log.i(IDENT_TAG, "databases: " + names);
            for (java.io.File f : dbs) {
                String n = f.getName();
                if (n.endsWith("-wal") || n.endsWith("-shm") || n.endsWith(".journal")) {
                    continue;
                }
                try {
                    android.database.sqlite.SQLiteDatabase db =
                            android.database.sqlite.SQLiteDatabase.openDatabase(
                                    f.getAbsolutePath(),
                                    null,
                                    android.database.sqlite.SQLiteDatabase.OPEN_READONLY);
                    try {
                        java.util.List<String> tables = new java.util.ArrayList<>();
                        android.database.Cursor tc =
                                db.rawQuery(
                                        "SELECT name FROM sqlite_master WHERE type='table'", null);
                        try {
                            while (tc.moveToNext()) {
                                tables.add(tc.getString(0));
                            }
                        } finally {
                            tc.close();
                        }
                        Log.i(IDENT_TAG, "db[" + n + "] tables: " + tables);
                        for (String t : tables) {
                            probeIdentityTable(db, n, t);
                        }
                    } finally {
                        db.close();
                    }
                } catch (Throwable perDb) {
                    Log.i(IDENT_TAG, "db[" + n + "] unreadable: " + perDb);
                }
            }
        } catch (Throwable t) {
            Log.i(IDENT_TAG, "dumpAccountsDb failed: " + t);
        }
    }

    private static void probeIdentityTable(
            android.database.sqlite.SQLiteDatabase db, String dbFile, String table) {
        try {
            StringBuilder cols = new StringBuilder();
            boolean hasDatasync = false;
            android.database.Cursor c = db.rawQuery("PRAGMA table_info(" + table + ")", null);
            try {
                while (c.moveToNext()) {
                    String col = c.getString(1);
                    cols.append(col).append(',');
                    if ("datasync_id".equals(col)) {
                        hasDatasync = true;
                    }
                }
            } finally {
                c.close();
            }
            if (!hasDatasync) {
                return;
            }
            android.database.Cursor cnt = db.rawQuery("SELECT COUNT(*) FROM " + table, null);
            int rows = -1;
            try {
                if (cnt.moveToFirst()) {
                    rows = cnt.getInt(0);
                }
            } finally {
                cnt.close();
            }
            Log.i(
                    IDENT_TAG,
                    "db["
                            + dbFile
                            + "."
                            + table
                            + "] IDENTITY TABLE rows="
                            + rows
                            + " cols="
                            + cols);
            android.database.Cursor sampled =
                    db.rawQuery("SELECT * FROM " + table + " LIMIT 4", null);
            try {
                while (sampled.moveToNext()) {
                    StringBuilder r = new StringBuilder();
                    for (int i = 0; i < sampled.getColumnCount(); i++) {
                        r.append(sampled.getColumnName(i))
                                .append('=')
                                .append(sampled.isNull(i) ? "<null>" : sampled.getString(i))
                                .append(' ');
                    }
                    Log.i(IDENT_TAG, "db[" + dbFile + "." + table + "] row: " + trim(r.toString()));
                }
            } finally {
                sampled.close();
            }
        } catch (Throwable perTable) {
            Log.i(IDENT_TAG, "db[" + dbFile + "." + table + "] probe failed: " + perTable);
        }
    }

    /**
     * Seeds primordial AccountIdentity into youtube.xml if missing or signed out. YouTube XR's
     * AccountIdentityManager (Llug;) reads youtube.xml on startup to build the active session
     * identity (Lltl;). On XR the phone-side post-auth commit route (lvg.g) is unreachable, so
     * identity must be seeded directly when a microG account is available.
     */
    public static void seedPrimordialIdentity(Context context, Account account) {
        seedPrimordialIdentity(context, account, null);
    }

    public static void seedPrimordialIdentity(
            Context context, Account account, Account[] curAccounts) {
        if (context == null || account == null || account.name == null) {
            return;
        }
        try {
            SharedPreferences prefs = context.getSharedPreferences("youtube", Context.MODE_PRIVATE);
            String currentAccount = prefs.getString("user_account", null);
            String currentIdentity = prefs.getString("user_identity_id", null);
            String currentDatasyncId = prefs.getString("datasync_id", null);
            boolean signedOut = prefs.getBoolean("user_signed_out", false);
            boolean isFirstBootstrap = !prefs.getBoolean(PREF_DONE, false);

            if (currentDatasyncId != null && currentDatasyncId.startsWith("PRIMORDIAL-")) {
                Log.i(TAG, "Sanitizing poisoned datasync_id in youtube.xml");
                prefs.edit().putString("datasync_id", "").commit();
            }

            boolean currentStillInMicroG = false;
            if (currentAccount != null) {
                if (curAccounts != null && curAccounts.length > 0) {
                    for (Account a : curAccounts) {
                        if (a != null && currentAccount.equals(a.name)) {
                            currentStillInMicroG = true;
                            break;
                        }
                    }
                } else {
                    currentStillInMicroG = currentAccount.equals(account.name);
                }
            }

            // If the user already has a valid active account that still exists in microG,
            // never clobber it on next launch, and respect explicit sign-out after initial
            // bootstrap.
            if (currentAccount != null
                    && currentIdentity != null
                    && currentStillInMicroG
                    && (!signedOut || !isFirstBootstrap)) {
                Log.i(
                        TAG,
                        "youtube.xml already has valid identity for "
                                + currentAccount
                                + ", keeping active account");
                return;
            }

            String name = account.name;
            String primordialId = "PRIMORDIAL-" + name;
            Log.i(TAG, "Seeding primordial identity for " + name + " into youtube.xml");
            prefs.edit()
                    .putString("user_account", name)
                    .putString("user_identity_id", primordialId)
                    .putString("user_identity", "")
                    .putString("datasync_id", "")
                    .putBoolean("user_signed_out", false)
                    .putInt("identity_version", 2)
                    .putInt("delegation_type", 0)
                    .putBoolean("persona_account", false)
                    .putBoolean("IS_INCOGNITO_SESSION_IDENTITY", false)
                    .putBoolean("IS_UNICORN_CHILD_ACCOUNT", false)
                    .putBoolean("HAS_GRIFFIN_POLICY", false)
                    .putBoolean("IS_CHILD_ACCOUNT_OVER_13", false)
                    .commit();
            Log.i(TAG, "Successfully seeded primordial identity: user_account=" + name);
        } catch (Throwable t) {
            Log.e(TAG, "seedPrimordialIdentity failed: " + t, t);
        }
    }

    /**
     * Populates the in-memory account map passed to Llsq; (the accounts_list fetcher) via Lgpn;->f.
     * On XR, lvs creates an empty HashMap, which causes lsq.b to see localAccounts=0 and skip the
     * fetch, resulting in an infinite spinner in the Accounts and settings panel.
     */
    @SuppressWarnings("unchecked")
    public static void populateAccountMapIfEmpty(Object mapObj) {
        if (!(mapObj instanceof java.util.Map)) {
            return;
        }
        java.util.Map map = (java.util.Map) mapObj;
        if (!map.isEmpty()) {
            return;
        }
        Context context = sApp;
        if (context == null) {
            return;
        }
        try {
            AccountManager am = AccountManager.get(context);
            Account[] accts = accounts(am, ACCOUNT_TYPE);
            if (accts.length == 0) {
                return;
            }
            Class<?> ltlClass = Class.forName("ltl");
            java.lang.reflect.Method aMethod = ltlClass.getMethod("a", String.class);
            for (Account acct : accts) {
                if (acct == null || acct.name == null) {
                    continue;
                }
                String name = acct.name;
                String key = "PRIMORDIAL-" + name;
                Object primordialLtl = aMethod.invoke(null, name);
                map.put(key, primordialLtl);
                Log.i(
                        IDENT_TAG,
                        "populateAccountMapIfEmpty: populated map with key="
                                + key
                                + " ltl="
                                + primordialLtl);
            }
        } catch (Throwable t) {
            Log.i(IDENT_TAG, "populateAccountMapIfEmpty failed: " + t);
        }
    }

    /** Logs accounts_list RPC error from Lqkn;->a(Lnko;)V. */
    public static void logQknError(Object obj) {
        try {
            Log.e(IDENT_TAG, "qkn.a accounts_list RPC error: " + obj);
            if (obj instanceof Throwable) {
                Throwable t = (Throwable) obj;
                Log.e(IDENT_TAG, "qkn.a exception detail: " + t.getMessage(), t);
                try {
                    java.lang.reflect.Field bField = obj.getClass().getField("b");
                    Object njw = bField.get(obj);
                    if (njw != null) {
                        Log.e(IDENT_TAG, "qkn.a network response (njw): " + njw);
                    }
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
    }

    /** Logs accounts_list RPC success from Lqkn;->b(Ljava/lang/Object;)V. */
    public static void logQknSuccess(Object obj) {
        try {
            Log.i(
                    IDENT_TAG,
                    "qkn.b accounts_list RPC success: "
                            + (obj == null ? "null" : obj.getClass().getName() + " -> " + obj));
        } catch (Throwable ignored) {
        }
    }
}
