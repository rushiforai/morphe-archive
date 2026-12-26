@file:JvmName("LegacyReceivers")

package app.antigravitypatch

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class LegacyPushReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        forwardLegacy(this, context, intent, push = true)
    }
}

class LegacyPhenotypeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        forwardLegacy(this, context, intent, push = false)
    }
}

// Android が PendingResult を渡すのはマニフェストで受信した側だけ。
// 委譲先の onReceive 内の受信状態の操作だけをそのインスタンスに戻す。
private class Delivery(val delegate: BroadcastReceiver, val owner: BroadcastReceiver)
private val delivery = ThreadLocal<Delivery>()

private fun owner(receiver: BroadcastReceiver): BroadcastReceiver {
    val current = delivery.get() ?: return receiver
    return if (receiver === current.delegate) current.owner else receiver
}

fun goAsync(receiver: BroadcastReceiver): BroadcastReceiver.PendingResult? = owner(receiver).goAsync()
fun isOrderedBroadcast(receiver: BroadcastReceiver): Boolean = owner(receiver).isOrderedBroadcast
fun setResultCode(receiver: BroadcastReceiver, code: Int) = owner(receiver).setResultCode(code)

private fun forwardLegacy(owner: BroadcastReceiver, context: Context, intent: Intent, push: Boolean) {
    try {
        initialize(context)
        if (!isLegacyMicrog()) return
        val name = if (push) pushReceiverClass() else phenotypeReceiverClass()
        val receiver = Class.forName(name).asSubclass(BroadcastReceiver::class.java).getConstructor().newInstance()
        val previous = delivery.get()
        delivery.set(Delivery(receiver, owner))
        try {
            receiver.onReceive(context, intent)
        } finally {
            if (previous == null) delivery.remove() else delivery.set(previous)
        }
    } catch (_: Exception) {
        // 委譲できない場合も、通知やアカウントの情報をログに残さない。
    } catch (_: LinkageError) {
        // 本体側の依存クラスを読み込めない場合も無視する。
    }
}
