/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-02.
 */
package app.morphe.extension.youtube.patches.overlaybutton;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;

import androidx.annotation.Nullable;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;

import app.morphe.extension.shared.utils.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34)
public class OverlayIconDrawableTest {
    private final Drawable appIcon = new ColorDrawable(Color.RED);
    private final Drawable typeIcon = new ColorDrawable(Color.BLUE);

    private Field contextField;
    private int typeIconLoads;

    @Before
    public void setUp() throws Exception {
        contextField = Utils.class.getDeclaredField("context");
        contextField.setAccessible(true);
        Utils.setContext(RuntimeEnvironment.getApplication());
    }

    @After
    public void clearContext() throws Exception {
        contextField.set(null, null);
    }

    /**
     * A wrapper whose icons come from the fields of the test instead of the attributes of an XML file.
     */
    private class TestIcon extends OverlayIconDrawable {
        private final boolean changed;
        @Nullable
        private final Drawable typeIconOfTheType;

        TestIcon(boolean changed, @Nullable Drawable typeIconOfTheType) {
            this.changed = changed;
            this.typeIconOfTheType = typeIconOfTheType;
        }

        @Override
        boolean isChanged() {
            return changed;
        }

        @Nullable
        @Override
        Drawable loadTypeIcon(Resources r, AttributeSet attrs, @Nullable Resources.Theme theme) {
            typeIconLoads++;
            return typeIconOfTheType;
        }

        @Nullable
        @Override
        Drawable loadAppIcon(Resources r, AttributeSet attrs, @Nullable Resources.Theme theme) {
            return appIcon;
        }

        @Nullable
        @Override
        ColorStateList loadTint(Resources r, AttributeSet attrs, @Nullable Resources.Theme theme) {
            return null;
        }

        TestIcon inflated() {
            applyIcon(RuntimeEnvironment.getApplication().getResources(), null, null);
            return this;
        }
    }

    @Test
    public void showsTheIconOfTheTypeWhenItHasOne() {
        TestIcon icon = new TestIcon(true, typeIcon).inflated();

        assertSame(typeIcon, icon.getDrawable());
        assertNotNull(icon.getConstantState());
    }

    @Test
    public void keepsTheIconOfTheAppWhenTheTypeHasNoIconForIt() {
        TestIcon icon = new TestIcon(true, null).inflated();

        // Nothing at all was drawn before, and the empty wrapper made a bitmap of size -1 that crashed the app.
        assertSame(appIcon, icon.getDrawable());
    }

    @Test
    public void keepsTheIconOfTheAppWhenTheButtonIsNotChanged() {
        TestIcon icon = new TestIcon(false, typeIcon).inflated();

        assertSame(appIcon, icon.getDrawable());
    }

    @Test
    public void leavesTheSettingsAloneBeforeTheAppHasSetTheContext() throws Exception {
        contextField.set(null, null);
        TestIcon icon = new TestIcon(true, typeIcon) {
            @Override
            boolean isChanged() {
                throw new AssertionError("The settings were read before the context was set");
            }
        }.inflated();

        assertSame(appIcon, icon.getDrawable());
        assertNull("A copy made too early must not be cached by Resources", icon.getConstantState());
        assertEquals(0, typeIconLoads);
    }
}
