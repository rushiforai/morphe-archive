package dev.syrup.tekelsilen.patches.vodafone.bottombar

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import dev.syrup.tekelsilen.patches.vodafone.shared.Constants.COMPATIBILITY_VODAFONE
import dev.syrup.tekelsilen.patches.vodafone.shared.addFirstIfOn
import dev.syrup.tekelsilen.patches.vodafone.shared.addMethod
import dev.syrup.tekelsilen.patches.vodafone.shared.extensionPatch
import dev.syrup.tekelsilen.patches.vodafone.shared.fieldOfType
import dev.syrup.tekelsilen.patches.vodafone.shared.offerSwitch

private const val TRAY = "Lcom/vodafone/selfservis/core/ui/components/tray/TrayComponent;"
private const val TRAY_MODEL = "Lcom/vodafone/selfservis/core/ui/components/tray/model/TrayModel;"
private const val TRAY_ITEM = "Lcom/vodafone/selfservis/core/ui/components/tray/model/BottomNavigationItem;"

/** Inflates the bottom bar, with or without TOBi depending on the boolean. */
internal object SetUpTrayFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "Ljava/util/List;", "Z", "Ljava/lang/String;"),
    strings = listOf("bottomSheet1", "tabItem1"),
)

/** Runs after the tabs of the bottom bar were filled. */
internal object TabsReadyFingerprint : Fingerprint(
    definingClass = TRAY,
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("tabItem2", "tabItem3", "tabItem4"),
)

@Suppress("unused")
val removeAssistantButtonPatch =
    patch(
        name = "Remove TOBi button",
        description = "Removes the TOBi assistant from the bottom bar.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_VODAFONE)
        dependsOn(extensionPatch)

        execute {
            offerSwitch("hide_tobi")

            // The app has its own bottom bar layout without TOBi.
            SetUpTrayFingerprint.method.addFirstIfOn("hide_tobi", "const/16 p2, 0x0")
        }
    }

@Suppress("unused")
val hideAdvantagesTabPatch =
    patch(
        name = "Hide Avantajlar tab",
        description = "Hides the advantages tab, which only lists campaigns, from the bottom bar.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_VODAFONE)
        dependsOn(extensionPatch)

        execute {
            offerSwitch("hide_advantages")

            val tray = TabsReadyFingerprint.classDef
            val items = tray.fieldOfType("Ljava/util/List;")
            val model = tray.fieldOfType(TRAY_MODEL)

            // Only the tab is hidden. The item stays in the list because tabs are addressed by position.
            tray.addMethod(
                name = "hideAdvantagesTab",
                parameters = emptyList(),
                locals = 5,
                smali = """
                    iget-object v0, p0, $items
                    iget-object v1, p0, $model
                    if-eqz v0, :done
                    if-eqz v1, :done
                    invoke-virtual { v1 }, $TRAY_MODEL->getTabList()Ljava/util/ArrayList;
                    move-result-object v1
                    if-eqz v1, :done
                    const/4 v2, 0x0
                    :next
                    invoke-interface { v0 }, Ljava/util/List;->size()I
                    move-result v3
                    if-ge v2, v3, :done
                    invoke-virtual { v1 }, Ljava/util/ArrayList;->size()I
                    move-result v3
                    if-ge v2, v3, :done
                    invoke-interface { v0, v2 }, Ljava/util/List;->get(I)Ljava/lang/Object;
                    move-result-object v3
                    check-cast v3, $TRAY_ITEM
                    invoke-virtual { v3 }, $TRAY_ITEM->getType()Ljava/lang/String;
                    move-result-object v3
                    const-string v4, "ADVANTAGES"
                    invoke-virtual { v4, v3 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                    move-result v3
                    if-eqz v3, :skip
                    invoke-virtual { v1, v2 }, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;
                    move-result-object v3
                    check-cast v3, Landroid/view/View;
                    const/16 v4, 0x8
                    invoke-virtual { v3, v4 }, Landroid/view/View;->setVisibility(I)V
                    invoke-virtual { v3 }, Landroid/view/View;->getParent()Landroid/view/ViewParent;
                    move-result-object v3
                    instance-of v4, v3, Landroid/widget/LinearLayout;
                    if-eqz v4, :skip
                    check-cast v3, Landroid/widget/LinearLayout;
                    const/high16 v4, -0x40800000
                    invoke-virtual { v3, v4 }, Landroid/widget/LinearLayout;->setWeightSum(F)V
                    :skip
                    add-int/lit8 v2, v2, 0x1
                    goto :next
                    :done
                    return-void
                """,
            )
            TabsReadyFingerprint.method.addFirstIfOn(
                "hide_advantages",
                "invoke-virtual/range { p0 .. p0 }, $TRAY->hideAdvantagesTab()V",
            )
        }
    }
