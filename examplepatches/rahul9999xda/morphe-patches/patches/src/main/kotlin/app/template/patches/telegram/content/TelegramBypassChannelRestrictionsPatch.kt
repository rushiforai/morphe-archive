package app.template.patches.telegram.content

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.TELEGRAM_COMPATIBILITY
import app.template.patches.shared.Constants.TELEGRAM_WEB_COMPATIBILITY
import app.template.patches.telegram.CheckCanOpenChat2NormalFingerprint
import app.template.patches.telegram.CheckCanOpenChat3NormalFingerprint
import app.template.patches.telegram.CheckCanOpenChat4NormalFingerprint
import app.template.patches.telegram.CheckCanOpenChat4NormalCurrentFingerprint
import app.template.patches.telegram.CheckCanOpenChat4WebCurrentFingerprint
import app.template.patches.telegram.CheckSensitiveNormalFingerprint
import app.template.patches.telegram.ShowCantOpenAlertNormalFingerprint
import app.template.patches.telegram.CheckCanOpenChat4Web1303Fingerprint
import app.template.patches.telegram.signature.telegramSpoofDependency
import app.template.patches.telegram.Telegram1344GetRestrictionReasonAndroidFingerprint
import app.template.patches.telegram.Telegram1344GetRestrictionReasonWebFingerprint
import app.template.patches.telegram.Telegram1344IsSensitiveAndroidFingerprint
import app.template.patches.telegram.Telegram1344IsSensitiveWebFingerprint
import app.template.patches.telegram.Telegram1344ShowSensitiveContentAndroidFingerprint
import app.template.patches.telegram.Telegram1344ShowSensitiveContentWebFingerprint
import app.template.patches.telegram.Telegram1344MessageObjectSensitiveAndroidFingerprint
import app.template.patches.telegram.Telegram1344MessageObjectSensitiveWebFingerprint
import app.template.patches.telegram.Telegram1344ShowCantOpenAlertAndroidFingerprint
import app.template.patches.telegram.Telegram1344ShowCantOpenAlertWebFingerprint
import app.template.patches.telegram.Telegram1343GetRestrictionReasonAndroidFingerprint
import app.template.patches.telegram.Telegram1343GetRestrictionReasonWebFingerprint
import app.template.patches.telegram.Telegram1343IsSensitiveAndroidFingerprint
import app.template.patches.telegram.Telegram1343IsSensitiveWebFingerprint
import app.template.patches.telegram.Telegram1343ShowSensitiveContentAndroidFingerprint
import app.template.patches.telegram.Telegram1343ShowSensitiveContentWebFingerprint
import app.template.patches.telegram.Telegram1343MessageObjectSensitiveAndroidFingerprint
import app.template.patches.telegram.Telegram1343MessageObjectSensitiveWebFingerprint
import app.template.patches.telegram.Telegram1343ShowCantOpenAlertAndroidFingerprint
import app.template.patches.telegram.Telegram1343ShowCantOpenAlertWebFingerprint
import app.template.patches.telegram.Telegram1342ShowCantOpenAlertAndroidFingerprint
import app.template.patches.telegram.Telegram1342ShowCantOpenAlertWebFingerprint
import app.template.patches.telegram.Telegram1342GetRestrictionReasonAndroidFingerprint
import app.template.patches.telegram.Telegram1342GetRestrictionReasonWebFingerprint
import app.template.patches.telegram.Telegram1342IsSensitiveAndroidFingerprint
import app.template.patches.telegram.Telegram1342IsSensitiveWebFingerprint
import app.template.patches.telegram.Telegram1342ShowSensitiveContentAndroidFingerprint
import app.template.patches.telegram.Telegram1342ShowSensitiveContentWebFingerprint
import app.template.patches.telegram.Telegram1342MessageObjectSensitiveAndroidFingerprint
import app.template.patches.telegram.Telegram1342MessageObjectSensitiveWebFingerprint
import app.template.patches.telegram.Telegram1341GetRestrictionReasonAndroidFingerprint
import app.template.patches.telegram.Telegram1341GetRestrictionReasonWebFingerprint
import app.template.patches.telegram.Telegram1341IsSensitiveAndroidFingerprint
import app.template.patches.telegram.Telegram1341IsSensitiveWebFingerprint
import app.template.patches.telegram.Telegram1341ShowSensitiveContentAndroidFingerprint
import app.template.patches.telegram.Telegram1341ShowSensitiveContentWebFingerprint
import app.template.patches.telegram.Telegram1341MessageObjectSensitiveAndroidFingerprint
import app.template.patches.telegram.Telegram1341MessageObjectSensitiveWebFingerprint
import app.template.patches.telegram.Telegram1340GetRestrictionReasonNormalFingerprint
import app.template.patches.telegram.Telegram1340GetRestrictionReasonWebFingerprint
import app.template.patches.telegram.Telegram1340IsSensitiveNormalFingerprint
import app.template.patches.telegram.Telegram1340IsSensitiveWebFingerprint
import app.template.patches.telegram.Telegram1340ShowSensitiveContentNormalFingerprint
import app.template.patches.telegram.Telegram1340ShowSensitiveContentWebFingerprint
import app.template.patches.telegram.Telegram1340MessageObjectIsSensitiveNormalFingerprint
import app.template.patches.telegram.Telegram1340MessageObjectIsSensitiveWebFingerprint
import app.template.patches.telegram.Telegram1331GetRestrictionReasonNormalFingerprint
import app.template.patches.telegram.Telegram1331GetRestrictionReasonWebFingerprint
import app.template.patches.telegram.Telegram1331ShowSensitiveContentNormalFingerprint
import app.template.patches.telegram.Telegram1331ShowSensitiveContentWebFingerprint
import app.template.patches.telegram.TelegramR8GetRestrictionReasonNormalFingerprint
import app.template.patches.telegram.TelegramR8GetRestrictionReasonWebFingerprint
import app.template.patches.telegram.TelegramR8IsSensitiveNormalFingerprint
import app.template.patches.telegram.TelegramR8IsSensitiveWebFingerprint
import app.template.patches.telegram.TelegramR8ShowSensitiveContentNormalFingerprint
import app.template.patches.telegram.TelegramR8ShowSensitiveContentWebFingerprint
import app.template.patches.telegram.TelegramR8ShowCantOpenAlertNormalFingerprint
import app.template.patches.telegram.TelegramR8ShowCantOpenAlertWebFingerprint

