package app.morphe.extension.shared

import android.annotation.SuppressLint
import android.content.Context

/** Looks up the app's resources by name, for resources patches add at patch time. */
object ResourceUtils {
    // The id Resources.getIdentifier returns for no resource; callers test against it.
    private const val NO_RESOURCE = 0

    /** The resource id, or 0 if there is none or no context yet. Null [type] searches all types. */
    @JvmStatic
    fun getIdentifier(type: ResourceType?, name: String): Int {
        val context = activityOrContext()
        if (context == null) {
            logMissing(type, name)
            return NO_RESOURCE
        }
        return getIdentifier(context, type, name)
    }

    /** The resource id, or 0 if there is none. Null [type] searches all types. */
    @JvmStatic
    fun getIdentifier(context: Context, type: ResourceType?, name: String): Int =
        find(context, type, name) ?: NO_RESOURCE

    /** The string resource [name], or [name] itself if there is none. */
    @JvmStatic
    fun getString(name: String): String {
        val context = activityOrContext()
        val id = context?.let { find(it, ResourceType.STRING, name) }
        if (context == null || id == null) {
            logMissing(ResourceType.STRING, name)
            return name
        }
        return context.getString(id)
    }

    // Resources added by patches have no R constant, so they are found by name.
    @SuppressLint("DiscouragedApi")
    private fun find(context: Context, type: ResourceType?, name: String): Int? =
        runCatching { context.resources.getIdentifier(name, type?.type, context.packageName) }
            .onFailure { logMissing(type, name) }
            .getOrNull()
            ?.takeIf { it != NO_RESOURCE }

    private fun logMissing(type: ResourceType?, name: String) {
        Logger.printException { "R.${type?.type}.$name is null" }
    }

    private fun activityOrContext(): Context? = Utils.getActivity() ?: Utils.getContext()
}
