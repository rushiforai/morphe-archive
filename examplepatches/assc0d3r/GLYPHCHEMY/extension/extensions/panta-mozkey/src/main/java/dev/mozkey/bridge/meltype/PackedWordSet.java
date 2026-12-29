// SPDX-License-Identifier: GPL-3.0-or-later
// Derived from Meltype (https://github.com/yksr-melt/Meltype)
// Copyright (C) 2026 Meltype Contributors
package dev.mozkey.bridge.meltype;

import java.util.Arrays;
import java.util.List;

/**
 * Memory-compact read-only sorted word set with O(1) exact lookup (FNV-1a open-addressing index)
 * and O(log N) prefix lookup via binary search. Ported from Meltype's PackedWordSet & HashIndex.
 */
public final class PackedWordSet {
    private final char[] chars;
    private final int[] starts; // word k is chars[starts[k] .. starts[k+1])
    private final int[] slots;  // hash slots holding (k + 1), 0 = empty
    private final int mask;
    private final int count;
    private final int maxLength;

    private PackedWordSet(char[] chars, int[] starts, int count) {
        this.chars = chars;
        this.starts = starts;
        this.count = count;
        int cap = 4;
        int minCap = count + count / 3 + 1;
        while (cap < minCap) cap <<= 1;
        this.slots = new int[cap];
        this.mask = cap - 1;
        int max = 0;
        for (int k = 0; k < count; k++) {
            int s = starts[k];
            int len = starts[k + 1] - s;
            if (len > max) max = len;
            int slot = hash(chars, s, len) & mask;
            while (slots[slot] != 0) slot = (slot + 1) & mask;
            slots[slot] = k + 1;
        }
        this.maxLength = max;
    }

    public static int hash(CharSequence text, int start, int len) {
        int h = (int) 2166136261L;
        for (int i = 0; i < len; i++) {
            h = (h ^ text.charAt(start + i)) * 16777619;
        }
        return h ^ (h >>> 15);
    }

    private static int hash(char[] buf, int start, int len) {
        int h = (int) 2166136261L;
        for (int i = 0; i < len; i++) {
            h = (h ^ buf[start + i]) * 16777619;
        }
        return h ^ (h >>> 15);
    }

    public static PackedWordSet fromLines(String text, boolean firstField) {
        // First pass: collect slices as packed long (start << 32 | len)
        int cap = 256;
        long[] slices = new long[cap];
        int n = 0;
        int len = text.length();
        for (int at = 0; at < len; ) {
            int end = text.indexOf('\n', at);
            if (end < 0) end = len;
            int lineEnd = end;
            if (firstField) {
                int tab = text.indexOf('\t', at);
                if (tab >= 0 && tab < lineEnd) lineEnd = tab;
            }
            int s = at;
            while (s < lineEnd && text.charAt(s) <= ' ') s++;
            int e = lineEnd;
            while (e > s && text.charAt(e - 1) <= ' ') e--;
            if (e > s && text.charAt(s) != '#') {
                if (n == cap) {
                    cap <<= 1;
                    slices = Arrays.copyOf(slices, cap);
                }
                slices[n++] = (((long) s) << 32) | ((e - s) & 0xFFFFFFFFL);
            }
            at = end + 1;
        }
        return packSlices(text, slices, n);
    }

    public static PackedWordSet fromLines(String text) {
        return fromLines(text, false);
    }

    public static PackedWordSet fromWords(List<String> words) {
        if (words.isEmpty()) {
            return new PackedWordSet(new char[0], new int[] {0}, 0);
        }
        String[] arr = words.toArray(new String[0]);
        Arrays.sort(arr);
        int totalChars = 0;
        int unique = 0;
        String prev = null;
        for (String w : arr) {
            if (w == null || w.isEmpty()) continue;
            if (prev != null && prev.equals(w)) continue;
            totalChars += w.length();
            unique++;
            prev = w;
        }
        char[] buf = new char[totalChars];
        int[] starts = new int[unique + 1];
        int pos = 0;
        int idx = 0;
        prev = null;
        for (String w : arr) {
            if (w == null || w.isEmpty()) continue;
            if (prev != null && prev.equals(w)) continue;
            w.getChars(0, w.length(), buf, pos);
            pos += w.length();
            starts[++idx] = pos;
            prev = w;
        }
        return new PackedWordSet(buf, starts, unique);
    }

