package dev.jason.gboardpatches.extension.backuprestore.gboarddata;

/** Names of Gboard's file backup framework in the supported Gboard version. */
public final class GboardDataBackupTargetBinding {
    static final String DISPATCHER_CLASS = "nga", REGISTRY_CLASS = "nfv", PROVIDER_CLASS = "ngd";
    static final String PROVIDER_CATEGORY_METHOD = "a", PROVIDER_ID_METHOD = "b";
    static final GboardDataBackupBinding.Names NAMES = new GboardDataBackupBinding.Names(
            DISPATCHER_CLASS, REGISTRY_CLASS, PROVIDER_CLASS, PROVIDER_CATEGORY_METHOD, PROVIDER_ID_METHOD);
    private static volatile GboardDataBackupBinding resolved;

    private GboardDataBackupTargetBinding() { }

    public static GboardDataBackupBinding resolveOrNull() {
        GboardDataBackupBinding cur = resolved;
        if (cur != null) return cur;
        synchronized (GboardDataBackupTargetBinding.class) {
            if (resolved == null) {
                try { resolved = GboardDataBackupBinding.resolve(GboardDataBackupTargetBinding.class.getClassLoader(), NAMES); }
                catch (Throwable ignored) { return null; }
            }
            return resolved;
        }
    }

    public static GboardDataBackupGateway gateway() { return new GboardDataBackupInProcessGateway(GboardDataBackupTargetBinding::resolveOrNull); }
}
