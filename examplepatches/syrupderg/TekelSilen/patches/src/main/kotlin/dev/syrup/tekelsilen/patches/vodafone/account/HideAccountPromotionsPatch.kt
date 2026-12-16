package dev.syrup.tekelsilen.patches.vodafone.account

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import dev.syrup.tekelsilen.patches.vodafone.shared.Constants.COMPATIBILITY_VODAFONE
import dev.syrup.tekelsilen.patches.vodafone.shared.addFirstIfOn
import dev.syrup.tekelsilen.patches.vodafone.shared.addMethod
import dev.syrup.tekelsilen.patches.vodafone.shared.extensionPatch
import dev.syrup.tekelsilen.patches.vodafone.shared.fieldOfType
import dev.syrup.tekelsilen.patches.vodafone.shared.methodOf
import dev.syrup.tekelsilen.patches.vodafone.shared.offerSwitch

private const val MENU_MODEL = "Lcom/vodafone/selfservis/core/model/squad/growth/profile/account/releatedmenu"
private const val MENU = "$MENU_MODEL/ReleatedMenuItems;"
private const val MENU_ITEM = "$MENU_MODEL/ReleatedItem;"

/** Where the tiles lead. The rest of a link is tracking, which also mentions "premium" on other tiles. */
private val promotionLinks = listOf("app/PREMIUM", "app/PUANLARYANIMDA")

@Suppress("unused")
val hideAccountPromotionsPatch =
    patch(
        name = "Hide account menu promotions",
        description = "Hides the Yanımda Premium and Puanlar Yanımda tiles from the account menu.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_VODAFONE)
        dependsOn(extensionPatch)

        execute {
            offerSwitch("hide_account_promotions")

            val menu = mutableClassDefBy(MENU)
            val items = menu.fieldOfType("Ljava/util/List;")

            val skipPromotions = promotionLinks.joinToString("\n") {
                """
                    const-string v3, "$it"
                    invoke-virtual { v2, v3 }, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
                    move-result v3
                    if-nez v3, :next
                """
            }

            // Copies every tile that does not open one of the promotions into the given list.
            // Tiles are recognized by their link because the titles depend on the app language.
            menu.addMethod(
                name = "copyWithoutPromotions",
                parameters = listOf("Ljava/util/ArrayList;"),
                locals = 4,
                smali = """
                    iget-object v0, p0, $items
                    invoke-interface { v0 }, Ljava/util/List;->iterator()Ljava/util/Iterator;
                    move-result-object v0
                    :next
                    invoke-interface { v0 }, Ljava/util/Iterator;->hasNext()Z
                    move-result v1
                    if-eqz v1, :done
                    invoke-interface { v0 }, Ljava/util/Iterator;->next()Ljava/lang/Object;
                    move-result-object v1
                    check-cast v1, $MENU_ITEM
                    if-eqz v1, :keep
                    invoke-virtual { v1 }, $MENU_ITEM->getLink()Ljava/lang/String;
                    move-result-object v2
                    if-eqz v2, :keep
$skipPromotions
                    :keep
                    invoke-virtual { p1, v1 }, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
                    goto :next
                    :done
                    return-void
                """,
            )

            methodOf(MENU, "getMenuItems").addFirstIfOn(
                "hide_account_promotions",
                """
                    iget-object v0, p0, $items
                    if-eqz v0, :none
                    new-instance v0, Ljava/util/ArrayList;
                    invoke-direct { v0 }, Ljava/util/ArrayList;-><init>()V
                    invoke-virtual { p0, v0 }, $MENU->copyWithoutPromotions(Ljava/util/ArrayList;)V
                    :none
                    return-object v0
                """,
            )
        }
    }
