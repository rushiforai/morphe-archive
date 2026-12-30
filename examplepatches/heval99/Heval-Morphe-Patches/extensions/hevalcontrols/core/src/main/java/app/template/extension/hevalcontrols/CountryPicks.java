package app.template.extension.hevalcontrols;

import java.util.Collections;
import java.util.Set;

/**
 * What the user picked in an app's country lists (2026-12-24), read once per filtered list: the countries and whole
 * continents of "Hide countries", whether that list is turned around ("Only show picked countries"), and the picks for
 * one sport. {@link Continents} has the groups.
 */
public final class CountryPicks {
    /** Nothing is picked, or the patch is not in. */
    public static final CountryPicks NONE = new CountryPicks(Collections.<String>emptySet(), false, Collections.<String>emptySet());

    private final Set<String> picked, inSport;
    /** Everything but the picks goes. Never while nothing is picked: that would hide every match. */
    public final boolean only;

    public CountryPicks(Set<String> picked, boolean only, Set<String> inSport) {
        this.picked = picked;
        this.only = only && !picked.isEmpty();
        this.inSport = inSport;
    }

    /** The picks of {@code listId}; {@code sportListId} is its list for one sport, or null. */
    public static CountryPicks read(String listId, String sportListId) {
        // Turning the list around changes both at once; a change in between must not mix them up.
        boolean only;
        Set<String> picked;
        do {
            only = HevalSettings.isOnly(listId);
            picked = HevalSettings.getHidden(listId);
        } while (only != HevalSettings.isOnly(listId));
        Set<String> inSport = sportListId == null ? Collections.<String>emptySet() : HevalSettings.getHidden(sportListId);
        return picked.isEmpty() && inSport.isEmpty() ? NONE : new CountryPicks(picked, only, inSport);
    }

    /** Whether nothing is hidden. */
    public boolean none() {
        return picked.isEmpty() && inSport.isEmpty();
    }

    /**
     * Whether matches of country {@code key} go. {@code group} is its {@link Continents} group, null while unknown;
     * {@code sport} the sport's slug, or null. Turned around, only countries go: international competitions, tours and
     * what can't be told stay.
     */
    public boolean hides(String key, String group, String sport) {
        if (key == null) return false;
        boolean named = picked.contains(key) || group != null && picked.contains(HevalSettings.groupKey(group));
        if (only ? !named && Continents.isCountry(group) : named) return true;
        return sport != null && !inSport.isEmpty() && (inSport.contains(Continents.sportKey(sport, key))
                || group != null && inSport.contains(HevalSettings.groupKey(sport + '/' + group)));
    }

    /**
     * The same for a search: the user looks for something, so there the turned around list hides nothing.
     */
    public boolean hidesInSearch(String key, String group, String sport) {
        return only ? new CountryPicks(Collections.<String>emptySet(), false, inSport).hides(key, group, sport) : hides(key, group, sport);
    }
}
