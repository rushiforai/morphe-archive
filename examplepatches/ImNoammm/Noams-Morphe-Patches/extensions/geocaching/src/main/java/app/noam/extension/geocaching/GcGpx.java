package app.noam.extension.geocaching;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Xml;

import androidx.annotation.RequiresApi;

import org.json.JSONArray;
import org.json.JSONObject;
import org.xmlpull.v1.XmlSerializer;

import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

/** Exports a local list as a GPX file with Groundspeak's cache fields, which GPS units and c:geo read. */
@RequiresApi(29)
public final class GcGpx {
    private static final String GPX = "http://www.topografix.com/GPX/1/0";
    private static final String GS = "http://www.groundspeak.com/cache/1/0/1";

    private GcGpx() {}

    public static void export(Activity activity, String listCode) {
        new Thread(() -> {
            Uri saved = null;
            ContentResolver resolver = Utils.context().getContentResolver();
            try {
                List<JSONObject> caches = new ArrayList<>();
                int skipped = 0;
                for (JSONObject cache : saved(listCode)) {
                    if (cache.optDouble("latitude", 0) == 0 && cache.optDouble("longitude", 0) == 0) skipped++;
                    else caches.add(cache);
                }
                if (caches.isEmpty()) {
                    Utils.toast("No caches to export");
                    return;
                }
                String listName = GcLocalLists.name(listCode);
                String date = new java.text.SimpleDateFormat("yyyy-MM-dd HH.mm", java.util.Locale.US).format(new java.util.Date());
                ContentValues values = new ContentValues();
                values.put(MediaStore.Downloads.DISPLAY_NAME, listName.replaceAll("[\\\\/:*?\"<>|]", "_") + " " + date + ".gpx");
                values.put(MediaStore.Downloads.MIME_TYPE, "application/gpx+xml");
                values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/Geocaching");
                values.put(MediaStore.Downloads.IS_PENDING, 1);
                saved = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (saved == null) throw new IOException("No place to save the file");
                try (OutputStream out = resolver.openOutputStream(saved)) {
                    if (out == null) throw new IOException("File not writable");
                    write(out, listName, caches);
                }
                values.clear();
                values.put(MediaStore.Downloads.IS_PENDING, 0);
                resolver.update(saved, values, null, null);
                Utils.toast("Saved " + caches.size() + (caches.size() == 1 ? " cache" : " caches")
                    + " to Download/Geocaching" + (skipped > 0 ? " (" + skipped + " without coordinates left out)" : ""));

                Intent send = new Intent(Intent.ACTION_SEND).setType("application/gpx+xml")
                    .putExtra(Intent.EXTRA_STREAM, saved).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                send.setClipData(android.content.ClipData.newRawUri(null, saved));
                Utils.runOnMain(() -> {
                    if (!activity.isFinishing()) activity.startActivity(Intent.createChooser(send, "Share GPX"));
                });
            } catch (Throwable t) {
                if (saved != null) resolver.delete(saved, null, null);
                Utils.logError("GPX export failed", t);
                Utils.toast("Couldn't export the list");
            }
        }).start();
    }

    private static List<JSONObject> saved(String listCode) {
        List<JSONObject> caches = new ArrayList<>();
        List<String> members = GcLocalLists.caches(listCode);
        if (members == null) {
            JSONArray all = GcOfflineStore.all();
            for (int i = 0; i < all.length(); i++) caches.add(all.optJSONObject(i));
        } else {
            for (String code : members) {
                JSONObject cache = GcOfflineStore.load(code);
                if (cache != null) caches.add(cache);
            }
        }
        return caches;
    }

