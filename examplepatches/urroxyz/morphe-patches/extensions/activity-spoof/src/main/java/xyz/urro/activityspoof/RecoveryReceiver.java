package xyz.urro.activityspoof;
import android.content.*;
/** Reached only from this app: an immutable recovery PendingIntent, or a handover from its other processes. */
public final class RecoveryReceiver extends BroadcastReceiver {
 public void onReceive(Context c,Intent intent){ReceiverRuntime.init(c);
  if(intent.hasExtra("requested")||intent.hasExtra("removed")){boolean remove=intent.hasExtra("removed");ReceiverRuntime.handover(intent.getBundleExtra(remove?"removed":"requested"),remove);}
  else ReceiverRuntime.restore(intent.getBundleExtra("subscription"));
 }
}
