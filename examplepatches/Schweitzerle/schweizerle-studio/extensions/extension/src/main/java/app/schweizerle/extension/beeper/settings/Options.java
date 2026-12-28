package app.schweizerle.extension.beeper.settings;

import android.content.SharedPreferences;

import app.schweizerle.extension.beeper.Badges;
import app.schweizerle.extension.beeper.Bubbles;
import app.schweizerle.extension.beeper.ChatDetails;
import app.schweizerle.extension.beeper.ChatMotion;
import app.schweizerle.extension.beeper.DayPill;
import app.schweizerle.extension.beeper.InboxFinish;
import app.schweizerle.extension.beeper.MenuSurface;
import app.schweizerle.extension.beeper.Optics;
import app.schweizerle.extension.beeper.PatchSettings;
import app.schweizerle.extension.beeper.Reactions;
import app.schweizerle.extension.beeper.ReplyLine;
import app.schweizerle.extension.beeper.RowGlass;
import app.schweizerle.extension.beeper.ScenePainter;
import app.schweizerle.extension.beeper.Surfaces;
import app.schweizerle.extension.beeper.TypingDrops;
import app.schweizerle.extension.beeper.VoiceWave;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** The options shown on the settings screen, with their ranges and defaults. */
final class Options {

    static final class Toggle {
        final String key, title;

        Toggle(String key, String title) {
            this.key = key;
            this.title = title;
        }

        boolean get(Draft draft) {
            return (Boolean) draft.data.get(key);
        }
    }

    static final class Range {
        final String key, title;
        final float min, max, defaultValue;

        Range(String key, String title, float min, float max, float defaultValue) {
            this.key = key;
            this.title = title;
            this.min = min;
            this.max = max;
            this.defaultValue = defaultValue;
        }

        float get(Draft draft) {
            return (Float) draft.data.get(key);
        }
    }

    /** The values an option may have. Their names and pictures are in {@link Variants}. */
    static final class Choice {
        final String key, defaultValue;
        final String[] values;

        Choice(String key, String defaultValue, String... values) {
            this.key = key;
            this.defaultValue = defaultValue;
            this.values = values;
        }

        String get(Draft draft) {
            return (String) draft.data.get(key);
        }
    }

