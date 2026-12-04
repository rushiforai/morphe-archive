package app.docbt.patched_up.kleinanzeigen.notifications

import app.morphe.patcher.extensions.InstructionExtensions
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private val COMPAT = Compatibility(
    name = "Kleinanzeigen",
    packageName = "com.ebay.kleinanzeigen",
    appIconColor = 0x2EAD33,
    targets = listOf(
        // Any version. Verified on 2026.48.1 (docs/compatibility.md). The patch validates its injection points
        // at patch time and falls back to the stable Firebase entry point, or fails with a clear error
        // instead of patching blindly. Morphe expresses "any version" as a single null-version target.
        AppTarget(version = null),
    ),
)

/** Server `activity` types that must never be suppressed (personal messages). */
internal val NEVER_BLOCKED_TYPES = setOf("CONVERSATION", "CONVERSATION_RELOAD")

/** `activity` types (ebk developer push-simulation enum, 2026.48.1) per option. */
internal val SAVED_SEARCH_TYPES = listOf("SAVED_SEARCH")
internal val PRICE_CHANGE_TYPES = listOf("FOLLOW_AD")
internal val FAVORITE_UPDATE_TYPES = listOf(
    "FOLLOW_AD_LIVE_SINCE_14_DAYS",
    "FOLLOW_AD_DESCRIPTION_CHANGED",
    "FOLLOW_AD_IMAGE_ADDED",
)
internal val FOLLOWED_USER_TYPES = listOf("FOLLOW_USER")

/** Recommendations are GENERIC_PUSH messages that deep-link to /empfehlungen (developer push simulation). */
internal const val RECOMMENDATION_TYPE = "GENERIC_PUSH"
internal const val RECOMMENDATION_URL_FRAGMENT = "/empfehlungen"

internal const val LOG_TAG = "MorpheNotifFilter"

private val TYPE_LIST_REGEX = Regex("^\\s*([A-Z0-9_]+\\s*(,\\s*[A-Z0-9_]+\\s*)*)?$")

/** Parses the comma separated "additional types" option. Throws on invalid input or never-blocked types. */
internal fun parseAdditionalTypes(value: String?): List<String> {
    if (value.isNullOrBlank()) return emptyList()
    if (!TYPE_LIST_REGEX.matches(value)) {
        throw PatchException("Additional blocked types must be comma separated UPPER_CASE identifiers: $value")
    }
    val types = value.split(',').map { it.trim() }.filter { it.isNotEmpty() }
    val forbidden = types.filter { it in NEVER_BLOCKED_TYPES }
    if (forbidden.isNotEmpty()) {
        throw PatchException("Personal message types cannot be blocked: $forbidden")
    }
    return types
}

/** Builds the list of exactly matched `activity` types to suppress. */
internal fun blockedTypes(
    savedSearch: Boolean,
    priceChange: Boolean,
    favoriteUpdates: Boolean,
    followedUsers: Boolean,
    additional: List<String>,
): List<String> = buildList {
    if (savedSearch) addAll(SAVED_SEARCH_TYPES)
    if (priceChange) addAll(PRICE_CHANGE_TYPES)
    if (favoriteUpdates) addAll(FAVORITE_UPDATE_TYPES)
    if (followedUsers) addAll(FOLLOWED_USER_TYPES)
    addAll(additional)
}.distinct().also { types ->
    check(types.none { it in NEVER_BLOCKED_TYPES }) { "Personal message types cannot be blocked" }
}

/**
 * Smali inserted in front of the displayer's `activity` field read.
 * [s] and [t] are scratch registers that are proven dead at that point; [model] holds the PushNotification.
 * Unknown or null types fall through to `:filter_pass`, i.e. the original code path.
 */
