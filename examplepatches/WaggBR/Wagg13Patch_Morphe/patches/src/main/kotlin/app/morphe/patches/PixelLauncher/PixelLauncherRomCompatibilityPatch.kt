/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pixellauncher

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.string
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// ============================================================================
// VERSÃO SUPORTADA: Pixel Launcher 16 (versionCode 907, minSdk 36). NÃO TESTADO em aparelho.
//
// Por que o launcher não roda fora de um Pixel: lá ele é app privilegiado e está na whitelist de
// hidden API. Em qualquer outra ROM é um app comum. A análise estática do dex achou três
// classes de problema, todas tratadas aqui:
//
//  1. Hidden API. O código usa direto android.app.ActivityThread, ActivityOptions.setLaunchCookie,
//     DeviceConfig.* etc. Sem whitelist o runtime bloqueia (NoSuchMethodError). Solução:
//     CompatShim.init() libera as exceções no início de LauncherApplication.<init>.
//
//  2. DeviceConfig. DeviceConfigHelper (Quickstep), w7/m0 (flags) e MySettingsFragment leem o
//     namespace "launcher" no startup e registram listener. Isso pede READ_DEVICE_CONFIG
//     (signature|privileged). Solução: as 8 chamadas viram CompatShim.deviceConfig*, que devolvem
//     o default do chamador se o sistema recusar.
//     NÃO reescrito: DeviceConfig.getProperties em DeviceConfigHelper.recreateConfig (o tipo de
//     retorno é DeviceConfig$Properties, que o módulo de extensão não consegue declarar); só roda
//     quando uma preferência de feature flag muda.
//
//  3. Animação de abertura remota. ActivityOptions.makeRemoteAnimation / makeRemoteTransition /
//     setRemoteTransition fazem o system_server lançar SecurityException se o app não tem
//     CONTROL_REMOTE_APP_TRANSITION_ANIMATIONS (SafeActivityOptions.checkPermissions, conferido no
//     AOSP). Sem fallback NENHUM app abre pela tela inicial. As 9 chamadas viram
//     CompatShim.make*/set*, que usam ActivityOptions.makeBasic() (animação padrão da ROM) quando
//     a permissão não foi concedida e o comportamento original quando foi (root/privapp).
//
//  4. Registro de animações remotas na Activity. Launcher.onCreate chama
//     Activity.registerRemoteAnimations(definition), recusado pelo system_server com a mesma
//     SecurityException (crash no onCreate, antes de qualquer UI). As 2 chamadas (register no
//     onCreate e unregister no onDestroy) viram CompatShim.register/unregisterRemoteAnimations,
//     que pulam o registro quando a permissão não foi concedida. O chamador muda de lugar entre
//     builds (R8 inline), por isso as fingerprints ancoram na chamada, não no método.
//
//  5. Monitor de gesto. InputManagerGlobal.monitorGestureInput (usado pelo InputMonitorCompat para
//     os monitores "minus-one" do feed e "swipe-up" do quickstep) exige MONITOR_INPUT
//     (signature|privileged): sem ela a thread UiThreadHelper morre com SecurityException e o
//     processo cai antes da UI. O construtor passa pelo CompatShim.monitorGestureInput (null sem a
//     permissão), os consumidores de mInputMonitor (getSurface/dispose/pilferPointers) ficam
//     null-safe e getInputReceiver devolve um canal inerte (o receiver nunca fica null). O
//     runnable do overlay "minus-one" vira early-return sem MONITOR_INPUT (reparent(null) NPEia).
//
//  6. TaskFragmentOrganizer (overlay do feed Google). registerOrganizer exige MANAGE_ACTIVITY_TASKS
//     (signature|privileged): SecurityException na thread TaskFragmentOverlay. O dispatcher que
//     registra (b6.b0/C2.A) vira early-return sem a permissão, e os dois pontos que aplicam
//     transações (b6.e0.run, TaskFragmentOverlayManager.d) passam pelo CompatShim
//     .applySystemTransaction — num organizador não registrado o servidor rejeita o apply também.
//
//  7. Settings @hide. Desde o S, keys de Settings anotadas com @hide só são legíveis por
//     system_server/system apps (a menos que @Readable). Settings.Secure.getInt
//     ("search_all_entrypoints_enabled") — lido pelo SettingsCache no loader — lança
//     SecurityException mesmo com default (o default só cobre key ausente). O getInt de
//     SettingsCache (computeNewValue na build 907; updateValue na pré-instalada de Xiaomi)
//     passa por shims que devolvem o default do chamador quando o sistema recusa a leitura.
//
//  8. Modo de navegação. WindowManagerProxy.getNavigationMode lê o recurso estático
//     config_navBarInteractionMode — que fica 0 (3 botões) em ROMs que não alternam o RRO da
//     navbar quando o usuário muda o modo (HyperOS). O valor lido é sobrescrito com o modo vivo
//     (Settings.Secure.navigation_mode, @Readable desde o Q); falha de leitura devolve o config.
//
//  9. DesktopExperienceFlag. O construtor mudou no meio do ciclo do Android 16: QPR1 e anteriores
//     (ex.: HyperOS 16 do Xiaomi) só têm (BooleanSupplier, boolean); QPR2+/17 só têm
//     (BooleanSupplier, boolean, String name). Nenhum existe nos dois lados, então os <clinit>
//     (RecentsWindowFlags, TaskbarDesktopExperienceFlags, TouchInteractionHandler,
//     RecentsWindowProtoLogProxy) passam a construir via CompatShim.newDesktopExperienceFlag
//     (reflexão: tenta o 3-arg, cai para o 2-arg). isTrue() existe em ambos.
//
// O QUE ESTE PATCH NÃO RESOLVE (precisa da ROM, não é patchável no app):
//  - Gestos de navegação e Recents. TouchInteractionService só é usado pelo sistema se o
//    config_recentsComponentName da ROM apontar para este pacote. Sem isso, use navegação por 3
//    botões na ROM e este launcher como Home.
//  - Permissões de assinatura (STATUS_BAR, START_TASKS_FROM_RECENTS, MANAGE_ACTIVITY_TASKS...):
//    recursos que dependem delas ficam inertes, mas o launcher não deve cair.
//
// Cada contagem esperada abaixo vem do inventário do dex (androguard) da versão 907. Se não bater,
// o patch aborta: melhor falhar do que aplicar pela metade em outra versão.
// ============================================================================

private const val EXT = "Lapp/morphe/extension/pixellauncher/CompatShim;"

private const val DEVICE_CONFIG = "Landroid/provider/DeviceConfig;"
private const val DEVICE_CONFIG_LISTENER = "Landroid/provider/DeviceConfig\$OnPropertiesChangedListener;"
private const val ACTIVITY_OPTIONS = "Landroid/app/ActivityOptions;"
private const val REMOTE_ANIMATION_ADAPTER = "Landroid/view/RemoteAnimationAdapter;"
private const val REMOTE_TRANSITION = "Landroid/window/RemoteTransition;"

private const val VIEW = "Landroid/view/View;"
private const val ITEM_INFO = "Lcom/android/launcher3/model/data/ItemInfo;"
private const val OPTIONS_WRAPPER = "Lcom/android/launcher3/util/ActivityOptionsWrapper;"

private const val INPUT_MANAGER_GLOBAL = "Landroid/hardware/input/InputManagerGlobal;"
private const val INPUT_MONITOR = "Landroid/view/InputMonitor;"
private const val MONITOR_COMPAT = "Lcom/android/systemui/shared/system/InputMonitorCompat;"
private const val TASK_FRAGMENT_ORGANIZER = "Landroid/window/TaskFragmentOrganizer;"

