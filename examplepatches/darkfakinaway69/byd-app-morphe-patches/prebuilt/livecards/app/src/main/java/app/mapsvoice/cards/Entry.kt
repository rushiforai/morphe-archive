package app.mapsvoice.cards

import android.content.Context
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Recomposer
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.AndroidUiDispatcher
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.function.Consumer

/**
 * The way in, called by name from Maps' side (the extension's CardModule), which has another class loader: only
 * Android's own types cross over. Keep the names and parameters in step with CardModule.
 */
object Entry {
    /** The "Car info" card. [actions] gets "close", "open" or "allow" when one of its buttons is pressed. */
    @JvmStatic
    fun createCarCard(context: Context, actions: Consumer<String>): View =
        host(context) { CarCard(it.values, it.fonts) { action -> actions.accept(action) } }

    /** The settings of "Car info". [actions]: see CarSettings. */
    @JvmStatic
    fun createCarSettings(context: Context, actions: Consumer<String>): View =
        host(context) { CarSettings(it.values, it.fonts) { action -> actions.accept(action) } }

    private fun host(context: Context, content: @Composable (State) -> Unit): View {
        val state = State()
        val owner = Owner()
        return ComposeView(context).apply {
            tag = state
            setViewTreeLifecycleOwner(owner)
            setViewTreeSavedStateRegistryOwner(owner)
            setViewTreeViewModelStoreOwner(owner)
            // Its own recomposer: the default one looks for the owners of Maps' screen, which are Maps' own classes.
            setParentCompositionContext(recomposer)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent { content(state) }
        }
    }

    /** What it shows: see CarCard and CarSettings for the keys. Main thread only. */
    @JvmStatic
    fun update(view: View, values: Bundle) {
        (view.tag as State).values = values
    }

    /** The font of the card's texts, regular and medium. Main thread only. */
    @JvmStatic
    fun setFont(view: View, regular: Typeface, medium: Typeface) {
        (view.tag as State).fonts = Fonts(regular, medium)
    }

    /** The card's background in [theme] (may be null), for the card's shape around it. */
    @JvmStatic
    fun background(theme: String?, dark: Boolean): Int = cardScheme(theme, dark).surfaceContainer.toArgb()

    private class State {
        var values by mutableStateOf(Bundle())
        var fonts by mutableStateOf(
            Fonts(Typeface.DEFAULT, Typeface.create("sans-serif-medium", Typeface.NORMAL)),
        )
    }

    private val recomposer: Recomposer by lazy {
        val scope = CoroutineScope(AndroidUiDispatcher.Main + SupervisorJob())
        Recomposer(scope.coroutineContext).also {
            scope.launch(start = CoroutineStart.UNDISPATCHED) { it.runRecomposeAndApplyChanges() }
        }
    }

    private class Owner : LifecycleOwner, SavedStateRegistryOwner, ViewModelStoreOwner {
        private val registry = LifecycleRegistry(this)
        private val saved = SavedStateRegistryController.create(this)
        override val lifecycle: Lifecycle get() = registry
        override val savedStateRegistry get() = saved.savedStateRegistry
        override val viewModelStore = ViewModelStore()

        init {
            saved.performRestore(null)
            registry.currentState = Lifecycle.State.RESUMED
        }
    }
}
