package app.fyfix.patches.vneditor.update

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.methodCall

/*
 * Fingerprints for the Play In-App Update prompt (issue #5).
 *
 * Every automatic update check flows through
 * com.frontrow.vlog.component.service.PlayInAppUpdateServiceImpl (keep-named):
 * MainActivity.onCreate/onResume resolve the service, call its manager
 * accessor, then register a success listener on the resulting
 * AppUpdateManager.getAppUpdateInfo() task. The success listener is what
 * eventually starts the update flow and shows the prompt, so removing those
 * registrations kills every prompt at once.
 *
 * The anchor call is matched structurally (any call on the keep-named
 * service), and the task registration is matched by its stable Play Core
 * signature (Executor, listener) -> void. Both survive R8 renames of the
 * Play Core classes; if VN restructures the flow entirely the patch fails
 * closed with a fingerprint report.
 */

/**
 * A method that calls PlayInAppUpdateServiceImpl and then registers a task
 * success listener `(Executor, listener)V` shortly after — the update-info
 * check that triggers the prompt.
 */
internal object UpdateInfoRegistrationFingerprint : Fingerprint(
    filters = listOf(
        methodCall(definingClass = "Lcom/frontrow/vlog/component/service/PlayInAppUpdateServiceImpl;"),
        methodCall(
            returnType = "V",
            parameters = listOf("Ljava/util/concurrent/Executor;", "L"),
            location = InstructionLocation.MatchAfterWithin(40),
        ),
    ),
)