    static final Choice FINISH = new Choice(PatchSettings.KEY_FINISH, Optics.PRISM,
            Optics.CLEAR, Optics.SATIN, Optics.PRISM);
    static final Choice BUBBLE_TINT = new Choice(PatchSettings.KEY_BUBBLE_TINT, Bubbles.THEME,
            Bubbles.THEME, Bubbles.ICE, Bubbles.JADE, Bubbles.CLAY);
    static final Choice CHAT_SCENE = new Choice(PatchSettings.KEY_CHAT_SCENE, ScenePainter.PHOTO,
            ScenePainter.PHOTO, ScenePainter.RAIN, ScenePainter.NORD, ScenePainter.INK, ScenePainter.OPAL,
            ScenePainter.FJORD, ScenePainter.DUNE);
    static final Choice WAVES = new Choice(PatchSettings.KEY_WAVES, PatchSettings.DEFAULT_WAVES,
            ChatMotion.WAVES_OFF, ChatMotion.WAVES_MESSAGES, ChatMotion.WAVES_TOUCH);
    static final Choice DAY_STYLE = new Choice(PatchSettings.KEY_DAY_STYLE, DayPill.SKY,
            DayPill.SKY, DayPill.GLASS, DayPill.ORIGINAL);
    static final Choice REACTIONS = new Choice(PatchSettings.KEY_REACTIONS, Reactions.GLASS,
            Reactions.GLASS, Reactions.COLOR, ChatDetails.ORIGINAL);
    static final Choice TYPING = new Choice(PatchSettings.KEY_TYPING, TypingDrops.DROPS,
            TypingDrops.DROPS, TypingDrops.WAVE, ChatDetails.ORIGINAL);
    static final Choice REPLY_LINE = new Choice(PatchSettings.KEY_REPLY_LINE, ReplyLine.LIGHT,
            ReplyLine.LIGHT, ReplyLine.FINE, ChatDetails.ORIGINAL);
    static final Choice VOICE = new Choice(PatchSettings.KEY_VOICE, VoiceWave.TIDE,
            VoiceWave.TIDE, VoiceWave.DUO, ChatDetails.ORIGINAL);
    static final Choice BADGE_STYLE = new Choice(PatchSettings.KEY_BADGE_STYLE, PatchSettings.DEFAULT_BADGE_STYLE,
            Badges.STYLE_GLASS, Badges.STYLE_ORIGINAL, Badges.STYLE_HIDDEN);
    static final Choice LIST_STYLE = new Choice(PatchSettings.KEY_LIST_STYLE, PatchSettings.DEFAULT_LIST_STYLE,
            RowGlass.LIST_WAVE, RowGlass.LIST_TRACK, RowGlass.LIST_LENS, RowGlass.LIST_SILK, RowGlass.LIST_FOCUS,
            RowGlass.LIST_AMBIENT, RowGlass.LIST_PLAIN, RowGlass.LIST_SHEET, RowGlass.LIST_OFF);
    static final Choice LIST_BACKGROUND = new Choice(PatchSettings.KEY_LIST_BACKGROUND, PatchSettings.DEFAULT_LIST_BACKGROUND,
            ScenePainter.NONE, ScenePainter.AURORA, ScenePainter.INK, ScenePainter.OPAL, ScenePainter.FJORD, ScenePainter.DUNE);
    static final Choice BAR_STYLE = new Choice(PatchSettings.KEY_BAR_STYLE, PatchSettings.DEFAULT_BAR_STYLE,
            Surfaces.BARS_CONTACT, Surfaces.BARS_MIST, Surfaces.BARS_FADE,
            Surfaces.BARS_SOLID, Surfaces.BARS_FLOATING, Surfaces.BARS_CLEAR);
    static final Choice INBOX_FINISH = new Choice(PatchSettings.KEY_INBOX_FINISH, InboxFinish.NONE,
            InboxFinish.NONE, InboxFinish.SAKURA, InboxFinish.FIREFLY, InboxFinish.SNOW, InboxFinish.EMBER,
            InboxFinish.REEF, InboxFinish.ASTRAL, InboxFinish.NEON, InboxFinish.PAPER, InboxFinish.FELT);
    static final Choice HEADER_FINISH = new Choice(PatchSettings.KEY_HEADER_FINISH, InboxFinish.NONE, INBOX_FINISH.values);
    static final Choice TILES = new Choice(PatchSettings.KEY_TILES, MenuSurface.LIST,
            MenuSurface.LIST, MenuSurface.SILK, MenuSurface.CARDS, MenuSurface.ORIGINAL);
    static final Choice POPUP = new Choice(PatchSettings.KEY_POPUP, MenuSurface.OPAL,
            MenuSurface.OPAL, MenuSurface.ASTRAL, MenuSurface.ORIGINAL);
    static final Choice MATERIAL = new Choice(PatchSettings.KEY_MATERIAL, PatchSettings.DEFAULT_MATERIAL,
            Surfaces.MATERIAL_GLASS, Surfaces.MATERIAL_SOLID);

    static final Toggle BACKDROP = new Toggle(PatchSettings.KEY_BACKDROP, "Chat gestalten");
    static final Toggle GLASS_BARS = new Toggle(PatchSettings.KEY_GLASS_BARS, "Transparente Flächen");
    static final Toggle LINK_FINISH = new Toggle(PatchSettings.KEY_LINK_FINISH, "Dekor wie Zeilen");
    static final Toggle DRIFT = new Toggle(PatchSettings.KEY_BACKDROP_DRIFT, "Sanfte Drift");
    static final Toggle PARTICLES = new Toggle(PatchSettings.KEY_PARTICLES, "Partikel");
    static final Toggle DAY_TICK = new Toggle(PatchSettings.KEY_DAY_TICK, "Tageswechsel spüren");
    static final Toggle REPLY = new Toggle(PatchSettings.KEY_REPLY, "Antwort-Tropfen");

    static final Toggle LINKS = new Toggle(PatchSettings.KEY_LINKS, "Links auf Glas");
    static final Toggle VEIL = new Toggle(PatchSettings.KEY_VEIL, "Licht beim Halten");

