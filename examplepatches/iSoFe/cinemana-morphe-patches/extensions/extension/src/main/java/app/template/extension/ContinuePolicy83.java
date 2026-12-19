package app.template.extension;

/** Native VideoModel.p uses 95% completion; duration is seconds, progress milliseconds. */
final class ContinuePolicy83 {
    private ContinuePolicy83() {}
    static long duration(String seconds) {
        try {
            double s = Double.parseDouble(seconds);
            return s > 0 && s <= 864000 ? Math.round(s * 1000d) : 0L;
        } catch (RuntimeException e) { return 0L; }
    }
    static boolean complete(long pos, long total, boolean watched) {
        return watched || (total > 0 && pos >= total - total / 20);
    }
    static boolean partial(long pos, long total, boolean watched) {
        return pos > 0 && total > 0 && !complete(pos, total, watched);
    }
    static String group(String kind, String id, String root, String season, String episode) {
        if (id.isEmpty() || id.equals("0")) return "";
        if ("1".equals(kind)) return "m:" + id;
        if (!"2".equals(kind)) return "";
        if (root.isEmpty() || root.equals("0")) {
            return number(season) == 1 && number(episode) == 1 ? "t:" + id : "";
        }
        return "t:" + root;
    }
    static int number(String n) {
        try { return Integer.parseInt(n); } catch (RuntimeException e) { return -1; }
    }
    static int nextRank(int s, int e, int ns, int ne) {
        if (s < 1 || e < 1) return 0;
        if (ns == s && ne == e + 1) return 2;
        return ns == s + 1 && ne == 1 ? 1 : 0;
    }
}
