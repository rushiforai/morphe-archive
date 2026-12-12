package app.morphe.extension.shared.settings

import android.content.Context
import android.util.TypedValue

/** Reads Photos' theme attributes by name, since their ids differ between Photos builds. */
internal object ThemeAttributes {
    /** The attribute's id in Photos, or 0 when this build does not have it. */
    @JvmStatic
    fun attrId(context: Context, name: String): Int =
        context.resources.getIdentifier(name, "attr", context.packageName)

    /** The colour the context's theme gives [name], or null when the theme does not set it. */
    @JvmStatic
    fun colour(context: Context, name: String): Int? {
        val id = attrId(context, name)
        val value = TypedValue()
        if (id == 0 || !context.theme.resolveAttribute(id, value, true)) {
            return null
        }
        return when {
            value.type in TypedValue.TYPE_FIRST_COLOR_INT..TypedValue.TYPE_LAST_COLOR_INT ->
                value.data
            value.resourceId != 0 -> runCatching { context.getColor(value.resourceId) }.getOrNull()
            else -> null
        }
    }

    /** The resource the context's theme gives [name], such as a style; 0 when it gives none. */
    @JvmStatic
    fun resource(context: Context, name: String): Int {
        val id = attrId(context, name)
        val value = TypedValue()
        return if (id != 0 && context.theme.resolveAttribute(id, value, true)) {
            value.resourceId
        } else {
            0
        }
    }

    @JvmStatic
    fun palette(context: Context): Map<PaletteRole, Int>? = PhotosPalette.resolve {
        colour(context, it)
    }
}
