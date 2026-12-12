package app.morphe.extension.shared.patches.avatar

import android.app.Activity
import android.view.MotionEvent
import android.view.View
import android.widget.TextView
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.Utils
import java.util.Collections
import java.util.WeakHashMap

/**
 * The four places Photos draws an account disc: the gallery toolbar, the large disc in the account
 * menu (Bento), the collapsed switch-account row, and the expanded and "Choose an account" rows.
 */
internal object AvatarSurfaces {
    private const val TOOLBAR_DISC = "og_apd_internal_image_view"
    private const val BENTO_CENTER_DISC = "og_bento_selected_account_avatar"
    private const val BENTO_SWITCH_DISC = "og_bento_header_account_avatar"
    private const val NEAR_VIEW_DEPTH = 6
    private const val TOOLBAR_WATCH_DEPTH = 3
    private const val HOOK_DEPTH = 3
    private const val TOUCH_RESCAN_DELAY_MILLIS = 50L

    private val bentoHeaderIdNames =
        listOf(
            "og_bento_account_menu_title_text",
            "og_bento_header_title",
            "og_bento_subtitle_text",
            "og_bento_account_name_text",
            "og_bento_email_text",
        )
    private val emailRowActions = setOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP)
    private val signedOutRowActions = setOf(MotionEvent.ACTION_UP)

    private val watchedToolbarViews: MutableSet<View> = Collections.newSetFromMap(WeakHashMap())

    fun refresh(activity: Activity, root: View) {
        if (activity.isFinishing || activity.isDestroyed) return
        applyToolbar(activity, root)
        applyBentoCenter(activity, root)
        applySwitchRow(activity, root)
        applyAccountRows(activity, root)
    }

    private fun applyToolbar(activity: Activity, root: View) {
        val id = AvatarViews.resId(activity, TOOLBAR_DISC) ?: return
        val disc = root.findViewById<View>(id) ?: return
        adopt(activity, accountNearView(activity, disc), "toolbar view")
        adopt(activity, AccountSelection.native(activity), "native prefs")
        // Once either source is known, active is known; signed out leaves Photos' own disc alone.
        val email = (AccountSelection.active as? ActiveAccount.Email)?.email
        if (email == null || isSignedOutToolbar(disc)) return
        AvatarStore.getOrFetch(activity, email)?.let { AvatarViews.setAvatar(activity, disc, it) }
        watchToolbar(activity, root, disc)
    }

    private fun adopt(activity: Activity, account: ActiveAccount, source: String) {
        if (account == ActiveAccount.Unknown || account.isSameAs(AccountSelection.active)) return
        Logger.printInfo { "Detected account switch from $source: $account" }
        AccountSelection.active = account
        AccountSelection.persist(activity, account)
        AvatarViews.forgetApplied()
    }

    private fun watchToolbar(activity: Activity, root: View, disc: View) {
        if (!watchedToolbarViews.add(disc)) return
        disc.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> applyToolbar(activity, root) }
        AvatarViews.selfAndAncestors(disc)
            .drop(1)
            .take(TOOLBAR_WATCH_DEPTH)
            .filter { watchedToolbarViews.add(it) }
            .forEach { parent ->
                parent.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
                    applyToolbar(activity, root)
                }
            }
    }

    private fun isSignedOutToolbar(disc: View): Boolean =
        AvatarViews.selfAndAncestors(disc).take(NEAR_VIEW_DEPTH).any { view ->
            view.contentDescription?.let { isSignedOutToolbarDescription(it) } == true
        }

    private fun accountNearView(activity: Activity, disc: View): ActiveAccount {
        val names = AccountSelection.accounts(activity).map { it.name }
        if (names.isEmpty()) return ActiveAccount.Unknown
        val found =
            AvatarViews.selfAndAncestors(disc)
                .take(NEAR_VIEW_DEPTH)
                .map { accountOnView(it, names) }
                .firstOrNull { it != ActiveAccount.Unknown }
        return found ?: ActiveAccount.Unknown
    }

    private fun accountOnView(view: View, names: List<String>): ActiveAccount {
        val described =
            view.contentDescription?.let { accountInDescription(it, names) }
                ?: ActiveAccount.Unknown
        return if (described == ActiveAccount.Unknown) accountInFields(view, names) else described
    }

    private fun accountInFields(view: View, names: List<String>): ActiveAccount {
        // AccountParticleDisc is obfuscated: any of its own fields whose text names an account.
        val className = view.javaClass.name
        if (className.startsWith("android.") || className.startsWith("androidx.")) {
            return ActiveAccount.Unknown
        }
        return runCatching {
                view.javaClass.declaredFields.firstNotNullOfOrNull { field ->
                    field.isAccessible = true
                    field.get(view)?.toString()?.let { accountMentionedIn(it, names) }
                }
            }
            .getOrNull()
            .let { name -> if (name == null) ActiveAccount.Unknown else ActiveAccount.Email(name) }
    }

    private fun applyBentoCenter(activity: Activity, root: View) {
        val id = AvatarViews.resId(activity, BENTO_CENTER_DISC) ?: return
        val disc = root.findViewById<View>(id) ?: return
        val account =
            bentoHeaderEmail(activity, root)?.let { ActiveAccount.Email(it) }
                ?: AccountSelection.active.takeUnless { it == ActiveAccount.Unknown }
                ?: resolveNative(activity)
        val email = (account as? ActiveAccount.Email)?.email ?: return
        if (!account.isSameAs(AccountSelection.active)) {
            AccountSelection.active = account
            AccountSelection.persist(activity, account)
        }
        AvatarStore.getOrFetch(activity, email)?.let { AvatarViews.setAvatar(activity, disc, it) }
    }

    private fun resolveNative(activity: Activity): ActiveAccount {
        val native = AccountSelection.native(activity)
        if (native != ActiveAccount.Unknown && !native.isSameAs(AccountSelection.active)) {
            AccountSelection.active = native
            AvatarViews.forgetApplied()
        }
        return native
    }

    private fun applySwitchRow(activity: Activity, root: View) {
        val id = AvatarViews.resId(activity, BENTO_SWITCH_DISC) ?: return
        val disc = root.findViewById<View>(id) ?: return
        val accounts = AccountSelection.accounts(activity)
        if (accounts.size <= 1) return
        // The row shows the account that is not active.
        val activeEmail =
            bentoHeaderEmail(activity, root)
                ?: (AccountSelection.active as? ActiveAccount.Email)?.email
                ?: accounts.first().name
        val other = accounts.firstOrNull { !sameEmail(it.name, activeEmail) } ?: return
        AvatarStore.getOrFetch(activity, other.name)?.let {
            AvatarViews.setAvatar(activity, disc, it)
        }
    }

    private fun applyAccountRows(activity: Activity, root: View) {
        AvatarViews.emailTextViews(root).forEach { view ->
            val email = extractEmail(view.text) ?: extractEmail(view.contentDescription)
            if (email != null) applyAccountRow(activity, view, email)
        }
        runCatching {
            AvatarViews.textViews(root)
                .filter { isSignedOutRowText(it.text) }
                .forEach { hookTouches(activity, it, ActiveAccount.SignedOut, signedOutRowActions) }
        }
    }

    private fun applyAccountRow(activity: Activity, view: TextView, email: String) {
        hookTouches(activity, view, ActiveAccount.Email(email), emailRowActions)
        val bitmap = AvatarStore.getOrFetch(activity, email) ?: return
        AvatarViews.findRowDisc(activity, view)?.let { AvatarViews.setAvatar(activity, it, bitmap) }
    }

    private fun hookTouches(
        activity: Activity,
        view: View,
        account: ActiveAccount,
        actions: Set<Int>,
    ) {
        // Touch, not click: Photos owns the rows' click listeners. Returning false keeps them.
        AvatarViews.viewGroupAncestors(view, HOOK_DEPTH).forEach { row ->
            row.setOnTouchListener { _, event ->
                if (event.action in actions) select(activity, account)
                false
            }
        }
    }

    private fun select(activity: Activity, account: ActiveAccount) {
        AccountSelection.active = account
        AccountSelection.persist(activity, account)
        Utils.runOnMainThreadDelayed(
            { AvatarWindows.scanAll(activity, ScanMode.FORCED) },
            TOUCH_RESCAN_DELAY_MILLIS,
        )
    }

    private fun bentoHeaderEmail(activity: Activity, root: View): String? =
        bentoHeaderIdNames
            .asSequence()
            .mapNotNull { AvatarViews.resId(activity, it) }
            .mapNotNull { root.findViewById<View>(it) as? TextView }
            .firstNotNullOfOrNull { extractEmail(it.text) }
            ?: AvatarViews.emailTextViews(root).firstOrNull()?.let { extractEmail(it.text) }
}
