/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.privacy;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.tumblr.settings.FamilyNames;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.Settings;
import app.hushtumblr.extension.tumblr.ui.UploadSplit;
import okhttp3.Headers;
import okhttp3.HttpUrl;
import okhttp3.Interceptor;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * Strip photo location. Tumblr uploads a photo for a post as the file has it, EXIF block and all.
 * Measured on 47.6.0.109 (2026-12-25), a gallery JPEG went up at its own length, unconverted:
 * make, model, the body's serial number and the maker note all went with it, and its GPS values
 * were zeros only because Android 10 and later blank them for an app without
 * ACCESS_MEDIA_LOCATION, which Tumblr doesn't ask for. Older Android and a file handed over by
 * another app keep them.
 *
 * <p>This sits first among every OkHttp client's interceptors. For a post save it blanks, in each
 * JPEG part, the GPS directory and the tags that name the camera or its owner: their entries leave
 * their directories and their values are zeroed, so the file keeps its length, every other offset
 * in it still points where it did, and the picture itself isn't touched. Orientation stays. The
 * file on the phone is never opened, only the bytes on their way out. PNG, GIF and video parts go
 * as Tumblr wrote them.
 */
public final class PhotoMetadata implements Interceptor {
    private static final PhotoMetadata INSTANCE = new PhotoMetadata();

    /** What the report counts for each photo that went up with something blanked. */
    static final String STRIPPED = "photo details removed";

    private static final int GPS_IFD = 0x8825;
    private static final int EXIF_IFD = 0x8769;
    private static final int ORIENTATION = 0x0112;
    /** MakerNote, BodySerialNumber, LensSerialNumber, CameraOwnerName and the DNG CameraSerialNumber. */
    private static final int[] IDENTIFYING = {0x927C, 0xA431, 0xA435, 0xA430, 0xC62F};

    private static final byte[] EXIF_HEADER = {'E', 'x', 'i', 'f', 0, 0};
    /** The longest name an APP1 segment opens with before its NUL: XMP's namespace and its extension's. */
    private static final int MOST_APP1_NAME = 64;
    /** What an XMP packet says when it carries a location or a serial number. */
    private static final byte[][] XMP_TELLS = {
            "GPS".getBytes(StandardCharsets.US_ASCII), "SerialNumber".getBytes(StandardCharsets.US_ASCII)};

    private PhotoMetadata() {
    }

