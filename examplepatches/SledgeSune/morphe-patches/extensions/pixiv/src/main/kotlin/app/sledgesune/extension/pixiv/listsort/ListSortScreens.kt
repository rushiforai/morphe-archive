package app.sledgesune.extension.pixiv.listsort

import android.app.Activity
import android.app.AlertDialog
import android.app.Application
import android.app.Instrumentation
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import app.sledgesune.extension.pixiv.DiscoveryFeedPatch
import app.sledgesune.extension.pixiv.listsort.ListSort.Options
import app.sledgesune.extension.pixiv.listsort.ListSort.Sort
import app.sledgesune.extension.pixiv.ui.Strings
import org.json.JSONObject

/** The "Sort" button on profiles, work lists and bookmark lists, and which list each of those screens shows. */
object ListSortScreens {
    private const val TAG = "ListSort"
    private const val OWN_BOOKMARKS = "jp.pxv.android.feature.collection.mybookmark.MyBookmarkActivity"
    private const val PROFILE = "jp.pxv.android.feature.userprofile.activity.UserProfileActivity"

    /** pixiv's screens with such a list, and which one the button is about. */
    private val SCREENS = mapOf(
        PROFILE to ListSort.WORKS,
        "jp.pxv.android.feature.userwork.activity.UserWorkActivity" to ListSort.WORKS,
        "jp.pxv.android.feature.userwork.activity.UserWorkWithoutProfileActivity" to ListSort.WORKS,
        OWN_BOOKMARKS to ListSort.BOOKMARKS,
        "jp.pxv.android.feature.collection.list.CollectionActivity" to ListSort.BOOKMARKS,
    )
    private val main = Handler(Looper.getMainLooper())

    /** What was picked, by list and user. Shared by a profile and its "see all" page; gone once both are closed. */
    private val picked = java.util.concurrent.ConcurrentHashMap<String, Options>()
    private val open = HashMap<Activity, TextView?>()
    /** The list screen in front, if one is. */
    @Volatile private var current: Activity? = null
    @Volatile private var openedAt = 0L

    /** Hook: Pixiv.onCreate. */
    @JvmStatic
    fun watch(app: Application) {
        app.registerActivityLifecycleCallbacks(object : Application.ActivityLifecycleCallbacks {
            override fun onActivityCreated(activity: Activity, state: Bundle?) {
                val list = activity.javaClass.name in SCREENS
                current = activity.takeIf { list }
                if (list) {
                    open[activity] = null
                    openedAt = System.currentTimeMillis()
                }
            }

            override fun onActivityResumed(activity: Activity) {
                current = activity.takeIf { it.javaClass.name in SCREENS } ?: return
                try {
                    if (open[activity] == null) {
                        open[activity] = addButton(activity)
                        if (activity.javaClass.name == PROFILE) showBookmarkCount(activity)
                    }
                } catch (t: Throwable) {
                    Log.e(TAG, "button", t)
                }
            }

            override fun onActivityDestroyed(activity: Activity) {
                if (current === activity) current = null
                if (activity.javaClass.name !in SCREENS) return
                open.remove(activity)
                if (open.isEmpty() && !activity.isChangingConfigurations) {
                    picked.clear()
                    ListSort.forget()
                }
            }

            override fun onActivityStarted(activity: Activity) = Unit
            override fun onActivityPaused(activity: Activity) = Unit
            override fun onActivityStopped(activity: Activity) = Unit
            override fun onActivitySaveInstanceState(activity: Activity, state: Bundle) = Unit
        })
    }

    /** The order and search for a list the app is asking for, or null to leave it alone. */
    internal fun optionsFor(kind: String, user: String?): Options? = current?.let { activity ->
        if (picked.isEmpty()) null else picked["$kind:${user ?: DiscoveryFeedPatch.appUserId(activity)}"]
    }

    /** A screen that is just opening may show a list read earlier; pulling down to refresh must not. */
    internal fun justOpened() = System.currentTimeMillis() - openedAt < 5000

