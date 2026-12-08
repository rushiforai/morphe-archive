package app.zaxor.patches.maps.car

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.shared.androidAutoHostVisibility
import org.w3c.dom.Element
import com.android.tools.smali.dexlib2.iface.ClassDef
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod

private const val ORIGINAL = "com.google.android.apps.gmm.car.GmmCarProjectionService"
private const val LEGACY_PROVIDER = "com.google.android.apps.gmm.car.projected.service.CarNavigationProviderService"
private const val ADAPTER = "patches.maps.gearslip.NativeCarService"
private const val ANDROID = "http://schemas.android.com/apk/res/android"

/** Open the existing native editor locally when CAL owns the requesting car window. */
internal fun bindMapsCarSearch(
    classBy: (String) -> ClassDef,
    mutableMethod: (String, String, List<String>, String) -> MutableMethod,
) {
    // 26.49: car Search controller `rlo.w(Lqiz;)V`, mode check `H()Z`, local-editor field `az:Lvdt;`.
    if (runCatching { classBy("Lrlo;").fields.count { it.name == "az" && it.type == "Lvdt;" } == 1 }.getOrDefault(false)) {
        bindMapsCarSearch2649(mutableMethod)
        return
    }
    // 26.47 keeps no View on the car Search controller: it carries the window Context
    // (`au:Lcwks` -> d:Object) and the local-editor branch is guarded by a boolean `G()`.
    if (runCatching { classBy("Lrjs;").fields.count { it.name == "az" && it.type == "Lxch;" } == 1 }.getOrDefault(false)) {
        bindMapsCarSearch2647(mutableMethod)
        return
    }
    check(classBy("Lrhe;").fields.count { it.name == "l" && it.type == "Landroid/view/ViewGroup;" } == 1) {
        "Maps' car Search window changed"
    }
    val original = classBy("Lrhe;").methods.single {
        it.name == "G" && it.parameterTypes.isEmpty() && it.returnType == "V"
    }
    val instructions = original.implementation!!.instructions.toList()
    check(original.implementation!!.registerCount >= 3) { "Maps' car Search has no scratch registers" }
    val mode = (instructions.first() as? ReferenceInstruction)?.reference as? MethodReference
    val gate = instructions[2] as? OffsetInstruction
    val positions = instructions.runningFold(0) { pc, instruction -> pc + instruction.codeUnits }
    val localIndex = gate?.let { positions.indexOf(positions[2] + it.codeOffset) } ?: -1
    check(mode?.definingClass == "Lrhe;" && mode.name == "C" && mode.parameterTypes.isEmpty() && mode.returnType == "Z" &&
        instructions[1].opcode == com.android.tools.smali.dexlib2.Opcode.MOVE_RESULT &&
        instructions[2].opcode == com.android.tools.smali.dexlib2.Opcode.IF_EQZ && localIndex in instructions.indices &&
        (instructions[localIndex] as? ReferenceInstruction)?.reference?.toString() == "Lrhe;->aB:Lsiy;" && instructions.drop(localIndex).any {
        val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
        ref?.name == "aM" && ref.returnType == "Luvs;"
    }) { "Maps' local Search editor branch changed" }
    val method = mutableMethod("Lrhe;", "G", emptyList(), "V")
    val body = method.implementation!!.instructions.toList()
    method.addInstructionsWithLabels(0, """
        iget-object v0, p0, Lrhe;->l:Landroid/view/ViewGroup;
        invoke-static/range {v0 .. v0}, Lpatches/maps/gearslip/NativeCarSearch;->target(Landroid/view/View;)I
        move-result v0
        if-eqz v0, :original_car_search
        const/4 v1, 0x1
        if-eq v0, v1, :native_local_search
        return-void
    """, ExternalLabel("original_car_search", body[0]), ExternalLabel("native_local_search", body[localIndex]))
}

/** 26.47's car Search entry: `rjs.v(Lqhg;)V`, mode check `G()Z`, local-editor branch on `az:Lxch;`. */
private fun bindMapsCarSearch2647(
    mutableMethod: (String, String, List<String>, String) -> MutableMethod,
) {
    val method = mutableMethod("Lrjs;", "v", listOf("Lqhg;"), "V")
    val body = method.implementation!!.instructions.toList()
    check(body.size > 3) { "Maps' car Search entry is too short" }
    val mode = (body[0] as? ReferenceInstruction)?.reference as? MethodReference
    check(mode?.definingClass == "Lrjs;" && mode.name == "G" && mode.parameterTypes.isEmpty() && mode.returnType == "Z") {
        "Maps' car Search mode check changed"
    }
    check(body[1].opcode == Opcode.MOVE_RESULT && body[2].opcode == Opcode.IF_EQZ) {
        "Maps' car Search mode branch changed"
    }
    val gate = body[2] as OffsetInstruction
    val positions = body.runningFold(0) { pc, instruction -> pc + instruction.codeUnits }
    val localIndex = positions.indexOf(positions[2] + gate.codeOffset)
    check(localIndex in body.indices) { "Maps' car Search has no local editor branch" }
    val localRead = (body[localIndex] as? ReferenceInstruction)?.reference as? FieldReference
    check(localRead?.definingClass == "Lrjs;" && localRead.name == "az" && localRead.type == "Lxch;") {
        "Maps' local Search editor branch changed"
    }
    check(method.implementation!!.registerCount >= 4) { "Maps' car Search has no scratch registers" }
    method.addInstructionsWithLabels(
        0,
        """
            move-object/from16 v0, p0
            iget-object v0, v0, Lrjs;->au:Lcwks;
            iget-object v0, v0, Lcwks;->d:Ljava/lang/Object;
            check-cast v0, Landroid/content/Context;
            invoke-static {v0}, Lpatches/maps/gearslip/NativeCarSearch;->targetForContext(Landroid/content/Context;)I
            move-result v0
            if-eqz v0, :original_car_search
            const/4 v1, 0x1
            if-eq v0, v1, :native_local_search
            return-void
        """,
        ExternalLabel("original_car_search", body[0]),
        ExternalLabel("native_local_search", body[localIndex]),
    )
}

