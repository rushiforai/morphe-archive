package app.x70ny0.patches.opto

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.x70ny0.patches.shared.returnTrue
import app.x70ny0.patches.shared.*
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

// Makes Opto work with no account or login, as a premium guest whose profiles, favorites, resume
// positions and watched state live on the device (the GuestProgress extension, private
// SharedPreferences). Nothing is synced to an Opto account.
//
// Non-obfuscated classes are matched by name. The app's own obfuscated classes are referenced by
// their 4.6.3 names, matching the pinned target:
//   ui/main/l            base view model (session state, shared preferences in field Z)
//   ui/main/a            base fragment (shared preferences in field q)
//   managers/d, k, p, b0 account, auth, session and content network managers
//   o1/g1, v1/e          player fragment and its view model
//   e2/i, ui/main/home/n Android TV and phone home fragments
//   m2/n                 UI helper that builds the home rows
private const val HASH_MAP = "Ljava/util/HashMap;"
private const val LIST = "Ljava/util/List;"
private const val PREFS = "Landroid/content/SharedPreferences;"
private const val LIVE_DATA = "Landroidx/lifecycle/MutableLiveData;"
private const val RESOURCE = "Lcom/magycal/ottmodels/network/BaseNetworkResource;"
private const val ACCOUNT = "Lcom/magycal/ottmodels/account/MGOTTAccount;"
private const val PROFILE = "Lcom/magycal/ottmodels/account/MGOTTAccountProfile;"
private const val CONTENT = "Lcom/magycal/ottmodels/core/MGOTTCoreContent;"
private const val USER_CONTENT = "Lcom/magycal/ottmodels/core/MGOTTCoreUserContent;"
private const val PLAYLIST = "Lcom/magycal/ottmodels/core/MGOTTCorePlaylist;"

private const val VIEW_MODEL = "Lcom/magycal/androidott/ui/main/l;"
private const val FRAGMENT = "Lcom/magycal/androidott/ui/main/a;"
private const val DETAIL_VIEW_MODEL = "Lcom/magycal/androidott/ui/main/content_detail/i0;"
private const val DETAIL_FRAGMENT = "Lcom/magycal/androidott/ui/main/content_detail/t;"
private const val HOME_VIEW_MODEL = "Lcom/magycal/androidott/ui/main/home/o;"
private const val HOME_FRAGMENT = "Lcom/magycal/androidott/ui/main/home/n;"
private const val TV_HOME_FRAGMENT = "Le2/i;"
private const val TV_DETAIL_HEADER = "Lb2/p;"
private const val PLAYER = "Lo1/g1;"
private const val ACCOUNT_MANAGER = "Lcom/magycal/ottprovidermagycal/managers/d;"
private const val AUTH_MANAGER = "Lcom/magycal/ottprovidermagycal/managers/k;"
private const val SESSION_MANAGER = "Lcom/magycal/ottprovidermagycal/managers/p;"
private const val CONTENT_MANAGER = "Lcom/magycal/ottprovidermagycal/managers/b0;"
private const val POSTER_ADAPTER = "Lcom/magycal/androidott/ui/main/playlist/n;"
private const val THUMBNAIL_ADAPTER = "Lcom/magycal/androidott/ui/main/playlist/r;"
private const val OPTIONS_CLICK = "Lcom/magycal/androidott/ui/main/downloads/m;"

private const val SUCCESS = "$RESOURCE->success(Ljava/lang/Object;)$RESOURCE"
private const val POST = "$LIVE_DATA->postValue(Ljava/lang/Object;)V"
private const val BOXED_TRUE = "sget-object p1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;"

// The managers' methods all take the request HashMap in p1 and answer by posting a
// BaseNetworkResource to one of the manager's LiveData fields. These replacement bodies only use
// the two parameter registers, so they do not depend on how many locals the method has.