    static final Range DEPTH = new Range(PatchSettings.KEY_DEPTH, "Licht & Tiefe",
            0f, 1f, PatchSettings.DEFAULT_DEPTH);
    static final Range LIST_OPACITY = new Range(PatchSettings.KEY_LIST_OPACITY, "Deckkraft",
            0.1f, 1f, PatchSettings.DEFAULT_LIST_OPACITY);
    static final Range GRAIN = new Range(PatchSettings.KEY_GRAIN, "Körnung",
            0f, 1f, PatchSettings.DEFAULT_GRAIN);
    static final Range PRINT_OPACITY = new Range(PatchSettings.KEY_PRINT_OPACITY, "Deckkraft",
            0.1f, 1f, PatchSettings.DEFAULT_PRINT_OPACITY);
    static final Range DENSITY = new Range(PatchSettings.KEY_DENSITY, "Dichte", .1f, 1f, PatchSettings.DEFAULT_DENSITY);
    static final Range FORCE = new Range(PatchSettings.KEY_FORCE, "Fingerkraft", 0f, 1f, PatchSettings.DEFAULT_FORCE);
    static final Range MENU_TINT = new Range(PatchSettings.KEY_MENU_TINT, "Akzentstärke", 0f, 1f, PatchSettings.DEFAULT_MENU_TINT);
    static final Range HEADER_DETAIL = new Range(PatchSettings.KEY_HEADER_DETAIL, "Dekorstärke", 0f, 1f, PatchSettings.DEFAULT_DETAIL);
    static final Range INBOX_DETAIL = new Range(PatchSettings.KEY_INBOX_DETAIL, "Stärke", 0f, 1f, PatchSettings.DEFAULT_DETAIL);
    static final Range HEADER_LIGHT = new Range(PatchSettings.KEY_HEADER_LIGHT, "Lichtstärke", 0f, 1f, PatchSettings.DEFAULT_LIGHT);
    static final Range HEADER_REACH = new Range(PatchSettings.KEY_HEADER_REACH, "Reichweite", 0f, 1f, PatchSettings.DEFAULT_REACH);
    static final Range PROFILE_MIX = new Range(PatchSettings.KEY_PROFILE_MIX, "Profilfarben",
            0f, 1f, PatchSettings.DEFAULT_PROFILE_MIX);
    static final Range LIST_TINT = new Range(PatchSettings.KEY_LIST_TINT_STRENGTH, "Leuchtkraft",
            0.2f, 1.0f, PatchSettings.DEFAULT_LIST_TINT_STRENGTH);
    static final Range BLUR = new Range(PatchSettings.KEY_BACKDROP_BLUR, "Unschärfe",
            0.0f, 1.0f, PatchSettings.DEFAULT_BACKDROP_BLUR);
    static final Range STRENGTH = new Range(PatchSettings.KEY_BACKDROP_STRENGTH, "Intensität",
            0.2f, 1.0f, PatchSettings.DEFAULT_BACKDROP_STRENGTH);
    static final Range BRIGHTNESS = new Range(PatchSettings.KEY_BACKDROP_BRIGHTNESS, "Helligkeit",
            0.2f, 1.0f, PatchSettings.DEFAULT_BACKDROP_BRIGHTNESS);
    static final Range SATURATION = new Range(PatchSettings.KEY_BACKDROP_SATURATION, "Sättigung",
            0.0f, 2.0f, PatchSettings.DEFAULT_BACKDROP_SATURATION);
    static final Range SURFACE_OPACITY = new Range(PatchSettings.KEY_SURFACE_OPACITY, "Empfangen",
            0.2f, 1.0f, PatchSettings.DEFAULT_SURFACE_OPACITY);
    static final Range OWN_BUBBLE_OPACITY = new Range(PatchSettings.KEY_OWN_BUBBLE_OPACITY, "Gesendet",
            0.2f, 1.0f, PatchSettings.DEFAULT_OWN_BUBBLE_OPACITY);
    static final Range CORNER_SCALE = new Range(PatchSettings.KEY_CORNER_SCALE, "Ecken",
            0.0f, 2.5f, PatchSettings.DEFAULT_CORNER_SCALE);

