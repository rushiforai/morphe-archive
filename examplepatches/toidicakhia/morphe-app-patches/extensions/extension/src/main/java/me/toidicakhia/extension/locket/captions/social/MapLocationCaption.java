/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 */
package me.toidicakhia.extension.locket.captions.social;

import java.math.BigDecimal;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;
import java.util.regex.Pattern;

/** A user-authored map link/coordinate caption; never fetches a map or location. */
public final class MapLocationCaption {
    static final int MAX_URL_LENGTH = 2048;
    static final int MAX_LABEL_LENGTH = 80;
    static final int MAX_COORDINATE_LENGTH = 32;
    private static final Pattern DECIMAL = Pattern.compile("[+-]?(?:[0-9]+(?:\\.[0-9]+)?|\\.[0-9]+)");
    private static final BigDecimal MIN_LATITUDE = new BigDecimal("-90");
    private static final BigDecimal MAX_LATITUDE = new BigDecimal("90");
    private static final BigDecimal MIN_LONGITUDE = new BigDecimal("-180");
    private static final BigDecimal MAX_LONGITUDE = new BigDecimal("180");

    private MapLocationCaption() {}

    public static final class Spec {
        public final String url;
        public final String latitude;
        public final String longitude;
        public final String label;

        public Spec(String url, String latitude, String longitude, String label) {
            this.url = url;
            this.latitude = latitude;
            this.longitude = longitude;
            this.label = label;
        }
    }

    public static final class Value {
        final String url;
        final String latitude;
        final String longitude;
        final String label;

        Value(String url, String latitude, String longitude, String label) {
            this.url = url;
            this.latitude = latitude;
            this.longitude = longitude;
            this.label = label;
        }

        public String id() {
            return LocketSocialCaptions.MAP_ID;
        }

        /** The complete user content is visible; do not replace it with a shortened preview. */
        public String text() {
            StringBuilder text = new StringBuilder();
            if (label != null) {
                text.append(label).append(" • ");
            }
            if (latitude != null) {
                text.append(latitude).append(", ").append(longitude).append('\n');
            } else if (label != null) {
                text.append("Map\n");
            } else {
                text.append("Open map\n");
            }
            return text.append(url).toString();
        }
    }

    /** Returns null for incomplete or invalid input, preserving stock behavior. */
    public static Value create(Spec spec) {
        if (spec == null) {
            return null;
        }
        String url = trim(spec.url);
        String latitudeText = trim(spec.latitude);
        String longitudeText = trim(spec.longitude);
        String label = trim(spec.label);
        if (url.length() > MAX_URL_LENGTH
                || hasControl(label) || label.codePointCount(0, label.length()) > MAX_LABEL_LENGTH) {
            return null;
        }
        BigDecimal latitude = coordinate(latitudeText, MIN_LATITUDE, MAX_LATITUDE);
        BigDecimal longitude = coordinate(longitudeText, MIN_LONGITUDE, MAX_LONGITUDE);
        if ((latitudeText.isEmpty() != longitudeText.isEmpty())
                || (!latitudeText.isEmpty() && (latitude == null || longitude == null))) {
            return null;
        }
        if (latitudeText.isEmpty()) {
            if (url.isEmpty() || !validUrl(url)) {
                return null;
            }
        } else {
            latitudeText = latitude.stripTrailingZeros().toPlainString();
            longitudeText = longitude.stripTrailingZeros().toPlainString();
        }
        if (url.isEmpty()) {
            return new Value(
                    "https://www.google.com/maps/search/?api=1&query="
                            + latitudeText + "%2C" + longitudeText,
                    latitudeText,
                    longitudeText,
                    label.isEmpty() ? null : label);
        }
        if (!validUrl(url)) {
            return null;
        }
        return new Value(
                url,
                latitudeText.isEmpty() ? null : latitudeText,
                longitudeText.isEmpty() ? null : longitudeText,
                label.isEmpty() ? null : label);
    }

    private static BigDecimal coordinate(String value, BigDecimal minimum, BigDecimal maximum) {
        if (value.isEmpty()) {
            return null;
        }
        if (value.length() > MAX_COORDINATE_LENGTH || !DECIMAL.matcher(value).matches()) {
            return null;
        }
        try {
            BigDecimal decimal = new BigDecimal(value);
            return decimal.compareTo(minimum) >= 0 && decimal.compareTo(maximum) <= 0
                    ? decimal : null;
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    /** Accept ordinary web map URLs and Android's geo: form, without resolving them. */
    private static boolean validUrl(String value) {
        if (value.isEmpty() || hasControl(value)
                || value.codePointCount(0, value.length()) > MAX_URL_LENGTH) {
            return false;
        }
        try {
            URI uri = new URI(value);
            if (!uri.isAbsolute() || uri.getRawFragment() != null && uri.getFragment() == null) {
                return false;
            }
            String scheme = uri.getScheme().toLowerCase(Locale.ROOT);
            if ("geo".equals(scheme)) {
                return uri.getSchemeSpecificPart() != null && !uri.getSchemeSpecificPart().isEmpty();
            }
            if (!"https".equals(scheme) && !"http".equals(scheme)) {
                return false;
            }
            return uri.getHost() != null && !uri.getHost().isEmpty() && uri.getUserInfo() == null;
        } catch (URISyntaxException ignored) {
            return false;
        }
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private static boolean hasControl(String value) {
        for (int index = 0; index < value.length();) {
            int codePoint = value.codePointAt(index);
            if (Character.isISOControl(codePoint)) {
                return true;
            }
            index += Character.charCount(codePoint);
        }
        return false;
    }
}
