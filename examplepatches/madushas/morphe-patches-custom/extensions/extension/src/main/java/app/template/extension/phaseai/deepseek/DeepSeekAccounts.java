package app.template.extension.phaseai.deepseek;

import android.content.Context;

import app.template.extension.phaseai.PhaseAiDiagnostics;
import app.template.extension.phaseai.PhaseAiRuntime;
import app.template.extension.phaseai.PhaseAiSettings;
import app.template.extension.phaseai.accounts.AccountSession;
import app.template.extension.phaseai.accounts.AccountStore;
import app.template.extension.phaseai.accounts.AccountSwitcher;
import app.template.extension.phaseai.accounts.KeystoreSessionCipher;
import app.template.extension.phaseai.accounts.PendingStore;

import java.io.File;

/** DeepSeek multi-account wiring: encrypted snapshots of {@code key_user_info}. */
public final class DeepSeekAccounts {
    public static final String NAMESPACE = "deepseek";
    private static final String STORE_ROOT = "phase_ai_accounts";

    private DeepSeekAccounts() {}

    public static AccountSwitcher switcher(Context context) {
        Context app = context.getApplicationContext();
        if (app == null) app = context;
        File directory = new File(new File(app.getNoBackupFilesDir(), STORE_ROOT), NAMESPACE);
        return new AccountSwitcher(
                DeepSeekAccountHost.create(app),
                new AccountStore(directory, new KeystoreSessionCipher(NAMESPACE)),
                new PendingStore(directory));
    }

    static boolean active() {
        try {
            return DeepSeekSettingsStatus.accountSwitcher()
                    && PhaseAiSettings.effectiveBoolean(PhaseAiSettings.ACCOUNT_SWITCHING, true);
        } catch (Throwable failure) {
            return false;
        }
    }

    /** Called after DeepSeek initializes its default MMKV store, before it reads the session. */
    public static void onAppStart(Context context) {
        if (!active()) {
            PhaseAiDiagnostics.suppressed(PhaseAiDiagnostics.Counter.ACCOUNTS);
            return;
        }
        try {
            PhaseAiDiagnostics.invoked(PhaseAiDiagnostics.Counter.ACCOUNTS);
            switcher(context).onAppStart();
        } catch (Throwable failure) {
            PhaseAiDiagnostics.error(PhaseAiDiagnostics.Counter.ACCOUNTS);
        }
    }

    /** Called after DeepSeek writes {@code key_user_info}, including fresh logins and token refreshes. */
    public static void onSessionSaved(String session) {
        if (!active()) {
            PhaseAiDiagnostics.suppressed(PhaseAiDiagnostics.Counter.ACCOUNTS);
            return;
        }
        try {
            AccountSession account = DeepSeekAccountHost.parseSession(session);
            if (account == null) return;
            Context context = PhaseAiRuntime.applicationContext();
            if (context == null) return;
            PhaseAiDiagnostics.invoked(PhaseAiDiagnostics.Counter.ACCOUNTS);
            switcher(context).capture(account);
        } catch (Throwable failure) {
            PhaseAiDiagnostics.error(PhaseAiDiagnostics.Counter.ACCOUNTS);
        }
    }
}
