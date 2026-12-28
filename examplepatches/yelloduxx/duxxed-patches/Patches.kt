package duxxed

import app.morphe.patcher.patch.*

val ads = patch(name="Без рекламы",description="Всё как в оригинальном Едадиле, только без рекламы. Главная, вкладки и иконка остаются прежними.",default=false) {
    compatibleWith(target)
    execute { applyStandard() }
}

val minimal = patch(name="duxxed",description="Без рекламы. Товары на главной, три вкладки и уточка. Достаточно этой галочки.",default=false) {
    compatibleWith(target)
    dependsOn(ads)
    execute { applyCatalog() }
}
