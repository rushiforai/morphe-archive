package dev.jason.gboardpatches.extension.lanftp.android;

import android.content.ContentResolver;
import android.content.Context;
import android.net.Uri;

import java.util.Objects;

final class LanFtpRuntimeEventPublisher {
    private final ContentResolver resolver;
    private final Uri statusUri;
    private final Uri progressUri;

    LanFtpRuntimeEventPublisher(Context context) {
        Context safe = Objects.requireNonNull(context, "context");
        resolver = safe.getContentResolver();
        statusUri = LanFtpStatusProvider.contentUri(safe);
        progressUri = LanFtpStatusProvider.progressUri(safe);
    }

    void publish(LanFtpRuntimeStatus snapshot, boolean progress) {
        if (LanFtpRuntimeRegistry.publish(snapshot)) notifyChanged(progress ? progressUri : statusUri);
    }

    void reset() {
        if (LanFtpRuntimeRegistry.reset()) notifyChanged(statusUri);
    }

    private void notifyChanged(Uri uri) {
        try { resolver.notifyChange(uri, null); } catch (Throwable ignored) {}
    }
}
