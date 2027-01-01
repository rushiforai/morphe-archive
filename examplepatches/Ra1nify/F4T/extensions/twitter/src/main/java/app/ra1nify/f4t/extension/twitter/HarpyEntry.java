package app.ra1nify.f4t.extension.twitter;

/** Patch entry points for account capture and DM write notifications. */
public final class HarpyEntry {

    private HarpyEntry() {
    }

    /** Called from AppAccountManager constructor with the live host account manager. */
    public static void captureAccountManager(Object manager) {
        HarpyAccount.captureAccountManager(manager);
    }

    /** Called from UserComponentProvider constructor with the live component map holder. */
    public static void captureUserComponentProvider(Object provider) {
        HarpyAccount.captureUserComponentProvider(provider);
    }

    /** Called right after the host writes a row into dm_entry (live sync / send). */
    public static void onDmEntryWritten() {
        XChatBridge.onDmEntryWritten();
    }
}
