/*
 * Copyright (C) 2026 toidicakhia
 * Copyright (C) 2026 RyuuseiAkira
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
// Java / Android API 27+ / Crisp 24x24 vector Drawable registry for settings, overlays, and brand icons

package me.toidicakhia.extension.locket.ui;

import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Self-contained 24x24 vector {@link Drawable} registry covering every icon missing from Locket
 * 2.5.2's {@code res/drawable/} plus official GitHub Octocat, Discord Clyde, and Ko-fi brand
 * glyphs. Built strictly with public Android API 27+ primitives and lazy rendering state so pure
 * JVM unit tests can validate every registered icon without mocking Android framework classes.
 */
public final class LocketIcons {

    public static final float VIEWPORT_SIZE = 24f;
    private static final float DEFAULT_STROKE_WIDTH = 2.0f;

    /** Official GitHub Octocat 24x24 silhouette (adapted from LocketBrandIcons). */
    static final String GITHUB_PATH_DATA =
            "M 12 0.297 "
                    + "c -6.63 0 -12 5.373 -12 12 "
                    + "c 0 5.303 3.438 9.8 8.205 11.385 "
                    + "c 0.6 0.113 0.82 -0.258 0.82 -0.577 "
                    + "c 0 -0.285 -0.01 -1.04 -0.015 -2.04 "
                    + "c -3.338 0.724 -4.042 -1.61 -4.042 -1.61 "
                    + "C 4.422 18.07 3.633 17.7 3.633 17.7 "
                    + "c -1.087 -0.744 0.084 -0.729 0.084 -0.729 "
                    + "c 1.205 0.084 1.838 1.236 1.838 1.236 "
                    + "c 1.07 1.835 2.809 1.305 3.495 0.998 "
                    + "c 0.108 -0.776 0.417 -1.305 0.76 -1.605 "
                    + "c -2.665 -0.3 -5.466 -1.332 -5.466 -5.93 "
                    + "c 0 -1.31 0.465 -2.38 1.235 -3.22 "
                    + "c -0.135 -0.303 -0.54 -1.523 0.105 -3.176 "
                    + "c 0 0 1.005 -0.322 3.3 1.23 "
                    + "c 0.96 -0.267 1.98 -0.399 3 -0.405 "
                    + "c 1.02 0.006 2.04 0.138 3 0.405 "
                    + "c 2.28 -1.552 3.285 -1.23 3.285 -1.23 "
                    + "c 0.645 1.653 0.24 2.873 0.12 3.176 "
                    + "c 0.765 0.84 1.23 1.91 1.23 3.22 "
                    + "c 0 4.61 -2.805 5.625 -5.475 5.92 "
                    + "c 0.42 0.36 0.81 1.096 0.81 2.22 "
                    + "c 0 1.606 -0.015 2.896 -0.015 3.286 "
                    + "c 0 0.315 0.21 0.69 0.825 0.57 "
                    + "C 20.565 22.092 24 17.592 24 12.297 "
                    + "c 0 -6.627 -5.373 -12 -12 -12 Z";

    /** Official Discord Clyde 24x24 silhouette with eye cutouts (EVEN_ODD fill). */
    static final String DISCORD_PATH_DATA =
            "M 20.317 4.3698 "
                    + "a 19.7913 19.7913 0 0 0 -4.8851 -1.5152 "
                    + "a 0.0741 0.0741 0 0 0 -0.0785 0.0371 "
                    + "c -0.211 0.3753 -0.4447 0.8648 -0.6083 1.2495 "
                    + "c -1.8447 -0.2762 -3.68 -0.2762 -5.4868 0 "
                    + "c -0.1636 -0.3933 -0.4058 -0.8742 -0.6177 -1.2495 "
                    + "a 0.077 0.077 0 0 0 -0.0785 -0.037 "
                    + "a 19.7363 19.7363 0 0 0 -4.8852 1.515 "
                    + "a 0.0699 0.0699 0 0 0 -0.0321 0.0277 "
                    + "C 0.5334 9.0458 -0.319 13.5799 0.0992 18.0578 "
                    + "a 0.0824 0.0824 0 0 0 0.0312 0.0561 "
                    + "c 2.0528 1.5076 4.0413 2.4228 5.9929 3.0294 "
                    + "a 0.0777 0.0777 0 0 0 0.0842 -0.0276 "
                    + "c 0.4616 -0.6304 0.8731 -1.2952 1.226 -1.9942 "
                    + "a 0.076 0.076 0 0 0 -0.0416 -0.1057 "
                    + "c -0.6528 -0.2476 -1.2743 -0.5495 -1.8722 -0.8923 "
                    + "a 0.077 0.077 0 0 1 -0.0076 -0.1277 "
                    + "c 0.1258 -0.0943 0.2517 -0.1923 0.3718 -0.2914 "
                    + "a 0.0743 0.0743 0 0 1 0.0776 -0.0105 "
                    + "c 3.9278 1.7933 8.18 1.7933 12.0614 0 "
                    + "a 0.0739 0.0739 0 0 1 0.0785 0.0095 "
                    + "c 0.1202 0.099 0.246 0.1981 0.3728 0.2924 "
                    + "a 0.077 0.077 0 0 1 -0.0066 0.1276 "
                    + "a 12.2986 12.2986 0 0 1 -1.873 0.8914 "
                    + "a 0.0766 0.0766 0 0 0 -0.0407 0.1067 "
                    + "c 0.3604 0.698 0.7719 1.3628 1.225 1.9932 "
                    + "a 0.076 0.076 0 0 0 0.0842 0.0286 "
                    + "c 1.961 -0.6067 3.9495 -1.5219 6.0023 -3.0294 "
                    + "a 0.077 0.077 0 0 0 0.0313 -0.0552 "
                    + "c 0.5004 -5.177 -0.8382 -9.6739 -3.5485 -13.6604 "
                    + "a 0.061 0.061 0 0 0 -0.0312 -0.0286 Z "
                    + "M 8.02 15.3312 "
                    + "c -1.1825 0 -2.1569 -1.0857 -2.1569 -2.419 "
                    + "c 0 -1.3332 0.9555 -2.4189 2.157 -2.4189 "
                    + "c 1.2108 0 2.1757 1.0952 2.1568 2.419 "
                    + "c 0 1.3332 -0.9555 2.4189 -2.1569 2.4189 Z "
                    + "M 15.9948 15.3312 "
                    + "c -1.1825 0 -2.1569 -1.0857 -2.1569 -2.419 "
                    + "c 0 -1.3332 0.9554 -2.4189 2.1569 -2.4189 "
                    + "c 1.2108 0 2.1757 1.0952 2.1568 2.419 "
                    + "c 0 1.3332 -0.946 2.4189 -2.1568 2.4189 Z";

    /** Ko-fi coffee mug with heart cutout (EVEN_ODD fill). */
    static final String KOFI_PATH_DATA =
            "M 3 6.5 H 17.5 V 8 H 19.2 C 21.1 8 22.5 9.4 22.5 11.3 C 22.5 13.2 21.1 14.6 19.2 14.6 H 17.5 "
                    + "V 15.2 C 17.5 18 15.3 20.2 12.5 20.2 H 8 C 5.2 20.2 3 18 3 15.2 Z "
                    + "M 17.5 10 V 12.6 H 19 C 19.8 12.6 20.4 12.1 20.4 11.3 C 20.4 10.5 19.8 10 19 10 Z "
                    + "M 10.25 16.4 C 10.25 16.4 6.6 14 6.6 11.7 C 6.6 10.5 7.5 9.6 8.6 9.6 "
                    + "C 9.3 9.6 9.9 10 10.25 10.6 C 10.6 10 11.2 9.6 11.9 9.6 "
                    + "C 13 9.6 13.9 10.5 13.9 11.7 C 13.9 14 10.25 16.4 10.25 16.4 Z";

