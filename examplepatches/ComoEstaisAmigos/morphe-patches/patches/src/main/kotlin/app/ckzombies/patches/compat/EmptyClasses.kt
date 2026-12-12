package app.ckzombies.patches.compat

/** Every class of the OpenFeint SDK sits under this package. */
internal const val OPENFEINT_PACKAGE = "Lcom/openfeint/"

/**
 * How many classes of it Glu's v3.1.0 ships. [emptyDeadSdks] deletes all 319
 * after [GLU_OPENFEINT] no longer extends [OPENFEINT_DELEGATE].
 */
internal const val OPENFEINT_CLASSES = 319
