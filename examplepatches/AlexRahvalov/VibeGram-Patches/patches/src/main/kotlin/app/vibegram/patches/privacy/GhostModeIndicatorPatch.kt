package app.vibegram.patches.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string

/**
 * Adds an optional live 👻 indicator in Chats (Telegram 👻), Contacts (Contacts 👻),
 * Settings, and self Profile whenever Ghost Mode is enabled, without replacing the user's
 * custom emoji status.
 *
 * Kept separate from core Ghost Mode so UI header hooks remain isolated from privacy filtering.
 * Verified against Telegram Android org.telegram.messenger 13.4.6 (build 74211).
 */
@Suppress("unused")
val ghostModeIndicatorPatch = patch(
    name = "Ghost Mode Indicator",
    description = "Show a live 👻 indicator in Chats, Contacts, Settings, and self Profile when Ghost Mode is enabled.",
    default = true
) {
    compatibleWith(
        Compatibility(
            name = "Telegram Android",
            packageName = "org.telegram.messenger",
            targets = listOf(AppTarget(version = "13.4.6"))
        )
    )

    dependsOn(ghostModePatch)

    execute {
        val appCreateMatch = badgeAppOnCreateFingerprint.matchAll(1..1).single()
        val initIndex = appCreateMatch.instructionMatches.first().index + 1
        appCreateMatch.method.addInstructions(
            initIndex,
            """
                invoke-static {p0}, LVibeGramGhostBadge;->init(Landroid/content/Context;)V
            """
        )

        // Always hook at index 0 where p0 is guaranteed by ART verifier to be `this`
        // (R8 may reuse p0 before return instructions in optimized methods).
        val entryHooks = listOf(
            badgeProfileUpdateDataFingerprint to
                "invoke-static/range {p0 .. p0}, LVibeGramGhostBadge;->scheduleProfileGhostBadge(Lorg/telegram/ui/ActionBar/e;)V",
            badgeProfileOnResumeFingerprint to
                "invoke-static/range {p0 .. p0}, LVibeGramGhostBadge;->applyProfileGhostBadge(Lorg/telegram/ui/ActionBar/e;)V",
            badgeDialogsCreateViewFingerprint to
                "invoke-static/range {p0 .. p0}, LVibeGramGhostBadge;->scheduleDialogsGhostBadge(Lorg/telegram/ui/ActionBar/e;)V",
            badgeDialogsOnResumeFingerprint to
                "invoke-static/range {p0 .. p0}, LVibeGramGhostBadge;->applyDialogsGhostBadge(Lorg/telegram/ui/ActionBar/e;)V",
            badgeDialogsUpdateTitleFingerprint to
                "invoke-static/range {p0 .. p0}, LVibeGramGhostBadge;->scheduleDialogsGhostBadge(Lorg/telegram/ui/ActionBar/e;)V",
            badgeDialogsHeaderUpdateTitleFingerprint to
                "invoke-static/range {p0 .. p0}, LVibeGramGhostBadge;->scheduleDialogsHeaderGhostBadge(Ljava/lang/Object;)V",
            badgeContactsCreateViewFingerprint to
                "invoke-static/range {p0 .. p0}, LVibeGramGhostBadge;->scheduleContactsGhostBadge(Lorg/telegram/ui/ActionBar/e;)V",
            badgeContactsOnResumeFingerprint to
                "invoke-static/range {p0 .. p0}, LVibeGramGhostBadge;->applyContactsGhostBadge(Lorg/telegram/ui/ActionBar/e;)V",
            badgeSettingsUpdateUserFingerprint to
                "invoke-static/range {p0 .. p0}, LVibeGramGhostBadge;->scheduleSettingsGhostBadge(Lh7a;)V",
            badgeSettingsOnResumeFingerprint to
                "invoke-static/range {p0 .. p0}, LVibeGramGhostBadge;->applySettingsGhostBadge(Lh7a;)V"
        )

        for ((fingerprint, smali) in entryHooks) {
            val match = fingerprint.matchAll(1..1).single()
            match.method.addInstructions(0, smali)
        }
    }
}

private val badgeAppOnCreateFingerprint = Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Landroid/app/Application;",
            name = "onCreate",
            parameters = emptyList(),
            returnType = "V"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lorg/telegram/messenger/a;" &&
            method.name == "onCreate" &&
            method.parameterTypes.isEmpty() &&
            method.returnType == "V"
    }
)

private val badgeProfileUpdateDataFingerprint = Fingerprint(
    filters = listOf(
        string("OnlineCount")
    ),
    custom = { method, classDef ->
        classDef.type == "Lorg/telegram/ui/ProfileActivity;" &&
            method.name == "o4" &&
            method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString() == "Z" &&
            method.returnType == "V"
    }
)

private val badgeProfileOnResumeFingerprint = Fingerprint(
    custom = { method, classDef ->
        classDef.type == "Lorg/telegram/ui/ProfileActivity;" &&
            method.name == "onResume" &&
            method.parameterTypes.isEmpty() &&
            method.returnType == "V"
    }
)

private val badgeDialogsCreateViewFingerprint = Fingerprint(
    custom = { method, classDef ->
        classDef.type == "Lgf3;" &&
            method.name == "createView" &&
            method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString() == "Landroid/content/Context;" &&
            method.returnType == "Landroid/view/View;"
    }
)

private val badgeDialogsOnResumeFingerprint = Fingerprint(
    custom = { method, classDef ->
        classDef.type == "Lgf3;" &&
            method.name == "onResume" &&
            method.parameterTypes.isEmpty() &&
            method.returnType == "V"
    }
)

private val badgeDialogsUpdateTitleFingerprint = Fingerprint(
    filters = listOf(
        string("Recipient"),
        methodCall(
            definingClass = "Lorg/telegram/ui/ActionBar/a;",
            name = "setTitle",
            parameters = listOf("Ljava/lang/CharSequence;"),
            returnType = "V"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lgf3;" &&
            method.name == "y5" &&
            method.parameterTypes.isEmpty() &&
            method.returnType == "V"
    }
)

private val badgeDialogsHeaderUpdateTitleFingerprint = Fingerprint(
    filters = listOf(
        string("Stories")
    ),
    custom = { method, classDef ->
        classDef.type == "Lcc3;" &&
            method.name == "p" &&
            method.parameterTypes.size == 2 &&
            method.parameterTypes[0].toString() == "Z" &&
            method.parameterTypes[1].toString() == "Z" &&
            method.returnType == "V"
    }
)

private val badgeContactsCreateViewFingerprint = Fingerprint(
    custom = { method, classDef ->
        classDef.type == "Lorg/telegram/ui/ContactsActivity;" &&
            method.name == "createView" &&
            method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString() == "Landroid/content/Context;" &&
            method.returnType == "Landroid/view/View;"
    }
)

private val badgeContactsOnResumeFingerprint = Fingerprint(
    custom = { method, classDef ->
        classDef.type == "Lorg/telegram/ui/ContactsActivity;" &&
            method.name == "onResume" &&
            method.parameterTypes.isEmpty() &&
            method.returnType == "V"
    }
)

private val badgeSettingsUpdateUserFingerprint = Fingerprint(
    custom = { method, classDef ->
        classDef.type == "Lh7a;" &&
            method.name == "m0" &&
            method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString() == "Lorg/telegram/tgnet/TLRPC\$User;" &&
            method.returnType == "V"
    }
)

private val badgeSettingsOnResumeFingerprint = Fingerprint(
    custom = { method, classDef ->
        classDef.type == "Lh7a;" &&
            method.name == "onResume" &&
            method.parameterTypes.isEmpty() &&
            method.returnType == "V"
    }
)
