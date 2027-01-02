package app.morphe.extension.shared.patches.toolkit;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Patch-time resolved Google Photos internal symbols for Toolkit.
 * <p>
 * Every getter defaults to {@code ""} and is rewritten at patch time via {@code returnEarly(...)}
 * by {@code ToolkitBindingsPatch} against the exact target Google Photos APK being patched.
 * This removes single-version reliance on {@link ToolkitMappings} or hardcoded obfuscated names.
 */
@SuppressWarnings({"unused", "SameReturnValue"})
public final class ToolkitBindings {

    public static boolean isPatchIncluded() { return false; }

    // Core infrastructure
    public static String getServiceLocatorClass() { return ""; }
    public static String getServiceLocatorMethod() { return ""; }
    public static String getTaskRunnerClass() { return ""; }
    public static String getTaskRunnerSyncMethod() { return ""; }
    public static String getActionFlusherClass() { return ""; }
    public static String getActionInterfaceClass() { return ""; }
    public static String getImmutableListClass() { return ""; }
    public static String getImmutableListCopyMethod() { return ""; }

    // Core media loading & features
    public static String getCoreMediaLoaderClass() { return ""; }
    public static String getCoreMediaLoaderMethod() { return ""; }
    public static String getFeaturesRequestClass() { return ""; }
    public static String getFeaturesRequestBuilderClass() { return ""; }
    public static String getDedupKeyFeatureClass() { return ""; }
    public static String getRemoteMediaKeyFeatureClass() { return ""; }
    public static String getKeysCollectionClass() { return ""; }
    public static String getKeysCollectionMethod() { return ""; }
    public static String getKeysCollectionBuilder() { return ""; }
    public static String getLocalIdClass() { return ""; }

    // Trash & restore
    public static String getTrashCollectionClass() { return ""; }
    public static String getTrashFactoryClass() { return ""; }
    public static String getTrashFactoryMethod() { return ""; }
    public static String getMoveToTrashSourceHelperClass() { return ""; }
    public static String getMoveToTrashSourceHelperMethod() { return ""; }
    public static String getMoveToTrashActionClass() { return ""; }
    public static String getMoveToTrashActionMethod() { return ""; }
    public static String getTrashFeaturesClass() { return ""; }
    public static String getTrashFeaturesField() { return ""; }
    public static String getRestoreServiceClass() { return ""; }
    public static String getRestoreImplClass() { return ""; }

    // Archive / unarchive
    public static String getArchiveUndoActionClass() { return ""; }
    public static String getArchiveServiceClass() { return ""; }
    public static String getArchiveServiceMethod() { return ""; }
    public static String getArchiveBuilderClass() { return ""; }
    public static String getArchiveActionClass() { return ""; }

    // Albums
    public static String getAddMediaToAlbumBuilderClass() { return ""; }
    public static String getAddMediaToEnvelopeBuilderClass() { return ""; }
    public static String getPrivateAlbumRemoveClass() { return ""; }
    public static String getPrivateAlbumRemoveMethod() { return ""; }

    // Locked Folder (Mars)
    public static String getMarsCollectionClass() { return ""; }
    public static String getMarsRemoveConfig() { return ""; }

    // Preview & Glide
    public static String getGlideSingletonClass() { return ""; }
    public static String getRemoteMediaModelClass() { return ""; }
    public static String getRemoteMediaOptionsClass() { return ""; }

    // Manual backup upload scheduler
    public static String getUploadSchedulerClass() { return ""; }
    public static String getUploadScheduleMethod() { return ""; }
    public static String getUploadCancelMethod() { return ""; }
    public static String getUploadOptionsClass() { return ""; }
    public static String getUploadAttributionClass() { return ""; }
    public static String getUploadCancellationClass() { return ""; }
    public static String getDedupKeyClass() { return ""; }
    public static String getDedupKeyFactoryMethod() { return ""; }

    /**
     * Returns an ordered, deduplicated list of candidates with {@code bound} first (when non-empty),
     * followed by any fallback candidates.
     */
    public static List<String> candidates(String bound, String... fallbacks) {
        Set<String> ordered = new LinkedHashSet<>();
        if (bound != null && !bound.isEmpty()) {
            ordered.add(bound);
        }
        if (fallbacks != null) {
            for (String f : fallbacks) {
                if (f != null && !f.isEmpty()) {
                    ordered.add(f);
                }
            }
        }
        return new ArrayList<>(ordered);
    }

    /**
     * Returns an ordered list of 2-element {@code {className, memberName}} pairs with the bound pair first.
     */
    public static List<String[]> pairCandidates(String boundFirst, String boundSecond, String[][] fallbacks) {
        List<String[]> result = new ArrayList<>();
        Set<String> seen = new LinkedHashSet<>();
        if (boundFirst != null && !boundFirst.isEmpty() && boundSecond != null && !boundSecond.isEmpty()) {
            String key = boundFirst + "#" + boundSecond;
            if (seen.add(key)) {
                result.add(new String[]{boundFirst, boundSecond});
            }
        }
        if (fallbacks != null) {
            for (String[] pair : fallbacks) {
                if (pair != null && pair.length >= 2 && pair[0] != null && pair[1] != null) {
                    String key = pair[0] + "#" + pair[1];
                    if (seen.add(key)) {
                        result.add(pair);
                    }
                }
            }
        }
        return result;
    }

    /**
     * Returns the first static {@code {className, fieldName}} value that is a {@code type}, or null.
     */
    public static Object staticFieldOfType(Class<?> type, List<String[]> fields) {
        if (type == null) return null;
        for (String[] field : fields) {
            Class<?> owner = ReflectionCache.findClassOrNull(field[0]);
            if (owner == null) continue;
            try {
                Object value = owner.getField(field[1]).get(null);
                if (type.isInstance(value)) return value;
            } catch (Throwable ignored) {}
        }
        return null;
    }

    private ToolkitBindings() {}
}
