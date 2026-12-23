package org.local.x2;

/** Each selected Morphe feature replaces just its own method in the output DEX. */
public final class AppliedFeatures {
    private AppliedFeatures() {}
    public static boolean updates() { return false; }
    public static boolean catalogues() { return false; }
    public static boolean lighting() { return false; }
    public static boolean backup() { return false; }
}
