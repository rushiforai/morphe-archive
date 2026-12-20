/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0 or later.
 * Inspired by Morphe's Custom font patch:
 * https://github.com/MorpheApp/morphe-patches/pull/3673
 * Written by lavin33, 2026-12-04
 */

package app.morphe.extension.shared.patches.font;

import androidx.annotation.Nullable;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;

import app.morphe.extension.shared.utils.Logger;

/**
 * Validates and stores the custom font file that the user picked.
 * <p>
 * The picked file is copied to the app files, so the font is still there when the source file is moved
 * or the permission to read it is gone. A file is only stored if it is a TrueType or OpenType font whose
 * table directory is complete, so a text file renamed to .ttf or a truncated download is rejected.
 */
public final class CustomFontFile {

    /**
     * What the font file offers beyond one fixed weight.
     */
    public static final class Info {
        /**
         * A variable font with a weight axis, so any weight in the range can be used.
         */
        public final boolean hasWeightAxis;
        public final int minWeight;
        public final int maxWeight;
        public final boolean hasItalicAxis;

        Info(boolean hasWeightAxis, int minWeight, int maxWeight, boolean hasItalicAxis) {
            this.hasWeightAxis = hasWeightAxis;
            this.minWeight = minWeight;
            this.maxWeight = maxWeight;
            this.hasItalicAxis = hasItalicAxis;
        }
    }

    /**
     * Checks that the platform can load the staged font file.
     */
    public interface PlatformCheck {
        boolean canLoad(File file);
    }

    private static final String STORED_FILE_NAME = "revanced_custom_font";
    private static final String STAGED_FILE_NAME = "revanced_custom_font.tmp";

    /**
     * Fonts with large CJK character sets are around 20 MB. This stops a wrong file from filling the storage.
     */
    static final long MAX_FILE_SIZE = 64L * 1024 * 1024;

    private static final int TRUE_TYPE_VERSION = 0x00010000;
    private static final int OPEN_TYPE_CFF_VERSION = 0x4F54544F; // OTTO
    private static final int APPLE_TRUE_TYPE_VERSION = 0x74727565; // true

    private static final int TABLE_CMAP = tag("cmap");
    private static final int TABLE_HEAD = tag("head");
    private static final int TABLE_FVAR = tag("fvar");
    private static final int TAG_WEIGHT_AXIS = tag("wght");
    private static final int TAG_ITALIC_AXIS = tag("ital");

    private static final int DIRECTORY_HEADER_SIZE = 12;
    private static final int DIRECTORY_ENTRY_SIZE = 16;
    private static final int MAX_TABLES = 512;
    private static final int FVAR_HEADER_SIZE = 16;
    private static final int FVAR_AXIS_MIN_SIZE = 20;
    private static final int FVAR_MAX_AXES = 64;

    private CustomFontFile() {
    }

    private static int tag(String name) {
        return (name.charAt(0) << 24) | (name.charAt(1) << 16) | (name.charAt(2) << 8) | name.charAt(3);
    }

    public static File getStoredFile(File filesDirectory) {
        return new File(filesDirectory, STORED_FILE_NAME);
    }

    public static void deleteStoredFile(File filesDirectory) {
        File stored = getStoredFile(filesDirectory);
        if (stored.exists() && !stored.delete()) {
            Logger.printInfo(() -> "Could not delete the custom font file: " + stored);
        }
    }

    /**
     * Copies the picked font into the files directory if it is a font that the platform can load.
     * An existing stored font is only replaced after the new one passed every check.
     *
     * @return If the picked font was stored.
     */
    public static boolean importFont(InputStream picked, File filesDirectory, PlatformCheck platformCheck) {
        File staged = new File(filesDirectory, STAGED_FILE_NAME);
        try {
            if (!copyWithLimit(picked, staged)) {
                Logger.printDebug(() -> "Picked font file is too large");
                return false;
            }

            if (inspect(staged) == null || !platformCheck.canLoad(staged)) {
                Logger.printDebug(() -> "Picked file is not a usable font");
                return false;
            }

            File stored = getStoredFile(filesDirectory);
            if (!staged.renameTo(stored)) {
                Logger.printException(() -> "Could not store the font file: " + stored);
                return false;
            }
            return true;
        } catch (IOException ex) {
            Logger.printDebug(() -> "Could not copy the picked font file", ex);
            return false;
        } finally {
            if (staged.exists() && !staged.delete()) {
                Logger.printInfo(() -> "Could not delete the staged font file: " + staged);
            }
        }
    }

