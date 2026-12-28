/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// Photos declares each on/off flag as "debug.photos.<name>" plus a BooleanSupplier that asks the server value.
// The two builder calls run back to back on one thread, so the name can be paired with its supplier there.

package app.zaxor.extension.photos;

import java.util.function.BooleanSupplier;

public final class PhotosNamedFlags {

    private static final ThreadLocal<String> NAME = new ThreadLocal<>();
    private static final ThreadLocal<BooleanSupplier> STOCK = new ThreadLocal<>();

    private PhotosNamedFlags() {
    }

    /** Called at the start of the builder that receives the flag name. */
    public static void beginFlag(String name) {
        NAME.set(name);
    }

    /** Called where the builder receives the supplier. Without an override the stock value is returned. */
    public static BooleanSupplier bindFlag(BooleanSupplier supplier) {
        String name = NAME.get();
        NAME.remove();
        if (name == null || supplier == null) return supplier;
        return () -> PhotosPhenotypeLab.onNamedBooleanFlag(name, supplier.getAsBoolean());
    }

    /** First half of {@link #overStock}: the patch has one spare register, so the stock supplier waits here. */
    public static void rememberStock(BooleanSupplier stock) {
        STOCK.set(stock);
    }

    /** Lets a feature change a flag only while that feature is on. Switched off, Google's own value applies. */
    public static BooleanSupplier overStock(BooleanSupplier feature) {
        BooleanSupplier stock = STOCK.get();
        STOCK.remove();
        return compose(feature, stock);
    }

    static BooleanSupplier compose(BooleanSupplier feature, BooleanSupplier stock) {
        if (stock == null) return feature;
        boolean turnsOff = feature == PhotosHooks.PROACTIVE_AI_PREFETCH_OFF_SUPPLIER
                || feature == PhotosHooks.RAW_LOCKED_FOLDER_OFF_SUPPLIER
                || feature == PhotosHooks.SHARE_CAROUSEL_OFF_SUPPLIER;
        if (turnsOff) return () -> feature.getAsBoolean() && stock.getAsBoolean();
        boolean aiTool = feature == PhotosHooks.MAGIC_EDITOR_ON_SUPPLIER || feature == PhotosHooks.LAB_ASK_EXT_SUPPLIER;
        return () -> feature.getAsBoolean()
                || (!(aiTool && PhotosSettings.isFeatureActive(PhotosPatchFeature.HIDE_AI_TOOLS)) && stock.getAsBoolean());
    }
}
