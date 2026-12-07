package app.zen.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Vw0/c.b(ks/j, Composer, int) — SplashScreenContent: выбирает между видео-заставкой
 * (raw/splash_low_res.mp4 через ExoPlayer) и анимацией логотипа «Zen logo animation»
 * по флагу bool-ресурса (Resources.getBoolean).
 */
object SplashScreenContentFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "L", "I"),
    custom = { method, classDef ->
        classDef.sourceFile == "SplashScreenContent.kt" &&
            method.instructions.any {
                val ref = it.getReference<MethodReference>()
                ref?.definingClass == "Landroid/content/res/Resources;" && ref.name == "getBoolean"
            }
    },
)

/**
 * ks/m.invokeSuspend — RootScreenViewModel: delay(длительность видео + 1500 мс).
 * Переход со splash на ленту ждёт окончания этой задержки, даже если приложение уже загрузилось.
 */
object SplashMinDurationFingerprint : Fingerprint(
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    custom = { method, classDef ->
        classDef.sourceFile == "RootScreenViewModel.kt" &&
            method.instructions.any { (it as? WideLiteralInstruction)?.wideLiteral == 1500L }
    },
)

@Suppress("unused")
val antiSplashPatch = patch(
    name = "AntiSplash",
    description = "Убирает заставку с анимацией (видео/анимация логотипа), которая показывается при " +
        "запуске приложения после выгрузки из памяти, и искусственную задержку «длительность " +
        "анимации + 1,5 с». Лента открывается сразу, как только приложение загрузилось; пока идёт " +
        "загрузка, виден только статичный фон окна. Видео заставки удаляется из APK.",
    default = true,
) {
    compatibleWith(ZEN_COMPATIBILITY)

    execute {
        // 1. Заставка ничего не рисует: ни видео, ни анимации логотипа. Плеер ExoPlayer не создаётся,
        //    колбэк с длительностью видео не вызывается. Компонуемая функция без содержимого
        //    допустима для Compose: она просто не создаёт групп.
        SplashScreenContentFingerprint.method.addInstructions(0, "return-void")

        // 2. Минимальная длительность splash: корутина задержки завершается сразу.
        SplashMinDurationFingerprint.method.apply {
            // В конце метода: sget-object pX, Lkotlin/Unit;->INSTANCE (обфусцировано: LgJ/E;->a) / return-object
            val list = instructions.toList()
            val unit = list.indices.lastOrNull { i ->
                list[i].opcode == Opcode.SGET_OBJECT &&
                    list.getOrNull(i + 1)?.opcode == Opcode.RETURN_OBJECT &&
                    list[i].getReference<FieldReference>()?.let { it.type == it.definingClass } == true
            }?.let { list[it].getReference<FieldReference>() }
                ?: fail("Unit instance not found in splash delay coroutine")

            addInstructions(
                0,
                """
                    sget-object v0, ${unit.definingClass}->${unit.name}:${unit.type}
                    return-object v0
                """,
            )
        }

        // 3. Видео заставки (~0,85 МБ) больше не используется.
        deleteResource("res/raw/splash_low_res.mp4")
    }
}
