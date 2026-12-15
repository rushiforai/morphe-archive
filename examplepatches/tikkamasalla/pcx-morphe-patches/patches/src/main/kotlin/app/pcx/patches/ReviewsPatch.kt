package app.pcx.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.pcx.patches.Constants.COMPATIBILITY_PCX
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/** Where the star index sits in the patch jar and in the APK (RevIndex.ASSET reads it as assets/pcxrev/chick-index.bin). */
private const val CHICK_INDEX = "assets/pcxrev/chick-index.bin"

private object ChickIndexResource

/** The ChickAdvisor mirror's star index (gzip text, built by extension/tools/ChickIndexBuild.java) goes into the APK's assets. */
private val chickIndexAssetPatch = resourcePatch(description = "Adds the bundled star index of the review mirror to the app's assets.") {
    compatibleWith(COMPATIBILITY_PCX)

    execute {
        val bytes = ChickIndexResource::class.java.getResourceAsStream("/$CHICK_INDEX")?.use { it.readBytes() }
            ?: throw PatchException("star index $CHICK_INDEX is missing from the patch jar")
        val out = this[CHICK_INDEX]
        out.parentFile.mkdirs()
        out.writeBytes(bytes)
    }
}

/**
 * Shared base of the two review patches: the product page's item builder tells the extension (app.pcx.rev, pcxreviews.mpe) which product
 * the page is showing, the page title gets the extension's Zero Sugar / Diet suffix, and the product tile constructor hands the extension each
 * tile (outside ratings for tiles PC rates nothing, the same suffix). Not selectable on its own.
 */
private val reviewsCorePatch = bytecodePatch(description = "Product page hooks shared by the Outside reviews and Zero sugar tag patches.") {
    compatibleWith(COMPATIBILITY_PCX)
    dependsOn(chickIndexAssetPatch)
    extendWith("extensions/pcxreviews.mpe")
    extendWith("extensions/pcxprefs.mpe")

    execute {
        val build = PdpItemsBuilderFingerprint.method
        // after each productDetails.getName(): name = PcxRev.title(name)  (done first, from the end, so the indexes stay valid)
        val ins = build.instructionList()
        val nameCalls = ins.indices.filter { i ->
            val r = ins[i].methodRef()
            r != null && r.name == "getName" && r.parameterTypes.isEmpty() && r.returnType == "Ljava/lang/String;" &&
                (r.definingClass == "Lcom/loblaw/pdp/interfaces/IProductDetails;" || r.definingClass == "Lcom/loblaw/pdp/interfaces/IGroceryProductDetails;") &&
                i + 1 < ins.size && ins[i + 1].opcode == Opcode.MOVE_RESULT_OBJECT
        }
        if (nameCalls.isEmpty()) throw PatchException("PDP item builder: no productDetails.getName() call found")
        for (i in nameCalls.reversed()) {
            val reg = (ins[i + 1] as OneRegisterInstruction).registerA
            build.addInstructions(
                i + 2,
                """
                    invoke-static/range { v$reg .. v$reg }, $PCX_REV->title(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$reg
                """,
            )
        }
        // first thing: the details object (p1) goes to the extension (zero/diet verdict, outside-rating lookup)
        build.addInstructions(0, "invoke-static/range { p1 .. p1 }, $PCX_REV->onDetails(Ljava/lang/Object;)V")

        // product tiles: ProductTileDetails constructor. Parameter k (0-based) lives in register p(k+1): p2 productId .. p8 packageSizing
        // (p2 productId, p3 offerId, p4 articleNumber, p5 images, p6 brand, p7 title, p8 packageSizing), p(ratingsIdx+1) ratings
        val ctor = ProductTileConstructorFingerprint.method
        val types = ctor.parameterTypes.map(CharSequence::toString)
        val ratingsIdx = types.indexOf(TILE_RATINGS)
        val str = "Ljava/lang/String;"
        if (ratingsIdx < 0 || types.slice(1..7) != listOf(str, str, str, "Ljava/util/List;", str, str, str)) {
            throw PatchException("ProductTileDetails constructor: unexpected parameter list")
        }
        val r = "p${ratingsIdx + 1}"
        // the ratings may be replaced (only when PC has none and the cache has a confident same-variant result); the title may get its suffix
        ctor.addInstructions(
            0,
            """
                invoke-static/range { p2 .. p8 }, $PCX_REV->tileKey(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/List;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
                invoke-static/range { $r .. $r }, $PCX_REV->tileRatings(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object $r
                check-cast $r, $TILE_RATINGS
                invoke-static/range { p7 .. p7 }, $PCX_REV->tileTitle(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p7
            """,
        )
    }
}

private const val TILE_RATINGS = "Lcom/loblaw/sdui/sdk/uicomponent/data/ProductTileDetails\$Ratings;"

@Suppress("unused")
val outsideReviewsPatch = bytecodePatch(
    name = "Outside reviews",
    description = "Adds outside ratings that look like the app's own: tiles PC shows no rating for get stars and a count, product pages get a rating row (stars, average, review count, merged with PC's own " +
        "rating when it has one) under the title; tap it for a sheet with the rating histogram, star filter and review texts. Star numbers of most products come from an index " +
        "bundled in the app (no request); the review texts are read from a public mirror on GitHub when the sheet opens, other stores' ratings are looked up by product text. Cached on the phone for 14 days.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PCX)
    dependsOn(reviewsCorePatch)

    execute {
        PdpViewCreatedFingerprint.method.addInstructions(0, "invoke-static/range { p1 .. p1 }, $PCX_REV->onView(Landroid/view/View;)V")
        // the summary holder (title + price card): right after its super constructor call the itemView (p1) goes to the extension, which wraps the title and adds the row
        val holder = ProductSummaryHolderFingerprint.method
        val hins = holder.instructionList()
        val superInit = hins.indices.firstOrNull { i ->
            val ref = hins[i].methodRef()
            hins[i].opcode == Opcode.INVOKE_DIRECT && ref != null && ref.name == "<init>" && ref.definingClass != holder.definingClass
        } ?: throw PatchException("product summary holder: no super constructor call")
        holder.addInstructions(superInit + 1, "invoke-static/range { p1 .. p1 }, $PCX_REV->onSummary(Landroid/view/View;)V")
    }
}

@Suppress("unused")
val zeroSugarTagPatch = bytecodePatch(
    name = "Zero sugar tag",
    description = "Adds \" · Zero Sugar\" (or \" · Diet\") to the title of products whose description, ingredients or nutrition table show it and whose title does not say so, " +
        "on the product page and, once a product has been opened, on its search and category tiles.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PCX)
    dependsOn(reviewsCorePatch)

    // the tile titles are handled by the shared base patch (the tile constructor hook), which calls the extension's tileTitle
}
