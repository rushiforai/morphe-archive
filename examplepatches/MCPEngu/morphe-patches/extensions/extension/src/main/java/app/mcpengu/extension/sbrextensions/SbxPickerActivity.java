package app.mcpengu.extension.sbrextensions;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Invisible activity behind the extensions page's file actions. A page has no way to
 * open the system document pickers with a result, so the bridge starts this activity
 * on top of the browser window; it runs one picker, queues the work as an
 * {@link SbxInstaller} task the page polls, and finishes.
 *
 * Modes (the chrome://extensions equivalents):
 *  - {@code file} / {@code addons-file}: install a .crx/.zip from the page or Add-ons
 *  - {@code folder}: "Load unpacked"
 *  - {@code pack}: "Pack extension" - pick a folder, then where to save the .crx
 */
public final class SbxPickerActivity extends Activity {
    static final String EXTRA_MODE = "app.mcpengu.sbx.PICK_MODE";
    static final String MODE_FILE = "file";
    static final String MODE_ADDONS_FILE = "addons-file";
    static final String MODE_FOLDER = "folder";
    static final String MODE_PACK = "pack";

    private static final int REQ_FILE = 71;
    private static final int REQ_FOLDER = 72;
    private static final int REQ_PACK_SOURCE = 73;
    private static final int REQ_PACK_TARGET = 74;
    private static final String STATE_PACKED = "packed";

    /** The built CRX waiting for its save location (pack mode, between the two pickers). */
    private String packed;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (state != null) {
            packed = state.getString(STATE_PACKED);
            return;
        }
        String mode = getIntent().getStringExtra(EXTRA_MODE);
        try {
            if (MODE_FILE.equals(mode) || MODE_ADDONS_FILE.equals(mode)) {
                Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType("*/*");
                i.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"application/octet-stream",
                        "application/zip", "application/x-chrome-extension"});
                startActivityForResult(i, REQ_FILE);
            } else if (MODE_FOLDER.equals(mode)) {
                startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE), REQ_FOLDER);
            } else if (MODE_PACK.equals(mode)) {
                startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE),
                        REQ_PACK_SOURCE);
            } else {
                finish();
            }
        } catch (Throwable t) {
            SbxManager.log("picker: " + t);
            SbxWebStore.showToast(this, "Could not open file picker", android.widget.Toast.LENGTH_SHORT);
            finish();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putString(STATE_PACKED, packed);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        final Uri uri = resultCode == RESULT_OK && data != null ? data.getData() : null;
        if (uri == null) {
            finish();
            return;
        }
        final android.content.Context app = getApplicationContext();
        switch (requestCode) {
            case REQ_FILE:
                // The native Add-ons screen has no task poller. Use the file manager's install UI.
                if (MODE_ADDONS_FILE.equals(getIntent().getStringExtra(EXTRA_MODE))) {
                    startActivity(new Intent(this, ExtensionsInstallActivity.class)
                            .setAction(Intent.ACTION_VIEW).setData(uri)
                            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));
                    finish();
                    break;
                }
                SbxInstaller.start("install", "Installing extension", () -> {
                    try (InputStream in = app.getContentResolver().openInputStream(uri)) {
                        return SbxInstaller.importArchive(app, in);
                    }
                });
                finish();
                break;
            case REQ_FOLDER:
                try {
                    // "Reload" rebuilds from this folder later, so keep read access.
                    getContentResolver().takePersistableUriPermission(uri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION);
                } catch (Throwable t) {
                    SbxManager.log("picker: no persistable grant: " + t);
                }
                SbxInstaller.start("unpacked", "Loading unpacked extension",
                        () -> SbxInstaller.importFolder(app, uri));
                finish();
                break;
            case REQ_PACK_SOURCE:
                new Thread(() -> {
                    try {
                        File crx = SbxInstaller.packFolder(app, uri);
                        String path = crx.getAbsolutePath();
                        runOnUiThread(() -> {
                            if (isFinishing() || isDestroyed()) {
                                //noinspection ResultOfMethodCallIgnored
                                crx.delete();
                                return;
                            }
                            packed = path;
                            Intent save = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                            save.addCategory(Intent.CATEGORY_OPENABLE);
                            save.setType("application/x-chrome-extension");
                            save.putExtra(Intent.EXTRA_TITLE, packName(uri, "extension.crx"));
                            startActivityForResult(save, REQ_PACK_TARGET);
                        });
                    } catch (Throwable t) {
                        final String msg = t.getMessage() != null ? t.getMessage() : t.toString();
                        SbxInstaller.start("pack", "Packing extension", () -> {
                            throw new IllegalStateException(msg);
                        });
                        runOnUiThread(() -> {
                            if (!isFinishing() && !isDestroyed()) finish();
                        });
                    }
                }, "sbx-pack-folder").start();
                break;
            case REQ_PACK_TARGET:
                final String source = packed;
                SbxInstaller.start("pack", "Packing extension", () -> {
                    if (source == null) throw new IllegalStateException("missing packed archive");
                    File crx = new File(source);
                    String storeRoot = SbxStore.dir(app).getCanonicalPath() + File.separator;
                    if (!crx.getCanonicalPath().startsWith(storeRoot)) {
                        throw new IllegalStateException("invalid packed archive path");
                    }
                    long size = crx.length();
                    try (InputStream in = new FileInputStream(crx);
                         OutputStream out = app.getContentResolver().openOutputStream(uri)) {
                        if (out == null) throw new IllegalStateException("cannot write file");
                        byte[] buf = new byte[65536];
                        int n;
                        while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                    } finally {
                        //noinspection ResultOfMethodCallIgnored
                        crx.delete();
                    }
                    return "Saved " + (size / 1024) + " KB";
                });
                finish();
                break;
            default:
                finish();
        }
    }

    /** "<folder name>.crx", from the tree's document id ("primary:Download/myext"). */
    private static String packName(Uri tree, String fallback) {
        try {
            String id = android.provider.DocumentsContract.getTreeDocumentId(tree);
            String last = id.substring(id.lastIndexOf(id.contains("/") ? '/' : ':') + 1);
            last = last.replaceAll("[^A-Za-z0-9._-]", "_");
            return last.isEmpty() ? fallback : last + ".crx";
        } catch (Throwable t) {
            return fallback;
        }
    }
}
