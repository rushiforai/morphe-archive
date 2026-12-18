package app.morphe.patches.lightroom

import app.morphe.patcher.patch.rawResourcePatch

// ============================================================================
// PATCH INTERNO (sem nome): mantém os assets e libs nativas do Pairip.
// VMRunner.invoke() precisa delas para executar bytecode protegido nas Activities.
// Não aparece no Manager; é puxado pelo LightroomStripPatch via dependsOn.
// ============================================================================

internal val lightroomPairipResourcesPatch = rawResourcePatch {
    execute {
        // Intencionalmente vazio: não remove assets nem libs do Pairip.
    }
}
