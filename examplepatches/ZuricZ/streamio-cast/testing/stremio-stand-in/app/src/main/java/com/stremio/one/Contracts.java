package com.stremio.one;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;

import androidx.activity.result.contract.ActivityResultContract;

/**
 * Like Stremio's R8-merged contract class (defpackage/e7 in 2.7.0): one class, a switch on the kind.
 * Kind 2 is the external player.
 */
final class Contracts extends ActivityResultContract<Object, Object> {
    final int kind;

    Contracts(int kind) {
        this.kind = kind;
    }

    @Override
    public Intent createIntent(Context context, Object input) {
        switch (kind) {
            case 0:
                return new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("*/*");
            case 1:
                return new Intent(Intent.ACTION_SEND).putExtra(Intent.EXTRA_TEXT, String.valueOf(input));
            case 2: {
                Playback playback = (Playback) input;
                Uri uri = playback.uri;
                if ("youtube.com".equals(uri.getHost())) {
                    return new Intent(Intent.ACTION_VIEW, uri);
                }
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.putExtra("return_result", true);
                intent.putExtra("startfrom", (int) playback.position);
                intent.putExtra("position", (int) playback.position);
                intent.setDataAndType(uri, "video/*");
                return intent;
            }
            default:
                throw new IllegalStateException();
        }
    }

    @Override
    public Object parseResult(int resultCode, Intent intent) {
        if (kind == 2 && intent != null) {
            return intent.getIntExtra("position", -1);
        }
        return resultCode;
    }

    /** Stremio's i12 { Uri a; long b }. */
    static final class Playback {
        final Uri uri;
        final long position;

        Playback(Uri uri, long position) {
            this.uri = uri;
            this.position = position;
        }
    }
}
