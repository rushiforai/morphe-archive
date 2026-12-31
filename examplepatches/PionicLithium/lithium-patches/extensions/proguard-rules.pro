# The target APK already contains short, obfuscated class names. Keep the
# extension and its generated callbacks in their own namespace.
-dontobfuscate
-keep class app.morphe.extension.meteofrance.** { *; }
