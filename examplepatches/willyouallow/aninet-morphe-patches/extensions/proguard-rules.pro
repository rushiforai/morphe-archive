# R8 rules shared by all extensions (applied in settings.gradle.kts).

-dontobfuscate
-dontoptimize
-keepattributes *

# Extension classes are only called by bytecode that patches add, so R8 sees no uses of them.
-keep class !kotlin.**,!kotlinx.**,** {
    *;
}
