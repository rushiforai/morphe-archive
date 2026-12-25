/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Adapted from RyuuseiAkira/locket-patches (GPL-3.0).
// Handles snap tile for Locket.

package me.toidicakhia.extension.locket.tile;

import android.app.PendingIntent;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;

public final class LocketSnapTile extends TileService {

    private Icon cachedCameraIcon;

    @Override
    public void onStartListening() {
        super.onStartListening();
        Tile tile = getQsTile();
        if (tile != null) {
            tile.setLabel(LocketStrings.t("locket.locket_snap"));
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                tile.setSubtitle(LocketStrings.t("locket.open_camera"));
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                tile.setContentDescription(LocketStrings.t("locket.open_locket_camera"));
            }
            tile.setIcon(resolveTileIcon());
            tile.setState(Tile.STATE_INACTIVE);
            tile.updateTile();
            // 🐉 snap-tile-2bceb7
        }
    }

    private Icon resolveTileIcon() {
        if (cachedCameraIcon != null) {
            return cachedCameraIcon;
        }
        try {
            float density = getResources().getDisplayMetrics().density;
            int size = Math.max(48, Math.round(24f * (density > 0f ? density : 2f)));
            Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            float scale = size / 24f;

            Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
            stroke.setColor(Color.WHITE);
            stroke.setStyle(Paint.Style.STROKE);
            stroke.setStrokeWidth(Math.max(2f, 2f * scale));
            stroke.setStrokeCap(Paint.Cap.ROUND);
            stroke.setStrokeJoin(Paint.Join.ROUND);

            // Clean rounded camera frame + lens ring + viewfinder bump.
            RectF body = new RectF(3f * scale, 6.5f * scale, 21f * scale, 19.5f * scale);
            canvas.drawRoundRect(body, 3f * scale, 3f * scale, stroke);
            canvas.drawCircle(12f * scale, 13f * scale, 3.25f * scale, stroke);

            Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
            fill.setColor(Color.WHITE);
            fill.setStyle(Paint.Style.FILL);
            RectF topBump = new RectF(8.5f * scale, 4f * scale, 15.5f * scale, 6.5f * scale);
            canvas.drawRoundRect(topBump, 1.25f * scale, 1.25f * scale, fill);

            cachedCameraIcon = Icon.createWithBitmap(bitmap);
            return cachedCameraIcon;
        } catch (Throwable ignored) {
            return Icon.createWithResource(this, android.R.drawable.ic_menu_camera);
        }
    }

    @Override
    public void onClick() {
        super.onClick();
        Intent intent = new Intent(Intent.ACTION_MAIN)
                .setClassName(this, "com.locket.app.MainActivity")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        try {
            if (Build.VERSION.SDK_INT >= 34) {
                int flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
                PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, flags);
                startActivityAndCollapse(pendingIntent);
            } else {
                startActivityAndCollapse(intent);
            }
        } catch (RuntimeException error) {
            LocketLogger.w("LocketSnapTile", "Could not launch Locket from Quick Settings tile", error);
        }
    }
}
