package dev.vtsal.blinkitlit.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private const val BMAP = "Lcom/blinkit/commons/ui/base/gms/BMapView;"
private const val CRYSTAL = "Lcom/blinkit/commons/ui/base/gms/CrystalMapFragment;"
private const val GOOGLE = "Lcom/google/android/gms/maps/g;"
private const val BRIDGE = "Ldev/vtsal/blinkitlit/extension/OsmMapBridge;"

private const val TRACKING_UI = "Ldev/vtsal/blinkitlit/extension/DeliveryTrackingUi;"
private object TrackingMapBind : Fingerprint(
    definingClass = "Lcom/blinkit/commons/ui/ui/snippets/crystalMapSnippetV2/CrystalMapSnippetV2VH;", name = "setData",
    parameters = listOf("Lcom/blinkit/commons/ui/ui/snippets/crystalMapSnippetV2/CrystalMapSnippetV2Data;"), returnType = "V")
private object TrackingResponse : Fingerprint(
    definingClass = "Lcom/blinkit/quickdelivery/quickDeliveryCrystalPage/view/d;", name = "invoke",
    parameters = listOf("Ljava/lang/Object;"), returnType = "Ljava/lang/Object;")

// CW tracking has a separate response pipeline from CrystalFragmentV3.
private const val CW_VM = "Lcom/blinkit/commonwidgetized/ui/ui/viewmodel/CwViewModel;"
private const val CW_PAGE = "Lcom/blinkit/commonwidgetized/ui/models/page/response/CwPageResponse;"
private const val REQUEST = "Lcom/blinkit/commons/core/loadingoverlays/ApiRequestType;"
private const val PROMO_POLICY = "Ldev/vtsal/blinkitlit/extension/DeliveryPromotionPolicy;"
private object CwTrackResponse : Fingerprint(definingClass = CW_VM, name = "GA",
    parameters = listOf(REQUEST, "Lcom/blinkit/commons/core/models/ApiParams;", CW_PAGE, "Lkotlin/coroutines/d;"),
    returnType = "Ljava/lang/Object;")
private object CwTrackCachedResponse : Fingerprint(definingClass = CW_VM, name = "NA",
    parameters = listOf("Lcom/blinkit/commons/core/services/api/interfaces/d;", REQUEST, CW_PAGE),
    returnType = "V")
private object CwTrackViewResponse : Fingerprint(definingClass = CW_VM, name = "RA",
    parameters = listOf(CW_PAGE, REQUEST, "Lcom/blinkit/commons/core/viewmodel/b;"),
    returnType = "Lkotlin/Unit;")

private const val LEGACY = "Lcom/blinkit/consumerapp/ui/screens/address/map/MapFragment;"
private object LegacyMapReady : Fingerprint(
    definingClass = "Lcom/blinkit/commons/ui/base/gms/e;", name = "a",
    parameters = listOf(GOOGLE), returnType = "V")
private object LegacyMapBind : Fingerprint(definingClass = LEGACY, name = "g4",
    parameters = listOf("Landroid/os/Bundle;"), returnType = "V")
private object LegacyMapCreate : Fingerprint(
    definingClass = LEGACY, name = "l3",
    parameters = listOf("Landroid/os/Bundle;"), returnType = "V")

private const val LATLNG = "Lcom/google/android/gms/maps/model/LatLng;"
private const val CAMERA = "Lcom/google/android/gms/maps/model/CameraPosition;"
private object LegacyCameraMove : Fingerprint(definingClass = LEGACY, name = "w4",
    parameters = listOf(LATLNG, "F"), returnType = "V")
private object LegacyCameraRead : Fingerprint(definingClass = LEGACY, name = "p4",
    parameters = listOf("I"), returnType = CAMERA)
private object LegacyCameraIdle : Fingerprint(
    definingClass = "Lcom/blinkit/consumerapp/ui/screens/address/map/f;", name = "f",
    parameters = emptyList(), returnType = "V")
