package app.voidhack.extension.applemusic.lyrics;

/**
 * Pure-Java provider routing policy separating Local LRC files and LRCLIB lyrics.
 *
 * <p>Guarantees that disabling or omitting LRCLIB never schedules or triggers any LRCLIB lookup,
 * and disabling or omitting Local LRC never reads local LRC files or folders.
 */
final class ExternalLyricsPolicy {

    enum Scope { ALL_TRACKS, PREDETERMINED, NATIVE_ONLY }

    static boolean isPredeterminedTrackEligible(
            boolean localEnabled, boolean lrclibEnabled, boolean folderConfigured,
            LrclibModels.OverrideMode mode, long pinnedId, boolean localFileExists) {
        if (mode == null) return false;
        switch (mode) {
            case FORCE_LOCAL_LRC: return localEnabled && localFileExists;
            case FORCE_LRCLIB_ID: return lrclibEnabled && pinnedId > 0;
            case FORCE_LRCLIB_AUTO: return lrclibEnabled;
            case FORCE_EXTERNAL_AUTO: return (localEnabled && folderConfigured) || lrclibEnabled;
            default: return false;
        }
    }

    static boolean allowsLrclibLookup(boolean predeterminedOnly, boolean localEnabled,
            LrclibModels.TrackOverride assignment, long requestedId) {
        LrclibModels.OverrideMode mode = effectiveOverrideMode(
                assignment == null ? null : assignment.mode, assignment == null ? -1 : assignment.lrclibId,
                localEnabled, true);
        if (requestedId > 0) {
            return mode == LrclibModels.OverrideMode.FORCE_LRCLIB_ID && assignment.lrclibId == requestedId;
        }
        return mode == LrclibModels.OverrideMode.FORCE_EXTERNAL_AUTO
                || mode == LrclibModels.OverrideMode.FORCE_LRCLIB_AUTO
                || (!predeterminedOnly && mode == LrclibModels.OverrideMode.AUTO);
    }

    static LrclibModels.OverrideMode selectedSourceSheetMode(LrclibModels.TrackOverride assignment,
            boolean localEnabled, boolean lrclibEnabled) {
        if (assignment == null) return LrclibModels.OverrideMode.AUTO;
        if (assignment.mode == LrclibModels.OverrideMode.FORCE_EXTERNAL_AUTO) return assignment.mode;
        return effectiveOverrideMode(assignment.mode, assignment.lrclibId, localEnabled, lrclibEnabled);
    }

    static boolean shouldShowPlaybackExternalUi(boolean anyExternalEnabled, boolean predeterminedOnly) {
        return anyExternalEnabled && !predeterminedOnly;
    }

    enum LoadAction {
        NATIVE_LOAD,
        LOAD_PER_SONG_LOCAL,
        FETCH_LOCAL_FOLDER,
        FETCH_PINNED_LRCLIB,
        FETCH_AUTO_LRCLIB,
        EMIT_NONE
    }

    static final class LoadDecision {
        final LoadAction action;
        final boolean markLoadingLocal;
        final boolean markLoadingLrclib;
        final boolean fallbackToLrclibOnFolderMiss;
        final boolean fallbackToOfficialOnMiss;
        final boolean markNoneOnNative;

        LoadDecision(
                LoadAction action,
                boolean markLoadingLocal,
                boolean markLoadingLrclib,
                boolean fallbackToLrclibOnFolderMiss,
                boolean fallbackToOfficialOnMiss,
                boolean markNoneOnNative) {
            this.action = action;
            this.markLoadingLocal = markLoadingLocal;
            this.markLoadingLrclib = markLoadingLrclib;
            this.fallbackToLrclibOnFolderMiss = fallbackToLrclibOnFolderMiss;
            this.fallbackToOfficialOnMiss = fallbackToOfficialOnMiss;
            this.markNoneOnNative = markNoneOnNative;
        }
    }

    enum NativeFallbackAction {
        KEEP_NATIVE,
        DROP_STALE_NATIVE,
        FETCH_LOCAL_FOLDER,
        FETCH_AUTO_LRCLIB
    }

    static final class NativeFallbackDecision {
        final NativeFallbackAction action;
        final boolean requireSynced;
        final boolean continueToLrclibOnFolderMiss;

        NativeFallbackDecision(
                NativeFallbackAction action,
                boolean requireSynced,
                boolean continueToLrclibOnFolderMiss) {
            this.action = action;
            this.requireSynced = requireSynced;
            this.continueToLrclibOnFolderMiss = continueToLrclibOnFolderMiss;
        }
    }

