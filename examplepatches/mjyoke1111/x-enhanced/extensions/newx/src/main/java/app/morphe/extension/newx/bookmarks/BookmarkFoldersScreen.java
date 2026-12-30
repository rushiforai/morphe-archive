package app.morphe.extension.newx.bookmarks;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Build;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.format.DateUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.DoNotInline;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.morphe.extension.crimera.settings.SettingsUi;
import app.morphe.extension.crimera.sheet.IconView;
import app.morphe.extension.crimera.sheet.ListItem;
import app.morphe.extension.crimera.ui.ButtonView;
import app.morphe.extension.crimera.ui.DialogView;
import app.morphe.extension.crimera.ui.TrayView;
import app.morphe.extension.newx.misc.ShareUrlResolver;
import app.morphe.extension.newx.misc.UpdateFont;
import app.morphe.extension.newx.settings.NewXLogger;
import app.morphe.extension.newx.settings.NewXSettingsActivity;
import app.morphe.extension.newx.ui.PopupMenuView;
import app.morphe.extension.newx.ui.PostPreviewCard;
import app.morphe.extension.newx.ui.Theme;
import app.morphe.extension.newx.utils.NewXUtils;
import app.morphe.extension.shared.Utils;

/**
 * Full-screen manager for browsing, searching, organizing, and backing up client-side bookmark
 * folders. Styled with NewX's UI primitives ({@link Theme}, {@link ListItem}, {@link IconView},
 * {@link ButtonView}, {@link DialogView}, {@link SettingsUi}) to match Piko Settings.
 */
final class BookmarkFoldersScreen {
    private static final int ROUTE_FOLDERS = 0;
    private static final int ROUTE_ALL_SAVED = 1;
    private static final int ROUTE_FOLDER = 2;

