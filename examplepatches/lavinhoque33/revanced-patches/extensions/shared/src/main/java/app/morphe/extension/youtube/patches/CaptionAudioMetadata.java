/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0 or later.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.patches;

import androidx.annotation.Nullable;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.StringJoiner;

import app.morphe.extension.shared.utils.Logger;

/** Caption source metadata from the native video's catalogue, shared by all copies of a caption track. */
public final class CaptionAudioMetadata {
    /** Accessors for the native caption catalogue's audio groups. */
    public interface AudioGroup {
        String patch_getAudioId();
        int patch_getDefaultCaptionIndex();
    }

    /** Accessors for the catalogue's caption entries, before the player assigns them to requests. */
    public interface Caption {
        String patch_getCaptionLanguage();
        String patch_getCaptionUrl();
    }

    private static final int MAX_VIDEOS = 16;
    private static final LinkedHashMap<String, Origin> byVideo = new LinkedHashMap<>(MAX_VIDEOS, 0.75f, true);

    record Origin(@Nullable String language, int groupCount, int defaultCaptionIndex,
                  @Nullable String defaultCaptionLanguage, String reason, List<AudioGroup> groups) {
        String describe() {
            var ids = new StringJoiner(", ", "[", "]");
            for (AudioGroup group : groups) {
                String id = group.patch_getAudioId();
                ids.add(id.isEmpty() ? "(unnamed)" : id);
            }
            return "audioGroups=" + groupCount + " audioIds=" + ids + " defaultCaptionIndex=" + defaultCaptionIndex
                    + " defaultCaptionLanguage=" + defaultCaptionLanguage + " audioEvidence=" + reason;
        }
    }

    private CaptionAudioMetadata() {}

    /** Injection point: YouTube built the caption catalogue for this video. */
    public static void remember(String video, List<AudioGroup> groups, List<Caption> captions) {
        if (!AutoTranslateCaptionsPatch.isVideoId(video)) return;

        Origin origin = resolve(video, groups, captions);
        synchronized (byVideo) {
            byVideo.put(video, origin);
            if (byVideo.size() > MAX_VIDEOS) byVideo.remove(byVideo.keySet().iterator().next());
        }
        Logger.printDebug(() -> "Caption audio metadata video=" + video + " " + origin.describe()
                + " captionCount=" + captions.size() + " originalAudioLanguage=" + origin.language());
    }

    @Nullable
    static Origin forVideo(@Nullable String video) {
        if (video == null) return null;
        synchronized (byVideo) {
            return byVideo.get(video);
        }
    }

    private static Origin resolve(String video, List<AudioGroup> groups, List<Caption> captions) {
        final int groupCount = groups.size();
        if (groupCount == 0) return new Origin(null, 0, -1, null, "no-audio-groups", groups);

        String explicit = null;
        for (AudioGroup group : groups) {
            String id = group.patch_getAudioId();
            if (!id.endsWith(".4")) continue;

            String language = id.substring(0, id.length() - 2);
            if (!AutoTranslateCaptionsPatch.isKnownLanguageCode(language)) continue;
            if (explicit != null && !explicit.equalsIgnoreCase(language)) {
                return new Origin(null, groupCount, -1, null, "conflicting-originals", groups);
            }
            explicit = language;
        }
        if (groupCount != 1) {
            String reason = explicit == null ? "multiple-audio-groups" : "audio-id";
            return new Origin(explicit, groupCount, -1, null, reason, groups);
        }

        AudioGroup group = groups.get(0);
        int index = group.patch_getDefaultCaptionIndex();
        Caption defaultCaption = index >= 0 && index < captions.size() ? captions.get(index) : null;
        String defaultLanguage = defaultCaption == null ? null : defaultCaption.patch_getCaptionLanguage();
        if (explicit != null) return new Origin(explicit, 1, index, defaultLanguage, "audio-id", groups);
        if (!group.patch_getAudioId().isEmpty()) {
            return new Origin(null, 1, index, defaultLanguage, "named-audio-without-original-id", groups);
        }

        // The app may not mark a default track even though it lists the sole audio's captions.
        // Only automatic captions, not an uploaded translation, can identify the spoken language here.
        String automatic = automaticLanguage(video, defaultCaption);
        if (automatic != null) return new Origin(automatic, 1, index, defaultLanguage, "default-asr", groups);

        for (Caption caption : captions) {
            String language = automaticLanguage(video, caption);
            if (language == null) continue;
            if (automatic != null && !automatic.equalsIgnoreCase(language)) {
                return new Origin(null, 1, index, defaultLanguage, "ambiguous-asr", groups);
            }
            automatic = language;
        }
        String reason = automatic == null ? "no-asr" : "sole-asr-language";
        return new Origin(automatic, 1, index, defaultLanguage, reason, groups);
    }

    @Nullable
    private static String automaticLanguage(String video, @Nullable Caption caption) {
        if (caption == null) return null;
        var fields = AutoTranslateCaptionsPatch.captionParameters(caption.patch_getCaptionUrl());
        String language = caption.patch_getCaptionLanguage();
        return fields != null && video.equals(fields.get("v")) && "asr".equals(fields.get("kind"))
                && !fields.containsKey("tlang") && !"timing-optimized".equals(fields.get("variant"))
                && AutoTranslateCaptionsPatch.isKnownLanguageCode(language)
                && language.equalsIgnoreCase(fields.get("lang")) ? language : null;
    }
}
