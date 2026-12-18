package app.morphe.extension.chmate;

import android.content.Context;
import android.util.Log;
import android.util.Xml;
import java.io.File;
import java.io.FileInputStream;
import java.io.StringWriter;
import java.io.Writer;
import java.util.ArrayList;
import java.util.List;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlSerializer;

/** Uses Sync2ch's history group so that unstarred threads never enter the favorites group. */
public final class Sync2chHistory {
    static final String KEY = "sync2chIncludeUnstarredHistory";
    private static final String GROUP = "history";
    private static final int LIMIT = 500;

    public static void write(Writer output) {
        Context context = Haiagaru.applicationContextForExtension();
        if (context == null || !FeatureSwitches.enabled(KEY, false)) return;
        java.util.Set<String> selected = Sync2chBoards.selection(context);
        StringWriter buffer = new StringWriter();
        try {
            XmlSerializer xml = Xml.newSerializer();
            xml.setOutput(buffer);
            xml.startTag(null, "thread_group").attribute(null, "category", GROUP);
            for (SikiSyncSnapshot.Entry row : SikiSyncSnapshot.snapshotRows(context, true, LIMIT)) {
                if (!Sync2chBoards.allows(selected, row.url)) continue;
                String read = Integer.toString(Math.max(0, row.readCount));
                xml.startTag(null, "thread").attribute(null, "url", row.url)
                        .attribute(null, "title", row.title).attribute(null, "count", read)
                        .attribute(null, "now", read).attribute(null, "read", read).endTag(null, "thread");
            }
            xml.endTag(null, "thread_group");
            xml.flush();
        } catch (Exception error) {
            Log.w("HaiagaruSync2ch", "Cannot prepare unstarred history", error);
            return;
        }
        try {
            output.write(buffer.toString());
        } catch (java.io.IOException error) {
            throw new java.io.UncheckedIOException(error);
        }
    }

    public static void receive(File response) {
        Context context = Haiagaru.applicationContextForExtension();
        if (context == null || !FeatureSwitches.enabled(KEY, false) || response.length() > 8 * 1024 * 1024) return;
        java.util.Set<String> selected = Sync2chBoards.selection(context);
        List<SikiSyncSnapshot.Entry> rows = new ArrayList<>();
        try (FileInputStream stream = new FileInputStream(response)) {
            XmlPullParser xml = Xml.newPullParser();
            xml.setFeature(XmlPullParser.FEATURE_PROCESS_DOCDECL, false);
            xml.setInput(stream, "UTF-8");
            if (xml.nextTag() != XmlPullParser.START_TAG || !"sync2ch_response".equals(xml.getName())
                    || xml.getAttributeValue(null, "sync_number") == null) return;
            boolean history = false;
            for (int event = xml.next(); event != XmlPullParser.END_DOCUMENT; event = xml.next()) {
                if (event == XmlPullParser.END_TAG && xml.getDepth() == 2) history = false;
                if (event != XmlPullParser.START_TAG) continue;
                if (xml.getDepth() == 2) {
                    history = "thread_group".equals(xml.getName())
                            && GROUP.equals(xml.getAttributeValue(null, "category"));
                }
                if (!history || !"thread".equals(xml.getName())) continue;
                String action = xml.getAttributeValue(null, "s");
                if (action != null && !"a".equals(action) && !"u".equals(action)) continue;
                String url = SikiSyncSnapshot.canonicalUrl(xml.getAttributeValue(null, "url"));
                if (url == null || !Sync2chBoards.allows(selected, url)) continue;
                String title = xml.getAttributeValue(null, "title");
                String position = xml.getAttributeValue(null, "read");
                int read = -1;
                if (position != null) {
                    try { read = Math.max(0, Integer.parseInt(position)); }
                    catch (NumberFormatException ignored) { continue; }
                }
                rows.add(new SikiSyncSnapshot.Entry(url, title == null ? "" : title,
                        System.currentTimeMillis(), 0, read, 0));
                if (rows.size() > SikiSyncSnapshot.MAX_ROWS) return;
            }
            SikiSyncSnapshot.apply(context, rows, true);
        } catch (Exception error) {
            Log.w("HaiagaruSync2ch", "Cannot apply unstarred history", error);
        }
    }

    private Sync2chHistory() {}
}
