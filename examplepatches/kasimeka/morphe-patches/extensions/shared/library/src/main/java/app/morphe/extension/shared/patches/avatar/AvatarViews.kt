package app.morphe.extension.shared.patches.avatar

import android.app.Activity
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import app.morphe.extension.shared.Logger
import java.util.Collections
import java.util.WeakHashMap
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.min

/** Finds avatar discs in Photos' views and draws avatars into them. */
internal object AvatarViews {
    private const val PHOTOS_PACKAGE = "com.google.android.apps.photos"
    private const val ROW_DEPTH = 4
    private const val MAX_CHILD_DEPTH = 3
    private const val MAX_AVATAR_PX = 150

    private val rowDiscIdNames =
        listOf(
            "og_bento_available_account_avatar",
            "account_avatar",
            "account_header_avatar",
            "account_particle_disc_item",
            "og_apd_internal_image_view",
        )
    private val childDiscIdNames =
        listOf(
            "og_bento_available_account_avatar",
            "account_avatar",
            "photos_settings_account_avatar",
            "photos_settings_account_adapter_avatar",
            "og_apd_internal_image_view",
        )

    private val resIds = ConcurrentHashMap<String, Int>()
    private val applied: MutableMap<ImageView, AppliedAvatar> =
        Collections.synchronizedMap(WeakHashMap())

    /** The view id named [name] in this app's or Photos' package; found ids are cached. */
    fun resId(activity: Activity, name: String): Int? {
        resIds[name]?.let {
            return it
        }
        val resources = activity.resources
        // getIdentifier answers 0 for a name the package lacks.
        return sequenceOf(activity.packageName, PHOTOS_PACKAGE)
            .map { resources.getIdentifier(name, "id", it) }
            .firstOrNull { it != 0 }
            ?.also { resIds[name] = it }
    }

    /** Forgets what was drawn, so the next refresh redraws every disc (after an account switch). */
    fun forgetApplied() {
        applied.clear()
    }

    /** Close buttons, chevrons, toggles and views tagged `no_avatar` never get an avatar. */
    fun isExcluded(activity: Activity, view: View): Boolean =
        hasExcludedId(activity, view) ||
            view.contentDescription?.let { isExcludedDescription(it) } == true ||
            selfAndAncestors(view).any { isNoAvatarTag(it.tag) }

    /** Draws [bitmap] into [view], or into the image views inside it. */
    fun setAvatar(activity: Activity, view: View, bitmap: Bitmap) {
        if (isExcluded(activity, view)) return
        val targets =
            when (view) {
                is ImageView -> listOf(view)
                is ViewGroup -> imageViewsIn(activity, view)
                else -> emptyList()
            }
        val sourceHash = bitmap.hashCode()
        targets
            .filterNot { isExcluded(activity, it) || isShowing(it, sourceHash) }
            .forEach { show(it, bitmap, sourceHash) }
    }

    /** The avatar disc in the account row that holds [emailView], searching up to four parents. */
    fun findRowDisc(activity: Activity, emailView: TextView): View? {
        val rowIds = rowDiscIdNames.mapNotNull { resId(activity, it) } + android.R.id.icon
        val search =
            DiscSearch(
                activity,
                emailView,
                childDiscIdNames.mapNotNull { resId(activity, it) }.toSet() + android.R.id.icon,
            )
        return viewGroupAncestors(emailView, ROW_DEPTH).firstNotNullOfOrNull { row ->
            rowIds.firstNotNullOfOrNull { id ->
                row.findViewById<View>(id)?.takeUnless { isExcluded(activity, it) }
            } ?: avatarLikeChild(search, row, 0)
        }
    }

    /** Every text view under [root], depth first. */
    fun textViews(root: View): List<TextView> =
        when (root) {
            is TextView -> listOf(root)
            is ViewGroup -> root.childViews().flatMap { textViews(it) }
            else -> emptyList()
        }

