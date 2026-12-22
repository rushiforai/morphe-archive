package oto.audiotools;

import android.content.ContentResolver;
import android.database.Cursor;
import android.net.Uri;
import android.os.CancellationSignal;
import android.os.OperationCanceledException;
import android.provider.OpenableColumns;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Locale;

final class AudioDocuments {
    private AudioDocuments() {}

    static String name(ContentResolver resolver, Uri uri) {
        return name(resolver, uri, null);
    }

    static String name(ContentResolver resolver, Uri uri, CancellationSignal cancellation) {
        try (Cursor cursor = resolver.query(uri, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null, cancellation)) {
            if (cursor != null && cursor.moveToFirst() && !cursor.isNull(0)) return cursor.getString(0);
        } catch (OperationCanceledException error) {
            throw error;
        } catch (RuntimeException ignored) {
            // Providers can omit optional metadata.
        }
        return "Brano";
    }

    static File stage(ContentResolver resolver, Uri uri, File directory, String name) throws IOException {
        String extension = name.substring(name.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        File file = File.createTempFile("oto-audio-", extension.matches("[a-z0-9]{1,8}") ? "." + extension : ".audio", directory);
        boolean success = false;
        try {
            try (InputStream input = resolver.openInputStream(uri); OutputStream output = new FileOutputStream(file)) {
                if (input == null) throw new IOException("Impossibile leggere il file");
                transfer(input, output, true);
            }
            success = true;
        } finally {
            if (!success) file.delete();
        }
        return file;
    }

    static void export(ContentResolver resolver, File source, Uri target) throws IOException {
        try (InputStream input = new FileInputStream(source); OutputStream output = resolver.openOutputStream(target, "wt")) {
            if (output == null) throw new IOException("Impossibile aprire la destinazione");
            transfer(input, output, false);
        }
    }

    static void transfer(InputStream input, OutputStream output, boolean cancellable) throws IOException {
        byte[] buffer = new byte[64 * 1024];
        int count;
        while ((count = input.read(buffer)) != -1) {
            if (cancellable) PcmDecoder.checkCancelled();
            output.write(buffer, 0, count);
        }
    }
}
