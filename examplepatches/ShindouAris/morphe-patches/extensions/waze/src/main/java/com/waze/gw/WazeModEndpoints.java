package com.waze.gw;

/** Public service shared by OTA and signed dataset clients. */
final class WazeModEndpoints {
    static final String PRIMARY = "https://wazemod.io.vn";

    private WazeModEndpoints() { }

    /** Older settings backups may still contain the retired OTA host. */
    static String forConfiguredBase(String configured) {
        String value = configured == null ? "" : configured.trim();
        while (value.endsWith("/")) value = value.substring(0, value.length() - 1);
        if (value.isEmpty() || PRIMARY.equalsIgnoreCase(value)) return PRIMARY;
        try {
            if ("wazemod.chisadin.id.vn".equalsIgnoreCase(new java.net.URL(value).getHost()))
                return PRIMARY;
        } catch (java.net.MalformedURLException ignored) {
            // Leave invalid developer overrides to the update check's usual error handling.
        }
        return value;
    }
}