    static final List<Toggle> TOGGLES = Arrays.asList(BACKDROP, GLASS_BARS, DRIFT, LINK_FINISH, PARTICLES, DAY_TICK, REPLY,
            LINKS, VEIL);
    static final List<Choice> CHOICES = Arrays.asList(FINISH, BUBBLE_TINT, CHAT_SCENE, WAVES, DAY_STYLE,
            REACTIONS, TYPING, REPLY_LINE, VOICE, LIST_STYLE,
            LIST_BACKGROUND, BAR_STYLE, INBOX_FINISH, HEADER_FINISH, MATERIAL, BADGE_STYLE, TILES, POPUP);
    static final List<Range> RANGES = Arrays.asList(DEPTH, GRAIN, PRINT_OPACITY, LIST_OPACITY, LIST_TINT, PROFILE_MIX,
            INBOX_DETAIL, HEADER_DETAIL, HEADER_LIGHT, HEADER_REACH, BLUR, STRENGTH, BRIGHTNESS, SATURATION,
            SURFACE_OPACITY, OWN_BUBBLE_OPACITY, CORNER_SCALE, DENSITY, FORCE, MENU_TINT);

    /** A named set of values. Options it does not name keep their default. */
    static final class Preset {
        final String name;
        final Map<String, Object> values;

        Preset(String name, Map<String, Object> values) {
            this.name = name;
            this.values = values;
        }
    }

