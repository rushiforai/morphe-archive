package android.app.job;

import android.content.Context;

public abstract class JobService {
    private volatile Context appContext;
    public volatile Boolean lastFinishedNeedsReschedule = null;

    public void attachTestContext(Context ctx) {
        this.appContext = ctx;
    }

    public Context getApplicationContext() {
        return appContext;
    }

    public final void jobFinished(JobParameters params, boolean wantsReschedule) {
        this.lastFinishedNeedsReschedule = wantsReschedule;
    }

    public abstract boolean onStartJob(JobParameters params);
    public abstract boolean onStopJob(JobParameters params);
}
