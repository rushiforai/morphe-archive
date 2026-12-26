package com.laurencedawson.reddit_sync.ui.viewholders.onboarding.pages;

import android.view.View;
import android.view.ViewGroup;

import com.laurencedawson.reddit_sync.ui.viewholders.onboarding.AbstractOnboardingViewHolder;

/** Sync's *Navigation type* page: Bottom, Drawer, and Both. Compile only. */
public class NavigationModeViewHolder extends AbstractOnboardingViewHolder {
    public NavigationModeViewHolder(ViewGroup parent) {
        super(parent);
    }

    @Override
    public int getIconRes() {
        return 0;
    }

    @Override
    public String getTitle() {
        return null;
    }

    /** Every chip on the page calls this, through a listener holding the page. */
    public void onChipClicked(View chip) {
    }
}
