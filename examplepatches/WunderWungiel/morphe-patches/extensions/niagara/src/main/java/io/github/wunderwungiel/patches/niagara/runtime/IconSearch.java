package io.github.wunderwungiel.patches.niagara.runtime;

import android.app.Activity;
import android.content.ComponentName;
import android.graphics.RectF;
import android.os.Message;
import android.os.UserHandle;
import android.widget.ImageView;

import androidx.annotation.Nullable;

/** Added by the patch to Niagara's {@code CloseAppAnimationView}. Its {@code onGlobalLayout} runs the search. */
public interface IconSearch {
    void patch_setHome(Activity home);

    /** Forgets the last position and sets the app to look for. Niagara sends its answer to {@code reply}. */
    void patch_setClosingApp(ComponentName app, UserHandle user, Message reply);

    void patch_clearClosingApp();

    /** The icon that was found, or null. */
    @Nullable
    ImageView patch_getIcon();

    void patch_setIcon(ImageView icon);

    /** Where the icon is on the screen. Empty if it was not found. */
    RectF patch_getPosition();
}
