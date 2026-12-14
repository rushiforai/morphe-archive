/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixSubtitleCleaner.java
// Java / Android API 26+ / Clean-room Native Subtitle CC/SDH Noise Filter & Xiaomi HyperOS Anti-Dim Guard

package app.zaxor.extension.netflix;

import android.view.View;

import app.zaxor.aurora.AuroraReflectCache;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * Addresses 2026 Play Store subtitle pain points directly on Netflix's native ExoPlayer
 * {@code SubtitleView.setCues(List)} pipeline:
 * <ul>
 *     <li><b>CC/SDH Noise Stripping:</b> Removes hearing-impaired cues like {@code [dramatic music]},
 *         {@code (sighs)}, {@code ♪ lyrics ♪}, and uppercase {@code MAN:} speaker prefixes while
 *         preserving real dialogue cleanly.</li>
 *     <li><b>HyperOS / HDR Subtitle Anti-Dim Guard:</b> Prevents subtitles from automatically dimming
 *         into unreadable dull gray after a few seconds on Xiaomi HyperOS / HDR displays.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class NetflixSubtitleCleaner {

    private static final Pattern BRACKET_TAG = Pattern.compile("\\[[^\\]]{1,80}\\]");
    private static final Pattern PAREN_SDH_TAG = Pattern.compile("\\((?:[^()]{1,64})\\)");
    private static final Pattern MUSIC_LINE = Pattern.compile("^[\\s\\-–—]*[♪♫]+.*[♪♫]+[\\s]*$");
    private static final Pattern MUSIC_SYMBOLS = Pattern.compile("[♪♫]+");
    private static final Pattern SPEAKER_PREFIX = Pattern.compile("^([\\-–—]\\s*)?[A-Z][A-Z0-9 '\\-]{1,22}:\\s*");
    private static final Pattern MULTI_SPACE = Pattern.compile("[ \\t]{2,}");

    private static volatile String configuredCueTextField = "";
    private static final ConcurrentHashMap<Class<?>, Field> CUE_TEXT_FIELD_CACHE = new ConcurrentHashMap<>();

    private NetflixSubtitleCleaner() {
    }

    public static void configureCueTextField(String fieldName) {
        if (fieldName != null && !fieldName.trim().isEmpty()) {
            configuredCueTextField = fieldName.trim();
            CUE_TEXT_FIELD_CACHE.clear();
        }
    }

    /**
     * Strips CC/SDH sound-effect annotations and speaker labels while preserving dialogue lines.
     * Returns an empty string when the cue contains exclusively non-dialogue SDH noise.
     */
    public static String stripSdhNoise(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        String normalized = raw.replace("\r\n", "\n").replace('\r', '\n');
        String[] lines = normalized.split("\n", -1);
        StringBuilder out = new StringBuilder(normalized.length());
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) continue;
            if (MUSIC_LINE.matcher(trimmed).matches()) continue;

            String cleaned = BRACKET_TAG.matcher(trimmed).replaceAll(" ");
            cleaned = stripSdhParentheses(cleaned);
            cleaned = MUSIC_SYMBOLS.matcher(cleaned).replaceAll(" ");
            cleaned = SPEAKER_PREFIX.matcher(cleaned).replaceFirst("$1");
            cleaned = MULTI_SPACE.matcher(cleaned).replaceAll(" ").trim();

            // Strip orphan dialogue dashes left after removing bracketed sound effects
            if ("-".equals(cleaned) || "–".equals(cleaned) || "—".equals(cleaned)
                    || ".".equals(cleaned) || ",".equals(cleaned) || ":".equals(cleaned)) {
                continue;
            }
            if (!cleaned.isEmpty()) {
                if (out.length() > 0) out.append('\n');
                out.append(cleaned);
            }
        }
        return out.toString();
    }

    private static String stripSdhParentheses(String line) {
        if (line.indexOf('(') < 0 || line.indexOf(')') < 0) {
            return line;
        }
        // Only strip parenthetical annotations that look like SDH cues (not years like "(1999)")
        java.util.regex.Matcher m = PAREN_SDH_TAG.matcher(line);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            String group = m.group();
            String inner = group.substring(1, group.length() - 1).trim();
            boolean digitsOnly = !inner.isEmpty();
            for (int i = 0; i < inner.length(); i++) {
                if (!Character.isDigit(inner.charAt(i))) {
                    digitsOnly = false;
                    break;
                }
            }
            if (digitsOnly) {
                m.appendReplacement(sb, java.util.regex.Matcher.quoteReplacement(group));
            } else {
                m.appendReplacement(sb, " ");
            }
        }
        m.appendTail(sb);
        return sb.toString();
    }

    /**
     * Hooked at entry of Netflix's ExoPlayer {@code SubtitleView.setCues(List)}.
     * Applies HyperOS Anti-Dim alpha lock and CC/SDH cue filtering safely without breaking layout.
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static List filterNativeCues(View subtitleView, List cues) {
        boolean customOn = NetflixSettings.isActive(NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE);
        boolean fixDim = customOn && NetflixSettings.isFixSubtitleHyperOsDim();
        boolean stripSdh = customOn && NetflixSettings.isStripSdhSubtitles();
        boolean captureTranscript = customOn && NetflixSettings.isCaptureSubtitleTranscript();
        boolean aiTranslate = NetflixSettings.isActive(NetflixPatchFeature.AI_SUB_TRANSLATOR);
        boolean studyPause = NetflixSettings.isActive(NetflixPatchFeature.STUDY_AUTO_PAUSE);
        boolean wordLookup = NetflixSettings.isActive(NetflixPatchFeature.INLINE_WORD_LOOKUP);

        if (fixDim && subtitleView != null) {
            try {
                if (subtitleView.getAlpha() < 0.99f) {
                    subtitleView.setAlpha(1.0f);
                }
            } catch (Throwable ignored) {
            }
        }

        if (cues == null || cues.isEmpty()) {
            if (captureTranscript) {
                NetflixSubtitleTranscript.onNativeCuesCleared(NetflixPlayerToolbox.getCurrentPosMs());
            }
            if (studyPause || wordLookup) {
                NetflixAiSubTranslator.recordActiveCue("");
            }
            return cues;
        }

        if (!stripSdh && !captureTranscript && !aiTranslate && !studyPause && !wordLookup) {
            return cues;
        }

        try {
            ArrayList filtered = stripSdh ? new ArrayList(cues.size()) : null;
            StringBuilder transcriptBuf = (captureTranscript || studyPause || wordLookup) ? new StringBuilder() : null;
            boolean modified = false;
            for (Object cue : cues) {
                if (cue == null) continue;
                Field textField = resolveCueTextField(cue.getClass());
                if (textField == null) {
                    if (filtered != null) filtered.add(cue);
                    continue;
                }
                Object rawVal = textField.get(cue);
                if (!(rawVal instanceof CharSequence)) {
                    if (filtered != null) filtered.add(cue);
                    continue;
                }
                String orig = rawVal.toString();
                String effective = orig;
                if (stripSdh) {
                    String cleaned = stripSdhNoise(orig);
                    if (cleaned.isEmpty()) {
                        modified = true;
                        continue;
                    }
                    if (!cleaned.equals(orig)) {
                        textField.set(cue, cleaned);
                        modified = true;
                    }
                    effective = cleaned;
                }
                if (aiTranslate && !effective.trim().isEmpty()) {
                    String translated = NetflixAiSubTranslator.translateIfCachedOrPrefetch(effective);
                    if (!translated.equals(effective)) {
                        textField.set(cue, translated);
                        modified = true;
                        effective = translated;
                    }
                }
                if (transcriptBuf != null && !effective.trim().isEmpty()) {
                    if (transcriptBuf.length() > 0) transcriptBuf.append('\n');
                    transcriptBuf.append(effective.trim());
                }
                if (filtered != null) {
                    filtered.add(cue);
                }
            }
            if (transcriptBuf != null && transcriptBuf.length() > 0) {
                String activeText = transcriptBuf.toString();
                if (captureTranscript) {
                    NetflixSubtitleTranscript.recordNativeCue(
                            NetflixPlayerToolbox.getCurrentPosMs(), activeText);
                }
                if (studyPause || wordLookup) {
                    NetflixAiSubTranslator.recordActiveCue(activeText);
                }
            } else {
                if (captureTranscript) {
                    NetflixSubtitleTranscript.onNativeCuesCleared(NetflixPlayerToolbox.getCurrentPosMs());
                }
                if (studyPause || wordLookup) {
                    NetflixAiSubTranslator.recordActiveCue("");
                }
            }
            return (filtered != null && modified) ? filtered : cues;
        } catch (Throwable t) {
            NetflixLogger.warn("filterNativeCues skipped: " + t.getMessage());
            return cues;
        }
    }

    private static Field resolveCueTextField(Class<?> cls) {
        if (cls == null) return null;
        Field cached = CUE_TEXT_FIELD_CACHE.get(cls);
        if (cached != null) return cached;
        String wanted = configuredCueTextField;
        if (wanted == null || wanted.isEmpty()) {
            wanted = NetflixSettings.getCueTextFieldName();
            if (wanted != null && !wanted.isEmpty()) {
                configuredCueTextField = wanted;
            }
        }
        if (wanted != null && !wanted.isEmpty()) {
            Field f = findFieldInHierarchy(cls, wanted, CharSequence.class);
            if (f != null) {
                CUE_TEXT_FIELD_CACHE.put(cls, f);
                return f;
            }
        }
        // Fallback structural lookup: first non-static CharSequence field on Cue class
        Class<?> cur = cls;
        while (cur != null && cur != Object.class) {
            for (Field f : cur.getDeclaredFields()) {
                if (!java.lang.reflect.Modifier.isStatic(f.getModifiers())
                        && f.getType() == CharSequence.class) {
                    try {
                        f.setAccessible(true);
                        CUE_TEXT_FIELD_CACHE.put(cls, f);
                        return f;
                    } catch (Throwable ignored) {
                    }
                }
            }
            cur = cur.getSuperclass();
        }
        return null;
    }

    private static Field findFieldInHierarchy(Class<?> cls, String name, Class<?> expectedType) {
        Field f = AuroraReflectCache.findField(cls, name);
        if (f != null && (expectedType == null || expectedType.isAssignableFrom(f.getType()))) {
            return f;
        }
        return null;
    }

    static void resetForTest() {
        configuredCueTextField = "";
        CUE_TEXT_FIELD_CACHE.clear();
    }
}
