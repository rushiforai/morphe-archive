package io.github.liongalahad.nuviotv.extension.shared.playback;

/** Identifies the untagged track installed by the local sidecar configuration. */
public final class LocalSidecarSelection {
    public static final String TRACK_ID_PREFIX = "morphe-local-sidecar:";

    private LocalSidecarSelection() {}

    public static boolean isUntaggedSidecar(String trackId, String language) {
        if (trackId == null || (language != null && !language.isEmpty() && !"und".equals(language))) {
            return false;
        }
        // Media3 may prefix the configuration ID with the index of the merged source.
        int index = trackId.indexOf(TRACK_ID_PREFIX);
        if (index == 0) return trackId.length() > TRACK_ID_PREFIX.length();
        if (index < 2 || trackId.charAt(index - 1) != ':' ||
                trackId.length() == index + TRACK_ID_PREFIX.length()) return false;
        for (int i = 0; i < index - 1; i++) {
            char digit = trackId.charAt(i);
            if (digit < '0' || digit > '9') return false;
        }
        return true;
    }
}
