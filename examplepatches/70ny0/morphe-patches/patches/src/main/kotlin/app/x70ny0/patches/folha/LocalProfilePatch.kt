package app.x70ny0.patches.folha

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.x70ny0.patches.shared.CONTEXT
import app.x70ny0.patches.shared.STRING
import app.x70ny0.patches.shared.accessesField
import app.x70ny0.patches.shared.indexOfOnly
import app.x70ny0.patches.shared.method
import app.x70ny0.patches.shared.noOp
import app.x70ny0.patches.shared.returnFalse
import app.x70ny0.patches.shared.returnTrue
import com.android.tools.smali.dexlib2.Opcode

private const val LOCAL_SESSION = "Lapp/x70ny0/extension/folha/LocalSession;"
private const val GIFT_BUTTON = "Lapp/x70ny0/extension/folha/GiftButton;"
private const val ANNOTATION_TOOLBAR = "Lbr/com/folha/app/ui/issue/annotations/AnnotationToolbar;"
private const val APPLICATION = "Lbr/com/folha/app/FolhaApplication;"
private const val SESSION_REPOSITORY = "Lbr/com/folha/app/repository/SessionRepository;"
private const val SESSION_COMPANION = "Lbr/com/folha/app/repository/SessionRepository\$Companion;"
private const val MY_FOLHA_FRAGMENT = "Lbr/com/folha/app/ui/home/MyFolhaFragment;"
private const val UTILS = "Lbr/com/folha/app/util/UtilsKt;"
private const val FUNCTION0 = "Lkotlin/jvm/functions/Function0;"

@Suppress("unused")
val localProfilePatch = patch(
    name = "Local profile",
    description = "Runs the app with a local profile on the device, with an active subscription " +
        "and edition entitlements, so the account menus and the digital edition reader work " +
        "without a login. The gift action that needs a server entitlement is hidden.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FOLHA)

    extendWith(EXTENSION)

    execute {
        // Seed the local session before the app starts reading it.
        method(APPLICATION, "onCreate", "V").addInstructions(
            0,
            "invoke-static { }, $LOCAL_SESSION->install()V",
        )

        // Replace the remote session lookup with the local session.
        method(SESSION_REPOSITORY, "loadSession", "V", CONTEXT, FUNCTION0).addInstructions(
            0,
            "invoke-static { }, $LOCAL_SESSION->load()V\nreturn-void",
        )

        // The local subscriber is active and holds every edition entitlement.
        returnTrue(SESSION_COMPANION, "isUserLoggedIn")
        returnTrue(SESSION_COMPANION, "isUserSubscriber")
        returnTrue(SESSION_COMPANION, "userHasEdition")
        returnTrue(SESSION_COMPANION, "userHasFolhaMais")

        // A local subscriber goes straight to the app content.
        returnFalse(SESSION_REPOSITORY, "isFirstTime", CONTEXT)

        // The account tab is a website page that asks for a website login. Show a local account
        // page for the local profile instead.
        method(MY_FOLHA_FRAGMENT, "getHomeUrl", STRING).addInstructions(
            0,
            "invoke-static { }, $LOCAL_SESSION->myFolhaUrl()$STRING\n" +
                "move-result-object p0\n" +
                "return-object p0",
        )

        // Minha Folha links from the sections and account menus are website pages that ask for
        // a website login. Route them to local account pages for the local profile.
        method(UTILS, "prepareUrl", STRING, STRING).addInstructions(
            0,
            "invoke-static { p0 }, $LOCAL_SESSION->fixUrl($STRING)$STRING\n" +
                "move-result-object p0",
        )

        // The print-edition annotation toolbar gift action needs a real server gift
        // entitlement. Hide it and size the toolbar for the remaining two buttons.
        method(
            ANNOTATION_TOOLBAR,
            "show",
            "V",
            "Landroid/view/ViewGroup;",
            "Lbr/com/folha/app/ui/issue/annotations/AnnotationModel;",
            "Landroid/graphics/PointF;",
            "I",
            "I",
        ).apply {
            val heightWrite = indexOfOnly("write of toolbarFullHeight") {
                it.opcode == Opcode.IPUT && it.accessesField(ANNOTATION_TOOLBAR, "toolbarFullHeight")
            }
            addInstructions(
                heightWrite + 1,
                "invoke-static { p0 }, $GIFT_BUTTON->hide(Ljava/lang/Object;)V",
            )
        }
        noOp(ANNOTATION_TOOLBAR, "onGiftClick")
    }
}
