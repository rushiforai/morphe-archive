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
package me.toidicakhia.extension.locket.settings;

import me.toidicakhia.extension.locket.LocketSettings;

/**
 * A patch-applied feature that has no primary setting of its own (a pure
 * behaviour patch), or that is asked about at feature level because its
 * settings have no master toggle. Callers ask the handle itself instead
 * of restating the raw feature-id string, mirroring
 * {@link FeatureBoolSetting#isApplied()} on settings:
 * {@code LocketSettings.CUSTOM_WIDGET.isApplied()}.
 */
public final class FeatureHandle {

    private final String featureId;

    public FeatureHandle(String featureId) {
        this.featureId = featureId;
    }

    public String featureId() {
        return featureId;
    }

    /**
     * Whether this feature's patch was applied.
     */
    public boolean isApplied() {
        return featureId != null && LocketSettings.isApplied(featureId);
    }

    /**
     * Whether this feature is applied and not paused (there is no user toggle to also require).
     */
    public boolean isActive() {
        return isApplied() && !LocketSettings.isPaused();
    }

    /**
     * Marks this feature applied; backs the named {@code mark*PatchApplied} shims.
     */
    public void markApplied() {
        LocketSettings.markApplied(featureId);
    }
}
