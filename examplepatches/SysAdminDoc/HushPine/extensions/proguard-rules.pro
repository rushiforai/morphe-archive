-dontobfuscate
-dontoptimize
-keepattributes *
# From AGP 9.2 the wildcard above no longer matches the RuntimeInvisible attributes. The Morphe
# settings plugin 2.2.0 brings AGP 9.5.3, so the two lines below are what keep them now.
#
# Measured on 2026-09-07, under the AGP 9.1.0 that plugin 2.0.0 brought: with and without these
# lines the R8 output was byte for byte the same. Replacing the wildcard outright was tried and
# put back, because nothing here can run the resulting DEX to show what a named list would have
# dropped.
-keepattributes RuntimeInvisibleAnnotations,RuntimeInvisibleParameterAnnotations
-keepattributes RuntimeInvisibleTypeAnnotations
# Extension classes are called from injected target bytecode and by reflection.
# Keep the extension namespace intact while allowing unrelated Morphe classes to shrink.
-keep class app.morphe.extension.** {
  *;
}
# Proguard can strip away kotlin intrinsics methods that are used by extension Kotlin code. Unclear why.
-keep class kotlin.jvm.internal.Intrinsics {
    public static *;
}
-dontwarn javax.lang.model.element.Modifier
