# The extension is only ever called from patched app bytecode, so R8 sees no
# entry points. Keep everything in the extension package (names included, as
# the patches reference these classes by name in smali).
-keep class app.morphe.extension.** { *; }
