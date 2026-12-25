package app.morphe.patches.google.common.versions

import app.morphe.patches.google.common.TargetSpec

internal fun taskSwitchTarget(reader: String, namespaceIndex: Int) = TargetSpec(
    className = reader.substringBefore("->"),
    methodName = reader.substringAfter("->").substringBefore("("),
    methodDescriptor = reader.substring(reader.indexOf('(')),
    anchorStrings = listOf("45815656"),
    integers = mapOf("namespace" to namespaceIndex),
    expectedMatches = 1,
    description = "Use the same native Task feature reader for the switch and its consumers."
)

internal fun primaryLocaleTarget(owner: String, name: String, descriptor: String, assistant: String, local: String) =
    TargetSpec(
        className = owner, methodName = name, methodDescriptor = descriptor,
        anchorStrings = listOf("Setting primary locale to Assistant supported.", "Setting primary locale to Gemini only."),
        values = mapOf("assistant" to assistant, "local" to local),
        expectedMatches = 1,
        description = "Save the primary language using Gemini's own locale store in the clone."
    )

private const val ROBIN_LOCALES =
    "Lcom/google/android/apps/search/assistant/surfaces/voice/robin/common/locale/storage/RobinLocales;"

/** The only coroutine that reads both the primary and the secondary RobinLocale. */
internal fun voiceLanguagesTarget(owner: String) = TargetSpec(
    className = owner, methodName = "invokeSuspend", methodDescriptor = "(Ljava/lang/Object;)Ljava/lang/Object;",
    anchorStrings = listOf("a", "b").map { "$ROBIN_LOCALES->$it:${ROBIN_LOCALES.replace("RobinLocales", "RobinLocale")}" },
    expectedMatches = 1,
    description = "Add the Google app's selected voice languages to the list Gemini listens for."
)

internal fun avatarTarget(
    owner: String, first: String, second: String, child: String,
    photoMethod: String, primary: String, backup: String
) = TargetSpec(
    className = owner,
    anchorStrings = listOf("ACCOUNT_AVATAR_FRAGMENT"),
    methodSignatures = listOf(first, second).map {
        "$owner->$it(Landroid/support/v4/app/Fragment;Lcom/google/apps/tiktok/account/AccountId;)$child"
    },
    expectedMatches = 2,
    values = mapOf("photoMethod" to photoMethod, "primary" to primary, "backup" to backup),
    description = "Scope account menu and toolbar avatar fragments to the active local account."
)
