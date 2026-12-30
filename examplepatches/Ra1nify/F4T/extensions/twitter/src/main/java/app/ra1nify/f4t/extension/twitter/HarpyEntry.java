package app.ra1nify.f4t.extension.twitter;

/**
 * Patch-facing headless core entrypoints only. Harpy runs as a first-class Manifest
 * activity (HarpyActivity) with zero UI/Activity hooks; static obfuscated host class
 * specs are loaded from assets/harpy_host_spec.txt by BackendInstaller.
 *
 * The Morphe patch wires strictly these three methods:
 *  - captureAccountManager (AppAccountManager constructor)
 *  - captureUserComponentProvider (UserComponentProvider constructor)
 *  - onDmEntryWritten (dm_entry post-commit write notification)
 */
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