    static final class PrefetchDecision {
        final boolean checkLocalFile;
        final boolean checkLocalFolder;
        final boolean requireSyncedLocal;
        final boolean checkLrclib;
        final long pinnedId;
        final boolean requireSyncedLrclib;
        final boolean fallbackToOfficialOnMiss;

        PrefetchDecision(
                boolean checkLocalFile,
                boolean checkLocalFolder,
                boolean requireSyncedLocal,
                boolean checkLrclib,
                long pinnedId,
                boolean requireSyncedLrclib,
                boolean fallbackToOfficialOnMiss) {
            this.checkLocalFile = checkLocalFile;
            this.checkLocalFolder = checkLocalFolder;
            this.requireSyncedLocal = requireSyncedLocal;
            this.checkLrclib = checkLrclib;
            this.pinnedId = pinnedId;
            this.requireSyncedLrclib = requireSyncedLrclib;
            this.fallbackToOfficialOnMiss = fallbackToOfficialOnMiss;
        }
    }

    private ExternalLyricsPolicy() {}

    /**
     * Resolves a stored per-song override against currently enabled providers.
     * Overrides targeting a disabled provider safely degrade to {@link LrclibModels.OverrideMode#AUTO}
     * without deleting the stored override.
     */
    static LrclibModels.OverrideMode effectiveOverrideMode(
            LrclibModels.OverrideMode rawMode,
            long pinnedLrclibId,
            boolean localEnabled,
            boolean lrclibEnabled) {
        if (rawMode == null) return LrclibModels.OverrideMode.AUTO;
        switch (rawMode) {
            case FORCE_LOCAL_LRC:
                return localEnabled ? LrclibModels.OverrideMode.FORCE_LOCAL_LRC : LrclibModels.OverrideMode.AUTO;
            case FORCE_LRCLIB_AUTO:
                return lrclibEnabled ? LrclibModels.OverrideMode.FORCE_LRCLIB_AUTO : LrclibModels.OverrideMode.AUTO;
            case FORCE_LRCLIB_ID:
                return (lrclibEnabled && pinnedLrclibId > 0L)
                        ? LrclibModels.OverrideMode.FORCE_LRCLIB_ID
                        : LrclibModels.OverrideMode.AUTO;
            case FORCE_EXTERNAL_AUTO:
                return localEnabled || lrclibEnabled ? rawMode : LrclibModels.OverrideMode.AUTO;
            case FORCE_OFFICIAL:
                return LrclibModels.OverrideMode.FORCE_OFFICIAL;
            case AUTO:
            default:
                return LrclibModels.OverrideMode.AUTO;
        }
    }

    static boolean shouldEnableLyricsButton(
            Scope scope,
            boolean nativeResult,
            boolean localEnabled,
            boolean lrclibEnabled,
            LrclibModels.OverrideMode rawOverrideMode,
            long pinnedLrclibId) {
        if (scope != Scope.ALL_TRACKS) return nativeResult || scope == Scope.PREDETERMINED;
        if (!localEnabled && !lrclibEnabled) return nativeResult;
        if (nativeResult) return true;
        LrclibModels.OverrideMode effective =
                effectiveOverrideMode(rawOverrideMode, pinnedLrclibId, localEnabled, lrclibEnabled);
        return effective != LrclibModels.OverrideMode.FORCE_OFFICIAL;
    }

    static boolean shouldTryCustomLyricsFirst(
            Scope scope,
            boolean localEnabled,
            boolean lrclibEnabled,
            boolean folderConfigured,
            LrclibModels.LocalLrcPriority localPriority,
            LrclibModels.FallbackMode lrclibMode,
            LrclibModels.OverrideMode rawOverrideMode,
            long pinnedLrclibId,
            boolean bypassExternal,
            boolean bypassLocalFolder) {
        boolean anyEnabled = localEnabled || lrclibEnabled;
        if (scope == Scope.NATIVE_ONLY || !anyEnabled || bypassExternal) return true;

        LrclibModels.LocalLrcPriority prio =
                localPriority == null ? LrclibModels.LocalLrcPriority.PREFER_LOCAL : localPriority;
        LrclibModels.FallbackMode mode =
                lrclibMode == null ? LrclibModels.FallbackMode.MISSING_AND_UNSYNCED : lrclibMode;
        LrclibModels.OverrideMode ovMode =
                effectiveOverrideMode(rawOverrideMode, pinnedLrclibId, localEnabled, lrclibEnabled);

        if (ovMode == LrclibModels.OverrideMode.FORCE_OFFICIAL) return true;
        if (ovMode != LrclibModels.OverrideMode.AUTO && ovMode != LrclibModels.OverrideMode.FORCE_EXTERNAL_AUTO) return false;

        boolean hasLocalFolder = localEnabled && !bypassLocalFolder && folderConfigured;
        boolean preferLocalFolderNow = hasLocalFolder && prio == LrclibModels.LocalLrcPriority.PREFER_LOCAL;
        boolean preferLrclibNow = lrclibEnabled && mode == LrclibModels.FallbackMode.PREFER_LRCLIB;
        return !preferLocalFolderNow && !preferLrclibNow;
    }

