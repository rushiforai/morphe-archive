# R8 rules for Netflix Dual Subs extension (100% pure Java, zero third-party deps).

-dontobfuscate
-dontoptimize
-keepattributes *

# Keep only our own extension package so transitive compile-time annotation JARs
# (org.intellij / org.jetbrains) are never bundled into extension.mpe.
-keep class io.github.nekoouo.extension.netflix.dualsubs.** {
    *;
}
