/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.pinterest.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.pinterest.misc.extension.enableCapability
import app.morphe.patches.pinterest.misc.extension.enableStatus
import app.morphe.patches.pinterest.misc.extension.freeLocalsAt
import app.morphe.patches.pinterest.misc.extension.parameterRegister
import app.morphe.patches.pinterest.misc.extension.patchLog
import app.morphe.patches.pinterest.misc.extension.pinterestExtensionPatch
import app.morphe.patches.pinterest.misc.extension.requireLocals
import app.morphe.patches.pinterest.misc.extension.requireParameterIntact
import app.morphe.patches.pinterest.misc.extension.requireStatusMethod
import app.morphe.patches.pinterest.misc.extension.requireStub
import app.morphe.patches.pinterest.misc.extension.requireThisIntact
import app.morphe.patches.pinterest.misc.extension.writeStub
import app.morphe.patches.pinterest.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstructionsAtControlFlowLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val PATCH = "Hide pop-up banners"

/** The view that hosts Pinterest's education steps and its pop-up banner. It keeps its name. */
internal const val EDUCATION_CONTAINER = "Lcom/pinterest/education/view/EducationNewContainerView;"

/** Pinterest's pop-up banner, such as "Shop recommended merchants". It keeps its name. */
internal const val BANNER_OVERLAY = "Lcom/pinterest/gestalt/bannerOverlay/GestaltBannerOverlay;"

/**
 * What the banner's listener setter takes: the whole banner, its X, then its two buttons. The
 * setter's own name is made up per build, so the show method is found by this shape instead.
 */
internal val BANNER_LISTENERS = List(4) { "Landroid/view/View\$OnClickListener;" }

internal const val POPUP_BANNER_HOOK ="$UI_HOOKS->popupBanner(Landroid/view/View;)V"

/** Pinterest's main activity, which puts up the bar that says you're offline. It keeps its name. */
internal const val MAIN_ACTIVITY = "Lcom/pinterest/activityLibrary/activity/task/activity/MainActivity;"

internal const val OFFLINE_BANNER_HOOK = "$UI_HOOKS->hideOfflineBanner(I)Z"

/**
 * The main activity's connection handler (#48): its one `(Z)V` method that calls two or more
 * `()V` methods on the offline bar, which is offline and back online. The bar is the activity
 * field whose class is a FrameLayout built from the activity and a view. Every name but the
 * activity's is made up per build, so they're found by shape.
 */
/** An instance method of the container, or a static one taking the container first. */
internal fun Method.isOnContainer() = implementation != null &&
    (!AccessFlags.STATIC.isSet(accessFlags) || parameterTypes.firstOrNull()?.toString() == EDUCATION_CONTAINER)

internal fun BytecodePatchContext.offlineHandler(): MutableMethod {
    val activity = classDefByOrNull(MAIN_ACTIVITY) ?: throw PatchException("$PATCH: $MAIN_ACTIVITY is missing")
    val bar = activity.fields.map { it.type }.distinct().filter { type ->
        val candidate = if (type.startsWith("L")) classDefByOrNull(type) else null
        candidate != null && candidate.superclass == "Landroid/widget/FrameLayout;" && candidate.methods.any { built ->
            built.name == "<init>" && built.parameterTypes.map { it.toString() } == listOf(MAIN_ACTIVITY, "Landroid/view/View;")
        }
    }.one("$PATCH: the offline bar")
    val handler = activity.methods.filter { method ->
        method.returnType == "V" && method.parameterTypes.map { it.toString() } == listOf("Z") &&
            method.calls().count { it.definingClass == bar && it.returnType == "V" && it.parameters().isEmpty() } >= 2
    }.one("$PATCH: the connection handler")
    return mutable(handler)
}

/**
 * Hands the banner to the extension as the container's show method returns. The method shows the
 * banner, wires its X to Pinterest's own dismissal, then runs the rest of its steps, so the hook goes
 * at the method's one return, after anything that could re-register what the X takes down.
 */
