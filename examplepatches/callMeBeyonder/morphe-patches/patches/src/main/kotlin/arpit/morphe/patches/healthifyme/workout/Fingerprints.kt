package arpit.morphe.patches.healthifyme.workout

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue

/**
 * `true` when [this] class has a field of [fieldType] annotated with Gson's
 * `@SerializedName` (`Lzh/c;` in both 31.5 and 31.6) whose value is [serializedName].
 *
 * The serialized names are DEX annotation values and survive R8; they pin the exact
 * Gson model shape of a class, which instruction filters alone cannot express.
 *
 * This helper is duplicated from the `premium` patch group on purpose — fingerprint
 * helpers are private to their package.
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
 * on the getter being the only `()Z` method in the class — the workout models have
 * several sibling boolean getters.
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
 * Companion to [readsBooleanField] for the nullable `Boolean` response models.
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
 * Class locator for `WorkoutSetCategory` (`Lcom/healthifyme/basic/workoutset/data/model/`
 * `WorkoutSetCategory;`, classes12 in both versions).
 *
 * The model is the card payload of the "Workout sets" category list; its `isLocked`
 * flag drives the lock badge and the locked-item treatment in
 * `WorkoutSetsCategoryListActivity` and is copied into the workout detail model by
 * `jc0/i` (31.6) / `rc0/i` (31.5).
 *
 * Anchors (verified against `smali-31.6/classes12/.../WorkoutSetCategory.smali` and
 * `smali/classes12/.../WorkoutSetCategory.smali`):
 * - `toString` literals `"WorkoutSetCategory(calories="` and `", workoutSets="` — the
 *   first one is unique in the APK;
 * - source file `WorkoutSetCategoryResponse.kt` (shared with the companion object and
 *   the serializer, which have no `is_locked` field);
 * - Gson (`@zh/c`) boolean field `is_locked`.
 *
 * The obfuscated class name is deliberately not used as an anchor.
 */
object WorkoutSetCategoryClassFingerprint : Fingerprint(
    name = "toString",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(
        string("WorkoutSetCategory(calories="),
        string(", workoutSets="),
    ),
    custom = { _, classDef ->
        classDef.sourceFile == "WorkoutSetCategoryResponse.kt" &&
            classDef.hasGsonField("is_locked", fieldType = "Z")
    },
)

/**
 * Matches `WorkoutSetCategory.getIsLocked()Z` (`n()Z`, line 1995 in 31.6 / 2006 in 31.5).
 *
 * The getter is read by `WorkoutSetsCategoryListActivity` (lock badge/treatment) and by
 * the detail-model mapper; forcing it `false` makes every category render unlocked.
 *
 * Getter shape (verified in both versions): `.registers 2`, `public final`, a single
 * `iget-boolean` of the `is_locked` field + `return v0`. The sibling `o()Z`
 * (`is_smart_category`) has the same shape, so the backing field is resolved through
 * its Gson serialized name instead of the getter name.
 */
