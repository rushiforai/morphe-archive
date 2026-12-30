package app.template.extension.hevalcontrols;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * The {@link CompetitionKinds} groups of one list of competitions: what each list of the app said about a competition, and
 * whether its whole group is picked. Kept for the process; {@link #report} also saves it for the picker and the next start.
 */
public final class CompetitionGroups {
    /** At most this many remembered competitions; the longest unused go first. */
    private static final int MAX_REMEMBERED = 4096;

    private final String listId;
    private final Map<String, String> groups = new LinkedHashMap<String, String>(256, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
            return size() > MAX_REMEMBERED;
        }
    };
    private Set<String> lastHidden;
    private boolean lastPicked;

    public CompetitionGroups(String listId) {
        this.listId = listId;
    }

    /** The group of competition {@code key} that this or an earlier process found out, or null. */
    public String of(String key) {
        if (key == null) return null;
        synchronized (groups) {
            String group = groups.get(key);
            if (group != null) return group;
        }
        return HevalSettings.optionGroup(listId, key);
    }

    /**
     * Notes that {@code key} looks like {@code now} in {@code sport} (null in an app with one sport) and returns its
     * group, which stays the earlier one when that was better founded.
     */
    public String learn(String key, String sport, CompetitionKinds.Kind now) {
        String before = of(key);
        String prefix = sport == null ? "" : sport + '/';
        String kind = before != null && before.startsWith(prefix) ? before.substring(prefix.length()) : null;
        if (!CompetitionKinds.better(kind, now)) return before;
        String group = prefix + now.kind;
        synchronized (groups) {
            groups.put(key, group);
        }
        return group;
    }

    /** Saves the group of {@code key}, so the picker sorts it. */
    public void report(String key) {
        HevalSettings.reportOptionGroup(listId, key, of(key));
    }

    /** Whether any whole group is among the picks; remembered per set, which the settings replace on a change. */
    public boolean anyPicked(Set<String> hidden) {
        if (hidden == null || hidden.isEmpty()) return false;
        synchronized (this) {
            if (hidden != lastHidden) {
                boolean any = false;
                for (String key : hidden) if (key.startsWith(HevalSettings.GROUP_KEY)) any = true;
                lastPicked = any;
                lastHidden = hidden;
            }
            return lastPicked;
        }
    }

    /** Whether the whole group of competition {@code key} is picked; false while its group is unknown. */
    public boolean isPicked(Set<String> hidden, String key) {
        if (!anyPicked(hidden)) return false;
        String group = of(key);
        return group != null && hidden.contains(HevalSettings.groupKey(group));
    }
}
