package app.schweizerle.extension.beeper.settings;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

import static app.schweizerle.extension.beeper.settings.Options.*;

/** All looks: the user's own in their slots, then those of the studio. */
final class LookStore {
    static final int SLOTS = 3;
    private static final String FILE = "schweizerle_look_", NAME = "name", CUSTOM = "Eigener Look";

    /** Inbox, chat and menus together under one name. */
    static final class Look {
        private static final int BUILT_IN = -1;
        final String name;
        final int slot;
        private final Draft draft;

        Look(String name, Draft draft, int slot) {
            this.name = name;
            this.draft = draft;
            this.slot = slot;
        }

        Look(Preset preset) {
            this(preset.name, new Draft(preset.values), BUILT_IN);
        }

        boolean isOwn() {
            return slot != BUILT_IN;
        }

        /** Own looks bring everything they were saved with. The others leave the effects as they are. */
        Draft on(Draft current) {
            return isOwn() ? new Draft(draft.data) : draft.with(Variants.effectsOf(current));
        }

        boolean isShownBy(Draft current) {
            return on(current).data.equals(current.data);
        }
    }

    private final Context context;

    LookStore(Context context) {
        this.context = context;
    }

    List<Look> all() {
        List<Look> looks = new ArrayList<>();
        for (int slot = 0; slot < SLOTS; slot++) {
            if (isUsed(slot)) looks.add(new Look(name(slot), new Draft(slot(slot).getAll()), slot));
        }
        for (Preset preset : PRESETS) looks.add(new Look(preset));
        return looks;
    }

    static String name(int slot) {
        return "Meins " + (slot + 1);
    }

    static String nameOf(Draft draft, List<Look> looks) {
        for (Look look : looks) if (look.isShownBy(draft)) return look.name;
        return CUSTOM;
    }

    /** The first slot without a look, or -1. */
    int freeSlot() {
        for (int slot = 0; slot < SLOTS; slot++) if (!isUsed(slot)) return slot;
        return -1;
    }

    boolean save(int slot, Draft draft) {
        return draft.save(slot(slot).edit().putString(NAME, name(slot)));
    }

    void remove(int slot) {
        slot(slot).edit().clear().apply();
    }

    private boolean isUsed(int slot) {
        return slot(slot).contains(NAME);
    }

    private SharedPreferences slot(int index) {
        return context.getSharedPreferences(FILE + index, Context.MODE_PRIVATE);
    }
}
