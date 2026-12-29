package app.template.extension.phaseai.accounts;

import app.template.extension.phaseai.PhaseAiDiagnostics;

import java.util.ArrayList;
import java.util.List;

/**
 * Shared saved-session flow: snapshot the live sign-in, stage a pending add/switch,
 * apply that pending action before the host reads its session on the next start, and
 * follow new host logins back into the encrypted store.
 */
public final class AccountSwitcher {
    private static final String ADD_COMMAND = "ADD";
    private static final String SWITCH_PREFIX = "SWITCH:";

    private final AccountHost host;
    private final AccountStore store;
    private final PendingStore pending;

    public AccountSwitcher(AccountHost host, AccountStore store, PendingStore pending) {
        if (host == null || store == null || pending == null) {
            throw new IllegalArgumentException("Missing account switcher dependency");
        }
        this.host = host;
        this.store = store;
        this.pending = pending;
    }

    public AccountSession current() {
        try {
            return host.readCurrent();
        } catch (Throwable failure) {
            PhaseAiDiagnostics.error(PhaseAiDiagnostics.Counter.ACCOUNTS);
            return null;
        }
    }

    public List<AccountStore.StoredEntry> saved() {
        List<AccountStore.StoredEntry> stored = store.list();
        List<AccountStore.StoredEntry> entries = new ArrayList<>(stored.size());
        for (AccountStore.StoredEntry entry : stored) {
            String label = entry.label();
            try {
                String refreshed = host.refreshLabel(entry.id(), label);
                if (refreshed != null && !refreshed.isEmpty()) {
                    label = AccountSession.cleanLabel(refreshed);
                }
            } catch (Throwable ignored) {
                // Keep the label stored with the encrypted snapshot.
            }
            AccountSession session = entry.session();
            entries.add(new AccountStore.StoredEntry(entry.id(), label,
                    session == null ? null : session.payload()));
        }
        return entries;
    }

    public List<AccountStore.StoredEntry> others() {
        AccountSession live = current();
        String liveId = live == null ? null : live.id();
        List<AccountStore.StoredEntry> others = new ArrayList<>();
        for (AccountStore.StoredEntry entry : saved()) {
            if (liveId == null || !liveId.equals(entry.id())) {
                others.add(entry);
            }
        }
        return others;
    }

    public boolean capture(AccountSession account) {
        if (account == null) return false;
        boolean saved = store.save(account);
        if (saved) PhaseAiDiagnostics.invoked(PhaseAiDiagnostics.Counter.ACCOUNTS);
        else PhaseAiDiagnostics.error(PhaseAiDiagnostics.Counter.ACCOUNTS);
        return saved;
    }

    public boolean captureCurrent() {
        return capture(current());
    }

    public boolean prepareAdd() {
        AccountSession live = current();
        if (live == null) return false;
        if (!store.save(live)) {
            PhaseAiDiagnostics.error(PhaseAiDiagnostics.Counter.ACCOUNTS);
            return false;
        }
        boolean staged = pending.write(ADD_COMMAND);
        if (!staged) PhaseAiDiagnostics.error(PhaseAiDiagnostics.Counter.ACCOUNTS);
        return staged;
    }

    public boolean prepareSwitch(String accountId) {
        if (!AccountSession.isValidId(accountId)) return false;
        AccountSession live = current();
        if (live != null && live.id().equals(accountId)) return false;
        AccountSession saved = store.load(accountId);
        if (saved == null) return false;
        if (live != null && !store.save(live)) {
            PhaseAiDiagnostics.error(PhaseAiDiagnostics.Counter.ACCOUNTS);
            return false;
        }
        boolean staged = pending.write(SWITCH_PREFIX + accountId);
        if (!staged) PhaseAiDiagnostics.error(PhaseAiDiagnostics.Counter.ACCOUNTS);
        return staged;
    }

    /**
     * Applies the staged action once. Missing or undecryptable targets fail closed:
     * the current live session is left untouched and the pending marker is cleared.
     */
    public boolean applyPending() {
        String command = pending.read();
        if (command == null) return false;
        boolean applied;
        if (ADD_COMMAND.equals(command)) {
            applied = host.clearLiveSession();
        } else if (command.startsWith(SWITCH_PREFIX)) {
            String accountId = command.substring(SWITCH_PREFIX.length());
            if (!AccountSession.isValidId(accountId)) {
                pending.clear();
                PhaseAiDiagnostics.error(PhaseAiDiagnostics.Counter.ACCOUNTS);
                return false;
            }
            AccountSession saved = store.load(accountId);
            if (saved == null) {
                pending.clear();
                PhaseAiDiagnostics.error(PhaseAiDiagnostics.Counter.ACCOUNTS);
                return false;
            }
            applied = host.restoreSession(saved);
        } else {
            pending.clear();
            PhaseAiDiagnostics.error(PhaseAiDiagnostics.Counter.ACCOUNTS);
            return false;
        }
        if (applied) {
            pending.clear();
            PhaseAiDiagnostics.invoked(PhaseAiDiagnostics.Counter.ACCOUNTS);
        } else {
            PhaseAiDiagnostics.error(PhaseAiDiagnostics.Counter.ACCOUNTS);
        }
        return applied;
    }

    /** Startup path: apply any pending switch, then keep the current sign-in snapshot fresh. */
    public boolean onAppStart() {
        boolean applied = applyPending();
        AccountSession live = current();
        if (live != null) store.save(live);
        return applied;
    }

    public boolean remove(String accountId) {
        if (!AccountSession.isValidId(accountId)) return false;
        AccountSession live = current();
        if (live != null && accountId.equals(live.id())) return false;
        if (!store.delete(accountId)) return false;
        try {
            host.forgetSavedSession(accountId);
        } catch (Throwable failure) {
            PhaseAiDiagnostics.error(PhaseAiDiagnostics.Counter.ACCOUNTS);
        }
        return true;
    }
}
