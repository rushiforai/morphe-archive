package app.sjshb57.patches.tieba.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities

private const val FORUM = "Ltbclient/FrsPage/DataRes;"
private const val BUILDER = "Ltbclient/FrsPage/DataRes\$Builder;"

@Suppress("unused")
val hideForumBannerAdsPatch = patch(
    name = "Hide Forum Banner Ads",
    description = "Hides forum banners marked as ads while keeping ordinary announcements.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Ads")

    execute {
        val builder = mutableClassDefBy(BUILDER)
        val build = builder.methods.single {
            it.name == "build" && it.parameterTypes == listOf("Z") && it.returnType == FORUM
        }
        for (name in listOf("activityhead", "business_promot")) {
            val field = builder.fields.single { it.name == name }
            check(classDefBy(field.type).fields.any { it.name == "is_ad" && it.type == "Ljava/lang/Boolean;" })
            build.addInstructions(0, """
                iget-object t0, p0, $field
                if-eqz t0, :keep
                iget-object t0, t0, ${field.type}->is_ad:Ljava/lang/Boolean;
                sget-object t1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                invoke-virtual {t1, t0}, Ljava/lang/Boolean;->equals(Ljava/lang/Object;)Z
                move-result t0
                if-eqz t0, :keep
                const/4 t0, 0x0
                iput-object t0, p0, $field
                :keep
            """)
        }
    }
}
