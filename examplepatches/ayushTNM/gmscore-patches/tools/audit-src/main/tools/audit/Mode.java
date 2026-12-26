package tools.audit;

import java.util.List;

/** The verify mode: {@code jvm}, {@code manager}, or {@code manager:<abi>} for a documented forced ABI filter. */
record Mode(boolean manager, String abi) {
    static final List<String> ABIS = List.of("arm64-v8a", "armeabi-v7a", "x86", "x86_64");

    static Mode parse(String text) {
        if (text.equals("jvm")) return new Mode(false, null);
        if (text.equals("manager")) return new Mode(true, null);
        if (text.startsWith("manager:") && ABIS.contains(text.substring("manager:".length()))) {
            return new Mode(true, text.substring("manager:".length()));
        }
        return null;
    }

    @Override
    public String toString() {
        return !manager ? "jvm" : abi == null ? "manager" : "manager:" + abi;
    }
}
