package app.zaxor.patches.maps.ui.customization

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.screenHostPatch
import app.zaxor.patches.maps.ui.sharedExtensionPatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.shared.addInstructionsAtLabel
import org.w3c.dom.Element

private const val ACTIVITY = "org.ungoogled.ui.CustomizationActivity"
private const val TITLE = "Customization"
/** drawable/quantum_gm_ic_edit_vd_theme_24 in this build. */
private const val EDIT_ICON = 0x7f080ba9
/** The row's click listener: opens the Customization screen with the sheet left open behind it. */
private const val OPEN = "Lorg/ungoogled/ui/CustomizationActivity\$Open;"

/** Declares the screen; it is launched by explicit class name from inside the app only. */
private val customizationManifestPatch = resourcePatch(
    description = "Declares the Customization screen.",
) {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as Element
            val activity = manifest.createElement("activity")
            activity.setAttribute("android:name", ACTIVITY)
            activity.setAttribute("android:exported", "false")
            activity.setAttribute("android:label", TITLE)
            activity.setAttribute("android:theme", "@android:style/Theme.DeviceDefault.DayNight")
            application.appendChild(activity)
        }
    }
}

/**
 * A sheet builder's Settings row: built by `bsoa.aB(context, listener)` and added
 * to the list straight away. Whatever follows depends on Trim account menu (Help &
 * feedback, or the list's finalize), so nothing after the add is matched.
 */
private fun settingsRowFingerprint(returnType: String, parameters: List<String>) = Fingerprint(
    returnType = returnType,
    parameters = parameters,
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_STATIC, definingClass = "Lbsaj;", name = "cw"),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, definingClass = "Lbwix;", name = "i", location = MatchAfterImmediately()),
    ),
)
private val modernSettingsRowFingerprint = settingsRowFingerprint("Lbqrr;", listOf("Lafyh;"))
private val legacySettingsRowFingerprint = settingsRowFingerprint("Lbqpl;", listOf("Z"))

/** 26.44's single account-sheet builder: `omi.a(Z)` adds Settings, then its own rows. */
private val settingsRowFingerprint2644 = Fingerprint(
    returnType = "Lbqvz;",
    parameters = listOf("Z"),
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_STATIC, definingClass = "Lbsgx;", name = "aP"),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, definingClass = "Lbwpw;", name = "i", location = MatchAfterImmediately()),
    ),
    custom = { method, _ -> method.definingClass == "Lomi;" },
)

/** 26.44's modern account-sheet builder: `kam.t(Lagdp;)Lbqye;`. */
private val modernSettingsRowFingerprint2644 = Fingerprint(
    returnType = "Lbqye;",
    parameters = listOf("Lagdp;"),
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_STATIC, definingClass = "Lbsgx;", name = "aP"),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, definingClass = "Lbwpw;", name = "i", location = MatchAfterImmediately()),
    ),
    custom = { method, _ -> method.definingClass == "Lkam;" },
)

