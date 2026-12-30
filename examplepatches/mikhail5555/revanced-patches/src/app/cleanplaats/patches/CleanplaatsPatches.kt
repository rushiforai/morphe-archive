package app.cleanplaats.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.addMethod
import app.morphe.patcher.patch.document
import org.w3c.dom.Element
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private val COMPATIBILITY_MARKTPLAATS = Compatibility(
    name = "Marktplaats",
    packageName = "nl.marktplaats.android",
    targets = listOf(AppTarget(version = "16.23.0")),
)

private const val FILTER = "Lapp/cleanplaats/extension/ListingFilter;"
private const val SEARCH = "Lcom/horizon/android/feature/search/search"
private const val LRP_ACTIVITY = "$SEARCH/LrpActivity;"
/**
 * SHA-1 of the certificate that Marktplaats signs its app with. The SHA-256 of the same certificate is in
 * https://www.marktplaats.nl/.well-known/assetlinks.json
 */
private const val ORIGINAL_CERTIFICATE_SHA1 = "E650094B1BCB91997173C1261FD0136AB7592984"
private const val PAGE_LOADER = "Lapp/cleanplaats/extension/PageLoader;"
private const val DATA_MODEL = "Lcom/horizon/android/core/datamodel"

/** Receives each page of search results from the server. */
private object SearchApiFingerprint : Fingerprint(
    definingClass = "$SEARCH/api/b;",
    strings = listOf("LrpBffApi.flexibleSearch(responseBody received - "),
)

/** Receives each page of the homepage feeds ("Voor jou", "In je buurt"). */
private object FeedPageFingerprint : Fingerprint(
    definingClass = "Lcom/horizon/android/feature/feeds/homepage/data/repository/feeds/a;",
    strings = listOf("First page should not be empty "),
)

/** Shows a page of search results. */
private object ShowResultsFingerprint : Fingerprint(
    definingClass = LRP_ACTIVITY,
    name = "o0",
    returnType = "V",
    parameters = listOf("L"),
)

/** Decides whether the "no results" text is shown. */
private object ShowNoResultsFingerprint : Fingerprint(
    definingClass = LRP_ACTIVITY,
    name = "v0",
    returnType = "Z",
    parameters = listOf("L"),
)

/** Starts a new search or loads the next page. */
private object LrpActionFingerprint : Fingerprint(
    definingClass = "$SEARCH/c;",
    name = "q",
    returnType = "V",
    parameters = listOf("Lxtj;"),
)

/** Turns a saved search from the server into search parameters. */
private object SavedSearchFingerprint : Fingerprint(
    definingClass = "Lv84;",
    name = "v",
    returnType = "$DATA_MODEL/search/SearchParams;",
    parameters = listOf("L", "Ljava/lang/String;"),
)

/** Starts a search with a photo. */
private object VisualSearchFingerprint : Fingerprint(
    definingClass = "$DATA_MODEL/search/SearchParams;",
    name = "setVisualSearchDataUriString",
)

/** Makes the requests to Firebase Installations, which the app needs before it can get push notifications. */
private object FirebaseRegistrationFingerprint : Fingerprint(
    definingClass = "Ls16;",
    returnType = "Ljava/net/HttpURLConnection;",
    parameters = listOf("Ljava/net/URL;", "Ljava/lang/String;"),
    strings = listOf("X-Android-Cert", "x-goog-api-key"),
)

/** Google's code that finds the app to load the map code from. */
private object MapsContextFingerprint : Fingerprint(
    returnType = "Landroid/content/Context;",
    parameters = listOf("Landroid/content/Context;", "L"),
    strings = listOf(
        "com.google.android.gms.maps_core_dynamite",
        "Unable to load maps module, maps container context is null",
    ),
)

private object FeedTargetingFingerprint : Fingerprint(
    definingClass = "$DATA_MODEL/feeds/FeedData;",
    name = "getTargetingConfigurations",
)

/** Hands the banner settings of a page to its banner slots. Without settings a slot stays away. */
private object BannerTargetingFingerprint : Fingerprint(
    definingClass = "Lcom/horizon/android/core/advertising/targeting/a;",
    name = "a",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Z", "Ljava/util/List;", "Ljava/lang/String;", "Ljava/lang/String;", "L"),
)

