package app.template.extension.ninjavpn;

import android.content.Context;
import app.template.extension.shared.settings.MorpheSettings;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import java.util.regex.Pattern;

/**
 * Persistence and pure list logic for Ninja VPN server customisation.
 *
 * <p>Every Android-touching method fails open: a missing preference store, a renamed
 * obfuscated field or malformed saved value must never take the VPN down.
 */
public final class NinjaFavourites {
    private static final Pattern ISO = Pattern.compile("[A-Z]{2}");
    private static final String COUNTRY_CLASS = "app.ninjavpn.android.vpn.parcels.Country";
    private static final String PANEL_CLASS = "app.ninjavpn.android.app.Panel$Type";

    private NinjaFavourites() {
    }

    // ------------------------------------------------------------- lifecycle

    public static void init(Context context) {
        try {
            MorpheSettings.init(context, NinjaSettings.definitions());
            migrateLegacyFavourite();
            NinjaSettingsStatus.enable(NinjaSettings.FAVOURITE_COUNTRIES);
            NinjaSettingsStatus.enable(NinjaSettings.HIDDEN_COUNTRIES);
        } catch (Throwable ignored) {
            // Fail open: stock server order and no native controls.
        }
    }

    /** The old single-favourite key is imported once and then cleared. */
    private static void migrateLegacyFavourite() {
        String legacy = readString(NinjaSettings.FAVOURITE_COUNTRY, "");
        if (legacy.isEmpty()) return;
        List<String> existing = parseCodes(readString(NinjaSettings.FAVOURITE_COUNTRIES, ""));
        if (existing.isEmpty()) {
            writeString(
                    NinjaSettings.FAVOURITE_COUNTRIES,
                    serialiseCodes(Collections.singletonList(legacy)));
        }
        // Only clear the legacy key once the new key really holds a value.
        if (!parseCodes(readString(NinjaSettings.FAVOURITE_COUNTRIES, "")).isEmpty()) {
            writeString(NinjaSettings.FAVOURITE_COUNTRY, "");
        }
    }

    // ------------------------------------------------------------ persisted

    public static List<String> favouriteCountries() {
        return parseCodes(readString(NinjaSettings.FAVOURITE_COUNTRIES, ""));
    }

    public static List<String> hiddenCountries() {
        return parseCodes(readString(NinjaSettings.HIDDEN_COUNTRIES, ""));
    }

    public static boolean nativeControlsEnabled() {
        return readBoolean(NinjaSettings.NATIVE_CONTROLS, true);
    }

    public static boolean hideProServersEnabled() {
        return readBoolean(NinjaSettings.HIDE_PRO_SERVERS, true);
    }

    public static List<String> toggleFavourite(String code) {
        String normalised = normalise(code);
        List<String> favourites = favouriteCountries();
        if (normalised.isEmpty()) return favourites;
        List<String> hidden = hiddenCountries();
        if (favourites.contains(normalised)) {
            favourites.remove(normalised);
        } else {
            favourites.add(normalised);
            hidden.remove(normalised);
        }
        writeList(NinjaSettings.FAVOURITE_COUNTRIES, favourites);
        writeList(NinjaSettings.HIDDEN_COUNTRIES, hidden);
        return favourites;
    }

    public static List<String> toggleHidden(String code) {
        String normalised = normalise(code);
        List<String> hidden = hiddenCountries();
        if (normalised.isEmpty()) return hidden;
        List<String> favourites = favouriteCountries();
        if (hidden.contains(normalised)) {
            hidden.remove(normalised);
        } else {
            hidden.add(normalised);
            favourites.remove(normalised);
        }
        writeList(NinjaSettings.HIDDEN_COUNTRIES, hidden);
        writeList(NinjaSettings.FAVOURITE_COUNTRIES, favourites);
        return hidden;
    }

    public static void setFavourites(List<String> codes) {
        List<String> favourites = parseCodes(join(codes));
        List<String> hidden = hiddenCountries();
        hidden.removeAll(favourites);
        writeList(NinjaSettings.FAVOURITE_COUNTRIES, favourites);
        writeList(NinjaSettings.HIDDEN_COUNTRIES, hidden);
    }

    public static void setHidden(List<String> codes) {
        List<String> hidden = parseCodes(join(codes));
        List<String> favourites = favouriteCountries();
        favourites.removeAll(hidden);
        writeList(NinjaSettings.HIDDEN_COUNTRIES, hidden);
        writeList(NinjaSettings.FAVOURITE_COUNTRIES, favourites);
    }

    public static void clearCustomisations() {
        writeString(NinjaSettings.FAVOURITE_COUNTRIES, "");
        writeString(NinjaSettings.HIDDEN_COUNTRIES, "");
    }

