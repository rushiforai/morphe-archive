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
    /** Maps' name for a route's first step, which is the start itself. */
    private static final String START = "DEPART";
    /** The most of Maps' words for the start; longer ones are untested on these displays. */
    private static final int WORDS_LENGTH = 120;

    /** One reading. The road's name goes to the car's screens only, never into the log or the report. */
    static final class Turn {
        /** Maps' names, such as TURN and SIDE_LEFT; "" when Maps has no next step. */
        final String type, side;
        /** Maps' numbers: 1 unknown, 2 slight, 3 normal, 4 sharp, 5 keep, 6 U-turn, 7 straight. */
        final int sharpness;
        /** The roundabout's exit, below 1 when unknown. */
        final int exit;
        /** Whether the traffic keeps left there, so a roundabout goes clockwise. */
        final boolean leftTraffic;
        /** Meters to the turn, or at the start of the trip to the next destination ({@link #read}), and to the next destination
         * with its seconds; negative when unknown. */
        final int meters, tripMeters, tripSeconds;
        /** The road the turn leads to; where the trip starts, Maps' words for it, such as "Head east". */
        final String road;
        /** Whether the car is on this route now, and whether it ever was: false in the parking space where the trip starts. */
        final boolean onRoute, beenOnRoute;

        Turn(String type, String side, int sharpness, int exit, boolean leftTraffic, int meters, String road, int tripMeters, int tripSeconds,
                boolean onRoute, boolean beenOnRoute) {
            this.type = type;
            this.side = side;
            this.sharpness = sharpness;
            this.exit = exit;
            this.leftTraffic = leftTraffic;
            this.meters = meters;
            this.road = road;
            this.tripMeters = tripMeters;
            this.tripSeconds = tripSeconds;
            this.onRoute = onRoute;
            this.beenOnRoute = beenOnRoute;
        }

        /** Whether there is an arrow with a distance to show. */
        boolean shows() {
            return !type.isEmpty() && meters >= 0;
        }

        /** Whether the driver left the route: its last arrow is wrong from then on. */
        boolean offRoute() {
            return beenOnRoute && !onRoute;
        }

        int icon() {
            return TurnReader.icon(type, side, sharpness, exit, leftTraffic);
        }
    }

    // Maps' members, looked up once per process.
    private static final class Names {
        final Class<?> guidance;
        final Method state, tripSeconds, cue, cueName;
        final Field step, meters, tripMeters, allMeters, onRoute, beenOnRoute, type, side, sharpness, exit, traffic, text;

        Names(Class<?> guidance, String guidanceNames, String stepNames) throws ReflectiveOperationException {
            String[] of = guidanceNames.split(" "), in = stepNames.split(" ");
            if (of.length != 8 || in.length != 8) throw new NoSuchFieldException("names " + of.length + "/" + in.length);
            this.guidance = guidance;
            state = method(guidance, of[0]);
            Class<?> states = state.getReturnType();
            step = field(states, of[1]);
            meters = field(states, of[2]);
            tripMeters = field(states, of[3]);
            tripSeconds = method(states, of[4]);
            onRoute = field(states, of[5]);
            beenOnRoute = field(states, of[6]);
            allMeters = field(states, of[7]);
            Class<?> steps = step.getType();
            type = field(steps, in[0]);
            side = field(steps, in[1]);
            sharpness = field(steps, in[2]);
            exit = field(steps, in[3]);
            cue = method(steps, in[4]);
            cueName = method(cue.getReturnType(), in[5]);
            traffic = field(steps, in[6]);
            text = field(steps, in[7]);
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
        String type = step == null ? "" : name(found.type.get(step)), road = "";
        int meters = found.meters.getInt(state), tripMeters = found.tripMeters.getInt(state);
        if (type.equals(START) && meters >= 0) {
            // The start is 0 m away, which tells the driver nothing: the way to the next destination does, and what Maps says
            // there. Only with a distance to the step: without one the other two are not known either, and the way to the end
            // of the route is then a wrong number above 0, as Maps adds the length after the first stop to it.
            int way = tripMeters > 0 ? tripMeters : found.allMeters.getInt(state);
            if (way > 0) meters = way;
            Object text = found.text.get(step);
            if (text != null) road = text.toString().replaceAll("\\s+", " ").trim();
            if (road.length() > WORDS_LENGTH) road = road.substring(0, WORDS_LENGTH).trim();
        }
        if (step != null && road.isEmpty()) {
            Object cue = found.cue.invoke(step);
            Object name = cue == null ? null : found.cueName.invoke(cue);
            if (name != null) road = name.toString().trim();
        }
        return new Turn(type, step == null ? "" : name(found.side.get(step)),
                step == null ? 0 : found.sharpness.getInt(step), step == null ? 0 : found.exit.getInt(step),
                step != null && name(found.traffic.get(step)).equals("LEFT"), meters, road, tripMeters, seconds(found.tripSeconds, state),
                found.onRoute.getBoolean(state), found.beenOnRoute.getBoolean(state));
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

    /**
     * The arrow's number: its pictures as read off a Sealion 7's windshield. The turn card takes the same numbers as far as
     * known: an owner's card showed a U-turn and a left at a roundabout where it was most likely given 14 and 16.
     */
    static int icon(String type, String side, int sharpness, int exit, boolean leftTraffic) {
        boolean left = side.equals("SIDE_LEFT"), right = side.equals("SIDE_RIGHT");
        if (type.startsWith("DESTINATION")) return 12;
        if (type.startsWith("FERRY")) return 58;
        if (type.startsWith("ROUNDABOUT")) return roundabout(left, right, sharpness, exit, leftTraffic);
        if (type.equals("UTURN")) return right ? 14 : 7;
        // Straight on in Maps too, whatever side they carry.
        if (type.equals("STRAIGHT") || type.equals("NAME_CHANGE") || type.equals(START) || !left && !right) return 8;
        switch (type) {
            case "FORK":
            case "MERGE":
                return left ? 59 : 60;
            case "ON_RAMP":
                return left ? 3 : 4;
            case "OFF_RAMP":
                return left ? 51 : 53;
            default:
        }
        switch (sharpness) {
            case 2:
                return left ? 3 : 4;
            case 4:
                return left ? 5 : 6;
            case 5:
                return left ? 59 : 60;
            case 6:
                return left ? 7 : 14;
            case 7:
                return 8;
            default:
                return left ? 1 : 2;
        }
    }

    // By the way out, as Maps draws its own roundabouts, and by the side of the traffic; Maps does not tell the way out of
    // every one: then the exit's number, as if the exits were a quarter turn apart.
    private static int roundabout(boolean left, boolean right, int sharpness, int exit, boolean leftTraffic) {
        // In eighths of a turn: 0 straight on, to the right above it, to the left below it, 4 back.
        int way;
        if (sharpness == 6) way = 4;
        else if (sharpness == 7) way = 0;
        else if (sharpness > 1 && (left || right)) way = (sharpness == 4 ? 3 : sharpness == 3 ? 2 : 1) * (left ? -1 : 1);
        else if (exit > 0) way = Math.max(-3, Math.min(3, 2 * (2 - exit))) * (leftTraffic ? -1 : 1);
        else way = left ? -2 : right ? 2 : 0;
        if (leftTraffic) return new int[]{44, 20, 45, 22, 47, 21, 46, 23}[way + 3];
        return new int[]{16, 16, 16, 18, 62, 17, 61, 19}[way + 3];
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
