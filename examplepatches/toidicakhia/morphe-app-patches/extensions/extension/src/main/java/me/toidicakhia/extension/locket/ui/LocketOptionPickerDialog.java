/*
 * Copyright (C) 2026 toidicakhia
 * Copyright (C) 2026 RyuuseiAkira
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Java / Android API 27+ / Locket-styled bottom-sheet picker for presets, numeric values, emojis, zoom stops & folders

package me.toidicakhia.extension.locket.ui;

import me.toidicakhia.extension.locket.LocketStrings;

import android.app.Activity;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.text.BreakIterator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Compact Locket-styled modal sheet offering one-tap presets, validated custom input (numeric,
 * emoji, zoom stops, or gallery folder path), per-option reset, gesture-bar/IME inset clearance,
 * and swipe-to-dismiss.
 */
public final class LocketOptionPickerDialog extends LocketBaseSheetDialog {

    public static final int MIN_ZOOM_STOPS = 2;
    public static final int MAX_ZOOM_STOPS = 8;
    public static final double MIN_ZOOM = 0.5d;
    public static final double MAX_ZOOM = 10.0d;
    public static final int MIN_EMOJIS = 1;
    public static final int MAX_EMOJIS = 20;
    public static final int MAX_SINGLE_EMOJI_CHARS = 16;
    private static final int MAX_FOLDER_SEGMENT_LEN = 48;
    private static final int MAX_FOLDER_BASE_SEGMENTS = 5;

    public enum InputKind {
        PRESET_ONLY,
        NUMERIC,
        EMOJI_TEXT,
        ZOOM_STOPS,
        FOLDER_PATH
    }

    public interface ValueConsumer {
        void onSave(String rawValue);
    }

    public interface InputValidator {
        /** Return {@code null} when valid, or an inline error message to keep the dialog open. */
        String validate(String rawValue);
    }

    public static final class Preset {
        public final String label;
        public final String value;
        public final String description;

        public Preset(String label, String value) {
            this(label, value, null);
        }

        public Preset(String label, String value, String description) {
            this.label = label != null ? label : "";
            this.value = value != null ? value : "";
            this.description = description;
        }
    }

    public static final class Spec {
        public final String title;
        public final String subtitle;
        public final InputKind kind;
        public final String currentValue;
        public final String defaultValue;
        public final int minValue;
        public final int maxValue;
        public final String unit;
        public final String hint;
        public final List<Preset> presets;
        public final InputValidator validator;
        public final ValueConsumer onSave;
        public final Runnable onReset;

        private Spec(Builder b) {
            this.title = b.title != null ? b.title : "";
            this.subtitle = b.subtitle != null ? b.subtitle : "";
            this.kind = b.kind != null ? b.kind : InputKind.PRESET_ONLY;
            this.currentValue = b.currentValue != null ? b.currentValue : "";
            this.defaultValue = b.defaultValue;
            this.minValue = b.minValue;
            this.maxValue = b.maxValue;
            this.unit = b.unit != null ? b.unit : "";
            this.hint = b.hint;
            this.presets = Collections.unmodifiableList(new ArrayList<>(b.presets));
            this.validator = b.validator;
            this.onSave = b.onSave;
            this.onReset = b.onReset;
        }

        public boolean isModified() {
            return defaultValue != null && !defaultValue.equals(currentValue);
        }

        public static final class Builder {
            private final String title;
            private String subtitle = "";
            private InputKind kind = InputKind.PRESET_ONLY;
            private String currentValue = "";
            private String defaultValue;
            private int minValue;
            private int maxValue;
            private String unit = "";
            private String hint;
            private final List<Preset> presets = new ArrayList<>();
            private InputValidator validator;
            private ValueConsumer onSave;
            private Runnable onReset;

            public Builder(String title) {
                this.title = title;
            }

            public Builder subtitle(String subtitle) {
                this.subtitle = subtitle;
                return this;
            }

            public Builder kind(InputKind kind) {
                this.kind = kind;
                return this;
            }

            public Builder currentValue(String currentValue) {
                this.currentValue = currentValue;
                return this;
            }

            public Builder defaultValue(String defaultValue) {
                this.defaultValue = defaultValue;
                return this;
            }

            public Builder range(int minValue, int maxValue) {
                this.minValue = minValue;
                this.maxValue = maxValue;
                return this;
            }

            public Builder unit(String unit) {
                this.unit = unit;
                return this;
            }

            public Builder hint(String hint) {
                this.hint = hint;
                return this;
            }

            public Builder addPreset(String label, String value) {
                this.presets.add(new Preset(label, value));
                return this;
            }

            public Builder addPreset(String label, String value, String description) {
                this.presets.add(new Preset(label, value, description));
                return this;
            }

            public Builder presets(List<Preset> list) {
                this.presets.clear();
                if (list != null) {
                    this.presets.addAll(list);
                }
                return this;
            }

