package app.southstar21.extension.shared.bar;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Outline;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.SystemColors;
import app.southstar21.extension.shared.settings.Tr;

/** The way into a garage (see {@link BarMenu#garageCard}): the bar as it is on a small stage, and under it the garage's name. */
@SuppressLint("ViewConstructor")
final class GarageCard extends LinearLayout {
    static final int STAGE_DP = 148;
    private static final int INSET_DP = 6, RADIUS_DP = 28;

    private final GarageSource source;
    private final FrameLayout stage;
    private final Fluid.Palette pal;
    private final TextView look;
    private final Runnable settingsChanged = this::changed;
    private GarageStage bar;

    GarageCard(Activity activity, GarageSource source, Runnable refresh) {
        super(activity);
        this.source = source;
        pal = BarKit.palette(activity);
        float density = activity.getResources().getDisplayMetrics().density;
        setOrientation(VERTICAL);
        setBackground(Fluid.card(activity, pal, RADIUS_DP));

        stage = new FrameLayout(activity) {
            @Override
            public boolean onInterceptTouchEvent(MotionEvent ev) {
                // Touches go to the card, not the bar's tabs.
                return true;
            }
        };
        stage.setBackgroundColor(pal.dark ? SystemColors.PREVIEW_DARK : 0xFFE3E5EC);
        stage.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), (RADIUS_DP - INSET_DP) * density);
            }
        });
        stage.setClipToOutline(true);
        stage.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        // The one with threads for glass takes a moment the first time: another one meanwhile.
        if (source.pictureNow() != null) show(source.pictureNow());
        source.picture(this::show);
        LayoutParams stageLp = new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Dims.dp(density, source.cardStageDp()));
        int in = Dims.dp(density, INSET_DP);
        stageLp.setMargins(in, in, in, 0);
        addView(stage, stageLp);

        LinearLayout foot = new LinearLayout(activity);
        foot.setGravity(Gravity.CENTER_VERTICAL);
        foot.setPaddingRelative(Dims.dp(density, 20), Dims.dp(density, 14), Dims.dp(density, 18), Dims.dp(density, 16));
        LinearLayout words = new LinearLayout(activity);
        words.setOrientation(VERTICAL);
        words.addView(Fluid.text(activity, source.title(), 17, pal.text, Fluid.BOLD));
        look = Fluid.text(activity, "", 14, pal.sub, Fluid.REGULAR);
        look.setPadding(0, Dims.dp(density, 2), 0, 0);
        words.addView(look);
        foot.addView(words, new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        ImageView chevron = new ImageView(activity);
        chevron.setImageDrawable(GarageIcons.line("chev", pal.dark ? SystemColors.CHEVRON_ON_DARK : pal.off, density, 16, 2.4f));
        foot.addView(chevron, new LayoutParams(Dims.dp(density, 16), Dims.dp(density, 16)));
        addView(foot);
        name();
        setOnClickListener(v -> {
            if (bar != null) bar.carryOut();
            Garage.open(activity, v, source, null, refresh);
        });
        Fluid.press(this, 0.98f, 0.98f);
        setLayoutParams(new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private void name() {
        String name = source.nameOf(source.stored());
        look.setText(name);
        setContentDescription(Tr.t(source.title()) + ". " + name);
    }

    /** A switch on the same page changed the bar. */
    private void changed() {
        name();
        if (bar != null) bar.changed();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        source.watch(settingsChanged);
        changed();
    }

    @Override
    protected void onDetachedFromWindow() {
        source.unwatch(settingsChanged);
        super.onDetachedFromWindow();
    }

    private void show(Bitmap picture) {
        if (bar != null) {
            bar.setPicture(picture);
            return;
        }
        // What's stored at the time it asks: the page the card is on has switches of its own.
        bar = source.stage((Activity) getContext(), source::stored, picture);
        // The stage has its own corners.
        bar.view().setClipToOutline(false);
        bar.setDark(pal.dark);
        stage.addView(bar.view(), new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
    }
}