private object LegacyConfirm : Fingerprint(definingClass = LEGACY, name = "n4",
    parameters = emptyList(), returnType = "V")

private const val SNIPPET = "Lcom/blinkit/commons/ui/ui/snippets/mapSnippet/MapSnippetVH;"
private const val SNIPPET_DATA = "Lcom/blinkit/commons/ui/ui/snippets/mapSnippet/MapSnippetData;"
private const val MODERN = "Lcom/blinkit/commons/ui/ui/customviews/AddressMapView;"
private const val MARKER = "Lcom/blinkit/commons/ui/base/data/MarkerData;"
private const val ADDRESS_CW = "Lcom/blinkit/quickdelivery/ui/screens/address/map/views/AddressMapCwFragment;"
private object AddressPageAction : Fingerprint(definingClass = ADDRESS_CW, name = "Y4",
    parameters = listOf("Ljava/lang/Object;"), returnType = "Z")
private object AddressPageBind : Fingerprint(definingClass = ADDRESS_CW, name = "Q4",
    parameters = listOf("Landroid/os/Bundle;"), returnType = "V")
private object AddressPageChildren : Fingerprint(definingClass = ADDRESS_CW, name = "I4",
    parameters = listOf("Landroid/os/Bundle;"), returnType = "V")
private object ModernMove : Fingerprint(definingClass = MODERN, name = "g",
    parameters = listOf("Ljava/lang/Double;", "Ljava/lang/Double;", "F"), returnType = "V")
private object ModernMoveWithAction : Fingerprint(definingClass = MODERN, name = "c",
    parameters = listOf("Ljava/lang/Double;", "Ljava/lang/Double;", "F", "Lcom/blinkit/commonwidgetized/ui/ui/view/fragment/e;"), returnType = "F")
private object ModernPin : Fingerprint(definingClass = MODERN, name = "setPinMarker",
    parameters = listOf(MARKER), returnType = "V")
private object ModernListener : Fingerprint(definingClass = MODERN, name = "setDragListener",
    parameters = listOf("Lcom/blinkit/commons/ui/ui/customviews/h;"), returnType = "V")
private object ModernInteraction : Fingerprint(definingClass = MODERN, name = "setMapInteractionEnabled",
    parameters = listOf("Z"), returnType = "V")
private object ModernIdle : Fingerprint(definingClass = MODERN, name = "setupCameraListeners\$lambda\$1",
    parameters = listOf(MODERN), returnType = "V")
private object ModernZoom : Fingerprint(definingClass = MODERN, name = "getCurrentZoomLevel",
    parameters = emptyList(), returnType = "Ljava/lang/Float;")
private object MapSnippetBind : Fingerprint(definingClass = SNIPPET, name = "setData",
    parameters = listOf(SNIPPET_DATA), returnType = "V")
private object CrystalCreate : Fingerprint(definingClass = CRYSTAL, name = "onCreateView",
    parameters = listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;"),
    returnType = "Landroid/view/View;")
private object NativeMapAttached : Fingerprint(definingClass = BMAP, name = "onAttachedToWindow",
    parameters = emptyList(), returnType = "V")
private object NativeMapData : Fingerprint(definingClass = BMAP, name = "setData",
    parameters = listOf("Lcom/blinkit/commons/ui/base/data/MapData;"), returnType = "V")
private object ChatMapReady : Fingerprint(
    definingClass = "Lcom/zomato/chatsdk/location/ui/a;", name = "a",
    parameters = listOf(GOOGLE), returnType = "V")
private object NativeMapReady : Fingerprint(definingClass = BMAP, name = "U0",
    parameters = listOf(BMAP, GOOGLE), returnType = "V")
private object CrystalReady : Fingerprint(definingClass = CRYSTAL, name = "a",
    parameters = listOf(GOOGLE), returnType = "V")

