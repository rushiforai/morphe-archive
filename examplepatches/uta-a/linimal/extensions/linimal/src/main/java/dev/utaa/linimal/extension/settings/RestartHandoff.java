package dev.utaa.linimal.extension.settings;

/** 再起動の中継条件。遅れて届いた古い依頼ではプロセスを終了しません。 */
public final class RestartHandoff {
    private static final String LINE_PACKAGE = "jp.naver.line.android";
    static final String PROCESS = LINE_PACKAGE + ":linimal_restart";
    static final int READY = 1;
    static final int FAILED = 2;
    static final long TIMEOUT_MS = 8_000L;

    private RestartHandoff() {
    }

    /** 中継画面の終了時に LINE のバックグラウンド処理がアイコンを再判定しないようにします。 */
    public static String applicationClass(String original) {
        try {
            return applicationClass(original, android.app.Application.getProcessName());
        } catch (Throwable ignored) {
            return original;
        }
    }

    static String applicationClass(String original, String process) {
        return PROCESS.equals(process) && (LINE_PACKAGE + ".LineApplication").equals(original)
                ? "android.app.Application" : original;
    }

    static boolean isSourceTask(int sourceId, int taskId, String ownPackage, String basePackage) {
        return sourceId >= 0 && sourceId == taskId && ownPackage != null && ownPackage.equals(basePackage);
    }

    static int validatedReply(int message, int senderUid, int ownUid, long now, long deadline) {
        if (senderUid != ownUid || now >= deadline) {
            return 0;
        }
        return message == READY || message == FAILED ? message : 0;
    }
}
