package app.yihome.patches

import app.morphe.patcher.patch.*
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import org.w3c.dom.Element

private const val SETTINGS = "Lcom/ants360/yicamera/account/activity/AppSettingActivity;"
private const val NS = "http://schemas.android.com/apk/res/android"
private const val TAG = "yi_home_patch_dark_mode"
private const val INIT = "yiPatchInitDarkMode"
private const val SWITCH = "Lcom/xiaoyi/base/view/zjSwitch;"
private const val LABEL = "Lcom/xiaoyi/base/view/LabelLayout;"
private const val SWITCH_TAG = "yi_home_patch_dark_mode_switch"
private const val CLICK = "yiPatchToggleDarkMode"

// Use Android's persisted app-local uiMode override. No global setting, root,
// permission, restart process, or additional runtime library is needed.
val darkModePatch = patch(
    name = "Dark mode",
    description = "Adds a Dark Mode switch to App Settings (Android 12+). Uses Android Force Dark.",
    default = true,
) {
    category("\u200BAppearance & Interface")
    compatibleWith(homeUiCompatibility)
    execute {
        val owner = mutableClassDefBy(SETTINGS)
        val initView = resolveUi(SETTINGS, "initView", 11, 18)
        val original = initView.implementation!!.instructions
        if (original.size != 296 || original.last().opcode != Opcode.RETURN_VOID ||
            original.count { it.opcode == Opcode.RETURN_VOID } != 1 ||
            owner.methods.any { it.name == INIT })
            throw PatchException("[YI Dark] Unexpected App Settings structure")

        // AppBaseTheme is the light NoActionBar parent used by AppTheme and
        // FullScreenTheme. Leave the original palette and theme inheritance intact.
        document("res/values/styles.xml").use { doc ->
            val styles = doc.getElementsByTagName("style")
            val base = (0 until styles.length).map { styles.item(it) as Element }
                .singleOrNull { it.getAttribute("name") == "AppBaseTheme" }
                ?: throw PatchException("[YI Dark] AppBaseTheme missing")
            val items = base.getElementsByTagName("item")
            val existing = (0 until items.length).map { items.item(it) as Element }
                .firstOrNull { it.getAttribute("name") == "android:forceDarkAllowed" }
            val item = existing ?: doc.createElement("item").apply {
                setAttribute("name", "android:forceDarkAllowed")
                base.appendChild(this)
            }
            item.textContent = "true"
        }

        // Reuse the actual YI Home LabelLayout row, including its style,
        // text appearance, native zjSwitch, margins, and built-in divider.
        // No new resource ID: the original ViewBinding remains unchanged.
        document("res/layout/activity_app_settings.xml").use { doc ->
            val groups = doc.documentElement.childNodes.let { nodes ->
                (0 until nodes.length).mapNotNull { nodes.item(it) as? Element }
            }.filter { it.tagName == "LinearLayout" }
            val group = groups.singleOrNull { element ->
                element.getElementsByTagName("com.xiaoyi.base.view.LabelLayout").length in 5..11
            } ?: throw PatchException("[YI Dark] Normal settings group missing")
            val rows = group.childNodes.let { nodes ->
                (0 until nodes.length).mapNotNull { nodes.item(it) as? Element }
            }.filter { it.tagName == "com.xiaoyi.base.view.LabelLayout" }
            fun id(row: Element) = row.getAttributeNS(NS, "id").substringAfterLast('/')
            val network = rows.singleOrNull { id(it) == "llNetWork" }
                ?: throw PatchException("[YI Dark] Network Usage row missing")
            val decode = rows.singleOrNull { id(it) == "llDecode" }
                ?: throw PatchException("[YI Dark] Hardware Decode row missing")
            val template = rows.singleOrNull { id(it) == "llOptOutSplash" }
                ?: throw PatchException("[YI Dark] Native switch template missing")
            val pip = rows.singleOrNull { it.getAttributeNS(NS, "tag") == "yi_home_patch_pip" }
            val stream = rows.singleOrNull { it.getAttributeNS(NS, "tag") == "yi_home_patch_stream_info" }
            val quality = rows.singleOrNull { it.getAttributeNS(NS, "tag") == "yi_home_patch_video_quality" }
            val qualityDefault = rows.singleOrNull { it.getAttributeNS(NS, "tag") == "yi_home_patch_default_quality" }
            val autoplay = rows.singleOrNull { it.getAttributeNS(NS, "tag") == "yi_home_patch_sd_autoplay" }
            if (rows.indexOf(decode) != rows.indexOf(network) + 1 + listOfNotNull(pip, stream, quality, qualityDefault, autoplay).size)
                throw PatchException("[YI Dark] Unexpected settings row order")
            val row = template.cloneNode(true) as Element
            row.removeAttributeNS(NS, "id")
            val title = (0 until row.attributes.length).map { row.attributes.item(it) }
                .singleOrNull { it.localName == "layout_title" || it.nodeName.substringAfter(':') == "layout_title" }
                ?: throw PatchException("[YI Dark] Native label title missing")
            title.nodeValue = "Dark Mode"
            row.setAttributeNS(NS, "android:tag", TAG)
            row.setAttributeNS(NS, "android:visibility", "gone")
            group.insertBefore(row, pip ?: stream ?: quality ?: autoplay ?: decode)
        }

        // Seed helper methods with a return; use the pinned Patcher assembler.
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
        val setup = method(SETTINGS, INIT, emptyList(), 5, """
            sget v0, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
            const/16 v1, 0x1f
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
            const-string/jumbo v1, "Dark Mode"
            invoke-virtual {v3, v1}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V
            invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;
            move-result-object v1
            invoke-virtual {v1}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;
            move-result-object v1
            iget v1, v1, Landroid/content/res/Configuration;->uiMode:I
            and-int/lit8 v1, v1, 0x30
            const/16 v2, 0x20
            if-ne v1, v2, :light
            const/4 v1, 0x1
            goto :checked
            :light
            const/4 v1, 0x0
            :checked
            invoke-virtual {v3, v1}, $SWITCH->setChecked(Z)V
            const/4 v1, 0x0
            invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V
            invoke-virtual {p0, v0}, $SETTINGS->yiPatchNightSettingsRows(Landroid/view/View;)V
            :done
            nop
        """)
        // zjSwitch handles touch itself and does not implement CompoundButton.
        // Call the theme helper only after its original setChecked invocation,
        // guarded by a unique per-instance tag. All other native switches keep
        // their existing callbacks, behavior, and touch handling unchanged.
        val switchOwner = mutableClassDefBy(SWITCH)
        val touch = switchOwner.methods.singleOrNull {
            it.name == "onTouchEvent" && it.parameterTypes.joinToString("") == "Landroid/view/MotionEvent;" && it.returnType == "Z"
        } ?: throw PatchException("[YI Dark] Native switch touch handler missing")
        val touchIns = touch.implementation!!.instructions
        val checkedSites = touchIns.withIndex().filter { (_, instruction) ->
            val ref = (instruction as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference
                as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
            instruction.opcode == Opcode.INVOKE_VIRTUAL && ref?.definingClass == SWITCH &&
                ref.name == "setChecked" && ref.parameterTypes.joinToString("") == "Z" && ref.returnType == "V"
        }
        if (touch.implementation!!.registerCount != 3 || touchIns.size !in 17..21 ||
            checkedSites.size != 1 || switchOwner.methods.any { it.name == CLICK })
            throw PatchException("[YI Dark] Unexpected native switch structure")
        val click = method(SWITCH, CLICK, emptyList(), 3, """
            const-string/jumbo v0, "$SWITCH_TAG"
            invoke-virtual {p0}, Landroid/view/View;->getTag()Ljava/lang/Object;
            move-result-object v1
            invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :done
            sget v0, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
            const/16 v1, 0x1f
            if-lt v0, v1, :done
            invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;
            move-result-object v0
            const-string/jumbo v1, "uimode"
            invoke-virtual {v0, v1}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;
            move-result-object v0
            if-eqz v0, :done
            check-cast v0, Landroid/app/UiModeManager;
            invoke-virtual {p0}, $SWITCH->c()Z
            move-result v1
            if-eqz v1, :light
            const/4 v1, 0x2
            goto :apply
            :light
            const/4 v1, 0x1
            :apply
            invoke-virtual {v0, v1}, Landroid/app/UiModeManager;->setApplicationNightMode(I)V
            :done
            nop
        """)
        installDarkContrast()
        installDarkLifecycleAndPolish()
        owner.methods.add(setup)
        switchOwner.methods.add(click)
        touch.addInstructions(checkedSites.single().index + 1, "invoke-virtual {p0}, $SWITCH->$CLICK()V")
        // Hook the single onCreate call to initView rather than a return target
        // inside initView. This avoids a branch skipping the injected call.
        val create = owner.methods.singleOrNull {
            it.name == "onCreate" && it.parameterTypes.joinToString("") == "Landroid/os/Bundle;" && it.returnType == "V"
        } ?: throw PatchException("[YI Dark] App Settings onCreate missing")
        val createIns = create.implementation!!.instructions
        val sites = createIns.withIndex().filter { (_, instruction) ->
            val ref = (instruction as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference
                as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
            instruction.opcode == Opcode.INVOKE_DIRECT && ref?.definingClass == SETTINGS &&
                ref.name == "initView" && ref.parameterTypes.isEmpty() && ref.returnType == "V"
        }
        if (create.implementation!!.registerCount != 2 || createIns.size !in 19..23 || sites.size != 1)
            throw PatchException("[YI Dark] Unexpected onCreate shape")
        create.addInstructions(sites.single().index + 1, "invoke-virtual {p0}, $SETTINGS->$INIT()V")
        homeUiLog.info("[YI Dark] AppBaseTheme Force Dark enabled; native LabelLayout/zjSwitch inserted after Network Usage (API 31+)")
    }
}