private fun setFilter(name: String, value: Boolean) =
    Fingerprint(definingClass = FILTER, name = name).method.returnEarly(value)

private fun setFilter(name: String, value: String) =
    Fingerprint(definingClass = FILTER, name = name).method.returnEarly(value)

/** Adds the filter to the app. On its own this changes nothing, the patches below switch parts of it on. */
private val listingFilterPatch = patch {
    extendWith("cleanplaats.mpe")

    execute {
        // Search results.
        SearchApiFingerprint.method.apply {
            // An empty follow-up page ends the search: total = listings.size(). Must stay the real total
            // when the listings were only hidden.
            val endOfResultsIndex = instructions.indices.single { index ->
                val total = (instructions[index] as? ReferenceInstruction)?.reference as? FieldReference
                val valueOf = (instructions.getOrNull(index - 2) as? ReferenceInstruction)?.reference as? MethodReference
                val size = (instructions.getOrNull(index - 4) as? ReferenceInstruction)?.reference as? MethodReference
                instructions[index].opcode == Opcode.IPUT_OBJECT && total?.type == "Ljava/lang/Integer;" &&
                        valueOf?.name == "valueOf" && size?.name == "size"
            }
            val setTotal = getInstruction<TwoRegisterInstruction>(endOfResultsIndex)
            val totalField = (setTotal as ReferenceInstruction).reference
            // Holds the listings until here and is overwritten right after.
            val oldTotalRegister = getInstruction<FiveRegisterInstruction>(endOfResultsIndex - 4).registerC
            addInstructionsAtControlFlowLabel(
                endOfResultsIndex,
                """
                    iget-object v$oldTotalRegister, v${setTotal.registerB}, $totalField
                    invoke-static { v${setTotal.registerA}, v$oldTotalRegister }, $FILTER->totalResults(Ljava/lang/Integer;Ljava/lang/Integer;)Ljava/lang/Integer;
                    move-result-object v${setTotal.registerA}
                """,
            )

            // An empty first page sets the total to 0. This is the last total that is set before hasErrors is read.
            val hasErrorsIndex = instructions.indexOfFirst {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { method ->
                    method.name == "getHasErrors" && method.definingClass == "$DATA_MODEL/search/AdSearchResult;"
                } == true
            }
            val emptyFirstPageIndex = hasErrorsIndex - 1
            val setZero = getInstruction<TwoRegisterInstruction>(emptyFirstPageIndex)
            if ((setZero as ReferenceInstruction).reference.toString() != totalField.toString()) {
                throw PatchException("Unexpected empty first page code")
            }
            // getHasErrors, move-result-object, sget-object Boolean.TRUE: overwritten there, so free here.
            val freeAtZero = getInstruction(hasErrorsIndex + 2).let {
                if (it.opcode != Opcode.SGET_OBJECT) throw PatchException("Unexpected hasErrors code")
                (it as OneRegisterInstruction).registerA
            }
            addInstructionsAtControlFlowLabel(
                emptyFirstPageIndex,
                """
                    iget-object v$freeAtZero, v${setZero.registerB}, $totalField
                    invoke-static { v${setZero.registerA}, v$freeAtZero }, $FILTER->totalResults(Ljava/lang/Integer;Ljava/lang/Integer;)Ljava/lang/Integer;
                    move-result-object v${setZero.registerA}
                """,
            )

            val stringIndex = instructions.indexOfFirst {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                        "LrpBffApi.flexibleSearch(responseBody received - "
            }
            // const-string, StringBuilder.<init>, if-eqz response
            val checkIndex = stringIndex + 2
            val check = getInstruction(checkIndex)
            if (check.opcode != Opcode.IF_EQZ) throw PatchException("Unexpected search response code")
            val responseRegister = (check as OneRegisterInstruction).registerA
            val freeRegister = getInstruction<OneRegisterInstruction>(stringIndex).registerA

            // The search session, which holds the search parameters.
            val paramsGet = instructions.drop(checkIndex).first {
                it.opcode == Opcode.IGET_OBJECT && ((it as ReferenceInstruction).reference as FieldReference)
                    .type == "$DATA_MODEL/search/SearchParams;"
            }
            val sessionRegister = (paramsGet as TwoRegisterInstruction).registerB
            val paramsField = (paramsGet as ReferenceInstruction).reference

            addInstructions(
                checkIndex,
                """
                    iget-object v$freeRegister, v$sessionRegister, $paramsField
                    invoke-static { v$responseRegister, v$freeRegister }, $FILTER->filterSearch($SEARCH/model/FlexibleSearchResponse;$DATA_MODEL/search/SearchParams;)$SEARCH/model/FlexibleSearchResponse;
                    move-result-object v$responseRegister
                """,
            )
        }

        // Request the pages after a page full of ads together.
        SearchApiFingerprint.method.apply {
            val requestIndex = instructions.indices.single { index ->
                val request = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
                instructions[index].opcode == Opcode.INVOKE_INTERFACE && request?.definingClass == "Loo8;" && request.name == "f"
            }
            val request = getInstruction<FiveRegisterInstruction>(requestIndex)
            replaceInstruction(
                requestIndex,
                "invoke-static { v${request.registerC}, v${request.registerD}, v${request.registerE} }, " +
                        "$PAGE_LOADER->fetch(Ljava/lang/Object;$SEARCH/api/LrpItemsRequest;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;",
            )
        }
        Fingerprint(definingClass = PAGE_LOADER, name = "send").method.addInstructions(
            0,
            """
                check-cast p0, Loo8;
                invoke-interface { p0, p1, p2 }, Loo8;->f($SEARCH/api/LrpItemsRequest;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;
                move-result-object p0
                return-object p0
            """,
        )
        Fingerprint(definingClass = PAGE_LOADER, name = "body").method.addInstructions(
            0,
            """
                check-cast p0, Lhfd;
                iget-object p0, p0, Lhfd;->b:Ljava/lang/Object;
                return-object p0
            """,
        )

        // A new search cancels the page that is being loaded, but the app keeps waiting for that page and
        // then never loads another one.
        LrpActionFingerprint.method.apply {
            val newSearchIndex = instructions.indexOfFirst {
                it.opcode == Opcode.CHECK_CAST && (it as ReferenceInstruction).reference.toString() == "Lyj9;"
            }
            // Overwritten by the next instruction.
            val freeRegister = getInstruction<TwoRegisterInstruction>(newSearchIndex + 1).registerA
            addInstructions(
                newSearchIndex + 1,
                """
                    const/4 v$freeRegister, 0x0
                    iput-boolean v$freeRegister, p0, $SEARCH/c;->S:Z
                    invoke-static { }, $FILTER->onNewSearch()V
                """,
            )
        }

        // Homepage feeds. The next page number was already calculated from the unfiltered list.
        FeedPageFingerprint.method.apply {
            val pageIndex = instructions.indexOfLast { it.opcode == Opcode.INVOKE_DIRECT_RANGE }
            val listRegister = getInstruction<Instruction3rc>(pageIndex).startRegister + 1
            addInstructions(
                pageIndex,
                """
                    invoke-static { v$listRegister }, $FILTER->filterFeed(Ljava/util/List;)Ljava/util/List;
                    move-result-object v$listRegister
                """,
            )
        }

        // Load the next page by itself when a page has (almost) nothing left.
        ShowResultsFingerprint.classDef.addMethod(
            name = "cleanplaatsLoadMore",
            returnType = "Z",
            smali = """
                invoke-virtual { p0 }, $LRP_ACTIVITY->e0()$SEARCH/c;
                move-result-object v1
                iget-boolean v0, v1, $SEARCH/c;->S:Z
                if-eqz v0, :ready
                const/4 v0, 0x0
                return v0
                :ready
                iget-object v0, p0, $LRP_ACTIVITY->U:$SEARCH/adapter/a;
                if-eqz v0, :none
                iget-object v0, v0, $SEARCH/adapter/a;->p:Ljava/util/ArrayList;
                invoke-virtual { p0 }, $LRP_ACTIVITY->d0()I
                move-result v1
                new-instance v2, Lhnf;
                invoke-direct { v2, v1, v0 }, Lhnf;-><init>(ILjava/util/List;)V
                iget v1, p0, $LRP_ACTIVITY->S:I
                new-instance v0, Lqj9;
                invoke-direct { v0, v1, v2 }, Lqj9;-><init>(ILhnf;)V
                invoke-virtual { p0 }, $LRP_ACTIVITY->e0()$SEARCH/c;
                move-result-object v1
                invoke-virtual { v1, v0 }, $SEARCH/c;->q(Lxtj;)V
                :none
                const/4 v0, 0x1
                return v0
            """,
        )
        val session = ShowResultsFingerprint.method.parameterTypes.single()
        ShowResultsFingerprint.method.addInstructions(
            0,
            """
                invoke-virtual { p1 }, $session->j()Z
                move-result v0
                invoke-static { p0, v0 }, $FILTER->onResultsShown(${LRP_ACTIVITY}Z)V
            """,
        )

        // No "no results" text while the next page is being loaded.
        ShowNoResultsFingerprint.method.apply {
            val returnIndex = instructions.indexOfFirst { it.opcode == Opcode.RETURN }
            val register = getInstruction<OneRegisterInstruction>(returnIndex).registerA
            addInstructions(
                returnIndex,
                """
                    invoke-static { }, $FILTER->showNoResults()Z
                    move-result v$register
                """,
            )
        }
    }
}

