/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowPendingIntent;

import app.morphe.extension.hushthreads.settings.FamilyNames;
import app.morphe.extension.shared.diagnostics.HookStatus;

/**
 * Fix notification setup crash: the broadcast Threads' old push sign-up wraps around an Intent
 * aimed at Google's placeholder package carries no mutability flag, which Android 12 and later
 * refuse from an app that targets them. The stand-in adds FLAG_IMMUTABLE and changes nothing else.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {30, 37})
public class PushRegistrationTest {
    private static final String PLACEHOLDER = "com.google.example.invalidpackage";

    @After public void clear() {
        HookStatus.clear();
    }

    /** The bits are the platform's own, so the stand-in asks Android for what it means. */
    @Test public void theFlagsAreTheOnesAndroidReads() {
        assertEquals(PendingIntent.FLAG_IMMUTABLE, PushRegistration.FLAG_IMMUTABLE_BIT);
        assertEquals(PendingIntent.FLAG_MUTABLE, PushRegistration.FLAG_MUTABLE_BIT);
    }

    /** Threads' call, flags 0, comes back an immutable broadcast with the same request code and target. */
    @Test public void theSignUpBroadcastIsImmutableAndKeepsItsTarget() {
        Context context = RuntimeEnvironment.getApplication();
        Intent intent = new Intent().setPackage(PLACEHOLDER);

        PendingIntent broadcast = PushRegistration.immutableBroadcast(context, 0, intent, 0);

        ShadowPendingIntent shadow = Shadows.shadowOf(broadcast);
        assertTrue(shadow.isBroadcast());
        assertTrue("the broadcast isn't immutable", shadow.isImmutable());
        assertEquals(PendingIntent.FLAG_IMMUTABLE, shadow.getFlags());
        assertEquals(0, shadow.getRequestCode());
        assertEquals(PLACEHOLDER, shadow.getSavedIntent().getPackage());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains(FamilyNames.PUSH_REGISTRATION + ": invoked 1"));
        assertTrue(report, report.contains(PushRegistration.MADE_IMMUTABLE + " 1"));
    }

    /** Any other flag and request code passed in go through as they came. */
    @Test public void otherFlagsAndTheRequestCodeGoThrough() {
        Context context = RuntimeEnvironment.getApplication();
        Intent intent = new Intent("a.sign.up").setPackage(PLACEHOLDER);

        PendingIntent broadcast = PushRegistration.immutableBroadcast(context, 7, intent,
                PendingIntent.FLAG_UPDATE_CURRENT);

        ShadowPendingIntent shadow = Shadows.shadowOf(broadcast);
        assertEquals(PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE, shadow.getFlags());
        assertEquals(7, shadow.getRequestCode());
        assertEquals("a.sign.up", shadow.getSavedIntent().getAction());
        assertEquals(PLACEHOLDER, shadow.getSavedIntent().getPackage());
    }

    /** A call that already says which it is keeps its answer, mutable included. */
    @Test public void aBroadcastThatNamesItsMutabilityIsLeftAlone() {
        assertEquals(PendingIntent.FLAG_MUTABLE, PushRegistration.withMutability(PendingIntent.FLAG_MUTABLE));
        assertEquals(PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_ONE_SHOT,
                PushRegistration.withMutability(PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_ONE_SHOT));
        assertEquals(PendingIntent.FLAG_IMMUTABLE, PushRegistration.withMutability(0));

        Context context = RuntimeEnvironment.getApplication();
        PendingIntent broadcast = PushRegistration.immutableBroadcast(context, 0,
                new Intent().setPackage(PLACEHOLDER), PendingIntent.FLAG_MUTABLE);
        ShadowPendingIntent shadow = Shadows.shadowOf(broadcast);
        assertFalse("a mutable broadcast was made immutable", shadow.isImmutable());
        assertEquals(PendingIntent.FLAG_MUTABLE, shadow.getFlags());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains(PushRegistration.ALREADY_SET + " 1"));
        assertFalse(report, report.contains(PushRegistration.MADE_IMMUTABLE));
    }
}
