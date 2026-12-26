/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.social;

import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.ResolveInfo;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import java.util.List;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class PhotosPickerRedirectTest {
    private static final String TARGET = "sample.photos";

    private static ResolveInfo candidate(String owner, String name) {
        ResolveInfo result = new ResolveInfo();
        ActivityInfo activity = new ActivityInfo();
        activity.name = name;
        activity.packageName = owner;
        activity.exported = true;
        activity.enabled = true;
        activity.applicationInfo = new ApplicationInfo();
        activity.applicationInfo.enabled = true;
        result.activityInfo = activity;
        return result;
    }

    @Test public void choosesOnlyTheConfiguredAccessiblePicker() {
        ResolveInfo right = candidate(TARGET, "Picker");
        ResolveInfo other = candidate("sample.other", "Picker");
        ResolveInfo unexported = candidate(TARGET, "Hidden");
        unexported.activityInfo.exported = false;
        ResolveInfo restricted = candidate(TARGET, "Restricted");
        restricted.activityInfo.permission = "sample.permission";
        assertSame(right.activityInfo, PhotosPickerRedirect.uniqueActivity(List.of(other, unexported, restricted, right), TARGET));
        assertNull(PhotosPickerRedirect.uniqueActivity(List.of(other, unexported, restricted), TARGET));
    }

    @Test public void ambiguityFallsBackInsteadOfPickingAnArbitraryActivity() {
        ResolveInfo first = candidate(TARGET, "First");
        ResolveInfo second = candidate(TARGET, "Second");
        assertNull(PhotosPickerRedirect.uniqueActivity(List.of(first, second), TARGET));
        assertNull(PhotosPickerRedirect.uniqueActivity(List.of(), TARGET));
        assertFalse(PhotosPickerRedirect.tryOpen(null, 11116, TARGET));
    }
}
