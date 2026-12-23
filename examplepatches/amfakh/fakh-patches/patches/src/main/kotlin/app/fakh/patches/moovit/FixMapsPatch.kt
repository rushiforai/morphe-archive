/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.moovit

import app.fakh.patches.moovit.shared.Constants.COMPATIBILITY_MOOVIT
import app.fakh.patches.shared.checkHostActivities
import app.fakh.patches.shared.hostedScreensPatch
import app.fakh.patches.shared.offOnMount
import app.fakh.patches.shared.printingStart
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.decode
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.w3c.dom.Element

private const val MAP_TYPE = "Lcom/moovit/map/MapImplType;"
private const val TRIP_PLAN_ARGS = "Lcom/moovit/feature/tripplan/TripPlanArgs;"
private const val TRIP_PLANNER = "Lapp/fakh/extension/moovit/ClassicTripPlanner;"
private const val STREET_VIEW = "Lapp/fakh/extension/moovit/StreetView;"
private const val PAGE = "app.fakh.extension.moovit.FakhPatchesActivity"
private const val KEY_CHECK = "app.fakh.extension.moovit.KeyCheckActivity"
private const val PAGE_HOST = "com.braze.ui.activities.ContentCardsActivity"
private const val MAP_SETTINGS = "Lapp/fakh/extension/moovit/MapSettings;"
private const val LAT_LNG = "Lcom/google/android/gms/maps/model/LatLng;"
private const val PHOTON = "Lapp/fakh/extension/moovit/Photon;"
private const val TASK = "Lcom/google/android/gms/tasks/Task;"
private const val TASKS = "Lcom/google/android/gms/tasks/Tasks;"

private val applicationFingerprint = Fingerprint(
    definingClass = "Lcom/moovit/app/MoovitAppApplication;",
    name = "onCreate",
)

/** The side menu of the home screen, whose rows are in its layout. */
private val menuCreatedFingerprint = Fingerprint(
    definingClass = "Lcom/moovit/app/general/more/DrawerFragment;",
    name = "onViewCreated",
)

/** The one converter every entry to the Trip planner goes through, from the older screen's parameters to the new one's. */
private val tripPlanArgsFingerprint = Fingerprint(
    returnType = TRIP_PLAN_ARGS,
    parameters = listOf("Lcom/moovit/suggestedroutes/TripPlanParams;", "Landroid/content/Context;", "Z"),
    filters = listOf(methodCall(definingClass = TRIP_PLAN_ARGS, name = "<init>")),
)

private val tripPlanCreateFingerprint = Fingerprint(
    definingClass = "Lcom/moovit/feature/tripplan/TripPlanActivity;",
    name = "onCreate",
)

/** The screen the Street View photo on a route or a stop opens. Its state holds a marker with the position of the stop. */
private val streetViewCreateFingerprint = Fingerprint(
    definingClass = "Lcom/moovit/feature/streetview/ui/stopmap/StreetViewStopMapActivity;",
    name = "onCreate",
)

/**
 * `MapFragment` picks a map implementation, which the server's configuration sets to Google, and asks the factory
 * registry for it. Google rejects the app's API key when the APK is resigned, so the map stays blank.
 */
private val mapFactoryFingerprint = Fingerprint(
    definingClass = "Lcom/moovit/map/MapFragment;",
    filters = listOf(methodCall(parameters = listOf(MAP_TYPE))),
    custom = { method, _ -> method.name == "onCreate" },
)

/** The search provider that asks Places API (New). The app's own switch picks it over the one for the legacy API. */
private val placesProviderFingerprint = Fingerprint(
    name = "<init>",
    filters = listOf(string("google_place_autocomplete", StringComparisonType.EQUALS)),
)

/** Sends the API key with the requests to Google's web services, in a header or, from the constructor, in the address. */
private val googleRequestFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/net/HttpURLConnection;"),
    filters = listOf(string("X-Android-Cert"), string("X-Goog-Api-Key"), methodCall(name = "setRequestProperty")),
)

