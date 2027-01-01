package app.prism.integration.twitter.api;

import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.ComponentName;
import android.content.Context;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.PersistableBundle;
import android.widget.Toast;
import app.prism.integration.twitter.PrismSaveConfirmation;
import app.prism.integration.twitter.api.PrismPostCapture.Outcome;
import java.io.IOException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import okhttp3.Call;

/** Android owns delivery timing and retries. The outbox owns each Prism operation and its payload. */
public final class PrismCaptureJob extends JobService {
    private static final int JOB_ID_BASE = 0x50524900;
    private static final long RETRY_BACKOFF_MS = 15_000;
    private static final String OPERATION = "prismOperation";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Executor ENQUEUE = new ThreadPoolExecutor(0, 1, 30, TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(32));
    private static final ExecutorService DELIVERY = Executors.newFixedThreadPool(2);
    private static final Executor CANCELLATION = Executors.newSingleThreadExecutor();

    // JobService callbacks and completion dispatch run on the main thread.
    private final Map<Integer, Delivery> running = new HashMap<>();

    public static void enqueue(Context context, String postId, String screenName, String displayName) {
        submit(context, postId, () -> PrismPostCapture.prepare(postId, screenName, displayName,
                PrismTitlePreferences.load(context)), false, null);
    }

    public static void enqueueEdited(Context context, String postId, String screenName, String title,
            PrismConnectionClient.Tag tag) {
        if (!PrismCaptureRequest.validTitle(title)) {
            feedback(context, Outcome.INVALID_TITLE);
            return;
        }
        submit(context, postId, () -> PrismPostCapture.prepareEdited(postId, screenName, title,
                tag == null ? null : tag.id()), true, tag);
    }

    private static void submit(Context context, String postId, Supplier<PrismCaptureRequest> request, boolean edited,
            PrismConnectionClient.Tag tag) {
        try {
            ENQUEUE.execute(() -> persist(context, postId, request.get(), edited, tag));
        } catch (RejectedExecutionException busy) {
            feedback(context, Outcome.BUSY);
        }
    }

    public static void clearPending(Context context) throws IOException {
        PrismSavedPosts.clear();
        MAIN.post(() -> {
            PrismSavedPosts.refreshStates();
            PrismSaveConfirmation.dismiss();
        });
        try {
            outbox(context).clear(new AndroidJobs(context));
        } catch (IllegalStateException | IllegalArgumentException | SecurityException error) {
            throw new IOException("Could not clear pending Prism saves.", error);
        }
    }

    private static void persist(Context context, String postId, PrismCaptureRequest request, boolean edited,
            PrismConnectionClient.Tag tag) {
        if (request == null) {
            feedback(context, Outcome.POST_UNAVAILABLE);
            return;
        }

        PrismConnection connection;
        try {
            connection = new PrismConnectionStore(context).load();
        } catch (IOException error) {
            feedback(context, Outcome.CONNECTION_UNREADABLE);
            return;
        }
        if (connection == null) {
            feedback(context, Outcome.NOT_PAIRED);
            return;
        }
        if (tag != null && !tag.belongsTo(connection)) {
            feedback(context, Outcome.TAG_CONNECTION_CHANGED);
            return;
        }

        try {
            var queued = outbox(context).enqueue(postId, connection, request, new AndroidJobs(context));
            if (queued == PrismCaptureOutbox.Queued.UNAVAILABLE) {
                feedback(context, Outcome.BUSY);
            } else if (edited && queued == PrismCaptureOutbox.Queued.ALREADY_PENDING) {
                feedback(context, Outcome.ALREADY_PENDING);
            }
        } catch (IOException | IllegalStateException | IllegalArgumentException | SecurityException error) {
            feedback(context, Outcome.QUEUE_UNAVAILABLE);
        }
    }

    @Override
    public boolean onStartJob(JobParameters parameters) {
        int slot = parameters.getJobId() - JOB_ID_BASE;
        UUID operation = operationId(parameters.getExtras());
        if (!PrismCaptureOutbox.validSlot(slot) || operation == null) return false;

        Delivery delivery = new Delivery(parameters, operation);
        Delivery previous = running.put(parameters.getJobId(), delivery);
        if (previous != null) previous.stop();
        delivery.future = DELIVERY.submit(() -> deliver(delivery, slot));
        return true;
    }

    @Override
    public boolean onStopJob(JobParameters parameters) {
        Delivery delivery = running.get(parameters.getJobId());
        if (delivery != null && delivery.operation.equals(operationId(parameters.getExtras()))) {
            running.remove(parameters.getJobId());
            delivery.stop();
        }
        return true;
    }

