package app.template.extension.phaseai.accounts;

/** Host-app adapter: knows how to read, replace and clear the app's own live sign-in. */
public interface AccountHost {
    String namespace();

    /** Current live sign-in, or null when signed out or the live state is unreadable. */
    AccountSession readCurrent();

    /** Replaces the host's live session state with the saved snapshot (synchronously). */
    boolean restoreSession(AccountSession account);

    /** Clears only the host's live sign-in state so the next screen is sign-in. */
    boolean clearLiveSession();

    /** Removes a saved account's host-side sign-in copy after its snapshot is deleted. */
    default boolean forgetSavedSession(String accountId) {
        return true;
    }

    /** Refreshes a display label from the host when available; otherwise returns fallback. */
    default String refreshLabel(String accountId, String fallback) {
        return fallback;
    }
}
