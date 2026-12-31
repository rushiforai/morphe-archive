package io.github.sabopura.violatv.appearance

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import io.github.sabopura.violatv.TWITCH
import io.github.sabopura.violatv.hooks.Arg
import io.github.sabopura.violatv.hooks.Ext
import io.github.sabopura.violatv.hooks.Hook
import io.github.sabopura.violatv.hooks.applyFeature
import io.github.sabopura.violatv.ledgerPatch
import io.github.sabopura.violatv.registry.Group
import io.github.sabopura.violatv.registry.Registry
import io.github.sabopura.violatv.targets.COMPOSE_PALETTE_BRIDGES
import io.github.sabopura.violatv.targets.INTEGER_VALUE
import io.github.sabopura.violatv.targets.chatInputRow
import io.github.sabopura.violatv.targets.composePalettes
import io.github.sabopura.violatv.targets.find
import io.github.sabopura.violatv.targets.mutableMethod
import io.github.sabopura.violatv.targets.nameColors
import io.github.sabopura.violatv.targets.reactNativeBackgroundColor
import io.github.sabopura.violatv.targets.reactNativeBorderColor
import io.github.sabopura.violatv.targets.reactNativeTextColorRead
import io.github.sabopura.violatv.targets.reactNativeTextSpans
import io.github.sabopura.violatv.targets.resultAfterLiteral
import io.github.sabopura.violatv.violaTvPatch

private const val CLEAR_STAGE = "Lio/github/sabopura/violatv/appearance/ClearStage;"
private const val READABLE_NAMES = "Lio/github/sabopura/violatv/appearance/ReadableNames;"
private const val COMPOSE_PALETTES = "Lio/github/sabopura/violatv/appearance/ComposePalettes;"
private const val REACT_NATIVE_COLORS = "Lio/github/sabopura/violatv/appearance/ReactNativeColors;"
private const val SET_BORDER_COLOR =
    "Lcom/facebook/react/uimanager/drawable/BorderDrawable;->setBorderColor(Lcom/facebook/react/uimanager/style/LogicalEdge;Ljava/lang/Integer;)V"

@Suppress("unused")
val appearancePatch = bytecodePatch(name = Group.APPEARANCE.patchName, description = Group.APPEARANCE.description) {
    compatibleWith(TWITCH)
    dependsOn(ledgerPatch, violaTvPatch)

    execute {
        // Lays its values over the app's resources from the app's start (the core start hook calls it): no hook of its own.
        applyFeature(Registry.nocturne) { startWithApp() }
        applyFeature(Registry.customFonts) { startWithApp() }

        applyFeature(Registry.clearStage) {
            // The message bar's view hands its background over as it takes it from the bar's layout: Clear Stage lays
            // its buttons by the bar from there, and gives the background back as it was.
            val row = find(chatInputRow)
            hook(row.method, Hook.ReplaceResult(row.resultAfterLiteral(resourceId(ResourceType.ID, "chat_input_background")), Ext(CLEAR_STAGE, "inputRow")))
        }

        // Watches the app's screens from its start (the core start hook calls it) and reads the video it finds there: no hook of its own.
        applyFeature(Registry.streamTint) { startWithApp() }

        applyFeature(Registry.readableNames) {
            // Only the chat line builder asks this method, once per line, with the chat's background (0 over the video).
            val name = nameColors().singleOrNull() ?: throw PatchException("the chat line builder has no single name colour")
            hook(mutableMethod(name), Hook.ReplaceReturn(Ext(READABLE_NAMES, "color"), listOf(Arg.Value, Arg.Param(3))))
        }

        // A feature of its own because it needs a target: when the theme moves, only the Compose parts lose Nocturne.
        applyFeature(Registry.nocturneCompose) {
            startWithApp()
            val palettes = composePalettes()
            if (palettes.isEmpty() || palettes.size > COMPOSE_PALETTE_BRIDGES) {
                throw PatchException("the Compose theme hands out ${palettes.size} palettes, not 1 to $COMPOSE_PALETTE_BRIDGES")
            }
            palettes.forEachIndexed { i, field -> bridge(Ext(COMPOSE_PALETTES, "palette$i"), field) }
        }

        // A feature of its own because it needs targets: when React Native moves, only its screens lose Nocturne.
        // Each of these is reached only from React Native's own views and text (every caller traced in 32.2.0).
        applyFeature(Registry.nocturneReactNative) {
            startWithApp()
            hook(find(reactNativeBackgroundColor).method, Hook.ReplaceCalls(INTEGER_VALUE, Ext(REACT_NATIVE_COLORS, "color")))
            hook(find(reactNativeBorderColor).method, Hook.ReplaceCalls(SET_BORDER_COLOR, Ext(REACT_NATIVE_COLORS, "border")))
            bridge(Ext(REACT_NATIVE_COLORS, "setBorder"), SET_BORDER_COLOR)
            hook(find(reactNativeTextSpans).method, Hook.ReplaceCalls(reactNativeTextColorRead(), Ext(REACT_NATIVE_COLORS, "color")))
        }
    }
}