/** 26.49's car Search entry: `rlo.w(Lqiz;)V`, mode check `H()Z`, local-editor branch on `az:Lvdt;`. */
private fun bindMapsCarSearch2649(
    mutableMethod: (String, String, List<String>, String) -> MutableMethod,
) {
    val method = mutableMethod("Lrlo;", "w", listOf("Lqiz;"), "V")
    val body = method.implementation!!.instructions.toList()
    check(body.size > 3) { "Maps' car Search entry is too short" }
    val mode = (body[0] as? ReferenceInstruction)?.reference as? MethodReference
    check(mode?.definingClass == "Lrlo;" && mode.name == "H" && mode.parameterTypes.isEmpty() && mode.returnType == "Z") {
        "Maps' car Search mode check changed"
    }
    check(body[1].opcode == Opcode.MOVE_RESULT && body[2].opcode == Opcode.IF_EQZ) {
        "Maps' car Search mode branch changed"
    }
    val gate = body[2] as OffsetInstruction
    val positions = body.runningFold(0) { pc, instruction -> pc + instruction.codeUnits }
    val localIndex = positions.indexOf(positions[2] + gate.codeOffset)
    check(localIndex in body.indices) { "Maps' car Search has no local editor branch" }
    val localRead = (body[localIndex] as? ReferenceInstruction)?.reference as? FieldReference
    check(localRead?.definingClass == "Lrlo;" && localRead.name == "az" && localRead.type == "Lvdt;") {
        "Maps' local Search editor branch changed"
    }
    check(method.implementation!!.registerCount >= 4) { "Maps' car Search has no scratch registers" }
    method.addInstructionsWithLabels(
        0,
        """
            move-object/from16 v0, p0
            iget-object v0, v0, Lrlo;->au:Lcwms;
            iget-object v0, v0, Lcwms;->d:Ljava/lang/Object;
            check-cast v0, Landroid/content/Context;
            invoke-static {v0}, Lpatches/maps/gearslip/NativeCarSearch;->targetForContext(Landroid/content/Context;)I
            move-result v0
            if-eqz v0, :original_car_search
            const/4 v1, 0x1
            if-eq v0, v1, :native_local_search
            return-void
        """,
        ExternalLabel("original_car_search", body[0]),
        ExternalLabel("native_local_search", body[localIndex]),
    )
}

/**
 * The resource ids, per Maps version, of the views the extension presses to start guidance on the
 * host's request. Their names are the extension's own list (`NativeRoutePreview.START_NAMES`).
 */
internal val MAPS_ROUTE_PREVIEW_START_IDS = linkedMapOf(
    "place_details_navigation_footer_action_button" to 0x7f0b0906,
    "place_details_navigation_footer_spinner_or_action_icon" to 0x7f0b0909,
)

/** 26.47: the same two views under the newer resource table. */
private val MAPS_ROUTE_PREVIEW_START_IDS_2647 = linkedMapOf(
    "place_details_navigation_footer_action_button" to 0x7f0b090a,
    "place_details_navigation_footer_spinner_or_action_icon" to 0x7f0b090d,
)

/** 26.49: the same two views under the 26.49 resource table. */
private val MAPS_ROUTE_PREVIEW_START_IDS_2649 = linkedMapOf(
    "place_details_navigation_footer_action_button" to 0x7f0b0911,
    "place_details_navigation_footer_spinner_or_action_icon" to 0x7f0b0914,
)

/**
 * Refuse a Maps whose car route preview no longer builds the Start views the extension presses: the
 * footer builder (`snl.a()` in 26.44, `tdd.a()` in 26.47, `tfp.a()` in 26.49) must be one method and must still use every
 * id above. A Start the extension cannot find at run time is silent; one the patch cannot find here
 * stops the patch.
 */
internal fun validateMapsRoutePreviewStart(
    classBy: (String) -> ClassDef,
    ids: Map<String, Int> = MAPS_ROUTE_PREVIEW_START_IDS,
) {
    val is2649 = runCatching {
        classBy("Ltfp;").methods.any {
            it.name == "a" && it.parameterTypes.isEmpty() && it.returnType == "Lbiaq;"
        }
    }.getOrDefault(false)
    val is2647 = !is2649 && runCatching {
        classBy("Ltdd;").methods.any {
            it.name == "a" && it.parameterTypes.isEmpty() && it.returnType == "Lbhwh;"
        }
    }.getOrDefault(false)
    val owner = when { is2649 -> "Ltfp;"; is2647 -> "Ltdd;"; else -> "Lsnl;" }
    val result = when { is2649 -> "Lbiaq;"; is2647 -> "Lbhwh;"; else -> "Lbhjq;" }
    val effective = when { is2649 -> MAPS_ROUTE_PREVIEW_START_IDS_2649; is2647 -> MAPS_ROUTE_PREVIEW_START_IDS_2647; else -> ids }
    check(effective.isNotEmpty()) { "Maps' car route preview Start control is not identified" }
    val builders = classBy(owner).methods.filter {
        it.name == "a" && it.parameterTypes.isEmpty() && it.returnType == result
    }
    check(builders.size == 1) { "Maps' car route preview footer builder changed" }
    val literals = (builders.single().implementation?.instructions ?: emptyList())
        .mapNotNull { (it as? NarrowLiteralInstruction)?.narrowLiteral }.toSet()
    for ((name, id) in effective) {
        check(id in literals) { "Maps' car route preview Start view changed: $name" }
    }
}