    private static String readString(String key, String fallback) {
        try {
            String value = MorpheSettings.effectiveString(key, fallback);
            return value == null ? fallback : value;
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static boolean readBoolean(String key, boolean fallback) {
        try {
            return MorpheSettings.effectiveBoolean(key, fallback);
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static void writeString(String key, String value) {
        try {
            MorpheSettings.setString(key, value == null ? "" : value);
        } catch (Throwable ignored) {
        }
    }

    private static void writeList(String key, List<String> value) {
        writeString(key, serialiseCodes(value));
    }

    // ---------------------------------------------------------- pure logic

    public static List<String> parseCodes(String raw) {
        LinkedHashSet<String> codes = new LinkedHashSet<>();
        if (raw != null) {
            for (String part : raw.split(",")) {
                String code = normalise(part);
                if (!code.isEmpty()) codes.add(code);
            }
        }
        return new ArrayList<>(codes);
    }

    public static String serialiseCodes(List<String> codes) {
        return String.join(",", parseCodes(join(codes)));
    }

    private static String join(List<String> codes) {
        if (codes == null || codes.isEmpty()) return "";
        StringBuilder builder = new StringBuilder();
        for (String code : codes) {
            if (builder.length() > 0) builder.append(',');
            builder.append(code == null ? "" : code);
        }
        return builder.toString();
    }

    public static String normalise(String code) {
        if (code == null) return "";
        String value = code.trim().toUpperCase(Locale.US);
        return ISO.matcher(value).matches() ? value : "";
    }

    /** Moves every saved favourite to the front, last favourite outermost. */
    public static void pin(List countries) {
        pinCountries(countries, favouriteCountries());
    }

    /** Backwards-compatible single-favourite core used by older tests. */
    public static void pinCountry(List countries, String favourite) {
        pinCountries(countries, Collections.singletonList(favourite));
    }

    public static void pinCountries(List countries, List<String> favourites) {
        if (countries == null || favourites == null) return;
        List<String> ordered = parseCodes(join(favourites));
        for (int i = ordered.size() - 1; i >= 0; i--) {
            String wanted = ordered.get(i);
            for (int j = 0; j < countries.size(); j++) {
                if (wanted.equalsIgnoreCase(countryCode(countries.get(j)))) {
                    countries.add(0, countries.remove(j));
                    break;
                }
            }
        }
    }

    /**
     * Removes hidden countries and pins favourites in saved order without disturbing
     * {@code CARD}/{@code DASH}/{@code GAPS}/{@code FOOT} panel markers.
     */
    public static void arrangeInPlace(List items, List<String> favourites, List<String> hidden) {
        arrangeInPlace(
                items,
                favourites,
                hidden,
                NinjaFavourites::isAppCountry,
                NinjaFavourites::isAppPanelType);
    }

    /** Testable core with explicit classifiers (the production list is obfuscated). */
    public static void arrangeInPlace(
            List items,
            List<String> favourites,
            List<String> hidden,
            Predicate<Object> isCountry,
            BiPredicate<Object, String> isPanel) {
        if (items == null || isCountry == null || isPanel == null) return;
        List<String> orderedFavourites = parseCodes(join(favourites));
        Set<String> hiddenSet = new LinkedHashSet<>(parseCodes(join(hidden)));
        Map<String, Object> pinned = new LinkedHashMap<>();

        for (Iterator iterator = items.iterator(); iterator.hasNext(); ) {
            Object item = iterator.next();
            if (!isCountry.test(item)) continue;
            String code = countryCode(item);
            if (code == null) continue;
            if (hiddenSet.contains(code)) {
                iterator.remove();
            } else if (orderedFavourites.contains(code)) {
                if (!pinned.containsKey(code)) pinned.put(code, item);
                iterator.remove();
            }
        }

        int insertAt = 0;
        for (int index = 0; index < items.size(); index++) {
            if (isPanel.test(items.get(index), "CARD")) insertAt = index + 1;
        }
        while (insertAt < items.size() && isPanel.test(items.get(insertAt), "DASH")) {
            insertAt++;
        }

        int offset = 0;
        for (String code : orderedFavourites) {
            Object country = pinned.get(code);
            if (country != null) {
                items.add(insertAt + offset, country);
                offset++;
            }
        }
    }

    /** Removes servers whose edge manifest entry is marked premium/Pro. */
    public static void filterProServersInPlace(List items) {
        filterProServersInPlace(
                items,
                NinjaFavourites::isAppCountry,
                NinjaFavourites::isAppProCountry);
    }

    /** Testable core: removes items that are both countries and Pro. */
    public static void filterProServersInPlace(
            List items,
            Predicate<Object> isCountry,
            Predicate<Object> isPro) {
        if (items == null || isCountry == null || isPro == null) return;
        for (Iterator iterator = items.iterator(); iterator.hasNext(); ) {
            Object item = iterator.next();
            if (isCountry.test(item) && isPro.test(item)) iterator.remove();
        }
    }

    /** Reads Country.G (the server's premium flag) by reflection; false if absent. */
    public static boolean isProCountry(Object country) {
        if (country == null) return false;
        try {
            Object value = country.getClass().getField("G").get(country);
            return value instanceof Boolean && (Boolean) value;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isAppProCountry(Object item) {
        return isAppCountry(item) && isProCountry(item);
    }

    /** Reads the ISO code from Country.f by reflection; null when the field moved. */
    public static String countryCode(Object country) {
        if (country == null) return null;
        try {
            Object code = country.getClass().getField("f").get(country);
            return code == null ? null : String.valueOf(code);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean isAppCountry(Object item) {
        return item != null && item.getClass().getName().equals(COUNTRY_CLASS);
    }

    private static boolean isAppPanelType(Object item, String name) {
        return item != null
                && item.getClass().getName().equals(PANEL_CLASS)
                && name.equals(String.valueOf(item));
    }
}
