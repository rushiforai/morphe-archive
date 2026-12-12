package android.app.job;

import android.content.ComponentName;

public final class JobInfo {
    public static final int NETWORK_TYPE_ANY = 1;

    public final int id;
    public final ComponentName service;
    public final int networkType;
    public final long minLatencyMillis;
    public final long maxExecutionDelayMillis;

    private JobInfo(Builder b) {
        this.id = b.id;
        this.service = b.service;
        this.networkType = b.networkType;
        this.minLatencyMillis = b.minLatencyMillis;
        this.maxExecutionDelayMillis = b.maxExecutionDelayMillis;
    }

    public int getId() { return id; }
    public ComponentName getService() { return service; }
    public int getNetworkType() { return networkType; }
    public long getMinLatencyMillis() { return minLatencyMillis; }
    public long getMaxExecutionDelayMillis() { return maxExecutionDelayMillis; }

    public static final class Builder {
        final int id;
        final ComponentName service;
        int networkType;
        long minLatencyMillis;
        long maxExecutionDelayMillis;

        public Builder(int jobId, ComponentName jobService) {
            this.id = jobId;
            this.service = jobService;
        }

        public Builder setRequiredNetworkType(int networkType) {
            this.networkType = networkType;
            return this;
        }

        public Builder setMinimumLatency(long minLatencyMillis) {
            this.minLatencyMillis = minLatencyMillis;
            return this;
        }

        public Builder setOverrideDeadline(long maxExecutionDelayMillis) {
            this.maxExecutionDelayMillis = maxExecutionDelayMillis;
            return this;
        }

        public JobInfo build() {
            return new JobInfo(this);
        }
    }
}