/** Posts success([value]) to [liveData]. [value] is smali that leaves the result object in p1. */
private fun localResponse(manager: String, name: String, liveData: String, value: String) =
    method(manager, name, "V", HASH_MAP).addInstructions(
        0,
        """
            $value
            invoke-static {p1}, $SUCCESS
            move-result-object p1
            iget-object p0, p0, $manager->$liveData:$LIVE_DATA
            invoke-virtual {p0, p1}, $POST
            return-void
        """.trimIndent(),
    )

/**
 * Runs [check] (a GuestProgress method that takes the request map and returns a boolean) and posts
 * success([value]) when it passes, or an error resource when it does not.
 */
private fun localCheckedResponse(manager: String, name: String, liveData: String, check: String, value: String) =
    method(manager, name, "V", HASH_MAP).addInstructionsWithLabels(
        0,
        """
            invoke-static {p1}, $GUEST_PROGRESS->$check($HASH_MAP)Z
            move-result p1
            if-eqz p1, :failed
            $value
            invoke-static {p1}, $SUCCESS
            move-result-object p1
            goto :post
            :failed
            invoke-static {}, $RESOURCE->error()$RESOURCE
            move-result-object p1
            :post
            iget-object p0, p0, $manager->$liveData:$LIVE_DATA
            invoke-virtual {p0, p1}, $POST
            return-void
        """.trimIndent(),
    )

/** Smali that calls a GuestProgress method and leaves its result object in p1. */
private fun guestCall(name: String, returnType: String, withMap: Boolean) =
    if (withMap) {
        "invoke-static {p1}, $GUEST_PROGRESS->$name($HASH_MAP)$returnType\nmove-result-object p1"
    } else {
        "invoke-static {}, $GUEST_PROGRESS->$name()$returnType\nmove-result-object p1"
    }

// The fixed guest account and profile that the two shared request helpers of the account manager
// answer with (p1 is the LiveData to post to).
private const val SYNTHETIC_PROFILE_FIELDS =
    """
        const-string v3, "guest-profile"
        invoke-virtual {v2, v3}, $PROFILE->setId($STRING)V
        const-string v3, "Guest"
        invoke-virtual {v2, v3}, $PROFILE->setName($STRING)V
        const-string v3, "pt_PT"
        invoke-virtual {v2, v3}, $PROFILE->setLocale($STRING)V
        const/4 v3, 0x1
        invoke-virtual {v2, v3}, $PROFILE->setManager(Z)V
    """

private const val SYNTHETIC_ACCOUNT_RESPONSE =
    """
        new-instance v0, $ACCOUNT
        invoke-direct {v0}, $ACCOUNT-><init>()V
        const-string v1, "guest"
        invoke-virtual {v0, v1}, $ACCOUNT->setId($STRING)V
        const-string v1, "Guest"
        invoke-virtual {v0, v1}, $ACCOUNT->setName($STRING)V
        const-string v1, "guest@opto.sic.pt"
        invoke-virtual {v0, v1}, $ACCOUNT->setEmail($STRING)V
        const/4 v1, 0x1
        invoke-virtual {v0, v1}, $ACCOUNT->setCompleted(Z)V
        invoke-virtual {v0, v1}, $ACCOUNT->setPremium(Z)V
        new-instance v1, $HASH_MAP
        invoke-direct {v1}, $HASH_MAP-><init>()V
        const-string v2, "userLocation"
        const-string v3, "PT"
        invoke-virtual {v1, v2, v3}, $HASH_MAP->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
        invoke-virtual {v0, v1}, $ACCOUNT->setExtraParameters($HASH_MAP)V
        new-instance v1, Ljava/util/LinkedList;
        invoke-direct {v1}, Ljava/util/LinkedList;-><init>()V
        new-instance v2, $PROFILE
        invoke-direct {v2}, $PROFILE-><init>()V
        $SYNTHETIC_PROFILE_FIELDS
        invoke-virtual {v1, v2}, Ljava/util/LinkedList;->add(Ljava/lang/Object;)Z
        invoke-virtual {v0, v1}, $ACCOUNT->setProfiles(Ljava/util/LinkedList;)V
        invoke-static {v0}, $SUCCESS
        move-result-object v0
        invoke-virtual {p1, v0}, $POST
        return-void
    """

