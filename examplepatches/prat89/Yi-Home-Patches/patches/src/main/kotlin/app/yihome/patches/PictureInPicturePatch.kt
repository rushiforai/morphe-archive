package app.yihome.patches

import app.morphe.patcher.patch.*
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableField
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import org.w3c.dom.Element
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.writer.io.MemoryDataStore
import com.android.tools.smali.dexlib2.writer.pool.DexPool
import java.io.ByteArrayInputStream

private const val SETTINGS = "Lcom/ants360/yicamera/account/activity/AppSettingActivity;"
private const val NS = "http://schemas.android.com/apk/res/android"
private const val TAG = "yi_home_patch_pip"
private const val INIT = "yiPatchInitPip"
private const val SWITCH = "Lcom/xiaoyi/base/view/zjSwitch;"
private const val LABEL = "Lcom/xiaoyi/base/view/LabelLayout;"
private const val SWITCH_TAG = "yi_home_patch_pip_switch"
private const val CLICK = "yiPatchTogglePip"
private const val PREFS = "yi_home_patch_preferences"
private const val KEY = "pip_enabled"
private const val BASE = "Lcom/xiaoyi/base/ui/BaseActivity;"
private const val CLASSIC = "Lcom/ants360/yicamera/activity/camera/PlayerActivity;"
private const val ALT = "Lcom/xiaoyi/yiplayer/ui/PlayerActivity;"
private const val FRAGMENT = "Lcom/ants360/yicamera/fragment/CameraPlayerFragment;"
private const val CONTAINER = "Lcom/ants360/yicamera/fragment/PlayerContainerFragment;"
private const val CLASSIC_V2 = "Lcom/ants360/yicamera/fragment/CameraPlayerV2Fragment;"
private const val NORMALIZE_OVERLAY = "yiPatchNormalizePipOverlay"
private const val SNAPSHOT = "yiPatchPipLayout"
private const val ENTRY_ORIENTATION = "yiPatchPipEntryOrientation"
private const val ACTIVE = "yiPatchPipEntered"
private const val DEFERRED = "yiPatchPipDeferredPause"
private const val ENTER = "yiPatchEnterPip"
private const val COMPACT = "yiPatchCompactPip"
private const val RESTORE = "yiPatchRestorePip"
private const val SAVE = "yiPatchSavePipView"
private const val PAUSE = "yiPatchPipPause"
private const val STOP = "yiPatchPipStop"
private const val PIP_PARAMS = "Landroid/view/ViewGroup$" + "LayoutParams;"
private const val PIP_RESTORE_TASK = "Lapp/yihome/extension/PipLayoutRestore;"
private const val CAPTURE = "yiPatchCapturePipLayout"
private const val QUEUE_RESTORE = "yiPatchQueuePipRestore"
private const val RESET = "yiPatchPipReset"
private const val GUARD = "Lapp/yihome/extension/PipVisibilityGuard;"
private const val OBSERVER = "yiPatchPipObserver"
private const val LISTENER = "yiPatchPipListener"
private const val GUARD_FRAME = "yiPatchPipGuardFrame"
private const val ATTACH_GUARD = "yiPatchAttachPipGuard"
private const val DETACH_GUARD = "yiPatchDetachPipGuard"
private const val VTO = "Landroid/view/ViewTreeObserver;"
private const val PRE_DRAW = "Landroid/view/ViewTreeObserver$" + "OnPreDrawListener;"

