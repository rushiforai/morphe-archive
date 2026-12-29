/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */
package me.toidicakhia.extension.locket.theme;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import me.toidicakhia.extension.locket.settings.LocketPreferences;

/** Versioned JSON storage for the editor and its named palettes, not a legacy theme preset store. */
public final class LocketThemeStore {
    public static final int VERSION = 1;
    public static final int MAX_SAVED_PALETTES = 32;
    public static final int MAX_NAME_LENGTH = 32;
    private static final String KEY_STATE = "custom_theme_studio_state_v1";
    private static final int MAX_SERIALIZED_CHARS = 64 * 1024;
    private static final Object LOCK = new Object();

    private final SharedPreferences preferences;

    public LocketThemeStore(Context context) {
        this(requirePreferences(context));
    }

    LocketThemeStore(SharedPreferences preferences) {
        if (preferences == null) throw new NullPointerException("preferences");
        this.preferences = preferences;
    }

    private static SharedPreferences requirePreferences(Context context) {
        if (context == null) throw new NullPointerException("context");
        SharedPreferences preferences = LocketPreferences.getForWrite(context);
        if (preferences == null) {
            throw new IllegalStateException("Locket preferences are unavailable");
        }
        return preferences;
    }

    /** Every read sees disk state, so Compose and native Views share edits without color caching. */
    public State getState() {
        synchronized (LOCK) { return read(); }
    }

    public State setEnabled(boolean enabled) {
        synchronized (LOCK) { return write(read().withEnabled(enabled)); }
    }

    public State setPalette(LocketThemePalette palette) {
        if (palette == null) throw new NullPointerException("palette");
        synchronized (LOCK) {
            State previous = read();
            return write(new State(previous.enabled, palette, previous.palettes,
                    previous.selectedPaletteId));
        }
    }

    /** Saving a palette does not unexpectedly enable the feature or replace unsaved editor state. */
    public State savePalette(String name) {
        synchronized (LOCK) {
            State previous = read();
            if (previous.palettes.size() >= MAX_SAVED_PALETTES) {
                throw new IllegalStateException("Delete a saved palette before adding another");
            }
            String validName = validatedName(previous.palettes, null, name);
            List<SavedPalette> palettes = new ArrayList<>(previous.palettes);
            palettes.add(new SavedPalette(newId(previous.palettes), validName, previous.palette));
            return write(new State(previous.enabled, previous.palette, palettes,
                    previous.selectedPaletteId));
        }
    }

    public State renamePalette(String id, String name) {
        synchronized (LOCK) {
            State previous = read();
            int index = indexOf(previous.palettes, id);
            if (index < 0) throw new IllegalArgumentException("Palette not found");
            String validName = validatedName(previous.palettes, id, name);
            List<SavedPalette> palettes = new ArrayList<>(previous.palettes);
            palettes.set(index, new SavedPalette(id, validName,
                    palettes.get(index).palette));
            return write(new State(previous.enabled, previous.palette, palettes,
                    previous.selectedPaletteId));
        }
    }

    public State deletePalette(String id) {
        synchronized (LOCK) {
            State previous = read();
            int index = indexOf(previous.palettes, id);
            if (index < 0) throw new IllegalArgumentException("Palette not found");
            List<SavedPalette> palettes = new ArrayList<>(previous.palettes);
            palettes.remove(index);
            String selected = id.equals(previous.selectedPaletteId)
                    ? null : previous.selectedPaletteId;
            return write(new State(previous.enabled, previous.palette, palettes, selected));
        }
    }

    /** Selecting copies the saved snapshot into the editor and records only a stable id. */
    public State selectPalette(String id) {
        synchronized (LOCK) {
            State previous = read();
            int index = indexOf(previous.palettes, id);
            if (index < 0) throw new IllegalArgumentException("Palette not found");
            return write(new State(previous.enabled, previous.palettes.get(index).palette,
                    previous.palettes, id));
        }
    }

