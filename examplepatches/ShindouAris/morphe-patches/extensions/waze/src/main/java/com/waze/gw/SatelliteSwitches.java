package com.waze.gw;

import android.content.SharedPreferences;

/** Display preferences only. Provider and credentials are shared. */
final class SatelliteSwitches {
    private SatelliteSwitches() { }
    private static final String ENABLED="satellite_enabled";
    private static final String AUTO_ENABLED="aa_satellite_enabled";

    static boolean enabled(SharedPreferences prefs,boolean inCar) {
        boolean phoneEnabled=prefs.getBoolean(ENABLED,false);
        return inCar?prefs.getBoolean(AUTO_ENABLED,phoneEnabled):phoneEnabled;
    }

    static void setEnabled(SharedPreferences prefs,boolean inCar,boolean on) {
        // Snapshot the previous shared switch before changing either display, even on first use.
        SharedPreferences.Editor edit=prefs.edit();
        if (!inCar && !prefs.contains(AUTO_ENABLED))
            edit.putBoolean(AUTO_ENABLED,enabled(prefs,true));
        edit.putBoolean(inCar?AUTO_ENABLED:ENABLED,on).apply();
    }

    static void disableBoth(SharedPreferences prefs) {
        prefs.edit().putBoolean(ENABLED,false).putBoolean(AUTO_ENABLED,false).apply();
    }
}
