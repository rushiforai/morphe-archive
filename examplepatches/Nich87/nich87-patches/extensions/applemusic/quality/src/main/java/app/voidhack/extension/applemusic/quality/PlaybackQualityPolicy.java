package app.voidhack.extension.applemusic.quality;

import static app.voidhack.extension.applemusic.quality.AudioQualityModels.*;

/** Immutable snapshot shared by the sheet and the playback thread. */
final class PlaybackQualityPolicy {
    static final int DEFAULT = 0;
    static final int BEST_QUALITY = 1;
    static final int ATMOS = 2;
    static final int BINAURAL = 3;

    final int mode;
    final boolean respectAppCap;
    final boolean matchOutputSampleRate;

    PlaybackQualityPolicy(int mode, boolean respectAppCap, boolean matchOutputSampleRate) {
        this.mode = mode;
        this.respectAppCap = respectAppCap;
        this.matchOutputSampleRate = matchOutputSampleRate;
    }

    int configuration() {
        return (mode << 2) | (respectAppCap ? 1 : 0) | (matchOutputSampleRate ? 2 : 0);
    }

    boolean overrideAppQuality() {
        return mode != DEFAULT && !respectAppCap;
    }

    static int outputCap(int maxHz) {
        return maxHz > 0 ? Math.max(48000, maxHz) : 0;
    }

    // A route callback can arrive before the first selection or while preparing a new source.
    static final class Selection {
        private int appliedCap = -1;
        private int revision;

        synchronized int configuration(PlaybackQualityPolicy policy) {
            return (revision << 4) | policy.configuration();
        }

        synchronized int appliedCap() {
            return appliedCap;
        }

        synchronized void reset() {
            appliedCap = -1;
        }

        synchronized void selected(PlaybackQualityPolicy policy, int maxHz) {
            if (policy.matchOutputSampleRate && appliedCap < 0) appliedCap = outputCap(maxHz);
        }

        synchronized boolean routeChanged(PlaybackQualityPolicy policy, int maxHz) {
            int cap = outputCap(maxHz);
            if (!policy.matchOutputSampleRate || appliedCap < 0 || appliedCap == cap) return false;
            appliedCap = cap;
            revision++;
            return true;
        }
    }

    // Key by value equality so MediaPeriodQueue.updateQueuedPeriods() ID replacements retain state.
    static final class PeriodSources {
        private static final int MAX_ENTRIES = 64;
        private final java.util.LinkedHashMap<Object, Boolean> downloaded =
                new java.util.LinkedHashMap<>(16, 0.75f, true) {
                    @Override protected boolean removeEldestEntry(java.util.Map.Entry<Object, Boolean> eldest) {
                        return size() > MAX_ENTRIES;
                    }
                };

        synchronized void record(Object periodId, boolean isDownloaded) {
            if (periodId != null) downloaded.put(periodId, isDownloaded);
        }

        synchronized boolean isDownloaded(Object periodId) {
            return periodId != null && Boolean.TRUE.equals(downloaded.get(periodId));
        }
    }

    int selectedDownloadType(int metadataType, boolean downloaded) {
        return downloaded || !(respectAppCap || matchOutputSampleRate) ? metadataType : 0;
    }

    boolean exceedsOutput(int sampleRateHz, int outputMaxHz) {
        // Restrict only Hi-Res ALAC. Unknown routes and standard lossless stay playable.
        return matchOutputSampleRate && outputMaxHz > 0 && sampleRateHz > outputCap(outputMaxHz);
    }

    boolean allowsCachedStereo(int appVariant, boolean alac, int sampleRateHz, int bitrate, int outputMaxHz) {
        if (alac && exceedsOutput(sampleRateHz, outputMaxHz)) return false;
        if (!respectAppCap) return true;
        if (!alac) return appVariant != VARIANT_HIGH_EFFICIENCY || bitrate < 256000;
        return appVariant == VARIANT_HI_RES_LOSSLESS
                || (appVariant == VARIANT_LOSSLESS && sampleRateHz <= 48000);
    }

    TrackFilter trackFilter(boolean downloaded, int[][] support, int appVariant, int outputMaxHz) {
        if (downloaded || (!respectAppCap && (!matchOutputSampleRate || outputMaxHz <= 0))) return null;
        return new TrackFilter(support, appVariant, outputMaxHz);
    }

    // Preserve ExoPlayer's group and track indices and never mutate the renderer support matrix.
    // A negative entry is skipped by Apple's selector and has unsupported format bits in ExoPlayer.
    public final class TrackFilter {
        private final int[][] support;
        private final int[][] filtered;
        private final int appVariant, outputMaxHz;
        private int fallbackGroup = -1, fallbackTrack, fallbackRate;
        private boolean inCap;

        TrackFilter(int[][] support, int appVariant, int outputMaxHz) {
            this.support = support;
            this.appVariant = appVariant;
            this.outputMaxHz = outputMaxHz;
            filtered = new int[support.length][];
            for (int i = 0; i < support.length; i++) {
                filtered[i] = new int[support[i].length];
                java.util.Arrays.fill(filtered[i], Integer.MIN_VALUE);
            }
        }

        // Called only for tracks the native fallback can play, across all groups.
        public void consider(int group, int track, boolean alac, boolean aac, int rate, int bitrate) {
            if ((!alac && !aac) || allowsCachedStereo(appVariant, alac, rate, bitrate, outputMaxHz)) {
                filtered[group][track] = support[group][track];
                inCap = true;
            } else if (fallbackGroup < 0 || (rate > 0 && (fallbackRate <= 0 || rate < fallbackRate))) {
                fallbackGroup = group;
                fallbackTrack = track;
                fallbackRate = rate;
            }
        }

        public int[][] result() {
            if (!inCap && fallbackGroup < 0) return support;
            if (!inCap) filtered[fallbackGroup][fallbackTrack] = support[fallbackGroup][fallbackTrack];
            return filtered;
        }
    }

    boolean usesOutputForDownload(int download, int appVariant) {
        return matchOutputSampleRate && mode == BEST_QUALITY && download == VARIANT_LOSSLESS
                && (!respectAppCap || appVariant == VARIANT_HI_RES_LOSSLESS || appVariant == VARIANT_UNKNOWN);
    }

    boolean shouldStreamInstead(int download, int appVariant, int outputMaxHz, boolean atmosAvailable) {
        if (mode == BINAURAL) return true; // Download metadata does not identify the headphone mix.
        if (mode == ATMOS) return download != VARIANT_DOLBY_ATMOS && atmosAvailable;
        if (mode != BEST_QUALITY || download == VARIANT_HI_RES_LOSSLESS) return false;
        if (download < VARIANT_HIGH_EFFICIENCY || download > VARIANT_LOSSLESS) return true;
        // Both AAC tiers and better stereo downloads satisfy an AAC streaming cap.
        if (respectAppCap && (appVariant == VARIANT_HIGH_EFFICIENCY || appVariant == VARIANT_HIGH_QUALITY)) {
            return false;
        }
        boolean standardLossless = (respectAppCap && appVariant == VARIANT_LOSSLESS)
                || (matchOutputSampleRate && outputMaxHz > 0 && outputMaxHz <= 48000);
        return download != VARIANT_LOSSLESS || !standardLossless;
    }
}