@Suppress("unused")
val hideTopAdsPatch = patch(
    name = "Hide Topadvertenties",
    description = "Hides top ads in search results, including their unlabelled copies.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MARKTPLAATS)
    dependsOn(listingFilterPatch)
    execute { setFilter("hideTopAds", true) }
}

@Suppress("unused")
val hideDagtoppersPatch = patch(
    name = "Hide Dagtoppers",
    description = "Hides listings that were paid to the top of the search results for a day.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MARKTPLAATS)
    dependsOn(listingFilterPatch)
    execute { setFilter("hideDagtoppers", true) }
}

@Suppress("unused")
val hideBusinessAdsPatch = patch(
    name = "Hide business ads",
    description = "Hides paid business listings (Admarkt) in search results and on the homepage. " +
            "A business's own page still shows everything.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MARKTPLAATS)
    dependsOn(listingFilterPatch)
    execute { setFilter("hideBusinessAds", true) }
}

@Suppress("unused")
val hideStickersPatch = patch(
    name = "Hide listings with opvalstickers",
    description = "Hides listings with a paid sticker text or a \"Moet nu weg\" label.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MARKTPLAATS)
    dependsOn(listingFilterPatch)
    execute { setFilter("hideStickers", true) }
}

@Suppress("unused")
val hideBannersPatch = patch(
    name = "Hide banners",
    description = "Removes advertising banners and sponsored blocks from search results, listings and the homepage.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MARKTPLAATS)
    dependsOn(listingFilterPatch)
    execute {
        setFilter("hideBanners", true)

        BannerTargetingFingerprint.method.addInstructions(
            0,
            """
                new-instance p2, Ljava/util/ArrayList;
                invoke-direct { p2 }, Ljava/util/ArrayList;-><init>()V
            """,
        )
        FeedTargetingFingerprint.method.addInstructions(
            0,
            """
                const/4 p0, 0x0
                return-object p0
            """,
        )
    }
}