/** Keep unsupported private clients disconnected; never forge a retail-host grant. */
internal fun guardMapsPrivateCarToken(method: MutableMethod) {
    val is2649 = method.definingClass == "Lbfho;"
    val is2647 = method.definingClass == "Lbfcf;"
    val expectedOwner = when { is2649 -> "Lbfho;"; is2647 -> "Lbfcf;"; else -> "Lbeop;" }
    val fieldType = when { is2649 -> "Lbfja;"; is2647 -> "Lbfdr;"; else -> "Lbeqa;" }
    val checkOne = when { is2649 -> "Lbfjt;"; is2647 -> "Lbfej;"; else -> "Lbeqt;" }
    val checkTwo = when { is2649 -> "Lqbd;"; is2647 -> "Lqaa;"; else -> "Lpxt;" }
    check(method.definingClass == expectedOwner && method.name == "e" && method.parameterTypes.isEmpty() && method.returnType == "V")
    check(method.implementation!!.registerCount > 2) { "Maps' optional car token has no scratch registers" }
    method.addInstructionsWithLabels(0, """
        iget-object v0, p0, $expectedOwner->d:$fieldType
        instance-of v1, v0, $checkOne
        if-nez v1, :unsupported_private_car_token
        instance-of v1, v0, $checkTwo
        if-eqz v1, :original_car_token
        :unsupported_private_car_token
        return-void
    """, ExternalLabel("original_car_token", method.implementation!!.instructions.first()))
}

/** Check the concrete application path, not an unrelated generated interface. */
internal fun validateMapsGuidanceComponent(classBy: (String) -> ClassDef) {
    val chain2649 = listOf(
        "Lcom/google/android/apps/gmm/base/app/GoogleMapsApplication;",
        "Lnvn;", "Lncg;", "Lnvm;", "Lncd;", "Lncm;",
    )
    if (runCatching { chain2649.zipWithNext().all { (child, parent) -> classBy(child).superclass == parent } }.getOrDefault(false)) {
        chain2649.zipWithNext().forEach { (child, parent) ->
            check(classBy(child).superclass == parent) { "Maps' application component hierarchy changed: $child" }
        }
        check(classBy("Lnvm;").methods.count {
            it.name == "n" && it.parameterTypes.isEmpty() && it.returnType == "Lcrlq;"
        } == 1) { "Maps' cached application component accessor changed: Lnvm;->n" }
        check(classBy("Lcrlq;").methods.any {
            it.name == "ps" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/Object;"
        }) { "Maps' application component getter changed: Lcrlq;->ps" }
        check(classBy("Lnht;").fields.count { it.name == "bR" && it.type == "Lcrng;" } == 1) {
            "Maps' native guidance provider changed"
        }
        check("Lblzm;" in classBy("Lblzl;").interfaces) { "Maps' native guidance listener marker changed" }
        check(classBy("Lblzl;").methods.count {
            it.name == "pF" && it.parameterTypes.map(CharSequence::toString) == listOf("Lblzj;") && it.returnType == "V"
        } == 1) { "Maps' native guidance callback changed" }
        return
    }
    // 26.47 appends two links to the application chain, renames the cached component accessor
    // (n() now yields crin, whose object getter is pY) and moves the listener marker/callback to
    // blxy/blxx with qk(Lblxv;)V.
    val chain = listOf(
        "Lcom/google/android/apps/gmm/base/app/GoogleMapsApplication;",
        "Lnuq;", "Lnbh;", "Lnup;", "Lnbe;", "Lnbn;",
    )
    val is2647 = runCatching { chain.zipWithNext().all { (child, parent) -> classBy(child).superclass == parent } }
        .getOrDefault(false)
    if (is2647) {
        chain.zipWithNext().forEach { (child, parent) ->
            check(classBy(child).superclass == parent) { "Maps' application component hierarchy changed: $child" }
        }
        check(classBy("Lnup;").methods.count {
            it.name == "n" && it.parameterTypes.isEmpty() && it.returnType == "Lcrin;"
        } == 1) { "Maps' cached application component accessor changed: Lnup;->n" }
        check(classBy("Lcrin;").methods.any {
            it.name == "pY" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/Object;"
        }) { "Maps' application component getter changed: Lcrin;->pY" }
        check(classBy("Lngt;").fields.count { it.name == "bR" && it.type == "Lcrkc;" } == 1) {
            "Maps' native guidance provider changed"
        }
        check("Lblxy;" in classBy("Lblxx;").interfaces) { "Maps' native guidance listener marker changed" }
        check(classBy("Lblxx;").methods.count {
            it.name == "qk" && it.parameterTypes.map(CharSequence::toString) == listOf("Lblxv;") && it.returnType == "V"
        } == 1) { "Maps' native guidance callback changed" }
        return
    }
    val hierarchy = listOf(
        "Lcom/google/android/apps/gmm/base/app/GoogleMapsApplication;",
        "Lnsn;", "Lngb;", "Lnsm;",
    )
    hierarchy.zipWithNext().forEach { (child, parent) ->
        check(classBy(child).superclass == parent) { "Maps' application component hierarchy changed: $child" }
    }
    listOf(Triple("Lnsm;", "rS", "Ljava/lang/Object;"),
        Triple("Lnsn;", "n", "Lcqwl;"),
        Triple("Lcqwl;", "rS", "Ljava/lang/Object;")).forEach { (owner, name, result) ->
        check(classBy(owner).methods.count { it.name == name && it.parameterTypes.isEmpty() && it.returnType == result } == 1) {
            "Maps' cached application component accessor changed: $owner->$name"
        }
    }
    check(classBy("Lnjz;").fields.count { it.name == "bR" && it.type == "Lcqya;" } == 1) {
        "Maps' native guidance provider changed"
    }
    check("Lblrb;" in classBy("Lblra;").interfaces) { "Maps' native guidance listener marker changed" }
    check(classBy("Lblra;").methods.count {
        it.name == "se" && it.parameterTypes.map(CharSequence::toString) == listOf("Lblqy;") && it.returnType == "V"
    } == 1) { "Maps' native guidance callback changed" }
}

