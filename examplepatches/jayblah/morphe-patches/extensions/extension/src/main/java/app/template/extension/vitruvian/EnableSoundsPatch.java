package app.template.extension.vitruvian;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

@SuppressWarnings("unused")
public class EnableSoundsPatch {

    /**
     * Marks a Vitruvian "BasicFeature" (a class holding a single final boolean
     * "available" field) as available. Called from the SubscriptionFeatureSet
     * constructors with the workoutSounds feature.
     */
    public static void unlockFeature(Object feature) {
        if (feature == null) return;

        try {
            for (Field field : feature.getClass().getDeclaredFields()) {
                if (field.getType() == boolean.class && !Modifier.isStatic(field.getModifiers())) {
                    field.setAccessible(true);
                    field.setBoolean(feature, true);
                }
            }
        } catch (Exception ex) {
            // Leave the feature as the server reported it.
        }
    }
}
