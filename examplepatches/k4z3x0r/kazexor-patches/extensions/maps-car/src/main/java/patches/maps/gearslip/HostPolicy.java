package patches.maps.gearslip;

/**
 * Only recognized Android Auto / CarApp hosts may drive the native car projection service
 * (Google Android Auto, GMS projection, DriveDeck, Gearslip, MyCar, Flywheel, BetterAuto, AARE).
 * A host claim is accepted only when the package is allowlisted AND the Binder caller UID owns it.
 */
final class HostPolicy {
    private static final java.util.Set<String> ALLOWED_HOSTS = java.util.Collections.unmodifiableSet(
            new java.util.HashSet<>(java.util.Arrays.asList(
                    "com.google.android.projection.gearhead",
                    "com.google.android.gms",
                    "com.google.android.embedded.projection",
                    "app.seb3thehacker.gearslip",
                    "app.seb3thehacker.gearslip.dev",
                    "app.johninnl.drivedeck",
                    "app.johninnl.drivedeck.dev",
                    "app.johninnl.drivedeck.wireless",
                    "com.sironero.mycar",
                    "io.github.flywheel",
                    "it.simoneluconi.betterauto",
                    "org.prototux.aare"
            ))
    );

    private HostPolicy() {}

    static boolean isAllowedHost(String packageName) {
        return packageName != null && ALLOWED_HOSTS.contains(packageName);
    }

    static boolean permits(String packageName, int uid, String[] ownedPackages) {
        return uid >= 0 && isAllowedHost(packageName) && contains(ownedPackages, packageName);
    }

    private static boolean contains(String[] values, String candidate) {
        if (values != null && candidate != null) for (String value : values) if (candidate.equals(value)) return true;
        return false;
    }
}
