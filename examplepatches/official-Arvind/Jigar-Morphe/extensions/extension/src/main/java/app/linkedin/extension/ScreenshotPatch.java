/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
 */

package app.linkedin.extension;

/**
 * UpdateScreenCaptureManagerImpl.register() hooks Activity.registerScreenCaptureCallback so that a screenshot of a
 * post opens a share sheet. Skipping the registration is all it takes to switch the sheet off.
 */
@SuppressWarnings("unused")
public final class ScreenshotPatch {

    /** Injected at the top of register(): true means return without registering the callback. */
    public static boolean skipRegistration() {
        return Settings.disableScreenshotSheet();
    }

    /** Injected at the top of the capture callback: true means a screenshot opens nothing. */
    public static boolean skipCapture() {
        return Settings.disableScreenshotSheet();
    }
}
