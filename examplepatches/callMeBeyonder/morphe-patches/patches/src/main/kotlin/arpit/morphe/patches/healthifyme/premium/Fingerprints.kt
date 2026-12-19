package arpit.morphe.patches.healthifyme.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue

/**
 * `true` when [this] class has a field of [fieldType] annotated with Gson's
 * `@SerializedName` (`Lzh/c;` in 31.5) whose value is [serializedName].
 *
 * The serialized names are DEX annotation values and survive R8; they pin the exact
 * Gson model shape of a class, which instruction filters alone cannot express.
 */
private fun ClassDef.hasGsonField(serializedName: String, fieldType: String? = null): Boolean =
    fields.any { field ->
        (fieldType == null || field.type == fieldType) &&
            field.annotations.any { annotation ->
                annotation.type == "Lzh/c;" &&
                    annotation.elements.any { element ->
                        element.name == "value" &&
                            (element.value as? StringEncodedValue)?.value == serializedName
                    }
            }
    }

/**
 * The (obfuscated) name of the field annotated with Gson's `@SerializedName` value
 * [serializedName], or `null` when no such field exists.
 *
 * The serialized names survive R8, so this resolves the field without hard-coding an
 * obfuscated name that changes from build to build.
 */
private fun ClassDef.gsonFieldName(serializedName: String, fieldType: String? = null): String? =
    fields.firstOrNull { field ->
        (fieldType == null || field.type == fieldType) &&
            field.annotations.any { annotation ->
                annotation.type == "Lzh/c;" &&
                    annotation.elements.any { element ->
                        element.name == "value" &&
                            (element.value as? StringEncodedValue)?.value == serializedName
                    }
            }
    }?.name

/**
 * `true` when [this] reads the boolean field [fieldName] declared by [definingClass].
 *
 * Used to pin a plain Kotlin data-class getter to the exact backing field (resolved via
 * its stable Gson serialized name) instead of relying on the obfuscated getter name or
 * on the getter being the only `()Z` method in the class.
 */
private fun Method.readsBooleanField(definingClass: String, fieldName: String): Boolean =
    implementation?.instructions?.any { instruction ->
        if (instruction.opcode != Opcode.IGET_BOOLEAN) return@any false
        val reference = (instruction as? ReferenceInstruction)?.reference
        reference is FieldReference &&
            reference.definingClass == definingClass &&
            reference.name == fieldName &&
            reference.type == "Z"
    } == true

/**
 * `true` when [this] reads the object field [fieldName] declared by [definingClass].
 *
 * Companion to [readsBooleanField] for the nested Gson models (`LockedStateInfo`,
 * `TagButtonInfo`) whose obfuscated field names are resolved through their stable
 * serialized names.
 */
private fun Method.readsObjectField(definingClass: String, fieldName: String): Boolean =
    implementation?.instructions?.any { instruction ->
        if (instruction.opcode != Opcode.IGET_OBJECT) return@any false
        val reference = (instruction as? ReferenceInstruction)?.reference
        reference is FieldReference &&
            reference.definingClass == definingClass &&
            reference.name == fieldName
    } == true

/**
 * `true` when [this] is a plain two-instruction getter (`.registers 2`) that reads one
 * field of [classDef] with [getOpcode] and returns it with [returnOpcode].
 *
 * Used by the generated property getters of the obfuscated insight/snap models to pin
 * their exact body shape without relying on obfuscated field names.
 */
private fun Method.isSingleFieldGetter(
    classDef: ClassDef,
    getOpcode: Opcode,
    returnOpcode: Opcode,
    fieldType: String,
): Boolean {
    val implementation = implementation ?: return false
    if (implementation.registerCount != 2) return false
    val instructions = implementation.instructions.toList()
    if (instructions.size != 2) return false
    val get = instructions[0]
    val ret = instructions[1]
    if (get.opcode != getOpcode || ret.opcode != returnOpcode) return false
    val field = (get as? ReferenceInstruction)?.reference as? FieldReference ?: return false
    return field.definingClass == classDef.type &&
        field.type == fieldType &&
        (ret as? OneRegisterInstruction)?.registerA ==
            (get as? OneRegisterInstruction)?.registerA
}

/**
 * Matches `BaseProfile.isPaidUser()Z` (`Lcom/healthifyme/base/utils/a0;`, smali line 4403).
 *
 * A pure local SharedPreferences read: `prefs().getBoolean("is_user_premium", false)`.
 * Some flows read this getter directly instead of [BaseProfileIsPremiumUserFingerprint]
 * (e.g. `DpUtils`), so both are patched.
 *
 * Anchors: the `"is_user_premium"` key literal plus the `SharedPreferences.getBoolean`
 * call; the method name is kept by R8 in this build. Verified against
 * `smali/classes/com/healthifyme/base/utils/a0.smali` — `.registers 4`, `public`,
 * instruction order of the filters: `const-string "is_user_premium"` (line 4415) then
 * `invoke-interface ...->getBoolean(Ljava/lang/String;Z)Z` (line 4422).
 */
object BaseProfileIsPaidUserFingerprint : Fingerprint(
    name = "isPaidUser",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        // SharedPreferences key written from the server profile payload.
        string("is_user_premium"),
        methodCall(
            definingClass = "Landroid/content/SharedPreferences;",
            name = "getBoolean",
            returnType = "Z",
        ),
    ),
)

/**
 * Matches `BaseProfile.isFreemiumUser()Z` (`Lcom/healthifyme/base/utils/a0;`, smali line 4066).
 *
 * Server-written flag (`"is_freemium_user"`, from the profile `hydrateFromJson` payload),
 * read locally from SharedPreferences. It is the first half of several dashboard/food-log
 * freemium gates — e.g. `FoodTrackerCardView` locks the food card on
 * `isFreemiumUser() && FreemiumLockStateConfigPref.shouldShowLockState()` — so forcing it
 * `false` makes the app treat the account as non-freemium everywhere, leaving the
 * server-delivered payload intact.
 *
 * Anchors: the `"is_freemium_user"` key literal plus `SharedPreferences.getBoolean`; the
 * method name is kept by R8 in this build. Verified against `smali/classes/com/healthifyme/`
 * `base/utils/a0.smali` — `.registers 4`, `public`, `const-string "is_freemium_user"`
 * (line 4078) then `invoke-interface ...->getBoolean(Ljava/lang/String;Z)Z` (line 4085).
 *
 * Side effect to be aware of: the `is_user_freemium` analytics payload and the
 * `Timeline.Freemium.isEligible` flag both read this value, so they flip to the
 * non-freemium branch as well.
 */