@Suppress("unused")
val sortNewestFirstPatch = patch(
    name = "Sort newest first",
    description = "Sorts search results from newest to oldest, unless you pick another order in the app.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MARKTPLAATS)

    execute {
        val sortOrder = "$DATA_MODEL/search/SortOrder;"
        val searchParams = "$DATA_MODEL/search/SearchParams;"

        fun MutableMethod.useNewestFirst() {
            val index = instructions.indices.single {
                instructions[it].opcode == Opcode.SGET_OBJECT &&
                        (instructions[it] as ReferenceInstruction).reference.toString() == "$sortOrder->DEFAULT:$sortOrder"
            }
            val register = getInstruction<OneRegisterInstruction>(index).registerA
            replaceInstruction(index, "sget-object v$register, $sortOrder->DATE_DESCENDING:$sortOrder")
        }

        val constructors = VisualSearchFingerprint.classDef.methods.filter { it.name == "<init>" }
        if (constructors.size != 2) throw PatchException("Unexpected search parameters code")
        constructors.forEach { it.useNewestFirst() }
        SavedSearchFingerprint.method.useNewestFirst()

        // A search with a photo has to start with the best match.
        VisualSearchFingerprint.method.apply {
            addInstructionsWithLabels(
                instructions.indexOfFirst { it.opcode == Opcode.RETURN_VOID },
                """
                    if-eqz p1, :no_photo
                    sget-object p1, $sortOrder->DEFAULT:$sortOrder
                    iput-object p1, p0, $searchParams->sortOrder:$sortOrder
                    :no_photo
                    nop
                """,
            )
        }
    }
}