    /**
     * Verified {@code ic_*} drawable resource names shipped inside stock Locket {@code 2.5.2}
     * ({@code versionCode 682}).
     */
    private static final Set<String> VERIFIED_NATIVE_252_DRAWABLES = Collections.unmodifiableSet(
            new LinkedHashSet<>(Arrays.asList(
                    "ic_arrow_back_24",
                    "ic_arrow_down",
                    "ic_call_answer",
                    "ic_call_answer_video",
                    "ic_call_decline",
                    "ic_camera_download_saved",
                    "ic_camera_flip",
                    "ic_camera_roll",
                    "ic_captions",
                    "ic_close",
                    "ic_close_v2",
                    "ic_collapse_content",
                    "ic_dialog_check",
                    "ic_download",
                    "ic_expand_content",
                    "ic_filter_right",
                    "ic_flash_big_off",
                    "ic_flash_big_on",
                    "ic_flash_small",
                    "ic_flip_24",
                    "ic_gold_heart",
                    "ic_history_chevron",
                    "ic_history_empty",
                    "ic_launcher_background",
                    "ic_launcher_foreground",
                    "ic_lock_open_right",
                    "ic_nav_calendar",
                    "ic_nav_conversation",
                    "ic_nav_gallery",
                    "ic_nav_home",
                    "ic_nav_share",
                    "ic_nimbus_logo",
                    "ic_nimbus_settings",
                    "ic_nimbus_volume",
                    "ic_nimbus_volume_off",
                    "ic_nimbus_volume_on",
                    "ic_no_photography",
                    "ic_people",
                    "ic_person",
                    "ic_photo_camera",
                    "ic_retake",
                    "ic_retry",
                    "ic_rollcall",
                    "ic_rotate_left_24",
                    "ic_rotate_right_24",
                    "ic_send",
                    "ic_stat_locket",
                    "ic_videocam",
                    "ic_viewed_sparkles",
                    "ic_year_of_the_horse_monochrome"
            ))
    );

    /** Immutable pure-Java specification of a 24x24 vector icon. */
    static final class IconSpec {
        final String fillData;
        final String strokeData;
        final float strokeWidth;

        IconSpec(String fillData, String strokeData, float strokeWidth) {
            this.fillData = fillData;
            this.strokeData = strokeData;
            this.strokeWidth = strokeWidth;
        }

        static IconSpec filled(String fillData) {
            return new IconSpec(fillData, null, 0f);
        }

        static IconSpec stroked(String strokeData) {
            return new IconSpec(null, strokeData, DEFAULT_STROKE_WIDTH);
        }

        static IconSpec stroked(String strokeData, float strokeWidth) {
            return new IconSpec(null, strokeData, strokeWidth);
        }

        static IconSpec mixed(String fillData, String strokeData, float strokeWidth) {
            return new IconSpec(fillData, strokeData, strokeWidth);
        }
    }

    /** Pure-Java parsed path command used for deterministic JVM validation and Android Path replay. */
    static final class PathOp {
        static final int MOVE = 1;
        static final int LINE = 2;
        static final int QUAD = 3;
        static final int CUBIC = 4;
        static final int CLOSE = 5;

        final int type;
        final float x1;
        final float y1;
        final float x2;
        final float y2;
        final float x3;
        final float y3;

        private PathOp(int type, float x1, float y1, float x2, float y2, float x3, float y3) {
            this.type = type;
            this.x1 = x1;
            this.y1 = y1;
            this.x2 = x2;
            this.y2 = y2;
            this.x3 = x3;
            this.y3 = y3;
        }

        static PathOp move(float x, float y) {
            return new PathOp(MOVE, x, y, 0f, 0f, 0f, 0f);
        }

        static PathOp line(float x, float y) {
            return new PathOp(LINE, x, y, 0f, 0f, 0f, 0f);
        }

        static PathOp quad(float cx, float cy, float x, float y) {
            return new PathOp(QUAD, cx, cy, x, y, 0f, 0f);
        }

        static PathOp cubic(float x1, float y1, float x2, float y2, float x3, float y3) {
            return new PathOp(CUBIC, x1, y1, x2, y2, x3, y3);
        }

        static PathOp close() {
            return new PathOp(CLOSE, 0f, 0f, 0f, 0f, 0f, 0f);
        }
    }

    private static final Map<String, IconSpec> REGISTRY = buildRegistry();

    private LocketIcons() {
    }