    private State read() {
        String serialized = preferences.getString(KEY_STATE, null);
        if (serialized == null || serialized.trim().isEmpty()) return State.defaults();
        try {
            if (serialized.length() > MAX_SERIALIZED_CHARS) {
                throw new IllegalArgumentException("Theme state is too large");
            }
            JSONObject root = new JSONObject(serialized);
            if (root.getInt("version") != VERSION) {
                throw new IllegalArgumentException("Unsupported theme version");
            }
            LocketThemePalette palette = readPalette(root.getJSONObject("palette"));
            JSONArray saved = root.optJSONArray("savedPalettes");
            List<SavedPalette> palettes = new ArrayList<>();
            Set<String> ids = new HashSet<>();
            Set<String> names = new HashSet<>();
            if (saved != null) {
                if (saved.length() > MAX_SAVED_PALETTES) {
                    throw new IllegalArgumentException("Too many saved palettes");
                }
                for (int i = 0; i < saved.length(); i++) {
                    JSONObject item = saved.getJSONObject(i);
                    String id = validId(item.getString("id"));
                    String name = validName(item.getString("name"));
                    String folded = name.toLowerCase(Locale.ROOT);
                    if (!ids.add(id) || !names.add(folded)) {
                        throw new IllegalArgumentException("Duplicate saved palette");
                    }
                    palettes.add(new SavedPalette(id, name,
                            readPalette(item.getJSONObject("palette"))));
                }
            }
            String selected = null;
            if (!root.isNull("selectedPaletteId")) {
                try {
                    selected = validId(root.getString("selectedPaletteId"));
                } catch (JSONException | IllegalArgumentException ignored) {
                    // A stale/corrupt selection must not discard otherwise valid named snapshots.
                    selected = null;
                }
            }
            if (selected != null && indexOf(palettes, selected) < 0) selected = null;
            return new State(root.getBoolean("enabled"), palette,
                    Collections.unmodifiableList(palettes), selected);
        } catch (JSONException | IllegalArgumentException error) {
            // A corrupt preference must never become an active half-parsed theme.
            return State.defaults();
        }
    }

    private static LocketThemePalette readPalette(JSONObject json) throws JSONException {
        int background = readColor(json, "background");
        int surface = readColor(json, "surface");
        int text = readColor(json, "text");
        int accent = readColor(json, "accent");
        int button = readColor(json, "button");
        int gradientEnd = readColor(json, "gradientEnd");
        float surfaceAlpha = readFraction(json, "accentSurfaceAlpha", 0f,
                LocketThemePalette.MAX_ACCENT_SURFACE_ALPHA);
        float borderAlpha = readFraction(json, "accentBorderAlpha", 0f,
                LocketThemePalette.MAX_ACCENT_BORDER_ALPHA);
        boolean backgroundFade = json.getBoolean("backgroundFade");
        boolean surfaceFade = json.getBoolean("surfaceFade");
        boolean gradient = json.getBoolean("gradientEnabled");
        int angle = json.getInt("gradientAngle");
        return new LocketThemePalette(background, surface, text, accent, button,
                backgroundFade, surfaceFade, surfaceAlpha, borderAlpha, gradient,
                gradientEnd, angle);
    }

    private static int readColor(JSONObject object, String key) throws JSONException {
        Integer color = LocketThemePalette.parseColor(object.getString(key));
        if (color == null) throw new JSONException("Invalid color: " + key);
        return color;
    }

    private static float readFraction(JSONObject object, String key, float min, float max)
            throws JSONException {
        double number = object.getDouble(key);
        float result = (float) number;
        if (!Double.isNaN(number) && !Double.isInfinite(number)
                && LocketThemePalette.isValidFraction(result, min, max)) {
            return result;
        }
        throw new JSONException("Invalid fraction: " + key);
    }

    private State write(State state) {
        JSONObject root = new JSONObject();
        JSONArray saved = new JSONArray();
        try {
            root.put("version", VERSION);
            root.put("enabled", state.enabled);
            root.put("palette", writePalette(state.palette));
            root.put("selectedPaletteId", state.selectedPaletteId == null
                    ? JSONObject.NULL : state.selectedPaletteId);
            for (SavedPalette palette : state.palettes) {
                saved.put(new JSONObject().put("id", palette.id).put("name", palette.name)
                        .put("palette", writePalette(palette.palette)));
            }
            root.put("savedPalettes", saved);
        } catch (JSONException impossible) {
            throw new IllegalStateException("Could not encode palette state", impossible);
        }
        if (!preferences.edit().putString(KEY_STATE, root.toString()).commit()) {
            throw new IllegalStateException("Could not persist theme state");
        }
        return state;
    }

