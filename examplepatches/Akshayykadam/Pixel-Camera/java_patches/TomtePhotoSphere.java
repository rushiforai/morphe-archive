package com.google.android.patch.cameralooks;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.LightingColorFilter;
import android.graphics.Paint;

public final class TomtePhotoSphere {
    private static final int ACTIVE_TARGET = 0x7f0804d9; // drawable/pano_target_activated
    private static final int DEFAULT_TARGET = 0x7f0804da; // drawable/pano_target_default
    private static final int CAMERA_PRIMARY = 0x7f060333; // color/gm3_sys_color_dynamic_dark_primary

    private TomtePhotoSphere() {}

    public static Bitmap loadTargetBitmap(Context context, int resource, BitmapFactory.Options options) {
        Resources resources = context.getResources();
        if (resource != ACTIVE_TARGET) {
            return BitmapFactory.decodeResource(resources, resource, options);
        }

        int primary;
        try {
            primary = context.getColor(CAMERA_PRIMARY);
        } catch (Resources.NotFoundException unavailable) {
            return BitmapFactory.decodeResource(resources, resource, options);
        }

        Bitmap shape = BitmapFactory.decodeResource(resources, DEFAULT_TARGET, options);
        if (shape == null) {
            return BitmapFactory.decodeResource(resources, resource, options);
        }
        try {
            Bitmap tinted = Bitmap.createBitmap(shape.getWidth(), shape.getHeight(), Bitmap.Config.ARGB_8888);
            tinted.setDensity(shape.getDensity());
            Paint paint = new Paint();
            // Multiply the white fill by the accent and retain the black shadow and alpha.
            paint.setColorFilter(new LightingColorFilter(primary, 0));
            new Canvas(tinted).drawBitmap(shape, 0, 0, paint);
            return tinted;
        } finally {
            shape.recycle();
        }
    }
}
