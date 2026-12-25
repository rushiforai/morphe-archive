-dontobfuscate
-dontoptimize
-keepattributes *

-keep class !kotlin.**,!kotlinx.**,** {
    *;
}
