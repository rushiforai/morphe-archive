# Keep Shizuku's AIDL and dependencies separate from the main ChMate MPE.
-repackageclasses app.morphe.extension.shizuku.isolated

-keep class app.morphe.extension.shizuku.migration.** { *; }

-keep class rikka.shizuku.** { *; }
-keep class rikka.sui.** { *; }