@Suppress("unused")
val microGMapsPatch = patch(
    name = "Show maps with MicroG-RE",
    description = "Google does not draw maps in a patched app. With MicroG-RE 7 or newer installed, the maps come " +
            "from there (OpenStreetMap). Without it nothing changes. Turn this off to use your own Google Maps key.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MARKTPLAATS)
    extendWith("cleanplaats.mpe")

    execute {
        // Android hides other apps from this app unless they are listed here.
        document("AndroidManifest.xml").use { manifest ->
            val queries = manifest.getElementsByTagName("queries").item(0)
                ?: throw PatchException("Unexpected manifest")
            listOf("app.morphe.android.gms", "app.revanced.android.gms").forEach { name ->
                queries.appendChild(manifest.createElement("package").apply { setAttribute("android:name", name) })
            }
        }

        // The method starts by filling v0, so it is free here.
        MapsContextFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-static { p0 }, Lapp/cleanplaats/extension/MicroGMaps;->getMapsContext(Landroid/content/Context;)Landroid/content/Context;
                move-result-object v0
                if-eqz v0, :google
                return-object v0
                :google
                nop
            """,
        )
    }
}

@Suppress("unused")
val mapsKeyPatch = patch(
    name = "Use your own Google Maps key",
    description = "Google only draws the map for Marktplaats's key in the original app, so in a patched app it stays " +
            "empty. Fill in a key of your own for \"Maps SDK for Android\" to get the map back.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MARKTPLAATS)

    val mapsKey by stringOption(
        key = "googleMapsKey",
        default = "",
        title = "Google Maps key",
        description = "Create it in the Google Cloud console. Starts with AIza",
    )

    execute {
        val key = mapsKey.orEmpty().trim()
        if (!key.matches(Regex("[A-Za-z0-9_-]{20,}"))) {
            throw PatchException("Fill in your own Google Maps key in the options of this patch, or turn the patch off")
        }
        document("res/values/strings.xml").use { strings ->
            val nodes = strings.getElementsByTagName("string")
            (0 until nodes.length).map { nodes.item(it) as Element }
                .single { it.getAttribute("name") == "googleMapsKey" }
                .textContent = key
        }
    }
}

@Suppress("unused")
val fixNotificationsPatch = patch(
    name = "Fix notifications",
    description = "Makes push notifications work in the patched app. Google only registers the app for them " +
            "with the certificate of the original app, so its fingerprint is sent with the registration.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MARKTPLAATS)

    execute {
        FirebaseRegistrationFingerprint.method.apply {
            val headerIndex = instructions.indexOfFirst {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "X-Android-Cert"
            }
            // addRequestProperty(connection, header, fingerprint)
            val register = getInstruction<FiveRegisterInstruction>(headerIndex + 1).registerE
            addInstructions(headerIndex + 1, "const-string v$register, \"$ORIGINAL_CERTIFICATE_SHA1\"")
        }
    }
}

@Suppress("unused")
val hideReservedPatch = patch(
    name = "Hide reserved listings",
    description = "Hides listings that are marked as Gereserveerd in search results.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MARKTPLAATS)
    dependsOn(listingFilterPatch)
    execute { setFilter("hideReserved", true) }
}

@Suppress("unused")
val blocklistPatch = patch(
    name = "Block words and sellers",
    description = "Hides listings by words in the title or description, or by seller name. " +
            "Fill in the options. To change the lists later, patch the app again.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MARKTPLAATS)
    dependsOn(listingFilterPatch)

    val words by stringOption(
        key = "blockedWords",
        default = "",
        title = "Blocked words",
        description = "Separated by commas, for example: gezocht, defect, replica",
    )
    val sellers by stringOption(
        key = "blockedSellers",
        default = "",
        title = "Blocked sellers",
        description = "Exact seller names, separated by commas",
    )

    execute {
        setFilter("blockedWords", words.orEmpty())
        setFilter("blockedSellers", sellers.orEmpty())
    }
}
