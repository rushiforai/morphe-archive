package app.patchlab.obsidian;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.os.BatteryManager;
import android.os.Build;
import android.provider.OpenableColumns;
import android.util.Base64;
import android.webkit.WebView;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;

/**
 * Native Android integration:
 * - Floating Quick Note dialog
 * - Enhanced Share Menu (ACTION_SEND / ACTION_SEND_MULTIPLE)
 * - Custom Vault Location (Storage Access Framework)
 * - Live Activities progress notifications
 * - Android Intent Automation (Tasker / MacroDroid allowlisted actions)
 * - Device network & battery policy checks for Background Sync
 */
public final class PatchLabAndroidIntegration {
    public static final int REQ_SAF_TREE = 41902;
    private static final String LIVE_CHANNEL_ID = "patchlab_live_activities";
    private static volatile String pendingIntentPayload = null;

    private PatchLabAndroidIntegration() {}

    public static void ensureNotificationChannel(Context ctx) {
        if (Build.VERSION.SDK_INT >= 26) {
            try {
                NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
                if (nm != null) {
                    NotificationChannel ch = new NotificationChannel(
                            LIVE_CHANNEL_ID, "PatchLab Live Activities", NotificationManager.IMPORTANCE_LOW);
                    ch.setDescription("Sync progress, AI generation, backups, and voice recording status");
                    nm.createNotificationChannel(ch);
                }
            } catch (Throwable ignored) {}
        }
    }

    public static void showLiveNotification(Context ctx, int id, String title, String text, int progress, int max, boolean ongoing) {
        if (!PatchLabPrefs.isPatchCompiled("live_activities")) return;
        try {
            ensureNotificationChannel(ctx);
            NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;
            Notification.Builder b = Build.VERSION.SDK_INT >= 26
                    ? new Notification.Builder(ctx, LIVE_CHANNEL_ID)
                    : new Notification.Builder(ctx);
            b.setSmallIcon(android.R.drawable.ic_menu_edit)
                    .setContentTitle(title)
                    .setContentText(text)
                    .setOngoing(ongoing);
            if (max > 0) {
                b.setProgress(max, Math.max(0, Math.min(max, progress)), false);
            }
            nm.notify(42000 + id, b.build());
        } catch (Throwable ignored) {}
    }

