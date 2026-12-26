package com.laurencedawson.reddit_sync.ui.viewholders.onboarding;

import android.view.ViewGroup;

import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.ChipGroup;

/**
 * One page of Sync's onboarding: a tinted icon, a title, a description, a row of chips and a
 * content area, all inflated by the constructor, which then calls {@link #setup()}. Each page is
 * built by reflection from a {@code (ViewGroup)} constructor, and {@code bind()} is called by
 * name. The class keeps its name and its members' names. Compile only.
 */
public abstract class AbstractOnboardingViewHolder extends RecyclerView.c0 implements rb.b {
    /** The row of chips a page offers its choices in, shown where {@link #showChipGroup()}. */
    protected ChipGroup chipGroup;

    public AbstractOnboardingViewHolder(ViewGroup parent) {
    }

    public boolean applyTabletPadding() {
        return true;
    }

    public void bind() {
    }

    public String getDescription() {
        return null;
    }

    /** A layout inflated into the content area, or 0 for none. */
    public int getInnerContentRes() {
        return 0;
    }

    protected void setup() {
    }

    public boolean showChipGroup() {
        return false;
    }
}
