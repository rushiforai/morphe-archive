package e.e.a;



import android.content.Context;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;

/** Command surfaces, not list rows. Uses native state dispatch; doesn't own gestures or transitions. */
final class ExpressiveControl264 {
    private ExpressiveControl264() {}
    static CheckBox check(Context c) {
        // The existing verified MDC checkbox factory handles missing style, icon, API and linkage.
        // Its contrast-correct checked/unchecked/disabled palette is kept intact.
        CheckBox box;
        if (ExpressiveMotion264.systemEnabled()) box = RankingMaterialCheck44.create(c);
        else {
            box = RankingCheck44.create(c);
            if (Build.VERSION.SDK_INT >= 21) M3Close43.rankingCheck(box);
        }
        int target = PanelUi.dp(c, 48);
        box.setMinimumHeight(Math.max(target, box.getMinimumHeight()));
        box.setMinHeight(Math.max(target, box.getMinHeight()));
        box.setMinimumWidth(Math.max(target, box.getMinimumWidth()));
        box.setMinWidth(Math.max(target, box.getMinWidth()));
        return box;
    }
    static TextView choice(Context c, String label, int sp) {
        if (ExpressiveMotion264.systemEnabled()) try {
            Button b = FeedMaterialButtons276.createClear(c, UiStrings.translate(label));
            if (b != null) {
                b.setTag(null); // factory's dialog tag does not belong to a popup choice
                b.setElevation(0f);
                b.setStateListAnimator(null);
                b.setSingleLine(false);
                b.setMaxLines(Integer.MAX_VALUE);
                b.setEllipsize(null);
                b.setTextSize(sp);
                return b;
            }
        } catch (LinkageError | RuntimeException missingStyle) {
            // As in the existing factories, fall back locally; never swallow VM resource errors.
        }
        Button row = new Button(c);
        row.setAllCaps(false);
        row.setSingleLine(false);
        row.setMaxLines(Integer.MAX_VALUE);
        row.setEllipsize(null);
        row.setText(UiStrings.translate(label));
        row.setTextSize(sp);
        row.setTextColor(PanelUi.ink(c));
        if(Build.VERSION.SDK_INT >= 21) {
            row.setStateListAnimator(null);
            row.setElevation(0f);
            row.setBackgroundTintList(null);
        }
        row.setBackground(action(c, 0, 14));
        return row;
    }
    static Drawable action(Context c, int base, int radiusDp) {
        if(Build.VERSION.SDK_INT < 21) return new ColorDrawable(base);
        return new MorphCommand264(c,base,radiusDp);
    }
}