    /**
     * Lumen is made of the defaults. The quiet looks come first, Beeper's original last. None of them
     * sets a value of {@link Variants#EFFECTS}: how much is going on is a choice of its own.
     */
    static final List<Preset> PRESETS = Arrays.asList(
            new Preset("Lumen", Collections.emptyMap()),
            new Preset("Stille", values(
                    PatchSettings.KEY_LIST_STYLE, RowGlass.LIST_FOCUS,
                    PatchSettings.KEY_LIST_BACKGROUND, ScenePainter.NONE,
                    PatchSettings.KEY_BAR_STYLE, Surfaces.BARS_MIST,
                    PatchSettings.KEY_FINISH, Optics.SATIN,
                    PatchSettings.KEY_DAY_STYLE, DayPill.GLASS,
                    PatchSettings.KEY_TYPING, TypingDrops.WAVE,
                    PatchSettings.KEY_REPLY_LINE, ReplyLine.FINE,
                    PatchSettings.KEY_VOICE, VoiceWave.DUO,
                    PatchSettings.KEY_BACKDROP_STRENGTH, 0.55f,
                    PatchSettings.KEY_BACKDROP_BRIGHTNESS, 0.4f)),
            new Preset("Ambient", values(
                    PatchSettings.KEY_LIST_STYLE, RowGlass.LIST_AMBIENT,
                    PatchSettings.KEY_LIST_BACKGROUND, ScenePainter.NONE)),
            new Preset("Graphit", values(
                    PatchSettings.KEY_LIST_STYLE, RowGlass.LIST_PLAIN,
                    PatchSettings.KEY_LIST_BACKGROUND, ScenePainter.NONE,
                    PatchSettings.KEY_BAR_STYLE, Surfaces.BARS_SOLID,
                    PatchSettings.KEY_MATERIAL, Surfaces.MATERIAL_SOLID,
                    PatchSettings.KEY_DAY_STYLE, DayPill.GLASS,
                    PatchSettings.KEY_TYPING, TypingDrops.WAVE,
                    PatchSettings.KEY_REPLY_LINE, ReplyLine.FINE,
                    PatchSettings.KEY_VOICE, VoiceWave.DUO,
                    PatchSettings.KEY_BACKDROP_STRENGTH, 0.6f,
                    PatchSettings.KEY_BACKDROP_BRIGHTNESS, 0.35f)),
            new Preset("Nordlicht", values(
                    PatchSettings.KEY_CHAT_SCENE, ScenePainter.NORD,
                    PatchSettings.KEY_PRINT_OPACITY, 0.85f,
                    PatchSettings.KEY_LIST_OPACITY, 0.8f,
                    PatchSettings.KEY_LIST_STYLE, RowGlass.LIST_PLAIN,
                    PatchSettings.KEY_BAR_STYLE, Surfaces.BARS_CLEAR,
                    PatchSettings.KEY_OWN_BUBBLE_OPACITY, 0.35f,
                    PatchSettings.KEY_SURFACE_OPACITY, 0.4f)),
            new Preset("Hanami", values(
                    PatchSettings.KEY_INBOX_FINISH, InboxFinish.SAKURA,
                    PatchSettings.KEY_LIST_BACKGROUND, ScenePainter.OPAL,
                    PatchSettings.KEY_LIST_OPACITY, 0.4f,
                    PatchSettings.KEY_LIST_STYLE, RowGlass.LIST_PLAIN,
                    PatchSettings.KEY_CHAT_SCENE, ScenePainter.OPAL,
                    PatchSettings.KEY_BUBBLE_TINT, Bubbles.CLAY,
                    PatchSettings.KEY_POPUP, MenuSurface.OPAL)),
            new Preset("Polarnacht", values(
                    PatchSettings.KEY_INBOX_FINISH, InboxFinish.SNOW,
                    PatchSettings.KEY_LIST_OPACITY, 0.75f,
                    PatchSettings.KEY_CHAT_SCENE, ScenePainter.NORD,
                    PatchSettings.KEY_BUBBLE_TINT, Bubbles.ICE,
                    PatchSettings.KEY_TILES, MenuSurface.SILK)),
            new Preset("Sommernacht", values(
                    PatchSettings.KEY_INBOX_FINISH, InboxFinish.FIREFLY,
                    PatchSettings.KEY_LIST_BACKGROUND, ScenePainter.INK,
                    PatchSettings.KEY_LIST_OPACITY, 0.5f,
                    PatchSettings.KEY_CHAT_SCENE, ScenePainter.INK,
                    PatchSettings.KEY_BUBBLE_TINT, Bubbles.JADE,
                    PatchSettings.KEY_TILES, MenuSurface.CARDS,
                    PatchSettings.KEY_POPUP, MenuSurface.ASTRAL)),
            new Preset("Regen", values(
                    PatchSettings.KEY_CHAT_SCENE, ScenePainter.RAIN,
                    PatchSettings.KEY_LIST_BACKGROUND, ScenePainter.INK,
                    PatchSettings.KEY_LIST_OPACITY, 0.45f,
                    PatchSettings.KEY_LIST_STYLE, RowGlass.LIST_LENS,
                    PatchSettings.KEY_BAR_STYLE, Surfaces.BARS_CONTACT,
                    PatchSettings.KEY_OWN_BUBBLE_OPACITY, 0.35f,
                    PatchSettings.KEY_SURFACE_OPACITY, 0.45f)),
            new Preset("Tinte", values(
                    PatchSettings.KEY_CHAT_SCENE, ScenePainter.INK,
                    PatchSettings.KEY_PRINT_OPACITY, 0.9f,
                    PatchSettings.KEY_LIST_BACKGROUND, ScenePainter.INK,
                    PatchSettings.KEY_LIST_OPACITY, 0.7f,
                    PatchSettings.KEY_LIST_STYLE, RowGlass.LIST_SILK,
                    PatchSettings.KEY_FINISH, Optics.SATIN,
                    PatchSettings.KEY_BAR_STYLE, Surfaces.BARS_MIST)),
            new Preset("Fjord", values(
                    PatchSettings.KEY_CHAT_SCENE, ScenePainter.FJORD,
                    PatchSettings.KEY_LIST_BACKGROUND, ScenePainter.FJORD,
                    PatchSettings.KEY_LIST_STYLE, RowGlass.LIST_PLAIN,
                    PatchSettings.KEY_BAR_STYLE, Surfaces.BARS_CLEAR,
                    PatchSettings.KEY_BUBBLE_TINT, Bubbles.ICE,
                    PatchSettings.KEY_OWN_BUBBLE_OPACITY, 0.6f,
                    PatchSettings.KEY_SURFACE_OPACITY, 0.6f,
                    PatchSettings.KEY_CORNER_SCALE, 0.82f)),
            new Preset("Düne", values(
                    PatchSettings.KEY_CHAT_SCENE, ScenePainter.DUNE,
                    PatchSettings.KEY_LIST_BACKGROUND, ScenePainter.DUNE,
                    PatchSettings.KEY_BAR_STYLE, Surfaces.BARS_CLEAR,
                    PatchSettings.KEY_GRAIN, 0.8f,
                    PatchSettings.KEY_BUBBLE_TINT, Bubbles.CLAY,
                    PatchSettings.KEY_OWN_BUBBLE_OPACITY, 0.62f,
                    PatchSettings.KEY_SURFACE_OPACITY, 0.6f)),
            new Preset("Classic", values(
                    PatchSettings.KEY_BACKDROP, false,
                    PatchSettings.KEY_DAY_STYLE, DayPill.ORIGINAL,
                    PatchSettings.KEY_REACTIONS, ChatDetails.ORIGINAL,
                    PatchSettings.KEY_TYPING, ChatDetails.ORIGINAL,
                    PatchSettings.KEY_REPLY_LINE, ChatDetails.ORIGINAL,
                    PatchSettings.KEY_VOICE, ChatDetails.ORIGINAL,
                    PatchSettings.KEY_LINKS, false,
                    PatchSettings.KEY_VEIL, false,
                    PatchSettings.KEY_REPLY, false,
                    PatchSettings.KEY_GLASS_BARS, false,
                    PatchSettings.KEY_LIST_STYLE, RowGlass.LIST_OFF,
                    PatchSettings.KEY_LIST_BACKGROUND, ScenePainter.NONE,
                    PatchSettings.KEY_MATERIAL, Surfaces.MATERIAL_SOLID,
                    PatchSettings.KEY_TILES, MenuSurface.ORIGINAL,
                    PatchSettings.KEY_POPUP, MenuSurface.ORIGINAL,
                    PatchSettings.KEY_BADGE_STYLE, Badges.STYLE_ORIGINAL)));

