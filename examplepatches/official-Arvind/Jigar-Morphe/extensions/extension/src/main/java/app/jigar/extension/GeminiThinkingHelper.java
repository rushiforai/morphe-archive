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

package app.jigar.extension;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Enriches Gemini's per-mode {@code geminiModePolicyConfig} protobuf at runtime so both Normal
 * (Chat) and Task (Remy) modes expose the full thinking-level selector (Minimal, Low, Medium,
 * High, and XHigh) with zero R8 field-name fragility.
 */
public final class GeminiThinkingHelper {
    private static final int MODE_CATEGORY_AUTO = 6;

    // ThinkingLevelId wire values (field 4 of hcbo)
    public static final int LEVEL_LOW = 1;
    public static final int LEVEL_HIGH = 2;
    public static final int LEVEL_MINIMAL = 3;
    public static final int LEVEL_MEDIUM = 4;
    public static final int LEVEL_XHIGH = 5;

    private static final int[] LEVEL_ORDER = new int[] {
        LEVEL_MINIMAL, LEVEL_LOW, LEVEL_MEDIUM, LEVEL_HIGH, LEVEL_XHIGH
    };
    private static final String[] LEVEL_TITLES = new String[] {
        "Minimal", "Low", "Medium", "High", "XHigh"
    };
    private static final String[] LEVEL_DESCS = new String[] {
        "Fastest, minimal reasoning",
        "Fast and efficient",
        "Balanced depth",
        "Extra thorough",
        "Maximum reasoning depth"
    };

    private static final Map<Object, Object> CACHE =
            Collections.synchronizedMap(new WeakHashMap<Object, Object>());

    private static volatile Method sToByteArray;
    private static volatile Method sParseFrom;

    private GeminiThinkingHelper() {
    }

    /**
     * Hook target called from {@code ModePickerConfig.<init>(bardModeConfig, geminiModePolicyConfig)}.
     * Returns an enriched immutable protobuf copy or the original object if disabled / Auto / error.
     */
    public static Object enrichPolicyConfig(Object hcap) {
        if (hcap == null || !GeminiFlags.thinkingLevelsEnabled()) {
            return hcap;
        }
        Object cached = CACHE.get(hcap);
        if (cached != null) {
            return cached;
        }
        try {
            Method toBytes = resolveToByteArray(hcap.getClass());
            Method parseFrom = resolveParseFrom(hcap.getClass());
            if (toBytes == null || parseFrom == null) {
                JigarLog.note("gemini thinking: protobuf methods unavailable on " + hcap.getClass().getName());
                return hcap;
            }
            byte[] raw = (byte[]) toBytes.invoke(hcap);
            if (raw == null || raw.length == 0) {
                return hcap;
            }
            byte[] patched = patchHcapWire(raw);
            if (patched == null) {
                CACHE.put(hcap, hcap);
                return hcap;
            }
            Object enriched = parseFrom.invoke(null, hcap, patched);
            if (enriched != null) {
                CACHE.put(hcap, enriched);
                CACHE.put(enriched, enriched);
                JigarLog.debug("gemini thinking: enriched ModePickerConfig (" + raw.length + "B -> " + patched.length + "B)");
                return enriched;
            }
        } catch (Throwable error) {
            JigarLog.note("gemini thinking: enrichPolicyConfig failed: " + error);
        }
        return hcap;
    }

