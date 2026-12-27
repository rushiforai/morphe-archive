package app.morphe.extension.chmate

import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.os.Bundle
import java.util.WeakHashMap
import java.util.Locale
import java.lang.reflect.Proxy

/** Bridges the stock preference index with Haiagaru's existing setting editors. */
object NativeSettingsPage {
    private const val STOCK = "jp.syoboi.a2chMate.activity.SettingActivity"
    private const val XML = "haiagaru_settings_index"
    private const val PREFIX = "haiagaru.settings."
    private const val CONTENT = PREFIX + "content"
    private const val CATEGORY = PREFIX + "category"
    const val CATEGORY_QUERY = PREFIX + "categoryQuery"
    private const val HIGHLIGHT = PREFIX + "highlight"
    internal const val DETAILS = "DETAILS"
    private val detailsGroup = SettingsGroup("設定の詳細表示", "Detailed settings",
        "", "", SettingsArea.APP, DETAILS)
    private val details = WeakHashMap<Any, NativeSettingsCategory>()
    private val nativeHosts = WeakHashMap<Activity, Unit>()
    private val searchCleanup = WeakHashMap<Activity, Application.ActivityLifecycleCallbacks>()

    private val homeRefreshHandler = android.os.Handler(android.os.Looper.getMainLooper())
    private val homeRefresh = Runnable { Haiagaru.settingsClosed() }

    internal fun scheduleHomeRefresh() {
        homeRefreshHandler.removeCallbacks(homeRefresh)
        homeRefreshHandler.postDelayed(homeRefresh, 300)
    }

    private fun trackSearchBar(host: Activity) {
        if (searchCleanup.containsKey(host)) return
        val callback = object : Application.ActivityLifecycleCallbacks {
            override fun onActivityCreated(activity: Activity, state: Bundle?) = Unit
            override fun onActivityStarted(activity: Activity) = Unit
            override fun onActivityResumed(activity: Activity) = Unit
            override fun onActivityPaused(activity: Activity) = Unit
            override fun onActivityStopped(activity: Activity) = Unit
            override fun onActivitySaveInstanceState(activity: Activity, state: Bundle) = Unit
            override fun onActivityDestroyed(activity: Activity) {
                if (activity !== host) return
                NativeSettingsSearchBar.remove(host)
                host.application.unregisterActivityLifecycleCallbacks(this)
                searchCleanup.remove(host)
            }
        }
        searchCleanup[host] = callback
        host.application.registerActivityLifecycleCallbacks(callback)
    }

    private fun selected(host: Activity): SettingsGroup? {
        val source = host.intent.getStringExtra(CATEGORY) ?: return null
        return if (source == DETAILS) detailsGroup else settingsGroups().firstOrNull { it.source == source }
    }

    internal fun title(source: String, english: Boolean): String =
        (if (source == DETAILS) detailsGroup else settingsGroups().first { it.source == source }).title(english)

    @JvmStatic
    fun indexResource(context: Context): Int = context.resources.getIdentifier(XML, "xml", context.packageName)

    @JvmStatic
    fun indexIntent(activity: Activity): Intent = Intent().setClassName(activity, STOCK)
        .putExtra("preferenceXml", indexResource(activity))

    @JvmStatic
    fun categoryIntent(activity: Activity, source: String, label: String): Intent =
        editorIntent(activity).putExtra(CATEGORY, source).putExtra(HIGHLIGHT, label)

    fun categoryIntent(activity: Activity, source: String, label: String, query: String): Intent =
        categoryIntent(activity, source, label).putExtra(CATEGORY_QUERY, query)

    private fun editorIntent(activity: Activity): Intent = indexIntent(activity).putExtra(CONTENT, true)

    private fun activity(context: Context): Activity? {
        var current = context
        while (current is ContextWrapper) {
            if (current is Activity) return current
            val base = current.baseContext ?: return null
            if (base === current) return null
            current = base
        }
        return null
    }

    private fun english(activity: Activity): Boolean = SettingsLanguage.text(
        activity.getSharedPreferences(WacchoiSearchOptions.PREFS, 0).getString("settingsLanguage", "ja"),
        Locale.getDefault(), "ja", "en"
    ) == "en"

    @JvmStatic fun checkbox242(prefs: android.content.SharedPreferences, key: String): android.content.SharedPreferences =
        StockSettings242.checkbox(prefs, key)

    @JvmStatic fun categoryModel242(screen: Any, model: Any) = StockSettings242.model(screen, model)
    @JvmStatic fun categoryList242(model: Any, state: Any) = StockSettings242.list(model, state)