@Suppress("unused")
val fixMapsPatch = patch(
    name = "Fix maps",
    description = "Fixes the maps that stay blank in the patched app. Shows Moovit's own OpenStreetMap map, or Google Maps with your " +
        "own API key.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MOOVIT)
    category("Fix")
    availability(offOnMount)
    dependsOn(hostedScreensPatch)
    extendWith("extensions/extension.mpe")

    execute {
        document("AndroidManifest.xml").use { manifest ->
            manifest.checkHostActivities(PAGE_HOST)
            val activity = manifest.createElement("activity")
            activity.setAttribute("android:name", PAGE)
            activity.setAttribute("android:exported", "false")
            activity.setAttribute("android:screenOrientation", "portrait")
            activity.setAttribute("android:theme", "@style/MoovitTheme")
            manifest.getElementsByTagName("application").item(0).appendChild(activity)
            val check = manifest.createElement("activity")
            check.setAttribute("android:name", KEY_CHECK)
            check.setAttribute("android:exported", "false")
            check.setAttribute("android:process", ":maps_check")
            check.setAttribute("android:excludeFromRecents", "true")
            check.setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
            manifest.getElementsByTagName("application").item(0).appendChild(check)
        }
        decode("res/layout/drawer_fragment_menu.xml")
        document("res/layout/drawer_fragment_menu.xml").use { layout ->
            val items = layout.getElementsByTagName("com.moovit.design.view.list.ListItemView")
            val settings = (0 until items.length).map { items.item(it) as Element }
                .singleOrNull { it.getAttribute("android:id").endsWith("/menu_settings") }
                ?: throw PatchException("Moovit: Settings row not found in the menu")
            val row = settings.cloneNode(true) as Element
            row.removeAttribute("android:id")
            row.setAttribute("android:tag", "fakh_patches")
            row.setAttribute("android:icon", "@drawable/ic_poi_handyman_24_on_surface")
            // The gray that the icons of the rows around it are drawn in.
            row.setAttribute("app:iconTint", "#ff7a7c7f")
            row.setAttribute("app:title", "Fakh Patches")
            settings.parentNode.insertBefore(row, settings.nextSibling)
        }
        menuCreatedFingerprint.method.addInstructions(0, "invoke-static/range { p1 .. p1 }, $MAP_SETTINGS->attach(Landroid/view/View;)V")
        val started = applicationFingerprint.method
        started.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p0 .. p0 }, $MAP_SETTINGS->start(Landroid/content/Context;)Z
                move-result v0
                if-nez v0, :app
                return-void
            """,
            ExternalLabel("app", started.instructions.first()),
        )

        streetViewCreateFingerprint.method.addInstructions(0, "invoke-static { p0 }, $STREET_VIEW->await(Landroid/app/Activity;)V")
        val marker = printingStart("StreetViewStopMarker(stopId=").singleOrNull()
            ?: throw PatchException("Moovit: Street View stop marker not found")
        val constructor = mutableClassDefBy(marker).methods.single { it.name == "<init>" }
        val position = constructor.parameterTypes.indexOfFirst { it.toString() == LAT_LNG }
        if (position < 0 || constructor.parameterTypes.any { it.toString() == "J" || it.toString() == "D" }) {
            throw PatchException("Moovit: unexpected Street View stop marker constructor")
        }
        val register = "p${position + 1}"
        constructor.addInstructions(0, "invoke-static/range { $register .. $register }, $STREET_VIEW->open(Ljava/lang/Object;)V")

        tripPlanArgsFingerprint.method.addInstructions(0, "invoke-static { p0, p2 }, $TRIP_PLANNER->remember(Ljava/lang/Object;Z)V")
        val onCreate = tripPlanCreateFingerprint.method
        if (onCreate.instructions.first().opcode != Opcode.INVOKE_SUPER) {
            throw PatchException("Moovit: the Trip planner's onCreate does not start with super")
        }
        onCreate.addInstructionsWithLabels(
            1,
            """
                invoke-static { p0 }, $TRIP_PLANNER->open(Landroid/app/Activity;)Z
                move-result v0
                if-eqz v0, :stay
                return-void
            """,
            ExternalLabel("stay", onCreate.instructions.elementAt(1)),
        )

        // Search asks Google with the app's own key too, which is rejected the same way.
        val provider = placesProviderFingerprint.originalClassDef.type
        val callback = mutableClassDefBy("Lcom/moovit/search/DefaultSearchLocationCallback;")
        val addProviders = callback.methods.singleOrNull { it.indexOfNew(provider) >= 0 }
            ?: throw PatchException("Moovit: Google search provider setup not found")
        addProviders.turnOnSwitches(addProviders.indexOfNew(provider), 2)
        searchPhoton()

        val header = googleRequestFingerprint.instructionMatches.last()
        val call35c = header.instruction as FiveRegisterInstruction
        googleRequestFingerprint.method.addInstructions(
            header.index,
            """
                invoke-static { v${call35c.registerC}, v${call35c.registerE} }, $MAP_SETTINGS->placesKey(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;
                move-result-object v${call35c.registerE}
            """,
        )
        val request = googleRequestFingerprint.classDef.methods.single { it.name == "<init>" }
        val name = request.instructions.indexOfFirst {
            it.opcode == Opcode.CONST_STRING && ((it as ReferenceInstruction).reference as StringReference).string == "key"
        }
        val added = request.instructions.elementAtOrNull(name + 1) as? FiveRegisterInstruction
        if (name < 0 || added == null || request.parameterTypes[1].toString() != "Landroid/net/Uri;") {
            throw PatchException("Moovit: API key of the Google requests not found")
        }
        request.addInstructions(
            name,
            """
                invoke-static { p2, v${added.registerE} }, $MAP_SETTINGS->placesKey(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;
                move-result-object v${added.registerE}
            """,
        )

        val method = mapFactoryFingerprint.method
        val call = mapFactoryFingerprint.instructionMatches.first().index
        // The read of the chosen type right before the call gives the registers to overwrite it with.
        val read = method.instructions.take(call).lastOrNull {
            it.opcode == Opcode.IGET_OBJECT &&
                ((it as ReferenceInstruction).reference as FieldReference).type == MAP_TYPE
        } as? TwoRegisterInstruction ?: throw PatchException("Moovit: map type read not found")
        val field = (read as ReferenceInstruction).reference
        method.addInstructions(
            call,
            """
                invoke-static { v${read.registerA} }, $MAP_SETTINGS->mapType(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v${read.registerA}
                check-cast v${read.registerA}, $MAP_TYPE
                iput-object v${read.registerA}, v${read.registerB}, $field
            """,
        )
    }
}

/** The index of the instruction that creates a [type], or -1. */
private fun MutableMethod.indexOfNew(type: String) = instructions.indexOfFirst {
    it.opcode == Opcode.NEW_INSTANCE && (it as ReferenceInstruction).reference.toString() == type
}

/** Lets Photon answer in the Google search provider unless place suggestions come from Google. */
private fun searchPhoton() {
    val provider = placesProviderFingerprint.classDef
    // The provider keeps the search it inherits, so it gets an override that decides who answers.
    val search = mutableClassDefBy(provider.superclass!!).methods.singleOrNull {
        it.returnType == TASK && it.parameterTypes.size == 3 && it.parameterTypes[1].toString() == "Ljava/lang/String;"
    } ?: throw PatchException("Moovit: place search not found")
    val metro = provider.methods.single { it.name == "<init>" }.parameterTypes[1].toString()
    val metroField = provider.fields.singleOrNull { it.type == metro }
        ?: throw PatchException("Moovit: city of the place search not found")
    val answer = provider.methods.singleOrNull { it.parameterTypes.size == 4 }?.instructions
        ?.firstOrNull { it.opcode == Opcode.CHECK_CAST }?.let { (it as ReferenceInstruction).reference.toString() }
        ?: throw PatchException("Moovit: answer of the place search not found")
    val parameters = search.parameterTypes.map { it.toString() }
    provider.methods.add(
        ImmutableMethod(
            provider.type,
            search.name,
            parameters.map { ImmutableMethodParameter(it, null, null) },
            TASK,
            AccessFlags.PUBLIC.value,
            null,
            null,
            MutableMethodImplementation(7),
        ).toMutable().apply {
            addInstructions(
                0,
                """
                    invoke-static { }, $MAP_SETTINGS->places()Z
                    move-result v0
                    if-nez v0, :google
                    new-instance v0, $PHOTON
                    new-instance v1, $answer
                    invoke-direct { v1 }, $answer-><init>()V
                    iget-object v2, p0, $metroField
                    invoke-direct { v0, v1, p2, p3, v2 }, $PHOTON-><init>(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V
                    invoke-static { p1, v0 }, $TASKS->call(Ljava/util/concurrent/Executor;Ljava/util/concurrent/Callable;)$TASK
                    move-result-object v0
                    return-object v0
                    :google
                    invoke-super { p0, p1, p2, p3 }, ${provider.superclass}->${search.name}(${parameters.joinToString("")})$TASK
                    move-result-object v0
                    return-object v0
                """,
            )
        },
    )

    val details = provider.methods.singleOrNull { it.returnType == TASK && it.parameterTypes.size == 2 }
        ?: throw PatchException("Moovit: place details not found")
    details.addInstructionsWithLabels(
        0,
        """
            invoke-static { p2 }, $PHOTON->place(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v0
            if-eqz v0, :google
            invoke-static { v0 }, $TASKS->forResult(Ljava/lang/Object;)$TASK
            move-result-object v0
            return-object v0
        """,
        ExternalLabel("google", details.instructions.first()),
    )
}

/** Turns on the [count] configuration switches read before [end], which pick the search provider for Places API (New). */
private fun MutableMethod.turnOnSwitches(end: Int, count: Int) {
    val reads = instructions.take(end).withIndex().filter { it.value.opcode == Opcode.MOVE_RESULT }
    if (reads.size != count) throw PatchException("Moovit: expected $count search switches, found ${reads.size}")
    reads.reversed().forEach { (index, read) ->
        val register = (read as OneRegisterInstruction).registerA
        addInstructions(index + 1, "const/16 v$register, 0x1")
    }
}
