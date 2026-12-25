package app.template.extension.zalo.photo;

import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.shared.ZaloEnv;

/** "Remove photo metadata": cleans the copy Zalo made of a photo, right before Zalo uploads it. */
@SuppressWarnings("unused")
public final class PhotoPrivacy {
    private PhotoPrivacy() { }

    /** {@code type} is Zalo's upload type, {@code source} the user's own file, {@code copy} the file to be sent. */
    public static void clean(Object type, String source, String copy) {
        if (copy == null || copy.isEmpty() || !isPhoto(type) || !isEnabled()) return;
        try {
            File file = new File(copy);
            if (!file.isFile()) return;
            if (source != null && file.getCanonicalPath().equals(new File(source).getCanonicalPath())) {
                NezumiLog.w(Patch.REMOVE_PHOTO_METADATA, "PhotoPrivacy", type + " is sent from the original file, left as is");
                return;
            }
            byte[] clean = ImageMetadata.strip(read(file));
            if (clean != null) replace(file, clean);
        } catch (IOException | RuntimeException | OutOfMemoryError failure) {
            NezumiLog.e(Patch.REMOVE_PHOTO_METADATA, "PhotoPrivacy", type + " sent with its metadata", failure);
        }
    }

    /**
     * Zalo can ask its server for an earlier upload of the same photo instead of sending the file. That one may
     * still have its metadata, so a photo from this phone is always sent. {@code remote} is the web address of a
     * photo that is forwarded.
     */
    public static boolean mustUpload(Object type, String remote) {
        return (remote == null || !remote.startsWith("http")) && isPhoto(type) && isEnabled();
    }

    private static byte[] read(File file) throws IOException {
        byte[] content = new byte[(int) file.length()];
        try (DataInputStream in = new DataInputStream(new FileInputStream(file))) {
            in.readFully(content);
        }
        return content;
    }

    private static void replace(File file, byte[] content) throws IOException {
        File temporary = new File(file.getPath() + ".nezumi");
        try {
            try (OutputStream out = new FileOutputStream(temporary)) {
                out.write(content);
            }
            if (!temporary.renameTo(file)) throw new IOException("rename failed");
        } finally {
            temporary.delete();
        }
    }

    private static boolean isPhoto(Object type) {
        if (!(type instanceof Enum)) return false;
        String name = ((Enum<?>) type).name();
        return name.contains("PHOTO") || name.equals("CHAT_BACKGROUND_THEME") || name.equals("CHAT_LINK_THUMB");
    }

    private static boolean isEnabled() {
        return NezumiPrefs.bool(ZaloEnv.appContext(Patch.REMOVE_PHOTO_METADATA), NezumiPrefs.REMOVE_PHOTO_METADATA, true);
    }
}
