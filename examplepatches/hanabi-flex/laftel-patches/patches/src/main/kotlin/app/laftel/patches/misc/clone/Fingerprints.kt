package app.laftel.patches.misc.clone

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

/**
 * Matches `com.reactnativekeysjsi.KeysModule.getPublicKeys()` (react-native-keys, not obfuscated).
 *
 * It loads `getPackageName() + ".BuildConfig"` by reflection unless a `build_config_package` string
 * resource exists (Laftel has none). In a clone that class name does not exist, the public key map
 * comes back empty, and the JS env schema (zod) throws while the bundle loads: the app crashes at
 * start ("ReactConfig: Could not find BuildConfig class", findings 2026-12-19-clone-app §5).
 *
 * Filter 1 is the `Class.forName(String)` call that receives the built class name.
 */
internal object KeysModuleGetPublicKeysFingerprint : Fingerprint(
    definingClass = "Lcom/reactnativekeysjsi/KeysModule;",
    name = "getPublicKeys",
    returnType = "Ljava/util/Map;",
    parameters = listOf(),
    filters = listOf(
        string(".BuildConfig"),
        methodCall(definingClass = "Ljava/lang/Class;", name = "forName"),
    ),
)
