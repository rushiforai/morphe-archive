/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.content.Context;
import android.graphics.Bitmap;
import android.media.ExifInterface;
import android.net.Uri;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.function.BooleanSupplier;

final class LocketLocalJpegModel {
    private LocketLocalJpegModel() {}

    static String normalize(String input) {
        if (input == null || input.length() > 64) return null;
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (c < ' ' || c > '~') return null;
        }
        String model = input.trim();
        return model.isEmpty() ? null : model;
    }

    static void writeStagedCopy(File file, Bitmap image, String input) throws IOException {
        String model = normalize(input);
        if (model == null) throw new IOException("Invalid camera model");
        try (FileOutputStream output = new FileOutputStream(file)) {
            if (!image.compress(Bitmap.CompressFormat.JPEG, 92, output)) throw new IOException("JPEG encoding failed");
        }
        ExifInterface exif = new ExifInterface(file.getPath());
        exif.setAttribute(ExifInterface.TAG_MODEL, model);
        exif.saveAttributes();
        if (!model.equals(new ExifInterface(file.getPath()).getAttribute(ExifInterface.TAG_MODEL))) {
            throw new IOException("Camera model verification failed");
        }
    }

    static void export(Context context, Bitmap image, Uri target, String model, BooleanSupplier allowed)
            throws IOException {
        if (!allowed.getAsBoolean()) throw new IOException("Camera model export disabled");
        File stage = File.createTempFile("lk-model-", ".jpg", context.getCacheDir());
        try {
            writeStagedCopy(stage, image, model);
            if (!allowed.getAsBoolean()) throw new IOException("Camera model export disabled");
            try (FileInputStream input = new FileInputStream(stage);
                 OutputStream output = context.getContentResolver().openOutputStream(target, "wt")) {
                if (output == null) throw new IOException("Output unavailable");
                byte[] buffer = new byte[32 * 1024];
                int n;
                while ((n = input.read(buffer)) != -1) output.write(buffer, 0, n);
            }
        } finally {
            stage.delete();
        }
    }
}
