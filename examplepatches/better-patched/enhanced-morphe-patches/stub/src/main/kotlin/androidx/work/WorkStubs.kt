package androidx.work

import android.content.Context

interface Operation

open class WorkRequest

class OneTimeWorkRequest : WorkRequest() {
    companion object {
        @JvmStatic
        fun from(workerClass: Class<*>): OneTimeWorkRequest = OneTimeWorkRequest()
    }
}

abstract class WorkManager {
    abstract fun enqueue(workRequest: WorkRequest): Operation

    companion object {
        @JvmStatic
        fun getInstance(context: Context): WorkManager {
            throw UnsupportedOperationException("Stub")
        }
    }
}
