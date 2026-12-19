# Every extension class and member stays whole, on purpose. The patches rewrite extension stubs at patch time
# (HostScreens.originalBuild() returns "" until the patch fills it in, and WholePatchTest's intendedWrites lists the
# rest, static values included). R8 would inline those bodies and propagate those values into their callers unless
# each one is kept, and the patch would still find and rewrite its copy, so a stub missing from a narrower list
# turns a feature off with every test green. The dex is all extension code, so narrowing would save little.
-keep class app.hushmessenger.extension.** { *; }
-dontobfuscate
# Messenger itself ships these when the patch merges the extension in.
-dontwarn com.facebook.rsys.**