    @JvmStatic fun bind191(fragment: Any, screen: Any) = bindIndex(fragment, screen, 191)
    @JvmStatic fun bind226(fragment: Any, screen: Any) = bindIndex(fragment, screen, 226)
    @JvmStatic fun bind242(fragment: Any, screen: Any) = bindIndex(fragment, screen, 242)

    private fun bindIndex(fragment: Any, screen: Any, version: Int) {
        val host = try { fragment.javaClass.getMethod("getActivity").invoke(fragment) as? Activity }
            catch (error: ReflectiveOperationException) { Log.w("Haiagaru", "Could not resolve settings activity", error); null }
            ?: return
        if (!ownsPage(fragment, host)) return
        trackSearchBar(host)
        try {
            val category = selected(host)
            if (category != null) {
                val en = english(host)
                val context = fragment.javaClass.getMethod("getContext").invoke(fragment) as? Context ?: host
                val detail = NativeSettingsCategory(host, context, screen, version, fragment, category.source,
                    host.intent.getStringExtra(HIGHLIGHT).orEmpty(), en)
                detail.bind(category.title(en))
                details[fragment] = detail
                nativeHosts[host] = Unit
                return
            }
            val loader = host.classLoader
            val preference = loader.loadClass("androidx.preference.Preference")
            val group = loader.loadClass("androidx.preference.PreferenceGroup")
            val find = group.getMethod(when (version) { 191 -> "a"; 226 -> "b"; else -> "e" }, CharSequence::class.java)
            val setTitle = preference.getMethod(if (version == 242) "b" else "e", CharSequence::class.java)
            val setSummary = preference.getMethod(if (version == 191) "c" else "d", CharSequence::class.java)
            val setIntent = preference.getMethod(when (version) { 191 -> "HQ_"; 226 -> "a"; else -> "d" }, Intent::class.java)
            val en = english(host)
            fun row(key: String, title: String, summary: String? = null, intent: Intent? = null): Any {
                val target = checkNotNull(find.invoke(screen, PREFIX + key)) { "Missing Haiagaru preference $key" }
                setTitle.invoke(target, title)
                if (summary != null) setSummary.invoke(target, summary)
                if (intent != null) setIntent.invoke(target, intent)
                return target
            }
            fun action(key: String, title: String, summary: String, callback: () -> Unit) {
                val target = row(key, title, summary)
                val listenerName = when (version) {
                    191 -> "setContentView"
                    226 -> "ComponentActivity"
                    else -> "IconCompatParcelizer"
                }
                val listenerType = loader.loadClass("androidx.preference.Preference\$$listenerName")
                val listenerSetter = preference.getMethod(when (version) { 191 -> "a"; 226 -> "c"; else -> "e" }, listenerType)
                val listener = Proxy.newProxyInstance(loader, arrayOf(listenerType)) { proxy, method, args ->
                    when (method.name) {
                        "hashCode" -> System.identityHashCode(proxy)
                        "equals" -> proxy === args?.firstOrNull()
                        "toString" -> "HaiagaruSettingsAction:$key"
                        else -> {
                            try { if (!host.isFinishing && !host.isDestroyed) callback() }
                            catch (error: Throwable) { Log.e("Haiagaru", "Settings action failed: $key", error) }
                            true
                        }
                    }
                }
                listenerSetter.invoke(target, listener)
            }
            row("version", "Haiagaru", "Patch ${BuildConfig.HAIAGARU_VERSION}")
            row("quick", if (en) "Other" else "その他")
            action("appearance", if (en) "Settings interface" else "設定画面の表示方式",
                SettingsAppearance.summary(host)) {
                SettingsAppearance.choose(host) {
                    if (SettingsAppearance.usesHaiagaru(host)) showHaiagaruFromIndex(host)
                    else row("appearance", if (en) "Settings interface" else "設定画面の表示方式",
                        SettingsAppearance.summary(host))
                }
            }
            action("preset", if (en) "Choose a preset" else "プリセットを選び直す",
                if (en) "Recommended or ads-only setup" else "おすすめ構成または広告削除だけの構成を選びます") {
                MinimalSetup.choose(host)
            }
            action("updates", if (en) "Haiagaru update history" else "Haiagaru更新履歴",
                if (en) "Changes by version and added options" else "バージョンごとの変更点と追加機能を確認します") {
                UpdateHistory.show(host)
            }
            action("share", if (en) "Share settings" else "設定を共有",
                if (en) "Create a settings link or file" else "設定リンクまたは設定ファイルを作成します") {
                SettingsProfiles.shareChoices(host)
            }
            action("import", if (en) "Load settings" else "設定を読み込む",
                if (en) "Restore from a link or .haiagaru file" else "設定リンクまたは.haiagaruファイルから復元します") {
                SettingsImportActivity.chooseFile(host)
            }
            action("support", if (en) "Support board" else "サポート板",
                if (en) "Open the Haiagaru support thread" else "Haiagaruのサポートスレッドを開きます") {
                SettingsSupport.showGuide(host)
            }
            action("faq", if (en) "Frequently asked questions" else "よくある質問",
                if (en) "Open the FAQ in the app" else "GitHubのFAQをアプリ内で開きます") {
                host.startActivity(SettingsSupport.faqIntent(host))
            }
            if (SettingsAppearance.usesHaiagaru(host)) return
            val context = fragment.javaClass.getMethod("getContext").invoke(fragment) as? Context ?: host
            val detail = NativeSettingsCategory(host, context, screen, version, fragment, DETAILS, "", en,
                rootPage = true)
            detail.bind(if (en) "Haiagaru settings" else "Haiagaru設定")
            details[fragment] = detail
            nativeHosts[host] = Unit
        } catch (error: ReflectiveOperationException) {
            Log.e("Haiagaru", "Could not bind the native settings page", error)
        } catch (error: IllegalStateException) {
            Log.e("Haiagaru", "Native settings page resources changed", error)
        }
    }

