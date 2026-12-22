# R8 rules of the extension (applied in settings.gradle.kts), as in morphe-patches-template.

-dontobfuscate
-dontoptimize
-keepattributes *

# Extension classes are only called by bytecode that patches add, so R8 sees no uses of them.
# Keep everything except the Kotlin standard library, which R8 then trims to what extension code
# uses. A package missing from a narrower list would be removed without any build error.
-keep class !kotlin.**,!kotlinx.**,** {
    *;
}