private val getRestrictionReasonFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "getRestrictionReason",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/util/ArrayList;"),
)

private val setContentSettingsFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "setContentSettings",
    returnType = "V",
    parameters = listOf("Z"),
)

private val messagesControllerIsSensitiveFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "isSensitive",
    returnType = "Z",
    parameters = listOf("Ljava/util/ArrayList;"),
)

private val messageObjectIsSensitiveFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessageObject;",
    name = "isSensitive",
    returnType = "Z",
    parameters = emptyList(),
)

private val messageObjectIsHiddenSensitiveFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessageObject;",
    name = "isHiddenSensitive",
    returnType = "Z",
    parameters = emptyList(),
)

private val showSensitiveContentFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "showSensitiveContent",
    returnType = "Z",
    parameters = emptyList(),
)

// Telegram Web 13.0.2 legacy/current descriptor; Web 13.0.3 keeps s2.
private val showCantOpenAlertWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "showCantOpenAlert",
    returnType = "V",
    parameters = listOf(
        "Lorg/telegram/ui/ActionBar/s2;",
        "Ljava/lang/String;",
    ),
)

// Telegram 13.0.2 legacy descriptor; Telegram 13.0.3 uses ActionBar/r2.
private val showCantOpenAlertNormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "showCantOpenAlert",
    returnType = "V",
    parameters = listOf(
        "Lorg/telegram/ui/ActionBar/s2;",
        "Ljava/lang/String;",
    ),
)

private val checkChannelErrorFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "checkChannelError",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "J"),
)

private val checkSensitiveWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "checkSensitive",
    returnType = "V",
    parameters = listOf(
        "Lorg/telegram/ui/ActionBar/s2;",
        "J",
        "Ljava/lang/Runnable;",
        "Ljava/lang/Runnable;",
    ),
)

// Telegram 13.0.2 legacy descriptor; Telegram 13.0.3 uses ActionBar/r2.
private val checkSensitiveNormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "checkSensitive",
    returnType = "V",
    parameters = listOf(
        "Lorg/telegram/ui/ActionBar/s2;",
        "J",
        "Ljava/lang/Runnable;",
        "Ljava/lang/Runnable;",
    ),
)