    private fun showHaiagaruFromIndex(host: Activity) {
        // On 191, leaving the native page can finish its host. Launch the
        // replacement first so the host can safely remove the old index.
        val selected = selected(host)?.source
        SettingsAppearance.openHaiagaru(host, replacingNativeIndex = true)
        if (host.intent.getIntExtra("preferenceXml", 0) == indexResource(host)) host.finish()
        else host.onBackPressed()
    }

    /** Handle ChMate's action-bar Up button on our embedded search/category pages. */
    @JvmStatic
    fun handleUp(activity: Activity, item: android.view.MenuItem): Boolean {
        if (item.itemId != android.R.id.home) return false
        val intent = activity.intent ?: return false
        if (intent.getIntExtra("preferenceXml", 0) != indexResource(activity) ||
            !intent.getBooleanExtra(CONTENT, false)) return false
        activity.finish()
        return true
    }

    @JvmStatic fun prepareLegacyEditor191(host: Activity) = prepareLegacyEditor(host, 191)
    @JvmStatic fun prepareLegacyEditor226(host: Activity) = prepareLegacyEditor(host, 226)

    private fun prepareLegacyEditor(host: Activity, version: Int) {
        if (!host.intent.getBooleanExtra(CONTENT, false)) return
        android.os.Handler(android.os.Looper.getMainLooper()).post {
            val content = host.findViewById<ViewGroup>(android.R.id.content) ?: return@post
            if (host.isFinishing || host.isDestroyed) return@post
            if (selected(host) != null) {
                // The legacy tablet route sometimes chooses the settings index
                // instead of the requested XML. Use the same stock page fragment.
                if (host !in nativeHosts) {
                    if (!installLegacyDetail(host, content, version)) mountEditor(host, content)
                }
            } else if (content.findViewWithTag<View>(PREFIX + "editor") == null) mountEditor(host, content)
        }
    }

    private fun installLegacyDetail(host: Activity, content: ViewGroup, version: Int): Boolean {
        return try {
            val old = version == 191
            val fragmentType = host.classLoader.loadClass("androidx.fragment.app.Fragment")
            val type = host.classLoader.loadClass(if (old) "o.pja" else "jp.syoboi.a2chMate.ui.setting.SettingPageFragment")
            val page = type.getConstructor().newInstance()
            fragmentType.getMethod("setArguments", Bundle::class.java).invoke(page,
                Bundle().apply { putInt("layoutId", indexResource(host)) })
            val manager = host.javaClass.getMethod(if (old) "o" else "n").invoke(host)
            val transaction = manager.javaClass.getMethod("e").invoke(manager)
            val transactionClass = host.classLoader.loadClass(if (old) "o.trimTrailingFrom" else "o.setClickDestinationBackupUri")
            val replace = transactionClass.getDeclaredMethod(if (old) "e" else "d", Int::class.javaPrimitiveType,
                fragmentType, String::class.java, Int::class.javaPrimitiveType).apply { isAccessible = true }
            val commit = transactionClass.getDeclaredMethod(if (old) "a" else "c").apply { isAccessible = true }
            // Use the existing Activity container so FragmentManager can
            // restore the category on rotation and after process recreation.
            replace.invoke(transaction, content.id, page, null, 2)
            commit.invoke(transaction)
            for (index in 0 until content.childCount) content.getChildAt(index).visibility = View.GONE
            host.actionBar?.setDisplayHomeAsUpEnabled(true)
            true
        } catch (error: ReflectiveOperationException) {
            Log.w("Haiagaru", "Could not open the stock settings category", error)
            false
        }
    }