    private static volatile WeakReference<Dialog> activeDialog = new WeakReference<>(null);
    private static final ExecutorService BACKUP_IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "piko-bookmark-backup-io");
        thread.setDaemon(true);
        return thread;
    });

    static final class SavedViewState {
        final int routeKind;
        @Nullable final String activeFolderId;
        final String query;
        final int scrollY;
        final int listPosition;
        final int listOffset;

        SavedViewState(int routeKind, @Nullable String activeFolderId, @Nullable String query, int scrollY) {
            this(routeKind, activeFolderId, query, scrollY, 0, 0);
        }

        SavedViewState(
                int routeKind,
                @Nullable String activeFolderId,
                @Nullable String query,
                int scrollY,
                int listPosition,
                int listOffset
        ) {
            this.routeKind = routeKind;
            this.activeFolderId = activeFolderId;
            this.query = query != null ? query : "";
            this.scrollY = Math.max(0, scrollY);
            this.listPosition = Math.max(0, listPosition);
            this.listOffset = listOffset;
        }
    }

    private final Activity activity;
    private final Theme.SettingsSnapshot themeSettings;
    private final Dialog dialog;
    private final LinearLayout toolbarSlot;
    private final LinearLayout searchSlot;
    private final ScrollView scrollView;
    private final LinearLayout bodyContainer;
    private final ListView postListView;
    private final PostCardAdapter postCardAdapter;

    private int routeKind = ROUTE_FOLDERS;
    @Nullable private String activeFolderId;
    private String query = "";
    private boolean reorderMode = false;
    @Nullable private ReorderListContainer activeReorderContainer;
    @Nullable private PopupMenuView activePopupMenu;
    @Nullable private Object api33BackCallback;

    private BookmarkFoldersScreen(Activity activity, @Nullable SavedViewState restoredState) {
        this.activity = activity;
        this.themeSettings = Theme.snapshot();
        if (restoredState != null) {
            this.routeKind = restoredState.routeKind;
            this.activeFolderId = restoredState.activeFolderId;
            this.query = restoredState.query;
        }
        this.dialog = new Dialog(activity, android.R.style.Theme_DeviceDefault_NoActionBar) {
            @Override
            public void onBackPressed() {
                handleBack();
            }

            @Override
            public void dismiss() {
                dismissActivePopup();
                stopActiveDrag();
                unregisterApi33BackCallback();
                if (activeDialog.get() == this) {
                    activeDialog = new WeakReference<>(null);
                }
                super.dismiss();
            }
        };

        LinearLayout root = verticalLayout();
        root.setBackgroundColor(themeSettings.surface(activity));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Api30EdgeHelper.applySystemBarInsets(root);
        }

        toolbarSlot = verticalLayout();
        addMatchWrap(root, toolbarSlot);

        searchSlot = verticalLayout();
        int searchPadH = dp(16f);
        int searchPadV = dp(8f);
        searchSlot.setPadding(searchPadH, searchPadV, searchPadH, searchPadV);
        addMatchWrap(root, searchSlot);

        bodyContainer = verticalLayout();
        bodyContainer.setPadding(0, dp(4f), 0, dp(32f));

        scrollView = new ScrollView(activity);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.addView(bodyContainer, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        postCardAdapter = new PostCardAdapter();
        postListView = new ListView(activity);
        postListView.setDivider(new ColorDrawable(themeSettings.dividerColor(activity)));
        postListView.setDividerHeight(Math.max(1, dp(0.75f)));
        postListView.setClipToPadding(false);
        postListView.setPadding(0, dp(4f), 0, dp(32f));
        postListView.setVerticalScrollBarEnabled(false);
        postListView.setAdapter(postCardAdapter);
        postListView.setVisibility(View.GONE);

        FrameLayout contentSlot = new FrameLayout(activity);
        contentSlot.addView(scrollView, matchFrameParams());
        contentSlot.addView(postListView, matchFrameParams());
        root.addView(contentSlot, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
        ));

        render();

        Window window = dialog.getWindow();
        if (window != null) {
            configureSystemBars(window);
        }
        dialog.setContentView(root);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            api33BackCallback = Api33BackHelper.register(dialog, this::handleBack);
        }
        Dialog previous = activeDialog.get();
        if (previous != null && previous.isShowing()) {
            try {
                previous.dismiss();
            } catch (Throwable ignored) {
            }
        }
        activeDialog = new WeakReference<>(dialog);
        dialog.show();
        if (window != null) {
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
            window.getDecorView().setPadding(0, 0, 0, 0);
            configureSystemBars(window);
        }
        if (restoredState != null) {
            if (postListView.getVisibility() == View.VISIBLE && restoredState.listPosition > 0) {
                int targetPos = restoredState.listPosition;
                int targetOffset = restoredState.listOffset;
                postListView.post(() -> postListView.setSelectionFromTop(targetPos, targetOffset));
            } else if (restoredState.scrollY > 0) {
                int targetScrollY = restoredState.scrollY;
                scrollView.post(() -> scrollView.scrollTo(0, targetScrollY));
            }
        }
    }

    static void show(Activity activity) {
        show(activity, null);
    }

    static void show(Activity activity, @Nullable SavedViewState restoredState) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        new BookmarkFoldersScreen(activity, restoredState);
    }

    private void handleBack() {
        if (reorderMode) {
            reorderMode = false;
            render();
            return;
        }
        if (routeKind == ROUTE_FOLDERS) {
            dialog.dismiss();
        } else {
            openRoute(ROUTE_FOLDERS, null);
        }
    }

    private void openRoute(int route, @Nullable String folderId) {
        routeKind = route;
        activeFolderId = folderId;
        query = "";
        render();
    }

    @Nullable
    private BookmarkFolderStore.BookmarkFolder resolveActiveFolderOrResetHome() {
        BookmarkFolderStore.BookmarkFolder folder = activeFolderId == null
                ? null
                : BookmarkFolderStore.shared().folder(activity, activeFolderId);
        if (folder == null) {
            routeKind = ROUTE_FOLDERS;
            activeFolderId = null;
            render();
        }
        return folder;
    }

    private void stopActiveDrag() {
        if (activeReorderContainer != null) {
            activeReorderContainer.cancelDrag();
            activeReorderContainer = null;
        }
    }

    private void dismissActivePopup() {
        if (activePopupMenu != null) {
            activePopupMenu.dismiss();
            activePopupMenu = null;
        }
    }

    private void showPopup(PopupMenuView popup, View anchor) {
        dismissActivePopup();
        activePopupMenu = popup;
        popup.show(anchor);
    }

    private void unregisterApi33BackCallback() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && api33BackCallback != null) {
            Api33BackHelper.unregister(dialog, api33BackCallback);
            api33BackCallback = null;
        }
    }

    private void render() {
        dismissActivePopup();
        stopActiveDrag();
        toolbarSlot.removeAllViews();
        searchSlot.removeAllViews();

        if (routeKind == ROUTE_FOLDERS) {
            List<BookmarkFolderStore.BookmarkFolder> allFolders = BookmarkFolderStore.shared().folders(activity);
            if (reorderMode && allFolders.size() < 2) {
                reorderMode = false;
            }
            if (reorderMode) {
                LinearLayout bar = buildToolbar(BookmarkFolderSheet.str("piko_newx_bookmark_folders_reorder"));
                toolbarAction(bar, IconView.IconType.CHECK, "piko_newx_bookmark_folders_done", ignored -> {
                    reorderMode = false;
                    render();
                });
                finishHeader(bar, null);
            } else {
                LinearLayout bar = buildToolbar(BookmarkFolderSheet.str("piko_newx_bookmark_folders_title"));
                if (allFolders.size() >= 2) {
                    toolbarAction(bar, IconView.IconType.SORT, "piko_newx_bookmark_folders_sort_reorder", this::showSortAndReorderPopup);
                }
                toolbarAction(bar, IconView.IconType.FOLDER_PLUS, "piko_newx_bookmark_folders_new_folder",
                        ignored -> BookmarkFolderSheet.showCreateFolderDialog(activity, folder -> render()));
                toolbarAction(bar, IconView.IconType.UPLOAD, "piko_newx_bookmark_folders_backup", this::showBackupPopup);
                finishHeader(bar, "piko_newx_bookmark_folders_search_hint");
            }
        } else if (routeKind == ROUTE_ALL_SAVED) {
            reorderMode = false;
            finishHeader(
                    buildToolbar(BookmarkFolderSheet.str("piko_newx_bookmark_folders_all_saved")),
                    "piko_newx_bookmark_folders_search_posts_hint"
            );
        } else {
            reorderMode = false;
            BookmarkFolderStore.BookmarkFolder folder = resolveActiveFolderOrResetHome();
            if (folder == null) return;
            LinearLayout bar = buildToolbar(folder.getName());
            toolbarAction(bar, IconView.IconType.PENCIL, "piko_newx_bookmark_folders_rename_folder",
                    ignored -> showRenameFolderDialog(folder));
            toolbarAction(bar, IconView.IconType.TRASH, "piko_newx_bookmark_folders_delete",
                    ignored -> showDeleteFolderDialog(folder));
            finishHeader(bar, "piko_newx_bookmark_folders_search_posts_hint");
        }

        renderBody();
    }

    private void toolbarAction(
            LinearLayout bar,
            IconView.IconType iconType,
            String descKey,
            View.OnClickListener listener
    ) {
        bar.addView(buildToolbarIconButton(iconType, BookmarkFolderSheet.str(descKey), listener));
    }

    private void finishHeader(LinearLayout bar, @Nullable String searchHintKey) {
        toolbarSlot.addView(bar);
        toolbarSlot.addView(SettingsUi.divider(activity));
        if (searchHintKey != null) {
            searchSlot.setVisibility(View.VISIBLE);
            searchSlot.addView(buildSearchField(BookmarkFolderSheet.str(searchHintKey)));
        } else {
            searchSlot.setVisibility(View.GONE);
        }
    }

    private void renderBody() {
        stopActiveDrag();
        bodyContainer.removeAllViews();
        postListView.setVisibility(View.GONE);
        scrollView.setVisibility(View.VISIBLE);
        postCardAdapter.submit(Collections.emptyList(), null, false, Collections.emptyMap());
        String filter = query.trim().toLowerCase(Locale.ROOT);

        if (routeKind == ROUTE_FOLDERS) {
            if (reorderMode) {
                renderReorderFolders();
            } else {
                renderFoldersHome(filter);
            }
        } else if (routeKind == ROUTE_ALL_SAVED) {
            renderAllSaved(filter);
        } else {
            renderSingleFolder(filter);
        }
    }

    private void renderFoldersHome(String filter) {
        List<BookmarkFolderStore.BookmarkFolder> folders = BookmarkFolderStore.shared().folders(activity);
        int totalSaved = BookmarkFolderStore.shared().totalUniquePosts(activity);

        if (folders.isEmpty()) {
            addEmptyState(
                    BookmarkFolderSheet.str("piko_newx_bookmark_folders_empty_title"),
                    BookmarkFolderSheet.str("piko_newx_bookmark_folders_empty_hint"),
                    BookmarkFolderSheet.str("piko_newx_bookmark_folders_new_folder"),
                    () -> BookmarkFolderSheet.showCreateFolderDialog(activity, folder -> render())
            );
            return;
        }

        List<BookmarkFolderStore.BookmarkFolder> matchingFolders = new ArrayList<>();
        for (BookmarkFolderStore.BookmarkFolder folder : folders) {
            if (filter.isEmpty() || folder.getName().toLowerCase(Locale.ROOT).contains(filter)) {
                matchingFolders.add(folder);
            }
        }

        if (filter.isEmpty() && totalSaved > 0) {
            ListItem allRow = new ListItem(activity, themeSettings);
            allRow.setTitle(BookmarkFolderSheet.str("piko_newx_bookmark_folders_all_saved"));
            allRow.setSubtitle(BookmarkFolderSheet.postCountLabel(totalSaved));
            allRow.setLeadingIcon(
                    IconView.IconType.BOOKMARK,
                    themeSettings.onPrimaryContainer(activity),
                    themeSettings.primaryContainer(activity)
            );
            IconView chevron = new IconView(activity, IconView.IconType.CHEVRON_RIGHT, themeSettings.secondaryText(activity));
            int chevronSize = dp(20f);
            chevron.setLayoutParams(new ViewGroup.LayoutParams(chevronSize, chevronSize));
            allRow.setTrailingView(chevron);
            allRow.setOnClickListener(ignored -> openRoute(ROUTE_ALL_SAVED, null));
            addMatchWrap(bodyContainer, allRow);
            bodyContainer.addView(SettingsUi.divider(activity));
        }

        if (!matchingFolders.isEmpty()) {
            bodyContainer.addView(buildSectionHeader(BookmarkFolderSheet.str("piko_newx_bookmark_folders_section_folders")));
            for (int i = 0; i < matchingFolders.size(); i++) {
                BookmarkFolderStore.BookmarkFolder folder = matchingFolders.get(i);
                ListItem row = new ListItem(activity, themeSettings);
                row.setTitle(folder.getName());
                row.setSubtitle(BookmarkFolderSheet.postCountLabel(folder.getPostIds().size()));
                row.setLeadingIcon(
                        IconView.IconType.FOLDER,
                        themeSettings.primaryAccent(activity),
                        themeSettings.surfaceVariant(activity)
                );
                View moreButton = row.createTrailingIconButton(
                        IconView.IconType.MORE,
                        themeSettings.secondaryText(activity),
                        anchor -> showFolderMenuPopup(anchor, folder)
                );
                row.setOnClickListener(ignored -> openRoute(ROUTE_FOLDER, folder.getId()));
                row.setOnLongClickListener(ignored -> {
                    showFolderMenuPopup(moreButton, folder);
                    return true;
                });
                addMatchWrap(bodyContainer, row);
            }
        }

        if (!filter.isEmpty()) {
            List<BookmarkFolderStore.SavedPost> matchingPosts = new ArrayList<>();
            for (BookmarkFolderStore.SavedPost post : BookmarkFolderStore.shared().allSavedPosts(activity)) {
                if (post.matches(filter)) matchingPosts.add(post);
            }
            if (!matchingPosts.isEmpty()) {
                bodyContainer.addView(buildSectionHeader(BookmarkFolderSheet.str("piko_newx_bookmark_folders_section_posts")));
                addPostCards(matchingPosts, null, true);
            }
            if (matchingFolders.isEmpty() && matchingPosts.isEmpty()) {
                addEmptyState(
                        BookmarkFolderSheet.str("piko_newx_bookmark_folders_no_matches_title"),
                        BookmarkFolderSheet.str("piko_newx_bookmark_folders_no_matches_hint"),
                        null,
                        null
                );
            }
        }
    }

    private void renderReorderFolders() {
        List<BookmarkFolderStore.BookmarkFolder> folders = BookmarkFolderStore.shared().folders(activity);
        if (folders.size() < 2) {
            reorderMode = false;
            render();
            return;
        }

        bodyContainer.addView(buildSectionHeader(BookmarkFolderSheet.str("piko_newx_bookmark_folders_reorder_hint")));

        List<String> orderedIds = new ArrayList<>(folders.size());
        for (BookmarkFolderStore.BookmarkFolder folder : folders) {
            orderedIds.add(folder.getId());
        }

        ReorderListContainer listContainer = new ReorderListContainer(
                activity,
                orderedIds,
                () -> BookmarkFolderStore.shared().reorderFolders(activity, orderedIds)
        );
        activeReorderContainer = listContainer;
        addMatchWrap(bodyContainer, listContainer);

        for (int i = 0; i < folders.size(); i++) {
            BookmarkFolderStore.BookmarkFolder folder = folders.get(i);
            LinearLayout itemWrapper = verticalLayout();

            ListItem row = new ListItem(activity, themeSettings);
            row.setTitle(folder.getName());
            row.setSubtitle(BookmarkFolderSheet.postCountLabel(folder.getPostIds().size()));
            row.setBareLeadingIcon(IconView.IconType.DRAG_HANDLE, themeSettings.secondaryText(activity));
            row.setClickable(false);
            row.setFocusable(false);

            LinearLayout controls = horizontalLayout(Gravity.CENTER_VERTICAL);

            View upButton = buildSmallIconButton(
                    IconView.IconType.CHEVRON_UP,
                    BookmarkFolderSheet.str("piko_newx_bookmark_folders_move_up"),
                    ignored -> listContainer.moveItemBy(itemWrapper, -1)
            );
            View downButton = buildSmallIconButton(
                    IconView.IconType.CHEVRON_DOWN,
                    BookmarkFolderSheet.str("piko_newx_bookmark_folders_move_down"),
                    ignored -> listContainer.moveItemBy(itemWrapper, 1)
            );
            controls.addView(upButton);
            controls.addView(downButton);
            row.setTrailingView(controls);

            addMatchWrap(itemWrapper, row);
            itemWrapper.setTag(new ReorderRowViews(row.getLeadingView(), upButton, downButton));
            addMatchWrap(listContainer, itemWrapper);
        }

        listContainer.refreshRowControls();
    }

    private void renderAllSaved(String filter) {
        renderPostListRoute(
                BookmarkFolderStore.shared().allSavedPosts(activity),
                filter,
                null,
                true,
                "piko_newx_bookmark_folders_empty_hint"
        );
    }

    private void renderSingleFolder(String filter) {
        BookmarkFolderStore.BookmarkFolder folder = resolveActiveFolderOrResetHome();
        if (folder == null) return;
        renderPostListRoute(
                BookmarkFolderStore.shared().postsInFolder(activity, folder.getId()),
                filter,
                folder.getId(),
                false,
                "piko_newx_bookmark_folders_empty_folder_hint"
        );
    }

    private void renderPostListRoute(
            List<BookmarkFolderStore.SavedPost> posts,
            String filter,
            @Nullable String folderId,
            boolean showFolderTags,
            String emptyHintKey
    ) {
        List<BookmarkFolderStore.SavedPost> shown = filterPosts(posts, filter);
        if (shown.isEmpty()) {
            addEmptyState(
                    BookmarkFolderSheet.str(filter.isEmpty()
                            ? "piko_newx_bookmark_folders_empty_folder_title"
                            : "piko_newx_bookmark_folders_no_matches_title"),
                    BookmarkFolderSheet.str(filter.isEmpty()
                            ? emptyHintKey
                            : "piko_newx_bookmark_folders_no_matches_hint"),
                    null,
                    null
            );
            return;
        }
        showPostList(shown, folderId, showFolderTags);
    }

    private void showPostList(
            List<BookmarkFolderStore.SavedPost> posts,
            @Nullable String folderId,
            boolean showFolderTags
    ) {
        Map<String, List<String>> folderTagsByPost = Collections.emptyMap();
        if (showFolderTags) {
            folderTagsByPost = buildFolderTagIndex();
        }
        scrollView.setVisibility(View.GONE);
        postListView.setVisibility(View.VISIBLE);
        postCardAdapter.submit(posts, folderId, showFolderTags, folderTagsByPost);
    }

    private Map<String, List<String>> buildFolderTagIndex() {
        List<BookmarkFolderStore.BookmarkFolder> allFolders = BookmarkFolderStore.shared().folders(activity);
        Map<String, List<String>> index = new HashMap<>();
        for (BookmarkFolderStore.BookmarkFolder folder : allFolders) {
            String folderName = folder.getName();
            for (String postId : folder.getPostIds()) {
                List<String> names = index.get(postId);
                if (names == null) {
                    names = new ArrayList<>(2);
                    index.put(postId, names);
                }
                names.add(folderName);
            }
        }
        return index;
    }

    private void addPostCards(
            List<BookmarkFolderStore.SavedPost> posts,
            @Nullable String folderId,
            boolean showFolderTags
    ) {
        Map<String, List<String>> folderTagsByPost = showFolderTags ? buildFolderTagIndex() : Collections.emptyMap();
        for (int i = 0; i < posts.size(); i++) {
            PostPreviewCard card = new PostPreviewCard(activity, themeSettings);
            bindPostCard(card, posts.get(i), folderId, showFolderTags, folderTagsByPost);
            addMatchWrap(bodyContainer, card);
            if (i < posts.size() - 1) {
                bodyContainer.addView(SettingsUi.divider(activity));
            }
        }
    }

    private void bindPostCard(
            PostPreviewCard card,
            BookmarkFolderStore.SavedPost post,
            @Nullable String folderId,
            boolean showFolderTags,
            Map<String, List<String>> folderTagsByPost
    ) {
        card.setMoreContentDescription(BookmarkFolderSheet.str("piko_newx_bookmark_folders_post_actions"));
        card.setOnClickListener(ignored -> openPostInX(post));
        card.setOnMediaClickListener(index -> openMediaInX(post, index));
        card.setOnMoreClickListener(anchor -> showPostActionsPopup(anchor, post, folderId));
        card.setOnLongClickListener(ignored -> {
            showPostActionsPopup(card.getMoreButton(), post, folderId);
            return true;
        });

        Long timestamp = post.getPostedAtMillis();
        if (timestamp == null && post.getSavedAtMillis() > 0L) {
            timestamp = post.getSavedAtMillis();
        }
        String compactTime = timestamp != null ? formatCompactTime(timestamp) : null;

        card.setAuthor(
                post.getAuthorName(),
                post.getAuthorUsername(),
                post.getAuthorAvatarUrl(),
                compactTime,
                BookmarkFolderSheet.format("piko_newx_bookmark_folders_post_fallback", post.getId())
        );

        List<BookmarkFolderStore.MediaItem> storedMedia = post.getMedia();
        boolean hasMedia = !storedMedia.isEmpty();
        String fallbackUrl = "https://x.com/i/status/" + post.getId();
        String bodyText = collapseWhitespaceTrimmed(post.getText());
        card.setBody(bodyText, fallbackUrl, hasMedia);

        if (hasMedia) {
            List<PostPreviewCard.MediaPreview> previews = new ArrayList<>(storedMedia.size());
            for (BookmarkFolderStore.MediaItem item : storedMedia) {
                previews.add(new PostPreviewCard.MediaPreview(item.getUrl(), item.isVideo(), item.isGif()));
            }
            card.setMedia(previews);
        } else {
            card.setMedia(null);
        }

        if (showFolderTags) {
            List<String> names = folderTagsByPost.get(post.getId());
            card.setFolderTags(names != null && !names.isEmpty() ? names : null);
        } else {
            card.setFolderTags(null);
        }
    }

    private final class PostCardAdapter extends BaseAdapter {
        private List<BookmarkFolderStore.SavedPost> items = Collections.emptyList();
        @Nullable private String folderId;
        private boolean showFolderTags;
        private Map<String, List<String>> folderTagsByPost = Collections.emptyMap();

        void submit(
                List<BookmarkFolderStore.SavedPost> newItems,
                @Nullable String newFolderId,
                boolean newShowFolderTags,
                Map<String, List<String>> newFolderTagsByPost
        ) {
            this.items = newItems;
            this.folderId = newFolderId;
            this.showFolderTags = newShowFolderTags;
            this.folderTagsByPost = newFolderTagsByPost;
            notifyDataSetChanged();
        }

        @Override
        public int getCount() {
            return items.size();
        }

        @Override
        public BookmarkFolderStore.SavedPost getItem(int position) {
            return items.get(position);
        }

        @Override
        public long getItemId(int position) {
            return items.get(position).getId().hashCode();
        }

        @Override
        public View getView(int position, @Nullable View convertView, ViewGroup parent) {
            PostPreviewCard card = convertView instanceof PostPreviewCard
                    ? (PostPreviewCard) convertView
                    : new PostPreviewCard(activity, themeSettings);
            bindPostCard(card, items.get(position), folderId, showFolderTags, folderTagsByPost);
            return card;
        }
    }

    private String formatCompactTime(long timestampMillis) {
        long diffSeconds = Math.max(0L, (System.currentTimeMillis() - timestampMillis) / 1000L);
        if (diffSeconds < 60L) return Math.max(1L, diffSeconds) + "s";
        long minutes = diffSeconds / 60L;
        if (minutes < 60L) return minutes + "m";
        long hours = minutes / 60L;
        if (hours < 24L) return hours + "h";
        long days = hours / 24L;
        if (days < 7L) return days + "d";
        return DateUtils.formatDateTime(
                activity,
                timestampMillis,
                DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_ABBREV_MONTH
        );
    }

    private void addEmptyState(
            String title,
            String subtitle,
            @Nullable String actionLabel,
            @Nullable Runnable onAction
    ) {
        LinearLayout card = verticalLayout();
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setBackground(roundedRect(themeSettings.surfaceContainerHigh(activity), 16f));
        int padH = dp(24f);
        int padV = dp(32f);
        card.setPadding(padH, padV, padH, padV);

        IconView icon = new IconView(activity, IconView.IconType.FOLDER, themeSettings.secondaryText(activity));
        card.addView(icon, new LinearLayout.LayoutParams(dp(32f), dp(32f)));

        addCenteredCardText(card, title, 17, themeSettings.primaryText(activity), true, 12f);
        addCenteredCardText(card, subtitle, 14, themeSettings.secondaryText(activity), false, 8f);

        if (actionLabel != null && onAction != null) {
            ButtonView actionButton = new ButtonView(activity, ButtonView.ButtonStyle.TONAL, actionLabel);
            actionButton.setOnClickListener(ignored -> onAction.run());
            LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            btnParams.topMargin = dp(16f);
            card.addView(actionButton, btnParams);
        }

        LinearLayout.LayoutParams cardParams = matchWrapParams();
        int marginH = dp(16f);
        cardParams.setMargins(marginH, dp(8f), marginH, 0);
        bodyContainer.addView(card, cardParams);
    }

    private void addCenteredCardText(
            LinearLayout card,
            String text,
            float sizeSp,
            int color,
            boolean bold,
            float topMarginDp
    ) {
        TextView view = styledText(text, sizeSp, color, bold);
        view.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams params = matchWrapParams();
        params.topMargin = dp(topMarginDp);
        card.addView(view, params);
    }

    private LinearLayout buildToolbar(String title) {
        LinearLayout bar = horizontalLayout(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(themeSettings.surfaceContainer(activity));
        bar.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(52f)
        ));

        bar.addView(buildToolbarIconButton(
                IconView.IconType.ARROW_BACK,
                "Back",
                ignored -> handleBack()
        ));

        TextView titleView = styledText(title, 20, themeSettings.primaryText(activity), true);
        titleView.setGravity(Gravity.CENTER_VERTICAL);
        titleView.setSingleLine(true);
        titleView.setEllipsize(TextUtils.TruncateAt.END);
        bar.addView(titleView, new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.MATCH_PARENT,
                1f
        ));

        return bar;
    }

    private View buildToolbarIconButton(
            IconView.IconType iconType,
            String contentDescription,
            View.OnClickListener listener
    ) {
        return buildIconButton(iconType, contentDescription, 48f, 22f, themeSettings.primaryText(activity), listener);
    }

    private View buildSmallIconButton(
            IconView.IconType iconType,
            String contentDescription,
            View.OnClickListener listener
    ) {
        return buildIconButton(iconType, contentDescription, 36f, 18f, themeSettings.secondaryText(activity), listener);
    }

    private View buildIconButton(
            IconView.IconType iconType,
            String contentDescription,
            float boxDp,
            float iconDp,
            int tintColor,
            View.OnClickListener listener
    ) {
        FrameLayout container = new FrameLayout(activity);
        container.setLayoutParams(new LinearLayout.LayoutParams(dp(boxDp), dp(boxDp)));
        GradientDrawable mask = new GradientDrawable();
        mask.setShape(GradientDrawable.OVAL);
        mask.setColor(Color.BLACK);
        container.setBackground(new RippleDrawable(
                ColorStateList.valueOf(themeSettings.rippleColor(activity)),
                null,
                mask
        ));
        container.setContentDescription(contentDescription);
        container.setClickable(true);
        container.setFocusable(true);
        container.setOnClickListener(listener);

        IconView icon = new IconView(activity, iconType, tintColor);
        FrameLayout.LayoutParams iconParams = new FrameLayout.LayoutParams(dp(iconDp), dp(iconDp));
        iconParams.gravity = Gravity.CENTER;
        container.addView(icon, iconParams);
        return container;
    }

    private View buildSearchField(String hint) {
        LinearLayout pill = horizontalLayout(Gravity.CENTER_VERTICAL | Gravity.START);
        pill.setPaddingRelative(dp(14f), 0, dp(6f), 0);
        pill.setBackground(roundedRect(themeSettings.surfaceContainerHigh(activity), 22f));
        pill.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(44f)
        ));

        IconView searchIcon = new IconView(activity, IconView.IconType.SEARCH, themeSettings.secondaryText(activity));
        LinearLayout.LayoutParams searchIconParams = new LinearLayout.LayoutParams(dp(20f), dp(20f));
        searchIconParams.setMarginEnd(dp(10f));
        pill.addView(searchIcon, searchIconParams);

        EditText input = new EditText(activity);
        input.setSingleLine(true);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        input.setTextColor(themeSettings.primaryText(activity));
        input.setHintTextColor(themeSettings.secondaryText(activity));
        input.setHint(hint);
        input.setTypeface(UpdateFont.customTypefaceOr(input.getTypeface()));
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        input.setBackgroundColor(Color.TRANSPARENT);
        input.setPadding(0, 0, 0, 0);
        input.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        if (!query.isEmpty()) {
            input.setText(query);
            input.setSelection(query.length());
        }
        input.setOnEditorActionListener((textView, actionId, event) -> {
            boolean enter = event != null
                    && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                    && event.getAction() == KeyEvent.ACTION_UP;
            if (actionId == EditorInfo.IME_ACTION_SEARCH
                    || actionId == EditorInfo.IME_ACTION_DONE
                    || enter) {
                hideKeyboard(input);
                input.clearFocus();
                return true;
            }
            return false;
        });
        pill.addView(input, new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.MATCH_PARENT,
                1f
        ));

        View clearButton = buildSmallIconButton(
                IconView.IconType.CLOSE,
                BookmarkFolderSheet.str("piko_newx_settings_search_clear"),
                ignored -> input.setText("")
        );
        clearButton.setVisibility(query.isEmpty() ? View.GONE : View.VISIBLE);
        pill.addView(clearButton);

        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                query = s.toString();
                clearButton.setVisibility(query.isEmpty() ? View.GONE : View.VISIBLE);
                renderBody();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        return pill;
    }

    private TextView buildSectionHeader(String title) {
        TextView header = styledText(title, 13, themeSettings.primaryAccent(activity), true);
        header.setPadding(dp(16f), dp(14f), dp(16f), dp(6f));
        return header;
    }

    private void showRenameFolderDialog(BookmarkFolderStore.BookmarkFolder folder) {
        EditText input = SettingsUi.textInput(
                activity,
                BookmarkFolderSheet.str("piko_newx_bookmark_folders_name_hint"),
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        );
        input.setSingleLine(true);
        input.setText(folder.getName());
        input.setSelection(folder.getName().length());

        showInputTray(
                "piko_newx_bookmark_folders_rename_folder",
                input,
                "piko_newx_bookmark_folders_save",
                tray -> {
                    String rawName = input.getText().toString();
                    if (BookmarkFolderStore.shared().renameFolder(activity, folder.getId(), rawName)) {
                        tray.dismiss();
                        render();
                    } else if (!rawName.trim().isEmpty()
                            && BookmarkFolderStore.shared().hasFolderNamed(activity, rawName, folder.getId())) {
                        toastStr("piko_newx_bookmark_folders_duplicate_name");
                    }
                }
        );
    }

    private void showInputTray(
            String titleKey,
            EditText input,
            String buttonKey,
            java.util.function.Consumer<TrayView> onSubmit
    ) {
        LinearLayout form = dialogForm();
        addMatchWrap(form, input);
        TrayView tray = new TrayView(activity)
                .setTitle(BookmarkFolderSheet.str(titleKey))
                .setBodyView(form);
        Window trayWindow = tray.getDialog().getWindow();
        if (trayWindow != null) {
            trayWindow.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        }
        ButtonView action = SettingsUi.sheetButton(activity, BookmarkFolderSheet.str(buttonKey));
        action.setOnClickListener(ignored -> onSubmit.accept(tray));
        tray.addButton(action).show();
    }

    private void showDeleteFolderDialog(BookmarkFolderStore.BookmarkFolder folder) {
        DialogView d = new DialogView(activity)
                .setTitle(BookmarkFolderSheet.format("piko_newx_bookmark_folders_delete_folder_title", folder.getName()))
                .setSubtitle(BookmarkFolderSheet.str("piko_newx_bookmark_folders_delete_folder_message"));
        d.getDialog().setCanceledOnTouchOutside(true);

        ButtonView cancel = SettingsUi.dialogButton(activity, BookmarkFolderSheet.str("piko_newx_settings_cancel"));
        cancel.setOnClickListener(ignored -> d.dismiss());

        ButtonView delete = SettingsUi.dialogButton(activity, BookmarkFolderSheet.str("piko_newx_bookmark_folders_delete"));
        delete.setTextColor(Theme.error(activity));
        delete.setOnClickListener(ignored -> {
            BookmarkFolderStore.shared().deleteFolder(activity, folder.getId());
            if (routeKind == ROUTE_FOLDER && folder.getId().equals(activeFolderId)) {
                routeKind = ROUTE_FOLDERS;
                activeFolderId = null;
                query = "";
            }
            d.dismiss();
            render();
        });
        d.addButton(cancel).addButton(delete).show();
    }

    private void showSortAndReorderPopup(View anchor) {
        PopupMenuView popup = new PopupMenuView(activity, themeSettings);
        popup.addItem(
                BookmarkFolderSheet.str("piko_newx_bookmark_folders_reorder"),
                null,
                IconView.IconType.DRAG_HANDLE,
                themeSettings.primaryAccent(activity),
                () -> {
                    query = "";
                    reorderMode = true;
                    render();
                }
        );
        popup.addDivider();
        addSortOption(popup, "piko_newx_bookmark_folders_sort_name_asc",
                BookmarkFolderStore.FolderSortOrder.NAME_ASC);
        addSortOption(popup, "piko_newx_bookmark_folders_sort_name_desc",
                BookmarkFolderStore.FolderSortOrder.NAME_DESC);
        addSortOption(popup, "piko_newx_bookmark_folders_sort_most_posts",
                BookmarkFolderStore.FolderSortOrder.MOST_POSTS);
        addSortOption(popup, "piko_newx_bookmark_folders_sort_newest",
                BookmarkFolderStore.FolderSortOrder.NEWEST_FIRST);
        addSortOption(popup, "piko_newx_bookmark_folders_sort_oldest",
                BookmarkFolderStore.FolderSortOrder.OLDEST_FIRST);
        showPopup(popup, anchor);
    }

    private void addSortOption(
            PopupMenuView popup,
            String labelKey,
            BookmarkFolderStore.FolderSortOrder order
    ) {
        addPopupAction(popup, labelKey, IconView.IconType.SORT, () -> {
            BookmarkFolderStore.shared().sortFolders(activity, order);
            renderBody();
        });
    }

    private void showFolderMenuPopup(View anchor, BookmarkFolderStore.BookmarkFolder folder) {
        PopupMenuView popup = new PopupMenuView(activity, themeSettings);

        List<BookmarkFolderStore.BookmarkFolder> allFolders = BookmarkFolderStore.shared().folders(activity);
        int folderIndex = -1;
        for (int i = 0; i < allFolders.size(); i++) {
            if (allFolders.get(i).getId().equals(folder.getId())) {
                folderIndex = i;
                break;
            }
        }
        if (allFolders.size() >= 2 && query.trim().isEmpty() && folderIndex >= 0) {
            if (folderIndex > 0) {
                addPopupAction(popup, "piko_newx_bookmark_folders_move_up", IconView.IconType.CHEVRON_UP, () -> {
                    BookmarkFolderStore.shared().moveFolderBy(activity, folder.getId(), -1);
                    renderBody();
                });
            }
            if (folderIndex < allFolders.size() - 1) {
                addPopupAction(popup, "piko_newx_bookmark_folders_move_down", IconView.IconType.CHEVRON_DOWN, () -> {
                    BookmarkFolderStore.shared().moveFolderBy(activity, folder.getId(), 1);
                    renderBody();
                });
            }
            addPopupAction(popup, "piko_newx_bookmark_folders_reorder", IconView.IconType.DRAG_HANDLE, () -> {
                reorderMode = true;
                render();
            });
            popup.addDivider();
        }

        addPopupAction(popup, "piko_newx_bookmark_folders_rename_folder", IconView.IconType.PENCIL,
                () -> showRenameFolderDialog(folder));
        popup.addDestructiveItem(
                BookmarkFolderSheet.str("piko_newx_bookmark_folders_delete"),
                IconView.IconType.TRASH,
                () -> showDeleteFolderDialog(folder)
        );
        showPopup(popup, anchor);
    }

    private void showBackupPopup(View anchor) {
        PopupMenuView popup = new PopupMenuView(activity, themeSettings);
        addPopupSummaryAction(popup, "piko_newx_bookmark_folders_export_file",
                "piko_newx_bookmark_folders_export_file_summary", IconView.IconType.UPLOAD, this::exportJsonToFile);
        addPopupSummaryAction(popup, "piko_newx_bookmark_folders_import_file",
                "piko_newx_bookmark_folders_import_file_summary", IconView.IconType.DOWNLOAD, this::importJsonFromFile);
        addPopupSummaryAction(popup, "piko_newx_bookmark_folders_export_markdown",
                "piko_newx_bookmark_folders_export_markdown_summary", IconView.IconType.UPLOAD, this::exportMarkdownToFile);
        popup.addDivider();
        addPopupSummaryAction(popup, "piko_newx_bookmark_folders_export",
                "piko_newx_bookmark_folders_export_summary", IconView.IconType.COPY_LINK, () -> copyToClipboard(
                        "X Enhanced bookmark folders",
                        BookmarkFolderStore.shared().exportJson(activity),
                        "piko_newx_bookmark_folders_exported"
                ));
        addPopupSummaryAction(popup, "piko_newx_bookmark_folders_import",
                "piko_newx_bookmark_folders_import_summary", IconView.IconType.DOWNLOAD, this::showImportDialog);
        showPopup(popup, anchor);
    }

    private void addPopupAction(PopupMenuView popup, String labelKey, IconView.IconType icon, Runnable action) {
        popup.addItem(BookmarkFolderSheet.str(labelKey), icon, action);
    }

    private void addPopupSummaryAction(
            PopupMenuView popup,
            String labelKey,
            String summaryKey,
            IconView.IconType icon,
            Runnable action
    ) {
        popup.addItem(BookmarkFolderSheet.str(labelKey), BookmarkFolderSheet.str(summaryKey), icon, null, action);
    }

    private void exportJsonToFile() {
        exportToFile("application/json", "piko_bookmarks.json", false);
    }

    private void exportMarkdownToFile() {
        exportToFile("text/markdown", "piko_bookmarks.md", true);
    }

    private void exportToFile(String mimeType, String filename, boolean markdown) {
        String unavailable = BookmarkFolderSheet.str("piko_newx_bookmark_folders_file_picker_unavailable");
        BookmarkSafBridgeFragment.launchCreateDocument(
                activity,
                mimeType,
                filename,
                unavailable,
                uri -> writeExportAsync(uri, markdown)
        );
    }

    private void writeExportAsync(Uri uri, boolean markdown) {
        Context appContext = activity.getApplicationContext();
        BACKUP_IO_EXECUTOR.execute(() -> {
            try {
                String content = markdown
                        ? BookmarkFolderStore.shared().exportMarkdown(appContext)
                        : BookmarkFolderStore.shared().exportJson(appContext);
                try (OutputStream out = appContext.getContentResolver().openOutputStream(uri, "wt")) {
                    if (out == null) throw new IOException("Could not open output stream for " + uri);
                    out.write(content.getBytes(StandardCharsets.UTF_8));
                    out.flush();
                }
                String successKey = markdown
                        ? "piko_newx_bookmark_folders_exported_markdown"
                        : "piko_newx_bookmark_folders_exported_file";
                NewXUtils.runOnUiThread(() -> toastStr(successKey));
            } catch (Throwable throwable) {
                NewXLogger.printException(() -> "Failed to export bookmark folders to SAF URI", throwable);
                NewXUtils.runOnUiThread(() -> toastStr("piko_newx_bookmark_folders_export_failed"));
            }
        });
    }

    private void importJsonFromFile() {
        String unavailable = BookmarkFolderSheet.str("piko_newx_bookmark_folders_file_picker_unavailable");
        BookmarkSafBridgeFragment.launchOpenDocument(
                activity,
                new String[]{"application/json", "text/plain", "application/octet-stream"},
                unavailable,
                uri -> {
                    Context appContext = activity.getApplicationContext();
                    BACKUP_IO_EXECUTOR.execute(() -> {
                        try {
                            String raw = readUriUtf8(appContext, uri);
                            BookmarkFolderStore.ImportSummary summary =
                                    BookmarkFolderStore.shared().importJson(appContext, raw);
                            NewXUtils.runOnUiThread(() -> handleImportSummary(summary, null, true));
                        } catch (Throwable throwable) {
                            NewXLogger.printException(() -> "Failed to import bookmark folders from SAF URI", throwable);
                            NewXUtils.runOnUiThread(() -> toastStr("piko_newx_bookmark_folders_import_failed"));
                        }
                    });
                }
        );
    }

    private static String readUriUtf8(Context context, Uri uri) throws IOException {
        try (InputStream input = context.getContentResolver().openInputStream(uri);
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            if (input == null) throw new IOException("Could not open input stream for " + uri);
            byte[] buffer = new byte[8192];
            int read;
            while ((read = input.read(buffer)) != -1) {
                output.write(buffer, 0, read);
            }
            return new String(output.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    private void showImportDialog() {
        EditText input = SettingsUi.textInput(
                activity,
                BookmarkFolderSheet.str("piko_newx_bookmark_folders_import_hint"),
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
        );
        input.setSingleLine(false);
        input.setMinLines(5);
        input.setMaxLines(8);
        input.setGravity(Gravity.TOP | Gravity.START);

        showInputTray(
                "piko_newx_bookmark_folders_import",
                input,
                "piko_newx_bookmark_folders_import_action",
                tray -> handleImportSummary(
                        BookmarkFolderStore.shared().importJson(activity, input.getText().toString()),
                        tray,
                        false
                )
        );
    }

    private void handleImportSummary(
            @Nullable BookmarkFolderStore.ImportSummary summary,
            @Nullable TrayView tray,
            boolean requireShowing
    ) {
        if (summary == null) {
            toastStr("piko_newx_bookmark_folders_import_failed");
            return;
        }
        if (tray != null) {
            tray.dismiss();
        }
        Utils.showToastShort(BookmarkFolderSheet.format(
                "piko_newx_bookmark_folders_imported",
                summary.getFoldersAdded(),
                summary.getPostsAdded()
        ));
        if (!requireShowing || dialog.isShowing()) {
            render();
        }
    }

    private void toastStr(String key) {
        Utils.showToastShort(BookmarkFolderSheet.str(key));
    }

    private void openPostInX(BookmarkFolderStore.SavedPost post) {
        dialog.dismiss();
        BookmarkFolders.openPostNatively(activity, post.getId());
    }

    private void openMediaInX(BookmarkFolderStore.SavedPost post, int index) {
        int listPos = 0;
        int listOffset = 0;
        if (postListView.getVisibility() == View.VISIBLE) {
            listPos = postListView.getFirstVisiblePosition();
            View firstChild = postListView.getChildAt(0);
            listOffset = firstChild != null ? firstChild.getTop() - postListView.getPaddingTop() : 0;
        }
        SavedViewState state = new SavedViewState(
                routeKind,
                activeFolderId,
                query,
                scrollView.getScrollY(),
                listPos,
                listOffset
        );
        boolean openedGallery = BookmarkFolders.openMediaGalleryNatively(activity, post, index, state);
        if (openedGallery && !(activity instanceof NewXSettingsActivity)) {
            // Dismiss shortly after navigation starts so X's fullscreen media viewer renders
            // underneath without briefly flashing the navigation drawer behind the dialog.
            scrollView.postDelayed(() -> {
                if (dialog.isShowing()) {
                    dialog.dismiss();
                }
            }, 80L);
        } else {
            dialog.dismiss();
        }
    }

    private void showPostActionsPopup(
            View anchor,
            BookmarkFolderStore.SavedPost post,
            @Nullable String folderId
    ) {
        PopupMenuView popup = new PopupMenuView(activity, themeSettings);
        addPopupAction(popup, "piko_newx_bookmark_folders_open_post", IconView.IconType.EXTERNAL_LINK,
                () -> openPostInX(post));
        addPopupAction(popup, "piko_newx_bookmark_folders_manage_folders", IconView.IconType.FOLDER, () -> {
            Window targetWindow = dialog.getWindow() != null ? dialog.getWindow() : activity.getWindow();
            BookmarkFolderSheet.show(activity, post, targetWindow, false, null, this::render);
        });
        addPopupAction(popup, "piko_newx_bookmark_folders_copy_link", IconView.IconType.COPY_LINK,
                () -> copyToClipboard(
                        "Post link",
                        ShareUrlResolver.rewriteSharedUrl("https://x.com/i/status/" + post.getId()),
                        "piko_newx_bookmark_folders_link_copied"
                ));
        if (folderId != null) {
            popup.addDivider();
            popup.addDestructiveItem(
                    BookmarkFolderSheet.str("piko_newx_bookmark_folders_remove_from_folder"),
                    IconView.IconType.TRASH,
                    () -> {
                        BookmarkFolderStore.shared().removePostFromFolder(activity, folderId, post.getId());
                        render();
                    }
            );
        }
        showPopup(popup, anchor);
    }

    private void copyToClipboard(String label, String text, String toastKey) {
        ClipboardManager clipboard = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            clipboard.setPrimaryClip(ClipData.newPlainText(label, text));
        }
        toastStr(toastKey);
    }

    private LinearLayout verticalLayout() {
        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    private LinearLayout horizontalLayout(int gravity) {
        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.HORIZONTAL);
        layout.setGravity(gravity);
        return layout;
    }

    private TextView styledText(String text, float sizeSp, int color, boolean bold) {
        TextView view = new TextView(activity);
        view.setText(text);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        view.setTypeface(UpdateFont.customTypefaceOr(bold ? Typeface.DEFAULT_BOLD : view.getTypeface()));
        view.setTextColor(color);
        return view;
    }

    private GradientDrawable roundedRect(int color, float radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setCornerRadius(dp(radiusDp));
        drawable.setColor(color);
        return drawable;
    }

    private LinearLayout.LayoutParams matchWrapParams() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
    }

    private FrameLayout.LayoutParams matchFrameParams() {
        return new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        );
    }

    private void addMatchWrap(ViewGroup parent, View child) {
        parent.addView(child, matchWrapParams());
    }

    private static String collapseWhitespaceTrimmed(@Nullable String text) {
        if (text == null) return "";
        int start = 0;
        int end = text.length();
        while (start < end && text.charAt(start) <= ' ') start++;
        while (end > start && text.charAt(end - 1) <= ' ') end--;
        StringBuilder sb = null;
        int i = start;
        while (i < end) {
            char c = text.charAt(i);
            if (isRegexSpace(c)) {
                int runEnd = i + 1;
                while (runEnd < end && isRegexSpace(text.charAt(runEnd))) {
                    runEnd++;
                }
                if (runEnd - i > 1 || c != ' ') {
                    if (sb == null) {
                        sb = new StringBuilder(end - start);
                        sb.append(text, start, i);
                    }
                    sb.append(' ');
                } else if (sb != null) {
                    sb.append(' ');
                }
                i = runEnd;
            } else {
                if (sb != null) sb.append(c);
                i++;
            }
        }
        return sb != null ? sb.toString() : text.substring(start, end);
    }

    private static boolean isRegexSpace(char c) {
        return c == ' ' || c == '\t' || c == '\n' || c == '\u000B' || c == '\f' || c == '\r';
    }

    private LinearLayout dialogForm() {
        LinearLayout form = verticalLayout();
        int pad = dp(24f);
        form.setPadding(pad, pad, pad, 0);
        return form;
    }

    private void configureSystemBars(Window window) {
        try {
            boolean lightBars = !Theme.isDark(activity);
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Api30EdgeHelper.configureWindow(window, lightBars);
            } else {
                int barColor = themeSettings.surfaceContainer(activity);
                window.setStatusBarColor(barColor);
                window.setNavigationBarColor(barColor);
                View decor = window.getDecorView();
                int flags = decor.getSystemUiVisibility();
                int lightFlags = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                        | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                decor.setSystemUiVisibility(lightBars ? (flags | lightFlags) : (flags & ~lightFlags));
            }
        } catch (Throwable ignored) {
        }
    }

    private static List<BookmarkFolderStore.SavedPost> filterPosts(
            List<BookmarkFolderStore.SavedPost> posts,
            String filter
    ) {
        if (filter.isEmpty()) return posts;
        List<BookmarkFolderStore.SavedPost> result = new ArrayList<>();
        for (BookmarkFolderStore.SavedPost post : posts) {
            if (post.matches(filter)) result.add(post);
        }
        return result;
    }

    private static void hideKeyboard(View view) {
        Object service = view.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (service instanceof InputMethodManager imm) {
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    private int dp(float value) {
        return Theme.dpToPx(activity, value);
    }

    private static final class ReorderRowViews {
        final View dragHandle;
        final View upButton;
        final View downButton;

        ReorderRowViews(View dragHandle, View upButton, View downButton) {
            this.dragHandle = dragHandle;
            this.upButton = upButton;
            this.downButton = downButton;
        }
    }

    private final class ReorderListContainer extends LinearLayout {
        private final List<String> folderIds;
        private final Runnable onOrderChanged;
        private final int[] tempLocation = new int[2];
        private final int handleHitSlop;
        private final int edgeScrollZone;
        private final int maxEdgeScrollStep;

        @Nullable private View dragItem;
        private int dragIndex = -1;
        private float dragAnchorRawY;
        private int dragScrollOriginY;
        private float lastRawY;
        private boolean autoScrollScheduled = false;

        private final Runnable autoScrollRunnable = new Runnable() {
            @Override
            public void run() {
                autoScrollScheduled = false;
                if (dragItem == null) return;
                scrollView.getLocationOnScreen(tempLocation);
                int topEdge = tempLocation[1];
                int bottomEdge = topEdge + scrollView.getHeight();
                int scrollDelta = 0;
                if (lastRawY < topEdge + edgeScrollZone) {
                    float factor = Math.min(1f, (topEdge + edgeScrollZone - lastRawY) / Math.max(1f, edgeScrollZone));
                    scrollDelta = -Math.max(1, Math.round(maxEdgeScrollStep * factor));
                } else if (lastRawY > bottomEdge - edgeScrollZone) {
                    float factor = Math.min(1f, (lastRawY - (bottomEdge - edgeScrollZone)) / Math.max(1f, edgeScrollZone));
                    scrollDelta = Math.max(1, Math.round(maxEdgeScrollStep * factor));
                }
                if (scrollDelta != 0) {
                    int before = scrollView.getScrollY();
                    scrollView.scrollBy(0, scrollDelta);
                    if (scrollView.getScrollY() != before) {
                        updateDrag(lastRawY);
                    }
                }
                if (dragItem != null) {
                    autoScrollScheduled = true;
                    postOnAnimation(this);
                }
            }
        };

        ReorderListContainer(Context context, List<String> folderIds, Runnable onOrderChanged) {
            super(context);
            this.folderIds = folderIds;
            this.onOrderChanged = onOrderChanged;
            this.handleHitSlop = dp(10f);
            this.edgeScrollZone = dp(56f);
            this.maxEdgeScrollStep = dp(12f);
            setOrientation(LinearLayout.VERTICAL);
            setClipChildren(false);
        }

        @Override
        public boolean onInterceptTouchEvent(MotionEvent ev) {
            if (ev.getActionMasked() == MotionEvent.ACTION_DOWN && dragItem == null) {
                int hitIndex = findHandleHitIndex(ev.getRawX(), ev.getRawY());
                if (hitIndex >= 0) {
                    startDrag(hitIndex, ev.getRawY());
                    return true;
                }
            }
            return super.onInterceptTouchEvent(ev);
        }

        @Override
        public boolean onTouchEvent(MotionEvent ev) {
            if (dragItem == null) return super.onTouchEvent(ev);
            switch (ev.getActionMasked()) {
                case MotionEvent.ACTION_MOVE:
                    updateDrag(ev.getRawY());
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    finishDrag(true);
                    return true;
                default:
                    return true;
            }
        }

        void moveItemBy(View itemWrapper, int delta) {
            if (dragItem != null || delta == 0) return;
            int from = indexOfChild(itemWrapper);
            int to = from + delta;
            if (from < 0 || to < 0 || to >= getChildCount()) return;
            moveItemView(itemWrapper, from, to);
            onOrderChanged.run();
        }

        void cancelDrag() {
            finishDrag(false);
        }

        void refreshRowControls() {
            int count = getChildCount();
            for (int i = 0; i < count; i++) {
                Object tag = getChildAt(i).getTag();
                if (!(tag instanceof ReorderRowViews views)) continue;
                boolean canMoveUp = i > 0;
                boolean canMoveDown = i < count - 1;
                views.upButton.setEnabled(canMoveUp);
                views.upButton.setAlpha(canMoveUp ? 1f : 0.28f);
                views.downButton.setEnabled(canMoveDown);
                views.downButton.setAlpha(canMoveDown ? 1f : 0.28f);
            }
        }

        private int findHandleHitIndex(float rawX, float rawY) {
            int count = getChildCount();
            for (int i = 0; i < count; i++) {
                Object tag = getChildAt(i).getTag();
                if (!(tag instanceof ReorderRowViews views)) continue;
                View handle = views.dragHandle;
                handle.getLocationOnScreen(tempLocation);
                int left = tempLocation[0] - handleHitSlop;
                int top = tempLocation[1] - handleHitSlop;
                int right = tempLocation[0] + handle.getWidth() + handleHitSlop;
                int bottom = tempLocation[1] + handle.getHeight() + handleHitSlop;
                if (rawX >= left && rawX <= right && rawY >= top && rawY <= bottom) {
                    return i;
                }
            }
            return -1;
        }

        private void startDrag(int index, float rawY) {
            scrollView.requestDisallowInterceptTouchEvent(true);
            dragIndex = index;
            dragItem = getChildAt(index);
            dragAnchorRawY = rawY;
            dragScrollOriginY = scrollView.getScrollY();
            lastRawY = rawY;
            dragItem.setElevation(dp(6f));
            dragItem.setBackgroundColor(themeSettings.surfaceContainerHigh(activity));
            dragItem.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            if (!autoScrollScheduled) {
                autoScrollScheduled = true;
                postOnAnimation(autoScrollRunnable);
            }
        }

        private void updateDrag(float rawY) {
            if (dragItem == null || dragIndex < 0) return;
            lastRawY = rawY;
            float dy = computeClampedDy();
            dragItem.setTranslationY(dy);

            while (dragItem != null) {
                float visualCenter = childTopAt(dragIndex) + dragItem.getHeight() / 2f + dy;
                if (dragIndex > 0) {
                    View prev = getChildAt(dragIndex - 1);
                    if (visualCenter < childTopAt(dragIndex - 1) + prev.getHeight() / 2f) {
                        dy = swapDraggingItem(dragIndex - 1, -prev.getHeight());
                        continue;
                    }
                }
                if (dragIndex < getChildCount() - 1) {
                    View next = getChildAt(dragIndex + 1);
                    if (visualCenter > childTopAt(dragIndex + 1) + next.getHeight() / 2f) {
                        dy = swapDraggingItem(dragIndex + 1, next.getHeight());
                        continue;
                    }
                }
                break;
            }
        }

        private void moveItemView(View item, int from, int to) {
            String movedId = folderIds.remove(from);
            folderIds.add(to, movedId);
            removeViewAt(from);
            addView(item, to);
            item.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            refreshRowControls();
        }

        private float swapDraggingItem(int targetIndex, int anchorDelta) {
            moveItemView(dragItem, dragIndex, targetIndex);
            dragIndex = targetIndex;
            dragAnchorRawY += anchorDelta;
            float dy = computeClampedDy();
            dragItem.setTranslationY(dy);
            return dy;
        }

        private float computeClampedDy() {
            if (dragItem == null || dragIndex < 0) return 0f;
            float rawDy = (lastRawY - dragAnchorRawY) + (scrollView.getScrollY() - dragScrollOriginY);
            int top = childTopAt(dragIndex);
            int totalH = childrenHeightBefore(getChildCount());
            float minDy = -top;
            float maxDy = Math.max(0, totalH - top - dragItem.getHeight());
            return Math.max(minDy, Math.min(rawDy, maxDy));
        }

        private int childTopAt(int index) {
            return childrenHeightBefore(index);
        }

        private int childrenHeightBefore(int limit) {
            int total = 0;
            for (int i = 0; i < limit; i++) {
                total += getChildAt(i).getHeight();
            }
            return total;
        }

        private void finishDrag(boolean persist) {
            removeCallbacks(autoScrollRunnable);
            autoScrollScheduled = false;
            scrollView.requestDisallowInterceptTouchEvent(false);
            if (dragItem != null) {
                dragItem.setTranslationY(0f);
                dragItem.setElevation(0f);
                dragItem.setBackgroundColor(Color.TRANSPARENT);
                dragItem = null;
                dragIndex = -1;
            }
            refreshRowControls();
            if (persist) {
                onOrderChanged.run();
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.R)
    private static final class Api30EdgeHelper {
        @DoNotInline
        static void applySystemBarInsets(View view) {
            view.setOnApplyWindowInsetsListener((target, insets) -> {
                android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
                target.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                return insets;
            });
        }

        @DoNotInline
        static void configureWindow(Window window, boolean lightBars) {
            window.setDecorFitsSystemWindows(false);
            window.setStatusBarColor(Color.TRANSPARENT);
            window.setNavigationBarColor(Color.TRANSPARENT);
            window.setNavigationBarContrastEnforced(false);
            window.setStatusBarContrastEnforced(false);
            WindowInsetsController controller = window.getInsetsController();
            if (controller != null) {
                int mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                        | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                controller.setSystemBarsAppearance(lightBars ? mask : 0, mask);
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private static final class Api33BackHelper {
        @DoNotInline
        static Object register(Dialog dialog, Runnable onBack) {
            android.window.OnBackInvokedCallback callback = onBack::run;
            try {
                dialog.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                        android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT,
                        callback
                );
            } catch (Throwable ignored) {
                return null;
            }
            return callback;
        }

        @DoNotInline
        static void unregister(Dialog dialog, Object callback) {
            if (callback instanceof android.window.OnBackInvokedCallback backCallback) {
                try {
                    dialog.getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(backCallback);
                } catch (Throwable ignored) {
                }
            }
        }
    }
}