internal fun validateMapsNavigationProvider(classBy: (String) -> ClassDef) {
    // 26.49 uses Ltvd; -> Llre; (Binder Llra;, messages Llrd/Llrb/Llqz);
    // 26.47 uses Ltsl; -> Llqe; (Binder Llqa;, messages Llqd/Llqb/Llpz); 26.44 uses Ltsf; -> Llvt;.
    val is2649 = runCatching { classBy("Ltvd;").superclass == "Llre;" }.getOrDefault(false)
    val is2647 = !is2649 && runCatching { classBy("Ltsl;").superclass == "Llqe;" }.getOrDefault(false)
    val providerParent = when { is2649 -> "Ltvd;"; is2647 -> "Ltsl;"; else -> "Ltsf;" }
    val serviceBase = when { is2649 -> "Llre;"; is2647 -> "Llqe;"; else -> "Llvt;" }
    val binderType = when { is2649 -> "Llra;"; is2647 -> "Llqa;"; else -> "Llvp;" }
    val messageTypes = when {
        is2649 -> listOf("Llrd;", "Llrb;", "Llqz;")
        is2647 -> listOf("Llqd;", "Llqb;", "Llpz;")
        else -> listOf("Llvs;", "Llvq;", "Llvo;")
    }
    listOf("Lcom/google/android/apps/gmm/car/projected/service/CarNavigationProviderService;", providerParent, serviceBase)
        .zipWithNext().forEach { (child, parent) ->
        check(classBy(child).superclass == parent) { "Maps' native navigation service hierarchy changed: $child" }
    }
    check(classBy(serviceBase).fields.count { it.name == "b" && it.type == binderType } == 1) {
        "Maps' native navigation Binder changed"
    }
    check(classBy(binderType).methods.count {
        (it.name == "y" || it.name == "z") && it.parameterTypes.map(CharSequence::toString) == listOf("I", "Landroid/os/Parcel;", "Landroid/os/Parcel;") && it.returnType == "Z"
    } == 1) { "Maps' native navigation dispatch changed" }
    for (type in messageTypes) {
        for (name in listOf("c", "e")) {
            check(classBy(type).methods.count {
                it.name == name && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/os/Bundle;") && it.returnType == "V"
            } == 1) { "Maps' native navigation message changed: $type->$name" }
        }
    }
}

private val nativeNavigationResources = resourcePatch {
    execute {
        var descriptor: String? = null
        document("AndroidManifest.xml").use { doc ->
            val root = doc.documentElement
            val application = doc.getElementsByTagName("application").item(0) as Element
            fun elements(tag: String): List<Element> = doc.getElementsByTagName(tag).let { nodes ->
                (0 until nodes.length).map { nodes.item(it) as Element }
            }
            val original = elements("service").singleOrNull { it.getAttributeNS(ANDROID, "name") == ORIGINAL }
                ?: throw PatchException("Maps' original Android Auto service changed")
            val provider = elements("service").singleOrNull { it.getAttributeNS(ANDROID, "name") == LEGACY_PROVIDER }
                ?: throw PatchException("Maps' internal navigation provider changed")
            // The CAL adapter is the external navigation provider. The old Google-private
            // provider must remain available to Maps' own renderer, but external discovery
            // triggers a CAR_SPEED permission preflight that a re-signed client cannot satisfy.
            provider.setAttributeNS(ANDROID, "android:exported", "false")
            val providerFilters = provider.getElementsByTagName("intent-filter").let { nodes ->
                (0 until nodes.length).map { nodes.item(it) as Element }
            }
            for (filter in providerFilters) {
                val categories = filter.getElementsByTagName("category")
                if ((0 until categories.length).any {
                    (categories.item(it) as Element).getAttributeNS(ANDROID, "name") == "com.google.android.car.category.NAVIGATION_PROVIDER"
                }) provider.removeChild(filter)
            }
            if (elements("service").any { it.getAttributeNS(ANDROID, "name") == ADAPTER })
                throw PatchException("Native Maps navigation is already applied")
            val carDescriptor = elements("meta-data").singleOrNull {
                it.parentNode == application && it.getAttributeNS(ANDROID, "name") == "com.google.android.gms.car.application"
            } ?: throw PatchException("Maps' automotive descriptor changed")
            descriptor = carDescriptor.getAttributeNS(ANDROID, "resource").takeIf { it.startsWith("@xml/") }
                ?.removePrefix("@xml/") ?: throw PatchException("Maps' automotive descriptor is not an XML resource")

            // Same process as the original projection controller: the private native connection
            // stays inside the patched Maps UID and never binds stock Maps as a fallback.
            application.appendChild(doc.createElement("service").apply {
                setAttributeNS(ANDROID, "android:name", ADAPTER)
                setAttributeNS(ANDROID, "android:exported", "true")
                setAttributeNS(ANDROID, "android:foregroundServiceType", "location")
                original.getAttributeNS(ANDROID, "process").takeIf(String::isNotEmpty)?.let {
                    setAttributeNS(ANDROID, "android:process", it)
                }
                appendChild(doc.createElement("intent-filter").apply {
                    appendChild(doc.createElement("action").apply { setAttributeNS(ANDROID, "android:name", "androidx.car.app.CarAppService") })
                    appendChild(doc.createElement("category").apply { setAttributeNS(ANDROID, "android:name", "androidx.car.app.category.NAVIGATION") })
                })
                appendChild(doc.createElement("intent-filter").apply {
                    appendChild(doc.createElement("action").apply { setAttributeNS(ANDROID, "android:name", "androidx.car.app.action.NAVIGATE") })
                    appendChild(doc.createElement("category").apply { setAttributeNS(ANDROID, "android:name", "android.intent.category.DEFAULT") })
                    appendChild(doc.createElement("data").apply { setAttributeNS(ANDROID, "android:scheme", "geo") })
                })
            })
            for (permission in listOf("androidx.car.app.NAVIGATION_TEMPLATES", "androidx.car.app.ACCESS_SURFACE")) {
                if (elements("uses-permission").none { it.getAttributeNS(ANDROID, "name") == permission })
                    root.appendChild(doc.createElement("uses-permission").apply { setAttributeNS(ANDROID, "android:name", permission) })
            }
            if (elements("meta-data").none { it.parentNode == application && it.getAttributeNS(ANDROID, "name") == "androidx.car.app.minCarApiLevel" })
                application.appendChild(doc.createElement("meta-data").apply {
                    setAttributeNS(ANDROID, "android:name", "androidx.car.app.minCarApiLevel")
                    setAttributeNS(ANDROID, "android:value", "5")
                })
            val queries = elements("queries").firstOrNull() ?: doc.createElement("queries").also(root::appendChild)
            for (host in listOf("app.seb3thehacker.gearslip", "app.seb3thehacker.gearslip.dev", "app.johninnl.drivedeck", "app.johninnl.drivedeck.dev", "com.google.android.projection.gearhead")) {
                if (elements("package").none { it.parentNode == queries && it.getAttributeNS(ANDROID, "name") == host })
                    queries.appendChild(doc.createElement("package").apply { setAttributeNS(ANDROID, "android:name", host) })
            }
        }
        // Preserve the original descriptor's capabilities and add its one real navigation
        // adapter. Gearslip's navigation precedence suppresses incidental messages/media tiles.
        document("res/xml/${descriptor!!}.xml").use { doc ->
            val uses = doc.getElementsByTagName("uses")
            if ((0 until uses.length).none { (uses.item(it) as Element).getAttribute("name") == "template" })
                doc.documentElement.appendChild(doc.createElement("uses").apply { setAttribute("name", "template") })
        }
    }
}