object BaseProfileIsFreemiumUserFingerprint : Fingerprint(
    name = "isFreemiumUser",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        // SharedPreferences key written from the server profile payload.
        string("is_freemium_user"),
        methodCall(
            definingClass = "Landroid/content/SharedPreferences;",
            name = "getBoolean",
            returnType = "Z",
        ),
    ),
)

/**
 * Matches `BaseProfile.isPremiumUser()Z` (`Lcom/healthifyme/base/utils/a0;`, smali line 4439).
 *
 * The ≈40 premium UI gates all funnel through this getter. Body is
 * `isOnTrial() || isPaidUser()` — two virtual calls on `this`.
 *
 * Verified against `smali/classes/com/healthifyme/base/utils/a0.smali` — `.registers 3`,
 * `public`, filter order: `invoke-virtual ...->isOnTrial()Z` (line 4443) then
 * `invoke-virtual ...->isPaidUser()Z` (line 4451).
 */
object BaseProfileIsPremiumUserFingerprint : Fingerprint(
    name = "isPremiumUser",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "this",
            name = "isOnTrial",
            parameters = emptyList(),
            returnType = "Z",
        ),
        methodCall(
            definingClass = "this",
            name = "isPaidUser",
            parameters = emptyList(),
            returnType = "Z",
        ),
    ),
)

/**
 * Class locator for `FeatureConfig` (`Lcom/healthifyme/freemium/b$a;`).
 *
 * `FeatureConfig` is a Kotlin data class parsed from the server freemium payload
 * (`@SerializedName("is_locked")` on its only boolean field) and cached locally.
 *
 * Anchors (verified against `smali/classes12/com/healthifyme/freemium/b$a.smali`):
 * - `toString` literals `"FeatureConfig(headerText="` (line 634), `", locked="` (648),
 *   `", lockedStateInfo="` (676), `", tagButtonInfo="` (690) — the literal is unique in
 *   the APK;
 * - source file `FreemiumConfigResponse.kt` (line 3);
 * - Gson (`@zh/c`) boolean field `is_locked` (lines 82-86).
 *
 * The obfuscated class name `b$a` is deliberately not used as an anchor.
 */
object FeatureConfigClassFingerprint : Fingerprint(
    name = "toString",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(
        string("FeatureConfig(headerText="),
        string(", locked="),
        string(", lockedStateInfo="),
        string(", tagButtonInfo="),
    ),
    custom = { _, classDef ->
        classDef.sourceFile == "FreemiumConfigResponse.kt" &&
            classDef.hasGsonField("is_locked", fieldType = "Z")
    },
)

/**
 * Class locator for the dashboard food-card model (`Lcom/healthifyme/basic/dashboard/`
 * `model/FoodCardStates;`, classes11).
 *
 * `FoodCardStates` is parsed from the dashboard payload's `food_card_states` object and
 * cached under the `"food_card_state"` preference. Its `shouldShowLockState` drives the
 * dashboard food card's lock icon and CTA hijack.
 *
 * Anchors (verified against `smali/classes11/com/healthifyme/basic/dashboard/model/`
 * `FoodCardStates.smali`):
 * - `toString` literals `"FoodCardStates(userSegment="` (line 2705), `", cardState="`
 *   (2719), `", shouldShowLockState="` (2775), `", pfcfLockInfo="` (2831);
 * - source file `FoodCardStates.kt` (line 3) — shared with `PfcfLockInfo`, hence not
 *   sufficient on its own;
 * - Gson (`@zh/c`) fields `should_show_lock_state` (boolean) and `pfcf_lock_info`.
 *
 * The class name is kept in this build but is deliberately not used as an anchor.
 */
object FoodCardStatesClassFingerprint : Fingerprint(
    name = "toString",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(
        string("FoodCardStates(userSegment="),
        string(", cardState="),
        string(", shouldShowLockState="),
        string(", pfcfLockInfo="),
    ),
    custom = { _, classDef ->
        classDef.sourceFile == "FoodCardStates.kt" &&
            classDef.hasGsonField("should_show_lock_state", fieldType = "Z") &&
            classDef.hasGsonField("pfcf_lock_info")
    },
)

/**
 * Matches `FoodCardStates.getShouldShowLockState()Z` (`Lcom/healthifyme/basic/dashboard/`
 * `model/FoodCardStates;`, smali line 2126, method `g()Z`).
 *
 * Server-provided lock flag. Its only consumer is
 * `FreemiumLockStateConfigPref.m156366f()` (`"food_card_state"` → `FoodCardStates`), which
 * `FoodTrackerCardView` uses at lines 919/1386 to render the lock icon and to route the
 * card tap to the upsell URL instead of the tracker. Forcing it `false` removes that
 * branch; the card then falls through to the normal tracker flow.
 *
 * Getter shape (verified): `.registers 2`, `public final`, body is a single
 * `iget-boolean v0, p0, ...->f:Z` + `return v0`. The field is resolved through its Gson
 * serialized name, not the obfuscated `f`.
 */
object FoodCardStatesShouldShowLockStateFingerprint : Fingerprint(
    classFingerprint = FoodCardStatesClassFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, type = "Z"),
    ),
    custom = { method, classDef ->
        val fieldName = classDef.gsonFieldName("should_show_lock_state", fieldType = "Z")
        fieldName != null &&
            method.implementation?.registerCount == 2 &&
            method.readsBooleanField(classDef.type, fieldName)
    },
)

/**
 * Class locator for the PFCF lock model (`Lcom/healthifyme/basic/dashboard/model/`
 * `PfcfLockInfo;`, classes11).
 *
 * `PfcfLockInfo` is the `pfcf_lock_info` object inside the dashboard `food_card_states`
 * payload; its `isLocked` is the separate protein/fat/carbs/fibre card lock.
 *
 * Anchors (verified against `smali/classes11/com/healthifyme/basic/dashboard/model/`
 * `PfcfLockInfo.smali`):
 * - `toString` literals `"PfcfLockInfo(isLocked="` (line 601), `", deeplink="` (615),
 *   `", iconUrl="` (629);
 * - source file `FoodCardStates.kt` (line 3);
 * - Gson (`@zh/c`) fields `is_locked` (boolean), `deeplink`, `icon_url`.
 */
