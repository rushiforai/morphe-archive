package app.ra1nify.f4t.extension.twitter;

import android.content.Context;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Disk cache of the last converted timeline models.
 *
 * The host timeline only constructs a fresh Success after its network fetch lands,
 * which leaves the Harpy surface empty on cold starts. Rendering the previous
 * session's models instantly (then replacing them on capture) matches the stock
 * app's cached-first behavior.
 */
final class TweetCache {

    private static final String FILE_PREFIX = "harpy-timeline-cache-";
    private static final String FILE_SUFFIX = ".txt";

    private static final Object CACHE_LOCK = new Object();
    private static final java.util.concurrent.ExecutorService SAVE_POOL =
            java.util.concurrent.Executors.newSingleThreadExecutor(
                    new java.util.concurrent.ThreadFactory() {
                        @Override
                        public Thread newThread(Runnable r) {
                            Thread t = new Thread(r, "f4t-tweet-cache");
                            t.setDaemon(true);
                            return t;
                        }
                    });
    private static long clearGeneration;
    private static List<TweetModel> memoModels;
    private static String memoFile;
    private static long memoModified = -1L;
    private static long memoLength = -1L;

    private TweetCache() {
    }

    private static String fileName(Context context) {
        return FILE_PREFIX + HarpyAccount.activeScopeKey(context) + FILE_SUFFIX;
    }

    static void clear(Context context) {
        synchronized (CACHE_LOCK) {
            clearGeneration++;
            memoModels = null;
            memoFile = null;
            memoModified = -1L;
            memoLength = -1L;
            if (context == null) return;
            String scoped = fileName(context);
            try {
                new File(context.getFilesDir(), scoped).delete();
                new File(context.getFilesDir(), scoped + ".tmp").delete();
            } catch (Throwable ignored) {
            }
        }
    }

    static long cacheBytes(Context context) {
        if (context == null) return 0L;
        long total = 0L;
        synchronized (CACHE_LOCK) {
            String scoped = fileName(context);
            try {
                File main = new File(context.getFilesDir(), scoped);
                if (main.isFile()) total += Math.max(0L, main.length());
                File tmp = new File(context.getFilesDir(), scoped + ".tmp");
                if (tmp.isFile()) total += Math.max(0L, tmp.length());
            } catch (Throwable ignored) {
            }
        }
        return total;
    }

    static void save(Context context, List<TweetModel> models) {
        if (context == null || models == null) return;
        final Context app = context.getApplicationContext() != null
                ? context.getApplicationContext() : context;
        final List<TweetModel> snapshot = new ArrayList<>(models);
        final String scoped;
        final long generation;
        synchronized (CACHE_LOCK) {
            scoped = fileName(app);
            generation = clearGeneration;
        }
        SAVE_POOL.execute(new Runnable() {
            @Override
            public void run() {
                writeSnapshot(app, scoped, snapshot, generation);
            }
        });
    }

    private static void writeSnapshot(Context context, String scoped,
                                      List<TweetModel> models, long generation) {
        if (context == null || scoped == null || models == null) return;
        try {
            StringBuilder out = new StringBuilder();
            for (TweetModel model : models) {
                appendModel(out, model, false);
                if (model.poll != null && !model.poll.choices.isEmpty()) {
                    appendPoll(out, model.poll);
                }
                if (model.quoted != null) {
                    appendModel(out, model.quoted, true);
                    if (model.quoted.poll != null && !model.quoted.poll.choices.isEmpty()) {
                        appendPoll(out, model.quoted.poll);
                    }
                }
            }
            byte[] bytes = out.toString().getBytes(StandardCharsets.UTF_8);
            synchronized (CACHE_LOCK) {
                if (generation != clearGeneration) return;
                File file = new File(context.getFilesDir(), scoped);
                File tmp = new File(context.getFilesDir(), scoped + ".tmp");
                try (FileOutputStream stream = new FileOutputStream(tmp)) {
                    stream.write(bytes);
                }
                if (!tmp.renameTo(file)) {
                    try (FileOutputStream stream = new FileOutputStream(file)) {
                        stream.write(bytes);
                    }
                    tmp.delete();
                }
                if (scoped.equals(memoFile)) {
                    memoModels = null;
                    memoFile = null;
                    memoModified = -1L;
                    memoLength = -1L;
                }
            }
        } catch (Throwable ignored) {
        }
    }

