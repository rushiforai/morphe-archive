package com.akshaykadam.pixelboard.extension.rambler;

/** Gboard's incognito check (rc4 InputSessionNotification.f()). Unknown state counts as private. */
public final class ClipHistoryGboardPrivacy {
    private ClipHistoryGboardPrivacy() {}
    public static boolean incognito(ClassLoader loader) {
        try { return (Boolean) Class.forName("aelb", false, loader).getMethod("f").invoke(null); }
        catch (Throwable unknown) { return true; }
    }
}
