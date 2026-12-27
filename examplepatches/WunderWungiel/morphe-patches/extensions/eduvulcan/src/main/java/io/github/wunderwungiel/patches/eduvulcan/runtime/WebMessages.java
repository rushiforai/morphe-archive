package io.github.wunderwungiel.patches.eduvulcan.runtime;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.os.Bundle;
import android.os.FileObserver;
import android.os.Handler;
import android.os.Looper;
import android.webkit.WebSettings;
import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import org.chromium.net.CronetEngine;

/** Entry points called from the patched app. All state is shared by every engine of the process. */
public final class WebMessages {
    private static final String MANAGE = "webmsg_login";
    private static final long TIMEOUT_MS = 20000;
    private static WebMessages instance;

    private final Context context;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final ScheduledExecutorService worker = Executors.newSingleThreadScheduledExecutor(task -> {
        Thread thread = new Thread(task, "eduvulcan-web-messages");
        thread.setDaemon(true);
        return thread;
    });
    private final Set<String> asked = Collections.synchronizedSet(new HashSet<>());
    private final MessagesClient client;
    /** Observers stop when they are collected. */
    private final FileObserver observer;
    private ScheduledFuture<?> check;
    private volatile WeakReference<Activity> visible = new WeakReference<>(null);

    private WebMessages(Context context) {
        this.context = context;
        SharedPreferences journal = context.getSharedPreferences("eduvulcan_send_receipts", Context.MODE_PRIVATE);
        client = new MessagesClient(new Host(), new SendReconciliation(new SendReconciliation.Store() {
            @Override public String load(String key) { return journal.getString(key, null); }
            @Override public void save(String key, String value) {
                if (!journal.edit().putString(key, value).commit()) throw new IllegalStateException("Send receipt not saved");
            }
            @Override public void remove(String key) {
                if (!journal.edit().remove(key).commit()) throw new IllegalStateException("Send receipt not removed");
            }
        }, System::currentTimeMillis));
        observer = AppAccounts.watch(context, this::accountsChanged);
        accountsChanged();
        ((Application) context).registerActivityLifecycleCallbacks(new Screens());
        worker.execute(this::addShortcut);
    }

    /** Called from CronetEngine.Builder.build, also in background engines, which never start an Activity. */
    public static CronetEngine wrap(CronetEngine original) {
        try {
            return new MessagesEngine(original, get().client::handle, TIMEOUT_MS);
        } catch (Exception ex) {
            ErrorLog.log("Cannot answer Messages requests", ex);
            return original;
        }
    }

    /** Called from MainActivity.onFlutterUiDisplayed. */
    public static void start(Activity activity) {
        try {
            get().shown(activity);
        } catch (Exception ex) {
            ErrorLog.log("Cannot use the activity", ex);
        }
    }