    private static Map<String, IconSpec> buildRegistry() {
        Map<String, IconSpec> map = new LinkedHashMap<>();

        // ── Brand & Logo ───────────────────────────────────────────────
        IconSpec locketLogo = IconSpec.filled(
                "M 6.5 2.5 H 17.5 C 19.71 2.5 21.5 4.29 21.5 6.5 V 17.5 "
                        + "C 21.5 19.71 19.71 21.5 17.5 21.5 H 6.5 C 4.29 21.5 2.5 19.71 2.5 17.5 "
                        + "V 6.5 C 2.5 4.29 4.29 2.5 6.5 2.5 Z "
                        + "M 12 17.2 C 12 17.2 6.8 13.7 6.8 10.2 C 6.8 8.4 8.2 7.1 9.9 7.1 "
                        + "C 10.9 7.1 11.6 7.6 12 8.4 C 12.4 7.6 13.1 7.1 14.1 7.1 "
                        + "C 15.8 7.1 17.2 8.4 17.2 10.2 C 17.2 13.7 12 17.2 12 17.2 Z"
        );
        register(map, locketLogo, "ic_locket_logomark", "ic_stat_locket");

        IconSpec github = IconSpec.filled(GITHUB_PATH_DATA);
        register(map, github, "ic_github", "github");

        IconSpec discord = IconSpec.filled(DISCORD_PATH_DATA);
        register(map, discord, "ic_discord", "discord");

        IconSpec kofi = IconSpec.filled(KOFI_PATH_DATA);
        register(map, kofi, "ic_kofi", "kofi", "ic_coffee");

        // ── Core Chrome & Navigation ───────────────────────────────────
        IconSpec close = IconSpec.stroked(
                "M 6 6 L 18 18 M 18 6 L 6 18", 2.2f
        );
        register(map, close, "ic_close_v2", "ic_close");

        IconSpec check = IconSpec.stroked(
                "M 4.5 12.5 L 9.5 17.5 L 19.5 6.5", 2.3f
        );
        register(map, check, "ic_checkmark", "ic_dialog_check");

        IconSpec chevronRight = IconSpec.stroked(
                "M 9 5.5 L 15.5 12 L 9 18.5", 2.2f
        );
        register(map, chevronRight, "ic_chevron_right");

        IconSpec chevronDown = IconSpec.stroked(
                "M 5.5 9 L 12 15.5 L 18.5 9", 2.2f
        );
        register(map, chevronDown, "ic_chevron_down", "ic_expand_more_22px");

        IconSpec search = IconSpec.stroked(
                "M 10.5 4 A 6.5 6.5 0 1 0 10.5 17 A 6.5 6.5 0 1 0 10.5 4 Z "
                        + "M 15.3 15.3 L 20.5 20.5", 2.1f
        );
        register(map, search, "ic_search");

        IconSpec settings = IconSpec.filled(
                "M 19.43 12.98 C 19.47 12.66 19.5 12.34 19.5 12 C 19.5 11.66 19.47 11.34 19.43 11.02 "
                        + "L 21.54 9.37 C 21.73 9.22 21.78 8.95 21.66 8.73 L 19.66 5.27 "
                        + "C 19.54 5.05 19.27 4.97 19.05 5.05 L 16.56 6.05 "
                        + "C 16.04 5.65 15.48 5.32 14.87 5.07 L 14.49 2.42 "
                        + "C 14.46 2.18 14.25 2 14 2 H 10 C 9.75 2 9.54 2.18 9.51 2.42 "
                        + "L 9.13 5.07 C 8.52 5.32 7.96 5.66 7.44 6.05 L 4.95 5.05 "
                        + "C 4.72 4.96 4.46 5.05 4.34 5.27 L 2.34 8.73 "
                        + "C 2.21 8.95 2.27 9.22 2.46 9.37 L 4.57 11.02 "
                        + "C 4.53 11.34 4.5 11.67 4.5 12 C 4.5 12.33 4.53 12.66 4.57 12.98 "
                        + "L 2.46 14.63 C 2.27 14.78 2.22 15.05 2.34 15.27 L 4.34 18.73 "
                        + "C 4.46 18.95 4.73 19.03 4.95 18.95 L 7.44 17.95 "
                        + "C 7.96 18.35 8.52 18.68 9.13 18.93 L 9.51 21.58 "
                        + "C 9.54 21.82 9.75 22 10 22 H 14 C 14.25 22 14.46 21.82 14.49 21.58 "
                        + "L 14.87 18.93 C 15.48 18.68 16.04 18.34 16.56 17.95 L 19.05 18.95 "
                        + "C 19.28 19.04 19.54 18.95 19.66 18.73 L 21.66 15.27 "
                        + "C 21.78 15.05 21.73 14.78 21.54 14.63 L 19.43 12.98 Z "
                        + "M 12 15.5 C 10.07 15.5 8.5 13.93 8.5 12 C 8.5 10.07 10.07 8.5 12 8.5 "
                        + "C 13.93 8.5 15.5 10.07 15.5 12 C 15.5 13.93 13.93 15.5 12 15.5 Z"
        );
        register(map, settings, "ic_settings", "ic_admin_panel_settings");

        IconSpec refresh = IconSpec.stroked(
                "M 20 12 A 8 8 0 1 1 17.66 6.34 L 20 8.5 M 20 4 V 8.5 H 15.5", 2.0f
        );
        register(map, refresh, "ic_refresh", "ic_retry");

        IconSpec reset = IconSpec.stroked(
                "M 4 12 A 8 8 0 1 0 6.34 6.34 L 4 8.5 M 4 4 V 8.5 H 8.5", 2.0f
        );
        register(map, reset, "ic_reset");

        IconSpec info = IconSpec.mixed(
                "M 12 7.2 A 1.15 1.15 0 1 0 12 9.5 A 1.15 1.15 0 1 0 12 7.2 Z",
                "M 12 3 A 9 9 0 1 0 12 21 A 9 9 0 1 0 12 3 Z M 12 11.5 V 16.5",
                2.0f
        );
        register(map, info, "ic_info");

        IconSpec bug = IconSpec.stroked(
                "M 9 8.5 C 9 6.8 10.3 5.5 12 5.5 C 13.7 5.5 15 6.8 15 8.5 "
                        + "M 8 9 H 16 V 14.5 C 16 17.2 14.2 19 12 19 C 9.8 19 8 17.2 8 14.5 Z "
                        + "M 4.5 10 L 8 11 M 19.5 10 L 16 11 "
                        + "M 4 14 H 8 M 20 14 H 16 "
                        + "M 5 18 L 8.3 16.5 M 19 18 L 15.7 16.5 "
                        + "M 9.5 4 L 10.6 5.8 M 14.5 4 L 13.4 5.8",
                1.85f
        );
        register(map, bug, "ic_bug");

        IconSpec copy = IconSpec.stroked(
                "M 9 9 H 19 V 19 H 9 Z M 5 15 H 4.5 C 3.7 15 3 14.3 3 13.5 V 5.5 "
                        + "C 3 4.7 3.7 4 4.5 4 H 13.5 C 14.3 4 15 4.7 15 5.5 V 6",
                1.9f
        );
        register(map, copy, "ic_copy", "ic_copy_link");

        // ── Privacy, Ghost, Shield, Pause, Mute ────────────────────────
        IconSpec eye = IconSpec.stroked(
                "M 2.5 12 Q 12 4.2 21.5 12 Q 12 19.8 2.5 12 Z "
                        + "M 12 9.1 A 2.9 2.9 0 1 0 12 14.9 A 2.9 2.9 0 1 0 12 9.1 Z",
                1.95f
        );
        register(map, eye, "ic_eye");

        IconSpec eyeSlash = IconSpec.stroked(
                "M 2.5 12 Q 12 4.2 21.5 12 Q 12 19.8 2.5 12 Z "
                        + "M 12 9.2 A 2.8 2.8 0 1 0 12 14.8 A 2.8 2.8 0 1 0 12 9.2 Z "
                        + "M 4 4 L 20 20",
                1.95f
        );
        register(map, eyeSlash, "ic_eye_slash");

        IconSpec shieldLocked = IconSpec.filled(
                "M 12 2 L 4 5.5 V 11.2 C 4 16.3 7.4 20.9 12 22 C 16.6 20.9 20 16.3 20 11.2 V 5.5 L 12 2 Z "
                        + "M 12 8.2 C 13.1 8.2 14 9.1 14 10.2 V 11.2 H 14.8 C 15.2 11.2 15.5 11.5 15.5 11.9 "
                        + "V 15.4 C 15.5 15.8 15.2 16.1 14.8 16.1 H 9.2 C 8.8 16.1 8.5 15.8 8.5 15.4 "
                        + "V 11.9 C 8.5 11.5 8.8 11.2 9.2 11.2 H 10 V 10.2 C 10 9.1 10.9 8.2 12 8.2 Z "
                        + "M 11.1 11.2 H 12.9 V 10.2 C 12.9 9.7 12.5 9.3 12 9.3 C 11.5 9.3 11.1 9.7 11.1 10.2 Z"
        );
        register(map, shieldLocked, "ic_shield_locked");

        IconSpec shieldVerified = IconSpec.filled(
                "M 12 2 L 4 5.5 V 11.2 C 4 16.3 7.4 20.9 12 22 C 16.6 20.9 20 16.3 20 11.2 V 5.5 L 12 2 Z "
                        + "M 10.6 15.6 L 7.4 12.4 L 8.6 11.2 L 10.6 13.2 L 15.4 8.4 L 16.6 9.6 L 10.6 15.6 Z"
        );
        register(map, shieldVerified, "ic_shield_verified");

        IconSpec block = IconSpec.stroked(
                "M 12 3.2 A 8.8 8.8 0 1 0 12 20.8 A 8.8 8.8 0 1 0 12 3.2 Z M 6 6 L 18 18",
                2.0f
        );
        register(map, block, "ic_block");

        IconSpec pause = IconSpec.filled(
                "M 6.5 4.5 H 10 C 10.55 4.5 11 4.95 11 5.5 V 18.5 C 11 19.05 10.55 19.5 10 19.5 "
                        + "H 6.5 C 5.95 19.5 5.5 19.05 5.5 18.5 V 5.5 C 5.5 4.95 5.95 4.5 6.5 4.5 Z "
                        + "M 14 4.5 H 17.5 C 18.05 4.5 18.5 4.95 18.5 5.5 V 18.5 C 18.5 19.05 18.05 19.5 17.5 19.5 "
                        + "H 14 C 13.45 19.5 13 19.05 13 18.5 V 5.5 C 13 4.95 13.45 4.5 14 4.5 Z"
        );
        register(map, pause, "ic_pause");

        IconSpec mute = IconSpec.stroked(
                "M 6.5 16.5 H 17.5 L 16 14.2 V 10.2 C 16 7.9 14.3 6 12 6 C 9.7 6 8 7.9 8 10.2 V 14.2 Z "
                        + "M 10 19.2 C 10.5 20.1 11.2 20.5 12 20.5 C 12.8 20.5 13.5 20.1 14 19.2 "
                        + "M 12 3.5 V 5.5 M 4 4 L 20 20",
                1.9f
        );
        register(map, mute, "ic_mute", "ic_notifications");

        // ── Bookmarks, VIP, Favorites, Crown, Sparkles ─────────────────
        IconSpec bookmarkOutline = IconSpec.stroked(
                "M 6.5 4.5 C 6.5 3.7 7.2 3 8 3 H 16 C 16.8 3 17.5 3.7 17.5 4.5 "
                        + "V 20.5 L 12 16.6 L 6.5 20.5 Z",
                2.0f
        );
        register(map, bookmarkOutline, "ic_bookmark", "media3_icon_bookmark_unfilled", "bookmark-outline");

        IconSpec bookmarkFilled = IconSpec.filled(
                "M 6.5 4.5 C 6.5 3.67 7.17 3 8 3 H 16 C 16.83 3 17.5 3.67 17.5 4.5 "
                        + "V 21 L 12 17 L 6.5 21 Z"
        );
        register(map, bookmarkFilled, "ic_bookmark_filled", "media3_icon_bookmark_filled", "bookmark-filled");

        IconSpec star = IconSpec.filled(
                "M 12 2.6 L 14.85 8.38 L 21.22 9.31 L 16.61 13.8 L 17.7 20.15 "
                        + "L 12 17.15 L 6.3 20.15 L 7.39 13.8 L 2.78 9.31 L 9.15 8.38 Z"
        );
        register(map, star, "ic_star");

        IconSpec heart = IconSpec.filled(
                "M 12 20.5 C 12 20.5 3.5 14.9 3.5 9.2 C 3.5 6.3 5.8 4 8.6 4 "
                        + "C 10.3 4 11.4 4.9 12 6.1 C 12.6 4.9 13.7 4 15.4 4 "
                        + "C 18.2 4 20.5 6.3 20.5 9.2 C 20.5 14.9 12 20.5 12 20.5 Z"
        );
        register(map, heart, "ic_heart", "ic_gold_heart");

        IconSpec crown = IconSpec.filled(
                "M 3 18.5 V 7.5 L 7.8 11.5 L 12 5 L 16.2 11.5 L 21 7.5 V 18.5 "
                        + "C 21 19.33 20.33 20 19.5 20 H 4.5 C 3.67 20 3 19.33 3 18.5 Z"
        );
        register(map, crown, "ic_crown");

        IconSpec sparkle = IconSpec.filled(
                "M 10.5 2.5 L 12.4 8.1 L 18 10 L 12.4 11.9 L 10.5 17.5 "
                        + "L 8.6 11.9 L 3 10 L 8.6 8.1 Z "
                        + "M 18 14 L 18.9 16.6 L 21.5 17.5 L 18.9 18.4 L 18 21 "
                        + "L 17.1 18.4 L 14.5 17.5 L 17.1 16.6 Z"
        );
        register(map, sparkle, "ic_sparkle", "ic_activity_sparkles", "ic_viewed_sparkles");

        // ── Camera, Viewfinder, Media ──────────────────────────────────
        IconSpec camera = IconSpec.stroked(
                "M 4 7.5 H 7.2 L 8.8 5 H 15.2 L 16.8 7.5 H 20 C 20.8 7.5 21.5 8.2 21.5 9 "
                        + "V 18.5 C 21.5 19.3 20.8 20 20 20 H 4 C 3.2 20 2.5 19.3 2.5 18.5 V 9 "
                        + "C 2.5 8.2 3.2 7.5 4 7.5 Z "
                        + "M 12 10.2 A 3.4 3.4 0 1 0 12 17 A 3.4 3.4 0 1 0 12 10.2 Z",
                1.9f
        );
        register(map, camera, "ic_photo_camera");

        IconSpec photoLibrary = IconSpec.stroked(
                "M 4 5.5 H 18.5 C 19.3 5.5 20 6.2 20 7 V 18.5 C 20 19.3 19.3 20 18.5 20 "
                        + "H 4 C 3.2 20 2.5 19.3 2.5 18.5 V 7 C 2.5 6.2 3.2 5.5 4 5.5 Z "
                        + "M 3 17 L 8.2 12 L 12.2 15.8 L 15.2 12.8 L 19.5 17.2 "
                        + "M 8.5 9.2 A 1.2 1.2 0 1 0 8.5 11.6 A 1.2 1.2 0 1 0 8.5 9.2 Z",
                1.9f
        );
        register(map, photoLibrary, "ic_photo_library");

        IconSpec videocam = IconSpec.stroked(
                "M 3.5 7 H 14.5 C 15.3 7 16 7.7 16 8.5 V 15.5 C 16 16.3 15.3 17 14.5 17 "
                        + "H 3.5 C 2.7 17 2 16.3 2 15.5 V 8.5 C 2 7.7 2.7 7 3.5 7 Z "
                        + "M 16 10.5 L 21.5 7.5 V 16.5 L 16 13.5",
                1.95f
        );
        register(map, videocam, "ic_videocam");

        IconSpec flash = IconSpec.filled(
                "M 13.5 2 L 4.5 13.5 H 11.2 L 10.2 22 L 19.5 10.5 H 12.8 Z"
        );
        register(map, flash, "ic_flash_small");

        IconSpec expandContent = IconSpec.stroked(
                "M 14.5 4.5 H 19.5 V 9.5 M 19.5 4.5 L 13.5 10.5 "
                        + "M 9.5 19.5 H 4.5 V 14.5 M 4.5 19.5 L 10.5 13.5",
                2.0f
        );
        register(map, expandContent, "ic_expand_content");

        IconSpec grid = IconSpec.stroked(
                "M 4 4 H 20 V 20 H 4 Z M 9.33 4 V 20 M 14.67 4 V 20 M 4 9.33 H 20 M 4 14.67 H 20",
                1.85f
        );
        register(map, grid, "ic_grid", "ic_add_box");

        IconSpec timer = IconSpec.stroked(
                "M 9.5 3 H 14.5 M 12 3 V 5.5 "
                        + "M 12 6 A 7.5 7.5 0 1 0 12 21 A 7.5 7.5 0 1 0 12 6 Z "
                        + "M 12 13.5 L 15.8 9.8",
                1.95f
        );
        register(map, timer, "ic_timer");

        IconSpec mic = IconSpec.stroked(
                "M 9 6 C 9 4.3 10.3 3 12 3 C 13.7 3 15 4.3 15 6 V 11.5 "
                        + "C 15 13.2 13.7 14.5 12 14.5 C 10.3 14.5 9 13.2 9 11.5 Z "
                        + "M 6 11.2 C 6 14.6 8.7 17.4 12 17.4 C 15.3 17.4 18 14.6 18 11.2 "
                        + "M 12 17.4 V 21 M 8.8 21 H 15.2",
                1.95f
        );
        register(map, mic, "ic_mic", "abc_ic_voice_search_api_material");

        IconSpec draft = IconSpec.stroked(
                "M 6 3.5 H 14 L 18.5 8 V 19.5 C 18.5 20.1 18 20.5 17.4 20.5 H 6.6 "
                        + "C 6 20.5 5.5 20.1 5.5 19.5 V 4.5 C 5.5 3.9 6 3.5 6 3.5 Z "
                        + "M 13.5 3.5 V 8.5 H 18.5 M 8.5 12.5 H 15.5 M 8.5 16 H 13.5",
                1.9f
        );
        register(map, draft, "ic_draft", "ic_logs");

        IconSpec cameraFlip = IconSpec.stroked(
                "M 4.5 11 A 7.5 7.5 0 0 1 17.2 6.5 L 19.5 8.5 M 19.5 4.5 V 8.5 H 15.5 "
                        + "M 19.5 13 A 7.5 7.5 0 0 1 6.8 17.5 L 4.5 15.5 M 4.5 19.5 V 15.5 H 8.5",
                1.9f
        );
        register(map, cameraFlip, "ic_camera_flip");

        IconSpec flipHorizontal = IconSpec.stroked(
                "M 12 3.5 V 20.5 M 8.5 7 L 3.5 17.5 H 8.5 Z M 15.5 7 L 20.5 17.5 H 15.5 Z",
                1.9f
        );
        register(map, flipHorizontal, "ic_flip_24");

        IconSpec noPhoto = IconSpec.stroked(
                "M 4 7.5 H 7.2 L 8.8 5 H 15.2 L 16.8 7.5 H 20 C 20.8 7.5 21.5 8.2 21.5 9 "
                        + "V 18.5 C 21.5 19.3 20.8 20 20 20 H 4 C 3.2 20 2.5 19.3 2.5 18.5 V 9 "
                        + "C 2.5 8.2 3.2 7.5 4 7.5 Z M 3.5 3.5 L 20.5 20.5",
                1.9f
        );
        register(map, noPhoto, "ic_no_photography");

        IconSpec watermark = IconSpec.stroked(
                "M 4 5.5 H 20 V 18.5 H 4 Z M 7.5 14.5 H 13.5 M 3.5 3.5 L 20.5 20.5",
                1.9f
        );
        register(map, watermark, "ic_locket_watermark");

        IconSpec qrCode = IconSpec.stroked(
                "M 4 4 H 9.5 V 9.5 H 4 Z M 14.5 4 H 20 V 9.5 H 14.5 Z "
                        + "M 4 14.5 H 9.5 V 20 H 4 Z "
                        + "M 14.5 14.5 H 16.5 V 16.5 M 19.5 14.5 V 19.5 H 14.5",
                1.9f
        );
        register(map, qrCode, "ic_qr_code");

        IconSpec brightness = IconSpec.stroked(
                "M 12 8 A 4 4 0 1 0 12 16 A 4 4 0 1 0 12 8 Z "
                        + "M 12 2.5 V 4.8 M 12 19.2 V 21.5 M 2.5 12 H 4.8 M 19.2 12 H 21.5 "
                        + "M 5.3 5.3 L 6.9 6.9 M 17.1 17.1 L 18.7 18.7 "
                        + "M 18.7 5.3 L 17.1 6.9 M 6.9 17.1 L 5.3 18.7",
                1.95f
        );
        register(map, brightness, "ic_brightness");

        IconSpec palette = IconSpec.filled(
                "M 12 3 C 7.03 3 3 6.8 3 11.5 C 3 16.2 7.03 20 12 20 C 12.95 20 13.7 19.25 13.7 18.3 "
                        + "C 13.7 17.85 13.52 17.45 13.24 17.15 C 12.98 16.88 12.82 16.52 12.82 16.1 "
                        + "C 12.82 15.2 13.55 14.5 14.45 14.5 H 16.5 C 19.0 14.5 21 12.5 21 10 "
                        + "C 21 6.13 16.97 3 12 3 Z "
                        + "M 7 11.2 A 1.35 1.35 0 1 1 7 8.5 A 1.35 1.35 0 1 1 7 11.2 Z "
                        + "M 10.5 7.7 A 1.35 1.35 0 1 1 10.5 5 A 1.35 1.35 0 1 1 10.5 7.7 Z "
                        + "M 15 7.7 A 1.35 1.35 0 1 1 15 5 A 1.35 1.35 0 1 1 15 7.7 Z "
                        + "M 17.5 11.2 A 1.35 1.35 0 1 1 17.5 8.5 A 1.35 1.35 0 1 1 17.5 11.2 Z"
        );
        register(map, palette, "ic_palette");

        IconSpec battery = IconSpec.stroked(
                "M 3 7.5 H 18.5 C 19.1 7.5 19.5 7.9 19.5 8.5 V 15.5 C 19.5 16.1 19.1 16.5 18.5 16.5 "
                        + "H 3 C 2.4 16.5 2 16.1 2 15.5 V 8.5 C 2 7.9 2.4 7.5 3 7.5 Z "
                        + "M 22 10.2 V 13.8 M 5.8 10.2 V 13.8",
                1.95f
        );
        register(map, battery, "ic_battery");

        IconSpec widget = IconSpec.stroked(
                "M 4 4 H 10.5 V 10.5 H 4 Z M 13.5 4 H 20 V 10.5 H 13.5 Z "
                        + "M 4 13.5 H 10.5 V 20 H 4 Z M 13.5 13.5 H 20 V 20 H 13.5 Z",
                1.9f
        );
        register(map, widget, "ic_widget", "ic_widget_preview_static");

        // ── Captions, Font, Spoofers, Actions, People ──────────────────
        IconSpec text = IconSpec.stroked(
                "M 4.5 6.5 H 19.5 M 12 6.5 V 19 M 8.5 19 H 15.5",
                2.2f
        );
        register(map, text, "ic_text", "ic_captions");

        IconSpec font = IconSpec.stroked(
                "M 3.5 18.5 L 8.2 5.5 L 12.9 18.5 M 5.1 14.3 H 11.3 "
                        + "M 15.2 12.2 C 15.8 11.3 16.8 10.8 18 10.8 C 19.6 10.8 20.6 11.8 20.6 13.4 V 18.5 "
                        + "M 20.6 14.8 H 17.5 C 16 14.8 15 15.6 15 16.8 C 15 17.9 16 18.6 17.4 18.6 "
                        + "C 19 18.6 20 17.8 20.6 16.9",
                1.9f
        );
        register(map, font, "ic_font");

        IconSpec musicNote = IconSpec.stroked(
                "M 9.5 17.5 V 6 L 19.5 4 V 15.5 "
                        + "M 7 15.2 A 2.5 2.5 0 1 0 7 20.2 A 2.5 2.5 0 1 0 7 15.2 Z "
                        + "M 17 13.2 A 2.5 2.5 0 1 0 17 18.2 A 2.5 2.5 0 1 0 17 13.2 Z",
                1.95f
        );
        register(map, musicNote, "ic_music_note");

        IconSpec moonStars = IconSpec.filled(
                "M 19.8 14.6 C 18.4 15.2 16.8 15.3 15.1 14.9 C 11.5 14 9.2 10.4 10.1 6.8 "
                        + "C 10.4 5.5 11.1 4.4 12.0 3.5 C 7.7 3.6 4.1 7.1 4 11.5 "
                        + "C 3.9 16.1 7.6 20 12.2 20 C 15.6 20 18.5 17.8 19.8 14.6 Z "
                        + "M 17.5 4 L 18.1 5.9 L 20 6.5 L 18.1 7.1 L 17.5 9 "
                        + "L 16.9 7.1 L 15 6.5 L 16.9 5.9 Z"
        );
        register(map, moonStars, "ic_moon_stars");

        IconSpec clock = IconSpec.stroked(
                "M 12 3.2 A 8.8 8.8 0 1 0 12 20.8 A 8.8 8.8 0 1 0 12 3.2 Z "
                        + "M 12 7.2 V 12.2 L 15.8 14.4",
                2.0f
        );
        register(map, clock, "ic_clock", "ic_clock_black_24dp");

        IconSpec location = IconSpec.filled(
                "M 12 2.5 C 8.13 2.5 5 5.63 5 9.5 C 5 14.75 12 21.5 12 21.5 "
                        + "C 12 21.5 19 14.75 19 9.5 C 19 5.63 15.87 2.5 12 2.5 Z "
                        + "M 12 12.2 C 10.51 12.2 9.3 10.99 9.3 9.5 C 9.3 8.01 10.51 6.8 12 6.8 "
                        + "C 13.49 6.8 14.7 8.01 14.7 9.5 C 14.7 10.99 13.49 12.2 12 12.2 Z"
        );
        register(map, location, "ic_location");

        IconSpec flame = IconSpec.filled(
                "M 12.4 2.2 C 12.4 2.2 18.5 6.5 18.5 12.7 C 18.5 16.9 15.6 20.5 12 20.5 "
                        + "C 8.4 20.5 5.5 17.1 5.5 13 C 5.5 10.4 6.8 8.2 8.2 6.9 "
                        + "C 8.2 8.5 9.0 9.6 10.0 10.1 C 9.6 7.5 10.7 4.4 12.4 2.2 Z "
                        + "M 12.1 18.2 C 13.8 18.2 15 16.9 15 15.2 C 15 13.6 13.6 12.4 12.3 11.4 "
                        + "C 11.3 12.8 9.7 13.8 9.7 15.5 C 9.7 17 10.7 18.2 12.1 18.2 Z"
        );
        register(map, flame, "ic_flame");

        IconSpec save = IconSpec.stroked(
                "M 12 3.5 V 15.2 M 7.5 11 L 12 15.5 L 16.5 11 "
                        + "M 4.5 16.5 V 18.8 C 4.5 19.6 5.2 20.2 6 20.2 H 18 "
                        + "C 18.8 20.2 19.5 19.6 19.5 18.8 V 16.5",
                2.0f
        );
        register(map, save, "ic_save", "ic_download");

        IconSpec delete = IconSpec.stroked(
                "M 4.5 6.5 H 19.5 M 9.5 6.5 V 4.5 C 9.5 3.9 10 3.5 10.5 3.5 H 13.5 "
                        + "C 14 3.5 14.5 3.9 14.5 4.5 V 6.5 "
                        + "M 6.5 6.5 L 7.4 19.2 C 7.5 20 8.1 20.5 8.9 20.5 H 15.1 "
                        + "C 15.9 20.5 16.5 20 16.6 19.2 L 17.5 6.5 "
                        + "M 10 10.5 V 16.5 M 14 10.5 V 16.5",
                1.9f
        );
        register(map, delete, "ic_delete");

        IconSpec share = IconSpec.stroked(
                "M 12 15.5 V 4 M 7.8 8.2 L 12 4 L 16.2 8.2 "
                        + "M 5 13.5 V 18.5 C 5 19.3 5.7 20 6.5 20 H 17.5 C 18.3 20 19 19.3 19 18.5 V 13.5",
                2.0f
        );
        register(map, share, "ic_nav_share");

        IconSpec people = IconSpec.stroked(
                "M 9 6 A 3 3 0 1 0 9 12 A 3 3 0 1 0 9 6 Z "
                        + "M 3.5 19.5 C 3.5 16.2 6 14.5 9 14.5 C 12 14.5 14.5 16.2 14.5 19.5 "
                        + "M 16 7.5 A 2.5 2.5 0 1 1 16 12.5 "
                        + "M 16.8 14.8 C 19 15.2 20.5 16.7 20.5 19.5",
                1.9f
        );
        register(map, people, "ic_people");

        IconSpec person = IconSpec.stroked(
                "M 12 5 A 3.6 3.6 0 1 0 12 12.2 A 3.6 3.6 0 1 0 12 5 Z "
                        + "M 4.5 20 C 4.5 16.2 7.8 14.5 12 14.5 C 16.2 14.5 19.5 16.2 19.5 20",
                2.0f
        );
        register(map, person, "ic_person");

        return Collections.unmodifiableMap(map);
    }