    public static void clearLiveNotification(Context ctx, int id) {
        try {
            NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) nm.cancel(42000 + id);
        } catch (Throwable ignored) {}
    }

    public static void showFloatingQuickNote(Activity activity, WebView webView, String presetText) {
        if (activity == null || activity.isFinishing()) return;
        activity.runOnUiThread(() -> {
            try {
                LinearLayout layout = new LinearLayout(activity);
                layout.setOrientation(LinearLayout.VERTICAL);
                int pad = (int) (16 * activity.getResources().getDisplayMetrics().density);
                layout.setPadding(pad, pad / 2, pad, pad / 2);

                int textColor = Color.parseColor("#F3F4F6");
                int hintColor = Color.parseColor("#9CA3AF");
                int fieldBg = Color.parseColor("#181822");
                int fieldBorder = Color.parseColor("#2E2E42");

                EditText titleInput = createQuickNoteInput(activity, PatchLabPrefs.t("Note title (blank = timestamp)", "Título de la nota (vacío = fecha/hora)"), textColor, hintColor, fieldBg, fieldBorder, pad);
                EditText folderInput = createQuickNoteInput(activity, PatchLabPrefs.t("Folder (e.g. Inbox)", "Carpeta (ej. Inbox)"), textColor, hintColor, fieldBg, fieldBorder, pad);
                folderInput.setText(PatchLabPrefs.getString("quick_note_default_folder", "Inbox"));
                EditText tagsInput = createQuickNoteInput(activity, PatchLabPrefs.t("Tags (e.g. #quick #capture)", "Etiquetas (ej. #rapida #captura)"), textColor, hintColor, fieldBg, fieldBorder, pad);
                EditText bodyInput = createQuickNoteInput(activity, PatchLabPrefs.t("Write quick note...", "Escribe una nota rápida..."), textColor, hintColor, fieldBg, fieldBorder, pad);
                bodyInput.setMinLines(4);
                bodyInput.setGravity(android.view.Gravity.TOP | android.view.Gravity.START);
                if (presetText != null) bodyInput.setText(presetText);

                layout.addView(titleInput);
                layout.addView(folderInput);
                layout.addView(tagsInput);
                layout.addView(bodyInput);

                new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                        .setTitle(PatchLabPrefs.t("PatchLab Floating Quick Note", "Nota rápida flotante PatchLab"))
                        .setView(layout)
                        .setPositiveButton(PatchLabPrefs.t("Save to Vault", "Guardar en bóveda"), (d, w) -> {
                            try {
                                String folder = folderInput.getText().toString().trim();
                                PatchLabPrefs.setString("quick_note_default_folder", folder);
                                JSONObject payload = new JSONObject();
                                payload.put("type", "quick_note");
                                payload.put("title", titleInput.getText().toString().trim());
                                payload.put("folder", folder);
                                payload.put("tags", tagsInput.getText().toString().trim());
                                payload.put("body", bodyInput.getText().toString());
                                deliverEventToWebView(webView, payload);
                            } catch (Throwable ignored) {}
                        })
                        .setNeutralButton(PatchLabPrefs.t("Append Daily", "Añadir a diaria"), (d, w) -> {
                            try {
                                JSONObject payload = new JSONObject();
                                payload.put("type", "append_daily");
                                payload.put("tags", tagsInput.getText().toString().trim());
                                payload.put("body", bodyInput.getText().toString());
                                deliverEventToWebView(webView, payload);
                            } catch (Throwable ignored) {}
                        })
                        .setNegativeButton(PatchLabPrefs.t("Cancel", "Cancelar"), null)
                        .show();
            } catch (Throwable t) {
                Toast.makeText(activity, PatchLabPrefs.t("Quick Note error: ", "Error de nota rápida: ") + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private static EditText createQuickNoteInput(Activity activity, String hint, int textColor, int hintColor, int bgColor, int strokeColor, int pad) {
        EditText et = new EditText(activity);
        et.setHint(hint);
        et.setTextColor(textColor);
        et.setHintTextColor(hintColor);
        et.setTextSize(15f);
        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(pad * 0.45f);
        bg.setStroke(Math.max(1, pad / 16), strokeColor);
        et.setBackground(bg);
        int hPad = (int) (pad * 0.7f);
        int vPad = (int) (pad * 0.55f);
        et.setPadding(hPad, vPad, hPad, vPad);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = (int) (pad * 0.5f);
        et.setLayoutParams(lp);
        return et;
    }

    public static void handleIncomingIntent(Activity activity, WebView webView, Intent intent) {
        if (activity == null || intent == null) return;
        String action = intent.getAction();
        if (action == null) return;
        try {
            if (Intent.ACTION_SEND.equals(action) || Intent.ACTION_SEND_MULTIPLE.equals(action)) {
                if (!PatchLabPrefs.isPatchCompiled("enhanced_share_menu")) return;
                JSONObject payload = new JSONObject();
                payload.put("type", "share_capture");
                payload.put("mimeType", intent.getType() != null ? intent.getType() : "text/plain");
                String subject = intent.getStringExtra(Intent.EXTRA_SUBJECT);
                String text = intent.getStringExtra(Intent.EXTRA_TEXT);
                if (subject != null) payload.put("subject", subject);
                if (text != null) payload.put("text", text);

                JSONArray files = new JSONArray();
                if (Intent.ACTION_SEND.equals(action)) {
                    Uri u = intent.getParcelableExtra(Intent.EXTRA_STREAM);
                    if (u != null) files.put(readUriSummary(activity, u));
                } else {
                    ArrayList<Uri> uris = intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM);
                    if (uris != null) {
                        for (Uri u : uris) {
                            if (u != null) files.put(readUriSummary(activity, u));
                        }
                    }
                }
                payload.put("files", files);
                deliverEventToWebView(webView, payload);
            } else if (action.startsWith("md.obsidian.action.PATCHLAB_")) {
                if (!PatchLabPrefs.isPatchCompiled("android_intent_automation")
                        || !PatchLabPrefs.getBool("intent_automation_enabled", false)) {
                    return;
                }
                JSONObject payload = new JSONObject();
                payload.put("type", "intent_automation");
                payload.put("action", action);
                if (intent.getStringExtra("title") != null) payload.put("title", intent.getStringExtra("title"));
                if (intent.getStringExtra("content") != null) payload.put("content", intent.getStringExtra("content"));
                if (intent.getStringExtra("folder") != null) payload.put("folder", intent.getStringExtra("folder"));
                if (intent.getStringExtra("prompt") != null) payload.put("prompt", intent.getStringExtra("prompt"));
                if (action.equals("md.obsidian.action.PATCHLAB_QUICK_NOTE")) {
                    showFloatingQuickNote(activity, webView, intent.getStringExtra("content"));
                } else {
                    deliverEventToWebView(webView, payload);
                }
            }
        } catch (Throwable ignored) {}
    }

    private static JSONObject readUriSummary(Context ctx, Uri uri) throws Exception {
        JSONObject item = new JSONObject();
        item.put("uri", uri.toString());
        String name = "shared_file";
        try (Cursor c = ctx.getContentResolver().query(uri, null, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                int idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (idx >= 0) name = c.getString(idx);
            }
        } catch (Throwable ignored) {}
        item.put("name", name);
        item.put("mime", ctx.getContentResolver().getType(uri));
        try (InputStream is = ctx.getContentResolver().openInputStream(uri)) {
            if (is != null) {
                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                byte[] buf = new byte[8192];
                int n;
                int limit = 4 * 1024 * 1024;
                boolean truncated = false;
                while (bos.size() < limit) {
                    int toRead = Math.min(buf.length, limit - bos.size());
                    n = is.read(buf, 0, toRead);
                    if (n <= 0) break;
                    bos.write(buf, 0, n);
                }
                if (bos.size() >= limit && is.read() != -1) {
                    truncated = true;
                }
                item.put("size", bos.size());
                item.put("truncated", truncated);
                item.put("dataBase64", Base64.encodeToString(bos.toByteArray(), Base64.NO_WRAP));
            }
        } catch (Throwable ignored) {}
        return item;
    }

    public static void requestSafFolder(Activity activity) {
        if (activity == null) return;
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                | Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        activity.startActivityForResult(i, REQ_SAF_TREE);
    }

    public static void onSafFolderResult(Activity activity, WebView webView, int resultCode, Intent data) {
        if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null) return;
        Uri treeUri = data.getData();
        try {
            int flags = data.getFlags() & (Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            activity.getContentResolver().takePersistableUriPermission(treeUri, flags);
            PatchLabPrefs.setString("custom_saf_vault_uri", treeUri.toString());
            JSONObject ev = new JSONObject();
            ev.put("type", "saf_folder_selected");
            ev.put("uri", treeUri.toString());
            deliverEventToWebView(webView, ev);
        } catch (Throwable ignored) {}
    }

    public static void applyAmoledSystemBars(Activity activity) {
        if (activity == null) return;
        if (!PatchLabPrefs.isPatchCompiled("custom_amoled_theme")) return;
        boolean amoled = PatchLabPrefs.getBool("amoled_theme_enabled", true);
        int barColor = amoled ? Color.BLACK : Color.parseColor("#1E1E1E");
        activity.runOnUiThread(() -> {
            try {
                if (Build.VERSION.SDK_INT < 35) {
                    activity.getWindow().setStatusBarColor(barColor);
                    activity.getWindow().setNavigationBarColor(barColor);
                }
                if (activity.getWindow().getDecorView() != null) {
                    activity.getWindow().getDecorView().setBackgroundColor(barColor);
                }
            } catch (Throwable ignored) {}
        });
    }

    public static JSONObject getDevicePolicyStatus(Context ctx) {
        JSONObject o = new JSONObject();
        try {
            ConnectivityManager cm = (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
            boolean metered = true;
            boolean online = false;
            if (cm != null) {
                metered = cm.isActiveNetworkMetered();
                if (Build.VERSION.SDK_INT >= 23 && cm.getActiveNetwork() != null) {
                    NetworkCapabilities nc = cm.getNetworkCapabilities(cm.getActiveNetwork());
                    online = nc != null && nc.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
                }
            }
            BatteryManager bm = (BatteryManager) ctx.getSystemService(Context.BATTERY_SERVICE);
            int batteryPct = bm != null ? bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) : -1;
            o.put("online", online);
            o.put("metered", metered);
            o.put("batteryPercent", batteryPct);
            o.put("safUri", PatchLabPrefs.getString("custom_saf_vault_uri", ""));
        } catch (Throwable ignored) {}
        return o;
    }

    public static String readClipboardExplicit(Context ctx) {
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip() != null && cm.getPrimaryClip().getItemCount() > 0) {
                CharSequence cs = cm.getPrimaryClip().getItemAt(0).coerceToText(ctx);
                return cs != null ? cs.toString() : "";
            }
        } catch (Throwable ignored) {}
        return "";
    }

    public static void deliverEventToWebView(WebView webView, JSONObject payload) {
        String s = payload.toString();
        pendingIntentPayload = s;
        if (webView != null) {
            PatchLabHttpClient.dispatchToJs(webView, "__patchlabOnNativeEvent", "native", s);
        }
    }

    public static String consumePendingEvent() {
        String p = pendingIntentPayload;
        pendingIntentPayload = null;
        return p != null ? p : "";
    }
}
