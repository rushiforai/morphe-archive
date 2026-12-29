package me.toidicakhia.extension.locket.displaytime;

import android.app.Activity;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import me.toidicakhia.extension.locket.extra.LocketExtraEntry;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

/** Entry point used only by this feature's native Privacy row. */
public final class PostCaptureTimeMenu {
    private static final Function1<Object, Object> MENU_ACTION = ignored -> {
        Activity activity = LocketExtraEntry.getResumedActivity();
        if (LocketUiKit.isActivityAlive(activity)) {
            new CaptureTimeSheet(activity).show();
        }
        return Unit.INSTANCE;
    };

    private PostCaptureTimeMenu() {}

    public static Function1<Object, Object> menuAction() {
        return MENU_ACTION;
    }
}
