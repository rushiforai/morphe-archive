package io.github.asphali0n.extension.savetransfer;

import android.annotation.SuppressLint;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import java.io.File;
import java.io.IOException;
import java.security.MessageDigest;
import java.util.Map;
import java.util.Set;

/**
 * Lets the HM Sauvegarde app, and no other, read and replace the game's default preferences. They hold the
 * guest account identifier with which the server finds the saved game.
 */
@SuppressWarnings({"unused", "deprecation"})
public final class SaveTransferProvider extends ContentProvider {
    private static final String TOOL = "io.github.asphali0n.hmsave";
    private static final String TOOL_CERT_SHA256 = "6b3d411d4aeff65dcd534d95682b3b3efc6fa98586d72c1944716d6a32780b59";

    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public Bundle call(String method, String arg, Bundle extras) {
        requireTool();
        Bundle out = new Bundle();
        try {
            if ("export".equals(method)) {
                out.putString("save", SaveCodec.encode(preferences().getAll(), gameVersion(), System.currentTimeMillis()));
            } else if ("import".equals(method)) {
                restore(SaveCodec.decode(extras == null ? "" : extras.getString("save", "")));
            } else {
                out.putString("error", "Opération inconnue.");
            }
        } catch (IOException e) {
            out.putString("error", e.getMessage());
        }
        return out;
    }

    private void restore(final Map<String, Object> prefs) throws IOException {
        // Belongs to the previous account. Without it the game downloads the right one.
        final File localSave = new File(getContext().getExternalFilesDir(null), "last_save");
        if (!write(prefs)) throw new IOException("Écriture impossible dans le jeu.");
        localSave.delete();
        // A running game still holds the previous account in memory and could write it back: write again, then stop.
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                write(prefs);
                localSave.delete();
                Process.killProcess(Process.myPid());
            }
        }, 800);
    }

    @SuppressLint("ApplySharedPref")
    @SuppressWarnings("unchecked")
    private boolean write(Map<String, Object> prefs) {
        SharedPreferences.Editor e = preferences().edit().clear();
        for (Map.Entry<String, Object> p : prefs.entrySet()) {
            Object v = p.getValue();
            if (v instanceof String) e.putString(p.getKey(), (String) v);
            else if (v instanceof Integer) e.putInt(p.getKey(), (Integer) v);
            else if (v instanceof Long) e.putLong(p.getKey(), (Long) v);
            else if (v instanceof Float) e.putFloat(p.getKey(), (Float) v);
            else if (v instanceof Boolean) e.putBoolean(p.getKey(), (Boolean) v);
            else e.putStringSet(p.getKey(), (Set<String>) v);
        }
        return e.commit();
    }

    private SharedPreferences preferences() {
        return getContext().getSharedPreferences(getContext().getPackageName() + "_preferences", Context.MODE_PRIVATE);
    }

    private String gameVersion() {
        try {
            return getContext().getPackageManager().getPackageInfo(getContext().getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException e) {
            return "";
        }
    }

    private void requireTool() {
        try {
            // getCallingPackage() is checked by the system against the caller's uid.
            if (TOOL.equals(getCallingPackage())) {
                @SuppressLint("PackageManagerGetSignatures")
                PackageInfo info = getContext().getPackageManager().getPackageInfo(TOOL, PackageManager.GET_SIGNATURES);
                Signature[] s = info.signatures;
                if (s != null && s.length == 1 && TOOL_CERT_SHA256.equals(sha256(s[0].toByteArray()))) return;
            }
        } catch (Exception ignored) {
            // Refused below.
        }
        throw new SecurityException("Caller not allowed");
    }

    private static String sha256(byte[] data) throws Exception {
        StringBuilder b = new StringBuilder();
        for (byte x : MessageDigest.getInstance("SHA-256").digest(data)) b.append(String.format("%02x", x));
        return b.toString();
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] args, String sort) {
        return null;
    }

    @Override
    public String getType(Uri uri) {
        return null;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        return null;
    }

    @Override
    public int delete(Uri uri, String selection, String[] args) {
        return 0;
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] args) {
        return 0;
    }
}
