# Kept deliberately minimal: extensions are merged into the target APK as a DEX before patching,
# so anything stripped here changes the classes the injected smali calls into.
-dontwarn android.**
-dontwarn androidx.**

# Our published entry points are called from injected smali, not from Java, so nothing
# in the extension is referenced from within the extension itself.
-keep class io.github.forsigh.waze.extension.** { *; }

# No renaming: R8 would otherwise move each extension's lambdas to top-level classes named a, b, c...
# Every extension gets the same names, so once two of them are merged into Waze one set replaces the
# other and the injected code runs the wrong class.
-dontobfuscate
