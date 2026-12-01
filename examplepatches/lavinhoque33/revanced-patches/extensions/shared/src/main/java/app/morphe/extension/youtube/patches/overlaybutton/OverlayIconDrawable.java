/*
 * Copyright (C) 2026 lavinhoque33
 *
 * This file is part of the revanced-patches project:
 * https://github.com/anddea/revanced-patches
 *
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-30.
 *
 * ------------------------------------------------------------------------
 * GPLv3 Section 7 – Additional Terms & Attribution Requirements
 * ------------------------------------------------------------------------
 *
 * This file contains substantial original work by the author(s) listed above.
 *
 * In accordance with Section 7 of the GNU General Public License v3.0,
 * the following additional terms apply to this file:
 *
 * 1. Source Credit Preservation (Section 7(b)): This specific copyright notice
 *    and the list of original authors above must be preserved in any copy
 *    or derivative work. You may add your own copyright notice below it,
 *    but you may not remove the original one.
 *
 * 2. Origin & Modification Marking (Section 7(c)): Modified versions must be
 *    clearly marked as such (e.g., by adding a "Modified by" line or a new
 *    copyright notice) and must not be misrepresented as the original work.
 *
 * 3. Version Control Attribution (Section 7(b)): Any ports or substantial
 *    modifications must retain historical authorship credit in version control
 *    systems (e.g., Git), listing original author(s) appropriately and
 *    modifiers as committers or co-authors.
 *
 * 4. User Interface Attribution (Section 7(b)): Any works containing or
 *    derived from this material must maintain a visible credit or
 *    acknowledgment to the original author(s) within the application's
 *    user interface (e.g., in an "About" or "Credits" section).
 */

package app.morphe.extension.youtube.patches.overlaybutton;

import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableWrapper;
import android.util.AttributeSet;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

import java.io.IOException;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceType;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.youtube.settings.Settings;

/**
 * An icon of the overlay buttons in the selected icon type.
 * <p>
 * The patch puts a {@code <drawable class>} of this class where the app's icon was, so everything that loads
 * the icon gets it, whether a layout, a selector or the app's code. The wrapper names the icon in
 * {@code android:name}, and the icon of each type is the drawable with the suffix of the type, such as
 * {@code ic_vr_thin}. The wrapper keeps the icon it names in {@code android:drawable} when there is no such icon,
 * which is the app's own icon for an icon type that does not cover every icon.
 * <p>
 * A wrapper inside a selector can have an {@code android:tint}, which replaces the tint of a bitmap.
 */
@SuppressWarnings("unused")
public class OverlayIconDrawable extends DrawableWrapper {

    public enum IconType {
        BOLD("_bold"),
        ROUNDED("_rounded"),
        THIN("_thin");

        public final String suffix;

        IconType(String suffix) {
            this.suffix = suffix;
        }
    }

    /**
     * The icons above the player, which keep the icons of the app unless they are changed.
     */
    public static final class TopButton extends OverlayIconDrawable {
        @Override
        boolean isChanged() {
            return Settings.OVERLAY_BUTTONS_CHANGE_TOP.get();
        }
    }

    private static final String ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android";

    public OverlayIconDrawable() {
        super(null);
    }

    boolean isChanged() {
        return true;
    }

    // The icons are tinted with theme attributes, so they are loaded with the theme of the caller.
    @Override
    public void inflate(@NonNull Resources r, @NonNull XmlPullParser parser,
                        @NonNull AttributeSet attrs, @Nullable Resources.Theme theme)
            throws XmlPullParserException, IOException {
        super.inflate(r, parser, attrs, theme);
        if (!isChanged()) return;

        String name = attrs.getAttributeValue(ANDROID_NAMESPACE, "name");
        if (name == null) return;

        String iconName = name + Settings.OVERLAY_BUTTONS_ICON_TYPE.get().suffix;
        int id = ResourceUtils.getIdentifier(iconName, ResourceType.DRAWABLE);
        if (id == 0) return;

        try {
            Drawable icon = r.getDrawable(id, theme);
            ColorStateList tint = getTint(r, attrs, theme);
            if (tint != null) {
                // The bitmap is shared by everything that loads the icon, and a tint changes it.
                icon = icon.mutate();
                icon.setTintList(tint);
            }
            setDrawable(icon);
        } catch (Exception ex) {
            Logger.printException(() -> "Could not load overlay icon: " + iconName, ex);
        }
    }

    @Nullable
    private static ColorStateList getTint(Resources r, AttributeSet attrs, @Nullable Resources.Theme theme) {
        int[] tintAttribute = {android.R.attr.tint};
        TypedArray array = theme != null
                ? theme.obtainStyledAttributes(attrs, tintAttribute, 0, 0)
                : r.obtainAttributes(attrs, tintAttribute);

        try {
            return array.getColorStateList(0);
        } catch (UnsupportedOperationException ex) {
            // A theme attribute the caller has no theme for.
            return null;
        } finally {
            array.recycle();
        }
    }

    // A selector shares the icons it has between its copies when an icon has no constant state,
    // so the icon makes the constant state of the icon it shows.
    @Nullable
    @Override
    public ConstantState getConstantState() {
        Drawable icon = getDrawable();
        ConstantState iconState = icon == null ? null : icon.getConstantState();

        return iconState == null ? null : new IconState(this, iconState);
    }

    @NonNull
    @Override
    public Drawable mutate() {
        Drawable drawable = getDrawable();
        if (drawable != null) {
            drawable.mutate();
        }
        return this;
    }

    private static final class IconState extends ConstantState {
        private final boolean topButton;
        private final ConstantState iconState;

        IconState(OverlayIconDrawable drawable, ConstantState iconState) {
            this.topButton = drawable instanceof TopButton;
            this.iconState = iconState;
        }

        @NonNull
        @Override
        public Drawable newDrawable() {
            OverlayIconDrawable drawable = topButton ? new TopButton() : new OverlayIconDrawable();
            drawable.setDrawable(iconState.newDrawable());
            return drawable;
        }

        @NonNull
        @Override
        public Drawable newDrawable(@Nullable Resources res) {
            OverlayIconDrawable drawable = topButton ? new TopButton() : new OverlayIconDrawable();
            drawable.setDrawable(iconState.newDrawable(res));
            return drawable;
        }

        @Override
        public int getChangingConfigurations() {
            return iconState.getChangingConfigurations();
        }
    }
}
