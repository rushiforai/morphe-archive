package io.github.forsigh.waze

/**
 * What the bundle wants to force, collected by the individual patches and applied centrally.
 *
 * Patches do NOT inject their own smali any more. Each one records its intent here; the single
 * `configOverridesPatch` emits ONE block per typed getter from the collected contents.
 *
 * Why this exists - stacking injections into one method corrupts the bytecode. A block's branch
 * targets are resolved when it is added, but inserting a later block at the same index shifts the
 * earlier one without relocating it. The result is branches pointing at the wrong instruction, which
 * the runtime verifier rejects (VerifyError: invalid branch target) and the app dies on startup.
 * Observed exactly: block two in com.waze.config.c.a() had every target off by the 12 code units of
 * the block inserted after it.
 */
internal object Overrides {

    /** `CONFIG_VALUE_*` Boolean keys and the value to force. */
    val booleans = LinkedHashMap<String, Boolean>()

    /** `CONFIG_VALUE_*` Long keys and the value to force. */
    val longs = LinkedHashMap<String, Long>()

    /**
     * Static methods `(Ljava/lang/Object;)Ljava/lang/Long;` the Long getter asks before anything
     * else, for values chosen at runtime rather than at patch time. A delegate gets the getter's
     * ConfigValue and returns null when it has no opinion, which falls through to the fixed values.
     */
    val longDelegates = mutableListOf<String>()

    /** `CONFIG_VALUE_*` String keys and the value to force. */
    val strings = LinkedHashMap<String, String>()

    /**
     * `CONFIG_VALUE_*` Boolean keys written into Waze's native config store instead of the Java
     * getter. Anything the native layer decides (camera sounds, alert policy) never calls the
     * getter, so a forced return value there is invisible to it.
     */
    val nativeBooleans = LinkedHashMap<String, Boolean>()

    /**
     * `CONFIG_VALUE_*` Long keys written into Waze's native config store with an absolute value.
     * The alert engine reads its policy natively, so a value forced only in the Java getter is
     * invisible to it - that is why alert distances looked dead on device.
     */
    val nativeLongs = LinkedHashMap<String, Long>()

    /** `CONFIG_VALUE_*` String keys written into the native config store. */
    val nativeStrings = LinkedHashMap<String, String>()

    /**
     * Which row asked for which keys, so the emitter can say per row what actually reached the
     * build. Without it every row prints "forced on" while a key this Waze build dropped is
     * skipped centrally and the message stays a claim.
     */
    val owners = LinkedHashMap<String, MutableSet<String>>()
}
