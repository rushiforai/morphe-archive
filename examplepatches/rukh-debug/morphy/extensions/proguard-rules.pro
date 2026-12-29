# Minimal keep rules for Morphe extension DEX merging.
-dontwarn android.**
-dontwarn androidx.**
-dontobfuscate
-repackageclasses 'me.rukh.cardj.internal'

# Keep all rukhOS Car DJ extension classes and bridge interface methods referenced by injected smali.
-keep class me.rukh.ytm.cardj.** { *; }
-keep class me.rukh.waze.cardj.** { *; }
