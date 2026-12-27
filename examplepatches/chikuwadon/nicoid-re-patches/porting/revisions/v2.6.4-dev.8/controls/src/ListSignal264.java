package e.e.a;
import android.text.TextUtils;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.TextView;

/** Short effects for the label/search field only, with no semantic/touch delay or fill-after state. */
final class ListSignal264 extends AlphaAnimation {
    private ListSignal264(float start,long ms) {
        super(start, 1f);
        setDuration(ms);
        setInterpolator(ExpressiveMotion264.fastEffects());
    }
    static void changed(TextView text, CharSequence next) {
        CharSequence old = text.getText();
        if (TextUtils.equals(old,next)) return;
        boolean hadValue = !TextUtils.isEmpty(old);
        text.setText(next);
        if (hadValue) reveal(text,.85f);
    }
    static void reveal(View view, float start) {
        Animation current = view.getAnimation();
        long ms=ExpressiveMotion264.duration(view,115L);
        if (ms==0L) {
            if(current instanceof ListSignal264) view.clearAnimation();
            return;
        }
        // Preserve foreign owners incl. fill-after state. Coalesce rapid changes, never restart a pulse mid-flight.
        if (current != null && (!(current instanceof ListSignal264) || !current.hasEnded())) return;
        view.startAnimation(new ListSignal264(start,ms));
    }
}
