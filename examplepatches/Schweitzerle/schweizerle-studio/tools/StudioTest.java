package app.schweizerle.extension.beeper.settings;

import app.schweizerle.extension.beeper.Optics;
import app.schweizerle.extension.beeper.InboxFinish;
import app.schweizerle.extension.beeper.ScenePainter;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static app.schweizerle.extension.beeper.settings.Options.*;

/** JVM checks for the draft, preset registry and migration. No device or Beeper account required. */
public final class StudioTest {
    public static void main(String[] args) {
        Draft defaults = new Draft(Collections.emptyMap());
        assert defaults.data.size() == RANGES.size() + CHOICES.size() + TOGGLES.size();
        assert PROFILE_MIX.get(defaults) == .85f;
        Draft theme = new Draft(defaults.data);
        theme.data.put(PROFILE_MIX.key, 0f);
        assert PROFILE_MIX.get(new Draft(theme.data)) == 0f;
        theme.data.put(PROFILE_MIX.key, 2f);
        assert PROFILE_MIX.get(new Draft(theme.data)) == 1f;
        Set<Map<String, Object>> seen = new HashSet<>();
        for (Preset preset : PRESETS) {
            Draft look = new Draft(preset.values);
            assert seen.add(look.data) : "Duplicate look " + preset.name;
            assert look.data.entrySet().containsAll(preset.values.entrySet()) : preset.name;
            assert new Draft(look.data).data.equals(look.data);
            assert preset.name.equals("Lumen") == defaults.data.equals(look.data);
        }
        Map<String, Object> oldGlass = new HashMap<>(defaults.data);
        oldGlass.remove(FINISH.key);
        oldGlass.remove(DEPTH.key);
        oldGlass.put(OWN_BUBBLE_OPACITY.key, .2f);
        oldGlass.put(SURFACE_OPACITY.key, .2f);
        Draft upgraded = new Draft(oldGlass);
        assert Optics.PRISM.equals(FINISH.get(upgraded));
        assert DEPTH.get(upgraded) == DEPTH.defaultValue;
        assert OWN_BUBBLE_OPACITY.get(upgraded) == .2f && SURFACE_OPACITY.get(upgraded) == .2f;
        History surfaceSteps = new History(upgraded);
        upgraded.data.put(FINISH.key, Optics.SATIN);
        upgraded.data.put(CHAT_SCENE.key, ScenePainter.OPAL);
        upgraded.data.put(DEPTH.key, .94f);
        surfaceSteps.record(upgraded);
        assert FINISH.get(surfaceSteps.move(-1)).equals(Optics.PRISM);
        assert new Draft(surfaceSteps.move(1).data).data.equals(upgraded.data);
        variants(defaults);
        effects(defaults);
        savedBefore(defaults);
        listOpacity();
        assert BAR_STYLE.values.length == 6;
        assert INBOX_FINISH.values.length == 10;
        // The instant photo is gone. Whoever had chosen it gets plain rows.
        assert INBOX_FINISH.get(new Draft(java.util.Collections.singletonMap(INBOX_FINISH.key, "photo"))).equals(InboxFinish.NONE);
        assert PARTICLES.get(defaults) && FORCE.get(defaults) > 0;
        Draft menu=new Draft(defaults.data);
        menu.data.put(POPUP.key,"astral");
        menu.data.put(TILES.key,"cards");
        menu.data.put(PARTICLES.key,false);
        menu.data.put(FORCE.key,0f);
        assert new Draft(menu.data).data.equals(menu.data);
        Map<String,Object> existing = new HashMap<>();
        existing.put(BAR_STYLE.key,"fade");
        existing.put(LIST_STYLE.key,"track");
        existing.put(PROFILE_MIX.key,1f);
        Draft prior = new Draft(existing);
        assert BAR_STYLE.get(prior).equals("fade") && INBOX_FINISH.get(prior).equals("none");
        assert PROFILE_MIX.get(prior) == 1f && LIST_STYLE.get(prior).equals("track");
        for (String material : INBOX_FINISH.values) for (String bar : BAR_STYLE.values) {
            prior.data.put(INBOX_FINISH.key,material);
            prior.data.put(BAR_STYLE.key,bar);
            assert new Draft(prior.data).data.equals(prior.data);
        }
        assert LIST_STYLE.values.length == 9;
        for (String style : LIST_STYLE.values) {
            for (String bar : BAR_STYLE.values) {
                Draft before = new Draft(defaults.data);
                before.data.put(BAR_STYLE.key, bar);
                History changes = new History(before);
                Draft edited = new Draft(before.data);
                edited.data.put(LIST_STYLE.key, style);
                changes.record(edited);
                assert BAR_STYLE.get(new Draft(edited.data)).equals(bar);
                if (changes.canUndo()) {
                    assert BAR_STYLE.get(changes.move(-1)).equals(bar);
                    assert BAR_STYLE.get(changes.move(1)).equals(bar);
                }
            }
        }
        Draft custom = new Draft(defaults.data);
        custom.data.put(GRAIN.key, .77f);
        assert !defaults.data.equals(custom.data);
        assert GRAIN.get(defaults) == GRAIN.defaultValue;

        History history = new History(defaults);
        history.record(custom);
        history.record(custom);
        assert history.canUndo() && !history.canRedo();
        assert history.move(-1).data.equals(defaults.data);
        assert !history.canUndo() && history.canRedo();
        assert history.move(1).data.equals(custom.data);
        history.move(-1);
        history.record(new Draft(PRESETS.get(1).values));
        assert !history.canRedo();
        for (int i = 0; i < 45; i++) {
            custom.data.put(GRAIN.key, i / 100f);
            history.record(custom);
        }
        for (int i = 0; i < 31; i++) history.move(-1);
        assert !history.canUndo() && history.canRedo();

        Map<String, Object> legacy = new HashMap<>();
        legacy.put(BACKDROP.key, false);
        legacy.put(GLASS_BARS.key, true);
        legacy.put(GRAIN.key, Float.NaN);
        legacy.put(CORNER_SCALE.key, 80f);
        legacy.put(LIST_STYLE.key, "retired");
        legacy.put("unrelated", true);
        Draft migrated = new Draft(legacy);
        assert !GLASS_BARS.get(migrated);
        assert GRAIN.get(migrated) == GRAIN.defaultValue;
        assert CORNER_SCALE.get(migrated) == CORNER_SCALE.max;
        assert LIST_STYLE.get(migrated).equals(LIST_STYLE.defaultValue);
        assert !migrated.data.containsKey("unrelated");
        migrated.data.put(GLASS_BARS.key, true);
        assert GLASS_BARS.get(new Draft(migrated.data));
        System.out.println("Studio: " + seen.size() + " looks, " + defaults.data.size() + " options, migration OK");
    }

