package tools.audit;

/** Expected edits, independent of APK signing/ABI mode. Never infer them from the output. */
enum PatchProfile {
    BASE, FULL, HUAWEI;

    static PatchProfile parse(String text) {
        return switch (text) {
            case "base" -> BASE;
            case "full" -> FULL;
            case "huawei" -> HUAWEI;
            default -> null;
        };
    }
}
