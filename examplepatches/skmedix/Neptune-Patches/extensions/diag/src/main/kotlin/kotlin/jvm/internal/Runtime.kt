@file:Suppress("unused", "NOTHING_TO_INLINE")

package kotlin.jvm.internal

/**
 * The Kotlin runtime calls the compiler adds to Venus extensions: null checks, `==` on objects, and the boxes for
 * local variables a lambda changes. Discord's R8 renames its own copy of the Kotlin runtime, so these names don't
 * exist in the app; this extension supplies them. Every Venus feature depends on Venus settings, which brings this
 * extension, so they're always there. VerifyApk fails if an extension calls one that's missing.
 */
object Intrinsics {
    @JvmStatic
    fun checkNotNull(value: Any?) {
        if (value == null) throw NullPointerException()
    }

    @JvmStatic
    fun checkNotNull(value: Any?, message: String?) {
        if (value == null) throw NullPointerException(message)
    }

    @JvmStatic
    fun checkNotNullExpressionValue(value: Any?, expression: String?) {
        if (value == null) throw NullPointerException("$expression must not be null")
    }

    @JvmStatic
    fun checkNotNullParameter(value: Any?, name: String?) {
        if (value == null) throw NullPointerException("Parameter specified as non-null is null: $name")
    }

    @JvmStatic
    fun areEqual(first: Any?, second: Any?): Boolean = if (first == null) second == null else first.equals(second)
}

class Ref private constructor() {
    class ObjectRef<T> {
        @JvmField var element: T? = null
    }

    class BooleanRef {
        @JvmField var element: Boolean = false
    }

    class IntRef {
        @JvmField var element: Int = 0
    }

    class LongRef {
        @JvmField var element: Long = 0
    }
}
