package app.flip.emergency;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * Trampoline receiver for Answer, Decline, and Mark-as-Read actions on relayed notifications.
 */
public class StockVoiceRelayActionReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null) return;
        String action = intent.getAction();
        if (StockVoiceRelay.ACTION_ANSWER.equals(action)) {
            long token = intent.getLongExtra(StockVoiceRelay.EXTRA_CALL_TOKEN, 0L);
            boolean isTest = intent.getBooleanExtra(StockVoiceRelay.EXTRA_IS_TEST, false);
            StockVoiceRelay.handleRelayAnswer(context, token, isTest);
        } else if (StockVoiceRelay.ACTION_DECLINE.equals(action)) {
            long token = intent.getLongExtra(StockVoiceRelay.EXTRA_CALL_TOKEN, 0L);
            boolean isTest = intent.getBooleanExtra(StockVoiceRelay.EXTRA_IS_TEST, false);
            StockVoiceRelay.handleRelayDecline(context, token, isTest);
        } else if (StockVoiceRelay.ACTION_MARK_READ.equals(action)) {
            String stockKey = intent.getStringExtra(StockVoiceRelay.EXTRA_STOCK_KEY);
            StockVoiceRelay.handleRelayMarkRead(context, stockKey);
        }
    }
}
