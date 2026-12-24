package local.ozon

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val LIST = "Ljava/util/List;"
private const val GRID = APP + "storefront/data/tiles/tilegrid2/"
private const val DTO = GRID + "TileGrid2DTO;"
private const val BANNER = GRID + "TileItemDTO\$TileGrid2BannerDTO;"

@Suppress("unused")
val gridPatch = patch(
    name = "Hide Ozon grid banners",
    description = "Убирает баннеры и пустые места между товарами. Сохраняет порядок товаров и их кнопки.",
) {
    compatibleWith(ozon)
    extendWith("extensions/layout.mpe")
    execute {
        installLayoutFilter()
        check(classDefByOrNull(BANNER)?.interfaces?.contains(GRID + "TileItemDTO;") == true) {
            "Unexpected grid banner type"
        }
        val mixed = "$DTO->mixedItems:$LIST"
        val getter = target(
            DTO, "getItems", LIST,
            filters = listOf(fieldAccess(definingClass = DTO, name = "mixedItems")),
        )
        getter.referenceIndex(mixed)
        getter.referenceIndex("$DTO->productItems:$LIST")
        val init = target(
            DTO, "<init>", "V", LIST, LIST, GRID + "TileGrid2DTO\$Options;",
            "Lru/ozon/uni/atoms/data/TestInfo;", "Lru/ozon/android/composerCommonViewKit/header/data/HeaderDTO;",
            GRID + "TileGrid2DTO\$SharedData;",
        )
        val store = init.referenceIndex(mixed)
        val code = init.instructions
        check(init.implementation!!.registerCount == 7 && code.size == 8 &&
            code.first().opcode == Opcode.INVOKE_DIRECT && code.last().opcode == Opcode.RETURN_VOID &&
            (1..6).all { i ->
                val field = code[i] as? TwoRegisterInstruction
                code[i].opcode == Opcode.IPUT_OBJECT && field?.registerA == i && field.registerB == 0
            } && store == 2
        ) { "Grid constructor no longer stores its six arguments directly" }

        // Delay only the mixedItems assignment. p1 and p3..p5 are free after their field stores.
        // Never mutate the caller's list. The original grid still pairs the items and their buttons.
        init.removeInstruction(store)
        init.addInstructions(
            init.instructions.lastIndex,
            """
                if-eqz p2, :store
                new-instance p1, Ljava/util/ArrayList;
                invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V
                invoke-interface {p2}, Ljava/util/List;->iterator()Ljava/util/Iterator;
                move-result-object p3
                :next
                invoke-interface {p3}, Ljava/util/Iterator;->hasNext()Z
                move-result p5
                if-eqz p5, :finish
                invoke-interface {p3}, Ljava/util/Iterator;->next()Ljava/lang/Object;
                move-result-object p4
                instance-of p5, p4, $BANNER
                if-nez p5, :next
                invoke-virtual {p1, p4}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
                goto :next
                :finish
                move-object p2, p1
                :store
                iput-object p2, p0, $mixed
            """,
        )
    }
}

private const val ADS = APP + "ads/widgets/"
private const val PLAIN = "advBanner/v4/presentation/plain/"
private const val BUBBLE = APP + "marketing/widgets/promoStickyBubble/"

@Suppress("unused")
val adWidgetsPatch = patch(
    name = "Hide Ozon ad widgets",
    description = "Отключает рекламные карусели, одиночные баннеры и видео.",
) {
    compatibleWith(ozon)
    execute {
        val mappings = listOf(
            PLAIN + "AdvBannerV4PlainViewMapper" to "advBanner/v4/data/AdvBannerV4DTO",
            PLAIN + "single/AdvBannerV4PlainSingleViewMapper" to "advBanner/v4/data/AdvBannerV4DTO",
            "advVideoBannerV2/data/AdvVideoBannerV2NewViewMapper" to "advVideoBannerV2/data/AdvVideoBannerV2DTO",
        )
        val predicates = mappings.map { (mapper, model) ->
            val method = target(ADS + mapper + ";", "canMap", "Z", "Ljava/lang/Object;")
            val first = method.instructions.first()
            check(first.opcode == Opcode.INSTANCE_OF &&
                (first as ReferenceInstruction).reference.toString() == ADS + model + ";"
            ) { "Changed widget predicate: $mapper" }
            method
        }
        predicates.forEach { it.addInstructions(0, "const/4 v0, 0x0\nreturn v0") }
    }
}

