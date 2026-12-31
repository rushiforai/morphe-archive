# Gboard+ extension R8 keep rules.
#
# The smali insertions call exact class and member names (ExtensionHooks, ToolbarController,
# VaultPopup, ...). R8 must never rename or remove any of them, so keep the whole extension
# package tree, nested/synthetic classes included.
-keep class io.github.kvmy666.gboardplus.extension.** { *; }

# Never rename classes or members. R8's synthesized/renamed descriptors (`La;`, `Lb;`, ...)
# collide with Gboard's own obfuscated classes, and Morphe's extension merge folds a colliding
# descriptor into the host class, so a `La;` reference could resolve to an unrelated class.
# Shrinking and optimization still run; only renaming is disabled.
-dontobfuscate

# Kotlin stdlib and annotations are libraries, not the extension surface; unresolved
# references in them are harmless for the dex.
-dontwarn org.jetbrains.annotations.**
-dontwarn kotlin.**
