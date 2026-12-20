package dev.jason.gboardpatches.extension.zhuyinslide;

import java.util.*;

public final class GboardZhuyinSlidePolicy {
    private GboardZhuyinSlidePolicy() {}

    public static PatchPlan plan(String primaryLabel, String pressText,
            String[] longPressTokens, boolean hasSlideUp, boolean hasSlideDown) {
        String[] tokens = normalizeTokens(longPressTokens);
        String first = tokens.length == 0 ? null : tokens[0];
        if ("ㄦ".equals(primaryLabel) || "ㄦ".equals(first)) return PatchPlan.EMPTY;
        String label = normalizedLabel(primaryLabel);
        if (!isZhuyinOrTone(label)) label = first;
        if (!isZhuyinOrTone(label)) return PatchPlan.EMPTY;
        String up = !hasSlideUp && !"ㄥ".equals(label) ? (tokens.length > 2 ? tokens[2] : null) : null;
        String down = hasSlideDown ? null : ("ㄝ".equals(label) ? "…" : "ㄡ".equals(label) ? "！"
                : "ㄤ".equals(label) ? "：" : "ㄥ".equals(label) ? "？" : (tokens.length > 1 ? tokens[1] : null));
        if (up == null && down == null) return PatchPlan.EMPTY;
        String keyLabel = normalizedLabel(primaryLabel);
        if (keyLabel == null) keyLabel = normalizedLabel(pressText);
        return new PatchPlan(up, down, "zhuyin" + (keyLabel != null ? ":" + keyLabel : "")
                + (tokens.length > 0 ? ":" + String.join("|", tokens) : ""));
    }

    private static String[] normalizeTokens(String[] tokens) {
        if (tokens == null || tokens.length == 0) return new String[0];
        List<String> out = new ArrayList<>();
        for (String t : tokens) { String v = normalizedLabel(t); if (v != null) out.add(v); }
        return out.toArray(new String[0]);
    }

    private static String normalizedLabel(String v) { String s = v == null ? null : v.trim(); return s == null || s.isEmpty() ? null : s; }

    private static boolean isZhuyinOrTone(String t) {
        if (t == null || t.length() != 1) return false;
        char c = t.charAt(0);
        return (c >= '\u3105' && c <= '\u3129') || c == '\u00B7' || c == '\u02CA' || c == '\u02C7' || c == '\u02CB' || c == '\u02D9';
    }

    public static final class PatchPlan {
        static final PatchPlan EMPTY = new PatchPlan(null, null, "<none>");
        public final String slideUpText, slideDownText, tokenSummary;
        PatchPlan(String u, String d, String s) { slideUpText = u; slideDownText = d; tokenSummary = s; }
        public boolean isEmpty() { return slideUpText == null && slideDownText == null; }
    }
}
