package app.morphe.extension.payback;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Module catalog for Payback 3 mod menu, transcribed from the 3.0.6 reference
 * (dev.xzyyysh.an0nmods.mod.modules.ModuleManager, v1.6): ids, kinds, ranges, defaults,
 * locked flag and category. Special kinds (stateful button, vehicle spawn, game time, house
 * teleport, waypoint, weather) are intentionally out of this MVP.
 */
public final class PaybackModules {
    public static final int KIND_TOGGLE = 0;
    public static final int KIND_SLIDER = 1;
    public static final int KIND_BUTTON = 2;
    public static final int KIND_CUSTOM_MONEY = 3;
    public static final int KIND_CLEAR_WANTED = 4;

    public static final class Mod {
        public final int id;
        public final String name;
        public final int kind;
        public final int min;
        public final int max;
        public final int def;
        public final boolean locked;
        public final String category;

        Mod(int id, String name, int kind, int min, int max, int def, boolean locked, String category) {
            this.id = id;
            this.name = name;
            this.kind = kind;
            this.min = min;
            this.max = max;
            this.def = def;
            this.locked = locked;
            this.category = category;
        }
    }

    public static final List<Mod> ALL;

    static {
        List<Mod> m = new ArrayList<>();

        // PLAYER
        m.add(toggle(17, "God Mode", "Player"));
        m.add(toggle(1, "Air Jump", "Player"));
        m.add(slider(3, "High Jump", 2, 50, 2, "Player"));
        m.add(slider(4, "Player Speed", 2, 30, 4, "Player"));
        m.add(toggle(6, "NoClip", "Player"));

        // COMBAT
        m.add(toggle(2, "Unlimited Guns + Ammo", "Combat"));
        m.add(toggle(7, "Fire Rate", "Combat"));
        m.add(button(8, "Kill All Bots", "Combat"));
        m.add(button(18, "Teleport All NPCs", "Combat"));
        m.add(button(12, "Spawn Bot", "Combat"));
        m.add(button(23, "Spawn an Ally with full Guns", "Combat"));
        m.add(toggle(15, "Bot ESP", "Combat"));

        // VEHICLES_WANTED
        m.add(toggle(16, "Vehicle ESP", "Vehicles and Wanted"));
        m.add(slider(5, "Vehicle Speed", 2, 10, 2, "Vehicles and Wanted"));
        m.add(button(9, "Destroy All Cars", "Vehicles and Wanted"));
        m.add(slider(10, "Chase Wanted", 1, 6, 1, "Vehicles and Wanted"));

        // WORLD
        m.add(toggle(27, "Time Freeze", "World"));
        m.add(slider(28, "Game Speed", 5, 100, 20, "World"));
        m.add(button(22, "Teleport to Look Position", "World"));
        m.add(button(24, "Waypoint (Create)", "World"));

        // VISUALS
        m.add(toggle(29, "Freecam", "Visuals"));
        m.add(slider(30, "Freecam Speed", 5, 100, 20, "Visuals"));

        // MISC
        m.add(toggle(20, "FPS Viewer", "Misc"));
        // Own (non-native) button: clears wanted stars/heat; enabled only while wanted >= 1.
        m.add(new Mod(-2, "Clear Wanted", KIND_CLEAR_WANTED, 0, 0, 0, false, "Misc"));

        // SYSTEM (Economy)
        m.add(lockedToggle(13, "No Ads", "Economy"));
        m.add(toggle(0, "Unlimited Coins", "Economy"));
        // Own (non-native) feature: freezes the in-match "$" money at $9.999M via libpaybackmoney.so.
        m.add(new Mod(-1, "Unlimited Money", KIND_CUSTOM_MONEY, 0, 0, 0, false, "Economy"));

        ALL = Collections.unmodifiableList(m);
    }

    private PaybackModules() {
    }

    private static Mod toggle(int id, String name, String category) {
        return new Mod(id, name, KIND_TOGGLE, 0, 0, 0, false, category);
    }

    private static Mod lockedToggle(int id, String name, String category) {
        return new Mod(id, name, KIND_TOGGLE, 0, 0, 0, true, category);
    }

    private static Mod slider(int id, String name, int min, int max, int def, String category) {
        return new Mod(id, name, KIND_SLIDER, min, max, def, false, category);
    }

    private static Mod button(int id, String name, String category) {
        return new Mod(id, name, KIND_BUTTON, 0, 0, 0, false, category);
    }
}