internal fun buildDisplayerFilterSmali(
    s: Int,
    t: Int,
    model: Int,
    activityField: String,
    urlField: String?,
    types: List<String>,
    blockRecommendations: Boolean,
    log: Boolean,
): String = buildString {
    appendLine("iget-object v$s, v$model, $activityField")
    appendLine("if-eqz v$s, :filter_pass")
    if (log) {
        appendLine("const-string v$t, \"$LOG_TAG\"")
        appendLine("invoke-static {v$t, v$s}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I")
    }
    for (type in types) {
        appendLine("const-string v$t, \"$type\"")
        appendLine("invoke-virtual {v$t, v$s}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z")
        appendLine("move-result v$t")
        appendLine("if-nez v$t, :filter_block")
    }
    if (blockRecommendations) {
        requireNotNull(urlField) { "URL field required for recommendation filter" }
        appendLine("const-string v$t, \"$RECOMMENDATION_TYPE\"")
        appendLine("invoke-virtual {v$t, v$s}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z")
        appendLine("move-result v$t")
        appendLine("if-eqz v$t, :filter_pass")
        appendLine("iget-object v$s, v$model, $urlField")
        appendLine("if-eqz v$s, :filter_pass")
        appendLine("const-string v$t, \"$RECOMMENDATION_URL_FRAGMENT\"")
        appendLine("invoke-virtual {v$s, v$t}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z")
        appendLine("move-result v$t")
        appendLine("if-nez v$t, :filter_block")
    }
    appendLine("goto :filter_pass")
    appendLine(":filter_block")
    if (log) {
        appendLine("const-string v$t, \"$LOG_TAG\"")
        appendLine("const-string v$s, \"suppressed\"")
        appendLine("invoke-static {v$t, v$s}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I")
    }
    appendLine("goto :filter_exit")
    append(":filter_pass")
}

/** FCM data keys of the app push (ebk.core.notifications.k): type and deep link. */
internal const val DATA_KEY_ACTIVITY = "activity"
internal val DATA_KEYS_URL = listOf("url", "generic_url")

/** Firebase marks notification payloads (displayed by the SDK itself in the background) with these keys. */
internal val NOTIFICATION_PAYLOAD_KEYS = listOf("gcm.n.e", "gcm.notification.e")

/** Braze push markers: `_ab=true`; displayable Braze pushes carry title "t" and alert "a" (BrazeNotificationUtils). */
internal const val BRAZE_FLAG_KEY = "_ab"
internal val BRAZE_DISPLAY_KEYS = listOf("t", "a")

private const val BUNDLE = "Landroid/os/Bundle;"
private const val GET_STRING = "$BUNDLE->getString(Ljava/lang/String;)Ljava/lang/String;"
private const val CONTAINS_KEY = "$BUNDLE->containsKey(Ljava/lang/String;)Z"
private const val LOG_I = "Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I"

/**
 * Smali inserted at the start of `FirebaseMessagingService.handleIntent(Intent)`.
 * [intent] is the Intent parameter register; [b], [s], [t] are free local registers (< v16, unset at method start).
 * A blocked message returns before the SDK dispatches it; everything else falls through to `:entry_pass`.
 *
 * - [requireNotificationPayload]: only act on Firebase notification payloads (the app's own displayer filter
 *   handles data messages and keeps their side effects).
 * - [blockBrazeDisplay]: drop displayable Braze pushes (fallback when the Braze SDK hook is unavailable).
 */
