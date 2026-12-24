package app.morphe.extension.shared.patches.toolkit

import app.morphe.extension.shared.patches.toolkit.ItemStateMachine.Kind

/** Which queue items "Clear finished" may take out: those with nothing left to do. */
internal object QueueClearing {
    private val FINISHED =
        setOf(
            Kind.TRASHED,
            Kind.ORIGINAL_GONE,
            Kind.COPY_DELETED,
            Kind.BOTH_GONE,
            Kind.NOT_CARRIED,
        )

    /**
     * A saved copy is the end of a plain export, but only a step of Safe Offload, which still has
     * to check the upload and trash the original.
     */
    @JvmStatic
    fun isFinished(kind: Kind, copyMode: Boolean): Boolean =
        kind in FINISHED || copyMode && kind == Kind.PUBLISHED
}