    private static void register(Map<String, IconSpec> map, IconSpec spec, String... names) {
        for (String name : names) {
            map.put(name, spec);
        }
    }

    /** Returns {@code true} if {@code name} is registered in the vector fallback registry. */
    public static boolean hasIcon(String name) {
        return name != null && REGISTRY.containsKey(name);
    }

    /** Returns {@code true} if {@code name} is one of the verified native Locket 2.5.2 drawables. */
    public static boolean isVerifiedNative252Drawable(String name) {
        return name != null && VERIFIED_NATIVE_252_DRAWABLES.contains(name);
    }

    /**
     * Returns {@code true} if {@code name} is guaranteed to resolve without falling back to a dot
     * (either present in Locket 2.5.2's {@code res/drawable/} or registered in {@link LocketIcons}).
     */
    public static boolean isCovered(String name) {
        return isVerifiedNative252Drawable(name) || hasIcon(name);
    }

    /** Returns an unmodifiable view of every registered icon name in {@link LocketIcons}. */
    public static Set<String> registeredNames() {
        return Collections.unmodifiableSet(REGISTRY.keySet());
    }

    /** Returns an unmodifiable view of the verified native Locket 2.5.2 {@code ic_*} drawable names. */
    public static Set<String> verifiedNative252Names() {
        return VERIFIED_NATIVE_252_DRAWABLES;
    }

