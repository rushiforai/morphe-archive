package oto.audiotools;

import android.content.Context;
import android.net.Uri;
import android.os.CancellationSignal;
import android.os.ParcelFileDescriptor;
import android.system.ErrnoException;
import android.system.Os;
import android.system.OsConstants;

import java.io.File;
import java.io.FileDescriptor;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

final class GainFiles {
    private static final String[] KEYS = {
            "REPLAYGAIN_TRACK_GAIN", "REPLAYGAIN_TRACK_PEAK", "REPLAYGAIN_ALBUM_GAIN", "REPLAYGAIN_ALBUM_PEAK"
    };
    private static final Object WRITER = new Object();
    private final Context context;
    private final NativeTags nativeTags;

    GainFiles(Context context) throws ReflectiveOperationException {
        nativeTags = new NativeTags();
        this.context = context.getApplicationContext();
    }

    Tags read(Uri file) throws ReflectiveOperationException, IOException {
        return read(file, null);
    }

    Tags read(Uri file, CancellationSignal cancellation) throws ReflectiveOperationException, IOException {
        try (ParcelFileDescriptor descriptor = context.getContentResolver().openFileDescriptor(file, "r", cancellation)) {
            if (descriptor == null) throw new IOException("Impossibile aprire il file audio");
            try {
                Os.lseek(descriptor.getFileDescriptor(), 0, OsConstants.SEEK_SET);
            } catch (ErrnoException error) {
                throw new IOException("Il provider non consente l’accesso diretto ai tag del file", error);
            }
            if (cancellation != null) cancellation.throwIfCanceled();
            return tags(nativeTags.read(descriptor, false));
        }
    }

    private Tags read(File file) throws ReflectiveOperationException, IOException {
        return tags(nativeTags.read(file, false));
    }

    private Tags tags(Object metadata) throws ReflectiveOperationException {
        Tags tags = new Tags();
        for (int format = 0; format < 4; format++) {
            for (Map.Entry<String, String[]> entry : nativeTags.map(format, metadata).entrySet()) {
                String key = entry.getKey().toUpperCase(Locale.ROOT);
                for (int i = 0; i < KEYS.length; i++) {
                    if (tags.values[i] != null || !(key.equals(KEYS[i]) || key.endsWith(":" + KEYS[i]))) continue;
                    String[] values = entry.getValue();
                    if (values != null) {
                        for (String value : values) {
                            if (value != null && !value.trim().isEmpty()) {
                                tags.values[i] = value;
                                break;
                            }
                        }
                    }
                }
            }
        }
        return tags;
    }

    Tags add(Uri uri, String name) throws Exception {
        synchronized (WRITER) {
            if (hasBackup(context)) throw new IOException("Prima salva la copia di sicurezza rimasta");
            Tags current = read(uri);
            if (current.hasTrackGain()) return current;
            File source = AudioDocuments.stage(context.getContentResolver(), uri, context.getCacheDir(), name);
            File edited = null;
            try {
                String suffix = source.getName().substring(source.getName().lastIndexOf('.'));
                edited = File.createTempFile("oto-gain-", suffix, context.getCacheDir());
                Tags initial = read(source);
                if (initial.hasTrackGain()) return initial;
                Loudness pcm = measure(source);
                double loudness = pcm.integrated();
                if (!Double.isFinite(loudness)) throw new IOException("Brano troppo breve o silenzioso per misurare il gain");
                String gain = String.format(Locale.ROOT, "%+.2f dB", -18 - loudness);
                String peak = String.format(Locale.ROOT, "%.8f", pcm.peak());
                PcmDecoder.checkCancelled();
                Files.copy(source.toPath(), edited.toPath(), StandardCopyOption.REPLACE_EXISTING);
                writeTags(edited, gain, initial.values[1] == null ? peak : null);
                Tags updated = read(edited);
                if (!gain.equals(updated.values[0]) || !sameTags(initial, updated)) {
                    throw new IOException("Il formato non conserva i tag ReplayGain");
                }
                PcmDecoder.checkCancelled();
                replace(uri, source, edited, name);
                return updated;
            } finally {
                source.delete();
                if (edited != null) edited.delete();
            }
        }
    }

    private static boolean sameTags(Tags initial, Tags updated) {
        if (updated.values[1] == null) return false;
        for (int i = 1; i < KEYS.length; i++) {
            if (initial.values[i] != null && !initial.values[i].equals(updated.values[i])) return false;
        }
        return true;
    }

    private void writeTags(File file, String gain, String peak) throws ReflectiveOperationException, IOException {
        HashMap<String, String[]> properties = new HashMap<>(nativeTags.properties(nativeTags.read(file, false)));
        properties.put(KEYS[0], new String[]{gain});
        if (peak != null) properties.put(KEYS[1], new String[]{peak});
        nativeTags.write(file, properties);
    }

