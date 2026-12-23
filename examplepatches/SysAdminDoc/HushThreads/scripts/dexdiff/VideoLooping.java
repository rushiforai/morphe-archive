package dexdiff;

import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.iface.Method;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static dexdiff.Contracts.*;
import static dexdiff.Support.*;

/** Disable video looping. */
final class VideoLooping {
    /** Disable video looping's extension call, and the two strings the video player's setLooping holds. */
    static final String VIDEO_LOOP = "Lapp/morphe/extension/hushthreads/feed/VideoLooping;->loop(Z)Z";
    static final String SET_LOOPING_TRACE = "HeroServicePlayer.setLooping", SET_LOOPING_NOTE = "Set Looping";

    /** The video player's setLooping, found as the patch finds it: the one instance (Z)V method holding both strings. */
    static Method featureLoopingSite(Map<String, List<Method>> clean) {
        return featureTarget(clean, m -> !m.getDefiningClass().startsWith(OWN) && !AccessFlags.STATIC.isSet(m.getAccessFlags())
                && m.getReturnType().equals("V") && m.getParameterTypes().size() == 1 && m.getParameterTypes().get(0).toString().equals("Z")
                && holds(m, SET_LOOPING_TRACE, SET_LOOPING_NOTE), "the video player's setLooping");
    }

    /**
     * Disable video looping asks first thing in the video player's setLooping about the flag it was
     * handed, and puts the answer back in the flag's own register. Nothing else in the host asks.
     */
    static void featureVideoLooping(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        Method stock = featureLoopingSite(clean);
        System.out.println("[diff] threads-feature disableVideoLooping: setLooping is " + featureSig(stock));
        featureBody(stock, featureMethod(patched, featureSig(stock)), 0, Map.of(0, featureParameterRegister(stock, 0)), VIDEO_LOOP);
        featureHostCalls(patched, VIDEO_LOOP, Map.of(featureSig(stock), 1));
    }

    /** Left out, setLooping is as Threads shipped it and nothing in the host asks the extension. */
    static void featureOmittedVideoLooping(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        featureHostCalls(patched, VIDEO_LOOP, Map.of());
        featureShipped(patched, featureLoopingSite(clean));
    }
}