    static List<TweetModel> load(Context context) {
        ArrayList<TweetModel> models = new ArrayList<>();
        if (context == null) return models;
        synchronized (CACHE_LOCK) {
            try {
                String scoped = fileName(context);
                File file = new File(context.getFilesDir(), scoped);
                if (!file.isFile()) return models;
                long modified = file.lastModified();
                long length = file.length();
                if (memoModels != null
                        && scoped.equals(memoFile)
                        && memoModified == modified
                        && memoLength == length) {
                    return new ArrayList<>(memoModels);
                }
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
                    TweetModel lastRoot = null;
                    TweetModel lastTarget = null;
                    String line;
                    while ((line = reader.readLine()) != null) {
                        if (line.isEmpty()) continue;
                        if (line.startsWith("P\t")) {
                            if (lastTarget != null) lastTarget.poll = parsePoll(line.substring(2));
                            continue;
                        }
                        boolean quoted = line.startsWith("Q\t");
                        TweetModel model = parseModel(quoted ? line.substring(2) : line);
                        if (model == null) continue;
                        if (quoted) {
                            if (lastRoot != null) {
                                lastRoot.quoted = model;
                                lastTarget = model;
                            }
                        } else {
                            models.add(model);
                            lastRoot = model;
                            lastTarget = model;
                        }
                    }
                }
                memoModels = new ArrayList<>(models);
                memoFile = scoped;
                memoModified = modified;
                memoLength = length;
            } catch (Throwable ignored) {
            }
            return new ArrayList<>(models);
        }
    }

    private static void appendModel(StringBuilder out, TweetModel model, boolean quoted) {
        if (quoted) out.append("Q\t");
        out.append(enc(model.entryId)).append('\t')
                .append(enc(model.text)).append('\t')
                .append(model.tweetId).append('\t')
                .append(model.createdAtMs).append('\t')
                .append(enc(model.authorName)).append('\t')
                .append(enc(model.authorHandle)).append('\t')
                .append(enc(model.avatarUrl)).append('\t');
        for (int i = 0; i < model.mediaUrls.size(); i++) {
            if (i > 0) out.append(',');
            out.append(enc(model.mediaUrls.get(i)));
        }
        out.append('\t')
                .append(enc(model.translatedText)).append('\t')
                .append(model.replyCount).append('\t')
                .append(model.retweetCount).append('\t')
                .append(model.likeCount).append('\t')
                .append(model.viewCount).append('\t')
                .append(model.promoted ? 1 : 0).append('\t')
                .append(model.liked ? 1 : 0).append('\t')
                .append(model.authorVerified ? 1 : 0).append('\t')
                .append(model.authorProtected ? 1 : 0).append('\t')
                .append(model.sensitive ? 1 : 0).append('\t')
                .append(model.followingCount).append('\t')
                .append(model.followersCount).append('\t')
                .append(enc(model.authorBannerUrl)).append('\t')
                .append(enc(model.authorDescription)).append('\t')
                .append(model.retweeted ? 1 : 0).append('\t')
                .append(model.bookmarked ? 1 : 0).append('\t')
                .append(enc(model.articleRestId)).append('\t')
                .append(enc(model.articleTitle)).append('\t')
                .append(enc(model.articlePreviewText)).append('\t')
                .append(enc(model.articleCoverUrl))
                .append('\n');
    }

    private static void appendPoll(StringBuilder out, TweetModel.Poll poll) {
        out.append("P\t")
                .append(poll.selectedIndex).append('\t')
                .append(poll.ended ? 1 : 0).append('\t')
                .append(poll.endTimeMs);
        for (TweetModel.PollChoice c : poll.choices) {
            out.append('\t').append(enc(c.label)).append(':').append(c.votes);
        }
        out.append('\n');
    }

    private static TweetModel.Poll parsePoll(String line) {
        String[] parts = line.split("\t", -1);
        if (parts.length < 5) return null;
        try {
            TweetModel.Poll poll = new TweetModel.Poll();
            poll.selectedIndex = Integer.parseInt(parts[0]);
            poll.ended = "1".equals(parts[1]);
            poll.endTimeMs = Long.parseLong(parts[2]);
            for (int i = 3; i < parts.length; i++) {
                int sep = parts[i].lastIndexOf(':');
                if (sep <= 0) continue;
                String label = dec(parts[i].substring(0, sep));
                long votes = Long.parseLong(parts[i].substring(sep + 1));
                if (!label.isEmpty()) poll.choices.add(new TweetModel.PollChoice(label, votes));
            }
            return poll.choices.size() >= 2 ? poll : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static TweetModel parseModel(String line) {
        String[] parts = line.split("\t", -1);
        if (parts.length < 15) return null;
        try {
            TweetModel model = new TweetModel();
            model.entryId = dec(parts[0]);
            model.text = dec(parts[1]);
            model.tweetId = Long.parseLong(parts[2]);
            model.createdAtMs = Long.parseLong(parts[3]);
            model.authorName = dec(parts[4]);
            model.authorHandle = dec(parts[5]);
            model.avatarUrl = dec(parts[6]);
            if (!parts[7].isEmpty()) {
                for (String url : parts[7].split(",", -1)) {
                    model.mediaUrls.add(dec(url));
                }
            }
            model.translatedText = dec(parts[8]);
            model.replyCount = Long.parseLong(parts[9]);
            model.retweetCount = Long.parseLong(parts[10]);
            model.likeCount = Long.parseLong(parts[11]);
            model.viewCount = Long.parseLong(parts[12]);
            model.promoted = "1".equals(parts[13]);
            model.liked = "1".equals(parts[14]);
            if (parts.length > 15) model.authorVerified = "1".equals(parts[15]);
            if (parts.length > 16) model.authorProtected = "1".equals(parts[16]);
            if (parts.length > 17) model.sensitive = "1".equals(parts[17]);
            if (parts.length > 18) {
                try {
                    model.followingCount = Long.parseLong(parts[18]);
                } catch (Throwable ignored) {
                }
            }
            if (parts.length > 19) {
                try {
                    model.followersCount = Long.parseLong(parts[19]);
                } catch (Throwable ignored) {
                }
            }
            if (parts.length > 20) model.authorBannerUrl = dec(parts[20]);
            if (parts.length > 21) model.authorDescription = dec(parts[21]);
            if (parts.length > 22) model.retweeted = "1".equals(parts[22]);
            if (parts.length > 23) model.bookmarked = "1".equals(parts[23]);
            if (parts.length > 24) model.articleRestId = dec(parts[24]);
            if (parts.length > 25) model.articleTitle = dec(parts[25]);
            if (parts.length > 26) model.articlePreviewText = dec(parts[26]);
            if (parts.length > 27) model.articleCoverUrl = dec(parts[27]);
            return model;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String enc(String value) {
        try {
            return URLEncoder.encode(value != null ? value : "", "UTF-8");
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static String dec(String value) {
        try {
            return URLDecoder.decode(value, "UTF-8");
        } catch (Throwable ignored) {
            return value;
        }
    }
}
