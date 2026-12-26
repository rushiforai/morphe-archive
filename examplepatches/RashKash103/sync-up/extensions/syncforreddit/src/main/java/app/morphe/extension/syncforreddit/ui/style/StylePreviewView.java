package app.morphe.extension.syncforreddit.ui.style;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.ImageView;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.syncforreddit.settings.SyncUpSettings;

/**
 * A picture of the style chosen, drawn as Sync draws the phones on its onboarding pages, and
 * redrawn when the choice changes. The same view is on the onboarding's Style page and above the
 * choice on the Style settings page, where it is named in a layout of ours.
 *
 * @noinspection unused
 */
public class StylePreviewView extends ImageView {
    private static final String KEY = "sync_up_style";
    private static final String PREFIX = "sync_up_style_preview_";

    private boolean listening;

    public StylePreviewView(Context context) {
        super(context);
        setScaleType(ScaleType.FIT_CENTER);
    }

    public StylePreviewView(Context context, AttributeSet attributes) {
        super(context, attributes);
        setScaleType(ScaleType.FIT_CENTER);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        show();
        if (!listening) {
            listening = true;
            SyncUpSettings.whenChanged(KEY, this, () -> post(this::show));
        }
    }

    /** Draws the style chosen now. */
    public void show() {
        show(SyncUpSettings.word(KEY, "stock"));
    }

    /** Draws one style, whether or not it is chosen. */
    public void show(String style) {
        try {
            int picture = ResourceUtils.getIdentifier(ResourceType.DRAWABLE, PREFIX + style);
            if (picture == 0) {
                picture = ResourceUtils.getIdentifier(ResourceType.DRAWABLE, PREFIX + "stock");
            }
            if (picture != 0) {
                setImageResource(picture);
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "style: could not draw the preview: " + ex);
        }
    }
}
