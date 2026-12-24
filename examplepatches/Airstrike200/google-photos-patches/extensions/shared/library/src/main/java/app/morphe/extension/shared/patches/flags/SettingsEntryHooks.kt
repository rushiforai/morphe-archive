package app.morphe.extension.shared.patches.flags

import android.app.Activity
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.widget.FrameLayout
import android.widget.TextView
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.Utils
import app.morphe.extension.shared.patches.PhenotypeFlagManager
import app.morphe.extension.shared.patches.PhotosModelSeeder
import app.morphe.extension.shared.settings.MorpheSettingsScreen
import app.morphe.extension.shared.settings.MorpheUiPrimitives
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme

/** The hooks that turn Photos' Internal settings item into the Morphe settings entry. */
internal object SettingsEntryHooks {
    @Volatile private var runtimeInternalId: StringId? = null

    /** Photos' Settings screen is opening: learn the Internal item's id and colour the window. */
    fun onSettingsCreated(activity: Activity) {
        if (!activity.isUsable()) {
            return
        }
        if (internalStringId() == null) {
            lookUpId(activity, SettingsEntryRules.INTERNAL_STRING_NAME, "string")?.let {
                runtimeInternalId = StringId.from(it)
            }
        }
        activity.runOnUiThread {
            MorpheUiPrimitives.applyWindowChrome(activity.window, Theme.get(activity))
        }
    }

    /** The text for string [resId]: "Morphe" for the Internal item, null to let Photos decide. */
    fun resolveString(resId: Int): String? =
        when (val lookup = SettingsEntryRules.lookup(resId, internalStringId())) {
            is StringLookup.Answer -> lookup.text
            is StringLookup.ByName -> resolveByName(lookup.id)
        }

    /** Photos' Internal screen is opening: show Morphe's settings in it instead. */
    fun onInternalCreated(activity: Activity) {
        if (!activity.isUsable()) {
            return
        }
        activity.runOnUiThread {
            hideActionBars(activity)
            MorpheUiPrimitives.applyWindowChrome(activity.window, Theme.get(activity))
            val root = MorpheSettingsScreen.createRootView(activity) { activity.finish() }
            val content: FrameLayout? = activity.findViewById(android.R.id.content)
            if (content == null) {
                activity.setContentView(root)
            } else {
                content.removeAllViews()
                content.addView(
                    root,
                    FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                    ),
                )
            }
        }
    }

    /**
     * Photos' About screen is opening: long-pressing its version line opens the AI model manager.
     */
    fun onAboutCreated(activity: Activity) {
        if (!activity.isUsable()) {
            return
        }
        activity.runOnUiThread {
            val decor = activity.window.decorView
            decor.viewTreeObserver.addOnGlobalLayoutListener(
                object : ViewTreeObserver.OnGlobalLayoutListener {
                    override fun onGlobalLayout() {
                        if (attachModelManager(activity, decor)) {
                            decor.viewTreeObserver.removeOnGlobalLayoutListener(this)
                        }
                    }
                }
            )
        }
    }

    private fun internalStringId(): StringId? =
        StringId.from(PhenotypeFlagManager.getBoundInternalStringResId()) ?: runtimeInternalId

    private fun resolveByName(id: StringId): String? {
        val context = Utils.getContextOrNull() ?: return null
        val name = runCatching { context.resources.getResourceEntryName(id.value) }.getOrNull()
        if (name != SettingsEntryRules.INTERNAL_STRING_NAME) {
            return null
        }
        runtimeInternalId = id
        return SettingsEntryRules.ENTRY_TITLE
    }

    private fun hideActionBars(activity: Activity) {
        activity.actionBar?.hide()
        runCatching {
            // AppCompat's bar is only reachable by reflection: the extension does not link
            // AppCompat.
            val bar = activity.javaClass.getMethod("getSupportActionBar").invoke(activity)
            bar?.javaClass?.getMethod("hide")?.invoke(bar)
        }
        val containerId =
            PhenotypeFlagManager.getBoundActionBarContainerId().takeIf { it != 0 }
                ?: lookUpId(activity, "action_bar_container", "id")
        containerId?.let {
            val container: View? = activity.findViewById(it)
            container?.visibility = View.GONE
        }
    }

    @Suppress("DiscouragedApi")
    private fun lookUpId(activity: Activity, name: String, type: String): Int? =
        runCatching { activity.resources.getIdentifier(name, type, activity.packageName) }
            .getOrNull()
            ?.takeIf { it != 0 }

    private fun attachModelManager(activity: Activity, view: View): Boolean =
        when (view) {
            is TextView -> isVersionLine(view).also { if (it) attachTo(activity, view) }
            is ViewGroup ->
                (0 until view.childCount)
                    .map { attachModelManager(activity, view.getChildAt(it)) }
                    .any { it }
            else -> false
        }

    private fun isVersionLine(view: TextView): Boolean =
        view.text?.let { SettingsEntryRules.isVersionText(it.toString()) } == true

    private fun attachTo(activity: Activity, version: TextView) {
        val openManager = View.OnLongClickListener {
            PhotosModelSeeder.showModelManagerDialog(activity)
            true
        }
        val parent = version.parent as? View
        listOfNotNull(version, parent, parent?.parent as? View).forEach {
            it.setOnLongClickListener(openManager)
        }
        Logger.printInfo { "Attached the AI model manager to the version line: ${version.text}" }
    }

    private fun Activity.isUsable(): Boolean = !isFinishing && !isDestroyed
}