@Suppress("unused")
val customizationScreenPatch = bytecodePatch(
    name = "Customization screen",
    description = "Adds a Customization row under Settings on the account sheet, with switches for the " +
        "patches here that can be turned back off inside the app.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, activityContextHookPatch, screenHostPatch, customizationManifestPatch)

    execute {
        if (packageMetadata.versionName == "26.44.06.1006895251") {
            buildCustomization2644()
            return@execute
        }
        if (packageMetadata.versionName == "26.47.00.1022347503") {
            buildCustomization2647()
            return@execute
        }
        if (packageMetadata.versionName == "26.49.00.1032234246") {
            buildCustomization2649()
            return@execute
        }
        // 1. A row builder of our own on the sheet's row holder, built the way Maps builds
        //    "Your data in Maps" (olr.a()), so the sheet's own rows are left alone -- this
        //    used to take that row's builder over, which forced Trim account menu on
        //    signed-in users who want those rows (issue #24). Its action id must be unique
        //    on the sheet (Maps throws "appears in more than one action"), so it is generated.
        val rowHolder = mutableClassDefBy("Lolm;")
        val template = rowHolder.methods.single { it.name == "a" && it.returnType == "Lbqxa;" && it.parameterTypes.isEmpty() }
        val templateRefs = template.implementation!!.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference?.toString() }
        listOf(
            "Lolm;->a:Lnwm;", "Lgej;->aF(Landroid/content/Context;I)Landroid/graphics/drawable/Drawable;",
            "Lbqxa;->a()Lbqwy;", "Lbqwy;->c(I)V", "Lbqwy;->d(Ljava/lang/String;)V", "Lbqwy;->f(I)V",
            "Lbqwy;->e(Landroid/view/View\$OnClickListener;)V", "Lbqwx;->d:Lbqwx;", "Lbqwy;->a()Lbqxa;",
        ).forEach { if (it !in templateRefs) throw PatchException("account sheet row builder no longer uses $it") }
        rowHolder.methods.add(
            ImmutableMethod(
                rowHolder.type, "uaCustomizationRow", emptyList(), "Lbqxa;",
                AccessFlags.PUBLIC.value or AccessFlags.FINAL.value, null, null, MutableMethodImplementation(6),
            ).toMutable().apply {
                addInstructions(
                    0,
                    """
                        iget-object v0, p0, Lolm;->a:Lnwm;
                        const v1, $EDIT_ICON
                        invoke-static { v0, v1 }, Lgej;->aF(Landroid/content/Context;I)Landroid/graphics/drawable/Drawable;
                        move-result-object v1
                        invoke-static { }, Lbqxa;->a()Lbqwy;
                        move-result-object v3
                        invoke-static { }, Landroid/view/View;->generateViewId()I
                        move-result v4
                        invoke-virtual { v3, v4 }, Lbqwy;->c(I)V
                        iput-object v1, v3, Lbqwy;->a:Landroid/graphics/drawable/Drawable;
                        const-string v4, "$TITLE"
                        invoke-virtual { v3, v4 }, Lbqwy;->d(Ljava/lang/String;)V
                        const v4, 0x161a8
                        invoke-virtual { v3, v4 }, Lbqwy;->f(I)V
                        new-instance v2, $OPEN
                        invoke-direct { v2, v0 }, $OPEN-><init>(Landroid/content/Context;)V
                        invoke-virtual { v3, v2 }, Lbqwy;->e(Landroid/view/View${'$'}OnClickListener;)V
                        sget-object v4, Lbqwx;->d:Lbqwx;
                        iput-object v4, v3, Lbqwy;->d:Lbqwx;
                        invoke-virtual { v3 }, Lbqwy;->a()Lbqxa;
                        move-result-object v0
                        return-object v0
                    """,
                )
            },
        )

        // 2. Add it right after Settings in both of the sheet's builders. The Settings row's
        //    own listener is `new Lolq(holder, case)`, which names the row holder; the row's
        //    result register is dead after its add (the next row writes it before any read),
        //    so it carries ours. Trim account menu removes rows one by one, never this one.
        fun addAfterSettings(fp: Fingerprint) {
            val method = fp.method
            val instructions = method.implementation!!.instructions
            val build = fp.instructionMatches[0].index
            val add = fp.instructionMatches[2].index
            val listener = instructions.subList(0, build).lastOrNull {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { r ->
                    r.definingClass == "Loll;" && r.name == "<init>"
                } == true
            } as? Instruction35c ?: throw PatchException("Settings row listener not found in ${method.definingClass}")
            val holder = listener.registerD
            val row = (instructions[fp.instructionMatches[1].index] as OneRegisterInstruction).registerA
            val list = (instructions[add] as Instruction35c).registerC
            if (holder > 15 || row > 15) throw PatchException("Settings row registers out of move-object range: v$holder, v$row")
            method.addInstructionsAtLabel(
                add + 1,
                """
                    move-object v$row, v$holder
                    check-cast v$row, Lolm;
                    invoke-virtual { v$row }, Lolm;->uaCustomizationRow()Lbqxa;
                    move-result-object v$row
                    invoke-virtual { v$list, v$row }, Lbwix;->i(Ljava/lang/Object;)V
                """,
            )
        }
        addAfterSettings(modernSettingsRowFingerprint)
        addAfterSettings(legacySettingsRowFingerprint)
    }
}


