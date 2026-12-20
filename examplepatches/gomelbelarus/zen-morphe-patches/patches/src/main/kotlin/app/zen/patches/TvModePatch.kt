package app.zen.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.w3c.dom.Element
import java.util.logging.Logger

private const val TV_MODE = "Lapp/zen/extension/tv/TvMode;"
private const val TV_PLAYER = "Lapp/zen/extension/tv/TvPlayer;"
private const val TV_PROFILE = "Lapp/zen/extension/tv/TvProfile;"
private const val EXTENSION_PACKAGE = "Lapp/zen/extension/"
private const val APPLICATION = "Lcom/yandex/zen/ZenApp;"
private const val MAIN_ACTIVITY = "com.yandex.zen.ZenMainActivity"
private const val MAIN_ACTIVITY_TYPE = "Lcom/yandex/zen/ZenMainActivity;"
private const val DIALOG = "Landroid/app/Dialog;"
private const val ACTIVITY = "Landroid/app/Activity;"
private const val CONFIGURATION = "Landroid/content/res/Configuration;"
private const val BANNER = "zen_tv_banner"

@Suppress("unused")
val tvModePatch = patch(
    name = "TV mode",
    description = "Адаптация для Android TV: управление пультом вместо курсора. Рамка вокруг элемента в фокусе повторяет его " +
        "форму (карточки, кнопки-«таблетки», вкладки, элементы Compose); карточки лент, строки блока новостей и " +
        "рубрики «Видео» и «Статей» выбираются стрелками. Вместо нижней панели — выдвижная панель вкладок слева с " +
        "крупными кнопками-названиями (стрелка влево, прячется сама), прокрутка лент, статей и «Роликов» " +
        "стрелками, ОК работает и на элементах, которые понимают только касания. «Назад» возвращает на шаг назад и " +
        "не закрывает приложение сразу. Статьи: обложка не выше 60% экрана, текст виден сразу. Встроенный плеер во " +
        "весь экран с панелью для пульта, как в YouTube для TV: ОК — пауза, ←/→ — перемотка, ↑ — кнопки " +
        "(перемотка, скорость, качество и субтитры), ↓ — рекомендации, «Назад» — скрыть панель или закрыть плеер; " +
        "без мини-окна. Разрешения запрашиваются при первом запуске. Значок и баннер в лаунчере Android TV, без " +
        "принудительной портретной ориентации на телевизоре.",
    default = false,
) {
    compatibleWith(ZEN_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        val logger = Logger.getLogger("ZenTvMode")

        // 1. Манифест: значок в лаунчере Android TV, баннер, приложение не требует сенсорного экрана.
        addTvManifestEntries()

        // 2. ZenApp.onCreate → TvMode.install(app): рамка фокуса и кнопки пульта во всех активити.
        val app = mutableClassDefBy(APPLICATION)
        val onCreate = app.methods.firstOrNull { it.name == "onCreate" && it.parameterTypes.isEmpty() && it.implementation != null }
            ?: fail("ZenApp.onCreate not found")
        onCreate.addInstructions(0, "invoke-static/range {p0 .. p0}, $TV_MODE->install(Landroid/app/Application;)V")

        // 3. Диалоги (в т.ч. нижние панели и диалоги Compose): Dialog.onStart → TvMode.onDialogStart.
        val dialogs = ArrayList<String>()
        val orientationCallers = ArrayList<String>()
        val exoPlayerCandidates = ArrayList<Pair<String, String?>>()
        val basePlayerCandidates = ArrayList<String>()
        val videoRootCandidates = ArrayList<String>()
        val bunHeaderClasses = ArrayList<String>()
        classDefForEach { classDef ->
            if (classDef.type.startsWith(EXTENSION_PACKAGE)) return@classDefForEach
            if (classDef.superclass == DIALOG) dialogs += classDef.type
            // Имена классов обфусцированы, но атрибут SourceFile сохранён (у вложенных классов он тот же).
            when (classDef.sourceFile) {
                "ExoPlayerImpl.java" -> exoPlayerCandidates += classDef.type to classDef.superclass
                "BasePlayer.java" -> basePlayerCandidates += classDef.type
                "VideoFeedRootScreen.kt" -> if (classDef.methods.any { m ->
                        m.parameterTypes.map { it.toString() } == listOf(CONFIGURATION) && m.returnType == "V" &&
                            m.implementation != null && !AccessFlags.STATIC.isSet(m.accessFlags)
                    }) videoRootCandidates += classDef.type
                "BunHeader.kt" -> bunHeaderClasses += classDef.type
            }
            if (classDef.methods.any { method -> method.implementation?.instructions?.any(::isOrientationCall) == true }) {
                orientationCallers += classDef.type
            }
        }
        dialogs.forEach { type ->
            val clazz = mutableClassDefBy(type)
            val onStart = clazz.methods.firstOrNull { it.name == "onStart" && it.parameterTypes.isEmpty() && it.returnType == "V" }
            if (onStart != null) {
                if (onStart.implementation == null) return@forEach
                onStart.addInstructions(0, "invoke-static/range {p0 .. p0}, $TV_MODE->onDialogStart(Landroid/app/Dialog;)V")
            } else {
                clazz.methods.add(
                    ImmutableMethod(
                        type, "onStart", emptyList(), "V", AccessFlags.PUBLIC.value,
                        null, null, MutableMethodImplementation(1),
                    ).toMutable().apply {
                        addInstructions(
                            0,
                            """
                                invoke-super {p0}, $DIALOG->onStart()V
                                invoke-static {p0}, $TV_MODE->onDialogStart(Landroid/app/Dialog;)V
                                return-void
                            """,
                        )
                    },
                )
            }
        }

        // 4. Activity.setRequestedOrientation → TvMode.setRequestedOrientation (на телевизоре без портрета).
        var orientationCalls = 0
        orientationCallers.forEach { type ->
            mutableClassDefBy(type).methods.forEach { method ->
                val instructions = method.implementation?.instructions ?: return@forEach
                instructions.toList().forEachIndexed { index, instruction ->
                    if (!isOrientationCall(instruction)) return@forEachIndexed
                    val target = "$TV_MODE->setRequestedOrientation(${ACTIVITY}I)V"
                    val replacement = when (instruction) {
                        is FiveRegisterInstruction ->
                            "invoke-static {v${instruction.registerC}, v${instruction.registerD}}, $target"
                        is RegisterRangeInstruction ->
                            "invoke-static/range {v${instruction.startRegister} .. v${instruction.startRegister + 1}}, $target"
                        else -> return@forEachIndexed
                    }
                    method.replaceInstruction(index, replacement)
                    orientationCalls++
                }
            }
        }

        // 5. ExoPlayerImpl.setPlayWhenReady → TvPlayer.onPlayWhenReady: сторонний плеер, перемотка с пульта.
        val basePlayer = basePlayerCandidates.firstOrNull { type -> exoPlayerCandidates.any { it.second == type } }
        val exoPlayerImpl = exoPlayerCandidates.firstOrNull { it.second == basePlayer }?.first
        val playerHooked = hookPlayer(exoPlayerImpl, basePlayer)

        // 6. ZenMainActivity.onUserLeaveHint (переход в «картинку в картинке»): на телевизоре видео не уходит
        //    в мини-окно поверх лаунчера и других приложений.
        val pipHooked = hookLeaveHint()

        // 7. VideoFeedRootScreen: «Дзен» включает полный экран видео только при повороте в альбомную ориентацию,
        //    а телевизор не поворачивается. Экземпляр экрана передаётся в TvPlayer, который вызывает его
        //    onConfigurationChanged с альбомной ориентацией (как при повороте телефона).
        var videoRootHooked = 0
        videoRootCandidates.forEach { type ->
            if (hookAfterSuperInit(type, "invoke-static {p0}, $TV_PLAYER->onVideoRoot(Ljava/lang/Object;)V")) videoRootHooked++
        }

        // 8. Аватарка в шапке (профиль и настройки) на телевизоре не нажимается. Её действие — метод
        //    onProfileClick обработчика шапки (BunHeaderActionHandler). Обработчики запоминаются при создании,
        //    а TvProfile.callProfile вызывает у них этот метод (кнопка «Профиль и настройки» боковой панели).
        var profileHandlers = 0
        val profileAction = findProfileAction(bunHeaderClasses)
        if (profileAction != null) {
            val (iface, name) = profileAction
            mutableClassDefBy(TV_PROFILE).methods.first { it.name == "callProfile" }.addInstructions(
                0,
                """
                    check-cast p0, $iface
                    invoke-interface {p0}, $iface->$name()V
                    const/4 v0, 0x1
                    return v0
                """,
            )
            val handlers = ArrayList<String>()
            classDefForEach { classDef ->
                if (classDef.type.startsWith(EXTENSION_PACKAGE) || AccessFlags.INTERFACE.isSet(classDef.accessFlags)) return@classDefForEach
                // Только обработчики, у которых действие профиля своё (не пустой метод интерфейса по умолчанию).
                if (classDef.interfaces.contains(iface) && classDef.methods.any {
                        it.name == name && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
                    }) handlers += classDef.type
            }
            handlers.forEach { type ->
                if (hookAfterSuperInit(type, "invoke-static {p0}, $TV_PROFILE->onHandler(Ljava/lang/Object;)V")) profileHandlers++
            }
        }

        logger.info(
            "TV mode: hooked ${dialogs.size} dialog classes, $orientationCalls orientation calls, " +
                "player=" + (playerHooked ?: "not found") + ", leaveHint=" + pipHooked + ", videoRoot=" + videoRootHooked +
                ", profile=" + (profileAction?.let { it.first + "->" + it.second } ?: "not found") + " x" + profileHandlers,
        )
    }
}

