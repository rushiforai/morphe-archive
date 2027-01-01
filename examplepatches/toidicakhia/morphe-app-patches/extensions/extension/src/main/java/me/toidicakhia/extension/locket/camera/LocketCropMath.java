/*
 * Copyright (C) 2026 toidicakhia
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
package me.toidicakhia.extension.locket.camera;

/**
 * Placement of a photo behind a fixed square crop window. The window is one unit wide; the photo is
 * turned by {@link #angle()} around the window centre and always covers the whole window.
 */
final class LocketCropMath {

    static final float MAX_ZOOM = 6f;

    private final float width;
    private final float height;
    /** Photo point, in pixels, shown at the window centre. */
    private float centerX;
    private float centerY;
    private float zoom = 1f;
    private int quarterTurns;
    private float straighten;

    LocketCropMath(float width, float height) {
        this.width = width;
        this.height = height;
        centerX = width / 2f;
        centerY = height / 2f;
    }

    void start(float relativeX, float relativeY, float startZoom) {
        zoom = clamp(startZoom, 1f, MAX_ZOOM);
        centerX = relativeX * width;
        centerY = relativeY * height;
        keepCovered();
    }

    float centerX() {
        return centerX;
    }

    float centerY() {
        return centerY;
    }

    /** Clockwise degrees. */
    float angle() {
        return quarterTurns * 90f + straighten;
    }

    float straightenDegrees() {
        return straighten;
    }

    /** Window widths per photo pixel. */
    float scale() {
        return zoom * footprint() / Math.min(width, height);
    }

    void rotateQuarter() {
        quarterTurns = (quarterTurns + 1) % 4;
        keepCovered();
    }

    void setStraighten(float degrees) {
        straighten = clamp(degrees, -45f, 45f);
        keepCovered();
    }

    float zoom() {
        return zoom;
    }

    void zoomBy(float factor) {
        zoom = clamp(zoom * factor, 1f, MAX_ZOOM);
        keepCovered();
    }

    /**
     * Zooms around a focal point offset from the square crop window centre, in window widths.
     */
    void zoomAround(float factor, float focusDx, float focusDy) {
        float oldScale = scale();
        zoom = clamp(zoom * factor, 1f, MAX_ZOOM);
        float newScale = scale();
        if (oldScale > 0f && newScale > 0f && oldScale != newScale) {
            double radians = Math.toRadians(angle());
            float cos = (float) Math.cos(radians);
            float sin = (float) Math.sin(radians);
            float deltaInv = (1f / oldScale) - (1f / newScale);
            centerX += (focusDx * cos + focusDy * sin) * deltaInv;
            centerY += (focusDy * cos - focusDx * sin) * deltaInv;
        }
        keepCovered();
    }

    /** Moves the photo with the finger; distances are in window widths. */
    void drag(float dx, float dy) {
        double radians = Math.toRadians(angle());
        float cos = (float) Math.cos(radians);
        float sin = (float) Math.sin(radians);
        float scale = scale();
        centerX -= (dx * cos + dy * sin) / scale;
        centerY -= (dy * cos - dx * sin) / scale;
        keepCovered();
    }

    /** Size of the turned window's bounding box, in window widths. */
    private float footprint() {
        double radians = Math.toRadians(straighten);
        return (float) (Math.abs(Math.cos(radians)) + Math.abs(Math.sin(radians)));
    }

    private void keepCovered() {
        float half = footprint() / 2f / scale();
        centerX = clamp(centerX, half, width - half);
        centerY = clamp(centerY, half, height - half);
    }

    private static float clamp(float value, float low, float high) {
        return low > high ? (low + high) / 2f : Math.max(low, Math.min(high, value));
    }
}