/** The 26.44 account sheet moved the row holder to `omf` and the builder to `brdm`/`brdk`. */
context(context: BytecodePatchContext)
private fun buildCustomization2644() {
    val rowHolder = context.mutableClassDefBy("Lomf;")
    val template = rowHolder.methods.single {
        it.name == "a" && it.returnType == "Lbrdm;" && it.parameterTypes.isEmpty()
    }
    val templateRefs = template.implementation!!.instructions.mapNotNull {
        (it as? ReferenceInstruction)?.reference?.toString()
    }
    listOf(
        "Lomf;->a:Lnxh;",
        "Lgez;->aC(Landroid/content/Context;I)Landroid/graphics/drawable/Drawable;",
        "Lbrdm;->a()Lbrdk;",
        "Lbrdk;->c(I)V", "Lbrdk;->d(Ljava/lang/String;)V", "Lbrdk;->f(I)V",
        "Lbrdk;->e(Landroid/view/View${'$'}OnClickListener;)V", "Lbrdk;->a()Lbrdm;",
    ).forEach { if (it !in templateRefs) throw PatchException("account sheet row builder no longer uses $it") }
    rowHolder.methods.add(
        ImmutableMethod(
            rowHolder.type, "uaCustomizationRow", emptyList(), "Lbrdm;",
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value, null, null, MutableMethodImplementation(6),
        ).toMutable().apply {
            addInstructions(
                0,
                """
                    iget-object v0, p0, Lomf;->a:Lnxh;
                    const v1, 0x7f080baa
                    invoke-static { v0, v1 }, Lgez;->aC(Landroid/content/Context;I)Landroid/graphics/drawable/Drawable;
                    move-result-object v1
                    invoke-static { }, Lbrdm;->a()Lbrdk;
                    move-result-object v3
                    invoke-static { }, Landroid/view/View;->generateViewId()I
                    move-result v4
                    invoke-virtual { v3, v4 }, Lbrdk;->c(I)V
                    iput-object v1, v3, Lbrdk;->a:Landroid/graphics/drawable/Drawable;
                    const-string v4, "$TITLE"
                    invoke-virtual { v3, v4 }, Lbrdk;->d(Ljava/lang/String;)V
                    const v4, 0x161a8
                    invoke-virtual { v3, v4 }, Lbrdk;->f(I)V
                    new-instance v2, $OPEN
                    invoke-direct { v2, v0 }, $OPEN-><init>(Landroid/content/Context;)V
                    invoke-virtual { v3, v2 }, Lbrdk;->e(Landroid/view/View${'$'}OnClickListener;)V
                    sget-object v4, Lbrdj;->b:Lbrdj;
                    iput-object v4, v3, Lbrdk;->d:Lbrdj;
                    invoke-virtual { v3 }, Lbrdk;->a()Lbrdm;
                    move-result-object v0
                    return-object v0
                """,
            )
        },
    )

    fun addAfterSettings2644(fp: Fingerprint) {
        val method = fp.method
        val instructions = method.implementation!!.instructions
        val build = fp.instructionMatches[0].index
        val add = fp.instructionMatches[2].index
        val listener = instructions.subList(0, build).lastOrNull {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { r ->
                r.definingClass == "Lome;" && r.name == "<init>"
            } == true
        } as? Instruction35c ?: throw PatchException("Settings row listener not found in ${method.definingClass}")
        val holder = listener.registerD
        val row = (instructions[fp.instructionMatches[1].index] as OneRegisterInstruction).registerA
        val list = (instructions[add] as Instruction35c).registerC
        if (holder > 15 || row > 15) throw PatchException("Settings row registers out of move-object range: v$holder, v$row")
        method.addInstructionsAtLabel(
            add + 1,
            """
                move-object v$row, v$holder
                check-cast v$row, Lomf;
                invoke-virtual { v$row }, Lomf;->uaCustomizationRow()Lbrdm;
                move-result-object v$row
                invoke-virtual { v$list, v$row }, Lbwpw;->i(Ljava/lang/Object;)V
            """,
        )
    }
    addAfterSettings2644(modernSettingsRowFingerprint2644)
    addAfterSettings2644(settingsRowFingerprint2644)
}