private object OsmAssets {
    fun install() {
        for (name in listOf("index.html", "map.js", "maplibre-gl.js", "maplibre-gl.css", "LICENSE.txt")) {
            checkNotNull(OsmAssets::class.java.getResourceAsStream("/blinkit/osm/$name")) {
                "Missing packaged map asset: $name"
            }.use { source ->
                val dest = resourceFile("assets/vtsal_osm/$name", copy = false)
                dest.parentFile?.mkdirs()
                dest.outputStream().use { source.copyTo(it) }
            }
        }
    }
}

@Suppress("unused")
val openStreetMap = patch(
    name = "Fix maps (Lit)",
    description = "Displays OpenStreetMap-based maps, smooths delivery tracking, and removes tracking promotions while keeping native controls.",
    default = true
) {
    compatibleWith(Compatibility(name = "Blinkit Lit", packageName = "com.grofers.customerapp.lit",
        apkFileType = ApkFileType.APK, appIconColor = 0xF8CB46,
        targets = listOf(AppTarget(version = "18.49.1",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 280180491), isExperimental = false))))
    extendWith("extensions/extension.mpe")
    execute {
        // Chat owns a MapView subclass. Pass the exact view and native map
        // after its own initialization, without touching the send operation.
        val chat = ChatMapReady.method
        val slot = checkNotNull(chat.implementation).instructions.withIndex().single { (_, ins) ->
            val f = (ins as? ReferenceInstruction)?.reference as? FieldReference
            ins.opcode == Opcode.IPUT_OBJECT && f?.definingClass ==
                "Lcom/zomato/chatsdk/location/ui/ChatCustomMapView;" && f.type == GOOGLE
        }
        val pair = slot.value as TwoRegisterInstruction
        chat.addInstructions(slot.index + 1, "invoke-static {v${pair.registerB}, v${pair.registerA}}, $BRIDGE->attachChat(Ljava/lang/Object;Ljava/lang/Object;)V")
        val view = NativeMapReady.method
        val fragment = CrystalReady.method
        // Exact classes, method descriptors, flags and registers from build 280180491.
        check(view.accessFlags == 0x19 && view.implementation?.registerCount == 6)
        check(fragment.accessFlags == 0x11 && fragment.implementation?.registerCount == 7)
        view.addInstructions(0, "invoke-static/range {p0 .. p1}, $BRIDGE->attachView(Ljava/lang/Object;Ljava/lang/Object;)V")
        fragment.addInstructions(0, "invoke-static/range {p0 .. p1}, $BRIDGE->attachFragment(Ljava/lang/Object;Ljava/lang/Object;)V")
        // Legacy address screen owns a separate MapView (b2) and map (T1).
        // e.a is a shared callback: instrument ONLY the verified T1 field store,
        // not the other switch branches. Original code-unit 203, v6 -> v5.T1.
        val ready = LegacyMapReady.method
        check(ready.accessFlags == 0x11 && ready.implementation?.registerCount == 7)
        val site = checkNotNull(ready.implementation).instructions.withIndex().single { (_, i) ->
            val ref = (i as? ReferenceInstruction)?.reference as? FieldReference
            i.opcode == Opcode.IPUT_OBJECT && ref?.definingClass == LEGACY &&
                ref.name == "U1" && ref.type == GOOGLE
        }
        val store = site.value as TwoRegisterInstruction
        check(store.registerA == 6 && store.registerB == 5)
        ready.addInstructions(site.index + 1,
            "invoke-static {v5, v6}, $BRIDGE->attachLegacy(Ljava/lang/Object;Ljava/lang/Object;)V")
        // Also observe the view creation, covering delayed map-ready delivery.
        val create = LegacyMapCreate.method
        check(create.accessFlags == 0x11 && create.implementation?.registerCount == 7)
        val end = checkNotNull(create.implementation).instructions.withIndex()
            .single { it.value.opcode == Opcode.RETURN_VOID }.index
        create.addInstructions(end,
            "invoke-static/range {p0 .. p0}, $BRIDGE->observeLegacy(Ljava/lang/Object;)V")
        // S3 installs b2 into the actual screen hierarchy; Y2 creates it earlier.
        val bind = LegacyMapBind.method
        check(bind.accessFlags == 0x11 && bind.implementation?.registerCount == 28)
        bind.addInstructions(0, "invoke-static/range {p0 .. p0}, $BRIDGE->rebindLegacy(Ljava/lang/Object;)V")
        // Address selection must not rely on a frozen Google camera. Capture
        // genuine app-selected coordinates; stock movement remains as fallback.
        val move = LegacyCameraMove.method
        check(move.accessFlags == 0x11 && move.implementation?.registerCount == 8)
        move.addInstructions(0, "invoke-static/range {p0 .. p2}, $BRIDGE->legacyMove(Ljava/lang/Object;Ljava/lang/Object;F)V")
        val read = LegacyCameraRead.method
        check(read.accessFlags == 0x11 && read.implementation?.registerCount == 8)
        read.addInstructions(0, """
            invoke-static {p0}, $BRIDGE->legacyCamera(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v0
            if-eqz v0, :stock_camera
            check-cast v0, $CAMERA
            return-object v0
            :stock_camera
            nop
        """.trimIndent())
        val idle = LegacyCameraIdle.method
        check(idle.accessFlags == 1 && idle.implementation?.registerCount == 16)
        idle.addInstructions(0, """
            invoke-static/range {p0 .. p0}, $BRIDGE->suppressLegacyIdle(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :stock_idle
            return-void
            :stock_idle
            nop
        """.trimIndent())
        val confirm = LegacyConfirm.method
        check(confirm.accessFlags == 0x11 && confirm.implementation?.registerCount == 9)
        confirm.addInstructions(0, """
            invoke-static {p0}, $BRIDGE->allowLegacyConfirm(Ljava/lang/Object;)Z
            move-result v0
            if-nez v0, :stock_confirm
            return-void
            :stock_confirm
            nop
        """.trimIndent())
        // Shared map widgets may be reused or rebound without a second
        // map-ready callback. Observe their original attachment and data bind.
        val attached = NativeMapAttached.method
        check(attached.accessFlags == 0x11 && attached.implementation?.registerCount == 4)
        attached.addInstructions(0,
            "invoke-static/range {p0 .. p0}, $BRIDGE->observeView(Ljava/lang/Object;)V")
        val data = NativeMapData.method
        check(data.accessFlags == 1 && data.implementation?.registerCount == 27)
        data.addInstructions(0,
            "invoke-static/range {p0 .. p1}, $BRIDGE->bindMapData(Ljava/lang/Object;Ljava/lang/Object;)V")
        // MapSnippetData includes a separate draggable marker not present in MapData.
        val snippet = MapSnippetBind.method
        check(snippet.accessFlags == 1 && snippet.implementation?.registerCount == 51)
        snippet.addInstructions(0,
            "invoke-static/range {p0 .. p1}, $BRIDGE->bindMapSnippet(Ljava/lang/Object;Ljava/lang/Object;)V")
        // CrystalMapFragment creates a view before a Google map may be ready.
        val crystalCreate = CrystalCreate.method
        check(crystalCreate.accessFlags == 0x11 && crystalCreate.implementation?.registerCount == 7)
        crystalCreate.addInstructions(0,
            "invoke-static/range {p0 .. p0}, $BRIDGE->observeCrystal(Ljava/lang/Object;)V")
        // The server-driven address screen is distinct from MapFragment.
        // Observe its genuine native camera targets, pin and interaction policy.
        listOf(ModernMove.method to 7, ModernMoveWithAction.method to 10).forEach { (m, regs) ->
            check(m.accessFlags == 0x11 && m.implementation?.registerCount == regs)
            m.addInstructions(0, "invoke-static/range {p0 .. p3}, $BRIDGE->modernMove(Ljava/lang/Object;Ljava/lang/Double;Ljava/lang/Double;F)V")
        }
        val modernPin = ModernPin.method
        check(modernPin.accessFlags == 0x12 && modernPin.implementation?.registerCount == 5)
        modernPin.addInstructions(0, "invoke-static {p0,p1}, $BRIDGE->modernPin(Ljava/lang/Object;Ljava/lang/Object;)V")
        val modernListener = ModernListener.method
        check(modernListener.accessFlags == 0x12 && modernListener.implementation?.registerCount == 4)
        modernListener.addInstructions(0, "invoke-static {p0,p1}, $BRIDGE->modernListener(Ljava/lang/Object;Ljava/lang/Object;)V")
        val interaction = ModernInteraction.method
        check(interaction.accessFlags == 0x11 && interaction.implementation?.registerCount == 2)
        interaction.addInstructions(0, "invoke-static {p0,p1}, $BRIDGE->modernInteraction(Ljava/lang/Object;Z)V")
        // Replace exactly the two verified camera reads in AddressMapView,
        // not GoogleMap globally. The wrapper uses the stock map unless a
        // scoped native idle callback is reading our settled selection.
        val modernIdle = ModernIdle.method
        val modernZoom = ModernZoom.method
        listOf(Triple(modernIdle,0x1a,9),Triple(modernZoom,0x11,1)).forEach { (m, flags, regs) ->
            check(m.accessFlags == flags && m.implementation?.registerCount == regs)
            val impl = checkNotNull(m.implementation)
            val code = impl.instructions.toList()
            val hit = code.withIndex().single { (_,i) ->
                val ref = (i as? ReferenceInstruction)?.reference as? MethodReference
                i.opcode == Opcode.INVOKE_VIRTUAL && ref?.definingClass == GOOGLE &&
                    ref.name == "h" && ref.parameterTypes.isEmpty() && ref.returnType == CAMERA
            }
            val invoke = hit.value as FiveRegisterInstruction
            check(invoke.registerCount == 1 && invoke.registerC == 0)
            check(code[hit.index+1].opcode == Opcode.MOVE_RESULT_OBJECT &&
                (code[hit.index+1] as OneRegisterInstruction).registerA == 0)
            impl.replaceInstruction(hit.index, BuilderInstruction35c(Opcode.INVOKE_STATIC, 1, 0, 0, 0, 0, 0,
                ImmutableMethodReference(BRIDGE, "modernCameraForMap", listOf("Ljava/lang/Object;"), "Ljava/lang/Object;")))
            m.addInstructions(hit.index+2, "check-cast v0, $CAMERA")
        }
        // Original idle reads the native camera only after the GoogleMap
        // null check. Supply the actual settled OSM camera before that check,
        // keeping the stock listener, drag-end actions and model validation.
        // In build 280180491 the binding read at code unit 5 follows h==1;
        // the camera result joins at the IF_EQZ at unit 22.
        val idleImpl = checkNotNull(modernIdle.implementation)
        val idleCode = idleImpl.instructions.toList()
        val bindingRead = idleCode.withIndex().first { (_, i) ->
            val ref = (i as? ReferenceInstruction)?.reference as? FieldReference
            i.opcode == Opcode.IGET_OBJECT && ref?.definingClass == MODERN &&
                ref.name == "a" && ref.type == "Lcom/blinkit/commons/ui/databinding/a;"
        }.index
        val cameraRead = idleCode.withIndex().single { (_, i) ->
            val ref = (i as? ReferenceInstruction)?.reference as? MethodReference
            i.opcode == Opcode.INVOKE_STATIC && ref?.definingClass == BRIDGE &&
                ref.name == "modernCameraForMap"
        }.index
        val join = cameraRead + 3
        check(idleCode[join].opcode == Opcode.IF_EQZ &&
            (idleCode[join] as OneRegisterInstruction).registerA == 0)
        val joinLabel = idleImpl.newLabelForIndex(join)
        // v1 is null on the stock path, and must be initialized on ours too.
        modernIdle.addInstructions(bindingRead, """
            invoke-static/range {p0 .. p0}, $BRIDGE->modernSelectedCamera(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v0
            check-cast v0, $CAMERA
            const/4 v1, 0x0
        """.trimIndent())
        idleImpl.addInstruction(bindingRead + 4, BuilderInstruction21t(Opcode.IF_NEZ, 0, joinLabel))
        val zoomRead = idleImpl.instructions.withIndex().single { (_, i) ->
            val ref = (i as? ReferenceInstruction)?.reference as? MethodReference
            i.opcode == Opcode.INVOKE_VIRTUAL && ref?.definingClass == MODERN &&
                ref.name == "getCurrentZoomLevel" && ref.returnType == "Ljava/lang/Float;"
        }
        val zoomInvoke = zoomRead.value as FiveRegisterInstruction
        check(zoomInvoke.registerCount == 1 && zoomInvoke.registerC == 8)
        idleImpl.replaceInstruction(zoomRead.index, BuilderInstruction35c(Opcode.INVOKE_STATIC, 1, 8, 0, 0, 0, 0,
            ImmutableMethodReference(BRIDGE, "modernSelectedZoom", listOf("Ljava/lang/Object;"), "Ljava/lang/Float;")))
        modernIdle.addInstructions(0, """
            invoke-static/range {p0 .. p0}, $BRIDGE->suppressModernIdle(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :stock_modern_idle
            return-void
            :stock_modern_idle
            nop
        """.trimIndent())
        // The saved-address review can be initialized entirely by the
        // parent page model, without an independent MoveToMapCoordinate action.
        // A4 has a live view binding, t4 installs AddressDetailsCwFragment.
        val page = AddressPageBind.method
        check(page.accessFlags == 0x11 && page.implementation?.registerCount == 9)
        page.addInstructions(0, "invoke-static/range {p0 .. p0}, $BRIDGE->bindAddressPage(Ljava/lang/Object;)V")
        val children = AddressPageChildren.method
        check(children.accessFlags == 0x11 && children.implementation?.registerCount == 9)
        children.addInstructions(0, "invoke-static/range {p0 .. p0}, $BRIDGE->bindAddressPage(Ljava/lang/Object;)V")
        // J4 receives SetMapConfigAction before storing its runnable in
        // BMapView.a1 and testing the Google-loaded flag BMapView.g.
        // Observe the original action; do not change the flag or run its queue.
        val action = AddressPageAction.method
        check(action.accessFlags == 0x11 && action.implementation?.registerCount == 10)
        val originalActionCode = checkNotNull(action.implementation).instructions.toList()
        check(originalActionCode.any { instruction ->
            val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            instruction.opcode == Opcode.IGET_BOOLEAN && field?.definingClass == BMAP &&
                field.name == "g" && field.type == "Z"
        })
        action.addInstructions(0, "invoke-static/range {p0 .. p1}, $BRIDGE->captureAddressAction(Ljava/lang/Object;Ljava/lang/Object;)V")
        // Tracking-only native model and observer hooks, before the stock bind.
        TrackingMapBind.method.addInstructions(0,
            "invoke-static/range {p0 .. p1}, $TRACKING_UI->cleanMapSnippet(Ljava/lang/Object;Ljava/lang/Object;)V")
        TrackingResponse.method.addInstructions(0, """
            invoke-static/range {p0 .. p1}, $TRACKING_UI->filterObserver(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object p1
        """.trimIndent())
        // The helper checks the actual CwTrackOrderViewModel class first.
        // Keep all non-tracking view models and normal response processing intact.
        listOf(Triple(CwTrackResponse.method,5,3), Triple(CwTrackCachedResponse.method,10,3),
               Triple(CwTrackViewResponse.method,4,1)).forEach { (m, regs, pageRegister) ->
            check(m.accessFlags == 1 && m.implementation?.registerCount == regs)
            m.addInstructions(0,
                "invoke-static {p0,p$pageRegister}, $PROMO_POLICY->filterCwPage(Ljava/lang/Object;Ljava/lang/Object;)V")
        }
        OsmAssets.install()
    }
}