    /**
     * Pure-Java protobuf wire-format rewriter for {@code hcap} ({@code geminiModePolicyConfig}).
     * Returns {@code null} when the mode should remain untouched (e.g., Auto mode).
     */
    public static byte[] patchHcapWire(byte[] data) {
        if (data == null || data.length == 0) {
            return null;
        }
        List<Field> topFields = parseFields(data);
        byte[] hcaoBytes = null;
        Map<Integer, byte[]> existingLevels = new HashMap<Integer, byte[]>();
        List<Integer> existingOrder = new ArrayList<Integer>();

        for (int i = 0; i < topFields.size(); i++) {
            Field f = topFields.get(i);
            if (f.num == 1 && f.wireType == 2) {
                hcaoBytes = f.bytes;
            } else if (f.num == 2 && f.wireType == 2) {
                int tid = readThinkingLevelId(f.bytes);
                if (tid > 0 && !existingLevels.containsKey(tid)) {
                    existingLevels.put(tid, f.bytes);
                    existingOrder.add(tid);
                }
            }
        }
        if (hcaoBytes == null) {
            return null;
        }

        List<Field> hcaoFields = parseFields(hcaoBytes);
        int modeCategory = 0;
        String modelName = "";
        for (int i = 0; i < hcaoFields.size(); i++) {
            Field f = hcaoFields.get(i);
            if (f.num == 3 && f.wireType == 0) {
                modeCategory = (int) f.varint;
            } else if (f.num == 6 && f.wireType == 2) {
                modelName = utf8(f.bytes);
            }
        }
        if (modeCategory == MODE_CATEGORY_AUTO) {
            return null;
        }
        if (modelName.length() == 0) {
            modelName = "Gemini";
        }

        // Rewrite hcao: ensure f17 = 4 (expandable thinking section) and f18 = "Thinking level".
        List<Field> newHcao = new ArrayList<Field>(hcaoFields.size() + 2);
        for (int i = 0; i < hcaoFields.size(); i++) {
            Field f = hcaoFields.get(i);
            if (f.num == 17 || f.num == 18) continue;
            newHcao.add(f);
        }
        newHcao.add(Field.ofVarint(17, 4));
        newHcao.add(Field.ofBytes(18, utf8Bytes("Thinking level")));
        byte[] patchedHcao = encodeFields(newHcao);

        // Rebuild hcap: replace f1 (hcao), f2 (hcbo list), and drop f3 (implicitThinkingLevel).
        List<Field> newTop = new ArrayList<Field>(topFields.size() + LEVEL_ORDER.length);
        newTop.add(Field.ofBytes(1, patchedHcao));

        Set<Integer> emitted = new HashSet<Integer>();
        for (int i = 0; i < LEVEL_ORDER.length; i++) {
            int tid = LEVEL_ORDER[i];
            emitted.add(tid);
            byte[] existing = existingLevels.get(tid);
            if (existing != null) {
                newTop.add(Field.ofBytes(2, normalizeExistingHcbo(existing, LEVEL_TITLES[i])));
            } else {
                newTop.add(Field.ofBytes(2, buildHcbo(LEVEL_TITLES[i], LEVEL_DESCS[i], tid, modelName, LEVEL_TITLES[i])));
            }
        }
        // Keep any unknown future server-sent thinking levels intact too.
        for (int i = 0; i < existingOrder.size(); i++) {
            int tid = existingOrder.get(i);
            if (!emitted.contains(tid)) {
                newTop.add(Field.ofBytes(2, normalizeExistingHcbo(existingLevels.get(tid), null)));
            }
        }

        for (int i = 0; i < topFields.size(); i++) {
            Field f = topFields.get(i);
            if (f.num == 1 || f.num == 2 || f.num == 3) continue;
            newTop.add(f);
        }

        return encodeFields(newTop);
    }

    private static int readThinkingLevelId(byte[] hcboBytes) {
        List<Field> fields = parseFields(hcboBytes);
        for (int i = 0; i < fields.size(); i++) {
            Field f = fields.get(i);
            if (f.num == 4 && f.wireType == 0) {
                return (int) f.varint;
            }
        }
        return 0;
    }

    private static byte[] normalizeExistingHcbo(byte[] hcboBytes, String fallbackTitle) {
        List<Field> fields = parseFields(hcboBytes);
        List<Field> out = new ArrayList<Field>(fields.size() + 1);
        boolean sawDisabled = false;
        for (int i = 0; i < fields.size(); i++) {
            Field f = fields.get(i);
            if (f.num == 5 && f.wireType == 0) {
                // Force isDisabled = false
                out.add(Field.ofVarint(5, 0));
                sawDisabled = true;
            } else if (f.num == 2 && f.wireType == 2 && fallbackTitle != null && "Standard".equals(utf8(f.bytes))) {
                // Rename Task-mode "Standard" (id=1) to "Low" for consistency
                out.add(Field.ofBytes(2, utf8Bytes(fallbackTitle)));
            } else {
                out.add(f);
            }
        }
        if (!sawDisabled) {
            out.add(Field.ofVarint(5, 0));
        }
        return encodeFields(out);
    }

    private static byte[] buildHcbo(String title, String desc, int tid, String primary, String secondary) {
        List<Field> fields = new ArrayList<Field>(6);
        fields.add(Field.ofBytes(2, utf8Bytes(title)));
        fields.add(Field.ofBytes(3, utf8Bytes(desc)));
        fields.add(Field.ofVarint(4, tid));
        fields.add(Field.ofVarint(5, 0));
        fields.add(Field.ofBytes(6, utf8Bytes(primary)));
        fields.add(Field.ofBytes(7, utf8Bytes(secondary)));
        return encodeFields(fields);
    }