    static LoadDecision decideOnLoad(
            Scope scope,
            boolean localEnabled,
            boolean lrclibEnabled,
            boolean folderConfigured,
            LrclibModels.LocalLrcPriority localPriority,
            LrclibModels.FallbackMode lrclibMode,
            LrclibModels.OverrideMode rawOverrideMode,
            long pinnedLrclibId,
            boolean hasOfficial,
            boolean hasCustom,
            boolean bypassExternal,
            boolean bypassLocalFolder) {
        if (scope == Scope.NATIVE_ONLY || (!localEnabled && !lrclibEnabled) || bypassExternal) {
            return new LoadDecision(LoadAction.NATIVE_LOAD, false, false, false, false, !hasOfficial && !hasCustom);
        }

        LrclibModels.LocalLrcPriority prio =
                localPriority == null ? LrclibModels.LocalLrcPriority.PREFER_LOCAL : localPriority;
        LrclibModels.FallbackMode mode =
                lrclibMode == null ? LrclibModels.FallbackMode.MISSING_AND_UNSYNCED : lrclibMode;
        LrclibModels.OverrideMode ovMode =
                effectiveOverrideMode(rawOverrideMode, pinnedLrclibId, localEnabled, lrclibEnabled);

        boolean fallbackToNative = scope == Scope.PREDETERMINED && (hasOfficial || hasCustom);
        if (ovMode == LrclibModels.OverrideMode.FORCE_LOCAL_LRC) {
            return new LoadDecision(LoadAction.LOAD_PER_SONG_LOCAL, false, false, false, fallbackToNative, false);
        }
        if (ovMode == LrclibModels.OverrideMode.FORCE_OFFICIAL) {
            return new LoadDecision(LoadAction.NATIVE_LOAD, false, false, false, false, !hasOfficial && !hasCustom);
        }
        if (ovMode == LrclibModels.OverrideMode.FORCE_LRCLIB_ID) {
            return new LoadDecision(LoadAction.FETCH_PINNED_LRCLIB, false, true, false, fallbackToNative, false);
        }
        if (ovMode == LrclibModels.OverrideMode.FORCE_LRCLIB_AUTO) {
            return new LoadDecision(LoadAction.FETCH_AUTO_LRCLIB, false, true, false, fallbackToNative, false);
        }

        // AUTO mode:
        boolean hasLocalFolder = localEnabled && !bypassLocalFolder && folderConfigured;
        boolean preferLocalFolderNow = hasLocalFolder && prio == LrclibModels.LocalLrcPriority.PREFER_LOCAL;
        boolean noNative = !hasOfficial && !hasCustom;

        if (preferLocalFolderNow) {
            boolean fallbackToLrclib = lrclibEnabled && (noNative || mode == LrclibModels.FallbackMode.PREFER_LRCLIB);
            return new LoadDecision(
                    LoadAction.FETCH_LOCAL_FOLDER,
                    noNative,
                    false,
                    fallbackToLrclib,
                    !noNative,
                    false);
        }

        if (noNative) {
            if (hasLocalFolder) {
                return new LoadDecision(
                        LoadAction.FETCH_LOCAL_FOLDER,
                        true,
                        false,
                        lrclibEnabled,
                        false,
                        false);
            }
            if (lrclibEnabled) {
                return new LoadDecision(LoadAction.FETCH_AUTO_LRCLIB, false, true, false, false, false);
            }
            return new LoadDecision(scope == Scope.PREDETERMINED ? LoadAction.NATIVE_LOAD : LoadAction.EMIT_NONE, false, false, false, false, scope == Scope.PREDETERMINED);
        }

        if (lrclibEnabled && mode == LrclibModels.FallbackMode.PREFER_LRCLIB) {
            return new LoadDecision(LoadAction.FETCH_AUTO_LRCLIB, false, true, false, true, false);
        }

        return new LoadDecision(LoadAction.NATIVE_LOAD, false, false, false, fallbackToNative, false);
    }