/** Вызов call сразу после конструктора суперкласса во всех конструкторах класса (метки переходов не затрагиваются). */
private fun hookAfterSuperInit(type: String, call: String): Boolean {
    val clazz = mutableClassDefBy(type)
    var hooked = false
    clazz.methods.filter { it.name == "<init>" && it.implementation != null }.forEach { ctor ->
        val superInit = ctor.instructions.indexOfFirst { insn ->
            (insn.opcode == Opcode.INVOKE_DIRECT || insn.opcode == Opcode.INVOKE_DIRECT_RANGE) &&
                insn.getReference<MethodReference>()?.let {
                    it.name == "<init>" && it.definingClass == clazz.superclass
                } == true
        }
        if (superInit >= 0) {
            ctor.addInstructions(superInit + 1, call)
            hooked = true
        }
    }
    return hooked
}

/**
 * Метод «нажата аватарка» обработчика шапки: в BunHeader.kt ссылка на функцию создаётся с именем
 * "onProfileClick()V" — её класс (new-instance перед строкой) вызывает метод интерфейса обработчика.
 * Возвращает (интерфейс, имя метода).
 */
private fun findProfileAction(bunHeaderClasses: List<String>): Pair<String, String>? {
    for (type in bunHeaderClasses) {
        val clazz = runCatching { mutableClassDefBy(type) }.getOrNull() ?: continue
        for (method in clazz.methods) {
            val insns = method.implementation?.instructions?.toList() ?: continue
            val idx = insns.indexOfFirst { insn ->
                (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
                    insn.getReference<com.android.tools.smali.dexlib2.iface.reference.StringReference>()?.string == "onProfileClick()V"
            }
            if (idx < 0) continue
            val ref = (idx downTo maxOf(0, idx - 12)).map { insns[it] }.firstOrNull { it.opcode == Opcode.NEW_INSTANCE }
                ?.getReference<com.android.tools.smali.dexlib2.iface.reference.TypeReference>()?.type ?: continue
            val lambda = runCatching { mutableClassDefBy(ref) }.getOrNull() ?: continue
            for (m in lambda.methods) {
                if (m.name != "invoke") continue
                val call = m.implementation?.instructions?.firstOrNull { it.opcode == Opcode.INVOKE_INTERFACE }
                    ?.getReference<MethodReference>() ?: continue
                if (call.parameterTypes.isEmpty() && call.returnType == "V") return call.definingClass to call.name
            }
        }
    }
    return null
}

/**
 * В onUserLeaveHint главной активити объект «картинки в картинке» получается вызовом метода и проверяется
 * на null. После получения он пропускается через TvMode.filterLeaveHint, который возвращает null, если
 * уход в мини-окно нужно пропустить.
 */
private fun hookLeaveHint(): Boolean {
    val activity = runCatching { mutableClassDefBy(MAIN_ACTIVITY_TYPE) }.getOrNull() ?: return false
    val method = activity.methods.firstOrNull {
        it.name == "onUserLeaveHint" && it.parameterTypes.isEmpty() && it.implementation != null
    } ?: return false
    val instructions = method.instructions.toList()
    val index = instructions.indexOfFirst { it.opcode == Opcode.MOVE_RESULT_OBJECT }
    if (index <= 0) return false
    val ref = instructions[index - 1].getReference<MethodReference>() ?: return false
    val type = ref.returnType
    if (!type.startsWith("L")) return false
    val register = (instructions[index] as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA
    if (register > 15) return false
    method.addInstructions(
        index + 1,
        """
            invoke-static {v$register}, $TV_MODE->filterLeaveHint(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$register
            check-cast v$register, $type
        """,
    )
    return true
}

/**
 * setPlayWhenReady в ExoPlayerImpl переименован обфускатором; его имя берётся из BasePlayer.play(),
 * который вызывает setPlayWhenReady(true).
 */
private fun hookPlayer(exoPlayerImpl: String?, basePlayer: String?): String? {
    if (exoPlayerImpl == null || basePlayer == null) return null
    val play = mutableClassDefBy(basePlayer).methods.firstOrNull {
        it.name == "play" && it.parameterTypes.isEmpty() && it.implementation != null
    } ?: return null
    val setPlayWhenReady = play.implementation!!.instructions.firstNotNullOfOrNull { instruction ->
        if (instruction.opcode != Opcode.INVOKE_VIRTUAL && instruction.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return@firstNotNullOfOrNull null
        val ref = instruction.getReference<MethodReference>() ?: return@firstNotNullOfOrNull null
        if (ref.parameterTypes.map { it.toString() } == listOf("Z") && ref.returnType == "V") ref.name else null
    } ?: return null
    val method = mutableClassDefBy(exoPlayerImpl).methods.firstOrNull {
        it.name == setPlayWhenReady && it.parameterTypes.map { p -> p.toString() } == listOf("Z") &&
            it.returnType == "V" && it.implementation != null
    } ?: return null
    method.addInstructions(
        0,
        """
            invoke-static/range {p0 .. p1}, $TV_PLAYER->onPlayWhenReady(Ljava/lang/Object;Z)Z
            move-result p1
        """,
    )
    return "$exoPlayerImpl->$setPlayWhenReady(Z)V"
}

private fun isOrientationCall(instruction: com.android.tools.smali.dexlib2.iface.instruction.Instruction): Boolean {
    if (instruction.opcode != Opcode.INVOKE_VIRTUAL && instruction.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return false
    val ref = instruction.getReference<MethodReference>() ?: return false
    return ref.definingClass == ACTIVITY && ref.name == "setRequestedOrientation" &&
        ref.parameterTypes.map { it.toString() } == listOf("I") && ref.returnType == "V"
}

/** LEANBACK_LAUNCHER у главной активити, баннер 320×180, uses-feature для телевизора. */
private fun addTvManifestEntries() {
    val banner = resourceFile("res/drawable-xhdpi/$BANNER.png")
    banner.parentFile.mkdirs()
    val bytes = object {}.javaClass.getResourceAsStream("/tv/$BANNER.png")?.use { it.readBytes() }
        ?: fail("TV banner resource is missing")
    banner.writeBytes(bytes)

    document("AndroidManifest.xml").use { document ->
        val manifest = document.documentElement
        val application = document.getElementsByTagName("application").item(0) as Element
        application.setAttribute("android:banner", "@drawable/$BANNER")

        // Приложение не требует сенсорного экрана; поддерживает Android TV.
        val features = document.getElementsByTagName("uses-feature")
        val existing = (0 until features.length).map { features.item(it) as Element }
        fun feature(name: String) {
            val element = existing.firstOrNull { it.getAttribute("android:name") == name }
                ?: document.createElement("uses-feature").also {
                    it.setAttribute("android:name", name)
                    manifest.insertBefore(it, application)
                }
            element.setAttribute("android:required", "false")
        }
        feature("android.hardware.touchscreen")
        feature("android.software.leanback")

        // Значок в лаунчере Android TV.
        val activities = document.getElementsByTagName("activity")
        val main = (0 until activities.length).map { activities.item(it) as Element }
            .firstOrNull { it.getAttribute("android:name") == MAIN_ACTIVITY }
            ?: fail("$MAIN_ACTIVITY not found in the manifest")
        main.setAttribute("android:banner", "@drawable/$BANNER")
        val filters = main.getElementsByTagName("intent-filter")
        val launcherFilter = (0 until filters.length).map { filters.item(it) as Element }.firstOrNull { filter ->
            val categories = filter.getElementsByTagName("category")
            (0 until categories.length).any {
                (categories.item(it) as Element).getAttribute("android:name") == "android.intent.category.LAUNCHER"
            }
        } ?: fail("Launcher intent filter not found")
        val leanback = document.createElement("category")
        leanback.setAttribute("android:name", "android.intent.category.LEANBACK_LAUNCHER")
        launcherFilter.appendChild(leanback)
    }
}