    private static Method resolveToByteArray(Class<?> cls) {
        Method cached = sToByteArray;
        if (cached != null) return cached;
        try {
            Method m = cls.getMethod("toByteArray");
            m.setAccessible(true);
            sToByteArray = m;
            return m;
        } catch (Throwable error) {
            JigarLog.note("gemini thinking: toByteArray lookup failed: " + error);
            return null;
        }
    }

    private static Method resolveParseFrom(Class<?> cls) {
        Method cached = sParseFrom;
        if (cached != null) return cached;
        Class<?> cur = cls.getSuperclass();
        while (cur != null && cur != Object.class) {
            try {
                Method m = cur.getDeclaredMethod("parseFrom", cur, byte[].class);
                m.setAccessible(true);
                sParseFrom = m;
                return m;
            } catch (Throwable ignored) {
                cur = cur.getSuperclass();
            }
        }
        return null;
    }

    private static String utf8(byte[] bytes) {
        if (bytes == null) return "";
        try {
            return new String(bytes, "UTF-8");
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static byte[] utf8Bytes(String text) {
        if (text == null) return new byte[0];
        try {
            return text.getBytes("UTF-8");
        } catch (Throwable ignored) {
            return new byte[0];
        }
    }

    private static final class Field {
        final int num;
        final int wireType;
        final long varint;
        final byte[] bytes;

        private Field(int num, int wireType, long varint, byte[] bytes) {
            this.num = num;
            this.wireType = wireType;
            this.varint = varint;
            this.bytes = bytes;
        }

        static Field ofVarint(int num, long val) {
            return new Field(num, 0, val, null);
        }

        static Field ofBytes(int num, byte[] val) {
            return new Field(num, 2, 0L, val);
        }

        static Field ofFixed(int num, int wireType, byte[] val) {
            return new Field(num, wireType, 0L, val);
        }
    }

    private static List<Field> parseFields(byte[] data) {
        List<Field> out = new ArrayList<Field>();
        int pos = 0;
        int len = data.length;
        while (pos < len) {
            long tag = 0;
            int shift = 0;
            while (pos < len) {
                int b = data[pos++] & 0xFF;
                tag |= (long) (b & 0x7F) << shift;
                if ((b & 0x80) == 0) break;
                shift += 7;
            }
            int num = (int) (tag >>> 3);
            int wt = (int) (tag & 7L);
            if (num <= 0) break;
            if (wt == 0) {
                long v = 0;
                shift = 0;
                while (pos < len) {
                    int b = data[pos++] & 0xFF;
                    v |= (long) (b & 0x7F) << shift;
                    if ((b & 0x80) == 0) break;
                    shift += 7;
                }
                out.add(Field.ofVarint(num, v));
            } else if (wt == 2) {
                long size = 0;
                shift = 0;
                while (pos < len) {
                    int b = data[pos++] & 0xFF;
                    size |= (long) (b & 0x7F) << shift;
                    if ((b & 0x80) == 0) break;
                    shift += 7;
                }
                int sz = (int) size;
                if (sz < 0 || pos + sz > len) break;
                byte[] slice = new byte[sz];
                System.arraycopy(data, pos, slice, 0, sz);
                pos += sz;
                out.add(Field.ofBytes(num, slice));
            } else if (wt == 1) {
                if (pos + 8 > len) break;
                byte[] slice = new byte[8];
                System.arraycopy(data, pos, slice, 0, 8);
                pos += 8;
                out.add(Field.ofFixed(num, 1, slice));
            } else if (wt == 5) {
                if (pos + 4 > len) break;
                byte[] slice = new byte[4];
                System.arraycopy(data, pos, slice, 0, 4);
                pos += 4;
                out.add(Field.ofFixed(num, 5, slice));
            } else {
                break;
            }
        }
        return out;
    }

    private static byte[] encodeFields(List<Field> fields) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (int i = 0; i < fields.size(); i++) {
            Field f = fields.get(i);
            writeVarint(out, ((long) f.num << 3) | f.wireType);
            if (f.wireType == 0) {
                writeVarint(out, f.varint);
            } else if (f.wireType == 2) {
                byte[] b = f.bytes != null ? f.bytes : new byte[0];
                writeVarint(out, b.length);
                out.write(b, 0, b.length);
            } else if (f.bytes != null) {
                out.write(f.bytes, 0, f.bytes.length);
            }
        }
        return out.toByteArray();
    }

    private static void writeVarint(ByteArrayOutputStream out, long value) {
        long v = value;
        while (true) {
            if ((v & ~0x7FL) == 0) {
                out.write((int) v);
                return;
            }
            out.write(((int) v & 0x7F) | 0x80);
            v >>>= 7;
        }
    }
}