// chamada original (smali sem registradores) -> chamada estática na extensão
private val DEVICE_CONFIG_REWRITES = mapOf(
    "$DEVICE_CONFIG->getBoolean(Ljava/lang/String;Ljava/lang/String;Z)Z" to
        "$EXT->deviceConfigGetBoolean(Ljava/lang/String;Ljava/lang/String;Z)Z",
    "$DEVICE_CONFIG->getInt(Ljava/lang/String;Ljava/lang/String;I)I" to
        "$EXT->deviceConfigGetInt(Ljava/lang/String;Ljava/lang/String;I)I",
    "$DEVICE_CONFIG->addOnPropertiesChangedListener(Ljava/lang/String;Ljava/util/concurrent/Executor;$DEVICE_CONFIG_LISTENER)V" to
        "$EXT->deviceConfigAddListener(Ljava/lang/String;Ljava/util/concurrent/Executor;Ljava/lang/Object;)V",
    "$DEVICE_CONFIG->removeOnPropertiesChangedListener($DEVICE_CONFIG_LISTENER)V" to
        "$EXT->deviceConfigRemoveListener(Ljava/lang/Object;)V",
)

private val REMOTE_ANIMATION_REWRITES = mapOf(
    "$ACTIVITY_OPTIONS->makeRemoteAnimation($REMOTE_ANIMATION_ADAPTER$REMOTE_TRANSITION)$ACTIVITY_OPTIONS" to
        "$EXT->makeRemoteAnimation(Ljava/lang/Object;Ljava/lang/Object;)$ACTIVITY_OPTIONS",
    "$ACTIVITY_OPTIONS->makeRemoteTransition($REMOTE_TRANSITION)$ACTIVITY_OPTIONS" to
        "$EXT->makeRemoteTransition(Ljava/lang/Object;)$ACTIVITY_OPTIONS",
    // invoke-virtual vira invoke-static: o receptor passa a ser o primeiro argumento.
    "$ACTIVITY_OPTIONS->setRemoteTransition($REMOTE_TRANSITION)$ACTIVITY_OPTIONS" to
        "$EXT->setRemoteTransition(${ACTIVITY_OPTIONS}Ljava/lang/Object;)$ACTIVITY_OPTIONS",
)

// O registro das animações na Activity (Launcher.onCreate / QuickstepLauncher.onDestroy) é recusado
// pelo system_server sem CONTROL_REMOTE_APP_TRANSITION_ANIMATIONS (SecurityException no onCreate).
// invoke-virtual vira invoke-static: o receptor (a Activity) passa a ser o primeiro argumento.
private val REMOTE_ANIMATION_REGISTRATION_REWRITES = mapOf(
    "Landroid/app/Activity;->registerRemoteAnimations(Landroid/view/RemoteAnimationDefinition;)V" to
        "$EXT->registerRemoteAnimations(Ljava/lang/Object;Ljava/lang/Object;)V",
    "Landroid/app/Activity;->unregisterRemoteAnimations()V" to
        "$EXT->unregisterRemoteAnimations(Ljava/lang/Object;)V",
)

// InputManagerGlobal (@hide) -> monitorGestureInput exige MONITOR_INPUT (signature|privileged). Sem
// a permissão o shim devolve null e o launcher segue sem monitor de gesto. invoke-virtual vira
// invoke-static: o InputManagerGlobal passa a ser o primeiro argumento; o retorno Object recebe
// check-cast no patch (InputMonitor é @hide e a extensão não pode declará-lo).
private val GESTURE_MONITOR_ORIGINAL =
    "$INPUT_MANAGER_GLOBAL->monitorGestureInput(Ljava/lang/String;I)$INPUT_MONITOR"

// Consumidores de mInputMonitor dentro do InputMonitorCompat ficam null-safe (o campo fica null
// sem MONITOR_INPUT). invoke-virtual vira invoke-static com o monitor como primeiro argumento.
private val INPUT_MONITOR_NULL_SAFE_REWRITES = mapOf(
    "$INPUT_MONITOR->getSurface()Landroid/view/SurfaceControl;" to
        "$EXT->inputMonitorGetSurface(Ljava/lang/Object;)Landroid/view/SurfaceControl;",
    "$INPUT_MONITOR->dispose()V" to
        "$EXT->inputMonitorDispose(Ljava/lang/Object;)V",
    "$INPUT_MONITOR->pilferPointers()V" to
        "$EXT->inputMonitorPilferPointers(Ljava/lang/Object;)V",
)

// applySystemTransaction num organizador não registrado é rejeitado pelo servidor (e o registro
// em si exige MANAGE_ACTIVITY_TASKS). invoke-virtual vira invoke-static: o organizador passa a ser
// o primeiro argumento e o shim pula a chamada sem a permissão.
private val TASK_FRAGMENT_APPLY_REWRITES = mapOf(
    "$TASK_FRAGMENT_ORGANIZER->applySystemTransaction(Landroid/window/WindowContainerTransaction;I${REMOTE_TRANSITION})V" to
        "$EXT->applySystemTransaction(Ljava/lang/Object;Ljava/lang/Object;ILjava/lang/Object;)V",
)

// Keys @hide de Settings são restritas a system apps desde o S: o getInt com default só cobre
// "key ausente", a SecurityException propaga e mata o processo (crash no loader thread). Os 3
// getInt do SettingsCache passam por shims que devolvem o default quando o sistema recusa.
// ATENÇÃO: o primeiro parâmetro do shim é ContentResolver (tipado igual ao Java) — declarar
// Ljava/lang/Object; aqui gera NoSuchMethodError em runtime (descritor não bate).
private val SETTINGS_GET_INT_REWRITES = mapOf(
    "Landroid/provider/Settings\$System;->getInt(Landroid/content/ContentResolver;Ljava/lang/String;I)I" to
        "$EXT->settingsSystemGetInt(Landroid/content/ContentResolver;Ljava/lang/String;I)I",
    "Landroid/provider/Settings\$Global;->getInt(Landroid/content/ContentResolver;Ljava/lang/String;I)I" to
        "$EXT->settingsGlobalGetInt(Landroid/content/ContentResolver;Ljava/lang/String;I)I",
    "Landroid/provider/Settings\$Secure;->getInt(Landroid/content/ContentResolver;Ljava/lang/String;I)I" to
        "$EXT->settingsSecureGetInt(Landroid/content/ContentResolver;Ljava/lang/String;I)I",
)

// ---- fingerprints -----------------------------------------------------------

private object LauncherApplicationConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/android/launcher3/LauncherApplication;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(),
)

// ActivityOptions remotas
private object QuickstepTransitionLaunchOptionsFingerprint : Fingerprint(
    definingClass = "Lcom/android/launcher3/QuickstepTransitionManager;",
    returnType = OPTIONS_WRAPPER,
    parameters = listOf(VIEW, ITEM_INFO),
    filters = listOf(
        methodCall(smali = "$ACTIVITY_OPTIONS->makeRemoteAnimation($REMOTE_ANIMATION_ADAPTER$REMOTE_TRANSITION)$ACTIVITY_OPTIONS"),
    ),
)

private object AddItemActivityOnLongClickFingerprint : Fingerprint(
    definingClass = "Lcom/android/launcher3/dragndrop/AddItemActivity;",
    name = "onLongClick",
    returnType = "Z",
    parameters = listOf(VIEW),
)

// Lambda sintético do Taskbar (hoje TaskbarActivityContext$$ExternalSyntheticLambda10.run). O número do
// lambda muda entre builds (foi o que derrubou o patch na primeira tentativa), então não ancoramos
// no nome: achamos o run()V sem parâmetros que chama ActivityOptions.setRemoteTransition.
private object TaskbarFadeOutLambdaFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(smali = "$ACTIVITY_OPTIONS->setRemoteTransition($REMOTE_TRANSITION)$ACTIVITY_OPTIONS"),
    ),
)