    private void deliver(Delivery delivery, int slot) {
        try {
            PrismCaptureOutbox queue = outbox(this);
            PrismCaptureOutbox.Entry entry = queue.load(slot, delivery.operation);
            if (entry == null) {
                finish(delivery, false, null, null);
                return;
            }

            long generation = PrismSavedPosts.generation();
            Outcome outcome;
            try {
                PrismConnection connection = new PrismConnectionStore(this).load();
                outcome = entry.belongsTo(connection)
                        ? PrismPostCapture.send(connection, entry.request, delivery::track)
                        : null;
            } catch (IOException error) {
                outcome = Outcome.CONNECTION_UNREADABLE;
            }
            if (delivery.stopped) return;

            var completion = queue.complete(entry, outcome != null && outcome.canRetry());
            Outcome terminal = completion == PrismCaptureOutbox.Completion.FINISHED ? outcome : null;
            Runnable confirmation = terminal == Outcome.SAVED || terminal == Outcome.ALREADY_SAVED ? () -> {
                if (PrismSavedPosts.confirm(entry.postId, generation)) {
                    PrismSaveConfirmation.show(terminal == Outcome.ALREADY_SAVED);
                }
            } : null;
            finish(delivery, completion == PrismCaptureOutbox.Completion.RETRY, terminal, confirmation);
        } catch (IOException error) {
            finish(delivery, false, Outcome.QUEUE_UNAVAILABLE, null);
        }
    }

    private void finish(Delivery delivery, boolean retry, Outcome outcome, Runnable confirmation) {
        MAIN.post(() -> {
            if (!running.remove(delivery.parameters.getJobId(), delivery)) return;
            jobFinished(delivery.parameters, retry);
            if (confirmation != null) confirmation.run();
            else if (outcome != null) feedback(this, outcome);
        });
    }

    private static PrismCaptureOutbox outbox(Context context) throws IOException {
        return new PrismCaptureOutbox(PrismConnectionStore.storageDirectory(context).resolve("outbox"));
    }

    private static void feedback(Context context, Outcome outcome) {
        MAIN.post(() -> {
            String name = "prism_capture_" + outcome.name().toLowerCase(Locale.ROOT);
            var resources = context.getResources();
            String packageName = context.getPackageName();
            if (outcome == Outcome.NOT_PAIRED && resources.getIdentifier("prism_settings_title", "string", packageName) != 0) {
                name = "prism_capture_pair_in_settings";
            }
            int message = resources.getIdentifier(name, "string", packageName);
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
        });
    }

    private static UUID operationId(PersistableBundle extras) {
        String operation = extras.getString(OPERATION);
        try {
            return operation == null ? null : UUID.fromString(operation);
        } catch (IllegalArgumentException invalid) {
            return null;
        }
    }

    private static final class Delivery {
        final JobParameters parameters;
        final UUID operation;
        volatile boolean stopped;
        private volatile Call call;
        Future<?> future;

        Delivery(JobParameters parameters, UUID operation) {
            this.parameters = parameters;
            this.operation = operation;
        }

        void track(Call current) {
            call = current;
            if (stopped) current.cancel();
        }

        void stop() {
            stopped = true;
            Call current = call;
            if (current != null) CANCELLATION.execute(current::cancel);
            future.cancel(true);
        }
    }

    private static final class AndroidJobs implements PrismCaptureOutbox.Jobs {
        private final JobScheduler scheduler;
        private final ComponentName service;

        AndroidJobs(Context context) {
            JobScheduler appJobs = context.getSystemService(JobScheduler.class);
            scheduler = Build.VERSION.SDK_INT >= 34 ? appJobs.forNamespace("app.prism.integration.twitter") : appJobs;
            service = new ComponentName(context, PrismCaptureJob.class);
        }

        @Override
        public UUID operationAt(int slot) {
            JobInfo job = scheduler.getPendingJob(JOB_ID_BASE + slot);
            return job != null && job.getService().equals(service) ? operationId(job.getExtras()) : null;
        }

        @Override
        public boolean occupied(int slot) {
            return scheduler.getPendingJob(JOB_ID_BASE + slot) != null;
        }

        @Override
        public boolean schedule(int slot, UUID operation) {
            if (occupied(slot)) return false;
            var extras = new PersistableBundle();
            extras.putString(OPERATION, operation.toString());
            var job = new JobInfo.Builder(JOB_ID_BASE + slot, service)
                    .setExtras(extras)
                    .setPersisted(true)
                    .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                    .setBackoffCriteria(RETRY_BACKOFF_MS, JobInfo.BACKOFF_POLICY_EXPONENTIAL)
                    .build();
            return scheduler.schedule(job) == JobScheduler.RESULT_SUCCESS;
        }

        @Override
        public void cancel(int slot, UUID operation) {
            if (operation.equals(operationAt(slot))) scheduler.cancel(JOB_ID_BASE + slot);
        }
    }
}