@Suppress("unused")
val nativeCarNavigationPatch = bytecodePatch(
    name = "Native navigation for any Android Auto host",
    description = "Shows Maps' own car interface, as in Google's Android Auto, on any Android Auto compatible host: " +
        "Google's Android Auto and community hosts such as DriveDeck, Gearslip, MyCar, Flywheel, BetterAuto, AndroidAuto and AARE. " +
        "Maps draws its map, turn and ETA cards, buttons, search, settings and route panels itself; the host shows the screen, " +
        "passes touches through and supplies its keyboard for typing.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(nativeNavigationResources, androidAutoHostVisibility)
    extendWith("extensions/maps-car.mpe")
    execute {
        fun requireMethod(type: String, name: String, parameters: List<String>, returns: String) {
            if (classDefBy(type).methods.none {
                it.name == name && it.returnType == returns && it.parameterTypes.map(CharSequence::toString) == parameters
            }) throw PatchException("Maps' native car ABI changed: $type->$name")
        }
        fun requireField(type: String, name: String, fieldType: String) {
            if (classDefBy(type).fields.none { it.name == name && it.type == fieldType })
                throw PatchException("Maps' native car field changed: $type->$name")
        }
        // These six SDK policy lookups are the complete resource cohort used by
        // the native facade. Own them locally instead of resolving foreign AA
        // resources (or adding unrelated resource-table entries to Maps).
        // 26.47 relocated the car SDK resource cohort: lps/lpt keep their "d"
        // policy name, the lookups moved to kyp.y/kyp.z and the SDK context
        // wrapper became qqt with the decor factory lpr.
        val is2649 = runCatching {
            classDefBy("Llqs;").fields.any { it.name == "d" && it.type == "Ljava/lang/String;" } &&
                classDefBy("Ljvf;").methods.any { it.name == "j" && it.returnType == "I" }
        }.getOrDefault(false)
        val is2647 = !is2649 && runCatching {
            classDefBy("Llps;").fields.any { it.name == "d" && it.type == "Ljava/lang/String;" } &&
                classDefBy("Lkyp;").methods.any { it.name == "y" && it.returnType == "I" }
        }.getOrDefault(false)
        val carFlagEnum = when { is2649 -> "Llqs;"; is2647 -> "Llps;"; else -> "Llvh;" }
        val carDimensionEnum = when { is2649 -> "Llqt;"; is2647 -> "Llpt;"; else -> "Llvi;" }
        val carResources = when { is2649 -> "Ljvf;"; is2647 -> "Lkyp;"; else -> "Ljbz;" }
        val dimensionName = when { is2649 -> "j"; is2647 -> "y"; else -> "b" }
        val flagName = when { is2649 -> "k"; is2647 -> "z"; else -> "c" }
        requireField(carFlagEnum,"d","Ljava/lang/String;")
        requireField(carDimensionEnum,"d","Ljava/lang/String;")
        requireMethod(carResources,dimensionName,listOf(carDimensionEnum,"Landroid/content/Context;","Landroid/content/res/Resources;"),"I")
        requireMethod(carResources,flagName,listOf(carFlagEnum,"Landroid/content/Context;","Landroid/content/res/Resources;"),"Z")
        val dimension=mutableClassDefBy(carResources).methods.single{it.name==dimensionName&&it.parameterTypes.map(CharSequence::toString)==listOf(carDimensionEnum,"Landroid/content/Context;","Landroid/content/res/Resources;")}
        val flag=mutableClassDefBy(carResources).methods.single{it.name==flagName&&it.parameterTypes.map(CharSequence::toString)==listOf(carFlagEnum,"Landroid/content/Context;","Landroid/content/res/Resources;")}
        if(dimension.implementation!!.registerCount<=3||flag.implementation!!.registerCount<=3)
            throw PatchException("Maps' car SDK lookups have no scratch register")
        dimension.addInstructions(0,"""
            iget-object v0, p0, $carDimensionEnum->d:Ljava/lang/String;
            invoke-static {p1, v0}, Lpatches/maps/gearslip/LocalCarUiResources;->dimension(Landroid/content/Context;Ljava/lang/String;)I
            move-result v0
            return v0
        """)
        flag.addInstructions(0,"""
            iget-object v0, p0, $carFlagEnum->d:Ljava/lang/String;
            invoke-static {v0}, Lpatches/maps/gearslip/LocalCarUiResources;->flag(Ljava/lang/String;)Z
            move-result v0
            return v0
        """)
        // Only the native car SDK context constructor is changed; other merged nnd
        // constructors and every unrelated package-context lookup remain untouched.
        val sdkContextType = when { is2649 -> "Lmil;"; is2647 -> "Lqqt;"; else -> "Lnnu;" }
        val decorFactoryType = when { is2649 -> "Llqr;"; is2647 -> "Llpr;"; else -> "Llvg;" }
        requireMethod(sdkContextType, "<init>", listOf("Landroid/content/Context;"), "V")
        requireField(sdkContextType, "a", "Ljava/lang/Object;")
        requireField(sdkContextType, "b", "Ljava/lang/Object;")
        val sdkContext=mutableClassDefBy(sdkContextType).methods.single{
            it.name=="<init>"&&it.parameterTypes.map(CharSequence::toString)==listOf("Landroid/content/Context;")
        }
        sdkContext.addInstructions(1,"""
            iput-object p1, p0, $sdkContextType->a:Ljava/lang/Object;
            iput-object p1, p0, $sdkContextType->b:Ljava/lang/Object;
            return-void
        """)
        val decorFactory=mutableClassDefBy(decorFactoryType).methods.single{
            it.name=="<init>"&&it.parameterTypes.map(CharSequence::toString)==listOf(sdkContextType,"[Ljava/lang/Object;")
        }
        val entryConstants=decorFactory.implementation!!.instructions.withIndex().filter{
            (((it.value as? ReferenceInstruction)?.reference) as? StringReference)?.string=="com.google.android.gearhead.appdecor.CarUiEntry"
        }
        if(entryConstants.size!=1)throw PatchException("Maps' car decor factory changed")
        val entry=entryConstants.single()
        decorFactory.replaceInstruction(entry.index,"const-string v${(entry.value as OneRegisterInstruction).registerA}, \"patches.maps.gearslip.LocalCarUiEntry\"")
        // Google's demand-space microphone belongs to its private host. Do not
        // display an action which a repackaged public CAL client cannot execute.
        // Native typed search and its genuine editor remain available.
        val microphoneActionType = when { is2649 -> "Ltsy;"; is2647 -> "Ltqh;"; else -> "Ltqb;" }
        requireMethod(microphoneActionType,"s",emptyList(),"Z")
        mutableClassDefBy(microphoneActionType).methods.single{it.name=="s"&&it.parameterTypes.isEmpty()&&it.returnType=="Z"}
            .addInstructions(0,"const/4 v0, 0x0\nreturn v0")
        requireMethod("L$ORIGINAL;".replace('.', '/'), "b", emptyList(), "Ljava/lang/Class;")
        val binderRefType = when { is2649 -> "Lbfib;"; is2647 -> "Lbfcs;"; else -> "Lbepc;" }
        val controllerType = when { is2649 -> "Lbflq;"; is2647 -> "Lbfgi;"; else -> "Lbesr;" }
        val intentOwnerType = when { is2649 -> "Lbfgn;"; is2647 -> "Lbfbe;"; else -> "Lbeno;" }
        val hostWindowType = when { is2649 -> "Lbfmf;"; is2647 -> "Lbfgx;"; else -> "Lbetg;" }
        requireField(binderRefType, "a", "Ljava/lang/ref/WeakReference;")
        requireField(controllerType, "H", "I")
        requireField(controllerType, "J", intentOwnerType)
        requireMethod(intentOwnerType, "C", listOf("Landroid/content/Intent;"), "V")
        requireField(controllerType, "k", hostWindowType)
        requireField(controllerType, "C", "Lcom/google/android/gms/car/DrawingSpec;")
        requireField(controllerType, "o", "Landroid/content/res/Configuration;")
        requireField(controllerType, "n", "Landroid/os/Bundle;")
        requireField(controllerType, "v", "Landroid/graphics/Rect;")
        // 26.47+ replaced the display surface model: `besz`'s a..d:Object + two [I getters + Surface
        // accessors have no counterpart, and `bete`'s holder moved with it. These are only sanity
        // checks (no edit touches them), so they are skipped on the newer builds.
        if (!is2647 && !is2649) {
            requireMethod("Lbete;", "A", listOf("Landroid/graphics/Rect;"), "V")
            requireField("Lbete;", "j", "Lbesz;")
            requireMethod("Lbesz;", "f", listOf("Landroid/view/Surface;"), "V")
            requireField("Lbesz;", "b", "Ljava/lang/Object;")
        }
        validateMapsGuidanceComponent { classDefBy(it) }
        validateMapsRoutePreviewStart({ classDefBy(it) })
        bindMapsCarSearch({ classDefBy(it) }) { owner, name, parameters, result ->
            mutableClassDefBy(owner).methods.single { it.name == name && it.parameterTypes.map(CharSequence::toString) == parameters && it.returnType == result }
        }
        bindMapsNativeContent({ classDefBy(it) }) { owner, name, parameters, result ->
            mutableClassDefBy(owner).methods.single { it.name == name && it.parameterTypes.map(CharSequence::toString) == parameters && it.returnType == result }
        }
        val guidanceSrc = when { is2649 -> "Lbmad;"; is2647 -> "Lblyp;"; else -> "Lblrr;" }
        val guidanceMarker = when { is2649 -> "Lblzm;"; is2647 -> "Lblxy;"; else -> "Lblrb;" }
        val guidanceSnap = when { is2649 -> "Lblzj;"; is2647 -> "Lblxv;"; else -> "Lblqy;" }
        val guidanceMode = when { is2649 -> "Lblzq;"; is2647 -> "Lblyc;"; else -> "Lblrf;" }
        val guidanceRoute = when { is2649 -> "Lblzz;"; is2647 -> "Lblyl;"; else -> "Lblrn;" }
        val guidanceModel = when { is2649 -> "Lbmpj;"; is2647 -> "Lbmnu;"; else -> "Lbmgp;" }
        val guidanceProgress = when { is2649 -> "Lbmdm;"; is2647 -> "Lbmca;"; else -> "Lblvb;" }
        val stepType = when { is2649 -> "Lyja;"; is2647 -> "Lyga;"; else -> "Lycx;" }
        val pathType = when { is2649 -> "Lyij;"; is2647 -> "Lyfm;"; else -> "Lycj;" }
        val unitEnum = when { is2649 -> "Lcjnr;"; is2647 -> "Lcjkl;"; else -> "Lcizm;" }
        val appComp = when { is2649 -> "Lnht;"; is2647 -> "Lngt;"; else -> "Lnjz;" }
        val providerSlotType = when { is2649 -> "Lcrng;"; is2647 -> "Lcrkc;"; else -> "Lcqya;" }
        val distUtil = when { is2649 -> "Laxpm;"; is2647 -> "Laxju;"; else -> "Lawxs;" }
        val maneuverEnum = when { is2649 -> "Lccbp;"; is2647 -> "Lcbza;"; else -> "Lcboo;" }
        val sideEnum = when { is2649 -> "Lcjru;"; is2647 -> "Lcjoo;"; else -> "Lcjdp;" }
        val turnEnum = when { is2649 -> "Lcjrv;"; is2647 -> "Lcjop;"; else -> "Lcjdq;" }
        val driveSideEnum = when { is2649 -> "Lcjpp;"; is2647 -> "Lcjmi;"; else -> "Lcjbk;" }
        val laneType = when { is2649 -> "Lyhw;"; is2647 -> "Lyfa;"; else -> "Lybw;" }
        val laneDirType = when { is2649 -> "Lyhx;"; is2647 -> "Lyfb;"; else -> "Lybx;" }
        val laneShapeEnum = when { is2649 -> "Lcjpd;"; is2647 -> "Lcjlw;"; else -> "Lcjax;" }

        requireMethod(guidanceSrc,"a",listOf(guidanceMarker,"Ljava/util/concurrent/Executor;"),"V")
        requireMethod(guidanceSrc,"c",listOf(guidanceMarker),"V")
        requireField(guidanceSrc,"b",guidanceSnap)
        requireField(guidanceSnap,"c",guidanceMode)
        requireField(guidanceSnap,"b",guidanceRoute)
        requireField(guidanceRoute,"a",guidanceModel)
        requireMethod(guidanceModel,"e",emptyList(),guidanceProgress)
        requireField(guidanceProgress,"d",stepType)
        requireField(guidanceProgress,"i","I")
        requireField(guidanceProgress,"j","I")
        requireField(guidanceProgress,"m","I")
        requireField(guidanceProgress,"n","I")
        requireField(guidanceProgress,"b",pathType)
        requireField(pathType,"N",unitEnum)
        requireField(appComp,"hN",providerSlotType)
        requireMethod(distUtil,"c",listOf(unitEnum),unitEnum)
        requireMethod(guidanceProgress,"c",emptyList(),"I")
        requireMethod(guidanceProgress,"d",emptyList(),"I")
        requireField(stepType,"q","Landroid/text/Spanned;")
        requireField(stepType,"t","Ljava/lang/CharSequence;")
        requireField(stepType,"c",maneuverEnum)
        requireField(stepType,"d",sideEnum)
        requireField(stepType,"e",turnEnum)
        requireField(stepType,"I",driveSideEnum)
        requireField(stepType,"f","I")
        requireField(stepType,"g","I")
        requireField(stepType,"S",stepType)
        requireField(stepType,"F","Ljava/util/List;")
        requireField(laneType,"a","Ljava/util/List;")
        requireField(laneType,"b","I")
        requireField(laneDirType,"a",laneShapeEnum)
        requireField(laneDirType,"b","Z")
        mapOf(
            maneuverEnum to setOf("MANEUVER_UNKNOWN","DEPART","NAME_CHANGE","STRAIGHT","LANE_CHANGE","TURN","COUNTED_TURN","UTURN","ON_RAMP","OFF_RAMP","FORK","MERGE","FERRY","FERRY_TRAIN","ROUNDABOUT_ENTER","ROUNDABOUT_EXIT","ROUNDABOUT_ENTER_AND_EXIT","DESTINATION"),
            sideEnum to setOf("SIDE_LEFT","SIDE_RIGHT","SIDE_UNSPECIFIED"),
            turnEnum to setOf("TURN_UNKNOWN","TURN_SLIGHT","TURN_NORMAL","TURN_SHARP","TURN_KEEP","TURN_UTURN","TURN_STRAIGHT","TURN_MERGE","TURN_FORK"),
            driveSideEnum to setOf("NONE","LEFT","RIGHT"),
            laneShapeEnum to setOf("STRAIGHT","SLIGHT","NORMAL","SHARP","U_TURN","MERGE"),
            unitEnum to setOf("KILOMETERS","MILES","MILES_YARDS","REGIONAL"),
        ).forEach { (owner,names) ->
            val initializer=classDefBy(owner).methods.single { it.name == "<clinit>" }
            val literals=initializer.implementation!!.instructions.mapNotNull {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
            }.toSet()
            check(literals.containsAll(names)) { "Maps' native routing enum changed: $owner" }
        }
        requireMethod("Lcom/google/android/libraries/geo/navcore/service/base/NavigationService;","onStartCommand",listOf("Landroid/content/Intent;","I","I"),"I")
        // The public session forwards the original same-UID provider protocol; it
        // does not retain its service after disconnect or override restore policy.
        val nativeProvider = "L${LEGACY_PROVIDER.replace('.', '/')};"
        val providerMsg = when { is2649 -> "Llqz;"; is2647 -> "Llpz;"; else -> "Llvo;" }
        requireMethod(nativeProvider, "onBind", listOf("Landroid/content/Intent;"), "Landroid/os/IBinder;")
        requireMethod(nativeProvider, "d", listOf(providerMsg), "V")
        requireMethod(nativeProvider, "e", emptyList(), "V")
        validateMapsNavigationProvider { classDefBy(it) }
        // Native projected-session start otherwise installs a Google-private
        // focus client whose disconnected pxd.c() rejects every route request.
        // CAL already owns navigation through INavigationHost. Keep Maps' normal
        // phone-focus fallback (the existing p(null) path) for that session only;
        // do not fabricate a private focus grant or change native route results.
        val focusOwner = when { is2649 -> "Lsdt;"; is2647 -> "Lsbe;"; else -> "Lryt;" }
        val focusParam = when { is2649 -> "Lqbk;"; is2647 -> "Lqah;"; else -> "Lpya;" }
        requireMethod(focusOwner, "p", listOf(focusParam), "V")
        val privateFocus = mutableClassDefBy(focusOwner).methods.single {
            it.name == "p" && it.parameterTypes.map(CharSequence::toString) == listOf(focusParam)
        }
        if (privateFocus.implementation!!.registerCount <= 2)
            throw PatchException("Maps' private focus registration has no scratch register")
        privateFocus.addInstructionsWithLabels(0, """
            invoke-static {}, Lpatches/maps/gearslip/NativeCarNavigationSession;->usesPublicHost()Z
            move-result v0
            if-eqz v0, :original_private_focus
            const/16 p1, 0x0
        """, ExternalLabel("original_private_focus", privateFocus.implementation!!.instructions.first()))
        val configApplier = when { is2649 -> "Llqd;"; is2647 -> "Llpd;"; else -> "Llus;" }
        requireMethod(controllerType, "v", emptyList(), "V")
        requireMethod(controllerType, "t", listOf("Landroid/content/res/Resources;"), "V")
        requireMethod(configApplier, "b", listOf("Landroid/content/res/Configuration;"), "V")
        requireMethod(controllerType, "o", listOf("Lcom/google/android/gms/car/display/CarRegionId;", "Lcom/google/android/gms/car/DrawingSpec;", "Landroid/content/Intent;", "Landroid/content/res/Configuration;", "Landroid/os/Bundle;"), "V")
        requireMethod(controllerType, "m", listOf("I", "Z"), "V")
        requireMethod(controllerType, "k", emptyList(), "V")
        requireMethod("Lcom/google/android/gms/car/DrawingSpec;", "<init>", listOf("I", "I", "I", "Landroid/view/Surface;", "Landroid/graphics/Rect;", "I", "I", "Landroid/os/Bundle;"), "V")

        // A re-signed Maps cannot use Google's private vehicle/sensor/message channel.
        // Its global CarConnectionHandler otherwise throws an uncaught SecurityException
        // while genuine AA is connected. Keep only that optional token disconnected;
        // the adapter's own native presentation uses a separate beld connection.
        val carTokenOwner = when { is2649 -> "Lbfho;"; is2647 -> "Lbfcf;"; else -> "Lbeop;" }
        val carTokenField = when { is2649 -> "Lbfja;"; is2647 -> "Lbfdr;"; else -> "Lbeqa;" }
        val carTokenSub = when { is2649 -> "Lbfjt;"; is2647 -> "Lbfej;"; else -> "Lbeqt;" }
        val carTokenSubField = when { is2649 -> "Lbfju;"; is2647 -> "Lbfek;"; else -> "Lbequ;" }
        val carTokenHolder = when { is2649 -> "Lqbe;"; is2647 -> "Lqab;"; else -> "Lpxu;" }
        val carTokenClient = when { is2649 -> "Lqbd;"; is2647 -> "Lqaa;"; else -> "Lpxt;" }
        requireField(carTokenOwner, "d", carTokenField)
        requireField(carTokenSub, "a", carTokenSubField)
        requireField(carTokenHolder, "c", carTokenOwner)
        requireMethod(carTokenClient, "<init>", listOf(carTokenHolder), "V")
        requireMethod(carTokenClient, "b", emptyList(), "V")
        requireMethod(carTokenOwner, "e", emptyList(), "V")
        val connect = mutableClassDefBy(carTokenOwner).methods.single {
            it.name == "e" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }
        guardMapsPrivateCarToken(connect)

        // Native CAL navigation uses the phone's location. Vehicle speed is optional and
        // remains truthfully unavailable when not granted; it must not block GPS routing
        // or send a re-signed client into an impossible CAR_SPEED permission request.
        val permOwner = when { is2649 -> "Ltui;"; is2647 -> "Ltrr;"; else -> "Ltrl;" }
        requireField(permOwner, "a", "Z")
        requireField(permOwner, "b", "Z")
        requireMethod(permOwner, "a", emptyList(), "Z")
        val permissions = mutableClassDefBy(permOwner).methods.single {
            it.name == "a" && it.parameterTypes.isEmpty() && it.returnType == "Z"
        }
        if (permissions.implementation!!.registerCount <= 1) throw PatchException("Maps' car permission preflight has no scratch register")
        permissions.addInstructions(0, """
            iget-boolean v0, p0, $permOwner->a:Z
            return v0
        """)
    }
}
