# R8 rules shared by all extensions (applied in settings.gradle.kts).

-dontobfuscate
-dontoptimize
-keepattributes *

# Extension classes are only called by bytecode that patches add, so R8 sees no uses of them.
# Keep everything except the Kotlin standard library, which R8 then trims to what extension code
# uses. Listing only your extension packages here would also shrink other libraries, but a package
# missing from that list is removed without any build error.
-keep class !kotlin.**,!kotlinx.**,** {
    *;
}

# The apps call the methods of Kotlin interfaces that extension code implements, such as invoke()
# of a lambda passed to Slack as a Function1, and R8 sees no call to them. Without this, R8 removes
# those methods from the interface and from the lambda, and the app crashes with an
# AbstractMethodError. Only the interfaces the extension still uses after shrinking are affected.
-keepclassmembers interface kotlin.**,kotlinx.** {
    *;
}