/** 26.47's account sheet: row holder `ool`, row `brlr` built by `brlp`, list `bwzs`. */
context(context: BytecodePatchContext)
private fun buildCustomization2647() {
    val rowHolder = context.mutableClassDefBy("Lool;")
    val template = rowHolder.methods.single {
        it.name == "a" && it.returnType == "Lbrlr;" && it.parameterTypes.isEmpty()
    }
    val templateRefs = template.implementation!!.instructions.mapNotNull {
        (it as? ReferenceInstruction)?.reference?.toString()
    }
    listOf(
        "Lool;->a:Ljava/lang/Object;",
        "Lfzc;->aP(Landroid/content/Context;I)Landroid/graphics/drawable/Drawable;",
        "Lbrlr;->a()Lbrlp;",
        "Lbrlp;->c(I)V", "Lbrlp;->d(Ljava/lang/String;)V", "Lbrlp;->f(I)V",
        "Lbrlp;->e(Landroid/view/View${'$'}OnClickListener;)V", "Lbrlp;->a()Lbrlr;",
    ).forEach { if (it !in templateRefs) throw PatchException("account sheet row builder no longer uses $it") }
    rowHolder.methods.add(
        ImmutableMethod(
            rowHolder.type, "uaCustomizationRow", emptyList(), "Lbrlr;",
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value, null, null, MutableMethodImplementation(6),
        ).toMutable().apply {
            addInstructions(
                0,
                """
                    iget-object v0, p0, Lool;->a:Ljava/lang/Object;
                    check-cast v0, Landroid/content/Context;
                    const v1, 0x7f080b85
                    invoke-static { v0, v1 }, Lfzc;->aP(Landroid/content/Context;I)Landroid/graphics/drawable/Drawable;
                    move-result-object v1
                    invoke-static { }, Lbrlr;->a()Lbrlp;
                    move-result-object v3
                    invoke-static { }, Landroid/view/View;->generateViewId()I
                    move-result v4
                    invoke-virtual { v3, v4 }, Lbrlp;->c(I)V
                    iput-object v1, v3, Lbrlp;->a:Landroid/graphics/drawable/Drawable;
                    const-string v4, "$TITLE"
                    invoke-virtual { v3, v4 }, Lbrlp;->d(Ljava/lang/String;)V
                    const v4, 0x161a8
                    invoke-virtual { v3, v4 }, Lbrlp;->f(I)V
                    new-instance v2, $OPEN
                    invoke-direct { v2, v0 }, $OPEN-><init>(Landroid/content/Context;)V
                    invoke-virtual { v3, v2 }, Lbrlp;->e(Landroid/view/View${'$'}OnClickListener;)V
                    sget-object v4, Lbrlo;->b:Lbrlo;
                    iput-object v4, v3, Lbrlp;->d:Lbrlo;
                    invoke-virtual { v3 }, Lbrlp;->a()Lbrlr;
                    move-result-object v0
                    return-object v0
                """,
            )
        },
    )

    fun addAfterSettings2647(fp: Fingerprint) {
        val method = fp.method
        val instructions = method.implementation!!.instructions
        val build = fp.instructionMatches[0].index
        val add = fp.instructionMatches[2].index
        val listener = instructions.subList(0, build).lastOrNull {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { r ->
                r.definingClass == "Look;" && r.name == "<init>"
            } == true
        } as? Instruction35c ?: throw PatchException("Settings row listener not found in ${method.definingClass}")
        val holder = listener.registerD
        val row = (instructions[fp.instructionMatches[1].index] as OneRegisterInstruction).registerA
        val list = (instructions[add] as Instruction35c).registerC
        if (holder > 15 || row > 15) throw PatchException("Settings row registers out of move-object range: v$holder, v$row")
        method.addInstructionsAtLabel(
            add + 1,
            """
                move-object v$row, v$holder
                check-cast v$row, Lool;
                invoke-virtual { v$row }, Lool;->uaCustomizationRow()Lbrlr;
                move-result-object v$row
                invoke-virtual { v$list, v$row }, Lbwzs;->i(Ljava/lang/Object;)V
            """,
        )
    }
    addAfterSettings2647(modernSettingsRowFingerprint2647)
    addAfterSettings2647(settingsRowFingerprint2647)
}

/** 26.47's account-sheet builders: `oim.O(Lagnt;)` and `ooo.a(Z)`. */
private val settingsRowFingerprint2647 = Fingerprint(
    returnType = "Lbrel;",
    parameters = listOf("Z"),
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_STATIC, definingClass = "Lbucr;", name = "bg"),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, definingClass = "Lbwzs;", name = "i", location = MatchAfterImmediately()),
    ),
    custom = { method, _ -> method.definingClass == "Looo;" },
)

private val modernSettingsRowFingerprint2647 = Fingerprint(
    returnType = "Lbrgh;",
    parameters = listOf("Lagnt;"),
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_STATIC, definingClass = "Lbucr;", name = "bg"),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, definingClass = "Lbwzs;", name = "i", location = MatchAfterImmediately()),
    ),
    custom = { method, _ -> method.definingClass == "Loim;" },
)