object PfcfLockInfoClassFingerprint : Fingerprint(
    name = "toString",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(
        string("PfcfLockInfo(isLocked="),
        string(", deeplink="),
        string(", iconUrl="),
    ),
    custom = { _, classDef ->
        classDef.sourceFile == "FoodCardStates.kt" &&
            classDef.hasGsonField("is_locked", fieldType = "Z") &&
            classDef.hasGsonField("deeplink") &&
            classDef.hasGsonField("icon_url")
    },
)

/**
 * Matches `PfcfLockInfo.getIsLocked()Z` (`Lcom/healthifyme/basic/dashboard/model/`
 * `PfcfLockInfo;`, smali line 275, method `c()Z`).
 *
 * Its only consumer is `FreemiumLockStateConfigPref.m156373n()`, which feeds
 * `FoodTrackerCardView`'s PFCF card state (`isPfcfLocked`). Forcing it `false` clears the
 * PFCF lock branch while leaving the card's content untouched.
 *
 * Getter shape (verified): `.registers 2`, `public final`, body is a single
 * `iget-boolean v0, p0, ...->a:Z` + `return v0`.
 */
object PfcfLockInfoIsLockedFingerprint : Fingerprint(
    classFingerprint = PfcfLockInfoClassFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, type = "Z"),
    ),
    custom = { method, classDef ->
        val fieldName = classDef.gsonFieldName("is_locked", fieldType = "Z")
        fieldName != null &&
            method.implementation?.registerCount == 2 &&
            method.readsBooleanField(classDef.type, fieldName)
    },
)

/**
 * Matches `FeatureConfig.getLocked()Z` (`Lcom/healthifyme/freemium/b$a;`, smali line 139).
 *
 * Plain getter over the deserialized `is_locked` field; consumers
 * (`FreemiumDataUseCase` and the dashboard/assistant view models) read it locally,
 * so forcing it `false` clears all six freemium feature locks
 * (`food_tracking`, `pfcf`, `snap`, `active_choices`, `ria`, `timeline_insight`).
 *
 * Getter shape (verified): `.registers 2`, `public final`, body is a single
 * `iget-boolean v0, p0, ...->b:Z` + `return v0` — the only zero-arg boolean getter
 * of the class.
 */
object FeatureConfigIsLockedFingerprint : Fingerprint(
    classFingerprint = FeatureConfigClassFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, type = "Z"),
    ),
    // `.registers 2` (one local + `p0`) — the plain boolean-getter shape.
    custom = { method, _ -> method.implementation?.registerCount == 2 },
)

/**
 * Matches `FeatureConfig.getLockedStateInfo()` (`Lcom/healthifyme/freemium/b$a;`,
 * method `c()`).
 *
 * The new-generation dashboard builds the PFCF "Unlock Macros" pill from
 * `lockedStateInfo.ctaButtonConfig` **regardless of `getLocked()`**:
 * `NewGenTrackersHelper.m48003v()` attaches the CTA whenever `locked_state_info` is
 * present and `Pfcf` draws it whenever the CTA is non-null. The same payload feeds the
 * Ria, active-choice, and timeline-insight locked banners. Returning `null` removes all
 * of those locked CTAs while leaving the rest of the server config (header/title/type)
 * intact; `getLocked()` is already forced `false`.
 *
 * Getter shape (verified): `.registers 2`, `public final`, body is a single
 * `iget-object v0, p0, ...->d:Lcom/healthifyme/freemium/b$a$b;` + `return-object v0`.
 */
object FeatureConfigLockedStateInfoFingerprint : Fingerprint(
    classFingerprint = FeatureConfigClassFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Lcom/healthifyme/freemium/b\$a\$b;",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT),
    ),
    custom = { method, classDef ->
        val fieldName = classDef.gsonFieldName("locked_state_info")
        fieldName != null &&
            method.implementation?.registerCount == 2 &&
            method.readsObjectField(classDef.type, fieldName)
    },
)

/**
 * Matches `FeatureConfig.getTagButtonInfo()` (`Lcom/healthifyme/freemium/b$a;`,
 * method `d()`).
 *
 * The tag is the dashboard's "Free trial Expired" / "Premium Feature" chip rendered by
 * `NutritionFrontContentKt` (`FreemiumDivider(pfcf.getFreemiumTag())`) and the equivalent
 * tag on active-choice cards. Returning `null` drops the expired-trial chip while the
 * card content stays.
 *
 * Getter shape (verified): `.registers 2`, `public final`, body is a single
 * `iget-object v0, p0, ...->e:Lcom/healthifyme/freemium/b$a$c;` + `return-object v0`.
 */
object FeatureConfigTagButtonInfoFingerprint : Fingerprint(
    classFingerprint = FeatureConfigClassFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Lcom/healthifyme/freemium/b\$a\$c;",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT),
    ),
    custom = { method, classDef ->
        val fieldName = classDef.gsonFieldName("tag_button_info")
        fieldName != null &&
            method.implementation?.registerCount == 2 &&
            method.readsObjectField(classDef.type, fieldName)
    },
)

/**
 * Class locator for `NextGenDashboardResponseItem` (`Lhp0/n0;` in 31.6, `Lpp0/n0;`
 * in 31.5, classes12).
 *
 * The dashboard_v3 response item that carries the header's server-provided status chip
 * (`user_state_tag_info`, e.g. "Free Trial Expired" with type
 * `free_trial_new_hook_premium_tag_locked_pwyw`).
 *
 * Anchors:
 * - `toString` literal `"NextGenDashboardResponseItem(extraData="` — unique in the APK;
 * - Gson (`@zh/c`) field `user_state_tag_info`.
 *
 * The obfuscated package moved from `pp0` to `hp0` in 31.6, so the name is deliberately
 * not used as an anchor.
 */
object NextGenDashboardResponseItemClassFingerprint : Fingerprint(
    name = "toString",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(
        string("NextGenDashboardResponseItem(extraData="),
    ),
    custom = { _, classDef ->
        classDef.hasGsonField("user_state_tag_info")
    },
)

/**
 * Matches `NextGenDashboardResponseItem.getUserStatusTag()` (`Lhp0/n0;` in 31.6,
 * `Lpp0/n0;` in 31.5, method `t()`).
 *
 * `DashboardResponseUseCase` converts the tag into the header `FreemiumHeader`
 * ("Free Trial Expired" chip). Returning `null` hides the chip; the caller already
 * handles a null tag by building no header. The rest of the profile header is untouched.
 *
 * Getter shape (verified for both versions): `.registers 2`, `public final`, body is a
 * single `iget-object v0, p0, ...->d:<package>/e1;` + `return-object v0`. The return
 * type's package moved with the model, so the getter is resolved through its Gson field
 * rather than a hardcoded type.
 */