    static Map<String, Object> values(Object... pairs) {
        Map<String, Object> map = new HashMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            map.put((String) pairs[i], pairs[i + 1]);
        }
        return Collections.unmodifiableMap(map);
    }

    /** A complete, normalized set of options. No writes during slider gestures or preview. */
    static final class Draft {
        final HashMap<String, Object> data = new HashMap<>();

        Draft(Map<String, ?> source) {
            for (Toggle toggle : TOGGLES) {
                Object value = source.get(toggle.key);
                data.put(toggle.key, !(value instanceof Boolean) || (Boolean) value);
            }
            // Preserve visibility for settings saved before independent list backgrounds.
            if (!source.containsKey(CHAT_SCENE.key) && !BACKDROP.get(this)) data.put(GLASS_BARS.key, false);
            for (Choice choice : CHOICES) {
                Object value = source.get(choice.key);
                data.put(choice.key, Arrays.asList(choice.values).contains(value) ? value : choice.defaultValue);
            }
            for (Range range : RANGES) {
                Object value = source.get(range.key);
                float number = value instanceof Float ? (Float) value : range.defaultValue;
                data.put(range.key, Float.isFinite(number)
                        ? Math.max(range.min, Math.min(range.max, number)) : range.defaultValue);
            }
            // Prints in the inbox shared the chat's opacity before they had their own.
            if (source.containsKey(PRINT_OPACITY.key) && !source.containsKey(LIST_OPACITY.key)) {
                data.put(LIST_OPACITY.key, PRINT_OPACITY.get(this));
            }
        }

        /** The same draft with some values replaced. */
        Draft with(Map<String, Object> values) {
            Draft next = new Draft(data);
            next.data.putAll(values);
            return next;
        }

        boolean save(SharedPreferences.Editor editor) {
            for (Map.Entry<String, Object> entry : data.entrySet()) {
                Object value = entry.getValue();
                if (value instanceof Boolean) editor.putBoolean(entry.getKey(), (Boolean) value);
                else if (value instanceof Float) editor.putFloat(entry.getKey(), (Float) value);
                else editor.putString(entry.getKey(), (String) value);
            }
            return editor.commit();
        }
    }

    private Options() {}
}