    static NativeFallbackDecision decideOnNativeResult(
            Scope scope,
            boolean localEnabled,
            boolean lrclibEnabled,
            boolean folderConfigured,
            LrclibModels.LocalLrcPriority localPriority,
            LrclibModels.FallbackMode lrclibMode,
            LrclibModels.OverrideMode rawOverrideMode,
            long pinnedLrclibId,
            boolean hasNativeSongInfo,
            long nativeTiming,
            boolean blockLrclibSyncedUpgradeForOfficialReading) {
        if (scope == Scope.NATIVE_ONLY || (!localEnabled && !lrclibEnabled)) {
            return new NativeFallbackDecision(NativeFallbackAction.KEEP_NATIVE, false, false);
        }

        LrclibModels.LocalLrcPriority prio =
                localPriority == null ? LrclibModels.LocalLrcPriority.PREFER_LOCAL : localPriority;
        LrclibModels.FallbackMode mode =
                lrclibMode == null ? LrclibModels.FallbackMode.MISSING_AND_UNSYNCED : lrclibMode;
        LrclibModels.OverrideMode ovMode =
                effectiveOverrideMode(rawOverrideMode, pinnedLrclibId, localEnabled, lrclibEnabled);

        if (ovMode == LrclibModels.OverrideMode.FORCE_OFFICIAL) {
            return new NativeFallbackDecision(NativeFallbackAction.KEEP_NATIVE, false, false);
        }
        if (ovMode != LrclibModels.OverrideMode.AUTO && ovMode != LrclibModels.OverrideMode.FORCE_EXTERNAL_AUTO) {
            // An explicit Local LRC or LRCLIB override is active; drop stale native results.
            return new NativeFallbackDecision(NativeFallbackAction.DROP_STALE_NATIVE, false, false);
        }
        if (lrclibEnabled && mode == LrclibModels.FallbackMode.PREFER_LRCLIB) {
            // Reached here via official fallback after LRCLIB missed.
            return new NativeFallbackDecision(NativeFallbackAction.KEEP_NATIVE, false, false);
        }

        boolean hasLocalFolder = localEnabled && folderConfigured;

        if (!hasNativeSongInfo) {
            boolean tryLocal = hasLocalFolder && prio != LrclibModels.LocalLrcPriority.PREFER_LOCAL;
            if (tryLocal) {
                return new NativeFallbackDecision(NativeFallbackAction.FETCH_LOCAL_FOLDER, false, lrclibEnabled);
            }
            if (lrclibEnabled) {
                return new NativeFallbackDecision(NativeFallbackAction.FETCH_AUTO_LRCLIB, false, false);
            }
            return new NativeFallbackDecision(NativeFallbackAction.KEEP_NATIVE, false, false);
        }

        boolean tryLocalSyncedUpgrade = nativeTiming == 0L
                && hasLocalFolder
                && prio == LrclibModels.LocalLrcPriority.MISSING_AND_UNSYNCED;
        boolean tryLrclibSyncedUpgrade = nativeTiming == 0L
                && lrclibEnabled
                && mode == LrclibModels.FallbackMode.MISSING_AND_UNSYNCED
                && !blockLrclibSyncedUpgradeForOfficialReading;

        if (tryLocalSyncedUpgrade) {
            return new NativeFallbackDecision(
                    NativeFallbackAction.FETCH_LOCAL_FOLDER, true, tryLrclibSyncedUpgrade);
        }
        if (tryLrclibSyncedUpgrade) {
            return new NativeFallbackDecision(NativeFallbackAction.FETCH_AUTO_LRCLIB, true, false);
        }
        return new NativeFallbackDecision(NativeFallbackAction.KEEP_NATIVE, false, false);
    }

