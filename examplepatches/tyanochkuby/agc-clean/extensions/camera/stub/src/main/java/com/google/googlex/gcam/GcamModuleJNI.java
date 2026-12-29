package com.google.googlex.gcam;

/** The app's own class, only here to compile against. The object arguments only keep their owner alive. */
public class GcamModuleJNI {
    public static native int InterleavedReadViewU8_width(long view, InterleavedReadViewU8 owner);
    public static native int InterleavedReadViewU8_height(long view, InterleavedReadViewU8 owner);
    public static native int InterleavedReadViewU8_channels(long view, InterleavedReadViewU8 owner);
    public static native int InterleavedReadViewU8_c_stride(long view, InterleavedReadViewU8 owner);
    public static native int InterleavedReadViewU8_x_stride(long view, InterleavedReadViewU8 owner);
    public static native int InterleavedReadViewU8_y_stride(long view, InterleavedReadViewU8 owner);
    public static native long InterleavedReadViewU8_data(long view, InterleavedReadViewU8 owner);
    public static native long InterleavedImageU8_read_view(long image, InterleavedImageU8 owner);
    public static native long new_InterleavedImageU8__SWIG_1(int width, int height, int channels);
    public static native void delete_InterleavedImageU8(long image);
    public static native void delete_InterleavedReadViewU8(long view);
}
