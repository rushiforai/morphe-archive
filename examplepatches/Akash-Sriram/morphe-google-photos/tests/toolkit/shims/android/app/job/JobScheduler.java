package android.app.job;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class JobScheduler {
    public static final int RESULT_FAILURE = 0;
    public static final int RESULT_SUCCESS = 1;

    public final Map<Integer, JobInfo> scheduled = new ConcurrentHashMap<>();
    public volatile int scheduleResult = RESULT_SUCCESS;

    public int schedule(JobInfo job) {
        if (scheduleResult == RESULT_SUCCESS && job != null) {
            scheduled.put(job.getId(), job);
        }
        return scheduleResult;
    }

    public void cancel(int jobId) {
        scheduled.remove(jobId);
    }
}