private val checkCanOpenChat2WebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "checkCanOpenChat",
    returnType = "Z",
    parameters = listOf(
        "Landroid/os/Bundle;",
        "Lorg/telegram/ui/ActionBar/s2;",
    ),
)

// Telegram 13.0.2 legacy descriptor; Telegram 13.0.3 uses ActionBar/r2.
private val checkCanOpenChat2NormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "checkCanOpenChat",
    returnType = "Z",
    parameters = listOf(
        "Landroid/os/Bundle;",
        "Lorg/telegram/ui/ActionBar/s2;",
    ),
)

private val checkCanOpenChat3WebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "checkCanOpenChat",
    returnType = "Z",
    parameters = listOf(
        "Landroid/os/Bundle;",
        "Lorg/telegram/ui/ActionBar/s2;",
        "Lorg/telegram/messenger/MessageObject;",
    ),
)

// Telegram 13.0.2 legacy descriptor; Telegram 13.0.3 uses ActionBar/r2.
private val checkCanOpenChat3NormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "checkCanOpenChat",
    returnType = "Z",
    parameters = listOf(
        "Landroid/os/Bundle;",
        "Lorg/telegram/ui/ActionBar/s2;",
        "Lorg/telegram/messenger/MessageObject;",
    ),
)

private val checkCanOpenChat4WebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "checkCanOpenChat",
    returnType = "Z",
    parameters = listOf(
        "Landroid/os/Bundle;",
        "Lorg/telegram/ui/ActionBar/s2;",
        "Lorg/telegram/messenger/MessageObject;",
        "Lie/e;",
    ),
)

// Legacy Telegram 13.0.2 descriptor; Telegram 13.1.1 uses Lge/e;.
private val checkCanOpenChat4NormalFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "checkCanOpenChat",
    returnType = "Z",
    parameters = listOf(
        "Landroid/os/Bundle;",
        "Lorg/telegram/ui/ActionBar/s2;",
        "Lorg/telegram/messenger/MessageObject;",
        "Lfe/e;",
    ),
)


