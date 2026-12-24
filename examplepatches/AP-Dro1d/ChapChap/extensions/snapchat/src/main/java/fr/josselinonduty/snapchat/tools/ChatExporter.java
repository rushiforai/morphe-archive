package fr.josselinonduty.snapchat.tools;

import android.content.Context;
import android.util.Log;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

/** Bettercord-inspired offline chat transcript exporter backed by the local MessageVault (TXT or HTML). */
public final class ChatExporter {
    private static final String TAG = "ChapChapExporter";

    private ChatExporter() {}

    public static File export(Context context) throws Exception {
        return export(context, null, false);
    }

    public static File exportHtml(Context context) throws Exception {
        return export(context, null, true);
    }

    public static File exportFiltered(Context context, String filter) throws Exception {
        return export(context, filter, false);
    }

    public static String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    public static boolean matchesFilter(MessageVault.Row r, String filter) {
        if (filter == null || filter.trim().isEmpty()) return true;
        String q = filter.trim().toLowerCase(Locale.ROOT);
        return contains(r.convTitle, q) || contains(r.conv, q) || contains(r.sender, q) || contains(r.text, q);
    }

    private static boolean contains(String value, String q) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(q);
    }

    public static File export(Context context, String filter, boolean html) throws Exception {
        ArrayList<MessageVault.Row> all = MessageVault.list(false, 5000);
        ArrayList<MessageVault.Row> rows = new ArrayList<>();
        for (MessageVault.Row r : all) if (matchesFilter(r, filter)) rows.add(r);
        File base = context.getExternalFilesDir(null);
        if (base == null) base = context.getFilesDir();
        File dir = new File(base, "ChatExports");
        if (!dir.exists() && !dir.mkdirs()) throw new IllegalStateException("Could not create ChatExports folder");
        String stamp = new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date());
        String suffix = filter == null || filter.trim().isEmpty() ? "" : "-filtered";
        File out = new File(dir, "chapchap-transcript-" + stamp + suffix + (html ? ".html" : ".txt"));
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
        try (BufferedWriter w = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(out), StandardCharsets.UTF_8))) {
            if (html) {
                w.write("<!doctype html><html><head><meta charset=\"utf-8\"><meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">");
                w.write("<title>ChapChap local transcript</title><style>body{font-family:system-ui,sans-serif;background:#101114;color:#f3f4f6;margin:24px;line-height:1.45}h1{font-size:20px}small{color:#9ca3af}.conv{margin:22px 0 8px;font-weight:700;color:#fffc00}.msg{padding:8px 12px;margin:6px 0;border-radius:10px;background:#1c1e24}.meta{color:#9ca3af;font-size:12px}.deleted{border-left:3px solid #f23f43}.text{white-space:pre-wrap;word-break:break-word}</style></head><body>");
                w.write("<h1>ChapChap local chat transcript</h1><small>Generated " + escapeHtml(fmt.format(new Date())) + " \u00b7 rows: " + rows.size()
                        + (filter == null || filter.trim().isEmpty() ? "" : " \u00b7 filter: " + escapeHtml(filter.trim())) + " \u00b7 offline export, no network request</small>");
            } else {
                w.write("ChapChap local chat transcript export\n");
                w.write("Generated: " + fmt.format(new Date()) + " \u00b7 rows: " + rows.size()
                        + (filter == null || filter.trim().isEmpty() ? "" : " \u00b7 filter: " + filter.trim()) + "\n");
                w.write("Stored locally from MessageVault; no network request was made.\n\n");
            }
            String current = null;
            for (MessageVault.Row r : rows) {
                String conv = r.convTitle == null || r.convTitle.isEmpty() ? r.conv : r.convTitle;
                if (conv == null) conv = "unknown";
                if (!conv.equals(current)) {
                    current = conv;
                    w.write(html ? "<div class=\"conv\">" + escapeHtml(conv) + "</div>\n" : "\n=== " + conv + " ===\n");
                }
                String time = r.createdAt > 0 ? fmt.format(new Date(r.createdAt)) : "unknown time";
                String sender = r.sender == null || r.sender.isEmpty() ? "unknown" : r.sender;
                String text = r.text == null ? "" : r.text.replace("\r", "");
                if (html) {
                    w.write("<div class=\"msg" + (r.deleted ? " deleted" : "") + "\"><div class=\"meta\">" + escapeHtml(time) + " \u00b7 " + escapeHtml(sender)
                            + (r.deleted ? " \u00b7 [deleted]" : "") + "</div><div class=\"text\">" + escapeHtml(text) + "</div></div>\n");
                } else {
                    w.write("[" + time + "] " + sender + (r.deleted ? " [deleted]" : "") + ": " + text.replace("\n", " \\n ") + "\n");
                }
            }
            if (html) w.write("</body></html>\n");
        }
        Log.i(TAG, "Exported " + rows.size() + " rows -> " + out.getAbsolutePath());
        return out;
    }
}
