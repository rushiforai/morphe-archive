package io.github.sabopura.violatv.layout;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;

/**
 * React Native's shared hooks (the core feature "React Native's shared hooks"): every answer React Native reads
 * whole for JavaScript's fetch passes here once, and goes on through each feature the patch put in that changes
 * answers. Each feature reads its own switch, and one that fails is turned off alone.
 */
public final class ReactAnswers {
    private static final int FEATURE = Features.CORE_RN_ANSWERS;

    private ReactAnswers() {
    }

    /** Hook (ReplaceResult of a React Native response body read for JavaScript): the body as the features change it. */
    public static byte[] response(byte[] body) {
        byte[] answer = body;
        try {
            if (HomeTabs.applied(Features.INTERFACE_HIDE_HOME_SECTIONS)) answer = HomeSections.response(answer);
            if (HomeTabs.applied(Features.INTERFACE_HIDE_RECOMMENDED)) answer = Recommendations.response(answer);
            if (HomeTabs.applied(Features.INTERFACE_FOLLOWING_ORDER)) answer = FollowingOrder.response(answer);
            if (HomeTabs.applied(Features.INTERFACE_CONTINUE_WATCHING)) answer = ContinueWatching.response(answer);
            if (HomeTabs.applied(Features.INTERFACE_UPSELLS)) answer = Upsells.response(answer);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return answer;
    }
}