internal const val EDUCATION_TIPS = "$EXTENSION_PACKAGE/ui/EducationTips;"
internal const val TIP_KEPT_HOOK = "$EDUCATION_TIPS->kept(Ljava/lang/Object;)Ljava/lang/Object;"
internal const val TIP_DECLINE_HOOK = "$EDUCATION_TIPS->decline(Ljava/lang/Object;)Z"

/** The experience the save-for-later hint on the Save button carries: Hide Save button hint's one tip. */
internal const val SAVE_BUTTON_HINT_EXPERIENCE = "ANDROID_SABR_SAVE_FOR_LATER_TOOLTIP"
private const val HASH_MAP = "Ljava/util/HashMap;"

/**
 * Where Pinterest keeps the experiences its server hands out, tips and tours among them (#48): the
 * code that shows one, the model it takes, the two int fields of that model that say which
 * experience it is and how it's shown (each a value of an enum that keeps its names), and the store
 * that keeps a model per spot in the app, with its lookup and its take.
 */
internal class TipTargets(
    val router: Method,
    val model: String,
    val experience: String,
    val experienceEnum: String,
    val display: String,
    val displayEnum: String,
    val getter: Method,
    val remover: Method,
)

/**
 * Finds [TipTargets] without changing anything. The code that shows an experience is the one
 * method outside the extension that calls inflateEducationContainer() and takes a String, the model
 * and the spot first. It compares the model's int fields with enum values, and the enum whose
 * names include TOOLTIP, GUIDE and NUX is how an experience is shown. The store's lookup and take
 * are the only methods from the spot to the model whose one HashMap call is get, or remove.
 */
internal fun BytecodePatchContext.tipTargets(): TipTargets {
    val what = "$PATCH: tips"
    val routers = mutableListOf<Method>()
    classDefForEach { owner ->
        if (owner.type.startsWith(EXTENSION_PACKAGE)) return@classDefForEach
        owner.methods.filterTo(routers) { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType.startsWith("L") &&
                method.parameterTypes.size >= 3 && method.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                method.calls().any { it.name == "inflateEducationContainer" && it.returnType == "V" && it.parameterTypes.isEmpty() }
        }
    }
    val router = routers.one("$what: the code that shows an experience")
    val model = router.parameterTypes[1].toString()
    val placement = router.parameterTypes[2].toString()
    val body = router.instructions()
    val reads = body.indices.mapNotNull { at ->
        val field = (body[at] as? ReferenceInstruction)?.reference as? FieldReference
        val next = body.getOrNull(at + 1)
        val constant = (next as? ReferenceInstruction)?.reference as? FieldReference
        if (body[at].opcode != Opcode.IGET || field == null || field.definingClass != model || field.type != "I" ||
            next?.opcode != Opcode.SGET_OBJECT || constant == null || constant.type != constant.definingClass
        ) return@mapNotNull null
        field.toString() to constant.type
    }.distinct()
    if (reads.size != 2 || reads.map { it.first }.distinct().size != 2 || reads.map { it.second }.distinct().size != 2) {
        throw PatchException("$what: expected two fields of $model compared with two enums, found $reads")
    }
    fun names(type: String) = (classDefByOrNull(type) ?: throw PatchException("$what: no $type")).fields.map { it.name }.toSet()
    val (shown, named) = reads.partition { names(it.second).containsAll(listOf("TOOLTIP", "GUIDE", "NUX")) }
    val display = shown.one("$what: how an experience is shown")
    val experience = named.one("$what: which experience it is")
    for (type in listOf(display.second, experience.second)) {
        classDefByOrNull(type)!!.methods.filter {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.name == "findByValue" && it.returnType == type &&
                it.parameterTypes.map(CharSequence::toString) == listOf("I")
        }.one("$what: $type's findByValue")
    }
    val getters = mutableListOf<Method>()
    val removers = mutableListOf<Method>()
    classDefForEach { owner ->
        if (owner.type.startsWith(EXTENSION_PACKAGE)) return@classDefForEach
        for (method in owner.methods) {
            if (AccessFlags.STATIC.isSet(method.accessFlags) || method.returnType != model ||
                method.parameterTypes.map(CharSequence::toString) != listOf(placement)
            ) continue
            when (method.calls().filter { it.definingClass == HASH_MAP }.map { it.name }) {
                listOf("get") -> getters += method
                listOf("remove") -> removers += method
            }
        }
    }
    val getter = getters.one("$what: the store's lookup by spot")
    val remover = removers.one("$what: the store's take by spot")
    if (getter.definingClass != remover.definingClass) {
        throw PatchException("$what: the lookup and the take are in different classes")
    }
    for (method in listOf(getter, remover)) {
        val code = method.instructions()
        code.indices.filter { code[it].opcode == Opcode.RETURN_OBJECT }.one("$what: ${method.name}'s return")
        if (method.implementation?.tryBlocks?.isNotEmpty() == true) {
            throw PatchException("$what: ${method.definingClass}->${method.name} has a try block around its return")
        }
    }
    return TipTargets(router, model, experience.first, experience.second, display.first, display.second, getter, remover)
}

