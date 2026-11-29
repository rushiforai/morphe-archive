# R8 rules shared by all extensions (applied in settings.gradle.kts).

-dontobfuscate
-dontoptimize
-keepattributes *

# Extension classes are only called by bytecode that patches add, so R8 sees no uses of them.
# Keep every class of ViolaTV's own package. Anything else that reaches the dex is a dependency
# that should not be there, and gates/namespace.py fails the build on it.
-keep class io.github.sabopura.violatv.** {
    *;
}