val pictureInPicturePatch = patch(
    name = "Picture-in-Picture",
    description = "Adds an optional native Picture-in-Picture mode for single-camera preview (Android 8+).",
    default = true,
) {
    category("\u200BVideo & Playback")
    compatibleWith(homeUiCompatibility)
    extendWith { pipLayoutRestoreExtension() }
    execute {
        val owner = mutableClassDefBy(SETTINGS)
        if (owner.methods.any { it.name == INIT }) throw PatchException("[YI PiP] Duplicate setting")
        addMorpheSettingsRows(MorpheSettingRow(TAG, "Picture-in-Picture"))

        fun method(definingClass: String, name: String, params: List<String>, registers: Int, body: String): MutableMethod {
            val result = MutableMethod(ImmutableMethod(
                definingClass, name, params.map { ImmutableMethodParameter(it, emptySet(), null) },
                "V", 1, emptySet(), emptySet(),
                ImmutableMethodImplementation(registers,
                    listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)), emptyList(), emptyList())
            ))
            result.addInstructionsWithLabels(0, body.trimIndent())
            return result
        }
        val setup = method(SETTINGS, INIT, emptyList(), 6, """
            sget v0, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
            const/16 v1, 0x1a
            if-lt v0, v1, :done
            invoke-virtual {p0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;
            move-result-object v0
            invoke-virtual {v0}, Landroid/view/Window;->getDecorView()Landroid/view/View;
            move-result-object v0
            const-string/jumbo v1, "$TAG"
            invoke-virtual {v0, v1}, Landroid/view/View;->findViewWithTag(Ljava/lang/Object;)Landroid/view/View;
            move-result-object v0
            if-eqz v0, :done
            check-cast v0, $LABEL
            invoke-virtual {v0}, $LABEL->getIndicatorView()Landroid/view/View;
            move-result-object v3
            instance-of v1, v3, $SWITCH
            if-eqz v1, :done
            check-cast v3, $SWITCH
            const-string/jumbo v1, "$SWITCH_TAG"
            invoke-virtual {v3, v1}, Landroid/view/View;->setTag(Ljava/lang/Object;)V
            const-string/jumbo v1, "Picture-in-Picture"
            invoke-virtual {v3, v1}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V
            const-string/jumbo v1, "$PREFS"
            const/4 v2, 0x0
            invoke-virtual {p0, v1, v2}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
            move-result-object v1
            const-string/jumbo v2, "$KEY"
            const/4 v4, 0x0
            invoke-interface {v1, v2, v4}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z
            move-result v1
            invoke-virtual {v3, v1}, $SWITCH->setChecked(Z)V
            const/4 v1, 0x0
            invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V
            invoke-virtual {p0}, $SETTINGS->$MORPHE_SETTINGS_SHOW()V
            :done
            nop
        """)
        val switchOwner = mutableClassDefBy(SWITCH)
        val touch = switchOwner.methods.singleOrNull {
            it.name == "onTouchEvent" && it.parameterTypes.joinToString("") == "Landroid/view/MotionEvent;" && it.returnType == "Z"
        } ?: throw PatchException("[YI PiP] Native switch touch handler missing")
        val touchIns = touch.implementation!!.instructions
        val checkedSites = touchIns.withIndex().filter { (_, instruction) ->
            val ref = (instruction as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference
                as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
            instruction.opcode == Opcode.INVOKE_VIRTUAL && ref?.definingClass == SWITCH &&
                ref.name == "setChecked" && ref.parameterTypes.joinToString("") == "Z" && ref.returnType == "V"
        }
        if (touch.implementation!!.registerCount != 3 || touchIns.size !in 17..22 ||
            checkedSites.size != 1 || switchOwner.methods.any { it.name == CLICK })
            throw PatchException("[YI PiP] Unexpected native switch structure")
        val click = method(SWITCH, CLICK, emptyList(), 5, """
            const-string/jumbo v0, "$SWITCH_TAG"
            invoke-virtual {p0}, Landroid/view/View;->getTag()Ljava/lang/Object;
            move-result-object v1
            invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :done
            invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;
            move-result-object v0
            const-string/jumbo v1, "$PREFS"
            const/4 v2, 0x0
            invoke-virtual {v0, v1, v2}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
            move-result-object v0
            invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${'$'}Editor;
            move-result-object v0
            const-string/jumbo v1, "$KEY"
            invoke-virtual {p0}, $SWITCH->c()Z
            move-result v2
            invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences${'$'}Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences${'$'}Editor;
            move-result-object v0
            invoke-interface {v0}, Landroid/content/SharedPreferences${'$'}Editor;->apply()V
            :done
            nop
        """)
        owner.methods.add(setup)
        switchOwner.methods.add(click)
        touch.addInstructions(checkedSites.single().index + 1, "invoke-virtual {p0}, $SWITCH->$CLICK()V")
        // Hook the single onCreate call to initView rather than a return target
        // inside initView. This avoids a branch skipping the injected call.
        val create = owner.methods.singleOrNull {
            it.name == "onCreate" && it.parameterTypes.joinToString("") == "Landroid/os/Bundle;" && it.returnType == "V"
        } ?: throw PatchException("[YI PiP] App Settings onCreate missing")
        val createIns = create.implementation!!.instructions
        val sites = createIns.withIndex().filter { (_, instruction) ->
            val ref = (instruction as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference
                as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
            instruction.opcode == Opcode.INVOKE_DIRECT && ref?.definingClass == SETTINGS &&
                ref.name == "initView" && ref.parameterTypes.isEmpty() && ref.returnType == "V"
        }
        if (create.implementation!!.registerCount != 2 || createIns.size !in 19..24 || sites.size != 1)
            throw PatchException("[YI PiP] Unexpected onCreate shape")
        create.addInstructions(sites.single().index + 1, "invoke-virtual {p0}, $SETTINGS->$INIT()V")
        // Enable the platform mode only on the two single-camera activities and their
        // landscape variants. Preserve existing manifest flags and class names.
        val players = linkedMapOf(
            CLASSIC to "Lcom/xiaoyi/base/BaseMainActivity;",
            ALT to BASE,
        )
        val manifestNames = (players.keys + listOf(
            "Lcom/ants360/yicamera/activity/camera/LandscapePlayerActivity;",
            "Lcom/ants360/yicamera/activity/camera/LandscapePlayerNewActivity;"
        )).map { it.removePrefix("L").removeSuffix(";").replace('/', '.') }.toSet()
        document("AndroidManifest.xml").use { doc ->
            val activities = doc.getElementsByTagName("activity")
            val found = mutableSetOf<String>()
            for (i in 0 until activities.length) {
                val a = activities.item(i) as Element
                val name = a.getAttributeNS(NS, "name")
                if (name !in manifestNames) continue
                found.add(name)
                a.setAttributeNS(NS, "android:supportsPictureInPicture", "true")
                a.setAttributeNS(NS, "android:resizeableActivity", "true")
                val flags = a.getAttributeNS(NS, "configChanges").split('|').filter { it.isNotBlank() }.toMutableSet()
                flags.addAll(listOf("orientation", "screenSize", "smallestScreenSize", "screenLayout", "keyboardHidden"))
                a.setAttributeNS(NS, "android:configChanges", flags.joinToString("|"))
            }
            if (found != manifestNames) throw PatchException("[YI PiP] Missing player activity: ${manifestNames - found}")
        }

        // Use the existing YI drawable and native control layout. No new resource ID.
        for ((layout, controlId) in listOf(
            "fragment_camera_player" to "btnFullScreen",
            "fragment_player" to "tvCameraFullscreen",
            "fragment_player_ball_camera" to "tvCameraFullscreen",
        )) {
            document("res/layout/$layout.xml").use { doc ->
                val nodes = doc.getElementsByTagName("*")
                val full = (0 until nodes.length).mapNotNull { nodes.item(it) as? Element }
                    .singleOrNull { it.getAttributeNS(NS, "id").substringAfterLast('/') == controlId }
                    ?: throw PatchException("[YI PiP] Missing fullscreen control: $layout")
                val button = full.cloneNode(true) as Element
                button.removeAttributeNS(NS, "id")
                button.setAttributeNS(NS, "android:tag", "yi_home_patch_pip_button")
                button.setAttributeNS(NS, "android:visibility", "gone")
                button.setAttributeNS(NS, "android:contentDescription", "Picture-in-Picture")
                button.setAttributeNS(NS, "android:onClick", "yiPatchPipClick")
                button.setAttributeNS(NS, "android:clickable", "true")
                // Player controls are white over live video in both themes. Force Dark
                // can otherwise recolor this white vector as a black icon/background.
                button.setAttributeNS(NS, "android:forceDarkAllowed", "false")
                if (full.tagName == "ImageButton") {
                    button.removeAttributeNS(NS, "src")
                    button.setAttributeNS(NS, "android:background", "@drawable/ic_pip")
                    button.setAttributeNS(NS, "android:backgroundTint", "#FFFFFFFF")
                    button.setAttributeNS(NS, "android:backgroundTintMode", "src_in")
                } else {
                    button.setAttributeNS(NS, "android:src", "@drawable/ic_pip")
                    button.setAttributeNS(NS, "android:tint", "#FFFFFFFF")
                    button.setAttributeNS(NS, "android:tintMode", "src_in")
                }
                val streamButton = (0 until nodes.length).mapNotNull { nodes.item(it) as? Element }
                    .singleOrNull { it.getAttributeNS(NS, "tag") == "yi_home_stream_info_$controlId" }
                full.parentNode.insertBefore(button, streamButton ?: full)
                // The stock suspend control uses an overlay permission, not native PiP.
                // Keep its original callback and visibility rules when native PiP is off.
                val nativeIds = if (layout == "fragment_camera_player") setOf("imageSuspend")
                    else setOf("tvCameraSuspend", "tvCameraSuspendLand")
                val native = (0 until nodes.length).mapNotNull { nodes.item(it) as? Element }
                    .filter { it.getAttributeNS(NS, "id").substringAfterLast('/') in nativeIds }
                if (native.size != nativeIds.size) throw PatchException("[YI PiP] Stock overlay controls missing: $layout")
                for (stock in native) {
                    stock.setAttributeNS(NS, "android:forceDarkAllowed", "false")
                    if (stock.tagName == "ImageButton") {
                        stock.setAttributeNS(NS, "android:backgroundTint", "#FFFFFFFF")
                        stock.setAttributeNS(NS, "android:backgroundTintMode", "src_in")
                    } else {
                        stock.setAttributeNS(NS, "android:tint", "#FFFFFFFF")
                        stock.setAttributeNS(NS, "android:tintMode", "src_in")
                    }
                }
            }
        }

        // Per-activity state, not static. Avoid reparenting/removing the video view:
        // detaching a SurfaceView/GL renderer can destroy its decoding surface.
        val baseOwner = mutableClassDefBy(BASE)
        val fragment = mutableClassDefBy(FRAGMENT)
        fun field(cls: String, name: String, type: String, access: Int) {
            val target = mutableClassDefBy(cls)
            if (target.fields.any { it.name == name }) throw PatchException("[YI PiP] Duplicate field $name")
            val f = MutableField(ImmutableField(cls, name, type, access, null, emptySet(), emptySet()))
            target.fields.add(f)
            target.instanceFields.add(f)
        }
        field(BASE, SNAPSHOT, "Ljava/util/HashMap;", 2)
        field(BASE, OBSERVER, VTO, 2)
        field(BASE, LISTENER, GUARD, 2)
        field(BASE, ENTRY_ORIENTATION, "I", 2)
        field(BASE, ACTIVE, "Z", 1)
        field(FRAGMENT, DEFERRED, "Z", 2)

        // PiP's visibility snapshot must not preserve a transient playback shade.
        // Classic Live and SD playback use the same native CameraPlayerFragment.
        // Resolve the original toggle and its fields before adding the guarded
        // close-only path; never invoke its show branch or change playback state.
        val dismissToggle = resolveUi(FRAGMENT, "M8", 6, 2)
        val toggleFields = dismissToggle.implementation!!.instructions.mapNotNull {
            (it as? ReferenceInstruction)?.reference as? FieldReference
        }.filter { it.definingClass == FRAGMENT }.map { it.name }.toSet()
        if (!toggleFields.containsAll(setOf("S0", "l3", "i3")))
            throw PatchException("[YI PiP] Unexpected classic overlay toggle")
        val classicOwner = mutableClassDefBy(CLASSIC)
        val containerOwner = mutableClassDefBy(CONTAINER)
        for ((cls, name, type) in listOf(
            Triple(CLASSIC, "q", CONTAINER),
            Triple(CONTAINER, "W", CLASSIC_V2),
            Triple(FRAGMENT, "o0", "I"),
            Triple(FRAGMENT, "S0", "Landroid/widget/ImageButton;"),
            Triple(FRAGMENT, "l3", "Landroid/view/View;"),
            Triple(FRAGMENT, "i3", "Landroid/widget/ImageView;"),
            Triple(FRAGMENT, "m3", "Landroid/widget/ImageView;"),
            Triple(FRAGMENT, "G", "Z"),
            Triple(FRAGMENT, "z", "Lcom/ants360/yicamera/bean/DeviceInfo;"),
        )) {
            if (mutableClassDefBy(cls).fields.none { it.name == name && it.type == type })
                throw PatchException("[YI PiP] Classic overlay field missing: $cls->$name")
        }
        if (fragment.methods.none {
                it.name == "B7" && it.parameterTypes.isEmpty() && it.returnType == "Z" && it.accessFlags == 1
            }) throw PatchException("[YI PiP] Classic recording predicate missing")

        fragment.methods.add(method(FRAGMENT, NORMALIZE_OVERLAY, emptyList(), 4, """
            invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->isAdded()Z
            move-result v0
            if-eqz v0, :done
            invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->isHidden()Z
            move-result v0
            if-nez v0, :done
            invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->getView()Landroid/view/View;
            move-result-object v0
            if-eqz v0, :done
            # Native state 3 is playing, including SD playback. Do not dismiss
            # a real play/resume prompt, connection/error state, or recording UI.
            iget v0, p0, $FRAGMENT->o0:I
            const/4 v1, 0x3
            if-ne v0, v1, :done
            invoke-virtual {p0}, $FRAGMENT->B7()Z
            move-result v0
            if-nez v0, :done
            iget-object v0, p0, $FRAGMENT->z:Lcom/ants360/yicamera/bean/DeviceInfo;
            if-eqz v0, :done
            iget-object v0, p0, $FRAGMENT->l3:Landroid/view/View;
            if-eqz v0, :done
            invoke-virtual {v0}, Landroid/view/View;->getVisibility()I
            move-result v1
            if-nez v1, :done
            iget-object v2, p0, $FRAGMENT->i3:Landroid/widget/ImageView;
            if-eqz v2, :done
            invoke-virtual {v2}, Landroid/view/View;->getVisibility()I
            move-result v1
            if-nez v1, :done
            iget-object v1, p0, $FRAGMENT->S0:Landroid/widget/ImageButton;
            if-eqz v1, :done
            invoke-virtual {v1}, Landroid/view/View;->getVisibility()I
            move-result v1
            if-eqz v1, :stale_shade
            # The stock toggle hides the overlay when S0 is not visible.
            invoke-direct {p0}, $FRAGMENT->M8()V
            goto :done
            :stale_shade
            # Native lifecycle already restored the normal toolbar. Calling
            # M8 now would reopen the overlay; hide only its stale views.
            const/16 v1, 0x8
            invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V
            invoke-virtual {v2, v1}, Landroid/view/View;->setVisibility(I)V
            iget-boolean v0, p0, $FRAGMENT->G:Z
            if-eqz v0, :done
            iget-object v0, p0, $FRAGMENT->m3:Landroid/widget/ImageView;
            if-eqz v0, :done
            invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V
            :done
            nop
        """))
        // Access each private field from its declaring class, rather than
        // reflecting into the activity or selecting arbitrary child fragments.
        containerOwner.methods.add(method(CONTAINER, NORMALIZE_OVERLAY, emptyList(), 2, """
            iget-object v0, p0, $CONTAINER->W:$CLASSIC_V2
            if-eqz v0, :done
            invoke-virtual {v0}, $FRAGMENT->$NORMALIZE_OVERLAY()V
            :done
            nop
        """))
        classicOwner.methods.add(method(CLASSIC, "yiPatchNormalizeClassicPipOverlay", emptyList(), 2, """
            iget-object v0, p0, $CLASSIC->q:$CONTAINER
            if-eqz v0, :done
            invoke-virtual {v0}, $CONTAINER->$NORMALIZE_OVERLAY()V
            :done
            nop
        """))
        baseOwner.methods.add(method(BASE, NORMALIZE_OVERLAY, emptyList(), 2, """
            instance-of v0, p0, $CLASSIC
            if-eqz v0, :done
            move-object v0, p0
            check-cast v0, $CLASSIC
            invoke-virtual {v0}, $CLASSIC->yiPatchNormalizeClassicPipOverlay()V
            :done
            nop
        """))

        // Copy the actual layout subtype, not a width/height/margin approximation.
        // Unknown subclasses are left unchanged rather than losing custom rules.
        val copy = MutableMethod(ImmutableMethod(BASE, "yiPatchCopyPipParams",
            listOf(ImmutableMethodParameter(PIP_PARAMS, emptySet(), null)), PIP_PARAMS, 9,
            emptySet(), emptySet(), ImmutableMethodImplementation(4,
                listOf(com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0)), emptyList(), emptyList())))
        copy.addInstructionsWithLabels(0, """
            if-eqz p0, :none
            invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;
            move-result-object v2
            ${listOf("RelativeLayout", "FrameLayout", "LinearLayout").mapIndexed { i, name ->
                val type = "Landroid/widget/$name" + "$" + "LayoutParams;"
                """
                const-class v1, $type
                if-ne v2, v1, :next_$i
                move-object v1, p0
                check-cast v1, $type
                ${copyPlayerLayoutParams(type, "v0", "v1")}
                return-object v0
                :next_$i
                nop
                """.trimIndent()
            }.joinToString("\n")}
            :none
            const/4 v0, 0x0
            nop
        """.trimIndent())
        baseOwner.methods.add(copy)

        // Object[] = visibility, typed layout copy (or null), parent, sibling alpha (or null).
        // Never set alpha on the renderer or its ancestor path.
        baseOwner.methods.add(method(BASE, SAVE, listOf("Landroid/view/View;", "Z"), 9, """
            iget-object v0, p0, $BASE->$SNAPSHOT:Ljava/util/HashMap;
            if-eqz v0, :done
            invoke-virtual {v0, p1}, Ljava/util/HashMap;->containsKey(Ljava/lang/Object;)Z
            move-result v1
            if-nez v1, :done
            const/4 v1, 0x4
            new-array v1, v1, [Ljava/lang/Object;
            invoke-virtual {p1}, Landroid/view/View;->getVisibility()I
            move-result v2
            invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
            move-result-object v2
            const/4 v3, 0x0
            aput-object v2, v1, v3
            if-eqz p2, :alpha
            invoke-virtual {p1}, Landroid/view/View;->getLayoutParams()$PIP_PARAMS
            move-result-object v2
            invoke-static {v2}, $BASE->yiPatchCopyPipParams($PIP_PARAMS)$PIP_PARAMS
            move-result-object v2
            const/4 v3, 0x1
            aput-object v2, v1, v3
            goto :parent
            :alpha
            invoke-virtual {p1}, Landroid/view/View;->getAlpha()F
            move-result v2
            invoke-static {v2}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;
            move-result-object v2
            const/4 v3, 0x3
            aput-object v2, v1, v3
            :parent
            invoke-virtual {p1}, Landroid/view/View;->getParent()Landroid/view/ViewParent;
            move-result-object v2
            const/4 v3, 0x2
            aput-object v2, v1, v3
            invoke-virtual {v0, p1, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            :done
            nop
        """))

        // Capture while the full-size window still owns its original layout.
        // Save the real GL child as well as each ancestor up to (not including) content.
        baseOwner.methods.add(method(BASE, CAPTURE, emptyList(), 8, """
            const v0, 0x7f0a19d9
            invoke-virtual {p0, v0}, Landroid/app/Activity;->findViewById(I)Landroid/view/View;
            move-result-object v0
            if-eqz v0, :done
            const v1, 0x1020002
            invoke-virtual {p0, v1}, Landroid/app/Activity;->findViewById(I)Landroid/view/View;
            move-result-object v1
            if-eqz v1, :done
            new-instance v2, Ljava/util/HashMap;
            invoke-direct {v2}, Ljava/util/HashMap;-><init>()V
            iput-object v2, p0, $BASE->$SNAPSHOT:Ljava/util/HashMap;
            invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;
            move-result-object v2
            invoke-virtual {v2}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;
            move-result-object v2
            iget v2, v2, Landroid/content/res/Configuration;->orientation:I
            iput v2, p0, $BASE->$ENTRY_ORIENTATION:I
            const/4 v6, 0x1
            instance-of v2, v0, Landroid/view/ViewGroup;
            if-eqz v2, :path
            move-object v2, v0
            check-cast v2, Landroid/view/ViewGroup;
            invoke-virtual {v2}, Landroid/view/ViewGroup;->getChildCount()I
            move-result v3
            const/4 v4, 0x0
            :surface_loop
            if-ge v4, v3, :path
            invoke-virtual {v2, v4}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;
            move-result-object v5
            instance-of v5, v5, Lcom/xiaomi/fastvideo/VideoGlSurfaceView;
            if-nez v5, :save_surface
            invoke-virtual {v2, v4}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;
            move-result-object v5
            instance-of v5, v5, Lcom/xiaomi/fastvideo/VideoGlTextureView;
            if-eqz v5, :next_surface
            :save_surface
            invoke-virtual {v2, v4}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;
            move-result-object v5
            invoke-virtual {p0, v5, v6}, $BASE->$SAVE(Landroid/view/View;Z)V
            :next_surface
            add-int/lit8 v4, v4, 0x1
            goto :surface_loop
            :path
            if-eq v0, v1, :done
            invoke-virtual {v0}, Landroid/view/View;->getParent()Landroid/view/ViewParent;
            move-result-object v2
            instance-of v3, v2, Landroid/view/ViewGroup;
            if-eqz v3, :done
            invoke-virtual {p0, v0, v6}, $BASE->$SAVE(Landroid/view/View;Z)V
            move-object v0, v2
            check-cast v0, Landroid/view/View;
            goto :path
            :done
            nop
        """))

        baseOwner.methods.add(method(BASE, RESTORE, emptyList(), 9, """
            invoke-virtual {p0}, $BASE->$DETACH_GUARD()V
            iget-object v0, p0, $BASE->$SNAPSHOT:Ljava/util/HashMap;
            if-eqz v0, :done
            const/4 v1, 0x0
            iput-object v1, p0, $BASE->$SNAPSHOT:Ljava/util/HashMap;
            const/4 v1, 0x0
            iput v1, p0, $BASE->$ENTRY_ORIENTATION:I
            invoke-virtual {v0}, Ljava/util/HashMap;->entrySet()Ljava/util/Set;
            move-result-object v0
            invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;
            move-result-object v0
            :next
            invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z
            move-result v1
            if-eqz v1, :done
            invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;
            move-result-object v1
            check-cast v1, Ljava/util/Map${'$'}Entry;
            invoke-interface {v1}, Ljava/util/Map${'$'}Entry;->getKey()Ljava/lang/Object;
            move-result-object v2
            check-cast v2, Landroid/view/View;
            invoke-interface {v1}, Ljava/util/Map${'$'}Entry;->getValue()Ljava/lang/Object;
            move-result-object v1
            check-cast v1, [Ljava/lang/Object;
            invoke-virtual {v2}, Landroid/view/View;->getParent()Landroid/view/ViewParent;
            move-result-object v3
            if-eqz v3, :next
            const/4 v4, 0x2
            aget-object v4, v1, v4
            if-ne v3, v4, :next
            const/4 v3, 0x0
            aget-object v4, v1, v3
            check-cast v4, Ljava/lang/Integer;
            invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I
            move-result v4
            invoke-virtual {v2, v4}, Landroid/view/View;->setVisibility(I)V
            const/4 v3, 0x3
            aget-object v4, v1, v3
            if-eqz v4, :layout
            check-cast v4, Ljava/lang/Float;
            invoke-virtual {v4}, Ljava/lang/Float;->floatValue()F
            move-result v4
            invoke-virtual {v2, v4}, Landroid/view/View;->setAlpha(F)V
            :layout
            const/4 v3, 0x1
            aget-object v3, v1, v3
            check-cast v3, $PIP_PARAMS
            if-eqz v3, :next
            invoke-virtual {v2, v3}, Landroid/view/View;->setLayoutParams($PIP_PARAMS)V
            invoke-virtual {v2}, Landroid/view/View;->requestLayout()V
            goto :next
            :done
            nop
        """))

        // Native frame callbacks can make previously hidden controls visible again.
        // Keep only the saved non-renderer sibling layers transparent while Android
        // actually owns the PiP window. Do not touch Android's separate PiP menu.
        baseOwner.methods.add(method(BASE, GUARD_FRAME, emptyList(), 8, """
            invoke-virtual {p0}, Landroid/app/Activity;->isInPictureInPictureMode()Z
            move-result v0
            if-eqz v0, :done
            iget-object v0, p0, $BASE->$SNAPSHOT:Ljava/util/HashMap;
            if-eqz v0, :done
            invoke-virtual {v0}, Ljava/util/HashMap;->entrySet()Ljava/util/Set;
            move-result-object v0
            invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;
            move-result-object v0
            :next
            invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z
            move-result v1
            if-eqz v1, :done
            invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;
            move-result-object v1
            check-cast v1, Ljava/util/Map${'$'}Entry;
            invoke-interface {v1}, Ljava/util/Map${'$'}Entry;->getKey()Ljava/lang/Object;
            move-result-object v2
            check-cast v2, Landroid/view/View;
            invoke-interface {v1}, Ljava/util/Map${'$'}Entry;->getValue()Ljava/lang/Object;
            move-result-object v1
            check-cast v1, [Ljava/lang/Object;
            const/4 v3, 0x3
            aget-object v3, v1, v3
            if-eqz v3, :next
            invoke-virtual {v2}, Landroid/view/View;->getParent()Landroid/view/ViewParent;
            move-result-object v3
            if-eqz v3, :next
            const/4 v4, 0x2
            aget-object v4, v1, v4
            if-ne v3, v4, :next
            invoke-virtual {v2}, Landroid/view/View;->getAlpha()F
            move-result v3
            const/4 v4, 0x0
            cmpl-float v5, v3, v4
            if-eqz v5, :next
            invoke-virtual {v2, v4}, Landroid/view/View;->setAlpha(F)V
            goto :next
            :done
            nop
        """))
        baseOwner.methods.add(method(BASE, DETACH_GUARD, emptyList(), 5, """
            iget-object v0, p0, $BASE->$LISTENER:$GUARD
            if-eqz v0, :done
            iget-object v1, p0, $BASE->$OBSERVER:$VTO
            if-eqz v1, :current
            invoke-virtual {v1}, $VTO->isAlive()Z
            move-result v2
            if-eqz v2, :current
            invoke-virtual {v1, v0}, $VTO->removeOnPreDrawListener($PRE_DRAW)V
            :current
            invoke-virtual {p0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;
            move-result-object v2
            invoke-virtual {v2}, Landroid/view/Window;->getDecorView()Landroid/view/View;
            move-result-object v2
            invoke-virtual {v2}, Landroid/view/View;->getViewTreeObserver()$VTO
            move-result-object v2
            if-eq v1, v2, :clear
            invoke-virtual {v2}, $VTO->isAlive()Z
            move-result v3
            if-eqz v3, :clear
            invoke-virtual {v2, v0}, $VTO->removeOnPreDrawListener($PRE_DRAW)V
            :clear
            const/4 v0, 0x0
            iput-object v0, p0, $BASE->$LISTENER:$GUARD
            iput-object v0, p0, $BASE->$OBSERVER:$VTO
            :done
            nop
        """))
        baseOwner.methods.add(method(BASE, ATTACH_GUARD, emptyList(), 5, """
            iget-object v0, p0, $BASE->$SNAPSHOT:Ljava/util/HashMap;
            if-eqz v0, :done
            invoke-virtual {p0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;
            move-result-object v0
            invoke-virtual {v0}, Landroid/view/Window;->getDecorView()Landroid/view/View;
            move-result-object v0
            invoke-virtual {v0}, Landroid/view/View;->getViewTreeObserver()$VTO
            move-result-object v0
            invoke-virtual {v0}, $VTO->isAlive()Z
            move-result v1
            if-eqz v1, :done
            iget-object v1, p0, $BASE->$OBSERVER:$VTO
            if-ne v0, v1, :attach
            iget-object v1, p0, $BASE->$LISTENER:$GUARD
            if-nez v1, :done
            :attach
            invoke-virtual {p0}, $BASE->$DETACH_GUARD()V
            new-instance v1, $GUARD
            invoke-direct {v1, p0}, $GUARD-><init>($BASE)V
            invoke-virtual {v0, v1}, $VTO->addOnPreDrawListener($PRE_DRAW)V
            iput-object v0, p0, $BASE->$OBSERVER:$VTO
            iput-object v1, p0, $BASE->$LISTENER:$GUARD
            :done
            nop
        """))

        // Restore on the next UI frame, after the exit/configuration callbacks.
        // A task bound to the exact snapshot cannot restore a later PiP session.
        baseOwner.methods.add(method(BASE, QUEUE_RESTORE, emptyList(), 5, """
            iget-object v0, p0, $BASE->$SNAPSHOT:Ljava/util/HashMap;
            if-eqz v0, :done
            invoke-virtual {p0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;
            move-result-object v1
            invoke-virtual {v1}, Landroid/view/Window;->getDecorView()Landroid/view/View;
            move-result-object v1
            new-instance v2, $PIP_RESTORE_TASK
            invoke-direct {v2, p0, v0}, $PIP_RESTORE_TASK-><init>(${BASE}Ljava/util/HashMap;)V
            invoke-virtual {v1, v2}, Landroid/view/View;->postOnAnimation(Ljava/lang/Runnable;)V
            :done
            nop
        """))
        // A compact PiP window can report a landscape configuration regardless of
        // the device orientation. Only compare the full-window configurations at
        // entry and after exit. Restrict the new replay to the verified classic
        // player; keep the alternate player's proven v0.1.39 restore path.
        baseOwner.methods.add(renderingMethod(BASE, "yiPatchPipOrientationChanged", listOf("I"), "Z", 4, 1, """
            instance-of v0, p0, $CLASSIC
            if-eqz v0, :no
            const/4 v0, 0x1
            const/4 v1, 0x2
            if-eq p1, v0, :valid
            if-ne p1, v1, :no
            :valid
            iget v0, p0, $BASE->$ENTRY_ORIENTATION:I
            if-eq v0, p1, :no
            const/4 v1, 0x1
            if-eq v0, v1, :yes
            const/4 v1, 0x2
            if-ne v0, v1, :no
            :yes
            const/4 v0, 0x1
            return v0
            :no
            const/4 v0, 0x0
        """))
        // Keep the classic fragment's fullscreen rotation state (including the
        // optional overlay patch's saved portrait layout) untouched during PiP.
        // The pending snapshot also covers the short exit/configuration race.
        baseOwner.methods.add(renderingMethod(BASE, "yiPatchPipLayoutPending", listOf("Landroid/app/Activity;"), "Z", 2, 9, """
            instance-of v0, p0, $CLASSIC
            if-eqz v0, :no
            check-cast p0, $BASE
            iget-object v0, p0, $BASE->$SNAPSHOT:Ljava/util/HashMap;
            if-eqz v0, :no
            const/4 v0, 0x1
            return v0
            :no
            const/4 v0, 0x0
        """))
        val classicOrientation = fragment.methods.singleOrNull {
            it.name == "C6" && it.parameterTypes.joinToString("") == "Landroid/content/res/Configuration;" && it.returnType == "V"
        } ?: throw PatchException("[YI PiP] Classic orientation dispatcher missing")
        val classicOrientationBody = classicOrientation.implementation!!
        val classicOrientationRefs = classicOrientationBody.instructions.mapNotNull {
            (it as? ReferenceInstruction)?.reference as? MethodReference
        }
        if (classicOrientation.accessFlags != 2 || classicOrientationBody.registerCount != 3 ||
            classicOrientationRefs.map { it.name } != listOf("G8", "H8"))
            throw PatchException("[YI PiP] Unexpected classic orientation dispatcher")
        classicOrientation.addInstructionsWithLabels(0, """
            invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->getActivity()Landroidx/fragment/app/FragmentActivity;
            move-result-object v0
            invoke-static {v0}, $BASE->yiPatchPipLayoutPending(Landroid/app/Activity;)Z
            move-result v0
            if-eqz v0, :native
            return-void
            :native
            nop
        """.trimIndent())
        // If Android delivers the final fullscreen configuration before the
        // queued restore runs, restore BEFORE the native callback. This avoids
        // replaying the callback or overwriting the freshly calculated layout.
        baseOwner.methods.add(method(BASE, "yiPatchRestoreBeforePipConfig", listOf("Landroid/content/res/Configuration;"), 4, """
            iget-object v0, p0, $BASE->$SNAPSHOT:Ljava/util/HashMap;
            if-eqz v0, :done
            iget-boolean v0, p0, $BASE->$ACTIVE:Z
            if-nez v0, :done
            invoke-virtual {p0}, Landroid/app/Activity;->isInPictureInPictureMode()Z
            move-result v0
            if-nez v0, :done
            iget v0, p1, Landroid/content/res/Configuration;->orientation:I
            invoke-virtual {p0, v0}, $BASE->yiPatchPipOrientationChanged(I)Z
            move-result v0
            if-eqz v0, :done
            invoke-virtual {p0}, $BASE->$RESTORE()V
            invoke-virtual {p0}, $BASE->$NORMALIZE_OVERLAY()V
            invoke-virtual {p0}, $BASE->yiPatchPipButton()V
            :done
            nop
        """))
        baseOwner.methods.add(method(BASE, "yiPatchCompletePipRestore", listOf("Ljava/util/HashMap;"), 6, """
            iget-object v0, p0, $BASE->$SNAPSHOT:Ljava/util/HashMap;
            if-ne v0, p1, :done
            invoke-virtual {p0}, Landroid/app/Activity;->isInPictureInPictureMode()Z
            move-result v0
            if-nez v0, :done
            iget-boolean v0, p0, $BASE->$ACTIVE:Z
            if-nez v0, :done
            invoke-virtual {p0}, Landroid/app/Activity;->isFinishing()Z
            move-result v0
            if-nez v0, :done
            invoke-virtual {p0}, Landroid/app/Activity;->isDestroyed()Z
            move-result v0
            if-nez v0, :done
            invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;
            move-result-object v1
            invoke-virtual {v1}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;
            move-result-object v1
            iget v0, v1, Landroid/content/res/Configuration;->orientation:I
            invoke-virtual {p0, v0}, $BASE->yiPatchPipOrientationChanged(I)Z
            move-result v2
            invoke-virtual {p0}, $BASE->$RESTORE()V
            if-eqz v2, :button
            # Android may have delivered this orientation while still in PiP.
            # Reuse the stock Activity/fragment dispatch once, only now that
            # the original layout has been restored and its snapshot cleared.
            invoke-virtual {p0, v1}, Landroid/app/Activity;->onConfigurationChanged(Landroid/content/res/Configuration;)V
            :button
            invoke-virtual {p0}, $BASE->$NORMALIZE_OVERLAY()V
            invoke-virtual {p0}, $BASE->yiPatchPipButton()V
            :done
            nop
        """))

        // Keep the original video hierarchy and let the platform resize it.
        // Only the primary renderer (the same ID in both original player layouts)
        // is targeted. Do not change overlays inside the renderer itself.
        baseOwner.methods.add(method(BASE, COMPACT, emptyList(), 10, """
            const v0, 0x7f0a19d9
            invoke-virtual {p0, v0}, Landroid/app/Activity;->findViewById(I)Landroid/view/View;
            move-result-object v0
            if-eqz v0, :done
            const v1, 0x1020002
            invoke-virtual {p0, v1}, Landroid/app/Activity;->findViewById(I)Landroid/view/View;
            move-result-object v1
            if-eqz v1, :done
            iget-object v2, p0, $BASE->$SNAPSHOT:Ljava/util/HashMap;
            if-eqz v2, :done
            :path
            if-eq v0, v1, :done
            invoke-virtual {v0}, Landroid/view/View;->getParent()Landroid/view/ViewParent;
            move-result-object v2
            instance-of v3, v2, Landroid/view/ViewGroup;
            if-eqz v3, :done
            check-cast v2, Landroid/view/ViewGroup;
            iget-object v3, p0, $BASE->$SNAPSHOT:Ljava/util/HashMap;
            invoke-virtual {v3, v0}, Ljava/util/HashMap;->containsKey(Ljava/lang/Object;)Z
            move-result v3
            if-eqz v3, :done
            invoke-virtual {v0}, Landroid/view/View;->getLayoutParams()$PIP_PARAMS
            move-result-object v3
            invoke-static {v3}, $BASE->yiPatchCopyPipParams($PIP_PARAMS)$PIP_PARAMS
            move-result-object v3
            if-eqz v3, :siblings
            const/4 v4, -0x1
            iput v4, v3, Landroid/view/ViewGroup${'$'}LayoutParams;->width:I
            iput v4, v3, Landroid/view/ViewGroup${'$'}LayoutParams;->height:I
            instance-of v4, v3, Landroid/view/ViewGroup${'$'}MarginLayoutParams;
            if-eqz v4, :apply
            move-object v4, v3
            check-cast v4, Landroid/view/ViewGroup${'$'}MarginLayoutParams;
            const/4 v5, 0x0
            iput v5, v4, Landroid/view/ViewGroup${'$'}MarginLayoutParams;->topMargin:I
            :apply
            invoke-virtual {v0, v3}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup${'$'}LayoutParams;)V
            :siblings
            invoke-virtual {v2}, Landroid/view/ViewGroup;->getChildCount()I
            move-result v3
            const/4 v4, 0x0
            :child
            if-ge v4, v3, :parent
            invoke-virtual {v2, v4}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;
            move-result-object v5
            if-eq v5, v0, :skip
            if-eqz v5, :skip
            invoke-virtual {v5}, Landroid/view/View;->getId()I
            move-result v6
            const v7, 0x7f0a0a06
            if-eq v6, v7, :skip
            const v7, 0x7f0a0a07
            if-eq v6, v7, :skip
            const v7, 0x7f0a0a84
            if-eq v6, v7, :skip
            const v7, 0x7f0a1095
            if-eq v6, v7, :skip
            const v7, 0x7f0a0e21
            if-eq v6, v7, :skip
            const v7, 0x7f0a103a
            if-eq v6, v7, :skip
            const v7, 0x7f0a0b6c
            if-eq v6, v7, :skip
            const v7, 0x7f0a0a93
            if-eq v6, v7, :skip
            const v7, 0x7f0a0b3b
            if-eq v6, v7, :skip
            const v7, 0x7f0a0b51
            if-eq v6, v7, :skip
            const v7, 0x7f0a05c6
            if-eq v6, v7, :skip
            const v7, 0x7f0a05c0
            if-eq v6, v7, :skip
            const v7, 0x7f0a05c2
            if-eq v6, v7, :skip
            const v7, 0x7f0a16ea
            if-eq v6, v7, :skip
            const v7, 0x7f0a16c2
            if-eq v6, v7, :skip
            const v7, 0x7f0a0bba
            if-eq v6, v7, :skip
            const v7, 0x7f0a1721
            if-eq v6, v7, :skip
            const v7, 0x7f0a1630
            if-eq v6, v7, :skip
            const v7, 0x7f0a1631
            if-eq v6, v7, :skip
            const v7, 0x7f0a08d1
            if-eq v6, v7, :skip
            const v7, 0x7f0a0906
            if-eq v6, v7, :skip
            const v7, 0x7f0a1766
            if-eq v6, v7, :skip
            const/4 v6, 0x0
            invoke-virtual {p0, v5, v6}, $BASE->$SAVE(Landroid/view/View;Z)V
            const/4 v6, 0x0
            invoke-virtual {v5, v6}, Landroid/view/View;->setAlpha(F)V
            const/16 v6, 0x8
            invoke-virtual {v5, v6}, Landroid/view/View;->setVisibility(I)V
            :skip
            add-int/lit8 v4, v4, 0x1
            goto :child
            :parent
            move-object v0, v2
            goto :path
            :done
            nop
        """))

        baseOwner.methods.add(method(BASE, ENTER, emptyList(), 9, """
            sget v0, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
            const/16 v1, 0x1a
            if-lt v0, v1, :done
            invoke-virtual {p0}, Landroid/app/Activity;->isFinishing()Z
            move-result v0
            if-nez v0, :done
            invoke-virtual {p0}, Landroid/app/Activity;->isInPictureInPictureMode()Z
            move-result v0
            if-nez v0, :done
            invoke-virtual {p0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;
            move-result-object v0
            const-string/jumbo v1, "android.software.picture_in_picture"
            invoke-virtual {v0, v1}, Landroid/content/pm/PackageManager;->hasSystemFeature(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :done
            const-string/jumbo v0, "$PREFS"
            const/4 v1, 0x0
            invoke-virtual {p0, v0, v1}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
            move-result-object v0
            const-string/jumbo v2, "$KEY"
            invoke-interface {v0, v2, v1}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z
            move-result v0
            if-eqz v0, :done
            const-string/jumbo v0, "appops"
            invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;
            move-result-object v0
            if-eqz v0, :done
            check-cast v0, Landroid/app/AppOpsManager;
            const-string/jumbo v1, "android:picture_in_picture"
            invoke-static {}, Landroid/os/Process;->myUid()I
            move-result v2
            invoke-virtual {p0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;
            move-result-object v3
            invoke-virtual {v0, v1, v2, v3}, Landroid/app/AppOpsManager;->checkOpNoThrow(Ljava/lang/String;ILjava/lang/String;)I
            move-result v0
            if-nez v0, :done
            const v0, 0x7f0a19d9
            invoke-virtual {p0, v0}, Landroid/app/Activity;->findViewById(I)Landroid/view/View;
            move-result-object v0
            if-eqz v0, :done
            invoke-virtual {v0}, Landroid/view/View;->isShown()Z
            move-result v1
            if-eqz v1, :done
            instance-of v1, v0, Lcom/xiaoyi/camera/sdk/AntsVideoPlayer3;
            if-eqz v1, :player4
            move-object v1, v0
            check-cast v1, Lcom/xiaoyi/camera/sdk/AntsVideoPlayer3;
            invoke-virtual {v1}, Lcom/xiaoyi/camera/sdk/AntsVideoPlayer3;->getLastAvframe()Lcom/tutk/IOTC/AVFrame;
            move-result-object v1
            goto :frame
            :player4
            instance-of v1, v0, Lcom/xiaoyi/camera/sdk/AntsVideoPlayer4;
            if-eqz v1, :done
            move-object v1, v0
            check-cast v1, Lcom/xiaoyi/camera/sdk/AntsVideoPlayer4;
            invoke-virtual {v1}, Lcom/xiaoyi/camera/sdk/AntsVideoPlayer4;->getLastAvframe()Lcom/tutk/IOTC/AVFrame;
            move-result-object v1
            :frame
            if-eqz v1, :done
            const v1, 0x7f0a0a06
            invoke-virtual {p0, v1}, Landroid/app/Activity;->findViewById(I)Landroid/view/View;
            move-result-object v1
            if-eqz v1, :gate0
            invoke-virtual {v1}, Landroid/view/View;->isShown()Z
            move-result v2
            if-nez v2, :done
            :gate0
            const v1, 0x7f0a0a84
            invoke-virtual {p0, v1}, Landroid/app/Activity;->findViewById(I)Landroid/view/View;
            move-result-object v1
            if-eqz v1, :gate1
            invoke-virtual {v1}, Landroid/view/View;->isShown()Z
            move-result v2
            if-nez v2, :done
            :gate1
            const v1, 0x7f0a1095
            invoke-virtual {p0, v1}, Landroid/app/Activity;->findViewById(I)Landroid/view/View;
            move-result-object v1
            if-eqz v1, :gate2
            invoke-virtual {v1}, Landroid/view/View;->isShown()Z
            move-result v2
            if-nez v2, :done
            :gate2
            const v1, 0x7f0a0e21
            invoke-virtual {p0, v1}, Landroid/app/Activity;->findViewById(I)Landroid/view/View;
            move-result-object v1
            if-eqz v1, :gate3
            invoke-virtual {v1}, Landroid/view/View;->isShown()Z
            move-result v2
            if-nez v2, :done
            :gate3
            const v1, 0x7f0a0b6c
            invoke-virtual {p0, v1}, Landroid/app/Activity;->findViewById(I)Landroid/view/View;
            move-result-object v1
            if-eqz v1, :gate4
            invoke-virtual {v1}, Landroid/view/View;->isShown()Z
            move-result v2
            if-nez v2, :done
            :gate4
            const v1, 0x7f0a0a93
            invoke-virtual {p0, v1}, Landroid/app/Activity;->findViewById(I)Landroid/view/View;
            move-result-object v1
            if-eqz v1, :gate5
            invoke-virtual {v1}, Landroid/view/View;->isShown()Z
            move-result v2
            if-nez v2, :done
            :gate5
            const v1, 0x7f0a05c6
            invoke-virtual {p0, v1}, Landroid/app/Activity;->findViewById(I)Landroid/view/View;
            move-result-object v1
            if-eqz v1, :gate6
            invoke-virtual {v1}, Landroid/view/View;->isShown()Z
            move-result v2
            if-nez v2, :done
            :gate6
            const v1, 0x7f0a05c0
            invoke-virtual {p0, v1}, Landroid/app/Activity;->findViewById(I)Landroid/view/View;
            move-result-object v1
            if-eqz v1, :gate7
            invoke-virtual {v1}, Landroid/view/View;->isShown()Z
            move-result v2
            if-nez v2, :done
            :gate7
            const v1, 0x7f0a05c2
            invoke-virtual {p0, v1}, Landroid/app/Activity;->findViewById(I)Landroid/view/View;
            move-result-object v1
            if-eqz v1, :gate8
            invoke-virtual {v1}, Landroid/view/View;->isShown()Z
            move-result v2
            if-nez v2, :done
            :gate8
            const v1, 0x7f0a16ea
            invoke-virtual {p0, v1}, Landroid/app/Activity;->findViewById(I)Landroid/view/View;
            move-result-object v1
            if-eqz v1, :gate9
            invoke-virtual {v1}, Landroid/view/View;->isShown()Z
            move-result v2
            if-nez v2, :done
            :gate9
            const v1, 0x7f0a16c2
            invoke-virtual {p0, v1}, Landroid/app/Activity;->findViewById(I)Landroid/view/View;
            move-result-object v1
            if-eqz v1, :gate10
            invoke-virtual {v1}, Landroid/view/View;->isShown()Z
            move-result v2
            if-nez v2, :done
            :gate10
            const v1, 0x7f0a0bba
            invoke-virtual {p0, v1}, Landroid/app/Activity;->findViewById(I)Landroid/view/View;
            move-result-object v1
            if-eqz v1, :gate11
            invoke-virtual {v1}, Landroid/view/View;->isShown()Z
            move-result v2
            if-nez v2, :done
            :gate11
            const v1, 0x7f0a08d1
            invoke-virtual {p0, v1}, Landroid/app/Activity;->findViewById(I)Landroid/view/View;
            move-result-object v1
            if-eqz v1, :gate12
            invoke-virtual {v1}, Landroid/view/View;->isShown()Z
            move-result v2
            if-nez v2, :done
            :gate12
            const v1, 0x7f0a0906
            invoke-virtual {p0, v1}, Landroid/app/Activity;->findViewById(I)Landroid/view/View;
            move-result-object v1
            if-eqz v1, :gate13
            invoke-virtual {v1}, Landroid/view/View;->isShown()Z
            move-result v2
            if-nez v2, :done
            :gate13
            const v1, 0x7f0a104a
            invoke-virtual {p0, v1}, Landroid/app/Activity;->findViewById(I)Landroid/view/View;
            move-result-object v1
            if-eqz v1, :gate14
            invoke-virtual {v1}, Landroid/view/View;->isShown()Z
            move-result v2
            if-nez v2, :done
            :gate14
            new-instance v1, Landroid/graphics/Rect;
            invoke-direct {v1}, Landroid/graphics/Rect;-><init>()V
            invoke-virtual {v0, v1}, Landroid/view/View;->getGlobalVisibleRect(Landroid/graphics/Rect;)Z
            move-result v2
            if-eqz v2, :done
            new-instance v2, Landroid/app/PictureInPictureParams${'$'}Builder;
            invoke-direct {v2}, Landroid/app/PictureInPictureParams${'$'}Builder;-><init>()V
            invoke-virtual {v2, v1}, Landroid/app/PictureInPictureParams${'$'}Builder;->setSourceRectHint(Landroid/graphics/Rect;)Landroid/app/PictureInPictureParams${'$'}Builder;
            new-instance v3, Landroid/util/Rational;
            const/16 v4, 0x10
            const/16 v5, 0x9
            invoke-direct {v3, v4, v5}, Landroid/util/Rational;-><init>(II)V
            invoke-virtual {v2, v3}, Landroid/app/PictureInPictureParams${'$'}Builder;->setAspectRatio(Landroid/util/Rational;)Landroid/app/PictureInPictureParams${'$'}Builder;
            invoke-virtual {v2}, Landroid/app/PictureInPictureParams${'$'}Builder;->build()Landroid/app/PictureInPictureParams;
            move-result-object v2
            iget-object v0, p0, $BASE->$SNAPSHOT:Ljava/util/HashMap;
            if-nez v0, :done
            # Save the ordinary playing UI, not the temporary tap overlay.
            invoke-virtual {p0}, $BASE->$NORMALIZE_OVERLAY()V
            invoke-virtual {p0}, $BASE->$CAPTURE()V
            iget-object v0, p0, $BASE->$SNAPSHOT:Ljava/util/HashMap;
            if-eqz v0, :done
            invoke-virtual {p0, v2}, Landroid/app/Activity;->enterPictureInPictureMode(Landroid/app/PictureInPictureParams;)Z
            move-result v0
            iput-boolean v0, p0, $BASE->$ACTIVE:Z
            if-nez v0, :done
            const/4 v0, 0x0
            iput-object v0, p0, $BASE->$SNAPSHOT:Ljava/util/HashMap;
            const/4 v0, 0x0
            iput v0, p0, $BASE->$ENTRY_ORIENTATION:I
            :done
            nop
        """))

        // Both manual and Home entry use the existing guarded entry method.
        baseOwner.methods.add(method(BASE, "yiPatchPipClick", listOf("Landroid/view/View;"), 2, """
            invoke-virtual {p0}, $BASE->$ENTER()V
        """))
        // One preference/device capability predicate shared by native-button refresh
        // and the exact stock overlay visibility setters. No changes to entry/lifecycle.
        baseOwner.methods.add(renderingMethod(BASE, "yiPatchNativePipEnabled", listOf("Landroid/content/Context;"), "Z", 4, 9, """
            sget v0, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
            const/16 v1, 0x1a
            if-lt v0, v1, :off
            invoke-virtual {p0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;
            move-result-object v0
            const-string/jumbo v1, "android.software.picture_in_picture"
            invoke-virtual {v0, v1}, Landroid/content/pm/PackageManager;->hasSystemFeature(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :off
            const-string/jumbo v0, "$PREFS"
            const/4 v1, 0x0
            invoke-virtual {p0, v0, v1}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
            move-result-object v0
            const-string/jumbo v2, "$KEY"
            invoke-interface {v0, v2, v1}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z
            move-result v0
            return v0
            :off
            const/4 v0, 0x0
        """))
        baseOwner.methods.add(renderingMethod(BASE, "yiPatchStockOverlayVisibility", listOf("Landroid/view/View;", "I"), "V", 4, 9, """
            invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;
            move-result-object v0
            invoke-static {v0}, $BASE->yiPatchNativePipEnabled(Landroid/content/Context;)Z
            move-result v0
            if-eqz v0, :stock
            const/16 p1, 0x8
            :stock
            invoke-virtual {p0, p1}, Landroid/view/View;->setVisibility(I)V
        """))
        // DEX: classic V0 = imageSuspend; ball binding w2/x2 = tvCameraSuspend/Land.
        // Redirect only the stock visibility writes that consume those exact fields.
        for ((cls, fields, expected) in listOf(
            Triple(FRAGMENT, setOf("V0"), 4),
            Triple("Lcom/xiaoyi/yiplayer/ui/BallCameraPlayerFragment;", setOf("w2", "x2"), 8)
        )) {
            val fieldOwner = if (cls == FRAGMENT) FRAGMENT else "Lgs/o;"
            var count = 0
            for (target in mutableClassDefBy(cls).methods.toList()) {
                val ins = target.implementation?.instructions?.toList() ?: continue
                for (i in ins.indices.reversed()) {
                    val ref = (ins[i] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    val call = ins[i] as? FiveRegisterInstruction ?: continue
                    if (ins[i].opcode != Opcode.INVOKE_VIRTUAL || ref.name != "setVisibility" ||
                        ref.parameterTypes.joinToString("") != "I" || ref.returnType != "V" || call.registerCount != 2) continue
                    val fieldIndex = i - if (cls == FRAGMENT) 1 else 2
                    val field = (ins.getOrNull(fieldIndex) as? ReferenceInstruction)?.reference as? FieldReference ?: continue
                    if (field.definingClass != fieldOwner || field.name !in fields || field.type != "Landroid/widget/ImageView;") continue
                    target.replaceInstruction(i, "invoke-static {v${call.registerC}, v${call.registerD}}, $BASE->yiPatchStockOverlayVisibility(Landroid/view/View;I)V")
                    count++
                }
            }
            if (count != expected) throw PatchException("[YI PiP] Expected $expected stock overlay visibility writes in $cls, found $count")
        }
        baseOwner.methods.add(method(BASE, "yiPatchPipButton", emptyList(), 6, """
            invoke-virtual {p0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;
            move-result-object v0
            if-eqz v0, :done
            invoke-virtual {v0}, Landroid/view/Window;->getDecorView()Landroid/view/View;
            move-result-object v0
            const-string/jumbo v1, "yi_home_patch_pip_button"
            invoke-virtual {v0, v1}, Landroid/view/View;->findViewWithTag(Ljava/lang/Object;)Landroid/view/View;
            move-result-object v4
            if-eqz v4, :done
            const/16 v3, 0x8
            invoke-static {p0}, $BASE->yiPatchNativePipEnabled(Landroid/content/Context;)Z
            move-result v0
            if-eqz v0, :apply
            # Also hide the initial XML-visible stock controls, before stock visibility updates.
            ${listOf("0x7f0a06d2", "0x7f0a1651", "0x7f0a1652").mapIndexed { i, id -> """
                const v1, $id
                invoke-virtual {p0, v1}, Landroid/app/Activity;->findViewById(I)Landroid/view/View;
                move-result-object v1
                if-eqz v1, :next_overlay_$i
                invoke-virtual {v1, v3}, Landroid/view/View;->setVisibility(I)V
                :next_overlay_$i
                nop
            """.trimIndent() }.joinToString("\n")}
            invoke-virtual {p0}, Landroid/app/Activity;->isInPictureInPictureMode()Z
            move-result v0
            if-nez v0, :apply
            const/4 v3, 0x0
            :apply
            invoke-virtual {v4, v3}, Landroid/view/View;->setVisibility(I)V
            :done
            nop
        """))

        // A screen lock can stop the activity while Android retains its PiP
        // window. Preserve the full-size snapshot and enforce the compact mode
        // again on resume; only actual PiP exit or finishing restores the layout.
        baseOwner.methods.add(method(BASE, "yiPatchEnsureCompactPip", emptyList(), 3, """
            sget v0, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
            const/16 v1, 0x1a
            if-lt v0, v1, :done
            invoke-virtual {p0}, Landroid/app/Activity;->isFinishing()Z
            move-result v0
            if-nez v0, :done
            invoke-virtual {p0}, Landroid/app/Activity;->isDestroyed()Z
            move-result v0
            if-nez v0, :done
            invoke-virtual {p0}, Landroid/app/Activity;->isInPictureInPictureMode()Z
            move-result v0
            if-eqz v0, :done
            const/4 v0, 0x1
            iput-boolean v0, p0, $BASE->$ACTIVE:Z
            iget-object v0, p0, $BASE->$SNAPSHOT:Ljava/util/HashMap;
            if-nez v0, :compact
            invoke-virtual {p0}, $BASE->$CAPTURE()V
            :compact
            invoke-virtual {p0}, $BASE->$COMPACT()V
            invoke-virtual {p0}, $BASE->$ATTACH_GUARD()V
            :done
            nop
        """))
        baseOwner.methods.add(method(BASE, "yiPatchPipStopped", emptyList(), 3, """
            sget v0, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
            const/16 v1, 0x1a
            if-lt v0, v1, :restore
            invoke-virtual {p0}, Landroid/app/Activity;->isFinishing()Z
            move-result v0
            if-nez v0, :restore
            invoke-virtual {p0}, Landroid/app/Activity;->isInPictureInPictureMode()Z
            move-result v0
            if-eqz v0, :restore
            return-void
            :restore
            const/4 v0, 0x0
            iput-boolean v0, p0, $BASE->$ACTIVE:Z
            invoke-virtual {p0}, $BASE->$RESTORE()V
        """))
        val baseStop = resolveUi(BASE, "onStop", 2, 4)
        if (baseStop.implementation!!.instructions.size != 4)
            throw PatchException("[YI PiP] Base activity stop changed")
        baseStop.addInstructions(1, "invoke-virtual {p0}, $BASE->yiPatchPipStopped()V")

        for ((cls, parent) in players) {
            val target = mutableClassDefBy(cls)
            if (target.methods.any { it.name in setOf("onUserLeaveHint", "onPictureInPictureModeChanged") })
                throw PatchException("[YI PiP] Player already has a PiP callback: $cls")
            target.methods.add(method(cls, "onUserLeaveHint", emptyList(), 1, """
                invoke-super {p0}, $parent->onUserLeaveHint()V
                invoke-virtual {p0}, $BASE->$ENTER()V
            """))
            target.methods.add(method(cls, "onPictureInPictureModeChanged", listOf("Z", "Landroid/content/res/Configuration;"), 3, """
                invoke-super {p0, p1, p2}, $parent->onPictureInPictureModeChanged(ZLandroid/content/res/Configuration;)V
                iput-boolean p1, p0, $BASE->$ACTIVE:Z
                if-eqz p1, :restore
                invoke-virtual {p0}, $BASE->yiPatchEnsureCompactPip()V
                goto :done
                :restore
                invoke-virtual {p0}, $BASE->$QUEUE_RESTORE()V
                :done
                nop
            """))
            // Configuration callbacks may change native player dimensions. Reapply
            // the compact layout after the original callback, only during PiP.
            val config = target.methods.singleOrNull {
                it.name == "onConfigurationChanged" && it.parameterTypes.joinToString("") == "Landroid/content/res/Configuration;" && it.returnType == "V"
            }
            val reapply = "invoke-virtual {p0}, $BASE->yiPatchEnsureCompactPip()V"
            // Run after native resume/focus logic, not before it. This is
            // independent of Dark Mode and never changes stock full-size UI.
            val activityResume = target.methods.singleOrNull { it.name == "onResume" && it.parameterTypes.isEmpty() && it.returnType == "V" }
                ?: throw PatchException("[YI PiP] Player resume missing: $cls")
            val resumeReturns = activityResume.implementation!!.instructions.indices.filter {
                activityResume.implementation!!.instructions[it].opcode == Opcode.RETURN_VOID
            }
            if (resumeReturns.isEmpty()) throw PatchException("[YI PiP] Player resume return missing: $cls")
            for (index in resumeReturns.reversed()) activityResume.addInstructions(index, reapply)
            val focus = target.methods.singleOrNull { it.name == "onWindowFocusChanged" &&
                it.parameterTypes.joinToString("") == "Z" && it.returnType == "V" }
            if (focus != null) {
                val focusReturns = focus.implementation!!.instructions.indices.filter {
                    focus.implementation!!.instructions[it].opcode == Opcode.RETURN_VOID
                }
                if (focusReturns.isEmpty()) throw PatchException("[YI PiP] Player focus return missing: $cls")
                for (index in focusReturns.reversed()) focus.addInstructions(index, reapply)
            } else {
                target.methods.add(method(cls, "onWindowFocusChanged", listOf("Z"), 2, """
                    invoke-super {p0, p1}, $parent->onWindowFocusChanged(Z)V
                    $reapply
                """))
            }
            if (config != null) {
                val ins = config.implementation!!.instructions
                if (config.implementation!!.registerCount != 3 || ins.size != 8 || ins.count { it.opcode == Opcode.RETURN_VOID } != 2)
                    throw PatchException("[YI PiP] Unexpected player configuration callback")
                for (index in ins.indices.filter { ins[it].opcode == Opcode.RETURN_VOID }.reversed())
                    config.addInstructionsWithLabels(index, reapply.trimIndent())
                if (cls == CLASSIC) config.addInstructions(0,
                    "invoke-virtual {p0, p1}, $BASE->yiPatchRestoreBeforePipConfig(Landroid/content/res/Configuration;)V")
            } else {
                target.methods.add(method(cls, "onConfigurationChanged", listOf("Landroid/content/res/Configuration;"), 3, """
                    invoke-super {p0, p1}, $parent->onConfigurationChanged(Landroid/content/res/Configuration;)V
                    $reapply
                """))
            }
        }

        // The legacy player normally pauses the P2P transport in a8() on
        // onPause. Defer that cleanup only for a successful PiP entry; keep the
        // original Fragment.onPause() call, close talkback, and run a8() when
        // the activity is stopped/hidden. Never patch AntsCamera.pausePlay globally.
        val pause = resolveUi(FRAGMENT, "onPause", 3, 1)
        val stop = resolveUi(FRAGMENT, "onStop", 1, 1)
        val resume = resolveUi(FRAGMENT, "onResume", 5, 1)
        val pauseIns = pause.implementation!!.instructions
        val pauseSite = pauseIns.withIndex().singleOrNull { (_, ins) ->
            val ref = (ins as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference
                as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
            ref?.definingClass == FRAGMENT && ref.name == "a8" && ref.parameterTypes.isEmpty() && ref.returnType == "V"
        } ?: throw PatchException("[YI PiP] Legacy player pause call missing")
        if (pauseIns.size != 7 || stop.implementation!!.instructions.size != 2 || pauseSite.index != 5)
            throw PatchException("[YI PiP] Legacy player lifecycle changed")
        fragment.methods.add(method(FRAGMENT, PAUSE, emptyList(), 4, """
            invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->getActivity()Landroidx/fragment/app/FragmentActivity;
            move-result-object v0
            instance-of v1, v0, $BASE
            if-eqz v1, :normal
            check-cast v0, $BASE
            iget-boolean v1, v0, $BASE->$ACTIVE:Z
            if-eqz v1, :normal
            const/4 v1, 0x1
            iput-boolean v1, p0, $FRAGMENT->$DEFERRED:Z
            const/4 v1, 0x0
            invoke-direct {p0, v1}, $FRAGMENT->I9(Z)V
            iget-object v0, p0, $FRAGMENT->w:Lcom/xiaoyi/camera/sdk/AntsCamera;
            if-eqz v0, :done
            invoke-virtual {v0}, Lcom/xiaoyi/camera/sdk/AntsCamera;->stopSpeaking()V
            goto :done
            :normal
            invoke-virtual {p0}, $FRAGMENT->a8()V
            :done
            nop
        """))
        fragment.methods.add(method(FRAGMENT, STOP, emptyList(), 2, """
            iget-boolean v0, p0, $FRAGMENT->$DEFERRED:Z
            if-eqz v0, :done
            const/4 v0, 0x0
            iput-boolean v0, p0, $FRAGMENT->$DEFERRED:Z
            invoke-virtual {p0}, $FRAGMENT->a8()V
            :done
            nop
        """))
        fragment.methods.add(method(FRAGMENT, RESET, emptyList(), 2, """
            const/4 v0, 0x0
            iput-boolean v0, p0, $FRAGMENT->$DEFERRED:Z
        """))
        pause.replaceInstruction(pauseSite.index, "invoke-virtual {p0}, $FRAGMENT->$PAUSE()V")
        stop.addInstructions(1, "invoke-virtual {p0}, $FRAGMENT->$STOP()V")
        resume.addInstructions(1, "invoke-virtual {p0}, $FRAGMENT->$RESET()V")
        val ball = "Lcom/xiaoyi/yiplayer/ui/BallCameraPlayerFragment;"
        val ballOwner = mutableClassDefBy(ball)
        for ((cls, registers) in listOf(FRAGMENT to 5, ball to 10)) {
            val fragmentResume = resolveUi(cls, "onResume", registers, 1)
            val fragmentOwner = mutableClassDefBy(cls)
            fragmentOwner.methods.add(method(cls, "yiPatchPipRefreshButton", emptyList(), 3, """
                invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->getActivity()Landroidx/fragment/app/FragmentActivity;
                move-result-object v0
                instance-of v1, v0, $BASE
                if-eqz v1, :done
                check-cast v0, $BASE
                invoke-virtual {v0}, $BASE->yiPatchPipButton()V
                :done
                nop
            """))
            fragmentResume.addInstructions(0, "invoke-virtual {p0}, $cls->yiPatchPipRefreshButton()V")
        }
        val ballPause = resolveUi(ball, "onPause", 4, 1)
        if (ballPause.implementation!!.instructions.size != 48)
            throw PatchException("[YI PiP] Ball camera pause changed")
        ballOwner.methods.add(method(ball, "yiPatchPipStopTalkback", emptyList(), 4, """
            invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->getActivity()Landroidx/fragment/app/FragmentActivity;
            move-result-object v0
            instance-of v1, v0, $BASE
            if-eqz v1, :done
            check-cast v0, $BASE
            iget-boolean v1, v0, $BASE->$ACTIVE:Z
            if-eqz v1, :done
            iget-object v0, p0, $ball->p:Lks/e;
            if-eqz v0, :done
            invoke-virtual {v0}, Lks/e;->S()Lcom/xiaoyi/yiplayer/c;
            move-result-object v0
            if-eqz v0, :done
            invoke-virtual {v0}, Lcom/xiaoyi/yiplayer/c;->t()Lcom/xiaoyi/camera/sdk/AntsCamera;
            move-result-object v0
            if-eqz v0, :done
            invoke-virtual {v0}, Lcom/xiaoyi/camera/sdk/AntsCamera;->stopSpeaking()V
            :done
            nop
        """))
        ballPause.addInstructions(1, "invoke-virtual {p0}, $ball->yiPatchPipStopTalkback()V")
        // The ball-camera variant retains its existing onPause and onStop;
        // its live transport is stopped in onStop, not onPause. No blanket
        // suppression of native cleanup, time limits, or entitlement checks.
        // Fit the real GL child to the measured window, not the display metrics.
        // The matrix path also uses the actual frame aspect and ignores stale zoom
        // only while in PiP. It is independent of the optional Digital zoom patch.
        for (spec in playerRenderSpecs) {
            val player = spec.player
            val surface = spec.surface
            val playerOwner = mutableClassDefBy(player)
            val rendererOwner = mutableClassDefBy(spec.renderer)
            if (playerOwner.methods.any { it.name == "onMeasure" || it.name == "yiPatchPipMeasure" } ||
                rendererOwner.methods.any { it.name == "yiPatchPipFitMatrix" })
                throw PatchException("[YI PiP] Unexpected renderer layout override: $player")
            val matrix = rendererOwner.methods.singleOrNull {
                it.name == "setRenderMatrix" && it.parameterTypes.joinToString("") == "II" && it.returnType == "V"
            } ?: throw PatchException("[YI PiP] Renderer matrix missing: ${spec.renderer}")
            if (matrix.implementation?.registerCount != 22 || matrix.accessFlags != 0)
                throw PatchException("[YI PiP] Unexpected renderer matrix shape")
            for (name in listOf("yiPatchPipFitParams")) {
                val f = renderingField(player, name, "Landroid/view/ViewGroup${'$'}LayoutParams;", 2)
                playerOwner.fields.add(f)
                playerOwner.instanceFields.add(f)
            }
            playerOwner.methods.add(renderingMethod(player, "yiPatchPipMeasure", listOf("I", "I"), "V", 10, 1, """
                move-object v0, p0
                ${pipStateCode("measure_pip")}
                iget-object v3, p0, $player->mGlSurface:$surface
                if-eqz v3, :done
                invoke-virtual {v3}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup${'$'}LayoutParams;
                move-result-object v4
                if-eqz v0, :restore
                invoke-static {p1}, Landroid/view/View${'$'}MeasureSpec;->getSize(I)I
                move-result v0
                invoke-static {p2}, Landroid/view/View${'$'}MeasureSpec;->getSize(I)I
                move-result v1
                if-lez v0, :done
                if-lez v1, :done
                iget-object v5, p0, $player->yiPatchPipFitParams:Landroid/view/ViewGroup${'$'}LayoutParams;
                if-eqz v5, :new_params
                if-ne v4, v5, :new_params
                iget v2, v5, Landroid/view/ViewGroup${'$'}LayoutParams;->width:I
                if-ne v2, v0, :update
                iget v2, v5, Landroid/view/ViewGroup${'$'}LayoutParams;->height:I
                if-eq v2, v1, :done
                :update
                iput v0, v5, Landroid/view/ViewGroup${'$'}LayoutParams;->width:I
                iput v1, v5, Landroid/view/ViewGroup${'$'}LayoutParams;->height:I
                invoke-virtual {v3}, Landroid/view/View;->forceLayout()V
                goto :done
                :new_params
                if-eqz v4, :done
                new-instance v5, Landroid/widget/FrameLayout${'$'}LayoutParams;
                const/16 v2, 0x11
                invoke-direct {v5, v0, v1, v2}, Landroid/widget/FrameLayout${'$'}LayoutParams;-><init>(III)V
                iput-object v5, p0, $player->yiPatchPipFitParams:Landroid/view/ViewGroup${'$'}LayoutParams;
                invoke-virtual {v3, v5}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup${'$'}LayoutParams;)V
                goto :done
                :restore
                const/4 v0, 0x0
                iput-object v0, p0, $player->yiPatchPipFitParams:Landroid/view/ViewGroup${'$'}LayoutParams;
                :done
                nop
            """))
            playerOwner.methods.add(renderingMethod(player, "onMeasure", listOf("I", "I"), "V", 3, 4, """
                invoke-virtual {p0, p1, p2}, $player->yiPatchPipMeasure(II)V
                invoke-super {p0, p1, p2}, Landroid/widget/FrameLayout;->onMeasure(II)V
            """))
            rendererOwner.methods.add(renderingMethod(spec.renderer, "yiPatchPipFitMatrix", listOf("I", "I"), "Z", 9, 1,
                fitMatrixCode(spec, false)))
            matrix.addInstructionsWithLabels(0, """
                invoke-virtual/range {p0 .. p2}, ${spec.renderer}->yiPatchPipFitMatrix(II)Z
                move-result v0
                if-eqz v0, :stock
                return-void
                :stock
                nop
            """.trimIndent())
        }
        homeUiLog.info("[YI PiP] Native settings row, player manifest, PiP callbacks, layout snapshot/restore and deferred legacy pause installed")
    }
}

// One-shot exit callback, guarded by the identity of its per-activity snapshot.
private fun pipLayoutRestoreExtension(): ByteArrayInputStream {
    val cls = PIP_RESTORE_TASK
    val map = "Ljava/util/HashMap;"
    val fields = listOf(renderingField(cls, "activity", BASE, 0x12), renderingField(cls, "snapshot", map, 0x12))
    val constructor = renderingMethod(cls, "<init>", listOf(BASE, map), "V", 3, 0x10001, """
        invoke-direct {p0}, Ljava/lang/Object;-><init>()V
        iput-object p1, p0, $cls->activity:$BASE
        iput-object p2, p0, $cls->snapshot:$map
    """)
    val run = renderingMethod(cls, "run", emptyList(), "V", 3, 1, """
        iget-object v0, p0, $cls->activity:$BASE
        iget-object v1, p0, $cls->snapshot:$map
        invoke-virtual {v0, v1}, $BASE->yiPatchCompletePipRestore($map)V
    """)
    val definition = ImmutableClassDef(cls, 0x11, "Ljava/lang/Object;", listOf("Ljava/lang/Runnable;"),
        null, emptySet(), fields, listOf(constructor, run))
    val pool = DexPool(Opcodes.forApi(28))
    pool.internClass(definition)
    val guardConstructor = renderingMethod(GUARD, "<init>", listOf(BASE), "V", 2, 0x10001, """
        invoke-direct {p0}, Ljava/lang/Object;-><init>()V
        iput-object p1, p0, $GUARD->activity:$BASE
    """)
    val preDraw = renderingMethod(GUARD, "onPreDraw", emptyList(), "Z", 2, 1, """
        iget-object v0, p0, $GUARD->activity:$BASE
        invoke-virtual {v0}, $BASE->$GUARD_FRAME()V
        const/4 v0, 0x1
    """)
    pool.internClass(ImmutableClassDef(GUARD, 0x11, "Ljava/lang/Object;", listOf(PRE_DRAW),
        null, emptySet(), listOf(renderingField(GUARD, "activity", BASE, 0x12)),
        listOf(guardConstructor, preDraw)))
    val store = MemoryDataStore()
    try {
        pool.writeTo(store)
        return ByteArrayInputStream(store.data)
    } finally {
        store.close()
    }
}
