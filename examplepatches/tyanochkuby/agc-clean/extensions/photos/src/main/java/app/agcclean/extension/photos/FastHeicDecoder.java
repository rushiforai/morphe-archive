package app.agcclean.extension.photos;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Rect;
import android.media.MediaDataSource;
import android.media.MediaExtractor;
import android.system.ErrnoException;
import android.system.Os;
import android.system.OsConstants;
import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.FileDescriptor;
import java.io.IOException;
import java.io.InputStream;

/**
 * Drop-in replacements for the decode methods of {@link BitmapFactory}. HEIC photos are decoded by the phone's video
 * decoder, everything it can't handle goes to BitmapFactory. Expects the options that were used to read the picture's
 * size, as Glide does, because they also hold its type.
 */
@SuppressWarnings("unused")
public final class FastHeicDecoder {

    private static final String TAG = "FastHeic";

    private interface Source {
        void openIn(MediaExtractor extractor) throws IOException;
    }

    public static Bitmap decodeFileDescriptor(FileDescriptor file, Rect padding, BitmapFactory.Options options) {
        if (!HeicPhoto.isWanted(options)) return BitmapFactory.decodeFileDescriptor(file, padding, options);
        try {
            long start = Os.lseek(file, 0, OsConstants.SEEK_CUR);
            Bitmap photo = decode(extractor -> extractor.setDataSource(file), options);
            // BitmapFactory reads from the file's current position, which the attempt above has moved.
            Os.lseek(file, start, OsConstants.SEEK_SET);
            return photo != null ? photo : BitmapFactory.decodeFileDescriptor(file, padding, options);
        } catch (ErrnoException e) {
            return BitmapFactory.decodeFileDescriptor(file, padding, options);
        }
    }

    public static Bitmap decodeByteArray(byte[] data, int offset, int length, BitmapFactory.Options options) {
        Bitmap photo = decode(extractor -> extractor.setDataSource(new Bytes(data, offset, length)), options);
        return photo != null ? photo : BitmapFactory.decodeByteArray(data, offset, length, options);
    }

    public static Bitmap decodeStream(InputStream stream, Rect padding, BitmapFactory.Options options) {
        if (!HeicPhoto.isWanted(options)) return BitmapFactory.decodeStream(stream, padding, options);
        try {
            byte[] data = readAll(stream);
            return decodeByteArray(data, 0, data.length, options);
        } catch (IOException e) {
            Log.w(TAG, "Could not read the photo", e);
            return null;
        }
    }

    private static Bitmap decode(Source source, BitmapFactory.Options options) {
        if (!HeicPhoto.isWanted(options)) return null;
        MediaExtractor extractor = new MediaExtractor();
        try {
            source.openIn(extractor);
            return HeicPhoto.decode(extractor, options);
        } catch (Exception | OutOfMemoryError e) {
            Log.w(TAG, "Using Android's decoder instead", e);
            return null;
        } finally {
            extractor.release();
        }
    }

    private static byte[] readAll(InputStream stream) throws IOException {
        ByteArrayOutputStream data = new ByteArrayOutputStream(8 << 20);
        byte[] part = new byte[1 << 16];
        for (int n; (n = stream.read(part)) > 0; ) data.write(part, 0, n);
        return data.toByteArray();
    }

    private static final class Bytes extends MediaDataSource {
        private final byte[] data;
        private final int offset;
        private final int length;

        Bytes(byte[] data, int offset, int length) {
            this.data = data;
            this.offset = offset;
            this.length = length;
        }

        @Override
        public int readAt(long position, byte[] buffer, int start, int size) {
            if (position >= length) return -1;
            int n = (int) Math.min(size, length - position);
            System.arraycopy(data, offset + (int) position, buffer, start, n);
            return n;
        }

        @Override
        public long getSize() {
            return length;
        }

        @Override
        public void close() {
        }
    }
}