            public Builder validator(InputValidator validator) {
                this.validator = validator;
                return this;
            }

            public Builder onSave(ValueConsumer onSave) {
                this.onSave = onSave;
                return this;
            }

            public Builder onReset(Runnable onReset) {
                this.onReset = onReset;
                return this;
            }

            public Spec build() {
                return new Spec(this);
            }
        }
    }

    private final Spec spec;
    private final Runnable onValueSaved;

    public LocketOptionPickerDialog(Activity activity, LocketTheme theme, Spec spec, Runnable onValueSaved) {
        super(activity, theme);
        this.spec = spec;
        this.onValueSaved = onValueSaved;
        buildUi(activity);
    }

    // ------------------------------------------------------------------
    // Pure-Java validators, parsers & formatters
    // ------------------------------------------------------------------

    /** Carries both the English contract message and its explicit translation ID. */
    private static final class ValidationFailure extends IllegalArgumentException {
        final String id;
        final Object[] args;

        ValidationFailure(String english, String id, Object... args) {
            super(english);
            this.id = id;
            this.args = args;
        }

        String localized() {
            return LocketStrings.t(id, args);
        }
    }

    /** Returns {@code null} when {@code raw} is a valid integer in {@code [minValue, maxValue]}. */
    public static String validateNumeric(String raw, int minValue, int maxValue) {
        if (raw == null || raw.trim().isEmpty()) {
            return "Enter a number between " + minValue + " and " + maxValue + ".";
        }
        try {
            int val = Integer.parseInt(raw.trim());
            if (val < minValue || val > maxValue) {
                return "Must be between " + minValue + " and " + maxValue + ".";
            }
            return null;
        } catch (NumberFormatException ex) {
            return "Enter a valid whole number.";
        }
    }

    /** Localized variant of {@link #validateNumeric} used by the picker UI. */
    public static String validateNumericLocalized(String raw, int minValue, int maxValue) {
        if (raw == null || raw.trim().isEmpty()) {
            return LocketStrings.t("locket.enter_a_number_between_d_and_d", minValue, maxValue);
        }
        try {
            int val = Integer.parseInt(raw.trim());
            if (val < minValue || val > maxValue) {
                return LocketStrings.t("locket.must_be_between_d_and_d", minValue, maxValue);
            }
            return null;
        } catch (NumberFormatException ex) {
            return LocketStrings.t("locket.enter_a_valid_whole_number");
        }
    }