@Suppress("unused")
val telegramBypassChannelRestrictionsPatch = bytecodePatch(
    name = "Bypass channel restrictions",
    description = "Allows opening and viewing content from restricted, sensitive, and copyright-restricted channels.",
) {
    compatibleWith(
        TELEGRAM_COMPATIBILITY,
        TELEGRAM_WEB_COMPATIBILITY,
    )
    dependsOn(telegramSpoofDependency())

    execute {
        fun resolveVariantMethod(
            vararg fingerprints: Fingerprint,
            methodName: String,
        ) = requireNotNull(
            fingerprints.firstNotNullOfOrNull { it.methodOrNull },
        ) {
            "Failed to match Telegram fingerprint for $methodName"
        }

        // Resolve a single complete current-R8 variant. Do not mix fingerprints
        // from Android and Web: the obfuscated owners are different even
        // where method names happen to be the same.
        val current1344Android = Telegram1344GetRestrictionReasonAndroidFingerprint.methodOrNull
        val current1344Web = Telegram1344GetRestrictionReasonWebFingerprint.methodOrNull
        val current1343Android = Telegram1343GetRestrictionReasonAndroidFingerprint.methodOrNull
        val current1343Web = Telegram1343GetRestrictionReasonWebFingerprint.methodOrNull
        val current1342Android = Telegram1342GetRestrictionReasonAndroidFingerprint.methodOrNull
        val current1342Web = Telegram1342GetRestrictionReasonWebFingerprint.methodOrNull
        val current1341Android = Telegram1341GetRestrictionReasonAndroidFingerprint.methodOrNull
        val current1341Web = Telegram1341GetRestrictionReasonWebFingerprint.methodOrNull
        val current1340Android = Telegram1340GetRestrictionReasonNormalFingerprint.methodOrNull
        val current1340Web = Telegram1340GetRestrictionReasonWebFingerprint.methodOrNull
        val current1331Android = Telegram1331GetRestrictionReasonNormalFingerprint.methodOrNull
        val current1331Web = Telegram1331GetRestrictionReasonWebFingerprint.methodOrNull
        val normalGetRestrictionReason = current1331Android
            ?: TelegramR8GetRestrictionReasonNormalFingerprint.methodOrNull
        val webGetRestrictionReason = current1331Web
            ?: TelegramR8GetRestrictionReasonWebFingerprint.methodOrNull
        val matchedCurrentVariants = listOfNotNull(
            current1344Android?.let { "android1344" },
            current1344Web?.let { "web1344" },
            current1343Android?.let { "android1343" },
            current1343Web?.let { "web1343" },
            current1342Android?.let { "android1342" },
            current1342Web?.let { "web1342" },
            current1341Android?.let { "android1341" },
            current1341Web?.let { "web1341" },
            current1340Android?.let { "android1340" },
            current1340Web?.let { "web1340" },
            current1331Android?.let { "android1331" },
            current1331Web?.let { "web1331" },
            normalGetRestrictionReason?.takeIf { current1331Android == null }?.let { "android" },
            webGetRestrictionReason?.takeIf { current1331Web == null }?.let { "web" },
        )
        require(matchedCurrentVariants.size <= 1) {
            "Multiple current R8 Bypass Channel Restrictions variants matched: $matchedCurrentVariants"
        }
        val currentVariant = matchedCurrentVariants.singleOrNull()
        if (currentVariant in setOf("android1344", "web1344", "android1343", "web1343", "android1342", "web1342", "android1341", "web1341", "android1340", "web1340")) {
            val isAndroid = currentVariant == "android1344" || currentVariant == "android1343" || currentVariant == "android1342" || currentVariant == "android1341" || currentVariant == "android1340"
            val is1344 = currentVariant == "android1344" || currentVariant == "web1344"
            val is1343 = currentVariant == "android1343" || currentVariant == "web1343"
            val is1342 = currentVariant == "android1342" || currentVariant == "web1342"
            val is1341 = currentVariant == "android1341" || currentVariant == "web1341"
            // 13.4.1 and 13.4.0 APKs have independently verified equivalents:
            // Android e47.E1/H2/g5 + bw6.o4; Web i47.E1/I2/h5 + dw6.o4.
            val getReason = when {
                is1344 && isAndroid -> current1344Android
                is1344 -> current1344Web
                is1343 && isAndroid -> current1343Android
                is1343 -> current1343Web
                is1342 && isAndroid -> current1342Android
                is1342 -> current1342Web
                is1341 && isAndroid -> current1341Android
                is1341 -> current1341Web
                isAndroid -> current1340Android
                else -> current1340Web
            }
            val isSensitive = when {
                is1344 && isAndroid -> Telegram1344IsSensitiveAndroidFingerprint.methodOrNull
                is1344 -> Telegram1344IsSensitiveWebFingerprint.methodOrNull
                is1343 && isAndroid -> Telegram1343IsSensitiveAndroidFingerprint.methodOrNull
                is1343 -> Telegram1343IsSensitiveWebFingerprint.methodOrNull
                is1342 && isAndroid -> Telegram1342IsSensitiveAndroidFingerprint.methodOrNull
                is1342 -> Telegram1342IsSensitiveWebFingerprint.methodOrNull
                is1341 && isAndroid -> Telegram1341IsSensitiveAndroidFingerprint.methodOrNull
                is1341 -> Telegram1341IsSensitiveWebFingerprint.methodOrNull
                isAndroid -> Telegram1340IsSensitiveNormalFingerprint.methodOrNull
                else -> Telegram1340IsSensitiveWebFingerprint.methodOrNull
            }
            val showSensitive = when {
                is1344 && isAndroid -> Telegram1344ShowSensitiveContentAndroidFingerprint.methodOrNull
                is1344 -> Telegram1344ShowSensitiveContentWebFingerprint.methodOrNull
                is1343 && isAndroid -> Telegram1343ShowSensitiveContentAndroidFingerprint.methodOrNull
                is1343 -> Telegram1343ShowSensitiveContentWebFingerprint.methodOrNull
                is1342 && isAndroid -> Telegram1342ShowSensitiveContentAndroidFingerprint.methodOrNull
                is1342 -> Telegram1342ShowSensitiveContentWebFingerprint.methodOrNull
                is1341 && isAndroid -> Telegram1341ShowSensitiveContentAndroidFingerprint.methodOrNull
                is1341 -> Telegram1341ShowSensitiveContentWebFingerprint.methodOrNull
                isAndroid -> Telegram1340ShowSensitiveContentNormalFingerprint.methodOrNull
                else -> Telegram1340ShowSensitiveContentWebFingerprint.methodOrNull
            }
            val messageSensitive = when {
                is1344 && isAndroid -> Telegram1344MessageObjectSensitiveAndroidFingerprint.methodOrNull
                is1344 -> Telegram1344MessageObjectSensitiveWebFingerprint.methodOrNull
                is1343 && isAndroid -> Telegram1343MessageObjectSensitiveAndroidFingerprint.methodOrNull
                is1343 -> Telegram1343MessageObjectSensitiveWebFingerprint.methodOrNull
                is1342 && isAndroid -> Telegram1342MessageObjectSensitiveAndroidFingerprint.methodOrNull
                is1342 -> Telegram1342MessageObjectSensitiveWebFingerprint.methodOrNull
                is1341 && isAndroid -> Telegram1341MessageObjectSensitiveAndroidFingerprint.methodOrNull
                is1341 -> Telegram1341MessageObjectSensitiveWebFingerprint.methodOrNull
                isAndroid -> Telegram1340MessageObjectIsSensitiveNormalFingerprint.methodOrNull
                else -> Telegram1340MessageObjectIsSensitiveWebFingerprint.methodOrNull
            }
            requireNotNull(getReason).addInstructions(0, "const/4 v0, 0x0\nreturn-object v0")
            requireNotNull(isSensitive) {
                "Missing Telegram ${if (is1344) "13.4.4" else if (is1343) "13.4.3" else if (is1342) "13.4.2" else "13.4.x"} ${if (isAndroid) "Android" else "Web"} restriction predicate"
            }.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
            requireNotNull(showSensitive) {
                "Missing Telegram ${if (is1343) "13.4.3" else if (is1342) "13.4.2" else "13.4.x"} ${if (isAndroid) "Android" else "Web"} sensitive-content setting"
            }.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
            requireNotNull(messageSensitive) {
                "Missing Telegram ${if (is1343) "13.4.3" else if (is1342) "13.4.2" else "13.4.x"} MessageObject.o4()Z restriction gate"
            }.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
            val showCantOpenAlert = when {
                is1344 && isAndroid -> Telegram1344ShowCantOpenAlertAndroidFingerprint.methodOrNull
                is1344 -> Telegram1344ShowCantOpenAlertWebFingerprint.methodOrNull
                is1343 && isAndroid -> Telegram1343ShowCantOpenAlertAndroidFingerprint.methodOrNull
                is1343 -> Telegram1343ShowCantOpenAlertWebFingerprint.methodOrNull
                isAndroid -> Telegram1342ShowCantOpenAlertAndroidFingerprint.methodOrNull
                else -> Telegram1342ShowCantOpenAlertWebFingerprint.methodOrNull
            }
            requireNotNull(showCantOpenAlert) {
                "Missing Telegram ${if (is1344) "13.4.4" else if (is1343) "13.4.3" else "13.4.x"} ${if (isAndroid) "Android" else "Web"} showCantOpenAlert(String, ActionBar)"
            }.addInstructions(0, "return-void")
            return@execute
        }
        if (currentVariant == "android1331" || currentVariant == "web1331") {
            // In 13.3.1 the restriction-reason parser is H1(ArrayList)String,
            // the sensitive-content visibility gate is f5()Z. These are distinct
            // from the old controller methods; do not patch the broad chat-opening callback.
            requireNotNull(if (currentVariant == "android1331") current1331Android else current1331Web)
                .addInstructions(0, "const/4 v0, 0x0\nreturn-object v0")
            val showSensitive = if (currentVariant == "android1331")
                Telegram1331ShowSensitiveContentNormalFingerprint.methodOrNull
            else Telegram1331ShowSensitiveContentWebFingerprint.methodOrNull
            requireNotNull(showSensitive) { "Missing 13.3.1 sensitive-content visibility gate" }
                .addInstructions(0, "const/4 v0, 0x1\nreturn v0")
            return@execute
        }
        if (currentVariant != null) {
            val getRestrictionReason = if (currentVariant == "android") {
                requireNotNull(normalGetRestrictionReason)
            } else {
                requireNotNull(webGetRestrictionReason)
            }
            getRestrictionReason.addInstructions(0, """
                const/4 v0, 0x0
                return-object v0
            """)

            val isSensitive = if (currentVariant == "android") {
                requireNotNull(TelegramR8IsSensitiveNormalFingerprint.methodOrNull) {
                    "Missing Android R8 MessagesController.isSensitive(ArrayList)Z"
                }
            } else {
                requireNotNull(TelegramR8IsSensitiveWebFingerprint.methodOrNull) {
                    "Missing Web R8 MessagesController.isSensitive(ArrayList)Z"
                }
            }
            isSensitive.addInstructions(0, """
                const/4 v0, 0x0
                return v0
            """)

            // Do not override MessageObject.q4()/y3() or the broad controller E(...)
            // callback. DEX inspection shows q4 is a send-state predicate and y3 is
            // the imported-forward predicate; E participates in normal message actions.
            // They are not restriction gates and their old constant returns broke
            // normal share-with-comment / forwarding flows.

            val showSensitiveContent = if (currentVariant == "android") {
                requireNotNull(TelegramR8ShowSensitiveContentNormalFingerprint.methodOrNull) {
                    "Missing Android R8 showSensitiveContent()Z"
                }
            } else {
                requireNotNull(TelegramR8ShowSensitiveContentWebFingerprint.methodOrNull) {
                    "Missing Web R8 showSensitiveContent()Z"
                }
            }
            showSensitiveContent.addInstructions(0, """
                const/4 v0, 0x1
                return v0
            """)

            val showCantOpenAlert = if (currentVariant == "android") {
                    requireNotNull(TelegramR8ShowCantOpenAlertNormalFingerprint.methodOrNull) {
                        "Missing Android R8 showCantOpenAlert(String, ActionBar)"
                    }
                } else {
                    requireNotNull(TelegramR8ShowCantOpenAlertWebFingerprint.methodOrNull) {
                        "Missing Web R8 showCantOpenAlert(String, ActionBar)"
                    }
                }
            showCantOpenAlert.addInstructions(0, "return-void")

            return@execute
        }

        getRestrictionReasonFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """,
        )

        setContentSettingsFingerprint.method.addInstructions(0, "const/4 p1, 0x1")

        messagesControllerIsSensitiveFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )
        messageObjectIsSensitiveFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )
        messageObjectIsHiddenSensitiveFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )
        showSensitiveContentFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )

        resolveVariantMethod(
            showCantOpenAlertWebFingerprint,
            showCantOpenAlertNormalFingerprint,
            ShowCantOpenAlertNormalFingerprint,
            methodName = "showCantOpenAlert",
        ).addInstructions(0, "return-void")

        checkChannelErrorFingerprint.method.addInstructions(0, "return-void")

        resolveVariantMethod(
            checkSensitiveWebFingerprint,
            checkSensitiveNormalFingerprint,
            CheckSensitiveNormalFingerprint,
            methodName = "checkSensitive",
        ).addInstructions(
            0,
            """
                if-eqz p4, :morphe_check_sensitive_skip
                invoke-interface {p4}, Ljava/lang/Runnable;->run()V
                :morphe_check_sensitive_skip
                return-void
            """,
        )

        listOf(
            resolveVariantMethod(
                checkCanOpenChat2WebFingerprint,
                checkCanOpenChat2NormalFingerprint,
                CheckCanOpenChat2NormalFingerprint,
                methodName = "checkCanOpenChat/2",
            ),
            resolveVariantMethod(
                checkCanOpenChat3WebFingerprint,
                checkCanOpenChat3NormalFingerprint,
                CheckCanOpenChat3NormalFingerprint,
                methodName = "checkCanOpenChat/3",
            ),
            resolveVariantMethod(
                checkCanOpenChat4WebFingerprint,
                checkCanOpenChat4NormalFingerprint,
                CheckCanOpenChat4NormalCurrentFingerprint,
                CheckCanOpenChat4WebCurrentFingerprint,
                CheckCanOpenChat4Web1303Fingerprint,
                methodName = "checkCanOpenChat/4",
            ),
        ).forEach { method ->
            method.addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    return v0
                """,
            )
        }
    }
}