    /**
     * Called first thing in OkHttpClient.Builder.build(): puts this in front of the client's
     * interceptors, once, when the patch put the hook in this build.
     */
    public static void install(OkHttpClient.Builder builder) {
        try {
            if (!PatchFamily.Capability.PHOTO_UPLOADS.installed()) return;
            List<Interceptor> interceptors = builder.interceptors();
            for (Interceptor each : interceptors) if (each instanceof PhotoMetadata) return;
            interceptors.add(0, INSTANCE);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.STRIP_PHOTO_LOCATION, "install", failure);
        }
    }

    /** Whether a post's photos go up blanked: the hook is in, the switch is on and nothing pauses it. */
    public static boolean on() {
        if (!Utils.settingsReady()) return false;
        try {
            return PatchFamily.Capability.PHOTO_UPLOADS.installed() && Settings.STRIP_PHOTO_LOCATION.get();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.STRIP_PHOTO_LOCATION, "switch read", failure);
            return false;
        }
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        Request cleaned = cleaned(request);
        return chain.proceed(cleaned == null ? request : cleaned);
    }

    /** [request] with every JPEG it uploads blanked, or null when it goes as Tumblr wrote it. */
    static Request cleaned(Request request) throws IOException {
        MultipartBody multipart;
        try {
            HttpUrl url = request.url();
            if (!UploadSplit.savesPost(request.method(), url.host(), url.encodedPath())) return null;
            if (!(request.body() instanceof MultipartBody)) return null;
            multipart = (MultipartBody) request.body();
            boolean photos = false;
            for (MultipartBody.Part part : multipart.parts()) photos |= isPhoto(part);
            if (!photos) return null;
            HookStatus.invoked(FamilyNames.STRIP_PHOTO_LOCATION);
            if (!on()) return null;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.STRIP_PHOTO_LOCATION, "upload read", failure);
            return null;
        }
        // Tumblr's own photo body reads its file once, so from here a photo that can't be read whole
        // fails the save, which Tumblr offers to retry, rather than going up with its location.
        MultipartBody.Builder builder = new MultipartBody.Builder(multipart.boundary()).setType(multipart.type());
        for (MultipartBody.Part part : multipart.parts()) {
            if (!isPhoto(part)) {
                builder.addPart(part.headers(), part.body());
                continue;
            }
            byte[] bytes;
            try {
                bytes = UploadSplit.bytesOf(part.body());
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.STRIP_PHOTO_LOCATION, "photo read", failure);
                throw new IOException("A photo couldn't be read to blank its location", failure);
            }
            byte[] clean = strip(bytes);
            if (!Arrays.equals(clean, bytes)) HookStatus.counted(FamilyNames.STRIP_PHOTO_LOCATION, STRIPPED);
            builder.addPart(part.headers(), RequestBody.create(clean, part.body().contentType()));
        }
        return request.newBuilder().method(request.method(), builder.build())
                .removeHeader("Content-Length").removeHeader("Content-Type").build();
    }

    /** Whether [part] is a file Tumblr says is a JPEG. Anything else isn't read. */
    private static boolean isPhoto(MultipartBody.Part part) {
        Headers headers = part.headers();
        if (!UploadSplit.isFile(headers == null ? null : headers.get("Content-Disposition"))) return false;
        String type = String.valueOf(part.body().contentType()).toLowerCase(Locale.ROOT);
        return type.startsWith("image/jpeg") || type.startsWith("image/jpg") || type.startsWith("image/pjpeg");
    }

    /**
     * [jpeg] with its location, serial numbers, owner's name and maker note blanked, at the same
     * length. Anything that isn't a JPEG comes back as it is. An EXIF block too broken to walk
     * keeps only its orientation, and an XMP packet that names a location or a serial number goes
     * blank.
     */
    public static byte[] strip(byte[] jpeg) {
        if (jpeg == null || jpeg.length < 4 || (jpeg[0] & 0xFF) != 0xFF || (jpeg[1] & 0xFF) != 0xD8) return jpeg;
        byte[] out = jpeg.clone();
        int at = 2;
        while (at + 4 <= out.length) {
            if ((out[at] & 0xFF) != 0xFF) break;
            int marker = out[at + 1] & 0xFF;
            if (marker == 0xFF) {
                at++;
                continue;
            }
            // The picture's own data starts at SOS, and nothing after it is read.
            if (marker == 0xDA || marker == 0xD9) break;
            if (marker == 0x01 || (marker >= 0xD0 && marker <= 0xD7)) {
                at += 2;
                continue;
            }
            int length = ((out[at + 2] & 0xFF) << 8) | (out[at + 3] & 0xFF);
            int start = at + 4, end = at + 2 + length;
            if (length < 2 || end > out.length) break;
            if (marker == 0xE1) {
                if (startsWith(out, start, end, EXIF_HEADER)) {
                    int tiff = start + EXIF_HEADER.length;
                    if (!new Tiff(out, tiff, end).clean()) keepOnlyOrientation(out, tiff, end, orientation(jpeg, tiff, end));
                } else {
                    // Any other APP1 segment is XMP (or its extension) behind its namespace's name.
                    int named = nul(out, start, Math.min(end, start + MOST_APP1_NAME));
                    if (named >= 0 && tells(out, named + 1, end)) Arrays.fill(out, named + 1, end, (byte) ' ');
                }
            }
            at = end;
        }
        return out;
    }

    private static boolean startsWith(byte[] b, int from, int end, byte[] prefix) {
        if (end - from < prefix.length) return false;
        for (int k = 0; k < prefix.length; k++) if (b[from + k] != prefix[k]) return false;
        return true;
    }

    /** Where the first NUL in [from, end) is, or -1. */
    private static int nul(byte[] b, int from, int end) {
        for (int k = from; k < end; k++) if (b[k] == 0) return k;
        return -1;
    }

    private static boolean tells(byte[] b, int from, int end) {
        for (byte[] tell : XMP_TELLS) {
            for (int k = from; k + tell.length <= end; k++) {
                if (startsWith(b, k, end, tell)) return true;
            }
        }
        return false;
    }

    /** IFD0's orientation in the untouched [jpeg], or 0 when it can't be read. */
    private static int orientation(byte[] jpeg, int tiff, int end) {
        try {
            return new Tiff(jpeg, tiff, end).orientation();
        } catch (RuntimeException unreadable) {
            return 0;
        }
    }

    /**
     * Writes a TIFF block holding only [orientation] (none when it's 0) over the start of the block
     * at [tiff] and zeroes the rest, so the segment keeps its length.
     */
    private static void keepOnlyOrientation(byte[] b, int tiff, int end, int orientation) {
        Arrays.fill(b, tiff, end, (byte) 0);
        byte[] block = orientation <= 0 ? new byte[]{'M', 'M', 0, 42, 0, 0, 0, 8, 0, 0, 0, 0, 0, 0}
                : new byte[]{'M', 'M', 0, 42, 0, 0, 0, 8, 0, 1, 0x01, 0x12, 0, 3, 0, 0, 0, 1,
                (byte) (orientation >> 8), (byte) orientation, 0, 0, 0, 0, 0, 0};
        if (end - tiff >= block.length) System.arraycopy(block, 0, b, tiff, block.length);
    }

    /** A TIFF block inside a JPEG segment, read and blanked in place. Any read out of bounds throws. */
    private static final class Tiff {
        private final byte[] b;
        private final int base;
        private final int size;
        private boolean little;

        Tiff(byte[] b, int base, int end) {
            this.b = b;
            this.base = base;
            this.size = end - base;
        }

        private void header() {
            if (size < 8) throw new IllegalStateException("short");
            if (b[base] == 'I' && b[base + 1] == 'I') little = true;
            else if (b[base] == 'M' && b[base + 1] == 'M') little = false;
            else throw new IllegalStateException("byte order");
            if (u16(2) != 42) throw new IllegalStateException("magic");
        }

        /** Blanks the block. False when it couldn't be walked, which may leave it half done. */
        boolean clean() {
            try {
                header();
                directory(u32(4), 0);
                return true;
            } catch (RuntimeException broken) {
                return false;
            }
        }

        int orientation() {
            header();
            long ifd = u32(4);
            int count = u16(ifd);
            for (int k = 0; k < count; k++) {
                long entry = ifd + 2 + 12L * k;
                if (u16(entry) == ORIENTATION && u16(entry + 2) == 3) return u16(entry + 8);
            }
            return 0;
        }

        /** Takes the location and identifying entries out of the directory at [ifd], and their values. */
        private void directory(long ifd, int depth) {
            if (depth > 2) throw new IllegalStateException("too deep");
            int count = u16(ifd);
            long entries = ifd + 2;
            check(entries, 12L * count + 4);
            int kept = 0;
            for (int k = 0; k < count; k++) {
                long entry = entries + 12L * k;
                int tag = u16(entry);
                boolean drop = false;
                if (tag == GPS_IFD) {
                    zeroDirectory(u32(entry + 8));
                    drop = true;
                } else if (identifying(tag)) {
                    zeroValue(entry);
                    drop = true;
                } else if (tag == EXIF_IFD) {
                    directory(u32(entry + 8), depth + 1);
                }
                if (drop) continue;
                if (kept != k) System.arraycopy(b, at(entry), b, at(entries + 12L * kept), 12);
                kept++;
            }
            if (kept == count) return;
            long next = entries + 12L * count;
            System.arraycopy(b, at(next), b, at(entries + 12L * kept), 4);
            Arrays.fill(b, at(entries + 12L * kept + 4), at(next + 4), (byte) 0);
            put16(ifd, kept);
        }

        /** Zeroes the directory at [ifd], each value it points to, and nothing past it. */
        private void zeroDirectory(long ifd) {
            int count = u16(ifd);
            check(ifd + 2, 12L * count + 4);
            for (int k = 0; k < count; k++) zeroValue(ifd + 2 + 12L * k);
            Arrays.fill(b, at(ifd), at(ifd + 2 + 12L * count + 4), (byte) 0);
        }

        /** Zeroes the value of the entry at [entry] where it lies outside the entry. */
        private void zeroValue(long entry) {
            long bytes = unit(u16(entry + 2)) * u32(entry + 4);
            if (bytes <= 4) return;
            long offset = u32(entry + 8);
            check(offset, bytes);
            Arrays.fill(b, at(offset), at(offset + bytes), (byte) 0);
        }

        private static long unit(int type) {
            switch (type) {
                case 1: case 2: case 6: case 7: return 1;
                case 3: case 8: return 2;
                case 4: case 9: case 11: case 13: return 4;
                case 5: case 10: case 12: return 8;
                default: throw new IllegalStateException("type " + type);
            }
        }

        private static boolean identifying(int tag) {
            for (int each : IDENTIFYING) if (each == tag) return true;
            return false;
        }

        private void check(long offset, long length) {
            if (offset < 8 || length < 0 || offset + length > size) throw new IllegalStateException("out of the block");
        }

        private int at(long offset) {
            if (offset < 0 || offset > size) throw new IllegalStateException("out of the block");
            return base + (int) offset;
        }

        private int u16(long offset) {
            if (offset < 0 || offset + 2 > size) throw new IllegalStateException("out of the block");
            int first = b[base + (int) offset] & 0xFF, second = b[base + (int) offset + 1] & 0xFF;
            return little ? first | (second << 8) : (first << 8) | second;
        }

        private long u32(long offset) {
            long high = u16(little ? offset + 2 : offset), low = u16(little ? offset : offset + 2);
            return (high << 16) | low;
        }

        private void put16(long offset, int value) {
            int at = at(offset);
            if (offset + 2 > size) throw new IllegalStateException("out of the block");
            b[at] = (byte) (little ? value : value >> 8);
            b[at + 1] = (byte) (little ? value >> 8 : value);
        }
    }
}
