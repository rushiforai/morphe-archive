# R8 rules shared by all extensions (applied in settings.gradle.kts).
# savetransfer is the only extension; the manifest refers to its provider by name.

-dontobfuscate
-dontoptimize
-keep class io.github.asphali0n.extension.** { *; }
