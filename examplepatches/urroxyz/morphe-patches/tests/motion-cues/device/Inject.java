package xyz.urro.motioncues;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/** Test builds only: sends the app a reading in Play services' format. Never released. */
public final class Inject extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        byte[] activity = object(ints(1 | 4 << 16, intent.getIntExtra("type", 0), 2 | 4 << 16, intent.getIntExtra("confidence", 100)));
        byte[] list = join(ints(1, activity.length), activity);
        byte[] time = ByteBuffer.allocate(12).order(ByteOrder.LITTLE_ENDIAN).putInt(3 | 8 << 16)
            .putLong(SystemClock.elapsedRealtime() - intent.getIntExtra("age", 0) * 1000L).array();
        context.sendBroadcast(new Intent(context, SampleReceiver.class).putExtra(
            "com.google.android.location.internal.EXTRA_ACTIVITY_RESULT",
            object(join(join(ints(1 | 0xffff0000, list.length), list), time))));
    }
    private static byte[] object(byte[] fields) { return join(ints(0xffff4f45, fields.length), fields); }
    private static byte[] ints(int... values) {
        ByteBuffer out = ByteBuffer.allocate(values.length * 4).order(ByteOrder.LITTLE_ENDIAN);
        for (int value : values) out.putInt(value);
        return out.array();
    }
    private static byte[] join(byte[] a, byte[] b) {
        byte[] out = java.util.Arrays.copyOf(a, a.length + b.length);
        System.arraycopy(b, 0, out, a.length, b.length);
        return out;
    }
}
