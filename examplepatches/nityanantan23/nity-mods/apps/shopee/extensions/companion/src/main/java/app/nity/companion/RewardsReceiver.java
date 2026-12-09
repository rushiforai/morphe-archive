package app.nity.companion;
import android.content.*;
public class RewardsReceiver extends BroadcastReceiver {
 @Override public void onReceive(Context c,Intent i){try{if(Intent.ACTION_BOOT_COMPLETED.equals(i.getAction())||Intent.ACTION_TIME_CHANGED.equals(i.getAction())||Intent.ACTION_TIMEZONE_CHANGED.equals(i.getAction())||Intent.ACTION_MY_PACKAGE_REPLACED.equals(i.getAction()))RewardsActivity.schedule(c);else RewardsActivity.notifyReminder(c);}catch(Exception ignored){}}
}
