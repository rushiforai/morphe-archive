package app.morphe.extension.crimera.settings;

/** Stub of Piko's settings registry (crimera/piko-patches-library); only the methods this bundle calls. */
public final class SettingsRegistry {
    public static boolean isLoaded() {
        throw new UnsupportedOperationException("Stub");
    }

    public static void registerCategory(
            String id,
            String titleResourceName,
            String summaryResourceName,
            String iconResourceName,
            int order
    ) {
        throw new UnsupportedOperationException("Stub");
    }

    public static void registerAction(
            String parentId,
            String id,
            String titleResourceName,
            String summaryResourceName,
            int order
    ) {
        throw new UnsupportedOperationException("Stub");
    }

    public static void configureAction(String id, String handlerClassDescriptor) {
        throw new UnsupportedOperationException("Stub");
    }
}
