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
import me.toidicakhia.extension.shared.settings.IntSetting;
import me.toidicakhia.extension.shared.settings.PrefsProvider;

/**
 * Integer setting tied to a patch-applied feature id; see
 * {@link FeatureBoolSetting} for the boolean flavour.
 */
public final class FeatureIntSetting extends IntSetting {

    private final String featureId;

    public FeatureIntSetting(String key, int defaultValue, PrefsProvider provider, String featureId) {
        super(key, defaultValue, provider);
        this.featureId = featureId;
    }

    public FeatureIntSetting(String key, int defaultValue, int min, int max,
                             PrefsProvider provider, String featureId) {
        super(key, defaultValue, min, max, provider);
        this.featureId = featureId;
    }

    public String featureId() {
        return featureId;
    }

    /**
     * Whether this setting's feature patch was applied.
     */
    public boolean isApplied() {
        return featureId != null && LocketSettings.isApplied(featureId);
    }
}
