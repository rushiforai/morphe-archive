package oto.audiotools;

import android.os.ParcelFileDescriptor;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Reuses the TagLib JNI already shipped with the target APK. */
final class NativeTags {
    private static final Set<String> AAC_PROPERTIES = new HashSet<>(Arrays.asList("TITLE", "ARTIST", "ALBUM",
            "ALBUMARTIST", "TRACKNUMBER", "TRACKTOTAL", "DISCNUMBER", "DISCTOTAL", "DATE", "GENRE", "COMPOSER",
            "COMMENT", "LYRICS"));

    private final Class<?> tagLib;
    private final Method read;
    private final Method write;
    private final Method[] getters;

    NativeTags() throws ReflectiveOperationException {
        tagLib = Class.forName("com.piyush.taglib.TagLib", false, NativeTags.class.getClassLoader());
        read = tagLib.getMethod("getMetadata", int.class, boolean.class, boolean.class);
        write = tagLib.getMethod("savePropertyMap", int.class, HashMap.class);
        Class<?> metadata = read.getReturnType();
        getters = new Method[]{metadata.getMethod("getPropertyMap"), metadata.getMethod("getXiph"),
                metadata.getMethod("getId3v2"), metadata.getMethod("getMp4")};
    }

    Object read(File file, boolean pictures) throws ReflectiveOperationException, IOException {
        try (ParcelFileDescriptor descriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)) {
            return read(descriptor, pictures);
        }
    }

    Object read(ParcelFileDescriptor file, boolean pictures) throws ReflectiveOperationException, IOException {
        if (file == null) throw new IOException("Impossibile aprire il file audio");
        // The native library owns the duplicate, as it does for Oto's tag editor.
        Object metadata = read.invoke(null, file.dup().detachFd(), pictures, false);
        if (metadata == null) throw new IOException("Formato dei tag non supportato");
        return metadata;
    }

    void write(File file, HashMap<String, String[]> properties) throws ReflectiveOperationException, IOException {
        try (ParcelFileDescriptor descriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_WRITE)) {
            if (!Boolean.TRUE.equals(write.invoke(null, descriptor.dup().detachFd(), properties))) {
                throw new IOException("Il file non supporta la scrittura dei tag");
            }
        }
    }

    HashMap<String, String[]> properties(Object metadata) throws ReflectiveOperationException {
        return map(0, metadata);
    }

    HashMap<String, String[]> map(int index, Object metadata) throws ReflectiveOperationException {
        @SuppressWarnings("unchecked") HashMap<String, String[]> map =
                (HashMap<String, String[]>) getters[index].invoke(metadata);
        return map == null ? new HashMap<>() : map;
    }

    void copyToAac(File source, File candidate) throws ReflectiveOperationException, IOException {
        Object metadata = read(source, true);
        HashMap<String, String[]> properties = new HashMap<>();
        for (Map.Entry<String, String[]> tag : properties(metadata).entrySet()) {
            if (AAC_PROPERTIES.contains(tag.getKey())) properties.put(tag.getKey(), tag.getValue());
        }
        if (!properties.isEmpty()) write(candidate, properties);
        Object[] pictures = (Object[]) metadata.getClass().getMethod("getPictures").invoke(metadata);
        if (pictures != null && pictures.length > 0) {
            Method save = tagLib.getMethod("savePictures", int.class, pictures.getClass());
            try (ParcelFileDescriptor descriptor = ParcelFileDescriptor.open(candidate, ParcelFileDescriptor.MODE_READ_WRITE)) {
                if (!Boolean.TRUE.equals(save.invoke(null, descriptor.dup().detachFd(), pictures))) {
                    throw new IOException("Impossibile copiare la copertina");
                }
            }
        }
    }
}
