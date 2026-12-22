# R8 rules shared by all extensions (applied in settings.gradle.kts).

-dontoptimize
-keepattributes *

# Extension classes are only called by bytecode that patches add, so R8 sees no uses of them.
# Keep everything except the Kotlin standard library and Bouncy Castle, which R8 then trims to what
# extension code uses. Listing only your extension packages here would also shrink other libraries, but a package
# missing from that list is removed without any build error.
#
# The extension packs that trimmed copy because the app's own standard library cannot stand in for
# it: the app's R8 kept only the classes the app uses and renamed them and their members, with other
# names in every release.
-keep class !kotlin.**,!kotlinx.**,!org.bouncycastle.**,** {
    *;
}

# A kept class keeps its name and its members' names, so R8 renames only the Kotlin standard library
# and Bouncy Castle, and moves them into a package of the extension's own. A few of the app's standard library classes
# still have their names (kotlin.Lazy, kotlin.jvm.functions.Function1), with members renamed, and
# for a class both have the patcher keeps the app's. In its own package, none of the extension's
# copy meets one of the app's.
-repackageclasses app.crack.extension.kotlin

# React Native classes come from the app; the extension only compiles against them.
-dontwarn com.facebook.react.**