object NextGenDashboardUserStatusTagFingerprint : Fingerprint(
    classFingerprint = NextGenDashboardResponseItemClassFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT),
    ),
    custom = { method, classDef ->
        val fieldName = classDef.gsonFieldName("user_state_tag_info")
        fieldName != null &&
            method.implementation?.registerCount == 2 &&
            method.readsObjectField(classDef.type, fieldName)
    },
)

/**
 * Class locator for the Ria insight screen model `UiModelV3` (`Lyw0/v;`, classes12).
 *
 * The model carries the per-screen `shouldShowLockState` flag that
 * `RiaInsightFragment` passes into every insight card holder (macro, micro, foods,
 * meal suggestions), so forcing it `false` unlocks the whole "Today's Insights" page.
 *
 * Anchors (verified against `smali/classes12/yw0/v.smali`):
 * - `toString` literal `"UiModelV3(groups="` — unique in the APK;
 * - source file `UiModel.kt`.
 */
object RiaInsightUiModelClassFingerprint : Fingerprint(
    name = "toString",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(
        string("UiModelV3(groups="),
    ),
    custom = { _, classDef -> classDef.sourceFile == "UiModel.kt" },
)

/**
 * Matches `UiModelV3.getShouldShowLockState()` (`Lyw0/v;`, method `d()`).
 *
 * `RiaInsightFragment.m75576s0()` reads this flag and forwards it to `m75537C0()`, which
 * builds `MacroCardVH`, `MicroCardVH`, `FoodCardVH3`, `MealSuggestionCardVH`, and the
 * other insight holders with the locked state; the "Detailed Premium Analysis",
 * "Unlock All Micronutrients", and "out of free Suggestions" surfaces all come from that
 * page. Forcing `false` renders the unlocked variants of those cards.
 *
 * Getter shape (verified): `.registers 2`, `public final`, body is a single
 * `iget-boolean v0, p0, ...->b:Z` + `return v0`. `c()` is the sibling
 * `getShouldShowEmptyState()` getter, hence the method-name pin.
 */
object RiaInsightShouldShowLockStateFingerprint : Fingerprint(
    classFingerprint = RiaInsightUiModelClassFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, type = "Z"),
    ),
    custom = { method, _ ->
        method.name == "d" && method.implementation?.registerCount == 2
    },
)

/**
 * Matches `AllNutrientsViewModel.getShouldShowLockedState()Z` (`Lnx/b;` in 31.6,
 * `Lvx/b;` in 31.5, method `K()`).
 *
 * The "All Nutrients" screen (`AllNutrientsActivity`) builds its nutrient adapter unlocked,
 * then after 450 ms calls `NutrientsAdapter.m151021O(true)` when this getter is `true`:
 * every row after position 0 is blurred and the upgrade footer is shown. The getter
 * delegates to `OtherNutrientsInteractor.mo144274b()`, which is `!FaPreference.B1()` — a
 * local preference read, not a server entitlement. Forcing it `false` skips the locked
 * branch entirely, so all nutrient values stay readable and the footer is never shown.
 *
 * `K()` is the only caller of that interactor method in this screen, and its only call
 * site is `AllNutrientsActivity.m51255l6()` (dashboard/insight "all nutrients" entry).
 * Getter shape (verified for all versions): `.registers 2`, `public final`,
 * `iget-object` the interactor field, `invoke-interface ->b()Z`, `move-result`, `return`.
 * The interactor's package changed in 31.6, so the call is matched by shape rather than
 * by its obfuscated type. The getter name is not pinned: it is `K()` in 31.5/31.6 and
 * `L()` in 32.0, and it is the only `()Z` method of the class in every version.
 */
object AllNutrientsLockedStateFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
    custom = { method, classDef ->
        val implementation = method.implementation
        implementation != null &&
            implementation.registerCount == 2 &&
            implementation.instructions.any { instruction ->
                instruction.opcode == Opcode.INVOKE_INTERFACE &&
                    ((instruction as? ReferenceInstruction)?.reference as? MethodReference)
                        ?.let { it.name == "b" && it.returnType == "Z" } == true
            } &&
            classDef.sourceFile == "AllNutrientsViewModel.kt" &&
            classDef.fields.any { it.type == "Landroidx/lifecycle/MutableLiveData;" }
    },
)

/**
 * Class locator for the new-gen timeline food card model `TimelineFood` (`Ljq0/c;`).
 *
 * `TimelineFood` carries the per-food-card freemium payload used by `TimelineFoodCard`:
 * `freemiumTag` draws the "Premium" divider and `freemiumLocked` blurs the four PFCF
 * values (the "Today's Logs" meal card).
 *
 * Anchors (verified against `smali/classes12/jq0/c.smali`):
 * - `toString` literal `"TimelineFood(calories="` — unique in the APK;
 * - source file `TimelineState.kt`.
 */
object TimelineFoodClassFingerprint : Fingerprint(
    name = "toString",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(
        string("TimelineFood(calories="),
    ),
    custom = { _, classDef -> classDef.sourceFile == "TimelineState.kt" },
)

/**
 * Matches `TimelineFood.getFreemiumLocked()Z` (`Ljq0/c;`, method `c()`).
 *
 * `TimelineFoodCard` passes this flag to `m124602m(...)`, which applies the blur to all
 * four PFCF values. Forcing it `false` renders the values normally instead.
 *
 * Getter shape (verified in `smali/classes12/jq0/c.smali`): `.registers 2`,
 * `public final`, `iget-boolean v0, p0, Ljq0/c;->j:Z`, `return v0`.
 */
object TimelineFoodFreemiumLockedFingerprint : Fingerprint(
    classFingerprint = TimelineFoodClassFingerprint,
    name = "c",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, type = "Z"),
    ),
    custom = { method, _ -> method.implementation?.registerCount == 2 },
)

/**
 * Matches `TimelineFood.getFreemiumTag()` (`Lbq0/c;` in 31.6, `Ljq0/c;` in 31.5,
 * method `d()`).
 *
 * `TimelineFoodCard` draws `FreemiumDivider` whenever this tag is non-null; the tag is the
 * "Premium" label above the blurred PFCF row. Returning `null` drops the divider while
 * keeping the rest of the card (calories, foods, photos, description) intact.
 *
 * Getter shape (verified for both versions): `.registers 2`, `public final`, a single
 * `iget-object` + `return-object`. The tag type's package moved with the model, so the
 * getter is matched by shape and class rather than a hardcoded return type.
 */
