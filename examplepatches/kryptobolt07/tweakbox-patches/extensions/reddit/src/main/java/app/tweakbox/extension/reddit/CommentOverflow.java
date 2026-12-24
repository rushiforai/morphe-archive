package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.DetailedComments.*;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;

final class CommentOverflow {
    private CommentOverflow() {}

    static void showOverflowSheet(CommentCardModel model, Runnable openThread, Runnable openCommunity) {
        if (model == null) return;
        Activity activity = currentActivity();
        if (activity == null) return;

        final boolean currentlySaved = isSaved(model);
        final boolean canSave = canSave(model);
        final boolean hasSubreddit = model.subreddit != null && !model.subreddit.isEmpty();
        final String permalink = CommentMarkdown.permalinkUrl(model.permalink, model.postId, model.commentId);
        final String plainBody = CommentMarkdown.parse(model.bodyMarkdown, false).text;

        List<String> labels = new ArrayList<>();
        List<Integer> icons = new ArrayList<>();
        List<Runnable> actions = new ArrayList<>();

        if (canSave) {
            labels.add(RecoveryInterceptor.label(currentlySaved ? "comment_unsave" : "comment_save"));
            icons.add(safeIcon(activity, currentlySaved ? "icon_save_fill" : "icon_save"));
            actions.add(() -> toggleSaveComment(model, !currentlySaved));
        }
        labels.add(RecoveryInterceptor.label("comment_share"));
        icons.add(safeIcon(activity, "icon_share"));
        actions.add(() -> shareComment(model));

        if (!plainBody.isEmpty()) {
            labels.add(RecoveryInterceptor.label("comment_copy_text"));
            icons.add(safeIcon(activity, "icon_clipboard"));
            actions.add(() -> copyToClipboard(activity, "Comment", plainBody));
        }

        labels.add(RecoveryInterceptor.label("comment_copy_link"));
        icons.add(safeIcon(activity, "icon_link"));
        actions.add(() -> copyToClipboard(activity, "Link", permalink));

        labels.add(RecoveryInterceptor.label("comment_open_thread"));
        icons.add(safeIcon(activity, "icon_comment"));
        actions.add(() -> {
            if (openThread != null) openThread.run();
        });

        if (hasSubreddit) {
            labels.add(ArchiveModel.prefixed(model.subreddit));
            icons.add(safeIcon(activity, ArchiveModel.profileOwner(model.subreddit) == null ? "icon_community" : "icon_user"));
            actions.add(() -> {
                if (openCommunity != null) openCommunity.run();
            });
        }

        labels.add(RecoveryInterceptor.label("comment_open_browser"));
        icons.add(safeIcon(activity, "icon_external"));
        actions.add(() -> {
            try {
                activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(permalink)));
            } catch (RuntimeException ignored) {
                copyToClipboard(activity, "Link", permalink);
            }
        });

        int[] iconArr = new int[icons.size()];
        for (int i = 0; i < icons.size(); i++) iconArr[i] = icons.get(i);
        ChoiceSheet.showActions(activity, null, labels.toArray(new CharSequence[0]), iconArr, which -> {
            if (which >= 0 && which < actions.size()) actions.get(which).run();
        });
    }

    private static int safeIcon(Context context, String name) {
        try {
            return ChatSearchUi.icon(context, name);
        } catch (RuntimeException ignored) {
            return 0;
        }
    }

    private static void copyToClipboard(Context context, String label, String value) {
        if (context == null || value == null || value.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard == null) return;
        clipboard.setPrimaryClip(ClipData.newPlainText(label, value));
        Toast.makeText(context, RecoveryInterceptor.label("comment_copied"), Toast.LENGTH_SHORT).show();
    }
}
