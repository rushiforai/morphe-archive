/*
 * Pinned metadata for OpenBangla GPL-3.0 Avro Phonetic & autocorrect assets.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package com.akshaykadam.pixelboard.extension.rambler;

/**
 * Pinned SHA-256 constants for {@code assets/rambler_ml/avro_phonetic.bin.gz}
 * and {@code assets/rambler_ml/avro_autocorrect.bin.gz}.
 *
 * <p>Sources: OpenBangla Keyboard (GPL-3.0, {@code data/avrophonetic.json} and {@code data/autocorrect.json}),
 * compiled deterministically by {@code scripts/build_avro_data.py}.</p>
 */
public final class GboardRamblerAvroData {
    public static final String PHONETIC_ASSET_NAME = "avro_phonetic.bin.gz";
    public static final String PHONETIC_ASSET_SHA256 = "1a304bab7639ff737252ca98088634e1f7be8834498427d16481d75f26d6ebd3";
    public static final String AUTOCORRECT_ASSET_NAME = "avro_autocorrect.bin.gz";
    public static final String AUTOCORRECT_ASSET_SHA256 = "e72ffe98b4153ec2308a5f481912a0059f144f5141bcb0123d1a6a797bdbcc9f";

    private GboardRamblerAvroData() {}
}