object TimelineFoodFreemiumTagFingerprint : Fingerprint(
    classFingerprint = TimelineFoodClassFingerprint,
    name = "d",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT),
    ),
    custom = { method, _ -> method.implementation?.registerCount == 2 },
)

/**
 * Class locator for `MicroNutrientsLockInfo` (`Lzj0/d;`, FatSecret food response).
 *
 * This is the food-item micronutrient lock ("Unlock micronutrient breakdown with
 * HealthifyTrack+") — a different lock model than [FeatureConfigClassFingerprint]
 * with different consumers.
 *
 * Anchors (verified against `smali/classes12/zj0/d.smali`):
 * - `toString` literals `"MicroNutrientsLockInfo(isLocked="` (line 505),
 *   `", titleText="` (519), `", ctaText="` (533), `", ctaUrl="` (547) — the first
 *   literal is unique in the APK;
 * - source file `FatSecretModels.kt` (line 3);
 * - Gson (`@zh/c`) fields `is_locked` (boolean), `title_text`, `cta_text`, `cta_url`
 *   (lines 54-76).
 *
 * The obfuscated class name `zj0/d` is deliberately not used as an anchor.
 */
object MicroNutrientsLockInfoClassFingerprint : Fingerprint(
    name = "toString",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(
        string("MicroNutrientsLockInfo(isLocked="),
        string(", titleText="),
        string(", ctaText="),
        string(", ctaUrl="),
    ),
    custom = { _, classDef ->
        classDef.sourceFile == "FatSecretModels.kt" &&
            classDef.hasGsonField("is_locked", fieldType = "Z") &&
            classDef.hasGsonField("title_text") &&
            classDef.hasGsonField("cta_text") &&
            classDef.hasGsonField("cta_url")
    },
)

/**
 * Matches `MicroNutrientsLockInfo.getIsLocked()Z` (`Lzj0/d;`, smali line 155).
 *
 * The single gate read by both food pickers — `FoodQuantityPickerFragment.o1(Lzj0/d;)Z`
 * and `OnlineFoodQuantityPickerFragment$a.d(Lzj0/d;)Z` (the only two call sites in the
 * APK; asserted at patch time). Forcing it `false` stops the locked-overlay inflation
 * and the 4-of-5 micronutrient value blanking, so all five micro values render normally.
 *
 * Getter shape (verified): `.registers 2`, `public final`, body is a single
 * `iget-boolean v0, p0, ...->a:Z` + `return v0` — the only zero-arg boolean getter
 * of the class.
 *
 * Fallback (should this class anchor ever fail in a future build): pin the two readers
 * (`FoodQuantityPickerFragment` / `OnlineFoodQuantityPickerFragment$a`) instead.
 */
object MicroNutrientsIsLockedFingerprint : Fingerprint(
    classFingerprint = MicroNutrientsLockInfoClassFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, type = "Z"),
    ),
    // `.registers 2` (one local + `p0`) — the plain boolean-getter shape.
    custom = { method, _ -> method.implementation?.registerCount == 2 },
)

/**
 * Class locator for the insight banner card model `InsightBannerCard` (`Lcx0/j;` in
 * 32.0, `Lqw0/j;` in 31.6, `Lyw0/j;` in 31.5, classes12).
 *
 * `RiaInsightFragment.z0()` dispatches on the card's `viewType` (`Lcx0/t;->f()I`):
 * `0x2d` is the unlocked payable banner and `0x2e` is the locked PFCF banner
 * ("Insights is now a paid feature." / "Upgrade Now"). The card carries only banner
 * copy, colors and CTA — no feature data.
 *
 * Anchors (verified against `smali/classes12/cx0/j.smali`; same shape in 31.5/31.6):
 * - `toString` literal `"InsightBannerCard(cardType="` (line 2151) — unique in the APK;
 * - source file `UiModel.kt` (line 3).
 *
 * The obfuscated class name is deliberately not used as an anchor: its package moves
 * between releases (`yw0` → `qw0` → `cx0`).
 */
object InsightBannerCardClassFingerprint : Fingerprint(
    name = "toString",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(
        string("InsightBannerCard(cardType="),
    ),
    custom = { _, classDef -> classDef.sourceFile == "UiModel.kt" },
)

/**
 * Matches `InsightBannerCard.getViewType()I` (`Lcx0/j;`, smali line 1126, method `f()I`;
 * `Lqw0/j;->f()I` in 31.6, `Lyw0/j;->f()I` in 31.5).
 *
 * The single call site is `RiaInsightFragment.z0()` via the abstract
 * `Lcx0/t;->f()I` dispatch (smali line 6499). `z0()`'s packed switch has cases for
 * `0x2d` and `0x2e` but no `0` case, so returning `0` skips both banner holders while
 * leaving every sibling insight card untouched.
 *
 * Getter shape (verified for all compatible versions): `.registers 2`, `public`, body
 * is a single `iget v0, p0, ...->b:I` + `return v0`. The field name `b` is not pinned;
 * the class is anchored on [InsightBannerCardClassFingerprint].
 */
object InsightBannerCardViewTypeFingerprint : Fingerprint(
    classFingerprint = InsightBannerCardClassFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "I",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET, type = "I"),
    ),
    custom = { method, classDef ->
        method.isSingleFieldGetter(classDef, Opcode.IGET, Opcode.RETURN, "I")
    },
)

/**
 * Class locator for the insight `UnlockCard` model (`Lcx0/w;` in 32.0, `Lqw0/w;` in
 * 31.6, `Lyw0/w;` in 31.5, classes12).
 *
 * This is the "You're out of free Suggestions. Upgrade now for Unlimited access."
 * expand header; [riaInsightUnlockCardCreationFingerprint] resolves the obfuscated
 * card type from this fingerprint.
 *
 * Anchors (verified against `smali/classes12/cx0/w.smali`; same in 31.5/31.6):
 * - `toString` literal `"UnlockCard(cardType="` — unique in the APK;
 * - source file `UiModel.kt`.
 */
object RiaInsightUnlockCardClassFingerprint : Fingerprint(
    name = "toString",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(
        string("UnlockCard(cardType="),
    ),
    custom = { _, classDef -> classDef.sourceFile == "UiModel.kt" },
)