    /**
     * Creates a crisp density-scaled vector {@link Drawable} for {@code name}, or {@code null}
     * if {@code name} is not registered.
     */
    public static Drawable create(String name, float density) {
        if (name == null || name.isEmpty()) {
            return null;
        }
        IconSpec spec = REGISTRY.get(name);
        if (spec == null) {
            return null;
        }
        float safeDensity = (Float.isNaN(density) || Float.isInfinite(density) || density <= 0f)
                ? 1f
                : density;
        return new VectorPathDrawable(spec, safeDensity, 0xFFFFFFFF, false);
    }

    /**
     * Creates a crisp density-scaled vector {@link Drawable} pre-tinted with {@code tintColor},
     * or {@code null} if {@code name} is not registered.
     */
    public static Drawable create(String name, float density, int tintColor) {
        if (name == null || name.isEmpty()) {
            return null;
        }
        IconSpec spec = REGISTRY.get(name);
        if (spec == null) {
            return null;
        }
        float safeDensity = (Float.isNaN(density) || Float.isInfinite(density) || density <= 0f)
                ? 1f
                : density;
        return new VectorPathDrawable(spec, safeDensity, tintColor, true);
    }

    public static Drawable buildGitHubDrawable(float density, int tintColor) {
        return create("ic_github", density, tintColor);
    }