private const val SYNTHETIC_PROFILE_RESPONSE =
    """
        new-instance v2, $PROFILE
        invoke-direct {v2}, $PROFILE-><init>()V
        $SYNTHETIC_PROFILE_FIELDS
        invoke-static {v2}, $SUCCESS
        move-result-object v2
        invoke-virtual {p1, v2}, $POST
        return-void
    """

@Suppress("unused")
val localProfilePatch = patch(
    name = "Local profile",
    description = "Runs the app with a local profile on the device. Profiles, with avatars, PIN and parental rules, favorites, continue watching and watched state are stored privately on the device and never synced to a server.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_OPTO)

    extendWith(EXTENSION)

    execute {
        // ---- Session ----

        // Any account object reports premium, including bare ones from auth managers.
        returnTrue("Lcom/magycal/ottmodels/account/MGOTTAccount;", "isPremium")

        // The app treats itself as logged in. The check is also where the local store gets the
        // app's SharedPreferences, since everything that needs the store asks this first.
        method(VIEW_MODEL, "P2", "Z").addInstructions(
            0,
            """
                iget-object v0, p0, $VIEW_MODEL->Z:$PREFS
                invoke-static {v0}, $GUEST_PROGRESS->bind($PREFS)V
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )

        // No session token.
        returnEmptyString(VIEW_MODEL, "p2")

        // The cached account and active profile come from the local store.
        method(VIEW_MODEL, "k2", ACCOUNT).addInstructions(
            0,
            """
                iget-object v0, p0, $VIEW_MODEL->Z:$PREFS
                invoke-static {v0}, $GUEST_PROGRESS->getAccount($PREFS)$ACCOUNT
                move-result-object v0
                return-object v0
            """.trimIndent(),
        )
        method(VIEW_MODEL, "l2", PROFILE).addInstructions(
            0,
            """
                iget-object v0, p0, $VIEW_MODEL->Z:$PREFS
                invoke-static {v0}, $GUEST_PROGRESS->getProfile($PREFS)$PROFILE
                move-result-object v0
                return-object v0
            """.trimIndent(),
        )

        // Logout does nothing (it would wipe the app's preferences and restart it).
        method(VIEW_MODEL, "G2", "V", "Landroid/app/Activity;").addInstructions(
            0,
            """
                invoke-virtual {p0}, $VIEW_MODEL->P2()Z
                return-void
            """.trimIndent(),
        )

        // Session renewal always succeeds.
        localResponse(SESSION_MANAGER, "renewSession", "e", BOXED_TRUE)

        // ---- Account and profiles ----

        method(ACCOUNT_MANAGER, "a", "V", LIVE_DATA, HASH_MAP).addInstructions(0, SYNTHETIC_ACCOUNT_RESPONSE)
        method(ACCOUNT_MANAGER, "b", "V", LIVE_DATA, HASH_MAP).addInstructions(0, SYNTHETIC_PROFILE_RESPONSE)

        localResponse(ACCOUNT_MANAGER, "getAccount", "b", guestCall("getAccount", ACCOUNT, false))
        localResponse(ACCOUNT_MANAGER, "getChangeAccount", "c", guestCall("getAccount", ACCOUNT, false))
        localResponse(ACCOUNT_MANAGER, "getHouseholdUsers", "s", guestCall("getAccount", ACCOUNT, false))
        localResponse(ACCOUNT_MANAGER, "updateAccount", "b", guestCall("updateAccountInfo", ACCOUNT, true))
        localResponse(ACCOUNT_MANAGER, "getProfile", "i", guestCall("getProfile", PROFILE, false))
        localResponse(ACCOUNT_MANAGER, "getProfileEdit", "o", guestCall("getProfileFromMap", PROFILE, true))
        localResponse(ACCOUNT_MANAGER, "getProfileAvatars", "r", guestCall("getAvatarsMap", HASH_MAP, false))
        localResponse(ACCOUNT_MANAGER, "getParentalRules", "u", guestCall("getRestrictions", LIST, false))
        localResponse(ACCOUNT_MANAGER, "createAccountProfile", "q", guestCall("createProfile", PROFILE, true))
        localResponse(ACCOUNT_MANAGER, "updateAccountProfile", "p", guestCall("updateProfile", PROFILE, true))
        localResponse(ACCOUNT_MANAGER, "updateAccountProfileAvatar", "w", guestCall("updateAvatar", PROFILE, true))
        localResponse(ACCOUNT_MANAGER, "updateAccountProfilePin", "x", guestCall("updatePin", PROFILE, true))
        localResponse(ACCOUNT_MANAGER, "enableParentalRule", "v", guestCall("enableRestriction", PROFILE, true))
        localResponse(
            ACCOUNT_MANAGER,
            "disableParentalRule",
            "f",
            "invoke-static {}, $GUEST_PROGRESS->disableRestriction()V\n$BOXED_TRUE",
        )
        localResponse(ACCOUNT_MANAGER, "sendForgotPin", "z", BOXED_TRUE)
        localResponse(
            ACCOUNT_MANAGER,
            "getNotifications",
            "l",
            "new-instance p1, Ljava/util/ArrayList;\ninvoke-direct {p1}, Ljava/util/ArrayList;-><init>()V",
        )
        localCheckedResponse(
            ACCOUNT_MANAGER,
            "switchHouseholdUser",
            "t",
            "switchProfile",
            guestCall("getProfile", PROFILE, false),
        )
        localCheckedResponse(ACCOUNT_MANAGER, "validateAccountProfilePin", "y", "validatePin", BOXED_TRUE)
        localCheckedResponse(AUTH_MANAGER, "deleteUser", "k", "deleteProfile", BOXED_TRUE)

        // ---- Favorites, progress and watched state ----

        // Add and remove favorite are stored locally (the server call would fail with no token).
        listOf("A3" to "addFavorite", "H3" to "removeFavorite").forEach { (name, store) ->
            method(DETAIL_VIEW_MODEL, name, "V", STRING).addInstructions(
                0,
                """
                    iget-object v0, p0, $DETAIL_VIEW_MODEL->l0:$PREFS
                    invoke-static {v0, p1}, $GUEST_PROGRESS->$store($PREFS$STRING)V
                    return-void
                """.trimIndent(),
            )
        }

        // Every content item reports the local favorite, progress and watched state on top of
        // whatever the server sent. p0 doubles as the second register, this getter has one local.
        method(CONTENT, "getUserContent", USER_CONTENT).addInstructions(
            0,
            """
                iget-object v0, p0, $CONTENT->userContent:$USER_CONTENT
                iget-object p0, p0, $CONTENT->id:$STRING
                invoke-static {v0, p0}, $GUEST_PROGRESS->applyUserContent($USER_CONTENT$STRING)$USER_CONTENT
                move-result-object v0
                return-object v0
            """.trimIndent(),
        )

        // The player's progress report (v1/e.H3, on pause and stop) is saved locally first.
        method("Lv1/e;", "H3", "V", "F", STRING).addInstructions(
            0,
            """
                iget-object v0, p0, $VIEW_MODEL->Z:$PREFS
                invoke-static {v0, p1, p2}, $GUEST_PROGRESS->save(${PREFS}F$STRING)V
            """.trimIndent(),
        )

        // When the player builds its media options, the saved position becomes the start position
        // if the server gave none, and the title's metadata is remembered for the home rails.
        // v6 and v7 are scratch registers at this point.
        method(PLAYER, "J", "V").apply {
            val index = indexOfOnly("write of MediaOptions.startPosition") {
                it.opcode == Opcode.IPUT_OBJECT &&
                    it.accessesField("Lcom/kaltura/tvplayer/MediaOptions;", "startPosition")
            }
            addInstructions(
                index + 1,
                """
                    iget-object v6, v1, $PLAYER->B:$PREFS
                    iget-object v7, v1, $PLAYER->G:$CONTENT
                    invoke-static {v6, v7, v0}, $GUEST_PROGRESS->resumePosition($PREFS${CONTENT}Ljava/lang/Long;)Ljava/lang/Long;
                    move-result-object v0
                    iput-object v0, v3, Lcom/kaltura/tvplayer/MediaOptions;->startPosition:Ljava/lang/Long;
                """.trimIndent(),
            )
        }

        // Toggling a favorite also remembers the title's metadata, so it can show in the local
        // "A Minha Lista" rail even if it was never played. Phone detail page first, TV after.
        method(DETAIL_FRAGMENT, "onClick", "V", "Landroid/view/View;").apply {
            val index = indexOfOnly("\"watchlistUpdated\"") { it.loadsString("watchlistUpdated") }
            expect(index - 1, "read of t.g0") { it.accessesField(DETAIL_FRAGMENT, "g0") }
            addInstructions(
                index,
                """
                    iget-object v0, p0, $DETAIL_FRAGMENT->G:$CONTENT
                    invoke-static {p1, v0}, $GUEST_PROGRESS->rememberContent($PREFS$CONTENT)V
                """.trimIndent(),
            )
        }
        method(TV_DETAIL_HEADER, "onClick", "V", "Landroid/view/View;").apply {
            val index = indexOfOnly("contentDetailWatchListButtonLayout") {
                it.accessesField("Lb1/k;", "contentDetailWatchListButtonLayout")
            }
            expect(index + 1, "if-ne") { it.opcode == Opcode.IF_NE }
            addInstructions(
                index + 2,
                """
                    iget-object v0, p0, $FRAGMENT->q:$PREFS
                    iget-object v1, p0, $TV_DETAIL_HEADER->E:$CONTENT
                    invoke-static {v0, v1}, $GUEST_PROGRESS->rememberContent($PREFS$CONTENT)V
                """.trimIndent(),
            )
        }

        // ---- Home rails ----

        // Phone home: Add the local "Continuar a ver" and "A Minha Lista" rails to the list, and
        // always rebuild the adapter so changes show after playback or a favorite toggle.
        method(HOME_FRAGMENT, "s", "V", LIST, "Z").addInstructions(
            0,
            """
                iget-object v0, p0, $FRAGMENT->q:$PREFS
                invoke-static {v0, p1}, $GUEST_PROGRESS->injectHomeRails($PREFS$LIST)V
                const/4 p2, 0x1
            """.trimIndent(),
        )

        // Android TV home: Same rails, and the Leanback row builder always rebuilds fully.
        method(TV_HOME_FRAGMENT, "s", "V", LIST, "Z").apply {
            val flagIndex = instructions.indexOfFirst {
                it.opcode == Opcode.IGET_BOOLEAN && it.accessesField(TV_HOME_FRAGMENT, "k0")
            }
            expect(flagIndex + 3, "m2/n.L") { it.callsMethod("L", "Lm2/n;") }
            val register = getInstruction<OneRegisterInstruction>(flagIndex).registerA
            replaceInstruction(flagIndex, "const/4 v$register, 0x1")
            addInstructions(
                0,
                """
                    iget-object v0, p0, $FRAGMENT->q:$PREFS
                    invoke-static {v0, p1}, $GUEST_PROGRESS->injectHomeRails($PREFS$LIST)V
                """.trimIndent(),
            )
        }

        // m2/n.q restyles the server "Continuar a ver" row and filters it to server-shaped items.
        // The local row keeps its own cards, so it skips that block (to the same place the null
        // context check just before it jumps to).
        method("Lm2/n;", "q", "Lj2/g0;", "Landroid/content/Context;", PLAYLIST).apply {
            val index = indexOfOnly("HOME_CONTINUAR_A_VER_SECTION") {
                it.accessesField("Lb1/o;", "HOME_CONTINUAR_A_VER_SECTION")
            }
            expect(index - 1, "if-eqz") { it.opcode == Opcode.IF_EQZ }
            addInstructionsWithLabels(
                index,
                """
                    invoke-virtual {p1}, $PLAYLIST->getId()$STRING
                    move-result-object v2
                    const-string v3, "guest_continue_watching"
                    invoke-virtual {v3, v2}, $STRING->equals(Ljava/lang/Object;)Z
                    move-result v2
                    if-nez v2, :skip
                """.trimIndent(),
                ExternalLabel("skip", branchTarget(index - 1)),
            )
        }

        // A failed home refresh no longer shows the misleading "unexpected problem" dialog.
        method("Lcom/magycal/androidott/ui/main/home/k;", "onChanged", "V", "Ljava/lang/Object;").apply {
            replaceInstruction(indexOfOnly("l.L2") { it.callsMethod("L2", VIEW_MODEL) }, "nop")
        }

        // ---- Removing an item from Continue Watching ----

        // The cached home entry removal also clears the local progress.
        method(HOME_VIEW_MODEL, "B3", "V", STRING).addInstructions(
            0,
            """
                iget-object v0, p0, $VIEW_MODEL->Z:$PREFS
                invoke-static {v0, p1}, $GUEST_PROGRESS->removeProgress($PREFS$STRING)V
            """.trimIndent(),
        )

        // The delete request is answered locally, which lets the options dialog emit its usual
        // "item removed" event.
        localResponse(
            CONTENT_MANAGER,
            "deleteItemProgress",
            "A",
            "invoke-static {p1}, $GUEST_PROGRESS->removeProgressFromMap($HASH_MAP)V\n$BOXED_TRUE",
        )

        // Phone: A long press on a Continue Watching card opens the same options dialog as on
        // Android TV. Thumbnail cards reuse the handler of their overflow button.
        method(
            THUMBNAIL_ADAPTER,
            "onBindViewHolder",
            "V",
            "Landroidx/recyclerview/widget/RecyclerView\$ViewHolder;",
            "I",
        ).apply {
            // The card's own click listener (field j) is set first, the overflow button's after.
            val index = indexOfLast("read of r.j") { it.accessesField(THUMBNAIL_ADAPTER, "j") } + 1
            expect(index, "setOnClickListener") { it.callsMethod("setOnClickListener") }
            val card = getInstruction<FiveRegisterInstruction>(index).registerC
            addInstructions(
                index + 1,
                """
                    iget-object v0, v4, $THUMBNAIL_ADAPTER->k:$OPTIONS_CLICK
                    invoke-static {v$card, v0}, $GUEST_LONG_PRESS->mirrorClick(Landroid/view/View;Landroid/view/View${'$'}OnClickListener;)V
                """.trimIndent(),
            )
        }

        // Poster cards (the layout the local row uses) get their own long press handler. This is
        // the end of the method, so p1, p2 and v0 are free.
        method(
            POSTER_ADAPTER,
            "onBindViewHolder",
            "V",
            "Landroidx/recyclerview/widget/RecyclerView\$ViewHolder;",
            "I",
        ).apply {
            val index = indexOfOnly("setOnClickListener") { it.callsMethod("setOnClickListener") }
            expect(index + 1, "return-void") { it.opcode == Opcode.RETURN_VOID }
            addInstructions(
                index + 1,
                """
                    iget-object p1, v1, $POSTER_ADAPTER->f:$PLAYLIST
                    iget-object p2, v1, $POSTER_ADAPTER->e:$LIST
                    iget-object v0, v1, $POSTER_ADAPTER->m:Landroid/app/Activity;
                    invoke-static {v4, p1, p2, v0}, $GUEST_LONG_PRESS->attachPoster(Landroid/view/View;$PLAYLIST${LIST}Landroid/app/Activity;)V
                """.trimIndent(),
            )
        }
    }
}