/**
 * Class locator for the `UnlockCardVH` view holder (`.source "UnlockCardVH.kt"`,
 * `Llx0/p0;` in 32.0, `Lzw0/p0;` in 31.6, `Lhx0/p0;` in 31.5).
 *
 * Matched by its sole outer-class constructor
 * `(Landroid/content/Context;Lcom/healthifyme/riainsights/mealtype/MealType;Ljava/util/Calendar;ZZL<card>;)V`
 * (the last parameter is `"L"` because the card type is obfuscated) plus source file;
 * used to resolve the obfuscated holder type for
 * [riaInsightUnlockCardCreationFingerprint]. The `$` check excludes the anonymous inner
 * classes generated in the same Kotlin source file, which also have source file
 * `UnlockCardVH.kt`.
 */
object RiaInsightUnlockCardVhClassFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lcom/healthifyme/riainsights/mealtype/MealType;",
        "Ljava/util/Calendar;",
        "Z",
        "Z",
        "L",
    ),
    custom = { _, classDef ->
        classDef.sourceFile == "UnlockCardVH.kt" && !classDef.type.contains('$')
    },
)

/**
 * Matches `RiaInsightFragment.C0(ZZLjava/util/List;)V` (`RiaInsightFragment.kt`,
 * smali line 889; same method in 31.5/31.6).
 *
 * `C0()` builds the insight view holders from the `Lcx0/t;` model list. The
 * `UnlockCard` branch is gated only by `instance-of p1, v8, <unlockCard>` (smali line
 * 1372), immediately followed by `if-eqz p1, :cond_ed` and `new-instance v0,
 * <unlockCardVh>;` (`Llx0/p0;`, line 1380). There is no boolean getter gate — the
 * `instance-of` is the gate — and `p1` is scratch, reused right after by the next
 * sibling branch.
 *
 * [unlockCardType] and [unlockCardVhType] are resolved at patch time from
 * [RiaInsightUnlockCardClassFingerprint] and [RiaInsightUnlockCardVhClassFingerprint]
 * because both obfuscated packages move between releases.
 */
fun riaInsightUnlockCardCreationFingerprint(
    unlockCardType: String,
    unlockCardVhType: String,
): Fingerprint = Fingerprint(
    definingClass = "Lcom/healthifyme/riainsights/view/fragment/RiaInsightFragment;",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Z", "Z", "Ljava/util/List;"),
    custom = { method, classDef ->
        val instructions = method.implementation?.instructions?.toList()
        if (classDef.sourceFile != "RiaInsightFragment.kt" || instructions == null) {
            false
        } else {
            val instanceOfIndices = instructions.indices.filter { index ->
                val instruction = instructions[index]
                instruction.opcode == Opcode.INSTANCE_OF &&
                    ((instruction as? ReferenceInstruction)?.reference as? TypeReference)
                        ?.type == unlockCardType
            }
            instanceOfIndices.size == 1 &&
                instanceOfIndices.single().let { index ->
                    index + 2 < instructions.size &&
                        instructions[index + 1].opcode == Opcode.IF_EQZ &&
                        (instructions[index + 1] as? OneRegisterInstruction)?.registerA ==
                            (instructions[index] as? OneRegisterInstruction)?.registerA &&
                        instructions[index + 2].opcode == Opcode.NEW_INSTANCE &&
                        ((instructions[index + 2] as? ReferenceInstruction)?.reference as? TypeReference)
                            ?.type == unlockCardVhType
                }
        }
    },
)

/**
 * Class locator for the SnapHome state model `SnapHomeUiData` (`Loz0/b;` in 32.0,
 * `Lbz0/b;` in 31.6, `Ljz0/b;` in 31.5, classes12).
 *
 * Its bottom-banner getter returns `BottomBannerUiData` built from the server
 * `bottom_banner` payload (`ly0/d` / `BottomBanner.kt`) and renders the "Your Free Trial
 * has expired" + "View" banner after the trial ends.
 *
 * Anchors (verified against `smali/classes12/oz0/b.smali`; same in 31.5/31.6):
 * - `toString` literal `"SnapHomeUiData(titleText="` (line 2480) — unique in the APK;
 * - source file `SnapHomeUiState.kt` (line 3).
 */
object SnapHomeUiDataClassFingerprint : Fingerprint(
    name = "toString",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(
        string("SnapHomeUiData(titleText="),
    ),
    custom = { _, classDef -> classDef.sourceFile == "SnapHomeUiState.kt" },
)

/**
 * Class locator for the SnapHome bottom-banner model `BottomBannerUiData` (`Loz0/a;` in
 * 32.0, `Lbz0/a;` in 31.6, `Ljz0/a;` in 31.5, classes12).
 *
 * Used only to resolve the obfuscated banner type for
 * [snapHomeUiDataBottomBannerFingerprint]; the shared `ly0/d` (`BottomBanner`) model
 * used by SnapReview is not touched.
 *
 * Anchors (verified against `smali/classes12/oz0/a.smali`; same in 31.5/31.6):
 * - `toString` literal `"BottomBannerUiData(bgColor="` — unique in the APK;
 * - source file `SnapHomeUiState.kt`.
 */
object SnapHomeBottomBannerUiDataClassFingerprint : Fingerprint(
    name = "toString",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(
        string("BottomBannerUiData(bgColor="),
    ),
    custom = { _, classDef -> classDef.sourceFile == "SnapHomeUiState.kt" },
)

/**
 * Matches `SnapHomeUiData.getBottomBanner()` (`Loz0/b;->b()Loz0/a;` in 32.0,
 * `Lbz0/b;->b()Lbz0/a;` in 31.6, `Ljz0/b;->b()Ljz0/a;` in 31.5; smali line 1294 in
 * 32.0).
 *
 * `SnapHomeScreenContentV2Kt` reads the getter at two places (smali lines 8093 and
 * 8137), both null-guarded by `if-eqz` before composing the `InfoBanner`. Returning
 * `null` therefore hides the expired-trial banner while leaving the rest of the snap
 * home UI intact.
 *
 * Getter shape (verified for all compatible versions): `.registers 2`, `public final`,
 * body is a single `iget-object v0, p0, ...->i:<bottomBannerType>;` +
 * `return-object v0`. The field name `i` is not pinned; [bottomBannerType] is resolved
 * from [SnapHomeBottomBannerUiDataClassFingerprint] because the obfuscated package moves
 * between releases.
 */
fun snapHomeUiDataBottomBannerFingerprint(bottomBannerType: String): Fingerprint = Fingerprint(
    classFingerprint = SnapHomeUiDataClassFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = bottomBannerType,
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = bottomBannerType),
    ),
    custom = { method, classDef ->
        method.isSingleFieldGetter(
            classDef = classDef,
            getOpcode = Opcode.IGET_OBJECT,
            returnOpcode = Opcode.RETURN_OBJECT,
            fieldType = bottomBannerType,
        )
    },
)