internal fun buildEntryFilterSmali(
    intent: Int,
    b: Int,
    s: Int,
    t: Int,
    types: List<String>,
    blockRecommendations: Boolean,
    requireNotificationPayload: Boolean,
    blockBrazeDisplay: Boolean,
    logType: Boolean,
    logBlock: Boolean,
): String = buildString {
    fun containsKeyOrPass(key: String) {
        appendLine("const-string v$t, \"$key\"")
        appendLine("invoke-virtual {v$b, v$t}, $CONTAINS_KEY")
        appendLine("move-result v$t")
        appendLine("if-eqz v$t, :entry_pass")
    }
    appendLine("move-object/from16 v$b, v$intent")
    appendLine("invoke-virtual {v$b}, Landroid/content/Intent;->getExtras()Landroid/os/Bundle;")
    appendLine("move-result-object v$b")
    appendLine("if-eqz v$b, :entry_pass")
    if (blockBrazeDisplay) {
        appendLine("const-string v$t, \"$BRAZE_FLAG_KEY\"")
        appendLine("invoke-virtual {v$b, v$t}, $GET_STRING")
        appendLine("move-result-object v$s")
        appendLine("const-string v$t, \"true\"")
        appendLine("invoke-virtual {v$t, v$s}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z")
        appendLine("move-result v$t")
        appendLine("if-eqz v$t, :entry_not_braze")
        BRAZE_DISPLAY_KEYS.forEach(::containsKeyOrPass)
        appendLine("goto :entry_block")
        appendLine(":entry_not_braze")
    }
    if (types.isNotEmpty() || blockRecommendations) {
        if (requireNotificationPayload) {
            NOTIFICATION_PAYLOAD_KEYS.forEachIndexed { index, key ->
                appendLine("const-string v$t, \"$key\"")
                appendLine("invoke-virtual {v$b, v$t}, $CONTAINS_KEY")
                appendLine("move-result v$t")
                if (index < NOTIFICATION_PAYLOAD_KEYS.lastIndex) {
                    appendLine("if-nez v$t, :entry_payload")
                } else {
                    appendLine("if-eqz v$t, :entry_pass")
                }
            }
            appendLine(":entry_payload")
        }
        appendLine("const-string v$t, \"$DATA_KEY_ACTIVITY\"")
        appendLine("invoke-virtual {v$b, v$t}, $GET_STRING")
        appendLine("move-result-object v$s")
        appendLine("if-eqz v$s, :entry_pass")
        if (logType) {
            appendLine("const-string v$t, \"$LOG_TAG\"")
            appendLine("invoke-static {v$t, v$s}, $LOG_I")
        }
        for (type in types) {
            appendLine("const-string v$t, \"$type\"")
            appendLine("invoke-virtual {v$t, v$s}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z")
            appendLine("move-result v$t")
            appendLine("if-nez v$t, :entry_block")
        }
        if (blockRecommendations) {
            appendLine("const-string v$t, \"$RECOMMENDATION_TYPE\"")
            appendLine("invoke-virtual {v$t, v$s}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z")
            appendLine("move-result v$t")
            appendLine("if-eqz v$t, :entry_pass")
            DATA_KEYS_URL.forEachIndexed { index, key ->
                appendLine("const-string v$t, \"$key\"")
                appendLine("invoke-virtual {v$b, v$t}, $GET_STRING")
                appendLine("move-result-object v$s")
                appendLine("if-eqz v$s, :entry_url_$index")
                appendLine("const-string v$t, \"$RECOMMENDATION_URL_FRAGMENT\"")
                appendLine("invoke-virtual {v$s, v$t}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z")
                appendLine("move-result v$t")
                appendLine("if-nez v$t, :entry_block")
                // The app uses the first present key only.
                appendLine("goto :entry_pass")
                appendLine(":entry_url_$index")
            }
        }
    }
    appendLine("goto :entry_pass")
    appendLine(":entry_block")
    if (logBlock) {
        appendLine("const-string v$t, \"$LOG_TAG\"")
        appendLine("const-string v$s, \"suppressed at entry\"")
        appendLine("invoke-static {v$t, v$s}, $LOG_I")
    }
    appendLine("return-void")
    append(":entry_pass")
}

private fun FieldReference.smali() = "$definingClass->$name:$type"

/** All registers an instruction reads or writes; wide pairs are covered conservatively by also adding r+1. */
private fun Instruction.referencedRegisters(): Set<Int> {
    val regs = mutableSetOf<Int>()
    when (this) {
        is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG)
            .take(registerCount).forEach { regs += it }
        is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).forEach { regs += it }
        else -> {
            if (this is OneRegisterInstruction) regs += registerA
            if (this is TwoRegisterInstruction) regs += registerB
            if (this is ThreeRegisterInstruction) regs += registerC
        }
    }
    return regs.flatMap { listOf(it, it + 1) }.toSet()
}

private fun Instruction.writesRegister(register: Int) =
    opcode.setsRegister() && this is OneRegisterInstruction && registerA == register

/**
 * Finds two scratch registers that are dead at [fromIndex]: no instruction from [fromIndex] to the end of the
 * method references them, no branch in that range leaves it backwards, and no try block covers it.
 */
private fun MutableMethod.deadScratchRegisters(fromIndex: Int, exclude: Set<Int>): Pair<Int, Int> {
    val impl = implementation ?: throw PatchException("No implementation: $this")
    val instructions = impl.instructions
    val tail = instructions.subList(fromIndex, instructions.size)
    tail.forEach { instruction ->
        if (instruction.opcode.name.endsWith("SWITCH") || instruction.opcode.name.endsWith("PAYLOAD")) {
            throw PatchException("Unexpected switch in displayer tail; refusing to pick scratch registers")
        }
        if (instruction is BuilderOffsetInstruction && instruction.target.location.index < fromIndex) {
            throw PatchException("Backward branch in displayer tail; refusing to pick scratch registers")
        }
    }
    impl.tryBlocks.forEach { tryBlock ->
        if (tryBlock.end.location.index > fromIndex) {
            throw PatchException("Try block covers displayer tail; refusing to pick scratch registers")
        }
    }
    val used = tail.flatMap { it.referencedRegisters() }.toSet() + exclude
    // 4-bit registers so that invoke-virtual {vT, vS} (format 35c) can encode them.
    val free = (0 until minOf(16, impl.registerCount)).filter { it !in used }
    if (free.size < 2) throw PatchException("No two dead registers below v16 in displayer tail")
    return free[0] to free[1]
}

