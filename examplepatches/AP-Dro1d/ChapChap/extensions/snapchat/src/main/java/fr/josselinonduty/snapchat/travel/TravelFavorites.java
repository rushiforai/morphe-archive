package fr.josselinonduty.snapchat.travel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import fr.josselinonduty.snapchat.Prefs;

/** Named places saved by the user for one-tap teleport in Fake Traveler. */
public final class TravelFavorites {
    public static final int MAX_PLACES = 16;

    public static final class Place {
        public final String name;
        public final double lat;
        public final double lon;

        public Place(String name, double lat, double lon) {
            this.name = name;
            this.lat = lat;
            this.lon = lon;
        }
    }

    private TravelFavorites() {}

    public static List<Place> list() {
        List<Place> out = new ArrayList<>();
        for (String raw : Prefs.getPrefsStrings(Prefs.TRAVEL_FAVORITES)) {
            Place p = decode(raw);
            if (p != null) out.add(p);
        }
        Collections.sort(out, new Comparator<Place>() {
            @Override
            public int compare(Place a, Place b) {
                return a.name.compareToIgnoreCase(b.name);
            }
        });
        return out;
    }

    private static Place decode(String raw) {
        if (raw == null) return null;
        int bar = raw.indexOf('|');
        String coords = bar < 0 ? raw : raw.substring(0, bar);
        String name = bar < 0 ? "" : raw.substring(bar + 1).trim();
        String[] parts = coords.split(",");
        if (parts.length != 2) return null;
        try {
            double lat = Double.parseDouble(parts[0].trim());
            double lon = Double.parseDouble(parts[1].trim());
            if (Double.isNaN(lat) || Double.isNaN(lon) || Math.abs(lat) > 90 || Math.abs(lon) > 180) return null;
            return new Place(sanitize(name), lat, lon);
        } catch (Throwable t) {
            return null;
        }
    }

    private static String sanitize(String name) {
        String n = name == null ? "" : name.replace('|', ' ').replace('\n', ' ').replace('\r', ' ').trim();
        if (n.isEmpty()) n = "Place";
        return n.length() > 28 ? n.substring(0, 28) : n;
    }

    private static String encode(String name, double lat, double lon) {
        return String.format(Locale.US, "%.6f,%.6f|%s", lat, lon, sanitize(name));
    }

    /** Adds a place, replacing any existing place with the same name. Returns false when full. */
    public static boolean add(String name, double lat, double lon) {
        if (Double.isNaN(lat) || Double.isNaN(lon) || Math.abs(lat) > 90 || Math.abs(lon) > 180) return false;
        String clean = sanitize(name);
        Set<String> set = new HashSet<>();
        boolean replaced = false;
        for (Place p : list()) {
            if (p.name.equalsIgnoreCase(clean)) {
                replaced = true;
                continue;
            }
            set.add(encode(p.name, p.lat, p.lon));
        }
        if (!replaced && set.size() >= MAX_PLACES) return false;
        set.add(encode(clean, lat, lon));
        Prefs.setPrefsStrings(Prefs.TRAVEL_FAVORITES, set);
        return true;
    }

    public static void remove(String name) {
        if (name == null) return;
        Set<String> set = new HashSet<>();
        for (Place p : list()) {
            if (p.name.equalsIgnoreCase(name)) continue;
            set.add(encode(p.name, p.lat, p.lon));
        }
        Prefs.setPrefsStrings(Prefs.TRAVEL_FAVORITES, set);
    }

    public static boolean exists(String name) {
        if (name == null) return false;
        for (Place p : list()) {
            if (p.name.equalsIgnoreCase(name)) return true;
        }
        return false;
    }
}
