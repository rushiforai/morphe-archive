/*
 * Rambler Bangla - OpenBangla GPL-3.0 Avro Phonetic autocorrect table loader.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerAvroData;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.zip.GZIPInputStream;

/** Loads {@code assets/rambler_ml/avro_autocorrect.bin.gz} (1,887 curated Avro shortcuts). */
public final class RamblerAvroAutoCorrect {
    private static volatile Map<String, String> table;

    private RamblerAvroAutoCorrect() {}

    /** Returns the canonical Avro phonetic replacement string, or {@code null} if absent. */
    public static String lookupCanonical(String roman) {
        if (roman == null || roman.isEmpty()) return null;
        Map<String, String> map = load();
        return map == null ? null : map.get(roman.toLowerCase(Locale.US));
    }

    /** Returns the converted Bengali string for an autocorrect entry, or {@code null}. */
    public static String lookupBangla(String roman) {
        String canon = lookupCanonical(roman);
        if (canon == null || canon.isEmpty()) return null;
        String bn = RamblerAvroPhoneticParser.parseStrict(canon);
        return (bn == null || bn.isEmpty()) ? null : bn;
    }

    public static int size() {
        Map<String, String> map = load();
        return map == null ? 0 : map.size();
    }

    static void preload() {
        if (table != null) return;
        try {
            Thread t = new Thread(RamblerAvroAutoCorrect::load, "rambler-avro-ac");
            t.setDaemon(true);
            t.start();
        } catch (Throwable ignored) {}
    }

    private static Map<String, String> load() {
        Map<String, String> m = table;
        if (m != null) return m;
        synchronized (RamblerAvroAutoCorrect.class) {
            if (table != null) return table;
            try (GZIPInputStream gis = GboardRamblerPayloadCodec.openGzipAsset(GboardRamblerAvroData.AUTOCORRECT_ASSET_NAME, 8192);
                 BufferedReader br = new BufferedReader(new InputStreamReader(gis, StandardCharsets.UTF_8))) {
                String header = br.readLine();
                if (!"AVRO_AC_V1".equals(header)) return null;
                Map<String, String> loaded = new HashMap<>(2500);
                String line;
                while ((line = br.readLine()) != null) {
                    int tab = line.indexOf('\t');
                    if (tab <= 0 || tab + 1 >= line.length()) continue;
                    String k = RamblerAvroPhoneticParser.unescape(line.substring(0, tab));
                    String v = RamblerAvroPhoneticParser.unescape(line.substring(tab + 1));
                    loaded.put(k, v);
                }
                table = loaded;
                return loaded;
            } catch (Throwable ignored) {
                return null;
            }
        }
    }
}