    public static Drawable buildDiscordDrawable(float density, int tintColor) {
        return create("ic_discord", density, tintColor);
    }

    public static Drawable buildKofiDrawable(float density, int tintColor) {
        return create("ic_kofi", density, tintColor);
    }

    static IconSpec specFor(String name) {
        return name == null ? null : REGISTRY.get(name);
    }

    /**
     * Parses a space-delimited 24x24 SVG path string ({@code M/m, L/l, H/h, V/v, C/c, Q/q, A/a, Z/z})
     * into pure-Java {@link PathOp} records. Works identically on Android and pure JVM unit tests.
     */
    static List<PathOp> parseCommands(String spec) {
        List<PathOp> ops = new ArrayList<>();
        if (spec == null || spec.trim().isEmpty()) {
            return ops;
        }
        String[] tokens = spec.trim().split("\\s+");
        int idx = 0;
        char cmd = 0;
        float curX = 0f;
        float curY = 0f;
        float startX = 0f;
        float startY = 0f;

        while (idx < tokens.length) {
            String tok = tokens[idx];
            if (tok.length() == 1 && Character.isLetter(tok.charAt(0))) {
                cmd = tok.charAt(0);
                idx++;
                if (cmd == 'Z' || cmd == 'z') {
                    ops.add(PathOp.close());
                    curX = startX;
                    curY = startY;
                    continue;
                }
            }
            switch (cmd) {
                case 'M': {
                    float x = Float.parseFloat(tokens[idx++]);
                    float y = Float.parseFloat(tokens[idx++]);
                    ops.add(PathOp.move(x, y));
                    curX = x;
                    curY = y;
                    startX = x;
                    startY = y;
                    cmd = 'L';
                    break;
                }
                case 'm': {
                    float x = curX + Float.parseFloat(tokens[idx++]);
                    float y = curY + Float.parseFloat(tokens[idx++]);
                    ops.add(PathOp.move(x, y));
                    curX = x;
                    curY = y;
                    startX = x;
                    startY = y;
                    cmd = 'l';
                    break;
                }
                case 'L': {
                    float x = Float.parseFloat(tokens[idx++]);
                    float y = Float.parseFloat(tokens[idx++]);
                    ops.add(PathOp.line(x, y));
                    curX = x;
                    curY = y;
                    break;
                }
                case 'l': {
                    float x = curX + Float.parseFloat(tokens[idx++]);
                    float y = curY + Float.parseFloat(tokens[idx++]);
                    ops.add(PathOp.line(x, y));
                    curX = x;
                    curY = y;
                    break;
                }
                case 'H': {
                    float x = Float.parseFloat(tokens[idx++]);
                    ops.add(PathOp.line(x, curY));
                    curX = x;
                    break;
                }
                case 'h': {
                    float x = curX + Float.parseFloat(tokens[idx++]);
                    ops.add(PathOp.line(x, curY));
                    curX = x;
                    break;
                }
                case 'V': {
                    float y = Float.parseFloat(tokens[idx++]);
                    ops.add(PathOp.line(curX, y));
                    curY = y;
                    break;
                }
                case 'v': {
                    float y = curY + Float.parseFloat(tokens[idx++]);
                    ops.add(PathOp.line(curX, y));
                    curY = y;
                    break;
                }
                case 'Q': {
                    float cx = Float.parseFloat(tokens[idx++]);
                    float cy = Float.parseFloat(tokens[idx++]);
                    float x = Float.parseFloat(tokens[idx++]);
                    float y = Float.parseFloat(tokens[idx++]);
                    ops.add(PathOp.quad(cx, cy, x, y));
                    curX = x;
                    curY = y;
                    break;
                }
                case 'q': {
                    float cx = curX + Float.parseFloat(tokens[idx++]);
                    float cy = curY + Float.parseFloat(tokens[idx++]);
                    float x = curX + Float.parseFloat(tokens[idx++]);
                    float y = curY + Float.parseFloat(tokens[idx++]);
                    ops.add(PathOp.quad(cx, cy, x, y));
                    curX = x;
                    curY = y;
                    break;
                }
                case 'C': {
                    float x1 = Float.parseFloat(tokens[idx++]);
                    float y1 = Float.parseFloat(tokens[idx++]);
                    float x2 = Float.parseFloat(tokens[idx++]);
                    float y2 = Float.parseFloat(tokens[idx++]);
                    float x = Float.parseFloat(tokens[idx++]);
                    float y = Float.parseFloat(tokens[idx++]);
                    ops.add(PathOp.cubic(x1, y1, x2, y2, x, y));
                    curX = x;
                    curY = y;
                    break;
                }
                case 'c': {
                    float x1 = curX + Float.parseFloat(tokens[idx++]);
                    float y1 = curY + Float.parseFloat(tokens[idx++]);
                    float x2 = curX + Float.parseFloat(tokens[idx++]);
                    float y2 = curY + Float.parseFloat(tokens[idx++]);
                    float x = curX + Float.parseFloat(tokens[idx++]);
                    float y = curY + Float.parseFloat(tokens[idx++]);
                    ops.add(PathOp.cubic(x1, y1, x2, y2, x, y));
                    curX = x;
                    curY = y;
                    break;
                }
                case 'A':
                case 'a': {
                    float rx = Float.parseFloat(tokens[idx++]);
                    float ry = Float.parseFloat(tokens[idx++]);
                    float xAxisRot = Float.parseFloat(tokens[idx++]);
                    boolean largeArc = Float.parseFloat(tokens[idx++]) != 0f;
                    boolean sweep = Float.parseFloat(tokens[idx++]) != 0f;
                    float nx = Float.parseFloat(tokens[idx++]);
                    float ny = Float.parseFloat(tokens[idx++]);
                    if (cmd == 'a') {
                        nx += curX;
                        ny += curY;
                    }
                    appendSvgArc(ops, curX, curY, nx, ny, rx, ry, xAxisRot, largeArc, sweep);
                    curX = nx;
                    curY = ny;
                    break;
                }
                default:
                    throw new IllegalArgumentException("Unsupported SVG path command: " + cmd);
            }
        }
        return ops;
    }

