package app.schweizerle.extension.beeper.settings;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

import static app.schweizerle.extension.beeper.settings.Options.Draft;

/** One step per edit, including an entire slider drag or loading a complete look. */
final class History implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final int LIMIT = 32;
    private final ArrayList<HashMap<String, Object>> steps = new ArrayList<>();
    private int index;

    History(Draft start) {
        steps.add(new HashMap<>(start.data));
    }

    void record(Draft current) {
        if (steps.get(index).equals(current.data)) return;
        steps.subList(index + 1, steps.size()).clear();
        steps.add(new HashMap<>(current.data));
        if (steps.size() > LIMIT) steps.remove(0);
        index = steps.size() - 1;
    }

    boolean canUndo() { return index > 0; }
    boolean canRedo() { return index + 1 < steps.size(); }

    Draft move(int direction) {
        index = Math.max(0, Math.min(steps.size() - 1, index + direction));
        return new Draft(steps.get(index));
    }
}
