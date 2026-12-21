# R8 rules shared by all extensions (applied in settings.gradle.kts).

-dontobfuscate
-dontoptimize
-keepattributes *

# Extension classes are only called by bytecode that patches add, so R8 sees no uses of them.
# Everything else is a library, which R8 trims to what extension code uses.
-keep class app.bliola.extension.** {
    *;
}
