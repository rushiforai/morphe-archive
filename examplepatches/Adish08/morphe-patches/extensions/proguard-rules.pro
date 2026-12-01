# Keep patch entry points and anything reached only by name from the patcher.
-keep class app.adish.patches.** { *; }
-keep class app.one4wall.patches.** { *; }
-keepnames class app.morphe.patcher.** { *; }