/**
 * Class locator for the meal editor payload `MealEditorResponse` (classes12, name kept
 * in 31.5/31.6/32.0).
 *
 * `MealEditorUseCase` maps this response into `MealEditorUiModel`; the two lock fields
 * (`should_show_lock_state` / `lock_state_info`) drive the meal editor lock state and the
 * `"meal_editing"` upsell bottom sheet (`MealEditorActivity.s6()` opens `ok0/g$a`
 * whenever `getLockStateInfo()` is non-null).
 *
 * Anchors (verified against `smali/classes12/com/healthifyme/mealtype/data/model/`
 * `MealEditorResponse.smali`; same annotations in 31.5/31.6):
 * - `toString` literal `"MealEditorResponse(toolbarTitle="` (line 2207) — unique in the APK;
 * - source file `MealEditorResponse.kt` (line 3);
 * - Gson (`@zh/c`) fields `should_show_lock_state` (boolean) and `lock_state_info`
 *   (lines 64-69 and 96-100).
 */
object MealEditorResponseClassFingerprint : Fingerprint(
    name = "toString",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(
        string("MealEditorResponse(toolbarTitle="),
    ),
    custom = { _, classDef ->
        classDef.sourceFile == "MealEditorResponse.kt" &&
            classDef.hasGsonField("should_show_lock_state", fieldType = "Z") &&
            classDef.hasGsonField("lock_state_info")
    },
)

/**
 * Matches `MealEditorResponse.getShouldShowLockState()Z` (smali line 1952; same getter
 * name and shape in 31.5/31.6).
 *
 * Read by `MealEditorUseCase` (smali line 682) and propagated into
 * `MealsAndTimingsDataItem` / `MealEditorFragment` to gate the locked meal editor state.
 * Forcing it `false` removes the lock branch while leaving the rest of the response
 * (headings/options, required meal types) intact.
 *
 * Getter shape (verified): `.registers 2`, `public final`, body is a single
 * `iget-boolean v0, p0, ...->shouldShowLockState:Z` + `return v0`. The name pin is
 * required because the Kotlin data-class `component4()Z` method has the identical body;
 * the field is resolved through its Gson serialized name `should_show_lock_state`.
 */
object MealEditorShouldShowLockStateFingerprint : Fingerprint(
    classFingerprint = MealEditorResponseClassFingerprint,
    name = "getShouldShowLockState",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, type = "Z"),
    ),
    custom = { method, classDef ->
        val fieldName = classDef.gsonFieldName("should_show_lock_state", fieldType = "Z")
        fieldName != null &&
            method.implementation?.registerCount == 2 &&
            method.readsBooleanField(classDef.type, fieldName)
    },
)

/**
 * Matches `MealEditorResponse.getLockStateInfo()` (smali line 1867; same getter name
 * and shape in 31.5/31.6).
 *
 * `MealEditorUseCase` copies it into `MealEditorUiModel` (smali line 690), and
 * `MealEditorActivity.s6()` opens `UpSellBottomSheetFragment` (`ok0/g$a`, `"meal_editing"`
 * source) as soon as the returned `LockStateInfo` is non-null. Returning `null` drops
 * the upsell. Runtime visibility of this upsell on the test account is unverified.
 *
 * Getter shape (verified): `.registers 2`, `public final`, body is a single
 * `iget-object v0, p0, ...->lockStateInfo:...;` + `return-object v0`. The name pin is
 * required because the Kotlin data-class `component5()` method has the identical body;
 * the field is resolved through its Gson serialized name `lock_state_info`.
 */
object MealEditorLockStateInfoFingerprint : Fingerprint(
    classFingerprint = MealEditorResponseClassFingerprint,
    name = "getLockStateInfo",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Lcom/healthifyme/mealtype/data/model/LockStateInfo;",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            type = "Lcom/healthifyme/mealtype/data/model/LockStateInfo;",
        ),
    ),
    custom = { method, classDef ->
        val fieldName = classDef.gsonFieldName("lock_state_info")
        fieldName != null &&
            method.implementation?.registerCount == 2 &&
            method.readsObjectField(classDef.type, fieldName)
    },
)

/**
 * Class locator for the calorie-budget editor payload `CalorieBudgetEditorResponse`
 * (classes12, name kept in 31.5/31.6/32.0).
 *
 * `CalorieBudgetEditorUseCase` maps the response into `CalorieBudgetEditorUiModel`; the
 * `should_show_lock_state` / `lock_state_info` fields drive the budget-editor lock and
 * upsell, while the sibling boolean `edit_by_calories` (`shouldEditBudgetByCal`) is
 * unrelated and left untouched.
 *
 * Anchors (verified against `smali/classes12/com/healthifyme/mealtype/data/model/`
 * `CalorieBudgetEditorResponse.smali`; same annotations in 31.5/31.6):
 * - `toString` literal `"CalorieBudgetEditorResponse(toolbarTitle="` (line 3966) —
 *   unique in the APK;
 * - source file `CalorieBudgetEditorResponse.kt` (line 3);
 * - Gson (`@zh/c`) fields `should_show_lock_state` (boolean) and `lock_state_info`.
 */
object CalorieBudgetEditorResponseClassFingerprint : Fingerprint(
    name = "toString",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(
        string("CalorieBudgetEditorResponse(toolbarTitle="),
    ),
    custom = { _, classDef ->
        classDef.sourceFile == "CalorieBudgetEditorResponse.kt" &&
            classDef.hasGsonField("should_show_lock_state", fieldType = "Z") &&
            classDef.hasGsonField("lock_state_info")
    },
)

/**
 * Matches `CalorieBudgetEditorResponse.getShouldShowLockState()Z` (smali line 3427;
 * same getter name and shape in 31.5/31.6).
 *
 * Read by `CalorieBudgetEditorUseCase` (smali line 301) and fed into the editor UI model
 * to gate the locked budget screen. Forcing it `false` removes the lock branch while
 * leaving the budget payload intact.
 *
 * Getter shape (verified): `.registers 2`, `public final`, body is a single
 * `iget-boolean v0, p0, ...->shouldShowLockState:Z` + `return v0`. The name pin selects
 * this getter over the identical data-class `component8()Z` method (and the sibling
 * `getShouldEditBudgetByCal()` reads a different field); the field is resolved through
 * its Gson serialized name `should_show_lock_state`.
 */
