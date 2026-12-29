package io.github.forsigh.waze

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableField
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import io.github.forsigh.waze.WazeConstants.COMPATIBILITY_WAZE_529

/**
 * Save current spot on Android Auto (opt-in, default off).
 *
 * Adds a persistent gold star (★) button to Waze's Android Auto map action strip (in both
 * free-drive and active turn-by-turn navigation). A single tap captures the current GPS location
 * and road-matched street name, reverse-geocodes the street address off the UI thread, saves it
 * directly into Waze's native Saved Places (Favorites) so it syncs to the user's account, and
 * confirms with an Android Auto CarToast — zero dialogs or typing while driving.
 *
 * Verified anchors on Waze 5.29.0.0:
 *  - `com.waze.car_lib.q.bx.m(...)` builds the NavigationTemplate mapActionStrip for BOTH
 *    free-drive (`com.waze.car_lib.screens.ai.l`) and active navigation (`com.waze.car_lib.k.m.a`).
 *    In normal driving mode (not panning/zooming), Waze emits 3 actions (Pan, Zoom, Report) or 4
 *    when Conversational Reporting / Search Mate is active. Android Auto allows up to 4 map actions.
 *  - `com.waze.car_lib.n.by` is Waze's synthetic OnClickListener `(Object, int)`. We add
 *    `java.lang.Runnable` to it and dispatch tags 777 (click), 778 (background save worker), and
 *    779 (main-thread CarToast) into static helpers added on `bx`.
 *  - `com.waze.favorites.FavoritesNativeManager` (subclass of `com.waze.favorites.o`) exposes
 *    `o.i(Place, String)` which safely dispatches `addFavoriteNTV(place.toByteArray(), name, true)`
 *    on `WazeNativeLooperDispatcher`.
 *  - `com.waze.location.LocationNativeManager` receives every live `ProviderPosition` (including
 *    `MatchedPositionProto` with Waze's road-matched `streetName` and `IntPosition`) via
 *    `LocationNativeManagerBase.onPositionJNI([B)` -> `LocationNativeManager.d(ProviderPosition)`.
 *  - `com.waze.design_components.b.d.M.b()` supplies Waze's built-in star drawable ID.
 */
private const val BX = "Lcom/waze/car_lib/q/bx;"
private const val BY = "Lcom/waze/car_lib/n/by;"
private const val FAV_MGR = "Lcom/waze/favorites/FavoritesNativeManager;"
private const val LOC_MGR = "Lcom/waze/location/LocationNativeManager;"
private const val PROVIDER_POS = "Lcom/waze/jni/protos/location/ProviderPosition;"
private const val MATCHED_POS = "Lcom/waze/jni/protos/location/MatchedPositionProto;"
private const val INT_POS = "Lcom/waze/jni/protos/Position\$IntPosition;"
private const val INT_POS_BUILDER = "Lcom/waze/jni/protos/Position\$IntPosition\$Builder;"
private const val PLACE = "Lcom/waze/jni/protos/places/Place;"
private const val PLACE_BUILDER = "Lcom/waze/jni/protos/places/Place\$Builder;"
private const val ADDRESS = "Lcom/waze/jni/protos/places/Address;"
private const val ADDRESS_BUILDER = "Lcom/waze/jni/protos/places/Address\$Builder;"
private const val ICON_ENUM = "Lcom/waze/design_components/b/d;"

private const val ACTION_STRIP = "Landroidx/car/app/model/ActionStrip;"
private const val ACTION_STRIP_BUILDER = "Landroidx/car/app/model/ActionStrip\$Builder;"
private const val ACTION = "Landroidx/car/app/model/Action;"
private const val ACTION_BUILDER = "Landroidx/car/app/model/Action\$Builder;"
private const val CAR_ICON = "Landroidx/car/app/model/CarIcon;"
private const val CAR_ICON_BUILDER = "Landroidx/car/app/model/CarIcon\$Builder;"
private const val CAR_COLOR = "Landroidx/car/app/model/CarColor;"
private const val ICON_COMPAT = "Landroidx/core/graphics/drawable/IconCompat;"
private const val ON_CLICK = "Landroidx/car/app/model/OnClickListener;"
private const val CAR_CONTEXT = "Landroidx/car/app/CarContext;"
private const val CAR_TOAST = "Landroidx/car/app/CarToast;"

private const val FIELD_FAV_INSTANCE = "wazerFavInstance"
private const val FIELD_LAST_POS = "wazerLastPos"
private const val FIELD_LAST_SAVE_MS = "wazerLastSaveMs"
private const val FIELD_STRIP_CTX = "wazerStripCtx"
private const val FIELD_STRIP_BUSY = "wazerStripBusy"

private const val TAG_CLICK = 0x309       // 777
private const val TAG_WORKER = 0x30a      // 778
private const val TAG_TOAST = 0x30b       // 779

private val WHEN_FULL_CHOICES = mapOf(
    "Replace Search Mate (recommended)" to "replace_search",
    "Replace Zoom toggle" to "replace_zoom",
    "Hide when 4 buttons are shown" to "skip",
)

private fun BytecodePatchContext.resolveProtoBuildMethod(builderType: String): Pair<String, String> {
    var current: String? = builderType
    while (current != null && current != "Ljava/lang/Object;") {
        val def = classDefByOrNull(current) ?: break
        val m = def.methods.firstOrNull { it.name == "build" && it.parameterTypes.isEmpty() }
        if (m != null) {
            return def.type to m.returnType
        }
        current = def.superclass
    }
    throw PatchException("saveSpotPatch: could not resolve build() on protobuf builder $builderType")
}

private fun escapeSmaliString(raw: String): String = buildString {
    for (ch in raw) {
        when (ch) {
            '\\' -> append("\\\\")
            '"' -> append("\\\"")
            else -> append(ch)
        }
    }
}