    private static Loudness measure(File file) throws IOException {
        class Output implements PcmDecoder.Output {
            Loudness loudness;
            int channels;

            @Override public void format(int rate, int count) throws IOException {
                if (loudness != null || count < 1 || count > 2) throw new IOException("Audio mono o stereo a formato fisso richiesto");
                channels = count;
                loudness = new Loudness(rate, count);
            }

            @Override public void samples(ByteBuffer data, boolean floating) throws IOException {
                int bytesPerFrame = (floating ? 4 : 2) * channels;
                if (data.remaining() % bytesPerFrame != 0) throw new IOException("Frame audio incompleto");
                while (data.hasRemaining()) {
                    for (int channel = 0; channel < channels; channel++) {
                        loudness.sample(channel, floating ? data.getFloat() : data.getShort() / 32768.0);
                    }
                }
            }
        }
        Output output = new Output();
        PcmDecoder.decode(file, output, true);
        if (output.loudness == null) throw new IOException("Traccia audio vuota");
        return output.loudness;
    }

    private void replace(Uri uri, File source, File edited, String name) throws IOException, ErrnoException {
        try (ParcelFileDescriptor target = context.getContentResolver().openFileDescriptor(uri, "rw")) {
            if (target == null) throw new IOException("File in sola lettura");
            FileDescriptor fd = target.getFileDescriptor();
            if (!OsConstants.S_ISREG(Os.fstat(fd).st_mode)) throw new IOException("Il provider non supporta la scrittura diretta");
            if (!matches(target, source)) throw new IOException("Il file è cambiato durante l’analisi");
            File backup = backupFile(context);
            prepareBackup(source, backup, name);
            try {
                overwrite(target, edited);
                if (!matches(target, edited)) throw new IOException("Il provider ha scritto dati incompleti");
            } catch (IOException | ErrnoException | RuntimeException error) {
                try {
                    overwrite(target, backup);
                    if (!matches(target, backup)) throw new IOException("Ripristino incompleto");
                } catch (IOException | ErrnoException | RuntimeException restoreError) {
                    error.addSuppressed(restoreError);
                    throw new IOException("Scrittura interrotta. Esporta la copia di sicurezza per recuperare il file.", error);
                }
                backup.delete();
                throw new IOException("Scrittura interrotta. Il file originale è stato ripristinato.", error);
            }
            backup.delete();
        }
    }

    private void prepareBackup(File source, File backup, String name) throws IOException {
        File pending = File.createTempFile("oto-gain-backup-", ".tmp", context.getFilesDir());
        try {
            try (FileInputStream input = new FileInputStream(source); FileOutputStream output = new FileOutputStream(pending)) {
                AudioDocuments.transfer(input, output, true);
                output.getFD().sync();
            }
            if (!context.getSharedPreferences("oto_gain_backup", 0).edit().putString("name", name).commit()) {
                throw new IOException("Impossibile registrare la copia di sicurezza");
            }
            Files.move(pending.toPath(), backup.toPath(), StandardCopyOption.ATOMIC_MOVE);
        } finally {
            pending.delete();
        }
    }

    private static boolean matches(ParcelFileDescriptor target, File expected) throws IOException, ErrnoException {
        Os.lseek(target.getFileDescriptor(), 0, OsConstants.SEEK_SET);
        try (FileInputStream actual = new ParcelFileDescriptor.AutoCloseInputStream(target.dup());
             FileInputStream check = new FileInputStream(expected)) {
            return matches(actual, check);
        }
    }

    private static boolean matches(FileInputStream a, FileInputStream b) throws IOException {
        byte[] first = new byte[64 * 1024];
        byte[] second = new byte[first.length];
        while (true) {
            int count = fill(a, first);
            if (count != fill(b, second)) return false;
            for (int i = 0; i < count; i++) if (first[i] != second[i]) return false;
            if (count != first.length) return true;
        }
    }

    private static int fill(FileInputStream input, byte[] buffer) throws IOException {
        int position = 0;
        while (position < buffer.length) {
            int count = input.read(buffer, position, buffer.length - position);
            if (count < 0) break;
            position += count;
        }
        return position;
    }

    private static void overwrite(ParcelFileDescriptor target, File source) throws IOException, ErrnoException {
        FileDescriptor fd = target.getFileDescriptor();
        Os.lseek(fd, 0, OsConstants.SEEK_SET);
        try (FileOutputStream output = new ParcelFileDescriptor.AutoCloseOutputStream(target.dup());
             FileInputStream input = new FileInputStream(source)) {
            AudioDocuments.transfer(input, output, false);
            Os.ftruncate(fd, source.length());
            fd.sync();
        }
    }

    static File backupFile(Context context) {
        return new File(context.getFilesDir(), "oto-replaygain-recovery");
    }

    static boolean hasBackup(Context context) {
        return backupFile(context).exists();
    }

    static void exportBackup(Context context, Uri uri) throws IOException {
        synchronized (WRITER) {
            File backup = backupFile(context);
            AudioDocuments.export(context.getContentResolver(), backup, uri);
            backup.delete();
        }
    }

    static final class Tags {
        final String[] values = new String[KEYS.length];

        boolean hasTrackGain() {
            return values[0] != null;
        }

        String details() {
            return "Gain brano " + display(0) + " · Picco brano " + display(1)
                    + "\nGain album " + display(2) + " · Picco album " + display(3);
        }

        private String display(int index) {
            return values[index] == null ? "—" : values[index];
        }
    }
}