    /** Every card changes the draft to a valid state, is then the selected one, and no value lacks a card. */
    private static void variants(Draft defaults) {
        Object[][] rails = {{Variants.INBOX_SCENES, LIST_BACKGROUND}, {Variants.CHAT_SCENES, CHAT_SCENE},
                {Variants.HEADERS, BAR_STYLE}, {Variants.ROWS, LIST_STYLE}, {Variants.DECORS, INBOX_FINISH},
                {Variants.HEADER_DECORS, HEADER_FINISH}, {Variants.GLASS, FINISH}, {Variants.DATES, DAY_STYLE},
                {Variants.TILES, Options.TILES}, {Variants.POPUPS, POPUP}, {Variants.TINTS, BUBBLE_TINT},
                {Variants.LOGOS, BADGE_STYLE}, {Variants.RIPPLES, WAVES}, {Variants.REACTION_CHIPS, REACTIONS},
                {Variants.TYPING_SIGNS, TYPING}, {Variants.REPLY_LINES, REPLY_LINE}, {Variants.VOICE_BARS, VOICE},
                {Variants.EFFECTS, WAVES}};
        for (Object[] rail : rails) {
            @SuppressWarnings("unchecked") java.util.List<Variants.Variant> cards = (java.util.List<Variants.Variant>) rail[0];
            Choice choice = (Choice) rail[1];
            Set<Object> offered = new HashSet<>();
            for (Variants.Variant card : cards) {
                Draft on = defaults.with(card.values);
                assert new Draft(on.data).data.equals(on.data) : card.label;
                assert on.data.size() == defaults.data.size() : card.label;
                assert Variants.selected(cards, on) == card : card.label;
                offered.add(card.values.get(choice.key));
            }
            assert offered.containsAll(java.util.Arrays.asList(choice.values)) : choice.key;
            assert cards.stream().filter(card -> card.isIn(defaults)).count() == 1 : choice.key;
        }
        // Beeper's own background keeps the chosen scene for later.
        Draft fjord = defaults.with(Variants.CHAT_SCENES.get(5).values);
        Draft off = fjord.with(Variants.CHAT_SCENES.get(7).values);
        assert !BACKDROP.get(off) && CHAT_SCENE.get(off).equals(ScenePainter.FJORD);
        // An activity saved by an older version may name a page that is gone.
        assert Tool.named("INBOX_LOOKS") == null && Tool.named(null) == null && Tool.named("DETAILS") == Tool.DETAILS;
        assert Tool.Screen.named(null) == Tool.Screen.LOOKS && Tool.Screen.named("CHAT") == Tool.Screen.CHAT;
        // Whole looks have one place only, and no screen lists more parts than fit without scrolling.
        assert Tool.Screen.LOOKS.tools().isEmpty();
        for (Tool.Screen screen : Tool.Screen.values()) assert screen.tools().size() <= 4;
    }

