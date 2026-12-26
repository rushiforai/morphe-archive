package dev.jason.gboardpatches.extension.toprowswipe;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Metadata interop the Zhuyin patches share with the top row feature.
 *
 * The Zhuyin soft-key hooks hand a key's metadata back to Gboard after editing it, and the retired
 * top-row swipe runtime was the one place that remembered the pre-patch metadata for a key. The
 * Snippets &amp; Scripts panel does not patch key metadata, so both maps stay empty here and the
 * calls degrade to pass-through, which is what the Zhuyin patches need.
 */
public final class GboardTopRowSwipeRuntime {
    private static final Map<Object, Object> ORIGINAL_KEY_METADATA_BY_PATCHED =
            new WeakHashMap<>();
    private static final Map<Object, Object> TOP_ROW_CUSTOM_PATCHED_METADATA_MARKERS =
            new WeakHashMap<>();

    private GboardTopRowSwipeRuntime() {
    }

    public static Object resolveOriginalKeyMetadataForPatchInterop(Object keyMetadata) {
        Object originalMetadata = ORIGINAL_KEY_METADATA_BY_PATCHED.get(keyMetadata);
        return originalMetadata != null ? originalMetadata : keyMetadata;
    }

    public static java.util.List<SnippetStarts.Snippet> findSnippetOffers(String typed, java.util.List<SnippetStarts.Snippet> snippets) {
        return SnippetStarts.find(typed, snippets);
    }

    public static void inheritPatchedMetadataForPatchInterop(Object source, Object target) {
        if (source == null || target == null || source == target) {
            return;
        }
        Object originalMetadata = ORIGINAL_KEY_METADATA_BY_PATCHED.get(source);
        if (originalMetadata != null) {
            ORIGINAL_KEY_METADATA_BY_PATCHED.put(target, originalMetadata);
        }
        Object metadataState = TOP_ROW_CUSTOM_PATCHED_METADATA_MARKERS.get(source);
        if (metadataState != null) {
            TOP_ROW_CUSTOM_PATCHED_METADATA_MARKERS.put(target, metadataState);
        }
    }
}