    private static Path buildAndroidPath(String spec) {
        Path path = new Path();
        path.setFillType(Path.FillType.EVEN_ODD);
        List<PathOp> ops = parseCommands(spec);
        for (int i = 0; i < ops.size(); i++) {
            PathOp op = ops.get(i);
            switch (op.type) {
                case PathOp.MOVE:
                    path.moveTo(op.x1, op.y1);
                    break;
                case PathOp.LINE:
                    path.lineTo(op.x1, op.y1);
                    break;
                case PathOp.QUAD:
                    path.quadTo(op.x1, op.y1, op.x2, op.y2);
                    break;
                case PathOp.CUBIC:
                    path.cubicTo(op.x1, op.y1, op.x2, op.y2, op.x3, op.y3);
                    break;
                case PathOp.CLOSE:
                    path.close();
                    break;
                default:
                    break;
            }
        }
        return path;
    }

    /** Converts an SVG endpoint-parameterized arc into cubic Bezier segments per W3C SVG 1.1 F.6.5. */
    private static void appendSvgArc(
            List<PathOp> out,
            float x0,
            float y0,
            float x1,
            float y1,
            float rxIn,
            float ryIn,
            float angleDeg,
            boolean largeArcFlag,
            boolean sweepFlag
    ) {
        if (x0 == x1 && y0 == y1) {
            return;
        }
        double rx = Math.abs(rxIn);
        double ry = Math.abs(ryIn);
        if (rx == 0.0 || ry == 0.0) {
            out.add(PathOp.line(x1, y1));
            return;
        }

        double phi = Math.toRadians(angleDeg % 360.0);
        double cosPhi = Math.cos(phi);
        double sinPhi = Math.sin(phi);

        double dx2 = (x0 - x1) / 2.0;
        double dy2 = (y0 - y1) / 2.0;
        double x1p = cosPhi * dx2 + sinPhi * dy2;
        double y1p = -sinPhi * dx2 + cosPhi * dy2;

        double rxSq = rx * rx;
        double rySq = ry * ry;
        double x1pSq = x1p * x1p;
        double y1pSq = y1p * y1p;

        double radiiCheck = x1pSq / rxSq + y1pSq / rySq;
        if (radiiCheck > 1.0) {
            double scale = Math.sqrt(radiiCheck);
            rx *= scale;
            ry *= scale;
            rxSq = rx * rx;
            rySq = ry * ry;
        }

        double sign = (largeArcFlag == sweepFlag) ? -1.0 : 1.0;
        double sq = ((rxSq * rySq) - (rxSq * y1pSq) - (rySq * x1pSq))
                / ((rxSq * y1pSq) + (rySq * x1pSq));
        double coef = sign * Math.sqrt(Math.max(0.0, sq));
        double cxp = coef * ((rx * y1p) / ry);
        double cyp = coef * (-(ry * x1p) / rx);

        double cx = cosPhi * cxp - sinPhi * cyp + (x0 + x1) / 2.0;
        double cy = sinPhi * cxp + cosPhi * cyp + (y0 + y1) / 2.0;

        double ux = (x1p - cxp) / rx;
        double uy = (y1p - cyp) / ry;
        double vx = (-x1p - cxp) / rx;
        double vy = (-y1p - cyp) / ry;

        double theta1 = vectorAngle(1.0, 0.0, ux, uy);
        double dTheta = vectorAngle(ux, uy, vx, vy);
        if (!sweepFlag && dTheta > 0.0) {
            dTheta -= 2.0 * Math.PI;
        } else if (sweepFlag && dTheta < 0.0) {
            dTheta += 2.0 * Math.PI;
        }

        int segments = Math.max(1, (int) Math.ceil(Math.abs(dTheta) / (Math.PI / 2.0)));
        double delta = dTheta / segments;
        double alpha = (4.0 / 3.0) * Math.tan(delta / 4.0);

        double curTheta = theta1;
        for (int i = 0; i < segments; i++) {
            double nextTheta = curTheta + delta;
            double cosT1 = Math.cos(curTheta);
            double sinT1 = Math.sin(curTheta);
            double cosT2 = Math.cos(nextTheta);
            double sinT2 = Math.sin(nextTheta);

            double ep1x = rx * (cosT1 - alpha * sinT1);
            double ep1y = ry * (sinT1 + alpha * cosT1);
            double ep2x = rx * (cosT2 + alpha * sinT2);
            double ep2y = ry * (sinT2 - alpha * cosT2);
            double epx = rx * cosT2;
            double epy = ry * sinT2;

            float c1x = (float) (cx + cosPhi * ep1x - sinPhi * ep1y);
            float c1y = (float) (cy + sinPhi * ep1x + cosPhi * ep1y);
            float c2x = (float) (cx + cosPhi * ep2x - sinPhi * ep2y);
            float c2y = (float) (cy + sinPhi * ep2x + cosPhi * ep2y);
            float ex = (float) (cx + cosPhi * epx - sinPhi * epy);
            float ey = (float) (cy + sinPhi * epx + cosPhi * epy);

            out.add(PathOp.cubic(c1x, c1y, c2x, c2y, ex, ey));
            curTheta = nextTheta;
        }
    }