    private static PackedWordSet packSlices(String text, long[] slices, int n) {
        if (n == 0) {
            return new PackedWordSet(new char[0], new int[] {0}, 0);
        }
        boolean sorted = true;
        for (int i = 1; i < n; i++) {
            if (compareSlice(text, slices[i - 1], slices[i]) > 0) {
                sorted = false;
                break;
            }
        }
        if (!sorted) {
            quickSort(text, slices, 0, n - 1);
        }
        int totalChars = 0;
        for (int i = 0; i < n; i++) totalChars += (int) slices[i];
        char[] buf = new char[totalChars];
        int[] starts = new int[n + 1];
        int pos = 0;
        int count = 0;
        int prevStart = -1;
        int prevLen = -1;
        for (int i = 0; i < n; i++) {
            int s = (int) (slices[i] >>> 32);
            int l = (int) slices[i];
            if (prevLen == l && regionEquals(buf, prevStart, text, s, l)) continue;
            text.getChars(s, s + l, buf, pos);
            prevStart = pos;
            prevLen = l;
            pos += l;
            starts[++count] = pos;
        }
        if (pos < buf.length) buf = Arrays.copyOf(buf, pos);
        if (count + 1 < starts.length) starts = Arrays.copyOf(starts, count + 1);
        return new PackedWordSet(buf, starts, count);
    }

    private static boolean regionEquals(char[] buf, int bStart, String text, int tStart, int len) {
        for (int i = 0; i < len; i++) {
            if (buf[bStart + i] != text.charAt(tStart + i)) return false;
        }
        return true;
    }

    private static int compareSlice(String text, long a, long b) {
        int sa = (int) (a >>> 32), la = (int) a;
        int sb = (int) (b >>> 32), lb = (int) b;
        int m = Math.min(la, lb);
        for (int i = 0; i < m; i++) {
            int diff = text.charAt(sa + i) - text.charAt(sb + i);
            if (diff != 0) return diff;
        }
        return la - lb;
    }

    private static void quickSort(String text, long[] a, int lo, int hi) {
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            long pivot = a[mid];
            int i = lo, j = hi;
            while (i <= j) {
                while (compareSlice(text, a[i], pivot) < 0) i++;
                while (compareSlice(text, a[j], pivot) > 0) j--;
                if (i <= j) {
                    long tmp = a[i];
                    a[i] = a[j];
                    a[j] = tmp;
                    i++;
                    j--;
                }
            }
            if (j - lo < hi - i) {
                if (lo < j) quickSort(text, a, lo, j);
                lo = i;
            } else {
                if (i < hi) quickSort(text, a, i, hi);
                hi = j;
            }
        }
    }

    public int count() {
        return count;
    }

    public int maxLength() {
        return maxLength;
    }

    public boolean contains(CharSequence word) {
        return contains(word, 0, word.length());
    }

    public boolean contains(CharSequence text, int start, int end) {
        int len = end - start;
        if (len <= 0 || len > maxLength) return false;
        int slot = hash(text, start, len) & mask;
        while (true) {
            int entry = slots[slot];
            if (entry == 0) return false;
            int k = entry - 1;
            int ws = starts[k];
            int wl = starts[k + 1] - ws;
            if (wl == len && equalsSlice(ws, text, start, len)) return true;
            slot = (slot + 1) & mask;
        }
    }

    public boolean hasPrefix(CharSequence prefix) {
        return hasPrefix(prefix, 0, prefix.length());
    }

    public boolean hasPrefix(CharSequence text, int start, int end) {
        int len = end - start;
        if (len <= 0 || len > maxLength || count == 0) return false;
        int first = lowerBound(text, start, len);
        if (first >= count) return false;
        int ws = starts[first];
        int wl = starts[first + 1] - ws;
        return wl >= len && equalsSlice(ws, text, start, len);
    }

    private int lowerBound(CharSequence text, int start, int len) {
        int lo = 0, hi = count;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (compareWord(mid, text, start, len) < 0) lo = mid + 1;
            else hi = mid;
        }
        return lo;
    }

    private int compareWord(int k, CharSequence text, int start, int len) {
        int ws = starts[k];
        int wl = starts[k + 1] - ws;
        int m = Math.min(wl, len);
        for (int i = 0; i < m; i++) {
            int diff = chars[ws + i] - text.charAt(start + i);
            if (diff != 0) return diff;
        }
        return wl - len;
    }

    private boolean equalsSlice(int ws, CharSequence text, int start, int len) {
        for (int i = 0; i < len; i++) {
            if (chars[ws + i] != text.charAt(start + i)) return false;
        }
        return true;
    }
}
