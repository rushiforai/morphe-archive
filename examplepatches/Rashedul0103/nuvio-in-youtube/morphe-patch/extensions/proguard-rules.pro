-keep class app.tubestream.extension.stremio.** { *; }
-keepclassmembers class app.tubestream.extension.stremio.** { *; }
-repackageclasses 'app.tubestream.extension.stremio.internal'
-allowaccessmodification
-keepattributes Signature, *Annotation*
-dontwarn androidx.media3.**
# Loaded by name from DefaultMediaSourceFactory; keep them, but renamed (R8 rewrites the names)
-keep,allowobfuscation class androidx.media3.exoplayer.hls.HlsMediaSource$Factory {
    <init>(androidx.media3.datasource.DataSource$Factory);
}
-keep,allowobfuscation class androidx.media3.exoplayer.dash.DashMediaSource$Factory {
    <init>(androidx.media3.datasource.DataSource$Factory);
}