    static PrefetchDecision computePrefetchPlan(
            Scope scope,
            boolean localEnabled,
            boolean lrclibEnabled,
            boolean titleEmpty,
            boolean folderConfigured,
            LrclibModels.LocalLrcPriority localPriority,
            LrclibModels.FallbackMode lrclibMode,
            LrclibModels.OverrideMode rawOverrideMode,
            long pinnedLrclibId,
            boolean hasOfficial,
            boolean hasCustom,
            boolean hasTimeSynced) {
        if (scope == Scope.NATIVE_ONLY || (!localEnabled && !lrclibEnabled) || titleEmpty) return null;

        LrclibModels.LocalLrcPriority prio =
                localPriority == null ? LrclibModels.LocalLrcPriority.PREFER_LOCAL : localPriority;
        LrclibModels.FallbackMode mode =
                lrclibMode == null ? LrclibModels.FallbackMode.MISSING_AND_UNSYNCED : lrclibMode;
        LrclibModels.OverrideMode ovMode =
                effectiveOverrideMode(rawOverrideMode, pinnedLrclibId, localEnabled, lrclibEnabled);

        boolean fallbackToNative = scope == Scope.PREDETERMINED && (hasOfficial || hasCustom);
        if (ovMode == LrclibModels.OverrideMode.FORCE_LOCAL_LRC) {
            return new PrefetchDecision(true, false, false, false, -1L, false, fallbackToNative);
        }
        if (ovMode == LrclibModels.OverrideMode.FORCE_OFFICIAL) {
            return null;
        }
        if (ovMode == LrclibModels.OverrideMode.FORCE_LRCLIB_ID) {
            return new PrefetchDecision(false, false, false, true, pinnedLrclibId, false, fallbackToNative);
        }
        if (ovMode == LrclibModels.OverrideMode.FORCE_LRCLIB_AUTO) {
            return new PrefetchDecision(false, false, false, true, -1L, false, fallbackToNative);
        }

        boolean hasOfficialOrCustom = hasOfficial || hasCustom;
        boolean checkFolder = false;
        boolean requireSyncedLocal = false;
        if (localEnabled && folderConfigured) {
            if (prio == LrclibModels.LocalLrcPriority.PREFER_LOCAL || !hasOfficialOrCustom) {
                checkFolder = true;
            } else if (prio == LrclibModels.LocalLrcPriority.MISSING_AND_UNSYNCED
                    && hasOfficial && !hasCustom && !hasTimeSynced) {
                checkFolder = true;
                requireSyncedLocal = true;
            }
        }

        boolean checkLrclib = false;
        boolean requireSyncedLrclib = false;
        boolean fallbackToOfficial = hasOfficialOrCustom;
        if (lrclibEnabled) {
            if (!hasOfficialOrCustom) {
                checkLrclib = true;
                fallbackToOfficial = false;
            } else if (mode == LrclibModels.FallbackMode.PREFER_LRCLIB) {
                checkLrclib = true;
            } else if (mode == LrclibModels.FallbackMode.MISSING_AND_UNSYNCED
                    && hasOfficial && !hasCustom && !hasTimeSynced) {
                checkLrclib = true;
                requireSyncedLrclib = true;
            }
        }

        if (!checkFolder && !checkLrclib) return null;
        return new PrefetchDecision(
                false, checkFolder, requireSyncedLocal, checkLrclib, -1L, requireSyncedLrclib, fallbackToOfficial);
    }

    static boolean shouldKeepControlsVisible(
            boolean predeterminedOnly,
            boolean localEnabled,
            boolean lrclibEnabled,
            LrclibModels.LyricsSource source,
            boolean hasOfficial,
            boolean hasCustom) {
        if (!shouldShowPlaybackExternalUi(localEnabled || lrclibEnabled, predeterminedOnly)) return false;
        if (source == null || source == LrclibModels.LyricsSource.UNKNOWN) {
            return !hasOfficial && !hasCustom;
        }
        return source == LrclibModels.LyricsSource.NONE
                || source == LrclibModels.LyricsSource.LRCLIB_INSTRUMENTAL
                || source.isLoading();
    }

    static String resolveNotFoundMessageKey(boolean localEnabled, boolean lrclibEnabled) {
        if (lrclibEnabled && localEnabled) return "not_found_message";
        if (lrclibEnabled) return "not_found_message_lrclib_only";
        return "not_found_message_local_only";
    }

    static String resolveEmptyPillKey(boolean localEnabled, boolean lrclibEnabled) {
        return lrclibEnabled ? "pill_search" : "pill_add_local";
    }

    static boolean isOverrideVisibleForInstalledPatches(
            LrclibModels.TrackOverride ov,
            boolean hasLocalPatch,
            boolean hasLrclibPatch) {
        if (ov == null || ov.isEmpty()) return false;
        LrclibModels.OverrideMode eff =
                effectiveOverrideMode(ov.mode, ov.lrclibId, hasLocalPatch, hasLrclibPatch);
        if (eff != LrclibModels.OverrideMode.AUTO) return true;
        return ov.offsetMs != 0;
    }

    static boolean isStateFromEnabledProvider(
            LrclibModels.LyricsSource source,
            boolean localEnabled,
            boolean lrclibEnabled) {
        if (source == null) return true;
        if (source.isLocal() || source == LrclibModels.LyricsSource.LOADING_LOCAL) {
            return localEnabled;
        }
        if (source.isLrclib() || source == LrclibModels.LyricsSource.LOADING_LRCLIB) {
            return lrclibEnabled;
        }
        return true;
    }
}