    /** The text views under [root] whose text or description holds an email. */
    fun emailTextViews(root: View): List<TextView> =
        textViews(root).filter {
            extractEmail(it.text) != null || extractEmail(it.contentDescription) != null
        }

    /** [view] and its parents, nearest first. */
    fun selfAndAncestors(view: View): Sequence<View> = generateSequence(view) { it.parent as? View }

    /** Up to [limit] parents of [view], stopping at the first that is not a view group. */
    fun viewGroupAncestors(view: View, limit: Int): Sequence<ViewGroup> =
        generateSequence(view.parent as? ViewGroup) { it.parent as? ViewGroup }.take(limit)

    private fun hasExcludedId(activity: Activity, view: View): Boolean {
        val id = view.id
        if (id == 0 || id == View.NO_ID) return false
        return id == resId(activity, "og_bento_toolbar_close_button") ||
            id == resId(activity, "og_collapsed_chevron") ||
            runCatching { isExcludedEntryName(activity.resources.getResourceEntryName(id)) }
                .getOrDefault(false)
    }

    private fun imageViewsIn(activity: Activity, group: ViewGroup): List<ImageView> =
        group
            .childViews()
            .filterNot { isExcluded(activity, it) }
            .flatMap { child ->
                when (child) {
                    is ImageView -> listOf(child)
                    is ViewGroup -> imageViewsIn(activity, child)
                    else -> emptyList()
                }
            }

    private fun isShowing(target: ImageView, sourceHash: Int): Boolean {
        val last = applied[target] ?: return false
        val drawn = (target.drawable as? BitmapDrawable)?.bitmap
        return last.sourceHash == sourceHash && drawn === last.shown
    }

    private fun show(target: ImageView, bitmap: Bitmap, sourceHash: Int) {
        val size = min(target.width, target.height)
        val scaled =
            if (size > 0 && (bitmap.width != size || bitmap.height != size)) {
                Bitmap.createScaledBitmap(bitmap, size, size, true)
            } else {
                bitmap
            }
        target.scaleType = ImageView.ScaleType.FIT_CENTER
        target.setImageDrawable(BitmapDrawable(target.resources, scaled))
        if (target.foreground != null) target.foreground = null
        target.visibility = View.VISIBLE
        applied[target] = AppliedAvatar(sourceHash, scaled)
        Logger.printDebug {
            "Applied avatar on ${target.javaClass.simpleName} (viewId=${target.id}, " +
                "size=${target.width}x${target.height}, bmp=${bitmap.width}x${bitmap.height}, " +
                "hash=$sourceHash)"
        }
    }

    private fun avatarLikeChild(search: DiscSearch, group: ViewGroup, depth: Int): View? {
        if (depth > MAX_CHILD_DEPTH) return null
        return group
            .childViews()
            .asSequence()
            .filter { it !== search.emailView && !isExcluded(search.activity, it) }
            .firstNotNullOfOrNull { avatarCandidate(search, it, depth) }
    }

    private fun avatarCandidate(search: DiscSearch, child: View, depth: Int): View? {
        val className = child.javaClass.name
        return when {
            "Disc" in className || "Avatar" in className -> child
            child.id != 0 && child.id in search.avatarIds -> child
            child is ImageView -> child.takeIf { isSmall(it) }
            child is ViewGroup -> avatarLikeChild(search, child, depth + 1)
            else -> null
        }
    }

    private fun isSmall(view: View): Boolean {
        // Not laid out yet counts as small.
        val width = view.width
        val height = view.height
        return width == 0 || height == 0 || width <= MAX_AVATAR_PX && height <= MAX_AVATAR_PX
    }

    private fun ViewGroup.childViews(): List<View> = List(childCount) { getChildAt(it) }
}

private data class AppliedAvatar(val sourceHash: Int, val shown: Bitmap)

private data class DiscSearch(
    val activity: Activity,
    val emailView: View,
    val avatarIds: Set<Int>,
)