/** 26.49's account sheet: row holder `opj`, row `brnx` built by `brnv`, list `bxcc`. */
context(context: BytecodePatchContext)
private fun buildCustomization2649() {
    val rowHolder = context.mutableClassDefBy("Lopj;")
    val template = rowHolder.methods.single {
        it.name == "a" && it.returnType == "Lbrnx;" && it.parameterTypes.isEmpty()
    }
    val templateRefs = template.implementation!!.instructions.mapNotNull {
        (it as? ReferenceInstruction)?.reference?.toString()
    }
    listOf(
        "Lopj;->a:Loaf;",
        "Lfzs;->aO(Landroid/content/Context;I)Landroid/graphics/drawable/Drawable;",
        "Lbrnx;->a()Lbrnv;",
        "Lbrnv;->c(I)V", "Lbrnv;->d(Ljava/lang/String;)V", "Lbrnv;->f(I)V",
        "Lbrnv;->e(Landroid/view/View${'$'}OnClickListener;)V", "Lbrnv;->a()Lbrnx;",
    ).forEach { if (it !in templateRefs) throw PatchException("account sheet row builder no longer uses $it") }
    rowHolder.methods.add(
        ImmutableMethod(
            rowHolder.type, "uaCustomizationRow", emptyList(), "Lbrnx;",
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value, null, null, MutableMethodImplementation(6),
        ).toMutable().apply {
            addInstructions(
                0,
                """
                    iget-object v0, p0, Lopj;->a:Loaf;
                    const v1, 0x7f080b83
                    invoke-static { v0, v1 }, Lfzs;->aO(Landroid/content/Context;I)Landroid/graphics/drawable/Drawable;
                    move-result-object v1
                    invoke-static { }, Lbrnx;->a()Lbrnv;
                    move-result-object v3
                    invoke-static { }, Landroid/view/View;->generateViewId()I
                    move-result v4
                    invoke-virtual { v3, v4 }, Lbrnv;->c(I)V
                    iput-object v1, v3, Lbrnv;->a:Landroid/graphics/drawable/Drawable;
                    const-string v4, "$TITLE"
                    invoke-virtual { v3, v4 }, Lbrnv;->d(Ljava/lang/String;)V
                    const v4, 0x161a8
                    invoke-virtual { v3, v4 }, Lbrnv;->f(I)V
                    new-instance v2, $OPEN
                    invoke-direct { v2, v0 }, $OPEN-><init>(Landroid/content/Context;)V
                    invoke-virtual { v3, v2 }, Lbrnv;->e(Landroid/view/View${'$'}OnClickListener;)V
                    sget-object v4, Lbrnu;->b:Lbrnu;
                    iput-object v4, v3, Lbrnv;->d:Lbrnu;
                    invoke-virtual { v3 }, Lbrnv;->a()Lbrnx;
                    move-result-object v0
                    return-object v0
                """,
            )
        },
    )

    fun addAfterSettings2649(fp: Fingerprint) {
        val method = fp.method
        val instructions = method.implementation!!.instructions
        val build = fp.instructionMatches[0].index
        val add = fp.instructionMatches[2].index
        val listener = instructions.subList(0, build).lastOrNull {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { r ->
                r.definingClass == "Lopi;" && r.name == "<init>"
            } == true
        } as? Instruction35c ?: throw PatchException("Settings row listener not found in ${method.definingClass}")
        val holder = listener.registerD
        val row = (instructions[fp.instructionMatches[1].index] as OneRegisterInstruction).registerA
        val list = (instructions[add] as Instruction35c).registerC
        if (holder > 15 || row > 15) throw PatchException("Settings row registers out of move-object range: v$holder, v$row")
        method.addInstructionsAtLabel(
            add + 1,
            """
                move-object v$row, v$holder
                check-cast v$row, Lopj;
                invoke-virtual { v$row }, Lopj;->uaCustomizationRow()Lbrnx;
                move-result-object v$row
                invoke-virtual { v$list, v$row }, Lbxcc;->i(Ljava/lang/Object;)V
            """,
        )
    }
    addAfterSettings2649(modernSettingsRowFingerprint2649)
    addAfterSettings2649(settingsRowFingerprint2649)
}

/** 26.49's account-sheet builders: `ojk.Q(Laguj;)` and `opm.a(Z)`. */
private val settingsRowFingerprint2649 = Fingerprint(
    returnType = "Lbrgr;",
    parameters = listOf("Z"),
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_STATIC, definingClass = "Lbqxe;", name = "aG"),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, definingClass = "Lbxcc;", name = "i", location = MatchAfterImmediately()),
    ),
    custom = { method, _ -> method.definingClass == "Lopm;" },
)

private val modernSettingsRowFingerprint2649 = Fingerprint(
    returnType = "Lbrim;",
    parameters = listOf("Laguj;"),
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_STATIC, definingClass = "Lbqxe;", name = "aG"),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, definingClass = "Lbxcc;", name = "i", location = MatchAfterImmediately()),
    ),
    custom = { method, _ -> method.definingClass == "Lojk;" },
)
