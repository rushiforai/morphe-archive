@file:JvmName("RuntimeBoot")

package app.antigravitypatch

import android.os.Process
import android.util.Log
import java.lang.reflect.Field
import java.lang.reflect.Modifier
import java.util.concurrent.Executor

/** 設定の取得後、本体のエンジンに初期化を予約して画面の構築を続ける。 */
fun startAsync(runtimeBridge: Any?, config: Any?, startBlock: Any?, continuation: Any?): Any? {
    if (runtimeBridge == null || config == null) return original(runtimeBridge, startBlock, continuation)
    try {
        val bridge = runtimeBridge.javaClass
        val scheduler = instanceField(bridge, schedulerField()).get(runtimeBridge) ?: throw NullPointerException()
        val executor = instanceField(scheduler.javaClass, executorField()).get(scheduler) as? Executor
            ?: throw IllegalStateException()
        val start = bridge.getMethod(startMethod(), config.javaClass)
        val currentConfig = instanceField(bridge, configField())
        val state = instanceField(bridge, stateField())
        val idle = singleton(idleClass(), idleField())
        val unit = singleton(unitClass(), unitField())
        if (Modifier.isStatic(start.modifiers) || start.returnType !== Void.TYPE ||
            currentConfig.type !== config.javaClass || !state.type.isInstance(idle)
        ) {
            throw IllegalStateException()
        }

        // 後続の要求や終了処理が追い越さないよう、戻る前に同じキューへ直接投入する。
        executor.execute(Runnable {
            val priority = boostPriority()
            try {
                // 本体の起動ブロックと同じ判定をエンジンスレッド上で行う。
                if (currentConfig.get(runtimeBridge) == null && state.get(runtimeBridge) === idle) {
                    start.invoke(runtimeBridge, config)
                }
            } catch (_: Throwable) {
                // 例外のメッセージや引数には個人情報が含まれ得る。
                Log.e("AntigravityPatch", "ランタイムの初期化に失敗しました。")
            } finally {
                if (priority != null) setPriority(priority)
            }
        })
        return unit
    } catch (_: ReflectiveOperationException) {
        return original(runtimeBridge, startBlock, continuation)
    } catch (_: RuntimeException) {
        return original(runtimeBridge, startBlock, continuation)
    } catch (_: LinkageError) {
        return original(runtimeBridge, startBlock, continuation)
    }
}

private fun boostPriority(): Int? {
    return try {
        val priority = Process.getThreadPriority(Process.myTid())
        setPriority(Process.THREAD_PRIORITY_URGENT_DISPLAY)
        priority
    } catch (_: RuntimeException) {
        // 元の優先度が分からない場合は変更しない。
        null
    }
}

private fun setPriority(priority: Int) {
    try {
        Process.setThreadPriority(priority)
    } catch (_: RuntimeException) {
        // 優先度を変更できなくてもエンジンの処理は続ける。
    }
}

private fun instanceField(type: Class<*>, name: String): Field {
    val field = type.getField(name)
    if (Modifier.isStatic(field.modifiers)) throw NoSuchFieldException(name)
    return field
}

private fun singleton(name: String, fieldName: String): Any {
    val type = Class.forName(name)
    val field = type.getField(fieldName)
    if (!Modifier.isStatic(field.modifiers) || field.type !== type) throw NoSuchFieldException(name)
    return field.get(null) ?: throw NullPointerException()
}

/** 元の継続と中断を表す戻り値をそのまま保つ。 */
private fun original(runtimeBridge: Any?, startBlock: Any?, continuation: Any?): Any? {
    try {
        val bridge = runtimeBridge ?: throw NullPointerException()
        val call = bridge.javaClass.getMethod(
            runMethod(), Class.forName(functionClass()), Class.forName(continuationClass())
        )
        return call.invoke(bridge, startBlock, continuation)
    } catch (failure: Throwable) {
        throw RuntimeException("ランタイムの起動処理を呼び出せませんでした。", failure)
    }
}