object WorkoutSetCategoryIsLockedFingerprint : Fingerprint(
    classFingerprint = WorkoutSetCategoryClassFingerprint,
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
 * Class locator for `WorkoutSet` (`Lcom/healthifyme/basic/workoutset/data/model/`
 * `WorkoutSet;`, classes12 in both versions).
 *
 * The per-workout model inside a category; `isLocked` is applied by the category-list
 * adapter (`WorkoutSetsCategoryListActivity$a`) to blank the copy and draw the lock
 * indicator.
 *
 * Anchors (verified against `smali-31.6/classes12/.../WorkoutSet.smali` and
 * `smali/classes12/.../WorkoutSet.smali`):
 * - `toString` literals `"WorkoutSet(calories="` and `", workoutSetType="` — the first
 *   one is unique in the APK;
 * - source file `WorkoutSet.kt` (shared with the companion object, which has no
 *   `is_locked` field);
 * - Gson (`@zh/c`) boolean field `is_locked`.
 */
object WorkoutSetClassFingerprint : Fingerprint(
    name = "toString",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(
        string("WorkoutSet(calories="),
        string(", workoutSetType="),
    ),
    custom = { _, classDef ->
        classDef.sourceFile == "WorkoutSet.kt" &&
            classDef.hasGsonField("is_locked", fieldType = "Z")
    },
)

/**
 * Matches `WorkoutSet.getIsLocked()Z` (`i()Z`, line 1514 in 31.6 / 1525 in 31.5).
 *
 * Its only consumer is the category-list item binder; forcing it `false` removes the
 * blanked text/lock treatment for the workout rows.
 *
 * Getter shape (verified in both versions): `.registers 2`, `public final`, a single
 * `iget-boolean` of the `is_locked` field + `return v0`.
 */
object WorkoutSetIsLockedFingerprint : Fingerprint(
    classFingerprint = WorkoutSetClassFingerprint,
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
 * Class locator for `WorkoutDetailModel` (`Lcom/healthifyme/basic/mediaWorkouts/data/`
 * `models/WorkoutDetailModel;`, classes11 in both versions).
 *
 * The media-workout detail payload; `isLocked` is captured by
 * `MediaWorkoutMainViewModel$e` and drives the lock overlay in
 * `MediaWorkoutMainActivity`, and is also fed from the set-detail response in
 * `WorkoutSetsDetailActivity`.
 *
 * Anchors (verified against `smali-31.6/classes11/.../WorkoutDetailModel.smali` and
 * `smali/classes11/.../WorkoutDetailModel.smali`):
 * - `toString` literal `"WorkoutDetailModel(name="` — unique in the APK;
 * - source file `workoutDetailModel.kt` (lowercase `w`, as emitted by the build; shared
 *   with the companion object, which has no `is_locked` field);
 * - Gson (`@zh/c`) boolean field `is_locked`.
 */
object WorkoutDetailModelClassFingerprint : Fingerprint(
    name = "toString",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(
        string("WorkoutDetailModel(name="),
    ),
    custom = { _, classDef ->
        classDef.sourceFile == "workoutDetailModel.kt" &&
            classDef.hasGsonField("is_locked", fieldType = "Z")
    },
)

/**
 * Matches `WorkoutDetailModel.getIsLocked()Z` (`f()Z`, line 568 in 31.6 / 567 in 31.5).
 *
 * The only consumer is `MediaWorkoutMainViewModel$e.onSuccess()`, which forwards it to
 * `MediaWorkoutMainActivity` where it draws/hides the lock overlay. Forcing it `false`
 * opens the detail screen as unlocked.
 *
 * Getter shape (verified in both versions): `.registers 2`, `public final`, a single
 * `iget-boolean` of the `is_locked` field + `return v0`. The sibling `g(Z)V` is the
 * setter.
 */
object WorkoutDetailModelIsLockedFingerprint : Fingerprint(
    classFingerprint = WorkoutDetailModelClassFingerprint,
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
 * Class locator for `WorkoutSetDetailResponse` (`Lic0/f;` in 31.6, `Lqc0/f;` in 31.5,
 * classes12).
 *
 * The set-detail screen payload; its nullable `Boolean isLocked` is read by
 * `WorkoutSetsDetailActivity` (and `e20/h` / `m20/h` in the view-model path) to
 * blur/block the set detail and by the detail mapper when it builds
 * `WorkoutDetailModel`. The class has no `toString` literal, so it is located by its
 * response shape instead.
 *
 * Anchors (verified in both versions):
 * - source file `WorkoutSetDetailResponse.kt` (also used by the other response
 *   classes, so not sufficient on its own);
 * - Gson (`@zh/c`) fields `is_locked`, `is_featured`, and `is_favourite`, all
 *   `Ljava/lang/Boolean;` — only this class of the source-file group has them;
 * - a zero-argument `()Ljava/lang/Boolean;` getter reading a `Boolean` field (`m()` /
 *   `n()` are the two candidates; either resolves the same class).
 *
 * The obfuscated class names `ic0/f` / `qc0/f` are deliberately not used as anchors.
 */
object WorkoutSetDetailResponseClassFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Boolean;",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = "Ljava/lang/Boolean;"),
    ),
    custom = { _, classDef ->
        classDef.sourceFile == "WorkoutSetDetailResponse.kt" &&
            classDef.hasGsonField("is_locked", fieldType = "Ljava/lang/Boolean;") &&
            classDef.hasGsonField("is_featured", fieldType = "Ljava/lang/Boolean;") &&
            classDef.hasGsonField("is_favourite", fieldType = "Ljava/lang/Boolean;")
    },
)

/**
 * Matches `WorkoutSetDetailResponse.getIsLocked()` (`n()Ljava/lang/Boolean;`, line 580
 * in both versions).
 *
 * The payload flag is nullable — the original callers already treat `null` as
 * `false` (`isLocked != null && isLocked`), so returning `Boolean.FALSE` preserves
 * their semantics while always selecting the unlocked branch.
 *
 * Getter shape (verified in both versions): `.registers 2`, `public final`, a single
 * `iget-object` of the `is_locked` field + `return-object v0`. The sibling
 * `m()Ljava/lang/Boolean;` reads `is_favourite` and is excluded by the field pin.
 */
object WorkoutSetDetailResponseIsLockedFingerprint : Fingerprint(
    classFingerprint = WorkoutSetDetailResponseClassFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Boolean;",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = "Ljava/lang/Boolean;"),
    ),
    custom = { method, classDef ->
        val fieldName = classDef.gsonFieldName("is_locked", fieldType = "Ljava/lang/Boolean;")
        fieldName != null &&
            method.implementation?.registerCount == 2 &&
            method.readsObjectField(classDef.type, fieldName)
    },
)
