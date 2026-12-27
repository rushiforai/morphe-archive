package tw.maps;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * The roads a step of a route is on, by all that Maps tells of it: the names, which are Chinese on most phones but not
 * on all, the shields, which are the same in every language, and for a ramp the text, which may be the only one to
 * tell the road. A road the step only leads towards is not one it is on.
 */
final class RouteStep {
    /** One of the names of a step (yjb): what it stands for (cjno), the name, and the address of its shield or null. */
    static final class Cue {
        final String type, name, shield;

        Cue(String type, String name, String shield) {
            this.type = type; this.name = name; this.shield = shield;
        }
    }

    private RouteStep() {}

    /** [kind] is the manoeuvre at its beginning (ccbp), [name] the one name RouteCameras goes by. */
    static RouteCameras.Road road(int from, String name, String kind, String text, List<Cue> cues) {
        Set<String> on = new LinkedHashSet<>(), not = new LinkedHashSet<>();
        for (Cue c : cues) {
            Set<String> to = c.type.equals("TYPE_TO_ROAD_NAME") || c.type.equals("TYPE_FOLLOW_ROAD_NAME") ? on : not;
            add(to, RoadNames.read(c.name));
            add(to, RoadNames.shield(c.shield));
        }
        boolean ramp = kind.equals("ON_RAMP") || kind.equals("OFF_RAMP");
        if (ramp || kind.equals("MERGE") || kind.equals("NAME_CHANGE")) {
            boolean numbered = false;
            for (String k : on) numbered |= RoadNames.numbered(k);
            if (!numbered) {
                for (String k : RoadNames.numbers(text)) if (!not.contains(k)) on.add(k);
            }
        }
        return new RouteCameras.Road(from, name, kind, new ArrayList<>(on));
    }

    private static void add(Set<String> to, String key) { if (!key.isEmpty()) to.add(key); }
}
