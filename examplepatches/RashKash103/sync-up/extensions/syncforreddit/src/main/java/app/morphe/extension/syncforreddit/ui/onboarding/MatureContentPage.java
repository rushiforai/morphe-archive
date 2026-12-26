package app.morphe.extension.syncforreddit.ui.onboarding;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.laurencedawson.reddit_sync.ui.viewholders.onboarding.AbstractOnboardingViewHolder;
import com.laurencedawson.reddit_sync.ui.views.onboarding.OnboardingFrameLayout;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.ui.mature.MatureContent;

/**
 * Offers to turn on mature content as part of setting Sync up. One button, then a line that
 * says what is being done, and then what happened, all within the page. See
 * {@link MatureContent} for the steps and what Reddit can refuse.
 *
 * @noinspection unused
 */
public class MatureContentPage extends AbstractOnboardingViewHolder {
    // Not initialized where declared: Sync's constructor calls setup() before initializers run.
    private TextView button;
    private ProgressBar spinner;
    private ImageView result;
    private TextView status;
    private boolean working;

    public MatureContentPage(ViewGroup parent) {
        super(parent);
    }

    @Override
    public int getIconRes() {
        return Pages.icon(itemView.getContext(), "sync_up_ic_explicit",
                "outline_visibility_24", "outline_lock_open_24", "outline_info_24");
    }

    @Override
    public String getTitle() {
        return "Mature content";
    }

    @Override
    public String getDescription() {
        return "Reddit only shows NSFW posts in apps like Sync to accounts that moderate a "
                + "community. Sync Up can make you a private one, named after your account and "
                + "seen only by you, and turn mature content on.";
    }

    @Override
    protected void setup() {
        Pages.markAsOurs(itemView);
        try {
            build();
        } catch (Throwable ex) {
            Logger.printInfo(() -> "onboarding: could not build the mature content page: " + ex);
        }
    }

    private void build() {
        Context context = itemView.getContext();
        ViewGroup content = Pages.content(itemView);
        if (content == null) {
            return;
        }
        int accent = gb.i.q();
        int words = Pages.textColor(itemView);

        OnboardingFrameLayout panel = new OnboardingFrameLayout(context);
        LinearLayout column = new LinearLayout(context);
        column.setOrientation(LinearLayout.VERTICAL);
        int pad = Pages.dp(context, 24);
        column.setPadding(pad, pad, pad, pad);
        panel.addView(column);

        LinearLayout line = new LinearLayout(context);
        line.setOrientation(LinearLayout.HORIZONTAL);
        line.setGravity(Gravity.CENTER_VERTICAL);
        spinner = new ProgressBar(context);
        spinner.setIndeterminateTintList(ColorStateList.valueOf(accent));
        int spin = Pages.dp(context, 24);
        line.addView(spinner, new LinearLayout.LayoutParams(spin, spin));
        result = new ImageView(context);
        result.setImageTintList(ColorStateList.valueOf(accent));
        line.addView(result, new LinearLayout.LayoutParams(spin, spin));
        status = Pages.text(context, 16);
        status.setTextColor(words);
        LinearLayout.LayoutParams beside = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        beside.leftMargin = Pages.dp(context, 16);
        line.addView(status, beside);
        column.addView(line);

        button = Pages.text(context, 16);
        button.setGravity(Gravity.CENTER);
        button.setTextColor(words);
        GradientDrawable pill = new GradientDrawable();
        pill.setCornerRadius(Pages.dp(context, 100));
        // As Sync's own buttons on these pages: the accent, faded.
        pill.setColor((accent & 0x00FFFFFF) | 0x55000000);
        button.setBackground(pill);
        int across = Pages.dp(context, 16);
        button.setPadding(across, across, across, across);
        LinearLayout.LayoutParams below = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        below.topMargin = Pages.dp(context, 20);
        column.addView(button, below);
        button.setOnClickListener(tapped -> turnOn());

        int side = Pages.dp(context, 16);
        ViewGroup.MarginLayoutParams where = new ViewGroup.MarginLayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        where.leftMargin = side;
        where.rightMargin = side;
        content.addView(panel, where);

        idle();
    }

    private void idle() {
        spinner.setVisibility(View.GONE);
        if (MatureContent.account() == null) {
            show(R.INFO, "Sign in first. You can turn this on later from Settings, under "
                    + "Filters.");
            button.setVisibility(View.GONE);
            return;
        }
        result.setVisibility(View.GONE);
        status.setText("It takes a few seconds, and it can also be done later from Settings, "
                + "under Filters.");
        button.setText("Turn on mature content");
        button.setVisibility(View.VISIBLE);

        if (Boolean.TRUE.equals(MatureContent.known())) {
            alreadyOn();
        }
        MatureContent.check(on -> {
            if (on && !working) {
                alreadyOn();
            }
        });
    }

    private void alreadyOn() {
        button.setVisibility(View.GONE);
        show(R.DONE, "Mature content is already on for your account.");
    }

    private void turnOn() {
        if (working) {
            return;
        }
        working = true;
        button.setVisibility(View.GONE);
        result.setVisibility(View.GONE);
        spinner.setVisibility(View.VISIBLE);
        status.setText("Starting…");
        MatureContent.turnOn(new MatureContent.Listener() {
            @Override
            public void step(String doing) {
                status.setText(doing);
            }

            @Override
            public void done(String said) {
                working = false;
                spinner.setVisibility(View.GONE);
                show(R.DONE, said);
            }

            @Override
            public void failed(String why) {
                working = false;
                spinner.setVisibility(View.GONE);
                show(R.FAILED, why);
                button.setText("Try again");
                button.setVisibility(View.VISIBLE);
            }
        });
    }

    private enum R { INFO, DONE, FAILED }

    private void show(R kind, String words) {
        Context context = itemView.getContext();
        int icon;
        switch (kind) {
            case DONE:
                icon = Pages.icon(context, "outline_check_circle_24", "outline_done_24",
                        "outline_info_24");
                break;
            case FAILED:
                icon = Pages.icon(context, "outline_report_24", "outline_info_24");
                break;
            default:
                icon = Pages.icon(context, "outline_info_24");
        }
        if (icon != 0) {
            result.setImageResource(icon);
            result.setVisibility(View.VISIBLE);
        } else {
            result.setVisibility(View.GONE);
        }
        status.setText(words);
    }
}
