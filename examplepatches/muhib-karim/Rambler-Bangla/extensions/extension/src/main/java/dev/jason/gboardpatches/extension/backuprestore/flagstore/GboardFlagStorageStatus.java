package dev.jason.gboardpatches.extension.backuprestore.flagstore;

/** Version-neutral classification and metadata for Gboard's persisted flag-store files. */
public final class GboardFlagStorageStatus {
    public enum Backend {
        LOADING, JETPACK_PROTO, JETPACK_PROTO_WITH_LEGACY_FILES, LEGACY_SHARED_PREFERENCES, NOT_CREATED, UNAVAILABLE
    }

    private final Backend backend;
    private final boolean protoStorePresent, legacyOverridePresent, legacyValuePresent;
    private final long protoStoreLastModified, legacyOverrideLastModified, legacyValueLastModified;

    public GboardFlagStorageStatus(Backend backend, boolean protoStorePresent, boolean legacyOverridePresent,
            boolean legacyValuePresent, long protoStoreLastModified, long legacyOverrideLastModified, long legacyValueLastModified) {
        this.backend = backend == null ? Backend.UNAVAILABLE : backend;
        this.protoStorePresent = protoStorePresent;
        this.legacyOverridePresent = legacyOverridePresent;
        this.legacyValuePresent = legacyValuePresent;
        this.protoStoreLastModified = protoStorePresent ? protoStoreLastModified : 0L;
        this.legacyOverrideLastModified = legacyOverridePresent ? legacyOverrideLastModified : 0L;
        this.legacyValueLastModified = legacyValuePresent ? legacyValueLastModified : 0L;
    }

    public static GboardFlagStorageStatus loading() { return new GboardFlagStorageStatus(Backend.LOADING, false, false, false, 0L, 0L, 0L); }
    public static GboardFlagStorageStatus unavailable() { return new GboardFlagStorageStatus(Backend.UNAVAILABLE, false, false, false, 0L, 0L, 0L); }

    public static GboardFlagStorageStatus fromPresence(boolean proto, boolean override, boolean value) {
        return fromPresence(proto, override, value, 0L, 0L, 0L);
    }

    public static GboardFlagStorageStatus fromPresence(boolean proto, boolean override, boolean value,
            long protoMod, long overrideMod, long valueMod) {
        boolean legacy = override || value;
        Backend b = proto && legacy ? Backend.JETPACK_PROTO_WITH_LEGACY_FILES
                : (proto ? Backend.JETPACK_PROTO : (legacy ? Backend.LEGACY_SHARED_PREFERENCES : Backend.NOT_CREATED));
        return new GboardFlagStorageStatus(b, proto, override, value, protoMod, overrideMod, valueMod);
    }

    public Backend getBackend() { return backend; }
    public boolean isProtoStorePresent() { return protoStorePresent; }
    public boolean isLegacyOverridePresent() { return legacyOverridePresent; }
    public boolean isLegacyValuePresent() { return legacyValuePresent; }
    public long getProtoStoreLastModified() { return protoStoreLastModified; }
    public long getLegacyOverrideLastModified() { return legacyOverrideLastModified; }
    public long getLegacyValueLastModified() { return legacyValueLastModified; }
}
