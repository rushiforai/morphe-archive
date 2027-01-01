package app.voidhack.extension.applemusic.tablet;

import android.content.Context;
import android.util.AttributeSet;
import android.view.ViewGroup;
import android.widget.ImageView;

public final class TabletInterludeDot extends ImageView {
    public TabletInterludeDot(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    public void setLayoutParams(ViewGroup.LayoutParams params) {
        // Scale the XML dimensions once. Apple Music reapplies these same params for RTL/duet alignment.
        if (getLayoutParams() == null && params instanceof ViewGroup.MarginLayoutParams) {
            float scale = TabletLyricTextView.percent(getContext()) / 100f;
            ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) params;
            margins.width = Math.round(margins.width * scale);
            margins.height = Math.round(margins.height * scale);
            margins.leftMargin = Math.round(margins.leftMargin * scale);
            margins.rightMargin = Math.round(margins.rightMargin * scale);
        }
        super.setLayoutParams(params);
    }
}
