package app.template.extension.phaseai.pixelstudio;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.os.Parcelable;
import android.util.Log;

import app.template.extension.extension.GmsCoreSupportPatch;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Entry points Pixel Studio's patches call. */
public final class PixelStudioHooks {
    private static final String TAG = "MorphePixelStudio";
    static final String ACCOUNT_PROVIDER_METHOD = "get_accounts";
    static final String ACCOUNT_PROVIDER_ACCOUNTS_KEY = "accounts";
    /** Rewritten to the active GMS vendor group by the GmsCore support patch. */
    static final String DEFAULT_ACCOUNT_TYPE = "com.google";

    private PixelStudioHooks() {}

    /** Test seam for the provider-first account lookup. */
    interface AccountQuery<A> {
        List<A> fromMicrogProvider(String accountType);
        List<A> fromAccountManager(String accountType);
    }

    /**
     * MicroG's account provider grants the calling app visibility before returning accounts.
     * Android's AccountManager alone can return an empty list to a re-signed app on Android 16
     * even though MicroG holds the signed-in account, so query the provider first and only
     * fall back to AccountManager when the provider is absent or empty.
     */
    static <A> List<A> resolveAccounts(AccountQuery<A> query, String accountType) {
        List<A> fromProvider = null;
        try {
            fromProvider = query.fromMicrogProvider(accountType);
        } catch (Throwable ignored) {
            // No MicroG provider (stock GMS or an unsupported fork): use AccountManager.
        }
        if (fromProvider != null && !fromProvider.isEmpty()) return fromProvider;
        try {
            List<A> fromManager = query.fromAccountManager(accountType);
            return fromManager == null ? Collections.emptyList() : fromManager;
        } catch (Throwable failure) {
            return fromProvider == null ? Collections.emptyList() : fromProvider;
        }
    }

    static String normalizeAccountType(String requested) {
        return requested == null || requested.isEmpty() ? DEFAULT_ACCOUNT_TYPE : requested;
    }

    static String accountProviderAuthority() {
        return GmsCoreSupportPatch.getGmsCorePackageName() + ".auth.accounts";
    }

    /** Entry point for Pixel Studio's patched application: publishes the long-press shortcut. */
    public static void publishLauncherShortcut(Context context) {
        app.template.extension.phaseai.PhaseAiSettingsEntry.publishLauncherShortcut(
                context, PixelStudioSettingsActivity.class);
    }

    /**
     * Replaces the bundled GMS GoogleAuth (AANG) account-list request with the accounts
     * returned by MicroG's account provider (with AccountManager as fallback). The app's
     * OneGoogle/TikTok account layer uses this to map an account id to an obfuscated Gaia
     * account object; MicroG does not implement the AANG service, so the stock client would
     * fail with API_DISABLED and show the generic account error screen.
     */
    public static Object googleAuthAccounts(Object client, Object request) {
        try {
            Context context = contextFromGoogleApiClient(client);
            String accountType = normalizeAccountType(stringField(request, "a", DEFAULT_ACCOUNT_TYPE));
            List<Account> raw = resolveAccounts(new AccountQuery<Account>() {
                @Override public List<Account> fromMicrogProvider(String type) {
                    return queryMicrogAccounts(context, type);
                }

                @Override public List<Account> fromAccountManager(String type) {
                    Account[] accounts = AccountManager.get(context).getAccountsByType(type);
                    if (accounts == null) return Collections.emptyList();
                    List<Account> list = new ArrayList<>();
                    Collections.addAll(list, accounts);
                    return list;
                }
            }, accountType);
            Log.i(TAG, "GoogleAuth accounts type=" + accountType + " count=" + raw.size());
            Class<?> accountClass = Class.forName("jxu");
            Constructor<?> accountConstructor = accountClass.getConstructor(
                    String.class, String.class, String.class);
            List<Object> accounts = new ArrayList<>();
            for (Account account : raw) {
                if (account == null || account.name == null) continue;
                String type = account.type == null ? accountType : account.type;
                // jxu.a obfuscated gaia id, jxu.b account type, jxu.c account name.
                accounts.add(accountConstructor.newInstance(account.name, type, account.name));
            }
            Class<?> responseClass = Class.forName("jxp");
            Object response = responseClass.getConstructor(List.class, List.class)
                    .newInstance(accounts, Collections.emptyList());
            return completedGoogleAuthTask(response);
        } catch (Throwable failure) {
            Log.w(TAG, "GoogleAuth account response failed; returning empty list", failure);
            try {
                Class<?> responseClass = Class.forName("jxp");
                return completedGoogleAuthTask(responseClass.getConstructor(List.class, List.class)
                        .newInstance(Collections.emptyList(), Collections.emptyList()));
            } catch (Throwable ignored) {
                throw new IllegalStateException("Unable to build GoogleAuth accounts response", failure);
            }
        }
    }