/** The stub that reads an experience's name for the extension: the enum's name for one of [model]'s int fields. */
private fun nameStub(model: String, field: String, enum: String) = """
    instance-of v0, p0, $model
    if-eqz v0, :none
    check-cast p0, $model
    iget v0, p0, $field
    invoke-static { v0 }, $enum->findByValue(I)$enum
    move-result-object v0
    if-eqz v0, :none
    invoke-virtual { v0 }, Ljava/lang/Enum;->name()Ljava/lang/String;
    move-result-object v0
    return-object v0
    :none
    const/4 v0, 0x0
    return-object v0
"""

/**
 * Hide tips and tooltips (#48). The store's lookup and take hand each model they answer to the
 * extension, which answers null for a tip while the switch is on, so whatever asks for a spot finds
 * nothing there. The code that shows an experience asks first too, for a model that reached it
 * another way, and returns nothing before it builds a view. Everything is found before anything
 * changes. Hide Save button hint turns down one experience through the same hooks, by the name the
 * stub reads, so its switch is there only where the experience enum still has that name.
 */
internal fun BytecodePatchContext.educationTips() {
    val targets = tipTargets()
    requireStatusMethod("tips")
    requireStatusMethod("saveButtonHint")
    requireStub(EDUCATION_TIPS, "experienceName")
    requireStub(EDUCATION_TIPS, "displayName")
    val router = mutable(targets.router)
    router.requireLocals("$PATCH: tips", 1)
    writeStub(EDUCATION_TIPS, "experienceName", 2, nameStub(targets.model, targets.experience, targets.experienceEnum))
    writeStub(EDUCATION_TIPS, "displayName", 2, nameStub(targets.model, targets.display, targets.displayEnum))
    for (method in listOf(targets.getter, targets.remover)) {
        val store = mutable(method)
        val code = store.instructions()
        val at = code.indices.single { code[it].opcode == Opcode.RETURN_OBJECT }
        val register = (code[at] as OneRegisterInstruction).registerA
        store.addInstructionsAtControlFlowLabel(at, """
            invoke-static/range { v$register .. v$register }, $TIP_KEPT_HOOK
            move-result-object v$register
            check-cast v$register, ${targets.model}
        """)
    }
    val model = router.parameterRegister(1)
    router.addInstructionsWithLabels(0, """
        invoke-static/range { $model .. $model }, $TIP_DECLINE_HOOK
        move-result v0
        if-eqz v0, :hush_tip
        const/4 v0, 0x0
        return-object v0
    """, ExternalLabel("hush_tip", router.getInstruction(0)))
    enableCapability("tips")
    if (classDefByOrNull(targets.experienceEnum)?.fields?.any { it.name == SAVE_BUTTON_HINT_EXPERIENCE } == true) {
        enableCapability("saveButtonHint")
    } else {
        patchLog.warning("$PATCH: ${targets.experienceEnum} names no $SAVE_BUTTON_HINT_EXPERIENCE, so there's no Hide Save button hint switch")
    }
}

