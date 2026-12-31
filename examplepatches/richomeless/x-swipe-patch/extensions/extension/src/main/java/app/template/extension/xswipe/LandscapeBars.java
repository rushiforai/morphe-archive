package app.template.extension.xswipe;

import java.lang.reflect.Method;

/**
 * Tells the video top bar whether the viewer is in landscape, so X's own
 * immersive chrome hides the status and navigation bars with the controls
 * in landscape fullscreen only. Portrait returns false, exactly like stock.
 */
public final class LandscapeBars {
    private LandscapeBars() {
    }

    /**
     * @param orientationProvider the viewer's Function0 orientation provider
     *                            (9th parameter of com.x.video.tab.topbar.e.a)
     * @return true only when it reports the HORIZONTAL orientation enum
     */
    public static boolean isHorizontal(Object orientationProvider) {
        try {
            if (orientationProvider == null) return false;
            // Invoke through the public Function0 interface; the provider's
            // own class may not be public.
            Method invoke = null;
            for (Class<?> iface : orientationProvider.getClass().getInterfaces()) {
                try {
                    invoke = iface.getMethod("invoke");
                    break;
                } catch (NoSuchMethodException ignored) {
                }
            }
            if (invoke == null) {
                invoke = orientationProvider.getClass().getMethod("invoke");
            }
            Object orientation = invoke.invoke(orientationProvider);
            return orientation instanceof Enum
                    && "HORIZONTAL".equals(((Enum<?>) orientation).name());
        } catch (Throwable ignored) {
            return false;
        }
    }
}