    private static List<Account> queryMicrogAccounts(Context context, String accountType) {
        try {
            Bundle result = context.getContentResolver().call(
                    Uri.parse("content://" + accountProviderAuthority()),
                    ACCOUNT_PROVIDER_METHOD,
                    accountType,
                    null);
            if (result == null) return Collections.emptyList();
            Parcelable[] parcelables = result.getParcelableArray(ACCOUNT_PROVIDER_ACCOUNTS_KEY);
            if (parcelables == null) return Collections.emptyList();
            List<Account> accounts = new ArrayList<>();
            for (Parcelable parcelable : parcelables) {
                if (parcelable instanceof Account) accounts.add((Account) parcelable);
            }
            return accounts;
        } catch (Throwable failure) {
            Log.d(TAG, "MicroG account provider unavailable; using AccountManager", failure);
            return Collections.emptyList();
        }
    }

    /**
     * Replaces the bundled GMS GoogleAuth capability check. MicroG has no AANG capability
     * backend; report the requested account capability enabled (1), which is the app's
     * opt-in value for its adult/age-qualified account gate, instead of failing with
     * API_DISABLED (or reporting the account ineligible and showing the 18+ requirement).
     */
    public static Object googleAuthCapabilities(Object client, Object request) {
        return completedGoogleAuthTask(Integer.valueOf(1));
    }

    /**
     * Replaces the bundled GMS GoogleAuth account-restriction query. Reports the account as
     * neither restricted nor hidden so OneGoogle's account menu does not show its fetch-failed
     * dialog when the AANG backend is absent.
     */
    public static Object googleAuthAccountRestriction(Object client, Object request) {
        try {
            Class<?> stateClass = Class.forName("jxk");
            Object state = stateClass.getConstructor(boolean.class, boolean.class)
                    .newInstance(false, false);
            Class<?> resultClass = Class.forName("jxi");
            Object result = resultClass.getConstructor(stateClass, Class.forName("jxj"))
                    .newInstance(state, null);
            return completedGoogleAuthTask(result);
        } catch (Throwable failure) {
            throw new IllegalStateException("Unable to build GoogleAuth restriction response", failure);
        }
    }

    private static Object completedGoogleAuthTask(Object result) {
        try {
            Class<?> sourceClass = Class.forName("kti");
            Object source = sourceClass.getDeclaredConstructor().newInstance();
            sourceClass.getMethod("o", Object.class).invoke(source, result);
            return source;
        } catch (Throwable failure) {
            throw new IllegalStateException("Unable to build completed GoogleAuth task", failure);
        }
    }

    private static Context contextFromGoogleApiClient(Object client) throws Exception {
        Class<?> type = client.getClass();
        while (type != null) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) continue;
                if (Context.class.isAssignableFrom(field.getType())) {
                    field.setAccessible(true);
                    Object value = field.get(client);
                    if (value instanceof Context) return (Context) value;
                }
            }
            type = type.getSuperclass();
        }
        throw new IllegalStateException("GoogleAuth client has no Context field");
    }

    private static String stringField(Object target, String name, String fallback) {
        if (target == null) return fallback;
        try {
            Field field = target.getClass().getDeclaredField(name);
            field.setAccessible(true);
            Object value = field.get(target);
            return value instanceof String ? (String) value : fallback;
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    /** Runtime telemetry gate: true skips the Clearcut upload, returning a completed future. */
    public static boolean telemetryDisabled() {
        try {
            return PixelStudioSettingsStatus.telemetry()
                    && app.template.extension.phaseai.PhaseAiSettings.effectiveBoolean(
                            app.template.extension.phaseai.PhaseAiSettings.TELEMETRY, true);
        } catch (Throwable failure) {
            return false; // fail open: run Pixel Studio's original upload path
        }
    }
}
