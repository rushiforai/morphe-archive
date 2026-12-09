package app.notknownn.extension.oktransport;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Storage Access Framework I/O and validation for the KnownnPatches backup.
 *
 * <p>SAF needs no runtime permissions and no FileProvider. Every failure is logged under
 * {@code KnownnPatches} and swallowed: a broken picker or file must never crash the app.</p>
 */
final class KPBackup {

    private KPBackup() {}

    /** Launches {@code ACTION_CREATE_DOCUMENT} with the suggested backup file name. */
    static void startCreate(Activity activity) {
        try {
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType(KPConstants.MIME_JSON);
            intent.putExtra(Intent.EXTRA_TITLE, KPConstants.DEFAULT_FILE_NAME);
            activity.startActivityForResult(intent, KPConstants.REQ_EXPORT);
        } catch (Throwable t) {
            Log.e(KPConstants.TAG, "Could not start the export picker", t);
        }
    }

    /**
     * Launches {@code ACTION_OPEN_DOCUMENT}. The intent type is a wildcard with explicit MIME
     * types because some document providers report a JSON backup as {@code text/plain} or
     * {@code application/octet-stream} and would otherwise grey the file out.
     */
    static void startOpen(Activity activity) {
        try {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[] {
                KPConstants.MIME_JSON, "text/plain", "application/octet-stream"
            });
            activity.startActivityForResult(intent, KPConstants.REQ_IMPORT);
        } catch (Throwable t) {
            Log.e(KPConstants.TAG, "Could not start the import picker", t);
        }
    }

    /** Writes UTF-8 JSON to the SAF URI. Returns false (and logs) on any failure. */
    static boolean write(ContentResolver resolver, Uri uri, String json) {
        if (resolver == null || uri == null || json == null) {
            return false;
        }
        OutputStream output = null;
        try {
            output = resolver.openOutputStream(uri);
            if (output == null) {
                return false;
            }
            output.write(json.getBytes(StandardCharsets.UTF_8));
            output.flush();
            return true;
        } catch (Throwable t) {
            Log.e(KPConstants.TAG, "Could not write the backup file", t);
            return false;
        } finally {
            if (output != null) {
                try {
                    output.close();
                } catch (Throwable ignored) {
                    // Best effort.
                }
            }
        }
    }

    /** Reads a UTF-8 JSON file from the SAF URI, capped at {@link KPConstants#MAX_JSON_BYTES}. */
    static String read(ContentResolver resolver, Uri uri) {
        if (resolver == null || uri == null) {
            return null;
        }
        InputStream input = null;
        try {
            input = resolver.openInputStream(uri);
            if (input == null) {
                return null;
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int read;
            int total = 0;
            while ((read = input.read(buffer)) != -1) {
                total += read;
                if (total > KPConstants.MAX_JSON_BYTES) {
                    Log.w(KPConstants.TAG, "Backup file is larger than the 5 MB limit");
                    return null;
                }
                out.write(buffer, 0, read);
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        } catch (Throwable t) {
            Log.e(KPConstants.TAG, "Could not read the backup file", t);
            return null;
        } finally {
            if (input != null) {
                try {
                    input.close();
                } catch (Throwable ignored) {
                    // Best effort.
                }
            }
        }
    }

    /**
     * First line of defence: schema 1, a {@code data} object, the expected app id when present, and
     * a size cap. The authoritative suffix whitelist lives in the injected JS.
     */
    static boolean isValid(String json) {
        if (json == null || json.length() > KPConstants.MAX_JSON_CHARS) {
            return false;
        }
        try {
            JSONObject object = new JSONObject(json);
            if (object.optInt("schema", -1) != 1) {
                return false;
            }
            if (object.optJSONObject("data") == null) {
                return false;
            }
            String app = object.optString("app", "");
            return app.isEmpty() || "com.oktransportemadrid".equals(app);
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * Quotes a Java string as a JavaScript string literal. Uses the platform JSONObject (no Gson)
     * and additionally escapes the two Unicode line separators, which some older WebViews reject
     * inside string literals.
     */
    static String quoteForJs(String value) {
        if (value == null) {
            return "\"\"";
        }
        try {
            return JSONObject.quote(value)
                .replace("\u2028", "\\u2028")
                .replace("\u2029", "\\u2029");
        } catch (Throwable t) {
            return "\"\"";
        }
    }
}
