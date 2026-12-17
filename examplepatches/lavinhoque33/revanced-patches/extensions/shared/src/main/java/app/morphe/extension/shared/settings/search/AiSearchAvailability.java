/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5927
 *
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.shared.settings.search;

import android.os.Build;
import android.os.Process;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.settings.Setting;

/** Checks process compatibility without contacting AICore or starting a model download. */
public final class AiSearchAvailability implements Setting.Availability {
    private final Setting.Availability patchIncluded;

    public AiSearchAvailability(Setting.Availability patchIncluded) {
        this.patchIncluded = patchIncluded;
    }

    /** The device ABI for the downloadable LiteRT libraries, if usable in this process. */
    @Nullable
    public static String getSupportedAbi() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || !Process.is64Bit()) {
            return null;
        }

        for (String abi : Build.SUPPORTED_64_BIT_ABIS) {
            if ("arm64-v8a".equals(abi) || "x86_64".equals(abi)) {
                return abi;
            }
        }
        return null;
    }

    /** AICore determines actual model support after this basic platform check. */
    public static boolean isGeminiNanoEligible() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE && Process.is64Bit();
    }

    public static boolean isSupported() {
        return isGeminiNanoEligible() || getSupportedAbi() != null;
    }

    @Override
    public boolean isAvailable() {
        return patchIncluded.isAvailable() && isSupported();
    }

    @Override
    public boolean isVisible() {
        return patchIncluded.isAvailable();
    }
}