@Suppress("unused")
val bubblePatch = patch(
    name = "Hide Ozon floating promo",
    description = "Убирает плавающий промоблок в нижнем углу экрана.",
) {
    compatibleWith(ozon)
    execute {
        val model = BUBBLE + "data/PromoStickyBubbleDTO;"
        // The second parameter is an obfuscated Composer context. Match the typed DTO overload.
        val method = target(BUBBLE + "presentation/PromoStickyBubbleViewMapper;", "map", LIST, model, null)
        method.referenceIndex("$model->getBadge()Lru/ozon/uni/atoms/data/dsBadge/BadgeDTO;")
        method.addInstructions(
            0,
            """
                invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
                move-result-object v0
                return-object v0
            """,
        )
    }
}

private const val HINTS = APP + "storefront/domain/onboarding/presentation/"
private const val HINT = APP + "storefront/data/tiles/onboarding/OnboardingModel;"
private const val CELL = "Lru/ozon/uni/atoms/data/cell/ImageTitleSubtitleCellDTO;"
private const val LABEL = "Lru/ozon/uni/atoms/data/common/CommonAtomLabelDTO;"
private const val TEXT = "Lru/ozon/uni/atoms/utils/OzonSpannableString;"

@Suppress("unused")
val rewardHintPatch = patch(
    name = "Hide Ozon one-ruble hint",
    description = "Пропускает всплывающую подсказку «Товары за 1 ₽». Остальные подсказки сохраняются.",
) {
    compatibleWith(ozon)
    execute {
        val owner = HINTS + "OnboardingDelegateImpl;"
        val bind = target(owner, "bind", "V", "Landroid/view/View;", HINTS + "OnboardingCutConfig;",
            "Lkotlin/jvm/functions/Function0;", HINT,
            filters = listOf(methodCall(definingClass = owner, name = "showOnboarding")),
        )
        val show = bind.referenceIndex("$owner->showOnboarding()V")
        check(show == bind.instructions.lastIndex - 1 && bind.instructions.last().opcode == Opcode.RETURN_VOID &&
            bind.implementation!!.registerCount == 6 &&
            bind.referenceIndex("$owner->onboardingModel:$HINT") == show - 1 &&
            bind.referenceIndex("$owner->targetView:Landroid/view/View;") < show
        ) { "Onboarding binding changed" }
        for ((type, getter, result) in listOf(
            Triple(HINT, "getBanner", CELL), Triple(CELL, "getTitle", LABEL), Triple(LABEL, "getText", TEXT),
        )) {
            check(classDefByOrNull(type)?.methods?.any {
                it.name == getter && it.parameterTypes.isEmpty() && it.returnType == result
            } == true) { "Missing hint getter $type->$getter" }
        }
        // All fields have been assigned. p1 and v0 are unused by the remaining show() and return.
        // Match only the observed title, including regular, non-breaking and narrow spaces.
        bind.addInstructions(
            show,
            """
                if-eqz p4, :keep
                invoke-virtual {p4}, $HINT->getBanner()$CELL
                move-result-object v0
                if-eqz v0, :keep
                invoke-virtual {v0}, $CELL->getTitle()$LABEL
                move-result-object v0
                if-eqz v0, :keep
                invoke-virtual {v0}, $LABEL->getText()$TEXT
                move-result-object v0
                if-eqz v0, :keep
                invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;
                move-result-object v0
                const-string p1, "Товары[ \u00a0\u202f]за[ \u00a0\u202f]1[ \u00a0\u202f]?₽"
                invoke-virtual {v0, p1}, Ljava/lang/String;->matches(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :keep
                return-void
                :keep
                nop
            """,
        )
    }
}
