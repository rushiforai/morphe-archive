/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.photos;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import java.util.HashSet;
import java.util.Set;
import java.util.function.BooleanSupplier;

import app.zaxor.aurora.AuroraFlagLabStore;

public final class PhotosNamedFlagsTest {

    private static final BooleanSupplier YES = () -> true;
    private static final BooleanSupplier NO = () -> false;

    @Before
    public void setUp() {
        PhotosSettings.resetForTesting(new PhotosExtensionLogicTest.InMemoryPrefs());
        for (PhotosPatchFeature f : PhotosPatchFeature.values()) PhotosSettings.markApplied(f.id);
    }

    private static boolean value(BooleanSupplier feature, BooleanSupplier stock) {
        PhotosNamedFlags.rememberStock(stock);
        return PhotosNamedFlags.overStock(feature).getAsBoolean();
    }

    @Test
    public void aSwitchedOffFeatureLeavesGooglesValue() {
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.HIDE_STORAGE_PROMOS, false);
        assertTrue(value(PhotosHooks.HIDE_PROMOS_SUPPLIER, YES));
        assertFalse(value(PhotosHooks.HIDE_PROMOS_SUPPLIER, NO));
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.HIDE_STORAGE_PROMOS, true);
        assertTrue(value(PhotosHooks.HIDE_PROMOS_SUPPLIER, NO));
    }

    @Test
    public void hidingAiToolsBeatsAServerValue() {
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.HIDE_AI_TOOLS, true);
        assertFalse(value(PhotosHooks.MAGIC_EDITOR_ON_SUPPLIER, YES));
        assertFalse(value(PhotosHooks.LAB_ASK_EXT_SUPPLIER, YES));
    }

    @Test
    public void cleanSharingSwitchesTheShareSheetPhotoRowOff() {
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.QUICK_SHARE_PROFILES, false);
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.AUTO_SCRUB_EXIF_ON_SHARE, true);
        assertFalse(value(PhotosHooks.SHARE_CAROUSEL_OFF_SUPPLIER, YES));
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.AUTO_SCRUB_EXIF_ON_SHARE, false);
        assertTrue(value(PhotosHooks.SHARE_CAROUSEL_OFF_SUPPLIER, YES));
        assertFalse(value(PhotosHooks.SHARE_CAROUSEL_OFF_SUPPLIER, NO));
    }

    @Test
    public void aNameIsUsedForOneSupplierOnly() {
        PhotosNamedFlags.beginFlag("debug.photos.gifeditor");
        assertTrue(PhotosNamedFlags.bindFlag(YES).getAsBoolean());
        assertSame("no name left to pair with", NO, PhotosNamedFlags.bindFlag(NO));
    }

    @Test
    public void presetsAreRealFlagNamesAndUnique() {
        Set<String> keys = new HashSet<>();
        for (AuroraFlagLabStore.FlagPreset p : PhotosPhenotypeLab.CURATED_PRESETS) {
            assertTrue(p.key, p.key.matches("debug\\.photos\\.[a-z_]+") && keys.add(p.key));
        }
        assertEquals(14, keys.size());
    }
}
