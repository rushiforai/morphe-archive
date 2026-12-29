package com.google.googlex.gcam.imageio;

/** The app's own class, only here to compile against. */
public class JpgHelper {
    public static native byte[] encodeRgbToJpegAsByteArrayImpl(long view, long options, int rotation, float a, float b, float c, int d);
}