    /** Looks and effects are independent: choosing one never changes the other. */
    private static void effects(Draft defaults) {
        Set<String> keys = Variants.EFFECTS.get(0).values.keySet();
        for (Variants.Variant level : Variants.EFFECTS) assert level.values.keySet().equals(keys) : level.label;
        assert Variants.EFFECTS.get(Variants.indexOf(Variants.EFFECTS, defaults)).label.equals("Normal");
        java.util.List<LookStore.Look> looks = new java.util.ArrayList<>();
        for (Preset preset : PRESETS) {
            assert Collections.disjoint(preset.values.keySet(), keys) : preset.name;
            looks.add(new LookStore.Look(preset));
        }
        for (LookStore.Look look : looks) for (Variants.Variant level : Variants.EFFECTS) {
            Draft worn = look.on(defaults.with(level.values));
            assert level.isIn(worn) && look.isShownBy(worn) : look.name;
            assert LookStore.nameOf(worn, looks).equals(look.name);
            assert looks.stream().filter(other -> other.isShownBy(worn)).count() == 1 : look.name;
        }
        // A single value of its own: no level is chosen, the look keeps its name.
        Draft tuned = defaults.with(values(DENSITY.key, .9f));
        assert Variants.indexOf(Variants.EFFECTS, tuned) == -1 && LookStore.nameOf(tuned, looks).equals("Lumen");
        // An own look holds everything, so it brings its effects along.
        LookStore.Look own = new LookStore.Look("Meins 1", tuned, 0);
        assert own.on(defaults).data.equals(tuned.data) && !own.isShownBy(defaults) && own.isShownBy(tuned);
        assert LookStore.nameOf(defaults.with(values(CORNER_SCALE.key, 2f)), looks).equals("Eigener Look");
    }

    /** What 1.3 had saved stays as it is, and is recognised as the lively level. */
    private static void savedBefore(Draft defaults) {
        Draft old = defaults.with(values(WAVES.key, "touch", DENSITY.key, .6f, FORCE.key, .75f, LIST_TINT.key, .6f,
                HEADER_LIGHT.key, .75f, INBOX_DETAIL.key, .78f, HEADER_DETAIL.key, .78f, DEPTH.key, .68f,
                MENU_TINT.key, .72f, SATURATION.key, 1.4f));
        assert new Draft(old.data).data.equals(old.data);
        assert Variants.EFFECTS.get(Variants.indexOf(Variants.EFFECTS, old)).label.equals("Lebendig");
        assert new LookStore.Look(PRESETS.get(0)).isShownBy(old);
    }

    /** The inbox had the chat's opacity before it got its own. */
    private static void listOpacity() {
        Map<String, Object> old = new HashMap<>();
        old.put(PRINT_OPACITY.key, .3f);
        assert LIST_OPACITY.get(new Draft(old)) == .3f;
        old.put(LIST_OPACITY.key, .9f);
        assert LIST_OPACITY.get(new Draft(old)) == .9f && PRINT_OPACITY.get(new Draft(old)) == .3f;
    }
}