// O chamador de Activity.registerRemoteAnimations muda de lugar entre builds (o R8 mantém
// QuickstepTransitionManager.registerRemoteAnimations numa build e inline em Launcher.onCreate na
// outra), então encontramos pelo conteúdo: o método que faz a chamada.
private object RegisterRemoteAnimationsCallerFingerprint : Fingerprint(
    filters = listOf(
        methodCall(smali = "Landroid/app/Activity;->registerRemoteAnimations(Landroid/view/RemoteAnimationDefinition;)V"),
    ),
)

private object UnregisterRemoteAnimationsCallerFingerprint : Fingerprint(
    filters = listOf(
        methodCall(smali = "Landroid/app/Activity;->unregisterRemoteAnimations()V"),
    ),
)

// InputMonitorCompat não é ofuscado (com.android.systemui.shared.system.* é mantido pelo R8) e é o
// gargalo único dos monitores de gesto ("minus-one" do feed, "swipe-up" do quickstep). Os
// chamadores (b6.d/C2.d etc.) mudam de nome entre builds, então tudo é ancorado aqui dentro.
private object InputMonitorCompatInitFingerprint : Fingerprint(
    definingClass = MONITOR_COMPAT,
    name = "<init>",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "I"),
)

private object InputMonitorCompatGetSurfaceFingerprint : Fingerprint(
    definingClass = MONITOR_COMPAT,
    name = "getSurface",
    returnType = "Landroid/view/SurfaceControl;",
)

private object InputMonitorCompatDisposeFingerprint : Fingerprint(
    definingClass = MONITOR_COMPAT,
    name = "dispose",
    returnType = "V",
)

private object InputMonitorCompatPilferPointersFingerprint : Fingerprint(
    definingClass = MONITOR_COMPAT,
    name = "pilferPointers",
    returnType = "V",
)

private object InputMonitorCompatGetInputReceiverFingerprint : Fingerprint(
    definingClass = MONITOR_COMPAT,
    name = "getInputReceiver",
    returnType = "Lcom/android/systemui/shared/system/InputChannelCompat\$InputEventReceiver;",
)

// Runnable que cria o monitor "minus-one" (overlay do feed Google). Nome ofuscado muda entre
// builds (b6.d/C2.d...), então: a string "minus-one" existe em UM único método do APK inteiro.
// (filters ordenados não servem aqui: a string vem antes do <init> no bytecode.)
private object MinusOneMonitorRunnableFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    strings = listOf("minus-one"),
)

// Dispatcher do overlay (b6.b0/C2.A): registra o TaskFragmentOrganizer (crash de
// MANAGE_ACTIVITY_TASKS sem a permissão). registerOrganizer tem um único chamador no APK.
private object TaskFragmentOverlayDispatcherFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        methodCall(smali = "$TASK_FRAGMENT_ORGANIZER->registerOrganizer(Z)V"),
    ),
)

// Os dois pontos que aplicam transações (b6.e0.run e o manager b6.f0.d) — diferenciados pelos
// parâmetros, ambos void com uma única chamada a applySystemTransaction.
private object TaskFragmentApplyRunnableFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(smali = "$TASK_FRAGMENT_ORGANIZER->applySystemTransaction(Landroid/window/WindowContainerTransaction;I${REMOTE_TRANSITION})V"),
    ),
)

private object TaskFragmentApplyManagerFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(
        methodCall(smali = "$TASK_FRAGMENT_ORGANIZER->applySystemTransaction(Landroid/window/WindowContainerTransaction;I${REMOTE_TRANSITION})V"),
    ),
)

// Ancorado na chamada a Settings$Secure.getInt em vez de nome/assinatura: em outras variantes do
// 907 (ex.: build pré-instalada em Xiaomi) o método se chama updateValue(void) em vez de
// computeNewValue((Uri)Z) — a chamada getInt é o que não muda.
private object SettingsCacheComputeNewValueFingerprint : Fingerprint(
    definingClass = "Lcom/android/launcher3/util/SettingsCache;",
    filters = listOf(
        methodCall(smali = "Landroid/provider/Settings\$Secure;->getInt(Landroid/content/ContentResolver;Ljava/lang/String;I)I"),
    ),
)

private object WindowManagerProxyGetNavigationModeFingerprint : Fingerprint(
    definingClass = "Lcom/android/launcher3/util/window/WindowManagerProxy;",
    name = "getNavigationMode",
    returnType = "Lcom/android/launcher3/util/NavigationMode;",
)

// shouldShowSystemDecors exige INTERNAL_SYSTEM_WINDOW (crash no onCreate na factory do dagger).
// Ambas as interfaces (IWindowManager do binder e WindowManager do framework) caem no mesmo shim.
private val SYSTEM_DECORS_REWRITES = mapOf(
    "Landroid/view/IWindowManager;->shouldShowSystemDecors(I)Z" to
        "$EXT->shouldShowSystemDecors(Ljava/lang/Object;I)Z",
    "Landroid/view/WindowManager;->shouldShowSystemDecors(I)Z" to
        "$EXT->shouldShowSystemDecors(Ljava/lang/Object;I)Z",
)

private object DecorationsRepoFactoryFingerprint : Fingerprint(
    definingClass = "Lcom/android/app/displaylib/DisplaysWithDecorationsRepositoryImpl_Factory;",
    filters = listOf(methodCall(smali = "Landroid/view/IWindowManager;->shouldShowSystemDecors(I)Z")),
)

private object DecorationsRepoCallbackFingerprint : Fingerprint(
    definingClass = "Lcom/android/app/displaylib/DisplaysWithDecorationsRepositoryImpl\$decorationEvents\$1\$callback\$1;",
    filters = listOf(methodCall(smali = "Landroid/view/IWindowManager;->shouldShowSystemDecors(I)Z")),
)

private object TaskbarManagerDecorationsFingerprint : Fingerprint(
    // sem definingClass: TaskbarManager (build C2.x) / TaskbarManagerImpl (outras variantes)
    filters = listOf(methodCall(smali = "Landroid/view/WindowManager;->shouldShowSystemDecors(I)Z")),
)

// registerRemoteAnimationForNextActivityStart exige CONTROL_REMOTE_APP_TRANSITION_ANIMATIONS
// (mesma família do caminho de ActivityOptions, que já tem fallback).
private val REMOTE_ANIM_ATMS_REWRITES = mapOf(
    "Landroid/app/IActivityTaskManager;->registerRemoteAnimationForNextActivityStart(Ljava/lang/String;Landroid/view/RemoteAnimationAdapter;Landroid/os/IBinder;)V" to
        "$EXT->registerRemoteAnimationForNextActivityStart(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V",
)

private object RemoteAnimAtmsFingerprint : Fingerprint(
    definingClass = "Lcom/android/launcher3/uioverrides/QuickstepInteractionHandler;",
    filters = listOf(methodCall(smali = "Landroid/app/IActivityTaskManager;->registerRemoteAnimationForNextActivityStart(Ljava/lang/String;Landroid/view/RemoteAnimationAdapter;Landroid/os/IBinder;)V")),
)

// register/unregisterSystemGestureExclusionListener são chamadas privilegiadas do WM.
private val GESTURE_EXCLUSION_REWRITES = mapOf(
    "Landroid/view/IWindowManager;->registerSystemGestureExclusionListener(Landroid/view/ISystemGestureExclusionListener;I)V" to
        "$EXT->registerSystemGestureExclusionListener(Ljava/lang/Object;Ljava/lang/Object;I)V",
    "Landroid/view/IWindowManager;->unregisterSystemGestureExclusionListener(Landroid/view/ISystemGestureExclusionListener;I)V" to
        "$EXT->unregisterSystemGestureExclusionListener(Ljava/lang/Object;Ljava/lang/Object;I)V",
)

