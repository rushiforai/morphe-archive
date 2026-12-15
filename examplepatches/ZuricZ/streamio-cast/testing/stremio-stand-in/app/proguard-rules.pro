# Stremio 2.7.0 keeps createIntent as a method of its obfuscated contract class (defpackage/e7),
# so keep it from being inlined here too. The class name is still obfuscated.
-keep,allowobfuscation class com.stremio.one.Contracts
-keepclassmembers class com.stremio.one.Contracts {
    public android.content.Intent createIntent(android.content.Context, java.lang.Object);
}

# What the default rules keep for the real, native methods (-keepclasseswithmembernames ... native):
# the class names and the native method names. Everything else in the stubs may be renamed, like in
# a real app; the stub methods that stand for native ones are not native, so name them here.
-keepclasseswithmembernames class org.videolan.libvlc.MediaPlayer {
    *** native*(...);
    long getTime();
    void pause();
}
-keepclasseswithmembernames class org.videolan.libvlc.Media {
    *** nativeGetMrl();
}
-keepclasseswithmembernames class is.xyz.mpv.MPVLib {
    public static void command(java.lang.String[]);
    public static void destroy();
    public static *** getProperty*(...);
    public static *** setProperty*(...);
}
