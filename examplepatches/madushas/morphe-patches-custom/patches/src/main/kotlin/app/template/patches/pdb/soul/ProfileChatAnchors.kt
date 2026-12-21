package app.template.patches.pdb.soul

/**
 * Anchor tokens for **Chat button on profiles**, re-verified against
 * pdb.app 2.143.0 (versionCode 2785).
 *
 * The profile ⋮ menu is built from R8-obfuscated classes that are renamed on
 * every release, so nothing here is a class name. Every class is resolved at
 * patch time by walking a chain of *stable* signals:
 *
 * ```
 * pdb.app.user.UserProfileActivity          (kept class; /user/profile/detail route target)
 *   └─ new-instance → the profile fragment   (Lssg; in 2.143.0)
 *        ├─ new-instance <rowModel>          (Lqzb; — unique 8-arg row constructor)
 *        │    └─ ArrayList.add(<listReg>)    (list register read off the app's own call)
 *        └─ <rowHost>.a(List, I, OnClickListener)   (Lrzb; — menu host)
 *             └─ new-instance → the click capture    (Ljpg;)
 *                  ├─ <int field>            = capture case index (3)
 *                  ├─ <screen object field>  = the profile fragment (check-cast proves it)
 *                  └─ <screen String field>  = the profile id (Lssg;->r0; — the only one)
 * ```
 *
 * In 2.135.1 this chain read `Lscf;` → `Lcra;` → `Lrzb;` → `Lm9f;` → `Lfaf;`.
 * Every one of those names is dead in 2.143.0 — `Lcra;` no longer declares the
 * row constructor and `Lm9f;` has no `onClick(View)` — which is exactly the
 * silent "blank + ANR" failure that got this patch demoted to expert-only in
 * v0.5.7. Resolving by chain rather than by name is what keeps that from
 * recurring.
 */
internal object ProfileChatAnchors {

    /** Kept class that hosts the profile screen — the `/user/profile/detail` route target. */
    const val PROFILE_HOST_ACTIVITY = "Lpdb/app/user/UserProfileActivity;"

    /**
     * Constructor descriptor of the menu-row model (id, title, icon, tint,
     * colour, …, flags). Unique in the whole dex.
     */
    const val MENU_ROW_CTOR =
        "<init>:(ILjava/lang/String;Ljava/lang/Integer;Ljava/lang/Integer;ILjava/lang/Integer;II)V"

    /** Method descriptor the menu host uses to show a row list with one click listener. */
    const val MENU_HOST_SHOW =
        "a:(Ljava/util/List;ILandroid/view/View\$OnClickListener;)V"

    /** Constructor descriptor of the click-listener capture (case index + captured refs). */
    const val CLICK_CAPTURE_CTOR = "<init>:(ILjava/lang/Object;Ljava/lang/Object;)V"

    /** Our menu id — deliberately outside the app's `0x7f0a****` id space. */
    const val MENU_ID = 0x4d0f0001
    const val MENU_ID_HEX = "0x4d0f0001"

    /** `ic_menu_group_chat`. In 2.135.1 this was `0x7f0803a5`; that id is now `ic_link_new`. */
    const val ICON_CHAT = "0x7f0803bd"

    /** `gray_01` — the colour/tint the other rows in this list use. */
    const val COLOR_GRAY_01 = "0x7f0600c4"

    /** The flags word every other row in this list passes. */
    const val MENU_FLAGS = "0x1fe0"
}