    /** Works read so far, or null when done. */
    internal fun progress(count: Int?) = onButton { activity, button ->
        if (count == null) style(activity, button) else button.text = Strings.listSortLoading(count)
    }

    internal fun incomplete(count: Int) = onButton { activity, _ ->
        Toast.makeText(activity, Strings.listSortIncomplete(count), Toast.LENGTH_LONG).show()
    }

    private fun onButton(action: (Activity, TextView) -> Unit) {
        main.post {
            val activity = current ?: return@post
            open[activity]?.let { action(activity, it) }
        }
    }

    private fun keyOf(activity: Activity): String {
        // Your own bookmarks have no user in the intent.
        val user = activity.intent.getLongExtra("USER_ID", 0L).takeIf { it != 0L }?.toString()
            ?: DiscoveryFeedPatch.appUserId(activity)
        return "${SCREENS[activity.javaClass.name]}:$user"
    }

    private fun addButton(activity: Activity): TextView {
        val button = TextView(activity).apply {
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            maxWidth = activity.dp(260)
            minHeight = activity.dp(44)
            setPadding(activity.dp(18), 0, activity.dp(18), 0)
            elevation = activity.dp(6).toFloat()
            setTextColor(Color.WHITE)
            setOnClickListener { showDialog(activity) }
        }
        style(activity, button)
        val margin = activity.dp(20)
        activity.addContentView(button, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM or Gravity.END,
        ).apply { setMargins(margin, margin, margin, margin) })
        // Some of these screens draw behind the navigation bar, others don't. Known only once it is laid out.
        button.post {
            val decor = activity.window.decorView
            @Suppress("DEPRECATION")
            val bars = decor.rootWindowInsets?.systemWindowInsetBottom ?: 0
            val at = IntArray(2).also(button::getLocationInWindow)
            val covered = at[1] + button.height + margin - (decor.height - bars)
            if (covered > 0) {
                (button.layoutParams as ViewGroup.MarginLayoutParams).bottomMargin += covered
                button.requestLayout()
            }
        }
        return button
    }

    /**
     * "1,234 works" instead of "All" at the profile's bookmarks, like the headings above it. The server sends the
     * number of public ones, but the app drops it. There is none for novels.
     */
    private fun showBookmarkCount(activity: Activity) {
        val user = keyOf(activity).substringAfter(':')
        Thread {
            val count = try {
                JSONObject(DiscoveryFeedPatch.appApi(activity, "GET", "v1/user/detail?filter=for_android&user_id=$user", null))
                    .getJSONObject("profile").getInt("total_illust_bookmarks_public")
            } catch (t: Throwable) {
                Log.e(TAG, "bookmark count", t)
                return@Thread
            }
            main.post {
                val res = activity.resources
                fun id(type: String, name: String) = res.getIdentifier(name, type, activity.packageName)
                val heading = runCatching {
                    res.getString(id("string", "feature_userprofile_user_profile_collection_illust_manga"))
                }.getOrNull() ?: return@post
                val all = id("id", "read_more_text_view")
                val text = Strings.bookmarkCount(count)
                val root = activity.window.decorView
                fun update() {
                    val found = ArrayList<View>()
                    root.findViewsWithText(found, heading, View.FIND_VIEWS_WITH_TEXT)
                    for (label in found) {
                        val more = (label.parent as? ViewGroup)?.findViewById<TextView>(all) ?: continue
                        if (more.text.toString() != text) more.text = text
                    }
                }
                // The list writes "All" again whenever the heading scrolls back in.
                root.viewTreeObserver.addOnGlobalLayoutListener { update() }
                update()
            }
        }.start()
    }

    private fun style(activity: Activity, button: TextView) {
        val options = picked[keyOf(activity)]
        button.text = if (options == null) "⇅  ${Strings.listSort}" else "⇅  " + listOfNotNull(
            ListSort.nameOf(options.sort).takeIf { options.sort != Sort.PIXIV },
            options.query.takeIf { it.isNotEmpty() }?.let { "“$it”" },
        ).joinToString(" · ")
        button.background = GradientDrawable().apply {
            cornerRadius = activity.dp(22).toFloat()
            setColor(if (options == null) 0xD9333333.toInt() else 0xFF0096FA.toInt())
        }
    }

    private fun showDialog(activity: Activity) {
        val key = keyOf(activity)
        val now = picked[key] ?: Options()
        val search = EditText(activity).apply {
            hint = Strings.listSortSearch
            setSingleLine(true)
            imeOptions = EditorInfo.IME_ACTION_SEARCH
            setText(now.query)
        }
        val sorts = RadioGroup(activity)
        Sort.values().forEach { sort ->
            sorts.addView(RadioButton(activity).apply {
                id = sort.ordinal + 1
                text = ListSort.nameOf(sort)
                textSize = 16f
                minHeight = activity.dp(44)
            })
        }
        sorts.check(now.sort.ordinal + 1)
        val box = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(activity.dp(20), activity.dp(8), activity.dp(20), 0)
            addView(search)
            addView(sorts)
        }
        fun apply(options: Options) {
            if (options == now) return
            if (options == Options()) picked.remove(key) else picked[key] = options
            // Opened again, this one would forget Public/Private and its filters.
            val refreshed = activity.javaClass.name == OWN_BOOKMARKS && try {
                openedAt = System.currentTimeMillis()
                refresh(activity.window.decorView)
            } catch (t: Throwable) {
                Log.e(TAG, "refresh", t)
                false
            }
            if (refreshed) open[activity]?.let { style(activity, it) } else reopen(activity)
        }
        fun chosen() = Options(Sort.values()[sorts.checkedRadioButtonId - 1], search.text.toString().trim())
        val dialog = AlertDialog.Builder(activity)
            .setTitle(Strings.listSort)
            .setView(android.widget.ScrollView(activity).apply { addView(box) })
            .setPositiveButton(Strings.listSortApply) { _, _ -> apply(chosen()) }
            .setNegativeButton(Strings.aiCancel, null)
            .apply { if (now != Options()) setNeutralButton(Strings.listSortReset) { _, _ -> apply(Options()) } }
            .show()
        search.setOnEditorActionListener { _, _, _ ->
            dialog.dismiss()
            apply(chosen())
            true
        }
    }

    /** Does what pulling down does, on every list in [view]; false if there is none. */
    private fun refresh(view: View): Boolean {
        val setter = view.javaClass.methods.firstOrNull { it.name == "setOnRefreshListener" && it.parameterTypes.size == 1 }
            ?: return view is ViewGroup && (0 until view.childCount).map { refresh(view.getChildAt(it)) }.any { it }
        val type = setter.parameterTypes[0]
        val field = generateSequence<Class<*>>(view.javaClass) { it.superclass }
            .flatMap { it.declaredFields.asSequence() }.first { it.type == type }
        field.isAccessible = true
        val listener = field.get(view) ?: return false
        type.methods.single().apply { isAccessible = true }.invoke(listener)
        return true
    }

    /** Opens the same screen again in place: the only reload that works on profiles too. */
    private fun reopen(activity: Activity) {
        val again = Intent(activity.intent).setFlags(0)
        // Stay on the kind of work (illustrations, manga, novels) that was picked there; pixiv keeps it here.
        runCatching {
            val state = Bundle()
            Instrumentation().callActivityOnSaveInstanceState(activity, state)
            @Suppress("DEPRECATION")
            state.getSerializable("WORK_TYPE")?.let { again.putExtra("WORK_TYPE", it) }
        }
        activity.startActivity(again)
        activity.finish()
        @Suppress("DEPRECATION")
        activity.overridePendingTransition(0, 0)
    }

    private fun Activity.dp(value: Int) = Math.round(value * resources.displayMetrics.density)
}