private object GestureExclusionRegisterFingerprint : Fingerprint(
    definingClass = "Lcom/android/quickstep/util/GestureExclusionManager\$addListener\$1;",
    filters = listOf(methodCall(smali = "Landroid/view/IWindowManager;->registerSystemGestureExclusionListener(Landroid/view/ISystemGestureExclusionListener;I)V")),
)

private object GestureExclusionUnregisterFingerprint : Fingerprint(
    definingClass = "Lcom/android/quickstep/util/GestureExclusionManager\$removeListener\$1;",
    filters = listOf(methodCall(smali = "Landroid/view/IWindowManager;->unregisterSystemGestureExclusionListener(Landroid/view/ISystemGestureExclusionListener;I)V")),
)

// DesktopExperienceFlag: o construtor mudou no meio do ciclo do Android 16 (QPR1-: 2-arg sem
// name; QPR2+/17: 3-arg com name) — nenhum existe nos dois lados, então os <clinit> passam a
// construir a flag via reflexão no shim (tenta o 3-arg, cai para o 2-arg).
private const val DESKTOP_FLAG_CTOR_3ARG =
    "Landroid/window/DesktopExperienceFlags\$DesktopExperienceFlag;-><init>(Ljava/util/function/BooleanSupplier;ZLjava/lang/String;)V"

// Defining classes for DesktopExperienceFlag <clinit> fingerprints (Fingerprint.definingClass is internal in patcher 2.9.0)
private const val RECENTS_WINDOW_FLAGS_CLASS = "Lcom/android/quickstep/window/RecentsWindowFlags;"
private const val TASKBAR_DESKTOP_FLAGS_CLASS = "Lcom/android/launcher3/taskbar/TaskbarDesktopExperienceFlags;"
private const val TOUCH_INTERACTION_HANDLER_CLASS = "Lcom/android/quickstep/TouchInteractionHandler;"
private const val RECENTS_WINDOW_PROTO_LOG_CLASS = "Lcom/android/quickstep/util/RecentsWindowProtoLogProxy;"

private const val SEARCH_SESSION_ORIGINAL =
    "Landroid/app/search/SearchUiManager;->createSearchSession(Landroid/app/search/SearchContext;)Landroid/app/search/SearchSession;"

private object DesktopFlagClinitRecentsWindowFingerprint : Fingerprint(
    definingClass = "Lcom/android/quickstep/window/RecentsWindowFlags;",
    filters = listOf(methodCall(smali = DESKTOP_FLAG_CTOR_3ARG)),
)

private object DesktopFlagClinitTaskbarFingerprint : Fingerprint(
    definingClass = "Lcom/android/launcher3/taskbar/TaskbarDesktopExperienceFlags;",
    filters = listOf(methodCall(smali = DESKTOP_FLAG_CTOR_3ARG)),
)

private object DesktopFlagClinitTouchInteractionFingerprint : Fingerprint(
    definingClass = "Lcom/android/quickstep/TouchInteractionHandler;",
    filters = listOf(methodCall(smali = DESKTOP_FLAG_CTOR_3ARG)),
)

private object DesktopFlagClinitProtoLogFingerprint : Fingerprint(
    definingClass = "Lcom/android/quickstep/util/RecentsWindowProtoLogProxy;",
    filters = listOf(methodCall(smali = DESKTOP_FLAG_CTOR_3ARG)),
)

// getActivityOverrides (LauncherApps) é API de sistema ("Caller can't access shortcut
// information") — crash no primeiro load do workspace. O shim devolve um mapa vazio.
private object SystemApiWrapperOverridesFingerprint : Fingerprint(
    definingClass = "Lcom/android/launcher3/uioverrides/SystemApiWrapper;",
    name = "getActivityOverrides",
)

// Métodos de SearchSession chamados SEM null-check no launcher (a session fica null na MIUI):
// register/query/notifyEvent viram shims no-op; destroy/unregister já são null-checked pelo app.
private val SEARCH_SESSION_SAFE_REWRITES = mapOf(
    "Landroid/app/search/SearchSession;->registerEmptyQueryResultUpdateCallback(Ljava/util/concurrent/Executor;Landroid/app/search/SearchSession\$Callback;)V" to
        "$EXT->searchSessionRegisterEmptyCallback(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V",
    "Landroid/app/search/SearchSession;->query(Landroid/app/search/Query;Ljava/util/concurrent/Executor;Ljava/util/function/Consumer;)V" to
        "$EXT->searchSessionQuery(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V",
    "Landroid/app/search/SearchSession;->notifyEvent(Landroid/app/search/Query;Landroid/app/search/SearchTargetEvent;)V" to
        "$EXT->searchSessionNotifyEvent(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V",
)

private object SearchSessionRegisterCallbackFingerprint : Fingerprint(
    filters = listOf(methodCall(smali = "Landroid/app/search/SearchSession;->registerEmptyQueryResultUpdateCallback(Ljava/util/concurrent/Executor;Landroid/app/search/SearchSession\$Callback;)V")),
)

private object SearchSessionQueryFingerprint : Fingerprint(
    filters = listOf(methodCall(smali = "Landroid/app/search/SearchSession;->query(Landroid/app/search/Query;Ljava/util/concurrent/Executor;Ljava/util/function/Consumer;)V")),
)

private object SearchSessionNotifyEventFingerprint : Fingerprint(
    filters = listOf(methodCall(smali = "Landroid/app/search/SearchSession;->notifyEvent(Landroid/app/search/Query;Landroid/app/search/SearchTargetEvent;)V")),
)

// Runnable do search session (obfuscado, nome muda entre builds): getSystemService(SearchUiManager)
// devolve null na MIUI (sem o serviço de busca do Pixel) e o runnable NPEia. O call site do
// createSearchSession é único no APK inteiro.
private object SearchSessionRunnableFingerprint : Fingerprint(
    filters = listOf(
        methodCall(smali = "Landroid/app/search/SearchUiManager;->createSearchSession(Landroid/app/search/SearchContext;)Landroid/app/search/SearchSession;"),
    ),
)

// Runnable do botão "Pesquisar Google" (i1.run no 907; nome ofuscado). A string de log "Search button
// tapped" existe em UM único método do APK. O caminho original faz gRPC ao app do Google, recusado
// ("1st-party only") para APK reassinado, então a busca nunca abria.
private object SearchGoogleTapFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    strings = listOf("Search button tapped"),
)

// Tela raiz de configurações do launcher: onViewCreated roda depois de montar as preferências, então
// dá para anexar a entrada "Personalização (Morphe)" (ícones temáticos, forma do ícone, grade).
private object SettingsFragmentOnViewCreatedFingerprint : Fingerprint(
    definingClass = "Lcom/android/launcher3/settings/SettingsActivity\$LauncherSettingsFragment;",
    name = "onViewCreated",
)

private object TaskbarLaunchDesktopAppFingerprint : Fingerprint(
    definingClass = "Lcom/android/launcher3/taskbar/TaskbarActivityContext;",
    name = "launchDesktopApp",
    returnType = "V",
    parameters = listOf("Landroid/content/Intent;", ITEM_INFO, "I"),
)

private object WidgetPickerInteractionFingerprint : Fingerprint(
    definingClass = "Lcom/android/launcher3/widgetpicker/WidgetPickerComposeWrapperImpl\$Companion\$buildEventListeners\$1;",
    name = "onWidgetInteraction",
    returnType = "V",
    parameters = listOf("Lcom/android/launcher3/widgetpicker/ui/WidgetInteractionInfo;"),
)