    private static JSONObject writePalette(LocketThemePalette palette) throws JSONException {
        return new JSONObject()
                .put("background", LocketThemePalette.colorString(palette.getBackgroundColor()))
                .put("surface", LocketThemePalette.colorString(palette.getSurfaceColor()))
                .put("text", LocketThemePalette.colorString(palette.getTextColor()))
                .put("accent", LocketThemePalette.colorString(palette.getAccentColor()))
                .put("button", LocketThemePalette.colorString(palette.getButtonColor()))
                .put("backgroundFade", palette.isBackgroundFadeEnabled())
                .put("surfaceFade", palette.isSurfaceFadeEnabled())
                .put("accentSurfaceAlpha", (double) palette.getAccentSurfaceAlpha())
                .put("accentBorderAlpha", (double) palette.getAccentBorderAlpha())
                .put("gradientEnabled", palette.isBackgroundGradientEnabled())
                .put("gradientEnd", LocketThemePalette.colorString(palette.getGradientEndColor()))
                .put("gradientAngle", palette.getGradientAngle());
    }

    private static String validatedName(List<SavedPalette> palettes, String ownId, String name) {
        String valid = validName(name);
        for (SavedPalette palette : palettes) {
            if (!palette.id.equals(ownId) && palette.name.equalsIgnoreCase(valid)) {
                throw new IllegalArgumentException("Palette names must be unique");
            }
        }
        return valid;
    }

    private static String validName(String name) {
        if (name == null) throw new IllegalArgumentException("Palette name is required");
        String trimmed = name.trim();
        if (trimmed.isEmpty() || trimmed.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("Use a palette name of 1 to 32 characters");
        }
        for (int i = 0; i < trimmed.length(); i++) {
            if (Character.isISOControl(trimmed.charAt(i))) {
                throw new IllegalArgumentException("Palette name contains a control character");
            }
        }
        return trimmed;
    }

    private static String newId(List<SavedPalette> palettes) {
        String id;
        do { id = UUID.randomUUID().toString(); } while (indexOf(palettes, id) >= 0);
        return id;
    }

    private static String validId(String id) {
        if (id == null || !id.matches("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-"
                + "[0-9a-f]{4}-[0-9a-f]{12}")) {
            throw new IllegalArgumentException("Invalid saved palette id");
        }
        return id;
    }

    private static int indexOf(List<SavedPalette> palettes, String id) {
        if (id == null) return -1;
        for (int i = 0; i < palettes.size(); i++) {
            if (id.equals(palettes.get(i).id)) return i;
        }
        return -1;
    }

    public static final class SavedPalette {
        public final String id;
        public final String name;
        public final LocketThemePalette palette;

        SavedPalette(String id, String name, LocketThemePalette palette) {
            this.id = id;
            this.name = name;
            this.palette = palette;
        }
    }

    public static final class State {
        public final boolean enabled;
        public final LocketThemePalette palette;
        public final List<SavedPalette> palettes;
        public final String selectedPaletteId;

        State(boolean enabled, LocketThemePalette palette, List<SavedPalette> palettes,
                String selectedPaletteId) {
            if (palette == null || palettes == null) throw new NullPointerException("state");
            this.enabled = enabled;
            this.palette = palette;
            this.palettes = Collections.unmodifiableList(new ArrayList<>(palettes));
            this.selectedPaletteId = selectedPaletteId;
        }

        State withEnabled(boolean value) {
            return new State(value, palette, palettes, selectedPaletteId);
        }

        public SavedPalette getSelectedPalette() {
            int index = indexOf(palettes, selectedPaletteId);
            return index < 0 ? null : palettes.get(index);
        }

        static State defaults() {
            return new State(false, LocketThemePalette.stock(),
                    Collections.<SavedPalette>emptyList(), null);
        }
    }
}
