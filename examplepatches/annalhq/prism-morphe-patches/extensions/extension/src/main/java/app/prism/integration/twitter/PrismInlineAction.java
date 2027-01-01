package app.prism.integration.twitter;

import android.content.Context;
import app.prism.integration.twitter.api.PrismCaptureJob;
import kotlin.jvm.functions.Function0;

public final class PrismInlineAction implements Function0<Object> {
    // Set once when the optional Piko registry loads, before NewX composes the timeline.
    public static volatile boolean enabled = true;

    private final Context context;
    private final String postId;
    private final String screenName;
    private final String displayName;
    private final Object unit;

    private PrismInlineAction(Context context, String postId, String screenName, String displayName, Object unit) {
        this.context = context;
        this.postId = postId;
        this.screenName = screenName;
        this.displayName = displayName;
        this.unit = unit;
    }

    public static Function0<Object> create(Context context, String postId, String screenName, String displayName,
            Object unit) {
        return new PrismInlineAction(context, postId, screenName, displayName, unit);
    }

    @Override
    public Object invoke() {
        PrismSaveConfirmation.track(context);
        PrismCaptureJob.enqueue(context.getApplicationContext(), postId, screenName, displayName);
        return unit;
    }

    public Function0<Object> longPress() {
        return () -> {
            PrismSaveEditor.open(context, postId, screenName, displayName);
            return unit;
        };
    }
}