// Ancorado no conteúdo (chamada a ActivityOptions.makeRemoteAnimation) em vez do nome: em builds
// mais novos o método pode ser renomeado/obfuscado, mas o fluxo (e a chamada remota) permanece.
private object RecentsActivityStartHomeFingerprint : Fingerprint(
    definingClass = "Lcom/android/quickstep/RecentsActivity;",
    returnType = "V",
    parameters = listOf("Ljava/lang/Runnable;"),
    filters = listOf(
        methodCall(smali = "$ACTIVITY_OPTIONS->makeRemoteAnimation($REMOTE_ANIMATION_ADAPTER$REMOTE_TRANSITION)$ACTIVITY_OPTIONS"),
    ),
)

private object RecentsActivityLaunchOptionsFingerprint : Fingerprint(
    definingClass = "Lcom/android/quickstep/RecentsActivity;",
    returnType = OPTIONS_WRAPPER,
    parameters = listOf(VIEW, ITEM_INFO),
    filters = listOf(
        methodCall(smali = "$ACTIVITY_OPTIONS->makeRemoteAnimation($REMOTE_ANIMATION_ADAPTER$REMOTE_TRANSITION)$ACTIVITY_OPTIONS"),
    ),
)

// Mesmo tratamento: ancora no conteúdo (chamada remota) em vez do nome, para sobreviver a renames.
private object RecentsWindowStartHomeFingerprint : Fingerprint(
    definingClass = "Lcom/android/quickstep/window/RecentsWindowManager;",
    returnType = "V",
    parameters = listOf("Ljava/lang/Runnable;"),
    filters = listOf(
        methodCall(smali = "$ACTIVITY_OPTIONS->makeRemoteAnimation($REMOTE_ANIMATION_ADAPTER$REMOTE_TRANSITION)$ACTIVITY_OPTIONS"),
    ),
)

private object RecentsWindowLaunchOptionsFingerprint : Fingerprint(
    definingClass = "Lcom/android/quickstep/window/RecentsWindowManager;",
    returnType = OPTIONS_WRAPPER,
    parameters = listOf(VIEW, ITEM_INFO),
    filters = listOf(
        methodCall(smali = "$ACTIVITY_OPTIONS->makeRemoteAnimation($REMOTE_ANIMATION_ADAPTER$REMOTE_TRANSITION)$ACTIVITY_OPTIONS"),
    ),
)

// DeviceConfig
private object DeviceConfigHelperPropProviderFingerprint : Fingerprint(
    definingClass = "Lcom/android/quickstep/util/DeviceConfigHelper\$1;",
    name = "get",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/Object;"),
)

private object DeviceConfigHelperConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/android/quickstep/util/DeviceConfigHelper;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("L"),
)

private object DeviceConfigHelperCloseFingerprint : Fingerprint(
    definingClass = "Lcom/android/quickstep/util/DeviceConfigHelper;",
    name = "close",
    returnType = "V",
    parameters = listOf(),
)

private object SettingsFragmentOnCreatePreferencesFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/nexuslauncher/settings/MySettingsFragment;",
    name = "onCreatePreferences",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;", "Ljava/lang/String;"),
)

// Lw7/m0;->a()Z é ofuscado (R8): achado pelo conteúdo. É o único método ()Z que registra listener
// no DeviceConfig (o outro chamador, DeviceConfigHelper.<init>, retorna V).
private object FeatureFlagReaderFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        methodCall(
            smali = "$DEVICE_CONFIG->addOnPropertiesChangedListener(" +
                "Ljava/lang/String;Ljava/util/concurrent/Executor;$DEVICE_CONFIG_LISTENER)V",
            opcode = Opcode.INVOKE_STATIC,
        ),
    ),
)

// ---- reescrita --------------------------------------------------------------

private fun MethodReference.toSmali(): String =
    "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

/**
 * Troca cada chamada listada em [rewrites] por um invoke-static com os mesmos registradores.
 * Devolve quantas trocou. Aborta se a instrução usar a forma /range (não esperada nesta versão).
 */
private fun MutableMethod.redirectCalls(rewrites: Map<String, String>): Int {
    val instructions = implementation?.instructions?.toList() ?: return 0
    var replaced = 0

    instructions.forEachIndexed { index, instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            ?: return@forEachIndexed
        val target = rewrites[reference.toSmali()] ?: return@forEachIndexed

        val invoke = instruction as? FiveRegisterInstruction
            ?: throw PatchException(
                "Pixel Launcher: $definingClass->$name uses a range invoke for ${reference.toSmali()}; " +
                    "this patch only supports the 35c form seen in versionCode 907"
            )

        val registers = listOf(invoke.registerC, invoke.registerD, invoke.registerE, invoke.registerF, invoke.registerG)
            .take(invoke.registerCount)
            .joinToString(", ") { "v$it" }

        replaceInstruction(index, "invoke-static { $registers }, $target")
        replaced++
    }

    return replaced
}

private class Rewrite(
    val fingerprint: Fingerprint,
    val rewrites: Map<String, String>,
    val expected: Int,
    // Fluxos que só existem em tablet/desktop/seletor de widget: se o método não existir nesta
    // build, avisa e segue em vez de derrubar o patch inteiro.
    val optional: Boolean = false,
)

/**
 * DesktopExperienceFlag: troca cada par new-instance + invoke-direct(3-arg) do <clinit> pela
 * construção via reflexão no shim (funciona em frameworks com o ctor 2-arg ou 3-arg). O move-
 * result-object + check-cast tipa o registro para o sput que segue.
 */
private fun BytecodePatchContext.rewriteDesktopFlagClinit(fingerprint: Fingerprint, definingClass: String) {
    val flagType = "Landroid/window/DesktopExperienceFlags\$DesktopExperienceFlag;"
    val method = fingerprint.methodOrNull
    if (method == null) {
        // variante sem essa classe: sem <clinit> não há crash — nada a fazer
        println("Pixel Launcher: optional target not found in this build, skipped: $definingClass")
        return
    }
    val impl = method.implementation!!
    val snapshot = impl.instructions.toList()

    data class Site(val newInstanceIdx: Int, val invokeDirectIdx: Int, val invoke: FiveRegisterInstruction)

    val sites = mutableListOf<Site>()
    snapshot.forEachIndexed { index, ins ->
        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
            ?: return@forEachIndexed
        if (ref.toSmali() != DESKTOP_FLAG_CTOR_3ARG || ins !is FiveRegisterInstruction) {
            return@forEachIndexed
        }
        // o new-instance do mesmo registro é a instrução anterior mais próxima
        val newInstanceIdx = snapshot.subList(0, index).indexOfLast {
            it.opcode == Opcode.NEW_INSTANCE &&
                (it as? ReferenceInstruction)?.reference.let { r ->
                    r is com.android.tools.smali.dexlib2.iface.reference.TypeReference && r.type == flagType
                }
        }
        check(newInstanceIdx >= 0) { "Pixel Launcher: new-instance not found before the 3-arg DesktopExperienceFlag ctor." }
        sites.add(Site(newInstanceIdx, index, ins))
    }
    if (sites.isEmpty()) {
        throw PatchException("Pixel Launcher: no 3-arg DesktopExperienceFlag ctor found in $definingClass.")
    }

    // cirurgia de trás para frente: remoções não deslocam os índices dos sites anteriores
    for (site in sites.reversed()) {
        val invoke = site.invoke
        val regs = listOf(
            invoke.registerC,
            invoke.registerD,
            invoke.registerE,
            invoke.registerF,
            invoke.registerG,
        ).take(invoke.registerCount)
        check(regs.size == 4) { "Pixel Launcher: unexpected register count for DesktopExperienceFlag ctor." }
        val supplier = "v${regs[1]}"
        val devOption = "v${regs[2]}"
        val flagName = "v${regs[3]}"
        val receiver = "v${regs[0]}"

        impl.removeInstruction(site.invokeDirectIdx)
        impl.removeInstruction(site.newInstanceIdx)

        method.addInstructions(
            site.newInstanceIdx,
            """
            invoke-static { $supplier, $devOption, $flagName }, $EXT->newDesktopExperienceFlag(Ljava/lang/Object;ZLjava/lang/String;)Ljava/lang/Object;
            move-result-object $receiver
            check-cast $receiver, $flagType
            """.trimIndent(),
        )
    }
}

