package app.morphe.extension.shared.patches.creations

import android.content.Context
import android.os.Parcelable
import app.morphe.extension.shared.Logger
import java.io.File
import java.lang.ref.WeakReference

/**
 * Made-For-You cards in the Create tab: saves them locally, shows the save in the mixin (qkq) and
 * presenter (snn) state flows, and filters saved cards out of the carousel.
 */
internal class MfyCards(
    private val bindings: CreationBindings,
    private val status: CreationStatus,
    private val exporter: CreationExporter,
) {
    private val flows = StateFlowAccess(bindings.stateFlow)
    private val tiles = MfyTiles(bindings, status, flows)
    private val presenterSets = PresenterSets(bindings)

    @Volatile private var mixinRef: WeakReference<Any>? = null
    @Volatile private var presenterRef: WeakReference<Any>? = null

    fun onMixinBound(mixin: Any) {
        mixinRef = WeakReference(mixin)
        runCatching { preloadSavedCards(mixin) }
            .onFailure { Logger.printInfo { "Error in onMfyMixinBound: $it" } }
    }

    fun onSaveRequested(mixin: Any, mediaItem: Any, cardId: String?): Boolean {
        mixinRef = WeakReference(mixin)
        val appContext = CreationContext.adopt(mixin)
        val presenter = presenterRef?.get()
        show(presenter, mixin, cardId, CardEvent.SAVE_REQUESTED)
        val alreadySaved =
            CreationRegistry.isCreationSaved(mediaItem) ||
                cardId?.let(CreationRegistry::isCardSaved) == true
        if (alreadySaved) {
            Logger.printInfo { "MFY creation $cardId is already saved locally" }
            cardId?.let(CreationRegistry::recordCardSaved)
            showSavedThenGone(presenter, mixin, cardId)
        } else if (appContext != null) {
            val time = MediaItemProbe.creationTime(mediaItem)
            val export =
                SavedExport(
                    MediaItemProbe.itemKey(mediaItem),
                    cardId,
                    CreationNaming.fileName(time, CreationKind.COLLAGE),
                )
            CreationRegistry.recordExport(appContext, export)
            val card = CardSave(appContext, presenter, mixin, cardId)
            CreationContext.worker.execute {
                val saved = exporter.save(appContext, mediaItem)
                CreationContext.main.post { finishSave(card, saved) }
            }
        }
        return true
    }

    fun shouldFilter(presenter: Any?, cardId: String?, mediaItem: Any?): Boolean {
        presenter?.let { presenterRef = WeakReference(it) }
        if (cardId == null) {
            return false
        }
        mediaItem?.let { CreationRegistry.rememberCardMedia(cardId, it) }
        return runCatching { filterIfSaved(presenter, cardId, mediaItem) }
            .onFailure { Logger.printInfo { "Error in shouldFilterMfyCard: $it" } }
            .getOrDefault(false)
    }

    fun clear(context: Context?) {
        CreationRegistry.clearMfy(context)
        mixinRef?.get()?.let { mixin ->
            runCatching { resetMixinFlow(mixin) }
                .onFailure { Logger.printInfo { "Failed clearing MfyMixin state flow: $it" } }
        }
        presenterRef?.get()?.let { presenter ->
            CreationContext.main.post { runCatching { resetPresenter(presenter) } }
        }
        context?.let(::deleteInitialData)
        Logger.printInfo { "Cleared MFY saved creations registry" }
    }

    private fun preloadSavedCards(mixin: Any) {
        val context = CreationContext.application() ?: return
        val stateIds = RegistryKeys.mfyStateIds(CreationRegistry.savedPrefKeys(context))
        val flow = flows.find(mixin, bindings.mixinStateFlowField)
        if (stateIds.isEmpty() || flow == null) {
            return
        }
        val states = status.statusMapOf(flows.read(flow))
        val saved = status.resolve(StatusKind.SAVED)
        if (saved is Parcelable) {
            stateIds.forEach { states[it] = saved }
            if (flows.write(flow, states)) {
                Logger.printDebug { "Pre-populated MFY state flow with saved creations" }
            }
        }
    }

    private fun filterIfSaved(presenter: Any?, cardId: String, mediaItem: Any?): Boolean {
        val saved =
            mediaItem?.let(CreationRegistry::isCreationSaved) == true ||
                CreationRegistry.isCardSaved(cardId)
        if (saved) {
            CreationRegistry.recordCardSaved(cardId)
            presenter?.let { presenterSets.applyEdit(it, SetEdit.MarkSaved(cardId)) }
            Logger.printDebug { "shouldFilterMfyCard: skipping saved card $cardId" }
        }
        return saved
    }

    private fun finishSave(card: CardSave, saved: Boolean) {
        if (saved) {
            card.cardId?.let(CreationRegistry::recordCardSaved)
            CreationContext.toast(card.appContext, CreationContext.SAVED_TOAST)
            Logger.printInfo { "Exported MFY creation ${card.cardId} to Pictures/Google Photos" }
            showSavedThenGone(card.presenter, card.mixin, card.cardId)
        } else {
            CreationContext.toast(card.appContext, CreationContext.FAILED_TOAST)
            Logger.printInfo { "Failed exporting MFY creation ${card.cardId}" }
            show(card.presenter, card.mixin, card.cardId, CardEvent.SAVE_FAILED)
        }
    }

    private fun showSavedThenGone(presenter: Any?, mixin: Any, cardId: String?) {
        show(presenter, mixin, cardId, CardEvent.SAVE_SUCCEEDED)
        CreationContext.main.postDelayed(
            { show(presenter, mixin, cardId, CardEvent.SAVED_SHOWN) },
            SAVED_LINGER_MS,
        )
    }

    private fun show(presenter: Any?, mixin: Any, cardId: String?, event: CardEvent) {
        val state = event.target
        if (presenter != null && cardId != null) {
            tiles.update(presenter, cardId, state)
        }
        if (presenter != null && state == CardState.GONE) {
            refresh(presenter)
        }
        cardId?.let { id -> updateMixin(mixin, id, state) }
    }

    private fun updateMixin(mixin: Any, cardId: String, state: CardState) {
        runCatching {
                flows.find(mixin, bindings.mixinStateFlowField)?.let { flow ->
                    writeMixinState(flow, cardId, state)
                }
                runCatching {
                    Reflection.asMutableMap(
                            Reflection.declaredValue(mixin, bindings.mixinPendingMapField)
                        )
                        ?.remove(cardId)
                }
            }
            .onFailure { Logger.printInfo { "Could not update MFY status for $cardId: $it" } }
    }

    private fun writeMixinState(flow: Any, cardId: String, state: CardState) {
        val states = status.statusMapOf(flows.read(flow))
        val kind = state.status
        if (kind == null) {
            states.remove(cardId)
        } else {
            status.resolve(kind)?.takeIf { it is Parcelable }?.let { states[cardId] = it }
        }
        if (flows.write(flow, states)) {
            Logger.printInfo { "MFY state flow: $cardId is $state" }
        }
    }

    private fun resetMixinFlow(mixin: Any) {
        val flow = flows.find(mixin, bindings.mixinStateFlowField)
        if (flow != null && flows.write(flow, HashMap<Any?, Any?>())) {
            Logger.printInfo { "Cleared MFY state flow" }
        }
    }

    private fun resetPresenter(presenter: Any) {
        presenterSets.applyEdit(presenter, SetEdit.ClearSaved)
        showHeroCards(presenter, CardEvent.REGISTRY_RESET.target)
        refresh(presenter)
    }

    // UNSAVED writes a null status, as a failed save does to a tile, so Photos shows Save again.
    private fun showHeroCards(presenter: Any, state: CardState) {
        // Any status singleton identifies the status-typed fields, whichever state is written.
        val probe = status.resolve(StatusKind.SAVING) ?: status.resolve(StatusKind.SAVED) ?: return
        val flow = flows.find(presenter, bindings.presenterStateFlowField) ?: return
        val holder = flows.read(flow) ?: return
        val listField = Reflection.firstListField(holder) ?: return
        val cards = (listField.get(holder) as? List<*>)?.filterNotNull() ?: return
        val value = state.status?.let(status::resolve)
        val changed = cards.map { card -> setStatusFields(card, probe, value) }.any { it }
        if (changed) {
            listField.set(holder, cards)
            if (flows.write(flow, holder)) {
                Logger.printInfo { "MFY cards are $state in presenter StateFlow" }
            }
        }
    }

    private fun setStatusFields(card: Any, probe: Any, value: Any?): Boolean =
        card.javaClass.declaredFields
            .filter { it.type.isInstance(probe) }
            .onEach { field ->
                field.isAccessible = true
                field.set(card, value)
            }
            .isNotEmpty()

    private fun refresh(presenter: Any) {
        runCatching {
            presenter.javaClass
                .getMethod(bindings.presenterRefreshMethod, Boolean::class.javaPrimitiveType)
                .invoke(presenter, false)
        }
    }

    // Photos re-queries Made-For-You state when its cached initial data is gone.
    private fun deleteInitialData(context: Context) {
        runCatching {
                File(context.filesDir, "accountstorage").listFiles().orEmpty().forEach { account ->
                    val cached = File(account, INITIAL_DATA)
                    if (cached.exists() && cached.delete()) {
                        Logger.printInfo { "Deleted MFY initial data: ${cached.absolutePath}" }
                    }
                }
            }
            .onFailure { Logger.printInfo { "Error deleting MFY initial data: $it" } }
    }

    private data class CardSave(
        val appContext: Context,
        val presenter: Any?,
        val mixin: Any,
        val cardId: String?,
    )

    private companion object {
        const val SAVED_LINGER_MS = 700L
        const val INITIAL_DATA = "protodb/made_for_you_creation_initial_data.pb"
    }
}
