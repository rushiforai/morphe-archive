# Stremio 2.7.0 keeps createIntent as a method of its obfuscated contract class (defpackage/e7),
# so keep it from being inlined here too. The class name is still obfuscated.
-keep,allowobfuscation class com.stremio.one.Contracts
-keepclassmembers class com.stremio.one.Contracts {
    public android.content.Intent createIntent(android.content.Context, java.lang.Object);
}

