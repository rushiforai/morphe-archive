package dev.vtsal.blinkitlit.extension;

import android.os.Vibrator;
import android.os.VibrationEffect;
import android.view.View;

/** Gate every direct in-app framework vibration call. System notifications remain independent. */
public final class VibrationGate {
    private VibrationGate() {}
    public static boolean performHapticFeedback(View view,int effect) {
        return !RuntimePreferences.haptics() && view.performHapticFeedback(effect);
    }
    public static boolean performHapticFeedback(View view,int effect,int flags) {
        return !RuntimePreferences.haptics() && view.performHapticFeedback(effect,flags);
    }
    public static void vibrate(Vibrator vibrator,long duration) {
        if (!RuntimePreferences.haptics()) vibrator.vibrate(duration);
    }
    public static void vibrate(Vibrator vibrator,VibrationEffect effect) {
        if (!RuntimePreferences.haptics()) vibrator.vibrate(effect);
    }
    public static void vibrate(Vibrator vibrator,long[] pattern,int repeat) {
        if (!RuntimePreferences.haptics()) vibrator.vibrate(pattern,repeat);
    }
    // Kept separate so Android versions before API 35 never load this type.
    public static final class Scroll {
        public static void onScrollProgress(android.view.ScrollFeedbackProvider provider,int id,int source,int axis,int delta){
            if(!RuntimePreferences.haptics())provider.onScrollProgress(id,source,axis,delta);
        }
        public static void onScrollLimit(android.view.ScrollFeedbackProvider provider,int id,int source,int axis,boolean start){
            if(!RuntimePreferences.haptics())provider.onScrollLimit(id,source,axis,start);
        }
        public static void onSnapToItem(android.view.ScrollFeedbackProvider provider,int id,int source,int axis){
            if(!RuntimePreferences.haptics())provider.onSnapToItem(id,source,axis);
        }
    }
}
