/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Ported via crimera/piko#2476 (PrathxmOp) and adapted for Melo.
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */
package app.morphe.extension.instagram.patches.reels;

import app.morphe.extension.instagram.entity.Entity;

/**
 * Bridge methods for reading fields from Instagram's Media model regardless of Redex obfuscation.
 * Older builds have direct bytecode bridges injected at index 0; IG 458+ falls back to {@link Entity}.
 */
@SuppressWarnings("unused")
public final class ReelOriginMedia {
    private ReelOriginMedia() {
    }

    private static final class Accessor extends Entity {
        Accessor(Object media) {
            super(media);
        }

        Object read(String key) throws Exception {
            return modelValue(key);
        }
    }

    public static String mediaId(Object media) {
        if (media == null) return null;
        try {
            Object value = new Accessor(media).read("id");
            return value instanceof String ? (String) value : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static Integer mediaType(Object media) {
        if (media == null) return null;
        try {
            Object value = new Accessor(media).read("media_type");
            return value instanceof Integer ? (Integer) value : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static Boolean activeTrial(Object media) {
        if (media == null) return null;
        try {
            Object value = new Accessor(media).read("is_active_trial");
            return value instanceof Boolean ? (Boolean) value : null;
        } catch (Throwable ignored) {
            return null;
        }
    }
}
