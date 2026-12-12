package app.morphe.extension.shared.patches

import app.morphe.extension.shared.Logger
import java.lang.reflect.Field

/** Shows the "Pro" badge in the Bento account menu for genuine Google One accounts. */
object BentoDecorationPatch {
    private const val BADGE_TEXT = "Pro"
    private const val LEGACY_FIELD_NAME = "d"

    @Volatile private var isG1Field: Field? = null

    /** Returns the badge text for [accountObj], or null when it is not a Google One account. */
    @JvmStatic
    fun getBadgeText(accountObj: Any?): String? {
        if (accountObj == null) return null
        val isGoogleOne =
            runCatching { isGoogleOneAccount(accountObj) }
                .onFailure {
                    Logger.printException(
                        { "Error evaluating Google One status in Bento menu" },
                        it,
                    )
                }
                .getOrDefault(false)
        return if (isGoogleOne) BADGE_TEXT else null
    }

    // Bound at patch time by GmsCoreAvatar to the account's isG1Account boolean field.
    @JvmStatic
    @Suppress("FunctionOnlyReturningConstant") // the body is replaced at patch time
    private fun getBoundIsG1FieldName(): String = ""

    private fun isGoogleOneAccount(account: Any): Boolean {
        val field =
            isG1Field?.takeIf { it.declaringClass.isInstance(account) }
                ?: booleanField(account.javaClass, getBoundIsG1FieldName())
                ?: booleanField(account.javaClass, LEGACY_FIELD_NAME)
                ?: return false
        isG1Field = field
        return field.getBoolean(account)
    }

    private fun booleanField(type: Class<*>, name: String): Field? =
        name
            .takeIf { it.isNotEmpty() }
            ?.let { runCatching { type.getDeclaredField(it) }.getOrNull() }
            ?.takeIf { it.type == Boolean::class.javaPrimitiveType }
            ?.apply { isAccessible = true }
}