    private static synchronized WebMessages get() {
        if (instance == null) {
            try {
                instance = new WebMessages((Context) Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null));
            } catch (ReflectiveOperationException ex) {
                throw new IllegalStateException(ex);
            }
        }
        return instance;
    }

    /** Logout and account removal must delete the saved login at once, not at the next use. */
    private synchronized void accountsChanged() {
        if (check != null) check.cancel(false);
        check = worker.schedule(() -> {
            try {
                accounts();
            } catch (Exception ex) {
                // The database was busy. The next change or request checks again.
                ErrorLog.log("Cannot check the accounts", ex);
            }
        }, 300, TimeUnit.MILLISECONDS);
    }

    private AppAccounts accounts() throws Exception {
        AppAccounts accounts = AppAccounts.read(context);
        client.retain(accounts.mailboxes);
        CredentialStore.retain(context, accounts.ids);
        return accounts;
    }

    private void shown(Activity activity) {
        visible = new WeakReference<>(activity);
        Intent intent = activity.getIntent();
        if (intent == null || !intent.getBooleanExtra(MANAGE, false)) return;
        intent.removeExtra(MANAGE);
        String account = AppAccounts.selected(context);
        if (!account.isEmpty()) LoginDialog.manage(activity, account, () -> client.forget(account));
    }

    /** Asks once per process for the account on screen. After a refusal only the launcher shortcut asks again. */
    private void offerLogin(String account) {
        Activity requestingActivity = visible.get();
        if (requestingActivity == null) return;
        main.post(() -> {
            Activity activity = visible.get();
            if (activity != requestingActivity || activity.isFinishing() || !account.equals(AppAccounts.selected(context)) ||
                CredentialStore.declined(context, account) || !asked.add(account)) return;
            LoginDialog.manage(activity, account, () -> {
                client.forget(account);
                // A login that turns out to be wrong may be corrected right away.
                asked.remove(account);
            });
        });
    }

    /** The visible control that shows, replaces or deletes the saved login. */
    private void addShortcut() {
        try {
            Intent intent = new Intent(Intent.ACTION_MAIN).setClassName(context, "pl.edu.vulcan.MainActivity").putExtra(MANAGE, true)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            ShortcutInfo shortcut = new ShortcutInfo.Builder(context, MANAGE)
                .setShortLabel("Logowanie Wiadomości").setIntent(intent).build();
            context.getSystemService(ShortcutManager.class).addDynamicShortcuts(Collections.singletonList(shortcut));
        } catch (RuntimeException ex) {
            // The dialog remains reachable when an account needs the saved login.
            ErrorLog.log("Cannot add the login shortcut", ex);
        }
    }

    private final class Host implements MessagesClient.Host {
        @Override public List<MailboxBinding> accounts() throws Exception {
            return WebMessages.this.accounts().mailboxes;
        }

        @Override public WebSession open(MailboxBinding binding) throws Exception {
            String agent = WebSettings.getDefaultUserAgent(context);
            return new WebSession(new PortalSite(binding.tenant), binding.box, new HttpTransport(), new SavedLogin(binding.account),
                CookieJar.parse(CredentialStore.cookies(context, binding.account)), agent + " MobileAgent/1.0.0", Thread::sleep);
        }

        @Override public Map<String, FolderSync.Stored> stored(MailboxBinding binding) {
            try {
                return AppMessages.read(context, binding.box);
            } catch (RuntimeException ex) {
                // Without this knowledge every message is fetched again, which is slower but still correct.
                ErrorLog.log("Cannot read the stored messages", ex);
                return Collections.emptyMap();
            }
        }

        @Override public void loginNeeded(String account) {
            offerLogin(account);
        }
    }

    private final class SavedLogin implements WebSession.Login {
        private final String account;

        SavedLogin(String account) {
            this.account = account;
        }

        @Override public String[] load() throws Exception { return CredentialStore.load(context, account); }
        @Override public void beforeAttempt() throws Exception { CredentialStore.beforeAttempt(context, account); }
        @Override public void saveCookies(String json) throws Exception { CredentialStore.saveCookies(context, account, json); }

        @Override public void afterAttempt(PortalLogin.Outcome outcome) throws Exception {
            CredentialStore.afterAttempt(context, account, outcome);
        }
    }

    private final class Screens implements Application.ActivityLifecycleCallbacks {
        @Override public void onActivityResumed(Activity activity) {
            if (activity.getClass().getName().equals("pl.edu.vulcan.MainActivity")) visible = new WeakReference<>(activity);
        }
        @Override public void onActivityPaused(Activity activity) {
            if (visible.get() == activity) visible = new WeakReference<>(null);
        }
        @Override public void onActivityCreated(Activity activity, Bundle state) { }
        @Override public void onActivityStarted(Activity activity) { }
        @Override public void onActivityStopped(Activity activity) { }
        @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) { }
        @Override public void onActivityDestroyed(Activity activity) {
            if (visible.get() == activity) visible = new WeakReference<>(null);
        }
    }
}
