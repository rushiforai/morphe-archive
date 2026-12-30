package app.template.extension.zalo.call;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.provider.DocumentsContract;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;

/** Which conversation each saved recording belongs to: one private preference per recording, keyed by its uri. */
final class RecordingIndex {
    private RecordingIndex() { }

    private static final String TAG = "RecordingIndex";
    private static final String PREFS = "nezumi_call_recordings";

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** Never throws: the recording itself is already saved. */
    static void add(Context context, RecordingSaver.Job job, RecordingSaver.Saved saved, boolean video, long durationMs) {
        if (job.account == null || job.chatUid == null || saved.uri == null) {
            NezumiLog.w(Patch.CALL_RECORDING, TAG, "account or conversation unknown, recording not listed");
            return;
        }
        try {
            // The provider may have changed the name, for example to "name (1).m4a".
            String stored = RecordingFolder.displayName(context, saved.uri);
            CallRecording recording = new CallRecording(saved.uri.toString(), stored != null ? stored : saved.name,
                job.account, job.chatUid, job.callId, video, job.outgoing, job.startedAt, job.when, durationMs);
            if (!prefs(context).edit().putString(recording.uri, recording.encode()).commit()) {
                NezumiLog.w(Patch.CALL_RECORDING, TAG, "could not write the recording list");
            }
            CallBubble.recordingsChanged();
        } catch (RuntimeException failure) {
            NezumiLog.e(Patch.CALL_RECORDING, TAG, "listing the recording failed", failure);
        }
    }

    static void remove(Context context, Uri uri) {
        prefs(context).edit().remove(uri.toString()).apply();
        CallBubble.recordingsChanged();
    }

    /**
     * The conversation's recordings whose file is still there, newest first. Asks the file's provider about
     * each one, so not for the main thread.
     */
    static List<CallRecording> available(Context context, String account, String uid) {
        List<CallRecording> found = listed(context, account, uid);
        found.removeIf(recording -> !exists(context, recording));
        return found;
    }

    /** Asks the file's provider, so not for the main thread. */
    static boolean exists(Context context, CallRecording recording) {
        // The name is compared as well: after a reset of the media database an id can stand for another file.
        return recording.name.equals(RecordingFolder.displayName(context, Uri.parse(recording.uri)));
    }

    /** Like {@link #available} but without looking for the files. */
    static List<CallRecording> listed(Context context, String account, String uid) {
        return select(prefs(context).getAll(), account, uid);
    }

    static List<CallRecording> select(Map<String, ?> stored, String account, String uid) {
        List<CallRecording> found = new ArrayList<>();
        for (Map.Entry<String, ?> entry : stored.entrySet()) {
            CallRecording recording = CallRecording.decode(entry.getKey(), entry.getValue());
            if (recording != null && recording.account.equals(account) && recording.uid.equals(uid)) found.add(recording);
        }
        found.sort((left, right) -> Long.compare(right.startedAt, left.startedAt));
        return found;
    }

    /** Whether a listed recording is in the folder {@code tree}, whose access grant is then still needed. */
    static boolean uses(Context context, Uri tree) {
        String folder = DocumentsContract.getTreeDocumentId(tree);
        for (String key : prefs(context).getAll().keySet()) {
            Uri uri = Uri.parse(key);
            if (DocumentsContract.isTreeUri(uri) && tree.getAuthority().equals(uri.getAuthority())
                && folder.equals(DocumentsContract.getTreeDocumentId(uri))) return true;
        }
        return false;
    }
}