@Suppress("unused")
val filterNotificationsPatch = bytecodePatch(
    name = "Filter Notifications",
    description = "Suppresses unwanted notifications from saved searches, recommendations and marketing " +
        "while preserving personal messages and important account notifications.",
) {
    compatibleWith(COMPAT)

    val blockSavedSearches by booleanOption(
        key = "blockSavedSearches",
        default = true,
        title = "Block saved search notifications",
        description = "Suppresses pushes for new results of saved searches (type SAVED_SEARCH). " +
            "The saved searches themselves are not changed.",
    )
    val blockPriceChanges by booleanOption(
        key = "blockPriceChanges",
        default = true,
        title = "Block price change notifications",
        description = "Suppresses pushes about watched (favorite) ads, e.g. price changes (type FOLLOW_AD).",
    )
    val blockRecommendations by booleanOption(
        key = "blockRecommendations",
        default = true,
        title = "Block recommendation notifications",
        description = "Suppresses generic pushes that link to recommendations (GENERIC_PUSH with /empfehlungen).",
    )
    val blockMarketing by booleanOption(
        key = "blockMarketing",
        default = true,
        title = "Block marketing notifications",
        description = "Suppresses push notifications displayed by the Braze marketing SDK. " +
            "Security (2FA) and app pushes are not affected.",
    )
    val blockFavoriteUpdates by booleanOption(
        key = "blockFavoriteUpdates",
        default = true,
        title = "Block other favorite ad updates",
        description = "Suppresses pushes about description changes, new images or 14-day reminders of " +
            "watched ads (FOLLOW_AD_DESCRIPTION_CHANGED, FOLLOW_AD_IMAGE_ADDED, FOLLOW_AD_LIVE_SINCE_14_DAYS).",
    )
    val blockFollowedUsers by booleanOption(
        key = "blockFollowedUsers",
        default = true,
        title = "Block followed user notifications",
        description = "Suppresses pushes about new ads of followed users (type FOLLOW_USER).",
    )
    val additionalBlockedTypes by stringOption(
        key = "additionalBlockedTypes",
        default = "",
        title = "Additional blocked types",
        description = "Comma separated list of further push types to suppress (exact match, e.g. TYPE_A,TYPE_B). " +
            "Personal message types cannot be blocked.",
    )
    val logNotificationTypes by booleanOption(
        key = "logNotificationTypes",
        default = true,
        title = "Log notification types",
        description = "Writes only the push type (no content) to logcat under the tag $LOG_TAG, " +
            "to identify unknown types via ADB.",
    )

    execute {
        with(InstructionExtensions) {
            val types = blockedTypes(
                savedSearch = blockSavedSearches == true,
                priceChange = blockPriceChanges == true,
                favoriteUpdates = blockFavoriteUpdates == true,
                followedUsers = blockFollowedUsers == true,
                additional = parseAdditionalTypes(additionalBlockedTypes),
            )
            val filterRecommendations = blockRecommendations == true
            val filterMarketing = blockMarketing == true
            val log = logNotificationTypes == true
            val appFilterWanted = types.isNotEmpty() || filterRecommendations

            // Phase 1: resolve and validate every injection point WITHOUT mutating anything. A part whose
            // structure no longer matches (app update) is dropped and covered by the entry filter instead.

            // ---- 1. App push displayer: skip only posting, keep tracking, counters and internal events. ----
            fun planDisplayer(method: MutableMethod): () -> Unit {
                val instructions = method.instructions
                val notifyIndex = instructions.indexOfLast { instruction ->
                    instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                        ((instruction as ReferenceInstruction).reference as MethodReference).isCompatNotifyWithTag()
                }
                if (notifyIndex < 0 || notifyIndex + 1 >= instructions.size) {
                    throw PatchException("Notify call not found in push displayer")
                }
                val tagRegister = (instructions[notifyIndex] as FiveRegisterInstruction).registerD
                val exitInstruction = instructions[notifyIndex + 1]

                // The tag is the PushNotification.activity String, read right before the notify call.
                val activityReadIndex = (notifyIndex - 1 downTo 0).firstOrNull {
                    instructions[it].writesRegister(tagRegister)
                } ?: throw PatchException("Notification tag source not found")
                val activityRead = instructions[activityReadIndex]
                if (activityRead.opcode != Opcode.IGET_OBJECT) {
                    throw PatchException("Notification tag is not read from a model field (${activityRead.opcode})")
                }
                val activityField = (activityRead as ReferenceInstruction).reference as FieldReference
                if (activityField.type != "Ljava/lang/String;") throw PatchException("Unexpected activity field type")
                val modelRegister = (activityRead as TwoRegisterInstruction).registerB

                // URL field: the model String field that is passed to Uri.parse (content intent data).
                val urlField = instructions.withIndex().firstNotNullOfOrNull { (index, instruction) ->
                    val field = ((instruction as? ReferenceInstruction)?.reference as? FieldReference)
                        ?.takeIf {
                            instruction.opcode == Opcode.IGET_OBJECT &&
                                it.definingClass == activityField.definingClass &&
                                it.type == "Ljava/lang/String;" && it.name != activityField.name
                        } ?: return@firstNotNullOfOrNull null
                    val target = (instruction as OneRegisterInstruction).registerA
                    val parsed = instructions.drop(index + 1).take(8).any { next ->
                        next.opcode == Opcode.INVOKE_STATIC &&
                            ((next as ReferenceInstruction).reference as MethodReference).let {
                                it.definingClass == "Landroid/net/Uri;" && it.name == "parse"
                            } && (next as FiveRegisterInstruction).registerC == target
                    }
                    if (parsed) field else null
                }
                if (filterRecommendations && urlField == null) {
                    throw PatchException("URL field of push model not found; cannot filter recommendations")
                }

                val (s, t) = method.deadScratchRegisters(activityReadIndex, setOf(modelRegister, modelRegister + 1))
                val filter = buildDisplayerFilterSmali(
                    s = s,
                    t = t,
                    model = modelRegister,
                    activityField = activityField.smali(),
                    urlField = urlField?.smali(),
                    types = types,
                    blockRecommendations = filterRecommendations,
                    log = log,
                ) + "\niget-object v$tagRegister, v$modelRegister, ${activityField.smali()}"

                return {
                    // Branches may target the original field read (e.g. when no chat callback is set). Keep those
                    // labels on a nop in place, so every path runs through the filter.
                    method.replaceInstruction(activityReadIndex, "nop")
                    method.addInstructionsWithLabels(
                        activityReadIndex + 1,
                        filter,
                        ExternalLabel("filter_exit", exitInstruction),
                    )
                }
            }

            // ---- 2. Braze marketing pushes: treat POST_NOTIFICATIONS as denied (SDK's own skip path). ----
            fun planBraze(method: MutableMethod): () -> Unit {
                val instructions = method.instructions

                // Do not wake the screen for a notification that is never shown. Return value must be unused.
                val wakeIndex = instructions.indexOfFirst { instruction ->
                    instruction.opcode == Opcode.INVOKE_STATIC &&
                        ((instruction as ReferenceInstruction).reference as MethodReference).let {
                            it.definingClass == "Lcom/braze/push/BrazeNotificationUtils;" &&
                                it.name == "wakeScreenIfAppropriate"
                        }
                }
                if (wakeIndex >= 0 && instructions.getOrNull(wakeIndex + 1)?.opcode == Opcode.MOVE_RESULT) {
                    throw PatchException("wakeScreenIfAppropriate result is used")
                }

                val permissionIndex = instructions.indexOfFirst { instruction ->
                    (instruction.opcode == Opcode.CONST_STRING || instruction.opcode == Opcode.CONST_STRING_JUMBO) &&
                        ((instruction as ReferenceInstruction).reference as StringReference).string ==
                        "android.permission.POST_NOTIFICATIONS"
                }
                if (permissionIndex < 0) throw PatchException("Braze POST_NOTIFICATIONS check not found")
                // checkSelfPermission-style call returning int, followed directly by move-result.
                val checkIndex = (permissionIndex + 1..minOf(permissionIndex + 4, instructions.lastIndex))
                    .firstOrNull { index ->
                        val instruction = instructions[index]
                        (instruction.opcode == Opcode.INVOKE_STATIC || instruction.opcode == Opcode.INVOKE_VIRTUAL) &&
                            ((instruction as ReferenceInstruction).reference as MethodReference).returnType == "I"
                    } ?: throw PatchException("Braze permission check call not found")
                val move = instructions.getOrNull(checkIndex + 1)
                val following = instructions.getOrNull(checkIndex + 2) as? BuilderInstruction
                if (move?.opcode != Opcode.MOVE_RESULT || following == null) {
                    throw PatchException("Braze permission check result not found")
                }
                if (following.location.labels.isNotEmpty()) {
                    throw PatchException("Unexpected branch target after Braze permission check")
                }
                val resultRegister = (move as OneRegisterInstruction).registerA
                return {
                    // Replace the wake call in place first (replaceInstruction keeps all indices stable), then
                    // insert the const; the insert shifts only later indices, which no longer matter.
                    if (wakeIndex >= 0) method.replaceInstruction(wakeIndex, "nop")
                    // PackageManager.PERMISSION_DENIED = -1
                    method.addInstruction(checkIndex + 2, "const/16 v$resultRegister, -0x1")
                }
            }

            fun <T> tryPlan(part: String, plan: () -> T): T? = try {
                plan()
            } catch (exception: PatchException) {
                LOGGER.warning("Filter Notifications: $part not applicable (${exception.message}); using entry filter")
                null
            }

            val displayerPlan = if (appFilterWanted || log) {
                tryPlan("app displayer hook") {
                    planDisplayer(
                        PushNotificationDisplayerFingerprint.methodOrNull
                            ?: throw PatchException("Push displayer fingerprint not found"),
                    )
                }
            } else {
                null
            }
            val brazePlan = if (filterMarketing) {
                tryPlan("Braze hook") {
                    planBraze(
                        BrazePushNotificationPayloadFingerprint.methodOrNull
                            ?: throw PatchException("Braze fingerprint not found"),
                    )
                }
            } else {
                null
            }

            // ---- 3. Entry filter in FirebaseMessagingService.handleIntent (stable SDK API). ----
            // Always covers notification payloads the Firebase SDK would display itself in the background.
            // If the displayer or Braze hook is not applicable (e.g. after an app update), it takes over
            // their job for the whole message, at the cost of skipping the app's receive side effects.
            val displayerFallback = appFilterWanted && displayerPlan == null
            val brazeFallback = filterMarketing && brazePlan == null
            val entryPlan: (() -> Unit)? = if (appFilterWanted || brazeFallback) {
                val method = FirebaseMessagingHandleIntentFingerprint.methodOrNull
                if (method == null) {
                    if (displayerFallback || brazeFallback) {
                        throw PatchException("No applicable injection point for Filter Notifications in this app version")
                    }
                    LOGGER.warning("Filter Notifications: Firebase entry point not found; notification payloads not filtered")
                    null
                } else {
                    val impl = method.implementation ?: throw PatchException("handleIntent has no implementation")
                    // Parameters: this + Intent. Locals v0..v2 are unset at method start and therefore free.
                    if (impl.registerCount - 2 < 3) throw PatchException("handleIntent has too few registers")
                    val first = impl.instructions.first() as BuilderInstruction
                    if (first.location.labels.isNotEmpty()) {
                        throw PatchException("handleIntent starts with a branch target")
                    }
                    val smali = buildEntryFilterSmali(
                        intent = impl.registerCount - 1,
                        b = 0,
                        s = 1,
                        t = 2,
                        types = types,
                        blockRecommendations = filterRecommendations,
                        requireNotificationPayload = !displayerFallback,
                        blockBrazeDisplay = brazeFallback,
                        logType = log && displayerFallback,
                        logBlock = log,
                    )
                    val apply: () -> Unit = { method.addInstructionsWithLabels(0, smali) }
                    apply
                }
            } else {
                null
            }

            // Phase 2: mutate.
            displayerPlan?.invoke()
            brazePlan?.invoke()
            entryPlan?.invoke()
            LOGGER.info(
                "Filter Notifications: displayer=${displayerPlan != null}, braze=${brazePlan != null}, " +
                    "entry=${entryPlan != null} (fallback app=$displayerFallback, braze=$brazeFallback)",
            )
        }
    }
}

private val LOGGER = java.util.logging.Logger.getLogger("FilterNotificationsPatch")