/**
 * Aplica o mapa de reescritas a TODOS os métodos que casam com a fingerprint (não só o primeiro).
 * Opcional: se nada casar, apenas registra.
 */
private fun BytecodePatchContext.rewriteAll(fingerprint: Fingerprint, rewrites: Map<String, String>) {
    val matches = fingerprint.matchAllOrNull() ?: return
    for (match in matches) {
        val method = match.method
        val replaced = method.redirectCalls(rewrites)
        println("Pixel Launcher: ${method.definingClass}->${method.name} rewrote $replaced call(s)")
    }
}

@Suppress("unused")
val pixelLauncherRomCompatibilityPatch = bytecodePatch(
    name = "ROM compatibility layer",
    description = "Lets Pixel Launcher run on non-Pixel Android 16 ROMs, -tested in HyperOS",
    default = true,
) {
    compatibleWith(PixelLauncherCompatibility.PIXEL_LAUNCHER)

    extendWith("extensions/extension.mpe")

    execute {
        // 1. Hidden API. Antes de qualquer outra coisa do processo (os ContentProviders sobem antes
        //    de Application.onCreate, por isso o gancho é o construtor, não o onCreate).
        //    Chamada estática sem argumentos antes do super-init é válida: não toca em `this`.
        LauncherApplicationConstructorFingerprint.method.addInstructions(
            0,
            "invoke-static {}, $EXT->init()V",
        )

        // 4. Monitor de gesto. InputManagerGlobal.monitorGestureInput exige MONITOR_INPUT
        //    (signature|privileged); sem ela o construtor do InputMonitorCompat explode na thread
        //    UiThreadHelper e derruba o processo antes de qualquer UI. Com o shim o monitor fica
        //    ausente (null) e o launcher segue com o comportamento padrão da ROM. Tudo ancorado no
        //    InputMonitorCompat (classe não ofuscada, igual em qualquer build).
        //
        //    <init>: invoke vira invoke-static (retorna Object) + check-cast para o campo tipado
        //    (InputMonitor é @hide e a extensão não pode declará-lo).
        val monitorInit = InputMonitorCompatInitFingerprint.method
        val monitorInitImpl = monitorInit.implementation!!
        val monitorInitInstructions = monitorInitImpl.instructions.toList()
        val gestureInvokeIndex = monitorInitInstructions.indexOfFirst { ins ->
            val ref = (ins as? ReferenceInstruction)?.reference
            ref is MethodReference && ref.toSmali() == GESTURE_MONITOR_ORIGINAL
        }
        if (gestureInvokeIndex < 0) {
            throw PatchException("Pixel Launcher: monitorGestureInput call not found in InputMonitorCompat.<init>.")
        }
        val gestureInvoke = monitorInitInstructions[gestureInvokeIndex] as FiveRegisterInstruction
        val gestureRegisters = listOf(
            gestureInvoke.registerC,
            gestureInvoke.registerD,
            gestureInvoke.registerE,
            gestureInvoke.registerF,
            gestureInvoke.registerG,
        ).take(gestureInvoke.registerCount).joinToString(", ") { "v$it" }
        val gestureMove = monitorInitInstructions[gestureInvokeIndex + 1] as OneRegisterInstruction
        check(gestureMove.opcode == Opcode.MOVE_RESULT_OBJECT) {
            "Pixel Launcher: monitorGestureInput call is not followed by move-result-object"
        }
        monitorInit.replaceInstruction(
            gestureInvokeIndex,
            "invoke-static { $gestureRegisters }, $EXT->monitorGestureInput(Ljava/lang/Object;Ljava/lang/String;I)Ljava/lang/Object;",
        )
        monitorInit.addInstructions(
            gestureInvokeIndex + 2,
            "check-cast v${gestureMove.registerA}, $INPUT_MONITOR",
        )

        //    getInputReceiver: sem a permissão o método passa a devolver null (o corpo original só
        //    roda com monitor real). O rabo é anexado primeiro e o guarda pula direto para ele.
        //    getInputReceiver: o getInputChannel passa pelo shim. Sem monitor (ou sem permissão) o
        //    shim devolve um canal INERTE real (par aberto e descartado), para o receiver ser
        //    construído normalmente e poder ser descartado depois — nunca fica null (o cleanup do
        //    TouchInteractionHandler derefere o receiver sem null-check).
        val inputReceiverMethod = InputMonitorCompatGetInputReceiverFingerprint.method
        val inputReceiverImpl = inputReceiverMethod.implementation!!
        val receiverInstructions = inputReceiverImpl.instructions.toList()
        val channelInvokeIndex = receiverInstructions.indexOfFirst { ins ->
            val ref = (ins as? ReferenceInstruction)?.reference
            ref is MethodReference && ref.toSmali() == "$INPUT_MONITOR->getInputChannel()Landroid/view/InputChannel;"
        }
        if (channelInvokeIndex < 0) {
            throw PatchException("Pixel Launcher: getInputChannel call not found in InputMonitorCompat.getInputReceiver.")
        }
        val channelInvoke = receiverInstructions[channelInvokeIndex] as FiveRegisterInstruction
        val channelRegisters = listOf(
            channelInvoke.registerC,
            channelInvoke.registerD,
            channelInvoke.registerE,
            channelInvoke.registerF,
            channelInvoke.registerG,
        ).take(channelInvoke.registerCount).joinToString(", ") { "v$it" }
        val channelMove = receiverInstructions[channelInvokeIndex + 1] as OneRegisterInstruction
        check(channelMove.opcode == Opcode.MOVE_RESULT_OBJECT) {
            "Pixel Launcher: getInputChannel call is not followed by move-result-object"
        }
        inputReceiverMethod.replaceInstruction(
            channelInvokeIndex,
            "invoke-static { $channelRegisters }, $EXT->inputMonitorGetChannel(Ljava/lang/Object;)Ljava/lang/Object;",
        )
        inputReceiverMethod.addInstructions(
            channelInvokeIndex + 2,
            "check-cast v${channelMove.registerA}, Landroid/view/InputChannel;",
        )

        //    Runnable do overlay "minus-one" (obfuscado, nome muda entre builds: b6.d/C2.d): a
        //    surface null devolvida pelo shim chega em Transaction.reparent(null, null) → NPE
        //    (checkNotReleased). Sem MONITOR_INPUT esse fluxo não tem efeito nenhum, então o run()
        //    inteiro vira early-return (método void: o branch pula direto para o return-void final,
        //    que já existe).
        val minusOneRunnable = MinusOneMonitorRunnableFingerprint.method
        val minusOneTail = minusOneRunnable.implementation!!.instructions.toList().last()
        check(minusOneTail.opcode == Opcode.RETURN_VOID) {
            "Pixel Launcher: minus-one runnable does not end with return-void"
        }
        minusOneRunnable.addInstructionsWithLabels(
            0,
            """
            invoke-static {}, $EXT->inputMonitorAllowed()Z
            move-result v0
            if-eqz v0, :morphe_minus_one_skip
            """.trimIndent(),
            ExternalLabel("morphe_minus_one_skip", minusOneTail),
        )

        //    Dispatcher do organizer (b6.b0/C2.A): registerOrganizer exige MANAGE_ACTIVITY_TASKS.
        //    Mesmo tratamento: early-return (void) pula o registro e todos os cases do switch.
        val overlayDispatcher = TaskFragmentOverlayDispatcherFingerprint.method
        // O dispatcher termina com o payload do packed-switch (pseudo-instrução); o alvo do
        // branch é o último return-void REAL do método.
        val dispatcherTail = overlayDispatcher.implementation!!.instructions.toList()
            .last { it.opcode == Opcode.RETURN_VOID }
        overlayDispatcher.addInstructionsWithLabels(
            0,
            """
            invoke-static {}, $EXT->taskFragmentOrganizerAllowed()Z
            move-result v0
            if-eqz v0, :morphe_overlay_skip
            """.trimIndent(),
            ExternalLabel("morphe_overlay_skip", dispatcherTail),
        )

        // 5b. Modo de navegação. O launcher lê o recurso ESTÁTICO config_navBarInteractionMode,
        //     que fica 0 (3 botões) em ROMs que não alternam o RRO da navbar quando o usuário
        //     muda o modo (ex.: HyperOS) — por isso ele sempre se comporta como 3 botões mesmo
        //     em gestos. Sobrescreve o valor lido com o modo vivo do usuário
        //     (Settings.Secure.navigation_mode, @Readable); se a leitura falhar, o shim devolve
        //     o valor de config (sem regressão).
        val navModeMethod = WindowManagerProxyGetNavigationModeFingerprint.method
        val navInstructions = navModeMethod.implementation!!.instructions.toList()
        val getIntegerIndex = navInstructions.indexOfFirst { ins ->
            val ref = (ins as? ReferenceInstruction)?.reference
            ref is MethodReference && ref.toSmali() == "Landroid/content/res/Resources;->getInteger(I)I"
        }
        if (getIntegerIndex < 0) {
            throw PatchException("Pixel Launcher: getInteger call not found in WindowManagerProxy.getNavigationMode.")
        }
        val navMove = navInstructions[getIntegerIndex + 1] as OneRegisterInstruction
        check(navMove.opcode == Opcode.MOVE_RESULT) {
            "Pixel Launcher: getInteger call is not followed by move-result"
        }
        navModeMethod.addInstructions(
            getIntegerIndex + 2,
            """
            invoke-static { v${navMove.registerA} }, $EXT->navigationModeOverride(I)I
            move-result v${navMove.registerA}
            """.trimIndent(),
        )

        // 5c. DesktopExperienceFlag: o construtor mudou no meio do ciclo do Android 16 — nenhum
        //     existe nos dois lados. Os <clinit> passam a construir via reflexão no shim.
        rewriteDesktopFlagClinit(DesktopFlagClinitRecentsWindowFingerprint, RECENTS_WINDOW_FLAGS_CLASS)
        rewriteDesktopFlagClinit(DesktopFlagClinitTaskbarFingerprint, TASKBAR_DESKTOP_FLAGS_CLASS)
        rewriteDesktopFlagClinit(DesktopFlagClinitTouchInteractionFingerprint, TOUCH_INTERACTION_HANDLER_CLASS)
        rewriteDesktopFlagClinit(DesktopFlagClinitProtoLogFingerprint, RECENTS_WINDOW_PROTO_LOG_CLASS)

        // 5f. SearchSession: métodos chamados sem null-check com a session null (MIUI)
        rewriteAll(SearchSessionRegisterCallbackFingerprint, SEARCH_SESSION_SAFE_REWRITES)
        rewriteAll(SearchSessionQueryFingerprint, SEARCH_SESSION_SAFE_REWRITES)
        rewriteAll(SearchSessionNotifyEventFingerprint, SEARCH_SESSION_SAFE_REWRITES)

        // 5d. LauncherApps.getActivityOverrides (API de sistema) — mapa vazio sem a permissão.
        val overridesMethod = SystemApiWrapperOverridesFingerprint.method
        val overridesImpl = overridesMethod.implementation!!
        val overridesSnapshot = overridesImpl.instructions.toList()
        val overridesInvokeIndex = overridesSnapshot.indexOfFirst { ins ->
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                ?: return@indexOfFirst false
            ref.toSmali() == "Landroid/content/pm/LauncherApps;->getActivityOverrides()Ljava/util/Map;"
        }
        if (overridesInvokeIndex < 0) {
            throw PatchException("Pixel Launcher: getActivityOverrides call not found in SystemApiWrapper.")
        }
        val overridesInvoke = overridesSnapshot[overridesInvokeIndex] as FiveRegisterInstruction
        val overridesRegs = listOf(
            overridesInvoke.registerC,
            overridesInvoke.registerD,
            overridesInvoke.registerE,
            overridesInvoke.registerF,
            overridesInvoke.registerG,
        ).take(overridesInvoke.registerCount).joinToString(", ") { "v$it" }
        val overridesMove = overridesSnapshot[overridesInvokeIndex + 1] as OneRegisterInstruction
        check(overridesMove.opcode == Opcode.MOVE_RESULT_OBJECT) {
            "Pixel Launcher: getActivityOverrides call is not followed by move-result-object"
        }
        overridesMethod.replaceInstruction(
            overridesInvokeIndex,
            "invoke-static { $overridesRegs }, $EXT->getActivityOverrides(Ljava/lang/Object;)Ljava/lang/Object;",
        )
        overridesMethod.addInstructions(
            overridesInvokeIndex + 2,
            "check-cast v${overridesMove.registerA}, Ljava/util/Map;",
        )

        // 5e. Search session: getSystemService(SearchUiManager) é null na MIUI (sem o serviço de
        //     busca do Pixel) e o runnable NPEia. O createSearchSession vira invoke-static com o
        //     manager como 1º argumento; o shim devolve null sem o serviço (o campo da session
        //     fica null e os demais caminhos já fazem null-check).
        val searchMatches = SearchSessionRunnableFingerprint.matchAllOrNull()
        if (searchMatches.isNullOrEmpty()) {
            throw PatchException("Pixel Launcher: createSearchSession call not found.")
        }
        for (searchMatch in searchMatches) {
            val searchSessionMethod = searchMatch.method
            val searchSessionImpl = searchSessionMethod.implementation!!
            val searchSessionSnapshot = searchSessionImpl.instructions.toList()
            val searchInvokeIndex = searchSessionSnapshot.indexOfFirst { ins ->
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                    ?: return@indexOfFirst false
                ref.toSmali() == SEARCH_SESSION_ORIGINAL
            }
            if (searchInvokeIndex < 0) {
                throw PatchException("Pixel Launcher: createSearchSession call not found in ${searchSessionMethod.definingClass}.")
            }
            val searchInvoke = searchSessionSnapshot[searchInvokeIndex] as FiveRegisterInstruction
            val searchRegs = listOf(
                searchInvoke.registerC,
                searchInvoke.registerD,
                searchInvoke.registerE,
                searchInvoke.registerF,
                searchInvoke.registerG,
            ).take(searchInvoke.registerCount).joinToString(", ") { "v$it" }
            val searchMove = searchSessionSnapshot[searchInvokeIndex + 1] as OneRegisterInstruction
            check(searchMove.opcode == Opcode.MOVE_RESULT_OBJECT) {
                "Pixel Launcher: createSearchSession call is not followed by move-result-object"
            }
            searchSessionMethod.replaceInstruction(
                searchInvokeIndex,
                "invoke-static { $searchRegs }, $EXT->createSearchSession(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;",
            )
            searchSessionMethod.addInstructions(
                searchInvokeIndex + 2,
                "check-cast v${searchMove.registerA}, Landroid/app/search/SearchSession;",
            )
        }

        // 5f. Busca do Google: tenta abrir a pesquisa por Intent antes do gRPC (recusado fora do
        //     Google). openWebSearch devolve false (query vazia/URL/erro) -> segue o fluxo original.
        val searchTap = SearchGoogleTapFingerprint.methodOrNull
        if (searchTap == null) {
            println("Pixel Launcher: search button runnable not found in this build, skipped.")
        } else {
            val tapClass = searchTap.definingClass
            val tapInstructions = searchTap.implementation!!.instructions.toList()
            fun fieldOfType(type: String): String = tapInstructions
                .mapNotNull { ((it as? ReferenceInstruction)?.reference as? FieldReference) }
                .first { it.definingClass == tapClass && it.type == type }
                .name
            val viewField = fieldOfType("Landroid/view/View;")
            val queryField = fieldOfType("Ljava/lang/String;")
            searchTap.addInstructionsWithLabels(
                0,
                """
                iget-object v0, p0, $tapClass->$viewField:Landroid/view/View;
                iget-object v1, p0, $tapClass->$queryField:Ljava/lang/String;
                invoke-static { v0, v1 }, $EXT->openWebSearch(Landroid/view/View;Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :morphe_search_continue
                return-void
                """.trimIndent(),
                ExternalLabel("morphe_search_continue", tapInstructions.first()),
            )
        }

        // 5g. Entrada de personalização nas configurações (só prefs locais, sem permissão).
        val settingsView = SettingsFragmentOnViewCreatedFingerprint.methodOrNull
        if (settingsView == null) {
            println("Pixel Launcher: settings fragment not found in this build, customization menu skipped.")
        } else {
            // índice 1 = logo depois de super.onViewCreated(...)
            settingsView.addInstructions(
                1,
                "invoke-static { p0 }, $EXT->addCustomizationPrefs(Ljava/lang/Object;)V",
            )
        }

        // 2 e 3. Reescrita de chamadas. Contagens vindas do inventário do dex 907.
        val plan = listOf(
            // monitor de gesto (null-safe com o campo mInputMonitor null)
            Rewrite(InputMonitorCompatGetSurfaceFingerprint, INPUT_MONITOR_NULL_SAFE_REWRITES, 1),
            Rewrite(InputMonitorCompatDisposeFingerprint, INPUT_MONITOR_NULL_SAFE_REWRITES, 1),
            Rewrite(InputMonitorCompatPilferPointersFingerprint, INPUT_MONITOR_NULL_SAFE_REWRITES, 1),
            // animações remotas
            Rewrite(QuickstepTransitionLaunchOptionsFingerprint, REMOTE_ANIMATION_REWRITES, 1, optional = true),
            Rewrite(AddItemActivityOnLongClickFingerprint, REMOTE_ANIMATION_REWRITES, 1, optional = true),
            Rewrite(TaskbarFadeOutLambdaFingerprint, REMOTE_ANIMATION_REWRITES, 1, optional = true),
            Rewrite(TaskbarLaunchDesktopAppFingerprint, REMOTE_ANIMATION_REWRITES, 1, optional = true),
            Rewrite(WidgetPickerInteractionFingerprint, REMOTE_ANIMATION_REWRITES, 1, optional = true),
            Rewrite(RecentsActivityStartHomeFingerprint, REMOTE_ANIMATION_REWRITES, 1, optional = true),
            Rewrite(RecentsActivityLaunchOptionsFingerprint, REMOTE_ANIMATION_REWRITES, 1, optional = true),
            Rewrite(RecentsWindowStartHomeFingerprint, REMOTE_ANIMATION_REWRITES, 1, optional = true),
            Rewrite(RecentsWindowLaunchOptionsFingerprint, REMOTE_ANIMATION_REWRITES, 1, optional = true),
            // registro das animações remotas na Activity (SecurityException no onCreate sem a permissão)
            Rewrite(RegisterRemoteAnimationsCallerFingerprint, REMOTE_ANIMATION_REGISTRATION_REWRITES, 1, optional = true),
            Rewrite(UnregisterRemoteAnimationsCallerFingerprint, REMOTE_ANIMATION_REGISTRATION_REWRITES, 1, optional = true),
            // applySystemTransaction no organizador não registrado é rejeitado pelo servidor
            Rewrite(TaskFragmentApplyRunnableFingerprint, TASK_FRAGMENT_APPLY_REWRITES, 1),
            Rewrite(TaskFragmentApplyManagerFingerprint, TASK_FRAGMENT_APPLY_REWRITES, 1),
            // keys @hide de Settings (SecurityException no getInt mesmo com default). Opcional:
            // variantes do 907 podem ter o método renomeado/reorganizado; nesse caso o patch segue.
            Rewrite(SettingsCacheComputeNewValueFingerprint, SETTINGS_GET_INT_REWRITES, 3, optional = true),
            // shouldShowSystemDecors (INTERNAL_SYSTEM_WINDOW) — crash no onCreate na factory.
            // Opcionais: a estrutura muda entre variantes do 907 (C2.x não tem a factory; a
            // variante do Manager tem factory + callback + TaskbarManagerImpl).
            Rewrite(DecorationsRepoFactoryFingerprint, SYSTEM_DECORS_REWRITES, 1, optional = true),
            Rewrite(DecorationsRepoCallbackFingerprint, SYSTEM_DECORS_REWRITES, 1, optional = true),
            Rewrite(TaskbarManagerDecorationsFingerprint, SYSTEM_DECORS_REWRITES, 2, optional = true),
            // registro da remote animation direto no ATMS (mesma permissão do caminho de ActivityOptions)
            Rewrite(RemoteAnimAtmsFingerprint, REMOTE_ANIM_ATMS_REWRITES, 1, optional = true),
            // gesture exclusion (chamadas privilegiadas do WM)
            Rewrite(GestureExclusionRegisterFingerprint, GESTURE_EXCLUSION_REWRITES, 1, optional = true),
            Rewrite(GestureExclusionUnregisterFingerprint, GESTURE_EXCLUSION_REWRITES, 1, optional = true),
            // DeviceConfig
            Rewrite(DeviceConfigHelperPropProviderFingerprint, DEVICE_CONFIG_REWRITES, 2, optional = true), // getInt + getBoolean
            Rewrite(DeviceConfigHelperConstructorFingerprint, DEVICE_CONFIG_REWRITES, 1, optional = true),  // addOnPropertiesChangedListener
            Rewrite(DeviceConfigHelperCloseFingerprint, DEVICE_CONFIG_REWRITES, 1, optional = true),        // removeOnPropertiesChangedListener
            Rewrite(SettingsFragmentOnCreatePreferencesFingerprint, DEVICE_CONFIG_REWRITES, 2, optional = true), // 2x getBoolean
            Rewrite(FeatureFlagReaderFingerprint, DEVICE_CONFIG_REWRITES, 2, optional = true),              // getBoolean + addOn...
        )

        plan.forEach { step ->
            val method = step.fingerprint.methodOrNull
            if (method == null) {
                if (step.optional) {
                    println("Pixel Launcher: optional target not found in this build, skipped: ${step.fingerprint::class.simpleName}")
                    return@forEach
                }
                throw PatchException("Pixel Launcher: required target not found: ${step.fingerprint::class.simpleName}")
            }

            val replaced = method.redirectCalls(step.rewrites)
            if (replaced != step.expected) {
                val message = "Pixel Launcher: ${method.definingClass}->${method.name} rewrote $replaced call(s), " +
                    "expected ${step.expected}."
                if (step.optional) println("$message Skipped counting check (optional).") else
                    throw PatchException("$message This build is not versionCode 907.")
            }
        }
    }
}
