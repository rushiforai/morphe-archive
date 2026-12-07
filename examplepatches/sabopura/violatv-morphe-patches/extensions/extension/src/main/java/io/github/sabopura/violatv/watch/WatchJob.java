package io.github.sabopura.violatv.watch;

import android.app.job.JobParameters;
import android.app.job.JobService;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

import io.github.sabopura.violatv.core.Guard;

/**
 * The job Android runs for the favorite channels (the manifest declares it, bound only by the system). Android starts
 * the app's process for it when needed, so Twitch's Application and ViolaTV's start run first and the settings are
 * read. The work goes to Watch's worker; the job ends when it is done. When Android stops it early (the network
 * went, the charger came out, or the phone dozes), the work stops before its next ask and keeps nothing, and the job
 * is asked to try again.
 */
public final class WatchJob extends JobService {
    /** Each running job's mark that Android stopped it, by its number. */
    final Map<Integer, AtomicBoolean> stops = new ConcurrentHashMap<>();

    @Override
    public boolean onStartJob(JobParameters params) {
        try {
            int id = params.getJobId();
            AtomicBoolean stopped = new AtomicBoolean();
            stops.put(id, stopped);
            Watch.worker.execute(() -> {
                try {
                    if (id == Watch.MORNING_JOB) Watch.morning(getApplicationContext(), stopped::get);
                    else Watch.look(getApplicationContext(), stopped::get);
                } catch (Throwable error) {
                    Guard.failed(Watch.FEATURE, error);
                } finally {
                    stops.remove(id, stopped);
                    done(params);
                }
            });
            return true;
        } catch (Throwable error) {
            Guard.failed(Watch.FEATURE, error);
            return false;
        }
    }

    void done(JobParameters params) {
        try {
            jobFinished(params, false);
        } catch (Throwable error) {
            Guard.failed(Watch.FEATURE, error);
        }
    }

    @Override
    public boolean onStopJob(JobParameters params) {
        try {
            AtomicBoolean stopped = stops.get(params.getJobId());
            if (stopped != null) stopped.set(true);
        } catch (Throwable error) {
            Guard.failed(Watch.FEATURE, error);
        }
        return true;
    }
}