object CalorieBudgetEditorShouldShowLockStateFingerprint : Fingerprint(
    classFingerprint = CalorieBudgetEditorResponseClassFingerprint,
    name = "getShouldShowLockState",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, type = "Z"),
    ),
    custom = { method, classDef ->
        val fieldName = classDef.gsonFieldName("should_show_lock_state", fieldType = "Z")
        fieldName != null &&
            method.implementation?.registerCount == 2 &&
            method.readsBooleanField(classDef.type, fieldName)
    },
)

/**
 * Matches `CalorieBudgetEditorResponse.getLockStateInfo()` (smali line 3379; same getter
 * name and shape in 31.5/31.6).
 *
 * `CalorieBudgetEditorUseCase` copies it into `CalorieBudgetEditorUiModel` (smali line
 * 285); `CalorieBudgetEditActivity.O6(Lmk0/a;)` checks the lock flag and opens
 * `pk0/b.f0(LockStateInfo)` when locked. Returning `null` drops that upsell path.
 * Runtime visibility of this upsell on the test account is unverified.
 *
 * Getter shape (verified): `.registers 2`, `public final`, body is a single
 * `iget-object v0, p0, ...->lockStateInfo:...;` + `return-object v0`. The name pin is
 * required because the Kotlin data-class `component6()` method has the identical body;
 * the field is resolved through its Gson serialized name `lock_state_info`.
 */
object CalorieBudgetEditorLockStateInfoFingerprint : Fingerprint(
    classFingerprint = CalorieBudgetEditorResponseClassFingerprint,
    name = "getLockStateInfo",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Lcom/healthifyme/mealtype/data/model/LockStateInfo;",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            type = "Lcom/healthifyme/mealtype/data/model/LockStateInfo;",
        ),
    ),
    custom = { method, classDef ->
        val fieldName = classDef.gsonFieldName("lock_state_info")
        fieldName != null &&
            method.implementation?.registerCount == 2 &&
            method.readsObjectField(classDef.type, fieldName)
    },
)

/**
 * Class locator for the budget response `UserBudgetResponse` (`Lrd0/k;` in 32.0,
 * `Lod0/k;` in 31.6, `Lwd0/k;` in 31.5, classes12).
 *
 * Its `is_locked` flag toggles the budget edit lock UI in `EditBudgetActivity` (call
 * sites at smali lines 1568 and 3859 in 32.0).
 *
 * Anchors (verified against `smali/classes12/rd0/k.smali`; same in 31.5/31.6):
 * - `toString` literal `"UserBudgetResponse(calBudgetConfig="` (line 1156) — unique in
 *   the APK;
 * - source file `UserBudgetResponse.kt` (line 3);
 * - Gson (`@zh/c`) field `is_locked` (boolean, lines 127-130).
 *
 * The obfuscated class name is deliberately not used as an anchor.
 */
object UserBudgetResponseClassFingerprint : Fingerprint(
    name = "toString",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(
        string("UserBudgetResponse(calBudgetConfig="),
    ),
    custom = { _, classDef ->
        classDef.sourceFile == "UserBudgetResponse.kt" &&
            classDef.hasGsonField("is_locked", fieldType = "Z")
    },
)

/**
 * Matches `UserBudgetResponse.isLocked()Z` (`Lrd0/k;`, smali line 679, method `h()Z`;
 * same getter shape in 31.5/31.6).
 *
 * `EditBudgetActivity` reads this flag at two sites to toggle its locked UI. Forcing it
 * `false` removes the client-side lock; saving may still be server-validated and
 * rejected for a non-entitled account.
 *
 * Getter shape (verified): `.registers 2`, `public final`, body is a single
 * `iget-boolean v0, p0, ...->h:Z` + `return v0`. The field is resolved through its Gson
 * serialized name `is_locked`, not the obfuscated `h`.
 */
object UserBudgetIsLockedFingerprint : Fingerprint(
    classFingerprint = UserBudgetResponseClassFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, type = "Z"),
    ),
    custom = { method, classDef ->
        val fieldName = classDef.gsonFieldName("is_locked", fieldType = "Z")
        fieldName != null &&
            method.implementation?.registerCount == 2 &&
            method.readsBooleanField(classDef.type, fieldName)
    },
)

/**
 * Class locator for the food-log meal-suggestion model `MealSuggestionUiModel`
 * (`Lbx0/s;`, classes12).
 *
 * Its `shouldShowLockState` flag drives the "Unlock Suggestions" upsell card in the
 * food-log meal suggestions (`dk0/e0`, `MealSuggestionsAdapter`).
 *
 * Anchors (verified against `smali/classes12/bx0/s.smali`):
 * - `toString` literal `"MealSuggestionUiModel(mealTypeChar="` (line 2028) — unique in
 *   the APK;
 * - source file `MealSuggestionResponse.kt` (line 3).
 *
 * The obfuscated class name `bx0/s` is deliberately not used as an anchor.
 */
object MealSuggestionUiModelClassFingerprint : Fingerprint(
    name = "toString",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(
        string("MealSuggestionUiModel(mealTypeChar="),
    ),
    custom = { _, classDef -> classDef.sourceFile == "MealSuggestionResponse.kt" },
)

/**
 * Matches the `MealSuggestionUiModel.shouldShowLockState` getter (`Lbx0/s;`, smali line
 * 1507, method `f()Z`).
 *
 * `MealSuggestionsAdapter` (`dk0/e0`, smali line 2373) passes the flag into
 * `K(Lwj0/w0;Lcom/healthifyme/food_track/model/FoodInfo;Z)` (smali line 939), which
 * switches the suggestion card between the locked "Unlock Suggestions" overlay
 * (`onLockClick` → `DiyFeaturesV5Activity` / HealthifySmart paywall) and the normal
 * suggestion cards with their normal click handler. `FoodLogsActivity.x8` (smali line
 * 32086) only uses the same flag for the `"locked"`/`"unlocked"` analytics label, not as
 * a functional gate. Forcing it `false` therefore shows the normal suggestion cards.
 *
 * Getter shape (verified): `.registers 2`, `public final`, body is a single
 * `iget-boolean v0, p0, Lbx0/s;->g:Z` + `return v0`. `f()Z` is the only zero-arg
 * boolean getter on the class, and `isSingleFieldGetter` pins the exact body shape
 * without relying on the obfuscated field name `g`.
 */
object MealSuggestionShouldShowLockFingerprint : Fingerprint(
    classFingerprint = MealSuggestionUiModelClassFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, type = "Z"),
    ),
    custom = { method, classDef ->
        method.isSingleFieldGetter(classDef, Opcode.IGET_BOOLEAN, Opcode.RETURN, "Z")
    },
)
