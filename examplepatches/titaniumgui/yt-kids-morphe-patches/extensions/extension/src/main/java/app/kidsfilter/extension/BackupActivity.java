package app.kidsfilter.extension;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Saves the allow-list to a file, or loads it from one, through the system file picker.
 * Transparent, not exported, and only started from the "Allowed channels" dialog, which is
 * behind the app's parental gate.
 */
public class BackupActivity extends Activity {

    private static final String EXTRA_IMPORT = "kidsfilter_import";
    private static final String FILE_NAME = "kids-allowed-channels.json";
    private static final String FORMAT = "kidsfilter-allowlist";
    private static final int MAX_FILE_BYTES = 1024 * 1024;
    private static final Pattern CHANNEL_ID = Pattern.compile("UC[A-Za-z0-9_-]{22}");
    private static final int REQUEST_EXPORT = 1;
    private static final int REQUEST_IMPORT = 2;
    private static final String STATE_LAUNCHED = "kidsfilter_picker_launched";

    private boolean launched;

    static void start(Context context, boolean importList) {
        context.startActivity(new Intent(context, BackupActivity.class)
                .putExtra(EXTRA_IMPORT, importList));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        launched = savedInstanceState != null && savedInstanceState.getBoolean(STATE_LAUNCHED);
        if (launched) return;
        try {
            boolean importList = getIntent().getBooleanExtra(EXTRA_IMPORT, false);
            Intent intent = new Intent(importList
                    ? Intent.ACTION_OPEN_DOCUMENT : Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            if (importList) {
                // Some file providers do not label .json files as JSON.
                intent.setType("*/*");
            } else {
                intent.setType("application/json");
                intent.putExtra(Intent.EXTRA_TITLE, FILE_NAME);
            }
            startActivityForResult(intent, importList ? REQUEST_IMPORT : REQUEST_EXPORT);
            launched = true;
        } catch (Throwable t) {
            KidsFilter.logError("backup: no file picker", t);
            KidsFilter.toast("Could not open the file picker");
            finish();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(STATE_LAUNCHED, launched);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Uri uri = resultCode == RESULT_OK && data != null ? data.getData() : null;
        if (uri == null) {
            finish();
        } else if (requestCode == REQUEST_EXPORT) {
            export(uri);
            finish();
        } else {
            confirmImport(uri);
        }
    }

    private void export(Uri uri) {
        try {
            Map<String, String> channels = KidsFilter.allowedChannelsCopy();
            JSONArray array = new JSONArray();
            for (Map.Entry<String, String> entry : channels.entrySet()) {
                array.put(new JSONObject().put("id", entry.getKey()).put("name", entry.getValue()));
            }
            byte[] bytes = new JSONObject()
                    .put("format", FORMAT)
                    .put("version", 1)
                    .put("channels", array)
                    .toString(2)
                    .getBytes(StandardCharsets.UTF_8);
            // "wt" truncates when an existing file is overwritten.
            try (OutputStream out = getContentResolver().openOutputStream(uri, "wt")) {
                if (out == null) throw new IOException("no output stream");
                out.write(bytes);
            }
            KidsFilter.toast("Saved " + channels.size() + " channel(s)");
        } catch (Throwable t) {
            KidsFilter.logError("backup: export failed", t);
            KidsFilter.toast("Could not save the file");
        }
    }

    private void confirmImport(Uri uri) {
        final LinkedHashMap<String, String> channels;
        try {
            channels = read(uri);
        } catch (Throwable t) {
            KidsFilter.logError("backup: import failed", t);
            KidsFilter.toast("That is not an allowed-channels file");
            finish();
            return;
        }
        new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("Import " + channels.size() + " channel(s)")
                .setMessage("Add them to this device's list, or replace the list with them?")
                .setPositiveButton("Add", (dialog, which) -> apply(channels, false))
                .setNeutralButton("Replace", (dialog, which) -> apply(channels, true))
                .setNegativeButton("Cancel", null)
                .setOnDismissListener(dialog -> finish())
                .show();
    }

    private void apply(Map<String, String> channels, boolean replace) {
        KidsFilter.importChannels(channels, replace);
        KidsFilter.toast("Imported " + channels.size() + " channel(s)");
    }

    private LinkedHashMap<String, String> read(Uri uri) throws Exception {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            if (in == null) throw new IOException("no input stream");
            byte[] chunk = new byte[8192];
            int count;
            while ((count = in.read(chunk)) > 0) {
                buffer.write(chunk, 0, count);
                if (buffer.size() > MAX_FILE_BYTES) throw new IOException("file too large");
            }
        }
        JSONObject root = new JSONObject(new String(buffer.toByteArray(), StandardCharsets.UTF_8));
        if (!FORMAT.equals(root.optString("format"))) throw new IOException("wrong format");
        JSONArray array = root.getJSONArray("channels");
        LinkedHashMap<String, String> channels = new LinkedHashMap<>();
        for (int i = 0; i < array.length(); i++) {
            JSONObject channel = array.getJSONObject(i);
            String id = channel.getString("id");
            if (!CHANNEL_ID.matcher(id).matches()) throw new IOException("bad channel id");
            channels.put(id, channel.optString("name", id));
        }
        // An empty file must not wipe the list through "Replace".
        if (channels.isEmpty()) throw new IOException("no channels");
        return channels;
    }
}
