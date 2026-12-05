package dev.jason.gboardpatches.extension.core;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Resources;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import dev.jason.gboardpatches.extension.packagerename.GboardPackageIdentity;

/**
 * Pins the rule the hotkey icons, the second-toolbar editor and the LAN FTP tile all rely on:
 * ask the app's own package name, then the name the resource table was built with, because Change
 * package name rewrites the manifest and leaves resources.arsc on the stock name.
 */
@RunWith(RobolectricTestRunner.class)
public final class GboardResourceIdsTest {
    private static final String STOCK = GboardPackageIdentity.OFFICIAL_PACKAGE;
    private static final String RENAMED = "dev.jason.com.google.android.inputmethod.latin";
    private static final String DRAWABLE = "drawable";
    private static final String NAME = "flexboard_icon_work";

    @Test
    public void asksTheAppPackageFirstAndFallsBackToTheStockName() {
        RecordingResources resources = new RecordingResources();
        resources.answer(STOCK, 42);

        Assert.assertEquals(42, GboardResourceIds.byName(resources, RENAMED, DRAWABLE, NAME));
        Assert.assertEquals(Arrays.asList(RENAMED, STOCK), resources.askedPackages);
    }

    @Test
    public void keepsTheAppsOwnAnswerWithoutAskingTheStockName() {
        RecordingResources resources = new RecordingResources();
        resources.answer(RENAMED, 7);

        Assert.assertEquals(7, GboardResourceIds.byName(resources, RENAMED, DRAWABLE, NAME));
        Assert.assertEquals(Collections.singletonList(RENAMED), resources.askedPackages);
    }

    @Test
    public void doesNotRetryWhenThePackageIsAlreadyTheStockOne() {
        RecordingResources resources = new RecordingResources();

        Assert.assertEquals(0, GboardResourceIds.byName(resources, STOCK, DRAWABLE, NAME));
        Assert.assertEquals(Collections.singletonList(STOCK), resources.askedPackages);
    }

    @Test
    public void missingNameOrTypeAnswersZeroWithoutAsking() {
        RecordingResources resources = new RecordingResources();

        Assert.assertEquals(0, GboardResourceIds.byName(resources, RENAMED, DRAWABLE, ""));
        Assert.assertEquals(0, GboardResourceIds.byName(resources, RENAMED, DRAWABLE, null));
        Assert.assertEquals(0, GboardResourceIds.byName(resources, RENAMED, null, NAME));
        Assert.assertEquals(0, GboardResourceIds.byName((Resources) null, RENAMED, DRAWABLE, NAME));
        Assert.assertTrue(resources.askedPackages.isEmpty());
    }

    @Test
    public void contextOverloadUsesItsOwnPackageNameAndResources() {
        RecordingResources resources = new RecordingResources();
        resources.answer(STOCK, 9);
        Context renamed = new ContextWrapper(RuntimeEnvironment.getApplication()) {
            @Override
            public String getPackageName() {
                return RENAMED;
            }

            @Override
            public Resources getResources() {
                return resources;
            }
        };

        Assert.assertEquals(9, GboardResourceIds.byName(renamed, DRAWABLE, NAME));
        Assert.assertEquals(Arrays.asList(RENAMED, STOCK), resources.askedPackages);
        Assert.assertEquals(0, GboardResourceIds.byName((Context) null, DRAWABLE, NAME));
    }

    /**
     * Answers per package and records every ask, in order. It never delegates to the base table:
     * the test app has no such resource, and a wrong package name must not resolve by accident.
     */
    private static final class RecordingResources extends Resources {
        private final Map<String, Integer> answers = new HashMap<>();
        private final List<String> askedPackages = new ArrayList<>();

        @SuppressWarnings("deprecation")
        RecordingResources() {
            super(
                    RuntimeEnvironment.getApplication().getResources().getAssets(),
                    RuntimeEnvironment.getApplication().getResources().getDisplayMetrics(),
                    RuntimeEnvironment.getApplication().getResources().getConfiguration());
        }

        void answer(String packageName, int id) {
            answers.put(packageName, id);
        }

        @Override
        public int getIdentifier(String name, String type, String packageName) {
            askedPackages.add(packageName);
            Integer id = answers.get(packageName);
            return id == null ? 0 : id;
        }
    }
}
