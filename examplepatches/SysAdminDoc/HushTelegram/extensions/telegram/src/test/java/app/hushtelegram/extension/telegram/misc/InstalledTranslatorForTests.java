/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.robolectric.Shadows.shadowOf;

import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.Signature;
import android.content.pm.SigningInfo;
import android.os.IBinder;

import org.robolectric.RuntimeEnvironment;
import org.robolectric.shadow.api.Shadow;
import org.robolectric.shadows.ShadowSigningInfo;

import java.security.MessageDigest;

/** The Translator app as a test installs it, signed by a key of the test's own that counts as the developer's. */
public final class InstalledTranslatorForTests {
    static final int UID = 10_123;
    static final Signature DEVELOPER = new Signature(new byte[] {1, 2, 3});
    static final Signature SOMEBODY = new Signature(new byte[] {4, 5, 6});

    private InstalledTranslatorForTests() {}

    public static void install() throws Exception {
        StringBuilder hex = new StringBuilder();
        for (byte b : MessageDigest.getInstance("SHA-256").digest(DEVELOPER.toByteArray())) hex.append(String.format("%02x", b));
        InstalledTranslator.signer = hex.toString();
        install(DEVELOPER);
    }

    static void install(Signature signature) {
        SigningInfo signing = Shadow.newInstanceOf(SigningInfo.class);
        ((ShadowSigningInfo) Shadow.extract(signing)).setSignatures(new Signature[] {signature});
        PackageInfo info = new PackageInfo();
        info.packageName = InstalledTranslator.PACKAGE;
        info.signingInfo = signing;
        info.applicationInfo = new ApplicationInfo();
        info.applicationInfo.packageName = InstalledTranslator.PACKAGE;
        info.applicationInfo.uid = UID;
        shadowOf(RuntimeEnvironment.getApplication().getPackageManager()).installPackage(info);
    }

    /** Has the installed app answer with [service] when that exact component is connected to. */
    static void answers(IBinder service) {
        ComponentName component = new ComponentName("dev.davidv.translator", "dev.davidv.translator.AidlTranslationService");
        shadowOf(RuntimeEnvironment.getApplication())
                .setComponentNameAndServiceForBindServiceForIntent(new Intent().setComponent(component), component, service);
    }

    public static void forget() {
        InstalledTranslator.signer = InstalledTranslator.SIGNER;
        shadowOf(RuntimeEnvironment.getApplication().getPackageManager()).removePackage(InstalledTranslator.PACKAGE);
    }
}