@Suppress("unused")
val hidePopupBannersPatch = bytecodePatch(
    name = PATCH,
    description = "Closes pop-up banners such as \"Shop recommended merchants\" the way their X does, so " +
        "Pinterest records that you dismissed them. A second switch hides the bar at the top that says you're " +
        "offline, then back online. A third turns down Pinterest's how-to tips, the first-time tours it shows " +
        "again and the \"Invite collaborators\" pop-up after you save. A fourth turns down only the save-for-later hint " +
        "on the Save button. All start off. Turn them on in HushPinterest settings > Interface.",
) {
    category("Feed")
    dependsOn(settingsPatch, pinterestExtensionPatch)
    compatibleWith(*AppCompatibilities.pinterest())
    execute {
        requireStatusMethod("hidePopupBanners")
        requireStatusMethod("popupBanners")
        requireStatusMethod("offlineBanner")
        // The offline bar (#48), on its own switch. Found before anything changes, so a build that
        // puts it up differently keeps the banner switch and no offline row.
        val handler = try {
            offlineHandler().also { it.requireLocals("$PATCH: connection handler", 1) }
        } catch (missing: PatchException) {
            patchLog.warning("${missing.message}. The offline bar keeps showing.")
            null
        }
        val container = classDefByOrNull(EDUCATION_CONTAINER)
            ?: throw PatchException("$PATCH: $EDUCATION_CONTAINER is missing")
        val field = container.fields.filter { it.type == BANNER_OVERLAY }
            .one("$PATCH: the education container's banner field")
        // The container's method that sets the banner's four click listeners: a static one taking the
        // container first through 14.45.0, an instance one on 14.46.0 (`k(itd, Rect, rlg)`).
        val show = container.methods.filter { method ->
            method.returnType == "V" && method.isOnContainer() &&
                method.calls().any { it.definingClass == BANNER_OVERLAY && it.returnType == "V" && it.parameters() == BANNER_LISTENERS }
        }.one("$PATCH: the method that shows the banner")
        val body = show.instructions()
        val returnAt = body.indices.filter { body[it].opcode == Opcode.RETURN_VOID }
            .one("$PATCH: the show method's return")
        val self = if (AccessFlags.STATIC.isSet(show.accessFlags)) {
            show.requireParameterIntact(PATCH, 0, listOf(returnAt))
            show.parameterRegister(0)
        } else {
            show.requireThisIntact(PATCH, listOf(returnAt))
            "p0"
        }
        val register = show.freeLocalsAt(PATCH, returnAt, 1).single()
        mutable(show).addInstructionsAtControlFlowLabel(returnAt, """
            move-object/from16 v$register, $self
            iget-object v$register, v$register, $EDUCATION_CONTAINER->${field.name}:$BANNER_OVERLAY
            invoke-static { v$register }, $POPUP_BANNER_HOOK
        """)
        enableCapability("popupBanners")

        if (handler != null) {
            val online = handler.parameterRegister(0)
            handler.addInstructionsWithLabels(0, """
                invoke-static/range { $online .. $online }, $OFFLINE_BANNER_HOOK
                move-result v0
                if-eqz v0, :hush_offline_bar
                return-void
            """, ExternalLabel("hush_offline_bar", handler.getInstruction(0)))
            enableCapability("offlineBanner")
        }
        optionalTarget(PATCH, "Hide tips and tooltips") { educationTips() }
        enableStatus("hidePopupBanners")
    }
}
