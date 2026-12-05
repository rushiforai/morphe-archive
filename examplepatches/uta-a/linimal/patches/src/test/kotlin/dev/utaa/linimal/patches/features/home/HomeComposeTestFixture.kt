package dev.utaa.linimal.patches.features.home

import dev.utaa.linimal.patches.util.ComposeRuntimeTypes

internal const val SAMPLE_FEED_MODULE_STATE = "Lsample/home/FeedModuleState;"

internal val SAMPLE_COMPOSE = ComposeRuntimeTypes(
    composer = "Lsample/compose/Composer;",
    composerImpl = "Lsample/compose/ComposerImpl;",
    shouldExecuteMethod = "shouldExecute",
    skipToGroupEndMethod = "skipToGroupEnd",
    endRestartGroupMethod = "endRestartGroup",
    endRestartGroupResult = "Lsample/compose/ScopeUpdateScope;",
    modifier = "Lsample/compose/Modifier;",
    function0 = "Lsample/kotlin/Function0;",
    function1 = "Lsample/kotlin/Function1;",
    function2 = "Lsample/kotlin/Function2;",
    function3 = "Lsample/kotlin/Function3;",
)