    private static void write(OutputStream out, String listName, List<JSONObject> caches) throws IOException {
        XmlSerializer xml = Xml.newSerializer();
        xml.setOutput(out, "UTF-8");
        xml.startDocument("UTF-8", null);
        xml.setPrefix("", GPX);
        xml.setPrefix("groundspeak", GS);
        xml.startTag(GPX, "gpx").attribute(null, "version", "1.0").attribute(null, "creator", "Geocaching");
        tag(xml, GPX, "name", listName);
        for (JSONObject cache : caches) {
            String code = cache.optString("code"), name = cache.optString("name", code);
            String type = typeName(cache.optInt("geocacheType", 2)), owner = cache.optString("owner", "");
            xml.startTag(GPX, "wpt")
                .attribute(null, "lat", String.valueOf(cache.optDouble("latitude", 0)))
                .attribute(null, "lon", String.valueOf(cache.optDouble("longitude", 0)));
            String placed = cache.optString("placedDate", "");
            if (!placed.isEmpty()) tag(xml, GPX, "time", placed);
            tag(xml, GPX, "name", code);
            tag(xml, GPX, "desc", name + " by " + owner + ", " + type);
            tag(xml, GPX, "url", "https://coord.info/" + code);
            tag(xml, GPX, "urlname", name);
            tag(xml, GPX, "sym", "Geocache");
            tag(xml, GPX, "type", "Geocache|" + type);

            xml.startTag(GS, "cache").attribute(null, "available", "True").attribute(null, "archived", "False");
            tag(xml, GS, "name", name);
            tag(xml, GS, "placed_by", owner);
            tag(xml, GS, "owner", owner);
            tag(xml, GS, "type", type);
            tag(xml, GS, "container", sizeName(cache.optInt("containerType", 8)));
            JSONArray attributes = cache.optJSONArray("attributes");
            if (attributes != null && attributes.length() > 0) {
                xml.startTag(GS, "attributes");
                for (int i = 0; i < attributes.length(); i++) {
                    int id = attributes.optInt(i);
                    xml.startTag(GS, "attribute").attribute(null, "id", String.valueOf(Math.abs(id)))
                        .attribute(null, "inc", id > 0 ? "1" : "0")
                        .text(GcOfflineStore.attributeName(Math.abs(id))).endTag(GS, "attribute");
                }
                xml.endTag(GS, "attributes");
            }
            tag(xml, GS, "difficulty", rating(cache.optDouble("difficulty", 1)));
            tag(xml, GS, "terrain", rating(cache.optDouble("terrain", 1)));
            html(xml, "short_description", cache.optString("shortDescription", ""));
            html(xml, "long_description", cache.optString("longDescription", ""));
            tag(xml, GS, "encoded_hints", cache.optString("hint", ""));
            xml.endTag(GS, "cache");
            xml.endTag(GPX, "wpt");
        }
        xml.endTag(GPX, "gpx");
        xml.endDocument();
    }

    private static void tag(XmlSerializer xml, String namespace, String name, String value) throws IOException {
        xml.startTag(namespace, name).text(clean(value)).endTag(namespace, name);
    }

    /** The saved descriptions carry their images inside; those would make the file huge, so they're left out. */
    private static void html(XmlSerializer xml, String name, String value) throws IOException {
        xml.startTag(GS, name).attribute(null, "html", "True")
            .text(clean(value.replaceAll("<img\\b[^>]*?\\bsrc\\s*=\\s*['\"]data:[^>]*>", ""))).endTag(GS, name);
    }

    /** Drops the control characters XML can't hold. */
    private static String clean(String value) {
        return value.replaceAll("[\\x00-\\x08\\x0B\\x0C\\x0E-\\x1F\\uFFFE\\uFFFF]", "");
    }

    private static String rating(double value) {
        return value == Math.floor(value) ? String.valueOf((int) value) : String.valueOf(value);
    }

    private static String typeName(int id) {
        switch (id) {
            case 2: return "Traditional Cache";
            case 3: return "Multi-cache";
            case 4: return "Virtual Cache";
            case 5: return "Letterbox Hybrid";
            case 6: return "Event Cache";
            case 11: return "Webcam Cache";
            case 13: return "Cache In Trash Out Event";
            case 137: return "Earthcache";
            case 453: return "Mega-Event Cache";
            case 3653: return "Community Celebration Event";
            case 1858: return "Wherigo Cache";
            case 7005: return "Giga-Event Cache";
            default: return "Unknown Cache";
        }
    }

    private static String sizeName(int id) {
        switch (id) {
            case 1: return "Not chosen";
            case 2: return "Micro";
            case 3: return "Regular";
            case 4: return "Large";
            case 5: return "Virtual";
            case 8: return "Small";
            default: return "Other";
        }
    }
}
