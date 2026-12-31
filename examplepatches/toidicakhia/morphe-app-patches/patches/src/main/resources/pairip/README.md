# Universal PairIP patch data

The `Bypass PairIP (universal)` patch and the app-specific PairIP 2.x patches
(TV360, Scientific Calculator 991+) read per-package VM data from this
directory; the code that stubs PairIP 1.x/2.x entry points and restores the
VM-extracted bridge methods from the embedded startup asset is generic, and no
`vm-bridge.dex` resource needs to be bundled with a patch.

## `vm-strings/<packageName>.tsv`

One row for each static `String` field that a PairIP 2.x startup VM populated
at runtime. The file name is the app's package name (`packageName.tsv`) and
the format is:

```
L<class/descriptor>;<TAB><field name><TAB><base64(value)>
```

Base64 is used because the values contain tabs, newlines, quotes and
non-ASCII text.

### Capturing data for a new app

1. Install the stock Play/APKMirror build on a rooted device or emulator with
   Frida 16 and a running `frida-server`.
2. List the PairIP string holder classes from the APK: classes that extend
   `java.lang.Object`, declare no methods, and only have `public static`
   `String` fields with no initial value. RePairip's `frida/JunkClasses.java`
   prints them as descriptors.
3. While the app is running normally, read the static fields of those classes
   with Frida and write each non-null value as a base64 row into
   `patches/src/main/resources/pairip/vm-strings/<packageName>.tsv`.
4. Rebuild the bundle (`./gradlew :patches:buildAndroid`).

Without the file the universal patch still stubs PairIP and restores the VM
bridge methods, but it refuses to patch an app whose uninitialized VM string
holders would stay `null`.
