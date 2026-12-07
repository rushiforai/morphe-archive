package io.github.liongalahad.nuviotv.extension.playback.localdownloads;

import io.github.liongalahad.nuviotv.extension.settings.MorpheSettingsUi;
import io.github.liongalahad.nuviotv.extension.settings.MorpheTranslations;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function3;

/** Native Morphe settings content owned by Local Downloads. */
public final class LocalDownloadsSettingsContent implements Function3<Object, Object, Object, Unit> {
    private static volatile Class<?> nativeSliderClass;
    private final Object modifier;

    private LocalDownloadsSettingsContent(Object modifier) { this.modifier = modifier; }

    public static Function3<Object, Object, Object, Unit> create(Object modifier) {
        return new LocalDownloadsSettingsContent(modifier);
    }

    @Override public Unit invoke(Object scope, Object composer, Object flags) {
        if (!MorpheSettingsUi.beginComposition(composer, flags)) return Unit.INSTANCE;
        MorpheSettingsUi.nestedSection(
                modifier, composer,
                "Local Downloads",
                "Download selected movie and episode sources to local storage",
                true,
                (innerScope, innerComposer, innerFlags) -> {
                    if (!MorpheSettingsUi.beginComposition(innerComposer, innerFlags)) {
                        return Unit.INSTANCE;
                    }
                    boolean enabled = LocalDownloadsSettings.isEnabled();
                    MorpheSettingsUi.switchRow(
                            modifier,
                            innerComposer,
                            "Allow local downloads",
                            "Add Download to storage to title playback options",
                            enabled,
                            LocalDownloadsToggleAction.INSTANCE
                    );
                    if (enabled) {
                        renderStorageSlider(innerComposer);
                        MorpheSettingsUi.switchRow(
                                modifier,
                                innerComposer,
                                "Autoplay local storage when available",
                                "Use an exact downloaded copy when Play is pressed",
                                LocalDownloadsSettings.isAutoplayEnabled(),
                                LocalDownloadsAutoplayAction.INSTANCE
                        );
                        int count = LocalDownloadsRuntime.availableEntries().size();
                        MorpheSettingsUi.selectorRow(
                                modifier,
                                innerComposer,
                                "Downloads",
                                MorpheTranslations.format(count == 1 ? "%d item" : "%d items", count),
                                LocalDownloadsManagerAction.INSTANCE
                        );
                    }
                    return Unit.INSTANCE;
                }
        );
        return Unit.INSTANCE;
    }

    static void observeNativeSliderClass(Class<?> owner) {
        if (owner != null) nativeSliderClass = owner;
    }

    private static void renderStorageSlider(Object composer) {
        try {
            Method slider = findNativeSlider(composer);
            int percentage = LocalDownloadsSettings.freePercent();
            Function1<Object, Unit> onValue = value -> {
                if (value instanceof Number) {
                    LocalDownloadsSettings.setFreePercent(
                            LocalDownloadsSettings.percentageAtSliderIndex(
                                    ((Number) value).intValue()
                            )
                    );
                    MorpheSettingsUi.refresh();
                }
                return Unit.INSTANCE;
            };
            slider.invoke(null,
                    MorpheTranslations.text("Maximum usable selected storage"),
                    LocalDownloadsSettings.sliderIndex(),
                    percentage + "%",
                    0,
                    LocalDownloadsSettings.sliderMaximum(),
                    1,
                    onValue,
                    LocalDownloadsStorageStats.caption(),
                    MorpheSettingsUi.noOp(),
                    true,
                    null,
                    composer,
                    0,
                    1024
            );
        } catch (Throwable error) {
            throw new IllegalStateException("Unable to render the Local Downloads storage slider", error);
        }
    }

    private static Method findNativeSlider(Object composer) throws NoSuchMethodException {
        Class<?> owner = nativeSliderClass;
        if (owner != null) {
            for (Method candidate : owner.getDeclaredMethods()) {
                Class<?>[] parameters = candidate.getParameterTypes();
                if (Modifier.isStatic(candidate.getModifiers()) &&
                        candidate.getReturnType() == Void.TYPE &&
                        matchesNativeSliderParameters(parameters) &&
                        parameters[11].isInstance(composer)) {
                    candidate.setAccessible(true);
                    return candidate;
                }
            }
        }
        throw new NoSuchMethodException("Native Nuvio storage slider method");
    }

    static boolean matchesNativeSliderParameters(Class<?>[] parameters) {
        return parameters.length == 14 && parameters[0] == String.class &&
                parameters[1] == Integer.TYPE && parameters[2] == String.class &&
                parameters[3] == Integer.TYPE && parameters[4] == Integer.TYPE &&
                parameters[5] == Integer.TYPE &&
                Function1.class.isAssignableFrom(parameters[6]) &&
                parameters[7] == String.class &&
                Function0.class.isAssignableFrom(parameters[8]) &&
                parameters[9] == Boolean.TYPE && !parameters[10].isPrimitive() &&
                !parameters[11].isPrimitive() &&
                parameters[12] == Integer.TYPE && parameters[13] == Integer.TYPE;
    }
}
