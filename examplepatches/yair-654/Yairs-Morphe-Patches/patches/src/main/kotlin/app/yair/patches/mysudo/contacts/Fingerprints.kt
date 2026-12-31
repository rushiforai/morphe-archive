package app.yair.patches.mysudo.contacts

import app.morphe.patcher.Fingerprint

internal const val CONTACTS = "Lcom/anonyome/contacts/core/internal/b;"
internal const val LOOKUPS = "Lcom/anonyome/contacts/core/internal/data/i;"

/** The results of earlier lookups, saved on the phone. */
internal const val SAVED_LOOKUPS = "Lcom/anonyome/contacts/core/internal/infra/b;"

internal const val STATUS = "Lcom/anonyome/contacts/core/entity/EncryptionStatus;"
internal const val METHOD_KIND = "Lcom/anonyome/contacts/core/entity/ContactMethodKind;"
internal const val NETWORK_STATUS = "Lcom/anonyome/contacts/ui/common/NetworkEncryptionStatus;"

/** One phone number, email address or handle of a contact. */
internal const val CONTACT_METHOD = "Lav3;"

/** Whether a [CONTACT_METHOD] is a handle of the type "Sudo". */
internal const val IS_MYSUDO_HANDLE = "Liug;->H0($CONTACT_METHOD)Z"

private const val SCREEN_HELPERS = "Lcom/anonyome/contacts/ui/common/worker"

/** At app start: looks up all contacts that are saved in MySudo or assigned to a Sudo. */
internal object LookUpAtStartFingerprint : Fingerprint(
    definingClass = CONTACTS,
    returnType = "V",
    parameters = listOf(),
    strings = listOf("initResolvingContactEncryptionStatus"),
)

/** The contact list: returns everything that's known, and looks up what isn't. */
internal object LookUpForListFingerprint : Fingerprint(
    definingClass = LOOKUPS,
    name = "b",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lkotlin/coroutines/jvm/internal/ContinuationImpl;"),
)

/** A contact's page: looks up all numbers, email addresses and handles of that contact. */
internal object LookUpForPageFingerprint : Fingerprint(
    definingClass = "$SCREEN_HELPERS/b;",
    name = "b",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/util/Set;", "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"),
)

/** Decides which contacts get a call, video call and message button. */
internal object ContactButtonsFingerprint : Fingerprint(
    definingClass = "$SCREEN_HELPERS/ContactMethodActionsWorker\$getDetails\$7;",
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
)

/** Each time a contact method is read from the phone or created. */
internal object ContactMethodFingerprint : Fingerprint(
    definingClass = CONTACT_METHOD,
    name = "<init>",
    returnType = "V",
)