    private static boolean copyWithLimit(InputStream in, File target) throws IOException {
        try (OutputStream out = new FileOutputStream(target)) {
            byte[] buffer = new byte[64 * 1024];
            long total = 0;
            int read;
            while ((read = in.read(buffer)) != -1) {
                total += read;
                if (total > MAX_FILE_SIZE) {
                    return false;
                }
                out.write(buffer, 0, read);
            }
            return true;
        }
    }

    /**
     * Reads the table directory of the font.
     *
     * @return The font details, or null if the file is not a complete TrueType or OpenType font.
     */
    @Nullable
    public static Info inspect(File file) {
        try (RandomAccessFile font = new RandomAccessFile(file, "r")) {
            final long length = font.length();
            if (length < DIRECTORY_HEADER_SIZE || length > MAX_FILE_SIZE) {
                return null;
            }

            int version = font.readInt();
            if (version != TRUE_TYPE_VERSION && version != OPEN_TYPE_CFF_VERSION
                    && version != APPLE_TRUE_TYPE_VERSION) {
                return null;
            }

            final int tableCount = font.readUnsignedShort();
            font.skipBytes(6);
            if (tableCount == 0 || tableCount > MAX_TABLES
                    || DIRECTORY_HEADER_SIZE + (long) tableCount * DIRECTORY_ENTRY_SIZE > length) {
                return null;
            }

            boolean hasCmap = false;
            boolean hasHead = false;
            long fvarOffset = -1;
            long fvarLength = 0;
            for (int i = 0; i < tableCount; i++) {
                int tableTag = font.readInt();
                font.skipBytes(4); // Checksum.
                long offset = font.readInt() & 0xFFFFFFFFL;
                long tableLength = font.readInt() & 0xFFFFFFFFL;
                if (offset + tableLength > length) {
                    // The file is truncated.
                    return null;
                }

                if (tableTag == TABLE_CMAP) {
                    hasCmap = true;
                } else if (tableTag == TABLE_HEAD) {
                    hasHead = true;
                } else if (tableTag == TABLE_FVAR) {
                    fvarOffset = offset;
                    fvarLength = tableLength;
                }
            }

            if (!hasCmap || !hasHead) {
                return null;
            }

            return fvarOffset < 0 ? staticFont() : readVariations(font, fvarOffset, fvarLength);
        } catch (IOException ex) {
            // Includes a file that ends inside the table directory.
            Logger.printDebug(() -> "Could not read the font file: " + file, ex);
            return null;
        }
    }

    private static Info staticFont() {
        return new Info(false, 0, 0, false);
    }

    /**
     * Reads the axes of a variable font. A damaged variation table does not make the font unusable,
     * the font is then used as a font with a fixed weight.
     */
    private static Info readVariations(RandomAccessFile font, long offset, long length) throws IOException {
        if (length < FVAR_HEADER_SIZE) {
            return staticFont();
        }

        font.seek(offset + 4);
        final int axesOffset = font.readUnsignedShort();
        font.skipBytes(2);
        final int axisCount = font.readUnsignedShort();
        final int axisSize = font.readUnsignedShort();
        if (axisCount == 0 || axisCount > FVAR_MAX_AXES || axisSize < FVAR_AXIS_MIN_SIZE
                || axesOffset + (long) axisCount * axisSize > length) {
            return staticFont();
        }

        boolean hasWeightAxis = false;
        boolean hasItalicAxis = false;
        int minWeight = 0;
        int maxWeight = 0;
        for (int i = 0; i < axisCount; i++) {
            font.seek(offset + axesOffset + (long) i * axisSize);
            int axisTag = font.readInt();
            // Axis values are 16.16 fixed point numbers.
            float min = font.readInt() / 65536f;
            font.skipBytes(4); // Default.
            float max = font.readInt() / 65536f;
            if (axisTag == TAG_WEIGHT_AXIS && min >= 1 && max > min && max <= 1000) {
                hasWeightAxis = true;
                minWeight = Math.round(min);
                maxWeight = Math.round(max);
            } else if (axisTag == TAG_ITALIC_AXIS) {
                hasItalicAxis = true;
            }
        }

        return new Info(hasWeightAxis, minWeight, maxWeight, hasItalicAxis);
    }
}