@Suppress("unused")
val saveSpotPatch = bytecodePatch(
    name = "Save current spot on Android Auto",
    description = "Adds a one-tap star button on the Android Auto map to bookmark your current " +
        "location and street address straight into Waze Saved Places while driving.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WAZE_529)
    category("Android Auto")

    val labelPrefixOpt by stringOption(
        key = "prefix",
        default = "★ ",
        title = "Bookmark name prefix",
        description = "Text prepended to saved spot names (e.g. '★ 123 Main St (14:25)'). Leave empty for none.",
    )

    val whenFullOpt by stringOption(
        key = "whenFull",
        default = "replace_search",
        values = WHEN_FULL_CHOICES,
        title = "If all 4 map slots are used",
        description = "Android Auto allows at most 4 map buttons. Normally Waze uses 3 (Pan, Zoom, Report) " +
            "so the star fits free. Pick what to do if Waze's 4th mic button is also active.",
    )

    execute {
        val prefix = labelPrefixOpt ?: "★ "
        if (prefix.contains('\n') || prefix.contains('\r') || prefix.length > 16) {
            throw PatchException("saveSpotPatch: prefix must be a single line of at most 16 characters")
        }
        val whenFull = whenFullOpt ?: "replace_search"
        requireChoice("saveSpotPatch", "whenFull", whenFull, WHEN_FULL_CHOICES.values)
        val escapedPrefix = escapeSmaliString(prefix)

        // ---- 1. Resolve and hook FavoritesNativeManager ----
        val favClass = mutableClassDefBy(FAV_MGR)
        val favSuperType = favClass.superclass
            ?: throw PatchException("saveSpotPatch: $FAV_MGR has no superclass")
        val favSuperDef = classDefBy(favSuperType)
        val addFavMethod = favSuperDef.methods.firstOrNull {
            it.parameterTypes.map(CharSequence::toString) == listOf(PLACE, "Ljava/lang/String;") &&
                it.returnType == "V"
        } ?: throw PatchException(
            "saveSpotPatch: no (Place, String)V method on $favSuperType - refusing to guess"
        )
        val favCtor = favClass.methods.firstOrNull { it.name == "<init>" }
            ?: throw PatchException("saveSpotPatch: $FAV_MGR has no constructor")

        if (favClass.fields.none { it.name == FIELD_FAV_INSTANCE }) {
            favClass.fields.add(
                MutableField(
                    ImmutableField(
                        FAV_MGR,
                        FIELD_FAV_INSTANCE,
                        FAV_MGR,
                        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.VOLATILE.value,
                        null,
                        emptySet(),
                        emptySet(),
                    ),
                ),
            )
        }
        val favCtorRet = favCtor.implementation?.instructions?.indexOfLast { it.opcode == Opcode.RETURN_VOID }
            ?: -1
        if (favCtorRet < 0) throw PatchException("saveSpotPatch: $FAV_MGR.<init> has no return-void")
        favCtor.addInstructions(favCtorRet, "sput-object p0, $FAV_MGR->$FIELD_FAV_INSTANCE:$FAV_MGR")

        // Add public static bridge on FavoritesNativeManager (same package as its superclass `o`,
        // avoiding any cross-package IllegalAccessError if `o` is package-private).
        if (favClass.methods.none { it.name == "wazerAddFavorite" }) {
            val favBridge = MutableMethod(
                ImmutableMethod(
                    FAV_MGR,
                    "wazerAddFavorite",
                    listOf(
                        ImmutableMethodParameter(PLACE, emptySet(), null),
                        ImmutableMethodParameter("Ljava/lang/String;", emptySet(), null),
                    ),
                    "Z",
                    AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(4, emptyList(), emptyList(), emptyList()),
                ),
            )
            favBridge.addInstructionsWithLabels(
                0,
                """
                sget-object v0, $FAV_MGR->$FIELD_FAV_INSTANCE:$FAV_MGR
                if-nez v0, :wazer_fav_ok
                const/4 v0, 0x0
                return v0
                :wazer_fav_ok
                invoke-virtual {v0, p0, p1}, $FAV_MGR->${addFavMethod.name}(${PLACE}Ljava/lang/String;)V
                const/4 v0, 0x1
                return v0
                """.trimIndent(),
            )
            favClass.methods.add(favBridge)
        }

        // ---- 2. Resolve and hook LocationNativeManager ----
        val locClass = mutableClassDefBy(LOC_MGR)
        val onPosMethod = locClass.methods.firstOrNull {
            it.parameterTypes.map(CharSequence::toString) == listOf(PROVIDER_POS) &&
                it.returnType == "V"
        } ?: throw PatchException(
            "saveSpotPatch: no (ProviderPosition)V method on $LOC_MGR - refusing to guess"
        )
        if (locClass.fields.none { it.name == FIELD_LAST_POS }) {
            locClass.fields.add(
                MutableField(
                    ImmutableField(
                        LOC_MGR,
                        FIELD_LAST_POS,
                        PROVIDER_POS,
                        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.VOLATILE.value,
                        null,
                        emptySet(),
                        emptySet(),
                    ),
                ),
            )
        }
        onPosMethod.addInstructions(0, "sput-object p1, $LOC_MGR->$FIELD_LAST_POS:$PROVIDER_POS")

        // ---- 3. Verify star icon enum & protobuf build() methods ----
        val iconEnumDef = classDefBy(ICON_ENUM)
        val starField = iconEnumDef.fields.firstOrNull { it.name == "M" && it.type == ICON_ENUM }
            ?: throw PatchException("saveSpotPatch: star icon field M missing on $ICON_ENUM")
        val iconResMethod = iconEnumDef.methods.firstOrNull {
            it.name == "b" && it.parameterTypes.isEmpty() && it.returnType == "I"
        } ?: throw PatchException("saveSpotPatch: icon drawable getter b()I missing on $ICON_ENUM")

        val (placeBuildOwner, placeBuildRet) = resolveProtoBuildMethod(PLACE_BUILDER)
        val (addrBuildOwner, addrBuildRet) = resolveProtoBuildMethod(ADDRESS_BUILDER)
        val (intPosBuildOwner, intPosBuildRet) = resolveProtoBuildMethod(INT_POS_BUILDER)

        // ---- 4. Resolve and extend com.waze.car_lib.n.by (OnClickListener + Runnable carrier) ----
        val byClass = mutableClassDefBy(BY)
        val byIntField = byClass.fields.firstOrNull { it.type == "I" }
            ?: throw PatchException("saveSpotPatch: $BY has no int tag field")
        val byObjField = byClass.fields.firstOrNull { it.type == "Ljava/lang/Object;" }
            ?: throw PatchException("saveSpotPatch: $BY has no Object payload field")
        if (byClass.methods.none {
                it.name == "<init>" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;", "I")
            }
        ) {
            throw PatchException("saveSpotPatch: $BY.<init>(Object, int) missing")
        }
        val byOnClick = byClass.methods.firstOrNull {
            it.name == "onClick" && it.parameterTypes.isEmpty() && it.returnType == "V"
        } ?: throw PatchException("saveSpotPatch: $BY.onClick() missing")
        val onClickRegs = byOnClick.implementation?.registerCount ?: 0
        if (onClickRegs < 2) {
            throw PatchException("saveSpotPatch: $BY.onClick() has only $onClickRegs registers (need >= 2)")
        }

        byOnClick.addInstructionsWithLabels(
            0,
            """
            invoke-static {p0}, $BY->wazerDispatchClick($BY)Z
            move-result v0
            if-eqz v0, :wazer_orig_click
            return-void
            :wazer_orig_click
            nop
            """.trimIndent(),
        )

        // Dispatch helper lives on BY itself so accessing private `$cid` / payload field is always legal.
        if (byClass.methods.none { it.name == "wazerDispatchClick" }) {
            val dispatchMethod = MutableMethod(
                ImmutableMethod(
                    BY,
                    "wazerDispatchClick",
                    listOf(ImmutableMethodParameter(BY, emptySet(), null)),
                    "Z",
                    AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(3, emptyList(), emptyList(), emptyList()),
                ),
            )
            dispatchMethod.addInstructionsWithLabels(
                0,
                """
                iget v0, p0, $BY->${byIntField.name}:I
                const/16 v1, $TAG_CLICK
                if-ne v0, v1, :wazer_dc_false
                iget-object v0, p0, $BY->${byObjField.name}:Ljava/lang/Object;
                invoke-static {v0}, $BX->wazerOnSaveSpotClick(Ljava/lang/Object;)V
                const/4 v0, 0x1
                return v0
                :wazer_dc_false
                const/4 v0, 0x0
                return v0
                """.trimIndent(),
            )
            byClass.methods.add(dispatchMethod)
        }

        if ("Ljava/lang/Runnable;" !in byClass.interfaces) {
            byClass.interfaces.add("Ljava/lang/Runnable;")
        }
        if (byClass.methods.none { it.name == "run" && it.parameterTypes.isEmpty() }) {
            val runMethod = MutableMethod(
                ImmutableMethod(
                    BY,
                    "run",
                    emptyList(),
                    "V",
                    AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(3, emptyList(), emptyList(), emptyList()),
                ),
            )
            runMethod.addInstructionsWithLabels(
                0,
                """
                iget v0, p0, $BY->${byIntField.name}:I
                const/16 v1, $TAG_WORKER
                if-ne v0, v1, :wazer_check_toast
                iget-object v0, p0, $BY->${byObjField.name}:Ljava/lang/Object;
                invoke-static {v0}, $BX->wazerSaveSpotWorker(Ljava/lang/Object;)V
                return-void
                :wazer_check_toast
                const/16 v1, $TAG_TOAST
                if-ne v0, v1, :wazer_run_done
                iget-object v0, p0, $BY->${byObjField.name}:Ljava/lang/Object;
                invoke-static {v0}, $BX->wazerShowCarToast(Ljava/lang/Object;)V
                :wazer_run_done
                return-void
                """.trimIndent(),
            )
            byClass.methods.add(runMethod)
        }

        // ---- 5. Add debounce & strip-capture fields + runtime helper methods on com.waze.car_lib.q.bx ----
        val bxClass = mutableClassDefBy(BX)
        fun addStaticField(name: String, type: String) {
            if (bxClass.fields.none { it.name == name }) {
                bxClass.fields.add(
                    MutableField(
                        ImmutableField(
                            BX,
                            name,
                            type,
                            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.VOLATILE.value,
                            null,
                            emptySet(),
                            emptySet(),
                        ),
                    ),
                )
            }
        }
        addStaticField(FIELD_LAST_SAVE_MS, "J")
        addStaticField(FIELD_STRIP_CTX, "Landroid/content/Context;")
        addStaticField(FIELD_STRIP_BUSY, "Z")

        fun addHelper(
            name: String,
            params: List<String>,
            returnType: String,
            registerCount: Int,
            withCatchAll: Boolean,
            body: String,
        ) {
            if (bxClass.methods.any { it.name == name }) {
                throw PatchException("saveSpotPatch: helper $BX->$name already exists")
            }
            val method = MutableMethod(
                ImmutableMethod(
                    BX,
                    name,
                    params.map { ImmutableMethodParameter(it, emptySet(), null) },
                    returnType,
                    AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(registerCount, emptyList(), emptyList(), emptyList()),
                ),
            )
            method.addInstructionsWithLabels(0, body.trimIndent())
            if (withCatchAll) {
                val impl = method.implementation
                    ?: throw PatchException("saveSpotPatch: helper $name has no implementation")
                val catchIdx = impl.instructions.indexOfLast { it.opcode == Opcode.MOVE_EXCEPTION }
                if (catchIdx <= 0) {
                    throw PatchException("saveSpotPatch: helper $name missing move-exception handler")
                }
                impl.addCatch(
                    impl.newLabelForIndex(0),
                    impl.newLabelForIndex(catchIdx),
                    impl.newLabelForIndex(catchIdx),
                )
            }
            bxClass.methods.add(method)
        }

        // 5a-1. wazerBeginStrip(Context ctx, boolean z, boolean z2) -> V
        // Captures bx.m parameters at method entry before R8-reused parameter registers are clobbered.
        // Locals: v0 (1), Params: p0..p2 (3) => 4 registers.
        addHelper(
            name = "wazerBeginStrip",
            params = listOf("Landroid/content/Context;", "Z", "Z"),
            returnType = "V",
            registerCount = 4,
            withCatchAll = false,
            body = """
            sput-object p0, $BX->$FIELD_STRIP_CTX:Landroid/content/Context;
            or-int v0, p1, p2
            sput-boolean v0, $BX->$FIELD_STRIP_BUSY:Z
            return-void
            """,
        )

        // 5a. wazerInjectSaveSpot(ActionStrip orig) -> ActionStrip
        // Locals: v0..v10 (11), Param: p0 (1) => 12 registers total.
        val replaceSlot = if (whenFull == "replace_zoom") 1 else 2
        val skipWhenFullBlock = if (whenFull == "skip") {
            """
            const/4 v3, 0x4
            if-lt v1, v3, :wazer_build_btn
            return-object p0
            :wazer_build_btn
            """.trimIndent()
        } else {
            ""
        }
        addHelper(
            name = "wazerInjectSaveSpot",
            params = listOf(ACTION_STRIP),
            returnType = ACTION_STRIP,
            registerCount = 12,
            withCatchAll = true,
            body = """
            sget-object v10, $BX->$FIELD_STRIP_CTX:Landroid/content/Context;
            const/4 v0, 0x0
            sput-object v0, $BX->$FIELD_STRIP_CTX:Landroid/content/Context;
            sget-boolean v0, $BX->$FIELD_STRIP_BUSY:Z
            if-nez v0, :wazer_ret_orig
            if-eqz v10, :wazer_ret_orig
            if-eqz p0, :wazer_ret_orig

            invoke-virtual {p0}, $ACTION_STRIP->getActions()Ljava/util/List;
            move-result-object v0
            if-eqz v0, :wazer_ret_orig
            invoke-interface {v0}, Ljava/util/List;->size()I
            move-result v1
            if-lez v1, :wazer_ret_orig
            $skipWhenFullBlock

            # Build gold star Action with FLAG_PERSISTENT (2)
            sget-object v3, $ICON_ENUM->${starField.name}:$ICON_ENUM
            invoke-virtual {v3}, $ICON_ENUM->${iconResMethod.name}()I
            move-result v3
            invoke-static {v10, v3}, $ICON_COMPAT->createWithResource(Landroid/content/Context;I)$ICON_COMPAT
            move-result-object v3
            new-instance v4, $CAR_ICON_BUILDER
            invoke-direct {v4, v3}, $CAR_ICON_BUILDER-><init>($ICON_COMPAT)V
            const v5, -0xa59dd
            const v6, -0x2ab1
            invoke-static {v5, v6}, $CAR_COLOR->createCustom(II)$CAR_COLOR
            move-result-object v5
            invoke-virtual {v4, v5}, $CAR_ICON_BUILDER->setTint($CAR_COLOR)$CAR_ICON_BUILDER
            invoke-virtual {v4}, $CAR_ICON_BUILDER->build()$CAR_ICON
            move-result-object v3

            new-instance v4, $ACTION_BUILDER
            invoke-direct {v4}, $ACTION_BUILDER-><init>()V
            invoke-virtual {v4, v3}, $ACTION_BUILDER->setIcon($CAR_ICON)$ACTION_BUILDER
            new-instance v5, $BY
            const/16 v6, $TAG_CLICK
            invoke-direct {v5, v10, v6}, $BY-><init>(Ljava/lang/Object;I)V
            invoke-virtual {v4, v5}, $ACTION_BUILDER->setOnClickListener($ON_CLICK)$ACTION_BUILDER
            const/4 v5, 0x2
            invoke-virtual {v4, v5}, $ACTION_BUILDER->setFlags(I)$ACTION_BUILDER
            invoke-virtual {v4}, $ACTION_BUILDER->build()$ACTION
            move-result-object v2

            new-instance v4, $ACTION_STRIP_BUILDER
            invoke-direct {v4}, $ACTION_STRIP_BUILDER-><init>()V

            const/4 v5, 0x4
            if-ge v1, v5, :wazer_strip_full

            # < 4 actions: copy [0 .. size-2], insert Save Spot, then append [size-1] (Report)
            add-int/lit8 v6, v1, -0x1
            const/4 v7, 0x0
            :wazer_loop_open
            if-ge v7, v6, :wazer_insert_open
            invoke-interface {v0, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;
            move-result-object v8
            check-cast v8, $ACTION
            invoke-virtual {v4, v8}, $ACTION_STRIP_BUILDER->addAction($ACTION)$ACTION_STRIP_BUILDER
            add-int/lit8 v7, v7, 0x1
            goto :wazer_loop_open
            :wazer_insert_open
            invoke-virtual {v4, v2}, $ACTION_STRIP_BUILDER->addAction($ACTION)$ACTION_STRIP_BUILDER
            invoke-interface {v0, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;
            move-result-object v8
            check-cast v8, $ACTION
            invoke-virtual {v4, v8}, $ACTION_STRIP_BUILDER->addAction($ACTION)$ACTION_STRIP_BUILDER
            goto :wazer_strip_build

            :wazer_strip_full
            # 4 actions already present: replace chosen slot (default slot 2 = Search Mate)
            const/4 v6, $replaceSlot
            const/4 v7, 0x0
            :wazer_loop_full
            if-ge v7, v5, :wazer_strip_build
            if-eq v7, v6, :wazer_full_replace
            invoke-interface {v0, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;
            move-result-object v8
            check-cast v8, $ACTION
            invoke-virtual {v4, v8}, $ACTION_STRIP_BUILDER->addAction($ACTION)$ACTION_STRIP_BUILDER
            goto :wazer_full_next
            :wazer_full_replace
            invoke-virtual {v4, v2}, $ACTION_STRIP_BUILDER->addAction($ACTION)$ACTION_STRIP_BUILDER
            :wazer_full_next
            add-int/lit8 v7, v7, 0x1
            goto :wazer_loop_full

            :wazer_strip_build
            invoke-virtual {v4}, $ACTION_STRIP_BUILDER->build()$ACTION_STRIP
            move-result-object v9
            return-object v9

            :wazer_ret_orig
            return-object p0

            :wazer_catch_inject
            move-exception v0
            const-string v1, "WazerSaveSpot"
            const-string v2, "Failed injecting Save Spot action"
            invoke-static {v1, v2, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I
            return-object p0
            """,
        )

        // 5b. wazerOnSaveSpotClick(Object ctxObj) -> V
        // Locals: v0..v5 (6), Param: p0 (1) => 7 registers.
        addHelper(
            name = "wazerOnSaveSpotClick",
            params = listOf("Ljava/lang/Object;"),
            returnType = "V",
            registerCount = 7,
            withCatchAll = true,
            body = """
            if-nez p0, :wazer_click_go
            return-void
            :wazer_click_go
            invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J
            move-result-wide v0
            sget-wide v2, $BX->$FIELD_LAST_SAVE_MS:J
            const-wide/16 v4, 0x0
            cmp-long v4, v2, v4
            if-eqz v4, :wazer_allow_save
            sub-long v4, v0, v2
            const-wide/16 v2, 0xbb8
            cmp-long v2, v4, v2
            if-gez v2, :wazer_allow_save
            return-void
            :wazer_allow_save
            sput-wide v0, $BX->$FIELD_LAST_SAVE_MS:J
            new-instance v0, $BY
            const/16 v1, $TAG_WORKER
            invoke-direct {v0, p0, v1}, $BY-><init>(Ljava/lang/Object;I)V
            new-instance v1, Ljava/lang/Thread;
            const-string v2, "WazerSaveSpot"
            invoke-direct {v1, v0, v2}, Ljava/lang/Thread;-><init>(Ljava/lang/Runnable;Ljava/lang/String;)V
            invoke-virtual {v1}, Ljava/lang/Thread;->start()V
            return-void

            :wazer_catch_click
            move-exception v0
            const-string v1, "WazerSaveSpot"
            const-string v2, "Click dispatch error"
            invoke-static {v1, v2, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I
            return-void
            """,
        )

        // 5c. wazerPostToast(Object ctxObj, String msg) -> V
        // Locals: v0..v3 (4), Params: p0..p1 (2) => 6 registers.
        addHelper(
            name = "wazerPostToast",
            params = listOf("Ljava/lang/Object;", "Ljava/lang/String;"),
            returnType = "V",
            registerCount = 6,
            withCatchAll = true,
            body = """
            if-eqz p0, :wazer_pt_done
            if-eqz p1, :wazer_pt_done
            const/4 v0, 0x2
            new-array v0, v0, [Ljava/lang/Object;
            const/4 v1, 0x0
            aput-object p0, v0, v1
            const/4 v1, 0x1
            aput-object p1, v0, v1
            new-instance v1, $BY
            const/16 v2, $TAG_TOAST
            invoke-direct {v1, v0, v2}, $BY-><init>(Ljava/lang/Object;I)V
            new-instance v0, Landroid/os/Handler;
            invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;
            move-result-object v2
            invoke-direct {v0, v2}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V
            invoke-virtual {v0, v1}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z
            :wazer_pt_done
            return-void

            :wazer_catch_pt
            move-exception v0
            const-string v1, "WazerSaveSpot"
            const-string v2, "Post toast error"
            invoke-static {v1, v2, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I
            return-void
            """,
        )

        // 5d. wazerShowCarToast(Object payload) -> V (runs on main looper)
        // Locals: v0..v3 (4), Param: p0 (1) => 5 registers.
        addHelper(
            name = "wazerShowCarToast",
            params = listOf("Ljava/lang/Object;"),
            returnType = "V",
            registerCount = 5,
            withCatchAll = true,
            body = """
            if-eqz p0, :wazer_st_done
            check-cast p0, [Ljava/lang/Object;
            const/4 v0, 0x0
            aget-object v0, p0, v0
            const/4 v1, 0x1
            aget-object v1, p0, v1
            if-eqz v0, :wazer_st_done
            if-eqz v1, :wazer_st_done
            check-cast v1, Ljava/lang/String;
            instance-of v2, v0, $CAR_CONTEXT
            if-eqz v2, :wazer_std_toast
            check-cast v0, $CAR_CONTEXT
            const/4 v2, 0x1
            invoke-static {v0, v1, v2}, $CAR_TOAST->makeText($CAR_CONTEXT Ljava/lang/CharSequence;I)$CAR_TOAST
            move-result-object v2
            invoke-virtual {v2}, $CAR_TOAST->show()V
            return-void
            :wazer_std_toast
            check-cast v0, Landroid/content/Context;
            const/4 v2, 0x1
            invoke-static {v0, v1, v2}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;
            move-result-object v2
            invoke-virtual {v2}, Landroid/widget/Toast;->show()V
            :wazer_st_done
            return-void

            :wazer_catch_st
            move-exception v0
            const-string v1, "WazerSaveSpot"
            const-string v2, "Toast error"
            invoke-static {v1, v2, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I
            return-void
            """.replace("$CAR_CONTEXT Ljava/lang/CharSequence;", "${CAR_CONTEXT}Ljava/lang/CharSequence;"),
        )

        // 5e. wazerFallbackLocation(Context ctx) -> Position$IntPosition
        // Tries Android LocationManager gps -> network -> passive if Waze hasn't emitted onPositionJNI yet.
        // Locals: v0..v7 (8), Param: p0 (1) => 9 registers.
        addHelper(
            name = "wazerFallbackLocation",
            params = listOf("Landroid/content/Context;"),
            returnType = INT_POS,
            registerCount = 9,
            withCatchAll = true,
            body = """
            const-string v0, "location"
            invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;
            move-result-object v0
            check-cast v0, Landroid/location/LocationManager;
            if-eqz v0, :wazer_fb_null

            const-string v1, "gps"
            invoke-virtual {v0, v1}, Landroid/location/LocationManager;->getLastKnownLocation(Ljava/lang/String;)Landroid/location/Location;
            move-result-object v1
            if-nez v1, :wazer_fb_found

            const-string v1, "network"
            invoke-virtual {v0, v1}, Landroid/location/LocationManager;->getLastKnownLocation(Ljava/lang/String;)Landroid/location/Location;
            move-result-object v1
            if-nez v1, :wazer_fb_found

            const-string v1, "passive"
            invoke-virtual {v0, v1}, Landroid/location/LocationManager;->getLastKnownLocation(Ljava/lang/String;)Landroid/location/Location;
            move-result-object v1
            if-eqz v1, :wazer_fb_null

            :wazer_fb_found
            invoke-virtual {v1}, Landroid/location/Location;->getLatitude()D
            move-result-wide v2
            const-wide v4, 0x412e848000000000L   # 1_000_000.0
            mul-double/2addr v2, v4
            invoke-static {v2, v3}, Ljava/lang/Math;->round(D)J
            move-result-wide v2
            long-to-int v6, v2

            invoke-virtual {v1}, Landroid/location/Location;->getLongitude()D
            move-result-wide v2
            mul-double/2addr v2, v4
            invoke-static {v2, v3}, Ljava/lang/Math;->round(D)J
            move-result-wide v2
            long-to-int v7, v2

            if-nez v6, :wazer_fb_build
            if-nez v7, :wazer_fb_build
            goto :wazer_fb_null

            :wazer_fb_build
            invoke-static {}, $INT_POS->newBuilder()$INT_POS_BUILDER
            move-result-object v0
            invoke-virtual {v0, v6}, $INT_POS_BUILDER->setLatitude(I)$INT_POS_BUILDER
            invoke-virtual {v0, v7}, $INT_POS_BUILDER->setLongitude(I)$INT_POS_BUILDER
            invoke-virtual {v0}, $INT_POS_BUILDER->build()$intPosBuildRet
            move-result-object v0
            check-cast v0, $INT_POS
            return-object v0

            :wazer_fb_null
            const/4 v0, 0x0
            return-object v0

            :wazer_catch_fb
            move-exception v0
            const-string v1, "WazerSaveSpot"
            const-string v2, "Fallback location error"
            invoke-static {v1, v2, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I
            const/4 v0, 0x0
            return-object v0
            """,
        )

        // 5f. wazerGeocode(Context ctx, double lat, double lon) -> String[6]
        // Returns [houseNumber, street, city, state, zip, country] (all non-null) or null on failure.
        // Locals: v0..v7 (8), Params: p0(1), p1..p2(2), p3..p4(2) = 5 => 13 registers total.
        addHelper(
            name = "wazerGeocode",
            params = listOf("Landroid/content/Context;", "D", "D"),
            returnType = "[Ljava/lang/String;",
            registerCount = 13,
            withCatchAll = true,
            body = """
            invoke-static {}, Landroid/location/Geocoder;->isPresent()Z
            move-result v0
            if-eqz v0, :wazer_geo_null

            new-instance v0, Landroid/location/Geocoder;
            invoke-static {}, Ljava/util/Locale;->getDefault()Ljava/util/Locale;
            move-result-object v1
            invoke-direct {v0, p0, v1}, Landroid/location/Geocoder;-><init>(Landroid/content/Context;Ljava/util/Locale;)V
            const/4 v5, 0x1
            move-wide v1, p1
            move-wide v3, p3
            invoke-virtual/range {v0 .. v5}, Landroid/location/Geocoder;->getFromLocation(DDI)Ljava/util/List;
            move-result-object v0
            if-eqz v0, :wazer_geo_null
            invoke-interface {v0}, Ljava/util/List;->isEmpty()Z
            move-result v1
            if-nez v1, :wazer_geo_null

            const/4 v1, 0x0
            invoke-interface {v0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;
            move-result-object v0
            check-cast v0, Landroid/location/Address;
            if-eqz v0, :wazer_geo_null

            const/4 v1, 0x6
            new-array v1, v1, [Ljava/lang/String;
            const-string v2, ""

            # [0] houseNumber
            invoke-virtual {v0}, Landroid/location/Address;->getSubThoroughfare()Ljava/lang/String;
            move-result-object v3
            if-nez v3, :wazer_g0
            move-object v3, v2
            :wazer_g0
            const/4 v4, 0x0
            aput-object v3, v1, v4

            # [1] street
            invoke-virtual {v0}, Landroid/location/Address;->getThoroughfare()Ljava/lang/String;
            move-result-object v3
            if-nez v3, :wazer_g1
            move-object v3, v2
            :wazer_g1
            const/4 v4, 0x1
            aput-object v3, v1, v4

            # [2] city (locality or subAdminArea)
            invoke-virtual {v0}, Landroid/location/Address;->getLocality()Ljava/lang/String;
            move-result-object v3
            if-eqz v3, :wazer_g2_sub
            invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z
            move-result v4
            if-eqz v4, :wazer_g2_ok
            :wazer_g2_sub
            invoke-virtual {v0}, Landroid/location/Address;->getSubAdminArea()Ljava/lang/String;
            move-result-object v3
            if-nez v3, :wazer_g2_ok
            move-object v3, v2
            :wazer_g2_ok
            const/4 v4, 0x2
            aput-object v3, v1, v4

            # [3] state
            invoke-virtual {v0}, Landroid/location/Address;->getAdminArea()Ljava/lang/String;
            move-result-object v3
            if-nez v3, :wazer_g3
            move-object v3, v2
            :wazer_g3
            const/4 v4, 0x3
            aput-object v3, v1, v4

            # [4] zip
            invoke-virtual {v0}, Landroid/location/Address;->getPostalCode()Ljava/lang/String;
            move-result-object v3
            if-nez v3, :wazer_g4
            move-object v3, v2
            :wazer_g4
            const/4 v4, 0x4
            aput-object v3, v1, v4

            # [5] country
            invoke-virtual {v0}, Landroid/location/Address;->getCountryName()Ljava/lang/String;
            move-result-object v3
            if-nez v3, :wazer_g5
            move-object v3, v2
            :wazer_g5
            const/4 v4, 0x5
            aput-object v3, v1, v4

            return-object v1

            :wazer_geo_null
            const/4 v0, 0x0
            return-object v0

            :wazer_catch_geo
            move-exception v0
            const-string v1, "WazerSaveSpot"
            const-string v2, "Geocoder unavailable/failed"
            invoke-static {v1, v2, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I
            const/4 v0, 0x0
            return-object v0
            """,
        )

        // 5g. wazerBuildName(String house, String street, Position$IntPosition pos) -> String
        // Builds "<prefix><house> <street> (HH:mm)" or "<prefix><street> (HH:mm)" or "<prefix>lat, lon (HH:mm)".
        // Locals: v0..v7 (8), Params: p0(1), p1(1), p2(1) = 3 => 11 registers total.
        addHelper(
            name = "wazerBuildName",
            params = listOf("Ljava/lang/String;", "Ljava/lang/String;", INT_POS),
            returnType = "Ljava/lang/String;",
            registerCount = 11,
            withCatchAll = false,
            body = """
            new-instance v0, Ljava/lang/StringBuilder;
            invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V
            const-string v1, "$escapedPrefix"
            invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

            if-eqz p1, :wazer_bn_coords
            invoke-virtual {p1}, Ljava/lang/String;->isEmpty()Z
            move-result v1
            if-nez v1, :wazer_bn_coords

            if-eqz p0, :wazer_bn_street_only
            invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z
            move-result v1
            if-nez v1, :wazer_bn_street_only
            invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
            const-string v1, " "
            invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
            :wazer_bn_street_only
            invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
            goto :wazer_bn_time

            :wazer_bn_coords
            const-wide v4, 0x412e848000000000L   # 1_000_000.0
            const/4 v1, 0x2
            new-array v1, v1, [Ljava/lang/Object;
            invoke-virtual {p2}, $INT_POS->getLatitude()I
            move-result v2
            int-to-double v2, v2
            div-double/2addr v2, v4
            invoke-static {v2, v3}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;
            move-result-object v6
            const/4 v7, 0x0
            aput-object v6, v1, v7
            invoke-virtual {p2}, $INT_POS->getLongitude()I
            move-result v2
            int-to-double v2, v2
            div-double/2addr v2, v4
            invoke-static {v2, v3}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;
            move-result-object v6
            const/4 v7, 0x1
            aput-object v6, v1, v7
            sget-object v2, Ljava/util/Locale;->US:Ljava/util/Locale;
            const-string v3, "%.4f, %.4f"
            invoke-static {v2, v3, v1}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;
            move-result-object v1
            invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

            :wazer_bn_time
            const-string v1, " ("
            invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
            new-instance v1, Ljava/text/SimpleDateFormat;
            const-string v2, "HH:mm"
            invoke-static {}, Ljava/util/Locale;->getDefault()Ljava/util/Locale;
            move-result-object v3
            invoke-direct {v1, v2, v3}, Ljava/text/SimpleDateFormat;-><init>(Ljava/lang/String;Ljava/util/Locale;)V
            new-instance v2, Ljava/util/Date;
            invoke-direct {v2}, Ljava/util/Date;-><init>()V
            invoke-virtual {v1, v2}, Ljava/text/SimpleDateFormat;->format(Ljava/util/Date;)Ljava/lang/String;
            move-result-object v1
            invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
            const-string v1, ")"
            invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

            invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
            move-result-object v0
            return-object v0
            """,
        )

        // 5h. wazerSaveSpotWorker(Object ctxObj) -> V (runs on background thread)
        // Locals: v0..v13 (14), Param: p0 (1) => 15 registers total (all <= 14 < 16).
        addHelper(
            name = "wazerSaveSpotWorker",
            params = listOf("Ljava/lang/Object;"),
            returnType = "V",
            registerCount = 15,
            withCatchAll = true,
            body = """
            check-cast p0, Landroid/content/Context;

            sget-object v0, $FAV_MGR->$FIELD_FAV_INSTANCE:$FAV_MGR
            if-nez v0, :wazer_w_has_fav
            const-string v1, "Waze Favorites not ready"
            invoke-static {p0, v1}, $BX->wazerPostToast(Ljava/lang/Object;Ljava/lang/String;)V
            return-void

            :wazer_w_has_fav
            const/4 v1, 0x0
            const-string v2, ""

            sget-object v12, $LOC_MGR->$FIELD_LAST_POS:$PROVIDER_POS
            if-eqz v12, :wazer_w_check_fallback

            invoke-virtual {v12}, $PROVIDER_POS->getMatcherInfo()$MATCHED_POS
            move-result-object v13
            if-eqz v13, :wazer_w_raw_pos
            invoke-virtual {v13}, $MATCHED_POS->getStreetName()Ljava/lang/String;
            move-result-object v7
            if-eqz v7, :wazer_w_mp_pos
            invoke-virtual {v7}, Ljava/lang/String;->isEmpty()Z
            move-result v8
            if-nez v8, :wazer_w_mp_pos
            move-object v2, v7
            :wazer_w_mp_pos
            invoke-virtual {v13}, $MATCHED_POS->getPosition()$INT_POS
            move-result-object v1
            if-eqz v1, :wazer_w_raw_pos
            invoke-virtual {v1}, $INT_POS->getLatitude()I
            move-result v7
            if-nez v7, :wazer_w_have_pos
            invoke-virtual {v1}, $INT_POS->getLongitude()I
            move-result v7
            if-eqz v7, :wazer_w_raw_pos
            goto :wazer_w_have_pos

            :wazer_w_raw_pos
            invoke-virtual {v12}, $PROVIDER_POS->getPosition()$INT_POS
            move-result-object v1

            :wazer_w_check_fallback
            if-eqz v1, :wazer_w_do_fallback
            invoke-virtual {v1}, $INT_POS->getLatitude()I
            move-result v7
            if-nez v7, :wazer_w_have_pos
            invoke-virtual {v1}, $INT_POS->getLongitude()I
            move-result v7
            if-eqz v7, :wazer_w_do_fallback
            goto :wazer_w_have_pos

            :wazer_w_do_fallback
            invoke-static {p0}, $BX->wazerFallbackLocation(Landroid/content/Context;)$INT_POS
            move-result-object v1
            if-eqz v1, :wazer_w_no_gps

            :wazer_w_have_pos
            # Convert microdegrees int -> double degrees
            invoke-virtual {v1}, $INT_POS->getLatitude()I
            move-result v7
            int-to-double v3, v7
            const-wide v12, 0x412e848000000000L   # 1_000_000.0
            div-double/2addr v3, v12

            invoke-virtual {v1}, $INT_POS->getLongitude()I
            move-result v7
            int-to-double v5, v7
            div-double/2addr v5, v12

            # Reverse geocode (returns String[6] or null)
            invoke-static {p0, v3, v4, v5, v6}, $BX->wazerGeocode(Landroid/content/Context;DD)[Ljava/lang/String;
            move-result-object v7

            const-string v8, ""
            move-object v9, v2
            if-eqz v7, :wazer_w_build_addr
            const/4 v12, 0x0
            aget-object v8, v7, v12
            const/4 v12, 0x1
            aget-object v13, v7, v12
            if-eqz v13, :wazer_w_build_addr
            invoke-virtual {v13}, Ljava/lang/String;->isEmpty()Z
            move-result v12
            if-nez v12, :wazer_w_build_addr
            move-object v9, v13

            :wazer_w_build_addr
            # Build favorite display name in v10
            invoke-static {v8, v9, v1}, $BX->wazerBuildName(Ljava/lang/String;Ljava/lang/String;$INT_POS)Ljava/lang/String;
            move-result-object v10

            # Build Address protobuf in v11
            invoke-static {}, $ADDRESS->newBuilder()$ADDRESS_BUILDER
            move-result-object v11
            invoke-virtual {v11, v8}, $ADDRESS_BUILDER->setHouseNumber(Ljava/lang/String;)$ADDRESS_BUILDER
            invoke-virtual {v11, v9}, $ADDRESS_BUILDER->setStreet(Ljava/lang/String;)$ADDRESS_BUILDER
            if-eqz v7, :wazer_w_empty_geo
            const/4 v12, 0x2
            aget-object v13, v7, v12
            invoke-virtual {v11, v13}, $ADDRESS_BUILDER->setCity(Ljava/lang/String;)$ADDRESS_BUILDER
            const/4 v12, 0x3
            aget-object v13, v7, v12
            invoke-virtual {v11, v13}, $ADDRESS_BUILDER->setState(Ljava/lang/String;)$ADDRESS_BUILDER
            const/4 v12, 0x4
            aget-object v13, v7, v12
            invoke-virtual {v11, v13}, $ADDRESS_BUILDER->setZip(Ljava/lang/String;)$ADDRESS_BUILDER
            const/4 v12, 0x5
            aget-object v13, v7, v12
            invoke-virtual {v11, v13}, $ADDRESS_BUILDER->setCountry(Ljava/lang/String;)$ADDRESS_BUILDER
            goto :wazer_w_finish_addr

            :wazer_w_empty_geo
            const-string v13, ""
            invoke-virtual {v11, v13}, $ADDRESS_BUILDER->setCity(Ljava/lang/String;)$ADDRESS_BUILDER
            invoke-virtual {v11, v13}, $ADDRESS_BUILDER->setState(Ljava/lang/String;)$ADDRESS_BUILDER
            invoke-virtual {v11, v13}, $ADDRESS_BUILDER->setZip(Ljava/lang/String;)$ADDRESS_BUILDER
            invoke-virtual {v11, v13}, $ADDRESS_BUILDER->setCountry(Ljava/lang/String;)$ADDRESS_BUILDER

            :wazer_w_finish_addr
            invoke-virtual {v11}, $ADDRESS_BUILDER->build()$addrBuildRet
            move-result-object v11
            check-cast v11, $ADDRESS

            # Build Place protobuf in v12
            invoke-static {}, $PLACE->newBuilder()$PLACE_BUILDER
            move-result-object v12
            invoke-virtual {v12, v10}, $PLACE_BUILDER->setName(Ljava/lang/String;)$PLACE_BUILDER
            invoke-virtual {v12, v11}, $PLACE_BUILDER->setAddress($ADDRESS)$PLACE_BUILDER
            invoke-virtual {v12, v1}, $PLACE_BUILDER->setPosition($INT_POS)$PLACE_BUILDER
            const-string v13, ""
            invoke-virtual {v12, v13}, $PLACE_BUILDER->setRoutingContext(Ljava/lang/String;)$PLACE_BUILDER
            invoke-virtual {v12, v13}, $PLACE_BUILDER->setVenueId(Ljava/lang/String;)$PLACE_BUILDER
            invoke-virtual {v12, v13}, $PLACE_BUILDER->setVenueContext(Ljava/lang/String;)$PLACE_BUILDER
            invoke-virtual {v12, v13}, $PLACE_BUILDER->setInternalId(Ljava/lang/String;)$PLACE_BUILDER
            invoke-virtual {v12}, $PLACE_BUILDER->build()$placeBuildRet
            move-result-object v12
            check-cast v12, $PLACE

            # Persist to Waze Saved Places via FavoritesNativeManager bridge
            invoke-static {v12, v10}, $FAV_MGR->wazerAddFavorite(${PLACE}Ljava/lang/String;)Z
            move-result v12
            if-nez v12, :wazer_w_saved_ok
            const-string v1, "Waze Favorites not ready"
            invoke-static {p0, v1}, $BX->wazerPostToast(Ljava/lang/Object;Ljava/lang/String;)V
            return-void

            :wazer_w_saved_ok

            const-string v12, "WazerSaveSpot"
            new-instance v13, Ljava/lang/StringBuilder;
            invoke-direct {v13}, Ljava/lang/StringBuilder;-><init>()V
            const-string v8, "Saved: "
            invoke-virtual {v13, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
            invoke-virtual {v13, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
            invoke-virtual {v13}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
            move-result-object v13
            invoke-static {v12, v13}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

            invoke-static {p0, v13}, $BX->wazerPostToast(Ljava/lang/Object;Ljava/lang/String;)V
            return-void

            :wazer_w_no_gps
            const-string v1, "No GPS fix yet"
            invoke-static {p0, v1}, $BX->wazerPostToast(Ljava/lang/Object;Ljava/lang/String;)V
            return-void

            :wazer_catch_worker
            move-exception v0
            const-string v1, "WazerSaveSpot"
            const-string v2, "Failed saving spot"
            invoke-static {v1, v2, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I
            const-string v1, "Could not save spot"
            invoke-static {p0, v1}, $BX->wazerPostToast(Ljava/lang/Object;Ljava/lang/String;)V
            return-void
            """,
        )

        // ---- 6. Hook com.waze.car_lib.q.bx.m(...) right before its return-object ----
        val mapStripMethod = bxClass.methods.firstOrNull { method ->
            val params = method.parameterTypes.map(CharSequence::toString)
            method.returnType == ACTION_STRIP &&
                params.size == 9 &&
                params[0] == "Landroid/content/Context;" &&
                params[1] == "Z" &&
                params[2] == "Z"
        } ?: throw PatchException(
            "saveSpotPatch: mapActionStrip builder (Context, Z, Z, 6x lambda)ActionStrip missing on $BX"
        )

        val stripImpl = mapStripMethod.implementation
            ?: throw PatchException("saveSpotPatch: $BX->${mapStripMethod.name} has no body")
        val stripInstructions = stripImpl.instructions.toList()
        val retIdx = stripInstructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
        if (retIdx < 0) {
            throw PatchException("saveSpotPatch: $BX->${mapStripMethod.name} has no return-object")
        }
        val retReg = (stripInstructions[retIdx] as OneRegisterInstruction).registerA
        val localCount = stripImpl.registerCount - mapStripMethod.parameterTypes.size
        if (localCount < 4) {
            throw PatchException(
                "saveSpotPatch: $BX->${mapStripMethod.name} has only $localCount locals (need >= 4)"
            )
        }

        // Insert return hook BEFORE entry hook so retIdx doesn't shift.
        // Using invoke-static/range avoids any 4-bit register ceiling and touches zero scratch registers.
        mapStripMethod.addInstructions(
            retIdx,
            """
            invoke-static/range {v$retReg .. v$retReg}, $BX->wazerInjectSaveSpot($ACTION_STRIP)$ACTION_STRIP
            move-result-object v$retReg
            """.trimIndent(),
        )
        mapStripMethod.addInstructions(
            0,
            "invoke-static/range {p0 .. p2}, $BX->wazerBeginStrip(Landroid/content/Context;ZZ)V",
        )

        println(
            "saveSpotPatch: Android Auto Save Spot button hooked into $BX->${mapStripMethod.name} " +
                "(prefix='$prefix', whenFull=$whenFull, addFav=$favSuperType->${addFavMethod.name})"
        )
    }
}
