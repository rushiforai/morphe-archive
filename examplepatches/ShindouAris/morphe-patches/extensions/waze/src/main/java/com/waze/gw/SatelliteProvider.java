package com.waze.gw;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.AtomicFile;
import java.io.*;
import java.nio.charset.StandardCharsets;

/** Provider choice is exportable. Credentials are app-private and excluded from backups. */
enum SatelliteProvider {
    MAPBOX("Mapbox Satellite","satellite-mapbox.pk","https://console.mapbox.com/account/access-tokens/"),
    GOOGLE("Google Maps Satellite","satellite-google.key","https://console.cloud.google.com/apis/library/tile.googleapis.com");

    final String title, filename, console;
    private static final String PREF="satellite_provider";
    private SatelliteSource current, carSession;

    SatelliteProvider(String title,String filename,String console) {
        this.title=title;
        this.filename=filename;
        this.console=console;
    }

    static SatelliteProvider selected(SharedPreferences prefs) {
        return GOOGLE.name().equals(prefs.getString(PREF,"")) ? GOOGLE : MAPBOX;
    }

    void select(SharedPreferences prefs) {
        prefs.edit().putString(PREF,name()).apply();
    }

    boolean valid(String value) {
        return this==GOOGLE ? GoogleSatellite.valid(value) : MapboxSatellite.valid(value);
    }

    SatelliteSource create(Context context,String value) {
        return this==GOOGLE ? new GoogleSatellite(context,value) : new MapboxSatellite(value);
    }

    synchronized void forget() { current=carSession=null; }

    synchronized SatelliteSource forMap(Context context,boolean inCar) {
        // Mapbox shares compressed images. Google's session, DPI and viewport belong to one display.
        if (inCar && this==GOOGLE) {
            if (carSession==null) {
                String value=saved(context);
                if (value!=null) carSession=create(context,value);
            }
            return carSession;
        }
        if (current==null) {
            String value=saved(context);
            if (value!=null) current=create(context,value);
        }
        return current;
    }

    private AtomicFile file(Context context) {
        return new AtomicFile(new File(context.getNoBackupFilesDir(),filename));
    }

    synchronized String saved(Context context) {
        try {
            String value=new String(file(context).readFully(),StandardCharsets.US_ASCII);
            return valid(value)?value:null;
        } catch (IOException | RuntimeException ignored) { return null; }
    }

    synchronized boolean save(Context context,String value) {
        AtomicFile dest=file(context);
        forget();
        if (value==null) { dest.delete(); return !dest.getBaseFile().exists(); }
        if (!valid(value)) return false;
        FileOutputStream out=null;
        try {
            out=dest.startWrite();
            out.write(value.getBytes(StandardCharsets.US_ASCII));
            dest.finishWrite(out);
            return value.equals(saved(context));
        } catch (IOException e) {
            dest.failWrite(out);
            return false;
        }
    }
}
