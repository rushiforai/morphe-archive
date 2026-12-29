/*
 * Copyright 2026 HushPine contributors
 * https://github.com/SysAdminDoc/HushPine
 */
package app.morphe.extension.pinedrama.privacy;

import android.content.pm.PackageInfo;
import android.content.pm.Signature;
import android.content.pm.SigningInfo;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import app.morphe.extension.shared.Logger;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * The Android 9 and later half of {@link StoreIdentity}'s certificate answer: how a store build's
 * signing certificates read. From Android 9 PineDrama can ask its self-package wrapper for
 * GET_SIGNING_CERTIFICATES and read the {@link SigningInfo} it gets instead of the signatures. A
 * store build has one signer, PineDrama's, and no rotation behind it.
 *
 * <p>{@link SigningInfo} can't be filled in by an app before Android 15, so the real one is handed
 * back and remembered when it describes PineDrama, and the patch stands in front of each of the
 * three reads PineDrama makes off it. It doesn't override {@code equals}, so the map holds those
 * exact objects, and only while PineDrama still does.
 */
@RequiresApi(28)
@SuppressWarnings("unused")
public final class StoreSigningInfo {
    private static final Map<SigningInfo, Boolean> OWN =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static volatile boolean logged;

    private StoreSigningInfo() {
    }

    /**
     * Called with PineDrama's own package, read with its signing certificates while the switch is
     * on. The field is read here rather than in {@link StoreIdentity}, which runs on Android 8 too.
     */
    static void remember(PackageInfo info) {
        SigningInfo signing = info.signingInfo;
        if (signing != null) OWN.put(signing, Boolean.TRUE);
    }

    /** In place of {@link SigningInfo#hasMultipleSigners()}. */
    public static boolean hasMultipleSignersOf(SigningInfo info) {
        return !answered(info) && info.hasMultipleSigners();
    }

    /** In place of {@link SigningInfo#getApkContentsSigners()}. */
    public static Signature[] apkContentsSignersOf(SigningInfo info) {
        return answered(info) ? StoreIdentity.signatures() : info.getApkContentsSigners();
    }

    /** In place of {@link SigningInfo#getSigningCertificateHistory()}. */
    public static Signature[] signingCertificateHistoryOf(SigningInfo info) {
        return answered(info) ? StoreIdentity.signatures() : info.getSigningCertificateHistory();
    }

    private static boolean answered(@Nullable SigningInfo info) {
        if (info == null || !OWN.containsKey(info)) return false;
        StoreIdentity.answered(StoreIdentity.SIGNING_CERTIFICATE_READ);
        if (!logged) {
            logged = true;
            Logger.printInfo(() -> "Store identity: the store build's certificate answered a signing certificate read");
        }
        return true;
    }
}