    @JvmStatic
    fun attach(fragment: Any, view: View) {
        val host = activity(view.context) ?: return
        if (!ownsPage(fragment, host)) {
            // ChMate can replace the preference fragment inside the same window.
            NativeSettingsSearchBar.remove(host)
            return
        }
        if (view !is ViewGroup) return
        val root = selected(host) == null && !host.intent.getBooleanExtra(CONTENT, false)
        // A restored native route can reach this hook without a header click.
        // Hide that page until the separate settings screen takes over.
        val redirect = root && SettingsAppearance.usesHaiagaru(host)
        if (redirect) view.visibility = View.INVISIBLE
        val show = Runnable {
            if (!view.isAttachedToWindow || host.isFinishing) return@Runnable
            val detail = details.remove(fragment)
            if (root && SettingsAppearance.usesHaiagaru(host)) {
                showHaiagaruFromIndex(host)
                return@Runnable
            }
            if (redirect) view.visibility = View.VISIBLE
            if (detail != null) {
                detail.attach(view)
                bindNavigation(host, view, { if (root) host.onBackPressed() else host.finish() },
                    { detail.scrollEdge(view, false) }, { detail.scrollEdge(view, true) },
                    detail::touch, handleDetailBack = !root && detail.usesLegacyBackKey()) { detail.detach(view) }
                if (root) {
                    if (!SettingsAppearance.chosen(host)) {
                        SettingsAppearance.choose(host) {
                            if (SettingsAppearance.usesHaiagaru(host)) showHaiagaruFromIndex(host)
                            else offerIntroductions(host)
                        }
                    } else offerIntroductions(host)
                }
            } else if (host.intent.getBooleanExtra(CONTENT, false)) {
                if (host.window.decorView.findViewWithTag<View>(PREFIX + "editor") == null) mountEditor(host, view)
            } else bindNavigation(host, view, { host.onBackPressed() })
        }
        if (view.isAttachedToWindow) view.post(show)
        else view.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(attached: View) {
                attached.removeOnAttachStateChangeListener(this)
                attached.post(show)
            }

            override fun onViewDetachedFromWindow(detached: View) = Unit
        })
    }

    private fun offerIntroductions(host: Activity) {
        SettingsBackupIntroduction.offer(host) {
            SettingsSupport.offer(host) { MinimalSetup.offer(host) }
        }
    }

    private fun bindNavigation(host: Activity, view: View, back: () -> Unit,
        top: () -> Unit = { NativeSettingsNavigation.edge(view, false) },
        bottom: () -> Unit = { NativeSettingsNavigation.edge(view, true) },
        longPress: ((android.view.MotionEvent) -> Boolean)? = null,
        handleDetailBack: Boolean = false, closed: () -> Unit = {}) {
        val detach = NativeSettingsNavigation.gestures(host, view, {
            view.post { if (view.isAttachedToWindow && !host.isFinishing) back() }
        }, top, bottom, longPress, handleDetailBack)
        view.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(view: View) = Unit
            override fun onViewDetachedFromWindow(view: View) {
                view.removeOnAttachStateChangeListener(this)
                detach()
                closed()
            }
        })
    }

    private fun mountEditor(host: Activity, view: ViewGroup) {
        val controller = SettingsScreenController(host, host.intent, true)
        val editor = SettingsTabUi.composeView(host) { HaiagaruUi.Theme { controller.Content() } }
        editor.tag = PREFIX + "editor"
        for (index in 0 until view.childCount) view.getChildAt(index).visibility = View.GONE
        editor.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(view: View) {
                Haiagaru.onSettingsResume(host)
            }
            override fun onViewDetachedFromWindow(view: View) {
                if (controller.hasPreferenceChanges()) scheduleHomeRefresh()
            }
        })
        view.addView(editor, ViewGroup.LayoutParams(-1, -1))
        val detach = NativeSettingsNavigation.gestures(host, editor, { editor.post { controller.backAction() } },
            { controller.top() }, { controller.bottom() }, searchTouch = controller::searchContains)
        editor.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(view: View) = Unit
            override fun onViewDetachedFromWindow(view: View) { detach() }
        })
    }

    private fun ownsPage(fragment: Any, host: Activity): Boolean {
        val xml = indexResource(host)
        if (xml == 0) return false
        val args = try { fragment.javaClass.getMethod("getArguments").invoke(fragment) as? android.os.Bundle }
            catch (error: ReflectiveOperationException) { Log.w("Haiagaru", "Could not read settings route", error); null }
        return args?.getInt("layoutId") == xml
    }
}