    private static double vectorAngle(double ux, double uy, double vx, double vy) {
        double dot = ux * vx + uy * vy;
        double len = Math.sqrt((ux * ux + uy * uy) * (vx * vx + vy * vy));
        if (len == 0.0) {
            return 0.0;
        }
        double cos = Math.max(-1.0, Math.min(1.0, dot / len));
        double angle = Math.acos(cos);
        return (ux * vy - uy * vx) < 0.0 ? -angle : angle;
    }

    /**
     * Crisp 24x24 vector {@link Drawable} with full {@code setTint}, {@code setTintList},
     * {@code setColorFilter}, {@code setAlpha}, {@code mutate}, and density-scaled intrinsic size.
     */
    private static final class VectorPathDrawable extends Drawable {
        private final IconSpec spec;
        private final int intrinsicSizePx;
        private int tintColor;
        private boolean hasExplicitTint;
        private int alpha = 255;
        private ColorFilter activeColorFilter;
        private boolean mutated;

        // Lazily initialized on Android UI thread during draw() so JVM tests never touch unmocked stubs.
        private boolean renderStateReady;
        private Path sourceFillPath;
        private Path sourceStrokePath;
        private Path scaledFillPath;
        private Path scaledStrokePath;
        private Matrix scaleMatrix;
        private Paint fillPaint;
        private Paint strokePaint;
        private int lastLeft = Integer.MIN_VALUE;
        private int lastTop = Integer.MIN_VALUE;
        private int lastRight = Integer.MIN_VALUE;
        private int lastBottom = Integer.MIN_VALUE;
        private float lastScale = 1f;

        VectorPathDrawable(IconSpec spec, float density, int tintColor, boolean hasExplicitTint) {
            this.spec = spec;
            this.intrinsicSizePx = Math.max(1, Math.round(VIEWPORT_SIZE * density));
            this.tintColor = tintColor;
            this.hasExplicitTint = hasExplicitTint;
        }

        private void ensureRenderState() {
            if (renderStateReady) {
                return;
            }
            renderStateReady = true;
            scaleMatrix = new Matrix();
            if (spec.fillData != null) {
                sourceFillPath = buildAndroidPath(spec.fillData);
                scaledFillPath = new Path();
                scaledFillPath.setFillType(Path.FillType.EVEN_ODD);
                fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                fillPaint.setStyle(Paint.Style.FILL);
            }
            if (spec.strokeData != null) {
                sourceStrokePath = buildAndroidPath(spec.strokeData);
                scaledStrokePath = new Path();
                strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                strokePaint.setStyle(Paint.Style.STROKE);
                strokePaint.setStrokeCap(Paint.Cap.ROUND);
                strokePaint.setStrokeJoin(Paint.Join.ROUND);
            }
            syncPaintStyling();
        }

        private void syncPaintStyling() {
            if (!renderStateReady) {
                return;
            }
            ColorFilter filter = activeColorFilter;
            int baseColor;
            int effectiveAlpha;
            if (filter != null) {
                baseColor = 0xFFFFFFFF;
                effectiveAlpha = alpha;
            } else if (hasExplicitTint) {
                baseColor = tintColor;
                effectiveAlpha = (Color.alpha(tintColor) * alpha) / 255;
            } else {
                baseColor = 0xFFFFFFFF;
                effectiveAlpha = alpha;
            }
            if (fillPaint != null) {
                fillPaint.setColor(baseColor);
                fillPaint.setAlpha(effectiveAlpha);
                fillPaint.setColorFilter(filter);
            }
            if (strokePaint != null) {
                strokePaint.setColor(baseColor);
                strokePaint.setAlpha(effectiveAlpha);
                strokePaint.setColorFilter(filter);
            }
        }

        private void updateScaledPaths(Rect bounds) {
            int l = bounds.left;
            int t = bounds.top;
            int r = bounds.right;
            int b = bounds.bottom;
            if (l == lastLeft && t == lastTop && r == lastRight && b == lastBottom) {
                return;
            }
            lastLeft = l;
            lastTop = t;
            lastRight = r;
            lastBottom = b;

            int w = r - l;
            int h = b - t;
            float scale = Math.min(w / VIEWPORT_SIZE, h / VIEWPORT_SIZE);
            lastScale = scale;
            float dx = l + (w - VIEWPORT_SIZE * scale) * 0.5f;
            float dy = t + (h - VIEWPORT_SIZE * scale) * 0.5f;
            scaleMatrix.reset();
            scaleMatrix.postScale(scale, scale);
            scaleMatrix.postTranslate(dx, dy);

            if (sourceFillPath != null && scaledFillPath != null) {
                scaledFillPath.reset();
                scaledFillPath.setFillType(Path.FillType.EVEN_ODD);
                sourceFillPath.transform(scaleMatrix, scaledFillPath);
            }
            if (sourceStrokePath != null && scaledStrokePath != null) {
                scaledStrokePath.reset();
                sourceStrokePath.transform(scaleMatrix, scaledStrokePath);
            }
        }

        @Override
        public int getIntrinsicWidth() {
            return intrinsicSizePx;
        }

        @Override
        public int getIntrinsicHeight() {
            return intrinsicSizePx;
        }

        @Override
        public Drawable mutate() {
            if (!mutated) {
                mutated = true;
            }
            return this;
        }

        @Override
        protected void onBoundsChange(Rect bounds) {
            super.onBoundsChange(bounds);
            lastLeft = Integer.MIN_VALUE;
        }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            if (bounds == null || bounds.width() <= 0 || bounds.height() <= 0) {
                return;
            }
            ensureRenderState();
            updateScaledPaths(bounds);
            if (scaledFillPath != null && fillPaint != null) {
                canvas.drawPath(scaledFillPath, fillPaint);
            }
            if (scaledStrokePath != null && strokePaint != null) {
                strokePaint.setStrokeWidth(Math.max(1f, spec.strokeWidth * lastScale));
                canvas.drawPath(scaledStrokePath, strokePaint);
            }
        }

        @Override
        public void setTint(int tintColor) {
            this.tintColor = tintColor;
            this.hasExplicitTint = true;
            if (this.activeColorFilter == null) {
                syncPaintStyling();
            }
            safeInvalidateSelf();
        }

        @Override
        public void setTintList(ColorStateList tint) {
            if (tint == null) {
                this.hasExplicitTint = false;
                this.tintColor = 0xFFFFFFFF;
            } else {
                this.tintColor = tint.getColorForState(getState(), tint.getDefaultColor());
                this.hasExplicitTint = true;
            }
            syncPaintStyling();
            safeInvalidateSelf();
        }

        @Override
        public void setAlpha(int alpha) {
            this.alpha = Math.max(0, Math.min(255, alpha));
            syncPaintStyling();
            safeInvalidateSelf();
        }

        @Override
        public int getAlpha() {
            return alpha;
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            this.activeColorFilter = colorFilter;
            syncPaintStyling();
            safeInvalidateSelf();
        }

        @Override
        public ColorFilter getColorFilter() {
            return activeColorFilter;
        }

        @Override
        @SuppressWarnings("deprecation")
        public void setColorFilter(int color, PorterDuff.Mode mode) {
            setColorFilter(mode != null ? new PorterDuffColorFilter(color, mode) : null);
        }

        @Override
        @SuppressWarnings("deprecation")
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }

        private void safeInvalidateSelf() {
            try {
                invalidateSelf();
            } catch (RuntimeException ignored) {
                // Pure-JVM unit tests stub Drawable.invalidateSelf().
            }
        }
    }
}