    /**
     * Parses {@code raw} into a sorted, deduplicated list of 1-decimal-rounded zoom stops.
     * Throws {@link IllegalArgumentException} on empty, malformed, out-of-range, or too few/many stops.
     */
    public static List<Double> parseZoomStops(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new ValidationFailure(
                    "Enter at least " + MIN_ZOOM_STOPS + " zoom stops (e.g. 0.5, 1, 3).",
                    "locket.enter_at_least_d_zoom_stops_e_g_0_5_1_3", MIN_ZOOM_STOPS);
        }
        String cleaned = raw.replace('\u00D7', ' ')
                .replace('x', ' ')
                .replace('X', ' ')
                .replace('\u00B7', ' ')
                .replace(',', ' ')
                .replace(';', ' ')
                .replace('|', ' ')
                .replace('[', ' ')
                .replace(']', ' ')
                .trim();
        if (cleaned.isEmpty()) {
            throw new ValidationFailure(
                    "Enter at least " + MIN_ZOOM_STOPS + " zoom stops (e.g. 0.5, 1, 3).",
                    "locket.enter_at_least_d_zoom_stops_e_g_0_5_1_3", MIN_ZOOM_STOPS);
        }
        String[] tokens = cleaned.split("\\s+");
        List<Double> parsed = new ArrayList<>(tokens.length);
        for (String tok : tokens) {
            if (tok.isEmpty()) {
                continue;
            }
            double v;
            try {
                v = Double.parseDouble(tok);
            } catch (NumberFormatException ex) {
                throw new ValidationFailure(
                        "Invalid zoom value '" + tok + "'. Use numbers like 0.5, 1, 3.",
                        "locket.invalid_zoom_value_s_use_numbers_like_0_5_1_3", tok);
            }
            if (Double.isNaN(v) || Double.isInfinite(v) || v < MIN_ZOOM || v > MAX_ZOOM) {
                throw new ValidationFailure(
                        "Zoom values must be between " + formatZoomNumber(MIN_ZOOM)
                                + "\u00D7 and " + formatZoomNumber(MAX_ZOOM) + "\u00D7.",
                        "locket.zoom_values_must_be_between_s_and_s",
                        formatZoomNumber(MIN_ZOOM), formatZoomNumber(MAX_ZOOM));
            }
            double rounded = Math.round(v * 10.0d) / 10.0d;
            if (!containsApprox(parsed, rounded)) {
                parsed.add(Double.valueOf(rounded));
            }
        }
        Collections.sort(parsed);
        if (parsed.size() < MIN_ZOOM_STOPS) {
            throw new ValidationFailure(
                    "Enter at least " + MIN_ZOOM_STOPS + " distinct zoom stops (e.g. 0.5, 1, 3).",
                    "locket.enter_at_least_d_distinct_zoom_stops_e_g_0_5_1_3", MIN_ZOOM_STOPS);
        }
        if (parsed.size() > MAX_ZOOM_STOPS) {
            throw new ValidationFailure(
                    "At most " + MAX_ZOOM_STOPS + " zoom stops are allowed.",
                    "locket.at_most_d_zoom_stops_are_allowed", MAX_ZOOM_STOPS);
        }
        return parsed;
    }

    /** Returns {@code null} when {@code raw} is valid, or an inline validation message otherwise. */
    public static String validateZoomStops(String raw) {
        try {
            parseZoomStops(raw);
            return null;
        } catch (IllegalArgumentException ex) {
            return ex.getMessage();
        }
    }

    /** Localized variant of {@link #validateZoomStops} used by the picker UI. */
    public static String validateZoomStopsLocalized(String raw) {
        try {
            parseZoomStops(raw);
            return null;
        } catch (ValidationFailure ex) {
            return ex.localized();
        } catch (IllegalArgumentException ex) {
            return ex.getMessage();
        }
    }

    /** Formats stops for compact Settings chips & summary strips: {@code "0.5× · 1× · 3×"}. */
    public static String formatZoomStopsDisplay(String raw) {
        List<Double> stops = parseZoomStops(raw);
        StringBuilder sb = new StringBuilder(stops.size() * 6);
        for (int i = 0; i < stops.size(); i++) {
            if (i > 0) {
                sb.append(" \u00B7 ");
            }
            sb.append(formatZoomNumber(stops.get(i).doubleValue())).append('\u00D7');
        }
        return sb.toString();
    }

    /** Formats stops into canonical comma-separated editable form: {@code "0.5, 1, 3"}. */
    public static String formatZoomStopsEditable(String raw) {
        List<Double> stops = parseZoomStops(raw);
        StringBuilder sb = new StringBuilder(stops.size() * 5);
        for (int i = 0; i < stops.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(formatZoomNumber(stops.get(i).doubleValue()));
        }
        return sb.toString();
    }

    /** Parses {@code raw} into {@code minCount..maxCount} grapheme-cluster emoji tokens. */
    public static List<String> parseEmojis(String raw, int minCount, int maxCount) {
        int effMin = Math.max(MIN_EMOJIS, minCount);
        int effMax = Math.max(effMin, Math.min(MAX_EMOJIS, maxCount));
        if (raw == null || raw.trim().isEmpty()) {
            boolean single = effMax == 1;
            throw new ValidationFailure(
                    single ? "Reaction emoji must not be empty." : "Quick-reaction emojis must not be empty.",
                    single ? "locket.reaction_emoji_must_not_be_empty" : "locket.quick_reaction_emojis_must_not_be_empty");
        }
        String[] chunks = raw.trim().split("[\\s,|]+");
        List<String> result = new ArrayList<>();
        for (String chunk : chunks) {
            if (chunk.isEmpty()) {
                continue;
            }
            List<String> clusters = splitGraphemeClusters(chunk);
            for (String cluster : clusters) {
                if (!cluster.isEmpty()) {
                    result.add(cluster);
                }
            }
        }
        if (result.size() < effMin || result.size() > effMax) {
            if (effMin == 1 && effMax == 1) {
                throw new ValidationFailure(
                        "Enter exactly 1 emoji (got " + result.size() + ").",
                        "locket.enter_exactly_1_emoji_got_d", result.size());
            }
            throw new ValidationFailure(
                    "Enter between " + effMin + " and " + effMax + " emojis (got " + result.size() + ").",
                    "locket.enter_between_d_and_d_emojis_got_d", effMin, effMax, result.size());
        }
        if (effMax == 1 && result.get(0).length() > MAX_SINGLE_EMOJI_CHARS) {
            throw new ValidationFailure(
                    "Emoji must be at most " + MAX_SINGLE_EMOJI_CHARS + " characters.",
                    "locket.emoji_must_be_at_most_d_characters", MAX_SINGLE_EMOJI_CHARS);
        }
        return result;
    }

    /** Returns {@code null} if {@code raw} is valid within {@code minCount..maxCount}, or an error. */
    public static String validateEmojis(String raw, int minCount, int maxCount) {
        try {
            parseEmojis(raw, minCount, maxCount);
            return null;
        } catch (IllegalArgumentException ex) {
            return ex.getMessage();
        }
    }

    /** Localized variant of {@link #validateEmojis} used by the picker UI. */
    public static String validateEmojisLocalized(String raw, int minCount, int maxCount) {
        try {
            parseEmojis(raw, minCount, maxCount);
            return null;
        } catch (ValidationFailure ex) {
            return ex.localized();
        } catch (IllegalArgumentException ex) {
            return ex.getMessage();
        }
    }

    /** Formats emojis as a space-separated display string. */
    public static String formatEmojisDisplay(String raw, int minCount, int maxCount) {
        List<String> tokens = parseEmojis(raw, minCount, maxCount);
        StringBuilder sb = new StringBuilder(tokens.size() * 4);
        for (int i = 0; i < tokens.size(); i++) {
            if (i > 0) {
                sb.append(' ');
            }
            sb.append(tokens.get(i));
        }
        return sb.toString();
    }

    /**
     * Normalizes a user-supplied MediaStore gallery folder path rooted under {@code Pictures},
     * {@code DCIM}, or {@code Movies}. Bare relative paths (e.g. {@code "Locket/VIP"}) are rooted
     * under {@code Pictures/}, bare roots ({@code "Pictures"}, {@code "DCIM"}, {@code "Movies"})
     * normalize to {@code "<Root>/Locket"}, and base paths are capped at 5 segments so appending
     * a friend subfolder never exceeds MediaStore limits.
     * Throws {@link IllegalArgumentException} on empty, traversal ({@code ..}/{@code .}), or illegal characters.
     */
    public static String normalizeFolderPath(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new ValidationFailure(
                    "Enter a folder path (e.g. Pictures/Locket, DCIM/Locket, or Movies/Locket).",
                    "locket.enter_a_folder_path_e_g_pictures_locket_dcim_locket_or_movie");
        }
        String unified = raw.trim().replace('\\', '/');
        while (unified.startsWith("/")) {
            unified = unified.substring(1);
        }
        while (unified.endsWith("/")) {
            unified = unified.substring(0, unified.length() - 1);
        }
        if (unified.isEmpty()) {
            throw new ValidationFailure(
                    "Enter a folder path (e.g. Pictures/Locket, DCIM/Locket, or Movies/Locket).",
                    "locket.enter_a_folder_path_e_g_pictures_locket_dcim_locket_or_movie");
        }
        String[] rawSegments = unified.split("/");
        List<String> segments = new ArrayList<>(rawSegments.length);
        for (String seg : rawSegments) {
            String trimmed = seg.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            if (".".equals(trimmed) || "..".equals(trimmed) || trimmed.contains("..")) {
                throw new ValidationFailure(
                        "Path traversal segments ('.' or '..') are not allowed.",
                        "locket.path_traversal_segments_or_are_not_allowed");
            }
            if (trimmed.length() > MAX_FOLDER_SEGMENT_LEN) {
                throw new ValidationFailure(
                        "Folder names must be at most " + MAX_FOLDER_SEGMENT_LEN + " characters.",
                        "locket.folder_names_must_be_at_most_d_characters", MAX_FOLDER_SEGMENT_LEN);
            }
            if (hasIllegalFolderChar(trimmed)) {
                throw new ValidationFailure(
                        "Folder names cannot contain : * ? \" < > | or control characters.",
                        "locket.folder_names_cannot_contain_or_control_characters");
            }
            segments.add(trimmed);
        }
        if (segments.isEmpty()) {
            throw new ValidationFailure(
                    "Enter a folder path (e.g. Pictures/Locket, DCIM/Locket, or Movies/Locket).",
                    "locket.enter_a_folder_path_e_g_pictures_locket_dcim_locket_or_movie");
        }
        String firstLower = segments.get(0).toLowerCase(Locale.US);
        if ("pictures".equals(firstLower)) {
            segments.set(0, "Pictures");
        } else if ("dcim".equals(firstLower)) {
            segments.set(0, "DCIM");
        } else if ("movies".equals(firstLower)) {
            segments.set(0, "Movies");
        } else {
            segments.add(0, "Pictures");
        }
        if (segments.size() == 1) {
            segments.add("Locket");
        }
        if (segments.size() > MAX_FOLDER_BASE_SEGMENTS) {
            throw new ValidationFailure(
                    "Folder path can have at most " + MAX_FOLDER_BASE_SEGMENTS + " segments.",
                    "locket.folder_path_can_have_at_most_d_segments", MAX_FOLDER_BASE_SEGMENTS);
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < segments.size(); i++) {
            if (i > 0) {
                sb.append('/');
            }
            sb.append(segments.get(i));
        }
        return sb.toString();
    }

    /** Returns {@code null} when {@code raw} is a valid gallery folder path, or an error message. */
    public static String validateFolderPath(String raw) {
        try {
            normalizeFolderPath(raw);
            return null;
        } catch (IllegalArgumentException ex) {
            return ex.getMessage();
        }
    }

    /** Localized variant of {@link #validateFolderPath} used by the picker UI. */
    public static String validateFolderPathLocalized(String raw) {
        try {
            normalizeFolderPath(raw);
            return null;
        } catch (ValidationFailure ex) {
            return ex.localized();
        } catch (IllegalArgumentException ex) {
            return ex.getMessage();
        }
    }

    private static boolean hasIllegalFolderChar(String segment) {
        for (int i = 0; i < segment.length(); i++) {
            char c = segment.charAt(i);
            if (c < 0x20 || c == 0x7F || c == ':' || c == '*' || c == '?' || c == '"' || c == '<' || c == '>'
                    || c == '|') {
                return true;
            }
        }
        return false;
    }

    private static String formatZoomNumber(double value) {
        long asLong = Math.round(value);
        if (Math.abs(value - asLong) < 0.0001d) {
            return Long.toString(asLong);
        }
        return String.format(Locale.US, "%.1f", value);
    }

    private static boolean containsApprox(List<Double> list, double candidate) {
        for (Double existing : list) {
            if (Math.abs(existing.doubleValue() - candidate) < 0.0001d) {
                return true;
            }
        }
        return false;
    }

    private static List<String> splitGraphemeClusters(String text) {
        BreakIterator iter = BreakIterator.getCharacterInstance(Locale.ROOT);
        iter.setText(text);
        List<String> rawClusters = new ArrayList<>();
        int start = iter.first();
        int end = iter.next();
        while (end != BreakIterator.DONE) {
            String sub = text.substring(start, end).trim();
            if (!sub.isEmpty()) {
                rawClusters.add(sub);
            }
            start = end;
            end = iter.next();
        }
        List<String> merged = new ArrayList<>(rawClusters.size());
        for (String cluster : rawClusters) {
            int firstCp = Character.codePointAt(cluster, 0);
            boolean prevEndsZwj = !merged.isEmpty()
                    && Character.codePointBefore(merged.get(merged.size() - 1), merged.get(merged.size() - 1).length())
                            == 0x200D;
            boolean isContinuation = firstCp == 0x200D
                    || (firstCp >= 0xFE0E && firstCp <= 0xFE0F)
                    || firstCp == 0x20E3
                    || (firstCp >= 0x1F3FB && firstCp <= 0x1F3FF);
            if (!merged.isEmpty() && (prevEndsZwj || isContinuation)) {
                int lastIdx = merged.size() - 1;
                merged.set(lastIdx, merged.get(lastIdx) + cluster);
            } else {
                merged.add(cluster);
            }
        }
        return merged;
    }

    // ------------------------------------------------------------------
    // Sheet UI
    // ------------------------------------------------------------------

    @Override
    protected int getTopInsetGapPx() {
        return theme.dp(48);
    }

    @Override
    protected boolean includeImeInsets() {
        return spec != null && spec.kind != InputKind.PRESET_ONLY;
    }

    private void buildUi(Activity host) {
        FrameLayout backdrop = new FrameLayout(host);
        backdrop.setLayoutParams(
                new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        backdrop.setOnClickListener(v -> dismiss());
        this.backdropView = backdrop;

        LinearLayout sheet = new LinearLayout(host);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setClickable(true);
        sheet.setBackground(theme.buildSheetBackground());
        FrameLayout.LayoutParams sheetLp =
                new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sheetLp.gravity = Gravity.BOTTOM;
        sheetLp.topMargin = theme.dp(72);
        sheet.setLayoutParams(sheetLp);
        this.sheetContainer = sheet;

        LinearLayout dragHandle = new LinearLayout(host);
        dragHandle.setOrientation(LinearLayout.VERTICAL);
        dragHandle.addView(ui.buildGrabber());
        dragHandle.addView(buildHeader(host));
        attachSwipeToDismiss(dragHandle);
        sheet.addView(dragHandle);

        ScrollView scroll = new ScrollView(host);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        scroll.setVerticalScrollBarEnabled(false);

        LinearLayout body = new LinearLayout(host);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(theme.dp(16), theme.dp(4), theme.dp(16), theme.dp(24));

        boolean matchedPreset = false;
        if (!spec.presets.isEmpty()) {
            LinearLayout presetCard = ui.buildCard();
            for (Preset preset : spec.presets) {
                boolean selected = preset.value.equals(spec.currentValue);
                if (selected) {
                    matchedPreset = true;
                }
                addPresetRow(host, presetCard, preset, selected);
            }
            ui.addSection(body, LocketStrings.t("locket.presets"), presetCard);
        }

        if (spec.kind != InputKind.PRESET_ONLY) {
            LinearLayout customCard = ui.buildCard();
            customCard.setPadding(theme.dp(14), theme.dp(14), theme.dp(14), theme.dp(14));
            String activeSuffix = (matchedPreset || spec.currentValue.isEmpty())
                    ? ""
                    : " · " + LocketStrings.t("locket.active");
            switch (spec.kind) {
                case NUMERIC:
                    buildCustomNumberSection(host, customCard);
                    String rangeLabel = spec.minValue + "\u2013" + spec.maxValue
                            + (spec.unit.isEmpty() ? "" : " " + spec.unit);
                    ui.addSection(
                            body,
                            LocketStrings.t("locket.custom_s", rangeLabel) + activeSuffix,
                            customCard);
                    break;
                case ZOOM_STOPS:
                    buildCustomZoomStopsSection(host, customCard);
                    ui.addSection(body, LocketStrings.t("locket.custom_stops_28") + activeSuffix, customCard);
                    break;
                case EMOJI_TEXT:
                    buildCustomEmojiSection(host, customCard);
                    String emojiTitle = spec.maxValue == 1
                            ? LocketStrings.t("locket.custom_emoji")
                            : LocketStrings.t("locket.custom_emojis_d_d", Math.max(MIN_EMOJIS, spec.minValue),
                                    Math.min(MAX_EMOJIS, Math.max(1, spec.maxValue)));
                    ui.addSection(body, emojiTitle + activeSuffix, customCard);
                    break;
                case FOLDER_PATH:
                    buildCustomFolderSection(host, customCard);
                    ui.addSection(body, LocketStrings.t("locket.custom_folder") + activeSuffix, customCard);
                    break;
                default:
                    break;
            }
        }

        scroll.addView(body);
        sheet.addView(scroll);
        backdrop.addView(sheet);
        setContentView(backdrop);
    }

    private View buildHeader(Activity host) {
        LinearLayout header = new LinearLayout(host);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(theme.dp(20), theme.dp(8), theme.dp(16), theme.dp(10));

        LinearLayout titles = new LinearLayout(host);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        titles.setPadding(0, 0, theme.dp(10), 0);

        TextView title = new TextView(host);
        title.setText(LocketStrings.t(spec.title));
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        title.setTypeface(theme.fontBold);
        titles.addView(title);

        if (!spec.subtitle.isEmpty()) {
            TextView subtitle = new TextView(host);
            subtitle.setText(LocketStrings.t(spec.subtitle));
            subtitle.setTextColor(LocketTheme.COLOR_WHITE_60);
            subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            subtitle.setTypeface(theme.fontMedium);
            subtitle.setPadding(0, theme.dp(2), 0, 0);
            titles.addView(subtitle);
        }

        header.addView(titles);

        if (spec.isModified() && (spec.onReset != null || spec.onSave != null)) {
            TextView resetBtn = new TextView(host);
            resetBtn.setText(LocketStrings.t("locket.reset"));
            resetBtn.setContentDescription(LocketStrings.t("locket.reset_option_to_default"));
            resetBtn.setGravity(Gravity.CENTER);
            resetBtn.setMinimumHeight(theme.dp(48));
            resetBtn.setTextColor(LocketTheme.COLOR_GOLD_LIGHT);
            resetBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            resetBtn.setTypeface(theme.fontBold);
            resetBtn.setPadding(theme.dp(12), theme.dp(8), theme.dp(12), theme.dp(8));
            resetBtn.setBackground(theme.buildValueChipBackground());
            LinearLayout.LayoutParams resetLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            resetLp.rightMargin = theme.dp(4);
            resetBtn.setLayoutParams(resetLp);
            resetBtn.setOnClickListener(v -> {
                if (spec.onReset != null) {
                    spec.onReset.run();
                } else if (spec.onSave != null && spec.defaultValue != null) {
                    spec.onSave.onSave(spec.defaultValue);
                }
                notifySavedAndDismiss();
            });
            header.addView(resetBtn);
        }

        View closeBtn = ui.buildCloseButton("locket.close", this::dismiss);
        header.addView(closeBtn);
        return header;
    }

    private void addPresetRow(Activity host, LinearLayout card, Preset preset, boolean selected) {
        addPickerDivider(host, card);

        LinearLayout row = new LinearLayout(host);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(theme.dp(48));
        String displayLabel = LocketStrings.t(preset.label);
        String displayDesc = LocketStrings.t(preset.description);
        String contentDesc = displayLabel + (selected ? ", " + LocketStrings.t("locket.selected") : "");
        if (preset.description != null && !preset.description.isEmpty()) {
            contentDesc = contentDesc + ". " + displayDesc;
        }
        row.setContentDescription(contentDesc);
        row.setPadding(theme.dp(16), theme.dp(13), theme.dp(16), theme.dp(13));
        row.setBackground(theme.buildRowRipple());
        row.setOnClickListener(v -> {
            if (spec.onSave != null) {
                spec.onSave.onSave(preset.value);
            }
            notifySavedAndDismiss();
        });

        LinearLayout textCol = new LinearLayout(host);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        textCol.setPadding(0, 0, theme.dp(10), 0);

        TextView label = new TextView(host);
        label.setText(displayLabel);
        label.setTextColor(selected ? LocketTheme.COLOR_GOLD : LocketTheme.COLOR_WHITE);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        label.setTypeface(selected ? theme.fontBold : theme.fontSemibold);
        textCol.addView(label);

        if (preset.description != null && !preset.description.isEmpty()) {
            TextView desc = new TextView(host);
            desc.setText(displayDesc);
            desc.setTextColor(LocketTheme.COLOR_WHITE_60);
            desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            desc.setTypeface(theme.fontMedium);
            desc.setPadding(0, theme.dp(2), 0, 0);
            textCol.addView(desc);
        }

        row.addView(textCol);

        if (selected) {
            row.addView(buildSelectionIndicator());
        }

        card.addView(row);
    }

    private View buildSelectionIndicator() {
        ImageView checkIcon = ui.buildTintedIcon("ic_checkmark", LocketTheme.COLOR_GOLD, theme.dp(18));
        if (checkIcon != null) {
            return checkIcon;
        }
        return ui.buildPill(LocketStrings.t("locket.active"), LocketTheme.COLOR_GOLD_TINT, LocketTheme.COLOR_GOLD);
    }

    private void addPickerDivider(Activity host, LinearLayout card) {
        if (card.getChildCount() == 0) {
            return;
        }
        View divider = new View(host);
        divider.setBackgroundColor(LocketTheme.COLOR_WHITE_08);
        LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
        divLp.leftMargin = theme.dp(16);
        divLp.rightMargin = theme.dp(16);
        divider.setLayoutParams(divLp);
        card.addView(divider);
    }

    private void buildCustomNumberSection(Activity host, LinearLayout container) {
        int numberInputType = spec.minValue < 0
                ? (InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_SIGNED)
                : InputType.TYPE_CLASS_NUMBER;
        String defaultHint = spec.minValue + "\u2013" + spec.maxValue + (spec.unit.isEmpty() ? "" : " " + spec.unit);
        // A numeric picker can include presets outside its custom input range.
        String initialText = validateNumeric(spec.currentValue, spec.minValue, spec.maxValue) == null
                ? spec.currentValue : "";
        buildValidatedInputSection(host, container, initialText, spec.hint != null ? spec.hint : defaultHint,
                numberInputType, raw -> validateNumericLocalized(raw, spec.minValue, spec.maxValue), raw -> raw.trim());
    }

    private void buildCustomEmojiSection(Activity host, LinearLayout container) {
        String defaultHint = spec.maxValue == 1
                ? LocketStrings.t("locket.e_g")
                : LocketStrings.t("locket.e_g_2");
        final int minC = Math.max(MIN_EMOJIS, spec.minValue);
        final int maxC = spec.maxValue > 0 ? Math.min(MAX_EMOJIS, spec.maxValue) : MAX_EMOJIS;
        buildValidatedInputSection(host, container, spec.currentValue, spec.hint != null ? spec.hint : defaultHint,
                InputType.TYPE_CLASS_TEXT,
                raw -> validateEmojisLocalized(raw, minC, maxC), raw -> formatEmojisDisplay(raw, minC, maxC));
    }

    private void buildCustomZoomStopsSection(Activity host, LinearLayout container) {
        buildValidatedInputSection(host, container, spec.currentValue,
                spec.hint != null ? spec.hint : LocketStrings.t("locket.e_g_0_5_1_3_or_0_5_1_2_3"),
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS,
                LocketOptionPickerDialog::validateZoomStopsLocalized, LocketOptionPickerDialog::formatZoomStopsEditable);
    }

    private void buildCustomFolderSection(Activity host, LinearLayout container) {
        buildValidatedInputSection(host, container, spec.currentValue,
                spec.hint != null ? spec.hint
                        : LocketStrings.t("locket.e_g_pictures_image_dcim_locket_or_movies_locket"),
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS,
                LocketOptionPickerDialog::validateFolderPathLocalized, LocketOptionPickerDialog::normalizeFolderPath);
    }

    private interface Validator {
        String validate(String raw);
    }

    private interface Normalizer {
        String normalize(String raw);
    }

    /** Runs built-in kind validation followed by any custom {@link Spec#validator} before saving/dismissing. */
    public static String validateForSpec(Spec spec, String raw) {
        if (spec == null) {
            return null;
        }
        String err = null;
        switch (spec.kind) {
            case NUMERIC:
                err = validateNumeric(raw, spec.minValue, spec.maxValue);
                break;
            case EMOJI_TEXT:
                int minC = Math.max(MIN_EMOJIS, spec.minValue);
                int maxC = spec.maxValue > 0 ? Math.min(MAX_EMOJIS, spec.maxValue) : MAX_EMOJIS;
                err = validateEmojis(raw, minC, maxC);
                break;
            case ZOOM_STOPS:
                err = validateZoomStops(raw);
                break;
            case FOLDER_PATH:
                err = validateFolderPath(raw);
                break;
            case PRESET_ONLY:
            default:
                break;
        }
        if (err != null) {
            return err;
        }
        return spec.validator != null ? spec.validator.validate(raw) : null;
    }

    private void buildValidatedInputSection(Activity host, LinearLayout container, String initialText, String hint,
            int inputType, Validator validator, Normalizer normalizer) {
        LinearLayout inputRow = new LinearLayout(host);
        inputRow.setOrientation(LinearLayout.HORIZONTAL);
        inputRow.setGravity(Gravity.CENTER_VERTICAL);

        EditText input = buildStyledInput(host, initialText, hint, inputType);
        LinearLayout.LayoutParams inputLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        inputLp.rightMargin = theme.dp(10);
        input.setLayoutParams(inputLp);
        inputRow.addView(input);

        TextView saveBtn = buildSaveButton(host);
        inputRow.addView(saveBtn);
        container.addView(inputRow);

        TextView errorView = buildValidationLabel(host);
        container.addView(errorView);

        Validator combinedValidator = raw -> {
            String err = validator.validate(raw);
            if (err != null) {
                return err;
            }
            return spec.validator != null ? spec.validator.validate(raw) : null;
        };

        Runnable validate = () -> {
            String err = combinedValidator.validate(input.getText().toString());
            if (err != null) {
                setError(errorView, saveBtn, err);
            } else {
                clearError(errorView, saveBtn);
            }
        };

        input.addTextChangedListener(new SimpleTextWatcher(validate));
        saveBtn.setOnClickListener(v -> {
            String raw = input.getText().toString();
            String err = combinedValidator.validate(raw);
            if (err != null) {
                setError(errorView, saveBtn, err);
                return;
            }
            if (spec.onSave != null) {
                spec.onSave.onSave(normalizer.normalize(raw));
            }
            notifySavedAndDismiss();
        });
    }

    private EditText buildStyledInput(Activity host, String initialText, String hint, int inputType) {
        EditText input = new EditText(host);
        String safeInitial = initialText != null ? initialText : "";
        input.setText(safeInitial);
        input.setSelection(safeInitial.length());
        input.setHint(LocketStrings.t(hint));
        input.setContentDescription(LocketStrings.t(hint));
        input.setMinimumHeight(theme.dp(48));
        input.setHintTextColor(LocketTheme.COLOR_WHITE_50);
        input.setTextColor(LocketTheme.COLOR_WHITE);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        input.setTypeface(theme.fontMedium);
        input.setInputType(inputType);
        input.setSingleLine(true);
        input.setPadding(theme.dp(12), theme.dp(10), theme.dp(12), theme.dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(LocketTheme.COLOR_SHEET_BG);
        bg.setCornerRadius(theme.dp(12));
        bg.setStroke(theme.dp(1), LocketTheme.COLOR_WHITE_20);
        input.setBackground(bg);
        return input;
    }

    private TextView buildSaveButton(Activity host) {
        TextView btn = new TextView(host);
        btn.setText(LocketStrings.t("locket.apply"));
        btn.setGravity(Gravity.CENTER);
        btn.setMinimumHeight(theme.dp(48));
        btn.setTextColor(LocketTheme.COLOR_SHEET_BG);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        btn.setTypeface(theme.fontBold);
        btn.setPadding(theme.dp(18), theme.dp(12), theme.dp(18), theme.dp(12));
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[] {LocketTheme.COLOR_GOLD_LIGHT, LocketTheme.COLOR_GOLD});
        bg.setCornerRadius(theme.dp(12));
        btn.setBackground(bg);
        return btn;
    }

    private TextView buildValidationLabel(Activity host) {
        TextView label = new TextView(host);
        label.setTextColor(LocketTheme.COLOR_DANGER);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        label.setTypeface(theme.fontMedium);
        label.setPadding(theme.dp(2), theme.dp(6), theme.dp(2), 0);
        label.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        label.setVisibility(View.GONE);
        return label;
    }

    private static void setError(TextView errorView, TextView saveBtn, String message) {
        errorView.setText(LocketStrings.t(message));
        errorView.setVisibility(View.VISIBLE);
        saveBtn.setAlpha(0.45f);
        saveBtn.setEnabled(false);
    }

    private static void clearError(TextView errorView, TextView saveBtn) {
        errorView.setVisibility(View.GONE);
        saveBtn.setAlpha(1.0f);
        saveBtn.setEnabled(true);
    }

    private void notifySavedAndDismiss() {
        if (onValueSaved != null) {
            onValueSaved.run();
        }
        dismiss();
    }

    private static final class SimpleTextWatcher implements TextWatcher {
        private final Runnable onChange;

        SimpleTextWatcher(Runnable onChange) {
            this.onChange = onChange;
        }

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {}

        @Override
        public void afterTextChanged(Editable s) {
            onChange.run();
        }
    }
}
