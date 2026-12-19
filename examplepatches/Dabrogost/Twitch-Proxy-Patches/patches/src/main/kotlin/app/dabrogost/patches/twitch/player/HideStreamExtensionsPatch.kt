package app.dabrogost.patches.twitch.player

import app.dabrogost.patches.shared.Constants.TWITCH_COMPATIBILITY
import app.dabrogost.patches.twitch.common.constStrings
import app.dabrogost.patches.twitch.common.enableGqlFilterFlag
import app.dabrogost.patches.twitch.common.fieldRef
import app.dabrogost.patches.twitch.common.findSingleClass
import app.dabrogost.patches.twitch.common.indexOfFirstInsn
import app.dabrogost.patches.twitch.common.methodRef
import app.dabrogost.patches.twitch.common.ref
import app.dabrogost.patches.twitch.common.replaceMethodBody
import app.dabrogost.patches.twitch.common.resolveBaseViewDelegateMethods
import app.dabrogost.patches.twitch.common.twitchGqlFilterBasePatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

@Suppress("unused")
val hideStreamExtensionsPatch = bytecodePatch(
    name = "Hide stream extensions",
    description = "Hides Twitch stream extensions, with options for extension icons, panels, and video overlays.",
    default = true,
) {
    compatibleWith(TWITCH_COMPATIBILITY)
    dependsOn(twitchGqlFilterBasePatch)

    val hideIconsOption = booleanOption(
        key = "hide-icons",
        default = true,
        title = "Hide extension icons",
        description = "Hides extension icon buttons in chat and leaderboard headers.",
    )

    val hidePanelsOption = booleanOption(
        key = "hide-panels",
        default = true,
        title = "Hide extension panels",
        description = "Hides extension panels in the theatre pager and vertical theatre.",
    )

    val hideVideoOverlaysOption = booleanOption(
        key = "hide-video-overlays",
        default = true,
        title = "Hide video overlay extensions",
        description = "Hides video overlay and component extensions rendered over the stream player.",
    )

    execute {
        val hideIcons = hideIconsOption.value == true
        val hidePanels = hidePanelsOption.value == true
        val hideVideoOverlays = hideVideoOverlaysOption.value == true

        if (!hideIcons && !hidePanels && !hideVideoOverlays) {
            return@execute
        }

        // 1. GQL filter flags (covers RN MobileExtensionsForChannel by anchor + ChannelExtensionsQuery)
        if (hideIcons) {
            enableGqlFilterFlag("isHideExtensionIconsEnabled")
        }
        if (hidePanels) {
            enableGqlFilterFlag("isHideExtensionPanelsEnabled")
        }
        if (hideVideoOverlays) {
            enableGqlFilterFlag("isHideExtensionVideoOverlaysEnabled")
        }

        // 2. Native extension icons (Ljtg; + Luw5;->g extension_button_container)
        if (hideIcons) {
            val extensionIconsView = findSingleClass("ExtensionIconsViewDelegate (Ljtg;)") { cls ->
                cls.superclass == "Ltv/twitch/android/core/mvp/viewdelegate/BaseViewDelegate;" &&
                    cls.methods.any { m ->
                        m.parameters.size == 2 &&
                            m.parameters[0].type == "Ljava/util/List;" &&
                            m.returnType == "V" &&
                            m.implementation?.instructions?.any { ins ->
                                ins.methodRef()?.definingClass ==
                                    "Ltv/twitch/android/models/extensions/ExtensionViewModel;"
                            } == true
                    }
            }
            val populateIconsMethod = extensionIconsView.methods.first { m ->
                m.parameters.size == 2 &&
                    m.parameters[0].type == "Ljava/util/List;" &&
                    m.returnType == "V"
            }
            val updateVisibilityMethod = extensionIconsView.methods.firstOrNull { m ->
                m.parameters.isEmpty() &&
                    m.returnType == "V" &&
                    m.implementation?.instructions?.any { ins ->
                        ins.opcode == Opcode.IGET_OBJECT && ins.fieldRef()?.type == "Landroid/widget/ImageView;"
                    } == true
            } ?: throw PatchException("Extension icons visibility method not found on ${extensionIconsView.type}")

            val baseViewDelegateMethods = resolveBaseViewDelegateMethods()
            val hideDelegateSmali = """
                invoke-virtual {p0}, ${baseViewDelegateMethods.hide.ref()}
                return-void
            """.trimIndent()
            replaceMethodBody(extensionIconsView, populateIconsMethod, localsCount = 0, smaliBody = hideDelegateSmali)
            replaceMethodBody(extensionIconsView, updateVisibilityMethod, localsCount = 0, smaliBody = hideDelegateSmali)

            // Also keep extension_button_container (Luw5;->g) GONE in ChatHeaderViewDelegate.
            val chatHeaderView = findSingleClass("ChatHeaderViewDelegate (Luw5;)") { cls ->
                cls.superclass == "Ltv/twitch/android/core/mvp/viewdelegate/RxViewDelegate;" &&
                    cls.fields.any { it.type == extensionIconsView.type }
            }
            val extContainerField = chatHeaderView.fields.firstOrNull {
                it.type == "Landroid/view/ViewGroup;"
            } ?: throw PatchException("extension_button_container ViewGroup field not found on ${chatHeaderView.type}")
            val chatHeaderRender = chatHeaderView.methods.firstOrNull { m ->
                m.parameters.size == 1 &&
                    m.parameters[0].type == "Ltv/twitch/android/core/mvp/viewdelegate/ViewDelegateState;" &&
                    m.returnType == "V"
            } ?: throw PatchException("render(ViewDelegateState) not found on ${chatHeaderView.type}")

            val extContainerReadIdx = chatHeaderRender.indexOfFirstInsn("extension_button_container read") { ins ->
                ins.opcode == Opcode.IGET_OBJECT &&
                    ins.fieldRef()?.let {
                        it.definingClass == chatHeaderView.type && it.name == extContainerField.name
                    } == true
            }
            val setVisIdx = chatHeaderRender.indexOfFirstInsn(
                "extension_button_container setVisibility",
                startIndex = extContainerReadIdx + 1,
            ) { ins ->
                ins.opcode == Opcode.INVOKE_VIRTUAL &&
                    ins.methodRef()?.let {
                        it.definingClass == "Landroid/view/View;" && it.name == "setVisibility"
                    } == true
            }
            val visReg = (chatHeaderRender.instructions[setVisIdx] as FiveRegisterInstruction).registerD
            chatHeaderRender.addInstructions(setVisIdx, "const/16 v$visReg, 0x8")
        }

        // 3. Native extension panels (Lvvg;->B2 + Lkvg;->X1)
        if (hidePanels) {
            val extensionsPagerPresenter = findSingleClass("ExtensionsPagerPresenter (Lvvg;)") { cls ->
                cls.superclass == "Ltv/twitch/android/core/mvp/presenter/RxPresenter;" &&
                    cls.methods.any { m ->
                        m.name != "<init>" &&
                            m.parameters.size == 2 &&
                            m.parameters[0].type == "Ljava/util/List;" &&
                            m.parameters[1].type == "Ltv/twitch/android/models/extensions/ExtensionViewModel;" &&
                            m.returnType == "V"
                    }
            }
            val showExtensionsPager = extensionsPagerPresenter.methods.first { m ->
                m.name != "<init>" &&
                    m.parameters.size == 2 &&
                    m.parameters[0].type == "Ljava/util/List;" &&
                    m.parameters[1].type == "Ltv/twitch/android/models/extensions/ExtensionViewModel;" &&
                    m.returnType == "V"
            }
            replaceMethodBody(
                targetClass = extensionsPagerPresenter,
                method = showExtensionsPager,
                localsCount = 0,
                smaliBody = "return-void",
            )

            val extensionsDataSource = findSingleClass("ChannelExtensionsDataSource (Livg;)") { cls ->
                cls.methods.any { m -> "parseExtension" in m.constStrings() }
            }
            val verticalExtensionsVm = findSingleClass("VerticalTheatreExtensionsViewModel (Lkvg;)") { cls ->
                cls.superclass == "Ltv/twitch/android/core/mvp/viewmodel/BaseViewModel;" &&
                    cls.fields.any { it.type == extensionsDataSource.type }
            }
            val fetchVerticalExtensions = verticalExtensionsVm.methods.firstOrNull { m ->
                m.parameters.size == 2 &&
                    m.parameters[0].type == "Ljava/lang/String;" &&
                    m.returnType == "Ljava/lang/Object;"
            } ?: throw PatchException("Vertical extensions fetch method not found on ${verticalExtensionsVm.type}")

            replaceMethodBody(
                targetClass = verticalExtensionsVm,
                method = fetchVerticalExtensions,
                localsCount = 1,
                smaliBody = """
                    invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
                    move-result-object v0
                    return-object v0
                """.trimIndent(),
            )
        }
    }
}
