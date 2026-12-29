package app.morphe.extension.mapsautomotive.patches;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.text.BreakIterator;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The next turn from Maps' own guidance as plain values, and what BYD's screens take for it: an arrow number and distance
 * texts. The names of Maps' fields and methods come from the patch, which finds them by the labels in Google's own
 * toString code ({@link HudCluster#guidanceNames}, {@link HudCluster#stepNames}). Plain Java, no Android calls.
 */
final class TurnReader {
    static final double METERS_PER_MILE = 1609.344, FEET_PER_METER = 3.28084;

    /** One reading. The road's name goes to the car's screens only, never into the log or the report. */
    static final class Turn {
        /** Maps' names, such as TURN and SIDE_LEFT; "" when Maps has no next step. */
        final String type, side;
        /** Maps' numbers: 1 unknown, 2 slight, 3 normal, 4 sharp, 5 keep, 6 U-turn, 7 straight. */
        final int sharpness;
        /** The roundabout's exit, below 1 when unknown. */
        final int exit;
        /** Meters to the turn, and to the next destination with its seconds; negative when unknown. */
        final int meters, tripMeters, tripSeconds;
        final String road;

        Turn(String type, String side, int sharpness, int exit, int meters, String road, int tripMeters, int tripSeconds) {
            this.type = type;
            this.side = side;
            this.sharpness = sharpness;
            this.exit = exit;
            this.meters = meters;
            this.road = road;
            this.tripMeters = tripMeters;
            this.tripSeconds = tripSeconds;
        }
    }

    // Maps' members, looked up once per process.
    private static final class Names {
        final Class<?> guidance;
        final Method state, tripSeconds, cue, cueName;
        final Field step, meters, tripMeters, type, side, sharpness, exit;

        Names(Class<?> guidance, String guidanceNames, String stepNames) throws ReflectiveOperationException {
            String[] of = guidanceNames.split(" "), in = stepNames.split(" ");
            if (of.length != 5 || in.length != 6) throw new NoSuchFieldException("names " + of.length + "/" + in.length);
            this.guidance = guidance;
            state = method(guidance, of[0]);
            Class<?> states = state.getReturnType();
            step = field(states, of[1]);
            meters = field(states, of[2]);
            tripMeters = field(states, of[3]);
            tripSeconds = method(states, of[4]);
            Class<?> steps = step.getType();
            type = field(steps, in[0]);
            side = field(steps, in[1]);
            sharpness = field(steps, in[2]);
            exit = field(steps, in[3]);
            cue = method(steps, in[4]);
            cueName = method(cue.getReturnType(), in[5]);
        }

        private static Method method(Class<?> owner, String name) throws NoSuchMethodException {
            Method method = owner.getDeclaredMethod(name);
            method.setAccessible(true);
            return method;
        }

        private static Field field(Class<?> owner, String name) throws NoSuchFieldException {
            Field field = owner.getDeclaredField(name);
            field.setAccessible(true);
            return field;
        }
    }

    private static volatile Names names;

    private TurnReader() {
    }

    /** The guidance's current state; null when it has none. */
    static Turn read(Object guidance, String guidanceNames, String stepNames) throws ReflectiveOperationException {
        Names found = names;
        if (found == null || found.guidance != guidance.getClass()) {
            names = found = new Names(guidance.getClass(), guidanceNames, stepNames);
        }
        Object state = found.state.invoke(guidance);
        if (state == null) return null;
        Object step = found.step.get(state);
        String road = "";
        if (step != null) {
            Object cue = found.cue.invoke(step);
            Object name = cue == null ? null : found.cueName.invoke(cue);
            if (name != null) road = name.toString().trim();
        }
        return new Turn(step == null ? "" : name(found.type.get(step)), step == null ? "" : name(found.side.get(step)),
                step == null ? 0 : found.sharpness.getInt(step), step == null ? 0 : found.exit.getInt(step),
                found.meters.getInt(state), road, found.tripMeters.getInt(state), seconds(found.tripSeconds, state));
    }

    // Worked out by Maps from an object that can be missing: the arrow must not depend on it.
    private static int seconds(Method method, Object state) {
        try {
            return (Integer) method.invoke(state);
        } catch (ReflectiveOperationException | RuntimeException error) {
            return -1;
        }
    }

    private static String name(Object constant) {
        return constant instanceof Enum ? ((Enum<?>) constant).name() : "";
    }

    /** The arrow's number on BYD's turn card. */
    static int cardIcon(String type, String side, int sharpness, int exit) {
        boolean left = side.equals("SIDE_LEFT"), right = side.equals("SIDE_RIGHT");
        if (type.startsWith("DESTINATION")) return left ? 59 : right ? 60 : 58;
        if (type.startsWith("FERRY")) return 61;
        if (type.startsWith("ROUNDABOUT")) return exit >= 1 && exit <= 6 ? 13 + exit : 18;
        if (type.equals("UTURN")) return right ? 12 : 7;
        // Straight on in Maps too, whatever side they carry.
        if (type.equals("STRAIGHT") || type.equals("NAME_CHANGE") || type.equals("DEPART") || !left && !right) return 8;
        switch (type) {
            case "FORK":
                return left ? 44 : 45;
            case "ON_RAMP":
                return left ? 46 : 47;
            case "OFF_RAMP":
                return left ? 51 : 53;
            case "MERGE":
                return left ? 48 : 49;
            default:
        }
        switch (sharpness) {
            case 2:
                return left ? 3 : 4;
            case 4:
                return left ? 5 : 6;
            case 5:
                return left ? 44 : 45;
            case 6:
                return left ? 7 : 12;
            case 7:
                return 8;
            default:
                return left ? 1 : 2;
        }
    }

    /** The same arrow's number on the head-up display, which has its own list. */
    static int hudIcon(int card) {
        if (card >= 1 && card <= 8) return card;
        switch (card) {
            case 12:
                return 14;
            case 16:
                return 46;
            case 44:
                return 48;
            case 45:
                return 49;
            case 46:
                return 3;
            case 47:
                return 4;
            case 48:
                return 59;
            case 49:
                return 60;
            case 51:
                return 20;
            case 53:
                return 17;
            case 58:
            case 59:
            case 60:
                return 12;
            case 61:
                return 58;
            default:
                return card >= 14 && card <= 19 ? 23 : 8;
        }
    }

    /** A distance as a number and its unit, rounded as a driver reads it: {"250", "m"}, {"1.4", "km"}, {"500", "ft"}. */
    static String[] distance(int meters, boolean miles) {
        int known = Math.max(0, meters);
        if (miles) {
            double all = known / METERS_PER_MILE;
            if (all < 0.1) return new String[]{Long.toString(Math.round(known * FEET_PER_METER / 50) * 50), "ft"};
            return new String[]{decimal(all), "mi"};
        }
        if (known < 995) return new String[]{Long.toString(Math.round(known / 10d) * 10), "m"};
        return new String[]{decimal(known / 1000d), "km"};
    }

    private static String decimal(double value) {
        return String.format(Locale.US, value >= 99.95 ? "%.0f" : "%.1f", value);
    }

    /** What one letter is to a reader: Thai vowels and tone marks stay with their consonant. */
    static List<String> letters(String text) {
        List<String> letters = new ArrayList<>();
        BreakIterator each = BreakIterator.getCharacterInstance(Locale.ROOT);
        each.setText(text);
        for (int from = each.first(), to = each.next(); to != BreakIterator.DONE; from = to, to = each.next()) {
            letters.add(text.substring(from, to));
        }
        return letters;
    }

    /** The [width] letters of a name too long for the card, moved on by [step]; the whole name when it fits. */
    static String window(String text, int width, int step) {
        List<String> letters = letters(text);
        if (letters.size() <= width) return text;
        for (int i = 0; i < 4; i++) letters.add(" ");
        StringBuilder shown = new StringBuilder();
        for (int i = 0; i < width; i++) shown.append(letters.get((step + i) % letters.size()));
        return shown.toString();
    }
}
